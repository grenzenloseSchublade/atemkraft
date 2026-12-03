# Spezifikation: Wissen und Atem-Atlas (v3, Scheibe 6)

Stand 2026-12-02, Neubau v3.0 Scheibe 6 (abgeschlossen), Pakete P1 (Inhalte des Atlas, Bausteine), P2 (Wissen, Körper mit
Anatomie und Energetik, Zonen-Blatt, „Am Körper“ auf der Tafel), P3 (Yoga-Lehre) und P4 (Begriffe, „Alle Begriffe ›“ aus dem
Begriff-Blatt der Tafel). Keine Route öffnet mehr die Yoga-Lehre oder die Begriffe von 2.11. Seit dem Umschalten (Phase 5) in Release und
Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Grundlage: Tafeln RN-7, RN-8, RN-8b, RN-9, RN-10, RN-37, RN-38, RN-56, RN-3 („Am Körper“, Begriffe),
RN-48 (Link nach Wissen), RN-40 (quer); [inhalte-atlas](../konzept/inhalte-atlas.md) (Wortlaut und Quellen),
[navigation](../konzept/navigation.md) §2–§3 (Körper Ebene 2, Zonen-Blatt), adr-nachtrag §1–§4; Abdeckung Nr. 58, 68–71,
137–150, N10, N11, 6 (als Kapitel).

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Inhalte (rein) | `:core:content` `Atlas.kt` | drei Zonen (Titel, Kurzsatz, Spüren, Mechanik, Studienlage mit Stufe und Quelle, Übungen, Lehre mit Textstelle, Vorsicht nur im Bauch), Energetik (Hinweis, Kanäle, Abschnitte), Zeilen mit Sanskrit für die Seiten (`termsMeta`, `loreMoreMeta`, F3) |
| Seitenmodell (rein) | `:feature:wissen` `WissenContent.kt` | `WissenBack` (wie Zurück heißt), `koerperZone` (Zone mit aufgelösten Übungen, Pillen-Wort ohne Klammer), `koerperInitial` (Route → Zustand, unbekannt = Vorgabe) |
| ViewModel | `KoerperViewModel` | Zone, Schicht, Zonen-Blatt im `SavedStateHandle` (flüchtig, adr §4); `detail` öffnet das Blatt einmal |
| Seiten | `WissenScreen`, `KoerperScreen`, `ZoneSheet`, `LehreScreen` (mit `LehreParts.kt`, `LehreVayus.kt`, `LehreRows.kt`), `BegriffeScreen` | Seitentyp Lese-Kapitel bzw. Blatt |
| Seitenmodell Begriffe (rein) | `BegriffeContent.kt` | `BegriffeGroup` (zwei Gruppen aus `Glossary`, Zahlen der Sprungzeile), `begriffFocusOf` (ganzer Name → Begriff, unbekannt = keiner), `begriffWegeOf` (Übung und Schicht aus `TermLinks`) |
| Seitenmodell Lehre (rein) | `LehreContent.kt` | Sprung (`lehreFocusOf`: Abschnitt, Muster-Karte, unbekannt = von oben), Techniken zum Üben/Verstehen, Meta der Muster ohne „z. B.“, Verweise „Üben mit“ (Übung oder Muster des Tages), Wege des Zeitstrahls (Abschnitt, Üben, Lesen) |
| Figuren | `figure/BodyFigures.kt`, `figure/LoreFigures.kt` | `ZoneFigure`, `DiaphragmPair`, `ChannelFigure`, `ChannelStroke`, `ChannelSign`, `VayuFigure`: eine Silhouette aus den Tafel-Pfaden (viewBox 38 8 124 196), still, nur Fläche und Umriss; `PhaseCurve` (viewBox 350 × 78) |
| Schale | `AtemraumRoutes.kt` (`WissenRoute(back)`, `KoerperRoute(region, layer, detail, back)`, `LehreRoute(focus, back)`, `BegriffeRoute(focus, back)`), `WissenWege.kt` (`wissenActions`, `koerperActions`, `lehreActions`, `begriffeActions`, `openReading`, `openFromReading`, `listFromWissen`, `openFromLore`, `openEditorFromLore`), `PlatePeekLayer.kt` (Kurz-Tafel über einer Lese-Seite, `openFullPlate`) | Einstiege, Tiefe ≤ 2 |
| Tafel | `:feature:tafel` (`TafelSection.Body`, `BodySection`, `TafelActions.onBody`/`onKnowledge`, `TafelActions.onGlossary(term)`, `TafelBack.KNOWLEDGE`) | „Am Körper“, Link im Blatt Studienlage, „Alle Begriffe ›“ mit dem Begriff des Blatts |

Kein neuer gespeicherter Wert, keine Schema-Änderung, Berechtigung, Verbindung oder Bibliothek; SECURITY.md und PRIVACY.md
unverändert.

## Anatomie Wissen (RN-7)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Wissen“, Zurück „Zurück zu Mehr“ (bzw. Tafel, „Alle Übungen“ …) | `PageHeader`, `paneTitle`; aus Mehr öffnet Zurück Mehr wieder (NF6) |
| Wege hinein | Körper „Nase, Brust, Bauch“ | `BandRow`. Atemform, Anlass und A–Z sind entfallen (UX-Prüfung 2026-12-02, Befund 15 Teil Wissen: verkleidete Sprünge in dieselbe Liste); am Ende der Seite steht dafür der Verweis „Alle Übungen ›“ (`TextLink`), er öffnet „Alle Übungen“ (Ebene 1) an Stelle von Wissen |
| Was die Lehre sagt | Marke „Lehre · nicht untersucht“; Yoga-Lehre, Energetik, Begriffe („*prāṇa*, *vāyu*, *bandha* und mehr“, kursiv aus `Atlas`) | nie Studienfarbe |
| Was Studien zeigen | drei Marken der Studienlage, „Wie sicher ist das Wissen?“ (Blatt Studienlage ohne Übung, `EvidenceLevelsSheet(null)`), „Der Körper beim Atmen“ (Körper, Brust & Zwerchfell, Zonen-Blatt offen) | Marke: Wort und Punkte, Farbe nie allein |

Kein „anhören“ und kein Satz „Jedes Kapitel kannst du dir auch vorlesen lassen.“ (N12 nicht gebaut, sonst toter Knopf).

## Anatomie Körper (RN-8, RN-8b, RN-10)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Körper“, Zurück nennt die Seite darunter | `paneTitle` „Körper“ in beiden Schichten |
| Schicht | `SegmentedChoice` „Anatomie \| Energetik ◇“ | je Teil `Role.Tab` mit Zustand; gewählt mit Rand (Glut, bei Energetik `Lore`; FARBE-05 ≥ 3:1), Energetik mit Raute und Lehre-Fläche |
| Anatomie: Figur | Silhouette, gewählte Zone mit Glut-Schein und kräftiger Linie (Luftröhre, Zwerchfell-Bogen, Bauchlinie); Zonen-Knöpfe rechts, ab Schrift 1,5 oder bei zu wenig Breite darunter | Knöpfe als Wahl wie überall: gewählt Fläche `Surface2` mit Glut-Rand (`ChoicePill`, RN-8 `.kor-zone`; E-11 entschieden 2026-12-02), Einzelwahl „Zone wählen“; Figur `Role.Image` „Figur mit drei Zonen. Gewählt: …“ mit Live-Region (eine Ansage je Wechsel) |
| Anatomie: Text | „Spüren“, „Setzt hier an“ (Verweis-Zeilen `LinkRows`, nie Pillen, E-11; Feueratmung mit Warnmarke „Feueratmung: intensiv“), Band „Was hier passiert ›“ mit dem Kurzsatz | „setzt hier an“, nie „wirkt hier“ |
| Energetik | Kasten „Lehre · nicht untersucht“ + „Ein Bild der Yoga-Lehre, kein Befund am Körper.“; Figur der Kanäle mit *iḍā* links (Mond, durchgezogen) und *piṅgalā* rechts (Sonne, gestrichelt), ab Schrift 1,5 untereinander; „*suṣumṇā* in der Mitte“, „wie im Spiegel gezeichnet“; Abschnitte *suṣumṇā*, „Kanäle, *nāḍīs*“, „Verschlüsse, *bandhas*“ mit Linie der Lehre und Quelle in `Text3`; „Üben: Nadi Shodhana ›“, „Mehr in der Yoga-Lehre ›“ | Lehre in `Lore` (Figur, Marke, Linie), Köpfe weiß (FARBE-07), nie Studienfarbe; jede Aussage mit Textstelle |
| Quer | links Kopf, Schicht und Figur, rechts der Text; beide Spalten scrollen | RN-40 |

## Zonen-Blatt „Was hier passiert“ (RN-9)

`AtemSheet` mit der Zone als Titel: bei Brust & Zwerchfell das Paar „aus · Kuppel hoch“ / „ein · flacher, tiefer“ (ein
Knoten mit Textalternative; passt ein Wort nicht unter seine Zeichnung, stehen beide als ganze Zeilen darunter), Mechanik,
Studienlage je Satz (Marke, Satz, Kurzquellen je Zeile), Vorsicht im Bauch (Warnzeile, Quelle), Lehre der Zone (Raute,
Text, Textstelle), „Setzt hier an“ (schließt erst das Blatt, dann die Tafel). Blatt statt Seite: Eine Seite wäre Ebene 3.

## Anatomie Yoga-Lehre (RN-38)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Yoga-Lehre“, Zurück nennt die Seite darunter | `paneTitle` |
| Einleitung | `YogaLehre.intro`; „Wo die Raute steht, ist es Lehre · nicht untersucht; was Studien sagen, steht getrennt darunter.“ (Marke in `Lore`) | – |
| Inhalt | neun Sprünge (≥ 48 dp, Linie oben), Raute bei Lehre, leer bei Grundlagen und Quellen, Kreis beim Zeitstrahl (volle Breite); zwei Spalten, ab Schrift 1,5 oder zu schmal eine | Knopf „…, Lehre“; der Sprung scrollt den Abschnitt nach oben und setzt den Fokus auf seinen Kopf (`FocusMove`) |
| Vier Phasen | `PhaseCurve` in `Lore` (Ziffern ohne Schriftskalierung, dekorativ), vier Phasen mit Ziffer, Sanskrit in `Lore`, Bedeutung; zwei Spalten, ab 1,5 eine | Linie der Lehre je Phase |
| Fünf *vāyus* | Satz der Lehre; `VayuFigure` einfarbig `Lore` (Silhouette `Still`, Aura gestrichelt, Orte als Flächen, gewählter mit Rand bzw. Aura dicht, Pfeile der Richtung); fünf Wahlknöpfe (Name kursiv `Lore`, Richtung), links *udāna*, *prāṇa*, *samāna*, rechts *vyāna*, *apāna* auf Höhe ihres Orts; ab Schrift 1,5 oder wenn die Figur kleiner als drei Viertel würde, unter der Figur in derselben Reihenfolge (*udāna*, *prāṇa*, *samāna*, *vyāna*, *apāna*); ungewählt mit Rand `Edge`; Kasten mit Ort und Satz; Textstelle | Einzelwahl (`selectableGroup`, `Role.RadioButton`), Vorgabe *prāṇa*; Figur `Role.Image` mit Textalternative; der Kasten ist die eine Live-Region |
| Grundregeln | je Regel graue `RhythmLine` (ab 1,5 ohne) und Satz mit fettem Kern; *samāna*; Prüfstein als Abschnitt der Lehre | Reihenfolge der Inhalte |
| Grundlagen | sieben aufklappbare Zeilen mit Satz; Raute, wo eine Textstelle ist; aufgeklappt die Absätze (Lehre mit Linie und Textstelle); Sicherheit vollständig, ohne Link auf RN-17 | Zeile `Role.Button` mit Zustand |
| Techniken | sieben Zeilen (Name, Sanskrit · Klammerwort, Feueratmung mit Warnmarke) mit „Üben ›“ (Viloma „I ›“ und „II ›“, ohne Rand: Verweise nie als Pille, E-11) zur Tafel; aufgeklappt Lehre mit Textstelle, Aussprache, „Anleitung, Studienlage und Sicherheit stehen auf der Tafel.“; „Zum Verstehen, ohne Übung“ (Überschrift) mit drei Zeilen: Lehre, So geht’s, Kasten Studien, Sicherheit; Band „Kanäle und Verschlüsse am Körper ›“ (Energetik) | ab 1,5 steht „Üben ›“ unter der Zeile |
| Die Muster | elf Zeilen mit grauer `RhythmLine`, Name, „*linkName* · Takt“, Warnmarke bei intensiven; aufgeklappt Lehre und „Typisch“ (Linie der Lehre), Herkunft, Warnung, Kasten Studien, „Üben mit“ (Verweis-Zeilen zur Kurz-Tafel, „Muster des Tages“ öffnet das Blatt über der Lehre), Satz zur App | `focus` öffnet die Karte einmal und steht oben |
| Weitere Einflüsse | Atemweg (mit Verweis-Zeilen der Übungen), Tageszeit, Typ als Abschnitt der Lehre; Zitat mit Textstelle | – |
| Quellen | klassische Texte als Aufzählung; Studien mit Kurzform, Zitat und Kennung (bricht nur an „/“ und „.“) | – |
| Woher das Atmen kommt | Legende (Raute Lehre, Kreis Forschung); fünf Punkte auf einer Linie: Zeit (TalkBack „…, Lehre“/„…, Forschung“), bei Forschung die Studienlage der Übung, was geschah, Quelle, Weg („*vāyus* ›“, „Phasen ›“ springen in die Seite, „Üben ›“, „Lesen ›“ für Buteyko) | ab 1,5 steht der Weg unter der Quelle |
| Ende | Band „Begriffe ›“ mit „*prāṇa*, *vāyu*, *bandha* und mehr“ | öffnet die Begriffe (`openReading`) |

## Anatomie Begriffe (RN-56, Inhalt wie RN-37)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Begriffe“, Zurück nennt die Seite darunter (Wissen, Tafel, „Alle Übungen“ …) | `PageHeader`, `paneTitle` |
| Einleitung | „Fachwörter aus den Übungen, kurz erklärt.“; Sprungzeile „Körper & Studien 19“, „Yoga-Lehre 12“ (Zahlen aus `Glossary`, Verweis-Zeilen `LinkRows`) | Knopf „Körper und Studien, 19 Begriffe“; der Sprung scrollt den Kopf der Gruppe nach oben und setzt den Fokus dorthin (`FocusMove`) |
| Gruppe | Kopf `titleLarge` mit Linie oben: „Körper & Studien“ mit „19 Begriffe“ (`Text3`) bzw. „Aus der Yoga-Lehre“ mit der Marke „Lehre · nicht untersucht“; bei wenig Breite steht das Zweite unter dem Titel | Überschrift; die Gruppe der Lehre mit Linie links in `Lore` (RN-56 `.bg-yoga`), nie Studienfarbe |
| Begriff | aufklappbare Zeile (`ExpandRow`): Name `titleSmall`, Sanskrit kursiv, bricht nur an seinen Punkten (eine Zeile endet nie mit „·“); aufgeklappt die Erklärung (`bodyLarge`, `Text2`), in der Lehre die Marke, wo `TermLinks` es nennt „Im Körper zeigen ›“ (Körper in der Schicht, Name „Im Körper zeigen: Energetik“) und „<Übung> üben ›“ (`TextLink`) | `Role.Button` mit Zustand aufgeklappt/zugeklappt; `focus` öffnet den Begriff einmal, holt ihn nach oben und setzt den Fokus auf seine Zeile |
| Ende | Band „Mehr in der Yoga-Lehre ›“ mit „Phasen, Techniken, Muster“, vorn die Raute (ab Schrift 1,5 ohne) | öffnet die Yoga-Lehre (`openReading`) |

## Wege und Tiefe

| Von | Nach |
|---|---|
| Mehr › Wissen | Wissen (Ebene 1, `WissenBack.MORE`) |
| Wissen › Körper, Energetik, „Der Körper beim Atmen“ | Körper (Ebene 2, Zurück zu Wissen) |
| Wissen › „Alle Übungen ›“ | „Alle Übungen“ an Stelle von Wissen (liegt die Liste schon im Stapel, ersetzt die neue sie; sonst Ebene 1, aus Mehr öffnet Zurück Mehr) |
| Wissen › Yoga-Lehre; Körper › „Mehr in der Yoga-Lehre ›“; Tafel › „Mehr in der Yoga-Lehre ›“; „Alle Übungen“ › „Mehr in der Yoga-Lehre ›“; Editor › „… in der Yoga-Lehre ›“ | Yoga-Lehre (`openReading`: aus einer Seite auf Ebene 2 an deren Stelle, über dem Editor obenauf) |
| Yoga-Lehre › Übung („Üben ›“, „Üben mit“, Zeitstrahl) | Kurz-Tafel als Blatt über der Lehre (N2, gebaut 2026-12-03, [v3-tafel.md](v3-tafel.md) § Kurz-Tafel); Zurück schließt es, Lesestelle und Scrollstand bleiben. „Ganze Tafel ›“: Tafel an Stelle der Lehre (`openFromReading`); liegt eine Tafel im Stapel, ersetzt die neue jene |
| Yoga-Lehre › „Muster des Tages“ | Blatt über der Lehre (`DailyFrom.LORE`), Schließen bleibt dort; „Unter der Form ›“ öffnet die Tafel an Stelle der Lehre, „Selbst anpassen“ den Editor an Stelle der Lehre (Zurück nennt die Seite darunter, neu `EditorBack.KNOWLEDGE`) |
| Yoga-Lehre › „Kanäle und Verschlüsse am Körper ›“ | Körper in der Energetik an Stelle der Lehre |
| Wissen › Begriffe, Yoga-Lehre › „Begriffe ›“ | Begriffe (`openReading`: auf Ebene 2, aus der Lehre an deren Stelle) |
| Tafel › Begriff (Blatt) › „Alle Begriffe ›“ | Begriffe mit dem Begriff offen (`BegriffeRoute(focus = Name)`): aus dem Raum obenauf (Zurück zur Tafel), auf Ebene 2 an Stelle der Tafel |
| Begriffe › „<Übung> üben ›“ | Kurz-Tafel über den Begriffen; „Ganze Tafel ›“: Tafel an Stelle der Begriffe (`openFromReading`) |
| Begriffe › „Im Körper zeigen ›“, „Mehr in der Yoga-Lehre ›“ | Körper in der Schicht des Begriffs bzw. Yoga-Lehre an Stelle der Begriffe, wenn diese auf Ebene 2 liegen |
| Körper › Übung (Seite, Zonen-Blatt, „Üben: Nadi Shodhana“) | Kurz-Tafel über dem Körper (aus dem Zonen-Blatt erst nach dessen Schließen, keine Schicht auf einer Schicht); „Ganze Tafel ›“: Tafel an Stelle des Körpers, Zurück nennt die Seite darunter (`TafelBack.KNOWLEDGE` …); liegt eine Tafel im Stapel, ersetzt die neue jene |
| Tafel › „Am Körper“, Blatt Studienlage › „Wie sicher ist das Wissen? ›“ | Körper bzw. Wissen: aus dem Raum obenauf, auf Ebene 2 an Stelle der Tafel; liegt Wissen direkt unter der Tafel (Wissen › Körper/Lehre/Begriffe › Übung), führt „Wie sicher ist das Wissen? ›“ dorthin zurück (`openKnowledge`), kein zweites Wissen |

`openReading`: Liegen schon zwei Seiten über dem Raum, tritt die Lese-Seite an die Stelle der obersten und Zurück nennt die
Seite darunter; ein Editor wird nie ersetzt (F-01). Blätter zählen nicht. Zurück nennt immer die Seite, zu der es führt:
eine Tafel über dem Editor „Zurück zum Muster-Editor“ (`TafelBack.EDITOR`), ein Editor über dem Logbuch „Zurück zum
Logbuch“ (`EditorBack.LOG`), ein Editor über einer Tafel ohne bekannten Namen „Zurück zur Tafel“.

**Ausnahme über dem Editor (offene Eigentümer-Frage NF-Editor):** „… in der Yoga-Lehre ›“ im Editor legt die Lehre obenauf
(so seit Scheibe 5, damals der Übergang auf die alte Lehre). Liegt der Editor selbst auf Ebene 2 (Meins › Editor, Tafel ›
Editor), liegt die Lehre auf Ebene 3, und was aus ihr öffnet (Begriffe, Energetik, Tafel, darüber Wissen), tritt an ihre
Stelle – die Tiefe bleibt 3. navigation.md N2 zählt Vollbilder (der Editor ist ein Vollbild-Werkzeug) nicht, sagt aber auch
„öffnen keine weitere Seite“. Konservativ gebaut: Der Editor wird nie ersetzt (F-01), die Tiefe 3 ist begrenzt (nie 4) und
im `RaumNavigationTest` festgehalten. Zu entscheiden: Lehre über dem Editor als Blatt bzw. ohne eigene Route, oder die
Ausnahme so lassen. Räumt ein Weg den Editor ab (Wissen › „Alle Übungen ›“ über dem Editor), wartet ein ungespeicherter
Entwurf auf die Nachfrage „Muster speichern?“ wie nach „Zurück in den Raum“ (`listFromWissen`, F-01).

## Prüfung

`BegriffeContentTest` (31 Begriffe, 19 und 12, jeder Name ist ein Sprungziel, unbekannt = keiner offen; jeder Weg aus
`TermLinks` löst auf); `RaumNavigationTest` „Begriffe - …“ (Raum › Tafel Resonanz-Atmung › Begriff HRV › „Alle Begriffe ›“:
Begriffe auf Ebene 2 mit HRV offen und im Fokus, Zurück zur Tafel; Wissen › Begriffe › *iḍā* · *piṅgalā* › „Im Körper
zeigen ›“: Energetik an Stelle der Begriffe, Tiefe 2, Zurück zu Wissen). Szenen `v3_begriffe` (alles offen), `v3_begriffe_oben`
(Gerätehöhe, Mini-Leiste), `v3_begriffe_fokus` (Sprung zu HRV), `v3_begriffe_lehre` (ganz offen nach dem Sprung in die
Gruppe der Lehre, bis zum Ende), je bei Schrift 2,0 auch 412 dp, `v3_begriffe_quer`.

`LehreContentTest` (Reihenfolge der Abschnitte wie RN-38, Sprünge lösen auf, unbekannt von oben; sieben Techniken zum Üben,
drei zum Verstehen, Viloma „I“/„II“; Muster ohne „z. B.“ und ohne verlorene Verweise; je Regel eine Kurve; Zeitstrahl mit
Weg und Studienlage); `RaumNavigationTest` „Yoga-Lehre - …“ („Alle Übungen“ › Tafel Nadi Shodhana › „Mehr in der
Yoga-Lehre ›“: Lehre an Stelle der Tafel, Karte *samāna* offen; Übung daraus an Stelle der Lehre, Zurück zu Alle Übungen;
aus Wissen *apāna* wählen, „Inhalt“ › „Die Muster“ mit Fokus auf dem Kopf, „Muster des Tages“ als Blatt über der Lehre,
„Unter der Form ›“ an Stelle der Lehre, Zurück zu Wissen). Szenen `v3_lehre` (alles offen), `v3_lehre_oben` (Gerätehöhe,
Mini-Leiste), `v3_lehre_vayus` (*apāna*), `v3_lehre_fokus` (Sprung zur Karte *laṅghana*), je bei Schrift 2,0 auch 412 dp,
`v3_lehre_vayus_412` bei Schrift 1,0 (Knöpfe neben der Figur), `v3_lehre_quer`, `v3_lehre_quellen` und `v3_lehre_zeit`
(ganz offen nach dem Sprung zu Einflüsse bzw. Zeitstrahl: das Ende der Seite liegt im Bild, je bei 2,0 auch 412 dp); die Figuren der *vāyus* und die Kurve der
Phasen in `v3_koerper_figuren`. `KoerperContentTest` (Zonen mit Inhalten und auflösbaren Übungen, Vorsicht nur im Bauch, Vorgaben aus der Route, Energetik
nur mit Textstelle); `ContentRulesTest` (Atlas-Texte gegen health-claims und Typografie, Verweise); `TafelContentTest`
(Abschnitt „body“ nach der Lehre); `RaumNavigationTest` (Mehr › Wissen › Zurück öffnet Mehr; Wissen › Körper › Bauch ›
Zonen-Blatt › Zwerchfellatmung: Kurz-Tafel, „Ganze Tafel ›“ auf Ebene 2, Zurück zu Wissen, › Studienlage › „Wie sicher …“
zurück zu Wissen (Ebene 1); „Alle Übungen ›“ an Stelle von Wissen; „Kurz-Tafel – Lesestelle bleibt“: Wissen › Yoga-Lehre, weit
unten „… üben“ öffnet das Blatt, Schließen lässt Lehre und Scrollstand stehen, „Beginnen“ im Blatt beginnt genau diese Übung; Tafel aus dem Raum › Am Körper › Zurück zur Tafel; „Alle Übungen“ › Tafel › Am Körper
und › Studienlage › Wissen mit Tiefe ≤ 2; „Editor - …“: Meins › Editor mit Entwurf › Lehre (Tiefe 3, Ausnahme NF-Editor) ›
Begriffe an ihrer Stelle; Lehre › Übung › „Ganze Tafel ›“: Tafel „Zurück zum Muster-Editor“ › Studienlage › Wissen › „Alle Übungen ›“ fragt „Muster
speichern?“, Speichern legt den Entwurf an). Szenen `v3_wissen`, `v3_koerper`, `v3_koerper_nase`, `v3_koerper_bauch`,
`v3_energetik`, `v3_wissen_minimiert`, `v3_koerper_minimiert` (bei Schrift 2,0 auch 412 dp), bei Schrift 1,0 auch
`v3_koerper_384`, `_nase_384`, `_bauch_384`, `v3_energetik_384` und dieselben mit 412 (Zonen-Knöpfe neben der Figur), `v3_koerper_figuren`, `v3_zonen_blatt`, `_nase`, `_bauch`, `v3_wissen_studienlage` (Fenster in
Gerätegröße, auch 412 dp: `wideSheetWissen`), `v3_wissen_quer`, `v3_koerper_quer`, `v3_energetik_quer`.

## Abweichungen und offene Fragen

- **F3 offen:** Atkinson Hyperlegible hat keine IAST-Zeichen mit Unterpunkt (ṛ ṝ ḷ ṃ ḥ ṅ ṭ ḍ ṇ ṣ, alle vier Schnitte); *iḍā*,
  *piṅgalā*, *suṣumṇā*, *nāḍīs*, *prāṇa*, *bṛṃhaṇa*, *laṅghana*, *viṣama vṛtti* zeigen dort mitten im Wort die Systemschrift
  (Yoga-Lehre, Energetik, Begriffe). Sanskrit steht deshalb nur in `:core:content`, nie in `strings.xml`.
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
- **„Alle Übungen ›“ aus Wissen ersetzt Wissen** (Ebene 1, navigation §3); Zurück führt dann zu Mehr statt zu Wissen (am Gerät
  ansehen). Gezeichnet als Verweis am Ende, nicht mehr als Register.
- **Kurz-Tafel statt Seitenwechsel** (N2, NF1, gebaut 2026-12-03): Übungen aus Lehre, Körper und Begriffen öffnen ein Blatt; erst
  „Ganze Tafel ›“ ersetzt die Lese-Seite (konservativ, Frage an den Eigentümer: obenauf mit Tiefe 3 wäre die Alternative). Ein
  einzelner Begriff öffnet sich aus den Lese-Seiten nirgends als Seite (die Begriffe klappen in der Seite auf, die Lehre verweist
  nur auf alle Begriffe); das Begriff-Blatt der Tafel bleibt deshalb in `feature/tafel`.
- Offen aus inhalte-atlas §7: *suṣumṇā* behalten (gebaut), „gilt als kühlend/wärmend“ (IA-A2), Vorsicht im Bauch (gebaut),
  Sitali ohne Zone (IA-A6). E-11 (Wahl tonal) offen, gebaut tonal wie RN-8.
- `WissenViewModel` (adr-Tabelle) entfällt: Wissen hat keinen Zustand außer dem Blatt (Seitenzustand). Auch die Yoga-Lehre
  hat keins: Wahl der *vāyus* und offene Zeilen sind Seitenzustand (`rememberSaveable`).
- **Yoga-Lehre, Abweichungen von RN-38:**
  - Rhythmuskurven grau (`RhythmLine`, Entscheidung „Listen = graue Rhythmuskurve“) statt in `Lore`.
  - Die Grundregeln stehen in der Reihenfolge und im Wortlaut der Inhalte (erst *bṛṃhaṇa*, dann *laṅghana*, *samāna* als
    eigene Zeile), nicht im gekürzten Wortlaut der Tafel; die Phasen zeigen die ganze Bedeutung („Aufnehmen. In der Lehre
    *prāṇa*: …“); der Prüfstein steht als ein Satz.
  - Techniken: die Meta nimmt das Wort aus der Klammer des Namens („Siegesatem“, „dreiteilige Atmung“, „Atmen in Stufen“)
    statt RN-38 („Rauschen in der Kehle“, „Bauch, Flanken, Brust“, „in Stufen“); die Lehre ist der ganze Text der Technik
    (2.11), dazu die Aussprache. Viloma zeigt „I ›“ und „II ›“ (RN-38 „I · ein“, „II · aus“). Jede Zeile hat den Pfeil des
    Aufklappers.
  - „Zum Verstehen, ohne Übung“ als aufklappbare Zeilen mit Lehre, So geht’s, Studien und Sicherheit (2.11 vollständig)
    statt der gekürzten Absätze von RN-38.
  - Quellen der Studien mit Zitat und Kennung (wie die Tafel, 2.11) statt nur Kurzformen; „Üben mit“ auch am Atemweg der
    Einflüsse (2.11).
  - Kein Link „Hinweise bei intensiven Übungen ›“ (RN-17 ist der Dialog vor dem Beginnen, keine Seite).
  - Keine Führungslinien von den Knöpfen der *vāyus* zur Figur (wie beim Körper): Die Knöpfe stehen auf Höhe ihres Orts; bei
    360 dp und ab Schrift 1,5 stehen sie unter der Figur.
  - Ab Schrift 1,5 stehen „Üben ›“ bzw. „I ›“/„II ›“ direkt unter dem Namen der Technik, vor dem aufgeklappten Text.
- **F10, F11 offen:** Der Zeitstrahl steht als letzter Abschnitt der Yoga-Lehre (Vorschlag RN-38); Atemlehre und Pranayama
  sind Kapitel der Lehre, die alten Einzelseiten sind in der Vorschau v3 nicht verlinkt (Debug-Zugang über 2.11 bleibt).
- **F6/E-2 offen:** Die Figur der *vāyus* ist einfarbig `Lore` (2.11: fünf Farben); der gewählte steht kräftiger, die
  Richtung zeigt der Pfeil, der Name steht als Wort daneben.
- **Begriffe, Abweichungen von RN-37/RN-56:**
  - Zugeklappt steht nur der Name wie auf RN-56, in einer kompakten Zeile (mindestens 48 dp, Name mittig, RN-56 `.bg-z`);
    2.11 zeigte den ersten Satz als Teaser. Aufgeklappt steht die ganze
    Erklärung aus `Glossary` – auch bei HRV, das RN-56 kürzt („… Zeichen für Erholung.“), weil 2.11 denselben Text teilt.
  - Der Name ist immer fett (`titleSmall`, Zeile wie die Yoga-Lehre); RN-56 setzt ihn erst aufgeklappt fett (TYPO-01 v3:
    kein Wechsel des Gewichts). Die Zahl in der Sprungpille steht in `Text3`, ebenfalls ohne Wechsel des Gewichts.
  - Die Wege sind Text-Links mit „›“ („Im Körper zeigen ›“, „Resonanz-Atmung üben ›“), RN-56 zeichnet sie ohne.
  - Der Kopf der Gruppe klebt nicht oben (RN-37 Zustand „Oben“ `.bg-fest`); die Sprungzeile führt zu beiden Gruppen.
  - „Mehr in der Yoga-Lehre ›“ trägt vorn die Raute, der Titel bleibt weiß (Köpfe weiß), RN-56 färbt ihn `Lore`.
- **`PlaceholderTarget.KNOWLEDGE` bleibt** als Wegziel von „Mehr“ (wie `MINE`); die Schale führt es zu `WissenRoute`, es gibt
  keinen Platzhalter für Wissen mehr.
