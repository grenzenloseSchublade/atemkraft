package app.atemkraft.ui.ablauf

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.ExerciseDemo
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.SoundMode
import app.atemkraft.feature.ablauf.R
import app.atemkraft.playback.AppPreviewSoundOutput
import app.atemkraft.playback.PreviewCuePlayer
import app.atemkraft.playback.PreviewSoundOutput
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.CenteredMarqueeTitle
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.formStateAt
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.components.v3.standingFormState
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemSpace

/** Was die Einführung auslöst: [onBreathe] „Mitatmen“ und „Überspringen“ (die Übung beginnt), [onClose] ✕ und Zurück (nichts beginnt), [onLine] spricht eine Zeile. */
@Immutable
class EinfuehrungActions(
    val onBreathe: () -> Unit,
    val onClose: () -> Unit,
    val onLine: (String) -> Boolean = { false },
)

/** Testkennung der Atemfigur der Einführung. */
const val DEMO_FIGURE_TAG = "einfuehrung-figur"

/**
 * Einführung „Erst zeigen“ (Eigentümer 2026-12-09: „Evtl. Tutorial an so einer schweren Atem-Session-Visualisierung durchführen?“):
 * ein Atemzug der Übung [name] zum Zuschauen, langsamer als die Übung ([ExerciseDemo.slowdown]), mit der Atemfigur [style] wie in
 * der Sitzung und je Teilschritt einer kurzen Zeile. Gebaut wie das Vollbild des Ablaufs (Seitentyp Vollbild-Ablauf): Grund
 * [AtemColors.Black], Kopf mit ✕ und Namen, Figur und Worte etwas über der Mitte ([FormAndWords]), darunter die Knöpfe, unten
 * „Überspringen“ an der Stelle von „Beenden“.
 *
 * - **Ablauf:** Der Atemzug läuft einmal; danach ruht die Figur, groß steht „jetzt du“, die Knöpfe „Mitatmen“ (Glut, die Übung
 *   beginnt mit dem Countdown) und „Noch einmal zeigen“. „Überspringen“ geht jederzeit (wie „Mitatmen“), ✕ und Zurück schließen,
 *   ohne zu beginnen. Der Platz der Knöpfe ist von Anfang an reserviert: Die Figur rückt am Ende nicht.
 * - **Führen mit:** Mit Stimme ([voiced]) spricht sie die Zeilen ([EinfuehrungActions.onLine]), sonst klingt je Schritt der Ton aus
 *   [cues] wie in der Vorschau des Editors ([PreviewCuePlayer]); „Aus“ bleibt still. Keine Vibration: Man schaut zu.
 * - **Bedienhilfe:** `paneTitle` „Erst zeigen: …“, der Name als Überschrift, jede neue Zeile einmal als höfliche Live-Region; die
 *   Knöpfe mit Rolle und Namen.
 * - **Bewegung reduzieren:** Je Schritt steht ein Bild (wie die Sitzung, W9), Worte ohne Blende.
 * - **Ohne Scrollen bis Schrift 1,3** (LAYOUT-08); darüber wird die Figur kleiner oder fällt weg, die Mitte scrollt erst zuletzt.
 *
 * [frozenAtMs] hält die Uhr an dieser Stelle (Szenen); [soundOutput] tauschen Szenen und Tests.
 */
@Composable
fun Einfuehrung(
    name: String,
    demo: ExerciseDemo,
    style: BreathFormStyle,
    cues: CueSettings,
    voiced: Boolean,
    actions: EinfuehrungActions,
    modifier: Modifier = Modifier,
    frozenAtMs: Long? = null,
    soundOutput: (Context) -> PreviewSoundOutput = ::AppPreviewSoundOutput,
) {
    BackHandler(onBack = actions.onClose)
    val reduced = rememberReduceMotion()
    val figureRhythm = remember(demo) { demo.rhythm(rest = true) }
    val curve = remember(demo) { demo.rhythm(rest = false) }
    val total = demo.totalMillis
    // „Noch einmal zeigen“ zählt hoch; die Uhr übersteht Drehen und beginnt mit jeder Runde von vorn.
    var round by rememberSaveable { mutableIntStateOf(0) }
    val clock = rememberSaveable(round) { mutableLongStateOf(frozenAtMs ?: 0L) }
    var hidden by remember { mutableStateOf(false) }
    if (frozenAtMs == null) {
        // Im Takt der Bilder bis kurz nach dem Ende; ein Bild zählt höchstens MAX_FRAME_MS (im Hintergrund kommen keine Bilder, danach
        // geht es dort weiter, wo es stand). Im Hintergrund hält sie an.
        LaunchedEffect(round, hidden) {
            if (hidden) return@LaunchedEffect
            var last = withInfiniteAnimationFrameMillis { it }
            while (clock.longValue < total + DEMO_SETTLE_MS) {
                withInfiniteAnimationFrameMillis { now ->
                    clock.longValue += (now - last).coerceIn(0L, MAX_FRAME_MS)
                    last = now
                }
            }
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { hidden = true }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { hidden = false }
    val index by remember(demo, clock) { derivedStateOf { demo.indexAt(clock.longValue) } }
    val ended by remember(demo, clock) { derivedStateOf { clock.longValue >= total } }

    val endWord = stringResource(R.string.einf_end_word)
    val endLine = stringResource(R.string.einf_end_line)
    val line = if (ended) endLine else demo.lineAt(index)
    val word = if (ended) endWord else phaseWord(demo.steps[index].phase.type)
    val announcement = if (ended) stringResource(R.string.einf_end_spoken) else line

    DemoSound(demo, figureRhythm, index, ended || frozenAtMs != null || hidden, round, cues, voiced, soundOutput)
    val say by rememberUpdatedState(actions.onLine)
    LaunchedEffect(line, round, voiced, ended) {
        if (voiced && !ended && frozenAtMs == null) say(line)
    }

    val pane = stringResource(R.string.einf_pane, name)
    Box(
        modifier
            .fillMaxSize()
            .background(AtemColors.Black)
            .windowInsetsPadding(FlowInsets)
            .semantics { paneTitle = pane },
    ) {
        Column(Modifier.fillMaxSize().widthIn(max = AtemDimens.ContentMaxWidth).align(Alignment.TopCenter)) {
            // Zone A wie der Kopf des Ablaufs: ✕ statt Verkleinern, der Name in der Mitte.
            Row(
                Modifier.fillMaxWidth().heightIn(min = AtemDimens.HeaderHeight).padding(horizontal = AtemSpace.Tight),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AtemIconButton(icon = AtemIcons.Close, contentDescription = stringResource(R.string.einf_close), onClick = actions.onClose)
                CenteredMarqueeTitle(
                    AnnotatedString(name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AtemColors.Text2,
                    modifier = Modifier.weight(1f).padding(horizontal = AtemSpace.Inner).semantics { heading() },
                )
                Spacer(Modifier.size(AtemDimens.MinTouchTarget))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val viewport = maxHeight
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                    FormAndWords(
                        viewport = viewport,
                        reserve = null,
                        place = 0,
                        form = {
                            Box(Modifier.widthIn(max = AtemDimens.FormStageMaxWidth), contentAlignment = Alignment.Center) {
                                DemoFigure(style, figureRhythm, curve, { clock.longValue }, index, ended, reduced)
                            }
                        },
                        words = { DemoWords(word, line, demo, endLine, reduced) },
                    )
                }
            }
            // Zone D: Platz für „Mitatmen“ und „Noch einmal zeigen“ von Anfang an (ein unsichtbarer Platzhalter, LAYOUT „Nichts springt“).
            Box(Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge), contentAlignment = Alignment.BottomCenter) {
                EndButtons(enabled = false, onBreathe = {}, onAgain = {}, modifier = Modifier.alpha(0f).clearAndSetSemantics {}) // Abweichung A11Y-02: nur Platzhalter der Höhe, ohne Semantik
                if (ended) {
                    EndButtons(
                        enabled = true,
                        onBreathe = actions.onBreathe,
                        onAgain = {
                            round++
                        },
                    )
                }
            }
            // Zone E: „Überspringen“ an der Stelle von „Beenden“; nach dem Atemzug steht dort nichts (die Knöpfe sagen es).
            Box(Modifier.fillMaxWidth().heightIn(min = AtemDimens.MinTouchTarget).padding(bottom = AtemSpace.Inner), contentAlignment = Alignment.Center) {
                if (!ended) {
                    val skip = stringResource(R.string.einf_skip_spoken, name)
                    TextLink(stringResource(R.string.einf_skip), onClick = actions.onBreathe, modifier = Modifier.semantics { contentDescription = skip })
                }
            }
        }
        // Eine Live-Region je neuer Zeile (Leitplanke 6): TalkBack sagt sie einmal an, die Worte selbst sind keine.
        Box(
            Modifier
                .size(AtemDimens.BorderThin)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = announcement
                },
        )
    }
}

/** Die Knöpfe nach dem Atemzug: „Mitatmen“ (Glut, die eine Hauptaktion) und „Noch einmal zeigen“, gleich groß untereinander. */
@Composable
private fun EndButtons(enabled: Boolean, onBreathe: () -> Unit, onAgain: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        PrimaryButton(stringResource(R.string.einf_breathe), onClick = onBreathe, full = true, icon = AtemIcons.Play, enabled = enabled)
        SecondaryButton(stringResource(R.string.einf_again), onClick = onAgain, full = true, icon = AtemIcons.Again, enabled = enabled)
    }
}

/**
 * Phasenwort und Zeile wie beim Atmen (`displayLarge`, `bodyLarge`), darunter leise das Tempo. Die Zeile hält die Höhe der längsten
 * Zeile ([ExerciseDemo.lines], unsichtbare Platzhalter): Die Figur darüber springt nicht, wenn eine Zeile umbricht.
 */
@Composable
private fun DemoWords(word: String, line: String, demo: ExerciseDemo, endLine: String, reduced: Boolean) {
    val spec: FiniteAnimationSpec<Float> = if (reduced) snap() else AtemMotion.word()
    MiddleColumn {
        Crossfade(word, modifier = Modifier.fillMaxWidth(), animationSpec = spec, label = "demoWord") { shown ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Text(shown, style = MaterialTheme.typography.displayLarge, color = AtemColors.Text, textAlign = TextAlign.Center)
            }
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            (demo.lines + endLine).forEach { text ->
                Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().alpha(0f).clearAndSetSemantics {}) // Abweichung A11Y-02: Platzhalter der Höhe
            }
            Crossfade(line, modifier = Modifier.fillMaxWidth(), animationSpec = spec, label = "demoLine") { shown ->
                Text(shown, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
        val tempo = when {
            demo.slowdown >= ExerciseDemo.HALF_SPEED -> R.string.einf_tempo_half
            demo.slowdown > 1f -> R.string.einf_tempo_slower
            else -> R.string.einf_tempo_same
        }
        // Bricht an seinem Punkt um, nie „halbes | Tempo“ (TEXT-10).
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            DotText(stringResource(tempo), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Die Atemfigur der Einführung: Sie rechnet ihren Zustand erst beim Zeichnen aus der Uhr ([BreathForm] mit Lambda, keine Komposition je
 * Bild). Die Kurve mit Stift zeichnet nur den Atemzug ([curve]) und zählt ihre Lage darin; die anderen Figuren ruhen nach dem Ende im
 * letzten Füllstand ([ExerciseDemo.rhythm] mit Ruhe). Reduziert steht je Schritt ein Bild, der Wechsel blendet über.
 */
@Composable
private fun DemoFigure(style: BreathFormStyle, rhythm: BreathRhythm, curve: BreathRhythm, millis: () -> Long, index: Int, ended: Boolean, reduced: Boolean) {
    if (reduced) {
        val shown = if (ended) rhythm.steps.lastIndex else index
        Crossfade(shown, animationSpec = tween(AtemMotion.CalmFade), label = "demoStanding") { i ->
            val step = rhythm.steps[i]
            val standing = PhaseAnchor(step.type, step.level.from, step.level.to, durationMs = step.millis).standingFormState()
            BreathForm(style, standing, Modifier.testTag(DEMO_FIGURE_TAG), rhythm = curve)
        }
        return
    }
    val cycle = curve.cycleMillis
    BreathForm(
        style,
        {
            val ms = millis()
            val state = rhythm.formStateAt(ms)
            if (cycle > 0L) state.copy(cycleProgress = (ms.coerceAtMost(cycle - 1).toFloat() / cycle)) else state
        },
        Modifier.testTag(DEMO_FIGURE_TAG),
        rhythm = curve,
    )
}

/**
 * Ton der Einführung: je Schritt der Klang aus „Führen mit“ ([cues]: Wechselton oder Dauerton, wie die Vorschau im Editor). Still mit
 * Stimme ([voiced], sie sagt die Zeilen), bei „Aus“, nach dem Atemzug und solange [silent].
 */
@Composable
private fun DemoSound(
    demo: ExerciseDemo,
    rhythm: BreathRhythm,
    index: Int,
    silent: Boolean,
    round: Int,
    cues: CueSettings,
    voiced: Boolean,
    output: (Context) -> PreviewSoundOutput,
) {
    val context = LocalContext.current.applicationContext
    val player = remember { PreviewCuePlayer(output(context)) }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(cues) { player.updateSettings(cues) }
    LaunchedEffect(index, silent, round, voiced, cues.soundMode) {
        if (silent || voiced || cues.soundMode == SoundMode.OFF) {
            player.stop()
            return@LaunchedEffect
        }
        val step = rhythm.steps[index]
        player.onPhase(PhaseAudio(step.type, demo.millisAt(index), open = false, level = step.level, next = rhythm.steps.getOrNull(index + 1)?.level))
    }
}

/** So lange läuft die Uhr nach dem Atemzug weiter: Das Licht der ruhenden Figur klingt aus, dann steht sie (kein Bild-Takt mehr). */
private const val DEMO_SETTLE_MS = 4_000L

/** Höchstens so viel zählt ein Bild der Uhr (ms). */
private const val MAX_FRAME_MS = 100L
