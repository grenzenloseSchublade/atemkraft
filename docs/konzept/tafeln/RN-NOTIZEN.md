# RN – Notizen für die nächsten Agenten (Fundament)
Referenz-Bildschirme: RN-1-Raum, RN-4-Atmen. Jede Datei: Atkinson-`<link>` (ital,wght 0,400;0,700;1,400;1,700), dann RN-stil.css wörtlich als erster `<style>`, eigene Klassen mit Datei-Präfix (z. B. `raum-`, `atm-`) im zweiten.
## Klassen (RN-stil.css)
- Rahmen: `.rn` (Wurzel), `.rn-scr` 390×844 (+`.rn-schwarz` für Atmen/Stille), `.rn-status` (Uhrzeit **21:40**, Abend), `.rn-kopf` 56 px mit `.rn-titel`/h1 und `.rn-ib`.
- Schrift: `.rn-h1` 30 · `.rn-h2` 20 · `.rn-text` 17 · `.rn-klein` 15 (tx2) · `.rn-leise` · `.rn-sk` (Sanskrit kursiv) · `.rn-label` (15, Versalien).
- Bausteine: `.rn-band` (volle Breite, Linie oben; `.rn-band-fl` Fläche; `a.rn-band-a` ganze Zeile 64 px mit Chevron), `.rn-btn` + `.rn-btn-p` (Glut, max. einer je Screen) / `.rn-btn-s`, `.rn-voll` (ganze Breite, 56 px), `.rn-link`, `.rn-ib` (48 px, aria-label).
- Wahl: `.rn-wahlen` > `.rn-wahl` (Wort-Chip 48 px; gewählt `aria-pressed="true"` = Glut, kein Häkchen).
- Studienlage: `<span class="rn-studie rn-gut"><span class="rn-punkte" aria-hidden="true"><i></i><i></i><i></i></span>gut belegt</span>`; `.rn-gep` „in Studien geprüft“ (2 Punkte), `.rn-kaum` „kaum untersucht“ (1).
- Lehre: `<span class="rn-lehre">Lehre · nicht untersucht</span>` (Raute ◇ kommt per CSS); Abschnitt `.rn-lehre-teil` (Linie links). Warnung (eigene Farbe `--rn-warn` #FF6B8B, nie Glut, nie Farbe allein): Marke `<span class="rn-warn">intensiv</span>` (Zeichen ⚠ kommt per CSS, kein eigenes SVG davor), Satz `<p class="rn-warn-zeile">…</p>`, Abschnitt `.rn-warn-teil` (Linie links); `.rn-vorsicht` ist nur noch Alias der Zeile.
- Schicht: `.rn-dimm` (abdunkeln) + `.rn-sheet` (unten, Radius 24) mit `.rn-griff` als erstem Kind (Griff, als `<button aria-label="Schließen">` nutzbar). `.rn-sr` nur für Vorleser.
- Tokens: `--rn-nacht --rn-schwarz --rn-f1 --rn-f2 --rn-linie --rn-tx --rn-tx2 --rn-tx3 --rn-glut --rn-auf-glut --rn-edge (#746B7C, Rand von Bedienelementen: `.rn-btn-s`, `.rn-wahl`; 3,9:1 auf Nacht) --rn-warn (#FF6B8B, 7,3:1 auf Nacht, 6,1:1 auf F2, ΔE 50 zu Glut) --rn-auf-warn --rn-vorsicht (Alias) --rn-gut --rn-gep --rn-kaum --rn-lehre --rn-still`, Größen `--rn-s1..s4`, `--rn-tipp` 48px.
## Atemfigur (immer `aria-hidden`, Größe per CSS width/height, nie verzerren)
- Wahl: Mehr › Einstellungen › Atemfigur: **Glut-Welle** (Standard) · Lichtkiesel · Kurve mit Stift. Eine Wahl, überall dieselbe.
  Die Glut-Welle ist seit 2026-12-01 als Kreisbogen gezeichnet (Klassen `.rn-kreis`/`.rn-a-zug`); `.rn-welle`/`.rn-w-zug` (alte Zeichnung) bleiben nur für Altbestand im Stil.
- `.rn-lebt` am `<svg>` animiert (Glut-Welle und Kiesel 10 s Resonanz, Kurve 16 s Box); Bewegung reduzieren stoppt das automatisch und
  zeigt den Zustand aus dem `transform`-Attribut. Startbild zeigt sonst „aus“: im eigenen Stil `… .rn-a-zug{animation-delay:-2s}`
  für „ein“ (Mitte des Steigens), `-4s` für „halten“ (Kiesel: `.rn-k-zug{animation-delay:-3.6s}`).
- **Glut-Welle** (Standard): der Atemkreis von heute, ganz nah: nur sein oberer Bogen, als großer Glut-Kreis. Echte Kreisgeometrie:
  Kreis `r="100"` im Ursprung, die äußere Gruppe setzt den Mittelpunkt weit unter das Bild, `svg.rn-kreis` schneidet ab. Klarer
  Glut-Rand (wie der Ring heute), weiche Glut darunter, die in Nacht ausläuft; gestrichelter Bogen = „ganz voll“. Nie
  `preserveAspectRatio="none"`; für andere Verhältnisse `preserveAspectRatio="xMidYMin slice"` (schneidet unten ab, verzerrt nicht, die Linie „ganz voll“ bleibt sichtbar).
  - Größen: **Bühne** `viewBox="0 0 390 220"`, äußere Gruppe `translate(195 464) scale(4.2)`, Rand 2.5 – volle Breite in Raum,
    Atmen, Stille; passt auch in die Mini-Leiste (56×32). **Klein** `viewBox="0 0 200 160"` (5:4), äußere Gruppe
    `translate(100 236) scale(2)`, Rand 2 – Tafel-Vorschau, Anpassen-Vorschau, Einstellung (80×64), Zustandsreihen.
  - Zustand = `transform` am `g.rn-a-zug` (skaliert um den Kreismittelpunkt): ein `scale(.9)` · halten `scale(1)` (steht an der
    gestrichelten Linie) · aus `scale(.78)`. Stille: liegt tief, fast flach, Rand #C9BFB4, Glut halb: Zug ersetzen durch
    Bühne `<g class="rn-a-zug rn-still" transform="translate(0 92) scale(1.6)"><circle r="106" fill="url(#rnAh)"/><circle r="100" fill="url(#rnA)" fill-opacity=".5" stroke="#C9BFB4" stroke-width="2.5" vector-effect="non-scaling-stroke"/></g>`
    bzw. Klein dasselbe mit `translate(0 102) scale(1.6)` und Rand 2.
  - Bühne, lebendig (Startbild ohne Bewegung: halten):
<svg class="rn-fig rn-kreis rn-lebt" viewBox="0 0 390 220" aria-hidden="true"><defs><radialGradient id="rnA"><stop offset=".72" stop-color="#F5B27A" stop-opacity="0"/><stop offset=".9" stop-color="#F5B27A" stop-opacity=".14"/><stop offset="1" stop-color="#F5B27A" stop-opacity=".42"/></radialGradient><radialGradient id="rnAh"><stop offset=".93" stop-color="#F5B27A" stop-opacity="0"/><stop offset=".944" stop-color="#F5B27A" stop-opacity=".18"/><stop offset="1" stop-color="#F5B27A" stop-opacity="0"/></radialGradient></defs><g transform="translate(195 464) scale(4.2)"><circle r="100" fill="none" stroke="#F5B27A" stroke-opacity=".35" stroke-width="1.5" stroke-dasharray="4 5" vector-effect="non-scaling-stroke"/><g class="rn-a-zug" transform="scale(1)"><circle r="106" fill="url(#rnAh)"/><circle r="100" fill="url(#rnA)" stroke="#F5B27A" stroke-width="2.5" vector-effect="non-scaling-stroke"/></g></g></svg>
  - Klein, „ein“:
<svg class="rn-fig rn-kreis" viewBox="0 0 200 160" aria-hidden="true"><defs><radialGradient id="rnA"><stop offset=".72" stop-color="#F5B27A" stop-opacity="0"/><stop offset=".9" stop-color="#F5B27A" stop-opacity=".14"/><stop offset="1" stop-color="#F5B27A" stop-opacity=".42"/></radialGradient><radialGradient id="rnAh"><stop offset=".93" stop-color="#F5B27A" stop-opacity="0"/><stop offset=".944" stop-color="#F5B27A" stop-opacity=".18"/><stop offset="1" stop-color="#F5B27A" stop-opacity="0"/></radialGradient></defs><g transform="translate(100 236) scale(2)"><circle r="100" fill="none" stroke="#F5B27A" stroke-opacity=".35" stroke-width="1.5" stroke-dasharray="4 5" vector-effect="non-scaling-stroke"/><g class="rn-a-zug" transform="scale(.9)"><circle r="106" fill="url(#rnAh)"/><circle r="100" fill="url(#rnA)" stroke="#F5B27A" stroke-width="2" vector-effect="non-scaling-stroke"/></g></g></svg>
- **Lichtkiesel** (aus A, wählbar): Zustand = `transform` am `g.rn-k-zug`: ein `scale(.96 1.06)` · halten `scale(1 1)` · aus `scale(1.15 .8)` · Stille `scale(1.3 .28)` + Klasse `rn-still` + Linie `<line x1="-96" y1="17" x2="96" y2="17" stroke="#958C83" stroke-width="1.5" stroke-linecap="round"/>` nach dem Zug.
<svg class="rn-fig rn-lebt" viewBox="0 0 200 160" aria-hidden="true"><defs><radialGradient id="rnKh"><stop offset="0" stop-color="#F5B27A" stop-opacity=".34"/><stop offset=".7" stop-color="#F5B27A" stop-opacity=".1"/><stop offset="1" stop-color="#F5B27A" stop-opacity="0"/></radialGradient><radialGradient id="rnKm" cx=".44" cy=".4" r=".62"><stop offset="0" stop-color="#F5B27A"/><stop offset=".55" stop-color="#C47A52"/><stop offset="1" stop-color="#5A3222"/></radialGradient><radialGradient id="rnKc" cx=".4" cy=".34" r=".7"><stop offset="0" stop-color="#FFEEDD"/><stop offset=".5" stop-color="#F7BC8A"/><stop offset="1" stop-color="#D98A5C"/></radialGradient></defs><g transform="translate(100 80)"><g class="rn-k-zug" transform="scale(1 1)"><path fill="url(#rnKh)" d="M87 0C87 35 52 58 -8 58C-48 58 -80 28 -80 -5C-80 -39 -51 -64 8 -64C52 -64 87 -35 87 0Z"/><path fill="url(#rnKm)" opacity=".75" transform="rotate(-8)" d="M62 3C62 34 36 54 -9 54C-38 54 -61 27 -61 -1C-61 -23 -40 -41 3 -41C36 -41 62 -21 62 3Z"/><path fill="url(#rnKc)" transform="rotate(6)" d="M45 -4C45 13 29 25 0 25C-17 25 -31 10 -31 -6C-31 -23 -18 -36 8 -36C29 -36 45 -21 45 -4Z"/></g></g></svg>
- **Kurve mit Stift** (aus C, wählbar) (hier Box 4-4-4-4; Pfad je Muster neu): statisch hell bis `stroke-dasharray="P 100"` und Punkt bei ein (40,80) P 17.5 · halten (80,40) P 42.5 · aus (120,80) P 67.5; Stille = nur `<g class="rn-still"><path d="M20 100H180" …/>` + Punkt (100,100). Lebendig:
<svg class="rn-fig rn-lebt" viewBox="0 0 200 160" aria-hidden="true"><line x1="12" y1="134" x2="188" y2="134" stroke="#3A3442" stroke-width="1.5"/><path d="M20 120C40 120 40 40 60 40H100C120 40 120 120 140 120H180" fill="none" stroke="#F5B27A" stroke-opacity=".28" stroke-width="3" stroke-linecap="round"/><path class="rn-s-spur" pathLength="100" stroke-dasharray="17.5 100" d="M20 120C40 120 40 40 60 40H100C120 40 120 120 140 120H180" fill="none" stroke="#F5B27A" stroke-width="3" stroke-linecap="round"/><g class="rn-nur-bewegt"><circle cx="0" cy="0" r="12" fill="#F5B27A" opacity=".25"/><circle cx="0" cy="0" r="6" fill="#FFEEDD"/><animateMotion dur="16s" repeatCount="indefinite" calcMode="linear" keyTimes="0;.25;.5;.75;1" keyPoints="0;.3506;.5;.8506;1" path="M20 120C40 120 40 40 60 40H100C120 40 120 120 140 120H180"/></g><g class="rn-nur-ruhig"><circle cx="60" cy="40" r="12" fill="#F5B27A" opacity=".25"/><circle cx="60" cy="40" r="6" fill="#FFEEDD"/></g></svg>
- Bewegung reduzieren: Figur steht (Glut-Welle und Kiesel „halten“, Kurve: Abschnitt der Phase hell, Punkt am Ende), Phasenwort darunter.
## Wo die Figur vorkommt (Regel, Entscheidung 2026-12-01)
- **Nur dort, wo geatmet wird oder ein Atemzug startet:** Raum (die „Form“ vorne), Atmen in allen Zuständen (Countdown, läuft,
  Pause, Halten offen, minimiert/Mini-Leiste, Ton fehlt, Ende/Nachspüren als ruhender Zustand), Stille (einrichten-Vorschau,
  läuft, beendet), Vorschau auf der Tafel einer Übung oder eines Musters (und Anpassen-Vorschau), die Einstellung „Atemfigur“
  selbst, die Tafeln RN-Idee und RN-Atemfigur.
- **Überall sonst keine Atemfigur** und kein Kiesel oder Bogen als Deko, Aufzählungszeichen oder Datenpunkt:
  - Listen von Übungen und Mustern (Alle Übungen, Suche, Anlässe, Tut mir gut, Eigene Muster in Meins, Karte „Muster des Tages“,
    Startpunkte): kleine statische **Rhythmuskurve** des echten Musters (wie die Mini-Kurve in 2.11), `svg.rn-rk` 48×28, Strich
    tx2 #B8AFA6, 1,5 px, runde Enden, kein Glut, keine Füllung, `aria-hidden`. Form aus den echten Werten. Übungen ohne Sitzung
    (Nasenatmung, Buteyko, SKY) bekommen keine Kurve.
  - Meins, Woche und vier Wochen: schlichte Punkte (`.rn-pkt`, 8 px, tx2; zwei Sitzungen = zwei Punkte übereinander in
    `.rn-pkte`), Tag ohne Übung = kurzer Strich `.rn-pkt-0` in Linienfarbe; kein Glanz, keine Kiesel-Form. Die Zahl steht
    für Vorleser im Text (`.rn-sr` oder `aria-label` der Reihe).
  - Chips (z. B. „Tut mir gut“): nur Text, kein Punkt oder Kiesel davor.
  - Leere Zustände, Fehler, Logbuch leer, Erststart, Mehr, Studienlage, Sicherheit usw.: nur Text, höchstens ein schlichtes
    Linien-Icon, wenn es etwas bedeutet.
## Zeichen
- **Tut mir gut ◉** (wie das Zeichen der App, Linien-Icon, nie Kiesel, kein Glanz, kein Verlauf, kein Schein; CSS in RN-stil.css):
  `<svg class="rn-tmg" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8" fill="none" stroke="currentColor" stroke-width="1.75"/><circle cx="12" cy="12" r="3" fill="currentColor"/></svg>`
  - nicht gemerkt: Ring und Punkt tx2 (Standard); Knopf `<button type="button" class="rn-ib" aria-pressed="false" aria-label="Tut mir gut">` + Snippet.
  - gemerkt: derselbe Knopf mit `aria-pressed="true"` färbt das Zeichen Glut; außerhalb eines Knopfs Klasse `rn-tmg rn-tmg-an`.
  - Listenmarke neben dem Namen (14 px, Glut): `class="rn-tmg rn-tmg-mark"`; die Bedeutung steht im `aria-label` der Zeile („…, Tut mir gut“).
  - Raum-Zeile „Tut mir gut · 3 gemerkt“: Zeichen nicht gemerkt (tx2), wie das Uhr-Icon von „Zuletzt“.
## Statt der Figur: Rhythmuskurve und Wochenpunkte
- Rhythmuskurve: `<svg class="rn-rk" viewBox="0 0 48 28" aria-hidden="true"><path d="…"/></svg>` (Strich und Größe kommen aus
  RN-stil.css). Oben = eingeatmet (y 5), unten = ausgeatmet (y 23), Breite = ein Atemzug bzw. eine Runde (x 3 bis 45, auf die
  Breite gestreckt wie die Mini-Kurve der App). **Werte aus dem Repo** (`BuiltInExercises.kt`, haben Vorrang vor allem hier).
  Regel: ohne Halten weich (Kontrollpunkte in der Mitte jeder Phase, waagrechte Tangenten), mit Halten gerade Linien und
  Halten waagrecht; Doppel-Einatmen (Seufzer) erst bis 0,8, dann bis voll (wie `CircleFractions`); Stufen ohne erfundenes
  Plateau. Gleiche Übung = exakt derselbe Pfad auf allen Tafeln (Pfade aus der Tabelle unten kopieren). Grundformen:
  - gleichmäßig (Resonanz-Atmung 4 s ein, 6 s aus, ein Atemzug): `M3 23C11.4 23 11.4 5 19.8 5C32.4 5 32.4 23 45 23`
  - langer Ausatem (Abendwelle 4 s ein, 8 s aus): `M3 23C10 23 10 5 17 5C31 5 31 23 45 23`
  - mit Halten (Box-Atmung 4-4-4-4, Trapez mit Plateaus): `M3 23L13.5 5H24L34.5 23H45`; 4-7-8: `M3 23L11.8 5H27.3L45 23`
  - in Stufen (Viloma I: 2 s ein, 2 s Pause, 2 s ein, 2 s Pause, 2 s ein bis voll, 8 s aus): `M3 23L7.7 17H12.3L17 11H21.7L26.3 5L45 23`
  - kräftig: Wim Hof (Zacken, dann Halten leer und Halten voll) und Kapalabhati (Stöße, dann lockeres Atmen), siehe Tabelle.
- Tabelle Übung → Pfad (Repo-Werte; Zacken und Stöße stilisiert, ihre Breiten gestaucht, die Reihenfolge echt):

| Übung | Repo-Werte | Pfad `d` |
|---|---|---|
| Resonanz-Atmung | 4 ein · 6 aus | `M3 23C11.4 23 11.4 5 19.8 5C32.4 5 32.4 23 45 23` |
| Zwerchfellatmung | 4 ein · 6 aus | wie Resonanz-Atmung |
| Sitali (Kühlatmung) | 4 ein · 6 aus | wie Resonanz-Atmung |
| Ujjayi (Siegesatem) | 4 ein · 6 aus | wie Resonanz-Atmung |
| Nadi Shodhana (Wechselatmung) | 5 ein links · 6 aus rechts · 5 ein rechts · 6 aus links (eine Runde) | `M3 23C7.8 23 7.8 5 12.5 5C18.3 5 18.3 23 24 23C28.8 23 28.8 5 33.5 5C39.3 5 39.3 23 45 23` |
| Dirgha (dreiteilige Atmung) | 3 × 2 ein ohne Pause (Bauch, Flanken, Brust) · 6 aus | `M3 23C13.5 23 13.5 5 24 5C34.5 5 34.5 23 45 23` |
| Cyclic Sighing | 4 ein (bis 0,8) · 1,5 nachatmen · 7 aus | `M3 23C9.7 23 9.7 8.6 16.4 8.6C19 8.6 19 5 21.5 5C33.2 5 33.2 23 45 23` |
| Physiological Sigh | 2 ein (bis 0,8) · 1 nachatmen · 5 aus | `M3 23C8.2 23 8.2 8.6 13.5 8.6C16.1 8.6 16.1 5 18.8 5C31.9 5 31.9 23 45 23` |
| Bhramari (Summen) | 5 ein · 10 aus | `M3 23C10 23 10 5 17 5C31 5 31 23 45 23` |
| Lippenbremse | 2 ein · 4 aus | wie Bhramari |
| Atmen im Gehen | 3 ein · 6 aus (Schritte) | wie Bhramari |
| Abendwelle (eigenes Muster) | 4 ein · 8 aus | wie Bhramari |
| Box-Atmung | 4 ein · 4 halten · 4 aus · 4 halten | `M3 23L13.5 5H24L34.5 23H45` |
| 4-7-8-Atmung | 4 ein · 7 halten · 8 aus | `M3 23L11.8 5H27.3L45 23` |
| Ruhig ausklingen (eigenes Muster) | 4 ein · 2 halten · 6 aus | `M3 23L17 5H24L45 23` |
| Viloma I (Einatmen in Stufen) | 2 ein · 2 Pause · 2 ein · 2 Pause · 2 ein · 8 aus | `M3 23L7.7 17H12.3L17 11H21.7L26.3 5L45 23` |
| Viloma II (Ausatmen in Stufen) | 6 ein · 2 aus · 2 Pause · 2 aus · 2 Pause · 2 aus | `M3 23L18.8 5L24 11H29.2L34.5 17H39.8L45 23` |
| Wim Hof | 30 × (1,5 ein · 1,5 aus, nicht ganz leer) · 2 ganz aus · Halten leer bis zum Atemreiz · 2 ein · 15 halten · 2 aus | `M3 23L5.1 5L7.2 18.5L9.3 5L11.4 18.5L13.5 5L15.6 18.5L17.7 5L20.3 23H31.9L34.5 5H42.4L45 23` |
| Feueratmung (Kapalabhati) | 30 × (0,5 Stoß aus · 0,5 passiv ein) · 45 locker atmen | `M3 9.5L5.5 15.8L8 9.5L10.5 15.8L13 9.5L15.5 15.8L18 9.5L20.5 15.8L23 9.5L25.5 15.8L28 9.5L30.5 15.8L33 9.5C36 9.5 36 17.6 39 17.6C42 17.6 42 13.1 45 13.1` |
| Stille (RN-44) | kein Takt | `M3 18.5H45` (flache Linie) |

  Editor-Startpunkte (RN-28, RN-52) folgen den Vorlagen `FreePatternTemplates` (Viloma-I-Vorlage mit 2 s Halten oben) und
  sind keine Übungen. Ohne Sitzung (Nasenatmung, Buteyko, SKY): keine Kurve.
- Wochenpunkte (eine Spalte je Tag, Tag darüber oder darunter als Wort):
  `<span class="rn-pkte" aria-hidden="true"><i class="rn-pkt"></i><i class="rn-pkt"></i></span>` (zwei Sitzungen) ·
  `<span class="rn-pkt" aria-hidden="true"></span>` (eine) · `<span class="rn-pkt-0" aria-hidden="true"></span>` (keine).
## Festgelegte Texte und Begriffe
- Im Raum heißt sie „die Form“ („Die Form atmet schon. Atme einfach mit.“, „Unter der Form: was hier passiert“); „Atemfigur“ nur als Einstellung: Mehr › Einstellungen › Atemfigur (Glut-Welle · Lichtkiesel · Kurve mit Stift); in der Oberfläche heißt die Standardfigur „Glut-Welle“. „Atemkreis“ meint nur den Kreis der App 2.11.
- Raum: „Guten Abend.“ · „Tippen, um zu beginnen“ · „Resonanz-Atmung · 10 min · danach Stille“ (Repo: 4 s ein, 6 s aus, gut belegt) · „Am Abend schlagen wir Ruhiges vor.“ · „Lieber nur Stille“ · „Wie ist dir gerade?“: angespannt, erschöpft, zerstreut, noch nicht da · „Mehr“.
- Atmen: Phasenwort ein / halten / aus (52 px, `aria-live="polite"`), Hinweis darunter, keine Sekunden. Knöpfe „Pause“ (tippen), „Wo bin ich?“ (lang drücken), „In die Stille“ (nach unten), darunter „Beenden“ als leises Wort – in jedem laufenden Zustand erreichbar, auch in Ruhe-Ansicht und dunkel (→ RN-45b). Führungszeile (Welle · Ton · Stimme) ist kein Link: aus dem Atmen führt kein Weg in die Einstellungen (N3).
- Einstellung „Beim Atmen dunkel“: **ab Werk aus**; an, wird der Bildschirm nach 5 s schwarz, dann führen Welle (Vibration), Ton, Stimme. Tonverlust (Anruf, andere App, Kopfhörer ab) zeigt eine Zeile und vibriert zweimal (RN-43). Körperzonen: Kopf, Brust, Bauch; Körperfigur-Zonen: Nase & Hals, Brust & Zwerchfell, Bauch; „setzt hier an“.
- Links: Mehr → RN-12 (Schicht: Meins RN-6, Wissen RN-7, Alle Übungen RN-13, Einstellungen RN-11); Form → RN-18 (Countdown) → RN-4; Wie-Wörter → RN-2; Unter der Form → RN-15 (Tafel der Form, Resonanz-Atmung); In die Stille → RN-45a (Stille nach dem Atmen, endet von selbst → RN-5); Lieber nur Stille → RN-23 → RN-25 → Beenden → RN-5b; Zuletzt → RN-18; Tut mir gut → RN-44.

## Prototyp-Daten (verbindlich für alle Tafeln)
Ein Datensatz für Logbuch, „Zuletzt“, „Tut mir gut“, Woche und Zähler. Neue oder geänderte Tafeln halten sich daran.
- **Heute:** Dienstag, 1. Dezember 2026, abends. Der Raum steht auf **21:40** (vor der Abend-Sitzung). Die Abend-Sitzung
  „Resonanz-Atmung → Stille“ beginnt 21:41 (10 min Atmen, 5 min Stille, Stille ab etwa 21:51, Ende 21:56); Uhrzeiten
  danach (Meins 21:57, Logbuch 21:58–21:59) zeigen den Stand mit diesem Eintrag. Ein Eintrag nennt seine Startzeit.
- **Logbuch** (neueste zuerst, 33 Einträge):

| Tag | Zeit | Übung | Dauer | Befinden |
|---|---|---|---|---|
| heute (Di 1.12.) | 21:41 | Resonanz-Atmung → Stille | 15 min | vorher angespannt · danach ruhiger |
| heute | 07:20 | Box-Atmung | 2 min | danach wie vorher |
| gestern (Mo 30.11.) | 21:40 | Resonanz-Atmung | 10 min | noch ohne Befinden (Ziel von A9) |
| So 29.11. | 07:15 | Nadi Shodhana | 6 min | danach ruhiger |
| Sa 28.11. | 07:40 | Stille mit Gong | 15 min | gespürt im Bauch |
| Do 26.11. | 18:20 | Box-Atmung | 4 min | danach wie vorher |
| Do 26.11. | 07:05 | Feueratmung (Kapalabhati) | 3 min | vorher erschöpft · danach wacher |
| Mi 25.11. | 21:30 | Abendwelle (eigenes Muster) | 10 min | gespürt in der Brust |
| Di 24.11. | 21:40 | Resonanz-Atmung | 10 min | danach ruhiger (Früher › November) |

  Gruppen in RN-29: Heute 17 min · Gestern 10 min · Letzte 7 Tage 5 Sitzungen · 38 min · Früher: November 11 Sitzungen ·
  96 min, Oktober 14 Sitzungen · 131 min. „Logbuch leeren“ nennt **33** Einträge (RN-29, RN-57).
- **Woche** (RN-6, Mi–Di, heute unterstrichen): Mi 1 · Do 2 · Fr 0 · Sa 1 · So 1 · Mo 1 · Di 2; „An sechs Tagen, zusammen
  65 min.“ (vor der Abend-Sitzung, Uhr 21:40, etwa in RN-26: Di 1, „zusammen 50 min“). Vier Wochen: „vom 18. Nov.“, „vom 11. Nov.“, „vom 4. Nov.“. Keine Serie.
- **Zuletzt** (Raum, Shortcut, Erinnerung, Minimiert): **Box-Atmung**, etwa 2 min (heute 07:20; die Abend-Sitzung läuft
  oder ist noch nicht begonnen). Tafel-Zeile „Zuletzt geübt“: Resonanz-Atmung „gestern, 21:40 · noch ohne Befinden“
  (→ RN-30#ohne), Nadi Shodhana „Sonntag, 07:15 · danach ruhiger“ (→ RN-29).
- **Tut mir gut** (3, in dieser Reihenfolge): **Nadi Shodhana**, **Abendwelle** (eigenes Muster), **Stille · 20 min**
  (Gong alle 10 min · Body-Scan, wie RN-23, RN-24, RN-25; Stimme Thorsten wie RN-11, RN-33, RN-33b).
  Raum „Tut mir gut · 3 gemerkt“ (RN-1, 22, 25, 41, 42); RN-44 und RN-6 zeigen genau diese drei; in Listen (RN-13, RN-14,
  RN-46) tragen nur Nadi Shodhana und Abendwelle das Zeichen; ◉ gedrückt auf RN-3, RN-5b und RN-31 #eigen, nicht auf RN-15,
  RN-49, RN-31 #tages. Cyclic Sighing ist nicht markiert.
- **Eigene Muster** (2): Abendwelle (4 s ein, 8 s aus, ohne Halten, 10 min, auf der Tafel angepasst auf 15 min; Listen,
  Meins und „Tut mir gut“ zeigen 15 min, das Logbuch den Eintrag vom Mi mit 10 min) und
  Ruhig ausklingen (aus dem Muster des Tages, 5 min). A–Z in RN-14: 19 Einträge (17 Übungen, 2 Muster).
- Abweichungen nur auf Zustandsbrettern, die einen anderen Stand zeigen (leer, Fehler, Import einer älteren Datei vom anderen Handy in
  RN-35: 4 Muster, 44 Einträge; 24 neu · 22 vorhanden · 2 übersprungen) und dort benannt.
