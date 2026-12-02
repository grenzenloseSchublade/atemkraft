package app.atemkraft.data

import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.Reference
import app.atemkraft.domain.Situation
import app.atemkraft.domain.shortLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Daten der Tafel aus vorhandenen Inhalten: Kurzformen der Quellen (RN-3, RN-15, RN-48) für jede Quelle im
 * Katalog und „Siehe auch“ der Musterbeispiele (RN-3, RN-15, RN-17, RN-49).
 */
class TafelDataTest {

    /** Jede Quelle aus [Refs] (über die Felder des Objekts, damit eine neue Quelle nicht vergessen wird). */
    private val allRefs: List<Reference> = Refs::class.java.declaredFields
        .filter { it.type == Reference::class.java }
        .map { field ->
            field.isAccessible = true
            field.get(Refs) as Reference
        }

    @Test
    fun `jede Quelle hat eine Kurzform aus Nachnamen und Jahr`() {
        assertTrue(allRefs.size > 30)
        val form = Regex("""^\p{Lu}[\p{L} -]*( & \p{Lu}[\p{L} -]*)?( u\. a\.)? \d{4}[a-z]?$""")
        allRefs.forEach { ref ->
            val label = ref.shortLabel()
            assertTrue("${ref.citation.take(40)} → $label", form.matches(label))
        }
        assertEquals("Nam u. a. 2024", Refs.nam2024.shortLabel())
        assertEquals("Shaffer & Meehan 2020", Refs.shaffer2020.shortLabel())
        assertEquals("Van Diest u. a. 2014", Refs.vanDiest2014.shortLabel())
        assertEquals("Fincham u. a. 2023a", Refs.fincham2023a.shortLabel())
        assertEquals("frei formuliert", Reference("frei formuliert").shortLabel())
    }

    @Test
    fun `Siehe auch nennt Anlass, Atemform und eine verwandte Uebung`() {
        val byId = BuiltInExercises.all.associateBy { it.id }
        fun seeAlso(id: String) = TafelLinks.seeAlsoFor(checkNotNull(byId[id]))
        assertEquals(SeeAlso(Situation.HIGH_PHASE, BreathShape.EVEN, "resonanz"), seeAlso("nadi-shodhana"))
        assertEquals(SeeAlso(Situation.SLEEP, BreathShape.EVEN, "nadi-shodhana"), seeAlso("resonanz"))
        assertEquals(SeeAlso(Situation.FOCUS, BreathShape.HOLD, "resonanz"), seeAlso("box-4-4-4-4"))
        assertEquals(SeeAlso(Situation.HIGH_PHASE, BreathShape.STRONG, "feueratmung"), seeAlso("wim-hof"))
        // Gewohnheiten (RN-47): Anlass, den sie unter „Gewohnheiten“ nennt, keine Atemform.
        assertEquals(SeeAlso(Situation.BREATHLESSNESS, null, "buteyko"), seeAlso("nasenatmung"))
        assertEquals(SeeAlso(null, null, "ujjayi"), seeAlso("sky"))
        // Ein langsames eigenes Muster (4 s ein, 8 s aus: 5 Atemzüge pro Minute) verweist auf die Resonanz-Atmung (RN-31).
        val slow = FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))
        assertEquals("resonanz", TafelLinks.seeAlsoFor(GeneratedExercises.exerciseFrom(slow, ExerciseIds.saved(7), "Abendwelle")).relatedId)
        BuiltInExercises.all.forEach { exercise ->
            val related = TafelLinks.seeAlsoFor(exercise).relatedId ?: return@forEach
            assertTrue(exercise.id, related != exercise.id && related in byId)
            // Eine Übung mit Sitzung verweist nur auf Übungen mit Sitzung.
            assertTrue(exercise.id, !exercise.guided || byId.getValue(related).guided)
        }
    }
}
