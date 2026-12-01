# Abgelöst durch die Richtung „Atemraum“

Stand: 2026-12-01 · Status: **Entwurf** (der Eigentümer bestätigt; erst dann werden die Stellen geändert oder mit
„abgelöst durch …“ markiert, VORGEHEN.md §4). Grundlage: [DECISIONS.md:11](../DECISIONS.md) (Richtung „Atemraum“,
2026-11-30), [vision.md](vision.md), [adr-nachtrag.md](adr-nachtrag.md). Zeilen nach dem Stand dieses Worktrees.

Lesehilfe: **ganz** = gilt für v3 nicht mehr; **teils** = ein Teil bleibt (genannt); **prüfen** = hängt an einer noch
offenen Entscheidung zum Look D. Für den Altbau gilt alles bis zur Umschaltung weiter (Phase 5).

## Navigation (Tabs, Tab-Leiste, Rail, Wischband)

| Datei:Zeile | Inhalt | Art | abgelöst durch … |
|---|---|---|---|
| docs/spec/navigation.md:1 | Titel „Tabs, Zurück und Tab-Leiste“ | ganz | [navigation.md](navigation.md) (Entwurf, Raum, Mehr, Tiefe ≤ 2) und adr-nachtrag §2 |
| docs/spec/navigation.md:3 | Regel MUSTER-08, Anatomie Tab-Leiste | ganz | Raum als Wurzel, ein Stapel |
| docs/spec/navigation.md:7 | vier Tabs mit Symbolen | ganz | „Mehr“: Meins, Wissen, Alle Übungen, Einstellungen (DECISIONS.md:11) |
| docs/spec/navigation.md:8 | Re-Tap, `switchTab`, `tabOnStack` | ganz | Zurück führt schrittweise in den Raum |
| docs/spec/navigation.md:9 | Logbuch und Listen im Stapel des Tabs | teils | ein Stapel ab Raum; Einstellungen bleiben eine Route |
| docs/spec/navigation.md:10 | `@Serializable`-Routen, CODE-05, `Motion.NavTab` | teils | Routen und CODE-05 bleiben; `NavTab` entfällt |
| docs/spec/navigation.md:12–22 | Tab-Leiste in der Tiefe: offen/einklappbar, Wischen, Bewegung, Griff, Platz unter dem Griff | ganz | keine Leiste; Weg zurück über Kopf und System-Zurück |
| docs/spec/navigation.md:24–26 | Tab-Leiste selbst (`AppNavigationBar`) | ganz | – |
| docs/spec/navigation.md:28–37 | Querformat: Rail statt Tab-Leiste | teils | Höhenkriterium 480 dp und Lesebreite 600 bleiben; Rail entfällt; Kopf quer nach RN-40 |
| docs/spec/navigation.md:41 | Shortcut „Meditation“ öffnet den Tab, „Zuletzt“ wie im Tab „Meins“ | teils | Aktionen bleiben; Ziele nach adr-nachtrag §2 („Stille einrichten“ im Raum, Tafel) |
| docs/spec/navigation.md:45 | `TabNavigationTest`, Szenen mit `TabFrame` und Griff | ganz | `RaumNavigationTest` ([navigation.md](navigation.md)): Zurück in den Raum, „Mehr“, Tiefe ≤ 2 |
| docs/STYLEGUIDE.md:17 | Einstieg „eine neue Seite“: MUSTER-08, `TabListScaffold` | teils | `PushScaffold` bzw. Gerüst des Typs; ohne MUSTER-08 |
| docs/STYLEGUIDE.md:203 | Gerüst „Tab“ (`TabListScaffold`) | ganz | Gerüst „Raum“ (neuer Seitentyp) |
| docs/STYLEGUIDE.md:330 | Anatomie Tab-Leiste mit Griff und Wischen | ganz | – |
| docs/STYLEGUIDE.md:331 | Anatomie Navigation-Rail | ganz | – |
| docs/STYLEGUIDE.md:435 | MUSTER-08 „Tabs und Zurück“ | ganz | neue Regel „Raum und Zurück“ (Tiefe ≤ 2, Zurück in den Raum) |
| docs/STYLEGUIDE.md:457 | Tab-Symbole | ganz | Einträge in „Mehr“ (Wort und Satz, RN-12) |
| docs/spec/muster-editor.md:15 | Editor zeigt die Tab-Leiste eingeklappt | ganz | – (W-01 gegenstandslos) |
| docs/spec/detail.md:92 | Griff der Tab-Leiste über der Startleiste | ganz | – |
| docs/spec/detail.md:106 | Messung „im App-Rahmen ohne Tab-Leiste“ | teils | Messung bleibt, Bezug entfällt |
| docs/spec/v3-migration.md:36 | Schritt 7: Tab-Leiste und Rail ins Designsystem oder in die App-Schale | teils | bleiben im Altbau bis Phase 5 (adr-nachtrag §5) |

## Seitentypen und Regeln (STYLEGUIDE §4.6, §1)

| Datei:Zeile | Inhalt | Art | abgelöst durch … |
|---|---|---|---|
| docs/STYLEGUIDE.md:340 | Typ „Tab-Startseite“ (Atmen, Meins, Meditation, Lernen) | ganz | Typ „Raum“ (eine Seite, eigener Ablauf); Meins und Wissen werden Sammlung bzw. Lesen |
| docs/STYLEGUIDE.md:341 | Sammlung: Tut mir gut, Kreationen, Logbuch, Stimmen | teils | dazu Alle Übungen, Meins (RN-6, RN-13) |
| docs/STYLEGUIDE.md:342 | Objekt-Detail: Kopf · was es ist · Form · … | teils | „Tafel“: „Unter der Form“ mit Mechanik, Studienlage, Lehre, Siehe auch (RN-3) |
| docs/STYLEGUIDE.md:344 | Lesen: Yoga-Lehre, Begriffe, Über | teils | dazu Wissen und Körperfigur mit Anatomie/Energetik (RN-7–RN-10) |
| docs/STYLEGUIDE.md:347 | Vollbild-Ablauf: „Kreis“ | teils | Atemfigur nach Einstellung: Glut-Welle (Standard, neu als Kreisbogen: der Atemkreis von heute ganz nah, nur sein oberer Bogen über die volle Breite), Lichtkiesel, Kurve mit Stift; Stille und Nachspüren (RN-4, RN-5) |
| docs/DECISIONS.md:25, :17 | 2026-11-26 Übungskarte: Form statt Sekunden; 2026-11-27 Farbkonzept C – Kurve eines Atemzugs (`ExerciseCurve`, `MiniCurve`) in Phasenfarben, Rand der Atemkreis-Scheibe in Phasenfarben | teils | Kurve bleibt als Rhythmuskurve in Listen, einfarbig `Text2`, ohne Glut; Atemfigur nur wo geatmet wird (designsystem-v3 KOMP-04, Entscheidung 2026-12-01) |
| docs/STYLEGUIDE.md:353 | SEITE-02: erster Bildschirm „mit Tab-Leiste“, Hauptaufgabe einer Tab-Startseite | teils | Raum: der erste Atemzug mit einem Tipp (Erfolgsmaß ≤ 2 Tipps, vision.md) |
| docs/STYLEGUIDE.md:354 | SEITE-03: „feste Leiste“ quer | teils | gilt für feste Startleisten weiter; Tab-Leiste und Rail entfallen |
| docs/STYLEGUIDE.md:357 | SEITE-06: Einstiegszeilen „Weiter“, „Zuletzt“, „Muster des Tages“ | prüfen | Bänder über die volle Breite (Look D) |
| docs/STYLEGUIDE.md:359 | SEITE-08: „jeder Zustand der Tab-Startseiten“ | teils | jeder Zustand des Raums |
| docs/STYLEGUIDE.md:39 | Leitplanke 1: eine Neon-Fläche, Icon-only | prüfen | eine Fläche in Glut; RN zeigt Knöpfe mit Wort („Pause“, „Wo bin ich?“) |
| docs/STYLEGUIDE.md:40 | Leitplanke 2: Köpfe weiß, Atemphase in Farbe | prüfen | Text #F2ECE4 auf Nacht; ob Atemphasen Farbe behalten (Farbkonzept C), ist offen |
| docs/STYLEGUIDE.md:43 | Leitplanke 5: Material-Schrift ohne eigene Größen | ganz | Atkinson Hyperlegible 30/20/17, Text nie unter 15 (DECISIONS.md:11, BRIEF) |
| docs/STYLEGUIDE.md:57 | PRIN-02: Neon-Fläche in `primary` … | teils | Regel bleibt, Farbe Glut |
| docs/STYLEGUIDE.md:62–101 | §2.1 Tokens (NeonMagenta, Violett-Grund #160F2E) | prüfen | Palette Nacht und Glut (BRIEF „Look und Gefühl“) |
| docs/STYLEGUIDE.md:128 | §3 Roboto, M3-Rollen | ganz | Atkinson Hyperlegible mit eigener Rollen-Tabelle |
| docs/STYLEGUIDE.md:440 | MUSTER-13: Willkommenskarte im Atmen-Tab | teils | kein Onboarding bleibt; Erststart im Raum (RN-32) |
| docs/STYLEGUIDE.md:436 | MUSTER-09: Suche im Block „Wie fühlst du dich?“ im Tab „Atmen“ | teils | Suche in „Alle Übungen“ (RN-14); vorne „Wie ist dir gerade?“ mit vier Wörtern |
| docs/STYLEGUIDE.md:439 | MUSTER-12: Filterreihe im Atmen-Tab | teils | in „Alle Übungen“ (RN-13) |

## Gestaltungsablauf (GESTALTUNG.md)

| Datei:Zeile | Inhalt | Art | abgelöst durch … |
|---|---|---|---|
| docs/GESTALTUNG.md:25 | E3 Navigation: „Tabs, Tiefe, …“ | teils | „Raum, Schicht ‚Mehr‘, Tiefe ≤ 2 Schritte, Zurück, Einstiege von außen“ |
| docs/GESTALTUNG.md:59 | GEST-08: Tab-Startseiten und Kern-Ablauf mit 3–5 Personen | teils | Raum und Kern-Ablauf; den Klicktest macht der Eigentümer selbst (Entscheidung 2026-12-01) |
| docs/GESTALTUNG.md:75 | §4 Punkt 5: „Tab-Leiste oder Rail: sichtbar, eingeklappt, keine“ | ganz | „Weg zurück in den Raum und Ort in ‚Mehr‘“ |
| docs/GESTALTUNG.md:93 | Schritt 7 Klicktest mit 3–5 Personen | teils | durchgeführt vom Eigentümer; Claude bereitet Aufgaben und Prototyp vor |
| docs/GESTALTUNG.md:99 | Probe-Seite „Detailseite“ | prüfen | Vorschlag: Raum mit Atmen → Stille → Nachspüren als Probe (Kern-Ablauf) |
| docs/GESTALTUNG.md:108 | Checkliste: „eine Neon-Fläche (Pink = Start)“ | teils | eine Fläche in Glut |
| docs/GESTALTUNG.md:110 | Checkliste: „Richtiger Tab markiert; Zurück führt dorthin, woher man kam“ | teils | „Zurück führt dorthin, woher man kam, am Ende in den Raum“ |

## DECISIONS-Zeilen zu Tab-Leiste, Rail, Wischband und Tabs

| Datei:Zeile | Entscheidung | Art | abgelöst durch … |
|---|---|---|---|
| docs/DECISIONS.md:13 | 2026-11-27 Querformat-Rahmen: Rail links, Kopf klappt weg | teils | Höhenkriterium bleibt; Rail entfällt |
| docs/DECISIONS.md:33 | 2026-11-25 Tab-Leiste in der Tiefe ab Werk offen, einklappbar (E4) | ganz | DECISIONS.md:11 (ohne Tabs) |
| docs/DECISIONS.md:41 | 2026-11-25 Tab-Leiste öffnen nur am unteren Rand: Streifen 32 | ganz | dito |
| docs/DECISIONS.md:49 | 2026-11-24 Wischen symmetrisch und 1:1, Band quer schmaler | ganz | dito |
| docs/DECISIONS.md:61 | 2026-10-31 Wischband ohne Startleiste 96 | ganz | dito |
| docs/DECISIONS.md:62 | 2026-10-31 Tab-Leiste folgt dem Finger, Blätter mit Impuls | teils | Teil „Blätter mit Impuls“ bleibt |
| docs/DECISIONS.md:63 | 2026-10-31 Pink und Gold gezielt zurück (gewählter Tab, Heute, Serie) | ganz | Look D; Serie offen (Vision „nie Serien“) |
| docs/DECISIONS.md:65 | 2026-10-31 Tab „Eigene“ heißt „Meins“ | teils | Name „Meins“ bleibt, als Eintrag in „Mehr“ |
| docs/DECISIONS.md:67 | 2026-10-31 Ein Tab beginnt mit Inhalt (Gate `ERSTER_KOPF`) | teils | gilt für den Raum sinngemäß |
| docs/DECISIONS.md:68 | 2026-10-31 Keine Linien an Kopf und Tab-Leiste | teils | Teil Kopf bleibt; Bänder in Look D haben eine Linie oben (RN-stil) – prüfen |
| docs/DECISIONS.md:77 | 2026-10-30 Griff und Wischen statt Lasche | ganz | DECISIONS.md:11 |
| docs/DECISIONS.md:105 | 2026-10-23 Vier Tabs | ganz | dito |
| docs/DECISIONS.md:106 | 2026-10-23 Rahmen fest, Inhalt scrollt; Tab-Leiste auf den vier Tabs | teils | „Kopf fest“ prüfen mit RN-40; Tab-Leiste entfällt |

## Tab-Specs (docs/spec/*-tab.md, meditation.md, lernen.md, suche.md)

| Datei:Zeile | Inhalt | Art | abgelöst durch … |
|---|---|---|---|
| docs/spec/atmen-tab.md:1–17 | Tab „Atmen“: Liste mit Willkommen/Weiter, Block, Muster des Tages, Familien, Gewohnheiten | ganz | Raum (RN-1, RN-2) und Alle Übungen (RN-13) |
| docs/spec/atmen-tab.md:19–21 | Willkommenskarte | teils | Erststart im Raum (RN-32); Gesundheitshinweis bleibt vor der ersten Sitzung |
| docs/spec/atmen-tab.md:23–34 | „Weiter: … ›“ oben im Tab | prüfen | Raum schlägt nach Tageszeit vor; ob „Weiter“ daneben bleibt, ist offen |
| docs/spec/atmen-tab.md:36–40 | Muster des Tages als Kopfzeile mit Blatt | prüfen | RN-26 |
| docs/spec/atmen-tab.md:42–50 | Übungskarte | teils | Band in Alle Übungen (Look D) |
| docs/spec/atmen-tab.md:52–59 | Filterreihe | teils | in Alle Übungen |
| docs/spec/atmen-tab.md:61–63 | Erste Bildschirmhöhe im Atmen-Tab | ganz | Raum: Form und Start im ersten Bild |
| docs/spec/eigene-tab.md:1–18 | Tab „Meins“: Woche, Zuletzt, Tabs in der Seite, Karteikarten, „+ Neu“ | ganz | Meins als Seite: sieben Tage, Logbuch-Auszug, Tut mir gut, Eigene Muster (RN-6) |
| docs/spec/eigene-tab.md:10–11 | Kalenderwoche `WeekCalendar` mit Kreisen je Tag | teils | Wochenpunkte: Punkt 8 dp `Text2` je Sitzung, Strich für Tage ohne Übung; keine Figur, kein Kiesel (KOMP-04) |
| docs/spec/eigene-tab.md:22–24 | Listen „Eigene Kreationen“, „Tut mir gut“ | prüfen | RN-6 zeigt die Sammlungen in der Seite |
| docs/spec/eigene-tab.md:39 | Serie „N Tage in Folge“ | prüfen | Vision: „nie Serien“; RN-6 zeigt „An vier Tagen, zusammen etwa 50 min“ |
| docs/spec/eigene-tab.md:40 | „Logbuch leeren“ unter Einstellungen › Daten | teils | Ort nach RN-11/RN-35 |
| docs/spec/meditation.md:1–7 | Tab „Meditation“ mit eigenem Gerüst, ◉ und Zahnrad im Kopf | ganz | „Lieber nur Stille“ im Raum, Blatt „Stille einrichten“ (RN-23) |
| docs/spec/meditation.md:9–15 | Zeitring im Tab | prüfen | RN-23 |
| docs/spec/meditation.md:21–25 | „Klang & Stimme“ an der Startleiste des Tabs | teils | Blatt bleibt (RN-24), Auslöser neu |
| docs/spec/lernen.md:1–35 | Tab „Lernen“: Ein Atemzug, Yoga-Lehre, Zeitstrahl, Begriffe, Über | ganz | Wissen mit Registern (RN-7), Körperfigur (RN-8–RN-10); Über in Einstellungen |
| docs/spec/lernen.md:35 | `ProgramsRoute` bleibt | ganz | Gewohnheiten in Alle Übungen; Route entfällt |
| docs/spec/lernen.md:81–92 | Figur „Ein Atemzug“, Farbe Cyan/Gold/Koralle | teils | Körperfigur mit drei Zonen im Look D; Zeichenregeln 1–3 und 5 bleiben, Regel 4 prüfen |
| docs/spec/suche.md:1 | Befindens-Suche „(Tab ‚Atmen‘)“ | teils | Suche in Alle Übungen (RN-14) |
| docs/PRIVACY.md:25 | „im Tab ‚Atmen‘“ | teils | „im Atemraum“ bzw. Alle Übungen (adr-nachtrag §8) |

## Nicht abgelöst (zur Sicherheit genannt)

Kern-Ablauf und Logbuch-Regeln (spec/session.md, ablauf-kern.md), Sicherheit je Übung (MUSTER-06), Muster-Editor
(MUSTER-10, -14), Blätter (MUSTER-11), Bestätigungen (SEITE-07), Daten und Sicherung (v3-migration.md), Inhalte und
Studienlage (TEXT-*), Datenschutz (SECURITY.md). Sie wandern in die neuen Orte, ohne sich zu ändern.
