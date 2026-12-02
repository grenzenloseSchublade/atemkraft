# Spezifikation: Muster-Editor (v3, Scheibe 5)

Stand 2026-12-02, Neubau v3.0 Scheibe 5, Paket P3 (Editor mit Kurve, Werkzeug, Speichern und Beginnen). Startpunkt, Rückgängig, Umbenennen, Vorschau mit Ton und die Nachfrage zu verwaisten Entwürfen folgen mit P4. Nur im Debug-Build hinter `BuildConfig.V3_UI`. Baut auf [v3-meins.md](v3-meins.md) und [v3-tafel.md](v3-tafel.md) auf. Grundlage: Tafeln RN-27 (#neu, #bearbeiten), RN-51 #speichern, RN-40 (quer), Abdeckung Nr. 37, 39–47, 51–53, 55, DECISIONS 2026-11-07 (Speichern im Editor) und 2026-12-01 (F-01: kein Entwurf geht still verloren), [muster-editor.md](muster-editor.md) (2.11).

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Modell (rein) | `:core:data` `PatternEdit.kt` (P1) | Folge, Auswahl, Dauer, Name nach der Form (`PatternNames.formName`), Speicher-Modi Entwurf/bestehend, Vorfassung (`previousToKeep`); `DraftHandle` für `EditorDrafts` |
| Geometrie (rein) | `:core:designsystem` `ui/components/v3/curve/CurveGeometry.kt` | Lagen, Griffe, Treffer, Zeitleiste, freie Stellen der Beschriftungen – aus 2.11 verschoben, verhaltensgleich; 2.11 gibt `Sizes`/`Dimens` herein (`rememberCurveMetrics`), v3 `AtemDimens` (`rememberEditorCurveMetrics`) |
| ViewModel | `:feature:editor` `EditorViewModel`, `EditorSession` | Startwerte aus der Route, Stand im `SavedStateHandle` (Listenformat von 2.11), Speichern, Auto-Speichern, Beginnen, „Danach Stille“; geschrieben im App-Scope |
| Seite | `EditorScreen`, `EditorCurve`, `EditorTools.kt` (Infozeile, Werkzeug, Hinweis, Ablauf, Stille, Lehre, Startleiste), Dialog `LeaveDialog` | Seitentyp Werkzeug |
| Schale | `AtemraumApp` (`EditorRoute`, Anmeldung bei `EditorDrafts`), `AtemraumWege.kt` (`editorActions`, `openEditor`, `replaceEditorByTafel`) | Einstiege, Wege, Beginnen über den Raum |
| Bausteine | `:core:designsystem` v3 | `CautionButton`, `SecondaryButton(enabled)`, `AtemIconButton(bordered)`, `TextLink(annotated)`, `PageHeader(paneTitle)`; Tokens `AtemDimens.Curve*`, `AtemAlpha.Curve*`, `AtemMotion.AutoSaveSettle` (STYLEGUIDE §5.3) |

## Anatomie (RN-27)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück zu Meins“, „zu Alle Übungen“, „zur Tafel von Abendwelle“; mit ungespeichertem Entwurf „Zurück. Fragt, ob du das Muster speichern willst“), Name als Laufschrift, „gespeichert“ bzw. im Entwurf die Diskette „In „Meins“ speichern“ | `PageHeader`, `paneTitle` fest „Muster-Editor“ (der Name folgt der Form; sonst kündigte jede Änderung eine neue Seite an); „gespeichert“ einmal je Sitzung angesagt |
| Infozeile | „Resonanz · 10 s je Atemzug · 6/min“ bzw. „angepasst · …“, bei intensiv die Warnmarke „intensiv“ | ein Knoten in Worten, keine Live-Region; bricht nur an ihren Punkten |
| Kurve | eine Linie in Glut (Ein und Aus als Bögen, Halten waagrecht), „voll“/„leer“ gestrichelt, Zeitleiste mit Sekunden, gestrichelter Rest hinter dem letzten Griff; gewählte Phase mit leiser Fläche, hellem Griff mit Schein und fetten Sekunden | Fläche `Surface1`; Griffe 48 dp Tippfläche; Ziehen in ganzen Sekunden 1–30, je Raste ein Tick; ein Knoten mit der Folge in Worten |
| Werkzeug | „2. Halten voll“ (höfliche Live-Region), Stepper „− 12 s +“, Eimer mit Rand; „Nach Phase 2:“ und gleich breit „+ Ein“, „+ Halten“, „+ Aus“ | Sperrgrund im Namen (Eimer: „mindestens 2 Phasen“ bzw. „Ein Einatmen und ein Ausatmen bleiben“; Hinzufügen: „höchstens 12 Phasen“); passt die Zeile nicht, stehen Stepper und Eimer darunter, die drei Knöpfe untereinander |
| Hinweis | „Intensiv“ als Warnzeile, Gründe (Halten voll über 10 s, leer über 8 s, über 20 Atemzüge pro Minute), ob vorher der Hinweis zur Sicherheit kommt, Satz zu Schwindel | `CautionSection`, nie Glut; nur bei intensiv |
| Ablauf | Aufklapper „Ablauf · 3 von 12 Phasen · je 1 bis 30 s“ (ab Werk offen), je Phase Nummer, Name, Sekunden; die gewählte mit Fläche `Surface2` und Glut-Kante, ohne Häkchen; darunter „Neue Phasen kommen hinter die gewählte. …“ bzw. beim bestehenden Muster der Satz zum Selbst-Speichern | Zeilen ≥ 48 dp, Rolle Optionsfeld in einer Gruppe, Name „Phase 2: Halten voll, 12 Sekunden“ |
| Danach Stille | `AdjustStepRow` aus/1–60 min, Vorgabe aus den Einstellungen, eigene Wahl „angepasst“ | beim bestehenden Muster gespeichert (`iv_muster-<id>_still`, derselbe Wert wie auf seiner Tafel), im Entwurf nur in der Sitzung |
| Lehre | Marke „Lehre · nicht untersucht“, Einordnung (Sanskrit kursiv), „Mehr dazu“, je Karte „*laṅghana* in der Yoga-Lehre ›“ | Übergang `LehreUebergangRoute(focus)` bis zur Scheibe Wissen |
| Startleiste | „− 5 min +“ und „Beginnen“ in Glut (die eine Glut-Fläche); passt „Beginnen“ nicht daneben, steht es darunter über die volle Breite | Name „Beginnen, ca. 5 Minuten[, danach 3 Minuten Stille][. Vorher kommt der Sicherheitshinweis]“ |
| Quer (RN-40) | links Kopf, Infozeile, Kurve; rechts Werkzeug bis Lehre und die Startleiste | beide Spalten scrollen für sich |

## Speichern (MUSTER-14, DECISIONS 2026-11-07)

- **Entwurf** („Neues Muster“, „Selbst gestalten ›“, „Als eigenes Muster anpassen ›“): gespeichert wird nur auf Wunsch. Die Diskette legt das Muster einmal an (`saveCustom`; ein Doppeltipp legt eins an, `savePending`), danach ist es im selben Editor ein bestehendes Muster und nimmt seine Wahl „Danach Stille“ mit. Zurück fragt nur, wenn der Stand vom Öffnen abweicht.
- **Bestehendes Muster** (✎ und nach der Diskette): jede Änderung schreibt sich selbst (`update`), entprellt `AtemMotion.AutoSaveSettle` (800 ms), sofort bei Zurück, im Hintergrund (`ON_STOP`), beim Ende des ViewModels und vor dem Beginnen. Das erste Schreiben legt den Stand beim Öffnen als Vorfassung ab; das Repository räumt Dauer und Phasen der Tafel-Anpassung weg, „Danach Stille“ bleibt.
- Scheitert das Anlegen, ist es wieder ein Entwurf (Fehler an den App-Scope wie 2.11); fehlt das Muster beim Aktualisieren, geht die Seite zurück.
- Stand und Stille-Wahl überstehen Drehen (ViewModel) und Prozesstod (`SavedStateHandle`, Listenformat von 2.11); ein Anlegen, das mit dem Prozess verloren ging, ist wieder ein Entwurf.
- **„Muster speichern?“ (RN-51):** „Speichern“ legt an und ersetzt den Editor durch die Tafel des neuen Musters (kam er von der Tafel des Tagesmusters, ersetzt die neue Tafel jene); „Weiter bearbeiten“ (auch Wegtippen) bleibt; „Verwerfen“ (Warnfarbe mit Zeichen, zuletzt) führt zur Herkunft.
- **Entwürfe (F-01):** Jede Sitzung meldet sich bei `EditorDrafts` an und bei bewusstem Verlassen ab. Führt „Zurück in den Raum“ am Ende einer Probe über einen ungespeicherten Entwurf hinweg, wartet er als verwaister Entwurf auf die Nachfrage (P4).

Kein neuer gespeicherter Wert, keine Schema-Änderung (SECURITY.md und PRIVACY.md unverändert): `saved_patterns` mit Vorfassung und `iv_muster-<id>_still` gibt es seit 2.11/2.12.

## Wege

| Von | Nach | Zurück |
|---|---|---|
| Meins › „+ Neues Muster“ | `EditorRoute(back = MINE)` mit 4·6 (Startpunkt RN-52 kommt mit P4) | Meins |
| Meins › ✎ an einem Muster | `EditorRoute(patternId, MINE)` | Meins |
| Muster-Tafel › ✎ | `EditorRoute(patternId, PLATE, title)` | die Tafel |
| Tafel des Tagesmusters › „Als eigenes Muster anpassen ›“ | `EditorRoute(daily, PLATE, title)` | die Tafel |
| Blatt „Muster des Tages“ › „Selbst gestalten ›“ | `EditorRoute(daily, MINE \| LIST)` | Meins bzw. Alle Übungen |
| Editor › „Beginnen“ | `RaumViewModel.startExercise(exercise, IntervalOverrides(duration, silence))`: Sicherheitsfrage und Nachfrage der Schale; der Editor bleibt unter dem Vollbild | – |
| Editor › Lehre | `LehreUebergangRoute(focus)`; eine Übung aus der Lehre ersetzt dann keine Tafel unter dem Editor | Editor |

Es liegt höchstens ein Editor im Stapel (`openEditor`). Der Editor ist ein Werkzeug und zählt nicht zur Tiefe (navigation §2).

## Abweichungen

- **Diskette:** RN-27 führt danach weiter zur Muster-Tafel; gebaut nach DECISIONS 2026-11-07 (danach im selben Editor ein bestehendes Muster). Nur „Speichern“ im Dialog führt zur Tafel (RN-51).
- **„Danach Stille“** steht als Zeile im Editor, obwohl RN-27 sie nicht zeichnet (2.11 W4; sonst verlöre ein Entwurf die Wahl).
- **Zurücksetzen** auf den Stand beim Öffnen (2.11 in der Startleiste) gibt es nicht mehr; ein bestehendes Muster holt seine Vorfassung auf der Tafel zurück, ein Entwurf wird verworfen. Rückgängig nach einem Startpunkt kommt mit P4.
- **Name:** ohne Knopf bis P4 (Umbenennen); der Vorschlagsname folgt der Form („Langes Halten“), nie Ziffern.
- **Startpunkt ▦ und Vorschau mit Ton** fehlen bis P4.
- **Zurück-Herkunft:** `EditorBack` kennt Meins, Alle Übungen und Tafel (der Plan nannte „Muster des Tages“: Das Blatt schließt vor dem Weg, Zurück führt zur Seite darunter).
- **Satz im Hinweis:** „Vor dem Start kommt ein Hinweis zur Sicherheit.“ statt „… erscheint ein Sicherheitshinweis.“ – das lange Wort brach quer bei Schrift 2,0 im Wort (WORTBRUCH); steht nur, wenn die Frage wirklich kommt.

## Prüfung

- `RaumNavigationTest`: neues Muster → unverändert Zurück ohne Frage; geändert fragt Zurück, „Weiter bearbeiten“, „Verwerfen“ (nichts angelegt), „Speichern“ (Tafel des neuen Musters, Zurück zu Meins); Diskette → „gespeichert“, Auto-Speichern nach 800 ms ohne zweites Muster; „Beginnen“ startet genau Folge, Dauer (3 min) und Stille (2 min) der Seite; ✎ von der Muster-Tafel → intensiv → Zurück schreibt mit Vorfassung; intensiv → Sicherheitsfrage; ein fehlendes Muster führt zurück. Die Muster-Tafel öffnet mit ✎ den Editor.
- Szenen `v3_editor_neu`, `v3_editor_bearbeiten`, `v3_editor_zwoelf`, `v3_editor_minimiert`, `v3_editor_speichern`, bei Schrift 2,0 auch 412 dp, quer `v3_editor_quer`, `v3_editor_bearbeiten_quer`: Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT.
- 2.11 unverändert: `14_muster_editor_*`, `DeviceFitTest`, `PatternEditorSaveTest`, `PatternEditorSafetyTest`.

## Offen

P4: Startpunkt (RN-28, RN-52) mit Rückgängig, Umbenennen (RN-51 #name), Grenze 12 Phasen als Statuszeile, Vorschau mit Ton, Nachfrage zu verwaisten Entwürfen in der Schale v3. Geräte-Check am A54: TalkBack beim Ziehen der Kurve, Auto-Speichern beim Wechsel in den Hintergrund, Kurve bei Schrift 2,0 und 360 dp, quer.
