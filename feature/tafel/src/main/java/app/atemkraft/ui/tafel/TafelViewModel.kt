package app.atemkraft.ui.tafel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Zustand der Tafel: lädt (Name schon bekannt, SA-28), steht oder fehlt (zurück, CODE-05, RN-42 lf6). */
sealed interface TafelUiState {
    /** Noch nichts gelesen: Kopf mit Zurück und [title] als `paneTitle`, Inhalt leer. */
    @Immutable
    data class Loading(val title: String?) : TafelUiState

    /**
     * Die Tafel: [view] aus der Übung mit ihrer gespeicherten Anpassung, [marked] „Tut mir gut“ (nur bei
     * [markable]), [formStyle] die Atemfigur der Vorschau, [nowMs] die Uhr für „Zuletzt geübt“.
     */
    @Immutable
    data class Ready(
        val exercise: Exercise,
        val view: TafelView,
        val marked: Boolean,
        val markable: Boolean,
        val formStyle: BreathFormStyle,
        val nowMs: Long,
    ) : TafelUiState {
        /** Mit dieser Anpassung beginnt „Beginnen“ (Was dasteht, ist, was läuft). */
        val overrides: IntervalOverrides? get() = view.start?.overrides
    }

    /** Die Übung gibt es nicht (mehr): Die Seite geht zurück. */
    data object Missing : TafelUiState
}

/**
 * ViewModel der Tafel (adr-nachtrag §3 `TafelViewModel`): die Übung der Route (`exerciseId` im [saved]) – eingebaute
 * einmal über [exercises] (`byId`), gespeicherte Muster live über [patterns] (`observe`, nach dem Löschen fehlt sie) –
 * mit ihrer gespeicherten Anpassung (`iv_<id>_*`), der Vorgabe „Danach Stille“ (wie der Raum), der Markierung, der
 * Atemfigur und der neuesten Sitzung aus dem Logbuch. Gelesen wird ab Erzeugung ([SharingStarted.Eagerly]).
 *
 * Geschrieben wird im [appScope] (Lebensdauer des Prozesses), damit „Zurück“ direkt nach dem Tipp nichts verliert
 * (wie 2.11, `DetailDestination`). Diese Seite speichert keinen eigenen Wert; Beginnen gehört dem Raum.
 */
class TafelViewModel(
    private val settings: SettingsRepository,
    patterns: SavedPatternsRepository,
    private val exercises: ExerciseRepository,
    logbook: LogbookRepository,
    private val appScope: CoroutineScope,
    private val nowMs: () -> Long,
    saved: SavedStateHandle,
) : ViewModel() {

    private val exerciseId: String = saved.get<String>(EXERCISE_KEY).orEmpty()
    private val title: String? = saved.get<String>(TITLE_KEY)

    /** Eingebaute einmal (ARC-5: Seite und Start zeigen dasselbe), gespeicherte Muster folgen der DB. */
    private val exercise: Flow<Exercise?> = if (ExerciseIds.savedIdOf(exerciseId) != null) {
        patterns.observe(exerciseId)
    } else {
        flowOf(exercises.byId(exerciseId))
    }

    private val silenceSetting: Flow<Pair<Boolean, MeditationConfig>> =
        combine(settings.sessionDisplay.map { it.silenceAfter }, settings.meditationSettings) { on, still -> on to still }.distinctUntilChanged()

    private val last: Flow<SessionLogEntry?> = logbook.entries.map { latestOf(it, exerciseId) }.distinctUntilChanged()

    private val personal: Flow<Pair<Boolean, BreathFormStyle>> =
        combine(settings.markedExercises, settings.breathFormName) { marked, form -> (exerciseId in marked) to breathFormStyleOf(form) }

    val state: StateFlow<TafelUiState> = combine(
        exercise,
        settings.exerciseIntervals(exerciseId),
        silenceSetting,
        personal,
        last,
    ) { found: Exercise?, stored: IntervalOverrides?, silence: Pair<Boolean, MeditationConfig>, mine: Pair<Boolean, BreathFormStyle>, recent: SessionLogEntry? ->
        val (silenceOn, still) = silence
        val (marked, form) = mine
        if (found == null) {
            TafelUiState.Missing
        } else {
            val adjustment = if (found.guided) {
                // Das Muster des Tages speichert keine Anpassung (sein Inhalt wechselt täglich, wie 2.11).
                ExerciseAdjustment.of(found, stored.takeIf { exerciseId != ExerciseIds.DAILY }, ExerciseAdjustment.silenceDefaultOf(found, silenceOn, still))
            } else {
                null
            }
            TafelUiState.Ready(
                exercise = found,
                view = tafelView(found, adjustment, recent),
                marked = marked,
                markable = exercises.isMarkable(exerciseId) && exerciseId != ExerciseIds.MEDITATION,
                formStyle = form,
                nowMs = nowMs(),
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TafelUiState.Loading(title ?: exercises.byId(exerciseId)?.name))

    /** ◉ „Tut mir gut“: schreibt `marked_exercises` im App-Scope. */
    fun setMarked(marked: Boolean) {
        if (!exercises.isMarkable(exerciseId)) return
        appScope.launch { settings.setExerciseMarked(exerciseId, marked) }
    }

    private companion object {
        /** Argumente der Route `TafelRoute(exerciseId, back, title)`. */
        const val EXERCISE_KEY = "exerciseId"
        const val TITLE_KEY = "title"
    }
}
