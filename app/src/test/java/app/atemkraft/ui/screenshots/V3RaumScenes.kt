package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.RaumContent
import app.atemkraft.domain.Daypart
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.buildTimeline
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.playback.engine.EndReason
import app.atemkraft.playback.engine.Next
import app.atemkraft.ui.ablauf.AblaufActions
import app.atemkraft.ui.ablauf.AblaufOverlay
import app.atemkraft.ui.ablauf.AblaufUiState
import app.atemkraft.ui.ablauf.EndInfo
import app.atemkraft.ui.ablauf.Guidance
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.raum.LiveKind
import app.atemkraft.ui.raum.MehrSheet
import app.atemkraft.ui.raum.PlaceholderScreen
import app.atemkraft.ui.raum.PlaceholderTarget
import app.atemkraft.ui.raum.RaumActions
import app.atemkraft.ui.raum.RaumScreen
import app.atemkraft.ui.raum.RaumUiState
import app.atemkraft.ui.raum.SafetyAsk
import app.atemkraft.ui.raum.StartOption
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 1 (Raum, Mehr, „Tut mir gut“, Platzhalter, Ablauf) für die Gates des
 * [ScreenshotHarness]: Zustände aus den Prototyp-Daten der Tafeln (RN-NOTIZEN), wo es geht mit den
 * längsten Namen („Nadi Shodhana (Wechselatmung)“). Kein Referenzbild: Die Vorschau ändert sich bis
 * zur Abnahme.
 */
internal object V3Raum {
    fun option(id: String, silenceMinutes: Int = 0): StartOption {
        val exercise = BuiltInExercises.all.first { it.id == id }
        return StartOption(
            key = exercise.id,
            name = exercise.name,
            exercise = exercise,
            overrides = null,
            silenceAfterDefault = silenceMinutes > 0,
            seconds = exercise.estimatedTotalSeconds(),
            openEnded = exercise.hasOpenPhases,
            silenceMinutes = silenceMinutes,
            evidence = exercise.evidence,
            rhythm = exercise.breathRhythm(),
        )
    }

    /** „Stille · 20 min“ mit Gong alle 10 min und Body-Scan (Tut mir gut, RN-44). */
    private val stillness = MeditationConfig(minutes = 20, gongEveryMin = 10, speech = true, bodyScan = true)

    val stillnessOption = StartOption(
        key = ExerciseIds.MEDITATION,
        name = "",
        exercise = null,
        overrides = null,
        silenceAfterDefault = false,
        seconds = stillness.minutes * 60,
        openEnded = false,
        silenceMinutes = 0,
        evidence = null,
        rhythm = null,
        stillness = stillness,
    )

    /** Raum am Abend (RN-1): Resonanz-Atmung, danach Stille; noch nichts geübt. */
    val evening = RaumUiState(
        daypart = Daypart.EVENING,
        suggestion = option("resonanz", silenceMinutes = 5),
        reason = RaumContent.suggestionFor(Daypart.EVENING).reason,
    )

    /** Mit „Zuletzt“ (längster Name) und drei gemerkten (RN-44). */
    val withQuick = evening.copy(
        last = option("nadi-shodhana"),
        marked = listOf(option("nadi-shodhana"), option("box-4-4-4-4"), stillnessOption),
    )

    /** „Wie ist dir gerade?“ → angespannt (RN-2). */
    val tense = withQuick.copy(
        mood = MoodBefore.TENSE,
        moodOptions = RaumContent.moodFor(MoodBefore.TENSE).exerciseIds.map { option(it) },
    )

    /** Offene Sicherheitsfrage (Wim Hof, alle Hinweise). */
    val safety = withQuick.copy(last = option("wim-hof"), safety = BuiltInExercises.all.first { it.id == "wim-hof" }.let { SafetyAsk(it.name, it.cautions) })

    val actions = RaumActions(
        onMore = {},
        onStart = { _, _ -> },
        onStillness = {},
        onMood = {},
        onCloseMood = {},
        onOpen = { _, _ -> },
        onConfirmSafety = {},
        onDismissSafety = {},
    )

    private val guidance = Guidance(haptics = true, wave = true, tone = true, voice = false, gongEnds = true, gongEveryMin = null)
    private val nadi = BuiltInExercises.all.first { it.id == "nadi-shodhana" }
    private val resonance = BuiltInExercises.all.first { it.id == "resonanz" }

    /** Atmen läuft (RN-4): längster Name, „danach Stille“. */
    val breathing = AblaufUiState(
        stage = Stage.BREATH,
        name = nadi.name,
        exerciseId = nadi.id,
        phase = PhaseType.INHALE,
        note = nadi.buildTimeline().first().note,
        silenceNext = true,
        silenceAllowed = true,
        minutesLeft = 6,
        guidance = guidance,
    )

    val countdown = breathing.copy(stage = Stage.COUNTDOWN, countdown = 3)

    /** Pause (RN-45c): „4:10 von 10:00 min“, als Nächstes aus, „Danach in die Stille“ an. */
    val paused = breathing.copy(
        name = resonance.name,
        exerciseId = resonance.id,
        paused = true,
        elapsedMs = 250_000L,
        plannedMs = 600_000L,
        next = Next.Phase(resonance.buildTimeline()[1]),
        silenceNextMinutes = 5,
    )

    /** Stille nach dem Atmen (RN-45a). */
    val silence = breathing.copy(stage = Stage.SILENCE, name = resonance.name, afterBreath = true, silenceLeftS = 192L, silenceMinutes = 5)

    /** Nachspüren nach „Resonanz-Atmung → Stille“ (RN-5): vorher angespannt. */
    val endCalm = AblaufUiState(
        stage = Stage.ENDED,
        name = resonance.name,
        exerciseId = resonance.id,
        end = EndInfo(EndReason.NATURAL, 600_000L, 300_000L, 600_000L, Feeling.CALM_SCALE, null, logged = true, pending = false),
        markable = true,
        feelingPrompt = FeelingPrompt.ON,
        moodBefore = MoodBefore.TENSE,
    )

    /** Ende Wim Hof (RN-21 #ende): aktivierende Wörter, erstes Anbieten mit Hinweis. */
    val endActivating = endCalm.copy(
        name = "Wim Hof",
        exerciseId = "wim-hof",
        end = EndInfo(EndReason.NATURAL, 470_000L, 0L, null, Feeling.ACTIVATING_SCALE, Feeling.MORE_AWAKE, logged = true, pending = false),
        feelingPrompt = FeelingPrompt.UNSET,
        moodBefore = MoodBefore.NOT_ARRIVED,
    )

    /** Vorzeitig beendet (RN-45b): „Nach 4 von 10 min beendet“, längster Name, gemerkt. */
    val endEarly = endCalm.copy(
        name = nadi.name,
        exerciseId = nadi.id,
        end = EndInfo(EndReason.USER, 240_000L, 0L, 600_000L, Feeling.CALM_SCALE, null, logged = true, pending = false),
        marked = true,
        moodBefore = null,
    )

    val flowActions = AblaufActions(
        onMinimize = {},
        onTogglePause = {},
        onSkipCountdown = {},
        onContinue = {},
        onStop = {},
        onAgain = {},
        onMute = {},
        onSilenceAfter = {},
        onToSilence = {},
        onWhere = {},
        onAnswer = {},
        onMarked = {},
    )

    val inhale = BreathFormState(fraction = 0.6f, phase = PhaseType.INHALE, cycleProgress = 0.15f)
}

@Composable
internal fun V3RaumScene(state: RaumUiState, minimized: Boolean = false) {
    AtemraumTheme {
        RaumScreen(
            state = if (minimized) state.copy(live = LiveKind.BREATH) else state,
            actions = V3Raum.actions,
            liveForm = if (minimized) ({ V3Raum.inhale }) else null,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
    }
}

@Composable
internal fun V3MehrScene() {
    AtemraumTheme {
        RaumScreen(V3Raum.evening, V3Raum.actions, liveForm = null, miniBar = {})
        MehrSheet(onDismiss = {}, onOpen = {})
    }
}

@Composable
internal fun V3PlaceholderScene() {
    AtemraumTheme {
        PlaceholderScreen(
            target = PlaceholderTarget.PLATE,
            exerciseName = "Nadi Shodhana (Wechselatmung)",
            fromMore = false,
            onBack = {},
            miniBar = { MiniFlowBar(V3Raum.breathing.copy(paused = true), { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
    }
}

@Composable
internal fun V3FlowScene(state: AblaufUiState) {
    AtemraumTheme {
        AblaufOverlay(state = state, form = { V3Raum.inhale }, announcement = null, actions = V3Raum.flowActions)
    }
}
