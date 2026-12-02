package app.atemkraft.ui.tafel

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.MechanicsHolds
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.Situation
import app.atemkraft.playback.engine.ExerciseAdjustment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Die Tafel als reines Modell (RN-3, RN-15, RN-17, RN-47, RN-49): feste Reihenfolge der Abschnitte, intensive Hinweise
 * nur oben (SA-04), Kurzquellen, Gewohnheiten ohne Mechanik und Startleiste, Begriffe einmal, „Siehe auch“ und
 * „Zuletzt geübt“ nur mit der neuesten Sitzung (SEC-LEGAL-04). Was die Startleiste zeigt, ist die Anpassung, mit der
 * die Schale beginnt.
 */
class TafelContentTest {

    private val byId = BuiltInExercises.all.associateBy { it.id }

    private fun view(id: String, stored: IntervalOverrides? = null, silence: Int? = 0, last: SessionLogEntry? = null): TafelView {
        val exercise = byId.getValue(id)
        val adjustment = if (exercise.guided) ExerciseAdjustment.of(exercise, stored, silence) else null
        return tafelView(exercise, adjustment, last)
    }

    private fun TafelView.keys() = sections.map { it.key }

    @Test
    fun `Reihenfolge der Abschnitte wie RN-3, intensive Hinweise nur oben`() {
        val nadi = view("nadi-shodhana", last = entry("nadi-shodhana", 2L, Feeling.CALMER))
        assertEquals(
            listOf("mechanics", "instruction", "safety", "studies", "lore", "terms", "sources", "see-also", "last"),
            nadi.keys(),
        )
        // Kopf: Name ohne Klammer, Sanskrit und Klammerwort in der Meta (RN-3).
        assertEquals("Nadi Shodhana", nadi.head.name)
        assertEquals(TafelMeta.Sanskrit("*nāḍī śodhana*", "Wechselatmung"), nadi.head.meta)
        assertEquals(TafelKind.EXERCISE, nadi.head.kind)

        // RN-17: Wim Hof – alle Hinweise zuerst, keine zweite Liste; Meta „3 Runden · Halten offen“, intensiv.
        val wimHof = view("wim-hof")
        assertEquals("intense", wimHof.keys().first())
        assertFalse("safety" in wimHof.keys())
        assertEquals(byId.getValue("wim-hof").cautions, (wimHof.sections.first() as TafelSection.Intense).cautions)
        assertEquals(TafelMeta.Rounds(3, MechanicsHolds.OPEN), wimHof.head.meta)
        assertTrue(wimHof.head.intense)

        // Feueratmung: Klammer ist nur das Sanskrit, sie steht nicht doppelt da.
        assertEquals(TafelMeta.Sanskrit("*kapālabhāti*", null), view("feueratmung").head.meta)
    }

    @Test
    fun `Box-Atmung wie RN-49 - Takt, Kurzquelle, Siehe auch`() {
        val box = view("box-4-4-4-4")
        assertEquals(TafelMeta.Pattern(listOf(4000L, 4000L, 4000L, 4000L), MechanicsHolds.FIXED), box.head.meta)
        val studies = box.sections.filterIsInstance<TafelSection.Studies>().single()
        assertTrue(studies.sources.toString(), "Balban u.\u00A0a. 2023" in studies.sources)
        val links = box.sections.filterIsInstance<TafelSection.Links>().single()
        assertEquals("resonanz", links.related?.id)
        assertEquals(Situation.FOCUS, links.situation?.situation)
        assertEquals(BreathShape.HOLD, links.shape)
        // Ohne Anpassung: 8 Runden, ohne Stille, nichts zu speichern.
        val start = checkNotNull(box.start)
        assertTrue(start.roundBased)
        assertEquals(8, start.rounds)
        assertEquals(0, start.silenceMinutes)
        assertNull(start.overrides)
        // Resonanz (RN-15): ein Atemzug je Runde, „etwa 6 Atemzüge pro Minute · ohne Halten“.
        assertEquals(TafelMeta.PerMinute(6.0, MechanicsHolds.NONE), view("resonanz").head.meta)
    }

    @Test
    fun `Gewohnheit als Lese-Tafel ohne Mechanik und Startleiste`() {
        val buteyko = view("buteyko")
        assertEquals(TafelKind.HABIT, buteyko.head.kind)
        assertEquals(TafelMeta.Habit, buteyko.head.meta)
        assertNull(buteyko.start)
        assertNull(buteyko.rhythm)
        assertEquals("habit-info", buteyko.keys().first())
        assertEquals("habit-end", buteyko.keys().last())
        assertFalse("mechanics" in buteyko.keys())
        assertTrue((buteyko.sections.first { it is TafelSection.Instruction } as TafelSection.Instruction).habit)
        // Hinweise als ruhige Liste (Warnfarbe bleibt den intensiven, RN-47); Siehe auch nach RN-47.
        assertTrue("safety" in buteyko.keys())
        val links = buteyko.sections.filterIsInstance<TafelSection.Links>().single()
        assertEquals("nasenatmung", links.related?.id)
        assertEquals(Situation.BREATHLESSNESS, links.situation?.situation)
        assertNull(links.shape)
        // Jede Gewohnheit, nie ein „Zuletzt geübt“.
        BuiltInExercises.all.filter { !it.guided }.forEach { habit ->
            val v = tafelView(habit, null, entry(habit.id, 1L, null))
            assertNull(habit.id, v.start)
            assertFalse(habit.id, "last" in v.keys())
        }
    }

    @Test
    fun `Begriffe je Begriff einmal, jede Uebung hat eine Tafel`() {
        BuiltInExercises.all.forEach { exercise ->
            val v = view(exercise.id)
            val terms = v.sections.filterIsInstance<TafelSection.Terms>().singleOrNull()?.terms.orEmpty()
            assertEquals(exercise.id, terms.distinct(), terms)
            // Jede Übung mit Sitzung hat Mechanik und Startleiste; die Keys sind eindeutig.
            assertEquals(exercise.id, v.keys().distinct(), v.keys())
            if (exercise.guided) {
                assertTrue(exercise.id, "mechanics" in v.keys())
                assertTrue(exercise.id, v.start != null)
            }
            // Lehre nur, wo es Lehre gibt (nie in Studienfarbe – das prüft die Szene).
            assertEquals(exercise.id, exercise.lore != null, "lore" in v.keys())
        }
        val resonanz = view("resonanz").sections.filterIsInstance<TafelSection.Terms>().single().terms.map { it.name }
        assertTrue(resonanz.toString(), resonanz.any { it.startsWith("HRV") })
    }

    @Test
    fun `Startleiste zeigt die gespeicherte Anpassung, Zuletzt nur die neueste Sitzung`() {
        // Resonanz auf 12 min, Ausatmen 7 s, 5 min Stille als Vorgabe.
        val stored = IntervalOverrides(duration = 12, inhale = 4, exhale = 7)
        val v = view("resonanz", stored = stored, silence = 5, last = null)
        val start = checkNotNull(v.start)
        assertEquals(stored, start.overrides)
        assertEquals(5, start.silenceMinutes)
        assertTrue(start.adjusted)
        assertTrue(v.head.adjusted)
        val mechanics = v.sections.filterIsInstance<TafelSection.Mechanic>().single()
        assertEquals(listOf(AdjustedPhase(PhaseType.EXHALE, 7)), mechanics.changed)
        assertTrue((v.sections.first { it is TafelSection.Instruction } as TafelSection.Instruction).adjustedNote)
        // Atmen im Gehen: nie Stille danach.
        assertNull(view("walking-breath", silence = null).start?.silenceMinutes)

        val entries = listOf(entry("nadi-shodhana", 10L, null), entry("nadi-shodhana", 30L, Feeling.CALMER), entry("box-4-4-4-4", 50L, null))
        val newest = checkNotNull(latestOf(entries, "nadi-shodhana"))
        assertEquals(30L, newest.startedAtEpochMs)
        val last = view("nadi-shodhana", last = newest).sections.filterIsInstance<TafelSection.Last>().single()
        assertEquals(TafelSection.Last(30L, Feeling.CALMER), last)
    }

    private fun entry(id: String, at: Long, feeling: Feeling?) = SessionLogEntry(
        exerciseId = id,
        exerciseName = byId.getValue(id).name,
        family = null,
        startedAtEpochMs = at,
        durationMs = 60_000L,
        roundsCompleted = 1,
        feeling = feeling,
    )
}
