package app.atemkraft.ui.wissen

import androidx.compose.runtime.Immutable
import app.atemkraft.data.Glossary
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.data.TermLinks
import app.atemkraft.domain.BodyLayer

// Seitenmodell der Begriffe v3 (RN-37, RN-56), rein: zwei Gruppen, der Sprung zu einem Begriff und seine Wege. Inhalte nur
// aus :core:content (Glossary, TermLinks); nichts gespeichert.

/** Die zwei Gruppen der Seite: Körper & Studien, Aus der Yoga-Lehre ([lore]: Lehre · nicht untersucht). */
enum class BegriffeGroup(val lore: Boolean) {
    BODY(lore = false),
    YOGA(lore = true),
    ;

    /** Die Begriffe der Gruppe in der Reihenfolge der Inhalte. */
    val terms: List<GlossaryTerm> get() = if (this == BODY) Glossary.bodyTerms else Glossary.yogaTerms

    /** Sprungziel des Kopfs (Sprungzeile oben). */
    val anchor: String get() = "gruppe-$name"
}

/**
 * Wohin ein Begriff weiterführt (RN-56): [exercise] „<Übung> üben ›“ (die Tafel), [layer] „Im Körper zeigen ›“ (der Körper in
 * dieser Schicht). Beide null: kein Weg.
 */
@Immutable
data class BegriffWege(val exercise: ZoneExercise?, val layer: BodyLayer?) {
    val isEmpty: Boolean get() = exercise == null && layer == null
}

/** Die Wege des Begriffs [term] aus [TermLinks]; eine Übung, die es nicht (mehr) gibt, fällt weg. */
fun begriffWegeOf(term: GlossaryTerm): BegriffWege {
    val link = TermLinks.forTerm(term.name) ?: return BegriffWege(null, null)
    return BegriffWege(exercise = link.exerciseId?.let(::zoneExercise), layer = link.layer)
}

/**
 * Der Begriff, den die Seite beim Öffnen einmal aufklappt und nach oben holt (`BegriffeRoute.focus`, der ganze Name wie
 * [GlossaryTerm.name], aus „Alle Begriffe ›“ im Begriff-Blatt der Tafel). Unbekannt oder leer: keiner, von oben (CODE-05).
 */
fun begriffFocusOf(focus: String?): GlossaryTerm? = focus?.let { name -> Glossary.all.firstOrNull { it.name == name } }
