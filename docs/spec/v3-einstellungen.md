# Spezifikation: Einstellungen und Rand (v3, Scheibe 7)

Stand 2026-12-02, Neubau v3.0 Scheibe 7, Paket P1 (Einstellungen vollständig, Anzeige beim Atmen, „Logbuch leeren“). Nur im Debug-Build hinter `BuildConfig.V3_UI`. Baut auf [v3-ablauf.md](v3-ablauf.md), [v3-stille.md](v3-stille.md) und [v3-meins.md](v3-meins.md) auf. Grundlage: Tafeln RN-11, RN-50, RN-57, RN-42 („Keine deutsche Sprachausgabe“, „Einstellungen zurückgesetzt“), Abdeckung Nr. 152–164, 168–170, 172, Entscheidungen 2026-11-27 (S7 „Einstellungen nach der Frage der Person“) und 2026-12-01 („Beim Atmen dunkel“ ab Werk aus, Serie ab Werk aus). Stimmen, Erinnerung, Sicherung, Über und Erststart folgen in P2–P4.

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| ViewModel | `:feature:einstellungen` `EinstellungenViewModel` | liest `SettingsRepository` (Figur, dunkel, Führung, `sessionDisplay`, `meditationDisplay`, `safetySettings`, `feelingPrompt`, `showStreak`, `settingsResetPending`) und `LogbookRepository.count`; gewählte Stimme und Sprachausgabe aus der Fabrik (`AppContainer.einstellungenViewModelFactory`, wie „Stille einrichten“); schreibt nur mit den Funktionen, die 2.11 nutzt, im App-Scope |
| Seite | `EinstellungenScreen` (Kopf, Hinweis, Schichten), `EinstellungenAbschnitte.kt` (die Abschnitte) | Seitentyp Einstellungen: eine Spalte ≤ `ContentMaxWidth`, mittig, auch quer; unten die Mini-Leiste |
| Schichten | `ToneSheet` (RN-50), `ClearLogSheet` (RN-57) | `AtemSheet` mit `paneTitle`, Wege erst nach dem Schließen (`closeThen`) |
| Schale | `EinstellungenWege.kt` (`einstellungenGraph`, `einstellungenActions`), `EinstellungenRoute(fromMore)` | Ebene 1 aus „Mehr“, Zurück öffnet Mehr wieder (NF6); „Stimmen ›“ zur Übergangsseite (bis P2), „Sicherung ›“ und „Über Atemkraft ›“ zum Platzhalter mit „Zurück zu Einstellungen“ (`PlaceholderBack.SETTINGS`, bis P3) |
| Ablauf | `:feature:ablauf` `AblaufUiState` (`showSeconds`/`phaseSecondsLeft`, `showNext`/`upcoming`, `showProgress`/`breathProgress`), `AblaufOverlay.BreathMiddle` | die drei Anzeige-Schalter wirken beim Atmen |

## Anatomie (RN-11)

| Abschnitt (Frage) | Inhalt |
|---|---|
| Hinweis (nur nach beschädigter Datei) | Band oben: „Deine Einstellungen wurden zurückgesetzt, weil ihre Datei beschädigt war. …“ als Status (eine Ansage), Knopf „Verstanden“. Er steht, bis „Verstanden“ getippt ist; dann gilt er als gemeldet (2.11 meldete schon beim Zeigen, dieselben Schlüssel `settings_reset_at`/`settings_reset_seen_at`). Fokus danach auf die Atemfigur. |
| Wie sieht die Form aus? | „Atemfigur“ mit kleiner Vorschau, Einzelwahl Glut-Welle · Lichtkiesel · Kurve mit Stift (Namen unverändert), „Die Glut-Welle ist der Standard.“ – die einzige Atemfigur der Seite (KOMP-04). |
| Wie führt sie dich? | „Beim Atmen dunkel“ (ab Werk aus; Hinweis, wenn nichts führt), „Führen mit“ Vibration · Ton · Stimme; ohne deutsche Sprachausgabe unter „Stimme“ der Satz RN-42 „Keine deutsche Sprachausgabe auf dem Gerät. Welle und Ton führen weiter.“ (die Wahl bleibt). Darunter „Ton und Welle ›“ (Schicht RN-50) und „Stimmen ›“ mit der gewählten, geladenen Stimme bzw. „Stimme des Geräts“. |
| Was siehst du beim Atmen? | Knöpfe ausblenden · Sekunden · Was als Nächstes kommt · Fortschritt als Ring · Nachklang am Ende, darunter „Auch ohne Zahlen sagt dir „Wo bin ich?“, wo du gerade bist.“ |
| In der Stille | Knöpfe ausblenden · Fortschritt als Ring · Zeit in der Stille |
| Was gilt für jede Übung? | Danach in die Stille · Hinweis zur Sicherheit jedes Mal |
| Logbuch und Befinden | Nach dem Befinden fragen · Serie zeigen |
| Was bleibt bei dir? | „Sicherung ›“ (als Datei), „Logbuch leeren …“ (fragt erst nach; nur mit Einträgen, Zeichen Eimer), „Über Atemkraft ›“ mit der Version. Nach dem Leeren: „Logbuch geleert.“ als Ansage unter dem Kopf, Fokus auf „Über Atemkraft“. |

**Logbuch leeren? (RN-57):** Schicht über der Seite: „Alle 33 Einträge mit Befinden werden von diesem Gerät gelöscht. Eigene Muster, „Tut mir gut“ und Einstellungen bleiben.“ (Plural, ein Eintrag eigens), Warnzeile „Das lässt sich nicht rückgängig machen.“, „Vorher in eine Datei sichern“ (schließt, dann Sicherung), zwei gleich breite Knöpfe „Abbrechen“ und „Leeren“ (Eimer und Wort in der Warnfarbe, gesprochen „Logbuch leeren, endgültig“). Erst „Leeren“ löscht (MUSTER-05), nachdem die Schicht weg ist.

## Schalter → Schlüssel → Vorgabe

Alle Schlüssel sind die von 2.11 (eine Wahl gilt in beiden Oberflächen) bzw. die zwei der neuen Oberfläche; kein neuer Schlüssel. `EinstellungenViewModelTest` prüft, dass jeder Schalter genau seinen Schlüssel schreibt.

| Schalter | Schlüssel | Vorgabe (fehlt der Schlüssel) | wirkt in v3 |
|---|---|---|---|
| Atemfigur | `breath_form_name` | Glut-Welle | Vollbild, Raum, Mini-Leiste |
| Beim Atmen dunkel | `session_dark` | aus | Ablauf (nur, wenn etwas führt) |
| Vibration | `cue_haptics` | an | Kern |
| Ton (Führen mit) | `sound_mode_name` | Töne | Kern; „aus“ = `OFF`, „an“ = Töne, wenn vorher aus |
| Stimme (Führen mit) | `cue_speak_phases` | aus | Kern |
| Ton und Welle: Töne/Dauerton, Wechsel betonen, Lautstärke, Gong-Nachhall, Vibration als Welle | `sound_mode_name`, `transition_emphasis_name`, `tone_volume_name`, `med_gong_long`, `cue_haptic_wave` | Töne, Mittel, wie 2.11, lang, Impuls | Kern |
| Knöpfe ausblenden (Atmen) | `session_auto_calm` | an | Ruhe-Ansicht beim Atmen |
| Sekunden | `show_session_seconds` | an | Rest der Phase unter dem Phasenwort |
| Was als Nächstes kommt | `show_next_phase` | an | „Als Nächstes: aus“ unter dem Hinweis |
| Fortschritt als Ring (Atmen) | `show_session_progress` | an | Ring um die Form über die ganze Übung |
| Nachklang am Ende | `session_afterglow` | an | Nachklang 18 s |
| Knöpfe ausblenden (Stille) | `med_auto_calm` | an | Ruhe-Ansicht in der Stille |
| Fortschritt als Ring (Stille) | `med_show_progress` | an | Ring in der Stille |
| Zeit in der Stille | `med_show_time` | an | Uhr der Stille |
| Danach in die Stille | `session_silence_after` | aus | Vorgabe jeder Übung (Anpassen je Übung geht vor) |
| Hinweis zur Sicherheit jedes Mal | `show_safety_warning` | an | Sicherheitsfrage vor intensiven Übungen |
| Nach dem Befinden fragen | `feeling_prompt` | noch nie angeboten = an | Ende |
| Serie zeigen | `show_streak` | aus | Meins |
| Hinweis „Verstanden“ | `settings_reset_seen_at` | – | – |
| Logbuch leeren | (Room, `LogbookRepository.clear`) | – | Logbuch, Meins |

## Anzeige beim Atmen

Mit „Sekunden“ steht der Rest der Phase in ganzen Sekunden als ruhige Zahl unter dem Phasenwort (`titleLarge`, `Text3`, Ziffern gleich breit), nicht angesagt (sie wechselt jede Sekunde; „Wo bin ich?“ sagt die Zeit). Mit „Was als Nächstes kommt“ steht unter dem Hinweis „Als Nächstes: aus“ (nicht im offenen Halten, dort sagt „Wartet auf dich“, was danach kommt). Mit „Fortschritt als Ring“ liegt der feine Ring der Stille um die Form, über die ganze Übung, sekundengenau; bei offenem Halten (keine feste Dauer) kein Ring. Ab Schrift 1,5 und quer entfallen Sekunden und „Als Nächstes“ (RN-41 „Atmen scrollt nie“), der Ring bleibt. Die Werte stehen im Zustand nur, wenn ihr Schalter an ist – sonst wechselt der Zustand nicht jede Sekunde.

## Abweichungen und offene Fragen

- **E-5/F4 (offen):** Sekunden, „Als Nächstes“ und Ring sind einzelne Schalter mit den Vorgaben von 2.11 (an), damit nichts verloren geht; RN-11 schlägt „Zahlen beim Atmen“ zusammengelegt und ab Werk aus vor, RN-4 zeigt keine Zahlen. Wer nie etwas gestellt hat, sieht im v3-Atmen also Sekunden, „Als Nächstes“ und Ring. Die Vorgaben stehen in `SessionDisplay` (geteilt mit 2.11); eine andere Vorgabe nur in v3 bräuchte den Zustand „nie gestellt“.
- **E-3 (offen):** „Serie zeigen“ bleibt (ab Werk aus), obwohl RN-11 ihn nicht zeichnet.
- **F15:** „Nachklang am Ende“ bleibt, an wie 2.11.
- **E-9 (offen):** „Wie bedienst du sie?“ (Gesten beim Atmen, Bewegung reduzieren) fehlt: neue Schlüssel.
- **Gliederung:** RN-11 stellt „Nach dem Befinden fragen“ zu „Was gilt für jede Übung?“; gebaut ist die eigene Gruppe „Logbuch und Befinden“ mit „Serie zeigen“ (DECISIONS 2026-11-27).
- **Wortlaut:** „Sicherheitshinweis jedes Mal“ (RN-11) heißt „Hinweis zur Sicherheit jedes Mal“: Das lange Wort bricht bei Schrift 2,0 und 360 dp neben dem Schalter (WORTBRUCH). „Stimme“ steht ohne Sprachausgabe nicht gestrichelt (SwitchRow kennt das nicht), der Satz RN-42 steht darunter.
- **Hinweis „zurückgesetzt“:** v3 meldet erst bei „Verstanden“, 2.11 schon beim Zeigen; wer zuerst die alte Seite sieht, sieht ihn in v3 nicht mehr.

## Prüfung

`EinstellungenViewModelTest` (jeder Schalter genau sein Schlüssel; Hinweis bis „Verstanden“; Leeren leert nur das Logbuch), `RaumNavigationTest` („Was als Nächstes kommt“ wirkt beim Atmen; Mehr › Einstellungen › Zurück öffnet Mehr; „Logbuch leeren …“ fragt erst nach, „Vorher in eine Datei sichern“ leert nichts und führt mit „Zurück zu Einstellungen“ zurück, erst „Leeren“ leert). Szenen `v3_einstellungen`, `v3_einstellungen_zurueckgesetzt`, `v3_einstellungen_ohne_sprache` (bei Schrift 2,0 auch 412 dp), `v3_einstellungen_leeren`, `v3_ton_und_welle`, `v3_atmen_zahlen` (alle Breiten des Ablaufs), quer `v3_einstellungen_quer`, `v3_atmen_zahlen_quer`.
