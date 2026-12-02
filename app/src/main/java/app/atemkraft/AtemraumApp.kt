package app.atemkraft

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Situation
import app.atemkraft.ui.ablauf.AblaufActions
import app.atemkraft.ui.ablauf.AblaufOverlay
import app.atemkraft.ui.ablauf.AblaufViewModel
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.ablauf.StilleActions
import app.atemkraft.ui.ablauf.StilleScreen
import app.atemkraft.ui.ablauf.StilleViewModel
import app.atemkraft.ui.ablauf.flowStatusLine
import app.atemkraft.ui.atemlehre.YogaLehreScreen
import app.atemkraft.ui.components.inertWhen
import app.atemkraft.ui.einstellungen.EinstellungenActions
import app.atemkraft.ui.einstellungen.EinstellungenScreen
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.glossary.GlossaryScreen
import app.atemkraft.ui.raum.MehrSheet
import app.atemkraft.ui.raum.PlaceholderBack
import app.atemkraft.ui.raum.PlaceholderScreen
import app.atemkraft.ui.raum.PlaceholderTarget
import app.atemkraft.ui.raum.RaumActions
import app.atemkraft.ui.raum.RaumQuestions
import app.atemkraft.ui.raum.RaumScreen
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.settings.SettingsViewModel
import app.atemkraft.ui.settings.VoicesScreen
import app.atemkraft.ui.tafel.TafelActions
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.tafel.TafelInitial
import app.atemkraft.ui.tafel.TafelScreen
import app.atemkraft.ui.tafel.TafelSheets
import app.atemkraft.ui.tafel.TafelUiState
import app.atemkraft.ui.tafel.TafelViewModel
import app.atemkraft.ui.tafel.tafelBackOf
import app.atemkraft.ui.theme.AtemkraftTheme
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemraumTheme
import app.atemkraft.ui.uebungen.UebungenActions
import app.atemkraft.ui.uebungen.UebungenOrder
import app.atemkraft.ui.uebungen.UebungenScreen
import app.atemkraft.ui.uebungen.UebungenViewModel
import kotlinx.serialization.Serializable

/** Start und Ziel jedes Wegs (N1): der Raum. */
@Serializable
object RaumRoute

/**
 * Ehrlicher Platzhalter einer Seite, die eine spätere Scheibe baut: [target] ist der Name eines
 * [PlaceholderTarget] (als Text, damit kein Enum-Serializer in die Routen muss). [back]: Name eines
 * [PlaceholderBack], woher die Seite kam und wie Zurück heißt – aus „Mehr“ führt es zu offenem Mehr (NF6), aus
 * „Alle Übungen“ dorthin, aus dem Editor (✎) zur Tafel; unbekannt gilt der Raum (CODE-05). [exerciseId] beim
 * Editor, [title] der Name (auch eines eigenen Musters, das die eingebauten Übungen nicht kennen).
 */
@Serializable
data class PlatzhalterRoute(val target: String, val exerciseId: String? = null, val back: String = PlaceholderBack.ROOM.name, val title: String? = null)

/**
 * „Alle Übungen“ (RN-13, Ebene 1): aus „Mehr“ ([fromMore], Zurück öffnet Mehr wieder, NF6) und aus dem Fuß von
 * RN-2. [anlass] (Name einer `Situation`, für „Anlass: Wach“ aus RN-17 und Wege aus Wissen) und [order] (Name
 * einer `UebungenOrder`) wirken beim Öffnen; unbekannte Werte gelten als Grundzustand (CODE-05).
 */
@Serializable
data class UebungenRoute(val fromMore: Boolean = false, val anlass: String? = null, val order: String? = null)

/**
 * Yoga-Lehre (Übergang bis zur Scheibe Wissen): die Seite von 2.11 im alten Look, aus „Mehr in der Yoga-Lehre ›“.
 * [focus]: Kennung einer Muster-Karte (aus der Lehre einer Tafel), die aufgeklappt oben steht – wie 2.11 aus der
 * Detailseite; unbekannt oder null: die Seite von oben.
 */
@Serializable
data class LehreUebergangRoute(val focus: String? = null)

/** Begriffe (Übergang bis zur Scheibe 6): die Seite von 2.11 im alten Look, aus „Alle Begriffe ›“ der Blätter der Tafel. */
@Serializable
object BegriffeUebergangRoute

/**
 * Tafel einer Übung (RN-3, Ebene 1 aus dem Raum, Ebene 2 aus „Alle Übungen“): [exerciseId] eingebaut oder eigenes
 * Muster („muster-7“), [back] Name eines `TafelBack` (wie Zurück heißt; unbekannt = Raum, CODE-05), [title] der Name
 * für Kopf und `paneTitle`, solange die Übung lädt (SA-28). [adjust] öffnet das Blatt „Anpassen“ einmal (vom Ende
 * einer Übung, RN-21 #ende, KL-7). Es liegt höchstens eine Tafel im Stapel ([openTafel]).
 */
@Serializable
data class TafelRoute(val exerciseId: String, val back: String = TafelBack.ROOM.name, val title: String? = null, val adjust: Boolean = false)

/**
 * „Stille einrichten“ (RN-23): aus „Lieber nur Stille“ im Raum, dem Fuß von RN-2, „Stille einrichten“
 * in RN-44 und dem Shortcut „Meditation“; „Stille beginnen“ führt zurück in den Raum und beginnt dort.
 * [fromMore] wie bei [PlatzhalterRoute].
 */
@Serializable
data class StilleRoute(val fromMore: Boolean = false)

/** Stimmen (Übergang bis Scheibe 7): die Seite von 2.11 im alten Look, aus „Klang & Stimme“ (RN-24 „Stimme laden ›“). */
@Serializable
object StimmenRoute

/** Vorläufige Einstellungen (RN-11 Ausschnitt, RN-50); [fromMore] wie bei [PlatzhalterRoute]. Die ganze Seite folgt in Scheibe 6. */
@Serializable
data class EinstellungenRoute(val fromMore: Boolean = true)

/**
 * Schale der neuen Oberfläche „Atemraum“ (nur hinter `BuildConfig.V3_UI`, docs/konzept/navigation.md):
 * ein NavHost ohne Tabs mit dem Raum als Start (N1), die Schicht „Mehr“ darüber und das Vollbild des
 * Ablaufs als Overlay über allem (die App darunter ist dann inert); minimiert steht die Mini-Leiste
 * unten (RN-22). Hier treffen Raum und Ablauf aufeinander – sie kennen einander nicht (CODE-01).
 *
 * Ein neuer Start (Countdown) öffnet das Vollbild; [openSession] (Tipp auf die Benachrichtigung,
 * `PlaybackService.ACTION_OPEN_SESSION`) ebenso, danach meldet [onConsumeOpenSession] es als erledigt –
 * erst, wenn der Kern gefragt ist (eine neu erzeugte Activity kennt den Zustand des Ablaufs noch nicht).
 * Shortcuts (navigation §6): „Resonanz-Atmung“ legt sie als Form in den Raum, „Stille“ öffnet Stille
 * einrichten (RN-23); „Zuletzt“ und die Erinnerung landen im Raum (E-4 offen). Nach der ersten Sitzung
 * fragt die App einmal nach der Benachrichtigung, wie 2.11. [stilleFactory], [uebungenFactory] und [tafelFactory] bauen
 * die ViewModels von „Stille einrichten“, „Alle Übungen“ und der Tafel je Besuch der Seite (Tests geben ihre eigenen).
 *
 * Beginnen gehört dem Raum, auch von einer Seite aus (▶ in „Alle Übungen“, „Beginnen“ auf der Tafel): Sicherheitsfrage
 * und Nachfrage stehen deshalb hier über dem NavHost ([RaumQuestions]); die Tafel bleibt unter dem Vollbild liegen
 * (ihre Bewegung steht dann), ein Abbruch im Countdown führt zu ihr zurück. „Zurück in den Raum“ am Ende führt
 * wirklich in den Raum, auch wenn auf einer Seite begonnen wurde (navigation §4).
 */
@Composable
internal fun AtemraumApp(
    openSession: Boolean,
    onConsumeOpenSession: () -> Unit,
    shortcut: AppShortcut? = null,
    raumViewModel: RaumViewModel = viewModel(factory = v3Container().raumViewModelFactory()),
    ablaufViewModel: AblaufViewModel = viewModel(factory = v3Container().ablaufViewModelFactory()),
    navController: NavHostController = rememberNavController(),
    stilleFactory: ViewModelProvider.Factory = v3Container().stilleViewModelFactory(),
    uebungenFactory: ViewModelProvider.Factory = v3Container().uebungenViewModelFactory(),
    tafelFactory: ViewModelProvider.Factory = v3Container().tafelViewModelFactory(),
) {
    val raum by raumViewModel.state.collectAsStateWithLifecycle()
    val flow by ablaufViewModel.state.collectAsStateWithLifecycle()
    val announcement by ablaufViewModel.announcement.collectAsStateWithLifecycle()
    val notificationAsked by ablaufViewModel.notificationAsked.collectAsStateWithLifecycle()
    val form = ablaufViewModel.form
    var expanded by rememberSaveable { mutableStateOf(false) }
    var moreOpen by rememberSaveable { mutableStateOf(false) }
    var moreOnReturn by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(raumViewModel) {
        raumViewModel.refreshDaypart()
        onPauseOrDispose { }
    }
    // Ein neuer Start öffnet das Vollbild; ohne Sitzung gibt es nichts zu öffnen.
    LaunchedEffect(flow.stage) {
        when (flow.stage) {
            Stage.COUNTDOWN -> expanded = true
            Stage.HIDDEN -> expanded = false
            else -> Unit
        }
    }
    val consumeOpenSession by rememberUpdatedState(onConsumeOpenSession)
    LaunchedEffect(openSession) {
        if (openSession) {
            // Den Kern selbst fragen: Der Zustand hier kommt erst, wenn alle Einstellungen geladen sind.
            if (ablaufViewModel.sessionPresent()) expanded = true
            consumeOpenSession()
        }
    }
    val askNotifications = rememberNotificationAsk(asked = notificationAsked, onAsk = ablaufViewModel::markNotificationAsked)
    var lastStage by remember { mutableStateOf(flow.stage) }
    LaunchedEffect(flow.stage) {
        val ended = flow.stage == Stage.ENDED || flow.stage == Stage.HIDDEN
        if (ended && (lastStage == Stage.BREATH || lastStage == Stage.SILENCE)) askNotifications()
        lastStage = flow.stage
    }
    // Eine Politik mit dem Kern (`EngineState.keepsScreenOn`): nicht in der Pause und nicht in einer Stille „Zum Einschlafen“.
    KeepScreenOnWhile(flow.keepScreenOn)

    val overlayOpen = expanded && flow.stage != Stage.HIDDEN
    val openStille: () -> Unit = remember(navController) {
        {
            moreOnReturn = false
            navController.navigate(StilleRoute()) { launchSingleTop = true }
        }
    }
    val ablaufActions = remember(ablaufViewModel, openStille, navController) {
        AblaufActions(
            onMinimize = { expanded = false },
            onTogglePause = ablaufViewModel::togglePause,
            onSkipCountdown = ablaufViewModel::skipCountdown,
            onContinue = ablaufViewModel::continueOpen,
            // Am Ende ist es „Zurück in den Raum“: auch wenn auf einer Seite begonnen wurde, ohne Mehr wieder zu öffnen.
            onStop = {
                val ended = ablaufViewModel.state.value.stage == Stage.ENDED
                ablaufViewModel.stop()
                if (ended) {
                    moreOnReturn = false
                    navController.popBackStack(RaumRoute, inclusive = false)
                }
            },
            onAgain = ablaufViewModel::again,
            onMute = ablaufViewModel::toggleMute,
            onSilenceAfter = ablaufViewModel::setSilenceAfter,
            onToSilence = ablaufViewModel::toSilence,
            onWhere = ablaufViewModel::whereAmI,
            onAnswer = ablaufViewModel::answer,
            onMarked = ablaufViewModel::setMarked,
            onWhereShown = ablaufViewModel::whereShown,
            onReclaimSound = ablaufViewModel::reclaimSound,
            onSkipAfterglow = ablaufViewModel::skipAfterglow,
            // „Anpassen“ (RN-5b, RN-21 #ende): Ende schließen, der Eintrag bleibt; nach einer eingerichteten Stille dann
            // Stille einrichten mit der letzten Wahl, nach einer Übung ihre Tafel mit offenem Blatt „Anpassen“ (KL-7).
            onAdjust = {
                val ended = ablaufViewModel.state.value
                ablaufViewModel.closeEnd()
                val id = ended.exerciseId
                if (ended.ownStillness || id == null) {
                    openStille()
                } else {
                    moreOnReturn = false
                    val back = if (navController.currentBackStackEntry?.destination?.hasRoute<UebungenRoute>() == true) TafelBack.LIST else TafelBack.ROOM
                    navController.openTafel(id, back.name, ended.name, adjust = true)
                }
            },
        )
    }
    val openPage: (PlaceholderTarget, String?, Boolean) -> Unit = remember(navController, raumViewModel) {
        { target, exerciseId, fromMore ->
            moreOnReturn = fromMore
            when (target) {
                PlaceholderTarget.SETTINGS -> navController.navigate(EinstellungenRoute(fromMore))

                PlaceholderTarget.ALL_EXERCISES -> navController.navigate(UebungenRoute(fromMore))

                // „Unter der Form“ (Lasche, RN-2, RN-44): die Tafel dieser Übung, mit 1 Tipp (K5).
                PlaceholderTarget.PLATE -> exerciseId?.let { id -> navController.openTafel(id, TafelBack.ROOM.name, raumViewModel.nameOf(id)) }

                else -> navController.navigate(PlatzhalterRoute(target.name, exerciseId, back = (if (fromMore) PlaceholderBack.MORE else PlaceholderBack.ROOM).name))
            }
        }
    }
    val raumActions = remember(raumViewModel, openPage, openStille) {
        RaumActions(
            onMore = { moreOpen = true },
            onStart = raumViewModel::start,
            onStillness = openStille,
            onMood = raumViewModel::chooseMood,
            onCloseMood = raumViewModel::closeMood,
            onOpen = { target, id -> openPage(target, id, false) },
            onConfirmSafety = raumViewModel::confirmSafety,
            onDismissSafety = raumViewModel::dismissSafety,
            onConfirmConflict = raumViewModel::confirmConflict,
            onContinueRunning = {
                raumViewModel.dismissConflict()
                expanded = true
            },
            onDismissConflict = raumViewModel::dismissConflict,
        )
    }
    val miniBar: @Composable () -> Unit = {
        if (!overlayOpen) {
            MiniFlowBar(
                state = flow,
                form = { form.value },
                onOpen = { expanded = true },
                onTogglePause = ablaufViewModel::togglePause,
                onStop = ablaufViewModel::stop,
                onContinue = ablaufViewModel::continueOpen,
            )
        }
    }
    LaunchedEffect(shortcut) {
        when (shortcut) {
            AppShortcut.RESONANCE -> raumViewModel.feature(AppShortcut.RESONANCE_EXERCISE_ID)
            AppShortcut.MEDITATION -> openStille()
            AppShortcut.LAST, null -> Unit
        }
    }
    val live = flow.stage == Stage.COUNTDOWN || flow.stage == Stage.BREATH || flow.stage == Stage.SILENCE
    // Nachklang nur im Vollbild: Minimiert gibt es nichts zu sehen, Nachspüren wartet in der Leiste (NF3).
    LaunchedEffect(flow.afterglow, overlayOpen) {
        if (flow.afterglow && !overlayOpen) ablaufViewModel.skipAfterglow()
    }

    AtemraumTheme {
        Box(Modifier.fillMaxSize().background(AtemColors.Night)) {
            NavHost(
                navController = navController,
                startDestination = RaumRoute,
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).inertWhen(overlayOpen),
                enterTransition = { slideInHorizontally(tween(AtemMotion.NavPush)) { it } },
                exitTransition = { slideOutHorizontally(tween(AtemMotion.NavPush)) { -it / PARALLAX } },
                popEnterTransition = { slideInHorizontally(tween(AtemMotion.NavPush)) { -it / PARALLAX } },
                popExitTransition = { slideOutHorizontally(tween(AtemMotion.NavPush)) { it } },
            ) {
                composable<RaumRoute> {
                    // NF6: Zurück aus einer Seite, die aus „Mehr“ kam, öffnet Mehr wieder.
                    LaunchedEffect(Unit) {
                        if (moreOnReturn) {
                            moreOnReturn = false
                            moreOpen = true
                        }
                    }
                    RaumScreen(
                        state = raum,
                        actions = raumActions,
                        liveForm = if (live) ({ form.value }) else null,
                        miniBar = miniBar,
                        status = if (overlayOpen) null else flowStatusLine(flow),
                    )
                }
                composable<EinstellungenRoute> { entry ->
                    val route = entry.toRoute<EinstellungenRoute>()
                    val einstellungen: EinstellungenViewModel = viewModel(factory = v3Container().einstellungenViewModelFactory())
                    val settingsState by einstellungen.state.collectAsStateWithLifecycle()
                    // Nur im aktiven Ziel (zweimal Zurück in der Animation nähme sonst auch den Raum vom Stapel).
                    val back: () -> Unit = dropUnlessResumed { navController.popBackStack() }
                    EinstellungenScreen(
                        state = settingsState,
                        actions = remember(einstellungen) { einstellungenActions(einstellungen, back) },
                        fromMore = route.fromMore,
                        miniBar = miniBar,
                    )
                }
                composable<StilleRoute> { entry ->
                    val route = entry.toRoute<StilleRoute>()
                    val stille: StilleViewModel = viewModel(factory = stilleFactory)
                    val stilleState by stille.state.collectAsStateWithLifecycle()
                    // Beginnen: zurück in den Raum, dort startet die Stille – läuft noch etwas, fragt der Raum (RN-25 #konflikt).
                    // Nur im aktiven Ziel: Ein zweiter Tipp in der Animation startet nichts doppelt und fragt nicht nach.
                    val begin: () -> Unit = dropUnlessResumed {
                        stille.chosen()?.let { config ->
                            navController.popBackStack(RaumRoute, inclusive = false)
                            raumViewModel.startStillness(config)
                        }
                    }
                    val back: () -> Unit = dropUnlessResumed { navController.popBackStack() }
                    val voices: () -> Unit = dropUnlessResumed { navController.navigate(StimmenRoute) }
                    StilleScreen(
                        state = stilleState,
                        actions = remember(stille) { stilleActions(stille, onBack = back, onBegin = begin, onVoices = voices) },
                        fromMore = route.fromMore,
                        miniBar = miniBar,
                    )
                }
                composable<StimmenRoute> {
                    StimmenUebergang(onBack = dropUnlessResumed { navController.popBackStack() })
                }
                composable<UebungenRoute> { entry ->
                    val route = entry.toRoute<UebungenRoute>()
                    val uebungen: UebungenViewModel = viewModel(factory = uebungenFactory)
                    val uebungenState by uebungen.state.collectAsStateWithLifecycle()
                    UebungenScreen(
                        state = uebungenState,
                        actions = remember(uebungen, entry) { uebungenActions(uebungen, raumViewModel, navController, entry) },
                        fromMore = route.fromMore,
                        miniBar = miniBar,
                    )
                }
                composable<LehreUebergangRoute> { entry ->
                    val route = entry.toRoute<LehreUebergangRoute>()
                    LehreUebergang(
                        miniBar = miniBar,
                        focus = route.focus,
                        onBack = dropUnlessResumed { navController.popBackStack() },
                        // Eine Übung aus der Lehre ersetzt die Lehre im Stapel: Tiefe ≤ 2, Zurück führt zu „Alle Übungen“.
                        // Kam die Lehre von einer Tafel, ersetzt die neue Tafel jene (keine Tafel-Ketten, AB-18).
                        onOpenExercise = { id ->
                            if (entry.resumed()) {
                                val name = BuiltInExercises.all.firstOrNull { it.id == id }?.name
                                if (navController.hasTafel()) {
                                    navController.openTafel(id, TafelBack.LIST.name, name)
                                } else {
                                    navController.navigate(TafelRoute(id, TafelBack.LIST.name, name)) {
                                        popUpTo<LehreUebergangRoute> { inclusive = true }
                                    }
                                }
                            }
                        },
                    )
                }
                composable<BegriffeUebergangRoute> {
                    BegriffeUebergang(miniBar = miniBar, onBack = dropUnlessResumed { navController.popBackStack() })
                }
                composable<TafelRoute> { entry ->
                    val route = entry.toRoute<TafelRoute>()
                    val tafel: TafelViewModel = viewModel(factory = tafelFactory)
                    val tafelState by tafel.state.collectAsStateWithLifecycle()
                    TafelScreen(
                        state = tafelState,
                        actions = remember(tafel, entry) { tafelActions(tafel, raumViewModel, navController, entry) },
                        back = tafelBackOf(route.back),
                        miniBar = miniBar,
                        // Die Tafel bleibt unter dem Vollbild komponiert (AB-26); ihre Bewegung steht solange.
                        covered = overlayOpen,
                        initial = TafelInitial(sheet = if (route.adjust) TafelSheets.ADJUST else null),
                    )
                }
                composable<PlatzhalterRoute> { entry ->
                    val route = entry.toRoute<PlatzhalterRoute>()
                    // Unbekanntes Ziel (CODE-05): zurück, statt etwas Falsches zu zeigen.
                    val target = PlaceholderTarget.entries.firstOrNull { it.name == route.target }
                    if (target == null) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                        return@composable
                    }
                    PlaceholderScreen(
                        target = target,
                        exerciseName = route.title ?: route.exerciseId?.let { id -> BuiltInExercises.all.firstOrNull { it.id == id }?.name },
                        back = PlaceholderBack.entries.firstOrNull { it.name == route.back } ?: PlaceholderBack.ROOM,
                        onBack = { navController.popBackStack() },
                        miniBar = miniBar,
                    )
                }
            }
            // Beginnen fragt hier, über jeder Seite: Sicherheitsfrage und Nachfrage (RN-17 #dialog, RN-22 #konflikt).
            RaumQuestions(raum, raumActions)
            if (moreOpen && !overlayOpen) {
                MehrSheet(
                    onDismiss = { moreOpen = false },
                    onOpen = { target -> openPage(target, null, true) },
                )
            }
            if (overlayOpen) {
                AblaufOverlay(
                    state = flow,
                    form = { form.value },
                    announcement = announcement,
                    actions = ablaufActions,
                    modifier = Modifier.pointerInput(Unit) {
                        // Das Vollbild liegt über allem: Was es selbst nicht nimmt, geht nicht an die App darunter.
                        awaitEachGesture { awaitFirstDown(requireUnconsumed = false) }
                    },
                )
            }
        }
    }
}

/** Was „Stille einrichten“ auslöst, an ihr ViewModel gebunden; Beginnen, Zurück und Stimmen gehören der Schale. */
private fun stilleActions(vm: StilleViewModel, onBack: () -> Unit, onBegin: () -> Unit, onVoices: () -> Unit) = StilleActions(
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
)

/**
 * Stimmen als Übergang bis Scheibe 7 (RN-33 kommt dort): die Seite von 2.11 in ihrem alten Look und mit
 * ihrem ViewModel, damit „Stimme laden ›“ in der Vorschau nicht ins Leere führt. Bindet die Sprachausgabe
 * des Geräts an (alt und Kern), damit beide Seiten wissen, ob eine Stimme spricht.
 */
@Composable
private fun StimmenUebergang(onBack: () -> Unit, settings: SettingsViewModel = viewModel(factory = v3Container().settingsViewModelFactory)) {
    val container = v3Container()
    LaunchedEffect(Unit) {
        container.meditationController.checkSpeech()
        container.sessionEngine.checkSpeech()
    }
    val state by settings.state.collectAsStateWithLifecycle()
    AtemkraftTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            VoicesScreen(state = state, actions = settings.actions, onBack = onBack)
        }
    }
}

/**
 * Was „Alle Übungen“ auslöst: Filter, Ordnung, Anlass und Suche im eigenen ViewModel, Beginnen im Raum ([raum], dort die
 * Fragen), Wege über den [nav] – nur aus dem aktiven Ziel ([entry], wie `dropUnlessResumed`), damit ein zweiter
 * Tipp in der Animation nichts doppelt öffnet. Die Zeile öffnet die Tafel (Ebene 2, Zurück heißt „Zurück zu Alle
 * Übungen“); „Muster des Tages“ (Scheibe 5) und Meins bleiben ehrliche Platzhalter.
 */
private fun uebungenActions(
    vm: UebungenViewModel,
    raum: RaumViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
): UebungenActions {
    fun go(route: Any) {
        if (entry.resumed()) nav.navigate(route)
    }
    // Platzhalter aus dieser Seite: Zurück führt hierher und heißt „Zurück zu Alle Übungen“.
    val fromList = PlaceholderBack.LIST.name
    return UebungenActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onFilter = vm::setFilter,
        onResetFilters = vm::resetFilters,
        onOrder = vm::setOrder,
        onOpen = { id, name -> if (entry.resumed()) nav.openTafel(id, TafelBack.LIST.name, name) },
        onStart = raum::startExercise,
        onDaily = { go(PlatzhalterRoute(PlaceholderTarget.DAILY.name, back = fromList)) },
        onYoga = { go(LehreUebergangRoute()) },
        onMine = { go(PlatzhalterRoute(PlaceholderTarget.MINE.name, back = fromList)) },
        onAnlass = vm::setAnlass,
        onQuery = vm::setQuery,
        onShowFamilies = vm::showFamilies,
    )
}

/**
 * Was die Tafel auslöst: ◉ und Anpassen im eigenen ViewModel ([vm], App-Scope), Beginnen im Raum ([raum]) mit genau
 * der Anpassung, die die Tafel zeigt, auch direkt nach einem Schritt (Was dasteht, ist, was läuft); Wege über den [nav] nur aus dem aktiven Ziel ([entry]). Eine
 * Übung aus „Siehe auch“ ersetzt die Tafel ([openTafel]); Anlass und Atemform führen zu „Alle Übungen“ ([toList]).
 * Fehlt die Übung (gelöschtes Muster), geht die Seite zurück – nur, solange sie oben liegt (RN-42 lf6). Muster
 * (RN-31): ✎ führt zum Platzhalter des Editors (Scheibe 5), Löschen und Wiederherstellen schreibt das ViewModel,
 * Duplizieren öffnet die Kopie an Stelle der Tafel.
 */
private fun tafelActions(
    vm: TafelViewModel,
    raum: RaumViewModel,
    nav: NavHostController,
    entry: NavBackStackEntry,
): TafelActions {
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
        onLore = { id -> go(LehreUebergangRoute(focus = id)) },
        onGlossary = { go(BegriffeUebergangRoute) },
        onExercise = { id, name -> if (entry.resumed()) nav.openTafel(id, TafelBack.ROOM.name, name) },
        onAnlass = { situation: Situation -> if (entry.resumed()) nav.toList(anlass = situation.name) },
        onShape = { _: BreathShape -> if (entry.resumed()) nav.toList(order = UebungenOrder.SHAPE.name) },
        onStep = vm::step,
        onReset = vm::reset,
        onEdit = {
            // Der Editor kommt mit Scheibe 5; bis dahin ein ehrlicher Platzhalter, Zurück führt zur Tafel.
            val ready = vm.state.value as? TafelUiState.Ready
            go(PlatzhalterRoute(PlaceholderTarget.EDITOR.name, ready?.exercise?.id, back = PlaceholderBack.PLATE.name, title = ready?.exercise?.name))
        },
        onDelete = vm::delete,
        // Die Kopie ersetzt die Tafel (keine Tafel-Ketten) und übernimmt ihren Zurück-Weg – nur, solange sie oben liegt.
        onDuplicate = { copyName -> vm.duplicate(copyName) { id, name -> if (nav.currentBackStackEntry == entry) nav.openTafel(id, TafelBack.ROOM.name, name) } },
        onRestore = vm::restorePrevious,
    )
}

/** Liegt eine Tafel im Stapel? */
private fun NavHostController.hasTafel(): Boolean = entryOf<TafelRoute>() != null

/** Der oberste Eintrag der Route [T] im Stapel, sonst null (`getBackStackEntry` wirft, wenn es keinen gibt). */
private inline fun <reified T : Any> NavHostController.entryOf(): NavBackStackEntry? = try {
    getBackStackEntry<T>()
} catch (_: IllegalArgumentException) {
    null
}

/**
 * Öffnet die Tafel von [exerciseId]. Liegt schon eine Tafel im Stapel, ersetzt die neue sie samt allem darüber und
 * übernimmt ihren Zurück-Weg (keine Tafel-Ketten, AB-18, NF1 konservativ); sonst kommt sie obenauf mit [back].
 * [adjust] öffnet dort einmal das Blatt „Anpassen“.
 */
private fun NavHostController.openTafel(exerciseId: String, back: String, title: String?, adjust: Boolean = false) {
    val existing = entryOf<TafelRoute>()
    if (existing == null) {
        navigate(TafelRoute(exerciseId, back, title, adjust))
    } else {
        navigate(TafelRoute(exerciseId, existing.toRoute<TafelRoute>().back, title, adjust)) { popUpTo<TafelRoute> { inclusive = true } }
    }
}

/**
 * „Alle Übungen“ mit [anlass] bzw. [order] (Siehe auch: „Anlass: Schlafen“, „Ohne Halten“). Liegt die Liste schon im
 * Stapel, ersetzt die neue sie (gleicher Zurück-Weg, Mehr bleibt Mehr); sonst ersetzt sie die Tafel – Tiefe ≤ 2.
 */
private fun NavHostController.toList(anlass: String? = null, order: String? = null) {
    val list = entryOf<UebungenRoute>()
    val fromMore = list?.toRoute<UebungenRoute>()?.fromMore ?: false
    navigate(UebungenRoute(fromMore = fromMore, anlass = anlass, order = order)) {
        if (list != null) popUpTo<UebungenRoute> { inclusive = true } else popUpTo<TafelRoute> { inclusive = true }
    }
}

/** Der Name einer Übung, die der Raum gerade zeigt (Vorschlag, Zuletzt, Tut mir gut, RN-2), für die Tafel beim Laden. */
private fun RaumViewModel.nameOf(id: String): String? = state.value.let { s ->
    (listOfNotNull(s.suggestion, s.last) + s.marked + s.moodOptions).firstOrNull { it.key == id }?.name
}

/** Ist [this] das aktive Ziel? Wege nur von dort (ein Tipp in der Animation öffnet nichts doppelt). */
private fun NavBackStackEntry.resumed(): Boolean = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

/**
 * Yoga-Lehre als Übergang bis zur Scheibe Wissen (RN-38 kommt dort): die Seite von 2.11 in ihrem alten Look, damit
 * „Mehr in der Yoga-Lehre ›“ und das Wort „Yoga“ nicht ins Leere führen (wie die Stimmen in Scheibe 2). Darunter die
 * Mini-Leiste der neuen Oberfläche ([miniBar]): Eine minimierte Übung bleibt auch hier erreichbar (navigation.md).
 */
@Composable
private fun LehreUebergang(miniBar: @Composable () -> Unit, focus: String?, onBack: () -> Unit, onOpenExercise: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AtemkraftTheme {
            Surface(modifier = Modifier.weight(1f).fillMaxWidth(), color = MaterialTheme.colorScheme.background) {
                YogaLehreScreen(onBack = onBack, onOpenExercise = onOpenExercise, focus = focus)
            }
        }
        miniBar()
    }
}

/**
 * Begriffe als Übergang bis zur Scheibe 6 (RN-37/RN-56 kommen dort): die Seite von 2.11 im alten Look, damit „Alle
 * Begriffe ›“ in den Blättern der Tafel nicht ins Leere führt; darunter die Mini-Leiste (wie die Yoga-Lehre).
 */
@Composable
private fun BegriffeUebergang(miniBar: @Composable () -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AtemkraftTheme {
            Surface(modifier = Modifier.weight(1f).fillMaxWidth(), color = MaterialTheme.colorScheme.background) {
                GlossaryScreen(onBack = onBack)
            }
        }
        miniBar()
    }
}

/** Was die vorläufigen Einstellungen auslösen, an ihr ViewModel gebunden. */
private fun einstellungenActions(vm: EinstellungenViewModel, onBack: () -> Unit) = EinstellungenActions(
    onBack = onBack,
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
)

/** Seitenwechsel: die alte Seite gleitet nur ein Stück mit (wie M3 „shared axis“, ohne Überblenden). */
private const val PARALLAX = 4

/**
 * Einmal nach der ersten Sitzung nach der Benachrichtigung fragen (wie 2.11, `rememberNotificationAsk`
 * im Altbau): ab Android 13, nur wenn noch nie gefragt und nicht erlaubt; danach nie wieder ungefragt.
 */
@Composable
private fun rememberNotificationAsk(asked: Boolean, onAsk: () -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val currentAsked by rememberUpdatedState(asked)
    val currentOnAsk by rememberUpdatedState(onAsk)
    return remember(context, launcher) {
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !currentAsked &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                currentOnAsk()
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

/** Bildschirm wach, solange geatmet wird (nicht in der Pause, nicht am Ende, nicht in der Stille „Zum Einschlafen“), wie 2.11. */
@Composable
private fun KeepScreenOnWhile(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        val window = (view.context as? Activity)?.window
        if (enabled) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

/** Der [AppContainer] der laufenden App (nur für die Fabriken der ViewModels der Vorschau). */
@Composable
private fun v3Container(): AppContainer = (LocalContext.current.applicationContext as AtemkraftApplication).container
