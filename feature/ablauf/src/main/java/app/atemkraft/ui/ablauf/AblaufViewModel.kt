package app.atemkraft.ui.ablauf

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.MeditationDisplay
import app.atemkraft.data.SessionDisplay
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.ANNOUNCE_FADE_MS
import app.atemkraft.domain.ANNOUNCE_MS
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.aims
import app.atemkraft.domain.announcedAgo
import app.atemkraft.domain.announcesChange
import app.atemkraft.domain.cycleAt
import app.atemkraft.domain.levelAt
import app.atemkraft.domain.plainName
import app.atemkraft.domain.stepIndexIn
import app.atemkraft.playback.SoundPreview
import app.atemkraft.playback.breath
import app.atemkraft.playback.engine.EndReason
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.GongKind
import app.atemkraft.playback.engine.Next
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.Position
import app.atemkraft.playback.engine.Recovery
import app.atemkraft.playback.engine.RunNotes
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SessionEngine
import app.atemkraft.playback.engine.SessionPlan
import app.atemkraft.playback.engine.SessionPlanFactory
import app.atemkraft.playback.engine.SilenceGuide
import app.atemkraft.playback.engine.UNDO_WINDOW_MS
import app.atemkraft.playback.engine.UndoKind
import app.atemkraft.playback.engine.UndoOffer
import app.atemkraft.playback.engine.adapter.SoundLossNotice
import app.atemkraft.playback.engine.darkAllowed
import app.atemkraft.playback.engine.keepsScreenOn
import app.atemkraft.playback.engine.positionOf
import app.atemkraft.playback.engine.silenceInfoOf
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import app.atemkraft.ui.theme.v3.AtemMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Zustand des Ablaufs, grob (ohne den Füllstand der Form, den die Figur je Bild aus [AblaufViewModel.anchor] rechnet). */
enum class Stage { HIDDEN, COUNTDOWN, BREATH, SILENCE, ENDED }

/**
 * Was am Ende steht (RN-5, RN-45b, RN-21): Grund, Zeiten aus dem Logbuch, die Antwortreihe und die
 * Antwort; [gongFaded]: Die Stille endete mit ihrem Gong („Der Gong ist verklungen.“, RN-5).
 */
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
    val gongFaded: Boolean = false,
)

/**
 * Die Führung: beim Atmen das Blatt „Führen mit“ (G6, seit 2026-12-05 hinter ∿ „Führen“) – [haptics] Vibration an, [wave] sie
 * folgt als Welle (das Gerät kann es), [tone] Töne an und nicht stumm, [voice] die Stimme spricht wirklich (an und auf dem Gerät
 * da) –, in der Stille die Statuszeile Gong und Stimme. [canVibrate]: Das Gerät hat einen Vibrationsmotor (sonst fehlt der Schalter).
 * Für das Blatt dieselben Werte wie die Einstellungen: [toneMode] die gespeicherte Art des Tons, [waveWanted] die gespeicherte Art
 * der Vibration, [waveSupported] ob das Gerät die Welle kann, [speechAvailable] ob eine Stimme spricht, [voiceName] die gewählte
 * geladene Stimme (null = die des Geräts).
 */
@Immutable
data class Guidance(
    val haptics: Boolean,
    val wave: Boolean,
    val tone: Boolean,
    val voice: Boolean,
    val gongEnds: Boolean,
    val gongEveryMin: Int?,
    val gongStartOnly: Boolean = false,
    val canVibrate: Boolean = true,
    val toneMode: SoundMode = if (tone) SoundMode.CUES else SoundMode.OFF,
    val waveWanted: Boolean = wave,
    val waveSupported: Boolean = true,
    val speechAvailable: Boolean = true,
    val voiceName: String? = null,
)

/**
 * Zustand des Vollbilds und der Mini-Leiste (Tafeln RN-45, RN-22). Atmen: [phase], [phaseLabel] und
 * [note] der laufenden Phase, ihre Länge [phaseMs] (null = offen), [wording] wie die Mitte sie nennt (kurze Phasen gebündelt,
 * Eigentümer 2026-12-05; auch für die Drossel der Ansage; ohne Angabe die Phase selbst), [silenceNext] („danach Stille“); Pause: [elapsedMs] von [plannedMs]
 * und [next]; Stille: [silenceLeftS] bzw. offen [silenceOpen]; [minutesLeft] für die Mini-Leiste;
 * Ende: [end]. [where] ist die Zeile „Wo bin ich?“, solange sie steht ([whereSeq] zählt jede Frage,
 * damit die Stimme sie einmal spricht). Offenes Halten (RN-20): [waiting], [lastRound] und [next].
 * Tonverlust (RN-43): [soundLoss]; [voiceLoading] „Stimme lädt noch“. Ruhe und dunkel (RN-19):
 * [autoCalm] („Knöpfe ausblenden“), [dark] („Beim Atmen dunkel“ an und mindestens ein Kanal führt).
 * Nachklang (RN-21 #1): [afterglow], solange die Form nach dem Ende noch ausatmet.
 *
 * Stille (RN-25, aus `silenceInfoOf`): [origin] des Plans (eingerichtete Stille oder Übung), [silenceGuide]
 * mit [spoken] von [speechCount] („Body-Scan · 7 von 15“), [nextGongS] bis zum nächsten Intervall-Gong,
 * [endGong] („· Gong am Ende“), [sleepEnding] („Zum Einschlafen“), [silenceElapsedS] seit Beginn;
 * [showTime] „Zeit in der Stille“ (`med_show_time`), [showSilenceProgress] „Fortschritt“ (`med_show_progress`, in 2.11
 * „als Ring“; seit 3.0 eine Linie unter der Form) mit [silenceProgress] (vorbei 0…1, null bei ∞). [whereSinceMs]: Zeit der Stille, als „Wo bin
 * ich?“ gefragt wurde. [keepScreenOn]: Der Bildschirm bleibt an (nicht in der Pause, nicht in einer
 * Stille „Zum Einschlafen“, `EngineState.keepsScreenOn`). [endAwake]: Am Ende (Nachklang, Nachspüren) bleibt er noch
 * höchstens 90 s ab dem Ende an – die Schale nur im Vollbild –, nicht nach einer Stille „Zum Einschlafen“.
 *
 * Beim Atmen (RN-11 „Was siehst du beim Atmen?“, Schlüssel von 2.11; ab Werk aus, wer 2.11 hatte, behält seine Werte –
 * Entscheidung 2026-12-02): [showSeconds]
 * mit [phaseSecondsLeft] (Rest der Phase, ganze Sekunden, nur feste Phasen), [showNext] mit [upcoming] (die nächste
 * Phase), [showProgress] mit [breathProgress] (vorbei 0…1 über die ganze Übung, sekundengenau, als Haarlinie unter der
 * Bühne; null bei offenem Halten).
 * Die Werte stehen nur, wenn ihr Schalter an ist – sonst wechselt der Zustand nicht jede Sekunde.
 *
 * Beenden mit Netz (Entscheidung 2026-12-02): [askStop] – „Beenden“ hat pausiert und fragt „Wirklich beenden?“;
 * [stopLoggedMinutes] die Minuten, mit denen der Lauf so ins Logbuch käme (null = unter 1 min, wie die Nachfrage im Raum).
 * [voiceHint]: „Stimme“ wurde angetippt, aber auf dem Gerät spricht keine – der ehrliche Satz mit dem Weg zu „Stimmen“ (G6).
 *
 * Rückweg (Entscheidung 2026-12-02): [undo] – „In die Stille“ bzw. „Von vorne“ lässt sich noch zurücknehmen (die leise Zeile
 * „Zurück zum Atmen“ bzw. „Zurück zur vorigen Stelle“). [interrupted]: Der Lauf wurde nach einem Prozesstod pausiert wieder
 * angeboten (E-9), bis „Weiter“. [pausedForCall]: Ein Telefonat hat pausiert (Vorschlag E3); der Satz unter „Pausiert“ sagt es.
 *
 * [caution]: Die Übung gilt, so wie sie läuft, als intensiv (auch erst durch die Anpassung, SI-06); „Wirklich beenden?“ nennt dann
 * den Satz zum Schwindel (SI-05).
 *
 * [firstLead]: Countdown der ersten Sitzung (das Logbuch ist leer; ON-2, erste Sitzung nach Empfehlung): Ein Satz sagt, dass Ton bzw. Vibration führen
 * – wer im Bett oder im Büro beginnt, wird sonst vom Ton überrascht oder weiß nicht, dass es ihn gibt. Kein gespeicherter Wert.
 */
@Immutable
data class AblaufUiState(
    val stage: Stage = Stage.HIDDEN,
    val name: String = "",
    val exerciseId: String? = null,
    val caution: Boolean = false,
    val silenceOnly: Boolean = false,
    val afterBreath: Boolean = false,
    val countdown: Int = 0,
    val phase: PhaseType? = null,
    val phaseLabel: String? = null,
    val phaseMs: Long? = null,
    val note: String? = null,
    val wording: PhaseWording = PhaseWording(type = phase, label = phaseLabel, note = note, wordMs = phaseMs),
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
    val whereSeq: Long = 0L,
    val lastRound: Boolean = false,
    val soundLoss: SoundLossNotice? = null,
    val voiceLoading: Boolean = false,
    val autoCalm: Boolean = false,
    val dark: Boolean = false,
    val afterglow: Boolean = false,
    val rhythm: BreathRhythm? = null,
    val formStyle: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
    val origin: PlanOrigin = PlanOrigin.EXERCISE,
    val silenceGuide: SilenceGuide = SilenceGuide.NONE,
    val spoken: Int = 0,
    val speechCount: Int = 0,
    val nextGongS: Long? = null,
    val endGong: Boolean = false,
    val sleepEnding: Boolean = false,
    val silenceElapsedS: Long = 0L,
    val showTime: Boolean = true,
    val showSilenceProgress: Boolean = true,
    val silenceProgress: Float? = null,
    val whereSinceMs: Long? = null,
    val keepScreenOn: Boolean = false,
    val endAwake: Boolean = false,
    val showSeconds: Boolean = false,
    val phaseSecondsLeft: Int? = null,
    val showNext: Boolean = false,
    val upcoming: Next? = null,
    val showProgress: Boolean = false,
    val breathProgress: Float? = null,
    val askStop: Boolean = false,
    val stopLoggedMinutes: Int? = null,
    val voiceHint: Boolean = false,
    val undo: UndoOffer? = null,
    val interrupted: Boolean = false,
    val pausedForCall: Boolean = false,
    val deviceQuiet: Boolean = false,
    val firstLead: Boolean = false,
) {
    /** Die Stille gehört zur eingerichteten Stille (RN-23), auch nach „Vorher atmen“; nicht die feste Stille nach einer Übung (KL-3). */
    val ownStillness: Boolean get() = silenceOnly || origin == PlanOrigin.STILLNESS
}

/**
 * Was die Einstellungen am Vollbild zeigen – eine Stelle für das ViewModel und die Szenen „ab Werk“ (Bericht zum Test am S24, §4.4:
 * die Szenen zeigten eigene Werte statt der Vorgaben, der Ring auf der Figur fiel so nicht auf). Ruhe-Ansicht: beim Atmen der
 * Schalter der Übung, in der Stille der der Meditation (wie 2.11, F4 offen). „Zeit in der Stille“ (`med_show_time`) und
 * „Fortschritt“ in der Stille (`med_show_progress`, in 2.11 „als Ring“) ab Werk an wie 2.11; „Was siehst du beim Atmen?“
 * (`show_session_seconds`, `show_next_phase`, `show_session_progress`) ab Werk aus (Entscheidung 2026-12-02).
 */
fun AblaufUiState.shownWith(display: SessionDisplay, stillness: MeditationDisplay): AblaufUiState = copy(
    autoCalm = if (stage == Stage.SILENCE) stillness.autoCalm else display.autoCalm,
    showTime = stillness.showTime,
    showSilenceProgress = stillness.showProgress,
    showSeconds = display.showSeconds,
    showNext = display.showNextPhase,
    showProgress = display.showProgress,
)

/**
 * Eine Ansage der einen Live-Region (RN-45 „Von außen, mit TalkBack“): [stage] und, beim Atmen, die
 * Phase. [seq] zählt, damit dieselbe Ansage zweimal hintereinander erkennbar bleibt. [text] steht
 * für sich („Wo bin ich?“); [soundLoss] sagt den Tonverlust einmal an (RN-43); [afterglow] den Nachklang; [undo] den Rückweg
 * mit seiner Frist in Sekunden ([undoSeconds]), einmal, wenn er kommt. [beat]: die schnelle Folge („im Takt“, [PhaseWording.beat]).
 */
@Immutable
data class Announcement(
    val seq: Long,
    val stage: Stage,
    val phase: PhaseType?,
    val label: String?,
    val paused: Boolean,
    val text: String? = null,
    val soundLoss: SoundLossNotice? = null,
    val afterglow: Boolean = false,
    val undo: UndoKind? = null,
    val undoSeconds: Int = 0,
    val beat: Boolean = false,
)

/**
 * Ton des Ablaufs, soweit die Oberfläche ihn braucht (RN-43, „Wo bin ich?“): in der App der Adapter des
 * Kerns (`EngineRuntime`), in Tests [None].
 */
interface FlowSound {
    /** Tonverlust, den die Person spüren soll; null = nichts fehlt. */
    val soundLoss: StateFlow<SoundLossNotice?>

    /** Die Stimme der Phasen lädt noch; bis dahin führt der Ton. */
    val voiceLoading: StateFlow<Boolean>

    /**
     * Eine Stimme spricht (installierte Stimme oder Sprachausgabe des Geräts). Die Stille plant ihre Sätze
     * nach der Wahl; ohne Stimme schweigen sie, und die Mitte zählt sie nicht.
     */
    val speechAvailable: StateFlow<Boolean>

    /** Kann das Gerät die Vibration als Welle (Amplitude)? Sonst vibriert sie als Impuls. */
    val waveSupported: Boolean get() = true

    /** Hat das Gerät einen Vibrationsmotor? Sonst fehlt der Wort-Schalter „Vibration“ (Tablet), wie in den Einstellungen. */
    val hasVibrator: Boolean get() = true

    /** Die Medien-Lautstärke steht während des Laufs auf null: Ton und Stimme sind nicht zu hören (Befund 8). */
    val quiet: StateFlow<Boolean> get() = NEVER_QUIET

    /** Sprachausgabe des Geräts anbinden, damit [speechAvailable] stimmt (ohne ein Sprachmodell zu laden). */
    fun checkSpeech() = Unit

    /** „Tippen, um ihn fortzusetzen“: den Ton neu anfragen. */
    fun reclaim()

    /** Ein Satz mit der Stimme des Plans, wenn sie geladen ist; false = nicht gesprochen. */
    fun say(text: String): Boolean

    /** Ohne Ton (Tests, Szenen). */
    object None : FlowSound {
        override val soundLoss: StateFlow<SoundLossNotice?> = MutableStateFlow(null)
        override val voiceLoading: StateFlow<Boolean> = MutableStateFlow(false)
        override val speechAvailable: StateFlow<Boolean> = MutableStateFlow(true)
        override fun reclaim() = Unit
        override fun say(text: String) = false
    }
}

/** Ohne Angabe ist das Gerät nie leise ([FlowSound.quiet]). */
private val NEVER_QUIET: StateFlow<Boolean> = MutableStateFlow(false)

/**
 * ViewModel des Ablaufs (adr-nachtrag §3): liest nur den Zustand des Kerns ([SessionEngine.state]) und
 * leitet daraus Vollbild, Mini-Leiste und Ansage ab; Befehle gehen an den Kern. Den Plan liest es aus
 * dem Zustand bzw. am Ende aus [SessionEngine.lastPlan] (der Ende-Zustand trägt ihn nicht) – auch ein
 * neu erzeugtes ViewModel kennt so Name, Übung und geplante Dauer des Endes.
 *
 * Die Live-Region ist gedrosselt ([LiveRegionThrottle]): ein Zustandswechsel (Countdown, Atmen, Pause,
 * Stille, Ende) wird immer angesagt, eine Phase, wenn sie mindestens 2 s dauert, und nie, solange die Stimme
 * die Phasen ansagt (KL-13).
 *
 * [undoWindowMs]: Frist des Rückwegs („In die Stille“, „Von vorne“); in der App mit Bedienhilfe die empfohlene Zeit des Systems
 * (`getRecommendedTimeoutMillis`), sonst [UNDO_WINDOW_MS]. [whereShownMs]: so lange steht „Wo bin ich?“, ebenso nach der
 * Empfehlung des Systems (Lesezeit), sonst [WHERE_SHOWN_MS]. Beim Entstehen fragt es den Kern einmal nach einem Zwischenstand
 * ([SessionEngine.recover], E-9): Hinterließ ein Prozesstod einen Lauf, steht er pausiert da.
 */
class AblaufViewModel(
    private val engine: SessionEngine,
    private val notes: RunNotes,
    private val settings: SettingsRepository,
    private val exercises: ExerciseRepository,
    private val nowMs: () -> Long,
    private val sound: FlowSound = FlowSound.None,
    private val undoWindowMs: () -> Long = { UNDO_WINDOW_MS },
    private val whereShownMs: () -> Long = { WHERE_SHOWN_MS },
    voiceName: Flow<String?> = flowOf(null),
    private val preview: SoundPreview = SoundPreview.None,
    firstSession: Flow<Boolean> = flowOf(false),
) : ViewModel() {

    private val cues: StateFlow<CueSettings> = settings.cueSettings.stateIn(viewModelScope, SharingStarted.Eagerly, CueSettings())
    private val stillness: StateFlow<MeditationConfig> = settings.meditationSettings.stateIn(viewModelScope, SharingStarted.Eagerly, MeditationConfig())
    private val display: StateFlow<SessionDisplay> = settings.sessionDisplay.stateIn(viewModelScope, SharingStarted.Eagerly, SessionDisplay())
    private val stillnessDisplay: StateFlow<MeditationDisplay> = settings.meditationDisplay.stateIn(viewModelScope, SharingStarted.Eagerly, MeditationDisplay())
    private val where = MutableStateFlow<Position?>(null)
    private val whereSince = MutableStateFlow<Long?>(null)
    private val whereSeq = MutableStateFlow(0L)

    /** „Beenden“ hat pausiert und fragt (G4); ohne Antwort bleibt der Lauf pausiert. */
    private val stopAsked = MutableStateFlow(false)

    /** Lief der Lauf, als „Beenden“ fragte? Dann setzt Wegtippen der Frage ihn fort ([cancelStop]). */
    private var resumeOnCancel = true

    /** „Stimme“ angetippt, aber keine da (G6): Der Satz mit dem Weg zu „Stimmen“ steht, bis die Stimme kommt oder der Lauf endet. */
    private val voiceHint = MutableStateFlow(false)

    /** Die Sprachausgabe des Geräts ist für diesen Prozess angebunden (einmal, beim ersten Atmen). */
    private var speechChecked = false
    private var whereJob: Job? = null
    private var whereSpoken = 0L
    private val afterglow = MutableStateFlow(false)
    private var afterglowJob: Job? = null

    /** Am Ende noch wach (Nachklang, Nachspüren): bis [END_AWAKE_MS] nach `Finished.atMs` ([watchEndAwake]). */
    private val endAwake = MutableStateFlow(false)
    private var endAwakeJob: Job? = null
    private var endAwakeAt: Long? = null
    private val throttle = LiveRegionThrottle(MIN_PHASE_MS)
    private var seq = 0L
    private var lastLoss: SoundLossNotice? = null
    private var lastUndo: UndoKind? = null

    private val _announcement = MutableStateFlow<Announcement?>(null)

    /** Die eine Live-Region; null bis zur ersten Ansage. */
    val announcement: StateFlow<Announcement?> = _announcement.asStateFlow()

    /**
     * Antwort des Kerns auf die Frage nach einem Zwischenstand (E-9): null, solange er noch liest. Die Schale hält das Startfenster
     * so lange – sonst stünde zuerst der Raum da und ein paar Bilder später spränge der pausierte Lauf darüber.
     */
    private val _recovery = MutableStateFlow<Recovery?>(null)
    val recovery: StateFlow<Recovery?> = _recovery.asStateFlow()

    /** Schon einmal nach der Benachrichtigung gefragt (wie 2.11, einmal nach der ersten Sitzung)? Bis geladen: ja. */
    val notificationAsked: StateFlow<Boolean> = settings.notificationAsked.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _anchor = MutableStateFlow(PhaseAnchor())

    /** Anker nach dem Ende, einmal je Ende aus dem letzten des Laufs gerechnet ([endAnchorOf]); null, solange nichts zu Ende ist. */
    private var endAnchor: PhaseAnchor? = null

    /**
     * Anker der laufenden Phase für die Atemfigur (G1): wechselt nur mit der Phase, mit Pause und Weiter – nicht mit
     * jedem Takt des Kerns. Den Füllstand rechnet die Figur in jedem Bild selbst (`BreathForm` mit Anker); Vollbild,
     * Mini-Leiste und Raum sammeln ihn mit `collectAsStateWithLifecycle`.
     */
    val anchor: StateFlow<PhaseAnchor> = _anchor.asStateFlow()

    /** Uhr des Kerns, an der die Anker hängen ([PhaseAnchor.atMs]); die Schale gibt sie der Figur (`LocalBreathClock`). */
    val clock: () -> Long get() = nowMs

    /** Einstellungen, die das Vollbild zeigt: Führung, Stille, Ruhe, dunkel, Nachklang, Atemfigur. */
    private val prefs = combine(
        combine(cues, stillness) { cue, still -> cue to still },
        display,
        stillnessDisplay,
        settings.sessionDark,
        settings.breathFormName,
    ) { (cue, still), shown, stillShown, dark, form -> Prefs(cue, still, shown, stillShown, dark, breathFormStyleOf(form)) }

    private val extras = combine(
        notes.moodBefore,
        combine(afterglow, endAwake, ::Pair),
        combine(sound.soundLoss, sound.quiet, ::Pair),
        combine(sound.voiceLoading, voiceName, ::Pair),
        sound.speechAvailable,
    ) { mood, (glow, awake), (loss, quiet), (loading, name), voice ->
        Extras(mood, glow, awake, loss, loading, voice, quiet, name)
    }

    val state: StateFlow<AblaufUiState> = combine(
        combine(engine.state, display) { s, shown -> coarse(s, shown) }.distinctUntilChanged(),
        prefs,
        combine(settings.markedExercises, settings.feelingPrompt, firstSession) { m, f, first -> Triple(m, f, first) },
        extras,
        combine(where, whereSeq, whereSince, stopAsked, voiceHint) { w, n, since, ask, hint -> Asked(w, n, since, ask, hint) },
    ) { base, p, (marked, prompt, first), x, (position, asked, since, ask, hint) ->
        val id = base.exerciseId ?: if (base.silenceOnly) ExerciseIds.MEDITATION else null
        val running = base.stage == Stage.BREATH || base.stage == Stage.SILENCE
        // Sätze der Stille zählen nur, wenn eine Stimme spricht (sie sind nach der Wahl geplant).
        val voiced = x.speech || base.silenceGuide == SilenceGuide.NONE
        val guidance = guidanceOf(p.cues, base, x.speech, x.voiceName)
        base.copy(
            guidance = guidance,
            // Lautstärke null, während etwas klingen soll (Befund 8): beim Atmen Ton oder Stimme, in der Stille ein Gong oder Sätze.
            deviceQuiet = x.quiet && running && audible(base, guidance),
            voiceHint = hint && running && !x.speech,
            silenceGuide = if (voiced) base.silenceGuide else SilenceGuide.NONE,
            speechCount = if (voiced) base.speechCount else 0,
            silenceNextMinutes = SessionPlanFactory.stillnessMinutes(p.stillness),
            markable = id != null && exercises.isMarkable(id),
            marked = id != null && id in marked,
            feelingPrompt = prompt,
            moodBefore = x.mood,
            where = position.takeIf { running },
            whereSeq = asked,
            whereSinceMs = since.takeIf { running },
            soundLoss = x.soundLoss.takeIf { running },
            voiceLoading = x.voiceLoading && base.stage == Stage.BREATH,
            dark = p.dark && darkAllowed(p.cues),
            afterglow = x.afterglow && base.stage == Stage.ENDED,
            endAwake = x.endAwake && base.stage == Stage.ENDED,
            formStyle = p.form,
            askStop = ask && running,
            // Nur, wenn Ton oder Vibration wirklich führen; sonst stimmte der Satz nicht.
            firstLead = first && base.stage == Stage.COUNTDOWN && !base.silenceOnly && (guidance.tone || guidance.haptics),
        ).shownWith(p.display, p.stillnessDisplay)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AblaufUiState())

    init {
        // Ab jetzt meldet der Kern nur, was die Oberfläche braucht (bis 3.0 je Bild); das Vollbild fordert Sekunden an.
        engine.setTickNeed(false)
        val recovered = engine.recover()
        viewModelScope.launch { _recovery.value = recovered.await() }
        viewModelScope.launch { state.collect(::announce) }
        // „Stimme“ angetippt, als die Sprachausgabe noch nicht angebunden war oder keine Stimme da war (G6): Spricht danach eine – die
        // Anbindung kam nach, oder auf „Stimmen“ wurde eine geladen –, gilt der Wunsch, ohne zweiten Tipp.
        viewModelScope.launch {
            sound.speechAvailable.collect { speaks ->
                if (speaks && voiceHint.value) {
                    voiceHint.value = false
                    settings.setSpeakPhases(true)
                }
            }
        }
        viewModelScope.launch { engine.state.collect(::watchAfterglow) }
        viewModelScope.launch { engine.state.collect(::watchEndAwake) }
        viewModelScope.launch {
            engine.state.collect { s ->
                val ended = s is EngineState.Finishing || s is EngineState.Finished
                if (!ended) endAnchor = null
                val next = if (ended) endAnchor ?: endAnchorOf(_anchor.value, nowMs()).also { endAnchor = it } else anchorOf(s, nowMs())
                if (!_anchor.value.continuedBy(next, ANCHOR_SLACK_MS)) _anchor.value = next
                // Läuft der Lauf von anderswo weiter (Kopfhörertaste, Benachrichtigung) oder endet er, ist die Frage erledigt.
                if (stopAsked.value && (s !is EngineState.Active || (!s.paused && !s.waiting))) stopAsked.value = false
                if (s !is EngineState.Active && s !is EngineState.Preparing) voiceHint.value = false
                // Ob eine Stimme spricht, weiß erst die angebundene Sprachausgabe: einmal, sobald geatmet wird (G6).
                if (!speechChecked && (s is EngineState.Preparing || s is EngineState.Active)) {
                    speechChecked = true
                    sound.checkSpeech()
                }
            }
        }
    }

    /** War das zuletzt laufende Segment das letzte und ein Atmen? Dann klingt das Ende nach (RN-21 #1). */
    private var breathLast = false

    /**
     * Nachklang (RN-21 #1, Einstellung `session_afterglow` wie 2.11): Endet ein Plan von selbst mit dem
     * Atmen, atmet die Form noch 18 s aus ([AtemMotion.Afterglow]), bevor Nachspüren kommt; ein Tipp überspringt. Nach
     * einer Stille nicht – dort ist der Gong das Ende.
     */
    private fun watchAfterglow(s: EngineState) {
        when (s) {
            is EngineState.Active -> {
                breathLast = s.current is Segment.Breath && s.segment == s.plan.segments.lastIndex
                stopAfterglow()
            }

            is EngineState.Finishing, is EngineState.Finished -> {
                val reason = (s as? EngineState.Finishing)?.reason ?: (s as EngineState.Finished).reason
                if (breathLast && reason == EndReason.NATURAL && display.value.afterglow) {
                    afterglow.value = true
                    afterglowJob?.cancel()
                    afterglowJob = viewModelScope.launch {
                        delay(AtemMotion.Afterglow.toLong())
                        afterglow.value = false
                    }
                }
                breathLast = false
            }

            else -> {
                breathLast = false
                stopAfterglow()
            }
        }
    }

    /**
     * Ende ohne Bruch (UX-Prüfung 2026-12-02, Befund 2): Nach einer Übung mit ruhigen Händen dimmte das Gerät im Nachklang, und
     * wer die Augen öffnete, sah den Sperrbildschirm statt „Wie ist dir jetzt?“. Deshalb bleibt der Bildschirm ab dem Ende
     * höchstens [END_AWAKE_MS] an, gerechnet auf der Uhr des Kerns ab `Finished.atMs` – nicht nach einer Stille „Zum
     * Einschlafen“ (dort soll er ausgehen). „Zurück in den Raum“ beendet es (der Kern ist dann `Idle`).
     */
    private fun watchEndAwake(s: EngineState) {
        val sleeping = (engine.lastPlan?.segments?.lastOrNull() as? Segment.Silence)?.sleepEnding == true
        when {
            s is EngineState.Finishing -> endAwake.value = !sleeping

            s is EngineState.Finished && !sleeping -> {
                if (endAwakeAt == s.atMs && endAwakeJob?.isActive == true) return
                endAwakeAt = s.atMs
                endAwakeJob?.cancel()
                val left = END_AWAKE_MS - (nowMs() - s.atMs)
                endAwake.value = left > 0L
                if (left > 0L) {
                    endAwakeJob = viewModelScope.launch {
                        delay(left)
                        endAwake.value = false
                    }
                }
            }

            else -> {
                endAwakeJob?.cancel()
                endAwakeAt = null
                endAwake.value = false
            }
        }
    }

    /** Nachklang überspringen (Tipp, Zurück, minimiert). */
    fun skipAfterglow() = stopAfterglow()

    private fun stopAfterglow() {
        afterglowJob?.cancel()
        afterglow.value = false
    }

    fun togglePause() {
        val s = engine.state.value as? EngineState.Active ?: return
        if (s.paused) engine.resume() else engine.pause()
    }

    /**
     * Ein Blatt, das Einstellungen der Sitzung ändert, ist offen („Führen mit“, im Debug-Build der Prüfstand; Eigentümer 2026-12-05:
     * „Einstellungen öffnen pausiert Session nicht“): Der Lauf pausiert, solange er atmet – nicht im offenen Halten (es wartet ohnehin)
     * und nicht im Countdown (dort hat noch nichts begonnen; die Oberfläche pausiert, sobald das Atmen beginnt). Schließen lässt ihn
     * pausiert; „Weiter atmen“ im Blatt setzt fort ([resumeAfterSheet]).
     */
    fun pauseForSheet() {
        val s = engine.state.value as? EngineState.Active ?: return
        if (!s.paused && !s.waiting) engine.pause()
    }

    /** „Weiter atmen“ im Blatt „Führen mit“: Das Vorhören endet, der pausierte Lauf setzt genau dort fort. */
    fun resumeAfterSheet() {
        stopPreview()
        if ((engine.state.value as? EngineState.Active)?.paused == true) engine.resume()
    }

    /** Countdown: „Tippen beginnt sofort“ (RN-18). */
    fun skipCountdown() = engine.skipCountdown()

    /** Offenes Halten: weiter (RN-20; auch Tippen irgendwo, Kopfhörertaste und Benachrichtigung). */
    fun continueOpen() = engine.continueOpenPhase()

    /** Tonverlust: „Tippen, um ihn fortzusetzen“ (RN-43). */
    fun reclaimSound() = sound.reclaim()

    /** Im Countdown Abbrechen ohne Eintrag (nichts geht verloren), am Ende „Zurück in den Raum“. Im Lauf fragt [requestStop]. */
    fun stop() = engine.stop()

    /**
     * „Beenden“ im Lauf (Zone E, Kachel der Stille, ✕ der Mini-Leiste, Benachrichtigung; Entscheidung 2026-12-02): pausiert
     * sofort und fragt „Wirklich beenden?“ – kein Tipp beendet allein. Ohne Antwort bleibt der Lauf pausiert; der Kern hält die
     * Restzeit genau fest. Im offenen Halten wartet der Kern ohnehin. Im Countdown bricht es ab wie „Abbrechen“ (noch nichts
     * begonnen, kein Eintrag), am Ende schließt es.
     */
    fun requestStop() {
        when (val s = engine.state.value) {
            is EngineState.Active -> {
                // Lief der Lauf? Nur dann setzt Wegtippen ihn fort; war er schon pausiert (Mini-Leiste, Benachrichtigung), bleibt er es.
                if (!stopAsked.value) resumeOnCancel = !s.paused && !s.waiting
                if (!s.paused && !s.waiting) engine.pause()
                stopAsked.value = true
            }

            else -> engine.stop()
        }
    }

    /** „Beenden“ in der Frage: jetzt wirklich (Logbuch-Regel, ab 1 min Nachspüren). */
    fun confirmStop() {
        stopAsked.value = false
        engine.stop()
    }

    /** Zurück, Wegtippen, ✕ der Frage: die Frage geht, der Zustand von vorher kommt wieder (lief der Lauf, läuft er genau dort weiter). */
    fun cancelStop() {
        if (!stopAsked.value) return
        stopAsked.value = false
        if (resumeOnCancel && (engine.state.value as? EngineState.Active)?.paused == true) engine.resume()
    }

    /** „Weiter atmen“ (Vorgabe): die Frage geht, der Lauf setzt genau dort fort – auch wenn er vorher pausiert war (ausdrücklich gewählt). */
    fun continueAfterStop() {
        if (!stopAsked.value) return
        stopAsked.value = false
        if ((engine.state.value as? EngineState.Active)?.paused == true) engine.resume()
    }

    /**
     * „Anpassen“ am Ende einer eingerichteten Stille (RN-5b): Das Ende schließt wie „Zurück in den Raum“,
     * der Eintrag bleibt; die Schale öffnet danach „Stille einrichten“.
     */
    fun closeEnd() {
        if (engine.state.value is EngineState.Finished || engine.state.value is EngineState.Finishing) engine.stop()
    }

    /** „Nochmal“: der ganze Plan von vorn (E-6), ohne das Wort von vorher. */
    fun again() = notes.again(engine)

    /**
     * „Von vorne“ in der Pause (wie 2.11, Abdeckung Nr. 91; ob es bleibt, ist offen: F7/E-6): derselbe Plan von vorn,
     * das Wort von vorher bleibt (es ist derselbe Anlauf). Ab 1 min schreibt der Kern das Begonnene wie bei „Beenden“ – erst nach
     * der Frist des Rückwegs ([undo]).
     */
    fun restart() = engine.again(undoWindowMs())

    /** Rückweg (Entscheidung 2026-12-02): „Zurück zum Atmen“ bzw. „Zurück zur vorigen Stelle“, solange die Frist läuft. */
    fun undo() = engine.undo()

    fun toggleMute() = engine.toggleMute()

    /** „Vibration“ im Blatt „Führen mit“ (G6): die Einstellung „Vibration“ (`haptics`), wirkt sofort und bleibt. */
    fun setVibration(on: Boolean) {
        viewModelScope.launch { settings.setHaptics(on) }
    }

    /**
     * „Ton“ im Blatt „Führen mit“ (G6; Eigentümer 2026-12-05: „Gleiche Wirkung wie die Einstellungen, ein Zustand“): an holt die Art
     * von vorhin zurück (sonst Töne) und hebt ein Stummschalten dieses Laufs auf; aus schaltet die Töne in den Einstellungen aus – es
     * bleibt so, bis du es änderst. Nie die Stimme.
     */
    fun setTone(on: Boolean) {
        val mode = cues.value.soundMode
        if (on) {
            if (state.value.muted) engine.toggleMute()
            if (mode == SoundMode.OFF) viewModelScope.launch { settings.setSoundMode(toneBeforeOff) }
        } else {
            stopPreview()
            if (mode != SoundMode.OFF) {
                toneBeforeOff = mode
                viewModelScope.launch { settings.setSoundMode(SoundMode.OFF) }
            }
        }
    }

    /** Art des Tons im Blatt „Führen mit“ (Töne oder Dauerton): wählt sie und schaltet den Ton damit ein (wie die Einstellungen). */
    fun setToneKind(mode: SoundMode) {
        if (mode == SoundMode.OFF) return setTone(false)
        if (state.value.muted) engine.toggleMute()
        stopPreview()
        viewModelScope.launch { settings.setSoundMode(mode) }
    }

    /** Art der Vibration im Blatt „Führen mit“: als Welle oder als Impuls (`haptic_wave`, wie die Einstellungen). */
    fun setWave(wave: Boolean) {
        viewModelScope.launch { settings.setHapticWave(wave) }
    }

    /**
     * ▷ „Ton anhören“ im Blatt „Führen mit“: ein Atemzug mit dem eingestellten Ton – nur in der Pause, wenn der Kern keinen Ton und
     * keinen Fokus hält (das Blatt pausiert ihn). Läuft der Lauf, hört man den Ton ohnehin.
     */
    fun previewTone() {
        val s = engine.state.value as? EngineState.Active ?: return
        val cue = cues.value
        if (!s.paused || cue.soundMode == SoundMode.OFF) return
        previewJob?.cancel()
        previewJob = viewModelScope.launch { preview.breath(cue) }
    }

    /** Blatt geschlossen oder Ton geändert: Vorhören endet. */
    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        preview.stop()
    }

    /** Art des Tons vor dem letzten „aus“ im Blatt – nur im Speicher, kein neuer Schlüssel (wie die Einstellungen). */
    private var toneBeforeOff: SoundMode = SoundMode.CUES

    private var previewJob: Job? = null

    /**
     * „Stimme“ im Blatt „Führen mit“ (G6): ein- und ausschalten (`speak_phases`, bleibt; die gewählte Stimme bzw. die des Geräts). Spricht
     * auf dem Gerät keine, schaltet es nicht vorgeblich ein, sondern zeigt den Satz mit dem Weg zu „Stimmen“ ([AblaufUiState.voiceHint]).
     */
    fun setVoice(on: Boolean) {
        if (on && !sound.speechAvailable.value) {
            sound.checkSpeech()
            voiceHint.value = true
            return
        }
        voiceHint.value = false
        viewModelScope.launch { settings.setSpeakPhases(on) }
    }

    /** Schalter „Danach in die Stille“ in der Pause (RN-45c): eigene Begleitung, Dauer aus der Stille-Wahl (KL-3). */
    fun setSilenceAfter(on: Boolean) {
        // In der eingerichteten Stille ist die Stille danach die gewählte; der Schalter fehlt dort (RN-23).
        if (state.value.origin == PlanOrigin.STILLNESS) return
        engine.setSilenceTail(if (on) SessionPlanFactory.silenceAfterBreath(SessionPlanFactory.stillnessMinutes(stillness.value)) else null)
    }

    /**
     * „In die Stille“ (Kachel und TalkBack-Aktion; der Wisch nach unten verkleinert, Entscheidung 2026-12-02): das Atmen endet
     * nach der Logbuch-Regel, die Stille beginnt (Regel 12); in der Frist führt „Zurück zum Atmen“ an dieselbe Stelle ([undo]).
     * Nie bei Übungen ohne Stille danach (`silenceAfterAllowed = false`, etwa im Gehen).
     */
    fun toSilence() {
        if (!state.value.silenceAllowed) return
        engine.toSilence(SessionPlanFactory.silenceAfterBreath(SessionPlanFactory.stillnessMinutes(stillness.value)), undoWindowMs())
    }

    /**
     * „Wo bin ich?“ (lang drücken, Kachel, eigene Aktion): die Zeile steht 4 s (mit Bedienhilfe so lange, wie das System zum Lesen
     * empfiehlt, [whereShownMs]); ein Tipp auf sie schließt früher ([dismissWhere]). Die Oberfläche meldet ihren Text über
     * [whereShown] zurück, damit er einmal gesagt wird.
     */
    fun whereAmI() {
        val state = engine.state.value
        val position = positionOf(state) ?: return
        where.value = position
        whereSince.value = silenceInfoOf(state)?.elapsedMs
        whereSeq.value += 1
        whereJob?.cancel()
        whereJob = viewModelScope.launch {
            delay(whereShownMs())
            where.value = null
            whereSince.value = null
        }
    }

    /** „Wo bin ich?“ gelesen: Ein Tipp auf die Zeile schließt sie vor der Zeit. */
    fun dismissWhere() {
        whereJob?.cancel()
        where.value = null
        whereSince.value = null
    }

    /**
     * Die Zeile „Wo bin ich?“ steht als [text]: Ist die Stimme an (und nichts nimmt den Ton), spricht sie
     * den Satz; sonst sagt ihn die eine Live-Region einmal an (nie beides, KL-13). Einmal je Frage: Kommt
     * die Zeile nach dem Drehen oder Wiederöffnen erneut, bleibt sie still. Gibt zurück, ob die Stimme ihn spricht (oder
     * schon gesprochen hat): Sonst weckt „Beim Atmen dunkel“ den Schirm, damit die Antwort zu sehen ist (R2).
     */
    fun whereShown(text: String): Boolean {
        val s = state.value
        if (whereSeq.value == whereSpoken) return true
        whereSpoken = whereSeq.value
        if (cues.value.speakPhases && sound.say(text)) return true
        val last = _announcement.value
        _announcement.value = Announcement(++seq, s.stage, last?.phase, last?.label, s.paused, text = text, beat = last?.beat == true)
        return false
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

    /** Läuft im Kern etwas oder steht ein Ende an? Liest den Kern direkt (der Zustand hier kommt erst nach den Einstellungen). */
    fun sessionPresent(): Boolean = engine.state.value !is EngineState.Idle

    fun markNotificationAsked() {
        viewModelScope.launch { settings.setNotificationAsked() }
    }

    /** Der Plan zum Zustand: laufend aus dem Zustand, am Ende der zuletzt gelaufene des Kerns. */
    private fun planOf(s: EngineState): SessionPlan? = when (s) {
        is EngineState.Preparing -> s.plan
        is EngineState.Active -> s.plan
        else -> engine.lastPlan
    }

    private fun coarse(s: EngineState, shown: SessionDisplay): AblaufUiState {
        val p = planOf(s)
        val breath = p?.segments?.firstOrNull() as? Segment.Breath
        val silence = p?.segments?.lastOrNull() as? Segment.Silence
        val base = AblaufUiState(
            name = breath?.let { flowName(it.name, it.exerciseId) }.orEmpty(),
            exerciseId = breath?.exerciseId,
            caution = breath?.caution == true,
            silenceOnly = breath == null,
            origin = p?.origin ?: PlanOrigin.EXERCISE,
            // Titel „Stille · 20 min“ bzw. „· offen“ auch im Countdown und am Ende (RN-5b).
            silenceMinutes = silence?.durationMs?.let { (it / MINUTE_MS).toInt() },
            silenceOpen = silence != null && silence.durationMs == null,
            keepScreenOn = s.keepsScreenOn && (s as? EngineState.Active)?.paused != true,
            // W2: der Takt der angepassten Übung, wie er läuft (aus dem Plan, nicht aus der Übung).
            rhythm = breath?.rhythm,
        )
        return when (s) {
            EngineState.Idle -> AblaufUiState()

            is EngineState.Preparing -> base.copy(
                stage = Stage.COUNTDOWN,
                undo = s.undo,
                countdown = s.secondsLeft,
                phase = breath?.timeline?.firstOrNull()?.type,
                note = breath?.timeline?.firstOrNull()?.note,
                silenceNext = s.plan.segments.getOrNull(1) is Segment.Silence,
            )

            is EngineState.Active -> active(s, base, breath, shown)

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
                    gongFaded = s.reason == EndReason.NATURAL && s.endGong == GongKind.END,
                ),
            )
        }
    }

    private fun active(s: EngineState.Active, base0: AblaufUiState, breath: Segment.Breath?, shown: SessionDisplay): AblaufUiState {
        val position = positionOf(s)
        val minutesLeft = position?.let { ((it.remainingMs + MINUTE_MS - 1) / MINUTE_MS).toInt() } ?: 0
        val base = base0.copy(undo = s.undo, interrupted = s.interrupted, pausedForCall = s.pausedForCall)
        return when (val seg = s.current) {
            is Segment.Breath -> {
                val total = seg.timeline.takeIf { t -> t.all { it.duration is PhaseDuration.Fixed } }?.sumOf { (it.duration as PhaseDuration.Fixed).millis }
                val remaining = position?.segmentRemainingMs ?: 0L
                base.copy(
                    stage = Stage.BREATH,
                    phase = s.phase?.type,
                    phaseLabel = s.phase?.label,
                    phaseMs = (s.phase?.duration as? PhaseDuration.Fixed)?.millis,
                    note = s.phase?.note,
                    wording = phaseWording(seg.timeline, s.phaseIndex),
                    silenceNext = s.plan.segments.getOrNull(s.segment + 1) is Segment.Silence,
                    silenceAllowed = breath?.let { b -> BuiltInExercises.all.firstOrNull { it.id == b.exerciseId }?.silenceAfterAllowed ?: true } ?: false,
                    paused = s.paused,
                    waiting = s.waiting,
                    muted = s.muted,
                    // Zeit nur in der Pause, sekundengenau; sonst stünde hier ein Wert, der jedes Bild wechselt.
                    elapsedMs = if (s.paused && total != null) ((total - remaining) / SECOND_MS) * SECOND_MS else 0L,
                    plannedMs = total,
                    next = if (s.paused || s.waiting) position?.next else null,
                    lastRound = s.waiting && position != null && position.roundCount > 1 && position.round == position.roundCount,
                    minutesLeft = minutesLeft,
                    // Nur mit ihrem Schalter: Sekunden und Ring wechseln jede Sekunde, „als Nächstes“ je Phase.
                    phaseSecondsLeft = if (shown.showSeconds && s.phase?.duration is PhaseDuration.Fixed && !s.waiting) {
                        ((s.remainingMs + SECOND_MS - 1) / SECOND_MS).toInt().coerceAtLeast(0)
                    } else {
                        null
                    },
                    upcoming = if (shown.showNextPhase && !s.paused && !s.waiting) position?.next else null,
                    stopLoggedMinutes = loggedMinutes(s),
                    breathProgress = if (shown.showProgress && total != null && total > 0L) {
                        (((total - remaining) / SECOND_MS * SECOND_MS).toFloat() / total).coerceIn(0f, 1f)
                    } else {
                        null
                    },
                )
            }

            is Segment.Silence -> {
                val info = silenceInfoOf(s)
                base.copy(
                    stage = Stage.SILENCE,
                    afterBreath = breath != null,
                    paused = s.paused,
                    muted = s.muted,
                    silenceLeftS = if (seg.durationMs != null) (s.remainingMs + SECOND_MS - 1) / SECOND_MS else s.elapsedMs / SECOND_MS,
                    silenceOpen = seg.durationMs == null,
                    silenceMinutes = seg.durationMs?.let { (it / MINUTE_MS).toInt() },
                    // Offen gibt es kein „noch“: Die Mini-Leiste sagt dann „seit … min“.
                    minutesLeft = if (seg.durationMs == null) (s.elapsedMs / MINUTE_MS).toInt() else minutesLeft,
                    silenceGuide = info?.guide ?: SilenceGuide.NONE,
                    spoken = info?.spoken ?: 0,
                    speechCount = info?.speechCount ?: 0,
                    nextGongS = info?.nextGongInMs?.let { (it + SECOND_MS - 1) / SECOND_MS },
                    endGong = info?.endGong ?: false,
                    sleepEnding = info?.sleepEnding ?: false,
                    silenceElapsedS = (info?.elapsedMs ?: s.elapsedMs) / SECOND_MS,
                    stopLoggedMinutes = loggedMinutes(s),
                    // Sekundengenau wie die Uhr: Der Ring wächst mit ihr, nicht mit jedem Bild.
                    silenceProgress = seg.durationMs?.takeIf { it > 0L }?.let { total ->
                        (((total - s.remainingMs) / SECOND_MS * SECOND_MS).toFloat() / total).coerceIn(0f, 1f)
                    },
                )
            }
        }
    }

    /**
     * Die Führung: Wort-Schalter beim Atmen, Statuszeile in der Stille. In der Stille nur, was wirklich klingt: die Stimme nur mit Sätzen und
     * einer Stimme ([speech]); Gong „Start & Ende“ nur mit End-Gong (nicht „Zum Einschlafen“), sonst
     * „Gong am Anfang“ ([Guidance.gongStartOnly]).
     */
    private fun guidanceOf(cue: CueSettings, s: AblaufUiState, speech: Boolean, voiceName: String?): Guidance {
        val silence = (planOf(engine.state.value)?.segments?.getOrNull(if (s.stage == Stage.SILENCE && !s.silenceOnly) 1 else 0) as? Segment.Silence)
        val endGong = silence?.let { it.endGong && !it.sleepEnding } ?: true
        return Guidance(
            haptics = cue.haptics && sound.hasVibrator,
            canVibrate = sound.hasVibrator,
            // Was wirklich vibriert und klingt (G6, B3): Welle nur, wo das Gerät sie kann; Ton nicht, wenn stumm; Stimme nur, wenn eine spricht.
            wave = cue.hapticWave && sound.waveSupported,
            tone = cue.soundMode != SoundMode.OFF && !s.muted,
            voice = if (s.stage == Stage.SILENCE) silence?.speech?.isNotEmpty() == true && speech else cue.speakPhases && speech,
            gongEnds = (silence?.startGong ?: true) && endGong,
            gongEveryMin = silence?.gongEveryMs?.let { (it / MINUTE_MS).toInt() },
            gongStartOnly = silence?.startGong == true && !endGong,
            toneMode = cue.soundMode,
            waveWanted = cue.hapticWave,
            waveSupported = sound.waveSupported,
            speechAvailable = speech,
            voiceName = voiceName,
        )
    }

    /** Soll gerade etwas klingen? Beim Atmen Ton oder Stimme; in der Stille, solange sie nicht stumm ist, ein Gong oder ihre Sätze. */
    private fun audible(s: AblaufUiState, g: Guidance): Boolean = when (s.stage) {
        Stage.BREATH -> g.tone || g.voice
        Stage.SILENCE -> !s.muted && (g.voice || g.gongEnds || g.gongStartOnly || g.gongEveryMin != null)
        else -> false
    }

    /**
     * Braucht das Vollbild jede Sekunde einen Stand (Sekunden, Fortschritt, Uhr der Stille sichtbar)? Sonst schläft der Kern bis zum
     * nächsten Ereignis (UX-Prüfung 2026-12-02 „Akku“); das Vollbild meldet es, solange es im Vordergrund steht.
     */
    fun setTickNeed(seconds: Boolean) = engine.setTickNeed(seconds)

    override fun onCleared() {
        // Ohne Oberfläche braucht niemand Sekunden: Ein Lauf im Dienst meldet nur noch Ereignisse und volle Minuten.
        engine.setTickNeed(false)
        previewJob?.cancel()
        preview.release()
    }

    /** Minuten, mit denen der Lauf beim Beenden ins Logbuch käme (wie die Nachfrage im Raum); null = unter 1 min. */
    private fun loggedMinutes(s: EngineState.Active): Int? = (s.activeMs / MINUTE_MS).toInt().takeIf { it >= 1 }

    /** Anker zum Zustand des Kerns zur Zeit [now] (Uhr des Kerns). */
    private fun anchorOf(s: EngineState, now: Long): PhaseAnchor = when (s) {
        is EngineState.Preparing -> {
            val first = (s.plan.segments.firstOrNull() as? Segment.Breath)?.timeline?.firstOrNull()
            PhaseAnchor.standing(first?.circle?.from ?: 0f, first?.type, still = first == null)
        }

        is EngineState.Active -> {
            val phase = s.phase
            val seg = s.current
            if (seg !is Segment.Breath || phase == null) {
                PhaseAnchor.standing(0f, still = seg is Segment.Silence)
            } else {
                val total = (phase.duration as? PhaseDuration.Fixed)?.millis ?: 0L
                val cycle = seg.rhythm?.takeIf { it.steps.isNotEmpty() }
                // Lage im Atemzug (W1): der Abschnitt der Kurve, der zu dieser Phase gehört – nicht der Fortschritt der Übung; gezählt
                // ab dem Beginn der Runde (Wim Hof: nur die Atemzüge, das Halten danach liegt außerhalb).
                val k = cycle?.stepIndexIn(seg.timeline, s.phaseIndex)
                // Hat sich eine Phase davor angekündigt, und klingt ihr Licht noch nach? Dann am Anfang dieser weiter aus (kein Sprung).
                val ago = announcedAgo(s.phaseIndex) { i -> seg.timeline.getOrNull(i)?.let { it.type to ((it.duration as? PhaseDuration.Fixed)?.millis ?: 0L) } }
                // Zeigte die Phase davor ihr Ziel? Dann verblasst ihr Ziel-Schein am Anfang dieser weich (Eigentümer 2026-12-05).
                val before = seg.timeline.getOrNull(s.phaseIndex - 1)
                val aimBefore = before != null && aims(before.type, before.circle.from, before.circle.to, (before.duration as? PhaseDuration.Fixed)?.millis ?: 0L)
                PhaseAnchor(
                    type = phase.type,
                    from = phase.circle.from,
                    to = phase.circle.to,
                    durationMs = total,
                    elapsedMs = if (total > 0L) (total - s.remainingMs).coerceIn(0L, total) else s.elapsedMs,
                    atMs = now,
                    // Auch das offene Halten läuft (s.waiting): Seine Zeit wächst mit der Uhr, die Figur glimmt und schimmert, und der Anker
                    // bleibt über die 100-ms-Takte des Kerns derselbe.
                    running = !s.paused && (total > 0L || s.waiting),
                    cycleStartMs = if (k != null) cycle.steps.take(k).sumOf { it.millis } else 0L,
                    cycleStepMs = if (k != null) cycle.steps[k].millis else 0L,
                    cycleMs = if (k != null) cycle.cycleMillis else 0L,
                    announcedAgoMs = ago,
                    aimBefore = aimBefore,
                    beforeRose = before != null && before.circle.to > before.circle.from,
                )
            }
        }

        else -> PhaseAnchor.standing(0f)
    }

    /**
     * Anker nach dem Ende (Nachklang ohne Sprung, AT-07; Eigentümer „Übergänge abgehackt“): Die Figur bleibt, wo der Lauf sie
     * zuletzt hatte ([last] zur Zeit [now]), und sinkt von dort weich nach leer – über die Zeit des Nachklangs, und nur, wenn sie
     * nicht schon leer ist (fast jede Übung endet leer: Resonanz, Seufzer nach dem Ausatmen, Box nach dem Halten unten). Vorher
     * begann der Nachklang immer bei voll. Licht, Ziel-Schein und Lage im Atemzug klingen aus, statt abzureißen; eine Stille
     * bleibt liegen. Ein Ende mit Wechsel-Ankündigung gibt es nicht: Der leere Anker ist kürzer als eine Teilphase, der sinkende
     * reicht über den Nachklang hinaus.
     */
    private fun endAnchorOf(last: PhaseAnchor, now: Long): PhaseAnchor {
        if (last.still || last.type == null) return last.copy(elapsedMs = last.elapsedAt(now), atMs = now, running = false)
        val level = levelAt(last, now)
        return PhaseAnchor(
            type = PhaseType.EXHALE,
            from = level,
            to = 0f,
            durationMs = if (level > 0f) AtemMotion.Afterglow + ANNOUNCE_MS else ANNOUNCE_FADE_MS,
            atMs = now,
            running = true,
            cycleStartMs = (cycleAt(last, now) * last.cycleMs).toLong(),
            cycleMs = last.cycleMs,
            announcedAgoMs = endedAgo(last, now),
            aimBefore = aims(last.type, last.from, last.to, last.durationMs),
            beforeRose = last.to > last.from,
        )
    }

    /**
     * Wie lange vor [now] das Licht der Ankündigung zu klingen begann, das am Ende noch nachklingt ([PhaseAnchor.announcedAgoMs]):
     * 0, wenn die letzte Phase sich angekündigt hat und ganz gelaufen ist (ihr Licht stand voll); ihr eigenes Ausklingen läuft weiter;
     * sonst keines. Wer mitten in der Phase beendet, sah kein volles Licht – es leuchtet am Ende nicht noch einmal auf.
     */
    private fun endedAgo(last: PhaseAnchor, now: Long): Long? {
        val elapsed = last.elapsedAt(now)
        if (announcesChange(last.type, last.durationMs) && elapsed >= last.durationMs) return 0L
        return last.announcedAgoMs?.let { it + elapsed }
    }

    /**
     * Eine Live-Region je Zustandswechsel; Phasen gedrosselt und still, wenn die Stimme spricht. Ein
     * neuer Tonverlust wird einmal angesagt (RN-43), der Nachklang beim Ende (RN-21).
     */
    private fun announce(s: AblaufUiState) {
        if (s.stage == Stage.HIDDEN) {
            lastLoss = null
            lastUndo = null
            return
        }
        val loss = s.soundLoss
        val lossNew = loss != null && loss != lastLoss
        lastLoss = loss
        // Der Rückweg kommt mit dem Wechsel („In die Stille“, „Von vorne“): einmal angesagt, samt Frist (eine Live-Region).
        val undo = s.undo?.kind
        val undoNew = undo != null && undo != lastUndo
        lastUndo = undo
        // Angesagt wird, was groß steht (Eigentümer 2026-12-05): Teilphasen ändern es nicht, eine schnelle Folge ist ein Wort.
        val breathing = s.stage == Stage.BREATH && !s.paused
        val word = s.wording.takeIf { breathing }
        val key = Announcement(0L, s.stage, word?.type, word?.label, s.paused, afterglow = s.afterglow, beat = word?.beat == true)
        val last = _announcement.value
        val stageChanged = last == null || last.stage != key.stage || last.paused != key.paused || last.afterglow != key.afterglow
        val phaseChanged = !stageChanged && (last?.phase != key.phase || last?.label != key.label || last?.beat != key.beat)
        if (lossNew) {
            _announcement.value = key.copy(seq = ++seq, soundLoss = loss)
            return
        }
        if (undoNew) {
            _announcement.value = key.copy(seq = ++seq, undo = undo, undoSeconds = (s.undo.windowMs / SECOND_MS).toInt())
            return
        }
        if (!stageChanged && !phaseChanged) return
        // Die Stimme sagt die Phasen, wenn sie wirklich spricht (G6: „Ton“ aus nimmt sie nicht mehr); die schnelle Folge sagt sie nicht.
        val voiceSpeaks = s.guidance.voice && s.stage == Stage.BREATH && !key.beat
        if (throttle.offer(important = stageChanged, quiet = phaseChanged && voiceSpeaks, phaseMs = s.wording.wordMs)) {
            _announcement.value = key.copy(seq = ++seq)
        }
    }

    private data class Prefs(
        val cues: CueSettings,
        val stillness: MeditationConfig,
        val display: SessionDisplay,
        val stillnessDisplay: MeditationDisplay,
        val dark: Boolean,
        val form: BreathFormStyle,
    )

    private data class Asked(val where: Position?, val seq: Long, val since: Long?, val stop: Boolean, val hint: Boolean)

    private data class Extras(
        val mood: MoodBefore?,
        val afterglow: Boolean,
        val endAwake: Boolean,
        val soundLoss: SoundLossNotice?,
        val voiceLoading: Boolean,
        val speech: Boolean,
        val quiet: Boolean,
        val voiceName: String?,
    )

    companion object {
        /** Kürzere Phasen sagt die Live-Region nicht an ([LiveRegionThrottle]). */
        private const val MIN_PHASE_MS = 2_000L

        /** So lange steht „Wo bin ich?“ ohne Bedienhilfe (die App fragt das System nach seiner Empfehlung, [whereShownMs]). */
        const val WHERE_SHOWN_MS = 4_000L
        private const val MINUTE_MS = 60_000L
        private const val SECOND_MS = 1_000L

        /** So lange bleibt der Bildschirm am Ende höchstens an (Nachklang 18 s und Zeit zum Antworten). */
        private const val END_AWAKE_MS = 90_000L
    }
}

/**
 * Drossel der einen Live-Region (RN-45, KL-13): Ein Zustandswechsel ([important]) kommt immer durch. Eine Phase wird angesagt,
 * wenn sie mindestens [minPhaseMs] dauert (eine offene Phase, [phaseMs] null, immer) und die Stimme sie nicht schon sagt
 * ([quiet]). Kürzere Phasen – der Nachschub des Seufzers, Stufen von Viloma, schnelles Atmen – schweigen, damit die folgende lange
 * Phase durchkommt; zwei Ansagen liegen so von selbst mindestens [minPhaseMs] auseinander. Vorher galt ein Abstand von 2 s zur
 * letzten Ansage: Beim Seufzer fiel „aus“, die längste Phase, eine Sekunde nach „noch ein“ weg (UX-Prüfung 2026-12-02, Befund 7).
 */
class LiveRegionThrottle(private val minPhaseMs: Long) {
    /** true, wenn jetzt angesagt werden darf. */
    fun offer(important: Boolean, quiet: Boolean, phaseMs: Long? = null): Boolean = important || (!quiet && (phaseMs == null || phaseMs >= minPhaseMs))
}

/**
 * Name im Ablauf (S-p, Leitplanke 3 „nichts wird gekürzt oder beschnitten“): eingebaute Übungen ohne die Erklärung in Klammern
 * („Wechselatmung (Nadi Shodhana)“ → „Wechselatmung“, „Feueratmung (Kapalabhati)“ → „Feueratmung“; [plainName]). Der volle Name passte im Kopf
 * des Vollbilds neben ∿ „Führen“ nicht und stand im Countdown als angeschnittene Laufschrift; die Tafel nennt ihn ganz. Eigene
 * Muster und das Muster des Tages ([ExerciseIds.SAVED_PREFIX]) behalten ihren Namen, wie er gegeben wurde.
 */
internal fun flowName(name: String, exerciseId: String): String = plainName(name, exerciseId)

/** So weit darf ein Takt des Kerns von der Rechnung des Ankers abweichen, ohne dass ein neuer Anker kommt. */
private const val ANCHOR_SLACK_MS = 50L
