package app.atemkraft.ui.theme.v3

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Antipp-Licht (Eigentümer 2026-12-09: „Buttons haben nicht designtechnisch ansprechende Touch-Umrahmung.“, Paket T): Was man
 * antippt, hellt warm auf – Glut über `BlendMode.Screen` mit [AtemAlpha.TapPress], in [AtemMotion.TapIn] hinein und nach dem
 * Loslassen in [AtemMotion.TapOut] wieder aus; ein kurzer Tipp zeigt das Licht ganz, bevor es ausklingt. Kein grauer, eckiger
 * M3-Ripple und keine Welle: Das Licht steht in der Form des Elements. Bei „Bewegung reduzieren“ steht es sofort und klingt nur
 * kurz aus ([AtemMotion.tapIn], [AtemMotion.tapOut]). Fokus über Tastatur oder Schalter zeigt dasselbe Licht leiser
 * ([AtemAlpha.TapFocus]), solange er bleibt.
 *
 * Ab Werk liegt [Area] über `LocalIndication` an der Wurzel ([AtemraumTheme]); jedes `clickable`, `selectable` und `toggleable`
 * ohne eigene Angabe nutzt es. Die M3-Knöpfe (`Button`) zeichnen ihren Ripple nicht mehr (`LocalRippleConfiguration` null) und
 * tragen [Pill] selbst (`Buttons.kt`). Wiederverwendung heißt gleiches Verhalten: überall dieselbe Farbe, Stärke und Dauer, nur
 * die Form folgt dem Element.
 */
object TapLight {
    /**
     * Die ganze Fläche des Elements; ihre Form gibt der Clip davor (Pille, Kachel, Wahl) – bei Zeilen bündig mit der Zeile. Ab Werk
     * für alles, was tippbar ist.
     */
    val Area: IndicationNodeFactory = TapLightIndication(soft = false, shape = null, onEmber = false, spot = false)

    /**
     * Weicher Kreis um die Mitte, so groß wie die kürzere Seite der Tippfläche (48 dp bei Symbolen): Icon-Knöpfe, Griff des Blatts,
     * die Atemfigur. Zur Mitte voll, zum Rand ausklingend – kein harter Ring.
     */
    val Soft: IndicationNodeFactory = TapLightIndication(soft = true, shape = null, onEmber = false, spot = false)

    /**
     * Derselbe weiche Kreis, so groß wie eine Tippfläche ([AtemDimens.MinTouchTarget]), um die Stelle des Fingers (bei Fokus um die
     * Mitte): für „ein Tipp irgendwo“ über eine große Fläche (Nachklang überspringen). [Soft] leuchtete dort als Scheibe so breit wie
     * das Bild, statt in Knopfgröße wie überall sonst (Prüfung 2026-12-09).
     */
    val Spot: IndicationNodeFactory = TapLightIndication(soft = true, shape = null, onEmber = false, spot = true)

    /** Eine Pille über die Fläche, ohne den Inhalt zu beschneiden (Text-Link, Titel als Laufschrift, M3-Knopf). */
    val Pill: IndicationNodeFactory = TapLightIndication(soft = false, shape = CircleShape, onEmber = false, spot = false)

    /**
     * Auf einer Glut-Fläche (Hauptaktion, Ablauf-Knopf „Weiter“): Glut über Glut hellte nicht auf – dort ist das Licht das helle
     * Glutlicht ([AtemColors.EmberLight]), sonst wie [Area]. Text auf Glut bleibt darauf ≥ 4,5:1.
     */
    val AreaOnEmber: IndicationNodeFactory = TapLightIndication(soft = false, shape = null, onEmber = true, spot = false)

    /** Wie [Pill] auf einer Glut-Fläche ([AreaOnEmber]): die Pille des primären Knopfs. */
    val PillOnEmber: IndicationNodeFactory = TapLightIndication(soft = false, shape = CircleShape, onEmber = true, spot = false)
}

/** Ab dieser Stelle (Anteil des Halbmessers) klingt der weiche Kreis ([TapLight.Soft]) zum Rand hin aus; innen steht er voll. */
private const val SOFT_CORE = 0.45f

private class TapLightIndication(
    private val soft: Boolean,
    private val shape: Shape?,
    private val onEmber: Boolean,
    private val spot: Boolean,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = TapLightNode(interactionSource, soft, shape, if (onEmber) AtemColors.EmberLight else AtemColors.Ember, spot)

    override fun equals(other: Any?): Boolean = other is TapLightIndication && other.soft == soft && other.shape == shape && other.onEmber == onEmber && other.spot == spot

    override fun hashCode(): Int = 31 * (31 * (31 * soft.hashCode() + shape.hashCode()) + onEmber.hashCode()) + spot.hashCode()
}

/**
 * Zeichnet das Licht über den Inhalt. Je Bild nur ein Wert der [Animatable] – Form, Verlauf und Umriss entstehen neu nur, wenn sich
 * die Größe (bei [spot] auch die Stelle des Fingers, einmal je Druck) ändert (keine Allokation je Bildtakt).
 */
private class TapLightNode(
    private val source: InteractionSource,
    private val soft: Boolean,
    private val shape: Shape?,
    private val color: Color,
    private val spot: Boolean,
) : Modifier.Node(),
    DrawModifierNode {
    private val light = Animatable(0f)
    private val presses = mutableListOf<PressInteraction.Press>()
    private var focused = false
    private var at = Offset.Unspecified
    private var rise: Job? = null
    private var fall: Job? = null

    private var cachedSize = Size.Unspecified
    private var cachedAt = Offset.Unspecified
    private var cachedDirection: LayoutDirection? = null
    private var outline: Outline? = null
    private var brush: Brush? = null

    override fun onAttach() {
        // Ein wiederverwendeter Knoten (Liste) beginnt dunkel, auch wenn er mitten im Drücken abgehängt wurde.
        presses.clear()
        focused = false
        coroutineScope.launch { light.snapTo(0f) }
        coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        presses += interaction
                        at = interaction.pressPosition
                        brighten()
                    }

                    is PressInteraction.Release -> {
                        presses -= interaction.press
                        settle()
                    }

                    is PressInteraction.Cancel -> {
                        presses -= interaction.press
                        settle()
                    }

                    is FocusInteraction.Focus -> {
                        focused = true
                        if (presses.isEmpty()) {
                            at = Offset.Unspecified
                            brighten()
                        }
                    }

                    is FocusInteraction.Unfocus -> {
                        focused = false
                        settle()
                    }
                }
            }
        }
    }

    private fun target(): Float = when {
        presses.isNotEmpty() -> AtemAlpha.TapPress
        focused -> AtemAlpha.TapFocus
        else -> 0f
    }

    /** Hinein: Ein Ausklingen bricht ab, das Licht steigt vom aktuellen Wert. */
    private fun brighten() {
        fall?.cancel()
        fall = null
        val to = target()
        val reduced = reduced()
        rise = coroutineScope.launch { light.animateTo(to, AtemMotion.tapIn(reduced)) }
    }

    /** Hinaus: erst, wenn das Licht ganz da ist – sonst sähe ein kurzer Tipp nur einen Hauch. */
    private fun settle() {
        val pending = rise
        fall?.cancel()
        val reduced = reduced()
        fall = coroutineScope.launch {
            pending?.join()
            light.animateTo(target(), AtemMotion.tapOut(reduced))
        }
    }

    private fun reduced(): Boolean = !ValueAnimator.areAnimatorsEnabled()

    override fun ContentDrawScope.draw() {
        drawContent()
        val alpha = light.value
        if (alpha <= 0f) return
        val mid = if (spot && at.isSpecified) at else center
        val radius = if (spot) AtemDimens.MinTouchTarget.toPx() / 2f else size.minDimension / 2f
        if (size != cachedSize || layoutDirection != cachedDirection || mid != cachedAt) {
            cachedSize = size
            cachedAt = mid
            cachedDirection = layoutDirection
            outline = shape?.createOutline(size, layoutDirection, this)
            brush = if (soft) {
                Brush.radialGradient(
                    0f to color,
                    SOFT_CORE to color,
                    1f to color.copy(alpha = 0f),
                    center = mid,
                    radius = radius,
                )
            } else {
                null
            }
        }
        val glow = brush
        val form = outline
        when {
            glow != null -> drawCircle(glow, radius = radius, center = mid, alpha = alpha, blendMode = BlendMode.Screen)
            form != null -> drawOutline(form, color, alpha = alpha, blendMode = BlendMode.Screen)
            else -> drawRect(color, alpha = alpha, blendMode = BlendMode.Screen)
        }
    }
}
