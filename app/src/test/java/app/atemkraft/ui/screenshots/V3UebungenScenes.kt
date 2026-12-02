package app.atemkraft.ui.screenshots

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.Pranayama
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.Situation
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.raum.RaumQuestions
import app.atemkraft.ui.theme.v3.AtemraumTheme
import app.atemkraft.ui.uebungen.UebungenActions
import app.atemkraft.ui.uebungen.UebungenInput
import app.atemkraft.ui.uebungen.UebungenOrder
import app.atemkraft.ui.uebungen.UebungenScreen
import app.atemkraft.ui.uebungen.UebungenUiState
import app.atemkraft.ui.uebungen.uebungenView

/**
 * Szenen der Scheibe 3 („Alle Übungen“, RN-13, RN-14 #bis3/#filter/#az/#reg-form, RN-42 #filter-leer) für die
 * Gates des [ScreenshotHarness]: Prototyp-Daten der Tafeln (RN-NOTIZEN) – zwei eigene Muster (Abendwelle auf
 * 15 min angepasst, Ruhig ausklingen), markiert Nadi Shodhana und Abendwelle; dazu Anlässe (RN-46) und Suchen
 * (RN-14). Kein Referenzbild.
 */
internal object V3Uebungen {
    private val guided = BreathingFamily.entries
        .map { f -> f to BuiltInExercises.all.filter { it.family == f && it.guided } }
        .filter { (_, list) -> list.isNotEmpty() }
    private val evening = GeneratedExercises.exerciseFrom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))), "muster-1", "Abendwelle", 10)
    private val calm = GeneratedExercises.exerciseFrom(
        FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 2), FreePhase(FreePhaseType.OUT, 6))),
        "muster-2",
        "Ruhig ausklingen",
        5,
    )

    fun state(
        filters: Set<ExerciseFilter> = emptySet(),
        order: UebungenOrder = UebungenOrder.FAMILY,
        overrides: Map<String, IntervalOverrides?> = mapOf("muster-1" to IntervalOverrides(duration = 15)),
        anlass: Situation? = null,
        query: String = "",
    ) = UebungenUiState(
        view = uebungenView(
            UebungenInput(
                guidedByFamily = guided,
                habits = BuiltInExercises.all.filter { !it.guided },
                own = listOf(evening, calm),
                overrides = overrides,
                marked = setOf("nadi-shodhana", "muster-1"),
                filters = filters,
                order = order,
                yogaIds = Pranayama.exerciseIds,
                anlass = anlass,
                query = query,
            ),
        ),
        filters = filters,
        order = order,
        loaded = true,
        anlass = anlass,
    )

    val all = state()
    val short = state(setOf(ExerciseFilter.SHORT))
    val allFilters = state(ExerciseFilter.entries.toSet())

    /** Bhramari auf 5 min angepasst: Mit allen drei Filtern passt nichts (RN-42 #filter-leer). */
    val empty = state(ExerciseFilter.entries.toSet(), overrides = mapOf("bhramari" to IntervalOverrides(duration = 20)))
    val shape = state(order = UebungenOrder.SHAPE)
    val az = state(order = UebungenOrder.AZ)

    /** Anlässe (RN-46): kurz, mit Notruf-Satz und Gewohnheiten, sanft und kräftig getrennt. */
    val stress = state(anlass = Situation.ACUTE_STRESS)
    val breathless = state(anlass = Situation.BREATHLESSNESS)
    val awake = state(anlass = Situation.HIGH_PHASE)

    /** Suchen (RN-14), die Eingabe steht in der Pille ([V3UebungenScene] `query`). */
    const val Q_478 = "478"
    const val Q_YOGA = "Yoga"
    const val Q_CALM = "beruhigen"
    const val Q_EVENING = "Abend"
    const val Q_NONE = "Kopfschmerzen"

    fun search(query: String) = state(query = query)

    val actions = UebungenActions(
        onBack = {},
        onFilter = { _, _ -> },
        onResetFilters = {},
        onOrder = {},
        onOpen = { _, _ -> },
        onStart = {},
        onDaily = {},
        onYoga = {},
        onMine = {},
        onAnlass = {},
        onQuery = {},
        onShowFamilies = {},
    )
}

/** „Alle Übungen“ aus „Mehr“; mit [minimized] die Mini-Leiste einer laufenden Übung, mit [safety] die Sicherheitsfrage darüber. */
@Composable
internal fun V3UebungenScene(state: UebungenUiState, minimized: Boolean = false, safety: Boolean = false, query: String = "") {
    AtemraumTheme {
        UebungenScreen(
            // Je Eingabe ein eigener Zustand: Der Harness setzt alle Szenen in derselben Komposition.
            query = remember(query) { TextFieldState(query) },
            state = state,
            actions = V3Uebungen.actions,
            fromMore = true,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
        if (safety) RaumQuestions(V3Raum.safety, V3Raum.actions)
    }
}
