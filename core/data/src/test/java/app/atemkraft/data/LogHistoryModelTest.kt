package app.atemkraft.data

import app.atemkraft.domain.SessionLogEntry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * Was „Meins“ und das Logbuch (RN-6, RN-29) aus den Sitzungen rechnen, mit den verbindlichen Prototyp-Daten
 * aus RN-NOTIZEN (heute Dienstag, 1. Dezember 2026, 33 Einträge): Gruppen samt Summen, Woche Mi–Di mit
 * Bilanzsatz, die drei früheren Wochen, Kalendertag statt Stunden (00:00, Uhr in der Zukunft) und die Serie.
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

    /** Die 33 Einträge der Tafeln: die neun benannten, dazu November und Oktober wie in RN-6 und RN-29 gezählt. */
    private val prototype: List<SessionLogEntry> = buildList {
        add(entry(today, 21, 41, 15))
        add(entry(today, 7, 20, 2))
        add(entry(day(30), 21, 40, 10))
        add(entry(day(29), 7, 15, 6))
        add(entry(day(28), 7, 40, 15))
        add(entry(day(26), 18, 20, 4))
        add(entry(day(26), 7, 5, 3))
        add(entry(day(25), 21, 30, 10))
        add(entry(day(24), 21, 40, 10))
        // November davor: die Punkte von „Vier Wochen“ (18., 21., 22.; 12., 16.; 4., 6., 10.), zwei Tage doppelt.
        listOf(18, 21, 22, 12, 16, 4, 6, 10).forEach { add(entry(day(it), 7, 0, 9)) }
        add(entry(day(22), 18, 0, 7))
        add(entry(day(6), 18, 0, 7))
        // Oktober: 14 Sitzungen, 131 min (zuletzt Box-Atmung am 30., 18:05, 4 min).
        add(entry(LocalDate.of(2026, 10, 30), 18, 5, 4))
        (1..12).forEach { add(entry(LocalDate.of(2026, 10, it), 7, 0, 9)) }
        add(entry(LocalDate.of(2026, 10, 15), 7, 0, 19))
    }

    private fun day(dayOfNovember: Int) = LocalDate.of(2026, 11, dayOfNovember)

    @Test
    fun groupsAndTotalsFollowThePlates() {
        assertEquals(33, prototype.size)
        val groups = groupLogEntries(prototype.shuffled(), today, zone)
        // „Letzte 7 Tage“ rollend, nicht ab Montag (S-46, bis 2.11 im `PlaybackFlowTest`): heute ist Dienstag, ab
        // Montag gezählt bliebe die Gruppe leer; der 24. 11. (vor sieben Tagen) zählt schon zum November.
        assertEquals(
            listOf(LogPeriod.Today, LogPeriod.Yesterday, LogPeriod.LastSevenDays, LogPeriod.Month(YearMonth.of(2026, 11)), LogPeriod.Month(YearMonth.of(2026, 10))),
            groups.map { it.period },
        )
        // RN-29: Heute 17 min · Gestern 10 min · Letzte 7 Tage 5 Sitzungen · 38 min · November 11 · 96 min · Oktober 14 · 131 min.
        assertEquals(
            listOf(LogTotals(2, 17), LogTotals(1, 10), LogTotals(5, 38), LogTotals(11, 96), LogTotals(14, 131)),
            groups.map(::groupTotals),
        )
        // Neueste zuerst, auch innerhalb eines Tages.
        assertEquals(listOf(15L, 2L), groups.first().entries.map { it.durationMs / MINUTE })
    }

    @Test
    fun weekRunsWednesdayToTuesdayWithSummary() {
        val week = recentDays(prototype, today, zone)
        assertEquals(DayOfWeek.WEDNESDAY, week.first().date.dayOfWeek)
        assertEquals(today, week.last().date)
        // RN-6: Mi 1 · Do 2 · Fr 0 · Sa 1 · So 1 · Mo 1 · Di 2; „An sechs Tagen, zusammen 65 min.“
        assertEquals(listOf(1, 2, 0, 1, 1, 1, 2), week.map { it.sessions })
        assertEquals(RecentSummary(activeDays = 6, minutes = 65), recentSummary(week))

        val earlier = fourWeeks(prototype, today, zone)
        assertEquals(listOf(day(18), day(11), day(4)), earlier.map { it.start })
        assertEquals(listOf(4, 2, 3), earlier.map { it.activeDays })
        assertEquals(listOf(true, false, false, true, true, false, true), earlier.first().days.map { it.practiced })
    }

    @Test
    fun calendarDayCountsNotHours() {
        // 00:00 ist schon heute; ein Eintrag mit Datum nach heute (Uhr verstellt) zählt zu heute.
        val midnight = entry(today, 0, 0, 5)
        val future = entry(today.plusDays(2), 9, 0, 3)
        val yesterdayLate = entry(today.minusDays(1), 23, 59, 4)
        val groups = groupLogEntries(listOf(midnight, future, yesterdayLate), today, zone)
        assertEquals(listOf(LogPeriod.Today, LogPeriod.Yesterday), groups.map { it.period })
        assertEquals(LogTotals(2, 8), groupTotals(groups.first()))
        val week = recentDays(listOf(midnight, future, yesterdayLate), today, zone)
        assertEquals(listOf(0, 0, 0, 0, 0, 1, 2), week.map { it.sessions })
    }

    @Test
    fun streakCountsBackFromTodayOrYesterday() {
        // Heute, Mo, So, Sa – am Freitag (27.) war nichts.
        assertEquals(4, streakDays(prototype, today, zone))
        // Heute noch nichts: Die Serie zählt ab gestern und reißt nicht schon am Morgen.
        val withoutToday = prototype.filterNot { it.startedAtEpochMs >= today.atStartOfDay(zone).toInstant().toEpochMilli() }
        assertEquals(3, streakDays(withoutToday, today, zone))
        assertEquals(0, streakDays(withoutToday, today.plusDays(1), zone))
        assertEquals(0, streakDays(emptyList(), today, zone))
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
