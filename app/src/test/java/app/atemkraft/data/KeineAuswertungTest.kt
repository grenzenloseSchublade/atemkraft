package app.atemkraft.data

import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.ui.meins.ExerciseLookup
import app.atemkraft.ui.meins.LogLine
import app.atemkraft.ui.meins.MarkedItem
import app.atemkraft.ui.meins.MeinsInput
import app.atemkraft.ui.meins.logbuchView
import app.atemkraft.ui.meins.meinsView
import app.atemkraft.ui.tafel.TafelSection
import app.atemkraft.ui.tafel.latestOf
import app.atemkraft.ui.tafel.tafelView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

/**
 * Die App zählt, sie bewertet nicht (Leitplanke 8, SEC-LEGAL-04): Das Befinden steht als Wort an seiner Sitzung, sonst
 * nirgends. Meins, Logbuch und Tafel sehen mit und ohne Befinden gleich aus – nichts wird danach ausgewählt, sortiert, gezählt
 * oder gruppiert; „Zuletzt geübt“ ist die neueste Sitzung, nicht die mit dem besten Befinden; die Serie steht nur, wenn man
 * sie einschaltet (ab Werk aus, `SettingsMigrationTest`).
 */
class KeineAuswertungTest {

    private val zone = ZoneId.of("Europe/Berlin")
    private val today = LocalDate.of(2026, 12, 1)
    private val builtIn = BuiltInExercises.all.associateBy { it.id }
    private val lookup = ExerciseLookup { id -> builtIn[id] }

    private fun entry(id: String, day: LocalDate, hour: Int, feeling: Feeling?, kind: SessionKind = SessionKind.BREATHING) = SessionLogEntry(
        id = day.dayOfMonth * 100L + hour,
        exerciseId = id,
        exerciseName = builtIn[id]?.name ?: "Stille",
        family = null,
        startedAtEpochMs = day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli(),
        durationMs = 10 * 60_000L,
        roundsCompleted = 1,
        kind = kind,
        feeling = feeling,
    )

    /** Sitzungen über drei Wochen mit jedem Befinden, auch ohne; die neueste Resonanz unruhig, die älteste ruhiger. */
    private val entries = listOf(
        entry("resonanz", today, 21, Feeling.RESTLESS),
        entry("box-4-4-4-4", today, 7, Feeling.RESTLESS),
        entry("resonanz", today.minusDays(1), 21, null),
        entry("feueratmung", today.minusDays(2), 7, Feeling.MORE_AWAKE),
        entry(ExerciseIds.MEDITATION, today.minusDays(3), 7, Feeling.MORE_TIRED, SessionKind.MEDITATION),
        entry("nadi-shodhana", today.minusDays(9), 18, Feeling.SAME),
        entry("resonanz", today.minusDays(16), 21, Feeling.CALMER),
    )

    private val withoutFeeling = entries.map { it.copy(feeling = null) }

    /** Die Zeile ohne ihr Wort: Befinden und die Reihe, in der es steht (sie folgt dem eigenen Wort, `Feeling.scaleForEntry`). */
    private fun LogLine.plain() = copy(entry = entry.copy(feeling = null), scale = emptyList())

    private fun input(entries: List<SessionLogEntry>, showStreak: Boolean) = MeinsInput(
        entries = entries,
        favorites = BuiltInExercises.all.filter { it.guided }.take(2),
        stillness = MarkedItem.Stillness(minutes = 20, openEnded = false),
        patterns = emptyList(),
        showStreak = showStreak,
        today = today,
        zone = zone,
        lookup = lookup,
    )

    @Test
    fun `Befinden steht nur an seiner Sitzung, nichts wird danach gewaehlt, sortiert oder gezaehlt`() {
        // Meins: dieselbe Seite mit und ohne Befinden, auch mit Serie.
        listOf(false, true).forEach { streak ->
            val with = meinsView(input(entries, streak))
            val without = meinsView(input(withoutFeeling, streak))
            assertEquals("Meins, Serie $streak", without.copy(recent = without.recent.map { it.plain() }), with.copy(recent = with.recent.map { it.plain() }))
        }
        // Serie nur, wenn eingeschaltet.
        assertNull(meinsView(input(entries, showStreak = false)).streak)

        // Logbuch: dieselben Gruppen, Zeilen in derselben Reihenfolge, dieselben Summen.
        fun log(entries: List<SessionLogEntry>) = logbuchView(entries, today, zone, lookup).map { it.copy(lines = it.lines.map { line -> line.plain() }) }
        assertEquals("Logbuch", log(withoutFeeling), log(entries))

        // Tafel: „Zuletzt geübt“ ist die neueste Sitzung mit ihrem Wort (unruhig), nicht die ältere „ruhiger“; die Tafel hat mit
        // und ohne Befinden dieselben Abschnitte.
        val resonanz = builtIn.getValue("resonanz")
        val newest = latestOf(entries, "resonanz")
        assertEquals(entries.first(), newest)
        val adjustment = ExerciseAdjustment.of(resonanz, null, 0)
        val view = tafelView(resonanz, adjustment, newest)
        assertEquals(TafelSection.Last(newest!!.startedAtEpochMs, Feeling.RESTLESS, newest.id), view.sections.filterIsInstance<TafelSection.Last>().single())
        val plain = tafelView(resonanz, adjustment, newest.copy(feeling = null))
        assertEquals("Tafel", plain.sections.map { it.key }, view.sections.map { it.key })
    }
}
