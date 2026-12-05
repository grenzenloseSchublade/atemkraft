package app.atemkraft.ui.wissen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.LoreVayu
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.LEADING_MAX_FONT_SCALE
import app.atemkraft.ui.components.v3.LoreChoice
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.SanskritDotText
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.wissen.figure.VayuFigure

/**
 * Fünf *vāyus* (RN-38 `#yl-vayus`): Satz der Lehre, die Figur (still, einfarbig `Lore`) mit fünf Wahlknöpfen als Einzelwahl
 * (Vorgabe *prāṇa*) – neben der Figur links *udāna*, *prāṇa*, *samāna* und rechts *vyāna*, *apāna* auf Höhe ihres Orts; ab
 * Schrift 1,5 oder wenn die Figur dort kleiner als drei Viertel würde, die Knöpfe unter ihr. Darunter der Kasten des
 * gewählten (Ort, Satz der Lehre; die eine Live-Region beim Wechsel) und die Textstelle.
 */
@Composable
internal fun VayusPart(page: LehrePage) {
    // Die Wahl gehört zur Lesestelle (LehreReading): Sie steht wieder da, wenn das Kapitel wiederkommt.
    val chosen = vayuOf(page.reading.vayu ?: page.vayu.name)
    LehrePart(YogaLehre.VAYUS) {
        PartNote(Atemlehre.vayusTeaser + " " + Atemlehre.vayusIntro)
        VayuPicker(chosen) { page.reading.vayu = it.name }
        val vayu = Atemlehre.vayus.first { it.vayu == chosen }
        Column(
            Inset
                .background(AtemColors.Surface1, MaterialTheme.shapes.medium)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                .padding(AtemSpace.Row),
        ) {
            LoreSection {
                SanskritDotText(vayu.name + DOT_SEPARATOR + vayu.place, MaterialTheme.typography.titleSmall, AtemColors.Text)
                Text(italicSanskrit(vayu.text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
            }
        }
        Source(Atemlehre.vayusSource, Inset)
    }
}

/** Richtung eines *vāyu* als Wort (RN-38 `.yl-v span`). */
@Composable
private fun directionOf(vayu: Vayu): String = stringResource(
    when (vayu) {
        Vayu.UDANA -> R.string.lehre_vayu_up
        Vayu.PRANA -> R.string.lehre_vayu_in
        Vayu.SAMANA -> R.string.lehre_vayu_middle
        Vayu.VYANA -> R.string.lehre_vayu_out
        Vayu.APANA -> R.string.lehre_vayu_down
    },
)

/** Links der Figur (von oben), rechts der Figur (RN-38 `.yl-l`, `.yl-r`). */
private val LEFT = listOf(Vayu.UDANA, Vayu.PRANA, Vayu.SAMANA)
private val RIGHT = listOf(Vayu.VYANA, Vayu.APANA)

/** Höhe ihres Orts in Tafel-Einheiten (viewBox 38 8 124 196), auf die ein Knopf mittig zielt. */
private val ANCHOR_Y = mapOf(Vayu.UDANA to 44f, Vayu.PRANA to 94f, Vayu.SAMANA to 136f, Vayu.VYANA to 72f, Vayu.APANA to 172f)
private const val BOX_TOP = 8f
private const val BOX_H = 196f
private const val BOX_W = 124f

/** Kleiner als dieser Anteil ihrer Breite wird die Figur neben den Knöpfen nicht; sonst stehen sie darunter. */
private const val MIN_FIGURE_SHARE = 0.75f

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VayuPicker(selected: Vayu, onSelect: (Vayu) -> Unit) {
    val directions = Vayu.entries.associateWith { directionOf(it) }
    val names = Atemlehre.vayus.associateBy(LoreVayu::vayu)
    val description = stringResource(
        R.string.lehre_vayu_figure,
        Atemlehre.vayus.joinToString(", ") { "${it.name.withoutMarks()} ${directions.getValue(it.vayu)}" },
    )
    val nameStyle = MaterialTheme.typography.labelLarge
    val dirStyle = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val choiceWidth: Dp = remember(nameStyle, dirStyle, measurer, density, directions) {
        val widest = Vayu.entries.maxOf { v ->
            maxOf(
                measurer.measure(italicSanskrit(names.getValue(v).name), nameStyle, softWrap = false, maxLines = 1).size.width,
                measurer.measure(directions.getValue(v), dirStyle, softWrap = false, maxLines = 1).size.width,
            )
        }
        with(density) { widest.toDp() } + AtemSpace.Inner * 2 + AtemDimens.BorderControl * 2 + AtemSpace.Tight
    }
    BoxWithConstraints(Inset) {
        val full = maxWidth
        val room = full - choiceWidth * 2 - AtemSpace.Inner * 2
        val side = density.fontScale < LEADING_MAX_FONT_SCALE && room >= AtemDimens.VayuFigureWidth * MIN_FIGURE_SHARE
        if (side) {
            val figure = minOf(AtemDimens.VayuFigureWidth, room)
            SideLayout(figure, choiceWidth) {
                VayuFigure(selected, description, figure)
                (LEFT + RIGHT).forEach { v ->
                    LoreChoice(names.getValue(v).name, directions.getValue(v), v == selected, { onSelect(v) }, alignEnd = v in LEFT)
                }
            }
        } else {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
                VayuFigure(selected, description, minOf(AtemDimens.VayuFigureWidth, full))
                FlowRow(
                    Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                ) {
                    // In der Reihenfolge neben der Figur (RN-38: links von oben, dann rechts), nicht in der der Inhalte.
                    (LEFT + RIGHT).forEach { v ->
                        LoreChoice(names.getValue(v).name, directions.getValue(v), v == selected, { onSelect(v) }, alignEnd = false)
                    }
                }
            }
        }
    }
}

/**
 * Figur in der Mitte, links drei und rechts zwei Knöpfe (je [choice] breit), jeder mittig auf der Höhe seines Orts – stoßen
 * zwei aneinander, rückt der untere nach unten. Die Gruppe ist eine Einzelwahl; zuerst die Figur, dann links, dann rechts.
 */
@Composable
private fun SideLayout(figure: Dp, choice: Dp, content: @Composable () -> Unit) {
    Layout(content = content, modifier = Modifier.fillMaxWidth().selectableGroup()) { measurables, constraints ->
        val figW = figure.roundToPx()
        val choiceW = choice.roundToPx()
        val gap = AtemSpace.Inner.roundToPx()
        val figurePlaceable = measurables.first().measure(Constraints.fixed(figW, (figW * BOX_H / BOX_W).toInt()))
        val choices = measurables.drop(1).map { it.measure(Constraints(minWidth = choiceW, maxWidth = choiceW)) }
        val scale = figurePlaceable.height / BOX_H
        val order = LEFT + RIGHT
        fun column(vayus: List<Vayu>): List<Int> {
            var bottom = Int.MIN_VALUE
            return vayus.map { v ->
                val placeable = choices[order.indexOf(v)]
                val wanted = ((ANCHOR_Y.getValue(v) - BOX_TOP) * scale - placeable.height / 2f).toInt().coerceAtLeast(0)
                val top = if (bottom == Int.MIN_VALUE) wanted else maxOf(wanted, bottom + gap / 2)
                bottom = top + placeable.height
                top
            }
        }
        val leftTops = column(LEFT)
        val rightTops = column(RIGHT)
        val bottoms = (LEFT.mapIndexed { i, v -> leftTops[i] + choices[order.indexOf(v)].height } + RIGHT.mapIndexed { i, v -> rightTops[i] + choices[order.indexOf(v)].height })
        val width = constraints.maxWidth
        val height = maxOf(figurePlaceable.height, bottoms.max())
        layout(width, height) {
            figurePlaceable.place((width - figW) / 2, 0)
            LEFT.forEachIndexed { i, v -> choices[order.indexOf(v)].place(0, leftTops[i]) }
            RIGHT.forEachIndexed { i, v -> choices[order.indexOf(v)].place(width - choiceW, rightTops[i]) }
        }
    }
}
