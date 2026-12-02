package app.atemkraft.domain

import app.atemkraft.data.BuiltInExercises
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mechanik der Tafel (RN-3, RN-15, RN-17, RN-49): eine ganze Runde in echten Sekunden, nie halbiert; kurze
 * Atemzüge zweimal; mehrteilige Runden in Abschnitten; Gewohnheiten ohne. Aus der angepassten Übung.
 */
class MechanicsTest {

    private val byId = BuiltInExercises.all.associateBy { it.id }

    private fun mechanicsOf(id: String, config: SessionConfig = SessionConfig()): Mechanics = checkNotNull(checkNotNull(byId[id]).adjusted(config).mechanics()) { id }

    private fun timed(m: Mechanics): List<MechanicsStep> = m.parts.flatMap { (it as MechanicsPart.Timed).steps }

    @Test
    fun `Nadi Shodhana zeigt die ganze Runde mit beiden Seiten`() {
        val m = mechanicsOf("nadi-shodhana")
        val steps = timed(m)
        assertEquals(listOf(5000L, 6000L, 5000L, 6000L), steps.map { it.millis })
        assertEquals(listOf(BreathSide.LEFT, BreathSide.RIGHT, BreathSide.RIGHT, BreathSide.LEFT), steps.map { it.side })
        assertEquals(22_000L, m.roundMillis)
        assertEquals(1, m.cycles)
        assertFalse(m.perBreath)
        // Gestartet wird die Vorgabe von 6 min (5,5 gerundet): 16 Runden zu 22 s, nicht die 15 aus den Daten.
        assertEquals(16, m.repeats)
        assertEquals(MechanicsHolds.NONE, m.holds)
        assertTrue(m.drawable)
        assertEquals(22_000L, m.rhythm?.cycleMillis)
    }

    @Test
    fun `Box zeigt eine Runde mit vollem und leerem Halten`() {
        val m = mechanicsOf("box-4-4-4-4")
        val steps = timed(m)
        assertEquals(listOf(PhaseType.INHALE, PhaseType.HOLD_FULL, PhaseType.EXHALE, PhaseType.HOLD_EMPTY), steps.map { it.type })
        assertEquals(listOf(4000L, 8000L, 12_000L, 16_000L), steps.runningFold(0L) { t, s -> t + s.millis }.drop(1))
        assertEquals(listOf(1f, 0f), steps.filter { it.hold }.map { it.level.from })
        assertEquals(8, m.rounds)
        assertEquals(MechanicsHolds.FIXED, m.holds)
    }

    @Test
    fun `kurzer Atemzug steht zweimal da, auch angepasst`() {
        val m = mechanicsOf("resonanz")
        assertTrue(m.perBreath)
        assertEquals(2, m.cycles)
        assertEquals(10_000L, m.roundMillis)
        assertEquals(20_000L, m.rhythm?.cycleMillis)
        assertEquals(6.0, m.breathsPerMinute)

        val adjusted = mechanicsOf("resonanz", SessionConfig(minutes = 10, inhaleSeconds = 4.0, exhaleSeconds = 7.0))
        assertEquals(11_000L, adjusted.roundMillis)
        assertEquals(22_000L, adjusted.rhythm?.cycleMillis)
        assertEquals(5.5, adjusted.breathsPerMinute)
    }

    @Test
    fun `Wim Hof steht in Abschnitten mit offenem Halten`() {
        val m = mechanicsOf("wim-hof")
        val repeated = m.parts.first() as MechanicsPart.Repeated
        assertEquals(30, repeated.count)
        assertEquals(RepeatKind.BREATHS, repeated.kind)
        val open = m.parts.filterIsInstance<MechanicsPart.Open>().single()
        assertEquals(PhaseType.HOLD_EMPTY, open.type)
        assertEquals(0f, open.level)
        val fullHold = m.parts.filterIsInstance<MechanicsPart.Timed>().flatMap { it.steps }.single { it.type == PhaseType.HOLD_FULL }
        assertEquals(15_000L, fullHold.millis)
        assertNull(m.roundMillis)
        assertTrue(m.openEnded)
        assertEquals(MechanicsHolds.OPEN, m.holds)
        assertFalse(m.drawable)
        assertNull(m.rhythm)
        assertEquals(3, m.rounds)
    }

    @Test
    fun `Feueratmung zaehlt Stoesse und hat keine Zeitachse`() {
        val m = mechanicsOf("feueratmung")
        assertEquals(RepeatKind.STROKES, (m.parts.first() as MechanicsPart.Repeated).kind)
        assertEquals(75_000L, m.roundMillis)
        assertFalse(m.drawable)
    }

    @Test
    fun `jede Uebung mit Sitzung hat eine Mechanik, Gewohnheiten keine`() {
        BuiltInExercises.all.forEach { exercise ->
            val m = exercise.mechanics()
            if (exercise.guided) {
                assertNotNull(exercise.id, m)
                assertEquals(exercise.id, exercise.estimatedTotalSeconds(), m!!.totalSeconds)
            } else {
                assertNull(exercise.id, m)
            }
        }
    }
}
