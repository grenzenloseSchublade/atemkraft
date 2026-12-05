package app.atemkraft.ui.wissen

import androidx.compose.runtime.Immutable
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.HistoryPoint
import app.atemkraft.data.Pranayama
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.LorePattern
import app.atemkraft.domain.PranayamaTechnique
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.withoutMarks
import java.text.Normalizer

// Seitenmodell der Yoga-Lehre v3 (RN-38), rein: Kapitel (die Abschnitte) und ihr Sprung, Techniken zum Üben und zum Verstehen, Zeilen der
// Muster, Wege des Zeitstrahls. Inhalte nur aus :core:content (Atemlehre, Pranayama, YogaLehre, LearnContent); nichts gespeichert.

/** Abschnitte mit der Raute der Lehre (RN-38 `.yl-l`); Grundlagen und Quellen mischen bzw. belegen, der Zeitstrahl trägt beides. */
val LORE_ANCHORS: Set<String> = setOf(YogaLehre.PHASES, YogaLehre.VAYUS, YogaLehre.RULES, YogaLehre.TECHNIQUES, YogaLehre.PATTERNS, YogaLehre.INFLUENCES)

/**
 * Wohin die Seite beim Öffnen einmal springt (`LehreRoute.focus`): ein Abschnitt ([anchor], [YogaLehre.anchors]) oder eine
 * Muster-Karte ([patternId], dann im Abschnitt „Die Muster“ aufgeklappt). Unbekannt oder leer: von oben (CODE-05).
 */
@Immutable
data class LehreFocus(val anchor: String? = null, val patternId: String? = null)

/** [LehreFocus] aus der Kennung der Route. */
fun lehreFocusOf(focus: String?): LehreFocus = when {
    focus == null -> LehreFocus()
    focus in YogaLehre.anchors -> LehreFocus(anchor = focus)
    Atemlehre.pattern(focus) != null -> LehreFocus(anchor = YogaLehre.PATTERNS, patternId = focus)
    else -> LehreFocus()
}

/**
 * Das Kapitel, das ein Sprung öffnet (Eigentümer 2026-12-03: die Lehre in Kapitel geteilt): sein Abschnitt, bei einer
 * Muster-Karte „Die Muster“; unbekannt oder leer: null (dann der Inhalt, CODE-05).
 */
fun lehreChapterOf(focus: String?): String? = lehreFocusOf(focus).anchor

/** Ein bekanntes Kapitel ([YogaLehre.anchors]); unbekannt oder leer: das erste (CODE-05). */
fun lehreChapter(name: String?): String = name?.takeIf { it in YogaLehre.anchors } ?: YogaLehre.anchors.first()

/** Das Kapitel nach [chapter] in der Reihenfolge des Inhalts; nach dem letzten keins. */
fun nextChapter(chapter: String): String? = YogaLehre.anchors.getOrNull(YogaLehre.anchors.indexOf(chapter) + 1)

/**
 * Eine Technik als Zeile (RN-38 `.yl-tz`): [title] der Name ohne Klammer („Nadi Shodhana“), [meta] Sanskrit (kursiv,
 * Sternchen) und das Wort aus der Klammer („*nāḍī śodhana* · Wechselatmung“; doppelt die Umschrift nicht), [practice] die
 * Übungen hinter „Üben ›“ (Viloma: I und II), [intense] bei intensiven Übungen (Feueratmung).
 */
@Immutable
data class LehreTechnique(
    val technique: PranayamaTechnique,
    val title: String,
    val meta: String,
    val practice: List<ZoneExercise>,
    val intense: Boolean,
)

/** Techniken zum Üben (mit Übung in der App, RN-38 „Sieben zum Üben“) in der Reihenfolge der Inhalte. */
fun practiceTechniques(): List<LehreTechnique> = Pranayama.techniques.filter { it.exerciseId != null }.map(::lehreTechnique)

/** Techniken nur zum Verstehen (ohne Übung: Surya/Chandra Bhedana, Bhastrika, Bandhas, RN-38 „Zum Verstehen, ohne Übung“). */
fun understandingTechniques(): List<LehreTechnique> = Pranayama.techniques.filter { it.exerciseId == null }.map(::lehreTechnique)

private fun lehreTechnique(technique: PranayamaTechnique): LehreTechnique {
    val practice = (listOfNotNull(technique.exerciseId) + technique.moreExerciseIds).mapNotNull(::zoneExercise)
    val word = bracketWord(technique.name)?.takeUnless { folded(it) == folded(technique.sanskrit) }
    return LehreTechnique(
        technique = technique,
        title = shortExerciseName(technique.name),
        meta = listOfNotNull(technique.sanskrit, word).joinToString(DOT_SEPARATOR),
        practice = practice,
        intense = practice.any { it.intense },
    )
}

/**
 * Wort eines „Üben ›“-Knopfs, wenn eine Technik mehrere Übungen hat: der Teil des Übungsnamens hinter dem Namen der Technik
 * („Viloma I“ → „I“); steht der Name der Technik in der Klammer („Einatmen in Stufen (Viloma I)“, deutsche Namen vorn),
 * zählt die Klammer. Bei einer Übung null (dann „Üben“).
 */
fun practiceWord(technique: LehreTechnique, exercise: ZoneExercise): String? {
    if (technique.practice.size < 2) return null
    val named = listOfNotNull(exercise.label, bracketWord(exercise.name)).firstOrNull { it.startsWith(technique.title) }
    return named?.removePrefix(technique.title)?.trim()?.ifEmpty { null } ?: exercise.label
}

/** Ohne Zeichen, Sternchen und Groß-/Kleinschreibung („*kapālabhāti*“ = „Kapalabhati“). */
private fun folded(text: String): String = Normalizer.normalize(text.withoutMarks(), Normalizer.Form.NFD)
    .replace(COMBINING, "")
    .lowercase()

private val COMBINING = Regex("""\p{Mn}+""")

/** Meta einer Muster-Zeile (RN-38 `.yl-zeile`): Name der Lehre und Takt ohne „z. B.“ („*laṅghana* · Ein 4 · Aus 6“). */
fun patternMeta(pattern: LorePattern): String = pattern.linkName + DOT_SEPARATOR + pattern.counts.removePrefix(EXAMPLE).trim()

private const val EXAMPLE = "z. B."

/**
 * Ein Verweis unter „Üben mit“ einer Muster-Karte oder an einem Einfluss: eine Übung (Tafel) oder das Muster des Tages
 * (Blatt, RN-26).
 */
@Immutable
sealed interface PracticeLink {
    data class Exercise(val exercise: ZoneExercise) : PracticeLink

    data object Daily : PracticeLink
}

/** Die Verweise zu [ids] (unbekannte fallen weg). */
fun practiceLinks(ids: List<String>): List<PracticeLink> = ids.mapNotNull { id ->
    if (id == ExerciseIds.DAILY) PracticeLink.Daily else zoneExercise(id)?.let(PracticeLink::Exercise)
}

/** Grundregeln in der Reihenfolge der Inhalte ([Atemlehre.rules]) und das Muster, dessen Rhythmuskurve neben ihr steht. */
val RULE_PATTERNS: List<String> = listOf(LoreIds.BRMHANA, LoreIds.LANGHANA, LoreIds.HALTEN_VOLL, LoreIds.FEUER)

/** Rhythmuskurve neben [Atemlehre.samanaNote]. */
const val SAMANA_PATTERN: String = LoreIds.SAMANA

/** Ein Grundlagen-Thema ist Lehre, wenn es eine Textstelle hat (RN-38: „Langsam und schnell“ und „Sicherheit“ ohne Raute). */
fun isLoreTopic(source: String?): Boolean = source != null

/**
 * Wohin ein Punkt des Zeitstrahls führt (RN-38 `.yl-zeit`): zu einem Abschnitt der Lehre ([Section], „*vāyus* ›“,
 * „Phasen ›“), zu einer Übung ([Practice], „Üben ›“) oder zu einer Gewohnheit zum Lesen ([Read], „Lesen ›“).
 */
@Immutable
sealed interface HistoryLink {
    data class Section(val anchor: String) : HistoryLink

    data class Practice(val exercise: ZoneExercise) : HistoryLink

    data class Read(val exercise: ZoneExercise) : HistoryLink
}

/** Der Weg eines Punkts: seine Übung (Gewohnheit ohne Sitzung zum Lesen), sonst sein Abschnitt; ohne beides null. */
fun historyLink(point: HistoryPoint): HistoryLink? {
    val exercise = point.exerciseId?.let { id -> BuiltInExercises.all.firstOrNull { it.id == id } }
    val link = exercise?.let { zoneExercise(it.id) }
    return when {
        exercise != null && link != null -> if (exercise.guided) HistoryLink.Practice(link) else HistoryLink.Read(link)
        point.loreAnchor != null -> HistoryLink.Section(point.loreAnchor!!)
        else -> null
    }
}

/** Studienlage eines Punkts der Forschung: die seiner Übung (eine Quelle, TEXT-07). */
fun historyEvidence(point: HistoryPoint): EvidenceLevel? = point.takeIf { it.research }?.exerciseId
    ?.let { id -> BuiltInExercises.all.firstOrNull { it.id == id }?.evidence }

/** Vorgabe der *vāyus*: *prāṇa*, die aufnehmende Kraft (RN-38). */
val DEFAULT_VAYU: Vayu = Vayu.PRANA

/** [Vayu] aus seinem Namen; unbekannt oder leer: [DEFAULT_VAYU] (CODE-05). */
fun vayuOf(name: String?): Vayu = Vayu.entries.firstOrNull { it.name == name } ?: DEFAULT_VAYU
