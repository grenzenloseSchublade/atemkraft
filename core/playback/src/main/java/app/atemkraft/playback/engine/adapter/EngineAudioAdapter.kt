package app.atemkraft.playback.engine.adapter

import android.content.Context
import android.media.AudioManager
import androidx.core.content.getSystemService
import app.atemkraft.cue.AudioFocusController
import app.atemkraft.cue.CallWatcher
import app.atemkraft.cue.ContinuousTonePlayer
import app.atemkraft.cue.CueEvent
import app.atemkraft.cue.HapticPlayer
import app.atemkraft.cue.MediaVolume
import app.atemkraft.cue.PhaseAudio
import app.atemkraft.cue.PhaseVoice
import app.atemkraft.cue.PhaseWord
import app.atemkraft.cue.PhaseWordTexts
import app.atemkraft.cue.ToneCuePlayer
import app.atemkraft.cue.UnplugWatcher
import app.atemkraft.cue.toCueEvent
import app.atemkraft.cue.tts.VoiceModelManager
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.BreathEase
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.supervisedScope
import app.atemkraft.playback.engine.AudioCapabilities
import app.atemkraft.playback.engine.AudioIntent
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.playback.engine.DarkPulse
import app.atemkraft.playback.engine.EngineEvent
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.FocusIntent
import app.atemkraft.playback.engine.GongKind
import app.atemkraft.playback.engine.HapticIntent
import app.atemkraft.playback.engine.PhaseMoment
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SessionEngine
import app.atemkraft.playback.engine.SessionPlan
import app.atemkraft.playback.engine.SoundLoss
import app.atemkraft.playback.engine.ToneIntent
import app.atemkraft.playback.engine.audioIntent
import app.atemkraft.playback.engine.darkAllowed
import app.atemkraft.playback.engine.darkCueAt
import app.atemkraft.playback.engine.gongAudible
import app.atemkraft.playback.engine.noticeableSoundLoss
import app.atemkraft.playback.engine.othersLeadWith
import app.atemkraft.playback.engine.phaseStartIntent
import app.atemkraft.playback.engine.voiceRestsAt
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Tonverlust, wie die Oberfläche (RN-43) und die Benachrichtigung (RN-39) ihn zeigen: [loss] ist nie
 * [SoundLoss.MUTED]; [call] = ein Anruf hält den Ton (sonst eine andere App); [inSilence] = es fehlt der
 * Gong der Stille, nicht der Ton der Übung.
 */
data class SoundLossNotice(val loss: SoundLoss, val call: Boolean, val inSilence: Boolean)

/**
 * Führt aus, was der Kern über [audioIntent] entscheidet (Regel 9): Wechselton, Dauerton, Vibration,
 * Ansage der Phasen, Sätze und Gongs der Stille, Audio-Fokus und Kopfhörer-Wächter. Er entscheidet
 * nichts selbst; Ereignisse ([EngineEvent]) klingen nach [phaseStartIntent] bzw. [gongAudible], die
 * übrigen Kanäle folgen dem Zustand. Ersetzt seit 3.0 die Audio-Bausteine der beiden Abläufe
 * von 2.11 (entfallen mit Phase 5, P5-6).
 *
 * - **B6:** eine Stimme ([PhaseVoice]) für Phasenwörter und Sätze der Stille, geladen nach
 *   [AudioIntent.voiceLoaded] über den Übergang Atmen → Stille hinweg.
 * - **B5:** Fokus bis zum Ausklang ([FocusIntent.UNTIL_TAIL]); abgegeben erst mit [close], wenn der Kern
 *   den Halter nach dem Ausklang loslässt. In der Stille nur für den einzelnen Klang ([FocusIntent.PER_SOUND]).
 * - **B13:** [open] und [close] hängen am Halter des Kerns ([ServiceForegroundPort]); [close] beendet den
 *   Dauerton-Thread, gibt das Stimmenmodell frei und meldet den Kopfhörer-Wächter ab.
 * - **Telefonat** (E3): [CallWatcher] erkennt es am Audio-Modus und pausiert den Lauf ([SessionEngine.pauseForCall]);
 *   eine andere App nimmt weiter nur den Ton.
 * - **Tonverlust** (Entscheidung 2026-12-01): [notice] und einmal dreimal kurz vibrieren
 *   ([HapticPlayer.soundLossNotice]); [reclaim] fragt den Ton neu an.
 *
 * Thread-Vertrag des Kerns: Alles läuft auf [dispatcher] (Main); auch die Rückrufe von Fokus und
 * Kopfhörer kommen auf dem Main-Thread.
 */
class EngineAudioAdapter(
    context: Context,
    settings: Flow<CueSettings>,
    private val hapticPlayer: HapticPlayer,
    voiceModelManager: VoiceModelManager,
    private val activeVoice: Flow<String?>,
    phaseWords: PhaseWordTexts,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    sessionDark: Flow<Boolean> = flowOf(false),
    private val darkGuide: StateFlow<DarkGuide> = MutableStateFlow(DarkGuide()),
) {
    private val scope = supervisedScope(dispatcher)
    private val tonePlayer = ToneCuePlayer()
    private val continuousPlayer = ContinuousTonePlayer()
    private val voice = PhaseVoice(context, voiceModelManager, phaseWords)
    private val audioManager: AudioManager? = context.applicationContext.getSystemService()
    private val unplug = UnplugWatcher(context)
    private val volume = MediaVolume(context)
    private val calls = CallWatcher(context)
    private var engine: SessionEngine? = null

    /**
     * Die Medien-Lautstärke steht während eines Laufs auf null (Befund 8): Ton und Stimme wären nicht zu hören. Die Oberfläche sagt es,
     * wenn gerade etwas klingen soll.
     */
    val quiet: StateFlow<Boolean> get() = volume.quiet

    /**
     * Ist die Führung bereit, dass der Countdown enden darf (Befund 8)? Nein, solange die gewählte Stimme geladen werden soll und noch
     * lädt – samt ihren fünf vorab gesprochenen Phasenwörtern. Der Kern wartet darauf höchstens 2 s.
     */
    fun startReady(): Boolean = !(applied.voiceLoaded && voice.loading)

    /** Ein Anruf oder eine andere App nimmt den Fokus: still sein, den Kern melden lassen (AUDIO-02). */
    private val audioFocus = AudioFocusController(context) { lost ->
        if (lost) {
            tonePlayer.silenceGong()
            voice.stop()
        }
        engine?.onFocusLost(lost)
    }

    private val cues: StateFlow<CueSettings> = settings.stateIn(scope, SharingStarted.Eagerly, CueSettings())

    /** „Beim Atmen dunkel“ an und erlaubt (ein Kanal führt, [darkAllowed]): Halten und Wechsel werden spürbar, die Stimme ruht nach den ersten Atemzügen (R2). */
    private val dark: StateFlow<Boolean> = combine(sessionDark, cues) { on, c -> on && darkAllowed(c) }.stateIn(scope, SharingStarted.Eagerly, false)

    /**
     * Spricht eine Stimme (installierte Stimme oder Sprachausgabe des Geräts)? Für „Stille einrichten“,
     * das Vollbild (zählt Sätze nur mit Stimme) und die Sätze der Stille (ohne Stimme schweigen sie);
     * [checkSpeech] bindet die Sprachausgabe an.
     */
    val speechAvailable: StateFlow<Boolean> = voice.availability.stateIn(scope, SharingStarted.Eagerly, false)

    /** Sprachausgabe des Geräts anbinden, ohne ein Sprachmodell zu laden (idempotent). */
    fun checkSpeech() = voice.checkSpeech()

    private val _notice = MutableStateFlow<SoundLossNotice?>(null)

    /** Tonverlust, den die Person spüren soll; null = nichts fehlt. */
    val notice: StateFlow<SoundLossNotice?> = _notice.asStateFlow()

    private val _voiceLoading = MutableStateFlow(false)

    /**
     * Die Stimme soll die Phasen ansagen, ihr Modell lädt aber noch (RN-43 #3): Bis dahin führt der
     * Wechselton ([caps] meldet die Stimme erst geladen als bereit). Nur beim Atmen, nicht in der Pause.
     */
    val voiceLoading: StateFlow<Boolean> = _voiceLoading.asStateFlow()

    /** Zuletzt ausgeführte Absicht; nur Änderungen wirken (Fokus, Dauerton, Stimme, Wächter). */
    private var applied = AudioIntent()

    /** Plan des laufenden Laufs; Ereignisse kommen auch noch, wenn der Zustand schon weiter ist. */
    private var plan: SessionPlan? = null
    private var waveHalted = true
    private var preparing = false
    private var toneStop: Job? = null
    private var focusRelease: Job? = null

    /** Einmal, mit dem Kern aus dem [EngineRuntime]. */
    fun bind(engine: SessionEngine) {
        check(this.engine == null) { "EngineAudioAdapter ist schon gebunden" }
        this.engine = engine
        scope.launch { activeVoice.collect { voice.setActiveVoice(it) } }
        scope.launch {
            cues.collect { cfg ->
                tonePlayer.setVolume(cfg.volume)
                tonePlayer.setGongLong(cfg.gongLong)
                continuousPlayer.setVolume(cfg.volume)
                continuousPlayer.setEmphasis(cfg.transition)
            }
        }
        scope.launch { engine.events.collect(::onEvent) }
        scope.launch {
            combine(engine.state, cues, voice.changes) { s, c, _ ->
                s is EngineState.Active && s.current is Segment.Breath && !s.paused && c.speakPhases && voice.loading
            }.collect { _voiceLoading.value = it }
        }
        scope.launch {
            combine(engine.state, engine.muted, engine.focusLost, cues, engine.voiceMuted) { s, m, l, c, v -> Inputs(s, m, l, c, v) }
                .collect(::onInputs)
        }
    }

    /** Der Kern hält den Service (Start eines Laufs). */
    fun open() {
        toneStop?.cancel()
    }

    /** Der Kern lässt den Service los, der End-Gong ist ausgeklungen (B12, B13): alles freigeben. */
    fun close() {
        toneStop?.cancel()
        focusRelease?.cancel()
        continuousPlayer.mute()
        continuousPlayer.stop()
        voice.stop()
        voice.release()
        unplug.stop()
        volume.stop()
        calls.stop()
        audioFocus.abandon()
        // Beim nächsten Lauf wirkt jede Absicht wieder als Änderung.
        applied = AudioIntent()
    }

    /** Wie lange ein hörbarer End-Gong nachklingt (Klangprofil), für den Kern und den Fokus. */
    fun gongTailMs(): Long = tonePlayer.gongTotalMs() + ToneCuePlayer.GONG_END_RESERVE_MS

    /**
     * „Tippen, um ihn fortzusetzen“ (RN-43): nach Fokusverlust den Fokus neu anfordern (kommt er, meldet
     * der Rückruf es dem Kern); nach abgezogenen Kopfhörern oder dem eigenen Stummschalter am Handy
     * weiterspielen.
     */
    fun reclaim() {
        val e = engine ?: return
        when {
            _notice.value?.loss == SoundLoss.FOCUS || e.focusLost.value -> {
                audioFocus.abandon()
                audioFocus.request()
            }

            e.muted.value -> e.toggleMute()
        }
    }

    /**
     * „Wo bin ich?“ mit der Stimme (sinne §4): ein Satz, der eine laufende Ansage verdrängt. Nur, wenn die
     * Stimme für den Plan geladen ist und nichts den Ton nimmt (stumm, Anruf, andere App); false = nicht
     * gesprochen (dann sagt die Oberfläche es an).
     */
    fun say(text: String): Boolean {
        val e = engine ?: return false
        // „Ton“ aus nimmt die Stimme beim Atmen nicht (Entscheidung 2026-12-02); Kopfhörer ab und Fokusverlust schon. In der Stille
        // nimmt „Ton“ auch die Sätze (sinne §11) – dann auch „Wo bin ich?“, sonst spräche eine stumme Stille im Bett laut.
        val inSilence = (e.state.value as? EngineState.Active)?.current is Segment.Silence
        if (inSilence && e.muted.value) return false
        if (!applied.voiceLoaded || !voice.available || voice.loading || e.voiceMuted.value || e.focusLost.value) return false
        if (!focusForSound(SPEECH_FOCUS_MS)) return false
        voice.stop()
        voice.sayText(text)
        return true
    }

    /** Die Einführung „Erst zeigen“ ist offen und will ihre Zeilen sprechen ([openDemo]). */
    private var demoOpen = false

    /**
     * Einführung „Erst zeigen“ (Eigentümer 2026-12-09) mit Stimme: Das Modell lädt auch ohne Lauf, bis [closeDemo]. Läuft ein Lauf mit
     * Stimme (pausiert unter der Einführung), ist es schon geladen.
     */
    fun openDemo() {
        if (demoOpen) return
        demoOpen = true
        if (!applied.voiceLoaded) voice.prepare()
    }

    /**
     * Eine Zeile der Einführung mit der Stimme; verdrängt die vorige. Nur, wenn die Stimme geladen ist und der Ton frei (Anruf, andere
     * App); false = nicht gesprochen – die Zeile steht trotzdem da, TalkBack sagt sie an.
     */
    fun sayDemo(text: String): Boolean {
        if (!demoOpen || !voice.available || voice.loading) return false
        audioFocus.request()
        if (audioFocus.lost) return false
        voice.stop()
        voice.sayText(text)
        return true
    }

    /** Einführung zu: still sein, das Modell freigeben und den Fokus abgeben, wenn kein Lauf sie braucht. */
    fun closeDemo() {
        if (!demoOpen) return
        demoOpen = false
        voice.stop()
        if (!applied.voiceLoaded) voice.release()
        if (applied.focus == FocusIntent.NONE) audioFocus.abandon()
    }

    /** Ist [voiceId] gerade die gewählte Stimme der Engine? Quelle für das Abwählen vor dem Löschen. */
    fun isActiveVoice(voiceId: String): Boolean = voice.isActiveVoice(voiceId)

    /** Stimme entfernen: Modell freigeben, dann die Dateien löschen ([PhaseVoice.deleteVoice]). */
    fun deleteVoice(voiceId: String) = voice.deleteVoice(voiceId)

    /** Speicherdruck ohne laufenden Lauf: das Modell der neuronalen Stimme freigeben (S-45). */
    fun trimMemory() {
        if (!applied.voiceLoaded && !demoOpen) voice.release()
    }

    private data class Inputs(val state: EngineState, val muted: Boolean, val lost: Boolean, val cues: CueSettings, val voiceMuted: Boolean)

    /** Eine Stimme, deren Modell noch lädt, gilt als nicht bereit: Bis dahin führt der Wechselton (RN-43 #3). */
    private fun caps() = AudioCapabilities(voiceReady = voice.available && !voice.loading, waveSupported = hapticPlayer.waveSupported)

    private fun onInputs(i: Inputs) {
        val state = i.state
        when (state) {
            is EngineState.Preparing -> plan = state.plan
            is EngineState.Active -> plan = state.plan
            else -> Unit
        }
        // Neuer Lauf („Nochmal“, anderer Start): Ein noch klingender Gong blendet aus.
        val nowPreparing = state is EngineState.Preparing
        if (nowPreparing && !preparing) tonePlayer.silenceGong()
        preparing = nowPreparing
        // Welle anhalten in Pause, Countdown und ohne Lauf; am Ende nicht (dort spielt das Doppel-Muster).
        // Lautstärke nur während eines Laufs beobachten; bei jedem Zustand einmal nachfragen (falls ein Gerät die Einstellung nicht schreibt).
        // Ein Telefonat pausiert die Übung (E3); bei jedem Zustand einmal nachfragen, falls Android den Modus nicht meldet (vor API 31)
        // oder ein Telefonat noch nicht gemeldet ist (Countdown, offenes Halten).
        if (state is EngineState.Preparing || state is EngineState.Active) {
            volume.watch()
            volume.check()
            calls.watch { engine?.pauseForCall() == true }
        } else {
            volume.stop()
            calls.stop()
        }
        val halt = state is EngineState.Idle || nowPreparing || (state is EngineState.Active && state.paused)
        if (halt && !waveHalted && i.cues.haptics && i.cues.hapticWave) hapticPlayer.stopWave()
        waveHalted = halt
        updateNotice(state, i.cues)

        val next = audioIntent(state, i.cues, i.muted, i.lost, caps(), i.voiceMuted)
        if (next == applied) return
        val prev = applied
        // Welle in der Sitzung ausgeschaltet (Wort-Schalter, G6): Die laufende Welle endet jetzt, nicht erst mit der Phase.
        if (prev.haptics == HapticIntent.WAVE && next.haptics != HapticIntent.WAVE && !halt) hapticPlayer.stopWave()
        // Vor den Nebenwirkungen setzen: Ein Fokus-Rückruf darf hier wieder hereinkommen.
        applied = next
        applyVoice(prev, next)
        applyUnplug(prev, next)
        applyContinuous(prev, next)
        applyFocus(prev, next)
    }

    private fun applyVoice(prev: AudioIntent, next: AudioIntent) {
        if (next.voiceLoaded && !prev.voiceLoaded) voice.prepare()
        if (!next.voiceLoaded && prev.voiceLoaded && !demoOpen) {
            voice.stop()
            voice.release()
        }
    }

    private fun applyUnplug(prev: AudioIntent, next: AudioIntent) {
        if (next.watchUnplug == prev.watchUnplug) return
        if (next.watchUnplug) unplug.watch { engine?.onUnplugged() } else unplug.stop()
    }

    private fun applyContinuous(prev: AudioIntent, next: AudioIntent) {
        if (next.continuous == prev.continuous) return
        when (next.continuous) {
            ToneIntent.OFF -> if (continuousPlayer.isRunning) {
                // Erst ausblenden, dann den Thread beenden: kein harter Schnitt.
                continuousPlayer.mute()
                toneStop = scope.launch {
                    delay(FADE_OUT_MS)
                    continuousPlayer.stop()
                }
            }

            ToneIntent.SILENT -> {
                toneStop?.cancel()
                continuousPlayer.start()
                continuousPlayer.mute()
            }

            ToneIntent.AUDIBLE -> {
                toneStop?.cancel()
                continuousPlayer.start()
                continuousPlayer.unmute()
            }
        }
    }

    private fun applyFocus(prev: AudioIntent, next: AudioIntent) {
        if (next.focus == prev.focus) return
        focusRelease?.cancel()
        when (next.focus) {
            FocusIntent.HOLD -> audioFocus.request()

            FocusIntent.NONE -> audioFocus.abandon()

            // Ein noch klingender Abschluss-Gong behält den Fokus bis zu seinem Ausklang (B5).
            FocusIntent.PER_SOUND -> releaseFocusAfter(if (prev.focus == FocusIntent.NONE) 0L else gongTailMs())

            // Bleibt bis [close], wenn der Kern den Halter nach dem Ausklang freigibt (B5, B12).
            FocusIntent.UNTIL_TAIL -> Unit
        }
    }

    /** In der Stille: Fokus für einen Klang, danach wieder frei (ZT-03). */
    private fun releaseFocusAfter(ms: Long) {
        focusRelease?.cancel()
        focusRelease = scope.launch {
            delay(ms)
            if (applied.focus == FocusIntent.PER_SOUND) audioFocus.abandon()
        }
    }

    /**
     * Fokus vor einem hörbaren Klang; ein abgelehnter oder nach einem Anruf freier Fokus wird so beim
     * nächsten Klang neu angefragt (AUDIO-02). false = ein Anruf oder eine andere App hält ihn.
     */
    private fun focusForSound(holdMs: Long): Boolean {
        audioFocus.request()
        if (applied.focus == FocusIntent.PER_SOUND) releaseFocusAfter(holdMs)
        return !audioFocus.lost
    }

    private fun onEvent(event: EngineEvent) {
        val e = engine ?: return
        when (event) {
            is EngineEvent.PhaseStarted -> onPhase(event, e.muted.value, e.voiceMuted.value)

            is EngineEvent.PhaseEndingSoon -> onEnding(event.type, e.muted.value, e.voiceMuted.value)

            is EngineEvent.Gong -> {
                if (event.kind == GongKind.BREATH_FINISH) {
                    // Die Stimme schweigt vor dem Abschluss-Gong (AUDIO-03); das Doppel-Muster kommt immer.
                    voice.stop()
                    hapticPlayer.play(CueEvent.FINISH, enabled = cues.value.haptics)
                }
                // Mit freiem Fokus gefragt: Kommt er zurück, klingt der Gong (siehe focusForSound).
                if (gongAudible(event.kind, plan, e.muted.value, focusLost = false) && focusForSound(gongTailMs())) {
                    tonePlayer.play(CueEvent.FINISH)
                }
            }

            // Der Plan trägt die Sätze der Wahl; ohne Stimme schweigt der Satz, ohne den Fokus anderer Apps zu nehmen.
            is EngineEvent.Speak -> if (!e.muted.value && speechAvailable.value && focusForSound(SPEECH_FOCUS_MS)) voice.sayText(event.text)

            EngineEvent.StopSpeech -> voice.stop()

            is EngineEvent.SegmentChanged -> Unit
        }
    }

    /**
     * Beginn einer Atemphase (auch beim Fortsetzen mitten in ihr, dann ohne Wechselton und Ansage). Bei „Beim Atmen dunkel“
     * ([dark]) ruht die Stimme nach den ersten Atemzügen, das Nachatmen wird eine Stufe, Halten auf Wunsch hörbar ([darkCueAt]).
     */
    private fun onPhase(event: EngineEvent.PhaseStarted, muted: Boolean, voiceMuted: Boolean) {
        val plan = plan ?: return
        val audio = event.audio
        val fresh = event.fresh
        val dark = dark.value
        val rests = voiceRestsAt(dark, event.breath, othersLeadWith(cues.value, muted))
        val intent = phaseStartIntent(plan, cues.value, muted, focusLost = false, caps = caps(), voiceMuted = voiceMuted, voiceRests = rests)
        val extra = darkCueAt(PhaseMoment.START, audio.type, intent, dark, darkGuide.value)
        val step = extra.pulse == DarkPulse.STEP
        val cue = audio.type.toCueEvent()
        val phaseMs = audio.durationMs.takeIf { !audio.open }
        // Welle: folgt dem Füllstand, auch beim Fortsetzen mitten in der Phase; die Stufe des Nachatmens ersetzt sie (R2).
        val level = audio.level
        if (intent.haptics == HapticIntent.WAVE && !audio.open && level != null && !step) {
            hapticPlayer.wave(level.from, level.to, audio.durationMs, audio.elapsedMs, enabled = true, ease = BreathEase.of(audio.type))
        }
        // Halten bleibt ein Impuls; Ein- und Ausatmen trägt die Welle selbst.
        val waveCarries = intent.haptics == HapticIntent.WAVE && (cue == CueEvent.INHALE || cue == CueEvent.EXHALE)
        when {
            fresh && step -> hapticPlayer.topUpStep(enabled = true)
            fresh && intent.haptics != HapticIntent.OFF && !waveCarries -> hapticPlayer.play(cue, enabled = true)
        }
        if (fresh && intent.phaseTones && focusForSound(0L)) tonePlayer.play(cue, phaseMs)
        if (fresh && extra.tone && focusForSound(0L)) tonePlayer.play(cue, phaseMs)
        if (intent.phaseWords) announce(audio, intent)
        if (intent.continuous != ToneIntent.OFF) {
            if (intent.focus == FocusIntent.HOLD) audioFocus.request()
            continuousPlayer.onPhase(
                audio.type,
                audio.durationMs,
                audio.open,
                raiseGain = applied.continuous == ToneIntent.AUDIBLE,
                level = audio.level,
                elapsedMs = audio.elapsedMs,
                // Mit Dauerton lehnt sich der Ton am Ende eines festen Haltens zur Folgephase (P4b, E10), nicht nur bei „dunkel“.
                next = audio.next,
                lean = darkGuide.value.toneLean,
                // Neue Phase übernimmt das Lehnen, auch wenn der Kern sie ein paar ms spät meldet (elapsedMs > 0).
                fresh = fresh,
            )
        }
    }

    /** Vorankündigung 1 s vor dem Wechsel ([EngineEvent.PhaseEndingSoon]): nur bei „Beim Atmen dunkel“, nach [darkCueAt]. */
    private fun onEnding(type: PhaseType, muted: Boolean, voiceMuted: Boolean) {
        val plan = plan ?: return
        if (!dark.value) return
        val intent = phaseStartIntent(plan, cues.value, muted, focusLost = audioFocus.lost, caps = caps(), voiceMuted = voiceMuted)
        val extra = darkCueAt(PhaseMoment.ENDING, type, intent, dark = true, darkGuide.value)
        if (extra.pulse == DarkPulse.NOTICE) hapticPlayer.notice(enabled = true)
        if (extra.tone && focusForSound(0L)) tonePlayer.playNotice()
    }

    /** Das Wort zur Phase, oder – zu kurz für ein Wort – der Wechselton, wenn er sonst klänge. */
    private fun announce(audio: PhaseAudio, intent: AudioIntent) {
        val word = PhaseWord.at(audio.type, audio.durationMs, audio.open, audio.elapsedMs)
        val realStart = audio.open || audio.elapsedMs == 0L
        if (word == null && !(realStart && intent.wordFallbackTone)) return
        if (!focusForSound(0L)) return
        if (word != null) voice.say(word) else tonePlayer.play(audio.type.toCueEvent(), audio.durationMs.takeIf { !audio.open })
    }

    /** Hinweis und einmal dreimal kurz vibrieren, wenn der Ton verloren geht (auch nach Wechsel der Ursache). */
    private fun updateNotice(state: EngineState, cfg: CueSettings) {
        val loss = noticeableSoundLoss(state, cfg)
        if (loss == null) {
            _notice.value = null
            return
        }
        val inSilence = (state as EngineState.Active).current is Segment.Silence
        val current = _notice.value
        if (current != null && current.loss == loss) {
            if (current.inSilence != inSilence) _notice.value = current.copy(inSilence = inSilence)
            return
        }
        _notice.value = SoundLossNotice(loss, call = loss == SoundLoss.FOCUS && inCall(), inSilence = inSilence)
        hapticPlayer.soundLossNotice(enabled = cfg.haptics)
    }

    /** Ein Anruf (auch VoIP oder Klingeln) hält den Ton; liest nur den Audio-Modus, keine Berechtigung. */
    private fun inCall(): Boolean = audioManager?.mode?.let { it in CALL_MODES } == true

    private companion object {
        /** Deckt die 60-ms-Ausblende des Dauertons plus Puffer-Latenz ab (wie in 2.11). */
        const val FADE_OUT_MS = 320L

        /** So lange hält ein Satz der Stille den Fokus; die Sätze sind kurz, der Abstand mindestens 20 s. */
        const val SPEECH_FOCUS_MS = 15_000L

        val CALL_MODES = setOf(AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION, AudioManager.MODE_RINGTONE)
    }
}
