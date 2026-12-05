package app.atemkraft.ui.components.v3

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.splitAtDots
import app.atemkraft.domain.withoutMarks
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemSpace

// Zeilen und Knöpfe der Lese-Seiten (Yoga-Lehre RN-38 `.yl-zeile`, `.yl-ueben`, `.yl-v`; Begriffe RN-56 `.bg-z`), aus
// `:feature:wissen` in den Katalog gehoben (A-24, KOMP-01), Verhalten unverändert.

/**
 * Aufklappbare Zeile über die volle Breite (RN-38 `.yl-zeile`): Linie oben nur mit [divider] (Linien nur zwischen Zeilen einer
 * Liste, die erste unter einem Kopf hat keine), vorn optional [leading] (die Rhythmuskurve – nur, wenn jede Zeile der Liste eine
 * trägt, sonst entsteht eine zackige Kante; ab Schrift 1,5 entfällt sie, der Platz gehört dem Namen), [title] `bodyLarge`
 * Regular wie die Titel jeder Listenzeile ([ListRow]; Entscheid des Eigentümers 2026-12-05: fett ist der Abschnittskopf
 * darüber – 15 fette Begriffe untereinander waren eine Wand), Sanskrit kursiv, bricht nur an seinen Punkten; direkt hinter dem
 * Namen optional [titleMark] (die Raute der Lehre, wie „Energetik ◇“ – so bleibt die linke Kante gerade), darunter [meta]
 * (ebenso) und bei [intense] die Warnmarke „intensiv“; am Ende der Pfeil,
 * aufgeklappt gedreht. Mit Meta oder Warnmarke mindestens [AtemDimens.BandRowHeight] hoch und oben ausgerichtet; nur mit
 * Namen (Begriffe, RN-56 `.bg-z`) kompakt wie `Disclosure`: mindestens 48 dp, Name mittig. Rolle Knopf mit Zustand
 * „aufgeklappt“/„zugeklappt“ und Namen [spoken] (alles, was dasteht, ohne „·“). [trailing] steht rechts neben dem Kopf
 * (Knopf „Üben ›“), [below] direkt unter dem Kopf, vor dem aufgeklappten Inhalt (dieselben Knöpfe bei großer Schrift);
 * [headModifier] erreicht den Knopf (Fokus-Ziel eines Sprungs). Aufgeklappt folgt [content] mit dem Innenrand der Seite.
 */
@Composable
fun ExpandRow(
    title: String,
    meta: String?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    spoken: String,
    modifier: Modifier = Modifier,
    headModifier: Modifier = Modifier,
    intense: Boolean = false,
    divider: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    titleMark: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    below: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val state = stringResource(if (expanded) R.string.v3_expanded else R.string.v3_collapsed)
    val reduceMotion = rememberReduceMotion()
    val turn by animateFloatAsState(
        targetValue = if (expanded) HALF_TURN else 0f,
        animationSpec = if (reduceMotion) snap() else tween(AtemMotion.Disclosure),
        label = "lehre-row",
    )
    val titleStyle = MaterialTheme.typography.bodyLarge
    val titleLine = with(LocalDensity.current) { titleStyle.lineHeight.toDp() }
    val showLeading = leading != null && LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE
    val nameOnly = meta == null && !intense
    Column(modifier.fillMaxWidth().then(if (divider) Modifier.topLine() else Modifier)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = headModifier
                    .weight(1f)
                    .heightIn(min = if (nameOnly) AtemDimens.MinTouchTarget else AtemDimens.BandRowHeight)
                    .clickable(role = Role.Button) { onExpandedChange(!expanded) }
                    .semantics {
                        contentDescription = spoken
                        stateDescription = state
                    }
                    .padding(start = AtemSpace.TextEdge, end = if (trailing == null) AtemSpace.Row else AtemSpace.Tight)
                    .padding(vertical = AtemSpace.Inner),
                horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
                verticalAlignment = if (nameOnly) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (showLeading) Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { leading?.invoke() }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                    if (titleMark == null) {
                        SanskritDotText(title, titleStyle, AtemColors.Text)
                    } else {
                        MarkAfter(text = { SanskritDotText(title, titleStyle, AtemColors.Text) }, mark = titleMark)
                    }
                    if (meta != null) SanskritDotText(meta, MaterialTheme.typography.bodyMedium, AtemColors.Text2)
                    if (intense) CautionMark(stringResource(R.string.v3_intense))
                }
                Box(Modifier.size(AtemDimens.IconDefault, titleLine), contentAlignment = Alignment.Center) {
                    Icon(AtemIcons.Expand, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.rotate(turn)) // dekorativ: der Zustand steht im Namen
                }
            }
            trailing?.invoke()
        }
        below?.invoke()
        DisclosureBody(
            expanded,
            modifier = Modifier.fillMaxWidth().padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row),
            arrangement = Arrangement.spacedBy(AtemSpace.Row),
            content = content,
        )
    }
}

private const val HALF_TURN = 180f

/**
 * Knopf zu einer Übung oder einem Abschnitt (RN-38 `.yl-ueben`): Wort [label] `labelMedium` (15 sp Regular – ein Verweis ist ein
 * Zweitknopf und nie lauter als der Name der Zeile, Entscheid des Eigentümers 2026-12-05) und ›, mindestens 48 × 48 dp,
 * Name [spoken] („Ujjayi üben“, „Zum Abschnitt Vier Phasen“). Kein Rand, keine Fläche, keine Glut: Ein Verweis ist nie eine
 * Pille (E-11), auch nicht bei mehreren Knöpfen einer Technik (Viloma I und II).
 */
@Composable
fun GoButton(label: AnnotatedString, spoken: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.extraLarge
    Row(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .widthIn(min = AtemDimens.MinTouchTarget)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = spoken }
            .padding(start = AtemSpace.Row, end = AtemSpace.Tight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = AtemColors.Text)
        Icon(AtemIcons.Chevron, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: der Name sagt, wohin
    }
}

/**
 * Text mit Trennpunkten und Sanskrit ([italicSanskrit]): passt er in eine Zeile, steht er so; sonst jeder Teil auf einer
 * eigenen Zeile ohne Punkt (wie [DotText], LAYOUT-03). Gemessen ohne Sternchen.
 */
@Composable
fun SanskritDotText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val max = constraints.maxWidth
        val shown = remember(text, style, max, measurer) {
            val oneLine = measurer.measure(italicSanskrit(text), style, softWrap = false, maxLines = 1).size.width
            if (oneLine <= max) {
                italicSanskrit(text)
            } else {
                buildAnnotatedString {
                    text.splitAtDots().forEachIndexed { i, part ->
                        if (i > 0) append("\n")
                        append(italicSanskrit(part))
                    }
                }
            }
        }
        Text(shown, style = style, color = color)
    }
}

/**
 * Zweizeilige Wahl in der Farbe der Lehre (RN-38 `.yl-v`, die fünf *vāyus*): [name] kursiv in `Lore`, darunter [detail]
 * (die Richtung); ungewählt mit Rand `Edge` wie jede Wahl-Pille (die Grenze des Knopfs bleibt sichtbar), gewählt mit
 * Fläche und Rand der Lehre (nicht nur Farbe), Gewicht gleich. Rolle Optionsfeld mit Zustand, mindestens 48 dp hoch, Name
 * „<Name ohne Sternchen>, <Detail>“. [alignEnd]: rechtsbündig (links einer Figur, bündig zu ihr).
 */
@Composable
fun LoreChoice(name: String, detail: String, selected: Boolean, onSelect: () -> Unit, alignEnd: Boolean, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.small
    val align = if (alignEnd) TextAlign.End else TextAlign.Start
    Column(
        modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clip(shape)
            .background(if (selected) AtemColors.Lore.copy(alpha = AtemAlpha.LoreLayer) else quietFill)
            .then(if (selected) Modifier.border(AtemDimens.BorderChosen, AtemColors.Lore.copy(alpha = AtemAlpha.LoreEdge), shape) else Modifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .semantics(mergeDescendants = true) { contentDescription = "${name.withoutMarks()}, $detail" }
            .padding(horizontal = AtemSpace.Inner, vertical = AtemSpace.Tight),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        Text(italicSanskrit(name), style = MaterialTheme.typography.labelMedium, color = AtemColors.Lore, textAlign = align)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = if (selected) AtemColors.Text else AtemColors.Text2, textAlign = align)
    }
}

/**
 * Ein Name mit einem Zeichen direkt dahinter (Raute der Lehre, Kreis für Lehre und Forschung; wie „Energetik ◇“): Das Zeichen
 * steht [AtemSpace.Inner] hinter dem Text, mittig zu ihm, und macht die Zeile nicht höher. Der Text bekommt die Breite ohne das
 * Zeichen – bricht er um, steht das Zeichen rechts neben dem Block, nie abgeschnitten und nie allein in einer Zeile; kurze Namen
 * bleiben kurz (die linke Kante der Liste bleibt gerade, das Zeichen wandert mit dem Namen). Für [ExpandRow] und Listenzeilen.
 */
@Composable
fun MarkAfter(text: @Composable () -> Unit, mark: @Composable () -> Unit, modifier: Modifier = Modifier) {
    Layout(contents = listOf(text, mark), modifier = modifier) { (textPart, markPart), constraints ->
        val gap = AtemSpace.Inner.roundToPx()
        val markPlaceable = markPart.first().measure(Constraints())
        val room = (constraints.maxWidth - markPlaceable.width - gap).coerceAtLeast(0)
        val textPlaceable = textPart.first().measure(constraints.copy(minWidth = 0, maxWidth = room))
        val height = maxOf(textPlaceable.height, markPlaceable.height)
        layout(textPlaceable.width + gap + markPlaceable.width, height) {
            textPlaceable.place(0, (height - textPlaceable.height) / 2)
            markPlaceable.place(textPlaceable.width + gap, (height - markPlaceable.height) / 2)
        }
    }
}
