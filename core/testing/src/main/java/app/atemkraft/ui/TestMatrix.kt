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

    /** Das A54 quer gehalten (Breite und Höhe getauscht, Statusleiste vernachlässigt). */
    val A54_LANDSCAPE = Device("a54quer", A54.heightDp, A54.widthDp)

    /** 10-Zoll-Tablet in Standard-Anzeigegröße (z. B. Galaxy Tab A9+, Pixel Tablet). */
    val TABLET = Device("tablet", 800, 1280)

    /** Dasselbe Tablet quer. */
    val TABLET_LANDSCAPE = Device("tabletquer", TABLET.heightDp, TABLET.widthDp)

    /** Schriftgrößen des Raums bei 384 dp (`LASCHE-FREI`, Raum Variante b, UX-Prüfung 2026-12-02 Befund 14). */
    val RAUM_TAB_FONT_SCALES: Set<Float> = setOf(1.0f, 1.5f, MAX_FONT_SCALE)

    /**
     * Gerätegrößen des [app.atemkraft.ui.screenshots.RaumMatrixTest], jeder Fall einmal: das A54 hoch bei seiner Voreinstellung
     * 1,1, bei 1,3 („Stille einrichten“ ohne Scrollen) und bei [RAUM_TAB_FONT_SCALES], das A54 quer bei 1,1, das Tablet hoch und quer
     * bei 1,0 und 360 × 640 bei 1,3 (engster Fall). Den Szenen-Katalog auf 360 dp führt der ScreenshotTest selbst.
     */
    val GERAETE: List<Pair<Device, Float>> = (
        listOf(A54 to A54_FONT_SCALE, A54 to 1.3f, A54_LANDSCAPE to A54_FONT_SCALE, TABLET to 1.0f, TABLET_LANDSCAPE to 1.0f, COMPACT to 1.3f) +
            RAUM_TAB_FONT_SCALES.map { A54 to it }
        ).distinct()

    /** Fenster des A54 für Interaktionstests, in xxhdpi wie das Gerät. */
    const val A54_QUALIFIERS = "w384dp-h832dp-xxhdpi"

    /** Kleines Telefon (360 × 640) für Interaktionstests, in denen erst ein kleines Fenster scrollt (Zonen-Blatt). */
    const val SMALL_QUALIFIERS = "w360dp-h640dp-xxhdpi"
}
