package app.atemkraft.cue

import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.PhaseType

/**
 * Auslöser für einen Begleit-Reiz (Ton/Haptik) beim Wechsel in eine neue Phase.
 * Bewusst gröber als [PhaseType], weil mehrere Phasentypen denselben Reiz teilen.
 */
enum class CueEvent { INHALE, EXHALE, HOLD, FINISH }

/** Welcher Reiz gehört zum Beginn einer Phase dieses Typs. */
fun PhaseType.toCueEvent(): CueEvent = when (this) {
    PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> CueEvent.INHALE
    PhaseType.EXHALE -> CueEvent.EXHALE
    PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY, PhaseType.REST -> CueEvent.HOLD
}

/**
 * Audio-Info zum Phasenbeginn für den durchgehenden Ton (Typ + Dauer; open = ohne feste Dauer).
 * Liegt bei den Reizen, weil der Ablauf-Kern (`EngineAudioAdapter`) und die Editor-Vorschau
 * (`PreviewCuePlayer`) sie gleichermaßen an die Ton-Ausgabe geben. Beim Fortsetzen mitten in der
 * Phase ist [durationMs] die Restdauer und [elapsedMs] der schon vergangene Teil: Der Glide geht
 * an der Tonhöhe weiter, bei der die Pause begann (S-19). [next]: Füllstand der folgenden Phase desselben Atmens, wenn sie eine
 * feste Dauer hat – danach lehnt sich der Dauerton am Ende eines festen Haltens (Zielgerade 3.0, P4b); sonst null.
 */
data class PhaseAudio(
    val type: PhaseType,
    val durationMs: Long,
    val open: Boolean,
    val level: BreathLevel? = null,
    val elapsedMs: Long = 0L,
    val next: BreathLevel? = null,
)
