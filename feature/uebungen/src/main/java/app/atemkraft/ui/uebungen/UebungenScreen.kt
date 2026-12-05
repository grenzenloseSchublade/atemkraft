package app.atemkraft.ui.uebungen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.Situation
import app.atemkraft.feature.uebungen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.ExerciseRow
import app.atemkraft.ui.components.v3.GroupLabel
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SearchPill
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.ToggleChipRow
import app.atemkraft.ui.components.v3.TutMirGutMark
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.familyName
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * Was „Alle Übungen“ auslöst. [onOpen] führt zur Tafel einer Übung (bis Scheibe 4 ein ehrlicher Platzhalter;
 * Id und Name), [onStart] beginnt sie über den Raum (Sicherheitsfrage, Nachfrage); [onDaily] öffnet „Muster
 * des Tages“, [onYoga] die Yoga-Lehre, [onMine] Meins. [onAnlass] wählt einen Anlass oder hebt ihn auf (`null`),
 * [onQuery] bekommt die Eingabe der Suche (nur im Speicher), [onShowFamilies] führt für einen Sprung zur
 * Familie zurück zur ganzen Liste nach Familie (ohne Anlass und Filter).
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
    val onAnlass: (Situation?) -> Unit,
    val onQuery: (String) -> Unit,
    val onShowFamilies: () -> Unit,
)

/**
 * „Alle Übungen“ (RN-13, RN-14, RN-46, Seitentyp Liste): Kopf mit Zurück, dann eine Spalte bis
 * [AtemDimens.ContentMaxWidth], mittig (quer ebenso), oben die Suchpille „Name, Anlass oder Wort“. Darunter einer
 * von drei Zuständen derselben Seite (entweder–oder, wie 2.11):
 *
 * - **Liste:** eine Werkzeugzeile mit zwei leisen Knöpfen (Entscheid des Eigentümers 2026-12-05: „Anlässe/Filter zugeklappt in
 *   einer Werkzeugzeile“): „Anlässe“ öffnet das Blatt mit den sieben Anlässen ([AnlassSheet]), „Filtern und ordnen“ das
 *   Blatt mit „Filter“ – drei Chips, UND – und, ohne Filter, „Ordnen nach“; gilt etwas anderes als „Nach Familie“, sagt eine
 *   leise Zeile darunter, was gilt, mit der Trefferzahl. Dann die Gruppen ([UebungenView]): je Zeile Titel und eine Meta-Zeile,
 *   den Warnsatz einmal je Gruppe; am Ende, ohne Filter, „Muster des Tages ›“, dann „Mehr in der Yoga-Lehre ›“ und die Legende ◉.
 *   Inhalt vor Bedienung (UX-Prüfung 2026-12-02, Befund 15; Entscheid 6 „erstes Bild“): Im ersten Bild stehen schon Übungen.
 * - **Anlass** ([AnlassView], RN-46): die Werkzeugzeile mit „Anlass wählen“ (zum Wechseln), Überschrift = Wort des Anlasses
 *   mit Zahl, der Notruf-Satz vor allem anderen, Begründungssatz, sanfte Übungen, „Kräftig“ mit Warnsatz, Gewohnheiten, „Mehr:
 *   <Familie> ›“, „Muster des Tages ›“ und „Alle Übungen ›“. Filter und Ordnen ruhen.
 * - **Suche** ([SucheView], RN-14): Gruppen „Nach Name“ bzw. „Aus dem Yoga“, „Eigene Muster“, getroffene Familien
 *   (drei Zeilen, „Dazu: …“, „Alle 9 zeigen“), „Passt zum Anlass“; leer „Nichts gefunden“ mit „Vielleicht passt ein
 *   Anlass“ und „Alle Übungen zeigen“. Anlässe, Filter und Ordnen ruhen.
 *
 * Die Eingabe lebt allein in [query] (`rememberTextFieldState`, also `rememberSaveable`, SEC-PRIV-06) und geht nur
 * als Wert ins ViewModel ([UebungenActions.onQuery]). Eine Eingabe hebt den Anlass auf, ein Chip leert die Eingabe.
 * Zurück (System) wie 2.11: Mit Fokus im Feld schließt es nur die Tastatur; sonst leert es Eingabe bzw. Anlass;
 * erst danach verlässt es die Seite. Der Kopf heißt „Zurück zu Alle Übungen“ und leert, solange Suche oder Anlass
 * gelten – eine Eingabe unter drei Buchstaben ist noch keine Suche, dort führt er zurück, wohin sein Name sagt.
 *
 * Eine Live-Region je Zustandswechsel, höflich und entprellt ([AtemMotion.SearchStatusSettle]): die Trefferzahl der
 * Filter (im Blatt, dort wird gefiltert), die Zahl des Anlasses bzw. die Zusammenfassung der Suche ([liveStatus]: sichtbar sofort, angesagt erst,
 * wenn es feststeht). Sprünge setzen den Fokus (KL-13, SA-14, A11Y-07): „Mehr: <Familie> ›“ und „Alle 9 zeigen“
 * führen zur ganzen Liste, scrollen zum Familienkopf und geben ihm den Fokus; „Alle Übungen ›“ springt an den
 * Anfang zu „Anlass wählen“; verschwindet, was getippt wurde („Filter zurücksetzen“, ein Anlass aus Blatt oder Suche),
 * bekommt „Filter“ im Blatt, auf der Seite der Knopf „Filtern und ordnen“ bzw. der Kopf des Anlasses den Fokus. Der
 * Scroll-Stand ([listState]) übersteht Tafel und Zurück.
 */
@Composable
fun UebungenScreen(
    state: UebungenUiState,
    actions: UebungenActions,
    fromMore: Boolean,
    miniBar: @Composable () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    query: TextFieldState = rememberTextFieldState(),
) {
    val view = state.view
    val focusManager = LocalFocusManager.current
    val pillSource = remember { MutableInteractionSource() }
    val pillFocused by pillSource.collectIsFocusedAsState()
    val onQuery by rememberUpdatedState(actions.onQuery)
    LaunchedEffect(query) { snapshotFlow { query.text.toString() }.collect { onQuery(it) } }
    // Eine Eingabe hebt den Anlass auf – nur Eingaben: Leert ein Chip das Feld (clearText), läuft sie nicht.
    val onAnlass by rememberUpdatedState(actions.onAnlass)
    val hasAnlass by rememberUpdatedState(state.anlass != null)
    val onInput = remember { InputTransformation { if (length > 0 && hasAnlass) onAnlass(null) } }
    // Suche oder Anlass gelten (eine Eingabe unter drei Buchstaben ist noch keine Suche): Der Kopf führt zur Liste.
    val inState = view.search != null || state.anlass != null
    val showAll = {
        query.clearText()
        actions.onAnlass(null)
        focusManager.clearFocus()
    }
    BackHandler(enabled = pillFocused || query.text.isNotEmpty() || state.anlass != null) { if (pillFocused) focusManager.clearFocus() else showAll() }

    // Sprung: Schlüssel des Eintrags, der den Fokus bekommt; [Jump.scroll] die Liste scrollt ihn nach oben, sonst
    // nur, wenn er nicht im Bild ist.
    var jump by remember { mutableStateOf<Jump?>(null) }
    var focusKey by remember { mutableStateOf<String?>(null) }
    val jumpFocus = remember { FocusRequester() }
    val toFamily: (BreathingFamily) -> Unit = { family ->
        query.clearText()
        focusManager.clearFocus()
        actions.onShowFamilies()
        jump = Jump(headKey(GroupTitle.Family(family)))
    }
    val toTop: () -> Unit = {
        showAll()
        jump = Jump(ANLAESSE_KEY, entry = TOOLS_KEY)
    }
    val resetFilters: () -> Unit = {
        actions.onResetFilters()
        jump = Jump(FILTER_KEY, scroll = false, entry = TOOLS_KEY)
    }
    var filterOpen by rememberSaveable { mutableStateOf(false) }
    var anlassOpen by rememberSaveable { mutableStateOf(false) }

    val entries = remember(state) { entriesOf(state) }
    val currentEntries by rememberUpdatedState(entries)
    val reduceMotion = rememberReduceMotion()
    LaunchedEffect(jump) {
        val target = jump ?: return@LaunchedEffect
        // Erst, wenn das Ziel dasteht (etwa die ganze Liste, nachdem Anlass und Filter aufgehoben sind).
        val index = snapshotFlow { currentEntries.indexOfFirst { it.key == target.entry } }.first { it >= 0 }
        focusKey = target.key
        val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == index }
        when {
            !target.scroll && visible -> Unit
            reduceMotion -> listState.scrollToItem(index)
            else -> listState.animateScrollToItem(index)
        }
        withFrameNanos {}
        try {
            jumpFocus.requestFocus()
        } catch (_: IllegalStateException) {
            // Kopf (noch) nicht zusammengesetzt: Der Fokus bleibt, wo er ist.
        }
        jump = null
    }

    val live = settledStatus(statusOf(state), state.loaded)
    val scope = Scope(
        state = state,
        actions = actions,
        query = query,
        pillSource = pillSource,
        onInput = onInput,
        live = live,
        focusKey = focusKey,
        jumpFocus = jumpFocus,
        toFamily = toFamily,
        toTop = toTop,
        resetFilters = resetFilters,
        toAnlass = { jump = Jump(ANLASS_HEAD_KEY, scroll = false) },
        clearFocus = { focusManager.clearFocus() },
        openFilters = {
            focusManager.clearFocus()
            filterOpen = true
        },
        openAnlaesse = {
            focusManager.clearFocus()
            anlassOpen = true
        },
    )

    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.uebungen_title),
            onBack = { if (inState) showAll() else actions.onBack() },
            backDescription = stringResource(
                when {
                    inState -> R.string.uebungen_back_all
                    fromMore -> R.string.uebungen_back_more
                    else -> R.string.uebungen_back_room
                },
            ),
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(entries, key = { it.key }, contentType = { it::class }) { entry -> scope.EntryContent(entry) }
        }
        miniBar()
    }
    // Nur in der Liste (Anlass und Suche lassen Filter und Ordnen ruhen).
    if (filterOpen && view.anlass == null && view.search == null) FilterSheet(scope, onDismiss = { filterOpen = false })
    // Ohne Suche (die lässt Anlässe ruhen; „Vielleicht passt ein Anlass“ zeigt sie in der Seite).
    if (anlassOpen && view.search == null) AnlassSheet(scope, onDismiss = { anlassOpen = false })
}

/** Schlüssel der Werkzeugzeile (Eintrag mit „Anlass wählen“ und „Filtern und ordnen“). */
private const val TOOLS_KEY = "tools"

/** Fokus-Ziel „Anlass wählen“ in der Werkzeugzeile (nach „Alle Übungen ›“). */
private const val ANLAESSE_KEY = "anlaesse"

/** Fokus-Ziel „Filtern und ordnen“ in der Werkzeugzeile (nach „Filter zurücksetzen“ auf der Seite). */
private const val FILTER_KEY = "filter"

/** Schlüssel des Kopfs eines gewählten Anlasses (Ziel nach der Wahl aus der Suche). */
private const val ANLASS_HEAD_KEY = "anlass-head"

/**
 * Ein Sprung: [key] bekommt den Fokus, [entry] ist der Eintrag, in dem es steht (ab Werk derselbe); mit [scroll] steht er danach
 * oben, sonst scrollt die Liste nur, wenn er nicht im Bild ist.
 */
private data class Jump(val key: String, val scroll: Boolean = true, val entry: String = key)

/** Schlüssel des Kopfs einer Gruppe der ganzen Liste (Ziel eines Sprungs zur Familie). */
private fun headKey(title: GroupTitle) = "head-$title"

/** Jedes Element der Liste: höchstens [AtemDimens.ContentMaxWidth] breit, mittig. */
private val Content = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

/** Innen bündig mit den Zeilen (Tafel 20 dp). */
private val Inset = Content.padding(horizontal = AtemSpace.TextEdge)

/** Gruppen der Suche (RN-14): ihr Label und ihre Zahl. */
private enum class SearchGroup { NAMES, YOGA, OWN, ANLASS }

/** Ein Eintrag der Spalte; [key] ist stabil, damit Tafel, Zurück und Neuerstellen die Stelle halten. */
private sealed interface Entry {
    val key: String

    data object Search : Entry {
        override val key = "search"
    }

    /** Die Werkzeugzeile: „Anlass wählen“ und, mit [filters], „Filtern und ordnen“ (beide öffnen ein Blatt). */
    data class Tools(val filters: Boolean) : Entry {
        override val key = TOOLS_KEY
    }

    data class Daily(override val key: String) : Entry

    /** Satz über einer Liste in `Text2`; [res] ein Satz der Seite, sonst [text] aus den Inhalten. */
    data class Lead(override val key: String, val res: Int = 0, val text: String = "") : Entry

    data object EmptyFilter : Entry {
        override val key = "empty"
    }

    data class Head(val group: UebungenGroup) : Entry {
        override val key = headKey(group.title)
    }

    data class Warning(override val key: String, val text: String) : Entry

    data class Row(override val key: String, val item: UebungItem) : Entry

    data object OwnMore : Entry {
        override val key = "own-more"
    }

    /** Legende am Fuß: immer die Studienpunkte, ◉ nur, wenn etwas gemerkt ist ([marked]). */
    data class Legend(val marked: Boolean) : Entry {
        override val key = "legend"
    }

    data object End : Entry {
        override val key = "end"
    }

    data class AnlassHead(val anlass: AnlassView) : Entry {
        override val key = ANLASS_HEAD_KEY
    }

    /** Leise Unterüberschrift („Sanft“, „Kräftig“). */
    data class Label(override val key: String, val res: Int) : Entry

    data class Habits(override val key: String) : Entry

    data class MoreFamily(val family: BreathingFamily) : Entry {
        override val key = "more-family"
    }

    data object AllLink : Entry {
        override val key = "all-link"
    }

    data object YogaLink : Entry {
        override val key = "yoga-link"
    }

    /** Kopf einer Gruppe der Suche mit [count] Übungen und [habits] Gewohnheiten; der erste trägt die Live-Region ([status]). */
    data class SearchHead(override val key: String, val group: SearchGroup, val count: Int, val status: Boolean, val habits: Int = 0) : Entry

    data class FamilyHead(override val key: String, val hit: FamilyHit, val status: Boolean) : Entry

    data class FamilyMore(override val key: String, val hit: FamilyHit) : Entry

    data class AnlassBand(override val key: String, val hit: AnlassHit) : Entry

    data class Hints(val digits: Boolean, val own: Boolean) : Entry {
        override val key = "hints"
    }

    data object NoHits : Entry {
        override val key = "no-hits"
    }

    data object Maybe : Entry {
        override val key = "maybe"
    }

    data object ShowAll : Entry {
        override val key = "show-all"
    }
}

/** Die Einträge des Zustands, in der Reihenfolge der Tafeln (RN-13, RN-14, RN-46). */
private fun entriesOf(state: UebungenUiState): List<Entry> = buildList {
    val view = state.view
    add(Entry.Search)
    val anlass = view.anlass
    val search = view.search
    when {
        anlass != null -> {
            add(Entry.Tools(filters = false))
            add(Entry.AnlassHead(anlass))
            anlass.leadWarning?.let { add(Entry.Warning("anlass-lead-warn", it)) }
            add(Entry.Lead("anlass-rationale", text = anlass.rationale))
            if (anlass.strong.isNotEmpty()) add(Entry.Label("anlass-gentle", R.string.uebungen_anlass_gentle))
            anlass.gentle.forEach { add(Entry.Row("anlass-${it.id}", it)) }
            if (anlass.strong.isNotEmpty()) {
                add(Entry.Label("anlass-strong", R.string.uebungen_anlass_strong))
                anlass.strongWarning?.let { add(Entry.Warning("anlass-strong-warn", it)) }
                anlass.strong.forEach { add(Entry.Row("anlass-strong-${it.id}", it)) }
            }
            if (anlass.habits.isNotEmpty()) {
                add(Entry.Habits("anlass-habits"))
                anlass.habits.forEach { add(Entry.Row("anlass-habit-${it.id}", it)) }
            }
            anlass.moreFamily?.let { add(Entry.MoreFamily(it)) }
            add(Entry.Daily("daily-after"))
            add(Entry.AllLink)
        }

        search != null && search.empty -> {
            add(Entry.NoHits)
            add(Entry.Maybe)
            add(Entry.ShowAll)
        }

        search != null -> {
            var first = true
            fun status() = first.also { first = false }
            if (search.names.isNotEmpty()) {
                val habits = search.names.count { !it.startable }
                add(Entry.SearchHead("status", if (search.yoga) SearchGroup.YOGA else SearchGroup.NAMES, search.names.size - habits, status(), habits))
                if (search.yoga) {
                    add(Entry.Lead("search-yoga-order", R.string.uebungen_yoga_order))
                    add(Entry.YogaLink)
                }
                search.names.forEach { add(Entry.Row("name-${it.id}", it)) }
            }
            if (search.own.isNotEmpty()) {
                add(Entry.SearchHead(if (first) "status" else "own-head", SearchGroup.OWN, search.own.size, status()))
                search.own.forEach { add(Entry.Row("own-${it.id}", it)) }
            }
            search.families.forEach { hit ->
                val key = "family-${hit.family.name}"
                add(Entry.FamilyHead(if (first) "status" else "$key-head", hit, status()))
                hit.warning?.let { add(Entry.Warning("$key-warn", it)) }
                hit.items.forEach { add(Entry.Row("$key-${it.id}", it)) }
                if (hit.more.isNotEmpty()) add(Entry.FamilyMore("$key-more", hit))
            }
            if (search.anlaesse.isNotEmpty()) {
                add(Entry.SearchHead(if (first) "status" else "anlass-hits", SearchGroup.ANLASS, search.anlaesse.size, status()))
                search.anlaesse.forEach { add(Entry.AnlassBand("hit-${it.situation.name}", it)) }
            }
            add(Entry.Hints(digits = search.digits, own = search.own.isNotEmpty()))
        }

        else -> {
            add(Entry.Tools(filters = true))
            if (view.filtering && view.yogaOrder && !view.empty) add(Entry.Lead("yoga-order", R.string.uebungen_yoga_order))
            if (view.empty) add(Entry.EmptyFilter)
            view.groups.forEach { group ->
                val key = group.key
                add(Entry.Head(group))
                if (group.warningPlace == WarningPlace.ABOVE) add(Entry.Warning("$key-warn", group.warning))
                if (group.title == GroupTitle.Habits) add(Entry.Lead("$key-sentence", R.string.uebungen_habits_sentence))
                group.items.forEach { add(Entry.Row("$key-${it.id}", it)) }
                if (group.warningPlace == WarningPlace.BELOW) add(Entry.Warning("$key-warn", group.warning))
                if (group.title == GroupTitle.Own) add(Entry.OwnMore)
            }
            // „Muster des Tages ›“ und der Weg in die Yoga-Lehre stehen am Ende: erst der Inhalt, dann, was weiterführt.
            if (!view.filtering) add(Entry.Daily("daily"))
            add(Entry.YogaLink)
            add(Entry.Legend(marked = view.anyMarked))
        }
    }
    add(Entry.End)
}

/** Zu welchem Zustand eine Ansage gehört; ein Knoten der Live-Region trägt nur die Ansage seines Zustands. */
private enum class LiveKind { LIST, ANLASS, SEARCH, NO_HITS }

/**
 * Die eine Live-Region des Zustands: [kind] und was sie sagt ([text]) – Trefferzahl der Filter, Zahl des Anlasses,
 * Zusammenfassung der Suche oder „Nichts gefunden“.
 */
@Immutable
private data class LiveStatus(val kind: LiveKind, val text: String)

/** Was die Live-Region des Zustands sagt (siehe [LiveStatus]). */
@Composable
private fun statusOf(state: UebungenUiState): LiveStatus {
    val view = state.view
    val anlass = view.anlass
    val search = view.search
    return when {
        anlass != null -> LiveStatus(LiveKind.ANLASS, "${anlass.label}, ${anlassCount(anlass.exerciseCount, anlass.habits.size)}")

        search != null && search.empty -> LiveStatus(LiveKind.NO_HITS, stringResource(R.string.uebungen_search_none))

        search != null -> LiveStatus(
            LiveKind.SEARCH,
            buildList {
                if (search.names.isNotEmpty()) {
                    val habits = search.names.count { !it.startable }
                    add(part(searchLabel(if (search.yoga) SearchGroup.YOGA else SearchGroup.NAMES), searchCount(SearchGroup.NAMES, search.names.size - habits, habits)))
                }
                if (search.own.isNotEmpty()) add(part(searchLabel(SearchGroup.OWN), searchCount(SearchGroup.OWN, search.own.size)))
                search.families.forEach { add(part(familyName(it.family), familyCount(it.total))) }
                if (search.anlaesse.isNotEmpty()) add(part(searchLabel(SearchGroup.ANLASS), searchCount(SearchGroup.ANLASS, search.anlaesse.size)))
            }.joinToString(", "),
        )

        view.empty -> LiveStatus(LiveKind.LIST, stringResource(R.string.uebungen_empty))

        else -> LiveStatus(LiveKind.LIST, filterCount(view.count, view.ownCount))
    }
}

/** Trefferzahl der Filter: „4 Übungen“, mit passenden eigenen Mustern „4 Übungen · 1 Muster“ oder nur „1 Muster“. */
@Composable
private fun filterCount(exercises: Int, own: Int): String = listOfNotNull(
    pluralStringResource(R.plurals.uebungen_count, exercises, exercises).takeIf { exercises > 0 || own == 0 },
    pluralStringResource(R.plurals.uebungen_own_count, own, own).takeIf { own > 0 },
).joinToString(DOT_SEPARATOR)

@Composable
private fun part(label: String, count: String) = stringResource(R.string.uebungen_status_part, label, count)

/**
 * Die Ansage, erst wenn sie [AtemMotion.SearchStatusSettle] lang feststeht: Beim Tippen spricht die Live-Region
 * nicht je Buchstabe, und „Nichts gefunden“ blitzt nicht mitten im Wort auf (wie 2.11). Beim Öffnen und sobald die
 * gespeicherten Werte gelesen sind ([loaded]) gilt sie sofort: keine Ansage, die Seite sagt ihr Name.
 */
@Composable
private fun settledStatus(status: LiveStatus, loaded: Boolean): LiveStatus {
    var settled by remember(loaded) { mutableStateOf(status) }
    LaunchedEffect(status, loaded) {
        delay(AtemMotion.SearchStatusSettle.toLong())
        settled = status
    }
    return settled
}

/** Zahl eines Anlasses: „2 Übungen“ oder „2 Übungen · 2 Gewohnheiten“ (auch die Treffer nach Name). */
@Composable
private fun anlassCount(exercises: Int, habits: Int): String {
    val count = pluralStringResource(R.plurals.uebungen_count, exercises, exercises)
    return if (habits == 0) count else count + DOT_SEPARATOR + pluralStringResource(R.plurals.uebungen_habits_plain, habits, habits)
}

/** „Familie · 9 Übungen“ (RN-14 #s-fam). */
@Composable
private fun familyCount(total: Int): String = stringResource(R.string.uebungen_search_family) + DOT_SEPARATOR + pluralStringResource(R.plurals.uebungen_count, total, total)

@Composable
private fun searchLabel(group: SearchGroup): String = stringResource(
    when (group) {
        SearchGroup.NAMES -> R.string.uebungen_search_names
        SearchGroup.YOGA -> R.string.uebungen_search_yoga
        SearchGroup.OWN -> R.string.uebungen_own
        SearchGroup.ANLASS -> R.string.uebungen_search_anlass
    },
)

@Composable
private fun searchCount(group: SearchGroup, count: Int, habits: Int = 0): String = when (group) {
    SearchGroup.NAMES, SearchGroup.YOGA -> if (count == 0) pluralStringResource(R.plurals.uebungen_habits_plain, habits, habits) else anlassCount(count, habits)
    SearchGroup.OWN -> pluralStringResource(R.plurals.uebungen_own_count, count, count)
    SearchGroup.ANLASS -> pluralStringResource(R.plurals.uebungen_search_anlass_count, count, count)
}

/** Ziel eines Sprungs mit Schlüssel [key]: Fokus erst nach dem Scrollen (der Kopf muss zusammengesetzt sein). */
private fun Modifier.jumpTarget(scope: Scope, key: String): Modifier = if (key == scope.focusKey) focusRequester(scope.jumpFocus).focusable() else this

/**
 * Trägt die Live-Region des Zustands [kind] ([live] = die feststehende Ansage): Der sichtbare Text wechselt sofort,
 * für TalkBack zählt allein die Ansage (`clearAndSetSemantics`) – so ändert sich der Knoten einmal je Zustandswechsel,
 * nicht je Buchstabe oder Tipp, und spricht dann einmal (höflich). Gehört die Ansage noch zu einem anderen Zustand
 * (der Knoten ist eben erst erschienen), ist er bis dahin stumm. [heading]: der Knoten ist zugleich Überschrift.
 */
private fun Modifier.liveStatus(live: LiveStatus, kind: LiveKind, heading: Boolean = false): Modifier {
    val properties: SemanticsPropertyReceiver.() -> Unit = {
        liveRegion = LiveRegionMode.Polite
        if (heading) heading()
        if (live.kind == kind) contentDescription = live.text
    }
    return clearAndSetSemantics(properties) // Abweichung A11Y-02: die Ansage ist der sichtbare Text, erst wenn er feststeht
}

/** Was die Einträge zum Zeichnen brauchen: Zustand, Wege, Feld, die Live-Region und das Ziel eines Sprungs. */
private class Scope(
    val state: UebungenUiState,
    val actions: UebungenActions,
    val query: TextFieldState,
    val pillSource: MutableInteractionSource,
    val onInput: InputTransformation,
    val live: LiveStatus,
    val focusKey: String?,
    val jumpFocus: FocusRequester,
    val toFamily: (BreathingFamily) -> Unit,
    val toTop: () -> Unit,
    val resetFilters: () -> Unit,
    val toAnlass: () -> Unit,
    val clearFocus: () -> Unit,
    val openFilters: () -> Unit,
    val openAnlaesse: () -> Unit,
) {

    /**
     * Ein Chip wählt den Anlass und leert die Eingabe (die Tastatur schließt); ein zweiter Tipp hebt ihn auf. Aus dem Blatt
     * oder der Suche (Band, „Vielleicht passt ein Anlass“) verschwindet, was getippt wurde: Der Kopf des Anlasses bekommt den Fokus.
     */
    fun choose(situation: Situation, on: Boolean) {
        if (on) query.clearText()
        clearFocus()
        actions.onAnlass(if (on) situation else null)
        if (on) toAnlass()
    }
}

@Composable
private fun Scope.EntryContent(entry: Entry) {
    when (entry) {
        Entry.Search -> SearchPill(
            state = query,
            placeholder = stringResource(R.string.uebungen_search_placeholder),
            label = stringResource(R.string.uebungen_search_label),
            modifier = Inset.padding(top = AtemSpace.Inner),
            interactionSource = pillSource,
            inputTransformation = onInput,
        )

        is Entry.Tools -> ToolsPart(entry.filters)

        is Entry.Daily -> BandRow(
            title = stringResource(R.string.uebungen_daily),
            meta = stringResource(if (state.dailyActivating) R.string.uebungen_daily_activating else R.string.uebungen_daily_calm),
            onClick = actions.onDaily,
            modifier = Content.padding(top = AtemSpace.Inner),
        )

        is Entry.Lead -> Lead(if (entry.res != 0) stringResource(entry.res) else entry.text)

        Entry.EmptyFilter -> EmptyPart(resetFilters)

        is Entry.Head -> GroupHead(entry.group)

        is Entry.Warning -> CautionLine(entry.text, modifier = Inset.padding(vertical = AtemSpace.Tight))

        is Entry.Row -> ExerciseLine(entry.item, actions)

        Entry.OwnMore -> StartLink(stringResource(R.string.uebungen_own_more), onClick = actions.onMine, modifier = Inset)

        is Entry.Legend -> Legend(entry.marked)

        Entry.End -> Spacer(Modifier.height(AtemSpace.Group))

        is Entry.AnlassHead -> SectionHeader(
            title = entry.anlass.label,
            modifier = Content.padding(top = AtemSpace.Inner),
            titleModifier = Modifier.jumpTarget(this, ANLASS_HEAD_KEY),
            count = anlassCount(entry.anlass.exerciseCount, entry.anlass.habits.size),
            countModifier = Modifier.liveStatus(live, LiveKind.ANLASS),
        )

        is Entry.Label -> SubHead(stringResource(entry.res), Inset.padding(top = AtemSpace.Row))

        is Entry.Habits -> Column(Content) {
            SectionHeader(stringResource(R.string.uebungen_habits), Modifier.padding(top = AtemSpace.Inner))
            Lead(stringResource(R.string.uebungen_anlass_habits_sentence))
        }

        is Entry.MoreFamily -> StartLink(
            stringResource(R.string.uebungen_more_family, familyName(entry.family)),
            onClick = { toFamily(entry.family) },
            modifier = Inset.padding(top = AtemSpace.Inner),
        )

        Entry.AllLink -> StartLink(stringResource(R.string.uebungen_all_link), onClick = toTop, modifier = Inset)

        Entry.YogaLink -> StartLink(stringResource(R.string.uebungen_yoga_link), onClick = actions.onYoga, modifier = Inset.padding(top = AtemSpace.Inner))

        is Entry.SearchHead -> GroupLabel(
            text = searchLabel(entry.group),
            modifier = Inset.padding(top = AtemSpace.Group, bottom = AtemSpace.Tight),
            status = searchCount(entry.group, entry.count, entry.habits),
            statusModifier = if (entry.status) Modifier.liveStatus(live, LiveKind.SEARCH) else Modifier,
        )

        is Entry.FamilyHead -> SectionHeader(
            title = familyName(entry.hit.family),
            modifier = Content.padding(top = AtemSpace.Inner),
            count = familyCount(entry.hit.total),
            countModifier = if (entry.status) Modifier.liveStatus(live, LiveKind.SEARCH) else Modifier,
        )

        is Entry.FamilyMore -> FamilyMore(entry.hit) { toFamily(entry.hit.family) }

        is Entry.AnlassBand -> BandRow(
            title = entry.hit.label,
            meta = anlassCount(entry.hit.exercises, entry.hit.habits),
            onClick = { choose(entry.hit.situation, on = true) },
            onClickLabel = stringResource(R.string.uebungen_search_anlass_open),
            modifier = Content,
        )

        is Entry.Hints -> Hints(entry)

        Entry.NoHits -> NoHitsPart(live)

        Entry.Maybe -> Column(Inset.padding(top = AtemSpace.Group), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            GroupLabel(text = stringResource(R.string.uebungen_search_maybe))
            AnlassChips()
        }

        Entry.ShowAll -> StartLink(stringResource(R.string.uebungen_search_show_all), onClick = toTop, modifier = Inset.padding(top = AtemSpace.Inner))
    }
}

/**
 * Die sieben Anlässe als Chips: umschaltbar mit Glut-Rand, eine Wahl; der gewählte heißt „gewählt“, ein Doppeltipp „Anlass
 * aufheben“ (RN-46: „gewählt. Tippen hebt den Anlass auf“, als Zustand und Name der Aktion). [then] läuft vor der Wahl (im
 * Blatt: es schließt erst).
 */
@Composable
private fun Scope.AnlassChips(then: (() -> Unit) -> Unit = { it() }) {
    val choose = stringResource(R.string.uebungen_anlass_choose)
    val clear = stringResource(R.string.uebungen_anlass_clear)
    ToggleChipRow(
        options = state.view.chips,
        isOn = { it.situation == state.anlass },
        onToggle = { chip, on -> then { choose(chip.situation, on) } },
        label = { it.label },
        groupName = null,
        compact = true,
        clickLabel = { _, on -> if (on) clear else choose },
    )
}

/**
 * Die Werkzeugzeile über der Liste (Entscheid des Eigentümers 2026-12-05: Anlässe und Filter zugeklappt in einer Zeile; vorher
 * standen sieben Chips und eine Filterzeile vor der ersten Übung): zwei leise Knöpfe – „Anlass wählen“ (Blatt [AnlassSheet]) und,
 * mit [filters], „Filtern und ordnen“ (Blatt [FilterSheet]; sein Name nennt, was gilt, und die Trefferzahl). Gilt etwas anderes
 * als „Nach Familie“, steht das darunter als leise Zeile mit der Trefferzahl. Ziele der Sprünge: „Anlass wählen“ nach „Alle
 * Übungen ›“, „Filtern und ordnen“ nachdem „Filter zurücksetzen“ auf der Seite verschwunden ist.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Scope.ToolsPart(filters: Boolean) {
    val view = state.view
    val count = if (view.empty) stringResource(R.string.uebungen_count_none) else filterCount(view.count, view.ownCount)
    val chosen = ExerciseFilter.entries.filter { it in state.filters }.map { filterLabel(it) }
    val what = chosen.ifEmpty { listOf(stringResource(R.string.uebungen_sort_by, orderLabel(state.order))) }
    val title = stringResource(R.string.uebungen_filter_row)
    val spoken = stringResource(R.string.uebungen_filter_row_spoken, title, (what + count).joinToString(", "))
    Column(Inset.padding(top = AtemSpace.Row), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            SecondaryButton(
                text = stringResource(R.string.uebungen_anlaesse),
                onClick = openAnlaesse,
                modifier = Modifier.jumpTarget(this@ToolsPart, ANLAESSE_KEY),
            )
            if (filters) {
                SecondaryButton(
                    text = title,
                    onClick = openFilters,
                    modifier = Modifier.jumpTarget(this@ToolsPart, FILTER_KEY).semantics { contentDescription = spoken },
                )
            }
        }
        if (filters && (chosen.isNotEmpty() || state.order != UebungenOrder.FAMILY)) {
            DotText((what + count).joinToString(DOT_SEPARATOR), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
}

/**
 * Das Blatt „Anlässe“ (RN-46): die sieben Anlässe als Chips; eine Wahl schließt das Blatt und zeigt den Anlass, ein zweiter
 * Tipp auf den gewählten hebt ihn auf. Der Kopf des Anlasses bekommt danach den Fokus.
 */
@Composable
private fun AnlassSheet(scope: Scope, onDismiss: () -> Unit) {
    AtemSheet(title = stringResource(R.string.uebungen_anlaesse), onDismiss = onDismiss) {
        val sheet = this
        with(scope) { AnlassChips(then = { action -> sheet.closeThen(action) }) }
    }
}

/**
 * Das Blatt „Filtern und ordnen“ (MUSTER-11: kurze Nebenoptionen, sofort wirksam, kein Bestätigen): „Filter“ mit der Zahl
 * (Live-Region) und drei Chips (UND), „Filter zurücksetzen“, ohne Filter „Ordnen nach“ (Familie · Atemform · A–Z). Gewählt wie
 * überall (E-11). Verschwindet „Filter zurücksetzen“ mit dem Tipp, bekommt „Filter“ den Fokus (A11Y-07).
 */
@Composable
private fun FilterSheet(scope: Scope, onDismiss: () -> Unit) {
    val state = scope.state
    val view = state.view
    val count = if (view.empty) stringResource(R.string.uebungen_count_none) else filterCount(view.count, view.ownCount)
    val labels = ExerciseFilter.entries.associateWith { filterLabel(it) }
    val afterReset = rememberFocusMove()
    AtemSheet(title = stringResource(R.string.uebungen_filter_row), onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            GroupLabel(
                text = stringResource(R.string.uebungen_filter),
                status = count,
                statusModifier = Modifier.liveStatus(scope.live, LiveKind.LIST),
                labelModifier = Modifier.focusMoveTarget(afterReset).focusable(),
            )
            ToggleChipRow(
                options = ExerciseFilter.entries,
                isOn = { it in state.filters },
                onToggle = scope.actions.onFilter,
                label = { labels.getValue(it) },
                groupName = null,
                compact = true,
            )
            if (state.filters.isNotEmpty()) {
                TextLink(
                    stringResource(R.string.uebungen_reset),
                    onClick = {
                        scope.actions.onResetFilters()
                        afterReset.request()
                    },
                )
            }
            if (!view.filtering) {
                val group = stringResource(R.string.uebungen_order)
                val orders = UebungenOrder.entries.associateWith { orderLabel(it) }
                GroupLabel(text = group, modifier = Modifier.padding(top = AtemSpace.Row))
                ChoiceRow(
                    options = UebungenOrder.entries,
                    selected = state.order,
                    onSelect = scope.actions.onOrder,
                    label = { orders.getValue(it) },
                    groupName = null,
                    compact = true,
                )
            }
        }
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
        modifier = Inset.padding(bottom = AtemSpace.Inner),
    )
}

/** Leer (RN-42 #filter-leer): ein Satz und ein Weg zurück, wie 2.11. */
@Composable
private fun EmptyPart(onReset: () -> Unit) {
    Column(
        Inset.padding(vertical = AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        Text(stringResource(R.string.uebungen_empty), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        TextLink(stringResource(R.string.uebungen_reset), onClick = onReset)
    }
}

@Composable
private fun Scope.GroupHead(group: UebungenGroup) {
    val titleModifier = Modifier.jumpTarget(this, headKey(group.title))
    val count = group.items.size
    when (val title = group.title) {
        is GroupTitle.Family -> SectionHeader(familyName(title.family), Content, titleModifier = titleModifier, count = pluralStringResource(R.plurals.uebungen_count, count, count))
        is GroupTitle.Shape -> SectionHeader(shapeName(title.shape), Content)
        is GroupTitle.Letter -> LetterHead(title.letter)
        GroupTitle.Habits -> SectionHeader(stringResource(R.string.uebungen_habits), Content, count = pluralStringResource(R.plurals.uebungen_habits_count, count, count))
        GroupTitle.Own -> SectionHeader(stringResource(R.string.uebungen_own), Content, count = pluralStringResource(R.plurals.uebungen_own_count, count, count))
        GroupTitle.Hits -> Spacer(Content.height(AtemSpace.Inner))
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

/** Buchstabe im Register A–Z (Tafel `.su-buch h3`): leise Unterüberschrift ([SubHead]); „0–9“ heißt „Ziffern“. */
@Composable
private fun LetterHead(letter: String) {
    val spoken = if (letter == DIGITS_LETTER) stringResource(R.string.uebungen_digits_spoken) else letter
    SubHead(letter, Inset.padding(top = AtemSpace.Row).semantics { contentDescription = spoken })
}

/**
 * Leise Unterüberschrift in einer Gruppe – „Sanft“, „Kräftig“, ein Buchstabe des Registers: `bodyMedium` in [AtemColors.Text3]
 * als Überschrift. Keine Versalien in 12 sp wie [GroupLabel]: Neben den Knöpfen der Werkzeugzeile (15 sp) trägt die Seite sonst
 * fünf Größen (Gate `GROESSEN`, höchstens vier je Bild).
 */
@Composable
private fun SubHead(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = modifier.semantics { heading() })
}

@Composable
private fun ExerciseLine(item: UebungItem, actions: UebungenActions) {
    val duration = if (item.startable) durationLabel(item.seconds, item.openEnded) else null
    ExerciseRow(
        title = item.name,
        onOpen = { actions.onOpen(item.id, item.name) },
        modifier = Content,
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

/** Die übrigen Übungen einer getroffenen Familie als Namen und der Sprung zur ganzen Familie (RN-14 #s-fam). */
@Composable
private fun FamilyMore(hit: FamilyHit, onShow: () -> Unit) {
    Column(Inset.padding(top = AtemSpace.Tight), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        Text(
            stringResource(R.string.uebungen_search_more, hit.more.joinToString(", ")),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text3,
        )
        TextLink(pluralStringResource(R.plurals.uebungen_search_show_family, hit.total, hit.total), onClick = onShow)
    }
}

/** Hinweise unter den Treffern (Tafel `.su-hinweis`): Ziffern, eigene Muster, und dass Anlässe und Filter zurückkommen. */
@Composable
private fun Hints(hints: Entry.Hints) {
    Band(Content.padding(top = AtemSpace.Group)) {
        val style = MaterialTheme.typography.bodyMedium
        if (hints.digits) Text(stringResource(R.string.uebungen_search_digits), style = style, color = AtemColors.Text2)
        if (hints.own) Text(stringResource(R.string.uebungen_search_own_hint), style = style, color = AtemColors.Text2)
        Text(stringResource(R.string.uebungen_search_back_hint), style = style, color = AtemColors.Text2)
    }
}

/** Nichts gefunden (RN-14 #leer): Status als Überschrift mit der Live-Region und was die Suche kennt – keine Beschwerden. */
@Composable
private fun NoHitsPart(live: LiveStatus) {
    Column(Inset.padding(top = AtemSpace.Group), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        Text(
            stringResource(R.string.uebungen_search_none),
            style = MaterialTheme.typography.titleLarge,
            color = AtemColors.Text,
            modifier = Modifier.liveStatus(live, LiveKind.NO_HITS, heading = true),
        )
        Text(stringResource(R.string.uebungen_search_none_hint), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/**
 * Fuß (Tafel `.au-fuss`): zuerst die Studienpunkte (Vorschlag E5, NN/g 6 „Erkennen statt Erinnern“): In der Liste stehen nur die
 * Punkte, das Wort erst auf der Tafel – hier stehen alle drei Stufen mit ihrem Wort ([EvidenceMark] mit Wort), TalkBack sagt sie als
 * einen Satz. Dann, wenn etwas gemerkt ist ([marked]), „◉ hinter dem Namen: Tut mir gut – deine Markierung, keine Bewertung“. Das
 * Zeichen ist stumm, also sagt TalkBack einen eigenen Satz, der es nennt.
 */
@Composable
private fun Legend(marked: Boolean) {
    val evidenceSpoken = stringResource(R.string.uebungen_evidence_legend_spoken)
    val spoken = stringResource(R.string.uebungen_legend_spoken)
    Band(Content.padding(top = AtemSpace.Group)) {
        Column(
            Modifier.clearAndSetSemantics { contentDescription = evidenceSpoken }, // Abweichung A11Y-02: der Satz nennt die stummen Punkte
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        ) {
            Text(stringResource(R.string.uebungen_evidence_legend), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            EvidenceLevel.entries.forEach { EvidenceMark(it, withWord = true) }
        }
        if (!marked) return@Band
        Row(
            Modifier.clearAndSetSemantics { contentDescription = spoken }, // Abweichung A11Y-02: der Satz nennt das stumme Zeichen ◉
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        ) {
            TutMirGutMark(inList = true)
            Text(stringResource(R.string.uebungen_legend), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
}

/** Ein Link am Anfang der Zeile (Tafeln `.au-mehr .rn-link`, `.an-mehr`: `flex-start`), wie die Links unter „Filter“. */
@Composable
private fun StartLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier) { TextLink(text, onClick = onClick) }
}
