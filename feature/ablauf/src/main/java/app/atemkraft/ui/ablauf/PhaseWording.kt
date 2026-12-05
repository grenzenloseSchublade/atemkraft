package app.atemkraft.ui.ablauf

import androidx.compose.runtime.Immutable
import app.atemkraft.domain.BRIEF_PHASE_MS
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RuntimePhase

/**
 * Was die Mitte beim Atmen zu einer Phase sagt (Eigentümer 2026-12-05 am S24 zum Seufzer: „was nicht stimmt ist das schnelle Wechseln
 * der Ansagen … und die Schnelligkeit, mit der sich die Worte ändern. Das wirkt abgehackt.“). Das große Wort steht mindestens so lange
 * wie eine ganze Phase ab [BRIEF_PHASE_MS]; kürzere Phasen bündelt die Mitte:
 *
 * - **Teilphase** (das Nachatmen des Seufzers immer, sonst eine kurze Phase nach einer langen, die ihre Richtung fortsetzt – Halten,
 *   Ruhe, dieselbe Art; ein kurzes Umkehren ein ↔ aus hat sein eigenes Wort): Das Wort davor bleibt stehen ([type],
 *   [label]), darunter blendet leise eine Ergänzung ein ([addition], „… und noch etwas nach“).
 * - **Schnelle Folge** (mehrere kurze Phasen hintereinander, Feueratmung): ein ruhiges Sammelwort für die ganze Folge ([beat], „im Takt“)
 *   statt zweimal je Sekunde „aus“ und „ein“.
 *
 * [note]: der Hinweis, der zum Wort gehört – er wechselt nur, wenn sich sein Text ändert (die Teilphase behält den Hinweis des Worts,
 * die schnelle Folge den ihrer ersten Phase). [wordMs]: so lange steht das Wort (samt seiner Teilphasen bzw. die ganze Folge), für
 * die Drossel der Live-Region; null bei offener Phase.
 */
@Immutable
data class PhaseWording(
    val type: PhaseType? = null,
    val label: String? = null,
    val beat: Boolean = false,
    val addition: PhaseType? = null,
    val note: String? = null,
    val wordMs: Long? = null,
)

/** Wie die Mitte die Phase [index] von [timeline] nennt ([PhaseWording]); eine leere Nennung außerhalb. */
fun phaseWording(timeline: List<RuntimePhase>, index: Int): PhaseWording {
    val phase = timeline.getOrNull(index) ?: return PhaseWording()
    if (timeline.inBeat(index)) {
        var start = index
        while (timeline.brief(start - 1)) start--
        var end = index
        while (timeline.brief(end + 1)) end++
        return PhaseWording(beat = true, note = timeline[start].note, wordMs = (start..end).sumOf { timeline[it].fixedMs() ?: 0L })
    }
    if (timeline.partial(index)) {
        val base = phaseWording(timeline, index - 1)
        if (!base.beat) return base.copy(addition = phase.type)
    }
    // Das Wort steht samt der Teilphasen, die ihm folgen.
    var end = index
    while (timeline.partial(end + 1)) end++
    val wordMs = phase.fixedMs()?.let { own -> own + (index + 1..end).sumOf { timeline[it].fixedMs() ?: 0L } }
    return PhaseWording(type = phase.type, label = phase.label, note = phase.note, wordMs = wordMs)
}

private fun RuntimePhase.fixedMs(): Long? = (duration as? PhaseDuration.Fixed)?.millis

/** Kurze Phase mit fester Dauer (unter [BRIEF_PHASE_MS]); false außerhalb. */
private fun List<RuntimePhase>.brief(i: Int): Boolean = getOrNull(i)?.fixedMs()?.let { it < BRIEF_PHASE_MS } ?: false

/** Teil einer schnellen Folge: kurz, und davor oder danach steht noch eine kurze Phase. */
private fun List<RuntimePhase>.inBeat(i: Int): Boolean = brief(i) && (brief(i - 1) || brief(i + 1))

/**
 * Teilphase: das Nachatmen oder eine kurze Phase, die die Richtung davor fortsetzt und nicht zu einer schnellen Folge gehört – nie
 * die erste. Ein kurzes Umkehren (eigenes Muster „1 s ein, 4 s aus“) ist keine Teilphase: Es bekommt sein eigenes Wort, sonst stünde
 * beim Einatmen groß „aus“.
 */
private fun List<RuntimePhase>.partial(i: Int): Boolean {
    val phase = getOrNull(i) ?: return false
    return i > 0 && !inBeat(i) && !inBeat(i - 1) && (phase.type == PhaseType.INHALE_TOP_UP || (brief(i) && continues(i)))
}

/** Setzt die Phase [i] die Richtung davor fort? Halten und Ruhe immer, ein und aus nur nach ihresgleichen. */
private fun List<RuntimePhase>.continues(i: Int): Boolean = when (this[i].type) {
    PhaseType.INHALE, PhaseType.EXHALE -> this[i - 1].type == this[i].type
    else -> true
}
