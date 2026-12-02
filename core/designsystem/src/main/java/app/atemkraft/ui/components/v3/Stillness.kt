package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.MeditationConfig

/**
 * Die Wahl einer Stille in einer Zeile (RN-23 Band „Klang & Stimme“, RN-44 Band „Stille“): Gong
 * („Gong alle 10 min“, „Gong Anfang & Ende“, „ohne Gong“), Anleitung („Body-Scan mit Stimme“,
 * „kurze Sätze mit Stimme“, „ohne Stimme“) und, wenn gewählt, „vorher 3 min atmen“. Eine Stelle für
 * Raum und Stille, damit beide dasselbe sagen. Mit [spoken] stehen die Minuten ausgeschrieben
 * (A11Y-06). Ob eine Stimme da ist, entscheidet der Aufrufer ([MeditationConfig.speech]).
 */
@Composable
fun stillnessSummary(config: MeditationConfig, spoken: Boolean = false): String {
    val interval = config.gongEveryMin?.takeIf { it > 0 }
    val gong = when {
        interval != null && spoken -> pluralStringResource(R.plurals.v3_still_gong_every_spoken, interval, interval)
        interval != null -> stringResource(R.string.v3_still_gong_every, interval)
        config.startEndGong -> stringResource(R.string.v3_still_gong_ends)
        else -> stringResource(R.string.v3_still_gong_none)
    }
    val guide = stringResource(
        when {
            !config.speech -> R.string.v3_still_no_voice
            config.bodyScan -> R.string.v3_still_body_scan
            else -> R.string.v3_still_sentences
        },
    )
    val before = config.breathBeforeMinutes.takeIf { it > 0 }?.let { m ->
        if (spoken) pluralStringResource(R.plurals.v3_still_before_spoken, m, m) else stringResource(R.string.v3_still_before, m)
    }
    return listOfNotNull(gong, guide, before).joinToString(DOT_SEPARATOR)
}
