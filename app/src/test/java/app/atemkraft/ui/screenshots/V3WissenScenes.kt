package app.atemkraft.ui.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.Glossary
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.Vayu
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemraumTheme
import app.atemkraft.ui.wissen.BegriffeActions
import app.atemkraft.ui.wissen.BegriffeScreen
import app.atemkraft.ui.wissen.KoerperActions
import app.atemkraft.ui.wissen.KoerperScreen
import app.atemkraft.ui.wissen.KoerperUiState
import app.atemkraft.ui.wissen.LehreActions
import app.atemkraft.ui.wissen.LehreKapitelScreen
import app.atemkraft.ui.wissen.LehreReading
import app.atemkraft.ui.wissen.LehreScreen
import app.atemkraft.ui.wissen.LorePatternSheet
import app.atemkraft.ui.wissen.WissenActions
import app.atemkraft.ui.wissen.WissenBack
import app.atemkraft.ui.wissen.WissenScreen
import app.atemkraft.ui.wissen.figure.ChannelFigure
import app.atemkraft.ui.wissen.figure.DiaphragmPair
import app.atemkraft.ui.wissen.figure.PhaseCurve
import app.atemkraft.ui.wissen.figure.VayuFigure
import app.atemkraft.ui.wissen.figure.ZoneFigure

/**
 * Szenen der Scheibe 6 (Wissen RN-7, Körper RN-8 und RN-8b, Zonen-Blatt RN-9, Energetik RN-10, Yoga-Lehre RN-38,
 * Begriffe RN-56) für die Gates des [ScreenshotHarness]: Wissen aus „Mehr“, der Körper in jeder Zone und in der
 * Energetik, das Zonen-Blatt (Brust mit dem Paar ein/aus, Bauch mit der Vorsicht), das Blatt Studienlage aus Wissen, die
 * Yoga-Lehre (Inhalt mit „Weiterlesen“, jedes Kapitel ganz offen, *apāna*, Sprung zur Muster-Karte, die Karte als Blatt über
 * dem Editor), die Begriffe (ganz offen, von oben, mit
 * Sprung zu HRV aus dem Begriff-Blatt) und die Figuren groß zum Ansehen (`v3_koerper_figuren`). Kein Referenzbild.
 */
internal object V3Wissen {
    val chest = KoerperUiState(region = BodyRegion.CHEST_DIAPHRAGM)
    val nose = KoerperUiState(region = BodyRegion.NOSE_THROAT)
    val belly = KoerperUiState(region = BodyRegion.BELLY)
    val energetics = KoerperUiState(layer = BodyLayer.ENERGETICS)

    val wissenActions = WissenActions(
        onBack = {},
        onBody = {},
        onAll = {},
        onYoga = {},
        onLoreChapter = {},
        onEnergetics = {},
        onTerms = {},
        onBreathingBody = {},
    )

    val lehreActions = LehreActions(
        onBack = {},
        onChapter = {},
        onExercise = { _, _ -> },
        onDaily = {},
        onEnergetics = {},
        onTerms = {},
    )

    val begriffeActions = BegriffeActions(
        onBack = {},
        onExercise = { _, _ -> },
        onBody = {},
        onLore = {},
    )

    /** Sprung aus dem Begriff-Blatt einer Tafel („Alle Begriffe ›“ bei HRV, RN-56 zeigt ihn offen). */
    const val TERM_FOCUS = "HRV – Herzratenvariabilität"

    /** Der erste Begriff der Lehre (Sprung in die Gruppe „Aus der Yoga-Lehre“, ganz offen bis zum Ende der Seite). */
    val LORE_TERM_FOCUS: String get() = Glossary.yogaTerms.first().name

    /** Sprung aus der Lehre einer Tafel (Resonanz-Atmung: „Mehr in der Yoga-Lehre ›“). */
    const val FOCUS = LoreIds.LANGHANA

    /** Die letzte Muster-Karte (Sprung ans Ende des Kapitels „Die Muster“, ganz offen). */
    val LAST_PATTERN: String get() = Atemlehre.patterns.last().id

    val koerperActions = KoerperActions(
        onBack = {},
        onRegion = {},
        onLayer = {},
        onSheet = {},
        onExercise = { _, _ -> },
        onLore = {},
    )
}

/**
 * Wissen aus „Mehr“; mit [evidence] das Blatt Studienlage darüber (RN-7 „Wie sicher ist das Wissen?“), mit [continueLore]
 * „Weiterlesen: <Kapitel> ›“ unter der Yoga-Lehre.
 */
@Composable
internal fun V3WissenScene(evidence: Boolean = false, minimized: Boolean = false, continueLore: String? = null) {
    AtemraumTheme {
        WissenScreen(
            actions = V3Wissen.wissenActions,
            back = WissenBack.MORE,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            evidenceOpenInitially = evidence,
            continueLore = continueLore,
        )
    }
}

/** Der Körper aus Wissen ([state]: Zone, Schicht, Zonen-Blatt). */
@Composable
internal fun V3KoerperScene(state: KoerperUiState, minimized: Boolean = false) {
    AtemraumTheme {
        KoerperScreen(
            state = state,
            actions = V3Wissen.koerperActions,
            back = WissenBack.WISSEN,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
    }
}

/** Der Inhalt der Yoga-Lehre aus Wissen; mit [continueLore] „Weiterlesen: <Kapitel> ›“ über den Kapiteln. */
@Composable
internal fun V3LehreScene(continueLore: String? = null, minimized: Boolean = false) {
    val reading = LehreReading().apply { continueLore?.let(::opened) }
    AtemraumTheme {
        LehreScreen(
            actions = V3Wissen.lehreActions,
            back = WissenBack.WISSEN,
            reading = reading,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
    }
}

/**
 * Ein Kapitel der Yoga-Lehre ([chapter]): [expanded] alle Zeilen offen, [vayu] die Wahl der *vāyus*, [focus] der Sprung zu einer
 * Muster-Karte beim Öffnen.
 */
@Composable
internal fun V3LehreKapitelScene(
    chapter: String,
    expanded: Boolean = false,
    vayu: Vayu = Vayu.PRANA,
    focus: String? = null,
    minimized: Boolean = false,
) {
    AtemraumTheme {
        LehreKapitelScreen(
            chapter = chapter,
            actions = V3Wissen.lehreActions,
            reading = LehreReading(),
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            focus = focus,
            expanded = expanded,
            vayu = vayu,
        )
    }
}

/** Die Muster-Karte [patternId] als Blatt über dem Muster-Editor („*…* in der Yoga-Lehre ›“, RN-27). */
@Composable
internal fun V3LehreBlattScene(patternId: String) {
    AtemraumTheme {
        LorePatternSheet(patternId = patternId, onDismiss = {}, onExercise = { _, _ -> }, onAway = {})
    }
}

/** Die Begriffe aus Wissen: [expanded] alle Zeilen offen, [focus] der Begriff aus dem Begriff-Blatt (einmal offen, oben). */
@Composable
internal fun V3BegriffeScene(expanded: Boolean = false, focus: String? = null, minimized: Boolean = false) {
    AtemraumTheme {
        BegriffeScreen(
            actions = V3Wissen.begriffeActions,
            back = WissenBack.WISSEN,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            focus = focus,
            expanded = expanded,
        )
    }
}

/**
 * Die Figuren des Atlas in Tafel-Größe zum Ansehen (Proportionen nach Kopfmaß, nichts verzerrt): die drei Zonen, das
 * Zwerchfell ein/aus, die Kanäle der Energetik, die *vāyus* mit jedem gewählten und die Kurve der vier Phasen.
 */
@Composable
internal fun V3KoerperFigurenScene() {
    AtemraumTheme {
        Column(
            Modifier.fillMaxWidth().background(AtemColors.Night).padding(AtemDimens.ScreenPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AtemDimens.SectionGap),
        ) {
            BodyRegion.entries.forEach { region -> ZoneFigure(region, region.name, AtemDimens.BodyFigureWidth) }
            DiaphragmPair("Zwerchfell")
            ChannelFigure("Kanäle")
            Vayu.entries.forEach { VayuFigure(it, it.name, AtemDimens.VayuFigureWidth) }
            PhaseCurve()
        }
    }
}
