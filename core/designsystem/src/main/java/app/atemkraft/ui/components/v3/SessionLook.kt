package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import app.atemkraft.domain.CircleFractions

/**
 * Hub der Atemfigur (R1 „Ein Atemzug, ein Bild“): wie weit sich der Bogen ([EmberShape.ARC]) zwischen leer und voll hebt bzw.
 * wie stark der Lichtkiesel seine Gestalt ändert. [SMALL] ist der Hub bis 2.12 (Bogen 0,78 → 1, rund 42 % der Bühne). Die
 * Glut-Scheibe ([EmberShape.DISC]) wächst immer vom Kern ([SessionLook.core]) bis fast an den Rand der Bühne.
 */
enum class BreathHub { SMALL, MEDIUM, LARGE }

/**
 * Gestalt des Haltens (G8): Ein Stillstand allein ist von „App hängt“ nicht zu unterscheiden. [GLOW]: die Figur schimmert
 * langsam auf und ab; [COLOR]: sie nimmt die Farbe des Haltens an ([app.atemkraft.ui.theme.v3.AtemColors.FigureHold]).
 * Der Lichtpunkt, der über die Dauer des Haltens wanderte, ist weg (Eigentümer 2026-12-03: keine Marke zeigt Anteile, das
 * Halten wird gefühlt).
 */
enum class HoldShape { GLOW, COLOR }

/**
 * Gestalt der Glut-Welle (Eigentümer 2026-12-03, „Atemfigur fühlbar“): [DISC] eine ganze Glut-Scheibe, die wie der Kreis von 2.x
 * aus dem Kern wächst und in ihn zurücksinkt (Vorgabe); [ARC] der obere Bogen einer großen Scheibe wie bis 2026-12-03, nur zum
 * Vergleich im Prüfstand („Bogen (bisher)“), ohne gestrichelte Linie.
 */
enum class EmberShape { DISC, ARC }

/**
 * Wie die Atemfigur einer Übung aussieht (R1, Paket 3): [hub], Gestalt des Haltens [hold], Zwischenstand des Seufzers
 * [sighPartial] im Bild (Glut-Welle und Kiesel; die Übungsdaten und Ton und Welle bleiben bei
 * [CircleFractions.PARTIAL_FULL]) und die sichtbare Vorankündigung des Wechsels [announce] (letzte Sekunde der Phase). [dimWord]:
 * das Phasenwort gedämpft (`Text2` statt `Text`) – im dunklen Zimmer zu prüfen (UX-Prüfung 2026-12-02 §4 „Dunkeladaptation“),
 * ab Werk aus. Die volle Glut-Scheibe ist seit 2026-12-03 die größte helle Fläche; ihre Mitte bleibt unter dem Ton des Texts
 * (Prüfung 2026-12-04), ob sie im Dunkeln blendet, prüft die Abnahme A12.
 *
 * Glut-Scheibe (2026-12-03): [ember] Scheibe oder Bogen, [core] Größe des Kerns – so groß ist die Scheibe bei leerer Lunge, als
 * Anteil von voll (2.x: 0,42) –, [shimmer] das langsame Schimmern (etwa 8 s, bei „Bewegung reduzieren“ immer aus), [sighSurge]
 * wie deutlich der Nachschub des Seufzers vorausschießt (0 = nur die Kurve der Phase; nie über voll).
 *
 * Der Standard ist die gewählte Vorgabe; nur der Prüfstand des Debug-Builds stellt andere Werte über [LocalSessionLook] ein, im
 * Speicher, nie gespeichert. Nach der Wahl am Gerät werden die übrigen Werte gelöscht (Entscheidung 2026-12-02, Paket 5).
 */
@Immutable
data class SessionLook(
    val hub: BreathHub = BreathHub.MEDIUM,
    val hold: HoldShape = HoldShape.GLOW,
    val sighPartial: Float = CircleFractions.PARTIAL_FULL,
    val announce: Boolean = true,
    val dimWord: Boolean = false,
    val ember: EmberShape = EmberShape.DISC,
    val core: Float = CORE,
    val shimmer: Boolean = true,
    val sighSurge: Float = SURGE,
) {
    /** Füllstand im Bild: der Zwischenstand des Seufzers nach [sighPartial], alles andere unverändert. */
    fun shown(level: Float): Float = if (level == CircleFractions.PARTIAL_FULL) sighPartial else level

    companion object {
        /** Zwischenstand des Seufzers bis 2.12 (zum Vergleich im Prüfstand). */
        const val SIGH_BEFORE = 0.8f

        /** Kern der Glut-Scheibe: leer ist sie so groß wie voll mal diesem Wert – das Verhältnis des Kreises von 2.x. */
        const val CORE = 0.42f

        /** Nachschub des Seufzers: voller Schwall (Vorgabe). */
        const val SURGE = 1f
    }
}

/** Aussehen der Atemfigur für alles darunter; ab Werk die gewählte Vorgabe ([SessionLook]). */
val LocalSessionLook = staticCompositionLocalOf { SessionLook() }
