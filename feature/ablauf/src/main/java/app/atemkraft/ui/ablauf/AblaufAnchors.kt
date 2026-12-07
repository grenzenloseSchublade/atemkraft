package app.atemkraft.ui.ablauf

import app.atemkraft.domain.ANNOUNCE_FADE_MS
import app.atemkraft.domain.ANNOUNCE_MS
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseSequence
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RuntimePhase
import app.atemkraft.domain.aims
import app.atemkraft.domain.announcedAgo
import app.atemkraft.domain.announcesChange
import app.atemkraft.domain.cycleAt
import app.atemkraft.domain.levelAt
import app.atemkraft.domain.stepIndexIn
import app.atemkraft.domain.withTurns
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.Segment
import app.atemkraft.ui.theme.v3.AtemMotion

// Anker der Atemfigur aus dem Zustand des Kerns (Start, Ziel, Ende einer Phase), als reine Funktionen außerhalb des
// ViewModels (Zielgerade 3.0, P0): Die Übergänge der Figur werden an ihnen abgestimmt, und so lassen sie sich ohne das
// ViewModel rechnen und prüfen. Das ViewModel ruft sie je Zustand des Kerns mit seiner Uhr auf (`AblaufViewModel.anchor`).

/** Anker zum Zustand des Kerns zur Zeit [now] (Uhr des Kerns). */
internal fun anchorOf(s: EngineState, now: Long): PhaseAnchor = when (s) {
    is EngineState.Preparing -> {
        val first = (s.plan.segments.firstOrNull() as? Segment.Breath)?.timeline?.firstOrNull()
        PhaseAnchor.standing(first?.circle?.from ?: 0f, first?.type, still = first == null)
    }

    is EngineState.Active -> {
        val phase = s.phase
        val seg = s.current
        if (seg !is Segment.Breath || phase == null) {
            PhaseAnchor.standing(0f, still = seg is Segment.Silence)
        } else {
            val total = (phase.duration as? PhaseDuration.Fixed)?.millis ?: 0L
            val cycle = seg.rhythm?.takeIf { it.steps.isNotEmpty() }
            // Lage im Atemzug (W1): der Abschnitt der Kurve, der zu dieser Phase gehört – nicht der Fortschritt der Übung; gezählt
            // ab dem Beginn der Runde (Wim Hof: nur die Atemzüge, das Halten danach liegt außerhalb).
            val k = cycle?.stepIndexIn(seg.timeline, s.phaseIndex)
            // Hat sich eine Phase davor angekündigt, und klingt ihr Licht noch nach? Dann am Anfang dieser weiter aus (kein Sprung).
            val ago = announcedAgo(s.phaseIndex) { i -> seg.timeline.getOrNull(i)?.let { it.type to ((it.duration as? PhaseDuration.Fixed)?.millis ?: 0L) } }
            // Zeigte die Phase davor ihr Ziel? Dann verblasst ihr Ziel-Schein am Anfang dieser weich (Eigentümer 2026-12-05).
            val before = seg.timeline.getOrNull(s.phaseIndex - 1)
            val aimBefore = before != null && aims(before.type, before.circle.from, before.circle.to, (before.duration as? PhaseDuration.Fixed)?.millis ?: 0L)
            PhaseAnchor(
                type = phase.type,
                from = phase.circle.from,
                to = phase.circle.to,
                durationMs = total,
                elapsedMs = if (total > 0L) (total - s.remainingMs).coerceIn(0L, total) else s.elapsedMs,
                atMs = now,
                // Auch das offene Halten läuft (s.waiting): Seine Zeit wächst mit der Uhr, die Figur glimmt und schimmert, und der Anker
                // bleibt über die 100-ms-Takte des Kerns derselbe.
                running = !s.paused && (total > 0L || s.waiting),
                cycleStartMs = if (k != null) cycle.steps.take(k).sumOf { it.millis } else 0L,
                cycleStepMs = if (k != null) cycle.steps[k].millis else 0L,
                cycleMs = if (k != null) cycle.cycleMillis else 0L,
                announcedAgoMs = ago,
                aimBefore = aimBefore,
                beforeRose = before != null && before.circle.to > before.circle.from,
            ).withTurns(TimelinePhases(seg.timeline), s.phaseIndex) // Umkehr, Ziel der Folgephase, Halten davor (P4)
        }
    }

    else -> PhaseAnchor.standing(0f)
}

/**
 * Der Anker [this] nach [prev] (Review 2026-12-08, §2b-4): Folgt er auf ein offenes Halten, das lief (der Tipp), klingt
 * dessen Glimmen am Anfang dieser Phase aus ([PhaseAnchor.released]), statt in einem Bild abzureißen; losgelassen am Anfang dieser
 * Phase. Setzt er dieselbe Phase fort (Takt des Kerns, Pause, Weiter), behält er, was dort ausklingt.
 */
internal fun PhaseAnchor.after(prev: PhaseAnchor): PhaseAnchor = when {
    samePhaseAs(prev) -> if (prev.released != null) copy(released = prev.released, releasedAtMs = prev.releasedAtMs) else this

    prev.open && (prev.type == PhaseType.HOLD_FULL || prev.type == PhaseType.HOLD_EMPTY) && type != null && !still ->
        copy(released = prev, releasedAtMs = atMs - elapsedMs)

    else -> this
}

/** Dieselbe Phase wie [other] (nur Zeit und Lauf dürfen sich unterscheiden). */
private fun PhaseAnchor.samePhaseAs(other: PhaseAnchor): Boolean = type == other.type && from == other.from && to == other.to &&
    durationMs == other.durationMs && cycleStartMs == other.cycleStartMs && cycleMs == other.cycleMs && still == other.still

/** Die Phasen des Ablaufs als Folge für Umkehr und Übergabe ([withTurns]); außerhalb gibt es keine (kein Kreis). */
private class TimelinePhases(private val timeline: List<RuntimePhase>) : PhaseSequence {
    override val count: Int get() = timeline.size

    override fun inside(index: Int): Boolean = index in timeline.indices

    override fun typeAt(index: Int): PhaseType? = timeline[index].type

    override fun fromAt(index: Int): Float = timeline[index].circle.from

    override fun toAt(index: Int): Float = timeline[index].circle.to

    override fun millisAt(index: Int): Long = (timeline[index].duration as? PhaseDuration.Fixed)?.millis ?: 0L
}

/**
 * Anker nach dem Ende (Nachklang ohne Sprung, AT-07; Eigentümer „Übergänge abgehackt“): Die Figur bleibt, wo der Lauf sie
 * zuletzt hatte ([last] zur Zeit [now]), und sinkt von dort weich nach leer – über die Zeit des Nachklangs, und nur, wenn sie
 * nicht schon leer ist (fast jede Übung endet leer: Resonanz, Seufzer nach dem Ausatmen, Box nach dem Halten unten). Vorher
 * begann der Nachklang immer bei voll. Licht, Ziel-Schein und Lage im Atemzug klingen aus, statt abzureißen; eine Stille
 * bleibt liegen. Ein Ende mit Wechsel-Ankündigung gibt es nicht ([PhaseAnchor.afterglow]): Vorher sollte die Dauer allein das
 * sichern (der sinkende Anker reicht über den Nachklang hinaus), doch beim Überblenden zum Ende liest die gehende Figur den Anker
 * weiter, und ihre letzte Sekunde glomm auf (Zielgerade 3.0, M4). Klingt die Ankündigung einer Umkehr am Anfang der letzten Phase
 * noch aus ([PhaseAnchor.turnOutMs]), klingt sie hier weiter aus; ein neues Ziel taucht nicht mehr auf. Ist die Figur schon leer,
 * dauert der Anker so lange, wie das alte Ziel verblasst ([AtemMotion.AimOut]) – vorher 700 ms, das Verblassen in 1,5 s (W2) stand
 * sonst nach der Hälfte still. Wer mitten in einer Phase oder im offenen Halten beendet, dessen letzte Lage klingt aus
 * ([PhaseAnchor.released]).
 */
internal fun endAnchorOf(last: PhaseAnchor, now: Long): PhaseAnchor {
    if (last.still || last.type == null) return last.copy(elapsedMs = last.elapsedAt(now), atMs = now, running = false)
    val level = levelAt(last, now)
    val sinking = if (level > 0f) AtemMotion.Afterglow + ANNOUNCE_MS else maxOf(ANNOUNCE_FADE_MS, AtemMotion.AimOut.toLong())
    // Beendet mitten in der Phase (oder im offenen Halten): Ihr Licht klingt aus, wie es beim Beenden stand (Review 2026-12-08) –
    // Rand, Ziel-Scheine, Halten. Vorher rissen Ankündigung, Vorlauf, nächstes Ziel und Verglimmen in einem Bild ab, und das alte
    // Ziel sprang an die Lage der Figur.
    if (last.durationMs <= 0L || last.elapsedAt(now) + ENDED_SLACK_MS < last.durationMs) {
        return PhaseAnchor(
            type = PhaseType.EXHALE,
            from = level,
            to = 0f,
            durationMs = sinking,
            atMs = now,
            running = true,
            cycleStartMs = (cycleAt(last, now) * last.cycleMs).toLong(),
            cycleMs = last.cycleMs,
            afterglow = true,
            released = last,
            releasedAtMs = now,
        )
    }
    return PhaseAnchor(
        type = PhaseType.EXHALE,
        from = level,
        to = 0f,
        durationMs = sinking,
        atMs = now,
        running = true,
        cycleStartMs = (cycleAt(last, now) * last.cycleMs).toLong(),
        cycleMs = last.cycleMs,
        announcedAgoMs = endedAgo(last, now),
        aimBefore = aims(last.type, last.from, last.to, last.durationMs),
        beforeRose = last.to > last.from,
        afterglow = true,
        turnOutMs = last.turnOutMs,
        turnAgoMs = last.turnAgoMs + last.elapsedAt(now),
    )
}

/** So knapp vor ihrem Ende gilt eine Phase beim Ende als ganz gelaufen (Uhr des Kerns und der Oberfläche liegen ein paar ms auseinander). */
private const val ENDED_SLACK_MS = 100L

/**
 * Wie lange vor [now] das Licht der Ankündigung zu klingen begann, das am Ende noch nachklingt ([PhaseAnchor.announcedAgoMs]):
 * 0, wenn die letzte Phase sich angekündigt hat und ganz gelaufen ist (ihr Licht stand voll); ihr eigenes Ausklingen läuft weiter;
 * sonst keines. Wer mitten in der Phase beendet, sah kein volles Licht – es leuchtet am Ende nicht noch einmal auf.
 */
private fun endedAgo(last: PhaseAnchor, now: Long): Long? {
    val elapsed = last.elapsedAt(now)
    if (announcesChange(last.type, last.durationMs) && elapsed >= last.durationMs) return 0L
    return last.announcedAgoMs?.let { it + elapsed }
}
