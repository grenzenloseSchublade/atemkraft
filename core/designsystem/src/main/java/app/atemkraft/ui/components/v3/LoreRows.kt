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
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.splitAtDots
import app.atemkraft.domain.withoutMarks
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion

// Zeilen und Knöpfe der Lese-Seiten (Yoga-Lehre RN-38 `.yl-zeile`, `.yl-ueben`, `.yl-v`; Begriffe RN-56 `.bg-z`), aus
// `:feature:wissen` in den Katalog gehoben (A-24, KOMP-01), Verhalten unverändert.

/**
 * Aufklappbare Zeile über die volle Breite (RN-38 `.yl-zeile`): Linie oben, vorn optional [leading] (Raute der Lehre oder
 * Rhythmuskurve; ab Schrift 1,5 entfällt sie, der Platz gehört dem Namen), [title] `titleSmall` (Sanskrit kursiv, bricht
 * nur an seinen Punkten), darunter [meta] (ebenso) und bei [intense] die Warnmarke „intensiv“; am Ende der Pfeil,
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
    leading: (@Composable () -> Unit)? = null,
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
    val titleStyle = MaterialTheme.typography.titleSmall
    val titleLine = with(LocalDensity.current) { titleStyle.lineHeight.toDp() }
    val showLeading = leading != null && LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE
    val nameOnly = meta == null && !intense
    Column(modifier.fillMaxWidth().topLine()) {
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
                    .padding(start = AtemDimens.BandPaddingH, end = if (trailing == null) AtemDimens.ListGap else AtemDimens.GapTiny)
                    .padding(vertical = AtemDimens.GapSmall),
                horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
                verticalAlignment = if (nameOnly) Alignment.CenterVertically else Alignment.Top,
            ) {
                if (showLeading) Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { leading?.invoke() }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny / 2)) {
                    SanskritDotText(title, titleStyle, AtemColors.Text)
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
            modifier = Modifier.fillMaxWidth().padding(start = AtemDimens.BandPaddingH, end = AtemDimens.BandPaddingH, bottom = AtemDimens.BandPaddingV),
            arrangement = Arrangement.spacedBy(AtemDimens.ListGap),
            content = content,
        )
    }
}

private const val HALF_TURN = 180f

/**
 * Knopf zu einer Übung oder einem Abschnitt (RN-38 `.yl-ueben`): Wort [label] `labelLarge` und ›, mindestens 48 × 48 dp,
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
            .padding(start = AtemDimens.ChoiceCompactPaddingH, end = AtemDimens.GapTiny),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny / 2),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = AtemColors.Text)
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
            .background(if (selected) AtemColors.Lore.copy(alpha = AtemAlpha.LoreLayer) else Color.Transparent)
            .border(AtemDimens.BorderControl, if (selected) AtemColors.Lore.copy(alpha = AtemAlpha.LoreEdge) else AtemColors.Edge, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .semantics(mergeDescendants = true) { contentDescription = "${name.withoutMarks()}, $detail" }
            .padding(horizontal = AtemDimens.GapSmall, vertical = AtemDimens.GapTiny),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        Text(italicSanskrit(name), style = MaterialTheme.typography.labelLarge, color = AtemColors.Lore, textAlign = align)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = if (selected) AtemColors.Text else AtemColors.Text2, textAlign = align)
    }
}
