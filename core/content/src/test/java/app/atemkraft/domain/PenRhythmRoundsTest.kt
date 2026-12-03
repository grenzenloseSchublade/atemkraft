package app.atemkraft.domain

import app.atemkraft.data.BuiltInExercises
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Kurve mit Stift bei Übungen aus mehreren Teilen (Wim Hof): Der Rhythmus zeigt nur die Atemzüge, mit denen jede Runde beginnt.
 * Gezählt wird ab dem Beginn der Runde – sonst lag in der zweiten Runde jedes Einatmen auf dem Abschnitt „aus“, das Band stand
 * 30 Atemzüge lang, und beim Halten voll sprang es um einen halben Atemzug zurück. Halten bis zum Atemreiz, Erholungsatem und
 * Halten danach liegen außerhalb des Rhythmus (die Figur zeigt dort ein Plateau).
 */
class PenRhythmRoundsTest {

    @Test
    fun `Wim Hof - jede Runde beginnt beim Einatmen, das Halten liegt ausserhalb`() {
        val wimHof = BuiltInExercises.all.single { it.id == "wim-hof" }
        val rhythm = checkNotNull(wimHof.breathRhythm())
        assertTrue(rhythm.firstPartOnly)
        val timeline = wimHof.buildTimeline()
        for (round in 0 until wimHof.rounds) {
            val start = timeline.indexOfFirst { it.roundIndex == round }
            val inRound = timeline.indices.filter { timeline[it].roundIndex == round }
            val breaths = inRound.take(BREATHS * 2)
            // Die Atemzüge: ein, aus, ein, aus … – Abschnitt 0 beim Einatmen, 1 beim Ausatmen, in jeder Runde.
            breaths.forEach { i ->
                val expected = (i - start) % 2
                assertEquals("Runde ${round + 1}, Phase ${i - start}", expected, rhythm.stepIndexIn(timeline, i))
                assertEquals(rhythm.steps[expected].type, timeline[i].type)
            }
            // Danach: ausatmen, halten bis zum Atemreiz, Erholungsatem, halten, loslassen – außerhalb des Rhythmus.
            inRound.drop(BREATHS * 2).forEach { i ->
                assertNull("Runde ${round + 1}, ${timeline[i].type}", rhythm.stepIndexIn(timeline, i))
            }
        }
    }

    @Test
    fun `Uebung aus einem Teil - Abschnitt laeuft ueber die ganze Uebung im Kreis`() {
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val rhythm = checkNotNull(box.breathRhythm())
        val timeline = box.buildTimeline()
        timeline.indices.forEach { i -> assertEquals(i % rhythm.steps.size, rhythm.stepIndexIn(timeline, i)) }
    }

    private companion object {
        const val BREATHS = 30
    }
}
