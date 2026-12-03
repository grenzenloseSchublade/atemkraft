package app.atemkraft.ui.screenshots

import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Gerätegrößen des Atemraums ([TestMatrix.RAUM_MATRIX]) mit allen Gates des [ScreenshotHarness]:
 *
 * - **Referenzbilder** (A-12, S-07): die Hauptseiten – Raum mit „Zuletzt“, „Alle Übungen“, Meins und Wissen – und
 *   die laufenden Abläufe Atmen und Stille, je in Gerätegröße auf [TestMatrix.RAUM_CONFIGS] (A54 hoch und quer bei
 *   1,1, Tablet hoch und quer bei 1,0), zusammen 24 Bilder. Jedes liegt im Repo (`app/src/test/screenshots/`), und
 *   `scripts/check.sh` vergleicht es pixelgenau – so fällt auch eine rein optische Änderung auf. Gewollte
 *   Änderungen: `rm -rf app/src/test/screenshots && scripts/build.sh recordRoborazziDebug` und die neuen Bilder
 *   mitcommitten (STYLEGUIDE §13.1).
 * - **Engstes Gerät:** dieselben sechs Zustände auf 360 × 640 bei Schrift 1,3, nur durch die Gates (kein Bild im Repo).
 * - **Raum bei 384 dp** ([TestMatrix.RAUM_TAB_CONFIGS]): Schrift 1,0, 1,5 und 2,0 durch die Gates samt `LASCHE-FREI`.
 * - **„Stille einrichten“ ohne Scrollen** ([TestMatrix.DEVICE_CONFIGS], LAYOUT-08): „Klang & Stimme“ und der Knopf
 *   stehen fest unten, die Form nimmt, was bleibt; auf dem A54 scrollt die Seite bis Schrift 1,3 nicht, auf 360 × 640
 *   bei 1,3 darf die Dauer darüber scrollen.
 *
 * Löst den `TabMatrixTest` (Tab-Startseiten, Sitzung, Meditation) und den `DeviceFitTest` von 2.11 ab (Phase 5,
 * P5-4 und P5-5). Bewusst nur Grundzustände in Gerätegröße: Die hohen Listenbilder der Breiten-Matrix wären als
 * Referenz rund 30 MB und änderten sich mit jedem Inhaltstext.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Fenster breit genug für das Tablet quer; gerendert wird nur der Testknoten.
@Config(qualifiers = "w1280dp-h1280dp-xhdpi")
class RaumMatrixTest(device: Device, fontScale: Float) : ScreenshotHarness(device, fontScale) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}")
        fun params(): List<Array<Any>> = TestMatrix.RAUM_MATRIX.map { (d, fs) -> arrayOf<Any>(d, fs) }
    }

    private val config get() = device to fontScale

    /** Referenzbild auf [TestMatrix.RAUM_CONFIGS], sonst nur die Gates. */
    private val reference get() = config in TestMatrix.RAUM_CONFIGS

    /** Die Hauptseiten und Abläufe laufen auf den Referenz-Geräten und dem engsten Gerät. */
    private fun mainStates() = assumeTrue(reference || device == TestMatrix.COMPACT)

    @Test
    fun seiten() {
        mainStates()
        val h = device.heightDp
        snap("raum", heightDp = h, reference = reference) { V3RaumScene(V3Raum.withQuick) }
        snap("alle_uebungen", heightDp = h, reference = reference) { V3UebungenScene(V3Uebungen.all) }
        snap("meins", heightDp = h, reference = reference) { V3MeinsScene(V3Meins.full) }
        snap("wissen", heightDp = h, reference = reference) { V3WissenScene() }
    }

    /**
     * Raum Variante b auf 384 dp bei Schrift 1,0, 1,5 und 2,0 ([TestMatrix.RAUM_TAB_CONFIGS]), ohne und mit „Zuletzt“ und minimiert,
     * nur durch die Gates: `LASCHE-FREI` (nichts stößt an die Lasche), bei 1,0 scrollt er nicht (`noScroll`), kein Wort bricht.
     */
    @Test
    fun raumLasche() {
        assumeTrue(config in TestMatrix.RAUM_TAB_CONFIGS)
        val h = device.heightDp
        snap("raum_lasche_erst", heightDp = h, noScroll = fontScale <= 1.0f) { V3RaumScene(V3Raum.evening) }
        snap("raum_lasche_zuletzt", heightDp = h, noScroll = fontScale <= 1.0f) { V3RaumScene(V3Raum.withQuick) }
        snap("raum_lasche_minimiert", heightDp = h) { V3RaumScene(V3Raum.withQuick, minimized = true) }
    }

    @Test
    fun ablaeufe() {
        mainStates()
        val h = device.heightDp
        snap("atmen_laeuft", heightDp = h, running = true, reference = reference) { V3FlowScene(V3Raum.breathing) }
        snap("stille_laeuft", heightDp = h, running = true, reference = reference) { V3FlowScene(V3Stille.running) }
    }

    @Test
    fun stilleEinrichten() {
        assumeTrue(config in TestMatrix.DEVICE_CONFIGS)
        snap("v3_stille_einrichten_geraet", heightDp = device.heightDp, noScroll = device != TestMatrix.COMPACT) {
            V3StilleScene(V3Stille.chosen)
        }
    }
}
