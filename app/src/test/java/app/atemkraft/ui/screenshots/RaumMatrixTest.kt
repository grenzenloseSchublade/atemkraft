package app.atemkraft.ui.screenshots

import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Referenzbilder (A-12) und Tablet/Querformat (S-07): die Hauptseiten des Atemraums – Raum mit
 * „Zuletzt“, „Alle Übungen“, Meins und Wissen – und die laufenden Abläufe Atmen und Stille, je in
 * Gerätegröße auf [TestMatrix.RAUM_CONFIGS] (A54 hoch und quer, Tablet hoch und quer). Alle Gates des
 * [ScreenshotHarness] laufen mit; dazu ist jedes Bild ein Referenzbild im Repo
 * (`app/src/test/screenshots/`), das `scripts/check.sh` pixelgenau vergleicht – so fällt auch eine
 * rein optische Änderung auf. Gewollte Änderungen: `scripts/build.sh recordRoborazziDebug` und die
 * neuen Bilder mitcommitten (STYLEGUIDE §13.1).
 *
 * Löst den `TabMatrixTest` von 2.11 ab (vier Tab-Startseiten, Sitzung und Meditation), der mit den
 * Seiten von 2.11 entfallen ist (Phase 5, P5-4). Bewusst nur Grundzustände in Gerätegröße: Die hohen
 * Listenbilder der Breiten-Matrix wären als Referenz rund 30 MB und änderten sich mit jedem Inhaltstext.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Fenster breit genug für das Tablet quer; gerendert wird nur der Testknoten.
@Config(qualifiers = "w1280dp-h1280dp-xhdpi")
class RaumMatrixTest(device: Device, fontScale: Float) : ScreenshotHarness(device, fontScale) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}")
        fun params(): List<Array<Any>> = TestMatrix.RAUM_CONFIGS.map { (d, fs) -> arrayOf<Any>(d, fs) }
    }

    @Test
    fun seiten() {
        val h = device.heightDp
        snap("raum", heightDp = h, reference = true) { V3RaumScene(V3Raum.withQuick) }
        snap("alle_uebungen", heightDp = h, reference = true) { V3UebungenScene(V3Uebungen.all) }
        snap("meins", heightDp = h, reference = true) { V3MeinsScene(V3Meins.full) }
        snap("wissen", heightDp = h, reference = true) { V3WissenScene() }
    }

    @Test
    fun ablaeufe() {
        val h = device.heightDp
        snap("atmen_laeuft", heightDp = h, running = true, reference = true) { V3FlowScene(V3Raum.breathing) }
        snap("stille_laeuft", heightDp = h, running = true, reference = true) { V3FlowScene(V3Stille.running) }
    }
}
