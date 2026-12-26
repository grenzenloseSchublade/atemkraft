package app.atemkraft.playback.engine

import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.AdjustDefaults
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.UsualLimits
import app.atemkraft.domain.adjusted

/** Was sich an einer Übung anpassen lässt (Blatt „Anpassen“, RN-16): Dauer bzw. Runden, die Phasen, die Stille danach. */
enum class AdjustField { DURATION, INHALE, HOLD, EXHALE, SILENCE }

/**
 * Anpassung einer Übung auf der Tafel (RN-16), rein und unveränderlich: dieselbe Regel wie die Detailseite
 * von 2.11 (`SessionAdjustState`), ohne Compose. Jeder Schritt gibt eine neue Anpassung zurück.
 *
 * „Angepasst“ ist kein Merker, sondern der Wertvergleich mit den [defaults]: Wer auf die Vorgaben
 * zurücksteppt, gilt wieder als unangepasst ([overrides] = null, die gespeicherte Anpassung wird gelöscht).
 * Gespeicherte und eigene Muster ändern ihre Phasen nur im Editor ([phasesInEditor], MUSTER-10); das Muster
 * des Tages behält seine Phasen wie in 2.11.
 *
 * „Danach Stille“ (Eigentümer 2026-11-24): [silenceDefault] kommt aus den Einstellungen (0 = aus, sonst die
 * Dauer der Stille-Wahl), null = keine Stille nach dieser Übung (Atmen im Gehen, [Exercise.silenceAfterAllowed]).
 * [silence] ist nur die eigene Wahl; null folgt der Vorgabe.
 *
 * Was dasteht, ist, was läuft: [config] ist dieselbe Konfiguration wie
 * [SessionPlanFactory.sessionConfigOf] mit [overrides], [silenceMinutes] dieselbe Zahl wie
 * [SessionPlanFactory.silenceAfterMinutes] (`ExerciseAdjustmentTest`).
 */
data class ExerciseAdjustment(
    val defaults: AdjustDefaults,
    val duration: Int,
    val inhale: Int?,
    val hold: Int?,
    val exhale: Int?,
    val silence: Int?,
    val silenceDefault: Int?,
    val phasesInEditor: Boolean,
) {
    /** Lassen sich hier Phasen anpassen (Aufklapper „Phasen anpassen“)? Nicht bei Mustern und nicht bei Stufen. */
    val phasesShown: Boolean
        get() = !phasesInEditor && (defaults.inhale != null || defaults.hold != null || defaults.exhale != null)

    /** Weicht eine Phasenlänge von der Vorgabe ab? */
    val intervalsModified: Boolean
        get() = inhale != defaults.inhale || hold != defaults.hold || exhale != defaults.exhale

    /** Weicht „Danach Stille“ von der Vorgabe ab? */
    val silenceModified: Boolean
        get() = silenceDefault != null && silence != null && silence != silenceDefault

    /** Weicht irgendetwas von der Vorgabe ab (dann ist ↺ bedienbar)? */
    val modified: Boolean
        get() = duration != defaults.duration || intervalsModified || silenceModified

    /** Länger bzw. mehr Runden als üblich: Das Blatt fragt, ob das so gewollt ist; gesperrt wird nichts. */
    val durationUnusual: Boolean
        get() = duration > defaults.usualDuration

    /** Selbst gewählte, sehr lange Phasen: ebenfalls nur ein Hinweis. */
    val phasesUnusual: Boolean
        get() = phasesShown && intervalsModified &&
            ((inhale ?: 0) > UsualLimits.INHALE_S || (hold ?: 0) > UsualLimits.HOLD_S || (exhale ?: 0) > UsualLimits.EXHALE_S)

    /**
     * Was gespeichert wird (`iv_<id>_*`); null = alles auf Vorgabe, gespeicherte Anpassung löschen. Die
     * eigene Stille-Wahl bleibt, solange sie von der Vorgabe abweicht oder die Vorgabe fehlt.
     */
    val overrides: IntervalOverrides?
        get() = if (modified) IntervalOverrides(duration, inhale, hold, exhale, silence?.takeIf { silenceDefault == null || it != silenceDefault }) else null

    /** Minuten Stille nach der Übung, die gilt: eigene Wahl oder Vorgabe; 0 = keine (auch ohne Stille-Zeile). */
    val silenceMinutes: Int
        get() = silenceDefault?.let { default -> silence ?: default } ?: 0

    /**
     * Die Anpassung für den Start: Runden bzw. Minuten, Phasenlängen nur, wenn sie von der Vorgabe abweichen.
     * Ohne Abweichung die leere Konfiguration, wie [SessionPlanFactory.sessionConfigOf] ohne Gespeichertes.
     */
    fun config(): SessionConfig {
        if (!modified) return SessionConfig()
        val base = if (defaults.roundBased) SessionConfig(rounds = duration) else SessionConfig(minutes = duration)
        return if (intervalsModified) {
            base.copy(inhaleSeconds = inhale?.toDouble(), exhaleSeconds = exhale?.toDouble(), holdSeconds = hold?.toDouble())
        } else {
            base
        }
    }

    /** [exercise] so, wie diese Anpassung sie startet. */
    fun adjusted(exercise: Exercise): Exercise = exercise.adjusted(config())

    /** Der Wert eines Felds; null, wenn die Übung es nicht hat (Phase fehlt, keine Stille danach). */
    fun value(field: AdjustField): Int? = when (field) {
        AdjustField.DURATION -> duration
        AdjustField.INHALE -> inhale
        AdjustField.HOLD -> hold
        AdjustField.EXHALE -> exhale
        AdjustField.SILENCE -> silenceDefault?.let { silenceMinutes }
    }

    /** Die Vorgabe eines Felds (für „angepasst“ am Wert). */
    fun defaultOf(field: AdjustField): Int? = when (field) {
        AdjustField.DURATION -> defaults.duration
        AdjustField.INHALE -> defaults.inhale
        AdjustField.HOLD -> defaults.hold
        AdjustField.EXHALE -> defaults.exhale
        AdjustField.SILENCE -> silenceDefault
    }

    /** Trägt das Feld „angepasst“? */
    fun isModified(field: AdjustField): Boolean = value(field) != null && value(field) != defaultOf(field)

    /** Grenzen des Steppers eines Felds (technisch, [AdjustLimits]; Stille: 0 = aus). */
    fun range(field: AdjustField): IntRange = when (field) {
        AdjustField.DURATION -> defaults.durationRange
        AdjustField.INHALE -> AdjustLimits.INHALE_S
        AdjustField.HOLD -> AdjustLimits.HOLD_S
        AdjustField.EXHALE -> AdjustLimits.EXHALE_S
        AdjustField.SILENCE -> AdjustLimits.SILENCE_MINUTES
    }

    /** Geht ein Schritt um [delta] (an den Grenzen gesperrt; Phasen nicht bei [phasesInEditor])? */
    fun canStep(field: AdjustField, delta: Int): Boolean {
        val value = value(field) ?: return false
        if (phasesInEditor && field in PHASES) return false
        return value + delta in range(field)
    }

    /** Ein Schritt um [delta]; geht er nicht ([canStep]), bleibt alles, wie es ist. */
    fun step(field: AdjustField, delta: Int): ExerciseAdjustment {
        if (!canStep(field, delta)) return this
        val next = checkNotNull(value(field)) + delta
        return when (field) {
            AdjustField.DURATION -> copy(duration = next)

            AdjustField.INHALE -> copy(inhale = next)

            AdjustField.HOLD -> copy(hold = next)

            AdjustField.EXHALE -> copy(exhale = next)

            // Der Wert der Vorgabe heißt wieder „folgt der Vorgabe“.
            AdjustField.SILENCE -> copy(silence = next.takeIf { it != silenceDefault })
        }
    }

    /** Alles zurück auf die Vorgaben der Übung (↺); die Vorgabe der Stille bleibt. */
    fun reset(): ExerciseAdjustment = copy(
        duration = defaults.duration,
        inhale = defaults.inhale,
        hold = defaults.hold,
        exhale = defaults.exhale,
        silence = null,
    )

    companion object {
        private val PHASES = setOf(AdjustField.INHALE, AdjustField.HOLD, AdjustField.EXHALE)

        /**
         * Die Anpassung von [exercise] aus der gespeicherten [stored] (kommt aus dem DataStore, auch aus einem
         * Import): geklemmt wie `SessionAdjustState.applyStored`, damit nichts die Grenzen der Stepper umgeht. Bei
         * gespeicherten und eigenen Mustern gilt davon nur Dauer und Stille.
         */
        fun of(exercise: Exercise, stored: IntervalOverrides?, silenceDefault: Int?): ExerciseAdjustment {
            val defaults = AdjustDefaults.of(exercise)
            val phasesInEditor = exercise.generated && exercise.id != ExerciseIds.DAILY
            val phases = stored?.takeIf { !phasesInEditor }
            val allowed = silenceDefault?.takeIf { exercise.silenceAfterAllowed && exercise.guided }
            return ExerciseAdjustment(
                defaults = defaults,
                duration = stored?.duration?.coerceIn(defaults.durationRange) ?: defaults.duration,
                inhale = defaults.inhale?.let { d -> phases?.inhale?.coerceIn(AdjustLimits.INHALE_S) ?: d },
                hold = defaults.hold?.let { d -> phases?.hold?.coerceIn(AdjustLimits.HOLD_S) ?: d },
                exhale = defaults.exhale?.let { d -> phases?.exhale?.coerceIn(AdjustLimits.EXHALE_S) ?: d },
                silence = stored?.silence?.coerceIn(AdjustLimits.SILENCE_MINUTES)?.takeIf { allowed != null && it != allowed },
                silenceDefault = allowed,
                phasesInEditor = phasesInEditor,
            )
        }

        /**
         * Vorgabe „Danach Stille“ für [exercise] aus den Einstellungen: null, wenn nach ihr keine Stille folgen
         * darf oder sie keine Sitzung hat; sonst 0 (aus) oder die Dauer der Stille-Wahl
         * ([SessionPlanFactory.stillnessMinutes]).
         */
        fun silenceDefaultOf(exercise: Exercise, silenceAfterByDefault: Boolean, stillness: MeditationConfig): Int? = when {
            !exercise.silenceAfterAllowed || !exercise.guided -> null
            silenceAfterByDefault -> SessionPlanFactory.stillnessMinutes(stillness)
            else -> 0
        }
    }
}
