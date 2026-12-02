package app.atemkraft.ui.meins

import androidx.compose.runtime.Immutable
import app.atemkraft.data.LogPeriod
import app.atemkraft.data.LogTotals
import app.atemkraft.data.PatternForm
import app.atemkraft.data.PracticeDay
import app.atemkraft.data.PracticeWeek
import app.atemkraft.data.RecentSummary
import app.atemkraft.data.fourWeeks
import app.atemkraft.data.groupLogEntries
import app.atemkraft.data.groupTotals
import app.atemkraft.data.recentDays
import app.atemkraft.data.recentSummary
import app.atemkraft.data.streakDays
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import java.time.LocalDate
import java.time.ZoneId

// Was „Meins“ (RN-6) und das Logbuch (RN-29, RN-30) zeigen, rein und ohne Texte: Abschnitte in fester Reihenfolge,
// Leerzustände, Zeilen des Logbuchs mit Befinden-Wort und Weg zur Übung. Gerechnet wird mit dem Logbuch-Modell aus
// :core:data (dieselben Regeln wie 2.11); die Texte setzt die Seite.

/** Ein Abschnitt von „Meins“ in seiner Reihenfolge (RN-6). */
enum class MeinsSection {
    /** „Letzte sieben Tage“: Punkte, Bilanzsatz, „Vier Wochen“ (leer: ein Satz und „Erste Übung …“). */
    WEEK,

    /** „Logbuch“ mit „Ganzes Logbuch ›“ und den zwei neuesten Einträgen; ohne Sitzung entfällt er (RN-42 lf1). */
    LOG,

    /** „Tut mir gut“: die Markierungen, dann die Stille (leer: ein Satz, RN-42 lf2). */
    MARKED,

    /** „Eigene Muster“ mit „Neues Muster“ (leer: ein Satz, der Knopf bleibt, RN-42 lf2). */
    PATTERNS,

    /** Zeile „Muster des Tages ›“. */
    DAILY,

    /** Band „Als Datei sichern ›“ (Sicherung v3 folgt in Scheibe 6). */
    BACKUP,
}

/** Wohin „Übung öffnen ›“ eines Eintrags führt: zur Tafel der Übung oder zu „Stille einrichten“ (RN-30). */
enum class LogOpen { PLATE, STILLNESS }

/**
 * Eine Zeile im Logbuch und unter „Logbuch“ in „Meins“ (RN-29 `.lb-e`, RN-6). [stillness]: Eintrag einer Stille;
 * [toSilence]: Atmen mit Stille danach in einem Eintrag („Resonanz-Atmung, dann Stille“, Abdeckung 109); [deleted]: ein
 * gespeichertes Muster, das es nicht mehr gibt („Abendwelle · gelöscht“, ohne Weg, RN-42 lf6). [open] null: kein
 * „Übung öffnen ›“ (gelöscht, Muster des Tages – heute ein anderes –, Entwurf). Keine Kurve vorn: RN-29, RN-6 und
 * die Entscheidung 2026-12-01 („Meins = schlichte Punkte“) zeichnen dort keine. [scale] die Befinden-Reihe des Blatts
 * ([Feeling.scaleForEntry]); [period] bestimmt das Zeitformat (RN-29: „21:41“, „So 07:15“, „24. Nov. 21:40“).
 */
@Immutable
data class LogLine(
    val entry: SessionLogEntry,
    val stillness: Boolean,
    val toSilence: Boolean,
    val deleted: Boolean,
    val open: LogOpen?,
    val scale: List<Feeling>,
    val period: LogPeriod,
) {
    val id: Long get() = entry.id
}

/** Eine Gruppe im Logbuch (Heute, Gestern, Letzte 7 Tage, ein Monat) mit ihrer Summe (RN-29 „5 Sitzungen · 38 min“). */
@Immutable
data class LogSection(val period: LogPeriod, val lines: List<LogLine>, val totals: LogTotals)

/** Eine Markierung unter „Tut mir gut“ (RN-6, RN-44): eine Übung oder ein Muster (Tafel) oder die Stille. */
@Immutable
sealed interface MarkedItem {
    data class Practice(val id: String, val name: String) : MarkedItem

    /** Die gemerkte Stille („Stille · 20 min“, „Stille · offen“) – ein Tipp öffnet „Stille einrichten“. */
    data class Stillness(val minutes: Int, val openEnded: Boolean) : MarkedItem
}

/**
 * Ein eigenes Muster unter „Eigene Muster“ (RN-6 `.mn-eigen`): Name, Form in einem Wort ([form], „langes
 * Ausatmen“) bzw. [fromDaily] („aus dem Muster des Tages“), Dauer und Kurve mit der gespeicherten Anpassung –
 * was die Zeile zeigt, ist, was die Tafel beginnt.
 */
@Immutable
data class PatternItem(
    val id: String,
    val name: String,
    val form: PatternForm,
    val fromDaily: Boolean,
    val seconds: Int,
    val rhythm: BreathRhythm?,
)

/**
 * „Meins“ (RN-6): [week] die sieben Tage bis heute, [summary] der Bilanzsatz, [streak] „N Tage in Folge“ (nur mit
 * „Serie zeigen“ und ab zwei Tagen, wie 2.11; ab Werk aus, E-3 offen), [earlier] die drei Wochen davor („Vier
 * Wochen“), [recent] die zwei neuesten Einträge, [marked] alle Markierungen (Übungen und Muster in der Reihenfolge
 * von „Tut mir gut“, dann die Stille), [patterns] die eigenen Muster (neueste zuerst). [sections] in fester
 * Reihenfolge; [practiced] false: noch keine Sitzung (RN-42 lf1).
 */
@Immutable
data class MeinsView(
    val sections: List<MeinsSection>,
    val week: List<PracticeDay>,
    val summary: RecentSummary,
    val streak: Int?,
    val earlier: List<PracticeWeek>,
    val recent: List<LogLine>,
    val marked: List<MarkedItem>,
    val patterns: List<PatternItem>,
    val practiced: Boolean,
)

/** Was die Seiten über Übungen und Muster wissen müssen, ohne Repository: eine Kennung auflösen. */
fun interface ExerciseLookup {
    /** Die Übung zu [id] (eingebaut oder gespeichertes Muster), null, wenn es sie nicht (mehr) gibt. */
    fun byId(id: String): Exercise?
}

/** Eingaben von [meinsView]. [stillness] die Stille, wenn sie gemerkt ist (Minuten, offen), sonst null. */
@Immutable
data class MeinsInput(
    val entries: List<SessionLogEntry>,
    val favorites: List<Exercise>,
    val stillness: MarkedItem.Stillness?,
    val patterns: List<PatternItem>,
    val showStreak: Boolean,
    val today: LocalDate,
    val zone: ZoneId,
    val lookup: ExerciseLookup,
)

/** „Meins“ aus den Eingaben (RN-6); die Reihenfolge der Abschnitte ist fest, das Logbuch fehlt ohne Sitzung. */
fun meinsView(input: MeinsInput): MeinsView {
    val practiced = input.entries.isNotEmpty()
    val week = recentDays(input.entries, input.today, input.zone)
    val streak = streakDays(input.entries, input.today, input.zone).takeIf { input.showStreak && it >= STREAK_MIN }
    val recent = input.entries.sortedByDescending { it.startedAtEpochMs }.take(RECENT_SHOWN)
        .map { logLine(it, input.today, input.zone, input.lookup) }
    val marked = input.favorites.map { MarkedItem.Practice(it.id, it.name) } + listOfNotNull(input.stillness)
    return MeinsView(
        sections = MeinsSection.entries.filter { it != MeinsSection.LOG || practiced },
        week = week,
        summary = recentSummary(week),
        streak = streak,
        earlier = if (practiced) fourWeeks(input.entries, input.today, input.zone) else emptyList(),
        recent = recent,
        marked = marked,
        patterns = input.patterns,
        practiced = practiced,
    )
}

/**
 * Name in der Wort-Pille (RN-6 „Nadi Shodhana“): eine eingebaute Übung ohne ihren Zusatz in Klammern („(Wechselatmung)“),
 * damit die Reihe kurze Pillen bleibt; ein eigenes Muster heißt, wie es benannt ist. TalkBack nennt den vollen Namen.
 */
fun MarkedItem.Practice.pillName(): String = if (ExerciseIds.savedIdOf(id) != null) name else name.substringBefore(" (").trim().ifEmpty { name }

/**
 * Die Markierungen, die „Tut mir gut“ zeigt: alle bis sechs; ab sieben zuerst sechs und „Alle n zeigen“, bis
 * [expanded] (an Ort und Stelle aufgeklappt, F9 offen).
 */
fun markedShown(all: List<MarkedItem>, expanded: Boolean): List<MarkedItem> = if (expanded || all.size <= MARKED_PREVIEW) all else all.take(MARKED_PREVIEW)

/** Gibt es mehr Markierungen, als „Tut mir gut“ zugeklappt zeigt („Alle n zeigen“)? */
fun hasMoreMarked(all: List<MarkedItem>): Boolean = all.size > MARKED_PREVIEW

/**
 * Das Logbuch (RN-29): Heute, Gestern, Letzte 7 Tage, dann je Kalendermonat, neueste zuerst; jede Gruppe mit ihrer
 * Summe. Dieselben Gruppen wie 2.11 ([groupLogEntries]).
 */
fun logbuchView(entries: List<SessionLogEntry>, today: LocalDate, zone: ZoneId, lookup: ExerciseLookup): List<LogSection> = groupLogEntries(entries, today, zone).map { group ->
    LogSection(group.period, group.entries.map { logLine(it, group.period, lookup) }, groupTotals(group))
}

/** Die Zeile zu [entry]; der Zeitraum aus seinem Kalendertag bis [today] (für „Zuletzt geübt“ in Meins). */
fun logLine(entry: SessionLogEntry, today: LocalDate, zone: ZoneId, lookup: ExerciseLookup): LogLine {
    val period = groupLogEntries(listOf(entry), today, zone).first().period
    return logLine(entry, period, lookup)
}

private fun logLine(entry: SessionLogEntry, period: LogPeriod, lookup: ExerciseLookup): LogLine {
    val stillness = entry.kind == SessionKind.MEDITATION
    val id = entry.exerciseId
    val savedPattern = ExerciseIds.savedIdOf(id) != null
    // Das Muster des Tages ist heute ein anderes, der Entwurf hat keine Tafel: beide ohne Weg und Kurve (wie 2.11).
    val transient = id == ExerciseIds.DAILY || id == ExerciseIds.DRAFT
    val exercise = if (stillness || transient) null else lookup.byId(id)
    return LogLine(
        entry = entry,
        stillness = stillness,
        toSilence = !stillness && (entry.silenceMs ?: 0L) > 0L,
        deleted = savedPattern && exercise == null,
        open = when {
            stillness -> LogOpen.STILLNESS
            exercise != null -> LogOpen.PLATE
            else -> null
        },
        scale = Feeling.scaleForEntry(entry),
        period = period,
    )
}

/** Die Serie zählt erst ab zwei Tagen in Folge (wie 2.11): Ein Tag ist noch keine. */
private const val STREAK_MIN = 2

/** „Zuletzt geübt“ in Meins: die zwei neuesten Einträge (RN-6). */
private const val RECENT_SHOWN = 2

/** So viele Markierungen zeigt „Tut mir gut“ zugeklappt; ab sieben steht „Alle n zeigen“ darunter. */
const val MARKED_PREVIEW = 6
