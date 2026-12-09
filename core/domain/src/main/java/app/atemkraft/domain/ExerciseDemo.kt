package app.atemkraft.domain

import kotlin.math.roundToLong

/**
 * Ein Schritt der Einführung „Erst zeigen“ ([ExerciseDemo]): die Phase [phase] im Takt der Übung (immer mit fester Dauer, auch
 * wo die Übung offen hält – Wim Hof hält in der Einführung kurz) und die Zeile [line], die dazu steht. Kurz, in Laiensprache, aus
 * der Anleitung der Übung; null = die Zeile davor bleibt stehen (Feueratmung: mehrere Stöße, ein Satz).
 */
data class DemoStep(val phase: Phase, val line: String?)

/**
 * Einführung „Erst zeigen“ einer schwierigen Übung (Eigentümer 2026-12-09: „Seufzer-Atem ist machbar, besonders wenn man es einmal
 * gemacht hat. Evtl. Tutorial an so einer schweren Atem-Session-Visualisierung durchführen?“): ein Atemzug zum Zuschauen, die
 * Atemfigur wie in der Sitzung, je Teilschritt eine kurze Zeile ([steps]). Langsamer als die Übung: um [slowdown] gedehnt (ab Werk
 * [HALF_SPEED], halbes Tempo); Übungen, deren Phasen schon lang sind (Wechselatmung, Viloma), dehnen weniger – sonst wartete man
 * 40 s auf einen Atemzug.
 *
 * Kein gespeichertes Feld: Ob die Einführung vor dem Atmen von selbst kommt, sagt das Logbuch ([showsFirst]); „Erst zeigen“ auf der
 * Tafel zeigt sie jederzeit. Sie schreibt nie ins Logbuch.
 */
data class ExerciseDemo(val steps: List<DemoStep>, val slowdown: Float = HALF_SPEED) {
    init {
        require(steps.isNotEmpty()) { "Einführung ohne Schritte" }
        require(steps.first().line != null) { "Der erste Schritt der Einführung braucht eine Zeile" }
        require(steps.all { it.phase.duration is PhaseDuration.Fixed }) { "Einführung mit offener Phase" }
        require(slowdown >= 1f) { "Die Einführung ist nie schneller als die Übung: $slowdown" }
    }

    /** Dauer jedes Schritts im Tempo der Einführung (ms). */
    private val stepMillis: List<Long> = steps.map { ((it.phase.duration as PhaseDuration.Fixed).millis * slowdown).roundToLong() }

    /** Dauer der ganzen Einführung (ms). */
    val totalMillis: Long = stepMillis.sum()

    /** Dauer des Schritts [index] im Tempo der Einführung (ms). */
    fun millisAt(index: Int): Long = stepMillis[index.coerceIn(0, steps.lastIndex)]

    /** Der Schritt nach [millis] ab Beginn; davor der erste, danach der letzte. */
    fun indexAt(millis: Long): Int {
        var rest = millis
        stepMillis.forEachIndexed { i, ms ->
            if (rest < ms) return i
            rest -= ms
        }
        return steps.lastIndex
    }

    /** Die Zeile, die beim Schritt [index] steht: seine eigene oder die letzte davor. */
    fun lineAt(index: Int): String {
        for (i in index.coerceIn(0, steps.lastIndex) downTo 0) steps[i].line?.let { return it }
        return steps.first().line.orEmpty()
    }

    /** Alle Zeilen in ihrer Reihenfolge, je einmal (die Höhe der Worte richtet sich nach der längsten). */
    val lines: List<String> get() = steps.mapNotNull { it.line }.distinct()

    /**
     * Der Atemzug der Einführung für die Atemfigur: Füllstände wie in der Sitzung ([CircleFractions]: Nachatmen über der ersten
     * Spitze, Stufen aus [Phase.level]), im Tempo der Einführung. Mit [rest] ruht die Figur danach auf ihrem letzten Füllstand
     * ([REST_MS], ein festes Halten, das nicht endet) – so läuft sie nach dem Ende nicht von vorn los und blitzt nicht an einer Umkehr
     * auf. Ohne [rest] ist es der Atemzug allein (die Kurve mit Stift zeichnet nur ihn).
     */
    fun rhythm(rest: Boolean = true): BreathRhythm {
        val timeline = CircleFractions.assign(
            steps.map { step ->
                val p = step.phase
                RuntimePhase(p.type, p.duration, p.label, p.note, p.side, roundIndex = 0, roundCount = 1, level = p.level)
            },
        )
        val shown = timeline.mapIndexed { i, phase -> BreathStep(phase.type, phase.label, stepMillis[i], phase.circle) }
        if (!rest) return BreathRhythm(shown)
        val last = shown.last().level.to
        val resting = BreathStep(if (FreePattern.isUpperLevel(last)) PhaseType.HOLD_FULL else PhaseType.HOLD_EMPTY, null, REST_MS, BreathLevel.at(last))
        return BreathRhythm(shown + resting)
    }

    companion object {
        /** Halbes Tempo: jede Phase doppelt so lang wie in der Übung. */
        const val HALF_SPEED = 2f

        /** Ruhe der Figur nach dem Ende (ms): länger, als jemand vor „Mitatmen“ wartet. */
        const val REST_MS = 600_000L
    }
}

/**
 * Kommt die Einführung vor dem Atmen von selbst? Nur bei einer Übung mit Einführung, die noch keinen Eintrag im Logbuch hat
 * ([practiced]: die Kennungen aller Einträge). Ein Lauf unter einer Minute schreibt keinen Eintrag (Logbuch-Regel) – dann kommt
 * sie beim nächsten Mal wieder.
 */
fun Exercise.showsFirst(practiced: Set<String>): Boolean = demo != null && id !in practiced
