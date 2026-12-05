package app.atemkraft.ui.raum

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.window.DialogProperties
import app.atemkraft.data.RaumContent
import app.atemkraft.feature.raum.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.OnSurface
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.StillnessLine
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.evidenceWord
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * „Wie ist dir gerade?“ entfaltet (RN-2): Schicht über dem Raum mit dem gewählten Wort im Titel, dem
 * Satz für jetzt und den passenden Übungen als Bänder – ein Tipp beginnt, mit dem Wort für „Vorher:
 * …“. Zu: ✕, Griff, Zurück (die Schicht folgt dem Finger, Predictive Back) oder das Wort noch einmal.
 * „Unter der Form“ öffnet die Tafel, das Wort bleibt gewählt ([onAway]: das Blatt geht nur aus dem Bild und steht beim Rückweg
 * wieder da, UX-Prüfung 2026-12-02, Befund 9).
 */
@Composable
internal fun MoodSheet(state: RaumUiState, actions: RaumActions, onAway: () -> Unit) {
    val mood = state.mood ?: return
    val content = RaumContent.moodFor(mood)
    var toPlate by remember { mutableStateOf(false) }
    AtemSheet(title = stringResource(R.string.raum_you_are, content.word), onDismiss = { if (toPlate) onAway() else actions.onCloseMood() }) {
        val sheet = this
        Text(content.sentence, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        val list = stringResource(R.string.raum_suggestions)
        Column(Modifier.padding(top = AtemSpace.Row).semantics { contentDescription = list }) {
            state.moodOptions.forEach { option ->
                StartBand(
                    option = option,
                    onStart = { sheet.closeThen { actions.onStart(option, mood) } },
                    onUnder = {
                        toPlate = true
                        sheet.closeThen { actions.onOpen(PlaceholderTarget.PLATE, option.key) }
                    },
                )
            }
        }
        SheetFoot(
            onStillness = { sheet.closeThen(actions.onStillness) },
            onAll = { sheet.closeThen { actions.onOpen(PlaceholderTarget.ALL_EXERCISES, null) } },
        )
    }
}

@Composable
private fun SheetFoot(onStillness: () -> Unit, onAll: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = AtemSpace.Inner),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextLink(stringResource(R.string.raum_only_silence), onClick = onStillness)
        TextLink(stringResource(R.string.raum_all_exercises), onClick = onAll)
    }
}

/**
 * „Tut mir gut“ (RN-44): die gemerkten Übungen und die gemerkte Stille als Bänder, ein Tipp beginnt; darunter
 * „Unter der Form“ zur Tafel (das Blatt bleibt offen und steht beim Rückweg wieder da, [onAway]), bei der Stille „Stille
 * einrichten“ (RN-23). Unten der Satz, wo man merkt, und „Alles in Meins ›“ (schließt erst, dann Meins mit allen Markierungen,
 * RN-6).
 */
@Composable
internal fun MarkedSheet(marked: List<StartOption>, actions: RaumActions, onAway: () -> Unit) {
    var toPlate by remember { mutableStateOf(false) }
    AtemSheet(title = stringResource(R.string.raum_marked_title), onDismiss = { if (toPlate) onAway() else actions.onCloseMarked() }) {
        val sheet = this
        Text(stringResource(R.string.raum_marked_intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        val list = stringResource(R.string.raum_marked_list)
        Column(Modifier.padding(top = AtemSpace.Row).semantics { contentDescription = list }) {
            marked.forEach { option ->
                StartBand(
                    option = option,
                    onStart = { sheet.closeThen { actions.onStart(option, null) } },
                    onUnder = if (option.exercise == null) {
                        { sheet.closeThen(actions.onStillness) }
                    } else {
                        {
                            toPlate = true
                            sheet.closeThen { actions.onOpen(PlaceholderTarget.PLATE, option.key) }
                        }
                    },
                )
            }
        }
        Text(
            stringResource(R.string.raum_marked_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.padding(top = AtemSpace.Inner),
        )
        TextLink(stringResource(R.string.raum_marked_all), onClick = { sheet.closeThen { actions.onOpen(PlaceholderTarget.MINE, null) } })
    }
}

/**
 * Band einer Übung zum Beginnen (RN-2 `.wie-band`, RN-44 `.tg-band`): vorn die Rhythmuskurve (Stille:
 * flache Linie, KOMP-04: keine Atemfigur in Listen), Name, Takt in Worten, Dauer und Studienlage, am
 * Ende ▶ – die ganze Zeile beginnt. Darunter „Unter der Form“ zur Tafel.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartBand(option: StartOption, onStart: () -> Unit, onUnder: () -> Unit) {
    val name = optionName(option)
    val evidence = option.evidence
    val begin = if (evidence != null) {
        stringResource(R.string.raum_band_begin_evidence, name, durationSpoken(option), evidenceWord(evidence))
    } else {
        stringResource(R.string.raum_band_begin, name, durationSpoken(option))
    }
    // Der Name ersetzt die Kind-Texte: Der Takt steht deshalb ausgeschrieben mit darin (A11Y-02, A11Y-06).
    val spoken = listOfNotNull(begin, optionSummarySpoken(option)).joinToString(". ")
    Column {
        val rhythm = option.rhythm
        BandRow(
            title = name,
            onClick = onStart,
            meta = optionSummary(option),
            trailing = AtemIcons.Play,
            modifier = Modifier.semantics { contentDescription = spoken },
            leading = when {
                option.exercise == null -> ({ StillnessLine() })
                rhythm != null -> ({ RhythmLine(rhythm) })
                else -> null
            },
            extra = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
                    verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(durationLabel(option), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                    if (evidence != null) EvidenceMark(evidence)
                }
            },
        )
        val under = if (option.exercise == null) stringResource(R.string.raum_stillness_title) else stringResource(R.string.raum_under)
        val underSpoken = if (option.exercise == null) under else stringResource(R.string.raum_under_spoken, name)
        // Im Blatt läuft das Band randlos, sein Text steht am Innenrand des Blatts; der Weg darunter steht an derselben Kante.
        Row(
            Modifier
                .padding(bottom = AtemSpace.Inner)
                .heightIn(min = AtemDimens.MinTouchTarget)
                .clickable(onClick = onUnder, role = Role.Button)
                .semantics { contentDescription = underSpoken },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        ) {
            if (option.exercise != null) {
                Icon(AtemIcons.Up, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: das Wort ist der Name
            }
            Text(under, style = MaterialTheme.typography.bodyLarge.copy(textDecoration = TextDecoration.Underline), color = AtemColors.Text2)
        }
    }
}

/**
 * Sicherheitsfrage vor einer intensiven Übung (MUSTER-06 mit den Texten aus 2.11; RN-17 kommt in
 * Scheibe 3): Warnzeichen, Titel, Hinweise als Warnzeilen (scrollen), „Abbrechen“ und „Verstanden,
 * starten“; außen tippen schließt nicht.
 */
@Composable
internal fun SafetyQuestion(ask: SafetyAsk, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(AtemIcons.Caution, contentDescription = null, tint = AtemColors.Caution) }, // dekorativ: der Titel sagt es
        title = { Text(stringResource(R.string.raum_safety_title), textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                Text(ask.name, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
                ask.cautions.forEach { CautionLine(it) }
            }
        },
        confirmButton = { OnSurface { PrimaryButton(stringResource(R.string.raum_safety_confirm), onClick = onConfirm) } },
        dismissButton = { OnSurface { SecondaryButton(stringResource(R.string.raum_safety_dismiss), onClick = onDismiss) } },
        containerColor = AtemColors.Surface1,
        iconContentColor = AtemColors.Caution,
        titleContentColor = AtemColors.Text,
        textContentColor = AtemColors.Text,
        properties = DialogProperties(dismissOnClickOutside = false),
    )
}

/**
 * Nachfrage bei laufender Übung (RN-22 #konflikt): „Resonanz-Atmung läuft noch“, was Beginnen mit ihr
 * macht (Logbuch-Regel: ab 1 min ein Eintrag), dann „Box-Atmung beginnen“, „Weiter mit
 * Resonanz-Atmung“ (öffnet sie) und „Abbrechen“ (beide bleiben, wie sie sind).
 */
@Composable
internal fun ConflictQuestion(ask: ConflictAsk, actions: RaumActions) {
    val silence = stringResource(R.string.raum_silence)
    val running = ask.running.ifEmpty { silence }
    val next = ask.next.ifEmpty { silence }
    // Läuft die Stille, mit Artikel (RN-25 #5): „Die Stille läuft noch“, „Weiter mit der Stille“.
    val title = if (ask.running.isEmpty()) stringResource(R.string.raum_conflict_title_silence) else stringResource(R.string.raum_conflict_title, running)
    val goOn = if (ask.running.isEmpty()) stringResource(R.string.raum_conflict_continue_silence) else stringResource(R.string.raum_conflict_continue, running)
    AlertDialog(
        onDismissRequest = actions.onDismissConflict,
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            Text(
                if (ask.loggedMinutes != null) {
                    stringResource(R.string.raum_conflict_logged, next, ask.loggedMinutes)
                } else {
                    stringResource(R.string.raum_conflict_not_logged, next)
                },
                style = MaterialTheme.typography.bodyLarge,
                color = AtemColors.Text2,
            )
        },
        confirmButton = {
            OnSurface {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    PrimaryButton(stringResource(R.string.raum_conflict_start, next), onClick = actions.onConfirmConflict, full = true)
                    SecondaryButton(goOn, onClick = actions.onContinueRunning, full = true)
                    TextLink(stringResource(R.string.raum_conflict_cancel), onClick = actions.onDismissConflict, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        containerColor = AtemColors.Surface1,
        titleContentColor = AtemColors.Text,
        textContentColor = AtemColors.Text,
    )
}

/**
 * Schicht „Mehr“ (RN-12): Meins, Wissen, Alle Übungen, Einstellungen (je Name und Satz), Über und unten
 * „Alles bleibt auf diesem Gerät. Kein Konto.“ Ein Tipp schließt erst, dann geht es weiter ([onOpen]). [animateIn] false: Mehr
 * steht beim Rückweg aus einer Seite sofort wieder da (NF6), ohne nach dem Hinausgleiten der Seite noch hereinzugleiten.
 */
@Composable
fun MehrSheet(onDismiss: () -> Unit, onOpen: (PlaceholderTarget) -> Unit, modifier: Modifier = Modifier, animateIn: Boolean = true) {
    AtemSheet(title = stringResource(R.string.raum_more_title), onDismiss = onDismiss, modifier = modifier, animateIn = animateIn) {
        MoreRow(R.string.raum_more_mine, R.string.raum_more_mine_meta) { closeThen { onOpen(PlaceholderTarget.MINE) } }
        MoreRow(R.string.raum_more_knowledge, R.string.raum_more_knowledge_meta) { closeThen { onOpen(PlaceholderTarget.KNOWLEDGE) } }
        MoreRow(R.string.raum_more_all, R.string.raum_more_all_meta) { closeThen { onOpen(PlaceholderTarget.ALL_EXERCISES) } }
        MoreRow(R.string.raum_more_settings, R.string.raum_more_settings_meta) { closeThen { onOpen(PlaceholderTarget.SETTINGS) } }
        MoreRow(R.string.raum_more_about, null) { closeThen { onOpen(PlaceholderTarget.ABOUT) } }
        Row(
            Modifier.fillMaxWidth().padding(top = AtemSpace.Row).semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner, Alignment.CenterHorizontally),
        ) {
            Icon(AtemIcons.Device, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: der Satz trägt es
            Text(stringResource(R.string.raum_more_device), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun MoreRow(@StringRes title: Int, @StringRes meta: Int?, onClick: () -> Unit) {
    BandRow(
        title = stringResource(title),
        meta = meta?.let { stringResource(it) },
        onClick = onClick,
    )
}
