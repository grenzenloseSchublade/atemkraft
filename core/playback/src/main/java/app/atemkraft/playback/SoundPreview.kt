package app.atemkraft.playback

import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.PhaseType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Vorhören des Tons: ein Atemzug mit dem eingestellten Ton, der Gong mit Lautstärke und Nachhall. In der App eigene Instanzen
 * (`PreviewCuePlayer`, `GongPreview`), unabhängig vom Ablauf. Seit 2026-12-05 hören die Einstellungen und das Blatt „Führen mit“
 * der Sitzung (dort nur in der Pause, wenn der Kern keinen Ton hält) über dieselbe Schnittstelle vor. Jede Hörprobe lässt sich
 * mit demselben Knopf beenden (Eigentümer 2026-12-26: „kann abgespielt werden, aber nicht gestoppt“).
 */
interface SoundPreview {
    /** Klingt gerade die Hörprobe des Tons? Von der ersten Phase bis [stop]. */
    val tonePlaying: StateFlow<Boolean>

    val gong: GongSound

    /** Übernimmt die Einstellungen und beginnt eine Phase (Wechselton bzw. Dauerton). */
    fun phase(cues: CueSettings, phase: PhaseAudio)

    /** Ton ausblenden, Fokus abgeben. */
    fun stop()

    fun release()

    /** Ohne Klang (Tests, Szenen). */
    object None : SoundPreview {
        override val tonePlaying: StateFlow<Boolean> = MutableStateFlow(false)
        override val gong: GongSound = GongSound.None
        override fun phase(cues: CueSettings, phase: PhaseAudio) = Unit
        override fun stop() = Unit
        override fun release() = Unit
    }
}

/** „Ton anhören“: ein Atemzug, [PREVIEW_PHASE_MS] ein und ebenso lang aus, mit dem eingestellten Ton; danach still. */
suspend fun SoundPreview.breath(cues: CueSettings) {
    phase(cues, PhaseAudio(PhaseType.INHALE, PREVIEW_PHASE_MS, open = false, level = BreathLevel(0f, 1f)))
    delay(PREVIEW_PHASE_MS)
    phase(cues, PhaseAudio(PhaseType.EXHALE, PREVIEW_PHASE_MS, open = false, level = BreathLevel(1f, 0f)))
    delay(PREVIEW_PHASE_MS)
    stop()
}

/** Länge einer Phase beim Vorhören. */
const val PREVIEW_PHASE_MS = 4_000L

/**
 * Vorhören mit den Klängen der Übung: Wechselton bzw. Dauerton über [PreviewCuePlayer] (eigener Fokus,
 * wie im Muster-Editor), der Gong über [GongPreview] (wie die Einstellungen von 2.11).
 */
class PlayerSoundPreview(private val player: PreviewCuePlayer, override val gong: GongSound) : SoundPreview {
    private val _tonePlaying = MutableStateFlow(false)
    override val tonePlaying: StateFlow<Boolean> = _tonePlaying.asStateFlow()

    override fun phase(cues: CueSettings, phase: PhaseAudio) {
        player.updateSettings(cues)
        player.onPhase(phase)
        _tonePlaying.value = player.audible
    }

    override fun stop() {
        player.stop()
        _tonePlaying.value = false
    }

    override fun release() {
        player.release()
        _tonePlaying.value = false
    }
}
