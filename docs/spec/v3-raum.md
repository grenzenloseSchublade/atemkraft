# Spezifikation: Raum und Grundablauf (v3, Scheibe 1)

Stand 2026-12-01, Neubau v3.0 Scheibe 1, Paket P3. Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr ([v3-migration.md](v3-migration.md) §4). Grundlage: [navigation.md](../konzept/navigation.md), [designsystem-v3.md](../konzept/designsystem-v3.md), Tafeln RN-1, RN-2, RN-12, RN-18, RN-4, RN-45, RN-45b, RN-45c, RN-5, RN-21, RN-22, RN-44 und [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md). Den Kern beschreibt [ablauf-kern.md](ablauf-kern.md).

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Schale | `app/…/AtemraumApp.kt` | ein NavHost ohne Tabs (Start `RaumRoute`, `UebungenRoute`, `TafelRoute`, `MeinsRoute`, `LogbuchRoute`, `EditorRoute`, Wissen mit `WissenRoute`, `KoerperRoute`, `LehreRoute(focus)` und `BegriffeRoute(focus)` (Wege in `WissenWege.kt`); Routen in `AtemraumRoutes.kt`, Wege in `AtemraumWege.kt`; Einstellungen, Stimmen, Erinnerung, Sicherung und Über in `EinstellungenWege.kt`), Blatt „Muster des Tages“ über Meins und „Alle Übungen“, Schicht „Mehr“, Sicherheitsfrage und Nachfrage über jeder Seite (`RaumQuestions`), Vollbild des Ablaufs als Overlay (die App darunter inert), Mini-Leiste, einmalige Frage nach der Benachrichtigung (als Zeile im Raum, nie im Übergang zum Ende), Bildschirm wach beim Atmen und begrenzt am Ende, Lage gesperrt beim Atmen |
| Raum | `:feature:raum` (`app.atemkraft.ui.raum`) | `RaumScreen`, `RaumViewModel` (auch `startExercise` für ▶ auf anderen Seiten), „Wie ist dir gerade?“ (RN-2), „Tut mir gut“ (RN-44 schlicht), `MehrSheet`, `RaumQuestions`, Erststart „Neu hier?“ (RN-32) |
| Alle Übungen | `:feature:uebungen` (`app.atemkraft.ui.uebungen`) | Scheibe 3, [v3-uebungen.md](v3-uebungen.md) |
| Ablauf | `:feature:ablauf` (`app.atemkraft.ui.ablauf`) | `AblaufOverlay` (Zonen A–E), `MiniFlowBar`, `AblaufViewModel` mit gedrosselter Live-Region |
| Inhalte | `:core:content` `RaumContent`, `:core:domain` `Daypart`, `MoodBefore` | Vorschlag je Tageszeit mit Grund, vier Wörter → Übungen und Satz (aus `Situations`) |
| Notizen zum Lauf | `:core:playback` `RunNotes` | das Wort „Wie ist dir gerade?“ zum laufenden Plan, nur im Speicher (E-9) |

Raum, Ablauf und „Alle Übungen“ kennen einander nicht (CODE-01); die Schale verbindet sie. Beginnen gehört immer dem Raum, auch ▶ auf einer Seite (Scheibe 3): `RaumViewModel.startExercise(id)` baut die Übung mit ihrer Anpassung, die Fragen stehen in der Schale über dem NavHost. „Zurück in den Raum“ am Ende führt in den Raum (`popBackStack(RaumRoute)`), auch wenn auf einer Seite begonnen wurde, und öffnet Mehr nicht wieder. Ein Tipp im Raum baut den Plan mit `SessionPlanFactory` aus dem gesammelten Stand (Anpassung, Ton-Modus, Stille-Wahl) und startet ihn; ein neuer Countdown öffnet das Vollbild.

## Raum (RN-1)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Marke, „Mehr“ | `RaumHeader`, `paneTitle` „Atemraum“ |
| Gruß | „Guten Morgen/Tag/Abend.“, „Gute Nacht.“ (Überschrift) und „Die Form atmet schon. Atme einfach mit.“ (bei „Bewegung reduzieren“: „Die Form ruht, solange Bewegung reduziert ist.“); minimiert darunter die Statuszeile der Mini-Leiste („Übung verkleinert, …“, „Stille verkleinert, …“, „<Übung> ist zu Ende. Der Eintrag steht im Logbuch.“) | Tageszeit nach adr-nachtrag §4: 5, 10, 17, 22 Uhr; beim Zurückkehren neu gelesen |
| Form | Atemfigur auf der Bühne im Takt des Vorschlags; darunter „Tippen, um zu beginnen“, „<Übung> · <Dauer> · danach Stille“, Grund | ein Knopf: „<Übung> beginnen, <Dauer>, danach Stille. <Grund>“; läuft eine Übung minimiert, atmet die Form mit und ist kein Knopf; liegt das Vollbild darüber, steht sie (`covered`, wie die Tafel: sonst zeichneten zwei Figuren) |
| Schnell wieder | „Zuletzt“ (beginnt sofort, Countdown) und „Tut mir gut · N gemerkt“ (Schicht) | nur, wenn es sie gibt; nebeneinander, bei langem Namen untereinander (`EvenRow`) |
| Benachrichtigung | nach der ersten Sitzung, zurück im Raum, einmal: „Darf Atemkraft während einer Übung eine Benachrichtigung zeigen? Dann kannst du auch bei gesperrtem Bildschirm pausieren oder beenden.“ mit „Erlauben“ und „Nicht jetzt“ (Band ohne Fläche unter „Lieber nur Stille“, nach „Neu hier?“, nie mit ihm zusammen) | nur ab Android 13, wenn die Erlaubnis fehlt und noch nie gefragt wurde (Merker `notificationAsked`, kein neues Feld); „Erlauben“ öffnet den Dialog des Systems, beide Antworten merken „gefragt“, danach fragt die App nie wieder; der Fokus geht an die Form. Das Angebot hält die Schale nur im Speicher (`rememberSaveable`): Endet der Prozess vorher, kommt es nach der nächsten Sitzung (DECISIONS 2026-11-25, UX-Prüfung 2026-12-02 Befund 1) |
| Wege | „Lieber nur Stille“ (öffnet „Stille einrichten“, RN-23, mit der letzten Wahl), „Wie ist dir gerade?“ mit vier Wörtern | ein Wort öffnet RN-2 als Schicht; ein Band dort beginnt mit dem Wort als „Vorher: …“; „Lieber nur Stille“ im Fuß von RN-2 und „Stille einrichten“ unter der Stille in RN-44 öffnen ebenfalls RN-23, das Band „Stille“ in RN-44 beginnt sofort (samt „Vorher atmen“) |
| Lasche | „Unter der Form: was hier passiert“ | Tippen oder Hochziehen öffnet die Tafel der Übung in der Form (Scheibe 4, `TafelRoute`, 1 Tipp, K5; [v3-tafel.md](v3-tafel.md)); ebenso „Unter der Form“ in RN-2 und RN-44. Läuft eine Übung minimiert, öffnet die Lasche deren Tafel (auch in ihrer Stille danach), bei einer eingerichteten Stille „Stille einrichten“, bei einem Probelauf aus dem Editor gibt es keine (`RaumUiState.liveUnder`, UX-Prüfung 2026-12-02, Befund 8) |

Shortcuts (navigation §6): „Resonanz-Atmung“ legt sie als Form in den Raum (ohne Grund der Tageszeit, bis zum nächsten Beginnen), „Stille“ (Shortcut `meditation`) öffnet Stille einrichten ([v3-stille.md](v3-stille.md)), „Zuletzt“ und die Erinnerung legen die zuletzt geübte Übung als Form in den Raum (ein Tipp beginnt sie, ohne Grund der Tageszeit, bis zum nächsten Beginnen; ohne Zutun beginnt nichts, E-4 offen; Befund 7).

Die Blätter „Wie ist dir gerade?“ (Wort im `RaumViewModel`) und „Tut mir gut“ (`RaumUiState.markedOpen`, seit 2026-12-03 im ViewModel statt Seitenzustand) bleiben gewählt, während eine Tafel aus „Unter der Form“ darüber liegt, und stehen beim Rückweg wieder da – erst, wenn der Raum wieder das aktive Ziel ist (nicht in der Vorschau der Zurück-Geste). Beginnen oder Schließen nimmt sie weg (Befund 9). Mehr öffnet beim Rückweg aus einer Seite, die aus Mehr kam, erst dann und steht sofort (`AtemSheet(animateIn = false)`, NF6, Befund 3). Die Bänder von RN-2 und RN-44 sagen den Takt ausgeschrieben mit („4 Sekunden ein, 6 Sekunden aus“).

Quer (Fenster unter 480 dp): Form links (40 %), der Rest rechts und scrollt. Bei großer Schrift scrollt der Raum.

Vorschläge (`RaumContent`, nie intensiv): Morgen Box-Atmung, Tag Cyclic Sighing, Abend Resonanz-Atmung mit Stille danach (RN-1), Nacht 4-7-8-Atmung. Wörter: angespannt → Physiological Sigh, Cyclic Sighing, Resonanz-Atmung; erschöpft → Resonanz-Atmung, Cyclic Sighing; zerstreut → Box-Atmung, Ujjayi; noch nicht da → Zwerchfellatmung, Dirgha, Bhramari.

## Ablauf (RN-45)

| Zustand | A Kopf | B Mitte | C, D | E |
|---|---|---|---|---|
| Countdown RN-18 | Minimieren · Name · Ton | Form (0,8), Zahl, „Gleich geht’s los“, „Erst ein, …“; Tippen beginnt sofort | Führung; Stelle der Kacheln leer | „Abbrechen“ (kein Eintrag) |
| Atmen RN-4 | gleich | Form, Phasenwort, Hinweis der Phase, „danach Stille“; keine Sekunden (E-5) | Führung (nur Anzeige); Pause · Wo bin ich? · In die Stille | „Beenden“ |
| Pause RN-45c | gleich | „Pausiert“, „4:10 von 10:00 min“, „Als Nächstes: …“; Schalter „Danach in die Stille“ | Weiter (Glut) · Wo bin ich? · In die Stille | „Beenden“ |
| Halten offen RN-20 | gleich | „halten“, Hinweis, „Wartet auf dich“, „Letzte Runde. Danach: …“ | großer „Weiter“ (Glut), Warnsatz | „Beenden“ ([v3-ablauf.md](v3-ablauf.md)) |
| Stille | Minimieren · „Stille nach <Übung>“ bzw. „Stille · 20 min“ · Ton | Form flach, Zeit groß, „verbleibend · Gong am Ende“ | Pause · Wo bin ich? · Beenden „nur hier“ | – |
| Nachspüren RN-5, -45b, -21 | Ton · Name · ◉ | ruhende Form, Status („Zu Ende · 10 min Atmen, 5 min Stille“, „Nach 4 von 10 min beendet“), „Wie ist dir jetzt?“ mit „Vorher: …“ | Nochmal; „Zurück in den Raum“ (Glut); „Kommt so ins Logbuch, nur auf diesem Gerät.“ | – |

Tippen in Zone B = Pause, lang drücken = „Wo bin ich?“ (Zeile für 4 s); jede Geste hat ihre Kachel. Zurück: Countdown bricht ab, im Lauf minimiert (Predictive Back schrumpft das Vollbild), am Ende in den Raum. Endet eine minimierte Übung, bietet die Mini-Leiste „Zu Ende · Wie ist dir jetzt? ›“ an (NF3). Die eine Live-Region sagt Zustandswechsel immer, Phasen höchstens alle 2 s und nie, wenn die Stimme sie ansagt.

## Prüfung

`RaumNavigationTest` (K1, „Zuletzt“, Wort → Band, Zurück je Ort – darin Wort › „Unter der Form“ › Tafel › Zurück: Blatt wieder da, und die Lasche bei minimierter Übung zu deren Tafel –, Tiefe ≤ 2, Shortcut „Zuletzt“ als Form, Neuerstellen, Eintrag samt Antwort wie 2.11; Erststart: kein Systemdialog am Ende, die Zeile zur Benachrichtigung erst im Raum nach „Neu hier?“, „Erlauben“ öffnet den Dialog); Szenen `v3_raum*` (auch `v3_raum_erlaubnis`, bei Schrift 2,0 auch 412 dp), `v3_erststart*`, `v3_mehr`, `v3_tut_mir_gut`, `v3_countdown`, `v3_atmen`, `v3_pause`, `v3_stille`, `v3_nachspueren*` im `ScreenshotTest` (WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT); Texte der v3-Module im `ContentRulesTest`.

## Offen (spätere Scheiben)

Scheibe 7 (Paket P4, 2026-12-02) hat den Erststart in den Raum gebracht (RN-32: Gruß „Schön, dass du da bist.“, Resonanz-Atmung 3 min, Band „Neu hier?“ bis „Verstanden“, Schlüssel `welcome_dismissed` von 2.11) und den Satz „Muster fehlt“ unter „Zuletzt“ (RN-42); Aufbau in [v3-einstellungen.md](v3-einstellungen.md). Damit gibt es in der Vorschau kein Platzhalter-Ziel mehr: `PlatzhalterRoute`, `PlaceholderScreen` und die Szene `v3_platzhalter` sind weg, `PlaceholderTarget` (ohne `BACKUP`) und `PlaceholderBack` (nur `MINE`, `LOG` für „Stille einrichten“) bleiben als Kennungen. Offen bleibt nur, was Eigentümer-Fragen gehört (E-4 Countdown aus „Zuletzt“ im Shortcut, E-8 Wort „Meditation“).

Scheibe 3 (Paket P2) hat „Alle Übungen“ gebaut ([v3-uebungen.md](v3-uebungen.md)): Mehr › Alle Übungen und der Fuß von RN-2 öffnen die Seite statt des Platzhalters. Paket P4 (2026-12-02) hat den Ablauf vervollständigt: alle Zustände, Gesten und Knöpfe, Ton fehlt, Ruhe, dunkel, Nachklang, Nachfrage bei laufender Übung und die vorläufigen Einstellungen stehen in [v3-ablauf.md](v3-ablauf.md). Scheibe 2 (Paket P2) hat „Stille einrichten“ und „Klang & Stimme“ gebaut ([v3-stille.md](v3-stille.md)). Scheibe 3 (Paket P3) hat Suche und Anlässe als Zustände derselben Seite gebaut. Scheibe 4 (Paket P2) hat die Tafel gebaut ([v3-tafel.md](v3-tafel.md)): Lasche, „Unter der Form“ in RN-2 und RN-44 und die Zeile in „Alle Übungen“ öffnen sie statt des Platzhalters; Beginnen auf der Tafel nutzt `RaumViewModel.startExercise(id, overrides)` mit genau der Anpassung der Tafel. Pakete P3 und P4 haben „Anpassen“ (RN-16) und die Muster-Tafel (RN-31) ergänzt. Scheibe 5 (Paket P2) hat Meins, das Logbuch und das Blatt „Muster des Tages“ gebaut ([v3-meins.md](v3-meins.md)): Mehr › Meins öffnet die Seite statt des Platzhalters (Zurück öffnet Mehr, NF6); das Blatt „Tut mir gut“ (RN-44) hat unten „Alles in Meins ›“ und den Satz „Merken kannst du am Ende einer Übung oder auf ihrer Tafel.“; die Routen der Schale stehen in `AtemraumRoutes.kt`, die Wege in `AtemraumWege.kt` (verhaltensgleich ausgelagert). Spätere Scheiben: Editor (Scheibe 5, P3–P4), Wissen, Einstellungen, Sicherung, Sicherheitsdialog RN-17, Körperzone am Ende (E-9).
