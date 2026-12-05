package app.atemkraft.playback.engine

import app.atemkraft.cue.PhaseAudio
import app.atemkraft.domain.ANNOUNCE_MS
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.PhaseType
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
     * wählt die Antwortreihe „wacher · wie vorher · müder“ ([Feeling.scaleFor]). [finishGong]: der
     * Abschluss-Gong ist hörbar (Ton-Modus nicht AUS); das ViewModel setzt es aus den Einstellungen wie
     * die Gongs der Stille. Das Doppel-Muster der Vibration am Ende kommt unabhängig davon. [rhythm]: ein Atemzug der
     * **angepassten** Übung (W2) für die Kurve mit Stift – derselbe Takt, der läuft; null, wo die Kurve nichts Wahres zeigt.
     * [caution]: Die Übung gilt, so wie sie läuft, als intensiv (`Exercise.caution`, nach der Anpassung eingestuft, SI-06) – die
     * Frage „Wirklich beenden?“ nennt dann den Satz zum Schwindel (SI-05).
     */
    data class Breath(
        val exerciseId: String,
        val name: String,
        val family: BreathingFamily?,
        val timeline: List<RuntimePhase>,
        val rounds: Int,
        val activating: Boolean = false,
        val finishGong: Boolean = true,
        val rhythm: BreathRhythm? = null,
        val caution: Boolean = false,
    ) : Segment

    /**
     * Stille: Meditation, „Danach in die Stille“, Body-Scan. [durationMs] null = offen (∞), endet nur
     * über `stop`. [speech] ist vorab geplant (Zeiten in aktiver Zeit der Stille); bei ∞ reicht der
     * Plan so weit, wie er soll. [sleepEnding]: ohne End-Gong, die letzten Minuten ohne Intervall-Gong.
     * [guide]: welche Anleitung [speech] ist, für die Oberfläche („Body-Scan · 7 von 15“); der Kern
     * spricht nur [speech].
     */
    data class Silence(
        val durationMs: Long?,
        val startGong: Boolean,
        val endGong: Boolean,
        val gongEveryMs: Long?,
        val speech: List<SpeechCue>,
        val sleepEnding: Boolean,
        val guide: SilenceGuide = SilenceGuide.NONE,
    ) : Segment
}

/** Anleitung einer Stille: keine, kurze Sätze (Bogen aus Ankommen, Mitte, Ausklang) oder Body-Scan (RN-24). */
enum class SilenceGuide { NONE, SENTENCES, BODY_SCAN }

/**
 * Woher ein Plan kommt: [EXERCISE] von einer Atemübung (auch mit Stille danach), [STILLNESS] aus „Stille
 * einrichten“ bzw. „Lieber nur Stille“ (auch mit „Vorher atmen“). Die Oberfläche richtet danach Pause und
 * Ende aus (RN-25, RN-5b: „Anpassen“ führt zurück zur Stille); der Kern selbst unterscheidet nicht.
 */
enum class PlanOrigin { EXERCISE, STILLNESS }

/**
 * Ein Lauf: Atemübung `[Breath]`, Meditation `[Silence]`, „Danach in die Stille“ und „Vorher atmen“
 * `[Breath, Silence]`. [origin] bleibt bei „Nochmal“, „In die Stille“ und „Danach in die Stille“ erhalten.
 */
data class SessionPlan(val segments: List<Segment>, val countdown: Boolean = true, val origin: PlanOrigin = PlanOrigin.EXERCISE)

/**
 * Warum ein Lauf mit Ende-Screen endet. Ersetzen ([SessionEngine.start]), Verwerfen und Fehler (Regel 4)
 * schreiben nach der Logbuch-Regel und führen ohne Ende-Screen nach [EngineState.Idle]; dafür gibt es
 * keinen eigenen Grund.
 */
enum class EndReason { NATURAL, USER }

/**
 * Warum gerade nichts klingt, obwohl der Lauf Ton haben kann (Entscheidung 2026-12-01: Tonverlust
 * spürbar machen). [FOCUS]: eine andere App hält den Audio-Fokus (Anruf, Navigation); [UNPLUGGED]:
 * Kopfhörer abgezogen, darum stumm (S-48); [MUTED]: Stummschalter der Person. Ob der Lauf überhaupt
 * Ton hätte (Ton-Modus, Ansage), weiß die Oberfläche aus den Einstellungen.
 */
enum class SoundLoss { FOCUS, UNPLUGGED, MUTED }

/** Gongs des Kerns; [BREATH_FINISH] ist der Abschluss-Gong einer Atemübung (heute `CueEvent.FINISH`). */
enum class GongKind { START, INTERVAL, END, BREATH_FINISH }

/** Zustand des Kerns. Oberfläche, Audio, Wachhalten und Benachrichtigung leiten sich nur hiervon ab (B10). */
sealed interface EngineState {
    data object Idle : EngineState

    /** Countdown; [undo]: „Von vorne“ lässt sich noch zurücknehmen ([SessionEngine.undo]). */
    data class Preparing(val secondsLeft: Int, val plan: SessionPlan, val undo: UndoOffer? = null) : EngineState

    /**
     * Ein Segment läuft. Atmen: [phase] mit [remainingMs] (feste Phase) bzw. [elapsedMs] (offene Phase,
     * [waiting]). Stille: [phase] null, [remainingMs] bis zum Ende (0 bei ∞), [elapsedMs] seit Beginn der
     * Stille. [activeMs] ist die aktive Zeit des ganzen Laufs ohne Pausen. [soundLoss]: warum gerade
     * nichts klingt (null = Ton frei); Unfreiwilliges geht vor dem Stummschalter. [spoken]: so viele
     * Sätze der laufenden Stille sind gesagt (0 beim Atmen; für [silenceInfoOf]). [undo]: der letzte Wechsel („In die
     * Stille“, „Von vorne“) lässt sich noch zurücknehmen ([SessionEngine.undo]). [interrupted]: Der Lauf wurde nach einem
     * Prozesstod pausiert wieder angeboten (E-9) und seither nicht fortgesetzt. [pausedForCall]: Ein Telefonat hat den Lauf
     * pausiert (Vorschlag E3, [SessionEngine.pauseForCall]), bis „Weiter“.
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
        val soundLoss: SoundLoss? = null,
        val spoken: Int = 0,
        val undo: UndoOffer? = null,
        val interrupted: Boolean = false,
        val pausedForCall: Boolean = false,
    ) : EngineState {
        val current: Segment get() = plan.segments[segment]
    }

    /**
     * Ende erreicht, der Eintrag wird geschrieben; [endGong] klingt gerade aus (null = keiner). [tailMs]:
     * so lange klingt er ab dem Ende nach, 0 = nicht hörbar (keiner, Ton aus, stumm oder Fokus fort) –
     * entschieden im Kern (Regel 6 und 9, B5, B12).
     */
    data class Finishing(val reason: EndReason, val endGong: GongKind?, val tailMs: Long = 0L) : EngineState

    /**
     * Ende-Screen. [atMs] auf der Uhr des Kerns (Nachklang, B11); [activeMs] und [silenceMs] sind die
     * Zeiten, die ins Logbuch gingen (Bilanz = Logbuch-Zeit, Stille unter einer Minute nach dem Atmen
     * zählt nicht); [feelingOptions] leer, wenn kein Eintrag entstand; [answer] die gewählte Antwort;
     * [endGong] und [tailMs] wie in [Finishing].
     */
    data class Finished(
        val reason: EndReason,
        val atMs: Long,
        val logId: Long?,
        val activeMs: Long,
        val silenceMs: Long,
        val feelingOptions: List<Feeling>,
        val endGong: GongKind?,
        val tailMs: Long = 0L,
        val answer: FeelingAnswer? = null,
    ) : EngineState
}

/** Einmalige Ereignisse für die Adapter; ob etwas hörbar ist, sagt [audioIntent]. */
sealed interface EngineEvent {
    /**
     * Phasenbeginn; [fresh] false beim Fortsetzen mitten in der Phase (kein Wechselton, Glide geht weiter). [breath]: der
     * wievielte Atemzug des Segments (1 …, [breathNumbers]) – „Beim Atmen dunkel“ spricht nur in den ersten (R2).
     */
    data class PhaseStarted(val audio: PhaseAudio, val fresh: Boolean, val breath: Int = 1) : EngineEvent

    /**
     * Vorankündigung des Wechsels (R2): Eine feste Phase von mindestens [MIN_ANNOUNCED_PHASE_MS] hat noch
     * [ANNOUNCE_MS] – einmal je Phase, nur im Lauf. Ob und wie man es spürt oder hört, sagt
     * [darkCueAt] („Beim Atmen dunkel“); die Figur kündigt den Wechsel selbst an (`endingAt`).
     */
    data class PhaseEndingSoon(val type: PhaseType) : EngineEvent

    data class Gong(val kind: GongKind) : EngineEvent

    data class Speak(val text: String) : EngineEvent

    data object StopSpeech : EngineEvent

    /** Nächstes Segment beginnt (Oberfläche: Stille blendet ein). */
    data class SegmentChanged(val to: Int) : EngineEvent
}

/**
 * Kürzeste Phase mit [EngineEvent.PhaseEndingSoon]: doppelt so lang wie die Vorankündigung, sonst fiele der Impuls in die
 * erste Hälfte der Phase und wäre von ihrem Beginn nicht zu trennen (das Nachatmen von 1 s, Feueratmung).
 */
const val MIN_ANNOUNCED_PHASE_MS = 2 * ANNOUNCE_MS

/**
 * Der wievielte Atemzug (1 …) jede Phase von [timeline] ist: Ein Atemzug beginnt mit jedem Einatmen; Nachatmen, Halten und
 * Ausatmen gehören zu ihm. Was vor dem ersten Einatmen liegt (Übungen, die mit dem Ausatmen beginnen), zählt zum ersten.
 */
fun breathNumbers(timeline: List<RuntimePhase>): IntArray {
    var n = 0
    return IntArray(timeline.size) { i ->
        if (timeline[i].type == PhaseType.INHALE) n++
        n.coerceAtLeast(1)
    }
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
 * Was der Rückweg zurücknimmt (Entscheidung 2026-12-02, Befund 5): [TO_SILENCE] „In die Stille“ (zurück zum Atmen an
 * derselben Stelle), [RESTART] „Von vorne“ (zurück zur vorigen Stelle des alten Laufs).
 */
enum class UndoKind { TO_SILENCE, RESTART }

/** Ein Wechsel lässt sich noch [windowMs] lang (ab dem Wechsel, Uhr des Kerns) zurücknehmen. */
data class UndoOffer(val kind: UndoKind, val windowMs: Long)

/**
 * Eine Zeile, die die Logbuch-Regel schreiben würde (Zwischenstand, Rückweg): ein neuer Eintrag oder Stille an einen alten. Fehlt
 * der alte inzwischen (gelöscht, durch einen Import ersetzt), schreibt [AddSilence.fallback] die Stille als eigenen Eintrag.
 */
sealed interface LogDraft {
    data class Append(val entry: SessionLogEntry) : LogDraft

    data class AddSilence(val logId: Long, val silenceMs: Long, val fallback: SessionLogEntry? = null) : LogDraft
}

/**
 * Wo ein Lauf steht, damit er nach einem Prozesstod an derselben Stelle weitergehen kann (E-9): der ganze [plan] (wie er lief,
 * mit „In die Stille“), Segment und Phase, die aktive Zeit in Phase, Segment und Lauf, was davon nicht ins Logbuch kam, die
 * gesagten Sätze der Stille und der Beginn (Wanduhr, für das Logbuch). [logId]: der Eintrag des Atem-Teils, an den die Stille
 * sich hängt; [breathEntry]: dieser Eintrag, noch nicht geschrieben (Rückweg-Frist lief); [carried]: was ein ersetzter Lauf noch
 * zu schreiben hat („Von vorne“ in der Frist). Beides schreibt [SessionEngine.resumeAt] gleich.
 */
data class ResumePoint(
    val plan: SessionPlan,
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
    val carried: List<LogDraft> = emptyList(),
) {
    /** Passt der Punkt zu seinem Plan (Segment, Phase, Zeiten)? Ein Zwischenstand, für den das nicht gilt, wird nur nachgetragen. */
    val valid: Boolean
        get() {
            val seg = plan.segments.getOrNull(segment) ?: return false
            val times = activeMs >= 0L && segmentElapsedMs in 0L..activeMs && phaseElapsedMs in 0L..segmentElapsedMs && unloggedMs >= 0L && silenceMs >= 0L
            return times && when (seg) {
                is Segment.Breath -> phaseIndex in seg.timeline.indices
                is Segment.Silence -> speechIndex in 0..seg.speech.size
            }
        }
}

/**
 * Zwischenstand gegen den Prozesstod (B2, Entscheidung E-9): [drafts] trägt nach, wer nicht fortsetzt (älter als
 * [RESUME_MAX_AGE_MS] oder ein anderes Format); [resume] bietet den Lauf pausiert wieder an. Nur lokal, nicht in der
 * Sicherung, beim Ende gelöscht (SEC-PRIV-04). [savedAtEpochMs]: Wanduhr des letzten Stands, an dem gelaufen wurde.
 */
data class Checkpoint(
    val savedAtEpochMs: Long,
    val drafts: List<LogDraft>,
    val resume: ResumePoint? = null,
)

interface CheckpointPort {
    suspend fun save(checkpoint: Checkpoint?)
    suspend fun load(): Checkpoint?
}

/** Was der Kern beim Öffnen mit einem Zwischenstand tat ([SessionEngine.recover]). */
enum class Recovery { NONE, LOGGED, OFFERED }

/** So alt darf ein Zwischenstand sein, um noch angeboten zu werden (E-9); älter wird er nachgetragen und verworfen. */
const val RESUME_MAX_AGE_MS = 12 * 60 * 60_000L

/** Frist des Rückwegs (Entscheidung 2026-12-02: 8–10 s); mit Bedienhilfe die empfohlene Zeit des Systems, höchstens [UNDO_WINDOW_MAX_MS]. */
const val UNDO_WINDOW_MS = 10_000L

/** Längste Frist des Rückwegs, auch wenn die Bedienhilfe mehr empfiehlt. */
const val UNDO_WINDOW_MAX_MS = 60_000L
