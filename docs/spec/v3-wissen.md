# Spezifikation: Wissen und Atem-Atlas (v3, Scheibe 6)

Stand 2026-12-02, Neubau v3.0 Scheibe 6, Pakete P1 (Inhalte des Atlas, Bausteine) und P2 (Wissen, Körper mit Anatomie und
Energetik, Zonen-Blatt, „Am Körper“ auf der Tafel). Yoga-Lehre (P3) und Begriffe (P4) öffnen bis dahin die Seiten von 2.11 im
alten Look. Nur im Debug-Build hinter `BuildConfig.V3_UI`. Grundlage: Tafeln RN-7, RN-8, RN-8b, RN-9, RN-10, RN-3 („Am
Körper“), RN-48 (Link nach Wissen), RN-40 (quer); [inhalte-atlas](../konzept/inhalte-atlas.md) (Wortlaut und Quellen),
[navigation](../konzept/navigation.md) §2–§3 (Körper Ebene 2, Zonen-Blatt), adr-nachtrag §1–§4; Abdeckung Nr. 58, 68–70,
137–140, 150, N10, N11.

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Inhalte (rein) | `:core:content` `Atlas.kt` | drei Zonen (Titel, Kurzsatz, Spüren, Mechanik, Studienlage mit Stufe und Quelle, Übungen, Lehre mit Textstelle, Vorsicht nur im Bauch), Energetik (Hinweis, Kanäle, Abschnitte), Zeilen mit Sanskrit für die Seiten (`termsMeta`, `loreMoreMeta`, F3) |
| Seitenmodell (rein) | `:feature:wissen` `WissenContent.kt` | `WissenBack` (wie Zurück heißt), `koerperZone` (Zone mit aufgelösten Übungen, Pillen-Wort ohne Klammer), `koerperInitial` (Route → Zustand, unbekannt = Vorgabe) |
| ViewModel | `KoerperViewModel` | Zone, Schicht, Zonen-Blatt im `SavedStateHandle` (flüchtig, adr §4); `detail` öffnet das Blatt einmal |
| Seiten | `WissenScreen`, `KoerperScreen`, `ZoneSheet` | Seitentyp Lese-Kapitel bzw. Blatt |
| Figuren | `figure/BodyFigures.kt` | `ZoneFigure`, `DiaphragmPair`, `ChannelFigure`, `ChannelStroke`, `ChannelSign`: eine Silhouette aus den Tafel-Pfaden (viewBox 38 8 124 196), still, nur Fläche und Umriss |
| Schale | `AtemraumRoutes.kt` (`WissenRoute(back)`, `KoerperRoute(region, layer, detail, back)`), `WissenWege.kt` (`wissenActions`, `koerperActions`, `openReading`, `openFromReading`, `listFromWissen`) | Einstiege, Tiefe ≤ 2 |
| Tafel | `:feature:tafel` (`TafelSection.Body`, `BodySection`, `TafelActions.onBody`/`onKnowledge`, `TafelBack.KNOWLEDGE`) | „Am Körper“, Link im Blatt Studienlage |

Kein neuer gespeicherter Wert, keine Schema-Änderung, Berechtigung, Verbindung oder Bibliothek; SECURITY.md und PRIVACY.md
unverändert.

## Anatomie Wissen (RN-7)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Wissen“, Zurück „Zurück zu Mehr“ (bzw. Tafel, „Alle Übungen“ …) | `PageHeader`, `paneTitle`; aus Mehr öffnet Zurück Mehr wieder (NF6) |
| Wege hinein | Körper „Nase, Brust, Bauch“, Atemform, Anlass, A–Z | `BandRow`; die drei Übungs-Wege öffnen „Alle Übungen“ (Ebene 1) an Stelle von Wissen |
| Was die Lehre sagt | Marke „Lehre · nicht untersucht“; Yoga-Lehre, Energetik, Begriffe („*prāṇa*, *vāyu*, *bandha* und mehr“, kursiv aus `Atlas`) | nie Studienfarbe |
| Was Studien zeigen | drei Marken der Studienlage, „Wie sicher ist das Wissen?“ (Blatt Studienlage ohne Übung, `EvidenceLevelsSheet(null)`), „Der Körper beim Atmen“ (Körper, Brust & Zwerchfell, Zonen-Blatt offen) | Marke: Wort und Punkte, Farbe nie allein |

Kein „anhören“ und kein Satz „Jedes Kapitel kannst du dir auch vorlesen lassen.“ (N12 nicht gebaut, sonst toter Knopf).

## Anatomie Körper (RN-8, RN-8b, RN-10)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Körper“, Zurück nennt die Seite darunter | `paneTitle` „Körper“ in beiden Schichten |
| Schicht | `SegmentedChoice` „Anatomie \| Energetik ◇“ | je Teil `Role.Tab` mit Zustand; Energetik mit Raute, gewählt Lehre-Fläche |
| Anatomie: Figur | Silhouette, gewählte Zone mit Glut-Schein und kräftiger Linie (Luftröhre, Zwerchfell-Bogen, Bauchlinie); Zonen-Knöpfe rechts, ab Schrift 1,5 oder bei zu wenig Breite darunter | Knöpfe tonal (`ChoiceSelection.TONAL`, RN-8 `.kor-zone`; E-11 offen), Einzelwahl „Zone wählen“; Figur `Role.Image` „Figur mit drei Zonen. Gewählt: …“ mit Live-Region (eine Ansage je Wechsel) |
| Anatomie: Text | „Spüren“, „Setzt hier an“ (Pillen, Feueratmung mit Warnmarke „Feueratmung: intensiv“), Band „Was hier passiert ›“ mit dem Kurzsatz | „setzt hier an“, nie „wirkt hier“ |
| Energetik | Kasten „Lehre · nicht untersucht“ + „Ein Bild der Yoga-Lehre, kein Befund am Körper.“; Figur der Kanäle mit *iḍā* links (Mond, durchgezogen) und *piṅgalā* rechts (Sonne, gestrichelt), ab Schrift 1,5 untereinander; „*suṣumṇā* in der Mitte“, „wie im Spiegel gezeichnet“; Abschnitte *suṣumṇā*, „Kanäle, *nāḍīs*“, „Verschlüsse, *bandhas*“ mit Linie der Lehre und Quelle in `Text3`; „Üben: Nadi Shodhana ›“, „Mehr in der Yoga-Lehre ›“ | alles in `Lore`, nie Studienfarbe; jede Aussage mit Textstelle |
| Quer | links Kopf, Schicht und Figur, rechts der Text; beide Spalten scrollen | RN-40 |

## Zonen-Blatt „Was hier passiert“ (RN-9)

`AtemSheet` mit der Zone als Titel: bei Brust & Zwerchfell das Paar „aus · Kuppel hoch“ / „ein · flacher, tiefer“ (ein
Knoten mit Textalternative; passt ein Wort nicht unter seine Zeichnung, stehen beide als ganze Zeilen darunter), Mechanik,
Studienlage je Satz (Marke, Satz, Kurzquellen je Zeile), Vorsicht im Bauch (Warnzeile, Quelle), Lehre der Zone (Raute,
Text, Textstelle), „Setzt hier an“ (schließt erst das Blatt, dann die Tafel). Blatt statt Seite: Eine Seite wäre Ebene 3.

## Wege und Tiefe

| Von | Nach |
|---|---|
| Mehr › Wissen | Wissen (Ebene 1, `WissenBack.MORE`) |
| Wissen › Körper, Energetik, „Der Körper beim Atmen“ | Körper (Ebene 2, Zurück zu Wissen) |
| Wissen › Atemform, Anlass, A–Z | „Alle Übungen“ an Stelle von Wissen (liegt die Liste schon im Stapel, ersetzt die neue sie; sonst Ebene 1, aus Mehr öffnet Zurück Mehr) |
| Wissen › Yoga-Lehre, Begriffe | bis P3/P4 die Seiten von 2.11 |
| Körper › Übung (Seite, Zonen-Blatt, „Üben: Nadi Shodhana“) | Tafel an Stelle des Körpers, Zurück nennt die Seite darunter (`TafelBack.KNOWLEDGE` …); liegt eine Tafel im Stapel, ersetzt die neue jene |
| Tafel › „Am Körper“, Blatt Studienlage › „Wie sicher ist das Wissen? ›“ | Körper bzw. Wissen: aus dem Raum obenauf, auf Ebene 2 an Stelle der Tafel |

`openReading`: Liegen schon zwei Seiten über dem Raum, tritt die Lese-Seite an die Stelle der obersten und Zurück nennt die
Seite darunter; ein Editor wird nie ersetzt (F-01). Blätter zählen nicht.

## Prüfung

`KoerperContentTest` (Zonen mit Inhalten und auflösbaren Übungen, Vorsicht nur im Bauch, Vorgaben aus der Route, Energetik
nur mit Textstelle); `ContentRulesTest` (Atlas-Texte gegen health-claims und Typografie, Verweise); `TafelContentTest`
(Abschnitt „body“ nach der Lehre); `RaumNavigationTest` (Mehr › Wissen › Zurück öffnet Mehr; Wissen › Körper › Bauch ›
Zonen-Blatt › Zwerchfellatmung: Tafel auf Ebene 2, Zurück zu Wissen; A–Z an Stelle von Wissen; Tafel aus dem Raum › Am
Körper › Zurück zur Tafel; „Alle Übungen“ › Tafel › Am Körper und › Studienlage › Wissen mit Tiefe ≤ 2). Szenen `v3_wissen`,
`v3_koerper`, `v3_koerper_nase`, `v3_koerper_bauch`, `v3_energetik`, `v3_wissen_minimiert`, `v3_koerper_minimiert` (bei
Schrift 2,0 auch 412 dp), `v3_koerper_figuren`, `v3_zonen_blatt`, `_nase`, `_bauch`, `v3_wissen_studienlage` (Fenster in
Gerätegröße, auch 412 dp: `wideSheetWissen`), `v3_wissen_quer`, `v3_koerper_quer`, `v3_energetik_quer`.

## Abweichungen und offene Fragen

- **F3 offen:** Atkinson Hyperlegible hat keine IAST-Zeichen mit Unterpunkt; *iḍā*, *piṅgalā*, *suṣumṇā*, *nāḍīs*, *prāṇa*
  zeigen dort die Systemschrift. Sanskrit steht deshalb nur in `:core:content`, nie in `strings.xml`.
- **Legende der Kanäle:** RN-10 zeichnet in der Figur *iḍā* durchgezogen (endet links) und *piṅgalā* gestrichelt, die
  Legende daneben umgekehrt. Gebaut nach der Figur, die Legende folgt ihr.
- **Keine Führungslinien** von den Zonen-Knöpfen zur Figur (RN-8 `.kor-linien`): Die Knöpfe stehen als Spalte neben bzw.
  unter der Figur; die Zone zeigt der Schein.
- **Schicht im Kopf:** Der Titel bleibt „Körper“ auch in der Energetik (RN-10 zeichnet „Energetik“), damit TalkBack beim
  Umschalten keine neue Seite ansagt.
- **Lehre der Zone** steht im Zonen-Blatt (RN-9 zeichnet keine); sie ist belegt im Atlas und war in 2.11 die Sicht „Lehre“.
- **„Spüren“ in Nase & Hals** und die Reihenfolge der Übungen folgen inhalte-atlas, nicht dem Text auf RN-8b.
- **Statische Figuren:** Die Figur „Ein Atemzug“ von 2.11 atmete; v3 zeigt Ein und Aus als Paar im Zonen-Blatt
  (Entscheidung „Atemfigur nur wo geatmet wird“). Die Figur ist nicht tippbar, die Zonen-Knöpfe tragen die Wahl.
- **„Alle Übungen“ aus Wissen ersetzt Wissen** (Ebene 1, navigation §3); Zurück führt dann zu Mehr statt zu Wissen (NF1,
  am Gerät ansehen).
- Offen aus inhalte-atlas §7: *suṣumṇā* behalten (gebaut), „gilt als kühlend/wärmend“ (IA-A2), Vorsicht im Bauch (gebaut),
  Sitali ohne Zone (IA-A6). E-11 (Wahl tonal) offen, gebaut tonal wie RN-8.
- `WissenViewModel` (adr-Tabelle) entfällt: Wissen hat keinen Zustand außer dem Blatt (Seitenzustand).
