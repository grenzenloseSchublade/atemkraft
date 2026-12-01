# Atemkraft 3 – Objektmodell (E2)

Stand: 2026-12-01 · Status: **Entwurf** · Ebene E2 nach [GESTALTUNG.md](../GESTALTUNG.md) §1, Schritt 2 (§5). Stützt
sich auf [gesamtkonzept.md](gesamtkonzept.md) (Kern-Aufgaben K1–K10, Entwurf). Methode: objektorientierte UX nach ORCA
(**O**bjekte, **R**elationen, **C**TAs = Aktionen, **A**ttribute = Eigenschaften), erst die Dinge, dann die Bildschirme.

Abgeglichen mit dem Code von 2.11 (nur gelesen): Room `atemkraft.db` v8 (`data/local/LogEntryEntity.kt`,
`SavedPatternEntity.kt`), DataStore `settings` (`data/SettingsRepository.kt`, `SettingsModels.kt`), Sicherung
`atemkraft-muster` v2 (`data/PatternBackup.kt`), Inhalte in `data/*.kt`, Modell in `domain/*.kt`. Pfade relativ zu
`app/src/main/java/app/atemkraft/`. Kürzel wie in [gesamtkonzept.md](gesamtkonzept.md).

Spalte **gespeichert**: *Inhalt* = fest in der App (`:core:content`), *Room*, *DataStore*, *Datei* (`files/`), *Laufzeit*
= nur während der Sitzung. Neues Gespeichertes braucht im selben Commit SECURITY.md und PRIVACY.md (SEC-PRIV-04).

## 1. Objekte

### Übung
Eine angeleitete Atemübung oder eine Gewohnheit zum Nachlesen. 20 eingebaut (17 angeleitet, 3 Gewohnheiten ohne
Sitzung: SKY, Buteyko, Nasenatmung; 2 intensiv), dazu Muster des Tages und eigene Muster als erzeugte Übungen (B).

| | |
|---|---|
| Eigenschaften (heute, `domain/Exercise.kt`) | `id` (eingefroren), Name, Familie (Beruhigen, Aktivieren, Ausgleichen, Atem schulen), Kurzbeschreibung, Wirkung und Detail, Segmente und Runden, Anleitung, Vorsicht (`cautions`, `caution`), Quellen, Studienlage, Lehre (`lore`), angeleitet ja/nein, erzeugt, aktivierend, „Danach Stille“ erlaubt |
| Eigenschaften (neu, Inhalt) | Körperzonen „setzt hier an“ (RN-3, RN-8), Atemform-Merkmale für das Register (lang aus, mit Halten – aus den Segmenten berechnet), Eignung nach Tageszeit für den Vorschlag (D30), Zuordnung zu den Wörtern „Wie ist dir gerade?“ (RN-2), Siehe-auch-Begriffe (RN-3) |
| Gespeichert je Übung | DataStore: ◉ „Tut mir gut“ (`marked_exercises`), Anpassungen `iv_<id>_{dur,in,hold,ex,still}`, Sicherheits-Bestätigung (`safety_acknowledged_ids`, Schlüssel nach `SafetySettings.keyOf`) |
| Beziehungen | hat 1 Studienlage und n Quellen; hat 0–1 Lehre; setzt an 1–3 Zonen an; erklärt n Begriffe; gehört zu 1 Familie und n Anlässen; erzeugt n Sitzungen und Einträge; Muster wird zur Übung (`muster-<id>`) |
| Aktionen | **Beginnen** (Haupt), Anpassen, ◉ Tut mir gut, Unter der Form (Tafel), Am Körper, Als Muster duplizieren, „Wo bin ich?“ (während der Sitzung) |
| Darstellungen | Form im Raum (RN-1, Atemfigur), Zeile mit Studienlage und Rhythmuskurve (RN-2, RN-13, RN-14; Übungen ohne Sitzung ohne Kurve), Tafel mit Vorschau in der Atemfigur (RN-3, RN-15), Kurz-Tafel als Blatt (Verweis aus Ebene 2, [navigation.md](navigation.md) §3), Zeile in Meins mit Rhythmuskurve (RN-6). Die Atemfigur nur, wo geatmet wird oder ein Atemzug startet ([designsystem-v3](designsystem-v3.md) KOMP-04) |

### Muster
Ein eigener Atemrhythmus: im Editor gebaut oder als Muster des Tages gespeichert. Das Muster des Tages selbst ist
deterministisch und nicht gespeichert (`domain/RandomPatternGenerator.kt`).

| | |
|---|---|
| Eigenschaften (Room `saved_patterns`, 14 Felder) | `id`, Name (≤ 80 Zeichen), Ein/Halten voll/Aus/Halten leer (Zusammenfassung), aktivierend, angelegt am (Teil der Import-Identität), Herkunft `daily`/`custom`, Dauer in Minuten, freie Folge `phases` („in:4,hold:1,out:6“, 2–12 Phasen, je 1–30 s), Vorfassung (`previousPhases`, `previousMinutes`, `previousName`) |
| Beziehungen | wird zu 1 Übung (`muster-<id>`); entsteht aus 1 Startpunkt (4·6, Box, 4-7-8, Seufzer, Viloma I, Wechsel) oder dem Muster des Tages; hat n Einträge |
| Aktionen | **Neu** (Startpunkt), Bearbeiten (Auto-Speichern 800 ms + Vorfassung), Speichern (Diskette, nur bei Neu), Umbenennen, Duplizieren, Vorfassung wiederherstellen, Löschen (zweistufig), Würfeln (Tagesmuster), Vorschau mit Ton, Beginnen |
| Darstellungen | Zeile „Abendwelle · 4 s ein · 8 s aus · 10 min“ mit Rhythmuskurve (RN-6), Muster des Tages als Blatt (RN-26), Startpunkt-Blatt (RN-28), Editor (RN-27), Muster-Tafel (RN-31) |

### Sitzung
Ein Lauf aus Segmenten: Atmen, Stille oder Atmen → Stille ([ablauf-kern.md](../spec/ablauf-kern.md)). Nicht gespeichert;
ihr Ende schreibt einen Eintrag.

| | |
|---|---|
| Eigenschaften (Laufzeit, `SessionPlan`, `EngineState`) | Plan `[Breath]`, `[Silence]`, `[Breath, Silence]`; Zustand Countdown, läuft, Pause, Warten (Halten offen), Stille, Nachklang, Ende; Phase und Phasenwort, Runde, Restzeit, stumm; Führung (Figur, dunkel, Welle, Ton, Stimme) aus den Einstellungen |
| Eigenschaften (neu) | Befinden vorher (Wort aus RN-2, wenn gewählt) – wandert in den Eintrag |
| Beziehungen | gehört zu 1 Übung (oder nur Stille); erzeugt 0–1 Eintrag (auslaufend immer, vorzeitig ab 1 min, B); höchstens 1 Sitzung läuft (Ersetzen = `EndReason.REPLACED`) |
| Aktionen | Pause/Weiter (tippen), „Wo bin ich?“ (lang drücken), In die Stille (nach unten), Beenden, Minimieren (Zurück), Von vorne, Stumm; außen: Benachrichtigung, Kopfhörertaste |
| Darstellungen | Vollbild RN-18, RN-4, RN-19, RN-20, RN-25, RN-5, RN-21, jeweils mit der Atemfigur; Mini-Leiste RN-22 (kleine Atemfigur nach Einstellung); Benachrichtigung RN-39 (Sperrbildschirm ohne Übungsname) |

### Eintrag
Ein Logbuch-Eintrag: was du wann wie lange geübt hast, und wie es dir danach ging.

| | |
|---|---|
| Eigenschaften (Room `log_entries`, 10 Felder) | `id`, Übungs-ID und -Name, Familie, Beginn, Dauer, Runden, Art (Atemübung/Meditation), Befinden danach, Stille-Anteil |
| Eigenschaften (neu, Lücke) | **Befinden vorher** („vorher angespannt“, RN-6) und **Körperzone** („gespürt im Bauch“, RN-5, RN-6) – fehlen in Room und Sicherung |
| Beziehungen | gehört zu 1 Übung oder Muster (Name bleibt, auch wenn das Muster gelöscht ist); hat 0–1 Befinden danach, 0–1 vorher, 0–1 Zone |
| Aktionen | ansehen, Befinden setzen/ändern/entfernen, Zone setzen, löschen; Übung öffnen; alle leeren (Einstellungen, zweistufig) |
| Darstellungen | Woche mit schlichten Punkten und Minuten (RN-6; ein Punkt je Sitzung, Strich für Tage ohne Übung, keine Figur), Zeile (RN-6, RN-29), Eintrag-Blatt (RN-30); Summe „An vier Tagen, zusammen etwa 50 min“ – zählen, nicht bewerten |

### Befinden
Wie es dir geht, in Worten – nie als Zahl.

| | |
|---|---|
| Eigenschaften | **danach** (`domain/Feeling.kt`, eingefroren): ruhiger · wie vorher · unruhiger, nach Aktivierendem wacher · wie vorher · müder; **vorher** (neu, RN-2): angespannt · erschöpft · zerstreut · noch nicht da |
| Beziehungen | danach und vorher gehören zu 1 Eintrag; ein Wort vorher führt zu n Übungen (wie heute die Anlässe, `data/Situations.kt`) |
| Aktionen | wählen (RN-1/RN-2, RN-5, RN-21), ändern (RN-30), abschalten („Befinden fragen“, DataStore `feeling_prompt`) |
| Darstellungen | Wort-Chips ohne Häkchen (Leitplanke 4), „vorher angespannt · danach ruhiger“ in der Zeile |
| Zuordnung Wort → Anlass (Vorschlag, F3) | angespannt → Akuter Stress, Kurzatmig oder aufgeregt · erschöpft → Erschöpft oder ausgelaugt · zerstreut → Konzentration & Fokus · noch nicht da → Ankommen · ohne Wort, nur Register: Vor dem Einschlafen, Wach & energiegeladen werden |

### Zone
Eine Gegend des Körpers, an der eine Übung ansetzt und wo du etwas spürst.

| | |
|---|---|
| Eigenschaften (Inhalt, neu) | Name, Anatomie-Text mit Studienlage (RN-9), Energetik-Text als Lehre mit Quelle (RN-10), Spür-Anleitung (RN-8), Bild-Bereich der Figur |
| Werte | Atlas: Nase & Hals · Brust & Zwerchfell · Bauch (RN-8); Befinden: Kopf · Brust · Bauch (RN-5) – **zwei Listen, siehe O1** |
| Heute | `data/LearnContent.kt` `BodyTopic` (Nase, Lunge, Zwerchfell, Herz, je mit Übung), `domain/YogaLore.kt` fünf *vāyus* mit Figur |
| Beziehungen | n Übungen setzen hier an; n Begriffe (*iḍā*, *piṅgalā*, *bandha*); n Einträge (gespürt) |
| Aktionen | ansehen, Schicht wechseln (Anatomie/Energetik), Übung beginnen, beim Nachspüren antippen |
| Darstellungen | Körperfigur (RN-8 bis RN-10), Zeile „Am Körper: Nase & Hals · setzt hier an“ (RN-3), Zonen-Blatt (Verweis aus Ebene 2), Zonen-Knöpfe beim Nachspüren (RN-5) |

### Kapitel
Ein Lesetext im Wissen.

| | |
|---|---|
| Eigenschaften (Inhalt) | Titel, Untertitel, Abschnitte, Art (Lehre · Studien · Körper), Quellen; heute `data/Atemlehre.kt`, `Pranayama.kt`, `YogaLehre.kt`, `LearnContent.kt` (Ein Atemzug, Zeitstrahl 5 Punkte) |
| Werte (RN-7) | Atemlehre, Pranayama (beide → Yoga-Lehre RN-38), Begriffe, Wie sicher ist das Wissen?, Der Körper beim Atmen; „Woher das Atmen kommt“ (Zeitstrahl, B – Ort in RN-7 fehlt, O4) |
| Beziehungen | verweist auf n Übungen („Üben ›“), n Begriffe, n Zonen, n Quellen |
| Aktionen | lesen, **vorlesen lassen** (neu, RN-7: braucht Stimme oder Systemstimme, kein Netz), zur Übung |
| Darstellungen | Band in Wissen (RN-7), Lese-Seite (RN-38), Register „Wege hinein“ (Körper, Atemform, Anlass, A–Z) |

### Begriff
Ein Wort der Lehre oder des Körpers, kurz erklärt.

| | |
|---|---|
| Eigenschaften (Inhalt, `data/Glossary.kt`) | Name (Sanskrit *kursiv* mit Diakritika), Erklärung; 31 Begriffe in 2 Gruppen |
| Beziehungen | in n Kapiteln, Tafeln und Zonen als Verweis; gehört zu Lehre oder Körper |
| Aktionen | öffnen (Blatt), in der Liste suchen |
| Darstellungen | Verweis im Text, Begriff-Blatt, Liste RN-37, „Siehe auch“ (RN-3) |

### Quelle
Ein Beleg: Studie, Übersicht oder Schrift der Lehre.

| | |
|---|---|
| Eigenschaften | Zitat und Kennung (`domain/Taxonomy.kt` `Reference`, Inhalt `data/Refs.kt`); Art Studie oder Lehre; für Studien die Stufe `EvidenceLevel`: gut belegt · in Studien geprüft · kaum untersucht |
| Beziehungen | belegt n Übungen, Zonen (Anatomie) und Kapitel; Lehre-Quellen (z. B. Hatha Yoga Pradipika 2,7–2,10) nie in Studienfarbe |
| Aktionen | lesen; Kennung öffnen nur im Browser per Tipp (wie „Quellcode“ in Über; O5) |
| Darstellungen | Zeile unter Studienlage bzw. Lehre (RN-3, RN-9, RN-10), Blatt „Wie sicher ist das Wissen?“ (RN-7) |

### Stimme
Eine geladene Sprachstimme für Ansagen, Body-Scan und Vorlesen.

| | |
|---|---|
| Eigenschaften (`domain/VoiceCatalog.kt`, 6 Piper-Stimmen) | `id` und `dirName` (eingefroren), Name, Geschlecht, Qualität, Größe und SHA-256 (gepinnt), Lizenz („nur nicht kommerziell“), Rechteinhaber, Hörprobe im Paket |
| Gespeichert | Datei `files/tts/<dirName>` (bis 130 MB); Wahl in DataStore `med_neural_voice` |
| Beziehungen | spricht n Sitzungen und Kapitel; ohne Stimme: Systemstimme |
| Aktionen | Hörprobe, **Laden** (einziges Netz, per Tipp), Wählen, Löschen; Fehler: kein Netz, zu wenig Speicher, beschädigt |
| Darstellungen | Seite Stimmen (RN-33), „Stimme laden ›“ in Klang & Stimme (RN-24) und Einstellungen (RN-11) |

### Einstellung
Eine Wahl, wie die App führt und was sie zeigt.

| | |
|---|---|
| Eigenschaften (heute) | DataStore `settings`, 44 Schlüssel (38 aktiv): Klang (Lautstärke, Nachhall, Ton-Art, Wechsel betonen, Phasen ansagen, Vibration, Welle), Anzeige (ausblenden, Ring, Sekunden, nächste Phase, Nachklang), Meditation (Dauer, Gongs, Anleitung, Body-Scan, Vorher atmen, Zum Einschlafen, Stimme), Sicherheit, Befinden fragen, Serie, Willkommen, Erinnerung |
| Eigenschaften (neu, RN-11) | **Atemfigur** (Glut-Welle · Lichtkiesel · Kurve mit Stift; Standard Glut-Welle, Entscheidung 2026-12-01), **Beim Atmen dunkel**, Gesten beim Atmen, Bewegung reduzieren (zusätzlich zur Systemeinstellung), Vorschlag nach Tageszeit (O6) |
| Zuordnung | „Führen mit Welle · Ton · Stimme“ (RN-11) = `cue_haptic_wave` · `sound_mode_name` · `cue_speak_phases`; keine neuen Schlüssel |
| Ohne Ort im Raum | `own_collection`, `own_history_weeks_open` (Pager und Wochen in „Meins“), `show_session_seconds` (RN-4 zeigt keine Sekunden), `show_streak` (F1) – Schlüssel bleiben lesbar (Golden-Liste, [v3-migration.md](../spec/v3-migration.md) §1) |
| Aktionen | ändern, Vorschau (Gong, Figur), Logbuch leeren, Sicherung exportieren/importieren |
| Darstellungen | Seite Einstellungen nach der Frage der Person (RN-11: „Wie sieht die Form aus?“, „Wie führt sie dich?“, „Wie bedienst du sie?“, „Was bleibt bei dir?“), Statuszeile in RN-4, Klang & Stimme (RN-24) |

### Erinnerung
Eine leise, lokale Benachrichtigung zu einer Uhrzeit.

| | |
|---|---|
| Eigenschaften (`ReminderSettings`) | an/aus (ab Werk aus), Uhrzeit im 15-min-Raster (ab Werk 8:00), Wochentage (mindestens einer); System: Job 2900, Kanal `reminder` (eingefroren) |
| Beziehungen | öffnet die zuletzt geübte Übung (aus dem Logbuch) |
| Aktionen | stellen, abschalten; Hinweis, wenn das System sie blockiert |
| Darstellungen | Seite Erinnerung (RN-34), Benachrichtigung „Zeit für ein paar Atemzüge?“ (RN-39) |

## 2. Beziehungen (Matrix)

Zeile verweist auf Spalte; Zahl = wie viele. Leer = keine Beziehung.

| | Übung | Muster | Sitzung | Eintrag | Befinden | Zone | Kapitel | Begriff | Quelle | Stimme |
|---|---|---|---|---|---|---|---|---|---|---|
| **Übung** | n (Siehe auch) | | n | n | n (vorher) | 1–3 | | n | n | |
| **Muster** | 1 (wird zu) | | n | n | | | | | | |
| **Sitzung** | 1 | 0–1 | | 0–1 | 0–1 (vorher) | | | | | 0–1 |
| **Eintrag** | 1 | 0–1 | | | 0–2 | 0–1 | | | | |
| **Zone** | n | | | | | | | n | n | |
| **Kapitel** | n | | | | | n | | n | n | 0–1 |
| **Begriff** | n | | | | | n | n | | n | |

## 3. Abgleich mit dem Speicher und „nichts geht verloren“

| Objekt | heute gespeichert | v3 | Änderung | Pflicht im selben Commit |
|---|---|---|---|---|
| Eintrag | Room `log_entries` (10), Sicherung `logbook` | + `feelingBefore`, + `zone` (beide optional) | Room v9, Migration 8 → 9 nur `ADD COLUMN`; Sicherung Version 3 mit Lesen von v1–v2 | SECURITY.md, PRIVACY.md (SEC-PRIV-04), Migrationstest, Fixture v3 |
| Muster | Room `saved_patterns` (14), Sicherung `patterns` | unverändert | – | – |
| Übung | DataStore: ◉, `iv_*`, Bestätigungen | unverändert; neue Inhalte nur in `:core:content` | IDs eingefroren | Golden-Liste IDs |
| Einstellung | DataStore 44 Schlüssel | + Atemfigur, + Beim Atmen dunkel, + Gesten, + Bewegung reduzieren | neue Schlüssel; alte bleiben lesbar, auch ohne Ort | SECURITY.md, PRIVACY.md, Golden-Liste Schlüssel, Sicherung `settings` |
| Stimme | `files/tts/`, `med_neural_voice` | + Vorlesen von Kapiteln | keine neue Verbindung | – |
| Erinnerung | 3 Schlüssel, Job 2900 | unverändert | Ziel „zuletzt geübt“ im Raum ([navigation.md](navigation.md) §6) | – |
| Sitzung, Befinden, Zone, Kapitel, Begriff, Quelle | nicht gespeichert bzw. Inhalt | Inhalt wächst (Zonen, Tageszeit, Wort-Zuordnung) | – | Texte gegen `config/health-claims.txt` |

Weitere Dinge aus 2.11, die kein eigenes Objekt werden: **Familie** und **Anlass** (Eigenschaften der Übung, Register in
RN-13), **Filter** (Bis 3 min, Ohne Halten, Aus dem Yoga – in RN-13/RN-14), **Anpassung** (Eigenschaft der Übung je
Person, Blatt RN-16), **Sicherung** (Aktion an Eintrag, Muster und Einstellung, RN-35), **Willkommen** (wird Erststart
RN-32).

## 4. Offene Fragen

| # | Frage | Empfehlung |
|---|---|---|
| O1 | Zwei Zonenlisten: Nachspüren „Kopf · Brust · Bauch“ (RN-5), Atlas „Nase & Hals · Brust & Zwerchfell · Bauch“ (RN-8). | Eine Liste für beides, damit ein Eintrag „gespürt im Bauch“ zur Zone der Körperfigur führt; Vorschlag „Kopf & Hals · Brust · Bauch“. |
| O2 | Befinden vorher und Zone speichern (neue Felder)? | ja, optional, nur lokal, mit Sicherung v3; Datenschutz-Texte ergänzen. |
| O3 | Ist „Sitzung“ ein Objekt der Oberfläche oder nur Ablauf? | nur Ablauf; die Person sieht Übung und Eintrag. |
| O4 | Zeitstrahl „Woher das Atmen kommt“ hat in RN-7 keinen Platz. | als Kapitel unter „Was die Yoga-Lehre sagt“. |
| O5 | Quellen als Link (öffnet den Browser) oder nur als Text? | wie heute Über: Link nur per Tipp, Hinweis „öffnet den Browser“; kein Netz in der App. |
| O6 | Vorschlag nach Tageszeit abschaltbar? | ja, als Einstellung „Vorschlag nach Tageszeit“, ab Werk an. |
