package app.atemkraft.ui

/**
 * Gemeinsame Test-Matrix: Geräte, Schriftgrößen und Robolectric-Qualifier an einer Stelle für
 * ScreenshotTest, RaumMatrixTest und die Interaktionstests. Das SDK (35) steht in
 * `src/test/resources/robolectric.properties`.
 */
object TestMatrix {

    /** Breite × Höhe in dp, wie das Gerät sie der App meldet (Standard-Anzeigegröße). */
    data class Device(val name: String, val widthDp: Int, val heightDp: Int) {
        override fun toString() = name
    }

    /** Kleine Geräte und große Anzeigegröße auf Mittelklasse-Geräten. */
    val COMPACT = Device("kompakt360", 360, 640)

    /** Galaxy A54 (1080 × 2340 px, 450 dpi): das Testgerät des Maintainers. */
    val A54 = Device("a54", 384, 832)

    /** Samsung-Voreinstellung des A54 (Einstellung des Nutzers). */
    const val A54_FONT_SCALE = 1.1f

    /** Größte Android-Schriftgröße (LAYOUT-03). */
    const val MAX_FONT_SCALE = 2.0f

    /** Breiten-Matrix des ScreenshotTest: die schmalste Breite bei Standard- und größter Schrift. */
    val WIDTH_CONFIGS: List<Pair<Device, Float>> = listOf(COMPACT to 1.0f, COMPACT to MAX_FONT_SCALE)

    /**
     * Gerätehöhen im RaumMatrixTest („Stille einrichten“ ohne Scrollen bis Schrift 1,3, bis 3.0 im
     * DeviceFitTest): 360 × 640 bei 1,3 (engster Fall), das A54 bei seiner Voreinstellung 1,1 und bei 1,3.
     */
    val DEVICE_CONFIGS: List<Pair<Device, Float>> = listOf(COMPACT to 1.3f, A54 to A54_FONT_SCALE, A54 to 1.3f)

    /** Das A54 quer gehalten (Breite und Höhe getauscht, Statusleiste vernachlässigt). */
    val A54_LANDSCAPE = Device("a54quer", A54.heightDp, A54.widthDp)

    /** 10-Zoll-Tablet in Standard-Anzeigegröße (z. B. Galaxy Tab A9+, Pixel Tablet). */
    val TABLET = Device("tablet", 800, 1280)

    /** Dasselbe Tablet quer. */
    val TABLET_LANDSCAPE = Device("tabletquer", TABLET.heightDp, TABLET.widthDp)

    /**
     * Matrix der Referenzbilder ([app.atemkraft.ui.screenshots.RaumMatrixTest], A-12, S-07): die
     * Hauptseiten des Atemraums und die laufenden Abläufe auf dem A54 hoch und quer bei seiner
     * Schrift 1,1 und auf dem Tablet hoch und quer bei 1,0.
     */
    val RAUM_CONFIGS: List<Pair<Device, Float>> = listOf(
        A54 to A54_FONT_SCALE,
        A54_LANDSCAPE to A54_FONT_SCALE,
        TABLET to 1.0f,
        TABLET_LANDSCAPE to 1.0f,
    )

    /**
     * Der Raum auf dem A54 (384 dp) bei Schrift 1,0, 1,5 und 2,0 nur mit den Gates, samt `LASCHE-FREI` (Raum Variante b,
     * UX-Prüfung 2026-12-02 Befund 14: vorher stieß die zweite Pillenreihe an die Lasche).
     */
    val RAUM_TAB_CONFIGS: List<Pair<Device, Float>> = listOf(A54 to 1.0f, A54 to 1.5f, A54 to MAX_FONT_SCALE)

    /**
     * Mittlere Schrift auf der schmalsten Breite: knapp unter der Schwelle, ab der vor Zeilen nichts mehr steht (1,3), und
     * genau an ihr (1,5); die Breiten-Matrix prüft nur 1,0 und 2,0 ([app.atemkraft.ui.screenshots.MidFontScaleTest], 2026-12-04).
     */
    val MID_FONT_CONFIGS: List<Pair<Device, Float>> = listOf(COMPACT to 1.3f, COMPACT to 1.5f)

    /** Alle Fälle des RaumMatrixTest: die Referenz-Geräte, die Gerätehöhen und der Raum bei 384 dp, jeder Fall einmal. */
    val RAUM_MATRIX: List<Pair<Device, Float>> = (RAUM_CONFIGS + DEVICE_CONFIGS + RAUM_TAB_CONFIGS).distinct()

    /** Fenster des A54 für Interaktionstests, in xxhdpi wie das Gerät. */
    const val A54_QUALIFIERS = "w384dp-h832dp-xxhdpi"

    /** Kleines Telefon (360 × 640) für Interaktionstests, in denen erst ein kleines Fenster scrollt (Zonen-Blatt). */
    const val SMALL_QUALIFIERS = "w360dp-h640dp-xxhdpi"
}
