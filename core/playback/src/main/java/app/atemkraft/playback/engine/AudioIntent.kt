package app.atemkraft.playback.engine

import app.atemkraft.data.CueSettings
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
 * und Fokusverlust. Stummschalter und Fokusverlust nehmen nur den Ton, nie die Vibration.
 */
fun audioIntent(
    state: EngineState,
    cues: CueSettings,
    muted: Boolean,
    focusLost: Boolean,
    caps: AudioCapabilities = AudioCapabilities(),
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
                AudioIntent(
                    focus = if (playing && !muted && (cues.soundMode != SoundMode.OFF || speechOn)) FocusIntent.HOLD else FocusIntent.NONE,
                    phaseTones = audible && cues.soundMode == SoundMode.CUES && !speechOn,
                    phaseWords = audible && speechOn,
                    wordFallbackTone = audible && speechOn && cues.soundMode == SoundMode.CUES,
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
