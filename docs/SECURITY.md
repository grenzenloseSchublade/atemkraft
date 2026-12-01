# Atemkraft – Sicherheit und Datenschutz

Sicherheits-, Datenschutz-, Lieferketten- und Release-Regeln für Atemkraft (`app.atemkraft`). Zielgruppe: Maintainer und Claude. Gegenstück für Design, Text und Code: [STYLEGUIDE.md](STYLEGUIDE.md).

- **Stand:** 2026-10-31 (v2.11.0 und `main`).
- **Schlüsselwörter:** MUSS / DARF NICHT / SOLL im Sinne von RFC 2119.
- **Regelformat** (gemeinsam mit STYLEGUIDE): `ID | Stufe | Regel | Warum | Prüfung`. `auto:` nennt Werkzeug und Check (siehe [Automatische Prüfung](#automatische-pruefung)), `manuell:` nennt Review oder Checklisten-Schritt. In der Check-Tabelle stehen die vollen Regel-IDs.
- **Grundlage:** OWASP MASVS v2.1.0 (L1 + Privacy), Android Security Checklist, Google-Play-Richtlinien, F-Droid Inclusion Policy. Zuordnung zu den Qualitätsmerkmalen (Security, Safety) nach ISO/IEC 25010: [PROCESS.md](PROCESS.md#iso25010).

<a id="melden"></a>
## Sicherheitslücke melden

**Bitte keine öffentlichen Issues für Sicherheitslücken.** Melde sie über GitHub Private Vulnerability Reporting: *Security* → *Advisories* → **Report a vulnerability**. Ist das Formular nicht erreichbar, eröffne ein Issue ohne technische Details und bitte um Kontakt. Reports in English are welcome.

| Punkt | Zusage |
|---|---|
| Inhalt der Meldung | betroffene Version, Gerät/Android-Version, Schritte zum Nachstellen, Auswirkung, ggf. Fix-Idee |
| Eingangsbestätigung | in der Regel innerhalb von 7 Tagen (Ein-Personen-Projekt) |
| Ersteinschätzung | innerhalb von 30 Tagen |
| Fix und Offenlegung | koordiniert; Ziel ist ein Fix innerhalb von 90 Tagen, danach ein GitHub Security Advisory mit Nennung (auf Wunsch) |
| Unterstützte Version | nur die jeweils neueste Release-Version, keine Backports |
| Nicht im Scope | gerootete oder kompromittierte Geräte, Reverse Engineering, fehlende Obfuskation oder Tamper-Erkennung (die App ist Open Source und enthält keine Geheimnisse) |

### Echtheit einer APK prüfen

Alle offiziellen Releases sind mit diesem Zertifikat signiert, auf allen Kanälen dasselbe:

| Feld | Wert |
|---|---|
| Subject | `CN=grenzenloseSchublade, O=Atemkraft` (RSA 4096) |
| Zertifikat SHA-256 | `75:02:2D:EF:E6:5A:A2:4E:22:3F:3E:79:88:0F:09:F4:23:45:67:57:00:2F:F0:B3:3B:A2:AE:29:B9:F4:18:90` |
| ohne Trennzeichen | `75022defe65aa24e223f3e79880f09f423456757002ff0b33ba2ae29b9f41890` |

Prüfen mit `apksigner verify --print-certs atemkraft-vX.Y.Z.apk`, AppVerifier oder Obtainium. Die SHA-256 jeder APK steht in den Release-Notes. Eine APK mit anderem Zertifikat, insbesondere `CN=Android Debug`, ist kein offizielles Release.

<a id="prinzipien"></a>
## Prinzipien und Daten-Inventar

Atemkraft ist **offline-first**: kein Konto, kein Server, keine Telemetrie, keine Werbung. Alle Nutzerdaten bleiben auf dem Gerät. Einzige Ausnahme ist der optionale, per Tap ausgelöste Stimm-Download ([Netzwerk](#netzwerk)). Es gibt **keine Cloud-Anbindung**, auch kein Android-Cloud-Backup (Datenhoheit, [DECISIONS 2026-10-05](DECISIONS.md)). Daten verlassen das Gerät nur auf ausdrücklichen Wunsch: als Export-Datei an einen selbst gewählten Ort oder per lokaler Gerät-zu-Gerät-Übertragung beim Handywechsel ([Speicherung](#speicherung)). Für Nutzer zusammengefasst in der [Datenschutzerklärung](PRIVACY.md).

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-PRIV-01 | DARF NICHT | Analytics-, Crash-Reporting-, Werbe- oder Tracking-SDKs, Google Play Services oder Firebase einbinden, auch nicht transitiv. | Offline-Versprechen; F-Droid-Anti-Feature *Tracking*. | auto: `sec-deny-deps`, `apk-dex-deny` |
| SEC-PRIV-02 | MUSS | Einzige Netzverbindung der App ist der nutzerinitiierte Stimm-Download. Externe Links sind konstante `https://`-URLs, die der Browser öffnet. Jede neue Verbindung steht im selben Commit in der Endpunkt-Tabelle, im README und in der Datenschutzerklärung. | Transparenz; Play Data safety bleibt wahr. | auto: `sec-net-endpoints`; manuell: Review |
| SEC-PRIV-03 | MUSS | Keine Abflüsse auf dem Gerät: keine Gerätekennungen (Android ID, Werbe-ID, IMEI, Seriennummer), kein Logging in `app/src/main` (Ausnahme: hinter `BuildConfig.DEBUG`, ohne Nutzerdaten), keine Zwischenablage ohne Nutzeraktion, auf dem Sperrbildschirm nur generischer Status (nie Übungsnamen oder Logbuchdaten). | Logcat, Zwischenablage und Sperrbildschirm sind für Dritte sichtbar. | auto: `sec-device-leaks`; manuell: Review der Notifications |
| SEC-PRIV-04 | MUSS | Jedes persistierte Feld steht im Daten-Inventar (Zeile im selben Commit). Nutzer können ihre Daten in der App löschen, ohne Reste; Löschaktionen sind gegen Fehltipp geschützt (STYLEGUIDE MUSTER-05). | Datenminimierung und Nutzerkontrolle nachweisbar. | manuell: Review bei Diff an `data/local/*`, `SettingsRepository.kt` |
| SEC-PRIV-05 | MUSS | Texte zur Datennutzung (App, README, Store) sind wahr und vollständig („offline, außer optionalem Stimm-Download“). Eine Datenschutzerklärung liegt unter `docs/PRIVACY.md` und ist im Über-Screen verlinkt. | Play-Pflicht auch ohne Datenerhebung; DSGVO Art. 13. | auto: `sec-privacy-link`; manuell: Inhalt |
| SEC-PRIV-06 | MUSS | Freitext-Eingaben zum Befinden (Befindens-Suche) sind flüchtig: nur `rememberSaveable`, nie DataStore, Room, Datei oder Log; sie verfallen beim Leeren der Suche. **Einzige Ausnahme:** der selbst gewählte Name eines eigenen Musters (bewusst gespeichert, bereinigt, ≤ 80 Zeichen, nie im Log). Jedes Freitextfeld: `autoCorrectEnabled = false` und `IME_FLAG_NO_PERSONALIZED_LEARNING` (Hinweise unten). | Eingaben zum Befinden sind gesundheitsnah; Tastaturen lernen und synchronisieren sonst Wörter. | auto: `sec-device-leaks`; manuell: Review bei neuen Textfeldern (EditorInfo des Feldes) |

**Hinweise zu SEC-PRIV-06:** Der Name eines eigenen Musters liegt in Room `saved_patterns.name` und wird exportiert, bereinigt wie beim Import (`PatternBackup.cleanName`, keine Steuer- und Formatzeichen). Das IME-Flag setzen `SearchField` und `NoPersonalizedLearning` am Namensfeld über `InterceptPlatformTextInput`; es ist eine Bitte an die Tastatur, kein Schutz vor einer bösartigen.

**Daten-Inventar (Stand `main`)**

| Speicherort | Inhalt | Sensitivität | Gerät-zu-Gerät / Export | Löschweg |
|---|---|---|---|---|
| Room `log_entries` | Art (Atemübung/Meditation), Übung, Zeitpunkt, Dauer, Runden, seit v2.12 die Stille danach (`silenceMs`, Anteil der Dauer, wenn die Übung in die Stille mündete); das Befinden danach (`feeling`, Selbstauskunft „ruhiger“ … „müder“ als Enum-Name, `null` = nicht beantwortet, SEC-LEGAL-04) | gesundheitsnah, niedrig bis mittel (Übungs-IDs können auf Erkrankungen hindeuten; das Befinden ist eine Selbstauskunft zum Wohlbefinden) | je nach Hersteller (ab Android 12) / ja (Sicherungsdatei) | einzelner Eintrag: Logbuch → Stift → „Eintrag löschen“ (zweistufig, ab v2.12); alles: *Einstellungen → Daten → „Logbuch leeren“* (zweistufig); App-Speicher löschen |
| Room `saved_patterns` | Name (frei wählbar, höchstens 80 Zeichen, SEC-PRIV-06), Phasenlängen, Art (`activating`: aktivierend ja/nein), Herkunft (`origin`), Dauer (`minutes`), Phasenfolge eigener Muster (`phases`, z. B. `in:4,hold:1,out:6`) und Speicherzeitpunkt gespeicherter und eigener Muster; vorherige Fassung (`previousPhases`, `previousMinutes`, `previousName`, Schema 7: Stand vor der letzten Editor-Sitzung, eine Stufe, für „Vorherige Fassung wiederherstellen“) | niedrig | je nach Hersteller (ab Android 12) / ja (mit Anpassung; die vorherige Fassung nicht) | einzeln löschen (Karte oder Detailseite, zweistufig; Anpassungen und Bestätigungen gehen mit) |
| JobScheduler (System) | geplanter Job der lokalen Erinnerung (`ReminderJobService`, Job-Id 2900): nur der nächste Zeitpunkt, keine Inhalte | keine | nein / nein | Erinnerung ausschalten, App-Speicher löschen, Deinstallieren |
| DataStore `settings` | Einstellungen (inkl. Vibration als Welle `cue_haptic_wave`, Ansage der Phasen `cue_speak_phases`, bestätigter Sicherheitshinweise `safety_acknowledged_ids`: je eingebauter Übung ihre Id, je Muster und Entwurf Id und Folge – Löschen eines Musters entfernt seine samt Anpassungen; und Anzeige während Atemübung und Meditation, z. B. `session_auto_calm`, `session_silence_after`, seit v2.12 `session_afterglow`, `med_show_time`, seit v2.12 „Vorher atmen“ `med_breath_before` in Minuten, 0 = aus, Anleitung „Body-Scan“ `med_body_scan` und Ende „Zum Einschlafen“ `med_sleep_ending`), Anpassungen pro Übung (`iv_<id>_dur`, `_in`, `_hold`, `_ex`, seit v2.12 `_still` = „Danach Stille“ in Minuten, 0 = aus), Markierungen „Tut mir gut“ (`marked_exercises`), „Serie zeigen“ (`show_streak`), Verlauf im Tab „Meins“ aufgeklappt (`own_history_weeks_open`) und gewählte Sammlung dort (`own_collection`), „Befinden am Ende fragen“ (`feeling_prompt`, fehlt = noch nie angeboten), lokale Erinnerung (`reminder_enabled`, `reminder_minute`, `reminder_days`), Willkommenskarte geschlossen (`welcome_dismissed`), ob die Benachrichtigungs-Erlaubnis schon erfragt wurde (`notification_asked`), Zeitpunkt eines Zurücksetzens nach beschädigter Datei (`settings_reset_at`) und ob es gemeldet ist (`settings_reset_seen_at`) | niedrig | je nach Hersteller (ab Android 12) / Markierungen und Einstellungen ohne Gerätespezifisches | zurücksetzen pro Übung, App-Speicher löschen |
| Launcher (dynamischer App-Shortcut „Zuletzt geübt“, `ShortcutManager`) | Name der zuletzt geübten Übung bzw. des eigenen Musters als Beschriftung, nicht bei der Resonanz-Atmung; ohne öffnbaren Logbuch-Eintrag entfernt | niedrig (im Menü des App-Symbols sichtbar) | nein / nein (dynamische Shortcuts werden nicht gesichert) | Logbuch leeren, Muster löschen, App-Speicher löschen |
| `files/tts/` | Stimmmodelle (öffentliche Daten, bis ca. 130 MB), beim Entpacken ein Zwischenordner `.<stimme>.staging` | keine | nein / nein | „Stimme löschen“ |
| `files/tts/.download/` | Teil-Download (Reste am alten Ort `cache/` löscht die App beim Start) | keine | nein / nein | bei Abbruch oder Fehler sofort; nach Prozess-Ende beim nächsten App-Start |
| Activity-Zustand (flüchtig, `rememberSaveable`) | Suchtext der Befindens-Suche (SEC-PRIV-06) | gesundheitsnah | nein / nein | Suche schließen (X, Zurück, „Alle zeigen“), App beenden |

**Sicherungsdatei** (`atemkraft-sicherung-<datum>.json`, Format `atemkraft-muster` v2; Dateien im Format v1 – nur Muster, `atemkraft-muster-<datum>.json` – bleiben einlesbar): zusätzlich zu den Mustern das Logbuch samt Befinden (`logbook`), die Markierungen „Tut mir gut“ (`marked`: eingebaute Übungen und seit v2.12 die Meditation `meditation`; die gespeicherter Muster am Muster, `patterns[].marked`, seit v2.12 – beim Einlesen folgt sie der neuen Id) und die Einstellungen ohne Gerätespezifisches (`settings`: Klang, Anzeige samt Nachklang `afterglow`, Meditation samt „Vorher atmen“ `meditationBreathBefore` 0–10 min, `meditationBodyScan` und `meditationSleepEnding`, beide seit v2.12 und optional, „Serie zeigen“, „Befinden am Ende fragen“, Anpassungen eingebauter Übungen; nicht Stimme, Erinnerung, bestätigte Sicherheitshinweise, Gerätezustände). Unverschlüsselt; das sagt die Datenschutzerklärung. Der Import zeigt eine Vorschau und schreibt erst nach Bestätigung: Muster und Logbuch zusammengeführt ohne Dubletten (Logbuch: gleiche Art, Übung und Startzeit), Markierungen dazu, Einstellungen nur auf Wunsch. Grenzen: höchstens 8 MiB, 500 Muster, 20 000 Logbuch-Einträge (Art und Familie bekannt, Id `[A-Za-z0-9_-]{1,64}`, Name ohne Steuer-/Format-Zeichen, Dauer bis 24 h, Runden bis 10 000; unbekanntes Befinden = keine Antwort), 200 Markierungen und Anpassungen; Einstellungs-Werte nur mit bekannten Enum-Namen und in den App-Grenzen. Seit v2.12 trägt ein Logbuch-Eintrag optional `silenceMs` („Atmen → Stille“, nur bei Atemübungen, höchstens die Dauer). Seit v2.12 stehen in `settings` auch `hapticWave` (Vibration als Welle) und `speakPhases` (Ansage der Phasen), beide optional, in der Fixture `v2-2.12.0.json`. Für die Muster gilt: Name, Phasenlängen, Art, Herkunft (`origin`: Muster des Tages oder eigenes Muster), Vorgabedauer (`minutes`), Phasenfolge eigener Muster (`phases`), Speicherzeitpunkt und Anpassung gespeicherter Muster (seit v2.12 mit `silence`, „Danach Stille“ 0–60 min, optional; Fixture `v2-2.12.0.json`) sowie der Exportzeitpunkt – nicht die vorherige Fassung (`previous*`, nur lokale Rücknahme; das Format bleibt unverändert, PROZ-08 braucht keine neue Fixture); `origin`, `minutes` und `phases` sind optional, ältere Versionen überlesen sie (bei `phases` tragen die Phasenlängen deren Zusammenfassung); Ort wählt der Nutzer über das Storage Access Framework, die App behält keinen Zugriff. Der Import übernimmt nur, was die App selbst erzeugen könnte (Leitplanken des Generators, bei einer Phasenfolge stattdessen deren Regeln: 2–12 Phasen, je 1–30 s, mindestens ein Ein und ein Aus, nur bei eigenen Mustern; Stepper-Grenzen, Dauer 1–30 min, Namen ohne Steuer-/Format-Zeichen). Gespeichert werden keine Messwerte, keine Freitexte außer dem selbst gewählten Namen eigener Muster (höchstens 80 Zeichen, bereinigt wie beim Import; nicht die Befindens-Suche) und keine Identität. Logbuch-Daten werden vorsorglich wie Gesundheitsdaten behandelt.

**Deinstallieren:** Die App setzt `android:hasFragileUserData="true"` (wirksam ab Android 10). Android fragt dann beim Deinstallieren, ob die App-Daten behalten werden sollen; bejaht man, bleiben sie im App-Speicher des Geräts (nicht in einer Cloud) und sind nach einer Neuinstallation mit derselben Signatur wieder da. Ohne diese Wahl löscht Android alles.

<a id="berechtigungen"></a>
## Berechtigungen

Vollständige Allowlist für das gemergte Release-Manifest (`config/security/permissions.allow`):

| Berechtigung | Zweck |
|---|---|
| `INTERNET` | nur der optionale Stimm-Download |
| `VIBRATE` | Haptik bei Phasenwechseln bzw. als Welle im Takt des Kreises und Tipp-Tick am Kreis (beides hinter dem Schalter „Vibration“); Rasten des Zeitrings als Berührungs-Feedback (`USAGE_TOUCH`, folgt der Android-Einstellung) |
| `WAKE_LOCK` | laufende Meditation oder Atemübung im Doze-Modus (`PARTIAL_WAKE_LOCK` im `PlaybackService`) |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Meditation und Atemübung laufen bei gesperrtem Bildschirm und im Hintergrund weiter (`PlaybackService`, AUDIO-04) |
| `POST_NOTIFICATIONS` | Status der laufenden Sitzung; einmal erfragt nach dem Ende der ersten Sitzung (nie vor dem ersten Atemzug), bei Ablehnung laufen Sitzungen weiter, ohne sichtbare Benachrichtigung. Auch die lokale Erinnerung; dann fragt das Einschalten der Erinnerung danach |
| `RECEIVE_BOOT_COMPLETED` | nur für die lokale Erinnerung (aus ab Werk): Der JobScheduler behält ihren geplanten Job über einen Neustart nur damit (`JobInfo.setPersisted`); die App hat dafür keinen Receiver |
| `app.atemkraft.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | automatisch von androidx.core, signature-geschützt, nur intern |
| `<queries>` `TTS_SERVICE` | Sichtbarkeit der System-Sprachausgabe; sie erhält nur feste Ansagetexte |

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-PERM-01 | MUSS | Das gemergte Release-Manifest enthält genau die Berechtigungen der Allowlist. Eine neue braucht im selben Commit Manifest-Kommentar, Zeile in der Berechtigungstabelle der Datenschutzerklärung und Allowlist-Zeile (bei Bibliotheken mit Herkunft). Verboten u. a. `QUERY_ALL_PACKAGES`, `AD_ID`, `REQUEST_INSTALL_PACKAGES`, Speicher, Standort, Kamera, Mikrofon, Kontakte. | Minimalprinzip; Bibliotheken schleppen Berechtigungen ein. | auto: `apk-permissions`; Lint `QueryAllPackagesPermission` |
| SEC-PERM-02 | MUSS | Hintergrundarbeit minimal: Foreground Services mit kleinstem passendem Typ (Begründung im Manifest-Kommentar), Wakelocks nur `PARTIAL_WAKE_LOCK` mit Timeout und Freigabe bei Pause und Ende. Runtime-Berechtigungen werden im Kontext abgefragt. Bei jedem `targetSdk`-Bump werden FGS- und Behavior-Changes geprüft. | Akku, Play-FGS-Deklaration. | auto: `sec-wakelock`; manuell: Review |

<a id="netzwerk"></a>
## Netzwerk und Downloads

| Zweck | Ziel | Auslöser | Übertragene Daten | Empfänger |
|---|---|---|---|---|
| Stimm-Download | `https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/<stimme>.tar.bz2` (Weiterleitung auf `release-assets.githubusercontent.com`) | nur expliziter Tap | IP-Adresse, User-Agent `Atemkraft/<version>`, Zeitpunkt, Dateiname | GitHub / Microsoft (USA) |
| Links im Über-Screen | `https://github.com/grenzenloseSchublade/atemkraft` sowie dort `blob/main/docs/PRIVACY.md` und `blob/main/THIRD_PARTY_LICENSES.md` | Tap, öffnet externen Browser | – (kein App-Traffic) | – |

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-NET-01 | MUSS | Nur HTTPS: Cleartext per `network_security_config.xml` verboten (auch für Android 8, wo er sonst noch erlaubt ist), nur System-Trust-Anchors. Keine eigenen `X509TrustManager`, `HostnameVerifier` oder `SSLSocketFactory`; kein Zertifikats-Pinning auf Fremd-Hosts (Integrität sichert SEC-NET-03). | Abhören und Manipulation; Fremd-Hosts rotieren Zertifikate. | auto: `sec-tls`, `sec-tls-config`, `apk-hardening`; Lint `TrustAllX509TrustManager`, `BadHostnameVerifier` |
| SEC-NET-02 | MUSS | Downloads nur nach explizitem Tap, nie automatisch oder im Hintergrund. Die URL besteht aus der Konstanten-Basis plus Stimm-ID aus dem Code-Katalog. Quelle und Größe sind vor dem Tap sichtbar. Eigener User-Agent ohne Gerätedaten, Timeouts ≤ 30 s. | F-Droid-Opt-in-Regel, DSGVO Art. 13; keine datengesteuerten Ziele. | auto: `sec-net-endpoints`, `sec-net-client`, `sec-download`; manuell: Katalog-Review (HTTPS-Basis, SHA-256, Größe); Quelle vor dem Tap (Hinweis über dem Stimmen-Katalog, *Über → Lizenzen*) |
| SEC-NET-03 | MUSS | Jede Stimme ist im Katalog mit SHA-256 und Größe gepinnt. Der Download wird beim Streamen gehasht und **vor** dem Entpacken verglichen; bei Abweichung wird er gelöscht. Ändert sich ein Asset upstream, ist das ein Katalog-Update im Code. | Modelle werden von nativem Code geparst. | auto: JUnit `VoiceArchiveSafetyTest` (falscher Hash, Übergröße – Datei gelöscht); manuell: Review von Katalog-Updates |
| SEC-NET-04 | MUSS | Archive werden in einen Staging-Ordner je Stimme entpackt. Jeder Zielpfad liegt darin, erlaubt sind nur reguläre Dateien und Ordner, Größe und Eintragszahl sind begrenzt (höchstens 1000 Einträge und 300 MB entpackt, gezählt beim Schreiben; Ist-Größen der Archive in der KDoc von `MAX_ARCHIVE_ENTRIES`). Installiert wird atomar (Staging-Ordner, dann Umbenennen); Reste werden beim App-Start entfernt. | Path Traversal, Archiv-Bomben, halbe Installationen; die Grenzen greifen, falls der Hash-Pin (SEC-NET-03) je versagt. | auto: JUnit `VoiceArchiveSafetyTest` (`../`, Symlink, zu viele Einträge, zu viel Inhalt – Staging-Ordner gelöscht, nichts daneben); manuell: Review von `VoiceModelManager` (atomares Umbenennen, Aufräumen beim Start) |

<a id="plattform"></a>
## Plattform-Interaktion

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-PLAT-01 | MUSS | `android:exported` ist immer explizit. Exportiert sind nur `MainActivity` (Launcher) und geschützte Bibliotheks-Komponenten aus `config/security/exported.allow`. Keine eigenen Manifest-Receiver (auch nicht für Neustart oder Erinnerung: die plant der JobScheduler); dynamische Receiver nur mit `RECEIVER_NOT_EXPORTED`. | Kleine IPC-Angriffsfläche. | auto: `apk-exported`, `sec-components`; Lint `ExportedService`, `ExportedReceiver` |
| SEC-PLAT-02 | MUSS | Die App wertet keine Intent-Daten oder Extras von außen aus und hat keine `<data>`-Intent-Filter; Deep-Links nur nach Review mit Allowlist-Validierung jedes Parameters. Einzige Ausnahme: die feste Aktion der App-Shortcuts, ohne Parameter ([spec/navigation.md](spec/navigation.md)). PendingIntents sind explizit und `FLAG_IMMUTABLE`. | Fremde Apps erreichen die exportierte Activity; Intent-Hijacking. | auto: `sec-intents`; Lint `UnspecifiedImmutableFlag`; manuell: Review bei Diff an Navigation |
| SEC-PLAT-03 | DARF NICHT | WebView, JavaScript-Bridges oder dynamisch geladener Code (`DexClassLoader`, `System.load` aus beschreibbaren Pfaden). Heruntergeladene Modelle sind Daten, nie Code. | Play-Policy gegen Code-Download; F-Droid. | auto: `sec-no-dyncode`; Lint `SetJavaScriptEnabled` |

<a id="speicherung"></a>
## Speicherung und Backup

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-STORE-01 | MUSS | Persistente Daten nur im app-internen Speicher (Room, DataStore, `filesDir`, `cacheDir`); kein externer Speicher, kein `MediaStore`, kein `MODE_WORLD_*`. Ein Export läuft nur über das Storage Access Framework. | App-Sandbox, keine Speicher-Berechtigung. | auto: `sec-storage`; Lint `WorldReadableFiles`, `SdCardPath` |
| SEC-STORE-02 | MUSS | **Kein Cloud-Backup:** `android:allowBackup="false"`, und `data_extraction_rules.xml` schließt `cloud-backup` für jede Domäne aus. Erlaubt ist nur `device-transfer` (lokal, ab Android 12, ohne `files/tts`; wirkt je nach Gerät, Hinweise unten). Persistenz über eine Neuinstallation nur per Export-Datei; der Import behandelt sie als nicht vertrauenswürdig (Grenzen: „Sicherungsdatei“ oben). | Datenhoheit: gesundheitsnahe Daten verlassen das Gerät nicht ohne ausdrückliche Wahl. | auto: `sec-backup`; Lint `DataExtractionRules`; JUnit `PatternBackupTest` |
| SEC-STORE-03 | MUSS | Room-Schemaänderungen nur mit expliziter `Migration` und Migrationstest, Schema exportiert nach `core/data/schemas/`; `fallbackToDestructiveMigration*` ist verboten. DataStore hat einen `corruptionHandler` (beschädigte Datei → Standardwerte plus Marke `settings_reset_at`, kein Absturz); Lesefehler liefern Standardwerte. Enums nach CODE-05 (unter ihrem Namen). | Das Logbuch ist Nutzerhistorie; ohne Cloud-Backup wäre „App-Speicher löschen“ die einzige Rettung. | auto: `sec-room`, `ordinal-persist`; JUnit `DatabaseMigrationTest`; manuell: Review des `corruptionHandler` |

**Hinweise zu SEC-STORE-02:** Laut [Android-Doku](https://developer.android.com/guide/topics/manifest/application-element#allowbackup) schaltet `allowBackup="false"` die Übertragung auch ab Android 12 ab, nur auf Geräten mancher Hersteller nicht; Nutzertexte sagen deshalb „je nach Hersteller“. Unter Android 12 schaltet `allowBackup="false"` auch `device-transfer` ab.

<a id="lieferkette"></a>
## Lieferkette

**Herkunftsnachweis gepinnter Binärartefakte**

| Artefakt | SHA-256 | Herkunft | Enthaltene Komponenten |
|---|---|---|---|
| `com.github.k2-fsa.sherpa-onnx:sherpa-onnx:v1.13.6` (AAR, von JitPack; gepinnt in `gradle/verification-metadata.xml`) | `0012d9a28f15bd6fb966b62b70a75da3990512fdccce28b83098248ce4be1698` | Release `v1.13.6` von `k2-fsa/sherpa-onnx`: JitPack installiert laut `jitpack.yml` von sherpa-onnx das AAR aus dem GitHub-Release unverändert; byte-identisch mit dem GitHub-Asset (verglichen 2026-10-24) | sherpa-onnx (Apache-2.0), onnxruntime 1.27.1 (MIT), espeak-ng (GPL-3.0-or-later), piper-phonemize (MIT), OpenFst/Kaldi-Bausteine (Apache-2.0), Eigen (MPL-2.0), hclust-cpp und Darts-clone (BSD-2-Clause), KISS FFT (BSD-3-Clause), Supertonic-Teile und nlohmann/json (MIT); vollständig mit Commits in [THIRD_PARTY_LICENSES.md](../THIRD_PARTY_LICENSES.md). In die APK kommen daraus nur `libsherpa-onnx-jni.so` und `libonnxruntime.so` (byte-gleich, ohne erneutes Strippen); die C- und C++-API (`libsherpa-onnx-c-api.so`, `-cxx-api.so`) lädt niemand und ist ausgeschlossen (`app/build.gradle.kts`, `packaging`) |
| `gradle/wrapper/gradle-wrapper.jar` | `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98` | offizieller Gradle-9.8.2-Wrapper | – |

Im Repo liegen keine Bibliotheken als Datei (der F-Droid-Scanner lehnt `.aar`/`.jar`/`.so` im Quellbaum ab). Neben jeder eingecheckten Binärdatei liegt `<datei>.sha256` (prüfbar mit `sha256sum -c` im selben Ordner); erlaubte Binärdateien stehen in `config/security/binaries.allow`. Bibliotheken aus Repositories außerhalb von Google und Maven Central pinnt die **gezielte** Gradle Dependency Verification in `gradle/verification-metadata.xml` (AAR und POM; Abweichung = Build-Abbruch). Alle übrigen Gruppen sind dort per `trust`-Regel ausgenommen: Eine volle Verifikation aller Abhängigkeiten pflegt Dependabot nicht mit, jeder Update-PR fiele durch, und Google Maven und Maven Central liefern unveränderliche Releases. Die Gradle-Distribution ist per `distributionSha256Sum` gepinnt (`21bd5da2…89607`, veröffentlichter Digest von `gradle-9.8.2-bin.zip`).

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-SUP-01 | MUSS | Repositories nur `google()`, `mavenCentral()`, `gradlePluginPortal()` (nur Plugins), jeweils mit Content-Filter (Google nur `com.android.*`, `com.google.*`, `androidx.*`; die anderen nie diese Gruppen); `FAIL_ON_PROJECT_REPOS` bleibt. Jedes weitere Repo nur in `exclusiveContent` mit `includeGroup` und SHA-256-Pin je Gruppe (Herkunftsnachweis oben). Kein `mavenLocal`, kein `http`. | Dependency Confusion, veränderliche Artefakte. | auto: `sec-repos` |
| SEC-SUP-02 | MUSS | Build-Eingaben gepinnt: `distributionSha256Sum` im Wrapper; eingecheckte Binärdateien nur nach Allowlist, je mit `<datei>.sha256` und Herkunftsnachweis; keine Bibliotheksdateien im Repo. Bibliotheken aus Nicht-Standard-Repos: SHA-256 in `gradle/verification-metadata.xml` und im Herkunftsnachweis. Updates nur vom Upstream-Release, Digest gegen den veröffentlichten geprüft (sherpa-onnx: Schritt 13). | Manipulierte Distribution oder Bibliothek. | auto: `sec-pinned-inputs`; CI `wrapper-validation` |
| SEC-SUP-03 | SOLL | Dependabot (`gradle`, `github-actions`, monatlich, gruppiert) und Dependabot-Alerts sind an. Gebündelte native Komponenten (sherpa-onnx, onnxruntime, espeak-ng) werden monatlich gegen GHSA/OSV abgeglichen; Security-Fixes in Netz-, Parser- und Native-Bibliotheken kommen innerhalb von 30 Tagen. | Bekannte Schwachstellen; die Native-Bausteine im sherpa-onnx-AAR kennt Dependabot nicht (Checkliste Schritte 13, 14). | auto: `sec-actions` (`dependabot.yml`), `check-github`; manuell: Checkliste Schritt 14 |

<a id="build-signatur"></a>
## Build und Signatur

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-BUILD-01 | MUSS | Ohne Release-Key entsteht nur eine unsignierte APK (`app-release-unsigned.apk`, Gradle-Warnung), nie stillschweigend eine debug-signierte. Debug-Signatur nur mit `-PallowDebugSignedRelease=true` für Testbuilds. Der öffentliche `app/debug.keystore` signiert nie ein verteiltes Artefakt. Jede APK/AAB wird vor der Veröffentlichung gegen den Fingerprint geprüft. | Nutzer, F-Droid (baut unsigniert, übernimmt die Entwickler-Signatur) und Obtainium prüfen gegen den Fingerprint. | auto: `apk-cert` (unsigniert oder `CN=Android Debug` = Fehler) |
| SEC-BUILD-02 | MUSS | Release- und Upload-Key liegen außerhalb des Repo-Baums, je mit mindestens zwei verschlüsselten Offline-Backups. Passwörter stehen im Passwortmanager und für den Build nur in einer Properties-Datei außerhalb des Repo-Baums (`chmod 600`, Ort in den Hinweisen unten). Claude darf Keystores und Signatur-Passwörter weder lesen noch ausgeben (Deny-Regeln in `.claude/settings.json`). | Verlust heißt kein Update-Pfad; der Agent hat Shell-Zugriff. | auto: `sec-secrets`; manuell: Checkliste Schritt 15 |
| SEC-BUILD-03 | MUSS | Release-Härtung: `isMinifyEnabled = true`, nicht `debuggable`, kein `testOnly`, kein `usesCleartextTraffic`; `dependenciesInfo { includeInApk = false }`; nur genutzte Native Libs (`config/security/native-libs.allow`; ohne die C- und C++-API von sherpa-onnx). | Angriffsfläche; der Dependency-Info-Block blockiert F-Droid. | auto: `apk-hardening`, `sec-gradle-flags` |
| SEC-BUILD-04 | MUSS | Releases nur aus einem frischen Klon (`git clone`, **kein** `git worktree`: darin findet AGP kein Git und schreibt keine Revision, der Nachbau aus einem Klon wiche dann ab) des annotierten Tag-Commits, gebaut nach Commit und Tag; die Revision in `META-INF/version-control-info.textproto` ist der Tag-Commit. | Nachweis, dass das Asset aus dem Quellstand stammt. | auto: `apk-provenance` |
| SEC-BUILD-05 | MUSS | `versionCode` steigt um genau 1. Je Release drei APKs mit **demselben** `versionCode` (ABI-Splits: Universal, `arm64-v8a`, `armeabi-v7a`; Namen in Checkliste Schritt 7) und das App Bundle für Play; kein ABI-Versatz im `versionCode`. Veröffentlichte Assets werden nie ersetzt, eine Korrektur ist eine neue Patch-Version. Release-Notes nennen SHA-256 jeder APK und den Fingerprint. | Eindeutige, prüfbare Releases. | auto: CI `release-verify` (Nachbau und Vergleich je APK); manuell: Checkliste Schritte 2, 7 |
| SEC-BUILD-06 | SOLL | Release-Builds sind mit JDK 17 reproduzierbar (`scripts/build.sh` bricht Release-Aufgaben mit anderem JDK ab); Native Libs werden unverändert aus dem AAR übernommen (`keepDebugSymbols`, kein NDK-abhängiges Strippen); das Baseline-Profil nur als eingecheckte Regeldatei (`baseline-prof.txt`), nie vom Gerät. CI baut jedes Release aus dem Tag nach und vergleicht mit dem Asset. | Voraussetzung für F-Droid mit Entwickler-Signatur. | auto: CI `release-verify` (Job `rebuild-compare`) |

**Hinweis Debug-Build:** Er trägt die Kennung `app.atemkraft.debug` (`applicationIdSuffix`, Name „Atemkraft 3 (Vorschau)“, Vorschau des Neubaus v3.0 hinter dem Schalter `BuildConfig.V3_UI`, eigene `shortcuts.xml` in `app/src/debug/res`) und läuft neben der Release-App mit eigenen Daten; er wird nie verteilt (SEC-BUILD-01), die Release-Kennung `app.atemkraft` bleibt unverändert.

**Hinweise zu SEC-BUILD-02 und -05:** Standardort der Properties-Datei ist `~/.config/atemkraft/keystore.properties` (sonst `ATEMKRAFT_KEYSTORE_PROPERTIES`), der Keystore liegt daneben (Ordner 700, Dateien 600). Play erhält das Bundle und teilt selbst; ein Wechsel zwischen Universal- und ABI-APK derselben Version ist mit gleicher Signatur ein normales Drüberinstallieren – deshalb kein ABI-Versatz.

**Notfallplan Release-Key:** Bei Kompromittierung neuen Key erzeugen, per `apksigner rotate --lineage` rotieren, neuen Fingerprint hier und im README veröffentlichen, Advisory anlegen. Bei Verlust ohne Backup bleibt nur eine neue `applicationId`; deshalb SEC-BUILD-02.

<a id="verteilung"></a>
## Verteilung: GitHub, Google Play, F-Droid

Grundsatz: **ein Signaturschlüssel für alle Kanäle.** So bleiben Installationen kanalübergreifend updatefähig, und niemand verliert beim Wechsel sein Logbuch.

Der einmalige Weg in die Stores (Konten, Formulare, Grafiken, F-Droid-Rezept, Reihenfolge) steht in [STORE.md](STORE.md).

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-DIST-01 | MUSS (bei Store-Start) | Play App Signing mit dem eigenen Release-Key (vor dem ersten Open-Testing- oder Produktions-Release hochladen) und separatem Upload-Key. F-Droid baut aus dem Tag nach: Bibliotheken nur aus erlaubten Repositories (SEC-SUP-01), keine Binärdateien im Quellbaum; mit bitgleichem Nachbau (SEC-BUILD-06) veröffentlicht F-Droid unsere signierte APK (Rezept: [STORE.md](STORE.md)). | Ein Store-eigener Key wäre inkompatibel zu den GitHub-APKs; F-Droid Inclusion Policy. | manuell: Store-Einreichung; auto: `sec-pinned-inputs` |
| SEC-DIST-02 | MUSS | Plattformpflichten: `targetSdk` erfüllt die Play-Frist; Native Libs sind 16-KB-kompatibel (APK und AAB); Paketname und Zertifikat sind bei der Android-Entwicklerverifizierung registriert. | Play-Pflichten; Installierbarkeit auf zertifizierten Geräten. | auto: Lint `ExpiredTargetSdkVersion`, `apk-16kb`; manuell: Checkliste Schritt 10 |
| SEC-DIST-03 | MUSS | Store-Angaben sind wahr und kommen aus einer Quelle (`fastlane/metadata/android/de-DE/`). Play-Formulare (Data safety „keine Daten erhoben“, Werbe-ID, Zielgruppe, Health- und FGS-Deklaration, Datenschutz-URL) und F-Droid-Anti-Features (*NonFreeAssets* für die NC-Hörproben, SEC-LEGAL-03; ggf. *NonFreeNet*) stimmen mit diesem Dokument überein; Werte in [STORE.md](STORE.md). | Falsche Angaben führen zur Sperre. | manuell: Checkliste Schritte 10–11; auto nur „Changelog vorhanden“: CI `release-verify` |

**Hinweise zu SEC-DIST-01:** Gilt ab dem Store-Start (Stufe „MUSS (bei Store-Start)“). `Binaries:` allein ersetzt den Build aus Quellen nicht. Das vorgebaute AAR von JitPack ist ein Rest-Risiko im F-Droid-Review (Präzedenzfall SherpaTTS, [STORE.md](STORE.md)).

<a id="repo"></a>
## Repo und GitHub

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-REPO-01 | MUSS | Nie im Repo: Keystores (außer `app/debug.keystore`), Passwörter, `keystore.properties`, `local.properties`, APK/AAB/`.idsig`, lokale Agent-Einstellungen. `.gitignore` deckt das per Muster ab (`*.jks`, `*.keystore`, `*.p12`, `**/keystore.properties`, `*.idsig`, `.claude/settings.local.json`). | Secret Scanning erkennt binäre Keystores nicht zuverlässig. | auto: `sec-gitignore`, `sec-pinned-inputs` |
| SEC-REPO-02 | MUSS | GitHub: 2FA, Secret Scanning, Push Protection und Private Vulnerability Reporting sind an. Rulesets: `main` ohne Force-Push und Löschen, Tags `v*` unveränderlich. | Account-Übernahme, Leaks, unveränderliche Release-Referenzen. | auto (lokal): `check-github`; Rulesets offen: [S-43](BACKLOG.md) |
| SEC-REPO-03 | MUSS | CI-Workflows: `permissions: contents: read` als Default, Actions per 40-stelligem Commit-SHA gepinnt, nachinstallierte Werkzeuge mit fester Version (`apksigcopier=1.1.1-1` aus Ubuntu noble/universe in `release-verify.yml`), `persist-credentials: false`. Keine Release-Signatur und keine Keystore-Secrets in CI. | Kompromittierte Actions, Key-Leck. | auto: `sec-actions` |

<a id="recht"></a>
## Gesundheit, Recht und Lizenzen

Atemkraft ist eine Wellness-App und **kein Medizinprodukt** (MDR 2017/745, Erwägungsgrund 19). Die Zweckbestimmung ergibt sich aus allen Texten: App, README, Store und Release-Notes. Ton und Wortwahl regelt [STYLEGUIDE.md, Text und Ton](STYLEGUIDE.md#text). Rechtliche Einordnungen sind keine Rechtsberatung.

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEC-LEGAL-01 | DARF NICHT | Heil-, Therapie-, Linderungs- oder Präventionsversprechen in App, README, Store-Texten, Datenschutzerklärung oder Release-Notes. Wortliste maschinenlesbar in `config/health-claims.txt` (die frühere STYLEGUIDE-ID TEXT-09 verweist hierher); Ausnahmen (Verneinungen, Disclaimer) nur zeilengenau in `config/health-claims.allow`. | Sonst Medizinprodukt bzw. irreführende Werbung (HWG § 3); Play Health Policy. | auto: `ContentRulesTest health-claims` (Inhalte, `strings.xml` und die öffentlichen Texte), CI `release-verify` |
| SEC-LEGAL-02 | MUSS | Die Store-Beschreibung enthält: „Kein Medizinprodukt; diagnostiziert, behandelt, heilt oder verhindert keine Erkrankung. Für medizinischen Rat wende dich an Fachpersonal.“ Mess-, Diagnose- oder Auswertungsfunktionen mit gesundheitlicher Bewertung kommen erst nach einer MDR-Neubewertung in diesem Dokument; vor einer Monetarisierung wird der EU Cyber Resilience Act neu bewertet. | Play Health Content Policy; MDR Rule 11; CRA-FOSS-Ausnahme gilt nur ohne Monetarisierung. | auto: `ContentRulesTest health-claims` (Disclaimer wörtlich); manuell: Review |
| SEC-LEGAL-03 | MUSS | Nur FLOSS-Abhängigkeiten. Jede gebündelte oder ladbare Komponente und Stimme hat eine Lizenz, die Weiterverbreitung erlaubt, und steht mit ihr in den Credits der App und in THIRD_PARTY_LICENSES.md. Keine Stimmen aus urheberrechtlich geschütztem Material; NC-Lizenzen nur als deklarierte Ausnahme (Anti-Feature). Lizenztexte und NOTICE liegen in der APK; für GPL-Teile ist der Quellstand genannt. | Urheberrecht; Apache-2.0 § 4, GPL-3.0 § 6; F-Droid und Play. | auto: `apk-licenses`; manuell: Credits, Lizenz je Stimme im Katalog |
| SEC-LEGAL-04 | MUSS | **Befinden ist Selbstauskunft ohne Auswertung:** Die Antwort am Ende einer Sitzung („ruhiger · wie vorher · unruhiger“) steht nur als Wort am Logbuch-Eintrag. Keine Aggregation, keine Durchschnitte, keine Trends, keine Empfehlungen aus den Daten, keine Bewertung – auch keine Farbe, Sortierung oder Zählung nach Befinden. | Ein Tagebuch ist keine Auswertung; jede Rechnung damit wäre eine Wirkaussage (TEXT-07) nahe MDR-Regel 11 (SEC-LEGAL-02). Die eigene Antwort wieder zeigen ist keine Auswertung: das Wort der neuesten Sitzung einer Übung an ihr („Zuletzt geübt: … · danach ruhiger“ in „Meins“ und auf der Detailseite; Eigentümer 2026-11-25), nie nach Befinden ausgewählt, nie mehrere Antworten zusammen. | manuell: Review bei Diff an Logbuch und Befinden; STYLEGUIDE TEXT-16 |

**Hinweise zu SEC-LEGAL-03:** Lizenzliste in [THIRD_PARTY_LICENSES.md](../THIRD_PARTY_LICENSES.md), Lizenztexte und NOTICE in der APK unter `assets/licenses/`, in der App unter *Über → Lizenzen*, Lizenz je Stimme im Katalog; README, Store-Texte und PRIVACY.md verweisen auf die Liste, ohne Stimmen einzeln aufzuzählen. Stimmen stehen nur in `VoiceCatalog.kt` und THIRD_PARTY_LICENSES.md (manuell abgeglichen); eine Stimme hinzufügen oder entfernen heißt: Katalog, Lizenzliste, Hörprobe. **Deklarierte NC-Ausnahme:** Miro und Dii (CC BY-NC-ND 4.0); Stimmenauswahl und Lizenzliste zeigen „nur nicht kommerziell“ (`VoiceSpec.nonCommercialOnly`, aus der eigenen Lizenz der Stimme, nicht der des Basismodells), ihre Hörproben liegen in der APK, für F-Droid bzw. IzzyOnDroid gilt das Anti-Feature *NonFreeAssets*; bei jeder kommerziellen Nutzung neu prüfen. Basismodelle mit eingeschränkten Trainingsdaten nennt die Kurzlizenz offen. **Lizenz der APK:** Quelltext MIT, die APK als Ganzes GPL-3.0-or-later, weil sie eSpeak NG statisch gelinkt enthält (THIRD_PARTY_LICENSES.md, „GPL und die APK“); so in Store-Texten und im F-Droid-Rezept, die Quellen nennt jedes Release (Checkliste Schritt 7). Warum so: [DECISIONS 2026-10-08 und 2026-10-24](DECISIONS.md).

<a id="automatische-pruefung"></a>
## Automatische Prüfung

Infrastruktur und Engine (`scripts/check.sh`, `check-style` mit Fixtures und `--self-test`, Kommentar- und Marker-Regeln, CI) beschreibt [STYLEGUIDE §13.1](STYLEGUIDE.md#automatische-pruefung); welche `sec-*`-Checks es gibt und welcher Regel sie dienen, zeigt die aus dem Code erzeugte Tabelle in [CHECKS.md](CHECKS.md#checks), ihre Muster stehen in `scripts/check_style.py` und `config/style-fixtures/sec-*`. Für die `sec-*`-Checks gilt Null-Toleranz: keine Baseline (ein Eintrag ist selbst ein Fehler), und die Marker `// dekorativ:` und `// Abweichung <ID>:` heben keinen Treffer auf (`--self-test` prüft das mit einer Gegenprobe). Was ein Check nicht abdeckt, nennt die Prüfspalte der Regel als `manuell:`. Unten stehen nur die Prüfungen außerhalb von `check_style.py`.

```bash
scripts/check.sh                                     # Stil- und sec-*-Checks, ktlint, Tests, Lint
scripts/check-style.sh                               # nur Stil- und sec-*-Checks
scripts/verify-apk.sh <apk>… [--tag vX.Y.Z] [--allow-debug-cert] [--allow-unsigned]
scripts/verify-release-body.sh --tag vX.Y.Z [--body <datei> <apk>…]   # Release-Commit und -Body
scripts/check-github.sh [--repo owner/name]         # Repo-Einstellungen per gh api (nur GET)
```

| Check | Werkzeug | Regel | Logik |
|---|---|---|---|
| `health-claims` (öffentliche Texte) | JUnit `ContentRulesTest` | SEC-LEGAL-01 | Wortliste `config/health-claims.txt` (ohne Groß-/Kleinschreibung, Wortgrenzen) in `README.md`, `fastlane/metadata/**`, `docs/PRIVACY.md`, `docs/release-notes/*.md` → 0, außer Zeilen aus `config/health-claims.allow`; je Zeile ein Datensatz `datei:zeile`, ohne Baseline |
| `health-claims` (Disclaimer) | JUnit `ContentRulesTest` | SEC-LEGAL-02 | `full_description.txt` enthält den Disclaimer-Satz aus SEC-LEGAL-02 wörtlich (fester String) |
| `apk-cert` | verify-apk | SEC-BUILD-01 | `apksigner verify --print-certs`: Signer = `75022def…1890`; unsigniert ist ein Fehler (außer mit `--allow-unsigned` für Prüf-Builds in `check.sh` und im Tag-Nachbau), `CN=Android Debug` ebenso (`--allow-debug-cert` nur für CI-Testbuilds) |
| `apk-permissions` | verify-apk | SEC-PERM-01 | `aapt2 dump permissions` = `config/security/permissions.allow` |
| `apk-exported` | verify-apk | SEC-PLAT-01 | Komponenten mit `exported=true` ⊆ `config/security/exported.allow` |
| `apk-hardening` | verify-apk | SEC-BUILD-03, SEC-NET-01 | kein `debuggable`, `testOnly`, `usesCleartextTraffic=true` (`aapt2 dump xmltree`); kein Signing-Block-ID `0x504b4453`; `lib/*/*.so` ⊆ `native-libs.allow` |
| `apk-16kb` | verify-apk | SEC-DIST-02 | `zipalign -c -P 16 4`; ELF-Programmköpfe: jedes `LOAD`-Alignment ≥ 16384 |
| `apk-provenance` | verify-apk | SEC-BUILD-04 | mit `--tag`: Revision in `version-control-info.textproto` = Tag-Commit; `versionName` = Tag |
| `apk-licenses` | verify-apk | SEC-LEGAL-03 | jede Datei aus `app/src/main/assets/licenses/` liegt unter `assets/licenses/` in der APK |
| `apk-dex-deny` | verify-apk | SEC-PRIV-01 | `classes*.dex`: keine Typen `Lcom/google/android/gms/`, `Lcom/google/firebase/`, `L…/analytics/`, kein `crashlytics` |
| `check-github` | check-github (nur lokal: das CI-Token sieht die Einstellungen nicht) | SEC-REPO-02, SEC-SUP-03 | nur `gh api --method GET`: 2FA am angemeldeten Konto, Private Vulnerability Reporting, Secret Scanning, Push Protection, Dependabot-Alerts; aktive Regeln auf `main` mit `non_fast_forward` und `deletion`, ein aktives Tag-Ruleset für `refs/tags/v*` mit `update` und `deletion`. Je Punkt `ok`/`fehlt`; Exit 1 bei Abweichung, Exit 2 ohne `gh`, ohne Login oder ohne Lesezugriff |
| `release-verify` | CI `.github/workflows/release-verify.yml` (Tag-Push `v*`, Release veröffentlicht, von Hand mit Tag) | SEC-BUILD-04, SEC-BUILD-05, SEC-BUILD-06 | Job `rebuild-compare`: Tag mit JDK 17 ohne Build-Cache unsigniert bauen, `verify-apk.sh --allow-unsigned --tag` auf den Nachbau, SHA-256 in die Job-Zusammenfassung; gibt es das Release schon (APK-Assets gezählt; nur „kein Release“ bzw. 0 APKs ist ein Hinweis, jeder andere Lese- oder Download-Fehler lässt den Job scheitern): Assets `atemkraft-vX.Y.Z*.apk` laden, `verify-apk.sh --tag`, `apksigcopier compare --unsigned` je APK gegen den Nachbau. Dazu `verify-release-body.sh`: vor dem Bau `--tag` (Release-Commit = Tag), nach dem Laden der Assets mit Body und APKs |
| `release-body` | `scripts/verify-release-body.sh` (CI `release-verify`, Checkliste Schritte 3 und 7) | SEC-BUILD-05, SEC-LEGAL-01, SEC-DIST-03, PROZ-05 | Release-Commit = Tag, sonst der Commit „vX.Y.Z: …“: `versionName` = Tag, `versionCode` = Elter-Commit + 1 (der Bump ist ein eigener Commit; der vorige Tag zählt nicht, weil nicht jede Version veröffentlicht wird); `docs/release-notes/vX.Y.Z.md` und `changelogs/<versionCode>.txt` im Commit und nicht leer; Wortliste `config/health-claims.txt` samt `.allow` (wie `ContentRulesTest`) auf Notes, Changelog und Body → 0. Mit `--body`: jede Notes-Zeile im Body, je Asset `atemkraft-vX.Y.Z{,-arm64-v8a,-armeabi-v7a}.apk` eine Zeile `<sha256>  <name>` (mit APK-Dateien gleich dem echten Hash), Fingerprint `75022def…1890` (aus `verify_apk.py`) |

<a id="release-checkliste"></a>
## Release-Checkliste

Die statischen `sec-*`-Checks und `verify-apk` (an den unsignierten Prüf-APKs) laufen in `scripts/check.sh` (Schritt 1); der Workflow `release-verify` baut jeden Tag nach und prüft Release-Commit und Release-Body (`verify-release-body`); `scripts/check-github.sh` prüft die Repo-Einstellungen lokal (Schritt 14).

1. `git status` leer, `main` gepusht, `scripts/check.sh` grün.
2. `scripts/bump-version.sh X.Y.Z` (PROZ-05: Version, Stand-Zeilen, Vorlagen), dann Release-Notes `docs/release-notes/vX.Y.Z.md` und Changelog `fastlane/metadata/android/de-DE/changelogs/<versionCode>.txt` füllen (SEC-LEGAL-01). Die Notes-Datei enthält nur die Änderungen; SHA-256 und Fingerprint kommen in Schritt 7 dazu. Versionsangaben nachziehen, die `bump-version.sh` nicht trifft: der Bereich „gilt für App-Version …“ in `THIRD_PARTY_LICENSES.md` und Markierungen „ab Version X.Y.Z“ in der Datenschutzerklärung. Inhalte nachziehen: `fastlane/metadata/android/de-DE/full_description.txt` (ausführliche Funktionsliste, höchstens 4000 Zeichen), die kurze Funktionsliste im README (je Bereich ein Satz, ohne Versionsmarkierungen; Einzelheiten stehen im Store-Text, Berechtigungen in der Datenschutzerklärung, Toolchain in CONTRIBUTING), Datenschutzerklärung samt Berechtigungstabelle gegen den Code, bei sichtbaren Änderungen die zwei README-Bilder `docs/screenshot-atmen.png` und `docs/screenshot-sitzung.png` (aus den Roborazzi-Bildern `kompakt360/fs100` von `recordRoborazziDebug`: `01_atmen` oben 720 × 1560 px zugeschnitten und auf 432 × 936 px verkleinert, `09_session_einatmen` ganz auf 432 px Breite; beide auf 256 Farben reduziert). Ebenso die Store-Bilder unter `fastlane/metadata/android/*/images/phoneScreenshots/` mit `scripts/build.sh testDebugUnitTest --tests '*StoreScreenshotTest' -PstoreScreenshots` (siehe [STORE.md](STORE.md)).
3. Release-Commit `vX.Y.Z: …` und annotierter Tag `git tag -a vX.Y.Z` gepusht; vorher `scripts/verify-release-body.sh --tag vX.Y.Z` grün (Version, Notes, Changelog, Heilversprechen).
4. Im frischen Klon des Tags mit JDK 17 bauen: `git clone --branch vX.Y.Z . ../atemkraft-rel` (kein `git worktree`, SEC-BUILD-04), dort mit `ATEMKRAFT_KEYSTORE_PROPERTIES=<pfad>` (`storeFile` absolut oder relativ zur Properties-Datei) `scripts/build.sh clean assembleRelease` (drei APKs: `app-universal-release.apk`, `app-arm64-v8a-release.apk`, `app-armeabi-v7a-release.apk`) und für Play getrennt `scripts/build.sh bundleRelease`; Signatur-Geheimnisse nach SEC-BUILD-02. Fehlt der Key, entstehen nur unsignierte APKs (Warnung), die Schritt 5 abfängt.
5. `scripts/verify-apk.sh app/build/outputs/apk/release/*-release.apk --tag vX.Y.Z` grün (alle drei APKs). Es prüft unter anderem, dass `apksigner verify --print-certs` `75022def…1890` zeigt, und **bricht bei unsignierter APK oder `CN=Android Debug` ab**. Von Hand: `$ANDROID_HOME/build-tools/<version>/apksigner verify --print-certs <apk>` muss `Signer #1 certificate DN: CN=grenzenloseSchublade, O=Atemkraft` und `Signer #1 certificate SHA-256 digest: 75022defe65aa24e223f3e79880f09f423456757002ff0b33ba2ae29b9f41890` zeigen.
6. Auf einem Gerät als Update über die Vorversion installieren: kein Signaturkonflikt, Logbuch bleibt, kurzer Test von Atem-Session, Meditation und Stimme. Die neuronale Stimme einmal in der Release-APK anhören: Der Release-Build in `check.sh` prüft R8 und Shrinking nur beim Bauen, einen JNI-Bruch zur Laufzeit findet erst das Gerät.
7. APKs benennen (SEC-BUILD-05): `app-universal-release.apk` → `atemkraft-vX.Y.Z.apk`, `app-arm64-v8a-release.apk` → `atemkraft-vX.Y.Z-arm64-v8a.apk`, `app-armeabi-v7a-release.apk` → `atemkraft-vX.Y.Z-armeabi-v7a.apk`. Release-Body als eigene Datei außerhalb des Repo-Baums = Notes-Datei + Block mit SHA-256 je APK (`sha256sum atemkraft-vX.Y.Z*.apk`, Zeile „SHA-256 der APK:“ wie bei v1.5.1, dazu ein Satz: Die Universal-APK passt auf jedes Gerät, die beiden anderen sind kleiner und nur für 64- bzw. 32-Bit-ARM) und Verweis auf den Fingerprint ([Echtheit einer APK prüfen](#echtheit-einer-apk-prüfen)), dazu ein Satz zu Quellcode und Lizenzen neben der APK (GPL-3.0 § 6): Quellcode dieses Releases ist der Tag `vX.Y.Z`, der Quellstand der Native-Bibliotheken steht in [THIRD_PARTY_LICENSES.md](../THIRD_PARTY_LICENSES.md#quellcode). Dann `scripts/verify-release-body.sh --tag vX.Y.Z --body <datei> atemkraft-vX.Y.Z*.apk` grün.
8. `gh release create vX.Y.Z atemkraft-vX.Y.Z.apk atemkraft-vX.Y.Z-arm64-v8a.apk atemkraft-vX.Y.Z-armeabi-v7a.apk --title … --notes-file <datei>`. Ein Asset wird nie ersetzt (SEC-BUILD-05).
9. CI `release-verify` grün (startet beim Veröffentlichen des Releases; prüft den Body und vergleicht den Nachbau mit jedem Asset). Sonst manuell: Assets mit `gh release download vX.Y.Z` laden, `sha256sum` mit dem Release-Body vergleichen, `scripts/verify-apk.sh --tag vX.Y.Z` darauf.
10. Play (sobald aktiv): `scripts/build.sh bundleRelease`, 16-KB-Alignment per `bundletool dump config` prüfen, mit Upload-Key hochladen; Formulare gegen SEC-DIST-03 prüfen.
11. F-Droid (sobald aktiv): `rebuild-compare` grün oder lokal `apksigcopier compare --unsigned atemkraft-vX.Y.Z.apk app-universal-release-unsigned.apk` gegen einen Rebuild im sauberen Klon; Rezept (`Binaries:`, `output:`, `AllowedAPKSigningKeys:`, Anti-Features) aktuell.
12. Klon `../atemkraft-rel` entfernen, lokale APK/AAB löschen.
13. Bei neuem sherpa-onnx-Release: Version in `gradle/libs.versions.toml`, beide Prüfsummen in `gradle/verification-metadata.xml` (AAR vorher mit dem GitHub-Release-Asset vergleichen) und den Herkunftsnachweis im selben Commit aktualisieren; mit `readelf -dW` und `strings` erneut prüfen, dass die JNI-Lib nur `libonnxruntime.so` braucht und welche Klassen sie per JNI anspricht (`app/proguard-rules.pro`).
14. Monatlich: Dependabot-PRs und -Alerts sichten, native Komponenten gegen GHSA/OSV abgleichen, `scripts/check-github.sh` grün (meldet es `fehlt`, die Einstellung von Hand setzen).
15. Jährlich: Release- und Upload-Keystore testweise aus dem Backup wiederherstellen.
