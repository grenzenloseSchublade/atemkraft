package app.atemkraft.data

import app.atemkraft.domain.SessionLogEntry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

/**
 * Wie „Meins“ und das Logbuch (RN-6, RN-29) Sitzungen zählen: nach Kalendertag, nicht nach Stunden (00:00 ist schon
 * heute, eine Uhr in der Zukunft zählt zu heute), die Woche Mi–Di bis heute und die Serie ab heute oder gestern
 * (heute Dienstag, 1. Dezember 2026). Gruppen und Summen der Prototyp-Daten sind Darstellung (Tests verschlankt 2026-12-05).
 */
class LogHistoryModelTest {

    private val zone = ZoneId.of("Europe/Berlin")
    private val today = LocalDate.of(2026, 12, 1)

    private fun entry(day: LocalDate, hour: Int, minute: Int, minutes: Long) = SessionLogEntry(
        exerciseId = "resonanz",
        exerciseName = "Resonanz-Atmung",
        family = null,
        startedAtEpochMs = day.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli(),
        durationMs = minutes * MINUTE,
        roundsCompleted = 0,
    )

    @Test
    fun `Kalendertag statt Stunden, Woche Mi bis Di`() {
        val midnight = entry(today, 0, 0, 5)
        val future = entry(today.plusDays(2), 9, 0, 3)
        val yesterdayLate = entry(today.minusDays(1), 23, 59, 4)
        val groups = groupLogEntries(listOf(midnight, future, yesterdayLate), today, zone)
        assertEquals(listOf(LogPeriod.Today, LogPeriod.Yesterday), groups.map { it.period })
        assertEquals(LogTotals(2, 8), groupTotals(groups.first()))
        val week = recentDays(listOf(midnight, future, yesterdayLate), today, zone)
        assertEquals(DayOfWeek.WEDNESDAY, week.first().date.dayOfWeek)
        assertEquals(today, week.last().date)
        assertEquals(listOf(0, 0, 0, 0, 0, 1, 2), week.map { it.sessions })
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
