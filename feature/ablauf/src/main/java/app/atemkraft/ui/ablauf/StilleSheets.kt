package app.atemkraft.ui.ablauf

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.domain.BREATH_BEFORE_MAX_MINUTES
import app.atemkraft.domain.GONG_INTERVAL_CHOICES
import app.atemkraft.domain.ToneVolume
import app.atemkraft.feature.ablauf.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.Stepper
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.core.designsystem.R as DesignR

/**
 * „Klang & Stimme“ (RN-24) über „Stille einrichten“: Gong (aus · Start & Ende · regelmäßig, mit „Gong
 * anhören“) und Abstand 3/5/10/15 min, Anleitung (aus · kurze Sätze · Body-Scan), „Vorher atmen“ (aus
 * bis 10 min Resonanz-Atmung), Ende (Mit Gong · Zum Einschlafen), die Zeile „Stimme“ (zu den Stimmen)
 * und „Ton und Welle ›“, unten der Satz zur festen Begleitung der Stille nach dem Atmen (KL-3). Jede
 * Wahl gilt sofort für den Entwurf, ein Bestätigen gibt es nicht. Was nicht geht, bleibt sichtbar, ist
 * gesperrt und sagt warum (KL-5). Was woandershin führt, schließt die Schicht erst ([AtemSheetScope.closeThen]).
 */
@Composable
internal fun KlangSheet(state: StilleUiState, actions: StilleActions, onDismiss: () -> Unit, onTone: () -> Unit, onVoices: () -> Unit) {
    AtemSheet(title = stringResource(R.string.stille_sound), onDismiss = onDismiss) {
        val sheet = this
        // Etwas mehr Luft unter dem Titel: Der Kopf „Gong“ trägt ▶ (48 dp), darunter liegt die Wahl weiter weg (GRUPPENABSTAND).
        Column(Modifier.padding(top = AtemSpace.Inner), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            GongPart(state, actions)
            GuidePart(state, actions)
            BeforePart(state, actions)
            EndPart(state, actions)
        }
        Column(Modifier.padding(top = AtemSpace.Row)) {
            VoiceRow(state) { sheet.closeThen(onVoices) }
            val volume = volumeMeta(state.volume)
            val reverb = stringResource(if (state.gongLong) R.string.stille_reverb_long_meta else R.string.stille_reverb_short_meta)
            val toneSpoken = stringResource(R.string.stille_tone_spoken, volume, reverb)
            BandRow(
                title = stringResource(R.string.stille_tone_row),
                meta = stringResource(R.string.stille_tone_meta, volume, reverb),
                onClick = { sheet.closeThen(onTone) },
                modifier = Modifier.semantics { contentDescription = toneSpoken },
            )
        }
        Text(
            stringResource(R.string.stille_fixed_after),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.padding(top = AtemSpace.Row),
        )
    }
}

@Composable
private fun GongPart(state: StilleUiState, actions: StilleActions) {
    Part {
        val gong = stringResource(R.string.stille_gong)
        // Nicht `first`: Unter dem Titel des Blatts braucht auch der erste Kopf die Luft einer Gruppe (Gate `GRUPPENABSTAND`).
        SectionHeader(gong) {
            ListenButton(state.busy, actions.onPreviewGong)
        }
        if (state.busy) Hint(R.string.stille_busy, quiet = true)
        val words = mapOf(
            StilleGong.OFF to stringResource(R.string.stille_gong_off),
            StilleGong.START_END to stringResource(R.string.stille_gong_ends),
            StilleGong.INTERVAL to stringResource(R.string.stille_gong_interval),
        )
        ChoiceRow(StilleGong.entries, state.gong, actions.onGong, label = { words.getValue(it) }, groupName = gong)
        val interval = state.gong == StilleGong.INTERVAL
        val distance = stringResource(if (interval) R.string.stille_interval else R.string.stille_interval_only)
        Text(distance, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        val minuteWords = GONG_INTERVAL_CHOICES.associateWith { stringResource(R.string.stille_minutes, it) }
        ChoiceRow(
            GONG_INTERVAL_CHOICES,
            state.gongIntervalMin,
            actions.onInterval,
            label = { minuteWords.getValue(it) },
            groupName = distance,
            enabled = { interval },
        )
    }
}

@Composable
private fun GuidePart(state: StilleUiState, actions: StilleActions) {
    Part {
        val guide = stringResource(R.string.stille_guide)
        SectionHeader(guide)
        val words = mapOf(
            StilleGuide.OFF to stringResource(R.string.stille_guide_off),
            StilleGuide.SENTENCES to stringResource(R.string.stille_guide_sentences),
            StilleGuide.BODY_SCAN to stringResource(R.string.stille_guide_body_scan),
        )
        ChoiceRow(
            StilleGuide.entries,
            state.guide,
            actions.onGuide,
            label = { words.getValue(it) },
            groupName = guide,
            enabled = { it == StilleGuide.OFF || state.speechAvailable },
        )
        when {
            !state.speechAvailable -> Reason(R.string.stille_guide_no_voice)
            state.guide == StilleGuide.SENTENCES -> Hint(R.string.stille_guide_sentences_hint)
            state.guide == StilleGuide.BODY_SCAN -> Hint(R.string.stille_guide_body_scan_hint)
            else -> Unit
        }
    }
}

/** „Vorher atmen“: Stepper von aus bis 10 min; die Knöpfe nennen ihr Ziel. */
@Composable
private fun BeforePart(state: StilleUiState, actions: StilleActions) {
    Part {
        SectionHeader(stringResource(R.string.stille_before))
        Hint(R.string.stille_before_hint)
        val minutes = state.config.breathBeforeMinutes
        val less = minutes - 1
        val more = minutes + 1
        Stepper(
            value = if (minutes == 0) stringResource(R.string.stille_before_off) else stringResource(R.string.stille_minutes, minutes),
            valueSpoken = if (minutes == 0) stringResource(R.string.stille_before_off) else pluralStringResource(DesignR.plurals.v3_minutes_spoken, minutes, minutes),
            lessLabel = when {
                minutes == 0 -> stringResource(R.string.stille_before_less_off)
                less == 0 -> stringResource(R.string.stille_before_less_to_off)
                else -> pluralStringResource(DesignR.plurals.v3_less_minute, less, less)
            },
            moreLabel = if (more > BREATH_BEFORE_MAX_MINUTES) {
                pluralStringResource(DesignR.plurals.v3_more_limit, minutes, minutes)
            } else {
                pluralStringResource(DesignR.plurals.v3_more_minute, more, more)
            },
            onLess = { actions.onBreathBefore(less) }.takeIf { minutes > 0 },
            onMore = { actions.onBreathBefore(more) }.takeIf { more <= BREATH_BEFORE_MAX_MINUTES },
        )
    }
}

/** Ende: „Mit Gong“ nur mit Gong, „Zum Einschlafen“ nicht bei „∞ offen“; der Satz darunter sagt, was gilt. */
@Composable
private fun EndPart(state: StilleUiState, actions: StilleActions) {
    Part {
        val end = stringResource(R.string.stille_end)
        SectionHeader(end)
        val words = mapOf(false to stringResource(R.string.stille_end_gong), true to stringResource(R.string.stille_end_sleep))
        ChoiceRow(
            listOf(false, true),
            state.sleepEnding,
            actions.onSleepEnding,
            label = { words.getValue(it) },
            groupName = end,
            enabled = { sleep -> if (sleep) state.sleepAllowed else state.endGongAllowed },
        )
        when {
            !state.endGongAllowed && state.sleepEnding == true -> Reason(R.string.stille_end_no_gong_sleep)
            !state.endGongAllowed -> Reason(R.string.stille_end_no_gong)
            else -> Hint(R.string.stille_end_hint)
        }
    }
}

/** Zeile „Stimme“: die gewählte installierte Stimme, sonst die Sprachausgabe des Geräts, sonst keine – und der Weg zu den Stimmen. */
@Composable
private fun VoiceRow(state: StilleUiState, onOpen: () -> Unit) {
    val system = stringResource(R.string.stille_voice_system)
    val none = stringResource(R.string.stille_voice_none)
    val name = state.voiceName ?: system.takeIf { state.speechAvailable }
    val action = stringResource(if (state.voiceName != null) R.string.stille_voice_other else R.string.stille_voice_get)
    val actionSpoken = stringResource(if (state.voiceName != null) R.string.stille_voice_other_spoken else R.string.stille_voice_get)
    val spoken = stringResource(R.string.stille_voice_spoken, name ?: none, actionSpoken)
    BandRow(
        title = stringResource(R.string.stille_voice),
        meta = name?.let { stringResource(R.string.stille_voice_now, it) } ?: none,
        onClick = onOpen,
        modifier = Modifier.semantics { contentDescription = spoken },
        extra = { Text(action, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2) },
    )
}

/**
 * „Ton und Welle“ aus der Stille (RN-50 #stille): Lautstärke und Gong-Nachhall (mit „Gong anhören“),
 * gespeichert sofort und für Atmen und Stille zugleich (dieselben Schlüssel wie die Einstellungen);
 * „Ton und Vibration“ steht gesperrt mit Grund – die Stille hat keinen Atemtakt. Schließen führt zurück
 * zu „Klang & Stimme“.
 */
@Composable
internal fun StilleToneSheet(state: StilleUiState, actions: StilleActions, onDismiss: () -> Unit) {
    AtemSheet(title = stringResource(R.string.stille_tone_row), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            Hint(R.string.stille_tone_intro)
            if (state.busy) Hint(R.string.stille_busy, quiet = true)
            val volume = stringResource(R.string.stille_volume)
            SectionHeader(volume)
            val loud = mapOf(
                ToneVolume.QUIET to stringResource(R.string.stille_volume_quiet),
                ToneVolume.MEDIUM to stringResource(R.string.stille_volume_medium),
                ToneVolume.LOUD to stringResource(R.string.stille_volume_loud),
            )
            ChoiceRow(ToneVolume.entries, state.volume, actions.onVolume, label = { loud.getValue(it) }, groupName = volume)
            Hint(R.string.stille_volume_hint)
            val reverb = stringResource(R.string.stille_reverb)
            SectionHeader(reverb) {
                ListenButton(state.busy, actions.onPreviewGong)
            }
            val reverbWords = mapOf(false to stringResource(R.string.stille_reverb_short), true to stringResource(R.string.stille_reverb_long))
            ChoiceRow(listOf(false, true), state.gongLong, actions.onGongLong, label = { reverbWords.getValue(it) }, groupName = reverb)
            Hint(R.string.stille_reverb_hint)
            val tone = stringResource(R.string.stille_tone_vibration)
            SectionHeader(tone)
            val toneWords = listOf(
                stringResource(R.string.stille_tone_cues),
                stringResource(R.string.stille_tone_continuous),
                stringResource(R.string.stille_tone_wave),
            )
            ChoiceRow(toneWords, selected = null, onSelect = {}, label = { it }, groupName = tone, enabled = { false })
            Reason(R.string.stille_tone_vibration_reason)
        }
    }
}

/** „Gong anhören“ ▶: gesperrt, solange ein Lauf da ist (das Vorhören schweigt dann), und sagt warum (KL-5). */
@Composable
private fun ListenButton(busy: Boolean, onPreview: () -> Unit) {
    AtemIconButton(
        icon = AtemIcons.Play,
        contentDescription = stringResource(if (busy) R.string.stille_gong_listen_busy else R.string.stille_gong_listen),
        onClick = onPreview,
        enabled = !busy,
    )
}

@Composable
private fun volumeMeta(volume: ToneVolume): String = stringResource(
    when (volume) {
        ToneVolume.QUIET -> R.string.stille_volume_quiet_meta
        ToneVolume.MEDIUM -> R.string.stille_volume_medium_meta
        ToneVolume.LOUD -> R.string.stille_volume_loud_meta
    },
)

/**
 * Eine Gruppe im Blatt: Abschnittskopf ([SectionHeader], die eine Kopf-Art; ab der zweiten Gruppe mit [AtemSpace.Group] Luft
 * darüber), Wahl, Satz untereinander.
 */
@Composable
private fun Part(content: @Composable ColumnScope.() -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        content = content,
    )
}

/** Hinweis unter einer Wahl (`bodyMedium`, [AtemColors.Text2]); [quiet] noch leiser ([AtemColors.Text3]). */
@Composable
private fun Hint(@StringRes text: Int, quiet: Boolean = false) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = if (quiet) AtemColors.Text3 else AtemColors.Text2)
}

/** Grund, warum etwas gesperrt ist (Tafel `.kv-grund`/`.tw-grund`): wie ein Hinweis, aber in [AtemColors.Text]. */
@Composable
private fun Reason(@StringRes text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
}
