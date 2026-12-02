package app.atemkraft.ui.patterns

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import app.atemkraft.R
import app.atemkraft.data.DraftHandle
import app.atemkraft.data.PatternEdit
import app.atemkraft.data.PatternVersion
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.SessionConfig

/**
 * Zustand des Muster-Editors („Eigenes Muster“, MUSTER-10, Nachtrag 4 „Frei gestalten“), getrennt
 * von der Darstellung – nach dem Vorbild von `SessionAdjustState` (ARC-7). Kurve, Ablauf-Liste,
 * Hinzufügen-Knöpfe, Vorlagen, Name und Speichern lesen und ändern nur diesen Zustand. Die Regeln
 * stehen rein in [PatternEdit] (`:core:data`, auch der Editor der Vorschau v3 nutzt sie); dieser
 * Zustand hält ein [PatternEdit] in Compose-State und delegiert daran.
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
 *   (Eigentümer 2026-10-31, Recherche Blätter); ein zweites Zurücksetzen führt zum Öffnungsstand.
 * - Der Name folgt dem Vorschlagsnamen der aktuellen Zahlen („Eigenes Muster 4·1·6“), bis die
 *   Person selbst tippt ([updateName], höchstens [NAME_MAX] Zeichen). Leer gespeichert heißt
 *   Vorschlagsname ([savedName]).
 * - Speichern (MUSTER-14, Eigentümer 2026-11-07) kennt zwei Modi. **Entwurf** ([savedId] null:
 *   „+ Neu“, „Selbst gestalten“, Tagesmuster anpassen): gespeichert wird nur auf Wunsch (Diskette,
 *   [markSaving]); [unsavedChanges] sagt, ob „Zurück“ nachfragen muss (Stand weicht von [opened] ab).
 *   **Bestehendes Muster** ([savedId] gesetzt, auch nach dem ersten Speichern eines Entwurfs): jede
 *   Änderung wird gespeichert ([needsWrite]; das Schreiben entprellt der Aufrufer). [saved] heißt:
 *   der Entwurf entspricht dem zuletzt geschriebenen Stand ([snapshot]) – der Kopf zeigt dann
 *   „· gespeichert“.
 * - Vorherige Fassung: Beim ersten Schreiben einer Sitzung, die ein schon vorhandenes Muster ändert
 *   ([existedBefore]), gibt [previousToKeep] den Stand beim Öffnen ([opened]) mit.
 *
 * [namePrefix] kommt aus den Ressourcen (`pattern_editor_title`), weil dieser Zustand keine
 * Texte kennen soll.
 */
@Stable
class PatternEditorState internal constructor(
    val namePrefix: String,
    start: PatternEdit,
) : DraftHandle {
    /** Der ganze Stand; jede Änderung ersetzt ihn ([PatternEdit] ist unveränderlich). */
    private var model: PatternEdit by mutableStateOf(start)

    /** Stand beim Öffnen. */
    val initial: FreePattern get() = model.initial

    /** Gab es den Eintrag schon vor dem Öffnen (Bearbeiten)? Siehe [PatternEdit.existedBefore]. */
    val existedBefore: Boolean get() = model.existedBefore

    /** Kennung dieser Editor-Sitzung ([PatternEdit.sessionKey]), überlebt Drehen und Prozesstod. */
    val sessionKey: Long get() = model.sessionKey

    /** Wohin [reset] führt ([PatternEdit.resetTo]). */
    val resetTo: FreePattern get() = model.resetTo

    /** Die eingestellte Folge; immer gültig. */
    val pattern: FreePattern get() = model.pattern

    /** Die gewählte Phase (Index in [pattern]); es ist immer eine gewählt. */
    val selected: Int get() = model.selected

    /** Dauer in Minuten (1–30, geklemmt); ändert die Folge nie. */
    var minutes: Int
        get() = model.minutes
        set(value) {
            model = model.withMinutes(value)
        }

    /** Hat die Person den Namen selbst getippt? Sonst folgt er den Zahlen. */
    val nameEdited: Boolean get() = model.nameEdited

    /** Id des gespeicherten Eintrags in „Eigene Kreationen“; null = noch nicht gespeichert. */
    val savedId: Long? get() = model.savedId

    /** Stand des gespeicherten Eintrags; null, solange nichts gespeichert ist. */
    val snapshot: PatternVersion? get() = model.snapshot

    /** Wie oft in dieser Sitzung geschrieben wurde (Anlegen und Auto-Speichern). */
    val writes: Int get() = model.writes

    /** Ein Entwurf wird gerade angelegt (Diskette getippt, Schreiben steht aus); überlebt Drehen. */
    val savePending: Boolean get() = model.savePending

    /** Die Vorlage, der die Folge gerade genau entspricht; null heißt „angepasst“. */
    val template: FreeTemplate? get() = model.template

    /** Führt [reset] noch irgendwohin (dann zeigt der Start den Reset)? */
    val modified: Boolean get() = model.modified

    /** Ist noch Platz für eine weitere Phase (höchstens 12)? */
    val canAdd: Boolean get() = model.canAdd

    /** Vorschlagsname der aktuellen Zahlen, z. B. „Eigenes Muster 4·1·6“. */
    val suggestedName: String get() = model.suggestedName

    /** Inhalt des Namensfelds ([PatternEdit.name]). */
    val name: String get() = model.name

    /** Der Name, unter dem gespeichert wird ([PatternEdit.savedName]). */
    val savedName: String get() = model.savedName

    /** Entspricht der Entwurf dem gespeicherten Eintrag (Kopf: „· gespeichert“)? */
    val saved: Boolean get() = model.saved

    /** Bestehendes Muster mit Änderungen, die noch nicht geschrieben sind (Auto-Speichern steht aus). */
    val needsWrite: Boolean get() = model.needsWrite

    /** Entwurf mit Änderungen, über die „Zurück“ nachfragen muss ([PatternEdit.unsavedChanges]). */
    override val unsavedChanges: Boolean get() = model.unsavedChanges

    /** Sagt der Kopf „gespeichert“ an? Einmal je Sitzung ([PatternEdit.announceSaved]). */
    val announceSaved: Boolean get() = model.announceSaved

    /** Was das nächste Schreiben als vorherige Fassung mitgibt ([PatternEdit.previousToKeep]). */
    fun previousToKeep(): PatternVersion? = model.previousToKeep()

    /** Stand beim Öffnen (Folge, Minuten, Name): Maß für [unsavedChanges] und die vorherige Fassung. */
    val opened: PatternVersion get() = model.opened

    private val exercise: Exercise by derivedStateOf { model.exercise() }

    /**
     * Der Entwurf als lauffähige Übung (Dauer [minutes]): für „Starten“ ohne Speichern, den Ton
     * der Vorschau und die Live-Einordnung (`lore`). Ein intensives Muster trägt `caution` und
     * seine Sicherheitshinweise.
     */
    fun exercise(): Exercise = exercise

    /** Die Anpassung für den Start: nur die Dauer, die Phasen stecken schon in [exercise]. */
    fun config(): SessionConfig = SessionConfig(minutes = minutes)

    /** Phase [index] wählen (Werkzeugleiste, Kurve, Ablauf-Liste); außerhalb der Folge bleibt die Auswahl. */
    fun select(index: Int) {
        model = model.select(index)
    }

    /** Phase [index] auf [seconds] setzen, geklemmt auf 1–30 s. */
    fun setSeconds(index: Int, seconds: Int) {
        model = model.setSeconds(index, seconds)
    }

    /** Neue Phase vom Typ [type] hinter der gewählten ([PatternEdit.add]). */
    fun add(type: FreePhaseType) {
        model = model.add(type)
    }

    /** Darf Phase [index] weg, ohne dass die Folge ungültig wird? */
    fun canRemove(index: Int): Boolean = model.canRemove(index)

    /** Entfernt Phase [index], wenn die Folge danach gültig bleibt ([PatternEdit.remove]). */
    fun remove(index: Int) {
        model = model.remove(index)
    }

    /** Folge auf die Vorlage [template] setzen ([PatternEdit.applyTemplate]). */
    fun applyTemplate(template: FreeTemplate) {
        model = model.applyTemplate(template)
    }

    /** Folge zurücksetzen ([PatternEdit.reset]). */
    fun reset() {
        model = model.reset()
    }

    /** Name aus dem Textfeld, auf [NAME_MAX] Zeichen gekürzt; ab jetzt folgt er nicht mehr den Zahlen. */
    fun updateName(text: String) {
        model = model.rename(text)
    }

    /**
     * Der Stand, der gespeichert würde (Folge, Minuten, bereinigter Name). Der Aufrufer bildet
     * ihn **vor** dem Schreiben, schreibt genau diese Werte und gibt ihn an [markSaved] zurück.
     */
    override fun draft(): PatternVersion = model.draft()

    /** Diskette getippt: Der Entwurf wird angelegt; bis dahin fragt „Zurück“ nicht nach. */
    override fun markSaving() {
        model = model.markSaving()
    }

    /** Das Anlegen ist gescheitert: wieder ein Entwurf ([PatternEdit.markSaveFailed]). */
    override fun markSaveFailed() {
        model = model.markSaveFailed()
    }

    /** Der Stand [written] wurde unter [id] gespeichert ([PatternEdit.markSaved]). */
    fun markSaved(id: Long, written: PatternVersion = draft()) {
        model = model.markSaved(id, written)
    }

    companion object {
        /** Höchstlänge des Namens (Nutzerentscheidung 2026-10-22). */
        const val NAME_MAX = PatternEdit.NAME_MAX

        /** Vorgabedauer eines neuen Musters, wie beim Muster des Tages (≈ 5 min). */
        const val DEFAULT_MINUTES = PatternEdit.DEFAULT_MINUTES

        /** Vorschlagsname zu [pattern], z. B. „Eigenes Muster 4·1·6“. */
        fun suggestedName(namePrefix: String, pattern: FreePattern): String = "$namePrefix ${pattern.numbers()}"

        /** Der Vorschlagsname von 2.11 als Funktion für [PatternEdit]. */
        private fun suggest(namePrefix: String): (FreePattern) -> String = { suggestedName(namePrefix, it) }

        /** Neues Muster: [pattern] (Vorgabe 4·6, [FreePattern.DEFAULT]), Dauer [minutes]. */
        fun new(
            namePrefix: String,
            pattern: FreePattern = FreePattern.DEFAULT,
            minutes: Int = DEFAULT_MINUTES,
        ): PatternEditorState = PatternEditorState(namePrefix, PatternEdit.new(suggest(namePrefix), pattern, minutes))

        /** Ein Muster des Tages als eigenes Muster anpassen ([PatternEdit.fromDaily]); noch nichts gespeichert. */
        fun fromDaily(namePrefix: String, spec: PatternSpec, minutes: Int = DEFAULT_MINUTES): PatternEditorState = PatternEditorState(namePrefix, PatternEdit.fromDaily(suggest(namePrefix), spec, minutes))

        /**
         * Ein gespeichertes Muster bearbeiten ([PatternEdit.forEdit]): Ein Name, der auf die Zahlen der
         * Folge endet („Eigenes Muster 4·1·6“, „Tagesmuster 4·2·6“), folgt ihnen weiter; ein frei
         * gewählter Name bleibt stehen.
         */
        fun forEdit(
            namePrefix: String,
            id: Long,
            pattern: FreePattern,
            minutes: Int?,
            name: String,
        ): PatternEditorState = PatternEditorState(namePrefix, PatternEdit.forEdit(suggest(namePrefix), id, pattern, minutes, name))

        /**
         * Sichert den ganzen Zustand über Konfigurationswechsel und Prozesstod, im Listenformat von
         * [PatternEdit.toSaveList] (nur Bundle-Typen ohne null).
         */
        fun saver(namePrefix: String): Saver<PatternEditorState, *> = listSaver(
            save = { state -> state.model.toSaveList() },
            restore = { list -> PatternEditorState(namePrefix, PatternEdit.fromSaveList(list, suggest(namePrefix))) },
        )
    }
}

/**
 * [PatternEditorState] über rememberSaveable; neue [keys] (etwa eine andere Muster-Id) legen den
 * Zustand mit [create] neu an. [create] bekommt den Namens-Präfix aus den Ressourcen, z. B.
 * `rememberPatternEditorState(id) { PatternEditorState.forEdit(it, id, pattern, minutes, name) }`.
 */
@Composable
fun rememberPatternEditorState(vararg keys: Any?, create: (namePrefix: String) -> PatternEditorState): PatternEditorState {
    val namePrefix = stringResource(R.string.pattern_editor_title)
    return rememberSaveable(*keys, namePrefix, saver = PatternEditorState.saver(namePrefix)) { create(namePrefix) }
}
