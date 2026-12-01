package app.atemkraft.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry

/**
 * Room-Persistenzform eines Logbuch-Eintrags. Familie als Enum-Name gespeichert (bei
 * Meditation `null`); [kind] unterscheidet Atemübung von Meditation. [feeling] ist das Befinden
 * danach unter seinem Enum-Namen ([Feeling]), `null` = nicht beantwortet (ab Schema v6). [silenceMs]:
 * Stille nach der Atemübung, schon in [durationMs] enthalten (ab Schema v8, „Atmen → Stille“).
 * Jede Spalte trägt ihren Namen fest per `@ColumnInfo`: Ein umbenanntes Feld ändert so nicht das Schema
 * (docs/spec/v3-migration.md §1).
 */
@Entity(tableName = "log_entries")
data class LogEntryEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "exerciseId") val exerciseId: String,
    @ColumnInfo(name = "exerciseName") val exerciseName: String,
    @ColumnInfo(name = "family") val family: String?,
    @ColumnInfo(name = "startedAtEpochMs") val startedAtEpochMs: Long,
    @ColumnInfo(name = "durationMs") val durationMs: Long,
    @ColumnInfo(name = "roundsCompleted") val roundsCompleted: Int,
    @ColumnInfo(name = "kind") val kind: String = SessionKind.BREATHING.name,
    @ColumnInfo(name = "feeling") val feeling: String? = null,
    @ColumnInfo(name = "silenceMs") val silenceMs: Long? = null,
)

fun LogEntryEntity.toDomain(): SessionLogEntry = SessionLogEntry(
    id = id,
    exerciseId = exerciseId,
    exerciseName = exerciseName,
    // Unbekannte Familie (z. B. nach künftiger Enum-Umbenennung) darf nicht den ganzen
    // Logbuch-Flow crashen – wie bei kind defensiv behandeln.
    family = family?.let { runCatching { BreathingFamily.valueOf(it) }.getOrNull() },
    startedAtEpochMs = startedAtEpochMs,
    durationMs = durationMs,
    roundsCompleted = roundsCompleted,
    kind = runCatching { SessionKind.valueOf(kind) }.getOrDefault(SessionKind.BREATHING),
    feeling = Feeling.fromName(feeling),
    silenceMs = silenceMs,
)

fun SessionLogEntry.toEntity(): LogEntryEntity = LogEntryEntity(
    exerciseId = exerciseId,
    exerciseName = exerciseName,
    family = family?.name,
    startedAtEpochMs = startedAtEpochMs,
    durationMs = durationMs,
    roundsCompleted = roundsCompleted,
    kind = kind.name,
    feeling = feeling?.name,
    silenceMs = silenceMs,
)
