# Abnahme der Atem-Sitzung am Gerät (nach dem Test am S24)

Stand: 2026-12-03, Branch `build/v3-atemraum` nach den Paketen 1–4 der Sitzungs-Überarbeitung und dem Review danach (lokal, nicht gepusht,
Version unverändert 2.11.0). Grundlage: die Entscheidungen vom 2026-12-02 ([DECISIONS](../DECISIONS.md), Zeilen
2026-12-02 und 2026-12-03), [v3-ablauf.md](../spec/v3-ablauf.md), [sinne.md](../konzept/sinne.md) §11 und §12,
[v3-einstellungen.md](../spec/v3-einstellungen.md). Teil der [Abnahme 3.0](2026-12-02-abnahme-v3.md); Upgrade (A11) und
Schrift/TalkBack (A9) lassen sich dort mit Abschnitt 1 und 3 zusammen erledigen.

**Ergänzt 2026-12-04** nach den Paketen der Nacht (Auftrag des Eigentümers 2026-12-03 „mache alles weitere fertig“, lokal,
Version unverändert): Atemfigur fühlbar (die Glut-Welle ist eine ganze Scheibe, kein Lichtpunkt, keine gestrichelten Linien
und Marken) und Zahlen ruhig (gleich breite Ziffern, große Zahlen Regular). Neu sind A12–A15 und die Varianten V8–V12; was
die Nacht überholt hat, ist in A1–A3, V1, V2 und F10 nachgezogen. Yoga-Lehre und Zurücksetzen im Editor prüft die
[Abnahme 3.0](2026-12-02-abnahme-v3.md) (11.22, 11.23, 11.27, 11.28). Alle offenen Fragen stehen mit Empfehlung im
[Backlog](../BACKLOG.md#fragen-an-den-eigentümer) (EF-1 bis EF-26 für die Sitzung).

**Wozu:** Bewegung, Haptik und Ton lassen sich nur am Gerät beurteilen, nicht an Tafeln und nicht an Standbildern. Diese
Liste fasst zusammen, was du am S24 ansiehst, fühlst und hörst, bevor die Sitzung als fertig gilt. Jeder Punkt bekommt
eine Bildschirmaufnahme, ein Ergebnis (ok / Befund in einem Satz) und das Datum. Abschnitt 2 ist die Liste der Varianten
zum Ankreuzen; erst nach deiner Wahl werden sie fest und der Prüfstand verschwindet (Abschnitt 3).

**Was die Tests schon sichern** (deshalb hier nur noch das, was sie nicht sehen): Die Figur rechnet je Bild aus dem Anker der
Phase (Bewegungstest in `RaumNavigationTest`: 100 ms Abstand, der Füllstand ändert sich; `PhaseAnchorTest`); nichts schneidet
die Figur (Gate FIGUR-FREI in allen laufenden Szenen); die Figur ist in jeder Phase gleich groß (`v3FigurFest`); kein Weg
beendet mit einem Tipp (Verhaltenstest „Beenden mit Netz“, `EinstiegeTest` mit echter Benachrichtigung); ein Tipp zeigt und
verbirgt die Knöpfe (Verhaltenstest „Ruhe-Zyklus“); das Blatt „Führen mit“ bei Schrift 1,0 bis 2,0 ohne Scrollen bis 1,3 (Szenen `v3_fuehren_mit*`); die Führung im
Dunkeln (Tabelle „dunkel“ in `SessionEngineTest`); das Upgrade von 2.11 (`UpgradeFromV211Test`); Schrift 2,0 ohne
WORTBRUCH und ABGESCHNITTEN (Szenen `v3_werk_*`, `v3_frage_beenden*`).

## 0. Vorbereitung

| # | Schritt | Erledigt |
|---|---|---|
| 0.1 | Debug-APK aufs S24: `adb install -r sitzung-debug.apk` (Datei aus dem Analyse-Ordner, SHA-256 siehe Bericht des Pakets). Sie heißt „Atemkraft 3 (Vorschau)“ (`app.atemkraft.debug`) und liegt neben der installierten App. | ☐ |
| 0.2 | **Ab Werk:** Für A1–A10 soll die Vorschau ihre Vorgaben zeigen. Hat sie keine Daten, die du behalten willst: vorher `adb uninstall app.atemkraft.debug`. Sonst unter Mehr › Einstellungen › „Was siehst du beim Atmen?“ Sekunden, „Was als Nächstes kommt“ und Fortschritt aus. | ☐ |
| 0.3 | **120 Hz:** Einstellungen › Anzeige › Bewegungsglättung „Adaptiv“. Akku über 50 %, Energiesparmodus aus (er begrenzt auf 60 Hz). | ☐ |
| 0.4 | **Aufnahme:** Schnelleinstellungen › Bildschirmaufnahme mit „Medientöne“ (dann ist auch der Ton drauf), oder ohne Ton `adb shell screenrecord --bit-rate 12000000 /sdcard/Movies/A1.mp4` (höchstens 3 min, Strg+C beendet) und `adb pull /sdcard/Movies/A1.mp4`. Eine Aufnahme hat meist weniger Bilder je Sekunde als der Bildschirm: Ob etwas ruckelt, beurteilst du mit dem Auge, die Aufnahme ist nur der Beleg. Vibration zeigt keine Aufnahme; dafür ein Satz im Ergebnis. | ☐ |
| 0.5 | **Aufnahmen nicht ins Repo** (Größe; Benachrichtigungen anderer Apps können darauf sein). Sie bleiben auf dem Rechner, hier steht nur der Dateiname (`A1.mp4` …). | ☐ |
| 0.6 | **Prüfstand:** Im Vollbild einer laufenden Übung oben im Kopf der Knopf „Prüfstand der Atemfigur öffnen“. Öffnen pausiert die Übung; oben steht, was du prüfst, darunter die Figur und eine kleine Vorschau, die mit deiner Wahl atmet (Probe-Übung wählbar: Resonanz, 4-7-8, Seufzer, Viloma I). Es folgen nur die Regler der gewählten Figur (höchstens fünf, je mit einem Satz; die Vorgabe trägt „· Vorgabe“), „Alles auf Vorgabe“, zugeklappt „Weitere Vergleiche“ und „Technik“ (Führung dunkel, verspätete Bilder). Schließen lässt die Übung pausiert; „Weiter“ setzt sie mit der Wahl fort. Jede Wahl gilt, bis die App beendet wird, und wird nie gespeichert. Für A1–A10 die Vorgaben lassen; die Varianten erst in Abschnitt 2. | ☐ |
| 0.7 | **Übungen:** Cyclic Sighing, Physiological Sigh, Box-Atmung, 4-7-8-Atmung, für A2 auch Wim Hof (alle unter „Alle Übungen“). **Figur** wechseln: Mehr › Einstellungen › Atemfigur (Glut-Welle, Lichtkiesel, Kurve mit Stift, Glutkugel). | ☐ |
| 0.8 | **Bedienungshilfen aus (außer für A9):** Einstellungen › Bedienungshilfen › Installierte Apps. Läuft ein Werkzeug der Bedienhilfe (TalkBack, Braille, Schalter- oder Sprachsteuerung), gibt es keine Ruhe, nie „dunkel“, und der Hinweis verblasst nicht: A4, A6 und A10 prüften etwas anderes. Passwortmanager, Automatisierung und die Bedienungshilfen-Menüs zählen seit 2026-12-03 nicht mehr (UX-Paket 3; am Gerät prüft das Abnahme 3.0 11.20). Notieren, welche Dienste an waren: … | ☐ |

Die Zahlen in „Soll“ von A1–A3 sind nachgerechnet für den Bogen der Glut-Welle, wie er bis 2.12 lief (heute
„Bogen 2.12“ im Prüfstand, V8), auf 360 dp Breite (S24 hoch), Hub mittel, Seufzer 0,65: Scheitel 32 → 160 von 220 Einheiten,
also etwa 118 dp zwischen leer und voll; die Kurve ist ein Kosinus, das Nachatmen beginnt doppelt so schnell wie im Mittel und
läuft weich aus. Die Maße des tragenden Bogens (Vorgabe seit 2026-12-05) stehen in A12: Hub etwa 112 dp.

## 1. Checkliste

### A1 Die Figur läuft ohne Sprung

- **So:** Box-Atmung und 4-7-8-Atmung je 2 Atemzüge ansehen, mit allen drei Figuren. Dazu: Pause und Weiter mitten im Einatmen;
  minimieren (Knopf oben links) und die Figur in der Mini-Leiste ansehen; zurück in den Raum und die Figur dort ansehen.
- **Soll:**
  - Kein Ruckeln, kein Stehenbleiben mitten in einer Phase, kein Sprung beim Wechsel. Die Umkehr oben und unten ist weich:
    Nach 1 s von 4 s Einatmen ist die Figur erst bei 15 % (nicht 25 %), am schnellsten in der Mitte.
  - Bogen: Box (4 s Einatmen) höchstens etwa 46 dp/s, 4-7-8 (8 s Ausatmen) höchstens etwa 23 dp/s. Die Scheibe ändert ihren
    Durchmesser um etwa 114 dp, also Box höchstens etwa 45 dp/s, 4-7-8 höchstens etwa 22 dp/s.
  - Pause hält die Figur an Ort und Stelle; Weiter läuft von dort weiter.
  - Mini-Leiste und Raum zeigen denselben Rhythmus wie das Vollbild (im Raum der Rhythmus der laufenden Übung).
  - Kurve mit Stift: Das Band zieht gleichmäßig von rechts nach links (Box etwa 13 dp/s), ohne Zahlen.
- **Aufnahme:** `A1-glut.mp4`, `A1-kiesel.mp4`, `A1-kurve.mp4`, `A1-mini.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …
- **Dazu die Frage aus Stufe 0:** Reicht die Glut-Welle als Standard, jetzt wo sie flüssig läuft? ☐ ja ☐ nein, weil …

### A2 Halten ist von „hängt“ zu unterscheiden

- **So:** Box-Atmung (4 s Halten) und 4-7-8-Atmung (7 s Halten), je Figur ein Halten ansehen, ohne auf die Worte zu schauen.
- **Soll** (seit 2026-12-04 ohne Lichtpunkt und ohne Striche, Eigentümer 2026-12-03: „nicht gestrichelte Linien oder Marken“):
  - Glut-Welle (Scheibe) und Lichtkiesel: Die Figur steht und glimmt in einem ruhigen Auf und Ab von 4 s; kein Punkt wandert
    über sie oder um sie herum. Kurve mit Stift: Das Halten ist ein Plateau ohne Striche, das durch den festen Lichtpunkt
    (den Stift) zieht.
  - In der letzten Sekunde jeder Phase hellt sich der Rand auf (Vorankündigung); nach dem Wechsel klingt das Licht in etwa
    0,25 s aus, statt in einem Bild zu erlöschen.
  - Nach höchstens 1 s ist klar: Die App lebt, es wird gehalten.
  - **Wim Hof, Halten bis zum Atemreiz** (eine Runde, 30 Atemzüge abwarten): Die Figur glimmt weiter, auch nach einer Minute;
    nichts steht starr (das Pendeln des Lichtpunkts gibt es nicht mehr). Kurve mit Stift: In den Atemzügen zieht das Band in jeder Runde; im Halten
    danach liegt ein Plateau auf Höhe der Lunge (leer bzw. voll), kein Band, das steht oder zurückspringt.
- **Aufnahme:** `A2-box.mp4`, `A2-478.mp4`, `A2-wimhof.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A3 „noch ein“ ist sichtbar

- **So:** Physiological Sigh (2 s ein, 1 s „noch ein“, 5 s aus) und Cyclic Sighing (4 s, 1,5 s, 7 s), je 3 Atemzüge, alle drei
  Figuren.
- **Soll:**
  - Das Nachatmen ist ein eigener, schneller Hub, kein Weiterschleichen des ersten Einatmens. Der Rand leuchtet am Anfang
    kurz auf. Ein Halten gibt es nicht (der Inhalt bleibt, Entscheidung 2026-12-02).
  - Bogen (V8): Physiological Sigh: erstes Einatmen etwa 77 dp (höchstens etwa 60 dp/s), „noch ein“ etwa 41 dp mit etwa 83 dp/s am Anfang –
    also schneller als das erste Einatmen je war.
  - Cyclic Sighing: erstes Einatmen höchstens etwa 30 dp/s, „noch ein“ beginnt mit etwa 55 dp/s.
  - Kurve mit Stift: „noch ein“ ist eine Stufe im Band (etwa 36 dp hoch).
  - Scheibe: der Schwall des Nachschubs, siehe A13.
- **Aufnahme:** `A3-ps.mp4`, `A3-cs.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A4 Ein Tipp blendet ein und aus

- **So:** Eine Übung starten und 5 s nichts tun; dann auf freie Fläche (nicht auf die Figur) tippen, warten, noch einmal
  tippen. Dann auf die Figur tippen.
- **Soll:**
  - Nach 5 s verschwinden die Knöpfe und die Systemleisten (Status- und Navigationsleiste); Figur und Wort bleiben, nichts
    springt. „Beenden“ bleibt unten stehen.
  - Ein Tipp auf freie Fläche zeigt die Knöpfe, der nächste verbirgt sie wieder. Er pausiert nie.
  - Ein Tipp auf die Figur pausiert; noch einmal geht es weiter. **Achten auf:** Als Figur zählt die ganze Bühne (etwa
    360 × 200 dp), nicht nur der gezeichnete Bogen. Pausiert ein Tipp „in die Mitte“, der die Knöpfe verbergen sollte? (→ F7)
  - Der Hinweis heißt „Tippen zeigt und verbirgt die Knöpfe“. Dass ein Tipp auf die Figur pausiert, steht nirgends sichtbar
    (→ F9).
  - Lang drücken zeigt „Wo bin ich?“ 4 s über den Worten; die Figur behält ihre Größe.
- **Aufnahme:** `A4.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A5 Kein Beenden durch einen einzelnen Tipp

| # | Weg | Soll | Aufnahme | Ergebnis |
|---|---|---|---|---|
| 5.1 | Vollbild: „Beenden“ unten | Pausiert sofort, „Wirklich beenden?“ kommt von unten; „Weiter atmen“ groß, „Beenden“ leise darunter; der Satz zum Logbuch („Mit 4 min kommt sie ins Logbuch.“ bzw. „… nicht ins Logbuch.“) stimmt. | `A5-1.mp4` | ☐ |
| 5.2 | In der Frage: Zurück, daneben tippen, ✕ | Alle drei stellen den Zustand von vorher her: Die Übung lief, also läuft sie weiter, wo sie war. War sie vorher schon pausiert (Mini-Leiste: erst Pause, dann ✕), bleibt sie pausiert; nur „Weiter atmen“ setzt dann fort. | `A5-2.mp4` | ☐ |
| 5.3 | Frage offen lassen, 1 min warten | Bleibt pausiert, nichts endet. | `A5-3.mp4` | ☐ |
| 5.4 | In der Frage „Beenden“ | Erst jetzt endet sie; Eintrag im Logbuch nach der Regel aus 5.1. | `A5-4.mp4` | ☐ |
| 5.5 | Ruhe-Ansicht: einmal auf „Beenden“ | Der erste Tipp weckt nur, keine Frage. | `A5-5.mp4` | ☐ |
| 5.6 | Mini-Leiste: ✕ | Pausiert, öffnet das Vollbild mit der Frage. | `A5-6.mp4` | ☐ |
| 5.7 | Benachrichtigung: „Beenden“, Gerät entsperrt | Die App öffnet, pausiert und fragt. | `A5-7.mp4` | ☐ |
| 5.8 | Benachrichtigung: „Beenden“, Gerät gesperrt | Bis zum Entsperren läuft die Übung weiter; danach die Frage. Nichts endet. | `A5-8.mp4` | ☐ |
| 5.9 | Stopp von außen: `adb shell cmd media_session dispatch stop` (geht an die App, die zuletzt Ton spielte; oder Stopp an Kopfhörer/Uhr, falls vorhanden) | Pausiert nur. | `A5-9.mp4` | ☐ |
| 5.10 | Stille einrichten, laufen lassen, Kachel „Beenden · nur hier“ | Wie 5.1, mit „Weiter in der Stille“. | `A5-10.mp4` | ☐ |
| 5.11 | Im Countdown: ✕ der Mini-Leiste bzw. „Beenden“ in der Benachrichtigung | Gebaut: bricht ohne Frage ab (noch nichts begonnen, kein Eintrag) – wie „Abbrechen“ im Vollbild. Ob das so bleibt: F8. | `A5-11.mp4` | ☐ |
| 5.12 | In der Pause: „Von vorne“ | Gebaut: beginnt mit einem Tipp von vorn; ab 1 min wird das Begonnene wie bei „Beenden“ ins Logbuch geschrieben. Ob es erst fragen soll: F6. | `A5-12.mp4` | ☐ |

Bewusst ohne Frage: „Abbrechen“ im Countdown (noch nichts begonnen, kein Eintrag).

### A6 Nichts liegt auf der Figur

- **So:** Erst ab Werk ansehen (0.2). Dann Sekunden, „Was als Nächstes kommt“ und Fortschritt einschalten und eine Übung bei
  Schrift 1,0 und 2,0 ansehen; dabei einmal die Knöpfe zeigen und „Wo bin ich?“ fragen.
- **Soll:**
  - Ab Werk: in der Mitte nur Figur und Phasenwort, der Hinweis verblasst nach 2 s.
  - Fortschritt an: eine feine Linie unter der Bühne, nie ein Ring auf der Figur. (Die Stille behält ihren Ring.)
  - Sekunden und „Als Nächstes“ stehen nur in der Bedienschicht (Zeile fester Höhe über den Kacheln), nie auf der Figur; ab
    Schrift 1,5 gar nicht.
  - Die Figur ist in jeder Phase gleich groß; bei Schrift 2,0 kleiner, das Wort nie gebrochen.
- **Aufnahme:** `A6-werk.mp4`, `A6-an.mp4`, `A6-schrift2.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A7 Führen mit: Ton, Welle und Stimme in der Sitzung finden und einstellen (neu 2026-12-05)

Eigentümer 2026-12-05: „Der dauerhafte Ton ist nicht hinter Welle verborgen, sondern die Einstellung, was als Ton abgespielt
wird, ist ganz tief versteckt … der Weg von Welle zu Einstellungen erschließt sich mir nicht.“ Seitdem steht im Kopf ∿ „Führen“
und öffnet das Blatt „Führen mit“ mit denselben Zeilen wie Mehr › Einstellungen › Führen mit.

- **So:** Übung starten, Knöpfe zeigen, oben rechts ∿ „Führen“ tippen. Ton auf „Dauerton“ stellen und ▷ antippen; „Weiter
  atmen“. Danach Mehr › Einstellungen ansehen. Noch einmal öffnen, „Stimme“ antippen (mit und ohne geladene Stimme), „Ton“
  ausschalten, mit ✕ schließen.
- **Soll:**
  - Das Wort „Führen“ steht neben dem Zeichen; TalkBack sagt „Führen mit: Welle, Ton, Stimme“. Die Figur verschiebt sich
    beim Öffnen nicht (vorher schoben die Wort-Schalter sie um 19 dp nach oben).
  - Öffnen pausiert die Übung (Pause-Bild hinter dem Blatt); im Countdown pausiert sie, sobald das Atmen beginnt. ✕, Zurück und
    Wegtippen lassen sie pausiert; „Weiter atmen“ setzt genau dort fort.
  - Das Blatt wackelt nicht: Es bleibt ruhig stehen, auch nach 5 s, auch beim Schalten (nichts erscheint oder verschwindet).
  - Je Sinn der Schalter und direkt darunter seine Art: Vibration Welle · Impuls, Ton Töne · Dauerton mit ▷, Stimme mit
    „Stimmen ›“. Eine Art wählen schaltet den Sinn ein. ▷ spielt einen Atemzug mit dem gewählten Ton (nur in der Pause).
  - Alles ist dieselbe Einstellung wie in Mehr › Einstellungen › Führen mit (gleich dort zu sehen); „Ton aus“ bleibt aus, bis
    du es änderst (vorher galt es nur für diese Übung).
  - Spricht eine Stimme: „Stimme“ geht an, ab der nächsten Phase spricht sie. Spricht keine: der Satz zur Sprachausgabe im
    Blatt, „Stimmen ›“ führt zu „Stimmen“, die Übung wartet pausiert unten in der Leiste; Zurück öffnet sie wieder.
  - „Ton“ aus nimmt nur die Töne; die Stimme spricht weiter.
  - In den Einstellungen: eine Gruppe „Führen mit“ (Vibration, Ton, Stimme je mit Art) und eine Zeile tiefer „Klang fein
    einstellen ›“ (Lautstärke, Gong-Nachhall, Wechsel betonen).
  - Am S24 notieren: Gibt es eine deutsche Sprachausgabe des Geräts (Samsung oder Google)? ☐ ja ☐ nein
- **Aufnahme:** `A7.mp4` (mit Medientönen)
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A8 Die Tafel kommt von unten, Übergänge zeigen ihre Herkunft

- **So:** Im Raum „Unter der Form“ antippen und mit Zurück schließen. Ein Blatt des Raums öffnen. Eine Übung minimieren und
  die Mini-Leiste wieder antippen. „Lieber nur Stille“. Danach dasselbe mit Einstellungen › Bedienungshilfen ›
  Sichtbarkeitsverbesserungen › „Animationen entfernen“.
- **Soll:**
  - Die Tafel gleitet von unten herein, der Raum bleibt stehen; Zurück schiebt sie nach unten weg.
  - Das Vollbild wächst aus der Mini-Leiste und schrumpft beim Minimieren dorthin zurück; Countdown und Ende blenden nur über.
  - „Lieber nur Stille“ öffnet „Stille einrichten“ von unten.
  - Mit „Animationen entfernen“ wird überall nur überblendet; die Figur zeigt je Phase ein stehendes Bild (ein, aus, halten,
    „noch ein“), keine stehende volle Welle.
  - Ist der Übergang Mini-Leiste ↔ Vollbild zu viel Bewegung? ☐ passt ☐ zu viel
- **Aufnahme:** `A8.mp4`, `A8-reduziert.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A9 Schrift 2,0 und TalkBack

- **So:** Schrift per `adb shell settings put system font_scale 2.0` (zurück mit `1.0`). Eine Übung durchgehen: Countdown,
  Atmen, Knöpfe, Pause, „Wirklich beenden?“, Ende. Dann TalkBack an (Bedienungshilfen › TalkBack, oder beide Lautstärketasten
  3 s) und denselben Weg mit Wischen gehen.
- **Soll:**
  - Schrift 2,0: kein Wort bricht um, nichts ist abgeschnitten, nichts muss gescrollt werden, um Phasenwort, „Pausiert“ oder
    „Beenden“ zu sehen; die Figur wird kleiner, das Wort nie.
  - TalkBack: Mit Bedienhilfe gibt es keine Ruhe-Ansicht und nie „dunkel“, die Knöpfe bleiben. Jeder Wechsel der Phase wird
    einmal angesagt.
  - Pause/Weiter, „Wo bin ich?“ und „In die Stille“ sind Knöpfe mit Namen; im Blatt „Führen mit“ sagen die Schalter
    „Schalter, an/aus“, die Arten „Art des Tons“ als Gruppe.
  - Beenden → „Wirklich beenden?“ wird mit Titel angesagt, der Fokus steht auf „Weiter atmen“; Doppeltipp führt weiter, der
    Fokus geht zurück an „Pause“.
- **Aufnahme:** `A9-schrift2.mp4`, `A9-talkback.mp4` (mit Medientönen, damit die Ansagen drauf sind)
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A10 „Beim Atmen dunkel“ mit geschlossenen Augen

- **So:** Mehr › Einstellungen › „Beim Atmen dunkel“ an, Vibration an, Töne an. Box-Atmung starten, nach dem ersten Atemzug die
  Augen schließen, 2 min nur fühlen und hören. Dann Physiological Sigh genauso. Danach einmal mit nur der Stimme als Führung
  (Töne und Vibration aus).
- **Soll:**
  - Nach 5 s ohne Berührung wird der Schirm schwarz, unten atmet ein schwacher Glutsaum mit (im dunklen Raum nicht störend
    hell? ☐ passt ☐ zu hell).
  - Halten beginnt mit seinem Impuls; 1 s vor dem Ende des Haltens kommt ein kurzer, leichter Impuls (45 ms). Fühlbar?
    ☐ ja ☐ zu schwach.
  - „noch ein“ beim Physiological Sigh ist eine Stufe aus zwei Impulsen, der zweite stärker, deutlich anders als ein
    gewöhnlicher Impuls? ☐ ja ☐ nein.
  - Die Stimme sagt nur die ersten 3 Atemzüge an, danach führen Ton und Vibration. Ist sie der einzige Kanal, spricht sie weiter.
  - Der erste Tipp weckt nur; wach pausiert ein Tipp auf freie Fläche (nur in diesem Modus). Lang drücken: Mit Stimme antwortet
    sie auf „Wo bin ich?“, der Schirm bleibt schwarz.
  - Mit geschlossenen Augen weißt du jederzeit, in welcher Phase du bist? ☐ ja ☐ nein, bei …
- **Aufnahme:** `A10-box.mp4`, `A10-ps.mp4` (mit Medientönen; Vibration als Satz im Ergebnis)
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A11 Upgrade von 2.11 behält die Anzeigen

Geht nur mit der Release-Kennung `app.atemkraft` (die Vorschau ist eine eigene App) auf dem Gerät, auf dem 2.11 läuft (A54).

- **So:**
  1. In 2.11 unter Einstellungen notieren (Bildschirmfoto), wie Sekunden, „Was als Nächstes kommt“ und „Fortschritt als Ring“
     stehen; vorher „Exportieren“ als Rückfallsicherung.
  2. Signierte Release-APK bauen (`scripts/build.sh assembleRelease`; den Schlüssel liest nur das Skript) und darüber
     installieren: `adb install -r` (gleicher versionCode 44, nicht deinstallieren).
  3. Mehr › Einstellungen › „Was siehst du beim Atmen?“ ansehen und eine Übung starten.
- **Soll:**
  - Alle drei Schalter stehen wie in 2.11, auch einer, den du dort aus hattest.
  - War „Fortschritt“ an: eine feine Linie unter der Bühne statt des Rings auf der Figur.
  - Im Release-Build gibt es im Kopf des Vollbilds keinen Knopf „Prüfstand“.
  - Gegenprobe Neuinstallation (Vorschau aus 0.2): alle drei aus.
- **Bekannter Restfall:** Eine 2.11-Installation, die noch nie eine Einstellung gespeichert hat, gilt als neu und bekommt
  „aus“ (Frage F1 in Abschnitt 2).
- **Aufnahme:** `A11-vorher.png`, `A11-nachher.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A12 Die Figur wird gefühlt: wo unten das Ende ist (seit 2026-12-04, Glut-Welle neu 2026-12-05)

Eigentümer am S24, 2026-12-03: „man muss noch besser erkennen, wo unten das Ende ist und wann Zwischenstufen sind … Es soll
GEFÜHLT werden. Das hatten wir vorher mit dem Kreis (Version 2.x) besser im Griff.“ Und 2026-12-05 zur ganzen Scheibe: „jetzt
ist das Design zu stark verändert. Wir können es zusätzlich machen, aber die Glut, der Verlauf und die anderen Darstellungen
müssen ja trotzdem stimmen.“ Seitdem ist die Glut-Welle wieder ein Bogen, der über Ruhelage, Krümmung und Licht trägt
(Recherche 2026-12-05); die Scheibe ist die vierte Figur „Glutkugel“.

- **So:** Mehr › Einstellungen › Atemfigur „Glut-Welle“, Prüfstand auf den Vorgaben (tragend, Krümmung mittel, Ruhelage
  mittel, Hub mittel, Nachsetzen an, Vorschein aus). Resonanz-Atmung 1 min, dann 4-7-8-Atmung 2 Atemzüge und Viloma I einen
  Atemzug: erst hinsehen, dann nur aus dem Augenwinkel (den Blick neben das Telefon legen). Einmal Pause und Weiter, einmal
  „In die Stille“. Zum Vergleich im Prüfstand „Bogen 2.12“. Danach Glutkugel, Lichtkiesel und Kurve mit Stift je einen
  Atemzug. Zum Schluss Raum, Mini-Leiste, Ende und die Vorschau unter Einstellungen › Atemfigur ansehen.
- **Soll (Glut-Welle):**
  - Auf der Figur steht nur sie selbst: keine gestrichelte Linie, keine Marke, kein Ring, kein Punkt, keine Zahl.
  - Glut, Verlauf, Schein und Rand wie in 2.12: ein Glutbogen mit Glutmasse darunter, die nach unten in den Grund ausläuft.
  - Leer ist eine dunkel glühende Kuppe, immer gleich hoch (am S24 etwa 138 dp unter der Oberkante der Bühne), ganz über dem
    Ausblenden – sie verschwindet nie. Ausatmen landet dort mit einem kaum merklichen Nachsetzen (unter 2 dp) und ruht;
    nachgesetzt wird nur ein Ausatmen ab 2 s, das leer landet (nicht bei Feueratmung, nicht auf den Viloma-Stufen).
  - Einatmen: Der Bogen steigt (etwa 112 dp), wird breiter, heller und wärmer; seine Schultern fallen links und rechts im Bild
    sichtbar ab, man sieht einen großen Kreis. Der Schein folgt etwas träger. Ausatmen: kühler, dunkler, kupfern.
  - Viloma I: drei Stufen von je etwa 37 dp, dazwischen steht der Bogen wirklich still und nur sein Schein glimmt.
  - Halten: Lage fest, nur der Schein glimmt langsam (4 s); oben heller als unten. Seufzer: „noch ein“ ist ein kurzer, schneller
    Hub über die erste Spitze mit leisem Aufleuchten.
  - Pause: Der Bogen steht, wo er war. In der Stille liegt er tief und flach in der Farbe der Stille.
- **Soll (Glutkugel, Lichtkiesel, Kurve mit Stift):**
  - Glutkugel wie die Scheibe der Nacht: Leer ist immer derselbe kleine, glimmende Kern (am S24 etwa 83 dp), voll füllt sie die
    Bühne fast (etwa 197 dp); ein wächst sie, wird heller und wärmer; langsames Schimmern (etwa 8 s).
  - Lichtkiesel und Kurve mit Stift wie vor der Nacht (Verläufe, Farben, Bewegung), nur ohne Lichtpunkt beim Halten,
    gestrichelte Plateaus und Grundlinie; der Stift der Kurve bleibt. In der Stille behalten beide ihre Liegelinie. Beide
    blenden unten nicht mehr in den Grund aus (Prüfung 2026-12-04).
  - Raum, Mini-Leiste, Ende und Vorschau zeigen dieselbe Figur wie das Vollbild.
- **Fragen:**
  - Spürst du ohne Worte und Zahlen, wann du unten angekommen bist? ☐ ja ☐ nein, weil …
  - Liest du den Bogen als Teil eines großen Kreises (nicht als Wasserstand)? ☐ ja ☐ nein → Krümmung „stark“ (V13)
  - Ruhelage im dunklen Zimmer: ☐ passt ☐ zu dunkel ☐ zu hell (`AtemAlpha.ArcRest`) · Höhe ☐ passt ☐ höher ☐ tiefer (V14)
  - Hilft das Nachsetzen beim Landen, oder wirkt es wackelig? ☐ hilft ☐ stört (V15)
  - Glutkugel: Blendet sie im dunklen Zimmer bei voller Lunge? ☐ nein ☐ ja
- **Aufnahme:** `A12-glut.mp4`, `A12-glutkugel.mp4`, `A12-kiesel-kurve.mp4`, `A12-orte.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A13 Zwischenstufen und Halten fühlbar (seit 2026-12-04)

- **So:** Physiological Sigh und Cyclic Sighing je 3 Atemzüge; Viloma I (Einatmen in Stufen) und Viloma II (Ausatmen in
  Stufen) je 2 Atemzüge; Box-Atmung und 4-7-8-Atmung je ein Halten; Wim Hof bis ins Halten nach der ersten Runde, dort 1 min.
  Zuletzt mit „Animationen entfernen“ (Einstellungen › Bedienungshilfen › Sichtbarkeitsverbesserungen) Physiological Sigh und
  Box-Atmung kurz.
- **Soll (Glut-Welle, Vorgabe; die Glutkugel in Klammern):**
  - **Seufzer („noch ein“):** Nach dem ersten Einatmen (bis 0,65) kommt ein kurzer zweiter Hub über die erste Spitze,
    schneller als das erste Einatmen, mit leisem Aufleuchten des Rands (die Kugel hellt auf). Sein Gipfel liegt bei einem
    Drittel des Nachatmens; der Bogen schießt voraus, schlägt aber nicht oben an und steht nicht still, sondern gleitet bis zum
    Ende des Nachatmens nach und ist dann voll. Danach sinkt er langsam auf die Ruhelage (die Kugel in den Kern).
  - **Viloma:** Jede der drei Stufen hebt sichtbar (Glut-Welle mindestens 15 % der Bühne), dazwischen steht die Figur wirklich
    still und glimmt; jede Stufe ist ein eigener Schritt, ohne Marke.
  - **Halten** (Box, 4-7-8): Der Bogen steht, nur sein Schein glimmt in einem ruhigen Auf und Ab von 4 s – voll deutlich,
    leer schwächer (die Kugel wird als Ganzes etwas dunkler und wieder hell); nach 1 s ist klar, dass gehalten wird und nichts
    hängt. Am Anfang und am Ende des Haltens springt die Helligkeit nicht.
  - **Wim Hof, offenes Halten:** Sie glimmt weiter, auch nach einer Minute.
  - **Animationen entfernt:** kein Schimmern, kein Schwall, kein Nachsetzen; je Phase ein stehendes Bild, der Wechsel blendet
    über. Die Glut-Welle steht dabei an einem Ort (halbe Höhe), nur ihr Licht sagt die Phase (voll hell, leer dunkel); bei
    Kugel und Kiesel sagt es die Größe.
- **Fragen:** Fühlst du beim Seufzer die Zwischenstufe? ☐ ja ☐ zu schwach (V11) ☐ zu stark · Viloma: Stufen spürbar?
  ☐ ja ☐ nein · Halten: lebendig oder unruhig? ☐ passt ☐ zu unruhig (V10) · Halten voll lebendig? ☐ ja ☐ wirkt starr
- **Aufnahme:** `A13-ps.mp4`, `A13-cs.mp4`, `A13-viloma.mp4`, `A13-halten.mp4`, `A13-reduziert.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A14 Zahlen springen nicht (seit 2026-12-04)

Eigentümer am S24, 2026-12-03: „das Widget → welcher Schriftstil wird verwendet? wie werden die Zahlen dargestellt“. Welche
Stelle gemeint war, ist offen; umgestellt sind alle laufenden und großen Zahlen (TYPO-04, DECISIONS 2026-12-04).

- **So:**
  - Countdown einer Übung (3, 2, 1) und die Zeit in der Pause ansehen.
  - Stille einrichten: die Dauer mit − und + von 9 auf 12 min stellen. Eine Stille mit „Zeit in der Stille“ 2 min laufen
    lassen, dabei über einen Wechsel wie 10:00 → 9:59 bzw. 1:00 → 0:59 schauen; die Pause der Stille ansehen.
  - Einstellungen › „Was siehst du beim Atmen?“: Sekunden und „Was als Nächstes kommt“ an, eine Übung ansehen; dann
    verkleinern und die Mini-Leiste lesen.
  - Editor: einen Stepper und die Sekunden über der Kurve ändern. Logbuch: die Dauern rechts in den Zeilen. Erinnerung ›
    „Uhrzeit wählen“: „Jetzt: 08:30 Uhr“. Die Benachrichtigung einer laufenden Übung lesen.
- **Soll:**
  - Beim Zählen wandert keine Ziffer, kein Doppelpunkt und keine Einheit zur Seite (gleich breite Ziffern); Dauern im
    Logbuch stehen bündig untereinander.
  - Countdown, Zeit der Stille und die Minuten der Dauerwahl stehen groß in normalem Gewicht (Regular, 52 sp), nicht fett;
    das Phasenwort bleibt fett.
  - Feste Zahlen im Fließtext („Zu Ende · 6 min“, Muster des Tages) bleiben wie gesetzt; sie ändern sich nicht vor den Augen.
  - Die Benachrichtigung bleibt in der Schrift des Systems und nennt ganze Minuten („N min verbleibend“, „seit N min“), keine
    laufende Uhr.
- **Fragen:**
  - Welche Stelle war „das Widget“? ☐ Countdown ☐ Zeit der Stille ☐ Dauerwahl ☐ Benachrichtigung ☐ andere: …
  - Wirkt Regular bei 52 sp im Dunkeln kräftig genug? ☐ ja ☐ nein, lieber fett (eine Zeile in `Type.kt`)
  - Die Stundenkacheln im Blatt „Uhrzeit wählen“ (00–23) auch mit gleich breiten Ziffern? ☐ ja ☐ nein
  - Mini-Leiste „noch N min“ und Benachrichtigung „N min verbleibend“ gleich formulieren? ☐ ja ☐ nein
- **Aufnahme:** `A14-countdown.mp4`, `A14-stille.mp4`, `A14-dauer.mp4`, `A14-zahlen.png` (Logbuch, Editor, Uhrzeit)
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A15 Außerhalb der Sitzung

Yoga-Lehre in Kapiteln mit Zurück Schritt für Schritt und Lesestelle (Eigentümer 2026-12-03: „Zurück … beendet direkt bei
einem Zurück, und man findet die Stelle nie wieder“) sowie Zurücksetzen im Editor (F16) stehen in der
[Abnahme 3.0](2026-12-02-abnahme-v3.md), Punkte 11.22, 11.23, 11.27 und 11.28.

### A16 Umkehr weich, Worte ruhig (seit 2026-12-05)

Eigentümer am S24: „Generell kann der Übergang schöner/besser von dem Highlight zu der anderen Richtung des Atems gehen.“ –
„bei dem Seufzer-Atem … was nicht stimmt ist das schnelle Wechseln der Ansagen … und die Schnelligkeit, mit der sich die Worte
ändern. Das wirkt abgehackt.“ Gerendert und angesehen 2026-12-05 (Bildfolgen und Zeitplan beim Auftrag); am Gerät noch offen.

- **So:** Physiological Sigh und Cyclic Sighing je 3 Atemzüge, Resonanz und Viloma I je 2, Feueratmung eine Runde, Wim Hof
  10 Atemzüge, ein eigenes Muster „1 s ein, 4 s aus“ – mit allen vier Figuren; einmal mit Stimme, einmal mit TalkBack, einmal
  mit „Bewegung reduzieren“.
- **Soll (Umkehr):**
  - In der letzten Sekunde einer Phase hellt sich der Rand weich auf (langsam beginnend), nach dem Wechsel klingt er in etwa
    0,7 s weich aus – kein Aufblitzen, kein Abreißen genau in der Umkehr (`endingAt`, `ANNOUNCE_FADE_MS`).
  - Seufzer: Beim Übergang „noch ein“ → „aus“ oben blitzt nichts mehr auf (vorher leuchtete der Rand dort von 0 auf voll und
    erlosch in 0,25 s); das Nachatmen leuchtet weich an und ab.
  - Feueratmung: kein Flackern des Rands zweimal je Sekunde; nur die Bewegung trägt den Takt.
  - Der Schein der Glut-Welle zieht träge nach, auch über den Wechsel (kein Ruck am Wendepunkt).
  - „Bewegung reduzieren“: je Phase ein stehendes Bild, kein Licht-Puls.
- **Soll (Worte):**
  - Seufzer: „ein“ bleibt über das Nachatmen stehen, darunter blendet leise „… und noch etwas nach“ ein; dann „aus“. Jedes
    Wort wechselt als Überblendung (etwa 0,35 s) an derselben Stelle, mittig – nichts schiebt, nichts springt am Ende der Blende
    zur Seite (Viloma „ein“ ↔ „Halten“, Hinweis „durch die Nase“ → „lang, durch den Mund“).
  - Der Hinweis („durch die Nase“) kommt nur, wenn sich sein Text ändert, steht 2 s und verblasst; während der Ergänzung tritt er
    zurück. Ein schon verblasster Hinweis leuchtet beim Wechsel nicht noch einmal auf (Nadi Shodhana „links“ → „rechts“, 4-7-8,
    auch mit „Bewegung reduzieren“).
  - Feueratmung: ein ruhiges „im Takt“ für die 30 Stöße (Hinweis „Stoß, durch die Nase“), dann „locker“.
  - Box, 4-7-8, Resonanz: wie bisher, nur weich überblendet. Viloma I: „ein“ und „Halten“ wechseln alle 2 s (echte Pausen).
  - Wim Hof: „ein“ und „aus“ wechseln weiter alle 1,5 s (die Grenze für kurz liegt darunter), die Hinweise „tief“ und „locker,
    durch den Mund“ ebenso – sie verblassen nicht. Das ist das kürzeste Wort der App (nicht 1,8 s, wie zuerst gemeldet).
  - Eigenes Muster „1 s ein, 4 s aus“: beim Einatmen steht in jeder Runde groß „ein“ (vor der Prüfung stand ab der zweiten
    Runde „aus“).
  - TalkBack: je Atemzug höchstens „ein“ und „aus“ beim Seufzer, einmal „im Takt“ bei der Feueratmung – keine Ansage-Flut.
  - Stimme: nie zwei Ansagen enger als 1,5 s; beim Physiological Sigh nur „ein“ und „aus“, bei Cyclic Sighing (1,5 s
    Nachatmen) zusätzlich „noch ein“.
- **Fragen:**
  - Wirkt „… und noch etwas nach“ unter „ein“ richtig? ☐ ja ☐ anders: …
  - Feueratmung: „im Takt“ als Sammelwort? ☐ ja ☐ anders: …
  - Viloma: sollen die 2-s-Stufen auch gebündelt werden („ein“ mit „1. Stufe … Pause …“ darunter)? ☐ nein, so lassen ☐ ja
  - Wim Hof: „ein“/„aus“ alle 1,5 s (auch die Stimme) – abgehackt wie beim Seufzer? ☐ so lassen ☐ bündeln („im Takt“)
  - Viloma, Seufzer: Licht vor jedem Wechsel (alle 2 s) – zu viel? ☐ passt ☐ nur vor der Umkehr ein ↔ aus
- **Aufnahme:** `A16-ps.mp4`, `A16-cs.mp4`, `A16-feuer.mp4`, `A16-talkback.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A17 Start und Ziel erkennbar: der Ziel-Schein (seit 2026-12-05)

Eigentümer: „Start und Ende einer jeden Visualisierung des Atems muss erkennbar sein. Wenn es keine Marker gibt, die das Ziel
(Start, Ende) anzeigen, ist es schwer abzuschätzen.“ Entscheid: Variante „Ziel der Phase“. Gerendert und angesehen 2026-12-05
(alle vier Figuren über Resonanz, 4-7-8, Physiological Sigh, Viloma I); nach der Prüfung nachgebessert (Glutkugel ohne Blitz beim
Ankommen und mit dem Ziel „voll“ in voller Größe, Seufzer-Ziel wandert voraus, Bogen der Welle weicher); am Gerät noch offen.

- **So:** Resonanz 2 Atemzüge, 4-7-8 einer, Physiological Sigh 3, Viloma I 2 – mit allen vier Figuren; im dunklen Zimmer am S24,
  einmal mit „Bewegung reduzieren“; dazu Raum, Mini-Leiste, Tafel-Vorschau und die Kacheln „Atemfigur“ in den Einstellungen.
- **Soll:**
  - Beim Einatmen glimmt oben, wo „voll“ ist, ein weicher Schein; beim Ausatmen unten an der Ruhelage (Glut-Welle: ein weicher
    Bogen; Glutkugel: ein Hof in voller Größe bzw. ein Schimmer um den Kern; Kiesel: seine volle bzw. flache Gestalt; Kurve: ihr
    Zielpunkt). Kein Strich, keine Linie, keine Strichelung, keine Skala.
  - Die Figur wächst bzw. sinkt in ihren Schein hinein; beim Ankommen gehen beide leise zusammen auf, kein Blitz.
  - Am Wechsel verblasst der alte Schein und der neue erscheint weich (etwa 0,5 s), zusammen mit dem Licht der Umkehr.
  - Halten: der Schein verblasst (Ziel erreicht); offenes Halten, Feueratmung und Stille: kein Schein.
  - Seufzer: erst das Ziel der ersten Spitze, beim Nachatmen darüber bis voll. Viloma: je Stufe die nächste Stufe.
  - Im Dunkeln erkennbar, aber nicht blendend. „Bewegung reduzieren“: der Schein steht.
- **Fragen:**
  - Stärke (Prüfstand „Licht am Ziel“): ☐ leise (Vorgabe) ☐ mittel ☐ deutlich ☐ aus
  - Zeigt der Schein das Ziel klar, ohne als Linie zu wirken? ☐ ja ☐ Befund: …
  - Vergleich „Start und Ziel immer“ (leer und voll glimmen ständig mit): ☐ nur das Ziel ☐ beide immer
  - Lichtkiesel: Der Unterschied voll ↔ leer ist klein, sein Schein liegt nah am Rand – reicht das? ☐ ja ☐ deutlicher
- **Aufnahme:** `A17-welle.mp4`, `A17-kugel.mp4`, `A17-reduziert.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A18 Halten bewegt sich ans Ende – KRITISCH, manuelle Prüfung durch den Eigentümer (seit 2026-12-09)

Eigentümer 2026-12-09: „Was ist, wenn gehalten wird, dass [die Glut] erst in die eine Richtung sich verschiebt und dann in die
andere Richtung, in die es dann auch weiter geht. Dort muss aber klar erkenntlich sein, dass es sich dann bewegt.“ Warnung zum
Ausholen: „Wenn es weiter in die ehemalige Richtung ausholt, wirkt es wie die vorhergehende Atembewegung.“

- **So:** Box-Atmung mit 4 s und mit 20 s Halten, 4-7-8 und Viloma I, je mit Glut-Welle, Glutkugel und Lichtkiesel; im
  Prüfstand „Bewegung am Haltende“ nacheinander nur Lehnen (Vorgabe), Ausholen + Lehnen, aus; einmal mit „Animationen entfernen“.
- **Soll:** Die ersten 70 % des Haltens steht die Figur still. Danach neigt sie sich kaum merklich, aber erkennbar in die Richtung,
  in die es gleich weitergeht (je Figur etwa 3–4 dp am Rand: Glut-Welle 3 % des Hubs ≈ 4 dp, Glutkugel 6 % ≈ 3,3 dp, Kiesel 15 % ≈ 2,7 dp und dazu in der Breite; seit der Prüfung 2026-12-09 statt 3 % für alle), und geht ohne Halt und ohne Ruck in die nächste
  Phase über. Beim Ausholen sammelt sich vorher nur das Licht (der Schein zieht sich an den Rand, der Rand wird eine Spur heller);
  die Figur bewegt sich dabei nicht zurück in die Richtung des vorigen Atemzugs. Animationen entfernt: Die Lage steht.
- **Fragen:** Erkennst du, dass es gleich weitergeht? ☐ ja ☐ zu schwach ☐ zu stark · **Ausholen: liest es sich als
  Fortsetzung des vorigen Atemzugs?** ☐ nein ☐ ja (dann nicht nehmen) · Kugel und Kiesel deutlich genug? ☐ ja ☐ größer
- **Aufnahme:** `A18-box4.mp4`, `A18-box20.mp4`, `A18-478.mp4`, `A18-viloma.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A19 Einführung „Erst zeigen“ (seit 2026-12-09)

Eigentümer 2026-12-09: „Seufzer-Atem ist machbar, besonders wenn man es einmal gemacht hat. Evtl. Tutorial an so einer schweren
Atem-Session-Visualisierung durchführen?“

- **So:** Logbuch leer (oder Übung noch nie geübt): Doppel-Seufzer aus dem Raum beginnen; Wim Hof von der Tafel (erst die
  Sicherheitsfrage); auf der Tafel der Seufzer-Atmung „Erst zeigen ›“; einmal mit Stimme an, einmal mit Dauerton, einmal mit
  TalkBack, einmal mit „Animationen entfernen“; dabei „Überspringen“, ✕, Zurück, „Noch einmal zeigen“, „Mitatmen“.
- **Soll:** Vor dem ersten Mal kommt ein Atemzug zum Zuschauen, nach einem Eintrag im Logbuch nicht mehr (die Tafel zeigt ihn
  weiter). Die Figur atmet wie in der Sitzung, je Teilschritt steht eine kurze Zeile; am Ende „jetzt du“, „Mitatmen“ beginnt mit
  dem Countdown, ohne noch einmal zu fragen; ✕ und Zurück beginnen nichts. Mit Stimme spricht sie die Zeilen, sonst klingt der Ton.
- **Fragen:** Verstehst du den Seufzer danach? ☐ ja ☐ nein · Tempo ☐ passt ☐ zu langsam ☐ zu schnell · Zeilen ☐ passen ☐ Befund: …
- **Aufnahme:** `A19-seufzer.mp4`, `A19-wimhof.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

## 2. Varianten zum Ankreuzen

Im Prüfstand (nur Vorschau-App) umschalten; die Übung pausiert, die kleine Vorschau atmet mit der Wahl, „Weiter“ zeigt sie an
der Übung. Je Frage genau ein Kreuz; „Vorgabe“ ist, was ohne Wahl fest wird. Seit 2026-12-05 (Eigentümer: „nicht erklärend und
total überladen“) zeigt der Prüfstand nur die Regler der gewählten Figur, mit Namen in Laiensprache (in Klammern hinter der
Frage); V2, V3 und V12 sind entschieden und nicht mehr wählbar.

| # | Frage | Varianten | Vorgabe | Worauf achten |
|---|---|---|---|---|
| V1 | Hub (wie weit sich die Glut-Welle bzw. der Lichtkiesel hebt; für die Glutkugel gilt V9; „Wie weit sie steigt“, beim Kiesel „Wie stark er sich verändert“: wenig, mittel, viel) | ☐ klein (46 %, etwa 93 dp) ☐ mittel (55 %, etwa 112 dp) ☐ groß (62 %, etwa 126 dp) | mittel | Ist der Atem auf einen Blick lesbar? Jede Viloma-Stufe hebt mindestens 15 % der Bühne. Beim Bogen 2.12: 85/118/150 dp. |
| V2 | Gestalt des Haltens | **entschieden 2026-12-05: Glimmen** (Farbe samt `HoldShape` und `AtemColors.FigureHold` gelöscht) | Glimmen | – |
| V3 | Seufzer: erstes Einatmen bis | **entschieden: 0,65** (Entscheidung 2026-12-02 (6); 0,8 samt `SIGH_BEFORE` gelöscht) | 0,65 | – |
| V4 | Wechsel ankündigen (Rand hellt sich in der letzten Sekunde auf; „Licht kündigt den Wechsel an“) | ☐ an ☐ aus | an | Hilft es oder zappelt es? Besonders bei Box mit vier Wechseln je Atemzug. |
| V5 | Dunkel: Halten beginnt mit (unter „Technik“) | ☐ Impuls ☐ Impuls und Ton | Impuls | A10. Der Ton kommt nur, wo sonst keiner klänge (Dauerton); bei „Töne“ klingt am Halten ohnehin ein Wechselton. |
| V6 | Dunkel: 1 s vor dem Wechsel (unter „Technik“) | ☐ aus ☐ Impuls ☐ Impuls und Ton (leise Quinte) | Impuls | A10 mit geschlossenen Augen. Ist der kurze Impuls zu leicht, wäre „Impuls und Ton“ die Alternative. |
| V7 | Dunkel: ankündigen vor dem Ende von (unter „Technik“) | ☐ Halten ☐ jeder Phase | Halten | „jeder Phase“ kündigt auch Ein- und Ausatmen an; mitten in einer Welle kommt trotzdem nie ein Impuls. |
| V8 | Glut-Welle („Bogen von 2.12“ unter „Weitere Vergleiche“) | ☐ neu (tragend) ☐ wie 2.12 | neu | A12. „Bogen 2.12“ zeigt Form und Bewegung von 64b0df39, ohne gestrichelte Linie und Lichtpunkt (die gibt es nirgends mehr). Die Scheibe ist seit 2026-12-05 die Figur „Glutkugel“. |
| V9 | Glutkugel: Kern (leer, Anteil von voll; „Wie klein sie leer wird“) | ☐ klein (0,3) ☐ mittel (0,42, wie 2.x) ☐ groß (0,55) | mittel | A12: Ist das Ende unten spürbar? Klein gibt mehr Hub, der Kern wird aber winzig; groß ist ruhiger, mit weniger Hub. |
| V10 | Glutkugel: Schimmern (etwa 8 s) | ☐ an ☐ aus | an | Lebendig oder unruhig? Bei „Animationen entfernen“ immer aus. |
| V11 | Seufzer: Nachschub („Seufzer: der zweite Atemzug“) | ☐ aus ☐ leicht ☐ deutlich | deutlich | A13. „deutlich“ nimmt auf dem Gipfel 60 % des Rests bis voll vorweg (etwa 9 dp Durchmesser), „leicht“ 30 %; nie über voll (Prüfung 2026-12-04). |
| V12 | Phasenwort | **entschieden 2026-12-05: hell** („gedämpft“ samt `SessionLook.dimWord` gelöscht) | hell | – |
| V13 | Glut-Welle: Krümmung (Radius voll; „Wie rund der Bogen ist“) | ☐ flach wie 2.12 (420 von 390) ☐ mittel (zwei Drittel der Breite) ☐ rund (halbe Breite) | mittel | A12: Bleibt der Kreis lesbar, ohne dass der Bogen zur Kugel wird? „bisher“ kippt leicht in einen Wasserstand. |
| V14 | Glut-Welle: Ruhelage (Scheitel leer; „Wo die Welle ruht“) | ☐ höher (62 %) ☐ mittel (68 %) ☐ tiefer (74 %) | mittel | A12: Das Ausblenden beginnt immer 10 % darunter. Hoch lässt mehr Glutmasse sehen, tief mehr dunklen Raum über dem Bogen. |
| V15 | Glut-Welle: Nachsetzen beim Landen („Weiches Landen“) | ☐ an ☐ aus | an | A12: höchstens 2 % des Hubs unter die Ruhelage, dann ruhig. |
| V17 | Bewegung am Haltende („Bewegung am Haltende“, unter „Übergänge“, **kritisch**) | ☐ aus ☐ nur Lehnen ☐ Ausholen + Lehnen | nur Lehnen | A18. Ausholen ist nur Licht, keine Bewegung zurück; liest es sich trotzdem als Fortsetzung, nicht nehmen. |
| V16 | Glut-Welle: Vorschein vor dem Wechsel („Schein zieht vorher an“, unter „Weitere Vergleiche“) | ☐ aus ☐ an | aus | Ungetestet (Recherche Regel 9): Der Schein zieht in den letzten 200 ms leicht an. Hilft es neben „Wechsel ankündigen“ (V4)? |

**Ohne Prüfstand, aber vor dem Festlegen zu entscheiden** (offen aus den Paketen 1–4, je ☐ ja ☐ nein; mit Empfehlung als
EF-4 bis EF-12 im [Backlog](../BACKLOG.md#fragen-an-den-eigentümer)):

| # | Frage | Gebaut ist |
|---|---|---|
| F1 | Darf eine 2.11-Installation ohne jede gespeicherte Einstellung als neu gelten (Anzeigen aus)? | ja, bewusst hingenommen |
| F2 | Soll das Wählen einer Stimme auf „Stimmen“ sie gleich einschalten (auch außerhalb der Übung)? | nein; aus der Übung heraus ist eine geladene Stimme nur gewählt |
| F3 | Soll der erste Wort-Schalter nur die Welle schalten statt die ganze Vibration? | **überholt 2026-12-05:** Im Blatt „Führen mit“ schaltet „Vibration“ die Vibration, ihre Art (Welle · Impuls) steht darunter |
| F4 | Soll „Ton“ in der Stille nur den Gong stumm machen (die Sätze sprechen weiter)? | nein, Gong und Sätze |
| F5 | Sollen auch sehr kurze Phasen (unter 2 s, etwa „noch ein“ und Feueratmung) im Dunkeln vorangekündigt werden? | nein |
| F6 | Soll „Von vorne“ in der Pause erst fragen wie „Beenden“ (es schreibt ab 1 min das Begonnene ins Logbuch, der Fortschritt ist weg; 5.12)? | nein, ein Tipp (wie 2.11) |
| F7 | Pause per Tipp auf die Figur: die ganze Bühne (wie gebaut), nur die gezeichnete Figur, oder beim Hinschauen gar nicht (Pause nur über den Knopf)? | ganze Bühne |
| F8 | Im Countdown bricht ✕ der Mini-Leiste und „Beenden“ der Benachrichtigung ohne Frage ab (5.11). So lassen? Sonst öffnen beide nur das Vollbild, dort steht „Abbrechen“. | ohne Frage |
| F9 | Soll ein sichtbarer Satz sagen, dass ein Tipp auf die Figur pausiert (bzw. dunkel ein Tipp irgendwo)? Die Gestenzeilen sind seit Paket 3 weg; die Namen mit Geste hört nur, wer keine Bedienhilfe hat. | nein, nur der Hinweis zum Ein- und Ausblenden |
| F10 | Soll nur TalkBack, Schalterzugriff und Voice Access als Bedienhilfe zählen statt jeder Bedienungshilfe-Dienst (0.8)? | **erledigt 2026-12-03** (UX-Paket 3, Befund 4): Es zählen nur Werkzeuge der Bedienhilfe (Screenreader, Braille, Schalter- und Sprachsteuerung); am Gerät prüft das Abnahme 3.0 11.20 |

## 3. Nach der Wahl (eigene Scheibe, erst nach deiner Rückmeldung)

1. Die angekreuzten Varianten werden die Vorgabe; `SessionLook` und `DarkGuide` werden zu festen Werten, die übrigen
   Varianten verschwinden aus dem Code: `EmberShape` samt `ARC_BEFORE` (Bogen 2.12), `WaveCurve`, `WaveRest`,
   `SessionLook.settle` und `SessionLook.anticipate` samt `AtemAlpha.ArcPre`, die Varianten von Kern, Schimmern und Nachschub in
   `SessionLook`, `BreathHub`, `EndingCue` samt Zweigen in `BreathForm.kt`, `AudioIntent.kt`, `EngineAudioAdapter.kt`,
   `EngineRuntime.kt` (`HoldShape`, `SIGH_BEFORE`, `dimWord` und `AtemColors.FigureHold` sind seit 2026-12-05 schon weg).
2. Der Prüfstand wird gelöscht: `app/src/debug/java/…/SessionBench.kt`, das leere Gegenstück in `app/src/release`, die
   `bench_*`-Texte in `app/src/debug/res`, die Verdrahtung in `AtemraumApp.kt` und `AppContainer.kt`, `FlowBench` im Kopf des
   Vollbilds, die Szenen `v3_pruefstand*`, die Einträge für `LocalSessionLook` in `.editorconfig`, sofern nicht mehr gebraucht.
3. Tests auf die Wahl: Tabelle „dunkel“ in `SessionEngineTest`, Szenen `v3_werk_*` (Referenzbilder neu, falls sich das Bild
   ändert).
4. Doku im selben Push: STYLEGUIDE §5.3 (PROZ-02), v3-ablauf.md, designsystem-v3.md, sinne.md §12, eine Zeile in DECISIONS
   mit der Wahl und dem Datum; in dieser Datei das Ergebnis eintragen.
5. `scripts/check.sh` grün, abschließende Debug-APK; ohne Versionsänderung und ohne Push.

## 4. Ergebnis

| Punkt | Ergebnis | Datum |
|---|---|---|
| A1–A17 | | |
| Varianten V1–V12 gewählt | | |
| F1–F9 entschieden (F10 erledigt 2026-12-03) | | |
| Scheibe „nach der Wahl“ gebaut (Commit) | | |
