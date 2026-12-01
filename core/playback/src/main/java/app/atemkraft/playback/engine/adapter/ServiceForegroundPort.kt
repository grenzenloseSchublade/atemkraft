package app.atemkraft.playback.engine.adapter

import app.atemkraft.playback.ForegroundLink
import app.atemkraft.playback.engine.ForegroundPort

/**
 * Halter des Kerns am [app.atemkraft.playback.PlaybackService]: ein eigener Halter („engine“ aus
 * [app.atemkraft.playback.PlaybackServiceLinks]) neben denen der alten Abläufe. [onHold] und
 * [onRelease] binden den Lebenszyklus des Audio-Adapters daran (B13): Er gibt Player, Stimme, Fokus und
 * Kopfhörer-Wächter frei, sobald der Kern den Halter nach dem Ausklang loslässt (B12).
 */
class ServiceForegroundPort(
    private val link: ForegroundLink,
    private val onHold: () -> Unit = {},
    private val onRelease: () -> Unit = {},
) : ForegroundPort {
    override fun hold() {
        onHold()
        link.start()
    }

    override fun release() {
        link.stop()
        onRelease()
    }
}
