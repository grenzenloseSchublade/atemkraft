package app.atemkraft.ui.ablauf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.feature.ablauf.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.FlowTileShape
import app.atemkraft.ui.theme.v3.tabularFigures

/**
 * Mini-Leiste der laufenden Übung (RN-22): unten über dem Raum und jeder Seite, nie über einem
 * Vollbild. Vorn die Form als Ausschnitt mit Name und „noch 6 min · danach Stille“ (in der Stille
 * „Stille · noch 12 min“, offen „seit 7 min“, RN-25 #4) – Tippen oder
 * Hochwischen öffnet das Vollbild –, dann Pause bzw. Weiter als Knopf mit wechselndem Namen und ✕ „Übung beenden“ (wie
 * „Beenden“). Ist die Übung minimiert zu Ende gegangen, bietet sie „Zu Ende · Wie ist dir jetzt? ›“
 * an; Nachspüren öffnet sich nicht von selbst (NF3), ✕ schließt, der Eintrag bleibt ohne Befinden.
 * Im offenen Halten (RN-20) steht „wartet auf dich“ und statt Pause ein „Weiter“ ([onContinue]), wie
 * in der Benachrichtigung. Passt ein langes Wort im Namen nicht neben die Knöpfe, stehen die Knöpfe
 * darunter (LAYOUT-03). Die eine Live-Region des minimierten Ablaufs sagt jeden Wechsel einmal an
 * („Stille verkleinert …“, „… ist zu Ende. Der Eintrag steht im Logbuch.“, A11Y-04).
 */
@Composable
fun MiniFlowBar(
    state: AblaufUiState,
    anchor: () -> PhaseAnchor,
    onOpen: () -> Unit,
    onTogglePause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    onContinue: () -> Unit = {},
) {
    if (state.stage == Stage.HIDDEN) return
    val ended = state.stage == Stage.ENDED
    val name = miniTitle(state)
    val status = flowStatusLine(state)
    // Offene Stille (∞): kein „noch“, sondern die Zeit seit Beginn ([AblaufUiState.minutesLeft] zählt dann hoch).
    val since = state.stage == Stage.SILENCE && state.silenceOpen
    // In der ersten Minute nicht „seit 0 min“ (wie „Wo bin ich?“: „seit unter 1 min“).
    val under = state.minutesLeft == 0
    val meta = when {
        ended -> stringResource(R.string.ablauf_mini_end_ask)
        state.stage == Stage.COUNTDOWN -> stringResource(R.string.ablauf_mini_soon)
        state.waiting -> stringResource(R.string.ablauf_mini_waiting)
        since && state.paused && under -> stringResource(R.string.ablauf_mini_paused_since_under)
        since && state.paused -> stringResource(R.string.ablauf_mini_paused_since, state.minutesLeft)
        since && under -> stringResource(R.string.ablauf_mini_since_under)
        since -> stringResource(R.string.ablauf_mini_since, state.minutesLeft)
        state.paused -> stringResource(R.string.ablauf_mini_paused, state.minutesLeft)
        state.silenceNext -> stringResource(R.string.ablauf_mini_left_silence, state.minutesLeft)
        else -> stringResource(R.string.ablauf_mini_left, state.minutesLeft)
    }
    val openSpoken = if (ended) stringResource(R.string.ablauf_mini_end_open, name) else stringResource(R.string.ablauf_mini_open, name, meta)
    val threshold = with(LocalDensity.current) { AtemDimens.SwipeThreshold.toPx() }
    val withForm = LocalDensity.current.fontScale < LARGE_FONT
    Layout(
        content = {
            Row(
                Modifier
                    .heightIn(min = AtemDimens.MiniBarOpenHeight)
                    .pointerInput(onOpen) {
                        var pulled = 0f
                        detectVerticalDragGestures(onDragStart = { pulled = 0f }, onDragEnd = { if (-pulled >= threshold) onOpen() }) { _, dy -> pulled += dy }
                    }
                    .clickable(onClick = onOpen, role = Role.Button)
                    .semantics { contentDescription = openSpoken },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
            ) {
                if (withForm) {
                    val shown = if (ended) PhaseAnchor.standing(0f) else anchor()
                    BreathForm(state.formStyle, shown, Modifier.alpha(if (state.paused) AtemAlpha.FormPaused else 1f), size = BreathFormSize.EXCERPT)
                }
                Column(Modifier.weight(1f)) {
                    Text(if (ended) stringResource(R.string.ablauf_mini_end) else name, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
                    Text(meta, style = MaterialTheme.typography.bodyMedium.tabularFigures(), color = AtemColors.Text2)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (status != null) {
                    // Ansage bei jedem Wechsel (ein Punkt, ohne Fläche); sichtbar steht der Satz im Raum.
                    Box(
                        Modifier.size(AtemDimens.BorderThin).semantics {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = status
                        },
                    )
                }
                if (state.waiting) {
                    AtemIconButton(icon = AtemIcons.Play, contentDescription = stringResource(R.string.ablauf_resume), onClick = onContinue, tint = AtemColors.Ember)
                } else if (!ended && state.stage != Stage.COUNTDOWN) {
                    // Ein Knopf mit wechselndem Namen („Pause“, „Weiter“) statt eines Schalters „Pause, an“: Er sagt, was ein Tipp tut.
                    AtemIconButton(
                        icon = if (state.paused) AtemIcons.Play else AtemIcons.Pause,
                        contentDescription = stringResource(if (state.paused) R.string.ablauf_resume else R.string.ablauf_pause),
                        onClick = onTogglePause,
                        tint = if (state.paused) AtemColors.Ember else AtemColors.Text,
                    )
                }
                AtemIconButton(
                    icon = AtemIcons.Close,
                    contentDescription = stringResource(
                        when {
                            ended -> R.string.ablauf_mini_end_close
                            state.stage == Stage.SILENCE -> R.string.ablauf_mini_stop_silence
                            else -> R.string.ablauf_stop_spoken
                        },
                    ),
                    onClick = onStop,
                    tint = AtemColors.Text,
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = AtemDimens.ContentMaxWidth)
            .padding(start = AtemDimens.ListGap, end = AtemDimens.ListGap, bottom = AtemDimens.GapSmall)
            .heightIn(min = AtemDimens.MiniBarHeight)
            .background(AtemColors.Surface2, FlowTileShape)
            .border(AtemDimens.BorderThin, AtemColors.Line, FlowTileShape)
            .semantics { isTraversalGroup = true }
            .padding(start = AtemDimens.GapSmall, end = AtemDimens.GapTiny),
    ) { measurables, constraints ->
        val (open, buttons) = measurables
        val width = constraints.maxWidth
        val buttonsPlaced = buttons.measure(Constraints(maxWidth = width))
        val beside = width - buttonsPlaced.width
        val stacked = open.minIntrinsicWidth(Constraints.Infinity) > beside
        val openPlaced = open.measure(Constraints(maxWidth = if (stacked) width else beside))
        val height = if (stacked) openPlaced.height + buttonsPlaced.height else maxOf(openPlaced.height, buttonsPlaced.height, constraints.minHeight)
        layout(width, height) {
            if (stacked) {
                openPlaced.placeRelative(0, 0)
                buttonsPlaced.placeRelative(width - buttonsPlaced.width, openPlaced.height)
            } else {
                openPlaced.placeRelative(0, (height - openPlaced.height) / 2)
                buttonsPlaced.placeRelative(width - buttonsPlaced.width, (height - buttonsPlaced.height) / 2)
            }
        }
    }
}
