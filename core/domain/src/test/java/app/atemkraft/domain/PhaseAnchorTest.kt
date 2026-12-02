package app.atemkraft.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

/**
 * Die bildgenaue Atemfigur (G1, G2): Aus dem Anker einer Phase rechnet die Figur in jedem Bild ihren Füllstand. Er läuft
 * mit der Uhr, steht in der Pause, hält am Ende der Phase an und folgt der weichen Kurve – langsam an den Wendepunkten,
 * beim Nachatmen schnell am Anfang. Bricht das, hakt oder ruckt die Figur am Gerät wieder.
 */
class PhaseAnchorTest {

    @Test
    fun `Kurven - Anfang 0, Ende 1, steigend, weich an den Wendepunkten, Nachatmen schnell am Anfang`() {
        for (ease in BreathEase.entries) {
            assertEquals(0f, ease.at(0f), EPS)
            assertEquals(1f, ease.at(1f), EPS)
            val samples = (0..100).map { ease.at(it / 100f) }
            assertTrue("$ease steigt", samples.zipWithNext().all { (a, b) -> b >= a })
        }
        // Geschwindigkeit relativ zur mittleren (1 = linear): am Wendepunkt fast 0, in der Mitte π/2.
        fun speed(ease: BreathEase, p: Float) = (ease.at(p + H) - ease.at(p - H).coerceAtLeast(0f)) / (if (p < H) p + H else 2 * H)
        assertTrue(speed(BreathEase.IN_OUT, 0f) < 0.05f)
        assertTrue(speed(BreathEase.IN_OUT, 1f - H) < 0.05f)
        assertEquals(PI.toFloat() / 2, speed(BreathEase.IN_OUT, 0.5f), 0.01f)
        assertEquals(0.5f, BreathEase.IN_OUT.at(0.5f), EPS)
        assertEquals(2f, speed(BreathEase.TOP_UP, 0f), 0.05f)
        assertEquals(BreathEase.TOP_UP, BreathEase.of(PhaseType.INHALE_TOP_UP))
        assertEquals(BreathEase.IN_OUT, BreathEase.of(PhaseType.EXHALE))
    }

    @Test
    fun `Anker - laeuft mit der Uhr, steht in der Pause, haelt am Ende, Lage im Atemzug`() {
        // Einatmen 4 s von 0 bis 1, 1 s vorbei zur Uhrzeit 10 000; Abschnitt 0…4 s eines Atemzugs von 10 s.
        val inhale = PhaseAnchor(PhaseType.INHALE, 0f, 1f, durationMs = 4_000, elapsedMs = 1_000, atMs = 10_000, running = true, cycleStartMs = 0, cycleStepMs = 4_000, cycleMs = 10_000)
        val atOne = levelAt(inhale, 10_000)
        val later = levelAt(inhale, 10_100)
        assertEquals(BreathEase.IN_OUT.at(0.25f), atOne, EPS)
        assertTrue("100 ms später höher: $atOne → $later", later > atOne)
        assertEquals(0.5f, levelAt(inhale, 11_000), EPS) // halbe Phase
        assertEquals(1f, levelAt(inhale, 30_000), EPS) // nach dem Ende: steht voll bis zum nächsten Anker
        assertTrue(inhale.settledAt(13_000))
        assertEquals(0.2f, cycleAt(inhale, 11_000), EPS) // 2 s von 10 s
        // Eine Uhr vor dem Anker (Bild vor der Meldung) läuft nicht rückwärts.
        assertEquals(atOne, levelAt(inhale, 9_000), EPS)

        // Pause: Die Zeit steht, egal wie spät es ist.
        val paused = inhale.copy(running = false)
        assertEquals(atOne, levelAt(paused, 99_000), EPS)
        assertTrue(paused.settledAt(10_000))

        // Halten und stehende Anker: der Füllstand von [from], ohne Bewegung.
        val hold = PhaseAnchor(PhaseType.HOLD_FULL, 1f, 1f, durationMs = 4_000, atMs = 0, running = true)
        assertEquals(1f, levelAt(hold, 2_000), EPS)
        val standing = PhaseAnchor.standing(0.6f, PhaseType.INHALE, cycle = 0.15f)
        assertEquals(0.6f, levelAt(standing, 123_456), EPS)
        assertEquals(0.15f, cycleAt(standing, 0), EPS)
    }

    @Test
    fun `Seufzer - Nachschub hebt schnell, Ausatmen beginnt weich`() {
        // Physiological Sigh: ein 2 s bis 0,65, noch ein 1 s bis voll, aus 5 s.
        val topUp = PhaseAnchor(PhaseType.INHALE_TOP_UP, CircleFractions.PARTIAL_FULL, 1f, durationMs = 1_000, atMs = 0, running = true)
        val firstTenth = levelAt(topUp, 100) - CircleFractions.PARTIAL_FULL
        val lastTenth = 1f - levelAt(topUp, 900)
        assertTrue("schneller Anfang: $firstTenth gegen $lastTenth am Ende", firstTenth > 5 * lastTenth)
        val exhale = PhaseAnchor(PhaseType.EXHALE, 1f, 0f, durationMs = 5_000, atMs = 0, running = true)
        assertTrue("weicher Anfang des Ausatmens", 1f - levelAt(exhale, 100) < 0.01f)
    }

    @Test
    fun `Vorankuendigung - erst in der letzten Sekunde, kurze Phasen in der zweiten Haelfte, offen nie`() {
        val exhale = PhaseAnchor(PhaseType.EXHALE, 1f, 0f, durationMs = 7_000, atMs = 0, running = true)
        assertEquals(0f, endingAt(exhale, 5_900), EPS)
        assertEquals(0.5f, endingAt(exhale, 6_500), EPS)
        assertEquals(1f, endingAt(exhale, 7_000), EPS)
        // Nachatmen 1 s: die zweite halbe Sekunde.
        val topUp = PhaseAnchor(PhaseType.INHALE_TOP_UP, CircleFractions.PARTIAL_FULL, 1f, durationMs = 1_000, atMs = 0, running = true)
        assertEquals(0f, endingAt(topUp, 400), EPS)
        assertEquals(0.5f, endingAt(topUp, 750), EPS)
        // Offenes Halten und Pause: kein Wechsel in Sicht bzw. die Zeit steht.
        assertEquals(0f, endingAt(PhaseAnchor(PhaseType.HOLD_EMPTY, 0f, 0f, durationMs = 0, atMs = 0, running = true), 60_000), EPS)
        assertEquals(0f, endingAt(exhale.copy(running = false, elapsedMs = 1_000), 99_000), EPS)
    }

    private companion object {
        const val EPS = 1e-4f
        const val H = 0.005f
    }
}
