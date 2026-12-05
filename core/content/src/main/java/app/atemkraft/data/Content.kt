package app.atemkraft.data

/**
 * Fassade des Moduls :core:content (Neubau v3.0, docs/spec/v3-migration.md §2): alle eingebauten Inhalte an
 * einer Stelle – Übungen, Anlässe und Bereiche, Lehre, Glossar, Belege, Meditationssätze, Lizenzen.
 * Neue Seiten lesen nur über sie; die bestehende Oberfläche greift bis zur Umschaltung (Phase 5) weiter
 * direkt auf die einzelnen Objekte zu, die deshalb öffentlich bleiben.
 */
object Content {
    /** Die eingebauten Übungen und ihre Kennungen (eingefroren, `EingefroreneNamenTest`). */
    val exercises: BuiltInExercises get() = BuiltInExercises

    /** Anlässe der Suche und der Chips im Tab „Atmen“. */
    val situations: Situations get() = Situations

    /** Bereiche als zweite, breitere Ebene der Suche. */
    val areas: Areas get() = Areas

    /** Atemlehre: Muster, Lehre, Belege. */
    val atemlehre: Atemlehre get() = Atemlehre

    /** Pranayama-Techniken mit Studienlage und Sicherheit. */
    val pranayama: Pranayama get() = Pranayama

    /** Yoga-Lehre über Atemlehre und Pranayama. */
    val yogaLehre: YogaLehre get() = YogaLehre

    /** Technik, Lehre, Studien und Hinweise je Übung aus einer Quelle. */
    val techniques: TechniqueContent get() = TechniqueContent

    /** Lernkapitel (Körper, Geschichte). */
    val learn: LearnContent get() = LearnContent

    /** Begriffe mit Erklärung. */
    val glossary: Glossary get() = Glossary

    /** Wohin ein Begriff weiterführt (Übung, Körperfigur). */
    val termLinks: TermLinks get() = TermLinks

    /** Atem-Atlas: Zonen der Körperfigur mit Anatomie, Studienlage und Lehre, dazu die Energetik. */
    val atlas: Atlas get() = Atlas

    /** Literatur und Quellen. */
    val refs: Refs get() = Refs

    /** Gesprochene Sätze der Meditation (Stille-Bogen, Body-Scan). */
    val meditationCues: MeditationCues get() = MeditationCues

    /** Fremdkomponenten mit Lizenz für die Über-Seite. */
    val thirdParty: ThirdParty get() = ThirdParty
}
