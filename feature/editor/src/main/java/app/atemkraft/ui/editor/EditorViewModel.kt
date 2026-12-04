package app.atemkraft.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.CueSettings
import app.atemkraft.data.DraftHandle
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.PatternEdit
import app.atemkraft.data.PatternNames
import app.atemkraft.data.PatternVersion
import app.atemkraft.data.PreviousChange
import app.atemkraft.data.SafetySettings
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.playback.engine.SessionPlanFactory
import app.atemkraft.ui.theme.v3.AtemMotion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Woher der Editor kam und wie Zurück heißt (Name in `EditorRoute.back`; unbekannt = Meins, CODE-05): Meins („Neues
 * Muster“, ✎, „Selbst gestalten ›“ über Meins), „Alle Übungen“ („Selbst gestalten ›“ über der Liste), eine Tafel
 * (✎ der Muster-Tafel, „Als eigenes Muster anpassen ›“ der Tafel des Tagesmusters), der Raum („Weiter bearbeiten“ in
 * der Nachfrage zu einem verwaisten Entwurf, F-01), Wissen, das Logbuch oder die Yoga-Lehre („Selbst anpassen“ im Blatt
 * Muster des Tages über der Lehre: Der Editor legt sich obenauf, Zurück führt an die Lesestelle, 2026-12-04).
 */
enum class EditorBack { MINE, LIST, PLATE, ROOM, KNOWLEDGE, LOG, LORE }

/** [EditorBack] aus seinem Namen; unbekannt oder leer: Meins (CODE-05). */
fun editorBackOf(name: String?): EditorBack = EditorBack.entries.firstOrNull { it.name == name } ?: EditorBack.MINE

/**
 * Zustand des Editors: lädt (Name schon bekannt, SA-28), wartet auf den Startpunkt eines neuen Musters (RN-52), steht oder
 * fehlt (gelöschtes Muster, verlorener Entwurf: zurück, CODE-05).
 */
sealed interface EditorUiState {
    /** Ein gespeichertes Muster wird gelesen: Kopf mit Zurück und [title] als Name. */
    data class Loading(val title: String?) : EditorUiState

    /**
     * Der Editor: [edit] der Stand ([PatternEdit]: Folge, Auswahl, Dauer, Name, Speicher-Modus). „Danach Stille“:
     * [silenceDefault] die Vorgabe aus den Einstellungen in Minuten (0 = aus; null, solange sie nicht gelesen ist),
     * [silenceChoice] die eigene Wahl (null = Vorgabe; beim bestehenden Muster gespeichert, im Entwurf nur hier).
     * [askFirst]: Vor dem Beginnen kommt die Sicherheitsfrage (intensiv, nicht bestätigt oder immer gewünscht).
     */
    class Ready(
        val edit: PatternEdit,
        val silenceDefault: Int?,
        val silenceChoice: Int?,
        val askFirst: Boolean,
    ) : EditorUiState {
        /** Die Übung, die „Beginnen“ startet (Folge und Dauer der Seite). */
        val exercise: Exercise get() = edit.exercise()

        /** Minuten Stille nach dem Atmen, wie die Zeile sie zeigt; null, solange die Vorgabe nicht gelesen ist. */
        val silenceMinutes: Int? get() = silenceDefault?.let { (silenceChoice ?: it).coerceIn(AdjustLimits.SILENCE_MINUTES) }

        /** Ist ein Entwurf (noch nicht in „Meins“ und nicht gerade beim Anlegen)? Dann steht die Diskette im Kopf. */
        val draft: Boolean get() = edit.savedId == null && !edit.savePending
    }

    /**
     * Neues Muster aus Meins (RN-52): Hinter dem Blatt „Startpunkt“ liegt ein leerer Editor, nichts ist gewählt und nichts
     * angelegt. Die Wahl ([EditorViewModel.pickStart]) macht daraus einen Entwurf; Schließen führt zurück.
     */
    data object Choosing : EditorUiState

    /** Das Muster gibt es nicht (mehr): Die Seite geht zurück. */
    data object Missing : EditorUiState
}

/**
 * Eine Sitzung des Editors: der Stand ([edit]) und im Entwurf die Wahl „Danach Stille“ ([draftSilence], null = Vorgabe).
 * Sie ist der [DraftHandle], den die Schale bei `EditorDrafts` anmeldet: Endet die Activity mit einem ungespeicherten
 * Entwurf, fragt die nächste Oberfläche nach (F-01, 2.12), und „Weiter bearbeiten“ öffnet genau diese Sitzung wieder.
 * Schreibvorgänge laufen nacheinander ([lock]); Lesen und Ändern geht von jedem Thread ([MutableStateFlow]).
 */
class EditorSession internal constructor(initial: PatternEdit, draftSilence: Int? = null) : DraftHandle {
    internal val edit = MutableStateFlow(initial)
    internal val draftSilence = MutableStateFlow(draftSilence)
    internal val lock = Mutex()

    override val unsavedChanges: Boolean get() = edit.value.unsavedChanges

    override fun draft(): PatternVersion = edit.value.draft()

    override fun markSaving() = edit.update { it.markSaving() }

    override fun markSaveFailed() = edit.update { it.markSaveFailed() }
}

/**
 * ViewModel des Muster-Editors (RN-27, adr-nachtrag §3 `EditorViewModel`) mit dem Verhalten von 2.11
 * (`PatternEditorDestination`, MUSTER-14, DECISIONS 2026-11-07):
 *
 * Startwerte aus der Route ([saved]): ohne Muster ein neues (4·6, 5 min); mit `start` erst das Blatt „Startpunkt“ über
 * einem leeren Editor ([EditorUiState.Choosing], RN-52; die Wahl gibt die Folge); mit `daily` (Folge in Textform) das
 * Muster des Tages als freie Folge; mit `patternId` das gespeicherte Muster ([SavedPatternsRepository.loadForEdit], samt
 * der Dauer, die seine Tafel zeigt) – fehlt es, ist der Zustand [EditorUiState.Missing]. Mit `restoreDraft` holt
 * [reopened] den Entwurf einer beendeten Activity zum Weiterbearbeiten (F-01, `EditorDrafts.takeReopened`); wartet keiner
 * (mehr), ist es Missing. Der Vorschlagsname folgt der Form ([PatternNames.formName], nie Ziffern). Der Stand übersteht
 * Drehen und Prozesstod im [saved] (Listenformat von 2.11, [PatternEdit.toSaveList]).
 *
 * Speichern: Ein **Entwurf** legt das Muster nur auf Wunsch an ([save], Diskette oder „Speichern“ im Dialog; ein
 * Doppeltipp legt eins an, [PatternEdit.savePending]); danach ist er im selben Editor ein bestehendes Muster. Ein
 * **bestehendes Muster** schreibt jede Änderung selbst ([SavedPatternsRepository.update]): entprellt
 * [AtemMotion.AutoSaveSettle] nach der letzten Änderung, sofort beim Verlassen ([flush]: Zurück, Hintergrund, Ende des
 * ViewModels) und vor dem Beginnen ([start]); das erste Schreiben legt den Stand beim Öffnen als vorherige Fassung ab und
 * räumt Dauer und Phasen der Tafel-Anpassung weg (das Repository), „Danach Stille“ bleibt; schreibt sie wieder den Stand
 * beim Öffnen ([revert]), kommt die vorherige Fassung von vor dem Öffnen zurück. Geschrieben wird im [appScope]
 * (Zurück direkt nach einer Änderung verliert nichts), nacheinander, immer der Stand, wenn das Schreiben dran ist.
 * Scheitert das Anlegen, ist es wieder ein Entwurf (der Fehler geht weiter an den App-Scope, wie 2.11); ein
 * gescheitertes Aktualisieren holt das nächste Schreiben nach; fehlt das Muster beim Aktualisieren, ist es Missing.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModel(
    private val patterns: SavedPatternsRepository,
    private val settings: SettingsRepository,
    private val appScope: CoroutineScope,
    private val saved: SavedStateHandle,
    reopened: () -> DraftHandle? = { null },
) : ViewModel() {

    private val patternId: Long? = saved.get<Long>(PATTERN_KEY)?.takeIf { it > 0L }
    private val title: String? = saved.get<String>(TITLE_KEY)
    private val mode = MutableStateFlow(Mode.EDIT)
    private val sessionState = MutableStateFlow<EditorSession?>(null)

    /** Eigene Wahl „Danach Stille“ eines bestehenden Musters seit dem Öffnen (sie wartet nicht auf den DataStore). */
    private val ownSilence = MutableStateFlow<Choice?>(null)

    /** Die Sitzung, sobald der Stand steht (für die Anmeldung bei `EditorDrafts`); null, solange das Muster lädt. */
    val session: StateFlow<EditorSession?> = sessionState.asStateFlow()

    init {
        val list = saved.get<ArrayList<Any>>(EDIT_KEY)
        when {
            // Nach dem Prozesstod: Ein Anlegen, das noch lief, ist verloren – wieder ein Entwurf (wie 2.11).
            list != null -> sessionState.value = EditorSession(
                PatternEdit.fromSaveList(list, PatternNames::formName).let { if (it.savePending) it.markSaveFailed() else it },
                saved.get<Int>(SILENCE_KEY),
            )

            saved.get<Boolean>(RESTORE_KEY) == true -> {
                val draft = reopened() as? EditorSession
                if (draft != null) sessionState.value = draft else mode.value = Mode.MISSING
            }

            patternId != null -> viewModelScope.launch {
                val found = patterns.loadForEdit(patternId)
                if (found == null) {
                    mode.value = Mode.MISSING
                } else {
                    sessionState.value = EditorSession(
                        PatternEdit.forEdit(PatternNames::formName, found.id, found.pattern, found.minutes, found.exercise.name, before = found.previous, beforeKnown = true),
                    )
                }
            }

            saved.get<Boolean>(START_KEY) == true -> mode.value = Mode.CHOOSING

            else -> {
                val start = FreePattern.parse(saved.get<String>(DAILY_KEY))
                sessionState.value = EditorSession(PatternEdit.new(PatternNames::formName, start ?: FreePattern.DEFAULT))
            }
        }
        // Stand und Stille-Wahl gesichert (Drehen ohne ViewModel, Prozesstod).
        viewModelScope.launch {
            sessionState.filterNotNull().flatMapLatest { s -> combine(s.edit, s.draftSilence) { edit, silence -> edit to silence } }.collect { (edit, silence) ->
                saved[EDIT_KEY] = ArrayList(edit.toSaveList())
                saved[SILENCE_KEY] = silence
            }
        }
        // Auto-Speichern eines bestehenden Musters: erst wenn es eine Weile still steht.
        viewModelScope.launch {
            sessionState.filterNotNull()
                .flatMapLatest { s -> s.edit.map { edit -> edit.draft().takeIf { edit.savedId != null } } }
                .distinctUntilChanged()
                .collectLatest { draft ->
                    if (draft != null && current()?.needsWrite == true) {
                        delay(AtemMotion.AutoSaveSettle)
                        flush()
                    }
                }
        }
    }

    private val silenceDefault: Flow<Int> = combine(settings.sessionDisplay.map { it.silenceAfter }, settings.meditationSettings) { on, still ->
        if (on) SessionPlanFactory.stillnessMinutes(still) else 0
    }.distinctUntilChanged()

    /** Gespeicherte Wahl „Danach Stille“ des bestehenden Musters (null = Vorgabe), im Entwurf die der Sitzung. */
    private val silenceChoice: Flow<Int?> = sessionState.flatMapLatest { s ->
        // Ohne Sitzung (lädt, fehlt) keine Wahl – der Zustand steht trotzdem (Loading, Missing).
        s?.edit?.map { it.savedId }?.distinctUntilChanged()?.flatMapLatest { id ->
            if (id == null) {
                s.draftSilence
            } else {
                combine(settings.exerciseSilence(ExerciseIds.saved(id)), ownSilence) { stored, own -> if (own != null) own.minutes else stored }
            }
        } ?: flowOf(null)
    }

    private val editFlow: Flow<PatternEdit?> = sessionState.flatMapLatest { it?.edit ?: flowOf(null) }

    val state: StateFlow<EditorUiState> = combine(
        editFlow,
        silenceDefault,
        silenceChoice,
        settings.safetySettings,
        mode,
    ) { edit, default, choice, safety: SafetySettings, now ->
        when {
            now == Mode.MISSING -> EditorUiState.Missing
            edit == null && now == Mode.CHOOSING -> EditorUiState.Choosing
            edit == null -> EditorUiState.Loading(title)
            else -> EditorUiState.Ready(edit, default, choice, askFirst = safety.requiresConfirm(edit.exercise()))
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, firstState())

    /** Klang-Einstellungen der App für den Ton der Vorschau (Modus, Lautstärke, Zäsur). */
    val cueSettings: StateFlow<CueSettings> = settings.cueSettings.stateIn(viewModelScope, SharingStarted.Eagerly, CueSettings())

    /** Der Zustand, bevor die Einstellungen gelesen sind (ein neues Muster steht sofort da). */
    private fun firstState(): EditorUiState = when {
        mode.value == Mode.MISSING -> EditorUiState.Missing
        mode.value == Mode.CHOOSING -> EditorUiState.Choosing
        else -> sessionState.value?.let { EditorUiState.Ready(it.edit.value, null, it.draftSilence.value, askFirst = false) } ?: EditorUiState.Loading(title)
    }

    private fun current(): PatternEdit? = sessionState.value?.edit?.value

    private fun change(transition: (PatternEdit) -> PatternEdit) {
        sessionState.value?.edit?.update(transition)
    }

    /** Phase [index] wählen (Kurve, Ablauf-Liste). */
    fun select(index: Int) = change { it.select(index) }

    /** Phase [index] auf [seconds] (1–30 s, ganze Sekunden: Ziehen und Stepper). */
    fun setSeconds(index: Int, seconds: Int) = change { it.setSeconds(index, seconds) }

    /** Eine Phase vom Typ [type] hinter der gewählten; bei 12 Phasen nichts. */
    fun add(type: FreePhaseType) = change { it.add(type) }

    /** Phase [index] entfernen, wenn die Folge gültig bleibt. */
    fun remove(index: Int) = change { it.remove(index) }

    /** Dauer in Minuten (1–30). */
    fun setMinutes(minutes: Int) = change { it.withMinutes(minutes) }

    /**
     * Startpunkt eines neuen Musters (RN-52): Der leere Editor wird ein Entwurf mit dieser Folge (5 min) – sie ist sein
     * Ausgangsstand, erst eine Änderung danach fragt beim Verlassen nach. Nur solange nichts gewählt ist.
     */
    fun pickStart(template: FreeTemplate) {
        if (mode.value != Mode.CHOOSING || sessionState.value != null) return
        sessionState.value = EditorSession(PatternEdit.new(PatternNames::formName, template.pattern))
        mode.value = Mode.EDIT
    }

    /** Startpunkt im Editor (RN-28): ersetzt den Ablauf; [undo] holt ihn zurück, bis sich die Folge ändert. */
    fun applyTemplate(template: FreeTemplate) = change { it.applyTemplate(template) }

    /**
     * „Auf den Stand beim Öffnen“ (F16, nach der Nachfrage): Folge, Dauer und Name wie beim Öffnen; „Danach Stille“ bleibt.
     * Ein bestehendes Muster schreibt das wie jede Änderung selbst – und holt dabei die vorherige Fassung von vor dem
     * Öffnen zurück ([PatternEdit.previousChange]); [undo] nimmt es zurück.
     */
    fun revert() = change { it.revert() }

    /** „Rückgängig“ nach einem Startpunkt (RN-51 #rueckgaengig) bzw. nach dem Zurücksetzen: der Stand davor. */
    fun undo() = change { it.undo() }

    /** Umbenennen (RN-51 #name): höchstens 80 Zeichen; leer heißt der Name nach der Form. */
    fun rename(text: String) = change { it.rename(PatternEdit.nameInput(text)) }

    /**
     * „Danach Stille“ auf [minutes] (0 = aus, bis 60): gleich der Vorgabe heißt keine eigene Wahl (wie 2.11). Beim
     * bestehenden Muster gespeichert (`iv_muster-<id>_still`, derselbe Wert wie auf seiner Tafel), im Entwurf nur in der
     * Sitzung – legt die Diskette das Muster an, nimmt es die Wahl mit.
     */
    fun setSilence(minutes: Int) {
        val ready = state.value as? EditorUiState.Ready ?: return
        val default = ready.silenceDefault ?: return
        val choice = minutes.coerceIn(AdjustLimits.SILENCE_MINUTES).takeIf { it != default }
        val s = sessionState.value ?: return
        val id = s.edit.value.savedId
        if (id == null) {
            s.draftSilence.value = choice
        } else {
            ownSilence.value = Choice(choice)
            appScope.launch { settings.setExerciseSilence(ExerciseIds.saved(id), choice) }
        }
    }

    /**
     * Diskette (Entwurf) bzw. „Speichern“ im Dialog: legt das Muster einmal an ([SavedPatternsRepository.saveCustom]);
     * danach ist es ein bestehendes Muster. Mit [onCreated] erfährt die Schale Kennung und Namen (auf dem Hauptthread),
     * um den Editor durch die Muster-Tafel zu ersetzen.
     */
    fun save(onCreated: ((exerciseId: String, name: String) -> Unit)? = null) {
        val s = sessionState.value ?: return
        val edit = s.edit.value
        if (edit.savedId != null || edit.savePending) return
        s.markSaving()
        appScope.launch {
            s.lock.withLock { write(s, create = true) }
            val made = s.edit.value
            val id = made.savedId
            if (id != null && onCreated != null) withContext(Dispatchers.Main) { onCreated(ExerciseIds.saved(id), made.savedName) }
        }
    }

    /** Ausstehende Änderungen eines bestehenden Musters sofort schreiben (Zurück, Hintergrund, Ende); ein Entwurf schreibt nie. */
    fun flush() {
        val s = sessionState.value ?: return
        if (!s.edit.value.needsWrite) return
        appScope.launch { s.lock.withLock { write(s, create = false) } }
    }

    /**
     * „Beginnen“: genau die Folge, Dauer und Stille der Seite ([onStart] mit der Übung und der Anpassung, auf dem
     * Hauptthread). Ein bestehendes Muster schreibt vorher, die Sitzung läuft mit dem gespeicherten Stand; ein Entwurf
     * beginnt als Probe ohne Speichern (wie 2.11).
     */
    fun start(onStart: (Exercise, IntervalOverrides) -> Unit) {
        val ready = state.value as? EditorUiState.Ready ?: return
        val s = sessionState.value ?: return
        val edit = s.edit.value
        val exercise = edit.exercise()
        val overrides = IntervalOverrides(duration = edit.minutes, silence = ready.silenceMinutes ?: ready.silenceChoice)
        if (edit.savedId == null) {
            onStart(exercise, overrides)
            return
        }
        appScope.launch {
            s.lock.withLock { write(s, create = false) }
            withContext(Dispatchers.Main) { onStart(exercise, overrides) }
        }
    }

    /**
     * Ein Schreibvorgang, wenn er dran ist (unter [EditorSession.lock]): Den Stand vor dem Schreiben festhalten – was
     * währenddessen geändert wird, schreibt der nächste Vorgang. Ein Entwurf wird nur mit [create] angelegt.
     */
    private suspend fun write(s: EditorSession, create: Boolean) {
        val edit = s.edit.value
        val draft = edit.draft()
        val id = edit.savedId
        val stored = try {
            when {
                id == null && !create -> return

                id == null -> patterns.saveCustom(draft.pattern, draft.minutes, draft.name)

                draft == edit.snapshot -> return

                else -> {
                    val previous = edit.previousChange(draft)
                    patterns.update(
                        id,
                        draft.pattern,
                        draft.minutes,
                        draft.name,
                        previous = (previous as? PreviousChange.Set)?.version,
                        clearPrevious = previous == PreviousChange.Clear,
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Speicher voll, ungültige Folge: Ein Anlegen ist wieder ein Entwurf, der Fehler geht an den App-Scope.
            if (id == null) s.markSaveFailed()
            throw e
        }
        if (stored == null) {
            mode.value = Mode.MISSING
            return
        }
        s.edit.update { it.markSaved(stored.id, draft) }
        // Ein angelegter Entwurf nimmt seine Wahl „Danach Stille“ mit.
        if (id == null) {
            s.draftSilence.value?.let { minutes ->
                ownSilence.value = Choice(minutes)
                settings.setExerciseSilence(ExerciseIds.saved(stored.id), minutes)
            }
            s.draftSilence.value = null
        }
    }

    /** Verlässt der Editor den Stapel, schreibt er, was aussteht (Zurück direkt nach einem Zug verliert nichts). */
    override fun onCleared() {
        flush()
    }

    /** Eine Wahl „Danach Stille“; [minutes] null = Vorgabe. */
    private data class Choice(val minutes: Int?)

    /** Bearbeiten (auch Laden), Startpunkt eines neuen Musters wählen (RN-52), oder es gibt nichts (mehr) zu bearbeiten. */
    private enum class Mode { EDIT, CHOOSING, MISSING }

    private companion object {
        /** Argumente der Route `EditorRoute(patternId, daily, back, title, start, restoreDraft)`. */
        const val PATTERN_KEY = "patternId"
        const val DAILY_KEY = "daily"
        const val TITLE_KEY = "title"
        const val START_KEY = "start"
        const val RESTORE_KEY = "restoreDraft"

        /** Gesicherter Stand (Listenformat von 2.11) und Stille-Wahl des Entwurfs. */
        const val EDIT_KEY = "editor_edit"
        const val SILENCE_KEY = "editor_silence"
    }
}

/**
 * „Speichern“ in der Nachfrage der Schale zu einem verwaisten Entwurf (F-01, `EditorDrafts.orphans`): legt ihn an wie die
 * Diskette im Editor ([SavedPatternsRepository.saveCustom] mit Folge, Dauer und Name) und nimmt bei einer Sitzung des
 * Editors v3 ([EditorSession]) die Wahl „Danach Stille“ mit. Geschrieben wird im [appScope]. Scheitert das Anlegen
 * (Speicher voll, ungültige Folge), ist es wieder ein Entwurf, [onFailed] (auf dem Hauptthread) lässt ihn wieder warten,
 * und der Fehler geht wie bei der Diskette an den App-Scope. Nichts wird für die Nachfrage selbst gespeichert.
 */
class EditorDraftSaver(
    private val patterns: SavedPatternsRepository,
    private val settings: SettingsRepository,
    private val appScope: CoroutineScope,
) {
    fun save(draft: DraftHandle, onFailed: (DraftHandle) -> Unit) {
        val version = draft.draft()
        val session = draft as? EditorSession
        val silence = session?.draftSilence?.value
        draft.markSaving()
        appScope.launch {
            val made = try {
                patterns.saveCustom(version.pattern, version.minutes, version.name)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                draft.markSaveFailed()
                withContext(Dispatchers.Main) { onFailed(draft) }
                throw e
            }
            session?.edit?.update { it.markSaved(made.id, version) }
            if (silence != null) {
                settings.setExerciseSilence(ExerciseIds.saved(made.id), silence)
                session?.draftSilence?.value = null
            }
        }
    }
}
