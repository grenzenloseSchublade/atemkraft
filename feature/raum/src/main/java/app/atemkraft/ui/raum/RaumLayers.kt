package app.atemkraft.ui.raum

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.DialogProperties
import app.atemkraft.data.RaumContent
import app.atemkraft.feature.raum.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.LinkRows
import app.atemkraft.ui.components.v3.ListRow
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
import app.atemkraft.ui.theme.v3.tabularFigures

/**
 * „Wie ist dir gerade?“ (RN-2; Entscheid des Eigentümers 2026-12-05: Befinden im Raum eingeklappt): Schicht über dem Raum mit den
 * vier Wörtern; ein Wort zeigt darunter den Satz für jetzt (eine höfliche Live-Region) und die passenden Übungen – die Zeile
 * öffnet die Tafel, ▶ beginnt mit dem Wort für „Vorher: …“. Dasselbe Wort noch einmal nimmt es zurück. Zu: ✕, Griff, Zurück
 * (die Schicht folgt dem Finger, Predictive Back). Die Tafel aus einer Zeile lässt das Wort gewählt ([onAway]: das Blatt geht nur
 * aus dem Bild und steht beim Rückweg wieder da, UX-Prüfung 2026-12-02, Befund 9). Unten „Lieber nur Stille“ und „Alle Übungen“.
 */
@Composable
internal fun MoodSheet(state: RaumUiState, actions: RaumActions, onAway: () -> Unit) {
    var toPlate by remember { mutableStateOf(false) }
    val question = stringResource(R.string.raum_how_are_you)
    AtemSheet(title = question, onDismiss = { if (toPlate) onAway() else actions.onCloseMood() }) {
        val sheet = this
        ChoiceRow(
            options = RaumContent.moods.map { it.mood },
            selected = state.mood,
            onSelect = actions.onMood,
            label = { mood -> RaumContent.moodFor(mood).word },
            groupName = question,
            modifier = Modifier.fillMaxWidth(),
        )
        val mood = state.mood
        if (mood != null) {
            Text(
                RaumContent.moodFor(mood).sentence,
                style = MaterialTheme.typography.bodyLarge,
                color = AtemColors.Text,
                modifier = Modifier.padding(top = AtemSpace.Row).semantics { liveRegion = LiveRegionMode.Polite },
            )
            val list = stringResource(R.string.raum_suggestions)
            Column(Modifier.padding(top = AtemSpace.Inner).semantics { contentDescription = list }) {
                state.moodOptions.forEach { option ->
                    StartRow(
                        option = option,
                        onStart = { sheet.closeThen { actions.onStart(option, mood) } },
                        onOpen = {
                            toPlate = true
                            sheet.closeThen { actions.onOpen(PlaceholderTarget.PLATE, option.key) }
                        },
                    )
                }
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
 * „Unter der Form“ (Lasche; Entscheid des Eigentümers 2026-12-05, Raum mit 3 Zielen – Variante a): was unter der Form liegt,
 * eine Ebene tiefer als vorher. „Was hier passiert“ öffnet die Tafel der Übung in der Form (läuft etwas, die der laufenden
 * Übung bzw. „Stille einrichten“, Befund 8; ein Probelauf aus dem Editor hat keine); „Zuletzt“ öffnet die Tafel der zuletzt geübten
 * Übung, ihr ▶ beginnt sie gleich (Countdown); „Tut mir gut“ öffnet die gemerkten (RN-44); „Lieber nur Stille“ öffnet „Stille einrichten“ (RN-23). Jede
 * Zeile nur, wenn es sie gibt. Die Tafel lässt das Blatt offen ([onAway], Befund 9).
 */
@Composable
internal fun UnderSheet(state: RaumUiState, actions: RaumActions, onAway: () -> Unit) {
    var toPlate by remember { mutableStateOf(false) }
    AtemSheet(title = stringResource(R.string.raum_under), onDismiss = { if (toPlate) onAway() else actions.onCloseUnder() }) {
        val sheet = this
        val toTafel: (String) -> Unit = { id ->
            toPlate = true
            sheet.closeThen { actions.onOpen(PlaceholderTarget.PLATE, id) }
        }
        val here = if (state.live == LiveKind.NONE) {
            state.suggestion?.let { s -> optionName(s) to { toTafel(s.key) } }
        } else {
            state.liveUnder?.let { under ->
                val id = under.exerciseId
                if (id == null) stringResource(R.string.raum_silence) to { sheet.closeThen(actions.onStillness) } else under.name to { toTafel(id) }
            }
        }
        here?.let { (name, open) ->
            ListRow(
                title = stringResource(R.string.raum_under_plate),
                meta = name,
                onClick = open,
                spoken = stringResource(R.string.raum_under_plate_spoken, name),
            )
        }
        // Wie „Tut mir gut“ und „Alle Übungen“: Die Zeile öffnet die Tafel (die Stille „Stille einrichten“), ▶ beginnt gleich
        // (Prüfung 2026-12-05: Wiederverwendung = gleiches Verhalten, kein Start aus Versehen über die ganze Zeile).
        state.last?.let { last ->
            val lastId = last.exercise?.let { last.key }
            ListRow(
                title = last.name,
                meta = stringResource(R.string.raum_last_meta, durationLabel(last)),
                onClick = if (lastId == null) ({ sheet.closeThen(actions.onStillness) }) else ({ toTafel(lastId) }),
                spoken = stringResource(R.string.raum_last_row_spoken, last.name, durationSpoken(last)),
                action = {
                    AtemIconButton(
                        AtemIcons.Play,
                        contentDescription = stringResource(R.string.raum_last_spoken, last.name, durationSpoken(last)),
                        onClick = { sheet.closeThen { actions.onStart(last, null) } },
                        tint = AtemColors.Text,
                    )
                },
            )
        }
        val count = state.marked.size
        if (count > 0) {
            ListRow(
                title = stringResource(R.string.raum_marked),
                meta = pluralStringResource(R.plurals.raum_marked_count, count, count),
                onClick = { sheet.closeThen(actions.onOpenMarked) },
                spoken = pluralStringResource(R.plurals.raum_marked_spoken, count, count),
            )
        }
        ListRow(title = stringResource(R.string.raum_only_silence), onClick = { sheet.closeThen(actions.onStillness) })
    }
}

/**
 * „Tut mir gut“ (RN-44): die gemerkten Übungen und die gemerkte Stille als Zeilen – die Zeile öffnet die Tafel (das Blatt bleibt
 * offen und steht beim Rückweg wieder da, [onAway]), bei der Stille „Stille einrichten“ (RN-23); ▶ beginnt. Unten der Satz, wo
 * man merkt, und „Alles in Meins ›“ (schließt erst, dann Meins mit allen Markierungen, RN-6).
 */
@Composable
internal fun MarkedSheet(marked: List<StartOption>, actions: RaumActions, onAway: () -> Unit) {
    var toPlate by remember { mutableStateOf(false) }
    AtemSheet(title = stringResource(R.string.raum_marked_title), onDismiss = { if (toPlate) onAway() else actions.onCloseMarked() }) {
        val sheet = this
        Text(stringResource(R.string.raum_marked_intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        val list = stringResource(R.string.raum_marked_list)
        Column(Modifier.padding(top = AtemSpace.Inner).semantics { contentDescription = list }) {
            marked.forEach { option ->
                StartRow(
                    option = option,
                    onStart = { sheet.closeThen { actions.onStart(option, null) } },
                    onOpen = if (option.exercise == null) {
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
 * Zeile einer Übung zum Beginnen (RN-2 `.wie-band`, RN-44 `.tg-band`; Entscheid des Eigentümers 2026-12-05: Titel und eine
 * Meta-Zeile, wie „Alle Übungen“): vorn die Rhythmuskurve (Stille: flache Linie, KOMP-04: keine Atemfigur in Listen), Name,
 * darunter Dauer und die Punkte der Studienlage; die Zeile öffnet die Tafel ([onOpen], bei der Stille „Stille einrichten“), ▶
 * beginnt ([onStart]). Der Name der Zeile sagt den Takt ausgeschrieben mit (A11Y-02, A11Y-06).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartRow(option: StartOption, onStart: () -> Unit, onOpen: () -> Unit) {
    val name = optionName(option)
    val evidence = option.evidence
    val spoken = listOfNotNull(name, durationSpoken(option), evidence?.let { evidenceWord(it) }, optionSummarySpoken(option)).joinToString(", ")
    val rhythm = option.rhythm
    ListRow(
        title = name,
        onClick = onOpen,
        spoken = spoken,
        leading = when {
            option.exercise == null -> ({ StillnessLine() })
            rhythm != null -> ({ RhythmLine(rhythm) })
            else -> null
        },
        metaContent = {
            Text(durationLabel(option), style = MaterialTheme.typography.bodyMedium.tabularFigures(), color = AtemColors.Text2)
            if (evidence != null) EvidenceMark(evidence)
        },
        action = {
            AtemIconButton(AtemIcons.Play, contentDescription = stringResource(R.string.raum_band_begin, name, durationSpoken(option)), onClick = onStart, tint = AtemColors.Text)
        },
    )
}

/**
 * Sicherheitsfrage vor einer intensiven Übung (MUSTER-06 mit den Texten aus 2.11; RN-17 kommt in
 * Scheibe 3): Titel mit Warnzeichen in einer Zeile (`titleLarge` wie die anderen Dialoge), der Name der Übung, die Hinweise als
 * Warnzeilen dicht untereinander, „Verstanden, starten“ und „Abbrechen“ als Link (Zweitknopf als Text, Entscheid 2026-12-05);
 * außen tippen schließt nicht. Kompakt, damit alle Hinweise auf einem kleinen Telefon ohne Scrollen dastehen (Entscheid 6);
 * reicht es bei großer Schrift nicht, läuft die Liste unten sichtbar aus ([scrollFadeBottom]) – kein Hinweis endet so, als käme
 * nichts mehr (Prüfung 2026-12-05).
 */
@Composable
internal fun SafetyQuestion(ask: SafetyAsk, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner), verticalAlignment = Alignment.CenterVertically) {
                Icon(AtemIcons.Caution, contentDescription = null, tint = AtemColors.Caution) // dekorativ: der Titel sagt es
                Text(stringResource(R.string.raum_safety_title), style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            val scroll = rememberScrollState()
            Column(Modifier.scrollFadeBottom(scroll).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                Text(ask.name, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
                ask.cautions.forEach { CautionLine(it) }
            }
        },
        confirmButton = { OnSurface { PrimaryButton(stringResource(R.string.raum_safety_confirm), onClick = onConfirm) } },
        dismissButton = { OnSurface { TextLink(stringResource(R.string.raum_safety_dismiss), onClick = onDismiss) } },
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
        title = { Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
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
 * Schicht „Mehr“ (RN-12): Stille, Meins, Wissen, Alle Übungen, Einstellungen, Über – je eine Zeile ohne Erklärsatz (Entscheid des
 * Eigentümers 2026-12-05: „Mehr ohne Textwände“; die Seite sagt selbst, was sie ist) – und unten
 * „Alles bleibt auf diesem Gerät. Kein Konto.“ Ein Tipp schließt erst, dann geht es weiter ([onOpen]). [animateIn] false: Mehr
 * steht beim Rückweg aus einer Seite sofort wieder da (NF6), ohne nach dem Hinausgleiten der Seite noch hereinzugleiten.
 */
@Composable
fun MehrSheet(onDismiss: () -> Unit, onOpen: (PlaceholderTarget) -> Unit, modifier: Modifier = Modifier, animateIn: Boolean = true) {
    AtemSheet(title = stringResource(R.string.raum_more_title), onDismiss = onDismiss, modifier = modifier, animateIn = animateIn) {
        // „Stille“ zuerst (Vorschlag E5, Säule „Atmen mündet in Stille“): sonst nur hinter „Wie ist dir gerade?“ und in der Lasche.
        val targets = listOf(
            R.string.raum_silence to PlaceholderTarget.STILLNESS,
            R.string.raum_more_mine to PlaceholderTarget.MINE,
            R.string.raum_more_knowledge to PlaceholderTarget.KNOWLEDGE,
            R.string.raum_more_all to PlaceholderTarget.ALL_EXERCISES,
            R.string.raum_more_settings to PlaceholderTarget.SETTINGS,
            R.string.raum_more_about to PlaceholderTarget.ABOUT,
        ).map { (title, target) -> stringResource(title) to target }
        // Verweis-Zeilen in Regular (Gate `FETT`: fünf fette Titel in einem kleinen Blatt waren über die Hälfte der Zeichen).
        LinkRows(
            items = targets,
            label = { AnnotatedString(it.first) },
            spoken = { it.first },
            onClick = { (_, target) -> closeThen { onOpen(target) } },
        )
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

/**
 * Läuft unten in die Fläche aus ([AtemColors.Surface1]), solange [scroll] noch weiter kann: Eine scrollende Liste in einem Dialog
 * endet sonst sauber nach einem Absatz, und man übersieht, dass noch etwas kommt (Sicherheitsfrage bei großer Schrift).
 */
private fun Modifier.scrollFadeBottom(scroll: ScrollState): Modifier = drawWithContent {
    drawContent()
    if (scroll.canScrollForward) {
        val fade = AtemSpace.Group.toPx()
        drawRect(
            brush = Brush.verticalGradient(0f to Color.Transparent, 1f to AtemColors.Surface1, startY = size.height - fade, endY = size.height),
            topLeft = Offset(0f, size.height - fade),
        )
    }
}
