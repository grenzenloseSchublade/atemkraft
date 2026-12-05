package app.atemkraft.ui.meins

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import app.atemkraft.domain.Feeling
import app.atemkraft.feature.meins.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.CautionButton
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.InlineConfirm
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.feelingWord
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import java.time.ZoneId
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Blatt „Eintrag“ über dem Logbuch (RN-30): Titel der Name („Resonanz-Atmung, dann Stille“), darunter wann und wie lange
 * („Heute, 21:41 · 15 min“). „Befinden danach“ (mit Wort) bzw. „Befinden setzen“ (ohne) als Radiogruppe der Reihe des
 * Eintrags ([LogLine.scale]: ruhiger · wie vorher · unruhiger, nach aktivierenden Übungen wacher · wie vorher · müder);
 * ein zweiter Tipp auf das gewählte Wort wählt nicht ab (wie 2.11), „Befinden entfernen“ steht nur mit Wort. Ohne Wort
 * der Satz „Ein Tipp setzt es; ändern kannst du es jederzeit.“ Keine Körperzone und kein Vorher-Wort (E-9 offen).
 *
 * „Übung öffnen ›“ führt zur Tafel, beim Eintrag einer Stille zu „Stille einrichten“; ein gelöschtes Muster, das Muster
 * des Tages (heute ein anderes) und ein Entwurf haben keinen Weg. „Eintrag löschen“ (Warnwort mit Eimer, RN-30) klappt die Nachfrage auf, erst
 * „Löschen“ löscht: Das Blatt schließt, dann verschwindet der Eintrag ([onDelete], die Seite sagt „Eintrag gelöscht.“).
 * Jede Änderung gilt sofort; die App rechnet nie mit dem Befinden (SEC-LEGAL-04).
 */
@Composable
internal fun EintragSheet(
    line: LogLine,
    zone: ZoneId,
    onSetFeeling: (Feeling?) -> Unit,
    onDelete: () -> Unit,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    initialDeleteAsk: Boolean = false,
) {
    var deleteAsk by rememberSaveable(line.id) { mutableStateOf(initialDeleteAsk) }
    val feeling = line.entry.feeling
    val words = line.scale.associateWith { feelingWord(it) }
    val title = lineTitle(line)
    AtemSheet(title = stringResource(R.string.entry_title), onDismiss = onDismiss) {
        val sheet = this
        // Kopf wie RN-30 `.eg-kopf`: wann und wie lange, darunter der Name als Überschrift – über die volle Breite und in
        // der größten Rolle, in der jedes Wort ganz bleibt („Resonanz-Atmung“ bei Schrift 2,0, LAYOUT-03).
        val whenSpoken = stringResource(R.string.entry_when_spoken, lineTime(line, zone).second, durationSpoken(line.seconds))
        Text(
            stringResource(R.string.entry_when, lineWhen(line, zone), durationLabel(line.seconds)),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = whenSpoken },
        )
        val spokenTitle = lineTitleSpoken(line)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            Text(
                title,
                style = fittingTitle(title, constraints.maxWidth),
                color = AtemColors.Text,
                modifier = Modifier.fillMaxWidth().semantics {
                    heading()
                    contentDescription = spokenTitle
                },
            )
        }
        // Der eine Abschnittskopf (Entscheid des Eigentümers 2026-12-05): kein Versalien-Label – das Blatt trüge sonst fünf Größen.
        SectionHeader(stringResource(if (feeling != null) R.string.entry_feeling_after else R.string.entry_feeling_set))
        // A11Y-07: „Befinden entfernen“ verschwindet mit dem Tipp; der Fokus geht an die Wort-Reihe (dort hört man „nicht
        // ausgewählt“).
        val cleared = rememberFocusMove()
        ChoiceRow(
            options = line.scale,
            selected = feeling,
            onSelect = { choice -> if (choice != feeling) onSetFeeling(choice) },
            label = { words.getValue(it) },
            groupName = null,
            modifier = Modifier.focusMoveTarget(cleared),
        )
        if (feeling == null) {
            Text(
                stringResource(R.string.entry_feeling_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text2,
                modifier = Modifier.fillMaxWidth().padding(top = AtemSpace.Inner),
            )
        } else {
            TextLink(
                stringResource(R.string.entry_feeling_clear),
                onClick = {
                    onSetFeeling(null)
                    cleared.request()
                },
            )
        }
        when (line.open) {
            LogOpen.PLATE -> ListRow(
                title = stringResource(R.string.entry_open),
                meta = stringResource(R.string.entry_open_meta, line.entry.exerciseName),
                onClick = { sheet.closeThen(onOpen) },
                modifier = Modifier.padding(top = AtemSpace.Row),
            )

            LogOpen.STILLNESS -> ListRow(
                title = stringResource(R.string.entry_stillness),
                onClick = { sheet.closeThen(onOpen) },
                modifier = Modifier.padding(top = AtemSpace.Row),
            )

            null -> Unit
        }
        // Wie RN-30 `.eg-l1`: ein Warnwort mit Eimer, das die Nachfrage auf- und zuklappt (es bleibt stehen, der Fokus auch).
        val askState = stringResource(if (deleteAsk) DesignR.string.v3_expanded else DesignR.string.v3_collapsed)
        CautionButton(
            text = stringResource(R.string.entry_delete),
            onClick = { deleteAsk = !deleteAsk },
            modifier = Modifier.padding(top = AtemSpace.Row).semantics { stateDescription = askState },
        )
        if (deleteAsk) {
            InlineConfirm(
                question = stringResource(R.string.entry_delete_question),
                detail = stringResource(R.string.entry_delete_detail),
                keepText = stringResource(R.string.logbuch_keep),
                confirmText = stringResource(R.string.logbuch_delete),
                onKeep = { deleteAsk = false },
                onConfirm = { sheet.closeThen(onDelete) },
                confirmSpoken = stringResource(R.string.entry_delete_spoken, lineTitleSpoken(line)),
            )
        }
    }
}

/**
 * Die größte Rolle für den Namen im Blatt, in der jedes Wort in [maxWidth] passt: `titleLarge`, bei langen Wörtern und
 * großer Schrift eine M3-Stufe kleiner – nie ein eigener Faktor (TYPO-01). Ein Wort mit Bindestrich gilt als ein Wort.
 */
@Composable
private fun fittingTitle(name: String, maxWidth: Int): TextStyle {
    val typography = MaterialTheme.typography
    val measurer = rememberTextMeasurer()
    val roles = listOf(typography.titleLarge, typography.titleMedium, typography.labelLarge)
    return remember(name, maxWidth, roles, measurer) {
        val words = name.split(' ')
        roles.firstOrNull { role ->
            words.all { measurer.measure(it, role, softWrap = false, maxLines = 1, constraints = Constraints()).size.width <= maxWidth }
        } ?: roles.last()
    }
}
