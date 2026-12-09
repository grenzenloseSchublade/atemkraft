package app.atemkraft

import android.util.Log
import android.view.Choreographer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.breathRhythm
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.playback.engine.EndingCue
import app.atemkraft.ui.ablauf.FlowBench
import app.atemkraft.ui.components.v3.AimChange
import app.atemkraft.ui.components.v3.AimSwell
import app.atemkraft.ui.components.v3.Announce
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.BreathHub
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.EmberShape
import app.atemkraft.ui.components.v3.HoldLook
import app.atemkraft.ui.components.v3.HoldMove
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.SessionLook
import app.atemkraft.ui.components.v3.SheetClose
import app.atemkraft.ui.components.v3.SheetCloseCause
import app.atemkraft.ui.components.v3.SheetJump
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.WaveCurve
import app.atemkraft.ui.components.v3.WaveRest
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * Prüfstand der Atem-Sitzung (Paket 3, R1 „Ein Atemzug, ein Bild“; nur Debug-Build). Neu gebaut nach dem Eigentümer 2026-12-05
 * („ist nicht erklärend und total überladen“; „Einstellungen öffnen pausiert Session nicht, und die Umsetzung ist anfällig, sie
 * wackelt“): Oben steht in einem Satz, was du prüfst (Abnahme A12, A16, A17), darunter die Wahl der Figur und eine eigene kleine
 * Vorschau, die mit den gewählten Reglern in einer Probe-Übung atmet. Es folgen nur die Regler der gewählten Figur, höchstens fünf,
 * je mit Namen in Laiensprache, einem Satz, was du siehst und worauf du achtest, und der markierten Vorgabe. Darunter für alle
 * Figuren die Übergänge (Zielgerade 3.0, P4: Wechsel des Ziels, Ankündigung, Ziel schwillt an, Halten; P4b: Ton lehnt sich; Vorgabe =
 * Empfehlung, Eigentümer 2026-12-07; seit 2026-12-09 die Bewegung am Haltende). „Alles auf Vorgabe“ setzt zurück. Seltener Gefragtes steht zugeklappt unter „Weitere Vergleiche“, die Führung bei „Beim Atmen dunkel“ und der Zähler
 * verspäteter Bilder ([LateFrames]) unter „Technik“.
 *
 * Öffnen pausiert die Übung (nach dem Countdown, sobald sie atmet); Schließen lässt sie pausiert – „Weiter“ setzt sie mit der Wahl
 * fort. Das Blatt ist immer gleich hoch ([SHEET_SHARE] der Fensterhöhe): Figurwahl und Aufklappen ändern nur den Inhalt, das Blatt
 * federt nicht. Entschieden und deshalb nicht mehr wählbar: Seufzer 0,65/0,8, Gestalt des Haltens, Phasenwort hell/gedämpft
 * ([SessionLook]).
 *
 * Die Wahl liegt nur im Speicher dieses Prozesses (nie gespeichert, nicht in der Sicherung); nach der Wahl werden die übrigen
 * Varianten und dieser Prüfstand gelöscht (Paket 5). Die Release-APK hat ein leeres Gegenstück (`src/release`).
 */
private val chosen = mutableStateOf(SessionLook())

/** Das gewählte Aussehen; die Schale gibt es der Figur ([app.atemkraft.ui.components.v3.LocalSessionLook]). */
internal val benchLook: SessionLook get() = chosen.value

private val darkChosen = MutableStateFlow(DarkGuide())

/** Gewählte Führung bei „Beim Atmen dunkel“ (Paket 4, R2): Haptik und Ton für Halten und Vorankündigung; der Kern liest sie je Phase. */
internal val benchDarkGuide: StateFlow<DarkGuide> = darkChosen.asStateFlow()

/** Zurück zur Vorgabe (Tests: Der Prüfstand gilt für den ganzen Prozess, ein gescheiterter Test darf die folgenden nicht färben). */
internal fun resetBench() {
    chosen.value = SessionLook()
    darkChosen.value = DarkGuide()
    LateFrames.stop()
    LateFrames.reset()
}

/**
 * Zähler verspäteter Bilder (Befund 10, R-PERF „flüssig“): Nach „Zählen“ im Prüfstand meldet sich der Choreographer zu jedem Bild,
 * bis „Anhalten“ oder das Vollbild geht (auch bei geschlossener Schicht); kommt ein Bild später als 1,5 Bildzeiten nach dem vorigen,
 * zählt es als verspätet (bei 120 Hz über 12,5 ms, bei 60 Hz über 25 ms). Die Schwelle steht in STYLEGUIDE R-PERF (unter 1 % je
 * Minute laufender Sitzung). Nur im Debug-Build, nur im Speicher; ab Werk aus, weil ein Rückruf je Bild den Bildtakt selbst wach hält.
 */
private object LateFrames : Choreographer.FrameCallback {
    val frames = mutableIntStateOf(0)
    val late = mutableIntStateOf(0)
    val running = mutableStateOf(false)
    private var lastNs = 0L
    private var frameNs = 1_000_000_000L / 60

    fun start(refreshRate: Float) {
        if (running.value) return
        if (refreshRate > 0f) frameNs = (1_000_000_000L / refreshRate).toLong()
        running.value = true
        lastNs = 0L
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        if (!running.value) return
        running.value = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    fun reset() {
        frames.intValue = 0
        late.intValue = 0
        lastNs = 0L
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (lastNs != 0L) {
            frames.intValue++
            if (frameTimeNanos - lastNs > frameNs * LATE_FACTOR_TENTHS / 10) late.intValue++
        }
        lastNs = frameTimeNanos
        if (running.value) Choreographer.getInstance().postFrameCallback(this)
    }

    /** Verspätet ab 1,5 Bildzeiten (in Zehnteln, ganzzahlig gerechnet). */
    private const val LATE_FACTOR_TENTHS = 15L
}

/**
 * Log-Zeile, wenn eine Schicht schließt (E3, Eigentümer 2026-12-07): Grund und die letzte Geste auf ihr, damit sich am S24 klärt, was
 * „schließt, sobald ich ins Feld drücke“ war, und welches Tempo ein bewusster Wischer hat (Feinwert von `SheetDragVelocity`). Ohne
 * Titel und Inhalt der Schicht (ein Titel kann der Name eines eigenen Musters sein). Nur Debug-Build, mit `adb logcat -s AtemSheet`.
 */
internal val sheetCloseLog: ((SheetClose) -> Unit)? = { close ->
    val cause = when (close.cause) {
        SheetCloseCause.Drag -> "Ziehen"
        SheetCloseCause.Grip -> "Griff"
        SheetCloseCause.CloseButton -> "✕"
        SheetCloseCause.Action -> "Aktion im Blatt"
        SheetCloseCause.ScrimOrBack -> "Tipp daneben oder Zurück"
    }
    Log.d(SHEET_LOG_TAG, "schließt: $cause · letzte Geste ${close.fingerDp.roundToInt()} dp nach unten, ${close.speedDps.roundToInt()} dp/s")
}

/**
 * Log-Zeile, wenn die Höhe einer offenen Schicht zwischen zwei Bildern um mehr als 8 dp springt (Paket M, 2026-12-09): Was trotz
 * des Gleitens noch wackelt, zeigt sich so am Gerät. Ohne Titel und Inhalt; nur Debug-Build, `adb logcat -s AtemSheet`.
 */
internal val sheetJumpLog: ((SheetJump) -> Unit)? = { jump ->
    Log.d(SHEET_LOG_TAG, "springt: Höhe ${jump.fromDp.roundToInt()} → ${jump.toDp.roundToInt()} dp in einem Bild")
}

private const val SHEET_LOG_TAG = "AtemSheet"

/** Eintrag in der Bedienschicht des Vollbilds (Kopf, vor der Führung). */
internal val sessionBench: (@Composable (FlowBench) -> Unit)? = { SessionBenchEntry(it) }

/** Knopf „Prüfstand“ im Kopf des Vollbilds; öffnet das Blatt und pausiert die Übung, solange sie atmet. */
@Composable
private fun SessionBenchEntry(host: FlowBench, modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    var figure by rememberSaveable { mutableStateOf(host.form) }
    var trial by rememberSaveable { mutableStateOf(Trial.RESONANZ) }
    // Gezählt wird nach „Zählen“, solange das Vollbild läuft (der Eintrag steht in seinem Kopf), auch bei geschlossener Schicht.
    DisposableEffect(Unit) { onDispose { LateFrames.stop() } }
    AtemIconButton(
        icon = AtemIcons.Adjust,
        contentDescription = stringResource(R.string.bench_open),
        onClick = {
            figure = host.form
            open = true
        },
        modifier = modifier,
    )
    if (open) {
        // Öffnen pausiert (Eigentümer 2026-12-05); beginnt das Atmen erst nach dem Countdown, pausiert es dann.
        val pause by rememberUpdatedState(host.pause)
        LaunchedEffect(host.breathing) { if (host.breathing) pause() }
        val dark by darkChosen.collectAsState()
        SessionBenchSheet(
            state = BenchState(figure, trial, chosen.value, dark),
            onFigure = { figure = it },
            onTrial = { trial = it },
            onLook = { chosen.value = it },
            onDark = { darkChosen.value = it },
            onDismiss = { open = false },
        )
    }
}

/** Was das Blatt zeigt: Figur und Probe-Übung der Vorschau, das gewählte Aussehen und die Führung bei „Beim Atmen dunkel“. */
internal data class BenchState(val figure: BreathFormStyle, val trial: Trial, val look: SessionLook, val dark: DarkGuide)

/** Probe-Übung der Vorschau im Prüfstand: ruhig (Resonanz), mit langem Halten (4-7-8), mit Nachatmen (Seufzer), mit Stufen (Viloma I). */
internal enum class Trial(val exerciseId: String, val word: Int) {
    RESONANZ("resonanz", R.string.bench_trial_resonance),
    VIER_SIEBEN_ACHT("4-7-8", R.string.bench_trial_478),
    SEUFZER("physiological-sigh", R.string.bench_trial_sigh),
    VILOMA("viloma-ein", R.string.bench_trial_viloma),
}

/**
 * Das Blatt des Prüfstands (siehe Kopf der Datei). Testbar ohne Vollbild: Die Szenen öffnen es direkt mit einem [BenchState],
 * mit [unfolded] auch „Weitere Vergleiche“ und „Technik“. Jede Wahl wirkt sofort auf die Vorschau und, sobald die Übung
 * weiterläuft, auf die Figur der Übung.
 */
@Composable
internal fun SessionBenchSheet(
    state: BenchState,
    onFigure: (BreathFormStyle) -> Unit,
    onTrial: (Trial) -> Unit,
    onLook: (SessionLook) -> Unit,
    onDark: (DarkGuide) -> Unit,
    onDismiss: () -> Unit,
    unfolded: Boolean = false,
) {
    // Immer gleich hoch: Die Schicht wäre sonst so hoch wie ihr Inhalt und federte bei jeder Figur und jedem Aufklappen nach.
    val sheetHeight = with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height * SHEET_SHARE).toDp() }
    AtemSheet(title = stringResource(R.string.bench_title), onDismiss = onDismiss, subtitle = stringResource(R.string.bench_subtitle)) {
        Column(Modifier.fillMaxWidth().heightIn(min = sheetHeight)) {
            FigureCheck(state.figure)
            SectionHeader(stringResource(R.string.bench_figure_head))
            val figures = BreathFormStyle.entries
            val figureWords = figures.associateWith { stringResource(it.word) }
            ChoiceRow(figures, state.figure, onFigure, label = { figureWords.getValue(it) }, groupName = stringResource(R.string.bench_figure_head))
            BenchPreview(state.figure, state.trial)
            val trialWords = Trial.entries.associateWith { stringResource(it.word) }
            Text(
                stringResource(R.string.bench_trial),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text2,
                modifier = Modifier.padding(top = AtemSpace.Inner, bottom = AtemSpace.Inner),
            )
            ChoiceRow(Trial.entries, state.trial, onTrial, label = { trialWords.getValue(it) }, groupName = stringResource(R.string.bench_trial))
            SectionHeader(stringResource(R.string.bench_knobs_head))
            knobsOf(state.figure).forEach { it.Show(state.look, onLook) }
            // Übergänge gelten für jede Figur gleich (Wiederverwendung = gleiches Verhalten).
            SectionHeader(stringResource(R.string.bench_moves_head))
            MOVES.forEach { it.Show(state.look, onLook) }
            // Das Ende des Haltens zum Hören (P4b, E10): wirkt mit Dauerton, auch ohne „Beim Atmen dunkel“, deshalb nicht unter „Technik“.
            BenchChoice(
                name = stringResource(R.string.bench_tone_lean),
                sentence = stringResource(R.string.bench_tone_lean_text),
                options = listOf(true, false),
                selected = state.dark.toneLean,
                default = DarkGuide().toneLean,
                onSelect = { onDark(state.dark.copy(toneLean = it)) },
            ) { stringResource(onOff(it)) }
            TextLink(
                stringResource(R.string.bench_reset),
                onClick = {
                    onLook(SessionLook())
                    onDark(DarkGuide())
                },
                modifier = Modifier.padding(top = AtemSpace.Row),
            )
            var more by rememberSaveable { mutableStateOf(unfolded) }
            var technik by rememberSaveable { mutableStateOf(unfolded) }
            val rest = moreKnobsOf(state.figure)
            Column(Modifier.padding(top = AtemSpace.Row)) {
                if (rest.isNotEmpty()) {
                    Disclosure(stringResource(R.string.bench_more), expanded = more, onExpandedChange = { more = it })
                    DisclosureBody(more) { rest.forEach { it.Show(state.look, onLook) } }
                }
                Disclosure(
                    stringResource(R.string.bench_tech),
                    expanded = technik,
                    onExpandedChange = { technik = it },
                    modifier = if (rest.isNotEmpty()) Modifier.padding(top = AtemSpace.Inner) else Modifier,
                )
                DisclosureBody(technik) { BenchTechnik(state.dark, onDark) }
            }
            Text(
                stringResource(R.string.bench_note),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                modifier = Modifier.padding(top = AtemSpace.Row),
            )
        }
    }
}

/**
 * „Was du prüfst“ an der gewählten Figur, so hoch wie der längste der vier Sätze (Paket M, 2026-12-09): Die Sätze sind
 * verschieden lang; vorher rückten Figur-Wahl, Vorschau und Regler bei jeder Wahl um eine Zeile (20 dp) – der Chip unter dem
 * Finger sprang. Die anderen Sätze stehen unsichtbar und stumm darunter, nur um die Höhe zu halten.
 */
@Composable
private fun FigureCheck(figure: BreathFormStyle) {
    Box(Modifier.fillMaxWidth()) {
        BreathFormStyle.entries.forEach {
            val shown = it == figure
            Text(
                stringResource(it.check),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text2,
                modifier = if (shown) Modifier else Modifier.alpha(0f).clearAndSetSemantics {},
            )
        }
    }
}

/** Die eigene kleine Figur des Prüfstands: atmet mit der Wahl im Takt der Probe-Übung, während die Übung pausiert. */
@Composable
private fun BenchPreview(figure: BreathFormStyle, trial: Trial) {
    val rhythm = remember(trial) { BuiltInExercises.all.first { it.id == trial.exerciseId }.breathRhythm() }
    if (rhythm == null) return
    val loop = rememberBreathLoop(rhythm)
    // Kleiner als die Bühne der Übung: Die Regler sollen im ersten Bild beginnen.
    Box(Modifier.fillMaxWidth().padding(top = AtemSpace.Row), contentAlignment = Alignment.Center) {
        BreathForm(figure, { loop.value }, Modifier.fillMaxWidth(PREVIEW_SHARE), rhythm = rhythm)
    }
}

/** „Technik“: der Zähler verspäteter Bilder und die Führung bei „Beim Atmen dunkel“ (mit geschlossenen Augen, A10). */
@Composable
private fun BenchTechnik(dark: DarkGuide, onDark: (DarkGuide) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        BenchFrames()
        BenchChoice(
            name = stringResource(R.string.bench_dark_hold),
            sentence = stringResource(R.string.bench_dark_hold_text),
            options = listOf(false, true),
            selected = dark.holdTone,
            default = DarkGuide().holdTone,
            onSelect = { onDark(dark.copy(holdTone = it)) },
        ) { stringResource(if (it) R.string.bench_pulse_tone else R.string.bench_pulse) }
        BenchChoice(
            name = stringResource(R.string.bench_dark_ending),
            sentence = stringResource(R.string.bench_dark_ending_text),
            options = EndingCue.entries,
            selected = dark.ending,
            default = DarkGuide().ending,
            onSelect = { onDark(dark.copy(ending = it)) },
        ) {
            stringResource(
                when (it) {
                    EndingCue.OFF -> R.string.bench_off
                    EndingCue.PULSE -> R.string.bench_pulse
                    EndingCue.PULSE_TONE -> R.string.bench_pulse_tone
                },
            )
        }
        BenchChoice(
            name = stringResource(R.string.bench_dark_where),
            sentence = stringResource(R.string.bench_dark_where_text),
            options = listOf(false, true),
            selected = dark.endingEveryPhase,
            default = DarkGuide().endingEveryPhase,
            onSelect = { onDark(dark.copy(endingEveryPhase = it)) },
        ) { stringResource(if (it) R.string.bench_dark_where_all else R.string.bench_dark_where_hold) }
    }
}

/**
 * Zähler verspäteter Bilder als eigene kleine Komposition: Nur sie liest die Zahlen, die sich beim Zählen je Bild ändern – vorher
 * setzte sich das ganze Blatt in jedem Bild neu zusammen. Die Ziffern sind gleich breit (TYPO-04), die Zeile springt nicht.
 */
@Composable
private fun BenchFrames() {
    Column(Modifier.fillMaxWidth().padding(top = AtemSpace.Row), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        Text(stringResource(R.string.bench_frames), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        Text(stringResource(R.string.bench_frames_text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        val frames = LateFrames.frames.intValue
        val late = LateFrames.late.intValue
        val share = if (frames == 0) "0" else "%.1f".format(java.util.Locale.GERMANY, late * PERCENT / frames)
        Text(stringResource(R.string.bench_frames_value, late, frames, share), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        val view = LocalView.current
        if (LateFrames.running.value) {
            TextLink(stringResource(R.string.bench_frames_stop), onClick = LateFrames::stop)
        } else {
            // Kurzes Wort: die Tippfläche bleibt mindestens 48 dp breit (TIPPFLAECHE).
            TextLink(
                stringResource(R.string.bench_frames_start),
                onClick = { LateFrames.start(view.display?.refreshRate ?: 0f) },
                modifier = Modifier.widthIn(min = AtemDimens.MinTouchTarget),
            )
        }
        TextLink(stringResource(R.string.bench_frames_reset), onClick = LateFrames::reset)
    }
}

/**
 * Ein Regler des Prüfstands: Name in Laiensprache, ein Satz (was du siehst, worauf du achtest), die Werte als Wort-Wahl; die
 * Vorgabe trägt „· Vorgabe“ (gesprochen „…, Vorgabe“).
 */
@Composable
private fun <T> BenchChoice(
    name: String,
    sentence: String,
    options: List<T>,
    selected: T,
    default: T,
    onSelect: (T) -> Unit,
    word: @Composable (T) -> String,
) {
    val words = options.associateWith { word(it) }
    val mark = stringResource(R.string.bench_default)
    Column(Modifier.fillMaxWidth().padding(top = AtemSpace.Row), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
            Text(name, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            Text(sentence, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
        ChoiceRow(
            options = options,
            selected = selected,
            onSelect = onSelect,
            label = { if (it == default) "${words.getValue(it)} · $mark" else words.getValue(it) },
            groupName = name,
            modifier = Modifier.fillMaxWidth(),
            spoken = { if (it == default) "${words.getValue(it)}, $mark" else words.getValue(it) },
        )
    }
}

/** Ein Regler am Aussehen: Name, Satz, Werte und ihr Wort, wie er gelesen und gesetzt wird; die Vorgabe ist der Wert ab Werk. */
private class Knob<T>(
    val name: Int,
    val sentence: Int,
    val options: List<T>,
    val word: (T) -> Int,
    val get: (SessionLook) -> T,
    val set: (SessionLook, T) -> SessionLook,
) {
    @Composable
    fun Show(look: SessionLook, onLook: (SessionLook) -> Unit) {
        BenchChoice(stringResource(name), stringResource(sentence), options, get(look), get(SessionLook()), { onLook(set(look, it)) }) {
            stringResource(word(it))
        }
    }
}

private fun onOff(on: Boolean) = if (on) R.string.bench_on else R.string.bench_off

private val REST = Knob(
    R.string.bench_rest,
    R.string.bench_rest_text,
    WaveRest.entries,
    {
        when (it) {
            WaveRest.HIGH -> R.string.bench_higher
            WaveRest.MEDIUM -> R.string.bench_medium
            WaveRest.LOW -> R.string.bench_lower
        }
    },
    { it.rest },
    { l, v -> l.copy(rest = v) },
)

private val HUB = Knob(
    R.string.bench_hub,
    R.string.bench_hub_text,
    BreathHub.entries,
    {
        when (it) {
            BreathHub.SMALL -> R.string.bench_less
            BreathHub.MEDIUM -> R.string.bench_medium
            BreathHub.LARGE -> R.string.bench_lots
        }
    },
    { it.hub },
    { l, v -> l.copy(hub = v) },
)

private val PEBBLE_HUB = Knob(R.string.bench_pebble_hub, R.string.bench_pebble_hub_text, HUB.options, HUB.word, HUB.get, HUB.set)

private val CURVE = Knob(
    R.string.bench_curve,
    R.string.bench_curve_text,
    WaveCurve.entries,
    {
        when (it) {
            WaveCurve.BEFORE -> R.string.bench_curve_flat
            WaveCurve.MEDIUM -> R.string.bench_medium
            WaveCurve.STRONG -> R.string.bench_curve_round
        }
    },
    { it.curve },
    { l, v -> l.copy(curve = v) },
)

private val SETTLE = Knob(R.string.bench_settle, R.string.bench_settle_text, listOf(true, false), ::onOff, { it.settle }, { l, v -> l.copy(settle = v) })

private val AIM = Knob(
    R.string.bench_aim,
    R.string.bench_aim_text,
    SessionLook.AIM_STRENGTHS,
    {
        when (it) {
            0f -> R.string.bench_off
            AtemAlpha.AimQuiet -> R.string.bench_quiet
            AtemAlpha.AimMedium -> R.string.bench_medium
            else -> R.string.bench_clear
        }
    },
    { it.aim },
    { l, v -> l.copy(aim = v) },
)

private val ANNOUNCE = Knob(
    R.string.bench_announce,
    R.string.bench_announce_text,
    listOf(Announce.EVERY_PHASE, Announce.TURN, Announce.OFF),
    {
        when (it) {
            Announce.EVERY_PHASE -> R.string.bench_before
            Announce.TURN -> R.string.bench_announce_turn
            Announce.OFF -> R.string.bench_off
        }
    },
    { it.announce },
    { l, v -> l.copy(announce = v) },
)

/** Wechsel des Ziels (W1, W2, E4): wie bisher, weich (Vorgabe), mit dem Atem, nacheinander (Review 2026-12-08). */
private val AIM_CHANGE = Knob(
    R.string.bench_aim_change,
    R.string.bench_aim_change_text,
    listOf(AimChange.BEFORE, AimChange.SOFT, AimChange.BREATH, AimChange.STAGGER),
    {
        when (it) {
            AimChange.BEFORE -> R.string.bench_before
            AimChange.SOFT -> R.string.bench_soft
            AimChange.BREATH -> R.string.bench_with_breath
            AimChange.STAGGER -> R.string.bench_stagger
        }
    },
    { it.aimChange },
    { l, v -> l.copy(aimChange = v) },
)

/** Ziel schwillt an (W3, E5, E11): aus, Vorlauf (Vorgabe), Restschein. */
private val SWELL = Knob(
    R.string.bench_swell,
    R.string.bench_swell_text,
    listOf(AimSwell.OFF, AimSwell.LEAD, AimSwell.ENDS),
    {
        when (it) {
            AimSwell.OFF -> R.string.bench_off
            AimSwell.LEAD -> R.string.bench_swell_lead
            AimSwell.ENDS -> R.string.bench_swell_ends
        }
    },
    { it.swell },
    { l, v -> l.copy(swell = v) },
)

/** Halten (§2b, E9): Puls wie bisher, Übergabe (Vorgabe), nur das nächste Ziel. */
private val HOLD = Knob(
    R.string.bench_hold,
    R.string.bench_hold_text,
    listOf(HoldLook.PULSE, HoldLook.HANDOVER, HoldLook.NEXT),
    {
        when (it) {
            HoldLook.PULSE -> R.string.bench_hold_pulse
            HoldLook.HANDOVER -> R.string.bench_hold_handover
            HoldLook.NEXT -> R.string.bench_hold_next
        }
    },
    { it.hold },
    { l, v -> l.copy(hold = v) },
)

/**
 * Bewegung am Haltende (Eigentümer 2026-12-09): aus, nur Lehnen (Vorgabe), Ausholen + Lehnen – das Ausholen sammelt nur das Licht, die
 * Figur bewegt sich dabei nicht zurück (kritisch, der Eigentümer prüft es selbst).
 */
private val HOLD_MOVE = Knob(
    R.string.bench_hold_move,
    R.string.bench_hold_move_text,
    listOf(HoldMove.OFF, HoldMove.LEAN, HoldMove.GATHER),
    {
        when (it) {
            HoldMove.OFF -> R.string.bench_off
            HoldMove.LEAN -> R.string.bench_hold_move_lean
            HoldMove.GATHER -> R.string.bench_hold_move_gather
        }
    },
    { it.holdMove },
    { l, v -> l.copy(holdMove = v) },
)

/** Die Übergänge, für jede Figur gleich (Zielgerade 3.0, P4; seit 2026-12-09 mit der Bewegung am Haltende). */
private val MOVES = listOf(AIM_CHANGE, ANNOUNCE, SWELL, HOLD, HOLD_MOVE)

private val CORE = Knob(
    R.string.bench_core,
    R.string.bench_core_text,
    listOf(CORE_SMALL, SessionLook.CORE, CORE_LARGE),
    {
        when (it) {
            CORE_SMALL -> R.string.bench_small
            CORE_LARGE -> R.string.bench_large
            else -> R.string.bench_medium
        }
    },
    { it.core },
    { l, v -> l.copy(core = v) },
)

private val SHIMMER = Knob(R.string.bench_shimmer, R.string.bench_shimmer_text, listOf(true, false), ::onOff, { it.shimmer }, { l, v -> l.copy(shimmer = v) })

private val SURGE = Knob(
    R.string.bench_surge,
    R.string.bench_surge_text,
    listOf(0f, SURGE_LIGHT, SessionLook.SURGE),
    {
        when (it) {
            0f -> R.string.bench_off
            SURGE_LIGHT -> R.string.bench_light
            else -> R.string.bench_clear
        }
    },
    { it.sighSurge },
    { l, v -> l.copy(sighSurge = v) },
)

private val ANTICIPATE = Knob(R.string.bench_anticipate, R.string.bench_anticipate_text, listOf(false, true), ::onOff, { it.anticipate }, { l, v -> l.copy(anticipate = v) })

private val EMBER = Knob(
    R.string.bench_ember,
    R.string.bench_ember_text,
    EmberShape.entries,
    { if (it == EmberShape.ARC_BEFORE) R.string.bench_ember_before else R.string.bench_ember_new },
    { it.ember },
    { l, v -> l.copy(ember = v) },
)

/**
 * Die Regler einer Figur, höchstens fünf: was die Abnahme A12 und A17 an ihr fragt; die Stärke des Ziel-Scheins gilt für alle, die
 * Übergänge stehen für alle darunter ([MOVES]).
 */
private fun knobsOf(figure: BreathFormStyle): List<Knob<*>> = when (figure) {
    BreathFormStyle.EMBER_WAVE -> listOf(REST, HUB, CURVE, SETTLE, AIM)
    BreathFormStyle.EMBER_BALL -> listOf(CORE, SHIMMER, SURGE, AIM)
    BreathFormStyle.LIGHT_PEBBLE -> listOf(PEBBLE_HUB, AIM)
    BreathFormStyle.CURVE_PEN -> listOf(AIM)
}

/** Weitere Vergleiche einer Figur (zugeklappt): offen, aber seltener gefragt; die anderen Figuren haben keine. */
private fun moreKnobsOf(figure: BreathFormStyle): List<Knob<*>> = when (figure) {
    BreathFormStyle.EMBER_WAVE -> listOf(ANTICIPATE, SURGE, EMBER)
    else -> emptyList()
}

/** Name der Figur in der Wahl. */
private val BreathFormStyle.word: Int
    get() = when (this) {
        BreathFormStyle.EMBER_WAVE -> R.string.bench_figure_wave
        BreathFormStyle.LIGHT_PEBBLE -> R.string.bench_figure_pebble
        BreathFormStyle.CURVE_PEN -> R.string.bench_figure_curve
        BreathFormStyle.EMBER_BALL -> R.string.bench_figure_ball
    }

/** „Was du prüfst“ an einer Figur, aus der Abnahme (A12, A16, A17). */
private val BreathFormStyle.check: Int
    get() = when (this) {
        BreathFormStyle.EMBER_WAVE -> R.string.bench_check_wave
        BreathFormStyle.LIGHT_PEBBLE -> R.string.bench_check_pebble
        BreathFormStyle.CURVE_PEN -> R.string.bench_check_curve
        BreathFormStyle.EMBER_BALL -> R.string.bench_check_ball
    }

/** So viel der Breite des Blatts hat die Vorschau. */
private const val PREVIEW_SHARE = 0.7f

/** So viel der Fensterhöhe hat das Blatt immer (wie die höchste [AtemSheet]). */
private const val SHEET_SHARE = 0.9f

private const val PERCENT = 100f

/** Kern der Glutkugel im Prüfstand: klein und groß um die Vorgabe ([SessionLook.CORE], 2.x). */
private const val CORE_SMALL = 0.3f
private const val CORE_LARGE = 0.55f

/** Schwall des Seufzers im Prüfstand: leicht (halb so deutlich wie die Vorgabe). */
private const val SURGE_LIGHT = 0.5f
