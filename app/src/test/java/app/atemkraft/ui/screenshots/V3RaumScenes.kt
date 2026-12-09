package app.atemkraft.ui.screenshots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import app.atemkraft.BenchState
import app.atemkraft.SessionBenchSheet
import app.atemkraft.Trial
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.MeditationDisplay
import app.atemkraft.data.RaumContent
import app.atemkraft.data.SessionDisplay
import app.atemkraft.domain.CircleFractions
import app.atemkraft.domain.Daypart
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.buildTimeline
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.domain.plainName
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.playback.engine.EndReason
import app.atemkraft.playback.engine.Next
import app.atemkraft.playback.engine.Position
import app.atemkraft.playback.engine.SoundLoss
import app.atemkraft.playback.engine.UNDO_WINDOW_MS
import app.atemkraft.playback.engine.UndoKind
import app.atemkraft.playback.engine.UndoOffer
import app.atemkraft.playback.engine.adapter.SoundLossNotice
import app.atemkraft.ui.SilentPreviewSound
import app.atemkraft.ui.ablauf.AblaufActions
import app.atemkraft.ui.ablauf.AblaufOverlay
import app.atemkraft.ui.ablauf.AblaufUiState
import app.atemkraft.ui.ablauf.Einfuehrung
import app.atemkraft.ui.ablauf.EinfuehrungActions
import app.atemkraft.ui.ablauf.EndInfo
import app.atemkraft.ui.ablauf.Guidance
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.ablauf.Stage
import app.atemkraft.ui.ablauf.phaseWording
import app.atemkraft.ui.ablauf.shownWith
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.SessionLook
import app.atemkraft.ui.einstellungen.EinstellungenActions
import app.atemkraft.ui.einstellungen.EinstellungenInitial
import app.atemkraft.ui.einstellungen.EinstellungenScreen
import app.atemkraft.ui.einstellungen.EinstellungenTeil
import app.atemkraft.ui.einstellungen.EinstellungenTeilScreen
import app.atemkraft.ui.einstellungen.EinstellungenUiState
import app.atemkraft.ui.raum.ConflictAsk
import app.atemkraft.ui.raum.LiveKind
import app.atemkraft.ui.raum.MehrSheet
import app.atemkraft.ui.raum.RAUM_CONTENT_TAG
import app.atemkraft.ui.raum.RAUM_TAB_TAG
import app.atemkraft.ui.raum.RaumActions
import app.atemkraft.ui.raum.RaumQuestions
import app.atemkraft.ui.raum.RaumScreen
import app.atemkraft.ui.raum.RaumUiState
import app.atemkraft.ui.raum.SafetyAsk
import app.atemkraft.ui.raum.StartOption
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 1 (Raum, Mehr, „Tut mir gut“, Ablauf) und des Erststarts (Scheibe 7) für die Gates des
 * [ScreenshotHarness]: Zustände aus den Prototyp-Daten der Tafeln (RN-NOTIZEN), wo es geht mit den
 * längsten Namen (im Raum ohne Klammer, [plainName]). Kein Referenzbild: Die Vorschau ändert sich bis
 * zur Abnahme.
 */
internal object V3Raum {
    fun option(id: String, silenceMinutes: Int = 0): StartOption {
        val exercise = BuiltInExercises.all.first { it.id == id }
        return StartOption(
            key = exercise.id,
            name = plainName(exercise.name, exercise.id),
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

    /**
     * Erststart (RN-32): Resonanz-Atmung 3 min, danach Stille, Band „Neu hier?“; noch kein „Zuletzt“ und kein „Tut mir
     * gut“ (darum fehlt die Wiederkehrer-Zeile).
     */
    val firstStart = evening.copy(suggestion = option("resonanz", silenceMinutes = 5).copy(seconds = 3 * 60), welcome = true)

    /** Mit „Zuletzt“ (längster Name) und drei gemerkten (RN-44). */
    val withQuick = evening.copy(
        last = option("nadi-shodhana"),
        practiced = true,
        marked = listOf(option("nadi-shodhana"), option("box-4-4-4-4"), stillnessOption),
    )

    /** RN-42 „Muster fehlt“: zuletzt „Abendwelle“ geübt und gelöscht; „Zuletzt“ zeigt die Übung davor. */
    val patternGone = withQuick.copy(lastGone = "Abendwelle")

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

    /** „Wirklich beenden?“ (G4): Beenden hat pausiert und fragt; nach 4 min käme die Übung so ins Logbuch. */
    val askStop = paused.copy(askStop = true, stopLoggedMinutes = 4)

    /** „Wirklich beenden?“ bei einer intensiven Übung: mit dem Schwindel-Satz als Warnzeile. */
    val askStopIntense = askStop.copy(caution = true)

    /** Stille nach dem Atmen (RN-45a). */
    val silence = breathing.copy(stage = Stage.SILENCE, name = resonance.name, afterBreath = true, silenceLeftS = 192L, silenceMinutes = 5)

    /** Nach einem Prozesstod pausiert wieder angeboten (E-9): der Satz unter „Pausiert“. */
    val pausedInterrupted = paused.copy(interrupted = true)

    /** Von einem Telefonat pausiert (E3): der Grund unter „Pausiert“. */
    val pausedCall = paused.copy(pausedForCall = true)

    private val fourSevenEight = BuiltInExercises.all.first { it.id == "4-7-8" }
    private val wimHof = BuiltInExercises.all.first { it.id == "wim-hof" }

    /** „Wo bin ich?“ (RN-19 #1): 4-7-8 hält, Runde 2 von 4, noch gut 1 min, als Nächstes aus. */
    val where = breathing.copy(
        name = fourSevenEight.name,
        exerciseId = fourSevenEight.id,
        phase = PhaseType.HOLD_FULL,
        note = fourSevenEight.buildTimeline()[1].note,
        silenceNext = false,
        where = Position(
            segment = 0,
            phase = fourSevenEight.buildTimeline()[1],
            round = 2,
            roundCount = 4,
            phaseRemainingMs = 4_000L,
            segmentRemainingMs = 70_000L,
            segmentOpen = false,
            remainingMs = 70_000L,
            remainingOpen = false,
            next = Next.Phase(fourSevenEight.buildTimeline()[2]),
            paused = false,
            waiting = false,
        ),
        whereSeq = 1L,
    )

    /** Halten offen (RN-20): Wim Hof wartet in der letzten Runde, danach tief ein. */
    val waiting = wimHof.buildTimeline().let { timeline ->
        val hold = timeline.indexOfFirst { it.type == PhaseType.HOLD_EMPTY }
        breathing.copy(
            name = wimHof.name,
            exerciseId = wimHof.id,
            phase = PhaseType.HOLD_EMPTY,
            note = timeline[hold].note,
            silenceNext = false,
            silenceAllowed = false,
            waiting = true,
            lastRound = true,
            next = Next.Phase(timeline[hold + 1]),
        )
    }

    /** Ton fehlt (RN-43 #1): ein Anruf hat den Ton genommen. */
    val soundLostCall = breathing.copy(
        name = resonance.name,
        exerciseId = resonance.id,
        phase = PhaseType.EXHALE,
        note = resonance.buildTimeline()[1].note,
        soundLoss = SoundLossNotice(SoundLoss.FOCUS, call = true, inSilence = false),
    )

    /** „Wirklich beenden?“ in der Stille, unter 1 min: Sie käme nicht ins Logbuch. */
    val askStopSilence = silence.copy(paused = true, askStop = true)

    val dark = breathing.copy(name = resonance.name, exerciseId = resonance.id, autoCalm = true, dark = true, guidance = guidance.copy(voice = true))

    /** Nachspüren nach „Resonanz-Atmung → Stille“ (RN-5): vorher angespannt, der Gong ist verklungen. */
    val endCalm = AblaufUiState(
        stage = Stage.ENDED,
        name = resonance.name,
        exerciseId = resonance.id,
        end = EndInfo(EndReason.NATURAL, 600_000L, 300_000L, 600_000L, Feeling.CALM_SCALE, null, logged = true, pending = false, gongFaded = true),
        markable = true,
        feelingPrompt = FeelingPrompt.ON,
        moodBefore = MoodBefore.TENSE,
    )

    /** Vorzeitig beendet (RN-45b): „Nach 4 von 10 min beendet“, längster Name, gemerkt. */
    val endEarly = endCalm.copy(
        name = nadi.name,
        exerciseId = nadi.id,
        end = EndInfo(EndReason.USER, 240_000L, 0L, 600_000L, Feeling.CALM_SCALE, null, logged = true, pending = false),
        marked = true,
        moodBefore = null,
    )

    /** Ende einer Übung mit „Nochmal · Anpassen“ (RN-21 #ende): Feueratmung, aktivierende Wörter, ohne Wort von vorher. */
    val endAdjust = endCalm.copy(
        name = "Feueratmung (Kapalabhati)",
        exerciseId = "feueratmung",
        end = EndInfo(EndReason.NATURAL, 225_000L, 0L, 225_000L, Feeling.ACTIVATING_SCALE, null, logged = true, pending = false),
        moodBefore = null,
    )

    /** „Führen mit“ ohne Welle (das Gerät regelt die Stärke nicht), Ton aus, ohne deutsche Sprachausgabe: die Sätze im Blatt. */
    val leadWithout = V3Werk.breathing.copy(
        guidance = V3Werk.breathing.guidance.copy(tone = false, toneMode = SoundMode.OFF, waveSupported = false, wave = false, speechAvailable = false, voice = false),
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

    /** Die Figur im Einatmen, stehend (Szenen sind Standbilder; ob sie sich bewegt, prüft der Bewegungstest). */
    val inhale = PhaseAnchor.standing(0.6f, PhaseType.INHALE, cycle = 0.15f)

    /** Die Form, wie die App sie im Zustand zeigt: in der Stille flach (RN-45a), sonst im Einatmen (Pause: eingefroren). */
    fun formFor(state: AblaufUiState): PhaseAnchor = if (state.stage == Stage.SILENCE) PhaseAnchor.standing(0f, still = true) else inhale

    /** Nachfrage bei laufender Übung (RN-22 #konflikt): Resonanz-Atmung läuft seit 4 min, Box-Atmung soll beginnen. */
    val conflict = withQuick.copy(
        last = option("box-4-4-4-4"),
        live = LiveKind.BREATH,
        conflict = ConflictAsk(running = resonance.name, next = "Box-Atmung", loggedMinutes = 4),
    )

    /** Zu Ende, minimiert (RN-22 #4): Die Leiste bietet Nachspüren an. */
    val endedMini = endCalm

    /**
     * Einstellungen wie RN-11 (Prototyp-Daten): Dauerton als Welle, Stimme Thorsten, Knöpfe ausblenden und Nachklang an,
     * Zahlen und Ring aus, „Danach in die Stille“ an, 33 Einträge im Logbuch.
     */
    val settings = EinstellungenUiState(
        cues = CueSettings(soundMode = SoundMode.CONTINUOUS, hapticWave = true),
        display = SessionDisplay(showNextPhase = false, showProgress = false, showSeconds = false, silenceAfter = true),
        showSafety = false,
        logCount = 33,
        voiceName = "Thorsten",
    )

    /** RN-42: Einstellungsdatei beschädigt und zurückgesetzt; dunkel an, aber nichts führt (der Hinweis steht darunter). */
    val settingsReset = EinstellungenUiState(resetPending = true, dark = true, cues = CueSettings(soundMode = SoundMode.OFF, haptics = false), logCount = 1)

    /** RN-42: keine deutsche Sprachausgabe auf dem Gerät, Stimme trotzdem gewählt; leeres Logbuch (keine Zeile „Logbuch leeren …“). */
    val settingsNoSpeech = settings.copy(speechAvailable = false, voiceName = null, cues = settings.cues.copy(speakPhases = true), logCount = 0)

    /** Atmen mit den Zahlen von 2.11 (RN-11 „Was siehst du beim Atmen?“): Sekunden, „Als Nächstes“, Ring über die Übung. */
    val breathingNumbers = breathing.copy(
        showSeconds = true,
        phaseSecondsLeft = 4,
        showNext = true,
        upcoming = Next.Phase(nadi.buildTimeline()[1]),
        showProgress = true,
        breathProgress = 0.35f,
    )

    val settingsActions = EinstellungenActions(
        onBack = {},
        onForm = {},
        onDark = {},
        onHaptics = {},
        onTone = {},
        onVoice = {},
        onSoundMode = {},
        onTransition = {},
        onVolume = {},
        onHapticWave = {},
        onGongLong = {},
        onPreviewTone = {},
        onPreviewGong = {},
        onStopPreview = {},
    )
}

@Composable
internal fun V3RaumScene(state: RaumUiState, minimized: Boolean = false, notificationOffer: Boolean = false) {
    AtemraumTheme {
        RaumScreen(
            state = if (minimized) state.copy(live = LiveKind.BREATH) else state,
            actions = V3Raum.actions,
            liveForm = if (minimized) ({ V3Raum.inhale }) else null,
            miniBar = { if (minimized) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            notificationOffer = notificationOffer,
        )
        // Die Fragen zeichnet in der App die Schale über allen Seiten (AtemraumApp); hier die Szene selbst.
        RaumQuestions(state, V3Raum.actions)
    }
}

/**
 * Gegenprobe für `LASCHE-FREI` ([ScreenshotTest.gegenprobe]): ein Text unten im Inhalt des Raums ([RAUM_CONTENT_TAG]),
 * [gapDp] über einer Fläche mit der Kennung der Lasche ([RAUM_TAB_TAG]) – kein echter Raum, nur der Aufbau, den das Gate misst.
 */
@Composable
internal fun TabProbe(gapDp: Int) {
    AtemraumTheme {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxWidth().testTag(RAUM_CONTENT_TAG), verticalArrangement = Arrangement.Bottom) {
                Text("Wie ist dir gerade?")
            }
            Spacer(Modifier.height(gapDp.dp))
            Box(Modifier.fillMaxWidth().height(TAB_PROBE_HEIGHT_DP.dp).testTag(RAUM_TAB_TAG))
        }
    }
}

private const val TAB_PROBE_HEIGHT_DP = 64

@Composable
internal fun V3MehrScene() {
    AtemraumTheme {
        RaumScreen(V3Raum.evening, V3Raum.actions, liveForm = null, miniBar = {})
        MehrSheet(onDismiss = {}, onOpen = {})
    }
}

/** Raum mit der Mini-Leiste einer minimiert zu Ende gegangenen Übung (RN-22 #4). */
@Composable
internal fun V3RaumEndedScene() {
    AtemraumTheme {
        RaumScreen(
            state = V3Raum.withQuick,
            actions = V3Raum.actions,
            liveForm = null,
            miniBar = { MiniFlowBar(V3Raum.endedMini, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
        )
    }
}

/** Einstellungen (RN-11) im Zustand [state]; mit [initial] offen „Ton und Welle“ (RN-50) bzw. „Logbuch leeren?“ (RN-57). */
@Composable
internal fun V3SettingsScene(state: EinstellungenUiState = V3Raum.settings, initial: EinstellungenInitial = EinstellungenInitial()) {
    AtemraumTheme {
        EinstellungenScreen(
            state = state,
            actions = V3Raum.settingsActions,
            fromMore = true,
            version = "3.0.0",
            miniBar = {},
            initial = initial,
        )
    }
}

/** Unterseite der Einstellungen „Beim Atmen“ bzw. „In der Stille“ (Entscheid 2026-12-05) im Zustand [state]. */
@Composable
internal fun V3SettingsTeilScene(teil: EinstellungenTeil, state: EinstellungenUiState = V3Raum.settings) {
    AtemraumTheme {
        EinstellungenTeilScreen(teil = teil, state = state, actions = V3Raum.settingsActions, miniBar = {})
    }
}

/** Vollbild im Zustand [state]; die Figur steht nach [anchor] (ab Werk wie die App ihn im Zustand zeigt, [V3Raum.formFor]). */
@Composable
internal fun V3FlowScene(state: AblaufUiState, anchor: PhaseAnchor = V3Raum.formFor(state)) {
    AtemraumTheme {
        AblaufOverlay(state = state, anchor = { anchor }, announcement = null, actions = V3Raum.flowActions)
    }
}

/**
 * Einführung „Erst zeigen“ (Eigentümer 2026-12-09) der Übung [exerciseId], die Uhr fest bei [atMs] ms; nach dem Atemzug mit „Mitatmen“
 * und „Noch einmal zeigen“. Ohne Ton (die Szene hört niemand).
 */
@Composable
internal fun V3EinfuehrungScene(exerciseId: String, atMs: Long, style: BreathFormStyle = BreathFormStyle.EMBER_WAVE) {
    val exercise = BuiltInExercises.all.first { it.id == exerciseId }
    AtemraumTheme {
        Einfuehrung(
            name = plainName(exercise.name, exercise.id),
            demo = exercise.demo!!,
            style = style,
            cues = CueSettings(),
            voiced = false,
            actions = EinfuehrungActions(onBreathe = {}, onClose = {}),
            frozenAtMs = atMs,
            soundOutput = { SilentPreviewSound },
        )
    }
}

/**
 * Prüfstand der Atemfigur (nur Debug-Build, Eigentümer 2026-12-05 „nicht erklärend und total überladen“): das Blatt mit den Reglern
 * von [figure], mit [unfolded] auch „Weitere Vergleiche“ und „Technik“ – so laufen alle seine Texte durch die Gates.
 */
@Composable
internal fun V3PruefstandScene(figure: BreathFormStyle, unfolded: Boolean = false) {
    AtemraumTheme {
        SessionBenchSheet(BenchState(figure, Trial.RESONANZ, SessionLook(), DarkGuide()), {}, {}, {}, {}, {}, unfolded = unfolded)
    }
}

/**
 * Szenen „ab Werk“ (Paket 3, Bericht zum Test am S24 §4.4): je Zustand eine, gebaut aus den echten Vorgaben – Anzeige über
 * [shownWith] wie im ViewModel ([SessionDisplay], [MeditationDisplay]), Führung aus [CueSettings] (eine Stimme spricht ab Werk
 * nicht). Vorher zeigten die Szenen eigene Werte (`showProgress` aus, die App ab Werk an): Den Ring auf der Figur sah keine.
 * Die Figur steht mitten in ihrer Phase, damit Halten (Glimmen) und Nachatmen ihre Gestalt zeigen.
 */
internal object V3Werk {
    private val cue = CueSettings()
    private val guidance = Guidance(
        haptics = cue.haptics,
        wave = cue.hapticWave,
        tone = cue.soundMode != SoundMode.OFF,
        voice = cue.speakPhases,
        gongEnds = true,
        gongEveryMin = null,
    )

    private fun werk(state: AblaufUiState): AblaufUiState = state.copy(guidance = guidance).shownWith(SessionDisplay(), MeditationDisplay())

    private fun exercise(id: String) = BuiltInExercises.all.first { it.id == id }

    private fun breathOf(id: String, index: Int): AblaufUiState {
        val exercise = exercise(id)
        val timeline = exercise.buildTimeline()
        val phase = timeline[index]
        return werk(
            AblaufUiState(
                stage = Stage.BREATH,
                name = exercise.name,
                exerciseId = exercise.id,
                phase = phase.type,
                phaseLabel = phase.label,
                note = phase.note,
                wording = phaseWording(timeline, index),
                silenceAllowed = exercise.silenceAfterAllowed,
                minutesLeft = 4,
                rhythm = exercise.breathRhythm(),
            ),
        )
    }

    /** Atmen: Resonanz-Atmung, Einatmen. */
    val breathing = breathOf("resonanz", 0)

    /** Ruhe-Ansicht nach 5 s (ab Werk an). */
    val calm = breathing

    /** Pause nach gut 2 min. */
    val paused = breathing.copy(paused = true, elapsedMs = 130_000L, plannedMs = 300_000L, next = Next.Phase(exercise("resonanz").buildTimeline()[1])).let(::werk)

    /** „Wirklich beenden?“ aus der Pause. */
    val askStop = paused.copy(askStop = true, stopLoggedMinutes = 2)

    /** Box-Atmung hält voll. */
    val hold = breathOf("box-4-4-4-4", 1)

    /** Einatmen, gut ein Drittel vorbei. */
    val breathingAnchor = PhaseAnchor(PhaseType.INHALE, 0f, 1f, durationMs = 5_500L, elapsedMs = 2_000L)

    /** Halten voll, halb vorbei: Die Scheibe ist voll und steht auf dem Gipfel ihres Glimmens. */
    val holdAnchor = PhaseAnchor(PhaseType.HOLD_FULL, 1f, 1f, durationMs = 4_000L, elapsedMs = 2_000L)
}
