package app.atemkraft.ui.theme.v3

import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer

/**
 * Zahlen-Stil (TYPO-04): Laufende Zahlen springen nicht in der Breite, weil der Stil das OpenType-Merkmal „tnum“
 * einschaltet ([tabularFigures]). Das hilft nur, wenn die gebündelte Schrift es auch hat – der Test liest es aus den
 * Dateien selbst (GSUB-Merkmal „tnum“, Ersetzung jeder Ziffer, Vorschub in `hmtx`), ohne Bibliothek. Fällt das
 * Merkmal bei einem Update der Schrift weg, bricht er, statt dass die Zahlen unbemerkt wieder springen.
 */
class TabularFiguresTest {

    private val root = listOf(File("../.."), File(".")).first { File(it, "settings.gradle.kts").isFile }

    @Test
    fun digitsAreEqualWidthWithTnum() {
        listOf("regular", "bold").forEach { cut ->
            val font = Font(File(root, "core/designsystem/src/main/res/font/atkinson_hyperlegible_$cut.ttf").readBytes())
            val digits = ('0'..'9').map { font.glyph(it.code) }
            val tnum = font.tnum()
            assertTrue("$cut: „tnum“ ersetzt nicht jede Ziffer", digits.all { it in tnum })
            val widths = digits.map { font.advance(tnum.getValue(it)) }.toSet()
            assertEquals("$cut: Ziffern mit „tnum“ ungleich breit: $widths", 1, widths.size)
        }
    }

    @Test
    fun numberStylesUseTnum() {
        assertEquals("tnum", AtemNumbers.Large.fontFeatureSettings)
        assertEquals(FontWeight.Normal, AtemNumbers.Large.fontWeight)
        assertEquals("tnum", AtemTypography.bodyMedium.tabularFigures().fontFeatureSettings)
    }

    /** Die nötigen Tabellen einer TTF: `cmap` (Format 4), `hhea`/`hmtx`, `GSUB` (Ersetzung Typ 1, auch über Typ 7). */
    private class Font(bytes: ByteArray) {
        private val buf = ByteBuffer.wrap(bytes)
        private val tables = (0 until u16(4)).associate { i ->
            String(bytes, 12 + i * 16, 4, Charsets.US_ASCII) to buf.getInt(12 + i * 16 + 8)
        }

        private fun u16(at: Int) = buf.getShort(at).toInt() and 0xFFFF

        fun glyph(code: Int): Int {
            val cmap = tables.getValue("cmap")
            val sub = (0 until u16(cmap + 2)).map { cmap + buf.getInt(cmap + 4 + it * 8 + 4) }.first { u16(it) == 4 }
            val segments = u16(sub + 6) / 2
            val ends = sub + 14
            val starts = ends + segments * 2 + 2
            val deltas = starts + segments * 2
            val ranges = deltas + segments * 2
            val s = (0 until segments).first { u16(ends + it * 2) >= code }
            val start = u16(starts + s * 2)
            check(start <= code) { "U+%04X fehlt".format(code) }
            val rangeOffset = u16(ranges + s * 2)
            val delta = u16(deltas + s * 2)
            return if (rangeOffset == 0) (code + delta) and 0xFFFF else (u16(ranges + s * 2 + rangeOffset + (code - start) * 2) + delta) and 0xFFFF
        }

        fun advance(glyph: Int): Int {
            val metrics = u16(tables.getValue("hhea") + 34)
            return u16(tables.getValue("hmtx") + 4 * minOf(glyph, metrics - 1))
        }

        /** Ersetzungen des Merkmals „tnum“: Glyphe → Glyphe. */
        fun tnum(): Map<Int, Int> {
            val gsub = tables.getValue("GSUB")
            val features = gsub + u16(gsub + 6)
            val lookups = gsub + u16(gsub + 8)
            val indices = (0 until u16(features))
                .filter { String(buf.array(), features + 2 + it * 6, 4, Charsets.US_ASCII) == "tnum" }
                .flatMap { i ->
                    val feature = features + u16(features + 2 + i * 6 + 4)
                    (0 until u16(feature + 2)).map { u16(feature + 4 + it * 2) }
                }
            val out = mutableMapOf<Int, Int>()
            indices.forEach { index ->
                val lookup = lookups + u16(lookups + 2 + index * 2)
                val type = u16(lookup)
                repeat(u16(lookup + 4)) { k ->
                    var sub = lookup + u16(lookup + 6 + k * 2)
                    val real = if (type == EXTENSION) u16(sub + 2).also { sub += buf.getInt(sub + 4) } else type
                    if (real == SINGLE) single(sub, out)
                }
            }
            return out
        }

        private fun single(sub: Int, out: MutableMap<Int, Int>) {
            val covered = coverage(sub + u16(sub + 2))
            when (u16(sub)) {
                1 -> covered.forEach { out[it] = (it + buf.getShort(sub + 4)) and 0xFFFF }
                2 -> covered.forEachIndexed { i, g -> out[g] = u16(sub + 6 + i * 2) }
            }
        }

        private fun coverage(at: Int): List<Int> = when (u16(at)) {
            1 -> (0 until u16(at + 2)).map { u16(at + 4 + it * 2) }
            else -> (0 until u16(at + 2)).flatMap { u16(at + 4 + it * 6)..u16(at + 6 + it * 6) }
        }
    }

    private companion object {
        const val SINGLE = 1
        const val EXTENSION = 7
    }
}
