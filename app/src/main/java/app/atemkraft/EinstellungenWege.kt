package app.atemkraft

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import app.atemkraft.ui.einstellungen.EinstellungenActions
import app.atemkraft.ui.einstellungen.EinstellungenScreen
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.raum.PlaceholderBack
import app.atemkraft.ui.raum.PlaceholderTarget

// Wege der Einstellungen (Scheibe 7, RN-11, RN-50, RN-57), aus der Schale ausgelagert wie WissenWege.kt: das Ziel
// `EinstellungenRoute` und was die Seite auslöst. Einstellungen sind Ebene 1 (aus „Mehr“, Zurück öffnet Mehr wieder,
// NF6); „Stimmen ›“, „Sicherung ›“ und „Über Atemkraft ›“ liegen darüber (Ebene 2). Bis Scheibe 7 P2/P3 führen Stimmen zur
// Übergangsseite von 2.11 und Sicherung und Über zum ehrlichen Platzhalter, Zurück dann „zu Einstellungen“. Wege nur aus
// dem aktiven Ziel ([resumed]).

/**
 * Das Ziel „Einstellungen“ im NavHost: ViewModel aus [factory], [version] für „Über Atemkraft“ (aus `BuildConfig` der
 * Schale), unten die Mini-Leiste einer laufenden Übung ([miniBar]).
 */
internal fun NavGraphBuilder.einstellungenGraph(
    nav: NavHostController,
    factory: ViewModelProvider.Factory,
    version: String,
    miniBar: @Composable () -> Unit,
) {
    composable<EinstellungenRoute> { entry ->
        val route = entry.toRoute<EinstellungenRoute>()
        val einstellungen: EinstellungenViewModel = viewModel(factory = factory)
        val settingsState by einstellungen.state.collectAsStateWithLifecycle()
        EinstellungenScreen(
            state = settingsState,
            actions = remember(einstellungen, entry) { einstellungenActions(einstellungen, nav, entry) },
            fromMore = route.fromMore,
            version = version,
            miniBar = miniBar,
        )
    }
}

/**
 * Was die Einstellungen auslösen, an ihr ViewModel ([vm]) und den NavHost gebunden. „Vorher in eine Datei sichern“ aus
 * der Nachfrage RN-57 kommt nach dem Schließen der Schicht (`closeThen`), die Seite ist dann wieder oben.
 */
internal fun einstellungenActions(vm: EinstellungenViewModel, nav: NavHostController, entry: NavBackStackEntry): EinstellungenActions {
    fun go(route: Any) {
        if (entry.resumed()) nav.navigate(route)
    }
    return EinstellungenActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onForm = vm::setForm,
        onDark = vm::setDark,
        onHaptics = vm::setHaptics,
        onTone = vm::setTone,
        onVoice = vm::setVoice,
        onSoundMode = vm::setSoundMode,
        onTransition = vm::setTransition,
        onVolume = vm::setVolume,
        onHapticWave = vm::setHapticWave,
        onGongLong = vm::setGongLong,
        onPreviewTone = vm::previewTone,
        onPreviewGong = vm::previewGong,
        onStopPreview = vm::stopPreview,
        onStillnessCalm = vm::setStillnessCalm,
        onStillnessTime = vm::setStillnessTime,
        onStillnessRing = vm::setStillnessRing,
        onAutoCalm = vm::setAutoCalm,
        onShowSeconds = vm::setShowSeconds,
        onShowNext = vm::setShowNext,
        onShowProgress = vm::setShowProgress,
        onAfterglow = vm::setAfterglow,
        onSilenceAfter = vm::setSilenceAfter,
        onShowSafety = vm::setShowSafety,
        onAskFeeling = vm::setAskFeeling,
        onShowStreak = vm::setShowStreak,
        onClearLog = vm::clearLog,
        onAcknowledgeReset = vm::acknowledgeReset,
        onVoices = { go(StimmenRoute) },
        onBackup = { go(PlatzhalterRoute(PlaceholderTarget.BACKUP.name, back = PlaceholderBack.SETTINGS.name)) },
        onAbout = { go(PlatzhalterRoute(PlaceholderTarget.ABOUT.name, back = PlaceholderBack.SETTINGS.name)) },
    )
}
