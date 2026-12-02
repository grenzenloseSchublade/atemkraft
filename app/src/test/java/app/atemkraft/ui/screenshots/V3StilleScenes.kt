package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.buildTimeline
import app.atemkraft.playback.engine.EndReason
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.SilenceGuide
import app.atemkraft.ui.ablauf.AblaufUiState
import app.atemkraft.ui.ablauf.EndInfo
import app.atemkraft.ui.ablauf.Guidance
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.ablauf.StilleActions
import app.atemkraft.ui.ablauf.StilleScreen
import app.atemkraft.ui.ablauf.StilleSheet
import app.atemkraft.ui.ablauf.StilleUiState
import app.atemkraft.ui.raum.LiveKind
import app.atemkraft.ui.raum.RaumScreen
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 2 (Stille einrichten RN-23, Klang & Stimme RN-24, Ton und Welle RN-50 #stille)
 * für die Gates des [ScreenshotHarness], mit den Prototyp-Daten der Tafeln (RN-NOTIZEN: 20 min, Gong
 * alle 10 min, Body-Scan, Stimme Thorsten). Kein Referenzbild: Die Vorschau ändert sich bis zur Abnahme.
 */
internal object V3Stille {
    /** RN-23/RN-24 #normal: 20 min, Gong regelmäßig alle 10 min, Body-Scan mit Thorsten. */
    val chosen = StilleUiState(
        config = MeditationConfig(minutes = 20, gongEveryMin = 10, speech = true, bodyScan = true),
        gongIntervalMin = 10,
        speechAvailable = true,
        voiceName = "Thorsten",
        loaded = true,
    )

    /** „∞ offen“ mit „Vorher atmen“ 3 min: Mitte „∞ · offen, zählt hoch“, Lineal leise, Start „· ab ca. 3 min“. */
    val open = chosen.copy(config = chosen.config.copy(mode = MeditationMode.FREE, breathBeforeMinutes = 3))

    /** RN-24 #ohne: Gong aus, keine Stimme auf dem Gerät, Ende „Zum Einschlafen“ – die Gründe stehen daneben. */
    val without = StilleUiState(
        config = MeditationConfig(minutes = 20, startEndGong = false, speech = true, sleepEnding = true),
        loaded = true,
    )

    private val resonance = BuiltInExercises.all.first { it.id == "resonanz" }

    /** RN-25 #1: „Stille · 20 min“, Body-Scan 7 von 15, „12:48 verbleibend · nächster Gong in 2:48“. */
    val running = AblaufUiState(
        stage = Stage.SILENCE,
        silenceOnly = true,
        origin = PlanOrigin.STILLNESS,
        silenceLeftS = 768L,
        silenceMinutes = 20,
        minutesLeft = 13,
        guidance = Guidance(haptics = true, wave = true, tone = true, voice = true, gongEnds = true, gongEveryMin = 10),
        silenceGuide = SilenceGuide.BODY_SCAN,
        spoken = 7,
        speechCount = 15,
        nextGongS = 168L,
        endGong = true,
        silenceElapsedS = 432L,
        silenceProgress = 432f / 1_200f,
    )

    /** RN-25 #2: Pause, die Zeit steht, Gong und Stimme schweigen. */
    val paused = running.copy(paused = true)

    /** Offen (∞): „Stille · offen“, die Zeit zählt hoch, Gong am Anfang, ohne Stimme. */
    val runningOpen = running.copy(
        silenceOpen = true,
        silenceMinutes = null,
        silenceLeftS = 432L,
        minutesLeft = 7,
        guidance = running.guidance.copy(voice = false, gongEveryMin = null),
        silenceGuide = SilenceGuide.NONE,
        spoken = 0,
        speechCount = 0,
        nextGongS = null,
        endGong = false,
        silenceProgress = null,
    )

    /** Ohne „Zeit in der Stille“ (`med_show_time` aus): nur die Form und der Body-Scan. */
    val withoutTime = running.copy(showTime = false)

    /** „Vorher atmen“ (RN-23): Resonanz-Atmung läuft, danach die eingerichtete Stille. */
    val breathBefore = AblaufUiState(
        stage = Stage.BREATH,
        name = resonance.name,
        exerciseId = resonance.id,
        origin = PlanOrigin.STILLNESS,
        phase = PhaseType.INHALE,
        note = resonance.buildTimeline().first().note,
        silenceNext = true,
        silenceAllowed = true,
        silenceMinutes = 20,
        minutesLeft = 23,
        guidance = Guidance(haptics = true, wave = true, tone = true, voice = false, gongEnds = true, gongEveryMin = null),
    )

    /** RN-5b: nach 7 von 20 min beendet, ◉ gemerkt; Nochmal und Anpassen. */
    val ended = AblaufUiState(
        stage = Stage.ENDED,
        silenceOnly = true,
        origin = PlanOrigin.STILLNESS,
        silenceMinutes = 20,
        end = EndInfo(EndReason.USER, 0L, 432_000L, null, Feeling.CALM_SCALE, null, logged = true, pending = false),
        markable = true,
        marked = true,
        feelingPrompt = FeelingPrompt.ON,
    )

    /** Zu Ende mit Gong (RN-5b, Status „Zu Ende · 20 min Stille“, „Der Gong ist verklungen.“). */
    val finished = ended.copy(end = EndInfo(EndReason.NATURAL, 0L, 1_200_000L, null, Feeling.CALM_SCALE, null, logged = true, pending = false, gongFaded = true), marked = false)

    /** RN-5: „Resonanz-Atmung → Stille“ nach „Vorher atmen“, vorher angespannt. */
    val breathBeforeEnded = AblaufUiState(
        stage = Stage.ENDED,
        name = resonance.name,
        exerciseId = resonance.id,
        origin = PlanOrigin.STILLNESS,
        silenceMinutes = 5,
        end = EndInfo(EndReason.NATURAL, 600_000L, 300_000L, 600_000L, Feeling.CALM_SCALE, null, logged = true, pending = false, gongFaded = true),
        markable = true,
        feelingPrompt = FeelingPrompt.ON,
        moodBefore = MoodBefore.TENSE,
    )

    val actions = StilleActions(
        onBack = {},
        onBegin = {},
        onMinutes = {},
        onOpen = {},
        onSnap = {},
        onGong = {},
        onInterval = {},
        onGuide = {},
        onBreathBefore = {},
        onSleepEnding = {},
        onVoices = {},
        onVolume = {},
        onGongLong = {},
        onPreviewGong = {},
    )
}

/** „Stille einrichten“ mit [sheet] offen; mit [running] die Mini-Leiste einer laufenden Übung darunter. */
@Composable
internal fun V3StilleScene(state: StilleUiState, sheet: StilleSheet = StilleSheet.NONE, running: Boolean = false) {
    AtemraumTheme {
        StilleScreen(
            state = state,
            actions = V3Stille.actions,
            fromMore = false,
            miniBar = { if (running) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            initialSheet = sheet,
        )
    }
}

/** Raum mit der Mini-Leiste einer laufenden Stille (RN-25 #4): „Die Form ruht mit deiner Stille.“, „Stille · noch 13 min“. */
@Composable
internal fun V3RaumStilleScene() {
    AtemraumTheme {
        RaumScreen(
            state = V3Raum.withQuick.copy(live = LiveKind.SILENCE),
            actions = V3Raum.actions,
            liveForm = { V3Raum.formFor(V3Stille.running) },
            miniBar = { MiniFlowBar(V3Stille.running, { V3Raum.formFor(V3Stille.running) }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            status = "Stille verkleinert, sie läuft unten weiter.",
        )
    }
}
