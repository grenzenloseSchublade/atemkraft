package app.atemkraft

import android.app.NotificationManager
import android.content.Intent
import android.os.Looper
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.PlaybackService
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.SessionPlanFactory
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.raum.RaumViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import app.atemkraft.feature.ablauf.R as AblaufR
import app.atemkraft.feature.raum.R as RaumR

/**
 * Einstiege nach dem Umschalten (Phase 5, P5-2, docs/spec/v3-migration.md §4): Jeder Weg von außen landet im Atemraum,
 * mit der echten [AtemkraftApplication] (echter `AppContainer`, echter Kern [app.atemkraft.playback.engine.adapter.EngineRuntime])
 * und der echten [MainActivity] – Launcher, die Shortcuts „Resonanz-Atmung“, „Stille“ und „Zuletzt geübt“ (der
 * dynamische Shortcut mit seinem echten Intent), die Erinnerung (dieselbe Aktion `OPEN_LAST`, gebaut wie im
 * `ReminderJobService`) und der Tipp auf die Sitzungs-Benachrichtigung (`ACTION_OPEN_SESSION`, beim Start und als neuer
 * Intent). Jeder Zielzustand übersteht das Neuerstellen der Activity (Drehen), ohne dass der Einstieg ein zweites Mal wirkt.
 * Ersetzt für die Einstiege, was `TabNavigationTest` für 2.11 prüfte (navigation §6).
 */
@RunWith(RobolectricTestRunner::class)
// S-56: alle Einstiege auch auf der untersten lokal vorhandenen Plattform (API 28): Intents, Shortcuts, PendingIntent der
// Erinnerung und der Benachrichtigung; API 26 erst nach Q3 (Download außerhalb der Prüfsummen).
@Config(qualifiers = TestMatrix.A54_QUALIFIERS, sdk = [28, 35])
class EinstiegeTest {

    @get:Rule
    val rule = createEmptyComposeRule()

    private val app: AtemkraftApplication get() = ApplicationProvider.getApplicationContext()
    private val container get() = app.container
    private val open = mutableListOf<ActivityScenario<MainActivity>>()

    @Before
    fun setUp() {
        // Der Raum soll hinter dem Erststart stehen (der hat seinen eigenen Fall in RaumNavigationTest), ohne Logbuch.
        runBlocking {
            container.settingsRepository.dismissWelcome()
            container.logbookRepository.clear()
        }
    }

    @After
    fun tearDown() {
        open.forEach { it.close() }
        if (container.sessionRunning()) rule.runOnUiThread { container.sessionEngine.engine.discard() }
    }

    /**
     * Jeder Einstieg von außen als Tabelle (SEC-PLAT-02): Launcher, die Shortcuts „Resonanz-Atmung“, „Stille“ und „Zuletzt
     * geübt“, die Erinnerung und die Sitzungs-Benachrichtigung landen im Atemraum und überstehen das Neuerstellen der Activity.
     * Ein Fehlschlag nennt den Einstieg; die Benachrichtigung zuletzt, weil sie den Kern laufen lässt.
     */
    @Test
    fun `Jeder Einstieg landet im Raum und uebersteht das Neuerstellen`() {
        einstieg("Launcher") { launcher() }
        einstieg("Shortcut Resonanz-Atmung") { shortcutResonanz() }
        einstieg("Shortcut Stille") { shortcutStille() }
        einstieg("Zuletzt geübt und Erinnerung") { zuletztUndErinnerung() }
        einstieg("Benachrichtigung der laufenden Übung") { benachrichtigung() }
    }

    /** Ein Einstieg der Tabelle; seine Activities schließen danach, ein Fehlschlag nennt ihn. */
    private fun einstieg(name: String, block: () -> Unit) {
        try {
            block()
        } catch (e: Throwable) {
            throw AssertionError("Einstieg „$name“: ${e.message}", e)
        } finally {
            open.toList().forEach(::close)
        }
    }

    /** Launcher: der Raum mit seiner Form, keine Tab-Leiste von 2.11; nach dem Drehen derselbe Raum. */
    private fun launcher() {
        val scenario = launch(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
        awaitRaum(scenario)
        rule.onAllNodes(beginForm()).onFirst().assertExists()
        rule.onNode(hasText(text(RaumR.string.raum_last_gone, NAME_GONE), substring = true)).assertDoesNotExist()
        scenario.recreate()
        awaitRaum(scenario)
        rule.onAllNodes(beginForm()).onFirst().assertExists()
    }

    /** Shortcut „Resonanz-Atmung“: Sie steht als Form im Raum (von außen gewählt, ohne Grund der Tageszeit), auch nach dem Drehen. */
    private fun shortcutResonanz() {
        val scenario = launch(shortcutIntent(AppShortcut.RESONANCE))
        val raum = awaitRaum(scenario)
        await { raum.state.value.suggestion?.key == AppShortcut.RESONANCE_EXERCISE_ID }
        assertEquals("", raum.state.value.reason)
        rule.onNode(hasContentDescription(text(RaumR.string.raum_form_begin, "Resonanz-Atmung", ""), substring = true) and hasClickAction()).assertExists()
        scenario.recreate()
        val again = awaitRaum(scenario)
        assertEquals(AppShortcut.RESONANCE_EXERCISE_ID, again.state.value.suggestion?.key)
    }

    /** Shortcut „Stille“ (Kennung „meditation“): Stille einrichten (RN-23); nach dem Drehen bleibt die Seite offen. */
    private fun shortcutStille() {
        val scenario = launch(shortcutIntent(AppShortcut.MEDITATION))
        awaitNode(hasText(text(AblaufR.string.stille_intro)))
        scenario.recreate()
        awaitNode(hasText(text(AblaufR.string.stille_intro)))
    }

    /**
     * „Zuletzt geübt“ und die Erinnerung (beide `OPEN_LAST`): Zuletzt geübt war ein Muster, das es nicht mehr gibt – der Raum
     * sagt es einmal (RN-42) und zeigt die Übung davor als Form (und unter „Zuletzt“). Der Launcher allein sagt es nicht. Der Shortcut ist der
     * echte dynamische Shortcut, den die App aus dem Logbuch pflegt.
     */
    private fun zuletztUndErinnerung() {
        runBlocking {
            container.logbookRepository.append(SessionLogEntry(exerciseId = "box-4-4-4-4", exerciseName = "Box-Atmung", family = null, startedAtEpochMs = 1_000L, durationMs = 120_000L, roundsCompleted = 8))
            container.logbookRepository.append(SessionLogEntry(exerciseId = "muster-99", exerciseName = NAME_GONE, family = null, startedAtEpochMs = 2_000L, durationMs = 300_000L, roundsCompleted = 30))
        }
        await { ShortcutManagerCompat.getDynamicShortcuts(app).any { it.shortLabel == "Box-Atmung" } }
        val shortcut = ShortcutManagerCompat.getDynamicShortcuts(app).single { it.shortLabel == "Box-Atmung" }.intent
        assertEquals(AppShortcut.LAST.action, shortcut.action)

        val gone = hasText(text(RaumR.string.raum_last_gone, NAME_GONE))
        val fromShortcut = launch(shortcut)
        awaitRaum(fromShortcut)
        awaitNode(gone)
        // Die Form zeigt die Übung davor („Zuletzt“ steht seit 2026-12-05 im Blatt „Unter der Form“).
        rule.onNode(hasText("Box-Atmung", substring = true)).assertExists()
        fromShortcut.recreate()
        awaitNode(gone)
        close(fromShortcut)

        // Die Erinnerung baut ihren Intent wie ReminderJobService (feste Aktion, keine Daten, frische Aufgabe).
        val reminder = Intent(app.openLastAction)
            .setClass(app, app.launchActivity)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        val fromReminder = launch(reminder)
        awaitRaum(fromReminder)
        awaitNode(gone)
        close(fromReminder)

        // Gegenprobe: Über den Launcher sagt der Raum es nicht.
        val plain = launch(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
        awaitRaum(plain)
        rule.onNode(hasText(text(RaumR.string.raum_how_are_you))).assertExists()
        rule.onNode(gone).assertDoesNotExist()
    }

    /**
     * Tipp auf die Sitzungs-Benachrichtigung (`ACTION_OPEN_SESSION`) bei laufendem Kern: Ohne ihn öffnet die App den Raum mit
     * der Mini-Leiste, mit ihm das Vollbild – beim Start einer neuen Activity, als neuer Intent und nach dem Drehen.
     */
    private fun benachrichtigung() {
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val plan = SessionPlanFactory.breath(box, null, CueSettings(), false, MeditationConfig())
        val runtime = container.sessionEngine
        // Pausiert: Der echte Kern steht, das Bild ist ruhig (keine Uhr im Test, die ihn weiterzählt).
        rule.runOnUiThread {
            runtime.notes.start(runtime.engine, plan, null)
            runtime.engine.skipCountdown()
            runtime.engine.pause()
        }
        assertTrue(container.sessionRunning())
        val fullscreen = hasContentDescription(text(AblaufR.string.ablauf_resume_spoken))

        val plain = launch(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER))
        awaitRaum(plain)
        rule.onNode(fullscreen).assertDoesNotExist()
        // Neuer Intent an die offene Activity (die Benachrichtigung startet mit SINGLE_TOP).
        plain.onActivity { InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(it, sessionIntent()) }
        awaitNode(fullscreen)
        close(plain)

        val fromNotification = launch(sessionIntent())
        awaitNode(fullscreen)
        fromNotification.recreate()
        awaitNode(fullscreen)
    }

    /**
     * „Beenden“ in der Benachrichtigung beendet nie mit einem Tipp (G4, Entscheidung 2026-12-02): Die Aktion öffnet die App
     * (`ACTION_ASK_STOP`, kein Dienst), die pausiert und „Wirklich beenden?“ fragt; „Weiter atmen“ setzt fort. Ein Stopp als
     * Dienst-Aktion (ältere Benachrichtigung) pausiert nur. Mit echtem Dienst, echter Benachrichtigung und echtem Kern.
     */
    @Test
    fun `Beenden in der Benachrichtigung pausiert und fragt`() {
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val plan = SessionPlanFactory.breath(box, null, CueSettings(), false, MeditationConfig())
        val runtime = container.sessionEngine
        rule.runOnUiThread {
            runtime.notes.start(runtime.engine, plan, null)
            runtime.engine.skipCountdown()
        }
        val service = Robolectric.buildService(PlaybackService::class.java, Intent(app, PlaybackService::class.java)).create().startCommand(0, 1)
        shadowOf(Looper.getMainLooper()).idle()
        val manager = app.getSystemService(NotificationManager::class.java)
        val stop = shadowOf(manager).allNotifications.single().actions.single { it.title == text(R.string.action_stop) }
        val pending = shadowOf(stop.actionIntent)
        assertTrue("„Beenden“ öffnet die App, statt im Dienst zu beenden", pending.isActivityIntent)
        assertEquals(PlaybackService.ACTION_ASK_STOP, pending.savedIntent.action)
        assertTrue((runtime.engine.state.value as EngineState.Active).paused.not())

        // Die App öffnet mit der Frage, der Lauf ist pausiert; „Weiter atmen“ setzt fort, nichts ist beendet.
        launch(pending.savedIntent)
        awaitNode(hasText(text(AblaufR.string.ablauf_ask_stop_title)))
        assertTrue((runtime.engine.state.value as EngineState.Active).paused)
        rule.onNode(hasText(text(AblaufR.string.ablauf_ask_stop_continue)) and hasClickAction()).performClick()
        await { (runtime.engine.state.value as? EngineState.Active)?.paused == false }
        rule.onNode(hasText(text(AblaufR.string.ablauf_ask_stop_title))).assertDoesNotExist()

        // Ein Stopp als Dienst-Aktion (ältere Benachrichtigung, MediaSession) pausiert nur.
        service.withIntent(Intent(app, PlaybackService::class.java).setAction(LEGACY_STOP)).startCommand(0, 2)
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue((runtime.engine.state.value as EngineState.Active).paused)
        service.destroy()
    }

    private fun shortcutIntent(shortcut: AppShortcut): Intent = Intent(shortcut.action).setClass(app, MainActivity::class.java)

    /** Wie `PlaybackService.buildNotification`: explizit, feste Aktion, SINGLE_TOP. */
    private fun sessionIntent(): Intent = Intent(app, MainActivity::class.java)
        .setAction(PlaybackService.ACTION_OPEN_SESSION)
        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)

    private fun launch(intent: Intent): ActivityScenario<MainActivity> {
        // ActivityScenario startet explizit; die Klasse setzen, wo der Intent sie (wie MAIN) noch nicht trägt.
        val explicit = if (intent.component == null) Intent(intent).setClass(app, MainActivity::class.java) else intent
        return ActivityScenario.launch<MainActivity>(explicit).also { open += it }
    }

    private fun close(scenario: ActivityScenario<MainActivity>) {
        scenario.close()
        open -= scenario
    }

    /** Das ViewModel des Raums der Activity (dasselbe, das die Schale nutzt); wartet, bis der Raum geladen ist. */
    private fun awaitRaum(scenario: ActivityScenario<MainActivity>): RaumViewModel {
        lateinit var raum: RaumViewModel
        scenario.onActivity { raum = ViewModelProvider(it, container.raumViewModelFactory())[RaumViewModel::class.java] }
        await { raum.state.value.welcomeKnown && raum.state.value.suggestion != null }
        rule.waitForIdle()
        return raum
    }

    private fun awaitNode(matcher: SemanticsMatcher) {
        await { rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Wartet auf Room und DataStore (eigene Threads) und lässt dazwischen den Main-Looper laufen. */
    private fun await(condition: () -> Boolean) {
        val until = System.currentTimeMillis() + WAIT_MS
        while (!condition()) {
            check(System.currentTimeMillis() < until) { "Zustand nicht erreicht" }
            shadowOf(Looper.getMainLooper()).idle()
            rule.waitForIdle()
            Thread.sleep(POLL_MS)
        }
    }

    /** Die Form des Raums: „<Übung> beginnen, <Dauer>“. */
    private fun beginForm(): SemanticsMatcher = hasContentDescription(text(RaumR.string.raum_form_begin, "", "").trim(), substring = true) and hasClickAction()

    private fun text(id: Int, vararg args: Any): String = app.getString(id, *args)

    private companion object {
        const val NAME_GONE = "Mein Abend"

        /** Dienst-Aktion „Beenden“ älterer Benachrichtigungen (`PlaybackService`, privat): pausiert seit G4 nur. */
        const val LEGACY_STOP = "app.atemkraft.action.SESSION_STOP"
        const val WAIT_MS = 5_000L
        const val POLL_MS = 10L
    }
}
