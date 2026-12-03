package app.atemkraft.ui.components.v3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.FlowTileShape

/**
 * Ablauf-Knopf (Tafel `.atm-k`, designsystem-v3 §5 „drei Ablauf-Knöpfe 72“): Kachel mindestens
 * [AtemDimens.FlowTileHeight] hoch, Rand [AtemColors.Edge], Symbol und Wort `labelMedium` mittig;
 * mit [primary] Glut gefüllt (Weiter in der Pause – die eine Glut-Fläche, Merker [EmberFill]). Darunter leise die Geste
 * ([gesture], „tippen“, „lang drücken“), für TalkBack ausgeblendet: Den Namen [spoken] trägt die
 * Kachel („Pause. Geste: irgendwo tippen“). Jede Geste hat so ihren Knopf (N5). Das Wort bricht nur
 * zwischen Wörtern um.
 */
@Composable
fun FlowTile(
    icon: ImageVector,
    label: String,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gesture: String? = null,
    primary: Boolean = false,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
        val container = if (primary) AtemColors.Ember else Color.Transparent
        val content = if (primary) AtemColors.OnEmber else AtemColors.Text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AtemDimens.FlowTileHeight)
                .clip(FlowTileShape)
                .background(container)
                .border(AtemDimens.BorderControl, if (primary) AtemColors.Ember else AtemColors.Edge, FlowTileShape)
                .then(if (primary) Modifier.emberFill() else Modifier)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = spoken }
                .padding(horizontal = AtemDimens.GapTiny, vertical = AtemDimens.GapSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny, Alignment.CenterVertically),
        ) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: das Wort ist der Name
            Text(label, style = MaterialTheme.typography.labelMedium, color = content, textAlign = TextAlign.Center)
        }
        if (gesture != null) {
            Text(
                gesture,
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics {}, // Abweichung A11Y-02: die Geste steht schon im Namen der Kachel
            )
        }
    }
}

/**
 * Gleich breite Elemente nebeneinander (Ablauf-Kacheln, Knöpfe nebeneinander), gleich
 * hoch. Passt das längste Wort eines Elements nicht in seine Breite (große Schrift, langer Name),
 * stehen alle untereinander über die volle Breite – so bricht kein Wort (LAYOUT-03). [slots]: Plätze in
 * der Reihe; weniger Elemente lassen ihren Platz leer.
 */
@Composable
fun EvenRow(
    modifier: Modifier = Modifier,
    slots: Int = 0,
    gap: Dp = AtemDimens.GapSmall,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier) { measurables, constraints ->
        val width = constraints.maxWidth
        val gapPx = gap.roundToPx()
        if (measurables.isEmpty()) return@Layout layout(width, 0) {}
        val count = maxOf(slots, measurables.size)
        val cell = (width - gapPx * (count - 1)) / count
        val stacked = measurables.any { it.minIntrinsicWidth(Constraints.Infinity) > cell }
        if (stacked) {
            val placeables = measurables.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
            val height = placeables.sumOf { it.height } + gapPx * (placeables.size - 1)
            layout(width, height) {
                var y = 0
                placeables.forEach {
                    it.placeRelative(0, y)
                    y += it.height + gapPx
                }
            }
        } else {
            val rowHeight = measurables.maxOf { it.maxIntrinsicHeight(cell) }.coerceAtLeast(constraints.minHeight)
            val placeables = measurables.map { it.measure(Constraints(minWidth = cell, maxWidth = cell, minHeight = rowHeight, maxHeight = rowHeight)) }
            layout(width, rowHeight) {
                placeables.forEachIndexed { i, p -> p.placeRelative(i * (cell + gapPx), 0) }
            }
        }
    }
}

/**
 * Schalter in einer Zeile (Tafel `.es-sch` in RN-45c, Einstellungen): [title] `titleMedium` und
 * darunter [meta], am Ende das Wort „an“/„aus“ (Gewicht bleibt, TYPO-01) und die Bahn mit Knopf. Die ganze Zeile ist der
 * Schalter (Rolle Schalter, Name = Titel, Zustand „an“/„aus“), mindestens 48 dp hoch. An: Bahn
 * [AtemColors.Text2] gefüllt, Knopf rechts – keine Glut, die gehört der Hauptaktion.
 */
@Composable
fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    meta: String? = null,
) {
    val state = stringResource(if (checked) R.string.v3_on else R.string.v3_off)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.MinTouchTarget)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics(mergeDescendants = true) { stateDescription = state },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
            if (meta != null) Text(meta, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
        Row(
            modifier = Modifier.clearAndSetSemantics {}, // Abweichung A11Y-02: Wort und Bahn zeigen den Zustand, den die Zeile ansagt
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        ) {
            Text(
                state,
                style = MaterialTheme.typography.bodyMedium,
                color = if (checked) AtemColors.Text else AtemColors.Text2,
            )
            SwitchTrack(checked)
        }
    }
}

@Composable
private fun SwitchTrack(checked: Boolean) {
    val track = if (checked) AtemColors.Text2 else AtemColors.Text3
    Box(
        modifier = Modifier
            .size(AtemDimens.SwitchTrackWidth, AtemDimens.SwitchTrackHeight)
            .clip(CircleShape)
            .background(if (checked) track else Color.Transparent)
            .border(AtemDimens.BorderControl, track, CircleShape)
            .padding(horizontal = AtemDimens.SwitchThumbInset),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .size(AtemDimens.SwitchThumb)
                .clip(CircleShape)
                .background(if (checked) AtemColors.Black else AtemColors.Text3),
        )
    }
}

/**
 * Fortschritt beim Atmen als Haarlinie am unteren Rand der Bühne (G3, Entscheidung 2026-12-02): nie auf der Atemfigur,
 * sondern darunter, so breit wie die Bühne. Spur [AtemColors.Line], vorbei [AtemColors.Text3] von links (leise, keine
 * Glut: Zeit ist keine Atemphase); [progress] 0…1 sekundengenau aus der Uhr des Laufs. Nur, wenn „Fortschritt“
 * eingeschaltet ist (ab Werk aus).
 */
@Composable
fun ProgressHairline(progress: Float, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .height(AtemDimens.ProgressHairline)
            .clearAndSetSemantics {}, // Abweichung A11Y-02: leise Zeichnung; die Zeit sagen „Wo bin ich?“ und die Pause
    ) {
        val y = size.height / 2
        drawLine(AtemColors.Line, Offset(0f, y), Offset(size.width, y), strokeWidth = size.height)
        val done = size.width * progress.coerceIn(0f, 1f)
        if (done > 0f) drawLine(AtemColors.Text3, Offset(0f, y), Offset(done, y), strokeWidth = size.height)
    }
}
