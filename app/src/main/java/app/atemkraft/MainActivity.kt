package app.atemkraft

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import app.atemkraft.playback.PlaybackService

class MainActivity : ComponentActivity() {
    /** Tipp auf die Sitzungs-Benachrichtigung öffnet das Vollbild (nur die feste Aktion zählt, SEC-PLAT-02). */
    private val openSession = mutableStateOf(false)

    /** „Beenden“ in der Benachrichtigung: pausieren und fragen (G4; nur die feste Aktion zählt, SEC-PLAT-02). */
    private val askStop = mutableStateOf(false)

    /** Der Raum ist vollständig (Gruß, Vorschlag, „Zuletzt“): Das Startfenster darf gehen ([holdStartWindow]). */
    private var raumReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App ist dark-only: Systemleisten-Icons immer hell, unabhängig vom System-Hell/Dunkel-Modus.
        // Ohne expliziten Style würden sie im hellen System-Modus dunkel auf dunklem Grund gezeichnet.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // App-Shortcut (Long-Press auf das Icon): nur die Aktion zählt, geprüft gegen feste Konstanten
        // (AppShortcut.fromAction, SEC-PLAT-02); nach dem Drehen nicht noch einmal.
        val shortcut = if (savedInstanceState == null) AppShortcut.fromAction(intent?.action) else null
        // Aus „Zuletzt verwendet“ kommt der alte Start-Intent wieder (etwa „Beenden“ der Benachrichtigung): Er pausiert und fragt
        // nicht noch einmal eine Übung, die inzwischen läuft.
        val fromHistory = ((intent?.flags ?: 0) and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0
        if (savedInstanceState == null && !fromHistory) {
            openSession.value = intent?.action == PlaybackService.ACTION_OPEN_SESSION
            askStop.value = intent?.action == PlaybackService.ACTION_ASK_STOP
        }
        // Auch beim Wiederherstellen: Nach einem Prozesstod (E-9) beginnt der Raum ebenso leer, und der Lauf kommt dazu.
        holdStartWindow()
        setContent {
            // Oberfläche „Atemraum“ (seit dem Umschalten, Phase 5): Raum statt Tabs. Shortcuts nach
            // navigation §6; „Zuletzt“ und die Erinnerung landen im Raum (E-4 offen).
            AtemraumApp(
                openSession = openSession.value,
                onConsumeOpenSession = {
                    openSession.value = false
                    askStop.value = false
                },
                shortcut = shortcut,
                askStop = askStop.value,
                onRaumReady = ::onRaumReady,
            )
        }
    }

    /**
     * Kaltstart ohne Sprung (UX-Prüfung 2026-12-02, Befund 9; S-66): Das Startfenster (Nacht, wie der Raum) bleibt stehen, bis der
     * Raum zum ersten Mal vollständig ist und ein nach einem Prozesstod wieder angebotener Lauf im Vollbild steht – sonst käme zuerst
     * ein Raum ohne Vorschlag, und ein paar Bilder später spränge der Inhalt herein. Bei jedem Entstehen der Activity, auch
     * wiederhergestellt (nach dem Drehen ist alles schon da, und es geht sofort). Ohne Bibliothek: Android zeichnet nicht, solange der Listener nein sagt (der Weg der Plattform-Doku zum Startbildschirm);
     * nach [START_HOLD_MAX_MS] zeichnet es in jedem Fall, damit ein langsamer Speicher nie einen Hänger macht.
     */
    private fun holdStartWindow() {
        val content = findViewById<View>(android.R.id.content)
        // Echte Zeit, nicht die Uhr des Loopers: Die Obergrenze gilt auch, wenn sonst nichts geschieht.
        val since = System.nanoTime()
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val go = raumReady || System.nanoTime() - since >= START_HOLD_MAX_MS * NANOS_PER_MS
                    if (go) content.viewTreeObserver.removeOnPreDrawListener(this)
                    return go
                }
            },
        )
    }

    /** Der Raum steht vollständig: Startfenster freigeben und melden, dass der Start fertig ist (`am start -W`, R-PERF). */
    private fun onRaumReady() {
        if (raumReady) return
        raumReady = true
        reportFullyDrawn()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        when (intent.action) {
            PlaybackService.ACTION_OPEN_SESSION -> openSession.value = true
            PlaybackService.ACTION_ASK_STOP -> askStop.value = true
        }
    }

    override fun onDestroy() {
        // Endgültig vorbei (Shortcut, Erinnerung mit CLEAR_TASK, Zurück im Raum), nicht beim Drehen:
        // Ein ungespeicherter Entwurf im Editor wird zur Nachfrage (F-01).
        if (isFinishing) (application as AtemkraftApplication).container.editorDrafts.finished()
        super.onDestroy()
    }

    private companion object {
        /** Höchstens so lange hält die App das Startfenster ([holdStartWindow]); danach zeigt sie, was sie hat. */
        const val START_HOLD_MAX_MS = 800L
        const val NANOS_PER_MS = 1_000_000L
    }
}
