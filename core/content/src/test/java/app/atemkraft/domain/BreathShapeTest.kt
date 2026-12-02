package app.atemkraft.domain

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.Pranayama
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Register „Atemform“ (Tafel RN-14 #reg-form): Die berechnete Form jeder angeleiteten Übung ist die der
 * Tafel. Ändert sich eine Übung oder die Regel, zeigt der Test, welche Gruppe wechselt.
 */
class BreathShapeTest {

    @Test
    fun `jede Uebung steht in der Gruppe der Tafel`() {
        val expected = mapOf(
            BreathShape.EVEN to setOf("resonanz", "zwerchfell", "sitali", "ujjayi", "nadi-shodhana"),
            BreathShape.LONG_EXHALE to setOf("cyclic-sighing", "physiological-sigh", "bhramari", "lippenbremse", "walking-breath"),
            BreathShape.HOLD to setOf("box-4-4-4-4", "4-7-8"),
            BreathShape.STEPS to setOf("dirgha", "viloma-ein", "viloma-aus"),
            BreathShape.STRONG to setOf("wim-hof", "feueratmung"),
        )
        val actual = BuiltInExercises.all.filter { it.guided }.groupBy(::breathShapeOf).mapValues { (_, list) -> list.map { it.id }.toSet() }
        assertEquals(expected, actual)
    }

    @Test
    fun `Yoga-Reihenfolge folgt der Lehre, nicht der Liste`() {
        val ordered = ExerciseFilters.yogaOrdered(BuiltInExercises.all, Pranayama.exerciseIds).map { it.id }
        assertEquals(Pranayama.exerciseIds.toList(), ordered)
    }
}
