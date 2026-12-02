package app.atemkraft.domain

/**
 * Atemform einer Übung: wie der Atem läuft (objekte.md „Atemform“, Register „Atemform“ in „Alle Übungen“,
 * Tafel RN-14 #reg-form). Aus den Segmenten berechnet, nicht als Inhalt gepflegt; die Reihenfolge der
 * Einträge ist die der Gruppen im Register.
 */
enum class BreathShape {
    /** „Gleichmäßig, ohne Halten“: Aus höchstens etwas länger als Ein (Resonanz-Atmung 4 · 6). */
    EVEN,

    /** „Langer Ausatem“: Nachatmen (Seufzer) oder Aus mindestens [LONG_EXHALE_RATIO] × so lang wie Ein. */
    LONG_EXHALE,

    /** „Mit Halten“: eine Phase Halten (voll oder leer), ohne Stufen. */
    HOLD,

    /** „In Stufen“: Ein- oder Ausatmen in Stufen (Viloma, Dirgha). */
    STEPS,

    /** „Kräftig“: die intensiven Übungen („nur gesund & ausgeruht“, [Exercise.caution]). */
    STRONG,
}

/** Ab diesem Verhältnis Aus zu Ein zählt der Ausatem als lang (Bhramari 2, Resonanz-Atmung 1,5 nicht). */
const val LONG_EXHALE_RATIO = 1.6

/**
 * Die [BreathShape] von [exercise], in dieser Rangfolge: kräftig (intensiv), in Stufen, mit Halten, langer
 * Ausatem, sonst gleichmäßig. Gilt für eingebaute Übungen und eigene Muster gleich; gezählt werden die festen
 * Phasen aller Abschnitte einer Runde.
 */
fun breathShapeOf(exercise: Exercise): BreathShape {
    val phases = exercise.segments.flatMap { it.phases }
    fun millis(vararg types: PhaseType): Long = phases.filter { it.type in types }.sumOf { (it.duration as? PhaseDuration.Fixed)?.millis ?: 0L }
    return when {
        exercise.caution -> BreathShape.STRONG
        exercise.inStages -> BreathShape.STEPS
        phases.any { it.type == PhaseType.HOLD_FULL || it.type == PhaseType.HOLD_EMPTY } -> BreathShape.HOLD
        phases.any { it.type == PhaseType.INHALE_TOP_UP } -> BreathShape.LONG_EXHALE
        millis(PhaseType.INHALE) > 0L && millis(PhaseType.EXHALE) >= millis(PhaseType.INHALE) * LONG_EXHALE_RATIO -> BreathShape.LONG_EXHALE
        else -> BreathShape.EVEN
    }
}
