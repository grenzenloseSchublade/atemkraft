# Spezifikation: Tab „Lernen“ – Ein Atemzug, Yoga-Lehre, Zeitstrahl, Begriffe, Über

Regeln: [STYLEGUIDE TEXT-13](../STYLEGUIDE.md#text) (Yoga-Lehre getrennt von der Studienlage), TEXT-14 (Sanskrit), FARBE-04/-07, MOTION-02; Anatomie der Karten und Köpfe in [§4.5](../STYLEGUIDE.md#anatomie). Entscheidungen in [DECISIONS.md](../DECISIONS.md). Code seit 3.0: `feature/wissen` (`WissenScreen`, Yoga-Lehre in `LehreContent.kt` und `LehreVayus.kt`, Begriffe in `BegriffeScreen.kt`); die Seiten von 2.11 (`ui/learn/`, `ui/atemlehre/`, `ui/glossary/`) sind gelöscht. Inhalte in `data/LearnContent.kt`, `data/YogaLehre.kt`, `data/Atemlehre.kt`, `data/Pranayama.kt`, `data/Glossary.kt`. Seitenkonzept: [recherche/2026-11-26-seitenkonzept.md](../recherche/2026-11-26-seitenkonzept.md) §4.

## Tab „Lernen“ (`LearnScreen`)

Seitentyp Tab-Startseite (Seitenkonzept 2026-11-26, Paket 3.0-B): verstehen, und von dort ins Üben finden. Zahnrad im Kopf wie auf jedem Tab; alle Titel weiß (keine Farbe ohne Bedeutung, Farbkonzept C – der Kopf-Ring reihum ist hier weg).

```
┌──────────────────────────────────────┐
│ Lernen                            ⚙  │
├──────────────────────────────────────┤
│ ┌ Ein Atemzug ─────────────────────┐ │  Karte: CardTitle
│ │ [ Körper | Lehre ]               │ │  SegmentedChoiceRow
│ │        (Figur 200 dp, atmet)     │ │  BreathFigure, Punkte antippbar
│ │ Tippe auf eine Stelle am Körper. │ │  HintText (nur Körper)
│ │ Zwerchfell                       │ │  CardTitle
│ │ Zwei Sätze Körper.               │ │  BodyText
│ │ Spüren mit: Zwerchfellatmung ›   │ │  AppTextButton + ForwardLinkText
│ └──────────────────────────────────┘ │
│ Yoga-Lehre                        ›  │  NavCard
│ ┌ Woher das Atmen kommt ───────────┐ │  Karte: Zeitstrahl
│ │ ● etwa 7.–6. Jh. v. Chr.        › │ │  Zeile = Fokus-Stopp, ≥ 48 dp
│ │   Upaniṣaden: …  · Quelle        │ │
│ └──────────────────────────────────┘ │
│ Begriffe                          ›  │  NavCard
│ Über Atemkraft                    ›  │  NavCard
└──────────────────────────────────────┘
```

- **Ein Atemzug:** `BreathFigure` in `Sizes.LearnFigureWidth` (200: die 48-dp-Tippflächen von Zwerchfell und Herz überlappen erst darunter), atmet im Takt der Resonanz-Atmung (`Motion.LearnBreath`, 5 s ein, 5 s aus; bei Animator-Skala 0 still). Sicht **Körper**: Nase, Lunge, Zwerchfell, Herz antippbar (Start: Zwerchfell, weißer Ring), darunter Name, zwei Sätze Physiologie in Laiensprache und „Spüren mit: <Übung> ›“ (Nasenatmung, Dirgha, Zwerchfellatmung, Resonanz-Atmung; `LearnContent.bodyTopics`). Sicht **Lehre**: dieselbe Silhouette ohne Phasenfarbe, Text „Ein Bild der Lehre, keine Anatomie“ und „Mehr in der Yoga-Lehre ›“. Die Lehre-Sicht gibt es nur hier und auf der Detailseite, nie in der laufenden Übung.
- **Yoga-Lehre:** Kapitel zur Seite „Yoga-Lehre“ (unten).
- **Woher das Atmen kommt:** fünf Punkte (`LearnContent.history`), je Zeit, ein Satzteil, Quelle; die ganze Zeile führt weiter – zur Übung (Nadi Shodhana, Buteyko, Resonanz-Atmung) oder, ohne Übung, in die Yoga-Lehre. Zeiten und Quellen nur aus [recherche/2026-10-24-inhalte-geschichte.md](../recherche/2026-10-24-inhalte-geschichte.md) (G1 Upaniṣaden etwa 7.–6. Jh. v. Chr.; G2 Patañjali etwa 4.–5. Jh. n. Chr. nach Maas 2013; G3 Hatha Yoga Pradipika um 1450, Mallinson & Singleton 2017; W2 Buteyko 1950er, Cochrane 2020; W1 Vaschillo 2002, Lehrer & Gevirtz 2014). Neutrale Punkte, keine Phasenfarbe.
- **Begriffe** und am Ende **Über Atemkraft** (Gesundheitshinweis, Datenschutz, Lizenzen – W8).
- Die Programme stehen nicht mehr hier, sondern als „Gewohnheiten“ im Tab Atmen (Paket 3.0-C); `ProgramsRoute` bleibt.

## Yoga-Lehre (`YogaLehreScreen`)

Seitentyp Lesen (Entscheidung S8, 2026-11-26): die frühere Atemlehre und die frühere Seite Pranayama als eine Seite, jeder Text einmal. Oben `ScreenSubtitle` „Wie die Yoga-Tradition den Atem deutet und übt.“ (eine Zeile) und einmal das Kennzeichen „Das ist Lehre, keine Studienlage …“ (`HintText`). Darunter „Die vier Phasen“ (offen, klebt) und aufklappbare Abschnitte (Standard zu, kleben, solange sie offen sind): Die fünf *vāyus* · Die Grundregeln · Grundlagen (aus Pranayama) · Techniken (aus Pranayama, mit „Üben ›“) · Die Muster (mit Teaser; offen, wenn ein `focus` kommt) · Weitere Einflüsse · Quellen (beider Seiten zusammengeführt, `YogaLehre.textSources`/`studyRefs`, ohne Doppelte). Die Abschnitte sind die Bausteine der alten Seiten (`PhasesCard`, `VayusContent`, `RulesContent`, `TopicCard`, `TechniqueCard`, `LorePatternCard`, `InfluencesContent`), nichts nachgebaut. `focus` (Kennung einer Muster-Karte) kommt aus der Detailseite („… in der Yoga-Lehre ›“) und dem Muster-Editor; die Karte steht aufgeklappt oben, die Höhe der klebenden Köpfe ist abgezogen. Aus der Suche im Tab Atmen („Pranayama ›“) öffnet die Seite ohne Fokus.

**Die alten Einzelseiten** Atemlehre (`AtemlehreScreen`, mit dem vāyu-Bild `VayuFigure`) und Pranayama (`PranayamaScreen`) sind gelöscht (E18, Vorschlag 2026-12-05): Ihre Texte stehen als Kapitel der Yoga-Lehre im Atlas und bleiben in `:core:content`; die *vāyus* zeigt die Figur des Atlas ([v3-wissen.md](v3-wissen.md)).

## Programme & Gewohnheiten (`ProgramsScreen`)

Die nicht angeleiteten Übungen (`guided = false`, Chip „zum Nachlesen“) als `ExerciseCard`s ohne Metazeile; persönliche Markierung sichtbar.

## Begriffe (`GlossaryScreen`)

Seitentyp Lesen: ein Satz Einleitung (`ScreenSubtitle`), dann zwei Gruppen (Körper & Studien, Yoga-Lehre) als `CollapsibleSection`s mit klebendem Kopf. Jeder Begriff als `ExpanderCard`: Name als Titel, der erste Satz der Erklärung als Teaser, der Rest klappt auf (Begriffe mit nur einem Satz ohne Aufklapper). Der erste Satz endet an „. “ vor einem Großbuchstaben oder „„“, wenn davor mindestens zwei Zeichen eines Wortes stehen – Abkürzungen wie „z. B.“ bleiben im Satz (`splitFirstSentence`). Kapitel im Tab und Seite heißen gleich: „Begriffe“. Jeder Fachbegriff aus Übungen, Situationen und Lehre steht hier (TEXT-05; manuell R-TEXT).

## Über (`AboutScreen`)

Seitentyp Lesen: App-Name und Version · Kurzbeschreibung · der volle Gesundheitshinweis, **derselbe String wie auf der Willkommenskarte** (`welcome_health`), dazu der Haftungshinweis · Quellcode · Datenschutzerklärung · zuletzt die Lizenzen, zugeklappt. Erreichbar aus den Einstellungen und am Ende des Tabs Lernen – nach dem ✕ der Willkommenskarte bleibt der Hinweis so auffindbar (W8).

## „Aus der Yoga-Lehre“ auf der Detailseite

Eigener Abschnitt nur für Übungen yogischen Ursprungs und generierte Muster (`Exercise.lore`): Bei Übungen einer Technik der Seite „Pranayama“ ist es die Lehre dieser Technik (`Pranayama.lore`, eine Stelle je Technik); Studien und Sicherheit der Technik liest die Seite „Pranayama“ umgekehrt aus der Übung (`Pranayama.studiesOf`, `safetyOf`). Teaser ganz (ohne liveRegion), Detail, Quelle, Verweise „… in der Yoga-Lehre ›“ (Seite „Yoga-Lehre“ mit Fokus auf die Muster-Karte) in `secondary`, nie in der Familienfarbe. Generierte Muster werden nach den Summen eingeordnet (Aus > Ein *laṅghana*, < *bṛṃhaṇa*, = *samāna*).

## Schreibweisen (TEXT-14)

- Fachwörter der Lehre klein, kursiv, IAST, in den Daten zwischen Sternchen: *prāṇa*, *vāyu*, *laṅghana*; `sanskritText` setzt sie kursiv.
- Aufrecht als Eigenname: Übungen und Techniken (Nadi Shodhana, Ujjayi, Viloma, Kapalabhati), Personen, Schulen, Texttitel. Geht es um die Wortbedeutung, steht der Name als Wort (klein, kursiv).
- Eingedeutscht und normal gesetzt: Yoga, Ayurveda.
- Namen, die Nutzer selbst vergeben, stehen wörtlich (`marks = false`).

## Prüfung

`ScreenshotTest` (`15_lernen`, `18_yogalehre_offen` mit Fokus auf eine Musterkarte, `12_atemlehre_offen` samt vāyus, `16_pranayama_offen`, `17_programme`, `06_glossar`, `06_glossar_offen`, `07_ueber_lizenzen`), `TabMatrixTest` (`tab_lernen` als Referenzbild), `ContentRulesTest` (`lore-teaser`, `cross-references`), manuell R-TEXT (Auszeichnung vollständig, zuschreibend, jeder Fachbegriff im Glossar), R-A11Y.

## Ein Atemzug

Baustein `BreathFigure` (`ui/components/BreathFigure.kt`), Phase 3 (Eigentümer 2026-11-26: Grundlage Entwurf 1 vom 2026-10-25, Farbkonzept C, Lehre-Sicht nur auf Detailseite und im Tab Lernen, nie in der laufenden Übung). Eingebaut oben im Tab Lernen (oben) und auf der Detailseite („Was passiert“, Paket 3.0-A).

Ein schemenhafter Oberkörper von vorn: Kopf mit Nase, Hals mit Luftröhre, zwei Lungenflügel, Herz, Zwerchfell als Kuppel, unten waagerecht abgeschnitten. Gleiche Eingänge wie der Atemkreis (Füllstand 0…1, Phase, Nasenseite). Zwei Sichten nie übereinander: **Körper** (Lunge in Phasenfarbe) und **Lehre** (dieselbe Silhouette, Lunge neutral, *vāyu*-Richtungen als gestrichelte Pfeile in Lila, Kennzeichen „Lehre“ oben links, keine Phasenfarbe). Körperpunkte Nase, Lunge, Zwerchfell, Herz sind antippbar (48 dp, sinnvoll ab etwa 200 dp Breite), ein weißer Ring hebt einen Punkt hervor. Bei abgeschalteten Animationen ein ruhiger Mittelstand. Halten-Farbe `BreathHold` (Gold, nicht das Warn-Gelb).

Fünf Zeichenregeln (nur hier, nicht als STYLEGUIDE-Regeln):
1. Proportionen nach Kopfmaß: Kopf 1, Hals ½, Schultern 3 Köpfe breit, Schnitt 4 Köpfe unter dem Kinn.
2. Nur Fläche und ein Umriss in einer Strichstärke; keine Schatten, kein Gesicht außer der Nase (als flache Keilfläche – Striche lasen sich wie Zeiger).
3. Organe als ruhige Flächen ohne Binnenlinien; die Luftröhre ist eine Linie, die sich einmal teilt.
4. Farbe nur für den Atem: Lunge und Zwerchfell Cyan beim Einatmen, Gold beim Halten, Koralle beim Ausatmen; alles andere neutral.
5. Bewegung nur über den Füllstand: Die Lunge füllt sich von unten, das Zwerchfell senkt sich mit, die Flügel werden einen Hauch breiter.
