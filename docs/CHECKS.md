# Atemkraft – Prüfwerkzeuge

Wie die automatischen Prüfungen arbeiten und welcher Check welcher Regel dient. Die Regeln und ihre Prüfspalten stehen im [Styleguide](STYLEGUIDE.md) (Kurzfassung der Werkzeuge in §13, manuelle Checklisten R-… in §13.4), in [SECURITY.md](SECURITY.md#automatische-pruefung) und [PROCESS.md](PROCESS.md). Diese Datei ist Nachschlagewerk, kein Regelwerk: Hier entsteht keine neue Pflicht.

## <a id="werkzeuge"></a>Werkzeuge im Einzelnen

| Werkzeug | Datei | Aufgabe |
|---|---|---|
| `scripts/check.sh` | – | **einziger Einstieg**, lokal und im CI: Stil- und Sicherheits-Checks (`--self-test`, dann Prüfung) → `scripts/build.sh ktlintCheck :app:testDebugUnitTest <Unit-Tests aller Module, ohne Tests NO-SOURCE> lintDebug assembleRelease -PunsignedRelease=true` (Referenzbilder gibt es seit 2026-12-05 nicht mehr) → `scripts/verify-apk.sh --allow-unsigned` auf die Prüf-APKs. Der Release-Build bleibt unsigniert; signierte `app-*-release.apk` legt das Skript beiseite und stellt sie wieder hin. `--fast` ohne `lintDebug`, Release-Build und `verify-apk`. Nie `./gradlew` direkt. Git-Hooks in `.githooks/` (`git config core.hooksPath .githooks`): `commit-msg` → `check-style.sh --commit-msg`, `pre-push` → `check-style.sh --ci-range` über die neuen Commits. |
| `scripts/check-style.sh` | `scripts/check_style.py`, `config/style-baseline.txt`, `config/style-fixtures/<check>.{pos,neg}` | Checks der [Tabelle unten](#checks) in Python 3: zeilenweise oder (ml) über die ganze Datei; Sonder-Checks als Funktionen. Ignoriert Kommentarzeilen (außer `todo-unlinked`) und Zeilen mit Marker `// Abweichung <ID>:` / `// dekorativ:`. `--self-test` prüft jeden Check gegen seine Fixtures (Sonder-Checks über ihre Fixture-Funktion oder einen Dateibaum aus `=== pfad`-Abschnitten in einem leeren Repo); ein Check ohne Fixture ist ein Fehler, `--list` druckt die [Check-Tabelle](#checks), `--update-check-table` schreibt sie in diese Datei, `--update-baseline` schreibt den Ist-Stand mit den vorhandenen S-IDs, `--ci-range A..B` prüft `commit-msg` je Commit und `guide-sync` über den ganzen Bereich. Die `sec-*`-Checks laufen im selben Skript ohne Baseline und ohne Marker-Ausnahme. |
| `scripts/bump-version.sh` | `app/build.gradle.kts`, `docs/release-notes/`, `fastlane/…/changelogs/`, Stand-Zeilen | Versionsbump an einer Stelle (PROZ-05); `version-sync` prüft, dass alles übereinstimmt. |
| ktlint 1.8.0 + compose-rules 0.6.8 | `.editorconfig`, Plugin `org.jlleitschuh.gradle.ktlint` 14.2.0, `.git-blame-ignore-revs` | Format, Compose-Regeln; in `*Screen.kt` ist `modifier-missing-check` aus. Ohne Baseline: Jeder Fund ist ein Fehler. |
| Android Lint | `lint {}`: `abortOnError`, `warningsAsErrors` (aus: `GradleDependency`, `AndroidGradlePluginVersion`, `NewerVersionAvailable`, `OldTargetApi`, `ChromeOsAbiSupport`); `app/lint.xml` | Manifest, Ressourcen, Compose-Lint. |
| JUnit-Regeltests | `ContentRulesTest`; `config/health-claims.{txt,allow}` | Ehrliche Texte ([unten](#weitere)), ohne Baseline. `config/` ist Eingabe der Test-Tasks. |
| Screenshot-Gates | `ScreenshotTest` und `RaumMatrixTest` (Robolectric + Roborazzi) auf `ScreenshotHarness` (Aufnahme, Gates aus `ControlFindings`, `TextClipFindings`, `CoverFindings`, `AnatomyFindings`); `ui/TestMatrix.kt`; SDK 35. Ohne Bezug zur Oberfläche liegen `TestMatrix`, `TextClipFindings`, Fakes und `SilentPreviewSound` im Modul `:core:testing`, der Rest in den Tests von `:app` | **Szenen-Katalog** (`ScreenshotTest.katalog`, G1, seit 2026-12-05): eine Liste `Szene(name, fenster, schriften, …)` – jede Seite, jedes Blatt und jeder Ablauf in den Zuständen mit eigenen Texten oder eigenem Aufbau – auf 360 dp bei Schrift 1,0 und 2,0, Lese-, Editor- und Zahlen-Szenen auch bei 1,3 und 1,5 (bis 2026-12-05 `MidFontScaleTest`), Blätter und breite Seiten bei 2,0 auch 412 dp, „Wirklich beenden?“ auch quer; je Lauf ein `Fenster` (hohes Testfenster, Gerätegröße für Blätter und Dialoge, 412 dp, gedreht, breit quer). Dazu `jedeUebung` (G2: Tafel jeder eingebauten Übung und Sicherheitsfrage jeder intensiven bei 2,0), `quer` (G3: `SICHT`, SEITE-03) und `gegenprobe` (G4, unten). **Gerätegrößen** (`RaumMatrixTest.geraetegroessen`, `TestMatrix.GERAETE`): A54 hoch und quer bei 1,1, Tablet 800 × 1280 hoch und quer bei 1,0 und 360 × 640 bei 1,3 – Raum mit „Zuletzt“, „Alle Übungen“, Meins, Wissen, laufendes Atmen und laufende Stille –, der Raum bei 384 dp und Schrift 1,0, 1,5 und 2,0 (`LASCHE-FREI`) und „Stille einrichten“ in Gerätehöhe auf 360 × 640 bei 1,3 und A54 bei 1,1 und 1,3. Läuft in `testDebugUnitTest` und **schlägt bei jedem Befund fehl**: Text (`WORTBRUCH`, in den Szenen `v3_*` auch eine Zeile, die mit „·“ endet, `GETRENNT`, `ABGESCHNITTEN`, `ZUGESCHNITTEN`), Bedienelemente (`TIPPFLAECHE`, `OHNE_KLICK`, `BESCHNITTEN`, `AUSSERHALB`), im laufenden Ablauf `BEENDEN`, `SICHTBAR` und `FIGUR-FREI` (nichts liegt auf der Atemfigur `ablauf-figur`: kein Fortschritt `ablauf-fortschritt`, kein Text, kein Bedienelement desselben Fensters), Grafik über Text (`UEBERDECKT`; eine Laufschrift im Kopf v3 zählt nur im Rahmen ihrer Hülle, `ABGESCHNITTEN` meldet eine, die nach ihrem Lauf weniger als sechs Zeichen zeigt), Layout-Grammatik (`ANATOMIE` an den Band-Tags v3, STYLEGUIDE §4.5), `SCROLLT` (LAYOUT-08), `EINE-GLUT` (E-11) und `LASCHE-FREI`. **Gegenprobe je Gate** (G4, `ScreenshotTest.gegenprobe`): Für `WORTBRUCH`, `ABGESCHNITTEN`, `ZUGESCHNITTEN`, `TIPPFLAECHE`, `OHNE_KLICK`, `ANATOMIE`, `SCROLLT`, `UEBERDECKT`, `FIGUR-FREI`, `BEENDEN`, `EINE-GLUT` und `LASCHE-FREI` je eine absichtlich fehlerhafte Mini-Szene, die gemeldet werden muss, und eine richtige, die dieses Gate nicht meldet (`ScreenshotHarness.probe` liefert die Befunde aller Gates, ohne sie als Fehler zu zählen) – hört ein Gate still auf zu finden, fällt es dort auf. Bilder zum Ansehen: `scripts/build.sh recordRoborazziDebug` → `app/build/outputs/roborazzi/<gerät>/fs<n>/`, je Bild eine `.tsv` mit Befunden und Maßen. **Referenzbilder** (A-12) gibt es seit 2026-12-05 nicht mehr (Eigentümer): Sie wurden ohne Ansehen neu aufgenommen und brachen bei jeder Figur- oder Skia-Änderung; eine rein optische Änderung ohne Gate fällt erst bei der Abnahme am Gerät auf. Das Roborazzi-Plugin bleibt für `recordRoborazziDebug` und die Store-Bilder (`StoreScreenshotTest`, nur mit `-PstoreScreenshots`). |
| CI | `.github/workflows/ci.yml`, `.github/dependabot.yml` | Push auf `main` und PR, `permissions: contents: read`, Actions per SHA, `persist-credentials: false`. Job `check`: `check.sh` (bei Fehler `.tsv`, Testbericht und Lint-Bericht als Artefakt). Job `conventions`: `check-style.sh --ci-range` über alle Commits des Pushes/PRs. Dependabot monatlich, Betreff „build: …“; Gradle gruppiert, Major-Sprünge von AGP und Gradle von Hand. |

## <a id="checks"></a>Checks

Erzeugt aus `scripts/check-style.sh --list` (`check-table` meldet Abweichungen; `--update-check-table` schreibt neu). Die Muster stehen im Code und in den Fixtures `config/style-fixtures/`; ein Check ohne Ist-Treffer beweist über sein Positiv-Fixture, dass er funktioniert. Scope-Kürzel gelten in jedem Gradle-Modul aus `settings.gradle.kts` (Neubau v3.0): `src/` = `<modul>/src/main/java/app/atemkraft/`, `java/` = `<modul>/src/main/java/`, `res/` = `<modul>/src/main/res/`, `main/` = `<modul>/src/main/`.

<!-- check-table:start -->
| Check | Regel | Scope | Stufe |
|---|---|---|---|
| `color-source` | FARBE-01 | src/*.kt ohne src/ui/theme/* | MUSS |
| `color-source-res` | FARBE-01 | res/*.xml ohne res/values*/colors.xml, res/drawable*/ic_launcher_*, res/mipmap*/*, res/drawable*/ic_*.xml | MUSS |
| `color-source-icons` | FARBE-01 | res/drawable*/ic_*.xml ohne res/drawable*/ic_launcher_* | MUSS |
| `alpha-literal` | FARBE-02 | src/ui/*.kt, src/MainActivity.kt ohne src/ui/theme/* | MUSS |
| `theme-tokens` | FARBE-06 | `ui/theme/v3/` (Theme, Color, AtemDimens, AtemMotion) | MUSS |
| `type-literal` | TYPO-01 | src/*.kt ohne src/ui/theme/* | MUSS |
| `number-style` | TYPO-04 | src/ui/*.kt | MUSS |
| `layout-literal` | LAYOUT-01 | src/*.kt ohne src/ui/theme/* | MUSS |
| `weight-nofill` | LAYOUT-03 | src/ui/*.kt | MUSS |
| `m3-size-const` | LAYOUT-04 | src/*.kt ohne src/ui/theme/* | MUSS |
| `control-scale` | LAYOUT-04 | src/ui/*.kt, src/MainActivity.kt ohne src/ui/theme/* | MUSS |
| `touch-order` | LAYOUT-04 | src/ui/*.kt | MUSS |
| `control-direct` | LAYOUT-04 | src/ui/*.kt, src/MainActivity.kt ohne src/ui/components/* | MUSS |
| `platform-override` | LAYOUT-03 | src/*.kt, main/AndroidManifest.xml | MUSS |
| `dark-only` | PRIN-01 | src/*.kt, res/*.xml | MUSS |
| `dark-only-dirs` | PRIN-01 | `res/values-night*/` | MUSS |
| `neon-fill` | PRIN-02 | src/ui/*.kt, src/MainActivity.kt ohne src/ui/components/* | MUSS |
| `no-fab-toast` | PRIN-03 | src/*.kt | MUSS |
| `ember-fill` | FARBE-04 | src/ui/*.kt ohne src/ui/components/v3/Buttons.kt, src/ui/components/v3/Flow.kt | MUSS |
| `card-style` | KOMP-02 | src/ui/*.kt, src/MainActivity.kt | MUSS |
| `exception-message-ui` | MUSTER-04 | src/ui/*.kt, src/cue/tts/*.kt | SOLL |
| `icon-source` | ICON-01 | *.kts, gradle/*.toml, src/*.kt | MUSS |
| `cd-style` | ICON-02 | src/*.kt | MUSS |
| `motion-literal` | MOTION-04 | src/ui/*.kt, src/MainActivity.kt ohne src/ui/theme/* | SOLL |
| `motion-literal-delay` | MOTION-04 | src/ui/components/*.kt | SOLL |
| `player-in-composable` | AUDIO-04 | src/ui/*.kt | MUSS |
| `semantics-required` | A11Y-01 | src/ui/*.kt | MUSS |
| `semantics-heading` | A11Y-01 | `ui/components/v3/` (Headers, Band, Plate) | MUSS |
| `pane-title` | A11Y-07 | `ui/components/v3/` (Headers, AtemSheet), `ui/ablauf/AblaufOverlay.kt` | MUSS |
| `a11y-ratchet` | A11Y-02 | src/ui/*.kt | MUSS |
| `switch-unlabeled` | A11Y-03 | src/ui/*.kt | MUSS |
| `ui-literal` | TEXT-01 | src/ui/*.kt | MUSS |
| `head-color` | FARBE-07 | src/ui/*.kt ohne src/ui/components/SectionHeader.kt, src/ui/components/TextBlocks.kt, src/ui/components/CardHeader.kt, src/ui/components/ExpanderSection.kt | MUSS |
| `no-check-icon` | A11Y-03 | src/ui/*.kt | MUSS |
| `anatomy-overlay` | KOMP-02 | src/ui/*.kt ohne src/ui/components/CardHeader.kt | MUSS |
| `sheet-direct` | MUSTER-11 | src/ui/*.kt ohne src/ui/components/v3/AtemSheet.kt | MUSS |
| `catalog-sync` | KOMP-01 | src/ui/components/*.kt | MUSS |
| `rule-length` | §0 | docs/STYLEGUIDE.md, docs/SECURITY.md, docs/PROCESS.md, docs/BACKLOG.md | MUSS |
| `check-table` | §13.3 | `docs/CHECKS.md` | MUSS |
| `version-sync` | PROZ-05 | `app/build.gradle.kts`, Stand-Zeilen, `docs/release-notes/`, `fastlane/…/changelogs/` | MUSS |
| `locale` | TEXT-03 | src/ui/*.kt | MUSS |
| `locale-config` | TEXT-03 |  | MUSS |
| `typo-chars-strings` | TEXT-10 | res/values*/strings.xml | MUSS |
| `typo-chars-src` | TEXT-10 | src/*.kt | MUSS |
| `wortliste-v3` | TEXT-02 | res/values*/strings.xml | MUSS |
| `typo-chars-content` | TEXT-10 | src/data/*.kt, src/domain/*.kt | MUSS |
| `layer-import-domain` | CODE-01 | src/domain/*.kt | MUSS |
| `flow-value-composable` | CODE-03 | src/*.kt | MUSS |
| `domain-platform` | CODE-01 | src/domain/*.kt | MUSS |
| `layer-import-data` | CODE-01 | src/data/*.kt | MUSS |
| `layer-import-cue` | CODE-01 | src/cue/*.kt | MUSS |
| `layer-import-components` | CODE-01 | src/ui/components/*.kt | MUSS |
| `layer-import-playback` | CODE-01 | src/playback/*.kt | MUSS |
| `layer-import-root` | CODE-01 | src/data/*.kt, src/playback/*.kt, src/ui/*.kt | MUSS |
| `ui-state-holder` | CODE-02 | src/ui/*.kt ohne src/ui/*ViewModel.kt | MUSS |
| `screen-params` | CODE-02 | src/ui/*.kt | MUSS |
| `ui-feature-import` | CODE-01 | src/ui/*.kt | MUSS |
| `ordinal-persist` | CODE-05 | src/data/*.kt | MUSS |
| `todo-unlinked` | CODE-06 | src/*.kt | MUSS |
| `perf-main` | PERF-01 | java/*.kt | SOLL |
| `sec-deny-deps` | SEC-PRIV-01 | gradle/libs.versions.toml, *.gradle.kts | MUSS, ohne Baseline |
| `sec-net-endpoints` | SEC-PRIV-02 | java/*.kt, java/*.java ohne src/domain/VoiceCatalog.kt, src/data/AppLinks.kt | MUSS, ohne Baseline |
| `sec-net-client` | SEC-NET-02 | java/*.kt, java/*.java ohne src/cue/tts/VoiceModelManager.kt | MUSS, ohne Baseline |
| `sec-device-leaks` | SEC-PRIV-03 | java/*.kt, java/*.java | MUSS, ohne Baseline |
| `sec-privacy-link` | SEC-PRIV-05 | `docs/PRIVACY.md`, `ui/einstellungen/UeberScreen.kt`, `data/AppLinks.kt` | MUSS, ohne Baseline |
| `sec-wakelock` | SEC-PERM-02 | java/*.kt, java/*.java | MUSS, ohne Baseline |
| `sec-tls` | SEC-NET-01 | main/*.kt, main/*.java, main/*.xml ohne main/assets/licenses/* | MUSS, ohne Baseline |
| `sec-tls-config` | SEC-NET-01 | `res/xml/network_security_config.xml`, Manifest | MUSS, ohne Baseline |
| `sec-download` | SEC-NET-02 | `java/` | MUSS, ohne Baseline |
| `sec-components` | SEC-PLAT-01 | java/*.kt, java/*.java, main/AndroidManifest.xml | MUSS, ohne Baseline |
| `sec-intents` | SEC-PLAT-02 | java/*.kt, java/*.java, main/AndroidManifest.xml | MUSS, ohne Baseline |
| `sec-no-dyncode` | SEC-PLAT-03 | java/*.kt, java/*.java, res/*.xml | MUSS, ohne Baseline |
| `sec-storage` | SEC-STORE-01 | java/*.kt, java/*.java | MUSS, ohne Baseline |
| `sec-backup` | SEC-STORE-02 | Manifest, `res/xml/backup_rules.xml`, `data_extraction_rules.xml` | MUSS, ohne Baseline |
| `sec-room` | SEC-STORE-03 | `java/`, `<modul>/schemas/` | MUSS, ohne Baseline |
| `sec-repos` | SEC-SUP-01 | `settings.gradle.kts`, `gradle/verification-metadata.xml` | MUSS, ohne Baseline |
| `sec-pinned-inputs` | SEC-SUP-02 | Wrapper, Binärdateien, `.sha256`, `verification-metadata.xml`, SECURITY.md | MUSS, ohne Baseline |
| `sec-gradle-flags` | SEC-BUILD-03 | `app/build.gradle.kts` | MUSS, ohne Baseline |
| `sec-secrets` | SEC-BUILD-02 | alle Dateien | MUSS, ohne Baseline |
| `sec-gitignore` | SEC-REPO-01 | `.gitignore` | MUSS, ohne Baseline |
| `sec-actions` | SEC-REPO-03 | `.github/workflows/`, `dependabot.yml` | MUSS, ohne Baseline |
| `baseline-stale` / `baseline-ids` | PROZ-02, §13.2 | `config/style-baseline.txt` | MUSS |
| `guide-sync` (CI) | PROZ-02 | Push-Bereich | MUSS |
| `commit-msg` (CI, Hook) | PROZ-01 | Push-Bereich, `.githooks/commit-msg` | MUSS |
<!-- check-table:end -->

## <a id="weitere"></a>Prüfungen außerhalb von `check_style.py`

| Prüfung | Was | Regel |
|---|---|---|
| `ContentRulesTest` | `teaser` (Fälle `teaser`, `first-caution`, `lore-teaser`: ganzer Satz ≤ 95 Zeichen, Detail beginnt nicht mit dem Teaser, Lehre zuschreibend), `health-claims` (App-Inhalte, `strings.xml`, README, PRIVACY, Release-Notes, `fastlane/**` je Zeile; Disclaimer wörtlich), `store-lengths`, `typography` (`decimal-comma`, `quotes`, `dot-separator`, `number-unit` in Inhalten, `strings.xml`, Quellen und öffentlichen Texten, `phase-names`), `cross-references`, `intense-caution` (eingebaut und nach den Phasen intensiv ⇒ `caution`, Hinweise nennen Wasser); alle ohne Baseline | TEXT-06, -10, -11, -13, MUSTER-03, -06, SEC-LEGAL-01/-02 |
| `ScreenshotTest` (`katalog`, `jedeUebung`, `quer`, `gegenprobe`), `RaumMatrixTest` (`geraetegroessen`) | Gates aus der [Werkzeug-Tabelle](#werkzeuge) über den Szenen-Katalog, die Tafel jeder eingebauten Übung und die Sicherheitsfrage jeder Übung mit Hinweisen (bei Schrift 2,0), `SICHT` quer (SEITE-03), die Gerätegrößen samt `LASCHE-FREI` bei 384 dp; je Gate eine Gegenprobe (auch `GETRENNT`, `BESCHNITTEN`, `AUSSERHALB`, `SICHTBAR`, `SICHT` und „·“ am Zeilenende in einer `v3_`-Szene), dazu eine fehlerhafte Szene durch `snap`, deren Befunde in den Listen der `@After`-Prüfungen ankommen müssen. Ein Befund nennt Gerät, Schrift, Gate und Szene | LAYOUT-03, -04, -05, -07, -08, A11Y-02, -05, §4.5 |
| `PhaseAnchorTest` (`:core:domain`), „Atemfigur bewegt sich“ in `RaumNavigationTest` | Atemfigur (G1, G2): Der Füllstand aus dem Anker läuft mit der Uhr, steht in der Pause, hält am Ende; ein offenes Halten läuft mit, wird nie fertig, und die 100-ms-Takte des Kerns setzen den Anker nur fort. In der echten Schale ändert die gezeichnete Figur ihren Füllstand zwischen zwei Bildern 100 ms auseinander, auch mit Sekunden, „Als Nächstes“ und Fortschritt aus (Sonde `LocalFormProbe`, Robolectric zeichnet beim Aufnehmen); beim Wechsel Atmen → Stille bleibt die Figur derselbe Knoten, das Phasenwort blendet aus. Form der Kurven, feste Figurgröße (`v3FigurFest`), Glutkugel, Band der Kurve mit Stift und Vorankündigung haben seit 2026-12-05 keinen eigenen Test mehr (Gestaltung, Abnahme am Gerät); nur die Geometrie der Glut-Welle und wann sie nachsetzt prüft `EmberArcTest`. `motion-literal` meldet eine eigene `CubicBezierEasing(` außerhalb des Themes; die Verdrahtung über einen nie gesammelten Flow fängt `flow-value-composable` | MOTION-03, CODE-03, PERF-01 |
| `SessionEngineTest` („Signale als Tabelle“) | Was Ohr, Haut und Stimme führt: Ton und Ansage je Phase (`audioIntent`), Phasenwort (kurze Phasen und Fortsetzen ohne Wort, offene immer), Welle folgt dem Kreis; „Beim Atmen dunkel“ (R2): `PhaseEndingSoon` einmal je fester Phase ab 2 s, 1 s vor dem Wechsel, auch nach Pause und Weiter nicht doppelt; Atemzüge gezählt (Nachatmen gehört zum Einatmen); die Stimme ruht ab dem 4. Atemzug, nur wenn ein anderer Kanal führt; was dunkel zu Beginn und vor dem Ende einer Phase spürbar und hörbar wird (Stufe des Nachatmens, Impuls vor dem Ende des Haltens, Ton nur wo Töne klingen, kein Impuls mitten in einer Welle) | AUDIO-03 |
| `RaumNavigationTest` | Wege des Atemraums ([navigation.md](konzept/navigation.md) §10): Schale `AtemraumApp` mit echten ViewModels über einem Kern mit virtueller Zeit; zwölf Tests, die zusammengelegten als Tabellen von Wegen (`weg`: jeder beginnt im Raum, ein Fehlschlag nennt ihn): Erststart und Erlaubnis erst im Raum; Hauptweg (ein Tipp beginnt, Raum → Countdown → Atmen → Nachspüren → Raum schreibt den Eintrag, auch auf API 28, S-56); Zurück-Kette je Ort und Herkunft, Tiefe ≤ 2, Lesestelle, jede Lese-Seite einmal im Stapel; Laufendes wird nie ohne Frage ersetzt (aus Raum, „Alle Übungen“, „Stille einrichten“); Prozesstod; Sicherheitsfrage vor jeder intensiven Übung von jedem Startpunkt (Liste, Tafel, Blatt „Anpassen“, eigenes Muster, „Zuletzt“, Shortcut und Erinnerung); Zustand übersteht Neuerstellen, Suchtext nie gespeichert; ein Entwurf geht nie still verloren; gespeichertes Muster ohne Dublette, startet genau die Seite, Zurücksetzen mit Vorfassung; Löschen und Leeren in zwei Stufen; „Beenden mit Netz“ (G4); die Figur folgt dem Atem. Ruhe-Zyklus und Sinne-Schalter prüft der Eigentümer am Gerät | MUSTER-06, MUSTER-08, MUSTER-14, A11Y-04 |
| `DatabaseMigrationTest`, `PatternBackupTest`, `DailyPatternGoldenTest`, `FreePatternTest`, `SafetySettingsTest`, `SavedPatternVersionsTest` | Room-Migrationen (auch Schema 5 und 6 mit Daten; `DatabaseMigrationTest` auf API 28 und 35, S-56); vorherige Fassung einmal je Sitzung, Wiederherstellen tauscht, Kopie ohne Vergangenheit, Löschen räumt Anpassungen und Bestätigungen auf; Export/Import-Rundlauf und alte Exportdateien als Golden-Fixtures (auch mit BOM); Muster des Tages unverändert (Hashes), in den Erzeugungsregeln und nie intensiv, auch als freie Folge, mit der „Selbst gestalten“ den Editor öffnet (`toFreePattern`); Grenzen der freien Folge; Bestätigung des Sicherheitshinweises je Übung und Inhalt (`SafetySettings.keyOf`, mit und ohne „immer zeigen“, umgebautes Muster fragt wieder; den Dialog vor dem Start prüft der `RaumNavigationTest`, das Speichern im Editor `PatternEditTest` und `RaumNavigationTest`); `DatabaseMigrationTest` als Tabelle je Schema-Version (2, 3, 5, 6), ein Fehlschlag nennt die Version | SEC-STORE-01 … -03, PROZ-08, MUSTER-06, -10, -14, TEXT-16 |
| `SessionEngineTest`, `ZwischenstandTest`, `SessionPlanFactoryTest`, `ExerciseAdjustmentTest`, `LogHistoryModelTest` | Der Ablauf-Kern in virtueller Zeit (sechs Tests, die zusammengelegten als Fälle mit eigener virtueller Zeit, ein Fehlschlag nennt den Fall) (ersetzt seit Phase 5, P5-6, den `PlaybackFlowTest` der Abläufe von 2.11; [ablauf-kern.md](spec/ablauf-kern.md)): Atmen → Stille als ein Lauf mit einem Gong und einem Eintrag, Pause mit exakter Restzeit, Logbuch ab einer Minute mit den vollständigen Runden, Befinden, „Nochmal“, Fehler im Ablauf gibt den Service frei (CODE-09), Rückweg nach „In die Stille“ und „Von vorne“ an dieselbe Stelle ohne Gong, genau ein Eintrag je Lauf; Zwischenstand gegen den Prozesstod über die echte Datei (`ZwischenstandTest`: pausiert an derselben Stelle angeboten, Dienst erst mit „Weiter“, 13 h alt nur nachgetragen, offene Phasen überstehen die Datei), Tonverlust; Wim Hof mit offenem Halten und abgezogenem Kopfhörer, offene Stille (∞) mit Intervall-Gong an der aktiven Zeit und Ende unter bzw. ab einer Minute; Pläne aus Übung, Anpassung und Stille-Wahl („Was dasteht, ist, was läuft“), nie Stille nach „Atmen im Gehen“; Zählen nach Kalendertag, Woche Mi–Di, Serie; `audioIntent` als Tabelle, darin „Ton“ aus nimmt beim Atmen nur die Töne, Kopfhörer ab auch die Stimme (G6). Ob es am Gerät klingt (Fokus, Anruf, Sperrbildschirm), bleibt R-AUDIO | MUSTER-07, CODE-09, AUDIO-04 |
| `UpgradeFromV211Test` | Upgrade 2.11 → 3.0 ohne Gerät: `atemkraft.db` (Schema 8) und `settings.preferences_pb` von 2.11 als Text-Fixtures (`app/src/test/resources/upgrade/v2.11.0/`) und ein geladener Stimmen-Ordner an den echten Orten, gelesen über `AppContainer` und die Fabriken der v3-ViewModels: eigene Muster mit Folge, angepasster Dauer und vorheriger Fassung (auch wiederherstellbar), gespeichertes Tagesmuster, Logbuch mit Befinden, „→ Stille“ und gelöschtem Muster, „Tut mir gut“ samt Stille, Anpassungen mit `_still`, Alt-Werte nach ordinal, Sicherheits-Bestätigung, Atemfigur und dunkel ab Werk, Erststart vorbei, „Zuletzt“, Stimme gewählt und geladen, Erinnerungs-Job 2900, Shortcut `last`; die Anzeige beim Atmen wie in 2.11 an, wenn sie dort nie umgestellt wurde; alle Sicherungs-Fixtures aus `:core:data` durch den v3-Import in diesen Stand (zweimal: nur Dubletten) und in einen leeren, in dem die Anzeige ab Werk aus ist; auf API 28 und 35 (S-56) | SEC-STORE-01 … -03, CODE-07 |
| `EinstiegeTest` | Einstiege nach dem Umschalten (Phase 5, P5-2) mit echter `AtemkraftApplication`, echtem Kern und echter `MainActivity`: Launcher, Shortcuts „Resonanz-Atmung“ und „Meditation“, der dynamische Shortcut „Zuletzt geübt“ (sein echter Intent) und die Erinnerung (`OPEN_LAST`, RN-42 „Muster fehlt“ nur dort), die Benachrichtigung (`ACTION_OPEN_SESSION` beim Start und als neuer Intent), „Beenden“ in der Benachrichtigung (`ACTION_ASK_STOP`: echte Benachrichtigung des echten Dienstes öffnet die App pausiert mit „Wirklich beenden?“, „Weiter atmen“ setzt fort; die alte Dienst-Aktion pausiert nur) – jeweils im Atemraum, auch nach dem Neuerstellen der Activity; die Einstiege als eine Tabelle (ein Fehlschlag nennt den Einstieg), „Beenden“ in der Benachrichtigung auch auf API 28 (S-56) | SEC-PLAT-02, navigation §6 |
| `VoiceArchiveSafetyTest` | Stimmen-Archiv: falscher Hash, Übergröße, `../`, Symlink, zu viele Einträge, zu viel Inhalt – abgelehnt, Staging-Ordner gelöscht, nichts daneben | SEC-NET-03, -04 |
| `EmberArcTest` (`:core:designsystem`) | Glut-Welle trägt (Recherche 2026-12-05): reine Geometrie des tragenden Bogens (`emberArc`) für jede Wahl des Prüfstands (Krümmung × Ruhelage × Hub, Bühne und klein) in einem Test – Ruhelage samt Landung über dem Ausblenden, Hub ≥ 40 % der Bildhöhe, jede Viloma-Stufe ≥ 15 %, Nachsetzen unter 2 % des Hubs und nur bei einem Ausatmen ab 2 s, das leer landet (`settles`: nicht Feueratmung, nicht die Viloma-Stufen), Platz für den Schein über dem vollen Scheitel, die leere Kuppe gekrümmt, voll breiter als leer. Glut, Licht und Bewegung prüft die Abnahme am Gerät (Sitzung A12, A13) | KOMP-04, MOTION-03 |
| `ThemeV3ContrastTest` | Kontrastwerte der Tabelle 1.1 in [designsystem-v3.md](konzept/designsystem-v3.md) aus den Tokens `AtemColors` nachgerechnet: Text und Zeichen ≥ 4,5, Rand von Bedienelementen ≥ 3, Abweichung zur Tabelle ≤ 0,05. Der `ThemeContrastTest` (Tabellen STYLEGUIDE §2.1, §2.2 von 2.11), `StickyHeadersTest` und `StickyHeadersScrollTest` sind mit dem Designsystem von 2.11 entfallen (Phase 5, P5-5) | FARBE-03 |
| `InhaltsMatrixTest` | je eingebaute Übung: Mechanik genau dann, wenn sie eine Sitzung hat, deren Dauer = Plan; intensiv ⇒ alle Hinweise zuerst und nur dort; Lehre nur, wo es Lehre gibt; „Siehe auch“ löst auf (mit Sitzung nur auf Übungen mit Sitzung); Begriffe einmal; Gewohnheit ohne Startleiste und „Zuletzt geübt“; dazu jede Quelle mit Kurzform, Energetik und Lehre des Körpers nur mit Textstelle, jede Übung einer Zone löst auf, „Sieben zum Üben, drei zum Verstehen“; alle Befunde in einer Meldung | MUSTER-06, TEXT-07, SA-04 |
| `EingefroreneNamenTest`, `SettingsMigrationTest` | eingefrorene Namen an einer Stelle: Enum-Namen und -Reihenfolgen, Kennungen der Übungen, freie Folge, Stimmen-Ordner, Namen der Atemfiguren, Routenwerte – Unbekanntes gilt als Vorgabe; Schlüssel und Standardwerte der Einstellungen, Serie ab Werk aus | CODE-05, CODE-07 |
| `KeineAuswertungTest` | Leitplanke 8: Meins, Logbuch und Tafel sehen mit und ohne Befinden gleich aus (nichts danach gewählt, sortiert, gezählt), „Zuletzt geübt“ ist die neueste Sitzung, die Serie steht nur eingeschaltet | TEXT-16, SEC-LEGAL-04 |
| ktlint / Lint / Tests | `ktlintCheck` (+ compose-rules), `lintDebug`, `testDebugUnitTest` | TEXT-01, CODE-02 … -04, -06, -07 |
| `verify-apk`, `release-verify` (mit `verify-release-body`), `check-github`, `sec-*` | [SECURITY.md, Automatische Prüfung](SECURITY.md#automatische-pruefung) | SEC-* |
