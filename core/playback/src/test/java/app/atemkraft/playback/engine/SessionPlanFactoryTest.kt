package app.atemkraft.playback.engine

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.buildTimeline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Plan-Fabrik des Kerns: die Stille nach dem Atmen mit eigener Begleitung (RN-45a, KL-3), die
 * Dauerregel, die aktivierende Reihe und „Lieber nur Stille“ aus der gespeicherten Stille-Wahl.
 */
class SessionPlanFactoryTest {

    private val cues = CueSettings()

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

    @Test
    fun stilleNachDemAtmen_gongsJa_saetzeNein_nieEinschlafen_dauerregel() {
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

    @Test
    fun atemUebung_anpassungGeklemmt_aktivierendeReihe_abschlussGongNachTonModus() {
        val box = exercise("box-4-4-4-4")
        val adjusted = SessionPlanFactory.breath(box, IntervalOverrides(duration = 99, inhale = 6), cues, silenceAfterByDefault = false, stillness = busyStillness)
        val breath = adjusted.segments.single() as Segment.Breath
        // Wie die Detailseite von 2.11: Runden in den Grenzen des Steppers, eigene Phasenlänge.
        assertEquals(15, breath.rounds)
        assertEquals(PhaseDuration.Fixed(6_000L), breath.timeline.first { it.type == PhaseType.INHALE }.duration)
        assertTrue(breath.finishGong)
        assertTrue(adjusted.countdown)

        val quiet = SessionPlanFactory.breath(box, null, cues.copy(soundMode = SoundMode.OFF), silenceAfterByDefault = false, stillness = busyStillness)
        assertFalse((quiet.segments.single() as Segment.Breath).finishGong)
        assertEquals(box.buildTimeline().size, (quiet.segments.single() as Segment.Breath).timeline.size)

        val waking = SessionPlanFactory.breath(box.copy(activating = true), null, cues, silenceAfterByDefault = false, stillness = busyStillness)
        assertTrue((waking.segments.single() as Segment.Breath).activating)
    }

    @Test
    fun nurStille_ausDerStilleWahl_mitSprachplan() {
        val timed = SessionPlanFactory.stillness(busyStillness, Random(7)).segments.single() as Segment.Silence
        assertEquals(20 * 60_000L, timed.durationMs)
        assertFalse(timed.startGong)
        assertEquals(5 * 60_000L, timed.gongEveryMs)
        assertTrue(timed.sleepEnding)
        assertTrue(timed.speech.isNotEmpty())
        assertTrue(timed.speech.all { it.atMs < 20 * 60_000L })

        // ∞: offen, die Sätze reichen bis zum Horizont, nicht unendlich weit.
        val open = SessionPlanFactory.stillness(MeditationConfig(mode = MeditationMode.FREE, speech = true), Random(7)).segments.single() as Segment.Silence
        assertNull(open.durationMs)
        assertTrue(open.startGong && open.endGong)
        assertTrue(open.speech.size > 3)
        assertTrue(open.speech.last().atMs <= SessionPlanFactory.OPEN_SPEECH_HORIZON_MS)

        val silent = SessionPlanFactory.stillness(MeditationConfig(speech = false)).segments.single() as Segment.Silence
        assertTrue(silent.speech.isEmpty())
    }

    private fun exercise(id: String) = BuiltInExercises.all.first { it.id == id }
}
