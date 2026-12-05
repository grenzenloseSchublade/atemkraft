package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.CautionButton
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Was die Einstellungen auslösen. Die Schalter schreiben über das ViewModel; [onVoices] öffnet „Stimmen“, [onReminder]
 * „Erinnerung“, [onBackup] die Sicherung (auch „Vorher in eine Datei sichern“ aus RN-57), [onAbout] „Über Atemkraft“, [onPart]
 * eine Unterseite („Beim Atmen“, „In der Stille“) – die Wege gehören der Schale.
 */
@Immutable
class EinstellungenActions(
    val onBack: () -> Unit,
    val onForm: (BreathFormStyle) -> Unit,
    val onDark: (Boolean) -> Unit,
    val onHaptics: (Boolean) -> Unit,
    val onTone: (Boolean) -> Unit,
    val onVoice: (Boolean) -> Unit,
    val onSoundMode: (SoundMode) -> Unit,
    val onTransition: (TransitionEmphasis) -> Unit,
    val onVolume: (ToneVolume) -> Unit,
    val onHapticWave: (Boolean) -> Unit,
    val onGongLong: (Boolean) -> Unit,
    val onPreviewTone: () -> Unit,
    val onPreviewGong: () -> Unit,
    val onStopPreview: () -> Unit,
    val onStillnessCalm: (Boolean) -> Unit = {},
    val onStillnessTime: (Boolean) -> Unit = {},
    val onStillnessRing: (Boolean) -> Unit = {},
    val onAutoCalm: (Boolean) -> Unit = {},
    val onShowSeconds: (Boolean) -> Unit = {},
    val onShowNext: (Boolean) -> Unit = {},
    val onShowProgress: (Boolean) -> Unit = {},
    val onAfterglow: (Boolean) -> Unit = {},
    val onSilenceAfter: (Boolean) -> Unit = {},
    val onShowSafety: (Boolean) -> Unit = {},
    val onAskFeeling: (Boolean) -> Unit = {},
    val onShowStreak: (Boolean) -> Unit = {},
    val onClearLog: () -> Unit = {},
    val onAcknowledgeReset: () -> Unit = {},
    val onVoices: () -> Unit = {},
    val onReminder: () -> Unit = {},
    val onBackup: () -> Unit = {},
    val onAbout: () -> Unit = {},
    val onPart: (EinstellungenTeil) -> Unit = {},
)

/** Was die Seite beim Öffnen zeigt (Szenen): offene Schicht „Ton und Welle“ bzw. Nachfrage „Logbuch leeren?“. */
@Immutable
data class EinstellungenInitial(val toneOpen: Boolean = false, val clearAsk: Boolean = false)

/**
 * Einstellungen (Mehr › Einstellungen, RN-11), seit dem Entscheid des Eigentümers 2026-12-05 in fünf Gruppen
 * ([EinstellungenSections]): Atemfigur (Bildkacheln), Führen mit (Vibration · Ton · Stimme, „Ton und Welle ›“, „Stimmen ›“),
 * Beim Üben („Beim Atmen ›“, „In der Stille ›“, Hinweis zur Sicherheit, „Erinnerung ›“), Logbuch und Befinden, Daten (Sicherung,
 * „Logbuch leeren …“ mit der Nachfrage RN-57, Über). Oben, nur nach einer beschädigten Einstellungsdatei, der Hinweis RN-42 mit
 * „Verstanden“. [version] steht an „Über Atemkraft“. Unten die Mini-Leiste einer laufenden Übung.
 */
@Composable
fun EinstellungenScreen(
    state: EinstellungenUiState,
    actions: EinstellungenActions,
    fromMore: Boolean,
    version: String,
    miniBar: @Composable () -> Unit,
    initial: EinstellungenInitial = EinstellungenInitial(),
) {
    var toneOpen by rememberSaveable { mutableStateOf(initial.toneOpen) }
    var clearAsk by rememberSaveable { mutableStateOf(initial.clearAsk) }
    // „Logbuch geleert.“ steht, bis die Seite geht: eine Ansage je Leeren.
    var cleared by rememberSaveable { mutableStateOf(false) }
    val afterClear = rememberFocusMove()
    val afterReset = rememberFocusMove()
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.einst_title),
            onBack = actions.onBack,
            backDescription = stringResource(if (fromMore) R.string.einst_back_more else R.string.einst_back_room),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth().padding(bottom = AtemSpace.Group)) {
                if (state.resetPending) {
                    ResetNotice(onOk = {
                        actions.onAcknowledgeReset()
                        afterReset.request()
                    })
                }
                EinstellungenSections(
                    state = state,
                    actions = actions,
                    version = version,
                    onTone = { toneOpen = true },
                    onClear = {
                        cleared = false
                        clearAsk = true
                    },
                    cleared = cleared,
                    afterClear = afterClear,
                    afterReset = afterReset,
                )
            }
        }
        miniBar()
    }
    if (toneOpen) {
        ToneSheet(state, actions) {
            actions.onStopPreview()
            toneOpen = false
        }
    }
    if (clearAsk) {
        ClearLogSheet(
            count = state.logCount,
            onDismiss = { clearAsk = false },
            onBackup = actions.onBackup,
            onClear = {
                actions.onClearLog()
                cleared = true
                afterClear.request()
            },
        )
    }
}

/**
 * Unterseite der Einstellungen (Ebene 2; Entscheid des Eigentümers 2026-12-05 „Rest auf Unterseiten“): [teil] „Beim Atmen“
 * ([BreathPart]) oder „In der Stille“ ([StillnessPart]), Zurück führt in die Einstellungen. Die Schalter schreiben über dasselbe
 * ViewModel wie die Einstellungen. Unten die Mini-Leiste einer laufenden Übung.
 */
@Composable
fun EinstellungenTeilScreen(
    teil: EinstellungenTeil,
    state: EinstellungenUiState,
    actions: EinstellungenActions,
    miniBar: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(if (teil == EinstellungenTeil.ATMEN) R.string.einst_part_breath else R.string.einst_part_stillness),
            onBack = actions.onBack,
            backDescription = stringResource(R.string.einst_part_back),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth().padding(bottom = AtemSpace.Group)) {
                when (teil) {
                    EinstellungenTeil.ATMEN -> BreathPart(state, actions)
                    EinstellungenTeil.STILLE -> StillnessPart(state, actions)
                }
            }
        }
        miniBar()
    }
}

/**
 * Hinweis nach einer beschädigten Einstellungsdatei (RN-42 „Einstellungen zurückgesetzt“): Band oben mit dem Satz als
 * Status (eine Ansage, wenn er erscheint) und „Verstanden“. Er steht, bis „Verstanden“ – erst dann gilt er als
 * gemeldet (2.11 meldete schon beim Zeigen; die Schlüssel sind dieselben).
 */
@Composable
private fun ResetNotice(onOk: () -> Unit) {
    Band(filled = true) {
        Text(
            stringResource(R.string.einst_reset_notice),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        SecondaryButton(stringResource(R.string.einst_reset_ok), onClick = onOk)
    }
}

/**
 * Nachfrage „Logbuch leeren?“ (RN-57) als Schicht über den Einstellungen: was gelöscht wird (Zahl der Einträge) und
 * was bleibt, die Warnzeile, „Vorher in eine Datei sichern“ (schließt, dann [onBackup]) und zwei gleich breite Knöpfe
 * „Abbrechen“ und „Leeren“ (Wort mit Eimer in der Warnfarbe, nie Glut). Erst „Leeren“ löscht (zweistufig, MUSTER-05),
 * nachdem die Schicht weg ist – die Ansage „Logbuch geleert.“ kommt dann auf der Seite.
 */
@Composable
private fun ClearLogSheet(count: Int, onDismiss: () -> Unit, onBackup: () -> Unit, onClear: () -> Unit) {
    AtemSheet(title = stringResource(R.string.einst_clear_title), onDismiss = onDismiss) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            Text(pluralStringResource(R.plurals.einst_clear_text, count, count), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            CautionLine(stringResource(R.string.einst_clear_undo))
            TextLink(stringResource(R.string.einst_clear_backup), onClick = { sheet.closeThen(onBackup) })
            EvenRow(slots = 2) {
                SecondaryButton(stringResource(R.string.einst_cancel), onClick = { sheet.closeThen {} })
                CautionButton(
                    stringResource(R.string.einst_clear_confirm),
                    onClick = { sheet.closeThen(onClear) },
                    spoken = stringResource(R.string.einst_clear_confirm_spoken),
                )
            }
        }
    }
}

/** „Dauerton · als Welle“: was die Zeile „Ton und Welle“ zusammenfasst. */
@Composable
internal fun toneMeta(state: EinstellungenUiState): String {
    val tone = soundModeName(state.cues.soundMode)
    if (!state.hasVibrator) return tone
    val vibration = stringResource(if (state.cues.hapticWave && state.waveSupported) R.string.einst_vibration_wave else R.string.einst_vibration_pulse)
    return "$tone · $vibration"
}

@Composable
internal fun soundModeName(mode: SoundMode): String = stringResource(
    when (mode) {
        SoundMode.OFF -> R.string.einst_tone_off
        SoundMode.CUES -> R.string.einst_tone_cues
        SoundMode.CONTINUOUS -> R.string.einst_tone_continuous
    },
)

/**
 * Schicht „Ton und Welle“ (RN-50): wie der Ton klingt (Töne oder Dauerton, Wechsel betonen nur beim
 * Dauerton, Lautstärke), wie der Gong nachhallt und ob die Vibration als Welle oder Impuls läuft – mit
 * Vorhören. Ob überhaupt, steht in „Führen mit“. Schließen beendet das Vorhören.
 */
@Composable
fun ToneSheet(state: EinstellungenUiState, actions: EinstellungenActions, onDismiss: () -> Unit) {
    var howOpen by rememberSaveable { mutableStateOf(false) }
    AtemSheet(title = stringResource(R.string.einst_tone_row), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            Text(stringResource(R.string.einst_tone_intro), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            if (state.busy) Text(stringResource(R.string.einst_busy), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
            val tone = stringResource(R.string.einst_tone)
            SectionHeader(tone, actions = {
                if (state.cues.soundMode != SoundMode.OFF) {
                    AtemIconButton(icon = AtemIcons.Play, contentDescription = stringResource(R.string.einst_tone_listen), onClick = actions.onPreviewTone)
                }
            })
            val modes = mapOf(SoundMode.CUES to stringResource(R.string.einst_tone_cues), SoundMode.CONTINUOUS to stringResource(R.string.einst_tone_continuous))
            ChoiceRow(
                modes.keys.toList(),
                state.cues.soundMode.takeIf { it != SoundMode.OFF },
                actions.onSoundMode,
                label = { modes.getValue(it) },
                groupName = tone,
            )
            Hint(
                when (state.cues.soundMode) {
                    SoundMode.OFF -> R.string.einst_tone_off_text
                    SoundMode.CUES -> R.string.einst_tone_cues_text
                    SoundMode.CONTINUOUS -> R.string.einst_tone_continuous_text
                },
            )
            // Aufklapper (Tafel `details/summary`): Zustand für TalkBack (A11Y-01).
            val howState = stringResource(if (howOpen) R.string.einst_expanded else R.string.einst_collapsed)
            TextLink(stringResource(R.string.einst_tone_how), onClick = { howOpen = !howOpen }, modifier = Modifier.semantics { stateDescription = howState })
            if (howOpen) Hint(R.string.einst_tone_how_text)
            if (state.cues.soundMode == SoundMode.CONTINUOUS) {
                val transition = stringResource(R.string.einst_transition)
                SectionHeader(transition)
                val words = mapOf(
                    TransitionEmphasis.SOFT to stringResource(R.string.einst_transition_soft),
                    TransitionEmphasis.MEDIUM to stringResource(R.string.einst_transition_medium),
                    TransitionEmphasis.STRONG to stringResource(R.string.einst_transition_strong),
                )
                ChoiceRow(TransitionEmphasis.entries, state.cues.transition, actions.onTransition, label = { words.getValue(it) }, groupName = transition)
                Hint(R.string.einst_transition_text)
            }
            val volume = stringResource(R.string.einst_volume)
            SectionHeader(volume)
            val loud = mapOf(
                ToneVolume.QUIET to stringResource(R.string.einst_volume_quiet),
                ToneVolume.MEDIUM to stringResource(R.string.einst_volume_medium),
                ToneVolume.LOUD to stringResource(R.string.einst_volume_loud),
            )
            ChoiceRow(ToneVolume.entries, state.cues.volume, actions.onVolume, label = { loud.getValue(it) }, groupName = volume)
            Hint(R.string.einst_volume_text)
            val gong = stringResource(R.string.einst_gong)
            SectionHeader(gong, actions = {
                AtemIconButton(icon = AtemIcons.Play, contentDescription = stringResource(R.string.einst_gong_listen), onClick = actions.onPreviewGong)
            })
            val gongWords = mapOf(false to stringResource(R.string.einst_gong_short), true to stringResource(R.string.einst_gong_long))
            ChoiceRow(listOf(false, true), state.cues.gongLong, actions.onGongLong, label = { gongWords.getValue(it) }, groupName = gong)
            Hint(R.string.einst_gong_text)
            if (state.hasVibrator) {
                val vibration = stringResource(R.string.einst_vibration)
                SectionHeader(vibration)
                if (state.waveSupported) {
                    val waveWords = mapOf(true to stringResource(R.string.einst_vibration_wave), false to stringResource(R.string.einst_vibration_pulse))
                    ChoiceRow(listOf(true, false), state.cues.hapticWave, actions.onHapticWave, label = { waveWords.getValue(it) }, groupName = vibration)
                    Hint(if (state.cues.hapticWave) R.string.einst_vibration_wave_text else R.string.einst_vibration_pulse_text)
                } else {
                    Hint(R.string.einst_vibration_no_wave)
                }
            }
        }
    }
}

@Composable
private fun Hint(text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}
