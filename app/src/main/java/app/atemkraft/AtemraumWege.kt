package app.atemkraft

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.Situation
import app.atemkraft.domain.toFreePattern
import app.atemkraft.ui.ablauf.StilleActions
import app.atemkraft.ui.ablauf.StilleViewModel
import app.atemkraft.ui.editor.EditorActions
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.editor.EditorViewModel
import app.atemkraft.ui.editor.editorBackOf
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.meins.DailyActions
import app.atemkraft.ui.meins.DailyViewModel
import app.atemkraft.ui.meins.LogbuchActions
import app.atemkraft.ui.meins.LogbuchBack
import app.atemkraft.ui.meins.LogbuchViewModel
import app.atemkraft.ui.meins.MeinsActions
import app.atemkraft.ui.meins.MeinsBack
import app.atemkraft.ui.meins.MeinsViewModel
import app.atemkraft.ui.raum.PlaceholderBack
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.tafel.TafelActions
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.tafel.TafelUiState
import app.atemkraft.ui.tafel.TafelViewModel
import app.atemkraft.ui.tafel.tafelBackOf
import app.atemkraft.ui.uebungen.UebungenActions
import app.atemkraft.ui.uebungen.UebungenOrder
import app.atemkraft.ui.uebungen.UebungenViewModel
import app.atemkraft.ui.wissen.lehreChapterOf

// Wege der Schale „Atemraum“: was jede Seite auslöst, an ihr ViewModel und den NavHost gebunden (aus [AtemraumApp]
// ausgelagert, verhaltensgleich). Wege nur aus dem aktiven Ziel ([resumed]): Ein zweiter Tipp in der Animation öffnet
// nichts doppelt. Beginnen gehört immer dem Raum (Sicherheitsfrage, Nachfrage in `RaumQuestions`).

/** Was „Stille einrichten“ auslöst, an ihr ViewModel gebunden; Beginnen, Zurück und Stimmen gehören der Schale. */
internal fun stilleActions(vm: StilleViewModel, onBack: () -> Unit, onBegin: () -> Unit, onVoices: () -> Unit) = StilleActions(
    onBack = onBack,
    onBegin = onBegin,
    onMinutes = vm::setMinutes,
    onOpen = vm::setOpen,
    onSnap = vm::snap,
    onGong = vm::setGong,
    onInterval = vm::setInterval,
    onGuide = vm::setGuide,
    onBreathBefore = vm::setBreathBefore,
    onSleepEnding = vm::setSleepEnding,
    onVoices = onVoices,
    onVolume = vm::setVolume,
    onGongLong = vm::setGongLong,
    onPreviewGong = vm::previewGong,
    onStopPreview = vm::stopPreview,
)

/**
 * Was „Alle Übungen“ auslöst: Filter, Ordnung, Anlass und Suche im eigenen ViewModel, Beginnen im Raum ([raum], dort die
 * Fragen), Wege über den [nav] – nur aus dem aktiven Ziel ([entry], wie `dropUnlessResumed`), damit ein zweiter
 * Tipp in der Animation nichts doppelt öffnet. Die Zeile öffnet die Tafel (Ebene 2, Zurück heißt „Zurück zu Alle
 * Übungen“); „Muster des Tages“ öffnet das Blatt über der Liste ([onDaily], RN-26), Meins die Seite (Zurück hierher).
 */
internal fun uebungenActions(
    vm: UebungenViewModel,
    raum: RaumViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
    drafts: EditorDrafts,
    onDaily: () -> Unit,
): UebungenActions {
    fun go(route: Any) {
        if (entry.resumed()) nav.navigate(route)
    }
    return UebungenActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onFilter = vm::setFilter,
        onResetFilters = vm::resetFilters,
        onOrder = vm::setOrder,
        onOpen = { id, name -> if (entry.resumed()) nav.openTafel(id, TafelBack.LIST.name, name) },
        onStart = raum::startExercise,
        onDaily = { if (entry.resumed()) onDaily() },
        onYoga = { if (entry.resumed()) nav.openLore(drafts) },
        onMine = { go(MeinsRoute(back = MeinsBack.LIST.name)) },
        onAnlass = vm::setAnlass,
        onQuery = vm::setQuery,
        onShowFamilies = vm::showFamilies,
    )
}

/**
 * Was die Tafel auslöst: ◉ und Anpassen im eigenen ViewModel ([vm], App-Scope), Beginnen im Raum ([raum]) mit genau
 * der Anpassung, die die Tafel zeigt, auch direkt nach einem Schritt (Was dasteht, ist, was läuft); Wege über den [nav] nur aus dem aktiven Ziel ([entry]). Eine
 * Übung aus „Siehe auch“ öffnet die Kurz-Tafel über ihr ([onPeek], „Ganze Tafel ›“ ersetzt sie dann, [openTafel]); Anlass und Atemform führen zu „Alle Übungen“ ([toList]).
 * Fehlt die Übung (gelöschtes Muster), geht die Seite zurück – nur, solange sie oben liegt (RN-42 lf6). Muster
 * (RN-31): ✎ öffnet den Editor (Zurück zur Tafel), beim Muster des Tages „Als eigenes Muster anpassen ›“ einen Entwurf
 * mit seiner Folge; Löschen und Wiederherstellen schreibt das ViewModel, Duplizieren öffnet die Kopie an Stelle der
 * Tafel. „Zuletzt geübt“ öffnet den Eintrag im Logbuch. „Am Körper“, „Wie sicher ist das Wissen? ›“ und „Mehr in der
 * Yoga-Lehre ›“ öffnen Lese-Seiten ([openReading]).
 */
internal fun tafelActions(
    vm: TafelViewModel,
    raum: RaumViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
    drafts: EditorDrafts,
    onPeek: (NavBackStackEntry, String, String?) -> Unit,
): TafelActions {
    val back = tafelBackOf(entry.toRoute<TafelRoute>().back)
    fun go(route: Any) {
        if (entry.resumed()) nav.navigate(route)
    }
    return TafelActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onMissing = { if (nav.currentBackStackEntry == entry) nav.popBackStack() },
        onStart = {
            val ready = vm.state.value as? TafelUiState.Ready
            if (ready != null && entry.resumed()) raum.startExercise(ready.exercise, vm.startOverrides())
        },
        onMarked = vm::setMarked,
        // „Erst zeigen“: die Einführung über den Raum, mit genau der Anpassung der Tafel (wie Beginnen).
        onDemo = {
            val ready = vm.state.value as? TafelUiState.Ready
            if (ready != null && entry.resumed()) raum.showDemo(ready.exercise, vm.startOverrides())
        },
        // Lese-Seiten legen sich obenauf (Lese-Pfad, openReading); die Lehre öffnet das Kapitel der Karte über ihrem Inhalt.
        onLore = { id -> if (entry.resumed()) nav.openLore(drafts, lehreChapterOf(id), focus = id) },
        onGlossary = { term -> if (entry.resumed()) nav.openReading(drafts) { BegriffeRoute(focus = term, back = it.name) } },
        // „Siehe auch“: die Kurz-Tafel über dieser Tafel (Querverweis als Blatt, N2); erst „Ganze Tafel ›“ ersetzt sie.
        onExercise = { id, name -> if (entry.resumed()) onPeek(entry, id, name) },
        onAnlass = { situation: Situation -> if (entry.resumed()) nav.toList(anlass = situation.name) },
        onShape = { _: BreathShape -> if (entry.resumed()) nav.toList(order = UebungenOrder.SHAPE.name) },
        onStep = vm::step,
        onReset = vm::reset,
        onEdit = {
            val ready = vm.state.value as? TafelUiState.Ready
            if (ready != null && entry.resumed()) {
                val exercise = ready.exercise
                val id = ExerciseIds.savedIdOf(exercise.id)
                nav.openEditor(
                    if (id != null) {
                        EditorRoute(patternId = id, back = EditorBack.PLATE.name, title = exercise.name)
                    } else {
                        EditorRoute(daily = startPatternOf(exercise), back = EditorBack.PLATE.name, title = exercise.name)
                    },
                )
            }
        },
        onDelete = vm::delete,
        // Die Kopie ersetzt die Tafel (keine Tafel-Ketten) und übernimmt ihren Zurück-Weg – nur, solange sie oben liegt.
        onDuplicate = { copyName -> vm.duplicate(copyName) { id, name -> if (nav.currentBackStackEntry == entry) nav.openTafel(id, TafelBack.ROOM.name, name) } },
        onRestore = vm::restorePrevious,
        // „Zuletzt geübt“ öffnet den Eintrag im Logbuch (RN-30); kam die Tafel aus dem Logbuch, ersetzt es sich selbst.
        onLast = { id -> if (entry.resumed()) nav.openLogbuch(id, if (back == TafelBack.LOG) null else LogbuchBack.PLATE.name) },
        // „Am Körper“ (RN-3) und „Wie sicher ist das Wissen? ›“ (RN-48, nach dem Schließen des Blatts): Lese-Seiten.
        onBody = { region -> if (entry.resumed()) nav.openReading(drafts) { KoerperRoute(region = region.name, back = it.name) } },
        onKnowledge = { if (nav.currentBackStackEntry == entry) nav.openKnowledge(drafts) },
    )
}

/** Der oberste Eintrag der Route [T] im Stapel, sonst null (`getBackStackEntry` wirft, wenn es keinen gibt). */
internal inline fun <reified T : Any> NavHostController.entryOf(): NavBackStackEntry? = try {
    getBackStackEntry<T>()
} catch (_: IllegalArgumentException) {
    null
}

/**
 * Öffnet die Tafel von [exerciseId]. Liegt schon eine Tafel im Stapel, ersetzt die neue sie samt allem darüber und
 * übernimmt ihren Zurück-Weg (keine Tafel-Ketten, AB-18, NF1 konservativ); sonst kommt sie obenauf mit [back].
 * [adjust] öffnet dort einmal das Blatt „Anpassen“; [fromBelow] lässt sie von unten kommen (aus „Unter der Form“).
 */
internal fun NavHostController.openTafel(exerciseId: String, back: String, title: String?, adjust: Boolean = false, fromBelow: Boolean = false) {
    val existing = entryOf<TafelRoute>()
    if (existing == null) {
        navigate(TafelRoute(exerciseId, back, title, adjust, fromBelow))
    } else {
        navigate(TafelRoute(exerciseId, existing.toRoute<TafelRoute>().back, title, adjust)) { popUpTo<TafelRoute> { inclusive = true } }
    }
}

/**
 * „Alle Übungen“ mit [anlass] bzw. [order] (Siehe auch: „Anlass: Schlafen“, „Ohne Halten“). Liegt die Liste schon im
 * Stapel, ersetzt die neue sie (gleicher Zurück-Weg, Mehr bleibt Mehr); sonst ersetzt sie die Tafel – Tiefe ≤ 2.
 */
internal fun NavHostController.toList(anlass: String? = null, order: String? = null) {
    val list = entryOf<UebungenRoute>()
    val fromMore = list?.toRoute<UebungenRoute>()?.fromMore ?: false
    navigate(UebungenRoute(fromMore = fromMore, anlass = anlass, order = order)) {
        if (list != null) popUpTo<UebungenRoute> { inclusive = true } else popUpTo<TafelRoute> { inclusive = true }
    }
}

/** Der Name einer Übung, die der Raum gerade zeigt (Vorschlag, Zuletzt, Tut mir gut, RN-2, die laufende), für die Tafel beim Laden. */
internal fun RaumViewModel.nameOf(id: String): String? = state.value.let { s ->
    (listOfNotNull(s.suggestion, s.last) + s.marked + s.moodOptions).firstOrNull { it.key == id }?.name
        ?: s.liveUnder?.takeIf { it.exerciseId == id }?.name
}

/** Ist [this] das aktive Ziel? Wege nur von dort (ein Tipp in der Animation öffnet nichts doppelt). */
internal fun NavBackStackEntry.resumed(): Boolean = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

/**
 * Was „Meins“ auslöst (RN-6): Wege über den [nav] nur aus dem aktiven Ziel ([entry]). Tafeln kommen mit Zurück „zu
 * Meins“ ([openTafel]), der Eintrag öffnet im Logbuch ([openLogbuch]); die Stille öffnet „Stille einrichten“
 * ([onStillness]), „Muster des Tages“ das Blatt der Schale ([onDaily]); ▶ in „Tut mir gut“ beginnt im Raum ([raum]). „Neues Muster“ und ✎ öffnen den Editor
 * (Zurück zu Meins); „Als Datei sichern“ öffnet die Sicherung (RN-55b, Zurück zu Meins).
 */
internal fun meinsActions(
    vm: MeinsViewModel,
    raum: RaumViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
    onStillness: (PlaceholderBack) -> Unit,
    onDaily: () -> Unit,
): MeinsActions {
    fun go(route: Any) {
        if (entry.resumed()) nav.navigate(route)
    }
    val tafel: (String, String) -> Unit = { id, name -> if (entry.resumed()) nav.openTafel(id, TafelBack.MINE.name, name) }
    return MeinsActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onWeeksOpen = vm::setWeeksOpen,
        onLogbook = { go(LogbuchRoute()) },
        onEntry = { id -> go(LogbuchRoute(entryId = id)) },
        onFirst = tafel,
        onExercise = tafel,
        // ▶ in „Tut mir gut“: Beginnen im Raum (dort die Fragen), wie ▶ in „Alle Übungen“.
        onStart = { id -> if (entry.resumed()) raum.startExercise(id) },
        onStillness = { if (entry.resumed()) onStillness(PlaceholderBack.MINE) },
        // „+ Neues Muster“ (RN-52): erst der Startpunkt über einem leeren Editor; Schließen legt nichts an.
        onNewPattern = { if (entry.resumed()) nav.openEditor(EditorRoute(back = EditorBack.MINE.name, start = true)) },
        onEditPattern = { id, name ->
            val pattern = ExerciseIds.savedIdOf(id)
            if (pattern != null && entry.resumed()) nav.openEditor(EditorRoute(patternId = pattern, back = EditorBack.MINE.name, title = name))
        },
        onDaily = { if (entry.resumed()) onDaily() },
        onBackup = { go(SicherungRoute(SicherungBack.MINE.name)) },
    )
}

/**
 * Was das Logbuch auslöst (RN-29, RN-30, RN-57): Befinden, Löschen und Leeren im ViewModel ([vm], App-Scope); „Übung
 * öffnen ›“ zur Tafel (Zurück zum Logbuch; kam das Logbuch von der Tafel, ersetzt die neue Tafel jene), die Stille zu
 * „Stille einrichten“, „Vorher als Datei sichern ›“ zur Sicherung (RN-55c, obenauf, Zurück zum Logbuch), nach dem Leeren in
 * den Raum ([onRoom]).
 */
internal fun logbuchActions(
    vm: LogbuchViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
    onStillness: (PlaceholderBack) -> Unit,
    onRoom: () -> Unit,
): LogbuchActions = LogbuchActions(
    onBack = { if (entry.resumed()) nav.popBackStack() },
    onSetFeeling = vm::setFeeling,
    onDelete = vm::delete,
    onClear = vm::clear,
    onOpenExercise = { id, name -> if (entry.resumed()) nav.openTafel(id, TafelBack.LOG.name, name) },
    onStillness = { if (entry.resumed()) onStillness(PlaceholderBack.LOG) },
    // Obenauf (RN-55c, Tafel vor navigation N2): Zurück führt wieder ins Logbuch, Tiefe 3.
    onBackup = { if (entry.resumed()) nav.navigate(SicherungRoute(SicherungBack.LOG.name)) },
    onRoom = { if (entry.resumed()) onRoom() },
)

/**
 * Was das Blatt „Muster des Tages“ auslöst (RN-26): ↻, Speichern und Entfernen im ViewModel ([vm]), „Ausprobieren“
 * beginnt genau das gezeigte Muster über den Raum ([start]: Sicherheitsfrage, Nachfrage), „Unter der Form ›“ öffnet
 * seine Tafel, „Selbst gestalten ›“ den Editor mit seiner Folge als Entwurf. [fromList]: das Blatt liegt über „Alle
 * Übungen“ (sonst über Meins) – Tafel und Editor nennen Zurück danach. [onDismiss] schließt das Blatt.
 */
internal fun dailyActions(
    vm: DailyViewModel,
    start: (Exercise) -> Unit,
    nav: NavHostController,
    from: DailyFrom,
    drafts: EditorDrafts,
    onDismiss: () -> Unit,
): DailyActions = DailyActions(
    onDismiss = onDismiss,
    onReroll = vm::regenerate,
    onSave = vm::save,
    onUnsave = vm::unsave,
    onTry = { start(vm.state.value.daily.exercise) },
    onUnder = {
        when (from) {
            DailyFrom.LORE -> nav.openFromLore(drafts, ExerciseIds.DAILY, vm.state.value.title)
            DailyFrom.LIST -> nav.openTafel(ExerciseIds.DAILY, TafelBack.LIST.name, vm.state.value.title)
            DailyFrom.MINE -> nav.openTafel(ExerciseIds.DAILY, TafelBack.MINE.name, vm.state.value.title)
        }
    },
    onOwn = {
        val daily = vm.state.value.daily.spec.toFreePattern().toCompact()
        when (from) {
            DailyFrom.LORE -> nav.openEditorFromLore { back, title -> EditorRoute(daily = daily, back = back.name, title = title) }
            DailyFrom.LIST -> nav.openEditor(EditorRoute(daily = daily, back = EditorBack.LIST.name))
            DailyFrom.MINE -> nav.openEditor(EditorRoute(daily = daily, back = EditorBack.MINE.name))
        }
    },
)

/** Worüber das Blatt „Muster des Tages“ liegt (RN-26): Meins, „Alle Übungen“ oder die Yoga-Lehre (RN-38 „Üben mit“). */
internal enum class DailyFrom { MINE, LIST, LORE }

/**
 * Öffnet das Logbuch mit dem Blatt des Eintrags [entryId]. Liegt schon ein Logbuch im Stapel, ersetzt das neue es samt
 * allem darüber und übernimmt seinen Zurück-Weg ([back] null); sonst kommt es obenauf mit [back].
 */
internal fun NavHostController.openLogbuch(entryId: Long, back: String?) {
    val existing = entryOf<LogbuchRoute>()
    if (existing == null) {
        navigate(LogbuchRoute(entryId, back ?: LogbuchBack.MINE.name))
    } else {
        navigate(LogbuchRoute(entryId, existing.toRoute<LogbuchRoute>().back)) { popUpTo<LogbuchRoute> { inclusive = true } }
    }
}

/**
 * Was der Muster-Editor auslöst (RN-27, RN-51): Bearbeiten im ViewModel ([vm], geschrieben im App-Scope), Beginnen im
 * Raum ([raum]: Sicherheitsfrage, Nachfrage) mit genau Folge, Dauer und Stille der Seite; Wege über den [nav] nur aus dem
 * aktiven Ziel ([entry]). Bewusstes Verlassen meldet den Entwurf bei [drafts] ab (Zurück, Verwerfen, Speichern, gelöschtes
 * Muster). „Speichern“ im Dialog legt an und ersetzt den Editor durch die Tafel des neuen Musters ([replaceEditorByTafel]).
 * „*…* in der Yoga-Lehre ›“ öffnet die Muster-Karte als Blatt über dem Editor ([onLore], 2026-12-04): Der Editor bleibt das Ziel.
 */
internal fun editorActions(
    vm: EditorViewModel,
    raum: RaumViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
    drafts: EditorDrafts,
    onLore: (NavBackStackEntry, String) -> Unit,
): EditorActions {
    val route = entry.toRoute<EditorRoute>()
    return EditorActions(
        onBack = {
            if (entry.resumed()) {
                drafts.release(entry.id)
                vm.flush()
                nav.popBackStack()
            }
        },
        onMissing = {
            if (nav.currentBackStackEntry == entry) {
                drafts.release(entry.id)
                nav.popBackStack()
            }
        },
        onSelect = vm::select,
        onSeconds = vm::setSeconds,
        onAdd = vm::add,
        onRemove = vm::remove,
        onMinutes = vm::setMinutes,
        onSilence = vm::setSilence,
        onSave = { vm.save() },
        // Erst nach dem Anlegen abgemeldet: Scheitert es, bleibt der Entwurf angemeldet und geht nicht still verloren.
        onSaveAndLeave = {
            vm.save { id, name ->
                drafts.release(entry.id)
                if (nav.currentBackStackEntry == entry) nav.replaceEditorByTafel(id, name, editorBackOf(route.back))
            }
        },
        onDiscard = {
            if (entry.resumed()) {
                drafts.release(entry.id)
                nav.popBackStack()
            }
        },
        onFlush = vm::flush,
        onStart = { if (entry.resumed()) vm.start { exercise, overrides -> raum.startExercise(exercise, overrides) } },
        // Die Karte der Lehre als Blatt über dem Editor: kein Seitenwechsel über einem Entwurf (F-01).
        onLore = { id -> if (entry.resumed()) onLore(entry, id) },
        onPickStart = vm::pickStart,
        onTemplate = vm::applyTemplate,
        onUndo = vm::undo,
        onRename = vm::rename,
        onRevert = vm::revert,
    )
}

/**
 * Öffnet den Editor mit [route]. Liegt schon einer im Stapel, ersetzt der neue ihn samt allem darüber (ein Editor höchstens
 * einmal im Stapel, wie die Tafel); sonst kommt er obenauf.
 */
internal fun NavHostController.openEditor(route: EditorRoute) {
    if (entryOf<EditorRoute>() != null) navigate(route) { popUpTo<EditorRoute> { inclusive = true } } else navigate(route)
}

/**
 * Nach „Speichern“ im Dialog (RN-51): Der Editor geht, die Tafel des neuen Musters [exerciseId] kommt an seine Stelle –
 * kam er von einer Tafel (Muster des Tages; sie liegt direkt unter ihm), ersetzt die neue jene und übernimmt ihren Zurück-Weg
 * (keine Tafel-Ketten); sonst führt Zurück dorthin, woher der Editor kam ([back]: Meins, „Alle Übungen“, Yoga-Lehre oder der
 * Raum). Eine Tafel tiefer im Stapel (unter der Yoga-Lehre) bleibt liegen: Sie abzuräumen nähme die Lesestelle mit (Prüfung
 * 2026-12-04). Mit [adjust] öffnet die Tafel das Blatt „Anpassen“ („Anpassen“ am Ende eines im Editor begonnenen Musters).
 */
internal fun NavHostController.replaceEditorByTafel(exerciseId: String, name: String, back: EditorBack, adjust: Boolean = false) {
    if (previousBackStackEntry?.destination?.hasRoute<TafelRoute>() == true) {
        openTafel(exerciseId, TafelBack.MINE.name, name, adjust)
    } else {
        val tafelBack = when (back) {
            EditorBack.LIST -> TafelBack.LIST
            EditorBack.ROOM -> TafelBack.ROOM
            EditorBack.KNOWLEDGE -> TafelBack.KNOWLEDGE
            EditorBack.LOG -> TafelBack.LOG
            EditorBack.LORE -> TafelBack.LORE
            else -> TafelBack.MINE
        }
        navigate(TafelRoute(exerciseId, tafelBack.name, name, adjust)) {
            popUpTo<EditorRoute> { inclusive = true }
        }
    }
}

/** Die Folge einer generierten Übung (Muster des Tages) in Textform, als Ausgangspunkt eines Entwurfs; sonst null (4·6). */
internal fun startPatternOf(exercise: Exercise): String? = (GeneratedExercises.specOf(exercise)?.toFreePattern() ?: GeneratedExercises.freePatternOf(exercise))?.toCompact()
