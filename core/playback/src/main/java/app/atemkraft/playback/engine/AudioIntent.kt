package app.atemkraft.playback.engine

import app.atemkraft.data.CueSettings
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode

/**
 * Audio-Fokus (AUDIO-02): [NONE] abgeben bzw. nicht anfordern; [PER_SOUND] nur für den einzelnen Gong
 * oder Satz anfordern (Stille, ZT-03); [HOLD] halten, solange etwas klingen kann; [UNTIL_TAIL] halten, bis
 * der End-Gong ab [EngineState.Finished.atMs] ausgeklungen ist (B5).
 */
enum class FocusIntent { NONE, PER_SOUND, HOLD, UNTIL_TAIL }

/** Dauerton: [OFF] ausblenden und Thread beenden; [SILENT] läuft stumm mit (Tonhöhe folgt weiter); [AUDIBLE] hörbar. */
enum class ToneIntent { OFF, SILENT, AUDIBLE }

/** Vibration: [PULSES] je Wechsel, [WAVE] folgt dem Füllstand (Ein- und Ausatmen tragen die Welle, Halten bleibt Impuls). */
enum class HapticIntent { OFF, PULSES, WAVE }

/** Was das Gerät kann; die Adapter melden es, entscheiden aber nichts. */
data class AudioCapabilities(val voiceReady: Boolean = true, val waveSupported: Boolean = true)

/**
 * Was in einem Zustand klingt, vibriert und spricht (Regel 9). Die Adapter führen es aus: Wechselton bzw.
 * Ansage zu [EngineEvent.PhaseStarted] mit `fresh`, Gong zu [EngineEvent.Gong], Satz zu [EngineEvent.Speak].
 * Ist eine Phase zu kurz für ein Wort, gilt bei [phaseWords] der Wechselton, sofern [phaseTones] ohne Ansage
 * gälte ([wordFallbackTone]).
 */
data class AudioIntent(
    val focus: FocusIntent = FocusIntent.NONE,
    val phaseTones: Boolean = false,
    val phaseWords: Boolean = false,
    val wordFallbackTone: Boolean = false,
    val continuous: ToneIntent = ToneIntent.OFF,
    val haptics: HapticIntent = HapticIntent.OFF,
    val gongs: Boolean = false,
    val guidance: Boolean = false,
    /** Stimme geladen halten: eine je Plan, über den Übergang Atmen → Stille hinweg (B6). */
    val voiceLoaded: Boolean = false,
    /** Kopfhörer abgezogen melden (S-48), nur während eines Laufs. */
    val watchUnplug: Boolean = false,
)

/**
 * Rein und tabellarisch testbar: Ton, Haptik, Stimme und Fokus aus Zustand, Einstellungen, Stummschalter
 * und Fokusverlust. Stummschalter und Fokusverlust nehmen nur den Ton, nie die Vibration. Beim Atmen nimmt der
 * Stummschalter „Ton“ nur die Töne (Wechselton, Dauerton, Abschluss-Gong), nicht die Worte der Stimme
 * (Entscheidung 2026-12-02, sinne §3); die Stimme schweigt bei Fokusverlust und bei [voiceMuted] (Kopfhörer ab).
 * In der Stille nimmt „Ton“ weiter Gong und Sätze – dort gibt es keinen eigenen Schalter für die Stimme.
 * [voiceRests]: Die Stimme sagt diese Phase nicht an, obwohl sie an ist („Beim Atmen dunkel“ nach den ersten Atemzügen,
 * [voiceRestsAt]); dann führt wie ohne Stimme der Wechselton. Geladen bleibt sie („Wo bin ich?“ antwortet weiter).
 */
fun audioIntent(
    state: EngineState,
    cues: CueSettings,
    muted: Boolean,
    focusLost: Boolean,
    caps: AudioCapabilities = AudioCapabilities(),
    voiceMuted: Boolean = false,
    voiceRests: Boolean = false,
): AudioIntent {
    val silent = muted || focusLost
    val speechOn = cues.speakPhases && caps.voiceReady
    return when (state) {
        EngineState.Idle -> AudioIntent()

        is EngineState.Preparing -> AudioIntent(
            // Im Countdown klingt nichts; der Dauerton läuft schon stumm an, wenn zuerst geatmet wird.
            continuous = if (cues.soundMode == SoundMode.CONTINUOUS && state.plan.segments.firstOrNull() is Segment.Breath) ToneIntent.SILENT else ToneIntent.OFF,
            voiceLoaded = needsVoice(state.plan, cues),
            watchUnplug = true,
        )

        is EngineState.Active -> when (state.current) {
            is Segment.Breath -> {
                val playing = !state.paused
                val audible = playing && !silent
                val words = speechOn && !voiceRests
                val speaking = playing && words && !focusLost && !voiceMuted
                val tones = !muted && cues.soundMode != SoundMode.OFF
                AudioIntent(
                    focus = if (playing && (tones || (speechOn && !voiceMuted))) FocusIntent.HOLD else FocusIntent.NONE,
                    phaseTones = audible && cues.soundMode == SoundMode.CUES && !words,
                    phaseWords = speaking,
                    wordFallbackTone = speaking && audible && cues.soundMode == SoundMode.CUES,
                    continuous = when {
                        cues.soundMode != SoundMode.CONTINUOUS -> ToneIntent.OFF
                        audible -> ToneIntent.AUDIBLE
                        else -> ToneIntent.SILENT
                    },
                    haptics = when {
                        !cues.haptics || !playing -> HapticIntent.OFF
                        cues.hapticWave && caps.waveSupported -> HapticIntent.WAVE
                        else -> HapticIntent.PULSES
                    },
                    // Der Abschluss-Gong der Atemübung klingt in beiden Ton-Modi; der Plan sagt, ob (finishGong).
                    gongs = (state.current as Segment.Breath).finishGong && !silent,
                    voiceLoaded = needsVoice(state.plan, cues),
                    watchUnplug = true,
                )
            }

            is Segment.Silence -> AudioIntent(
                // Fokus nur für den einzelnen Gong oder Satz, nicht durch die ganze Stille (ZT-03).
                focus = if (!state.paused && !muted) FocusIntent.PER_SOUND else FocusIntent.NONE,
                // Gongs der Stille hängen am Plan (Start, Intervall, Ende), nicht am Ton-Modus.
                gongs = !silent,
                guidance = !state.paused && !silent,
                voiceLoaded = needsVoice(state.plan, cues),
                watchUnplug = true,
            )
        }

        is EngineState.Finishing -> endIntent(state.endGong, state.tailMs, cues, muted, silent)

        is EngineState.Finished -> endIntent(state.endGong, state.tailMs, cues, muted, silent)
    }
}

/**
 * Ende: Fokus bis zum Ausklang nur, wenn der End-Gong wirklich klingt. Ob er klingt, hat der Kern beim
 * Ende entschieden ([EngineState.Finishing.tailMs] > 0; „Zum Einschlafen“ hat keinen).
 */
private fun endIntent(endGong: GongKind?, tailMs: Long, cues: CueSettings, muted: Boolean, silent: Boolean): AudioIntent {
    val ringing = endGong != null && tailMs > 0L
    return AudioIntent(
        focus = if (ringing && !muted) FocusIntent.UNTIL_TAIL else FocusIntent.NONE,
        gongs = ringing && !silent,
        // Das Doppel-Muster des Abschlusses einer Atemübung.
        haptics = if (endGong == GongKind.BREATH_FINISH && cues.haptics) HapticIntent.PULSES else HapticIntent.OFF,
    )
}

private fun needsVoice(plan: SessionPlan, cues: CueSettings): Boolean = plan.segments.any { seg ->
    when (seg) {
        is Segment.Breath -> cues.speakPhases
        is Segment.Silence -> seg.speech.isNotEmpty()
    }
}

/**
 * Bildschirm an (B10, eine Politik statt zweier): im Countdown und im Lauf, außer in einer Stille „Zum
 * Einschlafen“; am Ende-Screen entscheidet die Oberfläche selbst.
 */
val EngineState.keepsScreenOn: Boolean
    get() = when (this) {
        is EngineState.Preparing -> true
        is EngineState.Active -> (current as? Segment.Silence)?.sleepEnding != true
        else -> false
    }

/**
 * Was zu Beginn einer Atemphase klingt ([EngineEvent.PhaseStarted]): [audioIntent] eines laufenden,
 * nicht pausierten Atem-Segments von [plan]. Ereignisse und Zustand kommen getrennt beim Adapter an;
 * der erste Phasenbeginn kommt noch vor dem ersten `Active`. So hängt der Ton nicht davon ab, welchen
 * Zustand der Adapter gerade zuletzt gesehen hat.
 */
fun phaseStartIntent(
    plan: SessionPlan,
    cues: CueSettings,
    muted: Boolean,
    focusLost: Boolean,
    caps: AudioCapabilities = AudioCapabilities(),
    voiceMuted: Boolean = false,
    voiceRests: Boolean = false,
): AudioIntent {
    val i = plan.segments.indexOfFirst { it is Segment.Breath }
    if (i < 0) return AudioIntent()
    val running = EngineState.Active(plan, i, 0, null, 0L, 0L, paused = false, waiting = false, activeMs = 0L, progress = 0f, muted = muted)
    return audioIntent(running, cues, muted, focusLost, caps, voiceMuted, voiceRests)
}

/**
 * „Beim Atmen dunkel“ (R2, Entscheidung 2026-12-02): Die Stimme sagt die Phasen nur in den ersten [DARK_VOICE_BREATHS]
 * Atemzügen an ([EngineEvent.PhaseStarted.breath]); danach führen Welle und Ton, die Stimme schweigt bis „Wo bin ich?“.
 * Nur, wenn etwas anderes führt ([othersLead]: Vibration an oder Töne hörbar, [othersLeadWith]) – ist die Stimme der einzige
 * Kanal, spricht sie weiter, sonst bliebe man im Dunkeln ohne Führung.
 */
fun voiceRestsAt(dark: Boolean, breath: Int, othersLead: Boolean = true): Boolean = dark && othersLead && breath > DARK_VOICE_BREATHS

/** Führt beim Atmen neben der Stimme noch etwas ([voiceRestsAt]): die Vibration oder Töne, die nicht stumm sind. */
fun othersLeadWith(cues: CueSettings, muted: Boolean): Boolean = cues.haptics || (!muted && cues.soundMode != SoundMode.OFF)

/** So viele Atemzüge sagt die Stimme bei „Beim Atmen dunkel“ an (R2). */
const val DARK_VOICE_BREATHS = 3

/** Vorankündigung des Wechsels bei „Beim Atmen dunkel“ (R2): [OFF], ein [PULSE] oder Impuls und leiser Ton ([PULSE_TONE]). */
enum class EndingCue { OFF, PULSE, PULSE_TONE }

/**
 * Wie „Beim Atmen dunkel“ Halten und Wechsel spüren lässt (R2), dazu das Ende eines Haltens für geschlossene Augen ([toneLean]). Die
 * Werte ab Werk sind die Vorgabe; nur der Prüfstand des Debug-Builds stellt andere ein, im Speicher, nie gespeichert (Paket 5 löscht
 * die übrigen nach der Wahl am Gerät).
 *
 * - [holdTone]: Halten beginnt mit dem Impuls und zusätzlich mit dem Halte-Ton, wo sonst keiner klänge (Dauerton).
 * - [ending]: Vorankündigung 1 s vor dem Wechsel.
 * - [endingEveryPhase]: Vorankündigung vor jedem Wechsel statt nur am Ende des Haltens (dort ändert sich sonst nichts).
 * - [toneLean]: Der Dauerton lehnt sich in den letzten 800 ms eines festen Haltens zur Folgephase (Zielgerade 3.0, P4b, E10;
 *   `ContinuousTonePlayer.leanLn`). Gilt mit Dauerton immer, auch ohne „Beim Atmen dunkel“; die Töne bleiben, wie sie sind.
 */
data class DarkGuide(
    val holdTone: Boolean = false,
    val ending: EndingCue = EndingCue.PULSE,
    val endingEveryPhase: Boolean = false,
    val toneLean: Boolean = true,
)

/** Augenblick einer Atemphase, zu dem „Beim Atmen dunkel“ etwas spüren lässt: ihr Beginn oder 1 s vor ihrem Ende. */
enum class PhaseMoment { START, ENDING }

/** Impuls bei „Beim Atmen dunkel“: [STEP] die Stufe des Nachatmens (W7), [NOTICE] die Vorankündigung. */
enum class DarkPulse { STEP, NOTICE }

/** Was „Beim Atmen dunkel“ zusätzlich spüren ([pulse]) und hören ([tone]) lässt; leer = nichts über den Phasenbeginn hinaus. */
data class DarkCue(val pulse: DarkPulse? = null, val tone: Boolean = false)

/**
 * Rein und tabellarisch testbar (R2): was „Beim Atmen dunkel“ zu [moment] einer Phase [type] über den gewöhnlichen
 * Phasenbeginn ([intent] aus [phaseStartIntent]) hinaus spüren und hören lässt. Ohne [dark] nichts.
 *
 * - **Beginn:** Das Nachatmen (1 s, zu kurz für ein Wort, W7) wird eine fühlbare Stufe statt eines gewöhnlichen Impulses bzw.
 *   eines Stücks Welle. Halten beginnt wie immer mit seinem Impuls; mit [DarkGuide.holdTone] dazu der Halte-Ton, aber nur,
 *   wo sonst weder Ton noch Wort klänge.
 * - **Vorankündigung** ([EngineEvent.PhaseEndingSoon]): ein kurzer, leichter Impuls, mit [EndingCue.PULSE_TONE] dazu ein
 *   leiser Ton – nach Vorgabe nur am Ende des Haltens. Mitten in einer Welle kein Impuls: Er bräche sie ab.
 *
 * Vibration nur mit eingeschalteter Vibration, Töne nur, wo Töne gerade klingen dürfen ([tonesAudible]).
 */
fun darkCueAt(moment: PhaseMoment, type: PhaseType, intent: AudioIntent, dark: Boolean, guide: DarkGuide = DarkGuide()): DarkCue {
    if (!dark) return DarkCue()
    val haptic = intent.haptics != HapticIntent.OFF
    val hold = type == PhaseType.HOLD_FULL || type == PhaseType.HOLD_EMPTY
    return when (moment) {
        PhaseMoment.START -> when {
            type == PhaseType.INHALE_TOP_UP -> DarkCue(pulse = DarkPulse.STEP.takeIf { haptic })
            hold -> DarkCue(tone = guide.holdTone && tonesAudible(intent) && !intent.phaseTones && !intent.phaseWords)
            else -> DarkCue()
        }

        PhaseMoment.ENDING -> {
            if (guide.ending == EndingCue.OFF || (!hold && !guide.endingEveryPhase)) return DarkCue()
            val waving = intent.haptics == HapticIntent.WAVE && !hold && type != PhaseType.REST
            DarkCue(
                pulse = DarkPulse.NOTICE.takeIf { haptic && !waving },
                tone = guide.ending == EndingCue.PULSE_TONE && tonesAudible(intent),
            )
        }
    }
}

/** Dürfen beim Atmen gerade Töne klingen (Wechselton, Ersatz-Ton des Worts oder hörbarer Dauerton)? */
fun tonesAudible(intent: AudioIntent): Boolean = intent.phaseTones || intent.wordFallbackTone || intent.continuous == ToneIntent.AUDIBLE

/**
 * Klingt ein Gong ([EngineEvent.Gong])? Dieselbe Regel wie `gongs` in [audioIntent], unabhängig vom
 * zuletzt gesehenen Zustand (der Start-Gong der Stille kommt vor ihrem ersten `Active`): Stummschalter
 * und Fokusverlust nehmen jeden Gong, der Abschluss-Gong der Atemübung klingt nur mit
 * [Segment.Breath.finishGong]; die Gongs der Stille hängen am Plan, nicht am Ton-Modus.
 */
fun gongAudible(kind: GongKind, plan: SessionPlan?, muted: Boolean, focusLost: Boolean): Boolean {
    if (muted || focusLost) return false
    return when (kind) {
        GongKind.BREATH_FINISH -> plan?.segments?.filterIsInstance<Segment.Breath>()?.any { it.finishGong } == true
        GongKind.START, GongKind.INTERVAL, GongKind.END -> true
    }
}

/**
 * Hätte das laufende Segment Ton (Entscheidung 2026-12-01: Tonverlust spürbar)? Atmen: Ton-Modus nicht
 * aus oder Ansage der Phasen; Stille: Gong oder Sätze im Plan. Ohne Ton fehlt auch nichts.
 */
fun wouldSound(state: EngineState.Active, cues: CueSettings): Boolean = when (val seg = state.current) {
    is Segment.Breath -> cues.soundMode != SoundMode.OFF || cues.speakPhases
    is Segment.Silence -> seg.startGong || seg.endGong || seg.gongEveryMs != null || seg.speech.isNotEmpty()
}

/**
 * Tonverlust, den die Person spüren soll (RN-43): nur unfreiwillig – ein Anruf oder eine andere App
 * ([SoundLoss.FOCUS]) oder abgezogene Kopfhörer ([SoundLoss.UNPLUGGED]) –, nur im laufenden Segment, und
 * nur, wenn es überhaupt Ton hätte. Den eigenen Stummschalter zeigt der Ton-Knopf, er braucht keinen
 * Hinweis. null = nichts fehlt.
 */
fun noticeableSoundLoss(state: EngineState, cues: CueSettings): SoundLoss? {
    val s = state as? EngineState.Active ?: return null
    val loss = s.soundLoss?.takeIf { it != SoundLoss.MUTED } ?: return null
    return loss.takeIf { wouldSound(s, cues) }
}

/**
 * Darf „Beim Atmen dunkel“ den Bildschirm abdunkeln (RN-19 #dunkel, adr-nachtrag §6 Regel 13)? Nur,
 * wenn etwas anderes als der Bildschirm führt: Ton, Stimme oder Vibration. Ob und wann (laufend, nicht
 * pausiert, nicht wartend, ab 5 s, nie mit Bedienhilfe), entscheidet die Oberfläche.
 */
fun darkAllowed(cues: CueSettings): Boolean = cues.soundMode != SoundMode.OFF || cues.speakPhases || cues.haptics
