package app.atemkraft.data

import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.Situation
import app.atemkraft.domain.breathShapeOf
import app.atemkraft.domain.mechanics

/**
 * „Siehe auch“ einer Tafel (RN-3, RN-15, RN-17, RN-49): nur Kennungen, keine Texte und keine Wirkaussage. Die
 * Wörter setzt die Tafel aus vorhandenen Namen (Anlass, Atemform, Übung).
 *
 * @property situation Der erste Anlass, der die Übung empfiehlt (sanft oder unter „Kräftig“; eine Gewohnheit: der
 *   erste Anlass, der sie unter „Gewohnheiten“ nennt); null ohne Anlass.
 * @property shape Die Atemform der Übung (Register „Atemform“ in „Alle Übungen“); null bei Gewohnheiten (ohne Takt).
 * @property relatedId Eine verwandte eingebaute Übung; null, wenn es keine gibt.
 */
data class SeeAlso(val situation: Situation?, val shape: BreathShape?, val relatedId: String?)

/** Verweise der Tafel aus vorhandenen Daten (Anlässe, Atemform) und einer kleinen Liste verwandter Übungen. */
object TafelLinks {

    /**
     * Verwandte Übungen, wo die Tafeln sie nennen (RN-3 Nadi Shodhana → Resonanz-Atmung, RN-15 Resonanz →
     * Nadi Shodhana, RN-49 Box → Resonanz; RN-47 Nasenatmung ↔ Buteyko, SKY → Ujjayi). Ein langsames Muster (bis
     * [SLOW_BREATHS_MAX] Atemzüge pro Minute) verweist auf die Resonanz-Atmung, das gut untersuchte langsame Atmen
     * (RN-31). Sonst gilt bei Übungen mit Sitzung die erste andere eingebaute Übung derselben Atemform, bei
     * Gewohnheiten keine. Die Auswahl je Übung sieht der Eigentümer noch an (Bericht s4).
     */
    private val RELATED = mapOf(
        "nadi-shodhana" to "resonanz",
        "resonanz" to "nadi-shodhana",
        "box-4-4-4-4" to "resonanz",
        "nasenatmung" to "buteyko",
        "buteyko" to "nasenatmung",
        "sky" to "ujjayi",
    )

    /** Verweise der Übung [exercise] (eingebaut oder eigenes Muster; die Atemform wird aus ihr gerechnet). */
    fun seeAlsoFor(exercise: Exercise): SeeAlso {
        if (!exercise.guided) {
            val situation = Situations.all.firstOrNull { exercise.id in it.habitIds }?.situation
            return SeeAlso(situation, shape = null, relatedId = RELATED[exercise.id])
        }
        val shape = breathShapeOf(exercise)
        val situation = Situations.all.firstOrNull { exercise.id in it.allExerciseIds }?.situation
        val slowPattern = exercise.generated && (exercise.mechanics()?.breathsPerMinute ?: Double.MAX_VALUE) <= SLOW_BREATHS_MAX
        val related = RELATED[exercise.id] ?: SLOW_RELATED.takeIf { slowPattern } ?: BuiltInExercises.all.firstOrNull {
            it.guided && it.id != exercise.id && breathShapeOf(it) == shape
        }?.id
        return SeeAlso(situation, shape, related)
    }

    /** Bis hierhin gilt ein Muster als langsames Atmen (Resonanz-Atmung liegt bei etwa 5–6 Atemzügen pro Minute). */
    private const val SLOW_BREATHS_MAX = 7.0

    /** Die verwandte Übung langsamer Muster. */
    private const val SLOW_RELATED = "resonanz"
}
