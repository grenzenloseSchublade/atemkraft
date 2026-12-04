# Atemkraft 3 – Abdeckung: jede Funktion von 2.11 im Atemraum

Stand: 2026-12-01 · Status: **Entwurf** (entscheidet der Eigentümer, GESTALTUNG.md §2).

**Nachtrag 2026-12-02 (Phase 5, P5-4, lokal):** Die Seiten von 2.11 (`ui/home`, `detail`, `patterns`, `session`,
`meditation`, `settings`, `own`, `log`, `learn`, `glossary`, `about`, `atemlehre/YogaLehreScreen`) sind gelöscht. Jede Zeile
dieser Tabelle behält ihren Ort im Atemraum oder ihre Frage; nichts ist ohne Zeile weggefallen. Zwei Zeilen betreffen
gelöschten Code unmittelbar: Nr. 5 (Seite „Programme & Gewohnheiten“, mit `ui/learn` gelöscht, Inhalt über Nr. 132 in
„Alle Übungen“, F11 bleibt offen) und Nr. 47a („Zurücksetzen“ im Editor, mit dem Editor von 2.11 gelöscht; seit 2026-12-04 wieder gebaut, F16
nach Empfehlung). Atemlehre und Pranayama (Nr. 6) bleiben als Code geparkt, bis der Eigentümer über sie entscheidet (Q1, F11).

**Nachtrag 2026-12-02 (gebaut in 3.0, nach den Prüfbefunden zu P5-8):** Die Spalten „Ort in v3“ und „Bemerkung“ zeigen die
Tafeln und Vorschläge, nicht in jeder Zeile den Build. Wo beides auseinandergeht, gilt für 3.0:
Nr. 91 „Von vorne“: gebaut wie 2.11, als leiser Link in der Pause von Atmen und Stille (F7/E-6 offen; der Vorschlag
„entfällt“ ist nicht umgesetzt, damit nichts still wegfällt). Nr. 167: Zeitwähler im Raster von 15 min wie 2.11, nicht
mit freien Minuten (R-3 offen, [v3-einstellungen.md](../spec/v3-einstellungen.md)). Nr. 195 und Nr. 178: Shortcut „Zuletzt“
und Erinnerung öffnen den Raum mit „Zuletzt“, ohne Countdown (E-4 offen). Nr. 161–164: Sekunden, „Als Nächstes“ und Ring
ab Werk an wie 2.11 (E-5/F4 offen). Nr. 128: die gewählte Sammlung (`own_collection`) bleibt gespeichert, Meins liest sie
nicht mehr (Bänder untereinander).

Zweck: Entscheidung 2026-12-01 „v3.0 = alles von heute + Atlas, nichts geht verloren“. Jede Funktion von 2.11 bekommt
einen Ort in der Richtung „Atemraum“ (DECISIONS.md 2026-11-30, [vision.md](vision.md)). Was wegfallen oder sich ändern
würde, steht mit Grund da; was der Eigentümer entscheiden muss, ist als Frage F-n markiert und **nicht** vorentschieden.

Quellen: Bestand 2.11 (Code-Prüfung 2026-12-01, `BESTAND-2.11.md`), gegengeprüft an `ui/navigation/Routes.kt`,
`AppNavGraph.kt`, `data/SettingsRepository.kt` (Schlüssel), `res/values/strings.xml` (528 Texte),
`data/BuiltInExercises.kt`, `AppShortcuts.kt`, `playback/PlaybackService.kt`. Ziel-Orte: Konzept-Tafeln RN-1 … RN-57 in
[tafeln/](tafeln/), nach der Tafel-Runde vom 2026-12-01 an der Zeichnung geprüft. Entscheidungen des Eigentümers vom
2026-12-01 ([DECISIONS.md](../DECISIONS.md)) sind eingetragen; „Vorschlag“ heißt: Die Tafel zeichnet es, entschieden ist es
noch nicht.

Lesehilfe Status:
- **übernommen** – gleiche Funktion, gleiches Verhalten, (neuer) Ort.
- **neu gezeigt** – gleiche Funktion, andere Form (Band statt Karte, Atemfigur statt Kreis …).
- **geändert** – Verhalten oder Umfang ändert sich; Grund steht dabei.
- **entfällt** – nur mit Grund.
- **offen (F-n)** – Ort oder Verbleib hängt an einer Frage an den Eigentümer.
- „Lücke“ im Grund: Der Ort ist eine Tafel, die Funktion ist dort aber noch nicht gezeichnet (Liste unten).

Kürzel der Orte: RN-1 Raum · 2 Wie ist dir · 3 Tafel · 4 Atmen · 5 Stille (mit Nachspüren) · 6 Meins · 7 Wissen ·
8 Körper · 9 Anatomie · 10 Energetik · 11 Einstellungen · 12 Mehr · 13 Alle Übungen · 14 Suche · 15 Tafel voll ·
16 Anpassen · 17 Sicherheit · 18 Countdown · 19 Pause · 20 Halten offen · 21 Ende aktivierend · 22 Minimiert ·
23 Stille einrichten · 24 Klang & Stimme · 25 Stille läuft · 26 Muster des Tages · 27 Editor · 28 Startpunkt ·
29 Logbuch · 30 Eintrag · 31 Muster-Tafel · 32 Erststart · 33 Stimmen · 34 Erinnerung · 35 Sicherung · 36 Über ·
37 Begriffe (Brett) · 38 Yoga-Lehre · 39 Benachrichtigung · 40 Quer · 41 Schrift 2,0 · 42 Leer/Fehler · 43 Ton fehlt ·
44 Tut mir gut · 45 Sitzung-Anatomie · 45a Stille nach dem Atmen · 45b Vorzeitig beendet · 45c Pause · 46 Anlässe ·
47 Gewohnheiten · 48 Studienlage · 49 Box-Atmung · 50 Ton und Welle · 51 Editor-Dialoge · 52 Startpunkt (neues Muster) ·
54 Uhrzeit · 55 Sicherung (Start) · 56 Begriffe · 57 Logbuch leeren. „Fundament“ = ohne eigene Seite, im Ablauf-Kern bzw.
in den Daten.

## Tabelle

| Nr | Bereich | Funktion heute | Ort im Atemraum | Status | Grund bei entfällt/geändert |
|---|---|---|---|---|---|
| 1 | Navigation | 4 Tabs Atmen, Meins, Meditation, Lernen | RN-1 Raum + RN-12 Mehr (Meins, Wissen, Alle Übungen, Einstellungen) | geändert | Entscheidung 2026-11-30: ein Raum ohne Tabs; Meditation → „Lieber nur Stille“, Lernen → Wissen |
| 2 | Navigation | Stapel je Tab, Zurück je Tab | RN-12 Mehr als Schicht; Seiten darunter mit „Zurück zu Mehr“ (RN-6, 7, 11) | geändert | ein Stapel statt vier |
| 3 | Navigation | Tab-Leiste in der Tiefe einklappbar (zeigen/ausblenden) | – | entfällt | keine Tab-Leiste mehr (Entscheidung 2026-11-30) |
| 4 | Navigation | Rail quer (< 480 dp Höhe) | RN-40 Quer | geändert | ohne Tabs kein Rail; „Mehr“ bleibt ein Knopf |
| 5 | Navigation | Seite „Programme & Gewohnheiten“ (Route vorhanden, nirgends verlinkt) | RN-13 Gruppe Gewohnheiten → RN-47 | offen (F11) | heute unerreichbar; Inhalt ist über Nr. 132 abgedeckt |
| 6 | Navigation | Atemlehre und Pranayama (alte Einzelseiten, nur Debug) | RN-38 Kapitel „Vier Phasen“, „Grundregeln“, „Grundlagen“ (Vorschlag in RN-38) | offen (F11) | RN-38 führt beide als Kapitel der Lehre, RN-7 verweist dorthin |
| 7 | Navigation | Mini-Leisten app-weit, Zurück minimiert die laufende Sitzung | RN-22 Minimiert | übernommen | |
| 8 | Navigation | Einstieg aus Benachrichtigung und Shortcut in die laufende Sitzung | RN-39, RN-22 | übernommen | |
| 9 | Raum | Willkommenskarte „Neu hier?“ (Resonanz 3 min, ✕) | RN-32 Erststart | neu gezeigt | der Raum lädt selbst ein; Karte wird Erststart-Zustand |
| 10 | Raum | Gesundheitshinweis in der Willkommenskarte | RN-32 Erststart, dauerhaft RN-36 Über | übernommen | |
| 11 | Raum | „Weiter: <zuletzt geübt> ›“ | RN-1 „Zuletzt“ unter der Form (→ RN-18) | neu gezeigt | Entscheidung 2026-12-01: schneller Weg für Wiederkehrende im Raum; neben dem Vorschlag nach Tageszeit |
| 12 | Raum | „Muster des Tages ›“ auf der Startseite | RN-13 Zeile „Muster des Tages“, RN-6 → RN-26 | offen (F3) | vorne nur Form, „Zuletzt“, „Tut mir gut“ und „Wie ist dir?“; der Einstieg zum Muster des Tages ist noch nicht entschieden |
| 13 | Raum | Übungsliste auf der Startseite | RN-13 Alle Übungen (über Mehr) | neu gezeigt | nicht mehr vorne (Entscheidung 2026-11-30) |
| 14 | Raum | 4 Familien als Abschnitte (Beruhigen, Aktivieren, Ausgleichen, Atem schulen) | RN-13 Register Atemform; Familie als Wort auf RN-3 („Tafel · Ausgleichen“) | offen (F6) | Familienfarbe hat im Look D keinen Platz |
| 15 | Raum | Abschnitt Gewohnheiten | RN-13 Gruppe Gewohnheiten | neu gezeigt | |
| 16 | Raum | Übungskarte: Name, ein Satz, Dauer | RN-2 Band, RN-13 Zeile | neu gezeigt | Band über die volle Breite statt Karte (D) |
| 17 | Raum | Übungskarte: Mini-Kurve | Rhythmuskurve in jeder Übungs- und Musterzeile (RN-13, RN-14, RN-44, RN-46, RN-6, RN-26, RN-28) | neu gezeigt | statische Kurve des echten Musters, 48 × 28, einfarbig, ohne Glut; Übungen ohne Sitzung ohne Kurve (Entscheidung 2026-12-01, KOMP-04) |
| 18 | Raum | Chip „nur gesund & ausgeruht“ | RN-2, RN-13 Warn-Marke (#FF6B8B, Zeichen + Wort), RN-3 | neu gezeigt | |
| 19 | Raum | Chip „zum Nachlesen“ (Programme) | RN-13, RN-3 Tafel ohne „Beginnen“ | neu gezeigt | |
| 20 | Raum | ◉ „Tut mir gut“ auf der Karte | RN-3 Kopf; RN-13 nennt „Tut mir gut“ in der Zeile | geändert | ◉ nur noch auf der Tafel und am Ende (RN-5, RN-21) |
| 21 | Suche | Suchfeld „Wie fühlst du dich?“ | RN-14 Suche (Einstieg aus RN-13) | übernommen | |
| 22 | Suche | Treffer für Alltagswörter, Familien, Namen, Ziffern („478“), Trefferzahl | RN-14 | übernommen | |
| 23 | Suche | Gruppen „Nach Name“ und „Aus dem Yoga“, „Alle zeigen“ (Code, fehlt im Bestand) | RN-14 | übernommen | |
| 24 | Suche | „Yoga“ → „Was ist Pranayama? ›“ | RN-14 → RN-38 | übernommen | |
| 25 | Suche | leer: „Nichts gefunden“ + Hinweis | RN-14, RN-42 | übernommen | |
| 26 | Suche | ignoriert Symptom- und Diagnosewörter | RN-14 (Regel) | übernommen | |
| 27 | Anlässe | 7 Anlass-Chips, entweder–oder | RN-1/RN-2 „Wie ist dir gerade?“ (4 Wörter) + RN-13 Anlässe (alle 7) → RN-46 | geändert | Entscheidung 2026-12-01: die vier Befinden-Wörter bleiben im Raum, die sieben Anlässe stehen unter „Alle Übungen“ |
| 28 | Anlässe | Begründungssatz je Anlass | RN-2 „Für jetzt: ein langer, ruhiger Ausatem.“ | neu gezeigt | |
| 29 | Anlässe | Empfehlungen je Anlass | RN-2 Bänder mit Studienlage | neu gezeigt | |
| 30 | Anlässe | ⚠-Zeile bei Intensivem, Untergruppe „Kräftig“ | RN-2/RN-13/RN-14 Warnzeile, Untergruppe „Kräftig“ | übernommen | |
| 31 | Anlässe | „Mehr: <Familie> ›“, „Alle Übungen“ | RN-2 „Alle Übungen“ → RN-13 | neu gezeigt | |
| 32 | Filter | Bis 3 min, Ohne Halten, Aus dem Yoga (UND, Trefferzahl) | RN-13 → RN-14 #bis3, #filter | übernommen | |
| 33 | Filter | leer: „Keine Übung passt zu allen Filtern“ + „Filter zurücksetzen“ | RN-42 „Filter leer“ (#filter-leer) | übernommen | mit den eingebauten Übungen passt immer Bhramari; leer erst nach einer Anpassung |
| 34 | Muster des Tages | Blatt mit Karte, Tipp → Tafel | RN-26 → RN-3 | übernommen | |
| 35 | Muster des Tages | ↻ neu würfeln | RN-26 | übernommen | |
| 36 | Muster des Tages | ◉ in Meins speichern | RN-26 → RN-6 Eigene Muster | übernommen | |
| 37 | Muster des Tages | „Selbst gestalten ›“ → Editor | RN-26 → RN-27 | übernommen | |
| 38 | Muster des Tages | 5 Stile (z. B. „sanft aktivierend“), Leitplanken, je Tag fest | RN-26 | übernommen | |
| 39 | Muster des Tages | „Als eigenes Muster anpassen“ auf der Tafel des Tagesmusters (Code) | RN-31 → RN-27 | übernommen | |
| 40 | Editor | 2–12 Phasen Ein/Halten/Aus, je 1–30 s | RN-27 | übernommen | |
| 41 | Editor | Infozeile Atemzüge/min, s je Atemzug | RN-27 | übernommen | |
| 42 | Editor | Kurve mit Griffen ziehen (voll/leer, Sekundenband) | RN-27 | übernommen | |
| 43 | Editor | Werkzeugleiste: Stepper, + Ein/+ Halten/+ Aus, Löschen | RN-27 | übernommen | |
| 44 | Editor | Ablauf-Liste („n von 12 Phasen“) | RN-27 | übernommen | |
| 45 | Editor | Warnkarte „intensiv“ (Halten > 10 s voll/> 8 s leer, > 20/min) | RN-27, Regeln RN-17 | übernommen | |
| 46 | Editor | „Aus der Yoga-Lehre“, „<Muster> in der Yoga-Lehre ›“ | RN-27 → RN-38 | übernommen | |
| 47 | Editor | Startleiste mit Dauer | RN-27 | übernommen | |
| 47a | Editor | „Zurücksetzen“ auf den Stand beim Öffnen (2.11 in der Startleiste) | – | gebaut 2026-12-04 (F16) | ↺ im Kopf des Editors mit Nachfrage „Wie beim Öffnen?“ und „Rückgängig“; Ablauf, Dauer und Name, die Vorfassung von vor dem Öffnen bleibt; Vorgabe nach Empfehlung ([v3-editor.md](../spec/v3-editor.md#zurücksetzen-f16-2026-12-04)) |
| 48 | Editor | Vorschau mit Ton (abspielen, anhalten, Ton) | RN-27 in der gewählten Atemfigur | neu gezeigt | Atemfigur statt Kreis (Standard Glut-Welle = der Kreis ganz nah, nur sein oberer Bogen) |
| 49 | Editor | Startpunkte 4·6, Box, 4-7-8, Seufzer, Viloma I, Wechsel | RN-28 Startpunkt | übernommen | |
| 50 | Editor | Umbenennen (≤ 80 Zeichen, „Fertig“) | RN-27 | übernommen | |
| 51 | Editor | Dialog „Muster speichern?“ Speichern/Verwerfen | RN-27 | übernommen | |
| 52 | Editor | Neu = Diskette; Bearbeiten = Auto-Speichern 800 ms + Vorfassung | RN-27, RN-31 | übernommen | |
| 53 | Editor | Ansagen für Vorleser (Phase eingefügt/entfernt, „nicht mehr intensiv“) | RN-27 | übernommen | |
| 54 | Tafel | Kopf: ◉ Tut mir gut | RN-3 Kopf | übernommen | |
| 55 | Tafel | ✎ Bearbeiten (eigene, generierte) | RN-31 Muster-Tafel | übernommen | |
| 56 | Tafel | Löschen zweistufig | RN-31 | übernommen | |
| 57 | Tafel | Meta: Familie | RN-3 „Tafel · Ausgleichen“ | offen (F6) | nur Wort, keine Farbe |
| 58 | Tafel | Studienlage-Chip → Blatt Studienlage | RN-3 Abschnitt Studienlage (Stufe + Quelle) → RN-7 „Wie sicher ist das Wissen?“ | neu gezeigt | |
| 59 | Tafel | Vorsicht-Chip, ⚠-Zeile → „Hinweise & Sicherheit“ | RN-3 → RN-17 | übernommen | |
| 60 | Tafel | Charakter (ruhig/intensiv) | RN-3; „intensiv“ als Warn-Marke (RN-13, RN-17) | offen (F6) | „ruhig“ steht in RN-3 nicht da; Charakter nur als Wort hängt an E-2/F6 |
| 61 | Tafel | Kurzbeschreibung | RN-3 Kopf („Wechselatmung“) | neu gezeigt | |
| 62 | Tafel | Rhythmuskurve mit laufendem Punkt, „Zu Beginn jeder Runde: …“ | RN-3 Mechanik (Kurve im echten Takt, Sekunden an der Achse), RN-15 | neu gezeigt | |
| 63 | Tafel | Runden und Dauer | RN-3 Mechanik („Eine Runde: 22 s … 15 Runden“) | neu gezeigt | |
| 64 | Tafel | „Zuletzt geübt: …“ | RN-3 | übernommen | |
| 65 | Tafel | Programme: Hinweis „kein getakteter Ablauf“ | RN-3 Tafel ohne „Beginnen“ | übernommen | |
| 66 | Tafel | Aufklapper Anleitung | RN-3/RN-15 Abschnitt „So geht’s“ | übernommen | nie während des Atmens (Regel 4); RN-15 in Worten, ohne Sekunden |
| 67 | Tafel | Aufklapper Hinweise & Sicherheit | RN-3 → RN-17 | übernommen | |
| 68 | Tafel | Was passiert, Sicht Körper | RN-3 Mechanik + „Am Körper“ → RN-8, RN-9 | neu gezeigt | |
| 69 | Tafel | Was passiert, Sicht Lehre | RN-3 Lehre-Teil (◇, Lehre-Farbe) → RN-10 | neu gezeigt | |
| 70 | Tafel | Atemfigur (Oberkörper-Skizze ein/halten/aus) | RN-9 Anatomie (Zwerchfell-Zeichnung) | neu gezeigt | |
| 71 | Tafel | Begriffe als Links → Begriff-Blatt, „Alle Begriffe“ | RN-3 „Siehe auch“ → RN-37 | neu gezeigt | |
| 72 | Tafel | Quellen als Liste je Übung | RN-3 Quelle an jeder Aussage, Gesamtliste RN-15 | geändert | Quelle steht an Studienlage und Lehre, die Gesamtliste unten auf der Tafel (RN-3, RN-15) |
| 73 | Tafel | Duplizieren | RN-31 | übernommen | |
| 74 | Tafel | Vorfassung wiederherstellen | RN-31 | übernommen | |
| 75 | Tafel | Startleiste „Starten · ca. X min“ | RN-3 „Beginnen · 5,5 min“ | übernommen | |
| 76 | Tafel | Startleiste „Anpassen · … ›“ + ↺ Zurücksetzen | RN-3 → RN-16 #nadi (Anpassen · 5,5 min · ohne Stille, ↺) | übernommen | |
| 77 | Anpassen | Dauer bzw. Runden | RN-16 | übernommen | |
| 78 | Anpassen | „Danach Stille“ aus/1–60 min | RN-16 | übernommen | |
| 79 | Anpassen | Phasen anpassen, je Übung gespeichert (iv_<id>_…) | RN-16 | übernommen | |
| 80 | Übung läuft | Kopf: minimieren | RN-4 → RN-22 | übernommen | |
| 81 | Übung läuft | Kopf: Umschalter „Danach in die Stille“ | RN-4 „danach Stille“ + „In die Stille“; Umschalter in der Pause RN-19 | offen (F8) | RN-4 zeigt den Sprung „jetzt in die Stille“, RN-19 stellt „Danach in die Stille“ um (Vorschlag) |
| 82 | Übung läuft | Kopf: Ton an/aus | RN-4 Kopf „Ton“, RN-43 „Ton pausiert“ | offen (F8) | RN-4 zeigt den Ton-Knopf im Kopf wieder (Vorschlag) |
| 83 | Übung läuft | „Name · Runde x von y“ | RN-4 Name; Runde per „Wo bin ich?“ | offen (F4) | RN-4 zeigt keine Zahlen; RN-11 schlägt „Zahlen beim Atmen“ als Schalter vor (ab Werk aus) |
| 84 | Übung läuft | Kreis mit Phasenwort | RN-4 Atemfigur + Phasenwort (live) | neu gezeigt | Atemfigur nach Einstellung; Standard Glut-Welle: der Atemkreis von heute ganz nah, nur sein oberer Bogen über die volle Breite |
| 85 | Übung läuft | Sekunden im Kreis | RN-4: keine Sekunden; „Wo bin ich?“ | offen (F4) | RN-11 „Zahlen beim Atmen“ (Vorschlag, ab Werk aus) |
| 86 | Übung läuft | Leitsatz | RN-4 Hinweis („durch die Nase, ohne Eile“) | übernommen | |
| 87 | Übung läuft | „Als Nächstes“ | RN-19 Pause „Als Nächstes: aus“ | offen (F4) | nur in der Pause (Vorschlag) |
| 88 | Übung läuft | Fortschrittsring | RN-11 „Fortschritt als Ring“ | offen (F4) | Vorschlag, ab Werk aus; die Atemfigur selbst (Glut-Welle, Lichtkiesel) zeigt keinen Fortschritt und keinen Zeiger |
| 89 | Übung läuft | Phasenwörter halten voll/leer, „noch ein“ (Nachatmen), „locker“ | RN-4 Phasenwort | übernommen | RN-4 nennt nur ein/halten/aus – ergänzen |
| 90 | Übung läuft | Pause/Weiter, auch Tipp auf den Kreis | RN-4 „Pause · tippen“, RN-19 Pause | übernommen | |
| 91 | Übung läuft | Von vorne | RN-19 Pause | offen (F7) | RN-19: entfällt (Vorschlag nach E-6), „Nochmal“ am Ende |
| 92 | Übung läuft | Beenden | RN-4, RN-19, RN-43, RN-45c Kachel „Beenden“ → RN-45b | übernommen | immer erreichbar, auch bei „Beim Atmen dunkel“ (RN-19 #dunkel; Entscheidung 2026-12-01) |
| 93 | Übung läuft | Countdown 3 s „Gleich geht’s los“ | RN-18 Countdown | übernommen | |
| 94 | Übung läuft | Warten auf dich (offene Phase, „Tippen, wenn du weiteratmen willst“) | RN-20 Halten offen | übernommen | |
| 95 | Übung läuft | Ruhe-Ansicht nach 5 s (Leisten weg) | RN-19 #ruhe, #dunkel; RN-11 „Beim Atmen dunkel“ | geändert | „Beim Atmen dunkel“ ab Werk aus (Entscheidung 2026-12-01); eingeschaltet wird der Bildschirm schwarz, „Beenden“ bleibt leise sichtbar |
| 96 | Übung läuft | Nachklang 18 s, „überspringen“ | RN-21 #nachklang; Schalter RN-11 „Nachklang am Ende“ | offen (F15) | RN-21 zeichnet ihn als Vorschlag, RN-11 den Schalter (an wie in 2.11) |
| 97 | Übung läuft | Sicherheitsdialog „Intensive Übung“ je Übung („Verstanden, starten“/„Abbrechen“) | RN-17 Sicherheit | übernommen | |
| 98 | Stille | Meditation als eigener Einstieg (Tab) | RN-1 „Lieber nur Stille“ → RN-23 | geändert | kein Tab (Entscheidung 2026-11-30) |
| 99 | Stille | Zeitring 1–60 min, 5-min-Raster | RN-23 Stille einrichten | übernommen | |
| 100 | Stille | ∞ offen (zählt hoch) | RN-23 | übernommen | |
| 101 | Stille | Feinwahl ±1 min am Ring (Code, fehlt im Bestand) | RN-23 | übernommen | |
| 102 | Stille | Gong aus/Start & Ende/alle 3, 5, 10, 15 min | RN-24 Klang & Stimme | übernommen | |
| 103 | Stille | Anleitung aus/Stille/Body-Scan (15 Sätze) | RN-24 | übernommen | |
| 104 | Stille | Vorher atmen (aus/1–10 min Resonanz) | RN-24 | übernommen | |
| 105 | Stille | Ende mit Gong/Zum Einschlafen | RN-24 | übernommen | |
| 106 | Stille | „Stimme laden ›“ | RN-24 → RN-33 | übernommen | |
| 107 | Stille | Gong-Vorschau | RN-24 | übernommen | |
| 108 | Stille | Atmen → Stille als ein Ablauf | RN-4 → RN-45a → RN-5 | übernommen | |
| 109 | Stille | ein Eintrag „X → Stille“ | RN-6/RN-29 „Resonanz-Atmung, dann Stille“ | neu gezeigt | |
| 110 | Stille | Overlay: Ring, Zeit, Pause, Ende | RN-25 Stille läuft, RN-45a | neu gezeigt | Atemfigur „Stille“ statt Ring; Zeit als Vorschlag (RN-45a „3:12 verbleibend“, RN-11 „Zeit in der Stille“, ab Werk aus) |
| 111 | Stille | Meditation unter „Tut mir gut“ markierbar (Code) | RN-6 Tut mir gut | übernommen | RN-6 „Stille · 20 min“ |
| 112 | Stille | Weg „Einstellungen › Meditation“ aus dem Tab | RN-24 | geändert | Einstellungen der Stille an einem Ort |
| 113 | Ende | „✓ Geschafft“ | RN-5 („Der Gong ist verklungen.“) | offen (F15) | RN-5, RN-21 und RN-45b sagen, was zu Ende ging, ohne Leistungswort |
| 114 | Ende | „Spür kurz nach, wie es dir geht.“ | RN-5 „Wie ist dir jetzt?“ | neu gezeigt | |
| 115 | Ende | Befinden ruhiger/wie vorher/unruhiger | RN-5 | übernommen | |
| 116 | Ende | bei Aktivierenden wacher/wie vorher/müder | RN-21 Ende aktivierend | übernommen | |
| 117 | Ende | Nochmal | RN-5, RN-21, RN-45b „Nochmal“ und „Anpassen“ | offen (F7) | gezeichnet nach der Empfehlung zu E-6 |
| 118 | Ende | Ende | RN-5 „Zurück in den Raum“ | neu gezeigt | |
| 119 | Ende | ◉ und Ton im Kopf der Ende-Seite | RN-5, RN-21, RN-45b Kopf „Ton · Name · ◉“ | offen (F8) | gezeichnet nach der Empfehlung (E-7) |
| 120 | Ende | einmaliger Hinweis „nur auf dem Gerät“ | RN-5 „Kommt so ins Logbuch, nur auf diesem Gerät.“ | übernommen | |
| 121 | Ende | Eintrag: auslaufend immer, vorzeitig ab 1 min; Stille ab 1 min | Fundament (Ablauf-Kern) | übernommen | Stille unter 1 min nach dem Atmen zählt nicht mit (Kern, Bilanz = Logbuch-Zeit) |
| 122 | Ende | Benachrichtigungs-Erlaubnis einmal nach der ersten Sitzung | RN-32, RN-39 | übernommen | |
| 123 | Meins | Woche mit Punkten und Minuten | RN-6 „Letzte sieben Tage“ | übernommen | schlichte Punkte je Sitzung, Strich für Tage ohne Übung; keine Figur, kein Kiesel (KOMP-04) |
| 124 | Meins | aufklappbar auf 4 Wochen | RN-6 „Vier Wochen“ | übernommen | Punkte wie in der Woche |
| 125 | Meins | „Zuletzt geübt“ | RN-6 Abschnitt Logbuch | neu gezeigt | |
| 126 | Meins | „Logbuch ›“ | RN-6 „Ganzes Logbuch“ → RN-29 | übernommen | |
| 127 | Meins | Serie „N Tage in Folge“ | RN-6 zeigt „An sechs Tagen, zusammen 65 min.“ | offen (F1) | Vision: „nie Serien“; 2.12 ab Werk aus (Entscheidung 2026-12-01, f695ab7); Streichen in v3 offen (E-3) |
| 128 | Meins | Sammlungen „Eigene Kreationen · Tut mir gut“ als Karten-Pager | RN-6 Abschnitte untereinander | neu gezeigt | Bänder statt Pager (D) |
| 129 | Meins | „+ Neu“ | RN-6 „Neues Muster“ → RN-52 Startpunkt → RN-27 | übernommen | |
| 130 | Meins | Listen-Seiten Eigene Kreationen, Tut mir gut („Alle n“) | RN-6 zeigt alle Markierungen (Prototyp-Daten: drei); ab sieben klappt „Alle n zeigen“ an Ort und Stelle auf | offen (F9) | Vorschlag in RN-6; eigene Listen-Seiten entfallen dann |
| 131 | Meins | Einstieg Sicherung | RN-6 „Als Datei sichern“ → RN-55b (Sicherung, Zurück nach Meins) → RN-35 | neu gezeigt | |
| 132 | Gewohnheiten | Nasenatmung, Buteyko, SKY als Lese-Seiten ohne Startleiste | RN-3 Tafel ohne „Beginnen“, über RN-13 | neu gezeigt | |
| 133 | Logbuch | Gruppen Heute, Gestern, Letzte 7 Tage, Monate | RN-29 | übernommen | |
| 134 | Logbuch | Zeile → Tafel der Übung | RN-29 → RN-30 „Übung öffnen“ → Tafel | übernommen | |
| 135 | Logbuch | Eintrag-Blatt: Befinden setzen, ändern, entfernen | RN-30 Eintrag | übernommen | |
| 136 | Logbuch | Eintrag löschen (zweistufig), „Übung öffnen“ | RN-30 | übernommen | |
| 137 | Lernen | „Ein Atemzug“: Figur mit Sicht Körper/Lehre | RN-8 Körper, Schalter Anatomie/Energetik | neu gezeigt | |
| 138 | Lernen | Punkte Nase, Lunge, Zwerchfell, Herz | RN-8 Zonen Nase & Hals, Brust & Zwerchfell, Bauch; Herz in RN-7 „Der Körper beim Atmen“ | geändert | drei Zonen statt vier Punkte (Entscheidung 2026-11-30 „zuerst drei Zonen“) |
| 139 | Lernen | „Spüren mit: <Übung> ›“ | RN-8 „Spüren“ + „Setzt hier an“ | neu gezeigt | |
| 140 | Lernen | „Mehr in der Yoga-Lehre ›“ | RN-10 → RN-38 | übernommen | |
| 141 | Lernen | Yoga-Lehre: vier Phasen | RN-38 | übernommen | |
| 142 | Lernen | fünf *vāyus* mit interaktiver Figur | RN-10 Energetik, RN-38 | neu gezeigt | |
| 143 | Lernen | Grundregeln, Grundlagen | RN-38 | übernommen | |
| 144 | Lernen | Techniken mit „Üben ›“ | RN-38 → RN-3 | übernommen | |
| 145 | Lernen | Die Muster (mit Link Muster des Tages) | RN-38 → RN-26 | übernommen | |
| 146 | Lernen | Weitere Einflüsse, Quellen der Lehre | RN-38 | übernommen | |
| 147 | Lernen | Zeitstrahl „Woher das Atmen kommt“ (5 Punkte) | RN-38 „Woher das Atmen kommt · Lehre und Forschung“ | offen (F10) | Vorschlag in RN-38 (objekte.md O4) |
| 148 | Lernen | Begriffe: 31 in 2 Gruppen, aufklappbar | RN-56 Begriffe (aus RN-7, RN-36, RN-38), RN-37 Brett | übernommen | |
| 149 | Lernen | Begriff-Blatt aus der Tafel | RN-37 | übernommen | |
| 150 | Lernen | Blatt Studienlage (drei Stufen) | RN-7 „Wie sicher ist das Wissen?“ | übernommen | |
| 151 | Lernen | „Über Atemkraft ›“ (Gesundheitshinweis, Datenschutz, Lizenzen) | RN-12 und RN-11 → RN-36 | übernommen | |
| 152 | Einstellungen | Lautstärke leise/mittel/laut | RN-50 Ton und Welle (aus RN-11 und RN-24) | übernommen | |
| 153 | Einstellungen | Gong-Nachhall kurz/lang | RN-24 → RN-50 #stille | übernommen | |
| 154 | Einstellungen | Ton aus/Töne/Dauerton + „Wie funktioniert das?“ | RN-11 → RN-50 Ton und Welle | neu gezeigt | „Wie funktioniert das?“ im Blatt |
| 155 | Einstellungen | Wechsel betonen sanft/mittel/stärker | RN-50 | übernommen | |
| 156 | Einstellungen | Phasen ansagen | RN-11 „Führen mit Stimme“ | neu gezeigt | |
| 157 | Einstellungen | Vibration (Impuls je Wechsel, Standard an) | RN-50 Vibration als Impuls oder Welle | offen (F5) | RN-50 zeigt beide (Vorschlag) |
| 158 | Einstellungen | Vibration als Welle | RN-11 „Welle“ | neu gezeigt | |
| 159 | Einstellungen | Danach in die Stille (Startwert) | RN-11 „Was gilt für jede Übung?“, je Übung RN-16 | übernommen | |
| 160 | Einstellungen | Sicherheitshinweis immer zeigen | RN-11, RN-17 | übernommen | |
| 161 | Einstellungen | Anzeige: automatisch ausblenden | RN-11 „Knöpfe ausblenden“ (an, auch in der Stille); daneben „Beim Atmen dunkel“ | offen (F4) | Vorschlag wie 2.11; „Beim Atmen dunkel“ ab Werk aus (Entscheidung 2026-12-01); siehe Nr. 95 |
| 162 | Einstellungen | Anzeige: Fortschrittsring, Sekunden im Kreis, Nächste Phase | RN-11 „Fortschritt als Ring“, „Zahlen beim Atmen“ | offen (F4) | Vorschlag, ab Werk aus; RN-4 zeigt nichts davon |
| 163 | Einstellungen | Anzeige: Nachklang | RN-11 „Nachklang am Ende“, RN-21 #nachklang | offen (F15) | Vorschlag, an wie in 2.11 |
| 164 | Einstellungen | Meditation: ausblenden, Ring, Zeit | RN-11 „Knöpfe ausblenden“ und „Fortschritt als Ring“ (gelten auch in der Stille), „Zeit in der Stille“ | offen (F4) | Vorschlag: Ausblenden an, Ring und Zeit ab Werk aus |
| 165 | Einstellungen | Stimme der Sprachanleitung › | RN-33 Stimmen | übernommen | |
| 166 | Einstellungen | Erinnerung an/aus | RN-11 „Erinnerung“ → RN-34 | übernommen | ab Werk aus |
| 167 | Einstellungen | Uhrzeit (15-min-Schritte), Tage Mo–So, Hinweis „blockiert“ | RN-34 Erinnerung → RN-54 Zeitwähler; Hinweis RN-42 „Benachrichtigungen aus“ | geändert | Zeitwähler mit freien Minuten statt 15-min-Schritten (AB-23, KL-8); „etwa zur gewählten Zeit“ |
| 168 | Einstellungen | Befinden am Ende fragen | RN-11 | übernommen | |
| 169 | Einstellungen | Serie zeigen | – (RN-11 ohne „Serie zeigen“, Entwurfsnotiz: fehlt, solange E-3 offen ist) | offen (F1) | hängt an Nr. 127; 2.12 ab Werk aus |
| 170 | Einstellungen | Logbuch leeren (zweistufig) | RN-11 → RN-57, auch RN-29 | übernommen | fragt erst nach, mit Weg zur Sicherung |
| 171 | Einstellungen | Sicherung | RN-11 „Sicherung“ → RN-55 → RN-35 | übernommen | |
| 172 | Einstellungen | Hinweis „Einstellungen wurden zurückgesetzt“ | RN-42 | übernommen | |
| 173 | Stimmen | Herkunftssatz; je Stimme Geschlecht, Qualität, MB, „nur nicht kommerziell“ | RN-33 | übernommen | |
| 174 | Stimmen | Hörprobe, Laden, Abbrechen, Wählen, Löschen | RN-33 | übernommen | |
| 175 | Stimmen | Fortschritt vorbereiten/laden/entpacken | RN-33 | übernommen | |
| 176 | Stimmen | Fehler kein Netz, zu wenig Speicher, beschädigt | RN-33, RN-42 | übernommen | |
| 177 | Stimmen | ohne Stimme Systemstimme; „Keine deutsche Sprachausgabe“ | RN-33, RN-42 | übernommen | |
| 178 | Benachrichtigung | Erinnerung „Zeit für ein paar Atemzüge?“ → zuletzt geübte Übung | RN-39, RN-34: öffnet den Raum mit „Zuletzt“ | geändert | Raum statt Detailseite (KL-1, E-4); still während einer Sitzung |
| 179 | Benachrichtigung | Sitzung läuft (Sperrbildschirm ohne Übungsname), Restzeit, Pause/Weiter, Beenden | RN-39 | übernommen | bei Pause und offenem Halten „Weiter“ (KL-14) |
| 180 | Benachrichtigung | MediaSession (Kopfhörertaste) | Fundament (PlaybackService) | übernommen | Kopfhörertaste = „Weiter“ im offenen Halten (RN-20, RN-45) |
| 181 | Sicherung | Export JSON (Kreationen, Logbuch mit Befinden, Markierungen, Einstellungen, Anpassungen) | RN-55 → RN-35 #ok | übernommen | neue Felder: F12; Hinweis „nicht verschlüsselt“ |
| 182 | Sicherung | Import: Vorschau „In der Datei“, „Einstellungen ersetzen“, Übernehmen/Abbrechen, „✓ n neu · m vorhanden“ | RN-55 → RN-35 #vorschau | übernommen | |
| 183 | Sicherung | Import-Fehler (keine Sicherung, zu groß, nichts, übersprungen, abgeschnitten, Lese-/Schreibfehler) | RN-35 #fehler, RN-42 | übernommen | |
| 184 | Sicherung | „Beim Handywechsel?“ | RN-35 | übernommen | |
| 185 | Sicherung | kein Auto-Backup | Fundament (Manifest) | übernommen | |
| 186 | Über | Version, Beschreibung, Gesundheitshinweis und Haftung | RN-36 | übernommen | |
| 187 | Über | Quellcode, Datenschutzerklärung, Lizenzen (zu, mit Stimmen und eSpeak NG) | RN-36 | übernommen | |
| 188 | Über | letzter Hintergrundfehler; „Kein Browser gefunden“ | RN-36, RN-42 | übernommen | |
| 189 | Erststart | kein Onboarding | RN-32 | übernommen | |
| 190 | Erststart | einmaliger Befinden-Hinweis | RN-5 | übernommen | |
| 191 | Quer/Schrift | Kopf klappt weg, Inhalt ≤ 600 dp mittig, Startleiste kompakt | RN-40 Quer | übernommen | |
| 192 | Quer/Schrift | Schrift 1,0–2,0 ohne Wortbruch | RN-41 Schrift 2,0 | übernommen | |
| 193 | Shortcuts | statisch „Resonanz-Atmung“ | Launcher → Raum mit Resonanz als Form (RN-39) | übernommen | |
| 194 | Shortcuts | statisch „Meditation“ | Launcher → RN-23 Stille einrichten (RN-39) | offen (F14) | Atemraum sagt „Stille“ |
| 195 | Shortcuts | dynamisch „Zuletzt: X“ | Launcher → RN-18 Countdown (RN-39) | geändert | beginnt wie „Zuletzt“ im Raum, mit Countdown (KL-1) |
| 196 | Medien | Audiofokus mit Ducking, Kopfhörer ab = stumm, Wakelock | Fundament | übernommen | dazu Tonverlust spürbar: RN-43, Kern `Active.soundLoss` (Entscheidung 2026-12-01) |
| 197 | Medien | Töne, Dauerton, Haptik mit Atemwelle, Phasenstimme (Piper, 6 Stimmen) | Fundament (cue), Wahl RN-11/RN-24 | übernommen | |
| 198 | Leer/Fehler | Meins leer, Tut mir gut leer, Verlauf leer („Erste Übung: …“), „Noch keine Sitzung“ | RN-42 | übernommen | |
| 199 | Leer/Fehler | fehlendes Muster → zurück | RN-42 „Muster fehlt“ mit „Zuletzt“, Fundament | übernommen | |
| 200 | Inhalt | 20 Übungen: Resonanz-Atmung, Cyclic Sighing, Physiological Sigh, 4-7-8, Bhramari, Zwerchfellatmung, Sitali, Ujjayi, Wim Hof, Feueratmung, Viloma I, Dirgha, Viloma II, Box-Atmung, Nadi Shodhana, SKY, Lippenbremse, Atmen im Gehen, Buteyko, Nasenatmung | RN-13/RN-14 A–Z; Tafeln RN-3, RN-15, RN-17, RN-47, RN-49, im Prototyp sonst die Tafel der Zone | übernommen | |
| 201 | Daten | Room v8 (log_entries, saved_patterns mit Vorfassung), DataStore (38 aktive Schlüssel + iv_<id>_…) | Fundament (Migration, Phase-1-Dokument) | übernommen | |

## Neu im Atemraum (ohne Vorgänger in 2.11)

| Nr | Neu | Ort | Hinweis |
|---|---|---|---|
| N1 | Vorschlag beim Öffnen nach Tageszeit, erklärt („Am Abend schlagen wir Ruhiges vor.“) | RN-1 | aus B, ohne Soll |
| N2 | Atemfigur als Einstellung: Glut-Welle (Standard, neu als Kreisbogen: der Atemkreis von heute ganz nah), Lichtkiesel, Kurve mit Stift. Die Figur steht nur, wo geatmet wird | RN-11, RN-Atemfigur | neues gespeichertes Feld (F12), Standard `EMBER_WAVE` (Glut-Welle); Entscheidung 2026-12-01 |
| N3 | „Beim Atmen dunkel“ (nach 5 s schwarz) | RN-11, RN-19 #dunkel | ab Werk aus (Entscheidung 2026-12-01); „Beenden“ bleibt leise sichtbar; gespeichert (F12) |
| N4 | Gesten beim Atmen (tippen, lang drücken, wischen), jede auch als Knopf | RN-4, RN-11 | gespeichert (F12) |
| N5 | „Wo bin ich?“ sagt Phase und Restzeit | RN-4 | ersetzt Zahlen (F4) |
| N6 | „Bewegung reduzieren“ in der App | RN-11 | gespeichert; Systemeinstellung zusätzlich beachten |
| N7 | Befinden vorher („Vorhin: angespannt“, aus „Wie ist dir gerade?“) | RN-2, RN-5, RN-6 | neues Feld am Eintrag (F12, SEC-PRIV-04) |
| N8 | Befinden per Körperzone (Kopf, Brust, Bauch) | RN-5, RN-6 („gespürt im Bauch“) | neues Feld am Eintrag (F12) |
| N9 | Studienlage mit Quelle an jeder Aussage; Studienlage in der Übungszeile | RN-2, RN-3 | |
| N10 | Körperfigur mit drei Zonen, Schichten Anatomie und Energetik (*nāḍīs*, *bandhas*) | RN-8, RN-9, RN-10 | Energetik immer „Lehre · nicht untersucht“ |
| N11 | Register Körper, Atemform, Anlass, A–Z | RN-7, RN-13 | |
| N12 | Kapitel in Wissen vorlesen lassen | RN-7 | nutzt Stimme bzw. Systemstimme, offline |
| N13 | Look Nacht und Glut, Atkinson Hyperlegible, Bänder | alle | F13; eigene Warnfarbe #FF6B8B entschieden 2026-12-01 |
| N14 | Schneller Weg für Wiederkehrende: „Zuletzt“ (1 Tipp) und „Tut mir gut“ im Raum | RN-1 → RN-18, RN-44 | Entscheidung 2026-12-01 |
| N15 | Tonverlust spürbar: Zeile, Ansage, zweimal kurz vibrieren; Tipp holt den Ton zurück | RN-43, Kern `Active.soundLoss` | Entscheidung 2026-12-01 |
| N16 | „Beenden“ in der laufenden Übung immer als Kachel; Nachspüren ab 1 min | RN-4, RN-45b, RN-45c | Entscheidung 2026-12-01 |
| N17 | Stille nach dem Atmen mit eigener Begleitung (Gong Anfang und Ende, ohne Stimme) | RN-16, RN-24, RN-45a | löst AB-11 (KL-3) |

## Lücken in den Tafeln (Stand 2026-12-01)

Die Lücken in RN-1 … RN-12 aus der ersten Fassung sind gefüllt bis auf diese:

| Tafel | fehlt |
|---|---|
| RN-3 Tafel | Charakter „ruhig“ als Wort (60, hängt an F6/E-2) |
| RN-4 Atmen | Phasenwörter halten voll/leer, „noch ein“, „locker“ (89) |
| RN-6 Meins, RN-29 Logbuch | „Als Datei sichern“ führt zu RN-35 statt zum Start RN-55 (131, Klicktest L20) |
| RN-8 Körper | Zustand mit gewählter Zone „Nase & Hals“ und Rückweg zur Tafel (Klicktest L17) |
| RN-16 Anpassen | Blatt für eigene Muster (#muster, Klicktest L14) |
| RN-33 Stimmen, RN-35 Sicherung | Rückweg dorthin, woher man kam (Klicktest L13) |
| RN-41 Schrift 2,0 | Alle Übungen und Stille-Blatt bei 2,0 (KL-16) |

## Zählung

| Status | Anzahl |
|---|---|
| übernommen | 125 |
| neu gezeigt | 34 |
| geändert | 14 |
| entfällt | 1 |
| offen (Frage F1–F15) | 27 |
| **Funktionen 2.11 gesamt** | **201** |
| ohne Ort | 0 ungeklärt: Nr. 3 entfällt mit Grund; Nr. 88 (F4) und Nr. 169 (F1) stehen mit „–“ und hängen an der Frage |
| neu ohne Vorgänger | 17 |

## Fragen an den Eigentümer

| F | Frage | betrifft |
|---|---|---|
| F1 | **Teilweise entschieden 2026-12-01:** in 2.12 ab Werk aus. **Serie „N Tage in Folge“** und Einstellung „Serie zeigen“: Die Vision sagt „nie Serien“, TEXT-16 erlaubt sie nüchtern und abschaltbar; RN-6 zeigt „An vier Tagen, zusammen etwa 50 min“. Entfällt die Serie, oder bleibt sie abschaltbar? | 127, 169 |
| F2 | **Entschieden 2026-12-01:** Die vier Befinden-Wörter bleiben im Raum, die sieben Anlässe stehen unter „Alle Übungen“ (RN-13 → RN-46). Früher: **Anlässe:** vorne 4 Wörter (angespannt, erschöpft, zerstreut, noch nicht da) statt 7 Anlässe. Reichen alle 7 im Register „Anlass“ (RN-13)? Wohin vorne mit „Vor dem Einschlafen“ und „Wach werden“ – über den Tageszeit-Vorschlag? | 27 |
| F3 | **Teilweise entschieden 2026-12-01:** vorne auch „Zuletzt“ und „Tut mir gut“ (RN-1). Offen: der Einstieg zum Muster des Tages. **Was steht vorne?** Nur Tageszeit-Vorschlag, oder auch „Weiter: <zuletzt>“? Wo ist der Einstieg „Muster des Tages“ (RN-13, RN-6 oder Mehr)? | 11, 12 |
| F4 | **Zahlen beim Atmen:** Sekunden, Fortschrittsring, „Als Nächstes“, „Runde x von y“, „automatisch ausblenden“, bei Stille Ring und Zeit – entfallen sie (nur „Wo bin ich?“), oder bleiben sie als abschaltbare Anzeige? | 83, 85, 87, 88, 95, 110, 161, 162, 164 |
| F5 | **Vibration:** heute Impuls je Wechsel (Standard an) und Welle (Standard aus); RN-11 kennt nur „Welle“. Beide behalten? | 157 |
| F6 | **Familienfarben** (Beruhigen, Aktivieren …): im Look D eine Akzentfarbe; Familie nur als Wort? (STYLEGUIDE §1 Nr. 2 nennt Familie als Farbe.) | 14, 57 |
| F7 | **„Von vorne“** (Pause) und **„Nochmal“** (Ende): behalten in RN-19/RN-21? | 91, 117 |
| F8 | **Schnellschalter** in der laufenden Übung und am Ende (Ton, „Danach in die Stille“, ◉): bleiben sie, oder führt nur die Statuszeile in die Einstellungen? | 81, 82, 119 |
| F9 | **Listen-Seiten** „Eigene Kreationen“ und „Tut mir gut“ (heute mit „Alle n“): bleiben sie hinter RN-6? | 130 |
| F10 | **Zeitstrahl „Woher das Atmen kommt“:** Kapitel in Wissen, Teil der Yoga-Lehre (RN-38) oder entfällt? | 147 |
| F11 | **Programme-Seite** (verwaist) und **Atemlehre/Pranayama** (nur Debug): Programme-Seite entfällt? Atemlehre und Pranayama als eigene Kapitel in Wissen (wie RN-7 zeigt) oder in der Yoga-Lehre (RN-38)? | 5, 6 |
| F12 | **Neue gespeicherte Felder** (Atemfigur, Beim Atmen dunkel, Gesten, Bewegung reduzieren, Befinden vorher, Körperzone): einverstanden? Folge: SECURITY.md, PRIVACY.md und Sicherung im selben Commit (SEC-PRIV-04). | N2–N8, 181 |
| F13 | **Teilweise entschieden 2026-12-01:** eigene Warnfarbe #FF6B8B statt Glut-Orange. **Leitplanken für v3:** STYLEGUIDE §1 Nr. 1 (eine Neon-Fläche, Pink), Nr. 2 (Familienfarbe) und Nr. 5 (Material-Schrift) widersprechen Glut und Atkinson Hyperlegible – als eigener Schritt anpassen? | N13 |
| F14 | **Begriff:** „Meditation“ (Shortcut, Benachrichtigung „Meditation läuft“) oder durchgehend „Stille“? | 194, 179 |
| F15 | **Abschluss:** Entfallen „✓ Geschafft“ und der Nachklang (18 s) im Atemraum, oder wird der Nachklang der Übergang Atmen → Stille in RN-5? | 96, 113, 163 |
| F16 | **Zurücksetzen im Editor:** 2.11 setzt einen geänderten Stand in der Startleiste auf den Stand beim Öffnen zurück. Im Editor v3 fehlt das (Scheibe 5); wieder anbieten, etwa leise unter der Infozeile, oder reichen Rückgängig, Vorfassung und Verwerfen? **Gebaut 2026-12-04 nach Empfehlung:** ↺ im Kopf, Nachfrage und Rückgängig (DECISIONS); Bestätigung durch den Eigentümer offen. | 47a |
