# Spezifikation: Wissen und Atem-Atlas (v3, Scheibe 6)

Stand 2026-12-05 (Ruhe S4: ein Kopf, Zeilen ohne Satz, Raute hinter dem Namen, Fließtext 16; davor Lese-Pfad und Yoga-Lehre in Kapiteln, Eigentümer 2026-12-03), Neubau v3.0 Scheibe 6 (abgeschlossen), Pakete P1 (Inhalte des Atlas, Bausteine), P2 (Wissen, Körper mit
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
| Seiten | `WissenScreen`, `KoerperScreen`, `ZoneSheet`, `LehreScreen` (Inhalt) und `LehreKapitelScreen` (ein Kapitel; Abschnitte in `LehreParts.kt`, `LehreVayus.kt`, Kasten „Studien“ in `LehreRows.kt`; die Zeilen und Knöpfe `ExpandRow`, `GoButton`, `SanskritDotText` und die Wahl `LoreChoice` liegen seit A-24 im Katalog v3, `LoreRows.kt`), `LorePatternSheet` (Muster-Karte als Blatt über dem Editor, `LehreSheet.kt`), `BegriffeScreen` | Seitentyp Lese-Kapitel bzw. Blatt |
| Lesestellen | `LehreReading` (`LehreReading.kt`, `rememberLehreReading` in der Schale) | zuletzt geöffnetes Kapitel („Weiterlesen“), Scrollstand je Kapitel, offene Zeilen, Wahl der *vāyus*; nur im Zustand der Activity (übersteht Drehen und Neuerstellen, nicht das Beenden), kein gespeichertes Feld |
| Seitenmodell Begriffe (rein) | `BegriffeContent.kt` | `BegriffeGroup` (zwei Gruppen aus `Glossary`, Zahlen der Sprungzeile), `begriffFocusOf` (ganzer Name → Begriff, unbekannt = keiner), `begriffWegeOf` (Übung und Schicht aus `TermLinks`) |
| Seitenmodell Lehre (rein) | `LehreContent.kt`, `YogaLehre.chapterLines` | Kapitel (`lehreChapterOf`: Sprung → Kapitel, `lehreChapter`: unbekannt = das erste, `nextChapter`), je Kapitel ein Satz; Sprung (`lehreFocusOf`: Abschnitt, Muster-Karte, unbekannt = Inhalt), Techniken zum Üben/Verstehen, Meta der Muster ohne „z. B.“, Verweise „Üben mit“ (Übung oder Muster des Tages), Wege des Zeitstrahls (Abschnitt, Üben, Lesen) |
| Figuren | `figure/BodyFigures.kt`, `figure/LoreFigures.kt` | `ZoneFigure`, `DiaphragmPair`, `ChannelFigure`, `ChannelStroke`, `ChannelSign`, `VayuFigure`: eine Silhouette aus den Tafel-Pfaden (viewBox 38 8 124 196), still, nur Fläche und Umriss; `PhaseCurve` (viewBox 350 × 78) |
| Schale | `AtemraumRoutes.kt` (`WissenRoute(back)`, `KoerperRoute(region, layer, detail, back)`, `LehreRoute(back)`, `LehreKapitelRoute(chapter, focus)`, `BegriffeRoute(focus, back)`), `WissenWege.kt` (`wissenActions`, `koerperActions`, `lehreActions`, `begriffeActions`, `openReading`, `openLore`, `openChapter`, `openPlateOver`, `listFromWissen`, `openFromLore`, `openEditorFromLore`, `openKnowledge`), `PlatePeekLayer.kt` (Kurz-Tafel über einer Lese-Seite), Blatt der Lehre über dem Editor (`AtemraumApp`) | Einstiege, Lese-Pfad (navigation N2) |
| Tafel | `:feature:tafel` (`TafelSection.Body`, `BodySection`, `TafelActions.onBody`/`onKnowledge`, `TafelActions.onGlossary(term)`, `TafelBack.KNOWLEDGE`, `LORE`, `BODY`, `TERMS`) | „Am Körper“, Link im Blatt Studienlage, „Alle Begriffe ›“ mit dem Begriff des Blatts |

Kein neuer gespeicherter Wert, keine Schema-Änderung, Berechtigung, Verbindung oder Bibliothek; SECURITY.md und PRIVACY.md
unverändert. Die Lesestellen der Lehre (`LehreReading`) liegen nur im Zustand der Activity wie Scrollstände und offene Blätter.

## Anatomie Wissen (RN-7)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Wissen“, Zurück „Zurück zu Mehr“ (bzw. Tafel, „Alle Übungen“ …) | `PageHeader`, `paneTitle`; aus Mehr öffnet Zurück Mehr wieder (NF6) |
| Wege hinein | Körper „Nase, Brust, Bauch“ | `SectionHeader` und `ListRow` (Ruhe S4, 2026-12-05: Köpfe 32 dp über und 8 dp unter sich, Linien nur zwischen Zeilen). Atemform, Anlass und A–Z sind entfallen (UX-Prüfung 2026-12-02, Befund 15 Teil Wissen: verkleidete Sprünge in dieselbe Liste); am Ende der Seite steht dafür der Verweis „Alle Übungen ›“ (`TextLink`), er öffnet „Alle Übungen“ (Ebene 1) an Stelle von Wissen |
| Was die Lehre sagt | Kopf mit der Marke „Lehre · nicht untersucht“ (`SectionHeader.mark`, einmal für die Gruppe); Yoga-Lehre, Energetik, Begriffe („*prāṇa*, *vāyu*, *bandha* und mehr“, kursiv aus `Atlas`) | nie Studienfarbe |
| Was Studien zeigen | Legende der drei Stufen leise (Punkte in ihrer Farbe, Wort in `Text2` – leiser als die Wege), „Wie sicher ist das Wissen?“ (Blatt Studienlage ohne Übung, `EvidenceLevelsSheet(null)`), „Der Körper beim Atmen“ (Körper, Brust & Zwerchfell, Zonen-Blatt offen) | Legende: Wort und Punkte, Farbe nie allein |

Kein „anhören“ und kein Satz „Jedes Kapitel kannst du dir auch vorlesen lassen.“ (N12 nicht gebaut, sonst toter Knopf).

## Anatomie Körper (RN-8, RN-8b, RN-10)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Körper“, Zurück nennt die Seite darunter | `paneTitle` „Körper“ in beiden Schichten |
| Schicht | `SegmentedChoice` „Anatomie \| Energetik ◇“ | je Teil `Role.Tab` mit Zustand; gewählt mit Rand (Glut, bei Energetik `Lore`; FARBE-05 ≥ 3:1), Energetik mit Raute und Lehre-Fläche |
| Anatomie: Figur | Silhouette, gewählte Zone mit Glut-Schein und kräftiger Linie (Luftröhre, Zwerchfell-Bogen, Bauchlinie); Zonen-Knöpfe rechts (gemessen in der Schrift der Pillen, `labelMedium`: seit S4 auch auf 360 dp, die Figur wird bis auf drei Viertel kleiner), ab Schrift 1,5 oder bei zu wenig Breite darunter, die Figur dann in drei Vierteln ihrer Breite – so steht „Spüren“ im ersten Bild | Knöpfe als Wahl wie überall: gewählt Fläche `Surface2` mit Glut-Rand (`ChoicePill`, RN-8 `.kor-zone`; E-11 entschieden 2026-12-02), Einzelwahl „Zone wählen“; Figur `Role.Image` „Figur mit drei Zonen. Gewählt: …“ mit Live-Region (eine Ansage je Wechsel) |
| Anatomie: Text | „Spüren“, „Setzt hier an“ (Verweis-Zeilen `LinkRows`, nie Pillen, E-11; Feueratmung mit Warnmarke „Feueratmung: intensiv“), Zeile „Was hier passiert ›“ mit dem Kurzsatz | „setzt hier an“, nie „wirkt hier“ |
| Energetik | Marke „Lehre · nicht untersucht“ + „Ein Bild der Yoga-Lehre, kein Befund am Körper.“ (leise, ohne Rahmen seit S4: Rahmen nur für Auswahl und Eingabefelder); Figur der Kanäle mit *iḍā* links (Mond, durchgezogen) und *piṅgalā* rechts (Sonne, gestrichelt), ab Schrift 1,5 untereinander; „*suṣumṇā* in der Mitte“, „wie im Spiegel gezeichnet“; Abschnitte *suṣumṇā*, „Kanäle, *nāḍīs*“, „Verschlüsse, *bandhas*“ mit Linie der Lehre, Text 16 sp und Quelle in `Text3`; „Üben: Nadi Shodhana ›“, „Mehr in der Yoga-Lehre ›“ | Lehre in `Lore` (Figur, Marke, Linie), Köpfe weiß (FARBE-07), nie Studienfarbe; jede Aussage mit Textstelle |
| Quer | links Kopf, Schicht und Figur, rechts der Text; beide Spalten scrollen | RN-40 |

## Zonen-Blatt „Was hier passiert“ (RN-9)

`AtemSheet` mit der Zone als Titel: bei Brust & Zwerchfell das Paar „aus · Kuppel hoch“ / „ein · flacher, tiefer“ (ein
Knoten mit Textalternative; passt ein Wort nicht unter seine Zeichnung, stehen beide als ganze Zeilen darunter), Mechanik,
Studienlage je Satz (Marke, Satz, Kurzquellen je Zeile), Vorsicht im Bauch (Warnzeile, Quelle), Lehre der Zone (Raute,
Text, Textstelle), „Setzt hier an“ (schließt erst das Blatt, dann die Tafel). Blatt statt Seite: Eine Seite wäre Ebene 3.
Mechanik, Studienlage und „Setzt hier an“ sind Abschnittsköpfe (`SectionHeader`, seit S4 statt Versalien in 12 sp; „aus“/„ein“
`titleSmall`): vier Größen im Blatt (20/16/16 fett/14), innerhalb einer Gruppe 8 dp, zwischen Gruppen 32 dp.

## Anatomie Yoga-Lehre (RN-38, in Kapiteln seit 2026-12-04)

Eigentümer 2026-12-03: „Die Navigation in der Lehre ist sehr unübersichtlich, und Zurück (in Lehre Tiefe 4: Atem-Wege, vāyus
usw.) beendet direkt bei einem Zurück, und man findet die Stelle nie wieder.“ Gebaut (Vorgabe nach Empfehlung, DECISIONS
2026-12-04): Die lange Seite ist in Kapitel geteilt. Die Yoga-Lehre ist ihr **Inhalt**; jedes **Kapitel** (ein Abschnitt von
RN-38) ist eine eigene Seite darüber mit eigenem Eintrag im Stapel. Tiefe: Wissen › Yoga-Lehre (Inhalt) › Kapitel ›
Blatt (Kurz-Tafel, Muster des Tages) bzw. Tafel obenauf. Im Kapitel höchstens eine Ebene aufklappbarer Zeilen.

**Inhalt**

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Yoga-Lehre“, Zurück nennt die Seite darunter | `paneTitle` |
| Einleitung | `YogaLehre.intro`; „Wo die Raute steht, ist es Lehre · nicht untersucht; was Studien sagen, steht getrennt darunter.“ (Marke in `Lore`) | – |
| Weiterlesen | „Weiterlesen: <Kapitel> ›“ (`TextLink`), nur wenn in diesem Lauf der App schon ein Kapitel offen war | öffnet das Kapitel an seiner Lesestelle |
| Inhalt | Kopf „Inhalt“ (`SectionHeader`), dann neun Zeilen (`ListRow`, ≥ 64 dp, Linie nur zwischen Zeilen): Name `bodyLarge` Regular (Sanskrit kursiv), **dahinter** die Raute bei Lehre bzw. der Kreis beim Zeitstrahl (Lehre und Forschung), nichts bei Grundlagen und Quellen (`MarkedTitle`, `MarkAfter`: die linke Kante bleibt gerade). Kein Satz mehr in der Zeile (Ruhe S4, 2026-12-05: Titel und höchstens eine Meta-Zeile; der Satz `YogaLehre.chapterLines` steht als Einleitung im Kapitel selbst) | ein Stopp je Kapitel „Name, Lehre“ bzw. „Woher das Atmen kommt, Lehre und Forschung“ |
| Ende | Zeile „Begriffe ›“ mit „*prāṇa*, *vāyu*, *bandha* und mehr“ | öffnet die Begriffe obenauf (`openReading`) |

**Kapitel**

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Name des Kapitels (Laufschrift, Sanskrit kursiv), Zurück „Zurück zur Yoga-Lehre“ | `paneTitle` ohne Sternchen; Zurück führt immer zum Inhalt |
| Marke | bei Lehre „Lehre · nicht untersucht“ (`LoreMark`) | nie Studienfarbe |
| Abschnitt | wie unten, flach unter dem Kopf; der erste Satz ist der Satz des Kapitels | höchstens eine Aufklapp-Ebene |
| Ende | Kopf „Nächstes Kapitel“ (`SectionHeader`) und seine Zeile (wie im Inhalt); nach dem Zeitstrahl „Begriffe ›“ | „Nächstes Kapitel“ tritt an die Stelle dieses Kapitels |

Die Lesestelle bleibt (`LehreReading`): Scrollstand, offene Zeilen und die Wahl der *vāyus* stehen wieder da, auch wenn der
Eintrag im Stapel weg war (Zurück zum Inhalt und wieder hinein, „Nächstes Kapitel“, „Weiterlesen“ aus Wissen). Zurück schließt
keine Zeile (Zurück = Ebene). Ein Sprung aus Tafel oder Editor (`LehreKapitelRoute.focus`, eine Muster-Karte) öffnet die Karte
einmal, holt sie nach oben und setzt den Fokus auf ihren Kopf.

| Abschnitt | Inhalt | Regel |
|---|---|---|
| Vier Phasen | Satz (`YogaLehre.phasesTeaser`); `PhaseCurve` in `Lore` (Ziffern ohne Schriftskalierung, dekorativ), vier Phasen mit Ziffer, Sanskrit in `Lore`, Bedeutung; zwei Spalten, ab 1,5 eine | Linie der Lehre je Phase |
| Fünf *vāyus* | Satz der Lehre; `VayuFigure` einfarbig `Lore` (Silhouette `Still`, Aura gestrichelt, Orte als Flächen, gewählter mit Rand bzw. Aura dicht, Pfeile der Richtung); fünf Wahlknöpfe (Name kursiv `Lore`, Richtung), links *udāna*, *prāṇa*, *samāna*, rechts *vyāna*, *apāna* auf Höhe ihres Orts; ab Schrift 1,5 oder wenn die Figur kleiner als drei Viertel würde, unter der Figur in derselben Reihenfolge (*udāna*, *prāṇa*, *samāna*, *vyāna*, *apāna*); ungewählt mit Rand `Edge`; Kasten mit Ort und Satz; Textstelle | Einzelwahl (`selectableGroup`, `Role.RadioButton`), Vorgabe *prāṇa*, die Wahl bleibt in der Lesestelle; Figur `Role.Image` mit Textalternative; der Kasten ist die eine Live-Region |
| Grundregeln | Satz (`Atemlehre.rulesTeaser`); je Regel graue `RhythmLine` (ab 1,5 ohne) und Satz mit fettem Kern; *samāna*; Prüfstein als Abschnitt der Lehre | Reihenfolge der Inhalte |
| Grundlagen | sieben aufklappbare Zeilen mit Satz; Raute hinter dem Namen, wo eine Textstelle ist (S4: vorn ergab sie eine zackige Kante); aufgeklappt die Absätze (Lehre mit Linie und Textstelle); Sicherheit vollständig, ohne Link auf RN-17 | Zeile `Role.Button` mit Zustand |
| Techniken | sieben Zeilen (Name, Sanskrit · Klammerwort, Feueratmung mit Warnmarke) mit „Üben ›“ (Viloma „I ›“ und „II ›“, ohne Rand: Verweise nie als Pille, E-11) zur Kurz-Tafel; aufgeklappt Lehre mit Textstelle, Aussprache, „Anleitung, Studienlage und Sicherheit stehen auf der Tafel.“; „Zum Verstehen, ohne Übung“ (`SectionHeader`) mit drei Zeilen: Lehre, So geht’s, Kasten Studien, Sicherheit (Unterköpfe `titleSmall`); Zeile „Kanäle und Verschlüsse am Körper ›“ (Energetik) | ab 1,5 steht „Üben ›“ unter der Zeile |
| Die Muster | elf Zeilen mit grauer `RhythmLine`, Name, „*linkName* · Takt“, Warnmarke bei intensiven; aufgeklappt die Karte (`PatternCard`): Lehre und „Typisch“ (Linie der Lehre), Herkunft, Warnung, Kasten Studien, „Üben mit“ (Verweis-Zeilen zur Kurz-Tafel, „Muster des Tages“ öffnet das Blatt über dem Kapitel), Satz zur App | `focus` öffnet die Karte einmal und steht oben |
| Weitere Einflüsse | Atemweg (mit Verweis-Zeilen der Übungen), Tageszeit, Typ als Abschnitt der Lehre; Zitat mit Textstelle | – |
| Quellen | klassische Texte als Aufzählung; Studien mit Kurzform, Zitat und Kennung (bricht nur an „/“ und „.“) | – |
| Woher das Atmen kommt | Legende (Raute Lehre, Kreis Forschung); fünf Punkte auf einer Linie: Zeit (TalkBack „…, Lehre“/„…, Forschung“), bei Forschung die Studienlage der Übung, was geschah, Quelle, Weg („*vāyus* ›“, „Phasen ›“ öffnen das Kapitel an Stelle dieses, Name „Zum Kapitel …“; „Üben ›“, „Lesen ›“ für Buteyko) | ab 1,5 steht der Weg unter der Quelle |

**Muster-Karte als Blatt über dem Editor** (`LorePatternSheet`): Titel der Name des Musters, darunter Rhythmuskurve, Sanskrit
und Takt, die Marke der Lehre und dieselbe Karte wie im Kapitel „Die Muster“; der Kasten Studien ohne eigene Fläche (der Grund
des Blatts ist schon `Surface1`). „Üben mit“ nennt nur Übungen (erst schließt das Blatt, dann kommt die Kurz-Tafel über dem
Editor); das Muster des Tages fehlt dort, sein „Selbst anpassen“ öffnete einen zweiten Editor über dem Entwurf.

## Anatomie Begriffe (RN-56, Inhalt wie RN-37)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Begriffe“, Zurück nennt die Seite darunter (Wissen, Tafel, „Alle Übungen“ …) | `PageHeader`, `paneTitle` |
| Einleitung | „Fachwörter aus den Übungen, kurz erklärt.“; Sprungzeile „Körper & Studien 19“, „Yoga-Lehre 12“ (Zahlen aus `Glossary`, Verweis-Zeilen `LinkRows`) | Knopf „Körper und Studien, 19 Begriffe“; der Sprung scrollt den Kopf der Gruppe nach oben und setzt den Fokus dorthin (`FocusMove`) |
| Gruppe | der eine Abschnittskopf (`SectionHeader`, 16 sp fett, ohne Linie; bis S4 `titleLarge` mit Linie): „Körper & Studien“ mit „19 Begriffe“ (`Text3`) bzw. „Aus der Yoga-Lehre“ mit der Marke „Lehre · nicht untersucht“; bei wenig Breite steht das Zweite unter dem Titel | Überschrift; die Gruppe der Lehre mit Linie links in `Lore` (RN-56 `.bg-yoga`), nie Studienfarbe |
| Begriff | aufklappbare Zeile (`ExpandRow`, die erste unter dem Kopf ohne Linie): Name `bodyLarge` Regular (bis S4 `titleSmall` fett – 15 fette Zeilen waren eine Wand), Sanskrit kursiv, bricht nur an seinen Punkten (eine Zeile endet nie mit „·“); aufgeklappt die Erklärung (`bodyLarge`, `Text2`), in der Lehre die Marke, wo `TermLinks` es nennt „Im Körper zeigen ›“ (Körper in der Schicht, Name „Im Körper zeigen: Energetik“) und „<Übung> üben ›“ (`TextLink`) | `Role.Button` mit Zustand aufgeklappt/zugeklappt; `focus` öffnet den Begriff einmal, holt ihn nach oben und setzt den Fokus auf seine Zeile |
| Ende | Zeile „Mehr in der Yoga-Lehre ›“ mit „Phasen, Techniken, Muster“, die Raute hinter dem Namen | öffnet die Yoga-Lehre (`openLore`; liegt sie schon im Stapel, führt der Weg dorthin zurück) |

## Wege und Lese-Pfad

Lese-Pfad (navigation N2, 2026-12-04): Lese-Seiten (Wissen, Körper, Yoga-Lehre mit Inhalt und Kapitel, Begriffe) legen sich
obenauf, Zurück führt Schritt für Schritt dorthin, woher man kam, an die Lesestelle (`openReading`). Jede Lese-Seite liegt
höchstens einmal im Stapel: Ein Verweis auf eine schon offene führt zu ihr zurück (was darüber liegt, geht, ihre Lesestelle
bleibt); der Körper zeigt dann die gefragte Schicht, Zone und ggf. das Zonen-Blatt (`KoerperWish`, `KoerperViewModel.show`), ein
anderer Begriff tritt an die Stelle der Begriffe. Ausnahme (Prüfung 2026-12-04): Die Yoga-Lehre räumt kein Verweis ab – liegt
die gefundene Seite unter ihr, kommt sie ein zweites Mal obenauf (`loreAbove`, Reihenfolge über `stampStackOrder`); ebenso die
Tafel aus „Alles zur Übung ›“, wenn die Tafel derselben Übung unter der Lehre liegt. Das Zonen-Blatt erscheint erst, wenn der
Körper oben liegt (Lebenszyklus RESUMED, dann `AtemMotion.NavPop`), nicht schon in der Vorschau der Zurück-Geste. Von der
Yoga-Lehre liegen höchstens ihr Inhalt und ein Kapitel im Stapel. Räumt ein solcher Weg einen Editor ab, wartet sein ungespeicherter Entwurf auf die Nachfrage „Muster speichern?“ (F-01). Blätter
zählen nicht. Zurück nennt immer die Seite, zu der es führt.

| Von | Nach |
|---|---|
| Mehr › Wissen | Wissen (Ebene 1, `WissenBack.MORE`) |
| Wissen › Körper, Energetik, „Der Körper beim Atmen“ | Körper obenauf (Zurück zu Wissen) |
| Wissen › „Alle Übungen ›“ | „Alle Übungen“ an Stelle von Wissen (liegt die Liste schon im Stapel, ersetzt die neue sie; sonst Ebene 1, aus Mehr öffnet Zurück Mehr) |
| Wissen › Yoga-Lehre; Körper, Begriffe, „Alle Übungen“ › „Mehr in der Yoga-Lehre ›“ | Inhalt der Yoga-Lehre obenauf (`openLore`); liegt schon ein Kapitel im Stapel, führt der Weg zu ihm zurück, sonst zum offenen Inhalt |
| Wissen › „Weiterlesen: <Kapitel> ›“ | Inhalt und darüber das Kapitel an seiner Lesestelle (Zurück: Kapitel › Inhalt › Wissen) |
| Tafel › „Mehr in der Yoga-Lehre ›“ | Inhalt und darüber das Kapitel der Karte (`LehreKapitelRoute(chapter, focus)`), die Karte offen und oben |
| Inhalt › Kapitel | Kapitel obenauf (`openChapter`), Zurück zur Yoga-Lehre |
| Kapitel › „Nächstes Kapitel“, Zeitstrahl › „*vāyus* ›“/„Phasen ›“ | das Kapitel an Stelle dieses (höchstens ein Kapitel im Stapel); Zurück zum Inhalt |
| Kapitel › Übung („Üben ›“, „Üben mit“, Zeitstrahl) | Kurz-Tafel als Blatt über dem Kapitel ([v3-tafel.md](v3-tafel.md) § Kurz-Tafel); Zurück schließt es, die Lesestelle bleibt. „Alles zur Übung ›“: Tafel obenauf (`openPlateOver`, „Zurück zur Yoga-Lehre“), Zurück ins Kapitel an dieselbe Stelle; zeigt die oberste Tafel im Stapel schon diese Übung, führt der Weg zu ihr zurück |
| Kapitel › „Muster des Tages“ | Blatt über dem Kapitel (`DailyFrom.LORE`), Schließen bleibt dort; „Unter der Form ›“ legt die Tafel obenauf, „Selbst anpassen“ den Editor (`EditorBack.LORE`, „Zurück zur Yoga-Lehre“) |
| Kapitel › „Kanäle und Verschlüsse am Körper ›“ | Körper in der Energetik obenauf (Zurück zur Yoga-Lehre) |
| Wissen › Begriffe, Inhalt › „Begriffe ›“, Über › „Begriffe“ | Begriffe obenauf |
| Tafel › Begriff (Blatt) › „Alle Begriffe ›“ | Begriffe mit dem Begriff offen (`BegriffeRoute(focus = Name)`) obenauf, Zurück zur Tafel |
| Begriffe › „<Übung> üben ›“ | Kurz-Tafel über den Begriffen; „Alles zur Übung ›“: Tafel obenauf („Zurück zu den Begriffen“) |
| Begriffe › „Im Körper zeigen ›“ | Körper in der Schicht des Begriffs obenauf („Zurück zu den Begriffen“), der Begriff bleibt offen |
| Körper › Übung (Seite, Zonen-Blatt, „Üben: Nadi Shodhana“) | Kurz-Tafel über dem Körper (aus dem Zonen-Blatt erst nach dessen Schließen, keine Schicht auf einer Schicht); danach steht das Zonen-Blatt an derselben Stelle wieder da. „Alles zur Übung ›“: Tafel obenauf („Zurück zum Körper“); Zurück zeigt das Zonen-Blatt wieder an seiner Stelle |
| Tafel › „Am Körper“, Blatt Studienlage › „Wie sicher ist das Wissen? ›“ | Körper bzw. Wissen obenauf (Zurück zur Tafel); liegt Wissen schon im Stapel (Wissen › Körper › Tafel), führt „Wie sicher ist das Wissen? ›“ dorthin zurück (`openKnowledge`), kein zweites Wissen |
| Editor › „*…* in der Yoga-Lehre ›“ | Muster-Karte als Blatt über dem Editor (keine Seite); eine Übung daraus: Kurz-Tafel über dem Editor, „Alles zur Übung ›“ obenauf („Zurück zum Muster-Editor“) |

Räumt ein Weg den Editor ab (Wissen › „Alle Übungen ›“ über dem Editor), wartet ein ungespeicherter Entwurf auf die Nachfrage
„Muster speichern?“ wie nach „Zurück in den Raum“ (`listFromWissen`, F-01). Die frühere Ausnahme NF-Editor (Lehre als dritte
Seite über dem Editor) entfällt: Die Karte kommt als Blatt.

## Prüfung

**Stand 2026-12-05 (Tests verschlankt, [DECISIONS](../DECISIONS.md)):** Die hier genannten Einzeltests und Szenen sind in den Szenen-Katalog des `ScreenshotTest`, die Wege-Tabellen des `RaumNavigationTest`, `InhaltsMatrixTest`, `KeineAuswertungTest` und `EingefroreneNamenTest` aufgegangen oder gestrichen; was heute prüft, steht in [CHECKS.md](../CHECKS.md#weitere).

`BegriffeContentTest` (31 Begriffe, 19 und 12, jeder Name ist ein Sprungziel, unbekannt = keiner offen; jeder Weg aus
`TermLinks` löst auf); `RaumNavigationTest` „Begriffe - …“ (Raum › Tafel Resonanz-Atmung › Begriff HRV › „Alle Begriffe ›“:
Begriffe mit HRV offen und im Fokus, Zurück zur Tafel; Wissen › Begriffe › *iḍā* · *piṅgalā* › „Im Körper zeigen ›“:
Energetik obenauf, „Zurück zu den Begriffen“, der Begriff noch offen). Szenen `v3_begriffe` (alles offen), `v3_begriffe_oben`
(Gerätehöhe, Mini-Leiste), `v3_begriffe_fokus` (Sprung zu HRV), `v3_begriffe_lehre` (ganz offen nach dem Sprung in die
Gruppe der Lehre, bis zum Ende), je bei Schrift 2,0 auch 412 dp, `v3_begriffe_quer`.

`LehreContentTest` (Reihenfolge der Abschnitte wie RN-38, Sprünge lösen auf, unbekannt = Inhalt; sieben Techniken zum Üben,
drei zum Verstehen, Viloma „I“/„II“; Muster ohne „z. B.“ und ohne verlorene Verweise; je Regel eine Kurve; Zeitstrahl mit
Weg und Studienlage; Kapitel: Sprung → Kapitel, Reihenfolge, je ein Satz, Lesestellen überstehen das Neuerstellen);
`ContentRulesTest` (die Sätze der Kapitel nach der Teaser-Regel); `RaumNavigationTest` „Yoga-Lehre - Kapitel, Zurück Schritt
für Schritt, Lesestelle bleibt“ (Wissen › Inhalt › „Die Muster“ › letzte Karte auf › Übung: Kurz-Tafel, Schließen lässt die
Stelle; „Alles zur Übung ›“ obenauf, Zurück an dieselbe Stelle mit offener Karte; Zurück Kapitel › Inhalt mit „Weiterlesen“ ›
Wissen; „Weiterlesen“ öffnet das Kapitel an derselben Stelle; „Beginnen“ im Blatt; „Nächstes Kapitel“ an seiner Stelle; jede
Lese-Seite höchstens einmal) und „Yoga-Lehre - Sprung aus der Tafel, Kapitel, *vāyus* und Muster des Tages“ („Alle Übungen“ ›
Tafel Nadi Shodhana › „Mehr in der Yoga-Lehre ›“: Kapitel „Die Muster“ über dem Inhalt, Karte offen; Übung daraus › „Ganze
Tafel ›“ obenauf, Zurück Schritt für Schritt bis „Alle Übungen“; aus Wissen *apāna* wählen, „Nächstes Kapitel“, die Wahl bleibt;
„Muster des Tages“ als Blatt über dem Kapitel, „Unter der Form ›“ obenauf, Zurück ins Kapitel; Begriffe › „Mehr in der
Yoga-Lehre ›“ zurück zum offenen Inhalt) und „Yoga-Lehre - ein Verweis auf eine Seite unter ihr räumt sie nicht ab“ (Tafel
Nadi Shodhana › Lehre › Kurz-Tafel derselben Übung › „Alles zur Übung ›“ obenauf; Wissen › Körper in Energetik › Lehre ›
Techniken › „Kanäle und Verschlüsse am Körper“ obenauf, „Mehr in der Yoga-Lehre ›“ von dort zurück ins Kapitel; Zurück
Kapitel › Inhalt › Körper › Wissen; Prüfung 2026-12-04). Szenen `v3_wissen_weiterlesen`, `v3_lehre` (Inhalt mit „Weiterlesen“),
`v3_lehre_oben` (Gerätehöhe, Mini-Leiste), je Kapitel `v3_lehre_<kapitel>` ganz offen, `v3_lehre_vayus` (*apāna*),
`v3_lehre_fokus` (Sprung zur Karte *laṅghana*), `v3_lehre_muster_ende` (ganz offen, die letzte Karte im Bild), je bei Schrift
2,0 auch 412 dp, `v3_lehre_vayus_412` bei Schrift 1,0 (Knöpfe neben der Figur), `v3_lehre_quer`, `v3_lehre_kapitel_quer`,
`v3_lehre_blatt` (Karte Feuer als Blatt, Fenster in Gerätegröße, auch 412 dp); die Figuren der *vāyus* und die Kurve der
Phasen in `v3_koerper_figuren`. `KoerperContentTest` (Zonen mit Inhalten und auflösbaren Übungen, Vorsicht nur im Bauch, Vorgaben aus der Route, Energetik
nur mit Textstelle); `ContentRulesTest` (Atlas-Texte gegen health-claims und Typografie, Verweise); `TafelContentTest`
(Abschnitt „body“ nach der Lehre); `RaumNavigationTest` (Mehr › Wissen › Zurück öffnet Mehr; auf einem kleinen Telefon
Wissen › Körper › Bauch › Zonen-Blatt ganz unten › Zwerchfellatmung: Kurz-Tafel, danach das Zonen-Blatt an derselben Stelle;
„Alles zur Übung ›“ obenauf „Zurück zum Körper“, Zurück zeigt das Zonen-Blatt an derselben Stelle; › Studienlage › „Wie sicher …“
zurück zu Wissen (Ebene 1); „Alle Übungen ›“ an Stelle von Wissen; Tafel aus dem Raum › Am Körper › Zurück zur Tafel; „Alle
Übungen“ › Tafel › Am Körper obenauf, Studienlage › Wissen obenauf, „Alle Übungen ›“ ersetzt die Liste; „Editor - Lehre als
Blatt …“: Meins › Editor mit Entwurf › Karte als Blatt (Tiefe bleibt 2) › Übung › „Alles zur Übung ›“: Tafel „Zurück zum
Muster-Editor“ › Studienlage › Wissen › „Alle Übungen ›“ fragt „Muster speichern?“, Speichern legt den Entwurf an). Szenen
`v3_wissen`, `v3_koerper`, `v3_koerper_nase`, `v3_koerper_bauch`,
`v3_energetik`, `v3_wissen_minimiert`, `v3_koerper_minimiert` (bei Schrift 2,0 auch 412 dp), bei Schrift 1,0 auch
`v3_koerper_384`, `_nase_384`, `_bauch_384`, `v3_energetik_384` und dieselben mit 412 (Zonen-Knöpfe neben der Figur), `v3_koerper_figuren`, `v3_zonen_blatt`, `_nase`, `_bauch`, `v3_wissen_studienlage` (Fenster in
Gerätegröße, auch 412 dp: `wideSheetWissen`), `v3_wissen_quer`, `v3_koerper_quer`, `v3_energetik_quer`.

## Abweichungen und offene Fragen

- **F3 (geprüft 2026-12-04, [Recherche](../recherche/2026-12-04-iast-glyphen.md), für 3.0 so gelassen):** Atkinson Hyperlegible hat keine IAST-Zeichen mit Unterpunkt (ṛ ṝ ḷ ṃ ḥ ṅ ṭ ḍ ṇ ṣ, alle vier Schnitte); *iḍā*,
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
- **Kurz-Tafel statt Seitenwechsel** (N2, NF1, gebaut 2026-12-03): Übungen aus Lehre, Körper und Begriffen öffnen ein Blatt;
  „Alles zur Übung ›“ legt die Tafel seit 2026-12-04 obenauf (Lese-Pfad, Vorgabe nach Empfehlung, S-70), Zurück führt an die
  Lesestelle. Ein
  einzelner Begriff öffnet sich aus den Lese-Seiten nirgends als Seite (die Begriffe klappen in der Seite auf, die Lehre verweist
  nur auf alle Begriffe); das Begriff-Blatt der Tafel bleibt deshalb in `feature/tafel`.
- Offen aus inhalte-atlas §7: *suṣumṇā* behalten (gebaut), „gilt als kühlend/wärmend“ (IA-A2), Vorsicht im Bauch (gebaut),
  Sitali ohne Zone (IA-A6). E-11 (Wahl tonal) offen, gebaut tonal wie RN-8.
- `WissenViewModel` (adr-Tabelle) entfällt: Wissen hat keinen Zustand außer dem Blatt (Seitenzustand). Die Yoga-Lehre hat kein
  ViewModel: Lesestellen (Kapitel, Scrollstand, offene Zeilen, Wahl der *vāyus*) hält ein Halter der Schale im Zustand der
  Activity (`LehreReading`, „Weiterlesen“ nur im laufenden Prozess, kein gespeichertes Feld).
- **Kapitel statt einer langen Seite** (2026-12-04, Vorgabe nach Empfehlung): RN-38 zeichnet eine Seite mit Sprungliste; gebaut
  ist ein Inhalt mit je einem Band und Satz und jedes Kapitel als eigene Seite. Die Kapitel sind die Abschnitte von RN-38, ohne
  sie zu Gruppen zusammenzulegen (neun Bänder). „Nächstes Kapitel“ ersetzt das Kapitel (Zurück immer zum Inhalt); „Voriges
  Kapitel“ gibt es nicht (Zurück und der Inhalt reichen). Ein Sprung aus der Tafel legt Inhalt und Kapitel auf den Stapel,
  Zurück führt also erst zum Inhalt, dann zur Tafel.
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
- **F10, F11 offen:** Der Zeitstrahl steht als letztes Kapitel der Yoga-Lehre (Vorschlag RN-38); Atemlehre und Pranayama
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
