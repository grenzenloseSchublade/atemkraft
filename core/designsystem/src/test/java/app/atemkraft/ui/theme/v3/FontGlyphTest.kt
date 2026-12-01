package app.atemkraft.ui.theme.v3

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.PhaseNames
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer

/**
 * Glyphen der gebündelten Schrift (designsystem-v3 §2, §6): Jedes Zeichen, das die neue Oberfläche
 * schreibt, steht in allen vier Schnitten von Atkinson Hyperlegible – sonst setzt Android es aus der
 * Systemschrift, mitten im Wort sichtbar. Pflicht: die Texte der v3-Module (`strings.xml` von
 * `:core:designsystem` und `feature/<name>`), die Namen der Übungen und die Phasenwörter.
 *
 * Offen ist F3 (Fassung 2019 oder „Next“): Die IAST-Zeichen mit Unterpunkt fehlen der Fassung 2019.
 * Sie brechen den Test nicht, sondern stehen als Liste in der Ausgabe, bis der Eigentümer entscheidet.
 * Liest die Zeichentabelle (`cmap`, Formate 4 und 12) der TTF selbst, ohne Bibliothek.
 */
class FontGlyphTest {

    private val root = listOf(File("../.."), File(".")).first { File(it, "settings.gradle.kts").isFile }
    private val fonts = listOf("regular", "bold", "italic", "bold_italic").map {
        File(root, "core/designsystem/src/main/res/font/atkinson_hyperlegible_$it.ttf")
    }

    @Test
    fun requiredCharactersHaveGlyphs() {
        val required = requiredText().codePoints().toArray().toSet().filter { it.drawn() }.toSortedSet()
        val problems = fonts.flatMap { font ->
            val map = cmap(font.readBytes())
            required.filter { it !in map }.map { "${font.name}: ${String(Character.toChars(it))} U+%04X".format(it) }
        }
        if (problems.isNotEmpty()) fail("Zeichen ohne Glyphe in Atkinson Hyperlegible:\n" + problems.joinToString("\n"))
    }

    @Test
    fun reportIastCoverage() {
        fonts.forEach { font ->
            val map = cmap(font.readBytes())
            val missing = IAST.codePoints().toArray().filter { it !in map }.joinToString(" ") { String(Character.toChars(it)) }
            println("F3 ${font.name}: IAST ohne Glyphe: ${missing.ifEmpty { "keine" }}")
        }
    }

    /** Texte der v3-Module, Übungsnamen und Phasenwörter. */
    private fun requiredText(): String {
        val strings = (listOf(File(root, "core/designsystem")) + (File(root, "feature").listFiles()?.toList() ?: emptyList()))
            .map { File(it, "src/main/res/values/strings.xml") }
            .filter { it.isFile }
            .joinToString("\n") { file ->
                Regex("<(?:string|item)[^>]*>(.*?)</(?:string|item)>", RegexOption.DOT_MATCHES_ALL).findAll(file.readText())
                    .joinToString("\n") { it.groupValues[1].unescaped() }
            }
        val names = BuiltInExercises.all.joinToString("\n") { it.name }
        val phases = listOf(PhaseNames.INHALE, PhaseNames.EXHALE, PhaseNames.HOLD, PhaseNames.HOLD_FULL, PhaseNames.HOLD_EMPTY)
        return strings + names + phases.joinToString("\n") + PHASE_WORDS
    }

    /** Ressourcen-Text ohne Platzhalter und Maskierung (`%1$s`, `\n`, `&amp;`). */
    private fun String.unescaped() = replace(Regex("%\\d\\$[sd]"), "")
        .replace("\\n", "\n")
        .replace("\\'", "'")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")

    /** Sichtbare Zeichen: keine Steuer- und Formatzeichen (Wortverbinder, weiches Trennzeichen), kein Zeilenumbruch. */
    private fun Int.drawn(): Boolean {
        val type = Character.getType(this)
        return type != Character.CONTROL.toInt() && type != Character.FORMAT.toInt() && this != '\n'.code
    }

    /** Code-Punkte mit Glyphe aus der Tabelle `cmap` (Unicode-Teiltabellen, Format 4 und 12). */
    private fun cmap(bytes: ByteArray): Set<Int> {
        val buf = ByteBuffer.wrap(bytes)
        val tables = buf.getShort(4).toInt() and 0xFFFF
        val cmapOffset = (0 until tables).map { 12 + it * 16 }
            .first { String(bytes, it, 4, Charsets.US_ASCII) == "cmap" }
            .let { buf.getInt(it + 8) }
        val subtables = buf.getShort(cmapOffset + 2).toInt() and 0xFFFF
        val out = mutableSetOf<Int>()
        repeat(subtables) { i ->
            val offset = cmapOffset + buf.getInt(cmapOffset + 4 + i * 8 + 4)
            when (buf.getShort(offset).toInt() and 0xFFFF) {
                4 -> format4(buf, offset, out)
                12 -> format12(buf, offset, out)
            }
        }
        return out
    }

    private fun format4(buf: ByteBuffer, base: Int, out: MutableSet<Int>) {
        fun u16(at: Int) = buf.getShort(at).toInt() and 0xFFFF
        val segments = u16(base + 6) / 2
        val ends = base + 14
        val starts = ends + segments * 2 + 2
        val deltas = starts + segments * 2
        val ranges = deltas + segments * 2
        for (s in 0 until segments) {
            val start = u16(starts + s * 2)
            val end = u16(ends + s * 2)
            val delta = u16(deltas + s * 2)
            val rangeOffset = u16(ranges + s * 2)
            for (c in start..end) {
                if (c == 0xFFFF) continue
                val glyph = if (rangeOffset == 0) {
                    (c + delta) and 0xFFFF
                } else {
                    val g = u16(ranges + s * 2 + rangeOffset + (c - start) * 2)
                    if (g == 0) 0 else (g + delta) and 0xFFFF
                }
                if (glyph != 0) out += c
            }
        }
    }

    private fun format12(buf: ByteBuffer, base: Int, out: MutableSet<Int>) {
        val groups = buf.getInt(base + 12)
        repeat(groups) { i ->
            val at = base + 16 + i * 12
            val start = buf.getInt(at)
            val end = buf.getInt(at + 4)
            val glyph = buf.getInt(at + 8)
            for (c in start..end) if (glyph + (c - start) != 0) out += c
        }
    }

    private companion object {
        /** Phasenwörter der neuen Oberfläche (RN-4: ein, halten, aus) und die Zeichen der Bausteine. */
        const val PHASE_WORDS = "ein halten aus Stille „“…·›"

        /** IAST-Zeichen des Sanskrit (TEXT-10), klein und groß. */
        const val IAST = "āīūṛṝḷṃḥṅñṭḍṇśṣĀĪŪṚṜḶṂḤṄÑṬḌṆŚṢ"
    }
}
