# Lieferkette 3.0: Tracker, Manifest, bekannte Schwachstellen

Stand 2026-12-06, Branch `build/v3-atemraum` (nicht veröffentlicht). Ohne Scanner aus dem Netz geprüft: Abhängigkeitsbaum über
`scripts/build.sh :app:dependencies --configuration releaseRuntimeClasspath --offline`, Typnamen der Debug-APK mit `dexdump` aus
den Build-Tools, gemergtes Release-Manifest, ELF-Notizen der nativen Bibliotheken mit `readelf`. Schwachstellen nach unserem
Wissen und nach den Listen auf osv.dev (gelesen am 2026-12-06). Das ist der monatliche Abgleich aus SEC-SUP-03 für Dezember 2026,
kein Ersatz für Dependabot-Alerts. Regeln: [SECURITY.md](../SECURITY.md#lieferkette).

## Ergebnis

- **Tracker:** keiner. Unter 25 398 Klassen der unverkleinerten Debug-APK (einmal von Hand) und unter den Originalnamen der
  Release-APK im R8-Mapping (5 429 nach den Korrekturen vom 2026-12-06) ist kein Paket eines bekannten Tracker-, Werbe-, Analyse- oder Absturz-SDKs (Liste wie `DEX_TRACKERS`
  in `scripts/verify_apk.py`, angelehnt an die Code-Signaturen von Exodus Privacy). Neu: `apk-dex-deny` kennt diese Liste und
  prüft sie bei jedem `check.sh` und im Nachbau von `release-verify` an den Originalnamen aus dem Mapping (`--mapping`), denn in
  der verkleinerten Release-APK tragen nur rund 50 von 4 468 Klassen noch einen Paketnamen. Bisher kannte der Check nur
  Play-Dienste, Firebase, Crashlytics und `…/analytics/` und sah nur die Typnamen im Dex.
- **Manifest:** wie erlaubt, siehe unten.
- **Schwachstellen:** In keiner Bibliothek der App ist eine bekannte Schwachstelle offen, die die App erreicht. Unklar bleibt nur der
  Stand von eSpeak NG in sherpa-onnx (Frage L1).

## Abhängigkeiten zur Laufzeit

143 aufgelöste Koordinaten im `releaseRuntimeClasspath`, fast alle `androidx.*` und `org.jetbrains.*`. Direkt eingebunden
(`gradle/libs.versions.toml`):

| Bibliothek | Version | Bekannte Schwachstellen (Stand 2026-12-06) |
|---|---|---|
| Kotlin stdlib | 2.4.21 | CVE-2020-29582 (`createTempDir`) behoben in 1.4.21 – nicht betroffen |
| kotlinx-coroutines | 1.9.0 (Laufzeit) | keine bekannt |
| kotlinx-serialization-json | 1.13.0 | keine bekannt |
| AndroidX core-ktx, activity-compose, lifecycle, navigation-compose | 1.19.1, 1.13.0, 2.11.0, 2.10.2 | keine bekannt |
| Compose BOM | 2026.09.00 (ui 1.12.1, material3 1.4.0) | keine bekannt |
| Room, SQLite | 2.8.5, 2.6.2 (SQLite selbst ist die des Geräts) | keine bekannt |
| DataStore Preferences | 1.3.0, mit eingebettetem Protobuf (`datastore-preferences-external-protobuf`) | Protobuf-Java hatte CVE-2024-7254 (tief geschachtelte Gruppen); DataStore liest nur seine eigene Datei im App-Ordner, kein fremder Input |
| okio (über DataStore) | 3.17.0 | CVE-2023-3635 (`GzipSource`) behoben in 3.4.0 – nicht betroffen |
| Apache Commons Compress | 1.28.0 | CVE-2024-25710 und CVE-2024-26308 behoben in 1.26.0 – nicht betroffen |
| ↳ commons-io, commons-codec, commons-lang3 | 2.20.0, 1.19.0, 3.18.0 | commons-io CVE-2024-47554 behoben in 2.14.0; commons-lang3 CVE-2025-48924 behoben in 3.18.0 – nicht betroffen |
| ↳ guava `listenablefuture` | 1.0 | nur die Schnittstelle `ListenableFuture`, ohne Guava selbst |
| sherpa-onnx (AAR von JitPack, gepinnt) | v1.13.6 | CVE-2026-108954 (niedrig, 2,1) betrifft den Decoder der Spracherkennung (Offline Transducer); die App nutzt nur die Sprachausgabe |
| ↳ ONNX Runtime (`libonnxruntime.so`) | 1.27.1 (Versionstext in der Bibliothek) | osv.dev listet für 1.27 nichts. Die openSUSE-Meldungen zu `onnxruntime` gelten CVE-2026-44512 (ONNX `version_converter`, Python) und CVE-2026-0994 (Protobuf für Python) – beides nicht in der Android-Laufzeit |
| ↳ eSpeak NG (in `libsherpa-onnx-jni.so`) | Fork von sherpa-onnx, Version nicht erkennbar | CVE-2023-49990 bis -49994 (Pufferüberläufe bei präpariertem Text, upstream Ende 2023 behoben), OSS-Fuzz OSV-2024-1203 und OSV-2025-169. Erreichbar nur über Text, den die App spricht: feste Ansagen, Phasenwörter und „Wo bin ich?“ mit dem Namen der Übung (bei eigenen Mustern der selbst gewählte Name), nie Text von außen. Frage L1 |

Die Stimmen selbst sind Daten (ONNX-Modell und eSpeak-Daten), geladen nur auf Tippen und gegen eine fest hinterlegte SHA-256
geprüft (SEC-NET-03).

## Manifest (gemergtes Release-Manifest)

- **Berechtigungen:** genau die Menge aus `config/security/permissions.allow` (INTERNET, VIBRATE, WAKE_LOCK, FOREGROUND_SERVICE,
  FOREGROUND_SERVICE_MEDIA_PLAYBACK, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED und die von androidx.core erzeugte
  signature-Berechtigung `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`). Keine Standort-, Kontakt-, Mikrofon-, Telefon- oder
  Alarm-Berechtigung, kein `AD_ID`.
- **Exportiert:** nur `MainActivity` (Launcher) und `androidx.profileinstaller.ProfileInstallReceiver` (nur mit der
  System-Berechtigung `DUMP`), wie `config/security/exported.allow`. `PlaybackService`, `ReminderJobService` (nur mit
  `BIND_JOB_SERVICE`), der Startup-Provider und der Room-Dienst sind nicht exportiert.
- **Sicherung:** `allowBackup="false"`, `fullBackupContent` und `dataExtractionRules` schließen jede Domäne aus der Cloud aus
  (SEC-STORE-02).
- **Netz:** `network_security_config.xml` verbietet Klartext auch auf Android 8; einzige Verbindung ist der Stimm-Download über
  HTTPS (SEC-NET-01, -02).

Automatisch geprüft bei jedem `scripts/check.sh` (Release-Prüfbuild) und jedem Release: `apk-permissions`, `apk-exported`,
`apk-dex-deny`, `apk-16kb`, `sec-tls`, `sec-backup`.

## Nebenbefund: Klassen-Stubs von D8

Die Debug-APK enthält leere Klassen wie `android.adservices.adid.AdIdManager` oder `android.health.*`. Das sind keine
Bibliotheken: D8 legt für Plattform-Klassen, die neuer sind als `minSdk 26`, leere Platzhalter an, damit ältere Geräte den Code
prüfen können. Sie haben keine Methoden und gehören nicht zu einem SDK.

## Native Bibliotheken und Android 8

| Bibliothek | gebaut für API | Symbole, die Android 8.0 (API 26) nicht hat |
|---|---|---|
| `libonnxruntime.so` | 27 (NDK r27d) | keine (nur schwache `__gcov_*`; NNAPI lädt sie erst zur Laufzeit und nur, wenn gewählt) |
| `libsherpa-onnx-jni.so` | 21 | keine (`OrtGetApiBase` kommt aus `libonnxruntime.so`) |
| `libandroidx.graphics.path.so`, `libdatastore_shared_counter.so` | 21, 24 | keine |

Geprüft für arm64-v8a und armeabi-v7a gegen die API-26-Stubs des NDK 28. Ob die Stimme auf Android 8.0 wirklich lädt, zeigt nur
ein Gerät oder Emulator (E19, Backlog).

## Frage L1

Welchen Stand hat das eSpeak NG in sherpa-onnx v1.13.6? Empfehlung: beim nächsten Update von sherpa-onnx im Fork
(`k2-fsa/espeak-ng` bzw. die in sherpa-onnx gepinnte Quelle) nachsehen, ob die Korrekturen von Ende 2023 enthalten sind. Bis
dahin bleibt das Risiko klein, weil die Stimme nur Texte der App und selbst gewählte Musternamen spricht, nichts von außen.
