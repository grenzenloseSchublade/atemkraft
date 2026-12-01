# Atemkraft 3 – Abdeckung: jede Funktion von 2.11 im Atemraum

Stand: 2026-12-01 · Status: **Entwurf** (entscheidet der Eigentümer, GESTALTUNG.md §2).

Zweck: Entscheidung 2026-12-01 „v3.0 = alles von heute + Atlas, nichts geht verloren“. Jede Funktion von 2.11 bekommt
einen Ort in der Richtung „Atemraum“ (DECISIONS.md 2026-11-30, [vision.md](vision.md)). Was wegfallen oder sich ändern
würde, steht mit Grund da; was der Eigentümer entscheiden muss, ist als Frage F-n markiert und **nicht** vorentschieden.

Quellen: Bestand 2.11 (Code-Prüfung 2026-12-01, `BESTAND-2.11.md`), gegengeprüft an `ui/navigation/Routes.kt`,
`AppNavGraph.kt`, `data/SettingsRepository.kt` (Schlüssel), `res/values/strings.xml` (528 Texte),
`data/BuiltInExercises.kt`, `AppShortcuts.kt`, `playback/PlaybackService.kt`. Ziel-Orte: Konzept-Tafeln RN-1 … RN-12
(fertig) und RN-13 … RN-42 (entstehen parallel; Ort = vorgesehen, noch nicht an der Zeichnung geprüft).

Lesehilfe Status:
- **übernommen** – gleiche Funktion, gleiches Verhalten, (neuer) Ort.
- **neu gezeigt** – gleiche Funktion, andere Form (Band statt Karte, Atemfigur statt Kreis …).
- **geändert** – Verhalten oder Umfang ändert sich; Grund steht dabei.
- **entfällt** – nur mit Grund.
- **offen (F-n)** – Ort oder Verbleib hängt an einer Frage an den Eigentümer.
- „Lücke“ im Grund: Der Ort ist eine fertige Tafel (RN-1 … RN-12), die Funktion ist dort aber noch nicht gezeichnet.

Kürzel der Orte: RN-1 Raum · 2 Wie ist dir · 3 Tafel · 4 Atmen · 5 Stille (mit Nachspüren) · 6 Meins · 7 Wissen ·
8 Körper · 9 Anatomie · 10 Energetik · 11 Einstellungen · 12 Mehr · 13 Alle Übungen · 14 Suche · 15 Tafel voll ·
16 Anpassen · 17 Sicherheit · 18 Countdown · 19 Pause · 20 Halten offen · 21 Ende aktivierend · 22 Minimiert ·
23 Stille einrichten · 24 Klang & Stimme · 25 Stille läuft · 26 Muster des Tages · 27 Editor · 28 Startpunkt ·
29 Logbuch · 30 Eintrag · 31 Muster-Tafel · 32 Erststart · 33 Stimmen · 34 Erinnerung · 35 Sicherung · 36 Über ·
37 Begriffe · 38 Yoga-Lehre · 39 Benachrichtigung · 40 Quer · 41 Schrift 2,0 · 42 Leer/Fehler. „Fundament“ = ohne
eigene Seite, im Ablauf-Kern bzw. in den Daten.

## Tabelle

| Nr | Bereich | Funktion heute | Ort im Atemraum | Status | Grund bei entfällt/geändert |
|---|---|---|---|---|---|
| 1 | Navigation | 4 Tabs Atmen, Meins, Meditation, Lernen | RN-1 Raum + RN-12 Mehr (Meins, Wissen, Alle Übungen, Einstellungen) | geändert | Entscheidung 2026-11-30: ein Raum ohne Tabs; Meditation → „Lieber nur Stille“, Lernen → Wissen |
| 2 | Navigation | Stapel je Tab, Zurück je Tab | RN-12 Mehr als Schicht; Seiten darunter mit „Zurück zu Mehr“ (RN-6, 7, 11) | geändert | ein Stapel statt vier |
| 3 | Navigation | Tab-Leiste in der Tiefe einklappbar (zeigen/ausblenden) | – | entfällt | keine Tab-Leiste mehr (Entscheidung 2026-11-30) |
| 4 | Navigation | Rail quer (< 480 dp Höhe) | RN-40 Quer | geändert | ohne Tabs kein Rail; „Mehr“ bleibt ein Knopf |
| 5 | Navigation | Seite „Programme & Gewohnheiten“ (Route vorhanden, nirgends verlinkt) | RN-13 Gruppe Gewohnheiten | offen (F11) | heute unerreichbar; Inhalt ist über Nr. 132 abgedeckt |
| 6 | Navigation | Atemlehre und Pranayama (alte Einzelseiten, nur Debug) | RN-7 Kapitel „Atemlehre“, „Pranayama“ → RN-38 | offen (F11) | RN-7 zeigt beide wieder als Kapitel |
| 7 | Navigation | Mini-Leisten app-weit, Zurück minimiert die laufende Sitzung | RN-22 Minimiert | übernommen | |
| 8 | Navigation | Einstieg aus Benachrichtigung und Shortcut in die laufende Sitzung | RN-39, RN-22 | übernommen | |
| 9 | Raum | Willkommenskarte „Neu hier?“ (Resonanz 3 min, ✕) | RN-32 Erststart | neu gezeigt | der Raum lädt selbst ein; Karte wird Erststart-Zustand |
| 10 | Raum | Gesundheitshinweis in der Willkommenskarte | RN-32 Erststart, dauerhaft RN-36 Über | übernommen | |
| 11 | Raum | „Weiter: <zuletzt geübt> ›“ | RN-1 Vorschlag | offen (F3) | RN-1 schlägt nach Tageszeit vor (B), nicht nach „zuletzt“ |
| 12 | Raum | „Muster des Tages ›“ auf der Startseite | RN-26 (Einstieg aus RN-13 oder RN-6) | offen (F3) | vorne nur Form + „Wie ist dir?“ (Regel 1 der Verbindung) |
| 13 | Raum | Übungsliste auf der Startseite | RN-13 Alle Übungen (über Mehr) | neu gezeigt | nicht mehr vorne (Entscheidung 2026-11-30) |
| 14 | Raum | 4 Familien als Abschnitte (Beruhigen, Aktivieren, Ausgleichen, Atem schulen) | RN-13 Register Atemform; Familie als Wort auf RN-3 („Tafel · Ausgleichen“) | offen (F6) | Familienfarbe hat im Look D keinen Platz |
| 15 | Raum | Abschnitt Gewohnheiten | RN-13 Gruppe Gewohnheiten | neu gezeigt | |
| 16 | Raum | Übungskarte: Name, ein Satz, Dauer | RN-2 Band, RN-13 Zeile | neu gezeigt | Band über die volle Breite statt Karte (D) |
| 17 | Raum | Übungskarte: Mini-Kurve | RN-13 Zeile (in RN-2 nicht gezeigt) | geändert | Kurve sitzt auf der Tafel (RN-3); in RN-13 prüfen |
| 18 | Raum | Chip „nur gesund & ausgeruht“ | RN-2, RN-13 Vorsicht-Zeile (#FF9F80), RN-3 | neu gezeigt | |
| 19 | Raum | Chip „zum Nachlesen“ (Programme) | RN-13, RN-3 Tafel ohne „Beginnen“ | neu gezeigt | |
| 20 | Raum | ◉ „Tut mir gut“ auf der Karte | RN-3 Kopf | geändert | nur noch auf der Tafel; Lücke in RN-3 |
| 21 | Suche | Suchfeld „Wie fühlst du dich?“ | RN-14 Suche (Einstieg aus RN-13) | übernommen | |
| 22 | Suche | Treffer für Alltagswörter, Familien, Namen, Ziffern („478“), Trefferzahl | RN-14 | übernommen | |
| 23 | Suche | Gruppen „Nach Name“ und „Aus dem Yoga“, „Alle zeigen“ (Code, fehlt im Bestand) | RN-14 | übernommen | |
| 24 | Suche | „Yoga“ → „Was ist Pranayama? ›“ | RN-14 → RN-38 | übernommen | |
| 25 | Suche | leer: „Nichts gefunden“ + Hinweis | RN-14, RN-42 | übernommen | |
| 26 | Suche | ignoriert Symptom- und Diagnosewörter | RN-14 (Regel) | übernommen | |
| 27 | Anlässe | 7 Anlass-Chips, entweder–oder | RN-1/RN-2 „Wie ist dir gerade?“ (4 Wörter) + RN-13 Register Anlass (alle 7) | offen (F2) | vorne 4 Wörter statt 7 Anlässe |
| 28 | Anlässe | Begründungssatz je Anlass | RN-2 „Für jetzt: ein langer, ruhiger Ausatem.“ | neu gezeigt | |
| 29 | Anlässe | Empfehlungen je Anlass | RN-2 Bänder mit Studienlage | neu gezeigt | |
| 30 | Anlässe | ⚠-Zeile bei Intensivem, Untergruppe „Kräftig“ | RN-2/RN-13 Vorsicht-Zeile | übernommen | in RN-2 noch nicht gezeichnet |
| 31 | Anlässe | „Mehr: <Familie> ›“, „Alle Übungen“ | RN-2 „Alle Übungen“ → RN-13 | neu gezeigt | |
| 32 | Filter | Bis 3 min, Ohne Halten, Aus dem Yoga (UND, Trefferzahl) | RN-13 | übernommen | in RN-13 prüfen |
| 33 | Filter | leer: „Keine Übung passt zu allen Filtern“ + „Filter zurücksetzen“ | RN-13, RN-42 | übernommen | |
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
| 48 | Editor | Vorschau mit Ton (abspielen, anhalten, Ton) | RN-27 in der gewählten Atemfigur | neu gezeigt | Atemfigur statt Kreis |
| 49 | Editor | Startpunkte 4·6, Box, 4-7-8, Seufzer, Viloma I, Wechsel | RN-28 Startpunkt | übernommen | |
| 50 | Editor | Umbenennen (≤ 80 Zeichen, „Fertig“) | RN-27 | übernommen | |
| 51 | Editor | Dialog „Muster speichern?“ Speichern/Verwerfen | RN-27 | übernommen | |
| 52 | Editor | Neu = Diskette; Bearbeiten = Auto-Speichern 800 ms + Vorfassung | RN-27, RN-31 | übernommen | |
| 53 | Editor | Ansagen für Vorleser (Phase eingefügt/entfernt, „nicht mehr intensiv“) | RN-27 | übernommen | |
| 54 | Tafel | Kopf: ◉ Tut mir gut | RN-3 Kopf | übernommen | Lücke in RN-3 |
| 55 | Tafel | ✎ Bearbeiten (eigene, generierte) | RN-31 Muster-Tafel | übernommen | |
| 56 | Tafel | Löschen zweistufig | RN-31 | übernommen | |
| 57 | Tafel | Meta: Familie | RN-3 „Tafel · Ausgleichen“ | offen (F6) | nur Wort, keine Farbe |
| 58 | Tafel | Studienlage-Chip → Blatt Studienlage | RN-3 Abschnitt Studienlage (Stufe + Quelle) → RN-7 „Wie sicher ist das Wissen?“ | neu gezeigt | |
| 59 | Tafel | Vorsicht-Chip, ⚠-Zeile → „Hinweise & Sicherheit“ | RN-3 → RN-17 | übernommen | |
| 60 | Tafel | Charakter (ruhig/intensiv) | RN-3 | übernommen | Lücke in RN-3 |
| 61 | Tafel | Kurzbeschreibung | RN-3 Kopf („Wechselatmung“) | neu gezeigt | |
| 62 | Tafel | Rhythmuskurve mit laufendem Punkt, „Zu Beginn jeder Runde: …“ | RN-3 Mechanik (Kurve im echten Takt, Sekunden an der Achse), RN-15 | neu gezeigt | |
| 63 | Tafel | Runden und Dauer | RN-3 Mechanik („Eine Runde: 22 s … 15 Runden“) | neu gezeigt | |
| 64 | Tafel | „Zuletzt geübt: …“ | RN-3 | übernommen | Lücke in RN-3 |
| 65 | Tafel | Programme: Hinweis „kein getakteter Ablauf“ | RN-3 Tafel ohne „Beginnen“ | übernommen | |
| 66 | Tafel | Aufklapper Anleitung | RN-3/RN-15 Abschnitt „So geht’s“ | übernommen | Lücke in RN-3; nie während des Atmens (Regel 4) |
| 67 | Tafel | Aufklapper Hinweise & Sicherheit | RN-3 → RN-17 | übernommen | |
| 68 | Tafel | Was passiert, Sicht Körper | RN-3 Mechanik + „Am Körper“ → RN-8, RN-9 | neu gezeigt | |
| 69 | Tafel | Was passiert, Sicht Lehre | RN-3 Lehre-Teil (◇, Lehre-Farbe) → RN-10 | neu gezeigt | |
| 70 | Tafel | Atemfigur (Oberkörper-Skizze ein/halten/aus) | RN-9 Anatomie (Zwerchfell-Zeichnung) | neu gezeigt | |
| 71 | Tafel | Begriffe als Links → Begriff-Blatt, „Alle Begriffe“ | RN-3 „Siehe auch“ → RN-37 | neu gezeigt | |
| 72 | Tafel | Quellen als Liste je Übung | RN-3 Quelle an jeder Aussage, Gesamtliste RN-15 | geändert | Quelle steht an Studienlage und Lehre; Gesamtliste in RN-3 noch nicht gezeichnet |
| 73 | Tafel | Duplizieren | RN-31 | übernommen | |
| 74 | Tafel | Vorfassung wiederherstellen | RN-31 | übernommen | |
| 75 | Tafel | Startleiste „Starten · ca. X min“ | RN-3 „Beginnen · 5,5 min“ | übernommen | |
| 76 | Tafel | Startleiste „Anpassen · … ›“ + ↺ Zurücksetzen | RN-3 → RN-16 | übernommen | Lücke in RN-3 |
| 77 | Anpassen | Dauer bzw. Runden | RN-16 | übernommen | |
| 78 | Anpassen | „Danach Stille“ aus/1–60 min | RN-16 | übernommen | |
| 79 | Anpassen | Phasen anpassen, je Übung gespeichert (iv_<id>_…) | RN-16 | übernommen | |
| 80 | Übung läuft | Kopf: minimieren | RN-4 → RN-22 | übernommen | Lücke in RN-4 (Knopf fehlt) |
| 81 | Übung läuft | Kopf: Umschalter „Danach in die Stille“ | RN-4 „danach Stille“ + „In die Stille“ (nach unten) | offen (F8) | RN-4 zeigt den Sprung „jetzt in die Stille“, keinen Umschalter |
| 82 | Übung läuft | Kopf: Ton an/aus | RN-4 Statuszeile → RN-11 | offen (F8) | Schnellschalter wird Weg in die Einstellungen |
| 83 | Übung läuft | „Name · Runde x von y“ | RN-4 Name; Runde per „Wo bin ich?“ | offen (F4) | RN-4 zeigt keine Zahlen |
| 84 | Übung läuft | Kreis mit Phasenwort | RN-4 Atemfigur + Phasenwort (live) | neu gezeigt | Atemfigur nach Einstellung |
| 85 | Übung läuft | Sekunden im Kreis | RN-4: keine Sekunden; „Wo bin ich?“ | offen (F4) | |
| 86 | Übung läuft | Leitsatz | RN-4 Hinweis („durch die Nase, ohne Eile“) | übernommen | |
| 87 | Übung läuft | „Als Nächstes“ | – | offen (F4) | in RN-4 nicht vorgesehen |
| 88 | Übung läuft | Fortschrittsring | – | offen (F4) | Lichtkiesel: „kein Kreis, kein Zeiger“ |
| 89 | Übung läuft | Phasenwörter halten voll/leer, „noch ein“ (Nachatmen), „locker“ | RN-4 Phasenwort | übernommen | RN-4 nennt nur ein/halten/aus – ergänzen |
| 90 | Übung läuft | Pause/Weiter, auch Tipp auf den Kreis | RN-4 „Pause · tippen“, RN-19 Pause | übernommen | |
| 91 | Übung läuft | Von vorne | RN-19 Pause | offen (F7) | in RN-4 nicht gezeigt |
| 92 | Übung läuft | Beenden | RN-19 Pause | übernommen | |
| 93 | Übung läuft | Countdown 3 s „Gleich geht’s los“ | RN-18 Countdown | übernommen | |
| 94 | Übung läuft | Warten auf dich (offene Phase, „Tippen, wenn du weiteratmen willst“) | RN-20 Halten offen | übernommen | |
| 95 | Übung läuft | Ruhe-Ansicht nach 5 s (Leisten weg) | RN-4/RN-11 „Beim Atmen dunkel“ | geändert | Bildschirm wird schwarz statt nur Leisten weg (D); ob „automatisch ausblenden“ daneben bleibt: F4 |
| 96 | Übung läuft | Nachklang 18 s, „überspringen“ | RN-5 Übergang | offen (F15) | in RN-5 nicht gezeigt |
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
| 108 | Stille | Atmen → Stille als ein Ablauf | RN-4 → RN-5 | übernommen | |
| 109 | Stille | ein Eintrag „X → Stille“ | RN-6/RN-29 „Resonanz-Atmung, dann Stille“ | neu gezeigt | |
| 110 | Stille | Overlay: Ring, Zeit, Pause, Ende | RN-25 Stille läuft | neu gezeigt | Atemfigur „Stille“ statt Ring; Ring/Zeit: F4 |
| 111 | Stille | Meditation unter „Tut mir gut“ markierbar (Code) | RN-6 Tut mir gut | übernommen | in RN-6 nicht gezeigt |
| 112 | Stille | Weg „Einstellungen › Meditation“ aus dem Tab | RN-24 | geändert | Einstellungen der Stille an einem Ort |
| 113 | Ende | „✓ Geschafft“ | RN-5 („Der Gong ist verklungen.“) | offen (F15) | RN-5 hat kein Abschlusswort |
| 114 | Ende | „Spür kurz nach, wie es dir geht.“ | RN-5 „Wie ist dir jetzt?“ | neu gezeigt | |
| 115 | Ende | Befinden ruhiger/wie vorher/unruhiger | RN-5 | übernommen | |
| 116 | Ende | bei Aktivierenden wacher/wie vorher/müder | RN-21 Ende aktivierend | übernommen | |
| 117 | Ende | Nochmal | RN-21 bzw. RN-5 | offen (F7) | in RN-5 nicht gezeigt |
| 118 | Ende | Ende | RN-5 „Zurück in den Raum“ | neu gezeigt | |
| 119 | Ende | ◉ und Ton im Kopf der Ende-Seite | – | offen (F8) | in RN-5 nicht gezeigt |
| 120 | Ende | einmaliger Hinweis „nur auf dem Gerät“ | RN-5 „Kommt so ins Logbuch, nur auf diesem Gerät.“ | übernommen | |
| 121 | Ende | Eintrag: auslaufend immer, vorzeitig ab 1 min; Stille ab 1 min | Fundament (Ablauf-Kern) | übernommen | |
| 122 | Ende | Benachrichtigungs-Erlaubnis einmal nach der ersten Sitzung | RN-32, RN-39 | übernommen | |
| 123 | Meins | Woche mit Punkten und Minuten | RN-6 „Letzte sieben Tage“ | übernommen | |
| 124 | Meins | aufklappbar auf 4 Wochen | RN-6 oder RN-29 | übernommen | Lücke in RN-6 |
| 125 | Meins | „Zuletzt geübt“ | RN-6 Abschnitt Logbuch | neu gezeigt | |
| 126 | Meins | „Logbuch ›“ | RN-6 „Ganzes Logbuch“ → RN-29 | übernommen | |
| 127 | Meins | Serie „N Tage in Folge“ | RN-6 zeigt „An vier Tagen, zusammen etwa 50 min“ | offen (F1) | Vision: „nie Serien“; TEXT-16 erlaubt sie nüchtern und abschaltbar |
| 128 | Meins | Sammlungen „Eigene Kreationen · Tut mir gut“ als Karten-Pager | RN-6 Abschnitte untereinander | neu gezeigt | Bänder statt Pager (D) |
| 129 | Meins | „+ Neu“ | RN-6 „Neues Muster“ → RN-27 | übernommen | |
| 130 | Meins | Listen-Seiten Eigene Kreationen, Tut mir gut („Alle n“) | RN-6 | offen (F9) | in RN-6 kein „Alle“ |
| 131 | Meins | Einstieg Sicherung | RN-6 „Als Datei sichern“ → RN-35 | neu gezeigt | |
| 132 | Gewohnheiten | Nasenatmung, Buteyko, SKY als Lese-Seiten ohne Startleiste | RN-3 Tafel ohne „Beginnen“, über RN-13 | neu gezeigt | |
| 133 | Logbuch | Gruppen Heute, Gestern, Letzte 7 Tage, Monate | RN-29 | übernommen | |
| 134 | Logbuch | Zeile → Tafel der Übung | RN-29 → RN-3 | übernommen | |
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
| 147 | Lernen | Zeitstrahl „Woher das Atmen kommt“ (5 Punkte) | – | offen (F10) | in RN-7 nicht vorgesehen |
| 148 | Lernen | Begriffe: 31 in 2 Gruppen, aufklappbar | RN-37 Begriffe (Weg: RN-7 Register A–Z) | übernommen | |
| 149 | Lernen | Begriff-Blatt aus der Tafel | RN-37 | übernommen | |
| 150 | Lernen | Blatt Studienlage (drei Stufen) | RN-7 „Wie sicher ist das Wissen?“ | übernommen | |
| 151 | Lernen | „Über Atemkraft ›“ (Gesundheitshinweis, Datenschutz, Lizenzen) | RN-11 oder RN-12 → RN-36 | übernommen | Lücke: weder RN-11 noch RN-12 nennt „Über“ |
| 152 | Einstellungen | Lautstärke leise/mittel/laut | RN-24, RN-11 › Ton | übernommen | Lücke in RN-11 |
| 153 | Einstellungen | Gong-Nachhall kurz/lang | RN-24 | übernommen | |
| 154 | Einstellungen | Ton aus/Töne/Dauerton + „Wie funktioniert das?“ | RN-11 „Führen mit Ton“ → Unterseite | neu gezeigt | Lücke in RN-11 (Art des Tons) |
| 155 | Einstellungen | Wechsel betonen sanft/mittel/stärker | RN-11 › Ton | übernommen | Lücke in RN-11 |
| 156 | Einstellungen | Phasen ansagen | RN-11 „Führen mit Stimme“ | neu gezeigt | |
| 157 | Einstellungen | Vibration (Impuls je Wechsel, Standard an) | RN-11 „Führen mit Welle“ | offen (F5) | RN-11 kennt nur die Welle |
| 158 | Einstellungen | Vibration als Welle | RN-11 „Welle“ | neu gezeigt | |
| 159 | Einstellungen | Danach in die Stille (Startwert) | RN-11, je Übung RN-16 | übernommen | Lücke in RN-11 |
| 160 | Einstellungen | Sicherheitshinweis immer zeigen | RN-11, RN-17 | übernommen | Lücke in RN-11 |
| 161 | Einstellungen | Anzeige: automatisch ausblenden | RN-11 „Beim Atmen dunkel“ | offen (F4) | siehe Nr. 95 |
| 162 | Einstellungen | Anzeige: Fortschrittsring, Sekunden im Kreis, Nächste Phase | – | offen (F4) | RN-4 zeigt nichts davon |
| 163 | Einstellungen | Anzeige: Nachklang | – | offen (F15) | |
| 164 | Einstellungen | Meditation: ausblenden, Ring, Zeit | RN-11 bzw. RN-24 | offen (F4) | |
| 165 | Einstellungen | Stimme der Sprachanleitung › | RN-33 Stimmen | übernommen | |
| 166 | Einstellungen | Erinnerung an/aus | RN-11 „Erinnerung“ → RN-34 | übernommen | |
| 167 | Einstellungen | Uhrzeit (15-min-Schritte), Tage Mo–So, Hinweis „blockiert“ | RN-34 Erinnerung | übernommen | |
| 168 | Einstellungen | Befinden am Ende fragen | RN-11 | übernommen | Lücke in RN-11 |
| 169 | Einstellungen | Serie zeigen | – | offen (F1) | hängt an Nr. 127 |
| 170 | Einstellungen | Logbuch leeren (zweistufig) | RN-11 oder RN-29 | übernommen | Lücke |
| 171 | Einstellungen | Sicherung | RN-11 „Sicherung als Datei“ → RN-35 | übernommen | |
| 172 | Einstellungen | Hinweis „Einstellungen wurden zurückgesetzt“ | RN-42 | übernommen | |
| 173 | Stimmen | Herkunftssatz; je Stimme Geschlecht, Qualität, MB, „nur nicht kommerziell“ | RN-33 | übernommen | |
| 174 | Stimmen | Hörprobe, Laden, Abbrechen, Wählen, Löschen | RN-33 | übernommen | |
| 175 | Stimmen | Fortschritt vorbereiten/laden/entpacken | RN-33 | übernommen | |
| 176 | Stimmen | Fehler kein Netz, zu wenig Speicher, beschädigt | RN-33, RN-42 | übernommen | |
| 177 | Stimmen | ohne Stimme Systemstimme; „Keine deutsche Sprachausgabe“ | RN-33, RN-42 | übernommen | |
| 178 | Benachrichtigung | Erinnerung „Zeit für ein paar Atemzüge?“ → zuletzt geübte Übung | RN-39 | übernommen | |
| 179 | Benachrichtigung | Sitzung läuft (Sperrbildschirm ohne Übungsname), Restzeit, Pause/Weiter, Beenden | RN-39 | übernommen | |
| 180 | Benachrichtigung | MediaSession (Kopfhörertaste) | Fundament (PlaybackService) | übernommen | |
| 181 | Sicherung | Export JSON (Kreationen, Logbuch mit Befinden, Markierungen, Einstellungen, Anpassungen) | RN-35 | übernommen | neue Felder: F12 |
| 182 | Sicherung | Import: Vorschau „In der Datei“, „Einstellungen ersetzen“, Übernehmen/Abbrechen, „✓ n neu · m vorhanden“ | RN-35 | übernommen | |
| 183 | Sicherung | Import-Fehler (keine Sicherung, zu groß, nichts, übersprungen, abgeschnitten, Lese-/Schreibfehler) | RN-35, RN-42 | übernommen | |
| 184 | Sicherung | „Beim Handywechsel?“ | RN-35 | übernommen | |
| 185 | Sicherung | kein Auto-Backup | Fundament (Manifest) | übernommen | |
| 186 | Über | Version, Beschreibung, Gesundheitshinweis und Haftung | RN-36 | übernommen | |
| 187 | Über | Quellcode, Datenschutzerklärung, Lizenzen (zu, mit Stimmen und eSpeak NG) | RN-36 | übernommen | |
| 188 | Über | letzter Hintergrundfehler; „Kein Browser gefunden“ | RN-36, RN-42 | übernommen | |
| 189 | Erststart | kein Onboarding | RN-32 | übernommen | |
| 190 | Erststart | einmaliger Befinden-Hinweis | RN-5 | übernommen | |
| 191 | Quer/Schrift | Kopf klappt weg, Inhalt ≤ 600 dp mittig, Startleiste kompakt | RN-40 Quer | übernommen | |
| 192 | Quer/Schrift | Schrift 1,0–2,0 ohne Wortbruch | RN-41 Schrift 2,0 | übernommen | |
| 193 | Shortcuts | statisch „Resonanz-Atmung“ | Launcher | übernommen | |
| 194 | Shortcuts | statisch „Meditation“ | Launcher | offen (F14) | Atemraum sagt „Stille“ |
| 195 | Shortcuts | dynamisch „Zuletzt: X“ | Launcher | übernommen | |
| 196 | Medien | Audiofokus mit Ducking, Kopfhörer ab = stumm, Wakelock | Fundament | übernommen | |
| 197 | Medien | Töne, Dauerton, Haptik mit Atemwelle, Phasenstimme (Piper, 6 Stimmen) | Fundament (cue), Wahl RN-11/RN-24 | übernommen | |
| 198 | Leer/Fehler | Meins leer, Tut mir gut leer, Verlauf leer („Erste Übung: …“), „Noch keine Sitzung“ | RN-42 | übernommen | |
| 199 | Leer/Fehler | fehlendes Muster → zurück | RN-42, Fundament | übernommen | |
| 200 | Inhalt | 20 Übungen: Resonanz-Atmung, Cyclic Sighing, Physiological Sigh, 4-7-8, Bhramari, Zwerchfellatmung, Sitali, Ujjayi, Wim Hof, Feueratmung, Viloma I, Dirgha, Viloma II, Box-Atmung, Nadi Shodhana, SKY, Lippenbremse, Atmen im Gehen, Buteyko, Nasenatmung | RN-13 A–Z, je eine Tafel RN-3/RN-15 | übernommen | |
| 201 | Daten | Room v8 (log_entries, saved_patterns mit Vorfassung), DataStore (38 aktive Schlüssel + iv_<id>_…) | Fundament (Migration, Phase-1-Dokument) | übernommen | |

## Neu im Atemraum (ohne Vorgänger in 2.11)

| Nr | Neu | Ort | Hinweis |
|---|---|---|---|
| N1 | Vorschlag beim Öffnen nach Tageszeit, erklärt („Am Abend schlagen wir Ruhiges vor.“) | RN-1 | aus B, ohne Soll |
| N2 | Atemfigur als Einstellung: Lichtkiesel, Glut-Welle, Kurve mit Stift | RN-11, RN-Atemfigur | neues gespeichertes Feld (F12) |
| N3 | „Beim Atmen dunkel“ (nach 5 s schwarz) | RN-4, RN-11 | gespeichert (F12) |
| N4 | Gesten beim Atmen (tippen, lang drücken, wischen), jede auch als Knopf | RN-4, RN-11 | gespeichert (F12) |
| N5 | „Wo bin ich?“ sagt Phase und Restzeit | RN-4 | ersetzt Zahlen (F4) |
| N6 | „Bewegung reduzieren“ in der App | RN-11 | gespeichert; Systemeinstellung zusätzlich beachten |
| N7 | Befinden vorher („Vorhin: angespannt“, aus „Wie ist dir gerade?“) | RN-2, RN-5, RN-6 | neues Feld am Eintrag (F12, SEC-PRIV-04) |
| N8 | Befinden per Körperzone (Kopf, Brust, Bauch) | RN-5, RN-6 („gespürt im Bauch“) | neues Feld am Eintrag (F12) |
| N9 | Studienlage mit Quelle an jeder Aussage; Studienlage in der Übungszeile | RN-2, RN-3 | |
| N10 | Körperfigur mit drei Zonen, Schichten Anatomie und Energetik (*nāḍīs*, *bandhas*) | RN-8, RN-9, RN-10 | Energetik immer „Lehre · nicht untersucht“ |
| N11 | Register Körper, Atemform, Anlass, A–Z | RN-7, RN-13 | |
| N12 | Kapitel in Wissen vorlesen lassen | RN-7 | nutzt Stimme bzw. Systemstimme, offline |
| N13 | Look Nacht und Glut, Atkinson Hyperlegible, Bänder | alle | F13 |

## Lücken in den fertigen Tafeln RN-1 … RN-12

| Tafel | fehlt |
|---|---|
| RN-3 Tafel | ◉ Tut mir gut (54), Charakter (60), Zuletzt geübt (64), Anleitung (66), Quellenliste (72), Anpassen + ↺ (76) |
| RN-4 Atmen | Minimieren (80), Phasenwörter halten voll/leer, „noch ein“, „locker“ (89) |
| RN-6 Meins | 4 Wochen (124), Stille unter „Tut mir gut“ (111) |
| RN-11 Einstellungen | Lautstärke (152), Art des Tons (154), Wechsel betonen (155), Danach in die Stille (159), Sicherheitshinweis (160), Befinden fragen (168), Logbuch leeren (170), Über (151) |
| RN-2 Wie ist dir | Vorsicht-Zeile bei Intensivem (30) |

## Zählung

| Status | Anzahl |
|---|---|
| übernommen | 129 |
| neu gezeigt | 33 |
| geändert | 10 |
| entfällt | 1 |
| offen (Frage F1–F15) | 28 |
| **Funktionen 2.11 gesamt** | **201** |
| ohne Ort | 0 ungeklärt: Nr. 3 entfällt mit Grund; die übrigen 7 Zeilen mit „–“ sind offen und hängen an F1, F4, F8, F10, F15 |
| neu ohne Vorgänger | 13 |

## Fragen an den Eigentümer

| F | Frage | betrifft |
|---|---|---|
| F1 | **Serie „N Tage in Folge“** und Einstellung „Serie zeigen“: Die Vision sagt „nie Serien“, TEXT-16 erlaubt sie nüchtern und abschaltbar; RN-6 zeigt „An vier Tagen, zusammen etwa 50 min“. Entfällt die Serie, oder bleibt sie abschaltbar? | 127, 169 |
| F2 | **Anlässe:** vorne 4 Wörter (angespannt, erschöpft, zerstreut, noch nicht da) statt 7 Anlässe. Reichen alle 7 im Register „Anlass“ (RN-13)? Wohin vorne mit „Vor dem Einschlafen“ und „Wach werden“ – über den Tageszeit-Vorschlag? | 27 |
| F3 | **Was steht vorne?** Nur Tageszeit-Vorschlag, oder auch „Weiter: <zuletzt>“? Wo ist der Einstieg „Muster des Tages“ (RN-13, RN-6 oder Mehr)? | 11, 12 |
| F4 | **Zahlen beim Atmen:** Sekunden, Fortschrittsring, „Als Nächstes“, „Runde x von y“, „automatisch ausblenden“, bei Stille Ring und Zeit – entfallen sie (nur „Wo bin ich?“), oder bleiben sie als abschaltbare Anzeige? | 83, 85, 87, 88, 95, 110, 161, 162, 164 |
| F5 | **Vibration:** heute Impuls je Wechsel (Standard an) und Welle (Standard aus); RN-11 kennt nur „Welle“. Beide behalten? | 157 |
| F6 | **Familienfarben** (Beruhigen, Aktivieren …): im Look D eine Akzentfarbe; Familie nur als Wort? (STYLEGUIDE §1 Nr. 2 nennt Familie als Farbe.) | 14, 57 |
| F7 | **„Von vorne“** (Pause) und **„Nochmal“** (Ende): behalten in RN-19/RN-21? | 91, 117 |
| F8 | **Schnellschalter** in der laufenden Übung und am Ende (Ton, „Danach in die Stille“, ◉): bleiben sie, oder führt nur die Statuszeile in die Einstellungen? | 81, 82, 119 |
| F9 | **Listen-Seiten** „Eigene Kreationen“ und „Tut mir gut“ (heute mit „Alle n“): bleiben sie hinter RN-6? | 130 |
| F10 | **Zeitstrahl „Woher das Atmen kommt“:** Kapitel in Wissen, Teil der Yoga-Lehre (RN-38) oder entfällt? | 147 |
| F11 | **Programme-Seite** (verwaist) und **Atemlehre/Pranayama** (nur Debug): Programme-Seite entfällt? Atemlehre und Pranayama als eigene Kapitel in Wissen (wie RN-7 zeigt) oder in der Yoga-Lehre (RN-38)? | 5, 6 |
| F12 | **Neue gespeicherte Felder** (Atemfigur, Beim Atmen dunkel, Gesten, Bewegung reduzieren, Befinden vorher, Körperzone): einverstanden? Folge: SECURITY.md, PRIVACY.md und Sicherung im selben Commit (SEC-PRIV-04). | N2–N8, 181 |
| F13 | **Leitplanken für v3:** STYLEGUIDE §1 Nr. 1 (eine Neon-Fläche, Pink), Nr. 2 (Familienfarbe) und Nr. 5 (Material-Schrift) widersprechen Glut und Atkinson Hyperlegible – als eigener Schritt anpassen? | N13 |
| F14 | **Begriff:** „Meditation“ (Shortcut, Benachrichtigung „Meditation läuft“) oder durchgehend „Stille“? | 194, 179 |
| F15 | **Abschluss:** Entfallen „✓ Geschafft“ und der Nachklang (18 s) im Atemraum, oder wird der Nachklang der Übergang Atmen → Stille in RN-5? | 96, 113, 163 |
