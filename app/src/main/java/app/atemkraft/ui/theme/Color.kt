package app.atemkraft.ui.theme

import androidx.compose.ui.graphics.Color

// 80er-Synthwave/Outrun-Palette, dunkel-zuerst: tiefes Indigo + Neon-Magenta/Cyan/Gelb.
// Akzente bewusst dosiert (Atemübungen oft abends/mit geschlossenen Augen).
val NeonMagenta = Color(0xFFF25CA2)
val NeonCyan = Color(0xFF34E0E8)

/**
 * Helles Synthwave-Gelb: ΔE76 ≥ 25 zu `FamilySympathetic` (Amber), damit Warnung und Familie B
 * nebeneinander unterscheidbar bleiben (FARBE-04, ThemeContrastTest).
 */
val NeonYellow = Color(0xFFFAD84A)

val OnNeon = Color(0xFF1E0A16)
val OnCyan = Color(0xFF042A2C)

val DarkBackground = Color(0xFF160F2E)
val DarkSurface = Color(0xFF211640)

/** Fläche der Tab-Leiste (`AppNavigationBar`). */
val TabBarContainer = DarkSurface
val DarkSurfaceVariant = Color(0xFF2E2150)
val DarkOnBackground = Color(0xFFF0E6FF)
val DarkOnSurface = Color(0xFFF0E6FF)

// M3-Container-Leiter + Sekundär-Rollen, alle aus dem Indigo abgeleitet (Theme.kt).
val SurfaceContainerLowest = Color(0xFF120C26)
val SurfaceContainerLow = Color(0xFF1B1236)
val SurfaceContainerHigh = Color(0xFF281B48)

/**
 * Tonale Fläche (`secondaryContainer`): Tonal-Buttons (Stepper, Reset) und Auswahl-Pille der
 * Tab-Leiste. So hell, dass sie sich auch auf der Karte abhebt (1,91, vorher 1,18 – S-18); darauf
 * steht nur `onSecondaryContainer` (6,32), farbige Beschriftungen bekommen [TonalDeep].
 */
val SecondaryContainer = Color(0xFF5A4890)

/**
 * Dunkle tonale Fläche, auf der farbige Glyphen und Beschriftungen lesbar bleiben (der frühere
 * Wert von [SecondaryContainer]): gewählte Zeile der Vorlagen und des Ablaufs im Muster-Editor
 * (Sekunden in Phasenfarbe ≥ 4,5:1) und die Seitenknöpfe der `SessionControlBar` („Von vorne“ in
 * [SessionButtonCyan] 5,31, „Beenden“ in `error` 4,52).
 */
val TonalDeep = Color(0xFF3A2C60)

/**
 * Fläche des gewählten Segments (`SegmentedChoiceRow`): dasselbe Indigo, so hell, dass die
 * Auswahl auch ohne Häkchen ≥ 3:1 gegen das ungewählte Segment (surface) steht und die helle
 * Beschriftung ≥ 4,5:1 behält (FARBE-03, ThemeContrastTest).
 */
val SegmentSelected = Color(0xFF715AAF)
val OutlineVariantIndigo = Color(0xFF453763)

/**
 * Rand von Chips, Umriss-Buttons, Segmenten, Switch und Namensfeld (M3 `outline`): gedämpftes
 * Lavendel aus dem Indigo statt M3-Grau #938F99, 6,18:1 auf dem Grund, 4,87:1 auf der Karte.
 */
val OutlineIndigo = Color(0xFF9A8FBF)

/**
 * M3 `primaryContainer` / `onPrimaryContainer`: von M3 nur implizit gelesen (FARBE-06). Tiefes,
 * indigo-getöntes Magenta statt des Baseline-Lila #4F378B; der helle Text hält darauf 9,94:1.
 */
val PrimaryContainer = Color(0xFF4E2560)
val OnPrimaryContainer = DarkOnBackground

/** Gedämpfter Sekundärtext (M3 onSurfaceVariant) – Lavendel statt Voll-Weiß. */
val DarkOnSurfaceVariant = Color(0xFFC3B8DD)

// Familien-Akzentfarben (wie in der Vorlage docs/F3_Atmung.html): vagal/blau, sympathisch/amber,
// balance/violett, funktionell/grün.
val FamilyVagal = Color(0xFF60A5FA)
val FamilySympathetic = Color(0xFFF59E0B)
val FamilyBalance = Color(0xFFA78BFA)
val FamilyFunctional = Color(0xFF34D399)

// Semantische Tokens (zentral, statt mehrfach hardcodierter Hex in den Screens).
// Studienlage (EvidenceLevel): drei ruhige, klar unterscheidbare Töne, Chip-Text ≥ 4,5:1 und
// ΔE76 ≥ 25 zu allen Farben des Atmen-Tabs (ThemeContrastTest).
val EvidenceBest = NeonCyan // „gut belegt“ – Cyan
val EvidenceStudied = Color(0xFF78B0CC) // „in Studien geprüft“ – gedämpftes Stahlblau
val EvidenceLittle = Color(0xFFC8B8B4) // „kaum untersucht“ – neutrales, warmes Grau
val EvidenceCaution = Color(0xFFFF6B8B) // „nur gesund & ausgeruht“ / Vorsicht – Neon-Pink/Rot
val WarnAmber = NeonYellow // Hinweis/Warnung – Synthwave-Gelb

// Session-Atemkreis (synthwave): Magenta-Verlauf + Cyan-Ring, damit die helle Schrift
// sowohl auf dem Kreis als auch auf dunklem Grund klar lesbar ist.
// Satteres Magenta → Violett: lebendiger Verlauf. Schrift ist creme & groß → genug Kontrastreserve.
val SynthCircleCenter = Color(0xFFCB3C9A)
val SynthCircleEdge = Color(0xFF4A2080)

/** Deckkraft von [SynthCircleEdge] am Rand des Atemkreis-Verlaufs: Der Rand läuft weich in den Grund aus. */
const val ALPHA_CIRCLE_EDGE = 0.72f

// Session-Schrift: warmes, entsättigtes Pastellgold/Creme mit weichem Schimmer – ruhig statt grell,
// passt zur kühlen Cyan/Lila-Palette, ohne den Bildschirm zu „brechen“. Zusatzinfo dezenter.
val SessionTextYellow = Color(0xFFEBDCB0)

// Anleitungszeile unter dem Kreis, mit α SECONDARY auf background (früher im Kreis, daher so hell).
val SessionNoteAmber = Color(0xFFF0E4C0)
val SessionTextGlow = Color(0xFF160B22)

// Session-Buttons: entsättigtes, „cremiges“ Cyan (kein Vollneon) – präsent, aber dezent,
// damit der Atemkreis der Blickfang bleibt. „Beenden“ steht in `error`: Ein eigenes Pink lag
// ΔE76 < 25 neben `primary` und `error` (S-18).
val SessionButtonCyan = Color(0xFF6FB6BA)

// Textstufen (§2.2): Primär 1,0 · BODY · SECONDARY · TERTIARY – keine weiteren Deckkräfte für Text.

/** Fließtext: Beschreibungen, Detail-, Glossar- und Über-Text, aufgeklappter Teaser – app-weit. */
const val BODY = 0.8f

/** Einheitliche Deckkraft für Sekundärtext (dezente Unter-/Beschriftungen) – app-weit. */
const val SECONDARY = 0.7f

/**
 * Noch dezentere Ebene (Quellen-Kennungen, Zeitstempel, Wochentage, Session-Hilfszeilen,
 * unselektierte Tabs) – app-weit; 0,55 hält auf der Card noch 4,5:1 (FARBE-03).
 */
const val TERTIARY = 0.55f

/** Fläche gefüllter Info-Chips (`Chip`: Studienlage, „intensiv“) über dem Grund. */
const val CHIP_FILL = 0.16f

/** Deckkraft des Akzent-Rands navigierender Inhaltskarten (KOMP-03, `accentBorder`). */
const val ALPHA_BORDER = 0.35f

/**
 * Einziger Trenner in Karten und Expandern (KOMP-03): leise Linie aus dem Primärtext mit α 0,08 –
 * auf Card und Screen-Grund gleich zurückhaltend, dekorativ (FARBE-03 ausgenommen).
 */
val DividerSubtle = DarkOnSurface.copy(alpha = 0.08f)

// Stufen der Logbuch-Wochenzeile (Zustandsgrafik, FARBE-03/-05): wenig / mittel geübt (`outline`,
// tonal; seit 2026-11-26 nicht mehr Pink); viel geübt = voller Ton. Auch die leiseste Stufe hält
// ≥ 3:1 auf Karte und Grund (3,14 / 3,65);
// ein Tag ohne Eintrag ist ein leerer Ring in TERTIARY, kein schwacher Punkt – so trennt die Form
// „nichts“ von „wenig“, nicht nur der Farbton.
const val ALPHA_HEAT_LOW = 0.70f
const val ALPHA_HEAT_MID = 0.85f

/** Zarte Füllung unter der Atemkurve des Muster-Editors (`secondary`, dekorativ). */
const val ALPHA_CURVE_FILL = 0.08f

/**
 * Ausatmen in den Rhythmusbildern der Atemlehre (Koralle), Einatmen ist Cyan (FARBE-04). Derselbe
 * Ton steht im Ring der Kapiteltitel im Tab „Lernen“ ([HeadingRing]); er trägt keine Bedeutung (FARBE-07).
 */
val BreathExhale = Color(0xFFFF9E7A)

/**
 * Halten in der Figur „Ein Atemzug“ (`BreathFigure`, Farbkonzept C „Der Atem trägt Farbe“,
 * Eigentümer 2026-11-26): warmes Gold wie [TodayGold], nicht das Warn-Gelb [NeonYellow]. Entwurf;
 * gilt bis zur Umsetzung des Farbkonzepts nur in der Figur.
 */
val BreathHold = FamilySympathetic

/**
 * Warmes Gold für „heute“ und die Serie (Heute-Ring der Woche, „3 Tage in Folge“; Eigentümer
 * 2026-10-31: „das richtige Gelb“ wie in den Kapiteln von „Lernen“). Derselbe Ton wie
 * [FamilySympathetic] und im [HeadingRing]; hier trägt er keine Familie (Ausnahme FARBE-04 wie der
 * Kopf-Ring) – er steht nur als Ring und kleine Zählzeile, nie als Gruppenlabel oder Rand.
 * Nicht [NeonYellow]: Das grelle Gelb bleibt der Warnung.
 */
val TodayGold = FamilySympathetic

/**
 * Ring der Kapiteltitel im Tab „Lernen“ (FARBE-07, Nutzerentscheidung 2026-10-19): Pink → Koralle
 * → Lila → Gelb → Grün, reihum nach der Lage der Karte, oben mit Pink beginnend (`headingColor`).
 * Die Farben tragen **keine Bedeutung** – keine Familie, keine Warnung, kein Thema –, deshalb
 * dieselben Töne wie Marke, Ausatmen und Familien statt eigener Tokens. Seit 2026-10-24
 * (Vorschlag B) sind alle Abschnittsköpfe weiß; der Ring bleibt nur dort. Alle fünf ≥ 4,5:1 auf
 * Grund und Karte.
 */
val HeadingRing = listOf(NeonMagenta, BreathExhale, FamilyBalance, FamilySympathetic, FamilyFunctional)

// Die fünf vāyus im Bild der Atemlehre (`VayuFigure`, Design Vayus.dc.html, Nutzer 2026-10-22).
// Je vāyu ein vorhandener Ton; die Farbe gilt nur im Bild und in seiner Liste, jede Fläche trägt
// dort ihren Namen (FARBE-05). Wie der Kopf-Ring keine Semantikfarbe: Gelb ist hier nicht
// Warnung, Grün nicht Familie D (FARBE-04). prāṇa (aufnehmen) Cyan wie das Einatmen, apāna
// (abgeben) Koralle wie das Ausatmen. Alle fünf ≥ 4,5:1 auf `surface` (ThemeContrastTest).
val VayuPrana = NeonCyan
val VayuApana = BreathExhale
val VayuSamana = NeonYellow
val VayuUdana = FamilyBalance
val VayuVyana = FamilyFunctional

/** Grundfläche der Piktogramm-Figur, einen Hauch heller als `surface` (dekorativ). */
val VayuFigureFill = Color(0xFF241A47)

/** Umriss der Piktogramm-Figur: gedämpftes Lavendel, ≥ 3:1 auf `surface` (Grafik, FARBE-03). */
val VayuFigureOutline = Color(0xFF8C7BC4)

/**
 * Deckkraft eines Elements im vāyu-Bild je Zustand: [selected] gewählt, [idle] nichts gewählt,
 * [dimmed] ein anderer vāyu gewählt. Werte aus dem freigegebenen Design.
 */
class VayuAlpha(val selected: Float, val idle: Float, val dimmed: Float)

/** Farbfeld eines vāyu (prāṇa, apāna, samāna, udāna), auf die Figur zugeschnitten. */
val VayuFieldAlpha = VayuAlpha(selected = 0.95f, idle = 0.55f, dimmed = 0.10f)

/** Farbfeld von vyāna: die ganze Figur, deshalb leiser. */
val VayuWholeAlpha = VayuAlpha(selected = 0.32f, idle = 0.10f, dimmed = 0.04f)

/** Aura von vyāna um die Figur. */
val VayuAuraAlpha = VayuAlpha(selected = 0.90f, idle = 0.35f, dimmed = 0.08f)

/** Strömungslinien: Gedimmte verschwinden ganz, damit die gewählte Richtung allein steht. */
val VayuLineAlpha = VayuAlpha(selected = 1f, idle = 0.55f, dimmed = 0f)

/** Beschriftung im Bild samt Führungslinie; gedimmt nur, solange ein anderer gewählt ist. */
val VayuLabelAlpha = VayuAlpha(selected = 1f, idle = 1f, dimmed = 0.30f)

/** Ruhiges Pulsieren der gewählten Fläche und Aura (Vorlage: 0,55 ↔ 0,95). */
const val VAYU_PULSE_LOW = 0.55f
const val VAYU_PULSE_HIGH = 0.95f
