package app.atemkraft.domain

/**
 * Zone der Körperfigur im Atem-Atlas (RN-8, adr-nachtrag §1): wo eine Übung „hier ansetzt“. Inhalt, keine Antwort –
 * bewusst getrennt von den Zonen, in denen jemand nach dem Atmen etwas spürt (Kopf, Brust, Bauch), damit sich keine
 * Antwort als Wirkort liest. Der Name steht nur in Routen, nie gespeichert; unbekannt gilt als nicht gesetzt.
 */
enum class BodyRegion {
    /** Nase & Hals: Nasenatmung, Summen, enge Kehle (Ujjayi), Wechselatmung. */
    NOSE_THROAT,

    /** Brust & Zwerchfell: der große Atemmuskel, Lunge und Herzschlag. */
    CHEST_DIAPHRAGM,

    /** Bauch: hebt sich, weil das Zwerchfell Platz braucht. */
    BELLY,
    ;

    companion object {
        /** Die Zone zu [name] (Route, Text statt Enum, CODE-05); unbekannt oder null: null. */
        fun fromName(name: String?): BodyRegion? = entries.firstOrNull { it.name == name }
    }
}

/**
 * Schicht der Körperfigur (RN-8, RN-10): Anatomie (was mechanisch passiert, Wirkung nur als Studienlage) oder
 * Energetik (das Bild der Yoga-Lehre, immer „Lehre · nicht untersucht“). Flüchtig, nie gespeichert (adr §4).
 */
enum class BodyLayer {
    ANATOMY,
    ENERGETICS,
    ;

    companion object {
        /** Die Schicht zu [name] (Route); unbekannt oder null: [ANATOMY]. */
        fun fromName(name: String?): BodyLayer = entries.firstOrNull { it.name == name } ?: ANATOMY
    }
}
