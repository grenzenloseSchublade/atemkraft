package app.atemkraft.ui.screenshots

import android.animation.ValueAnimator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import app.atemkraft.R
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.ReminderSettings
import app.atemkraft.data.Situations
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseFilters
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.OwnCollection
import app.atemkraft.domain.PatternTexts
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.domain.buildTimeline
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.sessionSummary
import app.atemkraft.domain.withoutMarks
import app.atemkraft.playback.MeditationStatus
import app.atemkraft.playback.MeditationUiState
import app.atemkraft.playback.SessionStatus
import app.atemkraft.playback.SessionUiState
import app.atemkraft.ui.TestMatrix
import app.atemkraft.ui.TestMatrix.Device
import app.atemkraft.ui.ablauf.StilleSheet
import app.atemkraft.ui.about.AboutScreen
import app.atemkraft.ui.atemlehre.AtemlehreScreen
import app.atemkraft.ui.atemlehre.PranayamaScreen
import app.atemkraft.ui.atemlehre.YogaLehreScreen
import app.atemkraft.ui.components.CHOICE_CHIPS_TAG
import app.atemkraft.ui.components.FILTER_CHIPS_TAG
import app.atemkraft.ui.components.FeelingAsk
import app.atemkraft.ui.components.MiniNowPlayingBar
import app.atemkraft.ui.components.SafetyDialog
import app.atemkraft.ui.detail.DetailActions
import app.atemkraft.ui.detail.DetailAdjustInputs
import app.atemkraft.ui.detail.DetailPersonal
import app.atemkraft.ui.detail.ExerciseDetailScreen
import app.atemkraft.ui.detail.LastPractice
import app.atemkraft.ui.editor.EditorInitial
import app.atemkraft.ui.editor.EditorUiState
import app.atemkraft.ui.einstellungen.EinstellungenInitial
import app.atemkraft.ui.einstellungen.ErinnerungSystem
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.glossary.GlossaryScreen
import app.atemkraft.ui.learn.LearnActions
import app.atemkraft.ui.learn.LearnScreen
import app.atemkraft.ui.learn.ProgramsScreen
import app.atemkraft.ui.log.LogbookActions
import app.atemkraft.ui.log.LogbookScreen
import app.atemkraft.ui.meins.DailyStatus
import app.atemkraft.ui.meins.LogbuchInitial
import app.atemkraft.ui.meins.LogbuchStatus
import app.atemkraft.ui.navigation.TAB_BAR_GRIP_TAG
import app.atemkraft.ui.own.OwnActions
import app.atemkraft.ui.own.OwnCreationsScreen
import app.atemkraft.ui.own.OwnHistory
import app.atemkraft.ui.own.OwnPatternsScreen
import app.atemkraft.ui.own.OwnView
import app.atemkraft.ui.patterns.PatternEditorState
import app.atemkraft.ui.settings.BackupPreview
import app.atemkraft.ui.settings.NoOpSettingsActions
import app.atemkraft.ui.settings.PatternTransfer
import app.atemkraft.ui.settings.SettingsScreen
import app.atemkraft.ui.settings.SettingsUiState
import app.atemkraft.ui.settings.VoicesScreen
import app.atemkraft.ui.tafel.ResetNote
import app.atemkraft.ui.tafel.TafelSheets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek
import kotlin.math.roundToInt

/**
 * Alle Screens durch die Gates des [ScreenshotHarness] (Wortbruch, Abschneiden, Tippflächen) auf
 * der Breiten-Matrix ([TestMatrix.WIDTH_CONFIGS]): 360 dp bei Schrift 1,0 und 2,0, der
 * ungünstigste Fall für Wortbruch und Abschneiden. Seltene und teure Bilder (Detailseiten,
 * Sicherheitsdialog, Vorlagen-Sheet, Querformat) nur bei 2,0 ([worstCase]). Die höhenabhängigen
 * Gates des Muster-Editors laufen in [DeviceFitTest].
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

        /** Laufende Kurven-Vorschau: 4,5 s nach Play, mitten in „Halten voll“ von 4·1·6. */
        private const val PREVIEW_AT_MS = 4_500L

        /** Vorschau v3 im Editor (RN-27): 6 s im Atemzug 4 · 12 · 8, mitten in „Halten voll“. */
        private const val PREVIEW_AT_S = 6f

        /** SEITE-03: so viel scrollender Inhalt (dp) bleibt quer mindestens sichtbar. */
        private const val MIN_VISIBLE_DP = 120

        /** Breiteste Breite der Matrix (dp): große Telefone in Standard-Anzeigegröße. */
        private const val WIDE_DP = 412

        /** Etwas mehr als die 5 s bis Ruhe-Ansicht bzw. „Beim Atmen dunkel“ (`AtemMotion.FlowIdle`). */
        private const val IDLE_FLOW_MS = 6_000L

        /** „Mehr: …“: So nah (dp) unter der Oberkante der Liste steht der Familienkopf nach dem Sprung. */
        private const val JUMP_TOLERANCE_DP = 120
    }

    private val worstCase get() = fontScale == TestMatrix.MAX_FONT_SCALE

    /** 4-7-8 mit gespeicherter Anpassung ([DetailPage]): Runden, alle drei Phasen, Reset am Start. */
    private val fourSevenEight get() = BuiltInExercises.all.first { it.id == "4-7-8" }

    private val app get() = RuntimeEnvironment.getApplication()

    /**
     * Die vier Tabs: Atmen als Liste, mit zwei Filtern (eine Zeile, [filterRow]), mit dem Anlass mit
     * den meisten Übungen gewählt (samt Verweis auf seinen Bereich), mit diesem Bereich gewählt, mit Suchtreffern und mit einem reinen
     * Bereichstreffer – dabei misst [chipLayout], dass kein Anlass-Chip verrutscht, und [chipRows],
     * dass es genau zwei Zeilen sind; „Eigene“ mit
     * Verlauf (Beispieleinträge), „Tut mir gut“ und vier Mustern (eines mit langem Namen) und leer;
     * Meditation mit offener Feinwahl auf 12 min (scrollt bis 1,3 nicht, LAYOUT-08; „Klang & Stimme“
     * mit offenem Blatt: [meditationSoundSheet]).
     */
    @Test
    fun tabs() {
        var chips: List<String>? = null
        val sameChips = {
            val now = chipLayout()
            val first = chips ?: now.also { chips = it }
            assertEquals("Anlass-Chips verrutscht (Größe oder Zeile geändert)", first, now)
            (now + chipRows()).map { "${device.name}\tfs${(fontScale * 100).toInt()}\tCHIP\t$it" }
        }
        snap("01_atmen", measure = sameChips) { BreatheTab() }
        // Erster Start: Willkommenskarte über dem Block (Nutzer 2026-10-24).
        snap("01_atmen_willkommen", measure = sameChips) { BreatheTab(welcome = true) }
        // Zwei Filter gewählt (MUSTER-12): Familien ohne Treffer fallen weg, die Reihe bleibt eine Zeile.
        snap("01_atmen_filter", prepare = {
            compose.onNodeWithText(app.getString(R.string.filter_short, ExerciseFilters.SHORT_MAX_MINUTES)).performClick()
            compose.onNodeWithText(app.getString(R.string.filter_no_hold)).performClick()
        }, measure = { sameChips() + filterRow() }) { BreatheTab() }
        val widest = Situations.all.maxBy { it.exerciseIds.size }
        snap("01_atmen_anlass_offen", prepare = { compose.onNodeWithText(widest.shortLabel).performClick() }, measure = sameChips) { BreatheTab() }
        snap("01_atmen_suche_treffer", prepare = {
            compose.onNode(hasSetTextAction()).performTextInput("Angst vor der Prüfung")
        }, measure = sameChips) { BreatheTab() }
        // Ohne Treffer: „Nichts gefunden“, „Alle zeigen“ und der Satz, was die Suche kennt.
        snap("01_atmen_suche_leer", prepare = {
            compose.onNode(hasSetTextAction()).performTextInput("Kopfschmerzen")
        }, measure = sameChips) { BreatheTab() }
        // „Mehr: … ›“ unter dem Anlass: wieder die ganze Liste, an die Familie gesprungen (kein Zustand
        // „Bereich“ mehr, Konzept 2026-11-25 A5); ihr Kopf klebt oben. In Gerätehöhe, sonst gäbe es nichts zu springen.
        snap("01_atmen_mehr", tab = Tab.ATMEN, screen = true, prepare = {
            compose.onNodeWithText(widest.shortLabel).performClick()
            val more = hasText(app.getString(R.string.situations_area_link, ""), substring = true)
            val list = compose.onNode(hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            list.performScrollToNode(more)
            val family = compose.onNode(more).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString().substringAfter(": ")
            compose.onNode(more).performClick()
            compose.waitForIdle()
            // Wieder die ganze Liste, und ihr Kopf der Familie steht oben (Original oder klebende Kopie).
            assertEquals(0, compose.onAllNodesWithText(app.getString(R.string.home_results)).fetchSemanticsNodes().size)
            val top = list.fetchSemanticsNode().boundsInRoot.top
            val heads = compose.onAllNodesWithText(family, useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot.top - top }
            assertTrue("„Mehr: $family“ springt nicht zur Familie: $heads", heads.any { it >= -1f && it < JUMP_TOLERANCE_DP * compose.density.density })
        }) { BreatheTab() }
        // Wiederkommen in Gerätehöhe mit Tab-Leiste (SEITE-02): Steht die erste Übungskarte ganz im Bild?
        snap("01_atmen_weiter", tab = Tab.ATMEN, screen = true, measure = { firstCard("01_atmen_weiter", "Resonanz-Atmung") }) { BreatheTab(resume = true) }
        // Reiner Bereichstreffer: „aktivieren“ trifft nur „Aktivieren“, samt ⚠-Zeile.
        snap("01_atmen_suche_bereich", prepare = {
            compose.onNode(hasSetTextAction()).performTextInput("aktivieren")
        }, measure = sameChips) { BreatheTab() }
        snap("13_eigene", tab = Tab.EIGENE) { OwnTab() }
        // Gerätehöhe mit Tab-Leiste (SEITE-02): Steht die erste Sammlungskarte ganz im Bild?
        snap("13_eigene_erste_karte", tab = Tab.EIGENE, screen = true, measure = { firstCard("13_eigene_erste_karte", saved.first().exercise.name) }) { OwnTab() }
        // Zu den Sammlungen gescrollt, „Tut mir gut“ gewählt: Umschalter, Karteikarten mit ◉, „1 / 2“ und
        // „Alle 2 ›“ (Gates TIPPFLAECHE, WORTBRUCH); in Gerätehöhe liegen sie sonst außerhalb.
        snap("13_eigene_tut_mir_gut", tab = Tab.EIGENE, prepare = {
            // Die Liste, nicht der Pager darin (der scrollt auch, aber seitlich).
            compose.onNode(hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
                .performScrollToNode(hasText(app.getString(R.string.own_all_count, 2)))
        }) {
            OwnPatternsScreen(
                savedPatterns = saved,
                actions = OwnActions(onNewPattern = {}, onSelect = {}, onDeletePattern = {}, onOpenSettings = {}),
                favorites = BuiltInExercises.all.sortedByDescending { it.name.length }.take(2),
                history = OwnHistory(entries = logEntries()),
                view = OwnView(collection = OwnCollection.FAVORITES),
                today = DAY,
            )
        }
        // Alle Kreationen als Liste: „Muster gestalten ›“ oben, Zeilen mit Mini-Kurve, Stift und Mülleimer.
        snap("13_eigene_kreationen_alle") {
            OwnCreationsScreen(patterns = saved, onBack = {}, onSelect = {}, onEdit = {}, onDelete = {}, onNewPattern = {})
        }
        // Leer: Verlauf mit dem Satz und „Erste Übung: … ›“; beide Sammlungen leer, also „Tut mir gut“ vorn mit dem Satz zu ◉.
        snap("13_eigene_leer", tab = Tab.EIGENE) {
            OwnPatternsScreen(
                savedPatterns = emptyList(),
                actions = OwnActions(onNewPattern = {}, onSelect = {}, onDeletePattern = {}, onOpenSettings = {}),
                history = OwnHistory(first = BuiltInExercises.all.first { it.id == "resonanz" }),
                today = DAY,
            )
        }
        // Leer und „Eigene Kreationen“ gewählt: Der Reiter schaltet um, „+ Neu“ ist erreichbar (SB-01, F-02).
        snap("13_eigene_leer_kreationen", tab = Tab.EIGENE, prepare = {
            compose.onNodeWithText(app.getString(R.string.own_creations)).performClick()
            compose.waitForIdle()
            compose.onNodeWithContentDescription(app.getString(R.string.own_new_pattern)).assertExists()
        }) {
            OwnPatternsScreen(
                savedPatterns = emptyList(),
                actions = OwnActions(onNewPattern = {}, onSelect = {}, onDeletePattern = {}, onOpenSettings = {}),
                history = OwnHistory(first = BuiltInExercises.all.first { it.id == "resonanz" }),
                today = DAY,
            )
        }
        snap("03_meditation_fein", tab = Tab.MEDITATION, noScroll = true, measure = { meditationRing("03_meditation_fein") }, prepare = {
            // Die Mitte ist klickbar und meldet ihren Zustand als „Feinwahl aus“.
            val closed = app.getString(R.string.meditation_dial_fine_off)
            compose.onNode(
                SemanticsMatcher("Mitte des Zeitrings") { node ->
                    node.config.getOrNull(SemanticsActions.OnClick) != null &&
                        node.config.getOrNull(SemanticsProperties.StateDescription) == closed
                },
            ).performClick()
        }) { MeditationTab(MeditationConfig(minutes = 12)) }
    }

    /**
     * Lage und Größe jedes Anlass-Chips relativ zu seiner Reihe ([CHOICE_CHIPS_TAG]), in dp: Sie
     * sind in jedem Zustand gleich (markiert, blass, nichts), sonst verrutschten die Chips.
     */
    private fun chipLayout(): List<String> {
        val row = compose.onNodeWithTag(CHOICE_CHIPS_TAG, useUnmergedTree = true).fetchSemanticsNode()
        val density = compose.density.density
        fun dp(px: Float) = (px / density).roundToInt()
        return row.children.map { chip ->
            val x = chip.positionInRoot.x - row.positionInRoot.x
            val y = chip.positionInRoot.y - row.positionInRoot.y
            val name = chip.children.firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.Text)?.joinToString() } ?: "?"
            "$name\t${dp(x)},${dp(y)}\t${dp(chip.size.width.toFloat())} × ${dp(chip.size.height.toFloat())} dp"
        }
    }

    /**
     * MUSTER-09: Die Anlass-Chips stehen immer in genau zwei Zeilen; auf 360 dp bei Schrift 1,0
     * passen sie, ohne zu scrollen, sonst scrollen beide Zeilen gemeinsam (Nutzer 2026-10-23); die
     * Fokusfolge bleibt die der Daten. Ergebnis: Zeilen und Scroll-Weg in dp.
     */
    private fun chipRows(): String {
        val row = compose.onNodeWithTag(CHOICE_CHIPS_TAG, useUnmergedTree = true).fetchSemanticsNode()
        val lines = row.children.map { it.positionInRoot.y.roundToInt() }.distinct().size
        val scroller = generateSequence(row.parent) { it.parent }.first { SemanticsProperties.HorizontalScrollAxisRange in it.config }
        val scroll = (scroller.config[SemanticsProperties.HorizontalScrollAxisRange].maxValue() / compose.density.density).roundToInt()
        assertEquals("Anlass-Chips nicht in genau zwei Zeilen (MUSTER-09)", 2, lines)
        // Platzierfolge = Tastatur-Fokusfolge: auch im Scrollfall (abwechselnd) die der Daten.
        val order = row.children.map { chip -> chip.children.firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.Text)?.joinToString() } }
        assertEquals("Anlass-Chips nicht in Datenreihenfolge platziert (Fokusfolge, MUSTER-09)", Situations.all.map { it.shortLabel }, order)
        if (fontScale == 1f) assertEquals("Anlass-Chips scrollen bei Schrift 1,0 auf ${device.widthDp} dp (MUSTER-09)", 0, scroll)
        return "$lines Zeilen, Scroll-Weg $scroll dp"
    }

    /** MUSTER-12: Die Filterreihe ([FILTER_CHIPS_TAG]) steht immer in einer Zeile. Ergebnis: Scroll-Weg in dp. */
    private fun filterRow(): List<String> {
        val row = compose.onNodeWithTag(FILTER_CHIPS_TAG, useUnmergedTree = true).fetchSemanticsNode()
        val lines = row.children.map { it.positionInRoot.y.roundToInt() }.distinct().size
        assertEquals("Filterreihe nicht in einer Zeile (MUSTER-12)", 1, lines)
        val scroller = generateSequence(row.parent) { it.parent }.first { SemanticsProperties.HorizontalScrollAxisRange in it.config }
        val scroll = (scroller.config[SemanticsProperties.HorizontalScrollAxisRange].maxValue() / compose.density.density).roundToInt()
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tFILTER\t1 Zeile, Scroll-Weg $scroll dp")
    }

    /**
     * Weitergeführte Seiten: Logbuch mit allen Gruppen; Einstellungen mit allen längsten Varianten
     * (Hinweis nach zurückgesetzten Einstellungen, „Keine Stimme gewählt“, Stimmen-Katalog offen
     * samt Quelle, „Beim Handywechsel?“ offen, längste Daten-Rückmeldungen, leeres Logbuch);
     * Glossar; Über mit Lizenzen; Atemlehre mit aufgeklappten Köpfen (samt den fünf vāyus) und der Karte „Feuer“;
     * Tab „Lernen“ mit vier Kapiteln, die Programme als eigene Seite und Pranayama mit allen Karten
     * aufgeklappt;
     * Mini-Leiste mit längstem Namen und längstem Phasenwort.
     */
    @Test
    fun pages() {
        snap("04_logbuch") { Logbook() }
        snap("05_einstellungen_daten", prepare = {
            // Beide Anzeige-Karten aufgeklappt, damit die Gates jeden Schalter sehen.
            compose.onAllNodesWithText(app.getString(R.string.settings_display_more)).fetchSemanticsNodes().indices.forEach {
                compose.onAllNodesWithText(app.getString(R.string.settings_display_more))[it].performClick()
            }
            compose.onNodeWithText(app.getString(R.string.settings_data_transfer_more)).performClick()
        }) { Settings() }
        // Seite „Stimmen“: eine Stimme geladen, die übrigen zum Laden (längste Zeilen).
        snap("05_stimmen") { VoicesScreen(state = settingsState(ReminderSettings()), actions = NoOpSettingsActions, onBack = {}) }
        // Erinnerung an: Uhrzeit (breiteste Ziffern) und alle Wochentage als Chips, einer abgewählt.
        snap("05_einstellungen_erinnerung") {
            Settings(ReminderSettings(enabled = true, minuteOfDay = 20 * 60 + 45, days = DayOfWeek.entries.toSet() - DayOfWeek.SUNDAY))
        }
        snap("06_glossar") { GlossaryScreen(onBack = {}) }
        snap("07_ueber_lizenzen") { AboutScreen(onBack = {}, licensesExpanded = true) }
        snap("12_atemlehre_offen", prepare = {
            listOf(R.string.atemlehre_vayus, R.string.atemlehre_rules, R.string.atemlehre_influences, R.string.atemlehre_sources).forEach {
                compose.onNodeWithText(app.getString(it).withoutMarks()).performClick()
            }
        }) { AtemlehreScreen(onBack = {}, onOpenExercise = {}, focus = "feuer") }
        snap("15_lernen", tab = Tab.LERNEN) {
            LearnScreen(LearnActions({}, {}, {}, {}, {}))
        }
        snap("17_programme") {
            ProgramsScreen(programs = BuiltInExercises.all.filter { !it.guided }, onBack = {}, onOpenExercise = {}, markedIds = setOf("buteyko"))
        }
        snap("16_pranayama_offen") { PranayamaScreen(onBack = {}, onOpenExercise = {}, expanded = true) }
        snap("18_yogalehre_offen") { YogaLehreScreen(onBack = {}, onOpenExercise = {}, focus = "feuer", expanded = true) }
        snap("06_glossar_offen") { GlossaryScreen(onBack = {}, expanded = true) }
        snap("11_mini_leiste", heightDp = 160) {
            val longestPhase = listOf(R.string.phase_inhale, R.string.phase_exhale, R.string.phase_hold_full, R.string.session_paused)
                .map(app::getString)
                .maxBy { it.length }
            MiniNowPlayingBar(title = BuiltInExercises.all.maxBy { it.name.length }.name, statusText = longestPhase, onClick = {})
        }
    }

    @Composable
    private fun Logbook() {
        // Atemübungen antippbar wie in der App, die Meditation nicht.
        LogbookScreen(
            entries = logEntries(),
            onBack = {},
            today = DAY,
            // Serie angeschaltet (ab Werk aus): die längste Kopfzeile der Statistik bleibt geprüft.
            showStreak = true,
            actions = LogbookActions(canOpen = { id -> BuiltInExercises.all.any { it.id == id } }, onSetFeeling = { _, _ -> }, onDeleteEntry = {}),
        )
    }

    private fun settingsState(reminder: ReminderSettings) = SettingsUiState(
        reminder = reminder,
        soundMode = SoundMode.entries.first(),
        transition = TransitionEmphasis.entries.first(),
        volume = ToneVolume.entries.first(),
        haptics = true,
        showSafetyWarning = true,
        gongLong = false,
        voiceStates = VoiceCatalog.all.mapIndexed { i, v -> v.id to if (i == 0) VoiceDownloadState.Downloaded else VoiceDownloadState.NotDownloaded }.toMap(),
        activeVoiceId = null,
        piperEngineReady = true,
        settingsResetPending = true,
        logCount = 0,
    )

    @Composable
    private fun Settings(reminder: ReminderSettings = ReminderSettings()) {
        SettingsScreen(
            state = settingsState(reminder),
            actions = NoOpSettingsActions,
            onOpenAbout = {},
            onBack = {},
            transfer = PatternTransfer(
                exportLabel = stringResource(R.string.data_export_done),
                importLabel = pluralStringResource(R.plurals.data_import_done, 120, 120, 380),
                note = stringResource(R.string.data_import_not_backup),
                // Vorschau einer gelesenen Sicherung mit allen Teilen und „Einstellungen ersetzen“.
                preview = BackupPreview(patterns = 120, logbook = 4_000, marked = 12, hasSettings = true),
                withSettings = true,
            ),
        )
    }

    /**
     * Muster-Editor in Listenhöhe: Vorlage „Viloma I“ (sieben Phasen), zweite Phase gewählt,
     * „Ablauf“ und „Aus der Yoga-Lehre“ aufgeklappt; dann laufende Vorschau (Uhr fest, Punkt in
     * „Halten voll“) mit Phase und Restsekunden in den Werten über der Kurve.
     */
    @Test
    fun patternEditor() {
        snap("14_muster_editor_auswahl", prepare = {
            compose.onNodeWithText(app.getString(R.string.pattern_editor_sequence)).performClick()
            compose.onNodeWithText(app.getString(R.string.detail_lore)).performClick()
        }) {
            Editor { PatternEditorState.new(it, template("Viloma I")).apply { select(1) } }
        }
        snap("14_muster_editor_vorschau", prepare = {
            // Uhr erst anhalten, dann den Klick direkt auslösen: Die Vorschau läuft endlos.
            compose.waitForIdle()
            compose.mainClock.autoAdvance = false
            compose.onNodeWithContentDescription(app.getString(R.string.cd_preview_play)).performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
            compose.mainClock.advanceTimeBy(PREVIEW_AT_MS)
        }) {
            Editor { PatternEditorState.new(it, FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 1), FreePhase(FreePhaseType.OUT, 6)))) }
        }
    }

    /** Blatt „Muster des Tages“ mit Tagesmuster und „Selbst gestalten“ (Nutzer 2026-10-30): eigenes Fenster, Aufnahme des ganzen Bildschirms. */
    @Test
    fun dailyPatternSheet() {
        snap("01_atmen_tagesmuster_offen", tab = Tab.ATMEN, screen = true, prepare = {
            compose.onNodeWithContentDescription(app.getString(R.string.home_daily_pattern), substring = true).performClick()
            compose.waitForIdle()
            compose.onNodeWithText(app.getString(R.string.home_create_title)).assertExists()
        }) { BreatheTab() }
    }

    /**
     * Gespeichertes Muster des Tages: Der erste Tipp auf ◉ nimmt es nicht heraus, sondern morpht in
     * den Bestätigungszustand (MUSTER-05, F-03) – vorher löschte er das Muster samt Anpassungen.
     */
    @Test
    fun dailyPatternSheetUnsave() {
        val changes = mutableListOf<Boolean>()
        snap("01_atmen_tagesmuster_entfernen", tab = Tab.ATMEN, screen = true, prepare = {
            compose.onNodeWithContentDescription(app.getString(R.string.home_daily_pattern), substring = true).performClick()
            compose.waitForIdle()
            // Mit Fokus fällt die Bestätigung nicht nach 4 s zurück (Tastatur, D-Pad) – sonst liefe die Uhr des Tests sie ab.
            val mark = compose.onNodeWithContentDescription(app.getString(R.string.cd_pattern_save))
            mark.performSemanticsAction(SemanticsActions.RequestFocus)
            mark.performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
            compose.onNodeWithContentDescription(app.getString(R.string.cd_delete_confirm, PatternTexts.savedDailyName(daily.spec))).assertExists()
            assertTrue("Der erste Tipp darf nichts herausnehmen", changes.isEmpty())
        }) { BreatheTab(dailySaved = true, onDailySavedChange = { changes += it }) }
    }

    /**
     * „Klang & Stimme“ als offenes Blatt über dem Tab (MUSTER-11): ∞ mit Gong alle 15 min, die
     * längste Wahl. Eigenes Fenster wie das Startpunkt-Sheet, also Aufnahme des ganzen Bildschirms.
     */
    @Test
    fun meditationSoundSheet() {
        snap("03_meditation_klang_offen", tab = Tab.MEDITATION, screen = true, prepare = {
            // TalkBack liest die Einstellzeile der Startleiste als eine Schaltfläche: Gong, Stimme, Ablauf –
            // Kommas statt Punkt (S5, 2026-11-26). Knapp in der Höhe nennt die Ansage dasselbe.
            val spoken = listOf(
                "Gong " + app.getString(R.string.meditation_interval_minutes, 15),
                app.getString(R.string.meditation_voice_off),
                app.getString(R.string.meditation_flow_direct),
            ).joinToString(", ")
            compose.onNodeWithContentDescription(spoken, substring = true)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .performClick()
            compose.waitForIdle()
            // Das Blatt ist offen: die Anleitung steht darin.
            compose.onNodeWithText(app.getString(R.string.meditation_guide_label)).assertExists()
        }) { MeditationTab(MeditationConfig(mode = MeditationMode.FREE, gongEveryMin = 15), gongIntervalMin = 15) }
    }

    /**
     * Bausteine v3 (STYLEGUIDE §5.3, `V3_UI`): alle Bausteine und die Atemfigur in einem hohen Bild
     * ([V3BausteineScene]), die Bausteine der Tafel in einem zweiten ([V3TafelBausteineScene]: Mechanik,
     * Abschnitte, Nachfrage, Stepper-Zeilen, Startleiste); bei Schrift 2,0 auch 412 dp breit.
     */
    @Test
    fun v3Bausteine() {
        snap("v3_bausteine") { V3BausteineScene() }
        if (worstCase) snap("v3_bausteine_$WIDE_DP", widthDp = WIDE_DP) { V3BausteineScene() }
        snap("v3_bausteine_tafel") { V3TafelBausteineScene() }
        if (worstCase) snap("v3_bausteine_tafel_$WIDE_DP", widthDp = WIDE_DP) { V3TafelBausteineScene() }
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

    /** „Tut mir gut“ (RN-44, schlicht): ein Tipp auf die Kachel im Raum öffnet die Schicht. */
    @Test
    fun v3TutMirGut() {
        snap("v3_tut_mir_gut", heightDp = windowDp.second, widthDp = windowDp.first, screen = true, prepare = {
            compose.onNodeWithContentDescription("Tut mir gut: 3 gemerkt, zeigen").performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
            compose.onNodeWithText("Was du dir gemerkt hast. Ein Tipp, und du atmest.").assertExists()
        }) { V3RaumScene(V3Raum.withQuick) }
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
            // Mit den Zahlen von 2.11 (RN-11): ab Schrift 1,5 entfallen Sekunden und „Als Nächstes“, der Ring bleibt.
            snap("v3_atmen_zahlen$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.breathingNumbers) }
            snap("v3_wo_bin_ich$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.where) }
            snap("v3_pause$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.paused) }
            snap("v3_halten_offen$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.waiting) }
            snap("v3_ton_fehlt_anruf$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.soundLostCall) }
            snap("v3_ton_fehlt_kopfhoerer$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.soundLostUnplugged) }
            snap("v3_stimme_laedt$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.voiceLoading) }
            snap("v3_stille$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.silence) }
            snap("v3_gong_stumm$x", heightDp = h, widthDp = w, running = true) { V3FlowScene(V3Raum.gongLost) }
            // Ruhe und dunkel kommen nach 5 s ohne Berührung; „Beenden“ bleibt.
            snap("v3_ruhe$x", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Tippen zeigt die Knöpfe") }) { V3FlowScene(V3Raum.calm) }
            snap("v3_ruhe_stille$x", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Tippen zeigt die Knöpfe") }) { V3FlowScene(V3Raum.calmSilence) }
            snap("v3_dunkel$x", heightDp = h, widthDp = w, running = true, prepare = { idleFlow("Bildschirm dunkel. Welle, Ton und Stimme führen weiter.") }) { V3FlowScene(V3Raum.dark) }
            snap("v3_nachklang$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.afterglow) }
            snap("v3_nachspueren$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endCalm) }
            snap("v3_nachspueren_aktivierend$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endActivating) }
            snap("v3_nachspueren_frueh$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endEarly) }
            // RN-21 #ende: „Nochmal · Anpassen“ nach einer Übung, langer Name, aktivierende Wörter.
            snap("v3_nachspueren_anpassen$x", heightDp = h, widthDp = w) { V3FlowScene(V3Raum.endAdjust) }
        }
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
     * eines Begriffs (RN-37) und die Sicherheitsfrage vor Wim Hof (RN-17 #dialog).
     */
    @Test
    fun v3TafelBlaetter() {
        val (w, h) = windowDp
        snap("v3_studienlage", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.nadi, sheet = TafelSheets.EVIDENCE) }
        snap("v3_begriff", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.nadi, sheet = TafelSheets.term(V3Tafel.term)) }
        snap("v3_sicherheit_tafel", heightDp = h, widthDp = w, screen = true) { V3TafelScene(V3Tafel.wimHof, safety = true) }
    }

    /**
     * Wissen, Körper, Yoga-Lehre und Begriffe (Scheibe 6, RN-7, RN-8, RN-8b, RN-10, RN-38, RN-56) als hohes Bild: Wissen
     * aus „Mehr“, der Körper bei Brust & Zwerchfell, Nase & Hals und Bauch (Figur mit Zonen-Knöpfen daneben oder darunter), die Energetik
     * (Kanäle mit Beschriftung beidseits oder untereinander), in Gerätehöhe mit der Mini-Leiste; die Yoga-Lehre ganz offen,
     * von oben in Gerätehöhe, mit *apāna* gewählt und nach dem Sprung zur Karte *laṅghana*; die Begriffe ganz offen, von oben
     * in Gerätehöhe und nach dem Sprung zu HRV (RN-56); das Ende von Lehre und Begriffen; dazu die Figuren groß zum Ansehen.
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
            snap("v3_lehre$x", widthDp = width) { V3LehreScene(expanded = true) }
            snap("v3_lehre_oben$x", heightDp = windowDp.second, widthDp = width) { V3LehreScene(minimized = true) }
            snap("v3_lehre_vayus$x", widthDp = width) { V3LehreScene(vayu = Vayu.APANA) }
            snap("v3_lehre_fokus$x", heightDp = windowDp.second, widthDp = width) { V3LehreScene(focus = V3Wissen.FOCUS) }
            snap("v3_begriffe$x", widthDp = width) { V3BegriffeScene(expanded = true) }
            snap("v3_begriffe_oben$x", heightDp = windowDp.second, widthDp = width) { V3BegriffeScene(minimized = true) }
            snap("v3_begriffe_fokus$x", heightDp = windowDp.second, widthDp = width) { V3BegriffeScene(focus = V3Wissen.TERM_FOCUS) }
            // Das Ende der hohen Seiten (sie sind länger als das hohe Bild): Einflüsse, Quellen, Zeitstrahl und „Begriffe ›“
            // der Lehre, die Gruppe der Lehre in den Begriffe – ganz offen, nach dem Sprung, damit die Gates auch dort greifen.
            snap("v3_lehre_quellen$x", widthDp = width) { V3LehreScene(expanded = true, focus = YogaLehre.INFLUENCES) }
            snap("v3_lehre_zeit$x", widthDp = width) { V3LehreScene(expanded = true, focus = YogaLehre.HISTORY) }
            snap("v3_begriffe_lehre$x", widthDp = width) { V3BegriffeScene(expanded = true, focus = V3Wissen.LORE_TERM_FOCUS) }
        }
        if (!worstCase) {
            // Die vāyus neben der Figur (links drei, rechts zwei) stehen erst ab 412 dp bei Schrift unter 1,5.
            snap("v3_lehre_vayus_$WIDE_DP", widthDp = WIDE_DP) { V3LehreScene(vayu = Vayu.APANA) }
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
     * Zwerchfell (Paar ein/aus), Nase & Hals und Bauch (Vorsicht), das Blatt Studienlage aus Wissen (ohne Übung). Bei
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
     * und mit laufender Vorschau (Punkt auf der Kurve, Phase in der Infozeile); in Gerätehöhe mit der Mini-Leiste (die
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
     * „Name des Musters“ (RN-51 #name). Bei Schrift 2,0 auch 412 dp breit.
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
        snap("v3_lehre_quer", heightDp = qh, widthDp = qw, measure = { pageView("v3_lehre_quer") }) { V3LehreScene(focus = V3Wissen.FOCUS) }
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

    /** Startpunkt-Sheet offen: eigenes Fenster, also Fenster in Gerätegröße ([setUp]) und Aufnahme des ganzen Bildschirms. */
    @Test
    fun patternEditorTemplates() {
        assumeTrue(worstCase)
        snap("14_muster_editor_startpunkt_offen", tab = Tab.EIGENE, tabBar = false, screen = true, prepare = {
            compose.onNodeWithContentDescription(app.getString(R.string.cd_pattern_editor_start, "Box")).performClick()
            compose.waitForIdle()
        }) {
            Editor { PatternEditorState.new(it, template("Box")) }
        }
    }

    /**
     * Jede eingebaute Übung, das Muster des Tages und zwei eigene Muster (langer Name; intensiv mit
     * Stufen): „Was passiert“ aufgeklappt (Figur, Begriffe als Links), bei Übungen mit Yoga-Lehre in
     * der Sicht „Lehre“, sonst „Körper“; 4-7-8 mit gespeicherter Anpassung (Reset am Start).
     */
    @Test
    fun details() {
        assumeTrue(worstCase)
        val intense = template("Viloma I").let { p -> FreePattern(p.phases.mapIndexed { i, phase -> if (i == 5) phase.copy(seconds = 12) else phase }) }
        val pages = (BuiltInExercises.all + daily.exercise).map { it.id to it } + listOf(
            "eigenes_muster" to saved.last().exercise,
            "eigenes_muster_intensiv" to GeneratedExercises.exerciseFrom(intense, "muster-5", "Stufen mit langem Halten", minutes = 5),
        )
        pages.forEach { (name, exercise) ->
            snap("08_detail_$name", prepare = {
                // Per Aktion, nicht per Tipp (weiter unten läge der Tipp auf der festen Startleiste); nur
                // zugeklappt: Der Zustand des Abschnitts bleibt beim Wechsel der Seite im Test stehen.
                val head = compose.onNodeWithText(app.getString(R.string.detail_what_happens))
                if (head.fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription) == app.getString(R.string.state_collapsed)) {
                    head.performSemanticsAction(SemanticsActions.OnClick)
                }
                compose.waitForIdle()
                if (exercise.lore != null) {
                    // Das Segment „Lehre“; SegmentedChoiceRow misst ihre Beschriftungen in ungeplatzten Proben.
                    val lore = compose.onAllNodes(hasText(app.getString(R.string.detail_view_lore)) and hasClickAction())
                    lore[lore.fetchSemanticsNodes().indexOfFirst { it.layoutInfo.isPlaced }].performSemanticsAction(SemanticsActions.OnClick)
                }
            }) { DetailPage(exercise) }
        }
    }

    /**
     * Blatt „Anpassen“ offen über der Detailseite (MUSTER-11): 4-7-8 mit gespeicherter Anpassung und
     * aufgeklappten Phasen, die längste Fassung. Die Zeile in der Start-Leiste ist eine Schaltfläche
     * mit „Anpassen öffnen“, ihr Status in Worten („Anpassen, 6 Runden, danach 10 Minuten Stille,
     * angepasst“). Eigenes Fenster in Gerätegröße, Aufnahme des ganzen Bildschirms.
     */
    @Test
    fun detailAdjustSheet() {
        val rounds = app.resources.getQuantityString(R.plurals.detail_meta_rounds, 6, 6)
        val silence = app.getString(R.string.cd_adjust_status_with_silence, rounds, app.resources.getQuantityString(R.plurals.cd_duration_minutes, 10, 10))
        val row = listOf(app.getString(R.string.adjust_title), silence, app.getString(R.string.adjust_modified)).joinToString(", ")
        snap("08_detail_anpassen_offen", heightDp = device.heightDp, screen = true, prepare = {
            compose.onNodeWithContentDescription(row)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .assert(SemanticsMatcher("onClickLabel") { it.config.getOrNull(SemanticsActions.OnClick)?.label == app.getString(R.string.cd_adjust_open) })
                .performClick()
            compose.waitForIdle()
            compose.onNodeWithText(app.getString(R.string.adjust_intervals)).performClick()
            compose.waitForIdle()
            // Das Blatt ist offen und zeigt „Danach Stille“ und die Phasen.
            compose.onNodeWithText(app.getString(R.string.adjust_silence)).assertExists()
            compose.onNodeWithText(app.getString(R.string.adjust_exhale)).assertExists()
        }) { DetailPage(fourSevenEight) }
    }

    /**
     * Detailseite in der Tiefe wie in der App ([TabFrame] ohne Tab-Leiste, Gerätehöhe): der Griff
     * der Tab-Leiste über der Startleiste mit „Anpassen ›“, ab Werk mit offener Tab-Leiste (E4,
     * 2026-11-25) und nach einem Tipp auf den Griff eingeklappt. `ANATOMIE` prüft, dass seine Tippfläche weder „Anpassen ›“ noch
     * Start überdeckt.
     */
    @Test
    fun detailDepth() {
        snap("08_detail_tiefe", tab = Tab.START, tabBar = false, measure = { gripAbove("08_detail_tiefe") }) { DetailPage(fourSevenEight) }
        snap("08_detail_tiefe_eingeklappt", tab = Tab.START, tabBar = false, prepare = {
            compose.onNodeWithTag(TAB_BAR_GRIP_TAG).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)).performClick()
            compose.waitForIdle()
        }, measure = { gripAbove("08_detail_tiefe_eingeklappt") }) { DetailPage(fourSevenEight) }
    }

    /** Abstand der Tippfläche des Griffs über „Anpassen ›“ in der Startleiste, nur gemessen (`GRIFF`). */
    private fun gripAbove(screen: String): List<String> {
        val grip = compose.onNodeWithTag(TAB_BAR_GRIP_TAG).fetchSemanticsNode()
        val adjust = compose.onNodeWithContentDescription(app.getString(R.string.adjust_title), substring = true).fetchSemanticsNode()
        val gap = (adjust.positionInRoot.y - (grip.positionInRoot.y + grip.size.height)) / compose.density.density
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tGRIFF\t$screen\t${gap.roundToInt()} dp über „Anpassen ›“")
    }

    /**
     * Sicherheitsdialog (MUSTER-06) für die Übungen mit `caution`: eigenes Fenster in Gerätegröße
     * ([setUp]), Aufnahme des ganzen Bildschirms; bei großer Schrift scrollt die Hinweisliste,
     * statt still abzuschneiden.
     */
    @Test
    fun safetyDialog() {
        assumeTrue(worstCase)
        BuiltInExercises.all.filter { it.caution }.forEach { exercise ->
            snap("08_sicherheitsdialog_${exercise.id}", heightDp = windowDp.second, widthDp = windowDp.first, screen = true) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
                SafetyDialog(cautions = exercise.cautions, onConfirm = {}, onDismiss = {})
            }
        }
    }

    /**
     * Vollbild-Session in Gerätehöhe: Vorbereitung, Einatmen, Viloma-Pause, offenes Halten (Wim Hof),
     * Pause, Ende mit Bilanz; dann die Meditation in allen Zuständen. Die Session-Zustände kommen
     * aus den Daten der Übung ([sessionAt]), so wie der BreathSessionController sie setzt; laufend
     * steht „Danach in die Stille“ (an) neben dem Ton in der Kopfzeile, die nie überläuft.
     */
    @Test
    fun session() {
        val exercise = BuiltInExercises.all.first { it.id == "4-7-8" }
        val inhale = sessionAt(exercise, elapsedMs = 1_600) { it.roundIndex == 2 && it.type == PhaseType.INHALE }
        val states = mapOf(
            "vorbereitung" to SessionUiState(
                exerciseName = exercise.name,
                status = SessionStatus.PREPARING,
                roundCount = exercise.rounds,
                countdown = 3,
                patternHint = exercise.instructionHint,
            ),
            "einatmen" to inhale,
            "viloma_pause" to sessionAt(BuiltInExercises.all.first { it.id == "viloma-ein" }, elapsedMs = 800) { it.type == PhaseType.HOLD_FULL },
            "warten" to sessionAt(BuiltInExercises.all.first { it.id == "wim-hof" }, elapsedMs = 23_000) { it.roundIndex == 1 && it.duration !is PhaseDuration.Fixed },
            "pause" to inhale.copy(status = SessionStatus.PAUSED),
            "ende" to inhale.copy(
                status = SessionStatus.FINISHED,
                phaseType = null,
                remainingMs = 0L,
                progress = 1f,
                summary = sessionSummary(exercise.buildTimeline(), exercise.estimatedTotalSeconds() * 1_000L),
            ),
        )
        states.forEach { (name, state) -> snap("09_session_$name", heightDp = device.heightDp) { SessionShot(state) } }
        // Ende mit Antwortreihe zum Befinden (SEC-LEGAL-04): erstes Mal mit Hinweis und ohne Wahl
        // (ruhige Reihe, längste Beschriftungen), danach mit gewählter Antwort (aktivierende Reihe).
        val end = states.getValue("ende")
        snap("09_session_ende_befinden", heightDp = device.heightDp) {
            SessionShot(end.copy(feelingOptions = Feeling.CALM_SCALE), FeelingAsk(onAnswer = {}, intro = true))
        }
        snap("09_session_ende_befinden_gewaehlt", heightDp = device.heightDp) {
            SessionShot(end.copy(feelingOptions = Feeling.ACTIVATING_SCALE, feeling = Feeling.MORE_AWAKE), FeelingAsk(onAnswer = {}))
        }
        val meditation = mapOf(
            "vorbereitung" to MeditationUiState(status = MeditationStatus.PREPARING, countdown = 3),
            "laeuft" to MeditationUiState(status = MeditationStatus.RUNNING, remainingMs = 7 * 60_000L + 12_000L, elapsedMs = 2 * 60_000L + 48_000L),
            "pause" to MeditationUiState(status = MeditationStatus.PAUSED, remainingMs = 7 * 60_000L + 12_000L, elapsedMs = 2 * 60_000L + 48_000L),
            "ende" to MeditationUiState(status = MeditationStatus.FINISHED, elapsedMs = 10 * 60_000L),
        )
        meditation.forEach { (name, state) -> snap("10_meditation_$name", heightDp = device.heightDp) { MeditationShot(state) } }
        snap("10_meditation_ende_befinden", heightDp = device.heightDp) {
            MeditationShot(meditation.getValue("ende").copy(feelingOptions = Feeling.CALM_SCALE, feeling = Feeling.SAME), FeelingAsk(onAnswer = {}, intro = true))
        }
    }

    /**
     * Querformat: Steuerung rechts neben dem Kreis, Breite und Höhe getauscht (Statusleiste
     * vernachlässigt); die Detailseite mit festem Kopf und fester Start-Leiste samt „Anpassen ›“
     * wie in der App im Rahmen ([TabFrame] ohne Tab-Leiste, Tiefe): 360 dp hoch abzüglich Status-
     * und Navigationsleiste, also 288 dp – enger als das A54 quer (384 dp, 312 dp). Gemessen wird
     * die sichtbare Höhe des scrollenden Inhalts (`SICHT`).
     */
    @Test
    @Config(qualifiers = "w920dp-h8000dp-xhdpi")
    fun landscape() {
        assumeTrue(worstCase)
        val box = BuiltInExercises.all.first { it.id == "box-4-4-4-4" }
        val state = sessionAt(box, elapsedMs = 1_600) { it.roundIndex == 2 && it.type == PhaseType.INHALE }
        snap("09_session_quer", heightDp = device.widthDp, widthDp = device.heightDp) { SessionShot(state) }
        snap("10_meditation_quer", heightDp = device.widthDp, widthDp = device.heightDp) {
            MeditationShot(MeditationUiState(status = MeditationStatus.RUNNING, remainingMs = 7 * 60_000L + 12_000L, elapsedMs = 2 * 60_000L + 48_000L))
        }
        snap(
            "08_detail_quer",
            widthDp = device.heightDp,
            tab = Tab.START,
            tabBar = false,
            frameHeightDp = device.widthDp,
            measure = { detailViewport("08_detail_quer") },
        ) { DetailPage(fourSevenEight) }
    }

    /**
     * Erste Bildschirmhöhe einer Tab-Startseite (Seitenkonzept 2026-11-26, SEITE-02), nur gemessen
     * (`ERSTE_KARTE`): Unterkante der Karte [card] gegen die Unterkante der Liste über der Tab-Leiste;
     * liegt die Karte ganz darunter, ist sie nicht einmal komponiert („nicht im Bild“).
     */
    private fun firstCard(screen: String, card: String): List<String> {
        val list = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNode().boundsInRoot
        // Ungeschnittene Lage (positionInRoot + Größe): boundsInRoot schnitte die Karte an der Liste ab
        // und meldete eine angeschnittene Karte als „ganz“.
        val node = compose.onAllNodes(hasText(card) and hasClickAction()).fetchSemanticsNodes().firstOrNull()
        val top = node?.positionInRoot?.y
        val bottom = node?.let { it.positionInRoot.y + it.size.height }
        val density = compose.density.density
        fun dp(px: Float) = (px / density).roundToInt()
        val verdict = when {
            top == null || bottom == null || top >= list.bottom -> "nicht im Bild"
            bottom <= list.bottom + 0.5f -> "ganz, Karte bis ${dp(bottom)} dp"
            else -> "angeschnitten, Karte bis ${dp(bottom)} dp"
        }
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tERSTE_KARTE\t$screen\t$verdict\tListe bis ${dp(list.bottom)} dp")
    }

    /** Sichtbare Höhe des scrollenden Inhalts zwischen festem Kopf und fester Leiste, nur gemessen (`SICHT`). */
    private fun detailViewport(screen: String): List<String> {
        val viewport = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).fetchSemanticsNode()
        val visible = (viewport.size.height / compose.density.density).roundToInt()
        return listOf("${device.name}\tfs${(fontScale * 100).toInt()}\tSICHT\t$screen\t$visible dp")
    }

    /**
     * Detailseite wie in der App; 4-7-8 mit gespeicherter Anpassung (Dauer, alle drei Phasen, 10 min
     * Stille gegen die Vorgabe 5 – der längste Status „6 Runden + 10 min Stille · angepasst“), die
     * anderen mit „Danach Stille“ aus.
     * Eingebaute Übungen tragen die Markierung, Muster den Stift; gespeicherte Muster dazu ◉, Löschen,
     * Duplizieren und „Vorherige Fassung wiederherstellen“. Übungen aus dem Logbuch der Szenen zeigen
     * „Zuletzt geübt: … · danach …“ (die längste Zeile unter den Chips).
     */
    @Composable
    private fun DetailPage(exercise: Exercise) {
        val builtIn = exercise in BuiltInExercises.all
        val pattern = exercise.generated && exercise.id != ExerciseIds.DAILY
        ExerciseDetailScreen(
            exercise = exercise,
            requireSafetyConfirm = false,
            adjustInputs = if (exercise.id == "4-7-8") {
                DetailAdjustInputs(IntervalOverrides(duration = 6, inhale = 5, hold = 8, exhale = 9, silence = 10), silenceDefault = 5)
            } else {
                DetailAdjustInputs(silenceDefault = 0)
            },
            actions = DetailActions(
                onIntervalsChange = {},
                onIntervalsReset = {},
                onConfirmedSafety = {},
                onStart = {},
                onBack = {},
                onOpenLore = {},
                // Gespeicherte Muster tragen ◉ vor Stift und Löschen (drei Aktionen im Kopf).
                onMarkedChange = if (builtIn || pattern) ({ _: Boolean -> }) else null,
                onEditPattern = if (builtIn) null else ({}),
                // Gespeicherte Muster: Löschen im Kopf, Duplizieren und Wiederherstellen am Ende.
                onDeletePattern = if (pattern) ({}) else null,
                onDuplicate = if (pattern) ({}) else null,
                onRestorePrevious = if (pattern) ({}) else null,
            ),
            personal = DetailPersonal(marked = builtIn, last = logEntries().firstOrNull { it.exerciseId == exercise.id }?.let { LastPractice("Di 27.10.\u00A0· abends\u00A0· danach ruhiger", "Dienstag, 27. Oktober, abends, danach ruhiger") }),
        )
    }
}
