package app.atemkraft.ui.ablauf

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.feature.ablauf.R
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.Position
import app.atemkraft.playback.engine.SilenceGuide
import app.atemkraft.playback.engine.UndoKind
import app.atemkraft.playback.engine.adapter.SoundLossNotice
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIconToggle
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BREATH_STAGE_RATIO
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.CenteredMarqueeTitle
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.FlowTile
import app.atemkraft.ui.components.v3.GuidanceStatusRow
import app.atemkraft.ui.components.v3.IconWordButton
import app.atemkraft.ui.components.v3.LeadActions
import app.atemkraft.ui.components.v3.LeadControls
import app.atemkraft.ui.components.v3.LeadState
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.ProgressHairline
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.TutMirGutToggle
import app.atemkraft.ui.components.v3.feelingWord
import app.atemkraft.ui.components.v3.rememberAssistiveTool
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.components.v3.rememberTouchExploration
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemNumbers
import app.atemkraft.ui.theme.v3.AtemShapes
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.TapLight
import app.atemkraft.ui.theme.v3.tabularFigures
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Was das Vollbild auslöst; jede Geste hat hier ihren Knopf (N5). [onStop] bricht im Countdown ab und führt am Ende
 * zurück; im Lauf fragt „Beenden“ erst ([onAskStop] pausiert und fragt, [onConfirmStop] beendet, [onContinueStop] „Weiter atmen“
 * setzt fort, [onCancelStop] – Zurück, Wegtippen – stellt den Zustand von vorher wieder her: lief die Übung, läuft sie weiter).
 * Wort-Schalter der Führung (G6): [onVibration], [onTone], [onVoice]; [onVoices] führt zur Seite „Stimmen“. [onUndo]: Rückweg nach
 * „In die Stille“ bzw. „Von vorne“ (Entscheidung 2026-12-02); [onMinimize] auch der Wisch nach unten; [onWhereDismiss] schließt
 * „Wo bin ich?“ vor der Zeit (ein Tipp auf die Zeile).
 */
@Immutable
class AblaufActions(
    val onMinimize: () -> Unit,
    val onTogglePause: () -> Unit,
    val onSkipCountdown: () -> Unit,
    val onContinue: () -> Unit,
    val onStop: () -> Unit,
    val onAgain: () -> Unit,
    val onMute: () -> Unit,
    val onSilenceAfter: (Boolean) -> Unit,
    val onToSilence: () -> Unit,
    val onWhere: () -> Unit,
    val onAnswer: (Feeling) -> Unit,
    val onMarked: (Boolean) -> Unit,
    val onWhereShown: (String) -> Boolean = { false },
    val onReclaimSound: () -> Unit = {},
    val onSkipAfterglow: () -> Unit = {},
    val onAdjust: () -> Unit = {},
    val onRestart: () -> Unit = {},
    val onAskStop: () -> Unit = {},
    val onConfirmStop: () -> Unit = {},
    val onCancelStop: () -> Unit = {},
    val onContinueStop: () -> Unit = onCancelStop,
    val onVibration: (Boolean) -> Unit = {},
    val onTone: (Boolean) -> Unit = {},
    val onToneKind: (SoundMode) -> Unit = {},
    val onWave: (Boolean) -> Unit = {},
    val onPreviewTone: () -> Unit = {},
    val onStopPreview: () -> Unit = {},
    val onVoice: (Boolean) -> Unit = {},
    val onVoices: () -> Unit = {},
    val onUndo: () -> Unit = {},
    val onWhereDismiss: () -> Unit = {},
    val onTickNeed: (Boolean) -> Unit = {},
    val onSheetPause: () -> Unit = {},
    val onSheetResume: () -> Unit = {},
)

/**
 * Was der Prüfstand des Debug-Builds im Kopf des Vollbilds braucht ([AblaufOverlay] `bench`): die Atemfigur der Übung ([form]) als
 * erste Wahl, ob gerade geatmet wird ([breathing]: dann pausiert das Öffnen) und den Weg, den Lauf anzuhalten ([pause]).
 */
@Immutable
class FlowBench(val form: BreathFormStyle, val breathing: Boolean, val pause: () -> Unit)

/** Testkennung der Haarlinie „Fortschritt“ beim Atmen: Sie liegt nie auf der Figur (G3, Gate `FIGUR-FREI`). */
const val FLOW_PROGRESS_TAG = "ablauf-fortschritt"

/** Testkennung der Atemfigur selbst (Gate `FIGUR-FREI`): Nichts außer ihr liegt auf ihrer Fläche, auch nichts im selben Rahmen. */
const val FLOW_FIGURE_TAG = "ablauf-figur"

/** Testkennung von „Beenden“ bzw. „Abbrechen“ (Zone E): Der Harness prüft, dass es in jedem laufenden Zustand da ist. */
const val FLOW_STOP_TAG = "ablauf-beenden"

/** Testkennung der Form beim Atmen: Ein Tipp auf sie heißt Pause/Weiter (Verhaltenstest Ruhe-Zyklus). */
const val FLOW_FORM_TAG = "ablauf-form"

/** Testkennung der Zeile des Rückwegs („Zurück zum Atmen“, „Zurück zur vorigen Stelle“). */
const val FLOW_UNDO_TAG = "ablauf-rueckweg"

/** Testkennung des Schleiers (Ruhe, dunkel): „Beenden“ liegt nie darunter (Harness `BEENDEN`). */
const val FLOW_VEIL_TAG = "ablauf-schleier"

/** Testkennung dessen, was in der Mitte immer ohne Scrollen zu sehen ist: Phasenwort, „Wartet auf dich“, „Pausiert“, Zeit der Stille. */
const val FLOW_KEY_TAG = "ablauf-kern"

/** Testkennung dessen, was bei normaler Schrift ohne Scrollen zu sehen ist: „Wo bin ich?“, „Danach in die Stille“, „Letzte Runde …“. */
const val FLOW_DETAIL_TAG = "ablauf-detail"

/**
 * Vollbild einer Sitzung (Seitentyp „Vollbild-Ablauf“, Anatomie RN-45): Grund Schwarz, Zonen A Kopf
 * (Minimieren · Name · Ton), B Mitte (Form, Phasenwort, Hinweis), C Führung (nur Anzeige) oder die
 * Hinweiszeile bei Tonverlust (RN-43), D drei Kacheln bzw. im offenen Halten „Weiter“ (RN-20), E
 * „Beenden“ – an derselben Stelle in jedem laufenden Zustand, auch in der Ruhe-Ansicht und bei „Beim
 * Atmen dunkel“ (RN-19). Darunter ist die App inert (die Schale legt das Vollbild darüber). Zurück: im
 * Countdown Abbrechen ohne Eintrag, im Lauf minimieren (Predictive Back: das Vollbild schrumpft mit dem
 * Finger), im Nachklang überspringen, am Ende zurück in den Raum. Quer (niedriges Fenster, RN-40): Form
 * mittig, Führung und Kacheln rechts untereinander. Die eine Live-Region sagt, was [announcement]
 * meldet (gedrosselt im ViewModel). [bench]: nur im Debug-Build der Eintrag des Prüfstands im Kopf (Paket 3), sonst null.
 */
@Composable
fun AblaufOverlay(
    state: AblaufUiState,
    anchor: () -> PhaseAnchor,
    announcement: Announcement?,
    actions: AblaufActions,
    modifier: Modifier = Modifier,
    bench: (@Composable (FlowBench) -> Unit)? = null,
) {
    var shrink by remember { mutableFloatStateOf(0f) }
    // A11Y-07: Verschwindet der Nachklang (fokussiert), geht der Fokus an den Kopf des Endes.
    var afterAfterglow by remember { mutableStateOf(false) }
    LaunchedEffect(state.afterglow, state.stage) {
        if (state.afterglow) {
            afterAfterglow = true
        } else if (state.stage != Stage.ENDED) {
            afterAfterglow = false
        }
    }
    when (state.stage) {
        // Nach „Von vorne“ heißt Zurück, solange die Frist läuft: zurück zur vorigen Stelle (wie die Zeile darüber) – sonst
        // beendete der Griff zur gewohnten Geste genau den Lauf, den der Rückweg noch hätte retten können.
        Stage.COUNTDOWN -> BackHandler(onBack = if (state.undo?.kind == UndoKind.RESTART) actions.onUndo else actions.onStop)

        Stage.ENDED -> BackHandler(onBack = if (state.afterglow) actions.onSkipAfterglow else actions.onStop)

        Stage.BREATH, Stage.SILENCE -> PredictiveBackHandler { progress ->
            try {
                progress.collect { shrink = it.progress }
                actions.onMinimize()
            } catch (e: CancellationException) {
                shrink = 0f
                throw e
            }
        }

        Stage.HIDDEN -> Unit
    }
    val pane = flowTitle(state)
    val reduced = rememberReduceMotion()
    // Helligkeit bei „Beim Atmen dunkel“ (Befund 6): Der Lauf meldet, ob es dunkel ist; geweckt (Tipp, Tonverlust, Ende des Atmens)
    // kommt zuerst eine gedämpfte Stufe, die volle Helligkeit erst mit der nächsten Berührung. Hier oben, damit auch das Ende nicht
    // aufblitzt, wenn der Lauf geht.
    var dark by remember { mutableStateOf(false) }
    var glow by remember { mutableStateOf(Glow.FULL) }
    LaunchedEffect(dark) {
        glow = when {
            dark -> Glow.DARK
            glow == Glow.DARK -> Glow.WAKE
            else -> glow
        }
    }
    DimWindow(glow, reduced)
    Box(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    if (glow == Glow.WAKE) glow = Glow.FULL
                }
            }
            .graphicsLayer {
                val scale = 1f - shrink * PREDICTIVE_SHRINK
                scaleX = scale // Abweichung LAYOUT-04: Predictive Back schrumpft das ganze Vollbild zur Mini-Leiste, kein Bedienelement
                scaleY = scale // Abweichung LAYOUT-04: wie scaleX
            }
            .background(AtemColors.Black)
            .windowInsetsPadding(FlowInsets)
            .semantics { paneTitle = pane },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Quer (niedriges Fenster, RN-40): Form und Kacheln nebeneinander über die ganze Breite.
            val landscape = maxWidth > maxHeight && maxHeight < AtemDimens.CompactHeightMax
            // Lauf, Nachklang und Ende blenden ineinander (UX-Prüfung 2026-12-02, Befund 3: vorher harte Schnitte zwischen weichen
            // Atemzügen); innerhalb eines Inhalts wechselt nur, was sich ändert. Der gehende Inhalt zeigt seinen letzten Stand.
            AnimatedContent(
                targetState = state,
                modifier = Modifier.fillMaxSize().widthIn(max = if (landscape) maxWidth else AtemDimens.ContentMaxWidth).align(Alignment.TopCenter),
                transitionSpec = { AtemMotion.stage(reduced) },
                contentAlignment = Alignment.TopCenter,
                contentKey = { it.screen },
                label = "flowScreen",
            ) { shown ->
                Column(Modifier.fillMaxSize()) {
                    when (shown.screen) {
                        FlowScreen.END -> EndContent(shown, actions, focusFirst = afterAfterglow)
                        FlowScreen.NONE -> Unit
                        FlowScreen.RUNNING -> RunningContent(shown, anchor, actions, landscape, bench, onDark = { dark = it })
                    }
                }
            }
        }
        if (announcement != null) {
            val text = announcementText(announcement, state)
            Box(
                Modifier
                    .size(AtemDimens.BorderThin)
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                        contentDescription = text
                    },
            )
        }
    }
}

/**
 * Was das Vollbild zeigt: Ein Wechsel blendet über ([AtemMotion.stage]). Der Nachklang gehört zum Lauf (AT-07): Die Figur bleibt
 * dieselbe, an derselben Stelle, und wird nicht doppelt gezeichnet ([RunningContent]); vorher blendete eine eigene, tiefer stehende
 * Figur über die des Laufs.
 */
private enum class FlowScreen { RUNNING, END, NONE }

private val AblaufUiState.screen: FlowScreen
    get() = when {
        stage == Stage.ENDED && !afterglow -> FlowScreen.END
        stage == Stage.HIDDEN -> FlowScreen.NONE
        else -> FlowScreen.RUNNING
    }

/** Ränder des Vollbilds: mit den Systemleisten, auch wenn die Ruhe sie verbirgt (sonst spränge alles beim Aus- und Einblenden). */
@OptIn(ExperimentalLayoutApi::class)
internal val FlowInsets: WindowInsets
    @Composable get() = WindowInsets.systemBarsIgnoringVisibility.union(WindowInsets.displayCutout).union(WindowInsets.ime)

/** So weit schrumpft das Vollbild, wenn Zurück ganz gezogen ist (Predictive Back, Ziel Mini-Leiste). */
private const val PREDICTIVE_SHRINK = 0.1f

/** Quer: Anteil der rechten Spalte (Führung, Kacheln, Beenden) an der Breite. */
private const val SIDE_WEIGHT = 0.42f

/**
 * Countdown, Atmen, Pause, offenes Halten und Stille: dieselben Zonen A bis E (RN-45).
 *
 * Tippen beim Atmen (Entscheidung 2026-12-02, „gemischt“): Beim Hinschauen zeigt und verbirgt ein Tipp auf freie Fläche die
 * Bedienschicht – symmetrisch wie 2.11; Pause und Weiter gehen über den Knopf und einen Tipp auf die Form (sinne §5, §10
 * Nr. 3). Nur bei „Beim Atmen dunkel“ heißt ein Tipp auf freie Fläche Pause/Weiter (R2: es gibt dort nichts auszublenden).
 * Nach 5 s ohne Berührung kommt die Ruhe-Ansicht (`session_auto_calm`, in der Stille `med_auto_calm`), bei „Beim Atmen
 * dunkel“ stattdessen der schwarze Schleier mit gedimmtem Fenster. Verborgen ist die Schicht nie mit einem Werkzeug der
 * Bedienhilfe (Screenreader, Schaltersteuerung …, `rememberAssistiveTool`), nie in Pause, Countdown oder offenem Halten; dann sind
 * auch Status- und Navigationsleiste aus (wie 2.11). Die Gesten sind nur aus, solange ein Screenreader den Bildschirm abtastet
 * (`rememberTouchExploration`) – ein Passwortmanager mit Zugriff auf die Bedienungshilfen nimmt nichts mehr (Befund 4). Ein Tipp
 * auf den Schleier weckt nur (auch auf „Beenden“), lang drücken fragt „Wo bin ich?“; ein Tonverlust weckt einmal. Der Schleier
 * blendet ein und aus.
 *
 * Nachklang (RN-21 #1, AT-07): Nach dem natürlichen Ende bleibt die Figur, wo sie im Lauf stand, mit dem Füllstand, den sie zuletzt
 * hatte; der Anker des Endes lässt sie von dort nach leer sinken (`AblaufViewModel`), ihr Licht sinkt über den Nachklang. Kopf,
 * Führung, Kacheln und „Beenden“ blenden aus, behalten aber ihren Platz (sonst rückte die Figur), und jeder Tipp überspringt. Bei
 * „Bewegung reduzieren“ steht die Figur 5 s.
 */
@Composable
private fun ColumnScope.RunningContent(
    state: AblaufUiState,
    anchor: () -> PhaseAnchor,
    actions: AblaufActions,
    landscape: Boolean,
    bench: (@Composable (FlowBench) -> Unit)?,
    onDark: (Boolean) -> Unit,
) {
    val assistive = rememberAssistiveTool()
    val exploring = rememberTouchExploration()
    val reduced = rememberReduceMotion()
    val afterglow = state.stage == Stage.ENDED && state.afterglow
    // Im Nachklang zeigen Kopf, Führung, Kacheln und „Beenden“ ihren letzten Stand des Laufs, während sie ausblenden: Ihre Höhen
    // bleiben, die Figur rückt nicht. Ganz ausgeblendet (Deckkraft 0) liest TalkBack sie nicht mehr; Tipps nimmt die Fläche darüber.
    val kept = remember { KeptState(state) }
    if (!afterglow) kept.state = state
    val chrome = kept.state
    val skip by rememberUpdatedState(actions.onSkipAfterglow)
    LaunchedEffect(afterglow, reduced) {
        if (afterglow && reduced) {
            delay(AtemMotion.AfterglowStill.toLong())
            skip()
        }
    }
    // Jede Berührung schiebt die automatische Ruhe auf (sinne §7); verborgen wird nur durch Warten oder einen Tipp.
    var touches by remember { mutableIntStateOf(0) }
    // Übersteht das Neuerstellen der Activity (Schrift, Nachtmodus; Drehen ist beim Atmen gesperrt): Nichts weckt dann auf.
    var hiddenWish by rememberSaveable { mutableStateOf(false) }
    val running = (state.stage == Stage.BREATH || state.stage == Stage.SILENCE) && !state.paused && !state.waiting
    val hideable = running && !assistive
    val darkMode = state.stage == Stage.BREATH && state.dark && !assistive
    // Steht der Satz „keine Stimme“ mit dem Weg zu „Stimmen“ oder die Zeile des Rückwegs, ruht die Schicht nicht von selbst: Man
    // liest sie gerade, und der Rückweg gilt nur kurz.
    val autoHide = hideable && (state.autoCalm || darkMode) && !state.voiceHint && state.undo == null
    LaunchedEffect(hideable) { if (!hideable) hiddenWish = false }
    LaunchedEffect(touches, autoHide, hiddenWish, state.stage) {
        if (autoHide && !hiddenWish) {
            delay(AtemMotion.FlowIdle.toLong())
            hiddenWish = true
        }
    }
    val wakeUp: () -> Unit = {
        hiddenWish = false
        touches++
    }
    // Ein Tonverlust und „Wo bin ich?“ wecken einmal (RN-43: der Bildschirm geht dafür an).
    LaunchedEffect(state.soundLoss) { if (state.soundLoss != null) wakeUp() }
    // Dunkel mit Stimme antwortet die Stimme, der Schirm bleibt schwarz (R2: Augen zu); kann sie gerade nicht sprechen
    // (Kopfhörer ab, Fokus weg), weckt die Zeile doch ([MiddleGestures.onWhereUnspoken]).
    val veiled = hiddenWish && hideable
    val dark = veiled && darkMode
    // Jede Frage weckt einmal – nicht noch einmal, wenn die Activity neu entsteht (die Zahl der beantworteten Fragen bleibt).
    // Nach einem Prozesstod (E-9) zählt das neue ViewModel wieder ab 0: Dann gilt die gemerkte Zahl nicht mehr.
    var whereSeen by rememberSaveable { mutableLongStateOf(0L) }
    LaunchedEffect(state.whereSeq) {
        if (state.whereSeq < whereSeen) whereSeen = state.whereSeq
        if (state.whereSeq > whereSeen) {
            whereSeen = state.whereSeq
            if (!(dark && state.guidance.voice)) wakeUp()
        }
    }
    val calm = veiled && !dark
    // Tipp auf freie Fläche (nicht auf Knopf oder Form): im Countdown beginnen, im offenen Halten weiter, dunkel
    // Pause/Weiter, sonst die Schicht verbergen (zeigen tut der Schleier).
    val onFreeTap: () -> Unit = {
        when {
            afterglow -> actions.onSkipAfterglow()
            state.stage == Stage.COUNTDOWN -> actions.onSkipCountdown()
            state.waiting -> actions.onContinue()
            darkMode -> actions.onTogglePause()
            hideable -> hiddenWish = true
        }
    }
    val freeTap by rememberUpdatedState(onFreeTap)
    HideSystemBars(veiled)
    // A11Y-07: Nach „Weiter“ im offenen Halten verschwindet der Knopf; der Fokus geht an „Pause“.
    val pauseFocus = remember { FocusRequester() }
    var refocus by remember { mutableStateOf(false) }
    val onContinue: () -> Unit = {
        refocus = true
        actions.onContinue()
    }
    LaunchedEffect(state.waiting) {
        if (!state.waiting && refocus) {
            refocus = false
            requestFocusSafely(pauseFocus)
        }
    }
    // A11Y-07: Verschwindet die Zeile des Rückwegs (getippt oder die Frist ist um) oder „Wo bin ich?“ (getippt oder die Zeit ist
    // um), stünde der Fokus einer Bedienhilfe im Leeren; er geht an „Pause“ bzw. „Weiter“. Ohne Bedienhilfe nicht (dort zeigte
    // der Fokus nur eine Fläche auf dem Knopf).
    FocusWhenGone(state.undo != null, assistive, pauseFocus)
    FocusWhenGone(state.where != null, assistive, pauseFocus)
    val reportDark by rememberUpdatedState(onDark)
    SideEffect { reportDark(dark) }
    DisposableEffect(Unit) { onDispose { reportDark(false) } }
    // Unter dem schwarzen Schleier sieht niemand die Figur: Sie steht (keine Bild-Uhr, kein Akku), nur der Glutsaum atmet mit; ist
    // der Schleier ganz da, wird sie gar nicht gezeichnet (Akku, Wärme). Beim Wecken setzt der Anker des Kerns ohne Sprung fort.
    val figureAnchor: () -> PhaseAnchor = if (dark) {
        { anchor().copy(running = false) }
    } else {
        anchor
    }
    val veilShown = remember { MutableTransitionState(false) }
    veilShown.targetState = veiled
    val covered = dark && veilShown.isIdle && veilShown.currentState
    // Sekunden, Fortschritt und die Uhr der Stille brauchen jede Sekunde einen Stand vom Kern; sonst schläft er bis zum nächsten
    // Ereignis (UX-Prüfung 2026-12-02 „Akku“). Unter der Ruhe-Ansicht ruhen die Sekunden mit Zone C, unter dem Dunkel alles.
    val secondsShown = when (state.stage) {
        Stage.SILENCE -> true
        Stage.BREATH -> (state.phaseSecondsLeft != null && !veiled) || (state.breathProgress != null && !dark)
        else -> false
    }
    TickNeed(secondsShown, actions.onTickNeed)
    val hidden by animateFloatAsState(if (veiled || afterglow) 0f else 1f, tween(AtemMotion.CalmFade), label = "calm")
    // „Führen mit“ als Blatt hinter ∿ „Führen“ im Kopf (Eigentümer 2026-12-05: „der Weg von Welle zu Einstellungen erschließt sich
    // mir nicht“); vorher klappten Wort-Schalter in Zone C auf und schoben die Figur um 19 dp nach oben.
    var leadOpen by rememberSaveable { mutableStateOf(false) }
    val openLead: () -> Unit = { leadOpen = true }
    Box(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .pointerInput(Unit) {
                // Jede Berührung setzt die 5 s neu (sinne §7), ohne sie zu verbrauchen.
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    touches++
                }
            }
            // Freie Fläche außerhalb der Mitte (Kopf, zwischen den Kacheln): Knöpfe und die Mitte nehmen ihren Tipp selbst.
            .then(if (exploring) Modifier else Modifier.pointerInput(Unit) { detectTapGestures(onTap = { freeTap() }) }),
    ) {
        if (landscape) {
            Column(Modifier.fillMaxSize()) {
                FlowHeader(chrome, actions, openLead, Modifier.alpha(hidden), bench)
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Middle(state, figureAnchor, actions, MiddleGestures(!exploring, onFreeTap, darkMode, onWhereUnspoken = wakeUp), landscape = true, covered = covered, modifier = Modifier.weight(1f - SIDE_WEIGHT).fillMaxHeight(), frame = chrome)
                    Column(
                        Modifier.weight(SIDE_WEIGHT).fillMaxHeight().alpha(hidden).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                    ) {
                        GuidanceZone(chrome, actions)
                        Tiles(chrome, actions, TileOptions(vertical = true, veiled = veiled, assistance = exploring, pauseFocus = pauseFocus, onContinue = onContinue, darkMode = darkMode))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                FlowHeader(chrome, actions, openLead, Modifier.alpha(hidden), bench)
                Middle(state, figureAnchor, actions, MiddleGestures(!exploring, onFreeTap, darkMode, onWhereUnspoken = wakeUp), landscape = false, covered = covered, modifier = Modifier.weight(1f).fillMaxWidth(), frame = chrome)
                Column(Modifier.alpha(hidden)) {
                    GuidanceZone(chrome, actions)
                    Tiles(chrome, actions, TileOptions(vertical = false, veiled = veiled, assistance = exploring, pauseFocus = pauseFocus, onContinue = onContinue, darkMode = darkMode))
                }
            }
        }
        // Der Schleier blendet ein und aus; beim Ausblenden behält er sein Bild (dunkel bleibt dunkel, bis er weg ist). Dunkel sinkt er
        // gemeinsam mit der Helligkeit des Fensters (DarkFadeIn) und hebt sich beim Wecken ebenso (DarkFadeOut), Befund 6.
        var veilDark by remember { mutableStateOf(dark) }
        SideEffect { if (veiled) veilDark = dark }
        androidx.compose.animation.AnimatedVisibility(
            visibleState = veilShown,
            modifier = Modifier.matchParentSize(),
            // Dunkel ist Licht, keine Bewegung: Bei „Bewegung reduzieren“ behält der Schleier seine Dauer (nur ohne Kurve), sonst
            // blitzte das Wecken im dunklen Zimmer auf (AtemMotion.light).
            enter = fadeIn(if (darkMode) AtemMotion.light(reduced, AtemMotion.DarkFadeIn, AtemMotion.EaseEnter) else AtemMotion.enter(reduced, AtemMotion.CalmFade)),
            exit = if (veilDark) fadeOut(AtemMotion.light(reduced, AtemMotion.DarkFadeOut, AtemMotion.EaseExit)) else AtemMotion.stageOut(reduced),
        ) {
            Veil(state, if (veiled) dark else veilDark, anchor, onWake = wakeUp, onWhere = actions.onWhere)
        }
        // Nachklang: Ein Tipp irgendwo überspringt – auch auf Kopf und Kacheln, die gerade ausblenden. Das Licht steht in Knopfgröße
        // unter dem Finger (TapLight.Spot), nicht als Scheibe über die ganze Mitte.
        if (afterglow) {
            val spoken = stringResource(R.string.ablauf_afterglow_skip)
            Box(Modifier.matchParentSize().clickable(interactionSource = null, indication = TapLight.Spot, role = Role.Button, onClick = actions.onSkipAfterglow).semantics { contentDescription = spoken })
        }
    }
    // Zone E: Beenden bzw. Abbrechen, immer an derselben Stelle – auch in Ruhe und dunkel.
    Row(Modifier.fillMaxWidth().padding(bottom = AtemSpace.Inner), verticalAlignment = Alignment.CenterVertically) {
        if (landscape) Spacer(Modifier.weight(1f - SIDE_WEIGHT))
        val stopShown by animateFloatAsState(if (afterglow) 0f else 1f, tween(AtemMotion.CalmFade), label = "stopShown")
        Box(Modifier.weight(if (landscape) SIDE_WEIGHT else 1f).heightIn(min = AtemDimens.MinTouchTarget).alpha(stopShown), contentAlignment = Alignment.Center) {
            // In Ruhe und dunkel weckt der erste Tipp nur – auch auf „Beenden“ (G4). Im Nachklang überspringt er wie überall.
            StopLink(chrome, actions, asleep = veiled, onWake = wakeUp, onSkip = actions.onSkipAfterglow.takeIf { afterglow })
        }
    }
    // „Wirklich beenden?“ (G4): Nach „Weiter atmen“ geht der Fokus an „Pause“ zurück (A11Y-07).
    var asked by remember { mutableStateOf(false) }
    LaunchedEffect(state.askStop) {
        if (state.askStop) {
            asked = true
        } else if (asked) {
            asked = false
            requestFocusSafely(pauseFocus)
        }
    }
    if (state.askStop) StopQuestion(state, onContinue = actions.onContinueStop, onDismiss = actions.onCancelStop, onStop = actions.onConfirmStop)
    if (leadOpen) {
        // Das Blatt ändert Einstellungen der Sitzung: Sie pausiert, solange es offen ist (Eigentümer 2026-12-05: „Einstellungen öffnen
        // pausiert Session nicht“); beginnt das Atmen erst nach dem Countdown, pausiert sie dann. Schließen lässt sie pausiert.
        val breathing = state.stage == Stage.BREATH && !state.paused && !state.waiting
        val pause by rememberUpdatedState(actions.onSheetPause)
        LaunchedEffect(breathing) { if (breathing) pause() }
        LeadSheet(state, actions, onDismiss = {
            actions.onStopPreview()
            leadOpen = false
        })
    }
}

/**
 * Blatt „Führen mit“ (G6; Eigentümer 2026-12-05: „Der dauerhafte Ton ist nicht hinter Welle verborgen, sondern die Einstellung, was
 * als Ton abgespielt wird, ist ganz tief versteckt“): dieselben Zeilen wie die Einstellungen ([LeadControls], ein Zustand) – je Sinn
 * Schalter und Art, ▷ „Ton anhören“ (nur in der Pause), „Stimmen ›“ –, darunter „Bleibt so, bis du es änderst.“ und unten fest die
 * Hauptaktion „Weiter atmen“ (setzt fort). Die Sitzung pausiert, solange das Blatt offen ist; ✕, Zurück und Wegtippen lassen sie
 * pausiert. „Stimmen ›“ schließt erst, dann geht die Sitzung zur Leiste (wie „Stimme laden“).
 */
@Composable
private fun LeadSheet(state: AblaufUiState, actions: AblaufActions, onDismiss: () -> Unit) {
    val g = state.guidance
    AtemSheet(
        title = stringResource(R.string.ablauf_lead_title),
        onDismiss = onDismiss,
        footer = {
            PrimaryButton(stringResource(R.string.ablauf_lead_continue), onClick = { closeThen(actions.onSheetResume) }, full = true)
        },
    ) {
        LeadControls(
            state = LeadState(
                vibration = g.haptics,
                wave = g.waveWanted,
                tone = g.tone,
                toneKind = g.toneMode.takeIf { it != SoundMode.OFF },
                voice = g.voice,
                canVibrate = g.canVibrate,
                waveSupported = g.waveSupported,
                // Vorhören nur in der Pause: Dann hält der Kern weder Ton noch Fokus.
                canPreview = state.paused,
                previewing = state.previewing,
                voiceName = g.voiceName,
                speechAvailable = g.speechAvailable,
            ),
            actions = LeadActions(
                onVibration = actions.onVibration,
                onWave = actions.onWave,
                onTone = actions.onTone,
                onToneKind = actions.onToneKind,
                onPreviewTone = actions.onPreviewTone,
                onVoice = actions.onVoice,
                onVoices = { closeThen(actions.onVoices) },
            ),
        )
        Text(
            stringResource(R.string.ablauf_sense_keeps),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.padding(top = AtemSpace.Row),
        )
    }
}

/**
 * Zone E: „Abbrechen“ im Countdown, „Beenden“ beim Atmen und in der Stille – ein Link an derselben Stelle (wechselt nur
 * Text und Name, der Fokus bleibt, A11Y-07). Bis 2026-12-05 stand „Beenden · nur hier“ in der Stille als Kachel; seit dem
 * Entscheid des Eigentümers („Beenden einheitlich“) ist es überall derselbe Link, sichtbar und tippbar auch unter dem Schleier
 * (Entscheidung 2026-12-01 „Beenden immer erreichbar“).
 *
 * „Abbrechen“ im Countdown bricht gleich ab (noch nichts begonnen, kein Eintrag). „Beenden“ im Lauf pausiert und fragt
 * (Entscheidung 2026-12-02); in Ruhe und dunkel ([asleep]) weckt der erste Tipp nur ([onWake]).
 */
@Composable
private fun StopLink(state: AblaufUiState, actions: AblaufActions, asleep: Boolean, onWake: () -> Unit, onSkip: (() -> Unit)? = null) {
    val (label, spoken) = when (state.stage) {
        // Nach „Von vorne“ beendet „Abbrechen“ auch den Lauf davor; der kommt wie sonst ins Logbuch („kein Eintrag“ stimmte nicht).
        Stage.COUNTDOWN -> R.string.ablauf_cancel to if (state.undo?.kind == UndoKind.RESTART) R.string.ablauf_cancel_restart_spoken else R.string.ablauf_cancel_spoken

        Stage.BREATH -> R.string.ablauf_stop to R.string.ablauf_stop_spoken

        Stage.SILENCE -> R.string.ablauf_stop to R.string.ablauf_stop_silence_spoken

        else -> return
    }
    val onClick = when {
        onSkip != null -> onSkip
        state.stage == Stage.COUNTDOWN -> actions.onStop
        asleep -> onWake
        else -> actions.onAskStop
    }
    val name = stringResource(spoken)
    TextLink(stringResource(label), onClick = onClick, modifier = Modifier.testTag(FLOW_STOP_TAG).semantics { contentDescription = name })
}

/**
 * Geht eine Zeile weg ([shown] wird falsch), während eine Bedienhilfe läuft ([active]), setzt es den Fokus ein Bild später auf
 * [target] (A11Y-07) – dann steht das Ziel des neuen Zustands schon.
 */
@Composable
private fun FocusWhenGone(shown: Boolean, active: Boolean, target: FocusRequester) {
    val assisted by rememberUpdatedState(active)
    var was by remember { mutableStateOf(shown) }
    LaunchedEffect(shown) {
        val gone = was && !shown
        was = shown
        if (gone && assisted) {
            withFrameNanos { }
            requestFocusSafely(target)
        }
    }
}

/** Fokus setzen, wenn das Ziel schon steht (sonst wirft `requestFocus`); ohne Ziel bleibt er, wo er ist. */
private fun requestFocusSafely(requester: FocusRequester) {
    try {
        requester.requestFocus()
    } catch (_: IllegalStateException) {
        // Ziel noch nicht zusammengesetzt (etwa quer zwischen zwei Bildern): nichts zu tun.
    }
}

/** Was der Lauf im Nachklang zuletzt zeigte (Kopf, Führung, Kacheln, „Beenden“), gelesen in derselben Komposition. */
private class KeptState(var state: AblaufUiState)

/** Gesten der Mitte: [enabled] ohne Bedienhilfe; [onFreeTap] ist der Tipp auf freie Fläche (RunningContent); [darkMode] „Beim Atmen dunkel“. */
private class MiddleGestures(val enabled: Boolean, val onFreeTap: () -> Unit, val darkMode: Boolean, val onWhereUnspoken: () -> Unit = {})

/**
 * Zone B (Mitte): Form, Phasenwort, Hinweis. Gesten (ohne Bedienhilfe; jede hat ihren Knopf): Tippen auf die Form =
 * Pause/Weiter (im Countdown sofort beginnen, im offenen Halten weiter), Tippen auf freie Fläche = Schicht verbergen (bei
 * „Beim Atmen dunkel“ Pause/Weiter; [MiddleGestures.onFreeTap]), lang drücken = „Wo bin ich?“, beim Atmen und in der Stille
 * nach unten wischen (≥ 96 dp) = verkleinern wie der Pfeil im Kopf (Entscheidung 2026-12-02; vorher „In die Stille“, das nun
 * nur Kachel und eigene Aktion ist). Dieselben Wege stehen als eigene Aktionen für TalkBack an den Worten der Mitte (ein
 * Fokus-Stopp).
 *
 * Die Form schrumpft mit dem Platz ([FormAndWords]): Phasenwort, „Wartet auf dich“, „Pausiert“ und die
 * Zeit der Stille stehen immer ohne Scrollen im Bild – beim Atmen kann man nicht scrollen, ohne zu
 * pausieren oder zu wischen. Beim Atmen („Ein Atemzug, ein Bild“, G7) haben die Worte eine feste Höhe (Phasenwort und zwei
 * Zeilen Hinweis): Die Form behält ihre Größe über alle Phasen; „Wo bin ich?“ legt sich über die Worte, statt sie zu schieben.
 *
 * Wechselt der Zustand (Countdown → Atmen → Pause → Stille), blenden nur die Worte über ([AtemMotion.stage]); die Figur steht
 * durchgehend und wird nie doppelt gezeichnet (Befund 3). „Wo bin ich?“ blendet ein und aus, die Worte darunter treten weich zurück.
 * Fortschritt (Atmen `show_session_progress`, Stille `med_show_progress`) steht als Haarlinie unter der Bühne, nie auf der Figur
 * (G3; in der Stille vorher ein Ring um die liegende Form, Befund 12).
 */
@Composable
private fun Middle(
    state: AblaufUiState,
    anchor: () -> PhaseAnchor,
    actions: AblaufActions,
    gestures: MiddleGestures,
    landscape: Boolean,
    modifier: Modifier = Modifier,
    covered: Boolean = false,
    frame: AblaufUiState = state,
) {
    val swipe = with(LocalDensity.current) { AtemDimens.SwipeDown.toPx() }
    val customActions = flowCustomActions(state, actions)
    val scroll = rememberScrollState()
    val swipeAllowed = state.stage == Stage.BREATH || state.stage == Stage.SILENCE
    val freeTap by rememberUpdatedState(gestures.onFreeTap)
    val figureTap: () -> Unit = {
        when {
            state.afterglow -> actions.onSkipAfterglow()
            state.stage == Stage.COUNTDOWN -> actions.onSkipCountdown()
            state.waiting -> actions.onContinue()
            else -> actions.onTogglePause()
        }
    }
    val longPress: (Offset) -> Unit = { if (state.stage == Stage.BREATH || state.stage == Stage.SILENCE) actions.onWhere() }
    val reduced = rememberReduceMotion()
    BoxWithConstraints(modifier) {
        val viewport = maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .then(
                    if (gestures.enabled) {
                        Modifier
                            .pointerInput(state.stage, state.waiting) {
                                detectTapGestures(onTap = { freeTap() }, onLongPress = longPress)
                            }
                            .pointerInput(swipeAllowed) {
                                if (!swipeAllowed) return@pointerInput
                                // Vor der Scroll-Fläche lesen (Initial): Steht sie oben, gehört ein Ziehen nach unten der
                                // Geste; sie verbraucht es dann (kein Tipp, kein Überscrollen). Sonst scrollt sie.
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    if (scroll.value > 0) return@awaitEachGesture
                                    var pulled = Offset.Zero
                                    while (true) {
                                        val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                                        pulled += change.positionChange()
                                        if (pulled.y > viewConfiguration.touchSlop && pulled.y > abs(pulled.x)) change.consume()
                                        if (!change.pressed) break
                                    }
                                    if (pulled.y >= swipe && pulled.y > abs(pulled.x)) actions.onMinimize()
                                }
                            }
                    } else {
                        Modifier
                    },
                )
                .verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Im Nachklang sinkt das Licht der Figur über seine ganze Dauer (AT-07: „sinkt nur noch das Licht und erlischt“).
            val afterglowLight by animateFloatAsState(
                if (state.afterglow) AtemAlpha.FormPaused else 1f,
                if (state.afterglow) tween(AtemMotion.Afterglow, easing = LinearOutSlowInEasing) else snap(),
                label = "afterglowLight",
            )
            // Countdown und Pause dämpfen die Figur; Pause und Weiter, Countdown → Atmen blenden über, statt in einem Bild zu springen
            // (Zielgerade 3.0, A9, A10, W9). Licht statt Bewegung: auch bei „Bewegung reduzieren“ in voller Dauer ([AtemMotion.light]).
            val stageLight by animateFloatAsState(
                when {
                    state.stage == Stage.COUNTDOWN -> AtemAlpha.FormCountdown
                    state.paused -> AtemAlpha.FormPaused
                    else -> 1f
                },
                AtemMotion.light(reduced, AtemMotion.FormFade, AtemMotion.EaseEven),
                label = "formLight",
            )
            val formAlpha = stageLight * afterglowLight
            // Feste Höhe der Worte beim Atmen (G7): Phasenwort und zwei Zeilen Hinweis in der Schrift des Geräts – bei Schrift 2,0
            // wird so die Form kleiner, das Wort nie. Countdown, Pause und Stille messen ihre Worte wie bisher; der Nachklang hält
            // die Höhe des Atmens ([frame]: der letzte Stand des Laufs), damit die Figur gleich groß an derselben Stelle bleibt.
            val breathReserve = breathWordsReserve(landscape, hairline = frame.showProgress && frame.breathProgress != null)
            val reserve = breathReserve.takeIf { (state.stage == Stage.BREATH && !state.paused) || state.afterglow }
            FormAndWords(
                viewport = viewport,
                reserve = reserve,
                place = breathReserve,
                form = {
                    // Tipp auf die Form = Pause/Weiter (sinne §5): Die Form nimmt ihren Tipp selbst, die freie Fläche bekommt ihn nicht.
                    val formTap = if (gestures.enabled) {
                        Modifier.pointerInput(state.stage, state.waiting) { detectTapGestures(onTap = { figureTap() }, onLongPress = longPress) }
                    } else {
                        Modifier
                    }
                    Box(Modifier.widthIn(max = AtemDimens.FormStageMaxWidth).alpha(formAlpha).testTag(FLOW_FORM_TAG).then(formTap), contentAlignment = Alignment.Center) {
                        // Unter dem deckenden Schleier nicht zeichnen; die Form behält ihren Platz, beim Wecken steht sie ohne Sprung da.
                        BreathForm(state.formStyle, anchor(), Modifier.testTag(FLOW_FIGURE_TAG).drawWithContent { if (!covered) drawContent() }, rhythm = state.rhythm)
                    }
                },
                words = {
                    // „Wo bin ich?“ liegt über den Worten (die Form behält ihre Größe); die Worte darunter treten so lange zurück.
                    val where = state.where
                    var lastWhere by remember { mutableStateOf(where to state.whereSinceMs) }
                    SideEffect { if (where != null) lastWhere = where to state.whereSinceMs }
                    val wordsAlpha by animateFloatAsState(if (where != null) 0f else 1f, AtemMotion.fade(reduced, AtemMotion.StageFade), label = "whereWords")
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        AnimatedContent(
                            targetState = state,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(wordsAlpha)
                                .semantics(mergeDescendants = true) { this.customActions = customActions },
                            transitionSpec = { AtemMotion.stage(reduced) },
                            contentAlignment = Alignment.TopCenter,
                            contentKey = { it.words },
                            label = "flowWords",
                        ) { shown ->
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                FlowProgress(shown)
                                when (shown.words) {
                                    FlowWords.AFTERGLOW -> AfterglowMiddle()
                                    FlowWords.COUNTDOWN -> CountdownMiddle(shown, actions)
                                    FlowWords.SILENCE, FlowWords.SILENCE_PAUSED -> SilenceMiddle(shown, actions)
                                    FlowWords.PAUSED -> PausedMiddle(shown, actions)
                                    FlowWords.BREATH -> BreathMiddle(shown, landscape)
                                }
                            }
                        }
                        androidx.compose.animation.AnimatedVisibility(visible = where != null, enter = AtemMotion.stageIn(reduced), exit = AtemMotion.stageOut(reduced)) {
                            val (position, since) = if (where != null) where to state.whereSinceMs else lastWhere
                            position?.let {
                                WhereLine(it, since.takeIf { state.ownStillness }, onDismiss = actions.onWhereDismiss) { text ->
                                    if (!actions.onWhereShown(text)) gestures.onWhereUnspoken()
                                }
                            }
                        }
                    }
                },
            )
        }
    }
}

/** Welche Worte die Mitte zeigt: Ein Wechsel blendet über, die Figur darüber bleibt stehen. */
private enum class FlowWords { COUNTDOWN, BREATH, PAUSED, SILENCE, SILENCE_PAUSED, AFTERGLOW }

private val AblaufUiState.words: FlowWords
    get() = when {
        afterglow -> FlowWords.AFTERGLOW
        stage == Stage.COUNTDOWN -> FlowWords.COUNTDOWN
        stage == Stage.SILENCE && paused -> FlowWords.SILENCE_PAUSED
        stage == Stage.SILENCE -> FlowWords.SILENCE
        paused -> FlowWords.PAUSED
        else -> FlowWords.BREATH
    }

/**
 * Fortschritt als Haarlinie am unteren Rand der Bühne, außerhalb der Figur (G3, Gate `FIGUR-FREI`): beim Atmen über die ganze Übung
 * (`show_session_progress`, ab Werk aus), in der Stille mit Ende über die Stille (`med_show_progress`, ab Werk an; bei ∞ keine).
 * Sie gehört zu den Worten, damit die Form ihre Höhe nicht teilen muss. In der Stille lag vorher ein Ring um die liegende Form,
 * den die gestrichelte Linie „ganz voll“ schnitt – das unruhigste Bild dort, wo nichts zu tun ist (Befund 12).
 */
@Composable
private fun FlowProgress(state: AblaufUiState) {
    val progress = when (state.stage) {
        Stage.BREATH -> state.breathProgress.takeIf { state.showProgress }
        Stage.SILENCE -> state.silenceProgress.takeIf { state.showSilenceProgress }
        else -> null
    } ?: return
    ProgressHairline(progress, Modifier.widthIn(max = AtemDimens.FormStageMaxWidth).padding(bottom = AtemSpace.Inner).testTag(FLOW_PROGRESS_TAG))
}

/**
 * Form über den Worten der Mitte: Die Worte bekommen ihre volle Höhe, die Form den Rest von
 * [viewport] (Seitenverhältnis der Bühne). Ist weniger als [AtemDimens.FormStageMinHeight] übrig
 * (große Schrift), entfällt die Form – wie in der Mini-Leiste ab Schrift 1,5; das Phasenwort trägt
 * dann allein. Erst wenn auch die Worte allein nicht passen (Pause mit Schalter), scrollt die Mitte.
 *
 * Bleibt Platz, steht der Block etwas über der Mitte ([MIDDLE_BIAS], gemessen mit [place], der Höhe der Worte beim Atmen).
 *
 * Mit [reserve] (Pixel, beim Atmen) zählen die Worte mindestens so hoch: Die Form bleibt gleich groß, ob ein Hinweis steht oder
 * nicht, ob gehalten oder geatmet wird (feste Höhen wie 2.11, RN-45 „nichts springt“; vorher schrumpfte sie mit jedem Wort).
 */
@Composable
internal fun FormAndWords(viewport: Dp, reserve: Int?, place: Int, form: @Composable () -> Unit, words: @Composable () -> Unit) {
    val gap = AtemSpace.Group
    val minForm = AtemDimens.FormStageMinHeight
    Layout(content = {
        Box(contentAlignment = Alignment.Center) { form() }
        Box { words() }
    }) { measurables, constraints ->
        val width = constraints.maxWidth
        val gapPx = gap.roundToPx()
        val wordsPlaced = measurables[1].measure(Constraints(maxWidth = width))
        val wordsHeight = maxOf(wordsPlaced.height, reserve ?: 0)
        val room = viewport.roundToPx() - wordsHeight - 2 * gapPx
        val withForm = room >= minForm.roundToPx()
        val formPlaced = measurables[0].measure(
            if (withForm) Constraints(maxWidth = minOf(width, (room * BREATH_STAGE_RATIO).toInt())) else Constraints.fixed(0, 0),
        )
        val top = if (withForm) gapPx else 0
        val needed = top + formPlaced.height + wordsHeight + gapPx
        // Bewusst platziert (Entscheid 2026-12-05): Bleibt Platz, steht der Block etwas über der Mitte statt oben mit leerer
        // Hälfte darunter. Gemessen mit der Höhe der Worte beim Atmen ([place]), damit die Figur zwischen Countdown, Atmen und Pause
        // nicht springt.
        val placed = top + formPlaced.height + maxOf(wordsHeight, place) + gapPx
        val shift = ((viewport.roundToPx() - placed).coerceAtLeast(0) * MIDDLE_BIAS).toInt()
        val height = maxOf(needed + shift, viewport.roundToPx().takeIf { shift > 0 } ?: 0)
        layout(width, height) {
            formPlaced.placeRelative((width - formPlaced.width) / 2, top + shift)
            wordsPlaced.placeRelative(0, top + shift + formPlaced.height)
        }
    }
}

/**
 * Feste Höhe der Worte beim Atmen (G7, Pixel): oberer Rand, Phasenwort (quer kleiner, RN-40) und zwei Zeilen Hinweis in der Schrift
 * des Geräts – gemessen an der Schrift, nicht am Inhalt, damit die Form über alle Phasen gleich groß bleibt. Mit [hairline] (Fortschritt
 * an) zählen Linie und Abstand darüber mit; sonst wären die Worte mit zweizeiligem Hinweis höher als die Reserve, und die Form
 * spränge beim Wechsel.
 */
@Composable
private fun breathWordsReserve(landscape: Boolean, hairline: Boolean): Int {
    val measurer = rememberTextMeasurer()
    val typography = MaterialTheme.typography
    val density = LocalDensity.current
    val word = phaseWord(PhaseType.INHALE)
    return remember(measurer, typography, density, landscape, word, hairline) {
        val wordHeight = measurer.measure(word, if (landscape) typography.displaySmall else typography.displayLarge).size.height
        val hintLine = measurer.measure(word, typography.bodyLarge).size.height
        val line = if (hairline) with(density) { (AtemDimens.ProgressHairline + AtemSpace.Inner).roundToPx() } else 0
        wordHeight + HINT_LINES * hintLine + line + with(density) { (AtemSpace.Row + AtemSpace.Inner).roundToPx() }
    }
}

/** So viel des freien Platzes der Mitte liegt über Form und Worten (Rest darunter): etwas über der Mitte. */
private const val MIDDLE_BIAS = 0.4f

/** So viele Zeilen hat der Hinweis der Phase höchstens („summend, durch die Nase“ bei Schrift 2,0). */
private const val HINT_LINES = 2

/** Die Gesten der Mitte als eigene Aktionen (sinne §5): Pause/Weiter, „Wo bin ich?“, „In die Stille“. */
@Composable
private fun flowCustomActions(state: AblaufUiState, actions: AblaufActions): List<CustomAccessibilityAction> {
    if (state.stage == Stage.COUNTDOWN || state.afterglow) return emptyList()
    val pause = stringResource(if (state.paused || state.waiting) R.string.ablauf_resume else R.string.ablauf_pause)
    val where = stringResource(R.string.ablauf_where)
    val toSilence = stringResource(R.string.ablauf_to_silence)
    return listOfNotNull(
        CustomAccessibilityAction(pause) {
            if (state.waiting) actions.onContinue() else actions.onTogglePause()
            true
        },
        CustomAccessibilityAction(where) {
            actions.onWhere()
            true
        },
        if (state.stage == Stage.BREATH && state.silenceAllowed) {
            CustomAccessibilityAction(toSilence) {
                actions.onToSilence()
                true
            }
        } else {
            null
        },
    )
}

/**
 * Schleier der Ruhe-Ansicht (durchsichtig, „Tippen zeigt die Knöpfe“) bzw. bei „Beim Atmen dunkel“
 * (schwarz, „Bildschirm dunkel. … führen weiter.“): liegt über den Zonen A bis D, nie über „Beenden“.
 * Tippen weckt, lang drücken fragt „Wo bin ich?“.
 */
@Composable
private fun Veil(state: AblaufUiState, dark: Boolean, anchor: () -> PhaseAnchor, onWake: () -> Unit, onWhere: () -> Unit) {
    val word = breathWord(state.wording)
    val spoken = if (dark) {
        stringResource(R.string.ablauf_dark_wake_spoken, flowTitle(state))
    } else {
        stringResource(R.string.ablauf_calm_wake_spoken, listOf(flowTitle(state), word).filter { it.isNotBlank() }.joinToString(", "))
    }
    Box(
        Modifier
            .fillMaxSize()
            .testTag(FLOW_VEIL_TAG)
            .then(if (dark) Modifier.background(AtemColors.Black) else Modifier)
            .pointerInput(Unit) { detectTapGestures(onTap = { onWake() }, onLongPress = { onWhere() }) }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = spoken
                onClick {
                    onWake()
                    true
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Dunkel atmet unten ein schwacher Glutsaum mit (R2); er liegt hinter dem Satz.
        if (dark) DarkSeam(anchor())
        Text(
            if (dark) darkLine(state) else stringResource(R.string.ablauf_calm_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text3,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row),
        )
    }
}

/**
 * Status- und Navigationsleiste aus, solange die Schicht verborgen ist (Ruhe, dunkel; wie 2.11 `HideSystemBars`): keine Uhr,
 * keine Symbole. Ein Wisch vom Rand holt sie kurz zurück. Das Vollbild rechnet mit den Leisten, auch wenn sie fehlen
 * ([FlowInsets]) – so springt nichts.
 */
@Composable
private fun HideSystemBars(hidden: Boolean) {
    val view = LocalView.current
    DisposableEffect(hidden) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (hidden && controller != null) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { if (hidden) controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

/**
 * Stehen die Wort-Schalter (G6)? Beim Atmen und im Countdown – außer im offenen Halten ab Schrift 1,5 (RN-41: „Wartet auf dich“
 * und „Weiter“ brauchen den Platz). [large]: Schrift ab 1,5.
 */
private fun sensesShown(state: AblaufUiState, large: Boolean): Boolean = (state.stage == Stage.BREATH || state.stage == Stage.COUNTDOWN) && !(state.waiting && large)

/** „Stimme“ angetippt, aber auf dem Gerät spricht keine (G6): ein ehrlicher Satz und der Weg zu „Stimmen“. */
@Composable
private fun VoiceMissing(onVoices: () -> Unit) {
    Text(
        stringResource(R.string.ablauf_voice_missing),
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text2,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = AtemSpace.Tight).semantics { liveRegion = LiveRegionMode.Polite },
    )
    TextLink(stringResource(R.string.ablauf_voice_missing_link), onClick = onVoices)
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Zone C: beim Atmen und im Countdown eine Zeile fester Höhe ([InfoSlot]: Sekunden, „Als Nächstes“, „danach Stille“), der Satz, solange
 * die Stimme lädt, und – tippt man im Blatt „Führen mit“ „Stimme“ an und auf dem Gerät spricht keine – der ehrliche Satz mit dem Weg
 * zu „Stimmen“; in der Stille die Statuszeile (nur Anzeige); bei Tonverlust die Hinweiszeile. Was Welle, Ton und Stimme tun, steht
 * im Blatt hinter ∿ „Führen“ im Kopf (seit 2026-12-05; vorher klappten hier Wort-Schalter auf und schoben die Figur). Was wechselt,
 * blendet über bzw. ein und aus (Befund 3).
 */
@Composable
private fun GuidanceZone(state: AblaufUiState, actions: AblaufActions) {
    val reduced = rememberReduceMotion()
    val large = LocalDensity.current.fontScale >= LARGE_FONT
    AnimatedContent(
        targetState = state,
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = { AtemMotion.stage(reduced) },
        contentAlignment = Alignment.TopCenter,
        contentKey = { it.guidanceKind(large) },
        label = "guidance",
    ) { shown ->
        val frame = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge)
        when (shown.guidanceKind(large)) {
            // Rückweg (Entscheidung 2026-12-02): nur in seiner Frist, an der Stelle der Führung; sie kehrt danach zurück.
            GuidanceKind.UNDO -> shown.undo?.let { UndoLine(it.kind, actions.onUndo, frame) }

            GuidanceKind.LOSS -> shown.soundLoss?.let { SoundLossLine(it, actions.onReclaimSound, frame) }

            // Ab Schrift 1,5 im offenen Halten keine Wort-Schalter: „Wartet auf dich“ und „Weiter“ brauchen den Platz (RN-41, nie scrollen).
            GuidanceKind.NONE -> Unit

            GuidanceKind.SENSES -> Column(frame, horizontalAlignment = Alignment.CenterHorizontally) {
                InfoSlot(shown)
                AnimatedVisibility(visible = shown.voiceLoading, enter = AtemMotion.stageIn(reduced), exit = AtemMotion.stageOut(reduced)) {
                    Text(
                        stringResource(if (shown.guidance.tone) R.string.ablauf_voice_loading else R.string.ablauf_voice_loading_silent),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtemColors.Text3,
                        textAlign = TextAlign.Center,
                    )
                }
                AnimatedVisibility(visible = shown.voiceHint, enter = AtemMotion.stageIn(reduced), exit = AtemMotion.stageOut(reduced)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { VoiceMissing(actions.onVoices) }
                }
                QuietLine(shown.deviceQuiet, reduced)
            }

            GuidanceKind.STATUS -> Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                GuidanceStatusRow(guidanceParts(shown), frame)
                QuietLine(shown.deviceQuiet, reduced, Modifier.padding(horizontal = AtemSpace.TextEdge))
            }
        }
    }
}

/**
 * Die Medien-Lautstärke steht auf null, während Ton oder Stimme führen sollen (Befund 8): ein ruhiger Satz unter der Führung, auch in
 * der Pause; er kommt und geht mit der Lautstärke (eine höfliche Live-Region).
 */
@Composable
private fun QuietLine(quiet: Boolean, reduced: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(visible = quiet, modifier = modifier, enter = AtemMotion.stageIn(reduced), exit = AtemMotion.stageOut(reduced)) {
        Text(
            stringResource(R.string.ablauf_device_quiet),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = AtemSpace.Tight).semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

/** Was Zone C zeigt; ein Wechsel blendet über. */
private enum class GuidanceKind { UNDO, LOSS, NONE, SENSES, STATUS }

private fun AblaufUiState.guidanceKind(large: Boolean): GuidanceKind = when {
    undo != null -> GuidanceKind.UNDO
    soundLoss != null -> GuidanceKind.LOSS
    (stage == Stage.BREATH || stage == Stage.COUNTDOWN) && !sensesShown(this, large) -> GuidanceKind.NONE
    stage == Stage.BREATH || stage == Stage.COUNTDOWN -> GuidanceKind.SENSES
    else -> GuidanceKind.STATUS
}

/**
 * Zeile fester Höhe in Zone C (eine Zeile `bodyMedium`, im Countdown wie beim Atmen): beim Atmen [FlowInfoLine] (Sekunden, „Als
 * Nächstes“, „danach Stille“). Ihre Höhe steht schon im Countdown, damit die Form beim Beginnen nicht springt. Im Countdown der
 * ersten Sitzung ([AblaufUiState.firstLead], ON-2) steht hier, was führt: „Ton und Vibration führen dich.“
 */
@Composable
private fun InfoSlot(state: AblaufUiState) {
    val line = with(LocalDensity.current) { MaterialTheme.typography.bodyMedium.lineHeight.toDp() } + AtemSpace.Tight
    Box(Modifier.fillMaxWidth().heightIn(min = line)) {
        when {
            state.stage == Stage.BREATH && !state.paused -> FlowInfoLine(state)

            state.firstLead -> Text(
                firstLeadText(state.guidance),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Rückweg (Entscheidung 2026-12-02, Befund 5): eine leise Zeile „Zurück zum Atmen“ nach „In die Stille“ bzw. „Zurück zur vorigen
 * Stelle“ nach „Von vorne“, nur in der Frist, kein Dialog. Angesagt wird sie einmal mit der Frist (die eine Live-Region).
 */
@Composable
private fun UndoLine(kind: UndoKind, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    val (label, spoken) = when (kind) {
        UndoKind.TO_SILENCE -> R.string.ablauf_undo_silence to R.string.ablauf_undo_silence_link_spoken
        UndoKind.RESTART -> R.string.ablauf_undo_restart to R.string.ablauf_undo_restart_link_spoken
    }
    val name = stringResource(spoken)
    Box(modifier, contentAlignment = Alignment.Center) {
        TextLink(stringResource(label), onClick = onUndo, modifier = Modifier.testTag(FLOW_UNDO_TAG).semantics { contentDescription = name })
    }
}

/**
 * Tonverlust (RN-43): eine Zeile an der Stelle der Führung, Rand in Glut (eine Störung, keine Gefahr:
 * keine Warnfarbe); ein Tipp fragt den Ton neu an.
 */
@Composable
private fun SoundLossLine(loss: SoundLossNotice, onReclaim: () -> Unit, modifier: Modifier = Modifier) {
    val (title, text) = soundLossTexts(loss)
    val spoken = stringResource(if (loss.inSilence) R.string.ablauf_gong_lost_spoken else R.string.ablauf_sound_lost_spoken)
    Column(
        modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clip(AtemShapes.large)
            .border(AtemDimens.BorderControl, AtemColors.Ember, AtemShapes.large)
            .clickable(role = Role.Button, onClick = onReclaim)
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/**
 * Zone A: Minimieren · Name · Ton (RN-4 `.atm-kopf`). Beim Atmen und im Countdown steht rechts ∿ „Führen“ ([IconWordButton],
 * Eigentümer 2026-12-05: das Zeichen allein erschloss den Weg nicht; TalkBack „Führen mit: Welle, Ton, Stimme“): Es öffnet das
 * Blatt „Führen mit“ ([onLead]). Der Ton-Knopf steht nur in der Stille – dort ist er der einzige Weg, Gong und Sätze leise zu
 * machen; beim Atmen schaltet „Ton“ im Blatt (G6, UX-Prüfung 2026-12-02: kein zweiter „Ton“, der anderes sagen könnte). Bei
 * Tonverlust zeigt der Knopf „pausiert“ (RN-43), ∿ „Führen“ bleibt daneben. Der Name läuft als Laufschrift statt umzubrechen
 * ([CenteredMarqueeTitle]). Im Debug-Build steht davor der Prüfstand ([bench]).
 */
@Composable
private fun FlowHeader(state: AblaufUiState, actions: AblaufActions, onLead: () -> Unit, modifier: Modifier = Modifier, bench: (@Composable (FlowBench) -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth().heightIn(min = AtemDimens.HeaderHeight).padding(horizontal = AtemSpace.Tight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtemIconButton(
            icon = AtemIcons.Minimize,
            contentDescription = stringResource(if (state.stage == Stage.SILENCE) R.string.ablauf_minimize_silence else R.string.ablauf_minimize),
            onClick = actions.onMinimize,
        )
        CenteredMarqueeTitle(
            AnnotatedString(flowTitle(state)),
            style = MaterialTheme.typography.bodyLarge,
            color = AtemColors.Text2,
            modifier = Modifier.weight(1f).padding(horizontal = AtemSpace.Inner),
        )
        bench?.invoke(
            FlowBench(state.formStyle, breathing = state.stage == Stage.BREATH && !state.paused && !state.waiting, pause = actions.onSheetPause),
        )
        val lost = state.soundLoss != null
        if (lost) {
            AtemIconButton(
                icon = AtemIcons.SoundOff,
                contentDescription = stringResource(R.string.ablauf_sound_paused_spoken),
                onClick = actions.onReclaimSound,
                tint = AtemColors.Ember,
            )
        }
        // Bei Tonverlust bleibt ∿ „Führen“ daneben: Welle, Ton und Stimme lassen sich sonst nicht mehr schalten (Prüfung 2026-12-05).
        val sensesHere = state.stage != Stage.SILENCE && sensesShown(state, LocalDensity.current.fontScale >= LARGE_FONT)
        when {
            sensesHere -> IconWordButton(
                icon = AtemIcons.Wave,
                word = stringResource(R.string.ablauf_lead_word),
                contentDescription = stringResource(R.string.ablauf_senses_show),
                onClick = onLead,
            )

            lost -> Unit

            state.stage == Stage.SILENCE -> AtemIconToggle(
                checked = !state.muted,
                onCheckedChange = { actions.onMute() },
                icon = if (state.muted) AtemIcons.SoundOff else AtemIcons.Sound,
                contentDescription = stringResource(R.string.ablauf_sound),
            )

            else -> Spacer(Modifier.size(AtemDimens.MinTouchTarget))
        }
    }
}

/**
 * Countdown (RN-18): Zahl, „Gleich geht’s los“, was zuerst kommt; ein Tipp beginnt sofort. Die Zahl ist
 * ein Knopf (Tafel `.cd-zahl` ist ein Link): So geht „sofort beginnen“ auch mit Bedienhilfe, wo die
 * Geste aus ist (sinne §5, „Jede Geste hat einen Knopf“).
 */
@Composable
private fun CountdownMiddle(state: AblaufUiState, actions: AblaufActions) {
    MiddleColumn {
        val spoken = stringResource(R.string.ablauf_countdown_spoken, state.countdown)
        val begin = stringResource(R.string.ablauf_countdown_begin)
        // Die Zahl wechselt wie die Worte als Überblendung ([AtemMotion.word]), nicht im harten Schnitt (Zielgerade 3.0, A12, W11).
        Crossfade(
            state.countdown,
            modifier = Modifier
                .widthIn(min = AtemDimens.MinTouchTarget)
                .clickable(interactionSource = null, indication = TapLight.Soft, role = Role.Button, onClickLabel = begin, onClick = actions.onSkipCountdown)
                .semantics { contentDescription = spoken },
            animationSpec = AtemMotion.word(),
            label = "countdownNumber",
        ) { number ->
            Text(number.toString(), Modifier.widthIn(min = AtemDimens.MinTouchTarget), style = AtemNumbers.Large, color = AtemColors.Text, textAlign = TextAlign.Center)
        }
        Text(stringResource(R.string.ablauf_get_ready), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center)
        firstHint(state)?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center) }
    }
}

/**
 * Atmen (RN-4, R1 „Ein Atemzug, ein Bild“, G7): nur das Phasenwort und der Hinweis der Phase („durch die Nase“), der nach 2 s
 * verblasst ([AtemMotion.PhaseHint]; mit Bedienhilfe bleibt er, bei „Bewegung reduzieren“ geht er ohne Blende). Sekunden, „Als
 * Nächstes“ und „danach Stille“ stehen in der Bedienschicht ([FlowInfoLine]), nie hier. Quer darf das Phasenwort kleiner stehen
 * (RN-40). Offenes Halten (RN-20): „Wartet auf dich“ und was danach kommt.
 *
 * Worte ruhig (Eigentümer 2026-12-05): Was groß steht, sagt [PhaseWording] – kurze Phasen ersetzen das Wort nicht, eine schnelle
 * Folge ist ein Sammelwort. Wort und Hinweis wechseln nur als Überblendung ([AtemMotion.word]); der Hinweis kommt nur, wenn sich sein
 * Text ändert. Die Ergänzung einer Teilphase („… und noch etwas nach“) blendet an der Stelle des Hinweises ein, der so lange zurücktritt.
 */
@Composable
private fun BreathMiddle(state: AblaufUiState, landscape: Boolean) {
    val assistance = rememberAssistiveTool()
    val reduceMotion = rememberReduceMotion()
    val wording = state.wording
    val word = breathWord(wording)
    val note = wording.note
    // Die Ergänzung behält ihren Text, solange sie ausblendet; ausgeblendet verlässt sie den Baum (TalkBack liest nichts Unsichtbares).
    val addition = wording.addition
    var lastAddition by remember { mutableStateOf(addition) }
    SideEffect { if (addition != null) lastAddition = addition }
    val additionAlpha by animateFloatAsState(if (addition != null) 1f else 0f, AtemMotion.word(), label = "phaseAddition")
    MiddleColumn {
        // Breite Bühne der Überblendung, Worte mittig: `Crossfade` legt seine Kinder sonst oben links übereinander, und das schmalere
        // Wort spränge am Ende der Blende in die Mitte. Das ausblendende Wort ist nur noch Bild (eine Semantik, ein Phasenwort).
        Crossfade(word, modifier = Modifier.fillMaxWidth(), animationSpec = AtemMotion.word(), label = "phaseWord") { shown ->
            Box(Modifier.fillMaxWidth().outgoing(shown != word), contentAlignment = Alignment.TopCenter) {
                Text(
                    shown,
                    style = if (landscape) MaterialTheme.typography.displaySmall else MaterialTheme.typography.displayLarge,
                    // Hell entschieden (Eigentümer 2026-12-05, Prüfstand neu); „gedämpft“ war nur im Debug-Prüfstand wählbar.
                    color = AtemColors.Text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag(FLOW_KEY_TAG),
                )
            }
        }
        val shownAddition = addition ?: lastAddition?.takeIf { additionAlpha > 0f }
        if (note != null || shownAddition != null) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Crossfade(note, modifier = Modifier.fillMaxWidth(), animationSpec = AtemMotion.word(), label = "phaseNote") { text ->
                    text?.let { PhaseNote(it, outgoing = it != note || addition != null, assistance = assistance, reduceMotion = reduceMotion, dimmed = additionAlpha) }
                }
                shownAddition?.let {
                    Text(
                        additionWord(it),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AtemColors.Text2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.outgoing(addition == null).alpha(additionAlpha),
                    )
                }
            }
        }
        if (state.waiting) {
            // 16 sp wie der Hinweis (Atmen trägt drei Größen, Entscheid 2026-12-05); hell, das Phasenwort darüber trägt.
            Text(stringResource(R.string.ablauf_waiting), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, textAlign = TextAlign.Center, modifier = Modifier.testTag(FLOW_KEY_TAG))
            waitingNext(state)?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center, modifier = Modifier.testTag(FLOW_DETAIL_TAG)) }
        }
    }
}

/**
 * Ein Hinweis der Phase („durch die Nase“): Er steht 2 s, dann verblasst er ([AtemMotion.PhaseHint]; mit Bedienhilfe bleibt er, bei
 * „Bewegung reduzieren“ ohne Blende). Seine Deckkraft gehört zu seinem Text: Blendet er bei einem Wechsel aus, dann von dort, wo er
 * stand – ein schon verblasster Hinweis leuchtet nicht noch einmal auf. [outgoing]: blendet aus oder tritt hinter die Ergänzung
 * zurück, dann nur Bild; [dimmed]: so weit steht die Ergänzung davor.
 */
@Composable
private fun PhaseNote(text: String, outgoing: Boolean, assistance: Boolean, reduceMotion: Boolean, dimmed: Float) {
    var shown by remember { mutableStateOf(true) }
    LaunchedEffect(assistance) {
        if (!assistance) {
            delay(AtemMotion.PhaseHint.toLong())
            shown = false
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (shown || assistance) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(AtemMotion.CalmFade),
        label = "phaseHint",
    )
    Box(Modifier.fillMaxWidth().outgoing(outgoing), contentAlignment = Alignment.TopCenter) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center, modifier = Modifier.alpha(alpha * (1f - dimmed)))
    }
}

/** Was nur noch ausblendet, ist Bild: keine Semantik, kein Tag – TalkBack liest nichts Unsichtbares (A11Y, Leitplanke 6). */
private fun Modifier.outgoing(outgoing: Boolean): Modifier {
    return if (outgoing) clearAndSetSemantics {} else this // Abweichung A11Y-02: blendet nur noch aus, das gültige Wort trägt die Semantik
}

/**
 * Beim Atmen in der Bedienschicht (G7): die Sekunden der Phase und „Als Nächstes“ (Schalter von 2.11, RN-11, ab Werk aus) und
 * „danach Stille“ – eine leise Zeile über den Wort-Schaltern, die mit der Schicht ruht. Ab Schrift 1,5 nur „danach Stille“
 * (RN-41, „Wo bin ich?“ sagt die Zeit). Die Sekunden spricht TalkBack nicht mit: Sie wechseln jede Sekunde.
 */
@Composable
private fun FlowInfoLine(state: AblaufUiState) {
    val numbers = LocalDensity.current.fontScale < LARGE_FONT
    val seconds = state.phaseSecondsLeft?.takeIf { numbers && state.showSeconds && !state.waiting }
    val next = nextWord(state.upcoming)?.takeIf { numbers && state.showNext && !state.waiting }?.let { stringResource(R.string.ablauf_next, it) }
    val silence = stringResource(R.string.ablauf_then_silence).takeIf { state.silenceNext && !state.waiting }
    val shown = listOfNotNull(seconds?.let { stringResource(R.string.ablauf_info_seconds, it) }, next, silence)
    if (shown.isEmpty()) return
    val spoken = listOfNotNull(next, silence).joinToString(", ")
    DotText(
        shown.joinToString(DOT_SEPARATOR),
        style = MaterialTheme.typography.bodyMedium.tabularFigures(),
        color = AtemColors.Text3,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AtemSpace.Tight)
            .then(
                if (spoken.isEmpty()) {
                    Modifier.clearAndSetSemantics {} // Abweichung A11Y-02: nur die Sekunden, sie wechseln jede Sekunde; „Wo bin ich?“ sagt die Zeit
                } else {
                    Modifier.semantics { contentDescription = spoken }
                },
            ),
    )
}

/** Trenner der Zeilen mit „·“: geschütztes Leerzeichen davor, damit der Punkt nie am Zeilenanfang steht. */
private const val DOT_SEPARATOR = "\u00A0· "

/** Pause (RN-45c): „Pausiert“, Zeit, als Nächstes; Schalter „Danach in die Stille“; „Von vorne“ ([RestartLink]). */
@Composable
private fun PausedMiddle(state: AblaufUiState, actions: AblaufActions) {
    // Eine Spalte wie die Worte darüber (zentriert, ohne Abstand): gleiche Lage wie vorher, ein Wurzelelement.
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        MiddleColumn {
            // Jedes Wort mit Namen: Im zusammengeführten Stopp verdrängte der Name der Zeit sonst die übrigen Texte.
            val paused = stringResource(R.string.ablauf_paused)
            Text(paused, style = MaterialTheme.typography.displaySmall, color = AtemColors.Text, textAlign = TextAlign.Center, modifier = Modifier.testTag(FLOW_KEY_TAG).semantics { contentDescription = paused })
            val timeSpoken = pausedTimeSpoken(state)
            Text(pausedTime(state), style = MaterialTheme.typography.bodyLarge.tabularFigures(), color = AtemColors.Text2, textAlign = TextAlign.Center, modifier = Modifier.semantics { contentDescription = timeSpoken })
            nextWord(state.next)?.let { word ->
                val next = stringResource(R.string.ablauf_next, word)
                Text(next, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center, modifier = Modifier.semantics { contentDescription = next })
            }
            if (state.interrupted || state.pausedForCall) InterruptedLine(state)
        }
        // Nicht in der eingerichteten Stille mit „Vorher atmen“: Die Stille danach ist dort die gewählte (RN-23).
        if (state.silenceAllowed && state.origin != PlanOrigin.STILLNESS) {
            SwitchRow(
                title = stringResource(R.string.ablauf_silence_switch),
                // „0 min, dann nachspüren“ las sich wie ein Fehler (Audit 2026-12-05): ohne Minuten keine Meta-Zeile.
                meta = state.silenceNextMinutes.takeIf { it > 0 }?.let { stringResource(R.string.ablauf_silence_switch_meta, it) },
                checked = state.silenceNext,
                onCheckedChange = actions.onSilenceAfter,
                modifier = Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row).testTag(FLOW_DETAIL_TAG),
            )
        }
        RestartLink(state, actions)
    }
}

/**
 * Nach einem Prozesstod (E-9) oder einem Telefonat (E3): Der Lauf steht pausiert an derselben Stelle; der Satz sagt, warum,
 * und dass es dort weitergeht.
 * „Weiter“ und „Beenden“ sind die gewohnten Knöpfe (Beenden fragt und schreibt den Eintrag).
 */
@Composable
private fun InterruptedLine(state: AblaufUiState) {
    val text = interruptedText(state)
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center, modifier = Modifier.semantics { contentDescription = text })
}

/**
 * „Von vorne“ in der Pause von Atmen und Stille: in 2.11 ein Knopf neben Pause und Beenden (Abdeckung Nr. 91). Der
 * Entwurf RN-19 lässt ihn entfallen, das ist aber offen (F7/E-6) – bis zur Antwort bleibt der Weg als leiser Link unter
 * den Worten der Pause, keine vierte Kachel.
 */
@Composable
private fun RestartLink(state: AblaufUiState, actions: AblaufActions) {
    val name = stringResource(if (state.silenceOnly) R.string.ablauf_restart_silence_spoken else R.string.ablauf_restart_spoken)
    TextLink(stringResource(R.string.ablauf_restart), onClick = actions.onRestart, modifier = Modifier.semantics { contentDescription = name })
}

/**
 * Stille (RN-45a, RN-25): die Form liegt flach, die Zeit steht groß – Rest oder bei ∞ seit Beginn –,
 * darunter „verbleibend · nächster Gong in 2:48“ bzw. „· Gong am Ende“; beim Body-Scan „Body-Scan · 7
 * von 15“ und der Satz zur Stimme. Pause (RN-25 #2): „Pausiert“, „12:48 verbleibend · die Zeit steht“
 * und was schweigt. Ohne „Zeit in der Stille“ (`med_show_time`) keine Uhr, wie 2.11 („nur der stille
 * Kreis“). Zeiten werden ausgeschrieben gesprochen (A11Y-06). Zeilen mit „·“ brechen nur am Punkt um
 * ([DotText]). Bei großer Schrift steht der Body-Scan-Zähler direkt unter der Zeit, der Satz zur Stimme
 * entfällt (die Mitte scrollt sonst, bevor der Zähler zu sehen ist).
 *
 * Die Worte der Mitte sind ein Fokus-Stopp (zusammengeführt, mit den Gesten als Aktionen): Jedes Wort
 * trägt deshalb seinen gesprochenen Namen – sonst verdrängte der Name eines Kinds die Texte der anderen –,
 * und es gibt keine Überschrift darin (sie machte den ganzen Stopp zur Überschrift).
 */
@Composable
private fun SilenceMiddle(state: AblaufUiState, actions: AblaufActions) {
    MiddleColumn {
        val spoken = silenceSpoken(state)
        if (state.paused) {
            val paused = stringResource(R.string.ablauf_paused)
            Text(paused, style = MaterialTheme.typography.displaySmall, color = AtemColors.Text, textAlign = TextAlign.Center, modifier = Modifier.testTag(FLOW_KEY_TAG).semantics { contentDescription = paused })
            if (state.showTime) {
                DotText(
                    pausedSilenceLine(state),
                    style = MaterialTheme.typography.bodyMedium.tabularFigures(),
                    color = AtemColors.Text3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { contentDescription = spoken },
                )
            }
            pausedQuiet(state)?.let { quiet ->
                Text(quiet, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center, modifier = Modifier.semantics { contentDescription = quiet })
            }
            if (state.interrupted || state.pausedForCall) InterruptedLine(state)
            RestartLink(state, actions)
            return@MiddleColumn
        }
        val large = LocalDensity.current.fontScale >= LARGE_FONT
        val scan = state.silenceGuide == SilenceGuide.BODY_SCAN && state.speechCount > 0
        if (state.showTime) {
            Text(
                silenceClock(state),
                style = AtemNumbers.Large,
                color = AtemColors.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag(FLOW_KEY_TAG).semantics { contentDescription = spoken },
            )
            if (scan && large) BodyScanLine(state, top = false)
            DotText(
                silenceLine(state),
                style = MaterialTheme.typography.bodyMedium.tabularFigures(),
                color = AtemColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics {}, // Abweichung A11Y-02: steht ausgeschrieben im Namen der Zeit
            )
        }
        if (scan && !(large && state.showTime)) BodyScanLine(state, top = true)
        if (scan && !large) {
            val hint = stringResource(R.string.ablauf_body_scan_hint)
            Text(hint, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center, modifier = Modifier.semantics { contentDescription = hint })
        }
    }
}

/** „Body-Scan · 7 von 15“ (RN-25): gesprochen „Body-Scan, 7 von 15“; [top] mit Abstand nach oben (unter der Gong-Zeile). */
@Composable
private fun BodyScanLine(state: AblaufUiState, top: Boolean) {
    val scanSpoken = stringResource(R.string.ablauf_body_scan_spoken, state.spoken, state.speechCount)
    Text(
        stringResource(R.string.ablauf_body_scan, state.spoken, state.speechCount),
        style = MaterialTheme.typography.bodyLarge,
        color = AtemColors.Text,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(top = if (top) AtemSpace.Group else AtemSpace.Tight)
            .semantics { contentDescription = scanSpoken },
    )
}

/**
 * „Wo bin ich?“ (RN-19 #wo): Runde, Restzeit, als Nächstes – 4 s lang (mit Bedienhilfe so lange, wie das System zum Lesen
 * empfiehlt); ein Tipp schließt früher ([onDismiss]). Der Satz geht einmal an Stimme oder Ansage ([onShow]). In der eingerichteten
 * Stille ([sinceMs]) die Zeit seit Beginn (RN-25).
 */
@Composable
private fun WhereLine(position: Position, sinceMs: Long?, onDismiss: () -> Unit, onShow: (String) -> Unit) {
    val (head, next) = whereLines(position, sinceMs)
    // Gesprochen mit ausgeschriebenen Minuten (A11Y-06): Stimme und TalkBack lesen „1:10“ sonst als Uhrzeit.
    val spoken = listOfNotNull(whereSpoken(position, sinceMs), next).joinToString(". ")
    val shown by rememberUpdatedState(onShow)
    LaunchedEffect(position) { shown(spoken) }
    val close = stringResource(R.string.ablauf_where_close)
    Column(
        Modifier
            .padding(top = AtemSpace.Group, start = AtemSpace.TextEdge, end = AtemSpace.TextEdge)
            .testTag(FLOW_DETAIL_TAG)
            .clip(AtemShapes.large)
            .background(AtemColors.Surface1, AtemShapes.large)
            .border(AtemDimens.BorderThin, AtemColors.Line, AtemShapes.large)
            .clickable(role = Role.Button, onClickLabel = close, onClick = onDismiss)
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DotText(head, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, textAlign = TextAlign.Center)
        next?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center) }
    }
}

@Composable
internal fun MiddleColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge).padding(top = AtemSpace.Row),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        content = content,
    )
}

/**
 * Wie Zone D steht: quer untereinander ([vertical]); [veiled] = der Schleier liegt darüber („Beenden“
 * steht dann in Zone E); [assistance] = Bedienhilfe an, die Gesten sind aus – ihre Namen nennen sie dann
 * nicht; [pauseFocus] hängt an „Pause“, [onContinue] ist „Weiter“ im offenen Halten; [darkMode]: „Beim Atmen dunkel“,
 * Pause/Weiter geht dann mit einem Tipp irgendwo, sonst mit einem Tipp auf die Form.
 */
private class TileOptions(
    val vertical: Boolean,
    val veiled: Boolean,
    val assistance: Boolean,
    val pauseFocus: FocusRequester,
    val onContinue: () -> Unit,
    val darkMode: Boolean = false,
)

/**
 * Zone D (RN-4 `.atm-knoepfe`): Atmen Pause · Wo bin ich? · In die Stille (nur, wo die Übung Stille
 * danach erlaubt), Pause mit Weiter in Glut, Stille Pause · Wo bin ich? („Beenden“ steht als Link in Zone E). Im
 * offenen Halten (RN-20) ein großer „Weiter“ in Glut mit dem Warnsatz. Im Countdown leer. Quer
 * untereinander.
 */
@Composable
private fun Tiles(state: AblaufUiState, actions: AblaufActions, options: TileOptions) {
    val reduced = rememberReduceMotion()
    // Countdown → Atmen, Halten → Weiter: Die Kacheln blenden über (Befund 3); innerhalb wechseln nur Wort und Zeichen.
    AnimatedContent(
        targetState = state,
        modifier = Modifier.fillMaxWidth(),
        transitionSpec = { AtemMotion.stage(reduced) },
        contentAlignment = Alignment.TopCenter,
        contentKey = { it.tilesKind },
        label = "tiles",
    ) { shown -> TilesFor(shown, actions, options) }
}

/** Was Zone D zeigt; ein Wechsel blendet über. */
private enum class TilesKind { EMPTY, WAITING, TILES }

private val AblaufUiState.tilesKind: TilesKind
    get() = when {
        stage == Stage.COUNTDOWN -> TilesKind.EMPTY
        waiting -> TilesKind.WAITING
        else -> TilesKind.TILES
    }

@Composable
private fun TilesFor(state: AblaufUiState, actions: AblaufActions, options: TileOptions) {
    val frame = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner)
    when (state.tilesKind) {
        TilesKind.EMPTY -> Spacer(frame.heightIn(min = AtemDimens.FlowTileHeight))

        TilesKind.WAITING -> WaitingContinue(state, options, frame)

        TilesKind.TILES -> {
            val specs = tileSpecs(state, actions, options)
            if (options.vertical) {
                Column(frame, verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    specs.forEach { FlowTile(it.icon, it.label, it.spoken, it.onClick, it.modifier.fillMaxWidth(), gesture = it.gesture, primary = it.primary) }
                }
            } else {
                // Nebeneinander; passt „Beenden“ oder „In die Stille“ nicht (große Schrift), untereinander (LAYOUT-03).
                EvenRow(frame.heightIn(min = AtemDimens.FlowTileHeight), slots = specs.size) {
                    specs.forEach { FlowTile(it.icon, it.label, it.spoken, it.onClick, it.modifier, gesture = it.gesture, primary = it.primary) }
                }
            }
        }
    }
}

/** Offenes Halten (RN-20): großer „Weiter“ in Glut, darunter der Warnsatz. */
@Composable
private fun WaitingContinue(state: AblaufUiState, options: TileOptions, modifier: Modifier = Modifier) {
    val spoken = when {
        options.assistance && state.lastRound -> R.string.ablauf_wait_continue_last_plain_spoken
        options.assistance -> R.string.ablauf_wait_continue_plain_spoken
        state.lastRound -> R.string.ablauf_wait_continue_last_spoken
        else -> R.string.ablauf_wait_continue_spoken
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        FlowTile(
            AtemIcons.Play,
            stringResource(R.string.ablauf_resume),
            stringResource(spoken),
            options.onContinue,
            gesture = stringResource(R.string.ablauf_wait_continue_hint),
            primary = true,
        )
        CautionLine(stringResource(R.string.ablauf_wait_caution))
    }
}

/**
 * Die Kacheln: Pause bzw. Weiter, „Wo bin ich?“ und – nicht in der Stille – „In die Stille“. Ohne erlaubte Stille danach
 * (etwa „Atmen im Gehen“) entfällt „In die Stille“. Mit Bedienhilfe
 * nennen die Namen keine Geste (die ist dann aus).
 */
@Composable
private fun tileSpecs(state: AblaufUiState, actions: AblaufActions, options: TileOptions): List<TileSpec> {
    val plain = options.assistance
    // Gestenzeilen unter den Kacheln gibt es nicht mehr (G7, Elementbudget); der Schleier sagt einmal „Tippen zeigt und verbirgt
    // die Knöpfe“. Pause/Weiter: beim Hinschauen ein Tipp auf die Form, bei „Beim Atmen dunkel“ irgendwo (Entscheidung 2026-12-02).
    // Die Namen mit Geste gelten nur ohne Bedienhilfe – mit TalkBack sind die Gesten aus, dann gelten die schlichten Namen. Gehört
    // werden sie also kaum (etwa von Tests und Werkzeugen); ob Sehende einen sichtbaren Hinweis brauchen, ist offen (Abnahme F9).
    val dark = options.darkMode
    val resumeName = when {
        plain -> R.string.ablauf_resume
        dark -> R.string.ablauf_resume_dark_spoken
        else -> R.string.ablauf_resume_spoken
    }
    val pauseName = when {
        plain -> R.string.ablauf_pause
        dark -> R.string.ablauf_pause_dark_spoken
        else -> R.string.ablauf_pause_spoken
    }
    val first = if (state.paused) {
        TileSpec(AtemIcons.Play, stringResource(R.string.ablauf_resume), stringResource(resumeName), actions.onTogglePause, null, primary = true)
    } else {
        TileSpec(AtemIcons.Pause, stringResource(R.string.ablauf_pause), stringResource(pauseName), actions.onTogglePause, null)
    }.withModifier(Modifier.focusRequester(options.pauseFocus))
    val whereName = when {
        state.stage == Stage.SILENCE && state.ownStillness && plain -> R.string.ablauf_where_since_plain_spoken
        state.stage == Stage.SILENCE && state.ownStillness -> R.string.ablauf_where_since_spoken
        state.stage == Stage.SILENCE && plain -> R.string.ablauf_where_silence_plain_spoken
        state.stage == Stage.SILENCE -> R.string.ablauf_where_silence_spoken
        plain -> R.string.ablauf_where_plain_spoken
        else -> R.string.ablauf_where_spoken
    }
    val where = TileSpec(AtemIcons.WhereAmI, stringResource(R.string.ablauf_where), stringResource(whereName), actions.onWhere, null)
    val third = when {
        // In der Stille steht „Beenden“ wie beim Atmen als Link in Zone E (StopLink, Entscheid 2026-12-05: einheitlich).
        state.stage == Stage.SILENCE -> null

        state.silenceAllowed -> TileSpec(
            AtemIcons.ToStillness,
            stringResource(R.string.ablauf_to_silence),
            stringResource(R.string.ablauf_to_silence),
            actions.onToSilence,
            null,
        )

        else -> null
    }
    return listOfNotNull(first, where, third)
}

/** Eine Kachel der Zone D; [modifier] trägt das Fokus-Ziel („Pause“/„Weiter“). */
private class TileSpec(
    val icon: ImageVector,
    val label: String,
    val spoken: String,
    val onClick: () -> Unit,
    val gesture: String?,
    val primary: Boolean = false,
    val modifier: Modifier = Modifier,
) {
    fun withModifier(extra: Modifier) = TileSpec(icon, label, spoken, onClick, gesture, primary, extra)
}

/** Ab dieser Schriftgröße zeigt die Mini-Leiste die Form nicht: Der Platz gehört dem Namen. */
internal const val LARGE_FONT = 1.5f

/**
 * Nachspüren (RN-5, RN-5b, RN-45b, RN-21 #ende): Kopf Name · ◉ (kein Ton mehr: Am Ende klingt nichts, was er schalten könnte;
 * der Fokus beginnt beim Namen als Überschrift, UX-Prüfung 2026-12-02), die ruhende Form, was zu Ende
 * ging (Status), „Wie ist dir jetzt?“ mit den drei Wörtern der Übung (ruhig oder aktivierend), „Vorher:
 * …“ nur aus dem laufenden Plan; unten Nochmal (der ganze Plan) und „Anpassen“ (schließt das Ende, der
 * Eintrag bleibt; nach einer eingerichteten Stille öffnet die Schale Stille einrichten, nach einer Übung ihre
 * Tafel mit dem Blatt „Anpassen“, RN-16, KL-7), dann „Zurück in den Raum“. Das Muster des Tages hat noch keine
 * Tafel (E-7 offen): dort nur Nochmal. Körperzonen fehlen (E-9).
 */
@Composable
private fun ColumnScope.EndContent(state: AblaufUiState, actions: AblaufActions, focusFirst: Boolean) {
    val end = state.end ?: return
    val headFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (focusFirst) requestFocusSafely(headFocus) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = AtemDimens.HeaderHeight).padding(horizontal = AtemSpace.Tight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.size(AtemDimens.MinTouchTarget))
        EndTitle(state, end, Modifier.weight(1f).padding(horizontal = AtemSpace.Inner).focusRequester(headFocus).focusable())
        if (state.markable) TutMirGutToggle(marked = state.marked, onMarkedChange = actions.onMarked) else Spacer(Modifier.size(AtemDimens.MinTouchTarget))
    }
    // Ein Block, etwas über der Mitte (Entscheid des Eigentümers 2026-12-05: eine Hauptfrage, Aktionen dicht an der Figur, keine
    // 400-dp-Lücke zwischen Frage und Knöpfen). Erst bei großer Schrift scrollt er.
    // Die ruhende Form nimmt, was der Block übrig lässt (höchstens ihr Band), und entfällt, wenn es zu wenig ist – wie im Ablauf.
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
        val viewport = maxHeight
        Layout(
            content = {
                Box { BreathForm(state.formStyle, BreathFormState(fraction = 0f, still = state.silenceOnly || end.silenceMs > 0L), Modifier.fillMaxSize(), size = BreathFormSize.BAND) }
                EndBlock(state, end, actions)
            },
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val height = viewport.roundToPx()
            val block = measurables[1].measure(Constraints(maxWidth = width))
            val room = height - block.height
            val formHeight = room.coerceAtMost(AtemDimens.FormBandHeight.roundToPx()).takeIf { it >= AtemDimens.FormStageMinHeight.roundToPx() } ?: 0
            val form = measurables[0].measure(Constraints.fixed(width, formHeight))
            val total = formHeight + block.height
            val layoutHeight = maxOf(height, total)
            val top = ((layoutHeight - total) * END_ABOVE).toInt()
            layout(width, layoutHeight) {
                form.placeRelative(0, top)
                block.placeRelative(0, top + formHeight)
            }
        }
    }
}

/** Anteil des freien Platzes über dem Block des Endes; der Rest liegt darunter (etwas über der Mitte). */
private const val END_ABOVE = 0.4f

/**
 * Der Block des Endes unter der ruhenden Form ([EndContent]): was zu Ende ging, die eine Frage „Wie ist dir jetzt?“ und dicht darunter
 * die Aktionen – Nochmal und Anpassen leise, „Zurück in den Raum“ in Glut – und der Satz zum Logbuch.
 */
@Composable
private fun EndBlock(state: AblaufUiState, end: EndInfo, actions: AblaufActions) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = AtemSpace.Row),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Row),
    ) {
        Text(
            endStatus(state),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = AtemSpace.TextEdge),
        )
        // RN-5: Die Stille endete mit ihrem Gong.
        if (end.gongFaded) {
            Text(
                stringResource(R.string.ablauf_end_gong_faded),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = AtemSpace.TextEdge),
            )
        }
        if (end.options.isNotEmpty() && state.feelingPrompt != FeelingPrompt.OFF) {
            FeelingQuestion(state, end, actions)
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge).padding(top = AtemSpace.Inner),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        ) {
            val again = stringResource(if (state.silenceOnly) R.string.ablauf_again_silence_spoken else R.string.ablauf_again_spoken)
            val exerciseId = state.exerciseId
            // Kein „Anpassen“ ohne Tafel: das Muster des Tages (heute ein anderes) und der Probelauf eines Entwurfs aus dem Editor.
            val adjustable = state.origin == PlanOrigin.STILLNESS ||
                (exerciseId != null && exerciseId != ExerciseIds.DAILY && exerciseId != ExerciseIds.DRAFT && !state.silenceOnly)
            if (adjustable) {
                val adjust = stringResource(if (state.origin == PlanOrigin.STILLNESS) R.string.ablauf_adjust_spoken else R.string.ablauf_adjust_exercise_spoken)
                EvenRow(Modifier.fillMaxWidth()) {
                    SecondaryButton(stringResource(R.string.ablauf_again), onClick = actions.onAgain, icon = AtemIcons.Again, modifier = Modifier.semantics { contentDescription = again })
                    SecondaryButton(stringResource(R.string.ablauf_adjust), onClick = actions.onAdjust, icon = AtemIcons.Adjust, modifier = Modifier.semantics { contentDescription = adjust })
                }
            } else {
                SecondaryButton(
                    stringResource(R.string.ablauf_again),
                    onClick = actions.onAgain,
                    full = true,
                    icon = AtemIcons.Again,
                    modifier = Modifier.semantics { contentDescription = again },
                )
            }
            PrimaryButton(stringResource(R.string.ablauf_back_room), onClick = actions.onStop, full = true)
            if (end.logged) {
                Text(stringResource(R.string.ablauf_logged), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * Titel im Kopf des Endes: die Übung, „Stille“ oder nach „Atmen → Stille“ beide mit Pfeil (RN-5
 * „Resonanz-Atmung → Stille“), als Überschrift und Laufschrift. Die Schrift hat kein „→“: Der Pfeil ist ein Zeichen im Text,
 * TalkBack hört „…, danach Stille“.
 */
@Composable
private fun EndTitle(state: AblaufUiState, end: EndInfo, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyLarge
    if (state.silenceOnly || end.silenceMs <= 0L) {
        CenteredMarqueeTitle(AnnotatedString(if (state.silenceOnly) stillnessTitle(state) else state.name), style = style, color = AtemColors.Text2, modifier = modifier)
        return
    }
    val silence = stringResource(R.string.ablauf_silence)
    val spoken = stringResource(R.string.ablauf_end_title_spoken, state.name)
    val text = buildAnnotatedString {
        append(state.name)
        append(NO_BREAK_SPACE)
        appendInlineContent(ARROW_ID, ARROW_ALT)
        append(' ')
        append(silence)
    }
    val arrow = mapOf(
        ARROW_ID to InlineTextContent(Placeholder(1.em, 1.em, PlaceholderVerticalAlign.TextCenter)) {
            Icon(AtemIcons.Then, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.fillMaxSize()) // dekorativ: der Name sagt „danach Stille“
        },
    )
    CenteredMarqueeTitle(text, style = style, color = AtemColors.Text2, inlineContent = arrow, modifier = modifier.semantics { contentDescription = spoken })
}

private const val ARROW_ID = "dann"
private const val ARROW_ALT = "→"
private const val NO_BREAK_SPACE = '\u00A0'

/**
 * Worte des Nachklangs (RN-21 #1, Einstellung „Nachklang am Ende“): „atmet aus“ und darunter leise, dass ein Tipp überspringt. Die
 * Figur darüber ist die des Laufs ([RunningContent]); ohne Knöpfe, ein Tipp irgendwo überspringt.
 */
@Composable
private fun AfterglowMiddle() {
    MiddleColumn {
        Text(stringResource(R.string.ablauf_afterglow), style = MaterialTheme.typography.displaySmall, color = AtemColors.Text, textAlign = TextAlign.Center, modifier = Modifier.testTag(FLOW_KEY_TAG))
        Text(stringResource(R.string.ablauf_afterglow_hint), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FeelingQuestion(state: AblaufUiState, end: EndInfo, actions: AblaufActions) {
    val question = stringResource(R.string.ablauf_end_question)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        Text(question, style = MaterialTheme.typography.titleLarge, color = AtemColors.Text, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
        state.moodBefore?.let { mood ->
            Text(stringResource(R.string.ablauf_end_before, moodWord(mood)), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        }
        val words = end.options.associateWith { feelingWord(it) }
        ChoiceRow(
            options = end.options,
            selected = end.answer,
            onSelect = actions.onAnswer,
            label = { words.getValue(it) },
            groupName = question,
            centered = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.feelingPrompt == FeelingPrompt.UNSET) {
            Text(stringResource(R.string.ablauf_end_intro), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        }
    }
}
