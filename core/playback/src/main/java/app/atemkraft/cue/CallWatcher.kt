package app.atemkraft.cue

import android.content.Context
import android.media.AudioManager
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService

/**
 * Erkennt ein laufendes Telefonat am Audio-Modus des Geräts (`MODE_IN_CALL`, `MODE_IN_COMMUNICATION` – auch Internet-Telefonie),
 * ohne Recht und ohne Zugriff auf Nummern oder Anrufstatus (E3). Klingeln allein zählt nicht: Erst wer abnimmt, telefoniert.
 *
 * Beobachtet wird nur während eines Laufs ([watch] bis [stop]). Ab API 31 meldet Android jeden Moduswechsel
 * (`OnModeChangedListener`), und [watch] fragt nur beim Anmelden nach: Der Adapter ruft es bei jedem Zustand des Kerns, im offenen
 * Halten zehnmal je Sekunde, und jede Abfrage ist ein Binder-Aufruf auf dem Main-Thread (Zielgerade 3.0, N1). Davor – oder wenn das
 * Anmelden scheitert – fragt [watch] bei jedem Zustand des Kerns einmal nach ([check]): Phasenwechsel, Fokusverlust, volle Minute.
 * Ebenso, solange ein Telefonat läuft, das sich noch nicht melden ließ ([pending]: Countdown, offenes Halten – dort pausiert der Kern
 * nicht): Der Listener meldet nur den Wechsel des Modus, danach käme sonst keine Frage mehr, und die Übung liefe durch das ganze
 * Gespräch.
 * Grenze vor API 31 (N2): In der Stille kommen bei ausgeschaltetem Bildschirm Zustände nur zur vollen Minute und zum Gong – ein
 * Telefonat unter einer Minute bleibt dort unbemerkt, und seine Zeit zählt zur Stille. [onCall] kommt je Telefonat höchstens einmal mit Erfolg: Antwortet er `true` (pausiert oder schon pausiert), meldet der
 * Wächter erst nach dem Auflegen wieder. Wer im Gespräch bewusst weitermacht, wird nicht erneut angehalten – und wer während eines
 * Gesprächs beginnt (auch bei einer Internet-Telefonie, die den Modus hält), auch nicht: Das laufende Telefonat gilt beim ersten
 * [watch] als schon gemeldet. Aufrufe und Rückrufe auf dem Main-Thread.
 */
class CallWatcher(context: Context) {
    private val appContext = context.applicationContext
    private val audio: AudioManager? = appContext.getSystemService()
    private var onCall: (() -> Boolean)? = null
    private var listener: Any? = null

    /** Für dieses Telefonat schon gemeldet und angenommen. */
    private var handled = false

    /** Ein Telefonat läuft, [onCall] hat es aber noch nicht angenommen: [watch] fragt dann bei jedem Zustand des Kerns nach. */
    private var pending = false

    /**
     * Ab jetzt [onCall] melden (idempotent; ein neuer Aufruf ersetzt den Rückruf und fragt nur ohne Listener oder bei einem noch nicht
     * gemeldeten Telefonat erneut nach).
     */
    fun watch(onCall: () -> Boolean) {
        val registered = this.onCall != null
        this.onCall = onCall
        if (!registered) {
            // Bewusst im Gespräch begonnen: Dieses Telefonat hält den Lauf nicht an, erst das nächste.
            handled = calling()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) listener = register()
        }
        if (!registered || listener == null || pending) check()
    }

    /** Audio-Modus jetzt lesen (nur während [watch]). */
    fun check() {
        val report = onCall ?: return
        if (!calling()) {
            handled = false
            pending = false
            return
        }
        if (!handled) handled = report()
        pending = !handled
    }

    private fun calling(): Boolean = audio?.let { a -> runCatching { a.mode }.getOrNull() in PHONE_MODES } == true

    /** Nicht mehr beobachten (mehrfach aufrufbar). */
    fun stop() {
        if (onCall == null) return
        onCall = null
        handled = false
        pending = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) unregister()
        listener = null
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun register(): Any? {
        val a = audio ?: return null
        val l = AudioManager.OnModeChangedListener { check() }
        return runCatching { a.addOnModeChangedListener(ContextCompat.getMainExecutor(appContext), l) }.map { l }.getOrNull()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun unregister() {
        val l = listener as? AudioManager.OnModeChangedListener ?: return
        runCatching { audio?.removeOnModeChangedListener(l) }
    }

    private companion object {
        val PHONE_MODES = setOf(AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION)
    }
}
