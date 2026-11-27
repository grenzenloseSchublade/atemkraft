package app.atemkraft.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.atemkraft.R
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.PushScaffold
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.DividerSubtle

/**
 * Seite „Stimmen“ (Typ Liste, Seitenkonzept 2026-11-26, S7): der Katalog der Stimmen für die
 * Sprachanleitung – je Stimme Vorhören → Laden → Wählen/Löschen, mehrere behaltbar. Früher klappte
 * er in den Einstellungen auf und machte die Seite um einen Bildschirm länger; ein Katalog steht als
 * eigene Seite (Android-Leitfaden „Settings“). Einstieg: „Stimme der Sprachanleitung ›“ in den
 * Einstellungen und „Stimme laden ›“ im Blatt „Klang & Stimme“. Oben der Satz zur Herkunft vor dem
 * ersten „Laden“ (SECURITY SEC-NET-02).
 */
@Composable
fun VoicesScreen(state: SettingsUiState, actions: SettingsActions, onBack: () -> Unit) {
    val columns = rememberTrailingColumns()
    PushScaffold(onBack = onBack, title = stringResource(R.string.voices_title)) {
        HintText(stringResource(R.string.settings_voice_catalog_hint))
        Spacer(Modifier.height(Dimens.HeaderGap))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(Dimens.CardPadding)) {
                VoiceCatalog.all.forEachIndexed { index, spec ->
                    if (index > 0) HorizontalDivider(modifier = Modifier.padding(vertical = Dimens.GapHairline), color = DividerSubtle)
                    // key: Der Bestätigungszustand des Löschens gehört zur Stimme, nicht zur Position.
                    key(spec.id) {
                        VoiceRow(
                            spec = spec,
                            state = state.voiceStates[spec.id] ?: VoiceDownloadState.NotDownloaded,
                            active = spec.id == state.activeVoiceId,
                            engineReady = state.piperEngineReady,
                            columns = columns,
                            onSample = { actions.sampleVoice(spec) },
                            onDownload = { actions.downloadVoice(spec.id) },
                            onSelect = { actions.selectVoice(spec.id) },
                            onDelete = { actions.deleteVoice(spec.id) },
                        )
                    }
                }
            }
        }
    }
}
