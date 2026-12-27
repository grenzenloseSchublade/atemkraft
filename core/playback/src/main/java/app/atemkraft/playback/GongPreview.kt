package app.atemkraft.playback

import android.content.Context
import android.os.Handler
import android.os.Looper
import app.atemkraft.cue.AudioFocusController
import app.atemkraft.cue.ToneCuePlayer
import app.atemkraft.domain.ToneVolume
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Hörprobe des Gongs: [play] beginnt sie, [stop] blendet sie aus; [playing], solange sie klingt. */
interface GongSound {
    val playing: StateFlow<Boolean>

    fun play(volume: ToneVolume, long: Boolean)

    fun stop()

    /** Ohne Klang (Tests, Szenen). */
    object None : GongSound {
        override val playing: StateFlow<Boolean> = MutableStateFlow(false)
        override fun play(volume: ToneVolume, long: Boolean) = Unit
        override fun stop() = Unit
    }
}

/**
 * Vorhören des Gongs in den Einstellungen – eigene Instanz, unabhängig von laufenden Sessions. Hält
 * wie die Sessions Audio-Fokus, solange der Gong klingt (AUDIO-02): fremde Musik wird geduckt statt
 * überlagert und danach wieder laut. Ein Anruf blendet den Gong aus. [play] während der
 * Wiedergabe zählt nicht (kein Aufstauen). Aufrufe vom Main-Thread.
 */
class GongPreview(context: Context) : GongSound {
    private val tone = ToneCuePlayer()
    private val focus = AudioFocusController(context) { lost -> if (lost) tone.silenceGong() }
    private val main = Handler(Looper.getMainLooper())
    private val _playing = MutableStateFlow(false)
    override val playing: StateFlow<Boolean> = _playing.asStateFlow()

    /** Nummer der Hörprobe: Das Ende einer gestoppten darf die nächste nicht beenden. */
    private var run = 0

    override fun play(volume: ToneVolume, long: Boolean) {
        if (_playing.value) return
        focus.request()
        if (focus.lost) return // verweigert, etwa während eines Anrufs: still bleiben
        val current = ++run
        _playing.value = true
        tone.setVolume(volume)
        // Fokus erst abgeben, wenn der Track nach Ton, Stille und Reserve gestoppt ist.
        tone.previewGong(long) {
            main.post {
                if (current == run) {
                    _playing.value = false
                    focus.abandon()
                }
            }
        }
    }

    /** Blendet den Gong kurz aus; den Fokus gibt sein Ende ab ([play]). */
    override fun stop() {
        if (!_playing.value) return
        _playing.value = false
        tone.silenceGong()
    }
}
