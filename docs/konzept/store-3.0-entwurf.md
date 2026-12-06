# Store und README für 3.0 – release-fertig

**Release-fertig, noch nicht veröffentlicht.** Angenommen vom Eigentümer am 2026-12-06 (E17 des Plans 3.0, EF-46, EF-54:
„Dann mache die offenen Sachen fertig und füge sie hinzu.“), mit den Korrekturen des Plans: Heilmittelwerbegesetz (kein
„sicher“, keine Krankheit, kein Wirkversprechen), „nie im oder am Wasser“, ehrlich gegen den Stand der App (vier
Atemfiguren, „Über Atemkraft“ direkt in „Mehr“, „Zuletzt“ und „Tut mir gut“ unter der Form, die App nicht in Studien
untersucht) und deutsche Namen vorn (E6). Übernommen wird erst im Release-Commit „v3.0.0: …“ (PROZ-05): Abschnitt 1–3
nach `fastlane/metadata/android/de-DE/`, Abschnitt 4 als `changelogs/<versionCode>.txt`, Abschnitt 6 in die README; dann
prüft sie `ContentRulesTest` (`health-claims`, `store-lengths`, `typography`) wie jeden öffentlichen Text. Diese Datei liest
der Test nicht – die Prüfung von Hand steht in Abschnitt 7. Die Release-Notes 3.0 stehen als Entwurf in
[release-notes-3.0-entwurf.md](release-notes-3.0-entwurf.md), die Angaben im Formular „Datensicherheit“ in
[store/data-safety.md](../store/data-safety.md).

Regeln: [SECURITY.md](../SECURITY.md) SEC-LEGAL-01 (kein Heil-, Therapie- oder Präventionsversprechen, Wortliste
`config/health-claims.txt`), SEC-LEGAL-02 (Disclaimer wörtlich), STYLEGUIDE Leitplanke 7 (evidenz-ehrlich, Laiensprache,
„du“) und 8 (die App zählt, sie bewertet nicht), DECISIONS 2026-12-05 E11 (Krankheit nie in Store oder Kurzbeschreibung);
Grenzen von Google Play: Titel 30, Kurzbeschreibung 80, Beschreibung 4000, Changelog 500 Zeichen
([STORE.md](../STORE.md#texte)). Zahlen wie in den Daten (`BuiltInExercises`, `Situations`). Wortwahl: „Stille“ statt
„Meditation“ wie in der App (E-8, EF-54).

## 1. Titel (höchstens 30 Zeichen)

```text
Atemkraft – Atemübungen
```

23 Zeichen, wie bisher: „Atemübungen“ ist das Wort, nach dem gesucht wird; ein neuer Titel kostet die Auffindbarkeit. Verworfen:
„Atemkraft – Atmen und Stille“ (28).

## 2. Kurzbeschreibung (höchstens 80 Zeichen)

```text
Ein Tipp, und du atmest: Atemübungen und Stille, mit Quellen und offline
```

72 Zeichen. Sie sagt, was 3.0 neu macht (der Raum, ein Tipp), und behält, was Atemkraft unterscheidet (Quellen, offline).
Verworfen: „Atmen, still werden, nachspüren: ruhige Atemübungen mit Quellen, offline“ (72) und die bisherige Fassung
mit Anlässen (75, beschreibt 2.x).

## 3. Beschreibung (höchstens 4000 Zeichen)

Der Text ersetzt `full_description.txt` ganz. Der letzte Absatz ist der Disclaimer aus SEC-LEGAL-02, wörtlich.

```text
Atemkraft ist ein ruhiger Raum zum Atmen. Die App öffnet mit einer Atemform und der Frage „Wie ist dir gerade?“. Ein Tipp auf die Form, und du atmest: Ein Glutbogen steigt beim Einatmen, wird heller und wärmer und sinkt beim Ausatmen zurück in eine ruhig glimmende Lage. Auf Wunsch führen Töne, Vibration und eine Stimme, auch mit geschlossenen Augen.

Was Atemkraft anders macht

- Fühlen statt ablesen: Keine Zahlen auf der Atemform. Sekunden und Fortschritt kannst du einschalten, ab Werk sind sie aus; „Wo bin ich?“ sagt dir jederzeit, wie weit du bist.
- Mit Quellen: Zu jeder angeleiteten Übung gibt es eine Seite mit Anleitung, Hinweisen zur Sicherheit und der Studienlage mit Quellen, in der Regel mit DOI oder PMID. Ein Wort zeigt sie auf einen Blick: „gut belegt“, „in Studien geprüft“ oder „kaum untersucht“. Die App selbst wurde nicht in Studien untersucht.
- Privat: kein Konto, keine Werbung, kein Tracking. Alles bleibt auf deinem Gerät; Netz braucht die App nur, wenn du eine Stimme lädst.
- Kostenlos und quelloffen.

Was drin ist

- Atmen: 17 angeleitete Atemübungen, etwa Resonanz-Atmung, Seufzer-Atmung, Box-Atmung, Lippenbremse und Wechselatmung. Dauer und Zeiten lassen sich je Übung anpassen. Vor intensiven Übungen wie Wim Hof oder Feueratmung und vor langem Halten kommt ein Hinweis zur Sicherheit: nie im oder am Wasser, nie beim Fahren.
- Wie ist dir gerade?: Vier Wörter wie „angespannt“ oder „noch nicht da“ schlagen passende Übungen vor.
- Atmen mündet in Stille: Nach einer Übung gehst du auf Wunsch ohne Neustart in die Stille und spürst danach kurz nach. Ein Wort zum Befinden genügt, überspringen geht immer.
- Stille einrichten: 1–60 min oder offen, Gong zu Beginn und am Ende oder in Abständen, auf Wunsch eine gesprochene Anleitung oder ein Body-Scan, „Zum Einschlafen“ ohne Gong am Ende. Läuft auch bei ausgeschaltetem Bildschirm.
- Beim Atmen dunkel: Auf Wunsch wird der Bildschirm nach wenigen Sekunden schwarz; Ton, Vibration und Stimme führen weiter.
- Alle Übungen: Suche nach Name, Anlass oder Wort, sieben Anlässe wie „Vor dem Einschlafen“ oder „Konzentration & Fokus“, Filter wie „Bis 3 min“ oder „Ohne Halten“.
- Wissen: der Atem-Atlas mit dem Körper beim Atmen, die Yoga-Lehre in Kapiteln und die Begriffe. Vieles führt direkt zu einer passenden Übung.
- Meins: Logbuch mit Wochenübersicht, „Tut mir gut“, das Muster des Tages (jeden Tag ein neues Atemmuster in festen Grenzen, als Abwechslung ohne Wirkversprechen) und deine eigenen Muster. Im Editor formst du die Atemkurve selbst, mit Vorschau, Rückgängig und Zurücksetzen.
- Atemfigur nach Wahl: Glut-Welle, Glutkugel, Lichtkiesel oder Kurve mit Stift.
- Schnellstart: Lange auf das App-Symbol drücken legt die Resonanz-Atmung oder deine zuletzt geübte Übung in den Raum oder öffnet „Stille einrichten“. Dazu eine lokale Erinnerung, ganz ohne Netz.
- Daten sichern: Muster, Logbuch und Einstellungen als eine Datei exportieren und wieder einlesen, auch aus älteren Versionen.

Datenschutz

Atemkraft erhebt keine Daten über dich: kein Konto, kein eigener Server, keine Analyse, keine Werbung, keine Absturzberichte, keine Google Play Services. Logbuch, Muster und Einstellungen bleiben auf deinem Gerät; die App ist vom Android-Cloud-Backup ausgeschlossen. Einzige Netzverbindung: Tippst du bei einer Stimme auf „Laden“, holt die App sie von GitHub (Projekt sherpa-onnx) und prüft sie gegen eine fest hinterlegte Prüfsumme. GitHub sieht dabei u. a. deine IP-Adresse.

Lizenzen

Quellcode unter der MIT-Lizenz. Die App enthält eSpeak NG (GPL-3.0-or-later), daher gilt für sie als Ganzes die GPL-3.0. Stimmen haben eigene Lizenzen, einige nur für nicht kommerzielle Nutzung; sie sind in der App gekennzeichnet. Übersicht unter Mehr › Über Atemkraft › Lizenzen, die vollständige Liste in THIRD_PARTY_LICENSES.md im Quellcode-Repo auf GitHub.

Kein Medizinprodukt; diagnostiziert, behandelt, heilt oder verhindert keine Erkrankung. Für medizinischen Rat wende dich an Fachpersonal.
```

Bewusst nicht im Text: Wirkungen der Übungen (stehen mit Studienlage auf den Seiten der Übungen, nicht als Werbesatz),
„beruhigt“, „hilft bei …“, „sicher“ in jeder Steigerung, Krankheitsnamen (E11), Zeitversprechen, Serien und Ziele
(Leitplanke 8), „Atemlehre“ und „Pranayama“ als eigene Seiten (die Inhalte stehen als Kapitel in der Yoga-Lehre).
„Zu jeder angeleiteten Übung … Hinweise zur Sicherheit“ ist geprüft: Alle 17 angeleiteten Übungen tragen `cautions`
(beide Seufzer seit fd1ba94a); die drei Gewohnheiten zum Nachlesen (SKY, Buteyko, Nasenatmung) sind keine Sitzung.

## 4. Was ist neu (Changelog, höchstens 500 Zeichen)

Für `fastlane/metadata/android/de-DE/changelogs/<versionCode>.txt` (versionCode nach `bump-version.sh 3.0.0`). Ersetzt
den Abschnitt „Changelog (Store)“ in [release-notes/v3.0.0.md](../release-notes/v3.0.0.md).

```text
• Neu gebaut: ein ruhiger Atemraum statt Tabs. Ein Tipp auf die Form, und du atmest.
• Die Atemform wird gefühlt: Ein Glutbogen steigt, leuchtet und sinkt, ohne Zahlen.
• Atmen mündet auf Wunsch in die Stille, danach spürst du kurz nach.
• Zu jeder Übung eine Seite: wie sie geht, worauf du achtest, Studienlage mit Quellen.
• Deutsche Namen vorn, ein Telefonat hält die Übung an.
• Deine Muster, das Logbuch und deine Einstellungen bleiben erhalten.
```

## 5. Benötigte Bilder

Alle Bilder erzeugt `StoreScreenshotTest` (`scripts/build.sh testDebugUnitTest --tests '*StoreScreenshotTest'
-PstoreScreenshots`) aus den v3-Szenen, deutsch und englisch, 1080 × 1920 px mit Nutzensatz oben ([STORE.md](../STORE.md#grafiken)).
Die Sätze stehen im Test (`Caption`). Erzeugt werden sie erst nach der Wahl am Gerät (Frage 1 im Backlog, E1), weil die
Atemfigur auf Bild 1 und 7 davon abhängt; die Sätze im Test ändert derselbe Commit.

| Bild | Szene im Test | Nutzensatz heute | Nutzensatz 3.0 (de / en) |
|---|---|---|---|
| `icon.png` (512 × 512) | Launcher-Icon | – | bleibt (drei Ringe) |
| `featureGraphic.png` (1024 × 500, ohne Alpha) | Atemringe, Name | „Atemübungen und Meditation“ | „Atemübungen und Stille“ / „Breathing exercises and stillness“ (E-8) |
| `phoneScreenshots/1.png` | `V3FlowScene(V3Raum.breathing)` | „Ein Kreis atmet mit dir“ | „Ein Glutbogen atmet mit dir“ / „An ember arc breathes with you“ |
| `phoneScreenshots/2.png` | Blatt „Wie ist dir gerade?“ im Raum (RN-2) statt `V3UebungenScene(V3Uebungen.stress)` | „Sag, wie es dir geht – die App schlägt vor“ | bleibt |
| `phoneScreenshots/3.png` | `V3TafelScene(V3Tafel.resonanz)` | „Zu jeder Übung die Studienlage“ | bleibt |
| `phoneScreenshots/4.png` | `V3StilleScene(V3Stille.chosen)` | „Stille Meditation mit Gong“ | „Stille mit Gong, so lange du magst“ / „Stillness with a gong, as long as you like“ |
| `phoneScreenshots/5.png` | `V3EditorScene(V3Editor.editing, plate = true)` | „Eigene Muster an der Kurve formen“ | bleibt |
| `phoneScreenshots/6.png` | `V3WissenScene()` | „Yoga-Lehre und Wissen, offline“ | „Körper, Yoga-Lehre und Begriffe, offline“ / „Body, yoga teachings and terms, offline“ |
| `phoneScreenshots/7.png` (neu, Play erlaubt 8) | Raum ab Werk (RN-1) | – | „Ein Tipp auf die Form, und du atmest“ / „One tap on the form, and you breathe“ |
| `phoneScreenshots/8.png` (neu) | Meins mit Logbuch | – | „Dein Logbuch bleibt auf deinem Gerät“ / „Your log stays on your device“ |
| README `docs/screenshot-atmen.png`, `docs/screenshot-sitzung.png` | Store-Szenen 7 und 1 ohne Nutzensatz | zeigen den Tab „Atmen“ von 2.x | Raum und laufendes Atmen; neue Dateinamen `screenshot-raum.png`, `screenshot-atmen.png` |

Englische Store-Texte (`en-US/`): erster Satz „The app is in German only.“ wie bisher; Titel „Atemkraft – breathing“ bleibt, die
übrigen Texte übersetzt der Release-Commit aus Abschnitt 2–4 (Kurzfassung, kein eigener Inhalt, dieselben Grenzen: kein
„safe“, keine Krankheit, „never in or near water“). Der letzte Absatz ist der Disclaimer der Play-Richtlinie „Health Content
and Services“ wörtlich ([play-pruefung.md](../store/play-pruefung.md)): „Not a medical device; it does not diagnose, treat, cure
or prevent any medical condition. Consult a healthcare professional for medical advice, diagnosis or treatment.“

## 6. README-Abschnitt für 3.0

Ersetzt in `README.md` den Absatz unter dem Titel, die zwei Bilder und „Funktionen“. Installieren, Datenschutz, Mitmachen und
Lizenz bleiben, nur der Satz „Lernen: Atemlehre …“ entfällt mit dem alten Abschnitt.

```markdown
Android-App für Atemübungen und Stille. Atemkraft öffnet mit einem ruhigen Atemraum: einer Atemform und der Frage „Wie ist dir gerade?“. Ein Tipp auf die Form, und du atmest; Töne, Vibration und auf Wunsch eine Stimme führen dich, auch mit geschlossenen Augen. Zu jeder Übung steht auf ihrer Seite, was die Studienlage hergibt, mit Quellen und Hinweisen zur Sicherheit. Die App selbst wurde nicht in Studien untersucht.

Ohne Konto, ohne Werbung, ohne Tracking; offline bis auf das optionale Laden einer Sprachstimme. Atemkraft ist eine Wellness-App und kein Medizinprodukt; sie ersetzt keinen Rat von Ärztin, Arzt oder anderem Fachpersonal. Übe nie im oder am Wasser und nie beim Fahren.

<p>
  <img src="docs/screenshot-raum.png" width="200" alt="Atemraum: die Atemform mit der Frage „Wie ist dir gerade?“ und der Lasche „Unter der Form“">
  <img src="docs/screenshot-atmen.png" width="200" alt="Laufende Übung: ein Glutbogen mit dem Wort „Einatmen“, sonst nichts auf der Form">
</p>

## Funktionen

Beschrieben ist der Stand von `main`; die veröffentlichte Version kann Einzelnes davon noch nicht haben.

- **Atemraum:** Ein Tipp auf die Form beginnt die vorgeschlagene Übung. Unter der Form liegen „Zuletzt“, „Tut mir gut“ und „Lieber nur Stille“, alles Weitere unter „Mehr“: Stille, Meins, Wissen, Alle Übungen, Einstellungen, Über Atemkraft.
- **Atmen:** 17 Übungen mit Anleitung, Studienlage, Hinweisen zur Sicherheit und Quellen auf ihrer Seite; Dauer und Zeiten je Übung anpassbar, langes Halten fragt vorher. Übungsnamen deutsch vorn, das Original in Klammern (etwa „Wechselatmung (*Nadi Shodhana*)“). Die Atemfigur wird gefühlt, nicht abgelesen: Glut-Welle, Glutkugel, Lichtkiesel oder Kurve mit Stift, Zahlen nur auf Wunsch. Auf Wunsch wird der Bildschirm beim Atmen dunkel; ein Telefonat hält die Übung an.
- **Stille:** 1–60 min oder offen, Gong, gesprochene Anleitung oder Body-Scan, „Zum Einschlafen“; nach einer Übung geht es auf Wunsch ohne Neustart in die Stille, danach ein Wort zum Befinden.
- **Alle Übungen:** Suche nach Name, Anlass oder Wort, sieben Anlässe, Filter und Ordnung.
- **Wissen:** Atem-Atlas mit dem Körper beim Atmen, die Yoga-Lehre in Kapiteln (etwa die fünf *vāyus*) und die Begriffe; dazu drei Gewohnheiten zum Nachlesen (Nasenatmung, Buteyko, SKY).
- **Meins:** Logbuch mit Befinden, „Tut mir gut“, Muster des Tages und eigene Muster aus dem Editor (Atemkurve ziehen, Startpunkt, Vorschau, Rückgängig, Zurücksetzen).
- **Sicherung und Erinnerung:** alles als eine Datei sichern und wieder einlesen, auch aus älteren Versionen; eine lokale Erinnerung; Schnellstart über langes Drücken auf das App-Symbol.
```

## 7. Geprüft (2026-12-06)

- **Wortliste:** Abschnitt 1 bis 4 und 6 gegen `config/health-claims.txt` mit derselben Regel wie
  `ContentRulesTest.health-claims` (Muster ohne Groß- und Kleinschreibung, an Wortgrenzen) und den Ausnahmen aus
  `config/health-claims.allow`: kein Treffer außer „behandelt, heilt“ im Disclaimer, den die Ausnahme deckt.
- **Längen:** Titel 23, Kurzbeschreibung 72, Beschreibung 3979, Changelog 450 Zeichen (Unicode-Zeichen ohne
  Leerraum am Ende, wie `store-lengths`).
- **Zeichen:** „…“, Gedankenstrich mit Leerzeichen, Einheit mit geschütztem Leerzeichen („1–60 min“, „3 min“), Sanskrit
  *kursiv* in der README (TEXT-01, -02, -10, -14). Im Store-Text gibt es kein Kursiv; dort steht kein Sanskrit.
- **Inhalt gegen die App:** 17 angeleitete Übungen und drei Gewohnheiten (`BuiltInExercises`, alle 17 mit `cautions`),
  sieben Anlässe (`Situations`), vier Wörter im Raum (`RaumContent`), Filter „Bis 3 min“ und „Ohne Halten“
  (`feature/uebungen`), drei Studienlage-Wörter (`v3_evidence_*`), vier Atemfiguren (`einst_form_*`), „Mehr“ mit
  „Über Atemkraft“ (`raum_more_about`), Sicherheitsfrage auch bei angepasstem langem Halten (E4), Telefonat pausiert (E3),
  Ziffern ab Werk aus (DECISIONS 2026-12-02 und 2026-12-04).
- **Recht (keine Rechtsberatung):** kein „sicher“ in Steigerung, kein „garantiert“, keine Krankheit als Ziel (HWG §§ 1, 3;
  MDR-Zweckbestimmung, E11); Hinweis „kein Medizinprodukt“ wörtlich (Play, Health-Apps-Erklärung); Wasser und Fahren im
  Text (Klage Metzger 2022: die Warnung gehört dorthin, wo geworben wird).

## 8. Beim Release-Commit

- Abschnitt 1–4 nach `fastlane/metadata/android/de-DE/` (und übersetzt nach `en-US/`), Abschnitt 6 in die README;
  `full_description.txt` nennt bis dahin „sechs Anlässe“ und den Kreis von 2.x.
- Bedienhilfen (TalkBack, Schrift bis 2,0, „Animationen entfernen“) nennt der Text bewusst nicht: erst nach R-A11Y am Gerät
  (S-44) als eigene Zeile ergänzen, wenn der Platz reicht (heute 21 Zeichen frei).
- Kontakt im Store: die eigene Adresse für die App (Frage 7 im Backlog, E20), nicht die private.
