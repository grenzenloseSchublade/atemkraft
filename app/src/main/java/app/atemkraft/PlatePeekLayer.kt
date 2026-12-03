package app.atemkraft

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.Exercise
import app.atemkraft.ui.tafel.PlatePeekSheet
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.tafel.TafelUiState
import app.atemkraft.ui.tafel.TafelViewModel
import app.atemkraft.ui.tafel.platePeekArgs

/**
 * Eine offene Kurz-Tafel (navigation N2, NF1): die Übung [exerciseId] mit ihrem Namen [title] (leer = unbekannt) als Blatt über
 * dem Eintrag [over] (Kennung des `NavBackStackEntry` der Lese-Seite bzw. Tafel, von der aus sie geöffnet wurde). Übersteht
 * Drehen und das Neuerstellen der Activity ([PlatePeek.Saver]); nichts davon wird gespeichert.
 */
@Immutable
internal data class PlatePeek(val exerciseId: String, val title: String, val over: String) {
    companion object {
        val Saver: Saver<PlatePeek?, Any> = listSaver(
            save = { peek -> if (peek == null) emptyList() else listOf(peek.exerciseId, peek.title, peek.over) },
            restore = { list -> if (list.size == FIELDS) PlatePeek(list[0], list[1], list[2]) else null },
        )

        private const val FIELDS = 3
    }
}

/**
 * Die Kurz-Tafel [peek] über ihrer Seite [over] (der oberste Eintrag): ihr ViewModel ([plate]) ist eine [TafelViewModel] je Übung im
 * Speicher dieser Seite (geht mit ihr), gelesen aus denselben Quellen wie die Tafel. „Beginnen“ beginnt über den Raum ([onStart]:
 * genau die Anpassung, die das Blatt zeigt; Sicherheitsfrage und Nachfrage der Schale); „Ganze Tafel ›“ öffnet die Seite wie bisher
 * ein Querverweis ([openFullPlate]). [onClose] schließt das Blatt.
 */
@Composable
internal fun PlatePeekLayer(
    peek: PlatePeek,
    over: NavBackStackEntry,
    factory: ViewModelProvider.Factory,
    onStart: (Exercise, IntervalOverrides?) -> Unit,
    nav: NavHostController,
    onClose: () -> Unit,
    plate: TafelViewModel = viewModel(viewModelStoreOwner = over, key = "$PEEK_KEY${peek.exerciseId}", factory = factory, extras = peekExtras(over, peek)),
) {
    val state by plate.state.collectAsStateWithLifecycle()
    val start by rememberUpdatedState(onStart)
    PlatePeekSheet(
        state = state,
        onDismiss = onClose,
        onStart = {
            val ready = plate.state.value as? TafelUiState.Ready
            if (ready != null) start(ready.exercise, plate.startOverrides())
        },
        onFullPlate = { if (nav.currentBackStackEntry == over) nav.openFullPlate(over, peek.exerciseId, peek.title.ifEmpty { null }) },
    )
}

/** Die Argumente der Kurz-Tafel über denen ihrer Seite: Übung und Name wie in `TafelRoute`. */
private fun peekExtras(over: NavBackStackEntry, peek: PlatePeek) = MutableCreationExtras(over.defaultViewModelCreationExtras).apply {
    set(DEFAULT_ARGS_KEY, platePeekArgs(peek.exerciseId, peek.title.ifEmpty { null }))
}

/**
 * „Ganze Tafel ›“ aus der Kurz-Tafel über [over]: Über einer Tafel („Siehe auch“) ersetzt die neue sie (keine Tafel-Ketten,
 * [openTafel]); über einer Lese-Seite tritt die Tafel an deren Stelle ([openFromReading], Hierarchie ≤ 2) – die Lesestelle geht
 * dann wie bisher (konservativ, Frage an den Eigentümer).
 */
internal fun NavHostController.openFullPlate(over: NavBackStackEntry, exerciseId: String, title: String?) {
    if (over.destination.hasRoute<TafelRoute>()) openTafel(exerciseId, TafelBack.ROOM.name, title) else openFromReading(over, exerciseId, title)
}

/** Schlüssel des ViewModels einer Kurz-Tafel im Speicher ihrer Seite (eins je Übung, getrennt vom eigenen der Tafel). */
private const val PEEK_KEY = "kurz-tafel:"
