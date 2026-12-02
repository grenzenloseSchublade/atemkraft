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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.ui.ablauf.AblaufActions
import app.atemkraft.ui.ablauf.AblaufOverlay
import app.atemkraft.ui.ablauf.AblaufViewModel
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.ablauf.flowStatusLine
import app.atemkraft.ui.components.inertWhen
import app.atemkraft.ui.einstellungen.EinstellungenActions
import app.atemkraft.ui.einstellungen.EinstellungenScreen
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.raum.MehrSheet
import app.atemkraft.ui.raum.PlaceholderScreen
import app.atemkraft.ui.raum.PlaceholderTarget
import app.atemkraft.ui.raum.RaumActions
import app.atemkraft.ui.raum.RaumScreen
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemraumTheme
import kotlinx.serialization.Serializable

/** Start und Ziel jedes Wegs (N1): der Raum. */
@Serializable
object RaumRoute

/**
 * Ehrlicher Platzhalter einer Seite, die eine spätere Scheibe baut: [target] ist der Name eines
 * [PlaceholderTarget] (als Text, damit kein Enum-Serializer in die Routen muss). [fromMore]: aus der
 * Schicht „Mehr“ geöffnet – Zurück führt dann zu offenem Mehr (NF6). [exerciseId] bei der Tafel.
 */
@Serializable
data class PlatzhalterRoute(val target: String, val exerciseId: String? = null, val fromMore: Boolean = false)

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
 * einrichten (vorerst Platzhalter); „Zuletzt“ und die Erinnerung landen im Raum (E-4 offen). Nach der
 * ersten Sitzung fragt die App einmal nach der Benachrichtigung, wie 2.11.
 */
@Composable
internal fun AtemraumApp(
    openSession: Boolean,
    onConsumeOpenSession: () -> Unit,
    shortcut: AppShortcut? = null,
    raumViewModel: RaumViewModel = viewModel(factory = v3Container().raumViewModelFactory()),
    ablaufViewModel: AblaufViewModel = viewModel(factory = v3Container().ablaufViewModelFactory()),
    navController: NavHostController = rememberNavController(),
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
    KeepScreenOnWhile(flow.stage == Stage.COUNTDOWN || ((flow.stage == Stage.BREATH || flow.stage == Stage.SILENCE) && !flow.paused))

    val overlayOpen = expanded && flow.stage != Stage.HIDDEN
    val ablaufActions = remember(ablaufViewModel) {
        AblaufActions(
            onMinimize = { expanded = false },
            onTogglePause = ablaufViewModel::togglePause,
            onSkipCountdown = ablaufViewModel::skipCountdown,
            onContinue = ablaufViewModel::continueOpen,
            onStop = ablaufViewModel::stop,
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
        )
    }
    val openPage: (PlaceholderTarget, String?, Boolean) -> Unit = remember(navController) {
        { target, exerciseId, fromMore ->
            moreOnReturn = fromMore
            if (target == PlaceholderTarget.SETTINGS) {
                navController.navigate(EinstellungenRoute(fromMore))
            } else {
                navController.navigate(PlatzhalterRoute(target.name, exerciseId, fromMore))
            }
        }
    }
    val raumActions = remember(raumViewModel, openPage) {
        RaumActions(
            onMore = { moreOpen = true },
            onStart = raumViewModel::start,
            onStillness = raumViewModel::startStillness,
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
            AppShortcut.MEDITATION -> openPage(PlaceholderTarget.STILLNESS_SETUP, null, false)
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
                    val back: () -> Unit = { navController.popBackStack() }
                    EinstellungenScreen(
                        state = settingsState,
                        actions = remember(einstellungen) { einstellungenActions(einstellungen, back) },
                        fromMore = route.fromMore,
                        miniBar = miniBar,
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
                        exerciseName = route.exerciseId?.let { id -> BuiltInExercises.all.firstOrNull { it.id == id }?.name },
                        fromMore = route.fromMore,
                        onBack = { navController.popBackStack() },
                        miniBar = miniBar,
                    )
                }
            }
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

/** Bildschirm wach, solange geatmet wird (nicht in der Pause und nicht am Ende), wie 2.11. */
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
