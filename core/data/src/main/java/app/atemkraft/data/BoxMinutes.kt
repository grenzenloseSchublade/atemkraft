package app.atemkraft.data

import kotlin.math.roundToInt

/** Id der Box-Atmung; ihre Dauer zählt seit 3.0 in Minuten statt Runden (Eigentümer 2026-12-26). */
internal const val BOX_ID = "box-4-4-4-4"

/** Runden, mit denen die Box bis 2.12 ohne Anpassung lief; sie werden zur heutigen Vorgabe. */
private const val BOX_OLD_DEFAULT_ROUNDS = 8

private const val BOX_PHASE_S = 4

/**
 * Gespeicherte Runden der Box-Atmung als Minuten derselben Länge (mindestens 1), mit den angepassten Phasen (Halten zählt voll
 * und leer). null = es war die alte Vorgabe: Dann gilt die heutige. Ohne Umrechnung würden aus 8 Runden 8 Minuten.
 */
internal fun boxRoundsToMinutes(rounds: Int, inhale: Int?, hold: Int?, exhale: Int?): Int? {
    if (rounds == BOX_OLD_DEFAULT_ROUNDS) return null
    val cycle = (inhale ?: BOX_PHASE_S) + 2 * (hold ?: BOX_PHASE_S) + (exhale ?: BOX_PHASE_S)
    return (rounds * cycle / 60.0).roundToInt().coerceAtLeast(1)
}
