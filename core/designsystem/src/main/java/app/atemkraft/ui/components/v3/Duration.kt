package app.atemkraft.ui.components.v3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.MEDITATION_MAX_MINUTES
import app.atemkraft.domain.MEDITATION_MIN_MINUTES
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemNumbers
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.TapLight
import app.atemkraft.ui.theme.v3.tabularFigures
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/** Raster des Lineals: 1 und dann je 5 Minuten bis 60 (Ziehen und Tippen rasten hier ein). */
private val RULER_SNAPS: List<Int> = listOf(MEDITATION_MIN_MINUTES) + (RULER_STEP..RULER_MAX step RULER_STEP)

/** Beschriftete Marken (Tafel RN-23: 1 · 15 · 30 · 45 · 60); hier gibt die Raste einen kräftigeren Impuls. */
private val RULER_LABELS: List<Int> = listOf(MEDITATION_MIN_MINUTES, 15, 30, 45, RULER_MAX)

/** Ende des Lineals. Keine Grenze der Dauer: Mit + geht es darüber hinaus, der Griff bleibt dann am Ende. */
private const val RULER_MAX = 60

private const val RULER_STEP = 5

/**
 * Dauer der Stille (Tafel RN-23 `.ns-wert` und `.ns-lreihe`): − und + gehen minutenweise (Namen mit
 * dem Ziel, „Eine Minute weniger, auf 19 Minuten“; an den Grenzen gesperrt), dazwischen die große
 * Zahl [AtemNumbers.Large] (Regular, gleich breite Ziffern, TYPO-04) mit „Minuten“ (nach − oder + eine höfliche Live-Region; Lineal und Umschalter
 * sagen sich selbst an); darunter das [MinuteRuler] und der Umschalter „∞ offen“. Offen ([open]) zeigt
 * die Mitte „∞“ und „offen, zählt hoch“, ± und Lineal sind leise, ± sagen warum. Passt der Umschalter nicht neben ein Lineal von [AtemDimens.RulerMinWidth] (große
 * Schrift), steht er darunter. [onSnap] meldet jede Raste des Lineals (Haptik, `major` an einer
 * beschrifteten Marke).
 */
@Composable
fun DurationChooser(
    minutes: Int,
    open: Boolean,
    onMinutes: (Int) -> Unit,
    onOpen: (Boolean) -> Unit,
    name: String,
    modifier: Modifier = Modifier,
    onSnap: (major: Boolean) -> Unit = {},
) {
    val value = minutes.coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES)
    val spoken = pluralStringResource(R.plurals.v3_minutes_spoken, value, value)
    // Eine Ansage je Tipp (A11Y-04): Die Mitte sagt ihren Wert nur nach − oder + an. Das Lineal sagt
    // ihn als Schieberegler selbst, „∞ offen“ seinen Zustand – dort schweigt die Mitte.
    var fromStep by remember { mutableStateOf(false) }
    val step: (Int) -> Unit = {
        fromStep = true
        onMinutes(it)
    }
    val slide: (Int) -> Unit = {
        fromStep = false
        onMinutes(it)
    }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
        // Die Mitte bekommt höchstens, was neben + noch bleibt (die Reihe misst − zuerst): Die Knöpfe
        // behalten ihre 48 dp, die Mitte bricht um.
        val center = Modifier.widthIn(min = AtemDimens.DurationValueWidth).layout { measurable, constraints ->
            val side = (AtemDimens.MinTouchTarget + AtemSpace.Row).roundToPx()
            val max = (constraints.maxWidth - side).coerceAtLeast(0)
            val placeable = measurable.measure(constraints.copy(minWidth = minOf(constraints.minWidth, max), maxWidth = max))
            layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row, Alignment.CenterHorizontally)) {
            val less = value - 1
            StepButton(
                icon = AtemIcons.Minus,
                contentDescription = when {
                    open -> stringResource(R.string.v3_less_open)
                    less < MEDITATION_MIN_MINUTES -> pluralStringResource(R.plurals.v3_less_limit, value, value)
                    else -> pluralStringResource(R.plurals.v3_less_minute, less, less)
                },
                onClick = { step(less) }.takeIf { !open && less >= MEDITATION_MIN_MINUTES },
            )
            Column(
                center.semantics(mergeDescendants = true) { if (fromStep) liveRegion = LiveRegionMode.Polite },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (open) stringResource(R.string.v3_open_sign) else value.toString(),
                    style = AtemNumbers.Large,
                    color = AtemColors.Text,
                    textAlign = TextAlign.Center,
                )
                Text(
                    if (open) stringResource(R.string.v3_open_counts) else pluralStringResource(R.plurals.v3_minutes_unit, value),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AtemColors.Text2,
                    textAlign = TextAlign.Center,
                )
            }
            val more = value + 1
            StepButton(
                icon = AtemIcons.Plus,
                contentDescription = when {
                    open -> stringResource(R.string.v3_more_open)
                    more > MEDITATION_MAX_MINUTES -> pluralStringResource(R.plurals.v3_more_limit, value, value)
                    else -> pluralStringResource(R.plurals.v3_more_minute, more, more)
                },
                onClick = { step(more) }.takeIf { !open && more <= MEDITATION_MAX_MINUTES },
            )
        }
        RulerRow(
            ruler = { MinuteRuler(value, slide, name = name, valueSpoken = spoken, enabled = !open, onSnap = onSnap) },
            toggle = {
                val toggleName = stringResource(R.string.v3_open_toggle_spoken)
                val state = stringResource(if (open) R.string.v3_on else R.string.v3_off)
                ChoicePill(
                    text = stringResource(R.string.v3_open_toggle),
                    selected = open,
                    interactionModifier = Modifier
                        .toggleable(value = open, role = Role.Switch) {
                            fromStep = false
                            onOpen(it)
                        }
                        .semantics {
                            contentDescription = toggleName
                            stateDescription = state
                        },
                )
            },
        )
    }
}

/**
 * Lineal und „∞ offen“ nebeneinander (Umschalter oben bündig), sonst untereinander, der Umschalter mittig. Der Abstand ist
 * [AtemSpace.Row]: So stehen beide auf 360 dp bis Schrift 1,3 nebeneinander, und „Stille einrichten“ scrollt nicht (LAYOUT-08).
 */
@Composable
private fun RulerRow(ruler: @Composable () -> Unit, toggle: @Composable () -> Unit) {
    Layout(contents = listOf(ruler, toggle), modifier = Modifier.fillMaxWidth()) { (rulerPart, togglePart), constraints ->
        val width = constraints.maxWidth
        val gap = AtemSpace.Row.roundToPx()
        val t = togglePart.first().measure(Constraints(maxWidth = width))
        if (width - t.width - gap >= AtemDimens.RulerMinWidth.roundToPx()) {
            val r = rulerPart.first().measure(Constraints.fixedWidth(width - t.width - gap))
            layout(width, maxOf(r.height, t.height)) {
                r.placeRelative(0, 0)
                t.placeRelative(width - t.width, 0)
            }
        } else {
            val r = rulerPart.first().measure(Constraints.fixedWidth(width))
            layout(width, r.height + gap + t.height) {
                r.placeRelative(0, 0)
                t.placeRelative((width - t.width) / 2, r.height + gap)
            }
        }
    }
}

/**
 * Dauer-Lineal 1–60 min, keine Grenze der Dauer (Tafel RN-23 `.ns-lineal`): Spur [AtemColors.Line], der Anteil bis zum Wert
 * und der Griff in Glut, Striche je 5 min, beschriftet bei 1, 15, 30, 45, 60 ([AtemColors.Text3],
 * `bodyMedium` mit gleich breiten Ziffern). Ziehen und Tippen rasten je 5 min (1 → 5 → 10 …); jede Raste meldet [onSnap]
 * (`major` an einer beschrifteten Marke). Waagrechtes Ziehen nimmt das Lineal selbst, senkrecht
 * scrollt die Seite. Die Zeile ist 48 dp hoch, die Beschriftung darunter wächst mit der Schrift.
 *
 * TalkBack: ein Schieberegler [name] mit Wert [valueSpoken] (Bereich 1–60, Schritt 1 min, Aktion
 * „Wert setzen“). Mit [enabled] false (∞ offen) ist das Lineal leise: Anteil und Griff in
 * [AtemColors.Text3], nicht bedienbar, für TalkBack „deaktiviert“.
 */
@Composable
fun MinuteRuler(
    minutes: Int,
    onMinutes: (Int) -> Unit,
    name: String,
    valueSpoken: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSnap: (major: Boolean) -> Unit = {},
) {
    val density = LocalDensity.current
    val style = MaterialTheme.typography.bodyMedium.tabularFigures()
    val measurer = rememberTextMeasurer()
    val labels = remember(measurer, style, density) { RULER_LABELS.map { it to measurer.measure(it.toString(), style) } }
    val labelHeight = labels.maxOf { it.second.size.height }
    val inset = maxOf(with(density) { AtemDimens.RulerInset.toPx() }, labels.maxOf { it.second.size.width } / 2f)
    val height = with(density) { AtemDimens.MinTouchTarget + AtemSpace.Tight + labelHeight.toDp() }
    val currentOnMinutes by rememberUpdatedState(onMinutes)
    val currentOnSnap by rememberUpdatedState(onSnap)
    // Zuletzt gemeldeter Wert: Während eines Zugs kommt der neue Wert erst mit der nächsten Komposition zurück.
    var sent by remember { mutableIntStateOf(minutes) }
    SideEffect { sent = minutes }
    val pick: (Float, Float) -> Unit = { x, width ->
        val usable = (width - 2 * inset).coerceAtLeast(1f)
        val raw = MEDITATION_MIN_MINUTES + ((x - inset) / usable).coerceIn(0f, 1f) * (RULER_MAX - MEDITATION_MIN_MINUTES)
        val snapped = RULER_SNAPS.minBy { abs(it - raw) }
        if (snapped != sent) {
            sent = snapped
            currentOnMinutes(snapped)
            currentOnSnap(snapped in RULER_LABELS)
        }
    }
    val gestures = if (enabled) {
        Modifier
            .pointerInput(inset) { detectTapGestures { pick(it.x, size.width.toFloat()) } }
            .pointerInput(inset) {
                detectHorizontalDragGestures(onDragStart = { pick(it.x, size.width.toFloat()) }) { change, _ ->
                    change.consume()
                    pick(change.position.x, size.width.toFloat())
                }
            }
    } else {
        Modifier
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                contentDescription = name
                stateDescription = valueSpoken
                progressBarRangeInfo = ProgressBarRangeInfo(
                    minutes.coerceAtMost(RULER_MAX).toFloat(),
                    MEDITATION_MIN_MINUTES.toFloat()..RULER_MAX.toFloat(),
                    steps = RULER_MAX - MEDITATION_MIN_MINUTES - 1,
                )
                if (enabled) {
                    setProgress { target ->
                        val v = target.roundToInt().coerceIn(MEDITATION_MIN_MINUTES, RULER_MAX)
                        if (v != minutes) currentOnMinutes(v)
                        true
                    }
                } else {
                    disabled()
                }
            }
            .then(gestures),
    ) {
        val y = AtemDimens.MinTouchTarget.toPx() / 2
        val usable = size.width - 2 * inset
        fun xOf(m: Int) = inset + usable * (m - MEDITATION_MIN_MINUTES) / (RULER_MAX - MEDITATION_MIN_MINUTES)
        val accent = if (enabled) AtemColors.Ember else AtemColors.Text3
        val track = AtemDimens.RulerTrack.toPx()
        val at = xOf(minutes.coerceIn(MEDITATION_MIN_MINUTES, RULER_MAX))
        drawLine(AtemColors.Line, Offset(inset, y), Offset(size.width - inset, y), track, StrokeCap.Round)
        drawLine(accent, Offset(inset, y), Offset(at, y), track, StrokeCap.Round)
        RULER_SNAPS.forEach { m ->
            val half = (if (m in RULER_LABELS) AtemDimens.RulerTickMajor else AtemDimens.RulerTickMinor).toPx() / 2
            drawLine(AtemColors.Text3, Offset(xOf(m), y - half), Offset(xOf(m), y + half), AtemDimens.RulerTickStroke.toPx())
        }
        val top = AtemDimens.MinTouchTarget.toPx() + AtemSpace.Tight.toPx()
        labels.forEach { (m, layout) -> drawText(layout, color = AtemColors.Text3, topLeft = Offset(xOf(m) - layout.size.width / 2f, top)) }
        drawCircle(accent, AtemDimens.RulerThumbRadius.toPx(), Offset(at, y))
    }
}

/**
 * Kleiner Stepper (Tafel RN-24 `.kv-step`): − · Wert · +, je 48 dp ohne Ring (Entscheid 2026-12-05), der Wert `bodyLarge` mit gleich
 * breiten Ziffern (TYPO-04: Er springt beim Tippen nicht in der Breite) mindestens [AtemDimens.StepperValueWidth] breit als höfliche Live-Region. [lessLabel]/[moreLabel]
 * nennen das Ziel („Eine Minute mehr, auf 4 Minuten“); null bei [onLess]/[onMore] sperrt den Knopf
 * (an der Grenze, Name dann etwa „Weniger, schon aus“). [valueSpoken] ist der Wert zum Sprechen mit
 * ausgeschriebener Einheit („3 Minuten“, A11Y-06). Mit [announce] = false spricht der Wert nicht von selbst
 * (mehrere Stepper in einem Blatt: nur der zuletzt bediente sagt sich an, eine Ansage je Tipp, A11Y-04).
 */
@Composable
fun Stepper(
    value: String,
    lessLabel: String,
    moreLabel: String,
    onLess: (() -> Unit)?,
    onMore: (() -> Unit)?,
    modifier: Modifier = Modifier,
    valueSpoken: String = value,
    announce: Boolean = true,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        StepButton(AtemIcons.Minus, lessLabel, onLess)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge.tabularFigures(),
            color = AtemColors.Text,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(min = AtemDimens.StepperValueWidth)
                .semantics {
                    if (announce) liveRegion = LiveRegionMode.Polite
                    contentDescription = valueSpoken
                },
        )
        StepButton(AtemIcons.Plus, moreLabel, onMore)
    }
}

/**
 * − oder + (Tafel `.ns-pm`): 48 dp, nur das Zeichen in [AtemColors.Text] – ohne Ring (Entscheid des Eigentümers 2026-12-05:
 * „Plus/Minus ohne Ring“; das Zeichen hat ≥ 3:1); Halten zählt weiter (lange Dauern ohne 60 Tipps); gesperrt ([onClick] null) Symbol [AtemColors.Text3], deaktiviert.
 */
@Composable
private fun StepButton(icon: ImageVector, contentDescription: String, onClick: (() -> Unit)?) {
    val enabled = onClick != null
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val currentOnClick by rememberUpdatedState(onClick)
    // Hat das Halten schon gezählt, zählt das Loslassen nicht noch einmal.
    var repeated by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        repeated = false
        if (!pressed) return@LaunchedEffect
        delay(REPEAT_AFTER_MS)
        var count = 0
        while (true) {
            val step = currentOnClick ?: break
            repeated = true
            step()
            delay(if (++count < REPEAT_FAST_FROM) REPEAT_MS else REPEAT_FAST_MS)
        }
    }
    Box(
        modifier = Modifier
            .size(AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .clickable(interactionSource = interactions, indication = TapLight.Soft, enabled = enabled, role = Role.Button) {
                if (!repeated) onClick?.invoke()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = if (enabled) AtemColors.Text else AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconDefault))
    }
}

/** Halten auf − oder +: nach dieser Zeit zählt es weiter, erst langsam, dann schneller (60 min in rund 5 s). */
private const val REPEAT_AFTER_MS = 450L
private const val REPEAT_MS = 140L
private const val REPEAT_FAST_MS = 60L
private const val REPEAT_FAST_FROM = 8
