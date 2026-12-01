# Auftrag: Die verbundene Richtung „Atemraum“ für Atemkraft 3 (Kürzel RN)

Atemkraft ist eine Android-App zum Atmen (deutsch, offline, Ein-Personen-Projekt). Vier Richtungen wurden vom leeren
Blatt entworfen; der Eigentümer hat entschieden, drei davon zu **einer** Richtung zu verbinden. Du zeichnest Teile dieser
verbundenen Richtung als Konzept, damit der Eigentümer „die Richtung sieht“.

N = /tmp/claude-1000/-home-hanshans-Entwicklung-atemkraft/b7d40fb1-a420-40c0-802c-e94da30e8dcc/scratchpad/richtungen/RN
Quellen (lesen, nicht ändern): `N/quelle/RA-*.dc.html` (Richtung A), `N/quelle/RD-*.dc.html` (D), `N/quelle/RC-*.dc.html` (C).
Repo nur lesen: /home/hanshans/Entwicklung/atemkraft (Inhalte: `app/src/main/java/app/atemkraft/data/BuiltInExercises.kt`,
`TechniqueContent.kt`, `Situations.kt`, `res/values/strings.xml`; Vision: `.claude/worktrees/gestaltung/docs/konzept/vision.md`).

## Die Entscheidung (verbindlich)

| Ebene | aus | Inhalt |
|---|---|---|
| **Ablauf und Inhalt vorne** | A „Ein Atemraum“ | ein Raum ohne Tabs; „Wie ist dir gerade?“ (angespannt, erschöpft, zerstreut, noch nicht da); ein Tipp auf die Form, und du atmest; „Unter der Form“ (ziehen oder tippen) öffnet Verstehen; „Mehr“ öffnet eine Schicht mit Meins, Wissen, Alle Übungen, Einstellungen; Atmen → Stille → Nachspüren → zurück in den Raum |
| **Look und Gefühl** | D „Augen zu“ | Nacht #0C0A0E, Schwarz #050406 beim Atmen, Flächen #17141B/#211D26, Linie #3A3442, Text #F2ECE4, leise #958C83 (≥ 6:1), **Glut #F5B27A** (eine Akzentfarbe, Text darauf #1A0F08), eigene Warnfarbe #FF6B8B (nie Glut, immer mit Zeichen und Wort; früher Vorsicht #FF9F80, entschieden 2026-12-01); Studienlage: gut belegt #8EDBAE, in Studien geprüft #9DC7F5, kaum untersucht #D8CBB4; **Lehre #D9B8F2** mit eigenem Zeichen. Schrift **Atkinson Hyperlegible** (30/20/17, Text nie unter 15 px). Bänder über die volle Breite statt Karten. Angebote aus D, alle abschaltbar: Vibration als Atemwelle, Ton, Stimme, „lang drücken = Wo bin ich?“, Befinden per Körperzone (Kopf, Brust, Bauch). |
| **Tiefe auf Wunsch** | C „Atem-Atlas“ | „Unter der Form“ öffnet die **Tafel** einer Übung: Mechanik (Kurve im echten Takt, Sekunden an der Achse), Studienlage (Stufe + Quelle), Lehre (getrennt, Lehre-Farbe und Zeichen), „Siehe auch“. **Körperfigur** mit drei Zonen (Nase & Hals, Brust & Zwerchfell, Bauch) und zwei Schichten: **Anatomie** (was dort mechanisch passiert, Wirkung nur als Studienlage) und **Energetik** (Yoga-Lehre: *prāṇa* und *vāyus*, die Nadis *iḍā*, *piṅgalā*, *suṣumṇā* zu Nadi Shodhana, die *bandhas* zu Halten und Ujjayi; Chakren nur als Begriff im Lernen). Register von C (Körper, Atemform, Anlass, A–Z) als Wege in „Wissen“/„Alle Übungen“. **Im Look von D, kein Papier.** |

Regeln: Vorne so leicht wie A; der Atlas liegt höchstens zwei Schritte tief und nie im Weg. Während des Atmens keine
Tiefe, kein Lesen. Körperkarte: „setzt hier an“, nie „wirkt hier“. Energetik immer als Lehre gekennzeichnet („Lehre ·
nicht untersucht“), nie in Studienfarbe. Aus B (Tagesbogen) nur: der Vorschlag beim Öffnen richtet sich nach der
Tageszeit, erklärt („Am Abend schlagen wir Ruhiges vor“) und ohne Soll.

**Atemfigur als Einstellung (Wunsch des Eigentümers):** drei Varianten, alle im selben Look (Glut auf Nacht), überall
gleich verwendet, aber **nur** wo geatmet wird oder ein Atemzug startet (Raum, Atmen, Stille, Vorschau auf der Tafel,
Einstellung; Regel in RN-NOTIZEN.md „Wo die Figur vorkommt“). Listen zeigen stattdessen eine kleine Rhythmuskurve, Meins
schlichte Punkte, leere Seiten nur Text.
1. **Glut-Welle** (Standard, entschieden 2026-12-01; aus D, neu als Kreisbogen): der Atemkreis der App von heute, ganz nah: nur der obere Bogen einer
   großen Glut-Scheibe über die volle Breite; hebt sich mit dem Ein bis zur gestrichelten Linie („ganz voll“), steht beim
   Halten, sinkt beim Aus; Stille: liegt tief, fast flach.
2. **Lichtkiesel** (aus A): drei Kiesel aus Licht; Ein: höher, runder; Aus: breiter, flacher; Halten: steht;
   Stille: legt sich auf eine Linie. Kein Zeiger.
3. **Kurve mit Stift** (aus C): die Kurve des Musters, ein Lichtpunkt zeichnet mit; Stille: Linie wird flach.
Bei „Bewegung reduzieren“ steht die Figur, die Phase steht als Wort. Eigene Einstellung „Beim Atmen dunkel“ (aus D), **ab Werk aus**:
an, wird der Bildschirm nach 5 s schwarz, nur Welle/Ton/Stimme führen; „Beenden“ bleibt immer erreichbar.

## Bleibt fest
Offline, kein Konto, keine Cloud, kein Tracking. Keine Ziele, Scores, Serien, Bewertung. Keine Heil-, Therapie- oder
Wirkversprechen; Texte gegen `/home/hanshans/Entwicklung/atemkraft/config/health-claims.txt` prüfen. Barrierefrei:
Tippflächen ≥ 48 px, Kontrast ≥ 4,5:1, alles mit echten button/a und aria-label bei Icons; jede Geste hat auch einen
Knopf. Deutsch, „du“, Laiensprache, ruhig, „…“ statt „...“, Sanskrit *kursiv* mit Diakritika. Echte Übungsnamen und Werte
aus dem Repo (z. B. Resonanz-Atmung 4 s ein, 6 s aus, Box-Atmung 4-4-4-4, 4-7-8, Nadi Shodhana, Ujjayi, Summende Biene,
Seufzer-Atmung).

## Format jeder Datei (Canvas-Typ „Design“)
Wie die Quellen: Kopf `<script src="./support.js"></script>`, alles in `<x-dc>…</x-dc>`, Stil in `<helmet><style>`
(Grundregeln für button/a nur mit `:where(…)`, Spezifität 0), Skriptblock `class Component extends DCLogic`,
`$preview` = Größe (`{"$preview":{"width":390,"height":844}}` für Bildschirme). Keine externen Bilder, keine Emoji, Icons
als inline-SVG (aria-hidden) oder Text. Schrift nur Google Fonts per `<link>` im helmet, mit Fallback. Jede Datei ist
**eigenständig**: Den gemeinsamen Stil `N/project/RN-stil.css` (vom ersten Agenten angelegt) kopierst du wörtlich als
ersten `<style>`-Block in den helmet jeder Datei; eigene Ergänzungen danach. Prototyp-Links zwischen Bildschirmen als
`<a href="RN-….dc.html">`.

Dateinamen (alle in `N/project/`):
- `RN-Idee.dc.html` (1400×900) · `RN-Atemfigur.dc.html` (1400×900)
- `RN-1-Raum` · `RN-2-Wie-ist-dir` · `RN-3-Tafel` · `RN-4-Atmen` · `RN-5-Stille` · `RN-6-Meins` · `RN-7-Wissen`
- `RN-8-Koerper` · `RN-9-Anatomie` · `RN-10-Energetik` · `RN-11-Einstellungen` (alle 390×844, `.dc.html`)

## Prüfen
Jede Datei rendern: `/tmp/claude-1000/-home-hanshans-Entwicklung-atemkraft/b7d40fb1-a420-40c0-802c-e94da30e8dcc/scratchpad/render/tools/render.sh <datei> <out.png>`
(PNG nach `N/png/`), dann das PNG ansehen (Read) und korrigieren: kein Wortbruch, nichts abgeschnitten, Kontrast,
Tippflächen, Text nicht zu klein. Figuren und Zeichnungen besonders prüfen: Proportionen nach Kopfmaß, wenig Detail,
erkennbar. Höchstens drei Runden je Datei. Nichts veröffentlichen, kein Artifact-Aufruf, Repo nicht ändern.

## Bericht (kurz)
Welche Dateien, was jede zeigt, offene Fragen und Risiken (höchstens zehn Zeilen).
