package app.atemkraft.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Eine Stelle je Technik (L2): Lehre steht nur an der Technik, Studien und Sicherheit nur an der
 * Übung. Die Übung zeigt die Lehre ihrer Technik, die Seite „Pranayama“ die Studien und Hinweise
 * ihrer Übung; nichts ist ein zweites Mal von Hand gepflegt.
 */
class TechniqueSingleSourceTest {

    private val withExercise = Pranayama.techniques.filter { it.exerciseId != null }

    @Test
    fun `Lehre nur an der Technik, Studien und Sicherheit nur an der Uebung`() {
        assertTrue(withExercise.isNotEmpty())
        withExercise.forEach { technique ->
            (listOfNotNull(technique.exerciseId) + technique.moreExerciseIds).forEach { id ->
                assertEquals(technique, TechniqueContent.techniqueFor(id))
                val lore = requireNotNull(TechniqueContent.loreFor(id)) { id }
                assertEquals(id, technique.teaser, lore.teaser)
                assertEquals(id, technique.source, lore.source)
                assertTrue(id, lore.detail.startsWith(technique.tradition))
            }
        }
        // Studien und Sicherheit stehen nur an der Übung.
        withExercise.forEach { technique ->
            assertNull(technique.id, technique.studies)
            assertNull(technique.id, technique.safety)
            val id = technique.exerciseId!!
            val studies = TechniqueContent.studiesFor(id)!!
            assertEquals(listOfNotNull(studies.teaser, studies.detail).joinToString(" "), Pranayama.studiesOf(technique))
            assertEquals(TechniqueContent.safetyFor(id).joinToString(" "), Pranayama.safetyOf(technique))
        }
        Pranayama.techniques.forEach { technique ->
            assertTrue(technique.id, Pranayama.studiesOf(technique).isNotBlank())
            assertTrue(technique.id, Pranayama.safetyOf(technique).isNotBlank())
        }
    }
}
