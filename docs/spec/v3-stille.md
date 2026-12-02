# Spezifikation: Stille einrichten und Klang & Stimme (v3, Scheibe 2, Paket P2)

Stand 2026-12-02, Neubau v3.0 Scheibe 2, Paket P2. Nur im Debug-Build hinter `BuildConfig.V3_UI`. Baut auf [v3-raum.md](v3-raum.md), [v3-ablauf.md](v3-ablauf.md) und [ablauf-kern.md](ablauf-kern.md) (Abschnitt „Kern der Stille“) auf. Grundlage: Tafeln RN-23, RN-24, RN-50 #stille, [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md), KL-3 und KL-5 in [ist-ziel.md](../konzept/ist-ziel.md), Abdeckung Nr. 98–112. Code: `feature/ablauf` (`StilleScreen`, `StilleSheets`, `StilleViewModel`), Bausteine `DurationChooser`, `MinuteRuler`, `Stepper`, `stillnessSummary` in `core/designsystem`.

## Seite statt Blatt

Die Tafel RN-23 zeichnet „Stille einrichten“ als **Seite** mit Kopf „Stille“ und „Zurück in den Raum“, RN-24 als Blatt darauf. navigation.md §2/§4, designsystem-v3 („Schicht“) und adr-nachtrag §2 nennen sie ein Blatt. Gebaut ist nach der Tafel (Tafel vor Konzepttext): Route `StilleRoute`, ein Blatt auf einer Seite statt Blatt auf Blatt. Offen zur Bestätigung beim Eigentümer.

## Anatomie RN-23

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück in den Raum“), Titel „Stille“ | `PageHeader`, `paneTitle` „Stille“ |
| Satz | „Kein Takt, nichts zu tun. Die Form legt sich hin, du bleibst da.“ | `bodyLarge`, `Text2`, mittig |
| Form | Atemfigur im Stille-Zustand als Band (110 dp, `BreathFormSize.BAND`) | KOMP-04: hier beginnt eine Stille; quer (Fenster unter 480 dp) entfällt sie |
| Dauer | − · Zahl „20 Minuten“ · +; darunter Lineal 1–60 und „∞ offen“ | `DurationChooser`; ± minutenweise, Ziehen und Tippen rasten je 5 min (1 → 5 → 10 …); offen: Mitte „∞ · offen, zählt hoch“, ± und Lineal leise; Raste mit Haptik wie der Zeitring von 2.11 (`dialTick`, kräftiger bei 1/15/30/45/60) |
| Hinweis | „Ziehen rastet alle 5 min ein, − und + gehen minutenweise. Mit „∞ offen“ zählt die Zeit hoch, bis du endest.“ | `bodyMedium`, `Text3` |
| Band | Notenzeichen, „Klang & Stimme“, Wahl in einer Zeile („Gong alle 10 min · Body-Scan mit Stimme · vorher 3 min atmen“), Chevron; mit Fläche | `BandRow`, öffnet RN-24; Zeile aus `stillnessSummary` (dieselbe wie RN-44); ohne Stimme sagt sie „ohne Stimme“ |
| Startleiste (fest) | „Stille beginnen · 20 min“ (∞ „· offen“; mit „Vorher atmen“ „· ca. 23 min“ bzw. „· ab ca. 3 min“ wie 2.11), darunter „Kommt ins Logbuch, nur auf diesem Gerät. Die Wahl bleibt fürs nächste Mal.“ | die eine Glut-Fläche; gesprochen „Stille beginnen, 20 Minuten“ bzw. „… erst 3 Minuten Resonanz-Atmung, dann 20 Minuten Stille“ |
| unten | Mini-Leiste eines laufenden Laufs | wie jede Seite |

Der Inhalt zwischen Kopf und Startleiste scrollt nur als Notlösung (kleines Fenster, große Schrift); das Band steht sonst unten. Kein ◉ auf RN-23 (Tafel-Notiz), ◉ der Stille steht am Ende (RN-5b, P3). Das Zurücksetzen ↺ der 2.11-Startleiste fehlt in Tafel und Abdeckung und ist nicht gebaut.

## Klang & Stimme (RN-24) und Ton und Welle (RN-50 #stille)

| Gruppe | Wahl | Abhängigkeit (KL-5) |
|---|---|---|
| Gong (mit „Gong anhören“) | aus · Start & Ende · regelmäßig | regelmäßig heißt wie 2.11 auch Start und Ende |
| Abstand | 3 · 5 · 10 · 15 min | nur bei „regelmäßig“, sonst gesperrt („Abstand – nur bei „regelmäßig““); gilt sofort (app-weit, `med_gong_interval`) |
| Anleitung | aus · kurze Sätze · Body-Scan | ohne Stimme gilt „aus“, die anderen sind gesperrt: „Kurze Sätze und Body-Scan brauchen eine deutsche Stimme. Auf diesem Gerät ist keine.“ Die gespeicherte Wahl bleibt (die Plan-Fabrik plant ohne Stimme keine Sätze) |
| Vorher atmen | Stepper aus … 10 min, „Erst Resonanz-Atmung, dann still.“ | Knöpfe mit Ziel im Namen, an den Grenzen gesperrt („Weniger, schon aus“) |
| Ende | Mit Gong · Zum Einschlafen | „Mit Gong“ nur mit Gong („Ohne Gong endet die Stille leise.“), „Zum Einschlafen“ nicht bei „∞ offen“ (Satz der Tafel) |
| Stimme | „jetzt: Thorsten“ (installierte gewählte Stimme) · „jetzt: Sprachausgabe des Geräts“ · „keine auf diesem Gerät“; „Andere laden ›“ bzw. „Stimme laden ›“ | schließt erst das Blatt (`closeThen`), dann die Stimmen (Übergang: die Seite von 2.11 im alten Look, bis Scheibe 7) |
| Ton und Welle › | „Lautstärke mittel · Nachhall lang“ | ersetzt das Blatt (keine Schicht auf einer Schicht); Schließen führt zurück zu „Klang & Stimme“ |
| Fuß | „Gilt nur, wenn du still bist, ohne Übung davor. Die Stille nach einer Atemübung hat eine eigene, feste Begleitung …“ | KL-3: Die Stille nach dem Atmen erbt nichts (`SessionPlanFactory.silenceAfterBreath`) |

„Ton und Welle“ aus der Stille: Lautstärke (Leise · Mittel · Laut), Gong-Nachhall (Kurz · Lang, mit „Gong anhören“), „Ton und Vibration“ gesperrt mit Grund („Die Stille hat keinen Atemtakt …“). Lautstärke und Nachhall gelten sofort und für Atmen und Stille (dieselben Schlüssel wie die Einstellungen). Vorhören schweigt, solange ein Lauf da ist („Solange etwas läuft, bleibt das Vorhören still.“). Das Blatt schließt mit ✕ und Griff wie jede `AtemSheet` (die Tafeln zeigen „Fertig“; F5 hat für alle Blätter ✕ entschieden).

Gesperrte Wahlen (`ChoiceRow(enabled = …)`) bleiben sichtbar: Rand `Surface2`, Wort `Text3`, nie gewählt, für TalkBack „deaktiviert“; der Grund steht als Satz darunter in `Text`.

## Speichern

Kein neuer Schlüssel. Der Entwurf kommt einmal aus `meditationSettings` (dieselben Schlüssel wie der Meditations-Tab von 2.11) und übersteht Drehen (ViewModel). Gespeichert wird beim Beginnen über `setMeditationConfig` – im Raum (`RaumViewModel.startStillness`), weil die Seite dann schon geschlossen ist; auch, wenn die Nachfrage danach abbricht. „Stille beginnen“ wirkt erst, wenn die gespeicherte Wahl gelesen ist (sonst überschriebe der Standard sie). Gong-Abstand, Lautstärke und Nachhall sind Einstellungen und gelten sofort, wie in 2.11 und RN-50.

Abweichung zu 2.11: 2.11 speicherte beim Start ohne Stimme „Anleitung aus“; die Vorschau behält die Wahl, zeigt „aus“ und plant ohne Stimme keine Sätze.

## Wege

| Von | Nach | Tipps |
|---|---|---|
| Raum „Lieber nur Stille“ | RN-23 mit der letzten Wahl → „Stille beginnen“ | 2 (K3) |
| Fuß von RN-2, „Stille einrichten“ unter der Stille in RN-44 | RN-23 (die Schicht schließt erst) | – |
| Shortcut „Meditation“ (`meditation`, Beschriftung bleibt bis E-8) | RN-23 | 1 |
| RN-23 Zurück | Raum | – |
| „Stille beginnen“ | zurück in den Raum, dort beginnt der Plan (`SessionPlanFactory.stillness` mit „Vorher atmen“, Herkunft `STILLNESS`); läuft noch etwas, fragt der Raum (RN-25 #konflikt) | – |
| Band „Stille“ in RN-44 | beginnt sofort mit der gespeicherten Wahl, derselbe Plan samt „Vorher atmen“ | 1 |

Die Sprachausgabe des Geräts bindet „Stille einrichten“ beim Öffnen an; der Raum tut es beim Start, wenn die gespeicherte Stille eine Anleitung will (sonst plant ein schneller Start aus RN-44 ohne Sätze).

## Prüfung

`RaumNavigationTest`: zwei Tipps bis `Preparing [Silence]` mit der gespeicherten Wahl, Zurück in den Raum, Dauer −1 und „Vorher atmen“ 2 min im Blatt starten `[Breath(resonanz), Silence]` und sind gespeichert, Beginnen bei laufender Übung fragt nach; der Shortcut öffnet die Seite. Szenen `v3_stille_einrichten`, `v3_stille_einrichten_offen` (mit Mini-Leiste), bei Schrift 2,0 auch 412 dp breit und `v3_stille_einrichten_quer`; `v3_klang_stimme`, `v3_klang_stimme_ohne`, `v3_stille_ton_und_welle` (Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE).
