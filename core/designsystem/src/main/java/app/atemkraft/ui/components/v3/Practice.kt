package app.atemkraft.ui.components.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.tabularFigures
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

/**
 * Zeile im Logbuch (RN-29, Tafel `.lb-e`), auch „Zuletzt geübt“ in „Meins“: oben [title] und rechts die
 * Dauer ([duration]; ab Schrift 1,5 vorn in der zweiten Zeile, damit der Name ganz bleibt), darunter [time] und – wenn es eins gibt – das Befinden „danach <b>ruhiger</b>“
 * ([feeling], das Wort hervorgehoben) oder ein Hinweis ([note], etwa „noch ohne Befinden“). Optional
 * vorn [leading] (die graue [RhythmLine] der Übung, die flache [StillnessLine]); ab Schrift 1,5 entfällt
 * es wie in [BandRow], damit der Name ganz bleibt. Die zweite Zeile bricht nur an ihren Punkten um.
 *
 * Ein Fokus-Stopp: die ganze Zeile (mindestens [AtemDimens.BandRowHeight], `Role.Button`) öffnet den
 * Eintrag ([onClick]) und heißt [spoken] („Resonanz-Atmung, danach Stille, heute 21:41, 15 Minuten“) –
 * der Aufrufer schreibt Dauer und Uhrzeit aus (A11Y-06).
 */
@Composable
fun LogRow(
    title: String,
    duration: String,
    time: String,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    feeling: String? = null,
    note: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    val titleLine = rememberLineHeight(titleStyle)
    // Das Wort hebt sich ab wie in den Tafeln (`em`: fett, Textfarbe); das Gewicht kommt aus der Skala.
    val emphasis = SpanStyle(fontWeight = MaterialTheme.typography.labelMedium.fontWeight, color = AtemColors.Text)
    val after = feeling?.let { word ->
        val text = stringResource(R.string.v3_log_after, word)
        val at = text.lastIndexOf(word)
        buildAnnotatedString {
            append(text, 0, at)
            withStyle(emphasis) { append(word) }
            append(text, at + word.length, text.length)
        }
    }
    // Ab Schrift 1,5 gehört die Titelzeile dem Namen ganz: Die Dauer rückt dann vorn in die zweite Zeile.
    val large = LocalDensity.current.fontScale >= LEADING_MAX_FONT_SCALE
    val parts = listOfNotNull(AnnotatedString(duration).takeIf { large }, AnnotatedString(time), after ?: note?.let(::AnnotatedString))
    Box(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = spoken }
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.Top) {
            if (leading != null && !large) {
                Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { leading() }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
                    horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(title, style = titleStyle, color = AtemColors.Text, modifier = Modifier.weight(1f).testTag(BAND_TITLE_TAG))
                    if (!large) {
                        Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) {
                            Text(duration, style = MaterialTheme.typography.bodyMedium.tabularFigures(), color = AtemColors.Text2)
                        }
                    }
                }
                DotParts(parts, style = MaterialTheme.typography.bodyMedium.copy(color = AtemColors.Text3))
            }
        }
    }
}

/**
 * Zeile eines eigenen Musters in „Meins“ (RN-6 `.mn-eigen`, Abschnitt „Eigene Muster“): vorn die graue
 * [RhythmLine] des Musters ([rhythm]; ab Schrift 1,5 entfällt sie wie in der [ExerciseRow]), Name `titleMedium`,
 * darunter [meta] („langes Ausatmen · 15 min“, [AtemColors.Text2], bricht nur an ihren Punkten um und läuft
 * unter ✎ durch bis zur Inhaltskante). Am Ende ✎ als [AtemIconButton] – die Aktion der Titelzeile, Glyph bündig
 * und mittig auf der ersten Titelzeile (Tags für das Gate `ANATOMIE`).
 *
 * Zwei Ziele, zwei Fokus-Stopps: Die ganze Zeile (mindestens [AtemDimens.BandRowHeight], `Role.Button`) öffnet die
 * Tafel des Musters ([onOpen]) und heißt [spoken] („Abendwelle: Tafel öffnen. Langes Ausatmen, 15 Minuten“); ✎
 * öffnet den Editor ([onEdit], „Abendwelle im Editor bearbeiten“). Keine Atemfigur (KOMP-04).
 */
@Composable
fun PatternRow(
    title: String,
    meta: String,
    spoken: String,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    rhythm: BreathRhythm? = null,
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    val titleLine = rememberLineHeight(titleStyle)
    val shownRhythm = rhythm?.takeIf { LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE }
    Box(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = spoken }
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.Top) {
            if (shownRhythm != null) {
                Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { RhythmLine(shownRhythm) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
                    horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(title, style = titleStyle, color = AtemColors.Text, modifier = Modifier.weight(1f).testTag(BAND_TITLE_TAG))
                    Row(Modifier.aroundFirstLine(titleLine).testTag(BAND_ACTIONS_TAG), verticalAlignment = Alignment.CenterVertically) {
                        AtemIconButton(AtemIcons.Edit, contentDescription = stringResource(R.string.v3_pattern_edit, title), onClick = onEdit, tint = AtemColors.Text)
                    }
                }
                FullWidthDotText(meta, style = MaterialTheme.typography.bodyMedium.copy(color = AtemColors.Text2))
            }
        }
    }
}

/**
 * Wie [DotText], aber über die volle Breite: Die Meta einer Zeile mit Aktion läuft unter ✎ durch bis zur
 * Inhaltskante, auch wenn sie an ihren Punkten in mehrere Zeilen geteilt ist (STYLEGUIDE §4.5, `ANATOMIE`).
 */
@Composable
private fun FullWidthDotText(text: String, style: TextStyle) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        Text(dotLines(text, style, constraints.maxWidth, measurer), style = style, modifier = Modifier.fillMaxWidth())
    }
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

/**
 * Teile mit Trennpunkten wie [DotText], aber mit Hervorhebungen im Text: in einer Zeile, wenn sie passen,
 * sonst jeder Teil auf eigener Zeile, ohne Punkt.
 */
@Composable
private fun DotParts(parts: List<AnnotatedString>, style: TextStyle) {
    val measurer = rememberTextMeasurer()
    val joined = remember(parts) {
        buildAnnotatedString {
            parts.forEachIndexed { i, part ->
                if (i > 0) append(DOT_SEPARATOR)
                append(part)
            }
        }
    }
    BoxWithConstraints {
        val oneLine = remember(joined, style, measurer) { measurer.measure(joined, style, softWrap = false, maxLines = 1).size.width }
        val text = if (oneLine <= constraints.maxWidth) {
            joined
        } else {
            buildAnnotatedString {
                parts.forEachIndexed { i, part ->
                    if (i > 0) append('\n')
                    append(part)
                }
            }
        }
        Text(text, style = style)
    }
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
