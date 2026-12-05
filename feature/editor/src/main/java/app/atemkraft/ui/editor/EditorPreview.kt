package app.atemkraft.ui.editor

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.feature.editor.R
import app.atemkraft.playback.PreviewCuePlayer
import app.atemkraft.playback.PreviewSoundOutput
import app.atemkraft.ui.components.v3.AtemIconToggle
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.curve.phaseIndexAt
import app.atemkraft.ui.components.v3.curve.startOf
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlin.math.roundToLong

/**
 * Vorschau der Kurve (Tafel RN-27 `.ed-vorschau`, 2.11 `CurvePreviewState`): ob sie läuft und wo sie im Atemzug steht
 * ([time], Sekunden ab Beginn des Durchlaufs). Sie beginnt immer am Anfang des Atemzugs; [frozen] hält die Zeit an der
 * Stelle fest, an der die Vorschau steht (nur Szenen: ein Bild mit dem Punkt auf der Kurve).
 */
@Stable
class EditorPreview internal constructor(playing: Boolean = false, time: Float = 0f, internal val frozen: Boolean = false) {
    /** Läuft die Vorschau? */
    var playing by mutableStateOf(playing)
        private set

    /** Zeit im Atemzug in Sekunden. */
    var time by mutableFloatStateOf(time)
        internal set

    fun play() {
        time = 0f
        playing = true
    }

    /** Hält an (Ziehen an der Kurve, Startpunkt, Beginnen, verdeckt, Hintergrund). */
    fun pause() {
        playing = false
    }

    fun toggle() = if (playing) pause() else play()

    /** Index der Phase von [pattern], in der die Vorschau steht. */
    fun phaseIndexIn(pattern: FreePattern): Int = pattern.phaseIndexAt(time)

    /** Restdauer der aktuellen Phase von [pattern] in ms (Dauerton beim Einschalten mitten in der Phase, „noch 3 s“). */
    fun remainingMillisIn(pattern: FreePattern): Long {
        val index = phaseIndexIn(pattern)
        val end = pattern.startOf(index) + (pattern.phases.getOrNull(index)?.seconds ?: 0)
        return ((end - time) * MILLIS_PER_SECOND).roundToLong().coerceAtLeast(0L)
    }
}

/** Die Vorschau der Seite; [initial] mit einer Zeit steht sie dort fest (Szenen). */
@Composable
internal fun rememberEditorPreview(initial: Float?): EditorPreview = remember { if (initial != null) EditorPreview(playing = true, time = initial, frozen = true) else EditorPreview() }

/**
 * Taktet [preview] in Echtzeit im Kreis über [pattern] (die Folge kann sich während der Vorschau ändern: Es zählt immer
 * die aktuelle). Steht bei [EditorPreview.frozen].
 */
@Composable
internal fun PreviewClock(preview: EditorPreview, pattern: FreePattern) {
    val current by rememberUpdatedState(pattern)
    LaunchedEffect(preview, preview.playing) {
        if (!preview.playing || preview.frozen) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                val cycle = current.totalSeconds.toFloat()
                preview.time = if (cycle > 0f) (preview.time + (now - last) / NANOS_PER_SECOND) % cycle else 0f
                last = now
            }
        }
    }
}

/**
 * Ton der Vorschau (wie 2.11 `PreviewSoundState`, Nachtrag 3): hält den [PreviewCuePlayer] und den Schalter „Ton der
 * Vorschau“. [soundOn] ist an, solange der Klang der App nicht „Aus“ ist ([available]) und der Schalter nicht aus; die
 * Wahl übersteht Drehen. Kopfhörer ab schaltet den Ton aus, die Vorschau läuft weiter (S-48).
 */
@Stable
internal class EditorSound(private val player: PreviewCuePlayer, private val choice: MutableState<Boolean?>) {
    private var settings by mutableStateOf<CueSettings?>(null)

    init {
        player.onUnplugged { setSoundOn(false) }
    }

    /** Klangmodus der App ist nicht „Aus“ – nur dann gibt es einen Ton. */
    val available: Boolean get() = settings?.soundMode != SoundMode.OFF

    val soundOn: Boolean get() = available && choice.value != false

    fun setSoundOn(on: Boolean) {
        choice.value = on
        player.enabled = on
    }

    fun onPhase(phase: PhaseAudio, phaseBegins: Boolean) = player.onPhase(phase, phaseBegins)

    fun stop() = player.stop()

    fun update(next: CueSettings, blocked: Boolean) {
        settings = next
        player.enabled = choice.value != false
        player.updateSettings(next)
        player.blocked = blocked
    }
}

/**
 * Legt den Ton der Vorschau für die Lebensdauer der Seite an: [settings] die Klang-Einstellungen der App; still, solange
 * [blocked] (ein Ablauf läuft, auch minimiert, oder das Vollbild liegt über dem Editor), sobald die Seite nicht mehr zu
 * sehen ist (`ON_STOP`, dann [onHide]: Die Vorschau hält an) und endgültig beim Verlassen. [output] tauschen Szenen und
 * Tests.
 */
@Composable
internal fun rememberEditorSound(settings: CueSettings, blocked: Boolean, onHide: () -> Unit, output: (Context) -> PreviewSoundOutput): EditorSound {
    val context = LocalContext.current.applicationContext
    val choice = rememberSaveable { mutableStateOf<Boolean?>(null) }
    val player = remember { PreviewCuePlayer(output(context)) }
    val sound = remember(player) { EditorSound(player, choice) }
    var hidden by remember { mutableStateOf(false) }
    val currentOnHide by rememberUpdatedState(onHide)
    SideEffect { sound.update(settings, blocked = blocked || hidden) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        // Direkt, nicht erst über die nächste Komposition: Im Hintergrund kommen keine Bilder.
        hidden = true
        player.blocked = true
        currentOnHide()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { hidden = false }
    DisposableEffect(player) { onDispose { player.release() } }
    return sound
}

/**
 * Taktet den Ton aus der laufenden Vorschau (wie 2.11 `PreviewSoundEffect`): Ein neuer Phasenindex ist ein Phasenbeginn
 * (Wechselton); ändert sich die Folge, sendet die neue [pattern] die Phase neu – mit Wechselton nur, wenn an diesem Index
 * jetzt eine andere Art steht (Typ und Füllstand). Pause und Verlassen machen still.
 */
@Composable
internal fun EditorSoundEffect(sound: EditorSound, preview: EditorPreview, pattern: FreePattern, exercise: Exercise) {
    // Nur der Phasenwechsel zählt: Die Zeit läuft je Bild, die Wirkung setzt sich je Phase neu.
    val index by remember(pattern, preview) { derivedStateOf { preview.phaseIndexIn(pattern) } }
    val kind = exercise.segments.firstOrNull()?.phases?.getOrNull(index)?.let { it.type to it.level }
    val last = remember { intArrayOf(NO_PHASE) }
    val lastKind = remember { arrayOfNulls<Any?>(1) }
    val currentExercise by rememberUpdatedState(exercise)
    val currentPattern by rememberUpdatedState(pattern)
    val playing = preview.playing && !preview.frozen
    val soundOn = sound.soundOn
    LaunchedEffect(sound, playing, index, kind, pattern, soundOn) {
        if (!playing) {
            last[0] = NO_PHASE
            lastKind[0] = null
            sound.stop()
            return@LaunchedEffect
        }
        val begins = index != last[0] || kind != lastKind[0]
        last[0] = index
        lastKind[0] = kind
        if (soundOn) sound.onPhase(phaseAudio(currentExercise, index, preview.remainingMillisIn(currentPattern)), phaseBegins = begins) else sound.stop()
    }
    DisposableEffect(sound) { onDispose { sound.stop() } }
}

/**
 * Ton der Phase [index] von [exercise] (Typ und Füllstand wie in der Übung), Restdauer [remainingMs]; mitten in der Phase
 * geht der Dauerton an der Tonhöhe dieser Stelle weiter (wie 2.11, S-19).
 */
private fun phaseAudio(exercise: Exercise, index: Int, remainingMs: Long): PhaseAudio {
    val phase = exercise.segments.firstOrNull()?.phases?.getOrNull(index) ?: return PhaseAudio(PhaseType.INHALE, remainingMs, open = false)
    val elapsedMs = (phase.duration as? PhaseDuration.Fixed)?.let { (it.millis - remainingMs).coerceAtLeast(0L) } ?: 0L
    return PhaseAudio(phase.type, remainingMs, open = false, level = phase.level, elapsedMs = elapsedMs)
}

/**
 * Zeile „Vorschau“ am unteren Rand der Kurvenkarte (Tafel RN-27 `.ed-vorschau`): links ▶/❚❚ mit dem Wort „Vorschau“ als
 * ein Knopf („Vorschau abspielen“ / „Vorschau anhalten“, Zustand „läuft“/„angehalten“), rechts der Schalter „Ton der Vorschau“ (Lautsprecher, an/aus;
 * gesperrt mit Grund, wenn der Klang der App „Aus“ ist). Keine Glut: die gehört dem Beginnen.
 */
@Composable
internal fun PreviewRow(preview: EditorPreview, sound: EditorSound) {
    val playing = preview.playing
    val name = stringResource(if (playing) R.string.editor_preview_pause else R.string.editor_preview_play)
    // Der Zustand am Knopf: TalkBack sagt „läuft“/„angehalten“ an, auch wenn der Ton aus ist (A11Y-04).
    val state = stringResource(if (playing) R.string.editor_preview_running else R.string.editor_preview_stopped)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.Tight),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = AtemDimens.MinTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = preview::toggle)
                .semantics(mergeDescendants = true) {
                    contentDescription = name
                    stateDescription = state
                }
                .padding(start = AtemSpace.Row, end = AtemSpace.Row),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        ) {
            Icon(if (playing) AtemIcons.Pause else AtemIcons.Play, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: der Knopf hat den Namen
            Text(stringResource(R.string.editor_preview), style = MaterialTheme.typography.labelLarge, color = AtemColors.Text2)
        }
        val available = sound.available
        AtemIconToggle(
            checked = sound.soundOn,
            onCheckedChange = sound::setSoundOn,
            icon = if (sound.soundOn) AtemIcons.Sound else AtemIcons.SoundOff,
            contentDescription = stringResource(if (available) R.string.editor_preview_sound else R.string.editor_preview_sound_off),
            enabled = available,
        )
    }
}

private const val MILLIS_PER_SECOND = 1000f
private const val NANOS_PER_SECOND = 1_000_000_000f
private const val NO_PHASE = -1
