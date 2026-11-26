package app.atemkraft.data

import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.PranayamaTechnique
import app.atemkraft.domain.Reference
import app.atemkraft.domain.YogaLore

/**
 * Lehre, Studien und Sicherheit einer eingebauten Übung aus einer Hand (eine Stelle je Technik, L2):
 * die Datenschnittstelle für den geplanten Abschnitt „Was passiert“ der Detailseite mit den Sichten
 * Körper und Lehre. Die Lehre stammt aus der Technik der Seite „Pranayama“ ([Pranayama.lore]),
 * Studien und Sicherheit aus der Übung; die Seite „Pranayama“ liest sie von dort
 * ([Pranayama.studiesOf], [Pranayama.safetyOf]). So steht jeder Text genau einmal.
 */
object TechniqueContent {

    /** Studien der Körper-Sicht: Teaser und Vertiefung wie im Abschnitt „Wirkung“, Etikett und Quellen. */
    data class Studies(
        val teaser: String,
        val detail: String?,
        val evidence: EvidenceLevel?,
        val references: List<Reference>,
    )

    /** Die Technik, die die Übung übt; null bei Übungen ohne Yoga-Technik (Resonanz, Box …). */
    fun techniqueFor(exerciseId: String): PranayamaTechnique? = Pranayama.techniqueOf(exerciseId)

    /** Lehre-Sicht: „Aus der Yoga-Lehre“, bei einer Technik aus ihr gebaut. */
    fun loreFor(exerciseId: String): YogaLore? = exercise(exerciseId)?.lore

    /** Körper-Sicht: was Studien zeigen. */
    fun studiesFor(exerciseId: String): Studies? = exercise(exerciseId)?.let {
        Studies(teaser = it.effect, detail = it.effectDetail, evidence = it.evidence, references = it.references)
    }

    /** Sicherheitshinweise der Übung; leer, wenn es keine gibt. */
    fun safetyFor(exerciseId: String): List<String> = exercise(exerciseId)?.cautions.orEmpty()

    private fun exercise(id: String) = BuiltInExercises.all.firstOrNull { it.id == id }
}
