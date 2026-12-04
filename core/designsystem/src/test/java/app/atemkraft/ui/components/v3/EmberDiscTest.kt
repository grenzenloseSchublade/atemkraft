package app.atemkraft.ui.components.v3

import app.atemkraft.domain.BreathEase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Glut-Scheibe (Atemfigur fühlbar, Eigentümer 2026-12-03): „Unten“ ist immer derselbe Kern, die Scheibe wächst stetig bis fast an
 * den Rand des Bilds und nie darüber hinaus; in der Stille ruht sie im Kern. Der Schwall des Seufzers kommt am Anfang des
 * Nachatmens und ist am Ende verklungen – die Scheibe schießt voraus, schlägt nie oben an und kommt dort an, wohin die Phase führt.
 */
class EmberDiscTest {

    @Test
    fun `leer ist der Kern, voll passt ins Bild, dazwischen waechst sie stetig`() {
        val max = 110f
        val core = SessionLook.CORE
        assertEquals(max * DISC_FULL * core, emberDiscRadius(0f, max, core), EPS)
        assertTrue(emberDiscRadius(1f, max, core) <= max)
        assertTrue(emberDiscRadius(2f, max, core) <= max)
        var last = emberDiscRadius(0f, max, core)
        for (i in 1..STEPS) {
            val r = emberDiscRadius(i.toFloat() / STEPS, max, core)
            assertTrue("Radius steigt bei ${i.toFloat() / STEPS}", r > last)
            last = r
        }
        // Stille: ruht im Kern, gleich, wie voll die Lunge zuletzt war.
        assertEquals(emberDiscRadius(0f, max, core), emberDiscRadius(1f, max, core, still = 1f), EPS)
    }

    @Test
    fun `Seufzer - Schwall am Anfang des Nachatmens, am Ende verklungen`() {
        assertEquals(0f, surgeAt(0f), EPS)
        assertEquals(1f, surgeAt(1f / 3f), EPS)
        assertEquals(0f, surgeAt(1f), EPS)
        assertTrue(surgeAt(0.2f) > surgeAt(0.8f))
    }

    @Test
    fun `Seufzer - der Schwall schiesst voraus, schlaegt aber nie oben an`() {
        // Nachatmen vom Zwischenstand bis voll entlang der Kurve der Phase: Mit Schwall immer voraus, unter voll bis zum Ende.
        val from = SessionLook().sighPartial
        for (i in 1 until STEPS) {
            val p = i.toFloat() / STEPS
            val plain = from + (1f - from) * BreathEase.TOP_UP.at(p)
            val surged = surgedLevel(plain, surgeAt(p))
            assertTrue("voraus bei $p", surged >= plain)
            assertTrue("nicht angeschlagen bei $p", surged < 1f)
        }
        assertEquals(1f, surgedLevel(1f, surgeAt(1f)), EPS)
        assertEquals(0.5f, surgedLevel(0.5f, 0f), EPS)
    }

    private companion object {
        const val EPS = 0.0001f
        const val STEPS = 20
    }
}
