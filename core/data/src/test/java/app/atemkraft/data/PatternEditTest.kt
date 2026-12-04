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

        val back = box.undo()
        assertEquals(own.pattern, back.pattern)
        assertEquals(0, back.selected)
        assertFalse(back.undoable)

        // Eine Änderung an der Folge beendet das Zurücknehmen; Auswahl und Name nicht.
        assertTrue(box.select(1).rename("Abends").undoable)
        // Dauer und Name nach der Vorlage bleiben beim Zurücknehmen.
        assertEquals(12, box.withMinutes(12).undo().minutes)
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
        assertEquals(PreviousChange.Keep, saved.previousChange())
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
        assertEquals(PreviousChange.Set(edit.opened), changed.previousChange())
        assertEquals(PreviousChange.Keep, changed.markSaved(3L).setSeconds(0, 5).previousChange())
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
        assertEquals(edit.undo().pattern, restored.undo().pattern)
        // Ohne Punkt zum Zurücknehmen: 21 Felder von 2.11 und 5 für die vorherige Fassung.
        assertEquals(26, PatternEdit.new(suggest).toSaveList().size)
        // Ein Stand von vor der vorherigen Fassung (Startpunkt direkt hinter den 21 Feldern) liest sich weiter.
        val old = edit.toSaveList().take(21) + edit.toSaveList().drop(26).take(3)
        assertEquals(edit.undo().pattern, PatternEdit.fromSaveList(old, suggest).undo().pattern)
    }

    /**
     * F16: „Zurücksetzen“ stellt Folge, Dauer und Name wie beim Öffnen; „Rückgängig“ holt den ganzen Stand davor. Ein
     * bestehendes Muster, das schon geschrieben hat, holt beim Schreiben des Öffnungsstands seine Vorfassung von vor dem
     * Öffnen zurück (hatte es keine, ist danach keine da); der Zustand übersteht den Prozesstod.
     */
    @Test
    fun revertRestoresTheOpenedStateAndThePreviousVersion() {
        val wave = pattern(FreePhaseType.IN to 4, FreePhaseType.OUT to 6)
        val older = PatternVersion(pattern(FreePhaseType.IN to 4, FreePhaseType.OUT to 8), 10, "Abendwelle")
        val edit = PatternEdit.forEdit(suggest, id = 3L, pattern = wave, minutes = 10, name = "Abendwelle", before = older, beforeKnown = true)
        assertFalse(edit.revertable)
        val changed = edit.setSeconds(1, 9).withMinutes(12).rename("Abends").select(0)
        assertTrue(changed.revertable)
        assertEquals(PreviousChange.Set(edit.opened), changed.previousChange())
        val written = changed.markSaved(3L, changed.draft())

        val back = written.revert()
        assertEquals(edit.opened, back.draft())
        assertEquals("Abendwelle", back.name)
        assertEquals(wave.phases.lastIndex, back.selected)
        assertFalse(back.revertable)
        assertEquals(UndoKind.REVERT, back.undoKind)
        assertTrue(back.needsWrite)
        // Wieder der Stand beim Öffnen: Die Vorfassung von vor dem Öffnen kommt zurück, die Sitzung hat keine Spur gelassen.
        assertEquals(PreviousChange.Set(older), back.previousChange())
        val restored = PatternEdit.fromSaveList(back.markSaved(3L, back.draft()).toSaveList(), suggest)
        assertEquals(edit.opened, restored.draft())
        assertEquals(PreviousChange.Set(edit.opened), restored.setSeconds(1, 7).previousChange())

        // Rückgängig: Folge, Dauer, Name und Auswahl wie vor dem Zurücksetzen – bis Dauer oder Name sich wieder ändern.
        val again = back.undo()
        assertEquals(changed.draft(), again.draft())
        assertEquals(0, again.selected)
        assertFalse(back.withMinutes(5).undoable)
        assertFalse(back.rename("x").undoable)

        // Ohne Vorfassung vor dem Öffnen ist danach keine da; ein neues Muster folgt wieder der Form.
        val bare = PatternEdit.forEdit(suggest, id = 4L, pattern = wave, minutes = 10, name = "Abendwelle", before = null, beforeKnown = true)
        val bareWritten = bare.setSeconds(1, 9).let { it.markSaved(4L, it.draft()) }
        assertEquals(PreviousChange.Clear, bareWritten.revert().previousChange())
        val fresh = PatternEdit.new(suggest).setSeconds(1, 8).rename("Abends")
        assertEquals("Langes Ausatmen", fresh.revert().name)
        assertEquals(PreviousChange.Keep, fresh.revert().previousChange())
    }
}
