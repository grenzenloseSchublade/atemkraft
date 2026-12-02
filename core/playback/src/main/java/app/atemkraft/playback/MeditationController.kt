package app.atemkraft.playback

import android.os.SystemClock
import app.atemkraft.cue.ToneCuePlayer
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.SessionClock
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.SessionTiming
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.supervisedScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.min
import kotlin.random.Random

enum class MeditationStatus { IDLE, PREPARING, RUNNING, PAUSED, FINISHED }

/**
 * Sichtbarer Zustand einer Meditations-Sitzung. Im [MeditationMode.TIMED] zählt
 * [remainingMs] herunter; im [MeditationMode.FREE] zählt [elapsedMs] hoch. Bei
 * [MeditationStatus.FINISHED] ist [elapsedMs] die aktive (pausenbereinigte) Dauer, die auch ins
 * Logbuch geht.
 */
data class MeditationUiState(
    val mode: MeditationMode = MeditationMode.TIMED,
    val status: MeditationStatus = MeditationStatus.IDLE,
    val remainingMs: Long = 0L,
    val elapsedMs: Long = 0L,
    /** Verbleibende Sekunden im Start-Countdown (nur bei [MeditationStatus.PREPARING]). */
    val countdown: Int = 0,
    /** Transienter In-Session-Stummschalter (übersteuert Gong/Sprache, ohne die Einstellung zu ändern). */
    val muted: Boolean = false,
    /** Antwortreihe am Ende-Screen („ruhiger · wie vorher · unruhiger“); leer ohne Logbuch-Eintrag. */
    val feelingOptions: List<Feeling> = emptyList(),
    /** Gewählte Antwort ([MeditationController.answerFeeling]); `null` = nicht beantwortet. */
    val feeling: Feeling? = null,
    /**
     * Id der Atemübung, in die diese Stille mündet („Atmen → Stille“, [LoggedBreath]); `null` bei einer
     * Meditation für sich. Für ◉ „Tut mir gut“ am Ende-Screen: markiert wird die geübte Übung.
     */
    val afterExerciseId: String? = null,
)

/**
 * Die Atemübung vor einer Stille („Danach in die Stille“, „Vorher atmen“): [entryId] ist ihr
 * Logbuch-Eintrag, an den die Stille angehängt wird – ein Erlebnis, ein Eintrag (Eigentümer
 * 2026-11-25); [exerciseId] die geübte Übung.
 */
class LoggedBreath(val entryId: Deferred<Long>, val exerciseId: String)

/**
 * App-weiter Ablauf einer Meditation. Bewusst **nicht** an ein ViewModel/den UI-Lifecycle
 * gebunden, sondern an einen eigenen [scope] – zusammen mit dem [PlaybackService]
 * (Foreground) läuft der Timer damit zuverlässig weiter, auch wenn der Bildschirm aus ist
 * oder die Activity im Hintergrund pausiert. An die Monotonuhr verankert (kein Drift).
 * Gongs/Sprache laufen über [MeditationAudio] (in der App der [MeditationAudioCoordinator]), der
 * Service über [ForegroundLink]; Uhr, Dispatcher und Zufall sind für Tests injizierbar.
 */
class MeditationController(
    private val settingsRepository: SettingsRepository,
    private val logbook: LogbookRepository,
    private val audio: MeditationAudio,
    private val service: ForegroundLink,
    now: () -> Long = SystemClock::elapsedRealtime,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val random: Random = Random,
) {
    private val scope = supervisedScope(dispatcher)

    /** Countdown und aktive Zeit, geteilt mit der Atem-Session ([SessionClock]). */
    private val clock = SessionClock(now)

    private val _state = MutableStateFlow(MeditationUiState())

    /**
     * Läuft eine Sitzung mit Ende „Zum Einschlafen“? Dann darf der Bildschirm ausgehen (kein
     * Wachhalten wie sonst während des Laufs; das Overlay von 2.11, entfiel mit P5-3).
     */
    private val _sleepEnding = MutableStateFlow(false)
    val sleepEnding: StateFlow<Boolean> = _sleepEnding
    val state: StateFlow<MeditationUiState> = _state.asStateFlow()

    /** Nur der Status, ohne die Frame-Ticks des vollen Zustands – für die App-Wurzel (ARC-3). */
    val status: StateFlow<MeditationStatus> = _state.map { it.status }
        .stateIn(scope, SharingStarted.Eagerly, MeditationStatus.IDLE)

    /** Verfügbarkeit einer deutschen TTS-Stimme (steuert den Sprach-Schalter im UI). */
    val speechAvailable: StateFlow<Boolean> = audio.speechAvailable

    /** Ist die aktive neuronale Stimme installiert? (Ihr Modell lädt erst [start]; fürs UI/Preview-Routing) */
    val piperReady = audio.piperReady

    private var currentConfig = MeditationConfig()
    private var totalMs = 0L
    private var runnerJob: Job? = null

    private var resumeRemainingMs: Long? = null
    private var resumeElapsedMs: Long? = null

    private var startedAtEpochMs = 0L

    /** Id des Eintrags, den der reguläre Abschluss geschrieben hat (für das Befinden am Ende-Screen). */
    private var finishedEntryId: Long? = null

    // Atemübung, in die diese Stille mündet: Ihr Eintrag bekommt die Stille, statt eines zweiten.
    private var after: LoggedBreath? = null

    // Intervall-Gong an der AKTIVEN Zeit verankert (pausenbereinigt), damit Pausen nicht driften.
    private var gongIntervalMs = 0L
    private var nextGongAtMs = Long.MAX_VALUE

    // Sprachanleitung der Sitzung (Plan ab start(); die nächste Ansage übersteht eine Pause).
    private var speechPlan: Iterator<SpeechCue>? = null
    private var nextSpeech: SpeechCue? = null

    /** Verhindert doppeltes finish() (schneller Doppel-Tipp / Notification + Screen). */
    private var finishing = false

    init {
        scope.launch {
            settingsRepository.cueSettings.collect { audio.updateVolume(it.volume) }
        }
        // Persistierte neuronale Stimmen-Wahl anwenden: nur merken, das Modell lädt erst der Start
        // einer Meditation mit Sprache (S-45, [start]). Eine Wahl,
        // die nicht mehr im Katalog steht (GLaDOS bis 1.5.1), liefert der Flow schon als null;
        // hier wird sie auch aus den Einstellungen entfernt. Auf IO, weil DataStore den edit-Block
        // im Kontext des Aufrufers ausführt und der Main-Thread beim App-Start nicht warten soll.
        scope.launch {
            settingsRepository.neuralVoiceId.collect { audio.setActiveVoice(it) }
        }
        scope.launch(Dispatchers.IO) { settingsRepository.dropUnknownNeuralVoice() }
        // Gong-Ausklang (lang/kurz) übernehmen.
        scope.launch {
            settingsRepository.gongLong.collect { audio.setGongLong(it) }
        }
    }

    /**
     * Beim Betreten des Meditations-Tabs bzw. der Einstellungen: System-TTS anbinden, damit der
     * Sprach-Schalter weiß, ob eine Stimme da ist. Ein Sprachmodell lädt hier nicht – erst [start].
     */
    fun checkSpeech() = audio.checkSpeech()

    /**
     * Speicherdruck (`onTrimMemory`): Ohne laufende Meditation das Modell der neuronalen Stimme
     * freigeben; der nächste Start lädt es wieder (S-45).
     */
    fun trimMemory() {
        val status = _state.value.status
        if (status == MeditationStatus.IDLE || status == MeditationStatus.FINISHED) audio.releaseSpeech()
    }

    /** Aktive neuronale Stimme wählen (null = keine) und persistieren. */
    fun selectNeuralVoice(voiceId: String?) {
        audio.setActiveVoice(voiceId)
        scope.launch { settingsRepository.setNeuralVoiceId(voiceId) }
    }

    /**
     * Stimme entfernen. War sie aktiv, zuerst abwählen (persistiert null, basierend auf dem echten
     * Engine-Zustand – nicht auf einem evtl. verzögerten UI-Wert), dann Engine freigeben + löschen.
     */
    fun deleteNeuralVoice(voiceId: String) {
        if (audio.isActiveVoice(voiceId)) selectNeuralVoice(null)
        audio.deleteVoice(voiceId)
    }

    /**
     * Befinden danach am Ende-Screen (SEC-LEGAL-04): zeigt die Wahl sofort und setzt sie am Eintrag
     * des Abschlusses; außerhalb des Ende-Screens ohne Wirkung, eine zweite Wahl ersetzt die erste.
     */
    fun answerFeeling(feeling: Feeling) {
        val id = finishedEntryId ?: return
        if (_state.value.status != MeditationStatus.FINISHED || feeling !in _state.value.feelingOptions) return
        _state.update { it.copy(feeling = feeling) }
        scope.launch { logbook.setFeeling(id, feeling) }
    }

    /** Dieselbe Sitzung noch einmal starten (vom „Nochmal“ auf dem Abschluss-Screen), mit Countdown. */
    fun restart() = start(currentConfig)

    /**
     * Transienter In-Session-Stummschalter (ohne die Einstellung zu ändern). Stumm gibt den
     * Audio-Fokus ab, damit fremde Medien nicht geduckt bleiben; wieder an fordert ihn erst der
     * nächste Gong bzw. die nächste Ansage an (AUDIO-02).
     */
    fun toggleMute() {
        val newMuted = !_state.value.muted
        audio.setMuted(newMuted)
        _state.update { it.copy(muted = newMuted) }
        // Nur im Lauf: Pause und Ende regeln den Fokus selbst (dort klingt ggf. der End-Gong aus).
        val status = _state.value.status
        if (finishing || (status != MeditationStatus.PREPARING && status != MeditationStatus.RUNNING)) return
        if (newMuted) audio.abandonFocus()
    }

    /**
     * Kopfhörer abgezogen: Ton und Stimme aus wie mit dem Stummschalter, sichtbar und umkehrbar; ein
     * noch klingender Gong blendet aus wie bei Fokusverlust.
     */
    private fun muteOnUnplug() {
        audio.silenceGong()
        if (!_state.value.muted) toggleMute()
    }

    /**
     * Startet eine Meditation – die eine Funktion für den Start im Tab und für den Übergang nach
     * einer Atemübung ([SilenceAfterBreath]): Mit Sprachanleitung lädt hier das Modell der gewählten
     * Stimme (idempotent; die Wahl setzt der Collector in init), ohne wird es freigegeben (S-45). Die
     * erste Ansage kommt frühestens 20 s nach dem Countdown und wartet sonst hinter dem Laden.
     * [entry]: frisch mit Countdown und Start-Gong, oder als Übergang ohne Countdown
     * ([MeditationEntry], Eigentümer 2026-11-25: ein Bogen statt zweier Abläufe). [afterBreath]: die
     * Atemübung davor; ihr Logbuch-Eintrag bekommt die Stille („Atmen → Stille“, ein Eintrag).
     */
    fun start(config: MeditationConfig, entry: MeditationEntry = MeditationEntry.FRESH, afterBreath: LoggedBreath? = null) {
        if (config.speech) audio.prepareSpeech() else audio.releaseSpeech()
        logEndedEarly() // eine laufende Sitzung wird ersetzt, nicht spurlos verworfen
        after = afterBreath
        runnerJob?.cancel()
        finishing = false
        // „Nochmal“/neuer Start: Ein noch klingender End-Gong blendet kurz aus, statt durch den
        // Countdown zu klingen (wie die Atem-Session); der Fokus bis zum ersten Ton ist frei.
        audio.stopSpeech()
        audio.silenceGong()
        audio.abandonFocus()
        audio.setMuted(false) // neue Sitzung startet unstumm
        currentConfig = config
        totalMs = if (config.mode == MeditationMode.TIMED) config.minutes * 60_000L else 0L
        gongIntervalMs = (config.gongEveryMin ?: 0) * 60_000L
        nextGongAtMs = if (gongIntervalMs > 0L) gongIntervalMs else Long.MAX_VALUE
        speechPlan = planMeditationSpeech(config.mode, totalMs, random, config.bodyScan, config.sleepEnding).iterator()
        _sleepEnding.value = config.sleepEnding
        nextSpeech = null
        resumeRemainingMs = null
        resumeElapsedMs = null
        finishedEntryId = null
        startedAtEpochMs = System.currentTimeMillis()
        clock.reset()
        val fresh = entry == MeditationEntry.FRESH
        // Als Übergang beginnt die Stille sofort (kein „Gleich geht's los · 3“): Sie steht schon im
        // Lauf, die Zeit voll – so springt auch die Anzeige nicht über eine Vorbereitung.
        _state.value = if (fresh) {
            MeditationUiState(mode = config.mode, status = MeditationStatus.PREPARING, countdown = SessionTiming.COUNTDOWN_SECONDS)
        } else {
            MeditationUiState(mode = config.mode, status = MeditationStatus.RUNNING, remainingMs = totalMs)
        }.copy(afterExerciseId = afterBreath?.exerciseId)
        // Foreground-Service startet die Dauer-Notification und hält den Prozess wach.
        service.start()
        // Kopfhörer abgezogen: stumm wie bei Fokusverlust, die Meditation läuft weiter (S-48).
        audio.watchUnplug(::muteOnUnplug)
        launchActive(fromResume = false, entry = entry)
    }

    fun pause() {
        // Läuft bereits der Abschluss (Timer natürlich ausgelaufen), Pause ignorieren – sonst
        // würde der finish()-Job mitten in Gong/Logbuch abgebrochen („0:00 · Pausiert“-Hänger,
        // bei Resume Doppel-Gong/-Eintrag).
        if (finishing) return
        if (_state.value.status != MeditationStatus.RUNNING) return
        runnerJob?.cancel()
        clock.accrue() // aktive Zeit bis zum Pausenzeitpunkt banken, bevor die Uhr einfriert
        if (currentConfig.mode == MeditationMode.TIMED) {
            resumeRemainingMs = _state.value.remainingMs
        } else {
            resumeElapsedMs = _state.value.elapsedMs
        }
        audio.stopSpeech()
        // Fokus während der Pause abgeben, damit fremde Medien nicht dauerhaft gedämpft bleiben;
        // nach resume() fordert ihn der nächste Gong bzw. die nächste Ansage wieder an.
        audio.abandonFocus()
        _state.update { it.copy(status = MeditationStatus.PAUSED) }
    }

    fun resume() {
        if (_state.value.status != MeditationStatus.PAUSED) return
        _state.update { it.copy(status = MeditationStatus.RUNNING) }
        launchActive(fromResume = true, entry = MeditationEntry.FRESH)
    }

    /**
     * „Beenden“ (Overlay, Benachrichtigung) nach der Regel in [SessionTiming.MIN_LOG_MS], für Timer
     * und offene Sitzung gleich: RUNNING/PAUSED ab einer Minute aktiver Zeit → regulärer Abschluss
     * (End-Gong, Logbuch, Ende-Screen); darunter, im Countdown oder vom Ende-Screen → Abbruch bzw.
     * Rückkehr in die Auswahl. Ein bereits FINISHED-Zustand wird nur verworfen (kein erneutes
     * finish() → keine Doppel-Einträge/-Gongs).
     */
    fun end() {
        val status = _state.value.status
        val live = status == MeditationStatus.RUNNING || status == MeditationStatus.PAUSED
        if (live && activeMsNow() >= SessionTiming.MIN_LOG_MS) finishNow() else abort()
    }

    /**
     * Ersetzt durch eine Atemübung: still beenden, ohne End-Gong und Ende-Screen; ab einer Minute
     * aktiver Zeit steht die Sitzung trotzdem im Logbuch ([SessionTiming.MIN_LOG_MS]).
     */
    fun discard() {
        logEndedEarly()
        abort()
    }

    private fun abort() {
        runnerJob?.cancel()
        finishing = false
        audio.stopSpeech()
        audio.abandonFocus()
        resumeRemainingMs = null
        resumeElapsedMs = null
        finishedEntryId = null
        after = null
        // Zuerst IDLE setzen, dann Service/Notification entfernen: So kann der Notification-
        // Collector im Service (er überspringt IDLE) nach unserem cancel() nichts mehr nachposten.
        _state.value = MeditationUiState()
        _sleepEnding.value = false
        audio.watchUnplug(null)
        audio.releaseSpeech()
        service.stop()
    }

    /** Aktive Zeit bis jetzt; im Lauf wird bis zu diesem Moment nachgebucht (die Pause hat schon gebucht). */
    private fun activeMsNow(): Long {
        if (_state.value.status == MeditationStatus.RUNNING) clock.accrue()
        return clock.activeMs
    }

    /** Laufende, nicht schon abschließende Sitzung ab [SessionTiming.MIN_LOG_MS] ins Logbuch (ohne Gong). */
    private fun logEndedEarly() {
        val status = _state.value.status
        if (finishing || (status != MeditationStatus.RUNNING && status != MeditationStatus.PAUSED)) return
        if (activeMsNow() < SessionTiming.MIN_LOG_MS) return
        val entry = logEntry()
        val link = after
        scope.launch { record(entry, link) }
    }

    /**
     * Schreibt die Sitzung ins Logbuch und gibt die Id des Eintrags zurück: nach einer Atemübung
     * ([link]) an deren Eintrag angehängt („Atmen → Stille“, Dauer und Stille wachsen), sonst – auch
     * wenn jener Eintrag fehlt oder nicht rechtzeitig kommt – als eigener Eintrag „Meditation“.
     */
    private suspend fun record(entry: SessionLogEntry, link: LoggedBreath?): Long {
        val breathId = link?.let { withTimeoutOrNull(LINK_WAIT_MS) { it.entryId.await() } }
        if (breathId != null && logbook.addSilence(breathId, entry.durationMs)) return breathId
        return logbook.append(entry)
    }

    private fun logEntry() = SessionLogEntry(
        exerciseId = MEDITATION_ID,
        exerciseName = MEDITATION_NAME,
        family = null,
        startedAtEpochMs = startedAtEpochMs,
        durationMs = clock.activeMs,
        roundsCompleted = 0,
        kind = SessionKind.MEDITATION,
    )

    private fun finishNow() {
        if (finishing) return
        finishing = true
        runnerJob?.cancel()
        runnerJob = launchGuarded { finish() }
    }

    /**
     * Startet den Ablauf-Job. Ein unbehandelter Fehler darin beendet die Sitzung, statt sie in
     * RUNNING hängen zu lassen (S-47): Zustand IDLE, Service-Halter frei, Modell und Empfänger
     * abgemeldet; der Fehler geht danach weiter an `UncaughtErrors` (supervisedScope).
     */
    private fun launchGuarded(block: suspend CoroutineScope.() -> Unit): Job = scope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            if (runnerJob === coroutineContext[Job]) runnerJob = null // sich selbst nicht abbrechen
            abort()
            throw e
        }
    }

    private fun launchActive(fromResume: Boolean, entry: MeditationEntry) {
        runnerJob = launchGuarded {
            // Kein Fokus vorab: Gong und Ansage fordern ihn an, wenn sie klingen – im Countdown und
            // bis zum ersten Ton bleiben fremde Medien ungeduckt (AUDIO-02).
            if (!fromResume) {
                if (entry == MeditationEntry.FRESH) runCountdown()
                // Start-Gong nach dem Countdown; beim Übergang nur, wenn nicht noch der Abschluss-Gong
                // der Atemübung klingt – der ist dann zugleich der Beginn der Stille (ein Gong, nicht zwei).
                if (currentConfig.startEndGong && entry != MeditationEntry.ON_BREATH_GONG) audio.gong()
            }
            val cfg = currentConfig
            clock.resume() // Pausen zählen nicht zur aktiven Zeit
            coroutineScope {
                // Intervall-Gongs laufen in der Haupt-Tick-Schleife (maybeGong), nicht als
                // eigener Loop – so bleiben sie an der aktiven Zeit verankert und driften nicht.
                val speechJob = if (cfg.speech && speechAvailable.value) {
                    launch { speechLoop(fromResume) }
                } else {
                    null
                }
                if (cfg.mode == MeditationMode.TIMED) {
                    runTimed()
                    speechJob?.cancel()
                } else {
                    runFree() // läuft bis zum Abbruch/Beenden (Job-Cancel)
                }
            }
            // Nur der TIMED-Modus endet von selbst; FREE endet über finishNow().
            // finishing SOFORT setzen (nicht erst in finish()): sperrt pause() gegen den Race
            // „Pause-Tipp im Moment des natürlichen Endes“.
            if (cfg.mode == MeditationMode.TIMED) {
                finishing = true
                finish()
            }
        }
    }

    private suspend fun runCountdown() = clock.countdown { n ->
        _state.update { it.copy(status = MeditationStatus.PREPARING, countdown = n) }
    }

    private suspend fun runTimed() {
        val remaining = resumeRemainingMs ?: totalMs
        resumeRemainingMs = null
        val deadline = clock.now() + remaining
        while (true) {
            val left = deadline - clock.now()
            if (left <= 0L) break
            clock.accrue()
            maybeGong()
            _state.update {
                it.copy(
                    status = MeditationStatus.RUNNING,
                    remainingMs = left,
                    elapsedMs = totalMs - left,
                )
            }
            delay(min(left, SessionTiming.FRAME_MS))
        }
        _state.update { it.copy(remainingMs = 0L, elapsedMs = totalMs) }
    }

    private suspend fun runFree() {
        val startElapsed = resumeElapsedMs ?: 0L
        resumeElapsedMs = null
        val base = clock.now() - startElapsed
        while (true) {
            clock.accrue()
            maybeGong()
            _state.update {
                it.copy(
                    status = MeditationStatus.RUNNING,
                    elapsedMs = clock.now() - base,
                )
            }
            delay(TICK_MS)
        }
    }

    /**
     * Intervall-Gong an der aktiven (pausenbereinigten) Zeit: feuert, sobald die aktive Zeit ([SessionClock.activeMs])
     * die nächste n·[gongIntervalMs]-Marke erreicht. Im TIMED-Modus nicht am/hinter dem Ende
     * (dort übernimmt der End-Gong). Pausen driften dadurch nicht mehr.
     */
    private fun maybeGong() {
        if (gongIntervalMs <= 0L) return
        while (clock.activeMs >= nextGongAtMs) {
            // Am Ende übernimmt der End-Gong; „Zum Einschlafen“: die letzten Minuten ohne Intervall-Gong.
            val quietFrom = if (currentConfig.sleepEnding) totalMs - SLEEP_QUIET_MS else totalMs
            if (currentConfig.mode == MeditationMode.TIMED && nextGongAtMs >= quietFrom) {
                nextGongAtMs = Long.MAX_VALUE
                break
            }
            audio.gong()
            nextGongAtMs += gongIntervalMs
        }
    }

    /**
     * Sprachanleitung nach dem Plan der Sitzung ([planMeditationSpeech]: Ankommen, Mitte, Ausklang),
     * an der aktiven Zeit verankert wie der Intervall-Gong. Die Pause bricht diesen Job ab; die
     * nächste Ansage bleibt in [nextSpeech] stehen und kommt nach dem Weiter frühestens
     * [RESUME_QUIET_MS] später, nie sofort.
     */
    private suspend fun speechLoop(fromResume: Boolean) {
        val plan = speechPlan ?: return
        val earliest = if (fromResume) clock.activeMs + RESUME_QUIET_MS else 0L
        while (true) {
            val cue = nextSpeech ?: (if (plan.hasNext()) plan.next() else return).also { nextSpeech = it }
            val at = maxOf(cue.atMs, earliest)
            while (clock.activeMs < at) delay(SPEECH_POLL_MS)
            audio.speak(cue.text)
            nextSpeech = null
        }
    }

    private suspend fun finish() {
        // Aus der Pause beendet: pause() hat die aktive Zeit bereits gebankt – nicht erneut
        // (sonst würde die gesamte Pausendauer als Meditationszeit mitgezählt).
        if (_state.value.status != MeditationStatus.PAUSED) clock.accrue()
        audio.stopSpeech() // eine ggf. noch laufende Ansage nicht über den End-Gong sprechen lassen
        // „Zum Einschlafen“ endet ohne End-Gong (kein Wecken), sonst fordert er den Fokus selbst an (auch aus der Pause).
        val endGong = currentConfig.startEndGong && !currentConfig.sleepEnding
        if (endGong) audio.gong()
        // Hierher kommen nur der natürlich abgelaufene Timer und ein Beenden ab einer Minute (end()):
        // beide zählen nach der Logbuch-Regel ([SessionTiming.MIN_LOG_MS]).
        finishedEntryId = record(logEntry(), after)
        // Die Bilanz am Ende zeigt dieselbe aktive Zeit, die ins Logbuch geht (nicht die Sollzeit).
        _state.update {
            it.copy(status = MeditationStatus.FINISHED, remainingMs = 0L, elapsedMs = clock.activeMs, feelingOptions = Feeling.CALM_SCALE)
        }
        // Foreground-Service erst NACH dem Ausklingen des Gongs beenden, damit er auch bei
        // gesperrtem Bildschirm nicht abgeschnitten wird; ohne End-Gong entfällt die Wartezeit.
        if (endGong) delay(audio.gongTotalMs() + ToneCuePlayer.GONG_END_RESERVE_MS)
        audio.abandonFocus()
        audio.watchUnplug(null)
        audio.releaseSpeech()
        service.stop()
    }

    companion object {
        /**
         * Kennung/Name der Meditation im Logbuch: stabiler Schlüssel der gespeicherten Einträge
         * (Gruppierung, Serie), deshalb nicht übersetzen (App ist deutschsprachig).
         */
        private const val MEDITATION_ID = "meditation"
        private const val MEDITATION_NAME = "Meditation"

        /** Stoppuhr-Tick im FREE-Modus (5 fps genügt für Sekundenanzeige). */
        private const val TICK_MS = 200L

        /** Nach dem Weiter aus der Pause so lange Ruhe, bevor die nächste Ansage kommt. */
        private const val RESUME_QUIET_MS = 15_000L

        /** Wie oft die Sprachanleitung auf die aktive Zeit schaut. */
        private const val SPEECH_POLL_MS = 250L

        /** So lange wartet die Stille höchstens auf den Eintrag der Atemübung davor (sonst eigener Eintrag). */
        private const val LINK_WAIT_MS = 5_000L
    }
}

/**
 * Wie eine Meditation beginnt (Eigentümer 2026-11-25, „Atmen, das in Stille mündet“): [FRESH] im Tab
 * und bei „Nochmal“ mit Countdown und Start-Gong; als Übergang nach einer Atemübung
 * ([SilenceAfterBreath]) ohne Countdown – mit eigenem Start-Gong ([HANDOVER]) oder, solange der
 * Abschluss-Gong der Atemübung noch klingt, ohne ([ON_BREATH_GONG]): Er ist dann der Beginn der Stille.
 */
enum class MeditationEntry { FRESH, HANDOVER, ON_BREATH_GONG }

/** Die Audio-Bausteine, die der [MeditationController] braucht; in der App der [MeditationAudioCoordinator]. */
interface MeditationAudio {
    val speechAvailable: StateFlow<Boolean>
    val piperReady: StateFlow<Boolean>

    /** System-TTS anbinden (für [speechAvailable]), ohne ein Sprachmodell zu laden. */
    fun checkSpeech()

    /** Für eine Meditation mit Sprache: auch das Modell der aktiven Stimme laden. */
    fun prepareSpeech()

    /** Modell der neuronalen Stimme freigeben; die Wahl bleibt. */
    fun releaseSpeech()

    /** Kopfhörer abgezogen ([onUnplugged]) melden; null meldet ab. Nur während einer Meditation. */
    fun watchUnplug(onUnplugged: (() -> Unit)?)

    fun setActiveVoice(voiceId: String?)
    fun isActiveVoice(voiceId: String): Boolean
    fun deleteVoice(voiceId: String)
    fun updateVolume(volume: ToneVolume)
    fun setGongLong(long: Boolean)
    fun gongTotalMs(): Int
    fun setMuted(value: Boolean)
    fun abandonFocus()

    /** Gong spielen; fordert den Audio-Fokus selbst an (nicht stumm, nicht verloren). */
    fun gong()
    fun silenceGong()
    fun speak(text: String)
    fun stopSpeech()
}

/** Start und Ende des Foreground-Service eines Ablaufs; in der App ein Halter aus [PlaybackServiceLinks]. */
interface ForegroundLink {
    fun start()
    fun stop()
}
