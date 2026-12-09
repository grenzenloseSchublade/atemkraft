package app.atemkraft.ui.components.v3

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.aims
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.levelAt
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemMotion
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Die Glut-Welle trägt (Recherche 2026-12-05, Eigentümer am S24): reine Geometrie des tragenden Bogens ([emberArc]) für jede
 * Wahl des Prüfstands (Krümmung × Ruhelage × Hub) auf der Bühne und klein, dazu wann der Bogen nachsetzt ([settles]) und wann und wie
 * stetig der Ziel-Schein steht ([aims], [aimFadeIn], [aimGlow], [aimGlideAt]). Dazu als Tabelle: Das Licht der Figur ([Pose]) ist an
 * jeder Phasengrenze der Messübungen stetig in Wert und Steigung (Zielgerade 3.0, P3, P4) – auch der Ziel-Schein an jedem Ort, an
 * dem er steht, wenn er von einer Phase in die nächste übergeht (altes Ziel, neues Ziel, Vorlauf, nächstes Ziel im Halten). Der Fall
 * steht in der Fehlermeldung.
 */
class EmberArcTest {

    @Test
    fun `Ruhelage über dem Ausblenden, Hub mindestens 40 Prozent, jede Viloma-Stufe mindestens 15 Prozent, Landung flach, Ziel-Schein stetig`() {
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
        // Ziel-Schein (Eigentümer 2026-12-05): nur wo die Phase den Füllstand bewegt; Teilphasen nicht, das Nachatmen doch.
        assertTrue("Einatmen 4 s zeigt sein Ziel", aims(PhaseType.INHALE, 0f, 1f, 4_000L))
        assertTrue("Nachatmen des Seufzers (1 s) zeigt sein Ziel über der ersten Spitze", aims(PhaseType.INHALE_TOP_UP, 0.65f, 1f, 1_000L))
        assertFalse("Halten hat sein Ziel erreicht", aims(PhaseType.HOLD_FULL, 1f, 1f, 7_000L))
        assertFalse("Offenes Halten hat kein Ziel", aims(PhaseType.HOLD_EMPTY, 0f, 0f, 0L))
        assertFalse("Feueratmung (0,5 s) ohne Ziel-Schein (unter 3 Hz)", aims(PhaseType.EXHALE, 1f, 0f, 500L))
        // Wechsel stetig: Am Ende der Phase steht ihr Schein ganz und aufgegangen, am Anfang der nächsten verblasst er von dort; der neue
        // beginnt bei 0. Bei kurzen Phasen ist das Einblenden nach der Hälfte fertig.
        val end = aimFadeIn(4_000L, 4_000L) * aimGlow(1f, 1f)
        val start = (1f - aimFadeIn(0L, 6_000L)) * aimGlow(1f, 1f)
        assertTrue("Schein am Wechsel stetig: $end / $start", kotlin.math.abs(end - start) < 1e-4f && aimFadeIn(0L, 6_000L) == 0f)
        assertTrue("Einblenden in AimFade", aimFadeIn(AtemMotion.AimFade.toLong(), 6_000L) == 1f && aimFadeIn(500L, 1_000L) == 1f)
        assertTrue("Geht beim Ankommen auf, fern nicht", aimGlow(1f, 1f) == 1f + AtemAlpha.AimArrive && aimGlow(0f, 1f) == 1f)
        // Nachatmen des Seufzers: Das Ziel wandert von der ersten Spitze stetig weiter (beginnt dort) und steht nach einem Drittel voll.
        assertTrue("Wandern stetig und rasch: ${aimGlideAt(0L, 1_000L)} / ${aimGlideAt(334L, 1_000L)}", aimGlideAt(0L, 1_000L) == 0f && aimGlideAt(334L, 1_000L) == 1f)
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

    /**
     * Glätten ab Werk (Zielgerade 3.0, P3; A5, A6, A8) und weiche Endpunkte (P4; W1, W2, W4, §2b): An jeder Phasengrenze von Resonanz,
     * 4-7-8, Seufzer, Viloma I und Box mit 20 s Halten springt keines der Lichter der Figur – weder im Wert noch im Tempo (Steigung je ms
     * links und rechts der Grenze). Vorher knickten Wärme und Hülle des Haltens (Sinusbogen) und der Schwall des Seufzers (voller
     * Ansatz). Der Ziel-Schein zählt je Ort: Was eine Phase dort zeigt (Ziel, Vorlauf, nächstes Ziel im Halten), zeigt die nächste dort
     * weiter (altes Ziel, neues Ziel) – ohne neues Einblenden nach dem Halten. Im Nachklang zeigt die Figur kein neues Ziel (W12).
     */
    @Test
    fun `Licht der Figur an jeder Phasengrenze stetig in Wert und Steigung, Nachklang ohne neues Ziel`() {
        val look = SessionLook()
        val lights = listOf<Pair<String, (Pose) -> Float>>(
            "Rand" to { it.accent },
            "Wärme" to { it.warmth },
            "Tal des Haltens" to { it.holdDip },
            "Gipfel des Haltens" to { it.holdPeak },
            "Schwall" to { it.surge },
            "Nachsetzen" to { it.landing },
        )
        for (id in listOf("resonanz", "4-7-8", "physiological-sigh", "viloma-ein", "box-4-4-4-4")) {
            val base = requireNotNull(BuiltInExercises.all.first { it.id == id }.breathRhythm())
            // Box mit 20 s Halten: die längste Einstellung (Abnahme „Wann endet es?“).
            val rhythm = if (id.startsWith("box")) BreathRhythm(base.steps.map { if (it.hold) it.copy(millis = 20_000L) else it }) else base
            val pose = { ms: Long -> Pose(rhythm.formStateAt(ms), still = 0f, reduceMotion = false, look = look) }
            var border = 0L
            for (step in rhythm.steps) {
                val around = (-2L..1L).map { pose(border + it) }
                // Ziel-Schein je Ort: alle Orte, an denen um die Grenze einer steht.
                val levels = around.flatMap { listOf(it.aimAt, it.aimFrom, it.nextTo) }.map { (it * 100).roundToInt() }.distinct()
                val aimLights = levels.map { at -> "Ziel-Schein bei $at %" to { p: Pose -> aimLightAt(p, at / 100f) } }
                for ((name, light) in lights + aimLights) {
                    val (a, b, c, d) = around.map(light)
                    val case = "$id, $name an der Grenze $border ms vor ${step.type}"
                    assertTrue("$case: Sprung ${c - b}", abs(c - b) < 0.01f)
                    assertTrue("$case: Knick ${(d - c) - (b - a)} je ms", abs((d - c) - (b - a)) < 2e-4f)
                }
                border += step.millis
            }
        }
        // Festes Halten (§2b): Am Ende steht das nächste Ziel ganz, die Folgephase blendet es nicht neu ein; das Licht ist verglommen.
        val hold = BreathFormState(1f, PhaseType.HOLD_FULL, phaseMs = 7_000L, phaseLengthMs = 7_000L, target = 1f, from = 1f, nextTo = 0f, nextAims = true)
        assertTrue("Halten zeigt am Ende das nächste Ziel", abs(Pose(hold, 0f, false, look).nextAimAlpha - look.aim) < 1e-4f)
        assertTrue("Halten ist am Ende verglommen", Pose(hold, 0f, false, look).holdPeak == 0f)
        val afterglow = BreathFormState(fraction = 0.5f, phase = PhaseType.EXHALE, phaseLengthMs = 19_000L, target = 0f, from = 0.5f, aimBefore = true, afterglow = true)
        assertTrue("Nachklang zeigt kein neues Ziel", Pose(afterglow, 0f, false, look).aimToAlpha == 0f)
        assertTrue("Nachklang: das alte Ziel verblasst", Pose(afterglow, 0f, false, look).aimFromAlpha > 0f)

        // Abbruch (§2b-4, Review 2026-12-08): Die Lage davor klingt aus ([PhaseAnchor.released]), wie `after` und `endAnchorOf` im Ablauf
        // sie setzen. Tipp im offenen Halten auf dem steilsten Punkt des Pulses: stetig in Wert und Steigung (es pulsiert ausklingend
        // weiter). Beenden 0,4 s vor einer Umkehr (Ankündigung, Vorlauf, altes und neues Ziel): stetig im Wert (die Lage steht).
        val open = PhaseAnchor(PhaseType.HOLD_EMPTY, elapsedMs = 30_000L, running = true)
        val tap = 1_000L
        val inhale = PhaseAnchor(PhaseType.INHALE, 0f, 1f, durationMs = 4_000L, atMs = tap, running = true, released = open, releasedAtMs = tap)
        val exhale = PhaseAnchor(
            PhaseType.EXHALE, 1f, 0f, durationMs = 6_000L, running = true, aimBefore = true, beforeRose = true,
            turnInMs = 1_000L, nextTo = 1f, nextAims = true,
        )
        val stop = 5_600L
        val end = PhaseAnchor(
            PhaseType.EXHALE, levelAt(exhale, stop), 0f, durationMs = 19_000L, atMs = stop, running = true, afterglow = true,
            released = exhale, releasedAtMs = stop,
        )
        val cuts = listOf(Triple(open, inhale, tap) to true, Triple(exhale, end, stop) to false)
        for ((cut, smooth) in cuts) {
            val (before, after, at) = cut
            val around = (at - 2L..at + 1L).map { t -> Pose((if (t < at) before else after).formStateAt(t), 0f, false, look) }
            val levels = around.flatMap { listOf(it.aimAt, it.aimFrom, it.nextTo) }.map { (it * 100).roundToInt() }.distinct()
            val aimLights = levels.map { lv -> "Ziel-Schein bei $lv %" to { p: Pose -> aimLightAt(p, lv / 100f) } }
            for ((name, light) in lights + aimLights) {
                val (a, b, c, d) = around.map(light)
                assertTrue("Abbruch bei $at ms, $name: Sprung ${c - b}", abs(c - b) < 0.01f)
                if (smooth) assertTrue("Abbruch bei $at ms, $name: Knick ${(d - c) - (b - a)} je ms", abs((d - c) - (b - a)) < 2e-4f)
            }
        }
        assertTrue("Abbruch: Nach dem Ausklingen bleibt nichts", Pose(inhale.formStateAt(tap + AtemMotion.Release), 0f, false, look).holdPeak == 0f)
    }

    /**
     * Halten-Bewegung (Eigentümer 2026-12-09, [HoldMove]): Bei Box 4 s, Box 20 s, 4-7-8 und Viloma I steht die Figur in den ersten 70 %
     * jedes festen Haltens still, neigt sich danach nur in die Richtung der Folgephase (beim Ausholen nie in die bisherige) und ist am
     * Haltende stetig in Lage **und** Tempo: Die Folgephase beginnt mit genau dem Tempo der Neigung und wird danach erst schneller (keine
     * Delle). Ohne den Schwung in der Folgephase stünde sie am Wechsel still – die Probe schlägt dann fehl. Reduziert und „aus“ steht die
     * Lage im Halten; wer mitten in der Neigung beendet, sieht keinen Sprung. Für Glut-Welle, Glutkugel und Kiesel, die sich verschieden
     * weit neigen ([holdLeanOf]); der Kiesel neigt sich am weitesten, dort muss die Folgephase den Schwung noch übernehmen können.
     */
    @Test
    fun `Halten-Bewegung stetig in Lage und Tempo, nur in die neue Richtung, reduziert fest`() {
        val box = requireNotNull(BuiltInExercises.all.first { it.id == "box-4-4-4-4" }.breathRhythm())
        val rhythms = listOf(
            "Box 4 s" to box,
            "Box 20 s" to BreathRhythm(box.steps.map { if (it.hold) it.copy(millis = 20_000L) else it }),
            "4-7-8" to requireNotNull(BuiltInExercises.all.first { it.id == "4-7-8" }.breathRhythm()),
            "Viloma I" to requireNotNull(BuiltInExercises.all.first { it.id == "viloma-ein" }.breathRhythm()),
        )
        val styles = listOf(BreathFormStyle.EMBER_WAVE, BreathFormStyle.EMBER_BALL, BreathFormStyle.LIGHT_PEBBLE)
        for (move in listOf(HoldMove.LEAN, HoldMove.GATHER)) {
            for (style in styles) {
                val look = SessionLook(holdMove = move)
                for ((name, rhythm) in rhythms) {
                    val pose = { ms: Long -> Pose(rhythm.formStateAt(ms), still = 0f, reduceMotion = false, look = look, style = style) }
                    var start = 0L
                    var holds = 0
                    for ((i, step) in rhythm.steps.withIndex()) {
                        val end = start + step.millis
                        val next = rhythm.steps[(i + 1) % rhythm.steps.size]
                        if (step.hold && step.millis >= 1_500L && next.level.to != next.level.from) {
                            holds++
                            val case = "$move, $style, $name, Halten bei $start ms"
                            val toward = kotlin.math.sign(next.level.to - step.level.to)
                            // Die ersten 70 % still, danach nur zur Folgephase hin; am Ende sichtbar geneigt.
                            for (t in start..end - 1 step 10L) {
                                val lean = pose(t).lean
                                if (t - start < step.millis * 7 / 10) assertTrue("$case: still bei ${t - start} ms ($lean)", lean == 0f)
                                assertTrue("$case: nie in die bisherige Richtung bei ${t - start} ms ($lean)", lean * toward >= 0f)
                            }
                            val atEnd = abs(pose(end - 1L).lean)
                            assertTrue("$case: am Ende geneigt ($atEnd)", atEnd > 0.02f)
                            // Lage stetig in Wert und Tempo am Haltende (je ms links und rechts), Licht des Sammelns ebenso.
                            val (a, b, c, d) = (end - 2L..end + 1L).map { pose(it).fraction }
                            // Kein Sprung: Der Schritt über den Wechsel ist nicht größer als der davor (die Figur ist dort schon unterwegs).
                            assertTrue("$case: Sprung der Lage ${c - b} nach ${b - a}", abs(c - b) < abs(b - a) + 1e-5f)
                            assertTrue("$case: Tempo ${b - a} → ${d - c} je ms", abs((d - c) - (b - a)) < 2e-6f)
                            val (la, lb, lc, ld) = (end - 2L..end + 1L).map { pose(it).accent }
                            assertTrue("$case: Rand springt ${lc - lb}", abs(lc - lb) < 0.01f)
                            assertTrue("$case: Rand knickt ${(ld - lc) - (lb - la)}", abs((ld - lc) - (lb - la)) < 2e-4f)
                            // Keine Delle: Im ersten Drittel der Folgephase wird die Figur nicht langsamer als am Haltende.
                            val v0 = abs(b - a)
                            for (t in end..end + next.millis / 3 step 20L) {
                                val v = abs(pose(t + 1L).fraction - pose(t).fraction)
                                assertTrue("$case: Delle ${t - end} ms nach dem Wechsel ($v < $v0)", v >= v0 - 2e-6f)
                            }
                        }
                        start = end
                    }
                    assertTrue("$name hat ein festes Halten", holds > 0)
                }
            }
        }
        // Reduziert und „aus“: Die Lage im Halten steht bis zum Wechsel.
        val hold = BreathFormState(1f, PhaseType.HOLD_FULL, phaseMs = 6_900L, phaseLengthMs = 7_000L, target = 1f, from = 1f, nextTo = 0f, nextAims = true)
        assertTrue("Reduziert fest", Pose(hold, 0f, true, SessionLook()).fraction == 1f)
        assertTrue("„aus“ fest", Pose(hold, 0f, false, SessionLook(holdMove = HoldMove.OFF)).fraction == 1f)
        assertTrue("Vorgabe neigt sich", Pose(hold, 0f, false, SessionLook()).fraction < 1f)
        // Beenden mitten in der Neigung (wie `endAnchorOf`: Füllstand des Kerns, die Lage davor klingt aus): kein Sprung der Lage.
        val held = PhaseAnchor(PhaseType.HOLD_FULL, 1f, 1f, durationMs = 7_000L, running = true, nextTo = 0f, nextAims = true)
        val stop = 6_500L
        val end = PhaseAnchor(
            PhaseType.EXHALE, levelAt(held, stop), 0f, durationMs = 19_000L, atMs = stop, running = true, afterglow = true,
            released = held, releasedAtMs = stop,
        )
        val look = SessionLook()
        val before = Pose(held.formStateAt(stop - 1L), 0f, false, look).fraction
        val after = Pose(end.formStateAt(stop), 0f, false, look).fraction
        assertTrue("Beenden in der Neigung: $before → $after", abs(after - before) < 1e-3f)
    }

    /** Stärke des Ziel-Scheins am Ort [level] (Füllstand) in diesem Bild: alles, was dort steht (wandernd: auf 1 % genau). */
    private fun aimLightAt(p: Pose, level: Float): Float {
        fun at(x: Float) = abs(x - level) < 0.01f
        return (if (at(p.aimAt)) p.aimToAlpha else 0f) + (if (at(p.aimFrom)) p.aimFromAlpha else 0f) + (if (at(p.nextTo)) p.nextAimAlpha else 0f)
    }
}
