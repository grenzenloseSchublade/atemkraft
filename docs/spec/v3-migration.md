# Spezifikation: Migration zu v3

Stand 2026-11-27, Neubau v3.0 Phase 1. Grundlage: [Phase-0-Prüfung §2](../recherche/2026-11-27-v3-pruefung.md#2-daten-inhalte-datenschutz), Entscheidung „v3-Architektur“ ([DECISIONS 2026-11-27](../DECISIONS.md)), [Neubau-Plan](../recherche/2026-11-27-neubau-v3.md). Ziel: Wer 2.11 benutzt, verliert mit 3.0 nichts – keine Übung, kein Logbuch-Eintrag, keine Einstellung, keine Stimme, keine Erinnerung.

## 1. Eingefrorene Daten und ihr Schutz

Alles hier ist auf Geräten gespeichert und muss von v3 gelesen werden. Bevor irgendein Code umzieht (Phase 2, Schritt 1), bekommt jeder Eintrag seinen Schutz.

| Was | Ort heute | Risiko beim Umzug | Schutz |
|---|---|---|---|
| Datenbank `atemkraft.db`, Version 8, Migrationen 1→8 | `data/local/AtemkraftDatabase.kt` | Schema-Ordner `app/schemas/app.atemkraft.data.local.AtemkraftDatabase/` hängt am vollen Klassennamen; `MigrationTestHelper` findet sonst die Schemas 2–7 nicht | Klasse behält Paket und Namen; Schema-Ordner und `schemaLocation` ziehen mit nach `:core:data`; Migrationstest läuft dort |
| Spalten von `log_entries`, `saved_patterns` | `LogEntryEntity.kt`, `SavedPatternEntity.kt` | Spaltenname = Feldname, Umbenennen ändert das Schema | `@ColumnInfo(name = …)` an jedes Feld; Golden-Test gegen `8.json` |
| Enum-Namen in Datenbank und Sicherung (`BreathingFamily`, `SessionKind`, `Feeling`) | `domain/` | Umbenennen verwaist Einträge | Golden-Test „Enum-Namen eingefroren“ |
| Enum-Reihenfolge (`SoundMode`, `TransitionEmphasis`, `ToneVolume`, `MeditationMode`; Alt-Schlüssel nach Ordinal) | `SettingsRepository.kt` | Umsortieren verfälscht Alt-Werte | Golden-Test „Reihenfolge eingefroren“, Alt-Schlüssel weiter lesen |
| Übungs-IDs (20 eingebaute, `muster-<id>`, `muster-des-tages`, `muster-entwurf`, `meditation`) | `BuiltInExercises.kt`, `ExerciseIds.kt` | stecken in Logbuch, Markierungen, Anpassungen, Bestätigungen, Sicherung, Shortcut | Golden-Liste in `:core:content`, Test „IDs eingefroren“ |
| Freie Folge `in:4,hold:1,out:6` | `FreePattern.toCompact`/`parse` | Format in Datenbank und Sicherung | Golden-Test Hin- und Rückweg |
| DataStore-Datei `settings` und alle Schlüssel samt Standardwerten | `SettingsRepository.kt` | ein zweiter `preferencesDataStore("settings")` bringt die App zum Absturz | **genau eine** Instanz in `:core:data`, alt und neu teilen sie; Schlüsselliste als Golden-Test |
| Dynamische Schlüssel `iv_<id>_{dur,in,hold,ex,still}` | `SettingsRepository.kt` | hängen an den IDs | über den ID-Test mitgeschützt |
| Schlüssel der Sicherheits-Bestätigung | `SettingsModels.kt` | Bruch fragt erneut nach (sichere Richtung) | kein eigener Schutz nötig |
| Sicherungsformat `atemkraft-muster` v1–v2, Feldnamen | `PatternBackup.kt` | Feldname = Property-Name | `@SerialName` an jedes Feld vor dem Umzug; Fixtures v1-1.6.8, v1-2.8.0, v2-2.9.0, v2-2.12.0 ziehen mit nach `:core:data` |
| Stimmen `files/tts/<dirName>` | `VoiceModelManager.kt`, `VoiceCatalog.kt` | Aufräumen beim Start löscht unbekannte Ordner (bis 130 MB) | `dirName` und Stimmen-IDs als Golden-Liste |
| Erinnerung `JOB_ID 2900`, Ziel `ReminderJobService` | `ReminderScheduler.kt`, Manifest | anderer Klassenname zeigt ins Leere bis zum nächsten Start | Klassenname bleibt (Service in `:app` oder `:core:playback` mit gleichem voll qualifiziertem Namen) |
| Kanäle `meditation`, `reminder`, Benachrichtigung 2901 | `PlaybackService.kt`, `ReminderJobService.kt` | neue Kanal-ID verliert die Einstellungen der Person | IDs als Konstanten unverändert |
| Shortcuts `resonance`, `meditation`, `last`, `targetClass app.atemkraft.MainActivity` | `res/xml/shortcuts.xml`, `AppShortcuts.kt` | Umzug der Activity bricht angeheftete Shortcuts und das Startsymbol | `MainActivity` bleibt `app.atemkraft.MainActivity` (in `:app`) oder `activity-alias` |

## 2. Phase 2: mechanischer Modulumzug

Ein Agent, nacheinander. Jeder Schritt endet mit drei Prüfungen: **alle Referenzbilder unverändert, `scripts/check.sh` grün, zwei Release-Builds aus frischem Klon bitgleich** (F-Droid). Kein Schritt ändert Verhalten oder Texte.

1. Schutz aus Abschnitt 1 einbauen (Golden-Tests, `@ColumnInfo`, `@SerialName`) – noch in `:app`.
2. `check_style.py` auf eine Liste von Modul-Wurzeln umstellen (statt `SRC`); Self-Test grün.
3. `:core:domain` (Plugin `org.jetbrains.kotlin.jvm`): `domain/` ohne `Normalizer` und `DayOfWeek` (Schnittstelle bzw. eigener Typ).
4. `:core:content`: Inhaltsdateien aus `data/` mit Fassade `Content`; Golden-Liste der IDs.
5. `:core:data`: Room (mit Schema-Ordner), DataStore, Repositories, Sicherung mit Fixtures.
6. `:core:playback`: `cue/`, `playback/`; `R` und Versionsname werden injiziert; `SessionUiState`/`MeditationUiState` als API. **Scheibe 1 (2026-12-01):** `SessionEngine` mit Plan-Fabrik und Adaptern (`playback/engine/adapter`) läuft in der App, angelegt nur in der Vorschau (`BuildConfig.V3_UI`); im Release bleibt `PlaybackDependencies.sessionEngine` null und der Service zeigt und steuert wie bisher ([ablauf-kern.md](ablauf-kern.md#kern-in-der-app-scheibe-1-paket-p2-2026-12-01)).
7. `:core:designsystem`: `ui/theme`, generische Bausteine; Zyklus mit `ui/navigation` auflösen (Tab-Leiste und Rail ins Designsystem oder in die App-Schale); Texte der Bausteine ins Modul. **Zurückgestellt (2026-12-01):** entsteht in Phase 3 mit den Gerüsten der Seitentypen (STYLEGUIDE §4.6); bis dahin bleiben `ui/theme` und die Bausteine in `:app` (siehe `core/testing/build.gradle.kts`). **Entstanden in Scheibe 1 (2026-12-01):** `:core:designsystem` mit den v3-Paketen `ui/theme/v3` (Tokens Look D, Atkinson Hyperlegible gebündelt und gepinnt, Typo-Skala, `AtemraumTheme`) und `ui/components/v3` (Band, Schicht, Knöpfe, Wahl, Zeichen, Rhythmuskurve, Kopfzeilen, Atemfigur ×3; STYLEGUIDE §5.3). Die alte Oberfläche bleibt in `:app` und nutzt das Modul nicht; Szenen `v3_bausteine`/`v3_schicht` im `ScreenshotTest`.
8. `:core:testing`: Test-Matrix, Harness-Gerüst, Findings, Fakes; Feature-Hilfen bleiben in den Tests der Features.
9. Debug-Build heißt „Atemkraft 3 (Vorschau)“; Schalter `v3Ui` vorhanden, ab Werk aus bis Phase 4 Seiten liefert. **Scheibe 1 (2026-12-01):** `BuildConfig.V3_UI` ist im Debug-Build an (`buildTypes.debug`), im Release aus. `MainActivity` verzweigt: Debug öffnet die Schale `AtemraumApp` (ein NavHost ohne Tabs, Start im Raum, Ablauf als Overlay, Module `:feature:raum` und `:feature:ablauf`), Release zeigt 2.11 unverändert. Kein Test startet `MainActivity`; die 24 Referenzbilder bleiben gleich. Aufbau: [v3-raum.md](v3-raum.md). **Paket P4 (2026-12-02):** Ablauf vollständig (RN-18 bis RN-22, RN-43, RN-45a bis c, RN-21) und vorläufige Einstellungen im Modul `:feature:einstellungen` (RN-11 Ausschnitt, RN-50); neu gespeichert nur `breath_form_name` und `session_dark`, noch nicht in der Sicherung. Aufbau: [v3-ablauf.md](v3-ablauf.md). **Scheibe 2 (2026-12-02):** Stille vollständig in der Vorschau – „Stille einrichten“ (Seite RN-23) mit „Klang & Stimme“ (RN-24) und „Ton und Welle“ (RN-50 #stille), der Lauf über das Stille-Segment des Kerns (RN-25, Herkunft `PlanOrigin.STILLNESS`, „Vorher atmen“ als ein Plan und ein Eintrag) und das Ende (RN-5b, RN-5). Kein neuer Schlüssel: Es gelten die Schlüssel des Meditations-Tabs von 2.11 (`MeditationConfig`, `med_auto_calm`, `med_show_time`); die Konstante „resonanz“ steht als `ExerciseIds.BREATH_BEFORE` in `:core:domain` und wird auch von 2.11 gelesen. Aufbau: [v3-stille.md](v3-stille.md). **Scheibe 3, Paket P2 (2026-12-02):** „Alle Übungen“ im Modul `:feature:uebungen` (RN-13, RN-14 #bis3/#filter/#az/#reg-form, RN-42 #filter-leer): Familien, Filter (UND, mit der gespeicherten Anpassung), Register Atemform und A–Z, Gewohnheiten, eigene Muster; ▶ beginnt über den Raum (`RaumViewModel.startExercise`, Fragen in der Schale als `RaumQuestions`), die Zeile führt zum Tafel-Platzhalter. Geteilt und verhaltensgleich für 2.11: `ExerciseFilters.yogaOrdered` (aus `HomeScreen` herausgelöst); neu rein in `:core:domain` `breathShapeOf`. Kein neuer Schlüssel. Aufbau: [v3-uebungen.md](v3-uebungen.md). **Scheibe 3, Paket P3 (2026-12-02):** Anlässe (RN-46) und Suche (RN-14) als Zustände von „Alle Übungen“ über dieselbe Suchlogik wie 2.11 (`SituationSearch`, eigene Muster als Namen); geteilt und verhaltensgleich für 2.11: `moreFamilyFor` (Regel des Verweises „Mehr: <Familie> ›“, aus `HomeScreen` herausgelöst). Der Suchtext lebt nur im `rememberTextFieldState` der Seite und als Wert im Speicher des ViewModels (SEC-PRIV-06); kein neuer Schlüssel.

Danach optional Zwischenstand **v2.12** (Entscheidung 5) – Push und Tag nur mit Zusage (PROZ-04).

## 3. Upgrade-Test 2.11 → 3.0

- **Am Gerät mit der Release-Kennung:** 2.11 installieren (gleicher Schlüssel), eigene Muster mit vorheriger Fassung, Logbuch mit Befinden und „→ Stille“, Markierungen, Anpassungen mit Stille, Stimme, Erinnerung und Shortcut anlegen; 3.0 darüber installieren; alles vergleichen, Shortcut und Erinnerung auslösen.
- **In der Vorschau-App:** Sie hat eigene Daten (`app.atemkraft.debug`); Datenstand per Export aus 2.11 und Import in die Vorschau übertragen.
- **Automatisch:** Robolectric-Fall mit einer 2.11-Datenbank und einer DataStore-Datei als Fixture; Sicherungs-Fixtures aller Versionen.

## 4. Phase 5: Umschalten und Löschen

1. Alle Seiten der Vorschau erfüllen SEITE-01…08 und haben die Gerätedurchsicht bestanden.
2. `v3Ui` im Release an; ein Release-Kandidat geht durch den Upgrade-Test (Abschnitt 3).
3. Löschen, getrennt nach Paketen, je mit `check.sh` grün: alte `ui/<feature>`, `GraphState`, `PlaybackState`/`PlaybackHost` als Oberflächen-Wurzel, `BreathSessionController`/`MeditationController`/`SilenceAfterBreath` (durch `SessionEngine` ersetzt), Debug-Seiten Atemlehre und Pranayama nur, wenn der Eigentümer sie nicht mehr braucht.
4. minSdk-Absicherung (S-56), dann Abnahme (Phase 6).
