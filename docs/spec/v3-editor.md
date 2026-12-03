# Spezifikation: Muster-Editor (v3, Scheibe 5)

Stand 2026-12-02, Neubau v3.0 Scheibe 5, Pakete P3 (Editor mit Kurve, Werkzeug, Speichern und Beginnen) und P4 (Startpunkt, Rückgängig, Umbenennen, Grenze, Vorschau mit Ton, Nachfrage zu verwaisten Entwürfen). Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-meins.md](v3-meins.md) und [v3-tafel.md](v3-tafel.md) auf. Grundlage: Tafeln RN-27 (#neu, #bearbeiten), RN-28, RN-51 (#name, #speichern, #rueckgaengig, #grenze), RN-52, RN-40 (quer), Abdeckung Nr. 37, 39–53, 55, DECISIONS 2026-11-07 (Speichern im Editor) und 2026-12-01 (F-01: kein Entwurf geht still verloren), [muster-editor.md](muster-editor.md) (2.11).

## Bau

| Teil | Ort | Aufgabe |
|---|---|---|
| Modell (rein) | `:core:data` `PatternEdit.kt` (P1) | Folge, Auswahl, Dauer, Name nach der Form (`PatternNames.formName`), Speicher-Modi Entwurf/bestehend, Vorfassung (`previousToKeep`); `DraftHandle` für `EditorDrafts` |
| Geometrie (rein) | `:core:designsystem` `ui/components/v3/curve/CurveGeometry.kt` | Lagen, Griffe, Treffer, Zeitleiste, freie Stellen der Beschriftungen – aus 2.11 verschoben, verhaltensgleich; 2.11 gibt `Sizes`/`Dimens` herein (`rememberCurveMetrics`), v3 `AtemDimens` (`rememberEditorCurveMetrics`) |
| ViewModel | `:feature:editor` `EditorViewModel`, `EditorSession` | Startwerte aus der Route (auch `start`: Startpunkt über leerem Editor, `restoreDraft`: verwaister Entwurf), Stand im `SavedStateHandle` (Listenformat von 2.11), Speichern, Auto-Speichern, Beginnen, „Danach Stille“, Startpunkt, Rückgängig, Umbenennen, Klang-Einstellungen für die Vorschau; geschrieben im App-Scope |
| Seite | `EditorScreen`, `EditorCurve`, `EditorTools.kt` (Infozeile, Werkzeug, Hinweis, Ablauf, Stille, Lehre, Startleiste), `EditorSheets.kt` (Blatt „Startpunkt“, „Name des Musters“, Zeilen „Rückgängig“ und Grenze), `EditorPreview.kt` (Vorschau, Ton), Dialog `LeaveDialog` | Seitentyp Werkzeug |
| Schale | `AtemraumApp` (`EditorRoute`, Anmeldung bei `EditorDrafts`, Nachfrage `DraftQuestion`), `AtemraumWege.kt` (`editorActions`, `openEditor`, `replaceEditorByTafel`), `EditorDraftSaver` (Speichern aus der Nachfrage) | Einstiege, Wege, Beginnen über den Raum |
| Bausteine | `:core:designsystem` v3 | `CautionButton`, `SecondaryButton(enabled)`, `AtemIconButton(bordered)`, `AtemIconToggle(enabled)`, `TextLink(annotated)`, `PageHeader(paneTitle, onTitleClick)`, `AtemIcons.Grid`; Tokens `AtemDimens.Curve*`, `AtemAlpha.Curve*`, `AtemMotion.AutoSaveSettle` (STYLEGUIDE §5.3) |

## Anatomie (RN-27)

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück zu Meins“, „zu Alle Übungen“, „zur Tafel von Abendwelle“, „in den Raum“; mit ungespeichertem Entwurf „Zurück. Fragt, ob du das Muster speichern willst“), Name als Laufschrift mit Stift ✎ (Tipp: „Name des Musters“), „gespeichert“, ▦ „Startpunkt wählen“ und im Entwurf die Diskette „In „Meins“ speichern“ | `PageHeader(onTitleClick)`, Name „Name: Langes Halten, umbenennen“; ab Schrift 1,5 steht der Name in einer eigenen Zeile unter dem Kopf und bricht zwischen Wörtern um (neben „gespeichert“, ▦ und Diskette blieben sonst ein paar Buchstaben); `paneTitle` fest „Muster-Editor“ (der Name folgt der Form; sonst kündigte jede Änderung eine neue Seite an); „gespeichert“ einmal je Sitzung angesagt |
| Infozeile | „Resonanz · 10 s je Atemzug · 6/min“ bzw. „angepasst · …“, bei intensiv die Warnmarke „intensiv“; während der Vorschau „Halten voll · noch 3 s“ | ein Knoten in Worten, keine Live-Region (in der Vorschau gesprochen nur die Phase); bricht nur an ihren Punkten |
| Rückgängig (RN-51 #rueckgaengig) | „Startpunkt „4-7-8“ übernommen.“ und „Rückgängig“, solange die Folge seit dem Startpunkt gleich ist | der Satz ist eine höfliche Live-Region; „Rückgängig: voriger Ablauf“ holt Folge, Auswahl und Ziel davor (`PatternEdit.undoTemplate`); danach steht dort „Voriger Ablauf zurück.“ (Live-Region, bis die Folge sich ändert), der Fokus geht an ▦ (A11Y-07) – ebenso, wenn die Diskette nach dem ersten Speichern verschwindet |
| Kurve | eine Linie in Glut (Ein und Aus als Bögen, Halten waagrecht), „voll“/„leer“ gestrichelt, Zeitleiste mit Sekunden, gestrichelter Rest hinter dem letzten Griff; gewählte Phase mit leiser Fläche, hellem Griff mit Schein und Sekunden in `Text` (gleiches Gewicht, TYPO-01); unten in der Karte „▶ Vorschau“ und der Schalter „Ton der Vorschau“ | Fläche `Surface1`; Griffe 48 dp Tippfläche; Ziehen in ganzen Sekunden 1–30, je Raste ein Tick; ein Knoten mit der Folge in Worten. Vorschau: ▶/❚❚ mit Zustand „läuft“/„angehalten“; ein Punkt (`AtemColors.Text`, `MechanicsDot`) läuft in Echtzeit über die Kurve, über allem; bei „Bewegung reduzieren“ kein Punkt, Phase und Ton bleiben |
| Grenze (RN-51 #grenze) | bei 12 Phasen unter dem Werkzeug „12 von 12 Phasen. Entferne eine, um eine neue einzufügen.“ | keine eigene Ansage (das Einfügen sagt „12 von 12 Phasen“ schon) |
| Werkzeug | „2. Halten voll“ (höfliche Live-Region), Stepper „− 12 s +“, Eimer mit Rand; „Nach Phase 2:“ und gleich breit „+ Ein“, „+ Halten“, „+ Aus“ | Sperrgrund im Namen (Eimer: „mindestens 2 Phasen“ bzw. „Ein Einatmen und ein Ausatmen bleiben“; Hinzufügen: „höchstens 12 Phasen“); passt die Zeile nicht, stehen Stepper und Eimer darunter, die drei Knöpfe untereinander |
| Hinweis | „Intensiv“ als Warnzeile, Gründe (Halten voll über 10 s, leer über 8 s, über 20 Atemzüge pro Minute), ob vorher der Hinweis zur Sicherheit kommt, Satz zu Schwindel | `CautionSection`, nie Glut; nur bei intensiv |
| Ablauf | Aufklapper „Ablauf · 3 von 12 Phasen · je 1 bis 30 s“ (ab Werk offen), je Phase Nummer, Name, Sekunden; die gewählte mit Fläche `Surface2` und Glut-Rand ringsum (`selectedRowMark`, E-11), ohne Häkchen und ohne Gewichtswechsel; darunter „Neue Phasen kommen hinter die gewählte. …“ bzw. beim bestehenden Muster der Satz zum Selbst-Speichern | Zeilen ≥ 48 dp, Rolle Optionsfeld in einer Gruppe, Name „Phase 2: Halten voll, 12 Sekunden“; der Aufklapper heißt gesprochen „Ablauf, 3 von 12 Phasen, je 1 bis 30 Sekunden“ |
| Danach Stille | `AdjustStepRow` aus/1–60 min, Vorgabe aus den Einstellungen, eigene Wahl „angepasst“ | beim bestehenden Muster gespeichert (`iv_muster-<id>_still`, derselbe Wert wie auf seiner Tafel), im Entwurf nur in der Sitzung |
| Lehre | Marke „Lehre · nicht untersucht“, Einordnung (Sanskrit kursiv), „Mehr dazu“, je Karte „*laṅghana* in der Yoga-Lehre ›“ | Yoga-Lehre `LehreRoute(focus)` (Scheibe 6 P3) |
| Startleiste | „− 5 min +“ und „Beginnen“ in Glut (die eine Glut-Fläche); passt „Beginnen“ nicht daneben, steht es darunter über die volle Breite | Name „Beginnen, ca. 5 Minuten[, danach 3 Minuten Stille][. Vorher kommt der Sicherheitshinweis]“ |
| Quer (RN-40) | links Kopf, Infozeile, Kurve; rechts Werkzeug bis Lehre und die Startleiste | beide Spalten scrollen für sich |

## Speichern (MUSTER-14, DECISIONS 2026-11-07)

- **Entwurf** („Neues Muster“, „Selbst gestalten ›“, „Als eigenes Muster anpassen ›“): gespeichert wird nur auf Wunsch. Die Diskette legt das Muster einmal an (`saveCustom`; ein Doppeltipp legt eins an, `savePending`), danach ist es im selben Editor ein bestehendes Muster und nimmt seine Wahl „Danach Stille“ mit. Zurück fragt nur, wenn der Stand vom Öffnen abweicht.
- **Bestehendes Muster** (✎ und nach der Diskette): jede Änderung schreibt sich selbst (`update`), entprellt `AtemMotion.AutoSaveSettle` (800 ms), sofort bei Zurück, im Hintergrund (`ON_STOP`), beim Ende des ViewModels und vor dem Beginnen. Das erste Schreiben legt den Stand beim Öffnen als Vorfassung ab; das Repository räumt Dauer und Phasen der Tafel-Anpassung weg, „Danach Stille“ bleibt.
- Scheitert das Anlegen, ist es wieder ein Entwurf (Fehler an den App-Scope wie 2.11); fehlt das Muster beim Aktualisieren, geht die Seite zurück.
- Stand und Stille-Wahl überstehen Drehen (ViewModel) und Prozesstod (`SavedStateHandle`, Listenformat von 2.11); ein Anlegen, das mit dem Prozess verloren ging, ist wieder ein Entwurf.
- **„Muster speichern?“ (RN-51):** „Speichern“ legt an und ersetzt den Editor durch die Tafel des neuen Musters (kam er von der Tafel des Tagesmusters, ersetzt die neue Tafel jene); „Weiter bearbeiten“ (auch Wegtippen) bleibt; „Verwerfen“ (Warnfarbe mit Zeichen, zuletzt) führt zur Herkunft.
- **Entwürfe (F-01):** Jede Sitzung meldet sich bei `EditorDrafts` an und bei bewusstem Verlassen ab. Endet die Activity mit einem ungespeicherten Entwurf (Shortcut, Erinnerung; `MainActivity.onDestroy` → `finished()`) oder führt „Zurück in den Raum“ am Ende einer Probe über ihn hinweg, wartet er als verwaister Entwurf. Die Schale v3 fragt im nächsten Bild über jeder Seite mit demselben Dialog, einen nach dem anderen: „Speichern“ legt ihn an (`EditorDraftSaver`, nimmt „Danach Stille“ mit; scheitert es, wartet er wieder), „Verwerfen“ lässt ihn fallen, „Weiter bearbeiten“ (auch Wegtippen) führt in den Raum und öffnet `EditorRoute(back = ROOM, restoreDraft = true)` mit genau dieser Sitzung (`takeReopened() as? EditorSession`). Nur im Speicher: Ein beendeter Prozess nimmt die Entwürfe mit (E-9 offen).

## Startpunkt, Umbenennen, Vorschau (P4)

- **Startpunkt (RN-28, ▦ im Kopf):** Blatt mit dem Satz „Womit fängst du an? Die Wahl ersetzt den Ablauf; „Rückgängig“ im Editor holt ihn zurück. …“, „Derzeit: Box“ bzw. „Derzeit: angepasst · passt zu keinem Startpunkt“ und sechs Zeilen aus `FreePatternTemplates` (Resonanz, Box, 4-7-8, Seufzer, Viloma I, Wechsel): Rhythmuskurve (ab Schrift 1,5 nicht), Name, Sekunden je Atemzug, Takt in Worten. Die passende Zeile mit Fläche und Glut-Rand ringsum (E-11), ohne Häkchen; Rolle Optionsfeld. Die Wahl schließt das Blatt und ersetzt den Ablauf (`applyTemplate`), der Name folgt der neuen Form. Die Vorschau hält beim Öffnen an.
- **Neues Muster (RN-52):** „+ Neues Muster“ in Meins öffnet `EditorRoute(start = true)`: Kopf „Neues Muster“, „noch kein Ablauf“, leere Kurvenkarte, darüber das Blatt mit „Womit fängst du an? Danach formst du den Ablauf an der Kurve …“ und „Derzeit: noch nichts gewählt“. Schließen (✕, Griff, Zurück) führt nach Meins, nichts wird angelegt und nichts angemeldet; die Wahl macht daraus einen Entwurf mit dieser Folge als Ausgangsstand (erst eine Änderung danach fragt beim Verlassen).
- **Umbenennen (RN-51 #name):** Dialog „Name des Musters“ mit Feld „Name“ (höchstens 80 Zeichen, auch beim Einfügen; Zeichen, die der Import nicht annimmt, nimmt es nicht an: `PatternEdit.nameInput`), Zähler „18 von 80 Zeichen“ als höfliche Live-Region, Satz „Ohne eigenen Namen heißt es nach seiner Form, etwa „Langes Halten“.“, „Abbrechen“ · „Fertig“ (auch auf der Tastatur). Folgt der Name der Form, beginnt das Feld leer; leer übernommen folgt er weiter der Form. Die Tastatur lernt den Namen nicht (SEC-PRIV-06).
- **Vorschau mit Ton:** ▶/❚❚ „Vorschau“ und der Schalter „Ton der Vorschau“ (gesperrt mit Grund, wenn der Klang der App „Aus“ ist) unten in der Kurvenkarte. Der Ton ist der der Übung (`PreviewCuePlayer` mit `AppPreviewSoundOutput`: Wechseltöne bzw. Dauerton, Lautstärke und Zäsur der Einstellungen, eigener Audio-Fokus). Still und angehalten: beim Ziehen an der Kurve, beim Startpunkt, beim Beginnen, unter dem Vollbild (`covered`), im Hintergrund (`ON_STOP`), beim Verlassen; still neben einem laufenden Ablauf; Kopfhörer ab schaltet den Ton aus (S-48). Die Wahl des Schalters übersteht Drehen.

Kein neuer gespeicherter Wert, keine Schema-Änderung (SECURITY.md und PRIVACY.md unverändert): `saved_patterns` mit Vorfassung und `iv_muster-<id>_still` gibt es seit 2.11/2.12.

## Wege

| Von | Nach | Zurück |
|---|---|---|
| Meins › „+ Neues Muster“ | `EditorRoute(back = MINE, start = true)`: Blatt „Startpunkt“ über leerem Editor (RN-52) | Meins (Schließen legt nichts an) |
| Nachfrage „Muster speichern?“ der Schale › „Weiter bearbeiten“ | Raum, dann `EditorRoute(back = ROOM, restoreDraft = true)` | Raum |
| Meins › ✎ an einem Muster | `EditorRoute(patternId, MINE)` | Meins |
| Muster-Tafel › ✎ | `EditorRoute(patternId, PLATE, title)` | die Tafel |
| Tafel des Tagesmusters › „Als eigenes Muster anpassen ›“ | `EditorRoute(daily, PLATE, title)` | die Tafel |
| Blatt „Muster des Tages“ › „Selbst gestalten ›“ | `EditorRoute(daily, MINE \| LIST)` | Meins bzw. Alle Übungen |
| Editor › „Beginnen“ | `RaumViewModel.startExercise(exercise, IntervalOverrides(duration, silence))`: Sicherheitsfrage und Nachfrage der Schale; der Editor bleibt unter dem Vollbild | – |
| Editor › Lehre | `LehreRoute(focus)` obenauf (ein Editor wird nie ersetzt, `openReading`); eine Übung aus der Lehre ersetzt dann keine Tafel unter dem Editor | Editor |

Es liegt höchstens ein Editor im Stapel (`openEditor`). Der Editor ist ein Werkzeug und zählt nicht zur Tiefe (navigation §2).

## Abweichungen

- **Diskette:** RN-27 führt danach weiter zur Muster-Tafel; gebaut nach DECISIONS 2026-11-07 (danach im selben Editor ein bestehendes Muster). Nur „Speichern“ im Dialog führt zur Tafel (RN-51).
- **„Danach Stille“** steht als Zeile im Editor, obwohl RN-27 sie nicht zeichnet (2.11 W4; sonst verlöre ein Entwurf die Wahl).
- **Zurücksetzen** auf den Stand beim Öffnen (2.11 in der Startleiste) gibt es nicht mehr – ein Funktionsverlust gegenüber 2.11 (Abdeckung Nr. 47a, Frage F16); ein bestehendes Muster holt seine Vorfassung auf der Tafel zurück, ein Entwurf wird verworfen, ein Startpunkt lässt sich mit „Rückgängig“ zurücknehmen.
- **Zurück-Herkunft:** `EditorBack` kennt Meins, Alle Übungen, Tafel und Raum (der Plan nannte „Muster des Tages“: Das Blatt schließt vor dem Weg, Zurück führt zur Seite darunter).
- **Vorschau:** Abdeckung Nr. 48 nennt die Atemfigur; gebaut ist der Punkt auf der Kurve (Auftrag Scheibe 5, KOMP-04: im Editor keine Atemfigur). Bei „Bewegung reduzieren“ bleiben Knopf, Phase und Ton (2.11 blendete die ganze Vorschau aus).
- **Erster Startpunkt (RN-52):** ohne Zeile „Rückgängig“ – davor gab es keinen Ablauf.
- **Grenze:** der Satz ist keine eigene Live-Region (RN-51 `role=status`), sonst spräche das Einfügen der zwölften Phase doppelt (A11Y-04).
- **Gate `UEBERDECKT`:** zählt die Laufschrift im Kopf nur im Rahmen ihrer Hülle (`MARQUEE_TITLE_TAG`); vorher galt ihre volle Länge als gezeichnet, und ein langer Name lag „unter“ ▦. Dafür meldet `ABGESCHNITTEN` eine Laufschrift, die nach ihrem Lauf weniger als sechs Zeichen zeigt.
- **Ende eines Probelaufs:** Ein im Editor begonnener Entwurf (`muster-entwurf`) hat am Ende kein „Anpassen“ (keine Tafel). Ein bestehendes Muster, im Editor begonnen: „Anpassen“ ersetzt den Editor durch seine Tafel mit offenem Blatt, Zurück führt dorthin, woher der Editor kam. „Zurück in den Raum“ lässt einen ungespeicherten Entwurf auf die Nachfrage der Schale warten und meldet den Editor ab; liegt ein solcher Editor unter einer Tafel, kommt die Tafel nach „Anpassen“ obenauf, statt den Editor mit abzuräumen.
- **Namensfeld:** Das Etikett „Name, höchstens 80 Zeichen“ steht sichtbar im Feld (kein `contentDescription` am Feld, wie 2.11); der Zähler spricht erst ab 71 Zeichen.
- **Satz im Hinweis:** „Vor dem Start kommt ein Hinweis zur Sicherheit.“ statt „… erscheint ein Sicherheitshinweis.“ – das lange Wort brach quer bei Schrift 2,0 im Wort (WORTBRUCH); steht nur, wenn die Frage wirklich kommt.

## Prüfung

- `RaumNavigationTest`: Probelauf eines Entwurfs endet ohne „Anpassen“, „Zurück in den Raum“ → Nachfrage → „Verwerfen“ bleibt auch nach dem Ende der Activity verworfen; „+ Neues Muster“ → Blatt „Startpunkt“, Schließen legt nichts an; Resonanz, ▦ „Box“, „Rückgängig“ holt 4·6; 81 Zeichen werden 80, leer heißt nach der Form; zwölf Phasen sperren „+ …“ und zeigen die Grenze; endet die Activity mit dem Entwurf, fragt die Schale, „Weiter bearbeiten“ öffnet ihn unverändert, „Speichern“ legt genau ihn an. Neues Muster → unverändert Zurück ohne Frage; geändert fragt Zurück, „Weiter bearbeiten“, „Verwerfen“ (nichts angelegt), „Speichern“ (Tafel des neuen Musters, Zurück zu Meins); Diskette → „gespeichert“, Auto-Speichern nach 800 ms ohne zweites Muster; „Beginnen“ startet genau Folge, Dauer (3 min) und Stille (2 min) der Seite; ✎ von der Muster-Tafel → intensiv → Zurück schreibt mit Vorfassung; intensiv → Sicherheitsfrage; ein fehlendes Muster führt zurück. Die Muster-Tafel öffnet mit ✎ den Editor.
- Szenen `v3_editor_neu`, `v3_editor_bearbeiten`, `v3_editor_grenze`, `v3_editor_rueckgaengig`, `v3_editor_vorschau`, `v3_editor_minimiert`, `v3_editor_speichern`, `v3_startpunkt`, `v3_startpunkt_neu`, `v3_editor_name`, bei Schrift 2,0 auch 412 dp, quer `v3_editor_quer`, `v3_editor_bearbeiten_quer`: Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE, UEBERDECKT.
- Die Prüfungen des Editors von 2.11 (`14_muster_editor_*`, der Editor-Fall im `DeviceFitTest`, `PatternEditorSaveTest`, `PatternEditorSafetyTest`) sind mit seinen Seiten entfallen (Phase 5, P5-4); der Fall „Bestätigung je Übung und Inhalt“ steht jetzt im `SafetySettingsTest` (`:core:data`).

## Offen

- Eigentümer: Diskette → im Editor bleiben (DECISIONS) oder zur Muster-Tafel (RN-27)? Zurücksetzen auf den Öffnungsstand wieder anbieten (F16, Abdeckung 47a)? „Resonanz“ statt „4·6“ bestätigen. E-9: Entwürfe überstehen das Wegwischen nicht.
- Ersetzt `openEditor` einen Editor mit ungespeichertem Entwurf (praktisch kaum erreichbar), wird der Entwurf nicht zur Waise.
- Geräte-Check am A54: TalkBack beim Ziehen der Kurve, im Blatt „Startpunkt“ und im Namensfeld (Zähler), Auto-Speichern beim Wechsel in den Hintergrund, Vorschau-Ton mit Kopfhörer und neben einem laufenden Ablauf, die Nachfrage nach Shortcut bzw. Erinnerung, Kurve bei Schrift 2,0 und 360 dp, quer.
