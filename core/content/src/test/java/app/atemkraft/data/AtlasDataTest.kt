package app.atemkraft.data

import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.breathRhythm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Daten für Wissen v3 aus vorhandenen Inhalten: Zonen der Körperfigur in fester Reihenfolge mit der Zone einer Übung
 * (Band „Am Körper“ der Tafel), Routenwerte mit Vorgabe (CODE-05) und die Rhythmuskurve der elf Muster-Karten.
 * Querverweise und Textregeln prüft ContentRulesTest.
 */
class AtlasDataTest {

    @Test
    fun `drei Zonen, Zone einer Übung und Routenwerte`() {
        assertEquals(BodyRegion.entries, Atlas.zones.map { it.region })
        assertEquals(BodyRegion.NOSE_THROAT, Atlas.regionOf("nadi-shodhana"))
        assertEquals(BodyRegion.CHEST_DIAPHRAGM, Atlas.regionOf("zwerchfell"))
        assertEquals(BodyRegion.BELLY, Atlas.regionOf("feueratmung"))
        assertNull(Atlas.regionOf("sitali"))
        assertEquals(listOf(BodyRegion.BELLY), Atlas.zones.filter { it.caution != null }.map { it.region })
        assertNull(BodyRegion.fromName("KOPF"))
        assertEquals(BodyLayer.ANATOMY, BodyLayer.fromName("unbekannt"))
        assertEquals(BodyLayer.ENERGETICS, BodyLayer.fromName("ENERGETICS"))
    }

    @Test
    fun `Rhythmuskurve jeder Muster-Karte schließt und dauert wie ihr Bild`() {
        Atemlehre.patterns.forEach { pattern ->
            val rhythm = pattern.breathRhythm()
            assertEquals(pattern.id, (pattern.rhythm.sumOf { it.seconds } * 1000).toLong(), rhythm.cycleMillis)
            assertEquals(pattern.id, rhythm.steps.first().level.from, rhythm.steps.last().level.to)
            rhythm.steps.zipWithNext().forEach { (a, b) -> assertEquals(pattern.id, a.level.to, b.level.from) }
        }
        val viloma = checkNotNull(Atemlehre.pattern(LoreIds.VILOMA_EIN)).breathRhythm()
        assertEquals(listOf(0f, 1f / 3, 1f / 3, 2f / 3, 2f / 3, 1f, 0f), listOf(0f) + viloma.steps.map { it.level.to })
    }
}
