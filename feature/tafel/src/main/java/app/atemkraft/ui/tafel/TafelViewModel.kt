package app.atemkraft.ui.tafel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.SafetySettings
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.engine.AdjustField
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Zustand der Tafel: lädt (Name schon bekannt, SA-28), steht oder fehlt (zurück, CODE-05, RN-42 lf6). */
sealed interface TafelUiState {
    /** Noch nichts gelesen: Kopf mit Zurück und [title] als `paneTitle`, Inhalt leer. */
    @Immutable
    data class Loading(val title: String?) : TafelUiState

    /**
     * Die Tafel: [view] aus der Übung mit ihrer Anpassung [adjustment] (gespeichert oder eben im Blatt gewählt; null
     * bei Gewohnheiten), [marked] „Tut mir gut“ (nur bei [markable]), [formStyle] die Atemfigur der Vorschau, [nowMs]
     * die Uhr für „Zuletzt geübt“. [askFirst]: Vor dem Beginnen kommt die Sicherheitsfrage (RN-17, Fußzeile des
     * Blatts); [saves]: die Anpassung bleibt gespeichert (nicht beim Muster des Tages).
     */
    @Immutable
    data class Ready(
        val exercise: Exercise,
        val view: TafelView,
        val marked: Boolean,
        val markable: Boolean,
        val formStyle: BreathFormStyle,
        val nowMs: Long,
        val adjustment: ExerciseAdjustment? = null,
        val askFirst: Boolean = false,
        val saves: Boolean = true,
    ) : TafelUiState {
        /** Mit dieser Anpassung beginnt „Beginnen“ (Was dasteht, ist, was läuft). */
        val overrides: IntervalOverrides? get() = view.start?.overrides
    }

    /** Die Übung gibt es nicht (mehr): Die Seite geht zurück. */
    data object Missing : TafelUiState
}

/**
 * ViewModel der Tafel (adr-nachtrag §3 `TafelViewModel`): die Übung der Route (`exerciseId` im [saved]) – eingebaute
 * einmal über [exercises] (`byId`), gespeicherte Muster live über [patterns] (`observeSaved`, nach dem Löschen fehlt sie) –
 * mit ihrer Anpassung (`iv_<id>_*`), der Vorgabe „Danach Stille“ (wie der Raum), der Markierung, der Atemfigur, der
 * Sicherheitsfrage und der neuesten Sitzung aus dem Logbuch. Gelesen wird ab Erzeugung ([SharingStarted.Eagerly]).
 *
 * Anpassen (RN-16): Die Tafel übernimmt das Gespeicherte, bis hier etwas geändert wird; danach gilt die eigene
 * Eingabe ([own]) – sie wartet nicht auf den DataStore, „Beginnen“ direkt nach einem Tipp startet, was dasteht
 * ([startOverrides]). Jeder Schritt speichert die ganze Anpassung bzw. löscht sie, wenn alles wieder auf der Vorgabe
 * steht; das Muster des Tages speichert nichts (sein Inhalt wechselt täglich, wie 2.11).
 *
 * Geschrieben wird im [appScope] (Lebensdauer des Prozesses), damit „Zurück“ direkt nach dem Tipp nichts verliert
 * (wie 2.11, `DetailDestination`); immer der neueste Stand, nacheinander ([writeLock]). Beginnen gehört dem Raum.
 */
class TafelViewModel(
    private val settings: SettingsRepository,
    private val patterns: SavedPatternsRepository,
    private val exercises: ExerciseRepository,
    logbook: LogbookRepository,
    private val appScope: CoroutineScope,
    private val nowMs: () -> Long,
    saved: SavedStateHandle,
) : ViewModel() {

    private val exerciseId: String = saved.get<String>(EXERCISE_KEY).orEmpty()
    private val title: String? = saved.get<String>(TITLE_KEY)

    /** Das Muster des Tages speichert keine Anpassung (sein Inhalt wechselt täglich, wie 2.11). */
    private val saves: Boolean = exerciseId != ExerciseIds.DAILY

    /** Die eigene Eingabe seit dem Öffnen; null = es gilt das Gespeicherte. */
    private val own = MutableStateFlow<ExerciseAdjustment?>(null)
    private val writeLock = Mutex()

    /** Läuft gerade Duplizieren oder Wiederherstellen: Ein Doppeltipp legt keine zweite Kopie an und tauscht nicht zurück. */
    private var versionJob: Job? = null

    /** DB-Id eines gespeicherten Musters („muster-7“ → 7), sonst null. */
    private val patternId: Long? = ExerciseIds.savedIdOf(exerciseId)

    /**
     * Eingebaute einmal (ARC-5: Seite und Start zeigen dasselbe), gespeicherte Muster folgen der DB samt Herkunft und
     * vorheriger Fassung (RN-31); nach dem Löschen fehlt die Übung.
     */
    private val source: Flow<Found?> = if (patternId != null) {
        patterns.observeSaved(patternId).map { saved ->
            saved?.let { Found(it.exercise, TafelPattern(fromDaily = it.origin == PatternOrigin.SAVED_DAILY, canRestore = it.canRestore)) }
        }
    } else {
        flowOf(exercises.byId(exerciseId)?.let { Found(it, null) })
    }

    private val silenceSetting: Flow<Pair<Boolean, MeditationConfig>> =
        combine(settings.sessionDisplay.map { it.silenceAfter }, settings.meditationSettings) { on, still -> on to still }.distinctUntilChanged()

    private val last: Flow<SessionLogEntry?> = logbook.entries.map { latestOf(it, exerciseId) }.distinctUntilChanged()

    private val personal: Flow<Personal> = combine(settings.markedExercises, settings.breathFormName, settings.safetySettings) { marked, form, safety ->
        Personal(exerciseId in marked, breathFormStyleOf(form), safety)
    }

    /** Was gilt: die eigene Eingabe ([Chosen.own]) oder das Gespeicherte. */
    private val chosen: Flow<Chosen> = combine(settings.exerciseIntervals(exerciseId), own) { stored, mine -> Chosen(stored.takeIf { saves }, mine) }

    val state: StateFlow<TafelUiState> = combine(source, chosen, silenceSetting, personal, last) { lookup, choice, silence, mine, recent ->
        val (silenceOn, still) = silence
        val found = lookup?.exercise
        if (found == null) {
            TafelUiState.Missing
        } else {
            val adjustment = if (found.guided) {
                val silenceDefault = ExerciseAdjustment.silenceDefaultOf(found, silenceOn, still)
                // Die eigene Eingabe über ihre Anpassung neu auf die Übung gelegt: Ändert sich die Vorgabe der Stille
                // oder das Muster, stimmt sie trotzdem.
                ExerciseAdjustment.of(found, choice.own?.overrides ?: choice.stored.takeIf { choice.own == null }, silenceDefault)
            } else {
                null
            }
            TafelUiState.Ready(
                exercise = found,
                view = tafelView(found, adjustment, recent, lookup?.pattern),
                marked = mine.marked,
                markable = exercises.isMarkable(exerciseId) && exerciseId != ExerciseIds.MEDITATION,
                formStyle = mine.form,
                nowMs = nowMs(),
                adjustment = adjustment,
                // Eingestuft, wie „Beginnen“ sie startet (SI-06): mit 20 s Halten fragt auch die Box erst.
                askFirst = mine.safety.requiresConfirm(adjustment?.adjusted(found) ?: found),
                saves = saves,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TafelUiState.Loading(title ?: exercises.byId(exerciseId)?.name))

    /** ◉ „Tut mir gut“: schreibt `marked_exercises` im App-Scope. */
    fun setMarked(marked: Boolean) {
        if (!exercises.isMarkable(exerciseId)) return
        appScope.launch { settings.setExerciseMarked(exerciseId, marked) }
    }

    /** Ein Schritt im Blatt „Anpassen“ (RN-16); an der Grenze geschieht nichts. */
    fun step(field: AdjustField, delta: Int) {
        val current = current() ?: return
        val next = current.step(field, delta)
        if (next != current) choose(next)
    }

    /** ↺ „Anpassungen zurücksetzen“: alles auf die Vorgaben der Übung, die gespeicherte Anpassung wird gelöscht. */
    fun reset() {
        val current = current() ?: return
        if (current.modified) choose(current.reset())
    }

    /**
     * Die Anpassung, mit der „Beginnen“ startet – auch wenn der Zustand die letzte Eingabe noch nicht trägt (ein Tipp
     * direkt danach): die eigene Eingabe, sonst das Gespeicherte, wie die Tafel es zeigt.
     */
    fun startOverrides(): IntervalOverrides? {
        own.value?.let { return it.overrides }
        return (state.value as? TafelUiState.Ready)?.overrides
    }

    /** Die Anpassung, auf die der nächste Schritt wirkt: die letzte eigene Eingabe, sonst die gezeigte. */
    private fun current(): ExerciseAdjustment? = own.value ?: (state.value as? TafelUiState.Ready)?.adjustment

    private fun choose(next: ExerciseAdjustment) {
        own.value = next
        if (!saves) return
        appScope.launch {
            writeLock.withLock {
                // Immer den neuesten Stand: Schnelle Tipps überholen einander nicht.
                val latest = own.value ?: return@withLock
                val overrides = latest.overrides
                if (overrides != null) settings.setExerciseIntervals(exerciseId, overrides) else settings.clearExerciseIntervals(exerciseId)
            }
        }
    }

    /**
     * Löschen eines gespeicherten Musters (RN-31, nach der Nachfrage): Das Repository räumt Anpassung, Sicherheits-
     * Bestätigung und Markierung mit weg (SEC-PRIV-04); danach fehlt das Muster und die Seite geht zurück. Eine eigene
     * Eingabe, die noch geschrieben werden soll, verfällt vorher – sonst bliebe `iv_muster-*` nach dem Löschen liegen.
     */
    fun delete() {
        val id = patternId ?: return
        own.value = null
        appScope.launch { writeLock.withLock { patterns.delete(id) } }
    }

    /**
     * „Duplizieren“ (RN-31, wie 2.11): legt „<Name> (Kopie)“ ([copyName]) mit der Dauer an, die die Tafel zeigt, und
     * meldet die Kopie ([onCopied] mit Kennung und Namen, auf dem Hauptthread), damit die Schale sie öffnet. Solange
     * das läuft, tut ein weiterer Tipp nichts ([versionJob]).
     */
    fun duplicate(copyName: (String) -> String, onCopied: (exerciseId: String, name: String) -> Unit) {
        val id = patternId ?: return
        if (versionJob?.isActive == true) return
        versionJob = appScope.launch {
            // Nach dem letzten Schritt: Die Kopie trägt die Dauer, die die Tafel zeigt.
            val copy = writeLock.withLock { patterns.duplicate(id, copyName) } ?: return@launch
            withContext(Dispatchers.Main) { onCopied(ExerciseIds.saved(copy.id), copy.exercise.name) }
        }
    }

    /**
     * „Vorherige Fassung wiederherstellen“ (RN-31): tauscht mit der vorherigen Fassung (umkehrbar). Die Anpassung der
     * Dauer wandert dabei in die abgelegte Fassung und fällt (wie 2.11); die eigene Eingabe gilt deshalb nicht mehr.
     * Ein Doppeltipp tauscht nicht gleich zurück ([versionJob]).
     */
    fun restorePrevious() {
        val id = patternId ?: return
        if (versionJob?.isActive == true) return
        own.value = null
        versionJob = appScope.launch { writeLock.withLock { patterns.restorePrevious(id) } }
    }

    /** Die Übung der Route; bei einem gespeicherten Muster dazu, was die Tafel über es wissen muss. */
    private data class Found(val exercise: Exercise, val pattern: TafelPattern?)

    /** Was aus den Einstellungen der Person kommt. */
    private data class Personal(val marked: Boolean, val form: BreathFormStyle, val safety: SafetySettings)

    /** Gespeicherte Anpassung ([stored], null beim Muster des Tages) und die eigene Eingabe ([own]). */
    private data class Chosen(val stored: IntervalOverrides?, val own: ExerciseAdjustment?)

    internal companion object {
        /** Argumente der Route `TafelRoute(exerciseId, back, title, adjust)` und der Kurz-Tafel ([platePeekArgs]). */
        const val EXERCISE_KEY = "exerciseId"
        const val TITLE_KEY = "title"
    }
}
