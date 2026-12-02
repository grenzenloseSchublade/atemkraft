package app.atemkraft.domain

/**
 * Anker einer Atemphase für die bildgenaue Atemfigur (G1, Bericht zum Test am S24): Der Kern meldet je Phase
 * (und je Pause oder Weiter) einen Anker, die Figur rechnet den Füllstand in jedem Bild selbst daraus
 * ([levelAt]). Vorher kam der Füllstand im 33-ms-Takt des Kerns, wurde aber nie beobachtet: Die Figur
 * sprang ein- bis zweimal je Sekunde oder stand eine ganze Phase lang.
 *
 * [type] die Phase (null = keine), Füllstand von [from] nach [to] über [durationMs] (0 = steht: offenes
 * Halten, Vorbereitung, Stille); [elapsedMs] davon waren zur Zeit [atMs] (Uhr des Kerns) vorbei. Läuft sie
 * ([running]), wächst die Zeit mit der Uhr, sonst steht sie (Pause). Kurve mit Stift: Der Abschnitt der
 * Phase im Atemzug beginnt bei [cycleStartMs], ist [cycleStepMs] lang, der Atemzug [cycleMs] (0 = keine
 * Kurve). [still]: die Stille (die Figur liegt).
 */
data class PhaseAnchor(
    val type: PhaseType? = null,
    val from: Float = 0f,
    val to: Float = from,
    val durationMs: Long = 0L,
    val elapsedMs: Long = 0L,
    val atMs: Long = 0L,
    val running: Boolean = false,
    val cycleStartMs: Long = 0L,
    val cycleStepMs: Long = 0L,
    val cycleMs: Long = 0L,
    val still: Boolean = false,
) {
    /** Vorbei in der Phase zur Zeit [nowMs] der Uhr des Kerns, höchstens die ganze Phase. */
    fun elapsedAt(nowMs: Long): Long {
        val passed = if (running) elapsedMs + (nowMs - atMs).coerceAtLeast(0L) else elapsedMs
        return if (durationMs > 0L) passed.coerceIn(0L, durationMs) else passed.coerceAtLeast(0L)
    }

    /** Ist die Phase zur Zeit [nowMs] ganz vorbei (oder steht sie)? Dann ändert sich das Bild bis zum nächsten Anker nicht. */
    fun settledAt(nowMs: Long): Boolean = !running || durationMs <= 0L || elapsedAt(nowMs) >= durationMs

    companion object {
        /** Ein Anker, der steht: Füllstand [level], Lage im Atemzug [cycle] 0…1 (Vorbereitung, Szenen, Ende). */
        fun standing(level: Float, type: PhaseType? = null, cycle: Float = 0f, still: Boolean = false): PhaseAnchor = PhaseAnchor(
            type = type,
            from = level,
            to = level,
            cycleStartMs = (cycle.coerceIn(0f, 1f) * CYCLE_UNIT_MS).toLong(),
            cycleMs = CYCLE_UNIT_MS,
            still = still,
        )

        /** Atemzug eines stehenden Ankers: Die Lage [standing] `cycle` gilt in diesem Maß. */
        private const val CYCLE_UNIT_MS = 10_000L
    }
}

/** Anteil der Phase 0…1 zur Zeit [nowMs] (0 bei einer Phase ohne Dauer). */
fun PhaseAnchor.progressAt(nowMs: Long): Float = if (durationMs > 0L) elapsedAt(nowMs).toFloat() / durationMs else 0f

/**
 * Füllstand der Figur zur Zeit [nowMs] der Uhr des Kerns: rein rechnend, je Bild aufgerufen. Der Weg zwischen
 * [PhaseAnchor.from] und [PhaseAnchor.to] folgt der Kurve der Phase ([BreathEase], G2): weich an den Wendepunkten.
 */
fun levelAt(anchor: PhaseAnchor, nowMs: Long): Float {
    if (anchor.from == anchor.to || anchor.durationMs <= 0L) return anchor.from
    return anchor.from + (anchor.to - anchor.from) * BreathEase.of(anchor.type).at(anchor.progressAt(nowMs))
}

/** Lage im Atemzug 0…1 zur Zeit [nowMs] (Kurve mit Stift): Beginn des Abschnitts plus der Anteil der Phase daran. */
fun cycleAt(anchor: PhaseAnchor, nowMs: Long): Float {
    if (anchor.cycleMs <= 0L) return 0f
    val inStep = anchor.cycleStepMs * anchor.progressAt(nowMs)
    return ((anchor.cycleStartMs + inStep) / anchor.cycleMs).coerceIn(0f, 1f)
}

/**
 * Vorankündigung des Wechsels (G8, Bericht zum Test am S24): 0 bis zur letzten Sekunde der Phase, dann gleichmäßig bis 1 am
 * Ende – die Figur hellt sich auf, bevor die Bewegung umkehrt. Phasen unter 2 s kündigen sich in ihrer zweiten Hälfte an
 * (sonst wäre die ganze Phase Ankündigung, etwa das Nachatmen von 1 s). Ohne feste Dauer (offenes Halten, stehend): 0.
 */
fun endingAt(anchor: PhaseAnchor, nowMs: Long): Float {
    if (anchor.durationMs <= 0L) return 0f
    val window = minOf(ANNOUNCE_MS, anchor.durationMs / 2).coerceAtLeast(1L)
    val left = anchor.durationMs - anchor.elapsedAt(nowMs)
    return if (left >= window) 0f else (1f - left.toFloat() / window).coerceIn(0f, 1f)
}

/** So lange vor dem Ende einer Phase kündigt die Figur den Wechsel an. */
const val ANNOUNCE_MS = 1_000L
