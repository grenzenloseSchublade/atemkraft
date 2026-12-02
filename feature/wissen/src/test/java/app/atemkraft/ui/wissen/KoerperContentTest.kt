package app.atemkraft.ui.wissen

import app.atemkraft.data.Atlas
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Das reine Modell des Körpers (RN-8 bis RN-10): drei Zonen in fester Reihenfolge mit allem, was die Seite zeigt,
 * Vorgaben aus der Route (unbekannt = Brust & Zwerchfell, Anatomie, CODE-05) und Zurück aus seinem Namen.
 */
class KoerperContentTest {

    @Test
    fun `drei Zonen mit Spueren, Mechanik, Studie mit Quelle und Uebungen`() {
        assertEquals(BodyRegion.entries, Atlas.zones.map { it.region })
        BodyRegion.entries.forEach { region ->
            val zone = koerperZone(region)
            assertTrue(region.name, zone.zone.feel.isNotBlank() && zone.zone.mechanics.isNotBlank())
            assertTrue(region.name, zone.zone.studies.isNotEmpty() && zone.zone.studies.all { it.refs.isNotEmpty() })
            // Jede Übung des Atlas löst auf (keine fällt still weg) und hat ein Wort ohne Klammer für die Pille.
            assertEquals(region.name, zone.zone.exerciseIds, zone.exercises.map { it.id })
            assertTrue(region.name, zone.exercises.none { '(' in it.label })
            assertTrue(region.name, zone.zone.lore.isNotBlank() && zone.zone.loreSource.isNotBlank())
        }
        // Vorsicht nur im Bauch, belegt; die intensive Übung ist markiert.
        assertEquals(listOf(BodyRegion.BELLY), Atlas.zones.filter { it.caution != null }.map { it.region })
        assertTrue(koerperZone(BodyRegion.BELLY).exercises.single { it.id == "feueratmung" }.intense)
        assertFalse(koerperZone(BodyRegion.NOSE_THROAT).exercises.any { it.intense })
        assertEquals("Nadi Shodhana", zoneExercise("nadi-shodhana")?.label)
        assertEquals("Wechselatmung", bracketWord("Nadi Shodhana (Wechselatmung)"))
    }

    @Test
    fun `Vorgaben aus der Route, unbekannte Werte gelten als Vorgabe`() {
        assertEquals(KoerperUiState(BodyRegion.CHEST_DIAPHRAGM, BodyLayer.ANATOMY, sheetOpen = false), koerperInitial(null, null, detail = false))
        assertEquals(KoerperUiState(BodyRegion.CHEST_DIAPHRAGM, BodyLayer.ANATOMY, sheetOpen = true), koerperInitial("LUNGE", "AURA", detail = true))
        assertEquals(KoerperUiState(BodyRegion.BELLY, BodyLayer.ENERGETICS, sheetOpen = false), koerperInitial("BELLY", "ENERGETICS", detail = false))
        assertEquals(WissenBack.MORE, wissenBackOf("MORE"))
        assertEquals(WissenBack.ROOM, wissenBackOf("IRGENDWO"))
        assertEquals(WissenBack.ROOM, wissenBackOf(null))
    }

    @Test
    fun `Energetik nur mit Textstelle, suṣumṇā mit HYP`() {
        assertTrue(Atlas.channels.all { it.source.isNotBlank() })
        assertTrue(Atlas.loreSections.all { it.source.isNotBlank() })
        assertTrue(Atlas.channels.single { it.id == "sushumna" }.source.startsWith("Hatha Yoga Pradipika"))
        assertTrue(zoneExercise(Atlas.ENERGETICS_EXERCISE_ID) != null)
    }
}
