package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.minutesRounded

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

/** Das Wort einer Familie („Beruhigen“, „Aktivieren“, „Ausgleichen“, „Atem schulen“), ohne Farbe (E-2 offen). */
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
