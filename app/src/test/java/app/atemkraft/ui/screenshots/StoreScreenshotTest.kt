package app.atemkraft.ui.screenshots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import app.atemkraft.R
import app.atemkraft.ui.TestMatrix.Device
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/**
 * Bilder für Google Play und F-Droid (`fastlane/metadata/android/<sprache>/images/`, docs/STORE.md):
 * App-Icon 512 × 512 aus dem adaptiven Launcher-Icon, Feature-Grafik 1024 × 500 und sechs
 * Telefon-Screenshots 1080 × 1920 (9:16, ohne Alpha) in repräsentativen Zuständen. Jeder Screenshot
 * trägt oben einen Nutzensatz je Sprache ([Caption], Auswertung 2026-10-24, UX #1) auf dem Grund der
 * Feature-Grafik in der Schrift der App, darunter den verkleinerten Bildschirm. Bildschirm und
 * fertiges Bild laufen durch dieselben Gates wie die übrigen Screenshots ([ScreenshotHarness]).
 *
 * Läuft nur auf Wunsch; im normalen Testlauf (`scripts/check.sh`) schließt Gradle die Klasse aus:
 *
 *     scripts/build.sh testDebugUnitTest --tests '*StoreScreenshotTest' -PstoreScreenshots
 *
 * Gradle setzt dann `atemkraft.storeOut` auf `fastlane/metadata/android`; de-DE und en-US
 * bekommen dieselben Bildschirme (die App ist deutsch) mit eigener Bildunterschrift, Icon und
 * Feature-Grafik sind gleich.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// 384 dp wie das A54 bei 450 dpi: 1080 px breit; 683 dp hoch ergibt 1921 px, die letzte Zeile fällt weg.
@Config(qualifiers = "w384dp-h683dp-450dpi")
class StoreScreenshotTest : ScreenshotHarness(STORE, 1f) {

    companion object {
        private val STORE = Device("store", 384, 683)
        private const val SHOT_WIDTH = 1080
        private const val SHOT_HEIGHT = 1920
        private const val STATUS_BAR_DP = 24
        private val LOCALES = listOf("de-DE", "en-US")

        // Farben der Store-Grafik (Grund, Farbstrich, Rahmen, Schein der Ringe) wie bis 2.11 aus dem alten Theme,
        // hier eingefroren: Das Theme von 2.11 ist mit 3.0 entfallen (Phase 5, P5-5), neue Store-Bilder und
        // -Texte sind Eigentümer-Frage Q2.
        private val SurfaceContainerLowest = Color(0xFF120C26)
        private val DarkBackground = Color(0xFF160F2E)
        private val DarkOnBackground = Color(0xFFF0E6FF)
        private val NeonMagenta = Color(0xFFF25CA2)
        private val NeonCyan = Color(0xFF34E0E8)
        private val OutlineVariantIndigo = Color(0xFF453763)
        private val SynthCircleCenter = Color(0xFFCB3C9A)
        private val SynthCircleEdge = Color(0xFF4A2080)
    }

    /** Nutzensatz über einem Screenshot, je Sprache des Store-Eintrags. */
    private class Caption(val de: String, val en: String) {
        fun of(locale: String) = if (locale == "de-DE") de else en
    }

    private val out: File? = System.getProperty("atemkraft.storeOut")?.let(::File)

    private val app get() = RuntimeEnvironment.getApplication()

    @Before
    fun onlyOnRequest() = assumeTrue("Store-Bilder nur mit -PstoreScreenshots", out != null)

    /**
     * Sechs Zustände, die zeigen, was die App ausmacht – seit 3.0 aus dem Atemraum, die Nutzensätze unverändert
     * (Phase 5, P5-4; neue Store-Bilder und -Texte sind Eigentümer-Frage Q2): laufendes Atmen mit der Form, der
     * Anlass „Akuter Stress“ in „Alle Übungen“ mit seinen Vorschlägen, die Tafel der Resonanz-Atmung mit
     * Studienlage, „Stille einrichten“ mit Gong, der Editor mit der Atemkurve und Wissen.
     */
    @Test
    fun phoneScreenshots() {
        // Geschützte Leerzeichen vor dem Gedankenstrich: Keine Zeile beginnt mit „–“ (badBreakAt).
        shot(1, Caption("Ein Kreis atmet mit dir", "A circle breathes with you")) { V3FlowScene(V3Raum.breathing) }
        shot(2, Caption("Sag, wie es dir geht\u00A0– die App schlägt vor", "Say how you feel\u00A0– the app suggests an exercise")) {
            V3UebungenScene(V3Uebungen.stress)
        }
        shot(3, Caption("Zu jeder Übung die Studienlage", "The state of research for every exercise")) { V3TafelScene(V3Tafel.resonanz) }
        shot(4, Caption("Stille Meditation mit Gong", "Silent meditation with a gong")) { V3StilleScene(V3Stille.chosen) }
        shot(5, Caption("Eigene Muster an der Kurve formen", "Shape your own patterns on the curve")) { V3EditorScene(V3Editor.editing, plate = true) }
        shot(6, Caption("Yoga-Lehre und Wissen, offline", "Yoga teachings and background, offline")) { V3WissenScene() }
    }

    /**
     * Play-Icon aus dem echten adaptiven Icon (`mipmap/ic_launcher`): Hintergrund und Vordergrund
     * so skaliert, dass die sichtbaren 72 dp der 108-dp-Ebenen die 512 px füllen; die Ecken
     * rundet Play selbst.
     */
    @Test
    fun icon() {
        val icon = ResourcesCompat.getDrawable(app.resources, R.mipmap.ic_launcher, null) as AdaptiveIconDrawable
        val size = 512
        val layer = size * 108 / 72
        val inset = (layer - size) / 2
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        listOfNotNull(icon.background, icon.foreground).forEach { d ->
            d.setBounds(-inset, -inset, size + inset, size + inset)
            d.draw(canvas)
        }
        write(bitmap, "icon.png", alpha = true)
    }

    /** Feature-Grafik 1024 × 500 px (mdpi, also dp = px): Atemringe des Icons und der App-Name. */
    @Test
    @Config(qualifiers = "w1024dp-h500dp-mdpi")
    fun featureGraphic() = snap("featureGraphic", heightDp = 500, widthDp = 1024, export = { write(it.asAndroidBitmap(), "featureGraphic.png") }) {
        FeatureGraphic()
    }

    /**
     * Ein Screenshot: erst der Bildschirm in Gerätehöhe unter der Statusleiste ([WithStatusBar]), dann je Sprache das
     * fertige Bild mit [caption] darüber ([CaptionedShot]).
     */
    private fun shot(n: Int, caption: Caption, prepare: () -> Unit = {}, content: @Composable () -> Unit) {
        var screen: ImageBitmap? = null
        snap("store_$n", heightDp = device.heightDp, prepare = prepare, export = { screen = crop(it) }) { WithStatusBar(content) }
        val shown = checkNotNull(screen)
        LOCALES.forEach { locale ->
            snap("store_${n}_$locale", heightDp = device.heightDp, export = { write(crop(it).asAndroidBitmap(), "phoneScreenshots/$n.png", listOf(locale)) }) {
                CaptionedShot(caption.of(locale), shown)
            }
        }
    }

    /** Das Bild auf 1080 × 1920 px: 683 dp bei 450 dpi ergeben eine Zeile zu viel. */
    private fun crop(image: ImageBitmap): ImageBitmap {
        val bitmap = image.asAndroidBitmap()
        assertTrue("Screenshot zu klein: ${bitmap.width} × ${bitmap.height}", bitmap.width >= SHOT_WIDTH && bitmap.height >= SHOT_HEIGHT)
        return Bitmap.createBitmap(bitmap, 0, 0, SHOT_WIDTH, SHOT_HEIGHT).asImageBitmap()
    }

    /**
     * Fertiges Store-Bild: oben der Nutzensatz ([caption], `headlineMedium` der App, zentriert) mit
     * dem Farbstrich der Feature-Grafik, darunter der Bildschirm ([screen]) verkleinert mit runden
     * Ecken; Grund wie die Feature-Grafik.
     */
    @Composable
    private fun CaptionedShot(caption: String, screen: ImageBitmap) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(SurfaceContainerLowest, DarkBackground, SynthCircleEdge))),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(36.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.headlineMedium,
                color = DarkOnBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 28.dp),
            )
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .width(72.dp)
                    .height(3.dp)
                    .background(Brush.horizontalGradient(listOf(NeonMagenta, NeonCyan))),
            )
            Spacer(Modifier.height(24.dp))
            Image(
                bitmap = screen,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(SHOT_WIDTH / SHOT_HEIGHT.toFloat())
                    .clip(MaterialTheme.shapes.large)
                    .border(1.dp, OutlineVariantIndigo, MaterialTheme.shapes.large),
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    /** Die Seiten liegen in der App unter der Statusleiste. */
    @Composable
    private fun WithStatusBar(content: @Composable () -> Unit) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Spacer(Modifier.height(STATUS_BAR_DP.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }

    @Composable
    private fun FeatureGraphic() {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(SurfaceContainerLowest, DarkBackground, SynthCircleEdge))),
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 96.dp), verticalAlignment = Alignment.CenterVertically) {
                BreathRings(Modifier.size(320.dp))
                Spacer(Modifier.width(64.dp))
                Column {
                    Text(
                        text = app.getString(R.string.app_name),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 84.sp, lineHeight = 96.sp),
                        fontWeight = FontWeight.Medium,
                        color = DarkOnBackground,
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(
                        Modifier
                            .width(140.dp)
                            .height(4.dp)
                            .background(Brush.horizontalGradient(listOf(NeonMagenta, NeonCyan))),
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Atemübungen und Meditation",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp, lineHeight = 40.sp),
                        color = NeonCyan,
                    )
                }
            }
        }
    }

    /** Die Ringe des Launcher-Icons (`ic_launcher_foreground`: Radien 26, 17, 8 von 108) auf weichem Schein. */
    @Composable
    private fun BreathRings(modifier: Modifier = Modifier) {
        Canvas(modifier) {
            val unit = size.minDimension / 2f / 26f * 0.86f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(listOf(SynthCircleCenter.copy(alpha = 0.45f), Color.Transparent), center, size.minDimension / 2f),
                radius = size.minDimension / 2f,
                center = center,
            )
            drawCircle(Color(0xFF9D4EDD), radius = 26f * unit, center = center, style = Stroke(width = 2.5f * unit))
            drawCircle(Color(0xFFC77DFF), radius = 17f * unit, center = center, style = Stroke(width = 2.5f * unit))
            drawCircle(Color(0xFFF3E5FF), radius = 8f * unit, center = center)
        }
    }

    /** Schreibt [bitmap] als PNG in [locales]; ohne [alpha] als 24-Bit-RGB (Play: Screenshots und Feature-Grafik ohne Alpha). */
    private fun write(bitmap: Bitmap, path: String, locales: List<String> = LOCALES, alpha: Boolean = false) {
        System.setProperty("java.awt.headless", "true")
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h).also { bitmap.getPixels(it, 0, w, 0, 0, w, h) }
        val image = BufferedImage(w, h, if (alpha) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB)
        image.setRGB(0, 0, w, h, pixels, 0, w)
        locales.forEach { locale ->
            val file = File(checkNotNull(out), "$locale/images/$path")
            file.parentFile?.mkdirs()
            check(ImageIO.write(image, "png", file)) { "Kein PNG-Writer für $file" }
        }
    }
}
