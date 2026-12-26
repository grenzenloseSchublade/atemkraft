package app.atemkraft.data

import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.BreathSide
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.DemoStep
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseDemo
import app.atemkraft.domain.Phase
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseNames
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.Segment
import app.atemkraft.domain.YogaLore

/**
 * Die Atemtechniken (Basis: Vorlage docs/F3_Atmung.html, ergänzt um Sitali und Atmen im Gehen) –
 * Protokolle und Quellen sind durch Recherche bestätigt bzw. korrigiert. Reihenfolge
 * folgt den vier Familien.
 *
 * Getaktete Techniken (guided = true) haben einen Atemkreis-Ablauf; Programme/
 * Gewohnheiten (SKY, Buteyko, Nasenatmung) sind Infoseiten ohne festen Takt.
 */
object BuiltInExercises {

    private fun secs(value: Double): PhaseDuration = PhaseDuration.Fixed((value * 1000).toLong())

    /**
     * Einführung „Erst zeigen“ ([ExerciseDemo], Eigentümer 2026-12-09) aus [phases] im Takt der Übung, je Phase die Zeile aus [lines]
     * (null = die Zeile davor bleibt), um [slowdown] gedehnt. Die Zeilen sagen die Anleitung der Übung in kurzen Schritten.
     */
    private fun demoOf(phases: List<Phase>, lines: List<String?>, slowdown: Float = ExerciseDemo.HALF_SPEED): ExerciseDemo {
        require(phases.size == lines.size) { "Einführung: ${phases.size} Phasen, ${lines.size} Zeilen" }
        return ExerciseDemo(phases.zip(lines) { phase, line -> DemoStep(phase, line) }, slowdown)
    }

    /** Die drei Zeilen des Seufzers (Doppel-Seufzer und Seufzer-Atmung): ein, oben drauf, lang aus. */
    private val sighLines = listOf("Durch die Nase tief ein …", "… oben drauf noch ein kurzer Schluck …", "… dann lang durch den Mund aus.")

    // ── A · Herunterregeln ───────────────────────────────────────────────────

    private val resonance = Exercise(
        id = "resonanz",
        name = "Resonanz-Atmung",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.WELL_SUPPORTED,
        shortDescription = "Langsam und gleichmäßig atmen, etwa sechs Atemzüge pro Minute, ohne Halten.",
        effect = "Tägliches Grundlagen-Werkzeug: 6\u00A0Atemzüge pro Minute hoben die HRV stärker als " +
            "Box oder 4-7-8.",
        effectDetail = "Die hohe HRV-Wirkung entsteht, weil bei etwa 6 Atemzügen pro Minute (etwa 0,1\u00A0Hz) Atem, " +
            "Herzschlag und Blutdruck-Regelkreis (Baroreflex) im selben Takt schwingen. Über Wochen geübt " +
            "soll das den Baroreflex stärken, so das Modell dahinter (Lehrer 2014, Shaffer 2020). In " +
            "Trainings mit dieser Atmung, allerdings mit HRV-Rückmeldung am Gerät, sanken " +
            "selbstberichteter Stress und Angst deutlich (Goessl 2017, 24 Studien). Die App startet mit " +
            "6/min; die persönliche Resonanz liegt meist zwischen 4,5 und 6,5/min. Ob das Feinsuchen " +
            "mehr bringt als 6/min, ist offen. Anders als 4-7-8 oder Box kommt Resonanz ohne Halten aus. Wichtig ist " +
            "gleichmäßiges, nicht zu tiefes Atmen, um nicht versehentlich zu hyperventilieren.",
        instructionHint = "Ca. 4\u00A0s durch die Nase ein, ca. 6\u00A0s ruhig aus, ohne zu pressen. " +
            "Wenn du magst, probiere über „Phasen anpassen“ etwas langsamere Takte.",
        cautions = listOf(
            "Gleichmäßig und nicht zu tief atmen – bei Kribbeln oder Schwindel flacher werden.",
        ),
        references = listOf(Refs.shaffer2020, Refs.lehrer2014, Refs.goessl2017, Refs.compare2025),
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 60, // ~10 min bei 10 s pro Atemzug
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0)),
                    Phase(PhaseType.EXHALE, secs(6.0)),
                ),
            ),
        ),
    )

    private val cyclicSighing = Exercise(
        id = "cyclic-sighing",
        name = "Seufzer-Atmung (Cyclic Sighing)",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.STUDIED,
        shortDescription = "Der Doppel-Seufzer als ruhige Praxis: zweimal durch die Nase ein, lang durch den Mund aus.",
        effect = "Hebt in einer Stanford-Studie die Stimmung und senkt die Atemfrequenz am " +
            "deutlichsten.",
        effectDetail = "In der Stanford-Studie (Balban 2023, 108 Personen, 30 davon mit dieser Übung, 5\u00A0min/Tag über " +
            "28 Tage) hob sie die Stimmung deutlicher als Achtsamkeit und senkte die Atemfrequenz am " +
            "stärksten. Box-Atmung und kontrollierte Hyperventilation lagen auch über Achtsamkeit, aber " +
            "nicht deutlich. Der zweite kurze Einatem bläht im flachen Atem teils kollabierte Lungenbläschen " +
            "wieder auf; der lange Ausatem fördert die CO₂-Abgabe und soll über den Vagus den " +
            "Herzschlag verlangsamen. Es ist eine einzelne, autoren-nahe Studie ohne unabhängige Replikation und ohne vorab veröffentlichten Plan, zu klein " +
            "für einen Vergleich der Techniken: ein vorsichtiges Zwischenergebnis, kein Endurteil.",
        instructionHint = "1 voller Einatem durch die Nase → kurzer zweiter Einatem ganz oben " +
            "drauf → langsam vollständig durch den Mund aus. Ca. 5\u00A0min am Stück, langer Ausatem.",
        cautions = listOf(
            "Wird dir schwindlig, hör auf und atme normal weiter.",
        ),
        references = listOf(Refs.balban2023),
        rounds = 1,
        demo = demoOf(
            listOf(Phase(PhaseType.INHALE, secs(4.0)), Phase(PhaseType.INHALE_TOP_UP, secs(1.5)), Phase(PhaseType.EXHALE, secs(7.0))),
            sighLines,
        ),
        segments = listOf(
            Segment(
                repeat = 24, // ~5 min bei ~12,5 s pro Zyklus
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0), note = "durch die Nase"),
                    Phase(PhaseType.INHALE_TOP_UP, secs(1.5), note = "durch die Nase"),
                    Phase(PhaseType.EXHALE, secs(7.0), note = "lang, durch den Mund"),
                ),
            ),
        ),
    )

    private val physiologicalSigh = Exercise(
        id = "physiological-sigh",
        name = "Doppel-Seufzer (Physiological Sigh)",
        family = BreathingFamily.DOWNREGULATE,
        // „kaum untersucht“: Die einzige Studie (Balban 2023) prüfte die 5-Minuten-Praxis, nicht den einzelnen
        // Atemzug – so sagt es auch der Teaser (TEXT-07: Teaser, Detail und Stufe widersprechen sich nicht).
        evidence = EvidenceLevel.LITTLE_STUDIED,
        shortDescription = "Der Doppel-Seufzer für den Moment: zweimal durch die Nase ein, dann lang durch den Mund aus.",
        effect = "Hob als 5-Minuten-Praxis in einer Studie die Stimmung; als Einzelatemzug noch " +
            "kaum untersucht.",
        effectDetail = "Gemeint ist die Stanford-Studie (Balban 2023): Dort hob diese Atmung " +
            "als tägliche 5-Minuten-Praxis (Seufzer-Atmung) die Stimmung; den einzelnen Atemzug " +
            "prüfte sie nicht. Die Idee dahinter: Der zweite Einatem öffnet kollabierte " +
            "Lungenbläschen wieder, der lange Ausatem soll über den Vagus den Herzschlag verlangsamen. " +
            "Als schnellster Stresslöser im Moment, wie ihn das Huberman-Lab beschreibt, ist der " +
            "Doppel-Seufzer plausibel, aber nicht geprüft. Gut belegt ist dagegen, dass der " +
            "Körper solche Seufzer von selbst erzeugt (Li 2016 fand bei Mäusen die " +
            "auslösenden Hirnstamm-Neurone). Als kurzes Werkzeug bei aufkommender Anspannung " +
            "1–3× einsetzen, danach normal weiteratmen.",
        instructionHint = "1× voll durch die Nase ein → kurzer zweiter Einatem ganz oben drauf " +
            "→ langer Ausatem durch den Mund. Bei Anspannung 1–3×, danach normal weiter.",
        cautions = listOf(
            "Wird dir schwindlig, hör auf und atme normal weiter.",
        ),
        references = listOf(Refs.li2016, Refs.balban2023),
        rounds = 3,
        demo = demoOf(
            listOf(Phase(PhaseType.INHALE, secs(2.0)), Phase(PhaseType.INHALE_TOP_UP, secs(1.0)), Phase(PhaseType.EXHALE, secs(5.0))),
            sighLines,
        ),
        segments = listOf(
            Segment(
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(2.0), note = "durch die Nase"),
                    Phase(PhaseType.INHALE_TOP_UP, secs(1.0), note = "durch die Nase"),
                    Phase(PhaseType.EXHALE, secs(5.0), note = "lang, durch den Mund"),
                ),
            ),
        ),
    )

    private val fourSevenEight = Exercise(
        id = "4-7-8",
        name = "4-7-8-Atmung",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.STUDIED,
        lore = YogaLore(
            teaser = "Andrew Weil leitet 4-7-8 aus dem *prāṇāyāma* ab: voll halten, dann lange lösen.",
            detail = "Nach der Atemlehre verbindet das Muster zwei Richtungen: Das Halten mit voller Lunge " +
                "(*antara kumbhaka*) gilt als sammelnd, das doppelt so lange Ausatmen als *laṅghana*, also " +
                "beruhigend. Das Verhältnis ähnelt dem klassischen 1 : 4 : 2, mit kürzerem Halten.",
            patternId = "halten-voll",
            source = "Swami Kuvalayananda: Pranayama",
        ),
        shortDescription = "Ein, lange halten und noch länger aus – ein Muster zum Herunterfahren am Abend.",
        effect = "Langer Ausatem zum Herunterfahren; Studien dazu sind wenige und klein.",
        effectDetail = "Als Wirkstoff hinter der Beruhigung gilt der lange Ausatem (8\u00A0s), nicht das " +
            "Halten: Ein Ausatem, länger als der Einatem, soll die Balance über den Vagus Richtung " +
            "Parasympathikus verschieben und die RSA verstärken. In einer kleinen Akutstudie sanken Puls und " +
            "systolischer Blutdruck (Vierra 2022); eine Vergleichsstudie 2025 fand dagegen keine " +
            "nennenswerte Änderung von Blutdruck oder Stimmung. Dort hob die Resonanz-Atmung (6/min) die " +
            "HRV stärker als 4-7-8 oder Box – 4-7-8 ist eher eine Variante zum Herunterfahren als ein " +
            "HRV-Training. Das populäre „natürliche Beruhigungsmittel“ (Andrew Weil) ist nicht durch " +
            "Studien belegt. Wenige Runden genügen; das 7-Sekunden-Halten bei Bedarf verkürzen.",
        instructionHint = "4\u00A0s durch die Nase ein\u00A0· 7\u00A0s halten\u00A0· 8\u00A0s durch den Mund aus\u00A0· " +
            "3–4 Runden. Zungenspitze hinter den oberen Schneidezähnen; Halten ggf. verkürzen.",
        cautions = listOf(
            "Nur im Sitzen oder Liegen – das lange Halten kann schwindelig machen.",
            "Wenige Runden genügen; zu viele können durch den CO₂-Anstieg unangenehm werden.",
            "Bei Herzerkrankung, Bluthochdruck und in der Schwangerschaft vorher ärztlich abklären.",
        ),
        references = listOf(Refs.vierra2022, Refs.compare2025),
        rounds = 4,
        segments = listOf(
            Segment(
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0), note = "durch die Nase"),
                    Phase(PhaseType.HOLD_FULL, secs(7.0)),
                    Phase(PhaseType.EXHALE, secs(8.0), note = "durch den Mund"),
                ),
            ),
        ),
    )

    private val bhramari = Exercise(
        id = "bhramari",
        name = "Summen (Bhramari)",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.STUDIED,
        lore = Pranayama.lore("bhramari", patternId = "langhana"),
        shortDescription = "Ein langer, summender Ausatem mit sanft verschlossenen Ohren, der „Bienenatem“.",
        effect = "In kleinen Studien sanken Blutdruck und Puls direkt nach dem summenden Ausatem.",
        effectDetail = "Hinter der unmittelbaren Beruhigung wirken zwei Dinge zusammen: der " +
            "lange, gegen Widerstand summende Ausatem " +
            "soll über den Vagus beruhigen (mehr HF-Anteil, langsamerer Puls), und die Vibration im " +
            "Rachen erhöht das nasale Stickstoffmonoxid stark – Summen steigert es etwa um das " +
            "15-Fache (Weitzberg 2002). Dieser NO-Effekt ist allerdings lokal in den " +
            "Nasennebenhöhlen; ein systemischer oder gar krankheitsheilender Nutzen ist nicht " +
            "belegt. Die klinischen Studien sind klein; in einer Übersicht von 2018 waren alle unverblindet " +
            "und keine randomisiert (Kuppusamy 2018). Meist zeigen sie direkt danach einen niedrigeren " +
            "Blutdruck, der Puls sank nur leicht. Ein späterer randomisierter Versuch fand keine deutliche " +
            "Änderung der Herzratenvariabilität (Upadhyay 2023). Dabei bleibt der Kiefer " +
            "locker und der Mund geschlossen.",
        instructionHint = "Durch die Nase einatmen → mit geschlossenem Mund lang summend " +
            "durch die Nase ausatmen\u00A0· 5–10 Runden, Mund geschlossen, Kiefer locker.",
        cautions = listOf(
            "Leise summen, nicht pressen.",
            "Bei Schwindel aufhören und normal weiteratmen.",
        ),
        references = listOf(Refs.pramanik2010, Refs.kuppusamy2018, Refs.upadhyay2023, Refs.weitzberg2002),
        rounds = 6,
        usualRounds = 10,
        segments = listOf(
            Segment(
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(5.0), note = "durch die Nase"),
                    Phase(PhaseType.EXHALE, secs(10.0), note = "summend, durch die Nase"),
                ),
            ),
        ),
    )

    private val diaphragmatic = Exercise(
        id = "zwerchfell",
        name = "Zwerchfellatmung",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.STUDIED,
        shortDescription = "Die Grundlage aller Übungen: langsam in den Bauch atmen statt in die Brust.",
        effect = "Die ruhige Basis aller Techniken: verlangsamt den Atem; Studien dazu sind wenige " +
            "und klein.",
        effectDetail = "Die Anspannung soll sinken, weil Bauchatmung (Zwerchfell) mehr Luft mit weniger Aufwand bewegt: " +
            "Der Atem wird von selbst langsamer, und unter etwa 10 Atemzügen pro Minute verschiebt sich " +
            "die Balance Richtung Parasympathikus, die HRV steigt (Zaccaro 2018). In einem achtwöchigen " +
            "Training (Ma 2017, n\u00A0=\u00A040) verbesserten sich Aufmerksamkeit und Stimmung, das Cortisol sank " +
            "– allerdings mit intensivem, angeleitetem Üben, nicht durch „Bauchatmung“ allein. " +
            "„Zwerchfellatmung“ ist eher ein Sammelbegriff und die Grundlage der anderen Techniken; ihre " +
            "eigene Wirkung ist schwer zu beziffern. Bei schwerer COPD mit überblähter Lunge kann betont " +
            "tiefes Bauchatmen die Atemnot eher verstärken – dann sanft dosieren.",
        instructionHint = "Hand auf den Bauch\u00A0· langsam einatmen, sodass sich der Bauch hebt " +
            "(nicht die Brust)\u00A0· langsam durch gespitzte Lippen ausatmen\u00A0· einige Minuten.",
        cautions = listOf(
            "Bei schwerer COPD mit überblähter Lunge sanft dosieren.",
        ),
        references = listOf(Refs.zaccaro2018, Refs.ma2017),
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 36, // ~6 min bei 10 s pro Atemzug
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0), note = "in den Bauch"),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "durch gespitzte Lippen"),
                ),
            ),
        ),
    )

    private val sitali = Exercise(
        id = "sitali",
        name = "Kühlatmung (Sitali)",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.STUDIED,
        lore = Pranayama.lore(
            "sitali",
            patternId = "langhana",
            appNote = "In der App ohne Halten. Nach der Atemlehre kommen zwei kühlende Züge zusammen: der Weg " +
                "über die Zunge und das längere Ausatmen (*laṅghana*).",
        ),
        shortDescription = "Über die gerollte Zunge ein, durch die Nase aus – die Luft fühlt sich dabei kühl an.",
        effect = "Soll beruhigen wie langsames Atmen, mit kühlem Sinnesreiz; eigene Studien zu Sitali " +
            "sind dünn.",
        effectDetail = "Die Wirkung soll – wie bei den anderen ruhigen Techniken – aus dem " +
            "langsamen, ausatem-betonten Atmen kommen, das die Balance Richtung Parasympathikus " +
            "verschiebt; der kühle Luftstrom über die feuchte Zunge ist ein angenehmer " +
            "Sinnesreiz, der beim Dranbleiben hilft. Die Evidenz speziell zu Sitali ist dünn: " +
            "Eine kleine, unverblindete Studie fand eine Blutdrucksenkung (Shetty 2017), verglichen " +
            "allerdings mit einer Warteliste, nicht mit einfachem langsamem Atmen. Der Name verspricht „Kühlung“, doch eine Messung " +
            "(Telles 2020) fand die Körpertemperatur sogar leicht erhöht – es ist ein gefühlt " +
            "kühler Atem, keine echte Abkühlung des Körpers.",
        instructionHint = "Zunge zu einem Röhrchen rollen, ca. 4\u00A0s kühl darüber einatmen → Mund zu, " +
            "ca. 6\u00A0s ruhig durch die Nase aus. Wer die Zunge nicht rollen kann: durch die locker " +
            "zusammengelegten Zähne einatmen (Sitkari).",
        cautions = listOf(
            "Zungenrollen ist nicht jedem möglich – dann die Sitkari-Variante (durch die Zähne).",
            "Eher nicht bei Kälte, Atemwegsinfekt, Asthma oder niedrigem Blutdruck.",
        ),
        references = listOf(Refs.shetty2017, Refs.telles2020),
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 30, // ~5 min bei 10 s pro Atemzug
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0), note = "kühl über die Zunge"),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "durch die Nase"),
                ),
            ),
        ),
    )

    // Ujjayi: Iyengar und Desikachar als Grundtechnik; Takt wie Resonanz, nur kürzer (Pranayama-Seite).
    private val ujjayi = Exercise(
        id = "ujjayi",
        name = "Siegesatem (Ujjayi)",
        family = BreathingFamily.DOWNREGULATE,
        // „kaum untersucht“ (Empfehlung E12): nur zwei kleine Studien, keine prüft Ujjayi als Anwendung gegen eine
        // Kontrolle (Mason 2013: 17 Personen, Ujjayi ohne Gewinn; Mazur 2024: 12 Personen, explorativ).
        evidence = EvidenceLevel.LITTLE_STUDIED,
        lore = Pranayama.lore("ujjayi", patternId = "langhana", appNote = "In der App ohne Halten und durch beide Nasenlöcher."),
        shortDescription = "Langsam durch die Nase atmen, die Kehle leicht verengt, sodass ein leises Rauschen entsteht.",
        effect = "Langsames Atmen mit leisem Rauschen; das Rauschen brachte in einer Studie keinen Vorteil.",
        effectDetail = "Den Hauptteil trägt vermutlich das langsame Tempo: Unter etwa 10 Atemzügen pro Minute " +
            "verschiebt sich die Balance Richtung Parasympathikus, die HRV steigt (Zaccaro 2018). Ob die " +
            "verengte Kehle etwas dazugibt, ist offen. Bei 17 Yoga-Anfängern hob langsames Atmen die " +
            "Empfindlichkeit des Baroreflexes (Blutdruck-Regelkreis); mit Ujjayi beim Ausatmen etwas " +
            "weniger, mit Rauschen beim Ein- und Ausatmen nicht deutlich (Mason 2013) – vermutlich kostet " +
            "der Widerstand in der Kehle Kraft. Bei 12 Menschen mit Querschnittlähmung hob Ujjayi die " +
            "Sauerstoffsättigung leicht (Mazur 2024, explorativ). Das Rauschen hilft eher so: Du hörst, " +
            "ob der Atem gleichmäßig fließt. Strengt es an, rausche nur beim Ausatmen.",
        instructionHint = "Mund zu, durch die Nase atmen\u00A0· Kehle leicht verengen wie beim geflüsterten „haaa“" +
            "\u00A0· ca. 4\u00A0s ein, 6\u00A0s aus, leise rauschend. Gesicht und Kiefer weich, nie pressen.",
        cautions = listOf(
            "Nie pressen (kein Valsalva): Die Kehle ist nur leicht verengt, der Atem fließt immer weiter.",
            "Das Rauschen bleibt leise, nur für dich hörbar; laut heißt zu viel Kraft.",
            "Bei Schwindel, Druck im Kopf oder Atemnot aufhören und normal weiteratmen.",
        ),
        references = listOf(Refs.mason2013, Refs.mazur2024, Refs.zaccaro2018),
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 30, // ~5 min bei 10 s pro Atemzug
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0), note = "mit leisem Rauschen"),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "mit leisem Rauschen"),
                ),
            ),
        ),
    )

    // ── B · Hochregeln ───────────────────────────────────────────────────────

    private val wimHof = Exercise(
        id = "wim-hof",
        name = "Wim Hof",
        family = BreathingFamily.UPREGULATE,
        evidence = EvidenceLevel.STUDIED,
        caution = true,
        shortDescription = "Schnell und tief atmen, dann leer halten – nur, wenn du dich gesund und ausgeruht fühlst.",
        effect = "Dämpft im Experiment die akute Entzündungsreaktion; ein Heileffekt ist " +
            "nicht belegt.",
        effectDetail = "Schnelles tiefes Atmen senkt das CO₂ (Hypokapnie: Kribbeln, Schwindel), das Halten danach " +
            "bringt einen kurzen Sauerstoffmangel. Adrenalin fährt dann den entzündungshemmenden " +
            "Botenstoff IL-10 hoch. Nach gespritztem Bakteriengift (Kox 2014, 24 Männer) fielen " +
            "Entzündungsmarker deutlich (TNF-α −53\u00A0%, IL-6 −57\u00A0%), IL-10 stieg (+194\u00A0%), die " +
            "Grippe-Symptome waren milder; laut einer Pilotstudie (Zwaag 2022) vor allem durch die " +
            "Atmung. Eine Übersicht (Almahayni 2024) stuft die Evidenz als „sehr niedrig“ ein (winzige, " +
            "fast nur männliche Stichproben); ein Heileffekt ist nicht belegt. Es ist ein bewusster " +
            "Belastungsreiz (Hormese): nur, wenn du dich gesund und ausgeruht fühlst, nie im oder am " +
            "Wasser, auch nicht in Badewanne oder Dusche.",
        instructionHint = "30 tiefe Atemzüge (tief ein, locker durch den Mund aus, nicht ganz leeren) → ausatmen und halten, so lange " +
            "angenehm → tief einatmen, 15\u00A0s halten, loslassen\u00A0· 3 Runden\u00A0· nur im Sitzen/Liegen.",
        cautions = listOf(
            "Nur im Sitzen oder Liegen – nie im/am Wasser, in Wanne oder Dusche, am Steuer: Ohnmachtsgefahr.",
            "Leichtes Kribbeln kommt vor. Wird es stark oder kommt Schwindel dazu, sofort aufhören " +
                "und normal atmen.",
            "Nur, wenn du dich gesund und ausgeruht fühlst – nicht bei einem akuten Infekt, wenn " +
                "eine Erkrankung gerade aufflammt oder du erschöpft bist.",
            "Bei Herz- oder Gefäßerkrankung, Bluthochdruck, Epilepsie, Glaukom (grüner Star), in der " +
                "Schwangerschaft sowie bei Panik-, Angst- oder anderen psychischen Erkrankungen " +
                "vorher ärztlich abklären.",
        ),
        references = listOf(Refs.kox2014, Refs.zwaag2022, Refs.whmReview2024),
        rounds = 3,
        // In der Einführung hält Wim Hof kurz; die Zeilen sagen, wie lange es in der Übung ist.
        demo = demoOf(
            listOf(
                Phase(PhaseType.INHALE, secs(1.5)),
                Phase(PhaseType.EXHALE, secs(1.5)),
                Phase(PhaseType.INHALE, secs(1.5)),
                Phase(PhaseType.EXHALE, secs(1.5)),
                Phase(PhaseType.EXHALE, secs(2.0)),
                Phase(PhaseType.HOLD_EMPTY, secs(3.0)),
                Phase(PhaseType.INHALE, secs(2.0)),
                Phase(PhaseType.HOLD_FULL, secs(3.0)),
                Phase(PhaseType.EXHALE, secs(2.0)),
            ),
            listOf(
                "Tief ein …",
                "… locker durch den Mund aus, nicht ganz leer.",
                "So geht es 30 Atemzüge lang …",
                null,
                "… dann ganz aus …",
                "… und leer halten, bis der Atem von selbst kommt.",
                "Tief ein …",
                "… und halten, in der Übung 15\u00A0s …",
                "… dann loslassen.",
            ),
        ),
        segments = listOf(
            Segment(
                repeat = 30,
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(1.5), note = "tief"),
                    Phase(PhaseType.EXHALE, secs(1.5), note = "locker, durch den Mund"),
                ),
            ),
            Segment(
                phases = listOf(
                    Phase(PhaseType.EXHALE, secs(2.0), note = "ganz"),
                    Phase(
                        PhaseType.HOLD_EMPTY,
                        PhaseDuration.UntilUrge,
                        note = "tippen beim Atemreiz",
                    ),
                    Phase(PhaseType.INHALE, secs(2.0), note = "tief"),
                    Phase(PhaseType.HOLD_FULL, secs(15.0)),
                    // Nach dem Erholungsatem wird ausgeatmet, bevor die nächste Runde mit Einatmen
                    // beginnt – sonst stünde der Kreis dort voll (MOTION-03, S-11).
                    Phase(PhaseType.EXHALE, secs(2.0), note = "loslassen"),
                ),
            ),
        ),
    )

    private val fireBreath = Exercise(
        id = "feueratmung",
        name = "Feueratmung (Kapalabhati)",
        family = BreathingFamily.UPREGULATE,
        evidence = EvidenceLevel.LITTLE_STUDIED,
        caution = true,
        lore = Pranayama.lore("kapalabhati", patternId = "kapalabhati"),
        shortDescription = "Kräftige, schnelle Ausatemstöße aus dem Bauch zum Wachwerden, nicht zur Beruhigung.",
        effect = "Die schnellen Ausatemstöße sollen wach machen; das ist plausibel, aber kaum untersucht.",
        effectDetail = "Die Idee hinter dem Wachheits-Schub: Die schnellen, aktiven Ausatemstöße " +
            "bei passivem Einatem treiben die Ventilation weit über den Bedarf – das senkt kurz " +
            "das CO₂ und soll den Sympathikus aktivieren (höherer Puls, mehr Aufmerksamkeit). " +
            "Studien dazu sind klein, oft unkontrolliert und kurzfristig und weichen in Tempo und " +
            "Ausführung häufig vom Text ab (Chetry 2022); traditionelle „Reinigungs-/Detox“-Aussagen sind " +
            "nicht belegt. Verwandt mit der Wim-Hof-Atmung, aber ohne deren lange Atempausen. Bei " +
            "kräftiger, langer Ausführung ist sehr selten ein Lungenkollaps (Pneumothorax) beschrieben " +
            "(Fallbericht Johnson 2004) – auf leeren Magen, im Sitzen und nicht übertreiben.",
        instructionHint = "Etwa 1 kräftiger Ausatemstoß pro Sekunde durch die Nase, passiver " +
            "Einatem\u00A0· 30 Stöße, dann ca. 45\u00A0s locker atmen\u00A0· 3 Runden.",
        cautions = listOf(
            "Nur im Sitzen, auf leeren Magen – nie im oder am Wasser, nie beim Fahren.",
            "Nicht bei Schwangerschaft, unkontrolliertem Bluthochdruck, Herzerkrankung, " +
                "Epilepsie, Glaukom (grüner Star), Hernie (Eingeweidebruch) oder Panikstörung.",
            "Schwindel bis zur Ohnmacht ist möglich: dann sofort aufhören und normal atmen.",
            "Selten ist nach kräftiger, langer Ausführung ein Lungenkollaps (Pneumothorax) beschrieben.",
        ),
        references = listOf(Refs.chetry2022, Refs.kapalabhatiCase2004),
        rounds = 3,
        demo = demoOf(
            List(STROKES_SHOWN) { listOf(Phase(PhaseType.EXHALE, secs(0.5)), Phase(PhaseType.INHALE, secs(0.5))) }.flatten() +
                Phase(PhaseType.REST, secs(4.0)),
            listOf("Kurz und kräftig durch die Nase aus …", null, "… ein geht von selbst, der Bauch lässt los.") +
                List(2 * STROKES_SHOWN - 3) { null } + "Nach 30 Stößen locker weiteratmen.",
        ),
        segments = listOf(
            Segment(
                repeat = 30,
                phases = listOf(
                    Phase(PhaseType.EXHALE, secs(0.5), note = "Stoß, durch die Nase"),
                    Phase(PhaseType.INHALE, secs(0.5), note = "passiv, durch die Nase"),
                ),
            ),
            Segment(
                phases = listOf(
                    Phase(PhaseType.REST, secs(45.0)),
                ),
            ),
        ),
    )

    // ── C · Balancieren / Programme ──────────────────────────────────────────

    // ---- Viloma: Atmen in Stufen (Iyengar, Light on Pranayama, Kap. 20) ----
    // Der Füllstand (BreathLevel) lässt den Atemkreis stufenweise wachsen bzw. schrumpfen und in
    // den Pausen stehen bleiben; ohne ihn liefe jede Stufe von leer bis voll.

    private const val THIRD = 1f / 3f
    private const val TWO_THIRDS = 2f / 3f

    /** Viloma in der Einführung: anderthalbfach statt halbes Tempo – die Ausatmung dauert schon 8 s. */
    private const val VILOMA_SLOWDOWN = 1.5f

    /** Feueratmung in der Einführung: so viele Stöße, dann die Pause – genug, um den Takt zu sehen. */
    private const val STROKES_SHOWN = 4

    private val vilomaCautions = listOf(
        "Anfangs im Liegen üben und nie pressen; in den Pausen entweicht keine Luft.",
        "Bei Schwindel, Druck oder Atemnot sofort normal weiteratmen.",
        "Bei Herz- oder Lungenerkrankung und in der Schwangerschaft vorher ärztlich abklären.",
    )

    private val vilomaEffectDetail = "Viloma ist eine Form sehr langsamen Atmens: Ein Atemzug dauert 16–18\u00A0s, " +
        "also gut drei Atemzüge pro Minute. Für langsames Atmen allgemein zeigen Übersichten mehr " +
        "Herzratenvariabilität und Entspannung (Zaccaro 2018). Ob die Pausen dabei etwas beitragen, ist " +
        "nicht untersucht; eine Studie zu Viloma selbst gibt es nicht. Nicht verwechseln mit „Anuloma " +
        "Viloma“, der Wechselatmung."

    private val vilomaIn = Exercise(
        id = "viloma-ein",
        name = "Einatmen in Stufen (Viloma I)",
        family = BreathingFamily.BALANCE,
        evidence = EvidenceLevel.LITTLE_STUDIED,
        lore = Pranayama.lore(
            "viloma",
            patternId = "viloma-ein",
            appNote = "Diese Übung ist Viloma I, in der App mit drei Stufen.",
            morePatternIds = listOf("brmhana"),
        ),
        shortDescription = "In drei Stufen mit kurzen Pausen ein, dann lang und ruhig aus.",
        effect = "Langsames Atmen in Stufen; zu Viloma selbst gibt es keine Studien.",
        effectDetail = vilomaEffectDetail,
        instructionHint = "2\u00A0s ein\u00A0· 2\u00A0s halten\u00A0· 2\u00A0s ein\u00A0· 2\u00A0s halten\u00A0· 2\u00A0s ein bis ganz voll\u00A0· " +
            "8\u00A0s langsam aus. In den Pausen nichts entweichen lassen, nichts erzwingen.",
        cautions = vilomaCautions,
        references = listOf(Refs.zaccaro2018),
        demo = demoOf(
            listOf(
                Phase(PhaseType.INHALE, secs(2.0), level = BreathLevel(0f, THIRD)),
                Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, level = BreathLevel.at(THIRD)),
                Phase(PhaseType.INHALE, secs(2.0), level = BreathLevel(THIRD, TWO_THIRDS)),
                Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, level = BreathLevel.at(TWO_THIRDS)),
                Phase(PhaseType.INHALE, secs(2.0), level = BreathLevel(TWO_THIRDS, 1f)),
                Phase(PhaseType.EXHALE, secs(8.0)),
            ),
            listOf("Ein Stück einatmen …", "… kurz anhalten, nichts entweicht …", "… noch ein Stück ein …", "… wieder kurz anhalten …", "… bis ganz voll …", "… dann langsam in einem Zug aus."),
            slowdown = VILOMA_SLOWDOWN,
        ),
        segments = listOf(
            Segment(
                repeat = 17, // 18-s-Zyklus → gut 5 min
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(2.0), note = "1. Stufe", level = BreathLevel(0f, THIRD)),
                    Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, note = "Pause", level = BreathLevel.at(THIRD)),
                    Phase(PhaseType.INHALE, secs(2.0), note = "2. Stufe", level = BreathLevel(THIRD, TWO_THIRDS)),
                    Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, note = "Pause", level = BreathLevel.at(TWO_THIRDS)),
                    Phase(PhaseType.INHALE, secs(2.0), note = "3. Stufe", level = BreathLevel(TWO_THIRDS, 1f)),
                    Phase(PhaseType.EXHALE, secs(8.0), note = "langsam, in einem Zug"),
                ),
            ),
        ),
    )

    // Dirgha: moderne Lehre (Sivananda, Integral Yoga). Drei Teile ohne Pausen; der Füllstand
    // lässt den Atemkreis in einem Zug wachsen, die Notizen wechseln mit dem Körperraum.
    private val dirgha = Exercise(
        id = "dirgha",
        name = "Dreiteilige Atmung (Dirgha)",
        family = BreathingFamily.BALANCE,
        evidence = EvidenceLevel.LITTLE_STUDIED,
        lore = Pranayama.lore(
            "dirgha",
            patternId = "samana",
            appNote = "Nach der Atemlehre ist das Muster *samāna*: Ein- und Ausatmen sind gleich lang.",
        ),
        shortDescription = "Fließend in drei Teilen ein, erst Bauch, dann Flanken, dann Brust, und umgekehrt aus.",
        effect = "Langsames, volles Atmen; zur dreiteiligen Atmung selbst gibt es keine eigenen Studien.",
        effectDetail = "Dirgha ist eine Form langsamen Atmens: Ein Atemzug dauert 12\u00A0s, also 5 Atemzüge pro " +
            "Minute. Für langsames Atmen allgemein zeigen Übersichten mehr Herzratenvariabilität und " +
            "Entspannung (Zaccaro 2018). Ob die Aufteilung in Bauch, Flanken und Brust etwas beiträgt, ist " +
            "nicht untersucht. Ihr Wert liegt eher im Spüren: Du lernst, wo sich der Körper beim Atmen " +
            "bewegt. Die drei Teile sind ein Bild für die Aufmerksamkeit; die Lunge füllt sich als Ganzes. " +
            "Nicht bis zum Anschlag atmen, der Atem bleibt bequem.",
        instructionHint = "Eine Hand auf den Bauch, eine auf die Brust\u00A0· einatmen in Bauch, Flanken, Brust, " +
            "ohne Pause\u00A0· ausatmen von der Brust über die Flanken zum Bauch\u00A0· bequem, nicht maximal.",
        cautions = listOf(
            "Bequem atmen, nicht bis zum Anschlag; sonst kommt leicht Schwindel.",
            "Bei schwerer COPD mit überblähter Lunge sanft dosieren.",
        ),
        references = listOf(Refs.zaccaro2018),
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 25, // ~5 min bei 12 s pro Atemzug
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(2.0), note = "Bauch", level = BreathLevel(0f, THIRD)),
                    Phase(PhaseType.INHALE, secs(2.0), note = "Flanken", level = BreathLevel(THIRD, TWO_THIRDS)),
                    Phase(PhaseType.INHALE, secs(2.0), note = "Brust", level = BreathLevel(TWO_THIRDS, 1f)),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "Brust, Flanken, Bauch"),
                ),
            ),
        ),
    )

    private val vilomaOut = Exercise(
        id = "viloma-aus",
        name = "Ausatmen in Stufen (Viloma II)",
        family = BreathingFamily.DOWNREGULATE,
        evidence = EvidenceLevel.LITTLE_STUDIED,
        lore = Pranayama.lore(
            "viloma",
            patternId = "viloma-aus",
            appNote = "Diese Übung ist Viloma II, in der App mit drei Stufen.",
            morePatternIds = listOf("langhana"),
        ),
        shortDescription = "In einem Zug ein, dann in drei Stufen mit kurzen Pausen aus.",
        effect = "Langsames Ausatmen in Stufen; zu Viloma selbst gibt es keine Studien.",
        effectDetail = vilomaEffectDetail,
        instructionHint = "6\u00A0s ruhig ein\u00A0· 2\u00A0s aus\u00A0· 2\u00A0s halten\u00A0· 2\u00A0s aus\u00A0· 2\u00A0s halten\u00A0· 2\u00A0s aus bis " +
            "ganz leer. In den Pausen nichts entweichen lassen, nichts erzwingen.",
        cautions = vilomaCautions,
        references = listOf(Refs.zaccaro2018),
        demo = demoOf(
            listOf(
                Phase(PhaseType.INHALE, secs(6.0)),
                Phase(PhaseType.EXHALE, secs(2.0), level = BreathLevel(1f, TWO_THIRDS)),
                Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, level = BreathLevel.at(TWO_THIRDS)),
                Phase(PhaseType.EXHALE, secs(2.0), level = BreathLevel(TWO_THIRDS, THIRD)),
                Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, level = BreathLevel.at(THIRD)),
                Phase(PhaseType.EXHALE, secs(2.0), level = BreathLevel(THIRD, 0f)),
            ),
            listOf("Ruhig in einem Zug ein …", "… ein Stück aus …", "… kurz anhalten, nichts entweicht …", "… noch ein Stück aus …", "… wieder kurz anhalten …", "… bis ganz leer."),
            slowdown = VILOMA_SLOWDOWN,
        ),
        segments = listOf(
            Segment(
                repeat = 19, // 16-s-Zyklus → gut 5 min
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(6.0), note = "ruhig, in einem Zug"),
                    Phase(PhaseType.EXHALE, secs(2.0), note = "1. Stufe", level = BreathLevel(1f, TWO_THIRDS)),
                    Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, note = "Pause", level = BreathLevel.at(TWO_THIRDS)),
                    Phase(PhaseType.EXHALE, secs(2.0), note = "2. Stufe", level = BreathLevel(TWO_THIRDS, THIRD)),
                    Phase(PhaseType.HOLD_FULL, secs(2.0), label = PhaseNames.HOLD, note = "Pause", level = BreathLevel.at(THIRD)),
                    Phase(PhaseType.EXHALE, secs(2.0), note = "3. Stufe", level = BreathLevel(THIRD, 0f)),
                ),
            ),
        ),
    )

    private val box = Exercise(
        id = "box-4-4-4-4",
        name = "Box-Atmung",
        family = BreathingFamily.BALANCE,
        evidence = EvidenceLevel.STUDIED,
        lore = YogaLore(
            teaser = "Alle Phasen gleich lang heißt im Yoga *sama vṛtti*, der gleichmäßige Atem.",
            detail = "*sama vṛtti* nennt B. K. S. Iyengar das Atmen in gleich langen Phasen, auch mit Pausen; " +
                "ungleiche Verhältnisse heißen *viṣama vṛtti*. Fülle und Leere bekommen gleich viel Raum, die " +
                "Lehre sieht darin Ordnung für den Geist. Die Box-Atmung selbst ist eine moderne Form.",
            patternId = "sama-vritti",
            source = "B. K. S. Iyengar: Light on Pranayama",
        ),
        shortDescription = "Vier gleich lange Phasen – ein, halten, aus, halten – für „ruhig, aber wach“.",
        effect = "Für „ruhig, aber wach“ vor einer Aufgabe; speziell zu Box gibt es nur wenige Studien.",
        effectDetail = "„Ruhig, aber wach“ entsteht, weil gleich lange Phasen mit zwei Pausen den Atem auf einen " +
            "langen, ruhigen Rhythmus takten und so HRV und Baroreflex stützen sollen – die Belege stammen vor " +
            "allem aus der allgemeinen Slow-Breathing-Forschung, wenig aus Box-spezifischen Studien. In " +
            "der Stanford-Studie (Balban 2023) sank die Anspannung direkt nach der Box-Atmung; deutlich " +
            "stärker als Achtsamkeit hob die Stimmung dort aber nur die Seufzer-Atmung. Die bekannte " +
            "„Navy-SEAL“-Erzählung ist Folklore, kein Studienbeleg. Achtung: Die Atempausen können bei " +
            "Panik Lufthunger auslösen; dann besser eine Technik ohne Halten (z. B. Resonanz). Für reine " +
            "HRV waren 6 Atemzüge pro Minute in einer Vergleichsstudie stärker (Marchant 2025).",
        instructionHint = "4\u00A0s ein\u00A0· 4\u00A0s halten\u00A0· 4\u00A0s aus\u00A0· 4\u00A0s halten\u00A0· ca. 2–5\u00A0min. " +
            "Durch die Nase. Zu lang? Nimm 3-3-3-3. Ideal vor einer Aufgabe – ruhig und konzentriert.",
        cautions = listOf(
            "Lösen die Pausen Lufthunger oder Panik aus, nimm eine Technik ohne Halten (z. B. Resonanz).",
        ),
        references = listOf(Refs.balban2023, Refs.compare2025),
        // In Minuten einstellbar wie jeder gleichmäßige Takt (Eigentümer 2026-12-26), nicht in Runden.
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 8, // ~2 min bei 16 s pro Runde
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(4.0)),
                    Phase(PhaseType.HOLD_FULL, secs(4.0)),
                    Phase(PhaseType.EXHALE, secs(4.0)),
                    Phase(PhaseType.HOLD_EMPTY, secs(4.0)),
                ),
            ),
        ),
    )

    private val nadiShodhana = Exercise(
        id = "nadi-shodhana",
        name = "Wechselatmung (Nadi Shodhana)",
        family = BreathingFamily.BALANCE,
        evidence = EvidenceLevel.STUDIED,
        lore = Pranayama.lore(
            "nadi-shodhana",
            patternId = "samana",
            appNote = "In der App ohne Halten; nach der Atemlehre ist das Muster *samāna*.",
        ),
        shortDescription = "Abwechselnd durch je ein Nasenloch atmen, langsam und mit dem Finger gelenkt.",
        effect = "Langsamer Wechselrhythmus; eine Meta-Analyse fand niedrigeren Blutdruck, " +
            "Studien sind schwach.",
        effectDetail = "Wahrscheinlicher Wirkstoff ist das langsame, ausatem-betonte Atmen, nicht der " +
            "Nasenloch-Wechsel selbst – die Vorstellung, einzelne Nasenlöcher steuerten gezielt " +
            "Sympathikus bzw. Gehirnhälften, ist spekulativ. Eine Meta-Analyse (Nam 2024, 6 RCTs, " +
            "n\u00A0=\u00A0525) fand eine Blutdrucksenkung (oberer Wert um etwa 7\u00A0mmHg), bei allerdings hoher " +
            "Heterogenität und kaum Verblindung; kleinere Studien berichten uneinheitliche HRV-Effekte " +
            "(Mittal 2025: Anstieg; Upadhyay 2023: keine Änderung). Der Wechsel-Rhythmus und das " +
            "Mitführen der Hand binden die Aufmerksamkeit und helfen beim Zentrieren, auch wenn der " +
            "Mechanismus offen ist. Die App gibt nur Takt und Seitenwechsel vor, ohne erzwungenes Halten.",
        instructionHint = "Rechtes Nasenloch zu, links ein → links zu, rechts aus → rechts ein → " +
            "links aus\u00A0· langsam\u00A0· ca. 5\u00A0min. Die App gibt nur den Takt + Seitenwechsel vor.",
        cautions = listOf(
            "Braucht eine freie Hand zum Schließen der Nasenlöcher – kein freihändiger Ablauf.",
            "Bei verstopfter Nase schwer umsetzbar – dann auslassen.",
        ),
        references = listOf(Refs.nam2024, Refs.mittal2025, Refs.upadhyay2023),
        rounds = 1,
        // Im Takt der Übung: Ihre Phasen sind schon lang, schwer ist hier der Seitenwechsel, nicht das Tempo.
        demo = demoOf(
            listOf(Phase(PhaseType.INHALE, secs(5.0)), Phase(PhaseType.EXHALE, secs(6.0)), Phase(PhaseType.INHALE, secs(5.0)), Phase(PhaseType.EXHALE, secs(6.0))),
            listOf("Rechtes Nasenloch zu, links ein …", "… links zu, rechts aus …", "… rechts wieder ein …", "… rechts zu, links aus."),
            slowdown = 1f,
        ),
        segments = listOf(
            Segment(
                repeat = 15, // ~5,5 min
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(5.0), note = "links", side = BreathSide.LEFT),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "rechts", side = BreathSide.RIGHT),
                    Phase(PhaseType.INHALE, secs(5.0), note = "rechts", side = BreathSide.RIGHT),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "links", side = BreathSide.LEFT),
                ),
            ),
        ),
    )

    private val sky = Exercise(
        id = "sky",
        name = "Sudarshan Kriya (SKY)",
        family = BreathingFamily.BALANCE,
        evidence = EvidenceLevel.STUDIED,
        lore = YogaLore(
            teaser = "SKY verbindet klassische *prāṇāyāmas*: Ujjayi, Bhastrika und Atmen in wechselndem Tempo.",
            detail = "Ujjayi, das Atmen mit leicht verengter Kehle, gilt in der Hatha-Lehre als wärmend und " +
                "sammelnd. Bhastrika, der „Blasebalg“, gilt als Feuer. Der Hauptteil, die Kriya, wechselt " +
                "langsame, mittlere und schnelle Atemzyklen; nach der Atemlehre wechseln damit *laṅghana* und " +
                "*bṛṃhaṇa*. Das Programm stammt aus den 1980er-Jahren (Art of Living).",
            patternId = "feuer",
            source = "Hatha Yoga Pradipika 2,51–2,53; 2,59–2,67",
        ),
        guided = false,
        shortDescription = "Ein Atemprogramm aus mehreren Mustern, das in Kursen mit geführter Audio gelehrt wird.",
        effect = "Wurde als Kursprogramm in Studien geprüft, meist von programmnahen Forschenden.",
        effectDetail = "SKY ist keine Einzeltechnik, sondern ein angeleitetes Programm aus " +
            "langsamen und schnellen Atemstufen; es soll die autonome Balance verschieben (mehr " +
            "Vagustonus, weniger Sympathikus). Eine frühe, kleine und unverblindete Studie " +
            "(Janakiramaiah 2000, 45 Personen) prüfte SKY bei schwerer Depression; sie ist kein Grund, " +
            "eine Behandlung zu ersetzen. Neuere, sauberere Studien (Seppälä 2020, n\u00A0=\u00A0131) fanden " +
            "Vorteile bei Stress und Wohlbefinden. Viel Evidenz stammt von programmnahen " +
            "Forschenden und ist niedrig bis moderat; die Effekte sind vermutlich " +
            "überzeichnet. Der genaue Kriya-Rhythmus wird im Kurs per Audio vermittelt und lässt " +
            "sich nicht in einen einfachen Takt übersetzen.",
        instructionHint = "Braucht Anleitung (Kurs/App von Art of Living) – lässt sich nicht in " +
            "einen einfachen getakteten Ablauf übersetzen.",
        references = listOf(Refs.sky2000, Refs.seppala2020),
    )

    // ── D · Funktionell ──────────────────────────────────────────────────────

    private val pursedLip = Exercise(
        id = "lippenbremse",
        name = "Lippenbremse",
        family = BreathingFamily.FUNCTIONAL,
        evidence = EvidenceLevel.STUDIED,
        shortDescription = "Gegen leicht gespitzte Lippen langsam ausatmen, wenn der Atem hektisch wird.",
        effect = "Verlangsamt den Ausatem; in einer Meta-Analyse wurde das Atmen ruhiger und " +
            "langsamer.",
        effectDetail = "Wie sie wirkt: Der Gegendruck der gespitzten Lippen hält " +
            "die kleinen Atemwege beim " +
            "Ausatmen offen und verlängert den Ausatem – das senkt die Atemfrequenz, " +
            "besonders bei COPD und unter Belastung. Eine Meta-Analyse (Mayer 2018) bestätigt das " +
            "langsamere, ruhigere Atmen, fand aber keinen verlässlichen Gewinn bei Gehstrecke oder " +
            "Sauerstoffsättigung; spürbar belastbarer wird nur ein Teil der Übenden. In einer RCT " +
            "bei Menschen mit stark erhöhtem Blutdruck in der Notaufnahme sanken – kombiniert " +
            "mit Mitzählen – auch Blutdruck und Puls (Mitsungnern 2021). Im Alltag ist sie " +
            "sofort einsetzbar, wenn der Atem hektisch wird – ohne den Ausatem zu pressen.",
        instructionHint = "Ca. 2\u00A0s durch die Nase ein → ca. 4\u00A0s langsam gegen gespitzte Lippen aus " +
            "(Ausatem doppelt so lang).",
        cautions = listOf(
            "Bei plötzlicher Atemnot, Brustschmerz oder blauen Lippen: Notruf 112, keine Übung.",
            "Bei bekannter Lungenerkrankung ergänzend zur Behandlung, nicht statt ihrer.",
        ),
        references = listOf(Refs.pursedLip2021, Refs.mayer2018),
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 40, // ~4 min
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(2.0), note = "durch die Nase"),
                    Phase(PhaseType.EXHALE, secs(4.0), note = "gegen die Lippen"),
                ),
            ),
        ),
    )

    private val walkingBreath = Exercise(
        id = "walking-breath",
        name = "Atmen im Gehen",
        family = BreathingFamily.FUNCTIONAL,
        evidence = EvidenceLevel.LITTLE_STUDIED,
        shortDescription = "Im Takt der Schritte atmen: wenige Schritte ein, etwa doppelt so viele aus.",
        effect = "Langsames Atmen im Takt der Schritte; als eigene Technik ist es nicht untersucht.",
        effectDetail = "Das Prinzip ist dasselbe wie bei den anderen ruhigen Techniken: ein " +
            "Ausatem, der länger ist als der Einatem, soll über den Vagus beruhigen (Zaccaro " +
            "2018). Neu ist nur das Format – der Atem koppelt an die Schritte, und das Mitzählen " +
            "der Schritte bindet die Aufmerksamkeit, was hilft, sich aus Grübeln oder Anspannung " +
            "zu lösen. Es gibt keinen eigenen Studienbeleg für genau diese Technik; ihr " +
            "Wert liegt in der Alltagstauglichkeit – langsam atmen, während du dich bewegst oder " +
            "weg von einem Auslöser gehst. Tempo nicht zu hoch wählen, der Ausatem bleibt länger " +
            "als der Einatem.",
        instructionHint = "Im gleichmäßigen Gehen etwa 3 Schritte lang einatmen, etwa 6 Schritte lang " +
            "ausatmen. Zählt sich von allein; bei Bedarf die Schrittzahl an dein Tempo anpassen " +
            "(Ausatem länger als Einatem).",
        cautions = listOf(
            "Tempo nicht zu hoch wählen – sonst droht Hyperventilation/Schwindel.",
            "Kein Ersatz für eine Behandlung bei Panikstörung.",
        ),
        references = listOf(Refs.zaccaro2018),
        // Wer geht, setzt sich danach nicht eben hin: keine stille Meditation im Anschluss.
        silenceAfterAllowed = false,
        rounds = 1,
        segments = listOf(
            Segment(
                repeat = 30, // ~4,5 min bei 9 s pro Atemzug
                phases = listOf(
                    Phase(PhaseType.INHALE, secs(3.0), note = "3 Schritte"),
                    Phase(PhaseType.EXHALE, secs(6.0), note = "6 Schritte"),
                ),
            ),
        ),
    )

    private val buteyko = Exercise(
        id = "buteyko",
        name = "Buteyko",
        family = BreathingFamily.FUNCTIONAL,
        evidence = EvidenceLevel.STUDIED,
        guided = false,
        shortDescription = "Leiser und weniger durch die Nase atmen – ein Training über Wochen, kein Akut-Trick.",
        effect = "In Studien besserte sich vor allem die Lebensqualität; die Studienlage " +
            "ist schwach.",
        effectDetail = "Buteyko übt bewusst sparsames, ruhiges Nasenatmen samt kurzer Atempausen („Control Pause“), " +
            "um die CO₂-Toleranz zu erhöhen. Die Cochrane-Übersicht (2020, Atemübungen bei Asthma, nur 2 " +
            "von 22 Studien zu Buteyko) fand bessere Lebensqualität (moderate Evidenz); die Wirkung auf " +
            "Symptome blieb unklar, die Lungenfunktion uneinheitlich (sehr niedrige Evidenz). Die " +
            "angenommene CO₂-Korrektur ließ sich nicht bestätigen (Bowler 1998) – der Nutzen kommt eher " +
            "aus ruhigerem Atmen und weniger Atem-Aufwand. Entwickelt wurde es für Menschen mit Asthma " +
            "und gestörter Atmung mit Atemnot. Wichtig: ein ergänzendes Wochen-Training neben der ärztlichen " +
            "Behandlung, kein Akut-Trick und kein Ersatz für Asthma-Medikamente.",
        instructionHint = "Bewusst weniger und ruhiger durch die Nase atmen, sanfte „Lufthunger“-" +
            "Phasen, über Wochen. Messbarer Anker: die Control Pause (Dauer der Atempause).",
        cautions = listOf(
            "Ersetzt keine Asthma-Medikamente – Kortison-Sprays nie eigenmächtig reduzieren oder absetzen.",
            "Bei einem akuten Asthma-Anfall gilt dein Notfallplan, nicht diese Übung.",
        ),
        references = listOf(Refs.buteykoPrem2013, Refs.buteykoCochrane2020, Refs.bowler1998),
    )

    private val nasalBreathing = Exercise(
        id = "nasenatmung",
        name = "Nasenatmung (Basis)",
        family = BreathingFamily.FUNCTIONAL,
        evidence = EvidenceLevel.LITTLE_STUDIED,
        guided = false,
        shortDescription = "Tagsüber und nachts durch die Nase atmen – eine Gewohnheit, keine eigene Sitzung.",
        effect = "Das Fundament: Die Nase filtert und befeuchtet die Luft und liefert " +
            "Stickstoffmonoxid mit.",
        effectDetail = "In den Nasennebenhöhlen entsteht laufend Stickstoffmonoxid (NO), das mit " +
            "der eingeatmeten Luft in die Lunge gelangt und dort Gefäße und Bronchien weitet – das " +
            "verbessert die Sauerstoffaufnahme (Lundberg 1996: messbar höherer Sauerstoffwert bei " +
            "Nasen- gegenüber Mundatmung). Dazu wärmt, befeuchtet und filtert die Nase die Luft " +
            "und bremst durch ihren Widerstand das Atemtempo. Die Belege sind vor allem " +
            "physiologisch; große Studien zu harten Gesundheits-Endpunkten fehlen. Für Alltag " +
            "und Schlaf ist die Nasenatmung der Mundatmung vorzuziehen; bei harter körperlicher " +
            "Belastung ist der Wechsel zur Mundatmung normal und sinnvoll.",
        instructionHint = "Konsequent durch die Nase atmen, auch bei leichter Belastung und " +
            "idealerweise im Schlaf. Bei chronisch verstopfter Nase die Ursache angehen.",
        references = listOf(Refs.nasalNo1996),
    )

    /** Alle Übungen in Familien-Reihenfolge (A → D). */
    val all: List<Exercise> = listOf(
        resonance, cyclicSighing, physiologicalSigh, fourSevenEight, bhramari, diaphragmatic, sitali, ujjayi, vilomaOut,
        wimHof, fireBreath,
        box, nadiShodhana, sky, vilomaIn, dirgha,
        pursedLip, walkingBreath, buteyko, nasalBreathing,
    )
}
