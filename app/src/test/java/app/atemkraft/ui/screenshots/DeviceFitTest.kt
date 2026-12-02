package app.atemkraft.ui.screenshots

import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * „Stille einrichten“ in Gerätehöhe ([TestMatrix.DEVICE_CONFIGS]): scrollt auf dem A54 bis Schrift 1,3
 * nicht (LAYOUT-08). Die Fälle von 2.11 (Muster-Editor mit `KOMPAKT_FEHLT`, MUSTER-10, und der
 * Meditations-Tab mit `RING`) sind mit ihren Seiten entfallen (Phase 5, P5-4); den Editor von 3.0 prüfen
 * `ScreenshotTest` (`v3_editor_*`) und `RaumNavigationTest`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h8000dp-xhdpi")
class DeviceFitTest(device: Device, fontScale: Float) : ScreenshotHarness(device, fontScale) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}")
        fun params(): List<Array<Any>> = TestMatrix.DEVICE_CONFIGS.map { (d, fs) -> arrayOf<Any>(d, fs) }
    }

    /**
     * „Stille einrichten“ (RN-23) in Gerätehöhe: „Klang & Stimme“ und der Knopf stehen
     * immer fest unten, die Form nimmt, was bleibt. Auf dem A54 scrollt die Seite bis Schrift 1,3 nicht
     * (LAYOUT-08 wie der Meditations-Tab von 2.11); auf 360 × 640 bei 1,3 scrollt die Dauer darüber (offen, im
     * Bericht), bei 1,0 nicht (ScreenshotTest).
     */
    @Test
    fun v3StilleEinrichten() = snap("v3_stille_einrichten_geraet", heightDp = device.heightDp, noScroll = device != TestMatrix.COMPACT) {
        V3StilleScene(V3Stille.chosen)
    }
}
