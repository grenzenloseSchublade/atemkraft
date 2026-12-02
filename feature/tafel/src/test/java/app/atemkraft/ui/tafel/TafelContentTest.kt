package app.atemkraft.ui.tafel

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.MechanicsHolds
import app.atemkraft.domain.PatternSpec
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
 * die Schale beginnt. Muster haben dieselbe Tafel ohne Studienmarke, mit Fassungen (RN-31).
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
            listOf("mechanics", "instruction", "safety", "studies", "lore", "body", "terms", "sources", "see-also", "last"),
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
            assertEquals(exercise.id, terms.distinctBy { it.term }, terms)
            // Die Pille zeigt ein Wort, das im Namen des Begriffs steht.
            terms.forEach { assertTrue(it.toString(), it.label in it.term.name) }
            // Jede Übung mit Sitzung hat Mechanik und Startleiste; die Keys sind eindeutig.
            assertEquals(exercise.id, v.keys().distinct(), v.keys())
            if (exercise.guided) {
                assertTrue(exercise.id, "mechanics" in v.keys())
                assertTrue(exercise.id, v.start != null)
            }
            // Lehre nur, wo es Lehre gibt (nie in Studienfarbe – das prüft die Szene).
            assertEquals(exercise.id, exercise.lore != null, "lore" in v.keys())
        }
        val resonanz = view("resonanz").sections.filterIsInstance<TafelSection.Terms>().single().terms
        assertTrue(resonanz.toString(), resonanz.any { it.label == "HRV" })
        // Steht im Text *laṅghana*, zeigt die Pille *laṅghana* – nicht das erste Wort des Eintrags (*bṛṃhaṇa*).
        val sitali = view("4-7-8").sections.filterIsInstance<TafelSection.Terms>().single().terms
        val ayurveda = sitali.single { "*laṅghana*" in it.term.name }
        assertEquals("*laṅghana*", ayurveda.label)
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

    /**
     * Muster-Tafel (RN-31): Abendwelle (4 s ein, 8 s aus, 10 min) als eigenes Muster – Kicker, Meta „von dir gestaltet“
     * bzw. „angepasst auf 15 min“, Studienlage ohne Marke mit dem Mustertext (TEXT-07), Lehre aus dem Muster, Fassungen
     * am Ende; im Blatt „Anpassen“ nur Dauer und Stille (die Phasen ändert der Editor). Das Muster des Tages ist
     * vorbereitet: ohne Fassungen und „Zuletzt geübt“, statt ✎ „Als eigenes Muster anpassen ›“.
     */
    @Test
    fun `Muster-Tafel ohne Studienmarke, ohne Phasen im Blatt, mit Fassungen`() {
        val wave = GeneratedExercises.exerciseFrom(
            FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))),
            id = ExerciseIds.saved(7),
            name = "Abendwelle",
            minutes = 10,
        )
        val plain = tafelView(wave, ExerciseAdjustment.of(wave, null, 0), last = null, pattern = TafelPattern(fromDaily = false, canRestore = true))
        assertEquals(TafelKind.PATTERN, plain.head.kind)
        assertEquals("Abendwelle", plain.head.name)
        assertEquals(TafelMeta.Own(fromDaily = false, adjustedMinutes = null), plain.head.meta)
        assertFalse(plain.head.adjusted)
        val studies = plain.sections.filterIsInstance<TafelSection.Studies>().single()
        assertNull("Muster tragen kein Etikett (TEXT-07)", studies.level)
        assertTrue("Zu genau diesem Muster gibt es keine Studien (TEXT-07, RN-31)", studies.noStudies)
        assertEquals(wave.effect, studies.teaser)
        assertNull("Der Takt steht in der Mechanik, nicht noch einmal im Kopf (RN-31)", plain.head.description)
        assertEquals(wave.lore, plain.sections.filterIsInstance<TafelSection.Lore>().single().lore)
        assertEquals(TafelSection.Versions(canRestore = true), plain.sections.last())
        assertTrue("mechanics" in plain.keys())

        // Auf 15 min angepasst: Meta, Startleiste und Plan sagen dasselbe; Phasen gibt es im Blatt nicht.
        val adjustment = ExerciseAdjustment.of(wave, IntervalOverrides(duration = 15), 0)
        assertFalse(adjustment.phasesShown)
        assertTrue(adjustment.phasesInEditor)
        val adjusted = tafelView(wave, adjustment, last = entry(wave.id, 5L, null, "Abendwelle"), pattern = TafelPattern(fromDaily = false, canRestore = false))
        assertEquals(TafelMeta.Own(fromDaily = false, adjustedMinutes = 15), adjusted.head.meta)
        assertTrue(adjusted.head.adjusted)
        assertEquals(15, adjusted.start?.overrides?.duration)
        assertFalse(checkNotNull(adjusted.start).phasesAdjusted)
        assertEquals(listOf("last", "versions"), adjusted.keys().takeLast(2))
        assertEquals(TafelSection.Versions(canRestore = false), adjusted.sections.last())
        // Intensives Muster: Der Schwindel-Satz steht oben in den Hinweisen, nicht noch einmal unter „Studienlage“.
        val hard = GeneratedExercises.exerciseFrom(
            FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 30), FreePhase(FreePhaseType.OUT, 8))),
            id = ExerciseIds.saved(8),
            name = "Lang halten",
        )
        assertTrue(hard.caution)
        val hardView = tafelView(hard, ExerciseAdjustment.of(hard, null, 0), last = null, pattern = TafelPattern(fromDaily = false, canRestore = false))
        val hardStudies = hardView.sections.filterIsInstance<TafelSection.Studies>().single()
        assertTrue(hardStudies.noStudies)
        assertNull(hardStudies.teaser)
        assertEquals("intense", hardView.keys().first())
        // Gespeichertes Tagesmuster: „aus dem Muster des Tages“.
        assertEquals(TafelMeta.Own(fromDaily = true, adjustedMinutes = null), tafelView(wave, null, null, TafelPattern(fromDaily = true, canRestore = false)).head.meta)

        // Muster des Tages (vorbereitet, E-7): keine Fassungen, kein „Zuletzt geübt“, statt ✎ der Weg zum Editor.
        val daily = GeneratedExercises.exerciseFrom(PatternSpec(4.0, null, 6.0, null, activating = false), id = ExerciseIds.DAILY, name = "Ruhig ausklingen")
        val today = tafelView(daily, ExerciseAdjustment.of(daily, null, 0), last = entry(daily.id, 5L, null, "Ruhig ausklingen"))
        assertEquals(TafelKind.DAILY, today.head.kind)
        assertEquals(TafelMeta.Daily, today.head.meta)
        assertNull(today.sections.filterIsInstance<TafelSection.Studies>().single().level)
        assertTrue(today.sections.filterIsInstance<TafelSection.Studies>().single().noStudies)
        assertEquals(TafelSection.AdaptDaily, today.sections.last())
        assertFalse("versions" in today.keys())
        assertFalse("last" in today.keys())
    }

    private fun entry(id: String, at: Long, feeling: Feeling?, name: String) = SessionLogEntry(
        exerciseId = id,
        exerciseName = name,
        family = null,
        startedAtEpochMs = at,
        durationMs = 60_000L,
        roundsCompleted = 1,
        feeling = feeling,
    )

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
