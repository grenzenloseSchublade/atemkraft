package app.atemkraft.ui.screenshots

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.breathRhythm
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.formStateAt
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemraumTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Werkzeug **Lichtmessung** der Atemfigur (Zielgerade 3.0, P0), **kein Gate**: Es prüft nichts und läuft nur auf Wunsch
 * (`app/build.gradle.kts` schließt die Klasse sonst aus, auch in `scripts/check.sh`):
 *
 *     scripts/build.sh :app:testDebugUnitTest --tests '*LichtMessungTest' -PlichtMessung          # nur Zahlen
 *     scripts/build.sh :app:testDebugUnitTest --tests '*LichtMessungTest' -PlichtMessung=bilder   # dazu jedes Bild
 *
 * Glut-Welle und Glutkugel atmen je einen Atemzug von Resonanz (4 ein, 6 aus), 4-7-8, Seufzer und Viloma I, so wie Raum und
 * Vorschau sie zeigen (`BreathRhythm.formStateAt`, dieselbe Rechnung je Bild wie im Ablauf). Alle 100 ms entsteht ein Bild auf
 * 390 × 220 dp (xxhdpi, 1170 × 660 px, wie die Messung vom 2026-12-07); daraus die mittlere Helligkeit (Luma 0–255, je dp) im ganzen
 * Bild und an beiden Zielen: Glut-Welle ein Feld über dem vollen Scheitel und eines knapp über der Ruhelage, Glutkugel der Ring
 * des vollen Hofs und der Kern. Gemessen wird der größte Sprung je 100 ms, über den ganzen Atemzug und im Fenster ±1 s um jeden
 * Wechsel. Zielwert der Übergänge: unter 1,5 je 100 ms am Ziel „voll“ der Glut-Welle (am 2026-12-07: 4,5).
 *
 * Ausgabe in `app/build/outputs/lichtmessung/`: `licht_<figur>_<übung>.tsv` (je Bild t, Phase, die drei Werte), `licht.tsv`
 * (Übersicht), mit `bilder` die Bilder `bilder_<figur>_<übung>/tNNNNN.png`. Vorher und nachher mit demselben Werkzeug messen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h800dp-xxhdpi")
class LichtMessungTest {

    @get:Rule
    val compose = createComposeRule()

    private class Figur(val name: String, val style: BreathFormStyle)

    @Test
    fun messen() {
        val out = File(System.getProperty(OUT_PROPERTY) ?: DEFAULT_OUT).apply { mkdirs() }
        val withImages = System.getProperty(IMAGES_PROPERTY) == "true"
        var state by mutableStateOf(BreathFormState(fraction = 0f))
        var style by mutableStateOf(BreathFormStyle.EMBER_WAVE)
        compose.setContent {
            AtemraumTheme {
                Box(Modifier.requiredSize(STAGE_W_DP.dp, STAGE_H_DP.dp).background(AtemColors.Night).testTag(TAG)) {
                    // Je Figur ein neuer Rahmen: Der träge Schein der Glut-Welle beginnt dann von vorn.
                    key(style) { BreathForm(style, { state }) }
                }
            }
        }
        val summary = StringBuilder("figur\tuebung\twert\tgroesster_sprung\tbei_ms\tam_wechsel\tbei_ms\n")
        for (figur in FIGUREN) {
            style = figur.style
            for (id in UEBUNGEN) {
                val rhythm = requireNotNull(BuiltInExercises.all.first { it.id == id }.breathRhythm()) { "$id hat keinen Atemzug" }
                val frames = File(out, "bilder_${figur.name}_$id").takeIf { withImages }?.apply { mkdirs() }
                val rows = mutableListOf<Row>()
                var t = 0L
                while (t <= rhythm.cycleMillis) {
                    state = rhythm.formStateAt(t)
                    val bitmap = compose.onNodeWithTag(TAG).captureToImage().asAndroidBitmap()
                    frames?.let { dir -> File(dir, "t%05d.png".format(t)).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
                    rows += measure(figur, t, state.phase?.name ?: "-", Luma(bitmap))
                    t += STEP_MS
                }
                File(out, "licht_${figur.name}_$id.tsv").writeText(
                    "t\tphase\tgesamt\tziel_voll\tziel_leer\n" +
                        rows.joinToString("") { "%d\t%s\t%.2f\t%.2f\t%.2f\n".format(it.t, it.phase, it.values[0], it.values[1], it.values[2]) },
                )
                // Wechsel: wo die Phase zwischen zwei Bildern eine andere ist; dazu der Anfang (Übergang vom Ende des Atemzugs davor).
                val switches = listOf(0L) + rows.zipWithNext().filter { (a, b) -> a.phase != b.phase }.map { it.second.t }
                WERTE.forEachIndexed { i, wert ->
                    val jumps = rows.zipWithNext().map { (a, b) -> b.t to b.values[i] - a.values[i] }
                    val all = jumps.maxBy { abs(it.second) }
                    val near = jumps.filter { (at, _) -> switches.any { abs(it - at) <= NEAR_SWITCH_MS } }.maxByOrNull { abs(it.second) } ?: (0L to 0f)
                    summary.append("%s\t%s\t%s\t%.2f\t%d\t%.2f\t%d\n".format(figur.name, id, wert, all.second, all.first, near.second, near.first))
                }
            }
        }
        File(out, "licht.tsv").writeText(summary.toString())
        println(summary)
    }

    private class Row(val t: Long, val phase: String, val values: FloatArray)

    /**
     * Helligkeit eines Bildes als Luma 0–255 (Rec. 709) im Raster der Bühne (390 × 220 dp): je dp das Mittel seiner Pixel. So
     * misst das Werkzeug wie `messen.py` vom 2026-12-07 (dort auf 390 × 220 verkleinert), und die Zahlen bleiben vergleichbar.
     */
    private class Luma(bitmap: Bitmap) {
        val w = STAGE_W_DP
        val h = STAGE_H_DP
        private val grid = FloatArray(w * h)

        init {
            val bw = bitmap.width
            val bh = bitmap.height
            val pixels = IntArray(bw * bh).also { bitmap.getPixels(it, 0, bw, 0, 0, bw, bh) }
            val kx = bw / w
            val ky = bh / h
            for (gy in 0 until h) {
                for (gx in 0 until w) {
                    var sum = 0f
                    for (y in gy * ky until (gy + 1) * ky) {
                        for (x in gx * kx until (gx + 1) * kx) {
                            val c = pixels[y * bw + x]
                            sum += LUMA_R * (c shr 16 and BYTE) + LUMA_G * (c shr 8 and BYTE) + LUMA_B * (c and BYTE)
                        }
                    }
                    grid[gy * w + gx] = sum / (kx * ky)
                }
            }
        }

        fun at(x: Int, y: Int): Float = grid[y * w + x]

        /** Mittel über ein Feld in Anteilen der Bühne, jedes [step]. dp. */
        fun box(x0: Float, y0: Float, x1: Float, y1: Float, step: Int = BOX_STEP): Float {
            var sum = 0f
            var n = 0
            for (y in (y0 * h).toInt() until (y1 * h).toInt() step step) {
                for (x in (x0 * w).toInt() until (x1 * w).toInt() step step) {
                    sum += at(x, y)
                    n++
                }
            }
            return sum / maxOf(n, 1)
        }

        /** Mittel über einen Ring um die Mitte der Bühne (Anteile ihrer halben Höhe), an [n] Winkeln auf drei Radien. */
        fun ring(r0: Float, r1: Float, n: Int = RING_SAMPLES): Float {
            val radius = min(w, h) / 2.0
            var sum = 0f
            var k = 0
            for (i in 0 until n) {
                val a = 2.0 * PI * i / n
                for (rr in doubleArrayOf(r0.toDouble(), (r0 + r1) / 2.0, r1.toDouble())) {
                    val x = (w / 2.0 + cos(a) * rr * radius).toInt()
                    val y = (h / 2.0 + sin(a) * rr * radius).toInt()
                    if (x in 0 until w && y in 0 until h) {
                        sum += at(x, y)
                        k++
                    }
                }
            }
            return sum / maxOf(k, 1)
        }
    }

    // Dieselben Felder wie `messen.py` vom 2026-12-07, damit Vorher und Nachher vergleichbar bleiben.
    private fun measure(figur: Figur, t: Long, phase: String, luma: Luma): Row {
        val total = luma.box(0f, 0f, 1f, 1f, step = TOTAL_STEP)
        val wave = figur.style == BreathFormStyle.EMBER_WAVE
        val full = if (wave) luma.box(0.42f, 0.05f, 0.58f, 0.12f) else luma.ring(0.90f, 0.97f)
        val empty = if (wave) luma.box(0.42f, 0.60f, 0.58f, 0.67f) else luma.ring(0f, 0.12f, n = CORE_SAMPLES)
        return Row(t, phase, floatArrayOf(total, full, empty))
    }

    private companion object {
        const val TAG = "lichtmessung"
        const val OUT_PROPERTY = "atemkraft.lichtOut"
        const val IMAGES_PROPERTY = "atemkraft.lichtBilder"
        const val DEFAULT_OUT = "build/outputs/lichtmessung"
        const val STAGE_W_DP = 390
        const val STAGE_H_DP = 220
        const val STEP_MS = 100L
        const val NEAR_SWITCH_MS = 1_000L
        const val RING_SAMPLES = 180
        const val BOX_STEP = 3
        const val TOTAL_STEP = 4
        const val CORE_SAMPLES = 60
        const val BYTE = 0xFF
        const val LUMA_R = 0.2126f
        const val LUMA_G = 0.7152f
        const val LUMA_B = 0.0722f
        val FIGUREN = listOf(Figur("welle", BreathFormStyle.EMBER_WAVE), Figur("kugel", BreathFormStyle.EMBER_BALL))
        val UEBUNGEN = listOf("resonanz", "4-7-8", "physiological-sigh", "viloma-ein")
        val WERTE = listOf("gesamt", "ziel_voll", "ziel_leer")
    }
}
