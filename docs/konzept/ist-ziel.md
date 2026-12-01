# Atemkraft – Ist-Stand, Fehler und Ziel „Atemraum“

Stand: 2026-12-01 · Status: **Entwurf** (Phase P1/P2 nach [VORGEHEN.md](../VORGEHEN.md); Tore öffnet der Eigentümer).
Grundlage: Gegenprüfung von vier Linsen gegen den Code von 2.11 (main 7ccb35f): Abläufe (AB), Seiten A (SA), Seiten B
(SB), Zustände (ZT). Jeder Befund wurde im Code nachgesehen, behobene sind entfernt. Ziel: [vision.md](vision.md),
[gesamtkonzept.md](gesamtkonzept.md), [navigation.md](navigation.md), [abdeckung.md](abdeckung.md),
[sinne.md](sinne.md), [designsystem-v3.md](designsystem-v3.md), [adr-nachtrag.md](adr-nachtrag.md),
[spec/ablauf-kern.md](../spec/ablauf-kern.md) und die Tafeln RN-1 … RN-42 (`scratchpad/richtungen/RN/project/`).

Pfade in „Beleg“ sind relativ zu `app/src/main/java/app/atemkraft/`. Zusammengelegte Doppelbefunde stehen mit allen IDs in
einer Zeile. **Ziel im Atemraum:**
- **gelöst**: Die Tafel oder Spezifikation löst den Fehler (noch nicht gebaut).
- **teilweise**: Ein Teil ist gelöst, der Rest steht dabei.
- **offen → KL-n**: Das Konzept trägt den Fehler noch mit oder schweigt dazu. KL-n ist eine Konzept-Lücke aus §7, Schritt 3.
- **→ E-n**: Das hängt an einer Entscheidung des Eigentümers (§7, Schritt 1).

## 1. Ist-Stand in fünf Sätzen

1. Atemkraft 2.11 ist eine deutsche Offline-App mit 20 Übungen (17 angeleitet, 2 intensiv, 3 nur zum Nachlesen), dem
   Muster des Tages, eigenen Mustern, Meditation mit Gong und Body-Scan, Logbuch mit Befinden, 31 Begriffen und der
   Yoga-Lehre.
2. Man bewegt sich über vier Tabs (Atmen, Meins, Meditation, Lernen), jeder mit eigenem Stapel. Jede Übung startet über
   ihre Detailseite (Karte, dann „Starten“), und Atmen mündet nur über einen Schalter in Stille.
3. Das trägt: Inhalte mit Studienlage und Quellen, alles lokal mit Export und Import, eingefrorene Schemas, ein
   Vollbild-Ablauf mit Ton, Vibration, Stimme, Benachrichtigung und Mini-Leiste und 77 Checks mit Gates.
4. Das bricht: Vor dem ersten Atemzug liegen 2–4 Tipps und eine Leseseite. Zwei getrennte Ablauf-Controller verbinden
   „Atmen → Stille“ brüchig. Begriffe und Zahlen sind uneinheitlich, und Zustand lebt oft am falschen Ort.
5. Das Ziel ist der „Atemraum“: ein Raum ohne Tabs, in dem die Form schon atmet. Ein Tipp genügt, Atmen mündet in Stille
   und Nachspüren, und die Tiefe (Tafel, Körper, Lehre) liegt höchstens zwei Schritte darunter. Das Konzept steht als
   Entwurf, G0 ist offen.

## 2. Fehler in den Abläufen

### 2.1 Ankommen und erster Atemzug (K1, K2)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-01, SA-07 | „Weiter: <zuletzt> ›“ erscheint nur, wenn jemand die Willkommenskarte per ✕ geschlossen hat. Die Karte bleibt sonst für immer stehen. | AppNavGraph.kt:210; ui/home/HomeScreen.kt:220-229 | Wer nie ✕ tippt, sieht nie den Weg zurück und braucht 3 statt 2 Tipps. Die Karte belegt ein Viertel des ersten Bildschirms. | mittel | **gelöst:** Erststart als einmalige Schicht RN-32 mit „Verstanden“. Was danach vorne steht (Tageszeit oder zuletzt), → E-4 |
| AB-02 | Jede Übung startet nur über die Detailseite, auch aus „Weiter“, aus der Erinnerung und vom Shortcut. Gezählt: Anlass 3 Tipps, intensiv 4, Wiederkehr über Meins 3. | ui/home/HomeScreen.kt:282, :292, :379; AppNavGraph.kt:299-306; MainActivity.kt:144-151 | „Ein Tipp, und du atmest“ wird um 1–2 Tipps verfehlt. Vor jedem Atemzug steht eine Leseseite. | mittel | **gelöst:** RN-1 Form = 1 Tipp (K1), RN-2 Band = 2 Tipps (K2). Ziel der Einstiege von außen widersprüchlich → KL-1, E-4 |
| AB-16, ZT-11 | Die erste Sitzung läuft ohne Benachrichtigung. Die Erlaubnisfrage kommt danach ohne erklärenden Satz und nur ein einziges Mal. | PlaybackHost.kt:391-420; res strings.xml:863 | Beim ersten Mal lässt sich die Übung auf dem Sperrbildschirm weder pausieren noch finden. Ein „Nicht zulassen“ gilt für immer. | niedrig | **teilweise:** RN-39 bringt den Satz vor der Frage, RN-34 einen Knopf „Android-Einstellungen öffnen“. Die erste Sitzung bleibt bewusst ohne Benachrichtigung (RN-39 „nie beim ersten Start“). |

### 2.2 Atmen → Stille → Nachspüren (K4)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-11 | Die Stille nach dem Atmen übernimmt ungesehen Gong, Body-Scan, „Zum Einschlafen“ und, wenn keine Dauer gewählt ist, ∞ aus dem Meditations-Tab. | playback/SilenceAfterBreath.kt:80-84 | Nach einer Übung am Tag beginnt plötzlich eine Einschlaf-Stille ohne Ende-Gong. | mittel | **offen → KL-3:** ablauf-kern Regel 12 (adr-nachtrag §6) übernimmt dasselbe Verhalten. |
| AB-12, ZT-06, SB-19 | „Nochmal“ und „Von vorne“ starten nach „Atmen → Stille“ nur die Stille (afterBreath = null). Der Titel bleibt „Meditation“. | playback/MeditationController.kt:200, :266; ui/meditation/MeditationOverlay.kt:106, :190 | Der ganze Bogen lässt sich nicht wiederholen, und im Logbuch entsteht ein zweiter, fremder Eintrag. | mittel | **teilweise:** Mit SessionEngine (ein Plan aus Segmenten, Pflichtfall „Nochmal“) wiederholt „Nochmal“ den ganzen Plan, und RN-5 heißt „Stille · 5 min“. Ob „Nochmal“ und „Von vorne“ bleiben, → E-6 |
| AB-13 | Nach „Vorher atmen“ markiert ◉ am Ende die Resonanz-Atmung statt der gewählten Meditation. | PlaybackHost.kt:200-207, :351 | „Tut mir gut“ füllt sich mit etwas, das niemand gewählt hat. | niedrig | **offen → KL-2:** RN-5 und RN-21 zeigen kein ◉. |
| AB-14 | „Starten“ an anderer Stelle ersetzt eine laufende oder minimierte Sitzung ohne Rückfrage. Unter 1 min bleibt keine Spur. | PlaybackHost.kt:174-192 | Eine 20-min-Meditation endet durch einen Tipp unwiderruflich, ohne Ende-Screen. | niedrig | **gelöst:** navigation.md §5 fragt „<laufend> beenden und <neu> beginnen?“ (`EndReason.REPLACED`), und der Ausschluss liegt im Kern (Regel 1). |
| AB-17, SA-12 | Pause und offenes Halten sehen gleich aus (▶ „Weiter“). „Pausiert“ ist nur für TalkBack zu hören, nicht zu sehen. | ui/session/SessionScreen.kt:255-260, :309-310; ui/components/SessionControls.kt:176-182 | Beim Wim-Hof-Halten beendet ▶ das Halten statt fortzusetzen. Ob die Übung steht oder wartet, ist nicht zu erkennen. | niedrig | **gelöst:** RN-19 zeigt „Pausiert“, RN-20 „Warten auf dich · Tippen, wenn du weiteratmen willst“. Kern Regel 7: Im Warten gibt es keine Pause. |
| AB-26 | Beim Start entfernt die App die Detailseite vom Stapel. „Nochmal“ wiederholt nur dieselbe Einstellung. | AppNavGraph.kt:303-306; playback/BreathSessionController.kt:263-265 | „Gleich nochmal, aber 5 statt 10 min“ verlangt neues Suchen (2–4 Tipps). | niedrig | **teilweise:** Die Sitzung ist ein Overlay ohne Route (adr-nachtrag §2), die Tafel bleibt also liegen. Vom Ende geht es in den Raum. „Nochmal anders“ → KL-7 |

### 2.3 Nur Stille und Stimme (K3, K10)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-09 | „Laden“ wählt die geladene Stimme nicht aus. Zurück auf dem Tab ist das Blatt „Klang & Stimme“ geschlossen. Gezählt: 9 Tipps bis zum Body-Scan mit Stimme. | ui/settings/SettingsViewModel.kt:184-186; ui/meditation/SoundSheet.kt:97-99 | Nach dem Download steht weiter „Keine deutsche Sprachausgabe …“. Wer das sieht, lädt erneut. | mittel | **offen → KL-5:** RN-33 sagt „laden und wählen“ (zwei Schritte), RN-24 hat „Stimme laden“ ohne Rückweg. |
| AB-10 | Ohne Sprachausgabe lassen sich „Stille“ und „Body-Scan“ trotzdem wählen. Die Meditation bleibt dann stumm. | ui/meditation/SoundSheet.kt:84-93; ui/meditation/MeditationScreen.kt:207, :228 | Die Person wartet auf eine Anleitung, die nie kommt. | niedrig | **offen → KL-5** |

### 2.4 Wiederfinden und Merken (K6, K9)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-03 | Ein geübtes Muster des Tages oder ein ungespeicherter Editor-Entwurf lässt sich nachher nicht mehr sichern: keine Detailseite mit ◉, kein ◉ am Ende, im Logbuch nicht antippbar. | ui/detail/DetailDestination.kt:96, :122-126; PlaybackHost.kt:160-165; AppNavGraph.kt:167 | Nach Mitternacht oder nach ↻ ist das Muster für immer verloren. | mittel | **offen → KL-2:** RN-26 speichert nur vor dem Üben („In Meins“). |
| AB-04 | Dasselbe Zeichen ◉ legt an zwei Orte ab („Tut mir gut“ und „Eigene Kreationen“). Meins öffnet den zuletzt gewählten Reiter. | ui/home/DailyPatternSheet.kt:152-159; ui/own/OwnCollections.kt:93; AppNavGraph.kt:231 | Das gerade gespeicherte Muster liegt einen Reiterwechsel entfernt. | mittel | **gelöst:** RN-6 zeigt „Tut mir gut“ und „Eigene Muster“ als Abschnitte ohne Reiter. RN-26 hat den Knopf „In Meins“ statt ◉. |
| AB-05 | Suche und Liste kennen keine eigenen Muster. | ui/home/HomeScreen.kt:158; data/ExerciseRepository.kt:88-93 | Der eigene Mustername ergibt „Nichts gefunden“, und der Weg dorthin kostet 3–5 Tipps. | niedrig | **offen → KL-6:** RN-13 und RN-14 zeigen keine eigenen Muster. |
| AB-22, SB-11 | Meditation zählt weder für „Weiter“ noch für „Zuletzt geübt“, den Shortcut „Zuletzt“ oder die Erinnerung. Im Logbuch ist sie nicht antippbar. | AppNavGraph.kt:167; AppShortcuts.kt:47, :55-63; ui/log/LogHistory.kt:147-151 | Wer nur meditiert, landet über die Erinnerung bei einer alten Atemübung. | niedrig | **teilweise:** RN-29 und RN-30 führen Stille-Einträge antippbar. Ob die Stille als „zuletzt“ gilt, ist offen → KL-1, KL-8 |
| AB-24, SB-02 | Logbuch und „Tut mir gut“ zeigen leer nur einen Satz, ohne Weg weiter (SEITE-05). | ui/log/LogbookScreen.kt:181-197; ui/own/OwnCollections.kt:135-136; ui/own/OwnListScreens.kt:99-101 | Eine Sackgasse für Neue. | mittel | **gelöst:** RN-42 zeigt je einen Satz und einen Weg („Erste Übung: Resonanz-Atmung“, „Neues Muster“). |
| AB-25, SB-05 | „N Tage in Folge“ in Gold steht ab Werk an. | data/SettingsRepository.kt:139, :208; ui/log/LogbookScreen.kt:186, :204 | Das erzeugt Soll-Druck. Widerspricht Leitplanke 8 und der Vision („nie Serien“). | mittel | **gelöst, wenn E-3:** RN-6 und RN-29 zeigen keine Serie („An vier Tagen, zusammen etwa 50 min“). |

### 2.5 Muster gestalten (K8)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-06, ZT-15 | „Muster speichern?“ fragt nur bei Zurück. Ein erneuter Tipp auf den Tab und das Wegwischen der App verwerfen den Entwurf still. | ui/patterns/PatternEditorScreen.kt:152-153; ui/navigation/TabNavigation.kt:18-20; ui/patterns/PatternEditorDestination.kt:58-60 | Ein frisch gezeichnetes Muster ist mit einem Tipp weg. | mittel | **teilweise:** Ohne Tabs gibt es diesen Tipp nicht mehr (N1). Der Entwurf überlebt das Wegwischen trotzdem nicht → KL-9 |
| AB-08, SB-14 | Der Dialog hat nur „Verwerfen“ (links, an der Stelle von „Abbrechen“) und „Speichern“. „Weiter bearbeiten“ ist nicht zu sehen. | ui/patterns/EditorName.kt:245-253; Phase-0-Prüfung §1 | Wer zurück in den Editor will, verliert das Muster. | niedrig | **offen → KL-9** |

### 2.6 Von außen: Erinnerung, Benachrichtigung, Shortcut (K6, K10)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-07 | Erinnerung und Shortcuts starten mit NEW_TASK\|CLEAR_TASK. Alle Stapel, der Entwurf und die Import-Vorschau gehen verloren. | playback/ReminderJobService.kt:86-92; AppShortcuts.kt:89-91 | Wer mitten im Gestalten auf die Erinnerung tippt, verliert sein Muster. | niedrig | **teilweise:** navigation.md §6 sagt beim Warmstart „wo man war“. Die Intent-Flags sind nicht geregelt → Schritt 5 (`:app`) |
| AB-15, ZT-14 | Ein Tipp auf die Sitzungs-Benachrichtigung öffnet nur die App, das Overlay bleibt zu. | playback/PlaybackService.kt:312-318; MainActivity.kt:79; PlaybackHost.kt:230-231 | „Zurück zur Übung“ kostet einen Tipp mehr und zeigt zuerst eine fremde Seite. | niedrig | **gelöst:** navigation.md §6 und RN-39: „Tippen öffnet das Atmen“. |
| AB-23, SB-30 | Die Uhrzeit der Erinnerung stellt nur ein −/+-Stepper in 15-min-Schritten ohne Halten. Von 08:00 auf 21:00 sind es 52 Tipps. | ui/settings/SettingsScreen.kt:330-339; data/SettingsModels.kt:107-111 | Eine Abend-Erinnerung einzustellen ist mühsam. Mit TalkBack sind es 52 Doppeltipps. | mittel | **offen → KL-8:** RN-34 behält den Stepper „je 15 min“. |

### 2.7 Verstehen und Navigation (K5)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| AB-18 | Detail ↔ Yoga-Lehre ↔ Detail legt jedes Mal eine neue Seite auf den Stapel (ohne singleTop). | AppNavGraph.kt:162-163, :427-431 | Nach drei Sprüngen braucht der Rückweg sechs Zurück-Gesten. | niedrig | **gelöst, wenn NF1 = Blatt:** Tiefe ≤ 2 (N2). Übungen aus Ebene 2 öffnen sich als Kurz-Tafel-Blatt. |
| AB-19, SB-23 | „Alle Begriffe ›“ öffnet die Liste oben statt beim Begriff. Kein Begriff führt zu einer Übung. | AppNavGraph.kt:311, :416-418; ui/glossary/GlossaryScreen.kt:37-44 | Man sucht unter 31 Einträgen neu, und vom Lernen gibt es keinen Weg zum Üben. | mittel | **teilweise:** `BegriffeRoute(focus)` (adr-nachtrag §2). „Spüren mit: … ›“ fehlt in RN-37 → KL-13 |
| AB-20 | Die Karte „Meditation“ in Meins wechselt den Tab, Zurück führt danach zu Atmen. | AppNavGraph.kt:236, :413 | Der Rückweg endet an unerwarteter Stelle. | niedrig | **gelöst:** Ohne Tabs öffnet Stille das Blatt RN-23 über dem Ort. |
| AB-21 | Ein erneuter Tipp auf den aktiven Tab bewirkt nichts: kein Sprung nach oben, kein Zurücksetzen. | ui/navigation/TabNavigation.kt:18-29 | Die übliche Geste geht ins Leere. | niedrig | **entfällt:** Es gibt keine Tabs mehr (N1). |

## 3. Fehler auf den Seiten

### 3.1 Atmen-Tab → Raum (RN-1, RN-2) und Alle Übungen (RN-13, RN-14)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| SA-08 | Auf 360 dp steht keine Übungskarte im ersten Bildschirm, nur Weiter, Suche, 7 Chips, Muster des Tages und Filter. | Gate-Messung roborazzi/kompakt360/fs100/01_atmen_weiter.tsv („ERSTE_KARTE nicht im Bild“) | Zuerst kommen Fragen und Filter statt Atmen. | mittel | **gelöst:** Im Raum ist die Form die Tippfläche (RN-1). Die Liste liegt unter „Mehr“. |
| SA-09 | Bei Schrift 2,0 scrollen Anlass-Chips und Filter seitlich, 132–179 dp liegen außerhalb. „Aus dem Yoga“ ist nicht zu sehen. | fs200/01_*.tsv; ui/home/SituationsSection.kt:95; ui/home/ExerciseFilterRow.kt:34-38 | Anlässe und Filter sind unsichtbar, und kein Zeichen zeigt, dass man wischen kann. | niedrig | **offen → KL-16:** RN-41 zeigt nur Raum und Tafel, RN-13 bei 2,0 fehlt. |
| SA-10 | Gefragt wird „Wie fühlst du dich?“, aber 4 von 7 Antworten sind Absichten („Schlafen“, „Fokus“ …). Chip und Anlass heißen verschieden. | strings.xml:101; data/Situations.kt:45-150 | Die Person muss umdenken, und eine Sache hat zwei Namen. | niedrig | **teilweise:** RN-1 und RN-2 fragen „Wie ist dir gerade?“ mit vier Befindenswörtern. RN-13 behält „Wie fühlst du dich?“ und „Stress, Schlafen …“ → KL-6 |
| SA-14 | Die Sprünge „Mehr: … ›“, „Alle Übungen ›“ und die ⚠-Zeile verschieben nur den Bildausschnitt, und der Verweis verschwindet. Der TalkBack-Fokus folgt nicht. | ui/home/HomeScreen.kt:203-207; ui/components/StickyHeaders.kt:251-258; ui/detail/ExerciseDetailScreen.kt:359-366 | TalkBack-Nutzer verlieren den Ort, und die Sicherheitshinweise werden nicht vorgelesen. | mittel | **offen → KL-13** (Regel im Designsystem: Ein Sprung setzt den Fokus) |
| SA-17 | Eine Sache hat zwei Namen („Muster des Tages“ und „Tagesmuster 5·1·7“). Die Karte zeigt Sekunden, und der Erklärsatz ist länger als 95 Zeichen und technisch. | ui/components/ExerciseCards.kt:35 gegen :145; domain/PatternTexts.kt:38-58 | Zahlen stehen vorn, und das Wiederfinden ist erschwert. | niedrig | **offen → KL-6:** RN-26 heißt weiter „Tagesmuster 4·2·6“. |
| SA-18 | „Cyclic Sighing“ und „Physiological Sigh“ tragen englische Namen und haben fast gleiche Sätze. Die Namen folgen keinem Schema. | data/BuiltInExercises.kt:64-68, :95-99 | Für Einsteiger wirkt das wie eine Doppelung in Fachsprache. | niedrig | **offen → KL-6:** RN-2 und RN-13 übernehmen beide Namen. |
| SA-19 | Die Willkommenskarte öffnet die Resonanz-Atmung mit 3 min ohne Angabe, die Karte darunter zeigt „ca. 10 min“. | AppNavGraph.kt:204-205; ui/home/WelcomeCard.kt:54-56 | Die Person weiß nicht, welche Fassung sie bekommt. | niedrig | **gelöst:** RN-32 „Resonanz-Atmung · 3 min · ohne Halten“. |
| SA-20 | Ein Verweis, drei Begriffe: „Aus dem Yoga“, „Was ist Pranayama? ›“, Ziel „Yoga-Lehre“, dazu die Sicht „Lehre“. „Pranayama“ steht ohne Diakritika. | ui/home/SituationsSection.kt:300-306; strings.xml:125, :140, :352, :361, :406 | Man landet auf einer Seite mit anderem Titel (TEXT-14). | niedrig | **teilweise:** RN-7 ordnet „Was die Yoga-Lehre sagt“ ein. Filter und Kapitelnamen sind noch uneinheitlich → KL-6 |
| SA-24 | Gewohnheiten werden dreimal verschieden beschrieben („zum Nachlesen“, „Ohne Takt in der App …“, „Programm bzw. Gewohnheit“). | ui/components/ExerciseCards.kt:52-58; strings.xml:51, :57, :123 | Laien sollen eine Kategorie verstehen, die die App selbst nicht trennt. | niedrig | **offen → KL-6:** RN-13 nutzt die Gruppe „Gewohnheiten“, einen Satz gibt es dort noch nicht. |

### 3.2 Detailseite → Tafel (RN-3, RN-15, RN-16, RN-17)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| **SA-01** | Bei Schrift 2,0 liegt die Atemfigur (feste 176 dp) über dem Teaser und der Vertiefung von „Was passiert“. Die Gates melden das nicht. | ui/detail/WhatHappens.kt:86-91; ui/theme/Sizes.kt:227; roborazzi/kompakt360/fs200/08_detail_resonanz.png, 08_detail_wim-hof.png | Bei großer Schrift ist genau die Erklärung der Übung unlesbar, und der Begriff-Link liegt unter der Figur (Leitplanke 3). | **hoch** | **teilweise:** RN-41 „Die Form wird kleiner, der Text nicht“. Ein Gate gegen Überdeckung fehlt → KL-16, Schritte 2, 5 und 8 |
| SA-03 | Die Anleitung nennt feste Sekunden und Runden und folgt keiner Anpassung, auch nicht in der Übung. | data/BuiltInExercises.kt:149-150; ui/detail/ExerciseDetailScreen.kt:341, :373-375; domain/SessionPlan.kt:191 | Der Kreis zählt 5, die Anleitung sagt 4 s. Das verunsichert mitten im Atmen. | mittel | **offen → KL-4:** RN-15 hat „Ca. 4 s … 6 s“ in der Anleitung, RN-16 passt auf 7 s an. Das widerspricht SEITE-04 im Tafel-Typ. |
| SA-04 | Bei Wim Hof und Feueratmung steht die Warnung bis zu sechsmal vor dem ersten Satz, „Hinweise“ ab Werk offen, danach der Dialog. | ui/detail/ExerciseDetailScreen.kt:184, :328-329, :353-369; ui/components/SafetyDialog.kt:49 | Die Warnung verliert an Gewicht, der Dialog wird weggeklickt, und die Seite wirkt alarmierend. | mittel | **gelöst:** RN-17 zeigt die Warnung nur oben auf der Tafel und noch einmal vor dem Start. |
| SA-05 | Die Körper-Sicht ist in Fachsprache geschrieben (HRV, Baroreflex, 0,1 Hz, IL-10, TNF-α, Hormese). Der Resonanz-Teaser beginnt mit „Tägliches Grundlagen-Werkzeug“. | data/BuiltInExercises.kt:35-43, :140-144, :325ff | Einsteiger verstehen nicht, was passiert, und „täglich“ klingt nach Soll (Leitplanke 8). | mittel | **teilweise:** RN-15 hat kürzere Studiensätze, nennt aber „HRV, Baroreflex, RSA“ → KL-12 |
| SA-06 | Die SKY-Vertiefung vergleicht mit Elektrokrampfbehandlung und Imipramin („die Effekte sind real“). Der Chip „ruhig“ passt nicht zu Bhastrika. | data/BuiltInExercises.kt:637-657; ui/components/Chips.kt:76-81 | Das rückt die App in die Nähe eines Behandlungsversprechens (Leitplanke 7), und health-claims.txt fängt es nicht. | mittel | **offen → KL-12** |
| SA-13 | Quer bei 2,0 zeigt die Startleiste nur „6 Runden ›“, die eingestellte Stille fehlt. „ca. 12 min“ bleibt unerklärt. | ui/detail/ExerciseDetailScreen.kt:503, :515; fs200/08_detail_quer.png | Die Person startet, ohne zu sehen, dass 10 min Stille folgen. | niedrig | **teilweise:** RN-16 „Beginnen · 10 min + 5 min Stille“. RN-40 quer zeigt nur „Beginnen · 5,5 min“, die Regel fehlt → KL-4 |
| SA-23 | „Beruhigen · … · ruhig“ sagt dasselbe zweimal. Der Studienlage-Chip sieht nicht antippbar aus, und die Quellen stehen zweimal. | ui/detail/ExerciseDetailScreen.kt:307, :319-329, :403-411; ui/detail/WhatHappens.kt:194-202 | Die Zeile verdoppelt eine Aussage, und dass man die Studienlage aufklappen kann, bleibt unentdeckt. | niedrig | **gelöst:** RN-15 „Tafel · Beruhigen“, Studienlage mit „Was heißt ‚gut belegt‘?“, Quellen einmal. Charakter-Chip → E-2 (Familie als Wort) |
| SA-28 | Beim Laden eines gespeicherten Musters ist der Titel leer, ebenso der paneTitle. | ui/detail/DetailDestination.kt:165-167 | TalkBack sagt einen namenlosen Bereich an. | niedrig | **offen:** Laden-Zustand im Gerüst `PlateScaffold` (Schritt 8) |

### 3.3 Übung läuft → Vollbild-Ablauf (RN-4, RN-18 … RN-21)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| SA-02, ZT-18 | Das Phasenwort ist nur im Countdown in der Breite begrenzt. „Halten leer“ ragt schon bei 1,0 über die Scheibe. Bei 2,0 und quer ist der Kreis klein und vom Text überdeckt. | ui/session/SessionScreen.kt:301-323, :448-456; ist-crops/09_session_warten.jpg, fs200_09_session_quer.jpg | Phase und Fortschritt liegen auf unruhigen Linien. | mittel | **teilweise:** RN-4 setzt das Wort unter die Form, RN-40 zeigt quer Form mittig und Knöpfe rechts. Das Vollbild bei 2,0 fehlt in RN-41 → KL-16 |
| SA-11 | „Danach in die Stille“ ist eine Stoppuhr ohne Text, der Zustand ist nur an der Deckkraft zu sehen. Für eine Sache gibt es vier Namen, und der Titel wechselt auf „Meditation“. | ui/components/OverlayChrome.kt:88-95; ui/components/SoundSwitch.kt:92-97; strings.xml:429, :467, :803 | Niemand weiß, ob noch Stille folgt, und der Bogen wirkt wie zwei Abläufe. | mittel | **gelöst:** RN-4 hat „danach Stille“ als Text und den Knopf „In die Stille“, RN-5 heißt „Stille“. Begriff → E-8 |
| SA-25 | „✓ Geschafft“: TalkBack liest das Häkchen mit, die Zeile ist sehr leise, und „Geschafft“ ist ein Leistungswort. | ui/components/SessionControls.kt:262-264, :299-303 | Das passt nicht zu „die App bewertet nicht“ (Leitplanke 8). | niedrig | **offen → E-6:** RN-21 zeigt weiter „Geschafft“. |

### 3.4 Meins und Logbuch → Meins (RN-6), Logbuch (RN-29, RN-30), Leer (RN-42)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| **SB-01** | Sind beide Sammlungen leer, lässt sich „Eigene Kreationen“ nicht wählen (es bleibt bei FAVORITES). „+ Neu“ steht nur dort. | ui/own/OwnCollections.kt:93, :98-103, :120; ui/own/OwnPatternsScreen.kt:86; ist-crops/13_eigene_leer.jpg | Neue finden in Meins keinen Weg zum Editor, auch nicht mit TalkBack. | **hoch** | **gelöst:** RN-6 und RN-42 zeigen Abschnitte ohne Reiter, „Neues Muster“ steht immer da. Bis dahin Schritt 2 |
| SB-03 | Der Leertext sagt „mit dem Atemkreis markieren“. „Atemkreis“ ist aber der Kreis der Übung, und ◉ heißt „Tut mir gut“. | strings.xml:204, :175, :795 | Man sucht ein Bedienelement, das es nicht gibt (TEXT-02). | mittel | **gelöst:** RN-42 „Wähle nach dem Atmen oder auf einer Tafel ‚Tut mir gut‘“. |
| SB-04 | „Leeren … in den Einstellungen unter ‚Daten‘“: Die Gruppe heißt heute „Logbuch & Befinden“. | strings.xml:499, :608; docs/PRIVACY.md:65 | Man sucht vergeblich. | mittel | **teilweise:** In RN-29 fehlt der Satz. „Logbuch leeren“ fehlt in RN-11 (abdeckung Lücke 170) → KL-11 |
| SB-06 | Der Hinweis zu „Serie zeigen“ nennt den Verlauf, die Serie steht aber nur im Logbuch. | strings.xml:668; ui/own/OwnPatternsScreen.kt:80-81 | Man zweifelt, ob der Schalter wirkt. | niedrig | **entfällt, wenn E-3** |
| SB-07 | In der Woche wird abgerundet (0 min ergibt einen leeren Ring, „keine Übung“), unter „Zuletzt“ aufgerundet („1 min“). | ui/log/LogHistory.kt:174, :353-354, :370-371, :403-406; ist-crops/04_logbuch.jpg | Wer kurz übt, sieht seinen Tag als „nicht geübt“. | mittel | **offen:** eine Rundungsregel in `:core:domain` (Schritt 7). RN-6 zählt Tage, die Regel fehlt. |
| SB-08 | „1 Runde“ nach 5 min Resonanz, „0 Runden“ nach 4 min bei frühem Ende (Index 0-basiert). | data/BuiltInExercises.kt:51; playback/BreathSessionController.kt:472, :527 | Das liest sich wie „nichts geschafft“ und ist sachlich falsch. | mittel | **gelöst:** RN-29 zeigt Minuten und Befinden, keine Runden. |
| SB-09 | Vier Zahlen vor dem ersten Eintrag (gesamt, Woche, Sitzungen, Serie). | ui/log/LogbookScreen.kt:199-213 | Die Seite beginnt mit einer Bilanz. | niedrig | **gelöst:** RN-29 beginnt mit „Heute“. Die Summen stehen je Abschnitt. |
| SB-10 | Beim Nachtragen kommt die Wortreihe nur aus der Familie (activating = false). | ui/log/LogEntrySheet.kt:55-59; domain/Feeling.kt:31 | Im Logbuch passen die Wörter nicht zu dem, was der Ende-Screen gefragt hat. | niedrig | **offen:** Eintrag-Blatt RN-30 nutzt `scaleFor(activating)` (Schritt 7). |

### 3.5 Muster → Muster des Tages (RN-26), Editor (RN-27), Startpunkt (RN-28)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| SB-12 | Der Vorschlagsname „Eigenes Muster 2·2·2·2·2·2·6“ trägt Sekunden auf die erste Ebene. Der Editor-Kopf wiederholt „Eigenes Muster“. | data/SavedPatternsRepository.kt:450; ui/patterns/EditorName.kt:117-129 | Unbenannte Muster sind nicht zu unterscheiden („Atem ist keine Zahl“). | mittel | **offen → KL-6:** RN-27 „Muster 4·12·8“. |
| SB-13 | Ein Startpunkt ersetzt den Ablauf, und Auto-Speichern hält das sofort fest. Rückgängig gibt es nur ganz unten auf der Detailseite. | strings.xml:251, :274; ui/patterns/PatternEditorDestination.kt:62, :256 | Wer eine Vorlage ausprobiert, verliert sein Muster. | niedrig | **offen → KL-9:** RN-28 „Die Wahl ersetzt den Ablauf“. RN-31 hat „Vorherige Fassung wiederherstellen“. |

### 3.6 Meditation → „Lieber nur Stille“ (RN-23, RN-24, RN-25)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| SB-15 | Meditation und Editor bauen ihren Kopf selbst. Quer klappt er nicht weg, und es gibt keine zwei Spalten. | ui/meditation/MeditationScreen.kt:121-130; ui/patterns/PatternEditorScreen.kt:178-196 | Quer sind Ring und Start nicht zugleich zu sehen. | mittel | **teilweise:** Die Stille wird ein Blatt (RN-23), der Editor quer „Kurve links, Werkzeug rechts“ (navigation.md §7). Tafeln quer fehlen → KL-16 |
| SB-16 | Die Anleitungsoption „Stille“ schaltet ausgerechnet die Stimme ein. „Stille“ meint zugleich Meditation, Übergang und „direkt still“. | strings.xml:822, :833; ui/meditation/SoundSheet.kt:84-94 | Wer Ruhe will, bekommt gesprochene Sätze. | niedrig | **offen → KL-5:** RN-24 „Anleitung aus · Stille · Body-Scan“. |
| SB-17 | Bei Gong „Aus“ bleibt „Ende: Mit Gong“ wählbar, klingt aber nicht. | ui/meditation/SoundSheet.kt:58-64, :123-129; playback/MeditationController.kt:523 | Wer am Ende einen Gong erwartet, wird nicht geweckt. | niedrig | **offen → KL-5:** RN-24 zeigt beides unabhängig. |
| SB-18 | „Zum Einschlafen“ ist auch bei ∞ wählbar, und die Startleiste zeigt die Ende-Wahl nicht. | ui/meditation/SoundSheet.kt:119-129; playback/MeditationSpeechPlan.kt:39-45 | Die Sitzung läuft bis zum Morgen und hinterlässt einen stundenlangen Logbuch-Eintrag. | mittel | **offen → KL-5:** RN-23 bietet ∞, RN-24 „Zum Einschlafen“ ohne Bezug. |

### 3.7 Lernen → Wissen (RN-7), Körper (RN-8 … RN-10), Begriffe (RN-37), Yoga-Lehre (RN-38)

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| SB-20 | Die Figur „Ein Atemzug“ füllt bei 360 × 640 den ersten Bildschirm, kein Kapitel ist zu sehen (SEITE-02). | ui/learn/LearnScreen.kt:89-90; ist-crops/15_lernen.jpg | Der Tab wirkt wie eine einzelne Grafik. | mittel | **gelöst:** RN-7 beginnt mit „Wege hinein“ (Körper, Atemform, Anlass, A–Z). |
| SB-21 | An der Figur fehlen der Zustand „gewählt“ und die Ansage. Die Beschreibung wechselt alle 5 s, und die Animation läuft auch bei „Bewegung reduzieren“. | ui/components/BreathFigure.kt:85-93, :111-150; ui/learn/LearnScreen.kt:125 | TalkBack-Nutzer wissen nicht, was gewählt ist, und die Figur atmet trotz Einstellung weiter. | mittel | **offen → KL-13:** Die Körperfigur RN-8 ist neu, ihre A11y-Regeln fehlen. |
| SB-22 | Zeitstrahl-Punkte ohne Übung öffnen die Yoga-Lehre oben. Der Punkt „noch keine Übung“ trägt einen Pfeil. | ui/learn/LearnScreen.kt:187; data/LearnContent.kt:74-83 | Der Pfeil verspricht einen Weg, den es nicht gibt. | niedrig | **offen, Frage F10 (abdeckung.md), in Schritt 3 klären:** Zeitstrahl in Wissen, in der Lehre oder streichen. Empfehlung objekte.md O4: Kapitel der Lehre |
| SB-25 | Die Sprünge in Yoga-Lehre und Einstellungen bewegen nur den Ausschnitt, der Fokus bleibt oben. | ui/atemlehre/YogaLehreScreen.kt:77; ui/settings/SettingsScreen.kt:121 | TalkBack-Nutzer landen am Seitenanfang. | mittel | **offen → KL-13** (wie SA-14) |

### 3.8 Einstellungen, Stimmen, Sicherung, Über → RN-11, RN-33 … RN-36

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum |
|---|---|---|---|---|---|
| SB-26 | Fünf Gruppen ohne Sprungziele. „Klang“ gilt für beides, steht aber unter „Während der Übung“. Der Sprung aus der Meditation landet darunter. | ui/settings/SettingsScreen.kt:143-176; strings.xml:652 | Wer den Gong leiser will, findet die Stelle nicht. | niedrig | **teilweise:** RN-11 hat vier kurze Fragen-Gruppen. Lautstärke, Art des Tons und Nachhall fehlen (abdeckung Lücken) → KL-11 |
| SB-27 | Die Stimme ist unter „Meditation“ eingeordnet, spricht aber auch „Phasen ansagen“. | ui/settings/SettingsScreen.kt:150-161; cue/PhaseVoice.kt:13, :32 | Man sucht die Stimme unter „Atemübung“ vergeblich. | niedrig | **gelöst:** RN-11 „Führen mit · Stimmen: Thorsten“ gilt für alles (sinne.md SI-A7). |
| SB-28 | Eine einmal gewählte Stimme lässt sich nicht abwählen, und eine Zeile „Gerätestimme“ fehlt. | ui/settings/VoicesScreen.kt:38-54; strings.xml:752 | Zurück geht es nur, indem man die Stimme löscht und später bis 64 MB neu lädt. | mittel | **offen → KL-10:** RN-33 ohne Gerätezeile. |
| SB-29 | Die Stimmzeilen sind voller Jargon (CC BY-NC-ND 4.0, M-AILABS, sherpa-onnx), bis zu 5 Zeilen, und „CC“ bricht um. | strings.xml:752; ist-crops/05_stimmen.jpg | Laien können nicht einschätzen, was sie laden (Leitplanke 7). | niedrig | **teilweise:** RN-33 „nur nicht kommerziell“ und 1–2 Zeilen. „GitHub (sherpa-onnx)“ bleibt → KL-10 |
| SB-31 | Ist die Erlaubnis blockiert, bleibt `ask.launch` wirkungslos, und der Hinweis hat keinen Knopf. | ui/settings/SettingsScreen.kt:322-324; strings.xml:674 | Der Schalter steht auf „an“, die Erinnerung kommt nie. | mittel | **gelöst:** RN-34 „Android-Einstellungen öffnen“. |
| SB-32 | Über dem Export steht „Alles bleibt auf deinem Gerät“. Dass die Datei unverschlüsselt ist und das Befinden enthält, steht nur online. | ui/settings/SettingsScreen.kt:170; strings.xml:658, :660; docs/PRIVACY.md:65 | Wer die Datei in die Cloud legt, gibt Befinden-Daten weiter, ohne gewarnt zu sein. | mittel | **offen → KL-11:** RN-35 hat keinen Hinweis. |
| SB-33 | Nach Erfolg ersetzt „✓ Gesichert“ den Namen des Knopfs. | ui/settings/PatternTransfer.kt:55-58 | TalkBack sagt „✓ Gesichert, Schaltfläche“, und die Wirkung bleibt unklar. | niedrig | **offen → KL-11:** In RN-35 ist nicht eindeutig, ob die Rückmeldung neben dem Knopf steht. |
| SB-34 | Hintergrundfehler stehen nur unter „Über“, mit Java-Klassennamen. | domain/AppScopes.kt:28; ui/about/AboutScreen.kt:89; strings.xml:420 | Ein verlorenes Speichern bleibt unbemerkt (MUSTER-04). | niedrig | **teilweise:** RN-42 „ein ruhiger Satz und ein Weg weiter“. Der Ort des Hinweises fehlt → Schritt 9 |

## 4. Zustände und Technik

| ID | Fehler | Beleg | Wirkung | Schwere | Ziel im Atemraum | Ort im Neubau |
|---|---|---|---|---|---|---|
| AB-27 (B1) | Ein Fehler in der Meditation ruft abort(): kein Eintrag, kein Ende-Screen, auch nach 30 min. | playback/MeditationController.kt:322-339, :394-397 | Eine lange Sitzung verschwindet spurlos. | niedrig | **gelöst:** Kern Regel 4 (Fehler wirkt wie Stopp) | `SessionEngine` (`:core:domain`) |
| ZT-02 | Hält eine fremde App den Audio-Fokus dauerhaft, bleiben Gong und Stimme bis zum Ende stumm. Das Symbol zeigt weiter „an“. | cue/AudioFocusController.kt:21-26, :56-63; playback/SessionAudioCoordinator.kt:176 | Der End-Gong kommt nie, und niemand weiß warum. | niedrig | **offen → KL-15:** Statuszeile RN-4 „Ton pausiert“ | `audioIntent` in `SessionEngine`, Anzeige in `:feature:ablauf` |
| ZT-03 | Die Meditation hält den Fokus TRANSIENT_MAY_DUCK auch durch 20 min Stille (AUDIO-02). | playback/MeditationAudioCoordinator.kt:121-133 | Fremde Musik bleibt geduckt oder pausiert. | niedrig | **gelöst:** Kern Regel 9 (`audioIntent`: Fokus nur, wenn etwas hörbar ist) | `SessionEngine` + `:core:playback` |
| ZT-04 (B2) | Stirbt der Prozess, verschwinden Ablauf und Eintrag spurlos (START_NOT_STICKY, alles im Speicher). | playback/PlaybackService.kt:153, :168; ablauf-kern.md:113 | Eine 40-min-Meditation ist weg. | mittel | **→ E-9:** `CheckpointPort` | `:core:data` + `SessionEngine` |
| ZT-05 | „Beenden“ ab 1 min: Bei der Atemübung schließt das Overlay sofort, ohne Gong, Ende oder Befinden. Bei der Meditation kommen Gong, Ende und Befinden. | PlaybackHost.kt:308-312 gegen :342-348 | Keine verlässliche Regel, und früh beendete Übungen haben nie ein Befinden. | mittel | **offen → KL-7, E-6:** eine Ende-Regel für beide Segmente | `SessionEngine` (Finished mit `reason`) |
| ZT-08 | Bei 0,5-s-Phasen (Feueratmung) feuert die Live-Region zweimal pro Sekunde. Die Stimme ist gedrosselt, die Live-Region nicht. | ui/session/SessionScreen.kt:309-322; cue/PhaseVoice.kt:68-73 | TalkBack staut die Ansagen. | niedrig | **offen → KL-13** | `:feature:ablauf` (`AblaufViewModel`) |
| ZT-09 | TalkBack und „Phasen ansagen“ sprechen gleichzeitig. | playback/SessionAudioCoordinator.kt:244, :277-285; ui/navigation/TabBarAssistance.kt:42 | Gerade blinde Nutzer hören überlagerte Stimmen. | niedrig | **offen → KL-13** | `:feature:ablauf` + `audioIntent` |
| ZT-10 | Im offenen Halten tut die Kopfhörertaste nichts, und die Benachrichtigung hat kein „Weiter“. WAITING_FOR_USER hält die CPU bis zu 12 h wach. | playback/PlaybackService.kt:217, :265-283, :381-383 | Mit geschlossenen Augen ist Weiteratmen nicht erreichbar, und eine vergessene Sitzung kostet Akku. | niedrig | **offen → KL-14:** RN-39 zeigt nur Pause und Beenden. | `SessionEngine` (Grenze), `:core:playback` (MediaSession) |
| ZT-12 | Die Erinnerung ist ein JobScheduler-Job ohne exakte Zeit. In Doze kommt sie spät, nach 3 h gar nicht, und nach einem Zeitzonenwechsel wird nicht neu geplant. | playback/ReminderScheduler.kt:31-74; AppContainer.kt:126 | „Zur gewählten Zeit“ stimmt nicht, und das Vertrauen geht verloren. | niedrig | **offen → KL-8:** RN-34 verspricht weiter „zur gewählten Zeit“. | `:core:playback` (`ReminderScheduler`, Klassenname eingefroren) |
| ZT-13 | Die Erinnerung klingelt auch mitten in einer laufenden Sitzung (IMPORTANCE_DEFAULT). | playback/ReminderJobService.kt:125-158 | Ein Benachrichtigungston mitten in der Stille. | mittel | **offen → KL-8** | `ReminderJobService` liest `AppState`/`EngineState` |
| ZT-16 | Der Import liegt in `remember`, der Hinweis in `rememberSaveable`. Nach dem Drehen ist die Vorschau weg, der Hinweis bleibt. | ui/settings/PatternTransfer.kt:65-78 | Unklar, ob schon etwas übernommen wurde. | niedrig | **gelöst:** ein ViewModel je Seite (ADR 2026-11-27) | `SicherungViewModel` (`:feature:einstellungen`) |
| ZT-17 | Der Import erkennt Muster an Anlagezeit und Zahlen. Bearbeitete Muster kommen als Dublette dazu, Befinden aus der Datei wird nicht übernommen. | data/SavedPatternsRepository.kt:170-176, :353-358; data/LogbookRepository.kt:39-51 | Nach dem Zurückspielen muss man von Hand aufräumen. | niedrig | **offen:** Identität über eine feste ID (Sicherung v3) | `:core:data` (`PatternBackup`), Schema mit E-9 |
| ZT-19 | Die Meditation tickt alle 33 ms unter Wakelock, auch bei dunklem Bildschirm. Die Benachrichtigung wird jede Sekunde neu gepostet, und der Kreis bekommt nur 30 Bilder pro Sekunde. | playback/MeditationController.kt:458, :476, :550; playback/PlaybackService.kt:133-140 | Lange Meditationen kosten unnötig Akku, und der Kreis ruckelt. | niedrig | **teilweise:** `MonotonicClock`, Politik aus `EngineState` (B7, B10). Messung fehlt | `SessionEngine` + `:core:playback` |
| ZT-20 | Der Wechselton entfällt schon, wenn die Stimme nur installiert ist. Das Modell lädt erst im Countdown, und say() verwirft verspätete Ansagen. | playback/SessionAudioCoordinator.kt:215-219, :271, :303; cue/PhaseVoice.kt:26-46 | In den ersten Atemzügen fehlt die Führung. | niedrig | **teilweise:** „eine Stimme je Plan“ (B6). Ton bleibt, bis die Stimme bereit ist → KL-15 | `:core:playback` (Stimmen-Adapter) |

## 5. Muster hinter den Fehlern

| # | Ursache | zeigt sich in | Antwort im Atemraum |
|---|---|---|---|
| U1 | **Wählen und Lesen vor dem Atmen.** Der Start hängt an einer Detailseite, und vorne stehen Liste, Chips, Filter und Warnungen. | AB-01, AB-02, SA-04, SA-07, SA-08, SA-19, SB-20 | Die Form im Raum ist der Start (1 Tipp). Die Tafel liegt darunter, nie davor. |
| U2 | **Zwei Ablauf-Controller statt eines Bogens.** Die Verbindung „Atmen → Stille“ steckt in `SilenceAfterBreath` und an drei Stellen. Ende, Fehler, Fokus und „Nochmal“ verhalten sich je Controller anders. | AB-11 … AB-14, AB-27, ZT-02 … ZT-05, ZT-19, ZT-20, SB-19, SA-11 | `SessionEngine` mit einem Plan aus Segmenten. Achtung: Regel 12 erbt AB-11 (KL-3). |
| U3 | **Eine Sache, mehrere Namen, und Zahlen statt Wörtern.** Stille/Meditation/Stoppuhr, Atemkreis/◉, Tagesmuster, Yoga/Pranayama/Lehre, Sekunden im Namen, Runden, Serie. | SA-10, SA-11, SA-17, SA-18, SA-20, SA-24, SA-25, SB-03, SB-08, SB-09, SB-12, SB-16, AB-25 | Eine Begriffsliste v3 (KL-6) und „Gefühl vor Zahl“. Die Tafeln tragen einen Teil noch mit (RN-13, -21, -24, -26, -27). |
| U4 | **Zustand am falschen Ort.** Reiter-Merker, `remember` statt ViewModel oder Datenbank, CLEAR_TASK, Benachrichtigung ohne Ziel, kein Zwischenstand. | AB-04, AB-06, AB-07, AB-15, SB-01, ZT-04, ZT-14, ZT-15, ZT-16 | Ein Stapel, ein ViewModel je Seite, `AppState`, Overlay ohne Route, Checkpoint (E-9). |
| U5 | **Theorie neben dem Üben, Sackgassen und Sprünge ohne Rückweg.** Begriffe und Zeitstrahl ohne Weg zur Übung, Leerzustände ohne Weg, ein wachsender Stapel, Fokus, der nicht folgt. | AB-18 … AB-20, AB-24, SB-22, SB-23, SA-14, SB-25 | Tiefe ≤ 2 (N2), „Siehe auch“ und „setzt hier an › Übung“, ein Satz und ein Weg je Leerzustand (RN-42). |
| U6 | **Prüfungen messen Wörter, nicht Überdeckung, Wege und Inhalte.** Gates finden keine Grafik über Text, keine Tippzahl, keinen verlorenen Fokus. health-claims.txt kennt keine Therapievergleiche. | SA-01, SA-02, SA-06, SA-09, ZT-18, AB-02 | Neue Gates ÜBERDECKT, WEG (Tipps je Kern-Aufgabe), FOKUS-SPRUNG und mehr Muster in health-claims (Schritt 5). |

## 6. Ziel

### 6.1 Je Ablauf

Tipps ab geöffneter App, Gesten zählen wie Tipps. „Heute“ ist gezählt in §2, das Ziel kommt aus gesamtkonzept.md §3.

| Ablauf | heute | Soll-Weg | Tipps |
|---|---|---|---|
| K1 Sofort atmen | 2 (Karte → Starten), Wiederkehr 2–3 | Raum: Tipp auf die Form, Countdown, Atmen. Beim Erststart erst „Verstanden“ (RN-32). | **1**, Erststart ≤ 2 |
| K2 Nach Befinden | 3, intensiv 4 | Raum: Wort → Band der Übung (RN-2), Countdown. Intensiv mit Dialog RN-17. | **2**, intensiv 3 |
| K3 Nur Stille | 2 (Tab → Starten), mit Stimme bis 9 | „Lieber nur Stille“ → Blatt RN-23 mit letzter Wahl → Beginnen. Eine geladene Stimme ist sofort gewählt. | **2**, einrichten ≤ 4 |
| K4 Atmen → Stille → Nachspüren | 0 bis zur Stille nur mit Schalter, Ende uneinheitlich | Atmen mündet von selbst oder per „In die Stille“ (RN-4 → RN-25 → RN-5), ein Wort oder eine Zone, „Zurück in den Raum“. | **0** bis zur Stille, ≤ 2 bis zum Raum |
| K5 Verstehen | Detail → Aufklapper, Figur über Text bei 2,0 | „Unter der Form“ → Tafel RN-3 → „Am Körper“ → RN-8. | Tafel **1**, Zone **2** |
| K6 Wiederfinden | 3–5, Tagesmuster nachher verloren | Mehr → Meins → „Tut mir gut“ → Tafel → Beginnen. Erinnerung und Shortcut legen die Übung als Form in den Raum. ◉ und „In Meins“ auch am Ende. | in der App ≤ 4, von außen **1** |
| K7 Bestimmte Übung | Suche → Wort → Karte → Starten (4) | Mehr → Alle Übungen (Register oder Suche) → Tafel → Beginnen, eigene Muster eingeschlossen. | Tafel ≤ 4, Start ≤ 5 |
| K8 Eigenes Muster | über Meins unerreichbar, wenn leer (SB-01) | Mehr → Meins → „Neues Muster“ → Startpunkt → Editor → Speichern. | ≤ 6 |
| K9 Zurückschauen | Meins → Logbuch → Eintrag → Wort (4) | Mehr → Meins → Ganzes Logbuch → Eintrag (RN-30). | ≤ 4 |
| K10 Einstellen | Stimme 9, Abend-Erinnerung 52+ | Mehr → Einstellungen → Zeile. Erinnerung mit Zeitwähler, Stimme mit „Laden = Wählen“. | ≤ 3 bis zur Einstellung, Erinnerung ≤ 6 |

### 6.2 Je Seitentyp (designsystem-v3.md §5)

| Typ | Ziel in einem Satz | löst |
|---|---|---|
| Raum | Eine feste Seite ohne Scrollen. Die Form ist der Start, dazu ein Vorschlag mit Grund und vier Befindenswörter, keine Liste. | U1. AB-01, AB-02, SA-07, SA-08, SA-10, SA-19 |
| Schicht | Höchstens ein Knopf, Steuerungen gelten sofort. Abhängige Wahlen schließen sich gegenseitig aus, statt still nichts zu tun. | AB-09, AB-10, SB-16 … SB-18 |
| Tafel | Sekunden nur in der Mechanik. Die Anleitung kommt aus dem Plan, Vorsicht steht zweimal (oben und vor dem Start), „Beginnen“ nennt Dauer und Stille. | SA-01, SA-03, SA-04, SA-13, SA-23, SA-28 |
| Liste | Bänder statt Karten und Reiter. Jeder Leerzustand hat einen Satz und einen Weg, keine Serie, Zahlen nur als Tage und Minuten. | SB-01 … SB-09, AB-04, AB-24, AB-25 |
| Vollbild-Ablauf | Ein Bogen Atmen → Stille → Nachspüren aus einem Kern, ohne Sekunden. Jeder Zustand ist sichtbar unterscheidbar, jede Geste hat einen Knopf, und es gibt eine gedrosselte Live-Region. | U2. AB-11 … AB-17, SA-02, SA-11, SA-12, SA-25, ZT-02 … ZT-10 |
| Einstellungen | Gruppen als Fragen der Person. Was nicht wirkt, hat einen Knopf zum Beheben, und Datenschutz steht dort, wo Daten das Gerät verlassen. | SB-26 … SB-34, AB-23 |
| Lese-Kapitel | Jedes Kapitel endet in „setzt hier an › Übung“. Sprünge setzen den Fokus, die Figur ist barrierefrei und respektiert die Bewegungseinstellung. | U5. AB-19, SB-20 … SB-25, SA-14 |

## 7. Konkretes Vorgehen

Tore nach [VORGEHEN.md](../VORGEHEN.md) §3. Fundament und Konzept laufen zweigleisig (Entscheidung 2026-12-01). Jede
Scheibe wächst hinter `v3Ui` im Debug-Build „Atemkraft 3 (Vorschau)“ ([v3-migration.md](../spec/v3-migration.md)).
Push, Tag und Release gibt es nur mit Zusage (PROZ-04).

### Schritte

| # | Schritt | Ergebnis | hängt an | Prüfung | Tor |
|---|---|---|---|---|---|
| 1 | **Entscheidungsrunde** E-1 … E-10 (unten) | Antworten mit Datum in DECISIONS.md und im Inventar (GEST-05). vision.md und gesamtkonzept.md werden „Entschieden“. | – | Jede Frage beantwortet oder vertagt mit Datum. | **G0** (E-1) |
| 2 | **Pflege 2.x** (nur bei E-10 = ja): SA-01 Figur über Text, SB-01 Reiter in Meins | Patch im Altbau, optional Zwischenstand v2.12 | 1 (E-10) | `scripts/check.sh` grün. Screenshot fs200 08_detail_* ohne Überdeckung, 13_eigene_leer mit wählbarem Reiter. | – (PROZ-04) |
| 3 | **Konzept-Lücken schließen** KL-1 … KL-16 (Tabelle unten) | Tafeln nachgezogen und gerendert (GEST-07), Begriffsliste v3, ablauf-kern Regel 12 geändert, „Lücken in den fertigen Tafeln“ (abdeckung.md) gefüllt. RN-Tafeln und RN-stil liegen im Repo (GEST-13, gesamtkonzept F6). | 1 | Jeder Befund in §2–§4 hat ein Ziel ≠ „offen“. abdeckung.md hat 0 offene Zeilen. Jede Kern-Aufgabe hat Weg, Objekt und Zielwert. | **G1**, **G2** |
| 4 | **Klicktest durch den Eigentümer** am verlinkten RN-Prototyp, 3–5 Personen, K1–K10 | Tipps, Erfolg und SUS je Aufgabe, Abweichungen ins Inventar | 3 | Zielwerte §6.1: Aufgabenerfolg ≥ 4 von 5, SUS ≥ 80, kein Abbruch K1 → K4. 4 von 5 finden „Unter der Form“ und Meins. | **G3** Raum und Kern-Ablauf |
| 5 | **Fundament** (parallel ab 1): Phase 2 Modulumzug, `SessionEngine` mit allen Pflichtfällen, `:core:designsystem` im Look D, neue Gates ÜBERDECKT, WEG, FOKUS-SPRUNG, health-claims-Muster für Therapievergleiche | Module nach adr-nachtrag §1, Kern-Tests grün. Behebt im Kern AB-27, ZT-03, AB-14 und die Regel für ZT-05. | 1 (E-9 für Checkpoint) | `check.sh` grün, Referenzbilder unverändert, zwei Release-Builds bitgleich. Das Gate ÜBERDECKT findet SA-01 im Altbau (Gegenprobe). | G2 (Architektur) |
| 6 | **Scheibe 1: Raum → Atmen → Stille → Nachspüren** (RN-1, -2, -32, -22, -18, -4, -19, -20, -25, -5, -21, -39). Die Lasche „Unter der Form“ führt auf eine Minimal-Tafel (Mechanik und Beginnen). | Vorschau-App mit dem Kern-Ablauf. Löst AB-01, AB-02, AB-11 … AB-17, AB-26, SA-02, SA-07, SA-08, SA-10, SA-11, SA-12, SA-19, SA-25, ZT-02, ZT-05, ZT-08 … ZT-10, ZT-14, ZT-18 | 4, 5 | Gates grün inkl. ÜBERDECKT, WEG K1 = 1, K2 = 2, K4 = 0. R-AUDIO und TalkBack am A54. Nachtest K1/K4 am Gerät. | **G4** Raum, Vollbild |
| 7 | **Scheibe 2: Meins, Logbuch, Eintrag, Muster des Tages, Editor** (RN-6, -29, -30, -42, -26, -27, -28, -31). Die meisten mittleren Befunde liegen hier. | Löst **SB-01**, SB-02 … SB-13, AB-03 … AB-06, AB-08, AB-22, AB-24, AB-25, SA-17, ZT-15, ZT-17 | 6. Seitenkonzept und Klicktest K6, K8, K9 vorab (zweigleisig) | Gates. WEG K6 ≤ 4, K8 ≤ 6, K9 ≤ 4. Leerzustände mit je einem Weg. Upgrade-Fixture mit Logbuch und Mustern. | G3 → **G4** |
| 8 | **Scheibe 3: Tafel, Anpassen, Sicherheit, Körper-Verweis** (RN-3, -15, -16, -17, -40, -41) | Löst **SA-01**, SA-03 … SA-06, SA-13, SA-23, SA-28, AB-18 | 6. Inhalte-Pass KL-12 vorab | Gate ÜBERDECKT bei 2,0 und quer. Anleitung = Plan (Test). health-claims grün. K5: Tafel 1 Tipp. | G3 → **G4** |
| 9 | **Scheibe 4: Stille einrichten, Klang & Stimme, Stimmen, Einstellungen, Erinnerung, Sicherung, Über** (RN-23, -24, -11, -33 … -36) | Löst AB-07, AB-09, AB-10, AB-23, SB-15 … SB-18, SB-26 … SB-34, ZT-12, ZT-13, ZT-16 | 7 | K3 ≤ 4 mit Stimme, Erinnerung ≤ 6 Tipps. SECURITY.md und PRIVACY.md im selben Commit (SEC-PRIV-04). | G3 → **G4** |
| 10 | **Scheibe 5: Wissen, Körper, Begriffe, Yoga-Lehre, Alle Übungen, Suche** (RN-7 … -10, -13, -14, -37, -38) | Löst AB-05, AB-19, SA-09, SA-14, SA-18, SA-20, SA-24, SB-20 … SB-25 | 8 | Gate FOKUS-SPRUNG. WEG K5 Zone 2, K7 ≤ 5. Jedes Kapitel hat einen Weg zur Übung. | G3 → **G4** |
| 11 | **Umschalten** nach v3-migration §4 | Alle Seiten erfüllen SEITE-01 … 08 mit Gerätedurchsicht, Upgrade-Test 2.11 → 3.0 bestanden, `v3Ui` im Release an, der Altbau ist paketweise gelöscht. | 6–10 | Nachtest K1–K10 am Gerät mit denselben Personen, Zielwerte §6.1. | G4 alle Seiten, dann G5 (nur mit Zusage) |

Hohe Befunde: **SA-01** → Schritte 2, 5 (Gate) und 8. **SB-01** → Schritte 2 und 7.

### Entscheidungen des Eigentümers (Schritt 1)

| E | Frage | Empfehlung | betrifft |
|---|---|---|---|
| E-1 | G0: Vision und Erfolgsmaße bestätigen (K1 = 1 Tipp, Erststart ≤ 2; 4 von 5 finden „Unter der Form“ und Meins)? | ja | alle, §6.1 |
| E-2 | Leitplanken v3 als eigener Schritt: Glut statt Neon, Atkinson statt Material-Schrift, Familie und Charakter nur als Wort (abdeckung F6, F13)? | ja, vor Schritt 5 | SA-23, Designsystem |
| E-3 | Serie „N Tage in Folge“ in v3 streichen, `show_streak` bleibt lesbar (F1)? | ja. „An vier Tagen, zusammen etwa 50 min“ bleibt. | AB-25, SB-05, SB-06 |
| E-4 | Was steht vorne, und wohin führen Erinnerung und Shortcut (F3, KL-1)? | Raum ab Werk mit dem Vorschlag nach Tageszeit. Erinnerung, „Zuletzt“ und „Resonanz“ legen die Übung als Form in den Raum (1 Tipp). Die Sitzungs-Benachrichtigung führt direkt ins Vollbild. | AB-01, AB-02, AB-22 |
| E-5 | Zahlen beim Atmen: Sekunden, Ring, „Runde x von y“ (F4, sinne Frage 5)? | keine im Vollbild, „Wo bin ich?“ sagt sie. Die Pause zeigt die Zeit (RN-19). | SA-02, ZT-18 |
| E-6 | Ende: gleiche Regel für Atmen und Stille? „Nochmal“ und „Von vorne“ behalten? „Geschafft“ streichen (F7, F15)? | ab 60 s immer Nachspüren (überspringbar). „Nochmal“ wiederholt den ganzen Plan, „Von vorne“ entfällt, „Geschafft“ entfällt. | ZT-05, AB-12, AB-26, SA-25 |
| E-7 | ◉ und „In Meins“ am Ende, auch für Muster des Tages und Entwurf (F8, KL-2)? | ja, ◉ gilt dem gewählten Einstieg | AB-03, AB-13 |
| E-8 | Durchgehend „Stille“ statt „Meditation“, auch Shortcut und Benachrichtigung, IDs bleiben (F14, NF4)? | ja | SA-11, SB-16, SB-19 |
| E-9 | Neue gespeicherte Felder (Befinden vorher, Zone, Atemfigur, dunkel, Gesten) und `CheckpointPort` gegen Prozess-Tod (F12, B2)? | ja, nur lokal, mit Sicherung v3 und Datenschutz-Texten im selben Commit | ZT-04, ZT-17 |
| E-10 | SA-01 und SB-01 noch im Altbau beheben (Schritt 2)? | ja, beide klein und hoch, sie betreffen alle bis zur Umschaltung | SA-01, SB-01 |

### Konzept-Lücken (Schritt 3), Fehler, die das Ziel noch mitträgt

| KL | Lücke | Beleg im Konzept | Soll | Befunde |
|---|---|---|---|---|
| KL-1 | Das Ziel der Einstiege von außen steht dreifach verschieden da. | RN-39 „startet direkt das Atmen“, navigation.md §6 „Raum mit Übung als Form“, adr-nachtrag §2 `TafelRoute` | eine Regel nach E-4 in allen drei Quellen | AB-02, AB-22 |
| KL-2 | Am Ende fehlt ◉, und Muster des Tages und Entwurf lassen sich nach dem Üben nicht sichern. | RN-5, RN-21 ohne ◉; RN-26 nur vorher | ◉ bzw. „In Meins“ am Nachspüren | AB-03, AB-13 |
| KL-3 | Die Stille nach dem Atmen erbt die Wahl der Meditation. | adr-nachtrag §6 Regel 12 | Eigene Vorgabe (Gong Start und Ende, ohne Stimme, nie „Zum Einschlafen“), sichtbar in RN-16 | AB-11 |
| KL-4 | In der Anleitung stehen Sekunden, die der Anpassung nicht folgen. | RN-15 „Ca. 4 s … 6 s“ gegen RN-16 7 s und SEITE-04 | Anleitung in Worten, Takt nur in der Mechanik und aus dem Plan erzeugt. „Beginnen“ nennt immer die Stille. | SA-03, SA-13 |
| KL-5 | Im Blatt „Klang & Stimme“ fehlen Abhängigkeiten, und die Begriffe sind mehrdeutig. | RN-24, RN-33 | „Stille“ als Anleitung umbenennen. „Ende“ hängt am Gong, „Zum Einschlafen“ nicht bei ∞. Body-Scan nur mit Stimme. „Laden“ = wählen und zurück ins Blatt. | AB-09, AB-10, SB-16 … SB-18 |
| KL-6 | Es gibt keine Begriffsliste v3, und Ziffern stehen in Namen. | RN-13 „Wie fühlst du dich?“, RN-26 „Tagesmuster 4·2·6“, RN-27 „Muster 4·12·8“, RN-2 englische Namen | Begriffsliste (STYLEGUIDE §11.1): ein Name je Sache, deutsche Namen, Namen ohne Ziffern, eine Frage zum Befinden. Eigene Muster in Suche und Register. | SA-10, SA-17, SA-18, SA-20, SA-24, SB-12, AB-05 |
| KL-7 | Die Ende-Regel ist offen, ebenso „nochmal, aber anders“. | RN-19 „Von vorne“, RN-21 „Nochmal“ | nach E-6. Am Ende zusätzlich „Anpassen ›“ als Blatt. | ZT-05, AB-26 |
| KL-8 | Die Erinnerung hat einen Stepper und verspricht Pünktlichkeit. | RN-34 „Uhrzeit je 15 min“, „zur gewählten Zeit“ | M3-Zeitwähler. Ehrlicher Satz („etwa zur gewählten Zeit“). Still während einer Sitzung. Stille als „zuletzt“. | AB-23, ZT-12, ZT-13 |
| KL-9 | Im Editor fehlen Rückgängig und ein sicherer Dialog. | RN-28 „Die Wahl ersetzt den Ablauf“; Dialog nicht gezeichnet | „Rückgängig“ nach dem Startpunkt. Dialog Speichern · Weiter bearbeiten · Verwerfen. Der Entwurf übersteht das Wegwischen. | SB-13, AB-08, AB-06 |
| KL-10 | Bei den Stimmen fehlt die Gerätestimme. | RN-33 | Zeile „Stimme des Geräts“ wählbar, Lizenz in einem Satz | SB-28, SB-29 |
| KL-11 | Der Sicherung fehlt ein Hinweis zu den Daten, den Einstellungen Zeilen. | RN-35, RN-11 (abdeckung Lücken 152–170) | „Die Datei ist nicht verschlüsselt und enthält dein Befinden.“ Status neben dem Knopf. „Logbuch leeren“, Klang in RN-11. | SB-04, SB-26, SB-32, SB-33 |
| KL-12 | Ein Inhalte-Pass in Laiensprache fehlt. | RN-15 „HRV, Baroreflex, RSA“; SKY-Text | Körper- und Studientexte für Laien, kein Therapievergleich, Charakter nach dem Ablauf. Neue Muster in health-claims.txt. | SA-05, SA-06 |
| KL-13 | Es fehlen A11y-Regeln für Sprünge, Körperfigur und schnelle Phasen. | designsystem-v3 §5.2 | Ein Sprung setzt den Fokus. Die Figur hat Zustand „gewählt“, eine Ansage und folgt der Animator-Skala. Die Live-Region ist wie die Stimme gedrosselt, mit TalkBack spricht nur eins. Begriffe führen zur Übung. | SA-14, SB-21, SB-23, SB-25, ZT-08, ZT-09, AB-19 |
| KL-14 | Das offene Halten ist von außen nicht bedienbar. | RN-39 nur Pause und Beenden | „Weiter“ in der Benachrichtigung, Kopfhörertaste = Weiter, Grenze für das Warten | ZT-10 |
| KL-15 | Ein Zustand „Ton fehlt“ ist nicht gezeichnet. | RN-4 Statuszeile | „Ton pausiert, tippen zum Fortsetzen“. Wechselton, bis die Stimme bereit ist. | ZT-02, ZT-20 |
| KL-16 | Zustände fehlen bei Schrift 2,0 und quer. | RN-41 nur Raum und Tafel, RN-40 ohne Listen und Stille | Vollbild, Alle Übungen und Stille-Blatt bei 2,0 und quer | SA-01, SA-02, SA-09, SB-15, ZT-18 |
