package app.atemkraft.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Das Zeitmodell der Atemfigur (G1, G2): Aus dem Anker einer Phase rechnet die Figur in jedem Bild ihren Füllstand. Er läuft
 * mit der Uhr, steht in der Pause, hält am Ende der Phase an; ein offenes Halten wird nie fertig. Bricht das, hakt oder
 * steht die Figur am Gerät. Die Form der Kurven ist Gestaltung und hat keinen eigenen Test (Tests verschlankt 2026-12-05).
 */
class PhaseAnchorTest {

    @Test
    fun `Anker - laeuft mit der Uhr, steht in der Pause, haelt am Ende, offenes Halten wird nie fertig`() {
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

        // Offenes Halten (Wim Hof, bis zum Atemreiz): läuft mit der Uhr, damit der Lichtpunkt sich bewegt, wird nie fertig, und die
        // Meldungen des Kerns alle 100 ms setzen den Anker nur fort – kein Neuaufbau der Figur zehnmal je Sekunde.
        val open = PhaseAnchor(PhaseType.HOLD_EMPTY, 0f, 0f, durationMs = 0, elapsedMs = 0, atMs = 1_000, running = true)
        assertTrue(open.open)
        assertEquals(60_000L, open.elapsedAt(61_000))
        assertFalse(open.settledAt(600_000))
        assertEquals(0f, levelAt(open, 61_000), EPS)
        for (tick in 1..20) {
            val next = open.copy(elapsedMs = tick * 100L, atMs = 1_000 + tick * 100L)
            assertTrue("Takt $tick setzt fort", open.continuedBy(next, slackMs = 50))
        }
        // Ein neuer Phasenwechsel oder eine Pause ist ein neuer Anker.
        assertFalse(open.continuedBy(open.copy(running = false, elapsedMs = 500, atMs = 1_500), slackMs = 50))

        // Licht der Vorankündigung (Eigentümer 2026-12-05, „Übergang … schöner“): baut sich in der letzten Sekunde weich auf und klingt
        // nach dem Wechsel weich aus – stetig über die Grenze, auch über eine kurze Phase hinweg. Kurze Phasen kündigen nicht an.
        assertEquals(0f, endingAt(inhale, 11_000), EPS)
        assertEquals(1f, endingAt(inhale, 13_000), EPS) // Ende des Einatmens
        val timeline = listOf(PhaseType.INHALE to 4_000L, PhaseType.INHALE_TOP_UP to 300L, PhaseType.EXHALE to 6_000L)
        val ago = { i: Int -> announcedAgo(i) { timeline.getOrNull(it) } }
        val topUp = PhaseAnchor(PhaseType.INHALE_TOP_UP, 1f, 1f, durationMs = 300, atMs = 0, running = true, announcedAgoMs = ago(1))
        val exhale = PhaseAnchor(PhaseType.EXHALE, 1f, 0f, durationMs = 6_000, atMs = 0, running = true, announcedAgoMs = ago(2))
        assertEquals(1f, endingAt(topUp, 0), EPS) // kein Sprung am Wechsel
        assertEquals(endingAt(topUp, 300), endingAt(exhale, 0), EPS) // läuft über die kurze Phase hinweg weiter
        assertEquals(0.5f, endingAt(exhale, ANNOUNCE_FADE_MS / 2 - 300), EPS)
        assertEquals(0f, endingAt(exhale, ANNOUNCE_FADE_MS), EPS)
        assertFalse(announcesChange(PhaseType.EXHALE, 500)) // Feueratmung flackert nicht
        assertEquals(0f, endingAt(exhale.copy(durationMs = 19_000, afterglow = true), 18_500), EPS) // Nachklang glimmt nicht auf (M4)

        // Ankündigung nur an der Umkehr, symmetrisch (Zielgerade 3.0, W4): 1 s vor und 1 s nach dem Wechsel, Gipfel am Wechsel; auch
        // über ein Halten hinweg (an seinem Ende), nie, wo die Richtung bleibt (Seufzer, Viloma); kurze Phasen höchstens ein Viertel, Feueratmung nie.
        fun rhythm(vararg steps: Triple<PhaseType, Long, Pair<Float, Float>>) = BreathRhythm(steps.map { (t, ms, l) -> BreathStep(t, null, ms, BreathLevel(l.first, l.second)) })
        val up = 0f to 1f
        val down = 1f to 0f
        val resonance = rhythm(Triple(PhaseType.INHALE, 4_000L, up), Triple(PhaseType.EXHALE, 6_000L, down))
        val sigh = rhythm(Triple(PhaseType.INHALE, 2_000L, 0f to 0.65f), Triple(PhaseType.INHALE_TOP_UP, 1_000L, 0.65f to 1f), Triple(PhaseType.EXHALE, 5_000L, down))
        val held = rhythm(Triple(PhaseType.INHALE, 4_000L, up), Triple(PhaseType.HOLD_FULL, 7_000L, 1f to 1f), Triple(PhaseType.EXHALE, 8_000L, down))
        val fire = rhythm(Triple(PhaseType.INHALE, 500L, up), Triple(PhaseType.EXHALE, 500L, down))
        val steps = rhythm(Triple(PhaseType.INHALE, 2_000L, 0f to 0.5f), Triple(PhaseType.HOLD_FULL, 2_000L, 0.5f to 0.5f), Triple(PhaseType.INHALE, 2_000L, 0.5f to 1f), Triple(PhaseType.EXHALE, 8_000L, down))
        for ((case, expected, actual) in listOf(
            Triple("Resonanz", listOf(1_000L, 1_000L), listOf(resonance.turnBefore(0), resonance.turnBefore(1))),
            Triple("Seufzer: ein → nach nicht, nach → aus ein Viertel von 1 s", listOf(0L, 250L), listOf(sigh.turnBefore(1), sigh.turnBefore(2))),
            Triple("4-7-8: am Ende des Haltens, nicht an seinem Anfang", listOf(0L, 1_000L), listOf(held.turnBefore(1), held.turnBefore(2))),
            Triple("Feueratmung nie", listOf(0L, 0L), listOf(fire.turnBefore(0), fire.turnBefore(1))),
            Triple("Viloma: die Stufe nach dem Halten nicht, das Ausatmen ein Viertel von 2 s", listOf(0L, 500L), listOf(steps.turnBefore(2), steps.turnBefore(3))),
        )) {
            assertEquals(case, expected, actual)
        }
        val before = inhale.copy(turnInMs = 1_000)
        val after = PhaseAnchor(PhaseType.EXHALE, 1f, 0f, durationMs = 6_000, atMs = 0, running = true, turnOutMs = 1_000)
        assertEquals(1f, turnAt(before, 13_000), EPS) // Gipfel am Wechsel …
        assertEquals(1f, turnAt(after, 0), EPS) // … stetig
        assertEquals(turnAt(before, 12_500), turnAt(after, 500), EPS) // symmetrisch
        assertEquals(0f, turnAt(before, 12_000) + turnAt(after, 1_000), EPS)
    }

    private companion object {
        const val EPS = 1e-4f
    }
}
