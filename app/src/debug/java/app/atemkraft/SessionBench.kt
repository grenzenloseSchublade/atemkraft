package app.atemkraft

import android.view.Choreographer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.playback.engine.EndingCue
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.BreathHub
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.EmberShape
import app.atemkraft.ui.components.v3.GroupLabel
import app.atemkraft.ui.components.v3.HoldShape
import app.atemkraft.ui.components.v3.SessionLook
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.WaveCurve
import app.atemkraft.ui.components.v3.WaveRest
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Prüfstand der Atem-Sitzung (Paket 3, R1 „Ein Atemzug, ein Bild“; nur Debug-Build): Der Eigentümer wählt am Gerät, wie die
 * Atemfigur atmet – Ziel-Schein (Stärke, „Start und Ziel immer“), Glut-Welle (tragender Bogen oder Bogen 2.12, Krümmung,
 * Ruhelage, Nachsetzen, Vorschein), Glutkugel (Kern, Schimmern), Schwall des Seufzers, Hub, Gestalt des Haltens,
 * Zwischenstand des Seufzers, Vorankündigung, Phasenwort gedämpft – und wie „Beim Atmen
 * dunkel“ Halten und Wechsel spüren lässt (Paket 4, R2), während eine echte Übung läuft. Dazu zählt er verspätete Bilder
 * ([LateFrames], UX-Prüfung 2026-12-02 Befund 10: die Schwelle von R-PERF ohne Profiler am Gerät ablesen).
 * Die Wahl liegt nur im Speicher dieses Prozesses (nie gespeichert, nicht in der Sicherung); nach der Wahl werden die
 * übrigen Varianten und dieser Prüfstand gelöscht (Paket 5). Die Release-APK hat ein leeres Gegenstück (`src/release`).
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

/** Eintrag in der Bedienschicht des Vollbilds (Kopf, neben dem Ton). */
internal val sessionBench: (@Composable () -> Unit)? = { SessionBenchEntry() }

/** Knopf „Prüfstand“ im Kopf des Vollbilds; öffnet die Schicht mit den Varianten. */
@Composable
private fun SessionBenchEntry(modifier: Modifier = Modifier) {
    var open by rememberSaveable { mutableStateOf(false) }
    // Gezählt wird nach „Zählen“, solange das Vollbild läuft (der Eintrag steht in seinem Kopf), auch bei geschlossener Schicht.
    DisposableEffect(Unit) { onDispose { LateFrames.stop() } }
    AtemIconButton(icon = AtemIcons.Adjust, contentDescription = stringResource(R.string.bench_open), onClick = { open = true }, modifier = modifier)
    if (open) {
        val dark by darkChosen.collectAsState()
        SessionBenchSheet(look = chosen.value, onLook = { chosen.value = it }, dark = dark, onDark = { darkChosen.value = it }, onDismiss = { open = false })
    }
}

/** Die Varianten je Frage als Wort-Wahl; jede Wahl wirkt sofort auf die laufende Figur hinter der Schicht bzw. ab der nächsten Phase. */
@Composable
private fun SessionBenchSheet(look: SessionLook, onLook: (SessionLook) -> Unit, dark: DarkGuide, onDark: (DarkGuide) -> Unit, onDismiss: () -> Unit) {
    AtemSheet(title = stringResource(R.string.bench_title), onDismiss = onDismiss, subtitle = stringResource(R.string.bench_subtitle)) {
        // Ziel-Schein (Eigentümer 2026-12-05): wie deutlich das Ziel der Phase glimmt; zum Vergleich leer und voll ständig dazu.
        BenchChoice(stringResource(R.string.bench_aim), SessionLook.AIM_STRENGTHS, look.aim, { onLook(look.copy(aim = it)) }) {
            stringResource(
                when (it) {
                    0f -> R.string.bench_off
                    AtemAlpha.AimQuiet -> R.string.bench_aim_quiet
                    AtemAlpha.AimMedium -> R.string.bench_hub_medium
                    else -> R.string.bench_surge_full
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_aim_ends), listOf(false, true), look.aimEnds, { onLook(look.copy(aimEnds = it)) }) {
            stringResource(if (it) R.string.bench_aim_ends_always else R.string.bench_aim_ends_target)
        }
        // Glut-Welle, die trägt (Eigentümer 2026-12-05): der tragende Bogen ist Vorgabe, der Bogen 2.12 bleibt zum Vergleich.
        BenchChoice(stringResource(R.string.bench_ember), EmberShape.entries, look.ember, { onLook(look.copy(ember = it)) }) {
            stringResource(if (it == EmberShape.ARC_BEFORE) R.string.bench_ember_before else R.string.bench_ember_arc)
        }
        BenchChoice(stringResource(R.string.bench_curve), WaveCurve.entries, look.curve, { onLook(look.copy(curve = it)) }) {
            stringResource(
                when (it) {
                    WaveCurve.BEFORE -> R.string.bench_curve_before
                    WaveCurve.MEDIUM -> R.string.bench_hub_medium
                    WaveCurve.STRONG -> R.string.bench_curve_strong
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_rest), WaveRest.entries, look.rest, { onLook(look.copy(rest = it)) }) {
            stringResource(
                when (it) {
                    WaveRest.HIGH -> R.string.bench_rest_high
                    WaveRest.MEDIUM -> R.string.bench_hub_medium
                    WaveRest.LOW -> R.string.bench_rest_low
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_settle), listOf(true, false), look.settle, { onLook(look.copy(settle = it)) }) {
            stringResource(if (it) R.string.bench_on else R.string.bench_off)
        }
        BenchChoice(stringResource(R.string.bench_anticipate), listOf(false, true), look.anticipate, { onLook(look.copy(anticipate = it)) }) {
            stringResource(if (it) R.string.bench_on else R.string.bench_off)
        }
        BenchChoice(stringResource(R.string.bench_hold), HoldShape.entries, look.hold, { onLook(look.copy(hold = it)) }) {
            stringResource(
                when (it) {
                    HoldShape.GLOW -> R.string.bench_hold_glow
                    HoldShape.COLOR -> R.string.bench_hold_color
                },
            )
        }
        val cores = listOf(CORE_SMALL, SessionLook.CORE, CORE_LARGE)
        BenchChoice(stringResource(R.string.bench_core), cores, look.core, { onLook(look.copy(core = it)) }) {
            stringResource(
                when (it) {
                    CORE_SMALL -> R.string.bench_hub_small
                    CORE_LARGE -> R.string.bench_hub_large
                    else -> R.string.bench_hub_medium
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_shimmer), listOf(true, false), look.shimmer, { onLook(look.copy(shimmer = it)) }) {
            stringResource(if (it) R.string.bench_on else R.string.bench_off)
        }
        val surges = listOf(0f, SURGE_LIGHT, SessionLook.SURGE)
        BenchChoice(stringResource(R.string.bench_surge), surges, look.sighSurge, { onLook(look.copy(sighSurge = it)) }) {
            stringResource(
                when (it) {
                    0f -> R.string.bench_off
                    SURGE_LIGHT -> R.string.bench_surge_light
                    else -> R.string.bench_surge_full
                },
            )
        }
        val hub = stringResource(R.string.bench_hub)
        BenchChoice(hub, BreathHub.entries, look.hub, { onLook(look.copy(hub = it)) }) {
            stringResource(
                when (it) {
                    BreathHub.SMALL -> R.string.bench_hub_small
                    BreathHub.MEDIUM -> R.string.bench_hub_medium
                    BreathHub.LARGE -> R.string.bench_hub_large
                },
            )
        }
        val sighs = listOf(SessionLook().sighPartial, SessionLook.SIGH_BEFORE)
        BenchChoice(stringResource(R.string.bench_sigh), sighs, look.sighPartial, { onLook(look.copy(sighPartial = it)) }) {
            stringResource(if (it == SessionLook.SIGH_BEFORE) R.string.bench_sigh_before else R.string.bench_sigh_now)
        }
        BenchChoice(stringResource(R.string.bench_announce), listOf(true, false), look.announce, { onLook(look.copy(announce = it)) }) {
            stringResource(if (it) R.string.bench_on else R.string.bench_off)
        }
        // Dunkeladaptation (UX-Prüfung 2026-12-02 §4): Das Phasenwort ist heller als die Figur; gedämpft im dunklen Zimmer ansehen.
        BenchChoice(stringResource(R.string.bench_word), listOf(false, true), look.dimWord, { onLook(look.copy(dimWord = it)) }) {
            stringResource(if (it) R.string.bench_word_dim else R.string.bench_word_full)
        }
        GroupLabel(stringResource(R.string.bench_frames), Modifier.fillMaxWidth().padding(top = AtemSpace.Row))
        val frames = LateFrames.frames.intValue
        val late = LateFrames.late.intValue
        val share = if (frames == 0) "0" else "%.1f".format(java.util.Locale.GERMANY, late * PERCENT / frames)
        Text(stringResource(R.string.bench_frames_value, late, frames, share), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        val view = LocalView.current
        if (LateFrames.running.value) {
            TextLink(stringResource(R.string.bench_frames_stop), onClick = LateFrames::stop)
        } else {
            TextLink(stringResource(R.string.bench_frames_start), onClick = { LateFrames.start(view.display?.refreshRate ?: 0f) })
        }
        TextLink(stringResource(R.string.bench_frames_reset), onClick = LateFrames::reset)
        GroupLabel(stringResource(R.string.bench_dark), Modifier.fillMaxWidth().padding(top = AtemSpace.Row))
        BenchChoice(stringResource(R.string.bench_dark_hold), listOf(false, true), dark.holdTone, { onDark(dark.copy(holdTone = it)) }) {
            stringResource(if (it) R.string.bench_dark_pulse_tone else R.string.bench_dark_pulse)
        }
        BenchChoice(stringResource(R.string.bench_dark_ending), EndingCue.entries, dark.ending, { onDark(dark.copy(ending = it)) }) {
            stringResource(
                when (it) {
                    EndingCue.OFF -> R.string.bench_off
                    EndingCue.PULSE -> R.string.bench_dark_pulse
                    EndingCue.PULSE_TONE -> R.string.bench_dark_pulse_tone
                },
            )
        }
        BenchChoice(stringResource(R.string.bench_dark_ending_where), listOf(false, true), dark.endingEveryPhase, { onDark(dark.copy(endingEveryPhase = it)) }) {
            stringResource(if (it) R.string.bench_dark_ending_all else R.string.bench_dark_ending_hold)
        }
        Spacer(Modifier.height(AtemSpace.Row))
        Text(stringResource(R.string.bench_note), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
    }
}

/** Eine Frage des Prüfstands: Überschrift und die Varianten als Wort-Wahl. */
@Composable
private fun <T> BenchChoice(title: String, options: List<T>, selected: T, onSelect: (T) -> Unit, label: @Composable (T) -> String) {
    val words = options.associateWith { label(it) }
    Column(Modifier.fillMaxWidth().padding(bottom = AtemSpace.Row), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        GroupLabel(title, Modifier.fillMaxWidth())
        ChoiceRow(options = options, selected = selected, onSelect = onSelect, label = { words.getValue(it) }, groupName = null, modifier = Modifier.fillMaxWidth())
    }
}

private const val PERCENT = 100f

/** Kern der Glutkugel im Prüfstand: klein und groß um die Vorgabe ([SessionLook.CORE], 2.x). */
private const val CORE_SMALL = 0.3f
private const val CORE_LARGE = 0.55f

/** Schwall des Seufzers im Prüfstand: leicht (halb so deutlich wie die Vorgabe). */
private const val SURGE_LIGHT = 0.5f
