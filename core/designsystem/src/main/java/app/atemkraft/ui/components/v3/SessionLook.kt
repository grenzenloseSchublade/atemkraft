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
 * Wechsel des Ziel-Scheins (Zielgerade 3.0, W1, W2, E4): [BEFORE] wie bis 2026-12-07 (550 ms, Kosinus, das alte Ziel gegenläufig),
 * [SOFT] weich (Vorgabe: ein [app.atemkraft.ui.theme.v3.AtemMotion.AimIn] mit Kosinus², aus [app.atemkraft.ui.theme.v3.AtemMotion.AimOut]
 * mit 1 − smootherstep), [BREATH] mit dem Atem (ein und aus in 30 % der Phase, 0,8–2 s), [STAGGER] nacheinander (nur Prüfstand,
 * Review 2026-12-08): An einer Umkehr änderten sich Rand, altes und neues Ziel zugleich (A2). Hier blendet das neue Ziel erst ein,
 * wenn die Ankündigung am Rand vorbei ist (nach [app.atemkraft.domain.PhaseAnchor.turnOutMs]), und das alte klingt in
 * [app.atemkraft.ui.theme.v3.AtemMotion.AimOutLong] länger aus – so sinkt der größte Lichtsprung am Ziel „voll“ unter 1,5 je 100 ms.
 */
enum class AimChange { BEFORE, SOFT, BREATH, STAGGER }

/**
 * Vorankündigung am Rand (W4, E6): [EVERY_PHASE] wie bis 2026-12-07 (letzte Sekunde jeder Phase ab 1,5 s, 0,7 s Ausklingen),
 * [TURN] nur an der Umkehr, symmetrisch um den Wechsel (Vorgabe, `turnAt`), [OFF] keine – der Ziel-Schein trägt allein.
 */
enum class Announce { EVERY_PHASE, TURN, OFF }

/**
 * Ziel schwillt an statt aufzutauchen (W3, E5, E11): [OFF] nicht, [LEAD] Vorlauf (Vorgabe): Vor einer Umkehr glimmt das nächste
 * Ziel schon an ([app.atemkraft.ui.theme.v3.AtemAlpha.AimLead]); [ENDS] Restschein (nur Prüfstand): Leer und voll glimmen ständig
 * leise mit (15 % der Zielstärke; bis 2026-12-07 „Start und Ziel immer“ mit 50 %).
 */
enum class AimSwell { OFF, LEAD, ENDS }

/**
 * Festes Halten (Zielgerade 3.0, §2b, E9): [PULSE] wie bis 2026-12-07 (Glimmen auf und ab in 4 s), [HANDOVER] Übergabe (Vorgabe):
 * Das Licht der Ankunft verglimmt bis zum Ende, und das nächste Ziel taucht auf (V1 + V2); [NEXT] nur das nächste Ziel, das Glimmen
 * pulsiert darunter (V2). Offenes Halten pulsiert immer – es hat kein Ende, das sich zeigen ließe.
 */
enum class HoldLook { PULSE, HANDOVER, NEXT }

/**
 * Bewegung am Ende eines festen Haltens (Eigentümer 2026-12-09: „Was ist, wenn gehalten wird, dass [die Glut] erst in die eine Richtung
 * sich verschiebt und dann in die andere Richtung, in die es dann auch weiter geht. Dort muss aber klar erkenntlich sein, dass es sich
 * dann bewegt.“): [OFF] wie bis 2026-12-09, die Lage steht bis zum Wechsel; [LEAN] nur Lehnen (Vorgabe): Im letzten Teil des Haltens
 * neigt sich die Figur in die Richtung der Folgephase und geht mit genau diesem Tempo in sie über; [GATHER] Sammeln + Lehnen (nur
 * Prüfstand, kritisch, Eigentümer prüft selbst): davor zieht sich das Licht kurz zusammen und hellt kaum merklich auf – ohne die Lage
 * in die bisherige Richtung zu bewegen, denn das läse sich als Fortsetzung des vorigen Atemzugs (Eigentümer 2026-12-09).
 */
enum class HoldMove { OFF, LEAN, GATHER }

/**
 * Wie die Atemfigur einer Übung aussieht (R1, Paket 3): [hub] und die sichtbare Vorankündigung des Wechsels [announce]. Entschieden und deshalb nicht mehr wählbar (Eigentümer 2026-12-05, Prüfstand neu): Halten glimmt (die
 * Gestalt „Farbe“ ist weg), der Seufzer zeigt sein erstes Einatmen bis [CircleFractions.PARTIAL_FULL] wie die Übungsdaten (0,8
 * ist weg), das Phasenwort ist hell. Die volle Glutkugel ist die größte helle Fläche; ihre Mitte bleibt unter dem Ton des Texts
 * (Prüfung 2026-12-04), ob sie im Dunkeln blendet, prüft die Abnahme A12.
 *
 * Glut-Welle (2026-12-05): [ember] tragender Bogen oder Bogen 2.12, [curve] Krümmung, [rest] Höhe der Ruhelage, [settle] das
 * leichte Nachsetzen, wenn das Ausatmen landet (an), [anticipate] der Vorschein etwa 200 ms vor jedem Wechsel (aus: ungetestet,
 * Recherche Regel 9). Glutkugel (2026-12-03): [core] Größe des Kerns – so groß ist die Kugel bei leerer Lunge, als Anteil von
 * voll (2.x: 0,42) –, [shimmer] das langsame Schimmern (etwa 8 s, bei „Bewegung reduzieren“ immer aus). [sighSurge]: wie
 * deutlich der Nachschub des Seufzers vorausschießt (Glut-Welle und Glutkugel; 0 = nur die Kurve der Phase; nie über voll).
 * Ziel-Schein (Eigentümer 2026-12-05): [aim] seine Stärke (Alpha auf dem Gipfel, 0 = aus; Vorgabe [AtemAlpha.AimQuiet]). Übergänge
 * (Zielgerade 3.0, P4; Vorgabe = Empfehlung, Eigentümer 2026-12-07): [aimChange] Wechsel des Ziels, [swell] Ziel schwillt an,
 * [hold] wie ein festes Halten sein Ende zeigt, [holdMove] wie sich die Figur an seinem Ende bewegt.
 *
 * Der Standard ist die gewählte Vorgabe; nur der Prüfstand des Debug-Builds stellt andere Werte über [LocalSessionLook] ein, im
 * Speicher, nie gespeichert. Nach der Wahl am Gerät werden die übrigen Werte gelöscht (Entscheidung 2026-12-02, Paket 5).
 */
@Immutable
data class SessionLook(
    val hub: BreathHub = BreathHub.MEDIUM,
    val announce: Announce = Announce.TURN,
    val ember: EmberShape = EmberShape.ARC,
    val curve: WaveCurve = WaveCurve.MEDIUM,
    val rest: WaveRest = WaveRest.MEDIUM,
    val settle: Boolean = true,
    val anticipate: Boolean = false,
    val core: Float = CORE,
    val shimmer: Boolean = true,
    val sighSurge: Float = SURGE,
    val aim: Float = AtemAlpha.AimQuiet,
    val aimChange: AimChange = AimChange.SOFT,
    val swell: AimSwell = AimSwell.LEAD,
    val hold: HoldLook = HoldLook.HANDOVER,
    val holdMove: HoldMove = HoldMove.LEAN,
) {
    companion object {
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
