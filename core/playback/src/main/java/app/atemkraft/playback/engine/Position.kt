package app.atemkraft.playback.engine

import app.atemkraft.data.MeditationCues
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.RuntimePhase
import app.atemkraft.playback.SLEEP_QUIET_MS
import app.atemkraft.playback.SpeechCue

/**
 * „Wo bin ich?“ (RN-19 #1, RN-45; adr-nachtrag §6): wo der Lauf gerade steht, rein aus dem
 * [EngineState] berechnet. Zahlen zeigt die Oberfläche nur auf Frage (E-5); Texte kennt der Kern nicht.
 *
 * @property segment Index des laufenden Segments im Plan.
 * @property phase Die laufende Atemphase; null in der Stille.
 * @property round Runde der Phase, ab 1; 0 in der Stille.
 * @property roundCount Runden der Übung; 0 in der Stille.
 * @property phaseRemainingMs Rest der laufenden Phase; null in einer offenen Phase (Halten, so lange du
 *   magst) und in der Stille.
 * @property segmentRemainingMs Rest des laufenden Segments aus seinen festen Teilen.
 * @property segmentOpen Das Segment hat noch offene Teile (offenes Halten, Stille ∞): [segmentRemainingMs]
 *   ist dann nur die Untergrenze.
 * @property remainingMs Rest des ganzen Plans aus festen Teilen, samt Stille danach.
 * @property remainingOpen Wie [segmentOpen], für den ganzen Plan.
 * @property next Was als Nächstes kommt.
 */
data class Position(
    val segment: Int,
    val phase: RuntimePhase?,
    val round: Int,
    val roundCount: Int,
    val phaseRemainingMs: Long?,
    val segmentRemainingMs: Long,
    val segmentOpen: Boolean,
    val remainingMs: Long,
    val remainingOpen: Boolean,
    val next: Next,
    val paused: Boolean,
    val waiting: Boolean,
) {
    val inSilence: Boolean get() = phase == null
}

/** Was nach der laufenden Phase bzw. dem laufenden Segment kommt. */
sealed interface Next {
    /** Die nächste Atemphase derselben Übung. */
    data class Phase(val phase: RuntimePhase) : Next

    /** Die Stille danach; [durationMs] null = offen (∞). */
    data class Silence(val durationMs: Long?) : Next

    /** Eine weitere Atemübung im Plan (heute nur „Vorher atmen“ in umgekehrter Reihenfolge denkbar). */
    data class Breath(val name: String) : Next

    /** Danach ist der Lauf zu Ende (Nachspüren). */
    data object End : Next
}

/** Wo der Lauf steht; null außerhalb von [EngineState.Active] (Countdown, Ende, nichts läuft). */
fun positionOf(state: EngineState): Position? {
    val s = state as? EngineState.Active ?: return null
    val later = s.plan.segments.drop(s.segment + 1)
    val laterMs = later.sumOf { fixedMsOf(it) }
    val laterOpen = later.any { openOf(it) }
    val afterSegment = later.firstOrNull()?.let(::nextOf) ?: Next.End
    return when (val seg = s.current) {
        is Segment.Breath -> {
            val phase = s.phase
            val open = phase?.duration !is PhaseDuration.Fixed
            val rest = seg.timeline.drop(s.phaseIndex + 1)
            val segmentMs = (if (open) 0L else s.remainingMs) + rest.sumOf { fixedMsOf(it) }
            val segmentOpen = (phase != null && open) || rest.any { it.duration !is PhaseDuration.Fixed }
            Position(
                segment = s.segment,
                phase = phase,
                round = phase?.let { it.roundIndex + 1 } ?: 0,
                roundCount = phase?.roundCount ?: seg.rounds,
                phaseRemainingMs = if (phase == null || open) null else s.remainingMs,
                segmentRemainingMs = segmentMs,
                segmentOpen = segmentOpen,
                remainingMs = segmentMs + laterMs,
                remainingOpen = segmentOpen || laterOpen,
                next = rest.firstOrNull()?.let { Next.Phase(it) } ?: afterSegment,
                paused = s.paused,
                waiting = s.waiting,
            )
        }

        is Segment.Silence -> {
            val segmentMs = if (seg.durationMs != null) s.remainingMs else 0L
            val segmentOpen = seg.durationMs == null
            Position(
                segment = s.segment,
                phase = null,
                round = 0,
                roundCount = 0,
                phaseRemainingMs = null,
                segmentRemainingMs = segmentMs,
                segmentOpen = segmentOpen,
                remainingMs = segmentMs + laterMs,
                remainingOpen = segmentOpen || laterOpen,
                next = afterSegment,
                paused = s.paused,
                waiting = false,
            )
        }
    }
}

/**
 * Was die laufende Stille zeigt (RN-25: „12:48 verbleibend · nächster Gong in 2:48“, „Body-Scan · 7 von
 * 15“), rein aus dem Zustand. Texte kennt der Kern nicht.
 *
 * @property elapsedMs Aktive Zeit der Stille seit ihrem Beginn (ohne Pausen; bei ∞ „seit Beginn“).
 * @property remainingMs Rest bis zum Ende; null bei ∞.
 * @property nextGongInMs Bis zum nächsten Intervall-Gong; null, wenn keiner mehr kommt: ohne
 *   Intervall-Gong, am Ende (dort klingt der End-Gong) und bei „Zum Einschlafen“ in den stillen letzten
 *   Minuten. In der Pause steht der Wert still wie die Zeit.
 * @property guide Die Anleitung des Segments.
 * @property spoken So viele Sätze der Anleitung sind gesagt; beim Body-Scan nur die Stellen des Körpers.
 * @property speechCount So viele Sätze sind geplant (bei ∞ bis zum Horizont der Plan-Fabrik); beim
 *   Body-Scan die Stellen des Körpers ohne den Satz zum Ausklang, so heißt es am Ende „15 von 15“.
 * @property sleepEnding „Zum Einschlafen“: ohne End-Gong, der Bildschirm darf ausgehen.
 * @property endGong Am Ende klingt ein Gong („· Gong am Ende“).
 */
data class SilenceInfo(
    val elapsedMs: Long,
    val remainingMs: Long?,
    val nextGongInMs: Long?,
    val guide: SilenceGuide,
    val spoken: Int,
    val speechCount: Int,
    val sleepEnding: Boolean,
    val endGong: Boolean,
    val paused: Boolean,
)

/** Stand der laufenden Stille; null außerhalb einer Stille (Atmen, Countdown, Ende, nichts läuft). */
fun silenceInfoOf(state: EngineState): SilenceInfo? {
    val s = state as? EngineState.Active ?: return null
    val seg = s.current as? Segment.Silence ?: return null
    val elapsed = s.elapsedMs
    val said = seg.speech.take(s.spoken)
    val counts: (List<SpeechCue>) -> Int = if (seg.guide == SilenceGuide.BODY_SCAN) {
        { cues -> cues.count { it.text in MeditationCues.bodyScan } }
    } else {
        { cues -> cues.size }
    }
    return SilenceInfo(
        elapsedMs = elapsed,
        remainingMs = seg.durationMs?.let { (it - elapsed).coerceAtLeast(0L) },
        nextGongInMs = nextIntervalGongAt(seg, elapsed)?.let { it - elapsed },
        guide = seg.guide,
        spoken = counts(said),
        speechCount = counts(seg.speech),
        sleepEnding = seg.sleepEnding,
        endGong = seg.endGong && !seg.sleepEnding,
        paused = s.paused,
    )
}

/**
 * Zeitpunkt (aktive Zeit der Stille) des nächsten Intervall-Gongs nach derselben Regel wie der Kern
 * (`SessionEngine.maybeIntervalGong`): alle [Segment.Silence.gongEveryMs] ab Beginn, nicht am Ende und
 * bei „Zum Einschlafen“ nicht in den letzten [SLEEP_QUIET_MS].
 */
private fun nextIntervalGongAt(seg: Segment.Silence, elapsedMs: Long): Long? {
    val every = seg.gongEveryMs?.takeIf { it > 0L } ?: return null
    val next = (elapsedMs / every + 1) * every
    val quietFrom = seg.durationMs?.let { if (seg.sleepEnding) it - SLEEP_QUIET_MS else it }
    return next.takeUnless { quietFrom != null && it >= quietFrom }
}

private fun nextOf(seg: Segment): Next = when (seg) {
    is Segment.Breath -> Next.Breath(seg.name)
    is Segment.Silence -> Next.Silence(seg.durationMs)
}

private fun fixedMsOf(phase: RuntimePhase): Long = (phase.duration as? PhaseDuration.Fixed)?.millis ?: 0L

private fun fixedMsOf(seg: Segment): Long = when (seg) {
    is Segment.Breath -> seg.timeline.sumOf { fixedMsOf(it) }
    is Segment.Silence -> seg.durationMs ?: 0L
}

private fun openOf(seg: Segment): Boolean = when (seg) {
    is Segment.Breath -> seg.timeline.any { it.duration !is PhaseDuration.Fixed }
    is Segment.Silence -> seg.durationMs == null
}
