package app.atemkraft.playback.engine

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.adjusted
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Anpassen auf der Tafel (RN-16): eine Regel mit dem Plan. Was Startleiste und Blatt aus [ExerciseAdjustment]
 * zeigen, startet [SessionPlanFactory] mit dessen [ExerciseAdjustment.overrides] genau so (Was dasteht, ist,
 * was läuft); zurückgesteppt wird nichts gespeichert; Gespeichertes ist geklemmt; Muster ändern nur Dauer und
 * Stille; nach Atmen im Gehen folgt keine Stille.
 */
class ExerciseAdjustmentTest {

    private val stillness = MeditationConfig(mode = MeditationMode.TIMED, minutes = 5)

    /** Ein Fehlschlag nennt im Stacktrace den Fall (die aufgerufene Methode). */
    @Test
    fun `Was dasteht, ist, was laeuft`() {
        `jede eingebaute Uebung startet, was die Anpassung zeigt`()
        `zurueckgesteppt ist nichts angepasst`()
        `Gespeichertes wird geklemmt`()
        `ueber dem Ueblichen fragt ein Hinweis, gesperrt wird nichts`()
        `eigene Muster aendern nur Dauer und Stille`()
        `nach Atmen im Gehen folgt keine Stille`()
    }

    private fun `jede eingebaute Uebung startet, was die Anpassung zeigt`() {
        BuiltInExercises.all.filter { it.guided }.forEach { exercise ->
            listOf(true, false).forEach { byDefault ->
                val start = ExerciseAdjustment.of(exercise, null, ExerciseAdjustment.silenceDefaultOf(exercise, byDefault, stillness))
                val variants = listOf(start) + AdjustField.entries.flatMap { field -> listOf(1, -1).map { start.step(field, it) } } +
                    start.step(AdjustField.DURATION, 1).step(AdjustField.EXHALE, 1).step(AdjustField.SILENCE, -1)
                variants.forEach { adj ->
                    val id = "${exercise.id} $adj"
                    assertEquals(id, SessionPlanFactory.adjusted(exercise, adj.overrides), adj.adjusted(exercise))
                    assertEquals(id, SessionPlanFactory.silenceAfterMinutes(exercise, adj.overrides, byDefault, stillness), adj.silenceMinutes)
                    if (adj.overrides != null) assertEquals(id, SessionPlanFactory.sessionConfigOf(exercise, adj.overrides), adj.config())
                }
            }
        }
    }

    private fun `zurueckgesteppt ist nichts angepasst`() {
        val resonance = BuiltInExercises.all.first { it.id == "resonanz" }
        val start = ExerciseAdjustment.of(resonance, null, silenceDefault = 5)
        val changed = start.step(AdjustField.EXHALE, 1).step(AdjustField.SILENCE, -5)
        assertTrue(changed.modified)
        assertEquals(IntervalOverrides(10, 4, null, 7, 0), changed.overrides)
        val back = changed.step(AdjustField.EXHALE, -1).step(AdjustField.SILENCE, 5)
        assertFalse(back.modified)
        assertNull(back.overrides)
        assertNull(changed.reset().overrides)
        // Aus ist die Grenze: „–“ ist gesperrt.
        assertFalse(start.step(AdjustField.SILENCE, -5).canStep(AdjustField.SILENCE, -1))
    }

    private fun `Gespeichertes wird geklemmt`() {
        val box = BuiltInExercises.all.first { it.id == "box-4-4-4-4" }
        val adj = ExerciseAdjustment.of(box, IntervalOverrides(duration = 9999, inhale = 0, hold = 5000, exhale = 5000, silence = 5000), silenceDefault = 0)
        assertEquals(AdjustLimits.MINUTES.last, adj.duration)
        assertEquals(AdjustLimits.INHALE_S.first, adj.inhale)
        assertEquals(AdjustLimits.HOLD_S.last, adj.hold)
        assertEquals(AdjustLimits.EXHALE_S.last, adj.exhale)
        assertEquals(AdjustLimits.SILENCE_MINUTES.last, adj.silenceMinutes)
        assertFalse(adj.canStep(AdjustField.DURATION, 1))
    }

    private fun `ueber dem Ueblichen fragt ein Hinweis, gesperrt wird nichts`() {
        fun of(id: String, stored: IntervalOverrides?) = ExerciseAdjustment.of(BuiltInExercises.all.first { it.id == id }, stored, silenceDefault = 0)
        // Ab Werk nie ein Hinweis.
        BuiltInExercises.all.filter { it.guided }.forEach { exercise ->
            val start = ExerciseAdjustment.of(exercise, null, 0)
            assertFalse(exercise.id, start.durationUnusual || start.phasesUnusual)
        }
        val box = of("box-4-4-4-4", IntervalOverrides(duration = 30))
        assertFalse(box.defaults.roundBased)
        assertFalse(box.durationUnusual)
        assertTrue(box.step(AdjustField.DURATION, 1).durationUnusual)
        assertTrue(box.step(AdjustField.DURATION, 30).canStep(AdjustField.DURATION, 1))
        val sigh = of("physiological-sigh", null).step(AdjustField.DURATION, 17)
        assertEquals(20, sigh.duration)
        assertTrue(sigh.durationUnusual)
        assertTrue(of("4-7-8", IntervalOverrides(hold = 21)).phasesUnusual)
    }

    private fun `eigene Muster aendern nur Dauer und Stille`() {
        val pattern = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))
        val own = GeneratedExercises.exerciseFrom(pattern, ExerciseIds.saved(7), "Abendwelle", minutes = 10)
        val adj = ExerciseAdjustment.of(own, IntervalOverrides(duration = 15, inhale = 6, exhale = 6, silence = 3), silenceDefault = 0)
        assertTrue(adj.phasesInEditor)
        assertFalse(adj.phasesShown)
        assertEquals(15, adj.duration)
        assertEquals(4, adj.inhale)
        assertEquals(8, adj.exhale)
        assertEquals(3, adj.silenceMinutes)
        assertFalse(adj.canStep(AdjustField.EXHALE, 1))
        assertEquals(own.adjusted(adj.config()), SessionPlanFactory.adjusted(own, adj.overrides))
    }

    private fun `nach Atmen im Gehen folgt keine Stille`() {
        val walking = BuiltInExercises.all.first { it.id == "walking-breath" }
        val adj = ExerciseAdjustment.of(walking, IntervalOverrides(duration = 5, silence = 10), ExerciseAdjustment.silenceDefaultOf(walking, true, stillness))
        assertNull(adj.silenceDefault)
        assertNull(adj.value(AdjustField.SILENCE))
        assertEquals(0, adj.silenceMinutes)
        assertFalse(adj.canStep(AdjustField.SILENCE, 1))
    }
}
