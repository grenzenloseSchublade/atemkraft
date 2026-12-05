package app.atemkraft.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import app.atemkraft.data.PatternEdit
import app.atemkraft.data.PatternVersion
import app.atemkraft.data.UndoKind
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.domain.breathRhythm
import app.atemkraft.feature.editor.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BAND_HEADER_TAG
import app.atemkraft.ui.components.v3.BAND_TITLE_TAG
import app.atemkraft.ui.components.v3.BandBleed
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.NoPersonalizedLearning
import app.atemkraft.ui.components.v3.OnSurface
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.selectedRowMark
import app.atemkraft.ui.components.v3.topLine
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Blatt „Startpunkt“ (Tafeln RN-28 aus dem Editor über ▦, RN-52 für ein neues Muster aus Meins): oben ein Satz je
 * Herkunft ([fresh]), darunter „Derzeit: …“ – die Vorlage, der die Folge gerade entspricht ([current]; „angepasst ·
 * passt zu keinem Startpunkt“, im neuen Muster „noch nichts gewählt“) –, dann die sechs Startpunkte aus
 * [FreePatternTemplates] als Zeilen: graue Rhythmuskurve (keine Atemfigur, KOMP-04), Name („Resonanz“ statt „4·6“),
 * Takt in Worten und Sekunden je Atemzug. Die Zeile von [current] ist markiert (Fläche und Glut-Rand, ohne Häkchen,
 * A11Y-03). Ein Tipp schließt das Blatt und wählt dann ([onPick]; im neuen Muster wählt er sofort, der Editor tritt an
 * die Stelle des Blatts); Schließen ([onDismiss]) ändert nichts – im neuen Muster führt es zurück, ohne etwas anzulegen.
 */
@Composable
internal fun StartSheet(fresh: Boolean, current: FreeTemplate?, onPick: (FreeTemplate) -> Unit, onDismiss: () -> Unit) {
    AtemSheet(title = stringResource(R.string.editor_start_title), onDismiss = onDismiss) {
        val sheet = this
        Text(
            stringResource(if (fresh) R.string.editor_start_intro_new else R.string.editor_start_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.fillMaxWidth().padding(bottom = AtemSpace.Row),
        )
        val word = when {
            fresh -> stringResource(R.string.editor_start_now_none)
            current != null -> templateName(current)
            else -> stringResource(R.string.editor_modified)
        }
        val tail = if (!fresh && current == null) DOT_SEPARATOR + stringResource(R.string.editor_start_now_modified) else ""
        Text(
            nowLine(stringResource(R.string.editor_start_now, word), word, tail),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.fillMaxWidth().topLine().padding(vertical = AtemSpace.Row),
        )
        Column(Modifier.fillMaxWidth().selectableGroup()) {
            FreePatternTemplates.all.forEach { template ->
                // Im neuen Muster wählt der Tipp sofort (der Editor ersetzt das Blatt); Schließen hieße dort „zurück nach Meins“.
                StartRow(template, selected = !fresh && template == current) { if (fresh) onPick(template) else sheet.closeThen { onPick(template) } }
            }
        }
    }
}

/** „Derzeit: **Box**“: das Wort hervorgehoben in [AtemColors.Text], der Rest leise. */
private fun nowLine(line: String, word: String, tail: String): AnnotatedString = buildAnnotatedString {
    val at = line.indexOf(word)
    if (at < 0) {
        append(line)
    } else {
        append(line.substring(0, at))
        withStyle(SpanStyle(color = AtemColors.Text)) { append(word) }
        append(line.substring(at + word.length))
    }
    append(tail)
}

/**
 * Eine Zeile des Startpunkts (`.sp-zeile`): mindestens 64 dp, Linie oben; vorn die Rhythmuskurve (ab Schrift 1,5 entfällt
 * sie wie in [app.atemkraft.ui.components.v3.ExerciseRow], damit der Name ganz bleibt), in der Titelzeile der Name
 * (`titleMedium`) und am Ende die Sekunden je Atemzug in [AtemColors.Text3], darunter bis zur Inhaltskante der Takt in
 * Worten (bricht nur an seinen Punkten). TalkBack: „Startpunkt Box: je 4 s …, 16 Sekunden je Atemzug“, ein Optionsfeld
 * mit Zustand.
 */
@Composable
private fun StartRow(template: FreeTemplate, selected: Boolean, onClick: () -> Unit) {
    val name = templateName(template)
    val description = templateDescription(template)
    val total = template.pattern.totalSeconds
    val spoken = stringResource(R.string.editor_start_row_spoken, name, templateDescriptionSpoken(template), pluralStringResource(R.plurals.editor_seconds_spoken, total, total))
    val showCurve = LocalDensity.current.fontScale < CURVE_MAX_FONT_SCALE
    // Randlos wie die Bänder des Blatts: Linie und Fläche über die ganze Breite, der Text an der Kante von Titel und Satz.
    BandBleed { StartRowContent(template, name, description, total, spoken, showCurve, selected, onClick) }
}

/** Inhalt einer [StartRow] über die ganze Breite des Blatts ([BandBleed]). */
@Composable
private fun StartRowContent(
    template: FreeTemplate,
    name: String,
    description: String,
    total: Int,
    spoken: String,
    showCurve: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .topLine()
            .selectedRowMark(selected, color = AtemColors.Surface1)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
    ) {
        if (showCurve) RhythmLine(template.pattern.breathRhythm())
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
            Row(
                modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
                horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(name, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, modifier = Modifier.weight(1f).testTag(BAND_TITLE_TAG))
                Text(stringResource(R.string.editor_seconds, total), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
            }
            // Trennpunkte zwischen Teilen („4 s ein · 6 s aus“) brechen nur dort um; fest verbundene Zahlen („3 · 3“, Wechsel)
            // stehen mit geschützten Leerzeichen und brechen nur an den Wörtern.
            if (description.contains(LOOSE_DOT)) {
                DotText(description, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Modifier.fillMaxWidth())
            } else {
                Text(description, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** Takt eines Startpunkts in Worten (RN-28); eine unbekannte Vorlage beschreibt ihre Folge ([FreePattern.hint]). */
@Composable
private fun templateDescription(template: FreeTemplate): String = when (FreePatternTemplates.all.indexOf(template)) {
    RESONANCE -> stringResource(R.string.editor_start_desc_resonance)
    BOX -> stringResource(R.string.editor_start_desc_box)
    FOUR_SEVEN_EIGHT -> stringResource(R.string.editor_start_desc_478)
    SIGH -> stringResource(R.string.editor_start_desc_sigh)
    VILOMA -> stringResource(R.string.editor_start_desc_viloma)
    SWITCH -> stringResource(R.string.editor_start_desc_switch)
    else -> template.pattern.hint()
}

/** Derselbe Takt für TalkBack, ausgeschrieben und ohne „·“ (A11Y-06); eine unbekannte Vorlage liest ihre Folge. */
@Composable
private fun templateDescriptionSpoken(template: FreeTemplate): String = when (FreePatternTemplates.all.indexOf(template)) {
    RESONANCE -> stringResource(R.string.editor_start_desc_resonance_spoken)
    BOX -> stringResource(R.string.editor_start_desc_box_spoken)
    FOUR_SEVEN_EIGHT -> stringResource(R.string.editor_start_desc_478_spoken)
    SIGH -> stringResource(R.string.editor_start_desc_sigh_spoken)
    VILOMA -> stringResource(R.string.editor_start_desc_viloma_spoken)
    SWITCH -> stringResource(R.string.editor_start_desc_switch_spoken)
    else -> template.pattern.spokenDescription()
}

/**
 * „Startpunkt „4-7-8“ übernommen. Rückgängig“ (RN-51 #rueckgaengig, `.ed-zurueck`) bzw. nach dem Zurücksetzen (F16) „Alles
 * wie beim Öffnen. Rückgängig“: steht unter der Infozeile, solange sich das zurücknehmen lässt ([PatternEdit.undoable]:
 * die Vorlage, bis die Folge sich ändert; das Zurücksetzen, bis sich Folge, Dauer oder Name ändern). Der Satz ist eine
 * höfliche Live-Region (einmal angesagt, wenn er erscheint); „Rückgängig“ holt den Stand davor ([onUndo]). Danach steht an
 * derselben Stelle „Voriger Ablauf zurück.“ bzw. „Deine Änderungen sind zurück.“ (Live-Region, bis sich der Stand
 * ändert), und der Fokus geht an [focus] (▦ im Kopf) – der Knopf ist mit dem Tipp weg (A11Y-04, A11Y-07).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UndoLine(edit: PatternEdit, onUndo: () -> Unit, focus: FocusMove) {
    // Nach „Rückgängig“: was zurückgeholt ist, solange es dasteht (nach einer Vorlage die Folge, nach dem Zurücksetzen der
    // ganze Stand).
    var undoing by remember { mutableStateOf<UndoKind?>(null) }
    var restored by remember { mutableStateOf<Pair<UndoKind, PatternVersion>?>(null) }
    LaunchedEffect(edit) {
        undoing?.let { kind ->
            undoing = null
            restored = kind to edit.draft()
        }
    }
    val kind = edit.undoKind
    if (kind == null) {
        val back = restored
        val stands = when (back?.first) {
            UndoKind.TEMPLATE -> back.second.pattern == edit.pattern
            UndoKind.REVERT -> back.second == edit.draft()
            null -> false
        }
        if (back != null && stands) {
            Text(
                stringResource(if (back.first == UndoKind.REVERT) R.string.editor_reverted_undone else R.string.editor_undone),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AtemSpace.TextEdge)
                    .heightIn(min = AtemDimens.MinTouchTarget)
                    .wrapContentHeight(Alignment.CenterVertically)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        return
    }
    val line = when (kind) {
        UndoKind.TEMPLATE -> stringResource(R.string.editor_undo_line, edit.template?.let { templateName(it) } ?: return)
        UndoKind.REVERT -> stringResource(R.string.editor_reverted_line)
    }
    val spoken = stringResource(if (kind == UndoKind.REVERT) R.string.editor_reverted_undo_spoken else R.string.editor_undo_spoken)
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            line,
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        TextLink(
            stringResource(R.string.editor_undo),
            onClick = {
                undoing = kind
                onUndo()
                focus.request()
            },
            modifier = Modifier.semantics { contentDescription = spoken },
        )
    }
}

/**
 * Grenze erreicht (RN-51 #grenze): „12 von 12 Phasen. Entferne eine, um eine neue einzufügen.“ unter dem Werkzeug, solange
 * nichts mehr hinzukommt. Keine eigene Ansage: Das Einfügen der zwölften Phase sagt „12 von 12 Phasen“ schon (A11Y-04).
 */
@Composable
internal fun LimitLine(edit: PatternEdit) {
    if (edit.canAdd) return
    Text(
        stringResource(R.string.editor_limit, FreePattern.MAX_PHASES, FreePattern.MAX_PHASES),
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text2,
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
    )
}

/**
 * „Name des Musters“ (RN-51 #name, Tipp auf den Namen im Kopf): ein Feld, einzeilig, höchstens [PatternEdit.NAME_MAX]
 * Zeichen; der Zähler „18 von 80 Zeichen“ ist ab 71 Zeichen eine höfliche Live-Region. Darunter, dass ein leerer Name der Form folgt
 * (der Vorschlagsname). Folgt der Name gerade der Form, beginnt das Feld leer (Platzhalter: der Vorschlagsname).
 * „Abbrechen“ ändert nichts, „Fertig“ (auch auf der Tastatur) übernimmt ([onDone]: ein leerer Name heißt nach der Form);
 * unverändert bleibt alles, wie es war. Zeichen, die der Import nicht annimmt, nimmt das Feld gar nicht erst an
 * ([PatternEdit.nameInput]); die Tastatur lernt den Namen nicht (SEC-PRIV-06). [initialText] setzt nur eine Szene.
 */
@Composable
internal fun RenameDialog(edit: PatternEdit, onDone: (String) -> Unit, onDismiss: () -> Unit, initialText: String? = null) {
    val start = if (!edit.nameEdited && edit.name == edit.suggestedName) "" else edit.name
    val field = rememberTextFieldState(initialText ?: start)
    val text = field.text.toString()
    val focus = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    val title = stringResource(R.string.editor_rename_title)
    val done = { if (text == start) onDismiss() else onDone(text) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { paneTitle = title },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                NoPersonalizedLearning {
                    BasicTextField(
                        state = field,
                        inputTransformation = NameInput,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focus)
                            .onFocusChanged { focused = it.hasFocus },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AtemColors.Text),
                        cursorBrush = SolidColor(AtemColors.Text),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done,
                        ),
                        onKeyboardAction = { done() },
                        decorator = { inner ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = AtemDimens.MinTouchTarget)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(AtemColors.Surface1)
                                    .border(AtemDimens.BorderControl, if (focused) AtemColors.Text3 else AtemColors.Edge, MaterialTheme.shapes.small)
                                    .padding(horizontal = AtemSpace.Row, vertical = AtemSpace.Inner),
                                verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
                            ) {
                                // Das Etikett steht im Feld: TalkBack liest es mit dem Inhalt als einen Knoten (wie 2.11) – kein
                                // contentDescription am Feld, der den getippten Text verdecken würde.
                                Text(stringResource(R.string.editor_rename_field_spoken, PatternEdit.NAME_MAX), style = MaterialTheme.typography.labelMedium, color = AtemColors.Text2)
                                Box {
                                    if (text.isEmpty()) Text(edit.suggestedName, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text3, maxLines = 1)
                                    inner()
                                }
                            }
                        },
                    )
                }
                // Erst nahe der Grenze eine Live-Region: Sonst spräche nach jedem Zeichen der Zähler neben dem Echo der Tastatur.
                val nearLimit = text.length > PatternEdit.NAME_MAX - COUNT_SPOKEN_FROM_END
                Text(
                    stringResource(R.string.editor_rename_count, text.length, PatternEdit.NAME_MAX),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtemColors.Text2,
                    modifier = Modifier.semantics { if (nearLimit) liveRegion = LiveRegionMode.Polite },
                )
                Text(stringResource(R.string.editor_rename_hint, edit.suggestedName), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
        },
        confirmButton = { OnSurface { SecondaryButton(stringResource(R.string.editor_rename_done), onClick = done) } },
        dismissButton = { TextLink(stringResource(R.string.editor_rename_cancel), onClick = onDismiss) },
        containerColor = AtemColors.Surface1,
        titleContentColor = AtemColors.Text,
        textContentColor = AtemColors.Text,
    )
    // Eine Szene ([initialText]) zeigt das Feld ohne Fokus: Ein blinkender Cursor ließe das Bild nie zur Ruhe kommen.
    LaunchedEffect(Unit) { if (initialText == null) focus.requestFocus() }
}

/** Was das Namensfeld annimmt: [PatternEdit.nameInput], höchstens [PatternEdit.NAME_MAX] Zeichen (auch beim Einfügen). */
private object NameInput : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val typed = asCharSequence().toString()
        val cleaned = PatternEdit.nameInput(typed).take(PatternEdit.NAME_MAX)
        if (cleaned != typed) replace(0, length, cleaned)
    }
}

/** Ein Trennpunkt, an dem eine Zeile umbrechen darf (dahinter ein gewöhnliches Leerzeichen). */
private const val LOOSE_DOT = "· "

/** So viele Zeichen vor der Grenze sagt der Zähler im Namensfeld sich an. */
private const val COUNT_SPOKEN_FROM_END = 10

/** Ab dieser Schriftgröße entfällt die Rhythmuskurve vorn (wie in Listen), damit der Name ganz bleibt. */
private const val CURVE_MAX_FONT_SCALE = 1.5f

// Stellen der Vorlagen in FreePatternTemplates.all (Reihenfolge der Tafel RN-28).
private const val RESONANCE = 0
private const val BOX = 1
private const val FOUR_SEVEN_EIGHT = 2
private const val SIGH = 3
private const val VILOMA = 4
private const val SWITCH = 5
