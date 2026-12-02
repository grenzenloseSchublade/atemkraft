package app.atemkraft.domain

import kotlin.math.PI
import kotlin.math.cos

/**
 * Verlauf des Füllstands innerhalb einer Phase (G2, MOTION-03): eine Kurve für Figur, Vorschau, Welle und
 * Dauerton, damit Bild, Hand und Ohr dasselbe sagen. Vorher lief alles linear und kippte an jedem Wendepunkt
 * schlagartig um; die abgenommene Tafel (RN-Atemfigur) bewegte sich weich.
 *
 * [at] bildet den Anteil der Phase 0…1 auf den Anteil des Weges 0…1 ab (Anfang 0, Ende 1, dazwischen steigend).
 */
enum class BreathEase {
    /** Ein, Aus, Stufen, Pause: Kosinus – langsam an beiden Wendepunkten, am schnellsten in der Mitte. */
    IN_OUT,

    /**
     * Nachatmen („noch ein“ beim Seufzer): schneller Anfang (doppelte mittlere Geschwindigkeit), weiches Ende –
     * ein kurzer, deutlicher zweiter Hub statt einer gebremsten Fortsetzung des ersten Einatmens.
     */
    TOP_UP,
    ;

    fun at(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        return when (this) {
            IN_OUT -> ((1.0 - cos(PI * p)) / 2.0).toFloat()
            TOP_UP -> 1f - (1f - p) * (1f - p)
        }
    }

    companion object {
        /** Die Kurve der Phase [type]: Nachatmen mit schnellem Anfang, alles andere weich an beiden Enden. */
        fun of(type: PhaseType?): BreathEase = if (type == PhaseType.INHALE_TOP_UP) TOP_UP else IN_OUT
    }
}
