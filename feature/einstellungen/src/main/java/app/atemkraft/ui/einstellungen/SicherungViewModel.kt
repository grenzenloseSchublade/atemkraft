package app.atemkraft.ui.einstellungen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.DecodedBackup
import app.atemkraft.data.PatternTransferService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Dateien der Sicherung über das Storage Access Framework (SEC-STORE-01): Die Person wählt Datei und Ort selbst, die App
 * braucht keine Speicher-Berechtigung und behält keinen Zugriff. [uri] ist die Adresse, die die Auswahl lieferte (als
 * Text, damit die Seite Android nicht kennt). [openOutput] und [openInput] werfen `IOException`, wenn es nicht geht;
 * [displayName] ist der Name, den der Dateimanager zeigt, oder null. Die Schale erfüllt den Port mit dem `ContentResolver`.
 */
interface BackupFiles {
    fun openOutput(uri: String): OutputStream

    fun openInput(uri: String): InputStream

    fun displayName(uri: String): String?
}

/**
 * Ergebnis von „Exportieren“ (eine Zeile unter dem Knopf, RN-35): gesichert in [fileName] (null = Name unbekannt), gescheitert
 * oder ohne Dateiauswahl auf dem Gerät ([NoPicker], RN-42).
 */
sealed interface ExportStatus {
    data class Done(val fileName: String?) : ExportStatus

    data object Failed : ExportStatus

    data object NoPicker : ExportStatus
}

/**
 * Ergebnis von „Importieren“ (eine Zeile unter dem Knopf, RN-35, RN-42): übernommen ([Done]) oder einer der Fehler – keine
 * Sicherung der App, zu groß, nichts darin, das sich übernehmen lässt, Lese- oder Schreibfehler. Gekürzt Gelesenes und
 * Übersprungenes ist kein Fehler, nur ein Hinweis am Ergebnis.
 */
sealed interface ImportStatus {
    /**
     * [added] neue und [duplicates] schon vorhandene Kreationen und Logbuch-Einträge, [settingsApplied] ob die Einstellungen
     * ersetzt wurden; [skipped] verworfene Einträge, [patternsCut]/[logCut] ob nur die ersten gelesen wurden.
     */
    data class Done(
        val added: Int,
        val duplicates: Int,
        val settingsApplied: Boolean,
        val skipped: Int = 0,
        val patternsCut: Boolean = false,
        val logCut: Boolean = false,
    ) : ImportStatus

    data object NotBackup : ImportStatus

    data object TooLarge : ImportStatus

    data object Nothing : ImportStatus

    /** Die Datei enthielt nur Einstellungen, „Einstellungen ersetzen“ war aus: nichts geschrieben – kein Erfolg. */
    data object SettingsKept : ImportStatus

    data object Failed : ImportStatus

    /** Auf dem Gerät fehlt die Dateiauswahl von Android (RN-42): Es ließ sich keine Datei öffnen. */
    data object NoPicker : ImportStatus
}

/**
 * Was eine gelesene Datei enthält (Blatt „In der Datei“, RN-35 #vorschau): [fileName] (null = unbekannt), Zahl der eigenen
 * Muster, Logbuch-Einträge und Markierungen „Tut mir gut“ (eingebaute Übungen, Meditation und markierte Muster), ob
 * Einstellungen und Anpassungen dabei sind.
 */
@Immutable
data class SicherungPreview(
    val fileName: String?,
    val patterns: Int,
    val logbook: Int,
    val marked: Int,
    val hasSettings: Boolean,
)

/**
 * Zustand der Seite „Sicherung“: [working] solange gelesen oder geschrieben wird (die Knöpfe warten), die Ergebnisse
 * [exported] und [imported] je unter ihrem Knopf, die [preview] einer gelesenen Datei, die auf „Übernehmen“ oder „Abbrechen“
 * wartet, und [withSettings] („Einstellungen ersetzen“, ab Werk aus wie 2.11).
 */
@Immutable
data class SicherungUiState(
    val working: Boolean = false,
    val exported: ExportStatus? = null,
    val imported: ImportStatus? = null,
    val preview: SicherungPreview? = null,
    val withSettings: Boolean = false,
)

/**
 * ViewModel der Seite „Sicherung“ (RN-35, RN-55, RN-42) auf derselben Datenlogik wie 2.11 ([PatternTransferService]):
 * „Exportieren“ schreibt alles in die gewählte Datei; „Importieren“ liest und prüft sie erst (nichts wird geschrieben) und
 * zeigt, was darin steht; erst [confirm] führt zusammen, [cancel] verwirft sie. Lesen und Schreiben laufen auf [io] und
 * [NonCancellable] – ein Zurück während des Übernehmens hinterlässt kein Muster ohne seine Anpassung. Jeder Fehler wird zu
 * einem Zustand ohne Ausnahmetext (SEC-PRIV-03, MUSTER-04). Die Vorschau lebt im ViewModel: Sie übersteht das Drehen,
 * nicht das Ende des Prozesses (nur im Speicher, wie 2.11). [now] ist der Zeitpunkt in der Datei.
 */
class SicherungViewModel(
    private val service: PatternTransferService,
    private val files: BackupFiles,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val now: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _state = MutableStateFlow(SicherungUiState())
    val state: StateFlow<SicherungUiState> = _state.asStateFlow()

    /** Die gelesene Datei, die auf „Übernehmen“ wartet (nur im Speicher). */
    private var pending: DecodedBackup? = null

    /** „Exportieren“: [uri] ist die Datei, die die Person angelegt hat. */
    fun exportTo(uri: String) {
        if (_state.value.working) return
        _state.update { it.copy(working = true, exported = null) }
        viewModelScope.launch {
            val written = guarded(false) {
                service.export(now()) { files.openOutput(uri) }
                true
            }
            // Der Name ist nur Beiwerk: Scheitert die Abfrage nach dem Schreiben, ist die Datei trotzdem gesichert.
            val status = if (written) ExportStatus.Done(guarded(null) { nameOf(uri) }) else ExportStatus.Failed
            _state.update { it.copy(working = false, exported = status) }
        }
    }

    /** Die Dateiauswahl von Android fehlt („Exportieren“ bzw. „Importieren“ öffnet nichts): ein Satz statt Stille (RN-42). */
    fun pickerMissing(export: Boolean) {
        _state.update { if (export) it.copy(exported = ExportStatus.NoPicker) else it.copy(imported = ImportStatus.NoPicker) }
    }

    /** „Importieren“: liest und prüft [uri]; geschrieben wird nichts. Eine lesbare Datei zeigt die Vorschau. */
    fun importFrom(uri: String) {
        if (_state.value.working) return
        pending = null
        _state.update { it.copy(working = true, imported = null, preview = null, withSettings = false) }
        viewModelScope.launch {
            val (decoded, status) = guarded<Pair<DecodedBackup?, ImportStatus?>>(null to ImportStatus.Failed) {
                when (val read = service.read { files.openInput(uri) }) {
                    PatternTransferService.ReadOutcome.TooLarge -> null to ImportStatus.TooLarge
                    PatternTransferService.ReadOutcome.NotBackup -> null to ImportStatus.NotBackup
                    is PatternTransferService.ReadOutcome.Preview -> if (read.decoded.isEmpty) null to ImportStatus.Nothing else read.decoded to null
                }
            }
            val preview = decoded?.let { d ->
                SicherungPreview(
                    fileName = guarded(null) { nameOf(uri) },
                    patterns = d.entries.size,
                    logbook = d.logbook.size,
                    marked = d.marked.size + d.entries.count { it.marked },
                    hasSettings = d.settings != null,
                )
            }
            pending = decoded
            _state.update { it.copy(working = false, imported = status, preview = preview) }
        }
    }

    /** „Einstellungen ersetzen“ im Blatt „In der Datei“. */
    fun setWithSettings(on: Boolean) {
        _state.update { it.copy(withSettings = on) }
    }

    /** „Übernehmen“: führt die gelesene Datei zusammen, die Einstellungen nur mit „Einstellungen ersetzen“. */
    fun confirm() {
        val decoded = pending ?: return
        if (_state.value.working) return
        val withSettings = _state.value.withSettings && decoded.settings != null
        pending = null
        if (!withSettings && decoded.entries.isEmpty() && decoded.logbook.isEmpty() && decoded.marked.isEmpty()) {
            // Nur Einstellungen in der Datei, und die sollen bleiben: Es gibt nichts zu schreiben und nichts zu melden als das.
            _state.update { it.copy(preview = null, imported = ImportStatus.SettingsKept, withSettings = false) }
            return
        }
        _state.update { it.copy(working = true, preview = null) }
        viewModelScope.launch {
            val status = guarded<ImportStatus>(ImportStatus.Failed) {
                val result = service.apply(decoded, withSettings)
                ImportStatus.Done(
                    added = result.added,
                    duplicates = result.duplicates,
                    settingsApplied = result.settingsApplied,
                    skipped = decoded.invalid,
                    patternsCut = decoded.truncated > 0,
                    logCut = decoded.logTruncated > 0,
                )
            }
            _state.update { it.copy(working = false, imported = status, withSettings = false) }
        }
    }

    /** „Abbrechen“ oder Schließen des Blatts: Die Datei ist vergessen, nichts geschrieben. */
    fun cancel() {
        pending = null
        _state.update { it.copy(preview = null, withSettings = false) }
    }

    private fun nameOf(uri: String): String? = files.displayName(uri)?.takeIf { it.isNotBlank() }

    /** IO-Thread, nicht abbrechbar, jeder Fehler als [failed] statt Absturz – ohne Log und ohne Ausnahmetext. */
    private suspend fun <T> guarded(failed: T, block: suspend () -> T): T = withContext(io + NonCancellable) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            failed
        } catch (_: RuntimeException) {
            // Fremde DocumentsProvider werfen auch IllegalArgument-/UnsupportedOperation-/SecurityException, Room bei vollem
            // Speicher SQLiteFullException (wie 2.11).
            failed
        }
    }
}
