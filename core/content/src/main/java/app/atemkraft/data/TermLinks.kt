package app.atemkraft.data

import app.atemkraft.domain.BodyLayer

/**
 * Wohin ein Begriff weiterführt (RN-56): zu einer Übung („<Übung> üben ›“) und/oder in die Körperfigur („Im Körper
 * zeigen ›“, Schicht [layer]). Nur Kennungen, keine Texte; die Wörter setzt die Seite aus vorhandenen Namen.
 */
data class TermLink(val exerciseId: String? = null, val layer: BodyLayer? = null)

/** Verweise der Begriffe, wo RN-56 sie zeichnet; Schlüssel ist [GlossaryTerm.name] (ContentRulesTest prüft beides). */
object TermLinks {

    val all: Map<String, TermLink> = mapOf(
        "HRV – Herzratenvariabilität" to TermLink(exerciseId = "resonanz"),
        "*iḍā* · *piṅgalā*" to TermLink(exerciseId = "nadi-shodhana", layer = BodyLayer.ENERGETICS),
        "*bandha*" to TermLink(layer = BodyLayer.ENERGETICS),
    )

    /** Der Verweis des Begriffs [name]; null, wenn er nicht weiterführt. */
    fun forTerm(name: String): TermLink? = all[name]
}
