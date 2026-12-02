package app.atemkraft.ui.wissen

import app.atemkraft.data.Glossary
import app.atemkraft.data.TermLinks
import app.atemkraft.domain.BodyLayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Das reine Modell der Begriffe (RN-37, RN-56): 31 Begriffe in zwei Gruppen (19 und 12, die Zahlen der Sprungzeile), jeder
 * Begriff ist ein Sprungziel aus dem Begriff-Blatt (unbekannt = keiner offen, CODE-05), und kein Weg geht still verloren.
 */
class BegriffeContentTest {

    @Test
    fun `31 Begriffe in zwei Gruppen, Spruenge loesen auf, unbekannt keiner`() {
        assertEquals(listOf(19, 12), BegriffeGroup.entries.map { it.terms.size })
        assertEquals(31, BegriffeGroup.entries.sumOf { it.terms.size })
        assertEquals(Glossary.all, BegriffeGroup.entries.flatMap { it.terms })
        assertEquals(listOf(false, true), BegriffeGroup.entries.map { it.lore })
        Glossary.all.forEach { assertEquals(it, begriffFocusOf(it.name)) }
        assertNull(begriffFocusOf(null))
        assertNull(begriffFocusOf("HRV"))
        assertNull(begriffFocusOf("gibt-es-nicht"))
    }

    @Test
    fun `Wege der Begriffe wie RN-56, keiner verloren`() {
        TermLinks.all.forEach { (name, link) ->
            val term = Glossary.all.first { it.name == name }
            val wege = begriffWegeOf(term)
            assertEquals(link.layer, wege.layer)
            if (link.exerciseId != null) assertEquals(link.exerciseId, checkNotNull(wege.exercise) { name }.id)
        }
        val hrv = begriffWegeOf(Glossary.all.first { it.name.startsWith("HRV") })
        assertEquals("Resonanz-Atmung", hrv.exercise?.label)
        val nadis = begriffWegeOf(Glossary.yogaTerms.first { it.name.startsWith("*iḍā*") })
        assertEquals(BodyLayer.ENERGETICS, nadis.layer)
        assertEquals("Nadi Shodhana", nadis.exercise?.label)
        assertEquals(TermLinks.all.size, Glossary.all.count { !begriffWegeOf(it).isEmpty })
    }
}
