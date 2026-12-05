package app.atemkraft.ui.meins

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.PatternLore
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.formatDecimal
import app.atemkraft.domain.toFreePattern
import app.atemkraft.feature.meins.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.PlateStartButton
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SaveMark
import app.atemkraft.ui.components.v3.SaveMarkButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.dotLines
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.domain.breathRhythm as freeRhythm

/**
 * Was das Blatt „Muster des Tages“ auslöst. [onReroll] ↻, [onSave] und [onUnsave] (zweiter Tipp nach dem Bestätigen)
 * schreiben im ViewModel; [onTry] beginnt genau das gezeigte Muster (über den Raum), [onUnder] öffnet seine Tafel,
 * [onOwn] „Selbst gestalten ›“ den Editor mit seinen Zahlen. Wege schließen das Blatt erst.
 */
@Immutable
class DailyActions(
    val onDismiss: () -> Unit,
    val onReroll: () -> Unit,
    val onSave: () -> Unit,
    val onUnsave: () -> Unit,
    val onTry: () -> Unit,
    val onUnder: () -> Unit,
    val onOwn: () -> Unit,
)

/**
 * Was das Blatt nach einem Tipp einmal sagt (eine Live-Region je Wechsel): gespeichert, entfernt oder – nach ↻ – das neue
 * Muster mit Namen.
 */
enum class DailyStatus { SAVED, REMOVED, REROLLED }

/**
 * Blatt „Muster des Tages“ (RN-26) über Meins oder „Alle Übungen“ – Schließen führt dorthin zurück, nie in den Raum:
 * - Satz „Jeden Tag ein neues Muster …“ (leise); Karte mit grauer Rhythmuskurve (keine Atemfigur, KOMP-04), Titel nach Stil
 *   und Form („Ruhig ausklingen“, ohne Ziffern) und „heute ruhig“ bzw. „heute sanft aktivierend“; die Werte („12 s je
 *   Atemzug · 5 Atemzüge pro Minute · Bauchatmung, wenn es angenehm ist“) und die Studienlage als Satz.
 * - Gleich darunter „Ausprobieren · 5 min“ in Glut (mit der Stille danach, wenn sie gilt – was dasteht, ist, was läuft): Die
 *   Hauptaktion liegt im ersten Bild, auch auf 360 × 640 (Entscheid des Eigentümers 2026-12-05).
 * - ↻ „Neu würfeln“ und „In „Meins““ (Diskette). Gespeichert ist es eine Anzeige „in „Meins““; ein Tipp darauf fragt
 *   „Entfernen?“ in Warnfarbe, erst der zweite nimmt es heraus (F-03, MUSTER-05). Darunter die Bestätigung („In „Meins“
 *   gespeichert“, Live-Region) bzw. ungespeichert „Morgen kommt ein neues.“ und „Selbst gestalten ›“.
 * - Zuletzt „Unter der Form ›“ zur Tafel des Musters und die Lehre mit ◇ (zuschreibend, nie Studienfarbe).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailySheet(
    state: DailyUiState,
    actions: DailyActions,
    modifier: Modifier = Modifier,
    initialStatus: DailyStatus? = null,
    initialArmed: Boolean = false,
) {
    var status by rememberSaveable { mutableStateOf(initialStatus) }
    var armed by rememberSaveable { mutableStateOf(initialArmed) }
    // Das Muster vor ↻: Die Ansage „Neues Muster: …“ kommt erst, wenn das neue da ist (sonst spräche sie den alten Namen).
    var rolledFrom by rememberSaveable { mutableStateOf<String?>(null) }
    val daily = state.daily
    val spec = daily.spec
    val pattern = spec.toFreePattern()
    val title = state.title
    val seconds = daily.exercise.estimatedTotalSeconds()
    AtemSheet(title = stringResource(R.string.daily_title), onDismiss = actions.onDismiss, modifier = modifier) {
        val sheet = this
        Text(stringResource(R.string.daily_intro), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        Column(Modifier.fillMaxWidth().padding(top = AtemSpace.Row), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.CenterVertically) {
                RhythmLine(pattern.freeRhythm())
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = AtemColors.Text, modifier = Modifier.semantics { heading() })
                    Text(
                        stringResource(if (daily.activating) R.string.daily_active else R.string.daily_calm),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtemColors.Text2,
                    )
                }
            }
            val values = listOfNotNull(
                stringResource(R.string.daily_cycle, pattern.totalSeconds.toDouble().formatDecimal()),
                pluralStringResource(R.plurals.daily_per_minute, perMinuteCount(pattern.breathsPerMinuteText()), pattern.breathsPerMinuteText()),
                stringResource(R.string.daily_belly).takeIf { !daily.activating },
            ).joinToString(DOT_SEPARATOR)
            // Gesprochen ausgeschrieben und ohne „·“ (A11Y-06).
            val valuesSpoken = listOfNotNull(
                stringResource(R.string.daily_cycle_spoken, pattern.totalSeconds.toDouble().formatDecimal()),
                pluralStringResource(R.plurals.daily_per_minute, perMinuteCount(pattern.breathsPerMinuteText()), pattern.breathsPerMinuteText()),
                stringResource(R.string.daily_belly).takeIf { !daily.activating },
            ).joinToString(", ")
            // Über die volle Breite: Unter dem Kopf mit ✕ läuft Fließtext bis zur Inhaltskante (ANATOMIE), auch an Punkten geteilt.
            val measurer = rememberTextMeasurer()
            val style = MaterialTheme.typography.bodyMedium
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                Text(
                    dotLines(values, style, constraints.maxWidth, measurer),
                    style = style,
                    color = AtemColors.Text2,
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = valuesSpoken },
                )
            }
            Text(stringResource(R.string.daily_study), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
        }
        val silence = state.silenceMinutes
        PlateStartButton(
            text = if (silence > 0) stringResource(R.string.daily_try_silence, durationLabel(seconds), silence) else stringResource(R.string.daily_try, durationLabel(seconds)),
            spoken = if (silence > 0) {
                pluralStringResource(R.plurals.daily_try_silence_spoken, silence, silence, title, durationSpoken(seconds))
            } else {
                stringResource(R.string.daily_try_spoken, title, durationSpoken(seconds))
            },
            onClick = { sheet.closeThen(actions.onTry) },
            modifier = Modifier.padding(top = AtemSpace.Row),
        )
        // Nebeneinander, solange beide ganz in eine Zeile passen, sonst untereinander – kein Wort im Knopf auf zwei Zeilen.
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = AtemSpace.Inner),
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        ) {
            val rerollSpoken = stringResource(R.string.daily_reroll_spoken)
            SecondaryButton(
                stringResource(R.string.daily_reroll),
                onClick = {
                    armed = false
                    rolledFrom = spec.toString()
                    status = DailyStatus.REROLLED
                    actions.onReroll()
                },
                icon = AtemIcons.Again,
                modifier = Modifier.semantics { contentDescription = rerollSpoken },
            )
            SaveButton(
                saved = state.saved,
                armed = armed,
                onClick = {
                    when {
                        !state.saved -> {
                            actions.onSave()
                            status = DailyStatus.SAVED
                        }

                        !armed -> armed = true

                        else -> {
                            armed = false
                            status = DailyStatus.REMOVED
                            actions.onUnsave()
                        }
                    }
                },
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = AtemSpace.Inner),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            // Eine Zeile, eine Live-Region: was der letzte Tipp bewirkt hat; ↻ nennt das neue Muster, der erste Tipp auf das
            // gespeicherte Zeichen sagt, was der zweite tut (A11Y-04).
            val rerolled = status == DailyStatus.REROLLED && rolledFrom != spec.toString()
            val note = when {
                armed && state.saved -> stringResource(R.string.daily_armed_status)
                status == DailyStatus.SAVED && state.saved -> stringResource(R.string.daily_saved_status)
                status == DailyStatus.REMOVED && !state.saved -> stringResource(R.string.daily_removed_status)
                rerolled -> stringResource(R.string.daily_rerolled_status, title)
                !state.saved -> stringResource(R.string.daily_tomorrow)
                else -> null
            }
            val told = armed || (status != null && status != DailyStatus.REROLLED) || rerolled
            Text(
                note.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (told) AtemColors.Text else AtemColors.Text2,
                modifier = Modifier.padding(end = AtemSpace.Row).semantics { liveRegion = LiveRegionMode.Polite },
            )
            TextLink(stringResource(R.string.daily_own), onClick = { sheet.closeThen(actions.onOwn) })
        }
        // Was hinter dem Muster steht, nach den Aktionen: Die Hauptaktion liegt im ersten Bild (Entscheid des Eigentümers 2026-12-05).
        Column(Modifier.fillMaxWidth().padding(top = AtemSpace.Row), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            val underSpoken = stringResource(R.string.daily_under_spoken, title)
            TextLink(
                stringResource(R.string.daily_under),
                onClick = { sheet.closeThen(actions.onUnder) },
                modifier = Modifier.semantics { contentDescription = underSpoken },
            )
            val lore = PatternLore.loreFor(spec, PatternOrigin.TODAY)
            LoreMark()
            LoreSection {
                Text(italicSanskrit(lore.teaser), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
        }
    }
}

/** Das Speicherzeichen (RN-26 `.mt-tun`): Wort und Name je Zustand ([SaveMark]). */
@Composable
private fun SaveButton(saved: Boolean, armed: Boolean, onClick: () -> Unit) {
    val mark = when {
        !saved -> SaveMark.UNSAVED
        armed -> SaveMark.ARMED
        else -> SaveMark.SAVED
    }
    val (text, spoken) = when (mark) {
        SaveMark.UNSAVED -> R.string.daily_save to R.string.daily_save_spoken
        SaveMark.SAVED -> R.string.daily_saved to R.string.daily_saved_spoken
        SaveMark.ARMED -> R.string.daily_remove to R.string.daily_remove_spoken
    }
    SaveMarkButton(mark = mark, text = stringResource(text), spoken = stringResource(spoken), onClick = onClick)
}

/** Für die Pluralform: „1“ ist ein Atemzug, alles andere (auch „4,6“) sind Atemzüge. */
private fun perMinuteCount(text: String): Int = if (text == "1") 1 else 2
