package app.atemkraft.data

import app.atemkraft.domain.SessionLogEntry
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

// Was Logbuch, „Meins“ und die Tafel aus den Sitzungen rechnen (Scheibe 5 des Neubaus v3): Gruppen,
// Tageszeiten, Serie, Wochenpunkte, vier Wochen, Bilanzsatz und Summen je Gruppe. Rein und ohne Texte:
// Die Oberfläche 2.11 (`ui/log`) und die neue (`:feature:meins`) rechnen mit denselben Funktionen.
// Maßgeblich ist immer der Kalendertag in der übergebenen Zone, nicht der Abstand in Stunden:
// 00:00 ist schon heute; ein Eintrag mit Datum nach heute (Uhr verstellt) zählt zu heute.

/** Zeitraum einer Logbuch-Gruppe; bestimmt den Kopf und das Zeitformat ihrer Zeilen. */
sealed interface LogPeriod {
    data object Today : LogPeriod

    data object Yesterday : LogPeriod

    /** Die übrigen der letzten 7 Tage ([isRecentDay], ohne Heute und Gestern). */
    data object LastSevenDays : LogPeriod

    /** Alles davor, je Kalendermonat. */
    data class Month(val month: YearMonth) : LogPeriod
}

/** Die Sitzungen eines Kalendertags, neueste zuerst. */
data class LogDay(val date: LocalDate, val entries: List<SessionLogEntry>)

/** Eine Gruppe im Verlauf, Tage neueste zuerst; [entries] alle Sitzungen der Gruppe in dieser Reihenfolge. */
data class LogGroup(val period: LogPeriod, val days: List<LogDay>) {
    val entries: List<SessionLogEntry> get() = days.flatMap { it.entries }
}

/** Tage der Übersicht: heute und die sechs davor – die Wochenpunkte, die Minuten daneben und die Gruppe im Verlauf. */
const val RECENT_DAYS = 7

/**
 * Gehört [day] zu den letzten 7 Tagen bis [today] (beide eingeschlossen)? Die eine Definition für
 * Wochenpunkte, „45 min in den letzten 7 Tagen“ und die Gruppe „Letzte 7 Tage“: Die Punkte zeigen
 * rollend die sieben Tage bis heute, also zählen Minuten und Gruppe dieselben Tage. Früher zählten
 * die Minuten rollend und die Gruppe „Diese Woche“ ab Montag – zweierlei unter einem Wort.
 */
fun isRecentDay(day: LocalDate, today: LocalDate): Boolean = !day.isAfter(today) && day.isAfter(today.minusDays(RECENT_DAYS.toLong()))

/** Kalendertag des Sitzungsbeginns in [zone]. */
private fun SessionLogEntry.day(zone: ZoneId): LocalDate = Instant.ofEpochMilli(startedAtEpochMs).atZone(zone).toLocalDate()

/** Kalendertag des Sitzungsbeginns in [zone]; ein Tag nach [today] (Uhr verstellt) zählt zu heute. */
private fun SessionLogEntry.dayUpTo(today: LocalDate, zone: ZoneId): LocalDate = day(zone).let { if (it.isAfter(today)) today else it }

/**
 * Teilt den Verlauf in Heute / Gestern / Letzte 7 Tage / je Kalendermonat, neueste Gruppe zuerst.
 * Maßgeblich ist der Kalendertag in [zone], nicht der Abstand in Stunden: 00:00 ist schon heute.
 * „Letzte 7 Tage“ sind dieselben Tage wie die Wochenpunkte ([isRecentDay]) ohne Heute und Gestern;
 * die Tageszeile („Mi 15.10.“) nennt das Datum, ein Mittwoch der Vorwoche ist so eindeutig.
 * Einträge mit Datum nach [today] (Uhr verstellt) zählen zu Heute. Innerhalb einer Gruppe sind
 * die Sitzungen je Kalendertag gebündelt ([LogDay]).
 */
fun groupLogEntries(entries: List<SessionLogEntry>, today: LocalDate, zone: ZoneId): List<LogGroup> {
    // Absteigend sortiert liegen die Zeiträume schon in der richtigen Reihenfolge – groupBy
    // behält die Reihenfolge des ersten Auftretens.
    return entries
        .sortedByDescending { it.startedAtEpochMs }
        .groupBy { entry -> entry.day(zone) }
        .map { (day, list) -> LogDay(day, list) }
        .groupBy { (day, _) -> periodOf(day, today) }
        .map { (period, days) -> LogGroup(period, days) }
}

/**
 * Zeitraum, zu dem [day] bis [today] gehört – für die Gruppen des Logbuchs und für „gestern
 * Abend“ unter „Zuletzt“ im Tab „Eigene“ dieselbe Einteilung. Ein Tag nach [today] (Uhr
 * verstellt) zählt zu Heute.
 */
fun periodOf(day: LocalDate, today: LocalDate): LogPeriod = when {
    !day.isBefore(today) -> LogPeriod.Today
    day == today.minusDays(1) -> LogPeriod.Yesterday
    isRecentDay(day, today) -> LogPeriod.LastSevenDays
    else -> LogPeriod.Month(YearMonth.from(day))
}

/**
 * Tageszeit in Laiensprache („gestern Abend“), nach der Stunde des Sitzungsbeginns: Morgen 5–10,
 * Mittag 11–13, Nachmittag 14–17, Abend 18–22, Nacht 23–4 Uhr. Reihenfolge = `own_day_parts`.
 */
enum class DayPart { MORNING, MIDDAY, AFTERNOON, EVENING, NIGHT }

/** Erste Stunde des Morgens: Die Stunden davor (0–4) sind die Nacht des Vortags. */
const val NIGHT_END_HOUR = 5

/** Tageszeit ([DayPart]) zur Stunde [hour] (0–23). */
fun dayPartOf(hour: Int): DayPart = when (hour) {
    in NIGHT_END_HOUR..10 -> DayPart.MORNING
    in 11..13 -> DayPart.MIDDAY
    in 14..17 -> DayPart.AFTERNOON
    in 18..22 -> DayPart.EVENING
    else -> DayPart.NIGHT
}

/**
 * Tage in Folge mit mindestens einer Sitzung, von heute rückwärts – oder von gestern, wenn heute
 * noch nichts war (die Serie reißt nicht schon am Morgen). Die Regel von 2.11 (`rememberLogStreak`);
 * gezeigt wird sie nur, wenn die Person die Serie eingeschaltet hat (`show_streak`, ab Werk aus).
 */
fun streakDays(entries: List<SessionLogEntry>, today: LocalDate, zone: ZoneId): Int {
    if (entries.isEmpty()) return 0
    val active = entries.map { it.day(zone).toEpochDay() }.toSet()
    val todayEpoch = today.toEpochDay()
    var day = if (todayEpoch in active) todayEpoch else todayEpoch - 1
    var streak = 0
    while (day in active) {
        streak++
        day--
    }
    return streak
}

/** Ein Tag der Wochenpunkte: wie oft geübt wurde und wie lange zusammen (Atmen und Stille). */
data class PracticeDay(val date: LocalDate, val sessions: Int, val durationMs: Long) {
    val practiced: Boolean get() = sessions > 0
}

/** Eine Woche der Übersicht „Vier Wochen“ (RN-6): sieben Tage ab [start], ältester zuerst. */
data class PracticeWeek(val start: LocalDate, val days: List<PracticeDay>) {
    /** An wie vielen Tagen dieser Woche geübt wurde („Woche vom 18. Nov.: an vier Tagen geübt“). */
    val activeDays: Int get() = days.count { it.practiced }
}

/** Bilanz unter den Wochenpunkten (RN-6 „An sechs Tagen, zusammen 65 min.“): Tage mit Übung und Minuten. */
data class RecentSummary(val activeDays: Int, val minutes: Long)

/** Summe einer Logbuch-Gruppe (RN-29 „5 Sitzungen · 38 min“). */
data class LogTotals(val sessions: Int, val minutes: Long)

/**
 * Die sieben Tage bis [today] (rollend, ältester zuerst, RN-6 „Mi … Di“) mit Sitzungen und Dauer je
 * Tag – dieselben Tage wie die Gruppe „Letzte 7 Tage“ samt Heute und Gestern ([isRecentDay]).
 */
fun recentDays(entries: List<SessionLogEntry>, today: LocalDate, zone: ZoneId): List<PracticeDay> = daysFrom(entries, today.minusDays(RECENT_DAYS - 1L), today, zone)

/**
 * Die [weeks] Wochen vor den sieben Tagen von [recentDays], neueste zuerst (RN-6 „vom 18. Nov.“,
 * „vom 11. Nov.“, „vom 4. Nov.“): Mit der laufenden Woche sind es vier. Jede Woche beginnt am selben
 * Wochentag wie die sieben Tage oben, so stehen die Spalten untereinander.
 */
fun fourWeeks(entries: List<SessionLogEntry>, today: LocalDate, zone: ZoneId, weeks: Int = EARLIER_WEEKS): List<PracticeWeek> = List(weeks) { index ->
    val start = today.minusDays(RECENT_DAYS * (index + 1L) + RECENT_DAYS - 1L)
    PracticeWeek(start, daysFrom(entries, start, start.plusDays(RECENT_DAYS - 1L), today, zone))
}

/** Die Wochen, die „Vier Wochen“ unter den sieben Tagen zeigt. */
const val EARLIER_WEEKS = 3

/**
 * Bilanz der Tage [days] (meist [recentDays]): an wie vielen geübt wurde und wie viele Minuten das
 * zusammen sind – erst summiert, dann einmal abgerundet wie die Wochenübersicht von 2.11.
 */
fun recentSummary(days: List<PracticeDay>): RecentSummary = RecentSummary(
    activeDays = days.count { it.practiced },
    minutes = days.sumOf { it.durationMs } / MILLIS_PER_MINUTE,
)

/** Sitzungen und Minuten einer Gruppe (Heute, Gestern, Letzte 7 Tage, Monat); Minuten wie [recentSummary]. */
fun groupTotals(group: LogGroup): LogTotals {
    val entries = group.entries
    return LogTotals(sessions = entries.size, minutes = entries.sumOf { it.durationMs } / MILLIS_PER_MINUTE)
}

private fun daysFrom(entries: List<SessionLogEntry>, first: LocalDate, last: LocalDate, zone: ZoneId): List<PracticeDay> = daysFrom(entries, first, last, last, zone)

private fun daysFrom(entries: List<SessionLogEntry>, first: LocalDate, last: LocalDate, today: LocalDate, zone: ZoneId): List<PracticeDay> {
    val byDay = entries.groupBy { it.dayUpTo(today, zone) }
    return generateSequence(first) { it.plusDays(1) }
        .takeWhile { !it.isAfter(last) }
        .map { date ->
            val list = byDay[date].orEmpty()
            PracticeDay(date, list.size, list.sumOf { it.durationMs })
        }
        .toList()
}

private const val MILLIS_PER_MINUTE = 60_000L
