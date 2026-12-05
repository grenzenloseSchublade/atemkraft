package app.atemkraft.data

import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Das reine Modell des Muster-Editors ([PatternEdit]): Was nie still verloren gehen darf – ein Entwurf fragt, bis er
 * gespeichert ist, ein bestehendes Muster legt den Stand beim Öffnen einmal als Vorfassung ab, die Speicherliste übersteht
 * den Prozesstod samt Rückgängig, und „Zurücksetzen“ stellt den Öffnungsstand her (F16). Grenzen prüft `FreePatternTest`;
 * Vorlagen, Namen und Lehre sind Gestaltung (Tests verschlankt 2026-12-05).
 */
class PatternEditTest {

    private val suggest: (FreePattern) -> String = PatternNames::formName

    private fun pattern(vararg phases: Pair<FreePhaseType, Int>) = FreePattern(phases.map { (type, seconds) -> FreePhase(type, seconds) })

    private fun template(label: String) = FreePatternTemplates.all.first { it.label == label }

    @Test
    fun `Entwurf und Vorfassung gehen nie still verloren`() {
        // Entwurf fragt, bis er gespeichert ist; danach schreibt er selbst.
        run {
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
        // Ein bestehendes Muster legt den Stand beim Öffnen genau einmal als Vorfassung ab.
        run {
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
        // Die Speicherliste (Prozesstod) trägt alles samt Rückgängig, auch ein Stand von vor der Vorfassung.
        run {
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
        // F16: Zurücksetzen stellt den Öffnungsstand samt Vorfassung von vor dem Öffnen her; Rückgängig holt den Stand davor.
        run {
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
}
