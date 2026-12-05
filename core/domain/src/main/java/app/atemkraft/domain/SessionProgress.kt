package app.atemkraft.domain

/**
 * Fortschritt der Gesamtsitzung (0..1) aus der Position im Ablauf. Rundenbasiert zählt jede Runde
 * gleich viel (passt zu „Runde x von y“), innerhalb der Runde gewichtet nach festen Phasen-Dauern.
 * Bei einer Runde ist das genau verstrichene ÷ gesamte Zeit. Offene Phasen (Wim-Hof-Halt) haben
 * keine bekannte Dauer – dort steht der Fortschritt still; hat eine Runde gar keine feste Dauer,
 * zählt jede Phase gleich.
 */
class SessionProgress(timeline: List<RuntimePhase>) {
    private val roundCount = timeline.firstOrNull()?.roundCount?.coerceAtLeast(1) ?: 1
    private val roundOf = IntArray(timeline.size) { timeline[it].roundIndex.coerceIn(0, roundCount - 1) }
    private val fixedMs = LongArray(timeline.size) { (timeline[it].duration as? PhaseDuration.Fixed)?.millis ?: 0L }

    /** Feste Dauer vor der Phase innerhalb ihrer Runde bzw. ihre Position in der Runde. */
    private val msBefore = LongArray(timeline.size)
    private val phasesBefore = IntArray(timeline.size)
    private val roundMs = LongArray(roundCount)
    private val roundPhases = IntArray(roundCount)

    init {
        for (i in timeline.indices) {
            val r = roundOf[i]
            msBefore[i] = roundMs[r]
            phasesBefore[i] = roundPhases[r]
            roundMs[r] += fixedMs[i]
            roundPhases[r]++
        }
    }

    /** Fortschritt in Phase [index], nachdem [phaseElapsedMs] ihrer festen Dauer verstrichen sind. */
    fun at(index: Int, phaseElapsedMs: Long): Float {
        if (index !in roundOf.indices) return if (index < 0) 0f else 1f
        val r = roundOf[index]
        val inRound = if (roundMs[r] > 0L) {
            (msBefore[index] + phaseElapsedMs.coerceIn(0L, fixedMs[index])).toFloat() / roundMs[r]
        } else {
            phasesBefore[index].toFloat() / roundPhases[r]
        }
        return ((r + inRound) / roundCount).coerceIn(0f, 1f)
    }
}
