# Sanskrit-Zeichen in Atkinson Hyperlegible (F3)

Stand: 2026-12-04, Branch `build/v3-atemraum`, Paket T der Nacht vom 2026-12-03/04. Frage F3 aus
[designsystem-v3.md](../konzept/designsystem-v3.md) §2 und [v3-wissen.md](../spec/v3-wissen.md): Hat die gebündelte Schrift
alle Zeichen der Umschrift IAST, und wenn nicht, stört der Ersatz? Kein neues Schrift-Asset in dieser Runde.

## Prüfung

Die Tabelle `cmap` der vier Schnitte in `core/designsystem/src/main/res/font/` (Regular, Bold, Italic, Bold Italic) mit
einem kleinen Python-Leser ohne Bibliothek gelesen (`fontTools` ist auf dem Rechner nicht installiert; Aufruf mit
`python3 -I`). Alle vier Schnitte haben dieselbe Abdeckung.

| Zeichen | in Atkinson Hyperlegible |
|---|---|
| ā ī ū ñ ś (und groß Ā Ī Ū Ñ Ś) | **ja** |
| ṛ ṝ ḷ ḹ ṃ ḥ ṅ ṭ ḍ ṇ ṣ (und groß) | **nein** – kein vorgefertigtes Zeichen |
| U+0323 Punkt darunter (kombinierend), U+0331 Strich darunter | **nein** |
| U+0304 Strich darüber, U+0307 Punkt darüber (kombinierend) | ja |
| U+00B7 „·“, U+2026 „…“, U+00A0, U+203A „›“ | ja |
| U+202F schmales geschütztes Leerzeichen, U+2192 „→“ | nein (bekannt: die App nutzt U+00A0, `AtemIcons.Then` statt „→“) |

Betroffen sind 18 Wörter mit 141 Vorkommen in `:core:content` und `:core:domain`, alle Sanskrit (kursiv, TEXT-14):
*laṅghana* (23), *prāṇa* (22), *bṛṃhaṇa* (16), *vṛtti* (15), *prāṇāyāma* (11), *upaniṣad* (8), *iḍā* (8), *piṅgalā* (8),
*viṣama* (6), *uḍḍīyāna* (6), *nāḍī(s)* (7), *dhāraṇā*, *ṣaṭkarma*, *suṣumṇā* (je 2). Sie stehen in Yoga-Lehre, Begriffen,
Körper/Energetik, Tafeln mit Lehre und einzelnen Übungsnamen. In `strings.xml` steht kein Sanskrit (v3-wissen.md).

Nebenbei: Ein Kommentar in `PatternNames.kt` schrieb *bṛṁhaṇa* (ṁ, Punkt darüber), überall sonst *bṛṃhaṇa* (ṃ, Punkt darunter) –
angeglichen.

## Was am Gerät passiert

Android setzt Text über Minikin: Fehlt einem Zeichen die Glyphe in der Schrift des Stils, nimmt es für genau dieses Zeichen
die nächste Schrift der System-Ersatzkette (auf Pixel und Samsung Roboto bzw. Samsungs Systemschrift, in passendem Schnitt:
kursiv bleibt kursiv, fett bleibt fett). Es gibt also nie ein leeres Kästchen (Tofu); in *prāṇa* steht „prā“ und „a“ in
Atkinson, das „ṇ“ in der Systemschrift.

Ob das stört, lässt sich nur am Gerät sehen; Robolectric hat keine Roboto, und Bilder werden nicht angesehen (Arbeitsweise).
Aus den Maßen der Schriften:

- **Höhe:** Atkinson hat eine x-Höhe von 0,496 em (OS/2 `sxHeight` 496 bei 1000), Roboto 0,528 em (1082 bei 2048). Der Ersatz-
  buchstabe ist also gut 6 % höher – bei `titleSmall` (17 sp) etwa 0,5 sp, auf dem S24 rund 1,5 Pixel.
- **Form:** Roboto ist schmaler und runder, Atkinson betont die Unterscheidbarkeit (offene Formen). Bei *n*, *m*, *h*, *t*, *d*,
  *s*, *r* fällt der Unterschied am ehesten an *ṣ* und *ṭ* auf.
- **Kursiv:** Beide Kursiven sind weitgehend schräg gestellte Grundformen; der Ersatz bricht die Neigung nicht.

Einschätzung: Bei Lesegröße sichtbar für ein geübtes Auge („ein Buchstabe sitzt etwas anders“), aber kein Lesehindernis; die
Wörter stehen kursiv in Lese-Seiten, nie in Knöpfen oder Zahlen. Für Gates ist es unsichtbar (WORTBRUCH und ABGESCHNITTEN
messen Zeilen, nicht Schriften).

## Empfehlung

1. **Für 3.0 so lassen** (Vorgabe nach Empfehlung, kein neues Schrift-Asset in dieser Runde): Der Ersatz ist lesbar, die Wörter
   sind selten und kursiv. Am S24 einmal ansehen (Abnahme 11.24): Yoga-Lehre › „Fünf *vāyus*“ (*prāṇa*), Begriffe (*iḍā*,
   *piṅgalā*, *suṣumṇā*), Körper › Energetik.
2. **Später prüfen: „Atkinson Hyperlegible Next“** (Braille Institute, 2025, SIL OFL wie die jetzige Schrift, mehr Gewichte und
   Sprachen). Ob sie die Zeichen mit Punkt darunter oder wenigstens U+0323 mit Ankern hat, ist **ungeprüft**; vor einem
   Wechsel dieselbe `cmap`-Prüfung laufen lassen (das Skript oben, oder `TabularFiguresTest` als Vorlage für einen Test, der
   die IAST-Zeichen verlangt). Ein Wechsel ist ein neues Asset: Lieferkette (SEC-SUP), `THIRD_PARTY_LICENSES.md`, Prüfung von
   `tnum` (TYPO-04) und die Referenzbilder.
3. **Kein Umweg über zerlegte Zeichen:** *ṅ* ließe sich als „n“ + U+0307 setzen (beides hat Atkinson), aber ohne Anker der
   Schrift sitzt der Punkt geraten; für die Zeichen mit Punkt darunter fehlt U+0323 ganz. Das brächte nichts.
