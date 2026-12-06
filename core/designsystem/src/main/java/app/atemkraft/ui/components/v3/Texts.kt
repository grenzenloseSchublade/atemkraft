package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.withStyle
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathSide
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.Mechanics
import app.atemkraft.domain.MechanicsHolds
import app.atemkraft.domain.MechanicsPart
import app.atemkraft.domain.MechanicsStep
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RepeatKind
import app.atemkraft.domain.SANSKRIT_SPAN
import app.atemkraft.domain.formatDecimal
import app.atemkraft.domain.minutesRounded
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Dauer wie auf den Tafeln (RN-1, RN-2, RN-13): „10 min“, „ab 3 min“ ([openEnded]: offenes Halten,
 * nur die Untergrenze), „unter 1 min“; eine offene Stille ([stillness] und [openEnded]) „offen“.
 * [seconds] ist die geschätzte Dauer mit der gespeicherten Anpassung – eine Stelle für Raum und
 * Listen, damit beide dasselbe sagen (Was dasteht, ist, was läuft).
 */
@Composable
fun durationLabel(seconds: Int, openEnded: Boolean = false, stillness: Boolean = false): String {
    val minutes = minutesRounded(seconds)
    return when {
        stillness && openEnded -> stringResource(R.string.v3_duration_open)
        openEnded -> stringResource(R.string.v3_duration_from, minutes)
        seconds < SECONDS_PER_MINUTE -> stringResource(R.string.v3_duration_under)
        else -> stringResource(R.string.v3_duration_minutes, minutes)
    }
}

/** Dieselbe Dauer für TalkBack, ausgeschrieben („10 Minuten“, „mindestens 3 Minuten“, A11Y-06). */
@Composable
fun durationSpoken(seconds: Int, openEnded: Boolean = false, stillness: Boolean = false): String {
    val minutes = minutesRounded(seconds)
    return when {
        stillness && openEnded -> stringResource(R.string.v3_duration_open_spoken)
        openEnded -> pluralStringResource(R.plurals.v3_duration_from_spoken, minutes, minutes)
        seconds < SECONDS_PER_MINUTE -> stringResource(R.string.v3_duration_under_spoken)
        else -> pluralStringResource(R.plurals.v3_minutes_spoken, minutes, minutes)
    }
}

/** Das Wort einer Familie („Beruhigen“, „Aktivieren“, „Ausgleichen“, „Atem schulen“), ohne Farbe (Leitplanke 2, Fassung 3.0). */
@Composable
fun familyName(family: BreathingFamily): String = stringResource(
    when (family) {
        BreathingFamily.DOWNREGULATE -> R.string.v3_family_downregulate
        BreathingFamily.UPREGULATE -> R.string.v3_family_upregulate
        BreathingFamily.BALANCE -> R.string.v3_family_balance
        BreathingFamily.FUNCTIONAL -> R.string.v3_family_functional
    },
)

/** Das Wort der Studienlage („gut belegt“, „in Studien geprüft“, „kaum untersucht“), wie in [EvidenceMark]. */
@Composable
fun evidenceWord(level: EvidenceLevel): String = stringResource(evidenceWordRes(level))

private fun evidenceWordRes(level: EvidenceLevel): Int = when (level) {
    EvidenceLevel.WELL_SUPPORTED -> R.string.v3_evidence_well
    EvidenceLevel.STUDIED -> R.string.v3_evidence_studied
    EvidenceLevel.LITTLE_STUDIED -> R.string.v3_evidence_little
}

private const val SECONDS_PER_MINUTE = 60

/**
 * Ein Satz für TalkBack (A11Y-06): Sekunden ausgeschrieben („Einatmen 4 s · Ausatmen 8 s“ → „Einatmen 4
 * Sekunden, Ausatmen 8 Sekunden“), Trennpunkte als Komma. Gilt für die erzeugten Sätze eigener Muster
 * ([app.atemkraft.domain.FreePattern.hint]); andere Sätze bleiben, wie sie sind.
 */
@Composable
fun spokenSentence(text: String): String {
    val resources = LocalResources.current
    return SECONDS.replace(text) { match ->
        val seconds = match.groupValues[1].toInt()
        resources.getQuantityString(R.plurals.v3_seconds_spoken, seconds, seconds)
    }.replace(DOT, ", ")
}

private val SECONDS = Regex("(\\d+)[\\u00A0\\u202F ]s\\b")
private val DOT = Regex("[\\u00A0 ]?·\\s*")

/** Das Befinden nach einer Sitzung als Wort („ruhiger“, „wie vorher“, „wacher“ …): Ende der Übung und „Zuletzt geübt“. */
@Composable
fun feelingWord(feeling: Feeling): String = stringResource(
    when (feeling) {
        Feeling.CALMER -> R.string.v3_feeling_calmer
        Feeling.SAME -> R.string.v3_feeling_same
        Feeling.RESTLESS -> R.string.v3_feeling_restless
        Feeling.MORE_AWAKE -> R.string.v3_feeling_awake
        Feeling.MORE_TIRED -> R.string.v3_feeling_tired
    },
)

/**
 * Wann eine Sitzung war (Tafel „Zuletzt geübt“, RN-3, RN-15), sichtbar und gesprochen: „heute, 07:20“,
 * „gestern, 21:40“, bis sechs Tage zurück der Wochentag („Sonntag, 07:15“), sonst das Datum („29.11.,
 * 07:15“); gesprochen ausgeschrieben („Sonntag, 7 Uhr 15“, „29. November, 7 Uhr“, A11Y-06). [nowMs] und
 * [zone] kommen von außen (Uhr der Seite), damit Tests und Szenen fest stehen.
 */
@Composable
fun practicedWhen(epochMs: Long, nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): Pair<String, String> {
    val at = Instant.ofEpochMilli(epochMs).atZone(zone)
    val days = ChronoUnit.DAYS.between(at.toLocalDate(), Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate())
    val clock = stringResource(R.string.v3_when_clock, at.hour, at.minute)
    val clockSpoken = if (at.minute == 0) {
        stringResource(R.string.v3_when_hour_spoken, at.hour)
    } else {
        stringResource(R.string.v3_when_clock_spoken, at.hour, at.minute)
    }
    val weekday = stringArrayResource(R.array.v3_weekdays)[at.dayOfWeek.value - 1]
    val month = stringArrayResource(R.array.v3_months)[at.monthValue - 1]
    return when {
        days <= 0L -> stringResource(R.string.v3_when_today, clock) to stringResource(R.string.v3_when_today_spoken, clockSpoken)

        days == 1L -> stringResource(R.string.v3_when_yesterday, clock) to stringResource(R.string.v3_when_yesterday_spoken, clockSpoken)

        days < DAYS_AS_WEEKDAY -> stringResource(R.string.v3_when_day, weekday, clock) to stringResource(R.string.v3_when_day_spoken, weekday, clockSpoken)

        else -> stringResource(R.string.v3_when_day, numericDate(at.dayOfMonth, at.monthValue), clock) to
            stringResource(R.string.v3_when_date_spoken, at.dayOfMonth, month, clockSpoken)
    }
}

/** Datum in Ziffern wie auf den Tafeln („29.11.“). */
private fun numericDate(day: Int, month: Int): String = buildString {
    append(day)
    append(DATE_DOT)
    append(month)
    append(DATE_DOT)
}

private const val DATE_DOT = '.'

/** Bis so viele Tage zurück steht der Wochentag statt des Datums („Sonntag“ statt „29.11.“). */
private const val DAYS_AS_WEEKDAY = 7L

/**
 * Die Zeile unter der Mechanik (RN-3, RN-15, RN-17, RN-49), aus derselben angepassten Übung wie Kurve und Plan:
 * „10 s je Atemzug, etwa 6 pro Minute · 10 min“, „Eine Runde: 22 s, ohne Halten · 15 Runden, etwa 6 min“,
 * „Eine Runde: 16 s · 8 Runden, etwa 2 min“, „Eine Runde: 30 Atemzüge, dann leer halten, so lange es angenehm
 * ist · 3 Runden“. Die Dauer folgt derselben Regel wie Raum und Listen (ganze Minuten, [durationLabel]).
 */
@Composable
fun mechanicsLine(mechanics: Mechanics): String {
    val count = mechanicsCount(mechanics)
    val round = mechanics.roundMillis
    val bpm = mechanics.breathsPerMinute
    return when {
        mechanics.perBreath && round != null && bpm != null -> stringResource(
            R.string.v3_mech_line_breath,
            secondsText(round),
            bpm.formatDecimal(),
            durationLabel(mechanics.totalSeconds),
        )

        round != null && mechanics.parts.all { it is MechanicsPart.Timed } -> stringResource(
            if (mechanics.holds == MechanicsHolds.NONE) R.string.v3_mech_line_round_no_hold else R.string.v3_mech_line_round,
            secondsText(round),
            count,
        )

        else -> stringResource(R.string.v3_mech_line_sections, sectionsLine(mechanics), count)
    }
}

/**
 * Die Mechanik als ein Satz für TalkBack (die Kurve ist ein Knoten, A11Y-06): Sekunden und Seiten
 * ausgeschrieben, „Eine Runde, 22 Sekunden: 5 Sekunden links ein, 6 Sekunden rechts aus, … Ohne Halten. 15
 * Runden, etwa 6 Minuten.“; mehrteilige Runden der Reihe nach („30 Atemzüge, etwa 90 Sekunden; dann leer
 * halten, so lange es angenehm ist; dann …“).
 */
@Composable
fun mechanicsSpoken(mechanics: Mechanics): String {
    val round = mechanics.roundMillis
    val description = if (round != null && mechanics.parts.all { it is MechanicsPart.Timed }) {
        val steps = (mechanics.parts.first() as MechanicsPart.Timed).steps
        val list = steps.map { stepSpoken(it) }.reduce { a, b -> stringResource(R.string.v3_mech_spoken_list, a, b) }
        val sentence = if (mechanics.cycles == 2) {
            stringResource(R.string.v3_mech_spoken_two, secondsSpoken(round * mechanics.cycles), list)
        } else {
            stringResource(R.string.v3_mech_spoken_round, secondsSpoken(round), list)
        }
        if (mechanics.holds == MechanicsHolds.NONE) stringResource(R.string.v3_mech_spoken_no_hold, sentence) else sentence
    } else {
        val parts = mechanics.parts.map { part ->
            when (part) {
                is MechanicsPart.Repeated -> stringResource(R.string.v3_mech_spoken_repeated, repeatedText(part), secondsSpoken(part.millis))
                is MechanicsPart.Open -> openText(part)
                is MechanicsPart.Timed -> part.steps.map { stepSpoken(it) }.reduce { a, b -> stringResource(R.string.v3_mech_spoken_list, a, b) }
            }
        }
        stringResource(R.string.v3_mech_spoken_sections, parts.reduce { a, b -> stringResource(R.string.v3_mech_spoken_then, a, b) })
    }
    return stringResource(R.string.v3_mech_spoken_count, description, mechanicsCountSpoken(mechanics))
}

/**
 * Die Phasen einer Runde in einer Zeile (RN-16 unter „Phasen anpassen“), sichtbar und gesprochen: „4 s ein · 7 s
 * halten · 8 s aus“, „5 s ein links · 6 s aus rechts · …“ bzw. „4 Sekunden ein, 7 Sekunden halten, …“. Aus derselben
 * angepassten Übung wie Kurve und Plan; null, wenn die Runde nicht nur aus festen Phasen besteht (Wim Hof).
 */
@Composable
fun mechanicsSteps(mechanics: Mechanics): Pair<String, String>? {
    if (mechanics.parts.any { it !is MechanicsPart.Timed }) return null
    val steps = (mechanics.parts.firstOrNull() as? MechanicsPart.Timed)?.steps?.takeIf { it.isNotEmpty() } ?: return null
    val shown = steps.map { step ->
        val word = phaseWord(step.type)
        sideWord(step.side)?.let { side -> stringResource(R.string.v3_mech_step_side, secondsText(step.millis), word, side) }
            ?: stringResource(R.string.v3_mech_step, secondsText(step.millis), word)
    }.joinToString(DOT_SEPARATOR)
    val spoken = steps.map { stepSpoken(it) }.reduce { a, b -> stringResource(R.string.v3_mech_spoken_list, a, b) }
    return shown to spoken
}

/**
 * Was eine Runde dauert, als Hinweis am Stepper „Runden“ bzw. „Dauer“ (RN-16): „eine Runde: 19 s“ (gesprochen „eine
 * Runde: 19 Sekunden“), mit offenem Halten „eine Runde: 30 Atemzüge, dann Halten offen“. Null bei einem Atemzug je
 * Runde (Resonanz-Atmung: dort zählt die Dauer allein).
 */
@Composable
fun roundHint(mechanics: Mechanics): Pair<String, String>? {
    if (mechanics.perBreath) return null
    val round = mechanics.roundMillis
    if (round != null) {
        return stringResource(R.string.v3_round_hint, stringResource(R.string.v3_mech_seconds, secondsText(round))) to
            stringResource(R.string.v3_round_hint, secondsSpoken(round))
    }
    val repeated = mechanics.parts.firstOrNull { it is MechanicsPart.Repeated } as? MechanicsPart.Repeated ?: return null
    val text = stringResource(R.string.v3_round_hint, stringResource(R.string.v3_round_hint_open, repeatedText(repeated)))
    return text to text
}

/** Runden bzw. Dauer der Zeile: „15 Runden, etwa 6 min“, „3 Runden“ (offenes Halten), „unter 1 min“. */
@Composable
private fun mechanicsCount(mechanics: Mechanics): String {
    val time = when {
        mechanics.openEnded -> null
        mechanics.totalSeconds < SECONDS_PER_MINUTE -> stringResource(R.string.v3_duration_under)
        else -> stringResource(R.string.v3_mech_about, minutesRounded(mechanics.totalSeconds))
    }
    val rounds = (mechanics.rounds ?: mechanics.repeats)?.let { pluralStringResource(R.plurals.v3_mech_rounds, it, it) }
    return when {
        rounds != null && time != null -> stringResource(R.string.v3_mech_count_time, rounds, time)
        rounds != null -> rounds
        else -> time ?: durationLabel(mechanics.totalSeconds, mechanics.openEnded)
    }
}

/** Dasselbe gesprochen: „15 Runden, etwa 6 Minuten“, bei einem Atemzug „etwa 6 Atemzüge pro Minute, 10 Minuten“. */
@Composable
private fun mechanicsCountSpoken(mechanics: Mechanics): String {
    val bpm = mechanics.breathsPerMinute
    if (mechanics.perBreath && bpm != null) {
        return stringResource(R.string.v3_mech_spoken_per_minute, bpm.formatDecimal(), durationSpoken(mechanics.totalSeconds))
    }
    val time = when {
        mechanics.openEnded -> null
        mechanics.totalSeconds < SECONDS_PER_MINUTE -> stringResource(R.string.v3_duration_under_spoken)
        else -> minutesRounded(mechanics.totalSeconds).let { pluralStringResource(R.plurals.v3_mech_about_spoken, it, it) }
    }
    val rounds = (mechanics.rounds ?: mechanics.repeats)?.let { pluralStringResource(R.plurals.v3_mech_rounds, it, it) }
    return when {
        rounds != null && time != null -> stringResource(R.string.v3_mech_count_time, rounds, time)
        rounds != null -> rounds
        else -> time ?: durationSpoken(mechanics.totalSeconds, mechanics.openEnded)
    }
}

/** Was eine mehrteilige Runde ausmacht, für die Zeile: wiederholte Teile, offenes Halten, lockeres Atmen. */
@Composable
private fun sectionsLine(mechanics: Mechanics): String {
    val phrases = mechanics.parts.mapNotNull { part ->
        when (part) {
            is MechanicsPart.Repeated -> repeatedText(part)

            is MechanicsPart.Open -> openText(part)

            is MechanicsPart.Timed -> part.takeIf { t -> t.steps.all { it.type == PhaseType.REST } }
                ?.let { stringResource(R.string.v3_mech_rest_seconds, secondsText(it.millis)) }
        }
    }
    return phrases.reduceOrNull { a, b -> stringResource(R.string.v3_mech_then, a, b) }.orEmpty()
}

/** „30 Atemzüge“ bzw. „30 Stöße“. */
@Composable
internal fun repeatedText(part: MechanicsPart.Repeated): String = pluralStringResource(
    if (part.kind == RepeatKind.STROKES) R.plurals.v3_mech_strokes else R.plurals.v3_mech_breaths,
    part.count,
    part.count,
)

/** Offenes Halten in Worten: „leer halten, so lange es angenehm ist“. */
@Composable
private fun openText(part: MechanicsPart.Open): String = stringResource(if (part.level < HALF) R.string.v3_mech_open_empty else R.string.v3_mech_open_full)

/** Eine Phase gesprochen: „5 Sekunden links ein“, „4 Sekunden voll halten“. */
@Composable
private fun stepSpoken(step: MechanicsStep): String {
    val verb = when {
        step.type == PhaseType.HOLD_FULL && step.level.from >= 1f -> stringResource(R.string.v3_mech_spoken_hold_full)
        step.hold && step.level.from <= 0f -> stringResource(R.string.v3_mech_spoken_hold_empty)
        step.type == PhaseType.REST -> stringResource(R.string.v3_mech_spoken_rest)
        else -> phaseWord(step.type)
    }
    val withSide = sideWord(step.side)?.let { stringResource(R.string.v3_mech_spoken_side, it, verb) } ?: verb
    return stringResource(R.string.v3_mech_spoken_step, secondsSpoken(step.millis), withSide)
}

/** Das kurze Wort einer Phase an der Kurve („ein“, „aus“, „halten“, „noch ein“, „locker“). */
@Composable
internal fun phaseWord(type: PhaseType): String = stringResource(
    when (type) {
        PhaseType.INHALE -> R.string.v3_mech_in
        PhaseType.EXHALE -> R.string.v3_mech_out
        PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY -> R.string.v3_mech_hold
        PhaseType.INHALE_TOP_UP -> R.string.v3_mech_top_up
        PhaseType.REST -> R.string.v3_mech_rest
    },
)

/** Seite einer Phase („links“, „rechts“); null ohne Seite. */
@Composable
internal fun sideWord(side: BreathSide): String? = when (side) {
    BreathSide.LEFT -> stringResource(R.string.v3_mech_left)
    BreathSide.RIGHT -> stringResource(R.string.v3_mech_right)
    BreathSide.NONE -> null
}

/** Sekunden mit Komma, ohne Einheit („4“, „1,5“). */
internal fun secondsText(millis: Long): String = (millis / MILLIS_PER_SECOND).formatDecimal()

/** Sekunden gesprochen: „4 Sekunden“, „1 Sekunde“, „1,5 Sekunden“. */
@Composable
internal fun secondsSpoken(millis: Long): String = if (millis % MILLIS_PER_SECOND.toLong() == 0L) {
    val seconds = (millis / MILLIS_PER_SECOND.toLong()).toInt()
    pluralStringResource(R.plurals.v3_seconds_spoken, seconds, seconds)
} else {
    stringResource(R.string.v3_seconds_decimal_spoken, secondsText(millis))
}

private const val MILLIS_PER_SECOND = 1000.0
private const val HALF = 0.5f

/**
 * Sanskrit kursiv (TEXT-14): die Stellen zwischen Sternchen ([SANSKRIT_SPAN], „*nāḍī śodhana*“) kursiv, ohne die
 * Sternchen; Größe, Gewicht und Farbe bleiben beim umgebenden Text. TalkBack liest den Text ohne Zeichen. Wie
 * `sanskritText` von 2.11, für die neue Oberfläche (Tafel, Begriffe).
 */
fun italicSanskrit(text: String): AnnotatedString {
    if ('*' !in text) return AnnotatedString(text)
    return buildAnnotatedString {
        var last = 0
        SANSKRIT_SPAN.findAll(text).forEach { match ->
            append(text, last, match.range.first)
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(match.groupValues[1]) }
            last = match.range.last + 1
        }
        append(text, last, text.length)
    }
}
