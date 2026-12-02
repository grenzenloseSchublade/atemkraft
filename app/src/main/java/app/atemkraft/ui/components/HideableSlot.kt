package app.atemkraft.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import app.atemkraft.ui.components.v3.inertWhen
import app.atemkraft.ui.theme.Motion

/**
 * Bereich der Vollbild-Session, der sich ausblenden lässt (Ruhe-Ansicht): blendet sanft aus,
 * behält dabei seinen Platz (nichts springt) und ist ausgeblendet weder antippbar noch für
 * TalkBack oder Tastatur/D-Pad erreichbar ([inertWhen]). Ein Tipp auf die leere Fläche fällt
 * dann zum Elternteil durch – dort schaltet die Session die Elemente wieder ein.
 *
 * [absorbTaps]: Sichtbar fängt der Bereich Tipps ab, die knapp neben seine Knöpfe gehen, statt
 * sie als „daneben“ durchzureichen – wer „Beenden“ knapp verfehlt, blendet nicht alles aus.
 */
@Composable
fun HideableSlot(
    visible: Boolean,
    modifier: Modifier = Modifier,
    absorbTaps: Boolean = false,
    content: @Composable () -> Unit,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(Motion.CalmFade),
        label = "hideableSlot",
    )
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha }
            .pointerInput(visible, absorbTaps) { if (visible && absorbTaps) detectTapGestures { } }
            .inertWhen(!visible),
    ) {
        content()
        // Deckt den Inhalt ab wie ein Surface: Knöpfe darunter bekommen keinen Tipp, der Tipp
        // selbst bleibt unverbraucht und erreicht die Session (Einblenden).
        if (!visible) Box(Modifier.matchParentSize().pointerInput(Unit) {})
    }
}
