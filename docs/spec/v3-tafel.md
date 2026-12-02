# Spezifikation: Tafel einer Übung (v3, Scheibe 4)

Stand 2026-12-02, Neubau v3.0 Scheibe 4, Pakete P1 (Bausteine und reine Modelle), P2 (Tafel lesen und beginnen) und P3 (Anpassen je Übung). Nur im Debug-Build hinter `BuildConfig.V3_UI`. Baut auf [v3-raum.md](v3-raum.md), [v3-ablauf.md](v3-ablauf.md) und [v3-uebungen.md](v3-uebungen.md) auf. Grundlage: Tafeln RN-3, RN-15, RN-16, RN-17, RN-21 #ende, RN-47, RN-48, RN-49, RN-40 (quer), [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md), Abdeckung Nr. 54, 57–72, 75–79, 97, 132, 149, 150, Befunde SA-03, SA-04, SA-13, SA-28, AB-18, AB-26, KL-4, KL-7. Die Muster-Tafel (RN-31) folgt in P4.

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Modell (rein) | `:feature:tafel` `TafelContent.kt` (`tafelView`, `tafelName`, `latestOf`) | Kopf (Kicker, Name, Meta, intensiv, angepasst), Abschnitte in fester Reihenfolge, Startleiste, Takt der kleinen Figur; Texte nur aus `:core:content` (`TechniqueContent`, `Glossary`, `Situations`, `TafelLinks`, Quellen) |
| ViewModel | `TafelViewModel` | Übung der Route (eingebaut einmal über `ExerciseRepository.byId`, eigene Muster live über `SavedPatternsRepository.observe`), gespeicherte Anpassung (`iv_<id>_*`, `ExerciseAdjustment.of`), Vorgabe „Danach Stille“ wie der Raum, Markierung, Atemfigur, neueste Sitzung; Zustände `Loading(title)`, `Ready`, `Missing`; ◉ schreibt im App-Scope |
| Seite | `TafelScreen`, `TafelSections.kt`, `TafelSheet.kt` | Seitentyp Tafel; Blätter Studienlage (RN-48) und Begriff (RN-37) |
| Schale | `AtemraumApp` (`TafelRoute`, `openTafel`, `toList`, `tafelActions`) | Einstiege, Wege, Beginnen über den Raum; höchstens eine Tafel im Stapel |
| Beginnen | `RaumViewModel.startExercise(id, overrides)` | Überladung: beginnt mit genau der Anpassung der Tafel, ohne sie neu zu lesen; intensiv erst die Sicherheitsfrage (`RaumQuestions`, RN-17), läuft etwas, die Nachfrage |
| Bausteine | `:core:designsystem` v3 | `MechanicsCurve`, `PlateSection`, `BulletList`, `PlateStartBar`, `Disclosure`, `LoreMark`/`LoreSection`, `CautionSection`, `EvidenceMark`, `LinkChipRow`, `italicSanskrit`, `practicedWhen`, `feelingWord` (STYLEGUIDE §5.3) |

## Anatomie RN-3

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück in den Raum“ bzw. „Zurück zu Alle Übungen“), ◉ „Tut mir gut“ | `PageHeader(showTitle = false)`, `paneTitle` = ganzer Name, auch beim Laden (`TafelRoute.title`, SA-28); ◉ Kontrollkästchen mit Zustand |
| Name | Kicker „TAFEL · AUSGLEICHEN“ (Familie als Wort, E-2), Name groß, kleine Atemfigur im Takt | Name `headlineMedium` als Überschrift; passt ein Wort nicht, die nächste M3-Rolle (nie ein eigener Faktor, LAYOUT-03); Figur nur mit ehrlicher Zeitachse, steht unter dem Vollbild, ab Schrift 1,5 weg |
| Meta | Yoga-Technik: „*nāḍī śodhana* · Wechselatmung“ (Name ohne Klammer); sonst aus der Mechanik: „etwa 6 Atemzüge pro Minute · ohne Halten“, „4-4-4-4 · mit Halten“, „3 Runden · Halten offen“; Gewohnheit „zum Lesen · ohne Takt“; „angepasst“ in Glut; Warnmarke „intensiv“ | bricht nur an den Punkten um |
| Kurzbeschreibung | `shortDescription` | `bodyLarge` |
| Intensiv (RN-17) | „Intensiv: bitte vor dem ersten Mal lesen“ mit allen Hinweisen | `CautionSection` ganz oben; keine zweite Liste, kein ⚠-Sprung (SA-04) |
| Mechanik | Kurve im echten Takt, Sekunden an der Achse, Zeile „Eine Runde: 22 s, ohne Halten · 16 Runden, etwa 6 min“; angepasst „angepasst: aus 7 s“ rechts | `MechanicsCurve` (ein Knoten mit dem Takt in Worten); Punkt läuft nur ohne „Bewegung reduzieren“ und nicht unter dem Vollbild |
| Anleitung | `instructionHint`; bei Gewohnheiten „So geht’s“; nach einer Anpassung der Phasen „Angepasst: Den Takt zeigt dir die Mechanik oben.“ (SA-03 ohne Inhaltsänderung) | |
| Hinweise & Sicherheit | `cautions` als ruhige Liste (nur nicht-intensive) | `BulletList`; Warnfarbe bleibt den intensiven (RN-47) |
| Studienlage | Marke rechts, `effect`, Kurzquellen („Nam u. a. 2024 · …“), „Was heißt „in Studien geprüft“?“ → Blatt; `effectDetail` hinter „Mehr dazu“ | Muster ohne Marke (TEXT-07) |
| Lehre | ◇ „Lehre · nicht untersucht“ als Überschrift, Text mit Linie links in der Lehre-Farbe, `detail` hinter „Mehr dazu“, Quelle, „Mehr in der Yoga-Lehre ›“ | nie in einer Farbe der Studienlage; nur mit `lore` |
| Begriffe | Pillen aus `Glossary.findIn` über alle Texte der Tafel, je Begriff einmal, kurzes Wort („HRV“) | `LinkChipRow`, Name „Begriff HRV erklären“ → Blatt |
| Quellen | Kurzform fett, ganzes Zitat, Kennung (DOI, PMID) | Kennungen mit Umbruchstellen nach „/“ und „.“ (Leerzeichen ohne Breite) |
| Siehe auch | verwandte Übung, „Anlass: Fokus“, Atemform („Mit Halten“) | `TafelLinks.seeAlsoFor`; Gewohnheiten: Anlass und verwandte Gewohnheit, keine Atemform |
| Zuletzt geübt | „Zuletzt geübt: Sonntag, 07:15“ und „danach ruhiger“ bzw. „noch ohne Befinden“ | nur die neueste Sitzung, nie eine Summe (SEC-LEGAL-04); ein Stopp mit gesprochener Zeit; ohne Link bis zur Scheibe Meins |
| Startleiste | „Anpassen · 10 min + 5 min Stille ›“ mit ↺, darunter „Beginnen · 10 min + 5 min Stille“, „Beginnen · 8 Runden · ohne Stille“, ohne Stille-Wahl (Atmen im Gehen) nur „Beginnen · 4 min“ | `PlateStartBar`, fest unten, die eine Glut-Fläche; Namen „Anpassen: 10 Minuten, danach 5 Minuten Stille[, Phasen angepasst \| , angepasst]“, „Anpassungen zurücksetzen[, nichts angepasst]“ (ohne Anpassung gesperrt), „Resonanz-Atmung beginnen, 10 Minuten, danach 5 Minuten Stille[, angepasst]“; nach ↺ einmal „Anpassungen zurückgesetzt: wieder 10 min.“ (höfliche Live-Region) |
| Mini-Leiste | laufende Übung | unter der Startleiste |

Fließtext aus den Inhalten bindet jeden Trennpunkt an beide Nachbarwörter (`plateText`, `glued`): Keine Zeile beginnt oder endet mit „·“. Sanskrit steht kursiv (`italicSanskrit`).

**Gewohnheiten (RN-47):** Kicker „Tafel · Gewohnheit“, Satz oben „Eine Gewohnheit für den Alltag, kein getakteter Ablauf in der App.“, „So geht’s“, Hinweise, Studienlage, Lehre, Begriffe, Quellen, Siehe auch, am Ende „Ende der Tafel. Ohne Takt gibt es hier kein „Beginnen“.“ – keine Mechanik, keine Startleiste, keine Figur.

**Quer (RN-40):** links Kopf, Name, Meta und Mechanik (bei intensiven auch die Hinweise), rechts die übrigen Abschnitte und die Startleiste (Anteil links 42 %); beide Spalten scrollen für sich, damit bei Schrift 2,0 nichts abgeschnitten wird.

## Blätter

| Blatt | Inhalt |
|---|---|
| Studienlage (RN-48) | „Studienlage: in Studien geprüft“, „Jede Übung trägt ein Etikett. Es sagt, wie sicher das Wissen ist, nicht wie stark eine Übung wirkt.“, drei Stufen mit Marke und Satz, „Diese Übung.“ an ihrer Stufe, „Quellen dieser Übung“ (je Zeile eine Kurzform), „Alle Begriffe ›“ |
| Begriff (RN-37) | Titel das kurze Wort, darunter der ganze Name (wenn länger), die Erklärung aus `Glossary`, „Alle Begriffe ›“ |

Beide über `AtemSheet` (`paneTitle`, ✕ und Griff); „Alle Begriffe ›“ schließt erst (`closeThen`) und öffnet dann die Seite „Begriffe“ von 2.11 im alten Look (Übergang bis Scheibe 6). Der offene Schlüssel ist Seitenzustand (`rememberSaveable`), nichts wird gespeichert.

## Anpassen (RN-16)

Ein Blatt für alles, was sich an einer Übung einstellen lässt, je Übung gespeichert unter den vorhandenen Schlüsseln `iv_<id>_dur`, `_in`, `_hold`, `_ex`, `_still` (kein neuer Schlüssel). Titel „Anpassen“, darunter „<Name> · nur für diese Übung“ (Muster: „… dieses Muster“), im Kopf ↺ vor ✕.

| Zeile | Inhalt |
|---|---|
| Dauer bzw. Runden | Minuten (1–30) bzw. Runden (1–15); Hinweis „eine Runde: 19 s“ bzw. „eine Runde: 30 Atemzüge, dann Halten offen“ (`roundHint`; nicht bei einem Atemzug je Runde) |
| Danach Stille | „1–60 min oder Aus“, „–“ bei Aus gesperrt, darunter „Mit Gong am Anfang und Ende, ohne Stimme.“ (`SessionPlanFactory.silenceAfterBreath`); fehlt, wo nach der Übung keine Stille folgen darf (Atmen im Gehen) |
| Phasen anpassen | Aufklapper (zu), nur wo sich Phasen einzeln anpassen lassen (`phasesShown`) und nie bei Mustern; zu: die Phasen in einer Zeile („4 s ein · 7 s halten · 8 s aus“, `mechanicsSteps`); auf: Einatmen, Halten, Ausatmen (je mit „angepasst“), darunter bei einem Atemzug je Runde „Etwa 5,5 Atemzüge pro Minute · ohne Halten“, daneben die kleine Atemfigur im neuen Takt (ab Schrift 1,5 weg) |
| unten | „Beginnen · …“ wie in der Startleiste (`PlateStartButton`): schließt erst das Blatt, dann beginnt es – intensiv über die Sicherheitsfrage der Schale; darunter „Bleibt für diese Übung gespeichert.“ (intensiv mit „Vor dem Start kommt der Hinweis.“; Muster: „…; die Phasen änderst du im Editor.“) |

**Was dasteht, ist, was läuft:** Startleiste, Blatt, Mechanik („angepasst: aus 7 s“) und Plan kommen aus derselben `ExerciseAdjustment`. Die Tafel übernimmt das Gespeicherte, bis im Blatt etwas geändert wird; danach gilt die eigene Eingabe, und „Beginnen“ startet sie, ohne auf den DataStore zu warten (`TafelViewModel.startOverrides`). Jeder Schritt schreibt im App-Scope die ganze Anpassung (`setExerciseIntervals`, immer der neueste Stand) bzw. löscht sie, sobald alles wieder auf der Vorgabe steht (`clearExerciseIntervals`); ↺ löscht. Das Muster des Tages speichert nichts. Die Anleitung bleibt in Worten; nach einer Anpassung der Phasen steht darunter „Angepasst: Den Takt zeigt dir die Mechanik oben.“ (KL-4, SA-03).

**Eine Ansage je Tipp (A11Y-04):** Nur die zuletzt bediente Zeile spricht ihren Wert („Ausatmen: 7 Sekunden, angepasst“); die Zeile „Etwa … pro Minute“ spricht nicht. Nach ↺ spricht nur der Satz „Anpassungen zurückgesetzt: wieder 10 min.“ – dort, wo getippt wurde (Startleiste oder Blatt), bis zum nächsten Schritt.

**Vom Ende einer Übung (RN-21 #ende, KL-7):** „Nochmal · Anpassen“; Anpassen schließt das Ende (der Eintrag bleibt) und öffnet die Tafel der Übung mit offenem Blatt (`TafelRoute(adjust = true)`, einmal); liegt schon eine Tafel im Stapel, ersetzt die neue sie. Nach einer eingerichteten Stille öffnet Anpassen wie bisher „Stille einrichten“. Das Muster des Tages hat am Ende nur „Nochmal“ (seine Tafel kommt mit Scheibe 5, E-7 offen).

## Wege

| Von | Nach | Tipps |
|---|---|---|
| Lasche „Unter der Form“, „Unter der Form“ in RN-2 und RN-44 | Tafel (Ebene 1, `TafelBack.ROOM`) | 1 ab Raum (K5) |
| Zeile in „Alle Übungen“ (auch Anlass, Suche) | Tafel (Ebene 2, `TafelBack.LIST`); Zurück: Filter, Anlass, Suche und Stelle bleiben | 3 ab Raum; Beginnen im 4. (K7) |
| Übung in der Yoga-Lehre (Übergang) | Tafel ersetzt die Lehre; kam die Lehre von einer Tafel, ersetzt die neue jene | – |
| „Beginnen · …“ | Countdown im Vollbild über der Tafel; intensiv erst die Sicherheitsfrage über der Tafel; Abbrechen im Countdown führt zur Tafel zurück; „Zurück in den Raum“ am Ende in den Raum | – |
| „Mehr in der Yoga-Lehre ›“ | Yoga-Lehre von 2.11 mit der Karte aufgeklappt (`LehreUebergangRoute(focus)`, wie 2.11 aus der Detailseite) | – |
| Begriff-Pille, „Was heißt …?“ | Blatt | – |
| „Siehe auch“: Übung | ersetzt die Tafel (keine Tafel-Ketten, AB-18; NF1 offen) und übernimmt ihren Zurück-Weg | – |
| „Siehe auch“: Anlass, Atemform | „Alle Übungen“ mit diesem Anlass bzw. nach Atemform; liegt die Liste schon im Stapel, ersetzt die neue sie, sonst ersetzt sie die Tafel (Tiefe ≤ 2) | – |
| „Anpassen · … ›“ | Blatt „Anpassen“; „Beginnen“ darin schließt es und beginnt | Beginnen im Blatt: 2 ab der Tafel |
| Ende einer Übung → „Anpassen“ | Tafel mit offenem Blatt (Ebene 1 bzw. an der Stelle der vorhandenen Tafel) | 1 |
| unbekannte oder gelöschte Übung | zurück (CODE-05, RN-42 lf6) | – |

## Barrierefreiheit

`paneTitle` = Name, auch beim Laden; Kicker gelesen wie geschrieben (nicht in Versalien); Name und Abschnittsköpfe als Überschriften; Mechanik ein Knoten mit dem Takt in Worten; ◉ Kontrollkästchen mit Zustand; Aufklapper „Mehr dazu“ mit Zustand; Pillen Knöpfe mit eigenem Namen; „Zuletzt geübt“ ein Stopp mit gesprochener Zeit; Blätter mit `paneTitle`. Die Tafel selbst hat eine Live-Region nur für den Satz nach ↺ (sonst kein Zustandswechsel außer ◉, den TalkBack am Kontrollkästchen sagt). Im Blatt „Anpassen“ spricht je Tipp genau ein Wert (siehe oben); Stepper-Knöpfe heißen „Dauer verringern“, „Ausatmen erhöhen“ (gesperrt an der Grenze), Werte mit ausgeschriebener Einheit; „Phasen anpassen“ mit Zustand.

## Prüfungen

`TafelContentTest` (Reihenfolge, Wim Hof nur oben, Box-Takt und Kurzquelle, Gewohnheiten ohne Mechanik und Startleiste, Begriffe einmal, jede Übung hat Mechanik und Startleiste, Startleiste mit gespeicherter Anpassung, neueste Sitzung); `TafelDataTest` (Kurzformen, Siehe auch, Gewohnheiten); `RaumNavigationTest` (Lasche → Tafel mit 1 Tipp, Beginnen mit Anpassung 12 min, Countdown-Abbruch → Tafel, ◉ schreibt `marked_exercises`, unbekannte Id → zurück, Sicherheitsfrage über der Tafel, Siehe auch ersetzt die Tafel, Zeile → Tafel → Zurück mit Filter). Dazu P3 im `RaumNavigationTest`: Dauer + schreibt `iv_resonanz_dur`, zurück auf die Vorgabe löscht; „Danach Stille“ bis Aus („–“ gesperrt) und Ausatmen 7 s, dann „Beginnen“ im Blatt ohne Warten: Plan mit 7 s aus und ohne Stille, Startleiste und Mechanik sagen dasselbe, gespeichert `exhale = 7`, `silence = 0`; ↺ löscht alles und sagt es; Ende → „Anpassen“ öffnet die Tafel mit dem Blatt, der Eintrag bleibt; Wim Hof fragt auch aus dem Blatt erst nach der Sicherheit. Szenen `v3_tafel_nadi`, `_resonanz`, `_box`, `_wimhof`, `_gewohnheit`, `_minimiert`, `_angepasst`, `_zurueckgesetzt` (bei Schrift 2,0 auch 412 dp), `v3_studienlage`, `v3_begriff`, `v3_sicherheit_tafel`, `v3_tafel_quer`, `v3_anpassen_dauer`, `_runden`, `_nadi`, `_wimhof` (Fenster in Gerätegröße; bei Schrift 2,0 auch 412 dp, `wideSheetAnpassen`) und `v3_nachspueren_anpassen` im `ScreenshotTest` (WORTBRUCH, ABGESCHNITTEN, ZUGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT). ANATOMIE zählt `AdjustStepRow` als Steuerzeile (`ADJUST_ROW_TAG`).

## Abweichungen und Offenes

- **Familie nur als Wort** (E-2/F6 offen), Charakter „ruhig“ nicht gezeigt, nur „intensiv“ als Warnmarke.
- **NF1 offen:** Eine Übung aus „Siehe auch“ ersetzt die Tafel (konservativ); ein Kurz-Tafel-Blatt wäre die Alternative.
- **Gewohnheiten:** Der Satz oben ist für alle drei gleich (RN-47 formuliert ihn je Gewohnheit; das bräuchte neue Inhalte in `:core:content`).
- **Studienlage-Zeile:** Die Tafeln zeigen neben der Kurzquelle die Größe der Studie („6 Studien, 525 Personen“); diese Angabe gibt es nicht als Daten. Die Tafel zeigt die Kurzformen; das ganze Zitat steht unter „Quellen“.
- **Inhalte unverändert** (KL-12, SA-05, SA-06 offen): `effectDetail` mit Fachsprache und die SKY-Vertiefung stehen hinter „Mehr dazu“; eine Änderung in `:core:content` änderte auch 2.11.
- **Vertagt:** „Am Körper“ (RN-8) und die Oberkörper-Figur (Abdeckung 70) mit der Scheibe Wissen/Körper; „Zuletzt geübt“ ohne Link zum Logbuch bis Meins; „Wie sicher ist das Wissen? ›“ (RN-48 → RN-7) mit Scheibe 6, bis dahin „Alle Begriffe ›“ zur Seite von 2.11 im alten Look (sichtbarer Stilbruch, wie Yoga-Lehre und Stimmen).
- **Eigene Muster** öffnen schon diese Tafel (◉, Mechanik, Text des Musters, Beginnen); ✎, Löschen, Duplizieren und Vorfassung kommen mit der Muster-Tafel (P4).
- **Anpassen, Abweichungen von RN-16:** „Phasen anpassen“ fehlt, wo sich Phasen nicht einzeln anpassen lassen (Wim Hof, Feueratmung, Stufen; die Tafel zeichnet dort einen Aufklapper mit der Phasen-Zeile); Nadi Shodhana zählt ganze Minuten (6 min statt „5,5 min“, wie der Plan läuft); die Fußzeile intensiver Übungen sagt „Vor dem Start kommt der Hinweis.“ statt „Vor dem ersten Start …“, weil ab Werk „immer zeigen“ gilt; offenes Halten zeigt „ab 3 min“ wie Raum und Listen (eine Regel, `durationLabel`), nicht „ca.“.
- **Am Gerät offen:** TalkBack-Reihenfolge, Ansage der Mechanik, ◉-Zustand, Blätter, Anpassen-Ansagen (eine je Tipp, Satz nach ↺), Querformat, Schrift 2,0.
