package app.atemkraft.ui.theme.v3

import androidx.compose.ui.unit.dp

/**
 * Abstände des Designsystems „Atemraum“ (Entscheid des Eigentümers 2026-12-05, STYLEGUIDE §4.1): nur fünf Stufen und der
 * Textrand – keine Zwischenwerte, keine Summen oder Hälften am Aufrufort (Check `space-token`, LAYOUT-09). Eine Regel:
 * **Zwischen Gruppen mindestens doppelt so viel Abstand wie innerhalb** (Gate `GRUPPENABSTAND`). Gruppen trennt Abstand und
 * ein Kopf ([app.atemkraft.ui.components.v3.SectionHeader]); Linien nur zwischen Zeilen einer Liste, Flächen nur mit ≥ 1,3:1
 * gegen den Grund, nie Fläche in Fläche.
 *
 * Abbildung der alten Tokens (bis 2026-12-05): `GapTiny` 4 → [Tight], `GapSmall` 8 → [Inner], `ListGap` 12 → [Row],
 * `SectionGap` 16 → [Group], `ScreenPadding` 16 und `BandPaddingH` 20 → [TextEdge], `BandPaddingV` 16 → [Row],
 * Innenrand der Wahl 18/12 → [Row], Innenrand eines Knopfs 20 → [TextEdge], Zeilen der Listen 12/6 → [Inner], Einzug nach der
 * Linie von Lehre und Warnung 14 → [Row].
 */
object AtemSpace {
    /** 4: Titel → Meta, Zeichen ↔ Wort. */
    val Tight = 4.dp

    /** 8: innerhalb einer Gruppe (Wahl ↔ Wahl, Kopf → Inhalt, Zeilen einer Liste oben und unten). */
    val Inner = 8.dp

    /** 16: Zeile ↔ Zeile außerhalb einer Liste, Innenrand von Fläche, Band und Wahl. */
    val Row = 16.dp

    /** 32: Gruppe ↔ Gruppe, über jedem Abschnittskopf ([app.atemkraft.ui.components.v3.SectionHeader]). */
    val Group = 32.dp

    /** 48: Zonen im Raum und auf ruhigen Bildern (Gruß · Figur · Aktionen). */
    val Zone = 48.dp

    /** 20: Textrand links und rechts, überall gleich (Seite, Band, Schicht, Knopf). */
    val TextEdge = 20.dp
}

/**
 * Größen des Designsystems „Atemraum“ (designsystem-v3 §3), Raster 4 dp. Die Tafeln
 * zeichnen 390 px breit; 1 px der Tafel = 1 dp. Ein Größentoken je Leiste (LAYOUT-04). Abstände stehen in [AtemSpace].
 */
object AtemDimens {

    /** Jede Tippfläche: Icon-Knopf, Wahl, Text-Link, Griff (A11Y-05). */
    val MinTouchTarget = 48.dp

    /** Kopfzeile. */
    val HeaderHeight = 56.dp

    /** Tippbares Band über die ganze Zeile, Lasche „Unter der Form“. */
    val BandRowHeight = 64.dp

    /** Knopf (sichtbar = Tippfläche). */
    val ButtonHeight = 48.dp

    /** Knopf über die volle Breite. */
    val ButtonFullHeight = 56.dp

    /** Icon in einem 48-dp-Knopf. */
    val IconDefault = 24.dp

    /** Icon neben einer Beschriftung im Knopf. */
    val IconInButton = 20.dp

    /** Zeichen in der Statuszeile und vor der Warnzeile. */
    val IconMark = 18.dp

    /** Rundes Feld um das Zeichen der App (Vorschau der Erinnerung, RN-34 `.er-app`). */
    val AppMarkField = 32.dp

    /** Linie über dem Band, Trenner. */
    val BorderThin = 1.dp

    /** Rand von Knopf und Wahl. */
    val BorderControl = 1.5.dp

    /** Rand einer gewählten Wahl mit Glut-Rand (Tafel `.au-rand`: Rand 1,5 und 1 innen). */
    val BorderChosen = 2.5.dp

    /** Linie links am Lehre- und Warn-Abschnitt. */
    val BorderLore = 3.dp

    /** Griff der Schicht und der Lasche: Breite. */
    val GripWidth = 40.dp

    /** Griff der Schicht und der Lasche: Höhe. */
    val GripHeight = 4.dp

    /**
     * Griff der Schicht: Breite der Tippfläche „Schließen“ mittig um den Strich (Höhe [MinTouchTarget]). Bis 2026-12-07 lief sie über
     * die ganze Breite, ein Tipp links oben im Blatt schloss es (E2, Eigentümer 2026-12-07); gezogen wird weiter über die ganze Breite.
     */
    val GripTouchWidth = 144.dp

    /** Radius der Schicht oben (wie `extraLarge`). */
    val SheetCornerRadius = 24.dp

    /** Lesebreite: Inhalt auf breiten Fenstern höchstens so breit, mittig. */
    val ContentMaxWidth = 600.dp

    /** Rhythmuskurve in Listen: Breite. */
    val RhythmLineWidth = 48.dp

    /** Rhythmuskurve in Listen: Höhe. */
    val RhythmLineHeight = 28.dp

    /** Strich der Rhythmuskurve. */
    val RhythmLineStroke = 1.5.dp

    /** Zeichen „Tut mir gut“ ◉ als Listenmarke neben dem Namen. */
    val MarkInList = 14.dp

    /** Atemfigur als Ausschnitt der Bühne (Mini-Leiste): Breite. */
    val FormExcerptWidth = 56.dp

    /** Atemfigur als Ausschnitt der Bühne (Mini-Leiste): Höhe. */
    val FormExcerptHeight = 32.dp

    /** Atemfigur klein (5 : 4), etwa in der Einstellung „Atemfigur“: Breite; die Höhe folgt dem Verhältnis. */
    val FormSmallWidth = 80.dp

    /** Rand des Bogens (Glut-Welle „Bogen (bisher)“, nur Prüfstand) auf der Bühne. */
    val FormRimStage = 2.5.dp

    /** Rand des Bogens klein und im Ausschnitt. */
    val FormRimSmall = 2.dp

    /** Gestrichelte Hilfslinien der Mechanik- und Editor-Kurve (nie in der Atemfigur): Strichlänge. */
    val FormDashOn = 4.dp

    /** Gestrichelte Hilfslinien der Mechanik- und Editor-Kurve: Lücke. */
    val FormDashOff = 5.dp

    /** Ablauf-Knopf (Kachel Pause · Wo bin ich? · In die Stille): Mindesthöhe. */
    val FlowTileHeight = 72.dp

    /** Mini-Leiste der laufenden Übung (RN-22): Mindesthöhe. */
    val MiniBarHeight = 72.dp

    /** Tippfläche „Öffnen“ in der Mini-Leiste: Mindesthöhe. */
    val MiniBarOpenHeight = 64.dp

    /** Atemfigur als ruhendes Band über die volle Breite (Nachspüren, RN-5): Höhe. */
    val FormBandHeight = 110.dp

    /** Bühne der Atemfigur höchstens so breit (Raum quer, Tablet): sonst würde sie höher als der Bildschirm. */
    val FormStageMaxWidth = 390.dp

    /** „Beim Atmen dunkel“ (R2): Glutsaum am unteren Rand, so hoch bei voller Lunge (bei leerer ein Drittel davon). */
    val DarkSeamHeight = 56.dp

    /** Fortschritt beim Atmen als Haarlinie am unteren Rand der Bühne (G3, nie auf der Figur): Strich. */
    val ProgressHairline = 2.dp

    /** Bühne im Vollbild mindestens so hoch: Sie schrumpft, damit Phasenwort und Zustand ohne Scrollen sichtbar bleiben. */
    val FormStageMinHeight = 56.dp

    /** Schalter (Tafel `.es-bahn`): Bahn breit. */
    val SwitchTrackWidth = 52.dp

    /** Schalter: Bahn hoch. */
    val SwitchTrackHeight = 32.dp

    /** Schalter: Knopf. */
    val SwitchThumb = 20.dp

    /** Schalter: Abstand des Knopfs zum Rand der Bahn. */
    val SwitchThumbInset = 6.dp

    /** Suchpille (Tafel `.au-suche`, `.su-feld`): Mindesthöhe. */
    val SearchPillHeight = 52.dp

    /** Lupe in der Suchpille. */
    val SearchIcon = 22.dp

    /** Studienlage: ein Punkt (Tafel `.rn-punkte i`, 9 px). */
    val EvidenceDot = 9.dp

    /** Studienlage: drei Punkte mit Abstand 3. */
    val EvidenceDotsWidth = 33.dp

    /** Niedriges Fenster (quer, Splitscreen): darunter gilt das Querformat-Layout (navigation §7, wie `Sizes.CompactHeightMax`). */
    val CompactHeightMax = 480.dp

    /** So weit muss ein Wischen ziehen, bis es als Geste zählt („Unter der Form“ hoch, Mini-Leiste hoch). */
    val SwipeThreshold = 48.dp

    /**
     * Vollbild der Sitzung verkleinern: nach unten wischen, mindestens so weit (sinne §5; deutlicher als ein Versehen). Bis zur
     * UX-Prüfung 2026-12-02 hieß der Wisch „In die Stille“; jetzt verkleinert er wie überall in Android.
     */
    val SwipeDown = 96.dp

    /**
     * Schicht von unten (`AtemSheet`, jede): Weg, ab dem ein Ziehen ohne Schwung beim Loslassen schließt. Strenger als M3 (56 dp):
     * Ein Tipp, der beim Drücken ein Stück nach unten rutscht, schloss das Blatt (Zielgerade 3.0, E1, Eigentümer 2026-12-07). Gemessen
     * (Robolectric, A54-Matrix) rastet langsames Ziehen erst deutlich hinter dem Wert um: 70 dp langsam blieben schon mit 56 dp offen,
     * mit 120 dp auch 150 dp in 300 ms.
     */
    val SheetDragThreshold = 120.dp

    /**
     * Schicht von unten: Tempo (dp je Sekunde), ab dem ein Wischen nach unten schließt. M3 nimmt 125 dp/s, so schloss schon ein
     * Rutscher von 25 dp in 100 ms (≈ 250 dp/s). Ein bewusster Wischer liegt meist über 1000 dp/s, das Nachziehen beim Scrollen bei
     * 100–500 dp/s; Feinwert 600–800 am Gerät (die Log-Zeile des Debug-Builds nennt das Tempo jeder Geste, die schließt).
     */
    val SheetDragVelocity = 800.dp

    /**
     * Schicht von unten: Ab dieser Änderung der Höhe zwischen zwei Bildern gilt sie als Sprung – die Schicht gleitet dann
     * (`AtemSheet`, Paket M, 2026-12-09), und das Debug-Log meldet einen Sprung, der trotzdem bleibt.
     */
    val SheetJump = 8.dp

    /** Dauer (RN-23 `.ns-zahl`): Breite der großen Zahl zwischen − und +, damit die Knöpfe beim Zählen nicht springen. */
    val DurationValueWidth = 168.dp

    /** Wert eines kleinen Steppers (RN-24 `.kv-step output`): Mindestbreite zwischen − und +. */
    val StepperValueWidth = 58.dp

    /** Dauer-Lineal (RN-23 `.ns-lineal`): darunter steht „∞ offen“ unter statt neben ihm. */
    val RulerMinWidth = 200.dp

    /** Dauer-Lineal: Rand bis zur ersten und letzten Marke (mindestens; breite Beschriftung schiebt nach innen). */
    val RulerInset = 14.dp

    /** Dauer-Lineal: Spur und Glut-Anteil. */
    val RulerTrack = 3.dp

    /** Dauer-Lineal: Griff (Radius). */
    val RulerThumbRadius = 10.dp

    /** Dauer-Lineal: Strich bei 1, 15, 30, 45, 60 (ganze Länge). */
    val RulerTickMajor = 18.dp

    /** Dauer-Lineal: Strich je 5 min (ganze Länge). */
    val RulerTickMinor = 10.dp

    /** Dauer-Lineal: Stärke der Striche. */
    val RulerTickStroke = 1.5.dp

    /** Mechanik der Tafel (`taf-kurve`): Höhe der Kurve von leer bis voll. */
    val MechanicsSpan = 52.dp

    /** Mechanik: Abstand leer → Achse, zugleich Länge der Striche an der Achse. */
    val MechanicsAxisGap = 6.dp

    /** Mechanik: Strich der Kurve. */
    val MechanicsStroke = 3.dp

    /** Mechanik: Punkt, der im Takt über die Kurve läuft. */
    val MechanicsDot = 8.dp

    /** Mechanik: offenes Halten gepunktet – Strich. */
    val MechanicsDashOn = 2.dp

    /** Mechanik: offenes Halten gepunktet – Lücke. */
    val MechanicsDashOff = 6.dp

    /** Punkt einer Aufzählung (`.tv-liste`). */
    val BulletSize = 6.dp

    /** Aktionszeile der Tafel (`PlateAction`, „Duplizieren“, `.mt-tun`): Mindesthöhe. */
    val PlateAdjustHeight = 52.dp

    /** Zeile mit Stepper im Blatt „Anpassen“ (`.an-zeile`): Mindesthöhe. */
    val AdjustRowHeight = 56.dp

    /** Wochenpunkt in „Meins“ (Tafel `.rn-pkt`): eine Sitzung, 8 dp, rund. */
    val WeekDot = 8.dp

    /** Tag ohne Übung (Tafel `.rn-pkt-0`): Strich, Breite. */
    val WeekDashWidth = 12.dp

    /** Tag ohne Übung: Strich, Höhe. */
    val WeekDashHeight = 2.dp

    /** Tag ohne Übung: Strich über der Grundlinie, auf Höhe der Punktmitte (Tafel `margin-bottom:3px`). */
    val WeekDashLift = 3.dp

    /** Platz für die Punkte eines Tages (Tafel `.mn-marken`): drei übereinander mit [AtemSpace.Tight]. */
    val WeekMarksHeight = 34.dp

    /** „Vier Wochen“ (Tafel `.mn-wz`): Spalte „vom 18. Nov.“, mindestens. */
    val WeekLabelWidth = 112.dp

    /** „Vier Wochen“: Zeile, mindestens. */
    val WeekRowHeight = 28.dp

    /** Atemkurve des Editors (Tafel RN-27 `.ed-kv`): Abstand der Linien „voll“ und „leer“, die Höhe der Kurve. */
    val CurveSpan = 80.dp

    /** Atemkurve des Editors: kleinster Abstand „voll“–„leer“ (die Geometrie verlangt ihn; der Editor v3 scrollt statt zu stauchen). */
    val CurveSpanMin = 48.dp

    /** Atemkurve des Editors: Griff an einem Phasenende (Tafel `r 7,5`); die Tippfläche ist [MinTouchTarget]. */
    val CurveHandle = 16.dp

    /** Atemkurve des Editors: Schein um den Griff der gewählten Phase (Tafel `r 15`); Beschriftungen halten ihn frei. */
    val CurveHalo = 30.dp

    /** Atemkurve des Editors: Strich der Kurve (Tafel `stroke-width 3`). */
    val CurveStroke = 3.dp

    /** Atemkurve des Editors: der nächste Atemzug hinter dem letzten Griff, gestrichelt (Tafel `stroke-width 2`). */
    val CurveTailStroke = 2.dp

    /** Atemkurve des Editors: Mindestabstand zweier Zahlen an der Zeitleiste (wie 2.11). */
    val CurveLabelMinSpacing = 30.dp

    /** Atemkurve des Editors: feine Striche je Sekunde nur, solange sie so weit auseinander liegen (wie 2.11). */
    val CurveTickMinSpacing = 6.dp

    /** Körperfigur mit Zonen (RN-8 `.kor-fig`, Silhouette viewBox 124 × 196): Breite; die Höhe folgt der Silhouette (300 dp). Keine Atemfigur (KOMP-04). */
    val BodyFigureWidth = 190.dp

    /** Zwerchfell ein/aus im Zonen-Blatt (RN-9 `.ana-fig`, Ausschnitt der Brust): Breite einer der zwei Zeichnungen. */
    val DiaphragmFigureWidth = 148.dp

    /** Figur der Kanäle in der Energetik (RN-10 `.ene-fig`): Breite, die Silhouette in Originalgröße. */
    val ChannelFigureWidth = 124.dp

    /** Figur der fünf *vāyus* in der Yoga-Lehre (RN-38 `.yl-vay-fig`): Breite. */
    val VayuFigureWidth = 150.dp

    /** Kurve der vier Phasen in der Yoga-Lehre (RN-38 `.yl-ph-kurve`): Höhe; die Breite folgt der Spalte. */
    val PhaseCurveHeight = 78.dp

    /** Kleine Büste im Band „Am Körper“ der Tafel (RN-3 `.tv-buste`, viewBox 44 × 56): Breite. */
    val BodyBustWidth = 44.dp

    /** Kleine Büste „Am Körper“: Höhe. */
    val BodyBustHeight = 56.dp
}
