package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import app.atemkraft.domain.CircleFractions
import app.atemkraft.ui.theme.v3.AtemAlpha

/**
 * Hub der Atemfigur (R1 „Ein Atemzug, ein Bild“): wie weit sich die Glut-Welle zwischen leer und voll hebt bzw. wie stark der
 * Lichtkiesel seine Gestalt ändert. Glut-Welle ([EmberShape.ARC]): 46, 55 oder 62 % der Bildhöhe – nie unter 40 %, damit jede der
 * drei Viloma-Stufen mindestens 15 % hebt (Recherche 2026-12-05, Weber-Schwelle). [SMALL] ist beim Bogen 2.12
 * ([EmberShape.ARC_BEFORE]) der Hub bis 2.12 (0,78 → 1, rund 42 % der Bühne). Die Glutkugel wächst immer vom Kern
 * ([SessionLook.core]) bis fast an den Rand der Bühne.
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
 * Gestalt der Glut-Welle (Eigentümer 2026-12-05: „Die Glut, der Verlauf und die anderen Darstellungen müssen trotzdem stimmen“):
 * [ARC] der Bogen eines großen Glutkreises, der trägt – feste Ruhelage über dem Ausblenden, Schultern im Bild, Größe, Lage und
 * Licht gekoppelt (Vorgabe); [ARC_BEFORE] der Bogen von 2.12 (Stand 64b0df39, ohne gestrichelte Linie und Lichtpunkt), nur zum
 * Vergleich im Prüfstand. Die ganze Scheibe der Nacht ist seit 2026-12-05 eine eigene Figur, die Glutkugel.
 */
enum class EmberShape { ARC, ARC_BEFORE }

/**
 * Krümmung der Glut-Welle ([EmberShape.ARC]): Radius des vollen Bogens als Anteil der Bildbreite. [BEFORE] wie 2.12 (420 von
 * 390, die Schultern fallen nur wenig ab), [MEDIUM] zwei Drittel der Breite (Vorgabe: die Schultern fallen im Bild deutlich ab,
 * der Kreis bleibt lesbar), [STRONG] die halbe Breite (fast ein ganzer Halbkreis).
 */
enum class WaveCurve { BEFORE, MEDIUM, STRONG }

/** Höhe der Ruhelage der Glut-Welle (Scheitel bei leerer Lunge, Anteil der Bildhöhe von oben): hoch, mittel (Vorgabe), tief. */
enum class WaveRest { HIGH, MEDIUM, LOW }

/**
 * Wie die Atemfigur einer Übung aussieht (R1, Paket 3): [hub], Gestalt des Haltens [hold], Zwischenstand des Seufzers
 * [sighPartial] im Bild (Glut-Welle und Kiesel; die Übungsdaten und Ton und Welle bleiben bei
 * [CircleFractions.PARTIAL_FULL]) und die sichtbare Vorankündigung des Wechsels [announce] (letzte Sekunde der Phase). [dimWord]:
 * das Phasenwort gedämpft (`Text2` statt `Text`) – im dunklen Zimmer zu prüfen (UX-Prüfung 2026-12-02 §4 „Dunkeladaptation“),
 * ab Werk aus. Die volle Glutkugel ist die größte helle Fläche; ihre Mitte bleibt unter dem Ton des Texts (Prüfung 2026-12-04),
 * ob sie im Dunkeln blendet, prüft die Abnahme A12.
 *
 * Glut-Welle (2026-12-05): [ember] tragender Bogen oder Bogen 2.12, [curve] Krümmung, [rest] Höhe der Ruhelage, [settle] das
 * leichte Nachsetzen, wenn das Ausatmen landet (an), [anticipate] der Vorschein etwa 200 ms vor jedem Wechsel (aus: ungetestet,
 * Recherche Regel 9). Glutkugel (2026-12-03): [core] Größe des Kerns – so groß ist die Kugel bei leerer Lunge, als Anteil von
 * voll (2.x: 0,42) –, [shimmer] das langsame Schimmern (etwa 8 s, bei „Bewegung reduzieren“ immer aus). [sighSurge]: wie
 * deutlich der Nachschub des Seufzers vorausschießt (Glut-Welle und Glutkugel; 0 = nur die Kurve der Phase; nie über voll).
 * Ziel-Schein (Eigentümer 2026-12-05): [aim] seine Stärke (Alpha auf dem Gipfel, 0 = aus; Vorgabe [AtemAlpha.AimQuiet]),
 * [aimEnds] zum Vergleich „Start und Ziel immer“ – leer und voll glimmen ständig halb so stark mit (ab Werk aus).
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
    val ember: EmberShape = EmberShape.ARC,
    val curve: WaveCurve = WaveCurve.MEDIUM,
    val rest: WaveRest = WaveRest.MEDIUM,
    val settle: Boolean = true,
    val anticipate: Boolean = false,
    val core: Float = CORE,
    val shimmer: Boolean = true,
    val sighSurge: Float = SURGE,
    val aim: Float = AtemAlpha.AimQuiet,
    val aimEnds: Boolean = false,
) {
    /** Füllstand im Bild: der Zwischenstand des Seufzers nach [sighPartial], alles andere unverändert. */
    fun shown(level: Float): Float = if (level == CircleFractions.PARTIAL_FULL) sighPartial else level

    companion object {
        /** Zwischenstand des Seufzers bis 2.12 (zum Vergleich im Prüfstand). */
        const val SIGH_BEFORE = 0.8f

        /** Kern der Glutkugel: leer ist sie so groß wie voll mal diesem Wert – das Verhältnis des Kreises von 2.x. */
        const val CORE = 0.42f

        /** Nachschub des Seufzers: voller Schwall (Vorgabe). */
        const val SURGE = 1f

        /** Stärken des Ziel-Scheins im Prüfstand: aus, leise (Vorgabe), mittel, deutlich. */
        val AIM_STRENGTHS = listOf(0f, AtemAlpha.AimQuiet, AtemAlpha.AimMedium, AtemAlpha.AimClear)
    }
}

/** Aussehen der Atemfigur für alles darunter; ab Werk die gewählte Vorgabe ([SessionLook]). */
val LocalSessionLook = staticCompositionLocalOf { SessionLook() }
