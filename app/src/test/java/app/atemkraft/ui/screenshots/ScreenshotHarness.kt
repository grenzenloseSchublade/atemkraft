package app.atemkraft.ui.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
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
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import app.atemkraft.R
import app.atemkraft.data.SavedPattern
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.RandomPatternGenerator
import app.atemkraft.ui.SilentPreviewSound
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.ablauf.FLOW_DETAIL_TAG
import app.atemkraft.ui.ablauf.FLOW_KEY_TAG
import app.atemkraft.ui.ablauf.FLOW_STOP_TAG
import app.atemkraft.ui.ablauf.FLOW_VEIL_TAG
import app.atemkraft.ui.components.CARD_HEADER_TAG
import app.atemkraft.ui.components.CHIP_TEXT_TAG
import app.atemkraft.ui.components.LocalCompactHeight
import app.atemkraft.ui.components.MARQUEE_TEXT_TAG
import app.atemkraft.ui.components.TITLE_ROW_TITLE_TAG
import app.atemkraft.ui.components.badBreakAt
import app.atemkraft.ui.components.v3.MARQUEE_TITLE_TAG
import app.atemkraft.ui.meditation.MeditationHeader
import app.atemkraft.ui.meditation.MeditationScreen
import app.atemkraft.ui.navigation.AppTabBar
import app.atemkraft.ui.navigation.AppTabRail
import app.atemkraft.ui.navigation.HideableTabBar
import app.atemkraft.ui.navigation.LocalTabBarState
import app.atemkraft.ui.navigation.TabBarState
import app.atemkraft.ui.navigation.TabBarToggle
import app.atemkraft.ui.navigation.TopTab
import app.atemkraft.ui.patterns.PATTERN_INFO_TAG
import app.atemkraft.ui.patterns.PATTERN_TOOLBAR_TAG
import app.atemkraft.ui.patterns.PatternEditorActions
import app.atemkraft.ui.patterns.PatternEditorScreen
import app.atemkraft.ui.patterns.PatternEditorState
import app.atemkraft.ui.patterns.curve.CurveAxisSeconds
import app.atemkraft.ui.patterns.curve.CurveHeightRange
import app.atemkraft.ui.patterns.rememberPatternEditorState
import app.atemkraft.ui.theme.AtemkraftTheme
import app.atemkraft.ui.theme.DarkSurface
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.Sizes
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
import org.junit.Test
import org.junit.rules.TestName
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

/** Tabs der unteren Leiste: dieselbe Liste wie in der App ([TopTab]). */
internal typealias Tab = TopTab

/**
 * Gemeinsamer Rahmen der Screenshot-Gates ([ScreenshotTest] über die Breiten, [DeviceFitTest]
 * über die Gerätehöhen): Aufnahme, [TabFrame] und die Prüfungen, die bei jedem Befund fehlschlagen.
 *
 * Screenshots aller Screens auf typischen Gerätebreiten und Schriftgrößen (A-12, LAYOUT-03).
 * Läuft auf der JVM (Robolectric), kein Gerät nötig. Listen-Screens werden mit großer Höhe
 * gerendert, damit der gesamte Scroll-Inhalt auf einem Bild steht; Vollbild-Sessions in
 * echter Gerätehöhe. Screens in Gerätehöhe, die in der App im Scaffold liegen, bekommen die
 * Leisten der App mit ([TabFrame]): Statusleiste, Tab-Leiste und Systemnavigation – sonst
 * überschätzt das Bild den Platz um rund 150 dp.
 *
 * Der Meditations-Tab scrollt bis fontScale 1,3 nicht (LAYOUT-08, `SCROLLT`); „Klang & Stimme“
 * liegt im Bottom Sheet und ändert die Seite nicht. Die Layout-Grammatik der Bausteine prüft
 * [AnatomyFindings] (`ANATOMIE`, STYLEGUIDE §4.5).
 *
 * Endlos-Animationen stehen still (FrozenInfiniteAnimations).
 *
 * Bilder erzeugen: `scripts/build.sh recordRoborazziDebug` → `app/build/outputs/roborazzi/`.
 * Referenzbilder ([snap] mit `reference`) liegen dagegen im Repo unter `app/src/test/screenshots/`
 * und werden bei jedem Testlauf aus `scripts/check.sh` verglichen (`verifyRoborazziDebug`, A-12);
 * alle anderen Bilder nimmt Roborazzi nur beim Aufnehmen auf und vergleicht sie nie.
 */
abstract class ScreenshotHarness(protected val device: Device, protected val fontScale: Float) {

    companion object {
        internal const val SHOT = "screenshot"

        /** Mindestgröße einer Tippfläche (dp), hier für „Beenden“ ([stopFindings]). */
        private const val MIN_TOUCH_DP = 48

        /** Höhe für Listen-Screens bei fontScale 1,0; wächst mit der Schrift. */
        private const val TALL_DP = 4000

        // Leisten um den Scaffold-Inhalt (Robolectric liefert keine echten Insets, daher Annahmen
        // für den ungünstigen Fall): Statusleiste und 3-Tasten-Navigation, wie oft bei Samsung.
        // Tab-Leiste (80 dp) und Trennlinie rendert TabFrame echt.
        private const val STATUS_BAR_DP = 24
        private const val SYSTEM_NAV_DP = 48

        /** Bis zu dieser Schriftgröße prüft der Muster-Editor hart, dass Kurve und Werkzeugleiste ohne Scrollen dastehen. */
        private const val COMPACT_EDITOR_MAX_FONT_SCALE = 1.3f

        /** Bottom Sheets (Vorlagen, Klang & Stimme, Muster des Tages, Anpassen, v3 Schicht): eigenes Fenster, also Fenster in Gerätegröße wie die Dialoge ([setUp]). */
        private val SHEET_TESTS = listOf("patternEditorTemplates", "meditationSoundSheet", "dailyPatternSheet", "detailAdjustSheet", "v3Schicht", "v3RaumWie", "v3Mehr", "v3TutMirGut", "v3Konflikt", "v3TonUndWelle", "v3EinstellungenLeeren", "v3Uhrzeit", "v3KlangStimme", "v3TafelBlaetter", "v3Anpassen", "v3Eintrag", "v3MusterDesTages", "v3EditorSpeichern", "v3WissenBlaetter", "v3SicherungVorschau")

        /** Blätter im breitesten Fenster der Matrix (412 dp, Gerätehöhe): Tests, deren Name so beginnt (v3 Anpassen bei Schrift 2,0). */
        private const val WIDE_SHEET_TEST = "wideSheet"
        internal const val WIDE_SHEET_DP = 412

        /** Bis zu dieser Schriftgröße scrollt der Meditations-Tab nicht; bei 2,0 darf er (Notlösung). */
        private const val NO_SCROLL_MAX_FONT_SCALE = 1.3f

        /** Szenen der Vorschau v3 und ihr Trennpunkt (Zeile endet mit „·“, nur dort geprüft). */
        private const val V3_PREFIX = "v3_"

        /** So viele Zeichen muss eine Laufschrift im Kopf v3 nach ihrem Lauf mindestens zeigen (LAYOUT-03). */
        private const val MARQUEE_MIN_CHARS = 6
        private const val DOT_SEPARATOR = '·'

        /** Ordner der Referenzbilder im Repo, relativ zum Arbeitsordner des Tests (app/). */
        private const val REFERENCE_DIR = "src/test/screenshots"

        /**
         * Referenzbilder in halber Auflösung: Ein verschobenes Element oder eine andere Farbe fällt
         * genauso auf, das Repo wächst bei jeder Neuaufnahme aber nur um ein Viertel.
         */
        // Lazy: Der Runner liest die Parameter außerhalb der Robolectric-Umgebung, dort ließe sich
        // RoborazziOptions nicht anlegen.
        private val referenceOptions by lazy { RoborazziOptions(recordOptions = RoborazziOptions.RecordOptions(resizeScale = 0.5)) }

        /** Alle anderen Bilder nur beim Aufnehmen schreiben, nie vergleichen (keine Referenz im Repo). */
        @OptIn(ExperimentalRoborazziApi::class)
        private val gateOptions by lazy {
            RoborazziOptions(taskType = if (roborazziSystemPropertyTaskType().isRecording()) RoborazziTaskType.Record else RoborazziTaskType.None)
        }

        // Feste Werte statt „heute“, damit die Bilder reproduzierbar sind.
        internal val DAY = LocalDate.of(2026, 10, 3)
        internal val daily = RandomPatternGenerator.forEpochDay(DAY.toEpochDay())
        internal val saved = listOf(11L, 42L, 7L).map(RandomPatternGenerator::forSeed)
            .mapIndexed { i, p -> SavedPattern(id = i + 1L, exercise = p.exercise, spec = p.spec) } +
            customPattern(id = 4L)

        /** Ein im Editor frei gestaltetes Muster (Ein 4, Halten 1, Aus 6) mit langem, frei gewähltem Namen. */
        private fun customPattern(id: Long): SavedPattern {
            val pattern = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 1), FreePhase(FreePhaseType.OUT, 6)))
            val name = "Abendruhe nach dem Spaziergang am See"
            return SavedPattern(
                id = id,
                exercise = GeneratedExercises.exerciseFrom(pattern, "muster-$id", name, minutes = 5),
                spec = PatternSpec(4.0, 1.0, 6.0, null, activating = false),
                origin = PatternOrigin.CUSTOM,
                minutes = 5,
                pattern = pattern,
            )
        }

        /** Vorlage „Startpunkt“ nach ihrer Beschriftung. */
        internal fun template(label: String) = FreePatternTemplates.all.single { it.label == label }.pattern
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

    @get:Rule
    val testName = TestName()

    /** Fenster (Breite, Höhe in dp) der Dialog-Aufnahmen: Gerätegröße. */
    protected val windowDp get() = device.widthDp to device.heightDp

    @Before
    fun setUp() {
        // Dialoge messen sich am Fenster, nicht am Testknoten: Für sie Gerätegröße statt des
        // hohen Testfensters. Vor setContent, weil der Wechsel die Activity neu erzeugt.
        if (testName.methodName.startsWith(WIDE_SHEET_TEST)) {
            RuntimeEnvironment.setQualifiers("w${WIDE_SHEET_DP}dp-h${windowDp.second}dp-xhdpi")
        } else if (testName.methodName.startsWith("safetyDialog") || SHEET_TESTS.any(testName.methodName::startsWith)) {
            RuntimeEnvironment.setQualifiers("w${windowDp.first}dp-h${windowDp.second}dp-xhdpi")
        }
        // Schriftgröße wie in den Android-Einstellungen, über die echte Konfiguration: Ab
        // Android 14 skaliert das System nichtlinear (große Schrift wächst weniger), das bildet
        // nur der FontScaleConverter der Plattform ab, nicht ein linearer Density-Override.
        RuntimeEnvironment.setFontScale(fontScale)
        compose.setContent {
            AtemkraftTheme {
                // Breite/Höhe wie auf dem Gerät.
                Box(
                    Modifier
                        .requiredSize(currentWidthDp.dp, currentHeightDp.dp)
                        .testTag(SHOT),
                ) {
                    // Wie der App-Rahmen: unter [Sizes.CompactHeightMax] gilt das Querformat-Layout.
                    CompositionLocalProvider(LocalCompactHeight provides (currentHeightDp > 0 && currentHeightDp < Sizes.CompactHeightMax.value)) {
                        current?.invoke()
                    }
                }
            }
        }
    }

    /**
     * [prepare] läuft nach dem Setzen des Inhalts und vor der Aufnahme (z. B. etwas aufklappen).
     * Mit [tab] liegt der Inhalt wie in der App über Tab-Leiste und Systemleisten ([TabFrame],
     * dann in Gerätehöhe bzw. [frameHeightDp]); [noScroll] prüft, dass die Seite bis
     * [NO_SCROLL_MAX_FONT_SCALE] nicht scrollt.
     * [screen] nimmt den ganzen Bildschirm samt eigener Fenster auf (Dialoge); das Fenster muss
     * dafür Gerätegröße haben ([deviceWindow]).
     * [export] bekommt das Bild des Testknotens unabhängig vom Roborazzi-Modus (Store-Bilder,
     * [StoreScreenshotTest]).
     * Mit [reference] ist das Bild ein Referenzbild im Repo: `verifyRoborazziDebug` schlägt fehl,
     * wenn es fehlt oder sich ein Pixel ändert; `recordRoborazziDebug` nimmt es neu auf.
     */
    @OptIn(ExperimentalRoborazziApi::class)
    protected fun snap(
        name: String,
        heightDp: Int = tallDp,
        widthDp: Int = device.widthDp,
        tab: Tab? = null,
        tabBar: Boolean = true,
        frameHeightDp: Int = device.heightDp,
        noScroll: Boolean = false,
        screen: Boolean = false,
        prepare: () -> Unit = {},
        measure: () -> List<String> = { emptyList() },
        export: ((ImageBitmap) -> Unit)? = null,
        reference: Boolean = false,
        running: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        currentWidthDp = widthDp
        currentHeightDp = if (tab == null) heightDp else frameHeightDp
        current = if (tab == null) content else ({ TabFrame(tab, tabBar, content) })
        prepare()
        val scale = (fontScale * 100).toInt()
        val dir = "${roborazziSystemPropertyOutputDirectory()}/${device.name}/fs$scale"
        val image = "${if (reference) REFERENCE_DIR else roborazziSystemPropertyOutputDirectory()}/${device.name}/fs$scale/$name.png"
        val options = if (reference) referenceOptions else gateOptions
        if (screen) {
            compose.waitForIdle()
            captureScreenRoboImage(image, options)
        } else {
            compose.onNodeWithTag(SHOT).captureRoboImage(image, options)
        }
        export?.invoke(compose.onNodeWithTag(SHOT).captureToImage())
        // Befunde neben dem Bild ablegen (überschreibt den letzten Lauf); Übersicht per
        // `cat app/build/outputs/roborazzi/*/*/*.tsv`.
        val findings = textBreaks(name)
        val controls = controlFindings(name) + if (running) stopFindings(name) else emptyList()
        val anatomy = anatomyFindings(name) + if (tab != null && tabBar) firstHeadFindings(name) else emptyList()
        val covers = coverFindings(name)
        val checked = fontScale <= NO_SCROLL_MAX_FONT_SCALE
        val scrolls = if (noScroll && checked) scrollFindings(name) else emptyList()
        val measured = measure()
        // Ohne Aufnahme (normaler Testlauf) legt Roborazzi den Ordner nicht an.
        File(dir).mkdirs()
        File("$dir/$name.tsv").writeText((findings + controls + anatomy + covers + scrolls + measured).joinToString("") { "$it\n" })
        wordBreaks += findings
        controlProblems += controls
        anatomyProblems += anatomy
        coverProblems += covers
        scrollProblems += scrolls
        current = null
    }

    /**
     * Rahmen wie im Scaffold der App: Statusleiste oben, darunter der Inhalt im Rest, unten
     * Trennlinie und [AppTabBar] mit [selected] markiert – ohne [tabBar] eine Seite der Tiefe wie
     * in der App: Leiste ab Werk offen ([HideableTabBar], E4 2026-11-25; im niedrigen Fenster
     * eingeklappt, [TabBarState.compact]), darüber der Griff
     * ([TabBarToggle]) auf der Oberkante der Startleiste bzw. der unteren Leisten; ein Tipp darauf
     * klappt die Leiste ein –,
     * darunter die Systemnavigation (in der App reicht die Leistenfläche bis dorthin).
     */
    @Composable
    private fun TabFrame(selected: Tab, tabBar: Boolean, content: @Composable () -> Unit) {
        // Wie die App: im niedrigen Fenster (360 × 640, quer) in der Tiefe ab Werk eingeklappt.
        val state = remember {
            TabBarState().apply {
                compact = currentHeightDp < Sizes.TabBarOpenMinHeight.value
                enter(onTab = tabBar, tab = selected)
            }
        }
        // Ein Inhalt für beide Rahmen (der Zustand des Inhalts bleibt erhalten).
        val slot = remember(content) { movableContentOf(content) }
        // Quer (niedriges Fenster): Rail links, immer sichtbar, kein Griff – wie der App-Rahmen.
        if (LocalCompactHeight.current) {
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Spacer(Modifier.height(STATUS_BAR_DP.dp))
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    AppTabRail(selected = selected, onTap = {}, windowInsets = WindowInsets(0))
                    Box(Modifier.weight(1f).fillMaxHeight().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = Dimens.ContentMaxWidth)) { slot() }
                }
                Spacer(Modifier.fillMaxWidth().height(SYSTEM_NAV_DP.dp).background(DarkSurface))
            }
            return
        }
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Spacer(Modifier.height(STATUS_BAR_DP.dp))
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    CompositionLocalProvider(LocalTabBarState provides state.takeUnless { tabBar }) { slot() }
                }
                // Wie der Rahmen der App (Scaffold-bottomBar); die Systemnavigation steht hier darunter.
                Column(Modifier.onGloballyPositioned { state.bottomBarTop = it.positionInRoot().y }) {
                    HideableTabBar(visible = tabBar || !state.collapsed, systemInsets = WindowInsets(0)) { TabNavigation(selected) }
                    Spacer(Modifier.fillMaxWidth().height(SYSTEM_NAV_DP.dp).background(DarkSurface))
                }
            }
            if (!tabBar) TabBarToggle(state, Modifier.align(Alignment.TopCenter))
        }
    }

    /** Die Tab-Leiste der App ([AppTabBar] aus [TopTab]: Icons, Beschriftungen, Reihenfolge). */
    @Composable
    private fun TabNavigation(selected: Tab) {
        AppTabBar(selected = selected, onTap = {})
    }

    private val wordBreaks = mutableListOf<String>()
    private val controlProblems = mutableListOf<String>()
    private val anatomyProblems = mutableListOf<String>()
    private val coverProblems = mutableListOf<String>()
    private val scrollProblems = mutableListOf<String>()
    private val compactProblems = mutableListOf<String>()

    /**
     * MUSTER-10 (Nachtrag 5): Im Muster-Editor stehen Kopf, Werte, Kurve, Vorschau und Werkzeugleiste
     * (gewählte Phase mit Stepper und Papierkorb, + Ein / + Halten / + Aus) ohne Scrollen ganz im
     * Bild – auf jedem Gerät der Matrix bis fontScale [COMPACT_EDITOR_MAX_FONT_SCALE] hart geprüft,
     * ohne Tab-Leiste (Tiefe, Nutzer 2026-10-23); bei 2,0 nur gemessen. Überall ein Fehler: Die
     * Seite scrollt, obwohl die Mindesthöhe der Kurve gepasst hätte, oder die Kurve ist nicht so
     * hoch, wie der Platz erlaubt.
     */
    @After
    fun editorCompact() {
        if (compactProblems.isNotEmpty()) {
            fail("Muster-Editor: Kurve oder Werkzeugleiste nicht ohne Scrollen sichtbar (MUSTER-10):\n" + compactProblems.joinToString("\n"))
        }
    }

    /**
     * Misst im Muster-Editor, wie weit Kurve und Werkzeugleiste in den sichtbaren Teil der
     * Scroll-Fläche reichen, und die Höhe der Kurve gegen ihre Spanne (Mindest- bis volle Höhe):
     * Befund `KOMPAKT` (passt), `KOMPAKT_FEHLT` als Fehler ([compactProblems]) oder
     * `KOMPAKT_SCROLLT` (nur gemessen). Fehler, wo [hard]: Es passt nicht, oder die Kurve ist nicht
     * so hoch wie der freie Platz erlaubt (geklemmt auf ihre Spanne). Ohne [hard] ist es immer noch
     * ein Fehler, wenn die Seite scrollt, obwohl die Mindesthöhe der Kurve gepasst hätte. Die Zeile
     * nennt die gezeigte Fassung der Werte über der Kurve (MUSTER-10: kürzer statt umbrochen).
     * Alle Werte ab Oberkante der Scroll-Fläche, in dp.
     */
    protected fun editorFit(
        screen: String,
        hard: Boolean = fontScale <= COMPACT_EDITOR_MAX_FONT_SCALE,
    ): List<String> {
        // Ungeschnittene Lage (boundsInRoot wäre auf den sichtbaren Teil beschnitten).
        fun SemanticsNode.unclipped() = Rect(positionInRoot, size.toSize())
        val viewport = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNode().unclipped()
        val curveNode = compose.onNode(SemanticsMatcher.keyIsDefined(CurveAxisSeconds)).fetchSemanticsNode()
        val curve = curveNode.unclipped()
        val range = curveNode.config[CurveHeightRange]
        val toolbar = compose.onNodeWithTag(PATTERN_TOOLBAR_TAG).fetchSemanticsNode().unclipped()
        // Gezeigte Fassung der Werte über der Kurve.
        val info = compose.onNodeWithTag(PATTERN_INFO_TAG, useUnmergedTree = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].joinToString { it.text.replace('\u00A0', ' ').replace("\u2060", "") }
        val density = compose.density.density
        fun dp(px: Float) = (px / density).roundToInt()
        // Platz für die Kurve: sichtbare Höhe minus alles darüber und Werkzeugleiste darunter; dazu
        // die Tippfläche des Griffs der Tab-Leiste über der Startleiste, wo die Kurve dann noch ihre
        // Mindesthöhe hat (der Editor gibt diese Reserve als Erstes her).
        val grip = Dimens.TabBarGripClearance.value * compose.density.density
        val room = viewport.height - (curve.top - viewport.top) - (toolbar.bottom - curve.bottom)
        val reserved = room - grip >= range.start - 0.5f
        val free = if (reserved) room - grip else room
        val expected = free.coerceIn(range.start, range.endInclusive)
        val heightRight = abs(curve.height - expected) <= 1f
        val fits = curve.top >= viewport.top && toolbar.bottom <= viewport.bottom - (if (reserved) grip else 0f) + 0.5f
        val minWouldFit = free >= range.start - 0.5f
        val kind = when {
            fits && heightRight -> "KOMPAKT"
            (minWouldFit && !fits) || !heightRight -> "KOMPAKT_FEHLT"
            hard -> "KOMPAKT_FEHLT"
            else -> "KOMPAKT_SCROLLT"
        }
        val line = "${device.name}\tfs${(fontScale * 100).toInt()}\t$kind\t$screen\tKurve ${dp(curve.top - viewport.top)}–${dp(curve.bottom - viewport.top)} dp " +
            "(Höhe ${dp(curve.height)} dp, Spanne ${dp(range.start)}–${dp(range.endInclusive)} dp, frei ${dp(free)} dp), " +
            "Werkzeugleiste bis ${dp(toolbar.bottom - viewport.top)} dp von ${dp(viewport.height)} dp (Rest ${dp(viewport.bottom - toolbar.bottom)} dp, Griff ${if (reserved) "frei" else "über der Leiste"}), " +
            "Werte „$info“"
        if (kind == "KOMPAKT_FEHLT") compactProblems += line
        return listOf(line)
    }

    /**
     * Kantenlänge des Zeitrings (der Regler mit `SetProgress`) in dp, als Befund `RING` – zum
     * Vergleich der Ringgröße über Geräte und Schriftgrößen.
     */
    protected fun meditationRing(screen: String): List<String> {
        val ring = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)).fetchSemanticsNode()
        val side = (ring.size.width / compose.density.density).roundToInt()
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tRING\t$screen\t$side dp")
    }

    /** LAYOUT-08: Der Meditations-Tab scrollt bis fontScale 1,3 nicht. */
    @After
    fun noScroll() {
        if (scrollProblems.isNotEmpty()) {
            fail("Seite scrollt, obwohl sie in die Gerätehöhe passen muss (LAYOUT-08):\n" + scrollProblems.joinToString("\n"))
        }
    }

    /** Jede senkrechte Scroll-Fläche im Bild mit Scroll-Weg > 0 (Befund `SCROLLT`, Weg in dp). */
    private fun scrollFindings(screen: String): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            .fetchSemanticsNodes()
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
            fail("Bedienelement zu klein, ohne Klick-Aktion oder abgeschnitten, „Beenden“ fehlt oder verdeckt, Kern der Mitte nicht im Bild (A11Y-05, A11Y-02, LAYOUT-05, BEENDEN, SICHTBAR):\n" + controlProblems.joinToString("\n"))
        }
    }

    /** STYLEGUIDE §4.5: Jeder Baustein folgt seiner Anatomie – Glyphen auf der Titelzeile und bündig, Text läuft unter Aktionen durch, Zeilen ≥ 48 dp. */
    @After
    fun anatomy() {
        if (anatomyProblems.isNotEmpty()) {
            fail("Baustein verletzt die Layout-Grammatik (STYLEGUIDE §4.5, ANATOMIE; §4.3, ERSTER_KOPF):\n" + anatomyProblems.joinToString("\n"))
        }
    }

    /** LAYOUT-03: Keine Grafik liegt über Text (SA-01, Figur „Ein Atemzug“ bei Schrift 2,0). */
    @After
    fun nothingCovered() {
        if (coverProblems.isNotEmpty()) {
            fail("Grafik liegt über Text (LAYOUT-03, UEBERDECKT):\n" + coverProblems.joinToString("\n"))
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
     * `ERSTER_KOPF` (STYLEGUIDE §4.3, Tab): Auf einer Tab-Seite ist der erste Eintrag unter dem
     * Seitentitel Inhalt, nie ein Abschnittskopf (`SectionHeader`/`GroupLabel`, Titel mit
     * [TITLE_ROW_TITLE_TAG] außerhalb einer Karte [CARD_HEADER_TAG]) – der Seitentitel benennt
     * schon. Erster Eintrag ist der oberste Text unter der Kopfzeile (Knoten mit `paneTitle`).
     * Eine tippbare Einstiegszeile in Kopf-Bauart („Weiter: Box-Atmung ›“, `SectionHeader` mit
     * `onClick`) ist Inhalt, kein Abschnittskopf (Seitenkonzept 2026-11-26, SEITE-06). Gilt für den
     * Anfang der Seite: Ist die Liste gescrollt (etwa nach „Mehr: … ›“), steht oben zu Recht eine
     * klebende Überschrift.
     */
    private fun firstHeadFindings(screen: String): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher("alle") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        if (nodes.any { (it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.value?.invoke() ?: 0f) > 0f }) return emptyList()
        val header = nodes.firstOrNull { it.config.getOrNull(SemanticsProperties.PaneTitle) != null } ?: return emptyList()
        val headerIds = generateSequence(listOf(header)) { level -> level.flatMap { it.children }.takeIf { it.isNotEmpty() } }.flatten().map { it.id }.toSet()
        val below = header.boundsInRoot.bottom - 1f
        // Nur das Fenster der Seite: Ein offenes Blatt ist ein eigenes Fenster, sein Titel kein Kopf der Seite.
        val pageRoot = generateSequence(header) { it.parent }.last().id
        val first = nodes
            .filter { generateSequence(it) { n -> n.parent }.last().id == pageRoot }
            .filter { it.id !in headerIds && it.layoutInfo.isPlaced && it.config.getOrNull(SemanticsProperties.Text) != null && it.boundsInRoot.top >= below }
            .minByOrNull { it.boundsInRoot.top } ?: return emptyList()
        val tags = generateSequence(first) { it.parent }.mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.toList()
        val sectionHead = TITLE_ROW_TITLE_TAG in tags && CARD_HEADER_TAG !in tags
        val entry = generateSequence(first) { it.parent }.any { SemanticsActions.OnClick in it.config }
        if (!sectionHead || entry) return emptyList()
        val text = first.config[SemanticsProperties.Text].joinToString(" ")
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tERSTER_KOPF\t$screen\t„$text“ steht als Abschnittskopf direkt unter dem Seitentitel")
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
     * - `CHIP_UMBRUCH`: Chip-Text über mehr als eine Zeile (z. B. zweiter Chip zusammengedrückt),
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
                    // Vorschau v3: Auch eine Zeile, die mit „·“ endet, ist ein falscher Umbruch (LAYOUT-03,
                    // TEXT-10); [badBreakAt] prüft nur Zeilenanfänge. Nur v3, die Bilder von 2.11 bleiben gleich.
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
                // Ausnahme (LAYOUT-03): Laufschrift-Titel enden nach ihrem Lauf mit „…“.
                val marqueeDone = node.config.getOrNull(SemanticsProperties.TestTag) == MARQUEE_TEXT_TAG && layout.lineCount == 1
                val clipped = if (truncated && !marqueeDone) listOf("ABGESCHNITTEN\t$screen\t$text") else emptyList()
                // Laufschrift im Kopf v3: Nach ihrem einen Lauf bleibt stehen, was in ihre Hülle passt. Zeigt sie dann
                // weniger als [MARQUEE_MIN_CHARS] Zeichen („Abe“ neben „gespeichert“ und ▦), ist der Name praktisch weg.
                val marqueeStump = marqueeStump(node, layout, text)?.let { listOf("ABGESCHNITTEN\t$screen\tLaufschrift zeigt nur $it Zeichen: $text") }.orEmpty()
                // Chips bleiben einzeilig; zu viele Chips brechen zwischen den Chips um (TitleWithChips).
                val chipWrap = node.config.getOrNull(SemanticsProperties.TestTag) == CHIP_TEXT_TAG && layout.lineCount > 1
                breaks + clipped + marqueeStump + if (chipWrap) listOf("CHIP_UMBRUCH\t$screen\t$text") else emptyList()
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

    @Composable
    protected fun EditSaved() {
        val custom = saved.last()
        Editor { PatternEditorState.forEdit(it, custom.id, custom.pattern, custom.minutes, custom.exercise.name) }
    }

    @Composable
    protected fun Editor(create: (namePrefix: String) -> PatternEditorState) {
        PatternEditorScreen(
            state = rememberPatternEditorState(create = create),
            actions = PatternEditorActions(onSave = {}, onStart = { _, _ -> }, onOpenLore = {}, onBack = {}),
            // Ohne echten Ton: Die Vorschau-Aufnahme spielt sonst Töne über Robolectric.
            soundOutput = { SilentPreviewSound },
        )
    }

    @Composable
    protected fun MeditationTab(config: MeditationConfig, gongIntervalMin: Int = 5) {
        MeditationScreen(
            initialConfig = config,
            speechAvailable = true,
            gongIntervalMin = gongIntervalMin,
            header = MeditationHeader(onOpenSettings = {}, onMarkedChange = {}),
            onDurationTick = {},
            onStart = {},
        )
    }
}
