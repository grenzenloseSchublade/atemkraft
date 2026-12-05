package app.atemkraft.ui.ablauf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.feature.ablauf.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace

/** Testkennung von „Weiter atmen“ in der Frage „Wirklich beenden?“ (Fokus und Vorgabe). */
const val FLOW_ASK_CONTINUE_TAG = "ablauf-frage-weiter"

/** Testkennung von „Beenden“ in der Frage (leise, beendet wirklich). */
const val FLOW_ASK_STOP_TAG = "ablauf-frage-beenden"

/**
 * „Wirklich beenden?“ (G4, Entscheidung 2026-12-02): Beenden hat den Lauf schon pausiert; die Schicht sagt das und was ins
 * Logbuch käme (Logbuch-Regel wie die Nachfrage im Raum), dann „Weiter atmen“ groß und als Vorgabe – mit dem Fokus, damit
 * TalkBack und Tastatur dort landen – und leise „Beenden“. „Weiter atmen“ ([onContinue]) setzt fort; Zurück, Wegtippen, Griff und
 * ✕ ([onDismiss]) stellen den Zustand vor „Beenden“ wieder her (lief die Übung, läuft sie weiter; war sie schon pausiert, bleibt sie
 * es). Ohne Antwort bleibt der Lauf pausiert. Im offenen Halten wartet die Übung, statt zu pausieren – das sagt die Schicht so. Bei
 * intensiven Übungen steht der Satz zum Schwindel darunter (SI-05).
 * Die Schicht trägt `paneTitle` = Titel (AtemSheet); die Ansage „Pausiert“ macht die eine Live-Region des Vollbilds.
 */
@Composable
internal fun StopQuestion(state: AblaufUiState, onContinue: () -> Unit, onDismiss: () -> Unit, onStop: () -> Unit) {
    val silence = state.stage == Stage.SILENCE
    AtemSheet(title = stringResource(R.string.ablauf_ask_stop_title), onDismiss = onDismiss) {
        val keep = remember { FocusRequester() }
        LaunchedEffect(Unit) {
            try {
                keep.requestFocus()
            } catch (_: IllegalStateException) {
                // Ziel noch nicht im Fenster der Schicht: Der Fokus bleibt beim Titel.
            }
        }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(
                    when {
                        silence -> R.string.ablauf_ask_stop_paused_silence
                        state.waiting -> R.string.ablauf_ask_stop_waiting
                        else -> R.string.ablauf_ask_stop_paused
                    },
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = AtemColors.Text2,
                modifier = Modifier.fillMaxWidth(),
            )
            // Intensive Übung (SI-05): derselbe Satz wie im offenen Halten – wer wegen Schwindel beenden will, weiß, was danach hilft.
            if (state.caution && !silence) CautionLine(stringResource(R.string.ablauf_wait_caution), Modifier.fillMaxWidth())
            Text(
                state.stopLoggedMinutes?.let { stringResource(R.string.ablauf_ask_stop_logged, it) } ?: stringResource(R.string.ablauf_ask_stop_not_logged),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton(
                stringResource(if (silence) R.string.ablauf_ask_stop_continue_silence else R.string.ablauf_ask_stop_continue),
                onClick = onContinue,
                full = true,
                modifier = Modifier.focusRequester(keep).testTag(FLOW_ASK_CONTINUE_TAG),
            )
            val spoken = stringResource(if (silence) R.string.ablauf_mini_stop_silence else R.string.ablauf_stop_spoken)
            TextLink(stringResource(R.string.ablauf_stop), onClick = onStop, modifier = Modifier.testTag(FLOW_ASK_STOP_TAG).semantics { contentDescription = spoken })
        }
    }
}
