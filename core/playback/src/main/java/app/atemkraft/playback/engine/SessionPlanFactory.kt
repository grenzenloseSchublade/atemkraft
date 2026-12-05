package app.atemkraft.playback.engine

import app.atemkraft.data.CueSettings
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.AdjustDefaults
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.BREATH_BEFORE_MAX_MINUTES
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.MEDITATION_MAX_MINUTES
import app.atemkraft.domain.MEDITATION_MIN_MINUTES
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.adjusted
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.buildTimeline
import app.atemkraft.playback.planMeditationSpeech
import kotlin.random.Random

/**
 * Baut den [SessionPlan] aus Übung und Einstellungen (docs/spec/ablauf-kern.md: „den Plan baut die
 * Oberfläche bzw. ihr ViewModel“; der Kern kennt keine Einstellungen). Rein, ohne Android und ohne
 * Speicher: Die Oberfläche liest die Werte und reicht sie herein.
 *
 * **Stille nach dem Atmen** (RN-45a, RN-16, RN-24; ist-ziel AB-11, KL-3): eine eigene, feste Begleitung –
 * Gong am Anfang und am Ende, keine Sätze, nie „Zum Einschlafen“, kein Intervall-Gong. Sie erbt nichts
 * aus der Stille-Wahl außer der Dauer, wenn „Anpassen“ keine eigene hat. Die Tafel-Notiz geht hier
 * adr-nachtrag §6 Regel 12 vor („erbt“), wie es die Reihenfolge DECISIONS > Tafel-Notizen > Konzept will.
 */
object SessionPlanFactory {

    /** Dauer der Stille nach dem Atmen, wenn weder „Anpassen“ noch die Stille-Wahl eine feste Zeit hat (KL-3, Vorschlag). */
    const val SILENCE_AFTER_OPEN_FALLBACK_MINUTES = 5

    /**
     * So weit reicht die geplante Sprachanleitung einer offenen Stille (∞): so lange, wie der Service den
     * Wakelock höchstens verlängert. Der Plan ist sonst unendlich.
     */
    const val OPEN_SPEECH_HORIZON_MS = 12 * 60 * 60 * 1000L

    /**
     * Eine Atemübung, ggf. mit Stille danach: `[Breath]` oder `[Breath, Silence]`.
     *
     * @param overrides Die gespeicherte Anpassung der Übung („Anpassen“, je Übung); geklemmt wie auf der
     *   Detailseite von 2.11 (`SessionAdjustState.applyStored`).
     * @param silenceAfterByDefault Einstellung „Danach in die Stille“ (`SessionDisplay.silenceAfter`), gilt,
     *   wenn „Anpassen“ für diese Übung nichts gewählt hat.
     * @param stillness Die gespeicherte Stille-Wahl; nur ihre Dauer zählt hier (fest: ihre Minuten, ∞:
     *   [SILENCE_AFTER_OPEN_FALLBACK_MINUTES]).
     */
    fun breath(
        exercise: Exercise,
        overrides: IntervalOverrides?,
        cues: CueSettings,
        silenceAfterByDefault: Boolean,
        stillness: MeditationConfig,
        countdown: Boolean = true,
    ): SessionPlan {
        val adjusted = this.adjusted(exercise, overrides)
        val breath = breathSegment(exercise.id, adjusted, cues)
        val minutes = silenceAfterMinutes(adjusted, overrides, silenceAfterByDefault, stillness)
        return SessionPlan(listOfNotNull(breath, minutes.takeIf { it > 0 }?.let(::silenceAfterBreath)), countdown)
    }

    /**
     * Minuten der Stille nach [exercise]; 0 = keine. Nie nach Übungen, nach denen keine Stille folgen
     * darf ([Exercise.silenceAfterAllowed], Atmen im Gehen). Sonst die Wahl aus „Anpassen“ (0 = aus),
     * ohne Wahl die Einstellung mit der Dauer aus [stillnessMinutes].
     */
    fun silenceAfterMinutes(exercise: Exercise, overrides: IntervalOverrides?, silenceAfterByDefault: Boolean, stillness: MeditationConfig): Int {
        if (!exercise.silenceAfterAllowed) return 0
        overrides?.silence?.let { return it.coerceIn(AdjustLimits.SILENCE_MINUTES) }
        return if (silenceAfterByDefault) stillnessMinutes(stillness) else 0
    }

    /** Dauer der Stille-Wahl als feste Zeit: ihre Minuten, bei ∞ [SILENCE_AFTER_OPEN_FALLBACK_MINUTES] (KL-3). */
    fun stillnessMinutes(stillness: MeditationConfig): Int = when (stillness.mode) {
        MeditationMode.TIMED -> stillness.minutes.coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES)
        MeditationMode.FREE -> SILENCE_AFTER_OPEN_FALLBACK_MINUTES
    }

    /**
     * Stille nach dem Atmen mit eigener Begleitung (RN-45a „Gong am Anfang und am Ende, ohne Stimme“):
     * auch Ziel von „In die Stille“ ([SessionEngine.toSilence]) und vom Schalter „Danach in die Stille“
     * in der Pause ([SessionEngine.setSilenceTail]).
     */
    fun silenceAfterBreath(minutes: Int): Segment.Silence = Segment.Silence(
        durationMs = minutes.coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES) * MINUTE_MS,
        startGong = true,
        endGong = true,
        gongEveryMs = null,
        speech = emptyList(),
        sleepEnding = false,
    )

    /**
     * Stille aus der gespeicherten Stille-Wahl („Lieber nur Stille“ RN-1, „Stille beginnen“ RN-23), wie
     * im Meditations-Tab von 2.11: `[Silence]` mit Dauer oder ∞, Gong, Intervall-Gong, Anleitung als Bogen
     * bzw. Body-Scan ([planMeditationSpeech]) und „Zum Einschlafen“. Mit „Vorher atmen“
     * ([MeditationConfig.breathBeforeMinutes] > 0 und [before], die Resonanz-Atmung) davor ohne Bruch die
     * Atemübung: `[Breath, Silence]`, ein Lauf und ein Eintrag „Resonanz-Atmung → Stille“; beim Übergang
     * klingt nach Regel 6 nur ein Gong. Der Plan trägt [PlanOrigin.STILLNESS].
     *
     * Die Sätze plant sie nach der Wahl, nicht danach, ob gerade eine Stimme spricht: Die Sprachausgabe
     * des Geräts meldet sich erst nach dem Anbinden, ein schneller Start verlöre sonst die ganze Anleitung
     * (auch für „Nochmal“). Ob ein Satz klingt, entscheidet der Adapter beim Sprechen; was die Mitte zählt,
     * die Oberfläche mit der Stimme, die gerade da ist (2.11 prüfte erst nach dem Countdown).
     *
     * @param before Die Übung für „Vorher atmen“ (`ExerciseIds.BREATH_BEFORE`); null = ohne.
     * @param cues Ton-Modus für den Abschluss-Gong von „Vorher atmen“ ([finishGongAudible]).
     */
    fun stillness(
        config: MeditationConfig,
        before: Exercise? = null,
        cues: CueSettings = CueSettings(),
        random: Random = Random,
        countdown: Boolean = true,
    ): SessionPlan {
        val timed = config.mode == MeditationMode.TIMED
        val totalMs = if (timed) config.minutes.coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES) * MINUTE_MS else 0L
        // RN-24: „Zum Einschlafen“ nicht bei „∞ offen“ (2.11 ließ es zu; dort fehlte nur der End-Gong).
        val sleepEnding = config.sleepEnding && timed
        val spoken = config.speech
        val speech = if (spoken) {
            planMeditationSpeech(config.mode, totalMs, random, config.bodyScan, sleepEnding)
                .takeWhile { it.atMs <= OPEN_SPEECH_HORIZON_MS }
                .toList()
        } else {
            emptyList()
        }
        val silence = Segment.Silence(
            durationMs = totalMs.takeIf { timed },
            startGong = config.startEndGong,
            endGong = config.startEndGong,
            gongEveryMs = config.gongEveryMin?.takeIf { it > 0 }?.let { it * MINUTE_MS },
            speech = speech,
            sleepEnding = sleepEnding,
            guide = when {
                !spoken -> SilenceGuide.NONE
                config.bodyScan -> SilenceGuide.BODY_SCAN
                else -> SilenceGuide.SENTENCES
            },
        )
        val minutesBefore = config.breathBeforeMinutes.coerceIn(0, BREATH_BEFORE_MAX_MINUTES)
        val breath = before?.takeIf { minutesBefore > 0 }?.let { breathSegment(it.id, it.adjusted(SessionConfig(minutes = minutesBefore)), cues) }
        return SessionPlan(listOfNotNull(breath, silence), countdown, PlanOrigin.STILLNESS)
    }

    /**
     * [exercise] mit ihrer gespeicherten Anpassung ([sessionConfigOf]): Dauer, Takt und Kurve so, wie
     * ein Tipp sie startet. Eine Stelle für den Plan, den Raum und die Listen (Was dasteht, ist, was läuft).
     */
    fun adjusted(exercise: Exercise, overrides: IntervalOverrides?): Exercise = exercise.adjusted(sessionConfigOf(exercise, overrides))

    /**
     * Die gespeicherte Anpassung als [SessionConfig], nach derselben Regel wie die Detailseite von 2.11
     * (`SessionAdjustState.applyStored` und `config()`): Dauer in den Grenzen des Steppers, Phasenlängen
     * nur für Phasen, die die Übung hat, und nur, wenn eine von der Vorgabe abweicht. „Danach Stille“
     * steht nicht darin; das baut [breath] als eigenes Segment.
     */
    fun sessionConfigOf(exercise: Exercise, overrides: IntervalOverrides?): SessionConfig {
        if (overrides == null) return SessionConfig()
        val defaults = AdjustDefaults.of(exercise)
        val duration = overrides.duration?.coerceIn(defaults.durationRange)
        val inhale = defaults.inhale?.let { d -> overrides.inhale?.coerceIn(AdjustLimits.INHALE_S) ?: d }
        val hold = defaults.hold?.let { d -> overrides.hold?.coerceIn(AdjustLimits.HOLD_S) ?: d }
        val exhale = defaults.exhale?.let { d -> overrides.exhale?.coerceIn(AdjustLimits.EXHALE_S) ?: d }
        val base = if (defaults.roundBased) SessionConfig(rounds = duration) else SessionConfig(minutes = duration)
        val intervalsModified = inhale != defaults.inhale || hold != defaults.hold || exhale != defaults.exhale
        return if (!intervalsModified) {
            base
        } else {
            base.copy(inhaleSeconds = inhale?.toDouble(), exhaleSeconds = exhale?.toDouble(), holdSeconds = hold?.toDouble())
        }
    }

    /** Atem-Segment aus der schon angepassten Übung; [exerciseId] ist die Kennung vor der Anpassung. */
    private fun breathSegment(exerciseId: String, adjusted: Exercise, cues: CueSettings) = Segment.Breath(
        exerciseId = exerciseId,
        name = adjusted.name,
        family = adjusted.family,
        timeline = adjusted.buildTimeline(),
        rounds = adjusted.rounds,
        activating = adjusted.activating,
        finishGong = finishGongAudible(cues),
        // W2: die Kurve mit Stift zeichnet den Takt, der läuft – nicht den der unangepassten Übung.
        rhythm = adjusted.breathRhythm(),
        caution = adjusted.caution,
    )

    /** Der Abschluss-Gong der Atemübung klingt in beiden Ton-Modi, nicht bei „Aus“ (wie 2.11). */
    fun finishGongAudible(cues: CueSettings): Boolean = cues.soundMode != SoundMode.OFF

    private const val MINUTE_MS = 60_000L
}
