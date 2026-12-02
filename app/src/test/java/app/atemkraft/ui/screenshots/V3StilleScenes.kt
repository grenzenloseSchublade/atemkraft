package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.StilleActions
import app.atemkraft.ui.ablauf.StilleScreen
import app.atemkraft.ui.ablauf.StilleSheet
import app.atemkraft.ui.ablauf.StilleUiState
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 2 (Stille einrichten RN-23, Klang & Stimme RN-24, Ton und Welle RN-50 #stille)
 * für die Gates des [ScreenshotHarness], mit den Prototyp-Daten der Tafeln (RN-NOTIZEN: 20 min, Gong
 * alle 10 min, Body-Scan, Stimme Thorsten). Kein Referenzbild: Die Vorschau ändert sich bis zur Abnahme.
 */
internal object V3Stille {
    /** RN-23/RN-24 #normal: 20 min, Gong regelmäßig alle 10 min, Body-Scan mit Thorsten. */
    val chosen = StilleUiState(
        config = MeditationConfig(minutes = 20, gongEveryMin = 10, speech = true, bodyScan = true),
        gongIntervalMin = 10,
        speechAvailable = true,
        voiceName = "Thorsten",
        loaded = true,
    )

    /** „∞ offen“ mit „Vorher atmen“ 3 min: Mitte „∞ · offen, zählt hoch“, Lineal leise, Start „· ab ca. 3 min“. */
    val open = chosen.copy(config = chosen.config.copy(mode = MeditationMode.FREE, breathBeforeMinutes = 3))

    /** RN-24 #ohne: Gong aus, keine Stimme auf dem Gerät, Ende „Zum Einschlafen“ – die Gründe stehen daneben. */
    val without = StilleUiState(
        config = MeditationConfig(minutes = 20, startEndGong = false, speech = true, sleepEnding = true),
        loaded = true,
    )

    val actions = StilleActions(
        onBack = {},
        onBegin = {},
        onMinutes = {},
        onOpen = {},
        onSnap = {},
        onGong = {},
        onInterval = {},
        onGuide = {},
        onBreathBefore = {},
        onSleepEnding = {},
        onVoices = {},
        onVolume = {},
        onGongLong = {},
        onPreviewGong = {},
    )
}

/** „Stille einrichten“ mit [sheet] offen; mit [running] die Mini-Leiste einer laufenden Übung darunter. */
@Composable
internal fun V3StilleScene(state: StilleUiState, sheet: StilleSheet = StilleSheet.NONE, running: Boolean = false) {
    AtemraumTheme {
        StilleScreen(
            state = state,
            actions = V3Stille.actions,
            fromMore = false,
            miniBar = { if (running) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            initialSheet = sheet,
        )
    }
}
