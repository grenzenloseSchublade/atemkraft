package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.PatternNames
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.RandomPatternGenerator
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.listRhythm
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.meins.DailyActions
import app.atemkraft.ui.meins.DailySheet
import app.atemkraft.ui.meins.DailyStatus
import app.atemkraft.ui.meins.DailyUiState
import app.atemkraft.ui.meins.ExerciseLookup
import app.atemkraft.ui.meins.LogbuchActions
import app.atemkraft.ui.meins.LogbuchBack
import app.atemkraft.ui.meins.LogbuchInitial
import app.atemkraft.ui.meins.LogbuchScreen
import app.atemkraft.ui.meins.LogbuchUiState
import app.atemkraft.ui.meins.MarkedItem
import app.atemkraft.ui.meins.MeinsActions
import app.atemkraft.ui.meins.MeinsBack
import app.atemkraft.ui.meins.MeinsInput
import app.atemkraft.ui.meins.MeinsScreen
import app.atemkraft.ui.meins.MeinsUiState
import app.atemkraft.ui.meins.PatternItem
import app.atemkraft.ui.meins.logbuchView
import app.atemkraft.ui.meins.meinsView
import app.atemkraft.ui.theme.v3.AtemraumTheme
import java.time.LocalDate
import java.time.ZoneId

/**
 * Szenen der Scheibe 5, Paket P2 (Meins RN-6, Logbuch RN-29, Eintrag RN-30, Logbuch leeren RN-57, Muster des Tages
 * RN-26, leer RN-42 lf1–lf3) für die Gates des [ScreenshotHarness], mit den Prototyp-Daten der Tafeln (RN-NOTIZEN):
 * heute Dienstag, 1. Dezember 2026; 33 Einträge; „Tut mir gut“ Nadi Shodhana, Abendwelle und Stille · 20 min; eigene
 * Muster Abendwelle (15 min) und Ruhig ausklingen (aus dem Muster des Tages). Kein Referenzbild.
 */
internal object V3Meins {
    val zone: ZoneId = ZoneId.of("Europe/Berlin")
    private val today: LocalDate = LocalDate.of(2026, 12, 1)
    private val builtIn = BuiltInExercises.all.associateBy { it.id }

    private val wave: Exercise = GeneratedExercises.exerciseFrom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))), "muster-1", "Abendwelle", 10)
    private val calm: Exercise = GeneratedExercises.exerciseFrom(
        FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 2), FreePhase(FreePhaseType.OUT, 6))),
        "muster-2",
        "Ruhig ausklingen",
        5,
    )
    private val own = listOf(wave, calm).associateBy { it.id }
    private val lookup = ExerciseLookup { id -> builtIn[id] ?: own[id] }

    private var nextId = 0L
    private fun entry(id: String, day: LocalDate, hour: Int, minute: Int, minutes: Long, feeling: Feeling? = null, silence: Long? = null): SessionLogEntry {
        val exercise = builtIn[id] ?: own[id]
        nextId += 1
        return SessionLogEntry(
            id = nextId,
            exerciseId = id,
            exerciseName = if (id == ExerciseIds.MEDITATION) "Meditation" else exercise?.name ?: "Abendwelle",
            family = exercise?.family,
            startedAtEpochMs = day.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli(),
            durationMs = minutes * MINUTE,
            roundsCompleted = 1,
            kind = if (id == ExerciseIds.MEDITATION) SessionKind.MEDITATION else SessionKind.BREATHING,
            feeling = feeling,
            silenceMs = silence?.let { it * MINUTE },
        )
    }

    private fun nov(day: Int) = LocalDate.of(2026, 11, day)

    /** Die Abend-Sitzung „Resonanz-Atmung, dann Stille“ (RN-30 #start). */
    val evening = entry("resonanz", today, 21, 41, 15, Feeling.CALMER, silence = 5)

    /** Gestern noch ohne Befinden (RN-30 #ohne). */
    val yesterday = entry("resonanz", nov(30), 21, 40, 10)

    /** Feueratmung, aktivierend: wacher · wie vorher · müder (RN-30 #aktiv). */
    val fire = entry("feueratmung", nov(26), 7, 5, 3, Feeling.MORE_AWAKE)

    /** Die 33 Einträge der Tafeln (RN-NOTIZEN), Abendwelle als eigenes Muster, die Stille als Eintrag der Stille. */
    val entries: List<SessionLogEntry> = buildList {
        add(evening)
        add(entry("box-4-4-4-4", today, 7, 20, 2, Feeling.SAME))
        add(yesterday)
        add(entry("nadi-shodhana", nov(29), 7, 15, 6, Feeling.CALMER))
        add(entry(ExerciseIds.MEDITATION, nov(28), 7, 40, 15))
        add(entry("box-4-4-4-4", nov(26), 18, 20, 4, Feeling.SAME))
        add(fire)
        add(entry("muster-1", nov(25), 21, 30, 10))
        add(entry("resonanz", nov(24), 21, 40, 10, Feeling.CALMER))
        listOf(18, 21, 22, 12, 16, 4, 6, 10).forEach { add(entry("resonanz", nov(it), 7, 0, 9)) }
        add(entry("box-4-4-4-4", nov(22), 18, 0, 7))
        add(entry("box-4-4-4-4", nov(6), 18, 0, 7))
        add(entry("box-4-4-4-4", LocalDate.of(2026, 10, 30), 18, 5, 4))
        (1..12).forEach { add(entry("resonanz", LocalDate.of(2026, 10, it), 7, 0, 9)) }
        add(entry("bhramari", LocalDate.of(2026, 10, 15), 7, 0, 19))
    }

    private val patterns = listOf(
        PatternItem(wave.id, wave.name, PatternNames.formOf(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8)))), fromDaily = false, seconds = 15 * 60, rhythm = wave.listRhythm()),
        PatternItem(calm.id, calm.name, PatternNames.formOf(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 2), FreePhase(FreePhaseType.OUT, 6)))), fromDaily = true, seconds = 5 * 60, rhythm = calm.listRhythm()),
    )

    private fun meins(
        list: List<SessionLogEntry> = entries,
        favorites: List<Exercise> = listOf(builtIn.getValue("nadi-shodhana"), wave),
        stillness: MarkedItem.Stillness? = MarkedItem.Stillness(minutes = 20, openEnded = false),
        own: List<PatternItem> = patterns,
        weeksOpen: Boolean = false,
    ) = MeinsUiState(
        view = meinsView(MeinsInput(list, favorites, stillness, own, showStreak = false, today = today, zone = zone, lookup = lookup)),
        weeksOpen = weeksOpen,
    )

    /** RN-6: alles, „Vier Wochen“ zu. */
    val full = meins()

    /** RN-6: „Vier Wochen“ offen. */
    val fourWeeks = meins(weeksOpen = true)

    /** RN-42 lf1, lf2: noch keine Sitzung, nichts markiert, keine eigenen Muster. */
    val empty = meins(list = emptyList(), favorites = emptyList(), stillness = null, own = emptyList())

    /** Sieben Markierungen und mehr: „Alle 9 zeigen“ (F9). */
    val manyMarked = meins(favorites = BuiltInExercises.all.filter { it.guided }.take(8))

    val logbuch = LogbuchUiState(logbuchView(entries, today, zone, lookup), entries.size, today.year)
    val logbuchEmpty = LogbuchUiState(emptyList(), 0, today.year)

    /** Das Muster des Tages am 1. Dezember 2026 (deterministisch aus dem Datum). */
    val daily = DailyUiState(RandomPatternGenerator.forEpochDay(today.toEpochDay()), saved = false, silenceMinutes = 0, loaded = true)
    val dailySaved = daily.copy(saved = true)

    val meinsActions = MeinsActions(
        onBack = {},
        onWeeksOpen = {},
        onLogbook = {},
        onEntry = {},
        onFirst = { _, _ -> },
        onExercise = { _, _ -> },
        onStart = {},
        onStillness = {},
        onNewPattern = {},
        onEditPattern = { _, _ -> },
        onDaily = {},
        onBackup = {},
    )

    val logbuchActions = LogbuchActions(
        onBack = {},
        onSetFeeling = { _, _ -> },
        onDelete = {},
        onClear = {},
        onOpenExercise = { _, _ -> },
        onStillness = {},
        onBackup = {},
        onRoom = {},
    )

    val dailyActions = DailyActions(onDismiss = {}, onReroll = {}, onSave = {}, onUnsave = {}, onTry = {}, onUnder = {}, onOwn = {})

    private const val MINUTE = 60_000L
}

/**
 * Meins aus „Mehr“; mit [minimized] die Mini-Leiste einer laufenden Übung, mit [daily] das Blatt „Muster des Tages“ darüber
 * ([dailyStatus] die letzte Ansage, [dailyArmed] „Entfernen?“ nach dem ersten Tipp auf das gespeicherte Zeichen).
 */
@Composable
internal fun V3MeinsScene(
    state: MeinsUiState,
    minimized: Boolean = false,
    markedOpen: Boolean = false,
    daily: DailyUiState? = null,
    dailyStatus: DailyStatus? = null,
    dailyArmed: Boolean = false,
) {
    AtemraumTheme {
        MeinsScreen(
            state = state,
            actions = V3Meins.meinsActions,
            back = MeinsBack.MORE,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            zone = V3Meins.zone,
            markedOpenInitially = markedOpen,
        )
        if (daily != null) DailySheet(daily, V3Meins.dailyActions, initialStatus = dailyStatus, initialArmed = dailyArmed)
    }
}

/** Logbuch aus Meins; [initial] öffnet ein Blatt oder eine Nachfrage. */
@Composable
internal fun V3LogbuchScene(state: LogbuchUiState, initial: LogbuchInitial = LogbuchInitial(), minimized: Boolean = false) {
    AtemraumTheme {
        LogbuchScreen(
            state = state,
            actions = V3Meins.logbuchActions,
            back = LogbuchBack.MINE,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            zone = V3Meins.zone,
            initial = initial,
        )
    }
}
