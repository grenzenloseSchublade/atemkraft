package app.atemkraft.data

/**
 * Ein Körperpunkt der Figur „Ein Atemzug“ im Tab Lernen: [id] wie `BodyPoint` in der Oberfläche
 * („nose“, „lung“, „diaphragm“, „heart“), zwei Sätze Körper (keine Lehre) und die Übung, mit der man
 * es spüren kann.
 */
data class BodyTopic(val id: String, val title: String, val text: String, val exerciseId: String)

/**
 * Ein Punkt im Zeitstrahl „Woher das Atmen kommt“: [era] mit „etwa“, wo die Forschung streitet,
 * [title] als ein Satzteil, [source] belegt Zeit und Aussage. Jeder Punkt führt weiter: zu einer
 * Übung ([exerciseId]) oder, ohne Übung, in die Yoga-Lehre.
 *
 * Für die Yoga-Lehre v3 (RN-38, liest 2.11 nicht): [research] – der Punkt ist Forschung (Marke der Studienlage der Übung)
 * statt Lehre (Raute); [loreAnchor] – ein Abschnitt der Yoga-Lehre ([YogaLehre.anchors]), zu dem der Punkt ohne Übung
 * springt; [eraSpoken] – die Zeit für TalkBack ausgeschrieben, wo [era] abkürzt (A11Y-06), sonst null. Die Vorgaben lassen
 * das Verhalten von 2.11 unverändert.
 */
data class HistoryPoint(
    val era: String,
    val title: String,
    val source: String,
    val exerciseId: String? = null,
    val research: Boolean = false,
    val loreAnchor: String? = null,
    val eraSpoken: String? = null,
)

/**
 * Inhalte des Tabs „Lernen“ (Seitenkonzept 2026-11-26, Paket 3.0-B): die Körperpunkte der Figur und
 * der Zeitstrahl. Körpertexte sind Physiologie in Laiensprache, ohne Wirkversprechen; die Lehre steht
 * in der Lehre-Sicht und auf der Seite „Yoga-Lehre“ (TEXT-13). Zeitangaben und Quellen nach
 * [docs/recherche/2026-10-24-inhalte-geschichte.md](../../../../../../../docs/recherche/2026-10-24-inhalte-geschichte.md)
 * (G1, G2, G3, W1, W2): nur, was dort belegt ist, Spannen mit „etwa“.
 */
object LearnContent {

    val bodyTopics = listOf(
        BodyTopic(
            id = "nose",
            title = "Nase",
            text = "Die Nase wärmt, befeuchtet und filtert die Luft. Durch die Nase fließt der Atem " +
                "langsamer als durch den Mund.",
            exerciseId = "nasenatmung",
        ),
        BodyTopic(
            id = "lung",
            title = "Lunge",
            text = "Die Lunge hat keine eigenen Muskeln, sie folgt Zwerchfell und Brustkorb. Beim " +
                "Einatmen weitet sie sich, beim Ausatmen wird sie wieder kleiner.",
            exerciseId = "dirgha",
        ),
        BodyTopic(
            id = "diaphragm",
            title = "Zwerchfell",
            text = "Der große Atemmuskel unter der Lunge. Er senkt sich beim Einatmen und steigt beim " +
                "Ausatmen wieder.",
            exerciseId = "zwerchfell",
        ),
        BodyTopic(
            id = "heart",
            title = "Herz",
            text = "Beim Einatmen schlägt das Herz etwas schneller, beim Ausatmen etwas langsamer. " +
                "Langsames, gleichmäßiges Atmen macht diesen Wechsel deutlicher.",
            exerciseId = "resonanz",
        ),
    )

    /** Startpunkt der Figur: das Zwerchfell, der Muskel, um den es beim Atmen meist geht. */
    const val DEFAULT_TOPIC = "diaphragm"

    fun bodyTopic(id: String): BodyTopic = bodyTopics.firstOrNull { it.id == id } ?: bodyTopics.first()

    /** Lehre-Sicht der Figur: das Bild der Lehre, deutlich als solches benannt. */
    val loreText = "Die Yoga-Lehre sieht im Atem *prāṇa*, das in fünf Strömungen fließt, den *vāyus*. " +
        "Ein Bild der Lehre, keine Anatomie."

    val historyTeaser = "Von den Upaniṣaden bis zur Resonanz-Atmung, so gut die Forschung es heute weiß."

    val history = listOf(
        HistoryPoint(
            era = "etwa 7.–6. Jh. v. Chr.",
            title = "Upaniṣaden: der Atem als *prāṇa*, noch keine Übung",
            source = "Chāndogya-Upaniṣad 5,1; Praśna-Upaniṣad 3",
            loreAnchor = YogaLehre.VAYUS,
            eraSpoken = "etwa 7. bis 6. Jahrhundert vor Christus",
        ),
        HistoryPoint(
            era = "etwa 4.–5. Jh. n. Chr.",
            title = "Patañjali: *prāṇāyāma* als viertes von acht Gliedern",
            source = "Yoga-Sutra 2,29; 2,49–2,53; Datierung nach Maas 2013",
            loreAnchor = YogaLehre.PHASES,
            eraSpoken = "etwa 4. bis 5. Jahrhundert nach Christus",
        ),
        HistoryPoint(
            era = "um 1450",
            title = "Hatha Yoga Pradipika: der Atem wird Körpertechnik",
            source = "Mallinson & Singleton 2017",
            exerciseId = "nadi-shodhana",
        ),
        HistoryPoint(
            era = "1950er",
            title = "Buteyko: weniger atmen",
            source = "Cochrane Review 2020",
            exerciseId = "buteyko",
            research = true,
        ),
        HistoryPoint(
            era = "2002",
            title = "Resonanz: sechs Atemzüge pro Minute aus dem Labor",
            source = "Vaschillo 2002; Lehrer & Gevirtz 2014",
            exerciseId = "resonanz",
            research = true,
        ),
    )
}
