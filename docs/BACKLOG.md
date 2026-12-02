# Atemkraft – Backlog

Offene Arbeit zu den Regeln aus [STYLEGUIDE.md](STYLEGUIDE.md), [SECURITY.md](SECURITY.md) und [PROCESS.md](PROCESS.md). Die IDs `S-n` und `A-n` nennen die Baseline (`config/style-baseline.txt`, STYLEGUIDE §13.2) und `// TODO(S-n)` im Code (CODE-06). Regelzellen der S-Zeilen prüft `rule-length` wie im Styleguide (≤ 400 Zeichen).

Nur Offenes; Erledigtes steht in [DECISIONS.md](DECISIONS.md). Sicherheitsbefunde werden nicht öffentlich geführt ([SECURITY.md](SECURITY.md#melden)). Reihenfolge = Priorität. Aufwand **S** < 1 h · **M** ≤ 1 Tag · **L** > 1 Tag. IDs werden nie neu vergeben; die nächste freie ist S-69 bzw. A-28.

### Qualität (Maßnahmen aus den Qualitätsberichten [2026-10-30](recherche/2026-10-30-iso25010.md) und [3.0, 2026-12-02](recherche/2026-12-02-iso25010-v3.md), [ISO-Zuordnung](PROCESS.md#iso25010); Abnahme 3.0: [Checkliste](recherche/2026-12-02-abnahme-v3.md))

| ID | Regel | Befund und Maßnahme | Aufwand |
|---|---|---|---|
| S-43 | SEC-REPO-02 | **Nur der Eigentümer:** Rulesets anlegen – `main` ohne Force-Push und Löschen, Tags `refs/tags/v*` ohne Update und Löschen; danach `scripts/check-github.sh` grün (heute 4× „fehlt“). | S |
| S-44 | A11Y-01 … -07, FARBE-05 | **Nur der Eigentümer (Gerät):** R-A11Y am A54 (TalkBack, Switch Access, D-Pad, Accessibility Scanner, Kontrast) mit Protokoll `docs/recherche/<datum>-a11y.md` (Screen × Prüfpunkt × ok/Befund); die Release-Checkliste verweist darauf. | M |
| S-65 | PERF-01 | Baseline-Profil auf v3 (vor R-PERF 3.0): `app/src/main/baseline-prof.txt` nennt die gelöschten Seiten-Pakete von 2.11 (`ui/home`, `ui/detail`, `ui/own`, `ui/patterns`, `ui/session`, `ui/navigation`), keines der acht Feature-Pakete (`ui/raum`, `ui/ablauf`, `ui/tafel` …). Regeln nach den heißen Wegen von v3, tote entfernen, STORE.md nachziehen. | S |
| S-67 | SEC-PRIV-05, R-STORE | Öffentliche Texte vor dem Release 3.0 auf die Wege des Atemraums: PRIVACY (Einstellungen → Daten, Tab Meins, Detailseite, Stift im Logbuch), README (Bild und Text der Tabs), Store-Texte und -Bilder nach Q2. | S |
| S-49 | PERF-01 | Rest der Referenzmessung (R-PERF): `meminfo` ohne installierte Stimme (Anteil des Sprachmodells), `gfxinfo` in der laufenden Sitzung, Editor über Blatt „Muster des Tages“ und über „Meins“ → „+“ nach `closeThen`, Vorladen und Baseline-Profil (2026-10-30) nachmessen ([spec/muster-editor.md](spec/muster-editor.md), „Öffnen ohne Ruckeln“). | S |
| S-51 | MUSTER-06, TEXT-08 | Abschnitt „Gesundheitliche Sicherheit“: Gefahr (Ohnmacht, Wasser, Hypokapnie, Pressen, Schwangerschaft) → Maßnahme → Prüfung; Herleitung der Intensitäts-Schwellen (Halten voll > 10 s, leer > 8 s, > 20 Atemzüge/min) in DECISIONS. | M |
| S-52 | SEC-BUILD-04 | SSH-Signatur mindestens für Release-Tags; `git tag -v` in `verify-release-body`. | S |
| S-53 | SEC-SUP-02 | Dependency Verification auf Gradle-Plugins ausweiten, langfristig auf alle Gruppen. | M |
| S-54 | LAYOUT-03, -05 | Querformat bei Schrift 2,0: Mindesthöhe des Inhalts (z. B. ≥ 120 dp, Detailseite heute 94 dp) im `ScreenshotTest` prüfen; Kopf und Leiste mitscrollen lassen oder einklappen. | M |
| S-55 | CODE-02 | Lange Composables aufteilen (seit 3.0: `AtemraumApp` 421 Zeilen nach Bereichen, `TafelScreen`, `EditorScreen`, `DailySheet`; die Ziele von 2.11 sind gelöscht), dazu Check `composable-length` (> 120 Zeilen) mit Baseline. | M |
| S-56 | – (Kompatibilität) | minSdk 26 absichern, Rest: Die kritischen Wege laufen seit P5-7 in Robolectric auf API 28 und 35. Offen: API 26 in Robolectric (Q3: Download außerhalb der Gradle-Prüfsummen) und ein Smoke-Test im Emulator mit Android 8 ([Abnahme 3.0](recherche/2026-12-02-abnahme-v3.md), Abschnitt 7) – oder minSdk bewusst anheben. | S |
| S-57 | PROZ-04, SEC-BUILD-04 | **Push und Tag nur nach Bestätigung:** Tag v2.10.0 mit grünem `release-verify`, F-Droid-Probebau im fdroidserver-Container. | S/M |
| S-58 | LAYOUT-03, -05 | Splitscreen (320 × 640) und Tablet bei Schrift 2,0 in die `TestMatrix` (nur Gates); R-VISUAL bekommt einen Splitscreen-Schritt. | S |
| S-60 | – (Interaktion) | Laut-Denken-Test mit 3–5 Personen: erste Übung, eigenes Muster, Logbuch finden. | M |
| S-64 | MUSTER-14 | **Nur der Eigentümer (Gerät):** Nachfrage „Muster speichern?“ nach Shortcut oder Erinnerung (`EditorDrafts`, F-01): Wegtippen und Zurück öffnen den Entwurf heute wieder im Editor über dem Ziel. Ist ein „Später“ besser (Entwurf behalten, Dialog zu, Ziel bleibt)? Dafür fehlt ein Weg zurück zum Entwurf und ein dritter Knopf im Dialog – erst entscheiden, dann bauen. | S |
| S-61 | MUSTER-05 | Zweistufiges Löschen (`rememberArmedConfirm`) im Compose-Test mit Uhr +4 s und mit Bedienungshilfe. | S |

Kleinere Punkte ohne ID (Gong-Import auf wählbare Werte, `withinCreationRules` im `DailyPatternGoldenTest`, Fall für den `corruptionHandler` u. a.) führt der Bericht unter „Niedrig, bei Gelegenheit“.

### Automatisierung

| ID | Aufgabe | Aufwand |
|---|---|---|
| A-10 | vorgezogen (Qualitätsbericht): Compose-Semantiktests – `enableAccessibilityChecks()` im `ScreenshotHarness`, Live-Regionen je Szene zählen (A11Y-04), Glyphen als eigene Fokus-Stopps melden (A11Y-06) | M |
| A-22 | monatlicher OSV-Abgleich der nativen Komponenten (sherpa-onnx, onnxruntime, espeak-ng) aus einer kleinen SBOM-Liste (SEC-SUP-03) | M |
| A-23 | `RaumNavigationTest` unter Last unzuverlässig (CODE-07): In Scheibe 6 scheiterte im ganzen `check.sh` je einmal „Beginnen bei laufender Uebung fragt, In die Stille per Knopf“ (Knoten „Resonanz-Atmung beginnen“ fehlt) und „Editor - Diskette, Auto-Speichern und Beginnen startet genau die Seite“ (Zeitüberschreitung in `waitUntil`); allein und im nächsten Lauf grün. Ursache suchen (Robolectric-Uhr, Grenzen von `waitUntil`), nicht durch Wiederholen verdecken. | M |
| A-24 | `ExpandRow`, `GoButton`, `SanskritDotText` und `VayuChoice` (`:feature:wissen`) in den Katalog v3 heben (KOMP-01): `ExpandRow` ist ein `Disclosure` mit Linie oben, Zeichen vorn, Knopf daneben und kursivem Sanskrit, `VayuChoice` eine zweizeilige Wahl-Pille in Lore. Seit Scheibe 6 in Yoga-Lehre und Begriffe genutzt; im Prüfbericht der Scheibe gemeldet, das Auseinanderlaufen (Rand ungewählt) behoben, der Umzug selbst ist eine eigene Änderung am Designsystem (STYLEGUIDE §5.3, catalog-sync). | M |
| A-25 | Vorschau v3 quer (RN-40, Scheibe 7 P4): Atmen quer mit der Tafel darunter ist nicht gebaut („Stille einrichten“ mit Form links, Wahl rechts steht seit den Prüfbefunden). Eigentümer-Frage vor dem Bau: Scrollen nach unten zur Tafel stößt sich mit der Geste „nach unten = In die Stille“ und mit Ruhe-Ansicht und „Beim Atmen dunkel“. SEITE-03 hält bei Schrift 2,0 überall (≥ 220 dp). Ein wegklappender Kopf wie 2.11 wäre erst bei einem Verstoß nötig. | M |
| A-26 | Prüfung `SICHT` (SEITE-03) misst die Quer-Szenen in voller Fensterhöhe ohne Status- und Navigationsleiste; wie in `landscape` von 2.11 die Höhe des Geräts abzüglich der Leisten nehmen (Gerät quer etwa 312 dp statt 360 dp). | S |
| A-27 | nur nach Zusage: Upgrade-Fixture mit Room-Schema 6 (öffentlicher Stand 14b340d) durch `AppContainer` wie `UpgradeFromV211Test`; heute deckt den Weg nur `DatabaseMigrationTest` (MigrationTestHelper) | S |
| A-14 | Check `icon-size` (ICON-01, LAYOUT-04): `Icon(` ohne Größen-Token außerhalb von `AppIconButton`; regulär nicht ohne Fehlalarm, erst mit Parser | S |

### Design und Code

| ID | Regel | Befund (Ort) | Aufwand |
|---|---|---|---|
| S-41 | CODE-01, -02 | Bewusst offen (Architektur-Review), Rest: lange Composables aufteilen (S-55); `javaClass` als expect/actual für KMP. Der gemeinsame Ablauf-Kern ist mit 3.0 gebaut (`SessionEngine`), `SectionHeader` hängt nur noch am Parkplatz (Q1). | L |
| S-62 | MUSTER-09 | nur auf Zuruf: Embeddings für die Befindens-Suche (erst bei Hunderten freier Inhalte sinnvoll) | L |
| S-66 | PRIN-01 | Startfenster: `Theme.Atemkraft` färbt mit `window_background` #160F2E (Indigo von 2.11), v3 malt Nacht #0C0A0E – vor dem ersten Bild ein Farbsprung. Farbe angleichen (E-2 beachten), Kaltstart am Gerät ansehen. | S |
| S-68 | CODE-01 | nur nach Zusage: Domain-Code ohne Nutzer seit 3.0 entfernen – `DayPart`, `dayPartOf`, `NIGHT_END_HOUR`, `recentlyPracticed` (`Practiced.kt`), `approxMinutes`, `STRONG_LABEL`, `SessionClock`, `SessionSummary`/`sessionSummary`. Nicht `LogGroup` (Meins nutzt es abgeleitet); je Kandidat mit dem Compiler bestätigen. | S |
| S-63 | FARBE-02 | Freie Alpha-Konstanten außerhalb von `ui/theme/` (`AURA_LAYER` in `VayuFigure`, Glow-Alpha in `BreathingCircle`) als Tokens in `Color.kt` und §2.2 führen; `alpha-literal` findet benannte Konstanten nicht. | S |
