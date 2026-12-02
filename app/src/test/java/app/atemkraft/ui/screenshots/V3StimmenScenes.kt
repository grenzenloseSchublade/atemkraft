package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.cue.tts.VoiceFailure
import app.atemkraft.data.ReminderSettings
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.einstellungen.ErinnerungActions
import app.atemkraft.ui.einstellungen.ErinnerungScreen
import app.atemkraft.ui.einstellungen.ErinnerungSystem
import app.atemkraft.ui.einstellungen.StimmenActions
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.StimmenScreen
import app.atemkraft.ui.einstellungen.StimmenUiState
import app.atemkraft.ui.theme.v3.AtemraumTheme
import java.time.DayOfWeek

/**
 * Szenen der Scheibe 7 P2 (Stimmen RN-33/RN-33b, Erinnerung RN-34, Uhrzeit RN-54, RN-42) für die Gates des
 * [ScreenshotHarness], mit den Prototyp-Daten der Tafeln (Thorsten gewählt, Miro lädt 40 %, Dii ohne Netz). Kein
 * Referenzbild: Die Vorschau ändert sich bis zur Abnahme.
 */
internal object V3Stimmen {
    private val none: Map<String, VoiceDownloadState> = VoiceCatalog.all.associate { it.id to VoiceDownloadState.NotDownloaded }

    /** RN-33: Thorsten gewählt, Miro lädt 40 %, Dii ohne Netz, Kerstin geladen, Ramona und Eva nicht geladen. */
    val tafel = StimmenUiState(
        states = none + mapOf(
            "thorsten" to VoiceDownloadState.Downloaded,
            "miro" to VoiceDownloadState.Downloading(0.4f),
            "dii" to VoiceDownloadState.Failed(VoiceFailure.NETWORK),
            "kerstin" to VoiceDownloadState.Downloaded,
        ),
        chosenId = "thorsten",
    )

    /** RN-42 „Stimme lädt nicht“: vorbereiten, entpacken, Speicher, beschädigt; dazu „fehlgeschlagen“, Gerätestimme gewählt. */
    val fehler = StimmenUiState(
        states = none + mapOf(
            "thorsten" to VoiceDownloadState.Failed(VoiceFailure.OTHER),
            "miro" to VoiceDownloadState.Downloading(0f, indeterminate = true),
            "dii" to VoiceDownloadState.Downloading(1f, extracting = true),
            "ramona" to VoiceDownloadState.Failed(VoiceFailure.STORAGE),
            "eva" to VoiceDownloadState.Failed(VoiceFailure.DAMAGED),
        ),
    )

    /** RN-42: keine deutsche Sprachausgabe auf dem Gerät, keine Stimme geladen. */
    val ohneSprache = StimmenUiState(states = none, speechAvailable = false)

    val actions = StimmenActions(onBack = {}, onSample = {}, onDownload = {}, onCancel = {}, onSelect = {}, onDelete = {})

    /** RN-34: an, 08:30, Mo bis Fr. */
    val an = ReminderSettings(enabled = true, minuteOfDay = 8 * 60 + 30, days = DayOfWeek.entries.toSet() - DayOfWeek.SATURDAY - DayOfWeek.SUNDAY)

    /** RN-34 ab Werk: aus, 08:00, jeden Tag – Uhrzeit und Tage gesperrt mit Grund. */
    val aus = ReminderSettings()

    val erinnerungActions = ErinnerungActions(onBack = {}, onEnabled = {}, onMinute = {}, onDay = { _, _ -> }, onSystemSettings = {})
}

/** Stimmen (RN-33) im Zustand [state]; [back] wie Zurück heißt (aus der Stille RN-33b), mit [running] die Mini-Leiste. */
@Composable
internal fun V3StimmenScene(state: StimmenUiState, back: StimmenBack = StimmenBack.SETTINGS, running: Boolean = false) {
    AtemraumTheme {
        StimmenScreen(
            state = state,
            actions = V3Stimmen.actions,
            back = back,
            miniBar = { if (running) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
    }
}

/** Erinnerung (RN-34) im Zustand [state] mit dem, was Android sagt ([system]); mit [timeOpen] das Blatt „Uhrzeit wählen“ (RN-54). */
@Composable
internal fun V3ErinnerungScene(state: ReminderSettings, system: ErinnerungSystem = ErinnerungSystem(), timeOpen: Boolean = false) {
    AtemraumTheme {
        ErinnerungScreen(
            state = state,
            system = system,
            actions = V3Stimmen.erinnerungActions,
            miniBar = {},
            timeOpenInitially = timeOpen,
        )
    }
}
