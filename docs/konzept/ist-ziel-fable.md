# Atemkraft – Ist, Ziel und Weg (unabhängige Prüfung)

Stand: 2026-12-01 · geprüft: `main` 7ccb35f (v2.11.0), nur gelesen · Status: **Bericht**, keine Entscheidung.
Eine zweite Prüfung läuft getrennt; dieser Bericht kennt sie nicht.

**Grundlage.** Code unter `app/src/main/java/app/atemkraft/` (unten `…/`), `res/values/strings.xml` (unten `strings:Zeile`),
`docs/spec/`, 51 Ist-Bilder (`scratchpad/v2/ist-crops/`, unten nur der Dateiname), Vision
([vision.md](vision.md)), Brief und 30 Konzept-Tafeln „Atemraum“ (`scratchpad/richtungen/RN/`, unten `RN-n`),
[gesamtkonzept.md](gesamtkonzept.md), [VORGEHEN.md](../VORGEHEN.md).

**Methode.** Cognitive Walkthrough von 15 Aufgaben im Code (Abschnitt 2), heuristische Prüfung je Seite nach Nielsen,
WCAG 2.2 AA und Material 3 / Android Core App Quality (Abschnitt 3), Abgleich jedes Befunds mit dem Ziel (Abschnitt 4),
Kritik des Ziels (Abschnitt 5), Vorgehen (Abschnitt 6).

**Grenzen – bitte mitlesen.**

- Nichts wurde auf einem Gerät ausgeführt. TalkBack, Switch Access, echte Töne, Vibration und Sperrbildschirm sind aus dem
  Code abgeleitet. Was nur aus Android-Verhalten folgt, trägt **[vermutet]**.
- Spalte „Gepr.“: **✔** = Stelle von mir selbst im Code oder Bild nachgelesen; **H** = aus zwei Hilfsdurchgängen
  (Abläufe/System; Meins/Editor/Einstellungen) mit Datei:Zeile übernommen, nur stichprobenweise gegengelesen. Die drei
  Befunde mit Schwere „hoch“ aus den Hilfsdurchgängen sind alle ✔.
- Querformat und Schrift 2,0 sind nur an drei Bildern (`fs200_*.jpg`) gesehen, nicht gemessen.
- Von den geplanten Tafeln RN-1 … RN-42 lagen 30 vor; RN-14 … RN-22, RN-29 … RN-31, RN-41, RN-42 fehlten noch
  (Suche, allgemeine Tafel, Anpassen, Sicherheitsdialog, Countdown, Pause, offenes Halten, aktivierend, minimiert,
  Logbuch, Schrift 2,0, Leer/Fehler). Die Kritik in Abschnitt 5 gilt für das Gezeichnete.

Schwere: **hoch** = Aufgabe scheitert, Daten gehen verloren oder ein Leitsatz der Vision wird verfehlt ·
**mittel** = Umweg, Irrtum oder Ausschluss einer Gruppe · **niedrig** = Reibung.

---

## 1. Ist-Stand in Kürze

### 1.1 Aufbau

| Ebene | Was | Beleg |
|---|---|---|
| Schale | Vier Tabs: **Atmen** (Start), **Meins**, **Meditation**, **Lernen**; je Tab ein eigener Stapel; quer eine Rail | `…/ui/navigation/Routes.kt`, `…/ui/navigation/TopTab.kt:25`, `…/ui/navigation/TabNavigation.kt:31-37` |
| Push-Seiten | Detail, Muster-Editor, Einstellungen, Stimmen, Logbuch, Begriffe, Kreationen, Tut mir gut, Yoga-Lehre, Über; „Programme“ ohne Einstieg; Atemlehre/Pranayama nur im Debug-Build | `…/AppNavGraph.kt:293-444` |
| Tab-Leiste in der Tiefe | steht ab Werk offen, einklappbar über Griff oder Wischen | `…/ui/navigation/TabBarState.kt:33-40`, `08_detail_tiefe.jpg` |
| Ablauf | Vollbild-Overlay über allem (Atem-Session, Meditation), minimierbar zur Mini-Leiste; Foreground-Service mit Benachrichtigung | `…/PlaybackHost.kt:265`, `…/playback/PlaybackService.kt:326-331` |
| Blätter | Muster des Tages, Anpassen, Klang & Stimme, Studienlage, Begriff, Logbuch-Eintrag, Startpunkt | `…/ui/components/AppBottomSheet.kt` |
| Inhalt | 20 Übungen (17 mit Takt, 3 Gewohnheiten, 2 intensiv), 7 Anlässe, 3 Filter, Muster des Tages, eigene Muster, 31 Begriffe | `…/data/BuiltInExercises.kt`, `…/data/Situations.kt:42-164` |

### 1.2 Wie eine Person heute durch die App geht

1. **Öffnen** landet auf einem Katalog: Suchfeld, 7 Anlass-Chips, „Muster des Tages“, 3 Filter, dann 20 Karten in 4 Familien
   (`01_atmen.jpg`). Der erste Bildschirm zeigt rund 15 antippbare Elemente und keine Übung, die sofort startet.
2. **Jede Übung** führt über ihre Detailseite; dort unten fest „Anpassen ›“ und „Starten · ca. X min“ (`08_detail_tiefe.jpg`).
3. **Die Session** ist ein eigener, ruhiger Raum mit Kreis, Phasenwort und Sekunden; danach Nachklang, „✓ Geschafft“,
   Befinden, „Nochmal | Ende“ (`09_session_*.jpg`).
4. **Stille** ist ein eigener Tab mit Zeitring und Blatt „Klang & Stimme“; „Atmen mündet in Stille“ gibt es, aber als
   Option an drei Orten, ab Werk aus (`…/data/SettingsModels.kt:81`).
5. **Persönliches** (Verlauf, Tut mir gut, eigene Muster) liegt im Tab „Meins“, **Verstehen** teils auf der Detailseite
   („Was passiert“, Quellen, Studienlage-Blatt), teils im Tab „Lernen“.

Was gut ist und beim Neubau nicht verloren gehen darf: der gepinnte Start, die Trennung Studienlage/Lehre, der
Sicherheitsdialog ohne Umgehung, der Import mit Vorschau, Gesten mit Knopf-Alternative im Editor, die ehrlichen
Leerzustände der Suche („keine Beschwerden“, `strings:130`), Kontraste (Text ≥ 5,0:1, eigene Rechnung aus
`…/ui/theme/Color.kt`).

---

## 2. Cognitive Walkthrough

Tipps zählen ab geöffneter App auf dem Tab „Atmen“; Systemdialoge und Tippen von Text zählen extra.

| # | Aufgabe | Weg heute | Tipps | Sackgassen und Brüche | Beleg | Gepr. |
|---|---|---|---|---|---|---|
| W1 | Erstes Öffnen → erste Übung | Karte „Neu hier?“ → Link „Resonanz-Atmung ›“ → Detail (3 min) → „Starten“ → 3 s Countdown | 2 | Die Karte erscheint einen Augenblick verzögert (Layout-Sprung). Nur der Link „Resonanz-Atmung ›“ ist tippbar, die Karte selbst nicht; gestartet wird erst auf der Detailseite. Gesundheitshinweis ohne Bestätigung. Ohne Karte: Karte → Starten = 2, aber vorher Wahl aus 20. | `…/AppNavGraph.kt:136, 205`, `01_atmen_willkommen.jpg` | ✔ |
| W2 | „Ich bin angespannt“ → Übung | Chip „Stress“ → Karte → „Starten“; oder Wort tippen → Karte → „Starten“ | 3 (oder 3 + Tippen) | „angespannt“ steht nicht als Chip da; man muss es „Stress“ zuordnen oder tippen. Die 7 Chips mischen Gefühl (Erschöpft), Symptom (Kurzatmig), Ziel (Schlafen, Fokus, Wach) und ein Bild (Ankommen). Treffer sind wieder Karten, kein Start. | `…/data/Situations.kt:44-58`, `01_atmen_suche_treffer.jpg` | ✔ |
| W3 | Übung → Stille → Befinden | Detail → „Anpassen ›“ → „Danach Stille“ + → schließen → „Starten“; am Ende Gong, Blende in die Stille, End-Gong, Befinden | 5 beim ersten Mal, danach 2 | „Danach Stille“ ist ab Werk aus und an drei Orten einstellbar (Einstellungen, Anpassen, Icon im Overlay). Das Overlay heißt in der Stille „Meditation“, überall sonst „Stille“. Nach aktivierender Übung + Stille fragt die ruhige Reihe. | `…/ui/meditation/MeditationOverlay.kt:106, 190`, `strings:429, 467`, `…/playback/MeditationController.kt:530` | ✔ / H |
| W4 | Meditation mit Gong und Body-Scan | Tab Meditation → Zeile „direkt still ›“ → Gong „alle 15 min“ → Anleitung „Body-Scan“ → ✕ → „Starten“ | 6 | Der Einstieg ins Blatt „Klang & Stimme“ heißt „direkt still ›“ – das Wort beschreibt „Vorher atmen“, nicht Klang. In „Anleitung“ heißt eine Option „Stille“ (gemeint: gesprochene Sätze). | `03_meditation_fein.jpg`, `strings:827, 833` | ✔ |
| W5 | Stimme laden | Meditation → Zahnrad → Zeile „Stimme …“ → „Laden“ → „Wählen“ | 4 + Scrollen | „Stimme laden ›“ im Blatt erscheint nur, wenn das Gerät kein Deutsch spricht. Die Stimme gilt auch für „Phasen ansagen“ der Atemübung, steht aber unter „Meditation“. Geladen heißt nicht gewählt. Abwählen geht nur durch Löschen. | `…/ui/meditation/SoundSheet.kt:97-99`, `…/ui/settings/SettingsVoices.kt:191-201` | ✔ / H |
| W6 | Eigenes Muster anlegen | Meins → „+ Neu“ → formen → Diskette | 3–4 | **Sind beide Sammlungen leer, ist „+ Neu“ nicht erreichbar** (F-02). Zweiter Einstieg über „Muster des Tages › Selbst gestalten“ beginnt mit anderem Inhalt. | `…/ui/own/OwnCollections.kt:93` | ✔ |
| W7 | … wiederfinden und starten | Meins → (Reiter „Eigene Kreationen“) → Karte → „Starten“ | 3–4 | Der gemerkte Reiter entscheidet, ob das Muster zu sehen ist. | `…/data/SettingsRepository.kt:231-234` | H |
| W8 | Muster des Tages | Zeile → Blatt → Karte → Detail → „Starten“ | 3 | Kein Start im Blatt; die Karte zeigt nicht, dass sie antippbar ist. Kein Satz, woher das Muster kommt. ◉ heißt hier „speichern“, sonst „Tut mir gut“ (F-03). | `01_atmen_tagesmuster_offen.jpg`, `…/ui/home/DailyPatternSheet.kt:150-159` | ✔ |
| W9 | Studienlage und Lehre einer Übung verstehen | Karte → Detail: Chip „in Studien geprüft“ antippen (Blatt) bzw. „Was passiert“ aufklappen, Umschalter Körper/Lehre, „Quellen“ | 2–4 | Der Studienlage-Chip sieht aus wie ein Etikett, nicht wie ein Knopf. Die Erklärtexte tragen Fachwörter (F-10). Lehre liegt zusätzlich im Tab Lernen › Yoga-Lehre – zwei Orte. | `…/ui/detail/ExerciseDetailScreen.kt:243-250`, `…/data/BuiltInExercises.kt:141-146` | ✔ |
| W10 | Logbuch, Befinden nachtragen | Meins → „Logbuch ›“ → Stift → Wort | 4 | Einziger Einstieg; ohne Sitzung fehlt er. Anklickbare und nicht anklickbare Zeilen sehen gleich aus. Verweis auf eine Gruppe „Daten“, die es nicht gibt (F-17). | `strings:499`, `…/ui/log/LogbookScreen.kt:157`, `04_logbuch.jpg` | ✔ / H |
| W11 | Erinnerung → Übung | Tipp auf „Zeit für ein paar Atemzüge?“ → Detailseite der zuletzt geübten Übung → „Starten“ | 2 | Wer nur meditiert oder nur das Tagesmuster übt, landet kommentarlos auf „Atmen“. Der Tipp baut die Aufgabe neu auf: offener Editor-Entwurf weg **[vermutet]**. Die Erinnerung kann in eine laufende Stille fallen. | `…/playback/ReminderJobService.kt:52-54, 89-91`, `…/AppShortcuts.kt:59` | H |
| W12 | Sperrbildschirm → zurück | Ablauf, Ton, Vibration laufen weiter; Benachrichtigung mit Pause/Beenden; nach Entsperren dieselbe Ansicht | 0 | Ohne Benachrichtigungs-Erlaubnis keine Steuerung außerhalb der App – das gilt immer in der ersten Sitzung. Offenes Halten (Wim Hof) lässt sich gesperrt nur beenden, nicht fortsetzen. | `…/PlaybackHost.kt:395-416`, `…/playback/PlaybackService.kt:217` | H |
| W13 | Sicherung | Zahnrad → ganz nach unten → „Exportieren“ → Systemdialog | 3 + Scrollen | Der Knopf heißt nach Erfolg „✓ Gesichert“ und nennt seine Aktion nicht mehr. Import: Vorschau, führt zusammen – gut. | `…/ui/settings/PatternTransfer.kt:74-83`, `strings:694` | H |
| W14 | Intensive Übung | Chip „Wach“ → Abschnitt „Kräftig“ → Wim Hof → „Starten“ → Dialog „Intensive Übung“ → „Verstanden, starten“ | 4 | Kein Weg am Dialog vorbei gefunden (gut). Ab Werk bei jedem Start – Gewöhnung. Im offenen Halten ist die Aufforderung nur sichtbar. | `…/data/SettingsModels.kt:34-43`, `09_session_warten.jpg` | H |
| W15 | Minimieren und zurück; Zurück überall | Zurück oder ˅ minimiert; Mini-Leiste über der Tab-Leiste öffnet wieder | 1 | Mini-Leiste kann nur öffnen. Im Nachklang wirkt Zurück wie „Ende“ und überspringt Befinden. „Beenden“ und „Von vorne“ wirken sofort. **Re-Tap auf den markierten Tab räumt den Editor am Dialog vorbei** (F-01). | `…/ui/session/SessionOverlay.kt:37`, `…/ui/navigation/TabNavigation.kt:19` | ✔ |

**Lesart.** Der kürzeste Weg zum ersten Atemzug ist heute 2 Tipps – aber erst nach einer Wahl. Was die Vision vorn
verlangt (sofort atmen, Atmen mündet in Stille, nach Gefühl wählen) ist vorhanden, liegt aber hinter Katalog, Detailseite
und einer abgeschalteten Option. Was selten ist (eigenes Muster, Filter, Tagesmuster) steht auf dem ersten Bildschirm.

---

## 3. Befunde je Seite

„Ziel“ = was die Richtung „Atemraum“ damit macht: **löst** · **teils** · **offen** (nicht gezeichnet oder nicht
adressiert) · **bleibt** (Fehler wandert mit).

### 3.1 Schale, Navigation, Zurück

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-01 | **Entwurf im Editor geht ohne Nachfrage verloren:** Tipp auf den schon markierten Tab ruft `popBackStack` – der `BackHandler` des Editors („Muster speichern?“) greift nur bei System-Zurück. Dasselbe bei Shortcut und Erinnerung (`CLEAR_TASK`). | `…/ui/navigation/TabNavigation.kt:19` `if (selected && popBackStack(route, inclusive = false)) return`; `…/ui/patterns/PatternEditorScreen.kt:152`; Leiste offen: `TabBarState.kt:33-40` | Ein Tipp neben „Starten“ löscht ein neues, ungespeichertes Muster. Genau davor warnt der Dialog. | **hoch** | ✔ | teils: keine Tabs mehr; Erinnerung/Shortcut bleiben – Regel „Entwurf überlebt“ fehlt |
| F-04 | **Startseite ist ein Katalog:** rund 15 Tippziele vor der ersten Karte, keine Übung startet von dort; jede führt über die Detailseite. | `01_atmen.jpg`; `…/ui/home/HomeScreen.kt:214-342` | Wahl vor dem ersten Atemzug (Hick). Verfehlt Säule „atmen“ der Vision. | **hoch** | ✔ | **löst** (RN-1) |
| F-18 | Tab „Meins“ trägt das Personen-Symbol; die App hat kein Konto. | `…/ui/navigation/TopTab.kt:25` `Icons.Filled.Person` | Erwartung „Profil/Anmelden“. | niedrig | ✔ | löst |
| F-19 | Route „Programme & Gewohnheiten“ ist gebaut, aber von nirgends erreichbar. | `…/AppNavGraph.kt:436`; kein `navigate(ProgramsRoute)` im Code | Toter Code, Pflegeaufwand. | niedrig | ✔ | löst (Neubau) |
| F-20 | „Lernen“ und Detailseite erklären dasselbe an zwei Orten (Körper/Lehre-Umschalter in „Ein Atemzug“ und in „Was passiert“; Yoga-Lehre-Seite und Lehre je Übung). | `…/ui/learn/LearnScreen.kt:119-150`; `…/ui/detail/WhatHappens.kt:72-73`; `strings:364-366, 404-406` | Zwei Wahrheiten, doppelte Pflege; wer lernt, startet nicht, wer startet, lernt nicht. | mittel | ✔ | teils: Tafel bündelt – aber Wissen, Register und Tafel überlappen neu (Z-09) |
| F-21 | Nachklang: System-Zurück wirkt wie „Ende“; Befinden und „Nochmal“ erscheinen nie. Der Tipp zum Überspringen hat keinen sichtbaren Hinweis. | `…/ui/session/SessionOverlay.kt:37`; `…/ui/session/Afterglow.kt:105, 129` | Die Rückfrage, auf der „fühlen“ beruht, fällt weg, ohne dass man es merkt. | mittel | ✔ / H | offen: RN-5 zeigt nur den Endzustand |

### 3.2 Atmen (Start), Suche, Muster des Tages

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-22 | Die 7 Anlass-Chips sind keine einheitliche Kategorie (Gefühl, Symptom, Ziel, Bild); die Frage lautet „Wie fühlst du dich?“. | `…/data/Situations.kt:44-164`; `strings:101` | „Schlafen“ ist keine Antwort auf „Wie fühlst du dich?“. | niedrig | ✔ | teils: 4 Befindens-Wörter vorn, 7 Anlässe im Register – zwei Ordnungen nebeneinander (Z-07) |
| F-23 | Englische Namen neben deutschen: „Cyclic Sighing“, „Physiological Sigh“ – beide mit fast gleichem Satz („Der Doppel-Seufzer …“). | `…/data/BuiltInExercises.kt:65-68, 96-99`; `01_atmen.jpg` | Laien können die zwei ersten Karten nicht unterscheiden. | mittel | ✔ | **bleibt** (RN-2, RN-13 tragen dieselben Namen) |
| F-03 | **◉ am Tagesmuster heißt „In ‚Meins‘ speichern“, sonst „Tut mir gut“; Abwählen löscht das gespeicherte Muster mit einem Tipp.** Überall sonst ist Löschen zweistufig. | `…/ui/home/DailyPatternSheet.kt:150-159`; `…/data/SavedPatternsRepository.kt:268-271`; `strings:170` vs. `175` | Gleiches Zeichen, anderes Ergebnis; Datenverlust samt Anpassungen. | **hoch** | ✔ | löst: RN-26 hat einen Knopf „In Meins“ mit Disketten-Symbol – Verhalten beim zweiten Tipp festlegen |
| F-24 | Blatt „Muster des Tages“ hat keinen Start; die Karte verrät nicht, dass sie zur Detailseite führt. Kein Satz zur Herkunft. | `01_atmen_tagesmuster_offen.jpg`; `strings:163` | Ein Tipp mehr; „Warum heute dieses?“ bleibt offen. | niedrig | ✔ | löst (RN-26: „Ausprobieren · 5 min“, „Zufällig erzeugt …“) |
| F-25 | Willkommenskarte verschwindet nie von selbst und verdrängt so lange die Zeile „Weiter: … ›“. | `…/ui/home/HomeScreen.kt:220-227`; einziger Aufrufer von `dismissWelcome`: ✕ | Wer das ✕ nicht tippt, bekommt den Schnellweg nie. | niedrig | ✔ | teils (RN-32 „Verstanden“) |
| F-26 | „ca. 10 min“ auf der Karte der Resonanz-Atmung; die Willkommenskarte öffnet sie mit 3 min. | `01_atmen_willkommen.jpg`; `…/AppNavGraph.kt:455` | Zwei Dauern für dieselbe Übung auf einem Bildschirm. | niedrig | ✔ | bleibt: RN-1 „10 min“, RN-32 „3 min“ |

### 3.3 Detailseite

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-10 | **Erklärtexte in Fachsprache und als Tatsache formuliert:** „verstärkt die RSA“, „mehr HF-Anteil“, „Richtung Parasympathikus“, „Hypokapnie“, „RCT“, „Der entscheidende Wirkstoff hinter der Beruhigung …“, „wirkt über den Vagus beruhigend“ (bei „kaum untersucht“). | `…/data/BuiltInExercises.kt:141-146, 176-178, 327, 651, 709`; angezeigt in `…/ui/detail/WhatHappens.kt:72-73` | Verstößt gegen Leitplanke 7 (Laiensprache). Der Mechanismus klingt belegt, wo das Etikett „kaum untersucht“ sagt. Keine Zeile trifft `config/health-claims.txt`, weil die Liste Wortlaute prüft, nicht Aussagen. | mittel | ✔ | teils: RN-3 zeigt einen kurzen Studiensatz mit Quelle – der Volltext ist noch nicht neu geschrieben |
| F-27 | Titel „4-7-8-Atmung“, Kurve „5 s · 8 s · 9 s“, Anleitung „4 s … 7 s … 8 s“ auf einem Bildschirm (nach Anpassung). | `08_detail_tiefe.jpg`; Anleitung fest: `BuiltInExercises.kt:149` | Die Seite widerspricht sich; welche Zahl gilt? | mittel | ✔ | offen (RN-16 fehlt) |
| F-28 | Studienlage-Chip ist tippbar, sieht aber aus wie die Etiketten daneben („ruhig“ ist nicht tippbar). | `…/ui/detail/ExerciseDetailScreen.kt:243-252` | Die Erklärung der Studienlage wird nicht gefunden. | niedrig | ✔ | löst (RN-3: eigener Abschnitt) |
| F-29 | Verwaltung über drei Orte: Umbenennen nur im Editor, Duplizieren und „Vorherige Fassung“ nur am Ende der Detailseite, Löschen im Kopf. | `ExerciseDetailScreen.kt:176-190, 324-327`; `…/ui/patterns/EditorName.kt:188` | Umbenennen kostet 4 Tipps und führt durch den Editor. | niedrig | ✔ / H | offen |

### 3.4 Session, Nachklang, Ende

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-05 | **Fokusverlust ist unsichtbar:** Nimmt ein Anruf oder eine andere App den Ton, schweigen Ton, Gong und Stimme; der Schalter zeigt weiter „an“, nichts pausiert. Zurück kommt der Ton erst nach Pause/Weiter. | `…/playback/SessionAudioCoordinator.kt:52`; `…/ui/components/OverlayChrome.kt:100`; `docs/spec/session.md:102` | Wer mit geschlossenen Augen atmet, verliert die Führung und weiß nicht warum (WCAG 4.1.3). | mittel–hoch | H | **verschärft**: „Beim Atmen dunkel“ macht den Ton zur einzigen Führung (Z-05) |
| F-06 | **„Beenden“ und „Von vorne“ wirken sofort**, direkt neben Pause (`09_session_einatmen.jpg`). Atem: kein Ende-Bild, kein Befinden; ab 60 s still geloggt. Meditation ab 60 s: Gong und Ende-Bild. | `…/PlaybackHost.kt:308-311`; `…/playback/BreathSessionController.kt:263-264, 521-527` | Fehltipp nicht umkehrbar; zwei Sitzungsarten, zwei Verhalten. | mittel | ✔ / H | offen: RN-4 hat gar kein „Beenden“ (Z-04) |
| F-07 | **Erlaubnis für Benachrichtigungen:** gefragt wird ohne Erklärung direkt nach dem Ende der ersten Sitzung. Ohne sie gibt es keine Steuerung auf dem Sperrbildschirm – immer in der ersten Sitzung, dauerhaft nach „Nein“. | `…/PlaybackHost.kt:395-416` | Systemdialog im Moment des Nachspürens; danach fehlt ein Hinweis, was „Nein“ kostet. | mittel | H | löst teils: RN-39 setzt einen Satz davor, „nie beim ersten Start“ |
| F-08 | **Offenes Halten:** Aufforderung nur sichtbar („Tippen, wenn du weiteratmen willst“); gesperrt gibt es weder „Weiter“ noch ein Signal, die Kopfhörer-Taste tut nichts. | `strings:513`; `…/playback/PlaybackService.kt:217` | Wim Hof mit geschlossenen Augen oder gesperrt bleibt hängen (WCAG 1.3.3). | mittel | H | offen (RN-20 fehlt) |
| F-30 | Pause ist sichtbar nur am Play-Symbol und am stehenden Kreis; das Wort „Pausiert“ gibt es nur für TalkBack und in der Mini-Leiste. | `…/ui/session/SessionScreen.kt:310-321`; `09_session_pause.jpg` | Stand und Lauf sehen bei langem Halten gleich aus. | niedrig | ✔ / H | offen (RN-19 fehlt) |
| F-13a | Kopf des Overlays nur mit Symbolen: ˅, ⏱ („Danach in die Stille“), ◉, Lautsprecher. | `…/ui/components/OverlayChrome.kt:71-104`; `09_session_einatmen.jpg` | Die Stoppuhr liest sich als Timer, nicht als „danach Stille“. | mittel | ✔ | löst: RN-4 schreibt „danach Stille“ und beschriftet die Knöpfe |
| F-11 | **Quer bei Schrift 2,0:** Der Atemkreis ist kleiner als sein eigenes Wort („Einatmen“ ragt über den Rand, die Sekunde darunter); die Detailseite zeigt nur Kopf und Teaser über der Startleiste. | `fs200_09_session_quer.jpg`, `fs200_08_detail_quer.jpg`; BACKLOG S-54 | Der Kreis führt nicht mehr; die Seite ist nicht lesbar (WCAG 1.4.4, 1.4.10). | mittel | ✔ | teils: RN-40 zeigt quer bei 1,0; RN-41 fehlt |
| F-31 | „✓ Geschafft“ als Abschluss. | `strings:514`; `…/ui/components/SessionControls.kt:300` | Leistungswort; reibt sich mit „die App bewertet nicht“. | niedrig | ✔ | löst (RN-5: „Der Gong ist verklungen.“) |
| F-32 | Bildschirm bleibt im Nachklang (18 s) und am Ende-Bild nicht wach. | `…/PlaybackHost.kt:113-117` | Bei kurzem Timeout geht der Bildschirm aus, bevor die Frage kommt **[vermutet]**. | niedrig | H | offen |
| F-33 | Schalter „Phasen ansagen“ geht an, auch wenn keine Stimme da ist; es bleibt beim Ton, ohne Hinweis. | `…/playback/SessionAudioCoordinator.kt:147`; `strings:640` | Einstellung ohne Wirkung. | niedrig | H | teils (RN-24: „jetzt die Sprachausgabe des Geräts · Stimme laden ›“) |

### 3.5 Meditation / Stille

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-09a | Dasselbe heißt „Meditation“ (Tab, Overlay, Benachrichtigung), „Stille“ (Anpassen, Logbuch „→ Stille“, Karte in Meins) und „direkt still“. | `strings:802, 206, 429, 467, 534, 827` | Wer „Danach Stille“ wählt, landet in etwas namens „Meditation“. | mittel | ✔ | löst (durchgehend „Stille“) |
| F-34 | Einstieg ins Blatt „Klang & Stimme“ heißt „direkt still ›“; Option „Stille“ unter „Anleitung“ meint gesprochene Sätze. | `03_meditation_fein.jpg`; `strings:827, 833` | Gong und Stimme werden nicht gefunden; „Anleitung: Stille“ ist ein Widerspruch. | mittel | ✔ | teils: RN-23 nennt die Zeile „Klang & Stimme“; „Anleitung: Stille“ **bleibt** (RN-24) |
| F-35 | Intervall-Gong und Ende sind nur hörbar; bei „Ton aus“, stumm oder Fokusverlust endet die Stille ohne Signal. | `…/playback/MeditationController.kt:494, 523-524` | Hörbeeinträchtigte bekommen kein Ende (WCAG 1.3.3). | mittel | H | offen: „Welle“ (Vibration) am Ende festlegen |
| F-36 | Zeit im Kreis ohne Wort, ob Rest oder verstrichen. | `10_meditation_laeuft.jpg`; `strings:444` | „7:12“ – noch oder schon? | niedrig | ✔ | löst (RN-25: „seit Beginn · nächster Gong bei …“) |

### 3.6 Meins, Logbuch, Editor

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-02 | **Leerer Zustand ohne Weg:** Sind beide Sammlungen leer, erzwingt der Code den Reiter „Tut mir gut“; der Reiter „Eigene Kreationen“ nimmt den Tipp an und schaltet nicht um; „+ Neu“ ist nicht zu erreichen. Der Kommentar daneben behauptet das Gegenteil. | `…/ui/own/OwnCollections.kt:91-93`; `13_eigene_leer.jpg` | Neue Person findet in „Meins“ keinen Editor. Ein Tipp ohne Wirkung. | **hoch** | ✔ | löst (RN-6: „+ Neues Muster“ fest) – Leerzustand RN-42 fehlt |
| F-12 | **Serie „2 Tage in Folge“** steht ab Werk im Logbuch, farbig hervorgehoben. | `…/data/SettingsRepository.kt:208` (`?: true`); `04_logbuch.jpg`; `strings:492-494` | Widerspricht Leitplanke 8 und der Vision („nie Serien“). | mittel | ✔ | löst, wenn F1 im Gesamtkonzept so entschieden wird |
| F-14a | Tagesgitter ist für TalkBack stumm; die Tageswerte sind nirgends hörbar, obwohl die Spezifikation sie verspricht. | `…/ui/log/LogHistory.kt:318`; `docs/spec/eigene-tab.md:11` | Information nur sichtbar (WCAG 1.1.1). | mittel | ✔ | offen |
| F-13b | Zweistufiges Löschen zeigt sich nur am Symbol (Papierkorb wird rot), 4 s lang, ohne Text; kein Rückgängig. | `…/ui/components/ConfirmAction.kt:31, 126-131`; `strings:189` nur als Beschreibung | Der erste Tipp wirkt wie „nichts passiert“. | mittel | H | offen |
| F-17 | Logbuch verweist auf „Einstellungen unter ‚Daten‘“; die Gruppe heißt „Logbuch & Befinden“. | `strings:499`; `…/ui/log/LogbookScreen.kt:157`; `…/ui/settings/SettingsScreen.kt:143-170` | Fehlleitung zu einer löschenden Aktion. | mittel | ✔ | löst (Neubau), wenn Texte neu geprüft werden |
| F-37 | Fehlgeschlagenes Speichern wird nur auf der Seite „Über“ gemeldet; der Editor schließt sofort. | `…/ui/about/AboutScreen.kt:89`; `…/ui/patterns/PatternEditorScreen.kt:246-250`; `strings:420` | Stiller Datenverlust, wenn es schiefgeht. | mittel | H | offen |
| F-13c | Editor-Kopf: Raster = „Startpunkt“, Diskette = „In ‚Meins‘ speichern“, beide nur Symbol. Vorlage und „Phase entfernen“ wirken sofort, bei bestehenden Mustern mit Auto-Speichern. | `…/ui/patterns/EditorRows.kt:260-261`; `…/ui/patterns/TemplateSheet.kt:52`; `14_muster_editor_auswahl.jpg` | Bedeutung nur durch Ausprobieren – und Ausprobieren überschreibt. | mittel | H | **bleibt** (RN-27 zeigt dieselben zwei Symbole) |
| F-38 | Werte-Zeile „18 s je Atemzug · 3,3/min“, „werden zu Stufen“. | `14_muster_editor_auswahl.jpg`; `strings:287, 336` | Fachsprache. | niedrig | ✔ | bleibt (RN-27: „2,5/min“) |
| F-39 | „Eigene Kreationen“ enthält gespeicherte Tagesmuster; ein Probe-Start im Editor schreibt einen Logbuch-Eintrag, der sich nie mehr öffnen lässt. | `13_eigene_kreationen_alle.jpg`; `…/AppNavGraph.kt:167` | Name passt nicht zum Inhalt; tote Einträge. | niedrig | ✔ / H | offen |

### 3.7 Einstellungen, Stimmen, Erinnerung, Über

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-15 | **Erinnerung:** Uhrzeit nur per Stepper in 15-min-Schritten (08:00 → 20:00 = 48 Tipps); nach „Nein“ bleibt der Schalter an und wirkungslos, ohne Knopf in die Android-Einstellungen; die Erinnerung prüft nicht, ob gerade eine Sitzung läuft. | `…/ui/settings/SettingsScreen.kt:321-335`; `strings:674`; `…/playback/ReminderJobService.kt:52-54` | Unverhältnismäßiger Aufwand; Ton mitten in der Stille. | mittel | H | teils: RN-34 hat „Android-Einstellungen öffnen“ – **der 15-min-Stepper bleibt** |
| F-10b | Stimmen-Liste voller Lizenzsprache („Daten CC0; Basismodell: Daten mit Forschungslizenz“, „CC BY-NC-ND 4.0“, „GitHub (sherpa-onnx)“). | `05_stimmen.jpg`; `strings:752` | Die Kriterien der Wahl (Klang, Größe) gehen unter. | mittel | ✔ | löst weitgehend (RN-33) |
| F-40 | Einstellungen: eine lange Seite; „Stimme“ unter „Meditation“, obwohl sie auch die Atemübung betrifft; „Klang / Ton / Töne / Dauerton“ für eine Sache. | `…/ui/settings/SettingsScreen.kt:150-162`; `strings:617-619, 651` | Suchen und Raten. | mittel | H | teils: RN-11 ordnet nach Fragen; wo Dauerton, Lautstärke, Nachhall, Anzeige-Schalter bleiben, ist nicht gezeichnet |
| F-41 | Datenschutzerklärung und Lizenztexte nur im Browser. | `…/ui/about/AboutScreen.kt:61`; `strings:782` | Eine App, die „offline“ verspricht, zeigt ihr Datenschutzversprechen nur online. | niedrig | H | offen (RN-36 nicht geprüft) |
| F-42 | Kein „Einstellungen zurücksetzen“, kein „alles löschen“. | Suche in `…/ui/settings/`: nur „Logbuch leeren“ | Wer neu anfangen will, muss die App-Daten in Android löschen. | niedrig | H | offen |

### 3.8 Querschnitt

| ID | Befund | Beleg | Wirkung | Schwere | Gepr. | Ziel |
|---|---|---|---|---|---|---|
| F-09b | **Begriffe:** persönlicher Bereich „Meins“ / „Eigene Kreationen“ (Code und Spezifikation „Eigene“); Muster „Kreation“ / „Muster“ / „Eigenes Muster“ / „Tagesmuster“ / „Muster 5·1·7“; Geübtes „Verlauf“ / „Logbuch“ / „Sitzung“ / „Eintrag“; „Atemkreis“ für ◉ und für den großen Kreis; „Fortsetzen“ / „Weiter“. | `strings:182, 193, 195, 238, 665, 697, 725, 204, 795, 601, 798` | Jedes zweite Wort muss neu gelernt werden (Nielsen 4). | mittel | ✔ | teils – und neue Wörter kommen dazu (Z-03) |
| F-14b | **Barrierefreiheit ist nie am Gerät geprüft:** kein TalkBack-Protokoll, obwohl die App öffentlich ist (BACKLOG S-44, seit 2026-10-30 offen). Im Code belegt: Fokus geht verloren, wo sich ein Element selbst ausblendet; Sprünge bewegen nur das Bild. | `docs/BACKLOG.md` S-44; `docs/recherche/2026-11-27-v3-pruefung.md` §1 | Alle A11Y-Regeln sind unbelegt; der Neubau startet ohne Vergleichswert. | mittel–hoch | ✔ | offen: Die Tafeln tragen aria-Namen, aber kein Fokus- und Ansage-Konzept |
| F-43 | Bewegung reduzieren: Der Atemkreis wächst unabhängig von der Animator-Skala (wesentlich, aber nirgends so festgehalten); die Skala wird einmal je Komposition gelesen. | `…/ui/components/BreathingCircle.kt:30-36`; `…/ui/theme/Motion.kt:21` | Wer Bewegung abschaltet, bekommt trotzdem die größte Bewegung der App. | niedrig | H | löst (BRIEF: Figur steht, Phase als Wort) |
| F-44 | Kein einziger Test mit Menschen (BACKLOG S-60 offen). | `docs/BACKLOG.md` S-60 | Alle Zielwerte sind Annahmen. | mittel | ✔ | offen – siehe Abschnitt 6 |

### 3.9 Geprüft und in Ordnung

- **Wirkversprechen:** In `strings.xml` und den Übungstexten keine Zeile gefunden, die ein Muster aus
  `config/health-claims.txt` trifft; Wirkung steht als Studienaussage mit Quelle. Schwachstelle ist die Fachsprache und
  der Tatsachen-Ton der Mechanismen (F-10), nicht ein Heilversprechen.
- **Kontrast heute:** Fließtext 10,0:1, sekundär 7,9:1, tertiär 5,3:1 auf dem Grund; gewähltes Segment 4,6:1 (eigene
  Rechnung nach WCAG aus `Color.kt`).
- **Gesten:** Kurve ziehen, Karten wischen, Blatt wischen haben je eine Alternative ohne Geste (WCAG 2.5.7).
- **Sicherheit:** kein Startweg an der Sicherheitsabfrage vorbei außer „Nochmal/Von vorne“ direkt danach.
- **Suche:** kennt rund 250 Alltagswörter, sagt ehrlich „keine Beschwerden“, Notruf-Satz bei „Kurzatmig“
  (`Situations.kt:37-40`).

---

## 4. Die 15 schwersten Fehler und was das Ziel damit macht

| Rang | ID | Fehler heute | Schwere | Ziel „Atemraum“ |
|---|---|---|---|---|
| 1 | F-01 | Editor-Entwurf geht bei Tab-Re-Tap, Shortcut, Erinnerung ohne Nachfrage verloren | hoch | teils – Regel „Entwurf überlebt jeden Wechsel“ fehlt |
| 2 | F-02 | „Meins“ leer: „+ Neu“ nicht erreichbar, Reiter-Tipp ohne Wirkung | hoch | löst (Leerzustand noch zeichnen) |
| 3 | F-03 | ◉ am Tagesmuster löscht mit einem Tipp; ein Zeichen, zwei Bedeutungen | hoch | löst – zweiten Tipp festlegen |
| 4 | F-04 | Start ist ein Katalog; Wahl vor dem ersten Atemzug | hoch | **löst** (Kern der Richtung) |
| 5 | F-05 | Tonverlust unsichtbar | mittel–hoch | **verschärft** durch „Beim Atmen dunkel“ |
| 6 | F-14b | Barrierefreiheit nie am Gerät geprüft | mittel–hoch | offen |
| 7 | F-06 | „Beenden“/„Von vorne“ sofort, zwei Verhalten | mittel | offen – RN-4 hat kein Beenden |
| 8 | F-07 | Benachrichtigungs-Erlaubnis ohne Erklärung, ohne sie keine Sperrbildschirm-Steuerung | mittel | teils (RN-39) |
| 9 | F-08 | Offenes Halten nur sichtbar, gesperrt nicht fortsetzbar | mittel | offen (RN-20 fehlt) |
| 10 | F-09 | Begriffe: Meditation/Stille, Meins/Kreationen/Muster, Verlauf/Logbuch, Klang/Ton | mittel | teils – neue Wörter kommen dazu |
| 11 | F-10 | Fachsprache und Tatsachen-Ton in Erklär- und Stimmentexten; englische Übungsnamen (F-23) | mittel | teils – Namen bleiben |
| 12 | F-11 | Quer bei Schrift 2,0: Kreis kleiner als sein Wort, Detail unlesbar | mittel | offen (RN-41 fehlt) |
| 13 | F-12 | Serie „Tage in Folge“ ab Werk | mittel | löst nach Entscheidung F1 |
| 14 | F-13 | Symbole ohne Wort: ⏱, ◉, Raster, Diskette, roter Papierkorb | mittel | Session löst, Editor bleibt |
| 15 | F-15 | Erinnerung: 48 Tipps für die Uhrzeit, blockiert ohne Ausweg, fällt in laufende Stille | mittel | teils – Stepper bleibt |

**Bilanz.** Von den 15 löst die Richtung 4 klar, 6 teilweise, 4 sind offen, 1 wird schlimmer. Fehler der **Struktur**
(Start, Bündelung, Bezeichnung der Stille) löst sie gut. Fehler der **Robustheit** (Datenverlust, Tonverlust,
Sperrbildschirm, Fehlermeldung) und der **Sprache** (Fachwörter, englische Namen) löst kein Layout – sie brauchen eigene
Arbeit und wandern sonst unverändert in v3.

---

## 5. Kritik am Ziel „Atemraum“

### 5.1 Was die Richtung gut macht

| Stärke | Beleg |
|---|---|
| Ein Tipp bis zum Atmen statt Wahl + 2 Tipps | RN-1 |
| „Atmen → Stille → Nachspüren → Raum“ als ein Bogen, durchgehend „Stille“ | RN-4, RN-5, RN-25 |
| Studienlage und Lehre sichtbar getrennt (Farbe, Zeichen ◇, Wortlaut „Lehre · nicht untersucht“), Quelle mit Größe der Studien | RN-3 |
| Beschriftete Knöpfe statt Symbole in der Session; jede Geste hat einen Knopf | RN-4, Gesamtkonzept Prinzip 6 |
| Privatsphäre steht dort, wo Daten entstehen | RN-5, RN-6, RN-12 |
| Außenflächen mitgedacht (Sperrbildschirm ohne Übungsnamen, Erlaubnis nie beim ersten Start) | RN-39 |

### 5.2 Was sie neu erzeugt

| ID | Neues Problem | Beleg | Wirkung | Schwere | Vorschlag |
|---|---|---|---|---|---|
| Z-01 | **Wiederkehrende verlieren ihren Schnellweg.** Der Raum schlägt nach Tageszeit vor, nicht nach „zuletzt geübt“ oder „Tut mir gut“. Lieblingsübung heute: Meins → Karte → Starten (3) oder „Weiter: … ›“ → Starten (2). Im Ziel: Mehr → Meins → Chip → Tafel → Beginnen (5; Gesamtkonzept K6: „≤ 4“). | RN-1, RN-12, RN-6; `gesamtkonzept.md` K6, F2 | Die häufigste Person (P1, nutzt die App schon) wird langsamer; der Vorschlag ist für sie jeden Abend derselbe. | **hoch** | Vorschlag = zuerst zuletzt Geübtes oder „Tut mir gut“, dann Tageszeit; ein zweiter Vorschlag als Wischen oder Zeile |
| Z-02 | **Ein Tipp verpflichtet auf 10 min + Stille.** Dauer und „danach Stille“ lassen sich im Raum nicht ändern; „Anpassen“ liegt hinter der Tafel. Die Form füllt die Bildmitte – Fehltipps sind wahrscheinlich. | RN-1 („10 min · danach Stille“); „Anpassen“ nur in RN-3 | „Zwischen zwei Terminen“ (Vision) passt nicht zu 10 min + Stille; wer kürzer will, braucht 3–4 Tipps. | mittel | Dauer als eigene, tippbare Angabe im Raum (z. B. „10 min ›“); Countdown mit sichtbarem „Abbrechen“ |
| Z-03 | **Fünf neue Wörter:** „Raum“, „die Form“, „Unter der Form“, „Tafel“, „Wissen“ (dazu „Meins“). „Tafel“ steht als Etikett über jeder Übung. | RN-1, RN-3, RN-12; RN-NOTIZEN „Festgelegte Texte“ | Die Richtung behebt F-09 und führt eine neue eigene Sprache ein. Die Vision setzt selbst als Maß „4 von 5 finden ‚Unter der Form‘“ – ein Hinweis, dass das Wort Hilfe braucht. | mittel | Im Klicktest gegen schlichte Wörter prüfen („Was passiert dabei?“ statt „Unter der Form“; kein sichtbares „Tafel“) |
| Z-04 | **Session ohne „Beenden“.** RN-4 hat Pause, „Wo bin ich?“, „In die Stille“. Abbrechen ohne Stille ist nicht gezeichnet. Die Unterzeilen „tippen / lang drücken / nach unten“ beschreiben die Geste – auf einem Knopf liest das, als müsse man **den Knopf** lang drücken. | RN-4; aria-Namen dort | Nutzerkontrolle (Nielsen 3) fehlt im wichtigsten Bild. | mittel | „Beenden“ sichtbar (mit kurzer Rücknahme statt Dialog); Gesten-Hinweis einmalig, nicht als Dauerbeschriftung |
| Z-05 | **„Beim Atmen dunkel“ + „irgendwo tippen = Pause“.** Nach 5 s schwarz führen nur Vibration, Ton, Stimme. In RN-11 steht der Schalter auf „an“. Ein Tipp, um das Bild zurückzuholen, pausiert zugleich. Fällt der Ton aus (F-05) oder ist Vibration systemweit aus, führt nichts mehr. | RN-4 („gleich dunkel“), RN-11, BRIEF | Für Neue, Hörbeeinträchtigte und Geräte ohne brauchbare Vibration bricht die Führung weg; Taschen-Tipps pausieren. | **hoch**, falls ab Werk an; sonst mittel | Ab Werk aus; nur anbieten, wenn Ton oder Vibration wirklich aktiv sind; erster Tipp im Dunkeln zeigt nur das Bild; Tonverlust hebt das Dunkel auf |
| Z-06 | **Keine Sekunden beim Atmen** – als Grundsatz. Bei 4-7-8, Box oder offenem Halten (heute „Halten leer 23“) trägt die Zahl die Übung. | RN-NOTIZEN („keine Sekunden“); Gesamtkonzept Prinzip 2; heute Schalter `strings:442` | Halten ohne Maß macht unsicher; „nichts geht verloren“ (D01) und „keine Sekunden“ widersprechen sich. | mittel | Sekunden bleiben eine Einstellung; bei Halten zeigt die Form ein Maß (füllender Rand o. Ä.) |
| Z-07 | **Vier Befindens-Wörter ersetzen vorn sieben Anlässe und die Suche.** „Schlafen“, „Fokus“, „Kurzatmig“ (mit Notruf-Satz) liegen dann 2–3 Tipps tief; „noch nicht da“ ist erklärungsbedürftig. | RN-1; RN-13 (Anlässe und Suche unter „Alle Übungen“); `Situations.kt:37-40` | Die häufigsten Anlässe der Zielgruppe („abends im Bett“) sind keine der vier Wörter; der Sicherheitssatz zu Atemnot rutscht aus dem Blick. | mittel | Wörter im Klicktest ermitteln statt setzen; „Schlafen“ über die Tageszeit abdecken und sagen; Notruf-Satz an „angespannt“ nicht verlieren |
| Z-08 | **Neue gespeicherte Angaben:** Befinden **vorher** („Vorhin: angespannt“) und **Körperzone** („gespürt im Bauch“). Das Logbuch zeigt „vorher angespannt · danach ruhiger“. | RN-5, RN-6 | Zwei neue Felder mit Gesundheitsbezug (SEC-PRIV-04: PRIVACY.md im selben Commit). Das Paar vorher/nachher liest sich wie ein Wirkungsnachweis und rückt an „bewerten“ (Leitplanke 8). Die Frage „tippe, wo du es spürst“ sagt nicht, was „es“ ist; zwei Antwortarten in einem Bild. | mittel | Vorher-Wort nur für den Vorschlag nutzen, nicht speichern – oder bewusst entscheiden und dokumentieren; Körperzone als spätere Scheibe |
| Z-09 | **Tiefe und Doppelwege.** „Höchstens zwei Schritte“ gilt nur ab der Form. Über „Mehr“: Raum → Mehr → Alle Übungen → Tafel → Körper → Anatomie → Begriff = 6 Ebenen. „Körper“ ist erreichbar über Tafel, Wissen und das Register in „Alle Übungen“; „Alle Übungen“ über Mehr und RN-2. | RN-12, RN-13, RN-7, RN-8, RN-3 | Ohne Tabs fehlt die Antwort auf „Wo bin ich, wie komme ich in den Raum?“; mehrere Wege zum selben Ort erhöhen den Pflegeaufwand (heute F-20). | mittel | Eine Regel: ein fester „Raum“-Knopf auf jeder Seite der Tiefe; je Inhalt ein Hauptweg, die anderen als Verweis |
| Z-10 | **RN-13 „Alle Übungen“ ist die heutige Startseite, zwei Tipps tiefer** – Suche, 7 Chips, 3 Filter, Muster des Tages, Familien, Gewohnheiten, dazu neu Start-Knöpfe je Zeile. | RN-13 | Die Dichte von F-04 bleibt, nur versteckt. Start-Knopf je Zeile bei intensiven Übungen: Sicherheitsabfrage muss auch dort greifen. | mittel | Seite für P3 neu gewichten (Suche zuerst, Rest einklappbar); RN-17 an jeden Start-Knopf binden |
| Z-11 | **Farbe:** Vorsicht #FF9F80 und Akzent Glut #F5B27A sind beide warmes Orange; „intensiv“ steht neben Glut-Knöpfen. Chip-Rand #3A3442 auf #0C0A0E hat 1,6:1. | RN-stil; RN-13, RN-27; eigene Rechnung | Die Warnung hebt sich nicht mehr ab (heute Pink/Gelb gegen Violett). Ungewählte Chips sind nur am Text erkennbar (WCAG 1.4.11 verlangt 3:1 für Ränder, die das Bedienelement ausmachen). | mittel | Warnfarbe aus anderem Farbton; Chip-Fläche statt Haarlinie |
| Z-12 | **Regelwerk muss neu:** Atkinson Hyperlegible gegen Leitplanke 5 („Material-Schrift“), „Bänder statt Karten“ gegen STYLEGUIDE §4.5 und das Gate ANATOMIE, eine Akzentfarbe gegen das Farbkonzept C (Atem trägt Farbe). | BRIEF; `CLAUDE.md` Leitplanken 1, 4, 5 | Styleguide, 77 Checks und die Screenshot-Gates sind auf den alten Look gebaut; der Aufwand steht in keinem Plan. | mittel | Als eigenes Vorhaben mit Appetit führen; Tokens zuerst |
| Z-13 | „Eine Meta-Analyse fand niedrigeren Blutdruck“ steht auf der ersten Ebene der Tafel. | RN-3 | Krankheitsnaher Messwert vorn; `health-claims.txt` fängt nur „senkt (den) blutdruck“. Risiko bei der Store-Prüfung. | mittel | Auf der ersten Ebene nur Stufe + „Was untersucht wurde“; Messwerte eine Ebene tiefer; Check um Aussageform erweitern |
| Z-14 | Fünf Wörter für „starten“: „Tippen, um zu beginnen“, „Beginnen“, „Ausprobieren“, „Starten“ (Editor), „Stille beginnen“. | RN-1, RN-3, RN-26, RN-27, RN-23 | Neue Begriffsstreuung. | niedrig | ein Verb |
| Z-15 | „Meins“ trägt fünf Abschnitte (Woche, Logbuch, Tut mir gut, eigene Muster, Sichern). | RN-6 | Dieselbe Dichte wie heute. | niedrig | Sichern gehört zu Einstellungen (steht dort schon, RN-11) |

### 5.3 Was fehlt

| Lücke | Warum sie zählt |
|---|---|
| Zustände mit dem höchsten Risiko: offenes Halten (RN-20), Sicherheitsabfrage (RN-17), Pause (RN-19), minimiert ohne Tab-Leiste (RN-22), Schrift 2,0 (RN-41), Leer/Fehler (RN-42) | Genau hier liegen die heutigen Fehler F-06, F-08, F-11, F-02; RN-4 mit 52-px-Wort und drei beschrifteten Knöpfen ist bei Schrift 2,0 der kritische Fall |
| **Fehler und Ausfall als Konzept:** Tonverlust, Kopfhörer ab, Anruf, Speichern schlägt fehl, Stimme nicht geladen bei „Wo bin ich?“ | „Augen zu“ macht Ton und Vibration zur einzigen Führung – Ausfälle müssen spürbar sein |
| **Fokus- und Ansage-Konzept für TalkBack** (was wird beim Phasenwechsel gesagt, wohin geht der Fokus nach einem Blatt) | aria-Namen an Knöpfen sind noch kein Bedienkonzept; S-44 ist offen |
| **Übergang für Bestandsnutzer:** Was sieht jemand mit 40 Logbuch-Einträgen beim ersten Start von v3? Was wird aus Fortschrittsring, Sekunden, „Nächste Phase“, Nachklang, Auto-Ruhe, Dauerton, Lautstärke, Gong-Nachhall? | „Nichts geht verloren“ (D01) ist entschieden, aber nicht gezeichnet |
| Erfolgsmaße für Wiederkehrende, für Barrierefreiheit und für „Studienlage verstanden“ | Die Vision misst nur den ersten Atemzug und zwei Fundstellen |
| Abschied vom Katalog begründen: Muster des Tages und Filter liegen jetzt 3 Tipps tief | bewusste Entscheidung oder Nebenwirkung? |
| Sprache der Übungen (englische Namen, Fachtexte) | Der Brief nennt „Seufzer-Atmung“, die Tafeln zeigen „Physiological Sigh“ |

### 5.4 Urteil

Die Richtung trifft das größte strukturelle Problem (F-04) genau und ist als Leitbild tragfähig. Drei Annahmen sind aber
unbelegt und entscheiden über Erfolg oder Rückschritt: **(A1)** ein vorgeschlagener Start ist willkommener als eine Wahl –
auch am 20. Abend; **(A2)** „Mehr“ und „Unter der Form“ werden gefunden; **(A3)** Führung ohne Bild und ohne Zahl
funktioniert für Neue und für Übungen mit Halten. Keine davon ist bisher mit einem Menschen geprüft. Die Richtung wurde
aus vier Entwürfen nach Eindruck gewählt; das ist legitim für ein Leitbild, nicht für einen Neubau „alles auf einmal“.

---

## 6. Vorgehen vom Ist zum Ziel

### 6.1 Bewertung von VORGEHEN.md

| Aspekt | Urteil | Begründung |
|---|---|---|
| Tore, die nur der Eigentümer öffnet; Rollen | **gut** | verhindert, dass Agenten Entscheidungen vorwegnehmen |
| „Eine Seite ganz durch alle Phasen, dann in die Breite“ (§1) | **gut – wird aber nicht befolgt** | Es liegen 30 Tafeln in der Breite vor, keine einzige Scheibe ist gebaut oder getestet |
| Reihenfolge der Tore | **gebrochen** | G0 ist offen (Vision „Entwurf“), Personen sind „Annahmen“, P1 „Gespräche mit Nutzern“ fehlt – trotzdem läuft P3 breit, die Architektur ist entschieden (Neubau Phase 1) und die Richtung gewählt. Entweder die Tore gelten, oder sie werden ehrlich gelockert. |
| Menschen prüfen | **zu spät und zu schwach** | Klicktest erst in P3 je Seite; S-60 seit Oktober offen. Getestet werden sollten **Abläufe**, nicht Seiten, und zuerst die **heutige App** als Vergleichswert. |
| Umfang | **zu schwer für eine Person** | sechs Rahmenwerke, sechs Phasen, vier Schichten je Seite, Inventar mit 1 571 Zeilen, wöchentliche Runde. In `docs/konzept/` liegen elf Dokumente, zehn davon noch ohne Commit; getestet oder als Scheibe gebaut ist von der neuen Richtung nichts. Das Risiko ist nicht Chaos, sondern Stillstand im Papier. |
| Risiko-Ordnung | **fehlt** | Kein Schritt fragt: Welche Annahme würde die Richtung kippen, und wie prüfen wir sie am billigsten? Keine Abbruchkriterien. |
| Lieferform | **fehlt** | „v3.0 = alles von heute + Atlas, nichts geht verloren“ ist ein Neubau in einem Wurf (Zweitsystem-Risiko). Stage-Gate + alles zusammen ist trotz der Absicht ein Wasserfall. Es fehlen: Zwischenstände, die ausgeliefert werden, Rückweg, Gesamt-Appetit. |
| Was nicht zum Neubau gehört | **fehlt** | Fehler wie F-01 … F-03 brauchen kein Konzept; sie warten sonst Monate auf v3. |
| Benennung | Reibung | drei Zählungen „Phase 0–5“ nebeneinander: VORGEHEN (P0–P5), Neubau (Phase 0–5), Konzeptprüfung 11/25 (Phase 0–5) |

### 6.2 Methode – wie ich den Weg ermitteln würde

| Schritt | Methode | Warum diese |
|---|---|---|
| 1 | **Aufgaben × Ist × Ziel** (dieser Bericht, Abschnitte 2–4) | macht „besser“ je Aufgabe zählbar (Tipps, Brüche) statt je Seite schön |
| 2 | **Befunde nach Ursache trennen:** *Sofort* (unabhängig von jeder Richtung) · *Struktur* (löst nur der Umbau) · *Sprache/Inhalt* · *Robustheit* · *vom Ziel neu erzeugt* | verhindert, dass alles in „v3“ fällt; zeigt, was der Umbau wirklich leisten muss |
| 3 | **Riskanteste Annahme zuerst** (Riskiest Assumption Test) | Die Richtung steht auf A1–A3; ein Klick-Prototyp klärt sie in Tagen, ein Neubau in Monaten |
| 4 | **Vergleichstest Ist gegen Prototyp** mit denselben Aufgaben und 5 Personen (lautes Denken) | ohne Vergleichswert ist jeder Zielwert eine Behauptung; 5 Personen finden die groben Fehler |
| 5 | **Schrittweiser Umbau statt Neubau in einem Wurf** (Strangler-Muster): das Neue wächst vor dem Alten, jede Scheibe ist auslieferbar | hält v2 lieferfähig, macht jede Annahme im echten Gebrauch prüfbar, begrenzt den Schaden eines Irrtums auf eine Scheibe |
| 6 | **Appetit je Scheibe** (Shape Up) und **Abbruchkriterium** | Ein-Personen-Projekt: Zeit ist die knappste Größe |

### 6.3 Konkretes Vorgehen

| Nr. | Schritt | Inhalt | Prüfung / Tor | Appetit |
|---|---|---|---|---|
| 0 | **Sofort-Reparaturen in 2.x** (unabhängig von der Richtung) | F-01 (Re-Tap und `CLEAR_TASK` am Editor), F-02 (Leerzustand), F-03 (◉ am Tagesmuster zweistufig oder eigenes Zeichen), F-17 (Text „Daten“), F-12 (Serie ab Werk aus), F-05 (Tonverlust anzeigen), F-09a (Overlay heißt „Stille“) | Gates grün; je Fehler ein Schritt am Gerät | klein: ≤ 1 Woche, als 2.12 |
| 1 | **Vergleichswert schaffen** | TalkBack-Protokoll am A54 (S-44) und Laut-Denken-Test der **heutigen** App mit 5 Personen, Aufgaben W1, W2, W3, W6, W9, W10 | Protokoll im Repo; Tipps, Zeit, Hilfe je Aufgabe | 2–3 Tage |
| 2 | **G0 ehrlich öffnen** | Vision um Maße für Wiederkehrende (Lieblingsübung ≤ 2 Tipps), Barrierefreiheit (Kern-Ablauf mit TalkBack ohne Hilfe) und Abbruchkriterien ergänzen; Widersprüche entscheiden: Sekunden (Z-06), Vorher-Befinden speichern (Z-08), Serie, „dunkel“ ab Werk (Z-05) | Eigentümer; DECISIONS.md | 1 Runde |
| 3 | **Annahmen A1–A3 am Klick-Prototyp** | die vorhandenen `RN-*.dc.html` verketten: Raum → Atmen → Stille → Nachspüren; Mehr → Meins; Unter der Form. Dieselben 5 Personen, dieselben Aufgaben, dazu „Starte deine Lieblingsübung“ und „Brich ab“. Zwei Wort-Varianten („Unter der Form“ gegen schlicht). | **Tor:** 4 von 5 je Aufgabe, und kein Wert schlechter als in Schritt 1. Sonst Richtung anpassen, nicht bauen. | 3–4 Tage |
| 4 | **Scheibe A: der Raum vor den Tabs** | Neuer Startbildschirm (Vorschlag, ein Tipp, „Wie ist dir gerade?“) **über** der bestehenden App; „Mehr“ führt vorerst in die vier Tabs. Vorschlag: zuletzt Geübtes / Tut mir gut vor Tageszeit (Z-01); Dauer sichtbar (Z-02). | Gerät, TalkBack, Schrift 2,0, quer; Nachtest der Aufgaben W1, W2 und „Lieblingsübung“; auslieferbar | mittel: 2 Wochen |
| 5 | **Scheibe B: ein Ablauf** | der schon geplante Ablauf-Kern (ein Plan aus Segmenten) mit Atmen → Stille → Nachspüren als ein Lauf; neue Session mit beschrifteten Knöpfen **und** „Beenden“; Ausfälle spürbar (F-05, F-08, F-35); offenes Halten, Pause, Sperrbildschirm zuerst zeichnen (RN-19, RN-20) | Tests des Kerns mit virtueller Zeit; Gerät: Anruf, Kopfhörer, Sperre, Erlaubnis verweigert | groß: 3–4 Wochen |
| 6 | **Scheibe C: Tafel ersetzt Detailseite** | Mechanik, Studienlage, Lehre; dabei Texte in Laiensprache neu (F-10), Namen eindeutschen (F-23); `health-claims`-Check um Aussageformen erweitern (Z-13) | ContentRulesTest; 3 Personen: „Was ist belegt, was ist Lehre?“ | mittel |
| 7 | **Entscheidung über die Tabs** | Erst jetzt: Tabs → „Mehr“. Nur wenn Schritt 3 und der Gebrauch von Scheibe A zeigen, dass Meins und Wissen gefunden werden. Sonst bleibt eine schlanke Leiste (Raum · Meins · Wissen). | Eigentümer; Klicktest „Tut mir gut“, „Logbuch“ | klein |
| 8 | **Scheibe D: Look** | Tokens (Nacht, Glut, Schrift), Bänder; Styleguide, Checks und Gates nachziehen (Z-12); Warnfarbe und Chip-Rand korrigieren (Z-11) | alle Gates; Kontrastmessung | mittel–groß |
| 9 | **Scheibe E: Atlas** | Körperfigur, Anatomie, Energetik, Register; „Dunkel“, „Wo bin ich?“, Körperzone als abschaltbare Angebote | PRIVACY.md bei neuen Feldern; Figur rendern und ansehen | groß, zuletzt |
| 10 | **Abschluss v3.0** | Migrationstest 2.11 → 3.0 mit echter Sicherung; Kurzcheck ISO 25010; Release nur mit OK | PROZ-04, PROZ-09 | – |

**Reihenfolge begründet.** Erst das, was ohne Richtung richtig ist (0). Dann messen (1), dann die billigste Prüfung der
teuersten Annahme (3). Gebaut wird von vorn nach hinten entlang des Kern-Ablaufs (4 → 5 → 6), weil dort der Nutzen und
das Risiko liegen; Look (8) und Atlas (9) kommen danach, weil sie den Ablauf nicht tragen und am meisten Regelwerk
bewegen. Die Tabs fallen erst, wenn belegt ist, dass man ohne sie findet (7).

### 6.4 Risiken

| Risiko | Zeichen | Gegenmaßnahme |
|---|---|---|
| Stillstand im Konzept | weitere Dokumente, kein Bau, kein Test | Schritt 0 und 1 vor jedem weiteren Konzeptdokument; Inventar einfrieren |
| Neubau in einem Wurf scheitert spät | v2 und v3 driften, Fehler aus 2.x wandern mit | Scheiben, jede auslieferbar; Fehlerliste dieses Berichts als Abnahme je Scheibe |
| Richtung gefällt, funktioniert aber nicht | Klicktest unter 4 von 5 | Tor in Schritt 3 mit Abbruchkriterium |
| Wiederkehrende werden langsamer | „Lieblingsübung“ > 2 Tipps | Maß in G0, Z-01 in Scheibe A |
| Führung fällt aus, niemand merkt es | Dunkel + Tonverlust | Ausfälle in Scheibe B vor „Dunkel“ in Scheibe E |
| Datenschutz rutscht | neue Felder ohne PRIVACY.md | Z-08 in G0 entscheiden; SEC-PRIV-04 je Scheibe |
| Barrierefreiheit bleibt Behauptung | kein Protokoll | S-44 in Schritt 1, danach je Scheibe |
| Regelwerk bremst den neuen Look | Gates rot auf allen Seiten | Look als eigene Scheibe nach dem Ablauf |
| Testleiter = Eigentümer | Hilfe im Test, Bestätigungsfehler | festes Skript, Aufgaben vorlesen, nicht helfen, Bildschirm aufnehmen |

### 6.5 Empfehlung in einem Satz

Die Richtung „Atemraum“ als Leitbild behalten, aber nicht als Neubau in einem Wurf bauen: erst die sieben
Sofort-Fehler in 2.12 beheben und die heutige App messen, dann die drei tragenden Annahmen am vorhandenen Klick-Prototyp
prüfen, und danach den Raum als erste Scheibe **vor** die bestehende App setzen.
