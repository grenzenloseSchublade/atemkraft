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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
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
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.domain.breathRhythm
import app.atemkraft.feature.editor.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BAND_HEADER_TAG
import app.atemkraft.ui.components.v3.BAND_TITLE_TAG
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.NoPersonalizedLearning
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Blatt „Startpunkt“ (Tafeln RN-28 aus dem Editor über ▦, RN-52 für ein neues Muster aus Meins): oben ein Satz je
 * Herkunft ([fresh]), darunter „Derzeit: …“ – die Vorlage, der die Folge gerade entspricht ([current]; „angepasst ·
 * passt zu keinem Startpunkt“, im neuen Muster „noch nichts gewählt“) –, dann die sechs Startpunkte aus
 * [FreePatternTemplates] als Zeilen: graue Rhythmuskurve (keine Atemfigur, KOMP-04), Name („Resonanz“ statt „4·6“),
 * Takt in Worten und Sekunden je Atemzug. Die Zeile von [current] ist markiert (Fläche und Glut-Kante, ohne Häkchen,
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
            modifier = Modifier.fillMaxWidth().padding(bottom = AtemDimens.ListGap),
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
            modifier = Modifier.fillMaxWidth().topRule().padding(vertical = AtemDimens.ListGap),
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
    val spoken = stringResource(R.string.editor_start_row_spoken, name, description, pluralStringResource(R.plurals.editor_seconds_spoken, total, total))
    val showCurve = LocalDensity.current.fontScale < CURVE_MAX_FONT_SCALE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .topRule()
            .background(if (selected) AtemColors.Surface2 else AtemColors.Surface1)
            .drawBehind {
                if (selected) {
                    val w = AtemDimens.BorderLore.toPx()
                    drawLine(AtemColors.Ember, Offset(w / 2, 0f), Offset(w / 2, size.height), w)
                }
            }
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .padding(horizontal = AtemDimens.ListGap, vertical = AtemDimens.GapSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
    ) {
        if (showCurve) RhythmLine(template.pattern.breathRhythm())
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
            Row(
                modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
                horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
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

/** Linie über einer Zeile wie `border-top: 1px var(--rn-linie)`. */
private fun Modifier.topRule(): Modifier = drawBehind {
    val stroke = AtemDimens.BorderThin.toPx()
    drawLine(AtemColors.Line, Offset(0f, stroke / 2), Offset(size.width, stroke / 2), stroke)
}

/**
 * „Startpunkt „4-7-8“ übernommen. Rückgängig“ (RN-51 #rueckgaengig, `.ed-zurueck`): steht unter der Infozeile, solange
 * die letzte Vorlage sich zurücknehmen lässt ([PatternEdit.undoable]: bis die Folge sich ändert). Der Satz ist eine
 * höfliche Live-Region (einmal angesagt, wenn er erscheint); „Rückgängig“ holt den Ablauf davor ([onUndo]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UndoLine(edit: PatternEdit, onUndo: () -> Unit) {
    if (!edit.undoable) return
    val name = edit.template?.let { templateName(it) } ?: return
    val spoken = stringResource(R.string.editor_undo_spoken)
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH),
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.editor_undo_line, name),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        TextLink(stringResource(R.string.editor_undo), onClick = onUndo, modifier = Modifier.semantics { contentDescription = spoken })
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.GapSmall),
    )
}

/**
 * „Name des Musters“ (RN-51 #name, Tipp auf den Namen im Kopf): ein Feld, einzeilig, höchstens [PatternEdit.NAME_MAX]
 * Zeichen; der Zähler „18 von 80 Zeichen“ ist eine höfliche Live-Region. Darunter, dass ein leerer Name der Form folgt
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
    val fieldName = stringResource(R.string.editor_rename_field_spoken, PatternEdit.NAME_MAX)
    val done = { if (text == start) onDismiss() else onDone(text) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { paneTitle = title },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
                NoPersonalizedLearning {
                    BasicTextField(
                        state = field,
                        inputTransformation = NameInput,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focus)
                            .onFocusChanged { focused = it.hasFocus }
                            .semantics { contentDescription = fieldName },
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
                                    .padding(horizontal = AtemDimens.ListGap, vertical = AtemDimens.GapSmall),
                                verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
                            ) {
                                Text(stringResource(R.string.editor_rename_label), style = MaterialTheme.typography.labelMedium, color = AtemColors.Text2)
                                Box {
                                    if (text.isEmpty()) Text(edit.suggestedName, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text3, maxLines = 1)
                                    inner()
                                }
                            }
                        },
                    )
                }
                Text(
                    stringResource(R.string.editor_rename_count, text.length, PatternEdit.NAME_MAX),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtemColors.Text2,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
                Text(stringResource(R.string.editor_rename_hint, edit.suggestedName), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
        },
        confirmButton = { SecondaryButton(stringResource(R.string.editor_rename_done), onClick = done) },
        dismissButton = { TextLink(stringResource(R.string.editor_rename_cancel), onClick = onDismiss) },
        containerColor = AtemColors.Surface2,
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

/** Ab dieser Schriftgröße entfällt die Rhythmuskurve vorn (wie in Listen), damit der Name ganz bleibt. */
private const val CURVE_MAX_FONT_SCALE = 1.5f

// Stellen der Vorlagen in FreePatternTemplates.all (Reihenfolge der Tafel RN-28).
private const val RESONANCE = 0
private const val BOX = 1
private const val FOUR_SEVEN_EIGHT = 2
private const val SIGH = 3
private const val VILOMA = 4
private const val SWITCH = 5
