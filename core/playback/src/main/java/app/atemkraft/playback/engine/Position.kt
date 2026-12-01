package app.atemkraft.playback.engine

import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.RuntimePhase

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
