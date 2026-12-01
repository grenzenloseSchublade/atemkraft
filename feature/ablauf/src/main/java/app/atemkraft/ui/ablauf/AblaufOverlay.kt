package app.atemkraft.ui.ablauf

import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.feature.ablauf.R
import app.atemkraft.playback.engine.Position
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIconToggle
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.FlowTile
import app.atemkraft.ui.components.v3.GuidanceStatusRow
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.TutMirGutToggle
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemShapes
import kotlinx.coroutines.CancellationException

/** Was das Vollbild auslöst; jede Geste hat hier ihren Knopf (N5). */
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
)

/**
 * Vollbild einer Sitzung (Seitentyp „Vollbild-Ablauf“, Anatomie RN-45): Grund Schwarz, Zonen A Kopf
 * (Minimieren · Name · Ton), B Mitte (Form, Phasenwort, Hinweis), C Führung (nur Anzeige), D drei
 * Kacheln, E „Beenden“ – an derselben Stelle in jedem laufenden Zustand. Darunter ist die App inert
 * (die Schale legt das Vollbild darüber). Zurück: im Countdown Abbrechen ohne Eintrag, im Lauf
 * minimieren (Predictive Back: das Vollbild schrumpft mit dem Finger), am Ende zurück in den Raum.
 * Die eine Live-Region sagt, was [announcement] meldet (gedrosselt im ViewModel).
 */
@Composable
fun AblaufOverlay(
    state: AblaufUiState,
    form: () -> BreathFormState,
    announcement: Announcement?,
    actions: AblaufActions,
    modifier: Modifier = Modifier,
) {
    var shrink by remember { mutableFloatStateOf(0f) }
    when (state.stage) {
        Stage.COUNTDOWN -> BackHandler(onBack = actions.onStop)

        Stage.ENDED -> BackHandler(onBack = actions.onStop)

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
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer {
                val scale = 1f - shrink * PREDICTIVE_SHRINK
                scaleX = scale // Abweichung LAYOUT-04: Predictive Back schrumpft das ganze Vollbild zur Mini-Leiste, kein Bedienelement
                scaleY = scale // Abweichung LAYOUT-04: wie scaleX
            }
            .background(AtemColors.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .semantics { paneTitle = pane },
    ) {
        Column(Modifier.fillMaxSize().widthIn(max = AtemDimens.ContentMaxWidth).align(Alignment.TopCenter)) {
            when (state.stage) {
                Stage.ENDED -> EndContent(state, actions)
                Stage.HIDDEN -> Unit
                else -> RunningContent(state, form, actions)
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

/** So weit schrumpft das Vollbild, wenn Zurück ganz gezogen ist (Predictive Back, Ziel Mini-Leiste). */
private const val PREDICTIVE_SHRINK = 0.1f

/** Countdown, Atmen, Pause und Stille: dieselben Zonen A bis E (RN-45). */
@Composable
private fun ColumnScope.RunningContent(state: AblaufUiState, form: () -> BreathFormState, actions: AblaufActions) {
    FlowHeader(state, actions)
    // Zone B: Tippen = Pause (im Countdown: sofort beginnen), lang drücken = „Wo bin ich?“; dieselben Wege als Kacheln.
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .pointerInput(state.stage) {
                detectTapGestures(
                    onTap = { if (state.stage == Stage.COUNTDOWN) actions.onSkipCountdown() else actions.onTogglePause() },
                    onLongPress = { if (state.stage != Stage.COUNTDOWN) actions.onWhere() },
                )
            }
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val formAlpha = when {
            state.stage == Stage.COUNTDOWN -> AtemAlpha.FormCountdown
            state.paused -> AtemAlpha.FormPaused
            else -> 1f
        }
        Spacer(Modifier.height(AtemDimens.SectionGap))
        Box(Modifier.fillMaxWidth().alpha(formAlpha), contentAlignment = Alignment.Center) {
            BreathForm(state.formStyle, form(), Modifier.widthIn(max = AtemDimens.FormStageMaxWidth))
        }
        when (state.stage) {
            Stage.COUNTDOWN -> CountdownMiddle(state)
            Stage.SILENCE -> SilenceMiddle(state)
            else -> if (state.paused) PausedMiddle(state, actions) else BreathMiddle(state)
        }
        state.where?.let { WhereLine(it) }
        Spacer(Modifier.height(AtemDimens.SectionGap))
    }
    // Zone C: Führung, nur Anzeige (N3, NF5).
    GuidanceStatusRow(guidanceParts(state), Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding))
    // Zone D: drei Kacheln; im Countdown bleibt ihre Stelle leer (nichts springt).
    Tiles(state, actions)
    // Zone E: Beenden bzw. Abbrechen, immer an derselben Stelle.
    Box(Modifier.fillMaxWidth().heightIn(min = AtemDimens.MinTouchTarget).padding(bottom = AtemDimens.GapSmall), contentAlignment = Alignment.Center) {
        when (state.stage) {
            Stage.COUNTDOWN -> {
                val spoken = stringResource(R.string.ablauf_cancel_spoken)
                TextLink(stringResource(R.string.ablauf_cancel), onClick = actions.onStop, modifier = Modifier.semantics { contentDescription = spoken })
            }

            Stage.BREATH -> {
                val spoken = stringResource(R.string.ablauf_stop_spoken)
                TextLink(stringResource(R.string.ablauf_stop), onClick = actions.onStop, modifier = Modifier.semantics { contentDescription = spoken })
            }

            else -> Unit
        }
    }
}

/** Zone A: Minimieren · Name · Ton (RN-4 `.atm-kopf`). */
@Composable
private fun FlowHeader(state: AblaufUiState, actions: AblaufActions) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = AtemDimens.HeaderHeight).padding(horizontal = AtemDimens.GapTiny),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtemIconButton(
            icon = AtemIcons.Minimize,
            contentDescription = stringResource(if (state.stage == Stage.SILENCE) R.string.ablauf_minimize_silence else R.string.ablauf_minimize),
            onClick = actions.onMinimize,
        )
        Text(
            flowTitle(state),
            style = MaterialTheme.typography.bodyLarge,
            color = AtemColors.Text2,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).padding(horizontal = AtemDimens.GapSmall).semantics { heading() },
        )
        AtemIconToggle(
            checked = !state.muted,
            onCheckedChange = { actions.onMute() },
            icon = if (state.muted) AtemIcons.SoundOff else AtemIcons.Sound,
            contentDescription = stringResource(R.string.ablauf_sound),
        )
    }
}

/** Countdown (RN-18): Zahl, „Gleich geht’s los“, was zuerst kommt; ein Tipp beginnt sofort. */
@Composable
private fun CountdownMiddle(state: AblaufUiState) {
    MiddleColumn {
        val spoken = stringResource(R.string.ablauf_countdown_spoken, state.countdown)
        Text(
            state.countdown.toString(),
            style = MaterialTheme.typography.displayLarge,
            color = AtemColors.Text,
            modifier = Modifier.semantics { contentDescription = spoken },
        )
        Text(stringResource(R.string.ablauf_get_ready), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center)
        firstHint(state)?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center) }
    }
}

/** Atmen (RN-4): Phasenwort groß, Hinweis der Phase, „danach Stille“; keine Sekunden (E-5). */
@Composable
private fun BreathMiddle(state: AblaufUiState) {
    MiddleColumn {
        Text(
            state.phaseLabel ?: phaseWord(state.phase),
            style = MaterialTheme.typography.displayLarge,
            color = AtemColors.Text,
            textAlign = TextAlign.Center,
        )
        if (state.waiting) {
            Text(stringResource(R.string.ablauf_waiting), style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, textAlign = TextAlign.Center)
        }
        state.note?.let { Text(it, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center) }
        if (state.silenceNext) Text(stringResource(R.string.ablauf_then_silence), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
    }
}

/** Pause (RN-45c): „Pausiert“, Zeit, als Nächstes; Schalter „Danach in die Stille“. */
@Composable
private fun PausedMiddle(state: AblaufUiState, actions: AblaufActions) {
    MiddleColumn {
        Text(stringResource(R.string.ablauf_paused), style = MaterialTheme.typography.displaySmall, color = AtemColors.Text, textAlign = TextAlign.Center)
        Text(pausedTime(state), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center)
        nextWord(state.next)?.let { Text(stringResource(R.string.ablauf_next, it), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center) }
    }
    if (state.silenceAllowed) {
        SwitchRow(
            title = stringResource(R.string.ablauf_silence_switch),
            meta = stringResource(R.string.ablauf_silence_switch_meta, state.silenceNextMinutes),
            checked = state.silenceNext,
            onCheckedChange = actions.onSilenceAfter,
            modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.ListGap),
        )
    }
}

/** Stille (RN-45a, RN-25): die Form liegt flach, die Zeit steht groß – Rest oder bei ∞ seit Beginn. */
@Composable
private fun SilenceMiddle(state: AblaufUiState) {
    MiddleColumn {
        if (state.paused) {
            Text(stringResource(R.string.ablauf_paused), style = MaterialTheme.typography.displaySmall, color = AtemColors.Text, textAlign = TextAlign.Center)
        }
        Text(silenceClock(state), style = MaterialTheme.typography.displaySmall, color = AtemColors.Text, textAlign = TextAlign.Center)
        val label = when {
            state.silenceOpen -> R.string.ablauf_since
            state.guidance.gongEnds -> R.string.ablauf_left_gong
            else -> R.string.ablauf_left
        }
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
    }
}

/** „Wo bin ich?“ (RN-19 #wo): Runde, Restzeit, als Nächstes – einige Sekunden lang. */
@Composable
private fun WhereLine(position: Position) {
    val (head, next) = whereLines(position)
    Column(
        Modifier
            .padding(top = AtemDimens.SectionGap, start = AtemDimens.ScreenPadding, end = AtemDimens.ScreenPadding)
            .background(AtemColors.Surface2, AtemShapes.large)
            .border(AtemDimens.BorderThin, AtemColors.Line, AtemShapes.large)
            .padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.ListGap)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(head, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, textAlign = TextAlign.Center)
        next?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center) }
    }
}

@Composable
private fun MiddleColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH).padding(top = AtemDimens.ListGap),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        content = content,
    )
}

/**
 * Zone D (RN-4 `.atm-knoepfe`): Atmen Pause · Wo bin ich? · In die Stille, Pause mit Weiter in Glut,
 * offenes Halten Weiter in Glut, Stille Pause · Wo bin ich? · Beenden „nur hier“. Im Countdown leer.
 */
@Composable
private fun Tiles(state: AblaufUiState, actions: AblaufActions) {
    val frame = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding, vertical = AtemDimens.GapSmall).heightIn(min = AtemDimens.FlowTileHeight)
    if (state.stage == Stage.COUNTDOWN) {
        Spacer(frame)
        return
    }
    val tap = stringResource(R.string.ablauf_gesture_tap)
    val first = when {
        state.waiting -> TileSpec(AtemIcons.Play, stringResource(R.string.ablauf_resume), stringResource(R.string.ablauf_continue_spoken), actions.onContinue, null, primary = true)
        state.paused -> TileSpec(AtemIcons.Play, stringResource(R.string.ablauf_resume), stringResource(R.string.ablauf_resume_spoken), actions.onTogglePause, tap, primary = true)
        else -> TileSpec(AtemIcons.Pause, stringResource(R.string.ablauf_pause), stringResource(R.string.ablauf_pause_spoken), actions.onTogglePause, tap)
    }
    val where = TileSpec(
        AtemIcons.WhereAmI,
        stringResource(R.string.ablauf_where),
        stringResource(if (state.stage == Stage.SILENCE) R.string.ablauf_where_silence_spoken else R.string.ablauf_where_spoken),
        actions.onWhere,
        stringResource(R.string.ablauf_gesture_long),
    )
    val third = if (state.stage == Stage.SILENCE) {
        TileSpec(AtemIcons.Close, stringResource(R.string.ablauf_stop), stringResource(R.string.ablauf_stop_silence_spoken), actions.onStop, stringResource(R.string.ablauf_stop_only_here))
    } else {
        TileSpec(AtemIcons.ToStillness, stringResource(R.string.ablauf_to_silence), stringResource(R.string.ablauf_to_silence_spoken), actions.onToSilence, stringResource(R.string.ablauf_gesture_down))
    }
    val specs = listOf(first, where, third)
    // Nebeneinander; passt „Beenden“ oder „In die Stille“ nicht (große Schrift), untereinander (LAYOUT-03).
    EvenRow(frame, slots = specs.size) {
        specs.forEach { FlowTile(it.icon, it.label, it.spoken, it.onClick, gesture = it.gesture, primary = it.primary) }
    }
}

/** Eine Kachel der Zone D. */
private class TileSpec(
    val icon: ImageVector,
    val label: String,
    val spoken: String,
    val onClick: () -> Unit,
    val gesture: String?,
    val primary: Boolean = false,
)

/** Ab dieser Schriftgröße zeigt die Mini-Leiste die Form nicht: Der Platz gehört dem Namen. */
internal const val LARGE_FONT = 1.5f

/**
 * Nachspüren (RN-5, RN-45b, RN-21 #ende): Kopf Ton · Name · ◉, die ruhende Form, was zu Ende ging
 * (Status), „Wie ist dir jetzt?“ mit den drei Wörtern der Übung (ruhig oder aktivierend), „Vorher: …“
 * nur aus dem laufenden Plan; unten Nochmal und „Zurück in den Raum“. Körperzone und „Anpassen“ folgen
 * in späteren Scheiben (E-9, RN-16).
 */
@Composable
private fun ColumnScope.EndContent(state: AblaufUiState, actions: AblaufActions) {
    val end = state.end ?: return
    Row(
        Modifier.fillMaxWidth().heightIn(min = AtemDimens.HeaderHeight).padding(horizontal = AtemDimens.GapTiny),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtemIconToggle(
            checked = !state.muted,
            onCheckedChange = { actions.onMute() },
            icon = if (state.muted) AtemIcons.SoundOff else AtemIcons.Sound,
            contentDescription = stringResource(R.string.ablauf_sound),
        )
        Text(
            if (state.silenceOnly) stringResource(R.string.ablauf_silence) else state.name,
            style = MaterialTheme.typography.bodyLarge,
            color = AtemColors.Text2,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).padding(horizontal = AtemDimens.GapSmall),
        )
        if (state.markable) TutMirGutToggle(marked = state.marked, onMarkedChange = actions.onMarked) else Spacer(Modifier.size(AtemDimens.MinTouchTarget))
    }
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
    ) {
        BreathForm(state.formStyle, BreathFormState(fraction = 0f, still = state.silenceOnly || end.silenceMs > 0L), size = BreathFormSize.BAND)
        Text(
            endStatus(state),
            style = MaterialTheme.typography.labelMedium,
            color = AtemColors.Text2,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH),
        )
        if (end.options.isNotEmpty() && state.feelingPrompt != FeelingPrompt.OFF) {
            FeelingQuestion(state, end, actions)
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding).padding(bottom = AtemDimens.ListGap),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        val again = stringResource(R.string.ablauf_again_spoken)
        SecondaryButton(
            stringResource(R.string.ablauf_again),
            onClick = actions.onAgain,
            full = true,
            icon = AtemIcons.Again,
            modifier = Modifier.semantics { contentDescription = again },
        )
        PrimaryButton(stringResource(R.string.ablauf_back_room), onClick = actions.onStop, full = true)
        if (end.logged) {
            Text(stringResource(R.string.ablauf_logged), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun FeelingQuestion(state: AblaufUiState, end: EndInfo, actions: AblaufActions) {
    val question = stringResource(R.string.ablauf_end_question)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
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
