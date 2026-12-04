package app.atemkraft.ui.screenshots

import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.Vayu
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.editor.EditorInitial
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Mittlere Schrift auf 360 dp ([TestMatrix.MID_FONT_CONFIGS]): knapp unter der Schwelle, ab der vor Zeilen nichts mehr steht
 * (1,3, Zeichen vorn noch da, Knöpfe daneben), und genau an ihr (1,5, Knöpfe darunter). Die Breiten-Matrix des
 * [ScreenshotTest] kennt nur 1,0 und 2,0; hier laufen die Seiten, die sich in der Nacht vom 2026-12-03/04 geändert haben,
 * nur durch die Gates (WORTBRUCH, ABGESCHNITTEN, TIPPFLAECHE, ANATOMIE, ÜBERDECKT …), ohne Referenzbild: Yoga-Lehre in
 * Kapiteln und als Blatt, Begriffe, Editor mit ↺ und „Wie beim Öffnen?“, Startpunkt, die Zahlen in Countdown, Atmen, Pause,
 * Stille, Dauerwahl, Logbuch und Uhrzeit.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Fenster groß genug für die hohen Lese-Seiten; gerendert wird nur der Testknoten.
@Config(qualifiers = "w412dp-h8000dp-xhdpi")
class MidFontScaleTest(device: Device, fontScale: Float) : ScreenshotHarness(device, fontScale) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}")
        fun params(): List<Array<Any>> = TestMatrix.MID_FONT_CONFIGS.map { (d, fs) -> arrayOf<Any>(d, fs) }
    }

    @Test
    fun lesen() {
        snap("mittel_lehre") { V3LehreScene(continueLore = YogaLehre.VAYUS) }
        YogaLehre.anchors.filter { it != YogaLehre.VAYUS }.forEach { chapter ->
            snap("mittel_lehre_$chapter") { V3LehreKapitelScene(chapter, expanded = true) }
        }
        snap("mittel_lehre_vayus") { V3LehreKapitelScene(YogaLehre.VAYUS, vayu = Vayu.APANA) }
        snap("mittel_begriffe") { V3BegriffeScene(expanded = true) }
    }

    @Test
    fun editor() {
        snap("mittel_editor_geaendert") { V3EditorScene(V3Editor.changed, plate = true) }
        snap("mittel_editor_zurueckgesetzt") { V3EditorScene(V3Editor.reverted, plate = true) }
    }

    @Test
    fun zahlen() {
        val h = device.heightDp
        snap("mittel_countdown", heightDp = h, running = true) { V3FlowScene(V3Raum.countdown) }
        snap("mittel_atmen_zahlen", heightDp = h, running = true) { V3FlowScene(V3Raum.breathingNumbers) }
        snap("mittel_pause", heightDp = h, running = true) { V3FlowScene(V3Raum.paused) }
        snap("mittel_stille_laeuft", heightDp = h, running = true) { V3FlowScene(V3Stille.running) }
        snap("mittel_stille_pause", heightDp = h, running = true) { V3FlowScene(V3Stille.paused) }
        snap("mittel_stille_einrichten") { V3StilleScene(V3Stille.chosen) }
        snap("mittel_meins") { V3MeinsScene(V3Meins.full) }
        snap("mittel_logbuch") { V3LogbuchScene(V3Meins.logbuch) }
    }

    /** Blätter und Dialoge (Fenster in Gerätegröße, `SHEET_TESTS`): Karte der Lehre, „Wie beim Öffnen?“, Startpunkt, Uhrzeit. */
    @Test
    fun mittelBlaetter() {
        val (w, h) = windowDp
        snap("mittel_lehre_blatt", heightDp = h, widthDp = w, screen = true) { V3LehreBlattScene(LoreIds.FEUER) }
        snap("mittel_editor_wie_beim_oeffnen", heightDp = h, widthDp = w, screen = true) {
            V3EditorScene(V3Editor.changed, plate = true, initial = EditorInitial(revertAsk = true))
        }
        snap("mittel_startpunkt", heightDp = h, widthDp = w, screen = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(startSheet = true)) }
        snap("mittel_uhrzeit", heightDp = h, widthDp = w, screen = true) { V3ErinnerungScene(V3Stimmen.an, timeOpen = true) }
    }
}
