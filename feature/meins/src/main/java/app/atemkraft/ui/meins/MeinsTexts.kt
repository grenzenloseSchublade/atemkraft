package app.atemkraft.ui.meins

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import app.atemkraft.data.LogPeriod
import app.atemkraft.data.LogTotals
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.feature.meins.R
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.feelingWord
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import app.atemkraft.core.designsystem.R as DesignR

/** Name einer Zeile: „Resonanz-Atmung, dann Stille“ (RN-6; den Pfeil der Tafel RN-29 kennt die Schrift nicht), „Stille“, „Abendwelle · gelöscht“ (RN-29, RN-42 lf6). */
@Composable
internal fun lineTitle(line: LogLine): String {
    val name = if (line.stillness) stringResource(R.string.log_stillness) else line.entry.exerciseName
    return when {
        line.deleted -> stringResource(R.string.log_deleted, name)
        line.toSilence -> stringResource(R.string.log_to_silence, name)
        else -> name
    }
}

/** Derselbe Name für TalkBack: „Resonanz-Atmung, danach Stille“ (der Pfeil wird nicht vorgelesen). */
@Composable
internal fun lineTitleSpoken(line: LogLine): String {
    val name = if (line.stillness) stringResource(R.string.log_stillness) else line.entry.exerciseName
    return when {
        line.deleted -> stringResource(R.string.log_deleted_spoken, name)
        line.toSilence -> stringResource(R.string.log_to_silence_spoken, name)
        else -> name
    }
}

/**
 * Zeit einer Zeile je Gruppe (RN-29), sichtbar und gesprochen: Heute und Gestern „21:41“, die letzten sieben Tage
 * „So 07:15“, früher „24. Nov. 21:40“; gesprochen „heute, 21 Uhr 41“, „Sonntag, 7 Uhr 15“, „24. November, 21 Uhr 40“.
 */
@Composable
internal fun lineTime(line: LogLine, zone: ZoneId): Pair<String, String> {
    val at = Instant.ofEpochMilli(line.entry.startedAtEpochMs).atZone(zone)
    val clock = stringResource(DesignR.string.v3_when_clock, at.hour, at.minute)
    val clockSpoken = clockSpoken(at)
    val weekdays = stringArrayResource(DesignR.array.v3_weekdays)
    val weekdaysShort = stringArrayResource(DesignR.array.v3_weekdays_short)
    val months = stringArrayResource(DesignR.array.v3_months)
    val monthsShort = stringArrayResource(DesignR.array.v3_months_short)
    return when (line.period) {
        LogPeriod.Today -> clock to stringResource(DesignR.string.v3_when_today_spoken, clockSpoken)

        LogPeriod.Yesterday -> clock to stringResource(DesignR.string.v3_when_yesterday_spoken, clockSpoken)

        LogPeriod.LastSevenDays -> stringResource(R.string.log_time_day, weekdaysShort[at.dayOfWeek.value - 1], clock) to
            stringResource(DesignR.string.v3_when_day_spoken, weekdays[at.dayOfWeek.value - 1], clockSpoken)

        is LogPeriod.Month -> stringResource(R.string.log_time_date, at.dayOfMonth, monthsShort[at.monthValue - 1], clock) to
            stringResource(DesignR.string.v3_when_date_spoken, at.dayOfMonth, months[at.monthValue - 1], clockSpoken)
    }
}

/**
 * Wann, mit Wochentag oder Datum ausgeschrieben, für „Zuletzt geübt“ in Meins und den Kopf des Eintrags (RN-6,
 * RN-30): „Heute, 21:41“, „Gestern, 21:40“, „Donnerstag, 07:05“, „24. November, 21:40“.
 */
@Composable
internal fun lineWhen(line: LogLine, zone: ZoneId): String {
    val at = Instant.ofEpochMilli(line.entry.startedAtEpochMs).atZone(zone)
    val clock = stringResource(DesignR.string.v3_when_clock, at.hour, at.minute)
    val text = when (line.period) {
        LogPeriod.Today -> stringResource(DesignR.string.v3_when_today, clock)
        LogPeriod.Yesterday -> stringResource(DesignR.string.v3_when_yesterday, clock)
        LogPeriod.LastSevenDays -> stringResource(DesignR.string.v3_when_day, stringArrayResource(DesignR.array.v3_weekdays)[at.dayOfWeek.value - 1], clock)
        is LogPeriod.Month -> stringResource(DesignR.string.v3_when_date_spoken, at.dayOfMonth, stringArrayResource(DesignR.array.v3_months)[at.monthValue - 1], clock)
    }
    return text.replaceFirstChar { it.uppercase() }
}

/** Uhrzeit ausgeschrieben: „7 Uhr 15“, „21 Uhr“. */
@Composable
private fun clockSpoken(at: ZonedDateTime): String = if (at.minute == 0) {
    stringResource(DesignR.string.v3_when_hour_spoken, at.hour)
} else {
    stringResource(DesignR.string.v3_when_clock_spoken, at.hour, at.minute)
}

/** Sekunden eines Eintrags (Atmen samt Stille danach). */
internal val LogLine.seconds: Int get() = (entry.durationMs / MILLIS_PER_SECOND).toInt()

/**
 * Eine Zeile des Logbuchs, auch unter „Logbuch“ in „Meins“ (RN-29, RN-6): die [ListRow] – Name, darunter **eine** Meta-Zeile
 * mit Zeit ([time], sonst nach der Gruppe), Dauer und „danach ruhiger“ bzw. „noch ohne Befinden“ (Entscheid des Eigentümers
 * 2026-12-05: Titel + 1 Meta-Zeile, das Befinden-Wort nicht fett); ohne Kurve vorn (RN-29, RN-6). Passt die Meta nicht in
 * eine Zeile, bricht sie nur an ihren Punkten um. Ein Stopp, alles ausgeschrieben; der Tipp öffnet den Eintrag.
 */
@Composable
internal fun LogLineRow(line: LogLine, zone: ZoneId, onClick: () -> Unit, modifier: Modifier = Modifier, time: Pair<String, String>? = null) {
    val (shown, spokenTime) = time ?: lineTime(line, zone)
    val word = line.entry.feeling?.let { feelingWord(it) }
    val feelingSpoken = word?.let { stringResource(R.string.log_after_spoken, it) } ?: stringResource(R.string.log_no_feeling)
    val feelingShown = word?.let { stringResource(DesignR.string.v3_log_after, it) } ?: stringResource(R.string.log_no_feeling)
    val spoken = listOf(lineTitleSpoken(line), spokenTime, durationSpoken(line.seconds), feelingSpoken).joinToString(", ")
    ListRow(
        title = lineTitle(line),
        onClick = onClick,
        modifier = modifier,
        meta = listOf(shown, durationLabel(line.seconds), feelingShown).joinToString(DOT_SEPARATOR),
        spoken = spoken,
    )
}

/** Summe einer Gruppe: Heute und Gestern nur die Minuten („17 min“), sonst „5 Sitzungen · 38 min“ (RN-29). */
@Composable
internal fun totalsText(period: LogPeriod, totals: LogTotals): String {
    val minutes = stringResource(R.string.logbuch_minutes, totals.minutes.toInt())
    return when (period) {
        LogPeriod.Today, LogPeriod.Yesterday -> minutes
        else -> stringResource(R.string.logbuch_totals, pluralStringResource(R.plurals.logbuch_sessions, totals.sessions, totals.sessions), minutes)
    }
}

/** Dieselbe Summe für TalkBack, ausgeschrieben und ohne „·“ (A11Y-06): „17 Minuten“, „5 Sitzungen, 38 Minuten“. */
@Composable
internal fun totalsSpoken(period: LogPeriod, totals: LogTotals): String {
    val minutes = pluralStringResource(DesignR.plurals.v3_minutes_spoken, totals.minutes.toInt(), totals.minutes.toInt())
    return when (period) {
        LogPeriod.Today, LogPeriod.Yesterday -> minutes
        else -> stringResource(R.string.logbuch_totals_spoken, pluralStringResource(R.plurals.logbuch_sessions, totals.sessions, totals.sessions), minutes)
    }
}

private const val MILLIS_PER_SECOND = 1000L
