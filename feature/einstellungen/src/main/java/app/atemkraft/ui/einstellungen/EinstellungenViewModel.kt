package app.atemkraft.ui.einstellungen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.data.MeditationDisplay
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.playback.GongPreview
import app.atemkraft.playback.PreviewCuePlayer
import app.atemkraft.playback.engine.darkAllowed
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Zustand der vorläufigen Einstellungen (RN-11, Ausschnitt) und der Schicht „Ton und Welle“ (RN-50):
 * [form] die Atemfigur, [dark] „Beim Atmen dunkel“, [cues] Führung und Klang (Schlüssel von 2.11).
 * [waveSupported]: Das Gerät kann die Stärke der Vibration regeln (sonst Impulse); [hasVibrator]: Ohne
 * Vibrator fehlt „Vibration“ ganz. [busy]: Eine Übung läuft, Vorhören bleibt still. [stillness]: „In
 * der Stille“ Knöpfe ausblenden und Zeit zeigen (Schlüssel `med_auto_calm`, `med_show_time` von 2.11).
 */
@Immutable
data class EinstellungenUiState(
    val form: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
    val dark: Boolean = false,
    val cues: CueSettings = CueSettings(),
    val waveSupported: Boolean = true,
    val hasVibrator: Boolean = true,
    val busy: Boolean = false,
    val stillness: MeditationDisplay = MeditationDisplay(),
) {
    /** „Beim Atmen dunkel“ wirkt nur, wenn Welle, Ton oder Stimme führen (sinne §7). */
    val darkWorks: Boolean get() = darkAllowed(cues)
}

/**
 * Vorhören in „Ton und Welle“: ein Atemzug mit dem eingestellten Ton, der Gong mit Lautstärke und
 * Nachhall. In der App eigene Instanzen (`PreviewCuePlayer`, `GongPreview`), unabhängig vom Ablauf.
 */
interface SoundPreview {
    /** Übernimmt die Einstellungen und beginnt eine Phase (Wechselton bzw. Dauerton). */
    fun phase(cues: CueSettings, phase: PhaseAudio)

    /** Ton ausblenden, Fokus abgeben. */
    fun stop()

    fun gong(volume: ToneVolume, long: Boolean)

    fun release()

    /** Ohne Klang (Tests, Szenen). */
    object None : SoundPreview {
        override fun phase(cues: CueSettings, phase: PhaseAudio) = Unit
        override fun stop() = Unit
        override fun gong(volume: ToneVolume, long: Boolean) = Unit
        override fun release() = Unit
    }
}

/**
 * ViewModel der vorläufigen Einstellungen: liest und schreibt nur über [SettingsRepository]. Neu
 * gespeichert sind allein `breath_form_name` und `session_dark` (Entscheidung 2026-12-01); „Führen
 * mit“, „Ton und Welle“ und „In der Stille“ nutzen die Schlüssel von 2.11 und wirken so auch dort.
 */
class EinstellungenViewModel(
    private val settings: SettingsRepository,
    private val preview: SoundPreview = SoundPreview.None,
    waveSupported: Boolean = true,
    hasVibrator: Boolean = true,
    busy: Flow<Boolean> = flowOf(false),
) : ViewModel() {

    val state: StateFlow<EinstellungenUiState> = combine(settings.breathFormName, settings.sessionDark, settings.cueSettings, busy, settings.meditationDisplay) { form, dark, cues, running, still ->
        EinstellungenUiState(breathFormStyleOf(form), dark, cues, waveSupported, hasVibrator, running, still)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, EinstellungenUiState(waveSupported = waveSupported, hasVibrator = hasVibrator))

    private var toneJob: Job? = null

    fun setForm(style: BreathFormStyle) = edit { settings.setBreathFormName(style.name) }

    fun setDark(enabled: Boolean) = edit { settings.setSessionDark(enabled) }

    fun setHaptics(enabled: Boolean) = edit { settings.setHaptics(enabled) }

    /** „Führen mit · Ton“: an = Töne, wenn vorher aus; die Art wählt „Ton und Welle“. */
    fun setTone(enabled: Boolean) = edit {
        val mode = state.value.cues.soundMode
        if (!enabled) {
            settings.setSoundMode(SoundMode.OFF)
        } else if (mode == SoundMode.OFF) {
            settings.setSoundMode(SoundMode.CUES)
        }
    }

    fun setVoice(enabled: Boolean) = edit { settings.setSpeakPhases(enabled) }

    fun setSoundMode(mode: SoundMode) = edit { settings.setSoundMode(mode) }

    fun setTransition(emphasis: TransitionEmphasis) = edit { settings.setTransitionEmphasis(emphasis) }

    fun setVolume(volume: ToneVolume) = edit { settings.setToneVolume(volume) }

    fun setHapticWave(wave: Boolean) = edit { settings.setHapticWave(wave) }

    fun setGongLong(long: Boolean) = edit { settings.setGongLong(long) }

    /** „In der Stille · Knöpfe ausblenden“ (`med_auto_calm`, wie der Meditations-Tab von 2.11). */
    fun setStillnessCalm(enabled: Boolean) = edit { settings.setMeditationAutoCalm(enabled) }

    /** „In der Stille · Fortschritt als Ring“ (`med_show_progress`, wie der Meditations-Tab von 2.11). */
    fun setStillnessRing(enabled: Boolean) = edit { settings.setMeditationShowProgress(enabled) }

    /** „In der Stille · Zeit in der Stille“ (`med_show_time`). */
    fun setStillnessTime(enabled: Boolean) = edit { settings.setMeditationShowTime(enabled) }

    /** „Ton anhören“: ein Atemzug, 4 s ein und 4 s aus, mit dem eingestellten Ton (nicht, solange eine Übung läuft). */
    fun previewTone() {
        val s = state.value
        if (s.busy || s.cues.soundMode == SoundMode.OFF) return
        toneJob?.cancel()
        toneJob = viewModelScope.launch {
            preview.phase(s.cues, PhaseAudio(PhaseType.INHALE, PREVIEW_PHASE_MS, open = false, level = BreathLevel(0f, 1f)))
            delay(PREVIEW_PHASE_MS)
            preview.phase(s.cues, PhaseAudio(PhaseType.EXHALE, PREVIEW_PHASE_MS, open = false, level = BreathLevel(1f, 0f)))
            delay(PREVIEW_PHASE_MS)
            preview.stop()
        }
    }

    /** „Gong anhören“ mit Lautstärke und Nachhall (nicht, solange eine Übung läuft). */
    fun previewGong() {
        val s = state.value
        if (!s.busy) preview.gong(s.cues.volume, s.cues.gongLong)
    }

    /** Schicht oder Seite verlassen: Vorhören endet. */
    fun stopPreview() {
        toneJob?.cancel()
        preview.stop()
    }

    override fun onCleared() {
        toneJob?.cancel()
        preview.release()
    }

    private fun edit(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    private companion object {
        const val PREVIEW_PHASE_MS = 4_000L
    }
}

/**
 * Vorhören mit den Klängen der Übung: Wechselton bzw. Dauerton über [PreviewCuePlayer] (eigener Fokus,
 * wie im Muster-Editor), der Gong über [GongPreview] (wie die Einstellungen von 2.11).
 */
class PlayerSoundPreview(private val player: PreviewCuePlayer, private val gongPreview: GongPreview) : SoundPreview {
    override fun phase(cues: CueSettings, phase: PhaseAudio) {
        player.updateSettings(cues)
        player.onPhase(phase)
    }

    override fun stop() = player.stop()

    override fun gong(volume: ToneVolume, long: Boolean) = gongPreview.play(volume, long)

    override fun release() = player.release()
}
