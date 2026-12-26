package app.atemkraft.data

import app.atemkraft.data.local.SavedPatternDao
import app.atemkraft.data.local.SavedPatternEntity
import app.atemkraft.data.local.columnSpec
import app.atemkraft.data.local.freePattern
import app.atemkraft.data.local.patternOrigin
import app.atemkraft.data.local.toSpec
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.DailyPattern
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.PatternTexts
import app.atemkraft.domain.supervisedScope
import app.atemkraft.domain.toFreePattern
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Ergebnis eines Imports: neu angelegt und als schon vorhanden übersprungen. */
data class ImportResult(val added: Int, val duplicates: Int)

/**
 * Ein gespeichertes Muster fürs UI: DB-Id + fertige Übung + Parameter, dazu Herkunft und
 * Vorgabedauer ([minutes], `null` = ≈ 5 min).
 *
 * [pattern] ist die Phasenfolge für den Editor: bei eigenen Mustern die gespeicherte freie Folge,
 * sonst (gespeicherte Tagesmuster, eigene Muster aus dem Editor mit vier Feldern, unlesbare Folge)
 * die vier Felder als Folge ([toFreePattern]). [spec] sind die vier Felder; bei einer freien Folge
 * nur deren Zusammenfassung ([columnSpec]) – für den Editor gilt [pattern].
 */
data class SavedPattern(
    val id: Long,
    val exercise: Exercise,
    val spec: PatternSpec,
    val origin: PatternOrigin = PatternOrigin.SAVED_DAILY,
    val minutes: Int? = null,
    val pattern: FreePattern = spec.toFreePattern(),
    val freeSequence: Boolean = false,
    val previous: PatternVersion? = null,
) {
    val activating: Boolean get() = spec.activating

    /** Der gespeicherte Stand als Fassung (Folge, Dauer, Name); fehlende Dauer = [DEFAULT_MINUTES]. */
    val version: PatternVersion get() = PatternVersion(pattern, minutes ?: DEFAULT_MINUTES, exercise.name)

    /**
     * Lässt sich eine vorherige Fassung wiederherstellen? Nur, wenn es eine gibt und sie sich vom
     * gespeicherten Stand unterscheidet (Detailseite, „Vorherige Fassung wiederherstellen“).
     */
    val canRestore: Boolean get() = previous != null && previous != version

    /**
     * Die kurze Musterzeile für Karten: bei einer freien Folge die Folge selbst ([FreePattern.hint]),
     * nicht deren Vier-Felder-Zusammenfassung [spec] – die erfände Phasen, die es nicht gibt.
     */
    val patternLine: String
        get() = if (freeSequence) pattern.hint() else PatternTexts.cardLineFor(spec)

    companion object {
        /** Dauer eines Musters ohne eigene Dauer (Spalte `minutes` leer), wie beim Muster des Tages (≈ 5 min). */
        const val DEFAULT_MINUTES = 5
    }
}

/**
 * Eine Fassung eines Musters: Folge, Dauer und Name – der Stand im Editor und die vorherige Fassung
 * ([SavedPattern.previous]), die „Vorherige Fassung wiederherstellen“ zurückholt.
 */
data class PatternVersion(val pattern: FreePattern, val minutes: Int, val name: String)

/**
 * Vom Nutzer gespeicherte Atemmuster (Room): gespeicherte Muster des Tages und eigene Muster aus
 * dem Editor. Hält zusätzlich den letzten DB-Stand der Liste ([current]), damit
 * [ExerciseRepository.byId] gespeicherte Übungen ohne Suspend-Aufruf auflösen kann (erster Wert
 * der Detailseite, Logbuch). Wer einem Muster folgen muss, nutzt [observe] bzw. [patterns]; was
 * gerade geschrieben wurde, geben [saveCustom] und [update] selbst zurück.
 *
 * @param clearOverrides löscht alle Detailseiten-Anpassungen einer Übung (DataStore), auch
 *   „Danach Stille“; [delete] und [unsave] rufen es auf, sonst bleiben sie nach dem Löschen liegen.
 * @param clearPatternOverrides löscht nur die Anpassungen, die das Muster selbst betreffen (Dauer,
 *   Phasen), „Danach Stille“ bleibt – sie gehört nicht zum Muster; [update] und [restorePrevious]
 *   rufen es auf, sonst überstimmen alte Anpassungen die neuen Werte.
 * @param forgetSafety vergisst die Sicherheits-Bestätigungen einer Übung (DataStore,
 *   `SettingsRepository.forgetSafety`); [delete] und [unsave] rufen es auf (MUSTER-06).
 * @param forgetMark nimmt die Markierung „Tut mir gut“ einer Übung zurück (DataStore); [delete]
 *   und [unsave] rufen es auf (SEC-PRIV-04: gelöscht ohne Reste).
 * @param overrideMinutes die auf der Detailseite gespeicherte Dauer einer Übung (DataStore), null
 *   = keine; [loadForEdit] und [restorePrevious] übernehmen sie, weil die Anpassung danach fällt.
 */
class SavedPatternsRepository(
    private val dao: SavedPatternDao,
    private val clearOverrides: suspend (exerciseId: String) -> Unit = {},
    private val clearPatternOverrides: suspend (exerciseId: String) -> Unit = {},
    private val overrideMinutes: suspend (exerciseId: String) -> Int? = { null },
    private val forgetSafety: suspend (exerciseId: String) -> Unit = {},
    private val forgetMark: suspend (exerciseId: String) -> Unit = {},
    scope: CoroutineScope = supervisedScope(Dispatchers.IO),
) {

    /** Aktuelle Liste, neueste zuerst (für die Liste „Eigene Kreationen“). */
    val patterns: Flow<List<SavedPattern>> = dao.all().map { list -> list.map { it.toSaved() } }

    /** Letzter DB-Stand für [byExerciseId]; leer, bis die DB zum ersten Mal antwortet. */
    private val current: StateFlow<List<SavedPattern>> = patterns.stateIn(scope, SharingStarted.Eagerly, emptyList())

    /**
     * Ist [daily] in [patterns] als Tagesmuster gespeichert? Entscheidend sind Herkunft und Zahlen
     * ([sameNumbers]), nicht der Anzeigename (CODE-05): Ein eigenes Muster mit gleichen Zahlen
     * zählt nicht, ein gespeichertes Tagesmuster unter anderem Namen (Import) schon.
     */
    fun isDailySaved(daily: DailyPattern, patterns: List<SavedPattern>): Boolean = patterns.any { it.origin == PatternOrigin.SAVED_DAILY && it.spec.sameNumbers(daily.spec) }

    /**
     * Schreibvorgänge nacheinander abarbeiten: Das Speicherzeichen zeigt den Zustand erst, wenn
     * die DB ihn liefert. Ein schneller Doppeltipp löst deshalb zweimal „speichern“ aus, und
     * Speichern/Entfernen dürfen sich nicht überholen.
     */
    private val writeLock = Mutex()

    /**
     * Speichert das Tagesmuster unter [name], in 2.11 „Muster 4·2·6“ ([PatternTexts.savedDailyName]), in der
     * Vorschau v3 nach Stil und Form („Ruhig ausklingen“, `PatternNames.dailyTitle`); ein gespeichertes
     * Tagesmuster mit gleichen Zahlen wird nicht doppelt angelegt (eigene Muster zählen nicht). Geprüft wird
     * in der DB, nicht in [current]: Das hinkt direkt nach dem vorigen Speichern noch hinterher.
     */
    suspend fun save(daily: DailyPattern, name: String = PatternTexts.savedDailyName(daily.spec)) {
        writeLock.withLock {
            if (dao.snapshot().any { it.isSavedDaily(daily) }) return
            insert(entityOf(daily.spec, name, SavedPatternEntity.ORIGIN_DAILY, minutes = null))
        }
    }

    /**
     * Legt ein im Editor frei gestaltetes Muster an und speichert die Folge ([FreePattern.toCompact])
     * samt Zusammenfassung in den vier Feldern ([columnSpec]). [pattern] muss gültig sein
     * ([FreePattern.isValid]), [minutes] in [AdjustLimits.MINUTES] liegen. Ein leerer [name] wird zum
     * Vorschlagsnamen („Eigenes Muster 3·1·6“, siehe [nameFor]). Gibt das angelegte Muster zurück.
     */
    suspend fun saveCustom(pattern: FreePattern, minutes: Int, name: String): SavedPattern {
        requireValid(pattern, minutes)
        return writeLock.withLock {
            val entity = entityOf(pattern.columnSpec(), nameFor(pattern, name), SavedPatternEntity.ORIGIN_CUSTOM, minutes)
                .copy(phases = pattern.toCompact())
            insert(entity).toSaved()
        }
    }

    /**
     * Schreibt eine neue Folge, Dauer und Namen in dasselbe Muster (gleiche Id, gleiches
     * Anlagedatum) und macht es zum eigenen Muster – auch ein gespeichertes Tagesmuster.
     * Löscht die Detailseiten-Anpassungen des Musters bis auf „Danach Stille“
     * ([clearPatternOverrides]). `null`, wenn es das Muster nicht mehr gibt.
     *
     * [previous] legt im selben Schreibvorgang die vorherige Fassung ab (der Editor gibt beim ersten
     * Auto-Speichern einer Sitzung den Stand beim Öffnen mit, danach `null`: die abgelegte bleibt). [clearPrevious]
     * nimmt sie weg (der Editor schreibt wieder den Stand beim Öffnen eines Musters, das vorher keine hatte,
     * [PatternEdit.previousChange]).
     */
    suspend fun update(id: Long, pattern: FreePattern, minutes: Int, name: String, previous: PatternVersion? = null, clearPrevious: Boolean = false): SavedPattern? {
        requireValid(pattern, minutes)
        return writeLock.withLock {
            previous?.let { dao.setPrevious(id, it.pattern.toCompact(), it.minutes, nameFor(it.pattern, it.name)) }
            if (previous == null && clearPrevious) dao.setPrevious(id, null, null, null)
            writeCustom(id, pattern.columnSpec(), pattern.toCompact(), minutes, nameFor(pattern, name))
        }?.also { clearPatternOverrides(ExerciseIds.saved(id)) }?.toSaved()
    }

    /**
     * „Vorherige Fassung wiederherstellen“ (Detailseite): tauscht den gespeicherten Stand mit der
     * vorherigen Fassung – so ist auch das Wiederherstellen umkehrbar. Der abgelegte Stand trägt die
     * Dauer, die die Detailseite zeigt (eine dort gespeicherte Dauer, wie in [loadForEdit]): Sonst
     * ginge sie mit den Anpassungen verloren, die wie bei [update] fallen ([clearPatternOverrides]).
     * `null`, wenn es das Muster oder keine (lesbare) vorherige Fassung gibt.
     */
    suspend fun restorePrevious(id: Long): SavedPattern? = writeLock.withLock {
        val row = dao.byId(id) ?: return@withLock null
        val previous = row.previousVersion() ?: return@withLock null
        val stored = row.toSaved().version
        val current = overrideMinutes(ExerciseIds.saved(id))?.coerceIn(AdjustLimits.MINUTES)?.let { stored.copy(minutes = it) } ?: stored
        dao.setPrevious(id, current.pattern.toCompact(), current.minutes, current.name)
        writeCustom(id, previous.pattern.columnSpec(), previous.pattern.toCompact(), previous.minutes, previous.name)
    }?.also { clearPatternOverrides(ExerciseIds.saved(id)) }?.toSaved()

    /**
     * Legt eine Kopie des Musters [id] als eigenes Muster an (Detailseite, „Duplizieren“): dieselbe
     * Folge, die Dauer, die die Detailseite zeigt (eine dort gespeicherte Dauer wird zur Dauer der
     * Kopie, wie in [loadForEdit]), Name aus [copyName] (z. B. „Abendwelle (Kopie)“, gekürzt auf
     * [PatternBackup.MAX_NAME] Zeichen – gekürzt wird der Name davor, nie der Zusatz). Ohne vorherige
     * Fassung, ohne Anpassungen und ohne Sicherheits-Bestätigung (neue Id). `null`, wenn es das
     * Muster nicht mehr gibt.
     */
    suspend fun duplicate(id: Long, copyName: (String) -> String): SavedPattern? {
        val source = loadForEdit(id) ?: return null
        val base = source.exercise.name
        val overflow = copyName(base).length - PatternBackup.MAX_NAME
        val name = copyName(if (overflow > 0) base.dropLast(overflow).trimEnd() else base)
        return saveCustom(source.pattern, (source.minutes ?: SavedPattern.DEFAULT_MINUTES).coerceIn(AdjustLimits.MINUTES), name)
    }

    /** Schreibt Folge, Dauer und Namen in die Zeile [id]; nur unter [writeLock]. `null`, wenn es sie nicht gibt. */
    private suspend fun writeCustom(id: Long, spec: PatternSpec, phases: String?, minutes: Int, name: String): SavedPatternEntity? {
        val changed = dao.updateCustom(
            id = id,
            name = name,
            inhale = spec.inhale,
            holdFull = spec.holdFull,
            exhale = spec.exhale,
            holdEmpty = spec.holdEmpty,
            activating = spec.activating,
            minutes = minutes,
            phases = phases,
        )
        return if (changed == 0) null else dao.byId(id)
    }

    /**
     * Das Muster mit DB-Id [id] für den Editor (Bearbeiten-Modus), die Folge steht in
     * [SavedPattern.pattern]; null, wenn es fehlt. Hat die
     * Detailseite eine eigene Dauer gespeichert, gilt sie als [SavedPattern.minutes]: Die Seite
     * zeigt diese Dauer, und [update] übernimmt sie in die Spalte, bevor es die Anpassung
     * löscht – statt sie still auf die Vorgabe zurückzusetzen.
     */
    suspend fun loadForEdit(id: Long): SavedPattern? {
        val saved = dao.byId(id)?.toSaved() ?: return null
        val minutes = overrideMinutes(ExerciseIds.saved(id))?.coerceIn(AdjustLimits.MINUTES) ?: return saved
        return saved.copy(minutes = minutes)
    }

    /**
     * Die Übung zu [exerciseId] („muster-7“), solange es sie gibt: Die Detailseite zeigt so nach
     * dem Bearbeiten sofort die neuen Werte. Der erste Wert kommt aus der DB; `null` heißt, das
     * Muster gibt es nicht (mehr).
     */
    fun observe(exerciseId: String): Flow<Exercise?> {
        val id = ExerciseIds.savedIdOf(exerciseId) ?: return flowOf(null)
        return patterns.map { list -> list.firstOrNull { it.id == id }?.exercise }.distinctUntilChanged()
    }

    /**
     * Das Muster mit DB-Id [id] samt vorheriger Fassung ([SavedPattern.previous]); folgt der DB,
     * `null` heißt, es gibt das Muster nicht (mehr). Für die Detailseite (Wiederherstellen).
     */
    fun observeSaved(id: Long): Flow<SavedPattern?> = patterns.map { list -> list.firstOrNull { it.id == id } }.distinctUntilChanged()

    /**
     * Löscht das Muster und räumt hinter ihm auf: Detailseiten-Anpassungen und Sicherheits-
     * Bestätigungen seiner Übungs-Kennung („muster-7“) fallen mit weg ([remove]).
     */
    suspend fun delete(id: Long) {
        writeLock.withLock { remove(id) }
    }

    /**
     * Nimmt das Tagesmuster wieder heraus (Speicherzeichen abgewählt) und räumt wie [delete] auf.
     * Gesucht wird per Herkunft und Zahlen in der DB, nicht in [current]: Das hinkt direkt nach dem
     * Speichern noch hinterher. Ein eigenes Muster mit gleichen Zahlen bleibt stehen.
     */
    suspend fun unsave(daily: DailyPattern) {
        writeLock.withLock {
            dao.snapshot().filter { it.isSavedDaily(daily) }.forEach { remove(it.id) }
        }
    }

    /**
     * Erst aufräumen, dann die Zeile löschen; nur unter [writeLock]. Scheitert das Aufräumen
     * (DataStore), bleibt das Muster stehen und der Fehler geht an den Aufrufer (App-Scope:
     * `UncaughtErrors`) – ein neuer Versuch räumt dann vollständig auf. Umgekehrt blieben Reste
     * einer Id liegen, die niemand mehr löscht. Scheitert erst das Löschen, sind nur Anpassungen
     * und Bestätigungen fort: Der Hinweis fragt dann einmal mehr, das ist die sichere Richtung.
     */
    private suspend fun remove(id: Long) {
        val exerciseId = ExerciseIds.saved(id)
        clearOverrides(exerciseId)
        forgetSafety(exerciseId)
        forgetMark(exerciseId)
        dao.delete(id)
    }

    suspend fun isEmpty(): Boolean = dao.snapshot().isEmpty()

    /**
     * Alle gespeicherten Muster samt Anpassung als Export-Datei (älteste zuerst). Eigene Muster
     * mit freier Folge tragen sie in `phases` (Normalform von [FreePattern.toCompact]) und ihre
     * Zusammenfassung in den vier Feldern; eine unlesbare Folge wird nicht exportiert, dann
     * gelten die vier Felder.
     */
    suspend fun exportFile(
        nowEpochMs: Long,
        markedOf: suspend (exerciseId: String) -> Boolean = { false },
        overridesOf: suspend (exerciseId: String) -> IntervalOverrides?,
    ): PatternBackupFile = PatternBackupFile(
        exportedAtEpochMs = nowEpochMs,
        patterns = dao.snapshot().map { e ->
            PatternBackupEntry(
                name = e.name,
                inhale = e.inhale,
                holdFull = e.holdFull,
                exhale = e.exhale,
                holdEmpty = e.holdEmpty,
                activating = e.activating,
                createdAtEpochMs = e.createdAtEpochMs,
                overrides = overridesOf(ExerciseIds.saved(e.id))?.toBackup(),
                origin = SavedPatternEntity.storedOrigin(e.patternOrigin()),
                minutes = e.minutes,
                phases = e.freePattern()?.toCompact(),
                marked = markedOf(ExerciseIds.saved(e.id)),
            )
        },
    )

    /**
     * Legt die Einträge an, die es noch nicht gibt (Dublette, auch innerhalb der Datei: bei
     * Tagesmustern gleiche Zahlen wie bei [save], sonst gleicher Zeitpunkt und gleiche Werte, bei
     * freien Folgen Zeitpunkt und Folge). Anpassungen und die
     * Markierung „Tut mir gut“ ([mark]) landen unter der neuen Id des Musters. Fehlt die Herkunft (Dateien bis 1.6.8), ist es ein
     * Tagesmuster; ein unbekannter Wert wird „custom“. Ein Eintrag mit Folge wird ein eigenes
     * Muster, die vier Felder schreibt die App aus der Folge neu ([columnSpec]) – die Werte der
     * Datei dafür zählen nicht. [entries] kommen aus [PatternBackup.decode] (geprüft).
     */
    suspend fun import(
        entries: List<PatternBackupEntry>,
        mark: suspend (exerciseId: String) -> Unit = {},
        writeOverrides: suspend (exerciseId: String, overrides: PatternBackupOverrides) -> Unit,
    ): ImportResult {
        val rows = dao.snapshot()
        val known = rows.map { PatternBackup.identity(it) }.toMutableSet()
        val dailies = rows.filter { it.patternOrigin() == PatternOrigin.SAVED_DAILY }.map { it.toSpec() }.toMutableList()
        var added = 0
        for (entry in entries) {
            val free = FreePattern.parse(entry.phases)
            // 0 s Halten heißt „kein Halten“ wie überall sonst ([columnSpec]): sonst zeigte die Karte
            // „Halten voll 0 s“, und das Tagesmuster gälte nicht als gespeichert.
            val spec = free?.columnSpec() ?: PatternSpec(
                entry.inhale,
                entry.holdFull?.takeIf { it > 0 },
                entry.exhale,
                entry.holdEmpty?.takeIf { it > 0 },
                entry.activating,
            )
            val origin = if (free != null) PatternOrigin.CUSTOM else SavedPatternEntity.originOf(entry.origin ?: SavedPatternEntity.ORIGIN_DAILY)
            // Ein Tagesmuster ist an Herkunft und Zahlen erkennbar wie bei [save]; der Zeitpunkt
            // zählt nicht – dasselbe Muster von einem anderen Gerät ist keine zweite Zeile.
            val duplicate = if (origin == PatternOrigin.SAVED_DAILY) {
                dailies.any { it.sameNumbers(spec) }.also { if (!it) dailies += spec }
            } else {
                !known.add(PatternBackup.identity(entry.createdAtEpochMs, spec.inhale, spec.holdFull, spec.exhale, spec.holdEmpty, spec.activating, free?.toCompact()))
            }
            if (duplicate) continue
            val entity = writeLock.withLock {
                insert(
                    SavedPatternEntity(
                        name = entry.name.trim(),
                        inhale = spec.inhale,
                        holdFull = spec.holdFull,
                        exhale = spec.exhale,
                        holdEmpty = spec.holdEmpty,
                        activating = spec.activating,
                        createdAtEpochMs = entry.createdAtEpochMs,
                        origin = SavedPatternEntity.storedOrigin(origin),
                        minutes = entry.minutes,
                        phases = free?.toCompact(),
                    ),
                )
            }
            entry.overrides?.let { writeOverrides(ExerciseIds.saved(entity.id), it) }
            if (entry.marked) mark(ExerciseIds.saved(entity.id))
            added++
        }
        return ImportResult(added = added, duplicates = entries.size - added)
    }

    /** Synchrone Auflösung aus dem letzten DB-Stand ([ExerciseRepository.byId]). */
    fun byExerciseId(exerciseId: String): Exercise? {
        val id = ExerciseIds.savedIdOf(exerciseId) ?: return null
        return current.value.firstOrNull { it.id == id }?.exercise
    }

    /**
     * Name eines eigenen Musters: die bereinigte Eingabe ([PatternBackup.cleanName], höchstens
     * 80 Zeichen), bei leerer Eingabe der Vorschlag „Eigenes Muster 3·1·6“ aus den Sekunden.
     */
    fun nameFor(pattern: FreePattern, input: String): String = PatternBackup.cleanName(input).ifEmpty { suggestedName(pattern) }

    private fun requireValid(pattern: FreePattern, minutes: Int) {
        require(pattern.isValid()) { "Ungültige freie Folge: ${pattern.validate()}" }
        require(minutes in AdjustLimits.MINUTES) { "Dauer außerhalb ${AdjustLimits.MINUTES} min: $minutes" }
    }

    private suspend fun insert(entity: SavedPatternEntity): SavedPatternEntity = entity.copy(id = dao.insert(entity))

    /**
     * Ist diese Zeile das gespeicherte [daily]? Herkunft „daily“ und dieselben Zahlen: Ein
     * gespeichertes Tagesmuster ändert seine vier Felder nie (Bearbeiten macht es zum eigenen
     * Muster, [SavedPatternDao.updateCustom]), die Zahlen sind also sein fester Schlüssel – auch
     * für Zeilen und Sicherungsdateien aus älteren Versionen, ohne neue Spalte.
     */
    private fun SavedPatternEntity.isSavedDaily(daily: DailyPattern): Boolean = patternOrigin() == PatternOrigin.SAVED_DAILY && toSpec().sameNumbers(daily.spec)

    /**
     * Zeile → Muster fürs UI. Eine lesbare Folge ([freePattern]) baut die Übung; fehlt sie oder
     * ist sie unlesbar (beschädigte Zeile), gelten die vier Felder: Das Muster bleibt in der Liste,
     * startbar, bearbeitbar und löschbar, statt still zu verschwinden.
     */
    private fun SavedPatternEntity.toSaved(): SavedPattern {
        val spec = toSpec()
        val origin = patternOrigin()
        val free = freePattern()
        val exerciseId = ExerciseIds.saved(id)
        return SavedPattern(
            id = id,
            exercise = if (free != null) {
                GeneratedExercises.exerciseFrom(free, exerciseId, name, minutes)
            } else {
                GeneratedExercises.exerciseFrom(spec, exerciseId, name, origin, minutes)
            },
            spec = spec,
            origin = origin,
            minutes = minutes,
            pattern = free ?: spec.toFreePattern(),
            freeSequence = free != null,
            previous = previousVersion(),
        )
    }

    /** Die vorherige Fassung dieser Zeile; `null` ohne sie oder wenn ihre Folge nicht lesbar ist. */
    private fun SavedPatternEntity.previousVersion(): PatternVersion? {
        val pattern = FreePattern.parse(previousPhases) ?: return null
        return PatternVersion(pattern, (previousMinutes ?: SavedPattern.DEFAULT_MINUTES).coerceIn(AdjustLimits.MINUTES), previousName?.takeIf { it.isNotBlank() } ?: nameFor(pattern, ""))
    }

    companion object {
        /**
         * Gleiche Sekunden in allen vier Feldern – dasselbe, was früher der Name „Muster 4·2·6“
         * verglich ([PatternTexts.numbersOf]); [PatternSpec.activating] folgt beim Tagesmuster aus
         * den Zahlen und zählt nicht mit.
         */
        private fun PatternSpec.sameNumbers(other: PatternSpec): Boolean = inhale == other.inhale && holdFull == other.holdFull && exhale == other.exhale && holdEmpty == other.holdEmpty

        /** Vorschlagsname einer freien Folge, z. B. „Eigenes Muster 3·1·6“ ([FreePattern.numbers]). */
        fun suggestedName(pattern: FreePattern): String = "Eigenes Muster ${pattern.numbers()}"

        private fun entityOf(spec: PatternSpec, name: String, origin: String, minutes: Int?) = SavedPatternEntity(
            name = name,
            inhale = spec.inhale,
            holdFull = spec.holdFull,
            exhale = spec.exhale,
            holdEmpty = spec.holdEmpty,
            activating = spec.activating,
            createdAtEpochMs = System.currentTimeMillis(),
            origin = origin,
            minutes = minutes,
        )
    }
}
