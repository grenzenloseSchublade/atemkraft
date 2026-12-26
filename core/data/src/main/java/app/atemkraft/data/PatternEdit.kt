package app.atemkraft.data

import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.toFreePattern
import kotlin.random.Random

/**
 * Stand des Muster-Editors als unveränderliches Modell (Scheibe 5 des Neubaus v3): die Semantik, die
 * 2.11 in `PatternEditorState` (Compose-State in `:app`) hatte, rein und testbar in `:core:data`.
 * `PatternEditorState` hält ein [PatternEdit] und delegiert daran; der Editor der Vorschau v3 hält es in
 * seinem ViewModel. Jeder Übergang gibt ein neues Modell zurück.
 *
 * **Invariante:** [pattern] ist immer eine gültige freie Folge ([FreePattern.isValid]): 2 bis 12
 * Phasen, jede 1 bis 30 s, mindestens ein Ein und ein Aus. Jede Änderung geht über die
 * Bearbeiten-Funktionen der Domain ([FreePattern.withSeconds], [FreePattern.inserted],
 * [FreePattern.removed]), die nur gültige Folgen liefern.
 *
 * - [selected] ist die gewählte Phase (Werkzeugleiste, Linie oder Griff der Kurve, Ablauf-Liste).
 *   **Es ist immer eine gewählt** (Nachtrag 5): beim Öffnen die letzte, nach dem Entfernen die
 *   Nachbarin, nach einer Vorlage oder dem Reset wieder die letzte. Neue Phasen kommen dahinter
 *   ([add]); die neue ist danach gewählt.
 * - „Startpunkt“ zeigt die Vorlage, der die Folge gerade entspricht ([template], Wertvergleich),
 *   sonst „angepasst“. [applyTemplate] setzt die Folge und wählt ihre letzte Phase.
 * - [reset] setzt die Folge zurück, die Minuten bleiben: nach einer Vorlage auf den Stand davor
 *   ([resetTo]: die selbst geformte Kurve, die die Vorlage ersetzt hat), sonst auf den Stand beim
 *   Öffnen ([initial]). Ein Tipp auf eine Vorlage verliert so keine Arbeit, ohne nachzufragen
 *   (Eigentümer 2026-10-31); ein zweites Zurücksetzen führt zum Öffnungsstand.
 * - Nur in v3 (RN-28, RN-51 #rueckgaengig, SB-13): [undo] holt genau den Stand vor der letzten
 *   Vorlage zurück (Folge, Auswahl, Ziel von [reset]), solange danach nichts an der Folge geändert ist
 *   ([undoable], [undoKind] [UndoKind.TEMPLATE]).
 * - „Auf den Stand beim Öffnen“ (F16, 2026-12-04): [revert] stellt Folge, Dauer und Name wie beim Öffnen
 *   ([opened]) und die letzte Phase gewählt; [revertable], solange der Stand davon abweicht. [undo] holt danach den
 *   ganzen Stand davor zurück ([UndoKind.REVERT]), bis sich Folge, Dauer oder Name wieder ändern. „Danach Stille“
 *   gehört nicht zum Muster und bleibt (wie das Zurücksetzen von 2.11).
 * - Der Name folgt dem Vorschlagsnamen der aktuellen Zahlen ([suggest]: in 2.11 „Eigenes Muster
 *   4·1·6“, in v3 nach der Form), bis die Person selbst tippt ([rename], höchstens [NAME_MAX] Zeichen).
 *   Leer gespeichert heißt Vorschlagsname ([savedName]).
 * - Speichern (MUSTER-14, Eigentümer 2026-11-07) kennt zwei Modi. **Entwurf** ([savedId] null:
 *   „+ Neu“, „Selbst gestalten“, Tagesmuster anpassen): gespeichert wird nur auf Wunsch (Diskette,
 *   [markSaving]); [unsavedChanges] sagt, ob „Zurück“ nachfragen muss (Stand weicht von [opened] ab).
 *   **Bestehendes Muster** ([savedId] gesetzt, auch nach dem ersten Speichern eines Entwurfs): jede
 *   Änderung wird gespeichert ([needsWrite]; das Schreiben entprellt der Aufrufer). [saved] heißt:
 *   der Entwurf entspricht dem zuletzt geschriebenen Stand ([snapshot]).
 * - Vorherige Fassung: Schreibt eine Sitzung, die ein schon vorhandenes Muster ändert ([existedBefore]), zum
 *   ersten Mal einen anderen Stand als den beim Öffnen, legt [previousChange] den Stand beim Öffnen ([opened]) als
 *   vorherige Fassung ab. Schreibt sie danach wieder genau den Stand beim Öffnen ([revert] oder von Hand), holt sie
 *   die vorherige Fassung von vor dem Öffnen zurück ([before], nur wenn sie bekannt ist): Folge, Dauer, Name und vorherige
 *   Fassung stehen dann wie vor der Sitzung. Anpassungen der Tafel kommen nicht zurück – das erste Schreiben hat sie gelöscht
 *   (`SavedPatternsRepository.update`, bis auf „Danach Stille“); eine angepasste Dauer war schon beim Öffnen die Dauer.
 */
class PatternEdit private constructor(
    /** Vorschlagsname zu einer Folge; der Name folgt ihm, bis die Person selbst tippt. */
    val suggest: (FreePattern) -> String,
    /** Die eingestellte Folge; immer gültig. */
    val pattern: FreePattern,
    /** Stand beim Öffnen. */
    val initial: FreePattern,
    /** Wohin [reset] führt: der Stand vor der letzten Vorlage, die eine selbst geformte Kurve ersetzt hat; sonst [initial]. */
    val resetTo: FreePattern,
    selected: Int,
    minutes: Int,
    typedName: String,
    /** Hat die Person den Namen selbst getippt? Sonst folgt er den Zahlen bzw. der Form. */
    val nameEdited: Boolean,
    /**
     * Ein gespeicherter Name, der den Zahlen folgt („Tagesmuster 4·2·6“), gilt weiter, solange die
     * Folge [keptFor] entspricht; danach greift der Vorschlagsname. Leer = keiner.
     */
    val keptName: String,
    val keptFor: FreePattern,
    /** Id des gespeicherten Eintrags; null = noch nicht gespeichert (Entwurf). */
    val savedId: Long?,
    /** Stand des gespeicherten Eintrags; null, solange nichts gespeichert ist. */
    val snapshot: PatternVersion?,
    /**
     * Gab es den Eintrag schon vor dem Öffnen (Bearbeiten)? Dann legt das erste Schreiben der Sitzung
     * den Stand beim Öffnen als vorherige Fassung ab ([previousChange]).
     */
    val existedBefore: Boolean,
    opened: PatternVersion?,
    /** Wie oft in dieser Sitzung geschrieben wurde (Anlegen und Auto-Speichern). */
    val writes: Int,
    /** Hat diese Sitzung den Stand beim Öffnen als vorherige Fassung abgelegt ([previousChange])? */
    val previousSet: Boolean,
    /**
     * Die vorherige Fassung, die das Muster vor dem Öffnen hatte (null = keine); zählt nur mit [beforeKnown]. Sie kommt
     * zurück, wenn die Sitzung wieder den Stand beim Öffnen schreibt.
     */
    val before: PatternVersion?,
    /** Ist [before] bekannt (Bearbeiten nach dem Laden)? Sonst bleibt die abgelegte Fassung, wie sie ist. */
    val beforeKnown: Boolean,
    /** Ein Entwurf wird gerade angelegt (Diskette getippt, Schreiben steht aus); überlebt Drehen. */
    val savePending: Boolean,
    /**
     * Kennung dieser Editor-Sitzung, überlebt Drehen und Prozesstod. Der Aufrufer merkt sich darunter
     * ein angelegtes Muster außerhalb des Zustands: So erfährt er nach einem Drehen mitten im Anlegen
     * die Id, statt ein zweites Muster anzulegen.
     */
    val sessionKey: Long,
    private val undo: UndoPoint?,
) {
    /**
     * Was [undo] zurückholt: der Stand direkt vor der letzten Vorlage (Folge, Ziel von [reset], Auswahl) bzw. vor dem
     * Zurücksetzen auf den Stand beim Öffnen (dazu Dauer und Name).
     */
    private class UndoPoint(
        val kind: UndoKind,
        val pattern: FreePattern,
        val resetTo: FreePattern,
        val selected: Int,
        val minutes: Int,
        val typedName: String,
        val nameEdited: Boolean,
    )

    /** Die gewählte Phase (Index in [pattern]); es ist immer eine gewählt. */
    val selected: Int = selected.takeIf { it in pattern.phases.indices } ?: pattern.phases.lastIndex

    /** Dauer in Minuten ([AdjustLimits.MINUTES], geklemmt); ändert die Folge nie. */
    val minutes: Int = minutes.coerceIn(AdjustLimits.MINUTES)

    /** Der getippte Name (höchstens [NAME_MAX] Zeichen); zählt nur bei [nameEdited]. */
    val typedName: String = typedName.take(NAME_MAX)

    /** Die Vorlage, der die Folge gerade genau entspricht; null heißt „angepasst“. */
    val template: FreeTemplate? get() = FreePatternTemplates.matching(pattern)

    /** Führt [reset] noch irgendwohin (dann zeigt der Start den Reset)? */
    val modified: Boolean get() = pattern != initial || pattern != resetTo

    /** Ist noch Platz für eine weitere Phase (höchstens 12)? */
    val canAdd: Boolean get() = pattern.canAdd

    /** Lässt sich die letzte Vorlage oder das Zurücksetzen zurücknehmen ([undo])? */
    val undoable: Boolean get() = undo != null

    /** Was [undo] zurücknimmt; null = nichts. */
    val undoKind: UndoKind? get() = undo?.kind

    /** Weicht der Stand (Folge, Dauer, Name) von dem beim Öffnen ab? Dann führt [revert] dorthin zurück. */
    val revertable: Boolean get() = draft() != opened

    /** Vorschlagsname der aktuellen Folge. */
    val suggestedName: String get() = suggest(pattern)

    /**
     * Inhalt des Namensfelds: getippt, sonst der Vorschlagsname – beim Bearbeiten bis zur ersten
     * Änderung der Folge noch der gespeicherte Name.
     */
    val name: String
        get() = when {
            nameEdited -> typedName
            keptName.isNotEmpty() && pattern == keptFor -> keptName
            else -> suggestedName
        }

    /**
     * Der Name, unter dem gespeichert wird – so bereinigt wie im Repository ([PatternBackup.cleanName]),
     * damit „gespeichert“ nach dem Schreiben zum gespeicherten Eintrag passt; leer → Vorschlagsname.
     */
    val savedName: String get() = PatternBackup.cleanName(name).ifEmpty { suggestedName }

    /** Stand beim Öffnen (Folge, Minuten, Name): Maß für [unsavedChanges] und die vorherige Fassung. */
    val opened: PatternVersion = opened ?: draft()

    /** Entspricht der Entwurf dem gespeicherten Eintrag (Kopf: „gespeichert“)? */
    val saved: Boolean get() = savedId != null && snapshot == draft()

    /** Bestehendes Muster mit Änderungen, die noch nicht geschrieben sind (Auto-Speichern steht aus). */
    val needsWrite: Boolean get() = savedId != null && snapshot != draft()

    /**
     * Entwurf, der vom Stand beim Öffnen abweicht und nicht gespeichert wird: Nur dann fragt
     * „Zurück“ nach („Muster speichern?“). Ein unverändertes Tagesmuster ist keine Änderung.
     */
    val unsavedChanges: Boolean get() = savedId == null && !savePending && draft() != opened

    /**
     * Sagt der Kopf „gespeichert“ an? Einmal je Sitzung, beim ersten Schreiben (A11Y-04): danach
     * schweigt er, sonst spräche TalkBack nach jedem Zug an der Kurve.
     */
    val announceSaved: Boolean get() = writes == 1 && saved

    /**
     * Was ein Schreiben von [written] an der vorherigen Fassung ändert: Weicht es zum ersten Mal vom Stand beim Öffnen ab,
     * wird dieser die vorherige Fassung (eine Stufe); schreibt es wieder genau den Stand beim Öffnen, kommt die Fassung
     * von vor dem Öffnen zurück ([before]); sonst bleibt sie. Nur bei einem Muster, das es vor dem Öffnen gab.
     */
    fun previousChange(written: PatternVersion = draft()): PreviousChange = when {
        !existedBefore -> PreviousChange.Keep
        written != opened -> if (previousSet) PreviousChange.Keep else PreviousChange.Set(opened)
        !previousSet || !beforeKnown -> PreviousChange.Keep
        else -> before?.let { PreviousChange.Set(it) } ?: PreviousChange.Clear
    }

    /** Liegt nach dem Schreiben von [written] der Stand beim Öffnen als vorherige Fassung ([previousChange])? */
    private fun previousSetAfter(written: PatternVersion): Boolean = when {
        !existedBefore -> false
        written != opened -> true
        beforeKnown -> false
        else -> previousSet
    }

    private val exercise: Exercise by lazy {
        GeneratedExercises.exerciseFrom(
            pattern = pattern,
            id = savedId?.let(ExerciseIds::saved) ?: ExerciseIds.DRAFT,
            name = savedName,
            minutes = this.minutes,
        )
    }

    /**
     * Der Entwurf als lauffähige Übung (Dauer [minutes]): für „Beginnen“ ohne Speichern, den Ton der
     * Vorschau und die Live-Einordnung. Ein intensives Muster trägt `caution` und seine Hinweise.
     */
    fun exercise(): Exercise = exercise

    /**
     * Der Stand, der gespeichert würde (Folge, Minuten, bereinigter Name). Der Aufrufer bildet ihn
     * **vor** dem Schreiben, schreibt genau diese Werte und gibt ihn an [markSaved] zurück.
     */
    fun draft(): PatternVersion = PatternVersion(pattern, minutes, savedName)

    /** Darf Phase [index] weg, ohne dass die Folge ungültig wird? */
    fun canRemove(index: Int): Boolean = pattern.canRemove(index)

    // ---- Übergänge ----

    /** Phase [index] wählen (Werkzeugleiste, Kurve, Ablauf-Liste); außerhalb der Folge bleibt die Auswahl. */
    fun select(index: Int): PatternEdit = if (index in pattern.phases.indices && index != selected) copy(selected = index) else this

    /** Phase [index] auf [seconds] setzen, geklemmt auf [FreePattern.SECONDS_RANGE]. */
    fun setSeconds(index: Int, seconds: Int): PatternEdit = changed(pattern.withSeconds(index, seconds), selected)

    /** Dauer in Minuten, geklemmt auf [AdjustLimits.MINUTES]; beendet das Zurücknehmen von [revert]. */
    fun withMinutes(value: Int): PatternEdit = if (value.coerceIn(AdjustLimits.MINUTES) == minutes) this else copy(minutes = value, undo = templateUndo())

    /**
     * Neue Phase vom Typ [type] hinter der gewählten, Ein und Aus mit 4 s, Halten mit 2 s; die neue ist
     * danach gewählt. Bei 12 Phasen geschieht nichts.
     */
    fun add(type: FreePhaseType): PatternEdit {
        if (!pattern.canAdd) return this
        return changed(pattern.inserted(selected, type), pattern.insertIndex(selected))
    }

    /**
     * Entfernt Phase [index], wenn die Folge danach gültig bleibt; gewählt ist dann die Phase an ihrer
     * Stelle (bzw. die neue letzte).
     */
    fun remove(index: Int): PatternEdit {
        if (!pattern.canRemove(index)) return this
        val next = pattern.removed(index)
        return changed(next, index.coerceAtMost(next.phases.lastIndex))
    }

    /**
     * Folge auf die Vorlage [template] setzen, ihre letzte Phase wählen; Minuten und Name bleiben.
     * Ersetzt sie eine selbst geformte Kurve (keine Vorlage, nicht der Öffnungsstand), merkt sich
     * [resetTo] diese Kurve; wer nur Vorlagen durchprobiert, behält das bisherige Ziel. Der Stand davor
     * bleibt für [undo].
     */
    fun applyTemplate(template: FreeTemplate): PatternEdit {
        val nextResetTo = if (pattern != initial && this.template == null) pattern else resetTo
        val point = if (template.pattern != pattern) point(UndoKind.TEMPLATE) else undo
        return copy(pattern = template.pattern, resetTo = nextResetTo, selected = template.pattern.phases.lastIndex, undo = point)
    }

    /**
     * Die letzte Vorlage bzw. das Zurücksetzen zurücknehmen ([undoable]): Folge, Auswahl und Ziel von [reset] wie davor,
     * nach dem Zurücksetzen auch Dauer und Name.
     */
    fun undo(): PatternEdit {
        val point = undo ?: return this
        val whole = point.kind == UndoKind.REVERT
        // Nach einer Vorlage bleiben Dauer und Name, wie sie seitdem eingestellt sind: Die Vorlage hat nur die Folge ersetzt.
        return copy(
            pattern = point.pattern,
            resetTo = point.resetTo,
            selected = point.selected,
            minutes = if (whole) point.minutes else minutes,
            typedName = if (whole) point.typedName else typedName,
            nameEdited = if (whole) point.nameEdited else nameEdited,
            undo = null,
        )
    }

    /**
     * Auf den Stand beim Öffnen (F16): Folge, Dauer und Name wie in [opened], die letzte Phase gewählt; [undo] holt den
     * Stand davor zurück. Folgte der Name beim Öffnen der Form bzw. dem gespeicherten Namen, folgt er wieder; sonst
     * steht der Name von damals als getippter Name. Ohne Abweichung ([revertable]) geschieht nichts.
     */
    fun revert(): PatternEdit {
        if (!revertable) return this
        val back = copy(
            pattern = initial,
            resetTo = initial,
            selected = initial.phases.lastIndex,
            minutes = opened.minutes,
            typedName = "",
            nameEdited = false,
            undo = point(UndoKind.REVERT),
        )
        return if (back.savedName == opened.name) back else back.copy(typedName = opened.name, nameEdited = true)
    }

    /**
     * Folge zurück auf [resetTo] (der Stand vor der Vorlage), danach zielt ein weiteres Zurücksetzen auf
     * den Öffnungsstand; letzte Phase gewählt; Minuten und Name bleiben.
     */
    fun reset(): PatternEdit {
        val next = if (pattern != resetTo) resetTo else initial
        return copy(pattern = next, resetTo = initial, selected = next.phases.lastIndex, undo = null)
    }

    /**
     * Name aus dem Textfeld, auf [NAME_MAX] Zeichen gekürzt; ab jetzt folgt er nicht mehr den Zahlen. Beendet das
     * Zurücknehmen von [revert].
     */
    fun rename(text: String): PatternEdit = copy(typedName = text.take(NAME_MAX), nameEdited = true, undo = templateUndo())

    /** Diskette getippt: Der Entwurf wird angelegt; bis dahin fragt „Zurück“ nicht nach. */
    fun markSaving(): PatternEdit = copy(savePending = true)

    /**
     * Das Anlegen ist gescheitert (Speicher voll) oder ging mit dem Prozess verloren: wieder ein Entwurf –
     * die Diskette steht wieder da, und „Zurück“ fragt wieder nach.
     */
    fun markSaveFailed(): PatternEdit = copy(savePending = false)

    /**
     * Der Stand [written] wurde unter [id] gespeichert (neu angelegt oder aktualisiert); ab jetzt ist es
     * ein bestehendes Muster. Hat sich der Entwurf während des Schreibens geändert, steht das nächste
     * Schreiben schon aus ([needsWrite]).
     */
    fun markSaved(id: Long, written: PatternVersion = draft()): PatternEdit = copy(
        savedId = id,
        snapshot = written,
        writes = writes + 1,
        savePending = false,
        previousSet = previousSetAfter(written),
    )

    /** Der jetzige Stand als Punkt für [undo]. */
    private fun point(kind: UndoKind) = UndoPoint(kind, pattern, resetTo, selected, minutes, typedName, nameEdited)

    /** Was nach einer Änderung von Dauer oder Name zurücknehmbar bleibt: nur eine Vorlage (sie betrifft nur die Folge). */
    private fun templateUndo(): UndoPoint? = undo?.takeIf { it.kind == UndoKind.TEMPLATE }

    /** Eine Änderung der Folge: Sie beendet das Zurücknehmen (Vorlage wie Zurücksetzen). */
    private fun changed(next: FreePattern, selected: Int): PatternEdit = if (next == pattern) {
        select(selected)
    } else {
        copy(pattern = next, selected = selected, undo = null)
    }

    private fun copy(
        pattern: FreePattern = this.pattern,
        resetTo: FreePattern = this.resetTo,
        selected: Int = this.selected,
        minutes: Int = this.minutes,
        typedName: String = this.typedName,
        nameEdited: Boolean = this.nameEdited,
        savedId: Long? = this.savedId,
        snapshot: PatternVersion? = this.snapshot,
        writes: Int = this.writes,
        savePending: Boolean = this.savePending,
        previousSet: Boolean = this.previousSet,
        undo: UndoPoint? = this.undo,
    ) = PatternEdit(
        suggest = suggest,
        pattern = pattern,
        initial = initial,
        resetTo = resetTo,
        selected = selected,
        minutes = minutes,
        typedName = typedName,
        nameEdited = nameEdited,
        keptName = keptName,
        keptFor = keptFor,
        savedId = savedId,
        snapshot = snapshot,
        existedBefore = existedBefore,
        opened = opened,
        writes = writes,
        previousSet = previousSet,
        before = before,
        beforeKnown = beforeKnown,
        savePending = savePending,
        sessionKey = sessionKey,
        undo = undo,
    )

    /**
     * Der ganze Stand als Liste von Bundle-Typen ohne null (2.11 `PatternEditorState.saver`, Drehen und
     * Prozesstod): Folgen in Textform ([FreePattern.toCompact]), keine Id als −1 (Room vergibt Ids ab 1).
     * Die ersten 21 Felder sind die von 2.11; v3 hängt die vorherige Fassung (5 Felder) und, wenn sich etwas
     * zurücknehmen lässt, den Punkt für [undo] (7 Felder) an.
     */
    fun toSaveList(): List<Any> {
        val snap = snapshot
        return buildList {
            add(pattern.toCompact())
            add(initial.toCompact())
            add(selected)
            add(minutes)
            add(typedName)
            add(nameEdited)
            add(keptName)
            add(keptFor.toCompact())
            add(savedId ?: NO_ID)
            add(snap != null)
            add((snap?.pattern ?: pattern).toCompact())
            add(snap?.minutes ?: minutes)
            add(snap?.name ?: "")
            add(existedBefore)
            add(resetTo.toCompact())
            add(opened.pattern.toCompact())
            add(opened.minutes)
            add(opened.name)
            add(writes)
            add(savePending)
            add(sessionKey)
            add(previousSet)
            add(beforeKnown)
            add(before?.pattern?.toCompact() ?: "")
            add(before?.minutes ?: 0)
            add(before?.name ?: "")
            undo?.let { point ->
                add(point.pattern.toCompact())
                add(point.resetTo.toCompact())
                add(point.selected)
                add(point.minutes)
                add(point.typedName)
                add(point.nameEdited)
                add(point.kind.name)
            }
        }
    }

    companion object {
        /** Höchstlänge des Namens (Nutzerentscheidung 2026-10-22). */
        const val NAME_MAX = PatternBackup.MAX_NAME

        /**
         * Eingabe im Namensfeld (2.11 und v3): nimmt nur, was auch der Import als Namen annimmt ([PatternBackup.cleanName]) –
         * Leerraum wird zum Leerzeichen, verborgene oder trennende Zeichen (auch die Hälften von Emoji außerhalb der
         * Grundebene) fallen weg, statt erst beim Speichern still zu Leerzeichen zu werden.
         */
        fun nameInput(raw: String): String = buildString {
            raw.forEach { char ->
                when {
                    char.isWhitespace() -> append(' ')
                    PatternBackup.cleanName(char.toString()).isNotEmpty() -> append(char)
                }
            }
        }

        /** Vorgabedauer eines neuen Musters, wie beim Muster des Tages (≈ 5 min). */
        const val DEFAULT_MINUTES = SavedPattern.DEFAULT_MINUTES

        /** Neues Muster: [pattern] (Vorgabe 4·6, [FreePattern.DEFAULT]), Dauer [minutes]. */
        fun new(
            suggest: (FreePattern) -> String,
            pattern: FreePattern = FreePattern.DEFAULT,
            minutes: Int = DEFAULT_MINUTES,
        ): PatternEdit = PatternEdit(
            suggest = suggest,
            pattern = pattern,
            initial = pattern,
            resetTo = pattern,
            selected = pattern.phases.lastIndex,
            minutes = minutes,
            typedName = "",
            nameEdited = false,
            keptName = "",
            keptFor = pattern,
            savedId = null,
            snapshot = null,
            existedBefore = false,
            opened = null,
            writes = 0,
            previousSet = false,
            before = null,
            beforeKnown = false,
            savePending = false,
            sessionKey = Random.nextLong(),
            undo = null,
        )

        /**
         * Ein Muster des Tages als eigenes Muster anpassen: seine vier Felder als freie Folge
         * ([toFreePattern]: Ein, Halten voll, Aus, Halten leer; ganze Sekunden); noch nichts gespeichert.
         */
        fun fromDaily(suggest: (FreePattern) -> String, spec: PatternSpec, minutes: Int = DEFAULT_MINUTES): PatternEdit = new(suggest, spec.toFreePattern(), minutes)

        /**
         * Ein gespeichertes Muster bearbeiten: „gespeichert“, jede Änderung aktualisiert denselben Eintrag
         * [id]. [minutes] null (Muster vor der Herkunfts-Spalte) heißt [DEFAULT_MINUTES].
         *
         * Der gespeicherte [name] folgt weiter der Folge, wenn er der Vorschlagsname ist oder auf ihre Zahlen
         * endet („Eigenes Muster 4·1·6“, „Tagesmuster 4·2·6“): Er bleibt, bis sich die Folge ändert, und
         * heißt dann wie der neue Vorschlag, statt alte Zahlen im Namen zu behalten. Ein frei gewählter Name
         * bleibt stehen.
         *
         * [before] ist die vorherige Fassung, die das Muster beim Öffnen hat ([SavedPattern.previous]), mit
         * [beforeKnown]: Schreibt die Sitzung am Ende wieder den Stand beim Öffnen, kommt sie zurück ([previousChange]).
         */
        fun forEdit(
            suggest: (FreePattern) -> String,
            id: Long,
            pattern: FreePattern,
            minutes: Int?,
            name: String,
            before: PatternVersion? = null,
            beforeKnown: Boolean = false,
        ): PatternEdit {
            val storedMinutes = (minutes ?: DEFAULT_MINUTES).coerceIn(AdjustLimits.MINUTES)
            val trimmed = name.trim()
            val followsPattern = trimmed == suggest(pattern) || trimmed.endsWith(" ${pattern.numbers()}")
            return PatternEdit(
                suggest = suggest,
                pattern = pattern,
                initial = pattern,
                resetTo = pattern,
                selected = pattern.phases.lastIndex,
                minutes = storedMinutes,
                typedName = if (followsPattern) "" else name,
                nameEdited = !followsPattern,
                keptName = if (followsPattern) trimmed else "",
                keptFor = pattern,
                savedId = id,
                snapshot = PatternVersion(pattern, storedMinutes, PatternBackup.cleanName(name).ifEmpty { suggest(pattern) }),
                existedBefore = true,
                opened = null,
                writes = 0,
                previousSet = false,
                before = before,
                beforeKnown = beforeKnown,
                savePending = false,
                sessionKey = Random.nextLong(),
                undo = null,
            )
        }

        /**
         * Gegenstück zu [toSaveList]. Eine unlesbare Folge (kann nicht vorkommen) wird zur Vorgabe, eine
         * Auswahl außerhalb der Folge zur letzten Phase; Felder, die ein älterer Stand nicht kennt, nehmen
         * ihre Vorgabe.
         */
        fun fromSaveList(list: List<Any?>, suggest: (FreePattern) -> String): PatternEdit {
            val savedId = (list[SAVED_ID] as Long).takeIf { it != NO_ID }
            val snapshot = if (list[HAS_SNAPSHOT] as Boolean) {
                PatternVersion(decode(list[SNAPSHOT_PATTERN]), list[SNAPSHOT_MINUTES] as Int, list[SNAPSHOT_NAME] as String)
            } else {
                null
            }
            val pattern = decode(list[PATTERN])
            val minutes = list[MINUTES] as Int
            val typedName = list[TYPED_NAME] as String
            val nameEdited = list[NAME_EDITED] as Boolean
            val existedBefore = list[EXISTED_BEFORE] as Boolean
            val writes = list.getOrNull(WRITES) as? Int ?: 0
            // Ein Stand ohne die Felder der vorherigen Fassung (bis 2026-12-04) trug direkt dahinter höchstens den Startpunkt.
            val withPrevious = list.size > BEFORE_NAME && list[PREVIOUS_SET] is Boolean
            val undoAt = if (withPrevious) BEFORE_NAME + 1 else PREVIOUS_SET
            val undo = if (list.size > undoAt + UNDO_SELECTED) {
                UndoPoint(
                    kind = UndoKind.entries.firstOrNull { it.name == list.getOrNull(undoAt + UNDO_KIND) } ?: UndoKind.TEMPLATE,
                    pattern = decode(list[undoAt + UNDO_PATTERN]),
                    resetTo = decode(list[undoAt + UNDO_RESET_TO]),
                    selected = list[undoAt + UNDO_SELECTED] as Int,
                    minutes = list.getOrNull(undoAt + UNDO_MINUTES) as? Int ?: minutes,
                    typedName = list.getOrNull(undoAt + UNDO_TYPED_NAME) as? String ?: typedName,
                    nameEdited = list.getOrNull(undoAt + UNDO_NAME_EDITED) as? Boolean ?: nameEdited,
                )
            } else {
                null
            }
            val beforePattern = if (withPrevious) FreePattern.parse(list[BEFORE_PATTERN] as String) else null
            return PatternEdit(
                suggest = suggest,
                pattern = pattern,
                initial = decode(list[INITIAL]),
                // Ein vor diesem Feld gesicherter Stand kennt es nicht: dann der Öffnungsstand.
                resetTo = decode(list.getOrNull(RESET_TO) ?: list[INITIAL]),
                selected = list[SELECTED] as Int,
                minutes = minutes,
                typedName = typedName,
                nameEdited = nameEdited,
                keptName = list[KEPT_NAME] as String,
                keptFor = decode(list[KEPT_FOR]),
                savedId = savedId,
                snapshot = snapshot,
                existedBefore = existedBefore,
                opened = if (list.size > OPENED_NAME) {
                    PatternVersion(decode(list[OPENED_PATTERN]), list[OPENED_MINUTES] as Int, list[OPENED_NAME] as String)
                } else {
                    null
                },
                writes = writes,
                // Ältere Stände: Wer schon geschrieben hat, hat (wie bis dahin) den Stand beim Öffnen abgelegt.
                previousSet = if (withPrevious) list[PREVIOUS_SET] as Boolean else existedBefore && writes > 0,
                before = beforePattern?.let { PatternVersion(it, list[BEFORE_MINUTES] as Int, list[BEFORE_NAME] as String) },
                beforeKnown = withPrevious && list[BEFORE_KNOWN] as Boolean,
                savePending = list.getOrNull(SAVE_PENDING) as? Boolean ?: false,
                sessionKey = list.getOrNull(SESSION_KEY) as? Long ?: Random.nextLong(),
                undo = undo,
            )
        }

        private const val NO_ID = -1L
        private const val PATTERN = 0
        private const val INITIAL = 1
        private const val SELECTED = 2
        private const val MINUTES = 3
        private const val TYPED_NAME = 4
        private const val NAME_EDITED = 5
        private const val KEPT_NAME = 6
        private const val KEPT_FOR = 7
        private const val SAVED_ID = 8
        private const val HAS_SNAPSHOT = 9
        private const val SNAPSHOT_PATTERN = 10
        private const val SNAPSHOT_MINUTES = 11
        private const val SNAPSHOT_NAME = 12
        private const val EXISTED_BEFORE = 13
        private const val RESET_TO = 14
        private const val OPENED_PATTERN = 15
        private const val OPENED_MINUTES = 16
        private const val OPENED_NAME = 17
        private const val WRITES = 18
        private const val SAVE_PENDING = 19
        private const val SESSION_KEY = 20
        private const val PREVIOUS_SET = 21
        private const val BEFORE_KNOWN = 22
        private const val BEFORE_PATTERN = 23
        private const val BEFORE_MINUTES = 24
        private const val BEFORE_NAME = 25

        // Stellen im Punkt für undo, gezählt ab seinem Beginn.
        private const val UNDO_PATTERN = 0
        private const val UNDO_RESET_TO = 1
        private const val UNDO_SELECTED = 2
        private const val UNDO_MINUTES = 3
        private const val UNDO_TYPED_NAME = 4
        private const val UNDO_NAME_EDITED = 5
        private const val UNDO_KIND = 6

        private fun decode(value: Any?): FreePattern = FreePattern.parse(value as String) ?: FreePattern.DEFAULT
    }
}

/** Was [PatternEdit.undo] zurücknimmt: eine Vorlage (Startpunkt, RN-51 #rueckgaengig) oder das Zurücksetzen (F16). */
enum class UndoKind { TEMPLATE, REVERT }

/**
 * Was ein Schreiben an der vorherigen Fassung eines Musters ändert ([PatternEdit.previousChange],
 * [SavedPatternsRepository.update]): nichts, eine Fassung ablegen, oder keine mehr haben.
 */
sealed interface PreviousChange {
    /** Die abgelegte Fassung bleibt, wie sie ist. */
    data object Keep : PreviousChange

    /** [version] wird die vorherige Fassung. */
    data class Set(val version: PatternVersion) : PreviousChange

    /** Das Muster hat danach keine vorherige Fassung (es hatte vor dem Öffnen keine). */
    data object Clear : PreviousChange
}

/**
 * Ein Editor-Entwurf, der nicht ohne Nachfrage verloren gehen darf (F-01, `EditorDrafts` in `:app`): der
 * Zustand des Editors 2.11 (`PatternEditorState`) und der Sitzung des Editors v3. Mehr braucht die
 * Nachfrage nicht: ob es etwas zu fragen gibt, was gespeichert würde, und die zwei Speicher-Marken.
 */
interface DraftHandle {
    /** Weicht der Entwurf vom Stand beim Öffnen ab und wird nicht gespeichert ([PatternEdit.unsavedChanges])? */
    val unsavedChanges: Boolean

    /** Der Stand, der gespeichert würde ([PatternEdit.draft]). */
    fun draft(): PatternVersion

    /** Das Anlegen hat begonnen ([PatternEdit.markSaving]). */
    fun markSaving()

    /** Das Anlegen ist gescheitert ([PatternEdit.markSaveFailed]). */
    fun markSaveFailed()
}
