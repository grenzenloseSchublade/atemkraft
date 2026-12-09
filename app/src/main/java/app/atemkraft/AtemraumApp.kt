package app.atemkraft

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Situation
import app.atemkraft.playback.AppPreviewSoundOutput
import app.atemkraft.playback.PreviewSoundOutput
import app.atemkraft.playback.engine.Recovery
import app.atemkraft.ui.ablauf.AblaufActions
import app.atemkraft.ui.ablauf.AblaufOverlay
import app.atemkraft.ui.ablauf.AblaufViewModel
import app.atemkraft.ui.ablauf.Einfuehrung
import app.atemkraft.ui.ablauf.EinfuehrungActions
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.ablauf.StilleActions
import app.atemkraft.ui.ablauf.StilleScreen
import app.atemkraft.ui.ablauf.StilleViewModel
import app.atemkraft.ui.ablauf.flowStatusLine
import app.atemkraft.ui.components.v3.LocalBreathClock
import app.atemkraft.ui.components.v3.LocalSessionLook
import app.atemkraft.ui.components.v3.LocalSheetCloseLog
import app.atemkraft.ui.components.v3.LocalSheetJumpLog
import app.atemkraft.ui.components.v3.inertWhen
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.editor.EditorDraftSaver
import app.atemkraft.ui.editor.EditorPreviewInputs
import app.atemkraft.ui.editor.EditorScreen
import app.atemkraft.ui.editor.EditorViewModel
import app.atemkraft.ui.editor.LeaveDialog
import app.atemkraft.ui.editor.editorBackOf
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.meins.DailySheet
import app.atemkraft.ui.meins.DailyViewModel
import app.atemkraft.ui.meins.LogbuchInitial
import app.atemkraft.ui.meins.LogbuchScreen
import app.atemkraft.ui.meins.LogbuchViewModel
import app.atemkraft.ui.meins.MeinsBack
import app.atemkraft.ui.meins.MeinsScreen
import app.atemkraft.ui.meins.MeinsViewModel
import app.atemkraft.ui.meins.logbuchBackOf
import app.atemkraft.ui.meins.meinsBackOf
import app.atemkraft.ui.raum.MehrSheet
import app.atemkraft.ui.raum.PlaceholderBack
import app.atemkraft.ui.raum.PlaceholderTarget
import app.atemkraft.ui.raum.RaumActions
import app.atemkraft.ui.raum.RaumQuestions
import app.atemkraft.ui.raum.RaumScreen
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.tafel.TafelActions
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.tafel.TafelInitial
import app.atemkraft.ui.tafel.TafelScreen
import app.atemkraft.ui.tafel.TafelSheets
import app.atemkraft.ui.tafel.TafelUiState
import app.atemkraft.ui.tafel.TafelViewModel
import app.atemkraft.ui.tafel.tafelBackOf
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemraumTheme
import app.atemkraft.ui.uebungen.UebungenActions
import app.atemkraft.ui.uebungen.UebungenOrder
import app.atemkraft.ui.uebungen.UebungenScreen
import app.atemkraft.ui.uebungen.UebungenViewModel
import app.atemkraft.ui.wissen.BegriffeScreen
import app.atemkraft.ui.wissen.KoerperScreen
import app.atemkraft.ui.wissen.KoerperViewModel
import app.atemkraft.ui.wissen.LehreKapitelScreen
import app.atemkraft.ui.wissen.LehreScreen
import app.atemkraft.ui.wissen.LorePatternSheet
import app.atemkraft.ui.wissen.WissenBack
import app.atemkraft.ui.wissen.WissenScreen
import app.atemkraft.ui.wissen.lehreChapter
import app.atemkraft.ui.wissen.rememberLehreReading
import app.atemkraft.ui.wissen.wissenBackOf
import kotlinx.coroutines.delay
import app.atemkraft.feature.raum.R as RaumR

/**
 * Schale der Oberfläche „Atemraum“ (docs/konzept/navigation.md):
 * ein NavHost ohne Tabs mit dem Raum als Start (N1), die Schicht „Mehr“ darüber und das Vollbild des
 * Ablaufs als Overlay über allem (die App darunter ist dann inert); minimiert steht die Mini-Leiste
 * unten (RN-22). Hier treffen Raum und Ablauf aufeinander – sie kennen einander nicht (CODE-01).
 *
 * Ein neuer Start (Countdown) öffnet das Vollbild; [openSession] (Tipp auf die Benachrichtigung,
 * `PlaybackService.ACTION_OPEN_SESSION`) ebenso, danach meldet [onConsumeOpenSession] es als erledigt –
 * erst, wenn der Kern gefragt ist (eine neu erzeugte Activity kennt den Zustand des Ablaufs noch nicht).
 * [askStop] („Beenden“ in der Benachrichtigung, `PlaybackService.ACTION_ASK_STOP`) öffnet das Vollbild pausiert mit der
 * Frage „Wirklich beenden?“; ✕ der Mini-Leiste ebenso (G4) – kein Weg beendet mit einem Tipp.
 * Shortcuts (navigation §6): „Resonanz-Atmung“ legt sie als Form in den Raum, „Stille“ öffnet Stille
 * einrichten (RN-23); „Zuletzt“ und die Erinnerung legen die zuletzt geübte Übung als Form in den Raum (ein Tipp beginnt, E-4
 * offen). Querverweise auf eine Übung aus Lese-Seiten und „Siehe auch“ öffnen die Kurz-Tafel als Blatt der Schale
 * ([PlatePeekLayer], N2). Nach der ersten Sitzung
 * bietet der Raum einmal die Frage nach der Benachrichtigung an (eine ruhige Zeile mit „Erlauben“ und „Nicht jetzt“, nie im
 * Übergang zum Ende). Beim Atmen und in der Stille im Vollbild ist die Lage gesperrt; am Ende bleibt der Bildschirm im
 * Vollbild noch begrenzt wach. [stilleFactory], [uebungenFactory], [tafelFactory],
 * [meinsFactory], [logbuchFactory], [dailyFactory] und [editorFactory] bauen die ViewModels von „Stille einrichten“,
 * „Alle Übungen“, der Tafel, Meins, dem Logbuch, dem Blatt „Muster des Tages“ und dem Muster-Editor, [einstellungenFactory],
 * [stimmenFactory], [erinnerungFactory] und [sicherungFactory] die der Einstellungen, Stimmen, Erinnerung und Sicherung (Tests
 * geben ihre eigenen).
 * Ein Editor meldet seine Sitzung bei [editorDrafts] an (F-01): Endet die Activity oder führt „Zurück in den
 * Raum“ über einen ungespeicherten Entwurf hinweg, geht er nicht still verloren, sondern wartet auf die Nachfrage – sie
 * kommt im nächsten Bild über jeder Seite („Muster speichern?“, [DraftQuestion]; Speichern über [draftSaver]).
 *
 * „Muster des Tages“ (RN-26) ist ein Blatt der Schale über Meins, „Alle Übungen“ oder der Yoga-Lehre (`dailyFrom`, übersteht Drehen),
 * keine Route: Schließen führt dorthin zurück, nie in den Raum; über dem Vollbild steht es nicht.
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
    askStop: Boolean = false,
    raumViewModel: RaumViewModel = viewModel(factory = v3Container().raumViewModelFactory()),
    ablaufViewModel: AblaufViewModel = viewModel(factory = v3Container().ablaufViewModelFactory()),
    navController: NavHostController = rememberNavController(),
    stilleFactory: ViewModelProvider.Factory = v3Container().stilleViewModelFactory(),
    uebungenFactory: ViewModelProvider.Factory = v3Container().uebungenViewModelFactory(),
    tafelFactory: ViewModelProvider.Factory = v3Container().tafelViewModelFactory(),
    meinsFactory: ViewModelProvider.Factory = v3Container().meinsViewModelFactory(),
    logbuchFactory: ViewModelProvider.Factory = v3Container().logbuchViewModelFactory(),
    dailyFactory: ViewModelProvider.Factory = v3Container().dailyViewModelFactory(),
    editorFactory: ViewModelProvider.Factory = v3Container().editorViewModelFactory(),
    einstellungenFactory: ViewModelProvider.Factory = v3Container().einstellungenViewModelFactory(),
    stimmenFactory: ViewModelProvider.Factory = v3Container().stimmenViewModelFactory(),
    erinnerungFactory: ViewModelProvider.Factory = v3Container().erinnerungViewModelFactory(),
    sicherungFactory: ViewModelProvider.Factory = v3Container().sicherungViewModelFactory(),
    editorDrafts: EditorDrafts = v3Container().editorDrafts,
    demoSound: (Context) -> PreviewSoundOutput = ::AppPreviewSoundOutput,
    draftSaver: EditorDraftSaver = v3Container().editorDraftSaver,
    onRaumReady: () -> Unit = {},
) {
    val raum by raumViewModel.state.collectAsStateWithLifecycle()
    val raumReady by rememberUpdatedState(onRaumReady)
    val flow by ablaufViewModel.state.collectAsStateWithLifecycle()
    val announcement by ablaufViewModel.announcement.collectAsStateWithLifecycle()
    val notificationAsked by ablaufViewModel.notificationAsked.collectAsStateWithLifecycle()
    // Anker der Phase (G1): wechselt nur mit Phase, Pause und Weiter; den Füllstand rechnet die Figur je Bild selbst.
    val anchor by ablaufViewModel.anchor.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var moreOpen by rememberSaveable { mutableStateOf(false) }
    var moreOnReturn by rememberSaveable { mutableStateOf(false) }
    // Mehr kam beim Rückweg wieder (NF6): Es steht sofort, ohne nach der Seite noch einmal hereinzugleiten.
    var moreStanding by rememberSaveable { mutableStateOf(false) }
    // Das Blatt „Muster des Tages“: offen über Meins, „Alle Übungen“ oder der Yoga-Lehre (Name eines DailyFrom), sonst null.
    var dailyFrom by rememberSaveable { mutableStateOf<String?>(null) }
    // Die Kurz-Tafel (N2, NF1): eine Übung aus einer Lese-Seite oder aus „Siehe auch“ als Blatt über ihrer Seite, sonst null.
    var peek by rememberSaveable(stateSaver = PlatePeek.Saver) { mutableStateOf<PlatePeek?>(null) }
    val peekExercise: (NavBackStackEntry, String, String?) -> Unit = remember {
        { over, id, title -> peek = PlatePeek(id, title.orEmpty(), over.id) }
    }
    // Die Muster-Karte der Lehre als Blatt über dem Editor (2026-12-04): Kennung der Karte und des Editors darunter, sonst null.
    var loreSheet by rememberSaveable { mutableStateOf<String?>(null) }
    var loreSheetOver by rememberSaveable { mutableStateOf<String?>(null) }
    // Wie beim Zonen-Blatt: Für die Kurz-Tafel geht die Karte weg (away) und kommt danach an derselben Scrollstelle wieder.
    var loreSheetAway by rememberSaveable { mutableStateOf(false) }
    var loreSheetAt by rememberSaveable { mutableIntStateOf(0) }
    // Lesestellen der Yoga-Lehre (Kapitel, Scrollstand, offene Zeilen) für Wissen, Inhalt und Kapitel; nur im laufenden Prozess.
    val lehreReading = rememberLehreReading()
    // Reihenfolge im Stapel für den Lese-Pfad (WissenWege: loreAbove): Jeder Eintrag bekommt beim Ankommen seine Nummer.
    DisposableEffect(navController) {
        val stamp = NavController.OnDestinationChangedListener { controller, _, _ -> (controller as? NavHostController)?.stampStackOrder() }
        navController.addOnDestinationChangedListener(stamp)
        onDispose { navController.removeOnDestinationChangedListener(stamp) }
    }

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
    // Nach einem Prozesstod bietet der Kern den Lauf pausiert wieder an (E-9): einmal das Vollbild öffnen, mit „Weiter“ und
    // „Beenden“; wer verkleinert, findet ihn in der Leiste (auch nach dem Drehen nicht erneut aufgedrängt).
    var interruptedShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(flow.interrupted) {
        if (flow.interrupted && !interruptedShown) expanded = true
        interruptedShown = flow.interrupted
    }
    // Kaltstart ohne Sprung (Befund 9, S-66): Das Startfenster bleibt, bis der Raum vollständig ist (Gruß, Vorschlag, „Zuletzt“)
    // und der Kern weiß, ob er nach einem Prozesstod einen Lauf wieder anbietet – dann, bis dessen Vollbild offen ist (E-9).
    val recovery by ablaufViewModel.recovery.collectAsStateWithLifecycle()
    val startSettled = recovery != null && (recovery != Recovery.OFFERED || expanded || interruptedShown)
    LaunchedEffect(raum.welcomeKnown, startSettled) { if (raum.welcomeKnown && startSettled) raumReady() }
    val consumeOpenSession by rememberUpdatedState(onConsumeOpenSession)
    LaunchedEffect(openSession, askStop) {
        if (openSession || askStop) {
            // Den Kern selbst fragen: Der Zustand hier kommt erst, wenn alle Einstellungen geladen sind.
            if (ablaufViewModel.sessionPresent()) {
                expanded = true
                // „Beenden“ in der Benachrichtigung: pausieren und im Vollbild fragen (G4), nie gleich beenden.
                if (askStop) ablaufViewModel.requestStop()
            }
            consumeOpenSession()
        }
    }
    // Nach einer Sitzung bietet der Raum die Frage nach der Benachrichtigung als ruhige Zeile an (DECISIONS 2026-11-25 und
    // 2026-12-02): nie im Übergang zum Ende, nie über Nachklang und Nachspüren. Kein neues Feld – der Merker
    // `notificationAsked` sagt, ob schon gefragt wurde; das Angebot selbst gilt bis zur nächsten Sitzung nach einem Neustart.
    val notifications = rememberNotificationAsk(onAsk = ablaufViewModel::markNotificationAsked)
    var notifyOffer by rememberSaveable { mutableStateOf(false) }
    var lastStage by remember { mutableStateOf(flow.stage) }
    LaunchedEffect(flow.stage) {
        val ended = flow.stage == Stage.ENDED || flow.stage == Stage.HIDDEN
        if (ended && (lastStage == Stage.BREATH || lastStage == Stage.SILENCE)) notifyOffer = true
        lastStage = flow.stage
    }

    val overlayOpen = expanded && flow.stage != Stage.HIDDEN
    // Eine Politik mit dem Kern (`EngineState.keepsScreenOn`): nicht in der Pause und nicht in einer Stille „Zum Einschlafen“.
    // Am Ende im Vollbild noch begrenzt wach (Nachklang, Nachspüren; `AblaufUiState.endAwake`), minimiert nicht.
    KeepScreenOnWhile(flow.keepScreenOn || (flow.endAwake && overlayOpen))
    // Drehen weckt nichts auf: Beim Atmen und in der Stille im Vollbild bleibt die Lage, in der begonnen wurde.
    LockOrientationWhile(overlayOpen && (flow.stage == Stage.BREATH || flow.stage == Stage.SILENCE))
    // Die Lautstärketasten stellen während einer Sitzung die Medien-Lautstärke (Ton und Stimme), nicht den Klingelton (Befund 8).
    MediaVolumeKeysWhile(flow.stage == Stage.COUNTDOWN || flow.stage == Stage.BREATH || flow.stage == Stage.SILENCE)
    val openStille: () -> Unit = remember(navController) {
        {
            moreOnReturn = false
            navController.navigate(StilleRoute()) { launchSingleTop = true }
        }
    }
    // „Lieber nur Stille“ unter der Form und im Blatt „Wie ist dir gerade?“: Stille einrichten kommt von unten (G9).
    val openStilleFromBelow: () -> Unit = remember(navController) {
        {
            moreOnReturn = false
            navController.navigate(StilleRoute(fromBelow = true)) { launchSingleTop = true }
        }
    }
    // „Stille einrichten“ aus Meins und dem Logbuch: Zurück führt dorthin und sagt es.
    val openStilleFrom: (PlaceholderBack) -> Unit = remember(navController) {
        { back -> navController.navigate(StilleRoute(back = back.name)) { launchSingleTop = true } }
    }
    val ablaufActions = remember(ablaufViewModel, openStille, navController, editorDrafts) {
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
                    // Ein ungespeicherter Entwurf im Editor darunter geht nicht still verloren (F-01): Er wartet auf die Nachfrage.
                    // Der Editor selbst geht – abgemeldet, sonst käme der Entwurf nach „Verwerfen“ beim Ende der Activity wieder.
                    navController.entryOf<EditorRoute>()?.let { editor ->
                        editorDrafts.unsaved(editor.id)?.let(editorDrafts::keep)
                        editorDrafts.release(editor.id)
                    }
                    navController.popBackStack(RaumRoute, inclusive = false)
                }
            },
            onVibration = ablaufViewModel::setVibration,
            onTone = ablaufViewModel::setTone,
            onToneKind = ablaufViewModel::setToneKind,
            onWave = ablaufViewModel::setWave,
            onPreviewTone = ablaufViewModel::previewTone,
            onStopPreview = ablaufViewModel::stopPreview,
            onVoice = ablaufViewModel::setVoice,
            // „Stimme laden“ (G6): Das Vollbild geht zur Leiste, die Übung läuft weiter; Zurück öffnet sie wieder.
            onVoices = {
                expanded = false
                navController.navigate(StimmenRoute(StimmenBack.SESSION.name)) { launchSingleTop = true }
            },
            onAskStop = ablaufViewModel::requestStop,
            onConfirmStop = ablaufViewModel::confirmStop,
            onCancelStop = ablaufViewModel::cancelStop,
            onContinueStop = ablaufViewModel::continueAfterStop,
            onAgain = ablaufViewModel::again,
            onRestart = ablaufViewModel::restart,
            onUndo = ablaufViewModel::undo,
            onWhereDismiss = ablaufViewModel::dismissWhere,
            onTickNeed = ablaufViewModel::setTickNeed,
            onSheetPause = ablaufViewModel::pauseForSheet,
            onSheetResume = ablaufViewModel::resumeAfterSheet,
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
            // Stille einrichten mit der letzten Wahl, nach einer Übung ihre Tafel mit offenem Blatt „Anpassen“ (KL-7). Ein
            // Probelauf aus dem Editor (Entwurf) hat keine Tafel: Das Ende zeigt dafür kein „Anpassen“.
            onAdjust = {
                val ended = ablaufViewModel.state.value
                ablaufViewModel.closeEnd()
                val id = ended.exerciseId
                val current = navController.currentBackStackEntry
                when {
                    ended.ownStillness || id == null -> openStille()

                    id == ExerciseIds.DRAFT -> Unit

                    // Im Editor begonnen: Die Tafel tritt an seine Stelle (er schreibt beim Gehen), Zurück führt dorthin,
                    // woher er kam – nicht über eine Tafel, die „Zurück in den Raum“ sagt und doch in den Editor führt.
                    current?.destination?.hasRoute<EditorRoute>() == true -> {
                        moreOnReturn = false
                        editorDrafts.unsaved(current.id)?.let(editorDrafts::keep)
                        editorDrafts.release(current.id)
                        navController.replaceEditorByTafel(id, ended.name, editorBackOf(current.toRoute<EditorRoute>().back), adjust = true)
                    }

                    else -> {
                        moreOnReturn = false
                        // Zurück heißt, wohin es führt: die Seite darunter (Meins, Logbuch, Lese-Seiten …; Prüfung 2026-12-04).
                        val back = tafelBackFor(current)
                        when {
                            // Über einer Lese-Seite (begonnen aus ihrer Kurz-Tafel) legt sich die Tafel obenauf, Zurück führt an die
                            // Lesestelle – wie „Ganze Tafel ›“ (S-70); `openTafel` räumte sonst eine Tafel darunter samt Lehre ab.
                            current?.isReading() == true -> navController.navigate(TafelRoute(id, back.name, ended.name, adjust = true))

                            // Liegt ein Editor mit ungespeichertem Entwurf im Stapel, kommt die Tafel obenauf: `openTafel` räumte
                            // sonst eine Tafel samt allem darüber ab, womöglich den Editor – der Entwurf ginge still verloren (F-01).
                            navController.entryOf<EditorRoute>()?.let { editorDrafts.unsaved(it.id) } != null ->
                                navController.navigate(TafelRoute(id, back.name, ended.name, adjust = true))

                            else -> navController.openTafel(id, back.name, ended.name, adjust = true)
                        }
                    }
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

                // „Stille einrichten“ (RN-23) aus „Mehr“ (E5): Zurück öffnet Mehr wieder (NF6).
                PlaceholderTarget.STILLNESS -> navController.navigate(StilleRoute(fromMore = fromMore)) { launchSingleTop = true }

                // „Meins“ (RN-6): aus „Mehr“ öffnet Zurück Mehr wieder (NF6), aus „Tut mir gut“ im Raum führt es dorthin.
                PlaceholderTarget.MINE -> navController.navigate(MeinsRoute((if (fromMore) MeinsBack.MORE else MeinsBack.ROOM).name))

                // Wissen (RN-7): aus „Mehr“ öffnet Zurück Mehr wieder (NF6).
                PlaceholderTarget.KNOWLEDGE -> navController.navigate(WissenRoute((if (fromMore) WissenBack.MORE else WissenBack.ROOM).name))

                // „Über Atemkraft“ (RN-36): aus „Mehr“ öffnet Zurück Mehr wieder (NF6).
                PlaceholderTarget.ABOUT -> navController.navigate(UeberRoute((if (fromMore) UeberBack.MORE else UeberBack.SETTINGS).name))

                // „Unter der Form“ (Lasche, RN-2, RN-44): die Tafel dieser Übung, mit 1 Tipp (K5).
                // Die Lasche zeigt nach oben, die Blätter kommen von unten: Die Tafel wächst von unten herein (G9).
                PlaceholderTarget.PLATE -> exerciseId?.let { id -> navController.openTafel(id, TafelBack.ROOM.name, raumViewModel.nameOf(id), fromBelow = true) }
            }
        }
    }
    val raumActions = remember(raumViewModel, openPage, openStilleFromBelow, notifications) {
        RaumActions(
            onMore = {
                moreStanding = false
                moreOpen = true
            },
            onStart = raumViewModel::start,
            onStillness = openStilleFromBelow,
            onMood = raumViewModel::chooseMood,
            onCloseMood = raumViewModel::closeMood,
            onOpenMarked = raumViewModel::openMarked,
            onCloseMarked = raumViewModel::closeMarked,
            onOpenMood = raumViewModel::openMood,
            onOpenUnder = raumViewModel::openUnder,
            onCloseUnder = raumViewModel::closeUnder,
            onOpen = { target, id -> openPage(target, id, false) },
            onConfirmSafety = raumViewModel::confirmSafety,
            onDismissSafety = raumViewModel::dismissSafety,
            onConfirmConflict = raumViewModel::confirmConflict,
            onContinueRunning = {
                raumViewModel.dismissConflict()
                expanded = true
            },
            onDismissConflict = raumViewModel::dismissConflict,
            onDismissWelcome = raumViewModel::dismissWelcome,
            onAllowNotifications = {
                notifyOffer = false
                notifications.allow()
            },
            onLaterNotifications = {
                notifyOffer = false
                notifications.later()
            },
        )
    }
    val miniBar: @Composable () -> Unit = {
        // Der Platz der Mini-Leiste wächst und schrumpft, statt dass die Seite darüber springt (Befund 3); beim Gehen zeigt sie
        // ihren letzten Stand (der Ablauf ist dann schon verborgen).
        val reduced = rememberReduceMotion()
        var lastShown by remember { mutableStateOf(flow) }
        SideEffect { if (flow.stage != Stage.HIDDEN) lastShown = flow }
        AnimatedVisibility(
            visible = !overlayOpen && flow.stage != Stage.HIDDEN,
            enter = expandVertically(AtemMotion.enter(reduced, AtemMotion.NavPush)) + fadeIn(AtemMotion.enter(reduced, AtemMotion.NavPush)),
            exit = shrinkVertically(AtemMotion.exit(reduced, AtemMotion.NavPop)) + fadeOut(AtemMotion.exit(reduced, AtemMotion.NavPop)),
        ) {
            MiniFlowBar(
                state = if (flow.stage != Stage.HIDDEN) flow else lastShown,
                anchor = { anchor },
                onOpen = { expanded = true },
                onTogglePause = ablaufViewModel::togglePause,
                // ✕ beendet nie mit einem Tipp (G4): Das Vollbild öffnet mit der Frage; zu Ende schließt ✕ nur (der Eintrag bleibt).
                onStop = {
                    if (flow.stage == Stage.ENDED) {
                        ablaufViewModel.stop()
                    } else {
                        ablaufViewModel.requestStop()
                        expanded = true
                    }
                },
                onContinue = ablaufViewModel::continueOpen,
            )
        }
    }
    LaunchedEffect(shortcut) {
        when (shortcut) {
            AppShortcut.RESONANCE -> raumViewModel.feature(AppShortcut.RESONANCE_EXERCISE_ID)
            AppShortcut.MEDITATION -> openStille()
            AppShortcut.LAST -> raumViewModel.openedForLast()
            null -> Unit
        }
    }
    val live = flow.stage == Stage.COUNTDOWN || flow.stage == Stage.BREATH || flow.stage == Stage.SILENCE
    // Nachklang nur im Vollbild: Minimiert gibt es nichts zu sehen, Nachspüren wartet in der Leiste (NF3).
    LaunchedEffect(flow.afterglow, overlayOpen) {
        if (flow.afterglow && !overlayOpen) ablaufViewModel.skipAfterglow()
    }

    val reduceMotion = rememberReduceMotion()
    // Die Figur hängt ihre Anker an die Uhr des Kerns (LocalBreathClock), auch in Tests mit eigener Uhr.
    AtemraumFrame(ablaufViewModel.clock) {
        Box(Modifier.fillMaxSize().background(AtemColors.Night)) {
            NavHost(
                navController = navController,
                startDestination = RaumRoute,
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).inertWhen(overlayOpen || raum.demo != null),
                // Seitlich nur, was „tiefer“ führt; die Tafel aus „Unter der Form“ kommt von unten und geht nach unten weg, der
                // Raum bleibt darunter stehen (G9). Hinein mit der Kurve „hinein“, zurück kürzer mit der Kurve „hinaus“; bei
                // „Bewegung reduzieren“ blenden alle Wechsel nur kurz über (AtemMotion).
                enterTransition = {
                    when {
                        reduceMotion -> fadeIn(AtemMotion.enter(reduced = true, AtemMotion.NavPush))
                        targetState.fromBelow() -> slideInVertically(AtemMotion.enter(reduced = false, AtemMotion.NavPush)) { it }
                        else -> slideInHorizontally(AtemMotion.enter(reduced = false, AtemMotion.NavPush)) { it }
                    }
                },
                exitTransition = {
                    when {
                        reduceMotion -> fadeOut(AtemMotion.exit(reduced = true, AtemMotion.NavPop))

                        targetState.fromBelow() -> ExitTransition.KeepUntilTransitionsFinished

                        // Die Seite darunter zieht mit der neuen mit (gleiche Dauer und Kurve), sonst liefen sie auseinander.
                        else -> slideOutHorizontally(AtemMotion.enter(reduced = false, AtemMotion.NavPush)) { -it / PARALLAX }
                    }
                },
                popEnterTransition = {
                    when {
                        reduceMotion -> fadeIn(AtemMotion.enter(reduced = true, AtemMotion.NavPush))
                        initialState.fromBelow() -> EnterTransition.None
                        else -> slideInHorizontally(AtemMotion.exit(reduced = false, AtemMotion.NavPop)) { -it / PARALLAX }
                    }
                },
                popExitTransition = {
                    when {
                        reduceMotion -> fadeOut(AtemMotion.exit(reduced = true, AtemMotion.NavPop))
                        initialState.fromBelow() -> slideOutVertically(AtemMotion.exit(reduced = false, AtemMotion.NavPop)) { it }
                        else -> slideOutHorizontally(AtemMotion.exit(reduced = false, AtemMotion.NavPop)) { it }
                    }
                },
            ) {
                composable<RaumRoute> {
                    // NF6: Zurück aus einer Seite, die aus „Mehr“ kam, öffnet Mehr wieder – erst, wenn der Raum wirklich oben
                    // liegt (nicht schon in der Vorschau der Zurück-Geste oder mitten im Übergang; eine abgebrochene Geste
                    // lässt Mehr zu), und ohne Hineingleiten (UX-Prüfung 2026-12-02, Befund 3, kurzfristige Lösung).
                    LifecycleResumeEffect(Unit) {
                        if (moreOnReturn) {
                            moreOnReturn = false
                            moreStanding = true
                            moreOpen = true
                        }
                        onPauseOrDispose { }
                    }
                    RaumScreen(
                        state = raum,
                        actions = raumActions,
                        liveForm = if (live) ({ anchor }) else null,
                        miniBar = miniBar,
                        status = if (overlayOpen) null else flowStatusLine(flow),
                        liveRhythm = flow.rhythm,
                        notificationOffer = notifyOffer && !notificationAsked && notifications.needed && !overlayOpen,
                        // Unter dem Vollbild und der Einführung sieht niemand den Raum: Seine Form steht (wie die Tafel, AB-26), nur eine
                        // Figur zeichnet.
                        covered = overlayOpen || raum.demo != null,
                    )
                }
                einstellungenGraph(
                    navController,
                    EinstellungenFactories(einstellungenFactory, stimmenFactory, erinnerungFactory, sicherungFactory),
                    BuildConfig.VERSION_NAME,
                    miniBar,
                    editorDrafts,
                    onBackToSession = { if (ablaufViewModel.sessionPresent()) expanded = true },
                )
                composable<StilleRoute> { entry ->
                    val route = entry.toRoute<StilleRoute>()
                    val stille: StilleViewModel = viewModel(factory = stilleFactory)
                    val stilleState by stille.state.collectAsStateWithLifecycle()
                    // Beginnen: zurück in den Raum, dort startet die Stille – läuft noch etwas, fragt der Raum (RN-25 #konflikt).
                    // Nur im aktiven Ziel: Ein zweiter Tipp in der Animation startet nichts doppelt und fragt nicht nach.
                    val begin: () -> Unit = dropUnlessResumed {
                        stille.chosen()?.let { config ->
                            // Aus „Mehr“ geöffnet (E5): Nach dem Beginnen öffnet der Raum Mehr nicht wieder, auch nicht nach dem Ende.
                            moreOnReturn = false
                            navController.popBackStack(RaumRoute, inclusive = false)
                            raumViewModel.startStillness(config)
                        }
                    }
                    val back: () -> Unit = dropUnlessResumed { navController.popBackStack() }
                    val voices: () -> Unit = dropUnlessResumed { navController.navigate(StimmenRoute(StimmenBack.STILLE.name)) }
                    StilleScreen(
                        state = stilleState,
                        actions = remember(stille) { stilleActions(stille, onBack = back, onBegin = begin, onVoices = voices) },
                        fromMore = route.fromMore,
                        miniBar = miniBar,
                        backDescription = when (route.back) {
                            PlaceholderBack.MINE.name -> stringResource(RaumR.string.raum_back_mine)
                            PlaceholderBack.LOG.name -> stringResource(RaumR.string.raum_back_log)
                            else -> null
                        },
                    )
                }
                composable<UebungenRoute> { entry ->
                    val route = entry.toRoute<UebungenRoute>()
                    val uebungen: UebungenViewModel = viewModel(factory = uebungenFactory)
                    val uebungenState by uebungen.state.collectAsStateWithLifecycle()
                    UebungenScreen(
                        state = uebungenState,
                        actions = remember(uebungen, entry) { uebungenActions(uebungen, raumViewModel, navController, entry, editorDrafts, onDaily = { dailyFrom = DailyFrom.LIST.name }) },
                        fromMore = route.fromMore,
                        miniBar = miniBar,
                    )
                }
                composable<LehreRoute> { entry ->
                    val route = entry.toRoute<LehreRoute>()
                    LehreScreen(
                        actions = remember(entry) { lehreActions(navController, entry, editorDrafts, onDaily = { dailyFrom = DailyFrom.LORE.name }, onPeek = peekExercise) },
                        back = wissenBackOf(route.back),
                        reading = lehreReading,
                        miniBar = miniBar,
                    )
                }
                composable<LehreKapitelRoute> { entry ->
                    val route = entry.toRoute<LehreKapitelRoute>()
                    LehreKapitelScreen(
                        chapter = lehreChapter(route.chapter),
                        actions = remember(entry) { lehreActions(navController, entry, editorDrafts, onDaily = { dailyFrom = DailyFrom.LORE.name }, onPeek = peekExercise) },
                        reading = lehreReading,
                        miniBar = miniBar,
                        focus = route.focus,
                    )
                }
                composable<BegriffeRoute> { entry ->
                    val route = entry.toRoute<BegriffeRoute>()
                    BegriffeScreen(
                        actions = remember(entry) { begriffeActions(navController, entry, editorDrafts, onPeek = peekExercise) },
                        back = wissenBackOf(route.back),
                        miniBar = miniBar,
                        focus = route.focus,
                    )
                }
                composable<WissenRoute> { entry ->
                    val back = wissenBackOf(entry.toRoute<WissenRoute>().back)
                    WissenScreen(
                        actions = remember(entry) { wissenActions(navController, entry, back, editorDrafts) },
                        back = back,
                        miniBar = miniBar,
                        continueLore = lehreReading.last,
                    )
                }
                composable<KoerperRoute> { entry ->
                    val route = entry.toRoute<KoerperRoute>()
                    val koerper: KoerperViewModel = viewModel(factory = KoerperViewModel.Factory)
                    val koerperState by koerper.state.collectAsStateWithLifecycle()
                    // Ein Verweis führte zurück zu dieser Seite: Sie zeigt, was er verspricht (WissenWege: KoerperWish).
                    LaunchedEffect(entry, koerper) {
                        entry.savedStateHandle.getStateFlow<String?>(KoerperWish.KEY, null).collect { wish ->
                            if (wish != null) {
                                KoerperWish.apply(wish, koerper)
                                entry.savedStateHandle[KoerperWish.KEY] = null
                            }
                        }
                    }
                    // Erst oben (RESUMED) ist die Seite frei für ihr Zonen-Blatt: nicht schon in der Vorschau der Zurück-Geste über
                    // einer Tafel und nicht während der Animation (das Blatt ist ein eigenes Fenster, es läge über allem).
                    val lifecycle by entry.lifecycle.currentStateAsState()
                    KoerperScreen(
                        state = koerperState,
                        actions = remember(koerper, entry) { koerperActions(koerper, navController, entry, editorDrafts, onPeek = peekExercise) },
                        back = wissenBackOf(route.back),
                        miniBar = miniBar,
                        // Das Zonen-Blatt wartet, solange etwas über der Seite liegt, und kommt danach wieder (N2, Lesestelle). Auch die
                        // Einführung zählt: Sie steht im Hauptfenster, das Blatt als eigenes Fenster läge sonst über ihr.
                        covered = overlayOpen || peek?.over == entry.id || raum.safety != null || raum.conflict != null ||
                            raum.demo != null || !lifecycle.isAtLeast(Lifecycle.State.RESUMED),
                    )
                }
                composable<TafelRoute> { entry ->
                    val route = entry.toRoute<TafelRoute>()
                    val tafel: TafelViewModel = viewModel(factory = tafelFactory)
                    val tafelState by tafel.state.collectAsStateWithLifecycle()
                    TafelScreen(
                        state = tafelState,
                        actions = remember(tafel, entry) { tafelActions(tafel, raumViewModel, navController, entry, editorDrafts, onPeek = peekExercise) },
                        back = tafelBackOf(route.back),
                        miniBar = miniBar,
                        // Die Tafel bleibt unter dem Vollbild und der Einführung komponiert (AB-26); ihre Bewegung steht solange.
                        covered = overlayOpen || raum.demo != null,
                        initial = TafelInitial(sheet = if (route.adjust) TafelSheets.ADJUST else null),
                    )
                }
                composable<MeinsRoute> { entry ->
                    val route = entry.toRoute<MeinsRoute>()
                    val meins: MeinsViewModel = viewModel(factory = meinsFactory)
                    val meinsState by meins.state.collectAsStateWithLifecycle()
                    LifecycleResumeEffect(meins) {
                        meins.refreshDay()
                        onPauseOrDispose { }
                    }
                    MeinsScreen(
                        state = meinsState,
                        actions = remember(meins, raumViewModel, entry) { meinsActions(meins, raumViewModel, navController, entry, openStilleFrom, onDaily = { dailyFrom = DailyFrom.MINE.name }) },
                        back = meinsBackOf(route.back),
                        miniBar = miniBar,
                    )
                }
                composable<LogbuchRoute> { entry ->
                    val route = entry.toRoute<LogbuchRoute>()
                    val logbuch: LogbuchViewModel = viewModel(factory = logbuchFactory)
                    val logbuchState by logbuch.state.collectAsStateWithLifecycle()
                    LifecycleResumeEffect(logbuch) {
                        logbuch.refreshDay()
                        onPauseOrDispose { }
                    }
                    LogbuchScreen(
                        state = logbuchState,
                        actions = remember(logbuch, entry) {
                            logbuchActions(logbuch, navController, entry, openStilleFrom) {
                                moreOnReturn = false
                                navController.popBackStack(RaumRoute, inclusive = false)
                            }
                        },
                        back = logbuchBackOf(route.back),
                        miniBar = miniBar,
                        initial = LogbuchInitial(entryId = route.entryId.takeIf { it != LogbuchRoute.NO_ENTRY }),
                    )
                }
                composable<EditorRoute> { entry ->
                    val route = entry.toRoute<EditorRoute>()
                    val editor: EditorViewModel = viewModel(factory = editorFactory)
                    val editorState by editor.state.collectAsStateWithLifecycle()
                    val session by editor.session.collectAsStateWithLifecycle()
                    val cueSettings by editor.cueSettings.collectAsStateWithLifecycle()
                    // Der Entwurf ist angemeldet, sobald er steht (F-01); bewusstes Verlassen meldet ihn ab (editorActions).
                    LaunchedEffect(session) { session?.let { editorDrafts.track(entry.id, it) } }
                    EditorScreen(
                        state = editorState,
                        actions = remember(editor, entry) {
                            editorActions(editor, raumViewModel, navController, entry, editorDrafts) { over, id ->
                                loreSheetOver = over.id
                                loreSheet = id
                                loreSheetAway = false
                                loreSheetAt = 0
                            }
                        },
                        back = editorBackOf(route.back),
                        plateName = route.title,
                        miniBar = miniBar,
                        // Die Vorschau schweigt neben einem laufenden Ablauf und hält unter dem Vollbild und der Einführung an.
                        previewInputs = EditorPreviewInputs(cueSettings, otherAudioActive = live, covered = overlayOpen || raum.demo != null),
                    )
                }
            }
            dailyFrom?.takeIf { !overlayOpen }?.let { from ->
                DailyLayer(
                    from = DailyFrom.entries.firstOrNull { it.name == from } ?: DailyFrom.MINE,
                    onTry = { exercise -> raumViewModel.startExercise(exercise, null) },
                    nav = navController,
                    factory = dailyFactory,
                    drafts = editorDrafts,
                    onClose = { dailyFrom = null },
                )
            }
            // Die Kurz-Tafel steht nur über ihrer Seite, solange diese oben liegt (nie über dem Vollbild, nicht über einer Seite darüber
            // wie „Stimmen“ – zurück auf der Seite steht es wieder); geht die Seite, geht das Blatt mit.
            val top by navController.currentBackStackEntryAsState()
            peek?.let { open ->
                val over = top?.takeIf { it.id == open.over }
                if (over != null && !overlayOpen) {
                    PlatePeekLayer(open, over, tafelFactory, onStart = raumViewModel::startExercise, nav = navController, drafts = editorDrafts, onClose = { peek = null })
                }
            }
            // Die Karte der Lehre über dem Editor, solange er oben liegt; eine Übung daraus: erst das Blatt zu, dann die Kurz-Tafel.
            // Wie das Zonen-Blatt (Wiederverwendung = gleiches Verhalten): Für die Kurz-Tafel geht die Karte weg und kommt nach ihr
            // wieder, an derselben Scrollstelle – erst, wenn eine Weile nichts mehr über dem Editor liegt (kein Aufblitzen).
            loreSheet?.let { id ->
                val over = top?.takeIf { it.id == loreSheetOver }
                val covered = over == null || overlayOpen || peek != null || raum.safety != null || raum.conflict != null || raum.demo != null
                var free by remember { mutableStateOf(!covered) }
                LaunchedEffect(covered) {
                    if (covered) {
                        loreSheetAway = false
                        free = false
                    } else if (!free) {
                        delay(AtemMotion.NavPop.toLong())
                        free = true
                    }
                }
                if (over != null && !covered && free && !loreSheetAway) {
                    LorePatternSheet(
                        patternId = id,
                        onDismiss = {
                            loreSheet = null
                            loreSheetAt = 0
                        },
                        onExercise = { exercise, name -> if (navController.currentBackStackEntry == over) peekExercise(over, exercise, name) },
                        onAway = { at ->
                            loreSheetAt = at
                            loreSheetAway = true
                        },
                        initialScroll = loreSheetAt,
                    )
                }
            }
            // Liegt der Raum oben, gibt es keine Seite mehr, über der es stünde („Zurück in den Raum“ räumt alle Seiten ab).
            LaunchedEffect(top) {
                if (top?.destination?.hasRoute<RaumRoute>() == true) {
                    peek = null
                    loreSheet = null
                }
            }
            // Beginnen fragt hier, über jeder Seite: Sicherheitsfrage und Nachfrage (RN-17 #dialog, RN-22 #konflikt).
            RaumQuestions(raum, raumActions)
            // Danach, vor dem ersten Mal oder über „Erst zeigen“: die Einführung, ein Atemzug zum Zuschauen (Eigentümer 2026-12-09).
            AnimatedVisibility(
                visible = raum.demo != null && !overlayOpen,
                enter = fadeIn(AtemMotion.enter(reduceMotion, AtemMotion.StageFade)),
                exit = fadeOut(AtemMotion.exit(reduceMotion, AtemMotion.StageFade)),
            ) {
                // Beim Ausblenden zeigt sie ihren letzten Stand.
                var last by remember { mutableStateOf(raum.demo) }
                SideEffect { if (raum.demo != null) last = raum.demo }
                (raum.demo ?: last)?.let { ask ->
                    val demoActions = remember(raumViewModel) {
                        EinfuehrungActions(onBreathe = raumViewModel::breatheAfterDemo, onClose = raumViewModel::closeDemo, onLine = raumViewModel::sayDemoLine)
                    }
                    Einfuehrung(
                        name = ask.name,
                        demo = ask.demo,
                        style = raum.formStyle,
                        cues = ask.cues,
                        voiced = ask.voiced,
                        actions = demoActions,
                        soundOutput = demoSound,
                        modifier = Modifier.pointerInput(Unit) {
                            // Wie das Vollbild: Was sie selbst nicht nimmt, geht nicht an die App darunter.
                            awaitEachGesture { awaitFirstDown(requireUnconsumed = false) }
                        },
                    )
                }
            }
            // Ein Entwurf einer beendeten Activity (oder hinter „Zurück in den Raum“) fragt nach, einer nach dem anderen (F-01).
            if (!overlayOpen) {
                DraftQuestion(editorDrafts, draftSaver) {
                    editorDrafts.reopen()
                    moreOnReturn = false
                    // Die Nachfrage steht nach einem Neustart und nach „Zurück in den Raum“ im Raum: dorthin führt Zurück.
                    navController.popBackStack(RaumRoute, inclusive = false)
                    navController.openEditor(EditorRoute(back = EditorBack.ROOM.name, restoreDraft = true))
                }
            }
            if (moreOpen && !overlayOpen) {
                MehrSheet(
                    onDismiss = { moreOpen = false },
                    onOpen = { target -> openPage(target, null, true) },
                    animateIn = !moreStanding,
                )
            }
            // Übergänge mit Herkunft (G9): Aus der Mini-Leiste wächst das Vollbild von unten und schrumpft beim Minimieren dorthin
            // zurück; der Countdown nach „Beginnen“ und das Ende blenden über. Bei „Bewegung reduzieren“ blendet alles nur über.
            AnimatedVisibility(
                visible = overlayOpen,
                enter = when {
                    reduceMotion -> fadeIn(AtemMotion.enter(reduced = true, AtemMotion.NavPush))

                    flow.stage == Stage.COUNTDOWN -> fadeIn(AtemMotion.enter(reduced = false, AtemMotion.StageFade))

                    else -> slideInVertically(AtemMotion.enter(reduced = false, AtemMotion.NavPush)) { it / GROW_SHARE } +
                        scaleIn(AtemMotion.enter(reduced = false, AtemMotion.NavPush), initialScale = GROW_FROM, transformOrigin = FROM_BAR) +
                        fadeIn(AtemMotion.enter(reduced = false, AtemMotion.NavPush))
                },
                exit = when {
                    reduceMotion -> fadeOut(AtemMotion.exit(reduced = true, AtemMotion.NavPop))

                    // Ende → Raum: Schwarz blendet in die Nacht des Raums, ohne Sprung.
                    flow.stage == Stage.HIDDEN -> fadeOut(AtemMotion.exit(reduced = false, AtemMotion.StageFade))

                    else -> slideOutVertically(AtemMotion.exit(reduced = false, AtemMotion.NavPop)) { it / GROW_SHARE } +
                        scaleOut(AtemMotion.exit(reduced = false, AtemMotion.NavPop), targetScale = GROW_FROM, transformOrigin = FROM_BAR) +
                        fadeOut(AtemMotion.exit(reduced = false, AtemMotion.NavPop))
                },
            ) {
                AblaufOverlay(
                    state = flow,
                    anchor = { anchor },
                    announcement = announcement,
                    actions = ablaufActions,
                    bench = sessionBench,
                    modifier = Modifier.pointerInput(Unit) {
                        // Das Vollbild liegt über allem: Was es selbst nicht nimmt, geht nicht an die App darunter.
                        awaitEachGesture { awaitFirstDown(requireUnconsumed = false) }
                    },
                )
            }
        }
    }
}

/**
 * Thema des Atemraums samt Uhr des Kerns für die Atemfigur ([LocalBreathClock], G1) und ihrem Aussehen ([LocalSessionLook]: die
 * Vorgabe, im Debug-Build die Wahl des Prüfstands); im Debug-Build dazu die Log-Zeilen, wenn eine Schicht schließt ([LocalSheetCloseLog])
 * oder springt ([LocalSheetJumpLog]).
 */
@Composable
private fun AtemraumFrame(clock: () -> Long, content: @Composable () -> Unit) {
    AtemraumTheme {
        CompositionLocalProvider(
            LocalBreathClock provides clock,
            LocalSessionLook provides benchLook,
            LocalSheetCloseLog provides sheetCloseLog,
            LocalSheetJumpLog provides sheetJumpLog,
            content = content,
        )
    }
}

/**
 * Das Blatt „Muster des Tages“ (RN-26) über Meins, „Alle Übungen“ oder der Yoga-Lehre ([from]): beim Öffnen und bei jeder Rückkehr
 * prüft es den Tageswechsel (wie 2.11 beim Betreten des Tabs); [onClose] schließt es.
 */
@Composable
private fun DailyLayer(
    from: DailyFrom,
    onTry: (Exercise) -> Unit,
    nav: NavHostController,
    factory: ViewModelProvider.Factory,
    drafts: EditorDrafts,
    onClose: () -> Unit,
    daily: DailyViewModel = viewModel(factory = factory),
) {
    val dailyState by daily.state.collectAsStateWithLifecycle()
    LifecycleResumeEffect(daily) {
        daily.checkDay()
        onPauseOrDispose { }
    }
    val close by rememberUpdatedState(onClose)
    val start by rememberUpdatedState(onTry)
    DailySheet(
        state = dailyState,
        actions = remember(daily, from) { dailyActions(daily, { start(it) }, nav, from = from, drafts = drafts) { close() } },
    )
}

/**
 * Nachfrage zu verwaisten Entwürfen (F-01, 2.12; Tafel RN-51 #speichern): Endete die Activity mit einem ungespeicherten
 * Entwurf (Shortcut, Erinnerung) oder führte „Zurück in den Raum“ über ihn hinweg, fragt die Schale mit dem Dialog des
 * Editors, einen nach dem anderen. „Speichern“ legt ihn an ([EditorDraftSaver]; scheitert es, wartet er wieder),
 * „Verwerfen“ lässt ihn fallen, „Weiter bearbeiten“ (auch Wegtippen und Zurück) öffnet ihn wieder im Editor ([onContinue]).
 * Nur im Speicher: Ein beendeter Prozess nimmt die Entwürfe mit.
 */
@Composable
private fun DraftQuestion(drafts: EditorDrafts, saver: EditorDraftSaver, onContinue: () -> Unit) {
    val orphans by drafts.orphans.collectAsStateWithLifecycle()
    val first = orphans.firstOrNull() ?: return
    LeaveDialog(
        name = first.draft().name,
        onSave = { drafts.resolve()?.let { saver.save(it, onFailed = drafts::keep) } },
        onContinue = onContinue,
        onDiscard = { drafts.resolve() },
    )
}

/** Seitenwechsel: die alte Seite gleitet nur ein Stück mit (wie M3 „shared axis“, ohne Überblenden). */
private const val PARALLAX = 4

/**
 * Tafel aus „Unter der Form“ (Lasche, Blätter des Raums) und Stille einrichten aus „Lieber nur Stille“: kommen von unten, gehen
 * nach unten weg (G9).
 */
private fun NavBackStackEntry.fromBelow(): Boolean = when {
    destination.hasRoute<TafelRoute>() -> toRoute<TafelRoute>().fromBelow
    destination.hasRoute<StilleRoute>() -> toRoute<StilleRoute>().fromBelow
    else -> false
}

/** Vollbild aus der Mini-Leiste (G9): Es wächst von unten aus diesem Maßstab und kommt um ein Drittel seiner Höhe herauf. */
private const val GROW_FROM = 0.9f
private const val GROW_SHARE = 3
private val FROM_BAR = TransformOrigin(0.5f, 1f)

/**
 * Die Frage nach der Benachrichtigung (ab Android 13): [needed], solange sie nicht erlaubt ist (beim Zurückkehren neu
 * gelesen, etwa nach den Android-Einstellungen); [allow] merkt „gefragt“ und öffnet den Dialog des Systems, [later] merkt
 * nur „gefragt“ – danach fragt die App nie wieder ungefragt (wie 2.11).
 */
private class NotificationAsk(val needed: Boolean, val allow: () -> Unit, val later: () -> Unit)

@Composable
private fun rememberNotificationAsk(onAsk: () -> Unit): NotificationAsk {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    val currentOnAsk by rememberUpdatedState(onAsk)
    var needed by remember(context) { mutableStateOf(notificationsMissing(context)) }
    LifecycleResumeEffect(context) {
        needed = notificationsMissing(context)
        onPauseOrDispose { }
    }
    return remember(context, launcher, needed) {
        NotificationAsk(
            needed = needed,
            allow = {
                currentOnAsk()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && needed) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            later = { currentOnAsk() },
        )
    }
}

/** Ab Android 13 braucht die Benachrichtigung der Sitzung eine Erlaubnis; ist sie noch nicht erteilt? */
private fun notificationsMissing(context: Context): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED

/**
 * Bildschirm wach, solange geatmet wird (nicht in der Pause, nicht in der Stille „Zum Einschlafen“), wie 2.11, und am Ende im
 * Vollbild noch begrenzt (Nachklang, Nachspüren).
 */
@Composable
private fun KeepScreenOnWhile(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        val window = (view.context as? Activity)?.window
        if (enabled) window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

/**
 * Lage sperren, solange [enabled] (Atmen und Stille im Vollbild): Kippt das Gerät im Liegen, baut sich nichts neu auf und keine
 * Helligkeit springt; danach gilt wieder die vorige Wahl der Activity. Quer beginnen bleibt möglich (gesperrt wird die Lage, in der
 * das Atmen beginnt), kein `configChanges` im Manifest.
 */
@Composable
private fun LockOrientationWhile(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        val activity = view.context as? Activity
        if (!enabled || activity == null) return@DisposableEffect onDispose { }
        val before = activity.swapOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED)
        onDispose { activity.swapOrientation(before) }
    }
}

/** Lautstärketasten auf die Medien-Lautstärke, solange [enabled] (eine Sitzung läuft); danach wieder wie das System entscheidet. */
@Composable
private fun MediaVolumeKeysWhile(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        val activity = view.context as? Activity
        if (!enabled || activity == null) return@DisposableEffect onDispose { }
        activity.volumeControlStream = AudioManager.STREAM_MUSIC
        onDispose { activity.volumeControlStream = AudioManager.USE_DEFAULT_STREAM_TYPE }
    }
}

/** Setzt die gewünschte Lage der Activity auf [to] und gibt die vorige zurück. */
private fun Activity.swapOrientation(to: Int): Int = requestedOrientation.also { requestedOrientation = to } // Abweichung LAYOUT-03: nur auf Zeit beim Atmen und in der Stille im Vollbild, in der Lage, in der begonnen wurde; kein Layout verlässt sich darauf (UX-Prüfung 2026-12-02, Befund 6)

/** Der [AppContainer] der laufenden App (für die Fabriken der ViewModels). */
@Composable
private fun v3Container(): AppContainer = (LocalContext.current.applicationContext as AtemkraftApplication).container
