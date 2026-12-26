package app.atemkraft.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.lang.reflect.Modifier

/**
 * CODE-07 „Daten überleben Migration“ für die Einstellungen: Stände bis 1.6.5 speicherten
 * Enums als ordinal-Index, davor den Ton als Schalter `cue_sound`. Eine stille Fehl-Migration
 * setzte Ton-Modus, Zäsur oder Lautstärke zurück. Dazu eingefroren (docs/spec/v3-migration.md §1):
 * die Schlüssel der Datei `settings` und die Standardwerte, die eine leere Datei ergibt.
 */
class SettingsMigrationTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @After
    fun tearDown() {
        storeScope.cancel()
    }

    @Test
    fun `Einstellungen aus alten Versionen gelten weiter, Schreiben stellt auf Namen um`() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "settings.preferences_pb") }
        // Stand vor 1.6.6: Ton per Schalter aus, Zäsur und Lautstärke als ordinal-Index.
        store.edit {
            it[booleanPreferencesKey("cue_sound")] = false
            it[intPreferencesKey("transition_emphasis")] = TransitionEmphasis.STRONG.ordinal
            it[intPreferencesKey("tone_volume")] = ToneVolume.QUIET.ordinal
        }
        val settings = SettingsRepository(store)
        val old = settings.cueSettings.first()
        assertEquals(SoundMode.OFF, old.soundMode)
        assertEquals(TransitionEmphasis.STRONG, old.transition)
        assertEquals(ToneVolume.QUIET, old.volume)

        // Neu gesetzt steht der Wert unter seinem Namen, der ordinal-Key ist weg; der Rest bleibt.
        store.edit { it[intPreferencesKey("sound_mode")] = SoundMode.CUES.ordinal }
        assertEquals(SoundMode.CUES, settings.cueSettings.first().soundMode)
        settings.setSoundMode(SoundMode.CONTINUOUS)
        settings.setToneVolume(ToneVolume.LOUD)
        val prefs = store.data.first()
        assertEquals("CONTINUOUS", prefs[stringPreferencesKey("sound_mode_name")])
        assertNull(prefs[intPreferencesKey("sound_mode")])
        assertNull(prefs[intPreferencesKey("tone_volume")])
        val now = settings.cueSettings.first()
        assertEquals(Triple(SoundMode.CONTINUOUS, TransitionEmphasis.STRONG, ToneVolume.LOUD), Triple(now.soundMode, now.transition, now.volume))
    }

    @Test
    fun `Schluessel und Standardwerte der Einstellungen eingefroren`() = runBlocking {
        val keys = listOf("app.atemkraft.data.SettingsRepository\$Keys", "app.atemkraft.data.SettingsRepositoryKt")
            .flatMap { Class.forName(it).declaredFields.toList() }
            .filter { Modifier.isStatic(it.modifiers) && Preferences.Key::class.java.isAssignableFrom(it.type) }
            .map { field ->
                field.isAccessible = true
                (field.get(null) as Preferences.Key<*>).name
            }
        assertEquals(FROZEN_KEYS, keys.sorted())

        val store = PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "settings.preferences_pb") }
        val defaults = SettingsRepository(store).exportSettings(builtInIds = emptyList())
        assertEquals(FROZEN_DEFAULTS, PatternBackup.encode(PatternBackupFile(exportedAtEpochMs = 0, patterns = emptyList(), settings = defaults)))

        // Serie gestrichen (E8): Ein gespeichertes „Serie zeigen“ wird beim Öffnen gelöscht, der Rest bleibt.
        val old = preferencesOf(booleanPreferencesKey("show_streak") to true, booleanPreferencesKey("show_safety_warning") to false)
        assertTrue(SettingsRepository.DropStreak.shouldMigrate(old))
        val migrated = SettingsRepository.DropStreak.migrate(old)
        assertEquals(mapOf("show_safety_warning" to false), migrated.asMap().mapKeys { it.key.name })
        assertFalse(SettingsRepository.DropStreak.shouldMigrate(migrated))

        // Box in Minuten: Runden einmal umgerechnet (15 × 16 s = 4 min; mit 8 s Halten 15 × 24 s = 6 min), 8 war die Vorgabe.
        suspend fun boxMinutes(rounds: Int, hold: Int? = null): Int? {
            val dur = intPreferencesKey("iv_box-4-4-4-4_dur")
            val before = preferencesOf(dur to rounds).toMutablePreferences()
            hold?.let { before[intPreferencesKey("iv_box-4-4-4-4_hold")] = it }
            assertTrue(SettingsRepository.BoxInMinutes.shouldMigrate(before))
            val after = SettingsRepository.BoxInMinutes.migrate(before)
            assertFalse(SettingsRepository.BoxInMinutes.shouldMigrate(after))
            return after[dur]
        }
        assertEquals(listOf(4, 6, 1, null), listOf(boxMinutes(15), boxMinutes(15, hold = 8), boxMinutes(1), boxMinutes(8)))
    }

    private companion object {
        /** Alle Schlüssel der Datei `settings`, sortiert; dazu je Übung `iv_<id>_{dur,in,hold,ex,still}`. */
        val FROZEN_KEYS = listOf(
            "box_in_minutes", "breath_form_name", "cue_haptic_wave", "cue_haptics", "cue_sound", "cue_speak_phases", "display_defaults_v3", "feeling_prompt", "marked_exercises",
            "med_auto_calm", "med_body_scan", "med_breath_before", "med_gong_interval", "med_gong_long", "med_interval_on",
            "med_minutes", "med_mode", "med_mode_name", "med_neural_voice", "med_show_progress", "med_show_time",
            "med_sleep_ending", "med_speech", "med_start_end_gong", "notification_asked", "own_collection",
            "own_history_weeks_open", "reminder_days", "reminder_enabled", "reminder_minute", "safety_acknowledged",
            "safety_acknowledged_ids", "session_afterglow", "session_auto_calm", "session_dark", "session_silence_after",
            "settings_reset_at", "settings_reset_seen_at", "show_next_phase", "show_safety_warning",
            "show_session_progress", "show_session_seconds", "sound_mode", "sound_mode_name", "tone_volume",
            "tone_volume_name", "transition_emphasis", "transition_emphasis_name", "welcome_dismissed",
        )

        /**
         * Eine leere Datei ergibt diese Werte (in der Form der Sicherung). Seit 3.0 (Entscheidung 2026-12-02) sind
         * Sekunden, „Als Nächstes“ und Fortschritt beim Atmen ab Werk aus; 2.11 behält seine Werte über
         * `LegacyDisplayDefaults` (Marke `display_defaults_v3`, `UpgradeFromV211Test`).
         */
        val FROZEN_DEFAULTS = """
            {
                "format": "atemkraft-muster",
                "version": 2,
                "exportedAtEpochMs": 0,
                "patterns": [],
                "logbook": [],
                "marked": [],
                "settings": {
                    "soundMode": "CUES",
                    "transition": "MEDIUM",
                    "volume": "MEDIUM",
                    "haptics": true,
                    "hapticWave": false,
                    "speakPhases": false,
                    "gongLong": true,
                    "showSafetyWarning": true,
                    "showNextPhase": false,
                    "showProgress": false,
                    "showSeconds": false,
                    "autoCalm": true,
                    "silenceAfter": false,
                    "afterglow": true,
                    "meditationAutoCalm": true,
                    "meditationShowProgress": true,
                    "meditationShowTime": true,
                    "meditationMode": "TIMED",
                    "meditationMinutes": 10,
                    "meditationStartEndGong": true,
                    "meditationInterval": false,
                    "meditationSpeech": false,
                    "meditationBreathBefore": 0,
                    "meditationBodyScan": false,
                    "meditationSleepEnding": false,
                    "gongIntervalMinutes": 5,
                    "askFeeling": null,
                    "adjustments": {}
                }
            }
        """.trimIndent()
    }
}
