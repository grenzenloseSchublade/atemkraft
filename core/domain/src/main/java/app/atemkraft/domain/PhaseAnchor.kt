package app.atemkraft.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos

/**
 * Anker einer Atemphase für die bildgenaue Atemfigur (G1, Bericht zum Test am S24): Der Kern meldet je Phase
 * (und je Pause oder Weiter) einen Anker, die Figur rechnet den Füllstand in jedem Bild selbst daraus
 * ([levelAt]). Vorher kam der Füllstand im 33-ms-Takt des Kerns, wurde aber nie beobachtet: Die Figur
 * sprang ein- bis zweimal je Sekunde oder stand eine ganze Phase lang.
 *
 * [type] die Phase (null = keine), Füllstand von [from] nach [to] über [durationMs] (0 = ohne feste Dauer: offenes
 * Halten, Vorbereitung, Stille); [elapsedMs] davon waren zur Zeit [atMs] (Uhr des Kerns) vorbei. Läuft sie
 * ([running]), wächst die Zeit mit der Uhr – auch im offenen Halten, das auf den Tipp wartet –, sonst steht sie (Pause).
 * Kurve mit Stift: Der Abschnitt der Phase im Atemzug beginnt bei [cycleStartMs], ist [cycleStepMs] lang, der Atemzug
 * [cycleMs] (0 = die Phase liegt außerhalb des Rhythmus, etwa das Halten bei Wim Hof). [still]: die Stille (die Figur
 * liegt). [announcedAgoMs]: Vor so vielen ms endete die letzte Phase, die sich angekündigt hat ([announcedAgo]); ihr Licht klingt
 * am Anfang dieser Phase aus ([endingAt]). null: keine, deren Licht noch nachklingt. [aimBefore]: Die Phase davor zeigte ihr Ziel
 * ([aims]) – ihr Ziel-Schein verblasst am Anfang dieser Phase, statt abzureißen; [beforeRose]: Sie hob den Füllstand (ihr Ziel
 * lag über ihrem Anfang). Daran zeichnet die Glutkugel den verblassenden Schein auf derselben Seite wie zuvor, und eine Phase, die
 * in derselben Richtung weiterführt (Nachatmen des Seufzers), lässt das Ziel weiterwandern statt überzublenden. [afterglow]: der
 * Anker des Nachklangs nach dem Ende – nach ihm kommt kein Wechsel, also kündigt er keinen an ([endingAt]).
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
    val announcedAgoMs: Long? = null,
    val aimBefore: Boolean = false,
    val beforeRose: Boolean = false,
    val afterglow: Boolean = false,
) {
    /** Vorbei in der Phase zur Zeit [nowMs] der Uhr des Kerns, höchstens die ganze Phase. */
    fun elapsedAt(nowMs: Long): Long {
        val passed = if (running) elapsedMs + (nowMs - atMs).coerceAtLeast(0L) else elapsedMs
        return if (durationMs > 0L) passed.coerceIn(0L, durationMs) else passed.coerceAtLeast(0L)
    }

    /**
     * Ist die Phase zur Zeit [nowMs] ganz vorbei (oder steht sie)? Dann ändert sich das Bild bis zum nächsten Anker nicht. Eine
     * laufende Phase ohne feste Dauer (offenes Halten) wird nie fertig: Die Figur glimmt und schimmert weiter, bis der Tipp kommt.
     */
    fun settledAt(nowMs: Long): Boolean = !running || (durationMs > 0L && elapsedAt(nowMs) >= durationMs)

    /** Ist ohne feste Dauer und läuft (offenes Halten, das auf den Tipp wartet)? */
    val open: Boolean get() = running && durationMs <= 0L

    /**
     * Setzt [next] diesen Anker nur fort (gleiche Phase, gleicher Lauf, die Zeit stimmt bis auf [slackMs])? Dann bleibt der Anker
     * stehen, und nichts setzt sich neu zusammen – auch nicht im offenen Halten, wo der Kern alle 100 ms meldet (G1).
     */
    fun continuedBy(next: PhaseAnchor, slackMs: Long): Boolean = copy(elapsedMs = next.elapsedMs, atMs = next.atMs) == next &&
        abs(elapsedAt(next.atMs) - next.elapsedMs) <= slackMs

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
 * Kündigt eine Phase den Wechsel an ([endingAt])? Nur mit fester Dauer ab [BRIEF_PHASE_MS]: Kürzere Phasen sind Teilphasen (Feueratmung,
 * kurzes Nachatmen) – leuchteten sie je Wechsel auf, flackerte die Figur (Feueratmung: zweimal je Sekunde, Eigentümer 2026-12-05). Das
 * Nachatmen kündigt nie an: Es leuchtet selbst auf und klingt ab, eine Ankündigung darüber nähme ihm das Abklingen.
 */
fun announcesChange(type: PhaseType?, durationMs: Long): Boolean = durationMs >= BRIEF_PHASE_MS && type != PhaseType.INHALE_TOP_UP

/**
 * Wie lange vor Beginn der Phase [index] die letzte Phase endete, die sich angekündigt hat ([announcesChange]) – solange ihr Licht
 * noch nachklingt ([ANNOUNCE_FADE_MS]), sonst null. Kurze Phasen dazwischen zählen mit: Das Ausklingen läuft über sie hinweg weiter,
 * statt an ihrem Ende abzureißen. [phaseAt] liefert Art und feste Dauer (0 = offen) der Phase an einer Stelle, null außerhalb.
 */
fun announcedAgo(index: Int, phaseAt: (Int) -> Pair<PhaseType?, Long>?): Long? {
    var ago = 0L
    var i = index - 1
    while (ago < ANNOUNCE_FADE_MS) {
        val (type, ms) = phaseAt(i) ?: return null
        if (announcesChange(type, ms)) return ago
        if (ms <= 0L) return null
        ago += ms
        i--
    }
    return null
}

/**
 * [announcedAgo] im Atemzug, der im Kreis läuft (Raum, Vorschau: vom Ende des Atemzugs in den nächsten), für den Abschnitt [index].
 * Je Bild gerufen, darum ohne Lambda, Paar und Iterator.
 */
fun BreathRhythm.announcedAgoInCycle(index: Int): Long? {
    if (steps.isEmpty()) return null
    var ago = 0L
    var i = index - 1
    while (ago < ANNOUNCE_FADE_MS) {
        val step = steps[i.mod(steps.size)]
        if (announcesChange(step.type, step.millis)) return ago
        if (step.millis <= 0L) return null
        ago += step.millis
        i--
    }
    return null
}

/**
 * Vorankündigung des Wechsels (G8, Bericht zum Test am S24): 0 bis zur letzten Sekunde der Phase, dann baut sich das Licht weich
 * auf (langsam beginnend, oben ohne Knick) bis 1 am Ende – die Figur hellt sich auf, bevor die Bewegung umkehrt. Phasen unter 2 s
 * kündigen sich in ihrer zweiten Hälfte an; Teilphasen gar nicht ([announcesChange]). Ohne feste Dauer (offenes Halten, stehend): 0.
 * Der Nachklang ([PhaseAnchor.afterglow]) auch nicht: Seine letzte Sekunde fiel in die Ausblendung zum Ende, und die gehende Figur
 * glomm kurz auf, statt zu erlöschen (Zielgerade 3.0, M4).
 *
 * Nach dem Wechsel ([PhaseAnchor.announcedAgoMs]) klingt das Licht in [ANNOUNCE_FADE_MS] weich aus – über die Phasengrenze hinweg,
 * je Bild aus dem Anker gerechnet: kein Sprung, kein Knick im Wendepunkt (Eigentümer 2026-12-05: „Generell kann der Übergang
 * schöner/besser von dem Highlight zu der anderen Richtung des Atems gehen.“ – vorher erlosch es in 250 ms gleichmäßig, bei
 * Phasen unter 1 s in einem Bild).
 */
fun endingAt(anchor: PhaseAnchor, nowMs: Long): Float {
    val elapsed = anchor.elapsedAt(nowMs)
    val ago = anchor.announcedAgoMs
    val fading = if (ago != null && ago + elapsed < ANNOUNCE_FADE_MS) 1f - smooth((ago + elapsed).toFloat() / ANNOUNCE_FADE_MS) else 0f
    if (anchor.afterglow || !announcesChange(anchor.type, anchor.durationMs)) return fading
    val window = minOf(ANNOUNCE_MS, anchor.durationMs / 2).coerceAtLeast(1L)
    val left = anchor.durationMs - elapsed
    val rising = if (left >= window) 0f else smooth(1f - left.toFloat() / window)
    return maxOf(fading, rising)
}

/**
 * Zeigt die Phase ihr Ziel (Ziel-Schein, Eigentümer 2026-12-05: „Start und Ende einer jeden Visualisierung des Atems muss erkennbar
 * sein“)? Wenn sie den Füllstand von [from] nach [to] bewegt und eine feste Dauer ab [BRIEF_PHASE_MS] hat – Halten hat sein Ziel
 * erreicht, offenes Halten keines. Teilphasen nicht (Feueratmung: der Schein spränge zweimal je Sekunde), das Nachatmen des
 * Seufzers doch: Sein Ziel liegt über der ersten Spitze, bis voll.
 */
fun aims(type: PhaseType?, from: Float, to: Float, durationMs: Long): Boolean = from != to && durationMs > 0L &&
    (durationMs >= BRIEF_PHASE_MS || type == PhaseType.INHALE_TOP_UP)

/** Weicher Verlauf 0…1 (Kosinus): langsam am Anfang und am Ende, ohne Knick – wie [BreathEase.IN_OUT]. */
private fun smooth(x: Float): Float = ((1.0 - cos(PI * x.coerceIn(0f, 1f))) / 2.0).toFloat()

/** So lange vor dem Ende einer Phase kündigt die Figur den Wechsel an. */
const val ANNOUNCE_MS = 1_000L

/** So lange klingt das Licht der Ankündigung nach dem Wechsel aus (bis 2026-12-05 250 ms, gleichmäßig). */
const val ANNOUNCE_FADE_MS = 700L

/**
 * Kürzere Phasen sind Teilphasen (Eigentümer 2026-12-05): Sie haben kein eigenes großes Wort (die Mitte bündelt sie, `phaseWording`)
 * und keine eigene Vorankündigung ([announcesChange]) – sonst wechselten Wort und Licht schneller, als man lesen und atmen kann.
 */
const val BRIEF_PHASE_MS = 1_500L
