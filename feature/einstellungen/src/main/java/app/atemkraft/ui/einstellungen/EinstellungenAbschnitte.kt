package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.ReminderSettings
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.breathRhythm
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.LeadActions
import app.atemkraft.ui.components.v3.LeadControls
import app.atemkraft.ui.components.v3.LeadState
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.ListenButton
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.components.v3.TileChoice
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberAssistiveTool
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import java.time.DayOfWeek

// Abschnitte der Einstellungen (RN-11). Entscheid des Eigentümers 2026-12-05 („Einstellungen ≤ 5 Gruppen à ≤ 4 Zeilen, Rest auf
// Unterseiten, kein „an/aus“ neben dem Schalter, Atemfigur-Wahl als Bildkacheln“): fünf Gruppen, je ein Substantiv als Kopf
// (`SectionHeader`, die eine Kopf-Art), Zeilen als `ListRow` oder `SwitchRow`; was beim Atmen und in der Stille zu sehen ist, liegt
// eine Ebene tiefer ([EinstellungenTeil]). Jeder Schalter schreibt genau einen Schlüssel von 2.11 bzw. der neuen Oberfläche
// (Tabelle in docs/spec/v3-einstellungen.md). Die Atemfiguren stehen nur als kleine Bilder in ihrer Wahl (KOMP-04).

/** Die Unterseiten der Einstellungen (Ebene 2): was du beim Atmen und was du in der Stille siehst. Namen sind Routen-Werte. */
enum class EinstellungenTeil { ATMEN, STILLE }

/** Unterseite aus ihrem Namen in der Route; unbekannt = Beim Atmen (CODE-05). */
fun einstellungenTeilOf(name: String?): EinstellungenTeil = EinstellungenTeil.entries.firstOrNull { it.name == name } ?: EinstellungenTeil.ATMEN

/**
 * Die Gruppen untereinander: Atemfigur, Führen mit, Gong, Beim Üben, Logbuch und Befinden, Daten. [onTone] öffnet „Klang fein einstellen“,
 * [onClear] die Nachfrage „Logbuch leeren?“; [cleared] zeigt „Logbuch geleert.“ (eine Ansage) unter „Daten“. [afterClear] ist das
 * Fokus-Ziel, wenn die Zeile „Logbuch leeren …“ mit dem Leeren geht („Über Atemkraft“), [afterReset] das nach „Verstanden“ (die
 * Atemfigur).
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
    FormGroup(state, actions, Modifier.focusMoveTarget(afterReset))
    LeadGroup(state, actions, onTone)
    GongGroup(state, actions)
    PracticeGroup(state, actions)
    LogGroup(state, actions)
    KeepGroup(state, actions, version, onClear, cleared, afterClear)
}

/**
 * „Atemfigur“: die vier Figuren als Bildkacheln ([TileChoice], gesprochen mit dem Namen des Kopfs als Gruppe). Nur die gewählte
 * atmet im Takt der Resonanz-Atmung, die anderen ruhen halb voll – so zeigt die Bewegung die Wahl, und die Seite bleibt ruhig.
 * Die Glut-Welle trägt „Standard“.
 */
@Composable
private fun ColumnScope.FormGroup(state: EinstellungenUiState, actions: EinstellungenActions, modifier: Modifier = Modifier) {
    val title = stringResource(R.string.einst_form_title)
    SectionHeader(title, modifier)
    val rhythm = remember { BuiltInExercises.all.firstOrNull { it.id == PREVIEW_EXERCISE }?.breathRhythm() }
    val names = mapOf(
        BreathFormStyle.EMBER_WAVE to stringResource(R.string.einst_form_ember),
        BreathFormStyle.LIGHT_PEBBLE to stringResource(R.string.einst_form_pebble),
        BreathFormStyle.CURVE_PEN to stringResource(R.string.einst_form_curve),
        BreathFormStyle.EMBER_BALL to stringResource(R.string.einst_form_ball),
    )
    val standard = stringResource(R.string.einst_form_standard)
    TileChoice(
        options = BreathFormStyle.entries,
        selected = state.form,
        onSelect = actions.onForm,
        label = { names.getValue(it) },
        groupName = null,
        note = { if (it == BreathFormStyle.EMBER_WAVE) standard else null },
        picture = { style -> FormPicture(style, chosen = style == state.form, rhythm = rhythm) },
        modifier = Modifier.padding(horizontal = AtemSpace.TextEdge),
    )
}

/** Das Bild einer Kachel: die kleine Figur; die gewählte atmet, die anderen ruhen. */
@Composable
private fun FormPicture(style: BreathFormStyle, chosen: Boolean, rhythm: BreathRhythm?) {
    if (chosen && rhythm != null) {
        val loop = rememberBreathLoop(rhythm)
        BreathForm(style, { loop.value }, size = BreathFormSize.SMALL, rhythm = rhythm)
    } else {
        BreathForm(style, BreathFormState(fraction = RESTING_FRACTION), size = BreathFormSize.SMALL, rhythm = rhythm)
    }
}

/**
 * „Führen mit“ (Eigentümer 2026-12-05: „Führen mit“ und „Ton und Welle“ in einer Gruppe): je Sinn der Schalter und direkt darunter
 * seine Art – Vibration als Welle oder Impuls, Ton als Töne oder Dauerton mit ▷, Stimme mit „Stimmen ›“ ([LeadControls], dieselbe
 * Komponente wie das Blatt „Führen mit“ der Sitzung). Darunter, wenn das Gerät vibrieren kann, ein Satz: Die Vibration gilt als
 * Wecker (E14). Eine Zeile tiefer „Klang fein einstellen ›“ ([onTone]: Lautstärke,
 * Wechsel betonen; Meta „Lautstärke mittel“).
 */
@Composable
private fun ColumnScope.LeadGroup(state: EinstellungenUiState, actions: EinstellungenActions, onTone: () -> Unit) {
    SectionHeader(stringResource(R.string.einst_lead_title))
    LeadControls(
        state = LeadState(
            vibration = state.cues.haptics,
            wave = state.cues.hapticWave,
            tone = state.cues.soundMode != SoundMode.OFF,
            toneKind = state.cues.soundMode.takeIf { it != SoundMode.OFF },
            voice = state.cues.speakPhases,
            canVibrate = state.hasVibrator,
            waveSupported = state.waveSupported,
            // Solange eine Übung läuft, bleibt das Anhören still (eigener Fokus neben dem Kern).
            canPreview = !state.busy,
            previewing = state.tonePlaying,
            voiceName = state.voiceName,
            speechAvailable = state.speechAvailable,
        ),
        actions = LeadActions(
            onVibration = actions.onHaptics,
            onWave = actions.onHapticWave,
            onTone = actions.onTone,
            onToneKind = actions.onSoundMode,
            onPreviewTone = actions.onPreviewTone,
            onVoice = actions.onVoice,
            onVoices = actions.onVoices,
        ),
    )
    // E14: Die Vibration führt als Alarm-Vibration, auch bei lautlosem Telefon – ein Satz, damit das nicht überrascht.
    if (state.hasVibrator) PartHint(R.string.einst_lead_alarm)
    val meta = fineMeta(state)
    ListRow(
        title = stringResource(R.string.einst_fine_row),
        meta = meta,
        onClick = onTone,
        spoken = stringResource(R.string.einst_fine_row_spoken, meta.replace("\u00A0· ", ", ")),
    )
}

/**
 * „Gong“: Nachhall mit Hörprobe, seit 2026-12-26 wieder auf der Seite selbst (Eigentümer: im Blatt „Klang fein einstellen“ war er
 * nicht zu finden). Wann der Gong klingt, gehört zur einzelnen Stille; das sagt der Satz darunter.
 */
@Composable
private fun ColumnScope.GongGroup(state: EinstellungenUiState, actions: EinstellungenActions) {
    SectionHeader(stringResource(R.string.einst_gong), actions = {
        ListenButton(state.gongPlaying, stringResource(R.string.einst_gong_listen), actions.onPreviewGong, enabled = !state.busy)
    })
    val words = mapOf(false to stringResource(R.string.einst_gong_short), true to stringResource(R.string.einst_gong_long))
    ChoiceRow(
        options = listOf(false, true),
        selected = state.cues.gongLong,
        onSelect = actions.onGongLong,
        label = { words.getValue(it) },
        groupName = stringResource(R.string.einst_gong_reverb),
        modifier = Modifier.padding(horizontal = AtemSpace.TextEdge),
    )
    PartHint(R.string.einst_gong_text)
}

/**
 * „Beim Üben“: „Beim Atmen ›“ und „In der Stille ›“ (Unterseiten, Ebene 2: was du dort siehst), der Hinweis zur Sicherheit jedes
 * Mal und „Erinnerung ›“ (Meta „aus“, „08:00 · jeden Tag“ oder „08:00 · Mo, Mi, Fr“; gesprochen „Erinnerung: 8:00 Uhr, Montag,
 * Mittwoch, Freitag“).
 */
@Composable
private fun ColumnScope.PracticeGroup(state: EinstellungenUiState, actions: EinstellungenActions) {
    SectionHeader(stringResource(R.string.einst_practice_head))
    ListRow(
        title = stringResource(R.string.einst_part_breath),
        meta = stringResource(R.string.einst_part_breath_meta),
        onClick = { actions.onPart(EinstellungenTeil.ATMEN) },
    )
    ListRow(
        title = stringResource(R.string.einst_part_stillness),
        meta = stringResource(R.string.einst_part_stillness_meta),
        onClick = { actions.onPart(EinstellungenTeil.STILLE) },
    )
    PageSwitch(
        title = stringResource(R.string.einst_safety),
        meta = stringResource(R.string.einst_safety_meta),
        checked = state.showSafety,
        onCheckedChange = actions.onShowSafety,
    )
    val reminderSpoken = reminderSpoken(state.reminder)
    ListRow(
        title = stringResource(R.string.einst_reminder),
        meta = reminderMeta(state.reminder),
        onClick = actions.onReminder,
        modifier = Modifier.semantics { contentDescription = reminderSpoken },
    )
}

/** „Logbuch und Befinden“: nach dem Befinden fragen. „Serie zeigen“ ist gestrichen (E8: die App zählt, sie bewertet nicht). */
@Composable
private fun ColumnScope.LogGroup(state: EinstellungenUiState, actions: EinstellungenActions) {
    SectionHeader(stringResource(R.string.einst_log_title))
    PageSwitch(
        title = stringResource(R.string.einst_feeling),
        meta = stringResource(R.string.einst_feeling_meta),
        checked = state.askFeeling,
        onCheckedChange = actions.onAskFeeling,
    )
}

/**
 * „Daten“: Sicherung als Datei, „Logbuch leeren …“ (nur mit Einträgen; fragt erst nach, zerstörend zuletzt vor „Über“, MUSTER-05)
 * und „Über Atemkraft“ mit der Version. Nach dem Leeren steht „Logbuch geleert.“ als Ansage unter dem Kopf; der Fokus geht an
 * „Über Atemkraft“ ([afterClear]).
 */
@Composable
private fun ColumnScope.KeepGroup(state: EinstellungenUiState, actions: EinstellungenActions, version: String, onClear: () -> Unit, cleared: Boolean, afterClear: FocusMove) {
    SectionHeader(stringResource(R.string.einst_keep_head))
    if (cleared) {
        Text(
            stringResource(R.string.einst_cleared),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text,
            modifier = Modifier
                .padding(horizontal = AtemSpace.TextEdge)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
    ListRow(title = stringResource(R.string.einst_backup), meta = stringResource(R.string.einst_backup_meta), onClick = actions.onBackup)
    if (state.logCount > 0) {
        ListRow(
            title = stringResource(R.string.einst_clear),
            meta = stringResource(R.string.einst_clear_meta),
            onClick = onClear,
            trailing = AtemIcons.Delete,
        )
    }
    ListRow(
        title = stringResource(R.string.einst_about),
        meta = version,
        onClick = actions.onAbout,
        modifier = Modifier.focusMoveTarget(afterClear),
    )
}

/**
 * Unterseite „Beim Atmen“ (Ebene 2): unter „Ansicht“ Knöpfe ausblenden, „Beim Atmen dunkel“ (ab Werk aus; Hinweis, wenn nichts
 * führt, und wenn eine Bedienhilfe läuft) und den Nachklang am Ende; unter „Zeit“ Sekunden, was als Nächstes kommt und den
 * Fortschritt – einzeln wie 2.11 (Zusammenlegen ist E-5/F4 und offen) –, darunter, dass „Wo bin ich?“ es auch ohne Zahlen sagt;
 * unter „Gesten“ die vier Gesten beim Atmen als Sätze (E7).
 */
@Composable
internal fun ColumnScope.BreathPart(state: EinstellungenUiState, actions: EinstellungenActions) {
    val assistive = rememberAssistiveTool()
    SectionHeader(stringResource(R.string.einst_part_view))
    PageSwitch(
        title = stringResource(R.string.einst_stillness_calm),
        meta = stringResource(R.string.einst_seen_calm_meta),
        checked = state.display.autoCalm,
        onCheckedChange = actions.onAutoCalm,
    )
    if (state.display.autoCalm && assistive) PartHint(R.string.einst_calm_assist)
    PageSwitch(
        title = stringResource(R.string.einst_dark),
        meta = stringResource(R.string.einst_dark_meta),
        checked = state.dark,
        onCheckedChange = actions.onDark,
    )
    if (state.dark && !state.darkWorks) PartHint(R.string.einst_dark_none)
    if (state.dark && assistive) PartHint(R.string.einst_dark_assist)
    PageSwitch(
        title = stringResource(R.string.einst_afterglow),
        meta = stringResource(R.string.einst_afterglow_meta),
        checked = state.display.afterglow,
        onCheckedChange = actions.onAfterglow,
    )
    SectionHeader(stringResource(R.string.einst_part_time))
    PageSwitch(
        title = stringResource(R.string.einst_seconds),
        meta = stringResource(R.string.einst_seconds_meta),
        checked = state.display.showSeconds,
        onCheckedChange = actions.onShowSeconds,
    )
    PageSwitch(
        title = stringResource(R.string.einst_next),
        meta = stringResource(R.string.einst_next_meta),
        checked = state.display.showNextPhase,
        onCheckedChange = actions.onShowNext,
    )
    PageSwitch(
        title = stringResource(R.string.einst_seen_progress),
        meta = stringResource(R.string.einst_seen_progress_meta),
        checked = state.display.showProgress,
        onCheckedChange = actions.onShowProgress,
    )
    PartHint(R.string.einst_where)
    // Gesten (E7): Drei von vier standen nirgends sichtbar, nur für TalkBack; jede hat auch einen Knopf.
    SectionHeader(stringResource(R.string.einst_part_gestures))
    PartHint(R.string.einst_gesture_figure)
    PartHint(R.string.einst_gesture_free)
    PartHint(R.string.einst_gesture_long)
    PartHint(R.string.einst_gesture_down)
}

/**
 * Unterseite „In der Stille“ (Ebene 2): unter „Nach jeder Übung“ „Danach in die Stille“ als Vorgabe; unter „Ansicht“ Knöpfe
 * ausblenden (Ruhe-Ansicht), den Fortschritt (eine Linie unter der Form) und die Zeit – eigene Schlüssel (`med_*`) neben denen beim
 * Atmen (`session_*`). Die Sätze nennen die Stille, damit die gleichnamigen Schalter auch ohne Überschrift unterscheidbar sind
 * (A11Y-06).
 */
@Composable
internal fun ColumnScope.StillnessPart(state: EinstellungenUiState, actions: EinstellungenActions) {
    val assistive = rememberAssistiveTool()
    SectionHeader(stringResource(R.string.einst_part_after))
    PageSwitch(
        title = stringResource(R.string.einst_silence_after),
        meta = stringResource(R.string.einst_silence_after_meta),
        checked = state.display.silenceAfter,
        onCheckedChange = actions.onSilenceAfter,
    )
    SectionHeader(stringResource(R.string.einst_part_view))
    PageSwitch(
        title = stringResource(R.string.einst_stillness_calm),
        meta = stringResource(R.string.einst_stillness_calm_meta),
        checked = state.stillness.autoCalm,
        onCheckedChange = actions.onStillnessCalm,
    )
    if (state.stillness.autoCalm && assistive) PartHint(R.string.einst_calm_assist)
    PageSwitch(
        title = stringResource(R.string.einst_stillness_ring),
        meta = stringResource(R.string.einst_stillness_ring_meta),
        checked = state.stillness.showProgress,
        onCheckedChange = actions.onStillnessRing,
    )
    PageSwitch(
        title = stringResource(R.string.einst_stillness_time),
        meta = stringResource(R.string.einst_stillness_time_meta),
        checked = state.stillness.showTime,
        onCheckedChange = actions.onStillnessTime,
    )
}

/** Ein Schalter als Zeile der Seite: Textrand wie die Listenzeilen ([AtemSpace.TextEdge]), oben und unten [AtemSpace.Inner] Luft. */
@Composable
private fun PageSwitch(title: String, meta: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    SwitchRow(
        title = title,
        meta = meta,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
    )
}

/** Satz unter einem Schalter einer Unterseite, am Textrand. */
@Composable
private fun PartHint(text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text2,
        modifier = Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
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

@Composable
private fun Hint(text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}

/** Takt der Vorschau: Resonanz-Atmung, 4 s ein, 6 s aus (RN-NOTIZEN, wie die Tafeln). */
private const val PREVIEW_EXERCISE = "resonanz"

/** So voll ruhen die nicht gewählten Figuren: halb eingeatmet, damit ihre Gestalt erkennbar ist. */
private const val RESTING_FRACTION = 0.6f
