package app.atemkraft.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.feature.editor.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.CautionButton
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Was der Editor auslöst; Wege, Speichern und Beginnen gehören ViewModel und Schale. [onBack] verlässt ihn bewusst (ohne
 * ungespeicherten Entwurf oder nach „Verwerfen“, [onDiscard]); [onMissing] geht zurück, wenn es das Muster nicht (mehr)
 * gibt. [onSave] ist die Diskette (der Editor bleibt, das Muster ist danach ein bestehendes), [onSaveAndLeave] „Speichern“
 * im Dialog (die Schale ersetzt den Editor durch die Muster-Tafel). [onFlush] schreibt Ausstehendes, wenn die App in den
 * Hintergrund geht. [onStart] beginnt genau, was dasteht; [onLore] öffnet die Yoga-Lehre bei einer Karte.
 */
@Immutable
class EditorActions(
    val onBack: () -> Unit,
    val onMissing: () -> Unit,
    val onSelect: (Int) -> Unit,
    val onSeconds: (index: Int, seconds: Int) -> Unit,
    val onAdd: (FreePhaseType) -> Unit,
    val onRemove: (Int) -> Unit,
    val onMinutes: (Int) -> Unit,
    val onSilence: (Int) -> Unit,
    val onSave: () -> Unit,
    val onSaveAndLeave: () -> Unit,
    val onDiscard: () -> Unit,
    val onFlush: () -> Unit,
    val onStart: () -> Unit,
    val onLore: (String) -> Unit,
)

/** Womit der Editor beim Öffnen steht (Seitenzustand, für die Szenen): die Nachfrage „Muster speichern?“ offen. */
@Immutable
data class EditorInitial(val leaveAsk: Boolean = false)

/**
 * Muster-Editor (Seitentyp Werkzeug, Tafel RN-27): oben der Kopf mit Zurück ([back], bei der Tafel mit ihrem Namen
 * [plateName]), dem Namen des Musters (Laufschrift; `paneTitle` bleibt „Muster-Editor“, sonst kündigte jede neue Form eine
 * neue Seite an), „gespeichert“ (einmal angesagt) und im Entwurf der Diskette. Darunter die Infozeile, die Kurve, das
 * Werkzeug, der Hinweis „intensiv“, der Ablauf, „Danach Stille“ und die Lehre; fest unten die Startleiste mit Dauer und
 * „Beginnen“ und die Mini-Leiste ([miniBar]). Quer (niedriges Fenster, RN-40): links Kopf, Infozeile und Kurve, rechts
 * Werkzeug und Ablauf mit der Startleiste; beide Spalten scrollen für sich.
 *
 * Zurück (Pfeil, Geste) fragt nur bei einem geänderten Entwurf nach („Muster speichern?“, RN-51 #speichern: Speichern,
 * Weiter bearbeiten, Verwerfen); sonst ist kein `BackHandler` aktiv und Predictive Back bleibt ungestört (MUSTER-14).
 * Geht die App in den Hintergrund, schreibt ein bestehendes Muster, was aussteht ([EditorActions.onFlush]).
 */
@Composable
fun EditorScreen(
    state: EditorUiState,
    actions: EditorActions,
    back: EditorBack,
    miniBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    plateName: String? = null,
    scrollState: ScrollState = rememberScrollState(),
    initial: EditorInitial = EditorInitial(),
) {
    val onMissing by rememberUpdatedState(actions.onMissing)
    if (state is EditorUiState.Missing) {
        LaunchedEffect(Unit) { onMissing() }
        return
    }
    val ready = state as? EditorUiState.Ready
    var leaveAsk by rememberSaveable { mutableStateOf(initial.leaveAsk) }
    val unsaved = ready?.edit?.unsavedChanges == true
    // Zurück fragt nur bei einem geänderten Entwurf; sonst bleibt Predictive Back ungestört (MUSTER-14).
    BackHandler(enabled = unsaved) { leaveAsk = true }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { actions.onFlush() }
    val backDescription = when {
        unsaved -> stringResource(R.string.editor_back_ask)
        back == EditorBack.PLATE -> stringResource(R.string.editor_back_plate, plateName.orEmpty())
        back == EditorBack.LIST -> stringResource(R.string.editor_back_list)
        else -> stringResource(R.string.editor_back_mine)
    }
    val title = when (state) {
        is EditorUiState.Ready -> state.edit.savedName
        is EditorUiState.Loading -> state.title.orEmpty()
        EditorUiState.Missing -> ""
    }
    val header: @Composable () -> Unit = {
        PageHeader(
            title = title,
            onBack = { if (unsaved) leaveAsk = true else actions.onBack() },
            backDescription = backDescription,
            paneTitle = stringResource(R.string.editor_pane),
            action = ready?.let { r -> { HeaderStatus(r, actions.onSave) } },
        )
    }
    BoxWithConstraints(modifier.fillMaxSize().background(AtemColors.Night)) {
        val landscape = maxWidth > maxHeight && maxHeight < AtemDimens.CompactHeightMax
        Column(Modifier.fillMaxSize()) {
            if (ready == null) {
                header()
                Column(Modifier.weight(1f)) {}
            } else if (landscape) {
                val sideScroll = rememberScrollState()
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.weight(SIDE_WEIGHT).fillMaxHeight()) {
                        header()
                        Column(Modifier.weight(1f).verticalScroll(sideScroll)) { CurvePart(ready, actions) }
                    }
                    Column(Modifier.weight(1f - SIDE_WEIGHT).fillMaxHeight()) {
                        Column(Modifier.weight(1f).verticalScroll(scrollState)) { ToolPart(ready, actions) }
                        EditorStartBar(ready, actions)
                    }
                }
            } else {
                header()
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(ContentWidth) {
                        CurvePart(ready, actions)
                        ToolPart(ready, actions)
                    }
                }
                Column(ContentWidth.align(Alignment.CenterHorizontally)) { EditorStartBar(ready, actions) }
            }
            miniBar()
        }
    }
    if (ready != null && leaveAsk) {
        LeaveDialog(
            name = ready.edit.savedName,
            onSave = {
                leaveAsk = false
                actions.onSaveAndLeave()
            },
            onContinue = { leaveAsk = false },
            onDiscard = {
                leaveAsk = false
                actions.onDiscard()
            },
        )
    }
}

/** Infozeile und Kurve (quer die linke Spalte). */
@Composable
private fun ColumnScope.CurvePart(ready: EditorUiState.Ready, actions: EditorActions) {
    InfoLine(ready)
    Column(Modifier.fillMaxWidth().background(AtemColors.Surface1).padding(vertical = AtemDimens.GapSmall)) {
        EditorCurve(
            pattern = ready.edit.pattern,
            selected = ready.edit.selected,
            onSelect = actions.onSelect,
            onChangeSeconds = actions.onSeconds,
        )
    }
}

/** Werkzeug, Hinweis, Ablauf, „Danach Stille“ und Lehre (quer die rechte Spalte). */
@Composable
private fun ColumnScope.ToolPart(ready: EditorUiState.Ready, actions: EditorActions) {
    Tools(ready.edit, actions)
    IntenseSection(ready)
    SequenceSection(ready.edit, actions.onSelect)
    SilenceSection(ready, actions.onSilence)
    LoreSectionView(ready.exercise, actions.onLore)
}

/**
 * Kopf rechts: „gespeichert“, sobald der Stand geschrieben ist (beim ersten Schreiben der Sitzung einmal angesagt,
 * danach still – sonst spräche TalkBack nach jedem Zug), im Entwurf die Diskette „In „Meins“ speichern“.
 */
@Composable
private fun HeaderStatus(ready: EditorUiState.Ready, onSave: () -> Unit) {
    val edit = ready.edit
    if (edit.saved) {
        Text(
            stringResource(R.string.editor_saved),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier
                .padding(end = AtemDimens.GapSmall)
                .semantics { if (edit.announceSaved) liveRegion = LiveRegionMode.Polite },
        )
    }
    if (ready.draft) AtemIconButton(icon = AtemIcons.Save, contentDescription = stringResource(R.string.editor_save), onClick = onSave, tint = AtemColors.Text)
}

/**
 * „Muster speichern?“ (RN-51 #speichern, alertdialog): was verloren ginge, dann drei Wege – „Speichern“ (Glut, die
 * Muster-Tafel ersetzt den Editor), „Weiter bearbeiten“ (auch Wegtippen und Zurück) und zuletzt „Verwerfen“ in Warnfarbe
 * mit Zeichen, nicht an der Stelle eines „Abbrechen“ (KL-9, AB-08).
 */
@Composable
internal fun LeaveDialog(name: String, onSave: () -> Unit, onContinue: () -> Unit, onDiscard: () -> Unit) {
    val title = stringResource(R.string.editor_leave_title)
    AlertDialog(
        onDismissRequest = onContinue,
        modifier = Modifier.semantics { paneTitle = title },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = { Text(stringResource(R.string.editor_leave_text, name), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2) },
        confirmButton = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
                PrimaryButton(stringResource(R.string.editor_leave_save), onClick = onSave, full = true)
                SecondaryButton(stringResource(R.string.editor_leave_continue), onClick = onContinue, full = true)
                CautionButton(
                    stringResource(R.string.editor_leave_discard),
                    onClick = onDiscard,
                    spoken = stringResource(R.string.editor_leave_discard_spoken, name),
                    full = true,
                )
            }
        },
        containerColor = AtemColors.Surface2,
        titleContentColor = AtemColors.Text,
        textContentColor = AtemColors.Text,
    )
}

/** Höchstens Lesebreite, mittig (Tablet). */
private val ContentWidth = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

/** Quer: Anteil der linken Spalte (Kopf, Infozeile, Kurve). */
private const val SIDE_WEIGHT = 0.5f
