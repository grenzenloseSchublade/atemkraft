package app.atemkraft.data

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.atemkraft.domain.BREATH_BEFORE_MAX_MINUTES
import app.atemkraft.domain.BreathFormNames
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.GONG_INTERVAL_DEFAULT_MINUTES
import app.atemkraft.domain.GONG_INTERVAL_MAX_MINUTES
import app.atemkraft.domain.GONG_INTERVAL_MIN_MINUTES
import app.atemkraft.domain.MEDITATION_MAX_MINUTES
import app.atemkraft.domain.MEDITATION_MIN_MINUTES
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.OwnCollection
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.VoiceCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.DayOfWeek

/** Uhrzeit der Erinnerung im Raster [ReminderSettings.STEP_MINUTES] und innerhalb eines Tages. */
internal fun reminderMinute(minuteOfDay: Int): Int {
    val step = ReminderSettings.STEP_MINUTES
    return (minuteOfDay / step * step).coerceIn(0, ReminderSettings.MINUTES_PER_DAY - step)
}

/**
 * Zeitpunkt (Epoch-ms), zu dem eine beschädigte Einstellungsdatei durch eine leere ersetzt wurde.
 * Ohne Cloud-Backup gibt es keine Rettung der alten Werte; die Marke hält den Vorfall wenigstens
 * fest – ohne Logcat (SEC-PRIV-03), abrufbar über [SettingsRepository.resetAfterCorruptionAt].
 */
private val CORRUPTION_RESET_AT = longPreferencesKey("settings_reset_at")

/** [CORRUPTION_RESET_AT] des Zurücksetzens, das die Einstellungen schon einmal gemeldet haben. */
private val CORRUPTION_RESET_SEEN = longPreferencesKey("settings_reset_seen_at")

/**
 * Marke: Die Vorgaben der Anzeige beim Atmen sind auf 3.0 umgestellt ([SettingsRepository.LegacyDisplayDefaults]),
 * einmal je Installation. Steht sie, läuft die Umstellung nie wieder.
 */
private val DISPLAY_DEFAULTS_V3 = booleanPreferencesKey("display_defaults_v3")

/** Marke: Die gespeicherte Dauer der Box-Atmung steht in Minuten ([SettingsRepository.BoxInMinutes]), einmal je Installation. */
private val BOX_IN_MINUTES = booleanPreferencesKey("box_in_minutes")

/**
 * Ein Zurücksetzen ist zu melden, solange es noch nicht gemeldet wurde: Die Marke bleibt als
 * Vermerk stehen, gemeldet wird sie nur einmal (je beschädigter Datei).
 */
internal fun resetNoticePending(resetAt: Long?, seenAt: Long?): Boolean = resetAt != null && resetAt != seenAt

/**
 * Beschädigte settings.preferences_pb (CorruptionException): Statt bei jedem Start abzustürzen,
 * beginnt die App mit Standardwerten und vermerkt das ([CORRUPTION_RESET_AT]). Logbuch und
 * gespeicherte Muster liegen in Room und bleiben unberührt.
 */
internal val settingsCorruptionHandler = ReplaceFileCorruptionHandler<Preferences> {
    mutablePreferencesOf(CORRUPTION_RESET_AT to System.currentTimeMillis())
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    corruptionHandler = settingsCorruptionHandler,
    produceMigrations = { listOf(SettingsRepository.LegacyDisplayDefaults, SettingsRepository.DropStreak, SettingsRepository.BoxInMinutes) },
)

/**
 * Enum über seinen Namen lesen (CODE-05). Bis 1.6.5 stand der ordinal-Index unter [legacy];
 * dieser Wert gilt weiter, bis die Einstellung das nächste Mal gesetzt wird. Unbekannt = null.
 */
private inline fun <reified E : Enum<E>> Preferences.enumOf(key: Preferences.Key<String>, legacy: Preferences.Key<Int>): E? {
    val byName = this[key]?.let { name -> enumValues<E>().firstOrNull { it.name == name } }
    return byName ?: this[legacy]?.let { enumValues<E>().getOrNull(it) }
}

/** Enum unter seinem Namen speichern und den alten ordinal-Key entfernen (siehe [enumOf]). */
private fun MutablePreferences.putEnum(key: Preferences.Key<String>, legacy: Preferences.Key<Int>, value: Enum<*>) {
    this[key] = value.name
    remove(legacy)
}

/**
 * Die App nutzt den einen DataStore „settings“ ([Context.dataStore]). Tests geben einen eigenen
 * Speicher mit, damit Hintergrund-Aufräumarbeiten der App (z. B. [dropUnknownNeuralVoice] beim
 * Start) nicht in ihre Daten schreiben.
 */
class SettingsRepository(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.dataStore)

    // Enums stehen unter ihrem Namen (…_name); die Int-Keys ohne Endung sind die ordinal-Werte
    // bis 1.6.5 und werden nur noch gelesen. Enum-Konstanten deshalb nie umbenennen.
    private object Keys {
        val SOUND = booleanPreferencesKey("cue_sound") // alt, nur für Migration
        val SOUND_MODE = stringPreferencesKey("sound_mode_name")
        val SOUND_MODE_ORDINAL = intPreferencesKey("sound_mode")
        val TRANSITION = stringPreferencesKey("transition_emphasis_name")
        val TRANSITION_ORDINAL = intPreferencesKey("transition_emphasis")
        val VOLUME = stringPreferencesKey("tone_volume_name")
        val VOLUME_ORDINAL = intPreferencesKey("tone_volume")
        val HAPTICS = booleanPreferencesKey("cue_haptics")
        val HAPTIC_WAVE = booleanPreferencesKey("cue_haptic_wave") // Vibration als Welle statt Impulsen
        val SPEAK_PHASES = booleanPreferencesKey("cue_speak_phases") // Stimme sagt die Phasen an
        val SHOW_SAFETY = booleanPreferencesKey("show_safety_warning")
        val SAFETY_ACK = booleanPreferencesKey("safety_acknowledged") // alt (bis 2.5): einmal für alle, wird entfernt
        val SAFETY_ACK_IDS = stringSetPreferencesKey("safety_acknowledged_ids") // je Übung bestätigt
        val SHOW_NEXT = booleanPreferencesKey("show_next_phase")
        val SHOW_PROGRESS = booleanPreferencesKey("show_session_progress")
        val SHOW_SECONDS = booleanPreferencesKey("show_session_seconds")
        val AUTO_CALM = booleanPreferencesKey("session_auto_calm")
        val SILENCE_AFTER = booleanPreferencesKey("session_silence_after")
        val AFTERGLOW = booleanPreferencesKey("session_afterglow")
        val BREATH_FORM = stringPreferencesKey("breath_form_name") // Atemfigur der neuen Oberfläche (Enum-Name, seit v3-Vorschau)
        val SESSION_DARK = booleanPreferencesKey("session_dark") // „Beim Atmen dunkel“, ab Werk aus (seit v3-Vorschau)
        val MED_AUTO_CALM = booleanPreferencesKey("med_auto_calm")
        val MED_SHOW_PROGRESS = booleanPreferencesKey("med_show_progress")
        val MED_SHOW_TIME = booleanPreferencesKey("med_show_time")
        val MED_MODE = stringPreferencesKey("med_mode_name")
        val MED_MODE_ORDINAL = intPreferencesKey("med_mode")
        val MED_MINUTES = intPreferencesKey("med_minutes")
        val MED_START_END_GONG = booleanPreferencesKey("med_start_end_gong")
        val MED_INTERVAL_ON = booleanPreferencesKey("med_interval_on") // Tab-Wahl: Intervall an
        val MED_GONG_INTERVAL = intPreferencesKey("med_gong_interval") // Einstellung: X Minuten
        val MED_SPEECH = booleanPreferencesKey("med_speech")
        val MED_BREATH_BEFORE = intPreferencesKey("med_breath_before") // „Vorher atmen“, Minuten, 0 = aus
        val MED_BODY_SCAN = booleanPreferencesKey("med_body_scan") // Anleitung „Body-Scan“ (seit v2.12)
        val MED_SLEEP_ENDING = booleanPreferencesKey("med_sleep_ending") // Ende „Zum Einschlafen“ (seit v2.12)
        val MED_NEURAL_VOICE = stringPreferencesKey("med_neural_voice") // VoiceCatalog.id; leer = keine
        val MED_GONG_LONG = booleanPreferencesKey("med_gong_long") // Gong-Ausklang: lang (true)/kurz
        val MARKED_EXERCISES = stringSetPreferencesKey("marked_exercises") // Atemkreis „tut mir gut“
        val NOTIFICATION_ASKED = booleanPreferencesKey("notification_asked") // einmal gefragt (ab Android 13)
        val WELCOME_DISMISSED = booleanPreferencesKey("welcome_dismissed") // Willkommenskarte weggeklickt
        val HISTORY_WEEKS_OPEN = booleanPreferencesKey("own_history_weeks_open") // Verlauf im Tab „Eigene“: vier Wochen statt einer
        val OWN_COLLECTION = stringPreferencesKey("own_collection") // Tab „Eigene“: gewählte Sammlung (Enum-Name)
        val FEELING_PROMPT = booleanPreferencesKey("feeling_prompt") // „Befinden am Ende fragen“; fehlt = noch nie angeboten
        val REMINDER_ON = booleanPreferencesKey("reminder_enabled") // Erinnerung an/aus, Standard aus
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute") // Uhrzeit, Minuten nach Mitternacht
        val REMINDER_DAYS = stringSetPreferencesKey("reminder_days") // Wochentage als DayOfWeek-Namen
    }

    /**
     * Einmalige Umstellung der Vorgaben „Sekunden“, „Was als Nächstes kommt“ und „Fortschritt“ beim Atmen (Entscheidung
     * 2026-12-02): Seit 3.0 sind sie ab Werk aus; in 2.11 waren sie an. Eine bestehende Installation (die Datei trägt
     * schon Werte) bekommt für jeden dieser Schlüssel, der fehlt, den alten Wert „an“ ausdrücklich geschrieben – wer nie
     * etwas umgestellt hat, sieht nach dem Update dasselbe wie vorher. Gespeicherte Werte bleiben unberührt. Eine leere
     * Datei (neue Installation) bekommt nur die Marke. Grenze: Eine 2.11-Installation, die nie einen Wert schrieb, sieht
     * aus wie eine neue und bekommt die neuen Vorgaben (sie hat auch noch nie eine Sitzung beendet).
     */
    internal object LegacyDisplayDefaults : DataMigration<Preferences> {
        override suspend fun shouldMigrate(currentData: Preferences): Boolean = currentData[DISPLAY_DEFAULTS_V3] == null

        override suspend fun migrate(currentData: Preferences): Preferences {
            val prefs = currentData.toMutablePreferences()
            // Was ein Zurücksetzen nach beschädigter Datei schreibt, zählt nicht als Bestand: Es beginnt mit den Vorgaben.
            val installed = currentData.asMap().keys.any { it != CORRUPTION_RESET_AT && it != CORRUPTION_RESET_SEEN }
            if (installed) {
                listOf(Keys.SHOW_NEXT, Keys.SHOW_PROGRESS, Keys.SHOW_SECONDS).forEach { key -> if (prefs[key] == null) prefs[key] = true }
            }
            prefs[DISPLAY_DEFAULTS_V3] = true
            return prefs.toPreferences()
        }

        override suspend fun cleanUp() = Unit
    }

    /**
     * „Serie zeigen“ ist gestrichen (E8, Leitplanke 8: die App zählt, sie bewertet nicht): Der gespeicherte Schlüssel
     * `show_streak` (bis 3.0) wird beim Öffnen der Datei einmal gelöscht, damit kein Wert ohne Zweck liegen bleibt
     * (SEC-PRIV-04). Läuft nur, solange er da ist.
     */
    internal object DropStreak : DataMigration<Preferences> {
        private val SHOW_STREAK = booleanPreferencesKey("show_streak")

        override suspend fun shouldMigrate(currentData: Preferences): Boolean = SHOW_STREAK in currentData

        override suspend fun migrate(currentData: Preferences): Preferences = currentData.toMutablePreferences().apply { remove(SHOW_STREAK) }.toPreferences()

        override suspend fun cleanUp() = Unit
    }

    /**
     * Die Dauer der Box-Atmung zählt seit 3.0 in Minuten: Gespeicherte Runden werden einmal umgerechnet
     * ([boxRoundsToMinutes]), sonst würden aus 12 Runden 12 Minuten. Phasen und „Danach Stille“ bleiben. Läuft nach
     * [LegacyDisplayDefaults] (dessen Prüfung auf eine leere Datei die Marke nicht sehen darf).
     */
    internal object BoxInMinutes : DataMigration<Preferences> {
        private fun key(part: String) = intPreferencesKey("iv_${BOX_ID}_$part")

        override suspend fun shouldMigrate(currentData: Preferences): Boolean = currentData[BOX_IN_MINUTES] == null

        override suspend fun migrate(currentData: Preferences): Preferences {
            val prefs = currentData.toMutablePreferences()
            prefs[key("dur")]?.let { rounds ->
                val minutes = boxRoundsToMinutes(rounds, prefs[key("in")], prefs[key("hold")], prefs[key("ex")])
                if (minutes != null) prefs[key("dur")] = minutes else prefs.remove(key("dur"))
            }
            prefs[BOX_IN_MINUTES] = true
            return prefs.toPreferences()
        }

        override suspend fun cleanUp() = Unit
    }

    /**
     * Alle Flows lesen hierüber: Ein Lesefehler (IOException) liefert Standardwerte statt eines
     * Absturzes in der Composition; andere Fehler bleiben Fehler.
     */
    private val data: Flow<Preferences> = store.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    /** Wann die Einstellungen zuletzt wegen einer beschädigten Datei zurückgesetzt wurden; null = nie. */
    val resetAfterCorruptionAt: Flow<Long?> = data.map { it[CORRUPTION_RESET_AT] }

    /** true, solange das letzte Zurücksetzen noch nicht gemeldet ist ([acknowledgeSettingsReset]). */
    val settingsResetPending: Flow<Boolean> = data.map { resetNoticePending(it[CORRUPTION_RESET_AT], it[CORRUPTION_RESET_SEEN]) }

    /** Das Zurücksetzen ist gemeldet; die Marke selbst bleibt als Vermerk stehen. */
    suspend fun acknowledgeSettingsReset() {
        store.edit { prefs -> prefs[CORRUPTION_RESET_AT]?.let { prefs[CORRUPTION_RESET_SEEN] = it } }
    }

    /**
     * Übungs-Ids mit persönlicher Markierung („tut mir gut“, Atemkreis). Eine eigene Einschätzung
     * neben der Studienlage; sie ändert weder Reihenfolge noch Gruppen. Nur Kennungen, die bleiben:
     * eingebaute Übungen, gespeicherte Muster („muster-7“) und die Meditation – das entscheidet der
     * Aufrufer (`ExerciseRepository.isMarkable`); ein gelöschtes Muster nimmt seine Markierung mit.
     */
    val markedExercises: Flow<Set<String>> = data.map { it[Keys.MARKED_EXERCISES].orEmpty() }

    suspend fun setExerciseMarked(exerciseId: String, marked: Boolean) {
        store.edit { prefs ->
            val current = prefs[Keys.MARKED_EXERCISES].orEmpty()
            prefs[Keys.MARKED_EXERCISES] = if (marked) current + exerciseId else current - exerciseId
        }
    }

    /**
     * Wurde die Benachrichtigungs-Erlaubnis (ab Android 13) schon einmal erfragt? Die App fragt
     * genau einmal, wenn die erste Sitzung zu Ende ist – nicht vor dem ersten Atemzug und nie wieder
     * ungefragt danach (der Schalter der Erinnerung fragt selbst).
     */
    val notificationAsked: Flow<Boolean> = data.map { it[Keys.NOTIFICATION_ASKED] ?: false }

    suspend fun setNotificationAsked() {
        store.edit { it[Keys.NOTIFICATION_ASKED] = true }
    }

    /**
     * Wurde die Willkommenskarte im Atmen-Tab weggeklickt (Nutzer 2026-10-24)? Bis dahin steht sie
     * oben im Tab: Einstieg und Gesundheitshinweis vor der ersten Sitzung.
     */
    val welcomeDismissed: Flow<Boolean> = data.map { it[Keys.WELCOME_DISMISSED] ?: false }

    suspend fun dismissWelcome() {
        store.edit { it[Keys.WELCOME_DISMISSED] = true }
    }

    /**
     * Verlauf im Tab „Eigene“ aufgeklappt: vier Kalenderwochen statt einer (Nutzer 2026-10-31).
     * Eine Ansichtswahl dieses Geräts, nicht Teil der Sicherung; Standard zu.
     */
    val historyWeeksOpen: Flow<Boolean> = data.map { it[Keys.HISTORY_WEEKS_OPEN] ?: false }

    suspend fun setHistoryWeeksOpen(open: Boolean) {
        store.edit { it[Keys.HISTORY_WEEKS_OPEN] = open }
    }

    /**
     * Gewählte Sammlung im Tab „Eigene“ (Umschalter „Eigene Kreationen | Tut mir gut“, Nutzer
     * 2026-10-31), als Name von [OwnCollection]. Hat der Nutzer nie selbst gewählt (oder ist der Wert
     * unbekannt), steht „Tut mir gut“ vorn, sobald etwas markiert ist, sonst die Kreationen
     * (Eigentümer 2026-11-25: Die meisten bauen nie ein eigenes Muster und sahen zuerst eine leere
     * Sammlung). Ansichtswahl dieses Geräts, nicht Teil der Sicherung.
     */
    val ownCollection: Flow<OwnCollection> = data.map { prefs ->
        OwnCollection.entries.firstOrNull { it.name == prefs[Keys.OWN_COLLECTION] }
            ?: if (prefs[Keys.MARKED_EXERCISES].isNullOrEmpty()) OwnCollection.CREATIONS else OwnCollection.FAVORITES
    }

    suspend fun setOwnCollection(collection: OwnCollection) {
        store.edit { it[Keys.OWN_COLLECTION] = collection.name }
    }

    /**
     * „Befinden am Ende fragen“ (SEC-LEGAL-04): fehlt der Schlüssel, wurde die Antwortreihe noch nie
     * angeboten ([FeelingPrompt.UNSET]) – dann erscheint sie beim nächsten regulären Ende einmal mit dem
     * Hinweis, dass man sie abschalten kann, und [feelingOffered] setzt den Schalter auf an.
     */
    val feelingPrompt: Flow<FeelingPrompt> = data.map { prefs ->
        when (prefs[Keys.FEELING_PROMPT]) {
            null -> FeelingPrompt.UNSET
            true -> FeelingPrompt.ON
            false -> FeelingPrompt.OFF
        }
    }

    suspend fun setFeelingPrompt(enabled: Boolean) {
        store.edit { it[Keys.FEELING_PROMPT] = enabled }
    }

    /** Die Reihe wurde zum ersten Mal angeboten: Ab jetzt gilt der Schalter, Standard an. */
    suspend fun feelingOffered() {
        store.edit { prefs -> if (prefs[Keys.FEELING_PROMPT] == null) prefs[Keys.FEELING_PROMPT] = true }
    }

    /**
     * Lokale Erinnerung ([ReminderSettings]): Standard aus. Uhrzeit auf das Raster gezogen, Tage unter
     * ihren Namen (CODE-05); unbekannte Namen fallen weg, ohne Tag gilt jeder Tag.
     */
    val reminderSettings: Flow<ReminderSettings> = data.map { prefs ->
        val defaults = ReminderSettings()
        val days = prefs[Keys.REMINDER_DAYS]?.mapNotNull { name -> DayOfWeek.entries.firstOrNull { it.name == name } }?.toSet()
        ReminderSettings(
            enabled = prefs[Keys.REMINDER_ON] ?: defaults.enabled,
            minuteOfDay = prefs[Keys.REMINDER_MINUTE]?.let(::reminderMinute) ?: defaults.minuteOfDay,
            days = days?.takeIf { it.isNotEmpty() } ?: defaults.days,
        )
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        store.edit { it[Keys.REMINDER_ON] = enabled }
    }

    suspend fun setReminderMinute(minuteOfDay: Int) {
        store.edit { it[Keys.REMINDER_MINUTE] = reminderMinute(minuteOfDay) }
    }

    /** Wochentage der Erinnerung; eine leere Menge wird nicht gespeichert (mindestens ein Tag). */
    suspend fun setReminderDays(days: Set<DayOfWeek>) {
        if (days.isEmpty()) return
        store.edit { prefs -> prefs[Keys.REMINDER_DAYS] = days.map { it.name }.toSet() }
    }

    /**
     * Einstellungen für die Sicherung ([SettingsBackup]): nur, was auf jedem Gerät gleich gilt, mit den
     * Werten, die gerade gelten (auch Standardwerte); dazu die Anpassungen der eingebauten Übungen
     * [builtInIds]. Atemfigur und „Beim Atmen dunkel“ (neue Oberfläche) nur, wenn sie gesetzt sind.
     * Nicht: Stimme, Erinnerung, bestätigte Sicherheitshinweise, Gerätezustände.
     */
    suspend fun exportSettings(builtInIds: Collection<String>): SettingsBackup {
        val prefs = data.first()
        val cue = cueSettings.first()
        val display = sessionDisplay.first()
        val med = meditationDisplay.first()
        val config = meditationSettings.first()
        return SettingsBackup(
            soundMode = cue.soundMode.name,
            transition = cue.transition.name,
            volume = cue.volume.name,
            haptics = cue.haptics,
            hapticWave = cue.hapticWave,
            speakPhases = cue.speakPhases,
            gongLong = cue.gongLong,
            showSafetyWarning = safetySettings.first().showWarning,
            showNextPhase = display.showNextPhase,
            showProgress = display.showProgress,
            showSeconds = display.showSeconds,
            autoCalm = display.autoCalm,
            silenceAfter = display.silenceAfter,
            afterglow = display.afterglow,
            meditationAutoCalm = med.autoCalm,
            meditationShowProgress = med.showProgress,
            meditationShowTime = med.showTime,
            meditationMode = config.mode.name,
            meditationMinutes = config.minutes,
            meditationStartEndGong = config.startEndGong,
            meditationInterval = prefs[Keys.MED_INTERVAL_ON] ?: false,
            meditationSpeech = config.speech,
            meditationBreathBefore = config.breathBeforeMinutes,
            meditationBodyScan = config.bodyScan,
            meditationSleepEnding = config.sleepEnding,
            gongIntervalMinutes = gongIntervalOf(prefs),
            askFeeling = prefs[Keys.FEELING_PROMPT],
            adjustments = builtInIds.mapNotNull { id ->
                exerciseIntervals(id).first()?.let { own ->
                    // Nur an der Box steht die Einheit: Bis 2.12 zählte ihre Dauer Runden.
                    id to own.toBackup().let { if (id == BOX_ID && it.duration != null) it.copy(durationUnit = PatternBackupOverrides.UNIT_MINUTES) else it }
                }
            }.toMap(),
            // Nur, wenn gesetzt (neue Oberfläche): Sonst bleibt die Datei die von 2.12 (Release unverändert).
            breathForm = prefs[Keys.BREATH_FORM]?.takeIf { it in BreathFormNames.all },
            sessionDark = prefs[Keys.SESSION_DARK],
        )
    }

    /**
     * Übernimmt eine schon geprüfte Sicherung ([PatternBackup.decode]): jedes vorhandene Feld ersetzt
     * die Einstellung, ein fehlendes lässt sie stehen. Enum-Namen, die es nicht gibt, hat die
     * Prüfung schon verworfen. Atemfigur und „Beim Atmen dunkel“ seit 3.0 immer (ein unbekannter Figur-Name fällt weg).
     */
    suspend fun importSettings(backup: SettingsBackup) {
        store.edit { prefs ->
            backup.soundMode?.let { n -> SoundMode.entries.firstOrNull { it.name == n } }?.let { prefs.putEnum(Keys.SOUND_MODE, Keys.SOUND_MODE_ORDINAL, it) }
            backup.transition?.let { n -> TransitionEmphasis.entries.firstOrNull { it.name == n } }?.let { prefs.putEnum(Keys.TRANSITION, Keys.TRANSITION_ORDINAL, it) }
            backup.volume?.let { n -> ToneVolume.entries.firstOrNull { it.name == n } }?.let { prefs.putEnum(Keys.VOLUME, Keys.VOLUME_ORDINAL, it) }
            backup.meditationMode?.let { n -> MeditationMode.entries.firstOrNull { it.name == n } }?.let { prefs.putEnum(Keys.MED_MODE, Keys.MED_MODE_ORDINAL, it) }
            backup.haptics?.let { prefs[Keys.HAPTICS] = it }
            backup.hapticWave?.let { prefs[Keys.HAPTIC_WAVE] = it }
            backup.speakPhases?.let { prefs[Keys.SPEAK_PHASES] = it }
            backup.gongLong?.let { prefs[Keys.MED_GONG_LONG] = it }
            backup.showSafetyWarning?.let { prefs[Keys.SHOW_SAFETY] = it }
            backup.showNextPhase?.let { prefs[Keys.SHOW_NEXT] = it }
            backup.showProgress?.let { prefs[Keys.SHOW_PROGRESS] = it }
            backup.showSeconds?.let { prefs[Keys.SHOW_SECONDS] = it }
            backup.autoCalm?.let { prefs[Keys.AUTO_CALM] = it }
            backup.silenceAfter?.let { prefs[Keys.SILENCE_AFTER] = it }
            backup.afterglow?.let { prefs[Keys.AFTERGLOW] = it }
            backup.meditationAutoCalm?.let { prefs[Keys.MED_AUTO_CALM] = it }
            backup.meditationShowProgress?.let { prefs[Keys.MED_SHOW_PROGRESS] = it }
            backup.meditationShowTime?.let { prefs[Keys.MED_SHOW_TIME] = it }
            backup.meditationMinutes?.let { prefs[Keys.MED_MINUTES] = it.coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES) }
            backup.meditationStartEndGong?.let { prefs[Keys.MED_START_END_GONG] = it }
            backup.meditationInterval?.let { prefs[Keys.MED_INTERVAL_ON] = it }
            backup.meditationSpeech?.let { prefs[Keys.MED_SPEECH] = it }
            backup.meditationBreathBefore?.let { prefs[Keys.MED_BREATH_BEFORE] = it.coerceIn(0, BREATH_BEFORE_MAX_MINUTES) }
            backup.meditationBodyScan?.let { prefs[Keys.MED_BODY_SCAN] = it }
            backup.meditationSleepEnding?.let { prefs[Keys.MED_SLEEP_ENDING] = it }
            backup.gongIntervalMinutes?.let { prefs[Keys.MED_GONG_INTERVAL] = it.coerceIn(GONG_INTERVAL_MIN_MINUTES, GONG_INTERVAL_MAX_MINUTES) }
            // „showStreak“ alter Dateien bleibt ungelesen: Die Serie gibt es nicht mehr (E8).
            backup.askFeeling?.let { prefs[Keys.FEELING_PROMPT] = it }
            backup.breathForm?.takeIf { it in BreathFormNames.all }?.let { prefs[Keys.BREATH_FORM] = it }
            backup.sessionDark?.let { prefs[Keys.SESSION_DARK] = it }
        }
        backup.adjustments.forEach { (id, o) -> setExerciseIntervals(id, o.toIntervals()) }
    }

    /** Fügt Markierungen „Tut mir gut“ hinzu (Sicherung zusammenführen); vorhandene bleiben. */
    suspend fun addMarkedExercises(ids: Set<String>) {
        if (ids.isEmpty()) return
        store.edit { prefs -> prefs[Keys.MARKED_EXERCISES] = prefs[Keys.MARKED_EXERCISES].orEmpty() + ids }
    }

    /** Gong-Ausklang: true = voller/langer Ausklang (~7 s), false = kürzer (~5 s). Standard: lang. */
    private fun gongLongOf(prefs: Preferences): Boolean = prefs[Keys.MED_GONG_LONG] ?: true

    val gongLong: Flow<Boolean> = data.map { gongLongOf(it) }

    suspend fun setGongLong(long: Boolean) {
        store.edit { it[Keys.MED_GONG_LONG] = long }
    }

    /**
     * Aktive neuronale Stimme ([VoiceCatalog]-Id); null = keine gewählt. Eine gespeicherte Id, die
     * nicht mehr im Katalog steht (GLaDOS bis 1.5.1), zählt als keine Wahl: Die Anleitung nutzt dann
     * die Sprachausgabe des Geräts. Bereinigt wird sie über [dropUnknownNeuralVoice].
     */
    val neuralVoiceId: Flow<String?> = data.map { prefs ->
        prefs[Keys.MED_NEURAL_VOICE]?.takeIf { VoiceCatalog.byId(it) != null }
    }

    /** Entfernt eine gespeicherte Stimmen-Id, die nicht mehr im Katalog steht; true, wenn eine entfernt wurde. */
    suspend fun dropUnknownNeuralVoice(): Boolean {
        var dropped = false
        store.edit { prefs ->
            val id = prefs[Keys.MED_NEURAL_VOICE]
            if (id != null && VoiceCatalog.byId(id) == null) {
                prefs.remove(Keys.MED_NEURAL_VOICE)
                dropped = true
            }
        }
        return dropped
    }

    suspend fun setNeuralVoiceId(voiceId: String?) {
        store.edit { prefs ->
            if (voiceId == null) prefs.remove(Keys.MED_NEURAL_VOICE) else prefs[Keys.MED_NEURAL_VOICE] = voiceId
        }
    }

    /** Länge des Intervall-Gongs (Minuten): in Einstellungen wählbar; Standard [GONG_INTERVAL_DEFAULT_MINUTES].
     *  Alt-Werte unter [GONG_INTERVAL_MIN_MINUTES] (frühere „kein Intervall = 0“-Semantik) fallen auf den Standard zurück. */
    private fun gongIntervalOf(prefs: Preferences): Int = prefs[Keys.MED_GONG_INTERVAL]
        ?.takeIf { it >= GONG_INTERVAL_MIN_MINUTES }
        ?.coerceAtMost(GONG_INTERVAL_MAX_MINUTES)
        ?: GONG_INTERVAL_DEFAULT_MINUTES

    val gongIntervalMin: Flow<Int> = data.map { gongIntervalOf(it) }

    suspend fun setGongIntervalMin(minutes: Int) {
        store.edit { it[Keys.MED_GONG_INTERVAL] = minutes.coerceIn(GONG_INTERVAL_MIN_MINUTES, GONG_INTERVAL_MAX_MINUTES) }
    }

    val sessionDisplay: Flow<SessionDisplay> = data.map { prefs ->
        val defaults = SessionDisplay()
        SessionDisplay(
            showNextPhase = prefs[Keys.SHOW_NEXT] ?: defaults.showNextPhase,
            showProgress = prefs[Keys.SHOW_PROGRESS] ?: defaults.showProgress,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: defaults.showSeconds,
            autoCalm = prefs[Keys.AUTO_CALM] ?: defaults.autoCalm,
            silenceAfter = prefs[Keys.SILENCE_AFTER] ?: defaults.silenceAfter,
            afterglow = prefs[Keys.AFTERGLOW] ?: defaults.afterglow,
        )
    }

    /**
     * Atemfigur der neuen Oberfläche (Mehr › Einstellungen › Atemfigur, Entscheidung 2026-12-01): der
     * Enum-Name der Figur aus `:core:designsystem`, null = nie gewählt (dann die Glut-Welle). Die Daten
     * kennen die Figuren nicht (nur ihre Namen, [BreathFormNames]); ein unbekannter Name gilt in der Oberfläche als nicht
     * gewählt. In der Sicherung, wenn gesetzt (seit Scheibe 7, [SettingsBackup.breathForm]).
     */
    val breathFormName: Flow<String?> = data.map { it[Keys.BREATH_FORM] }

    suspend fun setBreathFormName(name: String) {
        store.edit { it[Keys.BREATH_FORM] = name }
    }

    /**
     * „Beim Atmen dunkel“ (neue Oberfläche, Entscheidung 2026-12-01): ab Werk aus. In der Sicherung, wenn gesetzt (seit
     * Scheibe 7, [SettingsBackup.sessionDark]).
     */
    val sessionDark: Flow<Boolean> = data.map { it[Keys.SESSION_DARK] ?: false }

    suspend fun setSessionDark(enabled: Boolean) {
        store.edit { it[Keys.SESSION_DARK] = enabled }
    }

    val cueSettings: Flow<CueSettings> = data.map { prefs ->
        val mode = prefs.enumOf<SoundMode>(Keys.SOUND_MODE, Keys.SOUND_MODE_ORDINAL)
            ?: if (prefs[Keys.SOUND] == false) SoundMode.OFF else SoundMode.CUES // Migration
        CueSettings(
            soundMode = mode,
            haptics = prefs[Keys.HAPTICS] ?: true,
            hapticWave = prefs[Keys.HAPTIC_WAVE] ?: false,
            speakPhases = prefs[Keys.SPEAK_PHASES] ?: false,
            transition = prefs.enumOf<TransitionEmphasis>(Keys.TRANSITION, Keys.TRANSITION_ORDINAL)
                ?: TransitionEmphasis.MEDIUM,
            volume = prefs.enumOf<ToneVolume>(Keys.VOLUME, Keys.VOLUME_ORDINAL) ?: CueSettings().volume,
            gongLong = gongLongOf(prefs),
        )
    }

    val safetySettings: Flow<SafetySettings> = data.map { prefs ->
        SafetySettings(
            showWarning = prefs[Keys.SHOW_SAFETY] ?: true,
            acknowledgedIds = prefs[Keys.SAFETY_ACK_IDS].orEmpty(),
        )
    }

    suspend fun setSoundMode(mode: SoundMode) {
        store.edit { it.putEnum(Keys.SOUND_MODE, Keys.SOUND_MODE_ORDINAL, mode) }
    }

    suspend fun setTransitionEmphasis(emphasis: TransitionEmphasis) {
        store.edit { it.putEnum(Keys.TRANSITION, Keys.TRANSITION_ORDINAL, emphasis) }
    }

    suspend fun setToneVolume(volume: ToneVolume) {
        store.edit { it.putEnum(Keys.VOLUME, Keys.VOLUME_ORDINAL, volume) }
    }

    suspend fun setHaptics(enabled: Boolean) {
        store.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setHapticWave(enabled: Boolean) {
        store.edit { it[Keys.HAPTIC_WAVE] = enabled }
    }

    suspend fun setSpeakPhases(enabled: Boolean) {
        store.edit { it[Keys.SPEAK_PHASES] = enabled }
    }

    suspend fun setShowSafetyWarning(enabled: Boolean) {
        store.edit { it[Keys.SHOW_SAFETY] = enabled }
    }

    /**
     * Der Sicherheitshinweis wurde bestätigt, [key] aus [SafetySettings.keyOf] (Übung, bei Mustern
     * mit ihrer Folge). Die frühere Bestätigung „einmal für alle“ zählt nicht mehr: Wer den Hinweis
     * abgeschaltet hat, bestätigt jede intensive Übung einmal neu – lieber einmal zu oft als ein
     * fremder Hinweis, der nie erscheint.
     */
    suspend fun acknowledgeSafety(key: String) {
        store.edit { prefs ->
            prefs[Keys.SAFETY_ACK_IDS] = prefs[Keys.SAFETY_ACK_IDS].orEmpty() + key
            prefs.remove(Keys.SAFETY_ACK)
        }
    }

    /**
     * Vergisst alle Bestätigungen der Übung [exerciseId] – jede Fassung ihrer Folge und den alten
     * Schlüssel ohne Folge (ein gelöschtes Muster, `SavedPatternsRepository.delete`).
     */
    suspend fun forgetSafety(exerciseId: String) {
        store.edit { prefs ->
            val kept = prefs[Keys.SAFETY_ACK_IDS].orEmpty().filterNot { it == exerciseId || it.startsWith(exerciseId + SafetySettings.KEY_SEPARATOR) }
            prefs[Keys.SAFETY_ACK_IDS] = kept.toSet()
        }
    }

    suspend fun setShowNextPhase(enabled: Boolean) {
        store.edit { it[Keys.SHOW_NEXT] = enabled }
    }

    suspend fun setShowProgress(enabled: Boolean) {
        store.edit { it[Keys.SHOW_PROGRESS] = enabled }
    }

    suspend fun setShowSeconds(enabled: Boolean) {
        store.edit { it[Keys.SHOW_SECONDS] = enabled }
    }

    suspend fun setAutoCalm(enabled: Boolean) {
        store.edit { it[Keys.AUTO_CALM] = enabled }
    }

    suspend fun setSilenceAfter(enabled: Boolean) {
        store.edit { it[Keys.SILENCE_AFTER] = enabled }
    }

    suspend fun setAfterglow(enabled: Boolean) {
        store.edit { it[Keys.AFTERGLOW] = enabled }
    }

    val meditationDisplay: Flow<MeditationDisplay> = data.map { prefs ->
        val defaults = MeditationDisplay()
        MeditationDisplay(
            autoCalm = prefs[Keys.MED_AUTO_CALM] ?: defaults.autoCalm,
            showProgress = prefs[Keys.MED_SHOW_PROGRESS] ?: defaults.showProgress,
            showTime = prefs[Keys.MED_SHOW_TIME] ?: defaults.showTime,
        )
    }

    suspend fun setMeditationAutoCalm(enabled: Boolean) {
        store.edit { it[Keys.MED_AUTO_CALM] = enabled }
    }

    suspend fun setMeditationShowProgress(enabled: Boolean) {
        store.edit { it[Keys.MED_SHOW_PROGRESS] = enabled }
    }

    suspend fun setMeditationShowTime(enabled: Boolean) {
        store.edit { it[Keys.MED_SHOW_TIME] = enabled }
    }

    // Angepasste Phasenlängen je Übung (dynamische Keys pro Übungs-Id). Das Muster des Tages
    // wird bewusst nicht persistiert (konstante Id, Inhalt wechselt täglich) – das entscheidet
    // aber der Aufrufer, hier landen nur stabile Übungs-Ids.
    private fun ivKey(exerciseId: String, part: String) = intPreferencesKey("iv_${exerciseId}_$part")

    /** Teil „Danach Stille“ einer Anpassung (seit v2.12); gehört nicht zum Muster ([clearPatternIntervals]). */
    private val silencePart = "still"

    /** Teile einer Anpassung: Dauer, Phasen, „Danach Stille“. */
    private val ivParts = listOf("dur", "in", "hold", "ex", silencePart)

    /** Gespeicherte Session-Anpassung der Übung; null = nie angepasst. */
    fun exerciseIntervals(exerciseId: String): Flow<IntervalOverrides?> = data.map { prefs ->
        val duration = prefs[ivKey(exerciseId, "dur")]
        val inhale = prefs[ivKey(exerciseId, "in")]
        val hold = prefs[ivKey(exerciseId, "hold")]
        val exhale = prefs[ivKey(exerciseId, "ex")]
        val silence = prefs[ivKey(exerciseId, silencePart)]
        if (duration == null && inhale == null && hold == null && exhale == null && silence == null) {
            null
        } else {
            IntervalOverrides(duration = duration, inhale = inhale, hold = hold, exhale = exhale, silence = silence)
        }
    }

    /** Speichert die Anpassung der Übung; ein Feld null löscht seinen gespeicherten Wert. */
    suspend fun setExerciseIntervals(exerciseId: String, overrides: IntervalOverrides) {
        store.edit { prefs ->
            fun put(part: String, value: Int?) {
                if (value != null) prefs[ivKey(exerciseId, part)] = value else prefs.remove(ivKey(exerciseId, part))
            }
            put("dur", overrides.duration)
            put("in", overrides.inhale)
            put("hold", overrides.hold)
            put("ex", overrides.exhale)
            put(silencePart, overrides.silence)
        }
    }

    /**
     * Vorgabe „Danach Stille“ in Minuten für Blatt „Anpassen“ (Detailseite und Editor): 0, wenn
     * „Danach in die Stille“ aus ist, sonst die Dauer des Tabs Meditation.
     */
    val silenceAfterDefault: Flow<Int> get() = combine(sessionDisplay, meditationSettings) { display, meditation ->
        if (display.silenceAfter) meditation.minutes else 0
    }

    /**
     * Setzt nur „Danach Stille“ der Übung (Muster-Editor, W4); Dauer und Phasen bleiben. null
     * löscht die eigene Wahl (dann gilt die Vorgabe aus den Einstellungen).
     */
    suspend fun setExerciseSilence(exerciseId: String, minutes: Int?) {
        store.edit { prefs ->
            if (minutes != null) prefs[ivKey(exerciseId, silencePart)] = minutes else prefs.remove(ivKey(exerciseId, silencePart))
        }
    }

    /** Gespeicherte Wahl „Danach Stille“ der Übung in Minuten; null = Vorgabe. */
    fun exerciseSilence(exerciseId: String): Flow<Int?> = data.map { prefs -> prefs[ivKey(exerciseId, silencePart)] }

    /** Löscht die ganze Anpassung der Übung (Reset auf der Detailseite, Muster gelöscht). */
    suspend fun clearExerciseIntervals(exerciseId: String) {
        store.edit { prefs -> ivParts.forEach { prefs.remove(ivKey(exerciseId, it)) } }
    }

    /**
     * Löscht nur, was das Muster selbst festlegt (Dauer, Phasen); „Danach Stille“ bleibt. Für ein
     * im Editor geändertes oder wiederhergestelltes eigenes Muster: Die Stille danach gehört nicht
     * zum Muster, sie fiele sonst beim ersten Auto-Speichern still weg.
     */
    suspend fun clearPatternIntervals(exerciseId: String) {
        store.edit { prefs -> ivParts.filterNot { it == silencePart }.forEach { prefs.remove(ivKey(exerciseId, it)) } }
    }

    /** Zuletzt gewählte Meditations-Einstellung (Modus, Dauer, Intervall-Gong, Sprache). */
    val meditationSettings: Flow<MeditationConfig> = data.map { prefs ->
        // Intervall an/aus ist die Tab-Wahl; die Länge X kommt aus der Einstellung.
        val intervalOn = prefs[Keys.MED_INTERVAL_ON] ?: false
        val intervalMin = gongIntervalOf(prefs)
        MeditationConfig(
            mode = prefs.enumOf<MeditationMode>(Keys.MED_MODE, Keys.MED_MODE_ORDINAL) ?: MeditationMode.TIMED,
            minutes = (prefs[Keys.MED_MINUTES] ?: 10).coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES),
            startEndGong = prefs[Keys.MED_START_END_GONG] ?: true,
            gongEveryMin = intervalMin.takeIf { intervalOn },
            speech = prefs[Keys.MED_SPEECH] ?: false,
            breathBeforeMinutes = (prefs[Keys.MED_BREATH_BEFORE] ?: 0).coerceIn(0, BREATH_BEFORE_MAX_MINUTES),
            bodyScan = prefs[Keys.MED_BODY_SCAN] ?: false,
            sleepEnding = prefs[Keys.MED_SLEEP_ENDING] ?: false,
        )
    }

    /** Speichert die Tab-Wahl (nicht die globale Intervall-Länge – die bleibt eine Einstellung). */
    suspend fun setMeditationConfig(config: MeditationConfig) {
        store.edit { prefs ->
            prefs.putEnum(Keys.MED_MODE, Keys.MED_MODE_ORDINAL, config.mode)
            prefs[Keys.MED_MINUTES] = config.minutes
            prefs[Keys.MED_START_END_GONG] = config.startEndGong
            prefs[Keys.MED_INTERVAL_ON] = config.gongEveryMin != null
            prefs[Keys.MED_SPEECH] = config.speech
            prefs[Keys.MED_BREATH_BEFORE] = config.breathBeforeMinutes.coerceIn(0, BREATH_BEFORE_MAX_MINUTES)
            prefs[Keys.MED_BODY_SCAN] = config.bodyScan
            prefs[Keys.MED_SLEEP_ENDING] = config.sleepEnding
        }
    }
}
