package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.PatternEdit
import app.atemkraft.data.PatternNames
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.editor.EditorActions
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.editor.EditorInitial
import app.atemkraft.ui.editor.EditorScreen
import app.atemkraft.ui.editor.EditorUiState
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 5, Paket P3 (Muster-Editor RN-27, Dialog RN-51 #speichern) für die Gates des [ScreenshotHarness], mit
 * den Prototyp-Daten der Tafeln: ein neues Muster 4 · 12 · 8 („Langes Halten“, intensiv, Halten voll gewählt) und
 * Abendwelle 4 · 8 beim Bearbeiten (gespeichert, 10 min, Ausatmen gewählt). Kein Referenzbild.
 */
internal object V3Editor {
    private val hold = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 12), FreePhase(FreePhaseType.OUT, 8)))
    private val wave = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))

    /** Die meisten Phasen mit den längsten Wörtern: zwölf, je zwei Sekunden Halten zwischen den Stufen (Kurve eng). */
    private val crowded = FreePattern(
        List(4) { listOf(FreePhase(FreePhaseType.IN, 2), FreePhase(FreePhaseType.HOLD, 1), FreePhase(FreePhaseType.OUT, 2)) }.flatten(),
    )

    /** RN-27 #neu: aus dem Startpunkt, intensiv, vor dem Start kommt der Sicherheitshinweis; Stille aus. */
    val fresh = EditorUiState.Ready(PatternEdit.new(PatternNames::formName, hold).select(1), silenceDefault = 0, silenceChoice = null, askFirst = true)

    /** RN-27 #bearbeiten: Abendwelle, gespeichert, 10 min; „Danach Stille“ 5 min als eigene Wahl. */
    val editing = EditorUiState.Ready(
        PatternEdit.forEdit(PatternNames::formName, id = 7L, pattern = wave, minutes = 10, name = "Abendwelle").select(1),
        silenceDefault = 0,
        silenceChoice = 5,
        askFirst = false,
    )

    /** Zwölf Phasen: „+ Ein“ usw. gesperrt, die Kurve am engsten. */
    val full = EditorUiState.Ready(PatternEdit.new(PatternNames::formName, crowded).select(5), silenceDefault = 10, silenceChoice = null, askFirst = false)

    val actions = EditorActions(
        onBack = {},
        onMissing = {},
        onSelect = {},
        onSeconds = { _, _ -> },
        onAdd = {},
        onRemove = {},
        onMinutes = {},
        onSilence = {},
        onSave = {},
        onSaveAndLeave = {},
        onDiscard = {},
        onFlush = {},
        onStart = {},
        onLore = {},
    )
}

/** Editor aus Meins bzw. von der Tafel ([plate]); mit [minimized] die Mini-Leiste, mit [leaveAsk] „Muster speichern?“ darüber. */
@Composable
internal fun V3EditorScene(state: EditorUiState, plate: Boolean = false, minimized: Boolean = false, leaveAsk: Boolean = false) {
    AtemraumTheme {
        EditorScreen(
            state = state,
            actions = V3Editor.actions,
            back = if (plate) EditorBack.PLATE else EditorBack.MINE,
            plateName = "Abendwelle",
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            initial = EditorInitial(leaveAsk = leaveAsk),
        )
    }
}
