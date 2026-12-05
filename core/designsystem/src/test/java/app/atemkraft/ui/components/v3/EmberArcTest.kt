package app.atemkraft.ui.components.v3

import app.atemkraft.domain.PhaseType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sqrt

/**
 * Die Glut-Welle trägt (Recherche 2026-12-05, Eigentümer am S24): reine Geometrie des tragenden Bogens ([emberArc]) für jede
 * Wahl des Prüfstands (Krümmung × Ruhelage × Hub) auf der Bühne und klein, dazu wann der Bogen nachsetzt ([settles]). Der Fall steht in der
 * Fehlermeldung.
 */
class EmberArcTest {

    @Test
    fun `Ruhelage über dem Ausblenden, Hub mindestens 40 Prozent, jede Viloma-Stufe mindestens 15 Prozent, Landung flach`() {
        // Tiefster Stand beim Landen: Weg des Ausatmens (Kosinus-Kurve von 1 nach 0) minus Nachsetzen, über die ganze Phase.
        val landing = (0..1_000).minOf { i ->
            val p = i / 1_000f
            (1f + cos(PI.toFloat() * p)) / 2f - settleAt(p)
        }
        assertTrue("Nachsetzen höchstens 2 % des Hubs unter der Ruhelage: $landing", landing >= -0.02f)
        assertTrue("Nachsetzen sichtbar (unter der Ruhelage): $landing", landing < 0f)
        // Nachsetzen nur beim Landen auf leer und nie kürzer als 400 ms (unter 3 Hz): nicht bei Feueratmung, nicht auf Viloma-Stufen.
        assertTrue("Ausatmen 4 s auf leer setzt nach", settles(PhaseType.EXHALE, 0f, 4_000L))
        assertFalse("Feueratmung (Ausatmen 0,5 s) setzt nicht nach", settles(PhaseType.EXHALE, 0f, 500L))
        assertFalse("Viloma-Stufe (Ausatmen auf 1/3) setzt nicht nach", settles(PhaseType.EXHALE, 1f / 3f, 4_000L))
        assertFalse("Einatmen setzt nicht nach", settles(PhaseType.INHALE, 0f, 4_000L))
        val looks = WaveCurve.entries.flatMap { curve -> WaveRest.entries.flatMap { rest -> BreathHub.entries.map { SessionLook(curve = curve, rest = rest, hub = it) } } }
        for (look in looks) {
            for ((w, h) in listOf(390f to 220f, 200f to 160f)) {
                val arc = emberArc(w, h, look)
                val case = "${look.curve}/${look.rest}/${look.hub} ${w.toInt()}×${h.toInt()}"
                val lowest = arc.top(landing)
                assertTrue("$case: Ruhelage ${arc.restTop} und Landung $lowest über dem Ausblenden ${arc.fadeStart * h}", lowest < arc.fadeStart * h - h * 0.05f)
                val lift = (arc.top(0f) - arc.top(1f)) / h
                assertTrue("$case: Hub $lift ≥ 40 %", lift >= 0.4f)
                val step = (arc.top(1f / 3f) - arc.top(2f / 3f)) / h
                assertTrue("$case: Viloma-Stufe $step ≥ 15 %", step >= 0.15f)
                assertTrue("$case: Scheitel voll ${arc.fullTop} lässt dem Schein Platz", arc.fullTop >= h * 0.1f - 0.01f)
                // Krümmung im Bild: Der leere Bogen fällt schon über dem Ausblenden sichtbar ab – er ist schmaler als das Bild.
                val depth = arc.fadeStart * h - arc.restTop
                val r = arc.radius(0f)
                val halfChord = sqrt(2f * r * depth - depth * depth)
                assertTrue("$case: Kuppe der Ruhelage gekrümmt (Breite ${2 * halfChord} < $w)", 2 * halfChord < w)
                // Ein: höher und breiter (der Kreis wächst).
                assertTrue("$case: voll breiter als leer", arc.radius(1f) > arc.radius(0f))
            }
        }
    }
}
