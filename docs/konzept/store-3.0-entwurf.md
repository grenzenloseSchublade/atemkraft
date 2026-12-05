# Store und README für 3.0 – Entwurf

**Entwurf – nicht veröffentlicht, nichts davon ist übernommen.** Stand 2026-12-04, Branch `build/v3-atemraum` (lokal, Version
unverändert). Frage Q2 der [Abnahme 3.0](../recherche/2026-12-02-abnahme-v3.md) §9 und Backlog S-67, gesammelt als EF-46 in den
[Fragen an den Eigentümer](../BACKLOG.md#fragen-an-den-eigentümer). Erst nach Zusage wandern die Texte nach
`fastlane/metadata/android/de-DE/` und in die README; dann prüft sie `ContentRulesTest` (`health-claims`, `store-lengths`,
`typography`) wie jeden öffentlichen Text. Diese Datei liest der Test nicht – die Prüfung von Hand steht in Abschnitt 7.

Regeln: [SECURITY.md](../SECURITY.md) SEC-LEGAL-01 (kein Heil-, Therapie- oder Präventionsversprechen, Wortliste
`config/health-claims.txt`), SEC-LEGAL-02 (Disclaimer wörtlich), STYLEGUIDE Leitplanke 7 (evidenz-ehrlich, Laiensprache,
„du“) und 8 (die App zählt, sie bewertet nicht); Grenzen von Google Play: Titel 30, Kurzbeschreibung 80, Beschreibung 4000,
Changelog 500 Zeichen ([STORE.md](../STORE.md#texte)). Zahlen wie in den Daten (`BuiltInExercises`, `Situations`).
Wortwahl nach der Empfehlung zu E-8: „Stille“ statt „Meditation“ wie in der App (die Feature-Grafik sagt heute noch
„Meditation“, siehe Abschnitt 5).

## 1. Titel (höchstens 30 Zeichen)

| Variante | Text | Zeichen |
|---|---|---|
| **A (Empfehlung, wie bisher)** | Atemkraft – Atemübungen | 23 |
| B | Atemkraft – Atmen und Stille | 28 |

A bleibt: „Atemübungen“ ist das Wort, nach dem gesucht wird; ein neuer Titel kostet die Auffindbarkeit, die der alte schon hat.

## 2. Kurzbeschreibung (höchstens 80 Zeichen)

| Variante | Text | Zeichen |
|---|---|---|
| **A (Empfehlung)** | Ein Tipp, und du atmest: Atemübungen und Stille, mit Quellen und offline | 72 |
| B | Atmen, still werden, nachspüren: ruhige Atemübungen mit Quellen, offline | 72 |
| C (bisher) | Zur Ruhe kommen, einschlafen, wach werden: Atemübungen mit Quellen, offline | 75 |

A sagt, was 3.0 neu macht (der Raum, ein Tipp), und behält, was Atemkraft unterscheidet (Quellen, offline). B ist die
ruhigere Fassung. C nennt Anlässe und bleibt möglich, beschreibt aber 2.x.

## 3. Beschreibung (höchstens 4000 Zeichen)

Der Text ersetzt `full_description.txt` ganz. Der letzte Absatz ist der Disclaimer aus SEC-LEGAL-02, wörtlich.

```text
Atemkraft ist ein ruhiger Raum zum Atmen. Die App öffnet mit einer Atemform und der Frage „Wie ist dir gerade?“. Ein Tipp auf die Form, und du atmest: Ein Glutbogen steigt beim Einatmen, wird heller und wärmer und sinkt beim Ausatmen zurück in eine ruhig glimmende Lage. Auf Wunsch führen Töne, Vibration und eine Stimme, auch mit geschlossenen Augen.

Was Atemkraft anders macht

- Fühlen statt ablesen: Keine Zahlen auf der Atemform. Sekunden und Fortschritt kannst du einschalten, ab Werk sind sie aus; „Wo bin ich?“ sagt dir jederzeit, wie weit du bist.
- Mit Quellen: Zu jeder Übung gibt es eine Seite mit Anleitung, Hinweisen zur Sicherheit und der Studienlage mit Quellen, in der Regel mit DOI oder PMID. Ein Wort zeigt sie auf einen Blick: „gut belegt“, „in Studien geprüft“ oder „kaum untersucht“.
- Privat: kein Konto, keine Werbung, kein Tracking. Alles bleibt auf deinem Gerät; Netz braucht die App nur, wenn du eine Stimme lädst.
- Kostenlos und quelloffen.

Was drin ist

- Atmen: 17 angeleitete Atemübungen, etwa Resonanz-Atmung, 4-7-8-Atmung, Box-Atmung, Lippenbremse und Doppel-Seufzer. Dauer und Zeiten lassen sich je Übung anpassen. Vor intensiven Übungen wie Wim Hof oder Feueratmung kommt ein Hinweis zur Sicherheit: nie im oder am Wasser, nie beim Fahren.
- Wie ist dir gerade?: Vier Wörter wie „angespannt“ oder „noch nicht da“ schlagen passende Übungen vor.
- Atmen mündet in Stille: Nach einer Übung gehst du auf Wunsch ohne Neustart in die Stille und spürst danach kurz nach. Ein Wort zum Befinden genügt, überspringen geht immer.
- Stille einrichten: 1–60 min oder offen, Gong zu Beginn und am Ende oder in Abständen, auf Wunsch eine gesprochene Anleitung oder ein Body-Scan, „Zum Einschlafen“ ohne Gong am Ende. Läuft auch bei ausgeschaltetem Bildschirm.
- Beim Atmen dunkel: Auf Wunsch wird der Bildschirm nach wenigen Sekunden schwarz; Ton, Vibration und Stimme führen weiter.
- Alle Übungen: Suche nach Name, Anlass oder Wort, sieben Anlässe wie „Vor dem Einschlafen“ oder „Konzentration & Fokus“, Filter wie „Bis 3 min“ oder „Ohne Halten“.
- Wissen: der Atem-Atlas mit dem Körper beim Atmen, die Yoga-Lehre in Kapiteln und die Begriffe. Vieles führt direkt zu einer passenden Übung. Dazu drei Gewohnheiten zum Nachlesen: Nasenatmung, Buteyko und SKY.
- Meins: Logbuch mit Wochenübersicht, „Tut mir gut“, das Muster des Tages (jeden Tag ein neues Atemmuster in festen Grenzen, als Abwechslung ohne Wirkversprechen) und deine eigenen Muster. Im Editor formst du die Atemkurve selbst, mit Vorschau, Rückgängig und Zurücksetzen.
- Atemfigur nach Wahl: Glut-Welle, Lichtkiesel oder Kurve mit Stift.
- Schnellstart: Lange auf das App-Symbol drücken legt die Resonanz-Atmung oder deine zuletzt geübte Übung in den Raum oder öffnet „Stille einrichten“. Dazu eine lokale Erinnerung, ganz ohne Netz.
- Daten sichern: Muster, Logbuch und Einstellungen als eine Datei exportieren und wieder einlesen, auch aus älteren Versionen.

Datenschutz

Atemkraft erhebt keine Daten über dich: kein Konto, kein eigener Server, keine Analyse, keine Werbung, keine Absturzberichte, keine Google Play Services. Logbuch, Muster und Einstellungen bleiben auf deinem Gerät; die App ist vom Android-Cloud-Backup ausgeschlossen. Einzige Netzverbindung: Tippst du bei einer Stimme auf „Laden“, holt die App sie von GitHub (Projekt sherpa-onnx) und prüft sie gegen eine fest hinterlegte Prüfsumme. GitHub sieht dabei u. a. deine IP-Adresse.

Lizenzen

Quellcode unter der MIT-Lizenz. Die App enthält eSpeak NG (GPL-3.0-or-later), daher gilt für sie als Ganzes die GPL-3.0. Stimmen haben eigene Lizenzen, einige nur für nicht kommerzielle Nutzung; sie sind in der App gekennzeichnet. Übersicht unter Mehr › Einstellungen › Über › Lizenzen, die vollständige Liste in THIRD_PARTY_LICENSES.md im Quellcode-Repo auf GitHub.

Kein Medizinprodukt; diagnostiziert, behandelt, heilt oder verhindert keine Erkrankung. Für medizinischen Rat wende dich an Fachpersonal.
```

Bewusst nicht im Text: Wirkungen der Übungen (stehen mit Studienlage auf den Seiten der Übungen, nicht als Werbesatz), „beruhigt“, „hilft
bei …“, Zeitversprechen, Serien und Ziele (Leitplanke 8), „Atemlehre“ und „Pranayama“ als eigene Seiten (Q1 offen; die Inhalte
stehen als Kapitel in der Yoga-Lehre).

## 4. Was ist neu (Changelog, höchstens 500 Zeichen)

Für `fastlane/metadata/android/de-DE/changelogs/45.txt` (versionCode nach dem Bump). Ersetzt den Abschnitt „Changelog
(Store)“ in [release-notes/v3.0.0.md](../release-notes/v3.0.0.md), der noch vor der Nacht vom 2026-12-04 entstand.

```text
• Neu gebaut: ein ruhiger Atemraum statt Tabs. Ein Tipp auf die Form, und du atmest.
• Die Atemform wird gefühlt: Ein Glutbogen steigt, leuchtet und sinkt, ohne Zahlen.
• Atmen mündet auf Wunsch in die Stille, danach spürst du kurz nach.
• Zu jeder Übung eine Seite: wie sie geht, worauf du achtest, Studienlage mit Quellen.
• Wissen mit Atem-Atlas, Yoga-Lehre in Kapiteln und Begriffen.
• Deine Muster, das Logbuch und deine Einstellungen bleiben erhalten.
```

## 5. Benötigte Bilder

Alle Bilder erzeugt `StoreScreenshotTest` (`scripts/build.sh testDebugUnitTest --tests '*StoreScreenshotTest'
-PstoreScreenshots`) aus den v3-Szenen, deutsch und englisch, 1080 × 1920 px mit Nutzensatz oben ([STORE.md](../STORE.md#grafiken)).
Die Sätze stehen im Test (`Caption`); sie zu ändern ist Code und erst nach Zusage dran.

| Bild | Szene im Test | Nutzensatz heute | Vorschlag 3.0 (de / en) |
|---|---|---|---|
| `icon.png` (512 × 512) | Launcher-Icon | – | bleibt (drei Ringe) |
| `featureGraphic.png` (1024 × 500, ohne Alpha) | Atemringe, Name | „Atemübungen und Meditation“ | „Atemübungen und Stille“ / „Breathing exercises and stillness“ (E-8) |
| `phoneScreenshots/1.png` | `V3FlowScene(V3Raum.breathing)` | „Ein Kreis atmet mit dir“ | „Ein Glutbogen atmet mit dir“ / „An ember arc breathes with you“ – der Kreis ist seit 3.0 der tragende Bogen der Glut-Welle (seit 2026-12-05; die Scheibe der Nacht heißt jetzt Glutkugel) |
| `phoneScreenshots/2.png` | `V3UebungenScene(V3Uebungen.stress)` | „Sag, wie es dir geht – die App schlägt vor“ | bleibt; besser die Szene „Wie ist dir gerade?“ im Raum (RN-2), weil die Frage dort steht |
| `phoneScreenshots/3.png` | `V3TafelScene(V3Tafel.resonanz)` | „Zu jeder Übung die Studienlage“ | bleibt |
| `phoneScreenshots/4.png` | `V3StilleScene(V3Stille.chosen)` | „Stille Meditation mit Gong“ | „Stille mit Gong, so lange du magst“ / „Stillness with a gong, as long as you like“ |
| `phoneScreenshots/5.png` | `V3EditorScene(V3Editor.editing, plate = true)` | „Eigene Muster an der Kurve formen“ | bleibt |
| `phoneScreenshots/6.png` | `V3WissenScene()` | „Yoga-Lehre und Wissen, offline“ | „Körper, Yoga-Lehre und Begriffe, offline“ / „Body, yoga teachings and terms, offline“ |
| `phoneScreenshots/7.png` (neu, Play erlaubt 8) | Raum ab Werk (RN-1) | – | „Ein Tipp auf die Form, und du atmest“ / „One tap on the form, and you breathe“ |
| `phoneScreenshots/8.png` (neu) | Meins mit Logbuch | – | „Dein Logbuch bleibt auf deinem Gerät“ / „Your log stays on your device“ |
| README `docs/screenshot-atmen.png`, `docs/screenshot-sitzung.png` | Store-Szenen 7 und 1 ohne Nutzensatz | zeigen den Tab „Atmen“ von 2.x | Raum und laufendes Atmen; neue Dateinamen `screenshot-raum.png`, `screenshot-atmen.png` |

Englische Store-Texte (`en-US/`): erster Satz „The app is in German only.“ wie bisher; Titel „Atemkraft – breathing“ bleibt, die
übrigen Texte werden nach der Zusage zur deutschen Fassung übersetzt (Kurzfassung, kein eigener Inhalt).

## 6. README-Abschnitt für 3.0

Ersetzt in `README.md` den Absatz unter dem Titel, die zwei Bilder und „Funktionen“. Installieren, Datenschutz, Mitmachen und
Lizenz bleiben, nur der Satz „Lernen: Atemlehre …“ entfällt mit dem alten Abschnitt.

```markdown
Android-App für Atemübungen und Stille. Atemkraft öffnet mit einem ruhigen Atemraum: einer Atemform und der Frage „Wie ist dir gerade?“. Ein Tipp auf die Form, und du atmest; Töne, Vibration und auf Wunsch eine Stimme führen dich, auch mit geschlossenen Augen. Zu jeder Übung steht auf ihrer Tafel, was die Studienlage hergibt, mit Quellen und Hinweisen zur Sicherheit.

Ohne Konto, ohne Werbung, ohne Tracking; offline bis auf das optionale Laden einer Sprachstimme. Atemkraft ist eine Wellness-App und kein Medizinprodukt; sie ersetzt keinen Rat von Ärztin, Arzt oder anderem Fachpersonal.

<p>
  <img src="docs/screenshot-raum.png" width="200" alt="Atemraum: die Atemform mit der Frage „Wie ist dir gerade?“, darunter „Zuletzt“ und „Tut mir gut“">
  <img src="docs/screenshot-atmen.png" width="200" alt="Laufende Übung: ein Glutbogen mit dem Wort „Einatmen“, sonst nichts auf der Form">
</p>

## Funktionen

Beschrieben ist der Stand von `main`; die veröffentlichte Version kann Einzelnes davon noch nicht haben.

- **Atemraum:** Ein Tipp auf die Form beginnt die vorgeschlagene Übung. „Zuletzt“ und „Tut mir gut“ stehen darunter, alles Weitere unter „Mehr“: Meins, Wissen, Alle Übungen, Einstellungen.
- **Atmen:** 17 Übungen mit Anleitung, Studienlage, Hinweisen zur Sicherheit und Quellen auf ihrer Seite („Unter der Form“); Dauer und Zeiten je Übung anpassbar. Die Atemfigur wird gefühlt, nicht abgelesen: Glut-Welle, Lichtkiesel oder Kurve mit Stift, Zahlen nur auf Wunsch. Auf Wunsch wird der Bildschirm beim Atmen dunkel.
- **Stille:** 1–60 min oder offen, Gong, gesprochene Anleitung oder Body-Scan, „Zum Einschlafen“; nach einer Übung geht es auf Wunsch ohne Neustart in die Stille, danach ein Wort zum Befinden.
- **Alle Übungen:** Suche nach Name, Anlass oder Wort, sieben Anlässe, Filter und Ordnung.
- **Wissen:** Atem-Atlas mit dem Körper beim Atmen, die Yoga-Lehre in Kapiteln (etwa die fünf *vāyus*) und die Begriffe; dazu drei Gewohnheiten zum Nachlesen (Nasenatmung, Buteyko, SKY).
- **Meins:** Logbuch mit Befinden, „Tut mir gut“, Muster des Tages und eigene Muster aus dem Editor (Atemkurve ziehen, Startpunkt, Vorschau, Rückgängig, Zurücksetzen).
- **Sicherung und Erinnerung:** alles als eine Datei sichern und wieder einlesen, auch aus älteren Versionen; eine lokale Erinnerung; Schnellstart über langes Drücken auf das App-Symbol.
```

## 7. Geprüft

- **Wortliste:** Alle Texte aus Abschnitt 1 bis 6 gegen `config/health-claims.txt` mit derselben Regel wie
  `ContentRulesTest.health-claims` (Muster ohne Groß- und Kleinschreibung, an Wortgrenzen) und den Ausnahmen aus
  `config/health-claims.allow`: kein Treffer außer „behandelt, heilt“ im Disclaimer, den die Ausnahme deckt (2026-12-04; nach dem Wasser-Satz in
  Abschnitt 3 und den neuen Sicherheitsformen der Wortliste erneut 2026-12-05).
- **Längen:** Titel A 23, Kurzbeschreibung A 72, Beschreibung 3956, Changelog 461 Zeichen (Unicode-Zeichen ohne Leerraum am
  Ende, wie `store-lengths`).
- **Zeichen:** „…“, Gedankenstrich mit Leerzeichen, Einheit mit geschütztem Leerzeichen („1–60 min“, „3 min“), Sanskrit
  *kursiv* in der README (TEXT-01, -02, -10, -14). Im Store-Text gibt es kein Kursiv; dort steht kein Sanskrit.
- **Inhalt gegen die App:** 17 Übungen und drei Gewohnheiten (`BuiltInExercises`), sieben Anlässe (`Situations`), vier Wörter
  im Raum (`RaumContent`), Filter „Bis 3 min“ und „Ohne Halten“ (`feature/uebungen`), drei Studienlage-Wörter
  (`v3_evidence_*`), Atemfiguren und Ziffern ab Werk aus (DECISIONS 2026-12-02 und 2026-12-04).

## 8. Vor der Übernahme offen

- Q2 (EF-46): Entwurf annehmen, Variante für Titel und Kurzbeschreibung wählen.
- E-8 (EF-54): „Stille“ statt „Meditation“ auch in Feature-Grafik und Store; die App sagt schon „Stille“.
- Bedienhilfen (TalkBack, Schrift bis 2,0, „Animationen entfernen“) nennt der Text bewusst nicht: erst nach R-A11Y am Gerät
  (S-44, Abnahme 3.0 §3) als eigene Zeile ergänzen, wenn der Platz reicht.
- Vorschlag E6 (Branch `build/v3-empfehlungen`): „Seite“ statt „Tafel“ und „Doppel-Seufzer“ statt „Physiological Sigh“ in Abschnitt 3, 4 und 6; gilt nur, wenn E6 so entschieden wird.
- [release-notes/v3.0.0.md](../release-notes/v3.0.0.md) abgleichen: Dort steht noch „den Ring“ (seit 2026-12-02 eine feine
  Linie unter der Bühne, ab Werk aus), „ein Register“ (die Liste heißt „Alle Übungen“, Wortliste v3) und nichts zur
  fühlbaren Atemfigur, zu den Zahlen und zur Yoga-Lehre in Kapiteln (Nacht 2026-12-04).
- `fastlane/…/full_description.txt` nennt heute „sechs Anlässe“; die Daten haben sieben.
