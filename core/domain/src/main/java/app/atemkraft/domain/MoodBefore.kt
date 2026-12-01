package app.atemkraft.domain

/**
 * Die vier Wörter „Wie ist dir gerade?“ im Raum (RN-1, RN-2): ein Tipp zeigt passende Übungen, das
 * Wort steht am Ende als „Vorher: …“ (RN-5, RN-21). **Nur im Speicher** des laufenden Plans – kein
 * gespeichertes Feld, kein Logbuch, keine Sicherung (offen E-9); deshalb dürfen sich die Namen ändern.
 */
enum class MoodBefore {
    /** „angespannt“ */
    TENSE,

    /** „erschöpft“ */
    EXHAUSTED,

    /** „zerstreut“ */
    SCATTERED,

    /** „noch nicht da“ */
    NOT_ARRIVED,
}
