# Atemkraft – Backlog

Offene Arbeit zu den Regeln aus [STYLEGUIDE.md](STYLEGUIDE.md), [SECURITY.md](SECURITY.md) und [PROCESS.md](PROCESS.md). Die IDs `S-n` und `A-n` nennen die Baseline (`config/style-baseline.txt`, STYLEGUIDE §13.2) und `// TODO(S-n)` im Code (CODE-06). Regelzellen der S-Zeilen prüft `rule-length` wie im Styleguide (≤ 400 Zeichen).

Nur Offenes; Erledigtes steht in [DECISIONS.md](DECISIONS.md). Sicherheitsbefunde werden nicht öffentlich geführt ([SECURITY.md](SECURITY.md#melden)). Reihenfolge = Priorität. Aufwand **S** < 1 h · **M** ≤ 1 Tag · **L** > 1 Tag. IDs werden nie neu vergeben; die nächste freie ist S-83 bzw. A-28.

### Fragen an den Eigentümer

Stand 2026-12-06. Die Entscheidungen E1–E27 des Plans 3.0 sind nach Empfehlung entschieden (Eigentümer 2026-12-06, [DECISIONS.md](DECISIONS.md) 2026-12-05 und 2026-12-06). Damit sind auch die Sammelfragen EF-1 bis EF-63 vom 2026-12-04 beantwortet und fallen hier heraus; ihre Nummern bleiben als Verweis gültig (nächste freie EF-64, nicht mehr vergeben):

- **wie gebaut bestätigt (E26):** EF-3 bis EF-5, EF-7 bis EF-9, EF-11, EF-13, EF-14, EF-16, EF-19, EF-20, EF-23, EF-25, EF-27 bis EF-30, EF-32, EF-33, EF-35 bis EF-45, EF-50, EF-53, EF-55, EF-58 bis EF-60, EF-62, EF-63;
- **überholt:** EF-6, EF-22; **später:** EF-21, EF-24, EF-56, EF-34 (erst entscheiden, dann bauen: S-64); **nicht bauen:** EF-31;
- **mit einer E-Entscheidung erledigt:** EF-10, EF-12 (E7), EF-17, EF-57 (E6), EF-18 (E9), EF-46, EF-54 (E17), EF-47 (E16), EF-48, EF-61 (E18), EF-52 (E8);
- **als Handlung bei dir, Liste unten:** EF-1, EF-2, EF-26 (E1), EF-15 (E23), EF-49 (E19), EF-51 (E15).

Offen sind nur noch diese Fragen. Gebaut ist überall die Empfehlung; ohne Antwort bleibt es so.

| Nr. | Frage | Empfehlung, gebaut ist | Quelle |
|---|---|---|---|
| 1 | Tragen die Vorgaben der Atemfigur am S24 (Glut-Welle, Ziel-Schein, Licht vor der Umkehr, Phasenwort hell)? | Vorgaben lassen; danach wird der Prüfstand gelöscht (nur Debug-Build). | E1, EF-1, EF-2, EF-26 |
| 2 | Vibration ab Werk: Welle oder Impuls? | Nach dem Blindtest N3: Welle nur, wenn sie blind trägt; sonst Impuls wie gebaut. | E2 |
| 3 | Pause per Tipp auf die ganze Bühne – gab es am Gerät einen Fehlgriff (A4)? | Ganze Bühne lassen; bei einem Fehlgriff nur die gezeichnete Figur. | E7, EF-10 |
| 4 | Welches Zeichen bekommt „In die Stille“? Der Pfeil auf einer Linie wirkt wie „Herunterladen“. | Ein Zeichen wählen; bis dahin wie gebaut. | E7 (Plan 3.0, S-r) |
| 5 | Wie heißt die Lasche „Unter der Form“? | Nach dem Nutzertest festlegen. | E5 (Plan 3.0, S-w) |
| 6 | Passen „Seite“ (statt „Tafel“), „Gleitend“ (Vibrationsart), „Seufzer-Atmung“ und „Doppel-Seufzer“? Anleitungen als ganze Sätze? | Bis zum Nutzertest wie gebaut, dort prüfen. | E6, S-71 |
| 7 | Kontakt: Welche eigene E-Mail-Adresse nur für die App steht in Store, PRIVACY und „Über“? Braucht es ein Impressum? | Einen Alias nur für die App anlegen; die Impressumspflicht einmal klären lassen. Bis dahin bleibt GitHub der Kontakt, PRIVACY und „Über“ nennen keinen Namen und keine Adresse. | E20, [STORE.md](STORE.md) Entscheidung 5 |
| 8 | Sollen die Stimmen Kerstin und Thorsten vorsorglich „nur nicht kommerziell“ heißen (Basismodell mit CC-BY-NC-SA-Trainingsdaten bzw. Forschungslizenz)? | Ja, vorsorglich: ehrlich und ohne Nachteil für Nutzer; nicht gebaut. | [STORE.md](STORE.md) Entscheidung 4 |
| 9 | Wakelock in der offenen Stille: freigeben, solange nichts Hörbares aussteht? Er zählt bei Android vitals ab 2 h am Tag. | Nein, so lassen, bis die Android vitals echte Zahlen zeigen; das Risiko ist klein. | E23, [store/play-pruefung.md](store/play-pruefung.md) Frage W |
| 10 | Welchen Stand hat das eSpeak NG in sherpa-onnx v1.13.6 (Pufferüberläufe von 2023)? | Beim nächsten Update von sherpa-onnx im Fork nachsehen; die Stimme spricht nur Texte der App und eigene Musternamen. | SEC-SUP-03, [store/lieferkette-3.0.md](store/lieferkette-3.0.md) Frage L1 |
| 12 | **KRITISCH, nur du am Gerät:** Halten-Bewegung (Paket H, 2026-12-09). Wirkt „Ausholen + Lehnen“ im Prüfstand wie eine Fortsetzung des vorigen Atemzugs? Gebaut ist das Ausholen nur als Licht (der Schein sammelt sich, keine Bewegung zurück). Ist „nur Lehnen“ klar als Beginn erkennbar, auch bei Glutkugel und Kiesel? Seit der Prüfung 2026-12-09 neigt sich jede Figur sichtbar (Welle 3 % ≈ 4 dp, Kugel 6 % ≈ 3,3 dp, Kiesel 15 % ≈ 2,7 dp; vorher 3 % für alle, Kugel 1,7 dp, Kiesel 0,7 dp). | „nur Lehnen“ lassen; „Ausholen + Lehnen“ nur, wenn es am S24 nicht als Fortsetzung liest; Neigung je Figur fein nach deinem Blick. | [Abnahme A18](recherche/2026-12-sitzung-abnahme.md), DECISIONS 2026-12-09 |
| 13 | Einführung „Erst zeigen“ (Paket E, 2026-12-09): Reicht ein vorgemachter Atemzug, und stimmt das Tempo (halb bei Seufzer, Wim Hof, Feueratmung; anderthalbfach bei Viloma; Wechselatmung im Takt)? Soll Dirgha (drei Stufen ein) auch eine bekommen? Stört, dass sie nach einem Lauf unter 1 min wiederkommt (kein Logbuch-Eintrag)? | Wie gebaut lassen; Tempo und Liste nach deinem Blick am S24. | [Abnahme A19](recherche/2026-12-sitzung-abnahme.md), DECISIONS 2026-12-09 |
| 14 | Blatt: Ein Wischer, der knapp über der Oberkante eines offenen Blatts im abgedunkelten Rand beginnt (30 dp darüber, 90 dp nach unten), schließt es – M3 zählt ihn als Tipp auf den Rand (Prüfung 2026-12-09, schon vor Paket M so). Soll das bleiben? | Erst am S24 mit `adb logcat -s AtemSheet` schauen, ob es im Alltag vorkommt (`schließt: Tipp daneben oder Zurück` ohne Zurück); nur dann den Rand so umbauen, dass nur ein ruhiger Tipp schließt (eigener Rand statt des M3-Scrims). | E1, Paket M, [STYLEGUIDE §4.5](STYLEGUIDE.md#anat-sheet) |
| 15 | Die Atemfigur im Raum leuchtet beim Antippen wie jeder Knopf (Antipp-Licht, weicher Kreis); A11Y-07 sagte aus 2.x noch „keine Ripple“ und ist danach angepasst (Prüfung 2026-12-09). Passt das, oder soll die Figur ohne Licht bleiben? | So lassen: „überall gleich“ (Eigentümer 2026-12-09); die Figur ist ein Knopf (Beginnen). | A11Y-07, Paket T |
| 11 | Soll das Logbuch bei eingebauten Übungen den heutigen Namen zeigen (etwa „Seufzer-Atmung“ statt des Namens beim Üben)? Das hat der Agent entschieden, nicht die Empfehlung. | Ja, so lassen: Die gespeicherten Einträge bleiben unverändert, nur die Anzeige folgt dem heutigen Namen (`LogLine.name`); zurück ist eine Zeile in `MeinsContent.kt`. | Plan 3.0, Fragen aus der Umsetzung |

**Nur du (Handlungen, keine Fragen):** heute `git bundle --all` auf ein externes Medium (E24); Geräteabnahme am S24 und A54 mit der Liste aus der Umsetzung (Nachklang, Countdown, Box auf 20 s, Impulse blind, Telefonat, Mehr › Stille, Legende und „Über“ bei Schrift 2,0, Gesten-Sätze, `show_streak` weg, „Bitte nicht stören“, Upgrade 2.11 → 3.0, Sperre, Doze, Kopfhörer, Prozess-Tod, Bluetooth); R-PERF am S24 und A54, Takt über 30 min am Gerät (virtuell mit spät weckender Uhr geprüft im `SessionEngineTest`), TalkBack (S-44); Android 8 im Emulator, das Image lädst du (E19, S-56; statisch geprüft 2026-12-06: Lint `NewApi` als Fehler, native Bibliotheken ohne Symbole über API 26, [store/lieferkette-3.0.md](store/lieferkette-3.0.md)); Nutzertest mit 3–5 Personen (E15, S-60); Rulesets vor dem ersten Push (E25, S-43); Play-Konto und geschlossener Test ([STORE.md](STORE.md)); Freigabe von Push, Tag und Release 3.0.0 (PROZ-04).

### Qualität (Maßnahmen aus den Qualitätsberichten [2026-10-30](recherche/2026-10-30-iso25010.md) und [3.0, 2026-12-02](recherche/2026-12-02-iso25010-v3.md), [ISO-Zuordnung](PROCESS.md#iso25010); Abnahme 3.0: [Checkliste](recherche/2026-12-02-abnahme-v3.md))

| ID | Regel | Befund und Maßnahme | Aufwand |
|---|---|---|---|
| S-43 | SEC-REPO-02 | **Nur der Eigentümer:** Rulesets anlegen – `main` ohne Force-Push und Löschen, Tags `refs/tags/v*` ohne Update und Löschen; danach `scripts/check-github.sh` grün (heute 4× „fehlt“). | S |
| S-44 | A11Y-01 … -07, FARBE-05 | **Nur der Eigentümer (Gerät):** R-A11Y am A54 (TalkBack, Switch Access, D-Pad, Accessibility Scanner, Kontrast) mit Protokoll `docs/recherche/<datum>-a11y.md` (Screen × Prüfpunkt × ok/Befund); die Release-Checkliste verweist darauf. | M |
| S-67 | SEC-PRIV-05, R-STORE | Öffentliche Texte beim Release-Commit 3.0 übernehmen: Store-Texte aus [store-3.0-entwurf.md](konzept/store-3.0-entwurf.md) (release-fertig seit 2026-12-06, E17) nach `fastlane/metadata/android/`, README-Abschnitt, Release-Notes aus [release-notes-3.0-entwurf.md](konzept/release-notes-3.0-entwurf.md); Store-Bilder und README-Bilder nach der Wahl am Gerät (Frage 1) neu erzeugen. | S |
| S-49 | PERF-01 | Rest der Referenzmessung (R-PERF): `meminfo` ohne installierte Stimme (Anteil des Sprachmodells), `gfxinfo` in der laufenden Sitzung, Editor über Blatt „Muster des Tages“ und über „Meins“ → „+“ nach `closeThen`, Vorladen und Baseline-Profil (2026-10-30) nachmessen ([spec/muster-editor.md](spec/muster-editor.md), „Öffnen ohne Ruckeln“). | S |
| S-51 | MUSTER-06, TEXT-08 | Abschnitt „Gesundheitliche Sicherheit“: Gefahr (Ohnmacht, Wasser, Hypokapnie, Pressen, Schwangerschaft) → Maßnahme → Prüfung. Die Herleitung der Intensitäts-Schwellen steht seit 2026-12-06 in DECISIONS (E4). | M |
| S-52 | SEC-BUILD-04 | SSH-Signatur mindestens für Release-Tags; `git tag -v` in `verify-release-body`. | S |
| S-53 | SEC-SUP-02 | Dependency Verification auf Gradle-Plugins ausweiten, langfristig auf alle Gruppen. | M |
| S-54 | LAYOUT-03, -05 | Querformat bei Schrift 2,0: Mindesthöhe des Inhalts (z. B. ≥ 120 dp, Detailseite heute 94 dp) im `ScreenshotTest` prüfen; Kopf und Leiste mitscrollen lassen oder einklappen. | M |
| S-55 | CODE-02 | Lange Composables aufteilen (seit 3.0: `AtemraumApp` 421 Zeilen nach Bereichen, `TafelScreen`, `EditorScreen`, `DailySheet`; die Ziele von 2.11 sind gelöscht), dazu Check `composable-length` (> 120 Zeilen) mit Baseline. | M |
| S-56 | – (Kompatibilität) | minSdk 26 absichern, Rest: Die kritischen Wege laufen seit P5-7 in Robolectric auf API 28 und 35. Offen: API 26 in Robolectric (Q3: Download außerhalb der Gradle-Prüfsummen) und ein Smoke-Test im Emulator mit Android 8 ([Abnahme 3.0](recherche/2026-12-02-abnahme-v3.md), Abschnitt 7) – oder minSdk bewusst anheben. | S |
| S-57 | PROZ-04, SEC-BUILD-04 | **Push und Tag nur nach Bestätigung:** Tag v2.10.0 mit grünem `release-verify`, F-Droid-Probebau im fdroidserver-Container. | S/M |
| S-58 | LAYOUT-03, -05 | Splitscreen (320 × 640) und Tablet bei Schrift 2,0 in die `TestMatrix` (nur Gates); R-VISUAL bekommt einen Splitscreen-Schritt. | S |
| S-60 | – (Interaktion) | Laut-Denken-Test mit 3–5 Personen: erste Übung, eigenes Muster, Logbuch finden. | M |
| S-64 | MUSTER-14 | **Nur der Eigentümer (Gerät):** Nachfrage „Muster speichern?“ nach Shortcut oder Erinnerung (`EditorDrafts`, F-01): Wegtippen und Zurück öffnen den Entwurf heute wieder im Editor über dem Ziel. Ist ein „Später“ besser (Entwurf behalten, Dialog zu, Ziel bleibt)? Dafür fehlt ein Weg zurück zum Entwurf und ein dritter Knopf im Dialog – erst entscheiden, dann bauen. | S |
| S-69 | – (Eigentümer) | **Nur der Eigentümer:** UX-Prüfung 2026-12-02, konservativ gebaut – Sinne-Schalter merken sich Verschiedenes (Welle und Stimme bleiben, Ton nur für diese Übung; ein verblassender Satz zeigt es): alle „bleibt“ oder alle „nur diese Übung“? | S |
| S-70 | N2, NF1 | **Nur der Eigentümer:** „Mehr“ als echtes Ziel im Stapel braucht ein Blatt-Ziel der Navigation aus einer neuen Bibliothek – nicht gebaut. („Ganze Tafel ›“ legt die Tafel seit 2026-12-04 obenauf, Vorgabe nach Empfehlung; am Gerät bestätigen, DECISIONS 2026-12-04.) | S |
| S-71 | TEXT-02 | **Nur der Eigentümer (Nutzertest):** Übungsnamen deutsch vorn, „Seite“ statt „Tafel“ und „Gleitend“ sind seit E6 gebaut (2026-12-06). Offen bleiben Form/Atemfigur/Atemform (Entscheidung 2026-12-01), „noch ein“/„nachatmen“, Tonfall „Wirklich beenden?“, „Gute Nacht.“ und Telegrammstil in Anleitungen (→, ×): im Nutzertest prüfen. | M |
| S-72 | TYPO-01, F4 | **Nur der Eigentümer:** Pillen immer fett (F4) übertönen den Inhalt; Vorschlag der UX-Prüfung: ungewählt Regular in `Text2`, gewählt `Text` (Breite springt nicht, wenn das Gewicht gleich bleibt). Nicht geändert. | S |
| S-74 | A11Y-07 | Fokus-Rückgabe mit TalkBack: Ziele ohne `.focusable()` (Klick-Elemente im Ablauf, Assistance) scheitern vermutlich still; erst nach dem Gerätetest (Abnahme 11.1) nachrüsten. | S |
| S-75 | SEITE-02, Befund 15 | „Alle Übungen“ auf 360 × 640 bei Schrift 1,0: nur zwei Übungen im ersten Bild (die Sätze der Liste nach Familie brauchen den Platz; auf 360 × 800 drei, `v3FilterBlatt`). Sätze erst ab der zweiten Zeile zeigen oder kürzer setzen – Entscheidung offen. | S |
| S-76 | FARBE-04 | Glut als Zeichenfarbe schärfen (Kurve der Mechanik, Editor, Körperlinien in `Still`/`Text2`, nur der laufende Punkt bzw. die gewählte Zone in Glut; UX-Bericht Stil 8) – zusammen mit dem Farbkonzept; Yoga-Lehre an das System angleichen (Bänder statt Kästchen, Lila nur als Kennzeichen). | M |
| S-77 | – (UX-Prüfung, Danach) | Nach dem Release neu ansehen: eigene Wahl „Form bewegt sich auch reduziert“ (SI-A6), Raum auf Tablets 600 dp breit, Dauerton mit Audio-Priorität und Gong vorab, Audiofokus beim Atmen, pausierte Sitzung nach langer Zeit schließen, Bluetooth-Versatz, Lasche folgt dem Finger, „Mehr“ unten (Einhand). | M |
| S-78 | MOTION-04 | Die Schicht von unten (`AtemSheet`) gleitet mit der Bewegung von M3; `ModalBottomSheet` nimmt keine eigene Kurve an (STYLEGUIDE §8). Erst mit einer neuen M3-Fassung oder eigenem Gerüst. | S |
| S-61 | MUSTER-05 | Zweistufiges Löschen (`rememberArmedConfirm`) im Compose-Test mit Uhr +4 s und mit Bedienungshilfe. | S |

Kleinere Punkte ohne ID (Gong-Import auf wählbare Werte, `withinCreationRules` im `DailyPatternGoldenTest`, Fall für den `corruptionHandler` u. a.) führt der Bericht unter „Niedrig, bei Gelegenheit“.

### Automatisierung

| ID | Aufgabe | Aufwand |
|---|---|---|
| A-10 | vorgezogen (Qualitätsbericht): Compose-Semantiktests – `enableAccessibilityChecks()` im `ScreenshotHarness`, Live-Regionen je Szene zählen (A11Y-04), Glyphen als eigene Fokus-Stopps melden (A11Y-06) | M |
| A-22 | monatlicher OSV-Abgleich der nativen Komponenten (sherpa-onnx, onnxruntime, espeak-ng) aus einer kleinen SBOM-Liste (SEC-SUP-03) | M |
| A-25 | Vorschau v3 quer (RN-40, Scheibe 7 P4): Atmen quer mit der Tafel darunter ist nicht gebaut („Stille einrichten“ mit Form links, Wahl rechts steht seit den Prüfbefunden). Eigentümer-Frage vor dem Bau: Scrollen nach unten zur Tafel stößt sich mit der Geste „nach unten = In die Stille“ und mit Ruhe-Ansicht und „Beim Atmen dunkel“. SEITE-03 hält bei Schrift 2,0 überall (≥ 220 dp). Ein wegklappender Kopf wie 2.11 wäre erst bei einem Verstoß nötig. Frage: EF-24. | M |
| A-26 | Prüfung `SICHT` (SEITE-03) misst die Quer-Szenen in voller Fensterhöhe ohne Status- und Navigationsleiste; wie in `landscape` von 2.11 die Höhe des Geräts abzüglich der Leisten nehmen (Gerät quer etwa 312 dp statt 360 dp). | S |
| A-27 | nur nach Zusage: Upgrade-Fixture mit Room-Schema 6 (öffentlicher Stand 14b340d) durch `AppContainer` wie `UpgradeFromV211Test`; heute deckt den Weg nur `DatabaseMigrationTest` (MigrationTestHelper) | S |
| A-14 | Check `icon-size` (ICON-01, LAYOUT-04): `Icon(` ohne Größen-Token außerhalb von `AppIconButton`; regulär nicht ohne Fehlalarm, erst mit Parser | S |

### Design und Code

| ID | Regel | Befund (Ort) | Aufwand |
|---|---|---|---|
| S-41 | CODE-01, -02 | Bewusst offen (Architektur-Review), Rest: lange Composables aufteilen (S-55); `javaClass` als expect/actual für KMP. Der gemeinsame Ablauf-Kern ist mit 3.0 gebaut (`SessionEngine`); der Parkplatz von 2.11 ist gelöscht (E12, 2026-12-07). | L |
| S-62 | MUSTER-09 | nur auf Zuruf: Embeddings für die Befindens-Suche (erst bei Hunderten freier Inhalte sinnvoll) | L |
| S-79 | PERF-01, R-PERF | Atemfigur: je Bild entstehen zwei kleine Objekte (`Pose`, `BreathFormState`), bei 120 Hz etwa 240 je Sekunde (Prüfung 2026-12-04; schon vor der Scheibe so). Nur angehen, wenn der Prüfstand am Gerät verspätete Bilder zählt: `Pose` als veränderlichen Halter im `drawWithCache`, den Zustand ohne neue data class lesen. | S |
| S-80 | PRIN-*, FARBE-*, KOMP-*, §4.5 | Leitplanken v3 zu Ende führen (E16): §0, §2–§5, §12 und §13 sind seit 2026-12-07 auf v3 neu gefasst (P6, E12). Rest: MUSTER-09, -10, -12, -13 in §6 auf die Seiten v3; Checks `neon-fill` (auf `AtemColors.Ember`), `card-style` (Trenner `Line`), `color-source` (Namensliste von 2.11) umstellen, mit Fixtures und `--self-test` ([leitplanken-v3-entwurf.md](konzept/leitplanken-v3-entwurf.md) Abschnitt 3). | M |
| S-82 | MUSTER-03, -08 | Zwei MUSS-Regeln in §6 nennen noch Bausteine von 2.11 (Review 2026-12-08): MUSTER-03 `ExpanderSection` (v3: `ExpandRow`, `Disclosure`), MUSTER-08 `PushHeader`/`ScreenHeader` und die einklappbare Tab-Leiste (v3: `PageHeader`, `AtemraumRoutes`). Neu fassen mit Zusage des Eigentümers, zusammen mit dem Rest von S-80. | S |
| S-63 | FARBE-02 | Freie Konstanten mit Anteilen außerhalb von `ui/theme/` prüfen (`BreathingCircle` von 2.11 ist gelöscht, E12): in `BreathForm` (`MINI_SIDE_FADE`, `STAGE_SIDE_FADE`, `FADE_START`, `ARC_FADE_*`) und `BodyFigures` (`FADE_FROM`) – sind es Deckkräfte, gehören sie nach `AtemAlpha` und §2.2; `alpha-literal` findet benannte Konstanten nicht. | S |
| S-81 | CODE-01, -02 | Architektur nach 3.0 (Zielgerade, Befunde 5–7, 9, 10): `AblaufOverlay.kt` (≈ 2 000 Zeilen) in 4–5 Dateien teilen, `AblaufViewModel` nach Ende/Timer, Ansagen, Anzeige; Zustand der Schale in einen Halter, `AppState` (CODE-02) klären; `api(:core:data)` → `implementation`; `Hint` (5×) und `requestFocusSafely` (2×) zusammenlegen, `flowName` streichen. Erst nach dem Release. | M–L |
