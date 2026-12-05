package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.ReminderSettings
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.components.v3.ToggleChipRow
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.tabularFigures
import java.time.DayOfWeek

/**
 * Was die Seite „Erinnerung“ auslöst. [onEnabled] gehört der Schale: Beim Einschalten fragt sie ab Android 13 nach der
 * Benachrichtigung (wie 2.11). [onSystemSettings] öffnet die Android-Einstellungen der App für Benachrichtigungen.
 */
@Immutable
class ErinnerungActions(
    val onBack: () -> Unit,
    val onEnabled: (Boolean) -> Unit,
    val onMinute: (Int) -> Unit,
    val onDay: (DayOfWeek, Boolean) -> Unit,
    val onSystemSettings: () -> Unit,
)

/**
 * Was die Schale über Android weiß: [allowed] – die App darf Benachrichtigungen zeigen (geprüft bei jedem Fortsetzen der
 * Seite); [systemMissing] – „Android-Einstellungen“ fand keine Seite (dann ein Satz statt nichts).
 */
@Immutable
data class ErinnerungSystem(val allowed: Boolean = true, val systemMissing: Boolean = false)

/**
 * Erinnerung (RN-34, Ebene 2 aus den Einstellungen): Schalter „Ans Atmen erinnern“ mit dem Satz, was kommt (etwa zur
 * gewählten Zeit, nichts gezählt). Bei „aus“ stehen Uhrzeit und Tage gesperrt da, mit dem Grund. Sperrt Android die
 * Benachrichtigungen, sagt eine Statuszeile das (RN-42, keine Warnfarbe: nichts ist kaputt) und führt mit
 * „Android-Einstellungen“ hin; die Wahl bleibt. „Uhrzeit · ändern“ öffnet das Blatt „Uhrzeit wählen“ (RN-54), die Tage
 * Mo–So sind Chips (ein Tag bleibt). Unten statisch, wie sie aussieht. Kein Zähler, kein Soll.
 */
@Composable
fun ErinnerungScreen(
    state: ReminderSettings,
    system: ErinnerungSystem,
    actions: ErinnerungActions,
    miniBar: @Composable () -> Unit,
    timeOpenInitially: Boolean = false,
) {
    var timeOpen by rememberSaveable { mutableStateOf(timeOpenInitially) }
    val time = timeText(state.minuteOfDay)
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.erinnerung_title),
            onBack = actions.onBack,
            backDescription = stringResource(R.string.erinnerung_back),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth().padding(bottom = AtemSpace.Group)) {
                Group(Modifier.padding(top = AtemSpace.Row)) {
                    SwitchRow(
                        title = stringResource(R.string.erinnerung_switch),
                        meta = stringResource(R.string.erinnerung_switch_meta),
                        checked = state.enabled,
                        onCheckedChange = actions.onEnabled,
                    )
                    if (state.enabled && !system.allowed) Blocked(system.systemMissing, actions.onSystemSettings)
                    if (!state.enabled) Hint(R.string.erinnerung_locked)
                }
                SectionHeader(stringResource(R.string.erinnerung_time))
                Group {
                    val spoken = stringResource(R.string.erinnerung_time_button_spoken, timeSpoken(state.minuteOfDay))
                    SecondaryButton(
                        text = stringResource(R.string.erinnerung_time_button, time),
                        onClick = { timeOpen = true },
                        enabled = state.enabled,
                        modifier = Modifier.semantics { contentDescription = spoken },
                    )
                    Hint(R.string.erinnerung_time_hint)
                }
                val days = stringResource(R.string.erinnerung_days)
                SectionHeader(days)
                Group {
                    val short = stringArrayResource(R.array.erinnerung_days_short)
                    val long = stringArrayResource(R.array.erinnerung_days_long)
                    ToggleChipRow(
                        options = DayOfWeek.entries,
                        isOn = { it in state.days },
                        onToggle = actions.onDay,
                        label = { short[it.value - 1] },
                        groupName = null,
                        spoken = { long[it.value - 1] },
                        enabled = state.enabled,
                    )
                    Hint(R.string.erinnerung_days_last)
                }
                SectionHeader(stringResource(R.string.erinnerung_preview))
                Group {
                    Preview(time)
                    Hint(R.string.erinnerung_preview_text)
                }
            }
        }
        miniBar()
    }
    if (timeOpen) {
        UhrzeitSheet(
            minuteOfDay = state.minuteOfDay,
            onOk = actions.onMinute,
            onDismiss = { timeOpen = false },
        )
    }
}

/**
 * Android sperrt die Benachrichtigungen (RN-42 „Benachrichtigungen aus“): Statuszeile (eine Ansage, wenn sie erscheint)
 * und der Weg in die Android-Einstellungen; fand Android dafür keine Seite, sagt ein Satz, wo es weitergeht.
 */
@Composable
private fun Blocked(systemMissing: Boolean, onSystemSettings: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        Text(
            stringResource(R.string.erinnerung_blocked),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        val spoken = stringResource(R.string.erinnerung_system_spoken)
        SecondaryButton(stringResource(R.string.erinnerung_system), onClick = onSystemSettings, modifier = Modifier.semantics { contentDescription = spoken })
        if (systemMissing) {
            Text(
                stringResource(R.string.erinnerung_system_missing),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Inhalt einer Gruppe am Textrand ([AtemSpace.TextEdge]), Elemente [AtemSpace.Inner] auseinander; den Kopf trägt [SectionHeader]. */
@Composable
private fun Group(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner), content = content)
}

/** „So sieht sie aus“ (Tafel `.er-vorschau`): Zeichen, „Atemkraft · 08:30“, der Titel – nur zum Ansehen, kein Knopf. */
@Composable
private fun Preview(time: String) {
    val spoken = stringResource(R.string.erinnerung_preview_spoken)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AtemColors.Surface1, MaterialTheme.shapes.medium)
            .padding(horizontal = AtemSpace.Row, vertical = AtemSpace.Inner)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
        verticalAlignment = Alignment.Top,
    ) {
        // Zeichen der App im runden Feld (RN-34 `.er-app`).
        Box(Modifier.size(AtemDimens.AppMarkField).background(AtemColors.Night, CircleShape), contentAlignment = Alignment.Center) {
            Icon(AtemIcons.AppMark, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: die Vorschau hat einen Namen
        }
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
            Text(stringResource(R.string.erinnerung_preview_app, time), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            Text(stringResource(R.string.erinnerung_preview_title), style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
        }
    }
}

/**
 * Blatt „Uhrzeit wählen“ (RN-54) im Raster von 15 min, wie das Datenmodell (`reminder_minute`) und 2.11: die Stunde als
 * Einzelwahl 00–23 (ein Tipp statt bis zu 52 im Stepper von 2.11; K10: eine Abend-Erinnerung in ≤ 6 Tipps), die Minute
 * 00 · 15 · 30 · 45 (große Wahl, damit auch „1“ 48 dp breit bleibt); oben die gewählte Zeit (16 sp wie Text: Das Blatt trägt
 * höchstens vier Größen, Entscheid 2026-12-05). Erst „OK“ übernimmt, „Abbrechen“ und Schließen lassen sie, wie sie war.
 * Gewählt tonal (Fläche und Rand, E-11), damit „OK“ die eine Glut-Fläche bleibt.
 */
@Composable
fun UhrzeitSheet(minuteOfDay: Int, onOk: (Int) -> Unit, onDismiss: () -> Unit) {
    var hour by rememberSaveable { mutableIntStateOf(minuteOfDay / MINUTES_PER_HOUR) }
    var minute by rememberSaveable { mutableIntStateOf(minuteOfDay % MINUTES_PER_HOUR / STEP * STEP) }
    AtemSheet(title = stringResource(R.string.uhrzeit_title), onDismiss = onDismiss) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            val picked = timeSpokenOf(hour, minute)
            Text(
                stringResource(R.string.uhrzeit_now, stringResource(R.string.erinnerung_time_value, hour, minute)),
                style = MaterialTheme.typography.bodyLarge.tabularFigures(),
                color = AtemColors.Text,
                modifier = Modifier.semantics { contentDescription = picked },
            )
            val hourSpoken = hourWords()
            val minuteSpoken = minuteWords()
            val hourName = stringResource(R.string.uhrzeit_hour)
            SectionHeader(hourName)
            ChoiceRow(
                options = (0 until HOURS).toList(),
                selected = hour,
                onSelect = { hour = it },
                label = { twoDigits(it) },
                groupName = hourName,
                spoken = { hourSpoken(it) },
            )
            val minuteName = stringResource(R.string.uhrzeit_minute)
            SectionHeader(minuteName)
            ChoiceRow(
                options = (0 until MINUTES_PER_HOUR step STEP).toList(),
                selected = minute,
                onSelect = { minute = it },
                label = { twoDigits(it) },
                groupName = minuteName,
                spoken = { minuteSpoken(it) },
            )
            Hint(R.string.uhrzeit_hint)
            EvenRow(slots = 2, modifier = Modifier.padding(top = AtemSpace.Inner)) {
                SecondaryButton(stringResource(R.string.einst_cancel), onClick = { sheet.closeThen {} })
                PrimaryButton(stringResource(R.string.uhrzeit_ok), onClick = { sheet.closeThen { onOk(hour * MINUTES_PER_HOUR + minute) } })
            }
        }
    }
}

/** „08:30“. */
@Composable
internal fun timeText(minuteOfDay: Int): String = stringResource(R.string.erinnerung_time_value, minuteOfDay / MINUTES_PER_HOUR, minuteOfDay % MINUTES_PER_HOUR)

/** „8:30 Uhr“ zum Sprechen. */
@Composable
internal fun timeSpoken(minuteOfDay: Int): String = timeSpokenOf(minuteOfDay / MINUTES_PER_HOUR, minuteOfDay % MINUTES_PER_HOUR)

@Composable
private fun timeSpokenOf(hour: Int, minute: Int): String = stringResource(R.string.erinnerung_time_spoken, hour, minute)

/** „8 Uhr“ je Stunde zum Sprechen (A11Y-06: Zeiten ausgeschrieben, nicht „null acht“). */
@Composable
private fun hourWords(): (Int) -> String {
    val words = (0 until HOURS).map { stringResource(R.string.uhrzeit_hour_spoken, it) }
    return { words[it] }
}

/** „0 Minuten“, „15 Minuten“ … je Raster-Minute zum Sprechen. */
@Composable
private fun minuteWords(): (Int) -> String {
    val words = (0 until MINUTES_PER_HOUR step STEP).associateWith { pluralStringResource(R.plurals.uhrzeit_minute_spoken, it, it) }
    return { words.getValue(it) }
}

/** Zweistellig wie auf der Uhr („08“); Ziffern und Nullen, keine Übersetzung nötig. */
private fun twoDigits(value: Int): String = value.toString().padStart(2, '0')

@Composable
private fun Hint(text: Int) {
    Text(stringResource(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}

private const val MINUTES_PER_HOUR = 60
private const val HOURS = 24
private const val STEP = ReminderSettings.STEP_MINUTES
