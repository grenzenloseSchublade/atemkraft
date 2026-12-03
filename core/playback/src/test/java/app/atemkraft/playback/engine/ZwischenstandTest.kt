package app.atemkraft.playback.engine

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CheckpointFile
import app.atemkraft.data.CueSettings
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.playback.engine.adapter.FileCheckpointPort
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.random.Random

/**
 * Zwischenstand gegen den Prozesstod (E-9) über die echte Datei: Der Kern schreibt beim Laufen, eine neue Kern-Instanz liest
 * die Datei und bietet den Lauf pausiert an derselben Stelle an; ein Zwischenstand von vor mehr als 12 h wird nur nach der
 * Logbuch-Regel nachgetragen; „In die Stille“ aus der Pause eines wieder angebotenen Laufs startet den Dienst wie „Weiter“.
 * Jeder „tote“ Kern hat seinen eigenen Scheduler, der nach dem Tod nicht mehr weiterläuft.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ZwischenstandTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val log = FakeLogbook()
    private var wall = START_WALL

    @Test
    fun prozesstod_pausiertAnDerselbenStelle_nach12StundenNurNachgetragen() {
        val file = File(folder.root, CheckpointFile.FILE_NAME)
        // „Vorher atmen“ und eine Stille mit Sätzen und Intervall-Gong: Kurve, Füllstände und Sätze gehen durch die Datei.
        val resonance = BuiltInExercises.all.single { it.id == ExerciseIds.BREATH_BEFORE }
        val config = MeditationConfig(minutes = 5, gongEveryMin = 2, speech = true, breathBeforeMinutes = 1)
        val plan = SessionPlanFactory.stillness(config, before = resonance, cues = CueSettings(), random = Random(1), countdown = false)

        val breathMs = (plan.segments[0] as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }

        // Der Prozess stirbt 15 s nach dem Übergang in die Stille; geschrieben war zuletzt dort (Eintrag des Atmens steht).
        val dead = TestCoroutineScheduler()
        val first = engine(file, dead)
        first.start(plan)
        dead.advanceTimeBy(breathMs + 15_000)
        dead.runCurrent()
        assertEquals(1, log.entries.size)

        val live = TestCoroutineScheduler()
        val foreground = FakeForeground()
        val next = engine(file, live, foreground)
        val offered = next.recover()
        live.runCurrent()
        assertEquals(Recovery.OFFERED, offered.getCompleted())
        val s = next.state.value as EngineState.Active
        assertTrue(s.paused && s.interrupted)
        assertEquals(plan, s.plan)
        assertEquals(1, s.segment)
        assertEquals(breathMs, s.activeMs)
        assertTrue("kein Dienst vor „Weiter“", foreground.calls.isEmpty())

        // „Weiter“ startet den Dienst; die Stille hängt sich an den Eintrag des Atmens wie ohne Unterbrechung.
        next.resume()
        assertEquals(listOf("hold"), foreground.calls)
        live.advanceTimeBy(90_000)
        next.stop()
        live.runCurrent()
        assertEquals(1, log.entries.size)
        assertEquals(90_000L, log.entries.single().silenceMs)
        assertEquals(START_WALL, log.entries.single().startedAtEpochMs)
        assertFalse("beendet: kein Zwischenstand mehr", file.exists())

        // Älter als 12 h: nachgetragen, was die Logbuch-Regel zuletzt schrieb (Atmen ab 1 min), nichts angeboten, Datei weg.
        val dead2 = TestCoroutineScheduler()
        engine(file, dead2).start(SessionPlanFactory.breath(resonance, null, CueSettings(), false, MeditationConfig(), countdown = false))
        dead2.advanceTimeBy(75_000)
        dead2.runCurrent()
        wall += 13 * 60 * 60_000L
        val late = TestCoroutineScheduler()
        val third = engine(file, late)
        val logged = third.recover()
        late.runCurrent()
        assertEquals(Recovery.LOGGED, logged.getCompleted())
        assertEquals(EngineState.Idle, third.state.value)
        assertEquals(2, log.entries.size)
        assertTrue(log.entries.last().durationMs in 60_000L..75_000L)
        assertFalse(file.exists())

        // Wieder angeboten, dann „In die Stille“ statt „Weiter“: Auch dann beginnt der Dienst (sonst fiele die Stille mit gesperrtem
        // Bildschirm wieder), und der Satz zur Unterbrechung gilt nicht mehr.
        val dead3 = TestCoroutineScheduler()
        engine(file, dead3).start(SessionPlanFactory.breath(resonance, null, CueSettings(), false, MeditationConfig(), countdown = false))
        dead3.advanceTimeBy(30_000)
        dead3.runCurrent()
        val after = TestCoroutineScheduler()
        val foreground3 = FakeForeground()
        val fourth = engine(file, after, foreground3)
        val offered3 = fourth.recover()
        after.runCurrent()
        assertEquals(Recovery.OFFERED, offered3.getCompleted())
        fourth.toSilence(SessionPlanFactory.silenceAfterBreath(5))
        after.runCurrent()
        assertEquals(listOf("hold"), foreground3.calls)
        val silence = fourth.state.value as EngineState.Active
        assertTrue(silence.current is Segment.Silence && !silence.paused && !silence.interrupted)
        fourth.discard()
        after.runCurrent()

        // Offene Phasen (Wim Hof) überstehen die Datei ebenso.
        val wimHof = BuiltInExercises.all.first { e -> e.segments.any { seg -> seg.phases.any { it.duration == PhaseDuration.UntilUrge } } }
        val open = SessionPlanFactory.breath(wimHof, null, CueSettings(), false, MeditationConfig())
        val point = ResumePoint(open, 0, 0, 0L, 0L, 0L, 0L, 0L, 0, START_WALL)
        val port = FileCheckpointPort(file, Dispatchers.Unconfined)
        val loaded = runBlocking {
            port.save(Checkpoint(wall, emptyList(), point))
            port.load()
        }
        assertEquals(point, loaded?.resume)
    }

    private fun engine(file: File, scheduler: TestCoroutineScheduler, foreground: FakeForeground = FakeForeground()): SessionEngine {
        val dispatcher = StandardTestDispatcher(scheduler)
        return SessionEngine({ scheduler.currentTime }, dispatcher, log, foreground, { 0L }, { wall + scheduler.currentTime }, FileCheckpointPort(file, dispatcher))
    }

    private companion object {
        const val START_WALL = 1_000_000L
    }
}
