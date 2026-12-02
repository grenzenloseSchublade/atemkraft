package app.atemkraft.data

import app.atemkraft.domain.Reference

/**
 * Seite „Yoga-Lehre“ (Entscheidung S8, 2026-11-26): Atemlehre und Pranayama als eine Lese-Seite.
 * Die Inhalte selbst stehen weiter je einmal in [Atemlehre] und [Pranayama] (Single Source); hier
 * nur, was die gemeinsame Seite neu braucht – Einleitung, Kennzeichen und die zusammengeführten
 * Quellen ohne Doppelungen.
 */
object YogaLehre {

    /** Einleitung, bei Schrift 1,0 höchstens zwei Zeilen. */
    val intro = "Wie die Yoga-Tradition den Atem deutet und übt."

    /** Das eine Kennzeichen der Seite (früher je Seite wiederholt). */
    val loreMark = "Das ist Lehre, keine Studienlage; was Studien sagen, steht je Karte unter „Studien“."

    /** Teaser des Abschnitts „Die Muster“ (in der Atemlehre stand er ohne Teaser offen). */
    val patternsTeaser = "Elf Atemverhältnisse der Lehre, je mit Rhythmusbild, Studien und Übung."

    val sourcesTeaser = Pranayama.sourcesTeaser

    /** Klassische Texte beider Seiten, je Werk eine Zeile, Verse zusammengeführt. */
    val textSources = listOf(
        "Patanjali: Yoga-Sutra 1,34; 2,29; 2,49–2,53",
        "Svatmarama: Hatha Yoga Pradipika 2,2; 2,7–2,10; 2,12; 2,15–2,17; 2,35; 2,44–2,68; Kap. 3",
        "Gheranda Samhita, Kap. 5",
        "T. K. V. Desikachar: The Heart of Yoga (1995)",
        "B. K. S. Iyengar: Light on Pranayama (1981)",
        "Swami Kuvalayananda: Pranayama (1966)",
    )

    /** Studien beider Seiten, ohne Doppelte. */
    val studyRefs: List<Reference> = (Pranayama.studyRefs + Atemlehre.studyRefs).distinct()

    // ---- Sprungziele der Yoga-Lehre v3 (RN-38) ----

    const val PHASES = "phasen"
    const val VAYUS = "vayus"
    const val RULES = "regeln"
    const val BASICS = "grundlagen"
    const val TECHNIQUES = "techniken"
    const val PATTERNS = "muster"
    const val INFLUENCES = "einfluesse"
    const val SOURCES = "quellen"
    const val HISTORY = "zeit"

    /**
     * Die Abschnitte der Seite in ihrer Reihenfolge (RN-38), als Kennung für einen Sprung (`LehreRoute(focus)`, Zeitstrahl
     * [HistoryPoint.loreAnchor]). Eine Muster-Kennung ([Atemlehre.patterns]) springt zur Karte im Abschnitt [PATTERNS].
     */
    val anchors = listOf(PHASES, VAYUS, RULES, BASICS, TECHNIQUES, PATTERNS, INFLUENCES, SOURCES, HISTORY)

    /**
     * Kopf des Abschnitts der *vāyus* in der Yoga-Lehre v3 (RN-38) und sein Wort im Zeitstrahl („*vāyus* ›“). Hier statt in
     * `strings.xml`: Sanskrit steht nur in den Inhalten (TEXT-14, F3). 2.11 liest beides nicht.
     */
    val vayusTitle = "Fünf *vāyus*"
    val vayusLink = "*vāyus*"
}
