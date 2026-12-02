package app.atemkraft.ui.components.v3

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import app.atemkraft.domain.splitAtDots

/**
 * Text mit Trennpunkten („verbleibend · nächster Gong in 2:48“): Passt er in eine Zeile, steht er so;
 * sonst steht jeder Teil auf einer eigenen Zeile, ohne Punkt ([dotLines], LAYOUT-03, TEXT-10). So
 * beginnt und endet keine Zeile mit „·“, und ein Teil bricht nur um, wenn er allein nicht in eine
 * Zeile passt (dann zwischen Wörtern). Entschieden wird in der Komposition aus der Breite, die der Text
 * bekommt – kein Springen nach dem ersten Bild. Misst über `BoxWithConstraints`, also nicht in
 * Layouts, die nach intrinsischen Maßen fragen (`EvenRow`); dort, und in Knöpfen, teilt der Aufrufer
 * selbst mit [dotLines].
 */
@Composable
fun DotText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        Text(dotLines(text, style, constraints.maxWidth, measurer), style = style, color = color, textAlign = textAlign)
    }
}

/**
 * [text] wie gezeigt in [maxWidth] Pixeln: in einer Zeile, wenn er passt, sonst seine Teile zwischen
 * den Punkten untereinander, ohne Punkt („Stille beginnen“ / „20 min“).
 */
@Composable
fun dotLines(text: String, style: TextStyle, maxWidth: Int, measurer: TextMeasurer = rememberTextMeasurer()): String {
    val oneLine = remember(text, style, measurer) { measurer.measure(text, style, softWrap = false, maxLines = 1).size.width }
    return if (oneLine <= maxWidth) text else text.splitAtDots().joinToString("\n")
}
