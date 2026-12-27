# Spezifikation: Einstellungen und Rand (v3, Scheibe 7)

Stand 2026-12-02, Neubau v3.0 Scheibe 7, Pakete P1 (Einstellungen vollständig, Anzeige beim Atmen, „Logbuch leeren“), P2 (Stimmen, Erinnerung), P3 (Sicherung, Über) und P4 (Erststart, Rand, Leer und Fehler). Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-ablauf.md](v3-ablauf.md), [v3-stille.md](v3-stille.md) und [v3-meins.md](v3-meins.md) auf. Grundlage: Tafeln RN-11, RN-50, RN-57, RN-33, RN-33b, RN-34, RN-54, RN-35, RN-55, RN-55b, RN-55c, RN-36, RN-42 („Keine deutsche Sprachausgabe“, „Einstellungen zurückgesetzt“, „Stimme lädt nicht“, „Benachrichtigungen aus“, „Sicherung klappt nicht“, „Über, nach einem Fehler“), Abdeckung Nr. 151–188, Entscheidungen 2026-11-27 (S7 „Einstellungen nach der Frage der Person“) und 2026-12-01 („Beim Atmen dunkel“ ab Werk aus, Serie ab Werk aus). Erststart und Rand folgen in P4.

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| ViewModel | `:feature:einstellungen` `EinstellungenViewModel` | liest `SettingsRepository` (Figur, dunkel, Führung, `sessionDisplay`, `meditationDisplay`, `safetySettings`, `feelingPrompt`, `showStreak`, `settingsResetPending`) und `LogbookRepository.count`; gewählte Stimme und Sprachausgabe aus der Fabrik (`AppContainer.einstellungenViewModelFactory`, wie „Stille einrichten“); schreibt nur mit den Funktionen, die 2.11 nutzt, im App-Scope |
| Seite | `EinstellungenScreen` (Kopf, Hinweis, Schichten), `EinstellungenAbschnitte.kt` (die Gruppen), `EinstellungenTeilScreen` (Unterseiten „Beim Atmen“, „In der Stille“) | Seitentyp Einstellungen: eine Spalte ≤ `ContentMaxWidth`, mittig, auch quer; unten die Mini-Leiste |
| Schichten | `ToneSheet` (RN-50), `ClearLogSheet` (RN-57) | `AtemSheet` mit `paneTitle`, Wege erst nach dem Schließen (`closeThen`) |
| Schale | `EinstellungenWege.kt` (`einstellungenGraph`, `einstellungenActions`, `ErinnerungDestination`, `SicherungDestination`), `EinstellungenRoute(fromMore)`, `EinstellungenTeilRoute(teil)`, `StimmenRoute(back)`, `ErinnerungRoute`, `SicherungRoute(back)`, `UeberRoute(back)` | Ebene 1 aus „Mehr“, Zurück öffnet Mehr wieder (NF6); „Beim Atmen ›“, „In der Stille ›“, „Stimmen ›“, „Erinnerung ›“, „Sicherung ›“ und „Über Atemkraft ›“ Ebene 2; „Über“ aus „Mehr“ Ebene 1 (Zurück öffnet Mehr) |
| Sicherung | `SicherungViewModel` (Port `BackupFiles`), `SicherungScreen`; Fabrik `AppContainer.sicherungViewModelFactory` (`ContentBackupFiles` über den `ContentResolver`) | dieselbe Datenlogik wie 2.11 (`PatternTransferService`: export, read mit Grenzen, apply mit Zusammenführen); Dateiauswahl der Schale (`CreateDocument`, `OpenDocument`, Storage Access Framework, keine Berechtigung); IO auf `Dispatchers.IO` und `NonCancellable`; jeder Fehler ein Zustand ohne Ausnahmetext; die Vorschau lebt im ViewModel (übersteht Drehen, nicht den Prozess-Tod) |
| Über | `UeberScreen` (Inhalt und Parameter); Version aus `BuildConfig` der Schale, Hintergrundfehler aus `UncaughtErrors.last`, Links aus `AppLinks` (`:core:content`), Lizenzen aus `ThirdParty` und `VoiceCatalog` | „Begriffe“ über `openReading` (aus den Einstellungen tritt Begriffe an die Stelle von Über, Tiefe ≤ 2; `WissenBack.SETTINGS`/`ABOUT`); Browser über `LocalUriHandler`, ohne Browser „Kein Browser gefunden …“ unter dem angetippten Link |
| Stimmen | `StimmenViewModel` (Port `VoiceControls`), `StimmenScreen`; Fabrik `AppContainer.stimmenViewModelFactory` | liest `VoiceModelManager.states`, `neural_voice` und die Sprachausgabe des Kerns; schreibt wie 2.11 (`VoiceSamplePlayer`, `VoiceModelManager.download`); seit P5-6 ohne die Abläufe von 2.11: Wählen schreibt `med_neural_voice`, Löschen wählt ab und lässt den Kern erst das Modell freigeben, dann die Dateien löschen (`EngineRuntime.deleteVoice`); Abbrechen = löschen wie 2.11 |
| Erinnerung | `ErinnerungViewModel`, `ErinnerungScreen` mit `UhrzeitSheet`; Fabrik `AppContainer.erinnerungViewModelFactory` | liest und schreibt `reminder_enabled`, `reminder_minute`, `reminder_days` mit den Funktionen von 2.11; geplant wird wie bisher im `AppContainer` bei jeder Änderung |
| Erinnerung still beim Atmen | `ReminderDependencies.sessionRunning()` (Vorgabe false), `AtemkraftApplication` → `AppContainer.sessionRunning()` | Nur die Vorschau kennt den Kern; läuft dort etwas (Countdown, Atmen, Pause, Stille), zeigt der Job nichts und plant die nächste. Legt den Kern nicht an. Release: immer false, Verhalten wie bisher. |
| Ablauf | `:feature:ablauf` `AblaufUiState` (`showSeconds`/`phaseSecondsLeft`, `showNext`/`upcoming`, `showProgress`/`breathProgress`), `AblaufOverlay.BreathMiddle` | die drei Anzeige-Schalter wirken beim Atmen |

## Anatomie (RN-11)

Seit dem Entscheid des Eigentümers 2026-12-05 („Einstellungen ≤ 5 Gruppen à ≤ 4 Zeilen, Rest auf Unterseiten, kein „an/aus“ neben dem Schalter, Atemfigur-Wahl als Bildkacheln“, Paket S5): fünf Gruppen, je ein Substantiv als `SectionHeader` (die leise Frage unter dem Kopf entfällt), Zeilen als `ListRow` oder `SwitchRow` am Textrand, ohne Bänder und Linien.

| Gruppe | Inhalt |
|---|---|
| Hinweis (nur nach beschädigter Datei) | Band oben: „Deine Einstellungen wurden zurückgesetzt, weil ihre Datei beschädigt war. …“ als Status (eine Ansage), Knopf „Verstanden“. Er steht, bis „Verstanden“ getippt ist; dann gilt er als gemeldet (2.11 meldete schon beim Zeigen, dieselben Schlüssel `settings_reset_at`/`settings_reset_seen_at`). Fokus danach auf die Atemfigur. |
| Atemfigur | Vier Bildkacheln 2 × 2 (`TileChoice`, gesprochen mit dem Namen des Kopfs als Gruppe): die kleine Figur und darunter Glut-Welle · Lichtkiesel · Kurve mit Stift · Glutkugel (Namen unverändert; die Glutkugel seit 2026-12-05, gespeichert `EMBER_BALL`, eine ältere Version liest sie als Glut-Welle), unter der Glut-Welle leise „Standard“. Gewählt der Glut-Rand; nur die gewählte Figur atmet im Takt der Resonanz-Atmung, die anderen ruhen halb voll. Passt ein Name nicht (große Schrift), stehen die Kacheln untereinander. Die einzigen Atemfiguren der Seite (KOMP-04). |
| Führen mit | Seit 2026-12-05 eine Gruppe aus „Führen mit“ und „Ton und Welle“ (Eigentümer: „die Einstellung, was als Ton abgespielt wird, ist ganz tief versteckt“), dieselbe Komponente wie das Blatt „Führen mit“ der Sitzung (`LeadControls`): Vibration (`SwitchRow`) und direkt darunter ihre Art Gleitend · Impuls (ohne gleitende Vibration am Gerät der Satz „Dein Gerät kann die Stärke nicht regeln …“; ohne Vibrationsmotor fehlt die Vibration); Ton und darunter Töne · Dauerton mit ▷ „Ton anhören“ (still, solange eine Übung läuft); Stimme und „Stimmen ›“ mit der gewählten, geladenen Stimme bzw. „Stimme des Geräts“, ohne deutsche Sprachausgabe der Satz RN-42 (die Wahl bleibt). Eine Art zu wählen schaltet ihren Sinn ein. Darunter, nur hier und nur mit Vibrationsmotor, der Satz „Die Vibration gilt für Android als Wecker: Du spürst sie auch bei lautlosem Telefon und meist auch bei „Bitte nicht stören“.“ (E14). Eine Zeile tiefer „Klang fein einstellen ›“ (Schicht RN-50, Meta „Lautstärke mittel“): Wechsel betonen (nur beim Dauerton), Lautstärke mit ▷, „Wie funktioniert das?“. Jedes ▷ wird ■ „Anhören beenden“, solange es klingt; auch eine andere Klangwahl und das Verlassen der Seite beenden die Hörprobe. |
| Gong | Seit 2026-12-26 eine eigene kleine Gruppe (Eigentümer fand ihn im Blatt nicht mehr): Nachhall Kurz · Lang mit ▷/■, darunter der Satz, dass „Stille einrichten“ bestimmt, wann er klingt. |
| Beim Üben | „Beim Atmen ›“ (Meta „Knöpfe · dunkel · Nachklang · Zeit · Gesten“) und „In der Stille ›“ (Meta „Danach in die Stille · Knöpfe · Zeit“) öffnen je eine Unterseite (Ebene 2, `EinstellungenTeilRoute`); „Hinweis zur Sicherheit jedes Mal“; „Erinnerung ›“ (Meta „aus“, „08:00 · jeden Tag“ oder „08:00 · Mo, Mi, Fr“; gesprochen „Erinnerung: 8:00 Uhr, Montag, Mittwoch, Freitag“). |
| Logbuch und Befinden | Nach dem Befinden fragen (Serie gestrichen, E8) |
| Daten | „Sicherung ›“ (als Datei), „Logbuch leeren …“ (fragt erst nach; nur mit Einträgen, Zeichen Eimer), „Über Atemkraft ›“ mit der Version. Nach dem Leeren: „Logbuch geleert.“ als Ansage unter dem Kopf, Fokus auf „Über Atemkraft“. |

**Unterseite „Beim Atmen“** (`EinstellungenTeilScreen`, Zurück „Zurück zu Einstellungen“): unter „Ansicht“ Knöpfe ausblenden · Beim Atmen dunkel (ab Werk aus; Hinweis, wenn nichts führt, und wenn eine Bedienhilfe läuft) · Nachklang am Ende; unter „Zeit“ Sekunden · Was als Nächstes kommt · Fortschritt, darunter „Auch ohne Zahlen sagt dir „Wo bin ich?“, wo du gerade bist.“; unter „Gesten“ (E7, nur Sätze, kein Schlüssel) „Tippen auf die Figur: Pause oder weiter.“ · „Tippen daneben: Knöpfe zeigen oder verbergen. …“ · „Lang drücken: „Wo bin ich?“ …“ · „Nach unten ziehen: Die Übung wird klein und läuft weiter.“

**Unterseite „In der Stille“:** unter „Nach jeder Übung“ Danach in die Stille; unter „Ansicht“ Knöpfe ausblenden · Fortschritt · Zeit in der Stille. Die Sätze nennen die Stille („In der Stille nach 5 s …“, „… wie viel der Stille vorbei ist.“), die beim Atmen die Übung – so unterscheiden sich die gleichnamigen Schalter auch ohne Überschrift (A11Y-06).

**Logbuch leeren? (RN-57):** Schicht über der Seite: „Alle 33 Einträge mit Befinden werden von diesem Gerät gelöscht. Eigene Muster, „Tut mir gut“ und Einstellungen bleiben.“ (Plural, ein Eintrag eigens), Warnzeile „Das lässt sich nicht rückgängig machen.“, „Vorher in eine Datei sichern“ (schließt, dann Sicherung), zwei gleich breite Knöpfe „Abbrechen“ und „Leeren“ (Eimer und Wort in der Warnfarbe, gesprochen „Logbuch leeren, endgültig“). Erst „Leeren“ löscht (MUSTER-05), nachdem die Schicht weg ist.

## Stimmen (RN-33, RN-33b)

| Teil | Inhalt |
|---|---|
| Kopf | „Stimmen“; Zurück „Zurück zu Einstellungen“ bzw. aus „Klang & Stimme“ der Stille „Zurück zu Klang und Stimme“ (`StimmenBack`), dort öffnet Zurück das Blatt wieder. |
| Oben | „Erst anhören, dann laden und wählen; behalten kannst du mehrere.“; mit Zeichen ⤓ „Nur hier geht Atemkraft ins Netz: von GitHub (sherpa-onnx), am besten im WLAN. Miro und Dii: nur für nicht kommerzielle Nutzung.“ – die Namen kommen aus dem Katalog (`VoiceSpec.nonCommercialOnly`), nicht aus dem Text. |
| Liste | Einzelwahl „Welche Stimme spricht“ (`selectableGroup`): „Stimme des Geräts“ („Sprachausgabe von Android, sofern sie Deutsch kann · nichts zu laden“; ohne deutsche Sprachausgabe „Keine deutsche Sprachausgabe auf dem Gerät. Eine geladene Stimme spricht auch ohne sie.“), dann die sechs Stimmen: Hörprobe ▶ („Stimme Thorsten anhören“), Name, Marke „nur nicht kommerziell“ hell vor den Merkmalen (ohne Rand und Farbe, seit 2026-12-05), Merkmale „männlich · Studio, sehr klar · ca. 110 MB“. Passen Name und Aktionen nicht nebeneinander (Schrift 2,0), stehen die Aktionen unter dem Namen. |
| Aktion je Zustand | nicht geladen: ⤓ mit Rand („Stimme Eva laden, etwa 25 Megabyte“) · vorbereiten: „wird vorbereitet …“ · lädt: Bahn, „lädt … 40 %“ und „26 von 64 MB“ (Rolle Fortschritt) · entpacken: „wird entpackt …“ · in allen drei Stufen ✕ „Laden von Miro abbrechen“ · geladen: `RadioPill` „Wählen“ bzw. „gewählt“ (Name der Stimme, Rolle Optionsfeld, kein Häkchen) und 🗑 · Fehler: ⤓ und darunter die Warnzeile „kein Netz – später erneut laden“, „zu wenig Speicher – Platz schaffen, dann laden“, „Datei beschädigt – erneut laden“, sonst „fehlgeschlagen – erneut laden“. |
| Löschen | 🗑 öffnet unter der Zeile `InlineConfirm` „Thorsten löschen?“, „Die Stimme verschwindet von diesem Gerät. Willst du sie wieder, lädst du noch einmal ca. 110 MB.“, „Behalten“ · „Löschen“ (zweistufig wie 2.11). War sie gewählt, spricht danach die Stimme des Geräts. |
| Ansage | Je Stimme eine Live-Region an den Merkmalen: „…, lädt“, „…, wird entpackt“, „…, geladen“, „…, kein Netz – …“ – eine Ansage je Stufe, kein Prozent-Ticker. |
| Laden = Wählen | Nur aus der Stille (`StimmenRoute(STILLE)`): Eine dort geladene Stimme wird gewählt, sobald sie geladen ist (solange die Seite im Stapel liegt); scheitert oder endet das Laden mit Abbrechen, wählt nichts. Keine Seite schließt sich von selbst. Aus den Einstellungen lädt „Laden“ nur. |
| Gewählt | gilt nur eine geladene Stimme; eine gespeicherte, aber nicht geladene Wahl zählt als „Stimme des Geräts“ (wie der Kern). |

## Erinnerung (RN-34, RN-54)

| Teil | Inhalt |
|---|---|
| Schalter | „Ans Atmen erinnern“, „„Zeit für ein paar Atemzüge?“ etwa zur gewählten Zeit; nichts wird gezählt.“ (ab Werk aus). Aus: „Uhrzeit und Tage gelten, sobald die Erinnerung an ist.“, Uhrzeit und Tage stehen gesperrt da. |
| Gesperrt von Android (RN-42) | Beim Einschalten fragt Android ab 13 einmal nach der Benachrichtigung (wie 2.11). Ob die App Benachrichtigungen zeigen darf, prüft die Seite bei jedem Fortsetzen; wenn nicht: Statuszeile „Benachrichtigungen sind für Atemkraft aus. Einschalten kannst du sie in den Android-Einstellungen der App.“ (eine Ansage, keine Warnfarbe) und „Einstellungen öffnen“ (gesprochen „Android-Einstellungen öffnen“; `ACTION_APP_NOTIFICATION_SETTINGS`, sonst App-Details, sonst der Satz „Das Gerät hat keine Seite dafür geöffnet …“). Die Wahl bleibt. |
| Uhrzeit | Band „Uhrzeit“, Knopf „08:00 · ändern“ (gesprochen „Uhrzeit 8:00 Uhr, ändern“), „Android stellt sie etwa zu dieser Zeit zu, manchmal ein paar Minuten später.“ |
| Uhrzeit wählen (RN-54) | Blatt: oben „21:00 Uhr“ (16 sp, seit 2026-12-05), „Stunde“ 00–23 und „Minute“ 00 · 15 · 30 · 45 als Einzelwahl (tonal, damit „OK“ die eine Glut-Fläche bleibt), „In Viertelstunden. …“, „Abbrechen“ · „OK“. Erst „OK“ schreibt. Ab den Einstellungen steht 21:00 in fünf Tipps (K10 ≤ 6). |
| Tage | Mo–So als `ToggleChipRow` (tonal, gesprochen „Montag“ …), der letzte gewählte Tag bleibt: „Ein Tag bleibt immer gewählt; ganz aus geht sie oben.“ |
| So sieht sie aus | Fläche mit Zeichen, „Atemkraft · 08:00“, „Zeit für ein paar Atemzüge?“ (nur Ansicht); „Ein Tipp öffnet den Raum; was du zuletzt geübt hast, steht unter der Form bei „Zuletzt“. Während du atmest, kommt sie nicht.“ |
| Still beim Atmen | Läuft im Kern der Vorschau eine Übung oder Stille, zeigt der Job nichts und plant die nächste (`ReminderDependencies.sessionRunning`). |

## Sicherung (RN-35, RN-55, RN-55b, RN-55c)

| Teil | Inhalt |
|---|---|
| Kopf | „Sicherung“; Zurück „Zurück zu Einstellungen“ (aus „Sicherung ›“ und „Vorher in eine Datei sichern“ in RN-57), „Zurück zu Meins“ („Als Datei sichern“), „Zurück zum Logbuch“ („Vorher als Datei sichern ›“, obenauf, Tiefe 3: RN-55c vor navigation N2). |
| Oben | Schloss und „Alles bleibt auf deinem Gerät; die App hat kein Konto, keine Cloud und kein Auto-Backup.“ |
| In eine Datei sichern | „Eigene Muster, Logbuch mit Befinden, „Tut mir gut“ und Einstellungen samt Atemfigur in einer Datei; den Ort wählst du. Sie ist nicht verschlüsselt.“, „Exportieren“ (die eine Glut-Fläche; mit offenem Blatt mit Rand) legt `atemkraft-sicherung-<Datum>.json` an. Danach: Haken, „Gesichert“ und der Name der Datei (bricht nur nach „-“). |
| Aus einer Datei zurückholen | „Du siehst zuerst, was in der Datei steht, und entscheidest dann.“, „Importieren“ (JSON, Text oder unbekannt). Danach: Haken, „24 neu · 22 vorhanden“, „Eigene Muster und Einträge zusammen.“ (+ „Einstellungen übernommen.“) und die Hinweise „n Einträge lagen außerhalb der Grenzen …“, „Nur die ersten 500 Muster …“, „Nur die ersten 20000 Logbuch-Einträge …“. |
| Fehler (RN-42) | je eine Warnzeile unter dem Knopf, mit Zeichen und Satz, eine Ansage: keine Sicherung, zu groß, nichts übernehmbar, „Die Datei ließ sich nicht lesen oder schreiben …“ (auch beim Exportieren), „Auf diesem Gerät fehlt die Dateiauswahl von Android. …“ (kein Dateimanager, beim Exportieren und Importieren). Scheitert nach dem Schreiben nur die Frage nach dem Namen der Datei, gilt sie als gesichert (ohne Namen). Steht in der Datei nur Einstellungen und bleibt „Einstellungen ersetzen“ aus, meldet „Übernehmen“ keinen Erfolg, sondern „Nichts übernommen: In der Datei stehen nur Einstellungen, und „Einstellungen ersetzen“ war aus.“ (ohne Warnfarbe, eine Ansage). |
| In der Datei (Blatt) | Name der Datei, „Eigene Muster 4“, „Logbuch-Einträge mit Befinden 44“, „Markiert mit „Tut mir gut“ 7“ (eingebaute Übungen, Meditation und markierte Muster), „Kommt zu dem dazu, was hier schon ist; Doppeltes bleibt einmal.“, darunter „Einstellungen und Anpassungen“ mit dem Schalter „Einstellungen ersetzen“ („Klang, Anzeige, Atemfigur, Stille und Anpassungen wie in der Datei. Stimme und Erinnerung bleiben, wie sie auf diesem Gerät sind.“, ab Werk aus wie 2.11) bzw. ohne Einstellungen „Nicht in der Datei; deine Einstellungen bleiben.“; „Abbrechen“ · „Übernehmen“. Schließen heißt Abbrechen, geschrieben wird nur mit „Übernehmen“. |
| Beim Handywechsel? | Aufklapper mit dem Satz von 2.11 (Smart Switch ab Android 12, Stimmen neu laden, sicher mit „Exportieren“). |
| In der Datei | Neu seit P3: `settings.breathForm` (Atemfigur) und `settings.sessionDark` („Beim Atmen dunkel“), beide nur, wenn auf dem Gerät gesetzt (`@EncodeDefault(NEVER)`) – ohne sie ist die Datei Zeichen für Zeichen die von 2.12 (Release unverändert, `PatternBackupTest`, Fixture `v2-3.0.0`). Ein unbekannter Figur-Name wird verworfen. |

## Über (RN-36)

| Teil | Inhalt |
|---|---|
| Kopf | „Über“; Zurück „Zurück zu Einstellungen“ bzw. aus „Mehr“ „Zurück zu Mehr“ (öffnet Mehr wieder). |
| Nach einem Fehler (RN-42) | oben die Warnzeile in Laiensprache, ohne Klassennamen: bei vollem Speicher (`SQLiteFullException`) „Speichern ist fehlgeschlagen, weil der Speicher des Geräts voll ist. …“, sonst „Ein Vorgang im Hintergrund ist fehlgeschlagen. …“ (`UncaughtErrors.last` wie 2.11). |
| Marke | „Atemkraft“ (Überschrift), „Version 3.0.0 · von grenzenloseSchublade“, Beschreibung in einem Satz mit der Zahl der Übungen aus dem Katalog („20 Atemtechniken mit Quellen – ohne Konto und Tracking, offline bis auf Stimmen, die du auf Wunsch lädst.“, leise, 14 sp). |
| Gesundheit und Haftung | Gruppe mit Kopf, seit 2026-12-05 ohne Fläche: Gesundheitshinweis (Wortlaut wie 2.11 und RN-32), darunter leise der Satz „Die Texte stellt eine Person aus den genannten Quellen zusammen, Stand Dezember 2026. Fachlich geprüft hat die Texte niemand, und die App selbst wurde nicht in Studien untersucht.“ (E13; ohne Namen, den Stand bei inhaltlichen Änderungen nachziehen), dann der Aufklapper „Haftung und Quellen“ (Entscheid 3: „Über ohne Textwände“) mit leise in einem Absatz „Du nutzt die App auf eigene Verantwortung; sie wird ohne Gewähr bereitgestellt (MIT-Lizenz).“ und „Mit Quellen, aber keine ärztliche Empfehlung: …“, Link „Begriffe“. |
| Links | Unter dem Kopf „Quellcode und Rechtliches“ die Zeilen „Quellcode“ (Adresse bricht nur nach „/“) und „Datenschutz“ („Was die App speichert und was nicht“), am Ende ↗, gesprochen „im Browser öffnen“; ohne Browser darunter „Kein Browser gefunden, der den Link öffnen kann.“ (Warnzeile, eine Ansage). |
| Lizenzen | Aufklapper (zu) mit „Atemkraft steht unter MIT-Lizenz …“: „In der App“ mit allen Bausteinen aus `ThirdParty` (darunter Schrift Atkinson Hyperlegible 1.006, OFL-1.1), eSpeak-Satz, „Stimmen“ mit den Stimmen des Katalogs (Lizenz, „nur nicht kommerziell“, Rechteinhaber) und ihrem Satz, „Vollständige Liste und Lizenztexte“ ↗. |

## Erststart (RN-32)

Kein Onboarding, keine Strecke, kein Blatt. Solange `welcome_dismissed` fehlt (der Schlüssel der Willkommenskarte von 2.11, kein neuer Wert), grüßt der Raum mit „Schön, dass du da bist.“ statt mit dem Gruß der Tageszeit, und die Form schlägt die Resonanz-Atmung mit 3 min vor (wie die Willkommenskarte von 2.11: Dauer nur für diesen Vorschlag, nicht gespeichert; am Abend mit „danach Stille“ und dem Grund der Tageszeit, sonst ohne Grund, weil er zu einer anderen Übung gehört). Unter „Lieber nur Stille“ steht das Band „Neu hier?“ mit Fläche: Gesundheitshinweis im Wortlaut von „Über“, „**Nur auf diesem Gerät.** Kein Konto, keine Cloud, kein Tracking.“ und „Verstanden“ (`RaumViewModel.dismissWelcome`, schreibt den Schlüssel von 2.11). Danach kommt der Gruß der Tageszeit, der Fokus geht an die Form (das ist die eine Ansage des Tipps; der Gruß ist keine Live-Region, sonst sagte er sich zusätzlich und bei jedem Wechsel der Tageszeit an). Bis `welcome_dismissed` gelesen ist, stehen weder Gruß noch Vorschlag da – beim allerersten Bild springt nichts vom Vorschlag der Tageszeit zum Erststart. Seit 2026-12-03 beginnt der Zustand des Raums auch so (`welcomeKnown` false), und die App hält so lange das Startfenster in Nacht (höchstens 0,8 s, Befund 9, S-66). Hochkant, quer (rechte Spalte) und bei Schrift 2,0 scrollt das Band mit dem Raum; unter dem Vollbild ist der Raum stumm, das Band also nie darüber. Erlaubnis für Benachrichtigungen einmal nach der ersten Sitzung (RN-39) und der einmalige Befinden-Hinweis am Ende (RN-5) bleiben wie gebaut.

**Abweichungen:** „Verstanden“ steht unter dem Text statt neben „Neu hier?“ – daneben bräche es bei Schrift 2,0 und 360 dp, und gelesen wird vor dem Bestätigen. RN-32 will den Gruß der Tageszeit nach „Verstanden“ „einmal angesagt“; angesagt wird die Form, an die der Fokus geht (A11Y-04, A11Y-07), der Gruß steht als Überschrift davor.

## Rand (RN-39, RN-40, RN-41)

- **Benachrichtigung und Sperrbildschirm (RN-39):** abgeglichen, keine Lücke. Ohne Übungsnamen: „Atemübung läuft / pausiert / wartet“, „Stille läuft“, „4 min verbleibend“, „Halten, so lange du magst“; Pause/Weiter und Beenden (öffnet seit 2026-12-02 die App mit „Wirklich beenden?“, pausiert); „Ton pausiert“ mit „Ein Anruf hat ihn unterbrochen. Tippen, um ihn fortzusetzen.“; ein Tipp öffnet das Vollbild (`PlaybackService.ACTION_OPEN_SESSION`); die Kopfhörertaste über die MediaSession (im offenen Halten „Weiter“). Erinnerung „Zeit für ein paar Atemzüge?“ öffnet den Raum mit „Zuletzt“ und bleibt während einer Sitzung still (P2).
- **Shortcuts:** „Resonanz-Atmung“ legt sie als Form in den Raum, „Meditation“ öffnet „Stille einrichten“ (Wort bleibt, E-8), „Zuletzt: X“ öffnet den Raum mit „Zuletzt“ (ein Tipp; den Countdown direkt aus dem Shortcut gibt es nicht, E-4).
- **Quer (RN-40):** Jede Seite der Vorschau hat eine Quer-Szene in `ScreenshotTest.v3Quer` bei Schrift 2,0. Dort misst `pageView` die sichtbare Höhe des scrollenden Inhalts und verlangt mindestens 120 dp (SEITE-03, `SICHT`); sie lag zwischen 220 und 360 dp. „Stille einrichten“ verfehlte das (115 dp): Quer scrollt dort jetzt auch „Klang & Stimme“ mit, fest bleibt nur der Knopf. Einen wegklappenden Kopf (2.11, abdeckung 191) braucht damit keine Seite; v3 behält den festen Kopf (Abweichung zu 2.11). „Stille einrichten“ quer steht nach RN-40 mit der ruhenden Form links (40 % der Breite) und rechts der Wahl samt fester Startleiste (`v3_stille_einrichten_quer`). Nicht gebaut aus RN-40: Atmen quer mit der Tafel darunter (A-25, Eigentümer-Frage: Scrollen nach unten stößt sich mit der Geste „nach unten = In die Stille“). SEITE-03 misst in voller Fensterhöhe; am Gerät quer bleiben etwa 48 dp weniger (A-26).
- **Schrift 2,0 (RN-41):** Jede Seite und jedes Blatt läuft bei Schrift 1,0 und 2,0 durch die Gates (WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT); bei 2,0 kamen 412 dp für den Raum mit „Zuletzt“ und den Erststart dazu (`v3_raum_zuletzt_412`, `v3_erststart_412`). „Alle Übungen“ und „Klang & Stimme“ hatten ihre 2,0-Szenen schon (360 dp; „Alle Übungen“ auch 412 dp).

## Leer und Fehler (RN-42)

Ein ruhiger Satz und ein Weg weiter, kein Toast, kein „!“, keine Schuld.

| Zustand | Ort | Szene | Ansage |
|---|---|---|---|
| Meins leer, „Tut mir gut“ leer, keine eigenen Muster | Meins | `v3_meins_leer` | – (beim Öffnen so) |
| Logbuch leer | Logbuch | `v3_logbuch_leer` | „Logbuch geleert.“ nach dem Leeren (Live-Region) |
| Muster fehlt (zuletzt geübt, dann gelöscht) | Raum unter „Zuletzt“, nur wenn er über „Zuletzt“ geöffnet wurde (Shortcut oder Erinnerung, `RaumViewModel.openedForLast`) und bis zum nächsten Beginnen: „„Abendwelle“ gibt es nicht mehr. Unter „Zuletzt“ steht jetzt, was du davor geübt hast.“; ohne Übung davor fehlt die Zeile; nicht bei jedem Besuch (Leitplanke 1); die Tafel eines fehlenden Musters geht zurück | `v3_raum_muster_fehlt` | – (beim Öffnen so) |
| Filter ohne Treffer | Alle Übungen: Satz und „Filter zurücksetzen“ | `v3_filter_leer` | eine Ansage des Ergebnisses (Live-Region) |
| Suche ohne Treffer | Alle Übungen | `v3_suche_leer` | eine Ansage des Ergebnisses (Live-Region) |
| Keine deutsche Sprachausgabe | Einstellungen, Stimmen, „Klang & Stimme“ | `v3_einstellungen_ohne_sprache`, `v3_stimmen_ohne_sprache`, `v3_klang_stimme_ohne` | – (beim Öffnen so) |
| Stimme lädt nicht (kein Netz, Speicher, beschädigt, fehlgeschlagen) | Stimmen | `v3_stimmen_fehler` | je Zustandswechsel einer Stimme (Live-Region) |
| Sicherung klappt nicht (keine Sicherung, zu groß, nichts, Lese-/Schreibfehler, gekürzt, keine Dateiauswahl, nur Einstellungen ohne „ersetzen“) | Sicherung, Zeile unter dem Knopf | `v3_sicherung_fehler`, `_zu_gross`, `_nichts`, `_gekuerzt`, `_ohne_auswahl` | die Zeile (Live-Region) |
| Einstellungen zurückgesetzt | Einstellungen oben, bis „Verstanden“ | `v3_einstellungen_zurueckgesetzt` | der Hinweis (Live-Region) |
| Hintergrundfehler, kein Browser | Über oben bzw. unter dem Link | `v3_ueber_fehler` | „Kein Browser …“ (Live-Region) |
| Benachrichtigungen aus | Erinnerung, ohne Warnfarbe | `v3_erinnerung_gesperrt` | die Statuszeile |
| Ton fehlt (Anruf, Kopfhörer, Stimme lädt, Gong stumm) | Ablauf | `v3_ton_fehlt_anruf`, `_kopfhoerer`, `v3_stimme_laedt`, `v3_gong_stumm` | Live-Region des Ablaufs |

## Abdeckung 151–199

| Nr. | Ort in v3 | Stand |
|---|---|---|
| 151 | Mehr › Über, Einstellungen › Über (RN-36) | da |
| 152–158 | „Ton und Welle“ (RN-50), „Führen mit“ | da; 157 Vibration als Impuls oder Welle: F5 offen |
| 159, 160 | „Was gilt für jede Übung?“ | da |
| 161–164 | „Was siehst du beim Atmen?“, „In der Stille“ | da mit den Vorgaben von 2.11; E-5/F4 offen (Zahlen ab Werk an, nicht zusammengelegt), F15 Nachklang an |
| 165–167 | Stimmen ›, Erinnerung › mit Zeitwähler | da; 167 im Raster von 15 min (R-3 offen) |
| 168, 170–172 | Logbuch und Befinden, „Logbuch leeren …“, Sicherung ›, Hinweis „zurückgesetzt“ | da |
| 169 | „Serie zeigen“ | gestrichen (E8) |
| 173–177 | Stimmen | da |
| 178 | Erinnerung → Raum mit „Zuletzt“, still während einer Sitzung | da (E-4 offen) |
| 179, 180 | Sitzungs-Benachrichtigung, MediaSession | da (seit Scheibe 1) |
| 181–185 | Sicherung | da; „wann zuletzt gesichert“ fehlt (E-9/F12) |
| 186–188 | Über | da |
| 189, 190 | Erststart, Befinden-Hinweis | da |
| 191 | quer | Inhalt mittig ≤ 600 dp, SEITE-03 geprüft; Kopf fest statt wegklappend (Abweichung) |
| 192 | Schrift 1,0–2,0 | da (Gates) |
| 193 | Shortcut „Resonanz-Atmung“ | da |
| 194 | Shortcut „Meditation“ | da; Wort offen (E-8/F14) |
| 195 | Shortcut „Zuletzt: X“ | Raum mit „Zuletzt“, ohne Countdown (E-4 offen) |
| 196, 197 | Medien | da (Fundament, Tonverlust RN-43) |
| 198, 199 | Leer, fehlendes Muster | da (Tabelle oben) |

## Schalter → Schlüssel → Vorgabe

Alle Schlüssel sind die von 2.11 (eine Wahl gilt in beiden Oberflächen) bzw. die zwei der neuen Oberfläche; kein neuer Schlüssel. `EinstellungenViewModelTest` prüft, dass jeder Schalter genau seinen Schlüssel schreibt.

| Schalter | Schlüssel | Vorgabe (fehlt der Schlüssel) | wirkt in v3 |
|---|---|---|---|
| Atemfigur | `breath_form_name` | Glut-Welle | Vollbild, Raum, Mini-Leiste |
| Beim Atmen dunkel | `session_dark` | aus | Ablauf (nur, wenn etwas führt) |
| Vibration | `cue_haptics` | an | Kern |
| Ton (Führen mit) | `sound_mode_name` | Töne | Kern; „aus“ = `OFF`, „an“ = Töne, wenn vorher aus |
| Stimme (Führen mit) | `cue_speak_phases` | aus | Kern |
| Führen mit (Art von Ton und Vibration) und Klang fein einstellen: Töne/Dauerton, Wechsel betonen, Lautstärke, Gong-Nachhall, Vibration als Welle | `sound_mode_name`, `transition_emphasis_name`, `tone_volume_name`, `med_gong_long`, `cue_haptic_wave` | Töne, Mittel, wie 2.11, lang, Impuls | Kern |
| Knöpfe ausblenden (Atmen) | `session_auto_calm` | an | Ruhe-Ansicht beim Atmen |
| Sekunden | `show_session_seconds` | aus (bis 2.11 an; wer 2.11 hatte, behält „an“, Marke `display_defaults_v3`) | Rest der Phase in der Bedienschicht über den Wort-Schaltern (seit R1, Paket 3), ab Schrift 1,5 nicht |
| Was als Nächstes kommt | `show_next_phase` | aus (wie Sekunden) | „Als Nächstes: aus“ in der Bedienschicht neben den Sekunden, ab Schrift 1,5 nicht |
| Fortschritt (Atmen) | `show_session_progress` | aus (wie Sekunden) | Haarlinie unter der Bühne über die ganze Übung, nie auf der Figur (G3, Entscheidung 2026-12-02) |
| Nachklang am Ende | `session_afterglow` | an | Nachklang 18 s |
| Knöpfe ausblenden (Stille) | `med_auto_calm` | an | Ruhe-Ansicht in der Stille |
| Fortschritt (Stille; 2.11 „als Ring“) | `med_show_progress` | an | Linie unter der Form in der Stille (seit 2026-12-03, vorher Ring um sie) |
| Zeit in der Stille | `med_show_time` | an | Uhr der Stille |
| Danach in die Stille | `session_silence_after` | aus | Vorgabe jeder Übung (Anpassen je Übung geht vor) |
| Hinweis zur Sicherheit jedes Mal | `show_safety_warning` | an | Sicherheitsfrage vor intensiven Übungen |
| Nach dem Befinden fragen | `feeling_prompt` | noch nie angeboten = an | Ende |
| Hinweis „Verstanden“ | `settings_reset_seen_at` | – | – |
| Erinnerung an, Uhrzeit, Tage | `reminder_enabled`, `reminder_minute` (Raster 15 min), `reminder_days` | aus, 08:00, jeden Tag | Job (geplant im `AppContainer`) |
| Gewählte Stimme | `neural_voice` | keine (Stimme des Geräts) | Kern |
| Logbuch leeren | (Room, `LogbookRepository.clear`) | – | Logbuch, Meins |
| Einstellungen ersetzen (Sicherung) | – (nur im Blatt, nicht gespeichert) | aus | Import |

## Anzeige beim Atmen

Mit „Sekunden“ steht der Rest der Phase („noch 4 s“) in der Bedienschicht als leise Zeile über den Wort-Schaltern (`bodyMedium`, `Text3`) und ruht mit ihr (seit R1, Paket 3; vorher unter dem Phasenwort), nicht angesagt (sie wechselt jede Sekunde; „Wo bin ich?“ sagt die Zeit). Mit „Was als Nächstes kommt“ steht in derselben Zeile „Als Nächstes: aus“ (nicht im offenen Halten, dort sagt „Wartet auf dich“, was danach kommt). Mit „Fortschritt“ zeigt eine Haarlinie unter der Bühne (`ProgressHairline`) den Stand der ganzen Übung, sekundengenau, nie auf der Figur (G3, Entscheidung 2026-12-02); bei offenem Halten (keine feste Dauer) keine Linie. Ab Schrift 1,5 entfallen Sekunden und „Als Nächstes“ (RN-41 „Atmen scrollt nie“), die Linie bleibt. Die Werte stehen im Zustand nur, wenn ihr Schalter an ist – sonst wechselt der Zustand nicht jede Sekunde.

## Abweichungen und offene Fragen

- **E-5/F4 (offen):** Sekunden, „Als Nächstes“ und Ring sind einzelne Schalter mit den Vorgaben von 2.11 (an), damit nichts verloren geht; RN-11 schlägt „Zahlen beim Atmen“ zusammengelegt und ab Werk aus vor, RN-4 zeigt keine Zahlen. Wer nie etwas gestellt hat, sieht im v3-Atmen also Sekunden, „Als Nächstes“ und Ring. Die Vorgaben stehen in `SessionDisplay` (geteilt mit 2.11); eine andere Vorgabe nur in v3 bräuchte den Zustand „nie gestellt“.
- **E-3:** „Serie zeigen“ ist gestrichen (E8, Eigentümer 2026-12-06); `show_streak` wird gelöscht.
- **F15:** „Nachklang am Ende“ bleibt, an wie 2.11.
- **E-9 (offen):** „Wie bedienst du sie?“ (Gesten beim Atmen, Bewegung reduzieren) fehlt: neue Schlüssel. Die Gesten stehen als Sätze unter „Beim Atmen“ (E7), ohne Schalter.
- **Gliederung:** RN-11 stellt „Nach dem Befinden fragen“ zu „Was gilt für jede Übung?“; gebaut ist die eigene Gruppe „Logbuch und Befinden“ (DECISIONS 2026-11-27; „Serie zeigen“ seit E8 gestrichen).
- **Wortlaut:** „Sicherheitshinweis jedes Mal“ (RN-11) heißt „Hinweis zur Sicherheit jedes Mal“: Das lange Wort bricht bei Schrift 2,0 und 360 dp neben dem Schalter (WORTBRUCH). „Stimme“ steht ohne Sprachausgabe nicht gestrichelt (SwitchRow kennt das nicht), der Satz RN-42 steht darunter.
- **Hinweis „zurückgesetzt“:** v3 meldet erst bei „Verstanden“, 2.11 schon beim Zeigen; wer zuerst die alte Seite sieht, sieht ihn in v3 nicht mehr.

- **Uhrzeit im Raster (R-3, offen):** RN-54 zeichnet den Zeitwähler von M3 mit freien Minuten (abdeckung 167, KL-8). Gebaut ist er im Raster von 15 min, weil `reminder_minute` jede Minute darauf zieht und 2.11 denselben Schlüssel liest; die Stunde ist eine Einzelwahl statt eines Steppers, damit 21:00 in ≤ 6 Tipps steht. Freie Minuten änderten geteilten Code – Eigentümer-Frage.
- **Stimmen:** „Stimme des Geräts“ hat keine Hörprobe (kein Clip; sie klingt je Gerät anders), der Platz bleibt frei. „Laden = Wählen“ führt nicht von selbst zurück ins Blatt (RN-42 sagt „es geht zurück ins Blatt“, der Auftrag „nichts navigiert von selbst“); Zurück öffnet es.
- **Sicherung (R-5, E-9):** RN-55 zeichnet „Noch keine Sicherung auf diesem Gerät. Nach dem Exportieren steht hier, wann und wohin du zuletzt gesichert hast.“ – das bräuchte einen neuen gespeicherten Wert; gebaut ist nur das Ergebnis des Besuchs, der Satz entfällt. RN-35 „Logbuch mit Befinden vorher und nachher“ heißt „Logbuch mit Befinden“: Das Wort vorher wird nicht gespeichert (E-9). „✓“ fehlt der Schrift, der Haken ist ein Zeichen (`AtemIcons.Done`). Das Blatt zeigt „Einstellungen und Anpassungen“ als Abschnitt mit dem Schalter statt als vierte Zahl „dabei“ (Gate ANATOMIE: Text unter einer Kopfzeile mit ✕ reicht bis zur Kante). „Einstellungen ersetzen“ ab Werk aus wie 2.11, RN-35 zeichnet es an (R-8).
- **Über:** „Datenschutzerklärung“ heißt „Datenschutz“: Das lange Wort bräche bei Schrift 2,0 und 360 dp (WORTBRUCH). Die Lizenzliste zeigt alle Bausteine und die Stimmen wie 2.11, nicht fünf und „zwölf weitere“ wie RN-36 (sonst stünde Atkinson nicht da). Der Hintergrundfehler nennt keinen Klassennamen mehr, nur „Speicher voll“ oder „ein Vorgang“ – den Vorgang selbst („Logbuch speichern“, RN-42) kennt `UncaughtErrors` nicht. Er bleibt bis zum Ende des Prozesses stehen; RN-42 will ihn nur „bis die nächste Änderung gelingt“ – das Zurücksetzen änderte geteilten Code (`UncaughtErrors`, auch 2.11), Eigentümer-Frage.
- **Zeichen der App in der Vorschau der Erinnerung:** drei Ringe im runden Feld (`AtemIcons.AppMark`, RN-34 `.er-app`), nicht das ◉ von „Tut mir gut“; „Wo bin ich?“ hat seit E7 die Ortsmarke.
- **„Führen mit · Ton“ aus und wieder an:** holt die Art von vorhin zurück („Dauerton“ bleibt), solange die Seite offen ist; nach dem Verlassen gilt wie bisher „Töne“ – sich die Art dauerhaft zu merken, bräuchte einen neuen Schlüssel (Eigentümer-Frage).
- **Stimmen, Fokus:** Laden, Abbrechen und Löschen lassen ihren Knopf verschwinden; der Fokus folgt an die Aktion des neuen Zustands derselben Zeile (Abbrechen, Laden, Eimer nach „Behalten“), nur nach einem Tipp, nie am Ende eines Downloads (A11Y-07). Die Pillen des Zeitwählers sprechen „8 Uhr“, „15 Minuten“ (`ChoiceRow(spoken)`).
- **Sicherung:** Atemfigur und „Beim Atmen dunkel“ übernimmt das Einlesen seit 3.0 immer (`PatternTransferService`, der Vorschau-Schalter `newUiFields` ist entfallen); 2.11 und älter lassen sie beim Einlesen liegen.
- **Erinnerung gesperrt:** RN-34 zeigt Uhrzeit und Tage bei „aus“ bedienbar, 2.11 versteckt sie; gebaut ist „gesperrt mit Grund“. Der Knopf heißt „Einstellungen öffnen“ statt „Android-Einstellungen“: Das lange Wort bricht bei Schrift 2,0 und 360 dp im Knopf (WORTBRUCH).

## Prüfung

`PatternBackupTest` (Atemfigur und dunkel nur, wenn gesetzt; ohne sie bleibt die Datei der 2.12 Zeichen für Zeichen; Hin- und Rückweg nur mit „Einstellungen ersetzen“; unbekannter Name verworfen; Fixture `v2-3.0.0`), `SicherungViewModelTest` (keine Sicherung, zu groß, nichts, Lese-/Schreibfehler werden Zustände; Abbrechen schreibt nichts; ohne „Einstellungen ersetzen“ bleiben die Einstellungen), `RaumNavigationTest` (Meins › Sicherung › Zurück zu Meins; Logbuch › „Vorher als Datei sichern ›“ obenauf › Zurück zum Logbuch, nichts geleert; Mehr › Über › Zurück öffnet Mehr; Einstellungen › Über › Begriffe mit Tiefe ≤ 2). Szenen `v3_sicherung`, `_ok`, `_fehler`, `_zu_gross`, `_nichts`, `_gekuerzt`, `_meins`, `_logbuch`, `v3_ueber`, `_lizenzen`, `_fehler` (bei Schrift 2,0 auch 412 dp), Blatt `v3_sicherung_vorschau`, `_ohne` (bei Schrift 2,0 auch 412 dp), quer `v3_sicherung_quer`, `v3_ueber_quer`. `EinstellungenViewModelTest` (jeder Schalter genau sein Schlüssel; Hinweis bis „Verstanden“; Leeren leert nur das Logbuch), `RaumNavigationTest` („Was als Nächstes kommt“ wirkt beim Atmen; Mehr › Einstellungen › Zurück öffnet Mehr; „Logbuch leeren …“ fragt erst nach, „Vorher in eine Datei sichern“ leert nichts und führt mit „Zurück zu Einstellungen“ zurück, erst „Leeren“ leert). `StimmenViewModelTest` (aus der Stille geladen ist gewählt, aus den Einstellungen nicht, auch nicht nach Fehlschlag; Löschen der gewählten → Stimme des Geräts; Abbrechen wählt nichts; gewählt nur geladen), `RaumNavigationTest` (Einstellungen → Stimmen → Zurück; Stille → Klang & Stimme → Stimme laden → Laden wählt → Zurück öffnet das Blatt; Erinnerung 21:00 in fünf Tipps ab den Einstellungen, vorher gesperrt). Szenen `v3_stimmen`, `v3_stimmen_fehler`, `v3_stimmen_ohne_sprache`, `v3_stimmen_aus_stille`, `v3_erinnerung_aus`, `v3_erinnerung_an`, `v3_erinnerung_gesperrt` (bei Schrift 2,0 auch 412 dp), `v3_uhrzeit` (Blatt), quer `v3_stimmen_quer`, `v3_erinnerung_quer`. Szenen `v3_einstellungen`, `v3_einstellungen_zurueckgesetzt`, `v3_einstellungen_ohne_sprache` (bei Schrift 2,0 auch 412 dp), `v3_einstellungen_leeren`, `v3_ton_und_welle`, `v3_atmen_zahlen` (alle Breiten des Ablaufs), quer `v3_einstellungen_quer`, `v3_atmen_zahlen_quer`. Erststart, Rand und Leer/Fehler (P4): `RaumNavigationTest` „Erststart – Neu hier einmal …“ (erscheint ohne `welcome_dismissed`, 3 min ohne gespeicherte Anpassung, unter dem Vollbild stumm, nach der ersten Sitzung einmal die Frage nach Benachrichtigungen, „Verstanden“ speichert, ein neuer Raum zeigt das Band nicht mehr); Szenen `v3_erststart` (bei Schrift 2,0 auch 412 dp), `v3_erststart_quer`, `v3_raum_muster_fehlt`, `v3_raum_zuletzt_412`; SEITE-03 in allen Quer-Szenen (`pageView`).
