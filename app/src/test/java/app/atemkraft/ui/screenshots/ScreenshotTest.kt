package app.atemkraft.ui.screenshots

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.breathRhythm
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.ablauf.FLOW_FIGURE_TAG
import app.atemkraft.ui.ablauf.FLOW_KEY_TAG
import app.atemkraft.ui.ablauf.FLOW_STOP_TAG
import app.atemkraft.ui.ablauf.StilleSheet
import app.atemkraft.ui.components.v3.ADJUST_ROW_TAG
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.EmberFill
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.editor.EditorInitial
import app.atemkraft.ui.editor.EditorUiState
import app.atemkraft.ui.einstellungen.EinstellungenInitial
import app.atemkraft.ui.einstellungen.EinstellungenTeil
import app.atemkraft.ui.einstellungen.ErinnerungSystem
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.meins.DailyStatus
import app.atemkraft.ui.meins.LogbuchInitial
import app.atemkraft.ui.raum.SafetyAsk
import app.atemkraft.ui.tafel.TafelSheets
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.AtemraumTheme
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt
import app.atemkraft.feature.ablauf.R as AblaufR
import app.atemkraft.feature.uebungen.R as UebungenR

/**
 * Alle Seiten durch alle Gates des [ScreenshotHarness] (Tests verschlankt 2026-12-05, vorher 55 Tests und `MidFontScaleTest`):
 *
 * - **G1 [katalog]:** der Szenen-Katalog ([szenen]) – jede Seite, jedes Blatt und jeder Ablauf in den Zuständen, die eigene Texte
 *   oder einen eigenen Aufbau haben – auf 360 dp bei Schrift 1,0 und 2,0 (der ungünstigste Fall für Wortbruch und Abschneiden),
 *   Lese-, Editor- und Zahlen-Szenen auch bei 1,3 und 1,5 (knapp unter und an der Schwelle, ab der vor Zeilen nichts mehr steht),
 *   Blätter und breite Seiten bei 2,0 auch 412 dp breit, die Nachfrage „Wirklich beenden?“ auch quer.
 * - **G2 [jedeUebung]:** die Tafel jeder eingebauten Übung und die Sicherheitsfrage jeder intensiven, bei Schrift 2,0 – so laufen
 *   alle Texte der Übungen durch die Gates.
 * - **G3 [quer]:** quer bleibt auf jeder Seite mit scrollendem Inhalt mindestens [MIN_VISIBLE_DP] davon sichtbar (SEITE-03).
 * - **G4 [gegenprobe]:** je Gate eine absichtlich fehlerhafte Mini-Szene, die gefunden werden muss, und eine richtige, die nicht
 *   gemeldet wird. Hört ein Gate still auf zu finden, bleiben sonst alle Szenen grün.
 *
 * Ein Befund nennt Gerät, Schrift, Gate und Szene (`.tsv` neben dem Bild, `recordRoborazziDebug`). Jeder Lauf hat ein [Fenster];
 * Blätter und Dialoge messen sich am Fenster, deshalb laufen sie in einem Fenster in Gerätegröße. Gerätegrößen prüft [RaumMatrixTest].
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Fenster groß genug für die höchste Seite (fontScale 2,0); gerendert wird nur der Testknoten.
@Config(qualifiers = "w412dp-h8000dp-xhdpi")
class ScreenshotTest(private val fall: Fall) : ScreenshotHarness(fall.device, fall.fontScale) {

    /**
     * Fenster eines Laufs: [HOCH] das hohe Testfenster (Seiten, auch in Gerätehöhe), [GERAET] Gerätegröße (Blätter und Dialoge,
     * Aufnahme des ganzen Bildschirms), [BREIT] dasselbe 412 dp breit, [QUER_BLATT] das Gerät gedreht, [QUER] breit für die Seiten
     * quer ([quer]: Im schmalen Fenster sähe das Bild nur die Mitte der Szene, die Gates aber alles).
     */
    enum class Fenster { HOCH, GERAET, BREIT, QUER_BLATT, QUER }

    /** Ein Lauf der Matrix: Fenster, Gerät, Schrift. */
    data class Fall(val fenster: Fenster, val device: Device, val fontScale: Float) {
        override fun toString() = "${fenster.name.lowercase()}_${device.name}_fs${(fontScale * 100).toInt()}"
    }

    /**
     * Eine Szene des Katalogs: [name] (Bild und Befunde), [fenster], in Gerätehöhe ([geraetHoch]) oder als hohes Bild, bei den
     * Schriften [schriften], [breit] bei 2,0 auch 412 dp breit, [breite] eine feste Breite statt der des Geräts, [running] mit
     * `BEENDEN`/`FIGUR-FREI`, [noScroll] scrollt bis 1,3 nicht (LAYOUT-08), [prepare] vor der Aufnahme. [sizes]: so viele
     * Schriftgrößen darf das erste Bild tragen (`GROESSEN`; Raum und Atmen 3, die Bausteine zeigen alle); [kern] liegt bei 360 × 640
     * und Schrift 1,0 ganz im ersten Bild (`ERSTES-BILD`; für hohe Szenen eine eigene Aufnahme in Gerätehöhe).
     */
    class Szene(
        val name: String,
        val fenster: Fenster = Fenster.HOCH,
        val geraetHoch: Boolean = false,
        schriften: Set<Float> = STANDARD,
        val breit: Boolean = false,
        val breite: Int? = null,
        val running: Boolean = false,
        val noScroll: Boolean = false,
        val sizes: Int = DesignFindings.MAX_SIZES,
        val kern: SemanticsMatcher? = null,
        val prepare: () -> Unit = {},
        val content: @Composable () -> Unit,
    ) {
        /** Szenen ohne Scrollen laufen immer auch bei 1,3: `SCROLLT` prüft bis dorthin (Prüfung 2026-12-05, sonst nur 1,0 geprüft). */
        val schriften: Set<Float> = if (noScroll) schriften + NO_SCROLL_FONT_SCALE else schriften
    }

    companion object {
        /** „Stille einrichten“: vier Größen und die große Zahl der Dauer (siehe Katalog). */
        private const val STILLE_SIZES = DesignFindings.MAX_SIZES + 1

        /** Bis zu dieser Schrift scrollt eine Szene mit `noScroll` nicht (LAYOUT-08). */
        private const val NO_SCROLL_FONT_SCALE = 1.3f

        /** Schrift 1,0 und 2,0 (die Breiten-Matrix bis 2026-12-05). */
        val STANDARD = setOf(1.0f, TestMatrix.MAX_FONT_SCALE)

        /** Dazu 1,3 und 1,5 für Lese-, Editor- und Zahlen-Szenen (bis 2026-12-05 `MidFontScaleTest`). */
        val MITTEL = STANDARD + setOf(1.3f, 1.5f)

        /** Nur bei Schrift 2,0. */
        val GROSS = setOf(TestMatrix.MAX_FONT_SCALE)

        /** Nur bei Schrift 1,0. */
        val NORMAL = setOf(1.0f)

        /** `ERSTES-BILD` in „Alle Übungen“: die erste Übung der Liste. */
        private val FIRST_EXERCISE = hasText("Resonanz-Atmung")

        /** `ERSTES-BILD` auf der Tafel: die Hauptaktion „Beginnen“ (die eine Glut-Fläche). */
        private val MAIN_ACTION = SemanticsMatcher.keyIsDefined(EmberFill)

        /**
         * `ERSTES-BILD` sonst: je Seite ihr Kern – die erste Zeile, der erste Eintrag oder die Hauptaktion, nie der Kopf darüber
         * (Prüfung 2026-12-05: ein Abschnittskopf als Kern stand fast immer direkt unter dem Seitenkopf und bewies nichts).
         */
        private fun kern(text: String) = hasText(text, substring = true)

        /**
         * Begründete Ausnahmen der Gates (Gate → Szenen; `SCROLLT` mit Lauf), keine offenen Fälle: Jede steht mit Grund in
         * DECISIONS. Nur streichen – ein Eintrag, der nichts mehr findet, lässt den Test scheitern.
         */
        private val AUSNAHMEN: Map<String, Set<String>> = mapOf(
            // Eigentümer 2026-12-06 (E9, DECISIONS): Die Sicherheitsfrage vor Wim Hof trägt vier lange Warnungen; auf 360 × 640
            // bei Schrift 1,3 passen sie auch kompakt nicht, und der Wortlaut wird nicht gekürzt – die Liste läuft dort sichtbar
            // aus und scrollt. „Stille einrichten“ mit laufender Übung (Mini-Leiste) darf dort bei 1,3 ebenso scrollen, samt Band.
            "SCROLLT" to setOf(
                "v3_sicherheit@kompakt360_fs130",
                "v3_sicherheit_liste@kompakt360_fs130",
                "v3_sicherheit_tafel@kompakt360_fs130",
                "v3_stille_einrichten_offen@kompakt360_fs130",
            ),
        )

        /** So weit unter dem Kopf steht der Kern der Gegenprobe der Verdrahtung: unter dem ersten Bild (640 dp). */
        private const val KERN_BELOW_DP = 700

        /** Ein Satz über 60 Zeichen für die Gegenprobe `FETT`. */
        private const val LONG_TEXT = "Langsam und gleichmäßig atmen, etwa sechs Atemzüge pro Minute, ohne Halten."

        /** Knoten der kleinen Figur in [figurGanz]. */
        private const val FIGURE_PROBE_TAG = "figur-probe"

        /** Breiteste Breite der Matrix (dp): große Telefone in Standard-Anzeigegröße. */
        const val WIDE_DP = 412

        /** SEITE-03: so viel scrollender Inhalt (dp) bleibt quer mindestens sichtbar. */
        private const val MIN_VISIBLE_DP = 120

        /** Vorschau im Editor (RN-27): 6 s im Atemzug 4 · 12 · 8, mitten in „Halten voll“. */
        private const val PREVIEW_AT_S = 6f

        /** Die 5 s bis Ruhe-Ansicht bzw. „Beim Atmen dunkel“ (`AtemMotion.FlowIdle`) und das Abblenden ins Dunkel (`DarkFadeIn`, 1,5 s). */
        private const val IDLE_FLOW_MS = 7_000L

        private val COMPACT = TestMatrix.COMPACT

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun params(): List<Array<Any>> = buildList {
            MITTEL.sorted().forEach { fs ->
                add(Fall(Fenster.HOCH, COMPACT, fs))
                add(Fall(Fenster.GERAET, COMPACT, fs))
            }
            add(Fall(Fenster.BREIT, COMPACT, TestMatrix.MAX_FONT_SCALE))
            add(Fall(Fenster.QUER_BLATT, COMPACT, TestMatrix.MAX_FONT_SCALE))
            add(Fall(Fenster.QUER, COMPACT, TestMatrix.MAX_FONT_SCALE))
        }.map { arrayOf<Any>(it) }
    }

    override fun windowQualifiers(): String? {
        val (w, h) = windowDp
        return when (fall.fenster) {
            Fenster.HOCH -> null
            Fenster.GERAET -> "w${w}dp-h${h}dp-xhdpi"
            Fenster.BREIT -> "w${WIDE_DP}dp-h${h}dp-xhdpi"
            Fenster.QUER_BLATT -> "w${h}dp-h${w}dp-land-xhdpi"
            Fenster.QUER -> "w920dp-h8000dp-xhdpi"
        }
    }

    private val worstCase get() = fontScale == TestMatrix.MAX_FONT_SCALE

    private val app get() = RuntimeEnvironment.getApplication()

    /** G1: jede Szene des Katalogs, die zu Fenster und Schrift dieses Laufs gehört. */
    @Test
    fun katalog() {
        val (w, h) = windowDp
        val shots = szenen().flatMap { szene ->
            val sheet = szene.fenster != Fenster.HOCH
            when (fall.fenster) {
                Fenster.HOCH -> if (szene.fenster != Fenster.HOCH || fontScale !in szene.schriften) {
                    emptyList()
                } else {
                    listOf(szene to (szene.breite ?: device.widthDp)) + if (szene.breit && worstCase) listOf(szene to WIDE_DP) else emptyList()
                }

                Fenster.GERAET -> if (szene.fenster == Fenster.GERAET && fontScale in szene.schriften) listOf(szene to w) else emptyList()

                Fenster.BREIT -> if (szene.fenster == Fenster.GERAET && szene.breit) listOf(szene to WIDE_DP) else emptyList()

                Fenster.QUER_BLATT -> if (szene.fenster == Fenster.QUER_BLATT) listOf(szene to h) else emptyList()

                Fenster.QUER -> emptyList()
            }.map { (s, width) -> Triple(s, width, sheet) }
        }
        assumeTrue("keine Szene für $fall", shots.isNotEmpty())
        shots.forEach { (szene, width, sheet) ->
            val suffix = if (width != device.widthDp && szene.breite == null && fall.fenster != Fenster.QUER_BLATT) "_$width" else ""
            val height = when {
                fall.fenster == Fenster.QUER_BLATT -> w
                sheet || szene.geraetHoch -> h
                else -> tallDp
            }
            val deviceHigh = height == h
            snap(
                szene.name + suffix,
                heightDp = height,
                widthDp = width,
                noScroll = szene.noScroll,
                screen = sheet,
                running = szene.running,
                sizes = szene.sizes,
                kern = szene.kern.takeIf { deviceHigh },
                prepare = szene.prepare,
                content = szene.content,
            )
            // ERSTES-BILD einer hohen Seite: dieselbe Szene in Gerätehöhe – erst dort stehen feste Leisten unten im Bild.
            val kern = szene.kern
            if (kern != null && !deviceHigh && suffix.isEmpty() && fontScale == 1.0f) {
                snap("${szene.name}_erstes_bild", heightDp = h, widthDp = width, sizes = szene.sizes, kern = kern, prepare = szene.prepare, content = szene.content)
            }
        }
    }

    /** Die begründeten Ausnahmen [AUSNAHMEN]; darf nur schrumpfen ([ScreenshotHarness.pendingDesign]). */
    override val pendingDesign: Map<String, Set<String>> = AUSNAHMEN

    /**
     * `FIGUR-GANZ` (Entscheid des Eigentümers 2026-12-05: „Mini-Figuren nie abgeschnitten“): jede Atemfigur in den kleinen
     * Größen (klein 5 : 4 in Einstellungen und Tafel, Ausschnitt in der Mini-Leiste) leer, voll und in der Stille auf dem Grund
     * – kein sichtbares Pixel am Rand ihres Kastens. Unten darf die Glut-Welle in den Grund auslaufen. Dazu der Ziel-Schein, wo er
     * am weitesten reicht: voll angekommen, am Anfang des Ausatmens (der Schein von „voll“ verblasst) und leer gelandet. Dazu die
     * Gegenprobe.
     */
    @Test
    fun figurGanz() {
        assumeTrue(fall.fenster == Fenster.HOCH && fontScale == 1.0f)
        val rhythm = BuiltInExercises.all.first { it.id == "resonanz" }.breathRhythm()
        val states = mapOf(
            "leer" to BreathFormState(fraction = 0f),
            "voll" to BreathFormState(fraction = 1f),
            "still" to BreathFormState(fraction = 0f, still = true),
            "ziel_voll" to BreathFormState(fraction = 1f, phase = PhaseType.INHALE, from = 0f, target = 1f, phaseLengthMs = 4_000, phaseMs = 4_000),
            "ziel_aus" to BreathFormState(
                fraction = 1f,
                phase = PhaseType.EXHALE,
                from = 1f,
                target = 0f,
                phaseLengthMs = 4_000,
                aimBefore = true,
                beforeRose = true,
            ),
            "ziel_leer" to BreathFormState(fraction = 0f, phase = PhaseType.EXHALE, from = 1f, target = 0f, phaseLengthMs = 4_000, phaseMs = 4_000),
        )
        val problems = BreathFormStyle.entries.flatMap { style ->
            listOf(BreathFormSize.SMALL, BreathFormSize.EXCERPT).flatMap { size ->
                states.mapNotNull { (state, form) ->
                    val edges = figureEdges(fadesDown = style == BreathFormStyle.EMBER_WAVE) {
                        BreathForm(style, form, size = size, rhythm = rhythm)
                    }
                    "FIGUR-GANZ\t${style.name.lowercase()}_${size.name.lowercase()}_$state\tRand $edges".takeIf { edges.isNotEmpty() }
                }
            }
        }
        val wrong = figureEdges(fadesDown = false) { Canvas(Modifier.size(80.dp, 64.dp)) { drawCircle(AtemColors.Ember, radius = size.width) } }
        val right = figureEdges(fadesDown = false) { Canvas(Modifier.size(80.dp, 64.dp)) { drawCircle(AtemColors.Ember, radius = size.height / 4) } }
        val probe = listOfNotNull(
            "FIGUR-GANZ (gegenprobe): die beschnittene Figur wird nicht gemeldet".takeIf { wrong.isEmpty() },
            "FIGUR-GANZ (gegenprobe): die ganze Figur wird gemeldet: $right".takeIf { right.isNotEmpty() },
        )
        if (problems.isNotEmpty() || probe.isNotEmpty()) fail("Kleine Atemfigur abgeschnitten (FIGUR-GANZ, Entscheid 2026-12-05):\n" + (problems + probe).joinToString("\n"))
    }

    /** Ränder, an denen die Figur in [content] (Knoten [FIGURE_PROBE_TAG]) auf der Nacht abgeschnitten ist ([DesignFindings.figureEdges]). */
    private fun figureEdges(fadesDown: Boolean, content: @Composable () -> Unit): List<String> {
        val image = probeImage(FIGURE_PROBE_TAG) {
            Box(Modifier.background(AtemColors.Night).padding(16.dp)) { Box(Modifier.testTag(FIGURE_PROBE_TAG)) { content() } }
        }
        return DesignFindings.figureEdges(image, AtemColors.Night, fadesDown)
    }

    /**
     * G2: Die Tafel jeder eingebauten Übung als hohes Bild und die Sicherheitsfrage (MUSTER-06) vor jeder Übung mit Hinweisen
     * (eigenes Fenster in Gerätegröße; bei großer Schrift scrollen die Hinweise, statt still abzuschneiden), bei Schrift 2,0: So
     * laufen alle Texte der Übungen (Mechanik, Hinweise, Lehre, Studienlage) durch die Gates.
     */
    @Test
    fun jedeUebung() {
        assumeTrue(worstCase && fall.fenster in setOf(Fenster.HOCH, Fenster.GERAET))
        if (fall.fenster == Fenster.HOCH) {
            BuiltInExercises.all.forEach { exercise -> snap("v3_tafel_alle_${exercise.id}") { V3TafelScene(V3Tafel.state(exercise.id), more = true) } }
        } else {
            BuiltInExercises.all.filter { it.caution }.forEach { exercise ->
                val ask = V3Raum.withQuick.copy(last = V3Raum.option(exercise.id), safety = SafetyAsk(exercise.name, exercise.cautions))
                snap("v3_sicherheit_${exercise.id}", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3RaumScene(ask) }
            }
        }
    }

    /**
     * G3 (RN-40, SEITE-03) bei Schrift 2,0: Raum, Erststart, Atmen, offenes Halten, „Stille einrichten“, laufende Stille, „Alle
     * Übungen“, Suche, Tafel und Muster-Tafel, Meins, Logbuch, Editor, Wissen, Körper, Energetik, Yoga-Lehre, Begriffe und die
     * Einstellungs-Seiten quer – jede Seite mit scrollendem Inhalt zeigt davon mindestens [MIN_VISIBLE_DP] ([pageView]), dazu alle Gates.
     */
    @Test
    fun quer() {
        assumeTrue(fall.fenster == Fenster.QUER)
        val (qw, qh) = windowDp.second to windowDp.first
        fun shot(name: String, running: Boolean = false, content: @Composable () -> Unit) = snap(name, heightDp = qh, widthDp = qw, measure = { pageView(name) }, running = running, content = content)
        shot("v3_raum_quer") { V3RaumScene(V3Raum.withQuick) }
        shot("v3_erststart_quer") { V3RaumScene(V3Raum.firstStart) }
        shot("v3_atmen_quer", running = true) { V3FlowScene(V3Raum.breathing) }
        shot("v3_atmen_zahlen_quer", running = true) { V3FlowScene(V3Raum.breathingNumbers) }
        shot("v3_halten_offen_quer", running = true) { V3FlowScene(V3Raum.waiting) }
        shot("v3_einstellungen_quer") { V3SettingsScene() }
        shot("v3_stimmen_quer") { V3StimmenScene(V3Stimmen.tafel) }
        shot("v3_erinnerung_quer") { V3ErinnerungScene(V3Stimmen.an) }
        shot("v3_sicherung_quer") { V3SicherungScene(V3Sicherung.ok) }
        shot("v3_ueber_quer") { V3UeberScene() }
        shot("v3_stille_einrichten_quer") { V3StilleScene(V3Stille.chosen) }
        shot("v3_stille_laeuft_quer", running = true) { V3FlowScene(V3Stille.running) }
        shot("v3_alle_uebungen_quer") { V3UebungenScene(V3Uebungen.all) }
        shot("v3_suche_quer") { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_CALM), query = V3Uebungen.Q_CALM) }
        shot("v3_tafel_quer") { V3TafelScene(V3Tafel.nadi) }
        shot("v3_tafel_muster_quer") { V3TafelScene(V3Tafel.wave, deleteAsk = true) }
        shot("v3_meins_quer") { V3MeinsScene(V3Meins.full) }
        shot("v3_logbuch_quer") { V3LogbuchScene(V3Meins.logbuch) }
        shot("v3_editor_quer") { V3EditorScene(V3Editor.fresh) }
        shot("v3_editor_bearbeiten_quer") { V3EditorScene(V3Editor.editing, plate = true) }
        shot("v3_wissen_quer") { V3WissenScene() }
        shot("v3_koerper_quer") { V3KoerperScene(V3Wissen.chest) }
        shot("v3_energetik_quer") { V3KoerperScene(V3Wissen.energetics) }
        shot("v3_lehre_quer") { V3LehreScene() }
        shot("v3_lehre_kapitel_quer") { V3LehreKapitelScene(YogaLehre.PATTERNS, focus = V3Wissen.FOCUS) }
        shot("v3_begriffe_quer") { V3BegriffeScene(focus = V3Wissen.TERM_FOCUS) }
    }

    /**
     * G4: Gegenprobe je Gate. Jede Zeile hat eine Mini-Szene, die das Gate verletzt und gemeldet werden muss, und eine richtige,
     * die dieses Gate nicht meldet. Eine Meldung nennt das Gate.
     */
    @Test
    fun gegenprobe() {
        assumeTrue(fall.fenster == Fenster.HOCH && fontScale == 1.0f)
        val problems = gegenproben().flatMap { g ->
            val wrong = probe(g.screen, g.measure, g.falsch)
            val right = probe(g.screen, g.measure, g.richtig)
            val gate = g.gate
            listOfNotNull(
                "$gate (${g.screen}): die fehlerhafte Szene wird nicht gemeldet (gefunden: $wrong)".takeIf { wrong.none { "\t$gate\t" in it } },
                "$gate (${g.screen}): die richtige Szene wird gemeldet: ${right.filter { "\t$gate\t" in it }}".takeIf { right.any { "\t$gate\t" in it } },
            )
        }
        // Verdrahtung: Eine fehlerhafte Szene durch [snap] (laufend, ohne Scrollen) landet in den Listen, an denen `@After` scheitert.
        snap("gegenprobe_verdrahtung", noScroll = true, running = true, kern = hasText("Kern")) {
            Probe {
                Text("Atemkraftübungen", Modifier.width(48.dp))
                Box(Modifier.size(24.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" })
                Box(Modifier.fillMaxWidth().height(24.dp).testTag(ADJUST_ROW_TAG))
                PrimaryButton("Beginnen", onClick = {})
                PrimaryButton("Weiter", onClick = {})
                Column(Modifier.height(100.dp).verticalScroll(rememberScrollState())) { Spacer(Modifier.height(400.dp)) }
                Text("Ein", style = MaterialTheme.typography.displayLarge)
                Text("Guten Abend", style = MaterialTheme.typography.headlineMedium)
                Text("klein", style = MaterialTheme.typography.labelSmall)
                Text(LONG_TEXT, style = MaterialTheme.typography.titleMedium)
                SectionHeader("Kopf", first = true)
                Spacer(Modifier.height(AtemSpace.Group))
                Text("Danach")
                // Kopf im Bild, der Kern darunter unter dem Falz (Prüfung 2026-12-05).
                Spacer(Modifier.height(KERN_BELOW_DP.dp))
                Text("Kern")
            }
        }
        val wired = takeFindings()
        val gates = listOf("WORTBRUCH", "TIPPFLAECHE", "BEENDEN", "ANATOMIE", "EINE-GLUT", "SCROLLT", "GROESSEN", "FETT", "GRUPPENABSTAND", "ERSTES-BILD")
        val missing = gates.filter { gate -> wired.none { "\t$gate\t" in it } }
        val unwired = missing.map { "$it: über snap() nicht gesammelt (gefunden: $wired)" }
        if (problems.isNotEmpty() || unwired.isNotEmpty()) fail("Gate ohne Gegenprobe (G4):\n" + (problems + unwired).joinToString("\n"))
    }

    /** Gegenprobe eines Gates: fehlerhafte und richtige Mini-Szene, Name der Szene ([probe]) und was zusätzlich gemessen wird. */
    private class Gegenprobe(
        val gate: String,
        val falsch: @Composable () -> Unit,
        val richtig: @Composable () -> Unit,
        val screen: String = "gegenprobe",
        val measure: (String) -> List<String> = { emptyList() },
    )

    /** Je Gate eine [Gegenprobe]. */
    private fun gegenproben(): List<Gegenprobe> = listOf(
        Gegenprobe("WORTBRUCH", { Probe { Text("Atemkraftübungen", Modifier.width(48.dp)) } }, { Probe { Text("Atem und Kraft") } }),
        // Szenen v3: Auch eine Zeile, die mit „·“ endet, ist ein falscher Umbruch.
        Gegenprobe("WORTBRUCH", { Probe { Text("Atem ·\nKraft") } }, { Probe { Text("Atem · Kraft") } }, screen = "v3_gegenprobe"),
        Gegenprobe(
            "GETRENNT",
            { Probe { Text("Atemkraftübungen", Modifier.width(48.dp), style = LocalTextStyle.current.copy(hyphens = Hyphens.Auto)) } },
            { Probe { Text("Atem und Kraft", style = LocalTextStyle.current.copy(hyphens = Hyphens.Auto)) } },
        ),
        Gegenprobe(
            "ABGESCHNITTEN",
            { Probe { Text("Ein Satz, der nicht in eine Zeile passt", Modifier.width(96.dp), maxLines = 1, overflow = TextOverflow.Ellipsis) } },
            { Probe { Text("Ein Satz", maxLines = 1, overflow = TextOverflow.Ellipsis) } },
        ),
        Gegenprobe(
            "ZUGESCHNITTEN",
            { Probe { Box(Modifier.size(56.dp, 24.dp).clip(RoundedCornerShape(50))) { Text("Minuten") } } },
            { Probe { Box(Modifier.size(160.dp, 48.dp).clip(RoundedCornerShape(50)), contentAlignment = Alignment.Center) { Text("Minuten") } } },
        ),
        Gegenprobe(
            "TIPPFLAECHE",
            { Probe { Box(Modifier.size(24.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" }) } },
            { Probe { Box(Modifier.size(48.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" }) } },
        ),
        Gegenprobe(
            "OHNE_KLICK",
            // Die geleerte Semantik liegt außen: Die Klick-Aktion des inneren `clickable` kommt nicht mehr an.
            { Probe { Box(Modifier.clearAndSetSemantics { contentDescription = "Weiter" }.size(48.dp).clickable {}) } },
            { Probe { Box(Modifier.size(48.dp).clickable {}.semantics { contentDescription = "Weiter" }) } },
        ),
        Gegenprobe(
            "ANATOMIE",
            { Probe { Box(Modifier.fillMaxWidth().height(24.dp).testTag(ADJUST_ROW_TAG)) } },
            { Probe { Box(Modifier.fillMaxWidth().height(48.dp).testTag(ADJUST_ROW_TAG)) } },
        ),
        Gegenprobe(
            "SCROLLT",
            { Probe { Column(Modifier.height(100.dp).verticalScroll(rememberScrollState())) { Spacer(Modifier.height(400.dp)) } } },
            { Probe { Column(Modifier.height(100.dp).verticalScroll(rememberScrollState())) { Spacer(Modifier.height(80.dp)) } } },
        ),
        Gegenprobe(
            "UEBERDECKT",
            {
                Probe {
                    Box {
                        Text("Satz unter der Figur")
                        Box(
                            Modifier.matchParentSize().semantics {
                                role = Role.Image
                                contentDescription = "Figur"
                            },
                        )
                    }
                }
            },
            {
                Probe {
                    Column {
                        Text("Satz über der Figur")
                        Box(
                            Modifier.size(48.dp).semantics {
                                role = Role.Image
                                contentDescription = "Figur"
                            },
                        )
                    }
                }
            },
        ),
        Gegenprobe(
            "FIGUR-FREI",
            {
                Probe(stop = true) {
                    Box {
                        Box(Modifier.size(200.dp).testTag(FLOW_FIGURE_TAG))
                        Text("ein", Modifier.align(Alignment.Center))
                    }
                }
            },
            {
                Probe(stop = true) {
                    Column {
                        Box(Modifier.size(200.dp).testTag(FLOW_FIGURE_TAG))
                        Text("ein")
                    }
                }
            },
        ),
        Gegenprobe("BEENDEN", { Probe { Text("Atmen") } }, { Probe(stop = true) { Text("Atmen") } }),
        Gegenprobe(
            "EINE-GLUT",
            {
                Probe {
                    Column {
                        PrimaryButton("Beginnen", onClick = {})
                        PrimaryButton("Weiter", onClick = {})
                    }
                }
            },
            {
                Probe {
                    Column {
                        PrimaryButton("Beginnen", onClick = {})
                        SecondaryButton("Weiter", onClick = {})
                    }
                }
            },
        ),
        Gegenprobe("LASCHE-FREI", { TabProbe(gapDp = 0) }, { TabProbe(gapDp = 8) }),
        Gegenprobe(
            "BESCHNITTEN",
            // Ein Elternteil schneidet den Knopf ab: 48 dp in einer 24-dp-Box mit clip.
            { Probe { Box(Modifier.padding(start = 48.dp).size(24.dp).clipToBounds()) { Box(Modifier.requiredSize(48.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" }) } } },
            { Probe { Box(Modifier.padding(start = 48.dp).size(48.dp).clipToBounds()) { Box(Modifier.requiredSize(48.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" }) } } },
        ),
        Gegenprobe(
            "AUSSERHALB",
            { Probe { Box(Modifier.offset(x = (-40).dp).size(48.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" }) } },
            { Probe { Box(Modifier.size(48.dp).clickable(onClickLabel = "Weiter") {}.semantics { contentDescription = "Weiter" }) } },
        ),
        Gegenprobe(
            "SICHTBAR",
            // Der Kern der Mitte liegt in einer scrollenden Spalte unter einem Abstand: weggescrollt.
            {
                Probe(stop = true) {
                    Column(Modifier.height(40.dp).verticalScroll(rememberScrollState())) {
                        Spacer(Modifier.height(200.dp))
                        Text("ein", Modifier.testTag(FLOW_KEY_TAG))
                    }
                }
            },
            { Probe(stop = true) { Text("ein", Modifier.testTag(FLOW_KEY_TAG)) } },
        ),
        Gegenprobe(
            "GROESSEN",
            {
                Probe {
                    Column {
                        Text("Ein", style = MaterialTheme.typography.displayLarge)
                        Text("Guten Abend", style = MaterialTheme.typography.headlineMedium)
                        Text("Seite", style = MaterialTheme.typography.titleLarge)
                        Text("Satz", style = MaterialTheme.typography.bodyLarge)
                        Text("klein", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            {
                Probe {
                    Column {
                        Text("Seite", style = MaterialTheme.typography.titleLarge)
                        Text("Satz", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
        ),
        Gegenprobe(
            "FETT",
            { Probe { Text(LONG_TEXT, style = MaterialTheme.typography.titleMedium) } },
            {
                Probe {
                    Column {
                        Text("Kopf", style = MaterialTheme.typography.titleMedium)
                        Text(LONG_TEXT, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            },
        ),
        Gegenprobe(
            "GRUPPENABSTAND",
            {
                Probe {
                    Column {
                        Text("Vorher")
                        SectionHeader("Kopf", first = true)
                        Spacer(Modifier.height(AtemSpace.Group))
                        Text("Danach")
                    }
                }
            },
            {
                Probe {
                    Column {
                        Text("Vorher")
                        SectionHeader("Kopf")
                        Text("Danach")
                    }
                }
            },
        ),
        Gegenprobe(
            "ERSTES-BILD",
            {
                Probe {
                    Column(Modifier.fillMaxWidth().height(640.dp).verticalScroll(rememberScrollState())) {
                        SectionHeader("Kopf", first = true)
                        Spacer(Modifier.height(700.dp))
                        Text("Kern")
                    }
                }
            },
            {
                Probe {
                    Column(Modifier.fillMaxWidth().height(640.dp).verticalScroll(rememberScrollState())) {
                        Text("Kern")
                        Spacer(Modifier.height(700.dp))
                    }
                }
            },
            measure = { screen -> firstImageFindings(screen, hasText("Kern"), device.heightDp) },
        ),
        Gegenprobe(
            "SICHT",
            { Probe { Column(Modifier.fillMaxWidth().height(40.dp).verticalScroll(rememberScrollState())) { Spacer(Modifier.height(400.dp)) } } },
            { Probe { Column(Modifier.fillMaxWidth().height(200.dp).verticalScroll(rememberScrollState())) { Spacer(Modifier.height(400.dp)) } } },
            measure = ::pageProblems,
        ),
    )

    /** Rahmen einer Mini-Szene: das Theme des Atemraums, mit [stop] ein „Beenden“ in 48 × 48 dp ([FLOW_STOP_TAG]). */
    @Composable
    private fun Probe(stop: Boolean = false, content: @Composable () -> Unit) {
        AtemraumTheme {
            Column {
                content()
                if (stop) Box(Modifier.size(48.dp).testTag(FLOW_STOP_TAG).clickable(onClickLabel = "Beenden") {}.semantics { contentDescription = "Beenden" })
            }
        }
    }

    /**
     * SEITE-03 (RN-40): Quer bleibt auf jeder Seite mit festem Kopf oder fester Leiste mindestens [MIN_VISIBLE_DP] scrollender
     * Inhalt sichtbar (`SICHT`); der größte scrollende Bereich zählt. Szenen ohne scrollenden Bereich (Atmen) messen nichts.
     */
    private fun pageView(screen: String): List<String> {
        val problems = pageProblems(screen)
        assertTrue("SEITE-03: quer zu wenig Inhalt sichtbar (mindestens $MIN_VISIBLE_DP dp):\n" + problems.joinToString("\n"), problems.isEmpty())
        return visibleDp()?.let { listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tSICHT\t$screen\t$it dp") }.orEmpty()
    }

    /** Befund `SICHT` (SEITE-03): Der größte scrollende Bereich zeigt weniger als [MIN_VISIBLE_DP]; ohne scrollenden Bereich keiner. */
    private fun pageProblems(screen: String): List<String> {
        val visible = visibleDp() ?: return emptyList()
        return if (visible >= MIN_VISIBLE_DP) emptyList() else listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tSICHT\t$screen\t$visible dp")
    }

    /** Höhe des größten senkrecht scrollenden Bereichs in dp, null ohne einen. */
    private fun visibleDp(): Int? {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNodes()
        if (nodes.isEmpty()) return null
        return (nodes.maxOf { it.boundsInRoot.height } / compose.density.density).roundToInt()
    }

    /** Ruhe-Ansicht und „Beim Atmen dunkel“: 5 s ohne Berührung vergehen lassen, dann steht [hint] da. */
    private fun idleFlow(hint: String) {
        // Erst zusammensetzen, dann die Bild-Uhr vorstellen (die Wartezeit läuft im Effekt).
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(IDLE_FLOW_MS)
        compose.waitForIdle()
        compose.onNodeWithText(hint, useUnmergedTree = true).assertExists()
    }

    /** Das Blatt „Filtern und ordnen“ öffnen, wenn es zu ist (beim Wechsel der Szene bleibt es am selben Platz offen). */
    private fun openFilterSheet() = openSheet(UebungenR.string.uebungen_filter_row)

    /** Das Blatt „Anlässe“ der Werkzeugzeile öffnen, wenn es zu ist. */
    private fun openAnlassSheet() = openSheet(UebungenR.string.uebungen_anlaesse)

    /** Das Blatt „Führen mit“ über ∿ „Führen“ im Kopf öffnen, wenn es zu ist. */
    private fun openLead() {
        if (compose.onAllNodes(hasText(app.getString(AblaufR.string.ablauf_lead_title)) and isHeading()).fetchSemanticsNodes().isEmpty()) {
            compose.onNode(hasContentDescription(app.getString(AblaufR.string.ablauf_senses_show))).performClick()
        }
        compose.waitForIdle()
    }

    /** Das Blatt mit dem Titel [titleRes] über den gleichnamigen Knopf öffnen, wenn es zu ist. */
    private fun openSheet(titleRes: Int) {
        val title = app.getString(titleRes)
        if (compose.onAllNodes(hasText(title) and isHeading()).fetchSemanticsNodes().isEmpty()) {
            compose.onNode(hasText(title) and hasClickAction()).performClick()
        }
        compose.waitForIdle()
    }

    /**
     * Der Katalog (G1): je Seite die Zustände mit eigenen Texten oder eigenem Aufbau. Ausgedünnt am 2026-12-05 – Ablauf, Sicherung,
     * Stimmen, Meins und Logbuch, Editor und Wissen nur noch in den Zuständen, die etwas anderes zeigen; reine Varianten derselben
     * Seite (minimiert, nach einem Sprung, von oben) fallen weg.
     *
     * Ohne Scrollen bis Schrift 1,3 (`noScroll`, Entscheid 6): Raum, jeder Zustand von Ablauf und Stille, „Stille einrichten“ und
     * die kleinen Blätter – Fragen und Wahlen (Schicht, Mehr, Wie ist dir, Tut mir gut, Nachfragen, Sicherheitsfrage, Anlässe,
     * Filtern, Begriff, Logbuch leeren, Speichern und Namen im Editor). Blätter mit eigenem Lese- oder Einstellinhalt (Anpassen,
     * Kurz-Tafel, Klang & Stimme, Ton und Welle, Klang fein einstellen, Uhrzeit, Studienlage, Zonen, Lehre, Eintrag, Muster des Tages, Startpunkt,
     * Vorschau der Sicherung) dürfen scrollen; ihr Kern – meist die Hauptaktion – steht im ersten Bild (`kern`).
     */
    private fun szenen(): List<Szene> {
        val geraet = Fenster.GERAET
        val calm = { idleFlow("Tippen zeigt und verbirgt die Knöpfe") }
        return listOf(
            // Bausteine (STYLEGUIDE §5.3): alle Bausteine und die Atemfigur, die der Tafel, die Startleiste mit Ansage.
            Szene("v3_bausteine", breit = true) { V3BausteineScene() },
            Szene("v3_bausteine_tafel", breit = true) { V3TafelBausteineScene() },
            // Raum (RN-1, RN-22, RN-32, RN-41) in Gerätehöhe; Schichten darüber in eigenem Fenster.
            Szene("v3_raum", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true) { V3RaumScene(V3Raum.evening) },
            Szene("v3_raum_zuletzt", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, breit = true) { V3RaumScene(V3Raum.withQuick) },
            Szene("v3_raum_minimiert", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true) { V3RaumScene(V3Raum.withQuick, minimized = true) },
            Szene("v3_raum_muster_fehlt", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true) { V3RaumScene(V3Raum.patternGone) },
            Szene("v3_erststart", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, breit = true) { V3RaumScene(V3Raum.firstStart) },
            Szene("v3_raum_erlaubnis", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, breit = true) { V3RaumScene(V3Raum.withQuick, notificationOffer = true) },
            Szene("v3_raum_zu_ende", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true) { V3RaumEndedScene() },
            Szene("v3_schicht", geraet, noScroll = true) { V3SchichtScene() },
            Szene("v3_raum_wie", geraet, noScroll = true) { V3RaumScene(V3Raum.tense) },
            Szene("v3_mehr", geraet, noScroll = true) { V3MehrScene() },
            Szene("v3_tut_mir_gut", geraet, noScroll = true) { V3RaumScene(V3Raum.withQuick.copy(markedOpen = true)) },
            Szene("v3_konflikt", geraet, noScroll = true) { V3RaumScene(V3Raum.conflict, minimized = true) },
            Szene("v3_sicherheit", geraet, noScroll = true) { V3RaumScene(V3Raum.safety) },
            // Einführung „Erst zeigen“ (Eigentümer 2026-12-09): mitten im Seufzer (die längste Zeile der Seufzer) und am Ende mit den Knöpfen;
            // Wim Hof trägt die längsten Zeilen. Ohne Scrollen bis 1,3 wie jeder Zustand des Ablaufs.
            Szene("v3_einfuehrung", noScroll = true, geraetHoch = true, schriften = MITTEL, breit = true) { V3EinfuehrungScene("physiological-sigh", atMs = 4_600L) },
            Szene("v3_einfuehrung_ende", noScroll = true, geraetHoch = true, schriften = MITTEL, breit = true) { V3EinfuehrungScene("physiological-sigh", atMs = 18_000L) },
            Szene("v3_einfuehrung_wim_hof", noScroll = true, geraetHoch = true, breit = true) { V3EinfuehrungScene("wim-hof", atMs = 11_000L) },
            // Ablauf (RN-45, RN-5, RN-21): je Zustand mit eigenem Text; „Beenden“ und die Mitte stehen in jedem laufenden.
            Szene("v3_countdown", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Raum.countdown) },
            // Erste Sitzung (ON-2, nach Empfehlung): der Führungssatz in der Zeile fester Höhe.
            Szene("v3_countdown_erste", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Raum.countdown.copy(firstLead = true)) },
            Szene("v3_atmen_zahlen", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Raum.breathingNumbers) },
            Szene("v3_wo_bin_ich", noScroll = true, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Raum.where) },
            Szene("v3_pause", noScroll = true, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Raum.paused) },
            Szene("v3_pause_unterbrochen", noScroll = true, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Raum.pausedInterrupted) },
            Szene("v3_pause_telefonat", noScroll = true, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Raum.pausedCall) },
            Szene("v3_halten_offen", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Raum.waiting) },
            Szene("v3_ton_fehlt_anruf", noScroll = true, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Raum.soundLostCall) },
            Szene("v3_dunkel", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, breit = true, running = true, prepare = {
                idleFlow("Bildschirm dunkel. Vibration und Ton führen weiter, die Stimme in den ersten Atemzügen.")
            }) { V3FlowScene(V3Raum.dark) },
            Szene("v3_nachspueren", noScroll = true, geraetHoch = true, breit = true) { V3FlowScene(V3Raum.endCalm) },
            Szene("v3_nachspueren_frueh", noScroll = true, geraetHoch = true, breit = true) { V3FlowScene(V3Raum.endEarly) },
            Szene("v3_nachspueren_anpassen", noScroll = true, geraetHoch = true, breit = true) { V3FlowScene(V3Raum.endAdjust) },
            // Ab Werk (Paket 3, echte Vorgaben): Atmen, Ruhe und Halten mit `FIGUR-FREI`, die Nachfrage „Wirklich beenden?“.
            Szene("v3_werk_atmen", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, running = true) { V3FlowScene(V3Werk.breathing, V3Werk.breathingAnchor) },
            Szene("v3_werk_ruhe", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, running = true, prepare = calm) { V3FlowScene(V3Werk.calm, V3Werk.breathingAnchor) },
            Szene("v3_werk_halten", noScroll = true, sizes = DesignFindings.CALM_SIZES, geraetHoch = true, running = true) { V3FlowScene(V3Werk.hold, V3Werk.holdAnchor) },
            Szene("v3_werk_frage", geraet, noScroll = true, running = true) { V3FlowScene(V3Werk.askStop, V3Werk.breathingAnchor.copy(running = false)) },
            Szene("v3_frage_beenden", geraet, noScroll = true, breit = true, running = true) { V3FlowScene(V3Raum.askStop) },
            Szene("v3_frage_beenden_stille", geraet, noScroll = true, breit = true, running = true) { V3FlowScene(V3Raum.askStopSilence) },
            Szene("v3_frage_beenden_intensiv", geraet, noScroll = true, breit = true, running = true) { V3FlowScene(V3Raum.askStopIntense) },
            Szene("v3_frage_beenden_intensiv_quer", Fenster.QUER_BLATT, running = true) { V3FlowScene(V3Raum.askStopIntense) },
            Szene("v3_frage_beenden_quer", Fenster.QUER_BLATT, running = true) { V3FlowScene(V3Raum.askStop) },
            Szene("v3_frage_beenden_stille_quer", Fenster.QUER_BLATT, running = true) { V3FlowScene(V3Raum.askStopSilence) },
            // „Führen mit“ hinter ∿ „Führen“ (Eigentümer 2026-12-05): ohne Scrollen bis 1,3 („Weiter atmen“ steht fest unten); dazu ohne
            // Welle und ohne Sprachausgabe (die Sätze darunter).
            Szene("v3_fuehren_mit", geraet, noScroll = true, prepare = ::openLead) { V3FlowScene(V3Werk.breathing, V3Werk.breathingAnchor) },
            Szene("v3_fuehren_mit_ohne", geraet, prepare = ::openLead) { V3FlowScene(V3Raum.leadWithout, V3Werk.breathingAnchor) },
            // Prüfstand (nur Debug-Build): je Figur höchstens fünf Regler mit Satz; die Glut-Welle ganz aufgeklappt.
            Szene("v3_pruefstand", geraet) { V3PruefstandScene(BreathFormStyle.EMBER_WAVE, unfolded = true) },
            Szene("v3_pruefstand_kugel", geraet) { V3PruefstandScene(BreathFormStyle.EMBER_BALL) },
            // Stille (RN-23 bis RN-25): einrichten ohne Scrollen bis 1,3, „Klang & Stimme“, laufend und beendet.
            // Fünf Größen (Abweichung TYPO-05, offene Frage an den Eigentümer): Seitenkopf 20, die große Zahl 45, Band „Klang & Stimme“
            // (Zeile 16 mit Meta 14) und Knopf 15 sind feste Bausteine – mit der Zahl als Figur der Seite geht es nicht in vier.
            Szene("v3_stille_einrichten", geraetHoch = true, breit = true, noScroll = true, sizes = STILLE_SIZES) { V3StilleScene(V3Stille.chosen) },
            Szene("v3_stille_einrichten_hoch", schriften = MITTEL - STANDARD) { V3StilleScene(V3Stille.chosen) },
            Szene("v3_stille_einrichten_offen", noScroll = true, sizes = STILLE_SIZES, geraetHoch = true, breit = true) { V3StilleScene(V3Stille.open, running = true) },
            Szene("v3_klang_stimme", geraet) { V3StilleScene(V3Stille.chosen, StilleSheet.SOUND) },
            Szene("v3_klang_stimme_ohne", geraet) { V3StilleScene(V3Stille.without, StilleSheet.SOUND) },
            Szene("v3_stille_ton_und_welle", geraet) { V3StilleScene(V3Stille.chosen, StilleSheet.TONE) },
            Szene("v3_stille_laeuft", noScroll = true, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Stille.running) },
            Szene("v3_stille_pause", noScroll = true, geraetHoch = true, schriften = MITTEL, breit = true, running = true) { V3FlowScene(V3Stille.paused) },
            Szene("v3_stille_offen", noScroll = true, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Stille.runningOpen) },
            Szene("v3_stille_ohne_zeit", noScroll = true, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Stille.withoutTime) },
            Szene("v3_vorher_atmen", noScroll = true, geraetHoch = true, breit = true, running = true) { V3FlowScene(V3Stille.breathBefore) },
            Szene("v3_stille_beendet", noScroll = true, geraetHoch = true, breit = true) { V3FlowScene(V3Stille.ended) },
            Szene("v3_stille_zu_ende", noScroll = true, geraetHoch = true, breit = true) { V3FlowScene(V3Stille.finished) },
            Szene("v3_vorher_atmen_ende", noScroll = true, geraetHoch = true, breit = true) { V3FlowScene(V3Stille.breathBeforeEnded) },
            Szene("v3_raum_minimiert_stille", noScroll = true, geraetHoch = true, breit = true) { V3RaumStilleScene() },
            // Einstellungen, Stimmen, Erinnerung, Sicherung, Über (RN-11, RN-33 bis RN-36, RN-42, RN-50, RN-54 bis RN-57).
            Szene("v3_einstellungen", kern = kern("Glut-Welle"), breit = true) { V3SettingsScene() },
            Szene("v3_einstellungen_zurueckgesetzt", breit = true) { V3SettingsScene(V3Raum.settingsReset) },
            Szene("v3_einstellungen_ohne_sprache", breit = true) { V3SettingsScene(V3Raum.settingsNoSpeech) },
            Szene("v3_einstellungen_atmen", kern = kern("Beim Atmen dunkel"), schriften = MITTEL, breit = true) { V3SettingsTeilScene(EinstellungenTeil.ATMEN) },
            Szene("v3_einstellungen_stille", kern = kern("Danach in die Stille"), breit = true) { V3SettingsTeilScene(EinstellungenTeil.STILLE) },
            Szene("v3_klang_fein", geraet) { V3SettingsScene(initial = EinstellungenInitial(toneOpen = true)) },
            Szene("v3_einstellungen_leeren", geraet, noScroll = true) { V3SettingsScene(initial = EinstellungenInitial(clearAsk = true)) },
            Szene("v3_stimmen", kern = kern("Stimme des Geräts"), breit = true) { V3StimmenScene(V3Stimmen.tafel) },
            Szene("v3_stimmen_fehler", breit = true) { V3StimmenScene(V3Stimmen.fehler) },
            Szene("v3_erinnerung_aus", kern = kern("Ans Atmen erinnern"), breit = true) { V3ErinnerungScene(V3Stimmen.aus) },
            Szene("v3_erinnerung_an", kern = kern("Ans Atmen erinnern"), breit = true) { V3ErinnerungScene(V3Stimmen.an) },
            Szene("v3_erinnerung_gesperrt", breit = true) { V3ErinnerungScene(V3Stimmen.an, ErinnerungSystem(allowed = false, systemMissing = true)) },
            Szene("v3_uhrzeit", geraet, schriften = MITTEL) { V3ErinnerungScene(V3Stimmen.an, timeOpen = true) },
            Szene("v3_sicherung", kern = kern("Exportieren"), breit = true) { V3SicherungScene() },
            Szene("v3_sicherung_fehler", breit = true) { V3SicherungScene(V3Sicherung.fehler, transferOpen = true) },
            Szene("v3_sicherung_meins", breit = true) { V3SicherungScene(back = SicherungBack.MINE, running = true) },
            Szene("v3_sicherung_vorschau", geraet, breit = true) { V3SicherungScene(V3Sicherung.vorschau) },
            Szene("v3_ueber", kern = kern("Quellcode"), breit = true) { V3UeberScene() },
            Szene("v3_ueber_lizenzen", breit = true) { V3UeberScene(licenses = true) },
            Szene("v3_ueber_fehler", breit = true) { V3UeberScene(back = UeberBack.MORE, lastError = V3Sicherung.LAST_ERROR, failedLink = V3_FAILED_SOURCE) },
            // Alle Übungen, Anlässe und Suche (RN-13, RN-14, RN-46), das Blatt „Filtern und ordnen“, die Sicherheitsfrage über der Liste.
            Szene("v3_alle_uebungen", kern = FIRST_EXERCISE, breit = true) { V3UebungenScene(V3Uebungen.all) },
            Szene("v3_alle_uebungen_filter", breit = true) { V3UebungenScene(V3Uebungen.allFilters) },
            Szene("v3_filter_leer", breit = true) { V3UebungenScene(V3Uebungen.empty) },
            Szene("v3_alle_uebungen_atemform", kern = FIRST_EXERCISE, breit = true) { V3UebungenScene(V3Uebungen.shape) },
            Szene("v3_alle_uebungen_az", kern = kern("4-7-8-Atmung"), breit = true) { V3UebungenScene(V3Uebungen.az) },
            Szene("v3_alle_uebungen_minimiert", geraetHoch = true, breit = true) { V3UebungenScene(V3Uebungen.all, minimized = true) },
            Szene("v3_anlass_stress", kern = kern("Doppel-Seufzer"), breit = true) { V3UebungenScene(V3Uebungen.stress) },
            Szene("v3_anlass_kurzatmig", breit = true) { V3UebungenScene(V3Uebungen.breathless) },
            Szene("v3_anlass_wach", breit = true) { V3UebungenScene(V3Uebungen.awake) },
            Szene("v3_suche_478", breit = true) { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_478), query = V3Uebungen.Q_478) },
            Szene("v3_suche_yoga", breit = true) { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_YOGA), query = V3Uebungen.Q_YOGA) },
            Szene("v3_suche_beruhigen", kern = FIRST_EXERCISE, breit = true) { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_CALM), query = V3Uebungen.Q_CALM) },
            Szene("v3_suche_abend", breit = true) { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_EVENING), query = V3Uebungen.Q_EVENING) },
            Szene("v3_suche_leer", breit = true) { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_NONE), query = V3Uebungen.Q_NONE) },
            Szene("v3_filter_blatt", geraet, noScroll = true, prepare = ::openFilterSheet) { V3UebungenScene(V3Uebungen.all) },
            Szene("v3_filter_blatt_filter", geraet, noScroll = true, prepare = ::openFilterSheet) { V3UebungenScene(V3Uebungen.short) },
            Szene("v3_anlass_blatt", geraet, noScroll = true, prepare = ::openAnlassSheet) { V3UebungenScene(V3Uebungen.stress) },
            Szene("v3_sicherheit_liste", geraet, noScroll = true) { V3UebungenScene(V3Uebungen.all, safety = true) },
            // Tafel (RN-3, RN-15 bis RN-17, RN-31, RN-47 bis RN-49) und die Blätter darüber; jede Übung in [jedeUebung].
            Szene("v3_tafel_nadi", kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.nadi) },
            Szene("v3_tafel_gewohnheit", breit = true) { V3TafelScene(V3Tafel.buteyko) },
            Szene("v3_tafel_minimiert", geraetHoch = true, breit = true) { V3TafelScene(V3Tafel.nadi, minimized = true) },
            Szene("v3_tafel_angepasst", breit = true) { V3TafelScene(V3Tafel.resonanzAdjusted) },
            Szene("v3_tafel_mehr", breit = true) { V3TafelScene(V3Tafel.resonanzAdjusted, more = true) },
            Szene("v3_tafel_muster", breit = true) { V3TafelScene(V3Tafel.wave) },
            Szene("v3_tafel_muster_loeschen", breit = true) { V3TafelScene(V3Tafel.wave, deleteAsk = true) },
            Szene("v3_tafel_muster_loeschen_geraet", geraetHoch = true, breit = true) { V3TafelScene(V3Tafel.wave, minimized = true, deleteAsk = true) },
            Szene("v3_anpassen_dauer", geraet, kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.resonanzAdjusted, sheet = TafelSheets.ADJUST_PHASES) },
            Szene("v3_anpassen_runden", geraet, kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.fourSevenEight, sheet = TafelSheets.ADJUST) },
            Szene("v3_anpassen_nadi", geraet, kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.nadiPlain, sheet = TafelSheets.ADJUST_PHASES, resetNote = true) },
            Szene("v3_anpassen_wimhof", geraet, kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.wimHof, sheet = TafelSheets.ADJUST) },
            Szene("v3_anpassen_muster", geraet, kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.wave, sheet = TafelSheets.ADJUST) },
            Szene("v3_studienlage", geraet) { V3TafelScene(V3Tafel.nadi, sheet = TafelSheets.EVIDENCE) },
            Szene("v3_begriff", geraet, noScroll = true) { V3TafelScene(V3Tafel.nadi, sheet = TafelSheets.term(V3Tafel.term)) },
            Szene("v3_sicherheit_tafel", geraet, noScroll = true) { V3TafelScene(V3Tafel.wimHof, safety = true) },
            Szene("v3_kurz_tafel", geraet, kern = MAIN_ACTION, breit = true) { V3TafelScene(V3Tafel.box, peek = V3Tafel.wimHof) },
            Szene("v3_kurz_tafel_nadi", geraet, kern = MAIN_ACTION) { V3TafelScene(V3Tafel.box, peek = V3Tafel.nadi) },
            // Wissen, Körper, Energetik, Yoga-Lehre und Begriffe (RN-7 bis RN-10, RN-38, RN-56): die Seiten mit allen Texten.
            Szene("v3_wissen", kern = kern("Nase, Brust, Bauch"), breit = true) { V3WissenScene() },
            Szene("v3_wissen_minimiert", geraetHoch = true, breit = true) { V3WissenScene(minimized = true) },
            Szene("v3_koerper", kern = kern("Spüren"), breit = true) { V3KoerperScene(V3Wissen.chest) },
            Szene("v3_koerper_nase", breit = true) { V3KoerperScene(V3Wissen.nose) },
            Szene("v3_koerper_bauch", breit = true) { V3KoerperScene(V3Wissen.belly) },
            Szene("v3_energetik", breit = true) { V3KoerperScene(V3Wissen.energetics) },
            // Die Zonen-Knöpfe stehen bei Schrift unter 1,5 neben der Figur (seit 2026-12-05 auch auf 360 dp, die Figur wird kleiner).
            Szene("v3_koerper_${TestMatrix.A54.widthDp}", schriften = NORMAL, breite = TestMatrix.A54.widthDp) { V3KoerperScene(V3Wissen.chest) },
            Szene("v3_energetik_$WIDE_DP", schriften = NORMAL, breite = WIDE_DP) { V3KoerperScene(V3Wissen.energetics) },
            Szene("v3_lehre", kern = kern("Vier Phasen"), schriften = MITTEL, breit = true) { V3LehreScene(continueLore = YogaLehre.VAYUS) },
        ) + YogaLehre.anchors.filter { it != YogaLehre.VAYUS }.map { chapter ->
            Szene("v3_lehre_$chapter", schriften = MITTEL, breit = true) { V3LehreKapitelScene(chapter, expanded = true) }
        } + listOf(
            Szene("v3_lehre_vayus", schriften = MITTEL, breit = true) { V3LehreKapitelScene(YogaLehre.VAYUS, vayu = Vayu.APANA) },
            // Die vāyus neben der Figur (links drei, rechts zwei) erst ab 412 dp bei Schrift unter 1,5.
            Szene("v3_lehre_vayus_$WIDE_DP", schriften = NORMAL, breite = WIDE_DP) { V3LehreKapitelScene(YogaLehre.VAYUS, vayu = Vayu.APANA) },
            Szene("v3_begriffe", kern = hasText("Studienlage"), schriften = MITTEL, breit = true) { V3BegriffeScene(expanded = true) },
            // Das Ende der hohen Seite (länger als das hohe Bild): die Gruppe der Lehre in den Begriffe, nach dem Sprung.
            Szene("v3_begriffe_lehre", breit = true) { V3BegriffeScene(expanded = true, focus = V3Wissen.LORE_TERM_FOCUS) },
            Szene("v3_zonen_blatt", geraet, breit = true) { V3KoerperScene(V3Wissen.chest.copy(sheetOpen = true)) },
            Szene("v3_zonen_blatt_nase", geraet, breit = true) { V3KoerperScene(V3Wissen.nose.copy(sheetOpen = true)) },
            Szene("v3_zonen_blatt_bauch", geraet, breit = true) { V3KoerperScene(V3Wissen.belly.copy(sheetOpen = true)) },
            Szene("v3_wissen_studienlage", geraet, breit = true) { V3WissenScene(evidence = true) },
            Szene("v3_lehre_blatt", geraet, schriften = MITTEL, breit = true) { V3LehreBlattScene(LoreIds.FEUER) },
            // Meins und Logbuch (RN-6, RN-26, RN-29, RN-30, RN-42, RN-57) und die Blätter darüber.
            Szene("v3_meins", kern = kern("Resonanz-Atmung, dann Stille"), schriften = MITTEL, breit = true) { V3MeinsScene(V3Meins.full) },
            Szene("v3_meins_leer", breit = true) { V3MeinsScene(V3Meins.empty) },
            Szene("v3_logbuch", kern = kern("Resonanz-Atmung, dann Stille"), schriften = MITTEL, breit = true) { V3LogbuchScene(V3Meins.logbuch) },
            Szene("v3_logbuch_leeren", breit = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(clearAsk = true)) },
            Szene("v3_eintrag", geraet, kern = kern("ruhiger"), breit = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.evening.id)) },
            Szene("v3_eintrag_ohne", geraet, breit = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.yesterday.id)) },
            Szene("v3_eintrag_aktiv", geraet, breit = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.fire.id)) },
            Szene("v3_eintrag_loeschen", geraet, breit = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.evening.id, deleteAsk = true)) },
            Szene("v3_muster_des_tages", geraet, kern = kern("Ausprobieren"), breit = true) { V3MeinsScene(V3Meins.full, daily = V3Meins.daily) },
            Szene("v3_muster_des_tages_entfernen", geraet, breit = true) {
                V3MeinsScene(V3Meins.full, daily = V3Meins.dailySaved, dailyStatus = DailyStatus.SAVED, dailyArmed = true)
            },
            Szene("v3_muster_des_tages_neu", geraet, breit = true) { V3MeinsScene(V3Meins.full, daily = V3Meins.daily, dailyStatus = DailyStatus.REROLLED) },
            // Editor (RN-27, RN-28, RN-51, RN-52, F16) und die Blätter darüber.
            Szene("v3_editor_neu", kern = MAIN_ACTION, breit = true) { V3EditorScene(V3Editor.fresh) },
            Szene("v3_editor_bearbeiten", breit = true) { V3EditorScene(V3Editor.editing, plate = true) },
            Szene("v3_editor_grenze", breit = true) { V3EditorScene(V3Editor.full) },
            Szene("v3_editor_geaendert", schriften = MITTEL, breit = true) { V3EditorScene(V3Editor.changed, plate = true) },
            Szene("v3_editor_vorschau", breit = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(previewAt = PREVIEW_AT_S)) },
            Szene("v3_editor_speichern", geraet, noScroll = true, breit = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(leaveAsk = true)) },
            Szene("v3_startpunkt", geraet, schriften = MITTEL, breit = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(startSheet = true)) },
            Szene("v3_startpunkt_neu", geraet, breit = true) { V3EditorScene(EditorUiState.Choosing) },
            Szene("v3_editor_name", geraet, noScroll = true, breit = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(renameText = "Abends lang halten")) },
            Szene("v3_editor_wie_beim_oeffnen", geraet, noScroll = true, schriften = MITTEL, breit = true) {
                V3EditorScene(V3Editor.changed, plate = true, initial = EditorInitial(revertAsk = true))
            },
        )
    }
}
