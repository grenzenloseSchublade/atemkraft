package app.atemkraft.cue

import android.content.Context
import android.database.ContentObserver
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.core.content.getSystemService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Steht die Medien-Lautstärke auf null (UX-Prüfung 2026-12-02, Befund 8)? Ton und Stimme laufen über `STREAM_MUSIC`; bei null
 * fehlt mit geschlossenen Augen die ganze Führung, und die App wirkt kaputt. Beobachtet wird nur während eines Laufs ([watch] bis
 * [stop]) über die Systemeinstellungen, in die Android jede Lautstärke schreibt – ohne Recht, ohne versteckte Broadcasts; dazu
 * fragt der Adapter bei jedem Zustand des Kerns einmal nach ([check]), falls ein Gerät die Einstellung nicht schreibt.
 */
class MediaVolume(context: Context) {
    private val appContext = context.applicationContext
    private val audio: AudioManager? = appContext.getSystemService()
    private var observer: ContentObserver? = null

    private val _quiet = MutableStateFlow(false)

    /** true, solange ein Lauf beobachtet wird und die Medien-Lautstärke null oder stumm ist. */
    val quiet: StateFlow<Boolean> = _quiet.asStateFlow()

    /** Ab jetzt beobachten (idempotent; auf dem Main-Thread). */
    fun watch() {
        if (observer != null) return
        val o = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) = check()
        }
        observer = o
        runCatching { appContext.contentResolver.registerContentObserver(Settings.System.CONTENT_URI, true, o) }
        check()
    }

    /** Lautstärke jetzt lesen (nur während [watch]). */
    fun check() {
        if (observer == null) return
        val a = audio ?: return
        _quiet.value = a.getStreamVolume(AudioManager.STREAM_MUSIC) == 0 || a.isStreamMute(AudioManager.STREAM_MUSIC)
    }

    /** Nicht mehr beobachten; ohne Lauf gibt es nichts zu melden. */
    fun stop() {
        observer?.let { runCatching { appContext.contentResolver.unregisterContentObserver(it) } }
        observer = null
        _quiet.value = false
    }
}
