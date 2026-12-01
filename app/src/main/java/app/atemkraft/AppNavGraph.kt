package app.atemkraft

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import app.atemkraft.data.Areas
import app.atemkraft.data.Pranayama
import app.atemkraft.data.SafetySettings
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.Situations
import app.atemkraft.data.lastPracticed
import app.atemkraft.data.recentlyPracticed
import app.atemkraft.domain.AdjustDefaults
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.GONG_INTERVAL_DEFAULT_MINUTES
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.OwnCollection
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.UncaughtErrors
import app.atemkraft.domain.toFreePattern
import app.atemkraft.ui.about.AboutScreen
import app.atemkraft.ui.atemlehre.AtemlehreScreen
import app.atemkraft.ui.atemlehre.PranayamaScreen
import app.atemkraft.ui.atemlehre.YogaLehreScreen
import app.atemkraft.ui.detail.DetailDestination
import app.atemkraft.ui.detail.LastPractice
import app.atemkraft.ui.glossary.GlossaryScreen
import app.atemkraft.ui.home.HomeActions
import app.atemkraft.ui.home.HomeCatalog
import app.atemkraft.ui.home.HomeScreen
import app.atemkraft.ui.home.ResumeEntry
import app.atemkraft.ui.learn.LearnActions
import app.atemkraft.ui.learn.LearnScreen
import app.atemkraft.ui.learn.ProgramsScreen
import app.atemkraft.ui.log.LogbookActions
import app.atemkraft.ui.log.LogbookScreen
import app.atemkraft.ui.log.RECENT_OPEN
import app.atemkraft.ui.log.lastPracticeSummary
import app.atemkraft.ui.meditation.MeditationHeader
import app.atemkraft.ui.meditation.MeditationScreen
import app.atemkraft.ui.navigation.AboutRoute
import app.atemkraft.ui.navigation.AtemlehreRoute
import app.atemkraft.ui.navigation.AtmenRoute
import app.atemkraft.ui.navigation.DetailRoute
import app.atemkraft.ui.navigation.EigeneRoute
import app.atemkraft.ui.navigation.GlossaryRoute
import app.atemkraft.ui.navigation.LernenRoute
import app.atemkraft.ui.navigation.LogbookRoute
import app.atemkraft.ui.navigation.MeditationRoute
import app.atemkraft.ui.navigation.OwnCreationsRoute
import app.atemkraft.ui.navigation.OwnFavoritesRoute
import app.atemkraft.ui.navigation.PatternEditorRoute
import app.atemkraft.ui.navigation.PranayamaRoute
import app.atemkraft.ui.navigation.ProgramsRoute
import app.atemkraft.ui.navigation.SettingsRoute
import app.atemkraft.ui.navigation.VoicesRoute
import app.atemkraft.ui.navigation.YogaLehreRoute
import app.atemkraft.ui.navigation.switchTab
import app.atemkraft.ui.own.MeditationFavorite
import app.atemkraft.ui.own.OwnActions
import app.atemkraft.ui.own.OwnCreationsScreen
import app.atemkraft.ui.own.OwnFavoritesScreen
import app.atemkraft.ui.own.OwnHistory
import app.atemkraft.ui.own.OwnPatternsScreen
import app.atemkraft.ui.own.OwnView
import app.atemkraft.ui.patterns.EditorSilenceSource
import app.atemkraft.ui.patterns.PatternEditorDestination
import app.atemkraft.ui.patterns.PatternEditorPreload
import app.atemkraft.ui.settings.DevPages
import app.atemkraft.ui.settings.SettingsScreen
import app.atemkraft.ui.settings.SettingsViewModel
import app.atemkraft.ui.settings.VoicesScreen
import app.atemkraft.ui.settings.rememberPatternTransfer
import app.atemkraft.ui.theme.Motion
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Was die Ziele des Graphen aus den Repositories lesen, gesammelt in der App-Wurzel ab App-Start:
 * Beim Öffnen einer Seite springt nichts von einem Standardwert auf den gespeicherten (ARC-3).
 */
@Stable
internal class GraphState(
    safetySettings: State<SafetySettings>,
    markedExercises: State<Set<String>>,
    logEntries: State<List<SessionLogEntry>>,
    meditationConfig: State<MeditationConfig>,
    meditationSpeechAvailable: State<Boolean>,
    gongIntervalMin: State<Int>,
    welcomeDismissed: State<Boolean>,
    showStreak: State<Boolean>,
    historyWeeksOpen: State<Boolean>,
    ownCollection: State<OwnCollection>,
) {
    val safetySettings by safetySettings
    val markedExercises by markedExercises
    val logEntries by logEntries
    val meditationConfig by meditationConfig
    val meditationSpeechAvailable by meditationSpeechAvailable
    val gongIntervalMin by gongIntervalMin
    val welcomeDismissed by welcomeDismissed
    val showStreak by showStreak
    val historyWeeksOpen by historyWeeksOpen
    val ownCollection by ownCollection
}

@Composable
internal fun rememberGraphState(container: AppContainer): GraphState {
    val settings = container.settingsRepository
    val safety = settings.safetySettings.collectAsStateWithLifecycle(initialValue = SafetySettings())
    val marked = settings.markedExercises.collectAsStateWithLifecycle(initialValue = emptySet())
    val log = container.logbookRepository.entries.collectAsStateWithLifecycle(initialValue = emptyList())
    val meditationConfig = settings.meditationSettings.collectAsStateWithLifecycle(initialValue = MeditationConfig())
    val speech = container.meditationController.speechAvailable.collectAsStateWithLifecycle()
    val gong = settings.gongIntervalMin.collectAsStateWithLifecycle(initialValue = GONG_INTERVAL_DEFAULT_MINUTES)
    // Bis DataStore antwortet, gilt die Karte als weggeklickt: Wer sie schon geschlossen hat, sieht
    // sie beim Start nicht kurz aufblitzen; beim ersten Start erscheint sie einen Augenblick später.
    val welcome = settings.welcomeDismissed.collectAsStateWithLifecycle(initialValue = true)
    // Ab Werk aus (AB-25): Bis DataStore antwortet, blitzt keine Serie auf.
    val streak = settings.showStreak.collectAsStateWithLifecycle(initialValue = false)
    val weeksOpen = settings.historyWeeksOpen.collectAsStateWithLifecycle(initialValue = false)
    val collection = settings.ownCollection.collectAsStateWithLifecycle(initialValue = OwnCollection.CREATIONS)
    return remember(safety, marked, log, meditationConfig, speech, gong, welcome, streak, weeksOpen, collection) {
        GraphState(safety, marked, log, meditationConfig, speech, gong, welcome, streak, weeksOpen, collection)
    }
}

/**
 * Die Ziele der App je Feature: die vier Tabs ([app.atemkraft.ui.navigation.TopTab]) und die
 * Push-Seiten ([pushComposable]). Schreibvorgänge laufen im App-weiten Scope
 * ([AppContainer.appScope]); Sitzungen starten über [playback].
 */
internal fun NavGraphBuilder.appGraph(
    navController: NavController,
    container: AppContainer,
    playback: PlaybackState,
    state: GraphState,
    settingsViewModel: SettingsViewModel,
) {
    val scope = container.appScope
    val exercises = container.exerciseRepository
    val savedPatterns = container.savedPatternsRepository
    val settings = container.settingsRepository
    val back: () -> Unit = { navController.popBackStack() }
    val openDetail: (String) -> Unit = { id -> navController.navigate(DetailRoute(id)) }
    val openLore: (String) -> Unit = { patternId -> navController.navigate(YogaLehreRoute(patternId)) }
    // Nur, was sich noch öffnen lässt: eingebaute Übungen und vorhandene gespeicherte Muster – nicht
    // die Meditation, nicht das Tagesmuster (heute ein anderes) oder der Entwurf (Logbuch-Einträge;
    // „Zuletzt geübt“ nach derselben Regel über lastPracticed).
    val openable: (String) -> Boolean = { id -> id != ExerciseIds.DAILY && id != ExerciseIds.DRAFT && exercises.byId(id) != null }

    composable<AtmenRoute> {
        // Beim Betreten und bei jeder Rückkehr in die App den Tageswechsel prüfen (die App kann
        // über Mitternacht auf diesem Tab stehen); danach folgt die Karte dem Repository.
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { exercises.currentDaily() }
        val dailyPattern by exercises.daily.collectAsStateWithLifecycle()
        // „Gespeichert“ direkt aus der DB ableiten: deckt Speichern, App-Neustart am
        // selben Tag und ein früher gespeichertes Tagesmuster mit gleichen Zahlen ab;
        // ein eigenes Muster mit gleichen Zahlen zählt nicht (Herkunft).
        val patterns by savedPatterns.patterns.collectAsStateWithLifecycle(initialValue = emptyList())
        val catalog = remember {
            HomeCatalog(
                exercisesByFamily = exercises.guidedByFamily,
                situations = Situations.all,
                areas = Areas.all,
                yogaExerciseIds = Pranayama.exerciseIds,
                habits = exercises.programs,
                resolve = { id -> exercises.byId(id) },
            )
        }
        HomeScreen(
            catalog = catalog,
            daily = dailyPattern,
            dailySaved = savedPatterns.isDailySaved(dailyPattern, patterns),
            actions = HomeActions(
                onRegenerateDaily = exercises::regenerateDaily,
                onDailySavedChange = { save ->
                    val pattern = dailyPattern
                    scope.launch {
                        if (save) savedPatterns.save(pattern) else savedPatterns.unsave(pattern)
                    }
                },
                onSelect = openDetail,
                onOpenSettings = { navController.navigate(SettingsRoute()) },
                onDismissWelcome = { scope.launch { settings.dismissWelcome() } },
                onDesignFrom = { spec -> navController.navigate(PatternEditorRoute.of(spec)) },
                // Die Karte verspricht „ein paar Minuten“: Die Resonanz-Atmung öffnet mit 3 statt 10 min.
                onOpenWelcome = { id -> navController.navigate(DetailRoute(id, minutes = WELCOME_MINUTES)) },
                onOpenPranayama = { navController.navigate(YogaLehreRoute()) },
            ),
            markedIds = state.markedExercises,
            // Erster Start: ruhiger Einstieg mit Gesundheitshinweis, bis der Nutzer ihn wegklickt.
            welcome = if (state.welcomeDismissed) null else exercises.byId(WELCOME_EXERCISE_ID),
            // Wiederkommen: die zuletzt geübte Übung (dieselbe Regel wie der Shortcut), mit ihrer Startdauer.
            resume = rememberResumeEntry(remember(state.logEntries, patterns) { lastPracticed(state.logEntries, patterns) }, settings),
            // „Selbst gestalten“ öffnet den Editor mit dem Tagesmuster: vorab messen, solange das Blatt steht.
            whileDailySheetOpen = { PatternEditorPreload(dailyPattern.spec.toFreePattern()) },
        )
    }
    composable<EigeneRoute> {
        val patterns by savedPatterns.patterns.collectAsStateWithLifecycle(initialValue = emptyList())
        // „Zuletzt geübt“: die neuesten Übungen, die es noch gibt (Liste neueste zuerst), je einmal;
        // neu berechnet, wenn ein Muster gelöscht oder umbenannt wird. Dieselbe Regel wie der Shortcut.
        val recent = remember(state.logEntries, patterns) { recentlyPracticed(state.logEntries, patterns, limit = RECENT_OPEN) }
        OwnPatternsScreen(
            savedPatterns = patterns,
            actions = OwnActions(
                onNewPattern = { navController.navigate(PatternEditorRoute()) },
                onSelect = openDetail,
                onDeletePattern = { id -> scope.launch { savedPatterns.delete(id) } },
                onOpenSettings = { navController.navigate(SettingsRoute()) },
                onOpenLogbook = { navController.navigate(LogbookRoute) { launchSingleTop = true } },
                // Stift auf der Karte: derselbe Editor wie „Anpassen“ auf der Detailseite des Musters.
                onEditPattern = { id -> navController.navigate(PatternEditorRoute(patternId = id)) },
                onWeeksOpenChange = { open -> scope.launch { settings.setHistoryWeeksOpen(open) } },
                onCollectionChange = { collection -> scope.launch { settings.setOwnCollection(collection) } },
                onOpenAllCreations = { navController.navigate(OwnCreationsRoute) { launchSingleTop = true } },
                onOpenAllFavorites = { navController.navigate(OwnFavoritesRoute) { launchSingleTop = true } },
                onOpenMeditation = { navController.switchTab(MeditationRoute) },
                // Leerer Verlauf: derselbe ruhige Einstieg wie die Willkommenskarte, 3 statt 10 min.
                onOpenFirst = { id -> navController.navigate(DetailRoute(id, minutes = WELCOME_MINUTES)) },
            ),
            // „Tut mir gut“: markierte eingebaute Übungen in Familien-Reihenfolge, dann markierte
            // Muster, zuletzt die Meditation.
            favorites = exercises.favorites(state.markedExercises, patterns),
            meditationFavorite = meditationFavorite(state),
            history = OwnHistory(entries = state.logEntries, recent = recent, first = exercises.byId(WELCOME_EXERCISE_ID)),
            view = OwnView(weeksOpen = state.historyWeeksOpen, collection = state.ownCollection),
        )
        // „+“ öffnet den Editor mit der Vorgabe 4·6: vorab messen, solange der Tab zu sehen ist.
        PatternEditorPreload(FreePattern.DEFAULT)
    }
    composable<MeditationRoute> {
        // System-TTS erst hier anbinden (nicht beim App-Start), idempotent; ein Sprachmodell lädt erst der Start.
        LaunchedEffect(Unit) { container.meditationController.checkSpeech() }
        MeditationScreen(
            initialConfig = state.meditationConfig,
            speechAvailable = state.meditationSpeechAvailable,
            gongIntervalMin = state.gongIntervalMin,
            header = MeditationHeader(
                onOpenSettings = { navController.navigate(SettingsRoute(focusMeditation = true)) },
                marked = ExerciseIds.MEDITATION in state.markedExercises,
                onMarkedChange = { marked -> scope.launch { settings.setExerciseMarked(ExerciseIds.MEDITATION, marked) } },
            ),
            // Raste des Zeitrings: leicht je Minute, deutlicher je 5. Bedien-Rückmeldung,
            // kein Session-Cue: unabhängig vom App-Schalter, Android regelt sie (AUDIO-05).
            onDurationTick = { major -> container.hapticPlayer.dialTick(strong = major) },
            onStart = { config ->
                scope.launch { settings.setMeditationConfig(config) }
                // „Vorher atmen“: erst Resonanz-Atmung, dann ohne Bruch die Stille.
                val before = exercises.byId(BREATH_BEFORE_EXERCISE_ID).takeIf { config.breathBeforeMinutes > 0 }
                if (before != null) playback.startBreathThenSilence(before, config) else playback.startMeditation(config)
            },
            onGongInterval = { minutes -> scope.launch { settings.setGongIntervalMin(minutes) } },
            // Keine deutsche Sprachausgabe: direkt zum aufgeklappten Stimmen-Katalog.
            onOpenVoices = { navController.navigate(VoicesRoute) },
        )
    }
    composable<LernenRoute> {
        LearnScreen(
            LearnActions(
                onOpenSettings = { navController.navigate(SettingsRoute()) },
                onOpenYogaLehre = { navController.navigate(YogaLehreRoute()) },
                onOpenGlossary = { navController.navigate(GlossaryRoute) },
                onOpenAbout = { navController.navigate(AboutRoute) },
                onOpenExercise = openDetail,
            ),
        )
    }
    pushComposable<DetailRoute> { entry ->
        val route = entry.toRoute<DetailRoute>()
        DetailDestination(
            exerciseId = route.exerciseId,
            initialMinutes = route.minutes,
            exercises = exercises,
            savedPatterns = savedPatterns,
            settings = settings,
            scope = scope,
            safety = state.safetySettings,
            markedIds = state.markedExercises,
            // Neueste Sitzung dieser Übung (Liste neueste zuerst); nicht beim Muster des Tages, dessen
            // Inhalt täglich wechselt.
            lastPractice = route.exerciseId.takeIf { it != ExerciseIds.DAILY }
                ?.let { id -> state.logEntries.firstOrNull { it.exerciseId == id } }
                ?.let { last -> lastPracticeSummary(last).let { (shown, spoken) -> LastPractice(shown, spoken) } },
            // Die Detailseite geht erst, wenn die Übung läuft (beim ersten Mal nach der Erlaubnis-Frage).
            onStart = { exercise, config ->
                playback.startBreath(exercise, config) { navController.popIfTop(entry) }
            },
            onOpenLore = openLore,
            onOpenEditor = { route -> navController.navigate(route) },
            // Duplizieren öffnet die Kopie, nur solange diese Seite oben liegt.
            onOpenDetail = { id -> if (navController.currentBackStackEntry == entry) openDetail(id) },
            onOpenGlossary = { navController.navigate(GlossaryRoute) },
            onBack = back,
            // Unauflösbare Route (z. B. gelöschtes Muster): zurück, nur solange diese Seite oben liegt.
            onMissing = { navController.popIfTop(entry) },
            // Die Seite bleibt unter dem Overlay komponiert (MainActivity, inertWhen).
            covered = playback.overlayOpen,
        )
    }
    pushComposable<PatternEditorRoute> { entry ->
        val route = entry.toRoute<PatternEditorRoute>()
        val drafts = container.editorDrafts
        PatternEditorDestination(
            patternId = route.patternId,
            fromDaily = route.fromDaily,
            repository = savedPatterns,
            dailySpec = { route.dailySpec() ?: exercises.currentDaily().spec },
            scope = scope,
            // Ausprobieren ohne Speichern: Der Editor bleibt unter der Session offen –
            // probieren, nachstellen, noch einmal probieren.
            onStart = playback::startBreath,
            onOpenLore = openLore,
            // Bewusst verlassen: Der Entwurf ist entschieden oder unverändert (F-01).
            onBack = {
                drafts.release(entry.id)
                back()
            },
            // Muster gelöscht: zurück, nur solange der Editor oben liegt (CODE-05).
            onMissing = { navController.popIfTop(entry) },
            // Vorschau-Ton mit den Klängen der App, still neben einer laufenden Übung.
            cueSettings = playback.cueSettings,
            otherAudioActive = playback.anyActive,
            // Intensive eigene Muster: derselbe Sicherheitsdialog wie auf der Detailseite.
            safety = state.safetySettings,
            // „Danach Stille“ wie auf der Detailseite: Vorgabe aus den Einstellungen, Wahl je Muster.
            silence = EditorSilenceSource(
                default = settings.silenceAfterDefault,
                stored = { id -> settings.exerciseSilence(ExerciseIds.saved(id)) },
                onStore = { id, minutes -> scope.launch { settings.setExerciseSilence(ExerciseIds.saved(id), minutes) } },
            ),
            onConfirmedSafety = { key ->
                scope.launch { settings.acknowledgeSafety(key) }
            },
            // Re-Tap und Ende der Activity fragen nach, statt einen Entwurf still zu verwerfen (F-01).
            onState = { drafts.track(entry.id, it) },
            restored = drafts::takeReopened.takeIf { route.restoreDraft },
        )
    }
    pushComposable<SettingsRoute> { entry ->
        // System-TTS anbinden, damit die Stimmen-Auswahl auch hier gefüllt ist (ohne Sprachmodell).
        LaunchedEffect(Unit) { container.meditationController.checkSpeech() }
        val patternTransfer = rememberPatternTransfer(savedPatterns, settings, container.logbookRepository)
        val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
        SettingsScreen(
            state = settingsState,
            actions = settingsViewModel.actions,
            onOpenAbout = { navController.navigate(AboutRoute) },
            onBack = back,
            transfer = patternTransfer,
            focusMeditation = entry.toRoute<SettingsRoute>().focusMeditation,
            onOpenVoices = { navController.navigate(VoicesRoute) },
            // Die alten Einzelseiten der Lehre nur im Debug-Build (Entscheidung S8).
            devPages = if (BuildConfig.DEBUG) {
                DevPages(
                    onOpenAtemlehre = { navController.navigate(AtemlehreRoute()) },
                    onOpenPranayama = { navController.navigate(PranayamaRoute) },
                )
            } else {
                null
            },
        )
    }
    pushComposable<VoicesRoute> {
        // System-TTS anbinden, damit „Ohne gewählte Stimme spricht die Sprachausgabe deines Geräts“ stimmt.
        LaunchedEffect(Unit) { container.meditationController.checkSpeech() }
        val settingsState by settingsViewModel.state.collectAsStateWithLifecycle()
        VoicesScreen(state = settingsState, actions = settingsViewModel.actions, onBack = back)
    }
    pushComposable<LogbookRoute> {
        LogbookScreen(
            entries = state.logEntries,
            onBack = back,
            actions = LogbookActions(
                canOpen = openable,
                onOpenExercise = openDetail,
                onSetFeeling = { id, feeling -> scope.launch { container.logbookRepository.setFeeling(id, feeling) } },
                onDeleteEntry = { id -> scope.launch { container.logbookRepository.delete(id) } },
            ),
            showStreak = state.showStreak,
            weeksOpen = state.historyWeeksOpen,
            onWeeksOpenChange = { open -> scope.launch { settings.setHistoryWeeksOpen(open) } },
        )
    }
    pushComposable<OwnCreationsRoute> {
        val patterns by savedPatterns.patterns.collectAsStateWithLifecycle(initialValue = emptyList())
        OwnCreationsScreen(
            patterns = patterns,
            onBack = back,
            onSelect = openDetail,
            onEdit = { id -> navController.navigate(PatternEditorRoute(patternId = id)) },
            onDelete = { id -> scope.launch { savedPatterns.delete(id) } },
            onNewPattern = { navController.navigate(PatternEditorRoute()) },
        )
    }
    pushComposable<OwnFavoritesRoute> {
        val patterns by savedPatterns.patterns.collectAsStateWithLifecycle(initialValue = emptyList())
        OwnFavoritesScreen(
            favorites = exercises.favorites(state.markedExercises, patterns),
            onBack = back,
            onSelect = openDetail,
            meditation = meditationFavorite(state),
            onOpenMeditation = { navController.switchTab(MeditationRoute) },
        )
    }
    pushComposable<GlossaryRoute> {
        GlossaryScreen(onBack = back)
    }
    pushComposable<AtemlehreRoute> { entry ->
        AtemlehreScreen(
            onBack = back,
            onOpenExercise = openDetail,
            focus = entry.toRoute<AtemlehreRoute>().focus,
        )
    }
    pushComposable<YogaLehreRoute> { entry ->
        YogaLehreScreen(
            onBack = back,
            onOpenExercise = openDetail,
            focus = entry.toRoute<YogaLehreRoute>().focus,
        )
    }
    pushComposable<PranayamaRoute> {
        PranayamaScreen(onBack = back, onOpenExercise = openDetail)
    }
    pushComposable<ProgramsRoute> {
        // Programme: Infoseiten ohne Start, gelesen statt geübt (Nutzer 2026-10-23).
        ProgramsScreen(programs = exercises.programs, onBack = back, onOpenExercise = openDetail, markedIds = state.markedExercises)
    }
    pushComposable<AboutRoute> {
        val lastError by UncaughtErrors.last.collectAsStateWithLifecycle()
        AboutScreen(onBack = back, lastError = lastError)
    }
}

/**
 * Übung der Willkommenskarte im Atmen-Tab: die Resonanz-Atmung, die einzige „gut belegte“ Übung,
 * ruhig und ohne Halten (Nutzer 2026-10-24).
 */
private const val WELCOME_EXERCISE_ID = "resonanz"

/** Übung für „Vorher atmen“ im Tab Meditation: ruhig, ohne Halten, ein gutes Ankommen vor der Stille. */
private const val BREATH_BEFORE_EXERCISE_ID = "resonanz"

/**
 * Dauer, mit der die Willkommenskarte die Übung öffnet („ein paar Minuten“), statt ihrer
 * Voreinstellung; nur für diesen Einstieg, nicht als Anpassung gespeichert (Auswertung 2026-10-24).
 */
private const val WELCOME_MINUTES = 3

/** Zurück, nur solange [entry] oben liegt: Ein spätes „fehlt“ nimmt keine fremde Seite vom Stapel. */
private fun NavController.popIfTop(entry: NavBackStackEntry) {
    if (currentBackStackEntry?.id == entry.id) popBackStack()
}

/**
 * Push-Ziel (Detail, Einstellungen, …): gleitet hierarchisch herein und beim Zurück wieder hinaus,
 * jeweils mit Blende. Ein Ort für die vier Übergänge statt fünf Kopien (S-29).
 */
private inline fun <reified T : Any> NavGraphBuilder.pushComposable(
    noinline content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) {
    composable<T>(
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(Motion.NavPush)) +
                fadeIn(tween(Motion.NavPush))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(Motion.NavPush)) +
                fadeOut(tween(Motion.NavPush))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(Motion.NavPush)) +
                fadeIn(tween(Motion.NavPush))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(Motion.NavPush)) +
                fadeOut(tween(Motion.NavPush))
        },
        content = content,
    )
}

/**
 * [ResumeEntry] zur zuletzt geübten Übung [last] (`lastPracticed` aus dem Logbuch): die Dauer, mit
 * der ihre Detailseite startet – gespeicherte Anpassung ([SettingsRepository.exerciseIntervals]),
 * sonst die Voreinstellung. `null`, bis die Einstellungen gelesen sind: Die Zeile erscheint dann mit
 * der richtigen Zahl, statt erst die Voreinstellung zu zeigen und umzuspringen.
 */
@Composable
private fun rememberResumeEntry(last: Exercise?, settings: SettingsRepository): ResumeEntry? {
    val entry by remember(last, settings) {
        if (last == null) {
            flowOf(null)
        } else {
            val defaults = AdjustDefaults.of(last)
            settings.exerciseIntervals(last.id).map { saved ->
                val duration = saved?.duration?.coerceIn(defaults.durationRange) ?: defaults.duration
                ResumeEntry(last, duration, defaults.roundBased)
            }
        }
    }.collectAsStateWithLifecycle(initialValue = null)
    // Wechselt die Übung, zählt erst der neue Wert (kein Name mit der Dauer der vorigen).
    return entry?.takeIf { it.exercise.id == last?.id }
}

/** Die Meditation in „Tut mir gut“, wenn sie markiert ist: mit der zuletzt gewählten Dauer (offen = null). */
private fun meditationFavorite(state: GraphState): MeditationFavorite? = if (ExerciseIds.MEDITATION in state.markedExercises) {
    MeditationFavorite(minutes = state.meditationConfig.minutes.takeIf { state.meditationConfig.mode != MeditationMode.FREE })
} else {
    null
}
