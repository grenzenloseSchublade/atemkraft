# Atemkraft 3 – Inhalte des Atlas: Körper in drei Zonen

Stand: 2026-12-01 · Status: **Entwurf** (P3 „Inhalte“; Texte für RN-8 Körper, RN-9 Anatomie, RN-10 Energetik).

Grundlage: [vision.md](vision.md) Regel 5 („setzt hier an“, nie „wirkt hier“; Energetik immer als Lehre), DECISIONS.md
2026-11-30 (Körperfigur, zuerst drei Zonen), Studien aus `app/src/main/java/app/atemkraft/data/Refs.kt`, Stufen nach
`domain/Taxonomy.kt` (`EvidenceLevel`), Übungen und ihre Stufen aus `data/BuiltInExercises.kt`, heutige Körpertexte aus
`data/LearnContent.kt` (`bodyTopics`) und Lehre aus `data/Pranayama.kt`. Jeder Text ist gegen `config/health-claims.txt`
geprüft (Abschnitt 6).

Aufbau je Zone (wie RN-8/RN-9/RN-10): **Kurzsatz** (ganzer Satz ≤ 95 Zeichen) · **Spüren** · **Was hier passiert**
(Anatomie) · **Studienlage** (Stufe + Quelle) · **Setzt hier an** (Übungen) · **Lehre** (Energetik, Zeichen „◇ Lehre ·
nicht untersucht“, Textstelle).

Stufen: **gut belegt** (Meta-Analyse oder mehrere unabhängige RCTs) · **in Studien geprüft** (mindestens ein RCT oder
mehrere kleine Studien) · **kaum untersucht** (Mechanismus plausibel, wenig direkte Studien).

## 1. Nase & Hals

| Feld | Text |
|---|---|
| Kurzsatz | Hier beginnt der Atem: Die Nase wärmt und filtert die Luft, die Kehle kann sie bremsen. |
| Spüren | Atme ein paar Mal durch die Nase. Spür, wie die Luft beim Einatmen kühl ist und beim Ausatmen wärmer. |
| Was hier passiert | Die Nase wärmt, befeuchtet und filtert die Luft. Durch die Nase fließt der Atem langsamer als durch den Mund. Beim Summen schwingt die Luft in Nase und Nebenhöhlen. Wird die Kehle ein wenig enger, entsteht ein leises Rauschen, und der Atem wird langsamer. |
| Studienlage 1 | **kaum untersucht** · Bei sechs von acht Gesunden lag ein durch die Haut gemessener Sauerstoffwert bei Nasenatmung etwa 10 % höher. – Lundberg 1996 (`Refs.nasalNo1996`) |
| Studienlage 2 | **in Studien geprüft** · Summen erhöht in der Nase einen Botenstoff, das Stickstoffmonoxid, etwa um das Fünfzehnfache. – Weitzberg 2002 (`Refs.weitzberg2002`); nach langsamem Summen sanken Puls und Blutdruck leicht. – Pramanik 2010 (`Refs.pramanik2010`) |
| Studienlage 3 | **in Studien geprüft** · Langsames Atmen machte einen Reflex des Blutdrucks bei 17 Yoga-Anfängern empfindlicher; das Rauschen der Kehle verstärkte das nicht. – Mason 2013 (`Refs.mason2013`) |
| Setzt hier an | Nasenatmung · Summende Biene (Bhramari) · Ujjayi · Wechselatmung (Nadi Shodhana) |
| Lehre ◇ | Nach der Yoga-Lehre beginnen an den Nasenlöchern zwei Kanäle, die *nāḍīs*: *iḍā* links, *piṅgalā* rechts. Die Hatha Yoga Pradipika nennt das linke Nasenloch Mond (*candra*), das rechte Sonne (*sūrya*) und lässt bei der Wechselatmung zwischen beiden wechseln. Bei Ujjayi wird die Kehle hörbar eng. |
| Textstelle | Hatha Yoga Pradipika 2,7–2,10 (Wechselatmung, Mond/Sonne); 2,51–2,53 (Ujjayi); 3,110 (*iḍā* = Gaṅgā, *piṅgalā* = Yamunā; Zählung des Sanskrit bei Pancham Sinh 1914) |

## 2. Brust & Zwerchfell

| Feld | Text |
|---|---|
| Kurzsatz | Das Zwerchfell ist der große Atemmuskel; die Lunge folgt ihm und den Rippen. |
| Spüren | Leg die Hände seitlich an die unteren Rippen. Beim Einatmen weiten sie sich ein wenig. |
| Was hier passiert | Das Zwerchfell ist eine Muskelkuppel unter der Lunge. Beim Einatmen wird es flacher und sinkt, die Rippen heben sich etwas, und die Lunge folgt; eigene Muskeln hat sie nicht. Beim Ausatmen steigt die Kuppel wieder. Das Herz schlägt beim Einatmen etwas schneller, beim Ausatmen etwas langsamer. |
| Studienlage 1 | **gut belegt** · Langsames Atmen, etwa sechs Atemzüge pro Minute, macht diesen Wechsel des Herzschlags größer; man misst ihn als Herzratenvariabilität. – Laborde 2022, Übersicht über 223 Studien (`Refs.laborde2022`); Lehrer 2014 (`Refs.lehrer2014`) |
| Studienlage 2 | **in Studien geprüft** · Ob ein längeres Ausatmen mehr bringt als ein gleich langes, ist offen: Manche Studien fanden es, andere nicht. – Bae 2021 (`Refs.bae2021`), Van Diest 2014 (`Refs.vanDiest2014`) dafür; Meehan 2024 (`Refs.meehan2024`), Birdee 2023 (`Refs.birdee2023`) ohne Unterschied |
| Setzt hier an | Resonanz-Atmung · Zwerchfellatmung · Dirgha · Viloma I und II |
| Lehre ◇ | Die Lehre sieht im Atem *prāṇa*, das in fünf Strömungen fließt, den *vāyus*. Die Praśna-Upaniṣad nennt das Herz als Ort, von dem 101 Kanäle ausgehen. Ein Bild der Lehre, keine Anatomie. |
| Textstelle | Praśna-Upaniṣad 3,6 (Herz, 101 *nāḍīs*); 3,5 (Orte der Strömungen) – Wortlaut 3,5 vor dem Bau gegen eine Ausgabe prüfen |

## 3. Bauch

| Feld | Text |
|---|---|
| Kurzsatz | Der Bauch hebt sich beim Einatmen, weil das Zwerchfell nach unten Platz braucht. |
| Spüren | Leg eine Hand auf den Bauch. Lass ihn beim Einatmen weich werden und sich heben, ohne zu drücken. |
| Was hier passiert | In den Bauch kommt keine Luft. Er hebt sich, weil das sinkende Zwerchfell die Organe etwas nach unten und vorn schiebt. Beim ruhigen Ausatmen geht er von selbst zurück; nur kräftiges Ausatmen braucht die Bauchmuskeln. |
| Studienlage 1 | **in Studien geprüft** · In einer Studie mit 40 Gesunden über acht Wochen berichteten die Übenden weniger schlechte Stimmung; ihr Stresshormon Cortisol lag niedriger. – Ma 2017 (`Refs.ma2017`) |
| Studienlage 2 | **kaum untersucht** · Zur Bauchatmung allein gibt es nur wenige, kleine Studien; die meisten prüfen langsames Atmen insgesamt. – Zaccaro 2018, Übersicht über 15 Studien (`Refs.zaccaro2018`) |
| Vorsicht | Kräftiges, schnelles Ausatmen über lange Zeit kann die Lunge belasten; ein Fallbericht beschreibt eine zusammengefallene Lunge (Pneumothorax). – Johnson 2004 (`Refs.kapalabhatiCase2004`). Nur bei Feueratmung, im Stil von `.rn-vorsicht`. |
| Setzt hier an | Zwerchfellatmung · Dirgha (Bauch zuerst) · Feueratmung (mit Vorsicht) |
| Lehre ◇ | Die Lehre kennt am Bauch zwei Verschlüsse, die *bandhas*: Bauch nach innen und oben (*uḍḍīyāna*), Beckenboden (*mūla*). Sie sollen *prāṇa* in den mittleren Kanal lenken. Die App übt Bandhas bewusst nicht. |
| Textstelle | Hatha Yoga Pradipika 2,46; 3,55–3,60 (*uḍḍīyāna*); 3,61–3,65 (*mūla*) |

## 4. *suṣumṇā* – Recherche und Empfehlung

| Frage | Ergebnis |
|---|---|
| Belastbare Textstelle? | **Ja, Hatha Yoga Pradipika.** 2,4 und 2,6: Der Atem geht nicht durch den mittleren Kanal (*suṣumṇā*), solange die *nāḍīs* unrein sind; darum *prāṇāyāma*. 2,41–2,42: Sind die Kanäle durch geregeltes Atmen rein, tritt der Atem in die *suṣumṇā* ein; bewegt er sich in der Mitte, wird der Geist ruhig. 3,4: *suṣumṇā*, *śūnya padavī*, *brahmarandhra*, *madhya mārga* u. a. sind Namen derselben Sache. |
| Zählung, Ausgabe | Pancham Sinh 1914 (gemeinfrei, sacred-texts, Spiegel neonvagabond.xyz `hin/hyp/hyp04.htm`, `hyp05.htm`), Sanskrit und Englisch, geprüft 2026-12-01. Andere Ausgaben (Mallinson/Singleton, Muktibodhananda) können um einen Vers abweichen. |
| Upaniṣaden | Kaṭha 6,16 und Chāndogya 8,6,6 nennen einen von 101 Kanälen, der zum Scheitel führt – **ohne den Namen *suṣumṇā***. Der Name wird der Maitrāyaṇīya-Upaniṣad 6,21 zugeschrieben; Wortlaut und Zählung konnte ich nicht an einer Ausgabe prüfen (sacred-texts 403). Erst späte Yoga-Upaniṣaden (u. a. Śāṇḍilya, Darśana, Yogaśikhā) beschreiben sie ausführlich (Sekundärquelle wisdomlib, „Yoga Upanishads – Study“, Teil 4.3). |
| Empfehlung | **Behalten**, mit der Quelle Hatha Yoga Pradipika 2,41–2,42 und 3,4. Keine Upaniṣad als Quelle für *suṣumṇā* nennen, bis Maitrāyaṇīya 6,21 an einer Ausgabe geprüft ist. |
| Text für RN-10 | *suṣumṇā* · in der Mitte. „Nach der Hatha Yoga Pradipika tritt der Atem in den mittleren Kanal, wenn die anderen frei sind; dann wird der Geist ruhig.“ Textstelle: Hatha Yoga Pradipika 2,41–2,42; 3,4. |

## 5. Abweichungen zu den Tafeln und zum Ist

| ID | Ort | Befund | Vorschlag |
|---|---|---|---|
| IA-A1 | RN-10, Quellenzeile „Hatha Yoga Pradipika 2,7–2,10 · Praśna-Upaniṣad 3“ | Belegt Wechselatmung und Kanäle allgemein, nicht *suṣumṇā* | Für *suṣumṇā* HYP 2,41–2,42; 3,4 ergänzen |
| IA-A2 | RN-10 „Mond, gilt als kühlend“ / „Sonne, gilt als wärmend“; ebenso `Pranayama.kt` (Nadi Shodhana) | HYP 2,7–2,10 nennt nur Mond = links, Sonne = rechts; „kühlend/wärmend“ steht dort nicht. Telles 2020 (`Refs.telles2020`) fand bei „kühlenden“ Übungen sogar leicht höhere Temperatur | „kühlend/wärmend“ streichen oder als spätere Lehre mit eigener Quelle (z. B. Iyengar, *Light on Prāṇāyāma*) kennzeichnen – offen |
| IA-A3 | RN-9 „in Studien geprüft · Ma 2017“ und „Zur Bauchatmung selbst … wenige, kleine Studien“ in Brust & Zwerchfell | Ma 2017 und der Satz gehören zur Zone Bauch | in Zone Bauch verschieben (Abschnitt 3) |
| IA-A4 | RN-8 „Setzt hier an: Zwerchfellatmung, Resonanz-Atmung, Dirgha“ | Viloma fehlt (Atem in Stufen, Brustraum) | Viloma I und II ergänzen |
| IA-A5 | `LearnContent.bodyTopics` (Nase, Lunge, Zwerchfell, Herz) | vier Punkte heute, drei Zonen künftig | Lunge und Herz gehen in „Brust & Zwerchfell“ auf; Texte übernommen |
| IA-A6 | Sitali (Einatmen über die Zunge) | passt in keine Zone sauber (Mund) | offen: zu „Nase & Hals“ oder ohne Zone |

## 6. Prüfung gegen `config/health-claims.txt`

Alle Texte der Abschnitte 1–4 mit den 24 Mustern der Datei abgeglichen (Skript, 2026-12-01) (regulärer Ausdruck, ohne Groß-/Kleinschreibung,
an Wortgrenzen): **kein Treffer**. Bewusst vermieden: „wirkt“, „senkt“ ohne Studie, „gegen …“, „hilft bei“. „Setzt hier
an“ statt „wirkt hier“ (vision Regel 5). Studiensätze nennen, was gemessen wurde, nicht was es für die Gesundheit
bedeutet (Leitplanke 8).

## 7. Offene Fragen an den Eigentümer

1. *suṣumṇā* mit HYP-Quelle behalten (Empfehlung) oder streichen, weil Kanäle ohnehin Lehre sind?
2. „kühlend/wärmend“ für *iḍā*/*piṅgalā* streichen (IA-A2)?
3. Vorsicht-Zeile zur Feueratmung in der Zone Bauch zeigen oder nur auf der Tafel der Übung?
4. Sitali einer Zone zuordnen (IA-A6)?
