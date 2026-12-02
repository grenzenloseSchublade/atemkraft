package app.atemkraft.domain

import app.atemkraft.data.BuiltInExercises
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Seufzer (Entscheidung 2026-12-02): Der Inhalt bleibt – ein, noch ein, aus, kein Halten (Balban 2023) –, sichtbar
 * wird nur der zweite Einatem. Er hebt die Figur mindestens um ein Viertel des Weges und beginnt schneller, als das
 * erste Einatmen je wird; sonst läse er am Gerät wieder als gebremste Fortsetzung statt als eigener Hub.
 */
class SighTopUpTest {

    @Test
    fun `Seufzer bleiben ohne Halten, der Nachschub ist ein deutlicher schneller Hub`() {
        for (id in listOf("cyclic-sighing", "physiological-sigh")) {
            val sigh = BuiltInExercises.all.single { it.id == id }
            val types = sigh.segments.flatMap { s -> s.phases.map { it.type } }
            assertEquals(id, listOf(PhaseType.INHALE, PhaseType.INHALE_TOP_UP, PhaseType.EXHALE), types)
            assertFalse(id, types.any { it == PhaseType.HOLD_FULL || it == PhaseType.HOLD_EMPTY })

            val steps = checkNotNull(sigh.breathRhythm()) { id }.steps
            val (inhale, topUp) = steps[0] to steps[1]
            assertEquals(CircleFractions.PARTIAL_FULL, inhale.level.to)
            val lift = topUp.level.to - topUp.level.from
            assertTrue("$id: Hub $lift", lift >= 0.25f)
            // Geschwindigkeit je Sekunde: Anfang des Nachschubs gegen die schnellste Stelle des ersten Einatmens.
            val dt = 0.01f
            val topUpStart = lift * BreathEase.of(topUp.type).at(dt) / dt / (topUp.millis / 1000f)
            val inhalePeak = inhale.level.to * (BreathEase.of(inhale.type).at(0.5f + dt / 2) - BreathEase.of(inhale.type).at(0.5f - dt / 2)) / dt / (inhale.millis / 1000f)
            assertTrue("$id: Nachschub $topUpStart/s gegen Einatmen $inhalePeak/s", topUpStart > inhalePeak)
        }
    }
}
