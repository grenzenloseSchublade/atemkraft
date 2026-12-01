package app.atemkraft.playback.engine

import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.SessionLogEntry
import kotlinx.coroutines.CompletableDeferred

/**
 * Logbuch im Speicher für den Ablauf-Kern: Ids ab 1. [gate] hält jedes Anlegen an, bis der Test es
 * öffnet (Abbruch während des Schreibens); [failAppend] lässt es scheitern.
 */
class FakeLogbook : LogbookPort {
    val entries = mutableListOf<SessionLogEntry>()
    val answers = mutableMapOf<Long, FeelingAnswer>()
    var gate: CompletableDeferred<Unit>? = null
    var failAppend = false

    override suspend fun append(entry: SessionLogEntry): Long {
        gate?.await()
        check(!failAppend) { "Schreiben fehlgeschlagen (Test)" }
        entries += entry.copy(id = entries.size + 1L)
        return entries.size.toLong()
    }

    override suspend fun addSilence(id: Long, ms: Long): Boolean {
        val i = entries.indexOfFirst { it.id == id }
        if (i < 0) return false
        entries[i] = entries[i].let { it.copy(durationMs = it.durationMs + ms, silenceMs = (it.silenceMs ?: 0L) + ms) }
        return true
    }

    override suspend fun setAnswer(id: Long, answer: FeelingAnswer) {
        answers[id] = answer
    }
}

/** Service-Halter, der mitschreibt: „hold“ und „release“ in der Reihenfolge der Aufrufe. */
class FakeForeground : ForegroundPort {
    val calls = mutableListOf<String>()
    val holding: Boolean get() = calls.lastOrNull() == "hold"

    override fun hold() {
        calls += "hold"
    }

    override fun release() {
        calls += "release"
    }
}

/** Zwischenstand im Speicher; überlebt den „Prozesstod“, wenn der Test ihn an eine neue Engine reicht. */
class FakeCheckpoint : CheckpointPort {
    var saved: Checkpoint? = null

    override suspend fun save(checkpoint: Checkpoint?) {
        saved = checkpoint
    }

    override suspend fun load(): Checkpoint? = saved
}
