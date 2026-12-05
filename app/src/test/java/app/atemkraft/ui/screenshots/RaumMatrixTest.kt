package app.atemkraft.ui.screenshots

import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Gerätegrößen des Atemraums ([TestMatrix.GERAETE]) mit allen Gates des [ScreenshotHarness], je Gerät in seiner echten Größe:
 *
 * - **Hauptseiten und Abläufe:** Raum mit „Zuletzt“, „Alle Übungen“, Meins, Wissen, Atmen und Stille auf dem A54 hoch und quer
 *   bei seiner Schrift 1,1, auf dem Tablet hoch und quer bei 1,0 und auf 360 × 640 bei 1,3 (engster Fall).
 * - **Raum bei 384 dp** (Schrift 1,0, 1,5 und 2,0): ohne und mit „Zuletzt“ und minimiert, samt `LASCHE-FREI` (UX-Prüfung
 *   2026-12-02, Befund 14: vorher stieß die zweite Pillenreihe an die Lasche).
 * - **Erstes Bild ohne Scrollen** (Entscheid des Eigentümers 2026-12-05, LAYOUT-08): Raum, Atmen und die laufende Stille scrollen
 *   bis Schrift 1,3 auf keinem Gerät der Matrix hochkant (360 × 640 bis Tablet); erst ab 1,5 dürfen sie, abgeschnitten wird
 *   nie. Quer gilt SEITE-03.
 * - **„Stille einrichten“ ohne Scrollen** (LAYOUT-08): „Klang & Stimme“ und der Knopf stehen fest unten, die Form nimmt, was
 *   bleibt; auf dem A54 scrollt die Seite bis Schrift 1,3 nicht, auf 360 × 640 bei 1,3 darf die Dauer darüber scrollen.
 *
 * Referenzbilder im Repo gibt es seit dem 2026-12-05 nicht mehr (Eigentümer): Sie wurden ohne Ansehen neu aufgenommen und
 * brachen bei jeder Figur- oder Skia-Änderung. Optische Änderungen ohne Gate fallen bei der Abnahme am Gerät auf.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Fenster breit genug für das Tablet quer; gerendert wird nur der Testknoten.
@Config(qualifiers = "w1280dp-h1280dp-xhdpi")
class RaumMatrixTest(device: Device, fontScale: Float) : ScreenshotHarness(device, fontScale) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}")
        fun params(): List<Array<Any>> = TestMatrix.GERAETE.map { (d, fs) -> arrayOf<Any>(d, fs) }
    }

    /** Seiten, die noch scrollen, bis das Seiten-Paket sie umbaut (Szene@Lauf); nur streichen ([ScreenshotHarness.pendingDesign]). */
    override val pendingDesign: Map<String, Set<String>> = mapOf(
        "SCROLLT" to setOf("raum@kompakt360_fs130"),
    )

    @Test
    fun geraetegroessen() {
        val h = device.heightDp
        val a54 = device == TestMatrix.A54
        // Hochkant ohne Scrollen bis Schrift 1,3; quer gilt SEITE-03 (der Inhalt scrollt, mindestens 120 dp sichtbar).
        val upright = device.widthDp < device.heightDp
        if (!a54 || fontScale == TestMatrix.A54_FONT_SCALE) {
            snap("raum", heightDp = h, noScroll = upright) { V3RaumScene(V3Raum.withQuick) }
            snap("alle_uebungen", heightDp = h) { V3UebungenScene(V3Uebungen.all) }
            snap("meins", heightDp = h) { V3MeinsScene(V3Meins.full) }
            snap("wissen", heightDp = h) { V3WissenScene() }
            snap("atmen_laeuft", heightDp = h, running = true, noScroll = upright) { V3FlowScene(V3Raum.breathing) }
            snap("stille_laeuft", heightDp = h, running = true, noScroll = upright) { V3FlowScene(V3Stille.running) }
        }
        if (a54 && fontScale in TestMatrix.RAUM_TAB_FONT_SCALES) {
            snap("raum_lasche_erst", heightDp = h, noScroll = true) { V3RaumScene(V3Raum.evening) }
            snap("raum_lasche_zuletzt", heightDp = h, noScroll = true) { V3RaumScene(V3Raum.withQuick) }
            snap("raum_lasche_minimiert", heightDp = h) { V3RaumScene(V3Raum.withQuick, minimized = true) }
        }
        if (device == TestMatrix.COMPACT || (a54 && fontScale in setOf(TestMatrix.A54_FONT_SCALE, 1.3f))) {
            snap("v3_stille_einrichten_geraet", heightDp = h, noScroll = device != TestMatrix.COMPACT) { V3StilleScene(V3Stille.chosen) }
        }
    }
}
