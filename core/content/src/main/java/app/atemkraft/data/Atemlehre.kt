package app.atemkraft.data

import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.LoreInfluence
import app.atemkraft.domain.LorePattern
import app.atemkraft.domain.LorePhase
import app.atemkraft.domain.LoreVayu
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.Reference
import app.atemkraft.domain.RhythmStep
import app.atemkraft.domain.Vayu

/**
 * Inhalte der Seite „Atemlehre“: wie die Yoga-Lehre Einatmen, Ausatmen und Halten deutet
 * (TEXT-13). Das ist Lehre, keine Studienlage; was Studien sagen, steht je Karte unter
 * [LorePattern.studies] mit Quelle in [studyRefs].
 *
 * Grundlage: Krishnamacharya/Desikachar (Brmhana, Langhana, Samana), Hatha Yoga Pradipika,
 * Patanjalis Yoga-Sutra, Iyengar, Kuvalayananda, für die fünf vāyus die Praśna-Upaniṣad (3. Frage).
 * Verse deutsch zitiert („2,68“), geprüft gegen die Übersetzung auf ashtangayoga.info (2026-10-17).
 *
 * Sanskrit-Begriffe stehen klein, in IAST-Umschrift und zwischen Sternchen (TEXT-14, „*prāṇa*“),
 * die UI setzt sie kursiv. Namen von Übungen und Atemtechniken (Nadi Shodhana, Bhramari, Sitali,
 * Ujjayi, Bhastrika, Kapalabhati, Viloma), Personen und Texttitel bleiben aufrecht in ihrer
 * gängigen Schreibweise: Sie sind Eigennamen wie „Box-Atmung“ und stehen so als Titel in der App.
 * Geht es um die Wortbedeutung („*viloma* heißt „gegen den Strich““), ist es ein Wort: klein,
 * kursiv, in IAST.
 */
object Atemlehre {

    val intro = "So deutet die Yoga-Tradition Einatmen, Ausatmen und Halten. Das ist Lehre, " +
        "keine Studienlage; was Studien sagen, steht jeweils unter „Studien“."

    /**
     * Herkunft des Maßes 1 : 4 : 2, gleich auf der Karte „klassisch“ und auf der Seite „Pranayama“:
     * Gheranda Samhita, Kap. 5, Reinigung der Kanäle mit Keimsilben (16 : 64 : 32; Vers je nach
     * Ausgabe etwa 5,36–5,45, geprüft 2026-10-23). Ob es dort zuerst steht, ist nicht geklärt.
     */
    const val CLASSIC_RATIO_ORIGIN = "In der Gheranda Samhita steht das Maß als 16\u00A0:\u00A064\u00A0:\u00A032 " +
        "bei der Reinigung der Kanäle (Kap.\u00A05); ob es dort zuerst vorkommt, ist offen."

    val phases = listOf(
        LorePhase(PhaseType.INHALE, "Einatmen", "*pūraka*", "Aufnehmen. In der Lehre *prāṇa*: Kraft kommt herein."),
        LorePhase(PhaseType.HOLD_FULL, "Halten voll", "*antara kumbhaka*", "Fülle bewahren, sammeln."),
        LorePhase(PhaseType.EXHALE, "Ausatmen", "*recaka*", "Loslassen. In der Lehre *apāna*: Verbrauchtes geht hinaus."),
        LorePhase(PhaseType.HOLD_EMPTY, "Halten leer", "*bāhya kumbhaka*", "Leere zulassen, still werden."),
    )

    // ---- Die fünf vāyus ----

    val vayusTeaser = "In der Yoga-Lehre fließt der Atem als *prāṇa* in fünf Strömungen, den *vāyus* („Winde“)."
    val vayusIntro = "Jede hat ihren Ort und ihre Richtung. Ein Bild der Lehre, keine Anatomie."

    /** Reihenfolge der Liste wie im Design: aufnehmen, abgeben, Mitte, oben, ganz. */
    val vayus = listOf(
        LoreVayu(Vayu.PRANA, "*prāṇa*", "Brustraum, Kopf", "Nach innen: gilt als die aufnehmende Kraft – Einatmen, Sinneseindrücke."),
        LoreVayu(Vayu.APANA, "*apāna*", "Becken, unterer Bauch", "Nach unten und außen: gilt als die abgebende Kraft – Ausatmen, Ausscheiden."),
        LoreVayu(Vayu.SAMANA, "*samāna*", "Nabelmitte", "Zur Mitte hin: gilt als die verdauende, ausgleichende Kraft zwischen Ein und Aus."),
        LoreVayu(Vayu.UDANA, "*udāna*", "Hals, Kopf", "Nach oben: gilt als die Kraft von Stimme, Ausdruck und Aufrichtung."),
        LoreVayu(Vayu.VYANA, "*vyāna*", "ganzer Körper", "Von der Mitte nach außen: gilt als die verteilende Kraft, die alles durchströmt."),
    )
    val vayusSource = "Quelle der Lehre: u. a. Praśna-Upaniṣad 3; spätere Hatha-Texte. Orte und Richtungen " +
        "werden je nach Schule etwas verschieden beschrieben."

    // ---- Grundregeln ----

    val rulesTeaser = "Einatmen nimmt auf, Ausatmen lässt los; Halten verstärkt, Tempo dosiert."

    /** Je Regel: fett gesetzter Kern, dann die Erläuterung. */
    val rules = listOf(
        "Längeres Einatmen ist *bṛṃhaṇa*" to " („nähren“): gilt als belebend und wärmend.",
        "Längeres Ausatmen ist *laṅghana*" to " („leicht machen“): gilt als beruhigend und kühlend.",
        "Halten verstärkt die Phase davor." to " Voll halten vertieft *bṛṃhaṇa*, leer halten vertieft *laṅghana*.",
        "Tempo dosiert." to " Schnell gilt als Feuer und Hitze, langsam als fein und still.",
    )
    val samanaNote = "Sind Ein- und Ausatmen gleich lang, heißt das *samāna*: Ausgleich."
    val rulesCheck = "Prüfstein aus der Lehre von Krishnamacharya und Desikachar: Wird das " +
        "Ausatmen nach dem Halten hastig oder rau, war das Verhältnis zu ehrgeizig. Langsam steigern."

    // ---- Muster ----

    private fun inhale(s: Double, passive: Boolean = false) = RhythmStep(PhaseType.INHALE, s, passive)
    private fun exhale(s: Double) = RhythmStep(PhaseType.EXHALE, s)
    private fun holdFull(s: Double) = RhythmStep(PhaseType.HOLD_FULL, s)
    private fun holdEmpty(s: Double) = RhythmStep(PhaseType.HOLD_EMPTY, s)

    val patterns = listOf(
        LorePattern(
            id = LoreIds.LANGHANA,
            title = "Ein kurz, Aus lang",
            linkName = "*laṅghana*",
            rhythm = listOf(inhale(4.0), exhale(6.0)),
            counts = "z. B. Ein 4\u00A0· Aus 6",
            teaser = "*laṅghana*: Längeres Ausatmen gilt in der Yoga-Lehre als beruhigend und kühlend.",
            teaching = "Der Schwerpunkt liegt beim Loslassen (*apāna*). *laṅghana* heißt „leicht " +
                "machen, reduzieren“. Die Lehre setzt es ein, wenn zu viel da ist: Hitze, Unruhe, " +
                "Ärger, kreisende Gedanken. Das Ausatmen wird schrittweise verlängert, bis es etwa " +
                "doppelt so lang ist wie das Einatmen.",
            typical = "Abends, vor dem Schlafen, bei Unruhe, Hitze oder Ärger.",
            studies = "Beim Ausatmen schlägt das Herz langsamer, die Richtung passt. Ob ein langes " +
                "Ausatmen mehr bringt als gleich langes, langsames Atmen, ist offen: Zwei Studien " +
                "fanden mehr Herzratenvariabilität, eine davon auch mehr Entspannung (Van Diest 2014, " +
                "Bae 2021), andere keinen Unterschied (Meehan & Shaffer 2024, Birdee 2023).",
            exerciseIds = listOf("resonanz", "bhramari", "cyclic-sighing", "zwerchfell", "sitali", "ujjayi", "lippenbremse", ExerciseIds.DAILY),
        ),
        LorePattern(
            id = LoreIds.BRMHANA,
            title = "Ein lang, Aus kurz",
            linkName = "*bṛṃhaṇa*",
            // Spiegelbild von Langhana (Ein 4 · Aus 6), gleich lang wie Samana (5 · 5): Die drei
            // Balken dauern je 10 s, Ein und Aus lassen sich direkt vergleichen (Nutzer 2026-10-21).
            rhythm = listOf(inhale(6.0), exhale(4.0)),
            counts = "z. B. Ein 6\u00A0· Aus 4",
            teaser = "*bṛṃhaṇa*: Längeres Einatmen gilt in der Yoga-Lehre als belebend und wärmend.",
            teaching = "Der Schwerpunkt liegt beim Aufnehmen (*prāṇa*). *bṛṃhaṇa* heißt „nähren, " +
                "ausdehnen“. Die Lehre setzt es ein, wenn zu wenig da ist: Müdigkeit, Schwere, " +
                "Antriebslosigkeit, Kältegefühl. Die Brust weitet sich, der Körper richtet sich auf.",
            typical = "Morgens, bei Müdigkeit, Schwere oder Trägheit.",
            studies = "Beim Einatmen steigt der Puls kurz an, die Richtung ist plausibel. Gezielt " +
                "untersucht ist langes Einatmen kaum.",
            exerciseIds = listOf(ExerciseIds.DAILY),
            appNote = "Das Muster des Tages ist an manchen Tagen sanft aktivierend; dann atmet es länger ein als aus.",
        ),
        LorePattern(
            id = LoreIds.SAMANA,
            title = "Ein gleich Aus, langsam",
            linkName = "*samāna*",
            rhythm = listOf(inhale(5.0), exhale(5.0)),
            counts = "z. B. Ein 5\u00A0· Aus 5",
            teaser = "*samāna*: Gleich langes, langsames Atmen gilt als ausgleichend und sammelnd.",
            teaching = "Weder aufbauen noch reduzieren: Ein- und Ausatmen halten sich die Waage. " +
                "Patanjali beschreibt das Ziel als Atem, der „lang und fein“ wird (Yoga-Sutra " +
                "2,50). Gilt als Grundlage, bevor man Verhältnisse verschiebt, und als Vorbereitung " +
                "auf Meditation.",
            typical = "Zum Ankommen, vor der Meditation, wenn man die Mitte sucht.",
            studies = "Hierzu gibt es die meisten Studien: Langsames Atmen um 6 Atemzüge pro Minute erhöht " +
                "die Herzratenvariabilität, das zeigt eine Auswertung von 223 Studien (Laborde " +
                "2022). Das Tempo zählt dabei mehr als das Verhältnis. Über viele Atemformen hinweg " +
                "berichteten Übende in 12 Studien etwas weniger Stress als ohne Atemübung, ein " +
                "kleiner bis mittlerer Effekt (Fincham 2023a).",
            exerciseIds = listOf("nadi-shodhana", "dirgha"),
        ),
        LorePattern(
            id = LoreIds.FEUER,
            title = "Ein gleich Aus, schnell",
            linkName = "Feuer",
            rhythm = List(8) { listOf(inhale(1.0), exhale(1.0)) }.flatten(),
            counts = "je etwa 1\u00A0s, kräftig",
            teaser = "Schnelles, kräftiges Atmen gilt in der Yoga-Lehre als Feuer: stark wärmend.",
            teaching = "Bhastrika, der „Blasebalg“: Ein- und Ausatmen gleich kräftig und schnell. " +
                "Nach der Lehre facht es *agni* an, das innere Feuer am Nabel. Die Hatha Yoga " +
                "Pradipika (2,59–2,67) zählt es zu ihren acht *kumbhakas*; dort folgt dem Blasebalg " +
                "ein Halten.",
            typical = "Bei Trägheit und Kälte, im Sitzen.",
            // Chetry 2026: Das dort geübte Bhastrika (tief, kaum verlangsamt) hob die HRV, nur die
            // hochfrequente Atmung senkte sie – nicht dem Blasebalg zuschreiben (Inhalte-Review H1).
            studies = "In einer Studie senkte schnelles, tiefes Atmen die Herzratenvariabilität; das " +
                "dort geübte Bhastrika, tief und kaum verlangsamt, hob sie dagegen (Chetry 2026, " +
                "Geübte, nur Sofortwirkung). Schnelles Atmen senkt zudem das CO₂ im Blut; Schwindel " +
                "und Kribbeln sind möglich.",
            appNote = "Keine eigene Übung; verwandt ist die Atemphase von Wim Hof.",
            caution = true,
            warning = "Nie im oder am Wasser, nicht beim Fahren; nur im Sitzen.",
        ),
        LorePattern(
            id = LoreIds.KAPALABHATI,
            title = "Aus aktiv, Ein passiv, schnell",
            linkName = "Kapalabhati",
            rhythm = List(8) { listOf(exhale(1.0), inhale(1.0, passive = true)) }.flatten(),
            counts = "Stoß aus, Einatmen von selbst",
            teaser = "Kurze, aktive Ausatemstöße gelten in der Yoga-Lehre als wärmend und klärend.",
            teaching = "*kapālabhāti* heißt „leuchtender Schädel“. Die Hatha Yoga Pradipika (2,35) " +
                "zählt es zu den sechs Reinigungen (*ṣaṭkarma*) und vergleicht es mit dem Blasebalg " +
                "eines Schmieds: Ein- und Ausatmen sehr schnell. Heute wird meist nur das Ausatmen " +
                "aktiv geübt, das Einatmen geschieht von selbst.",
            typical = "Bei Trägheit, morgens.",
            studies = studiesOfExercise("feueratmung"),
            exerciseIds = listOf("feueratmung"),
            caution = true,
            warning = "Nie im oder am Wasser, nicht beim Fahren; nur im Sitzen, auf leeren Magen.",
        ),
        LorePattern(
            id = LoreIds.HALTEN_VOLL,
            title = "Mit Halten nach dem Einatmen",
            linkName = "Halten voll",
            rhythm = listOf(inhale(4.0), holdFull(4.0), exhale(6.0)),
            counts = "z. B. Ein 4\u00A0· Halten 4\u00A0· Aus 6",
            teaser = "Halten nach dem Einatmen vertieft *bṛṃhaṇa*: Fülle bewahren, Kraft sammeln.",
            teaching = "*antara kumbhaka* hält *prāṇa* im Körper. Die Hatha-Lehre sieht im Halten den " +
                "Kern des *prāṇāyāma*: „Bewegt sich der Atem, bewegt sich der Geist; ist der Atem " +
                "still, wird der Geist still“ (Hatha Yoga Pradipika 2,2). Traditionell mit " +
                "gesenktem Kinn (*jālandhara bandha*). Die Kehle bleibt weich, nicht pressen.",
            typical = "Zum Sammeln und Konzentrieren.",
            studies = "Zum Halten selbst gibt es kaum Daten. Pressen bei geschlossener Kehle lässt " +
                "den Blutdruck schwanken.",
            exerciseIds = listOf("4-7-8", ExerciseIds.DAILY),
            appNote = "4-7-8 verbindet volles Halten mit langem Ausatmen: erst sammeln, dann loslassen.",
            origin = "Die Zuordnung zu *bṛṃhaṇa* folgt der Viniyoga-Lehre; andere Schulen gewichten anders.",
        ),
        LorePattern(
            id = LoreIds.HALTEN_LEER,
            title = "Mit Halten nach dem Ausatmen",
            linkName = "Halten leer",
            // Dieselben Werte wie „Mit Halten nach dem Einatmen“: Beide Balken sind 14 s lang, Ein
            // und Aus stehen untereinander, nur der Ort des Haltens unterscheidet sich (Nutzer 2026-10-21).
            rhythm = listOf(inhale(4.0), exhale(6.0), holdEmpty(4.0)),
            counts = "z. B. Ein 4\u00A0· Aus 6\u00A0· Halten 4",
            teaser = "Halten nach dem Ausatmen vertieft *laṅghana*: Leere zulassen, still werden.",
            teaching = "*bāhya kumbhaka* gilt als feiner und anspruchsvoller als das Halten mit " +
                "voller Lunge. Patanjali nennt Ausatmen und Anhalten als Weg zu einem klaren Geist " +
                "(Yoga-Sutra 1,34). Desikachar beschreibt die Pause nach dem Ausatmen als Zeit, in " +
                "der das innere Feuer Verbrauchtes verbrennt. In der Viniyoga-Lehre kommt dazu der eingezogene " +
                "Bauch (*uḍḍīyāna bandha*); die Hatha Yoga Pradipika setzt ihn dagegen ans Halten und an den " +
                "Beginn des Ausatmens (2,45).",
            typical = "Für Geübte, in ruhiger Verfassung.",
            studies = "Kaum Daten. Mit leerer Lunge ist der Sauerstoffvorrat klein, Atemnot kommt früher.",
            exerciseIds = listOf("box-4-4-4-4", ExerciseIds.DAILY),
            appNote = "Bei der Box-Atmung ist die leere Pause kurz. Wim Hof hält ebenfalls leer, " +
                "aber nach schnellem Atmen; das ist ein anderer Zusammenhang.",
            origin = "Die Zuordnung zu *laṅghana* folgt der Viniyoga-Lehre; andere Schulen gewichten anders.",
        ),
        LorePattern(
            id = LoreIds.SAMA_VRITTI,
            title = "Alle vier Phasen gleich",
            linkName = "*sama vṛtti*",
            rhythm = listOf(inhale(4.0), holdFull(4.0), exhale(4.0), holdEmpty(4.0)),
            counts = "z. B. 4\u00A0· 4\u00A0· 4\u00A0· 4",
            teaser = "Alle vier Phasen gleich lang heißt *sama vṛtti*: Ordnung und Gleichmaß.",
            teaching = "*sama vṛtti*, der gleichmäßige Atem, in der Form mit Pausen: Fülle und Leere " +
                "bekommen gleich viel Raum. B. K. S. Iyengar stellt ihm *viṣama vṛtti* gegenüber, " +
                "das Atmen in ungleichen Verhältnissen. Die Lehre sieht darin eine Struktur, die " +
                "den Geist ordnet.",
            typical = "Zum Fokussieren, wenn es drunter und drüber geht.",
            studies = "In einer Studie hoben täglich 5 Minuten Box-Atmung die Stimmung direkt nach dem " +
                "Üben; deutlich stärker als Achtsamkeit war dort aber nur die Seufzer-Atmung (Balban 2023).",
            exerciseIds = listOf("box-4-4-4-4"),
        ),
        LorePattern(
            id = LoreIds.KLASSISCH,
            title = "Das klassische Maß 1 : 4 : 2",
            linkName = "1 : 4 : 2",
            rhythm = listOf(inhale(4.0), holdFull(16.0), exhale(8.0)),
            counts = "z. B. Ein 4\u00A0· Halten 16\u00A0· Aus 8",
            teaser = "1 : 4 : 2 gilt als klassisches Maß: kurz aufnehmen, lange halten, doppelt so lang lösen.",
            teaching = "Gezählt wird in *mātrās*, einer traditionellen Zeiteinheit. Kuvalayananda " +
                "nennt 1 : 4 : 2 das „meistbevorzugte“ Maß und rät Anfängern zu 1 : 2 : 2. Geübt " +
                "wird es meist in der Wechselatmung. Die Hatha Yoga Pradipika beschreibt Stufen " +
                "der Übung: Anfangs schwitzt der Übende, später zittert er (2,12).",
            typical = "Lange Praxis, mit Begleitung durch einen Lehrer.",
            studies = "Als Verhältnis nicht untersucht. Lange Pausen sind nichts für den Einstieg.",
            exerciseIds = listOf("nadi-shodhana"),
            appNote = "In der App ohne Halten.",
            origin = CLASSIC_RATIO_ORIGIN,
        ),
        // Viloma I und II je als eigene Karte wie die beiden Halten-Karten: gegensätzliche
        // Richtung, eigener Rhythmus (Nutzer 2026-10-21). Werte wie die Übungen in der App.
        LorePattern(
            id = LoreIds.VILOMA_EIN,
            title = "Einatmen in Stufen (Viloma I)",
            linkName = "Viloma I",
            rhythm = listOf(inhale(2.0), holdFull(2.0), inhale(2.0), holdFull(2.0), inhale(2.0), exhale(8.0)),
            counts = "z. B. Ein in drei Stufen\u00A0· Aus 8",
            teaser = "Einatmen in Stufen gilt als sanftes *bṛṃhaṇa*: aufbauen, ohne zu drängen.",
            teaching = "*viloma* heißt „gegen den Strich“: Das Einatmen wird in kleine Abschnitte mit " +
                "kurzen Pausen geteilt, danach fließt das Ausatmen in einem Zug. Stufen beim " +
                "Einatmen gelten als aufbauend (*bṛṃhaṇa*). Iyengar teilt in Abschnitte von 2–3\u00A0s " +
                "mit ebenso langen Pausen, bis die Lunge voll ist. Die Pausen sind kurzes Halten, " +
                "aber mitten im Einatmen statt nach dem vollen Atemzug.",
            typical = "Zum Einstieg, im Liegen, wenn lange Phasen noch nicht gehen.",
            studies = studiesOfExercise("viloma-ein"),
            exerciseIds = listOf("viloma-ein"),
            appNote = "In der App mit drei Stufen; der Atemkreis wächst stufenweise und bleibt in den Pausen stehen.",
        ),
        LorePattern(
            id = LoreIds.VILOMA_AUS,
            title = "Ausatmen in Stufen (Viloma II)",
            linkName = "Viloma II",
            // Die Pausen liegen mitten im Ausatmen, die Lunge ist noch zu zwei bzw. einem Drittel
            // gefüllt: kein Halten leer (*bāhya kumbhaka*). Wie in der Übung und bei Viloma I ein
            // Halten mit Füllstand, in der App als HOLD_FULL modelliert (GeneratedExercises).
            rhythm = listOf(inhale(6.0), exhale(2.0), holdFull(2.0), exhale(2.0), holdFull(2.0), exhale(2.0)),
            counts = "z. B. Ein 6\u00A0· Aus in drei Stufen",
            teaser = "Ausatmen in Stufen gilt als sanftes *laṅghana*: loslassen, leicht werden.",
            teaching = "Umgekehrt zu Viloma I: Das Einatmen fließt in einem Zug, das Ausatmen wird in " +
                "Abschnitte mit kurzen Pausen geteilt, bis die Lunge leer ist. Stufen beim " +
                "Ausatmen gelten als lösend (*laṅghana*). Iyengar beschreibt die Übung für Anfänger " +
                "im Liegen und nennt als Erfahrung „Leichtigkeit“. Die Pausen sind kurzes Halten, " +
                "aber mitten im Ausatmen statt nach dem leeren Atemzug.",
            typical = "Zum Einstieg, im Liegen, zum Loslassen.",
            studies = studiesOfExercise("viloma-aus"),
            exerciseIds = listOf("viloma-aus"),
            appNote = "In der App mit drei Stufen; der Atemkreis schrumpft stufenweise und bleibt in den Pausen stehen.",
        ),
    )

    fun pattern(id: String): LorePattern? = patterns.firstOrNull { it.id == id }

    /**
     * Studien einer Karte, die genau eine Übung beschreibt: der Wirkungs-Teaser der Übung (eine
     * Stelle je Technik, L2) statt eines eigenen Satzes, der mit ihm auseinanderlaufen kann.
     */
    private fun studiesOfExercise(id: String): String = BuiltInExercises.all.first { it.id == id }.effect

    // ---- Weitere Einflüsse ----

    val influencesTeaser = "Auch der Weg der Luft und die Tageszeit gelten in der Lehre als wichtig."
    val influences = listOf(
        LoreInfluence(
            "Atemweg",
            "Rechtes Nasenloch: Sonne (*piṅgalā*), gilt als wärmend. Linkes Nasenloch: Mond (*iḍā*), " +
                "gilt als kühlend. Über die gerollte Zunge (Sitali): kühlend. Mit leicht verengter " +
                "Kehle (Ujjayi): Das Rauschen gilt als wärmend und sammelnd, das längere Ausatmen als " +
                "*laṅghana*. Summend (Bhramari): lenkt nach innen.",
            listOf("sitali", "ujjayi", "bhramari", "nadi-shodhana"),
        ),
        LoreInfluence("Tageszeit", "Morgens eher *bṛṃhaṇa*, abends eher *laṅghana*."),
        LoreInfluence(
            "Typ (Ayurveda)",
            "Bei Hitze und Reizbarkeit (*pitta*) *laṅghana*. Bei Schwere und Trägheit (*kapha*) " +
                "*bṛṃhaṇa*. Bei Unruhe und Zerstreutheit (*vāta*) gleichmäßig und langsam, ohne lange Pausen.",
        ),
    )
    val influencesQuote = "„Wie man Löwe, Elefant und Tiger nur langsam zähmt, so auch den Atem“ " +
        "(Hatha Yoga Pradipika 2,15)."

    // ---- Quellen ----

    val sourcesTeaser = "Klassische Texte für die Lehre, Studien für die Einordnung."

    /** Klassische Texte und Lehrbücher, Verse deutsch zitiert. */
    val textSources = listOf(
        "Patanjali: Yoga-Sutra 1,34; 2,49–2,53",
        "Svatmarama: Hatha Yoga Pradipika 2,2; 2,7–2,10; 2,12; 2,15; 2,35; 2,44–2,45; 2,51–2,68",
        "Gheranda Samhita, Kap. 5",
        "T. K. V. Desikachar: The Heart of Yoga (1995)",
        "B. K. S. Iyengar: Light on Pranayama (1981)",
        "Swami Kuvalayananda: Pranayama (1966)",
    )

    /** Studien, auf die sich die „Studien“-Zeilen der Karten stützen. */
    val studyRefs: List<Reference> = listOf(
        Refs.laborde2022,
        Refs.fincham2023a,
        Refs.vanDiest2014,
        Refs.bae2021,
        Refs.meehan2024,
        Refs.birdee2023,
        Refs.balban2023,
        Refs.chetry2026,
    )
}
