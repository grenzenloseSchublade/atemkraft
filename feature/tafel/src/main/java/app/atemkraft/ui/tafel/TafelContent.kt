package app.atemkraft.ui.tafel

import androidx.compose.runtime.Immutable
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.Atlas
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.Glossary
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.SeeAlso
import app.atemkraft.data.Situations
import app.atemkraft.data.TafelLinks
import app.atemkraft.data.TechniqueContent
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.Mechanics
import app.atemkraft.domain.MechanicsHolds
import app.atemkraft.domain.MechanicsPart
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.Reference
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.SituationRecommendation
import app.atemkraft.domain.YogaLore
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.domain.mechanics
import app.atemkraft.domain.shortLabel
import app.atemkraft.domain.withoutMarks
import app.atemkraft.playback.engine.AdjustField
import app.atemkraft.playback.engine.ExerciseAdjustment

/**
 * Was die Tafel zeigt (Kicker über dem Namen, `.rn-label`): eine Übung, ein eigenes (gespeichertes) Muster, das Muster
 * des Tages (RN-31 #tages, nur vorbereitet, E-7) oder eine Gewohnheit.
 */
enum class TafelKind { EXERCISE, PATTERN, DAILY, HABIT }

/** Die Zeile unter dem Namen (`.tv-meta`, RN-3, RN-15, RN-17, RN-47, RN-49). */
sealed interface TafelMeta {
    /** Yoga-Technik: Sanskrit in IAST (mit Sternchen, kursiv gesetzt) und das Wort aus der Klammer („Wechselatmung“). */
    data class Sanskrit(val sanskrit: String, val word: String?) : TafelMeta

    /** „etwa 6 Atemzüge pro Minute · ohne Halten“ (ein Atemzug je Runde, RN-15). */
    data class PerMinute(val breaths: Double, val holds: MechanicsHolds) : TafelMeta

    /** „4-4-4-4 · mit Halten“: die Sekunden einer Runde (RN-49). */
    data class Pattern(val millis: List<Long>, val holds: MechanicsHolds) : TafelMeta

    /** „3 Runden · Halten offen“ (mehrteilige Runden, RN-17). */
    data class Rounds(val rounds: Int, val holds: MechanicsHolds) : TafelMeta

    /** „zum Lesen · ohne Takt“ (Gewohnheit, RN-47). */
    data object Habit : TafelMeta

    /**
     * Eigenes Muster (RN-31): „von dir gestaltet“ bzw. „aus dem Muster des Tages“ ([fromDaily]), mit angepasster Dauer
     * „angepasst auf 15 min“ ([adjustedMinutes], sonst null).
     */
    data class Own(val fromDaily: Boolean, val adjustedMinutes: Int?) : TafelMeta

    /** „heute erzeugt“ (Muster des Tages, RN-31 #tages). */
    data object Daily : TafelMeta
}

/**
 * Was die Tafel über ein gespeichertes Muster wissen muss, das nicht in der Übung steht (`SavedPattern`): [fromDaily]
 * gespeichert aus dem Muster des Tages, [canRestore] es gibt eine abweichende vorherige Fassung.
 */
@Immutable
data class TafelPattern(val fromDaily: Boolean, val canRestore: Boolean)

/**
 * Kopf der Tafel: [kind] und [family] für den Kicker („Tafel · Ausgleichen“), [name] groß (bei einer Yoga-Technik
 * ohne Klammer, die steht in [meta]), [intense] die Warnmarke „intensiv“, [adjusted] „angepasst“ hinter der Meta
 * (RN-15 #angepasst), darunter die Kurzbeschreibung [description] – bei Mustern keine (RN-31): Ihr Text wiederholt
 * nur den Takt der Mechanik, die Herkunft steht in der Meta, ein Schwindel-Satz in den Hinweisen.
 */
@Immutable
data class TafelHead(
    val kind: TafelKind,
    val family: BreathingFamily,
    val name: String,
    val meta: TafelMeta?,
    val intense: Boolean,
    val adjusted: Boolean,
    val description: String?,
)

/**
 * Ein Begriff der Tafel: [term] aus dem Glossar (das Blatt nennt ihn ganz) und [label], das Wort der Zeile – die
 * Schreibweise, die im Text steht („*laṅghana*“, nicht das erste Wort von „*bṛṃhaṇa* · *laṅghana* · *samāna*“); bei
 * einer Abkürzung mit Erklärung („HRV – Herzratenvariabilität“) die Abkürzung.
 */
@Immutable
data class TafelTerm(val term: GlossaryTerm, val label: String)

/** Eine angepasste Phase für „angepasst: aus 7 s“ an der Mechanik (RN-15 #angepasst). */
@Immutable
data class AdjustedPhase(val type: PhaseType, val seconds: Int)

/** Ein Abschnitt der Tafel, in fester Reihenfolge ([tafelView]); [key] ist stabil (Listen-Schlüssel, Tests). */
sealed interface TafelSection {
    val key: String

    /** Intensive Übung: alle Hinweise zuerst, einmal (RN-17, SA-04) – keine zweite Liste, kein ⚠-Sprung. */
    data class Intense(val cautions: List<String>) : TafelSection {
        override val key: String get() = "intense"
    }

    /** Gewohnheit: ein Satz oben, warum es kein „Beginnen“ gibt (RN-47). */
    data object HabitInfo : TafelSection {
        override val key: String get() = "habit-info"
    }

    /** Mechanik im echten Takt (RN-3), aus der angepassten Übung; [changed] die angepassten Phasen. */
    data class Mechanic(val mechanics: Mechanics, val changed: List<AdjustedPhase>) : TafelSection {
        override val key: String get() = "mechanics"
    }

    /**
     * Anleitung in Worten („So geht’s“ bei Gewohnheiten); [adjustedNote] nach einer Anpassung der Phasen (SA-03); [demo]: darunter
     * „Erst zeigen“, die Einführung der Übung (Eigentümer 2026-12-09).
     */
    data class Instruction(val text: String, val habit: Boolean, val adjustedNote: Boolean, val demo: Boolean = false) : TafelSection {
        override val key: String get() = "instruction"
    }

    /** Hinweise & Sicherheit einer nicht-intensiven Übung als Liste. */
    data class Safety(val cautions: List<String>) : TafelSection {
        override val key: String get() = "safety"
    }

    /**
     * Studienlage: Etikett ([level], fehlt bei Mustern), Teaser, Kurzquellen; [detail] hinter „Mehr dazu“. Bei Mustern
     * steht [noStudies] „Zu genau diesem Muster gibt es keine Studien.“ vorn (RN-31, TEXT-07); der Teaser eines
     * intensiven Musters fehlt ([teaser] null), sein Schwindel-Satz steht schon in den Hinweisen oben.
     */
    data class Studies(
        val level: EvidenceLevel?,
        val teaser: String?,
        val detail: String?,
        val sources: List<String>,
        val noStudies: Boolean = false,
    ) : TafelSection {
        override val key: String get() = "studies"
    }

    /** Lehre (◇, nie Studienfarbe): Teaser, [YogaLore.detail] hinter „Mehr dazu“, Quelle; [patternId] die Karte der Yoga-Lehre. */
    data class Lore(val lore: YogaLore, val patternId: String?) : TafelSection {
        override val key: String get() = "lore"
    }

    /**
     * „Am Körper: <Zone>“ (RN-3, RN-15, RN-49): die Zone des Atlas, in der die Übung ansetzt ([Atlas.regionOf]); führt in
     * den Körper mit dieser Zone. Nur bei eingebauten Übungen mit Zone.
     */
    data class Body(val region: BodyRegion) : TafelSection {
        override val key: String get() = "body"
    }

    /** Begriffe aus dem Glossar, die in den Texten der Tafel vorkommen, je Begriff einmal ([TafelTerm]). */
    data class Terms(val terms: List<TafelTerm>) : TafelSection {
        override val key: String get() = "terms"
    }

    /** Alle Quellen der Übung (Kurzform, Zitat, Kennung). */
    data class Sources(val references: List<Reference>) : TafelSection {
        override val key: String get() = "sources"
    }

    /** „Siehe auch“: eine verwandte Übung, ein Anlass, die Atemform (nur Kennungen, [TafelLinks]). */
    data class Links(val related: Exercise?, val situation: SituationRecommendation?, val shape: BreathShape?) : TafelSection {
        override val key: String get() = "see-also"
    }

    /**
     * „Zuletzt geübt“: nur die neueste Sitzung dieser Übung mit ihrem Befinden-Wort, nie eine Summe (SEC-LEGAL-04);
     * [entryId] ist ihr Logbuch-Eintrag (ein Tipp öffnet ihn im Logbuch, RN-30).
     */
    data class Last(val startedAtEpochMs: Long, val feeling: Feeling?, val entryId: Long = 0) : TafelSection {
        override val key: String get() = "last"
    }

    /** Fassungen eines gespeicherten Musters (RN-31): „Duplizieren“, mit [canRestore] „Vorherige Fassung wiederherstellen“. */
    data class Versions(val canRestore: Boolean) : TafelSection {
        override val key: String get() = "versions"
    }

    /** Muster des Tages statt ✎: „Als eigenes Muster anpassen ›“ (RN-31 #tages, nur vorbereitet, E-7). */
    data object AdaptDaily : TafelSection {
        override val key: String get() = "adapt-daily"
    }

    /** Schluss einer Gewohnheit: „Ende der Tafel. Ohne Takt gibt es hier kein „Beginnen“.“ (RN-47). */
    data object HabitEnd : TafelSection {
        override val key: String get() = "habit-end"
    }
}

/**
 * Was „Beginnen · …“ und „Anpassen · …“ zeigen und was startet, aus derselben Anpassung wie Mechanik und Plan:
 * Runden ([roundBased], [rounds]) oder die geschätzte Dauer ([seconds], [openEnded] bei offenem Halten),
 * [silenceMinutes] die Stille danach (0 = ohne, null = nach dieser Übung nie, Atmen im Gehen), [adjusted] ob etwas
 * angepasst ist ([phasesAdjusted]: die Phasen), und die [overrides], mit denen die Schale beginnt
 * (`RaumViewModel.startExercise`).
 */
@Immutable
data class TafelStart(
    val roundBased: Boolean,
    val rounds: Int,
    val seconds: Int,
    val openEnded: Boolean,
    val silenceMinutes: Int?,
    val adjusted: Boolean,
    val overrides: IntervalOverrides?,
    val phasesAdjusted: Boolean = false,
)

/**
 * Die Tafel einer Übung als reines Modell: Kopf, Abschnitte in fester Reihenfolge, Startleiste (null bei
 * Gewohnheiten) und der Takt der kleinen Atemfigur ([rhythm], nur bei ehrlicher Zeitachse).
 */
@Immutable
data class TafelView(
    val head: TafelHead,
    val sections: List<TafelSection>,
    val start: TafelStart?,
    val rhythm: BreathRhythm?,
)

/**
 * Baut die Tafel von [exercise] (RN-3, RN-15, RN-17, RN-31, RN-47, RN-49) aus [adjustment] (gespeicherte Anpassung,
 * null bei Gewohnheiten), der neuesten Sitzung [last] dieser Übung und bei einem gespeicherten Muster [pattern]. Texte
 * nur aus :core:content bzw. dem Mustertext, nichts Neues:
 *
 * - **Übung / Muster:** bei intensiven zuerst alle Hinweise ([TafelSection.Intense]), dann Mechanik, Anleitung,
 *   Hinweise & Sicherheit (nur nicht-intensive), Studienlage, Lehre, „Am Körper“ (mit Zone im Atlas), Begriffe, Quellen,
 *   Siehe auch, Zuletzt geübt.
 * - **Gewohnheit:** Satz oben, „So geht’s“, Hinweise, Studienlage, Lehre, Begriffe, Quellen, Siehe auch, Schluss –
 *   ohne Mechanik und ohne Startleiste.
 * - **Gespeichertes Muster (RN-31):** Kicker „Tafel · Eigenes Muster“, Meta „von dir gestaltet · angepasst auf 15 min“,
 *   ohne Kurzbeschreibung, Studienlage ohne Marke mit „Zu genau diesem Muster gibt es keine Studien.“ vor dem
 *   Mustertext (TEXT-07), Lehre aus dem Muster, am Ende die Fassungen
 *   ([TafelSection.Versions]). Das Muster des Tages (nur vorbereitet, E-7) hat statt der Fassungen
 *   „Als eigenes Muster anpassen ›“ und kein „Zuletzt geübt“ (sein Inhalt wechselt täglich).
 */
fun tafelView(exercise: Exercise, adjustment: ExerciseAdjustment?, last: SessionLogEntry?, pattern: TafelPattern? = null): TafelView {
    val habit = !exercise.guided
    val adjusted = if (habit || adjustment == null) exercise else adjustment.adjusted(exercise)
    val mechanics = if (habit) null else adjusted.mechanics()
    val generated = exercise.generated
    val daily = exercise.id == ExerciseIds.DAILY
    val saved = ExerciseIds.savedIdOf(exercise.id) != null
    val technique = if (generated) null else TechniqueContent.techniqueFor(exercise.id)
    val studies = TechniqueContent.studiesFor(exercise.id)
    val lore = TechniqueContent.loreFor(exercise.id) ?: exercise.lore
    val changed = adjustment?.let(::changedPhases).orEmpty()
    val bracket = BRACKET.find(exercise.name)

    val head = TafelHead(
        kind = when {
            habit -> TafelKind.HABIT
            daily -> TafelKind.DAILY
            generated -> TafelKind.PATTERN
            else -> TafelKind.EXERCISE
        },
        family = exercise.family,
        name = tafelName(exercise),
        meta = when {
            habit -> TafelMeta.Habit
            daily -> TafelMeta.Daily
            saved -> TafelMeta.Own(pattern?.fromDaily == true, adjustment?.adjustedMinutes())
            technique != null -> sanskritMeta(technique.sanskrit, bracket?.groupValues?.get(1))
            mechanics != null -> mechanicsMeta(mechanics)
            else -> null
        },
        intense = adjusted.caution,
        adjusted = adjustment?.modified == true,
        description = exercise.shortDescription.takeIf { !generated },
    )

    // Kennzeichen und Hinweise aus der angepassten Fassung wie die Sicherheitsfrage vor dem Start (SI-02): Box mit 20 s Halten
    // ist hier intensiv und zeigt die Hinweise eines intensiven Musters.
    val cautions = adjusted.cautions
    val teaser = studies?.teaser ?: exercise.effect
    val detail = studies?.detail ?: exercise.effectDetail
    val references = studies?.references ?: exercise.references
    val texts = listOfNotNull(exercise.shortDescription, exercise.instructionHint, teaser, detail, lore?.teaser, lore?.detail) + cautions
    val terms = texts.flatMap { text -> Glossary.findIn(text).map { TafelTerm(it.term, termLabel(it.term, text.substring(it.start, it.end))) } }
        .distinctBy { it.term }
    val links = TafelLinks.seeAlsoFor(exercise).resolve()

    val sections = buildList {
        if (habit) add(TafelSection.HabitInfo)
        if (!habit && adjusted.caution && cautions.isNotEmpty()) add(TafelSection.Intense(cautions))
        if (mechanics != null) add(TafelSection.Mechanic(mechanics, changed))
        exercise.instructionHint?.let { add(TafelSection.Instruction(it, habit = habit, adjustedNote = adjustment?.intervalsModified == true, demo = exercise.guided && exercise.demo != null)) }
        if ((habit || !adjusted.caution) && cautions.isNotEmpty()) add(TafelSection.Safety(cautions))
        // Muster tragen kein Etikett (TEXT-07); dass es zu genau diesem Muster keine Studien gibt, steht vorn (RN-31).
        val level = if (generated) null else studies?.evidence ?: exercise.evidence
        val shownTeaser = teaser.takeIf { !(generated && exercise.caution) }
        add(TafelSection.Studies(level, shownTeaser, detail, references.map { it.shortLabel() }.distinct(), noStudies = generated))
        lore?.let { add(TafelSection.Lore(it, it.patternId.takeIf { id -> Atemlehre.pattern(id) != null })) }
        if (!generated) Atlas.regionOf(exercise.id)?.let { add(TafelSection.Body(it)) }
        if (terms.isNotEmpty()) add(TafelSection.Terms(terms))
        if (references.isNotEmpty()) add(TafelSection.Sources(references))
        if (links != null) add(links)
        if (!habit && last != null && !daily) add(TafelSection.Last(last.startedAtEpochMs, last.feeling, last.id))
        if (saved) add(TafelSection.Versions(pattern?.canRestore == true))
        if (daily) add(TafelSection.AdaptDaily)
        if (habit) add(TafelSection.HabitEnd)
    }

    val start = if (habit || adjustment == null) {
        null
    } else {
        TafelStart(
            roundBased = adjustment.defaults.roundBased,
            rounds = adjustment.duration,
            seconds = adjusted.estimatedTotalSeconds(),
            openEnded = adjusted.hasOpenPhases,
            silenceMinutes = adjustment.silenceDefault?.let { adjustment.silenceMinutes },
            adjusted = adjustment.modified,
            overrides = adjustment.overrides,
            phasesAdjusted = adjustment.intervalsModified,
        )
    }
    return TafelView(head, sections, start, rhythm = mechanics?.rhythm ?: if (habit) null else adjusted.breathRhythm())
}

/**
 * Der Name auf der Tafel: bei einer Yoga-Technik ohne Klammer („Nadi Shodhana“; das Wort aus der Klammer steht in der
 * Meta, RN-3), sonst ganz („Resonanz-Atmung“, eigene Muster wörtlich).
 */
fun tafelName(exercise: Exercise): String {
    val bracket = BRACKET.find(exercise.name)
    val technique = !exercise.generated && TechniqueContent.techniqueFor(exercise.id) != null
    return if (technique && bracket != null) exercise.name.substring(0, bracket.range.first).trim() else exercise.name
}

/** Die neueste Sitzung der Übung [exerciseId] aus dem Logbuch (nie eine Summe, SEC-LEGAL-04). */
fun latestOf(entries: List<SessionLogEntry>, exerciseId: String): SessionLogEntry? = entries.filter { it.exerciseId == exerciseId }.maxByOrNull { it.startedAtEpochMs }

/** Das Wort der Begriff-Zeile ([TafelTerm.label]): die Abkürzung vor „ – “, sonst die Schreibweise [found] im Text. */
private fun termLabel(term: GlossaryTerm, found: String): String = if (ABBREVIATION in term.name) term.name.substringBefore(ABBREVIATION) else found

/** Trenner zwischen Abkürzung und Erklärung im Namen eines Begriffs („HRV – Herzratenvariabilität“). */
private const val ABBREVIATION = " – "

/** „Siehe auch“ aufgelöst: Übung und Anlass aus ihren Kennungen; ohne jeden Verweis null. */
private fun SeeAlso.resolve(): TafelSection.Links? {
    val related = relatedId?.let { id -> BuiltInExercises.all.firstOrNull { it.id == id } }
    val anlass = situation?.let { s -> Situations.all.firstOrNull { it.situation == s } }
    if (related == null && anlass == null && shape == null) return null
    return TafelSection.Links(related, anlass, shape)
}

/** Die angepasste Dauer in Minuten („angepasst auf 15 min“, RN-31); null ohne Anpassung der Dauer oder bei Runden. */
private fun ExerciseAdjustment.adjustedMinutes(): Int? = duration.takeIf { !defaults.roundBased && isModified(AdjustField.DURATION) }

/** Phasen, deren Sekunden von der Vorgabe abweichen (Einatmen, Halten, Ausatmen). */
private fun changedPhases(adjustment: ExerciseAdjustment): List<AdjustedPhase> = buildList {
    val d = adjustment.defaults
    listOf(
        Triple(PhaseType.INHALE, adjustment.inhale, d.inhale),
        Triple(PhaseType.HOLD_FULL, adjustment.hold, d.hold),
        Triple(PhaseType.EXHALE, adjustment.exhale, d.exhale),
    ).forEach { (type, value, default) -> if (value != null && value != default) add(AdjustedPhase(type, value)) }
}

/**
 * Sanskrit der Technik (bei mehreren Namen wie „*śītalī*, *sītkārī*“ der erste) und das Wort aus der Klammer; ist
 * die Klammer nur das Sanskrit ohne Zeichen („Feueratmung (Kapalabhati)“), steht sie nicht doppelt da.
 */
private fun sanskritMeta(sanskrit: String, word: String?): TafelMeta.Sanskrit {
    val first = sanskrit.split(", ").first()
    val same = word != null && fold(word) == fold(first.withoutMarks())
    return TafelMeta.Sanskrit(first, word.takeIf { !same })
}

/** Buchstaben ohne Zeichen und Leerzeichen, klein: „kapālabhāti“ und „Kapalabhati“ sind gleich. */
private fun fold(text: String): String = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
    .replace(Regex("""\p{M}"""), "")
    .replace(" ", "")
    .lowercase()

/** Meta aus der Mechanik (Übungen ohne Yoga-Technik und Muster). */
private fun mechanicsMeta(m: Mechanics): TafelMeta? {
    val single = m.parts.firstOrNull() as? MechanicsPart.Timed
    val rounds = m.rounds
    val perMinute = m.breathsPerMinute
    return when {
        rounds != null && !m.drawable -> TafelMeta.Rounds(rounds, m.holds)
        m.perBreath && perMinute != null -> TafelMeta.PerMinute(perMinute, m.holds)
        m.drawable && single != null && single.steps.size <= MAX_PATTERN_STEPS -> TafelMeta.Pattern(single.steps.map { it.millis }, m.holds)
        rounds != null -> TafelMeta.Rounds(rounds, m.holds)
        else -> null
    }
}

/** Mehr Zahlen liest niemand als Takt („4-4-4-4“ ja, sieben Stufen nein). */
private const val MAX_PATTERN_STEPS = 4

/** Die Klammer am Ende eines Namens: „Nadi Shodhana (Wechselatmung)“. */
private val BRACKET = Regex("""\s*\(([^()]+)\)\s*$""")
