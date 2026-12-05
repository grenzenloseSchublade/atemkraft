package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import app.atemkraft.data.YogaLehre
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.tafel.TafelSheets
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Werkzeug für Vorher/Nachher-Bilder (Design-Audit 2026-12-05), **kein Gate**: Es prüft nichts und läuft nur beim Aufnehmen
 * (`app/build.gradle.kts` schließt die Klasse sonst aus, auch in `scripts/check.sh`):
 *
 *     scripts/build.sh :app:recordRoborazziDebug --tests '*DesignAuditTest'
 *
 * Bilder und Zahlen landen in `app/build/outputs/roborazzi/<gerät>/fs<schrift>/`: je Seite das erste Bild (`_falz`, Gerätehöhe)
 * auf 412 × 915 und – das Maß des Eigentümers für „ohne Scrollen, bewusst platziert“ (Entscheid 6) – auf 360 × 640, dazu auf
 * 412 dp die ganze Seite (`_lang`). Die Zeile `METRIK` in der `.tsv` zählt im ersten Bild sichtbare Textzeilen, Tippziele,
 * Schriftgrößen (sp, „b“ = fett) und den Anteil fetter Zeichen – die Größen, an denen die Gates `GROESSEN` und `FETT` messen.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h8000dp-xhdpi")
class DesignAuditTest(device: Device, fs: Float, private val sheet: Boolean) : ScreenshotHarness(device, fs) {

    companion object {
        /** Großes Telefon in Standard-Anzeigegröße (S24, Pixel): das Maß der ersten Audit-Bilder. */
        val WIDE = Device("design412", 412, 915)

        /**
         * 360 × 640 wie `TestMatrix.COMPACT`, aber mit eigenem Namen: Die Gates der Ruhe messen nur den Szenen-Katalog (mit seiner
         * Liste offener Seiten); das Werkzeug soll Bilder liefern, nicht an ihnen scheitern.
         */
        val FIRST = Device("audit360", 360, 640)

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}_sheet{2}")
        fun params(): List<Array<Any>> = listOf(WIDE, FIRST).flatMap { d ->
            listOf(1.0f, 1.3f).flatMap { fs -> listOf(false, true).map { arrayOf<Any>(d, fs, it) } }
        }
    }

    override fun windowQualifiers(): String? = if (sheet) "w${device.widthDp}dp-h${device.heightDp}dp-xhdpi" else null

    private val wide get() = device == WIDE

    private fun fold(name: String, prepare: () -> Unit = {}, content: @Composable () -> Unit) = snap("${name}_falz", heightDp = device.heightDp, prepare = prepare, measure = { metrics("${name}_falz") }, content = content)

    /** Erstes Bild auf jedem Gerät, die ganze Seite nur auf 412 dp. */
    private fun page(name: String, content: @Composable () -> Unit) {
        fold(name, content = content)
        if (wide) snap("${name}_lang", content = content)
    }

    /** Sichtbare Textzeilen, Tippziele, Schriftgrößen (sp, „b“ fett) und Fett-Anteil der Zeichen im ersten Bild. */
    private fun metrics(name: String): List<String> {
        val d = compose.density.density
        val maxY = device.heightDp * d
        fun visible(n: SemanticsNode) = n.layoutInfo.isPlaced && n.boundsInRoot.height > 0f && n.boundsInRoot.top < maxY && n.boundsInRoot.bottom > 0f
        val texts = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes().filter(::visible)
        var lines = 0
        var chars = 0
        var bold = 0
        val sizes = sortedSetOf<String>()
        texts.forEach { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            layouts.forEach { layout ->
                val text = layout.layoutInput.text.text
                if (text.isBlank()) return@forEach
                lines += layout.lineCount
                val style = layout.layoutInput.style
                val heavy = (style.fontWeight ?: FontWeight.Normal) >= FontWeight.SemiBold
                chars += text.length
                if (heavy) bold += text.length
                sizes += "${style.fontSize.value.toInt()}${if (heavy) "b" else ""}"
            }
        }
        val taps = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().filter(::visible).size
        val share = if (chars == 0) 0 else bold * 100 / chars
        return listOf("METRIK\t$name\tzeilen=$lines\ttipp=$taps\tgroessen=${sizes.map { it.trimEnd('b') }.toSet().size}\tfett=$share%\t$sizes")
    }

    private fun idle() {
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(7_000L)
        compose.waitForIdle()
    }

    @Test
    fun seiten() {
        assumeTrue(!sheet)
        fold("raum") { V3RaumScene(V3Raum.evening) }
        fold("raum_zuletzt") { V3RaumScene(V3Raum.withQuick) }
        fold("raum_erststart") { V3RaumScene(V3Raum.firstStart) }
        fold("countdown") { V3FlowScene(V3Raum.countdown) }
        fold("atmen_knoepfe") { V3FlowScene(V3Werk.breathing, V3Werk.breathingAnchor) }
        fold("atmen_ruhe", prepare = ::idle) { V3FlowScene(V3Werk.calm, V3Werk.breathingAnchor) }
        fold("pause") { V3FlowScene(V3Werk.paused, V3Werk.breathingAnchor.copy(running = false)) }
        fold("ende_nachspueren") { V3FlowScene(V3Raum.endCalm) }
        fold("stille_einrichten") { V3StilleScene(V3Stille.chosen) }
        fold("stille_laeuft") { V3FlowScene(V3Stille.running) }
        page("alle_uebungen") { V3UebungenScene(V3Uebungen.all) }
        page("tafel") { V3TafelScene(V3Tafel.nadi) }
        page("meins") { V3MeinsScene(V3Meins.full) }
        page("logbuch") { V3LogbuchScene(V3Meins.logbuch) }
        page("editor") { V3EditorScene(V3Editor.fresh) }
        page("wissen") { V3WissenScene() }
        page("lehre") { V3LehreScene() }
        page("lehre_kapitel") { V3LehreKapitelScene(YogaLehre.BASICS) }
        page("koerper") { V3KoerperScene(V3Wissen.chest) }
        page("begriffe") { V3BegriffeScene() }
        page("einstellungen") { V3SettingsScene() }
        page("ueber") { V3UeberScene() }
    }

    @Test
    fun blaetter() {
        assumeTrue(sheet)
        val (w, h) = windowDp
        fun shot(name: String, content: @Composable () -> Unit) = snap(name, heightDp = h, widthDp = w, screen = true, measure = { metrics(name) }, content = content)
        shot("anpassen_blatt") { V3TafelScene(V3Tafel.resonanzAdjusted, sheet = TafelSheets.ADJUST_PHASES) }
        shot("mehr") { V3MehrScene() }
        shot("frage_beenden") { V3FlowScene(V3Raum.askStop) }
        shot("sicherheit") { V3RaumScene(V3Raum.safety) }
        shot("klang_stimme") { V3StilleScene(V3Stille.chosen, app.atemkraft.ui.ablauf.StilleSheet.SOUND) }
    }
}
