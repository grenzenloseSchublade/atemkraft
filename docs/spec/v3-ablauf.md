# Spezifikation: Ablauf vollständig (v3, Scheibe 1, Paket P4)

Stand 2026-12-02, Neubau v3.0 Scheibe 1, Paket P4. Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-raum.md](v3-raum.md) (Raum, Grundablauf) und [ablauf-kern.md](ablauf-kern.md) (Kern) auf. Grundlage: Tafeln RN-18 bis RN-22, RN-43, RN-45, RN-45a bis c, RN-21, RN-50, RN-11 (Ausschnitt), [sinne.md](../konzept/sinne.md) §5–7 und [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md).

## Zustände × Zonen (RN-45)

Jeder laufende Zustand nutzt dieselben Zonen; was wegfällt, lässt seine Stelle leer. „Beenden“ (Zone E, im Countdown „Abbrechen“, in der Stille die Kachel „Beenden · nur hier“) ist in jedem laufenden Zustand da, auch in Ruhe und dunkel; liegt in der Stille der Schleier der Ruhe-Ansicht über den Kacheln, steht „Beenden“ in Zone E (Testkennung `ablauf-beenden`, Befund `BEENDEN` im Harness: da, ≥ 48 dp, nie unter dem Schleier `ablauf-schleier`).

Die Form in Zone B schrumpft mit dem Platz (Seitenverhältnis der Bühne); bleibt weniger als 56 dp (`AtemDimens.FormStageMinHeight`, große Schrift), entfällt sie wie in der Mini-Leiste. Phasenwort, „Wartet auf dich“, „Pausiert“ und die Zeit der Stille stehen so immer ohne Scrollen im Bild, bei Schrift bis 1,3 auch „Wo bin ich?“, „Danach in die Stille“ und „Letzte Runde …“ (Befund `SICHTBAR`, Kennungen `ablauf-kern`, `ablauf-detail`). Ab Schrift 1,5 entfallen die Gestenhinweise unter den Kacheln.

| Zustand | A Kopf | B Mitte | C Führung | D Kacheln | E | Tafel |
|---|---|---|---|---|---|---|
| Countdown | Minimieren · Name · Ton | Form (0,8), Zahl, „Gleich geht’s los“; Tippen beginnt sofort | Führung | leer | „Abbrechen“, kein Eintrag | RN-18 |
| Atmen | gleich | Form, Phasenwort, Hinweis, „danach Stille“ | Führung (nur Anzeige) | Pause · Wo bin ich? · In die Stille (nur mit erlaubter Stille danach, sonst zwei Kacheln) | „Beenden“ | RN-4 |
| Wo bin ich? | gleich | + Zeile 4 s: „Runde 2 von 4 · noch gut 1 min“, „als Nächstes: aus“ (gesprochen „noch gut 1 Minute“) | gleich | gleich | gleich | RN-19 #1 |
| Pause | gleich | „Pausiert“, „4:10 von 10:00 min“, „Als Nächstes“, Schalter „Danach in die Stille“, Link „Von vorne“ (wie 2.11; F7/E-6 offen, der Entwurf RN-19 lässt es entfallen) | gleich | Weiter (Glut) · Wo bin ich? · In die Stille | gleich | RN-45c |
| Halten offen | gleich | „halten“, Hinweis, „Wartet auf dich“, „Letzte Runde. Danach: ein.“ | gleich | großer „Weiter“ (Glut), Warnsatz „Wird dir schwindlig, hör auf …“ | gleich | RN-20 |
| Ton fehlt | Ton-Knopf „pausiert“ (Glut), Tipp holt ihn | gleich | Hinweiszeile mit Rand in Glut (keine Warnfarbe): „Ton pausiert“ bzw. „Gong stumm“ und die Ursache | gleich | gleich | RN-43 |
| Stimme lädt | gleich | gleich | „Stimme lädt noch. Bis dahin führt der Ton.“ | gleich | gleich | RN-43 #3 |
| Ruhe-Ansicht | ausgeblendet | Form, Phasenwort; „Tippen zeigt die Knöpfe“ | aus | aus | bleibt; in der Stille steht „Beenden“ hier | RN-19 #2 |
| Beim Atmen dunkel | schwarz | schwarz; „Bildschirm dunkel. Welle, Ton und Stimme führen weiter.“ | schwarz | schwarz | bleibt | RN-19 #4 |
| Stille (nach dem Atmen) | Minimieren · „Stille nach <Übung>“ · Ton | Form flach, Zeit, „verbleibend · Gong am Ende“ | „Gong Anfang & Ende · Stimme aus“ | Pause · Wo bin ich? · Beenden „nur hier“ | – | RN-45a |
| Stille (eingerichtet) | Minimieren · „Stille · 20 min“ bzw. „· offen“ (auch nach „Vorher atmen“) · Ton | Form flach, Zeit groß (`displayMedium`), „verbleibend · nächster Gong in 2:48“ bzw. „· Gong am Ende“, offen „seit Beginn“; Body-Scan: „Body-Scan · 7 von 15“ (Überschrift), „Die Stimme führt. Augen zu, wenn du magst.“; ohne „Zeit in der Stille“ keine Uhr | „Gong alle 10 min · Stimme“ | Pause · Wo bin ich? („Sagt die Zeit seit Beginn“) · Beenden „nur hier“ | – | RN-25 #1 |
| Stille, Pause | gleich | „Pausiert“, „12:48 verbleibend · die Zeit steht“, „Gong und Stimme schweigen, bis du weitermachst.“ (nur Gong bzw. nur Stimme mit eigenem Satz) | gleich | Weiter (Glut) · Wo bin ich? · Beenden | – | RN-25 #2 |
| Nachklang | – | Form atmet 18 s aus, „atmet aus“, „Nachklang · Tippen überspringt“ | – | – | – | RN-21 #1 |
| Nachspüren | Ton · Name (nach „Atmen → Stille“ mit Pfeil) · ◉ | Status, nach der Stille „Der Gong ist verklungen. Bleib, so lange du magst.“, „Wie ist dir jetzt?“ | – | Nochmal · Anpassen („Anpassen, dann nochmal“: schließt das Ende, der Eintrag bleibt, öffnet die Tafel der Übung mit dem Blatt „Anpassen“, KL-7; beim Muster des Tages nur Nochmal, E-7 offen); „Zurück in den Raum“ | – | RN-5, RN-21 #ende, RN-45b |
| Nachspüren der Stille | Ton · „Stille · 20 min“ bzw. „Resonanz-Atmung → Stille“ · ◉ | „Nach 7 von 20 min beendet“ bzw. „Zu Ende · 20 min Stille“; „Der Gong ist verklungen …“ nur, wenn ein End-Gong klang (nicht bei „Zum Einschlafen“); „Wie ist dir jetzt?“; keine Körperzonen (E-9) | – | Nochmal („die Stille von vorn“) · Anpassen (öffnet „Stille einrichten“, der Eintrag bleibt); „Zurück in den Raum“ | – | RN-5b, RN-5 |

Quer (Fenster unter 480 dp, RN-40): Kopf oben, Form und Phasenwort (`displaySmall`) links, Führung und Kacheln rechts untereinander (42 % der Breite, scrollt), „Beenden“ unter der rechten Spalte – in der Stille auch dort statt als Kachel, damit es bei großer Schrift nie aus der scrollenden Spalte fällt.

Bildschirm: Die Schale hält ihn wach nach `EngineState.keepsScreenOn` (Countdown und Lauf, nicht in der Pause, nicht in einer Stille „Zum Einschlafen“; `AblaufUiState.keepScreenOn`). „Beim Atmen dunkel“ wirkt nur beim Atmen, auch beim „Vorher atmen“; in der Stille nicht (sinne Frage 6 offen). Den Schalter „Danach in die Stille“ gibt es nicht, wenn der Plan aus „Stille einrichten“ kommt (`PlanOrigin.STILLNESS`): Die Stille danach ist dort die gewählte, „In die Stille“ springt in sie.

## Gesten ↔ Knöpfe (sinne §5)

| Geste (Zone B) | Wirkung | Knopf | TalkBack |
|---|---|---|---|
| Tippen | Pause/Weiter; im Countdown beginnen; im offenen Halten weiter | Kachel „Pause“/„Weiter“, großer „Weiter“; im Countdown die Zahl (Knopf „sofort beginnen“) | Kachel; eigene Aktion „Pause“ bzw. „Weiter“; Countdown: die Zahl |
| Lang drücken | „Wo bin ich?“ | Kachel „Wo bin ich?“ | Kachel; eigene Aktion |
| Nach unten wischen (≥ 96 dp, nur beim Atmen, nur mit erlaubter Stille danach) | „In die Stille“ (`toSilence`, Regel 12) | Kachel „In die Stille“ | Kachel; eigene Aktion |
| Zurück | im Lauf minimieren (Predictive Back), im Countdown abbrechen, im Nachklang überspringen, am Ende in den Raum | Minimieren im Kopf, „Abbrechen“, Tipp, „Zurück in den Raum“ | – |

Mit einer Bedienhilfe (TalkBack, Switch Access …) sind die Gesten aus, die Knöpfe bleiben, und ihre Namen nennen keine Geste; es gibt dann keine Ruhe-Ansicht und nie „dunkel“. Die eigenen Aktionen hängen an den Worten der Mitte (ein Fokus-Stopp). Verschwindet ein fokussierter Knopf, geht der Fokus weiter (A11Y-07): nach „Weiter“ im offenen Halten an „Pause“, nach dem Nachklang an den Kopf des Endes; „Abbrechen“ und „Beenden“ sind ein Link an derselben Stelle.

## „Wo bin ich?“

Zeile für 4 s aus `positionOf` (Runde, Rest des Plans in Laien-Minuten „noch gut 1 min“ bzw. „noch unter 1 min“, als Nächstes; in der Stille die Zeit bis zum Ende). Ist die Stimme an und nichts nimmt den Ton, spricht sie den Satz mit ausgeschriebenen Minuten (`EngineRuntime.say`); sonst sagt ihn die eine Live-Region an – einmal je Frage, auch nach Drehen oder Wiederöffnen. Zeiten im Bild (Pause, Stille) tragen eine gesprochene Form („3 Minuten 12 Sekunden“, A11Y-06). Die Frage weckt Ruhe und dunkel.

## Ruhe, dunkel, Nachklang

- **Ruhe-Ansicht** (beim Atmen `session_auto_calm`, in der Stille `med_auto_calm`, wie 2.11, beide ab Werk an; Zusammenlegen offen, F4): nach 5 s ohne Berührung beim Atmen und in der Stille; nicht in Countdown, Pause, offenem Halten. Ein durchsichtiger Schleier über A bis D: Tippen zeigt die Knöpfe (pausiert nicht), lang drücken fragt „Wo bin ich?“.
- **Beim Atmen dunkel** (`session_dark`, neu, ab Werk aus): nach 5 s ohne Berührung, nur beim Atmen (offen sinne Frage 6: nicht in der Stille), nur wenn Welle, Ton oder Stimme führen (`darkAllowed`), nie mit Bedienhilfe. Schwarzer Schleier über A bis D und Fensterhelligkeit auf 1 % (`screenBrightness`, nur das eigene Fenster); „Beenden“ bleibt sichtbar, die Knöpfe darunter bleiben fokussierbar. Ein Tipp weckt, ein Tonverlust weckt einmal; die 5 s beginnen nach jeder Berührung neu.
- **Nachklang** (`session_afterglow` von 2.11, ab Werk an): Endet ein Plan von selbst mit dem Atmen, atmet die Form 18 s aus (bei „Bewegung reduzieren“ steht sie 5 s), dann kommt Nachspüren. Nach einer Stille nicht (der Gong ist das Ende); minimiert nicht (Nachspüren wartet in der Leiste, NF3).

## Tonverlust (RN-43)

Der Adapter des Kerns meldet `SoundLossNotice` (Anruf am Audio-Modus erkannt, andere App, Kopfhörer ab; in der Stille „Gong stumm“) und vibriert einmal zweimal kurz (folgt dem Schalter „Vibration“, AUDIO-05). Die Oberfläche zeigt die Hinweiszeile statt der Führung und den Ton-Knopf als „pausiert“; ein Tipp auf beide fragt den Ton neu an (`reclaim`). Eine Ansage je neuem Verlust. „Stimme lädt noch“: Solange das Modell der gewählten Stimme lädt, gilt sie als nicht bereit, und der Wechselton führt (`AudioCapabilities.voiceReady`).

## Mini-Leiste und Nachfrage (RN-22)

Beginnen bei laufender Übung (Form, „Zuletzt“, Wort-Band, „Lieber nur Stille“) fragt: „<Laufende> läuft noch“, „<Neue> beginnen beendet sie. Nach 4 min kommt sie so ins Logbuch.“ (unter 1 min: „… kommt sie nicht ins Logbuch.“), Knöpfe „<Neue> beginnen“ (Glut), „Weiter mit <Laufende>“ (öffnet das Vollbild), „Abbrechen“. Läuft die Stille, mit Artikel: „Die Stille läuft noch“, „Weiter mit der Stille“; die Minuten folgen dem Lauf, solange die Frage offen steht. In der eingerichteten Stille heißt die Leiste „Stille“ mit „noch 12 min“ (offen „seit 7 min“), ■ heißt „Stille beenden“. Zu Ende minimiert: „Zu Ende · Wie ist dir jetzt? ›“, ✕ schließt, der Eintrag bleibt ohne Befinden. Im offenen Halten zeigt die Leiste „wartet auf dich“ und „Weiter“ statt Pause. Minimiert sagt die eine Live-Region der Leiste jeden Wechsel an („Übung verkleinert, sie läuft unten weiter.“, „Stille verkleinert, …“, „<Übung> ist zu Ende. Der Eintrag steht im Logbuch.“); der Raum zeigt denselben Satz unter dem Gruß. Ein Tipp auf die Benachrichtigung öffnet das Vollbild auch in einer neu erzeugten Activity (die Schale fragt den Kern direkt); das Ende kennt Name und Übung aus `SessionEngine.lastPlan`.

## Einstellungen (Mehr › Einstellungen)

Seit Scheibe 7 die ganze Seite RN-11 mit allen Schaltern von 2.11, der Schicht „Ton und Welle“ (RN-50) und „Logbuch leeren?“ (RN-57): [v3-einstellungen.md](v3-einstellungen.md) mit der Tabelle Schalter → Schlüssel → Vorgabe. Beim Atmen wirken „Sekunden“ (`show_session_seconds`), „Was als Nächstes kommt“ (`show_next_phase`) und „Fortschritt“ (`show_session_progress`), seit der Entscheidung 2026-12-02 ab Werk aus wie in den Tafeln RN-11, RN-19, RN-45 (wer 2.11 nutzte und sie nie umstellte, behält sie an: einmalige Umstellung mit Marke `display_defaults_v3`): die Sekunden der Phase klein unter dem Phasenwort, „Als Nächstes: aus“ unter dem Hinweis, der Fortschritt als Haarlinie unter der Bühne – nie auf der Figur (der Ring lag quer über der Glut-Welle); die Stille behält ihren Ring; ab Schrift 1,5 und quer ohne Sekunden und „Als Nächstes“.

## Prüfung

`RaumNavigationTest` (Ende einer Übung → „Anpassen“ öffnet die Tafel mit dem Blatt, der Eintrag bleibt; Stille: nach 7 von 20 min beenden, Eintrag `meditation`, „Anpassen“ öffnet „Stille einrichten“ und der Eintrag bleibt, „Vorher atmen“ mit „Zum Einschlafen“: Bildschirm beim Atmen wach, in der Stille nicht, ein Eintrag samt Stille-Zeit, „Nochmal“ mit beiden Segmenten; Nachfrage: Abbrechen, „Weiter mit …“, ersetzen; „In die Stille“ per Kachel mit Logbuch-Eintrag; Nachklang überspringen; neue Activity bei laufendem Kern: Benachrichtigung öffnet das Vollbild, spätes ViewModel kennt das Ende, „Atmen im Gehen“ ohne Stille; Shortcuts), `AblaufViewModelTest` (Drossel der Live-Region), `SettingsMigrationTest` (Schlüssel), `BreathFormStyleNamesTest` (Namen der Figuren); Szenen `v3_wo_bin_ich`, `v3_halten_offen`, `v3_ton_fehlt_*`, `v3_gong_stumm`, `v3_stimme_laedt`, `v3_ruhe`, `v3_ruhe_stille`, `v3_dunkel`, `v3_nachklang`, `v3_nachspueren_anpassen`, `v3_atmen_quer`, `v3_halten_offen_quer`, `v3_konflikt`, `v3_raum_zu_ende`, `v3_einstellungen`, `v3_ton_und_welle`, `v3_atmen_zahlen`, `v3_atmen_zahlen_quer`, Stille `v3_stille_laeuft`, `v3_stille_pause`, `v3_stille_offen`, `v3_stille_ohne_zeit`, `v3_vorher_atmen`, `v3_stille_beendet`, `v3_stille_zu_ende`, `v3_vorher_atmen_ende`, `v3_raum_minimiert_stille`, `v3_stille_laeuft_quer` sowie bei Schrift 2,0 alle Ablauf-Szenen auch in 412 dp; Befunde `BEENDEN` und `SICHTBAR` in allen laufenden Szenen; die Szenen zeichnen die Form im Zustand der App (Stille flach).
