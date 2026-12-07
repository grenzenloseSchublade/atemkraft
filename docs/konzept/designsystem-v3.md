# Atemkraft 3 – Designsystem „Atemraum“

Stand: 2026-12-01 · Status: **Entwurf** (Ebene E4 nach [GESTALTUNG.md](../GESTALTUNG.md) §1; „Entschieden“ setzt nur der
Eigentümer, GEST-05). Grundlage: Richtung „Atemraum“ ([DECISIONS 2026-11-30](../DECISIONS.md), [vision.md](vision.md)),
Konzept-Tafeln RN-1…RN-42 mit gemeinsamem Stil `RN-stil.css` und `RN-NOTIZEN.md` (Canvas „Atemkraft 3 – Gestaltung“,
derzeit im Scratchpad, siehe Offen F1), Entscheidungen 2026-12-01: v3.0 = alles von heute + Atlas, zweigleisig, Klicktest
durch den Eigentümer. Ersetzt nach Freigabe STYLEGUIDE §2–§4.6 (Vorschlag in Abschnitt 7); bis dahin gilt der Styleguide. **Seit 2026-12-07 (Zielgerade 3.0, P6, E12) tragen STYLEGUIDE §2–§5 die Werte und Regeln von v3**; dieses Dokument bleibt die Herleitung samt Kontrastzahlen (Tabelle 1.1, `ThemeV3ContrastTest`).

Maße: Die Tafeln zeichnen 390 px breit; 1 px der Tafel = 1 dp, Schriftgrößen = sp.

## 1. Farben

Ein dunkles Schema, **eine** Akzentfarbe (Glut), feste Textstufen statt Alpha. Kontrast nach WCAG 2.x, gerechnet
(sRGB-Luminanz) gegen die drei Gründe (seit 2026-12-05 eine Fläche F1 statt zwei); Text < 24 sp braucht 4,5:1, Bedienelement-Ränder und Zustandsgrafik 3:1.

### 1.1 Tokens

| Token (v3) | Hex | M3-Rolle | Bedeutung | vs Nacht | vs Schwarz | vs F1 |
|---|---|---|---|---|---|---|
| `Night` | #0C0A0E | background, surface | Grund jeder Seite | – | – | – |
| `Black` | #050406 | surfaceContainerLowest | Grund beim Atmen und in der Stille; „Beim Atmen dunkel“ | – | – | – |
| `Surface1` | #2A2530 | surfaceContainer | **die eine Fläche** (seit 2026-12-05, ≥ 1,3:1 gegen den Grund): Schicht, Dialog, Mini-Leiste, Lasche „Unter der Form“, Band mit Fläche, leise Fläche von Wahl und Zweitknopf (auf einer Fläche ist die leise Fläche die Nacht) | 1,32 | – | – |
| `Line` | #3A3442 | outlineVariant | Linie über jedem Band, Trenner; **dekorativ** | 1,64 | 1,70 | 1,24 |
| `Edge` (`--rn-edge`) | #7A7182 | outline | Rand von Eingabefeldern und Schalter aus; Knöpfe und Wahlen tragen seit 2026-12-05 keinen Rand (≥ 3:1 auch auf F1) | 4,23 | 4,40 | 3,21 |
| `Text` | #F2ECE4 | onBackground, onSurface | Text, alle Köpfe | 16,80 | 17,43 | 12,73 |
| `Text2` | #B8AFA6 | onSurfaceVariant | leiser Text, Metazeile, Icons im Kopf | 9,12 | 9,47 | 6,91 |
| `Text3` | #958C83 | – | leisester Text: Label, Statuszeile, Quelle, Griff, Chevron | 5,97 | 6,19 | 4,52 |
| `Ember` (Glut) | #F5B27A | primary | **einzige Akzentfarbe:** Hauptaktion (als Fläche), Rand einer gewählten Wahl (E-11), Atemfigur, Fokusrahmen | 10,82 | 11,23 | 8,20 |
| `OnEmber` | #1A0F08 | onPrimary, onError | Text und Icon auf Glut (10,34) bzw. auf Warnung (6,93; `--rn-auf-warn`) | – | – | – |
| `Caution` (`--rn-warn`, entschieden 2026-12-01) | #FF6B8B | error | Warnung, Fehler (intensive Übungen, Sicherheit, Löschen, Fehlerzeile); **nie Glut**, immer Zeichen (Dreieck mit !) + Wort; ΔE76 zu Glut 50,4, zu Lehre 53,4, zu Studienlage ≥ 60 | 7,25 | 7,53 | 5,50 |
| `EvidenceGood` | #8EDBAE | – | Studienlage „gut belegt“ (3 Punkte) | 12,10 | 12,56 | 9,17 |
| `EvidenceTested` | #9DC7F5 | – | Studienlage „in Studien geprüft“ (2 Punkte) | 11,19 | 11,61 | 8,48 |
| `EvidenceLittle` | #D8CBB4 | – | Studienlage „kaum untersucht“ (1 Punkt) | 12,32 | 12,78 | 9,33 |
| `Lore` | #D9B8F2 | – | Yoga-Lehre und Energetik, **nur mit Raute ◇**, nie Studienfarbe | 11,35 | 11,78 | 8,60 |
| `Still` | #C9BFB4 | – | Atemfigur in der Stille (entsättigt), Linie der flachen Figur | 10,88 | 11,30 | 8,25 |

Weitere gerechnete Paare: Lehre-Schicht im Körper (Lore α 0,13 über Nacht = #27212C): Lore darauf 9,02, Text 13,35 ·
Scrim (Schwarz α 0,66 über Nacht = #070609) · Rand gewählt (`Text3`) gegen ungewählt (`Line`) 3,63 · Schalter an
(`Text2`) gegen Nacht 9,12.

**Figur-Töne** (nur in der Atemfigur, dekorativ, Marker `// dekorativ: Atemfigur`): Die Glut-Welle (Standard, seit
2026-12-05 wieder der tragende Bogen) hat Glutmasse und Schein in `Ember` wie 2.12 (`FormFillMid` 0,14, `FormFillRim` 0,42,
`FormHalo` 0,18), leer kupfern #C47A52 mit Licht 0,6 (`ArcRest`), Glimmen des Haltens `ArcGlimmer`, Aufleuchten des Seufzers
höchstens 10 % (`ArcFlash`, Rand `ArcFlashRim`), Vorschein `ArcPre` (Prüfstand); in der Stille `Still`, der Rand gedämpft wie die Ruhelage (`ArcRest`). Die Glutkugel (die Scheibe der Nacht
2026-12-03, vierte Figur seit 2026-12-05) läuft radial von der Mitte zum Rand: kühl #D98A5C → #C47A52, warm #FFEEDD → `Ember`,
Rand mit Alpha 0,5 (`AtemAlpha.DiscEdge`); leer leuchtet sie 0,55 (`DiscEmpty`), der Kern glimmt mit 0,4 (`DiscCore`), der
Schein `Ember` 0,3 voll, ein Drittel leer (`DiscHalo`), Aufleuchten 0,45 (`DiscBloom`); in der Stille `Still`. Keine
gestrichelte Linie. Der Lichtkiesel nutzt zusätzlich #FFEEDD, #F7BC8A, #D98A5C, #C47A52, #5A3222 (Verläufe, RN-NOTIZEN). Sie tragen keine Bedeutung und brauchen keinen Kontrast.

M3-Rollen ohne eigene Farbe: `secondary` und `tertiary` = `Text2` (damit kein M3-Element unbemerkt farbig wird),
`primaryContainer` = `Surface1`, `scrim` = `Black`.

### 1.2 Abstand der Bedeutungsfarben (ΔE76, Regel ≥ 25 auf einem Bildschirm)

| Paar | ΔE76 | Befund |
|---|---|---|
| Glut ↔ Warnung | **50,4** | erledigt (F2, 2026-12-01): alte Vorsicht #FF9F80 lag bei 16,3; jetzt Warnung #FF6B8B (heutiges `EvidenceCaution`, 7,25 auf Nacht, 6,09 auf F2) |
| Studienlage „kaum“ ↔ Still | 7,7 | unkritisch, solange `Still` nur in der Figur steht (Stille-Bildschirm zeigt keine Studienlage) |
| „in Studien geprüft“ ↔ Lehre | 25,4 | knapp genug; Trennung trägt zusätzlich die Form (Punkte ↔ Raute) |
| alle übrigen Paare | 30,8–68,6 | in Ordnung |

### 1.3 Regeln

| ID (v3) | Regel | Prüfung |
|---|---|---|
| FARBE-01 | Farben nur aus `Color.kt` des Designsystems (Tabelle 1.1); kein `Color(0x…)` außerhalb `ui/theme`. | auto: `color-source` |
| FARBE-02 | Textstufen sind feste Farben (`Text`, `Text2`, `Text3`), **kein Alpha auf Text**; Alpha nur für Scrim (0,66), Lehre-Schicht (0,13) und Figur. | auto: `alpha-literal` (Liste neu) |
| FARBE-04 | **Eine Glut-Fläche je Bild:** nur die Hauptaktion (E-11, entschieden 2026-12-02; eine gewählte Wahl ist leise Fläche mit Glut-Rand); die Atemfigur zählt nicht (Zustandsgrafik). Studienlage, Lehre, Vorsicht nur in ihrer Bedeutung. Familie, Atemphase und eigenes Muster tragen **keine** Farbe mehr (Wort, Form). | manuell: R-VISUAL; auto: `neon-fill` auf `Ember` |
| FARBE-05 | Farbe nie allein: Studienlage = Punkte + Wort, Lehre = Raute + Wort, Vorsicht = Zeichen + Satz, Auswahl = Fläche oder Rand ≥ 3:1 zur ungewählten. | manuell: R-A11Y |
| FARBE-07 | Köpfe in `Text`, ohne Farbe und Balken. | auto: `head-color` |

## 2. Typografie

**Abgelöst am 2026-12-05 (Entscheid des Eigentümers):** Die Skala dieses Abschnitts (15/17/20/24/30/40/52, fast alles fett) ist
durch die Material-nahe Skala in [STYLEGUIDE §3.1](../STYLEGUIDE.md#typo-v3) ersetzt (45 · 36 · 24 · 20 · 16 · 15 · 14 · 13 · 12,
fett nur Seitenkopf, Abschnittskopf, Zeilentitel, Hauptaktion; nie unter 12 sp). Der Text unten bleibt zur Herleitung.

**Atkinson Hyperlegible** (Braille Institute, für Lesbarkeit bei Sehschwäche gebaut: unterscheidbare I/l/1, 0/O),
Schnitte Regular 400, Bold 700, Italic, Bold Italic. Eigene Skala aus den Tafeln, gelegt auf die M3-Rollen, damit
M3-Bauteile sie ohne Zutun lesen. **Kein eigener Skalierfaktor;** die Systemschriftgröße wirkt (Android 14+ nichtlinear).
Nie kleiner als 15 sp.

| M3-Rolle | sp / Zeile | Gewicht | Tafel | Wofür |
|---|---|---|---|---|
| `displayLarge` (= `displayMedium`) | 52 / 56 | Bold | `.atm-phase .w` | Phasenwort beim Atmen (ein, halten, aus) |
| `displaySmall` | 40 / 48 | Bold | – (prüfen an RN-18, RN-25) | Phasenwort quer, „Pausiert“, das Wort beim Nachspüren |
| `AtemNumbers.Large` (Zahlen-Stil, keine M3-Rolle) | 52 / 56 | Regular, gleich breite Ziffern | `.cd-zahl`, `.ns-wert` | Countdown, Zeit in der Stille, Minuten der Dauerwahl |
| `headlineMedium` | 30 / 36 | Bold | `.rn-h1` | Gruß im Raum, Name auf der Tafel, Titel im Ablauf-Ende |
| `titleLarge` | 20 / 28 | Bold | `.rn-h2`, `.rn-kopf h1` | Titel der Kopfzeile, Abschnittskopf, Titel einer Schicht |
| `titleMedium` | 17 / 24 | Bold | `.es-frage`, `b` | Bandtitel, Frage in den Einstellungen, Zeilentitel |
| `bodyLarge` | 17 / 24 | Regular | `.rn-text` | Fließtext, Satz unter der Form |
| `bodyMedium` | 15 / 20 | Regular | `.rn-klein` | Metazeile, Teaser, Quelle, Hinweis unter einer Zeile |
| `labelLarge` | 17 / 24 | Bold | `.rn-btn`, `.rn-wahl` | Knöpfe, Befinden-Wahl, Text-Link (Regular, unterstrichen) |
| `labelMedium` | 15 / 20 | Bold | `.rn-studie`, `.rn-lehre`, `.atm-k` | Marken Studienlage und Lehre, Vorsicht-Zeile, Beschriftung der Ablauf-Knöpfe |
| `labelSmall` | 15 / 20 | Bold, Laufweite 0,06 em, Versalien | `.rn-label` | Abschnittslabel („LETZTE SIEBEN TAGE“) |

- Sanskrit kursiv (Italic) mit Diakritika (TEXT-10, `sanskritText`). Abdeckung der IAST-Zeichen **geprüft 2026-12-04** ([Recherche](../recherche/2026-12-04-iast-glyphen.md)): ā ī ū ñ ś hat Atkinson in allen vier Schnitten, ṛ ṝ ḷ ṃ ḥ ṅ ṭ ḍ ṇ ṣ und den kombinierenden Punkt darunter nicht; Android setzt diese Zeichen einzeln aus der Systemschrift (etwa 6 % höhere x-Höhe, kein Tofu). Für 3.0 so gelassen (Vorgabe nach Empfehlung), Ansicht am Gerät Abnahme 11.24 (F3).
- Auswahl wechselt das Gewicht nicht (TYPO-01, die Breite springt); die Tafeln setzen gewählte Wahlen fett – Vorschlag:
  Wahl immer Bold (`labelLarge`), Auswahl nur über Fläche.
- Überschriften `LineBreak.Heading`, keine Silbentrennung (TYPO-03 bleibt).
- **Zahlen (TYPO-04, 2026-12-04):** Atkinson Hyperlegible setzt Ziffern proportional (Regular 402–648 von 1000 Einheiten, die 1
  am schmalsten); eine laufende Zahl springt so in der Breite. Die Schrift hat das OpenType-Merkmal „tnum“ (jede Ziffer
  Regular 639, Bold 632, Italic 639, Bold Italic 640, nicht unterschnitten; geprüft an den Dateien, nach einem Update der Schrift erneut, TYPO-04).
  Große Zahlen nehmen `AtemNumbers.Large` (Regular, „tnum“), jede andere Zahl, die sich vor den Augen ändert oder in einer
  Spalte steht, ihre Rolle mit `.tabularFigures()`: Sekunden und Restzeit beim Atmen und in der Stille, Zeit in der Pause,
  Mini-Leiste, Lineal, Stepper, Sekunden der Kurve mit Stift im Editor, Uhrzeit der Erinnerung, Dauern in Logbuch und
  Übungszeilen, Summen im Logbuch. Feste Zahlen im Fließtext bleiben proportional. Die Benachrichtigung setzt das System
  in seiner Schrift (ganze Minuten, „12 min verbleibend“, keine laufende Uhr).

### 2.1 Schrift als gebündeltes Asset (Lieferkette nach SECURITY.md)

| Punkt | Festlegung | Regel |
|---|---|---|
| Lizenz | SIL Open Font License 1.1 (FLOSS, Weitergabe in der APK erlaubt). Lizenztext als `assets/licenses/OFL-1.1.txt`, Zeile in THIRD_PARTY_LICENSES.md und in *Über → Lizenzen*. Dateien **unverändert** bündeln (kein Subset): Eine geänderte Fassung wäre nach OFL eine „Modified Version“ mit eigenen Namenspflichten. | SEC-LEGAL-03, `apk-licenses` |
| Ort | `:core:designsystem/src/main/res/font/atkinson_hyperlegible_{regular,bold,italic,bold_italic}.ttf`, eine `FontFamily` in `Type.kt`. | TYPO-01 |
| Herkunft | Upstream-Release des Braille Institute (Tag oder Commit fest), nicht Google-Fonts-Web. Je Datei `<datei>.sha256` daneben, Zeile in `config/security/binaries.allow`, Zeile im Herkunftsnachweis (SECURITY.md „Lieferkette“) mit SHA-256, Quelle, Lizenz, Größe. Update nur vom Upstream-Release, Digest verglichen. | SEC-SUP-02, `sec-pinned-inputs` |
| Prüfung erweitern | `sec-pinned-inputs` kennt heute nur `aar, jar, so, dex, jks, keystore, p12, apk, aab`; Vorschlag: `ttf, otf, woff2` ergänzen, damit eine Schrift ohne Pin den Check bricht. | SEC-SUP-02 |
| Nicht | keine „Downloadable Fonts“ (Google-Play-Dienste, Netz, nicht FLOSS – bricht Leitplanke 9 und F-Droid), kein Laden zur Laufzeit. | SEC-NET-01, SEC-PRIV |
| Reproduzierbar | Dateien liegen byte-gleich im Repo; `release-verify` vergleicht ohnehin die ganze APK. | SEC-BUILD-06 |

## 3. Abstände, Größen, Formen

Raster 4 dp. Werte aus den Tafeln, auf wenige Tokens zusammengeführt; Abweichungen der Tafeln (18, 22, 26 px) werden
beim nächsten Durchgang angeglichen.

| Token | dp | Wofür | Tafel |
|---|---|---|---|
| `ScreenPadding` | 16 | Rand freier Elemente: Knopfleisten, Wahlen, Schicht | `.atm-unten`, `.raum-wie` |
| `BandPaddingH` / `BandPaddingV` | 20 / 16 | Innenrand eines Bands | `.rn-band` |
| `GapSmall` / `GapTiny` | 8 / 4 | Wahl ↔ Wahl, Titel → Meta / Icon ↔ Text | `.rn-wahlen`, `.rn-band` |
| `ListGap` | 12 | Element ↔ Element in einer Spalte außerhalb von Bändern | `.rn-band-a` gap |
| `SectionGap` | 16 | Block ↔ Block verschiedenen Typs | – |
| `MinTouchTarget` | 48 | jede Tippfläche; Icon-Knopf, Wahl, Text-Link, Griff | `--rn-tipp` |
| `HeaderHeight` | 56 | Kopfzeile | `.rn-kopf` |
| `BandRowHeight` | 64 | tippbares Band (ganze Zeile), Lasche „Unter der Form“ | `.rn-band-a`, `.raum-unter` |
| `ButtonHeight` / `ButtonFullHeight` | 48 / 56 | Knopf / Knopf über die volle Breite | `.rn-btn`, `.rn-voll` |
| `FlowButton` | 72 | drei Ablauf-Knöpfe beim Atmen (ein Token für die Leiste) | `.atm-k` |
| `IconDefault` / `IconInButton` / `IconMark` | 24 / 20 / 18 | Icon in 48 / neben Beschriftung / in der Statuszeile | `.rn-ib`, `.rn-btn`, `.atm-fuehrung` |
| `BorderThin` / `BorderControl` / `BorderLore` | 1 / 1,5 / 3 | Linie über dem Band / Rand von Knopf und Wahl / Linie links am Lehre-Abschnitt | `.rn-band`, `.rn-btn-s`, `.rn-lehre-teil` |
| `GripWidth` × `GripHeight` | 40 × 4 | Griff der Schicht und der Lasche | `.rn-griff` |
| `GripTouchWidth` × `MinTouchTarget` | 144 × 48 | Tippfläche „Schließen“ des Griffs der Schicht, mittig (seit 2026-12-07; gezogen wird über die ganze Breite) | – |

| Form | Radius | Wofür |
|---|---|---|
| `CircleShape` | – | Knöpfe, Wahlen, Pillen, Segment, Punkte der Studienlage |
| `small` | 12 | Vorschau der Atemfigur in den Einstellungen (Tafel 10) |
| `medium` | 16 | Zeile mit Fläche (Körperzone auf der Tafel) |
| `large` | 20 | Kachel (Atemfigur-Wahl, Tafel 18), Ablauf-Knopf (Tafel 22) |
| `extraLarge` | 24 | Schicht oben, Lasche „Unter der Form“ |

Keine Karten, keine Schatten auf Flächen; Tiefe zeigen Linie, Fläche und Scrim. Bewegung: Atemfigur folgt dem Takt der
Übung; Schicht und Seitenwechsel `AtemMotion.NavPush` hinein, `NavPop` zurück (kürzer); Zustände der Sitzung blenden in
`StageFade` über, die Figur nie (UX-Prüfung 2026-12-02, Befund 3). Zwei Kurven als Token: `EaseEnter` (was kommt, setzt
sich) und `EaseExit` (was geht, löst sich), für Deckkraft symmetrisch `EaseEven` (seit 2026-12-07); Specs nur über `AtemMotion.enter`/`exit`/`fade`/`light`/`stage` (STYLEGUIDE §8). „Beim Atmen
dunkel“ blendet Schleier und Fensterhelligkeit gemeinsam: `DarkFadeIn` (1,5 s) hinunter, `DarkFadeOut` (0,5 s) geweckt erst
bis zu einer gedämpften Stufe, die volle Helligkeit mit der nächsten Berührung (Befund 6). „Bewegung
reduzieren“ (Systemeinstellung) hält jede Figur an und zeigt die Phase als Wort; Übergänge blenden dann nur kurz über.

## 4. Bausteine

Je Baustein: Tafel-Vorbild, Anatomie, Compose (vorhandene Komponente in `ui/components/` **wiederverwenden**,
**ändern** oder **neu**; Ziel `:core:designsystem`).

| Baustein | Tafel | Anatomie und Regeln | Compose |
|---|---|---|---|
| **Band** | `.rn-band`, `.rn-band-fl`, `a.rn-band-a` | volle Breite statt Karte; Linie `Line` oben; Innenrand 20 × 16; Inhalt Titel `titleMedium` · Meta `bodyMedium` `Text2`; Variante mit Fläche `Surface1`; tippbares Band = ganze Zeile ≥ 64 dp mit Chevron `Text3` am Ende, Mitte erste Titelzeile. Aktionen nur auf der Titelzeile (Anatomie von `CardHeader` bleibt). Bänder stoßen ohne Abstand aneinander. | **neu** `Band(onClick?, filled)` und `BandRow`; **ändern** `CardHeader` → `BandHeader` (Anatomie, Gate `ANATOMIE` bleibt); `NavCard`, `ExerciseRow`, `ExerciseCard`, `PatternCard`, `ExpanderCard` gehen darin auf; `AreaDivider` **wiederverwenden** als Linie (`Line`); `ForwardChevron` **wiederverwenden** |
| **Schicht von unten** | `.rn-dimm`, `.rn-sheet`, `.rn-griff` | Scrim Schwarz α 0,66; Fläche `Surface1`, oben Radius 24, Linie oben; Griff 40 × 4 `Text3` mittig in 48 dp **als Knopf „Schließen“** (Tippfläche seit 2026-12-07 nur mittig 144 × 48); Titel `titleLarge`; Inhalt scrollt; höchstens 90 % der Höhe; erst schließen, dann handeln (`closeThen`). | **ändern** `AppBottomSheet` (Farben, Scrim, Griff als Knopf; ob das ✕ bleibt: Offen F5); alle Blätter (`AdjustSheet`, Klang & Stimme, Muster des Tages, Startpunkt, Eintrag, Begriff, Studienlage) **wiederverwenden** |
| **Lasche „Unter der Form“** | `.raum-unter` | unten im Raum, 64 dp, `Surface1`, Radius 24 oben, Griff + Text „Unter der Form: was hier passiert“; tippen oder hochziehen öffnet die Tafel. | **neu** `UnderFormTab`; Wischen über `gestureThreshold` (`GestureHaptics`) **wiederverwenden** |
| **Knöpfe** | `.rn-btn-p`, `.rn-btn-s`, `.rn-voll`, `.rn-link`, `.rn-ib` | primär: Glut, Text `OnEmber`, 48 hoch (voll: 56, ganze Breite), höchstens einer je Bildschirm; sekundär: Rand `Edge` 1,5; Text-Link: 48 hoch, unterstrichen, `Text2`; Icon-Knopf: 48, Icon 24 `Text2`, immer mit Namen. Ein Größentoken je Leiste (LAYOUT-04). | **ändern** `StartSplitButton` → primärer Knopf (Glut statt Pink; Split mit Reset bleibt); **ändern** `AppOutlinedButton` (sekundär), `AppTextButton` (Text-Link, unterstrichen), `AppIconButton` (kein sichtbarer Kreis); `AdaptiveButtonRow`, `InlineOrBelow` **wiederverwenden** |
| **Marke Studienlage** | `.rn-studie` | drei Punkte 9 dp (gefüllt 3/2/1, Rand 1,5) + Wort, `labelMedium`, Farbe der Stufe; tippbar → Schicht „Studienlage“ (dann 48 dp). | **ändern** `EvidenceChip` → `EvidenceMark`; `EvidenceLevel.label` **wiederverwenden** |
| **Marke Lehre** | `.rn-lehre`, `.rn-lehre-teil` | offene Raute 9 dp + „Lehre · nicht untersucht“, `Lore`; Lehre-Abschnitt mit Linie links 3 dp `Lore`, Einzug 14. Energetik und jede Lehre-Aussage immer so gekennzeichnet, nie in Studienfarbe. | **neu** `LoreMark`, `LoreSection` (ersetzt den Koralle-Kopf „Aus der Yoga-Lehre“ der Detailseite) |
| **Warn-Marke, Warnzeile** | `.rn-warn`, `.rn-warn-zeile`, `.rn-warn-teil` (alt `.rn-vorsicht` = Zeile) | Marke: Zeichen (Dreieck mit !, per CSS) + Wort („intensiv“, „nur gesund & ausgeruht“), bricht nicht um; Zeile: Zeichen + ganzer Satz in `Caution`, `labelMedium`; Teil: Abschnitt mit Linie links. Farbe nie allein, nie Glut. Bei intensiven Übungen führt die Zeile zu „Hinweise & Sicherheit“; auch Fehler und Löschen-Nachfrage. | **ändern** `CautionChip`/`WarnText` → `CautionLine` |
| **Befinden-Wahl** | `.rn-wahlen`, `.rn-wahl` | Wort-Pille 48 dp, leise Fläche ohne Rand, `labelMedium` (Regular); gewählt = Glut-Rand, Wort `Text` (E-11, gebaut 2026-12-03; ohne Rand und Fett seit 2026-12-05), **kein Häkchen**; Reihe bricht zwischen ganzen Wahlen um (kein seitliches Scrollen), im Raum mittig. Dieselbe Wahl für „Wie ist dir gerade?“, Befinden nach dem Atmen (ruhiger · wie vorher · unruhiger) und Körperzone (Kopf · Brust · Bauch). Eine Antwort (`selectableGroup`, Rolle RadioButton). | **ändern** `ChoiceChip` (48 dp, Pille, Glut); Reihe als `FlowRow` statt Scroll-Reihe; `feelingText` **wiederverwenden** |
| **Atemfigur ×4** | `RN-Atemfigur`, `.rn-fig`, `.rn-kreis`, `.rn-a-zug` | eine Komponente, vier Varianten nach Einstellung (Entscheidung 2026-12-01, Glutkugel 2026-12-05): **Glut-Welle** (Standard; seit 2026-12-05 wieder der Bogen eines großen Glutkreises wie 2.12, der trägt: feste, dunkel glühende Ruhelage über dem Ausblenden, Schultern im Bild, ein höher, breiter, heller und wärmer, Hub ≥ 40 %, Viloma-Stufe ≥ 15 %, Landung mit leichtem Nachsetzen (nur ein Ausatmen ab 2 s, das leer landet), Halten nur der Schein glimmt; zum Vergleich „Bogen 2.12“ im Prüfstand), **Glutkugel** (2026-12-03 bis 2026-12-05 die Glut-Welle „Atemfigur fühlbar“: eine ganze Glut-Scheibe mittig wie der Kreis von 2.x, keine Linien und Marken: leer = immer derselbe glimmende Kern, voll füllt die Bühne; ein: wächst, wird heller und wärmer, der Schein am Rand wächst mit, bis die Bühne endet; halten: steht und glimmt als ganze Scheibe; aus: kühlt, dimmt und sinkt weich in den Kern; Seufzer: kurzer zweiter Schub, der vorausschießt und nie oben anschlägt; die volle Mitte ist heller Glutton, nicht weiß; Stille: der Kern ruht in `Still`), **Lichtkiesel** (ein: höher und runder, halten: steht, aus: breiter und flacher, Stille: legt sich auf eine Linie), **Kurve mit Stift** (Kurve des Musters, Lichtpunkt zeichnet mit, Halten als Plateau, seit 2026-12-03 ohne Strichelung und Grundlinie; seit 2026-12-03 in der laufenden Übung ein laufendes Band, R3: der Rhythmus der angepassten Übung zieht ohne Zahlen von rechts nach links durch einen festen Lichtpunkt, Halten als Plateau, Nachatmen als Stufe; reduziert steht das Band, der Abschnitt der Phase leuchtet). Größen: Bühne 390 : 220 über die volle Breite (Raum, Atmen, Stille; als Ausschnitt 56 × 32 in der Mini-Leiste), klein 5 : 4 (Tafel- und Anpassen-Vorschau, Einstellungen); der Kreis bleibt ein Kreis, nie verzerrt (Ausschnitt statt Stauchen). Nur wo geatmet wird (KOMP-04). Rein visuell (`clearAndSetSemantics`); die Phase sagt das Phasenwort (Live-Region). Bewegung reduziert: steht, Phase als Wort. | **neu** `BreathForm(variant, phase, fraction, still)` mit denselben Eingängen wie `BreathingCircle` (`CircleFractions`, Phase); **wiederverwenden** `RhythmCurve`/`MiniCurve` für den Pfad der Kurve, `HoldDash` für Halten, `PauseFlash`; `BreathingCircle` entfällt |
| **Körperfigur** | RN-8, RN-9, RN-10 | Oberkörper schematisch, drei Zonen (Nase & Hals · Brust & Zwerchfell · Bauch), jede Zone ein Knopf mit Namen ≥ 48 dp; Umschalter Anatomie · Energetik (Energetik mit Raute, Lehre-Schicht); Text „setzt hier an“, nie „wirkt hier“. | **ändern** `BreathFigure` (heute vier Punkte Nase, Lunge, Zwerchfell, Herz und Sicht `BODY`/`LORE` → drei Zonen, Schicht); `VayuFigure` **wiederverwenden** in der Energetik (Farben: Offen F6); Umschalter = `SegmentedChoiceRow` **ändern** |
| **Mini-Leiste** | RN-22 (entsteht) | unten auf Raum, Liste, Tafel, Schicht-Grund; Band mit Fläche `Surface1`, kleine Figur 56 × 32 dp (Bühnen-Ausschnitt, läuft mit), Titel + Status, ˄ öffnet den Ablauf; keine Tab-Leiste darunter. | **ändern** `MiniNowPlayingBar` (sitzt nicht mehr über der `NavigationBar`) |
| **Statuszeile (Führung)** | `.atm-fuehrung` | eine Zeile über den Ablauf-Knöpfen: „gleich dunkel · Welle · Ton · Stimme aus“, Zeichen 18 + Wort, `bodyMedium` `Text3`; eine Tippfläche ≥ 48 → Einstellungen › Führung; bei Schrift 2,0 Umbruch nur zwischen den Teilen. | **neu** `GuidanceStatusRow`; **wiederverwenden** `DotSeparatedFlow` (Umbruch zwischen ganzen Teilen), `IconSwitch` |
| **Kopfzeile** | `.rn-kopf`, `.raum-kopf` | 56 dp; Zurück links, Titel `titleLarge` (Laufschrift statt Umbruch), rechts höchstens eine Icon-Aktion; im Raum: Marke „atemkraft“ `Text3` links, „Mehr“ (Icon + Wort) rechts. | **ändern** `PushHeader` (Titel 20 statt 24), `MarqueeText`, `BackButton` **wiederverwenden**; `ScreenHeader` entfällt mit den Tabs |
| **Schalter, Segment, Label** | `.es-sch`, `.kor-schicht`, `.rn-label` | Schalter M3-Größe, an: Bahn `Text2`, Griff `Night`; aus: Rand `Text3`; Segment als leise Pille, gewählt Glut-Rand, immer Regular; Label `labelSmall` Versalien `Text3`. | **ändern** `ToggleRow`, `SegmentedChoiceRow`, `SubLabel`/`GroupLabel` (Farbe, Rolle) |
| **Rhythmuskurve (Liste)** | `svg.rn-rk` | statt der Atemfigur in Listen: kleine statische Kurve eines Atemzugs aus den echten Werten, 48 × 28 dp, Strich `Text2` 1,5 dp, runde Enden, keine Füllung, kein Glut; oben = eingeatmet, unten = ausgeatmet (Box = Trapez mit Plateaus, 4-7-8 = kurz ein, lang halten, lang aus, Resonanz = gleichmäßige Welle, Kapalabhati/Wim Hof = schnelle Zacken, Viloma = Stufen). Übungen ohne Sitzung (Nasenatmung, Buteyko, SKY) ohne Kurve. Rein visuell (`clearAndSetSemantics`), der Takt steht im Text der Zeile. | **ändern** `MiniCurve` (eine Farbe `Text2` statt Phasenfarben, kein Rhythmus-Punkt) |
| **Wochenpunkte** | `.rn-pkt`, `.rn-pkte`, `.rn-pkt-0` | Meins, Woche und vier Wochen: je Sitzung ein Punkt 8 dp `Text2` (zwei Sitzungen übereinander), Tag ohne Übung ein Strich 12 × 2 in `Line`; kein Glanz, keine Kiesel-Form, keine Wertung. Die Zahl sagt der Text der Reihe (Vorleser). | **ändern** Wochenstreifen in Meins (heute Kreise) |

Regel der Bausteine:

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| KOMP-04 | MUSS | **Wo die Atemfigur vorkommt:** nur dort, wo geatmet wird oder ein Atemzug startet – Raum (die „Form“), Vollbild-Ablauf in allen Zuständen (Countdown, läuft, Pause, Halten offen, minimiert/Mini-Leiste, Ton fehlt, Ende/Nachspüren ruhend), Stille (einrichten-Vorschau, läuft, beendet), Vorschau auf der Tafel einer Übung oder eines Musters und im Blatt „Anpassen“, die Einstellung „Atemfigur“. **Sonst nirgends**, auch nicht als Deko, Aufzählungszeichen oder Datenpunkt: Listen von Übungen und Mustern (Alle Übungen, Suche, Anlässe, Tut mir gut, eigene Muster in Meins, Muster des Tages, Startpunkte) zeigen die **Rhythmuskurve**, Meins (Woche, vier Wochen) **Wochenpunkte**, Chips nur Text, leere Zustände, Fehler, Erststart, Mehr, Studienlage, Sicherheit nur Text (höchstens ein schlichtes Linien-Icon, wenn es etwas bedeutet). | Eigentümer 2026-12-01: Die Figur überall verwässert ihre Bedeutung (etwa im Logbuch); sie heißt „hier atmest du“. | geplant: Check `breath-form-scope` (`BreathForm` nur in `RoomScaffold`, `FlowScaffold`, `PlateScaffold`-Vorschau, `AdjustSheet`, Einstellung „Atemfigur“); manuell R-VISUAL |

Entfallen ohne Ersatz: `AppNavigationBar`, `HideableTabBar`, Rail (keine Tabs), `TabListScaffold`, `CardPager`,
`PageTabs`, Familienfarben an Rändern (`accentBorder`).

## 5. Seitentypen v3 (ersetzt STYLEGUIDE §4.6)

Sieben Typen. Aus §4.6 v2: Tab-Startseite → **Raum**, Sammlung/Liste → **Liste**, Objekt-Detail → **Tafel**,
Werkzeug → **Tafel** mit Bedienfläche (Offen F7), Lesen → **Lese-Kapitel**, Einstellungen → **Einstellungen**,
Blatt → **Schicht**, Vollbild-Ablauf → **Vollbild-Ablauf**; Dialog ist kein Seitentyp mehr, sondern Baustein
(Bestätigungsform nach SEITE-07). Das weicht von „neun Gerüsten“ im ADR 2026-11-27 ab (Offen F8).

### 5.1 Gerüst je Typ

| Typ | Seiten (Tafel) | Zonen von oben | Hauptaktion | Kopf | Gerüst (Compose) |
|---|---|---|---|---|---|
| **Raum** | Raum (RN-1) mit Zuständen „Dir ist gerade …“ (RN-2), Erststart (RN-32), Ablauf minimiert (RN-22) | fest, scrollt nicht: Kopf · Gruß · Form (Atemfigur, tippbar) · Vorschlag nach Tageszeit · „Lieber nur Stille“ · „Wie ist dir gerade?“ (Wahl) · Lasche „Unter der Form“ | Tipp auf die Form = Beginnen (kein Glut-Knopf nötig) | Marke links, „Mehr“ rechts | `RoomScaffold` (neu) |
| **Schicht** | Mehr (RN-12), Anpassen (16), Stille einrichten (23), Klang & Stimme (24), Muster des Tages (26), Startpunkt (28), Eintrag (30), Begriff, Studienlage | Scrim · Griff · Titel · Inhalt (scrollt) · optional Knopf unten | höchstens ein Knopf; Steuerungen gelten sofort | Titel `titleLarge` | `AppBottomSheet` (geändert) |
| **Tafel** | Übung (RN-3), Muster (31), Körperzone (RN-9, RN-10), Editor (27) | Kopf · Name + kleine Form · Mechanik (Kurve, Sekunden an der Achse) · Studienlage · Lehre · Körper „setzt hier an“ · Siehe auch · fest unten: Anpassen-Zeile und „Beginnen“ | „Beginnen · Dauer“ (Glut, voll) | Zurück, Familie als Wort `Text3`, rechts eine Aktion (◉ oder ✎) | `PlateScaffold` (aus `PushScaffold` + `StartBar`) |
| **Liste** | Meins (RN-6), Wissen (7), Alle Übungen (13), Suche (14), Logbuch (29), Stimmen (33) | Kopf · optional Suche/Filter · Bänder (scrollen) · optional Label je Gruppe | keine oder ein Knopf im ersten Band („Neues Muster“) | Zurück, Titel, ≤ 1 Aktion | `ListScaffold` (aus `PushScaffold`/Logbuch-Gerüst) |
| **Vollbild-Ablauf** | Countdown (18), Atmen (4), Pause (19), Halten offen (20), Stille läuft (25), Stille/Nachspüren (5), Ende (21), Sicherheit vorab (17, Dialog) | Grund `Black`; Name `Text3` · Atemfigur · Phasenwort (Live-Region) · Hinweis · Statuszeile · drei Ablauf-Knöpfe 72 | Pause (tippen überall) | kein sichtbarer Titel, `paneTitle` = Übung | `FlowScaffold` (aus `OverlayChrome`, `CalmHost`, `SessionRunningLayout`) |
| **Einstellungen** | Einstellungen (RN-11), Erinnerung (34), Sicherung (35) | Kopf · Gruppen als Fragen der Person („Wie sieht die Form aus?“, „Wie führt sie dich?“, „Wie bedienst du sie?“, „Was bleibt bei dir?“) · Zerstörendes zuletzt | keine (Änderungen gelten sofort) | Zurück, Titel | `SettingsScaffold` (aus `SettingsScreen`) |
| **Lese-Kapitel** | Körper (RN-8), Atemlehre, Pranayama, Yoga-Lehre (38), Begriffe (37), Über (36), „Wie sicher ist das Wissen?“ | Kopf · Einleitung ≤ 2 Zeilen · optional Figur · Abschnitte (Bänder, aufklappbar) · Quellen | keine; Verweise als Band „Setzt hier an › Übung“ | Zurück, Titel, optional „Vorlesen“ | `ChapterScaffold` (neu, aus `PushScaffold`) |

### 5.2 Regeln je Typ

| Typ | Zustände (GEST-06) | Quer (Höhe < 480 dp) | Schrift 2,0 | Barrierefreiheit | verboten |
|---|---|---|---|---|---|
| Raum | Erststart, Wahl gewählt, Ablauf minimiert, „Bewegung reduzieren“ | zwei Spalten: Form links, Gruß/Vorschlag/Wahl rechts | Form schrumpft bis 60 %, Wahl bricht um; Vorschlag bleibt im ersten Bildschirm (SEITE-02) | Form = Knopf „Resonanz-Atmung beginnen, 10 Minuten, danach Stille“; Überschrift = Gruß | Liste, Suche, zweiter Glut-Knopf |
| Schicht | leer, laden (Stimmen), Fehler | Breite ≤ `ContentMaxWidth`, Höhe ≤ 90 %, Inhalt scrollt | Titel bricht um, Steuerzeilen wachsen | `paneTitle` = Titel, Fokus auf dem Titel, Zurück schließt | Schicht auf Schicht, Karte um Steuerungen |
| Tafel | angepasst, eigene, intensiv (Vorsicht), ohne Sitzung (Programm), Ablauf minimiert | List-Detail: Kurve und Name links, Abschnitte rechts; Startleiste rechts unten, ≥ 120 dp Inhalt (SEITE-03) | Startleiste einzeilig bis 1,3, darüber zweizeilig | Abschnitte als Überschriften; Kurve mit Textalternative (Takt in Worten) | Sekunden außerhalb der Mechanik (SEITE-04), Lehre ohne Raute |
| Liste | leer, keine Treffer, laden (Stimmen) | eine Spalte, ≤ `ContentMaxWidth`, mittig | Bänder wachsen, nichts gekürzt | Gruppenlabel als Überschrift | Karten, horizontales Scrollen außer Filter, Atemfigur (statt ihrer Rhythmuskurve, KOMP-04) |
| Vollbild-Ablauf | Countdown, läuft, Pause, Warten auf dich, Stille, Nachspüren, Ende, dunkel | Figur links, Phasenwort und Knöpfe rechts senkrecht | Phasenwort darf auf `displaySmall` fallen, Knöpfe bleiben 72 | eine Live-Region je Zustandswechsel, Phasen ab 2 s (kürzere schweigen, die folgende kommt durch; Befund 7); jede Geste hat einen Knopf; Gesten aus nur, solange ein Screenreader abtastet; mit einem Werkzeug der Bedienhilfe (Screenreader, Braille, Schaltersteuerung) keine Ruhe und nie dunkel, Passwortmanager zählen nicht (Befund 4); dunkel atmet unten ein schwacher Glutsaum mit (R2, `AtemDimens.DarkSeamHeight`, `AtemAlpha.DarkSeam`, ohne Semantik) | Tiefe, Lesen, Liste, Studienlage (Vision Regel 4) |
| Einstellungen | Stimme fehlt, Erinnerung ohne Berechtigung | eine Spalte, ≤ `ContentMaxWidth` | Endspalten halten ihre Breite (LAYOUT-07) | Frage als Überschrift, Schalter mit Name und Zustand | Erklärtexte über zwei Zeilen |
| Lese-Kapitel | Abschnitt offen, Vorlesen läuft | Figur links, Text rechts (Supporting Pane) | Figur über dem Text | Abschnitte klebend, Überschriften; Sanskrit mit Aussprache-Text | Glut-Knopf, Studienfarbe für Lehre |

Bestehende Regeln SEITE-01…08 gelten weiter; „Tab-Startseite“ heißt in SEITE-02 künftig „Raum“, die Test-Matrix
(SEITE-08) entfällt für Tab-Leiste und Rail. Neu vorgeschlagen:

| ID | Stufe | Regel | Warum | Prüfung |
|---|---|---|---|---|
| SEITE-09 | MUSS | **Atlas höchstens zwei Schritte tief:** Vom Raum erreicht man jede Tafel und jedes Kapitel in ≤ 2 Tipps; nichts davon liegt vor dem ersten Atemzug im Weg. | Vision Regel 1 | geplant: Wegetabelle in `navigation.md` mit Tipp-Zahl |
| SEITE-10 | MUSS | **Während des Atmens keine Tiefe:** Der Vollbild-Ablauf verlinkt keine Tafel, kein Kapitel, keine Studienlage. | Vision Regel 4 | geplant: Route → Typ, erlaubte Ziele je Typ |
| SEITE-11 | MUSS | **Jede Geste hat einen Knopf** (tippen = Pause, lang drücken = Wo bin ich?, nach unten = In die Stille, hochziehen = Unter der Form); Gesten sind abschaltbar. | WCAG 2.5.1, 2.5.7 | Gate `TIPPFLAECHE`; manuell R-A11Y |

## 6. Prüfen

Unverändert: Gates `WORTBRUCH`, `ABGESCHNITTEN`, `TIPPFLAECHE`, `ANATOMIE`, `SCROLLT`, `ThemeV3ContrastTest` (Tabelle 1.1
statt §2.1 v2; der `ThemeContrastTest` von 2.11 ist mit P5-5 entfallen). Neu vorgeschlagen: Glyphen-Test (jedes Zeichen aus `:core:content` und `strings.xml` hat eine Glyphe
in Atkinson Hyperlegible, `Paint.hasGlyph`), `neon-fill` auf `Ember`, `sec-pinned-inputs` mit Schriftdateien.

## 7. Vorschlag Änderungen STYLEGUIDE (Entwurf, nicht eingepflegt)

Gleichzeitig ändern: CLAUDE.md (gleiche Nummern, Kurzform), DECISIONS.md (Eintrag), Code (`ui/theme`) – PROZ-02.

| Stelle | alt | neu (Vorschlag) |
|---|---|---|
| §1 Nr. 1 | **Nur dunkel, ruhig, minimal:** ein `darkColorScheme`, pro Screen eine gefüllte Neon-Fläche, Aktionen Icon-only mit `contentDescription`, nichts schwebt (kein FAB, Toast, Snackbar). | **Nur dunkel, ruhig, minimal – Nacht und Glut:** ein `darkColorScheme`, je Bildschirm höchstens eine Glut-Fläche, Bänder statt Karten; Kopf-Aktionen Icon-only mit Namen, Hauptaktionen mit Wort; nichts schwebt (kein FAB, Toast, Snackbar). |
| §1 Nr. 2 | **Köpfe weiß, Farbe trägt Bedeutung:** … Farbe nur bei Gruppenlabel, Kartenrand, Familie, Studienlage, Warnung, Atemphase, eigenem Muster. | **Köpfe hell, Farbe trägt Bedeutung:** Köpfe in `Text`; Farbe nur für Glut (Hauptaktion, Wahl, Atemfigur), Studienlage (mit Punkten), Lehre (mit Raute), Vorsicht. Familie, Atemphase und eigenes Muster zeigt Wort oder Form. |
| §1 Nr. 5 | **Material-Schrift und M3-Größen ohne eigenen Skalierfaktor.** | **Atkinson Hyperlegible, gebündelt, auf den M3-Rollen (30/20/17/15 sp, Phasenwort 52), ohne eigenen Skalierfaktor; nie unter 15 sp.** – **entschieden 2026-12-05 in anderer Form:** Material-nahe Skala, nie unter 12 sp (STYLEGUIDE §1 Nr. 5, §3.1) |
| §2.1 | Tokens Neon/Indigo (`NeonMagenta` … `SessionButtonCyan`), Kontrast gegen #160F2E und Card #2E2150 | Tabelle 1.1 dieses Dokuments, Kontrast gegen Nacht, Schwarz, F1, F2; Familien-, Phasen-, Synth-, Session- und Vayu-Farben entfallen (Vayu: Offen F6) |
| §2.2 | Alpha-Stufen `BODY` 0,8, `SECONDARY` 0,7, `TERTIARY` 0,55 für Text | feste Textfarben `Text`/`Text2`/`Text3`; Alpha nur Scrim 0,66, Lehre-Schicht 0,13, Figur |
| §5 | `BreathingCircle` als einziger Kreis, keine Regel, wo er stehen darf | `BreathForm` (Glut-Welle Standard, Lichtkiesel, Kurve mit Stift, Glutkugel), dazu Regel KOMP-04 „Wo die Atemfigur vorkommt“, Rhythmuskurve und Wochenpunkte (Abschnitt 4) |
| §2.3 FARBE-04 | `primary` nur für Start; Atemphasen aus `breathSideColor`; ΔE76 ≥ 25 | eine Glut-Fläche je Bild, nur die Hauptaktion (E-11); Atemphase ohne Farbe; ΔE76 ≥ 25 bleibt (Vorsicht anpassen, 1.2) |
| §2.3 FARBE-07 | Köpfe in `onSurface`, Farbe eine Ebene darunter: `GroupLabel` (Familie), Kartenrand | Köpfe in `Text`; Label in `Text3`; keine Kartenränder |
| §3 | M3 `Typography()`, Roboto, Größen Material-Standard; Rollentabelle 32/28/24/22/16/14/12/11 | Abschnitt 2 dieses Dokuments; Lieferkette der Schrift nach 2.1 |
| §4.1 | `ScreenPadding` 16, `CardPadding` 16, `ListGap` 12, `HeaderGap`, `SectionHeaderTop` 24, `TabBarGripClearance` 48 … | Abschnitt 3; `CardPadding` → `BandPaddingH/V` 20/16; `TabBarGripClearance`, `HeaderGap`/`SectionHeaderTop` (Kopf-Anatomie der Karten) entfallen |
| §4.2 | `ButtonHeight` 40, `ChipHeight` 32, `IconButtonSize` 40, `IconInButton` 18 | `ButtonHeight` 48 (sichtbar = Tippfläche), `ButtonFullHeight` 56, `BandRowHeight` 64, `FlowButton` 72, `IconInButton` 20, `IconMark` 18; `ChipHeight` entfällt (Wahl 48) |
| §4.3 | Shapes 8/12/16/20/28; Gerüste Tab, Push, Vollbild-Session | Shapes 12/16/20/24 + `CircleShape`; Gerüste nach Abschnitt 5.1 |
| §4.5 | Anatomien Karte, Abschnittskopf, Steuerzeile, Chip-Reihen, Knopfleiste, Bottom Sheet, Suchpille, Tab-Leiste, Rail, Overlay-Kopf | Band (statt Karte, gleiche Kopf-Regeln), Abschnittskopf, Steuerzeile, Befinden-Wahl (umbrechend statt scrollend), Knopfleiste, Schicht, Suchpille, Statuszeile, Ablauf-Knöpfe; Tab-Leiste und Rail entfallen |
| §4.6 | neun Typen: Tab-Startseite, Sammlung/Liste, Objekt-Detail, Werkzeug, Lesen, Einstellungen, Blatt, Vollbild-Ablauf, Dialog | sieben Typen nach Abschnitt 5 (Raum, Schicht, Tafel, Liste, Vollbild-Ablauf, Einstellungen, Lese-Kapitel); Dialog als Baustein; SEITE-09…11 neu |

## 8. Offen (Fragen an den Eigentümer)

| Nr. | Frage | Empfehlung |
|---|---|---|
| F1 | `RN-stil.css` und die RN-Tafeln liegen nur im Scratchpad; GEST-04/-13 verlangen das Repo als Quelle. | nach `docs/konzept/canvas/` übernehmen |
| F2 | Vorsicht #FF9F80 liegt zu nah an Glut (ΔE 16,3). | **entschieden 2026-12-01:** eigene Warnfarbe #FF6B8B (ΔE 50,4), immer mit Zeichen und Wort |
| F3 | Atkinson Hyperlegible (2019) oder „Atkinson Hyperlegible Next“ (mehr Gewichte und Sprachen)? **Geprüft 2026-12-04:** die gebündelte Fassung hat ā ī ū ñ ś, aber keine Zeichen mit Punkt darunter (ṛ ṃ ḥ ṅ ṭ ḍ ṇ ṣ); sie kommen einzeln aus der Systemschrift ([Recherche](../recherche/2026-12-04-iast-glyphen.md)). „Next“ ungeprüft. | für 3.0 so lassen (Vorgabe nach Empfehlung, kein neues Asset); „Next“ nur nehmen, wenn sie alle IAST-Zeichen hat – vorher mit dem `cmap`-Leser der Recherche prüfen |
| F4 | Gewählte Wahl fett (Tafeln) bricht TYPO-01. | Wahl immer Bold, Auswahl nur über Fläche |
| F5 | Schicht: Griff als Knopf „Schließen“ (Tafeln) – sichtbares ✕ zusätzlich behalten (Entscheidung 2026-11-26)? | ✕ behalten, Griff zusätzlich als Knopf |
| F6 | vāyu-Bild hat fünf Farben (Cyan, Koralle, Gelb, Lila, Grün) – Energetik soll nur Lehre-Farbe tragen. | Abstufungen von `Lore` + Namen an jeder Fläche |
| F7 | Muster-Editor als Tafel mit Bedienfläche oder eigener Typ „Werkzeug“ (GEST-12: ein Typ braucht ≥ 2 Seiten)? | Tafel |
| F8 | Sieben statt neun Gerüste weicht vom ADR 2026-11-27 ab. | ADR in DECISIONS nachtragen |
| F9 | Eine Glut-Fläche: Die Tafeln zeigen Glut nur an gewählten Wahlen (RN-2) und an „Beginnen“ (RN-3); in der Stille (RN-5) ist „Zurück in den Raum“ sekundär. Gilt das als Regel (FARBE-04)? | **entschieden 2026-12-02 (E-11), gebaut 2026-12-03:** Glut gefüllt nur die Hauptaktion, eine je Bild (am Ende „Zurück in den Raum“); „gewählt“ ist überall leise Fläche mit Glut-Rand (bis 2026-12-05 Fläche F2) (auch die Befinden-Wahl), Verweise nie als Pille. Tafeln und `RN-stil.css` (`.rn-wahl[aria-pressed]`, `.au-rand`) sind angeglichen; Gate `EINE-GLUT`, Stilregel `ember-fill` |
| F10 | Familie und eigenes Muster verlieren ihre Farbe. | ja (Wort reicht; eine Akzentfarbe) |
