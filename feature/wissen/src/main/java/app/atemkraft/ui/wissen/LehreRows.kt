package app.atemkraft.ui.wissen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.Dp
import app.atemkraft.domain.splitAtDots
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.components.v3.topLine
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.core.designsystem.R as DesignR

// Zeilen der Yoga-Lehre (RN-38 `.yl-zeile`, `.yl-tz`, `.yl-ueben`): aufklappbare Zeile mit Zeichen vorn, Knopf „Üben ›“ und
// Text mit Trennpunkten und Sanskrit. Gebaut aus Tokens; das Verhalten wie `Disclosure` (Rolle Knopf, Zustand aufgeklappt).

/**
 * Aufklappbare Zeile über die volle Breite (RN-38 `.yl-zeile`): Linie oben, vorn optional [leading] (Raute der Lehre oder
 * Rhythmuskurve; ab Schrift 1,5 entfällt sie, der Platz gehört dem Namen), [title] `titleSmall` in `Text` (Sanskrit kursiv, bricht nur an seinen Punkten), darunter [meta]
 * (Sanskrit kursiv, bricht nur an seinen Punkten) und bei [intense] die Warnmarke „intensiv“; am Ende der Pfeil, aufgeklappt
 * gedreht. Mit Meta oder Warnmarke mindestens [AtemDimens.BandRowHeight] hoch und oben ausgerichtet; nur mit Namen (Begriffe,
 * RN-56 `.bg-z`) kompakt wie `Disclosure`: mindestens 48 dp, Name mittig. Rolle Knopf mit Zustand „aufgeklappt“/„zugeklappt“
 * und Namen [spoken] (alles, was dasteht, ohne „·“). [trailing] steht rechts neben dem Kopf (Knopf „Üben ›“), [below]
 * direkt unter dem Kopf, vor dem aufgeklappten Inhalt (dieselben Knöpfe bei großer Schrift); [headModifier] erreicht den
 * Knopf (Fokus-Ziel eines Sprungs). Aufgeklappt folgt [content] mit dem Innenrand der Seite.
 */
@Composable
internal fun ExpandRow(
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
    val state = stringResource(if (expanded) DesignR.string.v3_expanded else DesignR.string.v3_collapsed)
    val reduceMotion = rememberReduceMotion()
    val turn by animateFloatAsState(
        targetValue = if (expanded) HALF_TURN else 0f,
        animationSpec = if (reduceMotion) snap() else tween(AtemMotion.Disclosure),
        label = "lehre-row",
    )
    val titleStyle = MaterialTheme.typography.titleSmall
    val titleLine = lineHeightOf(titleStyle)
    val showLeading = leading != null && LocalDensity.current.fontScale < LEADING_FONT_SCALE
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
                    if (intense) CautionMark(stringResource(R.string.lehre_intense))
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

/** Ab dieser Schriftgröße steht vor einer [ExpandRow] nichts mehr (wie vor `BandRow` und `ExerciseRow`). */
internal const val LEADING_FONT_SCALE = 1.5f

private const val HALF_TURN = 180f

/**
 * Knopf zu einer Übung oder einem Abschnitt (RN-38 `.yl-ueben`): Wort [label] `labelLarge` und ›, mindestens 48 × 48 dp,
 * Name [spoken] („Ujjayi üben“, „Zum Abschnitt Vier Phasen“). Kein Rand, keine Fläche, keine Glut: Ein Verweis ist nie eine
 * Pille (E-11), auch nicht bei mehreren Knöpfen einer Technik (Viloma I und II).
 */
@Composable
internal fun GoButton(label: AnnotatedString, spoken: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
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
 * eigenen Zeile ohne Punkt (wie `DotText`, LAYOUT-03). Gemessen ohne Sternchen.
 */
@Composable
internal fun SanskritDotText(text: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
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
 * Kasten „Studien“ (RN-38 `.yl-stud`): Fläche `Surface1`, Label und Satz – was Studien sagen, getrennt von der Lehre. Mit
 * [boxed] false (in einem Blatt, dessen Grund schon `Surface1` ist) ohne eigene Fläche und Innenrand: Der Kasten verschwände
 * dort ohnehin, und der Satz läuft bis zur Kante wie jeder Text im Blatt (ANATOMIE).
 */
@Composable
internal fun StudiesBox(text: String, modifier: Modifier = Modifier, boxed: Boolean = true) {
    Column(
        modifier
            .fillMaxWidth()
            .then(
                if (boxed) {
                    Modifier
                        .background(AtemColors.Surface1, MaterialTheme.shapes.medium)
                        .padding(horizontal = AtemDimens.ListGap, vertical = AtemDimens.GapSmall)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
    ) {
        SectionLabel(stringResource(R.string.lehre_studies))
        Text(italicSanskrit(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
    }
}

/** Was eine Zeile vorliest: die sichtbaren Teile ohne Sternchen und ohne „·“, mit Komma getrennt. */
internal fun spokenOf(vararg parts: String?): String = parts.filterNotNull()
    .flatMap { it.withoutMarks().splitAtDots() }
    .joinToString(", ")

/** Zeilenhöhe von [style] in dp (für Zeichen mittig auf der ersten Zeile). */
@Composable
internal fun lineHeightOf(style: TextStyle): Dp = with(LocalDensity.current) { style.lineHeight.toDp() }
