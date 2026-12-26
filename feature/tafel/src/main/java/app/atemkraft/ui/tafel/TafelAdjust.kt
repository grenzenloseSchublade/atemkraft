package app.atemkraft.ui.tafel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.Mechanics
import app.atemkraft.domain.formatDecimal
import app.atemkraft.feature.tafel.R
import app.atemkraft.playback.engine.AdjustField
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.ui.components.v3.AdjustStepRow
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.PlateStartButton
import app.atemkraft.ui.components.v3.mechanicsSteps
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.components.v3.roundHint
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Blatt „Anpassen“ (RN-16), je Übung gespeichert: Titel „Anpassen“, darunter „<Name> · nur für diese Übung“ (bei
 * Mustern „… dieses Muster“), im Kopf ↺ „Anpassungen zurücksetzen“ (ohne Anpassung gesperrt). Inhalt:
 *
 * - **Dauer** bzw. **Runden** mit „eine Runde: 19 s“ (nicht bei einem Atemzug je Runde);
 *   Über dem Üblichen fragt eine Warnzeile, ob das so gewollt ist – gesperrt wird nichts (Eigentümer 2026-12-26);
 * - **Danach Stille** (Aus oder Minuten; „–“ bei Aus gesperrt) mit „Mit Gong am Anfang und Ende, ohne Stimme.“ –
 *   nicht, wo nach der Übung keine Stille folgen darf (Atmen im Gehen);
 * - **Phasen anpassen** als Aufklapper, nur wo sich Phasen einzeln anpassen lassen und nicht bei Mustern (die
 *   ändern ihre Phasen im Editor): zugeklappt die Phasen in einer Zeile, aufgeklappt Einatmen, Halten, Ausatmen mit
 *   „angepasst“, darunter „Etwa … Atemzüge pro Minute · …“ (ohne eigene Ansage) und die kleine Atemfigur im neuen
 *   Takt (ab Schrift 1,5 weg);
 * - „Bleibt für diese Übung gespeichert.“ und fest unten (Fuß des Blatts) „Beginnen · …“ wie in der Startleiste – schließt
 *   erst das Blatt, dann beginnt es (intensiv über die Sicherheitsfrage der Schale).
 *
 * Eine Ansage je Tipp (A11Y-04): Nur die zuletzt bediente Zeile spricht ihren Wert; nach ↺ spricht der Satz
 * „Anpassungen zurückgesetzt: …“ allein.
 */
@Composable
internal fun AdjustSheet(
    ready: TafelUiState.Ready,
    phasesOpen: Boolean,
    adjust: AdjustCallbacks,
    resetNote: Boolean,
    onDismiss: () -> Unit,
) {
    val adjustment = ready.adjustment ?: return
    val start = ready.view.start ?: return
    val mechanics = ready.view.sections.filterIsInstance<TafelSection.Mechanic>().firstOrNull()?.mechanics
    val name = ready.view.head.name
    val pattern = ready.view.head.kind == TafelKind.PATTERN || ready.view.head.kind == TafelKind.DAILY
    var expanded by rememberSaveable { mutableStateOf(phasesOpen) }
    var spoken by rememberSaveable { mutableStateOf<AdjustField?>(null) }
    val step: (AdjustField, Int) -> Unit = { field, delta ->
        spoken = field
        adjust.onStep(field, delta)
    }
    val (startShown, startSpoken) = startTexts(start, name)
    AtemSheet(
        title = stringResource(R.string.tafel_adjust_title),
        subtitle = stringResource(if (pattern) R.string.tafel_adjust_subtitle_pattern else R.string.tafel_adjust_subtitle, name),
        onDismiss = onDismiss,
        // „Beginnen“ fest unten: im ersten Bild, auch mit aufgeklappten Phasen (Entscheid 6).
        footer = {
            val sheet = this
            PlateStartButton(text = startShown, spoken = startSpoken, onClick = { sheet.closeThen(adjust.onStart) })
        },
        headerAction = {
            AtemIconButton(
                icon = AtemIcons.Reset,
                contentDescription = stringResource(if (adjustment.modified) DesignR.string.v3_adjust_reset else DesignR.string.v3_adjust_reset_none),
                onClick = {
                    spoken = null
                    adjust.onReset()
                },
                enabled = adjustment.modified,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            if (resetNote) {
                resetText(ready)?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            val round = mechanics?.let { roundHint(it) }
            val durationNote = durationNote(adjustment)
            FieldRow(
                field = AdjustField.DURATION,
                label = stringResource(if (adjustment.defaults.roundBased) R.string.tafel_adjust_rounds else R.string.tafel_adjust_duration),
                adjustment = adjustment,
                spoken = spoken,
                onStep = step,
                hint = round,
                note = durationNote,
            )
            durationNote?.let { CautionLine(it) }
            if (adjustment.silenceDefault != null) {
                FieldRow(
                    field = AdjustField.SILENCE,
                    label = stringResource(R.string.tafel_adjust_silence),
                    adjustment = adjustment,
                    spoken = spoken,
                    onStep = step,
                    hint = stringResource(R.string.tafel_adjust_silence_hint).let { it to it },
                )
                Text(stringResource(R.string.tafel_adjust_silence_info), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
            if (adjustment.phasesShown) {
                Disclosure(stringResource(R.string.tafel_adjust_phases), expanded = expanded, onExpandedChange = { expanded = it })
                DisclosureBody(expanded) {
                    listOf(
                        AdjustField.INHALE to R.string.tafel_adjust_inhale,
                        AdjustField.HOLD to R.string.tafel_adjust_hold,
                        AdjustField.EXHALE to R.string.tafel_adjust_exhale,
                    ).forEach { (field, label) ->
                        if (adjustment.value(field) != null) {
                            FieldRow(field, stringResource(label), adjustment, spoken, step)
                        }
                    }
                }
                mechanics?.let { PhasesLine(it, ready, perMinute = expanded) }
                if (adjustment.phasesUnusual) CautionLine(stringResource(R.string.tafel_adjust_long_phases))
            }
            Text(footnote(ready, pattern), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
        }
    }
}

/**
 * Eine Zeile mit Stepper für [field]: Wert sichtbar kurz („10 min“, „8“, „7 s“, „Aus“), gesprochen mit Namen und
 * ausgeschriebener Einheit („Ausatmen: 7 Sekunden, angepasst“); spricht nur, wenn sie zuletzt bedient wurde ([spoken]).
 */
@Composable
private fun FieldRow(
    field: AdjustField,
    label: String,
    adjustment: ExerciseAdjustment,
    spoken: AdjustField?,
    onStep: (AdjustField, Int) -> Unit,
    hint: Pair<String, String>? = null,
    note: String? = null,
) {
    val value = adjustment.value(field) ?: return
    val (shown, plain) = valueTexts(field, value, adjustment.defaults.roundBased)
    // Der Hinweis spricht einmal mit, beim Schritt über das Übliche – nicht bei jedem weiteren Tipp (A11Y-04).
    val valueSpoken = if (note != null && value == adjustment.defaults.usualDuration + 1) stringResource(R.string.tafel_adjust_value_note, plain, note) else plain
    AdjustStepRow(
        label = label,
        value = shown,
        valueSpoken = stringResource(R.string.tafel_adjust_value_spoken, label, valueSpoken),
        lessLabel = stringResource(R.string.tafel_adjust_less, label),
        moreLabel = stringResource(R.string.tafel_adjust_more, label),
        onLess = if (adjustment.canStep(field, -1)) ({ onStep(field, -1) }) else null,
        onMore = if (adjustment.canStep(field, 1)) ({ onStep(field, 1) }) else null,
        hint = hint?.first,
        hintSpoken = hint?.second,
        modified = adjustment.isModified(field),
        announce = spoken == field,
    )
}

/** Frage zur Dauer, wenn sie über dem Üblichen liegt ([ExerciseAdjustment.durationUnusual]); sonst null. */
@Composable
private fun durationNote(adjustment: ExerciseAdjustment): String? = if (adjustment.durationUnusual) {
    stringResource(
        if (adjustment.defaults.roundBased) R.string.tafel_adjust_many_rounds else R.string.tafel_adjust_long_minutes,
        adjustment.defaults.usualDuration,
    )
} else {
    null
}

/** Wert eines Felds sichtbar und gesprochen. */
@Composable
private fun valueTexts(field: AdjustField, value: Int, roundBased: Boolean): Pair<String, String> = when (field) {
    AdjustField.DURATION -> if (roundBased) {
        value.toString() to pluralStringResource(R.plurals.tafel_rounds, value, value)
    } else {
        stringResource(R.string.tafel_value_minutes, value) to pluralStringResource(R.plurals.tafel_minutes_spoken, value, value)
    }

    AdjustField.SILENCE -> if (value == 0) {
        stringResource(R.string.tafel_adjust_silence_off) to stringResource(R.string.tafel_adjust_silence_off_spoken)
    } else {
        stringResource(R.string.tafel_value_minutes, value) to pluralStringResource(R.plurals.tafel_minutes_spoken, value, value)
    }

    AdjustField.INHALE, AdjustField.HOLD, AdjustField.EXHALE ->
        stringResource(R.string.tafel_value_seconds, value) to pluralStringResource(DesignR.plurals.v3_seconds_spoken, value, value)
}

/**
 * Unter „Phasen anpassen“: zugeklappt die Phasen in einer Zeile („4 s ein · 7 s halten · 8 s aus“), aufgeklappt bei
 * einem Atemzug je Runde „Etwa 5,5 Atemzüge pro Minute · ohne Halten“; daneben die kleine Atemfigur im neuen Takt
 * (ab Schrift 1,5 weg). Keine eigene Ansage: Der Stepper-Wert sagt die Änderung.
 */
@Composable
private fun PhasesLine(mechanics: Mechanics, ready: TafelUiState.Ready, perMinute: Boolean) {
    val bpm = mechanics.breathsPerMinute
    val (shown, spoken) = if (perMinute && mechanics.perBreath && bpm != null) {
        val text = stringResource(R.string.tafel_adjust_per_minute, bpm.formatDecimal()) + DOT_SEPARATOR + holdsWord(mechanics.holds)
        text to text
    } else {
        mechanicsSteps(mechanics) ?: return
    }
    val rhythm = ready.view.rhythm
    val withForm = rhythm != null && LocalDensity.current.fontScale < FORM_MAX_FONT_SCALE
    Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner), verticalAlignment = Alignment.CenterVertically) {
        DotText(
            shown,
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.weight(1f).semantics { contentDescription = spoken },
        )
        if (withForm && rhythm != null) {
            val loop = rememberBreathLoop(rhythm)
            BreathForm(ready.formStyle, { loop.value }, size = BreathFormSize.SMALL, rhythm = rhythm)
        }
    }
}

/** „Bleibt für diese Übung gespeichert.“, bei Mustern mit dem Editor, bei intensiven Übungen mit dem Hinweis. */
@Composable
private fun footnote(ready: TafelUiState.Ready, pattern: Boolean): String {
    val base = stringResource(
        when {
            !ready.saves -> R.string.tafel_adjust_not_saved
            pattern -> R.string.tafel_adjust_saved_pattern
            else -> R.string.tafel_adjust_saved
        },
    )
    return if (ready.askFirst) stringResource(R.string.tafel_adjust_ask_first, base) else base
}

/** Ab dieser Schriftgröße steht keine Atemfigur neben der Zeile: Der Platz gehört dem Text (wie am Namen der Tafel). */
private const val FORM_MAX_FONT_SCALE = 1.5f
