package app.atemkraft.data

import app.atemkraft.domain.SessionLogEntry
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Zwischenstand einer laufenden Sitzung gegen den Prozesstod (Entscheidung E-9, 2026-12-02): eine JSON-Datei im Ordner
 * `no_backup` der App (`Context.noBackupFilesDir`, nie im Android-Backup, nie in der Sicherungsdatei). Sie hält, wo der Lauf
 * steht ([resume], nur in diesem [format]) und was die Logbuch-Regel jetzt schriebe ([drafts]). Beim Ende, Verwerfen und
 * Ersetzen gelöscht; älter als 12 h oder in einem anderen Format wird nur nachgetragen (docs/SECURITY.md, docs/PRIVACY.md).
 *
 * Die Typen hier sind die gespeicherte Form; Plan und Stand des Kerns (`:core:playback`) bildet `FileCheckpointPort` darauf ab.
 */
@Serializable
data class CheckpointFileData(
    val format: Int,
    val savedAtEpochMs: Long,
    val drafts: List<LogDraftData> = emptyList(),
    val resume: ResumeData? = null,
)

/**
 * Eine Zeile der Logbuch-Regel: [entry] neu anlegen oder [silenceMs] an den Eintrag [addSilenceTo] hängen; steht beides da, ist
 * [entry] der Ersatz, falls es den Eintrag nicht mehr gibt (die Stille als eigener Eintrag).
 */
@Serializable
data class LogDraftData(
    val entry: SessionLogEntry? = null,
    val addSilenceTo: Long? = null,
    val silenceMs: Long = 0L,
)

/** Stand des Laufs (Zeiten in Millisekunden aktiver Zeit, ohne Pausen). */
@Serializable
data class ResumeData(
    val plan: PlanData,
    val segment: Int,
    val phaseIndex: Int,
    val phaseElapsedMs: Long,
    val segmentElapsedMs: Long,
    val activeMs: Long,
    val unloggedMs: Long,
    val silenceMs: Long,
    val speechIndex: Int,
    val startedAtEpochMs: Long,
    val logId: Long? = null,
    val breathEntry: SessionLogEntry? = null,
    val carried: List<LogDraftData> = emptyList(),
)

/** Plan eines Laufs; [origin] ist der Name von `PlanOrigin`. */
@Serializable
data class PlanData(val segments: List<SegmentData>, val countdown: Boolean, val origin: String)

/** Ein Abschnitt: Atmen mit seiner ganzen Phasenliste oder Stille mit ihren Sätzen. Enums als Namen. */
@Serializable
sealed interface SegmentData {
    @Serializable
    @SerialName("breath")
    data class Breath(
        val exerciseId: String,
        val name: String,
        val family: String? = null,
        val timeline: List<PhaseData>,
        val rounds: Int,
        val activating: Boolean = false,
        val finishGong: Boolean = true,
        val rhythm: RhythmData? = null,
        val caution: Boolean = false,
    ) : SegmentData

    @Serializable
    @SerialName("silence")
    data class Silence(
        val durationMs: Long? = null,
        val startGong: Boolean,
        val endGong: Boolean,
        val gongEveryMs: Long? = null,
        val speech: List<SpeechData> = emptyList(),
        val sleepEnding: Boolean = false,
        val guide: String,
    ) : SegmentData
}

/** Eine Phase; [durationMs] null = offen, dann sagt [open], wie (`OpenEnded` oder `UntilUrge`). Füllstände 0…1. */
@Serializable
data class PhaseData(
    val type: String,
    val durationMs: Long? = null,
    val open: String? = null,
    val label: String? = null,
    val note: String? = null,
    val side: String,
    val roundIndex: Int,
    val roundCount: Int,
    val levelFrom: Float? = null,
    val levelTo: Float? = null,
    val circleFrom: Float,
    val circleTo: Float,
)

@Serializable
data class RhythmData(val steps: List<RhythmStepData>, val firstPartOnly: Boolean = false)

@Serializable
data class RhythmStepData(val type: String, val label: String? = null, val millis: Long, val from: Float, val to: Float)

@Serializable
data class SpeechData(val atMs: Long, val text: String)

/**
 * Die Datei des Zwischenstands: atomar geschrieben (erst eine Datei daneben, dann umbenannt – ein Prozesstod mittendrin
 * lässt den alten Stand stehen). Liest auch ein fremdes [FORMAT]: Dann gelten nur die [CheckpointFileData.drafts], der Stand
 * wird verworfen. Eine unlesbare Datei ist kein Zwischenstand. Nicht für den Main-Thread (Dateizugriff).
 */
class CheckpointFile(private val file: File) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
        classDiscriminator = "kind"
    }

    fun read(): CheckpointFileData? {
        if (!file.isFile) return null
        val root = runCatching { json.parseToJsonElement(file.readText()).jsonObject }.getOrNull() ?: return null
        val savedAt = runCatching { root.getValue("savedAtEpochMs").jsonPrimitive.long }.getOrNull() ?: return null
        val format = runCatching { root.getValue("format").jsonPrimitive.int }.getOrDefault(0)
        val drafts = runCatching { root["drafts"]?.let { json.decodeFromJsonElement<List<LogDraftData>>(it) }.orEmpty() }.getOrDefault(emptyList())
        val resume = if (format == FORMAT) runCatching { root["resume"]?.let { json.decodeFromJsonElement<ResumeData>(it) } }.getOrNull() else null
        return CheckpointFileData(format, savedAt, drafts, resume)
    }

    fun write(data: CheckpointFileData) {
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile, file.name + ".tmp")
        FileOutputStream(temp).use { out ->
            out.write(json.encodeToString(CheckpointFileData.serializer(), data).toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        if (!temp.renameTo(file)) {
            temp.delete()
            throw IOException("Zwischenstand nicht gespeichert")
        }
    }

    fun delete() {
        file.delete()
        File(file.parentFile, file.name + ".tmp").delete()
    }

    companion object {
        /** Format der gespeicherten Form; ändert sich [ResumeData] unverträglich, steigt es, und alte Stände werden nur nachgetragen. */
        const val FORMAT = 1

        /** Dateiname im Ordner `no_backup`. */
        const val FILE_NAME = "session_resume.json"
    }
}
