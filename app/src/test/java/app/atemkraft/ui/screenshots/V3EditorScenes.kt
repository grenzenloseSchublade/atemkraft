package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.PatternEdit
import app.atemkraft.data.PatternNames
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.ui.SilentPreviewSound
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.editor.EditorActions
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.editor.EditorInitial
import app.atemkraft.ui.editor.EditorPreviewInputs
import app.atemkraft.ui.editor.EditorScreen
import app.atemkraft.ui.editor.EditorUiState
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 5, Pakete P3 und P4 (Muster-Editor RN-27, Startpunkt RN-28/RN-52, Dialoge RN-51) für die Gates des
 * [ScreenshotHarness], mit den Prototyp-Daten der Tafeln: ein neues Muster 4 · 12 · 8 („Langes Halten“, intensiv, Halten
 * voll gewählt), Abendwelle 4 · 8 beim Bearbeiten (gespeichert, 10 min, Ausatmen gewählt; geändert mit ↺ und nach dem
 * Zurücksetzen, F16), nach dem Startpunkt 4-7-8 mit „Rückgängig“ und zwölf Phasen an der Grenze. Kein Referenzbild.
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

    /** RN-51 #rueckgaengig: aus 4 · 12 · 8 wird der Startpunkt 4-7-8, „Rückgängig“ holt den Ablauf davor. */
    val undo = EditorUiState.Ready(
        PatternEdit.new(PatternNames::formName, hold).applyTemplate(FreePatternTemplates.all.first { it.label == "4-7-8" }),
        silenceDefault = 0,
        silenceChoice = null,
        askFirst = false,
    )

    /**
     * F16: Abendwelle geändert und schon selbst gespeichert – der vollste Kopf eines bestehenden Musters („gespeichert“,
     * ↺, ▦).
     */
    val changed = EditorUiState.Ready(
        PatternEdit.forEdit(PatternNames::formName, id = 7L, pattern = wave, minutes = 10, name = "Abendwelle").setSeconds(1, 9).withMinutes(12).let { it.markSaved(7L, it.draft()) },
        silenceDefault = 0,
        silenceChoice = 5,
        askFirst = false,
    )

    /** F16: nach „Zurücksetzen“ steht alles wie beim Öffnen, darunter „Alles wie beim Öffnen. Rückgängig“. */
    val reverted = EditorUiState.Ready(changed.edit.revert(), silenceDefault = 0, silenceChoice = 5, askFirst = false)

    /** Zwölf Phasen (RN-51 #grenze): „+ Ein“ usw. gesperrt, die Grenze als Satz, die Kurve am engsten. */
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
        onPickStart = {},
        onTemplate = {},
        onUndo = {},
        onRename = {},
        onRevert = {},
    )
}

/**
 * Editor aus Meins bzw. von der Tafel ([plate]); mit [minimized] die Mini-Leiste; [initial] öffnet „Muster speichern?“,
 * das Blatt „Startpunkt“ oder „Name des Musters“ darüber bzw. hält die Vorschau an einer Stelle fest. Der Ton der
 * Vorschau ist stumm ([SilentPreviewSound]).
 */
@Composable
internal fun V3EditorScene(state: EditorUiState, plate: Boolean = false, minimized: Boolean = false, initial: EditorInitial = EditorInitial()) {
    AtemraumTheme {
        EditorScreen(
            state = state,
            actions = V3Editor.actions,
            back = if (plate) EditorBack.PLATE else EditorBack.MINE,
            plateName = "Abendwelle",
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            initial = initial,
            previewInputs = EditorPreviewInputs(soundOutput = { SilentPreviewSound }),
        )
    }
}
