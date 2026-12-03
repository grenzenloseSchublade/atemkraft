# Abnahme der Atem-Sitzung am Gerät (nach dem Test am S24)

Stand: 2026-12-03, Branch `build/v3-atemraum` nach den Paketen 1–4 der Sitzungs-Überarbeitung und dem Review danach (lokal, nicht gepusht,
Version unverändert 2.11.0). Grundlage: die Entscheidungen vom 2026-12-02 ([DECISIONS](../DECISIONS.md), Zeilen
2026-12-02 und 2026-12-03), [v3-ablauf.md](../spec/v3-ablauf.md), [sinne.md](../konzept/sinne.md) §11 und §12,
[v3-einstellungen.md](../spec/v3-einstellungen.md). Teil der [Abnahme 3.0](2026-12-02-abnahme-v3.md); Upgrade (A11) und
Schrift/TalkBack (A9) lassen sich dort mit Abschnitt 1 und 3 zusammen erledigen.

**Wozu:** Bewegung, Haptik und Ton lassen sich nur am Gerät beurteilen, nicht an Tafeln und nicht an Standbildern. Diese
Liste fasst zusammen, was du am S24 ansiehst, fühlst und hörst, bevor die Sitzung als fertig gilt. Jeder Punkt bekommt
eine Bildschirmaufnahme, ein Ergebnis (ok / Befund in einem Satz) und das Datum. Abschnitt 2 ist die Liste der Varianten
zum Ankreuzen; erst nach deiner Wahl werden sie fest und der Prüfstand verschwindet (Abschnitt 3).

**Was die Tests schon sichern** (deshalb hier nur noch das, was sie nicht sehen): Die Figur rechnet je Bild aus dem Anker der
Phase (Bewegungstest in `RaumNavigationTest`: 100 ms Abstand, der Füllstand ändert sich; `PhaseAnchorTest`); nichts schneidet
die Figur (Gate FIGUR-FREI in allen laufenden Szenen); die Figur ist in jeder Phase gleich groß (`v3FigurFest`); kein Weg
beendet mit einem Tipp (Verhaltenstest „Beenden mit Netz“, `EinstiegeTest` mit echter Benachrichtigung); ein Tipp zeigt und
verbirgt die Knöpfe (Verhaltenstest „Ruhe-Zyklus“); die Wort-Schalter (Verhaltenstest „Sinne-Schalter“); die Führung im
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
| 0.6 | **Prüfstand:** Im Vollbild einer laufenden Übung oben im Kopf der Knopf „Prüfstand der Atemfigur öffnen“. Jede Wahl wirkt sofort, gilt bis die App beendet wird und wird nie gespeichert. Für A1–A10 die Vorgaben lassen (Abschnitt 2, Spalte „Vorgabe“); die Varianten erst in Abschnitt 2. | ☐ |
| 0.7 | **Übungen:** Cyclic Sighing, Physiological Sigh, Box-Atmung, 4-7-8-Atmung, für A2 auch Wim Hof (alle unter „Alle Übungen“). **Figur** wechseln: Mehr › Einstellungen › Atemfigur (Glut-Welle, Lichtkiesel, Kurve mit Stift). | ☐ |
| 0.8 | **Bedienungshilfen aus (außer für A9):** Einstellungen › Bedienungshilfen › Installierte Apps – jeder Dienst, der dort an ist (Passwortmanager, Automatisierung, Samsung-Dienste), zählt für die App als Bedienhilfe. Dann gibt es keine Ruhe, nie „dunkel“, keinen Tipp auf die Figur, und der Hinweis verblasst nicht: A4, A6 und A10 prüften etwas anderes. Notieren, welche Dienste an waren: … | ☐ |

Die Zahlen in „Soll“ sind nachgerechnet für die Glut-Welle auf 360 dp Breite (S24 hoch), Hub mittel, Seufzer 0,65. Hub der
Bühne: Scheitel 32 → 160 von 220 Einheiten, also etwa 118 dp zwischen leer und voll; die Kurve ist ein Kosinus, das Nachatmen
beginnt doppelt so schnell wie im Mittel und läuft weich aus.

## 1. Checkliste

### A1 Die Figur läuft ohne Sprung

- **So:** Box-Atmung und 4-7-8-Atmung je 2 Atemzüge ansehen, mit allen drei Figuren. Dazu: Pause und Weiter mitten im Einatmen;
  minimieren (Knopf oben links) und die Figur in der Mini-Leiste ansehen; zurück in den Raum und die Figur dort ansehen.
- **Soll:**
  - Kein Ruckeln, kein Stehenbleiben mitten in einer Phase, kein Sprung beim Wechsel. Die Umkehr oben und unten ist weich:
    Nach 1 s von 4 s Einatmen ist die Figur erst bei 15 % (nicht 25 %), am schnellsten in der Mitte.
  - Box (4 s Einatmen): höchstens etwa 46 dp/s; 4-7-8 (8 s Ausatmen): höchstens etwa 23 dp/s.
  - Pause hält die Figur an Ort und Stelle; Weiter läuft von dort weiter.
  - Mini-Leiste und Raum zeigen denselben Rhythmus wie das Vollbild (im Raum der Rhythmus der laufenden Übung).
  - Kurve mit Stift: Das Band zieht gleichmäßig von rechts nach links (Box etwa 13 dp/s), ohne Zahlen.
- **Aufnahme:** `A1-glut.mp4`, `A1-kiesel.mp4`, `A1-kurve.mp4`, `A1-mini.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …
- **Dazu die Frage aus Stufe 0:** Reicht die Glut-Welle als Standard, jetzt wo sie flüssig läuft? ☐ ja ☐ nein, weil …

### A2 Halten ist von „hängt“ zu unterscheiden

- **So:** Box-Atmung (4 s Halten) und 4-7-8-Atmung (7 s Halten), je Figur ein Halten ansehen, ohne auf die Worte zu schauen.
- **Soll:**
  - Glut-Welle: Ein Lichtpunkt wandert in der Haltezeit über den Bogen (etwa 250 dp; Box etwa 63 dp/s, 4-7-8 etwa 36 dp/s).
  - Lichtkiesel: Der Punkt umrundet den mittleren Kiesel. Kurve mit Stift: Das Halten ist ein gestricheltes Plateau, das
    durch den festen Lichtpunkt zieht.
  - In der letzten Sekunde jeder Phase hellt sich der Rand auf (Vorankündigung); nach dem Wechsel klingt das Licht in etwa
    0,25 s aus, statt in einem Bild zu erlöschen.
  - Nach höchstens 1 s ist klar: Die App lebt, es wird gehalten.
  - **Wim Hof, Halten bis zum Atemreiz** (eine Runde, 30 Atemzüge abwarten): Der Lichtpunkt pendelt ruhig hin und her (einmal
    hin und zurück in 12 s), auch nach einer Minute. Kurve mit Stift: In den Atemzügen zieht das Band in jeder Runde; im Halten
    danach liegt ein Plateau auf Höhe der Lunge (leer bzw. voll), kein Band, das steht oder zurückspringt.
- **Aufnahme:** `A2-box.mp4`, `A2-478.mp4`, `A2-wimhof.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A3 „noch ein“ ist sichtbar

- **So:** Physiological Sigh (2 s ein, 1 s „noch ein“, 5 s aus) und Cyclic Sighing (4 s, 1,5 s, 7 s), je 3 Atemzüge, alle drei
  Figuren.
- **Soll:**
  - Das Nachatmen ist ein eigener, schneller Hub, kein Weiterschleichen des ersten Einatmens. Der Rand leuchtet am Anfang
    kurz auf. Ein Halten gibt es nicht (der Inhalt bleibt, Entscheidung 2026-12-02).
  - Physiological Sigh: erstes Einatmen etwa 77 dp (höchstens etwa 60 dp/s), „noch ein“ etwa 41 dp mit etwa 83 dp/s am Anfang –
    also schneller als das erste Einatmen je war.
  - Cyclic Sighing: erstes Einatmen höchstens etwa 30 dp/s, „noch ein“ beginnt mit etwa 55 dp/s.
  - Kurve mit Stift: „noch ein“ ist eine Stufe im Band (etwa 36 dp hoch).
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
  - Sekunden und „Als Nächstes“ stehen nur in der Bedienschicht über den Wort-Schaltern, nie auf der Figur; ab Schrift 1,5
    gar nicht.
  - Die Figur ist in jeder Phase gleich groß; bei Schrift 2,0 kleiner, das Wort nie gebrochen.
- **Aufnahme:** `A6-werk.mp4`, `A6-an.mp4`, `A6-schrift2.mp4`
- **Ergebnis:** ☐ ok ☐ Befund: … · Datum: …

### A7 Die Stimme ist in der Sitzung findbar und einschaltbar

- **So:** Übung starten, Knöpfe zeigen. Die Wort-Schalter über den Kacheln lesen und „Stimme“ antippen. Dann „Ton“ ausschalten.
- **Soll:**
  - Die Schalter zeigen, was wirklich klingt und vibriert: ab Werk „Vibration · Ton · Stimme“ („Welle“ nur, wenn die Welle an
    ist und das Gerät sie kann).
  - Spricht eine Stimme (gewählte Stimme, sonst die des Geräts): „Stimme“ geht an, ab der nächsten Phase spricht sie.
  - Spricht keine: „Auf diesem Gerät spricht noch keine deutsche Stimme.“ und „Stimme laden“. Das führt zu „Stimmen“, die Übung
    läuft unten klein weiter; eine dort geladene Stimme ist gleich gewählt; „Zurück zur Übung“ und die Zurück-Geste öffnen sie
    wieder, und die Stimme ist dann an (der Tipp von vorhin gilt).
  - Der Satz „keine Stimme“ bleibt stehen, solange man ihn liest: Die Knöpfe ruhen nicht nach 5 s.
  - „Ton“ aus nimmt nur die Töne; die Stimme spricht weiter.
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
  - Pause/Weiter, „Wo bin ich?“ und „In die Stille“ sind Knöpfe mit Namen; die Wort-Schalter sagen „Schalter, an/aus“.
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

## 2. Varianten zum Ankreuzen

Im Prüfstand (nur Vorschau-App) umschalten, während eine Übung läuft. Je Frage genau ein Kreuz; „Vorgabe“ ist, was ohne
Wahl fest wird.

| # | Frage | Varianten | Vorgabe | Worauf achten |
|---|---|---|---|---|
| V1 | Hub (wie weit sich die Glut-Welle hebt) | ☐ klein (etwa 85 dp, wie bis 2.12) ☐ mittel (etwa 118 dp) ☐ groß (etwa 150 dp) | mittel | Ist der Atem auf einen Blick lesbar? Wirkt „groß“ oben hart abgeschnitten (blendet erst ab 80 % aus)? |
| V2 | Gestalt des Haltens | ☐ Lichtpunkt ☐ Glimmen ☐ Farbe | Lichtpunkt | A2 in allen drei Figuren. Beim Lichtkiesel: Punkt um den verformten Kiesel. Bei der Kurve färbt „Farbe“ alle Plateaus, nicht nur das laufende. |
| V3 | Seufzer: erstes Einatmen bis (nur das Bild; Ton und Welle bleiben bei 0,65) | ☐ 0,65 ☐ 0,8 (bisher) | 0,65 | A3. Nachgerechnet bei Hub mittel: Mit 0,8 hebt „noch ein“ nur etwa 24 dp und beginnt beim Physiological Sigh mit etwa 47 dp/s – langsamer als das erste Einatmen (bis etwa 74 dp/s). Mit 0,65 sind es 41 dp und 83 dp/s. |
| V4 | Wechsel ankündigen (Rand hellt sich in der letzten Sekunde auf) | ☐ an ☐ aus | an | Hilft es oder zappelt es? Besonders bei Box mit vier Wechseln je Atemzug. |
| V5 | Dunkel: Halten beginnt mit | ☐ Impuls ☐ Impuls und Ton | Impuls | A10. Der Ton kommt nur, wo sonst keiner klänge (Dauerton); bei „Töne“ klingt am Halten ohnehin ein Wechselton. |
| V6 | Dunkel: 1 s vor dem Wechsel | ☐ aus ☐ Impuls ☐ Impuls und Ton (leise Quinte) | Impuls | A10 mit geschlossenen Augen. Ist der kurze Impuls zu leicht, wäre „Impuls und Ton“ die Alternative. |
| V7 | Dunkel: ankündigen vor dem Ende von | ☐ Halten ☐ jeder Phase | Halten | „jeder Phase“ kündigt auch Ein- und Ausatmen an; mitten in einer Welle kommt trotzdem nie ein Impuls. |

**Ohne Prüfstand, aber vor dem Festlegen zu entscheiden** (offen aus den Paketen 1–4, je ☐ ja ☐ nein):

| # | Frage | Gebaut ist |
|---|---|---|
| F1 | Darf eine 2.11-Installation ohne jede gespeicherte Einstellung als neu gelten (Anzeigen aus)? | ja, bewusst hingenommen |
| F2 | Soll das Wählen einer Stimme auf „Stimmen“ sie gleich einschalten (auch außerhalb der Übung)? | nein; aus der Übung heraus ist eine geladene Stimme nur gewählt |
| F3 | Soll der erste Wort-Schalter nur die Welle schalten statt die ganze Vibration? | ganze Vibration, Wort „Vibration“, solange die Welle aus ist |
| F4 | Soll „Ton“ in der Stille nur den Gong stumm machen (die Sätze sprechen weiter)? | nein, Gong und Sätze |
| F5 | Sollen auch sehr kurze Phasen (unter 2 s, etwa „noch ein“ und Feueratmung) im Dunkeln vorangekündigt werden? | nein |
| F6 | Soll „Von vorne“ in der Pause erst fragen wie „Beenden“ (es schreibt ab 1 min das Begonnene ins Logbuch, der Fortschritt ist weg; 5.12)? | nein, ein Tipp (wie 2.11) |
| F7 | Pause per Tipp auf die Figur: die ganze Bühne (wie gebaut), nur die gezeichnete Figur, oder beim Hinschauen gar nicht (Pause nur über den Knopf)? | ganze Bühne |
| F8 | Im Countdown bricht ✕ der Mini-Leiste und „Beenden“ der Benachrichtigung ohne Frage ab (5.11). So lassen? Sonst öffnen beide nur das Vollbild, dort steht „Abbrechen“. | ohne Frage |
| F9 | Soll ein sichtbarer Satz sagen, dass ein Tipp auf die Figur pausiert (bzw. dunkel ein Tipp irgendwo)? Die Gestenzeilen sind seit Paket 3 weg; die Namen mit Geste hört nur, wer keine Bedienhilfe hat. | nein, nur der Hinweis zum Ein- und Ausblenden |
| F10 | Soll nur TalkBack, Schalterzugriff und Voice Access als Bedienhilfe zählen statt jeder Bedienungshilfe-Dienst (0.8)? | jeder Dienst (sichere Richtung: es kostet nur die Ruhe) |

## 3. Nach der Wahl (eigene Scheibe, erst nach deiner Rückmeldung)

1. Die angekreuzten Varianten werden die Vorgabe; `SessionLook` und `DarkGuide` werden zu festen Werten, die übrigen
   Varianten verschwinden aus dem Code: `BreathHub`, `HoldShape`, `SessionLook.SIGH_BEFORE`, `EndingCue` samt Zweigen in
   `BreathForm.kt`, `AudioIntent.kt`, `EngineAudioAdapter.kt`, `EngineRuntime.kt`; `AtemColors.FigureHold` nur, wenn „Farbe“
   nicht gewählt ist.
2. Der Prüfstand wird gelöscht: `app/src/debug/java/…/SessionBench.kt`, das leere Gegenstück in `app/src/release`, die
   `bench_*`-Texte in `app/src/debug/res`, die Verdrahtung in `AtemraumApp.kt` und `AppContainer.kt`, der Test „Prüfstand“ in
   `RaumNavigationTest`, die Einträge für `LocalSessionLook` in `.editorconfig`, sofern nicht mehr gebraucht.
3. Tests auf die Wahl: Tabelle „dunkel“ in `SessionEngineTest`, Szenen `v3_werk_*` (Referenzbilder neu, falls sich das Bild
   ändert).
4. Doku im selben Push: STYLEGUIDE §5.3 (PROZ-02), v3-ablauf.md, designsystem-v3.md, sinne.md §12, eine Zeile in DECISIONS
   mit der Wahl und dem Datum; in dieser Datei das Ergebnis eintragen.
5. `scripts/check.sh` grün, abschließende Debug-APK; ohne Versionsänderung und ohne Push.

## 4. Ergebnis

| Punkt | Ergebnis | Datum |
|---|---|---|
| A1–A11 | | |
| Varianten V1–V7 gewählt | | |
| F1–F10 entschieden | | |
| Scheibe „nach der Wahl“ gebaut (Commit) | | |
