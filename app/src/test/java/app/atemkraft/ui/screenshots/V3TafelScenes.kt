package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.Glossary
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.raum.RaumQuestions
import app.atemkraft.ui.tafel.PlatePeekSheet
import app.atemkraft.ui.tafel.TafelActions
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.tafel.TafelInitial
import app.atemkraft.ui.tafel.TafelPattern
import app.atemkraft.ui.tafel.TafelScreen
import app.atemkraft.ui.tafel.TafelSheets
import app.atemkraft.ui.tafel.TafelUiState
import app.atemkraft.ui.tafel.tafelView
import app.atemkraft.ui.theme.v3.AtemraumTheme
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Szenen der Scheibe 4 (Tafel einer Übung, RN-3, RN-15, RN-17, RN-47, RN-48, RN-49) für die Gates des
 * [ScreenshotHarness], mit den Prototyp-Daten der Tafeln (RN-NOTIZEN): Nadi Shodhana gemerkt, zuletzt Sonntag 07:15,
 * danach ruhiger; Resonanz-Atmung gestern 21:40 noch ohne Befinden, 5 min Stille danach (angepasst: aus 7 s, RN-16
 * #1); die anderen ohne Stille. Abendwelle als eigenes Muster (RN-31).
 * Kein Referenzbild.
 */
internal object V3Tafel {
    private val zone: ZoneId = ZoneId.of("Europe/Berlin")

    /** Dienstag, 1. Dezember 2026, 21:40 (RN-NOTIZEN „Heute“). */
    private val now: Long = ZonedDateTime.of(2026, 12, 1, 21, 40, 0, 0, zone).toInstant().toEpochMilli()
    private fun at(day: Int, hour: Int, minute: Int): Long = ZonedDateTime.of(2026, 11, day, hour, minute, 0, 0, zone).toInstant().toEpochMilli()

    private fun entry(id: String, at: Long, feeling: Feeling?) = SessionLogEntry(
        exerciseId = id,
        exerciseName = BuiltInExercises.all.first { it.id == id }.name,
        family = null,
        startedAtEpochMs = at,
        durationMs = 360_000L,
        roundsCompleted = 1,
        feeling = feeling,
    )

    fun state(
        id: String,
        marked: Boolean = false,
        stored: IntervalOverrides? = null,
        silence: Int = 0,
        last: SessionLogEntry? = null,
        askFirst: Boolean = false,
    ): TafelUiState.Ready {
        val exercise = BuiltInExercises.all.first { it.id == id }
        val adjustment = if (exercise.guided) ExerciseAdjustment.of(exercise, stored, silence.takeIf { exercise.silenceAfterAllowed }) else null
        return TafelUiState.Ready(
            exercise = exercise,
            view = tafelView(exercise, adjustment, last),
            marked = marked,
            markable = true,
            formStyle = BreathFormStyle.EMBER_WAVE,
            nowMs = now,
            adjustment = adjustment,
            askFirst = askFirst,
        )
    }

    val nadi = state("nadi-shodhana", marked = true, last = entry("nadi-shodhana", at(29, 7, 15), Feeling.CALMER))
    val resonanz = state("resonanz", silence = 5, last = entry("resonanz", at(30, 21, 40), null))
    val box = state("box-4-4-4-4")
    val wimHof = state("wim-hof", askFirst = true)
    val buteyko = state("buteyko")

    /** RN-16 #1, RN-15 #angepasst: Resonanz-Atmung mit Ausatmen 7 s (angepasst), 5 min Stille danach. */
    val resonanzAdjusted = state("resonanz", stored = IntervalOverrides(duration = 10, inhale = 4, exhale = 7), silence = 5, last = entry("resonanz", at(30, 21, 40), null))

    /** RN-16 #2: 4-7-8-Atmung mit Runden, Stille aus. */
    val fourSevenEight = state("4-7-8")

    /** Ein Begriff der Tafel Nadi Shodhana für das Blatt (RN-37). */
    val term: String = Glossary.all.first { it.name.startsWith("Meta-Analyse") }.name

    /** RN-16 #3: Nadi Shodhana mit Dauer und Seiten, Stille aus; die Tafel zeigt den Satz nach ↺. */
    val nadiPlain = state("nadi-shodhana")

    /**
     * RN-31 #eigen: Abendwelle (eigenes Muster, 4 s ein, 8 s aus, 10 min) gemerkt, auf der Tafel angepasst auf 15 min,
     * mit vorheriger Fassung; zuletzt Mittwoch 21:40 ohne Befinden.
     */
    val wave: TafelUiState.Ready = run {
        val exercise = GeneratedExercises.exerciseFrom(
            FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))),
            id = ExerciseIds.saved(1),
            name = "Abendwelle",
            minutes = 10,
        )
        val adjustment = ExerciseAdjustment.of(exercise, IntervalOverrides(duration = 15), 0)
        val last = SessionLogEntry(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            family = null,
            startedAtEpochMs = at(25, 21, 40),
            durationMs = 600_000L,
            roundsCompleted = 1,
            feeling = null,
        )
        TafelUiState.Ready(
            exercise = exercise,
            view = tafelView(exercise, adjustment, last, TafelPattern(fromDaily = false, canRestore = true)),
            marked = true,
            markable = true,
            formStyle = BreathFormStyle.EMBER_WAVE,
            nowMs = now,
            adjustment = adjustment,
        )
    }

    val actions = TafelActions(
        onBack = {},
        onMissing = {},
        onStart = {},
        onMarked = {},
        onLore = {},
        onGlossary = { _ -> },
        onExercise = { _, _ -> },
        onAnlass = {},
        onShape = {},
    )
}

/**
 * Tafel aus „Alle Übungen“; mit [minimized] die Mini-Leiste einer laufenden Übung, mit [safety] die Sicherheitsfrage
 * darüber (RN-17 #dialog, die Schale zeichnet sie über jeder Seite), mit [sheet] ein offenes Blatt ([TafelSheets]), mit
 * [deleteAsk] die Nachfrage vor dem Löschen eines Musters (RN-31 #loeschen), mit [more] „Mehr zur Übung“ aufgeklappt.
 */
@Composable
internal fun V3TafelScene(
    state: TafelUiState,
    minimized: Boolean = false,
    safety: Boolean = false,
    sheet: String? = null,
    resetNote: Boolean = false,
    deleteAsk: Boolean = false,
    peek: TafelUiState? = null,
    more: Boolean = false,
) {
    AtemraumTheme {
        TafelScreen(
            state = state,
            actions = V3Tafel.actions,
            back = TafelBack.LIST,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            initial = TafelInitial(sheet = sheet, resetNote = resetNote, deleteAsk = deleteAsk, more = more),
        )
        if (safety) RaumQuestions(V3Raum.safety, V3Raum.actions)
        // Kurz-Tafel aus „Siehe auch“ über der Tafel (N2): ein Blatt, die Tafel bleibt darunter.
        peek?.let { PlatePeekSheet(it, onDismiss = {}, onStart = {}, onFullPlate = {}) }
    }
}
