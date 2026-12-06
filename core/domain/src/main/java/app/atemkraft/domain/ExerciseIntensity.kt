package app.atemkraft.domain

import kotlin.math.ceil

/**
 * Warum die Übung, so wie sie läuft, als intensiv gilt – nach derselben Regel wie der Editor ([FreePattern.intensityReasons]:
 * Halten mit eher voller Lunge über 10 s am Stück, mit eher leerer über 8 s, mehr als 20 Atemzüge pro Minute). Je Abschnitt
 * ([Segment]) aus seinen Phasen gerechnet, Sekunden aufgerundet (10,5 s Halten gilt als über 10 s). Abschnitte mit offener Dauer,
 * freiem Atmen (Ruhepause) oder ohne Ein und Aus zählen nicht: Sie stehen nur in Übungen, die ohnehin [Exercise.caution] tragen.
 * Leer heißt: nach dieser Regel nicht intensiv.
 */
fun Exercise.intensityReasons(): List<IntensityReason> {
    val found = segments.flatMap { it.asFreePattern()?.intensityReasons().orEmpty() }.toSet()
    return IntensityReason.entries.filter { it in found }
}

/**
 * Nach dem Anpassen neu eingestuft (SI-06, S-4): Wird eine Übung, die ab Werk nicht intensiv ist, durch die Anpassung intensiv
 * (Box oder 4-7-8 mit 20 s Halten, das Muster des Tages mit langem Halten), trägt sie [Exercise.caution] und die Hinweise wie ein
 * intensives eigenes Muster ([PatternTexts.freeCautions]) – so kommt vor dem Start dieselbe Sicherheitsfrage wie im Editor. Die
 * Grenze der Stepper bleibt, wie sie ist (nicht kappen, Empfehlung E4). Intensiv nach der Regel schon in der Vorgabe ([original])
 * zählt nicht: Die Einstufung eingebauter Übungen ist kuratiert und ändert sich nur durch die Anpassung.
 */
internal fun Exercise.classifiedAfter(original: Exercise): Exercise {
    if (caution || original.caution) return this
    val reasons = intensityReasons() - original.intensityReasons().toSet()
    if (reasons.isEmpty()) return this
    // Was die Hinweise des intensiven Musters schon sagen (Arzt, nur im Sitzen oder Liegen), sagt die Übung nicht noch einmal.
    val own = cautions.filterNot(PatternTexts::coveredByFreeCautions)
    return copy(caution = true, cautions = (own + PatternTexts.freeCautions(reasons)).distinct())
}

/** Die Phasen des Abschnitts als freie Folge (Ein, Halten, Aus in ganzen Sekunden); null, wenn sie keine ergeben. */
private fun Segment.asFreePattern(): FreePattern? {
    val free = phases.map { phase ->
        val type = when (phase.type) {
            PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> FreePhaseType.IN
            PhaseType.EXHALE -> FreePhaseType.OUT
            PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY -> FreePhaseType.HOLD
            PhaseType.REST -> return null
        }
        val millis = (phase.duration as? PhaseDuration.Fixed)?.millis?.takeIf { it > 0L } ?: return null
        FreePhase(type, ceil(millis / MILLIS_PER_SECOND).toInt())
    }
    if (free.none { it.type == FreePhaseType.IN } || free.none { it.type == FreePhaseType.OUT }) return null
    return FreePattern(free)
}

private const val MILLIS_PER_SECOND = 1_000.0
