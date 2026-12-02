package app.atemkraft

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.atemkraft.data.lastPracticed
import app.atemkraft.playback.PlaybackService
import app.atemkraft.ui.components.LocalCompactHeight
import app.atemkraft.ui.components.inertWhen
import app.atemkraft.ui.components.rememberCompactHeight
import app.atemkraft.ui.navigation.AppTabBar
import app.atemkraft.ui.navigation.AppTabRail
import app.atemkraft.ui.navigation.DetailRoute
import app.atemkraft.ui.navigation.HideableTabBar
import app.atemkraft.ui.navigation.LocalTabBarState
import app.atemkraft.ui.navigation.MeditationRoute
import app.atemkraft.ui.navigation.TabBarToggle
import app.atemkraft.ui.navigation.TopTab
import app.atemkraft.ui.navigation.isTabRoot
import app.atemkraft.ui.navigation.rememberTabBarAssistance
import app.atemkraft.ui.navigation.rememberTabBarState
import app.atemkraft.ui.navigation.switchTab
import app.atemkraft.ui.navigation.tabOnStack
import app.atemkraft.ui.settings.SettingsViewModel
import app.atemkraft.ui.theme.AtemkraftTheme
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.Motion
import app.atemkraft.ui.theme.Sizes
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    /** Vorschau v3: Tipp auf die Sitzungs-Benachrichtigung öffnet das Vollbild (nur die feste Aktion zählt, SEC-PLAT-02). */
    private val openSession = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App ist dark-only: Systemleisten-Icons immer hell, unabhängig vom System-Hell/Dunkel-Modus.
        // Ohne expliziten Style würden sie im hellen System-Modus dunkel auf dunklem Indigo gezeichnet.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // App-Shortcut (Long-Press auf das Icon): nur die Aktion zählt, geprüft gegen feste Konstanten
        // (AppShortcut.fromAction, SEC-PLAT-02); nach dem Drehen nicht noch einmal.
        val shortcut = if (savedInstanceState == null) AppShortcut.fromAction(intent?.action) else null
        if (BuildConfig.V3_UI && savedInstanceState == null) openSession.value = intent?.action == PlaybackService.ACTION_OPEN_SESSION
        setContent {
            if (BuildConfig.V3_UI) {
                // Neue Oberfläche „Atemraum“ (Debug-Build, Scheibe 1): Raum statt Tabs. Shortcuts nach
                // navigation §6; „Zuletzt“ und die Erinnerung landen vorerst im Raum (E-4 offen).
                AtemraumApp(openSession = openSession.value, onConsumeOpenSession = { openSession.value = false }, shortcut = shortcut)
            } else {
                AtemkraftTheme {
                    AtemkraftApp(shortcut = shortcut)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (BuildConfig.V3_UI && intent.action == PlaybackService.ACTION_OPEN_SESSION) openSession.value = true
    }

    override fun onDestroy() {
        // Endgültig vorbei (Shortcut, Erinnerung mit CLEAR_TASK, Zurück auf der Startseite), nicht
        // beim Drehen: Ein ungespeicherter Entwurf im Editor wird zur Nachfrage (F-01).
        if (isFinishing) (application as AtemkraftApplication).container.editorDrafts.finished()
        super.onDestroy()
    }
}

/**
 * Rahmen der App: Scaffold mit Mini-Leisten und Tab-Leiste unten, darin der NavHost ([appGraph]);
 * darüber der Griff der Tab-Leiste in der Tiefe und die Overlays laufender Sitzungen
 * ([PlaybackOverlays]).
 */
@Composable
private fun AtemkraftApp(
    // Geöffnet über einen App-Shortcut: einmal dorthin navigieren.
    shortcut: AppShortcut? = null,
    // An der Activity und ab App-Start gesammelt: Beim Öffnen springt kein Schalter (ARC-3).
    settingsViewModel: SettingsViewModel = viewModel(factory = appContainer().settingsViewModelFactory),
) {
    val container = appContainer()
    val navController = rememberNavController()
    val playback = rememberPlaybackState(container)
    val graphState = rememberGraphState(container)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    // Markiert ist der Tab, zu dessen Stapel die Seite gehört – auch auf Push-Seiten und nach
    // einem wiederhergestellten Stapel (Eigene › Editor, dann Meditation und zurück); ein erneuter
    // Tipp darauf führt zu seiner Startseite zurück (tapTab).
    val selectedTab = remember(navBackStackEntry) { navController.tabOnStack() }
    // Re-Tap über einem ungespeicherten Entwurf: erst fragen (F-01); der Tab übersteht Drehen.
    var leaveTab by rememberSaveable { mutableStateOf<TopTab?>(null) }
    val onTabTap: (TopTab) -> Unit = { tab ->
        if (navController.tapTabKeepingDraft(tab, selected = tab == selectedTab, container.editorDrafts)) leaveTab = tab
    }

    // Tab-Leiste in der Tiefe: offen, wer von einem Tab kommt (E4, 2026-11-25); Griff oder Wischen
    // (Startleiste, Mini-Leiste, Band über den unteren Leisten, Griff) klappen sie ein und wieder auf,
    // das gilt bis zur Rückkehr auf einen Tab – auch über Drehen und Prozess-Tod.
    val tabBar = rememberTabBarState()
    // Mit Bedienhilfe, der Wischgesten gehören (TalkBack, Switch Access), bleibt sie in der Tiefe offen.
    val assistance = rememberTabBarAssistance()
    LaunchedEffect(assistance) { tabBar.keepOpen = assistance }
    // Vor der ersten Seite (null) ist nichts bekannt: Kein „Tab“ setzt eine gesicherte Wahl zurück.
    val entry = navBackStackEntry
    LaunchedEffect(entry?.id) { if (entry != null) tabBar.enter(onTab = currentDestination.isTabRoot(), tab = selectedTab, page = entry) }
    val inDepth = entry != null && !currentDestination.isTabRoot()
    // Was in den Systemgesten am unteren Rand aufsetzt (Home), bleibt dem System.
    val gestureBottom = WindowInsets.systemGestures.getBottom(LocalDensity.current)
    val windowHeight = LocalWindowInfo.current.containerSize.height
    val tabBarOpenMinHeight = with(LocalDensity.current) { Sizes.TabBarOpenMinHeight.roundToPx() }
    SideEffect {
        tabBar.gestureZoneTop = (windowHeight - gestureBottom).toFloat()
        tabBar.windowHeight = windowHeight.toFloat()
        // Niedriges Fenster (klein, quer): in der Tiefe ab Werk eingeklappt, sonst fehlte Editor und Detail der Platz.
        tabBar.compact = windowHeight < tabBarOpenMinHeight
    }
    // Oberkante des Inhalts (px im Fenster) für das Wischband über den unteren Leisten.
    var contentTop by remember { mutableFloatStateOf(0f) }

    // Shortcut: Resonanz-Atmung und „Zuletzt geübt“ als Detailseite im Stapel von „Atmen“, die
    // Meditation als Tab. „Zuletzt“ liest die App jetzt selbst aus dem Logbuch – der Shortcut trägt
    // keine Daten. Gibt es nichts mehr zu öffnen, bleibt die App auf ihrer Startseite.
    LaunchedEffect(Unit) {
        if (shortcut == null) return@LaunchedEffect
        // Erst navigieren, wenn der NavHost seinen Graphen gesetzt hat.
        navController.currentBackStackEntryFlow.first()
        when (shortcut) {
            AppShortcut.RESONANCE -> navController.navigate(DetailRoute(AppShortcut.RESONANCE_EXERCISE_ID))

            AppShortcut.MEDITATION -> navController.switchTab(MeditationRoute)

            AppShortcut.LAST -> {
                val last = lastPracticed(container.logbookRepository.entries.first(), container.savedPatternsRepository.patterns.first())
                last?.let { navController.navigate(DetailRoute(it.id)) }
            }
        }
    }

    // Niedriges Fenster (quer, Splitscreen; 2026-11-27): Rail links statt Tab-Leiste unten, kein Griff,
    // kein Wischen – die Rail steht immer. Hochkant bleibt alles wie bisher.
    val compactHeight = rememberCompactHeight()
    CompositionLocalProvider(LocalCompactHeight provides compactHeight) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Laufende Session/Meditation liegen bei Bedarf als Vollbild-Overlay über dem Scaffold;
            // minimiert erscheinen sie als „Now-Playing“-Mini-Leiste über der Tab-Leiste.
            Scaffold(
                modifier = Modifier.inertWhen(playback.overlayOpen),
                bottomBar = {
                    // Ihre Oberkante trägt den Griff der Tab-Leiste, solange die Seite keine Startleiste hat.
                    Column(Modifier.onGloballyPositioned { tabBar.bottomBarTop = it.positionInRoot().y }) {
                        // Auch auf der Mini-Leiste öffnet Wischen nach oben die Tab-Leiste, nach unten schließt es sie.
                        Column(
                            if (compactHeight) {
                                Modifier
                            } else {
                                Modifier.pointerInput(tabBar) { with(tabBar) { detectSwipe(opens = true, closes = true) { bottomBarTop } } }
                            },
                        ) {
                            PlaybackMiniBars(playback)
                        }
                        // Auf den vier Tabs immer; in der Tiefe nur, wenn per Griff oder Wischen aufgeklappt.
                        // Quer steht stattdessen die Rail links.
                        if (!compactHeight) {
                            HideableTabBar(visible = !inDepth || !tabBar.collapsed, state = tabBar, ready = entry != null) {
                                AppTabBar(selected = selectedTab, onTap = onTabTap)
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(Modifier.padding(innerPadding).fillMaxSize()) {
                    if (compactHeight) {
                        // Die Systemleisten zieht der Rahmen schon ab (innerPadding).
                        AppTabRail(selected = selectedTab, onTap = onTabTap, windowInsets = WindowInsets(0))
                    }
                    CompositionLocalProvider(LocalTabBarState provides tabBar.takeUnless { compactHeight }) {
                        // Push-Ziele (Detail/Settings/…) gleiten hierarchisch herein/heraus (pushComposable);
                        // Tab-Wechsel blenden nur dezent – kein Ghosting mehr.
                        NavHost(
                            navController = navController,
                            startDestination = TopTab.START.route,
                            // Tablets/Foldables: Inhalte auf lesbare Breite begrenzen und mittig setzen;
                            // die Seitenränder zeigen den (identischen) Fensterhintergrund.
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                // Wischen nach oben am unteren Rand jeder Seite der Tiefe (schmaler Streifen) öffnet die
                                // Tab-Leiste, über die ganze Breite und vor dem Scrollen des Inhalts – nur hochkant.
                                .onGloballyPositioned { contentTop = it.positionInRoot().y }
                                .then(if (compactHeight) Modifier else Modifier.pointerInput(tabBar) { with(tabBar) { detectBottomSwipe { contentTop } } })
                                .wrapContentWidth(Alignment.CenterHorizontally)
                                .widthIn(max = Dimens.ContentMaxWidth),
                            enterTransition = { fadeIn(tween(Motion.NavTab)) },
                            exitTransition = { fadeOut(tween(Motion.NavTab)) },
                            popEnterTransition = { fadeIn(tween(Motion.NavTab)) },
                            popExitTransition = { fadeOut(tween(Motion.NavTab)) },
                        ) {
                            appGraph(navController, container, playback, graphState, settingsViewModel)
                        }
                    }
                }
            }

            // Griff der Tab-Leiste in der Tiefe: über der Oberkante der Startleiste bzw. der unteren Leisten,
            // über dem Inhalt. Unter einem offenen Overlay gibt es ihn nicht (auch nicht für TalkBack).
            if (inDepth && !playback.overlayOpen && !compactHeight) TabBarToggle(tabBar, Modifier.align(Alignment.TopCenter))

            PlaybackOverlays(playback = playback)

            EditorDraftDialogs(
                navController = navController,
                drafts = container.editorDrafts,
                repository = container.savedPatternsRepository,
                scope = container.appScope,
                leaveTab = leaveTab,
                onLeaveTabChange = { leaveTab = it },
            )
        }
    }
}

/** Der [AppContainer] der laufenden App. */
@Composable
private fun appContainer(): AppContainer = (LocalContext.current.applicationContext as AtemkraftApplication).container
