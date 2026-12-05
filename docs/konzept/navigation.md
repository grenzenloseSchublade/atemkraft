# Atemkraft 3 – Navigation (E3)

Stand: 2026-12-01 · Status: **Entwurf** · Ebene E3 nach [GESTALTUNG.md](../GESTALTUNG.md) §1, Schritt 3 (§5). Stützt
sich auf [gesamtkonzept.md](gesamtkonzept.md) (E1) und [objekte.md](objekte.md) (E2), beide Entwurf. Richtung
„Atemraum“ ([DECISIONS.md](../DECISIONS.md) 2026-11-30, [vision.md](vision.md)): ein Raum ohne Tabs, „Mehr“ als Schicht,
Tiefe auf Wunsch. Löst für v3 [spec/navigation.md](../spec/navigation.md) ab (§11); bis zur Umschaltung gilt jene für
2.x. Kürzel wie in [gesamtkonzept.md](gesamtkonzept.md). Tafeln RN-1 … RN-57 in [tafeln/](tafeln/). Nachgezogen am
2026-12-01 nach der Entscheidung des Eigentümers (DECISIONS 2026-12-01: schneller Weg für Wiederkehrende, „Beenden“ immer
erreichbar, „Beim Atmen dunkel“ ab Werk aus, Tonverlust spürbar) und dem Ablauf-Kern (`build/v3-fundament`).

## 1. Grundsätze

| # | Regel | Quelle |
|---|---|---|
| N1 | **Ein Raum, ein Stapel.** Der Raum (RN-1) ist Start und Ziel jedes Wegs; es gibt keine Tabs und keine Leiste. | D30 |
| N2 | **Tiefe ≤ 2.** Über dem Raum liegen höchstens zwei Seiten. Schichten, Blätter, Dialoge und Vollbilder zählen nicht, öffnen aber keine weitere Seite. **Querverweise als Blatt (entschieden 2026-12-02):** Übung, Begriff und „Siehe auch“ aus Lese-Seiten (Yoga-Lehre, Wissen, Körper, Begriffe) und aus der Tafel öffnen ein Blatt (Kurz-Tafel mit Kurve, Studienlage, „Beginnen“ und „Ganze Tafel ›“; Begriff-Blatt); Zurück bleibt an der Lesestelle samt Scrollstand. **Gebaut 2026-12-03 (UX-Paket 5):** Übung aus Yoga-Lehre, Körper (auch aus dem Zonen-Blatt), Begriffen und „Siehe auch“ der Tafel → Kurz-Tafel (`PlatePeekSheet`, ein Blatt der Schale über ihrer Seite). Einzelne Begriffe öffnet heute nur die Tafel, dort schon als Blatt. **Lese-Pfad (2026-12-04, Vorgabe nach Empfehlung; Eigentümer 2026-12-03: „Zurück beendet direkt, und man findet die Stelle nie wieder“):** Tiefe ≤ 2 gilt für die Bereiche (Meins, Einstellungen, „Alle Übungen“). Lese-Seiten (Wissen, Körper, Yoga-Lehre mit Inhalt und Kapitel, Begriffe), die Tafel aus „Ganze Tafel ›“ und ein Editor aus der Lehre legen sich obenauf – N4 geht vor: Zurück führt Schritt für Schritt dorthin, woher man kam, an die Lesestelle. Jede Lese-Seite liegt höchstens einmal im Stapel (ein Verweis auf eine offene führt zu ihr zurück – der Körper zeigt dann die gefragte Schicht und Zone –, ein anderer Begriff ersetzt die Begriffe samt allem darüber); von der Lehre höchstens Inhalt und ein Kapitel; so bleibt der Weg begrenzt. **Die Lehre räumt kein Verweis ab (Prüfung 2026-12-04):** Liegt die gefundene Seite (oder die Tafel derselben Übung) unter der Lehre, kommt sie ein zweites Mal obenauf – höchstens einmal über der Lehre, denn der nächste Verweis findet diese; „Anpassen“ am Ende einer Übung aus einer Lese-Seite und „Speichern“ eines Editors aus der Lehre legen die Tafel ebenso über die Lesestelle. Räumt ein solcher Weg einen Editor mit ungespeichertem Entwurf ab, wartet der Entwurf auf die Nachfrage „Muster speichern?“ (F-01); die Lehre aus dem Editor kommt als Blatt. | V Regel 1, Auftrag, [DECISIONS](../DECISIONS.md) 2026-12-02, 2026-12-04 |
| N3 | **Während des Atmens keine Tiefe.** Vollbilder der Sitzung führen nur zu Pause, Stille, Ende oder hinaus; nie zu einer Seite. | V Regel 4 |
| N4 | **Zurück führt dorthin, woher man kam**, mit Vorschau (Predictive Back); abgefangen wird nur, wo sonst etwas verloren ginge. | GESTALTUNG §6, I-315 |
| N5 | **Jede Geste hat einen Knopf**: „Unter der Form“ ziehen oder tippen, „Wo bin ich?“ lang drücken oder tippen, verkleinern nach unten wischen oder den Pfeil oben tippen; „In die Stille“ ist nur Kachel und TalkBack-Aktion, ohne Geste. **Entschieden 2026-12-02:** Der Wisch nach unten verkleinert die Sitzung (wie überall in Android) statt in die Stille zu gehen; „In die Stille“ bleibt Kachel und TalkBack-Aktion, in den ersten 8–10 s der Stille führt eine leise Zeile „Zurück zum Atmen“ an dieselbe Stelle zurück, „Von vorne“ bekommt einen gleichwertigen Rückweg. **Gebaut 2026-12-03 (UX-Paket 2):** Wisch nach unten verkleinert beim Atmen und in der Stille; 10 s lang „Zurück zum Atmen“ bzw. „Zurück zur vorigen Stelle“ (mit Bedienhilfe die empfohlene Zeit des Systems), der Eintrag kommt erst nach der Frist. | D30, RN-Notizen, [DECISIONS](../DECISIONS.md) 2026-12-02 |
| N6 | **Einstiege von außen nur mit fester Aktion**, ohne Daten (SEC-PLAT-02); jeder landet im Raum oder in der laufenden Sitzung. | SECURITY.md, [spec/navigation.md](../spec/navigation.md) |

## 2. Schichten von unten

Die App ist wie ein Raum mit Schichten gebaut: unten der Raum, darüber, was man hervorholt; die Sitzung liegt über
allem. Richtungen haben eine Bedeutung: **nach oben ziehen = darunter schauen** (Verstehen), **nach unten = zur Ruhe**
(Stille, Schließen).

| Schicht | Was | RN | Geste und Knopf |
|---|---|---|---|
| 0 Raum | Gruß, Form mit Vorschlag nach Tageszeit, „Zuletzt“ und „Tut mir gut“ (schnell wieder), „Lieber nur Stille“, „Wie ist dir gerade?“, „Unter der Form“, „Mehr“ | RN-1 | „Zuletzt“ beginnt (Countdown), „Tut mir gut“ öffnet die Schicht RN-44; läuft eine Übung minimiert, führt „Unter der Form“ zu ihrer Tafel, bei einer eingerichteten Stille zu „Stille einrichten“ (gebaut 2026-12-03) |
| 1 Schicht im Raum | „Wie ist dir gerade?“ entfaltet sich im Raum (Vorschläge zum Wort); „Tut mir gut“ zeigt die gemerkten Übungen, ein Tipp beginnt | RN-2, RN-44 | Wort bzw. „Tut mir gut“ tippen; zu: ✕, Zurück oder Wort erneut |
| 1 Schicht über dem Raum | **Mehr** (Meins, Wissen, Alle Übungen, Einstellungen), Erststart einmalig | RN-12, RN-32 | „Mehr“ oben; zu: nach unten, Griff, Zurück |
| 2 Seiten | Ebene 1 und 2 (§3) | RN-3, RN-6, RN-7, … | „Unter der Form“ ziehen oder tippen; Bänder |
| 3 Blätter, Dialoge | Stille einrichten, Anpassen, Klang & Stimme, Ton und Welle (Stille), Klang fein einstellen (Einstellungen), Führen mit (Sitzung, über dem Vollbild; pausiert sie), Eintrag, Muster des Tages, Startpunkt, Begriff, Studienlage, Kurz-Tafel, Zonen-Blatt, Uhrzeit; Dialog Sicherheit, Ersetzen, Speichern, Logbuch leeren | RN-23, -16, -24, -50, -30, -26, -28, -52, -48, -54, -17, -51, -57 | zu: ✕, nach unten, Zurück |
| 4 Vollbild | Sitzung (Countdown, Atmen, Pause, Halten offen, Ton fehlt, Stille nach dem Atmen, Stille, Nachspüren, vorzeitig beendet, Ende aktivierend); Editor als Werkzeug | RN-18, -4, -45c, -19, -20, -43, -45a, -25, -5, -45b, -21 (Gesamtbild RN-45); RN-27 | Sitzung: Zurück minimiert, „Beenden“ immer als Kachel |
| 5 Rand | Mini-Leiste der laufenden Sitzung über Schicht 0–3 | RN-22 | tippen öffnet, nach oben öffnet |
| außen | Benachrichtigung, Sperrbildschirm, Shortcuts, Kopfhörertaste | RN-39 | §6 |

## 3. Orte und Tiefe

**Ebene** = Seiten über dem Raum. **Typ** = Vorschlag für E4 (STYLEGUIDE §4.6; „Raum“ ersetzt TabStart). Eine Seite der
Ebene 2 öffnet Verweise auf Übungen, Zonen und Begriffe als **Blatt** (Kurz-Tafel mit Kurve, Studienlage und Beginnen;
Zonen-Blatt; Begriff-Blatt), damit N2 und N4 zugleich halten (NF1, entschieden 2026-12-02: Blatt; gebaut 2026-12-03). Die
Blätter des Raums („Wie ist dir gerade?“, „Tut mir gut“) bleiben gewählt, während eine Tafel daraus darüber liegt, und stehen
beim Rückweg wieder da (erst, wenn der Raum wieder oben liegt; Beginnen oder Schließen nimmt sie weg).

| Ort | RN | Art | Ebene | erreicht von | Typ |
|---|---|---|---|---|---|
| Raum | RN-1, RN-2 | Raum | 0 | Start, jedes Ende | Raum (neu) |
| Mehr | RN-12 | Schicht | 0 | Raum | Dialog (Blatt) |
| Erststart | RN-32 | Schicht, einmalig | 0 | erster Start | Flow |
| Tut mir gut (schnell) | RN-44 | Schicht | 0 | Raum „Tut mir gut“ | Dialog (Blatt) |
| Tafel | RN-3, RN-15, RN-49, RN-17, RN-47 | Seite | 1 aus Raum; 2 aus Alle Übungen, Meins | „Unter der Form“, RN-2 und RN-44 „Unter der Form“, Zeilen | Detail |
| Meins | RN-6 | Seite | 1 | Mehr | Collection |
| Wissen | RN-7 | Seite | 1 | Mehr | Reading |
| Alle Übungen, Suche, Anlässe | RN-13, RN-14, RN-46 | Seite (Suche und Anlass sind Zustände derselben Seite) | 1 | Mehr, RN-2 „Alle Übungen“, Wissen | Collection |
| Einstellungen | RN-11 | Seite | 1 | Mehr | Settings |
| Körper (Anatomie, Energetik als Umschalter) | RN-8, RN-9, RN-10 | Seite | 2 | Tafel (Ebene 1), Wissen | Reading |
| Logbuch | RN-29 | Seite | 2 | Meins | Collection |
| Muster-Tafel | RN-31 | Seite | 2 | Meins | Detail |
| Yoga-Lehre (Inhalt), Begriffe | RN-38, RN-56 (RN-37 Brett) | Seite | Lese-Pfad (N2) | Wissen, Über, Tafel, Körper, „Alle Übungen“, Yoga-Lehre | Reading |
| Kapitel der Yoga-Lehre | RN-38 (je ein Abschnitt) | Seite | über ihrem Inhalt | Inhalt, „Weiterlesen“ in Wissen, „Mehr in der Yoga-Lehre ›“ der Tafel (mit Karte) | Reading |
| Stimmen, Erinnerung, Sicherung, Über | RN-33, RN-34, RN-55 (Zustände RN-35), RN-36 | Seite | 2 | Einstellungen; Sicherung auch aus Meins und Logbuch, Über auch aus Mehr | Settings, Reading |
| Stille einrichten, Anpassen, Klang & Stimme, Ton und Welle, Eintrag, Muster des Tages, Startpunkt | RN-23, RN-16, RN-24, RN-50, RN-30, RN-26, RN-28 / RN-52 | Blatt | – | Raum „Lieber nur Stille“; Tafel und Ende; RN-23; Einstellungen und RN-24; Meins, Logbuch; Alle Übungen, Meins, Yoga-Lehre; Meins „Neues Muster“ (RN-52), Editor (RN-28) | Dialog (Schicht, wie [designsystem-v3.md](designsystem-v3.md)) |
| Sicherheit | RN-17 | Dialog | – | Beginnen einer intensiven Übung | Dialog |
| Editor | RN-27 | Vollbild-Werkzeug | – | Startpunkt, Muster-Tafel, Muster des Tages | Tool |
| Sitzung | RN-18, RN-4, RN-45c, RN-19, RN-20, RN-43, RN-45a, RN-25, RN-5, RN-5b, RN-45b, RN-21 | Vollbild | – | Beginnen, „Zuletzt“, Shortcut „Zuletzt“; Benachrichtigung | Flow |
| Führen mit (Sitzung) | RN-4 (seit 2026-12-05 statt der Wort-Schalter) | Blatt über dem Vollbild | – | ∿ „Führen“ im Kopf beim Atmen und im Countdown; „Stimmen ›“ schließt, die Sitzung geht zur Leiste, „Stimmen“ öffnet (Zurück öffnet sie wieder); „Weiter atmen“ setzt fort, ✕ und Zurück lassen sie pausiert | Dialog |
| Mini-Leiste | RN-22 | Rand | – | Zurück in der Sitzung | – |

Längster Weg in einem Bereich: Raum → Mehr → Meins (1) → Logbuch (2). Auf dem Lese-Pfad liegt jede Lese-Seite höchstens
einmal im Stapel, etwa Raum → Wissen → Yoga-Lehre → Kapitel → Körper (Energetik) → Tafel; Zurück geht denselben Weg zurück.

## 4. Zurück und Predictive Back je Ort

Die App zielt auf API 36 und hat `enableOnBackInvokedCallback="true"` (Manifest): Die Systemvorschau läuft, `onBackPressed`
wird nicht mehr gerufen. Zurück wird darum nur über `OnBackPressedDispatcher` (Compose `BackHandler`,
`PredictiveBackHandler`) und den NavHost behandelt.

| Ort | Zurück führt zu | Vorschau | abgefangen? |
|---|---|---|---|
| Raum, nichts offen | Startbildschirm des Systems; eine laufende Sitzung läuft weiter (Benachrichtigung) | System „zurück zum Startbildschirm“ | nein |
| Raum mit entfaltetem RN-2 | Raum, Wörter gefaltet | Vorschläge gleiten mit dem Finger zurück | ja, `PredictiveBackHandler`, nur solange entfaltet |
| Mehr, Blätter | Ort darunter | M3-Blatt folgt dem Finger und schrumpft | nein (M3 `ModalBottomSheet`) |
| Seite Ebene 1 | Raum mit offenem Mehr, wenn sie aus Mehr kam, sonst Raum | Seite gleitet zur Seite, Raum erscheint; die Tafel aus „Unter der Form“ (Lasche, Blätter des Raums) und Stille einrichten aus „Lieber nur Stille“ kamen von unten und gehen nach unten weg, der Raum bleibt stehen (§2, G9, Entscheidung 2026-12-02); bei „Bewegung reduzieren“ blenden die Seiten nur über | nein (NavHost) |
| Seite Ebene 2 | Seite Ebene 1, woher sie kam | wie oben | nein |
| Lese-Seite, Kapitel, Tafel auf dem Lese-Pfad | die Seite darunter, an ihrer Lesestelle (Scrollstand, offene Zeilen, Zonen-Blatt); ein Kapitel immer zum Inhalt der Yoga-Lehre | wie oben | nein; ein offener Aufklapper schließt nicht per Zurück (Zurück = Ebene) |
| Dialog | Abbrechen | keine (Dialog) | nein |
| Editor, unverändert oder Bearbeiten (Auto-Speichern) | Muster-Tafel bzw. Meins | wie Seite | nein |
| Editor, neues Muster mit Änderungen | Dialog „Muster speichern?“ | keine; bewusst, sonst ginge der Entwurf verloren | ja, `BackHandler` nur dann (I-315) |
| Countdown RN-18 | bricht ab, kein Eintrag; zurück, woher Beginnen kam | Vollbild schrumpft | ja, Abbruch ist eine Absicht des Kerns |
| Atmen, Pause, Halten offen, Stille RN-4, -45c, -19, -20, -45a, -25 | **minimiert**: Ort darunter mit Mini-Leiste; die Sitzung läuft | Vollbild schrumpft zur Mini-Leiste (Maßstab 1 → 0,9 zum unteren Rand, ein Drittel hinab, blendet aus; aus der Leiste wächst es ebenso heraus, G9; der Countdown nach „Beginnen“ blendet nur ein; bei „Bewegung reduzieren“ nur Überblenden) | ja; Beenden nur über die Kachel „Beenden“ (immer sichtbar) |
| Nachspüren, Ende RN-5, RN-5b, RN-45b, RN-21 | Raum („Zurück in den Raum“); Eintrag ist geschrieben, Befinden bleibt leer | Vollbild schrumpft | nein |

Ausnahme M3 für Vollbilder: Predictive Back soll eine Vorschau des Ziels zeigen; bei der Sitzung ist das Ziel der Ort
darunter mit Mini-Leiste, nicht das Ende der Sitzung (NF2).

## 5. Mini-Leiste während der Sitzung (RN-22)

| Frage | Regel |
|---|---|
| Wann | nach Zurück oder „Minimieren“ in einer laufenden, pausierten oder wartenden Sitzung; bis zum Ende |
| Wo | unten über dem Inhalt auf Raum, Schichten, Seiten und unter Blättern; quer ebenso, höchstens 600 dp breit und mittig; nicht über Vollbildern |
| Inhalt | Name der Übung, Phasenwort (ein, halten, aus, Stille), keine Sekunden; Knopf Pause/Weiter; Tipp oder Wischen nach oben öffnet das Vollbild |
| Im Raum | die Form atmet mit der laufenden Sitzung; ein Tipp auf die Form öffnet das Vollbild, startet nichts Neues (Vorschlag) |
| Zweite Sitzung | „Beginnen“ woanders fragt: „<laufend> beenden und <neu> beginnen?“. Der Kern ersetzt dann ohne Ende-Screen: Eintrag nach der Logbuch-Regel, danach `Idle`; `EndReason` kennt nur NATURAL und USER ([ablauf-kern.md](../spec/ablauf-kern.md)) |
| Tiefe | Minimieren ist die Wahl der Person; N3 gilt für das Vollbild, nicht für den Raum dahinter |
| Ende | läuft die Sitzung minimiert aus, öffnet sich Nachspüren nicht von selbst; die Mini-Leiste zeigt „Zu Ende · Wie ist dir jetzt? ›“ (NF3) |

### Beenden, „Beim Atmen dunkel“ und Tonverlust (Entscheidung 2026-12-01)

| Frage | Regel | RN |
|---|---|---|
| Beenden | In jeder laufenden Sitzung ist „Beenden“ erreichbar (beim Atmen das leise Wort in Zone E, in der Stille die Kachel „Beenden · nur hier“), nie nur in der Pause. **Mit Netz (Entscheidung 2026-12-02):** „Beenden“ pausiert sofort und fragt „Wirklich beenden?“ – „Weiter atmen“ groß, mit Fokus und als Vorgabe (auch Zurück und Wegtippen), „Beenden“ leise; ohne Antwort bleibt die Sitzung pausiert. Ebenso das ✕ der Mini-Leiste (öffnet das Vollbild mit der Frage) und „Beenden“ in der Benachrichtigung (öffnet die App mit der Frage, `ACTION_ASK_STOP`); ein Stopp über Kopfhörer oder Uhr (MediaSession) pausiert nur. In Ruhe und dunkel weckt der erste Tipp, auch auf „Beenden“. „Abbrechen“ im Countdown bleibt direkt (noch nichts begonnen, kein Eintrag). | RN-4, RN-45c, RN-19, RN-43, RN-45a |
| nach Beenden | ab 1 min Nachspüren mit „Nach 4 von 10 min beendet“, ◉, „Nochmal“, „Anpassen“, „Zurück in den Raum“; darunter kein Eintrag, zurück, woher Beginnen kam. Im Kern `Finished(USER)` für Atmen und Stille gleich. | RN-45b, RN-21 #frueh |
| Beim Atmen dunkel | ab Werk **aus** (RN-11). Eingeschaltet wird der Bildschirm nach 5 s schwarz, Welle, Ton und Stimme führen; „Beenden“ bleibt leise sichtbar, alle Knöpfe bleiben fokussierbar. Der erste Tipp weckt, danach heißt ein Tipp auf freie Fläche Pause/Weiter (Entscheidung 2026-12-02). Beim Hinschauen (ohne „dunkel“) zeigt und verbirgt ein Tipp auf freie Fläche die Knöpfe, Pause geht über den Knopf und die Form. | RN-11, RN-19 #dunkel |
| Tonverlust | Nimmt ein Anruf, eine andere App oder das Abziehen der Kopfhörer den Ton (RN-43 Fall 1, 2, 4), ersetzt eine Zeile die Führungszeile („Ton pausiert … Tippen, um ihn fortzusetzen“, in der Stille „Gong stumm“), eine Ansage (`role=status`) und zweimal kurz vibrieren, auch bei Welle aus; bei „Beim Atmen dunkel“ geht der Bildschirm dafür einmal an. Ein Tipp auf Zeile oder Ton-Knopf fragt den Ton neu an. Lädt die Stimme noch, führt der Wechselton. Quelle im Kern: `Active.soundLoss` (FOCUS, UNPLUGGED, MUTED; Unfreiwilliges geht vor). | RN-43 |

## 6. Einstiege von außen

| Einstieg | Ziel | Tipps bis Atmen | Regel |
|---|---|---|---|
| App-Start, kalt | Raum, Vorschlag nach Tageszeit („Am Abend schlagen wir Ruhiges vor.“), darunter „Zuletzt“ und „Tut mir gut“ | 1 (Vorschlag oder „Zuletzt“), „Tut mir gut“ 2 | immer Raum, nie die letzte Seite |
| App-Start, warm | wo man war (Stapel und Schicht bleiben, auch nach Drehen und Prozess-Tod) | – | Core App Quality; laufende Sitzung → Vollbild |
| App-Start nach Prozess-Tod während einer Sitzung | Raum, darüber das Vollbild der Sitzung **pausiert an derselben Stelle** („Die App wurde zwischendurch beendet. …“), „Weiter“ oder „Beenden“ (mit Eintrag nach der Logbuch-Regel); älter als 12 h: nur nachgetragen, nichts angeboten (E-9, gebaut 2026-12-03) | 1 („Weiter“) | Zwischenstand `no_backup/session_resume.json`, nicht in der Sicherung; der Dienst startet erst mit „Weiter“ (kein Start aus dem Hintergrund) |
| Erststart | RN-32 einmalig über dem Raum (Gesundheitshinweis, „nur auf dem Gerät“), dann Raum | 2 | keine Strecke; Erlaubnis für Benachrichtigungen erst nach der ersten Sitzung (B), zurück im Raum als ruhige Zeile mit „Erlauben“ und „Nicht jetzt“ – nie im Übergang zum Ende, nie über dem Nachspüren (UX-Prüfung 2026-12-02) |
| Erinnerung RN-39 | Raum mit der zuletzt geübten Übung als Form (wie der Shortcut „Zuletzt“, UX-Prüfung 2026-12-02, Befund 7); ohne Logbuch nur der Vorschlag | 1 | feste Aktion `openLast`, liest „zuletzt“ selbst (heute `ReminderJobService`); kommt nicht während einer Sitzung (RN-34) |
| Sitzungs-Benachrichtigung | Vollbild der laufenden Sitzung; Pause/Weiter und Beenden direkt | 0 | Sperrbildschirm ohne Übungsname (B); Kanal `meditation`, Nr. 2901 eingefroren |
| Shortcut „Resonanz-Atmung“ | Raum mit Resonanz als Form | 1 | ID `resonance`, Aktion `OPEN_RESONANCE` bleiben ([v3-migration.md](../spec/v3-migration.md)) |
| Shortcut „Stille“ | Stille einrichten RN-23 | 1 | ID und Aktion `meditation` bleiben; Beschriftung „Stille“ (NF4, gebaut 2026-12-03), ebenso die Beschreibung des Benachrichtigungskanals |
| Shortcut „Zuletzt: <Übung>“ | Vorschlag: beginnt wie „Zuletzt“ im Raum: Countdown RN-18, dann Atmen. **Gebaut 2026-12-03:** Raum mit der zuletzt geübten Übung als Form (ein Tipp beginnt sie, bis zum nächsten Beginnen; nichts beginnt von selbst, E-4 offen) | 1 | ID `last`, dynamisch; Regel aus RN-39 (KL-1). adr-nachtrag §2 nennt noch `TafelRoute` |
| Kopfhörertaste, MediaSession | Pause/Weiter ohne Bildschirm | – | wie heute |
| Deep Links (URL) | **keine** | – | keine `<data>`, kein App-Link (SEC-PLAT-02); Routen nur intern, typsicher (`@Serializable`, CODE-05) |
| Datei öffnen (Sicherung) | nur aus Sicherung RN-35 per Dateiauswahl des Systems | – | kein `ACTION_VIEW`-Filter |

## 7. Querformat

Niedrig heißt wie heute **Fensterhöhe unter 480 dp** (`Sizes.CompactHeightMax`, einmal im Rahmen gemessen). Ohne Tabs
gibt es keine Rail; die ganze Breite gehört dem Inhalt. Mindestens 120 dp Inhalt sichtbar (SEITE-03). Muster: M3
kanonische Layouts.

| Ort | quer | M3-Layout |
|---|---|---|
| Raum | Form links (etwa 40 %), Gruß, Vorschlag und Wörter rechts, scrollt | Supporting Pane |
| Mehr, Blätter | Blatt höchstens 640 dp breit, mittig | Bottom Sheet |
| Seiten (Meins, Wissen, Alle Übungen, Einstellungen, Logbuch, Lese-Seiten) | eine Spalte, höchstens 600 dp mittig; Kopf klappt beim Scrollen weg und kommt sofort zurück | Feed bzw. eine Spalte |
| Tafel, Muster-Tafel | Kurve und „Beginnen“ links fest, Text rechts scrollt | Supporting Pane ([designsystem-v3.md](designsystem-v3.md) nennt List-Detail; abzugleichen) |
| Körper | Figur links, Zonen-Text rechts | Supporting Pane |
| Sitzung | Form mittig, Knöpfe rechts senkrecht; Phasenwort unter der Form | eine Fläche |
| Editor | Kurve links, Werkzeug und Ablauf rechts | Supporting Pane |

## 8. TalkBack-Reihenfolge

Reihenfolge = Lesereihenfolge des Bildschirms, oben nach unten; Überschriften als `heading`, Schichten und Blätter mit
`paneTitle`, eine Live-Region je Zustandswechsel (Leitplanke 6).

| Ort | Reihenfolge |
|---|---|
| Raum | „Mehr“ (Kopf) → „Guten Abend.“ (Überschrift) → Form „Resonanz-Atmung beginnen, 10 Minuten, danach Stille“ → Grund des Vorschlags → Gruppe „Schnell wieder“: „Zuletzt geübt: <Übung>“, „Tut mir gut“ → „Lieber nur Stille“ → „Wie ist dir gerade?“ (Überschrift) → vier Wörter (Zustand gewählt/nicht gewählt) → „Unter der Form“ → Mini-Leiste |
| Mehr | paneTitle „Mehr“ → Schließen → Meins, Wissen, Alle Übungen, Einstellungen (je Name und Satz) → „Alles bleibt auf diesem Gerät.“ |
| Seite | Zurück → Titel (Überschrift) → Abschnitte mit Überschriften → Hauptaktion → Mini-Leiste |
| Tafel | Zurück → Name, Familie → Mechanik → Studienlage (Stufe als Text) → Lehre („Lehre · nicht untersucht“) → Am Körper → Siehe auch → Beginnen |
| Atmen | Minimieren → Name → Ton → Phasenwort (Live-Region, höflich, nur beim Wechsel, höchstens alle 2 s, schweigt, wenn die Stimme spricht) → Hinweis → Statuszeile Führung bzw. Tonverlust-Zeile (`role=status`) → Pause → „Wo bin ich?“ (auch als Knopf: sagt Phase und Restzeit) → „In die Stille“ → „Beenden“; „Beim Atmen dunkel“ (ab Werk aus) lässt alle Knöpfe fokussierbar |
| Nachspüren | „Wie ist dir jetzt?“ (Überschrift) → „Vorhin: angespannt“ → drei Wörter → Zonen Kopf, Brust, Bauch → „Zurück in den Raum“ |
| Blatt | paneTitle → Griff „Schließen“ → Inhalt → Hauptaktion |

## 9. Material 3 und Android – was wir übernehmen

| Thema | Praxis | Bei uns | Quelle |
|---|---|---|---|
| Predictive Back | Ab Android 16 mit API 36 sind die Systemvorschauen an, `onBackPressed` entfällt; Zurück über `OnBackPressedDispatcher`, Vorschau zeigt das Ziel | §4; Abfangen nur Editor-Entwurf, Countdown, Sitzung | [Android: Predictive back](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture), [Android 16 Verhaltensänderungen](https://developer.android.com/about/versions/16/behavior-changes-16), [M3: Gestures](https://m3.material.io/foundations/interaction/gestures) |
| Edge-to-Edge | Ab API 35 Pflicht, ab API 36 ohne Ausweg; Inhalt unter System-Leisten, Abstände über Insets | `enableEdgeToEdge` schon in `MainActivity`; Mini-Leiste und Blätter halten Insets ein; Sitzung schwarz bis an den Rand | [Android: Edge-to-edge in Compose](https://developer.android.com/develop/ui/compose/layouts/insets) |
| Core App Quality | Zurück wie im System, Zustand übersteht Drehen und Prozess-Tod, Benachrichtigungen nur mit Sinn, Tippflächen 48 dp, Kontrast | §4, §6 warm; Erinnerung ab Werk aus | [Android: Core app quality](https://developer.android.com/docs/quality-guidelines/core-app-quality) |
| Navigation ohne Leiste | M3 empfiehlt die Navigation Bar für drei bis fünf gleichrangige Ziele; wir haben ein Ziel (Raum) und eine Schicht | bewusste Abweichung, geprüft im Klicktest: 4 von 5 finden Meins (K6) | [M3: Navigation bar](https://m3.material.io/components/navigation-bar/guidelines) |
| Fensterklassen, kanonische Layouts | Layout nach Fenstergröße; List-Detail, Supporting Pane, Feed | §7 | [M3: Canonical layouts](https://m3.material.io/foundations/layout/canonical-layouts/overview) |
| Bottom Sheets | modal, mit Griff, Zurück und Wischen schließen; quer höchstens 640 dp | Mehr, alle Blätter | [M3: Bottom sheets](https://m3.material.io/components/bottom-sheets/guidelines) |

Quellen aus dem Wissensstand bis Mitte 2026, nicht live nachgeprüft.

## 10. Prüfung (Vorschlag für E7)

Ein Test `RaumNavigationTest` ersetzt `TabNavigationTest`: Tiefe ≤ 2 in den Bereichen, auf dem Lese-Pfad jede Lese-Seite
höchstens einmal und Zurück an die Lesestelle (Scrollstand, offene Zeile, „Weiterlesen“); Zurück je Ort wie §4; Zurück in der Sitzung
minimiert; Shortcuts und Erinnerung landen wie §6; Zustand übersteht Neuerstellen. Gate ANATOMIE für Mini-Leiste und
Blätter; DeviceFit quer und Schrift 2,0 (RN-40, RN-41); „Beenden“ in jedem Sitzungszustand erreichbar (RN-45).
Der Altbau hat seit 2.12 einen Fall in `TabNavigationTest`: Ein erneuter Tab-Tipp über einem ungespeicherten Entwurf fragt
erst (a5f4958).

## 11. Abgelöst: spec/navigation.md

Gilt nach der Entscheidung des Eigentümers und erst ab der Umschaltung auf v3; bis dahin bleibt
[spec/navigation.md](../spec/navigation.md) für 2.x verbindlich. Erkenntnisse bleiben stehen (VORGEHEN §4).

| Teil in spec/navigation.md | v3 | bleibt als Erkenntnis |
|---|---|---|
| Vier Tabs, `TopTab`, `TAB_ROOTS`, `tapTab`, `switchTab`, Stapel je Tab | abgelöst durch Raum und einen Stapel (N1) | Markierung „wo bin ich“ muss eindeutig sein → Kopf mit Titel und Zurück |
| Tab-Leiste offen/einklappbar, `TabBarState`, Griff, Wischstreifen, `keepOpen` mit Bedienhilfe | abgelöst, es gibt keine Leiste | Wischen nur am Rand; jede Geste mit Knopf; Bedienhilfen erkennen (nur Dienste, denen Gesten gehören) |
| `AppNavigationBar`, Beschriftung `labelLarge`, `NAV_LABEL_MIN_SCALE` | abgelöst | – |
| Querformat: Rail | abgelöst (§7) | Entscheidung nach Höhe `CompactHeightMax` 480, Kopf klappt weg, Lesebreite 600 – bleiben |
| Push-Seiten mit festem Kopf („Rahmen fest, Inhalt scrollt“) | bleibt für Seiten | – |
| Routen `@Serializable`, unauflösbar → `popBackStack()` (CODE-05), `Motion.NavPush` | bleibt; `Motion.NavTab` entfällt | – |
| App-Shortcuts | bleiben mit IDs und Aktionen, Ziele neu (§6) | – |
| Prüfung `TabNavigationTest` | ersetzt durch `RaumNavigationTest` (§10) | – |

## 12. Offene Fragen

| # | Frage | Empfehlung |
|---|---|---|
| NF1 | Verweis aus Ebene 2 auf eine Übung: Kurz-Tafel als Blatt (Zurück stimmt, zweite Darstellung) oder Seite ersetzen (eine Darstellung, Zurück springt auf Ebene 1)? | **entschieden 2026-12-02: Blatt** – auch für Begriffe und „Siehe auch“ aus der Tafel; die Lesestelle bleibt (N2, [DECISIONS](../DECISIONS.md)). **Gebaut 2026-12-03.** Die Kurz-Tafel liest aus denselben Quellen und Bausteinen wie die Tafel (keine eigenen Texte). „Ganze Tafel ›“: **Vorgabe nach Empfehlung 2026-12-04** – Tafel obenauf, Zurück an die Lesestelle (Lese-Pfad, N2; S-70). |
| NF2 | Zurück in der Sitzung: minimieren wie heute oder Frage „Beenden?“ | minimieren; Beenden nur über den Knopf |
| NF3 | Endet eine minimierte Sitzung, öffnet sich Nachspüren dann von selbst? | nein; Mini-Leiste bietet es an |
| NF4 | Shortcut „Meditation“ in „Stille“ umbenennen (ID bleibt)? | **entschieden 2026-12-02: ja** (übrige Befunde nach Empfehlung), Begriff wie im Raum; **gebaut 2026-12-03** (UX-Paket 5). |
| NF5 | RN-4 verlinkte die Statuszeile zu den Einstellungen – widerspricht N3. | erledigt in den Tafeln: Die Statuszeile ist nur Anzeige; Führung stellt man in Einstellungen und „Ton und Welle“ (RN-11, RN-50), Tonverlust holt ein Tipp auf die Zeile zurück (RN-43). **Neu gefasst 2026-12-02 (Test am S24):** Beim Atmen ist die Zeile Wort-Schalter „Welle · Ton · Stimme“ – sie schalten an Ort und Stelle (Vibration und Stimme über die bestehenden Einstellungen, „Ton“ macht diesen Lauf stumm), kein Link in die Einstellungen. Einzige Ausnahme von N3: Spricht auf dem Gerät keine Stimme, führt „Stimme laden“ zur Seite „Stimmen“; das Vollbild geht dabei zur Mini-Leiste (die Übung läuft weiter), Zurück – Pfeil „Zurück zur Übung“ und Zurück-Geste – öffnet es wieder. |
| NF6 | Zurück aus Ebene 1: Mehr wieder offen oder gleich Raum? | Mehr wieder offen (woher man kam). **Kurzfristig gebaut 2026-12-03:** Mehr öffnet erst, wenn der Raum wieder oben liegt (nicht in der Vorschau der Zurück-Geste, nicht nach einer abgebrochenen Geste), und steht sofort, ohne nach der Seite noch hereinzugleiten (ein Übergang je Wechsel). Mehr als echtes Ziel im Stapel ginge nur mit einem Blatt-Ziel der Navigation (Zusatzbibliothek) – nicht gebaut, Frage an den Eigentümer. |
