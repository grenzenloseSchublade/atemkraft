package app.atemkraft.ui.editor

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.runtime.remember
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
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.feature.editor.R
import app.atemkraft.playback.AppPreviewSoundOutput
import app.atemkraft.playback.PreviewSoundOutput
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.CautionButton
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.OnSurface
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Was der Editor auslöst; Wege, Speichern und Beginnen gehören ViewModel und Schale. [onBack] verlässt ihn bewusst (ohne
 * ungespeicherten Entwurf oder nach „Verwerfen“, [onDiscard]); [onMissing] geht zurück, wenn es das Muster nicht (mehr)
 * gibt. [onSave] ist die Diskette (der Editor bleibt, das Muster ist danach ein bestehendes), [onSaveAndLeave] „Speichern“
 * im Dialog (die Schale ersetzt den Editor durch die Muster-Tafel). [onFlush] schreibt Ausstehendes, wenn die App in den
 * Hintergrund geht. [onStart] beginnt genau, was dasteht; [onLore] öffnet die Yoga-Lehre bei einer Karte. [onPickStart]
 * wählt den Startpunkt eines neuen Musters (RN-52), [onTemplate] ersetzt den Ablauf durch einen Startpunkt (RN-28),
 * [onUndo] holt den Stand vor dem Startpunkt bzw. vor dem Zurücksetzen zurück, [onRename] übernimmt einen Namen (leer =
 * nach der Form). [onRevert] setzt nach der Nachfrage auf den Stand beim Öffnen zurück (F16).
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
    val onPickStart: (FreeTemplate) -> Unit,
    val onTemplate: (FreeTemplate) -> Unit,
    val onUndo: () -> Unit,
    val onRename: (String) -> Unit,
    val onRevert: () -> Unit,
)

/**
 * Was die Vorschau von außen braucht: die Klang-Einstellungen der App ([cueSettings]; Modus, Lautstärke, Zäsur), ob ein
 * Ablauf läuft, auch minimiert ([otherAudioActive]: dann still), ob das Vollbild über dem Editor liegt ([covered]: dann
 * hält sie an) und die Ton-Ausgabe ([soundOutput]; Szenen und Tests tauschen sie).
 */
@Immutable
class EditorPreviewInputs(
    val cueSettings: CueSettings = CueSettings(),
    val otherAudioActive: Boolean = false,
    val covered: Boolean = false,
    val soundOutput: (Context) -> PreviewSoundOutput = ::AppPreviewSoundOutput,
)

/**
 * Womit der Editor beim Öffnen steht (Seitenzustand, für die Szenen): die Nachfrage „Muster speichern?“ offen
 * ([leaveAsk]), das Blatt „Startpunkt“ ([startSheet]), „Name des Musters“ mit diesem Text ([renameText]), die Nachfrage
 * „Wie beim Öffnen?“ ([revertAsk]) oder die Vorschau an dieser Stelle des Atemzugs festgehalten ([previewAt], Sekunden).
 */
@Immutable
data class EditorInitial(
    val leaveAsk: Boolean = false,
    val revertAsk: Boolean = false,
    val startSheet: Boolean = false,
    val renameText: String? = null,
    val previewAt: Float? = null,
)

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
 *
 * Im Kopf (RN-27): Tipp auf den Namen benennt um (RN-51 #name), ▦ öffnet das Blatt „Startpunkt“ (RN-28); nach einem
 * Startpunkt steht unter der Infozeile „Startpunkt „X“ übernommen. Rückgängig“, bei 12 Phasen unter dem Werkzeug die
 * Grenze als Satz. Weicht der Stand von dem beim Öffnen ab, steht im Kopf ↺ (F16, wie 2.11 nur, wenn es etwas bewirkt):
 * nach der Nachfrage „Wie beim Öffnen?“ ([RevertDialog]) kommen Ablauf, Dauer und Name zurück, darunter „Alles wie beim
 * Öffnen. Rückgängig“. Ein neues Muster aus Meins beginnt mit dem Blatt „Startpunkt“ über einem leeren Editor
 * ([EditorUiState.Choosing], RN-52): Schließen führt zurück ([EditorActions.onBack]), nichts wird angelegt.
 *
 * Vorschau (Kurvenkarte unten): ▶ lässt einen Punkt in Echtzeit über die Kurve laufen, mit dem Ton der Übung
 * ([EditorPreviewInputs.cueSettings]; Schalter „Ton der Vorschau“); die Infozeile zeigt solange die Phase. Bei „Bewegung
 * reduzieren“ läuft kein Punkt, Phase und Ton bleiben. Still und angehalten: beim Ziehen, beim Startpunkt, beim Beginnen,
 * wenn das Vollbild darüberliegt, im Hintergrund, beim Verlassen; still auch neben einem laufenden Ablauf ([previewInputs]).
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
    previewInputs: EditorPreviewInputs = EditorPreviewInputs(),
) {
    val onMissing by rememberUpdatedState(actions.onMissing)
    if (state is EditorUiState.Missing) {
        LaunchedEffect(Unit) { onMissing() }
        return
    }
    if (state is EditorUiState.Choosing) {
        ChoosingEditor(actions, back, plateName, miniBar, modifier)
        return
    }
    val ready = state as? EditorUiState.Ready
    var leaveAsk by rememberSaveable { mutableStateOf(initial.leaveAsk) }
    var startOpen by rememberSaveable { mutableStateOf(initial.startSheet) }
    var renameOpen by rememberSaveable { mutableStateOf(initial.renameText != null) }
    var revertAsk by rememberSaveable { mutableStateOf(initial.revertAsk) }
    val unsaved = ready?.edit?.unsavedChanges == true
    // Zurück fragt nur bei einem geänderten Entwurf; sonst bleibt Predictive Back ungestört (MUSTER-14).
    BackHandler(enabled = unsaved) { leaveAsk = true }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { actions.onFlush() }

    // Vorschau: läuft in Echtzeit; Ton im Takt der Phase. Verdeckt (Vollbild darüber) hält sie an.
    val preview = rememberEditorPreview(initial.previewAt)
    val covered = previewInputs.covered
    val sound = rememberEditorSound(previewInputs.cueSettings, blocked = previewInputs.otherAudioActive || covered, onHide = preview::pause, output = previewInputs.soundOutput)
    LaunchedEffect(covered) { if (covered) preview.pause() }
    if (ready != null) {
        PreviewClock(preview, ready.edit.pattern)
        EditorSoundEffect(sound, preview, ready.edit.pattern, ready.exercise)
    }
    val reduceMotion = rememberReduceMotion()
    val previewTime: (() -> Float)? = if (preview.playing && !reduceMotion) ({ preview.time }) else null
    // A11Y-07: Diskette (nach dem ersten Speichern) und „Rückgängig“ gehen mit dem Tipp; der Fokus geht an ▦ im Kopf.
    val focus = rememberFocusMove()
    val curve = CurveInputs(preview, sound, previewTime, focus)
    val backDescription = if (unsaved) stringResource(R.string.editor_back_ask) else backDescriptionOf(back, plateName)
    val title = when (state) {
        is EditorUiState.Ready -> state.edit.savedName
        is EditorUiState.Loading -> state.title.orEmpty()
        EditorUiState.Missing, EditorUiState.Choosing -> ""
    }
    val header: @Composable () -> Unit = {
        PageHeader(
            title = title,
            onBack = { if (unsaved) leaveAsk = true else actions.onBack() },
            backDescription = backDescription,
            paneTitle = stringResource(R.string.editor_pane),
            onTitleClick = ready?.let { { renameOpen = true } },
            titleClickDescription = stringResource(R.string.editor_name_spoken, title),
            action = ready?.let { r ->
                {
                    HeaderStatus(
                        ready = r,
                        onSave = {
                            actions.onSave()
                            focus.request()
                        },
                        onRevert = {
                            preview.pause()
                            revertAsk = true
                        },
                        focus = focus,
                    ) {
                        preview.pause()
                        startOpen = true
                    }
                }
            },
        )
    }
    val toolActions = remember(actions, preview) {
        actions.withStart {
            preview.pause()
            actions.onStart()
        }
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
                        Column(Modifier.weight(1f).verticalScroll(sideScroll)) { CurvePart(ready, toolActions, curve) }
                    }
                    Column(Modifier.weight(1f - SIDE_WEIGHT).fillMaxHeight()) {
                        Column(Modifier.weight(1f).verticalScroll(scrollState)) { ToolPart(ready, toolActions) }
                        EditorStartBar(ready, toolActions)
                    }
                }
            } else {
                header()
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(ContentWidth) {
                        CurvePart(ready, toolActions, curve)
                        ToolPart(ready, toolActions)
                    }
                }
                Column(ContentWidth.align(Alignment.CenterHorizontally)) { EditorStartBar(ready, toolActions) }
            }
            miniBar()
        }
    }
    if (ready != null && startOpen) {
        StartSheet(fresh = false, current = ready.edit.template, onPick = actions.onTemplate, onDismiss = { startOpen = false })
    }
    if (ready != null && renameOpen) {
        RenameDialog(
            edit = ready.edit,
            onDone = { name ->
                renameOpen = false
                actions.onRename(name)
            },
            onDismiss = { renameOpen = false },
            initialText = initial.renameText,
        )
    }
    if (ready != null && revertAsk) {
        RevertDialog(
            saved = ready.edit.savedId != null,
            // Eine vorherige Fassung gibt es danach nur, wenn das Muster vor dem Öffnen eine hatte (oder sie unbekannt ist und bleibt).
            keepsPrevious = ready.edit.existedBefore && (ready.edit.before != null || !ready.edit.beforeKnown),
            onRevert = {
                revertAsk = false
                actions.onRevert()
                // ↺ ist mit dem Zurücksetzen weg: Der Fokus geht an ▦ (A11Y-07).
                focus.request()
            },
            onKeep = { revertAsk = false },
        )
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

/**
 * Was die Kurvenkarte für die Vorschau braucht: Zustand, Ton und – solange ein Punkt läuft – seine Zeit; dazu das Fokus-Ziel
 * nach „Rückgängig“ ([focus], ▦ im Kopf).
 */
@Immutable
private class CurveInputs(val preview: EditorPreview, val sound: EditorSound, val previewTime: (() -> Float)?, val focus: FocusMove)

/** Infozeile, „Rückgängig“ und die Kurvenkarte mit der Vorschau (quer die linke Spalte). */
@Composable
private fun ColumnScope.CurvePart(ready: EditorUiState.Ready, actions: EditorActions, curve: CurveInputs) {
    InfoLine(ready, curve.preview)
    UndoLine(ready.edit, actions.onUndo, curve.focus)
    Column(Modifier.fillMaxWidth().background(AtemColors.Surface1).padding(top = AtemSpace.Inner)) {
        EditorCurve(
            pattern = ready.edit.pattern,
            selected = ready.edit.selected,
            onSelect = actions.onSelect,
            onChangeSeconds = actions.onSeconds,
            previewTime = curve.previewTime,
            onDragStart = curve.preview::pause,
        )
        PreviewRow(curve.preview, curve.sound)
    }
}

/** Werkzeug, Grenze, Hinweis, Ablauf, „Danach Stille“ und Lehre (quer die rechte Spalte). */
@Composable
private fun ColumnScope.ToolPart(ready: EditorUiState.Ready, actions: EditorActions) {
    Tools(ready.edit, actions)
    LimitLine(ready.edit)
    IntenseSection(ready)
    LongSection(ready)
    SequenceSection(ready.edit, actions.onSelect)
    SilenceSection(ready, actions.onSilence)
    LoreSectionView(ready.exercise, actions.onLore)
}

/**
 * Kopf rechts: „gespeichert“, sobald der Stand geschrieben ist (beim ersten Schreiben der Sitzung einmal angesagt,
 * danach still – sonst spräche TalkBack nach jedem Zug), ↺ „Auf den Stand beim Öffnen zurücksetzen“ ([onRevert], nur
 * wenn der Stand abweicht, F16), ▦ „Startpunkt wählen“ ([onStart], RN-28; Fokus-Ziel [focus], wenn Diskette, ↺ oder
 * „Rückgängig“ verschwinden) und im Entwurf die Diskette „In „Meins“ speichern“.
 */
@Composable
private fun RowScope.HeaderStatus(ready: EditorUiState.Ready, onSave: () -> Unit, onRevert: () -> Unit, focus: FocusMove, onStart: () -> Unit) {
    val edit = ready.edit
    if (edit.saved) {
        Text(
            stringResource(R.string.editor_saved),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier
                .padding(end = AtemSpace.Inner)
                .semantics { if (edit.announceSaved) liveRegion = LiveRegionMode.Polite },
        )
    }
    if (edit.revertable) AtemIconButton(icon = AtemIcons.Reset, contentDescription = stringResource(R.string.editor_revert_button), onClick = onRevert)
    AtemIconButton(icon = AtemIcons.Grid, contentDescription = stringResource(R.string.editor_start_button), onClick = onStart, modifier = Modifier.focusMoveTarget(focus))
    if (ready.draft) AtemIconButton(icon = AtemIcons.Save, contentDescription = stringResource(R.string.editor_save), onClick = onSave, tint = AtemColors.Text)
}

/** Dieselben Aktionen, „Beginnen“ durch [start] ersetzt (hält vorher die Vorschau an). */
private fun EditorActions.withStart(start: () -> Unit) = EditorActions(
    onBack = onBack,
    onMissing = onMissing,
    onSelect = onSelect,
    onSeconds = onSeconds,
    onAdd = onAdd,
    onRemove = onRemove,
    onMinutes = onMinutes,
    onSilence = onSilence,
    onSave = onSave,
    onSaveAndLeave = onSaveAndLeave,
    onDiscard = onDiscard,
    onFlush = onFlush,
    onStart = start,
    onLore = onLore,
    onPickStart = onPickStart,
    onTemplate = onTemplate,
    onUndo = onUndo,
    onRename = onRename,
    onRevert = onRevert,
)

/**
 * Neues Muster aus Meins (RN-52): Kopf „Neues Muster“ (Zurück ohne Nachfrage, es gibt nichts zu verlieren), „noch kein
 * Ablauf“, eine leere Kurvenkarte und darüber das Blatt „Startpunkt“. Schließen führt zurück ([EditorActions.onBack]),
 * die Wahl macht daraus einen Entwurf ([EditorActions.onPickStart]).
 */
@Composable
private fun ChoosingEditor(actions: EditorActions, back: EditorBack, plateName: String?, miniBar: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.editor_new_title),
            onBack = actions.onBack,
            backDescription = backDescriptionOf(back, plateName),
            paneTitle = stringResource(R.string.editor_pane),
        )
        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(ContentWidth) { EmptyCurvePart() }
        }
        miniBar()
    }
    StartSheet(fresh = true, current = null, onPick = actions.onPickStart, onDismiss = actions.onBack)
}

/** Name von Zurück je Herkunft (ohne Nachfrage); eine Tafel ohne bekannten Namen heißt nur „Zurück zur Tafel“. */
@Composable
private fun backDescriptionOf(back: EditorBack, plateName: String?): String = when (back) {
    EditorBack.PLATE -> if (plateName.isNullOrBlank()) stringResource(R.string.editor_back_plate_unnamed) else stringResource(R.string.editor_back_plate, plateName)
    EditorBack.LIST -> stringResource(R.string.editor_back_list)
    EditorBack.MINE -> stringResource(R.string.editor_back_mine)
    EditorBack.ROOM -> stringResource(R.string.editor_back_room)
    EditorBack.KNOWLEDGE -> stringResource(R.string.editor_back_knowledge)
    EditorBack.LOG -> stringResource(R.string.editor_back_log)
    EditorBack.LORE -> stringResource(R.string.editor_back_lore)
}

/**
 * „Muster speichern?“ (RN-51 #speichern, alertdialog): was verloren ginge, dann drei Wege – „Speichern“ (Glut, die
 * Muster-Tafel ersetzt den Editor), „Weiter bearbeiten“ (auch Wegtippen und Zurück) und zuletzt „Verwerfen“ in Warnfarbe
 * mit Zeichen, nicht an der Stelle eines „Abbrechen“ (KL-9, AB-08). Dieselbe Nachfrage stellt die Schale zu Entwürfen
 * einer beendeten Activity (F-01): dort öffnet „Weiter bearbeiten“ den Entwurf wieder im Editor.
 */
@Composable
fun LeaveDialog(name: String, onSave: () -> Unit, onContinue: () -> Unit, onDiscard: () -> Unit) {
    val title = stringResource(R.string.editor_leave_title)
    AlertDialog(
        onDismissRequest = onContinue,
        modifier = Modifier.semantics { paneTitle = title },
        title = { Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
        text = { Text(stringResource(R.string.editor_leave_text, name), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2) },
        confirmButton = {
            OnSurface {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    PrimaryButton(stringResource(R.string.editor_leave_save), onClick = onSave, full = true)
                    SecondaryButton(stringResource(R.string.editor_leave_continue), onClick = onContinue, full = true)
                    CautionButton(
                        stringResource(R.string.editor_leave_discard),
                        onClick = onDiscard,
                        spoken = stringResource(R.string.editor_leave_discard_spoken, name),
                        full = true,
                    )
                }
            }
        },
        containerColor = AtemColors.Surface1,
        titleContentColor = AtemColors.Text,
        textContentColor = AtemColors.Text,
    )
}

/**
 * „Wie beim Öffnen?“ (F16, alertdialog wie „Muster speichern?“): was zurückkommt und was bleibt ([saved]: ein gespeichertes
 * Muster wird so auch gespeichert; [keepsPrevious]: es hat danach eine vorherige Fassung – ein erst in dieser Sitzung
 * gespeicherter Entwurf oder ein Muster, das vor dem Öffnen keine hatte, hat keine, der Satz verspricht dann keine), dann „Weiter bearbeiten“ (auch Wegtippen und Zurück)
 * und zuletzt „Zurücksetzen“ in Warnfarbe mit ↺, nicht an der Stelle eines „Abbrechen“ (KL-9, AB-08).
 */
@Composable
internal fun RevertDialog(saved: Boolean, keepsPrevious: Boolean, onRevert: () -> Unit, onKeep: () -> Unit) {
    val title = stringResource(R.string.editor_revert_title)
    AlertDialog(
        onDismissRequest = onKeep,
        modifier = Modifier.semantics { paneTitle = title },
        title = { Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
        text = {
            Text(
                stringResource(
                    when {
                        saved && keepsPrevious -> R.string.editor_revert_text_saved
                        saved -> R.string.editor_revert_text_new
                        else -> R.string.editor_revert_text
                    },
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = AtemColors.Text2,
            )
        },
        confirmButton = {
            OnSurface {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    SecondaryButton(stringResource(R.string.editor_revert_keep), onClick = onKeep, full = true)
                    // Abweichung MUSTER-01: Nachfrage, weil das Zurücksetzen alle Arbeit seit dem Öffnen nimmt und ein Muster überschreibt; „Rückgängig“ folgt trotzdem
                    CautionButton(
                        stringResource(R.string.editor_revert_confirm),
                        onClick = onRevert,
                        spoken = stringResource(R.string.editor_revert_confirm_spoken),
                        full = true,
                        icon = AtemIcons.Reset,
                    )
                }
            }
        },
        containerColor = AtemColors.Surface1,
        titleContentColor = AtemColors.Text,
        textContentColor = AtemColors.Text,
    )
}

/** Höchstens Lesebreite, mittig (Tablet). */
private val ContentWidth = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

/** Quer: Anteil der linken Spalte (Kopf, Infozeile, Kurve). */
private const val SIDE_WEIGHT = 0.5f
