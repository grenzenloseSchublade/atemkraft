package app.atemkraft.ui.theme.v3

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * FARBE-03 für das Designsystem v3: Die Tabelle 1.1 in `docs/konzept/designsystem-v3.md` (Hex und
 * Kontrast gegen Nacht, Schwarz und die eine Fläche F1) wird aus den Tokens in [AtemColors] nachgerechnet (WCAG 2.x,
 * 8 bit je Kanal). Gemeldet wird jede Abweichung des Hex-Werts, jeder Kontrast mehr als 0,05 neben
 * der Tabelle und jeder Wert unter seiner Schwelle: Text und Zeichen 4,5, Rand von Bedienelementen 3;
 * Linie ohne Schwelle (dekorativ). Dazu Text auf Glut und auf Warnung und die eine Fläche mit mindestens 1,3:1 gegen die
 * Nacht (FARBE-08, Entscheid des Eigentümers 2026-12-05: Eine Fläche, die sich nicht abhebt, entfällt).
 */
class ThemeV3ContrastTest {

    private enum class Kind { SURFACE, CONTROL, TEXT }

    private val tokens = mapOf(
        "Surface1" to (AtemColors.Surface1 to Kind.SURFACE),
        "Line" to (AtemColors.Line to Kind.SURFACE),
        "Edge" to (AtemColors.Edge to Kind.CONTROL),
        "Text" to (AtemColors.Text to Kind.TEXT),
        "Text2" to (AtemColors.Text2 to Kind.TEXT),
        "Text3" to (AtemColors.Text3 to Kind.TEXT),
        "Ember" to (AtemColors.Ember to Kind.TEXT),
        "Caution" to (AtemColors.Caution to Kind.TEXT),
        "EvidenceGood" to (AtemColors.EvidenceGood to Kind.TEXT),
        "EvidenceTested" to (AtemColors.EvidenceTested to Kind.TEXT),
        "EvidenceLittle" to (AtemColors.EvidenceLittle to Kind.TEXT),
        "Lore" to (AtemColors.Lore to Kind.TEXT),
        "Still" to (AtemColors.Still to Kind.TEXT),
    )

    /** Gründe in der Reihenfolge der Spalten „vs Nacht“, „vs Schwarz“, „vs F1“ (seit 2026-12-05 eine Fläche). */
    private val grounds = listOf(AtemColors.Night, AtemColors.Black, AtemColors.Surface1)

    @Test
    fun tableMatchesTokens() {
        val rows = tableRows()
        val problems = mutableListOf<String>()
        val hexOnly = mapOf(
            "Night" to AtemColors.Night,
            "Black" to AtemColors.Black,
            "OnEmber" to AtemColors.OnEmber,
        )
        (tokens.keys + hexOnly.keys).forEach { name ->
            val row = rows[name]
            if (row == null) {
                problems += "$name: keine Zeile in Tabelle 1.1"
                return@forEach
            }
            val color = tokens[name]?.first ?: hexOnly.getValue(name)
            if (!row.hex.equals(hex(color), ignoreCase = true)) problems += "$name: Tabelle ${row.hex}, Token ${hex(color)}"
            val kind = tokens[name]?.second ?: return@forEach
            row.values.forEachIndexed { i, cell ->
                if (cell == null) return@forEachIndexed
                val ground = grounds[i]
                if (ground == color) return@forEachIndexed
                val actual = contrast(color, ground)
                if (abs(actual - cell) > TOLERANCE) problems += "$name gegen Grund ${i + 1}: Tabelle $cell, gerechnet ${fmt(actual)}"
            }
            grounds.forEach { ground ->
                val actual = contrast(color, ground)
                val min = when (kind) {
                    Kind.TEXT -> TEXT
                    Kind.CONTROL -> GRAPHIC
                    Kind.SURFACE -> null
                }
                if (min != null && actual < min) problems += "$name auf ${hex(ground)}: ${fmt(actual)} < $min"
            }
        }
        if (problems.isNotEmpty()) fail("Tabelle 1.1 in designsystem-v3.md und AtemColors weichen ab:\n" + problems.joinToString("\n"))
        // Text auf Glut und Warnung (Hauptaktion, Hinweis vor intensiven Übungen).
        assertTrue(contrast(AtemColors.OnEmber, AtemColors.Ember) >= TEXT)
        assertTrue(contrast(AtemColors.OnEmber, AtemColors.Caution) >= TEXT)
        assertTrue("Surface1 gegen Night unter $SURFACE (FARBE-08)", contrast(AtemColors.Surface1, AtemColors.Night) >= SURFACE)
    }

    /**
     * Antipp-Licht (Paket T, 2026-12-09): Das Licht ([TapLight], Glut über `BlendMode.Screen`) liegt über Fläche **und** Wort. Text
     * und Text2 bleiben gedrückt auf Nacht und leiser Fläche ≥ 4,5, Text auf Glut unter dem Glutlicht auch; Fokus (steht, solange er
     * bleibt) hält das für alle Wörter, auch die Warnung. Die Warnung gedrückt auf der leisen Fläche darf für die Dauer des Tipps (≤
     * 450 ms) bis 3 sinken – sonst wäre das Licht dort kaum zu sehen.
     */
    @Test
    fun tapLightKeepsContrast() {
        val problems = mutableListOf<String>()
        fun check(word: Color, ground: Color, light: Color, alpha: Float, min: Double, what: String) {
            val actual = contrast(screen(light, word, alpha), screen(light, ground, alpha))
            if (actual < min) problems += "$what: ${fmt(actual)} < $min"
        }
        listOf(AtemColors.Night, AtemColors.Surface1).forEach { ground ->
            listOf(AtemColors.Text, AtemColors.Text2).forEach { word ->
                check(word, ground, AtemColors.Ember, AtemAlpha.TapPress, TEXT, "gedrückt ${hex(word)} auf ${hex(ground)}")
            }
            listOf(AtemColors.Text, AtemColors.Text2, AtemColors.Caution).forEach { word ->
                check(word, ground, AtemColors.Ember, AtemAlpha.TapFocus, TEXT, "Fokus ${hex(word)} auf ${hex(ground)}")
            }
            check(AtemColors.Caution, ground, AtemColors.Ember, AtemAlpha.TapPress, GRAPHIC, "gedrückt Warnung auf ${hex(ground)}")
        }
        check(AtemColors.OnEmber, AtemColors.Ember, AtemColors.EmberLight, AtemAlpha.TapPress, TEXT, "gedrückt Text auf Glut")
        if (problems.isNotEmpty()) fail("Antipp-Licht nimmt zu viel Kontrast:\n" + problems.joinToString("\n"))
    }

    /** `BlendMode.Screen` mit Deckkraft [alpha] von [light] über [ground] (8 bit je Kanal wie am Gerät). */
    private fun screen(light: Color, ground: Color, alpha: Float): Color {
        fun mix(l: Float, g: Float) = g + alpha * (l + g - l * g - g)
        return Color(mix(light.red, ground.red), mix(light.green, ground.green), mix(light.blue, ground.blue))
    }

    private data class Row(val hex: String, val values: List<Double?>)

    /** Zeilen „| `Token` … | #RRGGBB | Rolle | Bedeutung | vs Nacht | vs Schwarz | vs F1 |“. */
    private fun tableRows(): Map<String, Row> {
        val doc = listOf(File("../../docs/konzept/designsystem-v3.md"), File("docs/konzept/designsystem-v3.md")).first { it.isFile }
        val section = doc.readText().substringAfter("### 1.1 Tokens").substringBefore("### 1.2")
        return section.lines().filter { it.startsWith("| `") }.associate { line ->
            val cells = line.trim('|').split("|").map { it.trim() }
            val name = cells[0].substringAfter('`').substringBefore('`')
            val values = cells.takeLast(grounds.size).map { it.replace(',', '.').toDoubleOrNull() }
            name to Row(cells[1], values)
        }
    }

    private fun hex(color: Color) = "#%06X".format(Locale.ROOT, color.toArgb() and 0xFFFFFF)

    private fun fmt(v: Double) = "%.2f".format(Locale.ROOT, v)

    private fun luminance(color: Color): Double {
        val argb = color.toArgb()
        fun channel(shift: Int): Double {
            val c = ((argb shr shift) and 0xFF) / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    private companion object {
        const val TEXT = 4.5
        const val GRAPHIC = 3.0
        const val SURFACE = 1.3
        const val TOLERANCE = 0.05
    }
}
