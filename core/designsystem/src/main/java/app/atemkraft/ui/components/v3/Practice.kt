package app.atemkraft.ui.components.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextDecoration
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import java.time.LocalDate

/**
 * Wochenpunkte in „Meins“ (RN-6 „Letzte sieben Tage“, Tafel `.mn-woche`): eine Spalte je Tag ab [firstDay],
 * je Sitzung ein schlichter Punkt ([AtemDimens.WeekDot], [AtemColors.Text2]; mehrere übereinander, von
 * unten, höchstens drei), ein Tag ohne Übung ein kurzer Strich in [AtemColors.Line] – keine Atemfigur,
 * kein Kiesel, kein Glanz (KOMP-04 v3). Darunter der Tag als Wort („Mi“); [today] fett und unterstrichen
 * in [AtemColors.Text]. [sessions] nennt die Sitzungen je Tag, ältester zuerst (`recentDays` aus
 * `:core:data`). Keine Wertung: kein Ziel, keine Farbe nach Menge (Leitplanke 8).
 *
 * Für TalkBack ist die Reihe **ein** Knoten mit den Zahlen in Worten: „Mittwoch: einmal, Donnerstag:
 * zweimal, Freitag: nichts, …, heute, Dienstag: zweimal“ (A11Y-06).
 */
@Composable
fun WeekDots(
    sessions: List<Int>,
    firstDay: LocalDate,
    today: LocalDate,
    modifier: Modifier = Modifier,
) {
    val short = stringArrayResource(R.array.v3_weekdays_short)
    val long = stringArrayResource(R.array.v3_weekdays)
    val days = sessions.indices.map { firstDay.plusDays(it.toLong()) }
    val spoken = days.mapIndexed { i, day ->
        val name = long[day.dayOfWeek.value - 1]
        val times = timesWord(sessions[i])
        if (day == today) stringResource(R.string.v3_week_today_spoken, name, times) else stringResource(R.string.v3_week_day_spoken, name, times)
    }.joinToString(", ")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = spoken }, // Abweichung A11Y-02: eine Woche ist ein Knoten mit den Zahlen in Worten statt sieben Kürzeln
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        days.forEachIndexed { i, day ->
            val isToday = day == today
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
            ) {
                Column(
                    modifier = Modifier.height(AtemDimens.WeekMarksHeight),
                    verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight, Alignment.Bottom),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val count = sessions[i].coerceAtMost(WEEK_DOTS_MAX)
                    if (count == 0) {
                        WeekDash(Modifier.padding(bottom = AtemDimens.WeekDashLift)) // Abweichung LAYOUT-09: Strich auf Höhe der Punktmitte
                    } else {
                        repeat(count) { WeekDot() }
                    }
                }
                Text(
                    text = short[day.dayOfWeek.value - 1],
                    style = if (isToday) MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline) else MaterialTheme.typography.bodyMedium,
                    color = if (isToday) AtemColors.Text else AtemColors.Text3,
                )
            }
        }
    }
}

/**
 * Eine frühere Woche unter „Vier Wochen“ (RN-6, Tafel `.mn-wz`): vorn „vom 18. Nov.“, dann je Tag ein
 * Punkt (geübt) oder ein Strich (nicht geübt), ältester zuerst ([practiced]). Ein Knoten für TalkBack:
 * „Woche vom 18. November: an vier Tagen geübt“.
 */
@Composable
fun EarlierWeekDots(
    start: LocalDate,
    practiced: List<Boolean>,
    modifier: Modifier = Modifier,
) {
    val month = stringArrayResource(R.array.v3_months)[start.monthValue - 1]
    val monthShort = stringArrayResource(R.array.v3_months_short)[start.monthValue - 1]
    val spoken = stringResource(R.string.v3_week_from_spoken, start.dayOfMonth, month, onDaysWord(practiced.count { it }))
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.WeekRowHeight)
            .clearAndSetSemantics { contentDescription = spoken }, // Abweichung A11Y-02: eine Woche ist ein Knoten („an vier Tagen geübt“)
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.v3_week_from, start.dayOfMonth, monthShort),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text3,
            modifier = Modifier.widthIn(min = AtemDimens.WeekLabelWidth),
        )
        practiced.forEach { done ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (done) WeekDot() else WeekDash()
            }
        }
    }
}

/**
 * Bilanz unter den Wochenpunkten (RN-6), sichtbar und gesprochen: „An sechs Tagen, zusammen 65 min.“ bzw.
 * „…, zusammen 65 Minuten.“. Nur mit mindestens einem Tag; ohne Sitzung steht dort ein Satz der Seite.
 */
@Composable
fun weekSummary(activeDays: Int, minutes: Long): Pair<String, String> {
    val days = onDaysWord(activeDays).replaceFirstChar { it.uppercase() }
    val count = minutes.toInt()
    return stringResource(R.string.v3_week_summary, days, count) to pluralStringResource(R.plurals.v3_week_summary_spoken, count, days, count)
}

/** Ein Punkt der Wochenpunkte (Tafel `.rn-pkt`). */
@Composable
private fun WeekDot() {
    Box(Modifier.size(AtemDimens.WeekDot).background(AtemColors.Text2, CircleShape))
}

/** Ein Tag ohne Übung (Tafel `.rn-pkt-0`): kurzer Strich in Linienfarbe. */
@Composable
private fun WeekDash(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(AtemDimens.WeekDashWidth, AtemDimens.WeekDashHeight)
            .background(AtemColors.Line, CircleShape),
    )
}

/** „einmal“, „zweimal“ … „zwölfmal“, darüber „13-mal“; 0 = „nichts“ (RN-6 „Freitag: nichts“). */
@Composable
private fun timesWord(count: Int): String {
    val words = stringArrayResource(R.array.v3_times)
    return words.getOrNull(count) ?: stringResource(R.string.v3_times_many, count)
}

/** „an keinem Tag“, „an einem Tag“, „an zwei Tagen“ … „an sieben Tagen“. */
@Composable
private fun onDaysWord(days: Int): String {
    val words = stringArrayResource(R.array.v3_on_days)
    return words[days.coerceIn(0, words.lastIndex)]
}

/** Mehr Punkte passen nicht über einen Tag (Tafel `.mn-marken` 34 px); die Zahl nennt TalkBack trotzdem genau. */
private const val WEEK_DOTS_MAX = 3
