package app.atemkraft.ui.uebungen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.feature.uebungen.R
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.ExerciseRow
import app.atemkraft.ui.components.v3.GroupHeader
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.ToggleChipRow
import app.atemkraft.ui.components.v3.TutMirGutMark
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.familyName
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.ListChoiceSelection
import kotlinx.coroutines.delay

/**
 * Was „Alle Übungen“ auslöst. [onOpen] führt zur Tafel einer Übung (bis Scheibe 4 ein ehrlicher Platzhalter;
 * Id und Name), [onStart] beginnt sie über den Raum (Sicherheitsfrage, Nachfrage); [onDaily] öffnet „Muster
 * des Tages“, [onYoga] die Yoga-Lehre, [onMine] Meins.
 */
@Immutable
class UebungenActions(
    val onBack: () -> Unit,
    val onFilter: (ExerciseFilter, Boolean) -> Unit,
    val onResetFilters: () -> Unit,
    val onOrder: (UebungenOrder) -> Unit,
    val onOpen: (String, String) -> Unit,
    val onStart: (String) -> Unit,
    val onDaily: () -> Unit,
    val onYoga: () -> Unit,
    val onMine: () -> Unit,
)

/**
 * „Alle Übungen“ (RN-13, Seitentyp Liste): Kopf mit Zurück („Zurück zu Mehr“ bzw. „Zurück in den Raum“), dann
 * eine Spalte bis [AtemDimens.ContentMaxWidth], mittig (quer ebenso): „Filter“ mit Trefferzahl, drei Chips (UND)
 * und „Mehr in der Yoga-Lehre ›“; ohne Filter „Ordnen nach“ (Familie · Atemform · A–Z) und das Band „Muster des
 * Tages ›“; dann die Gruppen ([UebungenView]) mit Übungszeilen ([ExerciseRow]: Zeile → Tafel, ▶ beginnt); am Fuß
 * die Legende ◉, wenn ein Zeichen dasteht; unten die Mini-Leiste ([miniBar]). Suche und Anlässe folgen (P3).
 *
 * Die Trefferzahl ist die eine Live-Region der Seite (höflich, entprellt um [AtemMotion.SearchStatusSettle]):
 * Ein Filter sagt „4 Übungen“, leer „Keine Übung passt zu allen Filtern.“ Der Scroll-Stand ([listState]) übersteht
 * den Weg zur Tafel und zurück.
 */
@Composable
fun UebungenScreen(
    state: UebungenUiState,
    actions: UebungenActions,
    fromMore: Boolean,
    miniBar: @Composable () -> Unit,
    listState: LazyListState = rememberLazyListState(),
) {
    val view = state.view
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.uebungen_title),
            onBack = actions.onBack,
            backDescription = stringResource(if (fromMore) R.string.uebungen_back_more else R.string.uebungen_back_room),
        )
        val count = if (view.empty) stringResource(R.string.uebungen_count_none) else pluralStringResource(R.plurals.uebungen_count, view.count, view.count)
        val countSpoken = if (view.empty) stringResource(R.string.uebungen_empty) else count
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "filter") { FilterPart(state, actions, count, countSpoken) }
            if (!view.filtering) {
                item(key = "order") { OrderPart(state.order, actions.onOrder) }
                item(key = "daily") {
                    BandRow(
                        title = stringResource(R.string.uebungen_daily),
                        meta = stringResource(if (state.dailyActivating) R.string.uebungen_daily_activating else R.string.uebungen_daily_calm),
                        onClick = actions.onDaily,
                        modifier = Content,
                    )
                }
                if (state.order == UebungenOrder.SHAPE) item(key = "shape-intro") { Lead(stringResource(R.string.uebungen_shape_intro)) }
            } else if (view.yogaOrder && !view.empty) {
                item(key = "yoga-order") { Lead(stringResource(R.string.uebungen_yoga_order)) }
            }
            if (view.empty) item(key = "empty") { EmptyPart(actions.onResetFilters) }
            val sentences = view.filtering || state.order == UebungenOrder.FAMILY
            view.groups.forEach { group -> group(group, sentences, actions) }
            if (view.anyMarked) item(key = "legend") { Legend() }
            item(key = "end") { Spacer(Modifier.height(AtemDimens.SectionGap)) }
        }
        miniBar()
    }
}

/** Jedes Element der Liste: höchstens [AtemDimens.ContentMaxWidth] breit, mittig. */
private val Content = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

/** „Filter“ mit der Zahl (Live-Region), die Chips, „Filter zurücksetzen“ und „Mehr in der Yoga-Lehre ›“. */
@Composable
private fun FilterPart(state: UebungenUiState, actions: UebungenActions, count: String, countSpoken: String) {
    // Eine Ansage je Zustandswechsel: erst, wenn die Zahl kurz stillsteht (mehrere Chips hintereinander).
    var settled by remember { mutableStateOf(countSpoken) }
    LaunchedEffect(countSpoken) {
        delay(AtemMotion.SearchStatusSettle.toLong())
        settled = countSpoken
    }
    val group = stringResource(R.string.uebungen_filter)
    val labels = ExerciseFilter.entries.associateWith { filterLabel(it) }
    Column(
        Content.padding(horizontal = AtemDimens.BandPaddingH).padding(top = AtemDimens.SectionGap, bottom = AtemDimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        SectionLabel(
            text = group,
            status = count,
            statusModifier = Modifier.semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = settled
            },
        )
        ToggleChipRow(
            options = ExerciseFilter.entries,
            isOn = { it in state.filters },
            onToggle = actions.onFilter,
            label = { labels.getValue(it) },
            groupName = group,
            compact = true,
        )
        if (state.filters.isNotEmpty() && !state.view.empty) TextLink(stringResource(R.string.uebungen_reset), onClick = actions.onResetFilters)
        TextLink(stringResource(R.string.uebungen_yoga_link), onClick = actions.onYoga)
    }
}

@Composable
private fun filterLabel(filter: ExerciseFilter): String = stringResource(
    when (filter) {
        ExerciseFilter.SHORT -> R.string.uebungen_filter_short
        ExerciseFilter.NO_HOLD -> R.string.uebungen_filter_no_hold
        ExerciseFilter.YOGA -> R.string.uebungen_filter_yoga
    },
)

/** „Ordnen nach“: Familie · Atemform · A–Z als Wahl mit Glut-Rand (E-11 offen, eine Stelle: `ListChoiceSelection`). */
@Composable
private fun OrderPart(order: UebungenOrder, onOrder: (UebungenOrder) -> Unit) {
    val group = stringResource(R.string.uebungen_order)
    val labels = UebungenOrder.entries.associateWith { orderLabel(it) }
    Column(
        Content.padding(horizontal = AtemDimens.BandPaddingH).padding(top = AtemDimens.GapSmall, bottom = AtemDimens.SectionGap),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        SectionLabel(text = group)
        ChoiceRow(
            options = UebungenOrder.entries,
            selected = order,
            onSelect = onOrder,
            label = { labels.getValue(it) },
            groupName = group,
            selection = ListChoiceSelection,
            compact = true,
        )
    }
}

@Composable
private fun orderLabel(order: UebungenOrder): String = stringResource(
    when (order) {
        UebungenOrder.FAMILY -> R.string.uebungen_order_family
        UebungenOrder.SHAPE -> R.string.uebungen_order_shape
        UebungenOrder.AZ -> R.string.uebungen_order_az
    },
)

/** Satz über einer Liste (Tafel `.su-text`): `bodyMedium`, [AtemColors.Text2]. */
@Composable
private fun Lead(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text2,
        modifier = Content.padding(horizontal = AtemDimens.BandPaddingH).padding(bottom = AtemDimens.GapSmall),
    )
}

/** Leer (RN-42 #filter-leer): ein Satz und ein Weg zurück, wie 2.11. */
@Composable
private fun EmptyPart(onReset: () -> Unit) {
    Column(
        Content.padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        Text(stringResource(R.string.uebungen_empty), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        TextLink(stringResource(R.string.uebungen_reset), onClick = onReset)
    }
}

/** Eine Gruppe: Kopf, Warnsatz (darüber oder darunter), bei Gewohnheiten ihr Satz, die Zeilen, bei eigenen Mustern der Weg nach Meins. */
private fun LazyListScope.group(group: UebungenGroup, sentences: Boolean, actions: UebungenActions) {
    val key = group.key
    item(key = "$key-head") { GroupHead(group) }
    if (group.warningPlace == WarningPlace.ABOVE) item(key = "$key-warn") { Warning(group.warning) }
    if (group.title == GroupTitle.Habits) item(key = "$key-sentence") { Lead(stringResource(R.string.uebungen_habits_sentence)) }
    items(group.items, key = { "$key-${it.id}" }) { item -> ExerciseLine(item, sentences, actions) }
    if (group.warningPlace == WarningPlace.BELOW) item(key = "$key-warn") { Warning(group.warning) }
    if (group.title == GroupTitle.Own) {
        item(key = "$key-mine") {
            TextLink(stringResource(R.string.uebungen_own_more), onClick = actions.onMine, modifier = Content.padding(horizontal = AtemDimens.BandPaddingH))
        }
    }
}

@Composable
private fun GroupHead(group: UebungenGroup) {
    val count = group.items.size
    when (val title = group.title) {
        is GroupTitle.Family -> GroupHeader(familyName(title.family), Content, pluralStringResource(R.plurals.uebungen_count, count, count))
        is GroupTitle.Shape -> GroupHeader(shapeName(title.shape), Content)
        is GroupTitle.Letter -> LetterHead(title.letter)
        GroupTitle.Habits -> GroupHeader(stringResource(R.string.uebungen_habits), Content, pluralStringResource(R.plurals.uebungen_habits_count, count, count))
        GroupTitle.Own -> GroupHeader(stringResource(R.string.uebungen_own), Content, pluralStringResource(R.plurals.uebungen_own_count, count, count))
        GroupTitle.Hits -> Spacer(Content.height(AtemDimens.GapSmall))
    }
}

@Composable
private fun shapeName(shape: BreathShape): String = stringResource(
    when (shape) {
        BreathShape.EVEN -> R.string.uebungen_shape_even
        BreathShape.LONG_EXHALE -> R.string.uebungen_shape_long_exhale
        BreathShape.HOLD -> R.string.uebungen_shape_hold
        BreathShape.STEPS -> R.string.uebungen_shape_steps
        BreathShape.STRONG -> R.string.uebungen_shape_strong
    },
)

/** Buchstabe im Register A–Z (Tafel `.su-buch h3`): klein, fett, leise, als Überschrift; „0–9“ heißt „Ziffern“. */
@Composable
private fun LetterHead(letter: String) {
    val spoken = if (letter == DIGITS_LETTER) stringResource(R.string.uebungen_digits_spoken) else letter
    Text(
        letter,
        style = MaterialTheme.typography.labelSmall,
        color = AtemColors.Text3,
        modifier = Content
            .padding(horizontal = AtemDimens.BandPaddingH)
            .padding(top = AtemDimens.ListGap)
            .semantics {
                heading()
                contentDescription = spoken
            },
    )
}

@Composable
private fun Warning(text: String) {
    CautionLine(text, modifier = Content.padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.GapTiny))
}

@Composable
private fun ExerciseLine(item: UebungItem, sentences: Boolean, actions: UebungenActions) {
    val duration = if (item.startable) durationLabel(item.seconds, item.openEnded) else null
    ExerciseRow(
        title = item.name,
        onOpen = { actions.onOpen(item.id, item.name) },
        modifier = Content,
        sentence = item.sentence.takeIf { sentences || !item.startable },
        duration = duration,
        durationSpoken = if (item.startable) durationSpoken(item.seconds, item.openEnded) else null,
        evidence = item.evidence,
        intense = item.intense,
        ownPattern = item.own,
        marked = item.marked,
        rhythm = item.rhythm,
        onStart = if (item.startable) ({ actions.onStart(item.id) }) else null,
    )
}

/** Fuß (Tafel `.au-fuss`): „◉ hinter dem Namen: Tut mir gut – deine Markierung, keine Bewertung“. */
@Composable
private fun Legend() {
    Band(Content.padding(top = AtemDimens.SectionGap)) {
        Row(
            Modifier.semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        ) {
            TutMirGutMark(inList = true)
            Text(stringResource(R.string.uebungen_legend), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
}
