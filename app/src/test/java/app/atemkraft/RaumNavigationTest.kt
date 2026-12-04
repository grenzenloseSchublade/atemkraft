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
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.TechniqueContent
import app.atemkraft.data.YogaLehre
import app.atemkraft.data.local.LogEntryEntity
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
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
import app.atemkraft.ui.components.v3.HoldShape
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
 * Wege des Atemraums (docs/konzept/navigation.md §10, ersetzt für v3 `TabNavigationTest`): die Schale
 * [AtemraumApp] mit echten ViewModels über einem Kern mit virtueller Zeit (der Countdown läuft nur,
 * wenn der Test die Uhr vorstellt). Erfolgsmaße K1 (ein Tipp auf die Form beginnt), „Zuletzt“ (ein
 * Tipp), K2 (Wort → Band: zwei Tipps); Zurück je Ort (§4: Schicht zu, Mehr wieder offen, Countdown
 * ohne Eintrag ab, Lauf minimiert, Nachspüren in den Raum); Tiefe ≤ 2 in den Bereichen; Zustand übersteht Neuerstellen;
 * und der ganze Weg Raum → Countdown → Atmen → Nachspüren → Raum schreibt den Eintrag wie 2.11. „Alle
 * Übungen“ (Scheibe 3): Wege hin und zurück, K7 (▶ beginnt im dritten Tipp ab dem Raum), Fragen über der
 * Liste, Tafel und zurück mit Filter und Stelle, „Zurück in den Raum“ am Ende; Anlass und Suche mit Fokus-Sprung.
 * Tafel (Scheibe 4): K5 (die Lasche öffnet sie mit einem Tipp), Beginnen mit der gespeicherten Anpassung, die Tafel
 * unter dem Countdown, ◉, Sicherheitsfrage über der Tafel, „Siehe auch“ ersetzt sie, eine unbekannte Übung führt zurück;
 * Anpassen je Übung (gespeichert, ↺, Beginnen im Blatt startet genau das) und „Anpassen“ am Ende führt zum Blatt.
 * Muster-Tafel (RN-31): Vorfassung tauschen, ✎ öffnet den Editor, Duplizieren öffnet die Kopie, Löschen fragt erst
 * nach und räumt Muster, Markierung und Anpassung auf. Editor (Scheibe 5, RN-27, RN-51): Zurück fragt nur bei einem
 * geänderten Entwurf, drei Wege im Dialog; Diskette, dann Auto-Speichern ohne zweites Muster; Beginnen startet genau
 * Folge, Dauer und Stille der Seite; ✎ legt eine Vorfassung ab; intensiv fragt vorher; ein fehlendes Muster führt zurück.
 * Wissen (Scheibe 6; Lese-Pfad 2026-12-04): Mehr › Wissen › Körper › Zonen-Blatt › Tafel obenauf und zurück an die Lesestelle,
 * „Am Körper“ und „Wie sicher ist das Wissen? ›“ aus der Tafel, „Alle Übungen ›“ an Stelle von Wissen; die Yoga-Lehre in
 * Kapiteln, Zurück Schritt für Schritt, Lesestelle und „Weiterlesen“; die Karte der Lehre als Blatt über dem Editor; jede
 * Seite höchstens einmal im Stapel. Einstellungen (Scheibe 7): aus Mehr und zurück, ein Schalter wirkt beim
 * Atmen, „Logbuch leeren“ fragt erst nach; Stimmen aus Einstellungen und Stille (Laden = Wählen nur aus der Stille), die
 * Abend-Erinnerung in fünf Tipps; Sicherung aus Meins und dem Logbuch, Über aus Mehr und den Einstellungen (Begriffe obenauf).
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

    @Test
    fun `ein Tipp beginnt - Form, Zuletzt, Wort und Band`() {
        show()
        // K1: ein Tipp auf die Form (Vorschlag am Abend) – der Countdown läuft, das Vollbild ist offen.
        node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
        idle()
        assertStarted("resonanz")
        node(hasText(text(AblaufR.string.ablauf_get_ready))).assertExists()
        // Zurück im Countdown bricht ab, ohne Eintrag.
        back()
        assertTrue(engine.state.value is EngineState.Idle)
        // „Zuletzt“: ein Tipp.
        node(hasContentDescription("Zuletzt geübt: Box-Atmung", substring = true)).performScrollTo().performClick()
        idle()
        assertStarted("box-4-4-4-4")
        back()
        // K2: Wort → Band, zwei Tipps; das Wort steht am Lauf („Vorher: …“).
        node(hasText("angespannt") and hasClickAction()).performScrollTo().performClick()
        idle()
        node(hasContentDescription("Physiological Sigh beginnen", substring = true)).performClick()
        idle()
        assertStarted("physiological-sigh")
        assertEquals(MoodBefore.TENSE, notes.moodBefore.value)
        back()
        assertEquals(0, log.entries.size)
    }

    @Test
    fun `Zurueck je Ort und Tiefe hoechstens zwei`() {
        show()
        // „Wie ist dir gerade?“ entfaltet: ✕ schließt die Schicht, der Raum bleibt. (Zurück und Wischen
        // schließt das M3-Blatt in seinem eigenen Fenster; das prüft Robolectric nicht.)
        node(hasText("erschöpft") and hasClickAction()).performScrollTo().performClick()
        idle()
        node(hasText(text(RaumR.string.raum_you_are, "erschöpft"))).assertExists()
        // „Unter der Form“ im Blatt: die Tafel; Zurück zeigt das Blatt wieder, das Wort bleibt gewählt (Befund 9).
        val option = raum.state.value.moodOptions.first()
        node(hasContentDescription(text(RaumR.string.raum_under_spoken, option.name)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
        assertEquals(option.key, nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
        back()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(RaumR.string.raum_you_are, "erschöpft"))).fetchSemanticsNodes().isNotEmpty() }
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
        node(hasContentDescription("Zuletzt geübt: Box-Atmung", substring = true)).performScrollTo().performClick()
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
        // Die Lasche führt jetzt zur Tafel der laufenden Übung, nicht zum Vorschlag (Befund 8).
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Resonanz-Atmung"))).assertDoesNotExist()
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Box-Atmung")) and hasClickAction()).performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
        assertEquals("box-4-4-4-4", nav.currentBackStackEntry?.toRoute<TafelRoute>()?.exerciseId)
        back()
        node(hasContentDescription("Öffnen: Box-Atmung", substring = true)).performClick()
        idle()
        // „Beenden“ unter einer Minute (nach der Frage): kein Eintrag, zurück in den Raum.
        stopBreathing()
        assertEquals(0, log.entries.size)
    }

    @Test
    // S-56: der kritische Lauf auch auf API 28 (nur dieser Fall, nicht die ganze Klasse).
    @Config(sdk = [28, 35])
    fun `Raum - Countdown - Atmen - Nachspueren - Raum schreibt den Eintrag`() {
        show()
        node(hasContentDescription("Zuletzt geübt: Box-Atmung", substring = true)).performScrollTo().performClick()
        idle()
        val plan = (engine.state.value as EngineState.Preparing).plan
        val total = (plan.segments.single() as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }
        advance(COUNTDOWN_MS + total + SLACK_MS)
        assertTrue(engine.state.value is EngineState.Finished)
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

    /**
     * RN-22 #konflikt: Läuft eine Übung minimiert, fragt Beginnen erst nach – „Abbrechen“ lässt sie,
     * „Weiter mit …“ öffnet sie, „… beginnen“ ersetzt sie nach der Logbuch-Regel. „In die Stille“ per
     * Kachel: Die Stille beginnt sofort (Regel 12); in den ersten 10 s führt „Zurück zum Atmen“ an dieselbe Stelle, danach
     * kommt das Atmen ab 1 min ins Logbuch – einmal (Entscheidung 2026-12-02).
     */
    @Test
    fun `Beginnen bei laufender Uebung fragt, In die Stille per Knopf`() {
        show()
        node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
        idle()
        rule.runOnUiThread { engine.skipCountdown() }
        advance(RUN_MS)
        back()
        // Zuletzt (Box-Atmung) fragt; Abbrechen lässt die Resonanz-Atmung laufen.
        node(hasContentDescription("Zuletzt geübt: Box-Atmung", substring = true)).performScrollTo().performClick()
        idle()
        node(hasText(text(RaumR.string.raum_conflict_title, "Resonanz-Atmung"))).assertExists()
        node(hasText(text(RaumR.string.raum_conflict_cancel)) and hasClickAction()).performClick()
        idle()
        assertEquals("resonanz", ((engine.state.value as EngineState.Active).current as Segment.Breath).exerciseId)
        // „Weiter mit …“ öffnet das Vollbild; dort „In die Stille“ als Kachel.
        node(hasContentDescription("Zuletzt geübt: Box-Atmung", substring = true)).performScrollTo().performClick()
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
        node(hasContentDescription("Zuletzt geübt: Box-Atmung", substring = true)).performScrollTo().performClick()
        idle()
        node(hasText(text(RaumR.string.raum_conflict_start, "Box-Atmung")) and hasClickAction()).performClick()
        idle()
        assertStarted("box-4-4-4-4")
    }

    /**
     * Neue Activity, der Kern läuft im Prozess weiter (App aus „Zuletzt verwendet“ gewischt): Der Tipp
     * auf die Benachrichtigung öffnet das Vollbild, auch wenn das neue ViewModel seinen Zustand erst nach
     * den Einstellungen kennt; ein ViewModel, das erst am Ende entsteht, kennt Name und Übung des Laufs.
     * Übungen ohne Stille danach („Atmen im Gehen“) gehen nie in die Stille.
     */
    @Test
    fun `Neue Activity bei laufendem Kern - Benachrichtigung, Ende, keine Stille im Gehen`() {
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val plan = SessionPlanFactory.breath(box, null, CueSettings(), false, MeditationConfig())
        rule.runOnUiThread {
            notes.start(engine, plan, null)
            engine.skipCountdown()
        }
        advance(1_000L)
        ablauf = newAblauf()
        show(openSession = true)
        node(hasContentDescription(text(AblaufR.string.ablauf_pause_spoken)) and hasClickAction()).assertExists()
        // Bis zum Ende; ein ViewModel, das erst jetzt entsteht, kennt den Lauf aus dem Kern.
        val total = (plan.segments.single() as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }
        advance(total + SLACK_MS)
        assertTrue(engine.state.value is EngineState.Finished)
        val late = newAblauf()
        idle()
        assertEquals(Stage.ENDED, late.state.value.stage)
        assertEquals(box.name, late.state.value.name)
        assertEquals(box.id, late.state.value.exerciseId)
        // Atmen im Gehen: „In die Stille“ ist ohne Wirkung.
        val walking = BuiltInExercises.all.single { it.id == "walking-breath" }
        rule.runOnUiThread {
            notes.start(engine, SessionPlanFactory.breath(walking, null, CueSettings(), false, MeditationConfig()), null)
            engine.skipCountdown()
        }
        advance(1_000L)
        rule.runOnUiThread { late.toSilence() }
        advance(1_000L)
        assertTrue((engine.state.value as EngineState.Active).current is Segment.Breath)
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
     * „Stille einrichten“ (RN-23, K3): „Lieber nur Stille“ öffnet die Seite mit der letzten Wahl, „Stille
     * beginnen“ ist der zweite Tipp – zurück im Raum läuft der Countdown der Stille. Geändertes (Dauer −1,
     * „Vorher atmen“ 2 min im Blatt) ist beim Beginnen gespeichert und startet `[Resonanz-Atmung, Stille]`.
     * Läuft schon etwas, fragt der Raum nach (RN-25 #konflikt); „Abbrechen“ lässt es laufen.
     */
    @Test
    fun `Stille einrichten - zwei Tipps, Wahl bleibt, Vorher atmen, Nachfrage`() {
        runBlocking {
            settings.setMeditationConfig(MeditationConfig(minutes = 20, gongEveryMin = 10))
            settings.setGongIntervalMin(10)
        }
        show()
        openStille()
        begin(text(AblaufR.string.stille_begin, 20))
        val silence = (engine.state.value as EngineState.Preparing).plan.segments.single() as Segment.Silence
        assertEquals(20 * MINUTE_MS, silence.durationMs)
        assertEquals(10 * MINUTE_MS, silence.gongEveryMs)
        assertEquals(0, depth())
        back()
        assertTrue(engine.state.value is EngineState.Idle)
        // Eine Minute weniger, im Blatt „Vorher atmen“ 2 min.
        openStille()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(AblaufR.string.stille_begin, 20))).fetchSemanticsNodes().isNotEmpty() }
        node(hasContentDescription(plural(DesignR.plurals.v3_less_minute, 19)) and hasClickAction()).performClick()
        idle()
        // Das Band steht fest über dem Knopf (kein Scrollen nötig).
        node(hasContentDescription(text(AblaufR.string.stille_sound_spoken, ""), substring = true) and hasClickAction()).performClick()
        idle()
        listOf(1, 2).forEach { minutes ->
            node(hasContentDescription(plural(DesignR.plurals.v3_more_minute, minutes)) and hasClickAction()).performScrollTo().performClick()
            idle()
        }
        closeSheet()
        begin(text(AblaufR.string.stille_begin_about, 21))
        val plan = (engine.state.value as EngineState.Preparing).plan
        assertEquals(ExerciseIds.BREATH_BEFORE, (plan.segments.first() as Segment.Breath).exerciseId)
        assertEquals(19 * MINUTE_MS, (plan.segments[1] as Segment.Silence).durationMs)
        rule.waitUntil(WAIT_MS) { runBlocking { settings.meditationSettings.first() }.let { it.minutes == 19 && it.breathBeforeMinutes == 2 } }
        // Die Resonanz-Atmung läuft minimiert; „Stille beginnen“ fragt im Raum nach.
        rule.runOnUiThread { engine.skipCountdown() }
        advance(1_000L)
        back()
        openStille()
        begin(text(AblaufR.string.stille_begin_about, 21))
        node(hasText(text(RaumR.string.raum_conflict_title, "Resonanz-Atmung"))).assertExists()
        node(hasText(text(RaumR.string.raum_conflict_cancel)) and hasClickAction()).performClick()
        idle()
        assertEquals(ExerciseIds.BREATH_BEFORE, ((engine.state.value as EngineState.Active).current as Segment.Breath).exerciseId)
        assertEquals(0, log.entries.size)
    }

    /**
     * Stille läuft und endet (RN-25, RN-5b, RN-5): Nach 7 von 20 min „Beenden“ führt ins Nachspüren mit
     * „Nach 7 von 20 min beendet“ und schreibt einen Eintrag `meditation`; „Anpassen“ schließt das Ende
     * (der Eintrag bleibt) und öffnet „Stille einrichten“. Mit „Vorher atmen“ und „Zum Einschlafen“ bleibt
     * der Bildschirm beim Atmen wach, in der Stille nicht; der Lauf ergibt genau einen Eintrag samt
     * Stille-Zeit, ohne „Der Gong ist verklungen.“, und „Nochmal“ wiederholt beide Segmente.
     */
    @Test
    fun `Stille - beenden, Anpassen, Vorher atmen mit Einschlafen, Nochmal`() {
        runBlocking {
            settings.setMeditationConfig(MeditationConfig(minutes = 20, gongEveryMin = 10))
            settings.setGongIntervalMin(10)
        }
        show()
        openStille()
        begin(text(AblaufR.string.stille_begin, 20))
        rule.runOnUiThread { engine.skipCountdown() }
        advance(7 * MINUTE_MS)
        assertTrue(ablauf.state.value.keepScreenOn)
        assertEquals(PlanOrigin.STILLNESS, ablauf.state.value.origin)
        node(hasContentDescription(text(AblaufR.string.ablauf_stop_silence_spoken)) and hasClickAction()).performClick()
        idle()
        confirmStop()
        advance(0L)
        node(hasText(text(AblaufR.string.ablauf_end_early, 7, 20))).assertExists()
        assertEquals(ExerciseIds.MEDITATION, log.entries.single().exerciseId)
        // Anpassen: Ende zu, Eintrag bleibt, Stille einrichten ist offen.
        node(hasContentDescription(text(AblaufR.string.ablauf_adjust_spoken)) and hasClickAction()).performClick()
        idle()
        assertTrue(engine.state.value is EngineState.Idle)
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StilleRoute"))
        assertEquals(1, log.entries.size)
        back()
        // Vorher atmen 1 min, dann 5 min Stille „Zum Einschlafen“.
        rule.runOnUiThread { raum.startStillness(MeditationConfig(minutes = 5, breathBeforeMinutes = 1, sleepEnding = true)) }
        idle()
        val plan = (engine.state.value as EngineState.Preparing).plan
        val breathMs = (plan.segments.first() as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }
        rule.runOnUiThread { engine.skipCountdown() }
        advance(1_000L)
        assertEquals(Stage.BREATH, ablauf.state.value.stage)
        assertTrue("beim Atmen wach", ablauf.state.value.keepScreenOn)
        advance(breathMs)
        assertEquals(Stage.SILENCE, ablauf.state.value.stage)
        assertTrue(ablauf.state.value.sleepEnding)
        assertFalse("in der Stille „Zum Einschlafen“ darf der Bildschirm ausgehen", ablauf.state.value.keepScreenOn)
        advance(5 * MINUTE_MS + SLACK_MS)
        assertTrue(engine.state.value is EngineState.Finished)
        assertFalse("nach „Zum Einschlafen“ bleibt der Bildschirm am Ende nicht wach", ablauf.state.value.endAwake)
        assertEquals(2, log.entries.size)
        assertEquals(ExerciseIds.BREATH_BEFORE, log.entries.last().exerciseId)
        assertEquals(5 * MINUTE_MS, log.entries.last().silenceMs)
        node(hasText(text(AblaufR.string.ablauf_end_gong_faded))).assertDoesNotExist()
        node(hasContentDescription(text(AblaufR.string.ablauf_again_spoken)) and hasClickAction()).performClick()
        idle()
        val again = (engine.state.value as EngineState.Preparing).plan
        assertEquals(PlanOrigin.STILLNESS, again.origin)
        assertTrue(again.segments.first() is Segment.Breath && again.segments.last() is Segment.Silence)
        assertEquals(2, log.entries.size)
    }

    /**
     * Die Stimme meldet sich erst nach dem Start (die Sprachausgabe des Geräts bindet sich verzögert an):
     * Die Stille plant ihre Sätze trotzdem nach der Wahl – ein schneller Start verliert die Anleitung nicht,
     * auch nicht für „Nochmal“. Die Mitte zählt sie erst, wenn eine Stimme spricht, und nennt die Stimme
     * vorher nicht.
     */
    @Test
    fun `Stille - Stimme meldet sich erst nach dem Start`() {
        val voice = MutableStateFlow(false)
        val quietRaum = RaumViewModel(settings, LogbookRepository(FakeLogbookDao()), patterns, ExerciseRepository(patterns), engine, notes, hourNow = { EVENING }, speechAvailable = voice)
        val flow = AblaufViewModel(
            engine,
            notes,
            settings,
            ExerciseRepository(patterns),
            nowMs = { scheduler.currentTime },
            sound = object : FlowSound {
                override val soundLoss: StateFlow<SoundLossNotice?> = MutableStateFlow(null)
                override val voiceLoading: StateFlow<Boolean> = MutableStateFlow(false)
                override val speechAvailable: StateFlow<Boolean> = voice
                override fun reclaim() = Unit
                override fun say(text: String) = false
            },
        )
        show()
        rule.runOnUiThread { quietRaum.startStillness(MeditationConfig(minutes = 20, speech = true, bodyScan = true)) }
        idle()
        val silence = (engine.state.value as EngineState.Preparing).plan.segments.single() as Segment.Silence
        assertEquals(SilenceGuide.BODY_SCAN, silence.guide)
        assertTrue(silence.speech.isNotEmpty())
        rule.runOnUiThread { engine.skipCountdown() }
        advance(1_000L)
        assertEquals(SilenceGuide.NONE, flow.state.value.silenceGuide)
        assertEquals(0, flow.state.value.speechCount)
        assertFalse(flow.state.value.guidance.voice)
        voice.value = true
        idle()
        assertEquals(SilenceGuide.BODY_SCAN, flow.state.value.silenceGuide)
        assertEquals(15, flow.state.value.speechCount)
        assertTrue(flow.state.value.guidance.voice)
    }

    /**
     * Shortcuts (navigation §6): „Stille“ öffnet Stille einrichten (RN-23), „Resonanz-Atmung“ legt sie als Form in den Raum,
     * „Zuletzt“ (und die Erinnerung) die zuletzt geübte Übung (UX-Prüfung 2026-12-02, Befund 7) – bis zum nächsten Beginnen.
     */
    @Test
    fun `Shortcuts - Stille einrichten, Resonanz und Zuletzt als Form`() {
        show(shortcut = AppShortcut.MEDITATION)
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StilleRoute"))
        node(hasText(text(AblaufR.string.stille_intro))).assertExists()
        back()
        assertEquals(0, depth())
        // Am Abend ist Resonanz ohnehin der Vorschlag; von außen gewählt fehlt der Grund der Tageszeit.
        rule.runOnUiThread { raum.feature(AppShortcut.RESONANCE_EXERCISE_ID) }
        idle()
        assertEquals(AppShortcut.RESONANCE_EXERCISE_ID, raum.state.value.suggestion?.key)
        assertEquals("", raum.state.value.reason)
        // „Zuletzt“: Box-Atmung steht als Form (ein Tipp beginnt sie), ohne den Grund der Tageszeit.
        rule.runOnUiThread { raum.openedForLast() }
        awaitMain { raum.state.value.suggestion?.key == "box-4-4-4-4" }
        assertEquals("", raum.state.value.reason)
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Box-Atmung"))).assertExists()
    }

    /**
     * Lese-Pfad (N2, 2026-12-04; Eigentümer 2026-12-03: „Zurück beendet direkt, und man findet die Stelle nie wieder“): Wissen ›
     * Yoga-Lehre zeigt den Inhalt, ein Kapitel liegt darüber („Zurück zur Yoga-Lehre“). Im Kapitel „Die Muster“ die letzte Karte
     * aufklappen und darin eine Übung: die Kurz-Tafel über dem Kapitel; Schließen lässt die Stelle stehen. „Ganze Tafel ›“ legt
     * die Tafel obenauf, Zurück führt ins Kapitel an dieselbe Stelle, die Karte noch offen. Zurück geht Schritt für Schritt:
     * Kapitel › Inhalt („Weiterlesen: Die Muster ›“) › Wissen. „Weiterlesen“ in Wissen öffnet das Kapitel wieder an der Stelle
     * (der Eintrag war weg), „Nächstes Kapitel ›“ tritt an seine Stelle. Jede Lese-Seite liegt höchstens einmal im Stapel.
     * „Beginnen“ im Blatt beginnt genau diese Übung; Abbrechen im Countdown führt wieder ins Kapitel.
     */
    @Test
    fun `Yoga-Lehre - Kapitel, Zurueck Schritt fuer Schritt, Lesestelle bleibt`() {
        show()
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

    /** Wie weit das offene Blatt gescrollt ist, das [inside] zeigt (das Zonen-Blatt mit seiner Vorsicht). */
    private fun sheetScroll(inside: SemanticsMatcher): Float = rule.onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(inside),
    ).fetchSemanticsNodes().last().config[SemanticsProperties.VerticalScrollAxisRange].value()

    /** Wie weit die oberste Seite gescrollt ist (bei offener Schicht zählte deren eigener Bereich mit; nur ohne messen). */
    private fun lehreScroll(): Float = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNodes()
        .maxOf { it.config[SemanticsProperties.VerticalScrollAxisRange].value() }

    /**
     * „Alle Übungen“ (RN-13, RN-12, RN-2): Mehr › Alle Übungen › Zurück öffnet Mehr wieder (NF6), der Fuß von
     * RN-2 führt ebenso hin. K7: Mehr, Alle Übungen, ▶ – der dritte Tipp beginnt; intensiv erst die
     * Sicherheitsfrage über der Liste. Zeile → Tafel (Tiefe 2) → Zurück: Der Filter gilt noch, die
     * Zeile steht noch im Bild.
     */
    @Test
    fun `Alle Uebungen - Wege, Beginnen, Sicherheitsfrage, Tafel und zurueck`() {
        show()
        openAll()
        assertEquals(1, depth())
        back()
        node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
        closeSheet()
        // Fuß von „Wie ist dir gerade?“ (RN-2).
        node(hasText("erschöpft") and hasClickAction()).performScrollTo().performClick()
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
        // Intensiv: erst die Sicherheitsfrage, über der Liste; Abbrechen beginnt nichts.
        startFromList("Wim Hof")
        rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
        node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
        node(hasText(text(RaumR.string.raum_safety_dismiss)) and hasClickAction()).performClick()
        idle()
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

    /**
     * Beginnen aus „Alle Übungen“ bei laufender Übung fragt nach (RN-22 #konflikt); bis zum Ende geübt, führt
     * „Zurück in den Raum“ wirklich in den Raum – nicht zurück auf die Liste und ohne Mehr wieder zu öffnen.
     */
    @Test
    fun `Alle Uebungen - Nachfrage bei laufender Uebung, Zurueck in den Raum am Ende`() {
        show()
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

    /**
     * Anlässe und Suche (RN-46, RN-14) als Zustände von „Alle Übungen“: Anlass → Tafel (Ebene 2) →
     * Zurück, der Anlass gilt noch; „Mehr: Beruhigen ›“ führt zur ganzen Liste und gibt dem Kopf „Beruhigen“ den
     * Fokus (KL-13); Zurück schließt erst die Tastatur, leert dann die Suche und verlässt erst danach die Seite.
     */
    @Test
    fun `Anlass und Suche - Tafel und zurueck, Sprung mit Fokus, Zurueck leert erst die Suche`() {
        show()
        openAll()
        node(hasText("Stress") and hasClickAction()).performClick()
        idle()
        node(row("Cyclic Sighing")).assertExists()
        node(row("Resonanz-Atmung")).assertDoesNotExist()
        node(row("Physiological Sigh") and hasClickAction()).performClick()
        idle()
        assertEquals(2, depth())
        back()
        node(row("Cyclic Sighing")).assertExists()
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
        node(row("Nadi Shodhana")).assertExists()
        node(hasText(text(UebungenR.string.uebungen_filter_row)) and hasClickAction()).assertDoesNotExist()
        back()
        node(row("Nadi Shodhana")).assertExists()
        back()
        node(hasText(text(UebungenR.string.uebungen_filter_row)) and hasClickAction()).assertExists()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
        back()
        node(hasText(text(RaumR.string.raum_more_mine))).assertExists()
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
        node(row("Physiological Sigh")).assertExists()
        // Der Suchtext übersteht das Neuerstellen und wird nie gespeichert (SEC-PRIV-06).
        node(hasSetTextAction()).performTextInput("Wechsel")
        idle()
        restore.emulateSavedInstanceStateRestore()
        idle()
        node(hasSetTextAction() and hasText("Wechsel")).assertExists()
        node(row("Nadi Shodhana")).assertExists()
        val stored = File(folder.root, "settings.preferences_pb")
        assertFalse(stored.exists() && String(stored.readBytes(), Charsets.ISO_8859_1).contains("Wechsel"))
    }

    /**
     * Tafel aus dem Raum (RN-3, RN-15): Die Lasche „Unter der Form“ öffnet sie mit einem Tipp (K5, Ebene 1). „Beginnen“
     * startet mit der gespeicherten Anpassung (12 min statt 10), die Tafel liegt unter dem Countdown und Abbrechen
     * führt zu ihr zurück (AB-26). ◉ schreibt `marked_exercises`. Eine unbekannte Übung führt zurück (CODE-05, RN-42).
     */
    @Test
    fun `Tafel - Lasche mit einem Tipp, Beginnen mit Anpassung, Abbruch zur Tafel, Merken, unbekannt zurueck`() {
        runBlocking { settings.setExerciseIntervals("resonanz", IntervalOverrides(duration = 12)) }
        show()
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Resonanz-Atmung")) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        // Die Lasche zeigt nach oben: Die Tafel kommt von unten und geht nach unten weg (G9).
        assertTrue(rule.runOnIdle { nav.currentBackStackEntry!!.toRoute<TafelRoute>().fromBelow })
        assertEquals(1, depth())
        node(hasContentDescription(text(TafelR.string.tafel_back_room)) and hasClickAction()).assertExists()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText("Beginnen\u00A0· 12\u00A0min", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
        idle()
        assertStarted("resonanz")
        val plan = (engine.state.value as EngineState.Preparing).plan
        val breath = plan.segments.first() as Segment.Breath
        assertEquals(12 * MINUTE_MS, breath.timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis })
        // Abbrechen im Countdown: zurück auf der Tafel, ohne Eintrag.
        back()
        assertTrue(engine.state.value is EngineState.Idle)
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        // ◉ Tut mir gut.
        node(hasContentDescription(text(DesignR.string.v3_tut_mir_gut)) and hasClickAction()).performClick()
        idle()
        rule.waitUntil(WAIT_MS) { "resonanz" in runBlocking { settings.markedExercises.first() } }
        back()
        assertEquals(0, depth())
        // Eine Übung, die es nicht gibt: zurück statt einer leeren Seite.
        rule.runOnUiThread { nav.navigate(TafelRoute("gibt-es-nicht")) }
        idle()
        rule.waitUntil(WAIT_MS) { depth() == 0 }
        assertEquals(0, log.entries.size)
    }

    /**
     * Tafel aus „Alle Übungen“ (RN-17, RN-49): Wim Hof zeigt die Hinweise oben und fragt beim Beginnen über der Tafel
     * (RN-17 #dialog), „Abbrechen“ beginnt nichts. „Siehe auch“ auf der Box-Atmung öffnet die Resonanz-Atmung als Kurz-Tafel
     * über ihr (N2: Querverweis als Blatt, die Box-Atmung bleibt darunter); erst „Ganze Tafel ›“ setzt sie an ihre Stelle
     * (keine Tafel-Ketten, AB-18): Zurück führt zur Liste.
     */
    @Test
    fun `Tafel aus Alle Uebungen - Sicherheitsfrage ueber der Tafel, Siehe auch als Kurz-Tafel`() {
        show()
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
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(related).fetchSemanticsNodes().isNotEmpty() }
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

    /**
     * Anpassen je Übung (RN-16, RN-21 #ende, KL-7): Dauer + schreibt `iv_resonanz_dur`, zurück auf die Vorgabe löscht
     * die Anpassung. „Danach Stille“ bis Aus und Ausatmen 7 s, dann „Beginnen“ im Blatt ohne auf den DataStore zu
     * warten: Der Plan hat 7 s aus und keine Stille, die Startleiste sagt dasselbe wie das Blatt. ↺ löscht alles und
     * sagt es einmal. Am Ende der Übung öffnet „Anpassen“ die Tafel mit dem Blatt, der Eintrag bleibt. Wim Hof fragt
     * auch aus dem Blatt erst nach der Sicherheit.
     */
    @Test
    fun `Tafel - Anpassen je Uebung, Beginnen im Blatt startet genau das, Ende fuehrt zum Blatt`() {
        runBlocking {
            settings.setSilenceAfter(true)
            settings.setMeditationConfig(MeditationConfig(minutes = 2))
        }
        show()
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Resonanz-Atmung")) and hasClickAction()).performClick()
        idle()
        // Startleiste und Blatt sagen dasselbe; die Vorgabe „Danach Stille“ kommt aus den Einstellungen (2 min).
        val adjustRow = hasContentDescription("Anpassen: 10 Minuten, danach 2 Minuten Stille") and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(adjustRow).fetchSemanticsNodes().isNotEmpty() }
        node(adjustRow).performClick()
        idle()
        node(hasText(text(TafelR.string.tafel_adjust_subtitle, "Resonanz-Atmung"))).assertExists()
        // Dauer + schreibt die Anpassung, Dauer − (zurück auf die Vorgabe) löscht sie.
        step("Dauer", more = true)
        rule.waitUntil(WAIT_MS) { stored("resonanz")?.duration == 11 }
        step("Dauer", more = false)
        rule.waitUntil(WAIT_MS) { stored("resonanz") == null }
        // Danach Stille 2 → 1 → Aus; „–“ ist dann gesperrt.
        step("Danach Stille", more = false)
        step("Danach Stille", more = false)
        rule.onAllNodes(hasContentDescription(text(TafelR.string.tafel_adjust_less, "Danach Stille"))).onLast().assertIsNotEnabled()
        // Phasen: Ausatmen 6 → 7 s, gleich danach „Beginnen“ im Blatt.
        rule.onAllNodes(hasText(text(TafelR.string.tafel_adjust_phases)) and hasClickAction()).onLast().performScrollTo().performClick()
        idle()
        step("Ausatmen", more = true)
        val sheetStart = hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()
        rule.onAllNodes(sheetStart).onLast().performScrollTo().performClick()
        idle()
        advance(0L)
        rule.waitUntil(WAIT_MS) { engine.state.value is EngineState.Preparing }
        val plan = (engine.state.value as EngineState.Preparing).plan
        val breath = plan.segments.first() as Segment.Breath
        val exhales = breath.timeline.filter { it.type == PhaseType.EXHALE }.map { (it.duration as PhaseDuration.Fixed).millis }.distinct()
        assertEquals(listOf(7_000L), exhales)
        assertTrue("Danach Stille aus: keine Stille im Plan", plan.segments.none { it is Segment.Silence })
        rule.waitUntil(WAIT_MS) { stored("resonanz")?.let { it.exhale == 7 && it.silence == 0 } == true }
        // Abbrechen im Countdown: Die Tafel trägt dieselbe Anpassung wie der Plan.
        back()
        assertTrue(engine.state.value is EngineState.Idle)
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasContentDescription("Anpassen: 10 Minuten, ohne Stille danach, Phasen angepasst")).fetchSemanticsNodes().isNotEmpty() }
        node(hasContentDescription("Resonanz-Atmung beginnen, 10 Minuten, ohne Stille danach", substring = true)).assertExists()
        node(hasText(text(TafelR.string.tafel_mechanics_changed, text(TafelR.string.tafel_mechanics_changed_part, "aus", 7)))).assertExists()
        // ↺ in der Startleiste: alles gelöscht, einmal gesagt.
        node(hasContentDescription(text(DesignR.string.v3_adjust_reset)) and hasClickAction()).performClick()
        idle()
        rule.waitUntil(WAIT_MS) { stored("resonanz") == null }
        node(hasText(text(TafelR.string.tafel_adjust_reset_done, text(TafelR.string.tafel_value_minutes, 10)))).assertExists()
        // Ganz durch (10 min + 2 min Stille), dann am Ende „Anpassen“: Tafel mit Blatt, der Eintrag bleibt.
        node(hasContentDescription("Resonanz-Atmung beginnen", substring = true) and hasClickAction()).performClick()
        idle()
        val again = (engine.state.value as EngineState.Preparing).plan
        assertTrue(again.segments.last() is Segment.Silence)
        advance(COUNTDOWN_MS + 12 * MINUTE_MS + SLACK_MS)
        assertTrue(engine.state.value is EngineState.Finished)
        assertEquals(1, log.entries.size)
        // Nach der Stille kein Nachklang (RN-5): gleich Nachspüren.
        node(hasContentDescription(text(AblaufR.string.ablauf_adjust_exercise_spoken)) and hasClickAction()).performClick()
        idle()
        assertTrue(engine.state.value is EngineState.Idle)
        assertEquals(1, log.entries.size)
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        assertEquals(1, depth())
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(TafelR.string.tafel_adjust_subtitle, "Resonanz-Atmung"))).fetchSemanticsNodes().isNotEmpty() }
        closeSheet()
        // Wim Hof: „Beginnen“ im Blatt fragt erst nach der Sicherheit (RN-17).
        rule.runOnUiThread { nav.navigate(TafelRoute("wim-hof", adjust = true)) }
        idle()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(TafelR.string.tafel_adjust_subtitle, "Wim Hof"))).fetchSemanticsNodes().isNotEmpty() }
        rule.onAllNodes(hasContentDescription("Wim Hof beginnen", substring = true) and hasClickAction()).onLast().performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { raum.state.value.safety != null }
        node(hasText(text(RaumR.string.raum_safety_title))).assertExists()
        assertTrue(engine.state.value is EngineState.Idle)
    }

    /**
     * Muster-Tafel (RN-31) aus „Alle Übungen“: Abendwelle (zuletzt 4 s ein, 6 s aus; Vorfassung 4/8, 10 min) gemerkt und
     * auf 15 min angepasst. „Vorherige Fassung wiederherstellen“ tauscht (4/8) und sagt „wiederhergestellt“ an. ✎ führt
     * zum Editor, Zurück zur Tafel. „Duplizieren“ legt „Abendwelle (Kopie)“ mit der gezeigten Dauer an
     * und öffnet sie an Stelle der Tafel – Zurück führt zu „Alle Übungen“. Löschen fragt erst nach: „Behalten“ lässt alles
     * stehen, „Löschen“ entfernt das Muster samt Markierung und `iv_muster-*` und führt zurück zur Liste.
     */
    @Test
    fun `Muster-Tafel - Vorfassung, Editor, Duplizieren, Loeschen mit Nachfrage`() {
        val first = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))
        val wave = runBlocking {
            val saved = patterns.saveCustom(first, minutes = 10, name = "Abendwelle")
            patterns.update(saved.id, FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 6))), 10, "Abendwelle", previous = saved.version)
            saved
        }
        val waveId = ExerciseIds.saved(wave.id)
        runBlocking {
            settings.setExerciseMarked(waveId, marked = true)
            settings.setExerciseIntervals(waveId, IntervalOverrides(duration = 15))
        }
        show()
        openAll()
        openRow("Abendwelle")
        assertEquals(2, depth())
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(TafelR.string.tafel_meta_adjusted_to, 15), substring = true)).fetchSemanticsNodes().isNotEmpty() }
        // Vorherige Fassung: tauscht mit 4/8, die Dauer wandert in die abgelegte Fassung (wie 2.11).
        val restore = hasText(text(TafelR.string.tafel_restore)) and hasClickAction()
        node(restore).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.single().pattern == first }
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(restore and hasStateDescription(text(TafelR.string.tafel_restored))).fetchSemanticsNodes().isNotEmpty() }
        assertNull(stored(waveId)?.duration)
        // ✎: der Editor (Scheibe 5), Zurück zur Tafel.
        node(hasContentDescription(text(TafelR.string.tafel_edit, "Abendwelle")) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("EditorRoute"))
        node(hasContentDescription(text(EditorR.string.editor_back_plate, "Abendwelle")) and hasClickAction()).assertExists()
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        // Duplizieren: die Kopie ersetzt die Tafel, Zurück führt zur Liste.
        node(hasContentDescription(text(TafelR.string.tafel_duplicate_spoken, "Abendwelle")) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText("Abendwelle (Kopie)") and isHeading()).fetchSemanticsNodes().isNotEmpty() }
        assertEquals(2, depth())
        val copy = runBlocking { patterns.patterns.first() }.first { it.exercise.name == "Abendwelle (Kopie)" }
        assertEquals(first, copy.pattern)
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
        // Löschen der Kopie: gemerkt und angepasst; erst „Behalten“, dann „Löschen“.
        val copyId = ExerciseIds.saved(copy.id)
        runBlocking {
            settings.setExerciseMarked(copyId, marked = true)
            settings.setExerciseIntervals(copyId, IntervalOverrides(duration = 12))
        }
        openRow("Abendwelle (Kopie)")
        val delete = hasContentDescription(text(TafelR.string.tafel_delete, "Abendwelle (Kopie)")) and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(delete).fetchSemanticsNodes().isNotEmpty() }
        node(delete).performClick()
        idle()
        node(hasText(text(TafelR.string.tafel_delete_question, "Abendwelle (Kopie)"))).assertExists()
        node(hasText(text(TafelR.string.tafel_delete_keep)) and hasClickAction()).performClick()
        idle()
        node(hasText(text(TafelR.string.tafel_delete_question, "Abendwelle (Kopie)"))).assertDoesNotExist()
        // A11Y-07: Die Frage samt „Behalten“ ist weg, der Fokus steht wieder auf dem Eimer.
        node(delete and isFocused()).assertExists()
        assertEquals(2, runBlocking { patterns.patterns.first() }.size)
        node(delete).performClick()
        idle()
        node(hasContentDescription(text(TafelR.string.tafel_delete_confirm_spoken, "Abendwelle (Kopie)")) and hasClickAction()).performClick()
        idle()
        // Das gelöschte Muster fehlt: Die Tafel geht zurück zur Liste (RN-42 lf6).
        rule.waitUntil(WAIT_MS) { depth() == 1 }
        assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
        assertEquals(listOf(wave.id), runBlocking { patterns.patterns.first() }.map { it.id })
        assertFalse(copyId in runBlocking { settings.markedExercises.first() })
        assertTrue(waveId in runBlocking { settings.markedExercises.first() })
        assertNull(stored(copyId))
    }

    /**
     * Meins und Logbuch (RN-6, RN-29, RN-30, RN-57): „Zuletzt geübt“ in Meins öffnet den Eintrag im Logbuch (K9: Raum →
     * Mehr → Meins → Eintrag, drei Tipps). Befinden setzen, ändern und entfernen schreibt `log_entries.feeling`; Löschen
     * und Leeren fragen erst in der Seite nach – „Behalten“ lässt alles stehen. Danach der Leerzustand mit „Zurück in den
     * Raum“.
     */
    @Test
    fun `Meins - Logbuch, Eintrag mit Befinden, Loeschen und Leeren in zwei Stufen`() {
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
        show()
        openMeins()
        node(hasContentDescription("Resonanz-Atmung, heute", substring = true) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("LogbuchRoute"))
        assertTrue("Tiefe ≤ 2", depth() <= 2)
        // Befinden setzen, ändern, entfernen (RN-30 #ohne, #start).
        node(hasContentDescription(text(MeinsR.string.entry_feeling_set))).assertExists()
        node(hasText(text(MeinsR.string.entry_feeling_hint))).assertExists()
        chooseFeeling(DesignR.string.v3_feeling_calmer)
        rule.waitUntil(WAIT_MS) { feelingOf(id) == Feeling.CALMER.name }
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasContentDescription(text(MeinsR.string.entry_feeling_after))).fetchSemanticsNodes().isNotEmpty() }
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

    /**
     * „Tut mir gut“ in Meins führt zur Tafel (Zurück zu Meins); „Muster des Tages“ (RN-26) aus Meins: Speichern legt das
     * Muster unter seinem Titel nach Stil und Form an, Entfernen fragt erst (F-03), ↻ würfelt neu, „Ausprobieren“
     * beginnt genau das gezeigte Muster. Aus „Alle Übungen“: „Unter der Form ›“ öffnet die Tafel des Tagesmusters,
     * Zurück führt zur Liste.
     */
    @Test
    fun `Meins - Tut mir gut und Muster des Tages aus Meins und Alle Uebungen`() {
        runBlocking { settings.setExerciseMarked("nadi-shodhana", marked = true) }
        show()
        openMeins()
        val nadiName = BuiltInExercises.all.first { it.id == "nadi-shodhana" }.name
        val nadi = hasContentDescription(nadiName) and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(nadi).fetchSemanticsNodes().isNotEmpty() }
        node(nadi).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        node(hasContentDescription(text(TafelR.string.tafel_back_mine)) and hasClickAction()).assertExists()
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))

        openDaily(hasText(text(MeinsR.string.meins_daily)) and hasClickAction())
        val daily = dailyExercises.daily.value
        node(hasContentDescription(text(MeinsR.string.daily_save_spoken)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.isNotEmpty() }
        val saved = runBlocking { patterns.patterns.first() }.single()
        assertEquals(PatternOrigin.SAVED_DAILY, saved.origin)
        assertEquals(PatternNames.dailyTitle(daily.spec), saved.exercise.name)
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(MeinsR.string.daily_saved_status))).fetchSemanticsNodes().isNotEmpty() }
        // Entfernen zweistufig am selben Knopf: Der erste Tipp fragt nur.
        node(hasContentDescription(text(MeinsR.string.daily_saved_spoken)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertEquals(1, runBlocking { patterns.patterns.first() }.size)
        node(hasText(text(MeinsR.string.daily_armed_status))).assertExists()
        node(hasContentDescription(text(MeinsR.string.daily_remove_spoken)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.isEmpty() }
        // ↻: ein anderes Muster (der Zufall kann dasselbe würfeln, dann noch einmal).
        repeat(REROLLS) {
            if (dailyExercises.daily.value.spec == daily.spec) {
                node(hasContentDescription(text(MeinsR.string.daily_reroll_spoken)) and hasClickAction()).performScrollTo().performClick()
                idle()
            }
        }
        val rolled = dailyExercises.daily.value
        assertTrue(rolled.spec != daily.spec)
        // Die Live-Region nennt das neue Muster (A11Y-04), nicht mehr „Aus „Meins“ entfernt“.
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(MeinsR.string.daily_rerolled_status, PatternNames.dailyTitle(rolled.spec)))).fetchSemanticsNodes().isNotEmpty() }
        // „Ausprobieren“ beginnt genau das gezeigte Muster; das Blatt schließt, Meins bleibt darunter.
        node(hasContentDescription(text(MeinsR.string.daily_try_spoken, PatternNames.dailyTitle(rolled.spec), ""), substring = true) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertStarted(ExerciseIds.DAILY)
        val plan = (engine.state.value as EngineState.Preparing).plan
        assertEquals(rolled.exercise.name, (plan.segments.first() as Segment.Breath).name)
        back()
        assertTrue(engine.state.value is EngineState.Idle)
        assertTrue(nav.currentDestination?.route.orEmpty().contains("MeinsRoute"))

        // Aus „Alle Übungen“: Das Blatt liegt über der Liste, „Unter der Form ›“ öffnet die Tafel, Zurück zur Liste.
        back()
        closeSheet()
        openAll()
        openDaily(hasText(text(UebungenR.string.uebungen_daily)) and hasClickAction(), lazy = true)
        node(hasContentDescription(text(MeinsR.string.daily_under_spoken, PatternNames.dailyTitle(rolled.spec))) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("TafelRoute"))
        node(hasContentDescription(text(TafelR.string.tafel_back_list)) and hasClickAction()).assertExists()
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("UebungenRoute"))
    }

    /**
     * Editor (RN-27, RN-51 #speichern) aus Meins: „Neues Muster“ öffnet einen Entwurf (4·6); unverändert führt Zurück ohne
     * Frage nach Meins. Geändert fragt Zurück „Muster speichern?“ – „Weiter bearbeiten“ bleibt, „Verwerfen“ führt nach Meins
     * ohne Muster, „Speichern“ legt es unter seinem Namen nach der Form an und ersetzt den Editor durch seine Tafel (K8).
     * „Selbst gestalten ›“ im Blatt „Muster des Tages“ öffnet einen Entwurf.
     */
    @Test
    fun `Editor - neues Muster fragt beim Verlassen, drei Wege`() {
        show()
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

    /**
     * Was dasteht, ist, was läuft: Die Diskette legt den Entwurf an („gespeichert“), danach speichert er selbst – nach der
     * Ruhe von 800 ms ohne zweites Muster. Dauer 3 min und „Danach Stille“ 2 min stehen auf der Seite; „Beginnen“ startet
     * genau diese Folge, Dauer und Stille unter dem gespeicherten Muster.
     */
    @Test
    fun `Editor - Diskette, Auto-Speichern und Beginnen startet genau die Seite`() {
        show()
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

    /**
     * ✎ eines gespeicherten Musters (Abendwelle 4·8) von seiner Tafel: Ein Halten leer bis 9 s macht es intensiv; Zurück
     * fragt nicht, schreibt sofort und legt den Stand beim Öffnen als Vorfassung ab – die Tafel bietet „Vorherige Fassung
     * wiederherstellen“ an. „Beginnen“ fragt vorher die Sicherheitsfrage. Ein Muster, das es nicht (mehr) gibt, führt zurück.
     */
    @Test
    fun `Editor - Bearbeiten legt Vorfassung ab, intensiv fragt, fehlendes Muster geht zurück`() {
        val wave = runBlocking { patterns.saveCustom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))), 10, "Abendwelle") }
        show()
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

    /**
     * Zurücksetzen auf den Stand beim Öffnen (F16): Abendwelle (4·6, 10 min, Vorfassung 4·8) im Editor geändert – sie
     * schreibt sich selbst und legt den Stand beim Öffnen als Vorfassung ab. ↺ fragt erst („Weiter bearbeiten“ ändert
     * nichts), „Zurücksetzen“ stellt Ablauf, Dauer und Name wie beim Öffnen; gespeichert steht das Muster danach wieder ganz
     * wie vorher, auch seine Vorfassung 4·8. „Rückgängig“ holt die Änderungen zurück.
     */
    @Test
    fun `Editor - Zuruecksetzen stellt den Stand beim Oeffnen her, die Vorfassung bleibt`() {
        val older = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))
        val made = runBlocking { patterns.saveCustom(older, 10, "Abendwelle") }
        val opened = runBlocking {
            patterns.update(made.id, FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 6))), 10, "Abendwelle", previous = made.version)!!
        }
        show()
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

    /**
     * Startpunkt, Rückgängig, Umbenennen, Grenze und kein stiller Verlust (RN-52, RN-28, RN-51, F-01): „+ Neues Muster“
     * zeigt das Blatt „Startpunkt“ über einem leeren Editor – Schließen führt nach Meins und legt nichts an. Resonanz
     * gewählt, dann über ▦ „Box“: Die Zeile bietet „Rückgängig“, der Name folgt der Form; „Rückgängig“ holt 4·6 zurück.
     * Umbenennen nimmt höchstens 80 Zeichen, leer heißt das Muster nach seiner Form. Zwölf Phasen sperren „+ Ein“ usw.,
     * der Satz zur Grenze steht da. Endet die Activity mit diesem Entwurf, fragt die Schale „Muster speichern?“, und
     * „Weiter bearbeiten“ öffnet ihn unverändert wieder im Editor.
     */
    @Test
    fun `Editor - Startpunkt, Rueckgaengig, Umbenennen, Grenze und verwaister Entwurf`() {
        show()
        openMeins()
        // RN-52: Schließen legt nichts an.
        node(hasText(text(MeinsR.string.meins_new)) and hasClickAction()).performScrollTo().performClick()
        idle()
        node(hasText(text(EditorR.string.editor_start_now, text(EditorR.string.editor_start_now_none)))).assertExists()
        closeSheet()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("MeinsRoute") }
        assertTrue(runBlocking { patterns.patterns.first() }.isEmpty())
        // Resonanz, dann ▦ „Box“: „Rückgängig“ steht, der Name folgt der Form.
        openNewPattern()
        val box = FreePatternTemplates.all.first { it.label == "Box" }
        node(hasContentDescription(text(EditorR.string.editor_start_button)) and hasClickAction()).performClick()
        idle()
        startRow("Box").performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(hasText(text(EditorR.string.editor_undo_line, "Box"))).fetchSemanticsNodes().isNotEmpty() }
        node(nameTitle(PatternNames.formName(box.pattern))).assertExists()
        node(hasContentDescription(text(EditorR.string.editor_undo_spoken)) and hasClickAction()).performClick()
        idle()
        node(hasText(text(EditorR.string.editor_undo_line, "Box"))).assertDoesNotExist()
        node(nameTitle(PatternNames.formName(FreePattern.DEFAULT))).assertExists()
        // Umbenennen: 81 Zeichen werden 80; leer heißt nach der Form.
        val long = "A".repeat(PatternEdit.NAME_MAX + 1)
        rename(long)
        node(nameTitle(long.take(PatternEdit.NAME_MAX))).assertExists()
        rename("")
        node(nameTitle(PatternNames.formName(FreePattern.DEFAULT))).assertExists()
        // Zwölf Phasen: Hinzufügen gesperrt, die Grenze als Satz.
        repeat(FreePattern.MAX_PHASES - FreePattern.DEFAULT.phases.size) {
            node(hasContentDescription(text(EditorR.string.editor_add_hold_spoken)) and hasClickAction()).performScrollTo().performClick()
            idle()
        }
        node(hasContentDescription(text(EditorR.string.editor_add_locked, text(EditorR.string.editor_add_hold_spoken)))).assertIsNotEnabled()
        node(hasText(text(EditorR.string.editor_limit, FreePattern.MAX_PHASES, FreePattern.MAX_PHASES))).assertExists()
        val name = rule.runOnIdle { drafts.unsaved(nav.currentBackStackEntry!!.id)!!.draft() }
        // Die Activity endet mit dem Entwurf (MainActivity: `finished()`); die nächste Oberfläche steht im Raum und fragt.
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
        node(hasText(text(EditorR.string.editor_limit, FreePattern.MAX_PHASES, FreePattern.MAX_PHASES))).assertExists()
        assertTrue(drafts.orphans.value.isEmpty())
        assertTrue(runBlocking { patterns.patterns.first() }.isEmpty())
        // Zurück fragt weiter; „Speichern“ legt genau diesen Entwurf an.
        back()
        node(hasText(text(EditorR.string.editor_leave_save)) and hasClickAction()).performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { patterns.patterns.first() }.size == 1 }
        assertEquals(name.pattern, runBlocking { patterns.patterns.first() }.single().pattern)
    }

    /**
     * Probelauf eines Entwurfs (F-01): Am Ende steht kein „Anpassen“ (ein Entwurf hat keine Tafel). „Zurück in den Raum“
     * lässt den Entwurf auf die Nachfrage der Schale warten; nach „Verwerfen“ kommt er auch beim Ende der Activity nicht
     * wieder, und angelegt ist nichts.
     */
    @Test
    fun `Editor - Probelauf eines Entwurfs ohne Anpassen, Verwerfen bleibt verworfen`() {
        show()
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

    /** Eine Zeile im Blatt „Startpunkt“ ([label] wie in `FreePatternTemplates`, „4·6“ heißt „Resonanz“). */
    private fun startRow(label: String): SemanticsNodeInteraction = node(hasContentDescription(text(EditorR.string.editor_start_title) + " " + label + ":", substring = true) and hasClickAction())

    /** Der Name im Kopf des Editors als Knopf zum Umbenennen. */
    private fun nameTitle(name: String): SemanticsMatcher = hasContentDescription(text(EditorR.string.editor_name_spoken, name)) and hasClickAction()

    /** Tipp auf den Namen, [value] eintippen (das Feld beginnt leer oder mit dem eigenen Namen), „Fertig“. */
    private fun rename(value: String) {
        rule.onAllNodes(hasContentDescription(text(EditorR.string.editor_name_spoken, "").substringBefore(","), substring = true) and hasClickAction()).onLast().performClick()
        idle()
        val field = node(hasSetTextAction())
        field.performTextReplacement(value)
        idle()
        node(hasText(text(EditorR.string.editor_rename_done)) and hasClickAction()).performClick()
        idle()
    }

    /** Mehr Ausatmen als Einatmen: 4·6 mit einer Sekunde mehr am Ende. */
    private val longerExhale = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 7)))

    /** „+ Neues Muster“ in Meins öffnet den Editor mit dem Blatt „Startpunkt“ (RN-52); gewählt wird Resonanz (4·6). */
    private fun openNewPattern() {
        node(hasText(text(MeinsR.string.meins_new)) and hasClickAction()).performScrollTo().performClick()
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
     * Wissen (Scheibe 6, RN-7 bis RN-9): Mehr › Wissen (Ebene 1), Zurück öffnet Mehr wieder (NF6); Körper (Ebene 2), Zone
     * Bauch, Zonen-Blatt mit Vorsicht, eine Übung daraus öffnet die Kurz-Tafel über dem Körper (N2; schließt sie, ist das
     * Zonen-Blatt wieder da, an derselben Stelle), „Ganze Tafel ›“ legt die Tafel obenauf („Zurück zum Körper“, Lese-Pfad);
     * Zurück zeigt das Zonen-Blatt wieder an derselben Stelle. „Wie sicher ist das Wissen? ›“ führt zum Wissen darunter zurück;
     * „Alle Übungen ›“ öffnet die Liste an Stelle von Wissen, Zurück führt zu offenem Mehr.
     */
    @Test
    // Kleines Telefon: Erst dort scrollt das Zonen-Blatt, und seine Stelle lässt sich prüfen.
    @Config(qualifiers = TestMatrix.SMALL_QUALIFIERS)
    fun `Wissen - Koerper, Zonen-Blatt, Tafel und Zurueck an die Lesestelle`() {
        show()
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

    /**
     * Tafel und Wissen (RN-3, RN-48): „Am Körper“ öffnet den Körper bei der Zone der Übung obenauf (Lese-Pfad, Zurück zur
     * Tafel) – aus dem Raum wie aus „Alle Übungen“. „Wie sicher ist das Wissen? ›“ im Blatt Studienlage legt Wissen über die
     * Tafel; „Alle Übungen ›“ ersetzt dann die Liste darunter.
     */
    @Test
    fun `Tafel - Am Koerper und Studienlage fuehren in Wissen, Zurueck zur Tafel`() {
        show()
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Resonanz-Atmung")) and hasClickAction()).performClick()
        idle()
        val body = hasText(text(TafelR.string.tafel_body, Atlas.zone(BodyRegion.CHEST_DIAPHRAGM).title)) and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(body).fetchSemanticsNodes().isNotEmpty() }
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
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(body).fetchSemanticsNodes().isNotEmpty() }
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

    /**
     * Yoga-Lehre (Scheibe 6, RN-38; Kapitel 2026-12-04): „Mehr in der Yoga-Lehre ›“ der Tafel (aus „Alle Übungen“) öffnet das
     * Kapitel „Die Muster“ über dem Inhalt, die Karte der Übung aufgeklappt; eine Übung daraus öffnet die Kurz-Tafel, „Ganze
     * Tafel ›“ legt sie obenauf (Zurück zur Yoga-Lehre); Zurück Schritt für Schritt bis „Alle Übungen“. Aus Wissen: Kapitel
     * *vāyus*, *apāna* wählen sagt Ort und Lehre an (Einzelwahl); „Nächstes Kapitel ›“ tritt an seine Stelle; „Muster des
     * Tages“ öffnet das Blatt über dem Kapitel, Schließen bleibt dort; „Unter der Form ›“ legt die Tafel obenauf, Zurück führt ins
     * Kapitel; „Begriffe ›“ am Ende des Inhalts und „Mehr in der Yoga-Lehre ›“ dort führen zur offenen Lehre zurück.
     */
    @Test
    fun `Yoga-Lehre - Sprung aus der Tafel, Kapitel, vayus und Muster des Tages`() {
        show()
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

        // Aus Wissen: das Kapitel vāyus, Einzelwahl apāna.
        openWissen()
        node(hasText(text(WissenR.string.wissen_yoga)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(onLoreToc())
        openChapter(YogaLehre.vayusTitle.withoutMarks())
        assertEquals(YogaLehre.VAYUS, chapterOnTop())
        val apana = Atemlehre.vayus.first { it.vayu == Vayu.APANA }
        val apanaChoice = hasContentDescription("${apana.name.withoutMarks()}, ${text(WissenR.string.lehre_vayu_down)}") and hasClickAction()
        node(apanaChoice).performScrollTo().performClick()
        idle()
        node(apanaChoice and isSelected()).assertExists()
        node(hasText(apana.place, substring = true)).assertExists()
        // „Nächstes Kapitel“: Grundregeln an Stelle der vāyus, Zurück zum Inhalt; die Wahl apāna bleibt beim Wiederkommen.
        openChapter(text(WissenR.string.lehre_rules))
        assertEquals(YogaLehre.RULES, chapterOnTop())
        assertEquals(3, depth())
        back()
        assertTrue(onLoreToc())
        openChapter(YogaLehre.vayusTitle.withoutMarks())
        node(apanaChoice and isSelected()).assertExists()
        back()

        // „Muster des Tages“ in „Üben mit“ der ersten Karte mit Tagesmuster: Blatt über dem Kapitel, Schließen bleibt dort.
        openChapter(text(WissenR.string.lehre_patterns))
        val withDaily = Atemlehre.patterns.first { ExerciseIds.DAILY in it.exerciseIds }
        node(hasContentDescription(withDaily.title, substring = true) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.onAllNodes(hasContentDescription(text(WissenR.string.lehre_daily_spoken)) and hasClickAction()).onFirst().performScrollTo().performClick()
        idle()
        node(hasText(text(MeinsR.string.daily_intro))).assertExists()
        closeSheet()
        assertEquals(YogaLehre.PATTERNS, chapterOnTop())
        node(hasText(text(MeinsR.string.daily_intro))).assertDoesNotExist()
        // „Unter der Form ›“: die Tafel des Tagesmusters obenauf, Zurück ins Kapitel.
        rule.onAllNodes(hasContentDescription(text(WissenR.string.lehre_daily_spoken)) and hasClickAction()).onFirst().performScrollTo().performClick()
        idle()
        val title = PatternNames.dailyTitle(dailyExercises.daily.value.spec)
        node(hasContentDescription(text(MeinsR.string.daily_under_spoken, title)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("TafelRoute") }
        assertEquals(4, depth())
        node(hasContentDescription(text(TafelR.string.tafel_back_lore)) and hasClickAction()).assertExists()
        back()
        assertEquals(YogaLehre.PATTERNS, chapterOnTop())
        // Begriffe vom Inhalt, darin „Mehr in der Yoga-Lehre ›“: zurück zur offenen Lehre, kein zweiter Inhalt.
        back()
        node(hasText(text(WissenR.string.wissen_terms)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { nav.currentDestination?.route.orEmpty().contains("BegriffeRoute") }
        assertEquals(3, depth())
        node(hasContentDescription(text(WissenR.string.wissen_back_lore)) and hasClickAction()).assertExists()
        node(hasText(text(WissenR.string.energetik_more)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(onLoreToc())
        assertEquals(2, depth())
    }

    /**
     * Lese-Pfad (Prüfung 2026-12-04): Ein Verweis aus der Yoga-Lehre auf eine Seite, die schon unter ihr liegt, räumt die Lehre
     * nicht ab – die Seite kommt obenauf, Zurück führt Schritt für Schritt ins Kapitel und weiter. (d) Alle Übungen › Tafel
     * Nadi Shodhana › „Mehr in der Yoga-Lehre ›“ › Kapitel › Kurz-Tafel derselben Übung › „Ganze Tafel ›“; (a) Wissen › Körper,
     * dort Energetik › „Mehr in der Yoga-Lehre ›“ › Techniken › „Kanäle und Verschlüsse am Körper“. Ein Verweis von einer
     * Lese-Seite unter der Lehre findet die offene Seite weiter (kein zweiter Körper).
     */
    @Test
    fun `Yoga-Lehre - ein Verweis auf eine Seite unter ihr raeumt sie nicht ab`() {
        show()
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

    /**
     * Begriffe (Scheibe 6, RN-37, RN-56): „Alle Begriffe ›“ im Begriff-Blatt einer Tafel aus dem Raum (Ebene 1) öffnet die
     * Begriffe obenauf, der Begriff offen und mit Fokus; Zurück zur Tafel. Aus Wissen: *iḍā* · *piṅgalā* aufklappen, „Im Körper
     * zeigen ›“ legt die Energetik obenauf (Lese-Pfad, „Zurück zu den Begriffen“); Zurück steht dort, der Begriff noch offen.
     */
    @Test
    fun `Begriffe - aus dem Begriff-Blatt mit dem Begriff offen, Im Koerper zeigen und zurueck`() {
        show()
        node(hasContentDescription(text(RaumR.string.raum_under_form_spoken, "Resonanz-Atmung")) and hasClickAction()).performClick()
        idle()
        val pill = hasContentDescription(text(TafelR.string.tafel_term_open, "HRV")) and hasClickAction()
        rule.waitUntil(WAIT_MS) { rule.onAllNodes(pill).fetchSemanticsNodes().isNotEmpty() }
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

    /**
     * Editor und Lehre (F-01, N2, 2026-12-04): Über dem Editor mit ungespeichertem Entwurf (Meins › Editor) öffnet
     * „*laṅghana* in der Yoga-Lehre ›“ die Muster-Karte als Blatt – der Editor bleibt das Ziel, keine Seite kommt dazu. Eine
     * Übung der Karte: erst das Blatt zu, dann die Kurz-Tafel über dem Editor; „Ganze Tafel ›“ obenauf, Zurück heißt „Zurück zum
     * Muster-Editor“. Studienlage › Wissen › „Alle Übungen ›“ räumt bis zum Raum ab: Der Entwurf geht nicht still verloren, die
     * Nachfrage „Muster speichern?“ kommt, „Speichern“ legt genau ihn an.
     */
    @Test
    fun `Editor - Lehre als Blatt, Tafel obenauf, Entwurf geht ueber Wissen nicht verloren`() {
        show()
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
     * Ruhe-Zyklus (G5, Entscheidung 2026-12-02 „gemischt“): Beim Hinschauen kommt die Ruhe nach 5 s ohne Berührung; ein Tipp
     * auf den Schleier zeigt die Knöpfe, ein Tipp auf freie Fläche verbirgt sie wieder – beides pausiert nicht. Pause geht über
     * einen Tipp auf die Form; in der Pause kommt keine Ruhe. In der Ruhe weckt ein Tipp auf „Beenden“ nur. Bei „Beim Atmen
     * dunkel“ wird es nach 5 s dunkel; der erste Tipp weckt, erst der zweite auf freie Fläche pausiert.
     */
    @Test
    fun `Ruhe-Zyklus - Tipp zeigt und verbirgt, Form pausiert, dunkel pausiert der zweite Tipp`() {
        show()
        breatheBriefly()
        val veil = hasTestTag(FLOW_VEIL_TAG)
        fun running() = !(engine.state.value as EngineState.Active).paused
        rule.mainClock.advanceTimeBy(CALM_MS)
        idle()
        node(veil).assertExists()
        node(hasText(text(AblaufR.string.ablauf_calm_hint))).assertExists()
        // In der Ruhe weckt ein Tipp auf „Beenden“ nur: keine Frage, keine Pause.
        node(hasTestTag(FLOW_STOP_TAG)).performClick()
        idle()
        node(veil).assertDoesNotExist()
        node(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertDoesNotExist()
        assertTrue(running())
        // Tipp auf freie Fläche (der Name der Übung im Kopf) verbirgt, Tipp auf den Schleier zeigt wieder.
        node(hasText("Resonanz-Atmung") and isHeading()).performClick()
        idle()
        node(veil).assertExists()
        assertTrue(running())
        node(veil).performClick()
        idle()
        node(veil).assertDoesNotExist()
        assertTrue(running())
        // Tipp auf die Form: Pause; in der Pause keine Ruhe. Noch ein Tipp auf die Form: weiter.
        node(hasTestTag(FLOW_FORM_TAG)).performClick()
        idle()
        assertFalse(running())
        rule.mainClock.advanceTimeBy(CALM_MS)
        idle()
        node(veil).assertDoesNotExist()
        node(hasTestTag(FLOW_FORM_TAG)).performClick()
        idle()
        assertTrue(running())

        // „Beim Atmen dunkel“: nach 5 s dunkel; der erste Tipp weckt nur, der zweite auf freie Fläche pausiert.
        runBlocking { settings.setSessionDark(true) }
        awaitMain { ablauf.state.value.dark }
        idle()
        rule.mainClock.advanceTimeBy(CALM_MS)
        idle()
        node(veil).assertExists()
        node(veil).performClick()
        idle()
        node(veil).assertDoesNotExist()
        assertTrue(running())
        node(hasText("Resonanz-Atmung") and isHeading()).performClick()
        idle()
        assertFalse(running())
        stopBreathing()
    }

    /**
     * Sinne in der Sitzung (G6, Entscheidung 2026-12-02): Wort-Schalter „Vibration · Ton · Stimme“ mit Rolle Schalter und Zustand.
     * „Ton“ schaltet nur die Töne (stumm), nicht die Stimme; „Vibration“ schaltet die Einstellung. „Stimme“ schaltet ein, wenn eine
     * spricht – sonst schaltet es nicht vorgeblich ein, sondern sagt ehrlich, dass keine da ist, mit dem Weg zu „Stimmen“; Zurück
     * (auch die Geste) öffnet von dort die Übung wieder. Kommt danach eine Stimme, gilt der Wunsch ohne zweiten Tipp.
     */
    @Test
    fun `Sinne-Schalter - Ton nur Toene, Stimme ehrlich mit Weg zu Stimmen`() {
        val voice = MutableStateFlow(false)
        ablauf = AblaufViewModel(
            engine,
            notes,
            settings,
            ExerciseRepository(patterns),
            nowMs = { scheduler.currentTime },
            sound = object : FlowSound {
                override val soundLoss: StateFlow<SoundLossNotice?> = MutableStateFlow(null)
                override val voiceLoading: StateFlow<Boolean> = MutableStateFlow(false)
                override val speechAvailable: StateFlow<Boolean> = voice
                override fun reclaim() = Unit
                override fun say(text: String) = false
            },
        )
        show()
        breatheBriefly()
        fun sense(word: Int) = node(hasText(text(word)) and isToggleable())
        // „Ton“: nur stumm (dieser Lauf), die Stimme bleibt, wie sie ist.
        sense(AblaufR.string.ablauf_guide_tone).assertIsOn().performClick()
        idle()
        assertTrue(engine.muted.value)
        assertFalse(engine.voiceMuted.value)
        sense(AblaufR.string.ablauf_guide_tone).assertIsOff()
        // „Vibration“ (keine Welle eingestellt): schaltet die Einstellung.
        sense(AblaufR.string.ablauf_guide_vibration).assertIsOn().performClick()
        awaitMain { !runBlocking { settings.cueSettings.first() }.haptics }
        // „Stimme“ ohne Stimme auf dem Gerät: kein vorgebliches An, sondern der Satz mit dem Weg zu „Stimmen“.
        sense(AblaufR.string.ablauf_guide_voice).assertIsOff().performClick()
        idle()
        sense(AblaufR.string.ablauf_guide_voice).assertIsOff()
        assertFalse(runBlocking { settings.cueSettings.first() }.speakPhases)
        node(hasText(text(AblaufR.string.ablauf_voice_missing))).assertExists()
        node(hasText(text(AblaufR.string.ablauf_voice_missing_link)) and hasClickAction()).performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
        assertTrue("die Übung läuft weiter", engine.state.value is EngineState.Active)
        node(hasContentDescription(text(EinstellungenR.string.stimmen_back_session)) and hasClickAction()).assertExists()
        // Auch die Zurück-Geste (nicht nur der Pfeil „Zurück zur Übung“) öffnet die Übung wieder.
        back()
        assertFalse(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
        sense(AblaufR.string.ablauf_guide_voice).assertExists()
        // Nun spricht eine Stimme (geladen oder die Sprachausgabe kam nach): Der Wunsch von vorhin gilt, ohne zweiten Tipp.
        voice.value = true
        awaitMain { runBlocking { settings.cueSettings.first() }.speakPhases && ablauf.state.value.guidance.voice }
        node(hasText(text(AblaufR.string.ablauf_voice_missing))).assertDoesNotExist()
        sense(AblaufR.string.ablauf_guide_voice).assertIsOn()
        // Derselbe Schalter schaltet sie wieder aus.
        sense(AblaufR.string.ablauf_guide_voice).performClick()
        awaitMain { !runBlocking { settings.cueSettings.first() }.speakPhases }
        stopBreathing()
    }

    /**
     * Prüfstand (Paket 3, R1; nur im Debug-Build, die Release-APK hat ein leeres Gegenstück): Im Kopf des Vollbilds öffnet ein
     * Knopf die Varianten der Atemfigur; eine Wahl wirkt sofort auf die laufende Figur ([benchLook] → `LocalSessionLook`) und
     * ändert keine Einstellung (nur im Speicher). Am Ende wieder die Vorgabe: Der Prüfstand gilt für den ganzen Prozess.
     */
    @Test
    fun `Pruefstand - Wahl wirkt sofort und nur im Speicher`() {
        show()
        breatheBriefly()
        val before = runBlocking { settings.sessionDisplay.first() to settings.cueSettings.first() }
        try {
            node(hasContentDescription(text(R.string.bench_open)) and hasClickAction()).performClick()
            idle()
            node(hasText(text(R.string.bench_hold_color)) and hasClickAction()).performClick()
            node(hasText(text(R.string.bench_ember_arc)) and hasClickAction()).performClick()
            idle()
            assertEquals(SessionLook(hold = HoldShape.COLOR, ember = EmberShape.ARC), benchLook)
            assertEquals(before, runBlocking { settings.sessionDisplay.first() to settings.cueSettings.first() })
            node(hasText(text(R.string.bench_hold_glow)) and hasClickAction()).performClick()
            node(hasText(text(R.string.bench_ember_disc)) and hasClickAction()).performClick()
            idle()
            assertEquals(SessionLook(), benchLook)
            closeSheet()
            stopBreathing()
        } finally {
            // Der Prüfstand gilt für den ganzen Prozess: Scheitert eine Prüfung oben, liefen sonst alle folgenden Tests mit dem Bogen.
            resetBench()
        }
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

    /**
     * Bewegungstest für das Band (R3, Paket 4): Kurve mit Stift in Box 4-4-4-4. Zwischen zwei Bildern 100 ms auseinander zieht
     * das Band weiter (die Lage im Atemzug wächst um 100 ms von 16 s) – auch im Halten, wo der Füllstand steht: Das Plateau
     * läuft durch den festen Lichtpunkt, statt dass die Figur wie „hängt“ dasteht. Die Lage kommt aus dem Takt der angepassten
     * Übung im Plan (W2).
     */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `Kurve mit Stift - das Band laeuft weiter, auch im Halten`() {
        runBlocking { settings.setBreathFormName(BreathFormStyle.CURVE_PEN.name) }
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val drawn = mutableListOf<BreathFormState>()
        rule.setContent { CompositionLocalProvider(LocalFormProbe provides { drawn += it }) { App() } }
        idle()
        // Erst ohne selbstlaufende Uhr starten: Sonst hält der Test die endlose Bild-Uhr der Figur an.
        rule.mainClock.autoAdvance = false
        rule.runOnUiThread {
            notes.start(engine, SessionPlanFactory.breath(box, null, CueSettings(), false, MeditationConfig()), null)
            engine.skipCountdown()
        }
        fun frame(): BreathFormState {
            rule.mainClock.advanceTimeByFrame()
            rule.waitForIdle()
            rule.onRoot().captureToImage()
            return drawn.last()
        }
        // Eine Sekunde ins Einatmen: Füllstand und Band steigen bzw. ziehen weiter.
        advance(1_000L)
        frame()
        val inA = frame()
        rule.mainClock.advanceTimeBy(FRAME_GAP_MS)
        val inB = frame()
        assertTrue("Einatmen steigt: ${inA.fraction} → ${inB.fraction}", inB.fraction > inA.fraction)
        // 100 ms und ein, zwei Bilder (das Aufnehmen läuft ein Bild weiter) von 16 s.
        val bandMs = (inB.cycleProgress - inA.cycleProgress) * BOX_CYCLE_MS
        assertTrue("Band zieht etwa 100 ms von 16 s weiter: $bandMs ms", bandMs in FRAME_GAP_MS.toFloat()..FRAME_GAP_MS + BAND_SLACK_MS)
        // Halten voll: Der Füllstand steht, das Band läuft weiter.
        advance(4_000L)
        frame()
        val holdA = frame()
        rule.mainClock.advanceTimeBy(FRAME_GAP_MS)
        val holdB = frame()
        assertEquals(PhaseType.HOLD_FULL, holdA.phase)
        assertEquals("Halten steht", holdA.fraction, holdB.fraction, 0.0001f)
        val plateauMs = (holdB.cycleProgress - holdA.cycleProgress) * BOX_CYCLE_MS
        assertTrue("Plateau zieht durch den Punkt: $plateauMs ms", plateauMs in FRAME_GAP_MS.toFloat()..FRAME_GAP_MS + BAND_SLACK_MS)
        rule.mainClock.autoAdvance = true
    }

    /**
     * Einstellungen (Scheibe 7 P1, RN-11, RN-57): Ein Schalter wirkt im Ablauf („Was als Nächstes kommt“, Schlüssel von 2.11;
     * seit der Entscheidung 2026-12-02 ab Werk aus, der Schalter schaltet es ein).
     * Aus Mehr geöffnet, nennt Zurück Mehr und öffnet es wieder (NF6). „Logbuch leeren …“ fragt erst nach: „Vorher in eine
     * Datei sichern“ leert nichts und führt zur Sicherung (Zurück zu Einstellungen); erst „Leeren“ leert, die Zeile geht.
     */
    @Test
    fun `Einstellungen - Schalter wirkt beim Atmen, Zurueck oeffnet Mehr, Leeren fragt erst nach`() {
        show()
        val next = hasText(text(AblaufR.string.ablauf_next, "").trim(), substring = true)
        breatheBriefly()
        node(next).assertDoesNotExist()
        stopBreathing()
        openEinstellungen()
        node(hasContentDescription(text(EinstellungenR.string.einst_back_more)) and hasClickAction()).assertExists()
        assertEquals(1, depth())
        node(hasText(text(EinstellungenR.string.einst_next)) and isToggleable()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { settings.sessionDisplay.first().showNextPhase } }
        // Zurück öffnet Mehr wieder (NF6).
        back()
        node(hasText(text(RaumR.string.raum_more_settings)) and hasClickAction()).assertExists()
        closeSheet()
        breatheBriefly()
        node(next).assertExists()
        stopBreathing()
        // „Logbuch leeren …“: „Vorher in eine Datei sichern“ leert nichts und öffnet die Sicherung über den Einstellungen.
        openEinstellungen()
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

    /**
     * Stimmen (Scheibe 7 P2, RN-33, RN-33b): aus den Einstellungen (Ebene 2, „Zurück zu Einstellungen“) lädt „Laden“ nur, die
     * Wahl bleibt; aus „Klang & Stimme“ der Stille ist eine geladene Stimme gleich gewählt („Laden = Wählen“), Zurück heißt
     * „Zurück zu Klang und Stimme“ und öffnet das Blatt wieder. Keine Seite schließt sich von selbst.
     */
    @Test
    fun `Stimmen - aus Einstellungen ohne Wahl, aus der Stille Laden gleich Waehlen, Zurueck je Herkunft`() {
        show()
        openEinstellungen()
        node(hasText(text(EinstellungenR.string.einst_voices)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
        assertEquals(2, depth())
        node(hasContentDescription(text(EinstellungenR.string.stimmen_back_settings)) and hasClickAction()).assertExists()
        node(hasContentDescription(text(EinstellungenR.string.stimmen_load, "Eva", EVA_MB)) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertEquals(VoiceDownloadState.Downloaded, voiceStates.value["eva"])
        assertNull(runBlocking { settings.neuralVoiceId.first() })
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
        back()
        closeSheet()
        // Aus „Klang & Stimme“ der Stille: Laden wählt, Zurück öffnet das Blatt wieder.
        openStille()
        node(hasContentDescription(text(AblaufR.string.stille_sound_spoken, ""), substring = true) and hasClickAction()).performClick()
        idle()
        node(hasContentDescription(text(AblaufR.string.stille_voice_get), substring = true) and hasClickAction()).performScrollTo().performClick()
        idle()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
        node(hasContentDescription(text(EinstellungenR.string.stimmen_back_stille)) and hasClickAction()).assertExists()
        node(hasContentDescription(text(EinstellungenR.string.stimmen_load, "Miro", MIRO_MB)) and hasClickAction()).performScrollTo().performClick()
        idle()
        rule.waitUntil(WAIT_MS) { runBlocking { settings.neuralVoiceId.first() } == "miro" }
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StimmenRoute"))
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("StilleRoute"))
        node(hasText(text(AblaufR.string.stille_sound)) and isHeading()).assertExists()
    }

    /**
     * Erinnerung (Scheibe 7 P2, RN-34, RN-54): ab Werk aus, Uhrzeit gesperrt; eine Abend-Erinnerung um 21:00 steht ab den
     * Einstellungen in fünf Tipps (K10 ≤ 6: Erinnerung, Schalter, Uhrzeit, Stunde, OK); die Einstellungen nennen sie danach.
     */
    @Test
    fun `Erinnerung - Abend in hoechstens sechs Tipps ab den Einstellungen`() {
        show()
        openEinstellungen()
        var taps = 0
        fun tap(matcher: SemanticsMatcher) {
            node(matcher).performScrollTo().performClick()
            idle()
            taps++
        }
        tap(hasText(text(EinstellungenR.string.einst_reminder)) and hasClickAction())
        assertTrue(nav.currentDestination?.route.orEmpty().contains("ErinnerungRoute"))
        assertEquals(2, depth())
        val time = hasContentDescription(text(EinstellungenR.string.erinnerung_time_button_spoken, "8:00 Uhr")) and hasClickAction()
        node(time).assertIsNotEnabled()
        tap(hasText(text(EinstellungenR.string.erinnerung_switch)) and isToggleable())
        rule.waitUntil(WAIT_MS) { runBlocking { settings.reminderSettings.first().enabled } }
        tap(time)
        tap(hasText("21") and hasClickAction())
        tap(hasText(text(EinstellungenR.string.uhrzeit_ok)) and hasClickAction())
        rule.waitUntil(WAIT_MS) { runBlocking { settings.reminderSettings.first().minuteOfDay } == EVENING * 60 }
        assertTrue("K10: höchstens sechs Tipps, waren $taps", taps <= 6)
        back()
        assertTrue(nav.currentDestination?.route.orEmpty().contains("EinstellungenRoute"))
        node(hasText(text(EinstellungenR.string.einst_reminder_daily, "21:00"), substring = true)).assertExists()
    }

    /**
     * Sicherung und Über (Scheibe 7 P3, RN-35, RN-55b, RN-55c, RN-36): Meins › „Als Datei sichern“ (Zurück zu Meins), Logbuch ›
     * „Vorher als Datei sichern ›“ obenauf (Zurück zum Logbuch, nichts geleert), Mehr › „Über Atemkraft“ (Ebene 1, Zurück öffnet
     * Mehr wieder), Einstellungen › „Über Atemkraft“ › „Begriffe“ legt sich obenauf (Lese-Pfad, Zurück zu Über, dann zu
     * Einstellungen).
     */
    @Test
    fun `Sicherung und Ueber - Zurueck je Herkunft, Begriffe ueber Ueber`() {
        show()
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

    /** − bzw. + der Zeile [label] im Blatt „Anpassen“. */
    private fun step(label: String, more: Boolean) {
        val name = text(if (more) TafelR.string.tafel_adjust_more else TafelR.string.tafel_adjust_less, label)
        rule.onAllNodes(hasContentDescription(name) and hasClickAction()).onLast().performScrollTo().performClick()
        idle()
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

    /** Öffnet in „Alle Übungen“ das Blatt „Filtern und ordnen“ (die Liste scrollt bis zur Zeile). */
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

    /** ▶ an der Zeile [name] in „Alle Übungen“ (die Liste scrollt bis dorthin). */
    private fun startFromList(name: String) {
        val play = hasContentDescription(text(DesignR.string.v3_row_start, name)) and hasClickAction()
        rule.onNode(hasScrollToNodeAction()).performScrollToNode(play)
        node(play).performClick()
        idle()
    }

    /** „Lieber nur Stille“ im Raum: die Seite „Stille einrichten“ (Ebene 1). */
    private fun openStille() {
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
        const val COUNTDOWN_MS = 3_000L

        const val POLL_MS = 10L

        /** Etwas mehr als die 5 s ohne Berührung, nach denen die Ruhe kommt (`AtemMotion.FlowIdle`). */
        const val CALM_MS = 5_500L
        const val SLACK_MS = 2_000L

        const val MINUTE_MS = 60_000L

        /** Etwas mehr als die 90 s, die der Bildschirm am Ende höchstens wach bleibt (`AblaufViewModel.END_AWAKE_MS`). */
        const val END_AWAKE_MS = 91_000L

        /** So lange darf das Lesen der gespeicherten Wahl (DataStore auf IO) dauern. */
        const val WAIT_MS = 5_000L

        /** So oft würfelt der Test höchstens neu, bis ein anderes Muster des Tages dasteht. */
        const val REROLLS = 10

        /** Länger als eine Minute geatmet: Das Ende kommt ins Logbuch. */
        const val RUN_MS = 70_000L

        /** Abstand zweier Bilder im Bewegungstest. */
        const val FRAME_GAP_MS = 100L

        /** Box 4-4-4-4: ein Atemzug in Millisekunden (für das Band der Kurve mit Stift). */
        const val BOX_CYCLE_MS = 16_000f

        /** Spielraum des Bands zwischen zwei Bildern: das Bild, das das Aufnehmen weiterläuft, und das Raster der Bild-Uhr. */
        const val BAND_SLACK_MS = 50f

        /** Länger als die Ruhe des Auto-Speicherns (800 ms). */
        const val AUTO_SAVE_WAIT_MS = 1_000L

        /** Ein Halten leer von 2 auf 9 s: über 8 s, also intensiv. */
        const val INTENSE_STEPS = 7

        /** Größe der Stimmen Eva und Miro im Katalog (MiB, abgerundet). */
        const val EVA_MB = 25
        const val MIRO_MB = 64

        /** So weit scrollt der Test im Zonen-Blatt (mehr, als es hat: dann bis ans Ende). */
        const val SHEET_SCROLL_PX = 10_000f

        /** Eine Muster-Id, die es nicht gibt. */
        const val MISSING_ID = 999L
    }
}
