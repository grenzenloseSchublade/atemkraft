package app.atemkraft.domain

import kotlin.math.sqrt

/**
 * Eine ganze Runde der Übung als kleine graue Kurve in Listen der neuen Oberfläche (Tafel `svg.rn-rk`,
 * RN-13; RN-NOTIZEN „Tabelle Übung → Pfad“) – oder null nur ohne Sitzung (Gewohnheiten, `guided = false`,
 * abdeckung Nr. 17). Anders als [breathRhythm] (Detailseite und Atemfigur, ein Atemzug in echter Zeit) zeigt
 * sie, wie eine Runde läuft, auch wo eine Atemfigur nichts Ruhiges zeigen könnte:
 *
 * - **Ein Teil je Runde** (Box, Resonanz, Viloma, eigene Muster): seine Phasen einmal in echter Zeit, beide
 *   Hälften (Nadi Shodhana: zwei Wellen, links und rechts).
 * - **Mehrere Teile je Runde** (Wim Hof, Feueratmung): jeder Teil der Reihe nach, ein wiederholter Teil mit
 *   [LIST_REPS] Wiederholungen (Zacken, Stöße); die Breiten gestaucht (Wurzel der Dauer), damit die schnellen
 *   Atemzüge neben langem Halten sichtbar bleiben – die Reihenfolge ist echt. Halten bis zum Atemreiz bekommt
 *   eine feste Breite ([NOMINAL_OPEN_MILLIS]).
 * - **Stöße** (Phasen unter 1 s, Feueratmung): kleine Ausschläge unter dem vollen Atem ([STROKE]); freies
 *   Atmen ([PhaseType.REST]) als sanfte kleine Welle zur Mitte.
 *
 * Die Füllstände folgen dem Atemkreis ([CircleFractions], Stufen aus [Phase.level]) und bleiben stetig.
 * Die Dauer eines Abschnitts ist hier Zeichnung, keine Zeit: Für Zeitangaben gilt [breathRhythm].
 */
fun Exercise.listRhythm(): BreathRhythm? {
    if (!guided || segments.isEmpty()) return null
    val several = segments.size > 1
    val phases = segments.flatMap { segment ->
        val reps = if (several && segment.repeat > 1) minOf(segment.repeat, LIST_REPS) else 1
        List(reps) { segment.phases.map { perRound(it, 0) } }.flatten()
    }
    if (phases.isEmpty()) return null
    val circles = CircleFractions.assign(
        phases.map { RuntimePhase(it.type, it.duration, it.label, it.note, it.side, roundIndex = 0, roundCount = 1, level = it.level) },
    ).map { it.circle }
    val longest = phases.maxOf { (it.duration as? PhaseDuration.Fixed)?.millis ?: 0L }.coerceAtLeast(MIN_STEP_MILLIS)
    fun drawn(phase: Phase): Long {
        val millis = (phase.duration as? PhaseDuration.Fixed)?.millis ?: if (several) NOMINAL_OPEN_MILLIS else longest
        return if (several) (sqrt(millis / MILLIS_PER_SECOND) * MILLIS_PER_SECOND).toLong() else millis
    }

    val steps = mutableListOf<BreathStep>()
    var level: Float? = null
    phases.forEachIndexed { i, phase ->
        val quick = (phase.duration as? PhaseDuration.Fixed)?.let { it.millis < MIN_STEP_MILLIS } == true
        val circle = circles[i]
        val from = phase.level?.from ?: level ?: if (quick) STROKE_TOP else circle.from
        val millis = drawn(phase)
        when {
            phase.type == PhaseType.REST -> {
                steps += BreathStep(PhaseType.REST, phase.label, millis / 2, BreathLevel(from, REST_LOW))
                steps += BreathStep(PhaseType.REST, phase.label, millis - millis / 2, BreathLevel(REST_LOW, CircleFractions.REST))
                level = CircleFractions.REST
            }

            else -> {
                val to = when {
                    phase.level != null -> phase.level.to
                    phase.type == PhaseType.HOLD_FULL || phase.type == PhaseType.HOLD_EMPTY || phase.duration !is PhaseDuration.Fixed -> from
                    quick && phase.type == PhaseType.EXHALE -> (from - STROKE).coerceAtLeast(0f)
                    quick -> (from + STROKE).coerceAtMost(STROKE_TOP)
                    else -> circle.to
                }
                steps += BreathStep(phase.type, phase.label, millis, BreathLevel(from, to))
                level = to
            }
        }
    }
    return BreathRhythm(steps)
}

/** So viele Wiederholungen zeigt ein wiederholter Teil (Wim Hof: vier Zacken, RN-NOTIZEN). */
const val LIST_REPS = 4

/** Breite von Halten bis zum Atemreiz vor dem Stauchen (gezeichnet, keine Zeit). */
private const val NOMINAL_OPEN_MILLIS = 40_000L

private const val MILLIS_PER_SECOND = 1000.0
private const val MIN_STEP_MILLIS = 1000L

/** Stöße beginnen unter dem vollen Atem und schlagen so weit aus (Tafel: 9,5 ↔ 15,8 im Raster 5…23). */
private const val STROKE_TOP = 0.75f
private const val STROKE = 0.35f

/** Tiefster Punkt der kleinen Welle beim freien Atmen. */
private const val REST_LOW = 0.3f
