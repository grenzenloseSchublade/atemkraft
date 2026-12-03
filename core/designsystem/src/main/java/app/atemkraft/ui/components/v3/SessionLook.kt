package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import app.atemkraft.domain.CircleFractions

/**
 * Hub der Atemfigur (R1 „Ein Atemzug, ein Bild“): wie weit sich die Glut-Welle zwischen leer und voll hebt bzw. wie stark
 * der Lichtkiesel seine Gestalt ändert. [SMALL] ist der Hub bis 2.12 (Bogen 0,78 → 1, rund 42 % der Bühne).
 */
enum class BreathHub { SMALL, MEDIUM, LARGE }

/**
 * Gestalt des Haltens (G8): Ein Stillstand allein ist von „App hängt“ nicht zu unterscheiden. [LIGHT_DOT]: ein Lichtpunkt
 * wandert über die Dauer des Haltens die Linie entlang (Kurve mit Stift: der Punkt läuft waagrecht); [GLOW]: die Figur glimmt
 * langsam; [COLOR]: der Rand nimmt die Farbe des Haltens an ([app.atemkraft.ui.theme.v3.AtemColors.FigureHold]).
 */
enum class HoldShape { LIGHT_DOT, GLOW, COLOR }

/**
 * Wie die Atemfigur einer Übung aussieht (R1, Paket 3): [hub], Gestalt des Haltens [hold], Zwischenstand des Seufzers
 * [sighPartial] im Bild (Glut-Welle und Kiesel; die Übungsdaten und Ton und Welle bleiben bei
 * [CircleFractions.PARTIAL_FULL]) und die sichtbare Vorankündigung des Wechsels [announce] (letzte Sekunde der Phase). [dimWord]:
 * das Phasenwort gedämpft (`Text2` statt `Text`) – es ist mit etwa 17 : 1 heller als die Figur; im dunklen Zimmer zu prüfen
 * (UX-Prüfung 2026-12-02 §4 „Dunkeladaptation“), ab Werk aus.
 *
 * Der Standard ist die gewählte Vorgabe; nur der Prüfstand des Debug-Builds stellt andere Werte über [LocalSessionLook] ein, im
 * Speicher, nie gespeichert. Nach der Wahl am Gerät werden die übrigen Werte gelöscht (Entscheidung 2026-12-02, Paket 5).
 */
@Immutable
data class SessionLook(
    val hub: BreathHub = BreathHub.MEDIUM,
    val hold: HoldShape = HoldShape.LIGHT_DOT,
    val sighPartial: Float = CircleFractions.PARTIAL_FULL,
    val announce: Boolean = true,
    val dimWord: Boolean = false,
) {
    /** Füllstand im Bild: der Zwischenstand des Seufzers nach [sighPartial], alles andere unverändert. */
    fun shown(level: Float): Float = if (level == CircleFractions.PARTIAL_FULL) sighPartial else level

    companion object {
        /** Zwischenstand des Seufzers bis 2.12 (zum Vergleich im Prüfstand). */
        const val SIGH_BEFORE = 0.8f
    }
}

/** Aussehen der Atemfigur für alles darunter; ab Werk die gewählte Vorgabe ([SessionLook]). */
val LocalSessionLook = staticCompositionLocalOf { SessionLook() }
