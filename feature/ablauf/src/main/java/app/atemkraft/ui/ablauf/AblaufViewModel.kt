package app.atemkraft.ui.ablauf

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.playback.engine.EndReason
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.Next
import app.atemkraft.playback.engine.Position
import app.atemkraft.playback.engine.RunNotes
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SessionEngine
import app.atemkraft.playback.engine.SessionPlan
import app.atemkraft.playback.engine.SessionPlanFactory
import app.atemkraft.playback.engine.positionOf
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Zustand des Ablaufs, grob (ohne den Füllstand der Form, der je Bild wechselt: [AblaufViewModel.form]). */
enum class Stage { HIDDEN, COUNTDOWN, BREATH, SILENCE, ENDED }

/** Was am Ende steht (RN-5, RN-45b, RN-21): Grund, Zeiten aus dem Logbuch, die Antwortreihe und die Antwort. */
@Immutable
data class EndInfo(
    val reason: EndReason,
    val breathMs: Long,
    val silenceMs: Long,
    val plannedBreathMs: Long?,
    val options: List<Feeling>,
    val answer: Feeling?,
    val logged: Boolean,
    val pending: Boolean,
)

/** Die Führung, wie sie die Statuszeile zeigt: Vibration, Ton, Stimme (Atmen) bzw. Gong und Stimme (Stille). */
@Immutable
data class Guidance(
    val haptics: Boolean,
    val wave: Boolean,
    val tone: Boolean,
    val voice: Boolean,
    val gongEnds: Boolean,
    val gongEveryMin: Int?,
)

/**
 * Zustand des Vollbilds und der Mini-Leiste (Tafeln RN-45, RN-22). Atmen: [phase], [phaseLabel] und
 * [note] der laufenden Phase, [silenceNext] („danach Stille“); Pause: [elapsedMs] von [plannedMs]
 * und [next]; Stille: [silenceLeftS] bzw. offen [silenceOpen]; [minutesLeft] für die Mini-Leiste;
 * Ende: [end]. [where] ist die Zeile „Wo bin ich?“, solange sie steht.
 */
@Immutable
data class AblaufUiState(
    val stage: Stage = Stage.HIDDEN,
    val name: String = "",
    val exerciseId: String? = null,
    val silenceOnly: Boolean = false,
    val afterBreath: Boolean = false,
    val countdown: Int = 0,
    val phase: PhaseType? = null,
    val phaseLabel: String? = null,
    val note: String? = null,
    val silenceNext: Boolean = false,
    val silenceNextMinutes: Int = 0,
    val silenceAllowed: Boolean = false,
    val paused: Boolean = false,
    val waiting: Boolean = false,
    val muted: Boolean = false,
    val elapsedMs: Long = 0L,
    val plannedMs: Long? = null,
    val next: Next? = null,
    val silenceLeftS: Long = 0L,
    val silenceOpen: Boolean = false,
    val silenceMinutes: Int? = null,
    val minutesLeft: Int = 0,
    val guidance: Guidance = Guidance(haptics = true, wave = false, tone = true, voice = false, gongEnds = true, gongEveryMin = null),
    val end: EndInfo? = null,
    val markable: Boolean = false,
    val marked: Boolean = false,
    val feelingPrompt: FeelingPrompt = FeelingPrompt.OFF,
    val moodBefore: MoodBefore? = null,
    val where: Position? = null,
    val formStyle: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
)

/**
 * Eine Ansage der einen Live-Region (RN-45 „Von außen, mit TalkBack“): [stage] und, beim Atmen, die
 * Phase. [seq] zählt, damit dieselbe Ansage zweimal hintereinander erkennbar bleibt.
 */
@Immutable
data class Announcement(val seq: Long, val stage: Stage, val phase: PhaseType?, val label: String?, val paused: Boolean)

/**
 * ViewModel des Ablaufs (adr-nachtrag §3): liest nur den Zustand des Kerns ([SessionEngine.state]) und
 * leitet daraus Vollbild, Mini-Leiste und Ansage ab; Befehle gehen an den Kern. Den Plan merkt es sich
 * beim Start, weil der Ende-Zustand ihn nicht mehr trägt (Name, geplante Dauer, Stille danach).
 *
 * Die Live-Region ist gedrosselt ([LiveRegionThrottle]): ein Zustandswechsel (Countdown, Atmen, Pause,
 * Stille, Ende) wird immer angesagt, ein Phasenwechsel höchstens alle 2 s und nie, solange die Stimme
 * die Phasen ansagt (KL-13).
 */
class AblaufViewModel(
    private val engine: SessionEngine,
    private val notes: RunNotes,
    private val settings: SettingsRepository,
    private val exercises: ExerciseRepository,
    private val nowMs: () -> Long,
) : ViewModel() {

    private var plan: SessionPlan? = null
    private val cues: StateFlow<CueSettings> = settings.cueSettings.stateIn(viewModelScope, SharingStarted.Eagerly, CueSettings())
    private val stillness: StateFlow<MeditationConfig> = settings.meditationSettings.stateIn(viewModelScope, SharingStarted.Eagerly, MeditationConfig())
    private val where = MutableStateFlow<Position?>(null)
    private var whereJob: Job? = null
    private val throttle = LiveRegionThrottle(MIN_GAP_MS)
    private var seq = 0L

    private val _announcement = MutableStateFlow<Announcement?>(null)

    /** Die eine Live-Region; null bis zur ersten Ansage. */
    val announcement: StateFlow<Announcement?> = _announcement.asStateFlow()

    /** Schon einmal nach der Benachrichtigung gefragt (wie 2.11, einmal nach der ersten Sitzung)? Bis geladen: ja. */
    val notificationAsked: StateFlow<Boolean> = settings.notificationAsked.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    /** Füllstand der Form, je Bild aus dem Kern (Raum und Mini-Leiste lesen ihn als Lambda). */
    val form: StateFlow<BreathFormState> = engine.state.map(::formOf).stateIn(viewModelScope, SharingStarted.Eagerly, BreathFormState(fraction = 0f))

    val state: StateFlow<AblaufUiState> = combine(
        engine.state.map(::coarse).distinctUntilChanged(),
        combine(cues, stillness) { c, s -> c to s },
        combine(settings.markedExercises, settings.feelingPrompt) { m, f -> m to f },
        notes.moodBefore,
        where,
    ) { base, (cue, still), (marked, prompt), mood, position ->
        val id = base.exerciseId ?: if (base.silenceOnly) ExerciseIds.MEDITATION else null
        base.copy(
            guidance = guidanceOf(cue, base),
            silenceNextMinutes = SessionPlanFactory.stillnessMinutes(still),
            markable = id != null && exercises.isMarkable(id),
            marked = id != null && id in marked,
            feelingPrompt = prompt,
            moodBefore = mood,
            where = position.takeIf { base.stage == Stage.BREATH || base.stage == Stage.SILENCE },
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AblaufUiState())

    init {
        viewModelScope.launch { state.collect(::announce) }
    }

    fun togglePause() {
        val s = engine.state.value as? EngineState.Active ?: return
        if (s.paused) engine.resume() else engine.pause()
    }

    /** Countdown: „Tippen beginnt sofort“ (RN-18). */
    fun skipCountdown() = engine.skipCountdown()

    /** Offenes Halten: weiter (RN-20 folgt ganz in Paket P4). */
    fun continueOpen() = engine.continueOpenPhase()

    /** Beenden (immer erreichbar), im Countdown Abbrechen ohne Eintrag, am Ende „Zurück in den Raum“. */
    fun stop() = engine.stop()

    /** „Nochmal“: der ganze Plan von vorn (E-6), ohne das Wort von vorher. */
    fun again() = notes.again(engine)

    fun toggleMute() = engine.toggleMute()

    /** Schalter „Danach in die Stille“ in der Pause (RN-45c): eigene Begleitung, Dauer aus der Stille-Wahl (KL-3). */
    fun setSilenceAfter(on: Boolean) {
        engine.setSilenceTail(if (on) SessionPlanFactory.silenceAfterBreath(SessionPlanFactory.stillnessMinutes(stillness.value)) else null)
    }

    /** „In die Stille“ (Kachel und Wischen): das Atmen endet nach der Logbuch-Regel, die Stille beginnt (Regel 12). */
    fun toSilence() {
        engine.toSilence(SessionPlanFactory.silenceAfterBreath(SessionPlanFactory.stillnessMinutes(stillness.value)))
    }

    /** „Wo bin ich?“: die Zeile steht einige Sekunden und wird einmal angesagt. */
    fun whereAmI() {
        val position = positionOf(engine.state.value) ?: return
        where.value = position
        whereJob?.cancel()
        whereJob = viewModelScope.launch {
            delay(WHERE_SHOWN_MS)
            where.value = null
        }
    }

    /** Antwort am Ende (Regel 8); beim ersten Anbieten gilt die Frage danach als angeboten (wie 2.11). */
    fun answer(feeling: Feeling) {
        engine.answerFeeling(feeling)
        if (state.value.feelingPrompt == FeelingPrompt.UNSET) viewModelScope.launch { settings.feelingOffered() }
    }

    /** ◉ „Tut mir gut“ am Ende wie 2.11 (eingebaute Übungen, gespeicherte Muster, die Stille). */
    fun setMarked(marked: Boolean) {
        val s = state.value
        val id = s.exerciseId ?: if (s.silenceOnly) ExerciseIds.MEDITATION else return
        viewModelScope.launch { settings.setExerciseMarked(id, marked) }
    }

    fun markNotificationAsked() {
        viewModelScope.launch { settings.setNotificationAsked() }
    }

    private fun coarse(s: EngineState): AblaufUiState {
        when (s) {
            is EngineState.Preparing -> plan = s.plan
            is EngineState.Active -> plan = s.plan
            else -> Unit
        }
        val p = plan
        val breath = p?.segments?.firstOrNull() as? Segment.Breath
        val base = AblaufUiState(
            name = breath?.name.orEmpty(),
            exerciseId = breath?.exerciseId,
            silenceOnly = breath == null,
        )
        return when (s) {
            EngineState.Idle -> AblaufUiState()

            is EngineState.Preparing -> base.copy(
                stage = Stage.COUNTDOWN,
                countdown = s.secondsLeft,
                phase = breath?.timeline?.firstOrNull()?.type,
                note = breath?.timeline?.firstOrNull()?.note,
                silenceNext = s.plan.segments.getOrNull(1) is Segment.Silence,
                silenceMinutes = (s.plan.segments.firstOrNull() as? Segment.Silence)?.durationMs?.let { (it / MINUTE_MS).toInt() },
                silenceOpen = (s.plan.segments.firstOrNull() as? Segment.Silence)?.durationMs == null && breath == null,
            )

            is EngineState.Active -> active(s, base, breath)

            is EngineState.Finishing -> base.copy(stage = Stage.ENDED, end = EndInfo(s.reason, 0L, 0L, null, emptyList(), null, logged = false, pending = true))

            is EngineState.Finished -> base.copy(
                stage = Stage.ENDED,
                end = EndInfo(
                    reason = s.reason,
                    breathMs = (s.activeMs - s.silenceMs).coerceAtLeast(0L),
                    silenceMs = s.silenceMs,
                    plannedBreathMs = breath?.let { b -> b.timeline.takeIf { t -> t.all { it.duration is PhaseDuration.Fixed } }?.sumOf { (it.duration as PhaseDuration.Fixed).millis } },
                    options = s.feelingOptions,
                    answer = s.answer?.feeling,
                    logged = s.logId != null,
                    pending = false,
                ),
            )
        }
    }

    private fun active(s: EngineState.Active, base: AblaufUiState, breath: Segment.Breath?): AblaufUiState {
        val position = positionOf(s)
        val minutesLeft = position?.let { ((it.remainingMs + MINUTE_MS - 1) / MINUTE_MS).toInt() } ?: 0
        return when (val seg = s.current) {
            is Segment.Breath -> {
                val total = seg.timeline.takeIf { t -> t.all { it.duration is PhaseDuration.Fixed } }?.sumOf { (it.duration as PhaseDuration.Fixed).millis }
                val remaining = position?.segmentRemainingMs ?: 0L
                base.copy(
                    stage = Stage.BREATH,
                    phase = s.phase?.type,
                    phaseLabel = s.phase?.label,
                    note = s.phase?.note,
                    silenceNext = s.plan.segments.getOrNull(s.segment + 1) is Segment.Silence,
                    silenceAllowed = breath?.let { b -> BuiltInExercises.all.firstOrNull { it.id == b.exerciseId }?.silenceAfterAllowed ?: true } ?: false,
                    paused = s.paused,
                    waiting = s.waiting,
                    muted = s.muted,
                    // Zeit nur in der Pause, sekundengenau; sonst stünde hier ein Wert, der jedes Bild wechselt.
                    elapsedMs = if (s.paused && total != null) ((total - remaining) / SECOND_MS) * SECOND_MS else 0L,
                    plannedMs = total,
                    next = if (s.paused) position?.next else null,
                    minutesLeft = minutesLeft,
                )
            }

            is Segment.Silence -> base.copy(
                stage = Stage.SILENCE,
                afterBreath = breath != null,
                paused = s.paused,
                muted = s.muted,
                silenceLeftS = if (seg.durationMs != null) (s.remainingMs + SECOND_MS - 1) / SECOND_MS else s.elapsedMs / SECOND_MS,
                silenceOpen = seg.durationMs == null,
                silenceMinutes = seg.durationMs?.let { (it / MINUTE_MS).toInt() },
                minutesLeft = minutesLeft,
            )
        }
    }

    private fun guidanceOf(cue: CueSettings, s: AblaufUiState): Guidance {
        val silence = (plan?.segments?.getOrNull(if (s.stage == Stage.SILENCE && !s.silenceOnly) 1 else 0) as? Segment.Silence)
        return Guidance(
            haptics = cue.haptics,
            wave = cue.hapticWave,
            tone = cue.soundMode != SoundMode.OFF,
            voice = if (s.stage == Stage.SILENCE) silence?.speech?.isNotEmpty() == true else cue.speakPhases,
            gongEnds = silence?.startGong ?: true,
            gongEveryMin = silence?.gongEveryMs?.let { (it / MINUTE_MS).toInt() },
        )
    }

    private fun formOf(s: EngineState): BreathFormState = when (s) {
        is EngineState.Preparing -> {
            val first = (s.plan.segments.firstOrNull() as? Segment.Breath)?.timeline?.firstOrNull()
            BreathFormState(fraction = first?.circle?.from ?: 0f, phase = first?.type, still = first == null)
        }

        is EngineState.Active -> {
            val phase = s.phase
            if (s.current is Segment.Silence || phase == null) {
                BreathFormState(fraction = 0f, still = s.current is Segment.Silence)
            } else {
                val total = (phase.duration as? PhaseDuration.Fixed)?.millis ?: 0L
                val progress = if (total > 0L) ((total - s.remainingMs).toFloat() / total).coerceIn(0f, 1f) else 0f
                BreathFormState(
                    fraction = phase.circle.from + (phase.circle.to - phase.circle.from) * progress,
                    phase = phase.type,
                    cycleProgress = s.progress,
                )
            }
        }

        else -> BreathFormState(fraction = 0f)
    }

    /** Eine Live-Region je Zustandswechsel; Phasen gedrosselt und still, wenn die Stimme spricht. */
    private fun announce(s: AblaufUiState) {
        if (s.stage == Stage.HIDDEN) {
            throttle.reset()
            return
        }
        val key = Announcement(0L, s.stage, if (s.stage == Stage.BREATH && !s.paused) s.phase else null, s.phaseLabel, s.paused)
        val last = _announcement.value
        val stageChanged = last == null || last.stage != key.stage || last.paused != key.paused
        val phaseChanged = !stageChanged && (last?.phase != key.phase || last?.label != key.label)
        if (!stageChanged && !phaseChanged) return
        val voiceSpeaks = s.guidance.voice && s.guidance.tone && s.stage == Stage.BREATH
        if (throttle.offer(nowMs(), important = stageChanged, quiet = phaseChanged && voiceSpeaks)) {
            _announcement.value = key.copy(seq = ++seq)
        }
    }

    private companion object {
        const val MINUTE_MS = 60_000L
        const val SECOND_MS = 1_000L
        const val MIN_GAP_MS = 2_000L
        const val WHERE_SHOWN_MS = 4_000L
    }
}

/**
 * Drossel der einen Live-Region (RN-45, KL-13): Wichtiges (ein Zustandswechsel) kommt immer durch,
 * eine Phase höchstens alle [minGapMs] und nie, wenn sie [quiet] ist (die Stimme sagt sie schon an).
 */
class LiveRegionThrottle(private val minGapMs: Long) {
    private var lastAt: Long? = null

    /** true, wenn jetzt angesagt werden darf; merkt sich dann den Zeitpunkt. */
    fun offer(nowMs: Long, important: Boolean, quiet: Boolean): Boolean {
        val previous = lastAt
        val allowed = important || (!quiet && (previous == null || nowMs - previous >= minGapMs))
        if (allowed) lastAt = nowMs
        return allowed
    }

    fun reset() {
        lastAt = null
    }
}
