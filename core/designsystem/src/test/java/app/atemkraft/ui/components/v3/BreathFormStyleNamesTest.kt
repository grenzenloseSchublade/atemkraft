package app.atemkraft.ui.components.v3

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Die Namen der Atemfiguren sind gespeicherte Werte (`breath_form_name`, CODE-05): Umbenennen oder
 * Umordnen hieße, dass eine gewählte Figur still auf die Glut-Welle zurückfällt. Eingefroren wie die
 * Schlüssel in `SettingsMigrationTest`.
 */
class BreathFormStyleNamesTest {

    @Test
    fun `Namen der Atemfiguren eingefroren, Unbekanntes gilt als Glut-Welle`() {
        assertEquals(listOf("EMBER_WAVE", "LIGHT_PEBBLE", "CURVE_PEN"), BreathFormStyle.entries.map { it.name })
        assertEquals(BreathFormStyle.LIGHT_PEBBLE, breathFormStyleOf("LIGHT_PEBBLE"))
        assertEquals(BreathFormStyle.EMBER_WAVE, breathFormStyleOf(null))
        assertEquals(BreathFormStyle.EMBER_WAVE, breathFormStyleOf("GLUT"))
    }
}
