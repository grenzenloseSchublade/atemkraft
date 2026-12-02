package app.atemkraft.ui.einstellungen

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.atemkraft.data.FakeLogbookDao
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.local.LogEntryEntity
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.ui.components.v3.BreathFormStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Die Einstellungen v3 schreiben dieselben Schlüssel wie 2.11 (Release unverändert, eine Wahl gilt in beiden
 * Oberflächen): Jeder Schalter ändert genau seinen Schlüssel und keinen anderen. Der Hinweis nach einer beschädigten
 * Einstellungsdatei gilt erst mit „Verstanden“ als gemeldet (RN-42), „Logbuch leeren“ leert nur das Logbuch. Die
 * Nachfrage vor dem Leeren (RN-57) prüft `RaumNavigationTest` in :app.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EinstellungenViewModelTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var store: DataStore<Preferences>
    private lateinit var settings: SettingsRepository
    private val dao = FakeLogbookDao()

    /** Hält die ViewModels, damit [tearDown] sie vor dem Zurücksetzen von `Dispatchers.Main` beendet. */
    private val owners = ViewModelStore()
    private var made = 0

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        store = PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "settings.preferences_pb") }
        settings = SettingsRepository(store)
    }

    @After
    fun tearDown() {
        owners.clear()
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    private fun newViewModel(): EinstellungenViewModel {
        val factory = viewModelFactory { initializer { EinstellungenViewModel(settings, LogbookRepository(dao)) } }
        return ViewModelProvider.create(owners, factory)["vm${made++}", EinstellungenViewModel::class]
    }

    @Test
    fun `jeder Schalter schreibt genau seinen Schluessel von 2_11`() = runBlocking {
        val vm = newViewModel()
        val cases: List<Pair<String, () -> Unit>> = listOf(
            "breath_form_name" to { vm.setForm(BreathFormStyle.LIGHT_PEBBLE) },
            "session_dark" to { vm.setDark(true) },
            "cue_haptics" to { vm.setHaptics(false) },
            "cue_speak_phases" to { vm.setVoice(true) },
            "sound_mode_name" to { vm.setSoundMode(SoundMode.CONTINUOUS) },
            "transition_emphasis_name" to { vm.setTransition(TransitionEmphasis.STRONG) },
            "tone_volume_name" to { vm.setVolume(ToneVolume.QUIET) },
            "cue_haptic_wave" to { vm.setHapticWave(true) },
            "med_gong_long" to { vm.setGongLong(false) },
            "session_auto_calm" to { vm.setAutoCalm(false) },
            "show_session_seconds" to { vm.setShowSeconds(false) },
            "show_next_phase" to { vm.setShowNext(false) },
            "show_session_progress" to { vm.setShowProgress(false) },
            "session_afterglow" to { vm.setAfterglow(false) },
            "med_auto_calm" to { vm.setStillnessCalm(false) },
            "med_show_progress" to { vm.setStillnessRing(false) },
            "med_show_time" to { vm.setStillnessTime(false) },
            "session_silence_after" to { vm.setSilenceAfter(true) },
            "show_safety_warning" to { vm.setShowSafety(false) },
            "feeling_prompt" to { vm.setAskFeeling(false) },
            "show_streak" to { vm.setShowStreak(true) },
        )
        cases.forEach { (key, toggle) ->
            val before = snapshot()
            toggle()
            val after = withTimeout(WAIT_MS) { store.data.first { it.asMap() != before.asMap() } }
            val changed = (before.asMap().keys + after.asMap().keys).filter { before.asMap()[it] != after.asMap()[it] }.map { it.name }.toSet()
            assertEquals("Schalter für $key", setOf(key), changed)
        }
        // Und die Seite zeigt, was gespeichert ist.
        val shown = withTimeout(WAIT_MS) { vm.state.first { it.showStreak && !it.display.showSeconds && !it.askFeeling } }
        assertEquals(BreathFormStyle.LIGHT_PEBBLE, shown.form)
        assertTrue(shown.display.silenceAfter)
        // „Führen mit · Ton“ aus und wieder an behält „Dauerton“ (nicht zurück auf „Töne“).
        assertEquals(SoundMode.CONTINUOUS, shown.cues.soundMode)
        vm.setTone(false)
        withTimeout(WAIT_MS) { vm.state.first { it.cues.soundMode == SoundMode.OFF } }
        vm.setTone(true)
        assertEquals(SoundMode.CONTINUOUS, withTimeout(WAIT_MS) { vm.state.first { it.cues.soundMode != SoundMode.OFF } }.cues.soundMode)
    }

    @Test
    fun `der Hinweis nach beschaedigter Datei bleibt bis Verstanden`() = runBlocking {
        store.edit { it[longPreferencesKey("settings_reset_at")] = RESET_AT }
        val vm = newViewModel()
        withTimeout(WAIT_MS) { vm.state.first { it.resetPending } }
        // Zeigen allein meldet nichts (2.11 meldete schon beim Zeigen): Der Hinweis steht beim nächsten Besuch wieder.
        delay(SETTLE_MS)
        assertTrue(settings.settingsResetPending.first())
        assertTrue(newViewModel().let { again -> withTimeout(WAIT_MS) { again.state.first { it.resetPending } }.resetPending })
        vm.acknowledgeReset()
        withTimeout(WAIT_MS) { vm.state.first { !it.resetPending } }
        assertEquals(RESET_AT, snapshot()[longPreferencesKey("settings_reset_seen_at")])
    }

    @Test
    fun `Logbuch leeren leert nur das Logbuch`() = runBlocking {
        dao.rows += LogEntryEntity(id = 1, exerciseId = "resonanz", exerciseName = "Resonanz-Atmung", family = null, startedAtEpochMs = 1L, durationMs = 120_000L, roundsCompleted = 6)
        dao.rows += LogEntryEntity(id = 2, exerciseId = "box-4-4-4-4", exerciseName = "Box-Atmung", family = null, startedAtEpochMs = 2L, durationMs = 120_000L, roundsCompleted = 8)
        settings.setShowStreak(true)
        settings.setExerciseMarked("resonanz", marked = true)
        val vm = newViewModel()
        withTimeout(WAIT_MS) { vm.state.first { it.logCount == 2 } }
        vm.clearLog()
        withTimeout(WAIT_MS) { vm.state.first { it.logCount == 0 } }
        assertTrue(dao.rows.isEmpty())
        assertTrue(settings.showStreak.first())
        assertEquals(setOf("resonanz"), settings.markedExercises.first())
    }

    private suspend fun snapshot(): Preferences = store.data.first()

    private companion object {
        const val WAIT_MS = 5_000L
        const val SETTLE_MS = 200L
        const val RESET_AT = 42L
    }
}
