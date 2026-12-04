package app.atemkraft.ui.screenshots

import android.animation.ValueAnimator
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.IntSize
import app.atemkraft.R
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.withoutMarks
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.ablauf.FLOW_FIGURE_TAG
import app.atemkraft.ui.ablauf.StilleSheet
import app.atemkraft.ui.atemlehre.AtemlehreScreen
import app.atemkraft.ui.atemlehre.PranayamaScreen
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.editor.EditorInitial
import app.atemkraft.ui.editor.EditorUiState
import app.atemkraft.ui.einstellungen.EinstellungenInitial
import app.atemkraft.ui.einstellungen.ErinnerungSystem
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.meins.DailyStatus
import app.atemkraft.ui.meins.LogbuchInitial
import app.atemkraft.ui.meins.LogbuchStatus
import app.atemkraft.ui.raum.SafetyAsk
import app.atemkraft.ui.tafel.ResetNote
import app.atemkraft.ui.tafel.TafelSheets
import app.atemkraft.ui.theme.AtemkraftTheme
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt
import app.atemkraft.feature.uebungen.R as UebungenR

/**
 * Alle Screens durch die Gates des [ScreenshotHarness] (Wortbruch, Abschneiden, Tippflächen) auf
 * der Breiten-Matrix ([TestMatrix.WIDTH_CONFIGS]): 360 dp bei Schrift 1,0 und 2,0, der
 * ungünstigste Fall für Wortbruch und Abschneiden. Seltene und teure Bilder (die Tafel jeder Übung,
 * die Sicherheitsfrage jeder Übung mit Hinweisen, 412 dp breit, Querformat) nur bei 2,0 ([worstCase]).
 * Gerätegrößen („Stille einrichten“ ohne Scrollen, 360 × 640 bei 1,3) und die Referenzbilder prüft [RaumMatrixTest].
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Fenster groß genug für den höchsten Screen (fontScale 2,0); gerendert wird nur der Testknoten.
@Config(qualifiers = "w412dp-h8000dp-xhdpi")
class ScreenshotTest(device: Device, fontScale: Float) : ScreenshotHarness(device, fontScale) {

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}_fs{1}")
        fun params(): List<Array<Any>> = TestMatrix.WIDTH_CONFIGS.map { (d, fs) -> arrayOf<Any>(d, fs) }

        /** Vorschau v3 im Editor (RN-27): 6 s im Atemzug 4 · 12 · 8, mitten in „Halten voll“. */
        private const val PREVIEW_AT_S = 6f

        /** SEITE-03: so viel scrollender Inhalt (dp) bleibt quer mindestens sichtbar. */
        private const val MIN_VISIBLE_DP = 120

        /** Breiteste Breite der Matrix (dp): große Telefone in Standard-Anzeigegröße. */
        private const val WIDE_DP = 412

        /** So viele ganze Übungen zeigt „Alle Übungen“ bei Schrift 1,0 mindestens im ersten Bild (Befund 15). */
        private const val FIRST_IMAGE_ROWS = 3

        /** Höhe (dp) eines üblichen Geräts mit 360 dp Breite für das erste Bild von „Alle Übungen“ (etwa 360 × 800). */
        private const val FIRST_IMAGE_HEIGHT_DP = 800

        /** Die 5 s bis Ruhe-Ansicht bzw. „Beim Atmen dunkel“ (`AtemMotion.FlowIdle`) und das Abblenden ins Dunkel (`DarkFadeIn`, 1,5 s). */
        private const val IDLE_FLOW_MS = 7_000L
    }

    private val worstCase get() = fontScale == TestMatrix.MAX_FONT_SCALE

    private val app get() = RuntimeEnvironment.getApplication()

    /**
     * Geparkte Lese-Seiten von 2.11 (Eigentümer-Frage Q1, Phase 5): Atemlehre mit aufgeklappten Köpfen (samt den
     * fünf vāyus) und der Karte „Feuer“, Pranayama mit allen Karten aufgeklappt. In keinem Build erreichbar; sie
     * laufen durch die Gates, solange es sie gibt – in ihrem eigenen Theme von 2.11 (Parkplatz, Phase 5, P5-5);
     * die Befunde der Bausteine von 2.11 (`ANATOMIE` an `CardHeader`/`SectionHeader`, `CHIP_UMBRUCH`) sind entfallen.
     */
    @Test
    fun parked() {
        snap("12_atemlehre_offen", prepare = {
            listOf(R.string.atemlehre_vayus, R.string.atemlehre_rules, R.string.atemlehre_influences, R.string.atemlehre_sources).forEach {
                compose.onNodeWithText(app.getString(it).withoutMarks()).performClick()
            }
        }) { AtemkraftTheme { AtemlehreScreen(onBack = {}, onOpenExercise = {}, focus = "feuer") } }
        snap("16_pranayama_offen") { AtemkraftTheme { PranayamaScreen(onBack = {}, onOpenExercise = {}, expanded = true) } }
    }

    /**
     * Bausteine v3 (STYLEGUIDE §5.3): alle Bausteine und die Atemfigur in einem hohen Bild
     * ([V3BausteineScene]), die Bausteine der Tafel in einem zweiten ([V3TafelBausteineScene]: Mechanik,
     * Abschnitte, Nachfrage, Stepper-Zeilen, Startleiste) und die Startleiste mit Ansage in einem eigenen (je Bild eine
     * Glut-Fläche, `EINE-GLUT`); bei Schrift 2,0 auch 412 dp breit.
     */
    @Test
    fun v3Bausteine() {
        snap("v3_bausteine") { V3BausteineScene() }
        if (worstCase) snap("v3_bausteine_$WIDE_DP", widthDp = WIDE_DP) { V3BausteineScene() }
        snap("v3_bausteine_tafel") { V3TafelBausteineScene() }
        if (worstCase) snap("v3_bausteine_tafel_$WIDE_DP", widthDp = WIDE_DP) { V3TafelBausteineScene() }
        snap("v3_bausteine_startleiste") { V3StartBarStatusScene() }
    }

    /**
     * Gegenprobe der Gates `EINE-GLUT` und `LASCHE-FREI` (UX-Prüfung 2026-12-02, E-11 und Raum Variante b): Zwei Hauptknöpfe in
     * einem Bild meldet das Gate, einer nicht; ein Text, der direkt an der Lasche des Raums steht, wird gemeldet, mit Luft nicht.
     */
    @Test
    fun gegenprobeGates() {
        assumeTrue(!worstCase)
        val twoEmbers = probe {
            Column {
                PrimaryButton("Beginnen", onClick = {})
                PrimaryButton("Weiter", onClick = {})
            }
        }
        assertTrue(twoEmbers.toString(), twoEmbers.any { "\tEINE-GLUT\t" in it })
        val oneEmber = probe {
            Column {
                PrimaryButton("Beginnen", onClick = {})
                SecondaryButton("Weiter", onClick = {})
            }
        }
        assertTrue(oneEmber.toString(), oneEmber.isEmpty())
        val tight = probe { TabProbe(gapDp = 0) }
        assertTrue(tight.toString(), tight.any { "\tLASCHE-FREI\t" in it })
        val free = probe { TabProbe(gapDp = 8) }
        assertTrue(free.toString(), free.isEmpty())
    }

    /** Schicht v3 offen („Mehr“, RN-12): eigenes Fenster in Gerätegröße ([setUp]), Aufnahme des ganzen Bildschirms. */
    @Test
    fun v3Schicht() {
        snap("v3_schicht", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3SchichtScene() }
    }

    /**
     * Raum (RN-1) in Gerätehöhe: ohne „Zuletzt“, mit „Zuletzt“ und „Tut mir gut“ (längster Name) und
     * minimiert mit Mini-Leiste (RN-22). Quer in [v3Quer] (Form links, der Rest rechts, RN-40).
     */
    @Test
    fun v3Raum() {
        val h = windowDp.second
        snap("v3_raum", heightDp = h) { V3RaumScene(V3Raum.evening) }
        snap("v3_raum_zuletzt", heightDp = h) { V3RaumScene(V3Raum.withQuick) }
        snap("v3_raum_minimiert", heightDp = h) { V3RaumScene(V3Raum.withQuick, minimized = true) }
        snap("v3_raum_muster_fehlt", heightDp = h) { V3RaumScene(V3Raum.patternGone) }
        // RN-41: Schrift 2,0 auch in der breitesten Breite (Kacheln nebeneinander oder untereinander).
        if (worstCase) snap("v3_raum_zuletzt_$WIDE_DP", heightDp = h, widthDp = WIDE_DP) { V3RaumScene(V3Raum.withQuick) }
    }

    /**
     * Erststart (RN-32): Gruß „Schön, dass du da bist.“, Resonanz-Atmung 3 min und das Band „Neu hier?“ unter „Lieber nur
     * Stille“; der Raum scrollt bei großer Schrift. Bei Schrift 2,0 auch 412 dp breit, quer in [v3Quer].
     */
    @Test
    fun v3Erststart() {
        val h = windowDp.second
        snap("v3_erststart", heightDp = h) { V3RaumScene(V3Raum.firstStart) }
        if (worstCase) snap("v3_erststart_$WIDE_DP", heightDp = h, widthDp = WIDE_DP) { V3RaumScene(V3Raum.firstStart) }
    }

    /**
     * Nach der ersten Sitzung zurück im Raum: die Zeile zur Benachrichtigung mit „Erlauben“ und „Nicht jetzt“ (UX-Prüfung
     * 2026-12-02, Befund 1); bei Schrift 2,0 auch 412 dp breit – die beiden stehen dann untereinander, kein Wort bricht.
     */
    @Test
    fun v3RaumErlaubnis() {
        val h = windowDp.second
        snap("v3_raum_erlaubnis", heightDp = h) { V3RaumScene(V3Raum.withQuick, notificationOffer = true) }
        if (worstCase) snap("v3_raum_erlaubnis_$WIDE_DP", heightDp = h, widthDp = WIDE_DP) { V3RaumScene(V3Raum.withQuick, notificationOffer = true) }
    }

    /** „Wie ist dir gerade?“ entfaltet (RN-2, angespannt): Schicht über dem Raum, eigenes Fenster. */
    @Test
    fun v3RaumWie() {
        snap("v3_raum_wie", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3RaumScene(V3Raum.tense) }
    }

    /** Schicht „Mehr“ über dem Raum (RN-12). */
    @Test
    fun v3Mehr() {
        snap("v3_mehr", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3MehrScene() }
    }

    /** „Tut mir gut“ (RN-44, schlicht): die Schicht über dem Raum (offen hält sie der Raum, `RaumUiState.markedOpen`). */
    @Test
    fun v3TutMirGut() {
        snap("v3_tut_mir_gut", heightDp = windowDp.second, widthDp = windowDp.first, screen = true, prepare = {
            compose.onNodeWithText("Was du dir gemerkt hast. Ein Tipp, und du atmest.").assertExists()
        }) { V3RaumScene(V3Raum.withQuick.copy(markedOpen = true)) }
    }

    /** Sicherheitsfrage v3 vor einer intensiven Übung („Zuletzt: Wim Hof“), Texte wie 2.11 (RN-17 folgt). */
    @Test
    fun safetyDialogV3() {
        assumeTrue(worstCase)
        snap("v3_sicherheit", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3RaumScene(V3Raum.safety) }
    }

    /**
     * Ablauf im Vollbild (RN-45): Countdown, Atmen, Pause, Stille nach dem Atmen und Nachspüren ruhig
     * (RN-5), aktivierend (RN-21) und früh beendet (RN-45b), in Gerätehöhe.
     */
    @Test
    fun v3Ablauf() {
        val h = windowDp.second
        // Bei Schrift 2,0 zusätzlich in der breitesten Breite der Matrix (412 dp, LAYOUT-03).
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { w ->
            val x = if (w == device.widthDp) "" else "_$w"
            snap("v3_countdown$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.countdown) }
            snap("v3_atmen$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.breathing) }
            // Mit den Zahlen von 2.11 (RN-11): in der Bedienschicht, ab Schrift 1,5 ohne Sekunden und „Als Nächstes“; die Haarlinie bleibt.
            snap("v3_atmen_zahlen$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.breathingNumbers) }
            snap("v3_wo_bin_ich$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.where) }
            snap("v3_pause$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.paused) }
            // Nach einem Prozesstod (E-9) und der Rückweg nach „In die Stille“ bzw. „Von vorne“ (Entscheidung 2026-12-02).
            snap("v3_pause_unterbrochen$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.pausedInterrupted) }
            snap("v3_stille_rueckweg$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.silenceUndo) }
            snap("v3_countdown_rueckweg$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.countdownUndo) }
            snap("v3_halten_offen$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.waiting) }
            snap("v3_ton_fehlt_anruf$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.soundLostCall) }
            snap("v3_ton_fehlt_kopfhoerer$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.soundLostUnplugged) }
            snap("v3_stimme_laedt$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.voiceLoading) }
            snap("v3_stille$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.silence) }
            snap("v3_gong_stumm$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.gongLost) }
            // Ruhe und dunkel kommen nach 5 s ohne Berührung; „Beenden“ bleibt.
            snap("v3_ruhe$x", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Tippen zeigt und verbirgt die Knöpfe") }) { V3FlowScene(V3Raum.calm) }
            snap("v3_ruhe_stille$x", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Tippen zeigt und verbirgt die Knöpfe") }) { V3FlowScene(V3Raum.calmSilence) }
            snap("v3_dunkel$x", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Bildschirm dunkel. Welle und Ton führen weiter, die Stimme in den ersten Atemzügen.") }) { V3FlowScene(V3Raum.dark) }
            snap("v3_nachklang$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.afterglow) }
            snap("v3_nachspueren$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endCalm) }
            snap("v3_nachspueren_aktivierend$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endActivating) }
            snap("v3_nachspueren_frueh$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endEarly) }
            // RN-21 #ende: „Nochmal · Anpassen“ nach einer Übung, langer Name, aktivierende Wörter.
            snap("v3_nachspueren_anpassen$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endAdjust) }
        }
    }

    /**
     * Szenen „ab Werk“ (Paket 3): Atmen, Ruhe, Pause, „Wirklich beenden?“, Halten und Seufzer, wie sie nach der Installation zu
     * sehen sind ([V3Werk], echte Vorgaben). Alle Gates laufen, auch `FIGUR-FREI`.
     */
    @Test
    fun v3AbWerk() {
        val h = windowDp.second
        val w = windowDp.first
        snap("v3_werk_atmen", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Werk.breathing, V3Werk.breathingAnchor) }
        snap("v3_werk_ruhe", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Tippen zeigt und verbirgt die Knöpfe") }) { V3FlowScene(V3Werk.calm, V3Werk.breathingAnchor) }
        snap("v3_werk_pause", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Werk.paused, V3Werk.breathingAnchor.copy(running = false)) }
        snap("v3_werk_halten", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Werk.hold, V3Werk.holdAnchor) }
        snap("v3_werk_seufzer", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Werk.sigh, V3Werk.sighAnchor) }
    }

    /** „Wirklich beenden?“ ab Werk (eigenes Fenster in Gerätegröße wie [v3FrageBeenden]). */
    @Test
    fun v3AbWerkFrage() {
        snap("v3_werk_frage", heightDp = windowDp.second, widthDp = windowDp.first, running = true, screen = true) { V3FlowScene(V3Werk.askStop, V3Werk.breathingAnchor.copy(running = false)) }
    }

    /**
     * Feste Höhen beim Atmen (G7, `FIGUR-FEST`): Die Figur ist in jeder Phase gleich groß – mit und ohne Hinweis, beim Halten, im
     * Nachatmen und während „Wo bin ich?“. Vorher maßen sich die Worte zuerst, und die Form schrumpfte für „Wo bin ich?“ um ein
     * Drittel (Bericht zum Test am S24, 2.9 Nr. 3).
     */
    @Test
    fun v3FigurFest() {
        val base = V3Raum.breathing
        val states = listOf(
            "v3_fest_ein" to base,
            "v3_fest_halten" to base.copy(phase = PhaseType.HOLD_FULL, note = null),
            "v3_fest_noch_ein" to base.copy(phase = PhaseType.INHALE_TOP_UP, phaseLabel = "noch ein"),
            "v3_fest_wo" to base.copy(where = V3Raum.where.where, whereSeq = 1L),
        )
        val sizes = states.map { (name, state) ->
            var size = IntSize.Zero
            snap(name, heightDp = windowDp.second, widthDp = windowDp.first, running = true, measure = {
                size = compose.onNodeWithTag(FLOW_FIGURE_TAG, useUnmergedTree = true).fetchSemanticsNode().size
                emptyList()
            }) { V3FlowScene(state) }
            name to size
        }
        assertTrue("Die Figur ändert beim Atmen ihre Größe (G7): $sizes", sizes.map { it.second }.distinct().size == 1)
    }

    /** „Beenden“ fragt erst (G4): die Schicht „Wirklich beenden?“ über der Pause, beim Atmen und in der Stille (eigenes Fenster in Gerätegröße). */
    @Test
    fun v3FrageBeenden() = frageBeenden("")

    /** [v3FrageBeenden] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetFrageBeenden() {
        assumeTrue(worstCase)
        frageBeenden("_$WIDE_DP")
    }

    /**
     * [v3FrageBeenden] quer, nur bei Schrift 2,0: Die Schicht ist höchstens 90 % von etwa 360 dp hoch; Titel, Sätze, „Weiter atmen“
     * und „Beenden“ ohne WORTBRUCH und ABGESCHNITTEN (eigenes Fenster, gedreht).
     */
    @Test
    fun querSheetFrageBeenden() {
        assumeTrue(worstCase)
        val (qw, qh) = windowDp.second to windowDp.first
        snap("v3_frage_beenden_quer", heightDp = qh, widthDp = qw, running = true, screen = true) { V3FlowScene(V3Raum.askStop) }
        snap("v3_frage_beenden_stille_quer", heightDp = qh, widthDp = qw, running = true, screen = true) { V3FlowScene(V3Raum.askStopSilence) }
    }

    private fun frageBeenden(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_frage_beenden$x", heightDp = h, widthDp = w, running = true, screen = true) { V3FlowScene(V3Raum.askStop) }
        snap("v3_frage_beenden_stille$x", heightDp = h, widthDp = w, running = true, screen = true) { V3FlowScene(V3Raum.askStopSilence) }
    }

    /** Ruhe-Ansicht und „Beim Atmen dunkel“: 5 s ohne Berührung vergehen lassen, dann steht [hint] da. */
    private fun idleFlow(hint: String) {
        // Erst zusammensetzen, dann die Bild-Uhr vorstellen (die Wartezeit läuft im Effekt).
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(IDLE_FLOW_MS)
        compose.waitForIdle()
        compose.onNodeWithText(hint, useUnmergedTree = true).assertExists()
    }

    /** Nachfrage bei laufender Übung (RN-22 #konflikt) über dem minimierten Raum: eigenes Fenster in Gerätegröße. */
    @Test
    fun v3Konflikt() {
        snap("v3_konflikt", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3RaumScene(V3Raum.conflict, minimized = true) }
    }

    /** Raum mit „Zu Ende · Wie ist dir jetzt? ›“ in der Mini-Leiste (RN-22 #4): Nachspüren öffnet nicht von selbst. */
    @Test
    fun v3RaumZuEnde() {
        snap("v3_raum_zu_ende", heightDp = windowDp.second) { V3RaumEndedScene() }
    }

    /**
     * Einstellungen (RN-11) als ganze, hohe Seite: wie die Tafel, nach einer beschädigten Einstellungsdatei (Hinweis oben,
     * RN-42) und ohne deutsche Sprachausgabe (RN-42, ohne Einträge: keine Zeile „Logbuch leeren …“); bei Schrift 2,0 auch
     * 412 dp breit. Quer in [v3Quer].
     */
    @Test
    fun v3Einstellungen() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { w ->
            val x = if (w == device.widthDp) "" else "_$w"
            snap("v3_einstellungen$x", widthDp = w) { V3SettingsScene() }
            snap("v3_einstellungen_zurueckgesetzt$x", widthDp = w) { V3SettingsScene(V3Raum.settingsReset) }
            snap("v3_einstellungen_ohne_sprache$x", widthDp = w) { V3SettingsScene(V3Raum.settingsNoSpeech) }
        }
    }

    /** Schicht „Ton und Welle“ (RN-50) über den Einstellungen: eigenes Fenster in Gerätegröße. */
    @Test
    fun v3TonUndWelle() {
        snap("v3_ton_und_welle", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3SettingsScene(initial = EinstellungenInitial(toneOpen = true)) }
    }

    /** Nachfrage „Logbuch leeren?“ (RN-57) über den Einstellungen: eigenes Fenster in Gerätegröße. */
    @Test
    fun v3EinstellungenLeeren() {
        snap("v3_einstellungen_leeren", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3SettingsScene(initial = EinstellungenInitial(clearAsk = true)) }
    }

    /**
     * Stimmen (RN-33, RN-42 „Stimme lädt nicht“) als ganze Seite: wie die Tafel (gewählt, lädt 40 %, kein Netz, „nur nicht
     * kommerziell“), mit vorbereiten, entpacken und den übrigen Fehlern, ohne deutsche Sprachausgabe und aus der Stille
     * (RN-33b, mit Mini-Leiste); bei Schrift 2,0 auch 412 dp breit. Quer in [v3Quer].
     */
    @Test
    fun v3Stimmen() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { w ->
            val x = if (w == device.widthDp) "" else "_$w"
            snap("v3_stimmen$x", widthDp = w) { V3StimmenScene(V3Stimmen.tafel) }
            snap("v3_stimmen_fehler$x", widthDp = w) { V3StimmenScene(V3Stimmen.fehler) }
            snap("v3_stimmen_ohne_sprache$x", widthDp = w) { V3StimmenScene(V3Stimmen.ohneSprache) }
            snap("v3_stimmen_aus_stille$x", widthDp = w) { V3StimmenScene(V3Stimmen.tafel, StimmenBack.STILLE, running = true) }
        }
    }

    /**
     * Erinnerung (RN-34) aus (ab Werk: Uhrzeit und Tage gesperrt mit Grund), an (08:30, Mo–Fr) und gesperrt von Android
     * (RN-42, mit „Android-Einstellungen“ und dem Satz, wenn es keine Seite dafür gibt); bei Schrift 2,0 auch 412 dp breit.
     */
    @Test
    fun v3Erinnerung() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { w ->
            val x = if (w == device.widthDp) "" else "_$w"
            snap("v3_erinnerung_aus$x", widthDp = w) { V3ErinnerungScene(V3Stimmen.aus) }
            snap("v3_erinnerung_an$x", widthDp = w) { V3ErinnerungScene(V3Stimmen.an) }
            snap("v3_erinnerung_gesperrt$x", widthDp = w) { V3ErinnerungScene(V3Stimmen.an, ErinnerungSystem(allowed = false, systemMissing = true)) }
        }
    }

    /** Blatt „Uhrzeit wählen“ (RN-54) über der Erinnerung: eigenes Fenster in Gerätegröße. */
    @Test
    fun v3Uhrzeit() {
        snap("v3_uhrzeit", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3ErinnerungScene(V3Stimmen.an, timeOpen = true) }
    }

    /**
     * Sicherung (RN-35, RN-55, RN-42) als ganze Seite: ab Werk aus den Einstellungen, gesichert und zurückgeholt (Haken,
     * Datei, Hinweise), die Fehler (keine Sicherung und Schreibfehler mit offenem „Beim Handywechsel?“, zu groß, nichts
     * übernehmbar) und gekürzt Gelesenes, aus Meins mit der Mini-Leiste (RN-55b) und aus dem Logbuch (RN-55c); bei Schrift
     * 2,0 auch 412 dp breit. Das Blatt „In der Datei“ in [v3SicherungVorschau], quer in [v3Quer].
     */
    @Test
    fun v3Sicherung() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { w ->
            val x = if (w == device.widthDp) "" else "_$w"
            snap("v3_sicherung$x", widthDp = w) { V3SicherungScene() }
            snap("v3_sicherung_ok$x", widthDp = w) { V3SicherungScene(V3Sicherung.ok) }
            snap("v3_sicherung_fehler$x", widthDp = w) { V3SicherungScene(V3Sicherung.fehler, transferOpen = true) }
            snap("v3_sicherung_zu_gross$x", widthDp = w) { V3SicherungScene(V3Sicherung.zuGross) }
            snap("v3_sicherung_nichts$x", widthDp = w) { V3SicherungScene(V3Sicherung.nichts) }
            snap("v3_sicherung_ohne_auswahl$x", widthDp = w) { V3SicherungScene(V3Sicherung.ohneAuswahl) }
            snap("v3_sicherung_gekuerzt$x", widthDp = w) { V3SicherungScene(V3Sicherung.gekuerzt) }
            snap("v3_sicherung_meins$x", widthDp = w) { V3SicherungScene(back = SicherungBack.MINE, running = true) }
            snap("v3_sicherung_logbuch$x", widthDp = w) { V3SicherungScene(back = SicherungBack.LOG) }
        }
    }

    /**
     * Blatt „In der Datei“ (RN-35 #vorschau) über der Sicherung: eigenes Fenster in Gerätegröße, mit Einstellungen in der
     * Datei („Einstellungen ersetzen“ an) und ohne. Bei Schrift 2,0 auch 412 dp breit ([wideSheetSicherung]).
     */
    @Test
    fun v3SicherungVorschau() = sicherungVorschau("")

    /** [v3SicherungVorschau] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetSicherung() {
        assumeTrue(worstCase)
        sicherungVorschau("_$WIDE_DP")
    }

    private fun sicherungVorschau(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_sicherung_vorschau$x", heightDp = h, widthDp = w, screen = true) { V3SicherungScene(V3Sicherung.vorschau) }
        snap("v3_sicherung_vorschau_ohne$x", heightDp = h, widthDp = w, screen = true) { V3SicherungScene(V3Sicherung.vorschauOhne) }
    }

    /**
     * Über (RN-36, RN-42) als ganze Seite: aus den Einstellungen, mit offenen Lizenzen (Atkinson Hyperlegible, Stimmen) und
     * nach einem Fehler (Hintergrundfehler oben, „Kein Browser“ unter dem Quellcode), aus Mehr; bei Schrift 2,0 auch 412 dp.
     */
    @Test
    fun v3Ueber() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { w ->
            val x = if (w == device.widthDp) "" else "_$w"
            snap("v3_ueber$x", widthDp = w) { V3UeberScene() }
            snap("v3_ueber_lizenzen$x", widthDp = w) { V3UeberScene(licenses = true) }
            snap("v3_ueber_fehler$x", widthDp = w) { V3UeberScene(back = UeberBack.MORE, lastError = V3Sicherung.LAST_ERROR, failedLink = V3_FAILED_SOURCE) }
        }
    }

    /**
     * „Stille einrichten“ (RN-23) in Gerätehöhe: die letzte Wahl (20 min, Gong alle 10 min, Body-Scan),
     * „∞ offen“ mit „Vorher atmen“ und mit der Mini-Leiste einer laufenden Übung; bei Schrift 2,0 auch 412 dp
     * breit (quer in [v3Quer]). Ohne Mini-Leiste scrollt die Seite bis Schrift 1,3 nicht (`SCROLLT`):
     * „Klang & Stimme“ steht über dem Knopf (LAYOUT-08, wie der Meditations-Tab von 2.11).
     */
    @Test
    fun v3StilleEinrichten() {
        val h = windowDp.second
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_stille_einrichten$x", heightDp = h, widthDp = width, noScroll = true) { V3StilleScene(V3Stille.chosen) }
            snap("v3_stille_einrichten_offen$x", heightDp = h, widthDp = width) { V3StilleScene(V3Stille.open, running = true) }
        }
    }

    /**
     * „Klang & Stimme“ (RN-24) über „Stille einrichten“: gewählt (regelmäßig, Body-Scan, Thorsten) und
     * ohne Gong und ohne Stimme (Gründe stehen daneben); „Ton und Welle“ aus der Stille (RN-50 #stille).
     * Eigenes Fenster in Gerätegröße.
     */
    @Test
    fun v3KlangStimme() {
        val (w, h) = windowDp
        snap("v3_klang_stimme", heightDp = h, widthDp = w, screen = true) { V3StilleScene(V3Stille.chosen, StilleSheet.SOUND) }
        snap("v3_klang_stimme_ohne", heightDp = h, widthDp = w, screen = true) { V3StilleScene(V3Stille.without, StilleSheet.SOUND) }
        snap("v3_stille_ton_und_welle", heightDp = h, widthDp = w, screen = true) { V3StilleScene(V3Stille.chosen, StilleSheet.TONE) }
    }

    /**
     * Stille läuft und beendet (RN-25, RN-5b, RN-5) in Gerätehöhe: Body-Scan mit nächstem Gong, Pause,
     * offen (∞), ohne Zeit, „Vorher atmen“; früh beendet (Nochmal · Anpassen), zu Ende mit Gong und
     * „Resonanz-Atmung → Stille“; der Raum mit der Mini-Leiste der Stille. Bei Schrift 2,0 auch 412 dp breit
     * (quer in [v3Quer]). „Beenden“ und die Zeit stehen in jedem laufenden Zustand (BEENDEN, SICHTBAR).
     */
    @Test
    fun v3StilleLaeuft() {
        val h = windowDp.second
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_stille_laeuft$x", heightDp = h, widthDp = width, running = true) { V3FlowScene(V3Stille.running) }
            snap("v3_stille_pause$x", heightDp = h, widthDp = width, running = true) { V3FlowScene(V3Stille.paused) }
            snap("v3_stille_offen$x", heightDp = h, widthDp = width, running = true) { V3FlowScene(V3Stille.runningOpen) }
            snap("v3_stille_ohne_zeit$x", heightDp = h, widthDp = width, running = true) { V3FlowScene(V3Stille.withoutTime) }
            snap("v3_vorher_atmen$x", heightDp = h, widthDp = width, running = true) { V3FlowScene(V3Stille.breathBefore) }
            snap("v3_stille_beendet$x", heightDp = h, widthDp = width) { V3FlowScene(V3Stille.ended) }
            snap("v3_stille_zu_ende$x", heightDp = h, widthDp = width) { V3FlowScene(V3Stille.finished) }
            snap("v3_vorher_atmen_ende$x", heightDp = h, widthDp = width) { V3FlowScene(V3Stille.breathBeforeEnded) }
            snap("v3_raum_minimiert_stille$x", heightDp = h, widthDp = width) { V3RaumStilleScene() }
        }
    }

    /**
     * „Alle Übungen“ (RN-13, Scheibe 3) als hohes Bild: die ganze Liste nach Familie (Gewohnheiten, eigene Muster,
     * Legende ◉), „Bis 3 min“, alle drei Filter, leer (RN-42 #filter-leer), nach Atemform und A–Z (RN-14); in
     * Gerätehöhe mit der Mini-Leiste. Bei Schrift 2,0 auch 412 dp breit (quer in [v3Quer]).
     */
    @Test
    fun v3AlleUebungen() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_alle_uebungen$x", widthDp = width) { V3UebungenScene(V3Uebungen.all) }
            snap("v3_alle_uebungen_bis3$x", widthDp = width) { V3UebungenScene(V3Uebungen.short) }
            snap("v3_alle_uebungen_filter$x", widthDp = width) { V3UebungenScene(V3Uebungen.allFilters) }
            snap("v3_filter_leer$x", widthDp = width) { V3UebungenScene(V3Uebungen.empty) }
            snap("v3_alle_uebungen_atemform$x", widthDp = width) { V3UebungenScene(V3Uebungen.shape) }
            snap("v3_alle_uebungen_az$x", widthDp = width) { V3UebungenScene(V3Uebungen.az) }
            snap("v3_alle_uebungen_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3UebungenScene(V3Uebungen.all, minimized = true) }
        }
    }

    /**
     * Anlässe (RN-46) und Suche (RN-14) in „Alle Übungen“ als hohes Bild: Stress, Kurzatmig (Notruf-Satz zuerst,
     * Gewohnheiten), Wach (sanft und kräftig getrennt); „478“ (Name, Ziffern), „Yoga“ (Lernreihenfolge, Lehre),
     * „beruhigen“ (Familie mit „Dazu: …“), „Abend“ (eigenes Muster, Anlass) und „Kopfschmerzen“ (nichts gefunden,
     * die sieben Anlässe). Bei Schrift 2,0 auch 412 dp breit (quer in [v3Quer]).
     */
    @Test
    fun v3AnlassUndSuche() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_anlass_stress$x", widthDp = width) { V3UebungenScene(V3Uebungen.stress) }
            snap("v3_anlass_kurzatmig$x", widthDp = width) { V3UebungenScene(V3Uebungen.breathless) }
            snap("v3_anlass_wach$x", widthDp = width) { V3UebungenScene(V3Uebungen.awake) }
            listOf("478" to V3Uebungen.Q_478, "yoga" to V3Uebungen.Q_YOGA, "beruhigen" to V3Uebungen.Q_CALM, "abend" to V3Uebungen.Q_EVENING, "leer" to V3Uebungen.Q_NONE)
                .forEach { (name, q) -> snap("v3_suche_$name$x", widthDp = width) { V3UebungenScene(V3Uebungen.search(q), query = q) } }
        }
    }

    /**
     * Inhalt vor Bedienung (UX-Prüfung 2026-12-02, Befund 15): „Alle Übungen“ zeigt bei 360 dp und Schrift 1,0 auf einem üblichen
     * Gerät ([FIRST_IMAGE_HEIGHT_DP] hoch) im ersten Bild mindestens drei Übungen (▶ ganz im Bild; vorher standen 14 Bedienelemente
     * vor der ersten). Auf 360 × 640 sind es zwei – die Sätze der Liste nach Familie brauchen den Platz; der Wert steht in der
     * `.tsv`. Dazu das Blatt „Filtern und ordnen“ offen, ohne und mit Filtern – eigenes Fenster in Gerätegröße.
     */
    @Test
    fun v3FilterBlatt() {
        var whole = 0
        listOf(windowDp.second, FIRST_IMAGE_HEIGHT_DP).forEach { height ->
            snap("v3_alle_uebungen_erstes_bild_$height", heightDp = height, measure = {
                val frame = compose.onNodeWithTag(SHOT).fetchSemanticsNode().boundsInRoot
                val starts = compose.onAllNodes(SemanticsMatcher("▶") { node -> node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { it.endsWith(" beginnen") } == true })
                    .fetchSemanticsNodes()
                whole = starts.count { node -> node.boundsInRoot.top >= frame.top && node.boundsInRoot.bottom <= frame.bottom }
                val tops = starts.take(FIRST_IMAGE_ROWS).joinToString(" ") { ((it.positionInRoot.y - frame.top) / compose.density.density).toInt().toString() }
                listOf("ERSTES_BILD\t$whole Übungen\t▶ bei $tops dp")
            }) { V3UebungenScene(V3Uebungen.all) }
        }
        if (!worstCase) assertTrue("Im ersten Bild nur $whole Übungen", whole >= FIRST_IMAGE_ROWS)
        listOf("" to V3Uebungen.all, "_filter" to V3Uebungen.short).forEach { (x, state) ->
            snap("v3_filter_blatt$x", heightDp = windowDp.second, widthDp = windowDp.first, screen = true, prepare = {
                // Das Blatt bleibt beim Wechsel der Szene offen (gleicher Platz in der Komposition): nur öffnen, wenn es zu ist.
                val title = app.getString(UebungenR.string.uebungen_filter_row)
                if (compose.onAllNodes(hasText(title) and isHeading()).fetchSemanticsNodes().isEmpty()) {
                    compose.onNode(hasText(title) and hasClickAction()).performClick()
                }
                compose.waitForIdle()
            }) { V3UebungenScene(state) }
        }
    }

    /** Sicherheitsfrage über „Alle Übungen“ (▶ an Wim Hof): Die Schale zeichnet sie über jeder Seite. Eigenes Fenster in Gerätegröße. */
    @Test
    fun safetyDialogV3Liste() {
        snap("v3_sicherheit_liste", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3UebungenScene(V3Uebungen.all, safety = true) }
    }

    /**
     * Tafel einer Übung (Scheibe 4, RN-3, RN-15, RN-17, RN-47, RN-49) als hohes Bild: Nadi Shodhana (◉ gemerkt, „Zuletzt
     * geübt“ mit Befinden), Resonanz-Atmung (5 min Stille danach, gestern noch ohne Befinden), Box-Atmung, Wim Hof
     * (Hinweise oben, Abschnitte der Mechanik) und Buteyko (Gewohnheit ohne Startleiste); in Gerätehöhe mit der
     * Mini-Leiste; die Muster-Tafel Abendwelle (RN-31, ◉ ✎ Löschen, Fassungen) auch mit der Nachfrage vor dem Löschen,
     * hoch und in Gerätehöhe mit Mini-Leiste.
     * Bei Schrift 2,0 auch 412 dp breit (quer in [v3Quer]).
     */
    @Test
    fun v3Tafel() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_tafel_nadi$x", widthDp = width) { V3TafelScene(V3Tafel.nadi) }
            snap("v3_tafel_resonanz$x", widthDp = width) { V3TafelScene(V3Tafel.resonanz) }
            snap("v3_tafel_box$x", widthDp = width) { V3TafelScene(V3Tafel.box) }
            snap("v3_tafel_wimhof$x", widthDp = width) { V3TafelScene(V3Tafel.wimHof) }
            snap("v3_tafel_gewohnheit$x", widthDp = width) { V3TafelScene(V3Tafel.buteyko) }
            snap("v3_tafel_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3TafelScene(V3Tafel.nadi, minimized = true) }
            snap("v3_tafel_angepasst$x", widthDp = width) { V3TafelScene(V3Tafel.resonanzAdjusted) }
            snap("v3_tafel_zurueckgesetzt$x", heightDp = windowDp.second, widthDp = width) { V3TafelScene(V3Tafel.nadiPlain, resetNote = ResetNote.BAR) }
            snap("v3_tafel_muster$x", widthDp = width) { V3TafelScene(V3Tafel.wave) }
            snap("v3_tafel_muster_loeschen$x", widthDp = width) { V3TafelScene(V3Tafel.wave, deleteAsk = true) }
            // In Gerätehöhe mit Mini-Leiste: Die Nachfrage scrollt mit, die Startleiste bleibt ganz (LAYOUT-03).
            snap("v3_tafel_muster_loeschen_geraet$x", heightDp = windowDp.second, widthDp = width) {
                V3TafelScene(V3Tafel.wave, minimized = true, deleteAsk = true)
            }
        }
    }

    /**
     * Blatt „Anpassen“ über der Tafel (RN-16, eigenes Fenster in Gerätegröße): Resonanz-Atmung mit Dauer, 5 min Stille
     * und aufgeklappten Phasen (Ausatmen 7 s angepasst), 4-7-8-Atmung mit Runden und Stille aus, Nadi Shodhana mit
     * Dauer und Seiten direkt nach ↺ (Satz „Anpassungen zurückgesetzt“), Wim Hof (Runden, Halten offen, Hinweis vor dem
     * Start), Abendwelle als Muster (nur Dauer und Stille, RN-31). Bei Schrift 2,0 auch 412 dp breit ([wideSheetAnpassen]).
     */
    @Test
    fun v3Anpassen() = anpassen("")

    /** [v3Anpassen] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetAnpassen() {
        assumeTrue(worstCase)
        anpassen("_$WIDE_DP")
    }

    private fun anpassen(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_anpassen_dauer$x", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.resonanzAdjusted, sheet = TafelSheets.ADJUST_PHASES) }
        snap("v3_anpassen_runden$x", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.fourSevenEight, sheet = TafelSheets.ADJUST) }
        snap("v3_anpassen_nadi$x", heightDp = h, widthDp = w, screen = true) {
            V3TafelScene(V3Tafel.nadiPlain, sheet = TafelSheets.ADJUST_PHASES, resetNote = ResetNote.SHEET)
        }
        snap("v3_anpassen_wimhof$x", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.wimHof, sheet = TafelSheets.ADJUST) }
        snap("v3_anpassen_muster$x", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.wave, sheet = TafelSheets.ADJUST) }
    }

    /**
     * Über der Tafel (eigenes Fenster in Gerätegröße): Blatt Studienlage (RN-48, drei Stufen, „Diese Übung.“), Blatt
     * eines Begriffs (RN-37), die Sicherheitsfrage vor Wim Hof (RN-17 #dialog) und die Kurz-Tafel (N2, Querverweis als Blatt):
     * Wim Hof (intensiv, Runden) und Nadi Shodhana (Sanskrit in der Meta, Lehre) – bei Schrift 2,0 auch 412 dp breit.
     */
    @Test
    fun v3TafelBlaetter() {
        val (w, h) = windowDp
        snap("v3_studienlage", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.nadi, sheet = TafelSheets.EVIDENCE) }
        snap("v3_begriff", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.nadi, sheet = TafelSheets.term(V3Tafel.term)) }
        snap("v3_sicherheit_tafel", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.wimHof, safety = true) }
        snap("v3_kurz_tafel", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.box, peek = V3Tafel.wimHof) }
        snap("v3_kurz_tafel_nadi", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.box, peek = V3Tafel.nadi) }
        if (worstCase) {
            snap("v3_kurz_tafel_$WIDE_DP", heightDp = h, widthDp = WIDE_DP, screen = true) { V3TafelScene(V3Tafel.box, peek = V3Tafel.wimHof) }
        }
    }

    /**
     * Die Tafel jeder eingebauten Übung als hohes Bild, bei Schrift 2,0: So laufen alle Texte der Übungen (Mechanik,
     * Hinweise, Lehre, Studienlage) durch die Gates. Löst die Detailseiten jeder Übung von 2.11 (`08_detail_*`) ab
     * (Phase 5, P5-4); die Muster-Tafel steht in [v3Tafel].
     */
    @Test
    fun v3TafelAlle() {
        assumeTrue(worstCase)
        BuiltInExercises.all.forEach { exercise -> snap("v3_tafel_alle_${exercise.id}") { V3TafelScene(V3Tafel.state(exercise.id)) } }
    }

    /**
     * Sicherheitsfrage (MUSTER-06) vor jeder Übung mit Hinweisen (`caution`), bei Schrift 2,0: eigenes Fenster in
     * Gerätegröße ([setUp]), Aufnahme des ganzen Bildschirms; bei großer Schrift scrollen die Hinweise, statt still
     * abzuschneiden. Löst den Sicherheitsdialog von 2.11 (`08_sicherheitsdialog_*`) ab (Phase 5, P5-4).
     */
    @Test
    fun safetyDialogV3Alle() {
        assumeTrue(worstCase)
        BuiltInExercises.all.filter { it.caution }.forEach { exercise ->
            val ask = V3Raum.withQuick.copy(last = V3Raum.option(exercise.id), safety = SafetyAsk(exercise.name, exercise.cautions))
            snap("v3_sicherheit_${exercise.id}", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) { V3RaumScene(ask) }
        }
    }

    /**
     * Wissen, Körper, Yoga-Lehre und Begriffe (Scheibe 6, RN-7, RN-8, RN-8b, RN-10, RN-38, RN-56) als hohes Bild: Wissen
     * aus „Mehr“, der Körper bei Brust & Zwerchfell, Nase & Hals und Bauch (Figur mit Zonen-Knöpfen daneben oder darunter), die Energetik
     * (Kanäle mit Beschriftung beidseits oder untereinander), in Gerätehöhe mit der Mini-Leiste; Wissen mit „Weiterlesen“; die
     * Yoga-Lehre: ihr Inhalt (hoch und von oben in Gerätehöhe), jedes Kapitel ganz offen, die *vāyus* mit *apāna*, „Die Muster“
     * nach dem Sprung zur Karte *laṅghana* und an ihrem Ende, die Karte als Blatt über dem Editor; die Begriffe ganz offen, von
     * oben in Gerätehöhe und nach dem Sprung zu HRV (RN-56) und ihr Ende; dazu die Figuren groß zum Ansehen.
     * Bei Schrift 2,0 auch 412 dp breit (quer in [v3Quer]); bei 1,0 auch 384 und 412 dp, wo Knöpfe neben den Figuren stehen.
     */
    @Test
    fun v3Wissen() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_wissen$x", widthDp = width) { V3WissenScene() }
            snap("v3_koerper$x", widthDp = width) { V3KoerperScene(V3Wissen.chest) }
            snap("v3_koerper_nase$x", widthDp = width) { V3KoerperScene(V3Wissen.nose) }
            snap("v3_koerper_bauch$x", widthDp = width) { V3KoerperScene(V3Wissen.belly) }
            snap("v3_energetik$x", widthDp = width) { V3KoerperScene(V3Wissen.energetics) }
            snap("v3_wissen_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3WissenScene(minimized = true) }
            snap("v3_koerper_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3KoerperScene(V3Wissen.chest, minimized = true) }
            snap("v3_wissen_weiterlesen$x", heightDp = windowDp.second, widthDp = width) { V3WissenScene(continueLore = YogaLehre.VAYUS) }
            snap("v3_lehre$x", widthDp = width) { V3LehreScene(continueLore = YogaLehre.VAYUS) }
            snap("v3_lehre_oben$x", heightDp = windowDp.second, widthDp = width) { V3LehreScene(minimized = true) }
            // Jedes Kapitel ganz offen (die vāyus mit apāna gewählt), die Muster nach dem Sprung zur Karte und an ihrem Ende.
            YogaLehre.anchors.filter { it != YogaLehre.VAYUS }.forEach { chapter ->
                snap("v3_lehre_$chapter$x", widthDp = width) { V3LehreKapitelScene(chapter, expanded = true) }
            }
            snap("v3_lehre_vayus$x", widthDp = width) { V3LehreKapitelScene(YogaLehre.VAYUS, vayu = Vayu.APANA) }
            snap("v3_lehre_fokus$x", heightDp = windowDp.second, widthDp = width) { V3LehreKapitelScene(YogaLehre.PATTERNS, focus = V3Wissen.FOCUS) }
            snap("v3_lehre_muster_ende$x", widthDp = width) { V3LehreKapitelScene(YogaLehre.PATTERNS, expanded = true, focus = V3Wissen.LAST_PATTERN) }
            snap("v3_begriffe$x", widthDp = width) { V3BegriffeScene(expanded = true) }
            snap("v3_begriffe_oben$x", heightDp = windowDp.second, widthDp = width) { V3BegriffeScene(minimized = true) }
            snap("v3_begriffe_fokus$x", heightDp = windowDp.second, widthDp = width) { V3BegriffeScene(focus = V3Wissen.TERM_FOCUS) }
            // Das Ende der hohen Seite (länger als das hohe Bild): die Gruppe der Lehre in den Begriffen – ganz offen, nach dem
            // Sprung, damit die Gates auch dort greifen.
            snap("v3_begriffe_lehre$x", widthDp = width) { V3BegriffeScene(expanded = true, focus = V3Wissen.LORE_TERM_FOCUS) }
        }
        if (!worstCase) {
            // Die vāyus neben der Figur (links drei, rechts zwei) stehen erst ab 412 dp bei Schrift unter 1,5.
            snap("v3_lehre_vayus_$WIDE_DP", widthDp = WIDE_DP) { V3LehreKapitelScene(YogaLehre.VAYUS, vayu = Vayu.APANA) }
            // Die Zonen-Knöpfe neben der Figur erst ab etwa 384 dp (A54) bei Schrift unter 1,5: dort die feste Pillenbreite
            // und die verkleinerte Figur prüfen, je Zone und in der Energetik.
            listOf(TestMatrix.A54.widthDp, WIDE_DP).forEach { width ->
                snap("v3_koerper_$width", widthDp = width) { V3KoerperScene(V3Wissen.chest) }
                snap("v3_koerper_nase_$width", widthDp = width) { V3KoerperScene(V3Wissen.nose) }
                snap("v3_koerper_bauch_$width", widthDp = width) { V3KoerperScene(V3Wissen.belly) }
                snap("v3_energetik_$width", widthDp = width) { V3KoerperScene(V3Wissen.energetics) }
            }
        }
        snap("v3_koerper_figuren") { V3KoerperFigurenScene() }
    }

    /**
     * Blätter aus Wissen und Körper (eigenes Fenster in Gerätegröße): Zonen-Blatt „Was hier passiert“ (RN-9) bei Brust &
     * Zwerchfell (Paar ein/aus), Nase & Hals und Bauch (Vorsicht), das Blatt Studienlage aus Wissen (ohne Übung), die Karte der
     * Lehre als Blatt über dem Editor (Feuer: mit Warnung). Bei
     * Schrift 2,0 auch 412 dp breit ([wideSheetWissen]).
     */
    @Test
    fun v3WissenBlaetter() = wissenBlaetter("")

    /** [v3WissenBlaetter] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetWissen() {
        assumeTrue(worstCase)
        wissenBlaetter("_$WIDE_DP")
    }

    private fun wissenBlaetter(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_zonen_blatt$x", heightDp = h, widthDp = w, screen = true) { V3KoerperScene(V3Wissen.chest.copy(sheetOpen = true)) }
        snap("v3_zonen_blatt_nase$x", heightDp = h, widthDp = w, screen = true) { V3KoerperScene(V3Wissen.nose.copy(sheetOpen = true)) }
        snap("v3_zonen_blatt_bauch$x", heightDp = h, widthDp = w, screen = true) { V3KoerperScene(V3Wissen.belly.copy(sheetOpen = true)) }
        snap("v3_wissen_studienlage$x", heightDp = h, widthDp = w, screen = true) { V3WissenScene(evidence = true) }
        snap("v3_lehre_blatt$x", heightDp = h, widthDp = w, screen = true) { V3LehreBlattScene(LoreIds.FEUER) }
    }

    /**
     * Meins (Scheibe 5, RN-6) als hohes Bild mit den Prototyp-Daten: Woche, Logbuch, „Tut mir gut“ mit Stille, eigene
     * Muster, Muster des Tages, Sicherung; „Vier Wochen“ offen; leer (RN-42 lf1, lf2); neun Markierungen zugeklappt
     * („Alle 9 zeigen“) und aufgeklappt; in Gerätehöhe mit der Mini-Leiste. Logbuch (RN-29) ganz, mit der Nachfrage zum
     * Leeren (RN-57) und leer (RN-42 lf3). Bei Schrift 2,0 auch 412 dp breit (quer in [v3Quer]).
     */
    @Test
    fun v3Meins() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_meins$x", widthDp = width) { V3MeinsScene(V3Meins.full) }
            snap("v3_meins_vier_wochen$x", widthDp = width) { V3MeinsScene(V3Meins.fourWeeks) }
            snap("v3_meins_leer$x", widthDp = width) { V3MeinsScene(V3Meins.empty) }
            snap("v3_meins_alle$x", widthDp = width) { V3MeinsScene(V3Meins.manyMarked) }
            snap("v3_meins_alle_offen$x", widthDp = width) { V3MeinsScene(V3Meins.manyMarked, markedOpen = true) }
            snap("v3_meins_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3MeinsScene(V3Meins.full, minimized = true) }
            snap("v3_logbuch$x", widthDp = width) { V3LogbuchScene(V3Meins.logbuch) }
            snap("v3_logbuch_leeren$x", widthDp = width) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(clearAsk = true)) }
            snap("v3_logbuch_leer$x", widthDp = width) { V3LogbuchScene(V3Meins.logbuchEmpty, LogbuchInitial(status = LogbuchStatus.CLEARED)) }
            snap("v3_logbuch_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3LogbuchScene(V3Meins.logbuch, minimized = true) }
        }
    }

    /**
     * Blatt „Eintrag“ über dem Logbuch (RN-30, eigenes Fenster in Gerätegröße): mit Befinden und Stille danach (#start),
     * noch ohne Befinden (#ohne), aktivierend (#aktiv) und mit der Nachfrage vor dem Löschen (#loeschen). Bei Schrift 2,0
     * auch 412 dp breit ([wideSheetEintrag]).
     */
    @Test
    fun v3Eintrag() = eintrag("")

    /** [v3Eintrag] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetEintrag() {
        assumeTrue(worstCase)
        eintrag("_$WIDE_DP")
    }

    private fun eintrag(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_eintrag$x", heightDp = h, widthDp = w, screen = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.evening.id)) }
        snap("v3_eintrag_ohne$x", heightDp = h, widthDp = w, screen = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.yesterday.id)) }
        snap("v3_eintrag_aktiv$x", heightDp = h, widthDp = w, screen = true) { V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.fire.id)) }
        snap("v3_eintrag_loeschen$x", heightDp = h, widthDp = w, screen = true) {
            V3LogbuchScene(V3Meins.logbuch, LogbuchInitial(entryId = V3Meins.evening.id, deleteAsk = true))
        }
    }

    /**
     * Blatt „Muster des Tages“ über Meins (RN-26, eigenes Fenster in Gerätegröße): ungespeichert („Morgen kommt ein
     * neues.“), gespeichert mit der Bestätigung, „Entfernen?“ nach dem ersten Tipp, entfernt und nach ↻ („Neues Muster: …“). Bei Schrift 2,0 auch 412 dp breit ([wideSheetMusterDesTages]).
     */
    @Test
    fun v3MusterDesTages() = musterDesTages("")

    /** [v3MusterDesTages] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetMusterDesTages() {
        assumeTrue(worstCase)
        musterDesTages("_$WIDE_DP")
    }

    private fun musterDesTages(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_muster_des_tages$x", heightDp = h, widthDp = w, screen = true) { V3MeinsScene(V3Meins.full, daily = V3Meins.daily) }
        snap("v3_muster_des_tages_gespeichert$x", heightDp = h, widthDp = w, screen = true) {
            V3MeinsScene(V3Meins.full, daily = V3Meins.dailySaved, dailyStatus = DailyStatus.SAVED)
        }
        snap("v3_muster_des_tages_entfernen$x", heightDp = h, widthDp = w, screen = true) {
            V3MeinsScene(V3Meins.full, daily = V3Meins.dailySaved, dailyStatus = DailyStatus.SAVED, dailyArmed = true)
        }
        snap("v3_muster_des_tages_entfernt$x", heightDp = h, widthDp = w, screen = true) {
            V3MeinsScene(V3Meins.full, daily = V3Meins.daily, dailyStatus = DailyStatus.REMOVED)
        }
        snap("v3_muster_des_tages_neu$x", heightDp = h, widthDp = w, screen = true) {
            V3MeinsScene(V3Meins.full, daily = V3Meins.daily, dailyStatus = DailyStatus.REROLLED)
        }
    }

    /**
     * Muster-Editor (Scheibe 5, RN-27) als hohes Bild: neues Muster 4 · 12 · 8 (intensiv, Hinweis, Ablauf offen),
     * Abendwelle beim Bearbeiten (gespeichert, „Danach Stille“ 5 min), zwölf Phasen an der Grenze (RN-51 #grenze:
     * Hinzufügen gesperrt, der Satz darunter, Kurve eng), nach dem Startpunkt 4-7-8 mit „Rückgängig“ (RN-51 #rueckgaengig)
     * und mit laufender Vorschau (Punkt auf der Kurve, Phase in der Infozeile); Abendwelle geändert mit ↺ im Kopf und nach
     * dem Zurücksetzen mit „Rückgängig“ (F16); in Gerätehöhe mit der Mini-Leiste (die
     * Startleiste bleibt ganz); Abendwelle bei „Bewegung reduzieren“ (Name ohne Laufschrift). Bei Schrift 2,0 auch 412 dp breit (quer in [v3Quer]).
     */
    @Test
    fun v3Editor() {
        val widths = if (worstCase) listOf(device.widthDp, WIDE_DP) else listOf(device.widthDp)
        widths.forEach { width ->
            val x = if (width == device.widthDp) "" else "_$width"
            snap("v3_editor_neu$x", widthDp = width) { V3EditorScene(V3Editor.fresh) }
            snap("v3_editor_bearbeiten$x", widthDp = width) { V3EditorScene(V3Editor.editing, plate = true) }
            snap("v3_editor_grenze$x", widthDp = width) { V3EditorScene(V3Editor.full) }
            snap("v3_editor_rueckgaengig$x", widthDp = width) { V3EditorScene(V3Editor.undo) }
            snap("v3_editor_geaendert$x", widthDp = width) { V3EditorScene(V3Editor.changed, plate = true) }
            snap("v3_editor_zurueckgesetzt$x", widthDp = width) { V3EditorScene(V3Editor.reverted, plate = true) }
            snap("v3_editor_vorschau$x", widthDp = width) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(previewAt = PREVIEW_AT_S)) }
            snap("v3_editor_minimiert$x", heightDp = windowDp.second, widthDp = width) { V3EditorScene(V3Editor.fresh, minimized = true) }
            // „Bewegung reduzieren“: Der Name im Kopf bricht zwischen Wörtern um statt als Laufschrift (LAYOUT-03).
            withReducedMotion { snap("v3_editor_ruhig$x", widthDp = width) { V3EditorScene(V3Editor.editing, plate = true) } }
        }
    }

    /**
     * [block] mit „Animationen entfernen“ (Animator-Skala 0, `rememberReduceMotion`); danach wie vorher. Der Setter ist im
     * SDK verborgen, unter Robolectric aber da (Reflexion, nur im Test).
     */
    private fun withReducedMotion(block: () -> Unit) {
        val scale = ValueAnimator::class.java.getMethod("setDurationScale", Float::class.javaPrimitiveType)
        scale.invoke(null, 0f)
        try {
            block()
        } finally {
            scale.invoke(null, 1f)
        }
    }

    /**
     * Blätter und Dialoge über dem Editor (eigenes Fenster in Gerätegröße): „Muster speichern?“ (RN-51 #speichern), das
     * Blatt „Startpunkt“ aus dem Editor (RN-28, „angepasst“) und für ein neues Muster über dem leeren Editor (RN-52) sowie
     * „Name des Musters“ (RN-51 #name) und „Wie beim Öffnen?“ (F16). Bei Schrift 2,0 auch 412 dp breit.
     */
    @Test
    fun v3EditorSpeichern() = editorSpeichern("")

    /** [v3EditorSpeichern] im breitesten Fenster der Matrix (412 dp), nur bei Schrift 2,0 (LAYOUT-03). */
    @Test
    fun wideSheetEditorSpeichern() {
        assumeTrue(worstCase)
        editorSpeichern("_$WIDE_DP")
    }

    private fun editorSpeichern(x: String) {
        val h = windowDp.second
        val w = if (x.isEmpty()) windowDp.first else WIDE_DP
        snap("v3_editor_speichern$x", heightDp = h, widthDp = w, screen = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(leaveAsk = true)) }
        snap("v3_startpunkt$x", heightDp = h, widthDp = w, screen = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(startSheet = true)) }
        snap("v3_startpunkt_neu$x", heightDp = h, widthDp = w, screen = true) { V3EditorScene(EditorUiState.Choosing) }
        snap("v3_editor_name$x", heightDp = h, widthDp = w, screen = true) { V3EditorScene(V3Editor.fresh, initial = EditorInitial(renameText = "Abends lang halten")) }
        snap("v3_editor_wie_beim_oeffnen$x", heightDp = h, widthDp = w, screen = true) { V3EditorScene(V3Editor.changed, plate = true, initial = EditorInitial(revertAsk = true)) }
    }

    /**
     * Vorschau v3 quer (RN-40) bei Schrift 2,0: Raum, Atmen, offenes Halten, „Stille einrichten“ (ohne
     * Form), laufende Stille („Beenden“ in Zone E), „Alle Übungen“ (eine Spalte, mittig), die Suche „beruhigen“ und die
     * Tafel Nadi Shodhana (links Kopf und Mechanik, rechts die Abschnitte und die Startleiste), die Muster-Tafel mit der
     * Nachfrage vor dem Löschen oben in der linken Spalte, Meins, Logbuch, der Editor (links Kurve, rechts Werkzeug), Wissen
     * und der Körper (links Figur, rechts Text) in Anatomie und Energetik, dazu Erststart, Einstellungen, Stimmen, Erinnerung,
     * Sicherung und Über. Jede Seite mit scrollendem Inhalt zeigt davon mindestens 120 dp (SEITE-03, [pageView]). Eigenes,
     * breites Fenster wie [landscape]: Im schmalen Fenster der übrigen Szenen sähe das Bild nur die Mitte
     * der Szene, die Gates aber alles.
     */
    @Test
    @Config(qualifiers = "w920dp-h8000dp-xhdpi")
    fun v3Quer() {
        assumeTrue(worstCase)
        val (qw, qh) = windowDp.second to windowDp.first
        snap("v3_raum_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_raum_quer") }) { V3RaumScene(V3Raum.withQuick) }
        snap("v3_erststart_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_erststart_quer") }) { V3RaumScene(V3Raum.firstStart) }
        snap("v3_atmen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_atmen_quer") }, running = true) { V3FlowScene(V3Raum.breathing) }
        snap("v3_atmen_zahlen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_atmen_zahlen_quer") }, running = true) { V3FlowScene(V3Raum.breathingNumbers) }
        snap("v3_einstellungen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_einstellungen_quer") }) { V3SettingsScene() }
        snap("v3_stimmen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_stimmen_quer") }) { V3StimmenScene(V3Stimmen.tafel) }
        snap("v3_erinnerung_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_erinnerung_quer") }) { V3ErinnerungScene(V3Stimmen.an) }
        snap("v3_sicherung_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_sicherung_quer") }) { V3SicherungScene(V3Sicherung.ok) }
        snap("v3_ueber_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_ueber_quer") }) { V3UeberScene() }
        snap("v3_halten_offen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_halten_offen_quer") }, running = true) { V3FlowScene(V3Raum.waiting) }
        snap("v3_stille_einrichten_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_stille_einrichten_quer") }) { V3StilleScene(V3Stille.chosen) }
        snap("v3_stille_laeuft_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_stille_laeuft_quer") }, running = true) { V3FlowScene(V3Stille.running) }
        snap("v3_alle_uebungen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_alle_uebungen_quer") }) { V3UebungenScene(V3Uebungen.all) }
        snap("v3_suche_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_suche_quer") }) { V3UebungenScene(V3Uebungen.search(V3Uebungen.Q_CALM), query = V3Uebungen.Q_CALM) }
        snap("v3_tafel_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_tafel_quer") }) { V3TafelScene(V3Tafel.nadi) }
        snap("v3_tafel_muster_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_tafel_muster_quer") }) { V3TafelScene(V3Tafel.wave, deleteAsk = true) }
        snap("v3_meins_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_meins_quer") }) { V3MeinsScene(V3Meins.full) }
        snap("v3_logbuch_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_logbuch_quer") }) { V3LogbuchScene(V3Meins.logbuch) }
        snap("v3_editor_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_editor_quer") }) { V3EditorScene(V3Editor.fresh) }
        snap("v3_editor_bearbeiten_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_editor_bearbeiten_quer") }) { V3EditorScene(V3Editor.editing, plate = true) }
        snap("v3_wissen_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_wissen_quer") }) { V3WissenScene() }
        snap("v3_koerper_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_koerper_quer") }) { V3KoerperScene(V3Wissen.chest) }
        snap("v3_energetik_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_energetik_quer") }) { V3KoerperScene(V3Wissen.energetics) }
        snap("v3_lehre_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_lehre_quer") }) { V3LehreScene() }
        snap("v3_lehre_kapitel_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_lehre_kapitel_quer") }) {
            V3LehreKapitelScene(YogaLehre.PATTERNS, focus = V3Wissen.FOCUS)
        }
        snap("v3_begriffe_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_begriffe_quer") }) { V3BegriffeScene(focus = V3Wissen.TERM_FOCUS) }
    }

    /**
     * SEITE-03 (RN-40): Quer bleibt auf jeder Seite mit festem Kopf oder fester Leiste mindestens [MIN_VISIBLE_DP] scrollender
     * Inhalt sichtbar (`SICHT`); der größte scrollende Bereich zählt. Szenen ohne scrollenden Bereich (Atmen) messen nichts.
     */
    private fun pageView(screen: String): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNodes()
        if (nodes.isEmpty()) return emptyList()
        val visible = (nodes.maxOf { it.boundsInRoot.height } / compose.density.density).roundToInt()
        assertTrue("SEITE-03: $screen zeigt quer nur $visible dp Inhalt (mindestens $MIN_VISIBLE_DP)", visible >= MIN_VISIBLE_DP)
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tSICHT\t$screen\t$visible dp")
    }
}
