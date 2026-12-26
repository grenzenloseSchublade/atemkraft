package app.atemkraft.domain

/**
 * Vom Nutzer beim Start gewählte Anpassung. Genau eine Größe ist je nach Übung relevant:
 * [rounds] bei rundenbasierten, [minutes] bei kontinuierlichen Übungen. null = Default.
 *
 * [silenceMinutes]: „Danach Stille“ aus dem Blatt „Anpassen“ (Eigentümer 2026-11-24) – 0 = aus,
 * sonst die Dauer der stillen Meditation danach in Minuten; null = keine Wahl (Start ohne das
 * Blatt, etwa aus dem Muster-Editor): Dann gilt die Einstellung „Danach in die Stille“ mit der
 * Dauer aus dem Tab Meditation.
 */
data class SessionConfig(
    val rounds: Int? = null,
    val minutes: Int? = null,
    // Optionale Feineinstellung der Phasenlängen (Sekunden); null = Vorgabe der Übung.
    val inhaleSeconds: Double? = null,
    val exhaleSeconds: Double? = null,
    val holdSeconds: Double? = null,
    val silenceMinutes: Int? = null,
)

/**
 * Bereiche der Anpassung. Die App deckelt nicht, wie lange oder wie intensiv jemand übt (Eigentümer 2026-12-26): Die
 * Obergrenzen sind rein technisch (Speicher, Wakelock, unsinnige Werte aus einer Datei) und liegen weit über jeder Übung. Ab
 * wann ein Hinweis fragt, ob man das wirklich will, steht in [UsualLimits]. Eine Quelle für die Stepper und für alles, was
 * gespeicherte Anpassungen von außen übernimmt (Import) – dort wird geklemmt bzw. verworfen.
 */
object AdjustLimits {
    /** Zwölf Stunden. */
    val MINUTES = 1..720
    val ROUNDS = 1..999
    val INHALE_S = FreePattern.SECONDS_RANGE
    val HOLD_S = FreePattern.SECONDS_RANGE
    val EXHALE_S = FreePattern.SECONDS_RANGE

    /** „Danach Stille“ in Minuten; 0 = aus, sonst wie der Zeitring der Meditation. */
    val SILENCE_MINUTES = 0..MEDITATION_MAX_MINUTES
}

/**
 * Bis hierher ist eine Anpassung üblich; darüber steht ein Hinweis, gesperrt wird nichts. Runden stehen je Übung
 * ([Exercise.usualRounds]). Langes Halten stuft zusätzlich als intensiv ein ([intensityReasons]) und fragt vor dem Start.
 */
object UsualLimits {
    const val MINUTES = 30
    const val INHALE_S = 12
    const val HOLD_S = 20
    const val EXHALE_S = 15
}
