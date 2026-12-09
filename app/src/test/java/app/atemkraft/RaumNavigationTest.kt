package app.atemkraft

import android.Manifest
import android.content.pm.ActivityInfo
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.Atlas
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.FakeLogbookDao
import app.atemkraft.data.FakeSavedPatternDao
import app.atemkraft.data.Glossary
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.PatternEdit
import app.atemkraft.data.PatternNames
import app.atemkraft.data.PatternTransferService
import app.atemkraft.data.RaumContent
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.TechniqueContent
import app.atemkraft.data.YogaLehre
import app.atemkraft.data.local.LogEntryEntity
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.IntensityReason
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.domain.VoiceSpec
import app.atemkraft.domain.levelAt
import app.atemkraft.domain.splitAtDots
import app.atemkraft.domain.withoutMarks
import app.atemkraft.playback.engine.Checkpoint
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.FakeCheckpoint
import app.atemkraft.playback.engine.FakeForeground
import app.atemkraft.playback.engine.FakeLogbook
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.ResumePoint
import app.atemkraft.playback.engine.RunNotes
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SessionEngine
import app.atemkraft.playback.engine.SessionPlanFactory
import app.atemkraft.playback.engine.SilenceGuide
import app.atemkraft.playback.engine.UNDO_WINDOW_MS
import app.atemkraft.playback.engine.adapter.SoundLossNotice
import app.atemkraft.ui.SilentPreviewSound
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.ablauf.AblaufViewModel
import app.atemkraft.ui.ablauf.FLOW_ASK_CONTINUE_TAG
import app.atemkraft.ui.ablauf.FLOW_ASK_STOP_TAG
import app.atemkraft.ui.ablauf.FLOW_FIGURE_TAG
import app.atemkraft.ui.ablauf.FLOW_FORM_TAG
import app.atemkraft.ui.ablauf.FLOW_STOP_TAG
import app.atemkraft.ui.ablauf.FLOW_VEIL_TAG
import app.atemkraft.ui.ablauf.FlowSound
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.ablauf.StilleViewModel
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.EmberShape
import app.atemkraft.ui.components.v3.LocalFormProbe
import app.atemkraft.ui.components.v3.SessionLook
import app.atemkraft.ui.editor.EditorDraftSaver
import app.atemkraft.ui.editor.EditorViewModel
import app.atemkraft.ui.einstellungen.BackupFiles
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.einstellungen.ErinnerungViewModel
import app.atemkraft.ui.einstellungen.SicherungViewModel
import app.atemkraft.ui.einstellungen.StimmenViewModel
import app.atemkraft.ui.einstellungen.VoiceControls
import app.atemkraft.ui.meins.DailyViewModel
import app.atemkraft.ui.meins.LogbuchViewModel
import app.atemkraft.ui.meins.MeinsViewModel
import app.atemkraft.ui.raum.RAUM_TAB_TAG
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.tafel.TafelViewModel
import app.atemkraft.ui.tafel.tafelName
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.uebungen.UebungenViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import app.atemkraft.core.designsystem.R as DesignR
import app.atemkraft.feature.ablauf.R as AblaufR
import app.atemkraft.feature.editor.R as EditorR
import app.atemkraft.feature.einstellungen.R as EinstellungenR
import app.atemkraft.feature.meins.R as MeinsR
import app.atemkraft.feature.raum.R as RaumR
import app.atemkraft.feature.tafel.R as TafelR
import app.atemkraft.feature.uebungen.R as UebungenR
import app.atemkraft.feature.wissen.R as WissenR

/**
 * Wege des Atemraums (docs/konzept/navigation.md §10): die Schale [AtemraumApp] mit echten ViewModels über einem Kern mit
 * virtueller Zeit (der Countdown läuft nur, wenn der Test die Uhr vorstellt). Seit dem Verschlanken (Eigentümer 2026-12-05)
 * zwölf Tests, die zusammengelegten als Tabellen von Wegen ([weg]: jeder beginnt im Raum, ein Fehlschlag nennt ihn):
 * Erststart und Erlaubnis, der Hauptweg (API 28 und 35), die Zurück-Kette je Ort und Herkunft, Laufendes nie ohne Frage ersetzt,
 * Prozesstod, die Sicherheitsfrage von jedem Startpunkt, Zustand übersteht Neuerstellen, kein stiller Verlust eines Entwurfs,
 * das gespeicherte Muster, Löschen und Leeren in zwei Stufen, Beenden mit Netz und die Figur, die dem Atem folgt. Bedien-Details
 * (Ruhe-Zyklus, Sinne-Schalter, Takt) prüft der Eigentümer am Gerät.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = TestMatrix.A54_QUALIFIERS)
class RaumNavigationTest {

    @get:Rule
    val folder = TemporaryFolder()

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val scheduler = TestCoroutineScheduler()

    /** Speicher auf IO, aber für `waitForIdle` sichtbar (A-23): Jeder Schritt wartet, bis Lesen und Schreiben fertig sind. */
    private val io = CountingIo()
    private val storeScope = CoroutineScope(SupervisorJob() + io)
    private val log = FakeLogbook()
    private val notes = RunNotes()
    private lateinit var engine: SessionEngine
    private lateinit var raum: RaumViewModel
    private lateinit var ablauf: AblaufViewModel
    private lateinit var nav: NavHostController
    private lateinit var settings: SettingsRepository
    private lateinit var patterns: SavedPatternsRepository
    private lateinit var logbook: LogbookRepository
    private lateinit var logDao: FakeLogbookDao

    /** Muster des Tages des Blatts (eigene Instanz wie in der App, hier sichtbar für die Prüfung von ↻). */
    private lateinit var dailyExercises: ExerciseRepository

    @Before
    fun setUp() {
        rule.registerIdlingResource(io)
        settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "settings.preferences_pb") })
        // Zuletzt geübt: Box-Atmung (Prototyp-Daten der Tafeln).
        logDao = FakeLogbookDao().apply {
            rows += LogEntryEntity(id = 1, exerciseId = "box-4-4-4-4", exerciseName = "Box-Atmung", family = null, startedAtEpochMs = 1L, durationMs = 120_000L, roundsCompleted = 8)
        }
        // Aufräumen wie in AppContainer: Löschen nimmt Anpassung, Bestätigung und Markierung mit (SEC-PRIV-04).
        patterns = SavedPatternsRepository(
            FakeSavedPatternDao(),
            clearOverrides = settings::clearExerciseIntervals,
            clearPatternOverrides = settings::clearPatternIntervals,
            overrideMinutes = { id -> settings.exerciseIntervals(id).first()?.duration },
            forgetSafety = settings::forgetSafety,
            forgetMark = { id -> settings.setExerciseMarked(id, marked = false) },
        )
        logbook = LogbookRepository(logDao)
        dailyExercises = ExerciseRepository(patterns)
        engine = SessionEngine(
            clock = { scheduler.currentTime },
            dispatcher = StandardTestDispatcher(scheduler),
            log = log,
            foreground = FakeForeground(),
            gongTailMs = { 0L },
            epochMs = { scheduler.currentTime },
        )
        // Der Erststart (RN-32) hat seinen eigenen Fall; die übrigen Wege beginnen in einem Raum, der ihn hinter sich hat.
        runBlocking { settings.dismissWelcome() }
        raum = RaumViewModel(settings, logbook, patterns, ExerciseRepository(patterns), engine, notes, hourNow = { EVENING })
        ablauf = AblaufViewModel(engine, notes, settings, ExerciseRepository(patterns), nowMs = { scheduler.currentTime })
    }

    /**
     * Erststart (RN-32): ohne `welcome_dismissed` grüßt der Raum mit „Schön, dass du da bist.“, schlägt die Resonanz-Atmung mit
     * 3 min vor (wie die Willkommenskarte von 2.11, nicht gespeichert) und zeigt „Neu hier?“ – nie über dem Vollbild. „Verstanden“
     * schreibt den Schlüssel von 2.11; ein neuer Raum zeigt das Band nicht mehr. Die Frage nach der Benachrichtigung kommt nie im
     * Übergang zum Ende (kein Systemdialog über dem Nachspüren), sondern zurück im Raum als Zeile nach „Neu hier?“; erst
     * „Erlauben“ öffnet den Dialog des Systems, danach fragt die App nie wieder (DECISIONS 2026-11-25, UX-Prüfung 2026-12-02).
     */
    @Test
    fun `Erststart - Neu hier einmal, Verstanden speichert, Erlaubnis erst im Raum`() {
        settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "first.preferences_pb") })
        logDao.rows.clear()
        raum = RaumViewModel(settings, logbook, patterns, ExerciseRepository(patterns), engine, notes, hourNow = { EVENING })
        ablauf = newAblauf()
        show()
        rule.waitUntil(WAIT_MS) { raum.state.value.welcome && raum.state.value.suggestion?.overrides?.duration == 3 }
        idle()
        node(hasText(text(RaumR.string.raum_welcome_greeting)) and isHeading()).assertExists()
        node(hasText(text(RaumR.string.raum_welcome_title)) and isHeading()).performScrollTo().assertIsDisplayed()
        // Die kurze Dauer gilt nur für diesen Vorschlag; gespeichert wird keine Anpassung.
        assertNull(runBlocking { settings.exerciseIntervals("resonanz").first() })
        assertFalse(runBlocking { settings.notificationAsked.first() })
        // Ein Tipp auf die Form beginnt; unter dem Vollbild ist der Raum stumm, das Band also nicht da.
        node(hasContentDescription("Resonanz-Atmung beginnen, 3 Minuten", substring = true) and hasClickAction()).performClick()
        idle()
        assertStarted("resonanz")
        node(hasText(text(RaumR.string.raum_welcome_title))).assertDoesNotExist()
        // Ende nach dem Atmen: kein Systemdialog im Übergang zum Ende, nichts gemerkt.
        rule.runOnUiThread { engine.skipCountdown() }
        advance(RUN_MS)
        rule.runOnUiThread { engine.stop() }
        idle()
        assertEquals(Stage.ENDED, ablauf.state.value.stage)
        assertNull("kein Dialog über dem Ende", shadowOf(rule.activity).lastRequestedPermission)
        assertFalse(runBlocking { settings.notificationAsked.first() })
        node(hasText(text(AblaufR.string.ablauf_back_room)) and hasClickAction()).performClick()
        idle()
        // Zurück im Raum steht erst „Neu hier?“, die Zeile zur Benachrichtigung noch nicht (eins nach dem anderen).
        node(hasText(text(RaumR.string.raum_notify_text))).assertDoesNotExist()
        // „Verstanden“: gespeichert, das Band geht, der Gruß der Tageszeit kommt; ein neuer Raum zeigt es nicht mehr.
        node(hasText(text(RaumR.string.raum_welcome_ok)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { settings.welcomeDismissed.first() } }
        node(hasText(text(RaumR.string.raum_welcome_title))).assertDoesNotExist()
        node(hasText(text(RaumR.string.raum_greeting_evening)) and isHeading()).assertExists()
        // Jetzt die Zeile mit dem Satz, wozu; „Erlauben“ öffnet den Dialog des Systems, gemerkt wird „gefragt“, die Zeile geht.
        node(hasText(text(RaumR.string.raum_notify_text))).performScrollTo().assertIsDisplayed()
        assertNull(shadowOf(rule.activity).lastRequestedPermission)
        node(hasText(text(RaumR.string.raum_notify_allow)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { settings.notificationAsked.first() } }
        assertTrue(shadowOf(rule.activity).lastRequestedPermission.requestedPermissions.contains(Manifest.permission.POST_NOTIFICATIONS))
        node(hasText(text(RaumR.string.raum_notify_text))).assertDoesNotExist()
        val again = RaumViewModel(settings, logbook, patterns, ExerciseRepository(patterns), engine, notes, hourNow = { EVENING })
        rule.waitUntil(WAIT_MS) { again.state.value.suggestion != null }
        assertFalse(again.state.value.welcome)
    }

    /**
     * Hauptweg (K1, K2, „Zuletzt“): ein Tipp auf die Form beginnt, „Zuletzt“ ist ein Tipp, Wort → Band zwei Tipps; Zurück im
     * Countdown bricht ohne Eintrag ab. Dann der ganze Weg Raum → Countdown → Atmen → Nachspüren → Raum: genau ein Eintrag, das
     * Befinden daran, der Bildschirm bleibt am Ende höchstens 90 s wach.
     */
    @Test
    // S-56: der kritische Lauf auch auf API 28 (nur dieser Fall, nicht die ganze Klasse).
    @Config(sdk = [28, 35])
    fun `Hauptweg - ein Tipp beginnt, Raum - Countdown - Atmen - Nachspueren - Raum schreibt den Eintrag`() {
        show()
        weg("ein Tipp beginnt: Form, Zuletzt, Wort und Band") {
            // K1: ein Tipp auf die Form (Vorschlag am Abend) – der Countdown läuft, das Vollbild ist offen.
            node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
            idle()
            assertStarted("resonanz")
            node(hasText(text(AblaufR.string.ablauf_get_ready))).assertExists()
            // Zurück im Countdown bricht ab, ohne Eintrag.
            back()
            assertTrue(engine.state.value is EngineState.Idle)
            // „Zuletzt“: ein Tipp.
            startLast("Box-Atmung")
            idle()
            assertStarted("box-4-4-4-4")
            back()
            // K2: Wort → Band, zwei Tipps; das Wort steht am Lauf („Vorher: …“).
            chooseMood("angespannt")
            node(hasContentDescription("Doppel-Seufzer beginnen", substring = true)).performClick()
            idle()
            // Vor dem ersten Mal zeigt der Doppel-Seufzer erst einen Atemzug (Eigentümer 2026-12-09); „Überspringen“ beginnt.
            skipDemo()
            assertStarted("physiological-sigh")
            assertEquals(MoodBefore.TENSE, notes.moodBefore.value)
            back()
            assertEquals(0, log.entries.size)
        }
        weg("Raum, Countdown, Atmen, Nachspüren, Raum") {
            startLast("Box-Atmung")
            idle()
            val plan = (engine.state.value as EngineState.Preparing).plan
            val total = (plan.segments.single() as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }

            // Ende ohne Sprung (AT-07): Die Figur des Nachklangs ist die des Laufs – derselbe Knoten an derselben Stelle –, und sie
            // beginnt, wo der Lauf sie ließ (Box endet leer); vorher sprang sie auf voll und rutschte etwa 75 dp tiefer.
            fun figure() = rule.onAllNodes(hasTestTag(FLOW_FIGURE_TAG), useUnmergedTree = true).fetchSemanticsNodes().single()
            advance(COUNTDOWN_MS + total - END_STEP_MS)
            val running = figure()
            advance(END_STEP_MS - 1L)
            val lastLevel = levelAt(ablauf.anchor.value, ablauf.clock())
            advance(SLACK_MS)
            assertTrue(engine.state.value is EngineState.Finished)
            assertTrue("Nachklang", ablauf.state.value.afterglow)
            rule.mainClock.advanceTimeBy(AtemMotion.StageFade.toLong())
            idle()
            val afterglow = figure()
            assertEquals("dieselbe Figur", running.id, afterglow.id)
            assertEquals("an derselben Stelle", running.boundsInRoot, afterglow.boundsInRoot)
            assertEquals("vom letzten Füllstand aus", lastLevel, levelAt(ablauf.anchor.value, ablauf.clock()), LEVEL_SLACK)
            assertEquals(1, log.entries.size)
            assertEquals("box-4-4-4-4", log.entries.single().exerciseId)
            // Am Ende bleibt der Bildschirm noch wach (Nachklang, Nachspüren), aber nicht beliebig lange.
            assertTrue("am Ende wach", ablauf.state.value.endAwake)
            // Nachklang (ab Werk an wie 2.11): ein Tipp überspringt.
            node(hasContentDescription(text(AblaufR.string.ablauf_afterglow_skip)) and hasClickAction()).performClick()
            idle()
            // Nachspüren: Antwort am Eintrag, dann zurück in den Raum.
            node(hasText(text(DesignR.string.v3_feeling_calmer)) and hasClickAction()).performScrollTo().performClick()
            idle()
            advance(0L)
            assertEquals(Feeling.CALMER, log.answers[1L]?.feeling)
            assertTrue(ablauf.state.value.endAwake)
            rule.runOnUiThread { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(END_AWAKE_MS)) }
            idle()
            assertFalse("nach 90 s darf der Bildschirm ausgehen", ablauf.state.value.endAwake)
            node(hasText(text(AblaufR.string.ablauf_back_room)) and hasClickAction()).performClick()
            idle()
            assertTrue(engine.state.value is EngineState.Idle)
            assertEquals(1, log.entries.size)
        }
    }

    /**
     * Zurück-Kette als Tabelle (navigation §4, N2, Lese-Pfad 2026-12-04): je Ort und Herkunft führt Zurück dorthin, woher man kam –
     * Schicht zu, Mehr wieder offen (NF6), Countdown ohne Eintrag ab, Lauf minimiert, Tafel zur Liste mit Filter und Stelle, Lese-
     * Seiten Schritt für Schritt an die Lesestelle; in den Bereichen höchstens zwei Ebenen, jede Lese-Seite höchstens einmal im
     * Stapel. Jeder Weg beginnt im Raum; ein Fehlschlag nennt den Weg. Auf dem kleinen Telefon: Erst dort scrollt das Zonen-Blatt,
     * und seine Stelle lässt sich prüfen.
     */
    @Test
    @Config(qualifiers = TestMatrix.SMALL_QUALIFIERS)
    fun `Zurueck-Kette je Ort und Herkunft, Tiefe hoechstens zwei`() {
        show()
        weg("Raum: Schicht, Mehr, Lauf minimiert, Lasche") {
            // „Wie ist dir gerade?“ entfaltet: ✕ schließt die Schicht, der Raum bleibt. (Zurück und Wischen
            // schließt das M3-Blatt in seinem eigenen Fenster; das prüft Robolectric nicht.)
            chooseMood("erschöpft")
            val sentence = hasText(RaumContent.moodFor(MoodBefore.EXHAUSTED).sentence)
            node(sentence).assertExists()
            // Die Zeile einer Übung im Blatt: die Tafel; Zurück zeigt das Blatt wieder, das Wort bleibt gewählt (Befund 9).
            val option = raum.state.value.moodOptions.first()
            node(hasContentDescription("${option.name}, ", substring = true) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
            assertEquals(option.key, nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
            back()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(sentence).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(MoodBefore.EXHAUSTED, raum.state.value.mood)
            closeSheet()
            assertNull(raum.state.value.mood)
            // Mehr → Meins (Ebene 1, ein Tipp in Mehr) → Zurück: Mehr ist wieder offen (NF6).
            node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(RaumR.string.raum_more_mine))).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))
            node(hasContentDescription(text(MeinsR.string.meins_back_more)) and hasClickAction()).assertExists()
            assertTrue("Tiefe ≤ 2", depth() <= 2)
            back()
            node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
            closeSheet()
            assertEquals(0, depth())
            // Im Lauf minimiert Zurück zur Mini-Leiste; die Übung läuft weiter.
            startLast("Box-Atmung")
            idle()
            rule.runOnUiThread { engine.skipCountdown() }
            advance(1_000L)
            node(hasContentDescription(text(AblaufR.string.ablauf_pause_spoken))).assertExists()
            // Beim Atmen im Vollbild ist die Lage gesperrt (Drehen weckt nichts auf), minimiert wieder frei.
            assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED, rule.activity.requestedOrientation)
            back()
            assertTrue(engine.state.value is EngineState.Active)
            node(hasContentDescription(text(AblaufR.string.ablauf_pause_spoken))).assertDoesNotExist()
            assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, rule.activity.requestedOrientation)
            // „Was hier passiert“ unter der Lasche führt jetzt zur Tafel der laufenden Übung, nicht zum Vorschlag (Befund 8).
            openUnder()
            node(hasContentDescription(text(RaumR.string.raum_under_plate_spoken, "Resonanz-Atmung"))).assertDoesNotExist()
            node(hasContentDescription(text(RaumR.string.raum_under_plate_spoken, "Box-Atmung")) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
            assertEquals("box-4-4-4-4", nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
            back()
            // Das Blatt steht beim Rückweg wieder da (Befund 9); ✕ schließt es.
            rule.waitUntil(WAIT_MS) { raum.state.value.underOpen }
            closeSheet()
            node(hasContentDescription("Öffnen: Box-Atmung", substring = true)).performClick()
            idle()
            // „Beenden“ unter einer Minute (nach der Frage): kein Eintrag, zurück in den Raum.
            stopBreathing()
            assertEquals(0, log.entries.size)
        }
        weg("Alle Übungen: Mehr, Fuß von RN-2, Tafel mit Filter") {
            openAll()
            assertEquals(1, depth())
            back()
            node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
            closeSheet()
            // Fuß von „Wie ist dir gerade?“ (RN-2), auch noch ohne Wort.
            node(hasText(text(RaumR.string.raum_how_are_you)) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasText(text(RaumR.string.raum_all_exercises)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            back()
            assertEquals(0, depth())
            // K7: drei Tipps ab dem Raum bis zum Countdown.
            openAll()
            startFromList("Box-Atmung")
            rule.waitUntil(WAIT_MS) { engine.state.value is EngineState.Preparing }
            assertStarted("box-4-4-4-4")
            back()
            assertTrue(engine.state.value is EngineState.Idle)
            // „Bis 3 min“ im Blatt „Filtern und ordnen“ (zugeklappt über der Liste, Befund 15), dann die Tafel der Box-Atmung (Ebene 2)
            // und zurück.
            openFilters()
            node(hasText(text(UebungenR.string.uebungen_filter_short)) and hasClickAction()).performClick()
            idle()
            closeSheet()
            rule.onNode(hasScrollToNodeAction()).performScrollToNode(row("Box-Atmung"))
            node(row("Box-Atmung") and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            assertEquals(2, depth())
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText("Box-Atmung") and isHeading()).fetchSemanticsNodes().isNotEmpty() }
            // Der Knopf sagt, wohin Zurück führt (RN-47).
            node(hasContentDescription(text(TafelR.string.tafel_back_list)) and hasClickAction()).assertExists()
            back()
            node(row("Box-Atmung")).assertIsDisplayed()
            node(row("Resonanz-Atmung")).assertDoesNotExist()
            // „Filter zurücksetzen“ verschwindet mit dem Tipp: Der Fokus geht auf „Filter“ im Blatt, nicht ins Leere (A11Y-07).
            openFilters()
            val reset = hasText(text(UebungenR.string.uebungen_reset)) and hasClickAction()
            node(reset).performClick()
            idle()
            rule.waitUntil(WAIT_MS) {
                rule.onAllNodes(hasContentDescription(text(UebungenR.string.uebungen_filter)) and isHeading() and isFocused()).fetchSemanticsNodes().isNotEmpty()
            }
            node(reset).assertDoesNotExist()
        }
        weg("Anlass und Suche") {
            openAll()
            // Anlässe zugeklappt in der Werkzeugzeile (Entscheid 2026-12-05): Blatt öffnen, wählen, das Blatt schließt.
            node(hasText(text(UebungenR.string.uebungen_anlaesse)) and hasClickAction()).performClick()
            idle()
            node(hasText("Stress") and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText("Stress") and isHeading() and isFocused()).fetchSemanticsNodes().isNotEmpty() }
            node(row("Seufzer-Atmung")).assertExists()
            node(row("Resonanz-Atmung")).assertDoesNotExist()
            node(row("Doppel-Seufzer") and hasClickAction()).performClick()
            idle()
            assertEquals(2, depth())
            back()
            node(row("Seufzer-Atmung")).assertExists()
            node(row("Resonanz-Atmung")).assertDoesNotExist()
            // Sprung zur Familie: ganze Liste, der Kopf hat den Fokus.
            val more = hasText(text(UebungenR.string.uebungen_more_family, "Beruhigen")) and hasClickAction()
            rule.onNode(hasScrollToNodeAction()).performScrollToNode(more)
            node(more).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText("Beruhigen") and isHeading() and isFocused()).fetchSemanticsNodes().isNotEmpty() }
            node(row("Resonanz-Atmung")).assertExists()
            // Suche: Zurück erst Tastatur, dann Suche, dann Seite (Mehr ist wieder offen, NF6).
            rule.onNode(hasScrollToNodeAction()).performScrollToIndex(0)
            idle()
            // Die Pille heißt, was sie tut (RN-14 „Suchen: Name, Anlass oder Wort“); sichtbar bleibt der Platzhalter.
            node(hasSetTextAction() and hasText(text(UebungenR.string.uebungen_search_label))).assertExists()
            node(hasSetTextAction()).performTextInput("Wechsel")
            idle()
            node(row("Wechselatmung")).assertExists()
            node(hasText(text(UebungenR.string.uebungen_filter_row)) and hasClickAction()).assertDoesNotExist()
            back()
            node(row("Wechselatmung")).assertExists()
            back()
            node(hasText(text(UebungenR.string.uebungen_filter_row)) and hasClickAction()).assertExists()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            back()
            node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
        }
        weg("Tafel: Am Körper und Studienlage führen in Wissen") {
            openPlateFromRaum("Resonanz-Atmung")
            val body = hasText(text(TafelR.string.tafel_body, Atlas.zone(BodyRegion.CHEST_DIAPHRAGM).title)) and hasClickAction()
            openMoreOnPlate()
            node(body).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("KoerperRoute"))
            assertEquals(2, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_plate)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            back()
            // Aus „Alle Übungen“: Die Tafel liegt auf Ebene 2, der Körper kommt obenauf, Zurück zur Tafel.
            openAll()
            openRow("Resonanz-Atmung")
            openMoreOnPlate()
            node(body).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("KoerperRoute"))
            assertEquals(3, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_plate)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            // Studienlage → „Wie sicher ist das Wissen? ›“: Wissen über der Tafel.
            openKnowledgeFromEvidence()
            assertEquals(3, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_plate)) and hasClickAction()).assertExists()
            // „Alle Übungen ›“ ersetzt die Liste darunter: wieder Ebene 1.
            node(hasText(text(WissenR.string.wissen_all)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            assertEquals(1, depth())
        }
        weg("Wissen: Körper, Zonen-Blatt, Tafel und Lesestelle") {
            openWissen()
            node(hasContentDescription(text(WissenR.string.wissen_back_more)) and hasClickAction()).assertExists()
            assertEquals(1, depth())
            back()
            node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
            node(hasText(text(RaumR.string.raum_more_knowledge)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(WissenR.string.wissen_body)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("KoerperRoute"))
            assertEquals(2, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_wissen)) and hasClickAction()).assertExists()
            // Zone Bauch: Die Figur sagt die Wahl an, das Blatt zeigt die Vorsicht.
            node(hasText(Atlas.zone(BodyRegion.BELLY).title) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasContentDescription(text(WissenR.string.koerper_figure, "Bauch"))).assertExists()
            node(hasText(text(WissenR.string.koerper_detail)) and hasClickAction()).performScrollTo().performClick()
            idle()
            val caution = hasText(Atlas.zone(BodyRegion.BELLY).caution.orEmpty(), substring = true)
            node(caution).assertExists()
            // Die Zeile im Blatt (dieselbe steht auf der Seite darunter): Die Kurz-Tafel tritt an die Stelle des Zonen-Blatts; schließt
            // sie, steht das Zonen-Blatt wieder da (N2, Zurück bleibt an der Lesestelle).
            val sheetArea = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(caution)
            val fromSheet = hasContentDescription(text(WissenR.string.koerper_exercise_open, "Zwerchfellatmung")) and hasClickAction() and hasAnyAncestor(sheetArea)
            // Im Blatt ganz nach unten lesen (auf dem kleinen Telefon scrollt es).
            node(sheetArea).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, SHEET_SCROLL_PX) }
            idle()
            val sheetAt = sheetScroll(caution)
            assertTrue("im Zonen-Blatt weiter unten", sheetAt > 0f)
            node(fromSheet).performClick()
            idle()
            val full = hasText(text(TafelR.string.tafel_peek_full)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(full).fetchSemanticsNodes().isNotEmpty() }
            rule.onAllNodes(caution).assertCountEquals(0)
            closeSheet()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(caution).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(2, depth())
            assertEquals(sheetAt, sheetScroll(caution))
            // „Ganze Tafel ›“: die Tafel obenauf; Zurück zum Körper, das Zonen-Blatt steht wieder an derselben Stelle.
            node(fromSheet).performClick()
            idle()
            openFullPlate("Zwerchfellatmung")
            assertEquals(3, depth())
            node(hasContentDescription(text(TafelR.string.tafel_back_body)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("KoerperRoute"))
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(caution).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(sheetAt, sheetScroll(caution))
            node(fromSheet).performClick()
            idle()
            openFullPlate("Zwerchfellatmung")
            // Studienlage › „Wie sicher ist das Wissen? ›“: Wissen liegt schon darunter – zurück dorthin, kein zweites Wissen.
            openKnowledgeFromEvidence()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("WissenRoute"))
            assertEquals(1, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_more)) and hasClickAction()).assertExists()
            // „Alle Übungen ›“: die Liste (Ebene 1) an Stelle von Wissen; Zurück öffnet Mehr wieder.
            node(hasText(text(WissenR.string.wissen_all)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            assertEquals(1, depth())
            back()
            node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
        }
        weg("Yoga-Lehre: Kapitel Schritt für Schritt, Lesestelle") {
            openWissen()
            node(hasText(text(WissenR.string.wissen_yoga)) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { onLoreToc() }
            assertEquals(2, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_wissen)) and hasClickAction()).assertExists()
            val continueLink = hasText(text(WissenR.string.lehre_continue, text(WissenR.string.lehre_patterns))) and hasClickAction()
            node(continueLink).assertDoesNotExist()
            openChapter(text(WissenR.string.lehre_patterns))
            assertEquals(YogaLehre.PATTERNS, chapterOnTop())
            assertEquals(3, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_lore)) and hasClickAction()).assertExists()
            // Die letzte Karte mit einer ruhigen Übung aufklappen (ganz unten) und die Übung darin.
            val last = Atemlehre.patterns.last { pattern -> BuiltInExercises.all.any { it.id in pattern.exerciseIds && !it.caution } }
            val exercise = BuiltInExercises.all.first { it.id in last.exerciseIds && !it.caution }
            val expanded = hasStateDescription(text(DesignR.string.v3_expanded))
            val cardName = rule.onAllNodes(hasStateDescription(text(DesignR.string.v3_collapsed)) and hasClickAction()).fetchSemanticsNodes()
                .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() }
                .first { it == last.title || it.startsWith("${last.title},") }
            val card = hasContentDescription(cardName) and hasClickAction()
            node(card).performScrollTo().performClick()
            idle()
            node(card and expanded).assertExists()
            val practice = node(hasContentDescription(text(WissenR.string.koerper_exercise_open, exercise.name)) and hasClickAction())
            practice.performScrollTo()
            idle()
            val reading = lehreScroll()
            assertTrue("weit unten gelesen", reading > 0f)
            practice.performClick()
            idle()
            // Die Tafel nennt Yoga-Techniken ohne Klammer, so auch „Beginnen“ im Blatt.
            val begin = hasContentDescription("${tafelName(exercise)} beginnen", substring = true) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(begin).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(YogaLehre.PATTERNS, chapterOnTop())
            closeSheet()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(begin).fetchSemanticsNodes().isEmpty() }
            assertEquals(3, depth())
            assertEquals(reading, lehreScroll())
            // „Ganze Tafel ›“: die Tafel obenauf („Zurück zur Yoga-Lehre“); Zurück an dieselbe Stelle, die Karte noch offen.
            practice.performClick()
            idle()
            openFullPlate(tafelName(exercise))
            assertEquals(exercise.id, nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
            assertEquals(4, depth())
            node(hasContentDescription(text(TafelR.string.tafel_back_lore)) and hasClickAction()).assertExists()
            assertEachReadingOnce()
            back()
            assertEquals(YogaLehre.PATTERNS, chapterOnTop())
            assertEquals(reading, lehreScroll())
            node(card and expanded).assertExists()
            // Zurück Schritt für Schritt: Kapitel › Inhalt (mit „Weiterlesen“) › Wissen.
            back()
            assertTrue(onLoreToc())
            node(continueLink).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("WissenRoute"))
            assertEquals(1, depth())
            // „Weiterlesen: Die Muster ›“ in Wissen: Inhalt und Kapitel, das Kapitel an derselben Stelle, die Karte offen.
            node(continueLink).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { chapterOnTop() == YogaLehre.PATTERNS }
            assertEquals(3, depth())
            assertEquals(reading, lehreScroll())
            node(card and expanded).assertExists()
            // „Beginnen“ im Blatt: genau diese Übung; Abbrechen im Countdown führt ins Kapitel zurück, an dieselbe Stelle.
            practice.performClick()
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(begin).fetchSemanticsNodes().isNotEmpty() }
            node(begin).performScrollTo().performClick()
            idle()
            if (raum.state.value.demo != null) skipDemo()
            rule.waitUntil(WAIT_MS) { engine.state.value is EngineState.Preparing }
            assertStarted(exercise.id)
            back()
            assertTrue(engine.state.value is EngineState.Idle)
            assertEquals(YogaLehre.PATTERNS, chapterOnTop())
            node(begin).assertDoesNotExist()
            assertEquals(reading, lehreScroll())
            // „Nächstes Kapitel“: „Weitere Einflüsse“ tritt an die Stelle der Muster; Zurück führt zum Inhalt.
            openChapter(text(WissenR.string.lehre_influences))
            assertEquals(YogaLehre.INFLUENCES, chapterOnTop())
            assertEquals(3, depth())
            back()
            assertTrue(onLoreToc())
            assertEquals(2, depth())
        }
        weg("Yoga-Lehre aus der Tafel") {
            openAll()
            openRow(BuiltInExercises.all.first { it.id == "nadi-shodhana" }.name)
            val more = hasText(text(TafelR.string.tafel_lore_more)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(more).fetchSemanticsNodes().isNotEmpty() }
            node(more).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { chapterOnTop() == YogaLehre.PATTERNS }
            assertEquals("Alle Übungen › Tafel › Inhalt › Kapitel", 4, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_lore)) and hasClickAction()).assertExists()
            val pattern = Atemlehre.pattern(TechniqueContent.loreFor("nadi-shodhana")!!.patternId)!!
            val card = hasContentDescription(pattern.title, substring = true) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(card and hasStateDescription(text(DesignR.string.v3_expanded))).fetchSemanticsNodes().isNotEmpty() }
            // Eine Übung der Karte: Kurz-Tafel, „Ganze Tafel ›“ obenauf, Zurück zur Yoga-Lehre.
            val first = pattern.exerciseIds.first { it != ExerciseIds.DAILY && it != "nadi-shodhana" }
            val firstName = BuiltInExercises.all.first { it.id == first }.name
            rule.onAllNodes(hasContentDescription(text(WissenR.string.koerper_exercise_open, firstName)) and hasClickAction()).onFirst().performScrollTo().performClick()
            idle()
            openFullPlate(firstName)
            assertEquals(first, nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
            assertEquals(5, depth())
            node(hasContentDescription(text(TafelR.string.tafel_back_lore)) and hasClickAction()).assertExists()
            assertEachReadingOnce()
            back()
            assertEquals(YogaLehre.PATTERNS, chapterOnTop())
            back()
            assertTrue(onLoreToc())
            node(hasContentDescription(text(WissenR.string.wissen_back_plate)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            back()
        }
        weg("Yoga-Lehre: Verweis auf eine Seite darunter") {
            // (d) Die Tafel unter der Lehre bleibt liegen; die neue kommt obenauf.
            openAll()
            val nadi = BuiltInExercises.all.first { it.id == "nadi-shodhana" }
            openRow(nadi.name)
            val more = hasText(text(TafelR.string.tafel_lore_more)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(more).fetchSemanticsNodes().isNotEmpty() }
            node(more).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { chapterOnTop() == YogaLehre.PATTERNS }
            assertEquals("Alle Übungen › Tafel › Inhalt › Kapitel", 4, depth())
            val self = hasContentDescription(text(WissenR.string.koerper_exercise_open, nadi.name)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(self).fetchSemanticsNodes().isNotEmpty() }
            rule.onAllNodes(self).onFirst().performScrollTo().performClick()
            idle()
            openFullPlate(nadi.name)
            assertEquals("die Tafel obenauf, die Lehre bleibt", 5, depth())
            node(hasContentDescription(text(TafelR.string.tafel_back_lore)) and hasClickAction()).assertExists()
            back()
            assertEquals(YogaLehre.PATTERNS, chapterOnTop())
            back()
            assertTrue(onLoreToc())
            back()
            assertEquals(nadi.id, nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
            back()
            back()

            // (a) Der Körper unter der Lehre bleibt liegen; der gefragte (Energetik) kommt obenauf.
            openWissen()
            node(hasText(text(WissenR.string.wissen_body)) and hasClickAction()).performClick()
            idle()
            rule.onAllNodes(hasText(text(WissenR.string.koerper_energetics)) and hasClickAction()).onFirst().performClick()
            idle()
            node(hasText(text(WissenR.string.energetik_more), substring = true) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { onLoreToc() }
            openChapter(text(WissenR.string.lehre_techniques))
            assertEquals(YogaLehre.TECHNIQUES, chapterOnTop())
            assertEquals("Wissen › Körper › Inhalt › Kapitel", 4, depth())
            node(hasText(text(WissenR.string.lehre_body)) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("KoerperRoute") }
            assertEquals("der Körper obenauf, die Lehre bleibt darunter", 5, depth())
            assertEquals(BodyLayer.ENERGETICS.name, nav.currentBackStackEntry?.toRoute<KoerperRoute>()?.layer)
            node(hasContentDescription(text(WissenR.string.wissen_back_lore)) and hasClickAction()).assertExists()
            // Von hier „Mehr in der Yoga-Lehre ›“: zurück zum offenen Kapitel, der obere Körper geht.
            node(hasText(text(WissenR.string.energetik_more), substring = true) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertEquals(YogaLehre.TECHNIQUES, chapterOnTop())
            assertEquals(4, depth())
            // Zurück Schritt für Schritt: Kapitel › Inhalt › Körper › Wissen.
            back()
            assertTrue(onLoreToc())
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("KoerperRoute"))
            assertEquals(2, depth())
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("WissenRoute"))
        }
        weg("Begriffe: aus dem Begriff-Blatt, Im Körper zeigen") {
            openPlateFromRaum("Resonanz-Atmung")
            val pill = hasContentDescription(text(TafelR.string.tafel_term_open, "HRV")) and hasClickAction()
            openMoreOnPlate()
            node(pill).performScrollTo().performClick()
            idle()
            node(hasText(text(TafelR.string.tafel_terms_all)) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("BegriffeRoute") }
            assertEquals(2, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_plate)) and hasClickAction()).assertExists()
            val hrv = Glossary.bodyTerms.first { it.name.startsWith("HRV") }
            val open = hasStateDescription(text(DesignR.string.v3_expanded))
            val hrvRow = hasContentDescription(hrv.name) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hrvRow and open and isFocused()).fetchSemanticsNodes().isNotEmpty() }
            node(hasText(hrv.definition)).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            back()

            // Aus Wissen: Begriffe auf Ebene 2, „Im Körper zeigen ›“ tritt an ihre Stelle.
            openWissen()
            node(hasText(text(WissenR.string.wissen_terms)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("BegriffeRoute"))
            assertEquals(2, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_wissen)) and hasClickAction()).assertExists()
            node(hrvRow and open).assertDoesNotExist()
            val nadis = Glossary.yogaTerms.first { it.name.startsWith("*iḍā*") }
            val nadiRow = hasContentDescription(nadis.name.withoutMarks().splitAtDots().joinToString(", ")) and hasClickAction()
            node(nadiRow).performScrollTo().performClick()
            idle()
            node(nadiRow and open).assertExists()
            val show = text(WissenR.string.begriffe_body_spoken, text(WissenR.string.koerper_energetics))
            node(hasContentDescription(show) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("KoerperRoute") }
            assertEquals(BodyLayer.ENERGETICS.name, nav.currentBackStackEntry?.toRoute<KoerperRoute>()?.layer)
            assertEquals(3, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_terms)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("BegriffeRoute"))
            node(nadiRow and open).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("WissenRoute"))
            assertEquals(1, depth())
        }
        weg("Einstellungen aus Mehr") {
            openEinstellungen()
            node(hasContentDescription(text(EinstellungenR.string.einst_back_more)) and hasClickAction()).assertExists()
            assertEquals(1, depth())
            // Unterseite „Beim Atmen“ (Entscheid 2026-12-05: Rest auf Unterseiten): Ebene 2, Zurück in die Einstellungen.
            node(hasText(text(EinstellungenR.string.einst_part_breath)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenTeilRoute"))
            assertEquals(2, depth())
            node(hasText(text(EinstellungenR.string.einst_dark)) and hasClickAction()).assertExists()
            node(hasContentDescription(text(EinstellungenR.string.einst_part_back)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
            // Zurück öffnet Mehr wieder (NF6).
            back()
            node(hasText(text(RaumR.string.raum_more_settings)) and hasClickAction()).assertExists()
        }
        weg("Stimmen aus Einstellungen und aus der Stille") {
            openEinstellungen()
            node(hasText(text(EinstellungenR.string.einst_voices)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
            assertEquals(2, depth())
            node(hasContentDescription(text(EinstellungenR.string.stimmen_back_settings)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
            back()
            closeSheet()
            // Aus „Klang & Stimme“ der Stille: Zurück heißt „Zurück zu Klang und Stimme“ und öffnet das Blatt wieder.
            openStille()
            node(hasContentDescription(text(AblaufR.string.stille_sound_spoken, ""), substring = true) and hasClickAction()).performClick()
            idle()
            node(hasContentDescription(text(AblaufR.string.stille_voice_get), substring = true) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
            node(hasContentDescription(text(EinstellungenR.string.stimmen_back_stille)) and hasClickAction()).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("StilleRoute"))
            node(hasText(text(AblaufR.string.stille_sound)) and isHeading()).assertExists()
        }
        weg("Sicherung und Über") {
            openMeins()
            node(hasText(text(MeinsR.string.meins_backup)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("SicherungRoute"))
            assertEquals(2, depth())
            node(hasText(text(EinstellungenR.string.sicherung_export)) and hasClickAction()).assertExists()
            node(hasContentDescription(text(EinstellungenR.string.sicherung_back_mine)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))
            // Logbuch › Leeren › „Vorher als Datei sichern ›“: die Sicherung obenauf, Zurück zum Logbuch, nichts geleert.
            node(hasText(text(MeinsR.string.meins_log_all)) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasText(text(MeinsR.string.logbuch_clear)) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasText(text(MeinsR.string.logbuch_clear_backup)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("SicherungRoute"))
            assertEquals(3, depth())
            node(hasContentDescription(text(EinstellungenR.string.sicherung_back_log)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("LogbuchRoute"))
            assertEquals(1, logDao.rows.size)
            back()
            back()
            assertEquals(0, depth())
            closeSheet()
            // Mehr › Über (Ebene 1): Zurück öffnet Mehr wieder (NF6).
            node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(RaumR.string.raum_more_about)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UeberRoute"))
            assertEquals(1, depth())
            node(hasContentDescription(text(EinstellungenR.string.ueber_back_more)) and hasClickAction()).performClick()
            idle()
            assertEquals(0, depth())
            node(hasText(text(RaumR.string.raum_more_mine)) and hasClickAction()).assertExists()
            closeSheet()
            // Einstellungen › Über › Begriffe: Begriffe obenauf, Zurück zu Über, dann zu Einstellungen.
            openEinstellungen()
            node(hasText(text(EinstellungenR.string.einst_about)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UeberRoute"))
            assertEquals(2, depth())
            node(hasText(text(EinstellungenR.string.ueber_terms)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("BegriffeRoute"))
            assertEquals(3, depth())
            node(hasContentDescription(text(WissenR.string.wissen_back_about)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UeberRoute"))
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
        }
    }

    /**
     * Laufendes wird nie ohne Frage ersetzt (RN-22 #konflikt, RN-25 #konflikt): Läuft eine Übung minimiert, fragt Beginnen aus
     * dem Raum, aus „Alle Übungen“ und aus „Stille einrichten“ erst nach – „Abbrechen“ lässt sie laufen, „Weiter mit …“ öffnet
     * sie, „… beginnen“ ersetzt sie nach der Logbuch-Regel. „In die Stille“ per Knopf: in den ersten 10 s führt „Zurück zum
     * Atmen“ an dieselbe Stelle, danach kommt das Atmen ab 1 min einmal ins Logbuch (Entscheidung 2026-12-02).
     */
    @Test
    fun `Laufendes wird nie ohne Frage ersetzt`() {
        runBlocking {
            settings.setMeditationConfig(MeditationConfig(minutes = STILLE_MIN, gongEveryMin = 10))
            settings.setGongIntervalMin(10)
        }
        show()
        weg("aus dem Raum, In die Stille per Knopf") {
            node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
            idle()
            rule.runOnUiThread { engine.skipCountdown() }
            advance(RUN_MS)
            back()
            // Zuletzt (Box-Atmung) fragt; Abbrechen lässt die Resonanz-Atmung laufen.
            startLast("Box-Atmung")
            idle()
            node(hasText(text(RaumR.string.raum_conflict_title, "Resonanz-Atmung"))).assertExists()
            node(hasText(text(RaumR.string.raum_conflict_cancel)) and hasClickAction()).performClick()
            idle()
            assertEquals("resonanz", ((engine.state.value as EngineState.Active).current as Segment.Breath).exerciseId)
            // „Weiter mit …“ öffnet das Vollbild; dort „In die Stille“ als Kachel.
            startLast("Box-Atmung")
            idle()
            node(hasText(text(RaumR.string.raum_conflict_continue, "Resonanz-Atmung")) and hasClickAction()).performClick()
            idle()
            node(hasContentDescription(text(AblaufR.string.ablauf_to_silence)) and hasClickAction()).performClick()
            idle()
            assertTrue((engine.state.value as EngineState.Active).current is Segment.Silence)
            val breathMs = engine.state.value.let { (it as EngineState.Active).activeMs }
            node(hasText(text(AblaufR.string.ablauf_undo_silence)) and hasClickAction()).assertIsDisplayed().performClick()
            idle()
            assertTrue((engine.state.value as EngineState.Active).current is Segment.Breath)
            assertEquals(breathMs, (engine.state.value as EngineState.Active).activeMs)
            node(hasContentDescription(text(AblaufR.string.ablauf_to_silence)) and hasClickAction()).performClick()
            idle()
            assertTrue(log.entries.isEmpty())
            advance(UNDO_WINDOW_MS)
            node(hasText(text(AblaufR.string.ablauf_undo_silence))).assertDoesNotExist()
            assertEquals(1, log.entries.size)
            // Aus der Stille: Box-Atmung beginnen ersetzt sie.
            back()
            startLast("Box-Atmung")
            idle()
            node(hasText(text(RaumR.string.raum_conflict_start, "Box-Atmung")) and hasClickAction()).performClick()
            idle()
            assertStarted("box-4-4-4-4")
        }
        weg("aus Alle Übungen, Zurück in den Raum am Ende") {
            node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
            idle()
            rule.runOnUiThread { engine.skipCountdown() }
            advance(RUN_MS)
            back()
            openAll()
            startFromList("Box-Atmung")
            rule.waitUntil(WAIT_MS) { raum.state.value.conflict != null }
            node(hasText(text(RaumR.string.raum_conflict_start, "Box-Atmung")) and hasClickAction()).performClick()
            idle()
            assertStarted("box-4-4-4-4")
            val plan = (engine.state.value as EngineState.Preparing).plan
            val total = (plan.segments.single() as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }
            advance(COUNTDOWN_MS + total + SLACK_MS)
            assertTrue(engine.state.value is EngineState.Finished)
            node(hasContentDescription(text(AblaufR.string.ablauf_afterglow_skip)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(AblaufR.string.ablauf_back_room)) and hasClickAction()).performClick()
            idle()
            assertEquals(0, depth())
            node(hasText(text(RaumR.string.raum_more_mine))).assertDoesNotExist()
        }
        weg("aus Stille einrichten") {
            breatheBriefly()
            back()
            openStille()
            begin(text(AblaufR.string.stille_begin, STILLE_MIN))
            node(hasText(text(RaumR.string.raum_conflict_title, "Resonanz-Atmung"))).assertExists()
            node(hasText(text(RaumR.string.raum_conflict_cancel)) and hasClickAction()).performClick()
            idle()
            assertEquals("resonanz", ((engine.state.value as EngineState.Active).current as Segment.Breath).exerciseId)
        }
    }

    /**
     * Prozesstod (E-9, Entscheidung 2026-12-02): Hinterließ er einen Zwischenstand, öffnet die App mit dem Lauf pausiert im
     * Vollbild – an derselben Stelle, mit dem Satz, warum; der Dienst beginnt erst mit „Weiter“, das dort weiteratmet.
     */
    @Test
    fun `Prozesstod - Lauf pausiert wieder angeboten, Weiter atmet dort weiter`() {
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val plan = SessionPlanFactory.breath(box, null, CueSettings(), false, MeditationConfig())
        val point = ResumePoint(plan, segment = 0, phaseIndex = 5, phaseElapsedMs = 1_000L, segmentElapsedMs = 21_000L, activeMs = 21_000L, unloggedMs = 0L, silenceMs = 0L, speechIndex = 0, startedAtEpochMs = 0L)
        val checkpoint = FakeCheckpoint().apply { saved = Checkpoint(0L, emptyList(), point) }
        val foreground = FakeForeground()
        engine = SessionEngine({ scheduler.currentTime }, StandardTestDispatcher(scheduler), log, foreground, { 0L }, { scheduler.currentTime }, checkpoint)
        raum = RaumViewModel(settings, logbook, patterns, ExerciseRepository(patterns), engine, notes, hourNow = { EVENING })
        ablauf = newAblauf()
        show()
        val offered = engine.state.value as EngineState.Active
        assertTrue(offered.paused && offered.interrupted)
        assertEquals(5, offered.phaseIndex)
        node(hasText(text(AblaufR.string.ablauf_interrupted))).assertExists()
        assertTrue(foreground.calls.isEmpty())
        node(hasContentDescription(text(AblaufR.string.ablauf_resume_spoken)) and hasClickAction()).performClick()
        idle()
        assertFalse((engine.state.value as EngineState.Active).paused)
        assertFalse(ablauf.state.value.interrupted)
        assertEquals(listOf("hold"), foreground.calls)
    }

    /**
     * Sicherheitsfrage vor jeder intensiven Übung (MUSTER-06, RN-17) als Tabelle über die Startpunkte: ▶ in der Liste, „Beginnen“
     * auf der Tafel (über ihr), „Beginnen“ im Blatt „Anpassen“, eine eingebaute Übung, die erst die Anpassung intensiv macht
     * (SI-06), ein eigenes Muster, das beim Bearbeiten intensiv wird, „Zuletzt geübt“ im Raum und als Form nach Shortcut oder
     * Erinnerung. „Abbrechen“ beginnt nichts, „Verstanden, starten“ beginnt.
     * Ab Werk fragt die App vor jedem Start (`show_safety_warning` an), eine Bestätigung gilt erst, wenn man den Hinweis abschaltet.
     */
    @Test
    fun `Sicherheitsfrage vor jeder intensiven Uebung, von jedem Startpunkt`() {
        show()
        weg("▶ in Alle Übungen") {
            openAll()
            startFromList("Wim Hof")
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
            node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
            idle()
            assertTrue(engine.state.value is EngineState.Idle)
        }
        weg("Tafel, Siehe auch als Kurz-Tafel") {
            openAll()
            openRow("Wim Hof")
            assertEquals(2, depth())
            node(hasText(text(TafelR.string.tafel_intense_title))).assertExists()
            node(hasContentDescription("Wim Hof beginnen", substring = true) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
            node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
            idle()
            assertTrue(engine.state.value is EngineState.Idle)
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            back()
            openRow("Box-Atmung")
            val related = hasContentDescription(text(TafelR.string.tafel_see_also_exercise_spoken, "Resonanz-Atmung")) and hasClickAction()
            openMoreOnPlate()
            node(related).performScrollTo().performClick()
            idle()
            val full = hasContentDescription(text(TafelR.string.tafel_peek_full_spoken, "Resonanz-Atmung")) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(full).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(2, depth())
            assertEquals("box-4-4-4-4", nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
            node(full).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId == "resonanz" }
            assertEquals(2, depth())
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText("Resonanz-Atmung") and isHeading()).fetchSemanticsNodes().isNotEmpty() }
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
        }
        weg("Blatt Anpassen") {
            rule.runOnUiThread { nav.navigate(TafelRoute("wim-hof", adjust = true)) }
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(TafelR.string.tafel_adjust_subtitle, "Wim Hof"))).fetchSemanticsNodes().isNotEmpty() }
            // „Beginnen“ steht fest im Fuß des Blatts (`AtemSheet.footer`), ohne Scrollen.
            rule.onAllNodes(hasContentDescription("Wim Hof beginnen", substring = true) and hasClickAction()).onLast().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
            assertTrue(engine.state.value is EngineState.Idle)
            node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
            idle()
            assertTrue(engine.state.value is EngineState.Idle)
        }
        weg("Box, angepasst auf 20 s Halten") {
            // SI-06: Die Anpassung macht die Box intensiv – dieselbe Regel wie im Editor, dieselbe Frage samt Grund; die Stepper-Grenze bleibt.
            runBlocking { settings.setExerciseIntervals("box-4-4-4-4", IntervalOverrides(hold = AdjustLimits.HOLD_S.last)) }
            openAll()
            startFromList("Box-Atmung")
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
            assertTrue(raum.state.value.safety!!.cautions.any { IntensityReason.LONG_HOLD_FULL.text in it })
            node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
            idle()
            assertTrue(engine.state.value is EngineState.Idle)
            runBlocking { settings.clearExerciseIntervals("box-4-4-4-4") }
        }
        weg("eigenes Muster wird intensiv") {
            val wave = runBlocking { patterns.saveCustom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))), 10, "Abendwelle") }
            openAll()
            openRow("Abendwelle")
            node(hasContentDescription(text(TafelR.string.tafel_edit, "Abendwelle")) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasContentDescription(text(EditorR.string.editor_add_hold_spoken)) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            node(hasContentDescription(text(EditorR.string.editor_add_hold_spoken)) and hasClickAction()).performScrollTo().performClick()
            idle()
            repeat(INTENSE_STEPS) { stepSeconds(more = true) }
            node(hasText(text(EditorR.string.editor_intense_title))).assertExists()
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.single().canRestore }
            assertEquals(wave.version, runBlocking { patterns.patterns.first() }.single().previous)
            val restore = hasText(text(TafelR.string.tafel_restore)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(restore).fetchSemanticsNodes().isNotEmpty() }
            // Intensiv: „Beginnen“ im Editor fragt erst nach.
            node(hasContentDescription(text(TafelR.string.tafel_edit, "Abendwelle")) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasContentDescription(text(EditorR.string.editor_start), substring = true) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            node(hasContentDescription(text(EditorR.string.editor_start), substring = true) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
            assertTrue(engine.state.value is EngineState.Idle)
            node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
            idle()
            // Ein Muster, das es nicht gibt: Der Editor geht zurück zur Tafel, statt leer dazustehen.
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
            rule.runOnUiThread { nav.navigate(EditorRoute(patternId = MISSING_ID)) }
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
        }
        weg("Zuletzt geübt, Shortcut und Erinnerung") {
            // Zuletzt geübt: Wim Hof (der neueste Eintrag).
            runBlocking { logbook.append(SessionLogEntry(exerciseId = "wim-hof", exerciseName = "Wim Hof", family = null, startedAtEpochMs = 2L, durationMs = 120_000L, roundsCompleted = 3)) }
            rule.waitUntil(WAIT_MS) { raum.state.value.last?.key == "wim-hof" }
            startLast("Wim Hof")
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            assertTrue(engine.state.value is EngineState.Idle)
            node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
            idle()
            // Shortcut „Zuletzt geübt“ und Erinnerung: Wim Hof steht als Form; ein Tipp fragt ebenso, „Verstanden, starten“ beginnt.
            rule.runOnUiThread { raum.openedForLast() }
            awaitMain { raum.state.value.suggestion?.key == "wim-hof" }
            rule.onAllNodes(hasContentDescription("Wim Hof beginnen", substring = true) and hasClickAction()).onFirst().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            assertTrue(engine.state.value is EngineState.Idle)
            node(hasText(text(RaumR.string.raum_safety_confirm)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { engine.state.value is EngineState.Preparing }
            assertStarted("wim-hof")
        }
    }

    /**
     * Einführung „Erst zeigen“ (Eigentümer 2026-12-09): Vor dem ersten Mal (kein Eintrag im Logbuch) zeigt eine schwierige Übung erst
     * einen Atemzug, von jedem Startpunkt; „Überspringen“ beginnt, ✕ und Zurück beginnen nichts, nichts davon schreibt ins Logbuch.
     * Steht die Übung im Logbuch, beginnt sie sofort – „Erst zeigen“ auf der Tafel zeigt die Einführung trotzdem. Bei einer
     * intensiven Übung kommt die Sicherheitsfrage davor, „Mitatmen“ fragt nichts mehr. Ein Blatt (eigenes Fenster) wartet, solange sie steht.
     */
    @Test
    fun `Erst zeigen - vor dem ersten Mal von selbst, auf der Tafel jederzeit, nie ein Eintrag`() {
        show()
        val skip = hasText(text(AblaufR.string.einf_skip)) and hasClickAction()
        weg("erstes Mal aus Alle Übungen, Überspringen beginnt") {
            openAll()
            startFromList("Doppel-Seufzer (Physiological Sigh)")
            rule.waitUntil(WAIT_MS) { raum.state.value.demo != null }
            assertTrue(engine.state.value is EngineState.Idle)
            node(skip).performClick()
            idle()
            assertStarted("physiological-sigh")
            assertEquals(null, raum.state.value.demo)
        }
        weg("Zurück schließt, nichts beginnt, kein Eintrag") {
            openAll()
            startFromList("Doppel-Seufzer (Physiological Sigh)")
            rule.waitUntil(WAIT_MS) { raum.state.value.demo != null }
            back()
            assertEquals(null, raum.state.value.demo)
            assertTrue(engine.state.value is EngineState.Idle)
            assertTrue(logDao.rows.none { it.exerciseId == "physiological-sigh" })
        }
        weg("schon geübt: sofort, die Tafel zeigt sie trotzdem") {
            runBlocking { logbook.append(SessionLogEntry(exerciseId = "physiological-sigh", exerciseName = "Doppel-Seufzer (Physiological Sigh)", family = null, startedAtEpochMs = 3L, durationMs = 60_000L, roundsCompleted = 3)) }
            idle()
            openAll()
            startFromList("Doppel-Seufzer (Physiological Sigh)")
            assertStarted("physiological-sigh")
            assertEquals(null, raum.state.value.demo)
            rule.runOnUiThread { engine.discard() }
            idle()
            openRow("Doppel-Seufzer (Physiological Sigh)")
            val demo = hasContentDescription(text(TafelR.string.tafel_demo_spoken, "Doppel-Seufzer (Physiological Sigh)")) and hasClickAction()
            node(demo).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.demo != null }
            node(hasContentDescription(text(AblaufR.string.einf_close)) and hasClickAction()).performClick()
            idle()
            assertEquals(null, raum.state.value.demo)
            assertTrue(engine.state.value is EngineState.Idle)
            assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        }
        weg("intensiv: erst die Sicherheitsfrage, dann die Einführung, Mitatmen fragt nicht mehr") {
            openAll()
            openRow("Feueratmung (Kapalabhati)")
            val demo = hasContentDescription(text(TafelR.string.tafel_demo_spoken, "Feueratmung (Kapalabhati)")) and hasClickAction()
            node(demo).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            assertEquals(null, raum.state.value.demo)
            // Die Uhr der Einführung läuft wie die Figur im Takt der Bilder: Test-Uhr von Hand, sonst hält der Test sie an.
            rule.mainClock.autoAdvance = false
            node(hasText(text(RaumR.string.raum_safety_confirm)) and hasClickAction()).performClick()
            repeat(DEMO_FRAMES) {
                rule.mainClock.advanceTimeByFrame()
                rule.waitForIdle()
            }
            assertTrue("Einführung nach der Sicherheitsfrage", raum.state.value.demo != null)
            assertTrue(engine.state.value is EngineState.Idle)
            // Nach dem vorgemachten Atemzug: „Mitatmen“ beginnt, ohne noch einmal zu fragen.
            rule.mainClock.advanceTimeBy(raum.state.value.demo!!.demo.totalMillis + DEMO_PAST_END_MS)
            rule.mainClock.autoAdvance = true
            idle()
            node(hasText(text(AblaufR.string.einf_breathe)) and hasClickAction()).performClick()
            idle()
            assertEquals(null, raum.state.value.safety)
            assertStarted("feueratmung")
        }
        weg("aus dem Zonen-Blatt: das Blatt bleibt weg, solange die Einführung steht") {
            // Das Zonen-Blatt ist ein eigenes Fenster; käme es nach der Kurz-Tafel wieder, läge es über der Einführung.
            openWissen()
            node(hasText(text(WissenR.string.wissen_body)) and hasClickAction()).performClick()
            idle()
            node(hasText(Atlas.zone(BodyRegion.BELLY).title) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasText(text(WissenR.string.koerper_detail)) and hasClickAction()).performScrollTo().performClick()
            idle()
            val caution = hasText(Atlas.zone(BodyRegion.BELLY).caution.orEmpty(), substring = true)
            val sheetArea = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(caution)
            node(hasContentDescription("Feueratmung", substring = true) and hasClickAction() and hasAnyAncestor(sheetArea)).performScrollTo().performClick()
            idle()
            val begin = hasContentDescription("beginnen", substring = true) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(begin).fetchSemanticsNodes().isNotEmpty() }
            rule.onAllNodes(begin).onLast().performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
            rule.mainClock.autoAdvance = false
            node(hasText(text(RaumR.string.raum_safety_confirm)) and hasClickAction()).performClick()
            repeat(SHEET_BACK_FRAMES) {
                rule.mainClock.advanceTimeByFrame()
                rule.waitForIdle()
            }
            assertTrue(raum.state.value.demo != null)
            rule.onAllNodes(caution).assertCountEquals(0)
            // ✕: Die Einführung geht, das Zonen-Blatt kommt an seiner Stelle wieder.
            node(hasContentDescription(text(AblaufR.string.einf_close)) and hasClickAction()).performClick()
            rule.mainClock.autoAdvance = true
            idle()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(caution).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(engine.state.value is EngineState.Idle)
        }
        assertTrue("die Einführung schreibt nie ins Logbuch", log.entries.none { it.exerciseId == "physiological-sigh" || it.exerciseId == "feueratmung" })
    }

    @Test
    fun `Zustand uebersteht Neuerstellen`() {
        val restore = StateRestorationTester(rule)
        restore.setContent { App() }
        node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
        idle()
        restore.emulateSavedInstanceStateRestore()
        idle()
        node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
        // „Alle Übungen“ mit Filter: Seite und Filter bleiben.
        node(hasText(text(RaumR.string.raum_more_all)) and hasClickAction()).performClick()
        idle()
        openFilters()
        node(hasText(text(UebungenR.string.uebungen_filter_short)) and hasClickAction()).performClick()
        idle()
        closeSheet()
        restore.emulateSavedInstanceStateRestore()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
        node(row("Resonanz-Atmung")).assertDoesNotExist()
        node(row("Doppel-Seufzer")).assertExists()
        // Der Suchtext übersteht das Neuerstellen und wird nie gespeichert (SEC-PRIV-06).
        node(hasSetTextAction()).performTextInput("Wechsel")
        idle()
        restore.emulateSavedInstanceStateRestore()
        idle()
        node(hasSetTextAction() and hasText("Wechsel")).assertExists()
        node(row("Wechselatmung")).assertExists()
        val stored = File(folder.root, "settings.preferences_pb")
        assertFalse(stored.exists() && String(stored.readBytes(), Charsets.ISO_8859_1).contains("Wechsel"))
    }

    /**
     * Ein Entwurf geht nie still verloren (F-01, RN-51, RN-52): Zurück fragt nur bei einem geänderten Entwurf, drei Wege im Dialog;
     * endet die Activity mit ihm, fragt die nächste Oberfläche; nach einem Probelauf wartet er auf die Nachfrage, „Verwerfen“
     * bleibt verworfen; über Wissen und „Alle Übungen ›“ kommt die Nachfrage, „Speichern“ legt genau ihn an. Je Weg beginnt die
     * Musterliste leer.
     */
    @Test
    fun `Entwurf geht nie still verloren`() {
        show()
        weg("Activity endet mit dem Entwurf") {
            openMeins()
            // RN-52: Schließen des Blatts „Startpunkt“ legt nichts an.
            node(hasContentDescription(text(MeinsR.string.meins_new)) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasText(text(EditorR.string.editor_start_now, text(EditorR.string.editor_start_now_none)))).assertExists()
            closeSheet()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("MeinsRoute") }
            assertTrue(runBlocking { patterns.patterns.first() }.isEmpty())
            // Endet die Activity mit einem geänderten Entwurf (MainActivity: `finished()`), fragt die nächste Oberfläche im Raum;
            // „Weiter bearbeiten“ öffnet ihn unverändert wieder im Editor.
            openNewPattern()
            stepSeconds(more = true)
            val name = rule.runOnIdle { drafts.unsaved(nav.currentBackStackEntry!!.id)!!.draft() }
            rule.runOnUiThread {
                drafts.finished()
                nav.popBackStack(RaumRoute, inclusive = false)
            }
            idle()
            node(hasText(text(EditorR.string.editor_leave_title))).assertExists()
            node(hasText(text(EditorR.string.editor_leave_continue)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("EditorRoute") }
            node(nameTitle(name.name)).assertExists()
            assertTrue(drafts.orphans.value.isEmpty())
            assertTrue(runBlocking { patterns.patterns.first() }.isEmpty())
            // Zurück fragt weiter; „Speichern“ legt genau diesen Entwurf an.
            back()
            node(hasText(text(EditorR.string.editor_leave_save)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.size == 1 }
            assertEquals(name.pattern, runBlocking { patterns.patterns.first() }.single().pattern)
        }
        weg("Probelauf, Verwerfen bleibt verworfen") {
            musterLeeren()
            openMeins()
            openNewPattern()
            stepSeconds(more = true)
            node(hasContentDescription(text(EditorR.string.editor_start), substring = true) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { engine.state.value is EngineState.Preparing }
            val plan = (engine.state.value as EngineState.Preparing).plan
            val total = (plan.segments.first() as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }
            advance(COUNTDOWN_MS + total + SLACK_MS)
            assertTrue(engine.state.value is EngineState.Finished)
            node(hasContentDescription(text(AblaufR.string.ablauf_afterglow_skip)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(AblaufR.string.ablauf_back_room)) and hasClickAction()).assertExists()
            node(hasText(text(AblaufR.string.ablauf_adjust))).assertDoesNotExist()
            node(hasText(text(AblaufR.string.ablauf_back_room)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(EditorR.string.editor_leave_title))).assertExists()
            node(hasText(text(EditorR.string.editor_leave_discard)) and hasClickAction()).performClick()
            idle()
            assertTrue(drafts.orphans.value.isEmpty())
            rule.runOnUiThread { drafts.finished() }
            idle()
            assertTrue(drafts.orphans.value.isEmpty())
            node(hasText(text(EditorR.string.editor_leave_title))).assertDoesNotExist()
            assertTrue(runBlocking { patterns.patterns.first() }.isEmpty())
        }
        weg("Lehre als Blatt, Entwurf über Wissen") {
            musterLeeren()
            openMeins()
            openNewPattern()
            stepSeconds(more = true)
            val loreLink = hasText(text(EditorR.string.editor_lore_link, "").trim(), substring = true) and hasClickAction()
            rule.onAllNodes(loreLink).onFirst().performScrollTo().performClick()
            idle()
            val card = Atemlehre.pattern(LoreIds.LANGHANA)!!
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(card.teaching.withoutMarks())).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EditorRoute"))
            assertEquals("Meins › Editor, die Karte ist ein Blatt", 2, depth())
            closeSheet()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(card.teaching.withoutMarks())).fetchSemanticsNodes().isEmpty() }
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EditorRoute"))
            // Eine Übung der Karte: Kurz-Tafel über dem Editor, „Ganze Tafel ›“ obenauf, Zurück nennt den Editor.
            rule.onAllNodes(loreLink).onFirst().performScrollTo().performClick()
            idle()
            val first = card.exerciseIds.first { it != ExerciseIds.DAILY }
            val firstName = BuiltInExercises.all.first { it.id == first }.name
            rule.onAllNodes(hasContentDescription(text(WissenR.string.lehre_daily_spoken)) and hasClickAction()).assertCountEquals(0)
            val fromCard = hasContentDescription(text(WissenR.string.koerper_exercise_open, firstName)) and hasClickAction()
            rule.onAllNodes(fromCard).onLast().performScrollTo().performClick()
            idle()
            // Wie das Zonen-Blatt (gleiches Verhalten): Schließt die Kurz-Tafel, steht die Karte wieder da.
            val full = hasText(text(TafelR.string.tafel_peek_full)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(full).fetchSemanticsNodes().isNotEmpty() }
            rule.onAllNodes(hasText(card.teaching.withoutMarks())).assertCountEquals(0)
            closeSheet()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(card.teaching.withoutMarks())).fetchSemanticsNodes().isNotEmpty() }
            assertEquals(2, depth())
            rule.onAllNodes(fromCard).onLast().performScrollTo().performClick()
            idle()
            openFullPlate(firstName)
            assertEquals(3, depth())
            node(hasContentDescription(text(TafelR.string.tafel_back_editor)) and hasClickAction()).assertExists()
            // Studienlage › Wissen › „Alle Übungen ›“: Der Editor geht mit, sein Entwurf wartet auf die Nachfrage.
            openKnowledgeFromEvidence()
            node(hasText(text(WissenR.string.wissen_all)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            node(hasText(text(EditorR.string.editor_leave_title))).assertExists()
            node(hasText(text(EditorR.string.editor_leave_save)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.isNotEmpty() }
            assertEquals(longerExhale, runBlocking { patterns.patterns.first() }.single().pattern)
        }
        weg("Zurück fragt, drei Wege") {
            musterLeeren()
            openMeins()
            openNewPattern()
            assertTrue("Tiefe ≤ 2", depth() <= 2)
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))
            node(hasText(text(EditorR.string.editor_leave_title))).assertDoesNotExist()
            // Geändert: Zurück fragt; „Weiter bearbeiten“ bleibt im Editor.
            openNewPattern()
            stepSeconds(more = true)
            back()
            node(hasText(text(EditorR.string.editor_leave_title))).assertExists()
            node(hasText(text(EditorR.string.editor_leave_continue)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EditorRoute"))
            // „Verwerfen“: nach Meins, nichts angelegt.
            node(hasContentDescription(text(EditorR.string.editor_back_ask)) and hasClickAction()).performClick()
            idle()
            node(hasContentDescription(text(EditorR.string.editor_leave_discard_spoken, PatternNames.formName(longerExhale))) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))
            assertTrue(runBlocking { patterns.patterns.first() }.isEmpty())
            // „Speichern“: legt an, die Tafel des neuen Musters kommt an die Stelle des Editors; Zurück führt nach Meins.
            openNewPattern()
            stepSeconds(more = true)
            back()
            node(hasText(text(EditorR.string.editor_leave_save)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
            val made = runBlocking { patterns.patterns.first() }.single()
            assertEquals(longerExhale, made.pattern)
            assertEquals(PatternNames.formName(longerExhale), made.exercise.name)
            node(hasContentDescription(text(TafelR.string.tafel_back_mine)) and hasClickAction()).assertExists()
            assertTrue("ein Editor höchstens einmal, Tiefe ≤ 2", depth() <= 2)
            back()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))
            // „Selbst gestalten ›“ im Blatt „Muster des Tages“: ein Entwurf mit dessen Folge, Zurück zu Meins.
            openDaily(hasText(text(MeinsR.string.meins_daily)) and hasClickAction())
            node(hasText(text(MeinsR.string.daily_own)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EditorRoute"))
            node(hasContentDescription(text(EditorR.string.editor_back_mine)) and hasClickAction()).assertExists()
            node(hasContentDescription(text(EditorR.string.editor_save)) and hasClickAction()).assertExists()
        }
    }

    /**
     * Gespeichertes Muster (RN-27, RN-51, F16): Die Diskette legt den Entwurf an, danach speichert er selbst – ohne zweites Muster;
     * „Beginnen“ startet genau Folge, Dauer und Stille der Seite. „Zurücksetzen“ stellt den Stand beim Öffnen her, die Vorfassung
     * bleibt, „Rückgängig“ holt die Änderungen zurück. Die Vorfassung beim Bearbeiten prüft der Weg „eigenes Muster wird
     * intensiv“ der Sicherheitsfrage.
     */
    @Test
    fun `Gespeichertes Muster - ohne Dublette, startet genau die Seite, Zuruecksetzen mit Vorfassung`() {
        show()
        weg("Diskette, Auto-Speichern, Beginnen") {
            openMeins()
            openNewPattern()
            node(hasContentDescription(text(EditorR.string.editor_save)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.size == 1 }
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(EditorR.string.editor_saved))).fetchSemanticsNodes().isNotEmpty() }
            node(hasContentDescription(text(EditorR.string.editor_save))).assertDoesNotExist()
            val id = runBlocking { patterns.patterns.first() }.single().id
            // Eine Sekunde mehr Ausatmen: Nach der Ruhe schreibt der Editor selbst, in dasselbe Muster.
            stepSeconds(more = true)
            settle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.single().pattern == longerExhale }
            assertEquals(listOf(id), runBlocking { patterns.patterns.first() }.map { it.id })
            // Dauer 5 → 3 min, „Danach Stille“ 0 → 2 min.
            repeat(2) { node(hasContentDescription(text(EditorR.string.editor_minute_less)) and hasClickAction()).performClick() }
            idle()
            repeat(2) {
                node(hasContentDescription(text(EditorR.string.editor_silence_more)) and hasClickAction()).performScrollTo().performClick()
                idle()
            }
            rule.waitUntil(WAIT_MS) { stored(ExerciseIds.saved(id))?.silence == 2 }
            node(hasContentDescription(text(EditorR.string.editor_start), substring = true) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { engine.state.value is EngineState.Preparing }
            val plan = (engine.state.value as EngineState.Preparing).plan
            val expected = SessionPlanFactory.breath(
                GeneratedExercises.exerciseFrom(longerExhale, ExerciseIds.saved(id), PatternNames.formName(longerExhale), minutes = 3),
                IntervalOverrides(duration = 3, silence = 2),
                CueSettings(),
                silenceAfterByDefault = false,
                stillness = MeditationConfig(),
            )
            val breath = plan.segments.first() as Segment.Breath
            assertEquals(ExerciseIds.saved(id), breath.exerciseId)
            assertEquals((expected.segments.first() as Segment.Breath).timeline, breath.timeline)
            assertEquals(2 * MINUTE_MS, (plan.segments[1] as Segment.Silence).durationMs)
            // Vor dem Beginnen geschrieben: Das Muster trägt die Dauer der Seite.
            assertEquals(3, runBlocking { patterns.patterns.first() }.single().minutes)
        }
        weg("Zurücksetzen auf den Stand beim Öffnen") {
            musterLeeren()
            val older = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))
            val made = runBlocking { patterns.saveCustom(older, 10, "Abendwelle") }
            val opened = runBlocking {
                patterns.update(made.id, FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 6))), 10, "Abendwelle", previous = made.version)!!
            }
            openAll()
            openRow("Abendwelle")
            node(hasContentDescription(text(TafelR.string.tafel_edit, "Abendwelle")) and hasClickAction()).performClick()
            idle()
            val revert = hasContentDescription(text(EditorR.string.editor_revert_button)) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasContentDescription(text(EditorR.string.editor_minute_less)) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            // Unverändert gibt es nichts zurückzusetzen.
            node(revert).assertDoesNotExist()
            stepSeconds(more = true)
            node(hasContentDescription(text(EditorR.string.editor_minute_less)) and hasClickAction()).performClick()
            idle()
            settle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.single().let { it.minutes == 9 && it.previous == opened.version } }
            // ↺ fragt erst; „Weiter bearbeiten“ ändert nichts.
            node(revert).performClick()
            idle()
            node(hasText(text(EditorR.string.editor_revert_title))).assertExists()
            node(hasText(text(EditorR.string.editor_revert_keep)) and hasClickAction()).performClick()
            idle()
            assertEquals(9, runBlocking { patterns.patterns.first() }.single().minutes)
            node(revert).performClick()
            idle()
            node(hasContentDescription(text(EditorR.string.editor_revert_confirm_spoken)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(EditorR.string.editor_reverted_line))).assertExists()
            node(revert).assertDoesNotExist()
            settle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.single().let { it.version == opened.version && it.previous == made.version } }
            // „Rückgängig“: die Änderungen sind wieder da, und der Stand beim Öffnen ist wieder die Vorfassung.
            node(hasContentDescription(text(EditorR.string.editor_reverted_undo_spoken)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(EditorR.string.editor_reverted_undone))).assertExists()
            settle()
            rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.single().let { it.minutes == 9 && it.previous == opened.version } }
        }
    }

    /**
     * Löschen und Leeren in zwei Stufen (RN-30, RN-31, RN-57): Ein Muster löschen fragt erst („Behalten“ lässt alles, der Fokus
     * steht wieder auf dem Eimer) und räumt Markierung und Anpassung mit auf; im Logbuch fragen Löschen eines Eintrags und Leeren
     * erst in der Seite nach, das Befinden lässt sich setzen, ändern und entfernen; „Logbuch leeren …“ in den Einstellungen fragt
     * erst nach, „Vorher in eine Datei sichern“ leert nichts.
     */
    @Test
    fun `Loeschen und Leeren in zwei Stufen`() {
        show()
        weg("Muster löschen räumt auf") {
            val keep = runBlocking { patterns.saveCustom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))), 10, "Abendwelle") }
            val gone = runBlocking { patterns.saveCustom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 6))), 10, "Morgenwelle") }
            val goneId = ExerciseIds.saved(gone.id)
            val keepId = ExerciseIds.saved(keep.id)
            runBlocking {
                settings.setExerciseMarked(goneId, marked = true)
                settings.setExerciseIntervals(goneId, IntervalOverrides(duration = 12))
                settings.setExerciseMarked(keepId, marked = true)
            }
            openAll()
            openRow("Morgenwelle")
            val delete = hasContentDescription(text(TafelR.string.tafel_delete, "Morgenwelle")) and hasClickAction()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(delete).fetchSemanticsNodes().isNotEmpty() }
            node(delete).performClick()
            idle()
            node(hasText(text(TafelR.string.tafel_delete_question, "Morgenwelle"))).assertExists()
            node(hasText(text(TafelR.string.tafel_delete_keep)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(TafelR.string.tafel_delete_question, "Morgenwelle"))).assertDoesNotExist()
            // A11Y-07: Die Frage samt „Behalten“ ist weg, der Fokus steht wieder auf dem Eimer.
            node(delete and isFocused()).assertExists()
            assertEquals(2, runBlocking { patterns.patterns.first() }.size)
            node(delete).performClick()
            idle()
            node(hasContentDescription(text(TafelR.string.tafel_delete_confirm_spoken, "Morgenwelle")) and hasClickAction()).performClick()
            idle()
            // Das gelöschte Muster fehlt: Die Tafel geht zurück zur Liste (RN-42 lf6); Markierung und Anpassung gehen mit (SEC-PRIV-04).
            rule.waitUntil(WAIT_MS) { depth() == 1 }
            assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
            assertEquals(listOf(keep.id), runBlocking { patterns.patterns.first() }.map { it.id })
            assertFalse(goneId in runBlocking { settings.markedExercises.first() })
            assertTrue(keepId in runBlocking { settings.markedExercises.first() })
            assertNull(stored(goneId))
        }
        weg("Logbuch: Eintrag mit Befinden, Löschen und Leeren") {
            val id = runBlocking {
                logbook.append(
                    SessionLogEntry(
                        exerciseId = "resonanz",
                        exerciseName = "Resonanz-Atmung",
                        family = null,
                        startedAtEpochMs = System.currentTimeMillis() - MINUTE_MS,
                        durationMs = 10 * MINUTE_MS,
                        roundsCompleted = 60,
                    ),
                )
            }
            openMeins()
            node(hasContentDescription("Resonanz-Atmung, heute", substring = true) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("LogbuchRoute"))
            assertTrue("Tiefe ≤ 2", depth() <= 2)
            // Befinden setzen, ändern, entfernen (RN-30 #ohne, #start).
            node(hasText(text(MeinsR.string.entry_feeling_set))).assertExists()
            node(hasText(text(MeinsR.string.entry_feeling_hint))).assertExists()
            chooseFeeling(DesignR.string.v3_feeling_calmer)
            rule.waitUntil(WAIT_MS) { feelingOf(id) == Feeling.CALMER.name }
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(MeinsR.string.entry_feeling_after))).fetchSemanticsNodes().isNotEmpty() }
            chooseFeeling(DesignR.string.v3_feeling_same)
            rule.waitUntil(WAIT_MS) { feelingOf(id) == Feeling.SAME.name }
            node(hasText(text(MeinsR.string.entry_feeling_clear)) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { feelingOf(id) == null }
            // Eintrag löschen: erst „Behalten“, dann „Löschen“.
            val ask = hasText(text(MeinsR.string.entry_delete)) and hasClickAction()
            node(ask).performScrollTo().performClick()
            idle()
            node(hasText(text(MeinsR.string.logbuch_keep)) and hasClickAction()).performScrollTo().performClick()
            idle()
            node(hasText(text(MeinsR.string.entry_delete_question))).assertDoesNotExist()
            assertEquals(2, logDao.rows.size)
            node(ask).performScrollTo().performClick()
            idle()
            node(hasContentDescription(text(MeinsR.string.entry_delete_spoken, "Resonanz-Atmung")) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { logDao.rows.none { it.id == id } }
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(MeinsR.string.logbuch_deleted))).fetchSemanticsNodes().isNotEmpty() }
            // Logbuch leeren (RN-57): „Behalten“ lässt alles, „Löschen“ leert.
            val clear = hasText(text(MeinsR.string.logbuch_clear)) and hasClickAction()
            node(clear).performScrollTo().performClick()
            idle()
            node(hasText(text(MeinsR.string.logbuch_keep)) and hasClickAction()).performScrollTo().performClick()
            idle()
            assertEquals(1, logDao.rows.size)
            node(clear).performScrollTo().performClick()
            idle()
            node(hasContentDescription(plural(MeinsR.plurals.logbuch_clear_spoken, 1)) and hasClickAction()).performScrollTo().performClick()
            idle()
            rule.waitUntil(WAIT_MS) { logDao.rows.isEmpty() }
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(MeinsR.string.logbuch_empty_title))).fetchSemanticsNodes().isNotEmpty() }
            node(hasText(text(MeinsR.string.logbuch_cleared))).assertExists()
            node(hasText(text(MeinsR.string.logbuch_to_room)) and hasClickAction()).performClick()
            idle()
            assertEquals(0, depth())
        }
        weg("Einstellungen: Logbuch leeren") {
            runBlocking { logbook.append(SessionLogEntry(exerciseId = "resonanz", exerciseName = "Resonanz-Atmung", family = null, startedAtEpochMs = 3L, durationMs = 120_000L, roundsCompleted = 12)) }
            openEinstellungen()
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(EinstellungenR.string.einst_clear)) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            openClearLog()
            node(hasText(text(EinstellungenR.string.einst_clear_backup)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("SicherungRoute") }
            assertEquals(1, logDao.rows.size)
            assertEquals(2, depth())
            node(hasContentDescription(text(EinstellungenR.string.sicherung_back_settings)) and hasClickAction()).performClick()
            idle()
            assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
            // Erst „Leeren“ leert; die Zeile geht, „Logbuch geleert.“ steht da.
            openClearLog()
            node(hasContentDescription(text(EinstellungenR.string.einst_clear_confirm_spoken)) and hasClickAction()).performClick()
            idle()
            rule.waitUntil(WAIT_MS) { logDao.rows.isEmpty() }
            rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(EinstellungenR.string.einst_cleared))).fetchSemanticsNodes().isNotEmpty() }
            node(hasText(text(EinstellungenR.string.einst_clear))).assertDoesNotExist()
        }
    }

    /**
     * Beenden mit Netz (G4, Entscheidung 2026-12-02): Kein Tipp beendet allein. „Beenden“ pausiert sofort und fragt „Wirklich
     * beenden?“ – über die Aktion, die auch TalkBack auslöst; die Zeit steht, solange die Frage offen ist, nichts kommt ins
     * Logbuch, „Weiter atmen“ hat den Fokus und setzt genau dort fort. Erst „Beenden“ in der Frage beendet. Das ✕ der
     * Mini-Leiste öffnet das Vollbild mit derselben Frage.
     */
    @Test
    fun `Beenden mit Netz - Vollbild und Mini-Leiste fragen erst, Weiter atmen setzt fort`() {
        show()
        breatheBriefly()
        val stopLink = node(hasTestTag(FLOW_STOP_TAG) and hasClickAction())
        stopLink.performSemanticsAction(SemanticsActions.OnClick)
        idle()
        val asked = engine.state.value as EngineState.Active
        assertTrue("Beenden pausiert sofort", asked.paused)
        node(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertExists()
        node(hasText(text(AblaufR.string.ablauf_ask_stop_not_logged))).assertExists()
        node(hasTestTag(FLOW_ASK_CONTINUE_TAG)).assert(isFocused())
        // Ohne Antwort bleibt der Lauf pausiert: Die Zeit steht, kein Eintrag.
        advance(30_000L)
        val waited = engine.state.value as EngineState.Active
        assertTrue(waited.paused)
        assertEquals(asked.remainingMs, waited.remainingMs)
        assertEquals(0, log.entries.size)
        // „Weiter atmen“ setzt fort; die Frage geht.
        node(hasTestTag(FLOW_ASK_CONTINUE_TAG)).performSemanticsAction(SemanticsActions.OnClick)
        idle()
        assertFalse((engine.state.value as EngineState.Active).paused)
        node(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertDoesNotExist()
        // Ohne Sekunden im Bild meldet der Kern nur Ereignisse (Takt, UX-Paket 4): nach dem Ende der Phase ist die Zeit weitergelaufen.
        advance(6_000L)
        assertTrue((engine.state.value as EngineState.Active).activeMs > waited.activeMs)

        // ✕ der Frage (wie Zurück und Wegtippen) stellt den Zustand von vorher her: lief die Übung, läuft sie weiter.
        stopLink.performSemanticsAction(SemanticsActions.OnClick)
        idle()
        closeSheet()
        assertFalse("lief vorher, läuft weiter", (engine.state.value as EngineState.Active).paused)
        node(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertDoesNotExist()

        // Minimiert: ✕ der Mini-Leiste beendet nicht, es öffnet das Vollbild mit der Frage.
        back()
        node(hasContentDescription(text(AblaufR.string.ablauf_stop_spoken)) and hasClickAction()).performClick()
        idle()
        assertTrue((engine.state.value as EngineState.Active).paused)
        node(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertExists()
        node(hasTestTag(FLOW_STOP_TAG)).assertExists()
        // War die Übung schon vorher pausiert, bleibt sie es nach ✕ der Frage; erst „Weiter atmen“ setzt fort.
        closeSheet()
        node(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertDoesNotExist()
        rule.runOnUiThread { engine.pause() }
        idle()
        stopLink.performSemanticsAction(SemanticsActions.OnClick)
        idle()
        closeSheet()
        assertTrue("war pausiert, bleibt pausiert", (engine.state.value as EngineState.Active).paused)
        stopLink.performSemanticsAction(SemanticsActions.OnClick)
        idle()
        // Erst „Beenden“ in der Frage beendet (unter 1 min ohne Eintrag).
        confirmStop()
        assertTrue(engine.state.value is EngineState.Idle)
        assertEquals(0, log.entries.size)
    }

    /**
     * Bewegungstest (G1, Test am S24; Zustandswechsel seit der UX-Prüfung 2026-12-02): Die Atemfigur im Vollbild ändert ihren gezeichneten Füllstand zwischen zwei Bildern
     * 100 ms auseinander – auch mit Sekunden, „Als Nächstes“ und Fortschritt aus, wenn sich sonst nichts im Bild ändert.
     * Vorher las die Schale den Füllstand als `{ form.value }` (kein Compose-Zustand): Die Figur stand eine Phase lang
     * und sprang beim Wechsel. Gelesen wird, was die Figur zeichnet (`LocalFormProbe`); die Uhr des Bildschirms läuft von
     * Hand (`autoAdvance = false`), die des Kerns ebenso. Geprüft im Einatmen (steigt) und nach dem Wechsel im Ausatmen
     * (fällt), weich: am Anfang der Phase langsamer als in der Mitte. Beim Wechsel in die Stille steht die Figur durch, die Worte blenden.
     */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `Atemfigur bewegt sich zwischen zwei Bildern, auch ohne Sekunden und Ring`() {
        runBlocking {
            settings.setShowSeconds(false)
            settings.setShowNextPhase(false)
            settings.setShowProgress(false)
        }
        val drawn = mutableListOf<Float>()
        rule.setContent { CompositionLocalProvider(LocalFormProbe provides { drawn += it.fraction }) { App() } }
        idle()
        node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
        idle()
        rule.mainClock.autoAdvance = false
        // Resonanz: 4 s ein (0 → 1), 6 s aus. Eine Sekunde ins Einatmen.
        rule.runOnUiThread { engine.skipCountdown() }
        advance(1_000L)
        // Robolectric zeichnet nur auf Verlangen: Das Bild aufnehmen lässt die Figur zeichnen, was sie in diesem Bild hat.
        fun frame(): Float {
            rule.mainClock.advanceTimeByFrame()
            rule.waitForIdle()
            rule.onRoot().captureToImage()
            return drawn.last()
        }
        frame()
        val inhaleA = frame()
        rule.mainClock.advanceTimeBy(FRAME_GAP_MS)
        val inhaleB = frame()
        assertTrue("Einatmen steigt zwischen zwei Bildern: $inhaleA → $inhaleB", inhaleB > inhaleA)
        assertTrue("nach etwa 1 s von 4 s weich unter einem Viertel: $inhaleA", inhaleA in 0.05f..0.25f)
        // Wechsel ins Ausatmen: Der neue Anker kommt an, die Figur fällt – ohne dass die Sekunden das Bild neu zusammensetzen.
        advance(4_000L)
        frame()
        val exhaleA = frame()
        rule.mainClock.advanceTimeBy(FRAME_GAP_MS)
        val exhaleB = frame()
        assertTrue("Ausatmen fällt zwischen zwei Bildern: $exhaleA → $exhaleB", exhaleB < exhaleA)
        // Zustandswechsel Atmen → Stille (UX-Prüfung 2026-12-02, Befund 3): Die Figur bleibt derselbe Knoten – sie steht außerhalb
        // des Überblendens und wird nie doppelt gezeichnet –, die Worte des Atmens blenden aus, statt in einem Bild zu verschwinden.
        val out = text(AblaufR.string.ablauf_out)
        fun figures() = rule.onAllNodes(hasTestTag(FLOW_FIGURE_TAG), useUnmergedTree = true).fetchSemanticsNodes().map { it.id }
        val figure = figures().single()
        rule.runOnUiThread { ablauf.toSilence() }
        idle()
        frame()
        assertEquals("die Figur steht durch den Wechsel", listOf(figure), figures())
        rule.onAllNodes(hasText(out), useUnmergedTree = true).assertCountEquals(1)
        rule.mainClock.advanceTimeBy(AtemMotion.StageFade.toLong())
        frame()
        rule.onAllNodes(hasText(out), useUnmergedTree = true).assertCountEquals(0)
        assertEquals("die Figur steht in der Stille", listOf(figure), figures())
        rule.mainClock.autoAdvance = true
    }

    /** Wie weit das offene Blatt gescrollt ist, das [inside] zeigt (das Zonen-Blatt mit seiner Vorsicht). */
    private fun sheetScroll(inside: SemanticsMatcher): Float = rule.onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(inside),
    ).fetchSemanticsNodes().last().config[SemanticsProperties.VerticalScrollAxisRange].value()

    /** Wie weit die oberste Seite gescrollt ist (bei offener Schicht zählte deren eigener Bereich mit; nur ohne messen). */
    private fun lehreScroll(): Float = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNodes()
        .maxOf { it.config[SemanticsProperties.VerticalScrollAxisRange].value() }

    /** Eine Zeile im Blatt „Startpunkt“ ([label] wie in `FreePatternTemplates`, „4·6“ heißt „Resonanz“). */
    private fun startRow(label: String): SemanticsNodeInteraction = node(hasContentDescription(text(EditorR.string.editor_start_title) + " " + label + ":", substring = true) and hasClickAction())

    /** Der Name im Kopf des Editors als Knopf zum Umbenennen. */
    private fun nameTitle(name: String): SemanticsMatcher = hasContentDescription(text(EditorR.string.editor_name_spoken, name)) and hasClickAction()

    /** Mehr Ausatmen als Einatmen: 4·6 mit einer Sekunde mehr am Ende. */
    private val longerExhale = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 7)))

    /** „+ Neues Muster“ in Meins öffnet den Editor mit dem Blatt „Startpunkt“ (RN-52); gewählt wird Resonanz (4·6). */
    private fun openNewPattern() {
        node(hasContentDescription(text(MeinsR.string.meins_new)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("EditorRoute"))
        startRow(text(EditorR.string.editor_template_resonance)).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasContentDescription(text(EditorR.string.editor_save)) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Eine Sekunde mehr bzw. weniger für die gewählte Phase (Stepper im Werkzeug). */
    private fun stepSeconds(more: Boolean) {
        node(hasContentDescription(text(if (more) EditorR.string.editor_more else EditorR.string.editor_less)) and hasClickAction()).performScrollTo().performClick()
        idle()
    }

    /** Die Ruhe des Auto-Speicherns abwarten (Uhr des Hauptthreads). */
    private fun settle() {
        rule.runOnUiThread { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(AUTO_SAVE_WAIT_MS)) }
        idle()
    }

    /** Ein Wort der Befinden-Reihe im Blatt „Eintrag“. */
    private fun chooseFeeling(word: Int) {
        node(hasText(text(word)) and hasClickAction()).performScrollTo().performClick()
        idle()
    }

    /** Das gespeicherte Befinden des Eintrags [id] (`log_entries.feeling`). */
    private fun feelingOf(id: Long): String? = logDao.rows.firstOrNull { it.id == id }?.feeling

    /**
     * In der offenen Kurz-Tafel von [name] „Ganze Tafel ›“: Die Tafel tritt an die Stelle der Seite darunter. Der gesprochene Name
     * nennt die Übung, wie die Tafel sie nennt (Yoga-Techniken ohne Klammer); gesucht wird deshalb nach dem sichtbaren Wort.
     */
    private fun openFullPlate(name: String) {
        val full = hasText(text(TafelR.string.tafel_peek_full)) and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(full).fetchSemanticsNodes().isNotEmpty() }
        assertFalse("Kurz-Tafel zu $name ist ein Blatt, kein Ziel", nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        node(full).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
    }

    /** Blatt Studienlage der offenen Tafel › „Wie sicher ist das Wissen? ›“ (schließt erst das Blatt). */
    private fun openKnowledgeFromEvidence() {
        node(hasText(text(TafelR.string.tafel_studies_what, "").substringBefore("„"), substring = true) and hasClickAction()).performScrollTo().performClick()
        idle()
        node(hasText(text(TafelR.string.tafel_evidence_knowledge)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("WissenRoute") }
    }

    /**
     * Ein Weg einer Tabelle: beginnt im Raum, ein Fehlschlag nennt ihn; danach steht der Raum wieder frei da ([raumFrei]), damit
     * der nächste Weg dort beginnt.
     */
    private fun weg(name: String, block: () -> Unit) {
        try {
            block()
        } catch (e: Throwable) {
            throw AssertionError("Weg „$name“: ${e.message}", e)
        }
        raumFrei()
    }

    /** Zurück in den Raum: ein laufender Kern wird verworfen (ohne Eintrag), alle Seiten gehen, offene Schichten schließen. */
    private fun raumFrei() {
        rule.runOnUiThread { raum.closeDemo() }
        if (engine.state.value !is EngineState.Idle) rule.runOnUiThread { engine.discard() }
        idle()
        rule.runOnUiThread { nav.popBackStack(RaumRoute, inclusive = false) }
        idle()
        val close = hasContentDescription(text(DesignR.string.v3_close)) and hasClickAction()
        repeat(MAX_SHEETS) { if (rule.onAllNodes(close).fetchSemanticsNodes().isNotEmpty()) closeSheet() }
        assertEquals("Raum frei", 0, depth())
    }

    /** Alle eigenen Muster löschen: Wege, die „genau ein Muster“ prüfen, beginnen ohne. */
    private fun musterLeeren() {
        runBlocking { patterns.patterns.first().forEach { patterns.delete(it.id) } }
        idle()
    }

    /** Resonanz-Atmung (Vorschlag am Abend) beginnen, den Countdown überspringen, eine Sekunde atmen. */
    private fun breatheBriefly() {
        node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
        idle()
        rule.runOnUiThread { engine.skipCountdown() }
        advance(1_000L)
    }

    /** „Beenden“ unter einer Minute: Es fragt erst, dann kein Eintrag, zurück in den Raum. */
    private fun stopBreathing() {
        node(hasContentDescription(text(AblaufR.string.ablauf_stop_spoken)) and hasClickAction() and hasTestTag(FLOW_STOP_TAG)).performClick()
        idle()
        confirmStop()
        assertTrue(engine.state.value is EngineState.Idle)
    }

    /** Wartet auf Werte aus DataStore (eigener Thread) und lässt dazwischen den Main-Looper laufen (wie im EinstiegeTest). */
    private fun awaitMain(condition: () -> Boolean) {
        val until = System.currentTimeMillis() + WAIT_MS
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "Zustand nicht erreicht" }
            rule.runOnUiThread { shadowOf(Looper.getMainLooper()).idle() }
            rule.waitForIdle()
            Thread.sleep(POLL_MS)
        }
    }

    /** „Beenden“ in der Frage „Wirklich beenden?“ (G4). */
    private fun confirmStop() {
        node(hasTestTag(FLOW_ASK_STOP_TAG)).performClick()
        idle()
    }

    /** Mehr › Einstellungen (zwei Tipps ab dem Raum). */
    private fun openEinstellungen() {
        node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
        idle()
        node(hasText(text(RaumR.string.raum_more_settings)) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
    }

    /** „Logbuch leeren …“ öffnet die Nachfrage RN-57; nichts ist geleert. */
    private fun openClearLog() {
        node(hasText(text(EinstellungenR.string.einst_clear)) and hasClickAction()).performScrollTo().performClick()
        idle()
        node(hasText(text(EinstellungenR.string.einst_clear_undo))).assertExists()
        assertEquals(1, logDao.rows.size)
    }

    /** Mehr › Wissen (zwei Tipps ab dem Raum). */
    private fun openWissen() {
        node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
        idle()
        node(hasText(text(RaumR.string.raum_more_knowledge)) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("WissenRoute"))
    }

    /** Mehr › Meins (zwei Tipps ab dem Raum). */
    private fun openMeins() {
        node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
        idle()
        node(hasText(text(RaumR.string.raum_more_mine)) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))
    }

    /** Die Zeile [row] öffnet das Blatt „Muster des Tages“ (die Seite scrollt bis dorthin; [lazy]: eine Liste wie „Alle Übungen“). */
    private fun openDaily(row: SemanticsMatcher, lazy: Boolean = false) {
        if (lazy) rule.onNode(hasScrollToNodeAction()).performScrollToNode(row) else node(row).performScrollTo()
        node(row).performClick()
        idle()
        node(hasText(text(MeinsR.string.daily_intro))).assertExists()
    }

    /** Die gespeicherte Anpassung von [id] (`iv_<id>_*`). */
    private fun stored(id: String): IntervalOverrides? = runBlocking { settings.exerciseIntervals(id).first() }

    /** Die Zeile einer Übung in einer Liste: Ihr Name beginnt mit [name] (ohne „Tafel:“ davor); ▶ daneben heißt „… beginnen“. */
    private fun row(name: String): SemanticsMatcher = SemanticsMatcher("Zeile $name") { node ->
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.startsWith(name) && !it.endsWith(" beginnen") } == true
    }

    /** Die Zeile [name] in „Alle Übungen“ öffnet ihre Tafel (die Liste scrollt bis dorthin). */
    private fun openRow(name: String) {
        val row = row(name) and hasClickAction()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(row)
        node(row).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
    }

    /** Klappt auf der offenen Tafel „Mehr zur Übung“ auf (Körper, Begriffe, Quellen, Siehe auch, Zuletzt geübt). */
    private fun openMoreOnPlate() {
        val more = hasText(text(TafelR.string.tafel_more_section)) and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(more).fetchSemanticsNodes().isNotEmpty() }
        node(more).performScrollTo().performClick()
        idle()
    }

    /** Öffnet in „Alle Übungen“ das Blatt „Filtern und ordnen“ (die Liste scrollt bis zum Knopf). */
    private fun openFilters() {
        val row = hasText(text(UebungenR.string.uebungen_filter_row)) and hasClickAction()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(row)
        node(row).performClick()
        idle()
    }

    /** Mehr › Alle Übungen (zwei Tipps ab dem Raum). */
    private fun openAll() {
        node(hasText(text(RaumR.string.raum_more_title)) and hasClickAction()).performClick()
        idle()
        node(hasText(text(RaumR.string.raum_more_all)) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
    }

    /** Die Einführung „Erst zeigen“ steht (vor dem ersten Mal): „Überspringen“ beginnt die Übung. */
    private fun skipDemo() {
        rule.waitUntil(WAIT_MS) { raum.state.value.demo != null }
        node(hasText(text(AblaufR.string.einf_skip)) and hasClickAction()).performClick()
        idle()
    }

    /** ▶ an der Zeile [name] in „Alle Übungen“ (die Liste scrollt bis dorthin). */
    private fun startFromList(name: String) {
        val play = hasContentDescription(text(DesignR.string.v3_row_start, name)) and hasClickAction()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(play)
        node(play).performClick()
        idle()
    }

    /** Lasche „Unter der Form“: das Blatt mit „Was hier passiert“, „Zuletzt“, „Tut mir gut“ und „Lieber nur Stille“. */
    private fun openUnder() {
        node(hasTestTag(RAUM_TAB_TAG) and hasClickAction()).performClick()
        idle()
    }

    /** „Zuletzt“ (im Blatt „Unter der Form“): beginnt die zuletzt geübte Übung [name] gleich. */
    private fun startLast(name: String) {
        openUnder()
        node(hasContentDescription(text(RaumR.string.raum_last_spoken, name, ""), substring = true) and hasClickAction()).performScrollTo().performClick()
        idle()
    }

    /** „Wie ist dir gerade?“ im Raum und dann das Wort [word] im Blatt (RN-2). */
    private fun chooseMood(word: String) {
        node(hasText(text(RaumR.string.raum_how_are_you)) and hasClickAction()).performScrollTo().performClick()
        idle()
        node(hasText(word) and hasClickAction()).performClick()
        idle()
    }

    /** „Was hier passiert“ unter der Lasche: die Tafel der Übung [name] in der Form. */
    private fun openPlateFromRaum(name: String) {
        openUnder()
        node(hasContentDescription(text(RaumR.string.raum_under_plate_spoken, name)) and hasClickAction()).performClick()
        idle()
    }

    /** „Lieber nur Stille“ (im Blatt „Unter der Form“): die Seite „Stille einrichten“ (Ebene 1). */
    private fun openStille() {
        openUnder()
        node(hasText(text(RaumR.string.raum_only_silence)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StilleRoute"))
    }

    /** „Stille beginnen …“, sobald die gespeicherte Wahl gelesen ist (dann trägt der Knopf [label]). */
    private fun begin(label: String) {
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(label) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        node(hasText(label) and hasClickAction()).performClick()
        idle()
    }

    private fun plural(id: Int, count: Int): String = rule.activity.resources.getQuantityString(id, count, count)

    private fun show(openSession: Boolean = false, shortcut: AppShortcut? = null) {
        rule.setContent { App(openSession, shortcut) }
        idle()
    }

    /** „Stille einrichten“ über denselben Einstellungen und Kern; eine Stimme spricht nicht (wie ein Gerät ohne deutsche Sprachausgabe). */
    private val stilleFactory = viewModelFactory {
        initializer {
            StilleViewModel(settings, busy = engine.state.map { it is EngineState.Preparing || it is EngineState.Active })
        }
    }

    /** „Alle Übungen“ über denselben Einstellungen und eigenen Mustern; Filter und Ordnung im Zustand der Seite. */
    private val uebungenFactory = viewModelFactory {
        initializer { UebungenViewModel(settings, patterns, ExerciseRepository(patterns), createSavedStateHandle()) }
    }

    /** Tafel über denselben Einstellungen, Mustern und Logbuch; geschrieben wird auf dem Scope der Einstellungen. */
    private val tafelFactory = viewModelFactory {
        initializer { TafelViewModel(settings, patterns, ExerciseRepository(patterns), logbook, storeScope, { scheduler.currentTime }, createSavedStateHandle()) }
    }

    /** Meins und Logbuch über denselben Daten; geschrieben wird auf dem Scope der Einstellungen, die Uhr ist die des Geräts. */
    private val meinsFactory = viewModelFactory {
        initializer { MeinsViewModel(settings, logbook, patterns, ExerciseRepository(patterns), storeScope, LocalDate::now, ZoneId.systemDefault()) }
    }

    private val logbuchFactory = viewModelFactory {
        initializer { LogbuchViewModel(logbook, patterns, storeScope, LocalDate::now, ZoneId.systemDefault()) }
    }

    private val dailyFactory = viewModelFactory {
        initializer { DailyViewModel(dailyExercises, patterns, settings, storeScope) }
    }

    /** Editor über denselben Mustern und Einstellungen; geschrieben wird auf dem Scope der Einstellungen. */
    private val editorFactory = viewModelFactory {
        initializer { EditorViewModel(patterns, settings, storeScope, createSavedStateHandle(), reopened = drafts::takeReopened) }
    }

    /** Einstellungen über denselben Einstellungen und demselben Logbuch (ohne Vorhören); geschrieben wird auf dem Scope der Einstellungen. */
    private val einstellungenFactory = viewModelFactory {
        initializer { EinstellungenViewModel(settings, logbook, appScope = storeScope) }
    }

    /** Ladezustand der Stimmen (wie `VoiceModelManager.states`): Laden ist hier sofort fertig. */
    private val voiceStates = MutableStateFlow(VoiceCatalog.all.associate { it.id to (VoiceDownloadState.NotDownloaded as VoiceDownloadState) })

    /** Stimmen über demselben Speicher der Wahl (`neural_voice`) wie der Kern; Laden ohne Netz. */
    private val stimmenFactory = viewModelFactory {
        initializer {
            StimmenViewModel(
                voiceStates,
                settings.neuralVoiceId,
                object : VoiceControls {
                    override fun sample(spec: VoiceSpec) = Unit
                    override fun download(voiceId: String) = voiceStates.update { it + (voiceId to VoiceDownloadState.Downloaded) }
                    override fun cancel(voiceId: String) = voiceStates.update { it + (voiceId to VoiceDownloadState.NotDownloaded) }
                    override fun select(voiceId: String?) {
                        storeScope.launch { settings.setNeuralVoiceId(voiceId) }
                    }
                    override fun delete(voiceId: String) = cancel(voiceId)
                },
            )
        }
    }

    private val erinnerungFactory = viewModelFactory {
        initializer { ErinnerungViewModel(settings, storeScope) }
    }

    /** Sicherung über denselben Daten; die Dateiauswahl von Android öffnet der Test nicht (Ströme ohne Datei). */
    private val sicherungFactory = viewModelFactory {
        initializer {
            SicherungViewModel(
                PatternTransferService(patterns, settings, logbook),
                object : BackupFiles {
                    override fun openOutput(uri: String) = throw IOException()
                    override fun openInput(uri: String) = throw IOException()
                    override fun displayName(uri: String): String? = null
                },
            )
        }
    }

    /** Entwürfe des Editors (F-01) wie im `AppContainer`. */
    private val drafts = EditorDrafts()

    private fun newAblauf() = AblaufViewModel(engine, notes, settings, ExerciseRepository(patterns), nowMs = { scheduler.currentTime })

    @Composable
    private fun App(openSession: Boolean = false, shortcut: AppShortcut? = null) {
        val controller = rememberNavController()
        nav = controller
        var open by rememberSaveable { mutableStateOf(openSession) }
        AtemraumApp(
            openSession = open,
            onConsumeOpenSession = { open = false },
            shortcut = shortcut,
            raumViewModel = raum,
            ablaufViewModel = ablauf,
            navController = controller,
            stilleFactory = stilleFactory,
            uebungenFactory = uebungenFactory,
            tafelFactory = tafelFactory,
            meinsFactory = meinsFactory,
            logbuchFactory = logbuchFactory,
            dailyFactory = dailyFactory,
            editorFactory = editorFactory,
            einstellungenFactory = einstellungenFactory,
            stimmenFactory = stimmenFactory,
            erinnerungFactory = erinnerungFactory,
            sicherungFactory = sicherungFactory,
            editorDrafts = drafts,
            draftSaver = EditorDraftSaver(patterns, settings, storeScope),
            demoSound = { SilentPreviewSound },
        )
    }

    private fun node(matcher: SemanticsMatcher): SemanticsNodeInteraction = rule.onNode(matcher, useUnmergedTree = false)

    private fun text(id: Int, vararg args: Any): String = rule.activity.getString(id, *args)

    private fun back() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        idle()
    }

    /** ✕ im Kopf der offenen Schicht (der Griff heißt ebenso „Schließen“). */
    private fun closeSheet() {
        rule.onAllNodes(hasContentDescription(text(DesignR.string.v3_close)) and hasClickAction()).onLast().performClick()
        idle()
    }

    private fun idle() {
        rule.waitForIdle()
        scheduler.runCurrent()
        rule.waitForIdle()
    }

    /** Uhr des Kerns vorstellen (auf dem Thread des Kerns) und die Oberfläche nachziehen lassen. */
    private fun advance(ms: Long) {
        rule.runOnUiThread {
            scheduler.advanceTimeBy(ms)
            scheduler.runCurrent()
        }
        idle()
    }

    private fun assertStarted(exerciseId: String) {
        val state = engine.state.value
        assertTrue("Countdown erwartet, war $state", state is EngineState.Preparing)
        assertEquals(exerciseId, ((state as EngineState.Preparing).plan.segments.first() as Segment.Breath).exerciseId)
    }

    /** Liegt der Inhalt der Yoga-Lehre oben? */
    private fun onLoreToc(): Boolean = nav.currentDestination?.hasRoute<LehreRoute>() == true

    /** Das Kapitel der Yoga-Lehre, das oben liegt, sonst null. */
    private fun chapterOnTop(): String? = rule.runOnIdle {
        nav.currentBackStackEntry?.takeIf { it.destination.hasRoute<LehreKapitelRoute>() }?.toRoute<LehreKapitelRoute>()?.chapter
    }

    /** Das Band des Kapitels [title] (im Inhalt oder als „Nächstes Kapitel“) öffnet es. */
    private fun openChapter(title: String) {
        node(hasText(title) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.hasRoute<LehreKapitelRoute>() == true }
    }

    /** Lese-Pfad (N2): Jede Lese-Seite (Wissen, Körper, Inhalt und Kapitel der Lehre, Begriffe) liegt höchstens einmal im Stapel. */
    private fun assertEachReadingOnce() = rule.runOnIdle {
        val reading = listOf(WissenRoute::class, KoerperRoute::class, LehreRoute::class, LehreKapitelRoute::class, BegriffeRoute::class)
        val pages = nav.currentBackStack.value.mapNotNull { entry -> reading.firstOrNull { entry.destination.hasRoute(it) } }
        assertEquals("jede Lese-Seite höchstens einmal: ${nav.currentBackStack.value.map { it.destination.route }}", pages.distinct(), pages)
    }

    /** Seiten über dem Raum (N2). */
    private fun depth(): Int = rule.runOnIdle { nav.currentBackStack.value.count { it.destination !is NavGraph } - 1 }

    private companion object {
        const val EVENING = 21

        /** Dauer der gespeicherten Stille-Wahl im Weg „aus Stille einrichten“. */
        const val STILLE_MIN = 20

        /** So viele Schichten schließt [raumFrei] höchstens. */
        const val MAX_SHEETS = 3

        const val COUNTDOWN_MS = 3_000L

        const val POLL_MS = 10L

        const val SLACK_MS = 2_000L

        /** So lange vor dem Ende steht der Lauf zuletzt, bevor das Ende kommt (Prüfung „Ende ohne Sprung“). */
        const val END_STEP_MS = 500L

        /** Abweichung des Füllstands über das Ende, die noch „ohne Sprung“ heißt. */
        const val LEVEL_SLACK = 0.02f

        const val MINUTE_MS = 60_000L

        /** Etwas mehr als die 90 s, die der Bildschirm am Ende höchstens wach bleibt (`AblaufViewModel.END_AWAKE_MS`). */
        const val END_AWAKE_MS = 91_000L

        /** So lange darf das Lesen der gespeicherten Wahl (DataStore auf IO) dauern. */
        const val WAIT_MS = 5_000L

        /** So lange nach dem Ende des vorgemachten Atemzugs: Die Knöpfe stehen, die Uhr steht. */
        const val DEMO_PAST_END_MS = 5_000L

        /** So viele Bilder, bis die Einführung steht und ihre Uhr läuft. */
        const val DEMO_FRAMES = 10

        /** Bilder nach der Sicherheitsfrage: länger als das Warten des Zonen-Blatts (≈ 250 ms), bevor es wiederkäme. */
        const val SHEET_BACK_FRAMES = 60

        /** Länger als eine Minute geatmet: Das Ende kommt ins Logbuch. */
        const val RUN_MS = 70_000L

        /** Abstand zweier Bilder im Bewegungstest. */
        const val FRAME_GAP_MS = 100L

        /** Länger als die Ruhe des Auto-Speicherns (800 ms). */
        const val AUTO_SAVE_WAIT_MS = 1_000L

        /** Ein Halten leer von 2 auf 9 s: über 8 s, also intensiv. */
        const val INTENSE_STEPS = 7

        /** So weit scrollt der Test im Zonen-Blatt (mehr, als es hat: dann bis ans Ende). */
        const val SHEET_SCROLL_PX = 10_000f

        /** Eine Muster-Id, die es nicht gibt. */
        const val MISSING_ID = 999L
    }
}
