package app.atemkraft.domain

import kotlin.math.roundToLong

/**
 * Ein Abschnitt der Rhythmuskurve: Phase [type] (Name [label] wie in der Session, sonst nach Typ),
 * [millis] lang, Füllstand der Lunge von [level] `from` bis `to` (0 = leer, 1 = voll).
 */
data class BreathStep(val type: PhaseType, val label: String?, val millis: Long, val level: BreathLevel) {
    /**
     * Obere Seite (Einatem-Farbe)? Einatmen und Nachatmen immer, Ausatmen nie, ein Halten ab halb
     * voller Lunge – dieselbe Regel wie in der Kurve des Muster-Editors ([FreePattern.isUpperLevel]).
     */
    val upper: Boolean
        get() = when (type) {
            PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> true
            PhaseType.EXHALE -> false
            else -> FreePattern.isUpperLevel(level.from)
        }

    /** Halten (gestrichelt): Füllstand bleibt stehen. */
    val hold: Boolean get() = type == PhaseType.HOLD_FULL || type == PhaseType.HOLD_EMPTY
}

/**
 * Ein Atemzug einer Übung als Kurve für die Detailseite ([breathRhythm]): [steps] in ihrer
 * Reihenfolge, Füllstände stetig wie beim Atemkreis ([CircleFractions]). [firstPartOnly]: Die
 * Übung hat je Runde mehrere Teile (Wim Hof: Atemzüge, dann Halten bis zum Atemreiz); gezeigt
 * ist nur die Atemfolge, mit der jede Runde beginnt. Als [PhaseSequence] läuft er im Kreis (jede Stelle gibt es, gezählt im Atemzug).
 */
data class BreathRhythm(val steps: List<BreathStep>, val firstPartOnly: Boolean = false) : PhaseSequence {
    /** Dauer des Atemzugs in Millisekunden. */
    val cycleMillis: Long = steps.sumOf { it.millis }

    override val count: Int get() = steps.size

    override fun inside(index: Int): Boolean = steps.isNotEmpty()

    override fun typeAt(index: Int): PhaseType? = steps[index.mod(steps.size)].type

    override fun fromAt(index: Int): Float = steps[index.mod(steps.size)].level.from

    override fun toAt(index: Int): Float = steps[index.mod(steps.size)].level.to

    override fun millisAt(index: Int): Long = steps[index.mod(steps.size)].millis

    /** Füllstand nach [millis] ab Beginn des Atemzugs (läuft im Kreis), je Abschnitt auf der Kurve der Phase ([BreathEase]) wie in der Sitzung. */
    fun levelAt(millis: Long): Float {
        if (cycleMillis <= 0L) return 0f
        var rest = millis.mod(cycleMillis)
        steps.forEach { step ->
            if (rest < step.millis) {
                val fraction = BreathEase.of(step.type).at(rest.toFloat() / step.millis)
                return step.level.from + (step.level.to - step.level.from) * fraction
            }
            rest -= step.millis
        }
        return steps.last().level.to
    }

    /** Der Abschnitt nach [millis] ab Beginn des Atemzugs (läuft im Kreis); null ohne Abschnitte. */
    fun stepAt(millis: Long): BreathStep? {
        if (cycleMillis <= 0L) return steps.firstOrNull()
        var rest = millis.mod(cycleMillis)
        steps.forEach { step ->
            if (rest < step.millis) return step
            rest -= step.millis
        }
        return steps.lastOrNull()
    }

    /**
     * Gleiche Abschnitte direkt hintereinander zusammengefasst, mit ihrer Anzahl – für die Zeile
     * unter der Kurve („3 × Einatmen 2 s“ bei Dirgha statt dreimal dasselbe).
     */
    fun groups(): List<Pair<BreathStep, Int>> = buildList {
        steps.forEach { step ->
            val last = lastOrNull()
            if (last != null && last.first.sameAs(step)) set(lastIndex, last.first to last.second + 1) else add(step to 1)
        }
    }

    private fun BreathStep.sameAs(other: BreathStep) = type == other.type && label == other.label && millis == other.millis
}

/**
 * Welcher Abschnitt dieses Atemzugs die Phase [index] der [timeline] ist (Kurve mit Stift, R3) – oder null, wenn sie nicht dazu
 * gehört. Gezählt wird ab dem Beginn ihrer Runde, nicht über die ganze Übung: Bei Übungen aus mehreren Teilen
 * ([BreathRhythm.firstPartOnly], Wim Hof: 30 Atemzüge, dann Halten bis zum Atemreiz, Erholungsatem, Halten) zeigt der Rhythmus
 * nur den ersten Teil; die Phasen danach liegen außerhalb, und in der zweiten Runde beginnt das Zählen neu. Vorher lag dort
 * jedes Einatmen auf dem Abschnitt „aus“, und das Band stand 30 Atemzüge lang.
 */
fun BreathRhythm.stepIndexIn(timeline: List<RuntimePhase>, index: Int): Int? {
    val phase = timeline.getOrNull(index) ?: return null
    if (steps.isEmpty()) return null
    var start = index
    while (start > 0 && timeline[start - 1].roundIndex == phase.roundIndex) start--
    // Alle Phasen der Runde bis hier folgen dem Rhythmus; die erste, die abweicht, beendet seinen Teil.
    for (j in start..index) if (timeline[j].type != steps[(j - start) % steps.size].type) return null
    return (index - start) % steps.size
}

/**
 * Ein Atemzug der Übung für die Rhythmuskurve oben auf der Detailseite – oder null, wo er nichts
 * Wahres zeigen würde (Nutzer 2026-10-30):
 * - Programme ohne Takt (`guided = false`): keine Kurve.
 * - Ein Teil je Runde: seine Phasen; zwei gleiche Hälften, die sich nur in der Seite
 *   unterscheiden (Nadi Shodhana), zählen einmal wie auf der Karte ([cardBreath]).
 * - Mehrere Teile je Runde (Wim Hof): nur der erste, [BreathRhythm.firstPartOnly] – auch bei einer
 *   gewählten Runde, die ebenso damit beginnt (sonst verschwände die Kurve beim Runden-Stepper).
 *   Kontinuierliche Übungen kürzt [adjusted] ohnehin auf ihren ersten Teil.
 * - Offene Phasen (Halten bis zum Tipp), Phasen unter 1 s (Feueratmung: ein Punkt, der hin und
 *   her zuckt, wäre nicht ruhig) und freies Atmen ([PhaseType.REST]): keine Kurve.
 *
 * Atmen in Stufen (Viloma, Dirgha) zeigt seine Stufen aus [Phase.level], Doppel-Einatmen (Seufzer)
 * steigt erst bis [CircleFractions.PARTIAL_FULL], dann bis voll – wie der Atemkreis.
 */
fun Exercise.breathRhythm(): BreathRhythm? {
    if (!guided) return null
    val first = segments.firstOrNull() ?: return null
    val firstPartOnly = segments.size > 1
    val phases = first.phases.oneHalfIfMirrored().map { perRound(it, 0) }
    if (phases.isEmpty()) return null
    if (phases.any { it.type == PhaseType.REST }) return null
    if (phases.any { (it.duration as? PhaseDuration.Fixed)?.millis?.let { ms -> ms < MIN_STEP_MILLIS } != false }) return null
    val timeline = CircleFractions.assign(
        phases.map { phase ->
            RuntimePhase(phase.type, phase.duration, phase.label, phase.note, phase.side, roundIndex = 0, roundCount = 1, level = phase.level)
        },
    )
    val steps = timeline.map { phase ->
        BreathStep(phase.type, phase.label, (phase.duration as PhaseDuration.Fixed).millis, phase.circle)
    }
    return BreathRhythm(steps, firstPartOnly)
}

/**
 * Ein Durchlauf der freien Folge als Atemzug für die kleinen Kurven (Mini-Kurve der Vorlagen und des
 * Musters des Tages): Füllstände aus [FreePattern.levels], Halten ab halb voll als „Halten voll“,
 * sonst „Halten leer“ – so gilt dieselbe Seite wie in der Kurve des Editors
 * ([FreePattern.isUpperSide] = [BreathStep.upper]).
 */
fun FreePattern.breathRhythm(): BreathRhythm {
    val levels = levels()
    return BreathRhythm(
        phases.mapIndexed { i, phase ->
            val type = when (phase.type) {
                FreePhaseType.IN -> PhaseType.INHALE
                FreePhaseType.OUT -> PhaseType.EXHALE
                FreePhaseType.HOLD -> if (FreePattern.isUpperLevel(levels[i].from)) PhaseType.HOLD_FULL else PhaseType.HOLD_EMPTY
            }
            BreathStep(type, null, phase.seconds * MILLIS_PER_SECOND, levels[i])
        },
    )
}

private const val MILLIS_PER_SECOND = 1000L

/**
 * Rhythmusbild einer Muster-Karte der Atemlehre ([LorePattern.rhythm]) als Atemzug für die graue
 * Rhythmuskurve der Yoga-Lehre v3 (RN-38, `RhythmLine`; KOMP-04: in Listen keine Atemfigur). Ein Atemzug
 * steigt von leer bis voll und fällt wieder; Stufen (Viloma) teilen den Weg nach ihren Sekunden, Halten
 * steht waagrecht auf seiner Höhe. Beginnt die Karte mit dem Ausatmen (Kapalabhati: Stoß, dann passives
 * Einatmen), beginnt der Zug voll. Passives Einatmen zählt wie Einatmen; das Bild bleibt eine Linie.
 */
fun LorePattern.breathRhythm(): BreathRhythm {
    val steps = mutableListOf<BreathStep>()
    var level = if (rhythm.firstOrNull { it.moves() }?.type == PhaseType.EXHALE) 1f else 0f
    var i = 0
    while (i < rhythm.size) {
        val first = rhythm[i]
        if (!first.moves()) {
            steps += BreathStep(first.type, null, first.millis(), BreathLevel.at(level))
            i++
            continue
        }
        // Ein Weg nach oben oder unten: Schritte derselben Richtung, Halten dazwischen, bis die Richtung wechselt.
        val rising = first.rising()
        var end = i
        while (end < rhythm.size && (!rhythm[end].moves() || rhythm[end].rising() == rising)) end++
        val run = rhythm.subList(i, end)
        val total = run.filter { it.moves() }.sumOf { it.seconds }
        val start = level
        var done = 0.0
        run.forEach { step ->
            if (!step.moves()) {
                steps += BreathStep(step.type, null, step.millis(), BreathLevel.at(level))
            } else {
                done += step.seconds
                val share = (done / total).toFloat()
                val next = (if (rising) start + (1f - start) * share else start * (1f - share)).coerceIn(0f, 1f)
                steps += BreathStep(step.type, null, step.millis(), BreathLevel(level, next))
                level = next
            }
        }
        i = end
    }
    return BreathRhythm(steps)
}

/** Ein- oder Ausatmen (bewegt die Lunge); Halten und freies Atmen nicht. */
private fun RhythmStep.moves() = type == PhaseType.INHALE || type == PhaseType.INHALE_TOP_UP || type == PhaseType.EXHALE

private fun RhythmStep.rising() = type != PhaseType.EXHALE

private fun RhythmStep.millis(): Long = (seconds * MILLIS_PER_SECOND).roundToLong()

/** Kürzeste Phase, die die Kurve zeigt (1 s). */
private const val MIN_STEP_MILLIS = 1000L

/**
 * Die erste Hälfte, wenn die Folge aus zwei Hälften mit gleichen Typen und Dauern besteht, die sich
 * nur in der Seite unterscheiden (Nadi Shodhana: links ein, rechts aus, rechts ein, links aus);
 * sonst die Folge selbst. Gemeinsam für [cardBreath] und [breathRhythm].
 */
internal fun List<Phase>.oneHalfIfMirrored(): List<Phase> {
    val half = size / 2
    val halves = size % 2 == 0 && size >= 4 &&
        take(half).zip(drop(half)).all { (a, b) -> a.type == b.type && a.duration == b.duration }
    return if (halves) take(half) else this
}
