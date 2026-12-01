package app.atemkraft.playback.engine.adapter

import app.atemkraft.data.LogbookRepository
import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.engine.LogbookPort

/**
 * Logbuch des Kerns auf dem Room-Logbuch der App: dieselbe Tabelle und dieselben Spalten wie die
 * Abläufe von 2.11, damit ein Eintrag aus der Vorschau genauso aussieht. Die Antwort am Ende trägt
 * heute nur das Wort ([FeelingAnswer.feeling]); die Körperzone kommt mit E-9.
 */
class RoomLogbookPort(private val logbook: LogbookRepository) : LogbookPort {
    override suspend fun append(entry: SessionLogEntry): Long = logbook.append(entry)

    override suspend fun addSilence(id: Long, ms: Long): Boolean = logbook.addSilence(id, ms)

    override suspend fun setAnswer(id: Long, answer: FeelingAnswer) {
        logbook.setFeeling(id, answer.feeling)
    }
}
