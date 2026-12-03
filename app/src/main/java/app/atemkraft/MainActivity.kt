package app.atemkraft

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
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
            )
        }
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
}
