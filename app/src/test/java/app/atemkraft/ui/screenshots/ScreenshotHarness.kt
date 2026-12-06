package app.atemkraft.ui.screenshots

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.ablauf.FLOW_DETAIL_TAG
import app.atemkraft.ui.ablauf.FLOW_FIGURE_TAG
import app.atemkraft.ui.ablauf.FLOW_KEY_TAG
import app.atemkraft.ui.ablauf.FLOW_PROGRESS_TAG
import app.atemkraft.ui.ablauf.FLOW_STOP_TAG
import app.atemkraft.ui.ablauf.FLOW_VEIL_TAG
import app.atemkraft.ui.components.v3.EmberFill
import app.atemkraft.ui.components.v3.MARQUEE_TITLE_TAG
import app.atemkraft.ui.raum.RAUM_CONTENT_TAG
import app.atemkraft.ui.raum.RAUM_TAB_TAG
import app.atemkraft.ui.theme.v3.AtemraumTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.github.takahirom.roborazzi.roborazziSystemPropertyOutputDirectory
import com.github.takahirom.roborazzi.roborazziSystemPropertyTaskType
import kotlinx.coroutines.awaitCancellation
import org.junit.After
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Rule
import org.robolectric.RuntimeEnvironment
import java.io.File

/**
 * Gemeinsamer Rahmen der Screenshot-Gates ([ScreenshotTest] mit dem Szenen-Katalog, [RaumMatrixTest] über
 * die Gerätegrößen): Aufnahme und die Prüfungen, die bei jedem Befund fehlschlagen.
 *
 * Screenshots aller Screens auf typischen Gerätebreiten und Schriftgrößen (A-12, LAYOUT-03).
 * Läuft auf der JVM (Robolectric), kein Gerät nötig. Listen-Screens werden mit großer Höhe
 * gerendert, damit der gesamte Scroll-Inhalt auf einem Bild steht; Vollbild-Seiten in
 * echter Gerätehöhe. Der Rahmen ist das Theme des Atemraums ([AtemraumTheme]); die Tab-Seiten von 2.11,
 * ihr Rahmen (`TabFrame`), `LocalCompactHeight` und die Befunde ihrer Bausteine (`CHIP_UMBRUCH`, Laufschrift
 * mit „…“) sind mit dem Umschalten entfallen (Phase 5, P5-4 und P5-5). Das Querformat entscheiden die Seiten von
 * 3.0 selbst an ihrer Höhe (`AtemDimens.CompactHeightMax`).
 *
 * Mit `noScroll` scrollt eine Seite bis fontScale 1,3 nicht (LAYOUT-08, `SCROLLT`). Die
 * Layout-Grammatik der Bausteine prüft [AnatomyFindings] (`ANATOMIE`, STYLEGUIDE §4.5).
 *
 * Endlos-Animationen stehen still (FrozenInfiniteAnimations).
 *
 * Bilder zum Ansehen: `scripts/build.sh recordRoborazziDebug` → `app/build/outputs/roborazzi/` (samt `.tsv` der Befunde).
 * Referenzbilder im Repo gibt es nicht mehr (Eigentümer 2026-12-05): Die Bilder wurden ohnehin blind neu aufgenommen und
 * brachen bei jeder Figur- oder Skia-Änderung; im normalen Testlauf (`testDebugUnitTest`) prüfen nur die Gates.
 */
abstract class ScreenshotHarness(protected val device: Device, protected val fontScale: Float) {

    companion object {
        internal const val SHOT = "screenshot"

        /** Mindestgröße einer Tippfläche (dp), hier für „Beenden“ ([stopFindings]). */
        private const val MIN_TOUCH_DP = 48

        /** So viel Luft (dp, `AtemSpace.Inner`) braucht der Inhalt des Raums über der Lasche ([tabFindings]). */
        private const val TAB_CLEARANCE_DP = 8

        /** `ERSTES-BILD`: feste Leisten (Kopf, Leiste unten) nehmen zusammen höchstens diesen Anteil der Gerätehöhe. */
        private const val MAX_BARS_SHARE = 0.25f

        /** Höhe für Listen-Screens bei fontScale 1,0; wächst mit der Schrift. */
        private const val TALL_DP = 4000

        /** Bis zu dieser Schriftgröße scrollt eine Seite mit `noScroll` nicht; bei 2,0 darf sie (Notlösung). */
        private const val NO_SCROLL_MAX_FONT_SCALE = 1.3f

        /** Szenen der Vorschau v3 und ihr Trennpunkt (Zeile endet mit „·“, nur dort geprüft). */
        private const val V3_PREFIX = "v3_"

        /** So viele Zeichen muss eine Laufschrift im Kopf v3 nach ihrem Lauf mindestens zeigen (LAYOUT-03). */
        private const val MARQUEE_MIN_CHARS = 6
        private const val DOT_SEPARATOR = '·'

        /** Bilder nur beim Aufnehmen schreiben, nie vergleichen (keine Referenz im Repo). */
        // Lazy: Der Runner liest die Parameter außerhalb der Robolectric-Umgebung, dort ließe sich
        // RoborazziOptions nicht anlegen.
        @OptIn(ExperimentalRoborazziApi::class)
        private val gateOptions by lazy {
            RoborazziOptions(taskType = if (roborazziSystemPropertyTaskType().isRecording()) RoborazziTaskType.Record else RoborazziTaskType.None)
        }
    }

    protected val tallDp get() = (TALL_DP * fontScale).toInt()

    // Endlos-Animationen (Schimmer des Atemkreises) einfrieren: Der Test wartet sonst bei jedem
    // Bild bis zum Timeout auf Leerlauf (~150 s pro Session-Screenshot).
    @OptIn(ExperimentalTestApi::class)
    @get:Rule
    val compose = createComposeRule(effectContext = FrozenInfiniteAnimations)

    private object FrozenInfiniteAnimations : InfiniteAnimationPolicy {
        override suspend fun <R> onInfiniteOperation(block: suspend () -> R): R = awaitCancellation()
    }

    // Ein setContent pro Test; snap() tauscht nur den Inhalt aus.
    private var current by mutableStateOf<(@Composable () -> Unit)?>(null)
    private var currentHeightDp by mutableIntStateOf(0)
    private var currentWidthDp by mutableIntStateOf(0)

    /** Fenster (Breite, Höhe in dp) der Dialog-Aufnahmen: Gerätegröße. */
    protected val windowDp get() = device.widthDp to device.heightDp

    /**
     * Fenster dieses Laufs als Robolectric-Qualifier, null = das Fenster aus `@Config` der Klasse. Blätter und Dialoge messen
     * sich am Fenster, nicht am Testknoten: Für sie Gerätegröße statt des hohen Testfensters ([ScreenshotTest.Fenster]).
     */
    protected open fun windowQualifiers(): String? = null

    @Before
    fun setUp() {
        // Vor setContent, weil der Wechsel die Activity neu erzeugt.
        windowQualifiers()?.let(RuntimeEnvironment::setQualifiers)
        // Schriftgröße wie in den Android-Einstellungen, über die echte Konfiguration: Ab
        // Android 14 skaliert das System nichtlinear (große Schrift wächst weniger), das bildet
        // nur der FontScaleConverter der Plattform ab, nicht ein linearer Density-Override.
        RuntimeEnvironment.setFontScale(fontScale)
        compose.setContent {
            AtemraumTheme {
                // Breite/Höhe wie auf dem Gerät.
                Box(
                    Modifier
                        .requiredSize(currentWidthDp.dp, currentHeightDp.dp)
                        .testTag(SHOT),
                ) {
                    current?.invoke()
                }
            }
        }
    }

    /**
     * [prepare] läuft nach dem Setzen des Inhalts und vor der Aufnahme (z. B. etwas aufklappen).
     * [noScroll] prüft, dass die Seite bis [NO_SCROLL_MAX_FONT_SCALE] nicht scrollt.
     * [screen] nimmt den ganzen Bildschirm samt eigener Fenster auf (Dialoge); das Fenster muss
     * dafür Gerätegröße haben ([deviceWindow]).
     * [export] bekommt das Bild des Testknotens unabhängig vom Roborazzi-Modus (Store-Bilder,
     * [StoreScreenshotTest]). Mit [running] laufen auch `BEENDEN`, `SICHTBAR` und `FIGUR-FREI`.
     */
    @OptIn(ExperimentalRoborazziApi::class)
    protected fun snap(
        name: String,
        heightDp: Int = tallDp,
        widthDp: Int = device.widthDp,
        noScroll: Boolean = false,
        screen: Boolean = false,
        prepare: () -> Unit = {},
        measure: () -> List<String> = { emptyList() },
        export: ((ImageBitmap) -> Unit)? = null,
        running: Boolean = false,
        sizes: Int = DesignFindings.MAX_SIZES,
        kern: SemanticsMatcher? = null,
        content: @Composable () -> Unit,
    ) {
        currentWidthDp = widthDp
        currentHeightDp = heightDp
        current = content
        prepare()
        val scale = (fontScale * 100).toInt()
        val dir = "${roborazziSystemPropertyOutputDirectory()}/${device.name}/fs$scale"
        val image = "$dir/$name.png"
        if (screen) {
            compose.waitForIdle()
            captureScreenRoboImage(image, gateOptions)
        } else {
            compose.onNodeWithTag(SHOT).captureRoboImage(image, gateOptions)
        }
        export?.invoke(compose.onNodeWithTag(SHOT).captureToImage())
        // Befunde neben dem Bild ablegen (überschreibt den letzten Lauf); Übersicht per
        // `cat app/build/outputs/roborazzi/*/*/*.tsv`.
        val findings = textBreaks(name)
        val controls = controlFindings(name) + if (running) stopFindings(name) + figureFindings(name) else emptyList()
        val anatomy = anatomyFindings(name)
        val covers = coverFindings(name) + emberFindings(name) + tabFindings(name)
        val checked = fontScale <= NO_SCROLL_MAX_FONT_SCALE
        val scrolls = if (noScroll && checked) scrollFindings(name) else emptyList()
        val measured = measure()
        val design = if (designMeasured) designFindings(name, sizes) + (kern?.let { firstImageFindings(name, it, heightDp) }.orEmpty()) else emptyList()
        val (pendingNow, newDesign) = (design + scrolls).partition { finding -> pending(name, finding) }
        evaluated += name
        pendingFound += pendingNow.map { finding -> gateOf(finding) to pendingKey(name, finding) }
        // Ohne Aufnahme (normaler Testlauf) legt Roborazzi den Ordner nicht an.
        File(dir).mkdirs()
        val info = if (designMeasured) designMeasure(name) else emptyList()
        File("$dir/$name.tsv").writeText((findings + controls + anatomy + covers + scrolls + measured + design + info).joinToString("") { "$it\n" })
        wordBreaks += findings
        controlProblems += controls
        anatomyProblems += anatomy
        coverProblems += covers
        scrollProblems += scrolls.filter { it in newDesign }
        designProblems += newDesign.filter { it !in scrolls }
        current = null
    }

    /**
     * Gates der Ruhe ([DesignFindings], Entscheid des Eigentümers 2026-12-05) messen das Maß des Eigentümers: 360 × 640 bei
     * Schrift 1,0 (Größen und Fett hängen nicht an der Systemschrift, der Abstand fast nicht).
     */
    private val designMeasured get() = device == TestMatrix.COMPACT && fontScale == 1.0f

    /**
     * Szenen, deren Seite ein Gate der Ruhe oder `SCROLLT` noch nicht erfüllt oder begründet nicht erfüllen muss (Gate → Szenen).
     * Gates der Ruhe nennen die Szene, `SCROLLT` die Szene samt Lauf (`raum@kompakt360_fs130`). Wie eine Baseline darf die Liste
     * nur schrumpfen: Ein Eintrag, dessen Szene in diesem Lauf gemessen wurde und nichts mehr meldet, lässt den Test scheitern
     * („streichen“).
     */
    protected open val pendingDesign: Map<String, Set<String>> = emptyMap()

    /** Lauf als Teil eines Eintrags in [pendingDesign]: Gerät und Schrift. */
    private val fallKey get() = "${device.name}_fs${(fontScale * 100).toInt()}"

    private fun gateOf(finding: String) = finding.split('\t').getOrElse(2) { "" }

    private fun pendingKey(screen: String, finding: String) = if (gateOf(finding) == "SCROLLT") "$screen@$fallKey" else screen

    private fun pending(screen: String, finding: String) = pendingKey(screen, finding) in pendingDesign[gateOf(finding)].orEmpty()

    private val evaluated = mutableSetOf<String>()
    private val pendingFound = mutableSetOf<Pair<String, String>>()
    private val designProblems = mutableListOf<String>()

    /**
     * Gates der Ruhe: `GROESSEN`, `FETT`, `GRUPPENABSTAND`, `ERSTES-BILD` ([DesignFindings]); dazu, dass [pendingDesign] nur
     * schrumpft.
     */
    @After
    fun calm() {
        val stale = pendingDesign.flatMap { (gate, entries) ->
            entries.filter { entry ->
                val scene = entry.substringBefore('@')
                val measuredHere = if ('@' in entry) entry.substringAfter('@') == fallKey else designMeasured
                measuredHere && scene in evaluated && (gate to entry) !in pendingFound
            }.map { "$gate\t$it" }
        }
        val all = designProblems + stale.map { "OFFEN veraltet (aus der Liste streichen): $it" }
        if (all.isNotEmpty()) {
            fail("Bild zu laut, Gruppen nicht abgegrenzt oder Inhalt nicht im ersten Bild (GROESSEN, FETT, GRUPPENABSTAND, ERSTES-BILD; STYLEGUIDE §3.1, §4.1, LAYOUT-08):\n" + all.joinToString("\n"))
        }
    }

    /**
     * Je Fenster `GROESSEN`, `FETT` und `GRUPPENABSTAND` im ersten Bild (Gerätehöhe). Liegt ein Blatt oder eine Frage darüber,
     * zählt nur sie: Die Seite darunter misst ihre eigene Szene (vorher zählte ein Blatt die Größen der Seite mit).
     */
    private fun designFindings(screen: String, sizes: Int): List<String> {
        val height = device.heightDp * compose.density.density
        return layers().flatMap { window ->
            val first = DesignFindings.firstImage(window.first(), height)
            DesignFindings.typeFindings(window, first, screen, sizes) + DesignFindings.gapFindings(window, first, compose.density.density, screen)
        }.map { "${device.name}\tfs${(fontScale * 100).toInt()}\t$it" }
    }

    /** Messwerte des ersten Bildes je Fenster für die `.tsv` (Größen, Fett-Anteil). */
    private fun designMeasure(screen: String): List<String> {
        val height = device.heightDp * compose.density.density
        return windows().map { window -> DesignFindings.typeMeasure(window, DesignFindings.firstImage(window.first(), height), screen) }
    }

    /** Die Fenster, die eine Szene zeigt: ohne Blatt die Seite, mit Blatt oder Frage nur diese (je Fenster die Wurzel zuerst). */
    private fun layers(): List<List<SemanticsNode>> {
        val page = generateSequence(compose.onNodeWithTag(SHOT).fetchSemanticsNode()) { it.parent }.last().id
        val all = windows()
        return all.filter { it.first().id != page }.ifEmpty { all }
    }

    /** Alle Knoten je Fenster, die Wurzel des Fensters zuerst. */
    private fun windows(): List<List<SemanticsNode>> {
        val nodes = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        return nodes.groupBy { node -> generateSequence(node) { it.parent }.last().id }.values.map { window ->
            val root = generateSequence(window.first()) { it.parent }.last()
            listOf(root) + window.filter { it.id != root.id }
        }
    }

    /**
     * `ERSTES-BILD` (Entscheid des Eigentümers 2026-12-05, LAYOUT-08): Der Kern der Seite ([kern], etwa die erste Übung oder die
     * Hauptaktion) steht ganz im ersten Bild – nicht weggescrollt, nicht unter dem Rand. Ist das Bild so hoch wie das Gerät
     * ([heightDp]), nehmen feste Leisten zusammen höchstens [MAX_BARS_SHARE] der Höhe: Der größte scrollende Bereich ist
     * mindestens so hoch wie der Rest.
     */
    protected fun firstImageFindings(screen: String, kern: SemanticsMatcher, heightDp: Int): List<String> {
        val prefix = "${device.name}\tfs${(fontScale * 100).toInt()}\tERSTES-BILD\t$screen"
        val density = compose.density.density
        val bottom = device.heightDp * density
        val tolerance = density
        // Liegt ein Blatt über der Seite, zählt sein Kern, nicht der gleichnamige der Seite darunter.
        val top = layers().map { it.first().id }.toSet()
        val nodes = compose.onAllNodes(kern, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced && generateSequence(it) { node -> node.parent }.last().id in top }
        val kernProblems = if (nodes.isEmpty()) {
            listOf("$prefix\tKern „${kern.description}“ fehlt im Bild")
        } else {
            val node = nodes.minBy { it.positionInRoot.y }
            val whole = with(DesignFindings) { node.wholeBounds() }
            val shown = node.boundsInRoot
            listOfNotNull(
                "$prefix\tKern „${kern.description}“ endet bei ${(whole.bottom / density).toInt()} dp, das erste Bild bei ${device.heightDp} dp"
                    .takeIf { whole.bottom > bottom + tolerance },
                "$prefix\tKern „${kern.description}“ nur zum Teil zu sehen (scrollt weg)"
                    .takeIf { whole.bottom <= bottom + tolerance && shown.height < whole.height - tolerance },
            )
        }
        val bars = if (heightDp == device.heightDp) {
            visibleScrollDp()?.let { scroll ->
                val fixed = device.heightDp - scroll
                "$prefix\tfeste Leisten $fixed dp von ${device.heightDp} dp (höchstens ${(MAX_BARS_SHARE * 100).toInt()} %)".takeIf { fixed > device.heightDp * MAX_BARS_SHARE }
            }
        } else {
            null
        }
        return kernProblems + listOfNotNull(bars)
    }

    /** Höhe des größten senkrecht scrollenden Bereichs in dp, null ohne einen. */
    private fun visibleScrollDp(): Int? {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNodes()
        if (nodes.isEmpty()) return null
        return (nodes.maxOf { it.boundsInRoot.height } / compose.density.density).toInt()
    }

    private val wordBreaks = mutableListOf<String>()
    private val controlProblems = mutableListOf<String>()
    private val anatomyProblems = mutableListOf<String>()
    private val coverProblems = mutableListOf<String>()
    private val scrollProblems = mutableListOf<String>()

    /** LAYOUT-08: Eine Seite mit `noScroll` scrollt bis fontScale 1,3 nicht. */
    @After
    fun noScroll() {
        if (scrollProblems.isNotEmpty()) {
            fail("Seite scrollt, obwohl sie in die Gerätehöhe passen muss (LAYOUT-08):\n" + scrollProblems.joinToString("\n"))
        }
    }

    /**
     * Jede senkrechte Scroll-Fläche im Bild mit Scroll-Weg > 0 (Befund `SCROLLT`, Weg in dp). Liegt ein Blatt oder eine Frage in
     * eigenem Fenster darüber, zählt nur dieses Fenster: Die Seite darunter darf scrollen (sie ist nicht das kleine Blatt).
     */
    private fun scrollFindings(screen: String): List<String> {
        val top = layers().map { it.first().id }.toSet()
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            .fetchSemanticsNodes()
            .filter { node -> generateSequence(node) { it.parent }.last().id in top }
        return nodes.mapNotNull { node ->
            val max = node.config[SemanticsProperties.VerticalScrollAxisRange].maxValue()
            if (max <= 0f) null else "${device.name}\tfs${(fontScale * 100).toInt()}\tSCROLLT\t$screen\t${(max / compose.density.density).toInt()} dp"
        }
    }

    /** LAYOUT-03: Kein Wort bricht um, kein Text wird gekürzt oder angeschnitten – auf keiner Breite, bei keiner Schriftgröße. */
    @After
    fun noWordBreaks() {
        if (wordBreaks.isNotEmpty()) {
            fail("Text bricht im Wort um, wird gekürzt oder angeschnitten (LAYOUT-03):\n" + wordBreaks.joinToString("\n"))
        }
    }

    /** A11Y-05, A11Y-02, LAYOUT-05: Tippflächen ≥ 48 dp, Klick-Aktion vorhanden, nichts abgeschnitten. */
    @After
    fun controlsWhole() {
        if (controlProblems.isNotEmpty()) {
            fail("Bedienelement zu klein, ohne Klick-Aktion oder abgeschnitten, „Beenden“ fehlt oder verdeckt, Kern der Mitte nicht im Bild, etwas liegt auf der Figur (A11Y-05, A11Y-02, LAYOUT-05, BEENDEN, SICHTBAR, FIGUR-FREI):\n" + controlProblems.joinToString("\n"))
        }
    }

    /** STYLEGUIDE §4.5: Jeder Baustein folgt seiner Anatomie – Glyphen auf der Titelzeile und bündig, Text läuft unter Aktionen durch, Zeilen ≥ 48 dp. */
    @After
    fun anatomy() {
        if (anatomyProblems.isNotEmpty()) {
            fail("Baustein verletzt die Layout-Grammatik (STYLEGUIDE §4.5, ANATOMIE):\n" + anatomyProblems.joinToString("\n"))
        }
    }

    /**
     * LAYOUT-03: Keine Grafik liegt über Text (SA-01, Figur „Ein Atemzug“ bei Schrift 2,0); E-11: höchstens eine volle
     * Glut-Fläche je Bild ([emberFindings]); nichts stößt an die Lasche des Raums ([tabFindings]).
     */
    @After
    fun nothingCovered() {
        if (coverProblems.isNotEmpty()) {
            fail("Grafik liegt über Text, mehr als eine Glut-Fläche im Bild oder Inhalt an der Lasche (LAYOUT-03, UEBERDECKT, EINE-GLUT, LASCHE-FREI):\n" + coverProblems.joinToString("\n"))
        }
    }

    /**
     * Gegenprobe der Gates (G4): [content] in Gerätegröße einsetzen und die Befunde aller Gates zurückgeben – ohne sie als Fehler
     * zu zählen. So zeigt ein Test, dass jedes Gate einen bewusst falschen Aufbau meldet; hört eines still auf zu finden
     * (geänderte Semantik, anderer Knoten-Typ), fällt es dort auf. `SCROLLT` gilt hier bei jeder Schrift, `BEENDEN`, `SICHTBAR`
     * und `FIGUR-FREI` immer (wie mit `running`). [screen] wie in den Szenen (`v3_…` prüft auch „·“ am Zeilenende), [measure] misst
     * zusätzlich, solange die Szene steht (wie `snap(measure = …)`).
     */
    protected fun probe(screen: String = "gegenprobe", measure: (String) -> List<String> = { emptyList() }, content: @Composable () -> Unit): List<String> {
        currentWidthDp = device.widthDp
        currentHeightDp = device.heightDp
        current = content
        compose.waitForIdle()
        val found = textBreaks(screen) + controlFindings(screen) + stopFindings(screen) + figureFindings(screen) + anatomyFindings(screen) +
            coverFindings(screen) + emberFindings(screen) + tabFindings(screen) + scrollFindings(screen) + designFindings(screen, DesignFindings.MAX_SIZES) +
            measure(screen)
        current = null
        return found
    }

    /** [content] in Gerätegröße einsetzen und das Bild des Knotens [tag] zurückgeben (`FIGUR-GANZ`, ohne Gates). */
    protected fun probeImage(tag: String, content: @Composable () -> Unit): ImageBitmap {
        currentWidthDp = device.widthDp
        currentHeightDp = device.heightDp
        current = content
        compose.waitForIdle()
        val image = compose.onNodeWithTag(tag, useUnmergedTree = true).captureToImage()
        current = null
        return image
    }

    /**
     * Gegenprobe der Verdrahtung (G4): was [snap] bisher als Fehler gesammelt hat – die Listen, an denen die `@After`-Prüfungen
     * scheitern. Danach sind sie leer, damit eine absichtlich fehlerhafte Szene den Test nicht selbst scheitern lässt.
     */
    protected fun takeFindings(): List<String> {
        val lists = listOf(wordBreaks, controlProblems, anatomyProblems, coverProblems, scrollProblems, designProblems)
        return lists.flatMap { it.toList() }.also { lists.forEach { it.clear() } }
    }

    /**
     * `EINE-GLUT` (E-11, Entscheidung 2026-12-02): Je Bild höchstens eine volle Glut-Fläche – die Hauptaktion. Gezählt werden
     * die Knoten mit dem Merker [EmberFill] (`PrimaryButton`, `PlateStartButton`, „Weiter“ der Pause), die im Bild zu sehen sind
     * (Grenzen nicht leer), je Fenster: Ein Blatt oder eine Nachfrage liegt als eigenes Fenster über der abgedunkelten Seite und
     * hat seine eigene Hauptaktion. Eine gewählte Wahl ist nie Glut gefüllt (die Stilregel `ember-fill` hält das im Code fest).
     */
    private fun emberFindings(screen: String): List<String> {
        val prefix = "${device.name}\tfs${(fontScale * 100).toInt()}\tEINE-GLUT\t$screen"
        return compose.onAllNodes(SemanticsMatcher.keyIsDefined(EmberFill)).fetchSemanticsNodes()
            .filter { it.layoutInfo.isPlaced && it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f }
            .groupBy { node -> generateSequence(node) { it.parent }.last().id }.values
            .filter { it.size > 1 }
            .map { window ->
                val names = window.joinToString(", ") { node ->
                    "„" + (node.config.getOrNull(SemanticsProperties.ContentDescription) ?: node.config.getOrNull(SemanticsProperties.Text)?.map { it.text })
                        .orEmpty().joinToString(" ") + "“"
                }
                "$prefix\t${window.size} Glut-Flächen: $names"
            }
    }

    /**
     * `LASCHE-FREI` (UX-Prüfung 2026-12-02, Befund 14, Raum Variante b): Über der Lasche „Unter der Form“ ([RAUM_TAB_TAG])
     * hält jeder Text und jedes Bedienelement des Raums ([RAUM_CONTENT_TAG]) mindestens [TAB_CLEARANCE_DP] Abstand – auch der
     * sichtbare Rest von Inhalt, der bei großer Schrift weiterscrollt. Vorher stieß bei 384 dp die zweite Pillenreihe an die
     * Lasche. Die Mini-Leiste steht bewusst direkt über der Lasche und gehört nicht zum Inhalt.
     */
    private fun tabFindings(screen: String): List<String> {
        val prefix = "${device.name}\tfs${(fontScale * 100).toInt()}\tLASCHE-FREI\t$screen"
        val all = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        val tabs = all.filter { it.config.getOrNull(SemanticsProperties.TestTag) == RAUM_TAB_TAG }
        if (tabs.isEmpty()) return emptyList()
        val clearance = TAB_CLEARANCE_DP * compose.density.density - 0.5f
        val content = all.filter { node -> generateSequence(node) { it.parent }.any { it.config.getOrNull(SemanticsProperties.TestTag) == RAUM_CONTENT_TAG } }
        return tabs.flatMap { tab ->
            val top = tab.boundsInRoot.top
            content.asSequence()
                .filter { node -> node.config.getOrNull(SemanticsProperties.Text) != null || node.config.getOrNull(SemanticsActions.OnClick) != null }
                .filter { node -> !node.boundsInRoot.isEmpty && node.boundsInRoot.left < tab.boundsInRoot.right && node.boundsInRoot.right > tab.boundsInRoot.left }
                .filter { node -> node.boundsInRoot.bottom > top - clearance }
                .map { node ->
                    val what = node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ")
                        ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()
                    "$prefix\t„${what.take(40)}“ ${((top - node.boundsInRoot.bottom) / compose.density.density).toInt()} dp über der Lasche"
                }
                .toList()
        }
    }

    /** Grafiken gegen Texte desselben Fensters prüfen ([CoverFindings]). */
    private fun coverFindings(screen: String): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        return nodes.groupBy { node -> generateSequence(node) { it.parent }.last().id }.values
            .flatMap { window -> CoverFindings.findings(window, compose.density.density, screen) }
            .map { "${device.name}\tfs${(fontScale * 100).toInt()}\t$it".replace("\n", "⏎") }
    }

    /** Titelzeilen, Aktionen und Steuerzeilen des aktuellen Bildes prüfen ([AnatomyFindings]). */
    private fun anatomyFindings(screen: String): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        // Je Fenster getrennt: Ein Blatt liegt über dem Tab, seine Knöpfe stehen nicht „über“ dem
        // Text darunter, und `boundsInRoot` zweier Fenster sind nicht vergleichbar.
        return nodes.groupBy { node -> generateSequence(node) { it.parent }.last().id }.values
            .flatMap { window -> AnatomyFindings.findings(window, compose.density.density, screen) }
            .map { "${device.name}\tfs${(fontScale * 100).toInt()}\t$it" }
    }

    /**
     * `BEENDEN` (RN-45, Entscheidung 2026-12-01): In jedem laufenden Zustand des Ablaufs steht „Beenden“
     * bzw. im Countdown „Abbrechen“ ([FLOW_STOP_TAG]) da, mindestens 48 × 48 dp – auch in Ruhe-Ansicht
     * und bei „Beim Atmen dunkel“ – und nie unter dem Schleier ([FLOW_VEIL_TAG]). `SICHTBAR`: Was die
     * Mitte immer zeigen muss ([FLOW_KEY_TAG]: Phasenwort, „Wartet auf dich“, „Pausiert“, Zeit der
     * Stille), steht ganz im Bild, ohne Scrollen; was bei normaler Schrift dazugehört ([FLOW_DETAIL_TAG]:
     * „Wo bin ich?“, „Danach in die Stille“, „Letzte Runde …“) bis Schrift 1,3. Mit `running` im [snap].
     */
    private fun stopFindings(screen: String): List<String> {
        val prefix = "${device.name}\tfs${(fontScale * 100).toInt()}\tBEENDEN\t$screen"
        val nodes = compose.onAllNodes(hasTestTag(FLOW_STOP_TAG), useUnmergedTree = true).fetchSemanticsNodes()
        if (nodes.isEmpty()) return listOf("$prefix\t„Beenden“ fehlt")
        val min = MIN_TOUCH_DP * compose.density.density - 0.5f
        val small = nodes.filter { it.boundsInRoot.width < min || it.boundsInRoot.height < min }
            .map { "$prefix\t„Beenden“ ist ${(it.boundsInRoot.width / compose.density.density).toInt()} × ${(it.boundsInRoot.height / compose.density.density).toInt()} dp" }
        val veils = compose.onAllNodes(hasTestTag(FLOW_VEIL_TAG), useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }
        val covered = nodes.filter { node -> veils.any { it.overlaps(node.boundsInRoot) } }.map { "$prefix\t„Beenden“ liegt unter dem Schleier" }
        return small + covered + visibleFindings(screen)
    }

    /**
     * `FIGUR-FREI` (G3, G7; Bericht zum Test am S24, §4.3): Nichts schneidet die Atemfigur im Ablauf ([FLOW_FIGURE_TAG]) – kein
     * Fortschritt ([FLOW_PROGRESS_TAG]), kein Text, kein Bedienelement desselben Fensters, auch nicht im selben Rahmen. Vorher lag
     * der Fortschrittsring quer über der Glut-Welle, und kein Gate sah es: Beide waren Zeichnungen ohne Semantik. Ausgenommen sind,
     * was die Figur enthält (Rahmen, Mitte), und der Schleier der Ruhe (durchsichtig, nur Tippfläche). Seit der UX-Prüfung 2026-12-02
     * (Befund 12) gilt das auch in der Stille: Ihr Fortschritt ist eine Haarlinie unter der Bühne wie beim Atmen, kein Ring mehr um die Form.
     */
    private fun figureFindings(screen: String): List<String> {
        val prefix = "${device.name}\tfs${(fontScale * 100).toInt()}\tFIGUR-FREI\t$screen"
        val all = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        val forms = all.filter { it.config.getOrNull(SemanticsProperties.TestTag) == FLOW_FIGURE_TAG }
        val tolerance = compose.density.density
        return forms.flatMap { form ->
            val area = form.boundsInRoot
            val window = generateSequence(form) { it.parent }.last().id
            val around = generateSequence(form.parent) { it.parent }.map { it.id }.toSet()
            all.asSequence()
                .filter { generateSequence(it) { n -> n.parent }.last().id == window && it.id != form.id && it.id !in around }
                .filter { node -> generateSequence(node.parent) { it.parent }.none { it.id == form.id || it.config.getOrNull(SemanticsProperties.TestTag) == FLOW_VEIL_TAG } }
                .filter { it.config.getOrNull(SemanticsProperties.TestTag) != FLOW_VEIL_TAG }
                .filter { node ->
                    node.config.getOrNull(SemanticsProperties.TestTag) == FLOW_PROGRESS_TAG ||
                        node.config.getOrNull(SemanticsProperties.Text) != null ||
                        node.config.getOrNull(SemanticsActions.OnClick) != null
                }
                .filter { node ->
                    val cut = area.intersect(node.boundsInRoot)
                    cut.width > tolerance && cut.height > tolerance
                }
                .map { node ->
                    val what = node.config.getOrNull(SemanticsProperties.TestTag) ?: node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ")
                        ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()
                    "$prefix\t„$what“ liegt auf der Figur"
                }
                .toList()
        }
    }

    /** `SICHTBAR` (siehe [stopFindings]): ganz im Bild = die sichtbaren Grenzen sind die ganzen Grenzen. */
    private fun visibleFindings(screen: String): List<String> {
        val prefix = "${device.name}\tfs${(fontScale * 100).toInt()}\tSICHTBAR\t$screen"
        val tags = if (fontScale <= NO_SCROLL_MAX_FONT_SCALE) listOf(FLOW_KEY_TAG, FLOW_DETAIL_TAG) else listOf(FLOW_KEY_TAG)
        val tolerance = compose.density.density
        return tags.flatMap { tag -> compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes() }
            .filter { node ->
                val whole = Rect(node.positionInRoot, node.size.toSize())
                val shown = node.boundsInRoot
                shown.height < whole.height - tolerance || shown.width < whole.width - tolerance
            }
            .map { node ->
                val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()
                "$prefix\t„$text“ nicht ganz im Bild (scrollt weg)"
            }
    }

    /** Bedienelemente des aktuellen Bildes prüfen ([ControlFindings]). */
    private fun controlFindings(screen: String): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        val frame = compose.onNodeWithTag(SHOT).fetchSemanticsNode().boundsInRoot
        return ControlFindings.findings(nodes, frame, compose.density.density, screen)
            .map { "${device.name}\tfs${(fontScale * 100).toInt()}\t$it" }
    }

    /**
     * Liest von jedem gerenderten Text das Layout aus und meldet
     * - `WORTBRUCH`: Umbruch mitten im Wort oder vor Bindestrich/Satzzeichen (`badBreakAt`),
     * - `GETRENNT`: dasselbe mit `Hyphens.Auto` (Trennstrich gesetzt; zur Durchsicht),
     * - `ABGESCHNITTEN`: Text per Ellipse gekürzt oder über maxLines/Höhe hinaus ausgeblendet,
     * - `ZUGESCHNITTEN`: eine runde Form (clip) schneidet Glyphen an ([TextClipFindings]).
     */
    private fun textBreaks(screen: String): List<String> {
        val nodes = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        return nodes.flatMap { node ->
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            layouts.flatMap { layout ->
                val text = layout.layoutInput.text.text
                val hyphenated = layout.layoutInput.style.hyphens == Hyphens.Auto
                val breaks = (0 until layout.lineCount - 1).mapNotNull { line ->
                    val end = layout.getLineEnd(line)
                    // Szenen v3: Auch eine Zeile, die mit „·“ endet, ist ein falscher Umbruch (LAYOUT-03,
                    // TEXT-10); [badBreakAt] prüft nur Zeilenanfänge. Nur v3, die geparkten Seiten von 2.11 nicht.
                    val dotAtEnd = screen.startsWith(V3_PREFIX) && text.substring(0, end).trimEnd().endsWith(DOT_SEPARATOR)
                    if (!badBreakAt(text, end) && !dotAtEnd) return@mapNotNull null
                    val kind = if (hyphenated) "GETRENNT" else "WORTBRUCH"
                    "$kind\t$screen\t…${text.substring(maxOf(0, end - 30), end)}|${text.substring(end, minOf(text.length, end + 20))}…"
                }
                // Nicht hasVisualOverflow: das meldet schon Subpixel-Überhang einzelner Glyphen
                // („M“ in den Wochentagen), der nicht sichtbar ist. Gezählt wird nur Text, der
                // per Ellipse gekürzt oder durch maxLines/Höhe ganz ausgeblendet wird.
                val last = layout.lineCount - 1
                val truncated = last >= 0 &&
                    (layout.isLineEllipsized(last) || layout.getLineEnd(last, visibleEnd = true) < text.trimEnd().length)
                val clipped = if (truncated) listOf("ABGESCHNITTEN\t$screen\t$text") else emptyList()
                // Laufschrift im Kopf v3: Nach ihrem einen Lauf bleibt stehen, was in ihre Hülle passt. Zeigt sie dann
                // weniger als [MARQUEE_MIN_CHARS] Zeichen („Abe“ neben „gespeichert“ und ▦), ist der Name praktisch weg.
                val marqueeStump = marqueeStump(node, layout, text)?.let { listOf("ABGESCHNITTEN\t$screen\tLaufschrift zeigt nur $it Zeichen: $text") }.orEmpty()
                breaks + clipped + marqueeStump
            } + TextClipFindings.findings(node).map { "ZUGESCHNITTEN\t$screen\t$it" }
        }.map { "${device.name}\tfs${(fontScale * 100).toInt()}\t$it".replace("\n", "⏎") }
    }

    /**
     * Wie viele Zeichen eine Laufschrift im Kopf v3 ([MARQUEE_TITLE_TAG]) sichtbar lässt, wenn es weniger als
     * [MARQUEE_MIN_CHARS] (bzw. der ganze Text) sind; sonst null. Die Breite des Knotens ist die Hülle der Laufschrift,
     * das Textlayout der ganze Text.
     */
    private fun marqueeStump(node: SemanticsNode, layout: TextLayoutResult, text: String): Int? {
        if (node.config.getOrNull(SemanticsProperties.TestTag) != MARQUEE_TITLE_TAG || text.isEmpty()) return null
        val full = layout.size.width.toFloat()
        val shown = node.boundsInRoot.width
        if (full <= 0f || shown >= full - 1f) return null
        val chars = (shown / (full / text.length)).toInt()
        return chars.takeIf { it < minOf(text.length, MARQUEE_MIN_CHARS) }
    }
}
