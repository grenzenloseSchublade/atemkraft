package app.atemkraft.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import app.atemkraft.R
import app.atemkraft.data.JvmUnicodeNormalizer
import app.atemkraft.domain.BreathingArea
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.DailyPattern
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.ExerciseFilters
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.Situation
import app.atemkraft.domain.SituationRecommendation
import app.atemkraft.domain.SituationSearch
import app.atemkraft.domain.area
import app.atemkraft.ui.components.AreaDivider
import app.atemkraft.ui.components.ExerciseCard
import app.atemkraft.ui.components.GroupLabel
import app.atemkraft.ui.components.ScreenHeader
import app.atemkraft.ui.components.SectionHeader
import app.atemkraft.ui.components.SettingsAction
import app.atemkraft.ui.components.Sticky
import app.atemkraft.ui.components.StickyHeader
import app.atemkraft.ui.components.TabListScaffold
import app.atemkraft.ui.components.color
import app.atemkraft.ui.components.declareSticky
import app.atemkraft.ui.components.stickyItem
import app.atemkraft.ui.components.title
import app.atemkraft.ui.theme.Dimens

/**
 * Was der Atmen-Tab zeigt und gleich bleibt, solange die App läuft: die angeleiteten Übungen nach
 * Familie, Anlässe, Bereiche, die Übungen der Seite „Pranayama“ (Filter „Aus dem Yoga“, in ihrer
 * Lernreihenfolge), die Gewohnheiten ([habits]) und das Nachschlagen einer Übung per Id ([resolve]).
 */
@Immutable
class HomeCatalog(
    val exercisesByFamily: List<Pair<BreathingFamily, List<Exercise>>>,
    val situations: List<SituationRecommendation>,
    val areas: List<BreathingArea>,
    val yogaExerciseIds: Set<String>,
    val resolve: (String) -> Exercise?,
    /** Gewohnheiten: Programme ohne Start (Nasenatmung, Buteyko, SKY), als Gruppe am Ende der Liste. */
    val habits: List<Exercise> = emptyList(),
)

/** Was der Atmen-Tab auslöst (CODE-02). */
@Immutable
data class HomeActions(
    val onRegenerateDaily: () -> Unit,
    val onDailySavedChange: (Boolean) -> Unit,
    val onSelect: (String) -> Unit,
    val onOpenSettings: () -> Unit,
    val onDismissWelcome: () -> Unit = {},
    /** Verweis der Willkommenskarte; öffnet die Übung mit kurzer Dauer statt der Voreinstellung. */
    val onOpenWelcome: (String) -> Unit = onSelect,
    /** „Selbst gestalten ›“ im Blatt „Muster des Tages“: öffnet den Muster-Editor mit [PatternSpec] als Ausgangspunkt. */
    val onDesignFrom: (PatternSpec) -> Unit = {},
    /** Zeile „Weiter: … ›“ ([ResumeRow]): öffnet die zuletzt geübte Übung. */
    val onResume: (String) -> Unit = onSelect,
    /** Verweis „Pranayama ›“ bzw. „Was ist Pranayama? ›“ unter den Übungen aus dem Yoga (Seite „Yoga-Lehre“). */
    val onOpenPranayama: () -> Unit = {},
)

/**
 * Atmen-Tab: alles, was man starten kann. Von oben: beim ersten Start die Willkommenskarte
 * ([WelcomeCard], abweisbar), sonst, sobald das Logbuch eine Übung kennt, die Zeile „Weiter: … ›“
 * ([ResumeRow], [resume]; Konzeptprüfung 2026-11-25), dann das Suchfeld „Wie fühlst du dich?“ mit
 * den Anlässen als Chips ([FeelingBlock]). Was darunter steht, hängt vom Zustand ab (MUSTER-09):
 *
 * - **Grundzustand:** die Kopfzeile „Muster des Tages ›“ ([DailyPatternEntry]), eine Linie, der
 *   Kopf „Übungen“ mit der Filterreihe und die Übungen nach Familien mit ihren kleinen farbigen
 *   Gruppenlabels ([GroupLabel]); am Ende die Gewohnheiten ([HabitsHeader], Programme ohne Start;
 *   Konzept 2026-11-26, 3.0-C), solange kein Filter gewählt ist. Mit dem Filter „Aus dem Yoga“
 *   stehen die Übungen in der Reihenfolge der Seite Pranayama (vom Einstieg zum Fortgeschrittenen)
 *   statt nach Familien, darunter „Was ist Pranayama? ›“.
 * - **Anlass oder Suche – Antwort vor Angebot (Seitenkonzept 2026-11-26, S1):** direkt unter der
 *   Frage „Passende Übungen“ mit den Treffern; erst danach, durch eine Linie getrennt, „Muster des
 *   Tages ›“ und bei einem gewählten Anlass „Alle Übungen ›“ (wie ein zweiter Chip-Tipp). Ersetzt
 *   „Muster des Tages steht in jedem Zustand an derselben Stelle“ (Nutzer 2026-10-30): Bei großer
 *   Schrift und offener Tastatur stand sonst kein Treffer im Bild.
 *   - **Anlass:** sein Begründungssatz (bei intensiven mit ⚠-Zeile), seine Übungen (sanfte zuerst,
 *     kräftige getrennt), Gewohnheiten, die er nennt ([SituationRecommendation.habitIds]), und
 *     „Mehr: <Familie> ›“ ([AreaLink], nur wenn die Familie mehr zeigt als die Empfehlung). Ein
 *     zweiter Tipp auf denselben Chip oder System-Zurück zeigt wieder alles.
 *   - **Suche:** Sobald die Eingabe ein Suchwort enthält ([SituationSearch]), sind die Chips der
 *     Treffer markiert, darunter erst die Übungen, deren Name trifft („Box“, „Ujjayi“; bei
 *     „Yoga“/„Pranayama“ die Übungen aus dem Yoga mit „Pranayama ›“), dann die Empfehlungen der
 *     Anlässe, beste zuerst, dann die direkt getroffenen Bereiche. Ein Chip leert die Eingabe, eine
 *     Eingabe hebt die Wahl auf.
 *
 * Kein Zustand „Bereich“ mehr (Konzept 2026-11-25 A5): „Mehr: Beruhigen ›“ zeigt wieder die ganze
 * Liste und springt zur Familie, deren Kopf dann oben klebt ([TabListScaffold] `jumpTo`).
 *
 * Muster des Tages (Nutzer 2026-10-30): bewusst spielerisch, ohne eigenes Wirkversprechen, eine
 * Kopfzeile mit Chevron. Sie öffnet das [DailyPatternSheet] mit der Karte des Tagesmusters (↻, ◉
 * „In Eigene speichern“) und „Selbst gestalten“ mit dem Weg in den Muster-Editor
 * ([HomeActions.onDesignFrom], mit dem Tagesmuster als Ausgangspunkt).
 *
 * Die Filterreihe ([ExerciseFilterRow], MUSTER-12, Nutzer 2026-10-23): Filter quer zu den
 * Familien, UND-verknüpft; Familien ohne Treffer fallen samt Label weg. Die Wahl lebt nur in
 * `rememberSaveable` und bleibt, während ein Anlass oder eine Suche gewählt ist – die Reihe ist dann
 * ausgeblendet.
 *
 * Der Bereich eines Anlasses ist die häufigste Familie seiner Übungen ([area]). Das Feld bekommt
 * beim Öffnen keinen Fokus; die Eingabe lebt nur in einem `TextFieldState` aus
 * `rememberTextFieldState` (`rememberSaveable`) – nie in DataStore oder Log (SEC-PRIV-03/04).
 * System-Zurück: Hat das Feld den Fokus, nimmt Zurück nur den Fokus (die Tastatur schließt, die
 * Eingabe bleibt); ohne Fokus leert es Wahl und Suche (Nutzer 2026-10-24).
 *
 * [welcome]: die Übung der Willkommenskarte; null = Karte weggeklickt (oder Übung fehlt).
 * [resume]: die zuletzt geübte Übung für „Weiter“; steht nur, solange die Willkommenskarte nicht steht.
 * [whileDailySheetOpen] ist komponiert, solange das Blatt offen ist, und zeigt nichts: Dort lädt der
 * NavGraph den Muster-Editor vor (`PatternEditorPreload`), den „Selbst gestalten“ öffnet.
 */
@Composable
fun HomeScreen(
    catalog: HomeCatalog,
    daily: DailyPattern,
    dailySaved: Boolean,
    actions: HomeActions,
    markedIds: Set<String> = emptySet(),
    welcome: Exercise? = null,
    resume: ResumeEntry? = null,
    whileDailySheetOpen: @Composable () -> Unit = {},
) {
    // Die Eingabe lebt allein in diesem Zustand (rememberTextFieldState = rememberSaveable, SEC-PRIV-03/04);
    // das Feld hält keinen zweiten Wert daneben (Nutzer 2026-10-24).
    val query = rememberTextFieldState()
    val queryText = query.text.toString()
    // Höchstens eins von beiden ist gesetzt, und nur bei leerer Eingabe (siehe KDoc).
    var chosen by rememberSaveable { mutableStateOf<Situation?>(null) }
    // „Mehr: <Familie> ›“: Sprung zur Familie in der ganzen Liste, bis die Liste dort steht.
    var jumpTo by remember { mutableStateOf<Any?>(null) }
    var filters by rememberSaveable { mutableStateOf(emptySet<ExerciseFilter>()) }
    var dailySheetOpen by rememberSaveable { mutableStateOf(false) }
    // Namen treffen nur Übungen mit Start (die Liste der Familien), Programme bleiben bei ihrem Anlass.
    val searchable = remember(catalog.exercisesByFamily) { catalog.exercisesByFamily.flatMap { it.second } }
    val results = remember(queryText, catalog.situations, catalog.areas, searchable) {
        SituationSearch.search(queryText, catalog.situations, catalog.areas, searchable, catalog.yogaExerciseIds, JvmUnicodeNormalizer)
    }
    val focusManager = LocalFocusManager.current
    val queryFocus = remember { MutableInteractionSource() }
    val queryFocused by queryFocus.collectIsFocusedAsState()
    // Eine Eingabe hebt die Wahl auf – nur Eingaben des Nutzers: Leert ein Chip das Feld
    // (clearText), läuft die Transformation nicht.
    val onInput = InputTransformation {
        if (length > 0) chosen = null
    }
    val showAll = {
        query.clearText()
        chosen = null
        focusManager.clearFocus()
    }
    // Zurück mit Fokus im Feld schließt nur die Tastatur (Fokus weg), die Eingabe bleibt – erst
    // ohne Fokus leert Zurück Wahl und Suche (Nutzer 2026-10-24).
    BackHandler(enabled = queryFocused || queryText.isNotEmpty() || chosen != null) {
        if (queryFocused) focusManager.clearFocus() else showAll()
    }
    // Was unter dem Block steht: der gewählte Anlass, die Suchtreffer oder nichts (dann die Familien).
    val shownSituations: List<SituationRecommendation> = if (chosen != null) {
        catalog.situations.filter { it.situation == chosen }
    } else {
        results?.situations.orEmpty()
    }
    val shownAreas: List<BreathingArea> = if (chosen != null) emptyList() else results?.areas.orEmpty()
    val filtering = chosen != null || results != null
    val highlighted = shownSituations.map { it.situation }.toSet()
    val familyExercises = catalog.exercisesByFamily.toMap()
    val filtered = remember(catalog.exercisesByFamily, filters, catalog.yogaExerciseIds) { ExerciseFilters.apply(catalog.exercisesByFamily, filters, catalog.yogaExerciseIds) }
    // „Aus dem Yoga“: die Übungen in der Reihenfolge der Seite Pranayama statt nach Familien.
    val yogaOrder = ExerciseFilter.YOGA in filters
    val yogaList = remember(filtered, yogaOrder, catalog.yogaExerciseIds) {
        if (!yogaOrder) {
            emptyList()
        } else {
            val shown = filtered.flatMap { it.second }.associateBy { it.id }
            catalog.yogaExerciseIds.mapNotNull { shown[it] }
        }
    }
    // Ohne Filter steht das erste Gruppenlabel im Eintrag des Kopfs (siehe unten).
    val firstFamily = filtered.firstOrNull()?.first?.takeIf { filters.isEmpty() && !yogaOrder }
    val jumpToFamily: (BreathingFamily) -> Unit = { family ->
        showAll()
        filters = emptySet()
        jumpTo = if (family == catalog.exercisesByFamily.firstOrNull()?.first) EXERCISES_KEY else "header-${family.name}"
    }
    // Der Kopf steht fest über der Liste; liegt Inhalt darunter, zeigt er eine Haarlinie.
    TabListScaffold(
        jumpTo = jumpTo,
        onJump = { jumpTo = null },
        header = {
            ScreenHeader(
                title = stringResource(R.string.tab_breathe),
                action = { SettingsAction(onClick = actions.onOpenSettings) },
            )
        },
    ) {
        // Erster Start: eine ruhige, abweisbare Karte statt eines Onboardings (Nutzer 2026-10-24).
        if (welcome != null) {
            item(key = "welcome") {
                WelcomeCard(exercise = welcome, onOpen = { actions.onOpenWelcome(welcome.id) }, onDismiss = actions.onDismissWelcome)
            }
        } else if (resume != null) {
            // Wiederkommen (Konzeptprüfung 2026-11-25): derselbe Platz, ein Tipp zur zuletzt geübten Übung.
            item(key = "resume") {
                ResumeRow(entry = resume, onClick = { actions.onResume(resume.exercise.id) })
            }
        }
        // Einstieg „nach Befinden“ ohne eigene Überschrift: Feld und Anlässe in einer Fläche.
        if (catalog.situations.isNotEmpty()) {
            item(key = "feeling") {
                FeelingBlock(
                    query = query,
                    queryFocus = queryFocus,
                    onInput = onInput,
                    situations = catalog.situations,
                    highlighted = highlighted,
                    onChipClick = { situation ->
                        // Zweiter Tipp auf denselben Chip zeigt wieder alles; ein Chip leert die Eingabe.
                        chosen = if (chosen == situation) null else situation
                        query.clearText()
                        focusManager.clearFocus()
                    },
                )
            }
        }
        if (!filtering) {
            // Grundzustand: „Muster des Tages ›“ öffnet das Blatt mit Tagesmuster und „Selbst
            // gestalten“ (Nutzer 2026-10-30). Darunter trennt eine Linie den Einstieg von der Liste.
            item(key = "daily") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    DailyPatternEntry(daily = daily, onClick = { dailySheetOpen = true })
                    // Die tippbare Zeile polstert unten GapSmall selbst; sichtbar bleibt SectionGap.
                    Spacer(Modifier.height(Dimens.GapSmall))
                    AreaDivider()
                }
            }
        }
        if (filtering) {
            // Antwort vor Angebot (S1): Die Treffer stehen direkt unter der Frage.
            stickyItem(Sticky("results-head", level = 1)) {
                SectionHeader(title = stringResource(R.string.home_results))
            }
            if (results != null && chosen == null) {
                item(key = "search-status") {
                    SearchStatus(situations = results.situations.size, areas = results.areas.size, onShowAll = showAll, exercises = results.exercises.size)
                }
            }
            // Namens-Treffer nur bei einer Suche, nicht bei gewähltem Anlass.
            val nameHits = if (chosen == null) results?.exercises.orEmpty() else emptyList()
            val yogaHit = nameHits.isNotEmpty() && results?.yoga == true
            val withTitle = shownSituations.size + shownAreas.size + (if (nameHits.isEmpty()) 0 else 1) > 1
            val directAreas = shownAreas.map { it.family }.toSet()
            if (nameHits.isNotEmpty()) {
                // Wer den Namen sucht, will die Karte: Sie steht vor allen Anlässen.
                if (withTitle) {
                    declareSticky(Sticky("names", level = 2)) { NameHitsTitle(yogaHit) }
                    item(key = "names") { NameHitsIntro(yogaHit, stickyKey = "names") }
                }
                items(nameHits, key = { "name-${it.id}" }) { exercise ->
                    ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                }
                if (yogaHit) item(key = "names-pranayama") { PranayamaLink(onClick = actions.onOpenPranayama) }
            }
            shownSituations.forEach { rec ->
                val recKey = "rec-${rec.situation.name}"
                // Der Titel steht nur bei mehreren Treffern; dann klebt er als Gruppe.
                if (withTitle) declareSticky(Sticky(recKey, level = 2)) { RecommendationTitle(rec) }
                item(key = recKey) { RecommendationIntro(rec, withTitle, stickyKey = recKey) }
                items(rec.exerciseIds.mapNotNull(catalog.resolve), key = { "rec-${rec.situation.name}-${it.id}" }) { exercise ->
                    ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                }
                // Sanft zuerst, die kräftigen getrennt darunter mit ihrem Sicherheitssatz (E5).
                val strong = rec.strongExerciseIds.mapNotNull(catalog.resolve)
                if (strong.isNotEmpty()) {
                    item(key = "rec-${rec.situation.name}-strong") { StrongHeader(rec) }
                    items(strong, key = { "rec-${rec.situation.name}-strong-${it.id}" }) { exercise ->
                        ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                    }
                }
                // Gewohnheiten, die der Satz nennt (Kurzatmig: Buteyko, Nasenatmung) – hier statt
                // eines Wegs in einen anderen Tab (3.0-C).
                val habits = rec.habitIds.mapNotNull(catalog.resolve)
                if (habits.isNotEmpty()) {
                    item(key = "rec-${rec.situation.name}-habits") { HabitsHeader() }
                    items(habits, key = { "rec-${rec.situation.name}-habit-${it.id}" }) { exercise ->
                        ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                    }
                }
                // Steht die Familie ohnehin als Treffer darunter oder zeigt sie nur die Übungen der
                // Empfehlung, braucht es keinen Verweis darauf.
                val area = rec.area(catalog.resolve)
                    ?.takeIf { it !in directAreas }
                    ?.takeIf { family -> familyExercises[family].orEmpty().any { it.id !in rec.allExerciseIds } }
                if (area != null) {
                    item(key = "rec-${rec.situation.name}-area") { AreaLink(family = area) { jumpToFamily(area) } }
                }
            }
            shownAreas.forEach { area ->
                val areaKey = "area-${area.family.name}"
                declareSticky(Sticky(areaKey, level = 2)) { AreaLabel(area.family) }
                item(key = areaKey) { AreaHeader(area = area, stickyKey = areaKey) }
                items(familyExercises[area.family].orEmpty(), key = { "area-${area.family.name}-${it.id}" }) { exercise ->
                    ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                }
            }
            // Erst nach der Antwort das Angebot: Linie, „Muster des Tages ›“ und bei einem Anlass
            // „Alle Übungen ›“ zurück zur ganzen Liste (die Suche hat ihr „Alle zeigen“ im Status).
            item(key = "daily-after") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(HEADER_BELOW_DIVIDER))
                    AreaDivider()
                    Spacer(Modifier.height(HEADER_BELOW_DIVIDER))
                    DailyPatternEntry(daily = daily, onClick = { dailySheetOpen = true })
                    if (chosen != null) AllExercisesLink(onClick = showAll)
                }
            }
        } else {
            // Kopf „Übungen“, Filterreihe und Trefferstatus bzw. das erste Gruppenlabel in einem
            // Eintrag: Die Filter-Chips bringen über und unter sich je GapSmall Tippfläche mit; mit
            // dem ListGap der Liste stünden sie sichtbar 20 dp vom Kopf ab. So sind es oben 12
            // (HeaderGap – der Spacer ergänzt die unsichtbaren 8) und unten bis zum Gruppenlabel 16
            // (SectionGap).
            // Beide Köpfe stehen im Eintrag "exercises"; die Liste kennt sie auch, wenn er nie zu sehen war.
            val exercisesHead: @Composable () -> Unit = { SectionHeader(title = stringResource(R.string.home_all_exercises), top = HEADER_BELOW_DIVIDER) }
            declareSticky(Sticky(EXERCISES_KEY, level = 1), exercisesHead)
            val firstLabel: (@Composable () -> Unit)? = firstFamily?.let { family ->
                { GroupLabel(title = family.title(), color = family.color(), top = GROUP_LABEL_BELOW_CHIPS) }
            }
            if (firstFamily != null && firstLabel != null) declareSticky(Sticky("exercises-${firstFamily.name}", level = 2, itemKey = EXERCISES_KEY), firstLabel)
            item(key = EXERCISES_KEY) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    StickyHeader(Sticky(EXERCISES_KEY, level = 1), content = exercisesHead)
                    Spacer(Modifier.height(Dimens.GapTiny))
                    ExerciseFilterRow(active = filters, onToggle = { filters = if (it in filters) filters - it else filters + it })
                    if (filters.isNotEmpty()) {
                        Spacer(Modifier.height(Dimens.GapTiny))
                        FilterStatus(count = filtered.sumOf { it.second.size }, onReset = { filters = emptySet() })
                    } else if (firstFamily != null) {
                        StickyHeader(Sticky("exercises-${firstFamily.name}", level = 2, itemKey = EXERCISES_KEY), content = firstLabel ?: {})
                    }
                }
            }
            if (yogaOrder) {
                // Lernreihenfolge statt Familien; darunter die Theorie am Ort der Übungen.
                items(yogaList, key = { it.id }) { exercise ->
                    ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                }
                if (yogaList.isNotEmpty()) item(key = "yoga-what") { PranayamaLink(onClick = actions.onOpenPranayama, question = true) }
            } else {
                filtered.forEachIndexed { index, (family, exercises) ->
                    if (index > 0 || firstFamily == null) {
                        stickyItem(Sticky("header-${family.name}", level = 2)) {
                            GroupLabel(title = family.title(), color = family.color(), top = GROUP_LABEL_LIST_TOP)
                        }
                    }
                    items(exercises, key = { it.id }) { exercise ->
                        ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                    }
                }
            }
            // Am Ende die Gewohnheiten – Programme ohne Start, nicht mehr im Tab „Lernen“ versteckt.
            if (filters.isEmpty() && catalog.habits.isNotEmpty()) {
                stickyItem(Sticky("habits", level = 2)) { HabitsHeader() }
                items(catalog.habits, key = { "habit-${it.id}" }) { exercise ->
                    ExerciseCard(exercise = exercise, onClick = { actions.onSelect(exercise.id) }, marked = exercise.id in markedIds)
                }
            }
        }
    }
    if (dailySheetOpen) {
        DailyPatternSheet(
            daily = daily,
            saved = dailySaved,
            // Das Blatt schließt sich selbst, bevor es diese meldet (AppBottomSheetScope.closeThen).
            onOpen = { actions.onSelect(daily.exercise.id) },
            onSavedChange = actions.onDailySavedChange,
            onRegenerate = actions.onRegenerateDaily,
            onNewPattern = { actions.onDesignFrom(daily.spec) },
            onDismiss = { dailySheetOpen = false },
        )
        whileDailySheetOpen()
    }
}

/** Schlüssel des Eintrags mit dem Kopf „Übungen“ (und dem ersten Gruppenlabel). */
private const val EXERCISES_KEY = "exercises"

/**
 * Abstand über dem Kopf „Übungen“ unter der Linie bzw. über und unter der Linie vor „Muster des
 * Tages“ nach den Treffern: Mit dem ListGap der
 * Liste stehen sichtbar SectionGap zwischen Linie und Kopf, wie über der Linie.
 */
private val HEADER_BELOW_DIVIDER = Dimens.SectionGap - Dimens.ListGap

/**
 * Abstand über dem ersten Gruppenlabel direkt unter der Filterreihe: Die Chips tragen unter sich
 * GapSmall unsichtbare Tippfläche, sichtbar bleibt so SectionGap.
 */
private val GROUP_LABEL_BELOW_CHIPS = Dimens.SectionGap - Dimens.GapSmall
