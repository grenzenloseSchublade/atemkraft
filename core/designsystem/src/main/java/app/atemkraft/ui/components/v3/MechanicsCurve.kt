package app.atemkraft.ui.components.v3

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.CircleFractions
import app.atemkraft.domain.Mechanics
import app.atemkraft.domain.MechanicsPart
import app.atemkraft.domain.MechanicsStep
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RepeatKind
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlin.math.sqrt

/**
 * Mechanik der Tafel (RN-3, RN-15, RN-17, RN-49 `taf-kurve`): eine ganze Runde im echten Takt als Kurve in Glut
 * (oben = eingeatmet, unten = ausgeatmet), darüber die Phasenwörter (`labelMedium` [AtemColors.Text]), an der
 * Achse die Sekunden ([AtemColors.Text3]) an jeder Phasengrenze, darunter Seiten und Füllstand („links“, „voll“,
 * [AtemColors.Text2]), gestrichelte Hilfslinien an den Grenzen. Darunter die Zeile [line] ([mechanicsLine]).
 *
 * Mehrteilige Runden (Wim Hof, Feueratmung, [Mechanics.drawable] false) stehen in **Abschnitten**: der
 * wiederholte Teil als Zacken („30 Atemzüge“), offenes Halten gepunktet („halten“, „leer · offen“), feste
 * Phasen in ihrer Zeit; die Breiten sind gestaucht (Wurzel der Dauer), die Achse zählt nur bis zum offenen
 * Halten und hat Striche nach jedem wiederholten Teil und am Ende einer festen Runde. Ein Punkt ([AtemDimens.MechanicsDot], [AtemColors.Text]) läuft endlos im Takt über die Kurve (wie in
 * 2.11, Ausnahme MOTION-02) – nur, wo die Zeitachse ehrlich ist ([Mechanics.drawable]), nur ohne „Bewegung
 * reduzieren“ und nur mit [running] (die Tafel liegt nicht unter dem Vollbild; sonst steht auch seine
 * Bildschleife).
 *
 * Passt ein Wort nicht neben das vorige (Schrift 2,0, 360 dp), weicht es eine Zeile nach unten aus; passt es
 * auch dort nicht, entfällt es in der Zeichnung – nie überlappend. Sekunden an der Achse, die nicht passen,
 * entfallen ebenso; die letzte („22 s“) bleibt.
 *
 * TalkBack: die Kurve ist **ein** Knoten (Rolle Bild) mit dem Takt in Worten ([spoken], [mechanicsSpoken]),
 * ohne Live-Region; die Zeile darunter ist für TalkBack ausgeblendet (sonst doppelt), bleibt aber für die
 * Prüfungen auf Wortbruch und Abschneiden im Baum.
 */
@Composable
fun MechanicsCurve(
    mechanics: Mechanics,
    modifier: Modifier = Modifier,
    running: Boolean = true,
    line: String = mechanicsLine(mechanics),
    spoken: String = mechanicsSpoken(mechanics),
) {
    val pieces = mechanicsPieces(mechanics)
    val ticks = mechanicsTicks(mechanics)
    val wordStyle = MaterialTheme.typography.labelMedium
    val smallStyle = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val reduceMotion = rememberReduceMotion()
    val rhythm = mechanics.rhythm
    val animate = rhythm != null && running && !reduceMotion
    var time by remember(rhythm, animate) { mutableLongStateOf(0L) }
    if (animate) {
        LaunchedEffect(rhythm) {
            // Endlos über die Endlos-Variante, damit Tests mit Sperre nicht ewig auf Leerlauf warten.
            val start = withInfiniteAnimationFrameMillis { it }
            while (true) {
                withInfiniteAnimationFrameMillis { now -> time = now - start }
            }
        }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val width = constraints.maxWidth.toFloat()
            val density = LocalDensity.current
            val layout = remember(pieces, ticks, width, density, wordStyle, smallStyle, measurer) {
                with(density) {
                    MechanicsLayout.of(
                        pieces = pieces,
                        ticks = ticks,
                        width = width,
                        inset = AtemSpace.Inner.toPx(),
                        gap = AtemSpace.Inner.toPx(),
                        measurer = measurer,
                        wordStyle = wordStyle,
                        smallStyle = smallStyle,
                        vertical = Vertical(
                            curveGap = AtemSpace.Inner.toPx(),
                            span = AtemDimens.MechanicsSpan.toPx(),
                            axisGap = AtemDimens.MechanicsAxisGap.toPx(),
                            labelGap = AtemSpace.Tight.toPx(),
                        ),
                    )
                }
            }
            val heightDp = with(density) { layout.height.toDp() }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(heightDp)
                    .semantics {
                        contentDescription = spoken
                        role = Role.Image
                    },
            ) {
                drawMechanics(mechanics, layout, if (animate) time else null)
            }
        }
        // Für TalkBack ausgeblendet: Die Kurve sagt dasselbe in Worten („22 Sekunden“ statt „22 s“). Über die volle Breite, auch an
        // Punkten geteilt: Unter dem Kopf eines Blatts mit ✕ läuft Text bis zur Inhaltskante (ANATOMIE, Kurz-Tafel).
        BoxWithConstraints(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { hideFromAccessibility() }) {
            Text(dotLines(line, smallStyle, constraints.maxWidth, measurer), style = smallStyle, color = AtemColors.Text2, modifier = Modifier.fillMaxWidth())
        }
    }
}

/**
 * Ein gezeichneter Abschnitt: [start] bis [end] als Anteil der Breite, das Phasenwort [word] darüber, [side]
 * darunter. [part] und [step] sagen, was gezeichnet wird.
 */
private data class Piece(
    val start: Float,
    val end: Float,
    val word: String?,
    val side: String?,
    val part: MechanicsPart,
    val step: MechanicsStep?,
)

/** Ein Strich an der Achse bei [at] (Anteil der Breite), beschriftet mit [label]; [guide] zeichnet die Hilfslinie. */
private data class Tick(val at: Float, val label: String, val guide: Boolean)

/** Abschnitte der Kurve mit ihren Wörtern: im echten Takt ([Mechanics.drawable]) oder in gestauchten Abschnitten. */
@Composable
private fun mechanicsPieces(mechanics: Mechanics): List<Piece> {
    val rhythm = mechanics.rhythm
    val pieces = mutableListOf<Piece>()
    if (rhythm != null) {
        val cycle = rhythm.cycleMillis.coerceAtLeast(1L).toFloat()
        var t = 0L
        mechanics.parts.forEach { part ->
            (part as MechanicsPart.Timed).steps.forEach { step ->
                pieces += Piece(t / cycle, (t + step.millis) / cycle, phaseWord(step.type), stepSide(step, withSeconds = false), part, step)
                t += step.millis
            }
        }
        return pieces
    }
    val weights = mechanics.parts.map { sqrt(partMillis(it).toFloat() / MILLIS_PER_SECOND) }
    val total = weights.sum().coerceAtLeast(MIN_WEIGHT)
    var at = 0f
    mechanics.parts.forEachIndexed { i, part ->
        val share = weights[i] / total
        when (part) {
            is MechanicsPart.Repeated -> pieces += Piece(at, at + share, repeatedText(part), null, part, null)

            is MechanicsPart.Open -> pieces += Piece(
                at,
                at + share,
                stringResource(R.string.v3_mech_hold),
                stringResource(R.string.v3_mech_pair, levelWord(part.level), stringResource(R.string.v3_mech_open)),
                part,
                null,
            )

            is MechanicsPart.Timed -> {
                val millis = part.millis.coerceAtLeast(1L).toFloat()
                var t = 0L
                part.steps.forEach { step ->
                    val from = at + share * t / millis
                    t += step.millis
                    pieces += Piece(from, at + share * t / millis, phaseWord(step.type), stepSide(step, withSeconds = true), part, step)
                }
            }
        }
        at += share
    }
    return pieces
}

/** Sekunden an der Achse: an jeder Phasengrenze; in Abschnitten nur bis zum ersten offenen Halten. */
@Composable
private fun mechanicsTicks(mechanics: Mechanics): List<Tick> {
    val rhythm = mechanics.rhythm
    val ticks = mutableListOf<Tick>()
    if (rhythm != null) {
        val cycle = rhythm.cycleMillis.coerceAtLeast(1L)
        ticks += Tick(0f, ZERO, guide = false)
        var t = 0L
        rhythm.steps.forEachIndexed { i, step ->
            t += step.millis
            val last = i == rhythm.steps.lastIndex
            val label = if (last) stringResource(R.string.v3_mech_seconds, secondsText(t)) else secondsText(t)
            ticks += Tick(t.toFloat() / cycle, label, guide = !last)
        }
        return ticks
    }
    val weights = mechanics.parts.map { sqrt(partMillis(it).toFloat() / MILLIS_PER_SECOND) }
    val total = weights.sum().coerceAtLeast(MIN_WEIGHT)
    val untilOpen = mechanics.parts.indexOfFirst { it is MechanicsPart.Open }.let { if (it < 0) mechanics.parts.size else it }
    if (untilOpen == 0) return ticks
    ticks += Tick(0f, ZERO, guide = false)
    // Striche nach jedem wiederholten Teil („90 s“ nach 30 Atemzügen) und am Ende einer Runde ohne offenes Halten;
    // kurze Übergänge (Wim Hof „ganz aus“, 2 s) bekommen keinen eigenen, sonst stünden „90“ und „92 s“ aneinander.
    var at = 0f
    var t = 0L
    for (i in 0 until untilOpen) {
        at += weights[i] / total
        t += partMillis(mechanics.parts[i])
        val end = untilOpen == mechanics.parts.size && i == untilOpen - 1
        if (mechanics.parts[i] is MechanicsPart.Repeated || end) ticks += Tick(at, secondsText(t), guide = false)
    }
    val last = ticks.last()
    if (ticks.size > 1) ticks[ticks.lastIndex] = last.copy(label = stringResource(R.string.v3_mech_seconds, last.label))
    return ticks
}

/** Das Wort unter einer Phase: Seite (Nadi Shodhana), bei Halten der Füllstand, in Abschnitten mit den Sekunden. */
@Composable
private fun stepSide(step: MechanicsStep, withSeconds: Boolean): String? {
    sideWord(step.side)?.let { return it }
    if (!step.hold || (step.level.from > 0f && step.level.from < 1f)) return null
    val level = levelWord(step.level.from)
    return if (withSeconds) stringResource(R.string.v3_mech_pair, level, stringResource(R.string.v3_mech_seconds, secondsText(step.millis))) else level
}

@Composable
private fun levelWord(level: Float): String = stringResource(if (level < HALF) R.string.v3_mech_empty else R.string.v3_mech_full)

private fun partMillis(part: MechanicsPart): Long = when (part) {
    is MechanicsPart.Timed -> part.millis
    is MechanicsPart.Repeated -> part.millis
    is MechanicsPart.Open -> OPEN_NOMINAL_MILLIS
}

/** Senkrechte Maße in Pixeln: Wörter → Kurve, Höhe der Kurve, leer → Achse (zugleich Strichlänge), Strich → Sekunden. */
private class Vertical(val curveGap: Float, val span: Float, val axisGap: Float, val labelGap: Float)

/** Ein platziertes Wort: Text, linke Kante, Oberkante; [below] steht unter der Achse (Seite, Füllstand). */
private class Placed(val text: TextLayoutResult, val left: Float, val top: Float, val below: Boolean = false)

/**
 * Die Maße der Zeichnung für eine Breite: wo die Kurve liegt (x von [x0] bis [x1], y von [yFull] bis [yEmpty]),
 * wo die Achse liegt und welche Wörter wo stehen. Wörter weichen eine Zeile aus und überlappen nie.
 */
private class MechanicsLayout(
    val x0: Float,
    val x1: Float,
    val yFull: Float,
    val yEmpty: Float,
    val axis: Float,
    val height: Float,
    val pieces: List<Piece>,
    val ticks: List<Tick>,
    val words: List<Placed>,
    val labels: List<Placed>,
) {
    fun x(fraction: Float) = x0 + (x1 - x0) * fraction

    fun y(level: Float) = yEmpty + (yFull - yEmpty) * level

    companion object {
        fun of(
            pieces: List<Piece>,
            ticks: List<Tick>,
            width: Float,
            inset: Float,
            gap: Float,
            measurer: TextMeasurer,
            wordStyle: TextStyle,
            smallStyle: TextStyle,
            vertical: Vertical,
        ): MechanicsLayout {
            val x0 = inset
            val x1 = (width - inset).coerceAtLeast(x0 + 1f)
            fun center(piece: Piece) = x0 + (x1 - x0) * (piece.start + piece.end) / 2f
            val wordH = measurer.measure(SAMPLE, wordStyle).size.height.toFloat()
            val smallH = measurer.measure(SAMPLE, smallStyle).size.height.toFloat()

            val top = placeInRows(pieces.mapNotNull { p -> p.word?.let { measurer.measure(it, wordStyle) to center(p) } }, width, gap)
            val topRows = top.maxOfOrNull { it.second + 1 } ?: 0
            val yFull = topRows * wordH + vertical.curveGap
            val yEmpty = yFull + vertical.span
            val axis = yEmpty + vertical.axisGap
            val labelTop = axis + vertical.axisGap + vertical.labelGap

            val tickLabels = placeTicks(ticks.map { measurer.measure(it.label, smallStyle) to x0 + (x1 - x0) * it.at }, width, gap)
            val sideTop = labelTop + if (tickLabels.isEmpty()) 0f else smallH
            val bottom = placeInRows(pieces.mapNotNull { p -> p.side?.let { measurer.measure(it, smallStyle) to center(p) } }, width, gap)
            val bottomRows = bottom.maxOfOrNull { it.second + 1 } ?: 0
            val height = sideTop + bottomRows * smallH

            val words = top.map { (placed, row) -> Placed(placed.text, placed.left, row * wordH) } +
                bottom.map { (placed, row) -> Placed(placed.text, placed.left, sideTop + row * smallH, below = true) }
            val labels = tickLabels.map { Placed(it.text, it.left, labelTop) }
            return MechanicsLayout(x0, x1, yFull, yEmpty, axis, height, pieces, ticks, words, labels)
        }

        /** Wörter von links nach rechts in höchstens zwei Zeilen; was in keiner Platz hat, entfällt. */
        private fun placeInRows(items: List<Pair<TextLayoutResult, Float>>, width: Float, gap: Float): List<Pair<Placed, Int>> {
            val ends = FloatArray(ROWS) { Float.NEGATIVE_INFINITY }
            return items.mapNotNull { (text, center) ->
                val w = text.size.width.toFloat()
                val left = (center - w / 2f).coerceIn(0f, (width - w).coerceAtLeast(0f))
                val row = (0 until ROWS).firstOrNull { left >= ends[it] + gap } ?: return@mapNotNull null
                ends[row] = left + w
                Placed(text, left, 0f) to row
            }
        }

        /** Beschriftung der Achse in einer Zeile: Was überlappen würde, entfällt; die letzte bleibt immer. */
        private fun placeTicks(items: List<Pair<TextLayoutResult, Float>>, width: Float, gap: Float): List<Placed> {
            val placed = mutableListOf<Placed>()
            items.forEachIndexed { i, (text, at) ->
                val w = text.size.width.toFloat()
                val left = when (i) {
                    0 -> (at - w / 2f).coerceAtLeast(0f)
                    items.lastIndex -> (at - w / 2f).coerceAtMost(width - w)
                    else -> at - w / 2f
                }.coerceIn(0f, (width - w).coerceAtLeast(0f))
                if (i == items.lastIndex) {
                    while (placed.isNotEmpty() && placed.last().left + placed.last().text.size.width + gap > left) placed.removeAt(placed.lastIndex)
                    placed += Placed(text, left, 0f)
                } else if (placed.isEmpty() || placed.last().left + placed.last().text.size.width + gap <= left) {
                    placed += Placed(text, left, 0f)
                }
            }
            return placed
        }
    }
}

/** Zeichnet Hilfslinien, Achse, Kurve, Wörter und – mit [time] – den Punkt im Takt. */
private fun DrawScope.drawMechanics(mechanics: Mechanics, layout: MechanicsLayout, time: Long?) {
    val thin = AtemDimens.BorderThin.toPx()
    val control = AtemDimens.BorderControl.toPx()
    val guide = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.FormDashOn.toPx(), AtemDimens.FormDashOff.toPx()))
    layout.ticks.filter { it.guide }.forEach { tick ->
        val x = layout.x(tick.at)
        drawLine(AtemColors.Line, Offset(x, layout.yFull), Offset(x, layout.axis), thin, pathEffect = guide)
    }
    drawLine(AtemColors.Line, Offset(0f, layout.axis), Offset(size.width, layout.axis), control)
    layout.ticks.forEach { tick ->
        val x = layout.x(tick.at)
        drawLine(AtemColors.Text3, Offset(x, layout.axis), Offset(x, layout.axis + AtemDimens.MechanicsAxisGap.toPx()), control)
    }

    val stroke = Stroke(AtemDimens.MechanicsStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val rhythm = mechanics.rhythm
    if (rhythm != null) {
        drawPath(rhythmPath(rhythm, layout.x0, layout.x1, layout.yEmpty, layout.yFull, smooth = true), AtemColors.Ember, style = stroke)
    } else {
        drawSections(layout, stroke)
    }

    layout.words.forEach { word -> drawText(word.text, color = if (word.below) AtemColors.Text2 else AtemColors.Text, topLeft = Offset(word.left, word.top)) }
    layout.labels.forEach { label -> drawText(label.text, color = AtemColors.Text3, topLeft = Offset(label.left, label.top)) }

    if (rhythm != null && time != null && rhythm.cycleMillis > 0L) {
        val now = time.mod(rhythm.cycleMillis)
        drawCircle(AtemColors.Text, AtemDimens.MechanicsDot.toPx() / 2f, Offset(layout.x(now.toFloat() / rhythm.cycleMillis), curveY(rhythm, now, layout)))
    }
}

/** Mehrteilige Runde in Abschnitten: Zacken, gepunktetes offenes Halten, feste Phasen; stetig von Teil zu Teil. */
private fun DrawScope.drawSections(layout: MechanicsLayout, stroke: Stroke) {
    val path = Path()
    var level = layout.pieces.firstOrNull()?.let { startLevel(it) } ?: 0f
    path.moveTo(layout.x(layout.pieces.firstOrNull()?.start ?: 0f), layout.y(level))
    val dots = mutableListOf<Triple<Float, Float, Float>>()
    var x = layout.x(0f)
    fun moveTo(xEnd: Float, to: Float) {
        val mid = (x + xEnd) / 2f
        if (to != level) path.cubicTo(mid, layout.y(level), mid, layout.y(to), xEnd, layout.y(to)) else path.lineTo(xEnd, layout.y(to))
        x = xEnd
        level = to
    }
    layout.pieces.forEach { piece ->
        val xEnd = layout.x(piece.end)
        when (val part = piece.part) {
            is MechanicsPart.Repeated -> {
                val strokes = part.kind == RepeatKind.STROKES
                val teeth = ((xEnd - x) / (stroke.width * TOOTH_STROKES)).toInt().coerceIn(1, part.count)
                val width = (xEnd - x) / teeth
                val (high, low) = if (strokes) STROKE_TOP to STROKE_LOW else BREATH_HIGH to BREATH_LOW
                val end = part.steps.lastOrNull()?.level?.to ?: level
                repeat(teeth) { k ->
                    val start = x
                    if (strokes) {
                        moveTo(start + width / 2f, low)
                        moveTo(start + width, high)
                    } else {
                        moveTo(start + width / 2f, high)
                        moveTo(start + width, if (k == teeth - 1) end else low)
                    }
                }
            }

            is MechanicsPart.Open -> {
                dots += Triple(x, xEnd, layout.y(level))
                x = xEnd
                path.moveTo(x, layout.y(level))
            }

            is MechanicsPart.Timed -> {
                val step = checkNotNull(piece.step)
                when {
                    step.type == PhaseType.REST -> {
                        moveTo((x + xEnd) / 2f, REST_LOW)
                        moveTo(xEnd, CircleFractions.REST)
                    }

                    step.hold -> moveTo(xEnd, level)

                    else -> moveTo(xEnd, step.level.to)
                }
            }
        }
    }
    drawPath(path, AtemColors.Ember, style = stroke)
    val dotted = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.MechanicsDashOn.toPx(), AtemDimens.MechanicsDashOff.toPx()))
    dots.forEach { (from, to, y) -> drawLine(AtemColors.Ember, Offset(from, y), Offset(to, y), stroke.width, StrokeCap.Round, pathEffect = dotted) }
}

/** Füllstand, an dem die Zeichnung beginnt. */
private fun startLevel(piece: Piece): Float = when (val part = piece.part) {
    is MechanicsPart.Repeated -> if (part.kind == RepeatKind.STROKES) STROKE_TOP else part.steps.firstOrNull()?.level?.from ?: 0f
    is MechanicsPart.Open -> part.level
    is MechanicsPart.Timed -> piece.step?.level?.from ?: 0f
}

/**
 * Höhe der Kurve zur Zeit [millis]: auf dem Bogen, den [rhythmPath] zeichnet (Kontrollpunkte in der Mitte jeder
 * Phase), nicht linear – sonst liefe der Punkt neben der Linie.
 */
private fun curveY(rhythm: BreathRhythm, millis: Long, layout: MechanicsLayout): Float {
    var rest = millis
    rhythm.steps.forEach { step ->
        if (rest < step.millis) {
            val u = rest.toFloat() / step.millis
            val from = step.level.from
            val to = step.level.to
            if (from == to) return layout.y(from)
            // x(s) = 1,5 s − 1,5 s² + s³ steigt streng; s durch Halbieren, dann y(s) = 3 s² − 2 s³.
            var lo = 0f
            var hi = 1f
            repeat(BISECTIONS) {
                val s = (lo + hi) / 2f
                if (BEZIER_X_A * s - BEZIER_X_A * s * s + s * s * s < u) lo = s else hi = s
            }
            val s = (lo + hi) / 2f
            return layout.y(from + (to - from) * (BEZIER_Y_A * s * s - BEZIER_Y_B * s * s * s))
        }
        rest -= step.millis
    }
    return layout.y(rhythm.steps.lastOrNull()?.level?.to ?: 0f)
}

private const val ZERO = "0"
private const val SAMPLE = "Ag"
private const val ROWS = 2
private const val HALF = 0.5f
private const val MILLIS_PER_SECOND = 1000f
private const val MIN_WEIGHT = 0.001f

/** Offenes Halten bekommt in Abschnitten die Breite von so viel Zeit (gezeichnet, keine Zeit; wie in den Listen). */
private const val OPEN_NOMINAL_MILLIS = 40_000L

/** Ein Zacken ist mindestens so viele Strichbreiten breit. */
private const val TOOTH_STROKES = 3f

// Wiederholte Atemzüge und Stöße sind Zeichnung (Tafel RN-17: Zacken zwischen 76 und 36 im Raster 80…28).
private const val BREATH_HIGH = 0.85f
private const val BREATH_LOW = 0.15f
private const val STROKE_TOP = 0.75f
private const val STROKE_LOW = 0.4f
private const val REST_LOW = 0.3f

private const val BISECTIONS = 12
private const val BEZIER_X_A = 1.5f
private const val BEZIER_Y_A = 3f
private const val BEZIER_Y_B = 2f
