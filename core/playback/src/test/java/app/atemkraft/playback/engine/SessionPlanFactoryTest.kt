package app.atemkraft.playback.engine

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.adjusted
import app.atemkraft.domain.buildTimeline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Plan-Fabrik des Kerns: die Stille nach dem Atmen mit eigener Begleitung (RN-45a, KL-3), die
 * Dauerregel, die aktivierende Reihe und „Lieber nur Stille“ aus der gespeicherten Stille-Wahl, auch mit
 * „Vorher atmen“.
 */
class SessionPlanFactoryTest {

    private val cues = CueSettings()

    /** Ein Fehlschlag nennt im Stacktrace den Fall (die aufgerufene Methode). */
    @Test
    fun `Stille-Plan aus der Wahl, Dauerregel, nie Stille nach Gehen`() {
        stilleNachDemAtmen_gongsJa_saetzeNein_nieEinschlafen_dauerregel()
        atemUebung_anpassungGeklemmt_aktivierendeReihe_abschlussGongNachTonModus()
        nurStille_ausDerStilleWahl_mitSprachplan()
        stille_vorherAtmen_herkunft_ohneAnleitungKeineSaetze_nieEinschlafenBeiOffen()
    }

    /** Eine Stille-Wahl mit allem, was die Stille nach dem Atmen nicht erben darf. */
    private val busyStillness = MeditationConfig(
        mode = MeditationMode.TIMED,
        minutes = 20,
        startEndGong = false,
        gongEveryMin = 5,
        speech = true,
        bodyScan = true,
        sleepEnding = true,
    )

    private fun stilleNachDemAtmen_gongsJa_saetzeNein_nieEinschlafen_dauerregel() {
        val plan = SessionPlanFactory.breath(exercise("resonanz"), overrides = null, cues, silenceAfterByDefault = true, stillness = busyStillness)
        val silence = plan.segments.last() as Segment.Silence
        assertEquals(2, plan.segments.size)
        assertEquals(20 * 60_000L, silence.durationMs)
        assertTrue(silence.startGong && silence.endGong)
        assertNull(silence.gongEveryMs)
        assertTrue(silence.speech.isEmpty())
        assertFalse(silence.sleepEnding)

        fun minutes(overrides: IntervalOverrides?, byDefault: Boolean = true, stillness: MeditationConfig = busyStillness, id: String = "resonanz"): Long? {
            val plan = SessionPlanFactory.breath(exercise(id), overrides, cues, byDefault, stillness)
            return (plan.segments.getOrNull(1) as Segment.Silence?)?.durationMs?.div(60_000L)
        }
        // „Anpassen“ geht vor, 0 = aus; ohne Wahl die Einstellung; bei ∞ fünf Minuten (KL-3); nie nach Atmen im Gehen.
        assertEquals(7L, minutes(IntervalOverrides(silence = 7)))
        assertNull(minutes(IntervalOverrides(silence = 0)))
        assertNull(minutes(null, byDefault = false))
        assertEquals(7L, minutes(IntervalOverrides(silence = 7), byDefault = false))
        assertEquals(5L, minutes(null, stillness = busyStillness.copy(mode = MeditationMode.FREE)))
        assertNull(minutes(IntervalOverrides(silence = 7), id = "walking-breath"))
        assertEquals(SessionPlanFactory.silenceAfterBreath(20), silence)
    }

    private fun atemUebung_anpassungGeklemmt_aktivierendeReihe_abschlussGongNachTonModus() {
        val box = exercise("box-4-4-4-4")
        val adjusted = SessionPlanFactory.breath(box, IntervalOverrides(duration = 99, inhale = 6), cues, silenceAfterByDefault = false, stillness = busyStillness)
        val breath = adjusted.segments.single() as Segment.Breath
        // Box in Minuten: 99 min bleiben 99 min (kein Deckel), im angepassten Takt von 18 s.
        assertEquals(1, breath.rounds)
        assertEquals(330, breath.timeline.count { it.type == PhaseType.INHALE })
        assertEquals(PhaseDuration.Fixed(6_000L), breath.timeline.first { it.type == PhaseType.INHALE }.duration)
        // W2: Die Kurve mit Stift zeichnet den Takt, der läuft – 6 s ein statt 4 s.
        assertEquals(6_000L, breath.rhythm?.steps?.first()?.millis)
        assertTrue(breath.finishGong)
        assertTrue(adjusted.countdown)

        val quiet = SessionPlanFactory.breath(box, null, cues.copy(soundMode = SoundMode.OFF), silenceAfterByDefault = false, stillness = busyStillness)
        assertFalse((quiet.segments.single() as Segment.Breath).finishGong)
        assertEquals(box.buildTimeline().size, (quiet.segments.single() as Segment.Breath).timeline.size)

        val waking = SessionPlanFactory.breath(box.copy(activating = true), null, cues, silenceAfterByDefault = false, stillness = busyStillness)
        assertTrue((waking.segments.single() as Segment.Breath).activating)
    }

    private fun nurStille_ausDerStilleWahl_mitSprachplan() {
        val timed = SessionPlanFactory.stillness(busyStillness, random = Random(7)).segments.single() as Segment.Silence
        assertEquals(20 * 60_000L, timed.durationMs)
        assertFalse(timed.startGong)
        assertEquals(5 * 60_000L, timed.gongEveryMs)
        assertTrue(timed.sleepEnding)
        assertTrue(timed.speech.isNotEmpty())
        assertTrue(timed.speech.all { it.atMs < 20 * 60_000L })

        // ∞: offen, die Sätze reichen bis zum Horizont, nicht unendlich weit.
        val open = SessionPlanFactory.stillness(MeditationConfig(mode = MeditationMode.FREE, speech = true), random = Random(7)).segments.single() as Segment.Silence
        assertNull(open.durationMs)
        assertTrue(open.startGong && open.endGong)
        assertTrue(open.speech.size > 3)
        assertTrue(open.speech.last().atMs <= SessionPlanFactory.OPEN_SPEECH_HORIZON_MS)

        val silent = SessionPlanFactory.stillness(MeditationConfig(speech = false)).segments.single() as Segment.Silence
        assertTrue(silent.speech.isEmpty())
    }

    private fun stille_vorherAtmen_herkunft_ohneAnleitungKeineSaetze_nieEinschlafenBeiOffen() {
        val resonance = exercise(ExerciseIds.BREATH_BEFORE)
        val quiet = cues.copy(soundMode = SoundMode.OFF)
        // „Vorher atmen“: Resonanz-Atmung davor, die Stille bleibt genau die Wahl; ein Plan aus der Stille.
        val plan = SessionPlanFactory.stillness(busyStillness.copy(breathBeforeMinutes = 3), before = resonance, cues = quiet, random = Random(7))
        assertEquals(PlanOrigin.STILLNESS, plan.origin)
        val breath = plan.segments[0] as Segment.Breath
        assertEquals("Resonanz-Atmung", breath.name)
        assertEquals(resonance.adjusted(SessionConfig(minutes = 3)).buildTimeline(), breath.timeline)
        assertFalse(breath.finishGong)
        val silence = plan.segments[1] as Segment.Silence
        assertEquals(SessionPlanFactory.stillness(busyStillness, random = Random(7)).segments.single(), silence)
        assertEquals(SilenceGuide.BODY_SCAN, silence.guide)
        assertEquals(1, SessionPlanFactory.stillness(busyStillness.copy(breathBeforeMinutes = 3)).segments.size)
        assertEquals(1, SessionPlanFactory.stillness(busyStillness, before = resonance).segments.size)

        // Ohne Anleitung keine Sätze; ob eine Stimme spricht, entscheidet erst der Lauf. Bogen aus Sätzen ohne Body-Scan.
        val mute = SessionPlanFactory.stillness(busyStillness.copy(speech = false)).segments.single() as Segment.Silence
        assertTrue(mute.speech.isEmpty())
        assertEquals(SilenceGuide.NONE, mute.guide)
        assertEquals(SilenceGuide.SENTENCES, (SessionPlanFactory.stillness(busyStillness.copy(bodyScan = false)).segments.single() as Segment.Silence).guide)

        // RN-24: „Zum Einschlafen“ nie bei ∞ offen; eine Atemübung bleibt Herkunft EXERCISE.
        val open = SessionPlanFactory.stillness(busyStillness.copy(mode = MeditationMode.FREE)).segments.single() as Segment.Silence
        assertNull(open.durationMs)
        assertFalse(open.sleepEnding)
        assertEquals(PlanOrigin.EXERCISE, SessionPlanFactory.breath(resonance, null, cues, silenceAfterByDefault = true, stillness = busyStillness).origin)
    }

    private fun exercise(id: String) = BuiltInExercises.all.first { it.id == id }
}
