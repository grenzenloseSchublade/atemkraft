package app.atemkraft.domain

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.Pranayama
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * Register „Atemform“ (Tafel RN-14 #reg-form): Die berechnete Form jeder angeleiteten Übung ist die der
 * Tafel. Ändert sich eine Übung oder die Regel, zeigt der Test, welche Gruppe wechselt. Dazu die Kurve der
 * Listen ([listRhythm]), die aus denselben Segmenten gerechnet wird.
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

    /**
     * Listenkurve (RN-13, RN-NOTIZEN „Tabelle Übung → Pfad“): jede Übung mit Sitzung hat eine, auch die Feueratmung;
     * Wim Hof zeigt vier Zacken, dann Ausatmen, Halten leer, Einatmen, Halten voll, Ausatmen; Nadi Shodhana eine ganze
     * Runde mit zwei Wellen. Die Kurve der Detailseite von 2.11 bleibt, wie sie ist.
     */
    @Test
    fun `Listenkurve zeigt eine ganze Runde, nur Gewohnheiten haben keine`() {
        BuiltInExercises.all.forEach { assertEquals(it.id, it.guided, it.listRhythm() != null) }
        val wimHof = BuiltInExercises.all.single { it.id == "wim-hof" }
        val types = wimHof.listRhythm()!!.steps.map { it.type }
        assertEquals(List(LIST_REPS) { listOf(PhaseType.INHALE, PhaseType.EXHALE) }.flatten(), types.take(2 * LIST_REPS))
        assertEquals(listOf(PhaseType.EXHALE, PhaseType.HOLD_EMPTY, PhaseType.INHALE, PhaseType.HOLD_FULL, PhaseType.EXHALE), types.drop(2 * LIST_REPS))
        val fire = BuiltInExercises.all.single { it.id == "feueratmung" }
        assertNull(fire.breathRhythm())
        val strokes = fire.listRhythm()!!.steps.filter { it.type != PhaseType.REST }
        assertEquals(2 * LIST_REPS, strokes.size)
        assertTrue("Stöße unter dem vollen Atem", strokes.all { abs(it.level.to - it.level.from) < 0.5f && it.level.from > 0f })
        val nadi = BuiltInExercises.all.single { it.id == "nadi-shodhana" }
        assertEquals(4, nadi.listRhythm()!!.steps.size)
        assertEquals(2, nadi.breathRhythm()!!.steps.size)
        val steps = BuiltInExercises.all.mapNotNull { it.listRhythm() }.flatMap { r -> r.steps.zipWithNext() }
        assertTrue("stetig", steps.all { (a, b) -> a.level.to == b.level.from })
    }
}
