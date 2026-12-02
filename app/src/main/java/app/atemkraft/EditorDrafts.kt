package app.atemkraft

import app.atemkraft.data.DraftHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Entwürfe des Muster-Editors, die nicht ohne Nachfrage verloren gehen dürfen (F-01, Eigentümer
 * 2026-12-01). Zurück im Editor fragt der Editor selbst („Muster speichern?“, MUSTER-14). Zwei Wege
 * gingen daran vorbei: „Zurück in den Raum“ über einem Editor im Stapel und ein Neustart der Activity
 * durch Shortcut oder Erinnerung (`CLEAR_TASK`; statische Shortcuts setzt das System immer so).
 *
 * Jeder Editor meldet seinen Zustand ([DraftHandle]: die Sitzung des Editors) unter der Id seines
 * Stapel-Eintrags an ([track]) und meldet sich ab, wenn er bewusst verlassen wird ([release]). Endet
 * die Activity (nicht beim Drehen), wird jeder noch ungespeicherte Entwurf zum [orphans]-Eintrag
 * ([finished]); die nächste Oberfläche im selben Prozess fragt dann nach, einen nach dem anderen
 * (`DraftQuestion` in [AtemraumApp]). Nur im Speicher: Nichts wird dafür geschrieben, ein beendeter
 * Prozess nimmt die Entwürfe mit (wie vorher).
 *
 * Nur vom Main-Thread benutzt.
 */
internal class EditorDrafts {
    private val open = LinkedHashMap<String, DraftHandle>()
    private val orphanFlow = MutableStateFlow<List<DraftHandle>>(emptyList())
    private var reopening: DraftHandle? = null

    /** Entwürfe beendeter Activities, über die noch niemand entschieden hat; gefragt wird nach dem ersten. */
    val orphans: StateFlow<List<DraftHandle>> = orphanFlow.asStateFlow()

    /**
     * Editor im Stapel-Eintrag [entryId] mit [state]. Unveränderte Editoren anderer Einträge fallen
     * heraus – sie zeigen sich beim nächsten Erscheinen wieder an.
     */
    fun track(entryId: String, state: DraftHandle) {
        open.entries.removeAll { (id, other) -> id != entryId && !other.unsavedChanges }
        open[entryId] = state
    }

    /** Der Editor in [entryId] wurde bewusst verlassen (Zurück, Dialog entschieden). */
    fun release(entryId: String) {
        open.remove(entryId)
    }

    /** Ungespeicherter Entwurf des Editors in [entryId]; null, wenn es keinen gibt. */
    fun unsaved(entryId: String): DraftHandle? = open[entryId]?.takeIf { it.unsavedChanges }

    /** Die Activity endet endgültig: Jeder ungespeicherte Entwurf wird zum [orphans]-Eintrag. */
    fun finished() {
        open.values.filter { it.unsavedChanges }.forEach(::keep)
        open.clear()
    }

    /** [state] wartet (wieder) auf eine Entscheidung, etwa weil sein Speichern scheiterte. */
    fun keep(state: DraftHandle) {
        orphanFlow.update { if (state in it) it else it + state }
    }

    /**
     * Über den ersten der [orphans] ist entschieden (gespeichert, verworfen oder wieder geöffnet); gibt ihn zurück. Ein
     * Editor-Eintrag, der noch auf ihn zeigt, fällt mit heraus – sonst käme er beim Ende der Activity wieder ([finished]).
     */
    fun resolve(): DraftHandle? = orphanFlow.value.firstOrNull()?.also { first ->
        orphanFlow.update { it - first }
        open.values.removeAll { it === first }
    }

    /** „Weiter bearbeiten“: Der erste der [orphans] geht an den Editor, der als Nächstes öffnet ([takeReopened]). */
    fun reopen() {
        reopening = resolve()
    }

    /** Der Entwurf für einen Editor, der mit `restoreDraft` öffnet; null, wenn keiner wartet. */
    fun takeReopened(): DraftHandle? = reopening.also { reopening = null }
}
