package app.atemkraft.data

import app.atemkraft.data.local.SavedPatternEntity
import app.atemkraft.data.local.columnSpec
import app.atemkraft.data.local.freePattern
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.BREATH_BEFORE_MAX_MINUTES
import app.atemkraft.domain.BreathFormNames
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.GONG_INTERVAL_MAX_MINUTES
import app.atemkraft.domain.GONG_INTERVAL_MIN_MINUTES
import app.atemkraft.domain.MEDITATION_MAX_MINUTES
import app.atemkraft.domain.MEDITATION_MIN_MINUTES
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.withinGuardrails
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Datei-Format für Export/Import gespeicherter Muster (JSON). Bewusst nur Werte, Herkunft und
 * Dauer, keine Seeds, Texte oder Wiederholungszahlen – die baut
 * [app.atemkraft.domain.GeneratedExercises.exerciseFrom] beim Laden aus Werten, Herkunft
 * (`origin`) und Dauer (`minutes`) neu. Eine Import-Datei ist nicht vertrauenswürdige Eingabe:
 * [PatternBackup.decode] begrenzt Größe und Anzahl und verwirft unplausible Einträge, statt
 * abzubrechen.
 *
 * `origin` und `minutes` kamen mit dem Muster-Editor hinzu, ohne die [PatternBackup.VERSION] zu
 * erhöhen: Beide sind optional, Dateien von 1.6.8 und älter gelten als gespeicherte Tagesmuster
 * ohne eigene Dauer. Ältere App-Versionen überlesen die Felder (`ignoreUnknownKeys`); ein eigenes
 * Muster zeigt dort die Texte eines gespeicherten Tagesmusters und dauert etwa 5 min.
 *
 * Ebenso optional kam `phases` hinzu, die freie Phasenfolge eines eigenen Musters („Frei
 * gestalten“, Textform von [app.atemkraft.domain.FreePattern.toCompact]). Die vier Felder
 * tragen dann deren Zusammenfassung: Ältere App-Versionen lesen nur sie (und verwerfen den
 * Eintrag, wenn die Zusammenfassung ihre Leitplanken verlässt); diese Version nimmt die Folge und
 * rechnet die vier Felder daraus neu.
 *
 * **Version 2 (ab 2.9.0) ist die Sicherung „alles“:** neben den Mustern das Logbuch samt Befinden
 * ([logbook]), die Markierungen „Tut mir gut“ ([marked]: eingebaute Übungen und seit 2.12 die
 * Meditation; die gespeicherter Muster stehen am Muster, [PatternBackupEntry.marked]) und die Einstellungen ohne
 * Gerätespezifisches ([settings]). Der Formatname bleibt „atemkraft-muster“, damit es eine
 * Dateifamilie bleibt; Dateien der Version 1 (nur Muster) liest diese Version weiter, ältere
 * App-Versionen weisen Version 2 ab, statt die Hälfte still zu verlieren.
 *
 * Jedes Feld trägt seinen Namen als `@SerialName`: Er ist Teil des Formats, eine umbenannte Property
 * darf ihn nicht ändern (docs/spec/v3-migration.md §1).
 */
@Serializable
data class PatternBackupFile(
    @SerialName("format")
    val format: String = PatternBackup.FORMAT,
    @SerialName("version")
    val version: Int = PatternBackup.VERSION,
    @SerialName("exportedAtEpochMs")
    val exportedAtEpochMs: Long,
    @SerialName("patterns")
    val patterns: List<PatternBackupEntry>,
    @SerialName("logbook")
    val logbook: List<LogBackupEntry> = emptyList(),
    @SerialName("marked")
    val marked: List<String> = emptyList(),
    @SerialName("settings")
    val settings: SettingsBackup? = null,
)

/**
 * Ein Logbuch-Eintrag in der Sicherung; Enums unter ihrem Namen wie in der Datenbank. Beim Einlesen
 * nicht vertrauenswürdig ([PatternBackup.decode]): unbekannte Art oder Familie verwirft den
 * Eintrag, ein unbekanntes Befinden gilt als nicht beantwortet.
 */
@Serializable
data class LogBackupEntry(
    @SerialName("exerciseId")
    val exerciseId: String,
    @SerialName("exerciseName")
    val exerciseName: String,
    @SerialName("family")
    val family: String? = null,
    @SerialName("kind")
    val kind: String = "BREATHING",
    @SerialName("startedAtEpochMs")
    val startedAtEpochMs: Long,
    @SerialName("durationMs")
    val durationMs: Long,
    @SerialName("roundsCompleted")
    val roundsCompleted: Int = 0,
    @SerialName("feeling")
    val feeling: String? = null,
    /** Stille nach der Atemübung, in [durationMs] enthalten (ab 2.12, „Atmen → Stille“); fehlt = keine. */
    @SerialName("silenceMs")
    val silenceMs: Long? = null,
)

/**
 * Einstellungen in der Sicherung: nur, was auf jedem Gerät gleich gilt. Nicht darin: Stimme (muss
 * neu geladen werden), Erinnerung (braucht die Benachrichtigungs-Erlaubnis des neuen Geräts),
 * bestätigte Sicherheitshinweise (lieber einmal zu oft), Willkommenskarte, gefragte Erlaubnis,
 * Marken einer beschädigten Datei. Jedes Feld ist optional; ein fehlendes oder unplausibles lässt
 * die Einstellung auf dem Gerät, wie sie ist. [adjustments]: Anpassungen eingebauter Übungen (die
 * der Muster stehen am Muster).
 *
 * [breathForm] (Name einer Atemfigur, `breath_form_name`) und [sessionDark] („Beim Atmen dunkel“) kamen mit der neuen
 * Oberfläche (3.0) dazu, ohne die [PatternBackup.VERSION] zu erhöhen: Sie stehen nur in der Datei, wenn sie auf dem Gerät
 * gesetzt sind (`@EncodeDefault(NEVER)`), sonst ist die Datei Zeichen für Zeichen die von 2.12 (Release-Schutz,
 * `PatternBackupTest`). Ältere App-Versionen überlesen sie (`ignoreUnknownKeys`).
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class SettingsBackup(
    @SerialName("soundMode")
    val soundMode: String? = null,
    @SerialName("transition")
    val transition: String? = null,
    @SerialName("volume")
    val volume: String? = null,
    @SerialName("haptics")
    val haptics: Boolean? = null,
    @SerialName("hapticWave")
    val hapticWave: Boolean? = null,
    @SerialName("speakPhases")
    val speakPhases: Boolean? = null,
    @SerialName("gongLong")
    val gongLong: Boolean? = null,
    @SerialName("showSafetyWarning")
    val showSafetyWarning: Boolean? = null,
    @SerialName("showNextPhase")
    val showNextPhase: Boolean? = null,
    @SerialName("showProgress")
    val showProgress: Boolean? = null,
    @SerialName("showSeconds")
    val showSeconds: Boolean? = null,
    @SerialName("autoCalm")
    val autoCalm: Boolean? = null,
    @SerialName("silenceAfter")
    val silenceAfter: Boolean? = null,
    @SerialName("afterglow")
    val afterglow: Boolean? = null,
    @SerialName("meditationAutoCalm")
    val meditationAutoCalm: Boolean? = null,
    @SerialName("meditationShowProgress")
    val meditationShowProgress: Boolean? = null,
    @SerialName("meditationShowTime")
    val meditationShowTime: Boolean? = null,
    @SerialName("meditationMode")
    val meditationMode: String? = null,
    @SerialName("meditationMinutes")
    val meditationMinutes: Int? = null,
    @SerialName("meditationStartEndGong")
    val meditationStartEndGong: Boolean? = null,
    @SerialName("meditationInterval")
    val meditationInterval: Boolean? = null,
    @SerialName("meditationSpeech")
    val meditationSpeech: Boolean? = null,
    @SerialName("meditationBreathBefore")
    val meditationBreathBefore: Int? = null,
    @SerialName("meditationBodyScan")
    val meditationBodyScan: Boolean? = null,
    @SerialName("meditationSleepEnding")
    val meditationSleepEnding: Boolean? = null,
    @SerialName("gongIntervalMinutes")
    val gongIntervalMinutes: Int? = null,
    // Nur noch lesbar, nie geschrieben: „Serie zeigen“ ist gestrichen (E8); alte Dateien tragen den Wert, er bleibt ungenutzt.
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("showStreak")
    val showStreak: Boolean? = null,
    @SerialName("askFeeling")
    val askFeeling: Boolean? = null,
    @SerialName("adjustments")
    val adjustments: Map<String, PatternBackupOverrides> = emptyMap(),
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("breathForm")
    val breathForm: String? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("sessionDark")
    val sessionDark: Boolean? = null,
)

@Serializable
data class PatternBackupEntry(
    @SerialName("name")
    val name: String,
    @SerialName("inhale")
    val inhale: Double,
    @SerialName("holdFull")
    val holdFull: Double? = null,
    @SerialName("exhale")
    val exhale: Double,
    @SerialName("holdEmpty")
    val holdEmpty: Double? = null,
    @SerialName("activating")
    val activating: Boolean,
    @SerialName("createdAtEpochMs")
    val createdAtEpochMs: Long,
    /** Session-Anpassung des Musters (Dauer in Minuten, Phasen in Sekunden); null = nie angepasst. */
    @SerialName("overrides")
    val overrides: PatternBackupOverrides? = null,
    /**
     * Herkunft: „daily“ (gespeichertes Muster des Tages) oder „custom“ (eigenes Muster). Fehlt
     * sie, ist es ein Tagesmuster (Dateien bis 1.6.8); ein unbekannter Wert gilt als eigenes Muster.
     */
    @SerialName("origin")
    val origin: String? = null,
    /** Vorgabedauer eigener Muster in Minuten ([AdjustLimits.MINUTES]); null = ≈ 5 min wie beim Muster des Tages. */
    @SerialName("minutes")
    val minutes: Int? = null,
    /**
     * Freie Phasenfolge eines eigenen Musters, z. B. „in:4,hold:1,out:6“; null = es gelten die
     * vier Felder (gespeicherte Tagesmuster, Dateien bis 1.6.8). Nur zusammen mit einer Herkunft
     * außer „daily“ plausibel.
     */
    @SerialName("phases")
    val phases: String? = null,
    /**
     * Mit ◉ als „Tut mir gut“ markiert (seit 2.12). Am Muster statt in der Liste [PatternBackupFile.marked]:
     * Beim Einlesen bekommt das Muster eine neue Id, die Markierung folgt ihm.
     */
    @SerialName("marked")
    val marked: Boolean = false,
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class PatternBackupOverrides(
    @SerialName("duration")
    val duration: Int? = null,
    @SerialName("inhale")
    val inhale: Int? = null,
    @SerialName("hold")
    val hold: Int? = null,
    @SerialName("exhale")
    val exhale: Int? = null,
    /** „Danach Stille“ in Minuten, 0 = aus (seit v2.12; ältere Dateien ohne, ältere Apps überlesen es). */
    @SerialName("silence")
    val silence: Int? = null,
    /**
     * [UNIT_MINUTES] an der Box-Atmung: Ihre Dauer steht seit 3.0 in Minuten. Fehlt das Feld dort, sind es Runden einer
     * älteren Datei ([boxRoundsToMinutes]). Sonst steht es nie in der Datei; ältere Versionen überlesen es.
     */
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    @SerialName("durationUnit")
    val durationUnit: String? = null,
) {
    /** Dieselben Werte als Anpassung der Detailseite. */
    fun toIntervals(): IntervalOverrides = IntervalOverrides(duration, inhale, hold, exhale, silence)

    companion object {
        const val UNIT_MINUTES = "min"
    }
}

/**
 * Ergebnis des Einlesens: gültige Muster ([entries]), Logbuch-Einträge ([logbook]), Markierungen
 * ([marked]) und Einstellungen ([settings], schon auf Plausibles reduziert); [invalid] verworfene
 * Muster und Logbuch-Einträge, [truncated] über [PatternBackup.MAX_PATTERNS] und [logTruncated] über
 * [PatternBackup.MAX_LOG_ENTRIES] nicht gelesene.
 */
data class DecodedBackup(
    val entries: List<PatternBackupEntry>,
    val invalid: Int,
    val truncated: Int = 0,
    val logbook: List<SessionLogEntry> = emptyList(),
    val logTruncated: Int = 0,
    val marked: Set<String> = emptySet(),
    val settings: SettingsBackup? = null,
) {
    /** Nichts darin, das sich übernehmen ließe. */
    val isEmpty: Boolean get() = entries.isEmpty() && logbook.isEmpty() && marked.isEmpty() && settings == null
}

object PatternBackup {
    const val FORMAT = "atemkraft-muster"
    const val VERSION = 2

    /**
     * Obergrenzen gegen manipulierte oder versehentlich gewählte große Dateien. 8 MiB tragen
     * [MAX_LOG_ENTRIES] Einträge (je rund 250 Bytes) – Jahre täglichen Übens.
     */
    const val MAX_BYTES = 8 * 1024 * 1024
    const val MAX_PATTERNS = 500
    const val MAX_LOG_ENTRIES = 20_000
    const val MAX_MARKED = 200

    /** Höchstdauer eines Logbuch-Eintrags (längste Übung samt längster Stille, oder eine offene Meditation über Nacht). */
    private const val MAX_DURATION_MS = 48 * 60 * 60 * 1000L

    /** Höchstzahl Runden eines Eintrags (weit über jeder Übung). */
    private const val MAX_ROUNDS = 100_000

    /** Erlaubte Zeichen einer Übungs-Id (eingebaute, „muster-12“, „meditation“). */
    private val EXERCISE_ID = Regex("[A-Za-z0-9_-]{1,64}")

    /** Byte-Order-Mark, wie ihn ein Editor vor eine UTF-8-Datei setzen kann. */
    private const val BYTE_ORDER_MARK = "\uFEFF"

    /** Höchstlänge eines Musternamens (Import und Editor). */
    const val MAX_NAME = 80

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun encode(file: PatternBackupFile): String = json.encodeToString(PatternBackupFile.serializer(), file)

    /**
     * Liest eine Sicherung (Version 1: nur Muster, Version 2: alles); null, wenn sie keine
     * Atemkraft-Sicherung ist. Die Byte-Grenze setzt schon der Aufrufer beim Lesen ([MAX_BYTES]);
     * hier nur noch als Zeichen-Obergrenze. [builtInIds] sind die Ids eingebauter Übungen: Nur sie
     * dürfen markiert sein oder eine Anpassung in den Einstellungen tragen. Ein UTF-8-BOM am Anfang
     * (manche Editoren setzen ihn beim Speichern) zählt nicht zum JSON.
     */
    fun decode(text: String, builtInIds: Set<String> = emptySet()): DecodedBackup? {
        if (text.length > MAX_BYTES) return null
        val body = text.removePrefix(BYTE_ORDER_MARK)
        val file = runCatching { json.decodeFromString(PatternBackupFile.serializer(), body) }.getOrNull()
            ?: return null
        if (file.format != FORMAT || file.version !in 1..VERSION) return null
        val candidates = file.patterns.take(MAX_PATTERNS)
        val valid = candidates.filter { it.isPlausible() }.map { it.normalized() }
        val logCandidates = file.logbook.take(MAX_LOG_ENTRIES)
        val log = logCandidates.mapNotNull { it.toDomainOrNull() }
        return DecodedBackup(
            entries = valid,
            invalid = candidates.size - valid.size + logCandidates.size - log.size,
            truncated = file.patterns.size - candidates.size,
            logbook = log,
            logTruncated = file.logbook.size - logCandidates.size,
            marked = file.marked.filter { it in builtInIds || it == ExerciseIds.MEDITATION }.take(MAX_MARKED).toSet(),
            settings = file.settings?.plausible(builtInIds),
        )
    }

    /** Der Eintrag eines Logbuch-Eintrags in der Sicherung. */
    fun logEntry(entry: SessionLogEntry): LogBackupEntry = LogBackupEntry(
        exerciseId = entry.exerciseId,
        exerciseName = entry.exerciseName,
        family = entry.family?.name,
        kind = entry.kind.name,
        startedAtEpochMs = entry.startedAtEpochMs,
        durationMs = entry.durationMs,
        roundsCompleted = entry.roundsCompleted,
        feeling = entry.feeling?.name,
        silenceMs = entry.silenceMs,
    )

    /**
     * Ein Eintrag, den die App selbst geschrieben haben könnte, sonst null: bekannte Art, bei
     * Atemübungen eine bekannte Familie (Meditation ohne), Id und Name sauber, Zeiten in den Grenzen.
     */
    private fun LogBackupEntry.toDomainOrNull(): SessionLogEntry? {
        val kind = SessionKind.entries.firstOrNull { it.name == kind } ?: return null
        val family = family?.let { name -> BreathingFamily.entries.firstOrNull { it.name == name } ?: return null }
        val plausible = EXERCISE_ID.matches(exerciseId) && isCleanName(exerciseName) && startedAtEpochMs > 0 &&
            durationMs in 0..MAX_DURATION_MS && roundsCompleted in 0..MAX_ROUNDS &&
            (kind == SessionKind.MEDITATION) == (family == null) &&
            (silenceMs == null || (kind == SessionKind.BREATHING && silenceMs in 0..durationMs))
        if (!plausible) return null
        return SessionLogEntry(
            exerciseId = exerciseId,
            exerciseName = exerciseName.trim(),
            family = family,
            startedAtEpochMs = startedAtEpochMs,
            durationMs = durationMs,
            roundsCompleted = roundsCompleted,
            kind = kind,
            feeling = Feeling.fromName(feeling),
            silenceMs = silenceMs,
        )
    }

    /**
     * Nur plausible Felder: Enum-Namen (auch der Atemfigur), die es gibt, Minuten in den Grenzen der App, Anpassungen nur
     * eingebauter Übungen in den Stepper-Grenzen. Alles andere wird `null` (bleibt auf dem Gerät).
     */
    private fun SettingsBackup.plausible(builtInIds: Set<String>): SettingsBackup = copy(
        soundMode = soundMode?.takeIf { n -> SoundMode.entries.any { it.name == n } },
        transition = transition?.takeIf { n -> TransitionEmphasis.entries.any { it.name == n } },
        volume = volume?.takeIf { n -> ToneVolume.entries.any { it.name == n } },
        meditationMode = meditationMode?.takeIf { n -> MeditationMode.entries.any { it.name == n } },
        meditationMinutes = meditationMinutes?.takeIf { it in MEDITATION_MIN_MINUTES..MEDITATION_MAX_MINUTES },
        meditationBreathBefore = meditationBreathBefore?.takeIf { it in 0..BREATH_BEFORE_MAX_MINUTES },
        gongIntervalMinutes = gongIntervalMinutes?.takeIf { it in GONG_INTERVAL_MIN_MINUTES..GONG_INTERVAL_MAX_MINUTES },
        breathForm = breathForm?.takeIf { it in BreathFormNames.all },
        adjustments = adjustments.entries.filter { (id, o) -> id in builtInIds && o.isPlausible() }.take(MAX_MARKED)
            .associate { (id, o) -> id to if (id == BOX_ID) o.boxInMinutes() else o },
    )

    /** Anpassung der Box-Atmung mit Dauer in Minuten; Runden aus Dateien vor 3.0 umgerechnet. */
    private fun PatternBackupOverrides.boxInMinutes(): PatternBackupOverrides = if (durationUnit == PatternBackupOverrides.UNIT_MINUTES || duration == null) {
        this
    } else {
        copy(duration = boxRoundsToMinutes(duration, inhale, hold, exhale), durationUnit = PatternBackupOverrides.UNIT_MINUTES)
    }

    /**
     * Schlüssel für Dubletten eigener Muster: gleicher Zeitpunkt und gleiche Werte. Mit freier Folge
     * ([phases], Normalform von [FreePattern.toCompact]) zählen nur Zeitpunkt und Folge – die vier
     * Felder sind dann bloß deren Zusammenfassung. Gespeicherte Tagesmuster erkennt der Import an
     * Herkunft und Zahlen ([SavedPatternsRepository.import]).
     */
    fun identity(
        createdAtEpochMs: Long,
        inhale: Double,
        holdFull: Double?,
        exhale: Double,
        holdEmpty: Double?,
        activating: Boolean,
        phases: String? = null,
    ): String = if (phases != null) {
        "$createdAtEpochMs|$phases"
    } else {
        "$createdAtEpochMs|$inhale|$holdFull|$exhale|$holdEmpty|$activating"
    }

    /** Schlüssel einer gespeicherten Zeile; eine unlesbare Folge zählt nicht (dann die vier Felder). */
    fun identity(row: SavedPatternEntity): String = with(row) {
        identity(createdAtEpochMs, inhale, holdFull, exhale, holdEmpty, activating, freePattern()?.toCompact())
    }

    /**
     * Macht aus einer Namenseingabe einen Namen, den auch der Import annimmt: Steuer-, Format- und
     * Zeilentrennzeichen werden zu Leerzeichen, Leerraum wird zusammengefasst, höchstens
     * [MAX_NAME] Zeichen. Ein leeres Ergebnis heißt „kein Name“ (der Aufrufer setzt einen Vorschlag).
     */
    fun cleanName(raw: String): String = raw
        .map { if (it.isHiddenOrBreaking()) ' ' else it }
        .joinToString("")
        .split(WHITESPACE)
        .filter { it.isNotEmpty() }
        .joinToString(" ")
        .take(MAX_NAME)
        .trimEnd()

    private val WHITESPACE = Regex("\\s+")

    /**
     * Nur was die App selbst erzeugen könnte: Werte in den Leitplanken des Generators (sonst
     * stimmt die Beschreibung nicht und das Muster startet ohne Sicherheitsabfrage), Anpassungen
     * in den technischen Grenzen ([AdjustLimits]), Name ohne Steuer-, Format- oder
     * Zeilentrennzeichen. Eine unbekannte Herkunft verwirft nichts, sie gilt als eigenes Muster.
     *
     * Mit freier Folge gelten statt der Leitplanken die Regeln der Folge ([FreePattern.parse]:
     * 2–12 Phasen, je [FreePattern.SECONDS_RANGE], mindestens ein Ein und ein Aus); die vier Felder prüft die App dann
     * nicht, sie rechnet sie neu ([normalized]). Eine Folge ohne Herkunft oder bei einem
     * Tagesmuster schreibt die App nie – der Eintrag wird verworfen.
     */
    private fun PatternBackupEntry.isPlausible(): Boolean = isCleanName(name) &&
        createdAtEpochMs > 0 &&
        valuesPlausible() &&
        (minutes == null || minutes in AdjustLimits.MINUTES) &&
        (overrides?.isPlausible() ?: true)

    private fun PatternBackupEntry.valuesPlausible(): Boolean = if (phases == null) {
        PatternSpec(inhale, holdFull, exhale, holdEmpty, activating).withinGuardrails()
    } else {
        origin != null && origin != SavedPatternEntity.ORIGIN_DAILY && FreePattern.parse(phases) != null
    }

    /**
     * Ein plausibler Eintrag mit Folge in Normalform: Folge wie [FreePattern.toCompact], die vier
     * Felder als ihre Zusammenfassung ([columnSpec]). Einträge ohne Folge bleiben, wie sie sind.
     */
    private fun PatternBackupEntry.normalized(): PatternBackupEntry {
        val free = FreePattern.parse(phases) ?: return this
        val spec = free.columnSpec()
        return copy(
            inhale = spec.inhale,
            holdFull = spec.holdFull,
            exhale = spec.exhale,
            holdEmpty = spec.holdEmpty,
            activating = spec.activating,
            phases = free.toCompact(),
        )
    }

    private fun PatternBackupOverrides.isPlausible(): Boolean = (duration == null || duration in AdjustLimits.MINUTES) &&
        (inhale == null || inhale in AdjustLimits.INHALE_S) &&
        (hold == null || hold in AdjustLimits.HOLD_S) &&
        (exhale == null || exhale in AdjustLimits.EXHALE_S) &&
        (silence == null || silence in AdjustLimits.SILENCE_MINUTES)

    private fun isCleanName(name: String): Boolean {
        val trimmed = name.trim()
        return trimmed.isNotEmpty() && trimmed.length <= MAX_NAME && trimmed.none { it.isHiddenOrBreaking() }
    }

    private fun Char.isHiddenOrBreaking(): Boolean = when (Character.getType(this).toByte()) {
        Character.CONTROL, Character.FORMAT, Character.LINE_SEPARATOR, Character.PARAGRAPH_SEPARATOR,
        Character.PRIVATE_USE, Character.SURROGATE, Character.UNASSIGNED,
        -> true

        else -> false
    }
}
