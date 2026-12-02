package app.atemkraft.data

import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.Situation
import app.atemkraft.domain.breathShapeOf

/**
 * „Siehe auch“ einer Tafel (RN-3, RN-15, RN-17, RN-49): nur Kennungen, keine Texte und keine Wirkaussage. Die
 * Wörter setzt die Tafel aus vorhandenen Namen (Anlass, Atemform, Übung).
 *
 * @property situation Der erste Anlass, der die Übung empfiehlt (sanft oder unter „Kräftig“); null ohne Anlass.
 * @property shape Die Atemform der Übung (Register „Atemform“ in „Alle Übungen“).
 * @property relatedId Eine verwandte eingebaute Übung mit Sitzung; null, wenn es keine gibt.
 */
data class SeeAlso(val situation: Situation?, val shape: BreathShape, val relatedId: String?)

/** Verweise der Tafel aus vorhandenen Daten (Anlässe, Atemform) und einer kleinen Liste verwandter Übungen. */
object TafelLinks {

    /**
     * Verwandte Übungen, wo die Tafeln sie nennen (RN-3 Nadi Shodhana → Resonanz-Atmung, RN-15 Resonanz →
     * Nadi Shodhana, RN-49 Box → Resonanz). Sonst gilt die erste andere eingebaute Übung derselben Atemform.
     * Die Auswahl je Übung sieht der Eigentümer noch an (Bericht s4).
     */
    private val RELATED = mapOf(
        "nadi-shodhana" to "resonanz",
        "resonanz" to "nadi-shodhana",
        "box-4-4-4-4" to "resonanz",
    )

    /** Verweise der Übung [exercise] (eingebaut oder eigenes Muster; die Atemform wird aus ihr gerechnet). */
    fun seeAlsoFor(exercise: Exercise): SeeAlso {
        val shape = breathShapeOf(exercise)
        val situation = Situations.all.firstOrNull { exercise.id in it.allExerciseIds }?.situation
        val related = RELATED[exercise.id] ?: BuiltInExercises.all.firstOrNull {
            it.guided && it.id != exercise.id && breathShapeOf(it) == shape
        }?.id
        return SeeAlso(situation, shape, related)
    }
}
