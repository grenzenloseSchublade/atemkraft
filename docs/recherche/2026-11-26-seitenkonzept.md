# Seitenkonzept: Aufbau aller Seiten und der vier Tab-Hauptseiten

Stand: 2026-11-26, main 861b98a (Phase 0–2 und Phase 1 umgesetzt, gepusht ohne Tag). Auftrag des Eigentümers: Die App ist stabil, aber es gibt kein sauberes Konzept für den **Aufbau der einzelnen Seiten** und der **vier Tab-Hauptseiten**; geordnet waren bisher nur Bausteine (Kopf, Karte, Blatt, Startleiste, Tab-Leiste) und einzelne Funktionen. Ziel: eine nutzerfreundliche, sinnvolle Gestaltung aller Seiten, vollständig in **v4.0**. Was Seiten betrifft, die Phase 3 und 4 ohnehin umbauen, fließt gleich in **v3.0** (Phase 1–4) ein.

Umfang: Handy hochkant (360–412 dp, Schrift 1,0–2,0), Handy quer, Erststart. Nicht: Tablet, Wear OS.

Methode: Inventar aller Bildschirme aus Code und Navigation; 121 frische Screenshots (360 dp, Schrift 1,0/1,3/2,0, A54) und die Referenzbilder A54 hoch und quer – für dieses Konzept ausdrücklich angesehen; Recherche (Material 3/Android, NN/g, fünf Vergleichs-Apps); Bewertung jeder Seite durch drei Agenten (Tab-Hauptseiten · Detail, Editor, Vollbild, Blätter, Dialoge · Listen, Lesen, Einstellungen, Logbuch, Erststart, quer); bekannte Befunde aus [2026-11-25-konzept.md](2026-11-25-konzept.md), ISO-Bericht und BACKLOG eingeordnet. Kein Nutzertest; der folgt nach dem 3.0-Umbau (Abschnitt 10).

## 1. Ergebnis in Kürze

1. **Die Seiten sind einzeln gewachsen.** Es gibt drei Gerüste (Tab, Push, Vollbild) und gute Bausteine, aber keine Seitentypen mit Reihenfolge-Regeln. Drei Seiten bauen ihr Gerüst selbst (Meditation, Editor, Logbuch); Kopf-Arten, Einstiegszeilen und Bestätigungen haben je mehrere Formen.
2. **Der erste Bildschirm zeigt oft nicht das Wichtigste.** Im Atmen-Tab steht bei 360 dp und Schrift 1,0 keine Übungskarte ganz im Bild, bei 2,0 keine einzige; nach einer Suche steht das Tagesmuster zwischen Frage und Antwort. In Meins ist die erste Karte angeschnitten. Auf der Detailseite stehen Sekunden dreimal, und nach einer Anpassung widersprechen sie sich.
3. **Querformat ist nicht gestaltet, nur geduldet.** Die Tab-Leiste nimmt rund ein Drittel der Höhe; im Atmen-Tab ist keine Übung sichtbar, der Zeitring der Meditation ist abgeschnitten, auf der Detailseite bleiben bei Schrift 2,0 rund 94 dp Inhalt (S-54).
4. **Manches ist schwer zu finden.** Das Logbuch erscheint nur im aufgeklappten Verlauf; der volle Gesundheitshinweis ist nach dem Wegklicken der Willkommenskarte nirgends mehr; „Über“ nur am Ende der Einstellungen; die Einstellungen sind bei Schrift 1,0 rund sechs, bei 2,0 über zwölf Bildschirme lang.
5. **Gut und zu bewahren:** kein Onboarding, kurze erste Übung, Erlaubnis erst nach der ersten Sitzung, ruhige Vollbild-Übung, Blätter einheitlich, Löschen inline, „Danach in die Stille“, Ende ohne Score. Die Recherche bestätigt diese Linie ausdrücklich (Abschnitt 11).

## 2. Seitentypen

Neun Typen, abgeleitet aus den vorhandenen Gerüsten (`TabListScaffold`, `PushScaffold`, `AppBottomSheet`, `OverlayChrome`). Jede Seite gehört genau einem Typ an; der Typ legt Zonen, Reihenfolge und erlaubte Aktionen fest. Vorschlag für STYLEGUIDE §4.6 mit IDs `SEITE-01` … (Abschnitt 9).

```
Tab-Startseite            Objekt-Detail              Vollbild-Ablauf
┌──────────────────────┐  ┌──────────────────────┐   ┌──────────────────────┐
│ Titel           ⚙    │  │ ‹ Name      ◉ ✎ 🗑   │   │ ˅        Stille  Ton │
├──────────────────────┤  ├──────────────────────┤   │ Name · Runde         │
│ Hauptaufgabe (Inhalt)│  │ Was es ist (1 Zeile) │   │                      │
│ Einstieg „X ›“ (≤1)  │  │ Kurve (einzige Zahl) │   │        ( Kreis )     │
│ Stöbern / Gruppen …  │  │ Wie es geht          │   │                      │
│                      │  │ Sicherheit           │   │ Anleitungszeile      │
│                      │  │ Was passiert · Quellen│  │ [↺]   [ ‖ ]   [■]    │
├──────────────────────┤  ├──────────────────────┤   └──────────────────────┘
│ Tab-Leiste           │  │ Anpassen · 10 min ›  │
└──────────────────────┘  │ [ Starten · ca. 10 ] │
                          └──────────────────────┘
```

| Typ | Seiten | Gerüst | Zonen von oben | Regeln (Kurzform) |
|---|---|---|---|---|
| **Tab-Startseite** | Atmen, Meins, Meditation, Lernen | `TabListScaffold` (Meditation: eigenes, LAYOUT-08) | Kopf (Titel, ⚙) · Hauptaufgabe als Inhalt · höchstens eine Einstiegszeile „Weiter/Zuletzt“ · Stöbern | Erster Eintrag ist Inhalt (ERSTER_KOPF); bei 360 × 640, Schrift 1,0, mit Tab-Leiste steht die Hauptaufgabe ganz im Bild und mindestens ein Ziel ist antippbar; höchstens zwei Ordnungsebenen gleichzeitig; Kopf nur ⚙, ◉ nur wo die Seite selbst eine Übung ist; Farbe in Kopf und Navigation nur mit Bedeutung |
| **Sammlung/Liste** | Kreationen, Tut mir gut, Logbuch, (Gewohnheiten) | `PushScaffold` bzw. `TabListScaffold(PushHeader)` | Kopf (Titel, ≤1 Aktion) · Zeilen | Titel passt bei 1,0 auf 360 dp ohne Laufschrift; eine Zeile = ein Fokus-Stopp (Name, Dauer, Form, ≤2 Aktionen); keine Sekunden; Leerzustand = ein Satz + genau ein Weg weiter; von ihrem Tab aus immer sichtbar verlinkt; Gesammeltes wechselt nie stillschweigend den Ort |
| **Objekt-Detail** | Übung, Muster, Muster des Tages, Programm | `PushScaffold` + `StartBar` | Kopf (Name; ◉ ✎ 🗑) · Was es ist · Form · Wie · Sicherheit · Warum · Quellen · Verwaltung · fest: Einstellzeile + Start | Was → wie → warum; Sicherheit direkt nach der Anleitung; jede Zahl genau einmal und sie folgt der Anpassung; Start immer fest sichtbar; nach dem Start schließt die Seite; Laden zeigt Kopf mit Zurück |
| **Werkzeug** | Muster-Editor, (Meditation einstellen) | `PushScaffold`-Form + `StartBar` | Kopf (Name, Werkzeug-Aktionen) · Bedienfläche · Erklärung · fest: Einstellzeile + Start | Alles Bedienbare ohne Scrollen bis Schrift 1,3; nach dem Start bleibt die Seite; dieselbe Startleiste und dasselbe Blatt wie die Detailseite; Speichern nach MUSTER-14 |
| **Lesen/Lernen** | Atemlehre, Pranayama (künftig „Yoga-Lehre“), Begriffe, Über | `PushScaffold` | Kopf · Einleitung ≤ 2 Zeilen · Abschnitte (klebend, zugeklappt) · Quellen | Kernaussage zuerst; Einleitung nicht doppelt auf zwei Seiten; jede Seite führt zu einer Übung („Spüren mit: … ›“); Lehre als Lehre gekennzeichnet (ohne Phasenfarbe); ab 15 Einträgen Gruppen oder Register |
| **Einstellungen** | Einstellungen, (Stimmen) | `PushScaffold` | Kopf · Übersicht/Sprungziele · Gruppen nach der Frage der Person · Daten und Löschen zuletzt | Nur selten Genutztes; Häufiges am Ort der Wirkung; Gruppen klein, mit klebenden Köpfen; Kataloge (Stimmen) als eigene Seite; ein Schalter steht bei dem, was er steuert |
| **Blatt** | Anpassen, Klang & Stimme, Muster des Tages, Startpunkt, Eintrag | `AppBottomSheet` | Griff · Titel · Inhalt | Nur kurze Nebenoptionen, sofort wirksam, kein Start, keine Karte um Steuerungen; nie gestapelt; Zurück schließt; gleiche Reihe = gleiches Verhalten wie am Ursprungsort; Titel nennt den Gegenstand eindeutig |
| **Vollbild-Ablauf** | Atem-Session, Nachklang, Ende, Meditation | `OverlayChrome` | Overlay-Kopf (˅, Schalter, Aktionen) · Titel · Kreis · Zeile · Steuerleiste | Steuerung fest, schriftunabhängig; Aktionen nur im Overlay-Kopf oder in der Steuerleiste; das Ende fragt einmal und bewertet nicht; jedes Zeichen ist benannt oder steht im Kopf; keine Theorie |
| **Dialog** | Sicherheitshinweis, Name, „Muster speichern?“ | M3 `AlertDialog` | Titel · Text · sicherer Knopf links, Handlung rechts | Nur für Sicherheit vor dem Start, Texteingabe und drohenden stillen Datenverlust; nie für Löschen (inline zweistufig) und nie für Bestätigung (Zustand im Element) |

Die vier Bestätigungsformen sind damit festgeschrieben: Dialog (Sicherheit, Eingabe, Datenverlust) · Blatt (Nebenoptionen) · inline zweistufig (Zerstörendes) · Zustand im Element (◉, „· gespeichert“).

## 3. Inventar und Urteil je Seite

Urteil: **passt** · **schärfen** (Reihenfolge/Details) · **neu ordnen** (Aufbau). Spalte „Release“: wann umgesetzt (Abschnitt 8). Belege: Screenshot-Szene oder Datei:Zeile, ausführlich in den Agentenberichten.

| Seite | Typ | Urteil | Wichtigste Befunde | Release |
|---|---|---|---|---|
| Atmen | Tab-Startseite | schärfen | Keine Karte ganz im ersten Bildschirm (01_atmen); Tagesmuster zwischen Frage und Antwort (01_atmen_suche_treffer, ~230 dp bei 2,0); sechs Einstiege, „Bereich“ doppelt (A5); Sekunden und lange Teaser (A6); quer keine Übung sichtbar | 3.0 |
| Meins | Tab-Startseite | schärfen | Erste Sammlungskarte angeschnitten (13_eigene); Leerzustand ohne Weg zur ersten Übung (13_eigene_leer); drei Navigationsebenen; viel Pink gegen Farbkonzept C; „Logbuch ›“ nur aufgeklappt | 3.0 |
| Meditation | Tab-Startseite (Werkzeug) | hoch passt, quer neu ordnen | Quer Ring abgeschnitten, „Klang & Stimme“ unsichtbar; bei 2,0 halb hinter der Leiste (03_meditation_fein); „Vorher atmen“ im Blatt versteckt (D2, D4); zwei Kopf-Aktionen ohne Abweichung (`MeditationScreen.kt:117`) | 3.0 (Zeile, Teaser), 4.0 (quer) |
| Lernen | Tab-Startseite | neu ordnen | Nur Text-Inhaltsverzeichnis; Kapiteltitel bunt ohne Bedeutung (15_lernen); Programme sind Übungen (L3); Atemlehre und Pranayama doppeln sich (L2) | 3.0 |
| Detail | Objekt-Detail | neu ordnen | Zahlen widersprechen sich nach Anpassung (Dauer-Chip `ExerciseDetailScreen.kt:332` gegen Leiste); Sekunden dreimal; Sicherheit hinter Wirkung und Lehre; Programm-Hinweis am Ende; quer 94 dp (S-54, Ursache: lange Leiste); Laden = leerer Bildschirm (`DetailDestination.kt:85`) | 3.0 (Aufbau, Leiste), 4.0 (quer zweispaltig) |
| Muster-Editor | Werkzeug | schärfen | Blatt „Dauer“ ohne „Danach Stille“, anderes Blatt als auf der Detailseite (W4); Spec sagt noch „Tab-Leiste eingeklappt“ | 3.0 |
| Atem-Session | Vollbild | passt | Beim Warten wirkt ▶ wie „pausiert“ (niedrig) | – |
| Nachklang | Vollbild | passt | Kein Bild in der Test-Matrix | 4.0 (Szene) |
| Ende | Vollbild | schärfen | ◉ wirkt bei Schrift 2,0 wie eine vierte Befinden-Option (09_session_ende_befinden fs200); „Nochmal“ gefüllt statt „Ende“ | 3.0 |
| Meditations-Overlay | Vollbild | passt | Nach einer Übung heißt es „Meditation“ statt „Stille nach …“ (niedrig) | 4.0 |
| Mini-Leisten | Leiste | passt | – | – |
| Kreationen | Liste | passt | Titel bei 2,0 neben „+“ beschnitten | 3.0 |
| Tut mir gut | Liste | passt | Sekundenketten auf den Karten im Tab (A6) | 3.0 |
| Programme & Gewohnheiten | Liste | neu ordnen | Titel schon bei 1,0 beschnitten (17_programme); Übungen gehören nach Atmen (L3); Chip „zum Nachlesen“ sagt nichts | 3.0 |
| Atemlehre | Lesen | schärfen | Einleitung füllt bei 2,0 den ersten Bildschirm; derselbe Einleitungssatz wie Pranayama (L2); fast nur Text (L4) | 3.0 |
| Pranayama | Lesen | schärfen | Einleitung doppelt; zwei Einleitungsebenen | 3.0 |
| Begriffe | Lesen | schärfen | 31 ausgeschriebene Karten ohne Gruppen-Register, „Studienlage“ bei 2,0 über zwei Bildschirme (06_glossar); nur über Lernen; nirgends antippbar (L5); zwei Namen | 3.0 |
| Über | Lesen | schärfen | Nur über das Ende der Einstellungen; voller Gesundheitshinweis fehlt (W8, `strings.xml:10` gegen `:409`) | 3.0 |
| Einstellungen | Einstellungen | neu ordnen | ~6 bzw. >12 Bildschirme, keine Übersicht (05_einstellungen_daten); Stimmen-Katalog längster Block; „Serie“ und „Befinden fragen“ unter Daten; Hinweis „Danach in die Stille“ sechs Zeilen (W4); RESPeRATE offen (S-23) | 4.0 |
| Logbuch | Liste | schärfen | Ab Werk unsichtbar (`LogHistory.kt:129`); Statistik-Karte füllt bei 2,0 den ersten Bildschirm; KDoc nennt alten Einstieg; `LogEntryRow` kein Baustein (S-42) | 3.0 (Einstieg), 4.0 (Rest) |
| Blatt Anpassen / Dauer | Blatt | schärfen | Zwei Namen und zwei Inhalte für dieselbe Startleiste | 3.0 |
| Blatt Klang & Stimme | Blatt | passt | Einstellzeile steht im Inhalt statt in der Startleiste wie bei Detail und Editor | 3.0 |
| Blatt Eintrag | Blatt | schärfen | Nimmt Befinden mit zweitem Tipp zurück, das Ende nicht; Titel ohne Zeitpunkt | 3.0 |
| Blätter Muster des Tages, Startpunkt | Blatt | passt | – | – |
| Dialoge | Dialog | passt | Formen sauber getrennt; als Regel festschreiben | 4.0 (Regel) |

## 4. Zielaufbau der vier Tab-Hauptseiten

**Atmen – „Was tut mir jetzt gut?“** (Canvas: Tafel „Atmen“)
1. Willkommen (erstes Mal) **oder** „Weiter: Resonanz-Atmung · 10 min ›“.
2. „Wie fühlst du dich?“ (Suchpille, Anlass-Chips).
3. Mit Anlass oder Suche: **sofort „Passende Übungen“**, danach „Alle Übungen ›“; das Tagesmuster steht dann am Ende der Treffer. Ohne Anlass: „Muster des Tages ›“, Linie, „Übungen“ mit Filter, Familien. *(Entscheidung S1: ändert DECISIONS 2026-10-30.)*
4. Karten mit Kurve statt Sekunden, Teaser ≤ 95 Zeichen (Phase 4) – damit steht bei 1,0 mindestens eine Karte ganz im Bild.
5. Kein Zustand „Bereich“; „Mehr: … ›“ springt zur Familie. Am Ende die Gruppe „Gewohnheiten“ (Programme).

**Meins – „Was habe ich gemacht, was tut mir gut?“**
1. Woche (zugeklappt) und „Zuletzt geübt“ mit Befinden-Wort; darunter **immer** „Logbuch ›“.
2. Linie, Sammlungen „Tut mir gut | Eigene Kreationen“ (Tut mir gut vorn, wenn befüllt).
3. Kartenhöhe so, dass bei 360 × 640 die erste Karte ganz im Bild steht; Karten mit Kurve statt Sekunden.
4. Leer: ein Satz und „Erste Übung: Resonanz-Atmung ›“. Pink nur beim Start (Farbkonzept C): Wochenpunkte und gewählter Tab tonal.

**Meditation – „Still werden, so lange ich will“**
1. Kopf: Titel, ◉, ⚙ (◉ erlaubt, weil die Seite selbst eine Übung ist; Regel in §4.3).
2. Zeitring.
3. **Startleiste wie bei Detail und Editor:** Einstellzeile „Klang & Stimme · Gong · vorher 3 min atmen ›“ (nennt immer den Ablauf) und Start. *(Entscheidung S5; LAYOUT-08 neu messen.)*
4. Quer: Ring links, rechts Einstellzeile und Start (4.0).

**Lernen – „Verstehen, und dann üben“**
1. Oben „Ein Atemzug“ (Entwurf 1, Körper | Lehre), Körperpunkte antippbar → Thema mit „Spüren mit: … ›“.
2. Karte „Yoga-Lehre“ (Atemlehre und Pranayama zusammengelegt, *Entscheidung S8*), „Woher das Atmen kommt“ (Zeitstrahl), „Begriffe“.
3. „Über Atemkraft ›“ am Ende (Gesundheitshinweis, Datenschutz, Lizenzen).
4. Titel weiß; das Lehre-Kennzeichen ohne Phasenfarbe. Programme wandern nach Atmen.

## 5. Zielaufbau der Detailseite

1. Kopf: Name; ◉ bzw. ✎ 🗑.
2. Eine Zeile: Familie · Studienlage (antippbar) · Charakter. Kein Dauer-Chip – die Dauer steht in der Startleiste.
3. Kurzbeschreibung ohne Sekunden. Bei Programmen hier: „Kein getakteter Ablauf in der App – so geht's im Alltag.“
4. Kurve und Phasenzeile – die einzige Stelle mit Sekunden; sie folgt der Anpassung.
5. „Zuletzt geübt: Di 27.10. · abends · danach ruhiger“.
6. ⚠-Zeile als Verweis: klappt „Hinweise & Sicherheit“ auf und springt hin.
7. Anleitung.
8. Hinweise & Sicherheit (feste Stelle, direkt nach der Anleitung).
9. Was passiert (Körper | Lehre, Figur im Takt, Begriffe antippbar) – ersetzt „Wirkung“ und „Aus der Yoga-Lehre“.
10. Quellen.
11. Duplizieren, vorherige Fassung (nur eigene Muster).
12. Fest: „Anpassen · 6 Runden ›“ (einzeilig nur der Wert; „angepasst“ trägt der Reset-Knopf, die Ansage bleibt vollständig) und „Starten · ca. 8 min“.

Laden: Kopf mit Zurück, Inhalt leer (wie der Editor). Quer (4.0): zwei Spalten ab Breite ≥ 1,5 × Höhe – links fest Zeile 2, Kurve und Startleiste, rechts scrollt der Text.

## 6. Querformat (Handy)

Recherche: Ein Handy quer hat kompakte Höhe (unter 480 dp); zwei Spalten in voller Breite sind dort laut Android-Leitfaden nicht praktikabel, eine Navigation-Rail ist für mittlere Breite empfohlen. Heute gibt es nur eine Ausnahme (`TabBarOpenMinHeight`).

1. **Nach Höhe entscheiden, nicht nach Breite.** Unter 480 dp Höhe gilt das Querformat-Layout.
2. **Navigation:** Navigation-Rail links statt Tab-Leiste unten *(Entscheidung S2)*; in der Tiefe entfällt der Griff.
3. **Kopf und feste Leisten:** Der Kopf klappt beim Scrollen weg; feste Startleisten werden einzeilig. Mindestens 120 dp Inhalt bleiben sichtbar – als Gate geprüft.
4. **Breite begrenzen:** Lesespalte, Suchfeld und Listen höchstens 600 dp, zentriert; nichts über die ganze Breite.
5. **Zwei Spalten nur, wo zwei Dinge zugleich gebraucht werden:** Detail (Form + Start | Text), Editor (Kurve | Werte + Start), Meditation (Ring | Einstellung + Start), Ende (Geschafft | Befinden + Knöpfe). Session bleibt wie heute (Kreis links).
6. **Prüfung:** A54 quer bei Schrift 1,0 und 2,0 und 412 dp in die Test-Matrix (S-58).

## 7. Erststart

Heute schon gut: keine Einführung, 3 Tipps bis zum ersten Atemzug, erste Übung 3 min, Erlaubnis erst nach der ersten Sitzung. Zielbild:

1. **Atmen-Tab:** Karte „Neu hier?“ mit einem Satz, „Resonanz-Atmung · 3 min ›“ und dem Gesundheitshinweis; bei 1,0 stehen Suche und Anlässe sichtbar darunter.
2. **Detailseite → Starten:** kein Dialog, die Kurve atmet vor.
3. **Ende der ersten Sitzung:** Befinden, ◉, Ende. Davor ein Satz, warum Android gleich nach Benachrichtigungen fragt (Pause, Erinnerung) *(Entscheidung S6: ändert die bewusste Entscheidung in `PlaybackHost.kt:397`; Recherche: mit Begründung erteilen Nutzer häufiger)*.
4. **Wiederkehr:** Die Willkommenskarte macht „Weiter: … ›“ Platz. Der volle Gesundheitshinweis bleibt dauerhaft in „Über“ (erreichbar aus Lernen und Einstellungen) – schließt W8.

## 8. Zuordnung 3.0 und 4.0 (seit 2026-11-27: alles in 3.0)

**v3.0 (zusammen mit Phase 3 und 4):** alles, was die ohnehin umgebauten Seiten betrifft.

| Paket | Inhalt | Seiten |
|---|---|---|
| 3.0-A Detail | Aufbau nach Abschnitt 5, Zahlen genau einmal, Sicherheit nach der Anleitung, Programm-Hinweis oben, „Was passiert“, Begriffe antippbar, einzeilige Leiste nur mit Wert (S-54 hochkant), Ladezustand mit Kopf | Detail |
| 3.0-B Lernen | „Ein Atemzug“, Yoga-Lehre zusammengelegt, Einleitungen ≤ 2 Zeilen und einmal, Begriffe gruppiert mit Teaser, Titel weiß, „Über Atemkraft ›“ | Lernen, Atemlehre, Pranayama, Begriffe, Über |
| 3.0-C Atmen | Antwort vor Angebot (S1), Karten mit Kurve, kein „Bereich“, „Gewohnheiten“ am Ende, Anlass „Ankommen“ | Atmen, Programme |
| 3.0-D Meins | Erste Karte ganz im Bild, „Logbuch ›“ immer, Leerzustand mit Weg, Pink nur Start, Karten mit Kurve | Meins, Kreationen, Tut mir gut |
| 3.0-E Starten | Ein Blatt „Anpassen“ (Dauer + Stille) für Detail und Editor; Meditation „Klang & Stimme“ in der Startleiste mit Ablauf im Status (S5); Body-Scan und „Zum Einschlafen“ | Detail, Editor, Meditation |
| 3.0-F Ende & Blätter | ◉ in den Overlay-Kopf (S3), Knöpfe gleichrangig (S4), Eintrag-Blatt wie das Ende und mit Zeitpunkt im Titel | Ende, Logbuch-Eintrag |
| 3.0-G Farbe | Farbkonzept C auf allen Seiten (Pink nur Start; Cyan/Gelb/Koralle für die Atemphasen) | alle |

**v4.0 (Seitenkonzept vollständig):**

| Paket | Inhalt |
|---|---|
| 4.0-A Querformat | Abschnitt 6 vollständig: Rail, einklappender Kopf, Lesebreite, zwei Spalten für Detail, Editor, Meditation, Ende |
| 4.0-B Einstellungen | Neu gliedern nach der Frage der Person (Während der Übung · Meditation · Erinnerung · Logbuch & Befinden · Sicherung · Über), Sprungziele, Stimmen als eigene Seite, Schalter am Ort der Wirkung, RESPeRATE (S-23) |
| 4.0-C Logbuch | Statistik als eine Zeile, `LogEntryRow` als Baustein (S-42) |
| 4.0-D Erststart | Satz vor der Erlaubnisfrage (S6), Nachklang- und Erststart-Szenen in der Test-Matrix |
| 4.0-E Regeln und Gates | §4.6 Seitentypen, Gates aus Abschnitt 9, eigene Gerüste von Meditation, Editor und Logbuch auf die Typ-Gerüste zurückführen oder mit `// Abweichung` begründen |
| 4.0-F Nutzertest | Ergebnisse des Tests nach 3.0 (Abschnitt 10) |
| 4.0-G Kleines | Stille-Overlay-Titel „Stille nach …“, ▶ beim Warten, Benennung „Meins“/„Eigene“ im Code, KDocs |

## 9. Regeln und Prüfungen (Vorschlag STYLEGUIDE §4.6)

- **SEITE-01** Jede Route nennt ihren Seitentyp (Annotation oder Tabelle in `ui/navigation`); das Gerüst passt zum Typ. Prüfung: `check-style` gegen eine Typ-Tabelle.
- **SEITE-02** Erste Bildschirmhöhe: Bei 360 × 640, Schrift 1,0 und mit Tab-Leiste steht die Hauptaufgabe einer Tab-Startseite ganz im Bild (Atmen: eine Karte, Meins: eine Sammlungskarte, Meditation: Ring und Start, Lernen: alle Einstiege). Gate `ERSTER_BILDSCHIRM`.
- **SEITE-03** Mindesthöhe quer: Auf jeder Seite mit fester Leiste bleiben bei Schrift 2,0 quer mindestens 120 dp Inhalt sichtbar. Gate `SICHT` (heute nur gemessen) wird Pflicht.
- **SEITE-04** Jede Zahl genau einmal je Seite; Sekunden nie auf der ersten Ebene einer Liste. Prüfung: Szene „Detail angepasst“ vergleicht Chip-, Leisten- und Kurvenwerte.
- **SEITE-05** Jeder Leer- und Ladezustand hat Kopf, einen Satz und genau einen Weg weiter. Prüfung: Szenen `_leer`/`_laden` je Seite.
- **SEITE-06** Einstiegszeilen „X ›“ (Weiter, Zuletzt, Muster des Tages, Klang & Stimme, Anpassen) sind ein Baustein.
- **SEITE-07** Bestätigungen in genau vier Formen (Abschnitt 2).
- **SEITE-08** Test-Matrix: 412 dp hochkant, A54 quer bei 1,0 und 2,0; jede Seite und jeder Zustand der Tab-Startseiten hat eine Szene (heute fehlen „Weiter“, Nachklang, quer bei 360).

## 10. Nutzertest nach dem 3.0-Umbau (Leitfaden)

3–5 Personen, je 15 Minuten, am A54, laut denken lassen, nichts erklären. Beobachten, nicht bewerten lassen.

1. „Du hast gerade fünf Minuten und bist angespannt. Such dir etwas aus und fang an.“ (Weg über Anlass oder Suche, Tipps bis zum Atmen)
2. „Mach dieselbe Übung morgen wieder – wie findest du sie?“ (Weiter-Zeile, Meins)
3. „Du möchtest nach dem Atmen noch fünf Minuten still sitzen.“ (Anpassen-Blatt, Meditation „Vorher atmen“)
4. „Was passiert bei dieser Übung eigentlich im Körper?“ (Detail „Was passiert“, Begriffe)
5. „Wo siehst du, was du diese Woche gemacht hast?“ (Logbuch)

Festhalten: Wo gezögert wird, was gesucht wird, welche Wörter unklar sind. Ergebnis als `docs/recherche/<Datum>-nutzertest.md`, fließt in 4.0.

## 11. Bestätigt durch die Recherche – bewusst so lassen

- Kein Onboarding, kein Fragebogen, keine Erlaubnis vor dem Nutzen (NN/g Onboarding, Android Onboarding).
- Kein Profil- oder Statistik-Tab; Zahlen erst auf der zweiten Ebene.
- Ende ohne Score und ohne Pflichtabfrage (Gegenbeispiele Calm, Breathwrk, Prana Breath).
- Gesammeltes bleibt an seinem Ort (Insight Timer 2026 hat Lesezeichen versteckt; Bewertung eingebrochen – Drittquelle).
- Player minimal (alle Vergleichs-Apps).
- Evidenz und Sicherheit auf der Detailseite, nicht auf der Startseite.

## 12. Offene Entscheidungen

| # | Frage | Empfehlung |
|---|---|---|
| S1 | Bei Anlass oder Suche: Treffer direkt unter der Frage, Tagesmuster ans Ende der Treffer (ändert DECISIONS 2026-10-30 „an derselben Stelle“) | ja |
| S2 | Querformat: Navigation-Rail links statt Tab-Leiste unten | ja |
| S3 | Ende: ◉ in den Overlay-Kopf statt unter die Befinden-Reihe | ja |
| S4 | Ende: „Nochmal“ und „Ende“ gleichrangig (heute ist „Nochmal“ gefüllt) | „Ende“ gefüllt, „Nochmal“ tonal |
| S5 | Meditation: „Klang & Stimme“ als Einstellzeile in der Startleiste, Status nennt den Ablauf | ja |
| S6 | Erste Sitzung: ein Satz vor der Benachrichtigungs-Frage | ja (4.0) |
| S7 | Einstellungen neu gliedern, Stimmen auf eigene Seite | ja (4.0) |
| S8 | Atemlehre und Pranayama zu einer Seite „Yoga-Lehre“ zusammenlegen | ja |
| S9 | Logbuch-Eintrag: Befinden nicht durch zweiten Tipp abwählen (wie am Ende), stattdessen eigene Zeile „Befinden entfernen“ | ja |
| S10 | Regel „Screenshots nicht ansehen“ für Konzeptarbeit dauerhaft lockern | ja, nur für Konzept- und Gestaltungsarbeit |

**Entschieden am 2026-11-26:** S1 ja (Treffer zuerst, ändert DECISIONS 2026-10-30) · S2 ja (Navigation-Rail quer) · S3 und S4 ja (◉ in den Overlay-Kopf, „Ende“ gefüllt, „Nochmal“ tonal) · S5 ja (Meditation: „Klang & Stimme“ in der Startleiste) · S8 ja, mit Zusatz des Eigentümers: Die bisherigen Seiten Atemlehre und Pranayama bleiben **im Debug-Build** über die Einstellungen erreichbar (Bereich nur im Debug-Build), damit der Eigentümer alle Lehre-Texte vollständig nachlesen kann; im Release ersetzt „Yoga-Lehre“ beide. Offen: S6, S7, S9, S10 (Empfehlungen gelten als Arbeitsstand).

**Entschieden am 2026-11-27:** Der Eigentümer zieht alles in **v3.0** zusammen – das komplette Seitenkonzept wird umgesetzt, auch die bisher als 4.0 geführten Pakete (Querformat, Einstellungen, Logbuch, Erststart, Regeln und Gates, Kleines). Der Nutzertest folgt nach dem Umbau, vor dem Release. Offene Entscheidungen nach Empfehlung: S6 ja (ein Satz vor der Benachrichtigungs-Frage), S7 ja (Einstellungen nach Fragen gegliedert, Stimmen als eigene Seite), S9 ja (umgesetzt in 92cef57), S10 ja (Screenshots dürfen für Konzept- und Gestaltungsarbeit angesehen werden; für Layoutprüfungen bleiben die Gates). Debug-Build bekommt die Kennung `app.atemkraft.debug`, damit er neben der Release-App läuft. Ziel „erste Übung im ersten Bildschirm“ im Atmen-Tab wird nachgeholt.

## Quellen

Agentenberichte vom 2026-11-26 (nicht archiviert, Inhalt hier eingeflossen). Recherche: developer.android.com – Window size classes, Canonical layouts, App orientation and resizability, App bars, Layout and navigation patterns, Onboarding, Settings, Dialog; nngroup.com – Bottom sheets, Mobile app onboarding, Permission requests, Empty states, Progressive disclosure, Accordions on mobile, Modal vs. nonmodal dialogs, Mobile navigation patterns, Inverted pyramid; calm.com/blog/new-look-more-calm; screensdesign.com (Calm, Breathwrk); help.headspace.com („Refreshed Today Tab“, Juni 2026, nur Auszug); mwm.ai (Insight Timer v20.17, Drittquelle); stuff.tv und sova.pitt.edu (Oak); pranabreath.info; support.apple.com (Achtsamkeit). Seiten von m3.material.io ließen sich nicht als Text abrufen; Aussagen nur von dort sind nicht verwendet.
