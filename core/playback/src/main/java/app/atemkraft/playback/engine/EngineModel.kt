package app.atemkraft.playback.engine

import app.atemkraft.cue.PhaseAudio
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.RuntimePhase
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.SpeechCue

/**
 * Ein Abschnitt eines [SessionPlan] (docs/spec/ablauf-kern.md). Nicht zu verwechseln mit
 * [app.atemkraft.domain.Segment], dem wiederholten Phasenblock einer Übung.
 */
sealed interface Segment {
    /**
     * Eine Atemübung als fertige Phasenliste ([timeline] aus `Exercise.buildTimeline`). [activating]
     * wählt die Antwortreihe „wacher · wie vorher · müder“ ([Feeling.scaleFor]).
     */
    data class Breath(
        val exerciseId: String,
        val name: String,
        val family: BreathingFamily?,
        val timeline: List<RuntimePhase>,
        val rounds: Int,
        val activating: Boolean = false,
    ) : Segment

    /**
     * Stille: Meditation, „Danach in die Stille“, Body-Scan. [durationMs] null = offen (∞), endet nur
     * über `stop`. [speech] ist vorab geplant (Zeiten in aktiver Zeit der Stille); bei ∞ reicht der
     * Plan so weit, wie er soll. [sleepEnding]: ohne End-Gong, die letzten Minuten ohne Intervall-Gong.
     */
    data class Silence(
        val durationMs: Long?,
        val startGong: Boolean,
        val endGong: Boolean,
        val gongEveryMs: Long?,
        val speech: List<SpeechCue>,
        val sleepEnding: Boolean,
    ) : Segment
}

/** Ein Lauf: Atemübung `[Breath]`, Meditation `[Silence]`, „Danach in die Stille“ und „Vorher atmen“ `[Breath, Silence]`. */
data class SessionPlan(val segments: List<Segment>, val countdown: Boolean = true)

/** Warum ein Lauf endet; Fehler wirken wie ein Stopp der Person (Regel 4). */
enum class EndReason { NATURAL, USER, REPLACED, ERROR }

/** Gongs des Kerns; [BREATH_FINISH] ist der Abschluss-Gong einer Atemübung (heute `CueEvent.FINISH`). */
enum class GongKind { START, INTERVAL, END, BREATH_FINISH }

/** Zustand des Kerns. Oberfläche, Audio, Wachhalten und Benachrichtigung leiten sich nur hiervon ab (B10). */
sealed interface EngineState {
    data object Idle : EngineState

    data class Preparing(val secondsLeft: Int, val plan: SessionPlan) : EngineState

    /**
     * Ein Segment läuft. Atmen: [phase] mit [remainingMs] (feste Phase) bzw. [elapsedMs] (offene Phase,
     * [waiting]). Stille: [phase] null, [remainingMs] bis zum Ende (0 bei ∞), [elapsedMs] seit Beginn der
     * Stille. [activeMs] ist die aktive Zeit des ganzen Laufs ohne Pausen.
     */
    data class Active(
        val plan: SessionPlan,
        val segment: Int,
        val phaseIndex: Int,
        val phase: RuntimePhase?,
        val remainingMs: Long,
        val elapsedMs: Long,
        val paused: Boolean,
        val waiting: Boolean,
        val activeMs: Long,
        val progress: Float,
        val muted: Boolean,
    ) : EngineState {
        val current: Segment get() = plan.segments[segment]
    }

    /** Ende erreicht, der Eintrag wird geschrieben; [endGong] klingt gerade aus (null = keiner). */
    data class Finishing(val reason: EndReason, val endGong: GongKind?) : EngineState

    /**
     * Ende-Screen. [atMs] auf der Uhr des Kerns (Nachklang, B11); [feelingOptions] leer, wenn kein
     * Eintrag entstand; [answer] die gewählte Antwort.
     */
    data class Finished(
        val reason: EndReason,
        val atMs: Long,
        val logId: Long?,
        val activeMs: Long,
        val silenceMs: Long,
        val feelingOptions: List<Feeling>,
        val endGong: GongKind?,
        val answer: FeelingAnswer? = null,
    ) : EngineState
}

/** Einmalige Ereignisse für die Adapter; ob etwas hörbar ist, sagt [audioIntent]. */
sealed interface EngineEvent {
    /** Phasenbeginn; [fresh] false beim Fortsetzen mitten in der Phase (kein Wechselton, Glide geht weiter). */
    data class PhaseStarted(val audio: PhaseAudio, val fresh: Boolean) : EngineEvent

    data class Gong(val kind: GongKind) : EngineEvent

    data class Speak(val text: String) : EngineEvent

    data object StopSpeech : EngineEvent

    /** Nächstes Segment beginnt (Oberfläche: Stille blendet ein). */
    data class SegmentChanged(val to: Int) : EngineEvent
}

/** Monotone Uhr ohne Zustand (B7): in der App `elapsedRealtime`, im Test die virtuelle Zeit. */
fun interface MonotonicClock {
    fun nowMs(): Long
}

/** Logbuch, wie der Kern es braucht; geliefert von `:core:data`. */
interface LogbookPort {
    suspend fun append(entry: SessionLogEntry): Long

    /** Stille an einen Eintrag hängen; false, wenn es ihn nicht mehr gibt. */
    suspend fun addSilence(id: Long, ms: Long): Boolean

    suspend fun setAnswer(id: Long, answer: FeelingAnswer)
}

/** Ein Halter für einen Lauf (Foreground-Service); `hold` beim Start, `release` nach dem Ausklang (B12). */
interface ForegroundPort {
    fun hold()
    fun release()
}

/**
 * Was beim Prozesstod nachzutragen wäre (B2, Entscheidung E-9): nur lokal, beim Ende gelöscht
 * (SEC-PRIV-04). Ohne Port bleibt es wie heute.
 */
sealed interface Checkpoint {
    data class Append(val entry: SessionLogEntry) : Checkpoint

    data class AddSilence(val logId: Long, val silenceMs: Long) : Checkpoint
}

interface CheckpointPort {
    suspend fun save(checkpoint: Checkpoint?)
    suspend fun load(): Checkpoint?
}
