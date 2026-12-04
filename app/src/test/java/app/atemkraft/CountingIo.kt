package app.atemkraft

import android.os.Looper
import androidx.compose.ui.test.IdlingResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.robolectric.Shadows.shadowOf
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.CoroutineContext

/**
 * Dispatcher der Speicher im Navigationstest (DataStore, Schreiben der ViewModels) über [Dispatchers.IO], der seine
 * laufenden und wartenden Aufgaben zählt – und als [IdlingResource] beim Compose-Test angemeldet erst ruhig ist, wenn
 * keine davon mehr läuft und der Main-Looper nichts Fälliges mehr hat.
 *
 * Warum (A-23): `waitForIdle` kennt nur Compose und den Main-Looper. Lief ein Lesen oder Schreiben auf IO unter Last länger,
 * kam der Test vor dem Ergebnis weiter: Ein Knoten aus dem DataStore fehlte („Resonanz-Atmung beginnen“), oder ein
 * `delay` des ViewModels (Auto-Speichern nach 800 ms) wurde erst geplant, nachdem der Test die Robolectric-Uhr schon
 * vorgestellt hatte, und wurde nie fällig (`waitUntil` lief in die Zeitüberschreitung). Mit diesem Dispatcher wartet jedes
 * `waitForIdle` auf IO; die Uhr stellt der Test erst vor, wenn alles, was davor geplant wird, geplant ist.
 */
class CountingIo(private val delegate: CoroutineDispatcher = Dispatchers.IO) :
    CoroutineDispatcher(),
    IdlingResource {

    private val pending = AtomicInteger()

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        pending.incrementAndGet()
        try {
            delegate.dispatch(context) {
                try {
                    block.run()
                } finally {
                    pending.decrementAndGet()
                }
            }
        } catch (e: Throwable) {
            pending.decrementAndGet()
            throw e
        }
    }

    // Erst ruhig, wenn auch die Antwort von IO auf dem Main-Looper gelaufen ist (sie wird gepostet, bevor die Aufgabe endet).
    override val isIdleNow: Boolean
        get() = pending.get() == 0 && shadowOf(Looper.getMainLooper()).isIdle

    override fun getDiagnosticMessageIfBusy(): String = "IO: ${pending.get()} Aufgaben offen"
}
