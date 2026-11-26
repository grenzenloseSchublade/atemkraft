package app.atemkraft.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import app.atemkraft.R
import app.atemkraft.domain.BreathSide
import app.atemkraft.domain.PhaseType
import app.atemkraft.ui.theme.BreathExhale
import app.atemkraft.ui.theme.BreathHold
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.VayuFigureFill
import app.atemkraft.ui.theme.VayuFigureOutline
import app.atemkraft.ui.theme.rememberAnimationsEnabled

/** Sicht der Figur „Ein Atemzug“: der Körper (Studienlage) oder die Yoga-Lehre – nie übereinander. */
enum class BreathFigureView { BODY, LORE }

/** Antippbare Körperpunkte der Figur. */
enum class BodyPoint { NOSE, LUNG, DIAPHRAGM, HEART }

/**
 * Figur „Ein Atemzug“ (Entwurf Phase 3, Grundlage Entwurf 1 vom 2026-10-25, Eigentümer 2026-11-26):
 * ein schemenhafter Oberkörper von vorn – Kopf mit Nase, Hals mit Luftröhre, zwei Lungenflügel,
 * Herz, Zwerchfell als Kuppel; unten waagerecht abgeschnitten. Gleiche Eingänge wie der Atemkreis:
 * [fraction] ist der Füllstand 0…1 (`CircleFractions`), [phase] die laufende Phase, [side] die
 * Nasenseite (Nadi Shodhana).
 *
 * Zeichenregeln (genau fünf, [docs/spec/lernen.md](../../../../../../../docs/spec/lernen.md)):
 * 1. Proportionen nach Kopfmaß: Kopf 1, Hals ½, Schultern 3 Köpfe breit, Schnitt 4 Köpfe unter dem Kinn.
 * 2. Nur Fläche und ein Umriss in einer Strichstärke; keine Schatten, kein Gesicht außer der Nase.
 * 3. Organe als ruhige Flächen ohne Binnenlinien; Luftröhre eine Linie, die sich einmal teilt.
 * 4. Farbe nur für den Atem: Lunge Cyan beim Einatmen, Gold beim Halten, Koralle beim Ausatmen; alles
 *    andere neutral. Die Lehre-Sicht trägt keine Phasenfarbe.
 * 5. Bewegung nur über den Füllstand: Die Lunge füllt sich von unten, das Zwerchfell senkt sich mit.
 *
 * Körper-Sicht ([BreathFigureView.BODY]): wie oben. Lehre-Sicht ([BreathFigureView.LORE]):
 * dieselbe Silhouette, die Lunge neutral, die vāyu-Richtungen als ruhige gestrichelte Pfeile in
 * Lila (prāṇa in den Brustraum, udāna im Hals aufwärts, apāna nach unten), beim Ein- bzw.
 * Ausatmen leise betont; oben links dauerhaft das Kennzeichen „Lehre“. Die Lehre-Sicht gehört nur
 * auf Detailseite und in den Tab Lernen, nie in die laufende Übung.
 *
 * [highlight] rahmt einen Körperpunkt ein (weißer Ring). Mit [onPointTap] werden die Punkte
 * antippbar (Tippfläche [Dimens.MinTouchTarget], TalkBack-Schaltflächen mit Namen); sinnvoll ab
 * etwa 200 dp Breite. Bei abgeschalteten Animationen zeigt die Figur einen ruhigen Mittelstand.
 */
@Composable
fun BreathFigure(
    fraction: Float,
    phase: PhaseType?,
    modifier: Modifier = Modifier,
    side: BreathSide = BreathSide.NONE,
    view: BreathFigureView = BreathFigureView.BODY,
    highlight: BodyPoint? = null,
    onPointTap: ((BodyPoint) -> Unit)? = null,
) {
    val animate = rememberAnimationsEnabled()
    val level = if (animate) fraction.coerceIn(0f, 1f) else STILL_FRACTION
    val colors = MaterialTheme.colorScheme
    val phaseColor = when (phase) {
        PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> colors.secondary
        PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY -> BreathHold
        PhaseType.EXHALE -> BreathExhale
        PhaseType.REST, null -> colors.outline
    }
    val description = stringResource(
        when {
            view == BreathFigureView.LORE -> R.string.cd_breath_figure_lore
            phase == PhaseType.INHALE || phase == PhaseType.INHALE_TOP_UP -> R.string.cd_breath_figure_inhale
            phase == PhaseType.HOLD_FULL || phase == PhaseType.HOLD_EMPTY -> R.string.cd_breath_figure_hold
            phase == PhaseType.EXHALE -> R.string.cd_breath_figure_exhale
            else -> R.string.cd_breath_figure_rest
        },
    )
    val loreMark = stringResource(R.string.breath_figure_lore_mark)
    val measurer = rememberTextMeasurer()
    val markStyle = MaterialTheme.typography.labelMedium
    val pointNames = mapOf(
        BodyPoint.NOSE to stringResource(R.string.breath_figure_point_nose),
        BodyPoint.LUNG to stringResource(R.string.breath_figure_point_lung),
        BodyPoint.DIAPHRAGM to stringResource(R.string.breath_figure_point_diaphragm),
        BodyPoint.HEART to stringResource(R.string.breath_figure_point_heart),
    )
    val ring = colors.onSurface
    val arrowColor = colors.outline
    val surface = colors.surface

    BoxWithConstraints(modifier.aspectRatio(VIEW_W / VIEW_H)) {
        val scaleDp = maxWidth / VIEW_W
        Canvas(
            Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = description
                    role = Role.Image
                },
        ) {
            val scale = size.width / VIEW_W
            withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
                drawBody(level, view, phaseColor, side, arrowColor)
                highlight?.let { point ->
                    drawCircle(ring, radius = HIGHLIGHT_RADIUS, center = point.anchor(), style = Stroke(width = HIGHLIGHT_WIDTH))
                }
            }
            if (view == BreathFigureView.LORE) {
                val layout = measurer.measure(loreMark, markStyle)
                val pad = MARK_PAD * scale
                val topLeft = Offset(MARK_INSET * scale, MARK_INSET * scale)
                val box = Size(layout.size.width + 2 * pad, layout.size.height + pad)
                drawRoundRect(surface, topLeft, box, CornerRadius(MARK_RADIUS * scale))
                drawRoundRect(
                    arrowColor,
                    topLeft,
                    box,
                    CornerRadius(MARK_RADIUS * scale),
                    style = Stroke(width = MARK_STROKE * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * scale, 3f * scale))),
                )
                drawText(layout, color = arrowColor, topLeft = topLeft + Offset(pad, pad / 2))
            }
        }
        if (onPointTap != null) {
            BodyPoint.entries.forEach { point ->
                val anchor = point.anchor()
                Box(
                    Modifier
                        .offset(scaleDp * anchor.x - Dimens.MinTouchTarget / 2, scaleDp * anchor.y - Dimens.MinTouchTarget / 2)
                        .size(Dimens.MinTouchTarget)
                        .semantics { contentDescription = pointNames.getValue(point) }
                        .clickable(role = Role.Button) { onPointTap(point) },
                )
            }
        }
    }
}

/** Mitte eines Körperpunkts in Einheiten der Zeichnung (Zwerchfell in Ruhelage, links außen). */
private fun BodyPoint.anchor(): Offset = when (this) {
    BodyPoint.NOSE -> Offset(CENTER_X, 50f)
    BodyPoint.LUNG -> Offset(84f, 168f)
    BodyPoint.DIAPHRAGM -> Offset(70f, 246f)
    BodyPoint.HEART -> Offset(128f, 222f)
}

/** Die ganze Figur in Einheiten der Zeichnung (viewBox [VIEW_W] × [VIEW_H]). */
private fun DrawScope.drawBody(level: Float, view: BreathFigureView, phaseColor: Color, side: BreathSide, arrowColor: Color) {
    val dome = DOME_HIGH + (DOME_LOW - DOME_HIGH) * level
    val body = bodyPath()
    drawPath(body, VayuFigureFill)

    // Herz: kleine neutrale Fläche zwischen den Lungenflügeln, halb hinter dem rechten im Bild.
    drawPath(heartPath(), VayuFigureOutline.copy(alpha = HEART_ALPHA))

    val lungs = listOf(lungPath(LUNG_LEFT_X, -1f, dome, level), lungPath(LUNG_RIGHT_X, 1f, dome, level))
    lungs.forEach { lung ->
        drawPath(lung, VayuFigureOutline.copy(alpha = LUNG_BASE_ALPHA))
        if (view == BreathFigureView.BODY) {
            // Füllstand von unten: der Teil unterhalb der Linie trägt die Phasenfarbe.
            val bounds = lung.getBounds()
            val top = bounds.bottom - bounds.height * level
            clipPath(lung) {
                drawRect(phaseColor.copy(alpha = LUNG_FILL_ALPHA), Offset(bounds.left, top), Size(bounds.width, bounds.bottom - top))
            }
        }
        drawPath(lung, VayuFigureOutline, style = Stroke(width = ORGAN_WIDTH, join = StrokeJoin.Round))
    }

    // Luftröhre mit Gabelung in die beiden Bronchien.
    val airway = Path().apply {
        moveTo(CENTER_X, 78f)
        lineTo(CENTER_X, 150f)
        moveTo(CENTER_X, 150f)
        quadraticTo(CENTER_X - 8f, 156f, LUNG_LEFT_X + 12f, 168f)
        moveTo(CENTER_X, 150f)
        quadraticTo(CENTER_X + 8f, 156f, LUNG_RIGHT_X - 12f, 168f)
    }
    drawPath(airway, VayuFigureOutline, style = Stroke(width = AIRWAY_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Zwerchfell als Kuppel unter den Lungen; senkt sich beim Einatmen.
    val diaphragm = Path().apply {
        moveTo(46f, dome + 22f)
        quadraticTo(CENTER_X, dome - 22f, VIEW_W - 46f, dome + 22f)
    }
    val domeColor = if (view == BreathFigureView.BODY) phaseColor else VayuFigureOutline
    drawPath(diaphragm, domeColor, style = Stroke(width = DOME_WIDTH, cap = StrokeCap.Round))

    // Nase; bei Wechselatmung ein Punkt am offenen Nasenloch (Seite der Person: links = vom Betrachter rechts).
    // Nase als kleine flache Keilfläche (kein Strich: Striche lasen sich wie Zeiger oder Pfeil).
    val nose = Path().apply {
        moveTo(CENTER_X, 41f)
        quadraticTo(CENTER_X - 2f, 50f, CENTER_X - 6f, 56f)
        quadraticTo(CENTER_X, 60f, CENTER_X + 6f, 56f)
        quadraticTo(CENTER_X + 2f, 50f, CENTER_X, 41f)
        close()
    }

    drawPath(body, VayuFigureOutline, style = Stroke(width = OUTLINE_WIDTH, join = StrokeJoin.Round))
    drawOval(VayuFigureFill, Offset(CENTER_X - HEAD_R, HEAD_TOP), Size(2 * HEAD_R, 2 * HEAD_R + HEAD_EXTRA))
    drawOval(VayuFigureOutline, Offset(CENTER_X - HEAD_R, HEAD_TOP), Size(2 * HEAD_R, 2 * HEAD_R + HEAD_EXTRA), style = Stroke(width = OUTLINE_WIDTH))
    drawPath(nose, VayuFigureOutline.copy(alpha = NOSE_ALPHA))
    when (side) {
        BreathSide.LEFT -> drawCircle(phaseColor, NOSTRIL_RADIUS, Offset(CENTER_X + 6f, 61f))
        BreathSide.RIGHT -> drawCircle(phaseColor, NOSTRIL_RADIUS, Offset(CENTER_X - 6f, 61f))
        BreathSide.NONE -> Unit
    }

    if (view == BreathFigureView.LORE) drawVayuArrows(level, arrowColor)
}

/** prāṇa in den Brustraum, udāna im Hals aufwärts, apāna nach unten; beim Ein-/Ausatmen betont. */
private fun DrawScope.drawVayuArrows(level: Float, color: Color) {
    val prana = ARROW_ALPHA_LOW + (ARROW_ALPHA_HIGH - ARROW_ALPHA_LOW) * level
    val apana = ARROW_ALPHA_HIGH - (ARROW_ALPHA_HIGH - ARROW_ALPHA_LOW) * level
    arrow(Offset(18f, 168f), Offset(52f, 168f), color.copy(alpha = prana))
    arrow(Offset(VIEW_W - 18f, 168f), Offset(VIEW_W - 52f, 168f), color.copy(alpha = prana))
    arrow(Offset(CENTER_X + 24f, 104f), Offset(CENTER_X + 24f, 72f), color.copy(alpha = ARROW_ALPHA_MID))
    arrow(Offset(96f, 262f), Offset(96f, 294f), color.copy(alpha = apana))
    arrow(Offset(VIEW_W - 96f, 262f), Offset(VIEW_W - 96f, 294f), color.copy(alpha = apana))
}

private fun DrawScope.arrow(from: Offset, to: Offset, color: Color) {
    drawLine(color, from, to, strokeWidth = ARROW_WIDTH, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))
    val dir = (to - from) / (to - from).getDistance()
    val normal = Offset(-dir.y, dir.x)
    val head = Path().apply {
        moveTo(to.x, to.y)
        lineTo(to.x - dir.x * ARROW_HEAD + normal.x * ARROW_HEAD * 0.6f, to.y - dir.y * ARROW_HEAD + normal.y * ARROW_HEAD * 0.6f)
        moveTo(to.x, to.y)
        lineTo(to.x - dir.x * ARROW_HEAD - normal.x * ARROW_HEAD * 0.6f, to.y - dir.y * ARROW_HEAD - normal.y * ARROW_HEAD * 0.6f)
    }
    drawPath(head, color, style = Stroke(width = ARROW_WIDTH, cap = StrokeCap.Round))
}

/** Hals und Rumpf bis zum waagerechten Schnitt; Schultern drei Köpfe breit. */
private fun bodyPath() = Path().apply {
    moveTo(CENTER_X - 13f, 76f)
    lineTo(CENTER_X - 13f, 98f)
    quadraticTo(CENTER_X - 16f, 108f, CENTER_X - 46f, 112f)
    quadraticTo(CENTER_X - 82f, 118f, CENTER_X - 86f, 146f)
    quadraticTo(CENTER_X - 84f, 240f, CENTER_X - 74f, VIEW_H)
    lineTo(CENTER_X + 74f, VIEW_H)
    quadraticTo(CENTER_X + 84f, 240f, CENTER_X + 86f, 146f)
    quadraticTo(CENTER_X + 82f, 118f, CENTER_X + 46f, 112f)
    quadraticTo(CENTER_X + 16f, 108f, CENTER_X + 13f, 98f)
    lineTo(CENTER_X + 13f, 76f)
    close()
}

/**
 * Ein Lungenflügel um [cx]; [out] = −1 links, +1 rechts (Seite der Außenkante). Die Spitze steht
 * fest, die Basis folgt dem Zwerchfell ([dome]); voll wird der Flügel einen Hauch breiter.
 */
private fun lungPath(cx: Float, out: Float, dome: Float, level: Float): Path {
    val half = LUNG_HALF * (LUNG_NARROW + (1f - LUNG_NARROW) * level)
    val top = LUNG_TOP
    val bottom = dome + 6f
    val mid = (top + bottom) / 2
    val outer = cx + out * half
    val inner = cx - out * half * LUNG_INNER
    return Path().apply {
        moveTo(cx + out * 2f, top)
        cubicTo(outer, top + 6f, outer + out * 4f, mid, outer, bottom - 10f)
        quadraticTo(cx + out * half * 0.3f, bottom + 6f, inner, bottom - 14f)
        cubicTo(inner - out * 2f, mid + 12f, cx - out * half * 0.4f, top + 22f, cx + out * 2f, top)
        close()
    }
}

/** Herz als kleine runde Fläche, leicht nach rechts im Bild (die linke Seite der Person). */
private fun heartPath() = Path().apply {
    val x = 128f
    val y = 222f
    moveTo(x, y + 12f)
    cubicTo(x - 16f, y + 2f, x - 12f, y - 12f, x - 2f, y - 6f)
    cubicTo(x + 6f, y - 14f, x + 16f, y - 4f, x + 8f, y + 6f)
    close()
}

// ---- Maße der Zeichnung (viewBox-Einheiten; skaliert mit der Figur, daher keine dp-Tokens) ----

private const val VIEW_W = 240f
private const val VIEW_H = 300f
private const val CENTER_X = 120f

/** Kopf: Maß aller Proportionen (Regel 1), oval um einen Hauch höher als breit. */
private const val HEAD_R = 24f
private const val HEAD_TOP = 22f
private const val HEAD_EXTRA = 6f

private const val LUNG_LEFT_X = 88f
private const val LUNG_RIGHT_X = 152f
private const val LUNG_TOP = 128f
private const val LUNG_HALF = 30f
private const val LUNG_NARROW = 0.9f
private const val LUNG_INNER = 0.55f
private const val LUNG_BASE_ALPHA = 0.18f
private const val LUNG_FILL_ALPHA = 0.85f
private const val HEART_ALPHA = 0.55f

/** Kuppel des Zwerchfells: oben bei leerer, unten bei voller Lunge. */
private const val DOME_HIGH = 226f
private const val DOME_LOW = 250f

/** Ruhiger Mittelstand, wenn Animationen abgeschaltet sind. */
private const val STILL_FRACTION = 0.6f

private const val OUTLINE_WIDTH = 2.5f
private const val ORGAN_WIDTH = 1.5f
private const val AIRWAY_WIDTH = 3f
private const val DOME_WIDTH = 3f
private const val NOSE_ALPHA = 0.7f
private const val NOSTRIL_RADIUS = 3f
private const val HIGHLIGHT_RADIUS = 16f
private const val HIGHLIGHT_WIDTH = 2.5f
private const val ARROW_WIDTH = 2f
private const val ARROW_HEAD = 8f
private const val ARROW_ALPHA_LOW = 0.35f
private const val ARROW_ALPHA_MID = 0.6f
private const val ARROW_ALPHA_HIGH = 0.95f

/** Kennzeichen „Lehre“ oben links (Einheiten der Zeichnung). */
private const val MARK_INSET = 6f
private const val MARK_PAD = 6f
private const val MARK_RADIUS = 6f
private const val MARK_STROKE = 1f
