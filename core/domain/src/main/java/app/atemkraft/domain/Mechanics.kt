package app.atemkraft.domain

import kotlin.math.roundToInt

/**
 * Die Mechanik einer Übung für die Tafel (RN-3, RN-15, RN-17, RN-49 `taf-kurve`): eine ganze Runde in echter
 * Zeit, mit Seiten, wiederholten und offenen Teilen. Aus der **angepassten** Übung gerechnet
 * (`SessionPlanFactory.adjusted`), damit Kurve, Startleiste und Plan dasselbe sagen.
 *
 * Anders als [breathRhythm] (2.11, ein Atemzug, Nadi Shodhana halbiert, ohne Wim Hof und Feueratmung) und
 * [listRhythm] (Listen, gestauchte Zeit) zeigt sie nie weniger als eine Runde und rechnet in Sekunden:
 * - **Ein Teil je Runde** (Box, Nadi Shodhana, Viloma, eigene Muster): ein [MechanicsPart.Timed] mit allen
 *   Phasen, Nadi Shodhana also 22 s mit links und rechts. Ein kurzer Atemzug einer Übung nach Minuten
 *   (unter [TWICE_BELOW_MILLIS], Resonanz 10 s) steht zweimal da ([cycles] = 2, RN-15 „Zwei Atemzüge“).
 * - **Mehrere Teile je Runde** (Wim Hof, Feueratmung): ein wiederholter Abschnitt als [MechanicsPart.Repeated]
 *   („30 Atemzüge“, „30 Stöße“), Halten bis zum Atemreiz als [MechanicsPart.Open], dazwischen feste Phasen.
 *   Eine gemeinsame Zeitachse wäre dort nicht ehrlich ([drawable] false): Die Kurve zeichnet Abschnitte.
 *
 * Die Füllstände folgen dem Atemkreis ([CircleFractions], Stufen aus [Phase.level]) über eine Runde.
 *
 * @property parts Die Teile einer Runde in ihrer Reihenfolge; bei [cycles] = 2 steht der eine Teil doppelt.
 * @property cycles Wie oft der Atemzug gezeigt ist: 2 bei kurzen Atemzügen ([perBreath]), sonst 1.
 * @property perBreath Die Übung zählt Minuten und ihre Runde ist ein Atemzug (Resonanz): Die Zeile sagt
 *   „10 s je Atemzug, etwa 6 pro Minute“ statt „Eine Runde: …“.
 * @property roundMillis Eine Runde (bei [perBreath] ein Atemzug) in Millisekunden; null mit offenem Halten.
 * @property rounds Runden einer Übung mit Runden (Box, 4-7-8, Wim Hof); sonst null.
 * @property repeats Wiederholungen einer Übung nach Minuten, deren Runde mehrere Atemzüge hat (Nadi Shodhana
 *   „15 Runden“); null bei [perBreath] und bei Runden.
 * @property totalSeconds Feste Gesamtdauer; mit offenem Halten nur die Untergrenze ([openEnded]).
 * @property holds Ob eine Runde Halten hat: ohne, fest oder offen.
 * @property drawable Gibt es eine ehrliche Zeitachse (ein Teil, jede Phase mindestens 1 s)? Nur dann läuft
 *   ein Punkt im Takt über die Kurve, und [rhythm] ist gesetzt.
 * @property breathsPerMinute Atemzüge pro Minute bei [perBreath], auf halbe gerundet (5,5); sonst null.
 * @property rhythm Die gezeichnete Folge (alle [cycles]) als [BreathRhythm] für Pfad und Punkt; nur bei [drawable].
 */
data class Mechanics(
    val parts: List<MechanicsPart>,
    val cycles: Int,
    val perBreath: Boolean,
    val roundMillis: Long?,
    val rounds: Int?,
    val repeats: Int?,
    val totalSeconds: Int,
    val openEnded: Boolean,
    val holds: MechanicsHolds,
    val drawable: Boolean,
    val breathsPerMinute: Double?,
    val rhythm: BreathRhythm?,
) {
    companion object {
        /** Kürzer als das steht ein Atemzug einer Übung nach Minuten zweimal da (RN-15: Resonanz 10 s). */
        const val TWICE_BELOW_MILLIS = 12_000L
    }
}

/** Halten in einer Runde: keins („ohne Halten“), festes oder offenes („Halten offen“, bis zum Atemreiz). */
enum class MechanicsHolds { NONE, FIXED, OPEN }

/** Was ein wiederholter Abschnitt wiederholt: Atemzüge (Wim Hof) oder Stöße unter 1 s (Feueratmung). */
enum class RepeatKind { BREATHS, STROKES }

/**
 * Eine Phase der Mechanik: Art, eigener Name (Viloma „Halten“), Seite (Nadi Shodhana), feste Dauer und
 * Füllstand von Anfang bis Ende.
 */
data class MechanicsStep(
    val type: PhaseType,
    val label: String?,
    val side: BreathSide,
    val millis: Long,
    val level: BreathLevel,
) {
    /** Halten (voll oder leer, auch die Pausen beim Atmen in Stufen). */
    val hold: Boolean get() = type == PhaseType.HOLD_FULL || type == PhaseType.HOLD_EMPTY
}

/** Ein Teil einer Runde. */
sealed interface MechanicsPart {
    /** Feste Phasen hintereinander. */
    data class Timed(val steps: List<MechanicsStep>) : MechanicsPart {
        val millis: Long get() = steps.sumOf { it.millis }
    }

    /** Ein Abschnitt, [count]-mal wiederholt ([steps] einmal), etwa „30 Atemzüge“. */
    data class Repeated(val count: Int, val kind: RepeatKind, val steps: List<MechanicsStep>) : MechanicsPart {
        val millis: Long get() = count * steps.sumOf { it.millis }
    }

    /** Halten ohne feste Dauer (bis zum Atemreiz) bei Füllstand [level]. */
    data class Open(val type: PhaseType, val level: Float) : MechanicsPart
}

/**
 * Die [Mechanics] dieser (schon angepassten) Übung; null ohne Sitzung (Gewohnheiten, `guided = false`).
 */
fun Exercise.mechanics(): Mechanics? {
    if (!guided || segments.isEmpty()) return null
    val several = segments.size > 1
    val round = segments.map { segment -> segment.phases.map { perRound(it, 0) } }
    val flat = round.flatten()
    if (flat.isEmpty()) return null
    val levels = CircleFractions.assign(
        flat.map { RuntimePhase(it.type, it.duration, it.label, it.note, it.side, roundIndex = 0, roundCount = 1, level = it.level) },
    ).map { it.circle }

    val parts = mutableListOf<MechanicsPart>()
    var index = 0
    segments.forEachIndexed { s, segment ->
        val phases = round[s]
        val segmentLevels = levels.subList(index, index + phases.size)
        index += phases.size
        if (several && segment.repeat > 1) {
            val steps = phases.mapIndexed { i, phase -> phase.step(segmentLevels[i]) }
            val quick = phases.any { (it.duration as? PhaseDuration.Fixed)?.millis?.let { ms -> ms < MIN_STEP_MILLIS } == true }
            parts += MechanicsPart.Repeated(segment.repeat, if (quick) RepeatKind.STROKES else RepeatKind.BREATHS, steps)
        } else {
            var run = mutableListOf<MechanicsStep>()
            phases.forEachIndexed { i, phase ->
                if (phase.duration is PhaseDuration.Fixed) {
                    run += phase.step(segmentLevels[i])
                } else {
                    if (run.isNotEmpty()) parts += MechanicsPart.Timed(run)
                    run = mutableListOf()
                    parts += MechanicsPart.Open(phase.type, segmentLevels[i].from)
                }
            }
            if (run.isNotEmpty()) parts += MechanicsPart.Timed(run)
        }
    }

    val open = parts.any { it is MechanicsPart.Open }
    val single = parts.singleOrNull() as? MechanicsPart.Timed
    val perBreath = !isRoundBased && !several && single != null && round.first().breathCount() == 1
    val roundMillis = if (open) {
        null
    } else {
        parts.sumOf {
            when (it) {
                is MechanicsPart.Timed -> it.millis
                is MechanicsPart.Repeated -> it.millis
                is MechanicsPart.Open -> 0L
            }
        }
    }
    val cycles = if (perBreath && roundMillis != null && roundMillis < Mechanics.TWICE_BELOW_MILLIS) 2 else 1
    val shown = if (cycles == 2 && single != null) List(cycles) { single } else parts
    val allSteps = parts.flatMap {
        when (it) {
            is MechanicsPart.Timed -> it.steps
            is MechanicsPart.Repeated -> it.steps
            is MechanicsPart.Open -> emptyList()
        }
    }
    val drawable = single != null && single.steps.all { it.millis >= MIN_STEP_MILLIS && it.type != PhaseType.REST }
    val holds = when {
        open -> MechanicsHolds.OPEN
        allSteps.any { it.hold } -> MechanicsHolds.FIXED
        else -> MechanicsHolds.NONE
    }
    val rhythm = if (drawable && single != null) {
        BreathRhythm(List(cycles) { single.steps }.flatten().map { BreathStep(it.type, it.label, it.millis, it.level) })
    } else {
        null
    }
    return Mechanics(
        parts = shown,
        cycles = cycles,
        perBreath = perBreath,
        roundMillis = roundMillis,
        rounds = rounds.takeIf { isRoundBased },
        repeats = segments.first().repeat.takeIf { !isRoundBased && !perBreath },
        totalSeconds = estimatedTotalSeconds(),
        openEnded = open,
        holds = holds,
        drawable = drawable,
        breathsPerMinute = roundMillis?.takeIf { perBreath }?.let { (MILLIS_PER_MINUTE / it * HALVES).roundToInt() / HALVES },
        rhythm = rhythm,
    )
}

private fun Phase.step(level: BreathLevel) = MechanicsStep(type, label, side, (duration as? PhaseDuration.Fixed)?.millis ?: 0L, level)

/**
 * Atemzüge einer Folge: wie oft ein Einatmen auf ein Ausatmen folgt (rundum, Halten übersprungen). Atmen in
 * Stufen (Viloma I: ein, halten, ein, halten, ein, aus) ist ein Atemzug, Nadi Shodhana sind zwei.
 */
private fun List<Phase>.breathCount(): Int = indices.count { i ->
    this[i].type == PhaseType.INHALE && previousMovement(i) == PhaseType.EXHALE
}

private fun List<Phase>.previousMovement(i: Int): PhaseType? = (1..size)
    .map { this[(i - it).mod(size)].type }
    .firstOrNull { it == PhaseType.INHALE || it == PhaseType.INHALE_TOP_UP || it == PhaseType.EXHALE || it == PhaseType.REST }

private const val MIN_STEP_MILLIS = 1000L
private const val MILLIS_PER_MINUTE = 60_000.0
private const val HALVES = 2.0
