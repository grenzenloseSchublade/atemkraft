package app.atemkraft

import android.app.Application
import android.app.job.JobScheduler
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.lifecycle.DEFAULT_ARGS_KEY
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.PatternTransferService
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.local.AtemkraftDatabase
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.einstellungen.StimmenViewModel
import app.atemkraft.ui.meins.LogOpen
import app.atemkraft.ui.meins.LogbuchViewModel
import app.atemkraft.ui.meins.MarkedItem
import app.atemkraft.ui.meins.MeinsViewModel
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.tafel.TafelMeta
import app.atemkraft.ui.tafel.TafelSection
import app.atemkraft.ui.tafel.TafelUiState
import app.atemkraft.ui.tafel.TafelViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.DayOfWeek

/**
 * Upgrade 2.11 → 3.0 (docs/spec/v3-migration.md §3, CODE-07): Ein Datenstand, wie ihn 2.11.0 (versionCode 44) auf dem
 * Gerät hinterlässt, liegt an den echten Orten – `atemkraft.db` (Room-Schema 8, `upgrade/v2.11.0/atemkraft-v8.sql`),
 * `datastore/settings.preferences_pb` (`settings-v2.11.json`, Schlüssel wie 2.11 sie schreibt, Enums teils noch als
 * ordinal) und ein geladener Stimmen-Ordner unter `files/tts`. Gelesen wird über die echte Verdrahtung ([AppContainer])
 * und die Fabriken der v3-ViewModels: Nichts davon darf beim Update verloren gehen.
 *
 * Eigene [Application] (wie DatabaseMigrationTest): Der App-Start legt sonst einen Container an, bevor das Fixture liegt,
 * und hielte den DataStore „settings“ offen, während der Test ihn schreibt (zwei aktive DataStores auf einer Datei).
 *
 * Dazu alle Sicherungsdateien unter `core/data/src/test/resources/backup/` (als Test-Ressourcen eingebunden, keine
 * Kopie) durch den Import von 3.0: in diesen Stand ohne Dubletten und in einen leeren.
 */
@RunWith(RobolectricTestRunner::class)
// S-56: auch auf der untersten lokal vorhandenen Plattform (API 28); API 26 erst nach Q3 (Download außerhalb der Prüfsummen).
@Config(application = Application::class, sdk = [28, 35])
class UpgradeFromV211Test {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `Daten von 2_11 kommen in 3_0 vollstaendig an`() {
        writeDatabase()
        writeSettings()
        val voiceDir = writeVoice()

        forgetAppDataStore()
        val container = AppContainer(context)
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        fun <VM : ViewModel> vm(factory: ViewModelProvider.Factory, type: Class<VM>, key: String, args: Bundle? = null): VM {
            val extras = MutableCreationExtras(activity.defaultViewModelCreationExtras)
            if (args != null) extras[DEFAULT_ARGS_KEY] = args
            return ViewModelProvider.create(activity.viewModelStore, factory, extras)[key, type.kotlin]
        }

        // Meins: eigene Muster (das gespeicherte Tagesmuster als solches), „Tut mir gut“ samt Stille ∞, „Vier Wochen“.
        val meins = vm(container.meinsViewModelFactory(), MeinsViewModel::class.java, "meins")
        val view = await("Meins") { meins.state.value.view?.takeIf { it.patterns.size == 2 } }
        assertEquals(listOf("Abendwelle" to false, "Muster 4·2·6" to true), view.patterns.map { it.name to it.fromDaily })
        assertEquals(
            setOf(MarkedItem.Practice("resonanz", "Resonanz-Atmung"), MarkedItem.Practice("muster-1", "Abendwelle"), MarkedItem.Stillness(5, openEnded = true)),
            view.marked.toSet(),
        )
        assertEquals(listOf(5L, 4L), view.recent.map { it.id })
        assertTrue(meins.state.value.weeksOpen)

        // Logbuch: alle fünf Einträge, Befinden, „Atmen → Stille“ als ein Eintrag, das gelöschte Muster ohne Weg.
        val logbuch = vm(container.logbuchViewModelFactory(), LogbuchViewModel::class.java, "logbuch")
        val log = await("Logbuch") { logbuch.state.value.takeIf { it.count == 5 } }
        with(log.line(1)!!) {
            assertTrue(stillness)
            assertEquals(Feeling.CALMER, entry.feeling)
        }
        with(log.line(2)!!) {
            assertTrue(toSilence)
            assertEquals(Feeling.SAME, entry.feeling)
            assertEquals(900_000L to 300_000L, entry.durationMs to entry.silenceMs)
            assertEquals(LogOpen.PLATE, open)
        }
        with(log.line(4)!!) {
            assertEquals(Feeling.CALMER, entry.feeling)
            assertEquals(LogOpen.PLATE, open)
        }
        with(log.line(5)!!) {
            assertTrue(deleted)
            assertNull(open)
        }

        // Tafel des eigenen Musters: Folge aus dem Editor, angepasste Dauer, vorherige Fassung, markiert.
        fun tafel(id: String) = vm(container.tafelViewModelFactory(), TafelViewModel::class.java, "tafel-$id", Bundle().apply { putString("exerciseId", id) })
        val abendwelle = tafel("muster-1")
        val own = await("Tafel Abendwelle") { abendwelle.state.value as? TafelUiState.Ready }
        assertEquals("in:4,hold:2,out:6,out:2", container.savedPatternsRepository.patterns.firstBlocking().single { it.id == 1L }.pattern.toCompact())
        assertEquals(TafelMeta.Own(fromDaily = false, adjustedMinutes = 9), own.view.head.meta)
        assertTrue(TafelSection.Versions(canRestore = true) in own.view.sections)
        assertTrue(own.marked)

        // Tafel einer eingebauten Übung: Anpassung samt „Danach Stille“ (iv_resonanz_*), Atemfigur auf Standard.
        val resonanz = await("Tafel Resonanz") { tafel("resonanz").state.value as? TafelUiState.Ready }
        with(resonanz.adjustment!!) { assertEquals(listOf(12, 5, 7, 15), listOf(duration, inhale, exhale, silenceMinutes)) }
        assertTrue(resonanz.marked)
        assertEquals(BreathFormStyle.EMBER_WAVE, resonanz.formStyle)
        // Phasenlänge einer Übung mit Halten (iv_box-4-4-4-4_hold): Vorgabe 4, eigene Wahl 6.
        val box = await("Tafel Box") { tafel("box-4-4-4-4").state.value as? TafelUiState.Ready }
        assertEquals(6, box.adjustment!!.hold)

        // Sicherheit: bestätigt bleibt bestätigt (wim-hof), alles andere fragt weiter.
        assertFalse(await("Tafel Wim Hof") { tafel("wim-hof").state.value as? TafelUiState.Ready }.askFirst)
        assertTrue(await("Tafel Feueratmung") { tafel("feueratmung").state.value as? TafelUiState.Ready }.askFirst)

        // Einstellungen: Namen und Alt-Werte nach ordinal, Atemfigur und dunkel ab Werk, Erinnerung, Logbuch-Zahl.
        val einstellungen = vm(container.einstellungenViewModelFactory(), EinstellungenViewModel::class.java, "einstellungen")
        val settings = await("Einstellungen") { einstellungen.state.value.takeIf { it.logCount == 5 && it.voiceName != null } }
        with(settings.cues) {
            assertEquals(Triple(SoundMode.CONTINUOUS, TransitionEmphasis.STRONG, ToneVolume.QUIET), Triple(soundMode, transition, volume))
            assertEquals(listOf(false, true, true, false), listOf(haptics, hapticWave, speakPhases, gongLong))
        }
        assertEquals(BreathFormStyle.EMBER_WAVE to false, settings.form to settings.dark)
        assertEquals(listOf(false, true, true), listOf(settings.showSafety, settings.askFeeling, settings.showStreak))
        assertEquals(listOf(true, false, false), listOf(settings.display.silenceAfter, settings.display.showSeconds, settings.display.afterglow))
        // Anzeige während Atmen und Stille: alle von Werk an, in 2.11 ausgeschaltet – bleiben aus.
        assertEquals(listOf(false, false, false), listOf(settings.display.showNextPhase, settings.display.showProgress, settings.display.autoCalm))
        assertEquals(listOf(false, false, false), listOf(settings.stillness.showTime, settings.stillness.autoCalm, settings.stillness.showProgress))
        with(settings.reminder) { assertEquals(Triple(true, 1230, setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)), Triple(enabled, minuteOfDay, days)) }
        assertEquals("Thorsten", settings.voiceName)
        with(runBlocking { container.settingsRepository.meditationSettings.first() }) {
            assertEquals(listOf(20, 7, 3), listOf(minutes, gongEveryMin, breathBeforeMinutes))
            assertEquals(listOf(false, true, true, true), listOf(startEndGong, speech, bodyScan, sleepEnding))
        }
        // Einmal nach der Benachrichtigung gefragt: 3.0 fragt nicht erneut.
        assertTrue(runBlocking { container.settingsRepository.notificationAsked.first() })

        // Stimmen: gewählt, geladen, Ordner unberührt.
        val stimmen = vm(container.stimmenViewModelFactory(), StimmenViewModel::class.java, "stimmen")
        val voices = await("Stimmen") { stimmen.state.value.takeIf { it.chosenId != null } }
        assertEquals("thorsten", voices.chosenId)
        assertEquals(VoiceDownloadState.Downloaded, voices.stateOf("thorsten"))
        assertTrue(File(voiceDir, "tokens.txt").isFile)

        // Raum: kein Erststart, „Zuletzt“ das eigene Muster (das gelöschte danach zählt nicht), „Tut mir gut“.
        val raum = vm(container.raumViewModelFactory(), RaumViewModel::class.java, "raum")
        val room = await("Raum") { raum.state.value.takeIf { it.welcomeKnown && it.last != null && it.marked.size == 3 } }
        assertFalse(room.welcome)
        assertEquals("muster-1", room.last!!.exercise!!.id)

        // Erinnerung neu geplant (Job 2900), Shortcut „Zuletzt geübt“ auf das eigene Muster.
        val job = await("Erinnerung") { context.getSystemService(JobScheduler::class.java).allPendingJobs.firstOrNull { it.id == 2900 } }
        assertEquals("app.atemkraft.playback.ReminderJobService", job.service.className)
        val last = await("Shortcut") { ShortcutManagerCompat.getDynamicShortcuts(context).firstOrNull { it.id == "last" } }
        assertEquals("Abendwelle", last.shortLabel)
        assertEquals("app.atemkraft.action.OPEN_LAST", last.intent.action)
        assertEquals("app.atemkraft.MainActivity", last.intent.component!!.className)

        // Vorherige Fassung lässt sich in 3.0 wiederherstellen (tauscht mit „Ruhig“).
        abendwelle.restorePrevious()
        val restored = await("Wiederhergestellt") { (abendwelle.state.value as? TafelUiState.Ready)?.takeIf { it.exercise.name == "Ruhig" } }
        assertTrue(TafelSection.Versions(canRestore = true) in restored.view.sections)

        // Alle Sicherungen durch den v3-Import in diesen Stand: einmal übernommen, beim zweiten Mal nur Dubletten.
        val service = PatternTransferService(container.savedPatternsRepository, container.settingsRepository, container.logbookRepository)
        // Nicht per runBlocking auf dem Main-Thread: Der App-Scope läuft auf Main (etwa das Zurückholen eben), der Import
        // wartet womöglich auf ihn – der Looper muss weiterlaufen, sonst hängt der Test.
        offMain("Sicherungen eingelesen") {
            val first = backups().map { (_, bytes) -> service.merge(bytes) }
            assertTrue(first.sumOf { it.added } > 0)
            val again = backups().map { (_, bytes) -> service.merge(bytes) }
            assertEquals(0, again.sumOf { it.added })
            // Zusammengeführt, nicht ersetzt: Die Daten von 2.11 stehen noch da.
            val names = container.savedPatternsRepository.patterns.first().map { it.exercise.name }
            assertTrue(names.containsAll(listOf("Ruhig", "Muster 4·2·6")))
            assertEquals(SoundMode.CONTINUOUS, container.settingsRepository.cueSettings.first().soundMode)
        }
    }

    /**
     * Anzeige beim Atmen (Entscheidung 2026-12-02): Sekunden, „Als Nächstes“ und Fortschritt sind seit 3.0 ab Werk aus.
     * Wer 2.11 nutzte und sie nie umstellte (die Schlüssel fehlen, 2.11 zeigte sie an), sieht sie nach dem Update weiter;
     * eine gespeicherte Wahl bleibt ohnehin (Haupttest: dort aus). Über die echte Datei und die Umstellung der App.
     */
    @Test
    fun `Anzeige beim Atmen - 2_11 ohne eigene Wahl bleibt an`() {
        writeSettings(without = DISPLAY_KEYS)
        forgetAppDataStore()
        val display = runBlocking { SettingsRepository(context).sessionDisplay.first() }
        assertEquals(listOf(true, true, true), listOf(display.showSeconds, display.showNextPhase, display.showProgress))
        // Übriges aus 2.11 unberührt, die Umstellung schreibt die drei Werte ausdrücklich (läuft nie wieder).
        assertEquals(false, display.autoCalm)
        val prefs = runBlocking { SettingsRepository(context).exportSettings(emptyList()) }
        assertEquals(listOf(true, true, true), listOf(prefs.showSeconds, prefs.showNextPhase, prefs.showProgress))
    }

    /** Neue Installation (keine Datei): Die Anzeige beim Atmen ist aus – kein Lesen beim Atmen, nichts auf der Figur. */
    @Test
    fun `Anzeige beim Atmen - neue Installation ab Werk aus`() {
        forgetAppDataStore()
        val display = runBlocking { SettingsRepository(context).sessionDisplay.first() }
        assertEquals(listOf(false, false, false), listOf(display.showSeconds, display.showNextPhase, display.showProgress))
    }

    @Test
    fun `alle Sicherungen lassen sich in einen leeren Stand einlesen`() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AtemkraftDatabase::class.java).build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope) { File(context.filesDir, "leer.preferences_pb") })
            val service = PatternTransferService(SavedPatternsRepository(db.savedPatternDao()), settings, LogbookRepository(db.logbookDao()))
            val files = backups()
            // Jede neue Datei in `backup/` läuft hier von selbst mit; diese fünf gibt es mindestens.
            assertTrue(files.map { it.first }.containsAll(listOf("v1-1.6.8.json", "v1-2.8.0.json", "v2-2.9.0.json", "v2-2.12.0.json", "v2-3.0.0.json")))
            for ((name, bytes) in files) {
                val decoded = (service.read { bytes.inputStream() } as PatternTransferService.ReadOutcome.Preview).decoded
                assertEquals(name, 0, decoded.invalid)
                val result = service.apply(decoded, withSettings = true)
                assertEquals(name, decoded.entries.size + decoded.logbook.size, result.added + result.duplicates)
                if (name == "v2-3.0.0.json") {
                    // Die Datei von 3.0 trägt Atemfigur und dunkel; die neue Oberfläche übernimmt sie.
                    assertEquals("LIGHT_PEBBLE", settings.breathFormName.first())
                    assertTrue(settings.sessionDark.first())
                }
            }
            assertTrue(db.savedPatternDao().snapshot().isNotEmpty())
        } finally {
            scope.coroutineContext[Job]!!.cancelAndJoin()
            db.close()
        }
    }

    /** Die Datenbank von 2.11 an ihrem echten Ort, Befehl für Befehl aus dem Text-Fixture. */
    private fun writeDatabase() {
        val file = context.getDatabasePath("atemkraft.db").also { it.parentFile!!.mkdirs() }
        val sql = resource("upgrade/v2.11.0/atemkraft-v8.sql").decodeToString()
            .lines().filterNot { it.trimStart().startsWith("--") }.joinToString("\n")
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            sql.split(Regex(";\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }.forEach(db::execSQL)
            assertEquals(8, db.version)
        }
    }

    /**
     * `settings.preferences_pb` von 2.11 mit typisierten Schlüsseln; der Schreiber wird beendet, bevor der Container den
     * DataStore der App öffnet (nie zwei aktive auf einer Datei).
     */
    private fun writeSettings(without: Set<String> = emptySet()) = runBlocking {
        val json = Json.parseToJsonElement(resource("upgrade/v2.11.0/settings-v2.11.json").decodeToString()).jsonObject
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val store = PreferenceDataStoreFactory.create(scope = scope) { File(context.filesDir, "datastore/settings.preferences_pb") }
        store.edit { prefs ->
            json.getValue("boolean").jsonObject.filterKeys { it !in without }.forEach { (k, v) -> prefs[booleanPreferencesKey(k)] = v.jsonPrimitive.boolean }
            json.getValue("int").jsonObject.forEach { (k, v) -> prefs[intPreferencesKey(k)] = v.jsonPrimitive.int }
            json.getValue("string").jsonObject.forEach { (k, v) -> prefs[stringPreferencesKey(k)] = v.jsonPrimitive.content }
            json.getValue("stringSet").jsonObject.forEach { (k, v) -> prefs[stringSetPreferencesKey(k)] = v.jsonArray.map { it.jsonPrimitive.content }.toSet() }
        }
        scope.coroutineContext[Job]!!.cancelAndJoin()
    }

    /**
     * Robolectric teilt eine Sandbox zwischen Testklassen. Der DataStore „settings“ der App (`preferencesDataStore`, ein
     * Singleton je Prozess) zeigt nach einem früheren Test mit `AtemkraftApplication` noch in dessen Ordner – der Container
     * läse dann nicht das Fixture. Deshalb wird er vergessen; der Container öffnet danach die Datei dieses Tests. Ändert
     * DataStore sein Innenleben, scheitert das hier laut statt still.
     */
    private fun forgetAppDataStore() {
        val delegate = Class.forName("app.atemkraft.data.SettingsRepositoryKt").getDeclaredField("dataStore\$delegate").apply { isAccessible = true }.get(null)
        delegate.javaClass.getDeclaredField("INSTANCE").apply { isAccessible = true }.set(delegate, null)
    }

    /** Eine geladene Stimme, wie der Download sie entpackt (Modell, Tokens, espeak-Daten); Inhalt egal, nur vollständig. */
    private fun writeVoice(): File {
        val spec = VoiceCatalog.byId("thorsten")!!
        val dir = File(context.filesDir, "tts/${spec.dirName}")
        File(dir, "espeak-ng-data").mkdirs()
        File(dir, spec.onnxName).writeText("modell")
        File(dir, "tokens.txt").writeText("tokens")
        return dir
    }

    /** Alle Sicherungsdateien (`core/data/src/test/resources/backup/`, als Test-Ressourcen eingebunden), nach Namen. */
    private fun backups(): List<Pair<String, ByteArray>> {
        val dir = File(checkNotNull(javaClass.getResource("/v2-3.0.0.json")) { "Sicherungs-Fixtures fehlen" }.toURI()).parentFile!!
        return dir.listFiles { f -> BACKUP_NAME.matches(f.name) }!!.sortedBy { it.name }.map { it.name to it.readBytes() }
    }

    /** Einlesen ohne „Einstellungen ersetzen“ (zusammenführen), wie die Sicherung es anbietet. */
    private suspend fun PatternTransferService.merge(bytes: ByteArray) = apply((read { bytes.inputStream() } as PatternTransferService.ReadOutcome.Preview).decoded, withSettings = false)

    private fun resource(path: String): ByteArray = checkNotNull(javaClass.getResourceAsStream("/$path")) { path }.use { it.readBytes() }

    /** Bis [read] etwas liefert: Hauptschleife abarbeiten (ViewModels sammeln auf Main), DataStore und Room laufen nebenher. */
    private fun <T : Any> await(what: String, read: () -> T?): T {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        while (true) {
            shadowOf(Looper.getMainLooper()).idle()
            read()?.let { return it }
            check(System.currentTimeMillis() < deadline) { "Nicht erreicht: $what" }
            Thread.sleep(POLL_MS)
        }
    }

    private fun <T> Flow<T>.firstBlocking(): T = runBlocking { first() }

    /** Führt [block] auf IO aus und lässt den Main-Looper dabei laufen; Fehler und Asserts kommen hier an. */
    private fun <T> offMain(what: String, block: suspend () -> T): T {
        val job = CoroutineScope(Dispatchers.IO).async { block() }
        val deadline = System.currentTimeMillis() + OFF_MAIN_TIMEOUT_MS
        while (!job.isCompleted) {
            shadowOf(Looper.getMainLooper()).idle()
            check(System.currentTimeMillis() < deadline) { "Nicht erreicht: $what" }
            Thread.sleep(POLL_MS)
        }
        return runBlocking { job.await() }
    }

    private companion object {
        val BACKUP_NAME = Regex("v\\d-[0-9.]+\\.json")

        /** Die Schalter „Was siehst du beim Atmen?“ von 2.11 (Sekunden, „Als Nächstes“, Fortschritt als Ring). */
        val DISPLAY_KEYS = setOf("show_session_seconds", "show_next_phase", "show_session_progress")
        const val TIMEOUT_MS = 10_000L
        const val POLL_MS = 10L
        const val OFF_MAIN_TIMEOUT_MS = 60_000L
    }
}
