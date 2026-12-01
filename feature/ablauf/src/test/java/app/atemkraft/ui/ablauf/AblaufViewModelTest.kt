package app.atemkraft.ui.ablauf

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Die eine Live-Region des Ablaufs (RN-45 „Von außen, mit TalkBack“, KL-13): Ein Zustandswechsel wird
 * immer angesagt, ein Phasenwechsel höchstens alle 2 s und nie, solange die Stimme die Phasen spricht.
 * Mehr braucht es nicht: Was angesagt wird, zeigen die Szenen, die Wege prüft `RaumNavigationTest`.
 */
class AblaufViewModelTest {

    @Test
    fun `Drossel - Zustand immer, Phase hoechstens alle 2 s, still bei Stimme`() {
        val throttle = LiveRegionThrottle(minGapMs = 2_000L)
        // (Zeit, wichtig, still) → angesagt?
        val steps = listOf(
            Triple(0L, true, false) to true, // Atmen beginnt
            Triple(500L, false, false) to false, // Phase nach 0,5 s: zu früh
            Triple(1_000L, true, false) to true, // Pause: ein Zustandswechsel kommt immer durch
            Triple(2_500L, false, false) to false, // 1,5 s nach der Pause: noch zu früh
            Triple(3_000L, false, false) to true, // 2 s danach: Phase darf
            Triple(6_000L, false, true) to false, // Stimme spricht: Phase schweigt
            Triple(6_100L, true, true) to true, // Zustandswechsel auch bei Stimme
        )
        val got = steps.map { (input, _) -> throttle.offer(input.first, important = input.second, quiet = input.third) }
        assertEquals(steps.map { it.second }, got)
        // Neuer Lauf: Die erste Phase darf sofort.
        throttle.reset()
        assertEquals(true, throttle.offer(6_200L, important = false, quiet = false))
    }
}
