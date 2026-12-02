package app.atemkraft.ui.ablauf

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.ui.components.v3.rememberAnchoredLevel
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Glutsaum bei „Beim Atmen dunkel“ (R2, Bericht zum Test am S24 §5): Am unteren Rand des schwarzen Schirms glimmt ein schwacher
 * Saum in der Farbe der Glut und atmet mit – höher und heller beim Einatmen, flach beim Ausatmen. Er führt nicht (das tun
 * Welle, Ton und Stimme), er zeigt nur, dass die Übung läuft. Wie die Atemfigur rechnet er je Bild aus dem [anchor]
 * ([rememberAnchoredLevel]) und liest den Füllstand erst beim Zeichnen; Verlauf und Maße legt `drawWithCache` einmal an. Bei
 * „Bewegung reduzieren“ steht er je Phase.
 */
@Composable
internal fun DarkSeam(anchor: PhaseAnchor, modifier: Modifier = Modifier) {
    val pose by rememberAnchoredLevel(anchor)
    Spacer(
        modifier
            .fillMaxWidth()
            .height(AtemDimens.DarkSeamHeight)
            .clipToBounds()
            .clearAndSetSemantics {} // Abweichung A11Y-02: reine Zeichnung; „Bildschirm dunkel …“ sagt der Schleier
            .drawWithCache {
                val glow = Brush.verticalGradient(0f to Color.Transparent, 1f to AtemColors.Ember)
                onDrawBehind {
                    val level = pose.fraction.coerceIn(0f, 1f)
                    val share = SEAM_REST + (1f - SEAM_REST) * level
                    // Der Saum steigt von unten: der Verlauf um den Rest der Höhe nach unten geschoben, unten abgeschnitten.
                    translate(top = (1f - share) * size.height) {
                        drawRect(glow, alpha = AtemAlpha.DarkSeam * share)
                    }
                }
            },
    )
}

/** Höhe und Helligkeit des Saums bei leerer Lunge, als Anteil von voll. */
private const val SEAM_REST = 1f / 3f
