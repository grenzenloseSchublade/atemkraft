# Bestand Atemkraft 2.11 – alle Funktionen (Code-Prüfung 2026-12-01)

Pfade relativ zu app/src/main/java/app/atemkraft/ (Repo /home/hanshans/Entwicklung/atemkraft, nur lesen).

## Zahlen
20 Übungen (BuiltInExercises.kt): 17 angeleitet, 3 Programme ohne Sitzung (SKY, Buteyko, Nasenatmung), 2 intensiv
(Wim Hof, Feueratmung, caution). + Muster des Tages + eigene Muster. 4 Familien (Beruhigen, Aktivieren, Ausgleichen,
Atem schulen) + Gruppe Gewohnheiten. 7 Anlässe (Situations.kt): Akuter Stress, Kurzatmig oder aufgeregt, Vor dem
Einschlafen, Konzentration & Fokus, Wach & energiegeladen werden, Erschöpft oder ausgelaugt, Ankommen. 3 Filter (Bis 3 min,
Ohne Halten, Aus dem Yoga). 3 Studienlagen (gut belegt, in Studien geprüft, kaum untersucht). Befinden: ruhiger/wie
vorher/unruhiger bzw. bei aktivierenden wacher/wie vorher/müder. 31 Begriffe in 2 Gruppen. Zeitstrahl 5 Punkte.
6 Piper-Stimmen. 44 DataStore-Schlüssel (38 aktiv) + iv_<id>_{dur,in,hold,ex,still}. Room v8: log_entries (10 Felder),
saved_patterns (14 Felder, mit Vorfassung).

## Navigation
4 Tabs (Atmen, Meins, Meditation, Lernen), Stack je Tab; Push-Seiten Detail, PatternEditor, Settings, Voices, Logbook,
Glossary, OwnCreations, OwnFavorites, About, YogaLehre, Programs (verwaist), Atemlehre/Pranayama (nur Debug).
Tab-Leiste in der Tiefe einklappbar; quer Rail < 480 dp.

## Start/Atmen (ui/home)
Liste: Willkommenskarte („Neu hier?“, Resonanz 3 min, Gesundheitshinweis, ✕) oder „Weiter: <letzte> ›“; Befinden-Block;
„Muster des Tages ›“; Übungen mit Filterreihe; 4 Familien; Gewohnheiten. Übungskarte: Name, Chips („nur gesund &
ausgeruht“, „zum Nachlesen“), ◉, Mini-Kurve + Dauer, ein Satz.

## Suche/Anlässe/Filter
Suchfeld „Wie fühlst du dich?“ + 7 Anlass-Chips (entweder–oder). Anlass: Begründungssatz, ⚠-Zeile bei Intensivem,
Empfehlungen, Untergruppe „Kräftig“, „Mehr: <Familie> ›“. Suche: Alltagswörter, Familien, Namen, Ziffern („478“),
Trefferzahl; „Yoga“ → „Pranayama ›“; leer „Nichts gefunden“ + Hinweis. Filter UND-verknüpft, Trefferzahl, leer
„Keine Übung passt zu allen Filtern“ + „Filter zurücksetzen“. Suche ignoriert Symptom-/Diagnosewörter.

## Muster des Tages, Editor, eigene Muster
Blatt Muster des Tages: Karte, ↻ neu würfeln, ◉ in Meins speichern, Tipp → Detail, „Selbst gestalten ›“ → Editor.
Editor: 2–12 Phasen Ein/Halten/Aus je 1–30 s, Infozeile Atemzüge/min, Kurve mit Griffen ziehen, Werkzeugleiste
(Stepper, + Ein/+ Halten/+ Aus, Löschen), Ablauf-Liste, „intensiv“-Warnkarte (Halten > 10 s voll/> 8 s leer, > 20/min),
„Aus der Yoga-Lehre“, Startleiste, Vorschau mit Ton. Startpunkte: 4·6, Box, 4-7-8, Seufzer, Viloma I, Wechsel.
Dialoge: Umbenennen (≤ 80 Zeichen), „Muster speichern?“ Speichern/Verwerfen. Neu = Diskette; Bearbeiten = Auto-Speichern
800 ms + Vorfassung.

## Detailseite
Kopf: ◉ Tut mir gut, ✎ (eigene/generierte), Löschen zweistufig. Meta: Familie, Studienlage-Chip (→ Blatt Studienlage),
Vorsicht-Chip, Charakter; Kurzbeschreibung; Rhythmuskurve mit laufendem Punkt; „Zuletzt geübt“; Programme: Hinweis ohne
Sitzung. ⚠-Zeile → „Hinweise & Sicherheit“. Aufklapper: Anleitung, Hinweise & Sicherheit, Was passiert (Körper | Lehre,
Atemfigur, Begriffe als Links → Begriff-Blatt), Quellen. Eigene: Duplizieren, Vorfassung wiederherstellen. Startleiste
„Anpassen · … ›“ + „Starten · ca. X min“ + ↺. Anpassen-Blatt: Dauer/Runden, „Danach Stille“ (aus/1–60 min), Phasen
anpassen; je Übung gespeichert.

## Übung läuft
Kopf: minimieren, „Danach in die Stille“, Ton. „Name · Runde x von y“; Kreis mit Phasenwort und Sekunden; Leitsatz,
„Als Nächstes“. Von vorne, Pause/Weiter (auch Tipp auf Kreis), Beenden. Zustände: Countdown 3 s, läuft, Pause, Warten
auf dich (offene Phasen, z. B. Wim Hof Halten → „Weiter“), fertig. Ruhe-Ansicht nach 5 s (Leisten weg). Nachklang 18 s.
Mini-Leisten app-weit, Zurück minimiert. Sicherheitsdialog „Intensive Übung“ (Liste, „Verstanden, starten“/„Abbrechen“),
je Übung bestätigt, außer „immer zeigen“.

## Stille/Meditation
Zeitring 1–60 min, 5-min-Raster, ∞ offen (zählt hoch). Blatt Klang & Stimme: Gong aus/Start & Ende/alle N min (3/5/10/15),
Anleitung aus/Stille/Body-Scan (15 Sätze), Vorher atmen (aus/1–10 min Resonanz), Ende mit Gong/Zum Einschlafen
(kein End-Gong, letzte 2 min still, Bildschirm darf aus), „Stimme laden ›“. Gong-Vorschau. Atmen → Stille als ein
Ablauf und ein Eintrag „X → Stille“. Overlay: Ring, Zeit, Pause, Ende.

## Ende/Befinden
„✓ Geschafft“, „Spür kurz nach, wie es dir geht.“, Befinden-Reihe, Nochmal, Ende; ◉ und Ton im Kopf; einmaliger Hinweis
„nur auf dem Gerät“. Eintrag: auslaufend immer, vorzeitig ab 1 min; Meditation Ende-Seite ab 1 min. Benachrichtigungs-
Erlaubnis einmal nach der ersten Sitzung.

## Meins/Logbuch
Woche mit Punkten + Minuten, aufklappbar auf 4 Wochen; „Zuletzt geübt“; „Logbuch ›“; Serie „N Tage in Folge“
(abschaltbar). Sammlungen „Eigene Kreationen · Tut mir gut“ als Karten-Pager, „+ Neu“; Listen-Seiten. Logbuch: Heute,
Gestern, Letzte 7 Tage, Monate; Zeile → Detail. Eintrag-Blatt: Befinden setzen/ändern/entfernen, Eintrag löschen.

## Gewohnheiten
Nasenatmung, Buteyko, SKY als Lese-Detailseiten ohne Startleiste.

## Lernen
„Ein Atemzug“: Figur Körper | Lehre, Punkte Nase, Lunge, Zwerchfell, Herz, „Spüren mit: <Übung> ›“. „Yoga-Lehre ›“:
vier Phasen, fünf vāyus (interaktive Figur), Grundregeln, Grundlagen, Techniken mit „Üben ›“, Die Muster, Weitere
Einflüsse, Quellen. Zeitstrahl „Woher das Atmen kommt“. Begriffe (2 Gruppen, aufklappbar). „Über Atemkraft ›“.

## Einstellungen
Während der Übung – Klang: Lautstärke leise/mittel/laut, Gong-Nachhall kurz/lang. Atemübung: Ton aus/Töne/Dauerton
(+ „Wie funktioniert das?“), Wechsel betonen sanft/mittel/stärker, Phasen ansagen, Vibration, Vibration als Welle,
Danach in die Stille, Sicherheitshinweis immer zeigen. Anzeige: automatisch ausblenden, Fortschrittsring, Sekunden im
Kreis, Nächste Phase, Nachklang. Meditation: ausblenden, Ring, Zeit, Stimme ›. Erinnerung: an/aus, Uhrzeit (15 min),
Tage Mo–So, Hinweis wenn blockiert. Logbuch & Befinden: Befinden fragen, Serie zeigen, Logbuch leeren (zweistufig).
Sicherung. Über. Hinweis bei zurückgesetzter Einstellungsdatei.

## Stimmen
Herkunftssatz; je Stimme Geschlecht, Qualität, MB, „nur nicht kommerziell“; Hörprobe, Laden, Wählen, Löschen;
Fortschritt (vorbereiten, laden, entpacken); Fehler kein Netz, zu wenig Speicher, beschädigt. Ohne Stimme: Systemstimme.

## Erinnerung/Benachrichtigung
„Zeit für ein paar Atemzüge?“ → zuletzt geübte Übung. Sitzungs-Benachrichtigung (Sperrbildschirm ohne Übungsname):
„Atemübung läuft“/„Meditation läuft“/„X verbleibend“, Pause/Weiter, Beenden. MediaSession (Kopfhörertaste).

## Sicherung
Export JSON (Kreationen, Logbuch mit Befinden, Markierungen, Einstellungen, Anpassungen). Import: Vorschau „In der Datei“
(Zahlen), „Einstellungen ersetzen“, Übernehmen/Abbrechen, Ergebnis „✓ n neu · m vorhanden“; Fehler (keine Sicherung,
zu groß, nichts, übersprungen, abgeschnitten, Lese-/Schreibfehler). „Beim Handywechsel?“. Kein Auto-Backup.

## Über
Version, Beschreibung, Gesundheitshinweis + Haftung, Quellcode, Datenschutz, Lizenzen (zu), letzter Hintergrundfehler,
„Kein Browser gefunden“.

## Erststart
Kein Onboarding: Willkommenskarte, Erlaubnis nach erster Sitzung, einmaliger Befinden-Hinweis.

## Querformat/Tablet
Rail < 480 dp Höhe, Kopf klappt weg, Inhalt ≤ 600 dp mittig, Startleiste kompakt; zweispaltig nicht gebaut.

## Shortcuts/Medien
Statisch: Resonanz, Meditation; dynamisch „Zuletzt: X“. Keine Widgets, keine Kachel, kein Wear. Audiofokus mit Ducking,
Kopfhörer ab = stumm, Wakelock. Töne, Dauerton, Haptik mit Atemwelle, Phasenstimme.

## Leer/Fehler
Meins leer, Tut mir gut leer, Verlauf leer („Erste Übung: …“), „Noch keine Sitzung“, Filter leer, Suche leer, keine
deutsche Sprachausgabe, Stimmen-Fehler, Import-Fehler, Einstellungen zurückgesetzt, Hintergrundfehler, Erinnerung
blockiert, fehlendes Muster → zurück.
