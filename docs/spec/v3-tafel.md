# Spezifikation: Tafel einer Übung (v3, Scheibe 4)

Stand 2026-12-02, Neubau v3.0 Scheibe 4, Pakete P1 (Bausteine und reine Modelle), P2 (Tafel lesen und beginnen), P3 (Anpassen je Übung) und P4 (Muster-Tafel). Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-raum.md](v3-raum.md), [v3-ablauf.md](v3-ablauf.md) und [v3-uebungen.md](v3-uebungen.md) auf. Grundlage: Tafeln RN-3, RN-15, RN-16, RN-17, RN-21 #ende, RN-47, RN-48, RN-49, RN-40 (quer), [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md), Abdeckung Nr. 54, 57–72, 75–79, 97, 132, 149, 150, Befunde SA-03, SA-04, SA-13, SA-28, AB-18, AB-26, KL-4, KL-7. Muster-Tafel: RN-31, Abdeckung Nr. 54–56, 73, 74.

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Modell (rein) | `:feature:tafel` `TafelContent.kt` (`tafelView`, `tafelName`, `latestOf`) | Kopf (Kicker, Name, Meta, intensiv, angepasst), Abschnitte in fester Reihenfolge, Startleiste, Takt der kleinen Figur; Texte nur aus `:core:content` (`TechniqueContent`, `Glossary`, `Situations`, `TafelLinks`, Quellen) |
| ViewModel | `TafelViewModel` | Übung der Route (eingebaut einmal über `ExerciseRepository.byId`, eigene Muster live über `SavedPatternsRepository.observeSaved` samt Herkunft und vorheriger Fassung), gespeicherte Anpassung (`iv_<id>_*`, `ExerciseAdjustment.of`), Vorgabe „Danach Stille“ wie der Raum, Markierung, Atemfigur, neueste Sitzung; Zustände `Loading(title)`, `Ready`, `Missing`; ◉, Anpassen, Löschen, Duplizieren und Wiederherstellen schreiben im App-Scope (nacheinander, `writeLock`) |
| Seite | `TafelScreen`, `TafelSections.kt`, `TafelSheet.kt`, `TafelAdjust.kt` | Seitentyp Tafel; Blätter Studienlage (RN-48), Begriff (RN-37) und Anpassen (RN-16); Nachfrage vor dem Löschen (RN-31) |
| Schale | `AtemraumApp` (`TafelRoute`, `openTafel`, `toList`, `tafelActions`) | Einstiege, Wege, Beginnen über den Raum; höchstens eine Tafel im Stapel |
| Beginnen | `RaumViewModel.startExercise(exercise, overrides)` | Überladung: beginnt genau die gezeigte Übung mit genau der Anpassung der Tafel, ohne beides neu zu lesen (auch direkt nach „Vorherige Fassung wiederherstellen“ oder auf der Tafel einer eben angelegten Kopie); intensiv erst die Sicherheitsfrage (`RaumQuestions`, RN-17), läuft etwas, die Nachfrage |
| Bausteine | `:core:designsystem` v3 | `MechanicsCurve`, `PlateSection`, `BulletList`, `PlateStartBar`, `Disclosure`, `LoreMark`/`LoreSection`, `CautionSection`, `EvidenceMark`, `LinkChipRow`, `InlineConfirm`, `PlateAction`, `PlateActionGroup`, `italicSanskrit`, `practicedWhen`, `feelingWord` (STYLEGUIDE §5.3) |

## Anatomie RN-3

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück in den Raum“ bzw. „Zurück zu Alle Übungen“), ◉ „Tut mir gut“ | `PageHeader(showTitle = false)`, `paneTitle` = ganzer Name, auch beim Laden (`TafelRoute.title`, SA-28); ◉ Kontrollkästchen mit Zustand |
| Name | Kicker „Übung · Ausgleichen“ (Familie als Wort, E-2; seit 2026-12-05 leise `bodyMedium` statt Versalien), Name groß, kleine Atemfigur im Takt | Name `headlineMedium` als Überschrift; passt ein Wort nicht, die nächste M3-Rolle (nie ein eigener Faktor, LAYOUT-03); Figur nur mit ehrlicher Zeitachse, steht unter dem Vollbild, ab Schrift 1,5 weg |
| Meta | Yoga-Technik: „*nāḍī śodhana* · Wechselatmung“ (Name ohne Klammer); sonst aus der Mechanik: „etwa 6 Atemzüge pro Minute · ohne Halten“, „4-4-4-4 · mit Halten“, „3 Runden · Halten offen“; Gewohnheit „zum Lesen · ohne Takt“; „angepasst“ in Glut; Warnmarke „intensiv“ | bricht nur an den Punkten um |
| Kurzbeschreibung | `shortDescription` | `bodyLarge` |
| Intensiv (RN-17) | „Intensiv: bitte vor dem ersten Mal lesen“ mit allen Hinweisen | `CautionSection` ganz oben; keine zweite Liste, kein ⚠-Sprung (SA-04) |
| Mechanik | Kurve im echten Takt, Sekunden an der Achse, Zeile „Eine Runde: 22 s, ohne Halten · 16 Runden, etwa 6 min“; angepasst „angepasst: aus 7 s“ rechts | `MechanicsCurve` (ein Knoten mit dem Takt in Worten); Punkt läuft nur ohne „Bewegung reduzieren“ und nicht unter dem Vollbild |
| Anleitung | `instructionHint`; bei Gewohnheiten „So geht’s“; nach einer Anpassung der Phasen „Angepasst: Den Takt zeigt dir die Mechanik oben.“ (SA-03 ohne Inhaltsänderung); bei Übungen mit Einführung darunter „Erst zeigen ›“ (Eigentümer 2026-12-09) | `PlateAction` mit Auge (`AtemIcons.Show`) und ›, Name „Erst zeigen, wie <Name> geht: ein Atemzug zum Zuschauen“; öffnet die Einführung über den Raum wie Beginnen ([v3-ablauf.md](v3-ablauf.md#einfuehrung)) |
| Hinweise & Sicherheit | `cautions` als ruhige Liste (nur nicht-intensive) | `BulletList`; Warnfarbe bleibt den intensiven (RN-47) |
| Studienlage | Marke rechts, `effect`, Kurzquellen („Nam u. a. 2024 · …“), „Was heißt „in Studien geprüft“?“ → Blatt; `effectDetail` hinter „Mehr dazu“ | Muster ohne Marke (TEXT-07) |
| Lehre | ◇ „Lehre · nicht untersucht“ als Überschrift, Text mit Linie links in der Lehre-Farbe, `detail` hinter „Mehr dazu“, Quelle, „Mehr in der Yoga-Lehre ›“ | nie in einer Farbe der Studienlage; nur mit `lore` |
| Am Körper | Band „Am Körper: Nase & Hals“ mit „setzt hier an · Anatomie und Lehre“ und der kleinen Büste (Zone in Glut, ab Schrift 1,5 weg) | nur mit Zone im Atlas (`Atlas.regionOf`, Scheibe 6 P2); öffnet den Körper bei dieser Zone |
| Begriffe | Verweis-Zeilen (`LinkRows`, nie Pillen, E-11) aus `Glossary.findIn` über alle Texte der Tafel, je Begriff einmal, kurzes Wort („HRV“) | `LinkRows`, Name „Begriff HRV erklären“ → Blatt |
| Quellen | Kurzform fett, ganzes Zitat, Kennung (DOI, PMID) | Kennungen mit Umbruchstellen nach „/“ und „.“ (Leerzeichen ohne Breite) |
| Siehe auch | verwandte Übung, „Anlass: Fokus“, Atemform („Mit Halten“) als Verweis-Zeilen (`LinkRows`, nie Pillen, E-11) | `TafelLinks.seeAlsoFor`; Gewohnheiten: Anlass und verwandte Gewohnheit, keine Atemform |
| Zuletzt geübt | „Zuletzt geübt: Sonntag, 07:15“ und „danach ruhiger“ bzw. „noch ohne Befinden“ | nur die neueste Sitzung, nie eine Summe (SEC-LEGAL-04); ein Stopp mit gesprochener Zeit; seit Scheibe 5 ein Band mit Chevron, das den Eintrag im Logbuch öffnet (`TafelActions.onLast`, `LogbuchRoute(entryId, PLATE)`; kam die Tafel aus dem Logbuch, ersetzt dieses sich selbst) |
| Mehr zur Übung | Aufklapper nach den offenen Abschnitten; darunter Am Körper, Begriffe, Quellen, Siehe auch, Zuletzt geübt | Entscheid 2026-12-05: höchstens fünf offene Abschnitte; ab Werk zu (`TafelInitial.more` für die Szenen, die Tafel jeder Übung läuft aufgeklappt durch die Gates) |
| Startleiste | eine Zeile: „Beginnen · 10 min + 5 min Stille“, „Beginnen · 8 Runden · ohne Stille“, ohne Stille-Wahl (Atmen im Gehen) nur „Beginnen · 4 min“ (auf 360 dp „Beginnen“ über dem Wert), daneben der Icon-Knopf „Anpassen“ (zwei Regler) | `PlateStartBar`, fest unten, die eine Glut-Fläche (seit 2026-12-05 schlank: feste Leisten ≤ 25 %, `ERSTES-BILD`); Namen „Anpassen: 10 Minuten, danach 5 Minuten Stille[, Phasen angepasst \| , angepasst]“, „Resonanz-Atmung beginnen, 10 Minuten, danach 5 Minuten Stille[, angepasst]“; ↺ steht im Blatt „Anpassen“ |
| Mini-Leiste | laufende Übung | unter der Startleiste |

Fließtext aus den Inhalten bindet jeden Trennpunkt an beide Nachbarwörter (`PlateText`, `glued`): Keine Zeile beginnt oder endet mit „·“. Passt eine so gebundene Kette nicht in die Zeile (die Musterzeile „Einatmen 4 s · Ausatmen 8 s.“ hat nur geschützte Leerzeichen), beginnt nach jedem ihrer Punkte eine neue Zeile, wie bei `DotText`. Sanskrit steht kursiv (`italicSanskrit`).

**Gewohnheiten (RN-47):** Kicker „Gewohnheit“, Satz oben „Eine Gewohnheit für den Alltag, kein getakteter Ablauf in der App.“, „So geht’s“, Hinweise, Studienlage, Lehre, Begriffe, Quellen, Siehe auch, am Ende „Ende der Tafel. Ohne Takt gibt es hier kein „Beginnen“.“ – keine Mechanik, keine Startleiste, keine Figur.

**Quer (RN-40):** links Kopf, Name, Meta und Mechanik (bei intensiven auch die Hinweise), rechts die übrigen Abschnitte und die Startleiste (Anteil links 42 %); beide Spalten scrollen für sich, damit bei Schrift 2,0 nichts abgeschnitten wird.

## Muster-Tafel (RN-31)

Eigene Muster (`muster-<id>`, aus dem Editor oder gespeichert aus dem Muster des Tages) haben dieselbe Tafel wie jede Übung, mit diesen Unterschieden:

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück, ◉ „Tut mir gut“, ✎ „Abendwelle im Editor bearbeiten“, Eimer „Muster Abendwelle löschen“ (wie 2.11, ohne eigenen Zustand: Die Frage sagt sich selbst an, eine Ansage je Tipp) | drei Icon-Aktionen im `PageHeader`; ✎ öffnet den Muster-Editor (Scheibe 5, [v3-editor.md](v3-editor.md), Zurück „Zurück zu Abendwelle“) |
| Nachfrage | „Abendwelle löschen?“ (Warnzeile, höfliche Live-Region), „Das Muster verschwindet aus „Meins“ und aus „Tut mir gut“. Im Logbuch bleibt „Abendwelle“ als Eintrag stehen.“, „Behalten“ / „Löschen“ (Name „Abendwelle endgültig löschen“) | `InlineConfirm` oben im Scrollbereich, in Lesebreite (quer oben in der linken Spalte); beim Öffnen springt der Bereich nach oben (ohne Animation bei „Bewegung reduzieren“), damit die Frage sichtbar ist und bei Schrift 2,0 auf 360 × 640 dp die Startleiste ganz bleibt; ein zweiter Tipp auf den Eimer schließt sie; nach „Behalten“ geht der Fokus zurück an den Eimer (A11Y-07); Seitenzustand, nichts gespeichert |
| Kicker, Meta | „Eigenes Muster“; „von dir gestaltet“ bzw. „aus dem Muster des Tages“, angepasst „· angepasst auf 15 min“ (nur Dauer, sonst „· angepasst“) in Glut; keine Kurzbeschreibung (RN-31: Sie wiederholte nur den Takt der Mechanik) | `TafelMeta.Own`; die Sekunden stehen in der Mechanik (KL-6) |
| Studienlage | „Zu genau diesem Muster gibt es keine Studien.“ (Seitentext), darunter der Mustertext (`effect`, „Mehr dazu“ `effectDetail`), ohne Marke und ohne „Was heißt …?“; bei intensiven Mustern ohne `effect` (sein Schwindel-Satz steht oben in den Hinweisen) | TEXT-07, RN-31 |
| Lehre | aus dem Muster (`PatternLore`) | wie jede Lehre (◇, nie Studienfarbe) |
| Begriffe | die Pille zeigt die Schreibweise aus dem Text („*laṅghana*“, nicht das erste Wort des Eintrags „*bṛṃhaṇa* · *laṅghana* · *samāna*“; Abkürzungen wie „HRV“ bleiben kurz) | gilt für jede Tafel (`TafelTerm`) |
| Siehe auch | ein langsames Muster (bis 7 Atemzüge pro Minute) verweist auf die Resonanz-Atmung (RN-31), sonst wie jede Übung | `TafelLinks` |
| Fassungen | eigener Abschnitt „Fassungen“ (Linie, Label als Überschrift): „Duplizieren“ (Name „Muster Abendwelle duplizieren“), „Vorherige Fassung wiederherstellen“ nur mit einer abweichenden Vorfassung (`canRestore`) | `PlateActionGroup` mit `PlateAction` am Ende nach „Zuletzt geübt“; Wiederherstellen tauscht (umkehrbar) und sagt einmal „wiederhergestellt“ an (Zustand am Knopf, höfliche Live-Region); solange Duplizieren oder Wiederherstellen läuft, tut ein weiterer Tipp nichts (keine zweite Kopie, kein Zurücktauschen) |
| Anpassen | nur Dauer und „Danach Stille“; Fußzeile „Bleibt für dieses Muster gespeichert; die Phasen änderst du im Editor.“ | ↺ setzt nur die Anpassung zurück, nie das Muster; ohne Anpassung gesperrt |

**Schreiben (App-Scope, wie 2.11):** Löschen (`SavedPatternsRepository.delete`) räumt Anpassung (`iv_muster-*`), Sicherheits-Bestätigung und Markierung mit weg (SEC-PRIV-04); eine noch ausstehende eigene Eingabe verfällt vorher, damit nach dem Löschen kein `iv_muster-*` liegen bleibt. Danach fehlt das Muster, die Tafel geht zurück. Duplizieren legt „Abendwelle (Kopie)“ mit der gezeigten Dauer an (`duplicate`, Name gekürzt vor dem Zusatz) und öffnet die Kopie an Stelle der Tafel. Wiederherstellen (`restorePrevious`) nimmt die angepasste Dauer in die abgelegte Fassung mit; die Anpassung der Dauer fällt danach (wie 2.11).

**Muster des Tages (nur vorbereitet, E-7):** Das reine Modell kennt es (`TafelKind.DAILY`, Kicker „Muster des Tages“, Meta „heute erzeugt“, kein ◉, kein „Zuletzt geübt“, statt ✎ und Fassungen „Als eigenes Muster anpassen ›“ zum Editor, Anpassung nicht gespeichert); einen Einstieg gibt es erst mit Scheibe 5.

**Zurück-Wege (Scheibe 5):** `TafelBack` kennt neben Raum und Liste auch Meins („Zurück zu Meins“, aus „Tut mir gut“, „Eigene Muster“, „Erste Übung“ und dem Tagesmuster-Blatt über Meins) und das Logbuch („Zurück zum Logbuch“, aus „Übung öffnen ›“ im Eintrag). Die Tafel des Tagesmusters öffnet „Unter der Form ›“ im Blatt „Muster des Tages“ ([v3-meins.md](v3-meins.md)); „Als eigenes Muster anpassen ›“ führt bis Paket P3 zum Platzhalter des Editors.

## Blätter

| Blatt | Inhalt |
|---|---|
| Studienlage (RN-48) | „Studienlage: in Studien geprüft“, „Jede Übung trägt ein Etikett. Es sagt, wie sicher das Wissen ist, nicht wie stark eine Übung wirkt.“, drei Stufen mit Marke und Satz, „Diese Übung.“ an ihrer Stufe, „Quellen dieser Übung“ (je Zeile eine Kurzform), „Wie sicher ist das Wissen? ›“ (seit Scheibe 6 P2) |
| Begriff (RN-37) | Titel das kurze Wort, darunter der ganze Name (wenn länger), die Erklärung aus `Glossary`, „Alle Begriffe ›“ |

Beide über `AtemSheet` (`paneTitle`, ✕ und Griff); das Blatt Studienlage ist seit Scheibe 6 (P1) der Baustein `EvidenceLevelsSheet` aus dem Designsystem, den auch Wissen nutzt; Links schließen erst (`closeThen`): „Wie sicher ist das Wissen? ›“ öffnet Wissen, „Alle Begriffe ›“ im Begriff-Blatt die Seite „Begriffe“ (RN-56) mit diesem Begriff offen (`onGlossary(term.name)`, [v3-wissen.md](v3-wissen.md)). Der offene Schlüssel ist Seitenzustand (`rememberSaveable`), nichts wird gespeichert.

## Anpassen (RN-16)

Ein Blatt für alles, was sich an einer Übung einstellen lässt, je Übung gespeichert unter den vorhandenen Schlüsseln `iv_<id>_dur`, `_in`, `_hold`, `_ex`, `_still` (kein neuer Schlüssel). Titel „Anpassen“, darunter „<Name> · nur für diese Übung“ (Muster: „… dieses Muster“), im Kopf ↺ vor ✕.

| Zeile | Inhalt |
|---|---|
| Dauer bzw. Runden | Minuten bzw. Runden ohne inhaltliche Obergrenze (technisch 720 min, 999 Runden); über dem Üblichen (30 min, Runden der Anleitung `Exercise.usualRounds`) und bei sehr langen Phasen fragt eine Warnzeile, ob das wirklich gewollt ist, gesperrt wird nichts; Hinweis „eine Runde: 19 s“ bzw. „eine Runde: 30 Atemzüge, dann Halten offen“ (`roundHint`; nicht bei einem Atemzug je Runde) |
| Danach Stille | „Minuten oder Aus“, „–“ bei Aus gesperrt, darunter „Mit Gong am Anfang und Ende, ohne Stimme.“ (`SessionPlanFactory.silenceAfterBreath`); fehlt, wo nach der Übung keine Stille folgen darf (Atmen im Gehen) |
| Phasen anpassen | Aufklapper (zu), nur wo sich Phasen einzeln anpassen lassen (`phasesShown`) und nie bei Mustern; zu: die Phasen in einer Zeile („4 s ein · 7 s halten · 8 s aus“, `mechanicsSteps`); auf: Einatmen, Halten, Ausatmen (je mit „angepasst“), darunter bei einem Atemzug je Runde „Etwa 5,5 Atemzüge pro Minute · ohne Halten“, daneben die kleine Atemfigur im neuen Takt (ab Schrift 1,5 weg) |
| unten | „Beginnen · …“ wie in der Startleiste (`PlateStartButton`): schließt erst das Blatt, dann beginnt es – intensiv über die Sicherheitsfrage der Schale; darunter „Bleibt für diese Übung gespeichert.“ (intensiv mit „Vor dem Start kommt der Hinweis.“; Muster: „…; die Phasen änderst du im Editor.“) |

**Was dasteht, ist, was läuft:** Startleiste, Blatt, Mechanik („angepasst: aus 7 s“) und Plan kommen aus derselben `ExerciseAdjustment`. Die Tafel übernimmt das Gespeicherte, bis im Blatt etwas geändert wird; danach gilt die eigene Eingabe, und „Beginnen“ startet sie, ohne auf den DataStore zu warten (`TafelViewModel.startOverrides`). Jeder Schritt schreibt im App-Scope die ganze Anpassung (`setExerciseIntervals`, immer der neueste Stand) bzw. löscht sie, sobald alles wieder auf der Vorgabe steht (`clearExerciseIntervals`); ↺ löscht. Das Muster des Tages speichert nichts. Die Anleitung bleibt in Worten; nach einer Anpassung der Phasen steht darunter „Angepasst: Den Takt zeigt dir die Mechanik oben.“ (KL-4, SA-03).

**Eine Ansage je Tipp (A11Y-04):** Nur die zuletzt bediente Zeile spricht ihren Wert („Ausatmen: 7 Sekunden, angepasst“); die Zeile „Etwa … pro Minute“ spricht nicht. Nach ↺ spricht nur der Satz „Anpassungen zurückgesetzt: wieder 10 min.“ – dort, wo getippt wurde (Startleiste oder Blatt), bis zum nächsten Schritt.

**Vom Ende einer Übung (RN-21 #ende, KL-7):** „Nochmal · Anpassen“; Anpassen schließt das Ende (der Eintrag bleibt) und öffnet die Tafel der Übung mit offenem Blatt (`TafelRoute(adjust = true)`, einmal); liegt schon eine Tafel im Stapel, ersetzt die neue sie. Nach einer eingerichteten Stille öffnet Anpassen wie bisher „Stille einrichten“. Das Muster des Tages hat am Ende nur „Nochmal“ (seine Tafel kommt mit Scheibe 5, E-7 offen).

## Kurz-Tafel (Blatt, N2, NF1)

Ein Querverweis auf eine Übung (Yoga-Lehre, Körper samt Zonen-Blatt, Begriffe, „Siehe auch“ der Tafel) öffnet kein neues Ziel,
sondern `PlatePeekSheet` als Blatt über der Seite: Titel der Name (wie auf der Tafel, Yoga-Techniken ohne Klammer), Meta mit
„intensiv“, Kurzbeschreibung, Mechanik im Takt, Studienlage (Punkte und Wort; Muster: „keine Studien“), „Beginnen · …“ als
einzige Glut-Fläche (gespeicherte Anpassung; intensiv über die Sicherheitsfrage der Schale; Gewohnheiten ohne) und „Ganze
Tafel ›“ als leiser Verweis. Beides schließt erst das Blatt. Inhalt nur aus `TafelUiState.Ready` (eigenes `TafelViewModel` je
Übung im Speicher der Seite darunter, Schlüssel `kurz-tafel:<id>`, gleiche Quellen) – keine zweite Darstellung mit eigenen
Texten. Die Schale hält das Blatt (`PlatePeek`, übersteht Drehen; es steht nur, solange seine Seite oben liegt, und geht mit
ihr). Szenen `v3_kurz_tafel` (Wim Hof), `v3_kurz_tafel_nadi`, bei Schrift 2,0 auch 412 dp; Test „Kurz-Tafel – Lesestelle
bleibt“ im `RaumNavigationTest`.

## Wege

| Von | Nach | Tipps |
|---|---|---|
| Lasche „Unter der Form“, „Unter der Form“ in RN-2 und RN-44 | Tafel (Ebene 1, `TafelBack.ROOM`); aus RN-2 und RN-44 bleibt das Blatt gewählt und steht beim Rückweg wieder da; läuft eine Übung minimiert, öffnet die Lasche deren Tafel (UX-Prüfung 2026-12-02, Befunde 8, 9) | 1 ab Raum (K5) |
| Zeile in „Alle Übungen“ (auch Anlass, Suche) | Tafel (Ebene 2, `TafelBack.LIST`); Zurück: Filter, Anlass, Suche und Stelle bleiben | 3 ab Raum; Beginnen im 4. (K7) |
| Übung in der Yoga-Lehre, im Körper, im Zonen-Blatt und in den Begriffen | **Kurz-Tafel** als Blatt über der Seite (§ Kurz-Tafel, N2, gebaut 2026-12-03); Zurück schließt es, die Lesestelle bleibt. „Alles zur Übung ›“ darin: Tafel ersetzt die Lese-Seite, Zurück nennt die Seite darunter (`TafelBack.KNOWLEDGE` „Zurück zu Wissen“, `LIST`, `MINE` …); kam sie von einer Tafel, ersetzt die neue jene | 1 bis zum Blatt, „Beginnen“ im 2. |
| „Beginnen · …“ | Countdown im Vollbild über der Tafel; intensiv erst die Sicherheitsfrage über der Tafel; Abbrechen im Countdown führt zur Tafel zurück; „Zurück in den Raum“ am Ende in den Raum | – |
| „Mehr in der Yoga-Lehre ›“ | Yoga-Lehre (RN-38, `LehreRoute(focus)`) mit der Karte aufgeklappt und oben; liegt die Tafel auf Ebene 2, tritt die Lehre an ihre Stelle (`openReading`, Scheibe 6 P2/P3) | – |
| „Am Körper: <Zone> ›“ | Körper bei dieser Zone (`KoerperRoute`, [v3-wissen.md](v3-wissen.md)): aus dem Raum obenauf (Zurück zur Tafel), auf Ebene 2 an Stelle der Tafel | – |
| Blatt Studienlage → „Wie sicher ist das Wissen? ›“ | Wissen (`WissenRoute`, RN-48 → RN-7), nach dem Schließen des Blatts; wie „Am Körper“ obenauf oder an Stelle der Tafel | – |
| Begriff-Pille, „Was heißt …?“ | Blatt | – |
| „Siehe auch“: Übung | **Kurz-Tafel** als Blatt über der Tafel (NF1 entschieden 2026-12-02, gebaut 2026-12-03); „Alles zur Übung ›“ ersetzt die Tafel (keine Tafel-Ketten, AB-18) und übernimmt ihren Zurück-Weg | – |
| „Siehe auch“: Anlass, Atemform | „Alle Übungen“ mit diesem Anlass bzw. nach Atemform; liegt die Liste schon im Stapel, ersetzt die neue sie, sonst ersetzt sie die Tafel (Tiefe ≤ 2) | – |
| „Anpassen · … ›“ | Blatt „Anpassen“; „Beginnen“ darin schließt es und beginnt | Beginnen im Blatt: 2 ab der Tafel |
| Ende einer Übung → „Anpassen“ | Tafel mit offenem Blatt (Ebene 1 bzw. an der Stelle der vorhandenen Tafel) | 1 |
| unbekannte oder gelöschte Übung | zurück (CODE-05, RN-42 lf6) | – |
| ✎ (Muster), „Als eigenes Muster anpassen ›“ (Muster des Tages) | Editor (`EditorRoute(back = PLATE)`, [v3-editor.md](v3-editor.md)), Zurück zur Tafel; der Editor ist ein Vollbild-Werkzeug und zählt nicht zur Tiefe (navigation.md §2). „Speichern“ im Dialog eines Entwurfs ersetzt die Tafel des Tagesmusters durch die des neuen Musters | 1 |
| Eimer → „Löschen“ (Muster) | zurück, woher die Tafel kam (Raum bzw. „Alle Übungen“) | 2 |
| „Duplizieren“ | Tafel der Kopie an Stelle der Tafel, gleicher Zurück-Weg (aus „Alle Übungen“ dorthin) | 1 |

## Barrierefreiheit

`paneTitle` = Name, auch beim Laden; Kicker gelesen wie geschrieben (nicht in Versalien); Name und Abschnittsköpfe als Überschriften; Mechanik ein Knoten mit dem Takt in Worten; ◉ Kontrollkästchen mit Zustand; Aufklapper „Mehr dazu“ mit Zustand; Pillen Knöpfe mit eigenem Namen; „Zuletzt geübt“ ein Stopp mit gesprochener Zeit; Blätter mit `paneTitle`. Die Tafel selbst hat eine Live-Region nur für den Satz nach ↺ (sonst kein Zustandswechsel außer ◉, den TalkBack am Kontrollkästchen sagt). Im Blatt „Anpassen“ spricht je Tipp genau ein Wert (siehe oben); Stepper-Knöpfe heißen „Dauer verringern“, „Ausatmen erhöhen“ (gesperrt an der Grenze), Werte mit ausgeschriebener Einheit; „Phasen anpassen“ mit Zustand.

## Prüfungen

**Stand 2026-12-05 (Tests verschlankt, [DECISIONS](../DECISIONS.md)):** Die hier genannten Einzeltests und Szenen sind in den Szenen-Katalog des `ScreenshotTest`, die Wege-Tabellen des `RaumNavigationTest`, `InhaltsMatrixTest`, `KeineAuswertungTest` und `EingefroreneNamenTest` aufgegangen oder gestrichen; was heute prüft, steht in [CHECKS.md](../CHECKS.md#weitere).

`TafelContentTest` (Reihenfolge, Wim Hof nur oben, Box-Takt und Kurzquelle, Gewohnheiten ohne Mechanik und Startleiste, Begriffe einmal, jede Übung hat Mechanik und Startleiste, Startleiste mit gespeicherter Anpassung, neueste Sitzung); `TafelDataTest` (Kurzformen, Siehe auch, Gewohnheiten); `RaumNavigationTest` (Lasche → Tafel mit 1 Tipp, Beginnen mit Anpassung 12 min, Countdown-Abbruch → Tafel, ◉ schreibt `marked_exercises`, unbekannte Id → zurück, Sicherheitsfrage über der Tafel, Siehe auch ersetzt die Tafel, Zeile → Tafel → Zurück mit Filter). Dazu P3 im `RaumNavigationTest`: Dauer + schreibt `iv_resonanz_dur`, zurück auf die Vorgabe löscht; „Danach Stille“ bis Aus („–“ gesperrt) und Ausatmen 7 s, dann „Beginnen“ im Blatt ohne Warten: Plan mit 7 s aus und ohne Stille, Startleiste und Mechanik sagen dasselbe, gespeichert `exhale = 7`, `silence = 0`; ↺ löscht alles und sagt es; Ende → „Anpassen“ öffnet die Tafel mit dem Blatt, der Eintrag bleibt; Wim Hof fragt auch aus dem Blatt erst nach der Sicherheit. Szenen `v3_tafel_nadi`, `_resonanz`, `_box`, `_wimhof`, `_gewohnheit`, `_minimiert`, `_angepasst`, `_zurueckgesetzt` (bei Schrift 2,0 auch 412 dp), `v3_studienlage`, `v3_begriff`, `v3_sicherheit_tafel`, `v3_tafel_quer`, `v3_anpassen_dauer`, `_runden`, `_nadi`, `_wimhof` (Fenster in Gerätegröße; bei Schrift 2,0 auch 412 dp, `wideSheetAnpassen`) und `v3_nachspueren_anpassen` im `ScreenshotTest` (WORTBRUCH, ABGESCHNITTEN, ZUGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT). ANATOMIE zählt `AdjustStepRow` als Steuerzeile (`ADJUST_ROW_TAG`). Dazu P4: `TafelContentTest` (Muster ohne Studienmarke, Meta „angepasst auf 15 min“, ohne Phasen im Blatt, Fassungen am Ende; Muster des Tages ohne Fassungen und „Zuletzt geübt“); `RaumNavigationTest` (Vorfassung tauscht und sagt es an, ✎ → Platzhalter → Zurück zur Tafel, Duplizieren öffnet die Kopie und Zurück führt zu „Alle Übungen“, Löschen: „Behalten“ lässt alles stehen, „Löschen“ räumt Muster, Markierung und `iv_muster-*` auf und führt zur Liste); `TafelContentTest` auch: Muster sagen „keine Studien“ und haben keine Kurzbeschreibung, intensive ohne Teaser unter „Studienlage“, die Begriff-Pille zeigt das Wort aus dem Text; `TafelDataTest`: langsames Muster → Resonanz-Atmung. Szenen `v3_tafel_muster`, `v3_tafel_muster_loeschen`, `v3_tafel_muster_loeschen_geraet` (Gerätehöhe mit Mini-Leiste; bei Schrift 2,0 auch 412 dp), `v3_tafel_muster_quer` (Nachfrage oben links) und `v3_anpassen_muster` (auch `wideSheetAnpassen`).

## Abweichungen und Offenes

- **Familie nur als Wort** (E-2/F6 offen), Charakter „ruhig“ nicht gezeigt, nur „intensiv“ als Warnmarke.
- **NF1 gebaut (2026-12-03):** Eine Übung aus „Siehe auch“ öffnet die Kurz-Tafel; erst „Alles zur Übung ›“ ersetzt die Tafel. Aus einer
  Lese-Seite kommt „Alles zur Übung ›“ seit 2026-12-04 obenauf, Zurück führt an die Lesestelle (Lese-Pfad, Vorgabe nach
  Empfehlung, S-70; Bestätigung EF-27 im Backlog).
- **Gewohnheiten:** Der Satz oben ist für alle drei gleich (RN-47 formuliert ihn je Gewohnheit; das bräuchte neue Inhalte in `:core:content`).
- **Studienlage-Zeile:** Die Tafeln zeigen neben der Kurzquelle die Größe der Studie („6 Studien, 525 Personen“); diese Angabe gibt es nicht als Daten. Die Tafel zeigt die Kurzformen; das ganze Zitat steht unter „Quellen“.
- **Inhalte unverändert** (KL-12, SA-05, SA-06 offen): `effectDetail` mit Fachsprache und die SKY-Vertiefung stehen hinter „Mehr dazu“; eine Änderung in `:core:content` änderte auch 2.11.
- **Vertagt:** nichts mehr. Erledigt in Scheibe 6 P4: „Alle Begriffe ›“ im Begriff-Blatt öffnet die Begriffe (RN-56) mit dem Begriff offen. Erledigt in Scheibe 6 P3: die Yoga-Lehre (RN-38). Erledigt in Scheibe 6 P2: „Am Körper“ (RN-3) mit der Oberkörper-Figur im Zonen-Blatt (Abdeckung 68, 70) und „Wie sicher ist das Wissen? ›“ (RN-48 → RN-7). „Zuletzt geübt“ führt seit Scheibe 5 ins Logbuch.
- **Muster-Tafel, Abweichungen von RN-31:** Die Meta zeigt nie „zuletzt am Mittwoch“ (RN-31 #2); „Zuletzt geübt“ steht wie bei jeder Übung als eigener Abschnitt (mit Befinden-Wort, 2.11) – ob es in die Meta wandert, entscheidet der Eigentümer. Die Fassungen stehen nach „Zuletzt geübt“ am Ende, mit sichtbarem Label „Fassungen“ (RN-31 nennt die Gruppe nur für Vorleser). Die Anleitung bleibt (Takt in Worten und die Einladung zur Bauchatmung), obwohl RN-31 sie nicht zeichnet. Die Studienlage beginnt mit „Zu genau diesem Muster gibt es keine Studien.“; der Satz dahinter („Gut untersucht ist langsames Atmen um 5–6 Atemzüge pro Minute, etwa die Resonanz-Atmung.“) fehlt, stattdessen folgt der vorhandene Mustertext von 2.11 (kein neuer Inhalt; Inhalt → Eigentümer). Die Lehre kommt aus dem Muster (2.11). Gespeicherte Tagesmuster sagen „aus dem Muster des Tages“ (RN-31 zeigt nur eigene). Die Musterzeile „Einatmen 4 s · Ausatmen 8 s.“ hat nur geschützte Leerzeichen: Passt sie nicht in die Zeile, beginnt nach jedem Punkt eine neue Zeile (`PlateText`).
- **Muster des Tages** hat noch keine Tafel im Weg (E-7 offen, Scheibe 5); das reine Modell ist vorbereitet.
- **Anpassen, Abweichungen von RN-16:** „Phasen anpassen“ fehlt, wo sich Phasen nicht einzeln anpassen lassen (Wim Hof, Feueratmung, Stufen; die Tafel zeichnet dort einen Aufklapper mit der Phasen-Zeile); Nadi Shodhana zählt ganze Minuten (6 min statt „5,5 min“, wie der Plan läuft); die Fußzeile intensiver Übungen sagt „Vor dem Start kommt der Hinweis.“ statt „Vor dem ersten Start …“, weil ab Werk „immer zeigen“ gilt; offenes Halten zeigt „ab 3 min“ wie Raum und Listen (eine Regel, `durationLabel`), nicht „ca.“.
- **Am Gerät offen:** TalkBack-Reihenfolge, Ansage der Mechanik, ◉-Zustand, Blätter, Anpassen-Ansagen (eine je Tipp, Satz nach ↺), Querformat, Schrift 2,0.
