package app.atemkraft.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fachwörter auf der Detailseite (L5): Welche Stellen eines Textes werden zu Links ins Glossar?
 * Nur ganze Wörter, je Begriff die erste Stelle, keine Überschneidung – und in den Texten der
 * Übungen findet sich überhaupt etwas, sonst wäre das Antippen eine leere Zusage.
 */
class GlossaryLinksTest {

    @Test
    fun `ganze Woerter, je Begriff einmal, ohne Ueberschneidung`() {
        val text = "Die HRV steigt; HRV-Ausschläge und Sympathikus, nicht Parasympathikusse. Danach *apāna*."
        val found = Glossary.findIn(text)
        val words = found.map { text.substring(it.start, it.end) }
        // „HRV“ nur an der ersten Stelle; „Sympathikus“ als ganzes Wort, nicht in „Parasympathikusse“.
        assertEquals(listOf("HRV", "Sympathikus", "*apāna*"), words)
        assertTrue(found.zipWithNext().all { (a, b) -> a.end <= b.start })
    }

    @Test
    fun `Texte der Uebungen enthalten Begriffe des Glossars`() {
        val texts = BuiltInExercises.all.flatMap { listOfNotNull(it.effectDetail, it.lore?.detail) }
        val linked = texts.flatMap { Glossary.findIn(it) }.map { it.term }.toSet()
        assertTrue("nur ${linked.size} Begriffe verlinkt", linked.size >= MIN_LINKED_TERMS)
    }

    private companion object {
        const val MIN_LINKED_TERMS = 5
    }
}
