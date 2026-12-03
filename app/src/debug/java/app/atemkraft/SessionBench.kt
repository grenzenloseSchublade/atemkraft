package app.atemkraft

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.playback.engine.EndingCue
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BreathHub
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.HoldShape
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.SessionLook
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Prüfstand der Atem-Sitzung (Paket 3, R1 „Ein Atemzug, ein Bild“; nur Debug-Build): Der Eigentümer wählt am Gerät, wie die
 * Atemfigur atmet – Hub, Gestalt des Haltens, Zwischenstand des Seufzers, Vorankündigung – und wie „Beim Atmen dunkel“ Halten
 * und Wechsel spüren lässt (Paket 4, R2), während eine echte Übung läuft.
 * Die Wahl liegt nur im Speicher dieses Prozesses (nie gespeichert, nicht in der Sicherung); nach der Wahl werden die
 * übrigen Varianten und dieser Prüfstand gelöscht (Paket 5). Die Release-APK hat ein leeres Gegenstück (`src/release`).
 */
private val chosen = mutableStateOf(SessionLook())

/** Das gewählte Aussehen; die Schale gibt es der Figur ([app.atemkraft.ui.components.v3.LocalSessionLook]). */
internal val benchLook: SessionLook get() = chosen.value

private val darkChosen = MutableStateFlow(DarkGuide())

/** Gewählte Führung bei „Beim Atmen dunkel“ (Paket 4, R2): Haptik und Ton für Halten und Vorankündigung; der Kern liest sie je Phase. */
internal val benchDarkGuide: StateFlow<DarkGuide> = darkChosen.asStateFlow()

/** Zurück zur Vorgabe (Tests: Der Prüfstand gilt für den ganzen Prozess, ein gescheiterter Test darf die folgenden nicht färben). */
internal fun resetBench() {
    chosen.value = SessionLook()
    darkChosen.value = DarkGuide()
}

/** Eintrag in der Bedienschicht des Vollbilds (Kopf, neben dem Ton). */
internal val sessionBench: (@Composable () -> Unit)? = { SessionBenchEntry() }

/** Knopf „Prüfstand“ im Kopf des Vollbilds; öffnet die Schicht mit den Varianten. */
@Composable
private fun SessionBenchEntry(modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    AtemIconButton(icon = AtemIcons.Adjust, contentDescription = stringResource(R.string.bench_open), onClick = { open = true }, modifier = modifier)
    if (open) {
        val dark by darkChosen.collectAsState()
        SessionBenchSheet(look = chosen.value, onLook = { chosen.value = it }, dark = dark, onDark = { darkChosen.value = it }, onDismiss = { open = false })
    }
}

/** Die Varianten je Frage als Wort-Wahl; jede Wahl wirkt sofort auf die laufende Figur hinter der Schicht bzw. ab der nächsten Phase. */
@Composable
private fun SessionBenchSheet(look: SessionLook, onLook: (SessionLook) -> Unit, dark: DarkGuide, onDark: (DarkGuide) -> Unit, onDismiss: () -> Unit) {
    AtemSheet(title = stringResource(R.string.bench_title), onDismiss = onDismiss, subtitle = stringResource(R.string.bench_subtitle)) {
        val hub = stringResource(R.string.bench_hub)
        BenchChoice(hub, BreathHub.entries, look.hub, { onLook(look.copy(hub = it)) }) {
            stringResource(
                when (it) {
                    BreathHub.SMALL -> R.string.bench_hub_small
                    BreathHub.MEDIUM -> R.string.bench_hub_medium
                    BreathHub.LARGE -> R.string.bench_hub_large
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_hold), HoldShape.entries, look.hold, { onLook(look.copy(hold = it)) }) {
            stringResource(
                when (it) {
                    HoldShape.LIGHT_DOT -> R.string.bench_hold_dot
                    HoldShape.GLOW -> R.string.bench_hold_glow
                    HoldShape.COLOR -> R.string.bench_hold_color
                },
            )
        }
        val sighs = listOf(SessionLook().sighPartial, SessionLook.SIGH_BEFORE)
        BenchChoice(stringResource(R.string.bench_sigh), sighs, look.sighPartial, { onLook(look.copy(sighPartial = it)) }) {
            stringResource(if (it == SessionLook.SIGH_BEFORE) R.string.bench_sigh_before else R.string.bench_sigh_now)
        }
        BenchChoice(stringResource(R.string.bench_announce), listOf(true, false), look.announce, { onLook(look.copy(announce = it)) }) {
            stringResource(if (it) R.string.bench_on else R.string.bench_off)
        }
        SectionLabel(stringResource(R.string.bench_dark), Modifier.fillMaxWidth().padding(top = AtemDimens.ListGap))
        BenchChoice(stringResource(R.string.bench_dark_hold), listOf(false, true), dark.holdTone, { onDark(dark.copy(holdTone = it)) }) {
            stringResource(if (it) R.string.bench_dark_pulse_tone else R.string.bench_dark_pulse)
        }
        BenchChoice(stringResource(R.string.bench_dark_ending), EndingCue.entries, dark.ending, { onDark(dark.copy(ending = it)) }) {
            stringResource(
                when (it) {
                    EndingCue.OFF -> R.string.bench_off
                    EndingCue.PULSE -> R.string.bench_dark_pulse
                    EndingCue.PULSE_TONE -> R.string.bench_dark_pulse_tone
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_dark_ending_where), listOf(false, true), dark.endingEveryPhase, { onDark(dark.copy(endingEveryPhase = it)) }) {
            stringResource(if (it) R.string.bench_dark_ending_all else R.string.bench_dark_ending_hold)
        }
        Spacer(Modifier.height(AtemDimens.ListGap))
        Text(stringResource(R.string.bench_note), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
    }
}

/** Eine Frage des Prüfstands: Überschrift und die Varianten als Wort-Wahl. */
@Composable
private fun <T> BenchChoice(title: String, options: List<T>, selected: T, onSelect: (T) -> Unit, label: @Composable (T) -> String) {
    val words = options.associateWith { label(it) }
    Column(Modifier.fillMaxWidth().padding(bottom = AtemDimens.ListGap), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
        SectionLabel(title, Modifier.fillMaxWidth())
        ChoiceRow(options = options, selected = selected, onSelect = onSelect, label = { words.getValue(it) }, groupName = null, modifier = Modifier.fillMaxWidth())
    }
}
