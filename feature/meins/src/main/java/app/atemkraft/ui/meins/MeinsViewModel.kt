package app.atemkraft.ui.meins

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.PatternNames
import app.atemkraft.data.SavedPattern
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.DailyPattern
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.listRhythm
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.playback.engine.SessionPlanFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/**
 * Zustand von „Meins“ (RN-6): [view] null, solange Logbuch und Muster noch nicht gelesen sind (die Seite zeigt dann
 * nur Kopf und Satz, kein „Noch keine Sitzung“, das gleich wieder verschwindet); [weeksOpen] „Vier Wochen“
 * aufgeklappt (gemerkt wie 2.11, `own_history_weeks_open`); [dailyActivating] für die Zeile „Muster des Tages“.
 */
@Immutable
data class MeinsUiState(
    val view: MeinsView? = null,
    val weeksOpen: Boolean = false,
    val dailyActivating: Boolean = false,
)

/**
 * ViewModel von „Meins“ (adr-nachtrag §3): Logbuch, eigene Muster samt gespeicherter Anpassung, Markierungen, die
 * gemerkte Stille und „Serie zeigen“; daraus [meinsView]. Gelesen wird ab Erzeugung ([SharingStarted.Eagerly]),
 * geschrieben nur „Vier Wochen“ – im [appScope], damit Zurück direkt nach dem Tipp nichts verliert. [today] und
 * [zone] kommen von außen (Tests und Szenen setzen eine feste Uhr). Kein neuer Schlüssel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MeinsViewModel(
    private val settings: SettingsRepository,
    logbook: LogbookRepository,
    patterns: SavedPatternsRepository,
    exercises: ExerciseRepository,
    private val appScope: CoroutineScope,
    private val today: () -> LocalDate,
    private val zone: ZoneId,
) : ViewModel() {

    private val saved: Flow<List<SavedPattern>> = patterns.patterns

    /** Der Kalendertag der Seite; [refreshDay] bei jeder Rückkehr – nach Mitternacht rücken Woche, Gruppen und Serie mit. */
    private val day = MutableStateFlow(today())

    /** Je eigenes Muster die gespeicherte Anpassung: Dauer und Kurve der Zeile sind, was die Tafel beginnt. */
    private val overrides: Flow<Map<String, IntervalOverrides?>> = saved.map { list -> list.map { it.exercise.id } }.distinctUntilChanged().flatMapLatest { ids ->
        if (ids.isEmpty()) flowOf(emptyMap()) else combine(ids.map { id -> settings.exerciseIntervals(id).map { id to it } }) { it.toMap() }
    }

    private val personal = combine(settings.markedExercises, settings.meditationSettings, settings.showStreak) { marked, still, streak ->
        val stillness = if (ExerciseIds.MEDITATION in marked) {
            MarkedItem.Stillness(SessionPlanFactory.stillnessMinutes(still), openEnded = still.mode == MeditationMode.FREE)
        } else {
            null
        }
        Triple(marked, stillness, streak)
    }

    val state: StateFlow<MeinsUiState> = combine(
        combine(logbook.entries, saved, overrides) { entries, list, map -> Triple(entries, list, map) },
        personal,
        combine(settings.historyWeeksOpen, day) { weeksOpen, date -> weeksOpen to date },
        exercises.daily,
    ) { (entries, list, map), (marked, stillness, streak), (weeksOpen, date), daily ->
        val view = meinsView(
            MeinsInput(
                entries = entries,
                favorites = exercises.favorites(marked, list),
                stillness = stillness,
                patterns = list.map { patternItem(it, map[it.exercise.id]) },
                showStreak = streak,
                today = date,
                zone = zone,
                lookup = lookupOf(list),
            ),
        )
        MeinsUiState(view = view, weeksOpen = weeksOpen, dailyActivating = daily.activating)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MeinsUiState())

    /** Beim Öffnen und bei jeder Rückkehr: Ein neuer Tag rückt Woche, Bilanz und Serie weiter (wie 2.11 bei jedem Zeichnen). */
    fun refreshDay() {
        day.value = today()
    }

    /** „Vier Wochen“ auf- oder zuklappen; gemerkt wie im Tab „Eigene“ von 2.11. */
    fun setWeeksOpen(open: Boolean) {
        appScope.launch { settings.setHistoryWeeksOpen(open) }
    }
}

/**
 * Zustand des Logbuchs (RN-29): [sections] null, solange es noch nicht gelesen ist; [count] alle Einträge (für
 * „Alle 33 Einträge löschen?“); [year] das laufende Jahr (ein Monat eines anderen Jahrs nennt sein Jahr).
 */
@Immutable
data class LogbuchUiState(val sections: List<LogSection>? = null, val count: Int = 0, val year: Int = 0) {
    /** Die Zeile zum Eintrag [id], wenn es ihn (noch) gibt – das Blatt „Eintrag“ hängt an ihr. */
    fun line(id: Long?): LogLine? = id?.let { wanted -> sections?.firstNotNullOfOrNull { s -> s.lines.firstOrNull { it.id == wanted } } }
}

/**
 * ViewModel des Logbuchs (adr-nachtrag §3): die Gruppen aus [logbuchView]. Geschrieben wird im [appScope] mit
 * denselben Funktionen wie 2.11 (`LogbookRepository.setFeeling`, `delete`, `clear`): Das Befinden ist nur ein Wort
 * am Eintrag (SEC-LEGAL-04), Löschen und Leeren fragen vorher in der Seite nach.
 */
class LogbuchViewModel(
    private val logbook: LogbookRepository,
    patterns: SavedPatternsRepository,
    private val appScope: CoroutineScope,
    private val today: () -> LocalDate,
    private val zone: ZoneId,
) : ViewModel() {

    /** Der Kalendertag der Seite; [refreshDay] bei jeder Rückkehr – nach Mitternacht wandern „Heute“ und „Gestern“ mit. */
    private val day = MutableStateFlow(today())

    val state: StateFlow<LogbuchUiState> = combine(logbook.entries, patterns.patterns, day) { entries, list, date ->
        LogbuchUiState(logbuchView(entries, date, zone, lookupOf(list)), entries.size, date.year)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LogbuchUiState())

    /** Beim Öffnen und bei jeder Rückkehr: Ein neuer Tag ordnet die Gruppen neu. */
    fun refreshDay() {
        day.value = today()
    }

    /** Befinden setzen, ändern oder mit null entfernen (RN-30). */
    fun setFeeling(id: Long, feeling: Feeling?) {
        appScope.launch { logbook.setFeeling(id, feeling) }
    }

    /** Einen Eintrag löschen (nach der Nachfrage im Blatt). */
    fun delete(id: Long) {
        appScope.launch { logbook.delete(id) }
    }

    /** Das ganze Logbuch leeren (nach der Nachfrage im Fuß, RN-57); Muster, Markierungen und Einstellungen bleiben. */
    fun clear() {
        appScope.launch { logbook.clear() }
    }
}

/**
 * Zustand des Blatts „Muster des Tages“ (RN-26): das heutige Muster, ob es schon in „Meins“ liegt ([saved], aus
 * Herkunft und Zahlen, nie aus dem Namen) und die Stille danach, mit der „Ausprobieren“ beginnt ([silenceMinutes],
 * 0 = keine; wie ein Tipp auf ▶ in „Alle Übungen“). [loaded]: die gespeicherten Muster sind gelesen.
 */
@Immutable
data class DailyUiState(
    val daily: DailyPattern,
    val saved: Boolean = false,
    val silenceMinutes: Int = 0,
    val loaded: Boolean = false,
) {
    /** Der Name, unter dem es in „Meins“ landet, und der Titel der Karte (nach Stil und Form, ohne Ziffern). */
    val title: String get() = PatternNames.dailyTitle(daily.spec)
}

/**
 * ViewModel des Blatts „Muster des Tages“ (RN-26): das Muster aus [exercises] (deterministisch je Tag, ↻ würfelt
 * neu), gespeichert über dieselben Funktionen wie 2.11 (`save`, `unsave`, `isDailySaved`) – mit dem Titel nach Stil
 * und Form als Name ([DailyUiState.title]). Geschrieben wird im [appScope]. Beginnen gehört dem Raum.
 */
class DailyViewModel(
    private val exercises: ExerciseRepository,
    private val patterns: SavedPatternsRepository,
    settings: SettingsRepository,
    private val appScope: CoroutineScope,
) : ViewModel() {

    private val silence = combine(settings.sessionDisplay.map { it.silenceAfter }, settings.meditationSettings) { on, still -> on to still }

    val state: StateFlow<DailyUiState> = combine(exercises.daily, patterns.patterns, silence) { daily, list, (on, still) ->
        val adjustment = ExerciseAdjustment.of(daily.exercise, null, ExerciseAdjustment.silenceDefaultOf(daily.exercise, on, still))
        DailyUiState(daily, saved = patterns.isDailySaved(daily, list), silenceMinutes = adjustment.silenceMinutes, loaded = true)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DailyUiState(exercises.currentDaily()))

    /** Beim Öffnen und bei jeder Rückkehr: ein neuer Tag bringt ein neues Muster (wie 2.11 beim Betreten des Tabs). */
    fun checkDay() {
        exercises.currentDaily()
    }

    /** ↻ „Neu würfeln“. */
    fun regenerate() {
        exercises.regenerateDaily()
    }

    /** In „Meins“ speichern; ein gespeichertes mit gleichen Zahlen wird nicht doppelt angelegt. */
    fun save() {
        val current = state.value
        appScope.launch { patterns.save(current.daily, current.title) }
    }

    /** Aus „Meins“ entfernen (nach dem zweiten Tipp, F-03): räumt Anpassung, Bestätigung und Markierung mit weg. */
    fun unsave() {
        val daily = state.value.daily
        appScope.launch { patterns.unsave(daily) }
    }
}

/** Ein eigenes Muster als Zeile von „Meins“, mit seiner gespeicherten Anpassung ([overrides]). */
internal fun patternItem(saved: SavedPattern, overrides: IntervalOverrides?): PatternItem {
    val shown = SessionPlanFactory.adjusted(saved.exercise, overrides)
    return PatternItem(
        id = saved.exercise.id,
        name = saved.exercise.name,
        form = PatternNames.formOf(saved.pattern),
        fromDaily = saved.origin == PatternOrigin.SAVED_DAILY,
        seconds = shown.estimatedTotalSeconds(),
        rhythm = shown.listRhythm(),
    )
}

/** Übungen auflösen: gespeicherte Muster aus der Liste der DB (nie aus einem Stand, der hinterherhinkt), sonst eingebaut. */
private fun lookupOf(saved: List<SavedPattern>): ExerciseLookup {
    val own: Map<String, Exercise> = saved.associate { it.exercise.id to it.exercise }
    return ExerciseLookup { id -> if (ExerciseIds.savedIdOf(id) != null) own[id] else BuiltInExercises.all.firstOrNull { it.id == id } }
}
