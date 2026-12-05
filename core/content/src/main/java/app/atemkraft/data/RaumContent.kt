package app.atemkraft.data

import app.atemkraft.domain.Daypart
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.Situation

/**
 * Vorschlag des Raums zur Tageszeit (RN-1, Vision Regel 6 „aus B nur der Vorschlag nach Tageszeit,
 * erklärt und ohne Soll“): eine Übung, ob danach Stille folgt, und der Satz, der den Grund nennt.
 * Nie eine intensive Übung (`caution`); der Satz sagt, warum, und verlangt nichts (Leitplanke 8).
 */
data class DaypartSuggestion(
    val daypart: Daypart,
    val exerciseId: String,
    val silenceAfter: Boolean,
    val reason: String,
)

/**
 * Ein Wort „Wie ist dir gerade?“ (RN-2): das sichtbare [word], der Satz für jetzt und die Übungen,
 * abgeleitet aus einem Anlass ([situation], [Situations]). Nie intensiv.
 */
data class MoodSuggestion(
    val mood: MoodBefore,
    val word: String,
    val situation: Situation,
    val sentence: String,
    val exerciseIds: List<String>,
)

/**
 * Inhalte des Raums (adr-nachtrag §1 „`:core:content` neu: Vorschläge je Tageszeit, die vier Wörter“).
 * Rein und ohne Android: Der Raum liest die Stunde selbst, hier steht nur, was sie vorschlägt.
 */
object RaumContent {

    /** Vorschlag je Tageszeit; der Abend wie auf der Tafel RN-1: Resonanz-Atmung, danach Stille. */
    val dayparts: List<DaypartSuggestion> = listOf(
        DaypartSuggestion(
            daypart = Daypart.MORNING,
            exerciseId = "box-4-4-4-4",
            silenceAfter = false,
            reason = "Am Morgen schlagen wir einen gleichmäßigen Takt vor, ruhig und zugleich wach.",
        ),
        DaypartSuggestion(
            daypart = Daypart.DAY,
            exerciseId = "cyclic-sighing",
            silenceAfter = false,
            reason = "Tagsüber schlagen wir eine kurze Pause mit langem Ausatem vor.",
        ),
        DaypartSuggestion(
            daypart = Daypart.EVENING,
            exerciseId = "resonanz",
            silenceAfter = true,
            reason = "Am Abend schlagen wir Ruhiges vor.",
        ),
        DaypartSuggestion(
            daypart = Daypart.NIGHT,
            exerciseId = "4-7-8",
            silenceAfter = false,
            reason = "Spät am Tag schlagen wir einen langen, ruhigen Ausatem vor.",
        ),
    )

    fun suggestionFor(daypart: Daypart): DaypartSuggestion = dayparts.first { it.daypart == daypart }

    /**
     * Die vier Wörter in der Reihenfolge der Tafel. Die Übungen kommen aus dem Anlass; „angespannt“ nennt
     * wie die Tafel RN-2 dazu die Resonanz-Atmung, die anderen höchstens drei Übungen ihres Anlasses.
     */
    val moods: List<MoodSuggestion> by lazy {
        listOf(
            mood(MoodBefore.TENSE, "angespannt", Situation.ACUTE_STRESS, "Für jetzt: ein langer, ruhiger Ausatem.", extra = listOf("resonanz")),
            mood(MoodBefore.EXHAUSTED, "erschöpft", Situation.CRASH, "Für jetzt: nur Sanftes, nichts, das anstrengt."),
            mood(MoodBefore.SCATTERED, "zerstreut", Situation.FOCUS, "Für jetzt: ein gleichmäßiger Takt, ruhig und zugleich wach."),
            mood(MoodBefore.NOT_ARRIVED, "noch nicht da", Situation.ARRIVE, "Für jetzt: langsam und weich atmen, um anzukommen."),
        )
    }

    fun moodFor(mood: MoodBefore): MoodSuggestion = moods.first { it.mood == mood }

    private fun mood(mood: MoodBefore, word: String, situation: Situation, sentence: String, extra: List<String> = emptyList()): MoodSuggestion {
        val ids = Situations.all.first { it.situation == situation }.exerciseIds
        val gentle = (ids.take(MAX_EXERCISES) + extra).distinct()
            .filter { id -> BuiltInExercises.all.firstOrNull { it.id == id }?.caution == false }
        return MoodSuggestion(mood, word, situation, sentence, gentle)
    }

    private const val MAX_EXERCISES = 3
}
