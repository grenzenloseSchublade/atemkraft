package app.atemkraft.ui.theme.v3

import androidx.compose.ui.graphics.Color

/**
 * Farben des Designsystems „Atemraum“ (Look D, `docs/konzept/designsystem-v3.md` §1.1): ein dunkles Schema, **eine** Akzentfarbe (Glut), feste Textstufen statt Alpha. Die
 * Kontrastwerte der Tabelle rechnet `ThemeV3ContrastTest` nach; ändert sich ein Wert hier, ändert
 * sich die Tabelle im selben Commit.
 */
object AtemColors {
    /** Grund jeder Seite (`background`, `surface`). */
    val Night = Color(0xFF0C0A0E)

    /** Grund beim Atmen und in der Stille, „Beim Atmen dunkel“ (`surfaceContainerLowest`, `scrim`). */
    val Black = Color(0xFF050406)

    /**
     * Die eine Fläche (Entscheid des Eigentümers 2026-12-05: Flächen nur mit ≥ 1,3:1 gegen den Grund, sonst entfallen sie;
     * vorher 1,08:1 und unsichtbar): Schicht, Dialog, Mini-Leiste, Lasche „Unter der Form“, Band mit Fläche und die leise
     * Fläche von Wahl und Zweitknopf (`surfaceContainer`). Nie Fläche in Fläche: Auf ihr ist die leise Fläche die Nacht
     * (`quietFill`). Bis 2026-12-05 gab es zwei Stufen (#17141B, #211D26).
     */
    val Surface1 = Color(0xFF2A2530)

    /** Linie über jedem Band, Trenner; dekorativ (`outlineVariant`). */
    val Line = Color(0xFF3A3442)

    /** Rand von Eingabefeldern und Schalter aus (`outline`, ≥ 3:1 auch auf [Surface1]); Knöpfe und Wahlen haben keinen Rand mehr. */
    val Edge = Color(0xFF7A7182)

    /** Text, alle Köpfe (`onBackground`, `onSurface`). */
    val Text = Color(0xFFF2ECE4)

    /** Leiser Text, Metazeile, Icons im Kopf (`onSurfaceVariant`). */
    val Text2 = Color(0xFFB8AFA6)

    /** Leisester Text: Label, Statuszeile, Quelle, Griff, Chevron. */
    val Text3 = Color(0xFF958C83)

    /** Glut, die einzige Akzentfarbe: Hauptaktion, gewählte Wahl, Atemfigur, Fokusrahmen (`primary`). */
    val Ember = Color(0xFFF5B27A)

    /** Text und Icon auf Glut und auf Warnung (`onPrimary`, `onError`). */
    val OnEmber = Color(0xFF1A0F08)

    /**
     * Glutlicht: das Antipp-Licht auf einer Glut-Fläche (`TapLight.AreaOnEmber`, `PillOnEmber`; Paket T 2026-12-09) – Glut über Glut
     * hellte nicht auf. Nur als Licht über Glut, nie als Fläche oder Text.
     */
    val EmberLight = Color(0xFFFFEEDD)

    /** Warnung und Fehler, nie Glut, immer Zeichen und Wort (`error`, entschieden 2026-12-01). */
    val Caution = Color(0xFFFF6B8B)

    /** Studienlage „gut belegt“ (drei Punkte). */
    val EvidenceGood = Color(0xFF8EDBAE)

    /** Studienlage „in Studien geprüft“ (zwei Punkte). */
    val EvidenceTested = Color(0xFF9DC7F5)

    /** Studienlage „kaum untersucht“ (ein Punkt). */
    val EvidenceLittle = Color(0xFFD8CBB4)

    /** Yoga-Lehre und Energetik, nur mit Raute, nie Studienfarbe. */
    val Lore = Color(0xFFD9B8F2)

    /** Atemfigur in der Stille (entsättigt). */
    val Still = Color(0xFFC9BFB4)

    // Figur-Töne: nur in den Atemfiguren (Glut-Welle, Glutkugel, Lichtkiesel, Stift der Kurve), ohne Bedeutung und ohne Kontrastpflicht.

    /** Hellster Ton: Kern der Glutkugel und Licht über ihr, Lichtkiesel, Stift der Kurve. */
    val FigureLight = Color(0xFFFFEEDD) // dekorativ: Atemfigur

    /** Kern des Lichtkiesels, Mitte des Verlaufs; Mitte der warmen, vollen Glutkugel. */
    val FigureCoreMid = Color(0xFFF7BC8A) // dekorativ: Atemfigur

    /** Kern des Lichtkiesels, Rand des Verlaufs. */
    val FigureCoreEdge = Color(0xFFD98A5C) // dekorativ: Atemfigur

    /** Mittlerer Kiesel, Mitte des Verlaufs; die kühle, leere Glut-Welle und die abkühlende Glutkugel. */
    val FigureMantleMid = Color(0xFFC47A52) // dekorativ: Atemfigur

    /** Mittlerer Kiesel, Rand des Verlaufs. */
    val FigureMantleEdge = Color(0xFF5A3222) // dekorativ: Atemfigur
}

/**
 * Die einzigen Alpha-Werte (FARBE-02 v3): Scrim, Lehre-Schicht, die Atemfigur und die Körperfiguren des Atlas. Text trägt nie
 * Alpha; dafür gibt es die Stufen [AtemColors.Text], [AtemColors.Text2], [AtemColors.Text3].
 */
object AtemAlpha {
    /** Scrim unter einer Schicht: Schwarz 0,66 über dem Raum. */
    val Scrim = 0.66f

    /** Lehre-Schicht im Körper (Lore über Nacht). */
    val LoreLayer = 0.13f

    /**
     * Antipp-Licht (Eigentümer 2026-12-09, Paket T, `TapLight`): so stark hellt die Glut die gedrückte Fläche auf – „Aufhellen“
     * (`BlendMode.Screen`), damit es auf Nacht, leiser Fläche und Glut gleich warm wirkt (Fläche 1,3–1,5:1 heller). Text und Text2
     * bleiben darauf ≥ 4,5:1; nur die Warnung auf leiser Fläche sinkt für die Dauer des Tipps auf 4,2:1 (`ThemeV3ContrastTest`).
     */
    val TapPress = 0.16f

    /**
     * Antipp-Licht bei Fokus über Tastatur oder Schalter (kein Tippen): leiser als [TapPress], steht, solange der Fokus bleibt –
     * deshalb hält es für jedes Wort 4,5:1, auch für die Warnung.
     */
    val TapFocus = 0.1f

    /** Glut-Welle: Füllung innen am Rand (Verlauf 0 → [FormFillMid] → [FormFillRim]). */
    val FormFillMid = 0.14f

    /** Glut-Welle: Füllung direkt am Rand. */
    val FormFillRim = 0.42f

    /** Glut-Welle: Schein außen am Rand. */
    val FormHalo = 0.18f

    /** Glut-Welle (tragender Bogen): so hell glüht der Bogen bei leerer Lunge, als Anteil von voll – die Ruhelage glimmt dunkel. */
    val ArcRest = 0.6f

    /** Glut-Welle: so viel heller wird der Bogen beim Aufleuchten des Seufzer-Nachatmens (Regel 7: höchstens 10 %). */
    val ArcFlash = 0.1f

    /** Glut-Welle: so hell leuchtet der Rand beim Aufleuchten des Nachatmens auf (weich, auf dem Gipfel des Schwalls). */
    val ArcFlashRim = 0.35f

    /** Glut-Welle: so viel Schein legt das Glimmen beim Halten auf seinem Gipfel dazu (bei voller Lunge; leer weniger). */
    val ArcGlimmer = 0.9f

    /** Glut-Welle: so viel Schein legt der Vorschein in den letzten 200 ms einer Phase dazu (Prüfstand, ab Werk aus). */
    val ArcPre = 0.5f

    /** Glutkugel: Schein am Rand der Scheibe bei voller Lunge; bei leerer ein Drittel davon (wächst mit, bis die Bühne endet). */
    val DiscHalo = 0.3f

    /** Glutkugel: Licht bei leerer Lunge (der Kern glimmt); voll leuchtet sie ganz. */
    val DiscEmpty = 0.55f

    /** Glutkugel: Deckung am Rand (radialer Verlauf von der Mitte, wie der Kreis von 2.x). */
    val DiscEdge = 0.5f

    /** Glutkugel: der glimmende Kern in der Mitte, immer gleich groß – dort kommt das Ausatmen zur Ruhe. */
    val DiscCore = 0.4f

    /** Glutkugel: so hell legt sich das Licht des Nachatmens, der Ankündigung und des Glimmens beim Halten über die Scheibe. */
    val DiscBloom = 0.45f

    /** Nachatmen (G8): so hell leuchtet der Rand am Anfang des zweiten Hubs auf und klingt dann ab. */
    val FormAccent = 0.8f

    /** Vorankündigung (G8): so hell wird der Rand bis zum Ende der letzten Sekunde einer Phase (seit 2026-12-07 nur „wie bisher“). */
    val FormAnnounce = 0.5f

    /**
     * Ankündigung an der Umkehr (Zielgerade 3.0, W4, E6): so hell wird der Rand genau am Wechsel, auf dem Gipfel des Fensters, das
     * 1 s vorher anschwillt und 1 s nachher abklingt – leiser als [FormAnnounce], weil es doppelt so lange steht.
     */
    val FormTurn = 0.38f

    /** Halten „Glimmen“ (G8): Höchstwert des langsamen Glimmens. */
    val FormHoldGlow = 0.45f

    /**
     * „Sammeln + Lehnen“ (nur Prüfstand, Eigentümer 2026-12-09): so viel heller wird der Rand, während sich das Licht vor dem Lehnen
     * zusammenzieht – kaum merklich, weit unter der Ankündigung einer Umkehr ([FormTurn]).
     */
    val HoldGather = 0.12f

    /** Glut-Welle in der Stille: Füllung halb. */
    val FormStillFill = 0.5f

    /**
     * Ziel-Schein (Eigentümer 2026-12-05): so hell glimmt der weiche Schein dort, wo die laufende Phase endet, auf seinem Gipfel –
     * leise (Vorgabe), mittel, deutlich; der Prüfstand wählt. Beim Ankommen geht er um [AimArrive] auf. Nie ein Strich.
     */
    val AimQuiet = 0.14f

    /** Ziel-Schein mittel (Prüfstand). */
    val AimMedium = 0.2f

    /** Ziel-Schein deutlich (Prüfstand). */
    val AimClear = 0.28f

    /** Ziel-Schein: so viel heller geht er auf, wenn die Figur in ihn hineinwächst (Anteil seiner Stärke, kein Blitz). */
    val AimArrive = 0.5f

    /**
     * Vorlauf (Zielgerade 3.0, W3-B, E11): So weit (Anteil seiner Stärke) glimmt das Ziel nach einer Umkehr schon vor ihr an; danach
     * wächst es von hier weiter, statt aus dem Dunkel aufzutauchen.
     */
    val AimLead = 0.3f

    /** Lichtkiesel: Schein innen. */
    val PebbleHaloInner = 0.34f

    /** Lichtkiesel: Schein zur Mitte des Verlaufs. */
    val PebbleHaloMid = 0.1f

    /** Lichtkiesel: mittlerer Kiesel. */
    val PebbleMantle = 0.75f

    /** Kurve mit Stift: Spur des ganzen Atemzugs. */
    val CurveTrack = 0.28f

    /** Kurve mit Stift: Schein um den Lichtpunkt. */
    val CurveDotHalo = 0.25f

    /** „Beim Atmen dunkel“ (R2): so hell glimmt der Glutsaum am unteren Rand bei voller Lunge (bei leerer ein Drittel davon). */
    val DarkSeam = 0.5f

    /** Atemfigur im Countdown (Tafel RN-18 `.cd-figur`: 0,8). */
    val FormCountdown = 0.8f

    /** Atemfigur in der Pause (Tafel RN-45c `.pa-figur`: 0,45). */
    val FormPaused = 0.45f

    /** Entsättigung der Figur in der Stille (Sättigung 0,25). */
    val StillSaturation = 0.25f

    /** Atemkurve des Editors: Fläche über der gewählten Phase (Tafel RN-27 `fill-opacity .08`). */
    val CurveSelection = 0.08f

    /** Atemkurve des Editors: Schein um den Griff der gewählten Phase (Tafel `fill-opacity .22`). */
    val CurveHandleHalo = 0.22f

    /** Atemkurve des Editors: der nächste Atemzug hinter dem letzten Griff (Tafel `stroke-opacity .35`). */
    val CurveTail = 0.35f

    /** Körperfigur des Atlas (RN-8, RN-9): Umriss in `Still` (Tafel `stroke-opacity .8`). Keine Atemfigur (KOMP-04). */
    val FigureOutline = 0.8f

    /** Körperfigur: leise Linien – Luftröhre, ungewähltes Zwerchfell, Lunge (RN-9), Umriss der Energetik (Tafel `.55`). */
    val FigureLine = 0.55f

    /** Körperfigur: leisester Hinweis, die Bauchlinie ungewählt (Tafel `.45`). */
    val FigureFaint = 0.45f

    /** Körperfigur: Mitte des Zonen-Scheins in Glut (Tafel `stop-opacity .26`, läuft nach außen auf 0). */
    val FigureGlow = 0.26f

    /** Körperfigur: Fläche der Lunge im Zwerchfell-Paar (RN-9, Tafel `fill-opacity .16`). */
    val FigureFill = 0.16f

    /** Zone in der kleinen Büste „Am Körper“ der Tafel (RN-3 `.tv-buste`, Glut `.3`). */
    val FigureZone = 0.3f

    /** Rand des Lehre-Kastens der Energetik (RN-10 `.ene-hinweis`, Lore 0,45). */
    val LoreEdge = 0.45f

    /** Figur der *vāyus* (RN-38): Aura um die Silhouette, gestrichelt in `Lore` (Tafel `stroke-opacity .42`). */
    val FigureAura = 0.42f

    /** Figur der *vāyus*: Ort des gewählten *vāyu* in `Lore` (Tafel `fill-opacity .34`); die übrigen [LoreLayer]. */
    val FigurePlace = 0.34f
}
