package app.atemkraft.ui.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemraumTheme
import app.atemkraft.ui.wissen.KoerperActions
import app.atemkraft.ui.wissen.KoerperScreen
import app.atemkraft.ui.wissen.KoerperUiState
import app.atemkraft.ui.wissen.WissenActions
import app.atemkraft.ui.wissen.WissenBack
import app.atemkraft.ui.wissen.WissenScreen
import app.atemkraft.ui.wissen.figure.ChannelFigure
import app.atemkraft.ui.wissen.figure.DiaphragmPair
import app.atemkraft.ui.wissen.figure.ZoneFigure

/**
 * Szenen der Scheibe 6, Paket P2 (Wissen RN-7, Körper RN-8 und RN-8b, Zonen-Blatt RN-9, Energetik RN-10) für die Gates des
 * [ScreenshotHarness]: Wissen aus „Mehr“, der Körper in jeder Zone und in der Energetik, das Zonen-Blatt (Brust mit dem
 * Paar ein/aus, Bauch mit der Vorsicht), das Blatt Studienlage aus Wissen und die Figuren groß zum Ansehen
 * (`v3_koerper_figuren`). Kein Referenzbild.
 */
internal object V3Wissen {
    val chest = KoerperUiState(region = BodyRegion.CHEST_DIAPHRAGM)
    val nose = KoerperUiState(region = BodyRegion.NOSE_THROAT)
    val belly = KoerperUiState(region = BodyRegion.BELLY)
    val energetics = KoerperUiState(layer = BodyLayer.ENERGETICS)

    val wissenActions = WissenActions(
        onBack = {},
        onBody = {},
        onShape = {},
        onAnlass = {},
        onAz = {},
        onYoga = {},
        onEnergetics = {},
        onTerms = {},
        onBreathingBody = {},
    )

    val koerperActions = KoerperActions(
        onBack = {},
        onRegion = {},
        onLayer = {},
        onSheet = {},
        onExercise = { _, _ -> },
        onLore = {},
    )
}

/** Wissen aus „Mehr“; mit [evidence] das Blatt Studienlage darüber (RN-7 „Wie sicher ist das Wissen?“). */
@Composable
internal fun V3WissenScene(evidence: Boolean = false, minimized: Boolean = false) {
    AtemraumTheme {
        WissenScreen(
            actions = V3Wissen.wissenActions,
            back = WissenBack.MORE,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            evidenceOpenInitially = evidence,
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

/**
 * Die Figuren des Atlas in Tafel-Größe zum Ansehen (Proportionen nach Kopfmaß, nichts verzerrt): die drei Zonen, das
 * Zwerchfell ein/aus und die Kanäle der Energetik.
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
        }
    }
}
