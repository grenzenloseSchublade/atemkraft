package app.atemkraft.data

import app.atemkraft.data.local.LogEntryEntity
import app.atemkraft.data.local.LogbookDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Logbuch im Speicher für Ablauf-, Sicherungs- und Seitentests: Ids ab 1 (nach dem höchsten vorhandenen), Sortierung
 * wie die Room-Abfragen. Wie Room meldet [all] und [count] jede Änderung über diese Schnittstelle neu (Befinden,
 * Löschen, Leeren im Logbuch der Vorschau v3); was ein Test direkt in [rows] legt, gilt ab der nächsten Abfrage.
 */
class FakeLogbookDao : LogbookDao {
    val rows = mutableListOf<LogEntryEntity>()

    /** Zählt Änderungen, damit offene Abfragen neu liefern. */
    private val changes = MutableStateFlow(0)

    private fun changed() {
        changes.value += 1
    }

    override suspend fun insert(entry: LogEntryEntity): Long {
        val id = synchronized(rows) {
            ((rows.maxOfOrNull { it.id } ?: 0L) + 1L).also { rows += entry.copy(id = it) }
        }
        changed()
        return id
    }

    override suspend fun insertAll(entries: List<LogEntryEntity>) {
        entries.forEach { insert(it) }
    }

    override fun all(): Flow<List<LogEntryEntity>> = changes.map { synchronized(rows) { rows.sortedByDescending { it.startedAtEpochMs } } }

    override suspend fun snapshot(): List<LogEntryEntity> = rows.sortedBy { it.startedAtEpochMs }

    override fun count(): Flow<Int> = changes.map { rows.size }

    override suspend fun setFeeling(id: Long, feeling: String?) {
        synchronized(rows) { rows.replaceAll { if (it.id == id) it.copy(feeling = feeling) else it } }
        changed()
    }

    override suspend fun addSilence(id: Long, silenceMs: Long): Int {
        val i = rows.indexOfFirst { it.id == id }
        if (i < 0) return 0
        rows[i] = rows[i].let { it.copy(durationMs = it.durationMs + silenceMs, silenceMs = (it.silenceMs ?: 0L) + silenceMs) }
        changed()
        return 1
    }

    override suspend fun delete(id: Long) {
        synchronized(rows) { rows.removeAll { it.id == id } }
        changed()
    }

    override suspend fun clear() {
        synchronized(rows) { rows.clear() }
        changed()
    }
}
