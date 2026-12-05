package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.ReminderSettings
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.breathRhythm
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BandHeader
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberAssistiveTool
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import java.time.DayOfWeek

// Abschnitte der Einstellungen (RN-11): je Band ein Substantiv als Kopf und die Frage der Person darunter (DECISIONS 2026-11-27
// „Einstellungen nach der Frage der Person“; UX-Prüfung 2026-12-02, Befund 15: drei Ebenen in einer Schrift fanden keine
// Gliederung). Zwischenköpfe sind `SectionLabel`. Jeder Schalter schreibt genau einen Schlüssel von 2.11 bzw. der neuen Oberfläche
// (Tabelle in docs/spec/v3-einstellungen.md). Keine Atemfigur außer der kleinen Vorschau in „Atemfigur“ (KOMP-04).

/**
 * Alle Abschnitte untereinander: Atemfigur, Führung, „Ton und Welle“, Stimmen, Erinnerung (weiter oben, vorher im letzten Band),
 * Anzeige beim Atmen, Stille, Jede Übung, Logbuch und Befinden, Daten. [onTone] öffnet „Ton und Welle“, [onClear] die Nachfrage „Logbuch leeren?“; [cleared]
 * zeigt „Logbuch geleert.“ (eine Ansage) unter „Was bleibt bei dir?“. [afterClear] ist das Fokus-Ziel, wenn die Zeile
 * „Logbuch leeren …“ mit dem Leeren geht („Über Atemkraft“), [afterReset] das nach „Verstanden“ (die Atemfigur).
 */
@Composable
internal fun ColumnScope.EinstellungenSections(
    state: EinstellungenUiState,
    actions: EinstellungenActions,
    version: String,
    onTone: () -> Unit,
    onClear: () -> Unit,
    cleared: Boolean,
    afterClear: FocusMove,
    afterReset: FocusMove,
) {
    FormBand(state, actions, Modifier.focusMoveTarget(afterReset))
    GuideBand(state, actions)
    val spoken = stringResource(R.string.einst_tone_row_spoken, toneMeta(state))
    BandRow(
        title = stringResource(R.string.einst_tone_row),
        meta = toneMeta(state),
        onClick = onTone,
        modifier = Modifier.semantics { contentDescription = spoken },
    )
    BandRow(
        title = stringResource(R.string.einst_voices),
        meta = state.voiceName ?: stringResource(R.string.einst_voices_device),
        onClick = actions.onVoices,
    )
    val reminderSpoken = reminderSpoken(state.reminder)
    BandRow(
        title = stringResource(R.string.einst_reminder),
        meta = reminderMeta(state.reminder),
        onClick = actions.onReminder,
        modifier = Modifier.semantics { contentDescription = reminderSpoken },
    )
    SeenBand(state, actions)
    StillnessBand(state, actions)
    EachBand(state, actions)
    LogBand(state, actions)
    KeepBand(state, actions, version, onClear, cleared, afterClear)
}

/**
 * „Atemfigur“ mit der Frage „Wie sieht die Form aus?“ darunter (RN-11), die kleine Vorschau der gewählten Figur, die im Takt
 * der Resonanz-Atmung atmet, und die Wahl (gesprochen mit dem Namen des Kopfs als Gruppe).
 */
@Composable
private fun FormBand(state: EinstellungenUiState, actions: EinstellungenActions, modifier: Modifier = Modifier) {
    Band(modifier) {
        val title = stringResource(R.string.einst_form_title)
        QuestionHeader(title, R.string.einst_form_question)
        Hint(R.string.einst_form_hint)
        val rhythm = remember { BuiltInExercises.all.firstOrNull { it.id == PREVIEW_EXERCISE }?.breathRhythm() }
        if (rhythm != null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val loop = rememberBreathLoop(rhythm)
                BreathForm(state.form, { loop.value }, size = BreathFormSize.SMALL, rhythm = rhythm)
            }
        }
        val names = mapOf(
            BreathFormStyle.EMBER_WAVE to stringResource(R.string.einst_form_ember),
            BreathFormStyle.LIGHT_PEBBLE to stringResource(R.string.einst_form_pebble),
            BreathFormStyle.CURVE_PEN to stringResource(R.string.einst_form_curve),
            BreathFormStyle.EMBER_BALL to stringResource(R.string.einst_form_ball),
        )
        ChoiceRow(BreathFormStyle.entries, state.form, actions.onForm, label = { names.getValue(it) }, groupName = title)
        Text(stringResource(R.string.einst_form_standard), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
    }
}

/**
 * „Führung“ („Wie führt sie dich?“): Beim Atmen dunkel, dann unter dem Zwischenkopf „Führen mit“ Vibration, Ton, Stimme. Ohne deutsche Sprachausgabe
 * bleibt „Stimme“ wählbar, darunter steht der Satz RN-42 (Welle und Ton führen weiter). Läuft ein Werkzeug der Bedienhilfe,
 * sagt ein Satz unter „Beim Atmen dunkel“, dass es dann nicht dunkel wird (sonst wirkte der Schalter kaputt, Befund 4).
 */
@Composable
private fun GuideBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    val assistive = rememberAssistiveTool()
    Band {
        QuestionHeader(stringResource(R.string.einst_guide_head), R.string.einst_guide_title)
        SwitchRow(
            title = stringResource(R.string.einst_dark),
            meta = stringResource(R.string.einst_dark_meta),
            checked = state.dark,
            onCheckedChange = actions.onDark,
        )
        if (state.dark && !state.darkWorks) Hint(R.string.einst_dark_none)
        if (state.dark && assistive) Hint(R.string.einst_dark_assist)
        SectionLabel(stringResource(R.string.einst_lead_title), Modifier.padding(top = AtemDimens.GapSmall))
        if (state.hasVibrator) {
            SwitchRow(
                title = stringResource(R.string.einst_lead_vibration),
                meta = stringResource(if (state.cues.hapticWave && state.waveSupported) R.string.einst_lead_vibration_wave else R.string.einst_lead_vibration_pulse),
                checked = state.cues.haptics,
                onCheckedChange = actions.onHaptics,
            )
        }
        SwitchRow(
            title = stringResource(R.string.einst_lead_tone),
            meta = soundModeName(state.cues.soundMode),
            checked = state.cues.soundMode != SoundMode.OFF,
            onCheckedChange = actions.onTone,
        )
        SwitchRow(
            title = stringResource(R.string.einst_lead_voice),
            meta = stringResource(R.string.einst_lead_voice_meta),
            checked = state.cues.speakPhases,
            onCheckedChange = actions.onVoice,
        )
        if (!state.speechAvailable) Hint(R.string.einst_lead_voice_none)
    }
}

/**
 * „Anzeige beim Atmen“ („Was siehst du beim Atmen?“): Knöpfe ausblenden, Sekunden, was als Nächstes kommt, Ring, Nachklang – einzeln wie
 * 2.11 (Zusammenlegen zu „Zahlen beim Atmen“ ist E-5/F4 und offen); darunter, dass „Wo bin ich?“ es auch ohne Zahlen sagt.
 */
@Composable
private fun SeenBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    val assistive = rememberAssistiveTool()
    Band {
        QuestionHeader(stringResource(R.string.einst_seen_head), R.string.einst_seen_title)
        SwitchRow(
            title = stringResource(R.string.einst_stillness_calm),
            meta = stringResource(R.string.einst_seen_calm_meta),
            checked = state.display.autoCalm,
            onCheckedChange = actions.onAutoCalm,
        )
        if (state.display.autoCalm && assistive) Hint(R.string.einst_calm_assist)
        SwitchRow(
            title = stringResource(R.string.einst_seconds),
            meta = stringResource(R.string.einst_seconds_meta),
            checked = state.display.showSeconds,
            onCheckedChange = actions.onShowSeconds,
        )
        SwitchRow(
            title = stringResource(R.string.einst_next),
            meta = stringResource(R.string.einst_next_meta),
            checked = state.display.showNextPhase,
            onCheckedChange = actions.onShowNext,
        )
        SwitchRow(
            title = stringResource(R.string.einst_seen_progress),
            meta = stringResource(R.string.einst_seen_progress_meta),
            checked = state.display.showProgress,
            onCheckedChange = actions.onShowProgress,
        )
        SwitchRow(
            title = stringResource(R.string.einst_afterglow),
            meta = stringResource(R.string.einst_afterglow_meta),
            checked = state.display.afterglow,
            onCheckedChange = actions.onAfterglow,
        )
        Hint(R.string.einst_where)
    }
}

/**
 * „Stille“ („Was siehst du in der Stille?“): Knöpfe ausblenden (Ruhe-Ansicht), den Fortschritt (eine Linie unter der Form) und die Zeit zeigen, wie der
 * Meditations-Tab von 2.11 – eigene
 * Schlüssel (`med_*`), deshalb eigene Schalter neben denen beim Atmen (`session_*`). Der Satz nennt die Stille, damit die
 * gleichnamigen Schalter auch ohne Überschrift unterscheidbar sind (A11Y-06); das Zusammenlegen wie RN-11 ist E-5/F4.
 */
@Composable
private fun StillnessBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    val assistive = rememberAssistiveTool()
    Band {
        QuestionHeader(stringResource(R.string.einst_stillness_title), R.string.einst_stillness_question)
        SwitchRow(
            title = stringResource(R.string.einst_stillness_calm),
            meta = stringResource(R.string.einst_stillness_calm_meta),
            checked = state.stillness.autoCalm,
            onCheckedChange = actions.onStillnessCalm,
        )
        if (state.stillness.autoCalm && assistive) Hint(R.string.einst_calm_assist)
        SwitchRow(
            title = stringResource(R.string.einst_stillness_ring),
            meta = stringResource(R.string.einst_stillness_ring_meta),
            checked = state.stillness.showProgress,
            onCheckedChange = actions.onStillnessRing,
        )
        SwitchRow(
            title = stringResource(R.string.einst_stillness_time),
            meta = stringResource(R.string.einst_stillness_time_meta),
            checked = state.stillness.showTime,
            onCheckedChange = actions.onStillnessTime,
        )
    }
}

/** „Jede Übung“ („Was gilt für jede Übung?“): „Danach in die Stille“ als Vorgabe und der Sicherheitshinweis jedes Mal. */
@Composable
private fun EachBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    Band {
        QuestionHeader(stringResource(R.string.einst_each_head), R.string.einst_each_title)
        SwitchRow(
            title = stringResource(R.string.einst_silence_after),
            meta = stringResource(R.string.einst_silence_after_meta),
            checked = state.display.silenceAfter,
            onCheckedChange = actions.onSilenceAfter,
        )
        SwitchRow(
            title = stringResource(R.string.einst_safety),
            meta = stringResource(R.string.einst_safety_meta),
            checked = state.showSafety,
            onCheckedChange = actions.onShowSafety,
        )
    }
}

/** „Logbuch und Befinden“: nach dem Befinden fragen und „Serie zeigen“ (ab Werk aus, E-3 offen). */
@Composable
private fun LogBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    Band {
        BandHeader(stringResource(R.string.einst_log_title))
        SwitchRow(
            title = stringResource(R.string.einst_feeling),
            meta = stringResource(R.string.einst_feeling_meta),
            checked = state.askFeeling,
            onCheckedChange = actions.onAskFeeling,
        )
        SwitchRow(
            title = stringResource(R.string.einst_streak),
            meta = stringResource(R.string.einst_streak_meta),
            checked = state.showStreak,
            onCheckedChange = actions.onShowStreak,
        )
    }
}

/**
 * „Daten“ („Was bleibt bei dir?“): Sicherung als Datei, „Logbuch leeren …“ (nur mit Einträgen; fragt erst nach, zerstörend
 * zuletzt vor „Über“, MUSTER-05) und „Über Atemkraft“ mit der Version. Nach dem Leeren steht „Logbuch geleert.“ als
 * Ansage unter dem Kopf; der Fokus geht an „Über Atemkraft“ ([afterClear]).
 */
@Composable
private fun ColumnScope.KeepBand(state: EinstellungenUiState, actions: EinstellungenActions, version: String, onClear: () -> Unit, cleared: Boolean, afterClear: FocusMove) {
    Band {
        QuestionHeader(stringResource(R.string.einst_keep_head), R.string.einst_keep_title)
        if (cleared) {
            Text(
                stringResource(R.string.einst_cleared),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
    BandRow(title = stringResource(R.string.einst_backup), meta = stringResource(R.string.einst_backup_meta), onClick = actions.onBackup)
    if (state.logCount > 0) {
        BandRow(
            title = stringResource(R.string.einst_clear),
            meta = stringResource(R.string.einst_clear_meta),
            onClick = onClear,
            trailing = AtemIcons.Delete,
        )
    }
    BandRow(
        title = stringResource(R.string.einst_about),
        meta = version,
        onClick = actions.onAbout,
        modifier = Modifier.focusMoveTarget(afterClear),
    )
}

/** „aus“, „08:00 · jeden Tag“ oder „08:00 · Mo, Mi, Fr“ (Tafel RN-11 „Erinnerung: aus“). */
@Composable
private fun reminderMeta(reminder: ReminderSettings): String {
    if (!reminder.enabled) return stringResource(R.string.einst_reminder_off)
    val time = timeText(reminder.minuteOfDay)
    if (reminder.days.size == DayOfWeek.entries.size) return stringResource(R.string.einst_reminder_daily, time)
    val short = stringArrayResource(R.array.erinnerung_days_short)
    return stringResource(R.string.einst_reminder_days, time, reminder.days.sorted().joinToString(", ") { short[it.value - 1] })
}

/** Gesprochen: „Erinnerung: 8:00 Uhr, Montag, Mittwoch, Freitag“ – ganze Tagesnamen, Zeit mit „Uhr“, kein „·“ (A11Y-06). */
@Composable
private fun reminderSpoken(reminder: ReminderSettings): String {
    if (!reminder.enabled) return stringResource(R.string.einst_reminder_spoken, stringResource(R.string.einst_reminder_off))
    val time = timeSpoken(reminder.minuteOfDay)
    if (reminder.days.size == DayOfWeek.entries.size) return stringResource(R.string.einst_reminder_spoken_daily, time)
    val long = stringArrayResource(R.array.erinnerung_days_long)
    return stringResource(R.string.einst_reminder_spoken_days, time, reminder.days.sorted().joinToString(", ") { long[it.value - 1] })
}

/**
 * Kopf eines Bands der Einstellungen: [title] als Substantiv (Überschrift, `titleMedium`), darunter die Frage der Person [question]
 * leise (`bodyMedium`, [AtemColors.Text2]) – so trägt jede Ebene ein eigenes Merkmal (Kopf, Frage, Zwischenkopf, Zeile).
 */
@Composable
private fun QuestionHeader(title: String, question: Int) {
    BandHeader(title)
    Text(stringResource(question), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}

@Composable
private fun Hint(text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}

/** Takt der Vorschau: Resonanz-Atmung, 4 s ein, 6 s aus (RN-NOTIZEN, wie die Tafeln). */
private const val PREVIEW_EXERCISE = "resonanz"
