package app.atemkraft.ui.meins

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.LogPeriod
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * „Meins“ und das Logbuch als reines Modell (RN-6, RN-29, RN-30, RN-42 lf1–lf2, lf6), mit den Prototyp-Daten der Tafeln
 * (heute Dienstag, 1. Dezember 2026): feste Reihenfolge der Abschnitte, Serie nur mit „Serie zeigen“ (ab Werk aus,
 * E-3), Leerzustände nur Text, „Alle n zeigen“ ab sieben, und je Zeile Name, Befinden-Reihe und Weg zur Übung –
 * ein gelöschtes Muster und das Muster des Tages ohne Weg.
 */
class MeinsContentTest {

    private val zone = ZoneId.of("Europe/Berlin")
    private val today = LocalDate.of(2026, 12, 1)
    private val builtIn = BuiltInExercises.all.associateBy { it.id }
    private val lookup = ExerciseLookup { id -> builtIn[id] }

    private fun entry(
        id: String,
        day: LocalDate,
        hour: Int,
        minutes: Long,
        feeling: Feeling? = null,
        silenceMs: Long? = null,
        kind: SessionKind = SessionKind.BREATHING,
        family: BreathingFamily? = null,
    ) = SessionLogEntry(
        id = day.dayOfMonth * 100L + hour,
        exerciseId = id,
        exerciseName = builtIn[id]?.name ?: "Abendwelle",
        family = family,
        startedAtEpochMs = day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli(),
        durationMs = minutes * MINUTE,
        roundsCompleted = 1,
        kind = kind,
        feeling = feeling,
        silenceMs = silenceMs,
    )

    private val nov = { d: Int -> LocalDate.of(2026, 11, d) }

    /** Die neun benannten Einträge der Tafeln (RN-NOTIZEN), Abendwelle als gespeichertes Muster „muster-1“. */
    private val prototype = listOf(
        entry("resonanz", today, 21, 15, Feeling.CALMER, silenceMs = 5 * MINUTE),
        entry("box-4-4-4-4", today, 7, 2, Feeling.SAME),
        entry("resonanz", nov(30), 21, 10),
        entry("nadi-shodhana", nov(29), 7, 6, Feeling.CALMER),
        entry(ExerciseIds.MEDITATION, nov(28), 7, 15, kind = SessionKind.MEDITATION),
        entry("box-4-4-4-4", nov(26), 18, 4, Feeling.SAME),
        entry("feueratmung", nov(26), 7, 3, Feeling.MORE_AWAKE, family = BreathingFamily.UPREGULATE),
        entry(ExerciseIds.saved(1), nov(25), 21, 10),
        entry("resonanz", nov(24), 21, 10, Feeling.CALMER),
    )

    private fun input(entries: List<SessionLogEntry> = prototype, showStreak: Boolean = false, marked: Int = 2) = MeinsInput(
        entries = entries,
        favorites = BuiltInExercises.all.filter { it.guided }.take(marked),
        stillness = MarkedItem.Stillness(minutes = 20, openEnded = false),
        patterns = emptyList(),
        showStreak = showStreak,
        today = today,
        zone = zone,
        lookup = lookup,
    )

    @Test
    fun `Reihenfolge wie RN-6, Serie nur mit Serie zeigen`() {
        val view = meinsView(input())
        assertEquals(
            listOf(MeinsSection.WEEK, MeinsSection.LOG, MeinsSection.MARKED, MeinsSection.PATTERNS, MeinsSection.DAILY, MeinsSection.BACKUP),
            view.sections,
        )
        // Sa 28. bis Di 1. in Folge: vier Tage – aber nur, wenn „Serie zeigen“ an ist (ab Werk aus).
        assertNull(view.streak)
        assertEquals(4, meinsView(input(showStreak = true)).streak)
        // Ein Tag ist noch keine Serie (wie 2.11).
        assertNull(meinsView(input(entries = prototype.take(2), showStreak = true)).streak)
        // Zuletzt geübt: die zwei neuesten, die Stille gemerkt zuletzt unter „Tut mir gut“.
        assertEquals(listOf(today.dayOfMonth * 100L + 21, today.dayOfMonth * 100L + 7), view.recent.map { it.id })
        assertTrue(view.marked.last() is MarkedItem.Stillness)
        assertEquals(3, view.earlier.size)
    }

    @Test
    fun `Leer - nur Text, kein Logbuch, kein Vier Wochen`() {
        val empty = meinsView(input(entries = emptyList(), marked = 0).copy(stillness = null))
        assertFalse(empty.practiced)
        assertFalse(MeinsSection.LOG in empty.sections)
        assertTrue(empty.week.all { it.sessions == 0 })
        assertTrue(empty.earlier.isEmpty())
        assertTrue(empty.marked.isEmpty())
        assertTrue(empty.patterns.isEmpty())
        // Die übrigen Abschnitte bleiben stehen (RN-42 lf2: man sieht, was hier einmal sein kann).
        assertEquals(listOf(MeinsSection.WEEK, MeinsSection.MARKED, MeinsSection.PATTERNS, MeinsSection.DAILY, MeinsSection.BACKUP), empty.sections)
    }

    @Test
    fun `Tut mir gut zeigt ab sieben erst sechs und Alle n zeigen`() {
        val six = meinsView(input(marked = 5)).marked
        assertEquals(6, six.size)
        assertFalse(hasMoreMarked(six))
        assertEquals(six, markedShown(six, expanded = false))
        val nine = meinsView(input(marked = 8)).marked
        assertTrue(hasMoreMarked(nine))
        assertEquals(MARKED_PREVIEW, markedShown(nine, expanded = false).size)
        assertEquals(nine, markedShown(nine, expanded = true))
        // Kurz in der Pille wie RN-6; ein eigenes Muster heißt, wie es benannt ist.
        assertEquals("Nadi Shodhana", MarkedItem.Practice("nadi-shodhana", "Nadi Shodhana (Wechselatmung)").pillName())
        assertEquals("Abends (lang)", MarkedItem.Practice(ExerciseIds.saved(3L), "Abends (lang)").pillName())
    }

    @Test
    fun `Logbuch-Zeilen - Stille danach, Befinden-Reihe und Weg zur Uebung`() {
        val sections = logbuchView(prototype, today, zone, lookup)
        // Di 24.11. liegt schon vor den letzten sieben Tagen: „Früher › November“ (RN-29).
        assertEquals(listOf(LogPeriod.Today, LogPeriod.Yesterday, LogPeriod.LastSevenDays, LogPeriod.Month(YearMonth.of(2026, 11))), sections.map { it.period })
        val lines = sections.flatMap { it.lines }.associateBy { it.id }
        val evening = lines.getValue(121L)
        assertTrue(evening.toSilence)
        assertEquals(LogOpen.PLATE, evening.open)
        assertEquals(Feeling.CALM_SCALE, evening.scale)
        // Feueratmung: aktivierend – wacher · wie vorher · müder (RN-30 #aktiv).
        assertEquals(Feeling.ACTIVATING_SCALE, lines.getValue(2607L).scale)
        // Stille: „Übung öffnen“ führt zu „Stille einrichten“.
        val stillness = lines.getValue(2807L)
        assertTrue(stillness.stillness)
        assertEquals(LogOpen.STILLNESS, stillness.open)
        // Ein gelöschtes Muster bleibt als „Abendwelle · gelöscht“ stehen, ohne Weg (RN-42 lf6).
        val wave = lines.getValue(2521L)
        assertTrue(wave.deleted)
        assertNull(wave.open)
        // Das Muster des Tages ist heute ein anderes: kein Weg, nicht „gelöscht“.
        val daily = logLine(entry(ExerciseIds.DAILY, nov(27), 8, 5), today, zone, lookup)
        assertNull(daily.open)
        assertFalse(daily.deleted)
        assertEquals(LogPeriod.LastSevenDays, daily.period)
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
