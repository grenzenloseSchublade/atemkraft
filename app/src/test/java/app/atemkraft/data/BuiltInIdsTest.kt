package app.atemkraft.data

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Die Kennungen der eingebauten Übungen sind eingefroren (docs/spec/v3-migration.md §1): Sie stehen in
 * Logbuch, Markierungen, Anpassungen (`iv_<id>_…`), Sicherheits-Bestätigungen, Sicherung und im
 * Shortcut „Zuletzt geübt“. Eine neue Übung kommt dazu; eine bestehende Kennung ändert sich nie.
 */
class BuiltInIdsTest {

    @Test
    fun `Kennungen der eingebauten Uebungen eingefroren`() {
        assertEquals(
            setOf(
                "resonanz", "cyclic-sighing", "physiological-sigh", "4-7-8", "bhramari", "zwerchfell", "sitali",
                "ujjayi", "viloma-aus", "wim-hof", "feueratmung", "box-4-4-4-4", "nadi-shodhana", "sky", "viloma-ein",
                "dirgha", "lippenbremse", "walking-breath", "buteyko", "nasenatmung",
            ),
            BuiltInExercises.all.map { it.id }.toSet(),
        )
        assertEquals(20, BuiltInExercises.all.size)
    }
}
