package app.atemkraft.cue

import app.atemkraft.cue.ContinuousTonePlayer.Articulation
import app.atemkraft.cue.ContinuousTonePlayer.Dip
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** AUDIO-01 ohne Gerät: Kein Ton beginnt oder endet mit einer Ecke, keiner übersteuert, die Zäsur des Dauertons springt nie. */
class ToneShapeTest {

    @Test
    fun `Toene setzen weich ein und aus und uebersteuern nicht`() {
        val loud = cueVolumeScale(ToneVolume.LOUD)
        val limit = 0.95 * Short.MAX_VALUE
        listOf(synthesizeCue(528.0, cueMsFor(4_000), loud), synthesizeCue(396.0, cueMsFor(500), loud), synthesizeGong(true, loud), synthesizeGong(false, loud))
            .forEach { samples ->
                val peak = samples.maxOf { abs(it.toInt()) }
                assertTrue("Spitze $peak", peak in 5_000..limit.toInt())
                // Die ersten und die letzten 5 ms liegen weit unter der Spitze.
                val edge = 220
                assertTrue(samples.take(edge).maxOf { abs(it.toInt()) } < peak / 5)
                assertTrue(samples.takeLast(edge).maxOf { abs(it.toInt()) } < peak / 50)
            }
        assertEquals(listOf(750, 300, 180, 750), listOf(cueMsFor(4_000), cueMsFor(500), cueMsFor(100), cueMsFor(null)))
    }

    @Test
    fun `Zaesur des Dauertons springt nie, auch nicht bei kurzen Phasen`() {
        TransitionEmphasis.entries.forEach { emphasis ->
            val articulation = Articulation()
            var last = 1.0
            var lowest = 1.0
            // Phasen von 0,5 s: Jede neue Zäsur beginnt mitten in der alten; danach eine lange.
            repeat(6) { round ->
                articulation.start(Dip.of(emphasis))
                repeat(ContinuousTonePlayer.SAMPLE_RATE / if (round < 5) 2 else 1) {
                    val level = articulation.next()
                    assertTrue("$emphasis: Sprung von $last auf $level", abs(level - last) < 0.001)
                    last = level
                    lowest = minOf(lowest, level)
                }
            }
            assertEquals(1.0, last, 0.001)
            assertEquals(Dip.of(emphasis).low, lowest, 0.001)
        }
    }
}
