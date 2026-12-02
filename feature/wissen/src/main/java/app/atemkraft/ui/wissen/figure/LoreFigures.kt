package app.atemkraft.ui.wissen.figure

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Kurve der vier Phasen (RN-38 `.yl-ph-kurve`): ein Atemzug in `Lore` – ein, oben halten, aus, unten halten – mit den
 * Ziffern 1–4 in Kreisen. Rein zeichnend (die Liste darunter nennt jede Phase mit Ziffer und Wort); still, keine Atemfigur
 * (KOMP-04). Breite der Spalte bis zur Breite der Tafel, Höhe im Verhältnis; die Ziffern wachsen nicht mit der Schrift, sie
 * bleiben in ihren Kreisen.
 */
@Composable
fun PhaseCurve(modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    // Die Ziffern sind Zeichnung: Schrift ohne Skalierung, damit sie bei Schrift 2,0 in ihren Kreisen bleiben.
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f)) {
        val measurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.labelLarge.copy(color = AtemColors.Lore)
        val digits = remember(measurer, style) { PHASE_DOTS.indices.map { measurer.measure((it + 1).toString(), style) } }
        Canvas(
            modifier
                .widthIn(max = AtemDimens.PhaseCurveHeight * (CURVE_W / CURVE_H))
                .fillMaxWidth()
                .aspectRatio(CURVE_W / CURVE_H),
        ) {
            val s = size.width / CURVE_W
            withTransform({ scale(s, s, pivot = Offset.Zero) }) {
                drawPath(PHASE_PATH, AtemColors.Lore, style = Stroke(CURVE_STROKE, cap = StrokeCap.Round))
            }
            PHASE_DOTS.forEachIndexed { i, dot ->
                val center = dot * s
                drawCircle(AtemColors.Night, radius = DOT_R * s, center = center)
                drawCircle(AtemColors.Lore, radius = DOT_R * s, center = center, style = Stroke(DOT_RIM * s))
                val digit = digits[i]
                drawText(digit, topLeft = Offset(center.x - digit.size.width / 2f, center.y - digit.size.height / 2f))
            }
        }
    }
}

// Tafel-Einheiten (viewBox 0 0 350 78).
private const val CURVE_W = 350f
private const val CURVE_H = 78f
private val PHASE_PATH = PathParser().parsePathString("M10 64C52 64 52 16 95 16H175C217 16 217 64 260 64H340").toPath()
private const val CURVE_STROKE = 3f
private const val DOT_R = 12f
private const val DOT_RIM = 1.5f
private val PHASE_DOTS = listOf(Offset(52f, 40f), Offset(135f, 16f), Offset(217f, 40f), Offset(300f, 64f))
