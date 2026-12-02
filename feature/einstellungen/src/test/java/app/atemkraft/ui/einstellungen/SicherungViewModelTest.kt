package app.atemkraft.ui.einstellungen

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.atemkraft.data.FakeLogbookDao
import app.atemkraft.data.FakeSavedPatternDao
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.PatternBackup
import app.atemkraft.data.PatternTransferService
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.ToneVolume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Die Sicherung v3 (RN-35, RN-42) auf derselben Datenlogik wie 2.11: Jeder Fehler wird ein Zustand ohne Ausnahmetext (keine
 * Sicherung, zu groß, nichts darin, Lese-/Schreibfehler); eine gelesene Datei schreibt nichts, bis „Übernehmen“ kommt –
 * „Abbrechen“ lässt alles, wie es war; ohne „Einstellungen ersetzen“ bleiben die Einstellungen. Wege und Seite prüfen
 * `RaumNavigationTest` und die Szenen in :app.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SicherungViewModelTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val owners = ViewModelStore()
    private var made = 0

    /** Dateien der Auswahl: Adresse → Inhalt; geschriebene landen hier. */
    private val files = mutableMapOf<String, ByteArray>()
    private val written = mutableMapOf<String, ByteArrayOutputStream>()

    private val fakeFiles = object : BackupFiles {
        override fun openOutput(uri: String): OutputStream = if (uri == BROKEN) throw IOException() else ByteArrayOutputStream().also { written[uri] = it }

        override fun openInput(uri: String): InputStream = ByteArrayInputStream(files[uri] ?: throw IOException())

        override fun displayName(uri: String): String = if (uri == NAMELESS) throw SecurityException() else "$uri.json"
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        owners.clear()
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    private fun settings(name: String) = SettingsRepository(PreferenceDataStoreFactory.create(scope = storeScope) { File(folder.root, "$name.preferences_pb") })

    private fun newViewModel(service: PatternTransferService): SicherungViewModel {
        val factory = viewModelFactory { initializer { SicherungViewModel(service, fakeFiles, now = { NOW }) } }
        return ViewModelProvider.create(owners, factory)["vm${made++}", SicherungViewModel::class]
    }

    private fun SicherungViewModel.settled(): SicherungUiState = runBlocking { withTimeout(WAIT_MS) { state.first { !it.working } } }

    @Test
    fun `Fehler werden Zustaende, die gelesene Datei schreibt erst mit Uebernehmen`() = runBlocking {
        // Quelle: ein Logbuch-Eintrag, leise Töne.
        val sourceSettings = settings("quelle").apply { setToneVolume(ToneVolume.QUIET) }
        val sourceLog = LogbookRepository(FakeLogbookDao()).apply { append(ENTRY) }
        val source = newViewModel(PatternTransferService(SavedPatternsRepository(FakeSavedPatternDao()), sourceSettings, sourceLog))
        source.exportTo("sicherung")
        assertEquals(ExportStatus.Done("sicherung.json"), source.settled().exported)
        source.exportTo(BROKEN)
        assertEquals(ExportStatus.Failed, source.settled().exported)
        // Geschrieben, nur der Name fehlt (fremder Dateimanager): trotzdem gesichert.
        source.exportTo(NAMELESS)
        assertEquals(ExportStatus.Done(null), source.settled().exported)
        files["gut"] = written.getValue("sicherung").toByteArray()

        // Ziel: leer, Töne in der Mitte.
        val targetSettings = settings("ziel")
        val targetDao = FakeLogbookDao()
        val target = newViewModel(PatternTransferService(SavedPatternsRepository(FakeSavedPatternDao()), targetSettings, LogbookRepository(targetDao)))
        files["fremd"] = """{"name":"keine Sicherung"}""".toByteArray()
        files["gross"] = ByteArray(PatternBackup.MAX_BYTES + 1) { ' '.code.toByte() }
        files["leer"] = """{"format":"atemkraft-muster","version":2,"exportedAtEpochMs":0,"patterns":[]}""".toByteArray()
        mapOf(
            "fremd" to ImportStatus.NotBackup,
            "gross" to ImportStatus.TooLarge,
            "leer" to ImportStatus.Nothing,
            "fehlt" to ImportStatus.Failed,
        ).forEach { (uri, expected) ->
            target.importFrom(uri)
            val state = target.settled()
            assertEquals(uri, expected, state.imported)
            assertNull(uri, state.preview)
        }

        // Vorschau, dann Abbrechen: nichts geschrieben.
        target.importFrom("gut")
        assertEquals(SicherungPreview("gut.json", patterns = 0, logbook = 1, marked = 0, hasSettings = true), target.settled().preview)
        target.cancel()
        assertNull(target.state.value.preview)
        assertTrue(targetDao.rows.isEmpty())
        target.confirm()
        assertTrue(targetDao.rows.isEmpty())

        // Übernehmen ohne „Einstellungen ersetzen“ (ab Werk aus): Eintrag da, Töne bleiben in der Mitte.
        target.importFrom("gut")
        target.settled()
        assertEquals(false, target.state.value.withSettings)
        target.confirm()
        assertEquals(ImportStatus.Done(added = 1, duplicates = 0, settingsApplied = false), target.settled().imported)
        assertEquals(1, targetDao.rows.size)
        assertEquals(ToneVolume.MEDIUM, targetSettings.cueSettings.first().volume)

        // Mit „Einstellungen ersetzen“: der Eintrag ist schon da, die Töne kommen aus der Datei.
        target.importFrom("gut")
        target.settled()
        target.setWithSettings(true)
        target.confirm()
        assertEquals(ImportStatus.Done(added = 0, duplicates = 1, settingsApplied = true), target.settled().imported)
        assertEquals(ToneVolume.QUIET, targetSettings.cueSettings.first().volume)
        assertEquals(false, target.state.value.withSettings)

        // Nur Einstellungen in der Datei, „Einstellungen ersetzen“ aus: kein Erfolg gemeldet, nichts geschrieben.
        val bare = newViewModel(PatternTransferService(SavedPatternsRepository(FakeSavedPatternDao()), settings("nur"), LogbookRepository(FakeLogbookDao())))
        bare.exportTo("nur")
        bare.settled()
        files["nur"] = written.getValue("nur").toByteArray()
        target.importFrom("nur")
        assertEquals(SicherungPreview("nur.json", patterns = 0, logbook = 0, marked = 0, hasSettings = true), target.settled().preview)
        target.confirm()
        assertEquals(ImportStatus.SettingsKept, target.settled().imported)
        assertEquals(ToneVolume.QUIET, targetSettings.cueSettings.first().volume)
    }

    private companion object {
        const val NOW = 1_764_000_000_000L
        const val WAIT_MS = 5_000L

        /** Eine Adresse, an die sich nicht schreiben lässt. */
        const val BROKEN = "kaputt"

        /** Eine Adresse, deren Name der Dateimanager nicht verrät (wirft). */
        const val NAMELESS = "namenlos"

        val ENTRY = SessionLogEntry(
            exerciseId = "resonanz",
            exerciseName = "Resonanz-Atmung",
            family = BreathingFamily.DOWNREGULATE,
            startedAtEpochMs = 1_760_000_000_000,
            durationMs = 300_000,
            roundsCompleted = 30,
        )
    }
}
