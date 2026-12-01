package app.atemkraft.playback.engine

import app.atemkraft.domain.MoodBefore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Was die Oberfläche zum laufenden Plan weiß, der Kern aber nicht: das Wort „Wie ist dir gerade?“,
 * mit dem der Lauf begann (RN-2), für „Vorher: …“ am Ende (RN-5, RN-21). **Nur im Speicher**, solange
 * der Prozess lebt (offen E-9: kein gespeichertes Vorher-Wort). Der Raum startet über [start], damit
 * Wort und Plan zusammengehören; „Nochmal“ ([again]) fragt nicht neu und vergisst es deshalb.
 */
class RunNotes {
    private val _moodBefore = MutableStateFlow<MoodBefore?>(null)

    /** Das Wort zum laufenden bzw. zuletzt beendeten Plan; null = keins gewählt. */
    val moodBefore: StateFlow<MoodBefore?> = _moodBefore.asStateFlow()

    /** Startet [plan] im Kern (Regel 1: ersetzt einen laufenden Plan) und merkt sich [mood] dazu. */
    fun start(engine: SessionEngine, plan: SessionPlan, mood: MoodBefore?) {
        _moodBefore.value = mood
        engine.start(plan)
    }

    /** „Nochmal“: der ganze Plan von vorn, ohne Wort von vorher. */
    fun again(engine: SessionEngine) {
        _moodBefore.value = null
        engine.again()
    }
}
