package app.atemkraft.playback

import android.app.Activity
import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.IBinder
import android.os.PowerManager
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import app.atemkraft.domain.supervisedScope
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SoundLoss
import app.atemkraft.playback.engine.adapter.EngineRuntime
import app.atemkraft.playback.engine.adapter.SoundLossNotice
import app.atemkraft.playback.engine.positionOf
import app.atemkraft.playback.engine.silenceInfoOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Was der [PlaybackService] von der App braucht: den Ablauf-Kern und die Activity, die ein Tipp
 * auf die Benachrichtigung öffnet. Die Application implementiert es; so kennt `playback/` weder die
 * Application- noch die Activity-Klasse und hängt nicht am Wurzelpaket.
 */
interface PlaybackDependencies {
    val launchActivity: Class<out Activity>

    /** Texte und Symbole der Benachrichtigung aus der App. */
    val playbackResources: PlaybackResources

    /** Der Ablauf-Kern (docs/spec/ablauf-kern.md): seit 3.0 der einzige, der Sitzungen führt. */
    val sessionEngine: EngineRuntime
}

/**
 * Foreground-Service (`mediaPlayback`), der eine laufende Atemübung oder Stille am Leben hält, damit
 * Gong, Sprache und Phasen-Töne auch bei ausgeschaltetem Bildschirm und nach der Home-Taste pünktlich
 * kommen (Doze/App-Standby; Android 17 stummt Hintergrund-Audio ohne FGS). Geht eine Atemübung nahtlos
 * in die Stille über, ist das ein Lauf des Kerns: Der Service bleibt einfach im Vordergrund – ein zweiter
 * Start aus dem Hintergrund wäre ab Android 12 verboten.
 *
 * Den Ablauf führt der Kern ([PlaybackDependencies.sessionEngine]); dieser Service zeigt nur die ruhige
 * Dauer-Benachrichtigung des Laufs, nimmt Pause und Weiter aus Benachrichtigung und Kopfhörer-Taste entgegen
 * („Beenden“ öffnet die App mit der Frage, ein Stopp von außen pausiert nur) und hält die CPU wach. Wann er läuft, regelt der Halter des Kerns über
 * [PlaybackServiceLinks].
 */
class PlaybackService : Service() {

    private val scope = supervisedScope(Dispatchers.Main.immediate)

    private val dependencies get() = application as PlaybackDependencies
    private val res get() = dependencies.playbackResources
    private val engine get() = dependencies.sessionEngine

    /**
     * Partial-Wakelock: hält NUR die CPU wach (Bildschirm darf aus), solange eine Sitzung aktiv
     * läuft. Ohne ihn pausiert der delay()-Timer-Loop in tiefem Doze und Gongs bzw. Phasen-Töne
     * kämen erheblich zu spät – gerade beim Kern-Use-Case „stille Sitzung, Bildschirm aus“.
     * Bei Pause wird er freigegeben (Timer steht ohnehin), bei Resume neu gehalten.
     */
    private var wakeLock: PowerManager.WakeLock? = null

    /** Verlängert den Wakelock einer langen Sitzung (offene Stille ∞), siehe [WAKELOCK_RENEW_MS]. */
    private var wakeLockRenewal: Job? = null

    /**
     * Plattform-MediaSession (keine neue Abhängigkeit), damit die Taste am Kopfhörer pausiert und
     * fortsetzt. Nur Steuerung: Die Benachrichtigung bleibt die ruhige Status-Zeile ohne
     * Media-Player-Ansicht; die Metadaten sind so generisch wie sie (nie der Name der Übung,
     * SEC-PRIV-03). Aktiv nur, solange ein Ablauf läuft.
     */
    private var mediaSession: MediaSession? = null

    private fun updateWakeLock(shouldHold: Boolean) {
        val held = wakeLock?.isHeld == true
        if (shouldHold && !held) {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            val lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "atemkraft:session").apply {
                setReferenceCounted(false)
                acquire(WAKELOCK_TIMEOUT_MS)
            }
            wakeLock = lock
            // Erneutes acquire(timeout) setzt beim nicht gezählten Wakelock nur die Frist neu.
            // Schluss nach WAKELOCK_MAX_MS: Hinge eine Sitzung fest, liefe er nicht ewig.
            wakeLockRenewal?.cancel()
            wakeLockRenewal = scope.launch {
                repeat(((WAKELOCK_MAX_MS - WAKELOCK_TIMEOUT_MS) / WAKELOCK_RENEW_MS).toInt()) {
                    delay(WAKELOCK_RENEW_MS)
                    if (lock.isHeld) lock.acquire(WAKELOCK_TIMEOUT_MS)
                }
            }
        } else if (!shouldHold && held) {
            wakeLockRenewal?.cancel()
            wakeLockRenewal = null
            wakeLock?.release()
            wakeLock = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        running = true
        createChannel()
        mediaSession = MediaSession(this, MEDIA_SESSION_TAG).apply {
            setCallback(
                object : MediaSession.Callback() {
                    override fun onPlay() = resumeLive()
                    override fun onPause() = pauseLive()

                    // Stopp von Kopfhörer oder Uhr pausiert nur (G4: kein Weg beendet mit einem Tipp); beenden geht in der App.
                    override fun onStop() = pauseLive()
                },
            )
        }
        // Benachrichtigung bei jeder sichtbaren Änderung aktualisieren – aber NICHT, wenn nichts
        // mehr läuft (Idle, Ausklang, Ende), sonst würde beim Beenden noch einmal nachgepostet und bliebe
        // hängen. Das eigentliche Beenden steuert der Kern (über seinen Halter); onDestroy räumt
        // die Benachrichtigung sicher weg.
        scope.launch {
            combine(engine.engine.state, engine.soundLoss) { e, n -> EngineSnapshot(e, n) }
                .map { e -> engineShown(e) to engineHoldsCpu(e.state) }
                .distinctUntilChanged()
                .collect { (shown, wake) ->
                    updateWakeLock(wake)
                    updateMediaSession(shown)
                    if (shown != null) notificationManager().notify(NOTIF_ID, buildNotification(shown))
                }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Ältere Benachrichtigungen trugen „Beenden“ als Dienst-Aktion (ACTION_STOP): Auch sie pausieren nur (G4).
        val control = when (intent?.action) {
            ACTION_STOP, ACTION_PAUSE -> ::pauseLive
            ACTION_RESUME -> ::resumeLive
            ACTION_RECLAIM -> ::reclaimLive
            else -> null
        }
        if (control != null) {
            control()
            return START_NOT_STICKY
        }
        // Muss innerhalb weniger Sekunden nach startForegroundService geschehen – auch wenn die
        // Sitzung schon wieder beendet ist (dann gleich danach wieder weg).
        // FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK ist ein inlined const (API 29+-Wert);
        // ServiceCompat ignoriert den Typ auf API < 29 – der Lint-Hinweis ist gegenstandslos.
        val shown = engineShown(engineSnapshot())
        @Suppress("InlinedApi")
        ServiceCompat.startForeground(
            this,
            NOTIF_ID,
            buildNotification(shown ?: Shown(getString(res.appName), null, res.breathIcon, toggle = null)),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
        )
        if (shown == null) removeNotificationAndStop()
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        // Foreground-Bindung lösen UND die per notify() aktualisierte Notification explizit
        // löschen – sonst bleibt sie (v. a. auf Samsung) als Waise hängen.
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        notificationManager().cancel(NOTIF_ID)
        wakeLockRenewal?.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        mediaSession?.release()
        mediaSession = null
        scope.cancel()
        running = false
        super.onDestroy()
    }

    private fun removeNotificationAndStop() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        notificationManager().cancel(NOTIF_ID)
        stopSelf()
    }

    /** Was „Pause“/„Weiter“ in Benachrichtigung und MediaSession gerade bewirkt; null = keins von beiden. */
    private enum class Toggle { PAUSE, RESUME }

    /**
     * Was ein Tipp auf die Benachrichtigung tut: die App öffnen ([OPEN_APP], wie in 2.11), die laufende
     * Sitzung des Kerns im Vollbild öffnen ([OPEN_SESSION], RN-39) oder nach einem Tonverlust den Ton
     * zurückholen ([RECLAIM], RN-43 „Tippen, um ihn fortzusetzen“).
     */
    private enum class Tap { OPEN_APP, OPEN_SESSION, RECLAIM }

    /** Inhalt der Benachrichtigung; null, wenn nichts läuft (dann wird nichts gepostet). */
    private data class Shown(
        val title: String,
        val body: String?,
        @param:DrawableRes val icon: Int,
        val toggle: Toggle?,
        val tap: Tap = Tap.OPEN_APP,
    )

    /** Zustand des Kerns und sein Tonverlust, gemeinsam beobachtet. */
    private data class EngineSnapshot(val state: EngineState, val loss: SoundLossNotice?)

    private fun engineSnapshot(): EngineSnapshot = EngineSnapshot(engine.engine.state.value, engine.soundLoss.value)

    /**
     * Benachrichtigung des Kerns nach RN-39; null, wenn nichts läuft (Idle, Ausklang, Ende): ohne Übungsnamen (Sperrbildschirm), ein Wort für den Zustand,
     * darunter die Restzeit in Minuten; im offenen Halten „Weiter“ (KL-14), beim Tonverlust der Wortlaut
     * aus RN-43. Restzeit in ganzen Minuten, damit die Karte nicht jede Sekunde neu kommt; hat die Übung
     * offene Phasen (Halten, so lange du magst), steht statt einer Restzeit die Runde.
     */
    private fun engineShown(e: EngineSnapshot): Shown? {
        val texts = res.engineTexts
        val s = e.state
        val silenceFirst = (s as? EngineState.Preparing)?.plan?.segments?.firstOrNull() is Segment.Silence
        if (s is EngineState.Preparing) {
            return Shown(
                getString(if (silenceFirst) texts.silenceRunning else texts.breathRunning),
                getString(res.getReady),
                if (silenceFirst) res.meditationIcon else res.breathIcon,
                toggle = null,
                tap = Tap.OPEN_SESSION,
            )
        }
        val a = s as? EngineState.Active ?: return null
        val silence = a.current is Segment.Silence
        val icon = if (silence) res.meditationIcon else res.breathIcon
        val toggle = if (a.paused || a.waiting) Toggle.RESUME else Toggle.PAUSE
        val loss = e.loss
        return when {
            loss != null && !a.paused -> Shown(
                getString(if (loss.inSilence) texts.gongMuted else texts.soundPaused),
                getString(
                    when {
                        loss.loss == SoundLoss.UNPLUGGED -> texts.lossUnplugged
                        loss.call -> texts.lossCall
                        else -> texts.lossOtherApp
                    },
                ),
                icon,
                toggle,
                tap = Tap.RECLAIM,
            )

            a.waiting -> Shown(getString(texts.breathWaiting), getString(texts.waitingBody), icon, toggle, Tap.OPEN_SESSION)

            else -> Shown(
                getString(
                    when {
                        silence && a.paused -> texts.silencePaused
                        silence -> texts.silenceRunning
                        a.paused -> texts.breathPaused
                        else -> texts.breathRunning
                    },
                ),
                engineBody(a, texts),
                icon,
                toggle,
                Tap.OPEN_SESSION,
            )
        }
    }

    private fun engineBody(a: EngineState.Active, texts: EngineNotificationTexts): String? {
        val position = positionOf(a) ?: return null
        if (!position.remainingOpen) {
            val minutes = ((position.remainingMs + MINUTE_MS - 1) / MINUTE_MS).toInt().coerceAtLeast(1)
            return getString(texts.minutesLeft, minutes)
        }
        // Offene Stille (∞): die Zeit seit Beginn in ganzen Minuten, auch in der Pause (wie 2.11, dort als Uhr).
        silenceInfoOf(a)?.let { info ->
            val minutes = (info.elapsedMs / MINUTE_MS).toInt()
            return if (minutes == 0) getString(texts.underMinuteSince) else getString(texts.minutesSince, minutes)
        }
        // Sonst keine erfundene Restzeit; in der Übung die Runde wie in 2.11.
        return if (position.roundCount > 1) getString(res.round, position.round, position.roundCount) else null
    }

    /**
     * Pause aus Benachrichtigung oder Kopfhörer-Taste; der Kern prüft selbst, ob sie gerade geht
     * (nicht im Countdown, nicht im offenen Halten). Läuft nichts mehr, war es eine verwaiste
     * Benachrichtigung: weg damit wie bei „Beenden“.
     */
    private fun pauseLive() {
        if (engineLive()) engine.engine.pause() else removeNotificationAndStop()
    }

    /** „Weiter“: aus der Pause und aus dem offenen Halten (KL-14, RN-39; Kopfhörertaste ebenso). */
    private fun resumeLive() {
        if (engineLive()) resumeEngine() else removeNotificationAndStop()
    }

    private fun resumeEngine() {
        val core = engine.engine
        if ((core.state.value as? EngineState.Active)?.waiting == true) core.continueOpenPhase() else core.resume()
    }

    /** Tipp auf die Karte „Ton pausiert“ (RN-39, RN-43): den Ton neu anfragen, die App bleibt zu. */
    private fun reclaimLive() {
        if (engineLive()) engine.reclaimSound() else removeNotificationAndStop()
    }

    private fun engineLive(): Boolean = engine.engine.state.value.isLive()

    /** CPU wach halten, solange der Kern zählt: Countdown und Lauf, nicht in der Pause und nicht am Ende. */
    private fun engineHoldsCpu(state: EngineState): Boolean = state is EngineState.Preparing || (state is EngineState.Active && !state.paused)

    /**
     * MediaSession mit dem Zustand der Benachrichtigung: spielt (Pause erlaubt), pausiert (Weiter
     * erlaubt) oder läuft ohne Pause (Countdown, offenes Halten) – dann bewirkt die Kopfhörer-Taste
     * nichts. Ohne laufenden Ablauf inaktiv.
     */
    private fun updateMediaSession(shown: Shown?) {
        val session = mediaSession ?: return
        if (shown == null) {
            session.isActive = false
            return
        }
        session.setMetadata(MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, shown.title).build())
        val (state, toggleAction) = when (shown.toggle) {
            Toggle.PAUSE -> PlaybackState.STATE_PLAYING to PlaybackState.ACTION_PAUSE
            Toggle.RESUME -> PlaybackState.STATE_PAUSED to PlaybackState.ACTION_PLAY
            null -> PlaybackState.STATE_PLAYING to 0L
        }
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(toggleAction or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP)
                .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, if (state == PlaybackState.STATE_PLAYING) 1f else 0f)
                .build(),
        )
        session.isActive = true
    }

    private fun buildNotification(shown: Shown): Notification {
        val contentIntent = when (shown.tap) {
            Tap.RECLAIM -> serviceIntent(ACTION_RECLAIM, 4)

            Tap.OPEN_APP, Tap.OPEN_SESSION -> PendingIntent.getActivity(
                this,
                0,
                Intent(this, dependencies.launchActivity)
                    .apply { if (shown.tap == Tap.OPEN_SESSION) action = ACTION_OPEN_SESSION }
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
        }
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(shown.icon)
            .setContentTitle(shown.title)
            .setContentText(shown.body)
            .setContentIntent(contentIntent)
        // Pause bzw. Weiter vor „Beenden“, wie im Overlay die große Taste vor dem Beenden.
        when (shown.toggle) {
            Toggle.PAUSE -> builder.addAction(0, getString(res.actionPause), serviceIntent(ACTION_PAUSE, 2))
            Toggle.RESUME -> builder.addAction(0, getString(res.actionResume), serviceIntent(ACTION_RESUME, 3))
            null -> Unit
        }
        // „Beenden“ öffnet die App mit der Frage „Wirklich beenden?“ (G4): Sie pausiert dort und fragt; ein Tipp beendet nie
        // allein. Ein Dienst, der die App öffnet, wäre ab Android 12 verboten – deshalb direkt die Activity. Bei gesperrtem
        // Gerät fragt Android erst nach dem Entsperren; bis dahin läuft die Übung weiter, nichts endet.
        return builder
            .addAction(0, getString(res.actionStop), askStopIntent())
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun askStopIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        ASK_STOP_REQUEST,
        Intent(this, dependencies.launchActivity).setAction(ACTION_ASK_STOP).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE,
    )

    private fun serviceIntent(action: String, requestCode: Int): PendingIntent = PendingIntent.getService(
        this,
        requestCode,
        Intent(this, PlaybackService::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE,
    )

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(res.sessionChannel),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(res.sessionChannelDescription)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        notificationManager().createNotificationChannel(channel)
    }

    private fun notificationManager() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        /**
         * Kanal-Kennung aus der Zeit, als nur die Meditation den Service nutzte: bleibt (auch in 3.0), damit
         * Einstellungen, die jemand am Kanal vorgenommen hat, erhalten bleiben.
         */
        private const val CHANNEL_ID = "meditation"
        internal const val NOTIF_ID = 42
        private const val ACTION_STOP = "app.atemkraft.action.SESSION_STOP"
        private const val ACTION_PAUSE = "app.atemkraft.action.SESSION_PAUSE"
        private const val ACTION_RESUME = "app.atemkraft.action.SESSION_RESUME"
        private const val ACTION_RECLAIM = "app.atemkraft.action.SESSION_RECLAIM"

        /**
         * Aktion des Intents, mit dem ein Tipp auf die Benachrichtigung des Kerns die App öffnet: Der
         * Atemraum öffnet damit die laufende Sitzung im Vollbild (RN-39). Feste Konstante, nur die
         * Aktion zählt (SEC-PLAT-02).
         */
        const val ACTION_OPEN_SESSION = "app.atemkraft.action.OPEN_SESSION"

        /**
         * „Beenden“ in der Benachrichtigung (G4): öffnet die App, die pausiert und „Wirklich beenden?“ fragt. Feste
         * Konstante, nur die Aktion zählt (SEC-PLAT-02).
         */
        const val ACTION_ASK_STOP = "app.atemkraft.action.ASK_STOP"
        private const val ASK_STOP_REQUEST = 5
        private const val MINUTE_MS = 60_000L
        private const val MEDIA_SESSION_TAG = "atemkraft"

        /**
         * Sicherheits-Timeout des Wakelocks: Eine feste Stille läuft höchstens 60 min
         * (MEDITATION_MAX_MINUTES), dazu reichlich Reserve. Läuft die Sitzung noch (die offene
         * Sitzung ∞ hat kein Ende), verlängert der Service ihn alle [WAKELOCK_RENEW_MS] um eine
         * neue Frist, insgesamt bis [WAKELOCK_MAX_MS]; danach läuft er still aus, und
         * Intervall-Gongs können im Doze verspätet kommen.
         */
        private const val WAKELOCK_TIMEOUT_MS = 3 * 60 * 60 * 1000L
        private const val WAKELOCK_RENEW_MS = 60 * 60 * 1000L
        private const val WAKELOCK_MAX_MS = 12 * 60 * 60 * 1000L

        /**
         * Läuft der Service gerade (zwischen onCreate und onDestroy)? Die Halter in
         * [PlaybackServiceLinks] allein wissen das nicht: Der Service kann sich selbst beenden
         * („Stopp“ in der Benachrichtigung am Ende-Screen) oder vom System beendet werden.
         */
        @Volatile
        internal var running = false
            private set

        fun startIntent(context: Context): Intent = Intent(context, PlaybackService::class.java)
    }
}

/** Läuft im Kern etwas, das die Benachrichtigung zeigt (Countdown, Lauf)? Ende und Ausklang nicht, wie in 2.11. */
private fun EngineState.isLive() = this is EngineState.Preparing || this is EngineState.Active

/** Start und Ende des Foreground-Service eines Ablaufs; in der App ein Halter aus [PlaybackServiceLinks]. */
interface ForegroundLink {
    fun start()
    fun stop()
}

/**
 * Startet und beendet den [PlaybackService]. Jeder Ablauf bekommt mit [link] einen eigenen Halter
 * (seit 3.0 nur noch der Kern, „engine“); der Service läuft, solange mindestens einer ihn hält. „Danach
 * in die Stille“ ist ein Lauf des Kerns und braucht keinen zweiten Start (der ginge aus dem Hintergrund
 * ab Android 12 nicht). Beim Beenden räumt er die Benachrichtigung zusätzlich
 * app-seitig weg: Der Service tut das in onDestroy zwar selbst, aber dessen Teardown-Timing ist
 * herstellerabhängig (v. a. Samsung) – so bleibt keine Waise zurück. Nur vom Main-Thread nutzen.
 *
 * Ob der Service wirklich läuft, sagt [PlaybackService.running], nicht die Halter-Menge: Hat er sich
 * selbst beendet, während ein Halter eingetragen blieb, startet der nächste Start aus der sichtbaren
 * App ihn neu, statt die Sitzung ohne Foreground-Service laufen zu lassen.
 */
class PlaybackServiceLinks(context: Context) {
    private val appContext = context.applicationContext
    private val holders = mutableSetOf<String>()

    /** Halter für einen Ablauf ([owner] = stabile Kennung, z. B. „engine“). */
    fun link(owner: String): ForegroundLink = object : ForegroundLink {
        override fun start() {
            holders.add(owner)
            // Aus der sichtbaren App immer (idempotent: der laufende Service zeigt nur neu an). Aus dem
            // Hintergrund nur, wenn er nicht schon läuft – sonst übernimmt der Ablauf ihn einfach.
            if (PlaybackService.running && !appVisible()) return
            try {
                ContextCompat.startForegroundService(appContext, PlaybackService.startIntent(appContext))
            } catch (_: IllegalStateException) {
                // Start aus dem Hintergrund verboten (ab Android 12): Die Sitzung läuft dann ohne
                // Service weiter, statt die App zu beenden. Der Kern startet nur aus der sichtbaren App.
            }
        }

        override fun stop() {
            if (!holders.remove(owner) || holders.isNotEmpty()) return
            appContext.stopService(PlaybackService.startIntent(appContext))
            appContext.getSystemService<NotificationManager>()?.cancel(PlaybackService.NOTIF_ID)
        }
    }

    private fun appVisible(): Boolean {
        val info = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(info)
        return info.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }
}
