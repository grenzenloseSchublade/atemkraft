package app.atemkraft.playback

import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.ToneVolume
import kotlinx.coroutines.delay

/**
 * Vorhören des Tons: ein Atemzug mit dem eingestellten Ton, der Gong mit Lautstärke und Nachhall. In der App eigene Instanzen
 * (`PreviewCuePlayer`, `GongPreview`), unabhängig vom Ablauf. Seit 2026-12-05 hören die Einstellungen und das Blatt „Führen mit“
 * der Sitzung (dort nur in der Pause, wenn der Kern keinen Ton hält) über dieselbe Schnittstelle vor.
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
class PlayerSoundPreview(private val player: PreviewCuePlayer, private val gongPreview: GongPreview) : SoundPreview {
    override fun phase(cues: CueSettings, phase: PhaseAudio) {
        player.updateSettings(cues)
        player.onPhase(phase)
    }

    override fun stop() = player.stop()

    override fun gong(volume: ToneVolume, long: Boolean) = gongPreview.play(volume, long)

    override fun release() = player.release()
}
