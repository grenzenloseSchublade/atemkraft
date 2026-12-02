package app.atemkraft.ui.components.v3

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Kurve mit Stift als laufendes Band (R3): Der Atemzug zieht von rechts nach links durch den festen Lichtpunkt – nach einem
 * Viertel des Atemzugs um ein Viertel seiner Breite, nach einem ganzen um eine Breite (dann steht der nächste genau dort, ohne
 * Sprung). Bei „Bewegung reduzieren“ steht das Band: Der Atemzug beginnt am Punkt.
 */
class PenBandTest {

    @Test
    fun `Band zieht mit der Lage im Atemzug nach links, reduziert steht es`() {
        val dot = 140f
        val width = 220f
        assertEquals(dot, penCycleStart(dot, width, 0f, standing = false), EPS)
        assertEquals(dot - width / 4, penCycleStart(dot, width, 0.25f, standing = false), EPS)
        assertEquals(dot - width, penCycleStart(dot, width, 1f, standing = false), EPS)
        // Lage über 1 hinaus (Uhr vor dem nächsten Anker) läuft nicht weiter.
        assertEquals(dot - width, penCycleStart(dot, width, 1.2f, standing = false), EPS)
        assertEquals(dot, penCycleStart(dot, width, 0.6f, standing = true), EPS)
    }

    private companion object {
        const val EPS = 0.001f
    }
}
