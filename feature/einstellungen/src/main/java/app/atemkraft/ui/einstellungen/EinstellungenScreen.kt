package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.breathRhythm
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BandHeader
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/** Was die vorläufigen Einstellungen auslösen. */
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
)

/**
 * Vorläufige Einstellungen (Mehr › Einstellungen, Ausschnitt aus RN-11): oben der Satz, dass die ganze
 * Seite später kommt; dann die Atemfigur mit kleiner Vorschau (Glut-Welle · Lichtkiesel · Kurve mit
 * Stift), „Beim Atmen dunkel“ (ab Werk aus), „Führen mit“ Vibration, Ton, Stimme und die Zeile „Ton
 * und Welle ›“, die die Schicht RN-50 öffnet; „In der Stille“ Knöpfe ausblenden und Zeit (RN-11
 * „Was siehst du …?“, Schlüssel von 2.11). Unten die Mini-Leiste einer laufenden Übung.
 */
@Composable
fun EinstellungenScreen(
    state: EinstellungenUiState,
    actions: EinstellungenActions,
    fromMore: Boolean,
    miniBar: @Composable () -> Unit,
    toneOpenInitially: Boolean = false,
) {
    var toneOpen by rememberSaveable { mutableStateOf(toneOpenInitially) }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.einst_title),
            onBack = actions.onBack,
            backDescription = stringResource(if (fromMore) R.string.einst_back_more else R.string.einst_back_room),
        )
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(
                stringResource(R.string.einst_preliminary),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.ListGap),
            )
            FormBand(state, actions)
            GuideBand(state, actions)
            val spoken = stringResource(R.string.einst_tone_row_spoken, toneMeta(state))
            BandRow(
                title = stringResource(R.string.einst_tone_row),
                meta = toneMeta(state),
                onClick = { toneOpen = true },
                modifier = Modifier.semantics { contentDescription = spoken },
            )
            StillnessBand(state, actions)
        }
        miniBar()
    }
    if (toneOpen) {
        ToneSheet(state, actions) {
            actions.onStopPreview()
            toneOpen = false
        }
    }
}

/** Atemfigur: kleine Vorschau der gewählten Figur, die im Takt der Resonanz-Atmung atmet, und die Wahl. */
@Composable
private fun FormBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    Band {
        BandHeader(stringResource(R.string.einst_form_title))
        Text(stringResource(R.string.einst_form_question), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        val rhythm = remember { BuiltInExercises.all.firstOrNull { it.id == PREVIEW_EXERCISE }?.breathRhythm() }
        if (rhythm != null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                BreathForm(state.form, rememberBreathLoop(rhythm), size = BreathFormSize.SMALL, rhythm = rhythm)
            }
        }
        val names = mapOf(
            BreathFormStyle.EMBER_WAVE to stringResource(R.string.einst_form_ember),
            BreathFormStyle.LIGHT_PEBBLE to stringResource(R.string.einst_form_pebble),
            BreathFormStyle.CURVE_PEN to stringResource(R.string.einst_form_curve),
        )
        val title = stringResource(R.string.einst_form_title)
        ChoiceRow(BreathFormStyle.entries, state.form, actions.onForm, label = { names.getValue(it) }, groupName = title)
        Text(stringResource(R.string.einst_form_standard), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
    }
}

/** „Wie führt sie dich?“: Beim Atmen dunkel, dann „Führen mit“ Vibration, Ton, Stimme. */
@Composable
private fun GuideBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    Band {
        BandHeader(stringResource(R.string.einst_guide_title))
        SwitchRow(
            title = stringResource(R.string.einst_dark),
            meta = stringResource(R.string.einst_dark_meta),
            checked = state.dark,
            onCheckedChange = actions.onDark,
        )
        if (state.dark && !state.darkWorks) {
            Text(stringResource(R.string.einst_dark_none), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
        Text(
            stringResource(R.string.einst_lead_title),
            style = MaterialTheme.typography.titleMedium,
            color = AtemColors.Text,
            modifier = Modifier.padding(top = AtemDimens.GapSmall).semantics { heading() },
        )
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
    }
}

/** „In der Stille“: Knöpfe ausblenden (Ruhe-Ansicht), den Ring und die Zeit zeigen, wie der Meditations-Tab von 2.11. */
@Composable
private fun StillnessBand(state: EinstellungenUiState, actions: EinstellungenActions) {
    Band {
        BandHeader(stringResource(R.string.einst_stillness_title))
        SwitchRow(
            title = stringResource(R.string.einst_stillness_calm),
            meta = stringResource(R.string.einst_stillness_calm_meta),
            checked = state.stillness.autoCalm,
            onCheckedChange = actions.onStillnessCalm,
        )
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

/** „Dauerton · als Welle“: was die Zeile „Ton und Welle“ zusammenfasst. */
@Composable
private fun toneMeta(state: EinstellungenUiState): String {
    val tone = soundModeName(state.cues.soundMode)
    if (!state.hasVibrator) return tone
    val vibration = stringResource(if (state.cues.hapticWave && state.waveSupported) R.string.einst_vibration_wave else R.string.einst_vibration_pulse)
    return "$tone · $vibration"
}

@Composable
private fun soundModeName(mode: SoundMode): String = stringResource(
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
        Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
            Text(stringResource(R.string.einst_tone_intro), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            if (state.busy) Text(stringResource(R.string.einst_busy), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
            val tone = stringResource(R.string.einst_tone)
            BandHeader(tone) {
                if (state.cues.soundMode != SoundMode.OFF) {
                    AtemIconButton(icon = AtemIcons.Play, contentDescription = stringResource(R.string.einst_tone_listen), onClick = actions.onPreviewTone)
                }
            }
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
                BandHeader(transition)
                val words = mapOf(
                    TransitionEmphasis.SOFT to stringResource(R.string.einst_transition_soft),
                    TransitionEmphasis.MEDIUM to stringResource(R.string.einst_transition_medium),
                    TransitionEmphasis.STRONG to stringResource(R.string.einst_transition_strong),
                )
                ChoiceRow(TransitionEmphasis.entries, state.cues.transition, actions.onTransition, label = { words.getValue(it) }, groupName = transition)
                Hint(R.string.einst_transition_text)
            }
            val volume = stringResource(R.string.einst_volume)
            BandHeader(volume)
            val loud = mapOf(
                ToneVolume.QUIET to stringResource(R.string.einst_volume_quiet),
                ToneVolume.MEDIUM to stringResource(R.string.einst_volume_medium),
                ToneVolume.LOUD to stringResource(R.string.einst_volume_loud),
            )
            ChoiceRow(ToneVolume.entries, state.cues.volume, actions.onVolume, label = { loud.getValue(it) }, groupName = volume)
            Hint(R.string.einst_volume_text)
            val gong = stringResource(R.string.einst_gong)
            BandHeader(gong) {
                AtemIconButton(icon = AtemIcons.Play, contentDescription = stringResource(R.string.einst_gong_listen), onClick = actions.onPreviewGong)
            }
            val gongWords = mapOf(false to stringResource(R.string.einst_gong_short), true to stringResource(R.string.einst_gong_long))
            ChoiceRow(listOf(false, true), state.cues.gongLong, actions.onGongLong, label = { gongWords.getValue(it) }, groupName = gong)
            Hint(R.string.einst_gong_text)
            if (state.hasVibrator) {
                val vibration = stringResource(R.string.einst_vibration)
                BandHeader(vibration)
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

/** Takt der Vorschau: Resonanz-Atmung, 4 s ein, 6 s aus (RN-NOTIZEN, wie die Tafeln). */
private const val PREVIEW_EXERCISE = "resonanz"
