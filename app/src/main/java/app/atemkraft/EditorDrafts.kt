package app.atemkraft

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.ui.navigation.PatternEditorRoute
import app.atemkraft.ui.navigation.TopTab
import app.atemkraft.ui.navigation.tapTab
import app.atemkraft.ui.patterns.LeaveDialog
import app.atemkraft.ui.patterns.PatternEditorState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.launch

/**
 * Entwürfe des Muster-Editors, die nicht ohne Nachfrage verloren gehen dürfen (F-01, Eigentümer
 * 2026-12-01). Zurück im Editor fragt der Editor selbst („Muster speichern?“, MUSTER-14). Zwei Wege
 * gingen daran vorbei: der erneute Tipp auf den markierten Tab (er räumt den Stapel bis zur
 * Startseite ab, [tapTabKeepingDraft]) und ein Neustart der Activity durch Shortcut oder Erinnerung
 * (`CLEAR_TASK`; statische Shortcuts setzt das System immer so) – auch ein Editor in einem
 * gemerkten Stapel eines anderen Tabs ging dabei verloren.
 *
 * Jeder Editor meldet seinen Zustand unter der Id seines Stapel-Eintrags an ([track]) und meldet
 * sich ab, wenn er bewusst verlassen wird ([release]). Endet die Activity (nicht beim Drehen),
 * wird ein noch ungespeicherter Entwurf zum [orphan] ([finished]); die nächste Oberfläche im selben
 * Prozess fragt dann mit demselben Dialog nach ([EditorDraftDialogs]). Nur im Speicher: Nichts wird
 * dafür geschrieben, ein beendeter Prozess nimmt den Entwurf mit (wie vorher).
 *
 * Nur vom Main-Thread benutzt.
 */
internal class EditorDrafts {
    private val open = HashMap<String, PatternEditorState>()
    private val orphanFlow = MutableStateFlow<PatternEditorState?>(null)
    private var reopening: PatternEditorState? = null

    /** Entwurf einer beendeten Activity, über den noch niemand entschieden hat. */
    val orphan: StateFlow<PatternEditorState?> = orphanFlow.asStateFlow()

    /**
     * Editor im Stapel-Eintrag [entryId] mit [state]. Unveränderte Editoren anderer Einträge fallen
     * heraus – sie zeigen sich beim nächsten Erscheinen wieder an.
     */
    fun track(entryId: String, state: PatternEditorState) {
        open.entries.removeAll { (id, other) -> id != entryId && !other.unsavedChanges }
        open[entryId] = state
    }

    /** Der Editor in [entryId] wurde bewusst verlassen (Zurück, Dialog entschieden). */
    fun release(entryId: String) {
        open.remove(entryId)
    }

    /** Ungespeicherter Entwurf des Editors in [entryId]; null, wenn es keinen gibt. */
    fun unsaved(entryId: String): PatternEditorState? = open[entryId]?.takeIf { it.unsavedChanges }

    /** Die Activity endet endgültig: Ein ungespeicherter Entwurf wird zum [orphan]. */
    fun finished() {
        open.values.firstOrNull { it.unsavedChanges }?.let { orphanFlow.value = it }
        open.clear()
    }

    /** Über den [orphan] ist entschieden (gespeichert oder verworfen); gibt ihn zurück. */
    fun resolve(): PatternEditorState? = orphanFlow.getAndUpdate { null }

    /** „Weiter bearbeiten“: Der [orphan] geht an den Editor, der als Nächstes öffnet ([takeReopened]). */
    fun reopen() {
        reopening = resolve()
    }

    /** Der Entwurf für einen Editor, der mit `restoreDraft` öffnet; null, wenn keiner wartet. */
    fun takeReopened(): PatternEditorState? = reopening.also { reopening = null }
}

/** Id des Muster-Editors im aktuellen Stapel (höchstens einer liegt oben auf); null ohne Editor. */
internal fun NavController.editorEntryId(): String? = runCatching { getBackStackEntry<PatternEditorRoute>() }.getOrNull()?.id

/**
 * Tipp auf einen Tab der Leiste wie [tapTab] – außer, der Tipp gilt dem markierten Tab und in
 * seinem Stapel liegt ein Editor mit ungespeichertem Entwurf: Dann bleibt alles stehen und es kommt
 * true zurück; der Aufrufer fragt nach ([EditorDraftDialogs]). Sonst false.
 */
internal fun NavController.tapTabKeepingDraft(route: TopTab, selected: Boolean, drafts: EditorDrafts): Boolean {
    if (selected && editorEntryId()?.let(drafts::unsaved) != null) return true
    tapTab(route.route, selected)
    return false
}

/**
 * Die Nachfragen zu Entwürfen im Rahmen der App, beide mit dem Dialog des Editors ([LeaveDialog]:
 * „Muster speichern?“, Verwerfen · Speichern):
 * - [leaveTab]: Re-Tap auf diesen Tab über einem ungespeicherten Entwurf ([tapTabKeepingDraft]).
 *   Speichern legt das Muster an wie die Diskette, danach (wie Verwerfen) geht es zur Startseite des
 *   Tabs; Wegtippen lässt alles stehen. Der Aufrufer hält den Tab mit `rememberSaveable` (Drehen).
 * - [EditorDrafts.orphan]: Entwurf einer beendeten Activity (Shortcut, Erinnerung). Speichern legt
 *   ihn an, Verwerfen lässt ihn fallen; Wegtippen öffnet ihn wieder im Editor – wie „weiter
 *   bearbeiten“ im Editor.
 */
@Composable
internal fun EditorDraftDialogs(
    navController: NavController,
    drafts: EditorDrafts,
    repository: SavedPatternsRepository,
    scope: CoroutineScope,
    leaveTab: TopTab?,
    onLeaveTabChange: (TopTab?) -> Unit,
) {
    // Wie die Diskette im Editor: ein Eintrag mit Folge, Dauer und Name (MUSTER-14).
    val save: (PatternEditorState) -> Unit = { state ->
        val draft = state.draft()
        scope.launch { repository.saveCustom(draft.pattern, draft.minutes, draft.name) }
    }
    leaveTab?.let { tab ->
        val leave: (Boolean) -> Unit = { keep ->
            onLeaveTabChange(null)
            navController.editorEntryId()?.let { id ->
                if (keep) drafts.unsaved(id)?.let(save)
                drafts.release(id)
            }
            navController.tapTab(tab.route, selected = true)
        }
        LeaveDialog(onSave = { leave(true) }, onDiscard = { leave(false) }, onDismiss = { onLeaveTabChange(null) })
    }
    val orphan by drafts.orphan.collectAsStateWithLifecycle()
    if (orphan != null && leaveTab == null) {
        LeaveDialog(
            onSave = { drafts.resolve()?.let(save) },
            onDiscard = { drafts.resolve() },
            onDismiss = {
                drafts.reopen()
                navController.navigate(PatternEditorRoute(restoreDraft = true))
            },
        )
    }
}
