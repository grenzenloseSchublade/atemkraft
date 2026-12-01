# ADR-Nachtrag: Technik für die Richtung „Atemraum“

Stand: 2026-12-01 · Status: **Entwurf** – der Eigentümer entscheidet; erst danach entsteht eine Zeile in DECISIONS.md
(GEST-05). Ändert die Entscheidung „v3-Architektur“ ([DECISIONS.md:12](../DECISIONS.md)) dort, wo die Richtung
„Atemraum“ ([DECISIONS.md:11](../DECISIONS.md), [vision.md](vision.md)) Tabs abschafft und Neues speichert; alles andere
an ihr gilt weiter (Module `:core:*`, ViewModel je Seite, `AppState`, `DataGraph`/`PlaybackGraph`, Vorschau hinter
`v3Ui`, KMP erst nach F-Droid-Probe).

Quellen: [Neubau-Plan](../recherche/2026-11-27-neubau-v3.md), [spec/v3-migration.md](../spec/v3-migration.md),
[spec/ablauf-kern.md](../spec/ablauf-kern.md), Konzept-Tafeln RN-1…RN-12 und Auftrag RN (Scratchpad `richtungen/RN/`,
BRIEF.md, RN-NOTIZEN.md), Bestand 2.11 (`BESTAND-2.11.md`, Code-Prüfung 2026-12-01). Entscheidungen 2026-12-01:
v3.0 = alles von heute + Atlas, nichts geht verloren; zweigleisig (Fundament wird parallel gebaut); Klicktest macht der
Eigentümer selbst.

## 1. Feature-Module nach der neuen Struktur

Die Module folgen nicht mehr den vier Tabs, sondern den Orten der Richtung: Raum vorne, „Mehr“ mit Meins, Wissen, Alle
Übungen, Einstellungen, die Tafel als Tiefe, der Ablauf als Vollbild.

| Modul neu | ersetzt (ADR 2026-11-27) | Inhalt | Tafeln |
|---|---|---|---|
| `:feature:raum` | Startteil von `:feature:atmen` | Raum, „Wie ist dir gerade?“, Vorschlag nach Tageszeit, „Lieber nur Stille“, Schicht „Mehr“, Erststart | RN-1, RN-2, RN-12, RN-32, RN-40 |
| `:feature:uebungen` | Liste, Suche, Filter aus `:feature:atmen` | Alle Übungen mit Registern (Anlass, Atemform, Körper, A–Z), Suche, Filter, Gewohnheiten, Muster des Tages | RN-13, RN-14, RN-26 |
| `:feature:tafel` | `:feature:detail` | Tafel einer Übung („Unter der Form“: Mechanik, Studienlage, Lehre, Siehe auch), Anpassen, Sicherheit, eigene Muster | RN-3, RN-15, RN-16, RN-17, RN-31 |
| `:feature:wissen` | `:feature:lernen` | Wissen mit Registern, Körperfigur (Anatomie, Energetik), Yoga-Lehre, Begriffe, Studienlage erklärt | RN-7, RN-8, RN-9, RN-10, RN-37, RN-38 |
| `:feature:meins` | `:feature:meins` **und** `:feature:logbuch` | Meins (letzte sieben Tage, Logbuch-Auszug, Tut mir gut, eigene Muster), Logbuch, Blatt „Eintrag“ | RN-6, RN-29, RN-30 |
| `:feature:editor` | gleich | Muster-Editor, Startpunkt | RN-27, RN-28 |
| `:feature:ablauf` | `:feature:ablauf` **und** `:feature:meditation` | Vollbild Atmen, Countdown, Pause, offenes Halten, Stille, Nachspüren, Ende, Mini-Leiste; Blätter „Stille einrichten“ und „Klang & Stimme“ | RN-4, RN-5, RN-18–RN-25 |
| `:feature:einstellungen` | gleich | Einstellungen, Stimmen, Erinnerung, Sicherung, Über | RN-11, RN-33–RN-36 |

- **Zusammengelegt:** Logbuch in Meins (Meins zeigt das Logbuch selbst, RN-6; sonst hinge ein Feature am anderen);
  Meditation im Ablauf (ohne Tab ist die Stille ein Ablauf mit zwei Blättern, kein eigener Ort).
- **`:core:designsystem`** bekommt den Look D (Tokens Nacht, Glut, Studienlage, Lehre; Schrift Atkinson Hyperlegible als
  Datei im Modul), Bänder statt Karten, den Baustein `BreathForm(style, state)` für alle drei Atemfiguren (Glut-Welle als
  Standard, Lichtkiesel, Kurve mit Stift; nur wo geatmet wird, [designsystem-v3](designsystem-v3.md) KOMP-04), die
  Rhythmuskurve für Listen und die Körperfigur. **Nicht übernommen:** `AppNavigationBar`, `AppNavigationRail`, `HideableTabBar`, `TabBarToggle`,
  `TabBarState`, `TabListScaffold` – sie bleiben im Altbau bis Phase 5 (Abschnitt 5).
- **`:core:content`** neu: Vorschläge je Tageszeit, die vier Wörter „Wie ist dir gerade?“ → Übungen, Tafel-Inhalte
  (Mechanik, „Siehe auch“), Körperregionen mit Anatomie und Energetik und die Zuordnung Übung → Region („setzt hier an“),
  Register.
- **`:core:domain`** neu (rein, ohne `java.*`): `Daypart`, `suggestByDaypart(...)`, `MoodBefore`, `FeltZone`,
  `BodyRegion`, `BreathFormStyle`, `positionOf(state)` für „Wo bin ich?“.

## 2. Navigation und Routen

- **Ein NavHost, ein Stapel, Start `RaumRoute`.** Keine Tabs, keine Tab-Leiste, keine Rail, kein `TabBarState`, kein
  Wischband. Zurück führt Schritt für Schritt in den Raum; im Raum schließt Zurück die App (wie heute auf einem Tab).
- **Tiefe:** Der Atlas liegt höchstens zwei Schritte vom Raum (Raum → Tafel → Körper oder Begriff; vision.md Regel 1).
  Ein Check zählt die Schritte aus der Routentabelle (Vorschlag für SEITE-01).
- **„Mehr“** ist eine Schicht über dem Raum (Typ Blatt, Zustand im `RaumViewModel`), keine Route. **„Wie ist dir
  gerade?“** ist ein Zustand des Raums (`SavedStateHandle`), keine Route.
- **Der Ablauf** bleibt Vollbild-Overlay über dem NavHost (wie heute: `paneTitle`, App darunter inert), getrieben vom
  `EngineState` in `AppState`; keine Route, damit Benachrichtigung, Prozess-Tod und Minimieren gleich bleiben.
- **Quer:** Das Kriterium Fensterhöhe unter `CompactHeightMax` 480 bleibt (DECISIONS.md:13), aber ohne Rail; Lesebreite
  600 bleibt. Quer-Layout je Typ nach RN-40.

| Route | Parameter | Seitentyp (Vorschlag) | Modul | ViewModel | ersetzt (2.11) |
|---|---|---|---|---|---|
| `RaumRoute` | – | Raum (neu, eigener Ablauf, GEST-12) | raum | `RaumViewModel` | `AtmenRoute` |
| `UebungenRoute` | `register: Register? = null`, `anlass: String? = null` | Sammlung | uebungen | `UebungenViewModel` | Liste in `AtmenRoute`, `ProgramsRoute` |
| `TafelRoute` | `exerciseId`, `minutes: Int? = null` | Objekt-Detail („Tafel“) | tafel | `TafelViewModel` | `DetailRoute` |
| `WissenRoute` | – | Lesen (Übersicht) | wissen | `WissenViewModel` | `LernenRoute` |
| `KoerperRoute` | `region: BodyRegion? = null`, `layer: Layer = ANATOMIE` | Lesen mit Figur | wissen | `KoerperViewModel` | Figur „Ein Atemzug“ |
| `LehreRoute` | `kapitel: String? = null` | Lesen | wissen | – (Inhalt rein) | `YogaLehreRoute`, `AtemlehreRoute`, `PranayamaRoute` |
| `BegriffeRoute` | `focus: String? = null` | Lesen | wissen | – (Inhalt rein) | `GlossaryRoute` |
| `MeinsRoute` | – | Sammlung | meins | `MeinsViewModel` | `EigeneRoute`, `OwnCreationsRoute`, `OwnFavoritesRoute` |
| `LogbuchRoute` | – | Sammlung | meins | `LogbuchViewModel` | `LogbookRoute` |
| `EditorRoute` | wie `PatternEditorRoute` | Werkzeug | editor | `EditorViewModel` | `PatternEditorRoute` |
| `EinstellungenRoute` | `focus: String? = null` | Einstellungen | einstellungen | `EinstellungenViewModel` | `SettingsRoute` |
| `StimmenRoute` | – | Sammlung | einstellungen | `StimmenViewModel` | `VoicesRoute` |
| `SicherungRoute` | – | Einstellungen | einstellungen | `SicherungViewModel` | Karte „Sicherung“ |
| `UeberRoute` | – | Lesen | einstellungen | – (Inhalt rein) | `AboutRoute` |

Offen: ob „Erinnerung“ (RN-34) eine eigene Route bekommt oder Abschnitt der Einstellungen bleibt; `MeditationRoute`
entfällt (Shortcut siehe „Einstiege von außen“). Reine Lese-Seiten ohne Zustand lesen `Content` direkt – Abweichung von „ViewModel je
Seite“, nur mit Zusage.

**Einstiege von außen** (Aktionen eingefroren, [v3-migration.md](../spec/v3-migration.md) §1): Shortcut `resonance` →
`TafelRoute("resonanz")`; `last` und Erinnerung `OPEN_LAST` → `TafelRoute(<zuletzt>)`, ohne Logbuch `RaumRoute`;
`meditation` → `RaumRoute` mit offenem Blatt „Stille einrichten“ (Zustand, nicht Route).

## 3. ViewModels und AppState

| ViewModel | liest | tut |
|---|---|---|
| `RaumViewModel` | `AppState` (Einstellungen, zuletzt geübt, Ablauf läuft), `Content`, Port `WallClock` (Ortszeit) | Begrüßung und Vorschlag nach Tageszeit, Wörter und Vorschläge zu „Wie ist dir gerade?“, „Mehr“, Start → `SessionPlan` |
| `UebungenViewModel` | `Content`, `ExerciseRepository`, Suche/Filter aus `:core:domain` | Register, Suche, Filter, Muster des Tages |
| `TafelViewModel` | `ExerciseRepository`, Anpassungen, Logbuch (zuletzt geübt, Wort), Sicherheit | Tafel, Anpassen, Start → `SessionPlan` |
| `KoerperViewModel`, `WissenViewModel` | `Content` | Region, Schicht Anatomie/Energetik, Wege zu Übungen |
| `MeinsViewModel`, `LogbuchViewModel` | Logbuch, Muster, Markierungen | sieben Tage, Auszug, Sammlungen; Eintrag ändern, löschen |
| `EditorViewModel` | Muster, Sicherheit | wie heute (MUSTER-10, -14) |
| `AblaufViewModel` | `EngineState`, `AppState` (Atemfigur, Dunkel, Gesten, Zone fragen) | Vollbild, Gesten, „Wo bin ich?“, Nachspüren mit Wort und Zone, Blätter „Stille einrichten“, „Klang & Stimme“ |
| `EinstellungenViewModel`, `StimmenViewModel`, `SicherungViewModel` | `SettingsRepository`, Stimmen, Sicherung | wie heute |

`AppState` führt zusätzlich `breathForm`, `sessionDark`, `sessionGestures`, `askZone` als sofort lesbare Werte
(`stateIn(appScope, Eagerly)`), damit das Overlay beim ersten Bild die richtige Figur zeigt. **Kein ViewModel liest
Befinden, Zone oder Vorher-Wort für einen Vorschlag** (SEC-LEGAL-04, I-012).

## 4. Neue gespeicherte Werte

| Wert | Ort | Schlüssel / Spalte | Typ, Standard | Sicherung | Löschweg | Sensitivität |
|---|---|---|---|---|---|---|
| Atemfigur | DataStore `settings` | `breath_form_name` | Enum-Name (S-14) `EMBER_WAVE` (Glut-Welle) / `PEBBLES` (Lichtkiesel) / `CURVE_PEN` (Kurve mit Stift), **Standard `EMBER_WAVE`** (Entscheidung 2026-12-01; die Glut-Welle ist jetzt als Kreisbogen gezeichnet, der Wert bleibt); unbekannt → Standard. Migration: keine, es gibt keinen Bestand (neu in 3.0) | `settings.breathForm` | Einstellung ändern; App-Speicher | keine |
| Beim Atmen dunkel | DataStore | `session_dark` | Boolean, **Standard offen** (RN-11 zeigt an, Empfehlung aus) | `settings.sessionDark` | Einstellung | keine |
| Gesten beim Atmen (RN-11) | DataStore | `session_gestures` | Boolean, Standard an | `settings.sessionGestures` | Einstellung | keine |
| Körperzone fragen | DataStore | `feeling_zone_prompt` | Boolean, Standard an, folgt „Befinden am Ende fragen“ | `settings.askZone` | Einstellung | keine |
| Körperzone (Antwort) | Room `log_entries` | `feltZone` (Schema 9) | `TEXT NULL`, Enum-Name `HEAD`/`CHEST`/`BELLY`, `null` = keine Angabe | `logbook[].feltZone` | Eintrag-Blatt (zurücknehmen), Eintrag löschen, Logbuch leeren | gesundheitsnah, mittel |
| Vorher-Wort (RN-6 „vorher angespannt“) – **nur mit Zusage** | Room `log_entries` | `moodBefore` (Schema 9) | `TEXT NULL`, `TENSE`/`EXHAUSTED`/`SCATTERED`/`NOT_ARRIVED` | `logbook[].moodBefore` | wie Körperzone | gesundheitsnah, mittel |
| Vorschlag nach Tageszeit | – | **nichts gespeichert** | reine Funktion von Ortszeit und Inhalt | – | – | – |

- **Tageszeit:** `Daypart` aus der Ortszeit des Geräts (Vorschlag: Morgen 5–10, Tag 10–17, Abend 17–22, Nacht 22–5);
  nie intensive Übungen (`caution`); der Satz sagt, warum („Am Abend schlagen wir Ruhiges vor.“). Kein Standort, keine
  Zeitzone außer der des Geräts. Ein Schalter nur, wenn der Eigentümer ihn will (`suggest_by_daypart`).
- **Bewegung reduzieren** (RN-11): Empfehlung kein eigener Schlüssel, die App folgt der Systemeinstellung; sonst
  `reduce_motion` (Boolean, aus = System).
- **Flüchtig, nie gespeichert:** offene Schicht „Mehr“, gewähltes Wort bis zum Start, Schicht Anatomie/Energetik.
- **Bleibt lesbar, wird in v3 nicht mehr gezeigt** (bis Phase 5 in Sicherung und Golden-Test): `show_streak` (Vision:
  „nie Serien“, zu entscheiden), `own_history_weeks_open`, `own_collection`, `welcome_dismissed` (Erststart RN-32).
- Die Atlas-Zonen (Nase & Hals, Brust & Zwerchfell, Bauch) sind Inhalt (`BodyRegion`), nicht dieselben wie die
  Antwort-Zonen (Kopf, Brust, Bauch, `FeltZone`) – zwei Enums, damit sich keine Antwort als Wirkort liest.

## 5. Migration (Bezug [v3-migration.md](../spec/v3-migration.md))

| Schritt | Was | Schutz |
|---|---|---|
| Room 8 → 9 | `ALTER TABLE log_entries ADD COLUMN feltZone TEXT` (und ggf. `moodBefore TEXT`), nur additiv | `Migration(8, 9)`, Migrationstest gegen `8.json`, `9.json` exportiert, `@ColumnInfo` an beiden Feldern, Golden-Test der Enum-Namen `FeltZone`/`MoodBefore` |
| DataStore | vier neue Schlüssel, keine Umbenennung | Schlüsselliste samt Standardwerten im Golden-Test (§1 Zeile 17); Enums per Name (S-14) |
| Sicherung | Format bleibt `atemkraft-muster` **v2**, Felder nur additiv | ältere Versionen überlesen sie (`ignoreUnknownKeys`, `PatternBackup.kt:37`); Import prüft Enum-Namen (unbekannt → `null`); neue Fixture `v2-3.0.0` |
| Phase 2, Schritt 7 | Tab-Leiste und Rail **nicht** ins Designsystem | bleiben im Altbau (`:app`), bis Phase 5 löscht |
| Phase 5 | zusätzlich löschen: `TabBarState`, `HideableTabBar`, `TabBarToggle`, `AppNavigationBar`, `AppNavigationRail`, `TabListScaffold`, `TabNavigationTest`, Tab-Symbole | `check.sh` grün je Paket |
| Upgrade-Test 2.11 → 3.0 | zusätzlich: neue Werte stehen auf Standard; Einträge ohne Zone zeigen nichts; Shortcut `meditation` öffnet den Raum mit „Stille einrichten“ | Gerät und Robolectric-Fixture |

**Abweichung zum Plan:** Neubau-Plan §6 (`docs/recherche/2026-11-27-neubau-v3.md:59`) und I-359 sagen „bis zur
Umschaltung keine Schemaänderung“. Vorschlag A: Schema 9 additiv in Phase 3, **nach** einem möglichen v2.12 (das bei 8
bleibt); alte Oberfläche ignoriert die Spalte, ein Downgrade wird wie heute nicht unterstützt. Vorschlag B: Schema 9
erst in Phase 5, die Vorschau speichert die Zone bis dahin nicht. Empfehlung A, weil die Vorschau sonst den Kern-Ablauf
nicht vollständig zeigt.

## 6. SessionEngine: Körperzonen-Antwort und was der Raum braucht

Bezug [ablauf-kern.md](../spec/ablauf-kern.md). Ergänzungen, keine Änderung der Regeln 1–9:

```kotlin
enum class FeltZone { HEAD, CHEST, BELLY }                       // Namen eingefroren
enum class MoodBefore { TENSE, EXHAUSTED, SCATTERED, NOT_ARRIVED } // nur mit Zusage gespeichert
data class Reflection(val feeling: Feeling? = null, val zone: FeltZone? = null)

data class SessionPlan(
    val segments: List<Segment>, val countdown: Boolean = true,
    val before: MoodBefore? = null,                              // aus „Wie ist dir gerade?“
)
// EngineState.Finished: feelingOptions bleibt; neu zoneOptions: List<FeltZone> (leer = nicht anbieten), before: MoodBefore?

interface LogbookPort {                                          // ersetzt setFeeling
    suspend fun append(entry: SessionLogEntry): Long             // SessionLogEntry + feltZone, moodBefore
    suspend fun addSilence(id: Long, ms: Long): Boolean
    suspend fun setReflection(id: Long, reflection: Reflection)
}
class SessionEngine(/* wie bisher */) {
    fun answer(reflection: Reflection)                           // ersetzt answerFeeling
    fun toSilence()                                              // Geste „nach unten“: Atmen endet, Stille beginnt
}
fun positionOf(state: EngineState): Position?                    // „Wo bin ich?“: Phase, Rest der Phase, Rest gesamt
fun darkAllowed(cues: CueSettings): Boolean                      // dunkel nur, wenn Welle, Ton oder Stimme führt
```

10. **Nachspüren ist eine Antwort mit zwei Teilen:** Wort und Zone sind je für sich gültig, beide freiwillig; ein
    zweiter Tipp auf dasselbe nimmt es zurück. Es gilt Regel 8 (höchstens auf das Schreiben warten). Bei
    `[Breath, Silence]` gilt die Antwort dem Eintrag der Übung (wie heute das Befinden). Nachtragen läuft über das
    Repository (Blatt „Eintrag“), nicht über den Kern.
11. **`zoneOptions`** ist leer, wenn „Körperzone fragen“ oder „Befinden am Ende fragen“ aus ist; der Kern kennt keine
    Einstellungen, das ViewModel baut sie in den Plan.
12. **`toSilence()`** beendet das Atem-Segment wie ein Stopp der Person (Logbuch-Regel 3: ab 60 s aktiver Zeit, volle
    Runden) und startet das angehängte `Silence`-Segment, ohne Plan-Stille das aus den Einstellungen der Meditation;
    Gong nach Regel 6.
13. **„Beim Atmen dunkel“** ist kein Zustand des Kerns: abgeleitet aus `Active`, nicht pausiert, nicht wartend, ≥ 5 s im
    Segment und `darkAllowed`; mit Bedienhilfe nie (wie die Ruhe-Ansicht, MUSTER-07). Umsetzung nur über die Helligkeit
    des eigenen Fensters, keine Systemeinstellung.

Pflichtfälle zusätzlich: Antwort nur Zone, nur Wort, beides, zurückgenommen; Schreiben schlägt fehl → Frage beendet;
`toSilence` unter und über 60 s; `positionOf` in Halten offen und Pause; `darkAllowed` als Tabelle.

## 7. Textvorschlag für docs/SECURITY.md

Im selben Commit wie der Code (SEC-PRIV-04), nicht vorher:

- **Daten-Inventar, Zeile Room `log_entries`**, anhängen: „seit Schema 9 die Körperzone danach (`feltZone`,
  Selbstauskunft Kopf/Brust/Bauch als Enum-Name, `null` = keine Angabe) [und das Wort davor (`moodBefore`, Auswahl aus
  „Wie ist dir gerade?“)]; Löschweg wie das Befinden.“
- **Daten-Inventar, Zeile DataStore `settings`**, anhängen: „Atemfigur `breath_form_name`, ‚Beim Atmen dunkel‘
  `session_dark`, ‚Gesten beim Atmen‘ `session_gestures`, ‚Körperzone fragen‘ `feeling_zone_prompt`.“
- **SEC-LEGAL-04**, Regeltext ergänzen: „Dasselbe gilt für die Körperzone [und das Wort davor]: nur am Eintrag, keine
  Zählung je Zone, keine Körperkarte aus eigenen Antworten, kein Vorschlag daraus. Der Vorschlag beim Öffnen liest nur
  die Uhrzeit des Geräts und die Inhalte, nie Logbuch, Befinden oder Zone.“
- **Lieferkette, Herkunftsnachweis**, neue Zeile: „`core/designsystem/src/main/res/font/atkinson_hyperlegible_*.ttf` |
  SHA-256 je Datei | Braille Institute, SIL OFL 1.1 | – “; Eintrag in `config/security/binaries.allow`, `<datei>.sha256`
  daneben (SEC-SUP-02); Lizenz in `THIRD_PARTY_LICENSES.md` und *Über → Lizenzen* (SEC-LEGAL-03). Keine „Downloadable
  Fonts“ über Google Play Services (SEC-PRIV-01, `apk-dex-deny`), keine Google Fonts zur Laufzeit (SEC-PRIV-02).
- **Berechtigungen:** keine neue (SEC-PERM-01 unverändert): Dunkel über die Helligkeit des eigenen Fensters (kein
  `WRITE_SETTINGS`), Tageszeit aus der Geräteuhr (kein Standort), Welle über `VIBRATE`.

## 8. Textvorschlag für docs/PRIVACY.md

- **Tabelle „Was auf deinem Gerät gespeichert wird“, Zeile Logbuch**, anhängen: „ab Version 3.0.0, wenn du es antippst,
  wo du es danach gespürt hast (Kopf, Brust oder Bauch) [und wie dir vorher war].“
- **Zeile Einstellungen**, anhängen: „ab Version 3.0.0 die Atemfigur, ob der Bildschirm beim Atmen dunkel wird, ob Gesten
  beim Atmen wirken und ob nach der Körperzone gefragt wird.“
- **Absatz „Befinden am Ende“** ersetzen durch: „Nach einer Übung oder der Stille kannst du mit einem Tipp sagen, wie es
  dir jetzt geht, und, wenn du magst, wo du es spürst. Beides ist freiwillig und lässt sich unter *Mehr → Einstellungen*
  abschalten. Die Antwort steht nur an deinem Logbuch-Eintrag; die App rechnet nicht damit.“
- **Neuer Absatz „Vorschlag beim Öffnen“:** „Atemkraft schlägt beim Öffnen nach der Uhrzeit deines Geräts eine Übung vor.
  Dafür speichert die App nichts und liest weder deinen Standort noch dein Logbuch.“
- **Wege nachziehen:** „im Tab ‚Atmen‘“ (Zeile 25) → „im Atemraum“; „*Einstellungen → Daten*“ (Zeilen 27, 65) → der
  neue Ort unter *Mehr → Einstellungen*.

## 9. Offene Fragen an den Eigentümer

1. Module wie in Abschnitt 1, mit Logbuch in Meins und Meditation im Ablauf? – Empfehlung ja.
2. Vorher-Wort speichern (RN-6 zeigt es)? – Empfehlung ja, unter demselben Schalter wie das Befinden, weil „verglichen
   mit vorher“ sonst ohne Bezug bleibt; sonst nur im laufenden Ablauf.
3. Schema 9 in Phase 3 (A) oder erst in Phase 5 (B)? – Empfehlung A, nach v2.12.
4. „Beim Atmen dunkel“ ab Werk an oder aus? – Empfehlung aus (D „nicht so krass“).
5. Eigener Schalter „Bewegung reduzieren“ oder nur die Systemeinstellung? – Empfehlung nur System.
6. Schalter für den Vorschlag nach Tageszeit? – Empfehlung keiner (speichert nichts, ändert nur die Reihenfolge).
7. Reine Lese-Seiten ohne ViewModel (Abweichung von „ViewModel je Seite“)? – Empfehlung ja.
8. Serie (`show_streak`) in v3 weglassen (Vision „nie Serien“)? – Empfehlung ja, Schlüssel bleibt lesbar.
