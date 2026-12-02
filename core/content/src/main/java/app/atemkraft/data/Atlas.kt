package app.atemkraft.data

import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Reference

/**
 * Ein Satz der Studienlage zu einer Zone: [level] wie die Etiketten der Übungen, [text] sagt, was gemessen wurde (nicht,
 * was es für die Gesundheit bedeutet), [refs] belegen ihn (mindestens eine Quelle, ContentRulesTest).
 */
data class AtlasStudy(val level: EvidenceLevel, val text: String, val refs: List<Reference>)

/**
 * Eine Zone der Körperfigur (RN-8, RN-8b, RN-9): Anatomie und, getrennt davon, das Bild der Lehre.
 *
 * @property title Name der Zone, wie die Zonen-Knöpfe ihn zeigen.
 * @property short Kurzsatz (Teaser-Regel: ein ganzer Satz, ≤ 95 Zeichen), Meta von „Was hier passiert“.
 * @property feel „Spüren“: eine kleine Anleitung, ohne Versprechen.
 * @property mechanics „Was hier passiert“: was mechanisch geschieht, Physiologie in Laiensprache.
 * @property studies Studienlage je Satz mit Stufe und Quelle; Wirkung steht nur hier, nie in [mechanics].
 * @property exerciseIds „Setzt hier an“ (nie „wirkt hier“, vision Regel 5): eingebaute Übungen in dieser Reihenfolge.
 * @property caution Vorsicht-Satz (nur Bauch: Feueratmung), belegt durch [cautionRefs].
 * @property lore Was die Yoga-Lehre hier sieht, zuschreibend („Nach der Lehre …“), immer „Lehre · nicht untersucht“.
 * @property loreSource Textstelle der Lehre, Verse deutsch gezählt („2,7–2,10“).
 */
data class AtlasZone(
    val region: BodyRegion,
    val title: String,
    val short: String,
    val feel: String,
    val mechanics: String,
    val studies: List<AtlasStudy>,
    val exerciseIds: List<String>,
    val lore: String,
    val loreSource: String,
    val caution: String? = null,
    val cautionRefs: List<Reference> = emptyList(),
)

/**
 * Ein Kanal (*nāḍī*) der Energetik (RN-10): [id] für die Figur („ida“, „pingala“, „sushumna“), [name] mit Sanskrit-
 * Auszeichnung, [place] in der Figur, [text] zuschreibend, [source] die Textstelle.
 */
data class AtlasChannel(val id: String, val name: String, val place: String, val text: String, val source: String)

/** Ein Abschnitt der Energetik (RN-10, „Kanäle, *nāḍīs*“): Kopf mit Sanskrit, ein zuschreibender Text, Textstelle. */
data class AtlasLoreSection(val title: String, val text: String, val source: String)

/**
 * Inhalte des Atem-Atlas (Neubau v3.0, Wissen → Körper): drei Zonen mit Anatomie und Studienlage, dazu die Energetik als
 * Bild der Yoga-Lehre. Wortlaut aus docs/konzept/inhalte-atlas.md §1–§4 und Tafel RN-10, Quellen aus [Refs]; gegen
 * config/health-claims.txt geprüft (ContentRulesTest). Abweichungen zu den Tafeln stehen in inhalte-atlas §5: Ma 2017
 * und der Satz zur Bauchatmung in der Zone Bauch (IA-A3), Viloma I und II in Brust & Zwerchfell (IA-A4), Lunge und Herz
 * aus „Ein Atemzug“ (2.11) in Brust & Zwerchfell (IA-A5), Sitali ohne Zone (IA-A6). Die Praśna-Upaniṣad 3,5/3,6
 * („Herz, 101 Kanäle“) fehlt, bis ihr Wortlaut an einer Ausgabe geprüft ist.
 *
 * Sanskrit klein, in IAST und zwischen Sternchen (TEXT-14); die Oberfläche setzt es kursiv. Weil Atkinson Hyperlegible
 * die Zeichen mit Unterpunkt nicht hat (F3), stehen alle Köpfe mit Sanskrit hier und nicht in `strings.xml`.
 */
object Atlas {

    /** Die Zone, mit der die Körperfigur beginnt: Brust & Zwerchfell (wie 2.11 beim Zwerchfell). */
    val defaultRegion = BodyRegion.CHEST_DIAPHRAGM

    val zones = listOf(
        AtlasZone(
            region = BodyRegion.NOSE_THROAT,
            title = "Nase & Hals",
            short = "Hier beginnt der Atem: Die Nase wärmt und filtert die Luft, die Kehle kann sie bremsen.",
            feel = "Atme ein paar Mal durch die Nase. Spür, wie die Luft beim Einatmen kühl ist und beim Ausatmen wärmer.",
            mechanics = "Die Nase wärmt, befeuchtet und filtert die Luft. Durch die Nase fließt der Atem langsamer als " +
                "durch den Mund. Beim Summen schwingt die Luft in Nase und Nebenhöhlen. Wird die Kehle ein wenig " +
                "enger, entsteht ein leises Rauschen, und der Atem wird langsamer.",
            studies = listOf(
                AtlasStudy(
                    EvidenceLevel.LITTLE_STUDIED,
                    "Bei sechs von acht Gesunden lag ein durch die Haut gemessener Sauerstoffwert bei Nasenatmung " +
                        "etwa 10 % höher.",
                    listOf(Refs.nasalNo1996),
                ),
                AtlasStudy(
                    EvidenceLevel.STUDIED,
                    "Summen erhöht in der Nase einen Botenstoff, das Stickstoffmonoxid, etwa um das Fünfzehnfache. " +
                        "Nach langsamem Summen sanken Puls und Blutdruck leicht.",
                    listOf(Refs.weitzberg2002, Refs.pramanik2010),
                ),
                AtlasStudy(
                    EvidenceLevel.STUDIED,
                    "Langsames Atmen machte einen Reflex des Blutdrucks bei 17 Yoga-Anfängern empfindlicher; das " +
                        "Rauschen der Kehle verstärkte das nicht.",
                    listOf(Refs.mason2013),
                ),
            ),
            exerciseIds = listOf("nasenatmung", "bhramari", "ujjayi", "nadi-shodhana"),
            lore = "Nach der Yoga-Lehre beginnen an den Nasenlöchern zwei Kanäle, die *nāḍīs*: *iḍā* links, " +
                "*piṅgalā* rechts. Die Hatha Yoga Pradipika nennt das linke Nasenloch Mond (*candra*), das rechte " +
                "Sonne (*sūrya*) und lässt bei der Wechselatmung zwischen beiden wechseln. Bei Ujjayi wird die Kehle " +
                "hörbar eng.",
            loreSource = "Hatha Yoga Pradipika 2,7–2,10; 2,51–2,53; 3,110 (Zählung nach Pancham Sinh 1914)",
        ),
        AtlasZone(
            region = BodyRegion.CHEST_DIAPHRAGM,
            title = "Brust & Zwerchfell",
            short = "Das Zwerchfell ist der große Atemmuskel; die Lunge folgt ihm und den Rippen.",
            feel = "Leg die Hände seitlich an die unteren Rippen. Beim Einatmen weiten sie sich ein wenig.",
            mechanics = "Das Zwerchfell ist eine Muskelkuppel unter der Lunge. Beim Einatmen wird es flacher und " +
                "sinkt, die Rippen heben sich etwas, und die Lunge folgt; eigene Muskeln hat sie nicht. Beim " +
                "Ausatmen steigt die Kuppel wieder. Das Herz schlägt beim Einatmen etwas schneller, beim Ausatmen " +
                "etwas langsamer.",
            studies = listOf(
                AtlasStudy(
                    EvidenceLevel.WELL_SUPPORTED,
                    "Langsames Atmen, etwa sechs Atemzüge pro Minute, macht diesen Wechsel des Herzschlags größer; " +
                        "man misst ihn als Herzratenvariabilität.",
                    listOf(Refs.laborde2022, Refs.lehrer2014),
                ),
                AtlasStudy(
                    EvidenceLevel.STUDIED,
                    "Ob ein längeres Ausatmen mehr bringt als ein gleich langes, ist offen: Manche Studien fanden " +
                        "es, andere nicht.",
                    listOf(Refs.bae2021, Refs.vanDiest2014, Refs.meehan2024, Refs.birdee2023),
                ),
            ),
            exerciseIds = listOf("resonanz", "zwerchfell", "dirgha", "viloma-ein", "viloma-aus"),
            lore = "Die Yoga-Lehre sieht im Atem *prāṇa*, das in fünf Strömungen fließt, den *vāyus*. Ein Bild " +
                "der Lehre, keine Anatomie.",
            loreSource = "Praśna-Upaniṣad 3",
        ),
        AtlasZone(
            region = BodyRegion.BELLY,
            title = "Bauch",
            short = "Der Bauch hebt sich beim Einatmen, weil das Zwerchfell nach unten Platz braucht.",
            feel = "Leg eine Hand auf den Bauch. Lass ihn beim Einatmen weich werden und sich heben, ohne zu drücken.",
            mechanics = "In den Bauch kommt keine Luft. Er hebt sich, weil das sinkende Zwerchfell die Organe etwas " +
                "nach unten und vorn schiebt. Beim ruhigen Ausatmen geht er von selbst zurück; nur kräftiges " +
                "Ausatmen braucht die Bauchmuskeln.",
            studies = listOf(
                AtlasStudy(
                    EvidenceLevel.STUDIED,
                    "In einer Studie mit 40 Gesunden über acht Wochen berichteten die Übenden weniger schlechte " +
                        "Stimmung; ihr Stresshormon Cortisol lag niedriger.",
                    listOf(Refs.ma2017),
                ),
                AtlasStudy(
                    EvidenceLevel.LITTLE_STUDIED,
                    "Zur Bauchatmung allein gibt es nur wenige, kleine Studien; die meisten prüfen langsames Atmen " +
                        "insgesamt.",
                    listOf(Refs.zaccaro2018),
                ),
            ),
            exerciseIds = listOf("zwerchfell", "dirgha", "feueratmung"),
            lore = "Die Lehre kennt am Bauch zwei Verschlüsse, die *bandhas*: Bauch nach innen und oben " +
                "(*uḍḍīyāna*), Beckenboden (*mūla*). Sie sollen *prāṇa* in den mittleren Kanal lenken. Die App übt " +
                "*bandhas* bewusst nicht.",
            loreSource = "Hatha Yoga Pradipika 2,46; 3,55–3,65",
            caution = "Kräftiges, schnelles Ausatmen über lange Zeit kann die Lunge belasten; ein Fallbericht " +
                "beschreibt eine zusammengefallene Lunge (Pneumothorax).",
            cautionRefs = listOf(Refs.kapalabhatiCase2004),
        ),
    )

    /** Die Zone [region]. */
    fun zone(region: BodyRegion): AtlasZone = zones.first { it.region == region }

    /** Die erste Zone, in der die Übung [exerciseId] ansetzt (Band „Am Körper“ der Tafel); null ohne Zone. */
    fun regionOf(exerciseId: String): BodyRegion? = zones.firstOrNull { exerciseId in it.exerciseIds }?.region

    // ---- Energetik (RN-10): Bild der Lehre, nie Studienlage ----

    /** Hinweis oben in der Energetik, unter „Lehre · nicht untersucht“. */
    val loreNote = "Ein Bild der Yoga-Lehre, kein Befund am Körper."

    /**
     * Die drei Kanäle der Figur. „gilt als kühlend/wärmend“ steht so im Glossar und auf RN-10; die Hatha Yoga Pradipika
     * nennt nur Mond und Sonne (inhalte-atlas IA-A2, offen). *suṣumṇā* nur mit Textstelle (inhalte-atlas §4).
     */
    val channels = listOf(
        AtlasChannel("ida", "*iḍā*", "links", "Mond, gilt als kühlend", "Hatha Yoga Pradipika 2,7–2,10"),
        AtlasChannel("pingala", "*piṅgalā*", "rechts", "Sonne, gilt als wärmend", "Hatha Yoga Pradipika 2,7–2,10"),
        AtlasChannel(
            "sushumna",
            "*suṣumṇā*",
            "in der Mitte",
            "Nach der Hatha Yoga Pradipika tritt der Atem in den mittleren Kanal, wenn die anderen frei sind; dann " +
                "wird der Geist ruhig.",
            "Hatha Yoga Pradipika 2,41–2,42; 3,4",
        ),
    )

    /** Abschnitte unter der Figur: Kanäle und Verschlüsse, je mit Textstelle. */
    val loreSections = listOf(
        AtlasLoreSection(
            "Kanäle, *nāḍīs*",
            "Nach der Lehre fließt *prāṇa* durch *iḍā* und *piṅgalā*; die Wechselatmung soll beide ausgleichen. " +
                "Dazu kommen die fünf Strömungen, die *vāyus*.",
            "Hatha Yoga Pradipika 2,7–2,10 · Praśna-Upaniṣad 3",
        ),
        AtlasLoreSection(
            "Verschlüsse, *bandhas*",
            "Beim Halten senkt die Lehre das Kinn (*jālandhara*). Am Bauch kennt sie zwei weitere: Bauch nach innen " +
                "und oben (*uḍḍīyāna*), Beckenboden (*mūla*). Bei Ujjayi wird die Kehle nur ein wenig eng, ohne " +
                "Verschluss. Die App übt keine *bandhas*.",
            "Hatha Yoga Pradipika 2,45–2,46; 2,51–2,53; 3,55–3,65",
        ),
    )

    /** Die Übung, mit der die Energetik weiterführt („Üben: Nadi Shodhana ›“, RN-10). */
    const val ENERGETICS_EXERCISE_ID = "nadi-shodhana"

    // ---- Zeilen der Seiten mit Sanskrit (F3: nicht in strings.xml) ----

    /** Meta von „Begriffe“ in Wissen (RN-7). */
    val termsMeta = "*prāṇa*, *vāyu*, *bandha* und mehr"

    /** Meta von „Mehr in der Yoga-Lehre“ in der Energetik (RN-10). */
    val loreMoreMeta = "*vāyus*, Techniken, Muster"
}
