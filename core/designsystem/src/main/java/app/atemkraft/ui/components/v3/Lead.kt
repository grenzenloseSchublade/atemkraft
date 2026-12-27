package app.atemkraft.ui.components.v3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.SoundMode
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Was „Führen mit“ zeigt ([LeadControls]): [vibration] an, ihre Art [wave] (Welle oder Impuls; nur wenn das Gerät die Welle kann,
 * [waveSupported]; ohne Motor fehlt die Vibration, [canVibrate]); [tone] an und seine Art [toneKind] (Töne oder Dauerton; null,
 * solange er aus ist und keine Art bekannt ist); ▷ Vorhören, wenn [canPreview], ■ solange es klingt ([previewing]); [voice] an, die gewählte geladene Stimme
 * [voiceName] (null = die des Geräts) und ob überhaupt eine deutsche Stimme spricht ([speechAvailable]).
 */
@Immutable
data class LeadState(
    val vibration: Boolean,
    val wave: Boolean,
    val tone: Boolean,
    val toneKind: SoundMode?,
    val voice: Boolean,
    val canVibrate: Boolean = true,
    val waveSupported: Boolean = true,
    val canPreview: Boolean = true,
    val previewing: Boolean = false,
    val voiceName: String? = null,
    val speechAvailable: Boolean = true,
)

/** Was „Führen mit“ auslöst: je Sinn an/aus und die Art, ▷ Vorhören und der Weg zu „Stimmen“. */
@Immutable
class LeadActions(
    val onVibration: (Boolean) -> Unit,
    val onWave: (Boolean) -> Unit,
    val onTone: (Boolean) -> Unit,
    val onToneKind: (SoundMode) -> Unit,
    val onPreviewTone: () -> Unit,
    val onVoice: (Boolean) -> Unit,
    val onVoices: () -> Unit,
)

/**
 * „Führen mit“ (Eigentümer 2026-12-05: „Der dauerhafte Ton ist nicht hinter Welle verborgen, sondern die Einstellung, was als Ton
 * abgespielt wird, ist ganz tief versteckt“): je Sinn ein Schalter ([SwitchRow]) und direkt darunter seine Art – Vibration
 * als Welle oder Impuls, Ton als Töne oder Dauerton mit ▷ „Ton anhören“, Stimme mit „Stimmen ›“ (die gewählte bzw. die des Geräts;
 * ohne deutsche Sprachausgabe ein Satz). Eine Art zu wählen schaltet ihren Sinn ein. Dieselbe Komponente in den Einstellungen und
 * im Blatt „Führen mit“ der Sitzung – gleiches Verhalten an beiden Orten, ein Zustand (die gespeicherten Einstellungen).
 *
 * Die Zeilen stehen immer, auch bei ausgeschaltetem Sinn (die Art bleibt wählbar), und ▷ hat seinen festen Platz (gesperrt, wo
 * nichts klingen kann): Nichts erscheint oder verschwindet beim Schalten, das Blatt bleibt ruhig. Textrand wie die Listenzeilen;
 * in einem Blatt reichen die Zeilen wie dort bis an seinen Rand ([LocalBandBleed]).
 */
@Composable
fun LeadControls(state: LeadState, actions: LeadActions, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        if (state.canVibrate) {
            LeadSwitch(stringResource(R.string.v3_lead_vibration), state.vibration, actions.onVibration)
            LeadKind {
                if (state.waveSupported) {
                    val words = mapOf(true to stringResource(R.string.v3_lead_wave), false to stringResource(R.string.v3_lead_pulse))
                    ChoiceRow(
                        options = listOf(true, false),
                        selected = state.wave,
                        onSelect = {
                            actions.onWave(it)
                            if (!state.vibration) actions.onVibration(true)
                        },
                        label = { words.getValue(it) },
                        groupName = stringResource(R.string.v3_lead_vibration_kind),
                    )
                } else {
                    LeadHint(stringResource(R.string.v3_lead_no_wave))
                }
            }
        }
        LeadSwitch(stringResource(R.string.v3_lead_tone), state.tone, actions.onTone)
        LeadKind {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                val kinds = mapOf(
                    SoundMode.CUES to stringResource(R.string.v3_lead_tone_cues),
                    SoundMode.CONTINUOUS to stringResource(R.string.v3_lead_tone_continuous),
                )
                ChoiceRow(
                    options = kinds.keys.toList(),
                    selected = state.toneKind,
                    onSelect = actions.onToneKind,
                    label = { kinds.getValue(it) },
                    groupName = stringResource(R.string.v3_lead_tone_kind),
                    modifier = Modifier.weight(1f),
                )
                ListenButton(
                    playing = state.previewing,
                    listen = stringResource(R.string.v3_lead_listen),
                    onClick = actions.onPreviewTone,
                    enabled = state.canPreview && state.tone,
                )
            }
        }
        LeadSwitch(stringResource(R.string.v3_lead_voice), state.voice, actions.onVoice)
        ListRow(
            title = stringResource(R.string.v3_lead_voices),
            meta = state.voiceName ?: stringResource(R.string.v3_lead_voice_device),
            onClick = actions.onVoices,
        )
        if (!state.speechAvailable) LeadKind { LeadHint(stringResource(R.string.v3_lead_voice_none)) }
    }
}

/** Schalter eines Sinns: Textrand wie die Listenzeilen, in einem Blatt bis an seinen Rand. */
@Composable
private fun LeadSwitch(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    SwitchRow(
        title = title,
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.bandBleed(LocalBandBleed.current).padding(horizontal = AtemSpace.TextEdge),
    )
}

/** Die Art direkt unter ihrem Schalter, am Textrand; darunter Luft bis zum nächsten Sinn. */
@Composable
private fun LeadKind(content: @Composable () -> Unit) {
    Column(Modifier.bandBleed(LocalBandBleed.current).padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Inner)) {
        content()
    }
}

@Composable
private fun LeadHint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}
