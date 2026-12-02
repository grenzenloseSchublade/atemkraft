package app.atemkraft.ui.uebungen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.Pranayama
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseFilter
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

/**
 * Zustand von „Alle Übungen“ (RN-13): die Liste ([view]), die gewählten [filters] und die [order], dazu die
 * Zeile „Muster des Tages“ ([dailyActivating]: „Heute sanft aktivierend“ statt „Heute ruhig“). [loaded]: Die
 * gespeicherten Anpassungen und Markierungen sind gelesen (vorher steht die Liste mit Standardwerten).
 */
@Immutable
data class UebungenUiState(
    val view: UebungenView = UebungenView(),
    val filters: Set<ExerciseFilter> = emptySet(),
    val order: UebungenOrder = UebungenOrder.FAMILY,
    val dailyActivating: Boolean = false,
    val loaded: Boolean = false,
)

/**
 * ViewModel von „Alle Übungen“ (adr-nachtrag §3 `UebungenViewModel`): sammelt Markierungen, eigene Muster und
 * je Übung die gespeicherte Anpassung (wie der Raum, ab Erzeugung, [SharingStarted.Eagerly]) und baut daraus die
 * Liste ([uebungenView]). Beginnen gehört dem Raum (`RaumViewModel.startExercise`, Sicherheitsfrage und
 * Nachfrage dort); diese Seite speichert nichts.
 *
 * Filter und Ordnung sind Zustand dieser Seite, kein gespeicherter Schlüssel: Sie stehen im [saved]
 * (`SavedStateHandle`, in Tests null) und überstehen so Drehen, die Tafel und das Ende des Prozesses im
 * Hintergrund. Die Ordnung beginnt mit dem Wert der Route (`order`, für spätere Wege aus Wissen), sonst Familie.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class UebungenViewModel(
    settings: SettingsRepository,
    patterns: SavedPatternsRepository,
    exercises: ExerciseRepository,
    private val saved: SavedStateHandle? = null,
) : ViewModel() {

    private val filters = MutableStateFlow(filtersOf(saved?.get<String>(FILTERS_KEY)))
    private val order = MutableStateFlow(orderOf(saved?.get<String>(ORDER_KEY) ?: saved?.get<String>(ROUTE_ORDER_KEY)))

    private val own: Flow<List<Exercise>> = patterns.patterns.map { list -> list.map { it.exercise } }.distinctUntilChanged()

    /** Je Übung die gespeicherte Anpassung; wechseln die eigenen Muster, sammelt es neu. */
    private val overrides: Flow<Map<String, IntervalOverrides?>> = own.flatMapLatest { saved ->
        val ids = exercises.guidedByFamily.flatMap { (_, list) -> list.map { it.id } } + saved.map { it.id }
        if (ids.isEmpty()) flowOf(emptyMap()) else combine(ids.map { id -> settings.exerciseIntervals(id).map { id to it } }) { it.toMap() }
    }

    val state: StateFlow<UebungenUiState> = combine(
        combine(own, overrides, settings.markedExercises) { list, map, marked -> Triple(list, map, marked) },
        filters,
        order,
        exercises.daily,
    ) { (list, map, marked), active, sort, daily ->
        val view = uebungenView(
            UebungenInput(
                guidedByFamily = exercises.guidedByFamily,
                habits = exercises.programs,
                own = list,
                overrides = map,
                marked = marked,
                filters = active,
                order = sort,
                yogaIds = Pranayama.exerciseIds,
            ),
        )
        UebungenUiState(view = view, filters = active, order = sort, dailyActivating = daily.activating, loaded = true)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, UebungenUiState(filters = filters.value, order = order.value))

    /** Einen Filter an- oder abschalten (UND mit den übrigen). */
    fun setFilter(filter: ExerciseFilter, on: Boolean) = keepFilters(if (on) filters.value + filter else filters.value - filter)

    /** „Filter zurücksetzen“ (RN-42 #filter-leer). */
    fun resetFilters() = keepFilters(emptySet())

    fun setOrder(value: UebungenOrder) {
        order.value = value
        saved?.set(ORDER_KEY, value.name)
    }

    private fun keepFilters(value: Set<ExerciseFilter>) {
        filters.value = value
        saved?.set(FILTERS_KEY, value.joinToString(",") { it.name })
    }

    private companion object {
        const val FILTERS_KEY = "uebungen_filters"
        const val ORDER_KEY = "uebungen_order"

        /** Argument der Route `UebungenRoute(order = …)`; unbekannte Werte gelten als Familie (CODE-05). */
        const val ROUTE_ORDER_KEY = "order"

        fun filtersOf(value: String?): Set<ExerciseFilter> = value.orEmpty().split(',').mapNotNull { name -> ExerciseFilter.entries.firstOrNull { it.name == name } }.toSet()

        fun orderOf(value: String?): UebungenOrder = UebungenOrder.entries.firstOrNull { it.name == value } ?: UebungenOrder.FAMILY
    }
}
