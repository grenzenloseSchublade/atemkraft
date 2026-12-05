package app.atemkraft.ui.screenshots

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.toSize
import app.atemkraft.ui.components.v3.SectionTitle
import kotlin.math.abs

/**
 * Gates der Ruhe (Entscheid des Eigentümers 2026-12-05, „überladen und nicht sauber“; STYLEGUIDE §3.1, §4.1): was ein Bild
 * an Schrift trägt und wie seine Gruppen abgegrenzt sind. Gemessen wird je Fenster im **ersten Bild** – dem Teil, den man ohne
 * Scrollen sieht ([firstImage], Höhe des Geräts) – über die Semantik: Größe und Gewicht kommen aus dem Textlayout (sp ohne
 * Systemschrift, also die Rolle), Lage aus den sichtbaren Grenzen.
 *
 * - `GROESSEN`: höchstens [maxSizes] verschiedene Schriftgrößen (4, Raum und Atmen 3).
 * - `FETT`: höchstens [MAX_BOLD_SHARE] der sichtbaren Zeichen fett (fett sind nur Seitenkopf, Abschnittskopf, Zeilentitel,
 *   Hauptaktion und das Phasenwort); erst ab [MIN_CHARS] Zeichen, darunter sagt ein Anteil nichts.
 * - `GRUPPENABSTAND`: Über jedem Abschnittskopf ([SectionTitle]) steht mindestens doppelt so viel Luft wie darunter – zwischen
 *   den Textzeilen gemessen, soweit über und unter dem Kopf Text steht. Die Zeilenhöhe zählt mit (Atkinson 16/24 trägt 4 dp
 *   Innenluft je Seite), [TOLERANCE_DP] gleicht Rundung aus.
 * - `FIGUR-GANZ`: Eine kleine Atemfigur ist nicht beschnitten – kein sichtbares Pixel am Rand ihres Kastens ([figureEdges]).
 */
internal object DesignFindings {
    /** Höchstens so viele Schriftgrößen je Bild (Entscheid 1). */
    const val MAX_SIZES = 4

    /** Raum und Atmen: höchstens drei Größen. */
    const val CALM_SIZES = 3

    /** Höchstens dieser Anteil der sichtbaren Zeichen ist fett. */
    const val MAX_BOLD_SHARE = 0.4f

    /** Erst ab so vielen sichtbaren Zeichen zählt der Fett-Anteil. */
    private const val MIN_CHARS = 60

    private const val TOLERANCE_DP = 2f

    /** So weit (Summe der Farbkanäle 0…1) muss ein Pixel am Rand vom Grund abweichen, damit die Figur dort als beschnitten gilt. */
    private const val EDGE_DELTA = 0.08f

    private class Shown(val node: SemanticsNode, val bounds: Rect, val layouts: List<TextLayoutResult>)

    /** Texte eines Fensters, die im ersten Bild ([firstImage], Grenzen in Wurzel-Koordinaten) zu sehen sind. */
    private fun shownTexts(nodes: List<SemanticsNode>, firstImage: Rect): List<Shown> = nodes
        .filter { it.layoutInfo.isPlaced && SemanticsActions.GetTextLayoutResult in it.config }
        .mapNotNull { node ->
            val bounds = node.boundsInRoot.intersect(firstImage)
            if (bounds.width <= 0f || bounds.height <= 0f) return@mapNotNull null
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            layouts.removeAll { it.layoutInput.text.text.isBlank() }
            if (layouts.isEmpty()) null else Shown(node, bounds, layouts)
        }

    private fun TextLayoutResult.bold() = (layoutInput.style.fontWeight ?: FontWeight.Normal) >= FontWeight.SemiBold

    /** `GROESSEN` und `FETT` eines Fensters; jede Zeile beginnt mit Befund und [screen]. */
    fun typeFindings(nodes: List<SemanticsNode>, firstImage: Rect, screen: String, maxSizes: Int): List<String> {
        val texts = shownTexts(nodes, firstImage)
        val layouts = texts.flatMap { it.layouts }
        val sizes = layouts.map { it.layoutInput.style.fontSize.value }.toSortedSet()
        val chars = layouts.sumOf { it.layoutInput.text.length }
        val bold = layouts.filter { it.bold() }.sumOf { it.layoutInput.text.length }
        val share = if (chars == 0) 0f else bold.toFloat() / chars
        return listOfNotNull(
            "GROESSEN\t$screen\t${sizes.size} Größen ${sizes.map { it.toInt() }} sp, höchstens $maxSizes".takeIf { sizes.size > maxSizes },
            "FETT\t$screen\t${(share * 100).toInt()} % der Zeichen fett ($bold von $chars), höchstens ${(MAX_BOLD_SHARE * 100).toInt()} %"
                .takeIf { chars >= MIN_CHARS && share > MAX_BOLD_SHARE },
        )
    }

    /** Messwerte für die `.tsv` (keine Befunde): Größen und Fett-Anteil des ersten Bildes. */
    fun typeMeasure(nodes: List<SemanticsNode>, firstImage: Rect, screen: String): String {
        val layouts = shownTexts(nodes, firstImage).flatMap { it.layouts }
        val sizes = layouts.map { it.layoutInput.style.fontSize.value.toInt() }.toSortedSet()
        val chars = layouts.sumOf { it.layoutInput.text.length }
        val bold = layouts.filter { it.bold() }.sumOf { it.layoutInput.text.length }
        return "MASS\t$screen\tgroessen=${sizes.size} $sizes\tfett=${if (chars == 0) 0 else bold * 100 / chars} %\tzeichen=$chars"
    }

    /**
     * `GRUPPENABSTAND` eines Fensters: Luft über jedem Abschnittskopf ≥ 2 × Luft darunter. Gemessen zum nächsten Text, Bild
     * (Rolle `Image`, etwa die Mechanik) oder Bedienelement darüber und darunter – nicht zu Behältern, die den Kopf enthalten.
     */
    fun gapFindings(nodes: List<SemanticsNode>, firstImage: Rect, density: Float, screen: String): List<String> {
        val tolerance = TOLERANCE_DP * density
        val texts = shownTexts(nodes, firstImage)
        val heads = texts.filter { shown -> generateSequence(shown.node) { it.parent }.take(2).any { SectionTitle in it.config } }
        val marks = nodes.filter { node ->
            node.layoutInfo.isPlaced &&
                (
                    SemanticsActions.GetTextLayoutResult in node.config || SemanticsActions.OnClick in node.config ||
                        node.config.getOrNull(SemanticsProperties.Role) == Role.Image
                    )
        }.map { it to it.boundsInRoot.intersect(firstImage) }.filter { (_, b) -> b.width > 0f && b.height > 0f }
        return heads.mapNotNull { head ->
            val box = head.bounds
            val around = generateSequence(head.node) { it.parent }.map { it.id }.toSet()
            val others = marks.filter { (node, _) -> node.id !in around }.map { it.second }
            val above = others.filter { it.bottom <= box.top + tolerance }.maxOfOrNull { it.bottom } ?: return@mapNotNull null
            val below = others.filter { it.top >= box.bottom - tolerance }.minOfOrNull { it.top } ?: return@mapNotNull null
            val gapAbove = box.top - above
            val gapBelow = below - box.bottom
            if (gapBelow <= 0f || gapAbove + tolerance >= 2 * gapBelow) return@mapNotNull null
            val title = head.layouts.joinToString(" ") { it.layoutInput.text.text }.take(TITLE_PREVIEW)
            "GRUPPENABSTAND\t$screen\t„$title“: oben ${(gapAbove / density).toInt()} dp, unten ${(gapBelow / density).toInt()} dp (oben ≥ 2 × unten)"
        }
    }

    private const val TITLE_PREVIEW = 40

    /** Erstes Bild eines Fensters: von oben bis zur Gerätehöhe [heightPx], so breit wie das Fenster. */
    fun firstImage(window: SemanticsNode, heightPx: Float): Rect {
        val root = window.boundsInRoot
        return Rect(root.left, root.top, root.right, minOf(root.bottom, root.top + heightPx))
    }

    /** Die ganzen Grenzen eines Knotens (ohne Zuschnitt durch Eltern oder Scroll-Fläche). */
    fun SemanticsNode.wholeBounds(): Rect = Rect(positionInRoot, size.toSize())

    /**
     * `FIGUR-GANZ`: Welche Ränder des Bilds [image] einer kleinen Figur auf dem Grund [ground] sichtbare Pixel tragen (oben,
     * unten, links, rechts) – dort schneidet ihr Kasten sie ab. [fadesDown]: unten läuft die Figur absichtlich in den Grund aus
     * (Glut-Welle), der untere Rand zählt nicht.
     */
    fun figureEdges(image: ImageBitmap, ground: Color, fadesDown: Boolean): List<String> {
        val pixels = image.toPixelMap()
        val w = pixels.width
        val h = pixels.height
        if (w == 0 || h == 0) return listOf("leer")
        fun visible(x: Int, y: Int): Boolean {
            val c = pixels[x, y]
            return abs(c.red - ground.red) + abs(c.green - ground.green) + abs(c.blue - ground.blue) > EDGE_DELTA
        }
        return listOfNotNull(
            "oben".takeIf { (0 until w).any { visible(it, 0) } },
            "unten".takeIf { !fadesDown && (0 until w).any { visible(it, h - 1) } },
            "links".takeIf { (0 until h).any { visible(0, it) } },
            "rechts".takeIf { (0 until h).any { visible(w - 1, it) } },
        )
    }
}
