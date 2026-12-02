package app.atemkraft.data

import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.PatternLore
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.RandomPatternGenerator
import app.atemkraft.domain.toFreePattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Das reine Modell des Muster-Editors ([PatternEdit]), das 2.11 und die Vorschau v3 teilen: Grenzen, immer
 * eine gewählte Phase, Startpunkt mit Zurücknehmen, die zwei Speicher-Modi samt vorheriger Fassung, Name
 * höchstens 80 Zeichen und der Vorschlagsname nach der Form ([PatternNames], ohne Ziffern).
 */
class PatternEditTest {

    private val suggest: (FreePattern) -> String = PatternNames::formName

    private fun pattern(vararg phases: Pair<FreePhaseType, Int>) = FreePattern(phases.map { (type, seconds) -> FreePhase(type, seconds) })

    private fun template(label: String) = FreePatternTemplates.all.first { it.label == label }

    @Test
    fun staysWithinLimitsAndAlwaysSelectsAPhase() {
        var edit = PatternEdit.new(suggest)
        assertEquals(1, edit.selected)
        repeat(FreePattern.MAX_PHASES) { edit = edit.add(FreePhaseType.HOLD) }
        assertEquals(FreePattern.MAX_PHASES, edit.pattern.phases.size)
        assertFalse(edit.canAdd)
        assertEquals(edit.pattern, edit.add(FreePhaseType.IN).pattern)

        edit = edit.setSeconds(0, 0).setSeconds(1, 99)
        assertEquals(FreePattern.MIN_SECONDS, edit.pattern.phases[0].seconds)
        assertEquals(FreePattern.MAX_SECONDS, edit.pattern.phases[1].seconds)

        // Entfernen bis zur kleinsten gültigen Folge; die Auswahl bleibt in der Folge.
        while (edit.pattern.phases.indices.any(edit::canRemove)) {
            edit = edit.remove(edit.pattern.phases.indices.last(edit::canRemove))
            assertTrue(edit.selected in edit.pattern.phases.indices)
        }
        assertTrue(edit.pattern.isValid())
        assertEquals(edit.selected, edit.select(99).selected)
        assertEquals(30, edit.withMinutes(99).minutes)
        assertEquals(1, edit.withMinutes(0).minutes)
    }

    @Test
    fun templateCanBeTakenBackUntilTheCurveChanges() {
        val own = PatternEdit.new(suggest).setSeconds(1, 8).select(0)
        val box = own.applyTemplate(template("Box"))
        assertEquals("Box", box.template?.label)
        assertTrue(box.undoable)

        val back = box.undoTemplate()
        assertEquals(own.pattern, back.pattern)
        assertEquals(0, back.selected)
        assertFalse(back.undoable)

        // Eine Änderung an der Folge beendet das Zurücknehmen; Auswahl und Name nicht.
        assertTrue(box.select(1).rename("Abends").undoable)
        assertFalse(box.setSeconds(0, 5).undoable)
        assertFalse(box.add(FreePhaseType.IN).undoable)

        // Zurücksetzen wie in 2.11: erst zur selbst geformten Kurve, dann zum Öffnungsstand.
        assertEquals(own.pattern, box.reset().pattern)
        assertEquals(FreePattern.DEFAULT, box.reset().reset().pattern)
    }

    @Test
    fun draftAsksUntilSavedThenWritesItself() {
        val opened = PatternEdit.new(suggest)
        assertFalse(opened.unsavedChanges)
        val changed = opened.setSeconds(1, 8)
        assertTrue(changed.unsavedChanges)
        assertNull(changed.savedId)

        // Diskette: bis zum Schreiben fragt „Zurück“ nicht; scheitert es, wieder ein Entwurf.
        val saving = changed.markSaving()
        assertFalse(saving.unsavedChanges)
        assertTrue(saving.markSaveFailed().unsavedChanges)

        val written = saving.draft()
        val saved = saving.markSaved(7L, written)
        assertTrue(saved.saved)
        assertTrue(saved.announceSaved)
        assertFalse(saved.needsWrite)
        assertNull(saved.previousToKeep())
        assertTrue(saved.setSeconds(0, 5).needsWrite)
        assertFalse(saved.setSeconds(0, 5).unsavedChanges)
    }

    @Test
    fun editingKeepsTheOpenedVersionOnce() {
        val edit = PatternEdit.forEdit(suggest, id = 3L, pattern = pattern(FreePhaseType.IN to 4, FreePhaseType.OUT to 8), minutes = 15, name = "Abendwelle")
        assertTrue(edit.saved)
        assertEquals("Abendwelle", edit.name)
        val changed = edit.setSeconds(1, 9)
        assertTrue(changed.needsWrite)
        assertEquals(edit.opened, changed.previousToKeep())
        assertNull(changed.markSaved(3L).previousToKeep())
        // Ohne Speichern zurück: ein bestehendes Muster fragt nie nach.
        assertFalse(changed.unsavedChanges)
    }

    @Test
    fun nameIsCappedAndFollowsTheForm() {
        val edit = PatternEdit.new(suggest)
        assertEquals("Langes Ausatmen", edit.name)
        assertEquals("Gleichmaß", edit.applyTemplate(template("Box")).name)
        assertEquals("In Stufen", edit.applyTemplate(template("Viloma I")).name)
        assertEquals("Langes Halten", edit.applyTemplate(template("4-7-8")).setSeconds(1, 12).name)
        assertEquals("Langes Einatmen", PatternEdit.new(suggest, pattern(FreePhaseType.IN to 5, FreePhaseType.OUT to 3)).name)

        val long = edit.rename("x".repeat(PatternEdit.NAME_MAX + 1))
        assertEquals(PatternEdit.NAME_MAX, long.name.length)
        assertEquals("Langes Ausatmen", edit.rename("   ").savedName)

        // Ein gespeicherter Formname folgt weiter der Form, ein eigener bleibt.
        val box = template("Box").pattern
        assertEquals("Langes Ausatmen", PatternEdit.forEdit(suggest, 1L, box, 5, "Gleichmaß").setSeconds(2, 8).name)
        assertEquals("Abends lang halten", PatternEdit.forEdit(suggest, 1L, box, 5, "Abends lang halten").setSeconds(2, 8).name)

        // Das Muster des Tages heißt nach Stil und Form, nie mit Ziffern (RN-26 „Ruhig ausklingen“).
        assertEquals("Ruhig ausklingen", PatternNames.dailyTitle(PatternSpec(4.0, 2.0, 6.0, null, activating = false)))
        assertEquals("Sanft wach", PatternNames.dailyTitle(PatternSpec(4.0, null, 3.0, null, activating = true)))
        assertTrue(PatternNames.DAILY_TITLES.none { title -> title.any(Char::isDigit) })
    }

    @Test
    fun nameAndLoreNeverContradict() {
        // Name und Lehre stehen auf derselben Karte (RN-26, RN-27): „Gleichmaß“ nur bei *samāna*,
        // „Langes Ausatmen“ bzw. „Ruhig ausklingen“ nur bei *laṅghana* – über alle Stile des Tagesmusters.
        val lore = mapOf(
            PatternForm.LONG_EXHALE to LoreIds.LANGHANA,
            PatternForm.LONG_INHALE to LoreIds.BRMHANA,
            PatternForm.EVEN to LoreIds.SAMANA,
        )
        (0L until 2000L).map(RandomPatternGenerator::forSeed).forEach { daily ->
            val free = daily.spec.toFreePattern()
            val refs = PatternLore.atemlehreRefs(daily.spec).patternId
            lore[PatternNames.formOf(free)]?.let { assertEquals("${daily.spec}", it, refs) }
            when (PatternNames.dailyTitle(daily.spec)) {
                "Ruhig ausklingen" -> assertEquals("${daily.spec}", LoreIds.LANGHANA, refs)
                "Ruhig im Gleichmaß" -> assertEquals("${daily.spec}", LoreIds.SAMANA, refs)
            }
        }
        assertEquals(PatternForm.LONG_EXHALE, PatternNames.formOf(pattern(FreePhaseType.IN to 4, FreePhaseType.OUT to 5)))
    }

    @Test
    fun saveListKeepsEverythingIncludingTheUndo() {
        val edit = PatternEdit.new(suggest).setSeconds(1, 8).rename("Abends").applyTemplate(template("Box")).markSaved(4L).withMinutes(12)
        val restored = PatternEdit.fromSaveList(edit.toSaveList(), suggest)
        assertEquals(edit.draft(), restored.draft())
        assertEquals(edit.opened, restored.opened)
        assertEquals(edit.snapshot, restored.snapshot)
        assertEquals(edit.sessionKey, restored.sessionKey)
        assertEquals(edit.undoTemplate().pattern, restored.undoTemplate().pattern)
        // Ohne Startpunkt zum Zurücknehmen bleibt das Listenformat von 2.11 (21 Felder).
        assertEquals(21, PatternEdit.new(suggest).toSaveList().size)
    }
}
