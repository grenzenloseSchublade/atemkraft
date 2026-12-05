package app.atemkraft.ui.ablauf

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.buildTimeline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    /**
     * Worte ruhig (Eigentümer 2026-12-05 am S24 zum Seufzer: „die Schnelligkeit, mit der sich die Worte ändern … wirkt abgehackt“): Kein
     * großes Wort steht kürzer als 1 s, in keiner Übung der App. Beim Seufzer bleibt „ein“ über das Nachatmen stehen (leise Ergänzung
     * darunter), die Feueratmung ist ein Sammelwort statt 60 Wechseln; angesagt wird nur, was groß steht – je Atemzug „ein“ und „aus“.
     */
    @Test
    fun `Worte - jedes Wort steht mindestens 1 s, Seufzer behaelt ein, Feueratmung im Takt, Ansage je Wort`() {
        for (exercise in BuiltInExercises.all) {
            val timeline = exercise.buildTimeline()
            var start = 0
            for (i in 1..timeline.size) {
                val word = phaseWording(timeline, start).key()
                if (i < timeline.size && phaseWording(timeline, i).key() == word) continue
                val ms = (start until i).map { (timeline[it].duration as? PhaseDuration.Fixed)?.millis ?: Long.MAX_VALUE }
                assertTrue("${exercise.id} ab Phase $start: ${ms.sum()} ms", ms.sum() >= 1_000L || ms.contains(Long.MAX_VALUE))
                start = i
            }
        }
        val sigh = BuiltInExercises.all.single { it.id == "physiological-sigh" }.buildTimeline()
        val words = sigh.indices.map { phaseWording(sigh, it) }
        assertEquals(List(3) { listOf(PhaseType.INHALE, PhaseType.INHALE, PhaseType.EXHALE) }.flatten(), words.map { it.type })
        assertEquals(List(3) { listOf(null, PhaseType.INHALE_TOP_UP, null) }.flatten(), words.map { it.addition })
        assertEquals("durch die Nase", words[1].note) // der Hinweis steht still
        // Angesagt wird, wenn sich das große Wort ändert, und nur, was lange genug steht.
        val throttle = LiveRegionThrottle(minPhaseMs = 2_000L)
        fun said(w: List<PhaseWording>) = w.filterIndexed { i, it ->
            (i == 0 || w[i - 1].key() != it.key()) && throttle.offer(important = i == 0, quiet = false, phaseMs = it.wordMs)
        }.map { it.type to it.beat }
        assertEquals(List(3) { listOf(PhaseType.INHALE to false, PhaseType.EXHALE to false) }.flatten(), said(words))
        val fire = BuiltInExercises.all.single { it.id == "feueratmung" }.buildTimeline()
        val fireWords = fire.indices.map { phaseWording(fire, it) }
        assertTrue(fireWords.take(60).all { it.beat && it.note == "Stoß, durch die Nase" })
        assertEquals(List(3) { listOf(null to true, PhaseType.REST to false) }.flatten(), said(fireWords))
    }

    private fun PhaseWording.key() = Triple(type, label, beat)
}
