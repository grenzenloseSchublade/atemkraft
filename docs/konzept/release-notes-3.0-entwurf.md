# Release-Notes 3.0.0 – Entwurf

**Entwurf, nicht veröffentlicht.** Stand 2026-12-06 nach den Entscheidungen E1–E27 (Eigentümer 2026-12-06). Er ersetzt den
älteren Entwurf in [release-notes/v3.0.0.md](../release-notes/v3.0.0.md) vom 2026-12-02. Im Release-Commit „v3.0.0: …“
(PROZ-05, `scripts/bump-version.sh 3.0.0`) kommt der Abschnitt „Notes“ ohne diesen Kopf in `docs/release-notes/v3.0.0.md`
(jede Zeile muss im Release-Body stehen, `verify-release-body`), „Changelog (Store)“ nach
`fastlane/metadata/android/de-DE/changelogs/<versionCode>.txt`. Bis dahin bleiben beide Dateien im Repo unverändert. Was die
Wahl am Gerät (Frage 1 und 2 im Backlog) noch ändern kann: die Zeile zur Atemfigur und zur Vibration.

## Notes

Neu in Version 3.0.0 – Atemkraft ist neu gebaut. Alles, was du bis Version 2.11.0 angelegt hast, ist noch da: deine Muster mit ihrer vorherigen Fassung, das Logbuch mit Befinden, „Tut mir gut“, deine Anpassungen je Übung, die Stimme, die Erinnerung und deine Einstellungen. Nur die gewählte Sammlung im alten Tab „Eigene“ hat keinen Ort mehr: Meins zeigt alle Abschnitte untereinander. Die Serie „N Tage in Folge“ gibt es nicht mehr: Die App zählt, sie bewertet nicht.

- **Ein Atemraum statt Tabs:** Die App öffnet mit einer Atemform und der Frage „Wie ist dir gerade?“. Ein Tipp auf die Form, und du atmest. Unter der Form liegen „Zuletzt“, „Tut mir gut“ und „Lieber nur Stille“, alles Weitere unter „Mehr“: Stille, Meins, Wissen, Alle Übungen, Einstellungen, Über Atemkraft.
- **Die Atemform wird gefühlt:** Ein Glutbogen steigt beim Einatmen, wird heller und wärmer und sinkt zurück, ohne Zahlen. Sekunden, „Als Nächstes“ und die Linie unter der Form schaltest du bei Bedarf ein; „Wo bin ich?“ sagt dir jederzeit, wie weit du bist. Die Atemfigur ist wählbar: Glut-Welle, Glutkugel, Lichtkiesel oder Kurve mit Stift.
- **Führen ohne Hinsehen:** Ein und aus fühlen sich verschieden an (ein langer Impuls beim Einatmen, zwei kurze beim Ausatmen). Auf Wunsch wird der Bildschirm beim Atmen dunkel; Ton, Vibration und Stimme führen weiter. Ein Telefonat hält die Übung an, weiter geht es mit „Weiter“.
- **Atmen mündet in Stille:** Nach einer Übung kannst du in die Stille gehen, ohne neu zu starten, und danach kurz nachspüren. Ein Wort zum Befinden genügt, überspringen geht immer.
- **Eine Seite zu jeder Übung:** wie die Übung geht, was dabei im Körper passiert, Hinweise zur Sicherheit, die Studienlage mit Quellen und „Anpassen“ für Dauer und Zeiten. Wer das Halten lang stellt, bekommt vorher dieselbe Frage wie bei intensiven Übungen.
- **Deutsche Namen vorn:** etwa „Seufzer-Atmung (Cyclic Sighing)“ oder „Wechselatmung (Nadi Shodhana)“; das Logbuch zeigt die heutigen Namen.
- **Alle Übungen:** Suche nach Name, Anlass oder Wort, sieben Anlässe, Filter und Ordnung; am Ende erklärt eine Legende die Punkte der Studienlage.
- **Wissen mit Atem-Atlas:** der Körper beim Atmen in Bildern, dazu die Yoga-Lehre in Kapiteln und die Begriffe. Vieles führt direkt zu einer passenden Übung.
- **Stille einrichten:** Dauer, Gong, Klang und Stimme auf einer Seite, mit deiner letzten Wahl; auch direkt aus „Mehr“.
- **Meins und Editor:** Logbuch, Muster des Tages und deine Kreationen an einem Ort; ein neues Muster beginnt mit einem Startpunkt, Änderungen lassen sich rückgängig machen.
- **Neuer Look:** Nacht und Glut statt Neon, mit der gut lesbaren Schrift Atkinson Hyperlegible.
- **Ehrlich:** „Über Atemkraft“ sagt, wer die Texte zusammenstellt, Stand Dezember 2026, dass sie niemand fachlich geprüft hat und dass die App selbst nicht in Studien untersucht wurde. Die Hinweise zur Sicherheit nennen Schwindel, Brustschmerz, Herzrasen und Angst als Grund aufzuhören und „nie im Wasser, nie am Steuer“.
- **Weiter wie bisher:** offline, ohne Konto, ohne Tracking; Netz nur, wenn du eine Stimme lädst. Sicherungen aus älteren Versionen lassen sich einlesen.

## Changelog (Store)

Höchstens 500 Zeichen; derselbe Text wie in [store-3.0-entwurf.md](store-3.0-entwurf.md), Abschnitt 4 (450 Zeichen).

```text
• Neu gebaut: ein ruhiger Atemraum statt Tabs. Ein Tipp auf die Form, und du atmest.
• Die Atemform wird gefühlt: Ein Glutbogen steigt, leuchtet und sinkt, ohne Zahlen.
• Atmen mündet auf Wunsch in die Stille, danach spürst du kurz nach.
• Zu jeder Übung eine Seite: wie sie geht, worauf du achtest, Studienlage mit Quellen.
• Deutsche Namen vorn, ein Telefonat hält die Übung an.
• Deine Muster, das Logbuch und deine Einstellungen bleiben erhalten.
```
