# Google Play: Formular „Datensicherheit“ (Data safety)

Stand 2026-12-06, geprüft gegen den Quellcode von 3.0 (Branch `build/v3-atemraum`, noch nicht veröffentlicht). Antworten je
Frage mit Beleg aus dem Code, damit das Formular wahr ist (SEC-DIST-03, SEC-PRIV-05) und bei jedem Release gegen den Code
geprüft werden kann ([Release-Checkliste](../SECURITY.md#release-checkliste), Schritt 10). Grundlage ist die Play-Hilfe
„Provide information for Google Play's Data safety section“
([10787469](https://support.google.com/googleplay/android-developer/answer/10787469), gelesen am 2026-12-06). Play-Regeln
ändern sich: vor dem Ausfüllen die Seite noch einmal lesen. Keine Rechtsberatung.

**Begriffe der Play-Hilfe:** „Collect“ heißt, Daten aus der App vom Gerät zu übertragen („transmitting data from your app off
a user’s device“). Daten, die nur auf dem Gerät verarbeitet werden, zählen nicht. „Share“ heißt Weitergabe an Dritte; davon
ausgenommen ist eine Übertragung „based on a specific user-initiated action“, die der Nutzer erwartet.

## Antworten

| Frage im Formular | Antwort | Beleg |
|---|---|---|
| Erhebt oder teilt deine App eine der erforderlichen Arten von Nutzerdaten? | **Nein** | Kein Konto, kein eigener Server, keine Analyse, keine Werbung, keine Absturzberichte, keine Play-Dienste: `sec-deny-deps` (Build-Dateien) und `apk-dex-deny` (Typnamen im Dex der fertigen APK und, weil R8 die meisten Paketnamen entfernt, die Originalnamen aller ihrer Klassen aus dem R8-Mapping, also auch transitive; SEC-PRIV-01) lassen kein solches SDK zu, Befund 2026-12-06 in [lieferkette-3.0.md](lieferkette-3.0.md). Einzige Netzverbindung ist der Stimm-Download (`sec-net-client`, `sec-net-endpoints`, SEC-PRIV-02; Code: `core/playback/…/cue/tts/VoiceModelManager.kt`). |
| Werden alle erhobenen Nutzerdaten bei der Übertragung verschlüsselt? | entfällt (keine Daten erhoben); die eine Verbindung ist HTTPS | `network_security_config.xml` verbietet Klartext (`sec-tls`, `sec-tls-config`, SEC-NET-01). |
| Können Nutzer das Löschen ihrer Daten beantragen? | entfällt (keine Daten erhoben) | Logbuch, Muster und Einstellungen liegen nur auf dem Gerät und lassen sich in der App löschen (SEC-PRIV-04); Deinstallieren löscht alles, weil kein Cloud-Backup läuft (`allowBackup="false"`, `data_extraction_rules.xml`, `sec-backup`, SEC-STORE-02). |
| Daten, die nur auf dem Gerät bleiben | nicht angeben | Logbuch mit Befinden, eigene Muster, „Tut mir gut“, Einstellungen, Zwischenstand einer Sitzung, lokale Erinnerung ([SECURITY.md](../SECURITY.md#prinzipien), Daten-Inventar). Die Sicherungsdatei schreibt der Nutzer selbst über die Dateiauswahl von Android (Storage Access Framework); wohin sie geht, wählt er („upload … to their own external drive or cloud storage“ zählt laut Hilfe nicht als Erheben durch die App). |
| Audio-Modus während einer Übung (Telefonat erkannt) | nicht angeben | Gelesen wird nur „wird gerade telefoniert, ja oder nein“ (`CallWatcher`, `AudioManager.mode`), ohne Berechtigung, ohne Nummern; nichts wird gespeichert oder gesendet (E3, PRIVACY „Benachrichtigung“). |
| Werbe-ID | Nein | keine Werbe-ID, keine Gerätekennungen (`sec-device-leaks`, SEC-PRIV-03); `permissions.allow` enthält kein `AD_ID`. |

## Die IP-Adresse beim Stimm-Download

**Was passiert:** Tippt jemand bei einer Stimme auf „Laden“, ruft die App ein Archiv bei GitHub ab
(`github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/…`, weitergeleitet zu `release-assets.githubusercontent.com`).
Wie bei jeder Verbindung sieht GitHub dabei die IP-Adresse, die Uhrzeit, die Datei und den User-Agent `Atemkraft/<Version>`.
Die App schickt keine Kennung und keine Daten aus der App; der Anbieter von Atemkraft erhält nichts davon.

**Einordnung:** Die Play-Hilfe nennt die IP-Adresse nur unter „Approximate location“ – anzugeben, wo eine App den Standort
aus ihr ableitet („where developers use IP addresses as a means to determine location“) –, und sonst „based on their
particular usage“. Atemkraft nutzt die IP-Adresse gar nicht: Sie entsteht nur, weil eine Netzverbindung zu GitHub aufgebaut
wird, auf ausdrücklichen Tipp des Nutzers, und landet bei GitHub, nicht bei uns. Deshalb **„Nein“** im Formular, und offen
gesagt an zwei Stellen: in der Datenschutzerklärung ([PRIVACY.md](../PRIVACY.md), Abschnitt zum Stimm-Download) und in der
Store-Beschreibung („GitHub sieht dabei u. a. deine IP-Adresse“, [store-3.0-entwurf.md](../konzept/store-3.0-entwurf.md)).

**Restunsicherheit:** Nach dem Wortlaut „transmitting data … off a user’s device“ könnte man jede Verbindung als Erheben
lesen. Fragt Play nach, ist die vorsichtige Alternative „Standort → ungefährer Standort: erhoben, nicht geteilt, optional,
Zweck App-Funktion“ – das würde aber eine Nutzung behaupten, die es nicht gibt. Erst wählen, wenn Play nachfragt; dann hier
und in PRIVACY nachtragen.

## Was ein Release ändern würde

Jede neue Verbindung, Berechtigung oder jedes neue gespeicherte Feld ändert SECURITY.md und PRIVACY.md im selben Commit
(SEC-PRIV-02, SEC-PERM-01, SEC-PRIV-04) – und dann auch diese Seite. Vor jedem Play-Upload: Tabelle gegen
`config/security/permissions.allow`, die Netz-Checks und das Daten-Inventar halten.
