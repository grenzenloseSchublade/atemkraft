package app.atemkraft.ui.wissen

import androidx.compose.runtime.saveable.SaverScope
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.LearnContent
import app.atemkraft.data.Pranayama
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.Vayu
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Das reine Modell der Yoga-Lehre (RN-38): Abschnitte in der Reihenfolge der Tafel, Sprünge (Abschnitt, Muster-Karte,
 * unbekannt = von oben, CODE-05), Techniken zum Üben und zum Verstehen (der Satz „Sieben zum Üben, drei zum Verstehen“ bleibt
 * wahr), Muster ohne „z. B.“, Wege des Zeitstrahls und die Verweise „Üben mit“ ohne stillen Verlust; die Kapitel (Sprung,
 * Reihenfolge, je ein Satz) und ihre Lesestellen, die Drehen und Neuerstellen überstehen.
 */
class LehreContentTest {

    @Test
    fun `Abschnitte in der Reihenfolge von RN-38, Spruenge loesen auf, unbekannt von oben`() {
        assertEquals(
            listOf("phasen", "vayus", "regeln", "grundlagen", "techniken", "muster", "einfluesse", "quellen", "zeit"),
            YogaLehre.anchors,
        )
        YogaLehre.anchors.forEach { assertEquals(LehreFocus(anchor = it), lehreFocusOf(it)) }
        Atemlehre.patterns.forEach { assertEquals(LehreFocus(YogaLehre.PATTERNS, it.id), lehreFocusOf(it.id)) }
        assertEquals(LehreFocus(), lehreFocusOf(null))
        assertEquals(LehreFocus(), lehreFocusOf("gibt-es-nicht"))
        assertEquals(Vayu.PRANA, vayuOf(null))
        assertEquals(Vayu.APANA, vayuOf("APANA"))
        assertEquals(Vayu.PRANA, vayuOf("WIND"))
    }

    @Test
    fun `Techniken, Muster, Regeln und Zeitstrahl ohne Verlust`() {
        val practice = practiceTechniques()
        val understanding = understandingTechniques()
        assertEquals(7, practice.size)
        assertEquals(3, understanding.size)
        assertEquals(Pranayama.techniques.size, practice.size + understanding.size)
        // Jede Übung einer Technik löst auf; Viloma hat zwei Knöpfe „I“ und „II“, die Feueratmung ist intensiv.
        practice.forEach { row ->
            assertEquals(row.title, listOfNotNull(row.technique.exerciseId) + row.technique.moreExerciseIds, row.practice.map { it.id })
            assertTrue(row.title, row.meta.startsWith("*") && '(' !in row.title)
        }
        val viloma = practice.single { it.technique.id == "viloma" }
        assertEquals(listOf("I", "II"), viloma.practice.map { practiceWord(viloma, it) })
        assertTrue(practice.single { it.technique.id == "kapalabhati" }.intense)
        assertEquals("*kapālabhāti*", practice.single { it.technique.id == "kapalabhati" }.meta)
        // Muster: Takt ohne „z. B.“, alle Verweise lösen auf (das Muster des Tages ist ein Blatt).
        Atemlehre.patterns.forEach { pattern ->
            assertTrue(pattern.id, "z. B." !in patternMeta(pattern) && patternMeta(pattern).startsWith(pattern.linkName))
            assertEquals(pattern.id, pattern.exerciseIds.size, practiceLinks(pattern.exerciseIds).size)
        }
        assertTrue(practiceLinks(listOf(ExerciseIds.DAILY)).single() == PracticeLink.Daily)
        Atemlehre.influences.forEach { assertEquals(it.label, it.exerciseIds.size, practiceLinks(it.exerciseIds).size) }
        // Je Grundregel eine Rhythmuskurve.
        assertEquals(Atemlehre.rules.size, RULE_PATTERNS.size)
        (RULE_PATTERNS + SAMANA_PATTERN).forEach { assertNotNull(it, Atemlehre.pattern(it)) }
        // Zeitstrahl: fünf Punkte, jeder mit Weg; Lehre springt in die Seite, Buteyko ist zum Lesen, Forschung hat ihre Stufe.
        assertEquals(5, LearnContent.history.size)
        val links = LearnContent.history.map { historyLink(it) }
        assertEquals(HistoryLink.Section(YogaLehre.VAYUS), links[0])
        assertEquals(HistoryLink.Section(YogaLehre.PHASES), links[1])
        assertTrue(links[2] is HistoryLink.Practice)
        assertTrue(links[3] is HistoryLink.Read)
        assertTrue(links[4] is HistoryLink.Practice)
        LearnContent.history.filter { it.research }.forEach { assertNotNull(it.title, historyEvidence(it)) }
    }

    @Test
    fun `Kapitel - Sprung, Reihenfolge, ein Satz je Kapitel, Lesestellen ueberstehen das Neuerstellen`() {
        assertEquals(YogaLehre.PATTERNS, lehreChapterOf(LoreIds.LANGHANA))
        assertEquals(YogaLehre.VAYUS, lehreChapterOf(YogaLehre.VAYUS))
        assertNull(lehreChapterOf("gibt-es-nicht"))
        assertEquals(YogaLehre.PHASES, lehreChapter("gibt-es-nicht"))
        assertEquals(YogaLehre.anchors.drop(1) + listOf(null), YogaLehre.anchors.map(::nextChapter))
        assertEquals(YogaLehre.anchors, YogaLehre.chapterLines.keys.toList())
        // Lesestellen: letztes Kapitel, Scrollstand, offene Zeilen und vāyu kommen aus dem Zustand der Activity zurück.
        val key = LehreReading.rowKey(LehreReading.KIND_PATTERN, LoreIds.LANGHANA)
        val reading = LehreReading().apply {
            opened(YogaLehre.PATTERNS)
            keepScroll(YogaLehre.PATTERNS, SCROLL_PX)
            setOpen(key, true)
            vayu = Vayu.APANA.name
        }
        val saved = with(LehreReading.Saver) { SaverScope { true }.save(reading) }
        val restored = LehreReading.Saver.restore(checkNotNull(saved))!!
        assertEquals(YogaLehre.PATTERNS, restored.last)
        assertEquals(SCROLL_PX, restored.scrollOf(YogaLehre.PATTERNS))
        assertEquals(0, restored.scrollOf(YogaLehre.VAYUS))
        assertTrue(restored.isOpen(key))
        assertEquals(Vayu.APANA.name, restored.vayu)
        restored.setOpen(key, false)
        assertFalse(restored.isOpen(key))
        assertNull(LehreReading().last)
    }

    private companion object {
        const val SCROLL_PX = 1234
    }
}
