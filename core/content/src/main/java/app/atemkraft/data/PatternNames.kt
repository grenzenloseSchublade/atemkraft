package app.atemkraft.data

import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.toFreePattern

/**
 * Die Form eines eigenen Musters in einem Wort (RN-27 „Namen“, KL-6, SB-12): nie nach Sekunden, nur
 * nach dem, was man spürt. [title] ist der Vorschlagsname („Langes Ausatmen“), [phrase] dasselbe klein in
 * einer Zeile („langes Ausatmen · 15 min“, RN-6).
 */
enum class PatternForm(val title: String, val phrase: String) {
    LONG_HOLD("Langes Halten", "langes Halten"),
    STEPS("In Stufen", "in Stufen"),
    LONG_EXHALE("Langes Ausatmen", "langes Ausatmen"),
    LONG_INHALE("Langes Einatmen", "langes Einatmen"),
    EVEN("Gleichmaß", "Gleichmaß"),
}

/**
 * Namen der Vorschau v3 für eigene Muster und das Muster des Tages – ohne Ziffern (RN-26, RN-27, RN-51,
 * SB-12) und ohne Wirkaussage. Nur v3: 2.11 behält „Eigenes Muster 4·1·6“ und „Tagesmuster 4·2·6“
 * ([app.atemkraft.domain.PatternTexts], bytegleich mit 1.6.8). Die Wortliste ist klein und fest, damit
 * zwei Muster derselben Form gleich heißen; wer mehr will, benennt sein Muster selbst.
 */
object PatternNames {

    /**
     * Die Form von [pattern], in dieser Reihenfolge geprüft:
     * 1. **Langes Halten:** ein Halten am Stück (Halten direkt hintereinander zählen zusammen, auch über
     *    das Ende der Folge) ist länger als das Einatmen und mindestens so lang wie das Ausatmen eines
     *    Atemzugs (RN-27: 4 · 12 · 8).
     * 2. **In Stufen:** ein Einatmen endet vor „voll“ oder ein Ausatmen vor „leer“ (Viloma, Seufzer).
     * 3. **Langes Ausatmen:** Ausatmen länger als Einatmen (4 · 5, 4 · 6, 4-7-8).
     * 4. **Langes Einatmen:** Einatmen länger als Ausatmen.
     * 5. sonst **Gleichmaß** (Box, 4 · 4): Ein- und Ausatmen gleich lang.
     * Ein- und Ausatmen zählen je Atemzug (Summe geteilt durch [FreePattern.breathCount]). Die Regeln 3–5 sind
     * dieselbe Grenze wie die Einordnung in die Lehre ([app.atemkraft.domain.PatternLore.atemlehreRefs]:
     * *laṅghana*, *bṛṁhaṇa*, *samāna*), damit Name und Lehre auf einer Karte einander nie widersprechen.
     */
    fun formOf(pattern: FreePattern): PatternForm {
        val breaths = pattern.breathCount().coerceAtLeast(1).toDouble()
        val inhale = pattern.inhaleSeconds / breaths
        val exhale = pattern.exhaleSeconds / breaths
        val hold = longestHold(pattern).toDouble()
        val levels = pattern.levels()
        val stepped = pattern.phases.indices.any { i ->
            val phase = pattern.phases[i]
            (phase.type == FreePhaseType.IN && levels[i].to < FULL) || (phase.type == FreePhaseType.OUT && levels[i].to > EMPTY)
        }
        return when {
            hold > inhale && hold >= exhale -> PatternForm.LONG_HOLD
            stepped -> PatternForm.STEPS
            exhale > inhale -> PatternForm.LONG_EXHALE
            inhale > exhale -> PatternForm.LONG_INHALE
            else -> PatternForm.EVEN
        }
    }

    /** Vorschlagsname eines eigenen Musters nach seiner Form ([formOf]), z. B. „Langes Ausatmen“. */
    fun formName(pattern: FreePattern): String = formOf(pattern).title

    /**
     * Titel des Musters des Tages aus Stil und Form (RN-26 „Ruhig ausklingen“), auch der Vorschlag, unter
     * dem es in „Meins“ landet:
     * - sanft aktivierend: „Sanft wach“;
     * - ruhig mit Halten voll und leer (weiches Viereck): „Ruhiges Viereck“;
     * - ruhig mit langem Ausatmen: „Ruhig ausklingen“;
     * - ruhig mit Halten: „Ruhig mit Pause“;
     * - sonst: „Ruhig im Gleichmaß“.
     */
    fun dailyTitle(spec: PatternSpec): String = when {
        spec.activating -> DAILY_AWAKE
        spec.holdFull != null && spec.holdEmpty != null -> DAILY_SQUARE
        formOf(spec.toFreePattern()) == PatternForm.LONG_EXHALE -> DAILY_LONG_EXHALE
        spec.holdFull != null || spec.holdEmpty != null -> DAILY_PAUSE
        else -> DAILY_EVEN
    }

    /** Alle Titel, die [dailyTitle] liefern kann (Tests, Platz in Layouts). */
    val DAILY_TITLES: List<String> = listOf(DAILY_AWAKE, DAILY_SQUARE, DAILY_LONG_EXHALE, DAILY_PAUSE, DAILY_EVEN)

    /** Längstes Halten am Stück in Sekunden; Halten über das Ende der Folge zählt zusammen ([FreePattern.cycleOrder]). */
    private fun longestHold(pattern: FreePattern): Int {
        var longest = 0
        var block = 0
        pattern.cycleOrder().forEach { i ->
            val phase = pattern.phases[i]
            if (phase.type == FreePhaseType.HOLD) {
                block += phase.seconds
                longest = maxOf(longest, block)
            } else {
                block = 0
            }
        }
        return longest
    }

    private const val FULL = 1f - 1e-4f
    private const val EMPTY = 1e-4f
}

private const val DAILY_AWAKE = "Sanft wach"
private const val DAILY_SQUARE = "Ruhiges Viereck"
private const val DAILY_LONG_EXHALE = "Ruhig ausklingen"
private const val DAILY_PAUSE = "Ruhig mit Pause"
private const val DAILY_EVEN = "Ruhig im Gleichmaß"
