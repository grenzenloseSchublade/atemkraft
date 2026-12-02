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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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

/**
 * Prüfstand der Atem-Sitzung (Paket 3, R1 „Ein Atemzug, ein Bild“; nur Debug-Build): Der Eigentümer wählt am Gerät, wie die
 * Atemfigur atmet – Hub, Gestalt des Haltens, Zwischenstand des Seufzers, Vorankündigung –, während eine echte Übung läuft.
 * Die Wahl liegt nur im Speicher dieses Prozesses (nie gespeichert, nicht in der Sicherung); nach der Wahl werden die
 * übrigen Varianten und dieser Prüfstand gelöscht (Paket 5). Die Release-APK hat ein leeres Gegenstück (`src/release`).
 */
private val chosen = mutableStateOf(SessionLook())

/** Das gewählte Aussehen; die Schale gibt es der Figur ([app.atemkraft.ui.components.v3.LocalSessionLook]). */
internal val benchLook: SessionLook get() = chosen.value

/** Eintrag in der Bedienschicht des Vollbilds (Kopf, neben dem Ton). */
internal val sessionBench: (@Composable () -> Unit)? = { SessionBenchEntry() }

/** Knopf „Prüfstand“ im Kopf des Vollbilds; öffnet die Schicht mit den Varianten. */
@Composable
private fun SessionBenchEntry(modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    AtemIconButton(icon = AtemIcons.Adjust, contentDescription = stringResource(R.string.bench_open), onClick = { open = true }, modifier = modifier)
    if (open) SessionBenchSheet(look = chosen.value, onLook = { chosen.value = it }, onDismiss = { open = false })
}

/** Die Varianten je Frage als Wort-Wahl; jede Wahl wirkt sofort auf die laufende Figur hinter der Schicht. */
@Composable
private fun SessionBenchSheet(look: SessionLook, onLook: (SessionLook) -> Unit, onDismiss: () -> Unit) {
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
