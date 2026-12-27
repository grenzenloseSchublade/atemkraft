# Spezifikation: Stille einrichten, Klang & Stimme, läuft, beendet (v3, Scheibe 2)

Stand 2026-12-02, Neubau v3.0 Scheibe 2, Pakete P2 und P3. Seit dem Umschalten (Phase 5) in Release und Debug; den Schalter `V3_UI` gibt es seit P5-3 nicht mehr. Baut auf [v3-raum.md](v3-raum.md), [v3-ablauf.md](v3-ablauf.md) und [ablauf-kern.md](ablauf-kern.md) (Abschnitt „Kern der Stille“) auf. Grundlage: Tafeln RN-23, RN-24, RN-50 #stille, [RN-NOTIZEN](../konzept/tafeln/RN-NOTIZEN.md), KL-3 und KL-5 in [ist-ziel.md](../konzept/ist-ziel.md), Abdeckung Nr. 98–112. Code: `feature/ablauf` (`StilleScreen`, `StilleSheets`, `StilleViewModel`), Bausteine `DurationChooser`, `MinuteRuler`, `Stepper`, `stillnessSummary` in `core/designsystem`.

## Seite statt Blatt

Die Tafel RN-23 zeichnet „Stille einrichten“ als **Seite** mit Kopf „Stille“ und „Zurück in den Raum“, RN-24 als Blatt darauf. navigation.md §2/§4, designsystem-v3 („Schicht“) und adr-nachtrag §2 nennen sie ein Blatt. Gebaut ist nach der Tafel (Tafel vor Konzepttext): Route `StilleRoute`, ein Blatt auf einer Seite statt Blatt auf Blatt. Offen zur Bestätigung beim Eigentümer.

## Anatomie RN-23

| Zone | Inhalt | Regel |
|---|---|---|
| Kopf | Zurück („Zurück in den Raum“), Titel „Stille“ | `PageHeader`, `paneTitle` „Stille“ |
| Satz | „Kein Takt, nichts zu tun. Die Form legt sich hin, du bleibst da.“ | `bodyLarge`, `Text2`, mittig |
| Form | Atemfigur im Stille-Zustand als Band (bis 110 dp, `BreathFormSize.BAND`) | KOMP-04: hier beginnt eine Stille; sie nimmt, was Satz, Dauer und Hinweis übrig lassen, unter 56 dp (`FormStageMinHeight`) entfällt sie; quer (Fenster unter 480 dp, RN-40) steht sie links in voller Bühne (40 % der Breite), rechts Wahl und Startleiste |
| Dauer | − · Zahl „20 Minuten“ · +; darunter Lineal 1–60 (mit + auch länger) und „∞ offen“ | `DurationChooser`; ± minutenweise, Ziehen und Tippen rasten je 5 min (1 → 5 → 10 …); offen: Mitte „∞ · offen, zählt hoch“, ± und Lineal leise; Raste mit Haptik wie der Zeitring von 2.11 (`dialTick`, kräftiger bei 1/15/30/45/60) |
| Hinweis | entfällt seit 2026-12-05 (Entscheid des Eigentümers: drei Zeilen Erklärung unter einer Zahl, die sich selbst erklärt; die Form hat dafür wieder Platz) | – |
| Band (fest) | Notenzeichen, „Klang & Stimme“, Wahl in einer Zeile („Gong alle 10 min · Body-Scan mit Stimme · vorher 3 min atmen“), Chevron; mit Fläche | `BandRow`, öffnet RN-24; steht fest über dem Knopf (einziger Weg zu Gong, Anleitung und Ende), quer scrollt es mit dem Inhalt (SEITE-03, Scheibe 7 P4); Zeile aus `stillnessSummary` (dieselbe wie RN-44), bricht nur an den Punkten um; ohne Stimme sagt sie „ohne Stimme“ |
| Startleiste (fest) | „Stille beginnen · 20 min“ (∞ „· offen“; mit „Vorher atmen“ „· ca. 23 min“ bzw. „· ab ca. 3 min“ wie 2.11), darunter „Kommt ins Logbuch, nur auf diesem Gerät. Die Wahl bleibt fürs nächste Mal.“ | die eine Glut-Fläche; passt die Beschriftung nicht in eine Zeile, stehen „Stille beginnen“ und „20 min“ ohne Punkt untereinander (`dotLines`); gesperrt, bis die gespeicherte Wahl gelesen ist; gesprochen „Stille beginnen, 20 Minuten“ bzw. „… erst 3 Minuten Resonanz-Atmung, dann 20 Minuten Stille“. Ab Schrift 1,5 und quer scrollt der Logbuch-Satz mit dem Inhalt, fest bleibt nur der Knopf |
| unten | Mini-Leiste eines laufenden Laufs | wie jede Seite |

Der Inhalt zwischen Kopf und Band scrollt nur als Notlösung: Auf 360 × 640 scrollt nichts bei Schrift 1,0, auf dem A54 nichts bis 1,3 (`SCROLLT` in `ScreenshotTest` und `RaumMatrixTest`); auf 360 × 640 bei 1,3 scrollt die Dauer (Band und Knopf bleiben sichtbar). Kein ◉ auf RN-23 (Tafel-Notiz), ◉ der Stille steht am Ende (RN-5b). Das Zurücksetzen ↺ der 2.11-Startleiste fehlt in Tafel und Abdeckung und ist nicht gebaut.

## Klang & Stimme (RN-24) und Klang fein einstellen (RN-50 #stille; bis 2026-12-05 „Ton und Welle“)

| Gruppe | Wahl | Abhängigkeit (KL-5) |
|---|---|---|
| Gong (mit „Gong anhören“ ▷, solange er klingt ■) | aus · Start & Ende · regelmäßig | regelmäßig heißt wie 2.11 auch Start und Ende |
| Abstand | 3 · 5 · 10 · 15 min | nur bei „regelmäßig“, sonst gesperrt („Abstand – nur bei „regelmäßig““); gilt sofort (app-weit, `med_gong_interval`) |
| Anleitung | aus · kurze Sätze · Body-Scan | ohne Stimme gilt „aus“, die anderen sind gesperrt: „Kurze Sätze und Body-Scan brauchen eine deutsche Stimme. Auf diesem Gerät ist keine.“ Die gespeicherte Wahl bleibt; geplant wird nach der Wahl, ohne Stimme schweigen die Sätze im Lauf (siehe „Speichern“) |
| Vorher atmen | Stepper aus … 10 min, „Erst Resonanz-Atmung, dann still.“ | Knöpfe mit Ziel im Namen, an den Grenzen gesperrt („Weniger, schon aus“) |
| Ende | Mit Gong · Zum Einschlafen | „Mit Gong“ nur mit Gong („Ohne Gong endet die Stille leise.“), „Zum Einschlafen“ nicht bei „∞ offen“ (Satz der Tafel) |
| Stimme | „jetzt: Thorsten“ (installierte gewählte Stimme) · „jetzt: Sprachausgabe des Geräts“ · „keine auf diesem Gerät“; „Andere laden ›“ bzw. „Stimme laden ›“ | schließt erst das Blatt (`closeThen`), dann die Stimmen (Übergang: die Seite von 2.11 im alten Look, bis Scheibe 7); Zurück öffnet „Klang & Stimme“ wieder (KL-5, AB-09) |
| Klang fein einstellen › | „Lautstärke mittel · Nachhall lang“ | ersetzt das Blatt (keine Schicht auf einer Schicht); Schließen führt zurück zu „Klang & Stimme“ |
| Fuß | „Gilt nur, wenn du still bist, ohne Übung davor. Die Stille nach einer Atemübung hat eine eigene, feste Begleitung …“ | KL-3: Die Stille nach dem Atmen erbt nichts (`SessionPlanFactory.silenceAfterBreath`) |

„Klang fein einstellen“ aus der Stille: Lautstärke (Leise · Mittel · Laut), Gong-Nachhall (Kurz · Lang, mit „Gong anhören“), „Ton und Vibration“ gesperrt mit Grund („Die Stille hat keinen Atemtakt …“). Lautstärke und Nachhall gelten sofort und für Atmen und Stille (dieselben Schlüssel wie die Einstellungen). Vorhören schweigt, solange ein Lauf da ist („Solange etwas läuft, bleibt das Vorhören still.“); „Gong anhören“ ist dann gesperrt und heißt „Gong anhören, still, solange etwas läuft“. Das Blatt schließt mit ✕ und Griff wie jede `AtemSheet` (die Tafeln zeigen „Fertig“; F5 hat für alle Blätter ✕ entschieden).

Gesperrte Wahlen (`ChoiceRow(enabled = …)`) bleiben sichtbar: ohne Fläche und ohne Rand, Wort `Text3`, nie gewählt, für TalkBack „deaktiviert“; der Grund steht als Satz darunter in `Text`.

## Speichern

Kein neuer Schlüssel. Der Entwurf kommt einmal aus `meditationSettings` (dieselben Schlüssel wie der Meditations-Tab von 2.11) und übersteht Drehen und das Ende des Prozesses im Hintergrund (`SavedStateHandle` des ViewModels, wie `rememberSaveable` in 2.11; nur Zustand der Seite, nichts auf der Platte). Gespeichert wird beim Beginnen über `setMeditationConfig` – im Raum (`RaumViewModel.startStillness`), weil die Seite dann schon geschlossen ist; auch, wenn die Nachfrage danach abbricht. „Stille beginnen“ wirkt erst, wenn die gespeicherte Wahl gelesen ist (sonst überschriebe der Standard sie). Gong-Abstand, Lautstärke und Nachhall sind Einstellungen und gelten sofort, wie in 2.11 und RN-50.

Abweichung zu 2.11: 2.11 speicherte beim Start ohne Stimme „Anleitung aus“ und prüfte die Stimme erst nach dem Countdown. Die Vorschau behält die Wahl und zeigt „aus“; die Plan-Fabrik plant die Sätze nach der Wahl, nicht nach der Stimme beim Planen – die Sprachausgabe des Geräts meldet sich erst nach dem Anbinden, ein schneller Start (Shortcut, RN-44) verlöre sonst die ganze Anleitung samt „Nochmal“. Ohne Stimme schweigt ein Satz (der Adapter spricht nur mit Stimme und nimmt dann auch keinen Fokus), die Mitte zählt Sätze und die Führung nennt die Stimme nur, solange eine spricht. Das Band „Stille“ in RN-44 nennt die Anleitung ebenso nur mit Stimme. Kommt die Stimme mitten im Lauf, spricht sie ab da.

## Wege

| Von | Nach | Tipps |
|---|---|---|
| Raum „Lieber nur Stille“ | RN-23 mit der letzten Wahl → „Stille beginnen“ | 2 (K3) |
| Fuß von RN-2, „Stille einrichten“ unter der Stille in RN-44 | RN-23 (die Schicht schließt erst) | – |
| Shortcut „Meditation“ (`meditation`, Beschriftung bleibt bis E-8) | RN-23 | 1 |
| RN-23 Zurück | Raum | – |
| „Stille beginnen“ | zurück in den Raum, dort beginnt der Plan (`SessionPlanFactory.stillness` mit „Vorher atmen“, Herkunft `STILLNESS`); läuft noch etwas, fragt der Raum (RN-25 #konflikt); nur im aktiven Ziel (`dropUnlessResumed`: ein zweiter Tipp in der Animation startet nichts doppelt, ebenso Zurück und „Stimme laden ›“) | – |
| Band „Stille“ in RN-44 | beginnt sofort mit der gespeicherten Wahl, derselbe Plan samt „Vorher atmen“ | 1 |

Die Sprachausgabe des Geräts bindet „Stille einrichten“ beim Öffnen an; der Raum tut es beim Start, wenn die gespeicherte Stille eine Anleitung will (sonst plant ein schneller Start aus RN-44 ohne Sätze).

## Stille läuft und beendet (RN-25, RN-5b, RN-5; Paket P3)

Der Lauf ist das Vollbild des Ablaufs ([v3-ablauf.md](v3-ablauf.md), Zeilen „Stille (eingerichtet)“, „Stille, Pause“, „Nachspüren der Stille“). Was die Mitte zeigt, kommt rein aus dem Kern (`silenceInfoOf`, [ablauf-kern.md](ablauf-kern.md)): Rest bzw. seit Beginn, nächster Intervall-Gong (nie am Ende, bei „Zum Einschlafen“ nie in den letzten 2 min, steht in der Pause), Body-Scan-Zähler, End-Gong. Der Titel heißt „Stille · 20 min“ bzw. „· offen“ – auch nach „Vorher atmen“, denn die Stille trägt dann die eigene Wahl; „Stille nach <Übung>“ bleibt der festen Stille nach einer Übung (KL-3). „Wo bin ich?“ sagt in der eingerichteten Stille die Zeit seit Beginn („seit 7 min still · noch 13 min“, offen nur „seit …“).

- **Zeit:** folgt „Zeit in der Stille“ (`med_show_time`, ab Werk an wie 2.11; E-5/F4 offen). Ohne sie bleibt wie in 2.11 nur die stille Form; die Pause sagt dann nur „Pausiert“ und was schweigt. Zeilen mit „·“ brechen nur am Punkt um (`DotText`). Bei Schrift ab 1,5 steht „Body-Scan · 7 von 15“ direkt unter der Zeit, der Satz zur Stimme entfällt.
- **Fortschritt:** „Fortschritt“ (`med_show_progress`, in 2.11 „Fortschritt als Ring“; ab Werk an wie 2.11; der Vorschlag in RN-11, ab Werk aus, ist E-5/F4 und offen): seit der UX-Prüfung 2026-12-02 (Befund 12) eine Haarlinie unter der Bühne wie beim Atmen (`ProgressHairline`, Kennung `ablauf-fortschritt`), sekundengenau aus der Uhr der Stille; bei ∞ keine. Vorher lag ein Ring um die liegende Form, den die gestrichelte Linie „ganz voll“ schnitt; die Linie gibt es seit 2026-12-03 nicht mehr (Atemfigur fühlbar). Das Gate `FIGUR-FREI` prüft die Stille wie das Atmen. Die Zeit sagen Uhr bzw. „Wo bin ich?“, die Linie ist Zeichnung.
- **TalkBack:** Die Worte der Mitte sind ein Fokus-Stopp (mit den Gesten als Aktionen); jedes Wort trägt seinen gesprochenen Namen, keine Überschrift darin – „Pausiert“, der Schweige-Satz und der Satz zur Stimme gehen so nicht verloren.
- **Führung:** „Gong Start & Ende“ nur, wenn am Ende ein Gong klingt; „Zum Einschlafen“ mit Gong heißt „Gong am Anfang“; die Stimme nur, solange eine spricht.
- **Ruhe:** nach `med_auto_calm` wie in Scheibe 1; „Beenden“ steht dann in Zone E. Beide Schalter stehen vorläufig unter Einstellungen › „In der Stille“.
- **Zum Einschlafen:** kein End-Gong, die letzten 2 min still (Kern), der Bildschirm darf ausgehen (`keepsScreenOn`); beim „Vorher atmen“ davor bleibt er wach.
- **Ende:** ab 1 min (darunter kein Eintrag, kein Ende-Screen). Titel „Stille · 20 min“ bzw. „Resonanz-Atmung → Stille“; Status „Nach 7 von 20 min beendet“ bzw. „Zu Ende · 20 min Stille“ (offen endet sie immer so und heißt „Zu Ende · 7 min Stille“); nach „Vorher atmen“ in der Stille früher beendet „Nach 7 von 20 min Stille beendet“ (nur die Minuten der Stille). „Nochmal“ wiederholt den ganzen Plan samt „Vorher atmen“; „Anpassen“ (nur bei Herkunft `STILLNESS`) schließt das Ende – der Eintrag bleibt – und öffnet „Stille einrichten“ mit der letzten Wahl. ◉ wie 2.11: die Stille (`meditation`), nach „Vorher atmen“ die Resonanz-Atmung (E-7, AB-13). Keine Körperzonen (E-9).
- **Logbuch:** wie 2.11 – reine Stille ein Eintrag `meditation`, mit „Vorher atmen“ genau ein Eintrag „Resonanz-Atmung → Stille“ mit Stille-Zeit (Kern, Regel 6: ein Gong).
- **Minimiert:** Leiste „Stille“ · „noch 12 min“ (offen „seit 7 min“, in der ersten Minute „seit unter 1 min“), Pause und ✕ „Stille beenden“; die Benachrichtigung zeigt offen „seit 7 min“ (wie 2.11 die Zeit seit Beginn), sonst die Restzeit; der Raum sagt „Die Form ruht mit deiner Stille.“ und „Stille verkleinert, sie läuft unten weiter.“; Beginnen fragt „Die Stille läuft noch“.

## Prüfung

`RaumNavigationTest`: zwei Tipps bis `Preparing [Silence]` mit der gespeicherten Wahl, Zurück in den Raum, Dauer −1 und „Vorher atmen“ 2 min im Blatt starten `[Breath(resonanz), Silence]` und sind gespeichert, Beginnen bei laufender Übung fragt nach; der Shortcut öffnet die Seite. Szenen `v3_stille_einrichten`, `v3_stille_einrichten_offen` (mit Mini-Leiste), bei Schrift 2,0 auch 412 dp breit und `v3_stille_einrichten_quer`; `v3_klang_stimme`, `v3_klang_stimme_ohne`, `v3_stille_ton_und_welle` (Gates WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE). P3: `RaumNavigationTest` „Stille – beenden, Anpassen, Vorher atmen mit Einschlafen, Nochmal“ und die Szenen im Test `v3StilleLaeuft` (siehe [v3-ablauf.md](v3-ablauf.md#prüfung)), dazu `BEENDEN` und `SICHTBAR` in allen laufenden.
