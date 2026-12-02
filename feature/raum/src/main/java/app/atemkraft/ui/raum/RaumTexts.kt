package app.atemkraft.ui.raum

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.Daypart
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.formatDecimal
import app.atemkraft.domain.minutesRounded
import app.atemkraft.feature.raum.R

/** Gruß zur Tageszeit, die Überschrift des Raums (RN-1). */
@Composable
internal fun greeting(daypart: Daypart): String = stringResource(
    when (daypart) {
        Daypart.MORNING -> R.string.raum_greeting_morning
        Daypart.DAY -> R.string.raum_greeting_day
        Daypart.EVENING -> R.string.raum_greeting_evening
        Daypart.NIGHT -> R.string.raum_greeting_night
    },
)

/** Name zum Zeigen: die Übung, sonst „Stille“. */
@Composable
internal fun optionName(option: StartOption): String = if (option.exercise == null) stringResource(R.string.raum_silence) else option.name

/** Dauer wie auf den Tafeln: „10 min“, „ab 3 min“ (offenes Halten), „unter 1 min“, Stille ∞ „offen“. */
@Composable
internal fun durationLabel(option: StartOption): String {
    val minutes = minutesRounded(option.seconds)
    return when {
        option.exercise == null && option.openEnded -> stringResource(R.string.raum_open)
        option.openEnded -> stringResource(R.string.raum_minutes_from, minutes)
        option.seconds < SECONDS_PER_MINUTE -> stringResource(R.string.raum_under_minute)
        else -> stringResource(R.string.raum_minutes, minutes)
    }
}

/** Dieselbe Dauer für TalkBack, ausgeschrieben („10 Minuten“). */
@Composable
internal fun durationSpoken(option: StartOption): String {
    val minutes = minutesRounded(option.seconds)
    return when {
        option.exercise == null && option.openEnded -> stringResource(R.string.raum_open_spoken)
        option.openEnded -> pluralStringResource(R.plurals.raum_minutes_from_spoken, minutes, minutes)
        option.seconds < SECONDS_PER_MINUTE -> stringResource(R.string.raum_under_minute_spoken)
        else -> pluralStringResource(R.plurals.raum_minutes_spoken, minutes, minutes)
    }
}

/** Zeile unter der Form: „Resonanz-Atmung · 10 min · danach Stille“. */
@Composable
internal fun optionLine(option: StartOption): String = if (option.silenceMinutes > 0) {
    stringResource(R.string.raum_line_silence, optionName(option), durationLabel(option))
} else {
    stringResource(R.string.raum_line, optionName(option), durationLabel(option))
}

/** Name der Form als Knopf: „Resonanz-Atmung beginnen, 10 Minuten, danach Stille“. */
@Composable
internal fun beginSpoken(option: StartOption): String = if (option.silenceMinutes > 0) {
    stringResource(R.string.raum_form_begin_silence, optionName(option), durationSpoken(option))
} else {
    stringResource(R.string.raum_form_begin, optionName(option), durationSpoken(option))
}

/**
 * Der Takt in Worten für die Bänder (RN-2: „4 s ein, 6 s aus“): ein Atemzug aus den echten Werten,
 * gleiche Phasen nacheinander zusammengefasst. Stille: Gong und Anleitung ihrer Wahl.
 */
@Composable
internal fun optionSummary(option: StartOption): String? {
    option.stillness?.let { return stillnessSummary(it) }
    val rhythm = option.rhythm ?: return null
    return rhythmWords(rhythm)
}

/**
 * Derselbe Takt zum Sprechen (A11Y-06): „4 Sekunden ein, 6 Sekunden aus“; Stille: „Gong alle 10
 * Minuten · mit Stimme“ ausgeschrieben.
 */
@Composable
internal fun optionSummarySpoken(option: StartOption): String? {
    option.stillness?.let { return stillnessSummary(it, spoken = true) }
    val rhythm = option.rhythm ?: return null
    return rhythm.steps.map { step ->
        val value = (step.millis / MILLIS_PER_SECOND).formatDecimal()
        val word = stepWord(step.type)
        if (step.millis == MILLIS_PER_SECOND.toLong()) {
            stringResource(R.string.raum_step_spoken_one, word)
        } else {
            stringResource(R.string.raum_step_spoken, value, word)
        }
    }.joinToString(", ")
}

@Composable
private fun stepWord(type: PhaseType): String = stringResource(
    when (type) {
        PhaseType.INHALE -> R.string.raum_step_in
        PhaseType.EXHALE -> R.string.raum_step_out
        PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY -> R.string.raum_step_hold
        PhaseType.INHALE_TOP_UP -> R.string.raum_step_top_up
        PhaseType.REST -> R.string.raum_step_rest
    },
)

@Composable
private fun rhythmWords(rhythm: BreathRhythm): String = rhythm.steps.map { step ->
    val word = stepWord(step.type)
    stringResource(R.string.raum_step, (step.millis / MILLIS_PER_SECOND).formatDecimal(), word)
}.joinToString(", ")

@Composable
private fun stillnessSummary(config: MeditationConfig, spoken: Boolean = false): String {
    val parts = listOfNotNull(
        config.gongEveryMin?.takeIf { it > 0 }?.let { min ->
            if (spoken) pluralStringResource(R.plurals.raum_silence_gong_spoken, min, min) else stringResource(R.string.raum_silence_gong, min)
        },
        when {
            config.speech && config.bodyScan -> stringResource(R.string.raum_silence_body_scan)
            config.speech -> stringResource(R.string.raum_silence_voice)
            else -> stringResource(R.string.raum_silence_plain)
        },
    )
    return parts.joinToString(" · ")
}

private const val SECONDS_PER_MINUTE = 60
private const val MILLIS_PER_SECOND = 1000.0
