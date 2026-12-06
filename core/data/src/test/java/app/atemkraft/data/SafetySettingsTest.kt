package app.atemkraft.data

import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.adjusted
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MUSTER-06, Schlüssel der Bestätigung ([SafetySettings.keyOf]): Eine Bestätigung gilt für die Übung und ihren
 * Inhalt (Eigentümer 2026-11-07). Übernommen aus dem `PatternEditorSafetyTest` von 2.11, der mit dem alten Editor und
 * der alten Detailseite entfallen ist (Phase 5, P5-4); den Dialog vor dem Start prüft seither der `RaumNavigationTest`.
 */
class SafetySettingsTest {

    /**
     * Eingebaute Übungen je Id, Muster, Entwürfe und erst durch die Anpassung intensive Übungen je Id und Folge: Ein
     * umgebautes Muster fragt wieder, ein anderer Entwurf und eine andere Anpassung auch; eine alte Bestätigung nur mit der
     * Id verfällt.
     */
    @Test
    fun `Bestätigung gilt nur für die bestätigte Übung mit ihrem Inhalt`() {
        val wimHof = BuiltInExercises.all.single { it.id == "wim-hof" }
        val fire = BuiltInExercises.all.single { it.id == "feueratmung" }
        val safety = SafetySettings(showWarning = false, acknowledgedIds = setOf(SafetySettings.keyOf(wimHof)))
        assertEquals(wimHof.id, SafetySettings.keyOf(wimHof))
        assertFalse(safety.requiresConfirm(wimHof))
        assertTrue(safety.requiresConfirm(fire))
        // Mit „Sicherheitshinweis immer zeigen“ (Standard an) fragt auch die bestätigte Übung jedes Mal.
        assertTrue(safety.copy(showWarning = true).requiresConfirm(wimHof))

        val sigh = FreePatternTemplates.all.single { it.label == "4-7-8" }.pattern
        fun pattern(id: String, holdSeconds: Int) = GeneratedExercises.exerciseFrom(sigh.withSeconds(1, holdSeconds), id, "Lang halten", 5)
        val saved = pattern(ExerciseIds.saved(7), 12)
        assertTrue(saved.caution)
        val confirmed = SafetySettings(showWarning = false, acknowledgedIds = setOf(SafetySettings.keyOf(saved), ExerciseIds.DRAFT))
        assertFalse(confirmed.requiresConfirm(saved))
        // Dasselbe Muster, länger gehalten: fragt wieder.
        assertTrue(confirmed.requiresConfirm(pattern(ExerciseIds.saved(7), 14)))
        // Ein Entwurf: Die alte Bestätigung nur mit der Id („muster-entwurf“) gilt nicht mehr.
        assertTrue(confirmed.requiresConfirm(pattern(ExerciseIds.DRAFT, 12)))

        // Erst durch die Anpassung intensiv (Box mit langem Halten): Die Bestätigung gilt für diese Anpassung, eine andere fragt wieder.
        val box = BuiltInExercises.all.single { it.id == "box-4-4-4-4" }
        val box12 = box.adjusted(SessionConfig(holdSeconds = 12.0))
        assertTrue(box12.caution)
        val boxConfirmed = SafetySettings(showWarning = false, acknowledgedIds = setOf(SafetySettings.keyOf(box12)))
        assertFalse(boxConfirmed.requiresConfirm(box12))
        assertTrue(boxConfirmed.requiresConfirm(box.adjusted(SessionConfig(holdSeconds = 20.0))))

        // 4-7-8 mit 20 s Halten: die Hinweise des intensiven Musters, ohne zweiten Satz zur Abklärung oder zum Sitzen.
        val sigh20 = BuiltInExercises.all.single { it.id == "4-7-8" }.adjusted(SessionConfig(holdSeconds = 20.0))
        assertTrue(sigh20.caution)
        assertEquals(1, sigh20.cautions.count { "ärztlich" in it })
        assertEquals(1, sigh20.cautions.count { it.startsWith("Nur im Sitzen") })
    }
}
