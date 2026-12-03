package app.atemkraft.ui.ablauf

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Die eine Live-Region des Ablaufs (RN-45 „Von außen, mit TalkBack“, KL-13): Ein Zustandswechsel wird immer angesagt, eine
 * Phase, wenn sie mindestens 2 s dauert, und nie, solange die Stimme die Phasen spricht. Mehr braucht es nicht: Was angesagt
 * wird, zeigen die Szenen, die Wege prüft `RaumNavigationTest`.
 */
class AblaufViewModelTest {

    /**
     * Physiological Sigh mit TalkBack und ohne Stimme (UX-Prüfung 2026-12-02, Befund 7): Mit dem alten Abstand von 2 s zur letzten
     * Ansage fiel „aus“ – die längste Phase – jede Runde weg, eine Sekunde nach „noch ein“. Jetzt schweigt der kurze Nachschub, und
     * „ein“ und „aus“ kommen in jeder Runde durch. Die Phasen und Längen kommen aus der echten Übung.
     */
    @Test
    fun `Drossel - Seufzer sagt ein und aus, den Nachschub nicht, Zustand immer, still bei Stimme`() {
        val sigh = BuiltInExercises.all.single { it.id == "physiological-sigh" }
        val throttle = LiveRegionThrottle(minPhaseMs = 2_000L)
        val phases = List(sigh.rounds) { sigh.segments.single().phases }.flatten()
        // Die erste Phase kommt mit dem Zustandswechsel Countdown → Atmen.
        val said = phases.filterIndexed { i, phase ->
            throttle.offer(important = i == 0, quiet = false, phaseMs = (phase.duration as? PhaseDuration.Fixed)?.millis)
        }.map { it.type }
        assertEquals(List(sigh.rounds) { listOf(PhaseType.INHALE, PhaseType.EXHALE) }.flatten(), said)
        // Ein Zustandswechsel (Pause, Stille) kommt immer durch, auch bei Stimme; eine offene Phase (Halten bis „Weiter“) auch.
        assertEquals(true, throttle.offer(important = true, quiet = true))
        assertEquals(true, throttle.offer(important = false, quiet = false, phaseMs = null))
        // Spricht die Stimme die Phasen, schweigt die Live-Region bei jeder Phase.
        assertEquals(false, throttle.offer(important = false, quiet = true, phaseMs = 5_000L))
    }
}
