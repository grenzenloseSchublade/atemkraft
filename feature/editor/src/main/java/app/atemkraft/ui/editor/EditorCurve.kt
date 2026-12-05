package app.atemkraft.ui.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.feature.editor.R
import app.atemkraft.ui.components.v3.curve.AXIS_EPSILON
import app.atemkraft.ui.components.v3.curve.CurveHandle
import app.atemkraft.ui.components.v3.curve.CurveLayout
import app.atemkraft.ui.components.v3.curve.CurveMetrics
import app.atemkraft.ui.components.v3.curve.curveHandles
import app.atemkraft.ui.components.v3.curve.curveLabelSpots
import app.atemkraft.ui.components.v3.curve.nearestHandle
import app.atemkraft.ui.components.v3.curve.nearestSegment
import app.atemkraft.ui.components.v3.curve.pointAt
import app.atemkraft.ui.components.v3.curve.startOf
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.tabularFigures
import kotlin.math.roundToInt

/**
 * Atemkurve des Editors v3 (Tafel RN-27 `.ed-kv`): die Folge [pattern] als eine Linie in Glut – Ein- und Ausatmen als
 * weiche Bögen, Halten waagrecht –, oben „voll“, unten „leer“ (gestrichelt in [AtemColors.Line], die Wörter in
 * [AtemColors.Text3]), darunter die Zeitleiste mit Sekunden. Hinter dem letzten Griff deutet ein gestrichelter Rest den
 * nächsten Atemzug an. Über der gewählten Phase [selected] liegt eine leise Fläche, ihr Griff ist hell mit Schein, ihre
 * Sekunden stehen in [AtemColors.Text] (die übrigen in [AtemColors.Text2], gleiches Gewicht). Phasen unterscheiden sich durch Lage und
 * Wort (Werkzeug, Ablauf), nicht durch Farbe.
 *
 * Bedienung wie 2.11 (MUSTER-10, Geometrie aus `ui/components/v3/curve`): Ein Tipp auf einen Griff oder eine Linie wählt
 * die Phase ([onSelect]); waagrechtes Ziehen an einem Griff ändert ihre Dauer in ganzen Sekunden 1–30 ([onChangeSeconds]),
 * spätere Phasen rücken mit, je Raste ein Tick; ein senkrechtes Wischen scrollt die Seite. Die Zeitachse bleibt beim
 * Ziehen stehen und rechnet erst danach neu (sanft, bei „Bewegung reduzieren“ sofort). Griffe haben 48 dp Tippfläche, bei
 * Überlappung gewinnt der nähere.
 *
 * TalkBack: ein Knoten mit der Folge in Worten („Atemkurve: Einatmen 4 Sekunden, …“); Ziehen ist nie Pflicht – Auswahl,
 * Sekunden, Einfügen und Entfernen hat das Werkzeug darunter.
 *
 * Vorschau ([previewTime], Sekunden im Atemzug; null = keine): Ein Punkt in [AtemColors.Text] läuft auf der Kurve, über
 * allem (auch über den Griffen, nie verdeckt). Gelesen wird die Zeit nur beim Zeichnen – die Seite setzt sich dafür
 * nicht neu. Ziehen an einem Griff meldet [onDragStart] (die Seite hält die Vorschau an).
 */
@Composable
internal fun EditorCurve(
    pattern: FreePattern,
    selected: Int,
    onSelect: (Int) -> Unit,
    onChangeSeconds: (index: Int, seconds: Int) -> Unit,
    modifier: Modifier = Modifier,
    previewTime: (() -> Float)? = null,
    onDragStart: () -> Unit = {},
) {
    val currentPattern by rememberUpdatedState(pattern)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentOnChange by rememberUpdatedState(onChangeSeconds)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val haptic = LocalHapticFeedback.current
    val metrics = rememberEditorCurveMetrics()
    val reduceMotion = rememberReduceMotion()

    // Ziehen: welche Phase, und die Achse, die bis zum Loslassen stehen bleibt.
    var drag by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val axisTarget = drag?.second ?: pattern.axisSeconds()
    val axis by animateFloatAsState(axisTarget.toFloat(), animationSpec = if (reduceMotion) snap() else spring(), label = "editorAxis")
    val currentAxis by rememberUpdatedState(axis)
    val currentAxisTarget by rememberUpdatedState(axisTarget)
    val description = stringResource(R.string.editor_curve_spoken, pattern.spokenDescription())
    val density = LocalDensity.current

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(with(density) { metrics.preferredHeight.toDp() })
            .clipToBounds()
            .semantics { contentDescription = description }
            .pointerInput(metrics) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val start = currentPattern
                    val layout = metrics.layout(size.width.toFloat(), currentAxis, currentAxisTarget, size.height.toFloat())
                    val handle = nearestHandle(curveHandles(start, layout), down.position, layout.touchRadius)
                    if (handle == null) {
                        // Neben den Griffen wählt ein Tipp auf eine Linie ihre Phase; ein Wischen scrollt die Seite.
                        val line = nearestSegment(start, layout, down.position, layout.touchRadius / 2f) ?: return@awaitEachGesture
                        val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                        if ((up.position - down.position).getDistance() <= viewConfiguration.touchSlop) {
                            up.consume()
                            currentOnSelect(line)
                        }
                        return@awaitEachGesture
                    }
                    val index = handle.index
                    var first: PointerInputChange? = null
                    val dragStart = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ ->
                        change.consume()
                        first = change
                    }
                    if (dragStart == null) {
                        val up = currentEvent.changes.firstOrNull { it.id == down.id }
                        val still = up != null && (up.position - down.position).getDistance() <= viewConfiguration.touchSlop
                        if (up != null && still && up.changedToUp() && !up.isConsumed) {
                            up.consume()
                            currentOnSelect(index)
                        }
                        return@awaitEachGesture
                    }
                    currentOnDragStart()
                    currentOnSelect(index)
                    drag = index to currentAxisTarget
                    val phaseStart = layout.xAt(start.startOf(index).toFloat())
                    // Griffstelle relativ zum Phasenende: Wer neben die Mitte greift, verschiebt nichts, bis der Finger zieht.
                    val grab = down.position.x - handle.center.x
                    var last = start.phases[index].seconds
                    val follow = { change: PointerInputChange ->
                        change.consume()
                        val value = ((change.position.x - grab - phaseStart) / layout.pxPerSecond).roundToInt().coerceIn(FreePattern.SECONDS_RANGE)
                        if (value != last) {
                            last = value
                            currentOnChange(index, value)
                            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        }
                    }
                    try {
                        first?.let(follow)
                        drag(dragStart.id, follow)
                    } finally {
                        drag = null
                    }
                }
            },
    ) {
        val layout = metrics.layout(size.width, axis, axisTarget, size.height)
        drawGrid(layout)
        drawSelection(pattern, selected, layout)
        drawLine(pattern, layout)
        drawLabels(pattern, selected, layout, metrics)
        curveHandles(pattern, layout).sortedBy { it.index == selected }.forEach { drawHandle(it, it.index == selected) }
        previewTime?.let { time -> drawCircle(AtemColors.Text, radius = AtemDimens.MechanicsDot.toPx() / 2f, center = pattern.pointAt(time(), layout)) }
    }
}

/**
 * Maße der Atemkurve v3 aus den Tokens: Sekunden in `labelMedium`, Zahlen und „voll“/„leer“ in `labelSmall`, Abstand
 * „voll“–„leer“ [AtemDimens.CurveSpan], Griffe [AtemDimens.CurveHandle] und – als gewählter Griff gerechnet – sein
 * Schein [AtemDimens.CurveHalo], damit keine Beschriftung in ihn ragt; Innenrand [AtemSpace.TextEdge] wie jedes Band.
 */
@Composable
internal fun rememberEditorCurveMetrics(): CurveMetrics {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer(cacheSize = MEASURE_CACHE)
    // Sekunden über der Kurve und an der Zeitleiste ändern sich beim Ziehen: gleich breite Ziffern (TYPO-04).
    val labelStyle = MaterialTheme.typography.labelMedium.tabularFigures().copy(color = AtemColors.Text2)
    val smallStyle = MaterialTheme.typography.labelSmall.tabularFigures().copy(color = AtemColors.Text3)
    val suffix = stringResource(R.string.editor_seconds, 0).removePrefix("0")
    val full = stringResource(R.string.editor_curve_full)
    val empty = stringResource(R.string.editor_curve_empty)
    return remember(density, measurer, labelStyle, smallStyle, suffix, full, empty) {
        with(density) {
            CurveMetrics(
                measurer = measurer,
                phaseStyle = labelStyle,
                smallStyle = smallStyle,
                secondsSuffix = suffix,
                fullLabel = full,
                emptyLabel = empty,
                labelHeight = measurer.measure("30$suffix", labelStyle).size.height.toFloat(),
                smallHeight = measurer.measure("30$suffix", smallStyle).size.height.toFloat(),
                gapTiny = AtemSpace.Tight.toPx(),
                gapSmall = AtemSpace.Inner.toPx(),
                hairline = AtemDimens.BorderControl.toPx(),
                inset = AtemSpace.TextEdge.toPx(),
                span = AtemDimens.CurveSpan.toPx(),
                spanMin = AtemDimens.CurveSpanMin.toPx(),
                handle = AtemDimens.CurveHandle.toPx(),
                handleSelected = AtemDimens.CurveHalo.toPx(),
                touch = AtemDimens.MinTouchTarget.toPx(),
                labelSpacing = AtemDimens.CurveLabelMinSpacing.toPx(),
                tickSpacing = AtemDimens.CurveTickMinSpacing.toPx(),
            )
        }
    }
}

/** Linien „voll“ und „leer“ (gestrichelt) mit ihren Wörtern, die Zeitleiste mit Strichen und Sekunden. */
private fun DrawScope.drawGrid(layout: CurveLayout) {
    val thin = AtemDimens.BorderThin.toPx()
    val dashed = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.FormDashOn.toPx(), AtemDimens.FormDashOff.toPx()))
    listOf(layout.yFull, layout.yEmpty).forEach { y ->
        drawLine(AtemColors.Line, Offset(layout.gapSmall, y), Offset(size.width - layout.gapSmall, y), strokeWidth = thin, pathEffect = dashed)
    }
    val full = layout.measurer.measure(layout.fullLabel, layout.smallStyle)
    val empty = layout.measurer.measure(layout.emptyLabel, layout.smallStyle)
    drawText(full, AtemColors.Text3, Offset(layout.gapSmall, layout.yFull - layout.hairline - full.size.height))
    drawText(empty, AtemColors.Text3, Offset(layout.gapSmall, layout.yEmpty + layout.hairline))
    // Zeitleiste: Grundlinie, feine Striche, längere an den Zahlen; „s“ nur an der letzten Zahl.
    val control = AtemDimens.BorderControl.toPx()
    drawLine(AtemColors.Line, Offset(layout.gapSmall, layout.ticksTop), Offset(size.width - layout.gapSmall, layout.ticksTop), control)
    var second = 0
    while (second <= layout.axis + AXIS_EPSILON) {
        val x = layout.xAt(second.toFloat())
        val major = second % layout.labelStep == 0
        drawLine(AtemColors.Text3, Offset(x, layout.ticksTop), Offset(x, layout.ticksTop + if (major) layout.gapSmall else layout.gapTiny), control)
        second += layout.minorStep
    }
    layout.tickLabels().forEach { (s, text) ->
        val result = layout.measurer.measure(text, layout.smallStyle)
        drawText(result, AtemColors.Text3, Offset(layout.xAt(s.toFloat()) - result.size.width / 2f, layout.tickLabelTop))
    }
}

/** Leise Fläche über der gewählten Phase, von „voll“ (mit Platz für den Schein) bis zur Zeitleiste. */
private fun DrawScope.drawSelection(pattern: FreePattern, selected: Int, layout: CurveLayout) {
    if (selected !in pattern.phases.indices) return
    val from = layout.xAt(pattern.startOf(selected).toFloat())
    val to = layout.xAt((pattern.startOf(selected) + pattern.phases[selected].seconds).toFloat())
    val top = layout.yFull - layout.handleSelected / 2f
    drawRect(AtemColors.Ember.copy(alpha = AtemAlpha.CurveSelection), Offset(from, top), Size(to - from, layout.ticksTop - top))
}

/** Die Kurve: Ein und Aus als weiche Bögen (Kontrollpunkte auf halber Strecke), Halten waagrecht; danach der Rest gestrichelt. */
private fun DrawScope.drawLine(pattern: FreePattern, layout: CurveLayout) {
    val levels = pattern.levels()
    val path = Path()
    var t = 0
    pattern.phases.forEachIndexed { i, phase ->
        val x0 = layout.xAt(t.toFloat())
        val y0 = layout.yAt(levels[i].from)
        t += phase.seconds
        val x1 = layout.xAt(t.toFloat())
        val y1 = layout.yAt(levels[i].to)
        if (i == 0) path.moveTo(x0, y0)
        if (phase.type == FreePhaseType.HOLD) {
            path.lineTo(x1, y1)
        } else {
            val mid = (x0 + x1) / 2f
            path.cubicTo(mid, y0, mid, y1, x1, y1)
        }
    }
    val end = layout.xAt(t.toFloat())
    val endY = layout.yAt(levels.last().to)
    val tailEnd = layout.xAt(layout.axis)
    if (tailEnd > end) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.MechanicsDashOn.toPx(), AtemDimens.MechanicsDashOff.toPx()))
        drawLine(AtemColors.Ember.copy(alpha = AtemAlpha.CurveTail), Offset(end, endY), Offset(tailEnd, endY), AtemDimens.CurveTailStroke.toPx(), pathEffect = dash)
    }
    drawPath(path, AtemColors.Ember, style = Stroke(width = AtemDimens.CurveStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * „4 s“ je Phase, nur wo frei (`curveLabelSpots`: kein Griff, kein Wort, keine Linie berührt); die gewählte zuerst und in
 * [AtemColors.Text] statt [AtemColors.Text2] – gleiches Gewicht, die Breite springt nicht (TYPO-01).
 */
private fun DrawScope.drawLabels(pattern: FreePattern, selected: Int, layout: CurveLayout, metrics: CurveMetrics) {
    val texts = pattern.phases.map { phase -> layout.measurer.measure(layout.phaseLabel(phase.seconds), metrics.phaseStyle) }
    val spots = curveLabelSpots(pattern, selected, layout, size.width, texts.map { Size(it.size.width.toFloat(), it.size.height.toFloat()) })
    spots.forEachIndexed { i, spot ->
        if (spot != null) drawText(texts[i], if (i == selected) AtemColors.Text else AtemColors.Text2, spot.topLeft)
    }
}

/** Griff: Ring in Glut auf dem Grund der Karte; der gewählte hell mit Schein. */
private fun DrawScope.drawHandle(handle: CurveHandle, selected: Boolean) {
    val ring = AtemDimens.BorderChosen.toPx()
    val radius = AtemDimens.CurveHandle.toPx() / 2f
    if (selected) drawCircle(AtemColors.Ember.copy(alpha = AtemAlpha.CurveHandleHalo), radius = AtemDimens.CurveHalo.toPx() / 2f, center = handle.center)
    drawCircle(if (selected) AtemColors.FigureLight else AtemColors.Surface1, radius = radius, center = handle.center)
    drawCircle(AtemColors.Ember, radius = radius - ring / 2f, center = handle.center, style = Stroke(width = ring))
}

/** Zahlen, Sekunden und Wörter einer Kurve mit 12 Phasen passen in den Zwischenspeicher. */
private const val MEASURE_CACHE = 48
