package app.atemkraft.playback.engine.adapter

import android.os.SystemClock
import app.atemkraft.playback.engine.MonotonicClock

/** Die Uhr des Kerns in der App (B7): monoton, läuft im Tiefschlaf weiter, ohne eigenen Zustand. */
object ElapsedRealtimeClock : MonotonicClock {
    override fun nowMs(): Long = SystemClock.elapsedRealtime()
}
