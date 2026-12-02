# Spezifikation: Detailseite einer Übung

Regeln: Anatomie in [STYLEGUIDE §4.5](../STYLEGUIDE.md#anatomie) (Knopfleiste unten, Bottom Sheet), MUSTER-11 (Bottom Sheet), MUSTER-10 (Phasen eigener Muster nur im Editor). Entscheidungen in [DECISIONS.md](../DECISIONS.md). Code: `ui/detail/`.

Gerüst: `PushScaffold` – Kopf mit Name und Markierung ◉ bzw. Stift (beim Muster des Tages nur der Stift; bei gespeicherten und eigenen Mustern ◉, Stift und Löschen, zerstörend außen; seit 2026-11-25 sind auch sie „Tut mir gut“) fest, Inhalt scrollt, unten bei getakteten Übungen die gepinnte Start-Leiste (`PinnedActionBar`).

## Kopf und Rhythmus (oben)

Aufbau nach dem Seitenkonzept (Objekt-Detail, [recherche/2026-11-26-seitenkonzept.md](../recherche/2026-11-26-seitenkonzept.md) §5): **was es ist → wie es geht → warum**, Sicherheit direkt nach der Anleitung, Verwaltung zuletzt; jede Zahl steht genau einmal und folgt der Anpassung.

```
┌─────────────────────────────────────────────┐
│ ‹  4-7-8-Atmung                        ◉    │  Kopf (PushHeader)
├─────────────────────────────────────────────┤
│ Beruhigen  [in Studien geprüft] [ruhig]     │  1 Familie · Studienlage (antippbar) · Charakter
│ Langer Ausatem mit Atempause: kurz ein, …   │  2 Kurzbeschreibung, ohne Sekunden
│ (Programm: „kein getakteter Ablauf …“)      │  3 nur bei Programmen, hier oben
│ ╱‾‾‾‾‾╲___  ●                               │  4 Kurve + Phasenzeile: die einzigen Sekunden
│ Einatmen 5 s · Halten voll 8 s · Ausatmen 9 s│
│ Zuletzt geübt: Di 27.10. · abends · …       │  5 leise
│ ⚠ Intensiv – bitte zuerst …                 │  6 Verweis: klappt „Hinweise & Sicherheit“ auf
│ Anleitung ▾                                 │  7
│ Hinweise & Sicherheit ▾                     │  8 feste Stelle
│ Was passiert ▾  [Körper | Lehre] + Figur    │  9 ersetzt Wirkung und Aus der Yoga-Lehre
│ Quellen ▾                                   │ 10
│ [Duplizieren] [Vorherige Fassung]           │ 11 nur eigene Muster
├─────────────────────────────────────────────┤
│ Anpassen · 6 Runden + 10 min Stille     ›   │ 12 fest: Einstellzeile (ohne „angepasst“)
│ [ Starten · ca. 18 min              | ↺ ]   │    und Start; der Reset zeigt „angepasst“
└─────────────────────────────────────────────┘
```

- **Zeile 1:** Familie, Studienlage, Vorsicht und Charakter in einer Zeile; kein Dauer-Chip mehr (er las `exercise.rounds` und widersprach nach einer Anpassung der Leiste). Das Etikett der Studienlage ist eine Schaltfläche (48 dp, „Studienlage erklären“) und öffnet ein Blatt: was die drei Stufen heißen (Glossar „Studienlage“), die Quellen der Übung, „Alle Begriffe ›“.
- **Kurzbeschreibung** ohne Sekunden (4-7-8, Box, Resonanz umformuliert); die Sekunden stehen nur in der Phasenzeile der Kurve, die der Anpassung folgt. Die Anleitung darf Sekunden nennen – sie sagt, wie es geht.
- **⚠-Zeile** (intensive Übungen): eine Schaltfläche, die „Hinweise & Sicherheit“ aufklappt und ins Bild holt (`ExpanderSection` mit `expanded`/`onExpandedChange`, `bringIntoViewRequester`). „Hinweise & Sicherheit“ ist bei intensiven Übungen ab Werk offen.
- **Was passiert** (`WhatHappensSection`, `ui/detail/WhatHappens.kt`): zugeklappt der Teaser der Studien; aufgeklappt bei Übungen mit Yoga-Lehre die Sichten **Körper | Lehre** (`SegmentedChoiceRow`, nie übereinander), darunter die Figur „Ein Atemzug“ (`BreathFigure`, `Sizes.BreathFigureDetail` 176 hoch, die Breite nach ihrem Seitenverhältnis, mittig; die Form bleibt, der Text wächst mit der Schrift – vorher volle Breite bei fester Höhe, dann zeichnete sie sich größer und lag bei Schrift 2,0 über Umschalter und Text, SA-01; Gate `UEBERDECKT`) im Takt der Übung (Füllstand und Phase aus der Rhythmuskurve; still unter einem Vollbild-Overlay und bei Animator-Skala 0) und der Text der Sicht. Körper: Vertiefung der Studien (`TechniqueContent.studiesFor`). Lehre: dauerhaft „Lehre, keine Studienlage“ (`HintText`, ohne Phasenfarbe), Teaser, Text und Quelle der Technik (`TechniqueContent.loreFor`), Verweise in die Atemlehre. Ohne Lehre kein Umschalter. Die Lehre-Sicht gibt es nur hier und im Tab Lernen, nie in der laufenden Übung (Eigentümer 2026-11-26).
- **Begriffe antippbar** (L5): Fachwörter des Glossars stehen in „Was passiert“ als Links (`Glossary.findIn`: ganze Wörter, je Begriff die erste Stelle, unterstrichen in `secondary`, TalkBack-Rolle Link; im Fließtext von der 48-dp-Regel ausgenommen). Ein Tipp öffnet ein Blatt mit der Erklärung und „Alle Begriffe ›“ (Seite „Begriffe erklärt“).
- **Laden** eines gespeicherten Musters: Kopf mit Zurück, Inhalt leer – wie im Editor, kein leerer Bildschirm.

**Rhythmuskurve** (`RhythmCurve`, Anatomie [unten](#rhythmuskurve)): ein Atemzug der Übung als dünne Linie über die volle Breite (x = Zeit, y = Lungenfüllung), Farben wie die Kurve des Muster-Editors – Einatmen und Nachatmen `secondary`, Ausatmen `BreathExhale`, Halten gestrichelt in der Farbe seiner Höhe. Darunter die Phasen als Zeile („Einatmen 4 s · Halten voll 7 s · Ausatmen 8 s“), beim Muster des Tages seine Musterzeile (`PatternTexts.cardLineFor`). Sie steht nach der Kurzbeschreibung (und bei Programmen nach deren Hinweis) und vor „Zuletzt geübt“.

- **Daten:** `Exercise.breathRhythm()` aus der angepassten Übung (`exercise.adjusted(adjust.config())`): Ändert jemand die Phasen unter „Phasen anpassen“, folgt die Kurve. Füllstände stetig wie beim Atemkreis (`CircleFractions`): Doppel-Einatmen (Seufzer) steigt erst bis 0,65, dann schnell bis voll (Entscheidung 2026-12-02, vorher 0,8); Stufen (Viloma, Dirgha) zeigen ihre Stufen aus `Phase.level`. Gleiche Phasen hintereinander stehen in der Zeile einmal mit Anzahl („3 × Einatmen 2 s“).
- **Sonderfälle:** Nadi Shodhana zeigt eine Hälfte (ein, aus), die Seiten nennt die Anleitung. Wim Hof zeigt nur die Atemfolge, mit der jede Runde beginnt, und sagt das („Zu Beginn jeder Runde: …“), auch bei einer gewählten Runde; das Halten bis zum Atemreiz hat keine Dauer und erscheint nicht. Keine Kurve bei Programmen ohne Takt, bei offenen Phasen im ersten Teil, bei Phasen unter 1 s (Feueratmung) und bei freiem Atmen.
- **Bewegung:** Ein kleiner Punkt (`RhythmCurveDot` 8) läuft im echten Takt der Übung endlos über die Kurve, ohne Ton (Eigentümer 2026-10-30: „Punkt läuft endlos!“; Ausnahme in MOTION-02): Er zeigt den Takt, den man mitatmen kann. Er ist immer `onSurface` (weiß), ohne Farbwechsel (Eigentümer 2026-10-31: eine Farbe; seit Farbkonzept C 2026-11-26 nicht mehr Pink, das nur dem Start gehört; Phasenfarben schieden aus, weil die Linie selbst sie trägt). Kein Pulsieren, keine Fläche. Die Größe bleibt 8 dp: Zum 2-dp-Strich steht der Punkt 4 : 1, deutlicher als der Vorschaupunkt des Editors (14 zu 4), und liest sich als Perle auf der eigenen Linie auch ohne Weiß. Eine Anpassung der Phasen ergibt einen neuen Rhythmus und startet ihn neu. Bei „Animationen entfernen“ (Animator-Skala 0) fehlt er ganz. Unter einer Session oder Meditation im Vollbild (`overlayOpen`; die Seite bleibt darunter komponiert) fehlt er ebenfalls und seine Bildschleife steht, sonst hielte er die ganze Meditation lang die volle Bildrate; danach beginnt er neu.
- **TalkBack:** Die Kurve ist ein Knoten „Atemkurve: Einatmen 4 Sekunden, Halten voll 7 Sekunden, Ausatmen 8 Sekunden“ (Wim Hof: „Atemkurve zu Beginn jeder Runde: …“), ohne Live-Region; die Zeile darunter ist für TalkBack unsichtbar.

### <a id="rhythmuskurve"></a>Anatomie der Rhythmuskurve

```
 Familie · [Studienlage] [⚠ Chip]
 GapSmall · Kurzbeschreibung bodyMedium
 GapSmall
  ╱‾‾‾‾‾‾‾‾‾╲            ← RhythmCurveHeight 56, volle Breite, Strich 2: Ein secondary, Halten gestrichelt, Aus BreathExhale
 ●            ╲_____       ← Punkt 8 läuft endlos im Takt der Übung, in onSurface (weiß), ohne Farbwechsel; fehlt bei Animator-Skala 0 und unter einem Vollbild-Overlay
 GapTiny · Einatmen 4 s · Halten voll 7 s · Ausatmen 8 s   ← HintText, für TalkBack unsichtbar
 GapSmall · [ca. 4 min] [ruhig] · ⚠-Zeile · Expander
```

- Eine Zeile des Kopfblocks, gleich nach der Kurzbeschreibung und vor Dauer und Charakter – dieselbe Reihenfolge wie die Metazeile der Karte (Takt · Dauer); Abstände `GapSmall` wie zwischen den anderen Zeilen des Kopfblocks, Kurve → Zeile `GapTiny` wie Rhythmusbild → Takt der Atemlehre. Keine Füllung, keine Griffe, keine Zeitleiste.
- **Prüfung:** `ScreenshotTest` (`08_detail_*`: `WORTBRUCH`, `ABGESCHNITTEN`); manuell R-A11Y (ein Knoten mit den Phasen in Worten).

## <a id="muster-verwalten"></a>Muster verwalten: Löschen, Duplizieren, vorherige Fassung

Nur bei gespeicherten und eigenen Mustern (`muster-<id>`; nicht beim Muster des Tages), Eigentümer 2026-11-07:

- **Löschen** im Kopf rechts vom Stift, wie auf der Karte in „Eigene Kreationen“ (`ConfirmIconButton`, zerstörend außen, zweistufig nach MUSTER-05: „Muster <Name> löschen“ → „‚<Name>‘ wirklich löschen?“). Danach geht die Seite zurück (das Muster fehlt, `onMissing`); Anpassungen und Sicherheits-Bestätigungen des Musters fallen mit weg. Seit der Muster-Editor nicht mehr löscht (MUSTER-14), ist das der Weg von der Detailseite aus.
- **Am Ende des Inhalts** (nach den Expandern, `SectionGap` darüber) zwei gleichrangige umrandete Knöpfe (`AppOutlinedButton` in `AdaptiveButtonRow`, wie „Exportieren · Importieren“; passen sie nicht nebeneinander, stehen sie untereinander in voller Breite, nie im Wort umbrochen):
  - **„Duplizieren“** (TalkBack „Muster <Name> duplizieren“) legt eine Kopie als eigenes Muster an – dieselbe Folge, die Dauer, die die Seite zeigt, Name „<Name> (Kopie)“ (gekürzt wird der Name davor, höchstens 80 Zeichen), ohne vorherige Fassung, Anpassungen und Bestätigungen – und öffnet die **Detailseite der Kopie** darüber. Nicht den Editor: Die Kopie zeigt sich so sofort als eigenes Muster mit eigenem Namen, Zurück führt zum Original; wer sie umbauen will, tippt ihren Stift (ein Tipp mehr). Öffnete die Kopie im Editor, sähe sie aus wie das Original, und Zurück landete ohne Hinweis auf dessen Seite.
  - **„Vorherige Fassung wiederherstellen“** nur, wenn es eine gibt und sie vom gespeicherten Stand abweicht (`SavedPattern.canRestore`). Ein Tipp tauscht Stand und vorherige Fassung (`restorePrevious`) – der Knopf bleibt also stehen und holt mit einem weiteren Tipp den Stand von eben zurück; Anpassungen der Detailseite fallen weg wie nach dem Bearbeiten, eine dort gewählte Dauer wandert vorher in den abgelegten Stand (sonst ginge sie verloren), „Danach Stille“ bleibt. Keine Nachfrage (umkehrbar), kein schwebender Hinweis: Kurve, Name und Dauer der Seite ändern sich sichtbar, der Knopf trägt danach den Zustand „wiederhergestellt“ und sagt ihn einmal an (MUSTER-01, A11Y-04).
- Nicht gewählt: beides als Icons im Kopf (kein passendes Zeichen in `material-icons-core`, der Kopf trägt schon Stift und Löschen), in der Startleiste (dort steht nur „Anpassen ›“ über dem Start, MUSTER-01), als Menü (gibt es sonst nirgends).

## Anpassen und Start (unten)

Gepinnt als `StartBar` (dasselbe Bauteil und dasselbe Blatt `AdjustSheet` wie im Muster-Editor, dort ohne „Phasen anpassen“; knapp in der Höhe eine Zeile: „10 min ›“ neben dem Start, Ansage wie die lange Zeile), nur bei getakteten Übungen: oben die Zeile „Anpassen · 10 min ›“, darunter der `StartSplitButton` („Starten · ca. 10 min“, Reset nach einer Anpassung). Die Anpassung hat genau einen Ort, das Blatt; am Ende des scrollenden Inhalts steht keine Karte mehr. Programme ohne getakteten Ablauf (`guided = false`) haben weder Leiste noch Blatt, nur den Hinweis am Ende des Inhalts.

**Zeile „Anpassen ›“** (in `StartBar`): `SectionHeader` mit `onClick` wie „Klang & Stimme“ in der Meditation ([meditation.md](meditation.md)), seit 2026-10-30 möglichst einzeilig (Eigentümer: quer und bei großer Schrift mehr Inhalt): Titel `titleLarge` mit dem Status dahinter (`status`, klein über `smallStatus` in `labelMedium` wie „Ablauf · 4 von 12 Phasen“), „Anpassen · 10 min“ bzw. „Anpassen · 4 Runden“, mit Stille danach „Anpassen · 4 min + 5 min Stille“ (TalkBack „4 Minuten, danach 5 Minuten Stille“), nach einer Anpassung „Anpassen · 6 Runden · angepasst“ (`SessionAdjustState.modified`), rechts `ForwardChevron`. Der Start zählt die Stille mit: „Starten · ca. 9 min“ ist die ganze Zeit. Klein passt der Status hoch bei 360 dp und Schrift 1,0 auch angepasst dahinter (in `titleLarge` rutschte „· 6 Runden · angepasst“ schon dort darunter); bei großer Schrift rutscht er laut `SectionHeader` darunter (ohne führenden Punkt), dann nicht höher als der frühere Teaser. Die ganze Zeile ist der Button (≥ 48 dp); TalkBack liest sie als eine Schaltfläche „Anpassen, 6 Runden, angepasst“ bzw. „Anpassen, 10 Minuten“ (Minuten ausgeschrieben über `statusDescription`, A11Y-06) mit der Aktion „Anpassen öffnen“. Keine eigene Live-Region: Den neuen Wert sagt der Stepper im Blatt an, das Zurücksetzen der Start-Knopf (Fokus auf Start). Sie bleibt `titleLarge`, obwohl sie in der Leiste steht: Jeder Kopf, der ein Blatt öffnet, hat diese eine Kopf-Art („Klang & Stimme“, „Muster des Tages ›“), und einzeilig spart `titleMedium` bei Schrift 1,0 nichts – die Zeile steht ohnehin auf der Mindest-Tippfläche 48 dp (Zeile 28 + 2 × 8 Polster = 44 < 48); erst bei großer Schrift wären es wenige dp. Klein ist nur der Status. Die Tippfläche beginnt direkt am Rand der Leiste (`SectionHeader` mit `top = 0`): Über ihr steht nur der Leistenrand `ListGap`, wie unter dem Start – nicht noch der `GapSmall`, den ein tippbarer Kopf sonst über sich hat.

**Blatt „Anpassen“** (`AdjustSheet`, MUSTER-11): Gerüst `AppBottomSheet` (Anatomie „Bottom Sheet“, §4.5) – ganz geöffnet, eigener stummer Griff, Titel als `SectionHeader` mit `top = 0`, Kopf → Inhalt `HeaderGap`, TalkBack beginnt beim Titel, der Inhalt scrollt bei großer Schrift. Darin die `SessionAdjustControls` direkt auf dem Blatt, ohne Karte und Trenner, Labels an der Textkante des Titels: Dauer- bzw. Runden-Stepper („Dauer“ mit „10 min“ am Wert), mit `GapSmall` darunter der Stepper **„Danach Stille“** (Eigentümer 2026-11-24; „Aus“ ganz unten, sonst 1–60 min wie der Zeitring, gesprochen „Danach Stille: Aus“ bzw. „5 Minuten“; nicht beim Atmen im Gehen, `Exercise.silenceAfterAllowed = false`), bei eingebauten Übungen und beim Muster des Tages mit `GapSmall` darunter der Aufklapper „Phasen anpassen“ (`DisclosureToggle` in `onSurface`, Caret gedimmt; kein Pink, Aufklappen ist keine Aktion) mit den Phasen-Steppern „Einatmen“, „Halten“, „Ausatmen“ (Einheit am Wert: „5 s“; jede Zeile 48 dp wie der Dauer-Stepper, untereinander und zum Aufklapper `GapSmall`); zugeklappt nach einer Änderung mit „· angepasst“ dahinter (bei großer Schrift darunter), ohne Platzhalter, weil er sich nur beim Zuklappen selbst ändert; gespeicherte und eigene Muster nur die Dauer (Phasen ändert der Stift im Editor, MUSTER-10). Jede Änderung gilt sofort und wird wie bisher gespeichert (`persistAdjustments`), ein Bestätigen gibt es nicht. „Danach Stille“ hat keine Vorgabe aus der Übung, sondern aus den Einstellungen: aus, wenn „Danach in die Stille“ aus ist, sonst die Dauer des Tabs Meditation (bei offener Sitzung ∞ die zuletzt gewählte feste Dauer, Standard 10 min; die Stille nach einer Übung ist immer eine feste Zeit). Gespeichert wird nur eine abweichende Wahl (`IntervalOverrides.silence`, DataStore `iv_<id>_still`); ohne sie folgt die Zeile der Einstellung. Der Reset am Start nimmt sie mit zurück. Gestartet wird mit dem, was die Leiste zeigt (`SessionConfig.silenceMinutes`), siehe [session.md](session.md#danach-in-die-stille). Schließen per Wischen, Tipp daneben oder Zurück; offen überlebt das Blatt Drehen (`rememberSaveable`, wie der Aufklapper der Phasen). Der Reset bleibt am `StartSplitButton`.

### <a id="anatomie-leiste"></a>Anatomie der Leiste

```
 ┌ PinnedActionBar surface · Elevation 3 · Rand ScreenPadding × ListGap ─────────────────┐
 │ Anpassen · 4 Runden               titleLarge, Status labelMedium  ›   ← Editor: Dauer · 5 min ›│
 │ knapp in der Höhe (360 × 640 bei Schrift 1,3, quer): 4 Runden ›  [ Starten … | ↺ ]        │
 │ (Status passt nicht dahinter → darunter)   SectionHeader(onClick, top = 0), Zeile ≥ 48 dp │
 │ [ Starten · ca. 5 min ····· füllt den Rest ·····] ListGap [↻ 40]   (Reset nur bei Abweichung)│
 └──────────────────────────────────────────────────────────────────────────────────────────┘
```

- Detailseite: Über dem Start steht genau eine Zeile „Anpassen ›“ – ein `SectionHeader` mit `onClick` und Status statt Teaser („· 10 min“, „· 4 Runden“, „· 4 min + 5 min Stille“; „angepasst“ seit 2026-11-26 nur über den Reset und in der Ansage; klein über `smallStatus`, gesprochen über `statusDescription` ausgeschrieben), möglichst einzeilig, damit quer und bei großer Schrift Inhalt bleibt – passt der Status nicht dahinter, steht er darunter; dieselbe Kopf-Art wie „Klang & Stimme“; sie öffnet das Blatt „Anpassen“ (MUSTER-11, [STYLEGUIDE §4.5](../STYLEGUIDE.md#anatomie) „Bottom Sheet“). Ihre Tippfläche beginnt direkt am Leistenrand (`top = 0`: oben wie unten am Start steht nur `ListGap`, kein zweiter `GapSmall`) und schließt ohne Lücke an die des Starts an, keine weitere Zeile in der Leiste.
- In der Tiefe schwebt über der Leiste mittig der Griff der Tab-Leiste (Anatomie „Tab-Leiste“, [STYLEGUIDE §4.5](../STYLEGUIDE.md#anatomie); [navigation.md](navigation.md)): Seine Tippfläche endet auf der Oberkante, die von „Anpassen ›“ beginnt `ListGap` darunter – kein zweiter Pfeil, nichts überlappt. Wischen nach oben auf der Leiste öffnet die Tab-Leiste; Tipps bleiben Tipps.

**Platz:** Der feste Rahmen wächst nur um die Zeile – einzeilig bei Schrift 1,0 um 48 dp (mit Teaser 76 dp, mit doppeltem Rand über der Tippfläche bis 2026-10-30 56 dp). Die Tabellen unten sind mit dem doppelten Rand gemessen; ohne ihn bleiben überall 8 dp mehr Inhalt. Quer bleibt dem scrollenden Inhalt zwischen Kopf und Leiste (`SICHT` der Szene `08_detail_quer`, gemessen im App-Rahmen: Statusleiste 24 dp, 3-Tasten-Navigation unten 48 dp, ungünstiger Fall):

| Quer | Schrift | vorher (Titel + Teaser) | nachher (eine Zeile) |
|---|---|---|---|
| 360 dp hoch | 1,0 | 84 dp | 104 dp |
| 360 dp hoch | 2,0 | 46 dp | 86 dp |
| A54 (384 dp) | 1,0 | 108 dp | 128 dp |
| A54 (384 dp) | 1,1 | 105 dp | 128 dp |
| A54 (384 dp) | 2,0 | 70 dp | 110 dp |

Bei 2,0 fast doppelt so viel wie vorher, gut zwei Textzeilen statt einer. Abgeschnitten wird nichts, der Inhalt scrollt. Die Szene prüft im Test nur 360 dp bei 2,0; die übrigen Werte sind einmalig mit erweiterter Matrix gemessen (2026-10-30), noch mit dem Status in `titleLarge`. Der kleine Status ändert quer nichts: Bei 360 dp und 2,0 waren es mit ihm noch 86 dp, ohne doppelten Rand sind es 94 dp (nachgemessen 2026-10-30); bei 1,0 passte er schon groß dahinter.

Hoch (360 × 640 im App-Rahmen ohne Tab-Leiste, gleiche Messung, einmalig 2026-10-30): „Status groß“ ist die erste einzeilige Fassung mit dem Status in `titleLarge`, „Status klein“ die heutige mit `smallStatus`. 4-7-8 angepasst ist der längste Status („· 6 Runden · angepasst“), Resonanz unangepasst der kurze („· 10 min“):

| Hoch, 360 dp | Schrift | vorher (Titel + Teaser) | Status groß | Status klein |
|---|---|---|---|---|
| 4-7-8 angepasst | 1,0 | 364 dp | 360 dp | 384 dp |
| 4-7-8 angepasst | 2,0 | 288 dp | 238 dp | 296 dp |
| Resonanz | 1,0 | 364 dp | 384 dp | 384 dp |
| Resonanz | 2,0 | 326 dp | 366 dp | 366 dp |

Groß rutschte der lange Status hoch schon bei 1,0 unter den Titel und brach bei 2,0 an den Punkten in weitere Zeilen in Titelgröße – 50 dp weniger als mit Teaser. Klein steht er bei 1,0 dahinter und kostet bei 2,0 darunter weniger als der Teaser.

**Prüfung:** `ScreenshotTest` – `08_detail_*` (jede Seite mit aufgeklapptem „Was passiert“, mit Lehre in der Sicht „Lehre“; 4-7-8 mit gespeicherter Anpassung; `08_detail_eigenes_muster_intensiv` mit Löschen, Duplizieren und Wiederherstellen), `08_detail_quer` (4-7-8 quer im App-Rahmen ohne Tab-Leiste, 360 dp hoch, Schrift 2,0; misst die sichtbare Höhe als `SICHT`, 2026-11-26: 155 dp, vorher 94) und `08_detail_anpassen_offen` (Blatt offen mit Phasen, ganzer Bildschirm, Schrift 1,0 und 2,0; die Zeile ist eine Schaltfläche „Anpassen, 6 Runden, angepasst“ mit „Anpassen öffnen“); Gates `WORTBRUCH`, `ABGESCHNITTEN`, `TIPPFLAECHE`, `BESCHNITTEN`, `ANATOMIE`. Manuell R-A11Y: Fokus beim Öffnen auf dem Titel, Zurück schließt.
