# Spezifikation: Meins, Logbuch und Muster des Tages (v3, Scheibe 5)

Stand 2026-12-02, Neubau v3.0 Scheibe 5, Pakete P1 (gemeinsame Modelle), P2 (Meins, Logbuch, Eintrag, Muster des Tages) P3 (Editor-Einstiege, [v3-editor.md](v3-editor.md)) und P4 („Neues Muster“ beginnt mit dem Startpunkt RN-52; Nachfrage zu verwaisten Entwürfen). Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-raum.md](v3-raum.md), [v3-uebungen.md](v3-uebungen.md) und [v3-tafel.md](v3-tafel.md) auf. Grundlage: Tafeln RN-6, RN-29, RN-30, RN-44, RN-57, RN-26, RN-42 lf1–lf3 und lf6, RN-40 (quer), [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md) (Prototyp-Daten), Abdeckung Nr. 34–36, 38, 109, 111, 123–128, 130, 133–136, 170, 198, 199, Entscheidungen 2026-12-01 (F-03 ◉ zweistufig, Serie ab Werk aus, Figur nur wo geatmet wird).

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Logbuch-Modell (rein) | `:core:data` `LogHistoryModel.kt` | Gruppen (`groupLogEntries`), Serie (`streakDays`), Wochenpunkte (`recentDays`), vier Wochen (`fourWeeks`), Bilanz (`recentSummary`), Summen je Gruppe (`groupTotals`) – dieselben Regeln wie 2.11 (`ui/log`), Paket P1 |
| Seitenmodell (rein) | `:feature:meins` `MeinsContent.kt` (`meinsView`, `logbuchView`, `logLine`, `markedShown`) | Abschnitte von Meins in fester Reihenfolge, Leerzustände, Logbuch-Zeilen mit Befinden-Reihe (`Feeling.scaleForEntry`), Weg zur Übung (`LogOpen`) und grauer Kurve, nur wo die Übung sich auflösen lässt |
| ViewModels | `MeinsViewModel`, `LogbuchViewModel`, `DailyViewModel` | Flows aus `LogbookRepository`, `SavedPatternsRepository` (mit Anpassung je Muster), `SettingsRepository` (`marked_exercises`, `show_streak`, `own_history_weeks_open`, Stille), `ExerciseRepository.daily`; Uhr und Zone von außen; geschrieben wird im App-Scope (`setHistoryWeeksOpen`, `setFeeling`, `delete`, `clear`, `save(daily, name)`, `unsave`) |
| Seiten | `MeinsScreen`, `LogbuchScreen`, `EintragSheet`, `DailySheet`, `MeinsTexts.kt` | Seitentyp Liste bzw. Schicht |
| Schale | `AtemraumApp` (`MeinsRoute(back)`, `LogbuchRoute(entryId, back)`, Blatt `DailyLayer` über `dailyFrom`), `AtemraumRoutes.kt`, `AtemraumWege.kt` (`meinsActions`, `logbuchActions`, `dailyActions`, `openLogbuch`) | Einstiege, Wege, Beginnen über den Raum |
| Bausteine | `:core:designsystem` v3 | `WeekDots`, `EarlierWeekDots`, `weekSummary`, `ListRow`, `SectionHeader`, `SaveMarkButton`, `Disclosure(meta)`, `InlineConfirm(extra)`, `AtemIcons.Save`/`File` (STYLEGUIDE §5.3) |

## Anatomie Meins (RN-6)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Meins“, Zurück „Zurück zu Mehr“ (bzw. „in den Raum“, „zu Alle Übungen“) | `PageHeader`, `paneTitle`; aus Mehr öffnet Zurück Mehr wieder (NF6) |
| Satz | „Nur auf diesem Gerät. Kein Konto, keine Cloud.“ | `Text2` |
| Letzte sieben Tage | Abschnittskopf, darunter zuerst „An sechs Tagen, zusammen 65 min.“, dann Punkte je Sitzung (höchstens drei übereinander, sonst die Zahl nur gesprochen), Strich für Tage ohne Übung, heute unterstrichen; „N Tage in Folge“ nur mit „Serie zeigen“ und ab zwei Tagen, nüchtern in `Text2`; „Vier Wochen“ (gemerkt) mit drei Wochen „vom 18. Nov.“ | keine Atemfigur, kein Kiesel (KOMP-04); Woche ein Knoten mit Zahlen in Worten; Aufklapper mit Zustand |
| Logbuch | Abschnittskopf „Logbuch“, die zwei neuesten Einträge (`ListRow`: Name, darunter eine Meta-Zeile „Heute, 21:41 · 15 min · danach ruhiger“), darunter „Ganzes Logbuch ›“ | Zeile öffnet den Eintrag im Logbuch (K9: Raum → Mehr → Meins → Eintrag, drei Tipps); ohne Sitzung entfällt der Abschnitt |
| Tut mir gut | Zeilen wie in „Alle Übungen“ (`ExerciseRow`: Name, ▶ bei allem mit Sitzung; eingebaut in Familien-Reihenfolge, dann Muster), zuletzt „Stille“ mit „20 min“; seit der UX-Prüfung 2026-12-02 keine Wort-Pillen mehr (E-11: Verweise nie als Pille) | Zeile öffnet die Tafel (Zurück zu Meins), ▶ beginnt im Raum (Fragen der Schale), die Stille öffnet „Stille einrichten“ (Zurück zu Meins); ab sieben erst sechs und „Alle n zeigen“ an Ort und Stelle (F9) |
| Eigene Muster | Abschnittskopf mit + „Neues Muster“ (Icon-Knopf der Titelzeile); Zeilen mit grauer Kurve, Name, „langes Ausatmen · 15 min“ bzw. „aus dem Muster des Tages · 5 min“, ✎ | `ListRow` mit `RhythmLine` vorn und ✎ als Aktion: Zeile → Muster-Tafel, ✎ → Editor (seit P3; vorher Platzhalter); Dauer und Kurve mit der gespeicherten Anpassung |
| Muster des Tages | letzte Zeile unter „Eigene Muster“: „Muster des Tages“, Meta „heute ruhig“ bzw. „heute sanft aktivierend“ | öffnet das Blatt über Meins |
| Sicherung | Abschnittskopf „Sicherung“, Zeile „Als Datei sichern“, Meta „Logbuch, Muster und „Tut mir gut“ als Datei“ | Sicherung (`SicherungRoute(MINE)`, RN-55b, Zurück zu Meins; seit Scheibe 7 P3, [v3-einstellungen.md](v3-einstellungen.md)) |

**Leer (RN-42 lf1, lf2):** Striche statt Punkte, „Noch keine Sitzung. Nach deiner ersten Übung steht hier, was du geatmet hast.“ und genau ein Weg „Erste Übung: Resonanz-Atmung ›“ (Tafel); kein „0 min“, kein „Vier Wochen“, kein Logbuch. „Tut mir gut“ und „Eigene Muster“ bleiben stehen, nur mit Satz; „Neues Muster“ bleibt.

## Anatomie Logbuch (RN-29, RN-57)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | „Logbuch“, Zurück „Zurück zu Meins“ bzw. „Zurück zur Tafel“ | `paneTitle` |
| Satz | „Nur auf diesem Gerät. Tippe einen Eintrag zum Ändern.“; nach dem Löschen bzw. Leeren „Eintrag gelöscht.“ / „Logbuch geleert.“ – bis ein Eintrag geöffnet wird (so sagt sich jedes Löschen neu an) | die eine höfliche Live-Region je Wechsel; nach dem Leeren geht der Fokus an „Zurück in den Raum“ (A11Y-07) |
| Gruppen | „Heute · 17 min“, „Gestern · 10 min“, „Letzte 7 Tage · 5 Sitzungen · 38 min“; „Früher“ mit je Monat einem Aufklapper „November“ und „11 Sitzungen · 96 min“ (der neueste offen, Seitenzustand; ein Monat eines anderen Jahrs mit Jahr) | `SectionHeader` mit Summe rechts (`count`); `Disclosure(meta, metaSpoken)`; Summen gesprochen ausgeschrieben („5 Sitzungen, 38 Minuten“) |
| Zeile | Name („Resonanz-Atmung, dann Stille“, „Stille“, „Abendwelle · gelöscht“) Regular, darunter eine Meta-Zeile: Zeit je Gruppe („21:41“, „So 07:15“, „24. Nov. 21:40“), Dauer und „danach ruhiger“ (das Wort nicht fett) bzw. „noch ohne Befinden“; ohne Kurve vorn (RN-29, RN-6, Entscheidung 2026-12-01 „Meins = schlichte Punkte“) | `ListRow`, ein Stopp, alles ausgeschrieben („Resonanz-Atmung, danach Stille, heute, 21 Uhr 41, 15 Minuten, danach ruhiger“) |
| Fuß | „Logbuch leeren“ (Aufklapper), zu: „Muster, „Tut mir gut“ und Einstellungen bleiben.“; offen: „Alle 33 Einträge löschen?“, „Das geht nicht rückgängig. …“, „Vorher als Datei sichern ›“, „Behalten“ · „Löschen“ | `InlineConfirm(extra)`, erst der zweite Tipp leert (MUSTER-05); „Vorher als Datei sichern ›“ öffnet die Sicherung obenauf (`SicherungRoute(LOG)`, RN-55c, Zurück zum Logbuch; seit Scheibe 7 P3) |
| Leer | „Noch keine Sitzung“ (Überschrift), „Was du atmest oder still sitzt, erscheint hier, nur auf diesem Gerät. Ab einer Minute entsteht ein Eintrag.“, „Zurück in den Raum“ | kein Zähler, keine Serie |

## Blatt „Eintrag“ (RN-30)

Kopf „Eintrag“ (`paneTitle`), darunter „Heute, 21:41 · 15 min“ und der Name als Überschrift in der größten M3-Rolle, in der jedes Wort ganz bleibt. der Abschnittskopf „Befinden danach“ (mit Wort) bzw. „Befinden setzen“ (ohne, `SectionHeader`) über der Wort-Wahl (`ChoiceRow`, Radiogruppe, ohne Häkchen): ruhiger · wie vorher · unruhiger, nach aktivierenden Übungen wacher · wie vorher · müder (`Feeling.scaleForEntry`). Ein zweiter Tipp auf das gewählte Wort wählt nicht ab (wie 2.11); „Befinden entfernen“ steht nur mit Wort, ohne Wort der Satz „Ein Tipp setzt es; ändern kannst du es jederzeit.“ „Übung öffnen ›“ (Tafel, Zurück zum Logbuch) bzw. bei einer Stille „Stille einrichten ›“; ohne Weg bei gelöschten Mustern, dem Muster des Tages und dem Entwurf. „Eintrag löschen“ (Warnwort mit Eimer wie RN-30, `CautionButton` mit Zustand „aufgeklappt“/„zugeklappt“) klappt die Nachfrage auf; „Löschen“ schließt erst das Blatt, dann ist der Eintrag weg und das Logbuch sagt „Eintrag gelöscht.“ an. Wann und wie lange heißt gesprochen „heute, 21 Uhr 41, 15 Minuten“. Nach „Befinden entfernen“ geht der Fokus an die Wort-Reihe (A11Y-07).

## Blatt „Muster des Tages“ (RN-26)

Über Meins oder „Alle Übungen“ (Zustand der Schale `dailyFrom`, übersteht Drehen; nie über dem Vollbild); Schließen führt dorthin zurück. Reihenfolge seit 2026-12-05 (Hauptaktion im ersten Bild, auch 360 × 640): leiser Satz „Jeden Tag ein neues Muster zum Ausprobieren – gefällt es dir, speicherst du es in „Meins“.“; Karte mit grauer Kurve, Titel nach Stil und Form (`PatternNames.dailyTitle`, ohne Ziffern: „Ruhig ausklingen“) und „heute ruhig“ bzw. „heute sanft aktivierend“; Werte „12 s je Atemzug · 5 Atemzüge pro Minute · Bauchatmung, wenn es angenehm ist“ (Bauchatmung nur ruhig); „Zufällig erzeugt, in den Grenzen langsamen Atmens. Zu genau diesem Muster gibt es keine Studien.“; dann gleich „Ausprobieren · 5 min“ (siehe unten), darunter „Neu würfeln“ und das Speicherzeichen (`SaveMarkButton`): „In „Meins““ speichert unter dem Titel (`save(daily, name)`), danach die Anzeige „in „Meins““; ein Tipp darauf fragt „Entfernen?“ in Warnfarbe, der zweite nimmt es heraus (F-03). „Ausprobieren · 5 min“ (mit der Stille danach, wenn sie gilt) beginnt genau dieses Muster über den Raum. Darunter eine Zeile als die eine Live-Region: „In „Meins“ gespeichert“, nach dem ersten Tipp auf das gespeicherte Zeichen „Ein zweiter Tipp nimmt es aus „Meins“.“, „Aus „Meins“ entfernt“, nach ↻ „Neues Muster: Ruhig ausklingen.“ (erst, wenn das neue da ist), sonst ungespeichert „Morgen kommt ein neues.“; daneben „Selbst gestalten ›“. Zuletzt „Unter der Form ›“ (Tafel des Tagesmusters, `TafelRoute(muster-des-tages)`, Zurück zu Meins bzw. Alle Übungen) und die Lehre (◇, Teaser aus `PatternLore`). Die Werte heißen gesprochen „12 Sekunden je Atemzug, …“ (A11Y-06). Beim Öffnen und bei jeder Rückkehr wird der Tageswechsel geprüft (`currentDaily`).

## Wege

| Von | Nach | Zurück |
|---|---|---|
| Mehr › Meins | `MeinsRoute(MORE)` | Mehr wieder offen (NF6) |
| „Tut mir gut“ im Raum › „Alles in Meins ›“ | `MeinsRoute(ROOM)` | Raum |
| „Neue Muster entstehen in Meins ›“ (Alle Übungen) | `MeinsRoute(LIST)` | Alle Übungen |
| Meins › „Ganzes Logbuch ›“ / Eintrag | `LogbuchRoute(entryId)` | Meins |
| Tafel › „Zuletzt geübt“ | `LogbuchRoute(entryId, PLATE)`; kam die Tafel aus dem Logbuch, ersetzt es sich selbst (`openLogbuch`) | Tafel |
| Eintrag › „Übung öffnen ›“ | Tafel (`TafelBack.LOG`; eine Tafel weiter unten im Stapel wird ersetzt) | Logbuch |
| Meins › Pille, Zeile | Tafel (`TafelBack.MINE`) | Meins |
| Meins/Eintrag › Stille | `StilleRoute(back = MINE \| LOG)` | Meins bzw. Logbuch |
| Meins / Alle Übungen › Muster des Tages | Blatt über der Seite | die Seite |
| ✎, „+ Neues Muster“, „Selbst gestalten ›“ | Editor (`EditorRoute`, [v3-editor.md](v3-editor.md)); „+ Neues Muster“ zeigt erst das Blatt „Startpunkt“ über einem leeren Editor (RN-52, `start = true`): Schließen führt zurück nach Meins, ohne etwas anzulegen | Meins bzw. Alle Übungen |
| „Als Datei sichern ›“, „Vorher als Datei sichern ›“ | Sicherung (`SicherungRoute(MINE)` bzw. `SicherungRoute(LOG)`, seit Scheibe 7 P3) | Meins bzw. Logbuch |

## Speichern

Kein neuer Schlüssel, keine Schema-Änderung (SECURITY.md und PRIVACY.md unverändert): Es gelten `log_entries` (Befinden, Stille), `saved_patterns`, `marked_exercises`, `show_streak` (ab Werk aus), `own_history_weeks_open` und die Stille (`MeditationConfig`). Ein gespeichertes Tagesmuster heißt in der Vorschau nach Stil und Form statt „Muster 4·2·6“ (`SavedPatternsRepository.save(daily, name)`, 2.11 ruft ohne Namen und behält „Muster 4·2·6“).

## Abweichungen

- **„dann Stille“ statt „→ Stille“:** Atkinson Hyperlegible hat keinen Pfeil (`FontGlyphTest`); Meins und Logbuch schreiben wie RN-6 „Resonanz-Atmung, dann Stille“, gesprochen „…, danach Stille“.
- **Kein Vorher-Wort, keine Körperzone (E-9 offen):** RN-6, RN-29 und RN-30 zeichnen „vorher angespannt“ und „gespürt im Bauch“; beides ist kein gespeichertes Feld. Gebaut ist nur „danach <Wort>“.
- **Kopf des Eintrags:** Die Schicht heißt „Eintrag“, der Name steht darunter als Überschrift in passender Rolle – so bricht „Resonanz-Atmung, dann Stille“ bei Schrift 2,0 neben ✕ nicht im Wort.
- **Serie:** nur mit gespeichertem „Serie zeigen“ (2.11-Schalter), ab zwei Tagen, ohne Gold; in v3 gibt es keinen Schalter, solange E-3 offen ist.
- **◉ am Tagesmuster:** Entfernen zweistufig am selben Knopf nach DECISIONS 2026-12-01 (F-03); die Notiz zu RN-26 will Entfernen nur auf der Muster-Tafel (Eigentümer fragen).
- **„Übung öffnen ›“ im Blatt „Eintrag“** stand wie jede `BandRow` im Blatt weiter innen als der übrige Inhalt (RN-30: alles an einer Kante). Gelöst in `AtemSheet`/`BandRow` für alle zugleich (UX-Prüfung 2026-12-02, `LocalBandBleed`: Bänder laufen im Blatt randlos, ihr Text steht an der Kante des Titels); eigene Zeilen in Band-Art nutzen dafür `BandBleed` (Startpunkt im Editor, 2026-12-04).
- **Knöpfe im Blatt „Muster des Tages“** stehen nebeneinander, solange beide ganz in eine Zeile passen, sonst untereinander (RN-26 zeichnet zwei gleich breite Hälften; bei großer Schrift bräche das Wort im Knopf auf zwei Zeilen).
- **„Logbuch leeren“** steht vorerst nur im Fuß des Logbuchs (Inhalt von RN-57); in den Einstellungen kommt es mit Scheibe 6.

## Prüfung

**Stand 2026-12-05 (Tests verschlankt, [DECISIONS](../DECISIONS.md)):** Die hier genannten Einzeltests und Szenen sind in den Szenen-Katalog des `ScreenshotTest`, die Wege-Tabellen des `RaumNavigationTest`, `InhaltsMatrixTest`, `KeineAuswertungTest` und `EingefroreneNamenTest` aufgegangen oder gestrichen; was heute prüft, steht in [CHECKS.md](../CHECKS.md#weitere).

- `MeinsContentTest` (`:feature:meins`): Reihenfolge, Serie nur mit „Serie zeigen“, Leerzustände, „Alle n zeigen“ ab sieben, Zeilen (Stille danach, Befinden-Reihe, Stille, gelöscht, Muster des Tages).
- `RaumNavigationTest`: Mehr → Meins → Zurück öffnet Mehr; Meins → Eintrag (Befinden setzen, ändern, entfernen; Löschen und Leeren zweistufig; leer → Raum); „Tut mir gut“ → Tafel (Zurück zu Meins); Muster des Tages aus Meins (Speichern unter dem Titel, Entfernen zweistufig, ↻, „Ausprobieren“ beginnt genau dieses Muster) und aus „Alle Übungen“ („Unter der Form ›“ → Tafel, Zurück zur Liste).
- Szenen `v3_meins`, `v3_meins_vier_wochen`, `v3_meins_leer`, `v3_meins_alle`, `v3_meins_alle_offen`, `v3_meins_minimiert`, `v3_logbuch`, `v3_logbuch_leeren`, `v3_logbuch_leer`, `v3_logbuch_minimiert`, `v3_eintrag` (`_ohne`, `_aktiv`, `_loeschen`), `v3_muster_des_tages` (`_gespeichert`), bei Schrift 2,0 auch 412 dp, quer `v3_meins_quer`, `v3_logbuch_quer`: Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT.

## Offen

Sicherung v3 und „Logbuch leeren“ in den Einstellungen: Scheibe 7 (P1, P3). Geräte-Check am A54: TalkBack-Reihenfolge von Meins und Logbuch, Ansagen „Eintrag gelöscht“ und „Logbuch geleert“, Blatt „Muster des Tages“ bei Schrift 2,0 und quer.
