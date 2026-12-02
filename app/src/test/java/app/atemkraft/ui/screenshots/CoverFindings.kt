package app.atemkraft.ui.screenshots

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import app.atemkraft.ui.components.v3.MARQUEE_TITLE_TAG

/**
 * LAYOUT-03, Leitplanke 3: Liegt eine Grafik über Text? Fehlerbild SA-01 (2026-12-01): Die Figur
 * „Ein Atemzug“ in „Was passiert“ bekam eine feste Höhe bei voller Breite, ihr Seitenverhältnis
 * ließ sie aber größer zeichnen – mittig über den Rand hinaus, über Umschalter und Erklärung. Die
 * Textprüfungen sehen das nicht: Der Text bricht nicht und wird nicht gekürzt, er liegt nur unter
 * der Zeichnung.
 *
 * Geprüft wird jede Grafik mit Rolle `Image` (Figuren, benannte Icons) in ihrer gezeichneten Größe –
 * Lage und Größe des Knotens ohne den Zuschnitt durch die Eltern, nur auf den Ausschnitt einer
 * Scroll-Fläche begrenzt – gegen jeden Text desselben Fensters außerhalb der Grafik (sichtbarer
 * Ausschnitt). Eine Laufschrift zählt nur im Rahmen ihrer Hülle (`drawnBounds`). Eine Überlappung bis [TOLERANCE_DP]
 * zählt nicht (Kantenglättung). Befund `UEBERDECKT`.
 */
internal object CoverFindings {
    private const val TOLERANCE_DP = 1f

    /** Befunde eines Fensters ([nodes]); jede Zeile beginnt mit Befund und [screen]. */
    fun findings(nodes: List<SemanticsNode>, density: Float, screen: String): List<String> {
        val inset = TOLERANCE_DP * density
        val images = nodes.filter { it.layoutInfo.isPlaced && it.config.getOrNull(SemanticsProperties.Role) == Role.Image }
        val texts = nodes.filter { it.layoutInfo.isPlaced && SemanticsActions.GetTextLayoutResult in it.config }
        return images.flatMap { image ->
            val p = image.positionInRoot
            // Was in einer Scroll-Fläche liegt, zeigt nur ihr Ausschnitt: unter einer festen Leiste
            // ist es weggescrollt, nicht überdeckt.
            val drawn = generateSequence(image.parent) { it.parent }
                .filter { SemanticsProperties.VerticalScrollAxisRange in it.config || SemanticsProperties.HorizontalScrollAxisRange in it.config }
                .fold(Rect(p.x, p.y, p.x + image.size.width, p.y + image.size.height)) { rect, scroll -> rect.intersect(scroll.boundsInRoot) }
                .deflate(inset)
            if (drawn.isEmpty) return@flatMap emptyList()
            val inside = generateSequence(listOf(image)) { level -> level.flatMap { it.children }.takeIf { it.isNotEmpty() } }.flatten().map { it.id }.toSet()
            texts.filter { it.id !in inside && it.drawnBounds().overlaps(drawn) }.map { text ->
                val name = image.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: "Grafik"
                val words = text.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ").orEmpty().take(TEXT_PREVIEW)
                "UEBERDECKT\t$screen\t„$name“ liegt über „$words“"
            }
        }
    }

    private const val TEXT_PREVIEW = 60

    /**
     * Wo ein Text zu sehen ist: Eine Laufschrift (`MARQUEE_TITLE_TAG`, Titel im Kopf v3) ist so lang wie ihr Text, gezeichnet
     * wird sie nur im Rahmen ihrer Hülle – dort, nicht in ihrer vollen Länge, kann sie unter einer Grafik liegen.
     */
    private fun SemanticsNode.drawnBounds(): Rect {
        val bounds = boundsInRoot
        if (config.getOrNull(SemanticsProperties.TestTag) != MARQUEE_TITLE_TAG) return bounds
        return parent?.boundsInRoot?.let { bounds.intersect(it) } ?: bounds
    }
}
