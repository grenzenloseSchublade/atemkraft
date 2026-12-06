package app.atemkraft.playback.engine

import app.atemkraft.cue.BreathWave
import app.atemkraft.cue.PhaseWord
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.MeditationCues
import app.atemkraft.domain.BreathSide
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RuntimePhase
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionTiming
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.UncaughtErrors
import app.atemkraft.domain.adjusted
import app.atemkraft.domain.buildTimeline
import app.atemkraft.playback.SpeechCue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.concurrent.thread

/**
 * Der Ablauf-Kern in virtueller Zeit (docs/spec/ablauf-kern.md, Pflichtfälle): Uhr und Dispatcher vom
 * Test-Scheduler, Logbuch und Service-Halter als Attrappen aus `:core:testing`. Dazu die Sonderabläufe, die
 * bis 2.11 der `PlaybackFlowTest` an den alten Abläufen prüfte (A-20): Wim Hof mit offenem Halten und
 * abgezogenem Kopfhörer, offene Stille mit Gong an der aktiven Zeit.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SessionEngineTest {

    private var log = FakeLogbook()
    private var foreground = FakeForeground()

    /**
     * Mehrere Fälle in einem Test (Tests verschlankt 2026-12-05): je Fall frische Attrappen und eigene virtuelle Zeit; ein
     * Fehlschlag (auch eine Ausnahme) nennt den Fall.
     */
    private fun faelle(vararg faelle: Pair<String, suspend TestScope.() -> Unit>) {
        faelle.forEach { (name, fall) ->
            log = FakeLogbook()
            foreground = FakeForeground()
            try {
                runTest { fall() }
            } catch (e: Throwable) {
                // Auch ein ClassCastException auf den Zustand oder eine Zeitüberschreitung von runTest nennen den Fall.
                throw AssertionError("Fall „$name“: $e", e)
            }
        }
    }

    /** Regel 2 und 6 (ablauf-kern.md): ein Lauf ergibt genau einen Eintrag und an jedem Übergang genau einen Gong – in jeder Folge. */
    @Test
    fun `Logbuch-Regel - ein Lauf, ein Eintrag, ein Gong`() = faelle(
        "Atmen, dann Stille" to { atmenDannStille_istEinLaufMitEinemGongUndEinemEintrag() },
        "Vorher atmen stumm, Nochmal" to { vorherAtmenStumm_mitStartGong_undNochmalWiederholtDenPlan() },
        "Vorher atmen, Stille steht in der Pause" to { vorherAtmen_einEintragUndEinGong_stilleStehtInDerPause_nochmalBeideSegmente() },
        "In die Stille über und unter 60 s" to { inDieStille_ueberUndUnter60s_einGong_bilanzGleichLogbuch() },
        "Rückweg In die Stille und Von vorne" to { rueckweg_inDieStilleUndVonVorne_ohneGong_genauEinEintrag() },
        "Ersetzen, Stille zugeschaltet, Stopp unter 1 min" to { ersetzen_stilleZugeschaltet_stoppUnterEinerMinute_bilanzGleichLogbuch_threadVertrag() },
    )

    /** Regel 7: Pause und Restzeit aus der Uhr, nicht vom letzten Tick; Countdown und offenes Halten pausieren nicht; „Wo bin ich?“. */
    @Test
    fun `Pause und Restzeit exakt, Stand der Stille`() = faelle(
        "Pause, Restzeit exakt" to { pause_nichtImCountdownUndNichtImOffenenHalten_restzeitExakt() },
        "Countdown überspringen, Wo bin ich" to { countdownUeberspringen_undWoBinIch_inPauseUndOffenemHalten() },
        "Stand der Stille" to { stilleStand_alsTabelle() },
    )

    /** Offene Phasen warten und zählen, der Gong folgt der aktiven Zeit (A-20, bis 2.11 im `PlaybackFlowTest`). */
    @Test
    fun `Offene Phasen und Gong an der aktiven Zeit`() = faelle(
        "Wim Hof, offenes Halten, Kopfhörer" to { wimHof_offenesHaltenWartetUndZaehlt_abgezogenerKopfhoererPausiertNicht() },
        "Offene Stille" to { offeneStille_gongAnDerAktivenZeit_pauseZaehltNicht_endeUnterUndAbEinerMinute() },
        "Intervall-Gong, Einschlafen, Tonverlust" to { stille_intervallGongEinschlafen_ruheNachWeiter_tonverlustSichtbar() },
    )

    /** Was Ohr, Haut und Stimme führt, auch mit geschlossenen Augen: Ton, Ansage, Welle, dunkel, Tonverlust – als Tabellen. */
    @Test
    fun `Signale als Tabelle`() = faelle(
        "Audio je Phase" to { audioIntent_alsTabelle() },
        "Tonverlust und dunkel" to { tonverlustUndDunkel_alsTabelle() },
        "Dunkel: Vorankündigung einmal je Phase" to { dunkel_vorankuendigungEinmalJePhase_atemzuegeGezaehlt() },
        "Dunkel: Stimme ruht nach drei Atemzügen" to { dunkel_stimmeRuhtNachDreiAtemzuegen_halteImpulsUndVorankuendigung_alsTabelle() },
        "Phasenwort" to { phaseWord() },
        "Welle folgt dem Kreis" to { breathWave() },
    )

    /**
     * Takt über 30 min (PLAN N11, virtuell): Die Uhr weckt den Kern nach jedem Warten 0–8 ms zu spät ([SpaeteUhr]), wie ein Gerät.
     * Jeder Phasenwechsel einer 30-min-Resonanz und einer 30-min-Box liegt trotzdem höchstens ein spätes Aufwachen hinter der
     * Summe der Phasen davor – die Verspätung sammelt sich nicht an, auch nicht nach Pausen, im Sekundentakt der Oberfläche und nach
     * einem Prozesstod mit Zwischenstand. Ein Anker auf „jetzt“ statt auf das Soll-Ende scheitert hier. Am Gerät bleibt die
     * Messung mit echter Uhr (Bildschirm an und aus).
     */
    @Test
    fun `Takt über 30 min ohne Drift`() = faelle(
        "Resonanz 5,5/5,5, Takt nach Ereignis" to { takt30(resonanz30(), Takt.EREIGNIS) },
        "Box 4-4-4-4, Takt je Bild" to { takt30(box30(), Takt.BILD) },
        "Resonanz mit drei Pausen, Sekundentakt" to {
            takt30(resonanz30(), Takt.SEKUNDE, pausen = listOf(61_234L to 5_000L, 9 * MIN + 777L to 120_001L, 25 * MIN + 5_499L to 33L))
        },
        "Box nach Prozesstod" to { takt30NachProzesstod(box30(), todNachMs = 17 * MIN + 2_345L) },
    )

    private suspend fun TestScope.atmenDannStille_istEinLaufMitEinemGongUndEinemEintrag() {
        val engine = engine()
        val events = record(engine)
        val plan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000), rounds = 2), silence(120_000, speech = listOf(SpeechCue(30_000, "Satz")))))
        engine.start(plan)
        advanceTimeBy(3_000 + 20_000 + 120_000 + 1)

        // Regel 6: Der Abschluss-Gong der Atemübung ist der Beginn der Stille – ein Gong statt zwei.
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        assertEquals(listOf("Satz"), events.filterIsInstance<EngineEvent.Speak>().map { it.text })
        assertTrue(EngineEvent.SegmentChanged(1) in events)
        // Regel 2: ein Eintrag, die Stille hängt daran.
        val entry = log.entries.single()
        assertEquals(140_000L, entry.durationMs)
        assertEquals(120_000L, entry.silenceMs)
        assertEquals(2, entry.roundsCompleted)
        val finished = engine.state.value as EngineState.Finished
        assertEquals(EndReason.NATURAL, finished.reason)
        assertEquals(1L, finished.logId)
        assertEquals(Feeling.CALM_SCALE, finished.feelingOptions)
        // B12: ein Halter für den ganzen Lauf, frei erst nach dem Ausklang.
        assertEquals(listOf("hold"), foreground.calls)
        advanceTimeBy(3_000)
        runCurrent()
        assertEquals(listOf("hold", "release"), foreground.calls)

        engine.answerFeeling(Feeling.CALMER)
        runCurrent()
        assertEquals(FeelingAnswer(Feeling.CALMER), log.answers[1L])
    }

    private suspend fun TestScope.vorherAtmenStumm_mitStartGong_undNochmalWiederholtDenPlan() {
        val engine = engine()
        val events = record(engine)
        engine.start(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 5_000), phase(PhaseType.EXHALE, 5_000)), silence(60_000))))
        engine.toggleMute() // im Countdown stumm: kein Ausklang, also eigener Start-Gong der Stille
        advanceTimeBy(3_000 + 10_000 + 60_000 + 1)
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.START, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        assertTrue(engine.state.value is EngineState.Finished)

        events.clear()
        engine.again()
        assertFalse(engine.muted.value)
        advanceTimeBy(3_000 + 10_000 + 60_000 + 1)
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        assertEquals(listOf(60_000L, 60_000L), log.entries.map { it.silenceMs })
        assertEquals(listOf(70_000L, 70_000L), log.entries.map { it.durationMs })
    }

    private suspend fun TestScope.vorherAtmen_einEintragUndEinGong_stilleStehtInDerPause_nochmalBeideSegmente() {
        val engine = engine()
        val events = record(engine)
        val resonance = BuiltInExercises.all.first { it.id == ExerciseIds.BREATH_BEFORE }
        val config = MeditationConfig(minutes = 5, gongEveryMin = 3, breathBeforeMinutes = 1)
        val plan = SessionPlanFactory.stillness(config, before = resonance, cues = CueSettings(soundMode = SoundMode.CUES))
        val breathMs = (plan.segments[0] as Segment.Breath).timeline.sumOf { (it.duration as PhaseDuration.Fixed).millis }
        engine.start(plan)
        advanceTimeBy(3_000 + breathMs + 60_000)
        engine.pause()
        // „Wo bin ich?“ in der Stille: nächster Gong bei 3 min; in der Pause steht alles.
        val expected = SilenceInfo(60_000L, 240_000L, 120_000L, SilenceGuide.NONE, 0, 0, sleepEnding = false, endGong = true, paused = true)
        assertEquals(expected, silenceInfoOf(engine.state.value))
        advanceTimeBy(30_000)
        assertEquals(expected, silenceInfoOf(engine.state.value))
        engine.resume()
        advanceTimeBy(240_001)

        // Regel 6: Der Abschluss-Gong ist der Beginn der Stille; Regel 2: ein Eintrag „Resonanz-Atmung → Stille“.
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.INTERVAL, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        val entry = log.entries.single()
        assertEquals(ExerciseIds.BREATH_BEFORE, entry.exerciseId)
        assertEquals("Resonanz-Atmung", entry.exerciseName)
        assertEquals(300_000L, entry.silenceMs)
        assertEquals(breathMs + 300_000L, entry.durationMs)
        assertEquals(Feeling.CALM_SCALE, (engine.state.value as EngineState.Finished).feelingOptions)

        // „Nochmal“ wiederholt den ganzen Plan samt Herkunft.
        engine.again()
        assertEquals(plan, (engine.state.value as EngineState.Preparing).plan)
        assertEquals(PlanOrigin.STILLNESS, engine.lastPlan?.origin)
        engine.discard()
    }

    private fun stilleStand_alsTabelle() {
        fun info(silence: Segment.Silence, elapsedMs: Long, spoken: Int = 0) = silenceInfoOf(active(SessionPlan(listOf(silence))).copy(elapsedMs = elapsedMs, spoken = spoken))
        val min = 60_000L
        val every10 = silence(20 * min).copy(gongEveryMs = 10 * min)
        // RN-25: „12:48 verbleibend · nächster Gong in 2:48“; kein Intervall-Gong auf dem Ende.
        assertEquals(12 * min + 48_000, info(every10, 7 * min + 12_000)?.remainingMs)
        assertEquals(2 * min + 48_000, info(every10, 7 * min + 12_000)?.nextGongInMs)
        assertNull(info(every10, 12 * min)?.nextGongInMs)
        assertNull(info(silence(20 * min), 0L)?.nextGongInMs)
        // „Zum Einschlafen“: die letzten 2 min ohne Gong, kein End-Gong.
        val sleep = silence(10 * min, sleepEnding = true).copy(gongEveryMs = 2 * min)
        assertEquals(30_000L, info(sleep, 5 * min + 30_000)?.nextGongInMs)
        assertNull(info(sleep, 6 * min)?.nextGongInMs)
        assertFalse(info(sleep, 0L)!!.endGong)
        // ∞: kein Rest, die Gongs laufen weiter.
        val open = silence(null).copy(gongEveryMs = 5 * min)
        assertNull(info(open, 61 * min)?.remainingMs)
        assertEquals(4 * min, info(open, 61 * min)?.nextGongInMs)

        // Body-Scan zählt nur die Stellen des Körpers, nicht den Ausklang; Sätze zählen alle.
        val scan = MeditationCues.bodyScan.take(3).mapIndexed { i, t -> SpeechCue(i * min, t) } + SpeechCue(9 * min, MeditationCues.closing)
        val scanInfo = info(silence(10 * min, speech = scan).copy(guide = SilenceGuide.BODY_SCAN), 9 * min, spoken = 4)!!
        assertEquals(3 to 3, scanInfo.spoken to scanInfo.speechCount)
        val sentences = info(silence(10 * min, speech = scan).copy(guide = SilenceGuide.SENTENCES), 2 * min, spoken = 2)!!
        assertEquals(2 to 4, sentences.spoken to sentences.speechCount)

        // Nur in der Stille.
        assertNull(silenceInfoOf(active(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000)))))))
        assertNull(silenceInfoOf(EngineState.Idle))
    }

    private suspend fun TestScope.pause_nichtImCountdownUndNichtImOffenenHalten_restzeitExakt() {
        val engine = engine()
        val events = record(engine)
        engine.start(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.HOLD_EMPTY, null), phase(PhaseType.EXHALE, 4_000)))))
        advanceTimeBy(1_000)
        engine.pause()
        assertTrue(engine.state.value is EngineState.Preparing)

        advanceTimeBy(2_000 + 1_234)
        engine.pause()
        val paused = engine.state.value as EngineState.Active
        assertTrue(paused.paused)
        // Regel 7: aus der Uhr, nicht vom letzten Tick (der lag bei 1 221 ms).
        assertEquals(2_766L, paused.remainingMs)
        assertEquals(1_234L, paused.activeMs)

        advanceTimeBy(10_000)
        assertEquals(1_234L, (engine.state.value as EngineState.Active).activeMs)
        engine.resume()
        runCurrent()
        val resumed = events.filterIsInstance<EngineEvent.PhaseStarted>().last()
        assertFalse(resumed.fresh)
        assertEquals(2_766L, resumed.audio.durationMs)
        assertEquals(1_234L, resumed.audio.elapsedMs)

        advanceTimeBy(2_766 + 5_000)
        engine.pause()
        val waiting = engine.state.value as EngineState.Active
        assertTrue(waiting.waiting)
        assertFalse(waiting.paused)
        engine.continueOpenPhase()
        advanceTimeBy(4_000 + 1)
        assertEquals(13_000L, (engine.state.value as EngineState.Finished).activeMs)
        assertEquals(13_000L, log.entries.single().durationMs)
    }

    @Test
    fun `Fehler ab 60 s schreibt wie ein Stopp und gibt den Dienst frei`() = runTest {
        var failOnce = false
        val engine = engine(
            clock = MonotonicClock {
                if (failOnce) {
                    failOnce = false
                    error("Testfehler")
                }
                testScheduler.currentTime
            },
        )
        engine.start(SessionPlan(listOf(silence(null)), countdown = false))
        advanceTimeBy(90_000)
        failOnce = true
        advanceTimeBy(1_000)

        assertEquals(EngineState.Idle, engine.state.value)
        val entry = log.entries.single()
        assertEquals(SessionKind.MEDITATION, entry.kind)
        assertTrue(entry.durationMs in 90_000L..91_000L)
        assertEquals("IllegalStateException", UncaughtErrors.last.value)
        assertEquals(listOf("hold", "release"), foreground.calls)
    }

    @Test
    fun `Befinden wartet aufs Schreiben, Abbruch verliert nichts`() = runTest {
        val engine = engine()
        val plan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000))), countdown = false)

        // Regel 8: Die Antwort während des Schreibens wartet darauf.
        val first = CompletableDeferred<Unit>().also { log.gate = it }
        engine.start(plan)
        advanceTimeBy(10_001)
        assertTrue(engine.state.value is EngineState.Finishing)
        engine.answerFeeling(Feeling.CALMER)
        first.complete(Unit)
        runCurrent()
        assertEquals(FeelingAnswer(Feeling.CALMER), (engine.state.value as EngineState.Finished).answer)
        assertEquals(FeelingAnswer(Feeling.CALMER), log.answers[1L])

        // Regel 5 (B4): Beenden während Finishing – der Eintrag kommt trotzdem.
        val second = CompletableDeferred<Unit>().also { log.gate = it }
        engine.again()
        advanceTimeBy(10_001)
        assertTrue(engine.state.value is EngineState.Finishing)
        engine.stop()
        assertEquals(EngineState.Idle, engine.state.value)
        second.complete(Unit)
        runCurrent()
        assertEquals(2, log.entries.size)

        // B9: Schreiben scheitert – Ende ohne Frage statt Warten ohne Ende.
        log.gate = null
        log.failAppend = true
        engine.again()
        advanceTimeBy(10_001)
        val failed = engine.state.value as EngineState.Finished
        assertNull(failed.logId)
        assertTrue(failed.feelingOptions.isEmpty())
        engine.answerFeeling(Feeling.CALMER)
        assertNull((engine.state.value as EngineState.Finished).answer)
    }

    /**
     * Rückweg (Entscheidung 2026-12-02, Befund 5): „In die Stille“ und „Von vorne“ lassen sich in der Frist zurücknehmen – ohne
     * Gong, an derselben Stelle, und der Lauf kommt genau einmal ins Logbuch. Nach der Frist gilt der Wechsel, sein Eintrag kommt.
     */
    private suspend fun TestScope.rueckweg_inDieStilleUndVonVorne_ohneGong_genauEinEintrag() {
        val engine = engine()
        val events = record(engine)
        val plan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000), rounds = 12)), countdown = false)
        fun active() = engine.state.value as EngineState.Active

        // In die Stille nach 95 s, nach 5 s zurück: Ausatmen der 10. Runde mit 5 s Rest, die Stille zählt nicht.
        engine.start(plan)
        advanceTimeBy(95_000)
        engine.toSilence(silence(60_000), undoWindowMs = UNDO_WINDOW_MS)
        assertEquals(UndoOffer(UndoKind.TO_SILENCE, UNDO_WINDOW_MS), active().undo)
        advanceTimeBy(5_000)
        assertTrue("der Eintrag wartet die Frist ab", log.entries.isEmpty())
        events.clear()
        engine.undo()
        runCurrent()
        assertTrue(active().current is Segment.Breath)
        assertEquals(19, active().phaseIndex)
        assertEquals(5_000L, active().remainingMs)
        assertEquals(95_000L, active().activeMs)
        assertNull(active().undo)
        assertTrue("ohne Gong", events.none { it is EngineEvent.Gong })
        assertFalse("ohne Wechselton", events.filterIsInstance<EngineEvent.PhaseStarted>().single().fresh)
        assertEquals(1, (engine.lastPlan ?: plan).segments.size)
        advanceTimeBy(25_001)
        assertEquals(120_000L, log.entries.single().durationMs)
        assertEquals(12, log.entries.single().roundsCompleted)

        // Frist verstrichen: Der Eintrag des Atmens kommt jetzt, ein Rückweg wirkt nicht mehr.
        engine.start(plan)
        advanceTimeBy(70_000)
        engine.toSilence(silence(60_000), undoWindowMs = UNDO_WINDOW_MS)
        advanceTimeBy(UNDO_WINDOW_MS - 1)
        assertEquals(1, log.entries.size)
        advanceTimeBy(2)
        assertNull(active().undo)
        assertEquals(70_000L, log.entries.last().durationMs)
        engine.undo()
        assertTrue(active().current is Segment.Silence)
        engine.discard()
        assertEquals(2, log.entries.size)

        // „Von vorne“ in der Pause, zurück im Countdown bzw. ersten Atemzug: der alte Lauf genau dort, pausiert; ein Eintrag am Ende.
        engine.start(plan.copy(countdown = true))
        advanceTimeBy(3_000 + 80_000)
        engine.pause()
        val paused = active()
        engine.again(undoWindowMs = UNDO_WINDOW_MS)
        assertEquals(UndoOffer(UndoKind.RESTART, UNDO_WINDOW_MS), (engine.state.value as EngineState.Preparing).undo)
        advanceTimeBy(4_000)
        assertEquals(UndoKind.RESTART, active().undo?.kind)
        engine.undo()
        assertEquals(paused, engine.state.value)
        engine.resume()
        advanceTimeBy(40_001)
        assertTrue(engine.state.value is EngineState.Finished)
        assertEquals(listOf(120_000L, 70_000L, 120_000L), log.entries.map { it.durationMs })
    }

    private suspend fun TestScope.ersetzen_stilleZugeschaltet_stoppUnterEinerMinute_bilanzGleichLogbuch_threadVertrag() {
        val engine = engine()
        val events = record(engine)
        // Regel 1: start ersetzt den laufenden Plan; ab einer Minute mit den vollständigen Runden, ohne Lücke im Halter.
        engine.start(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000), rounds = 10)), countdown = false))
        advanceTimeBy(70_500)
        val wake = breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000)).copy(activating = true, finishGong = false)
        engine.start(SessionPlan(listOf(wake), countdown = false))
        runCurrent()
        assertEquals(70_500L, log.entries.single().durationMs)
        assertEquals(7, log.entries.single().roundsCompleted)
        assertEquals(listOf("hold"), foreground.calls)

        // „Danach in die Stille“ während der Übung zugeschaltet; ohne hörbaren Abschluss-Gong eigener Start-Gong (Regel 6).
        advanceTimeBy(5_000)
        engine.setSilenceTail(silence(120_000))
        advanceTimeBy(5_000 + 30_000)
        engine.onFocusLost(true)
        assertEquals(SoundLoss.FOCUS, (engine.state.value as EngineState.Active).soundLoss)
        engine.stop()
        runCurrent()
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.START, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        val finished = engine.state.value as EngineState.Finished
        assertEquals(EndReason.USER, finished.reason)
        // Stille unter einer Minute: Eintrag unverändert, Bilanz gleich Logbuch.
        assertEquals(10_000L, log.entries.last().durationMs)
        assertNull(log.entries.last().silenceMs)
        assertEquals(10_000L, finished.activeMs)
        assertEquals(0L, finished.silenceMs)
        // Ende in der Stille: ruhige Reihe wie heute, obwohl die Übung aktiviert.
        assertEquals(Feeling.CALM_SCALE, finished.feelingOptions)
        // Fokus fort: kein hörbarer End-Gong, der Halter fällt sofort (Regel 9 im Kern).
        assertEquals(0L, finished.tailMs)
        assertEquals(listOf("hold", "release"), foreground.calls)

        // Thread-Vertrag: ein Aufruf von einem fremden Thread wird abgewiesen, bevor er etwas ändert.
        var error: Throwable? = null
        thread { error = runCatching { engine.again() }.exceptionOrNull() }.join()
        assertTrue(error is IllegalStateException)
        assertTrue(engine.state.value is EngineState.Finished)

        // „Nochmal“ nimmt den Plan mit Stille; Stopp unter einer Minute: kein Eintrag, kein Ende-Screen.
        engine.onFocusLost(false)
        engine.again()
        assertEquals(2, (engine.state.value as EngineState.Preparing).plan.segments.size)
        advanceTimeBy(5_000)
        engine.stop()
        assertEquals(EngineState.Idle, engine.state.value)
        assertEquals(2, log.entries.size)
    }

    private suspend fun TestScope.stille_intervallGongEinschlafen_ruheNachWeiter_tonverlustSichtbar() {
        val engine = engine()
        val events = record(engine)
        val sleep = Segment.Silence(10 * 60_000L, startGong = true, endGong = true, gongEveryMs = 2 * 60_000L, speech = listOf(SpeechCue(5 * 60_000L, "Satz")), sleepEnding = true)
        engine.start(SessionPlan(listOf(sleep), countdown = false))
        advanceTimeBy(4 * 60_000L + 50_000)
        engine.pause()
        engine.resume()
        // Der Satz wäre bei 5:00 fällig; nach dem Weiter bleibt es 15 s still.
        advanceTimeBy(14_000)
        assertTrue(events.none { it is EngineEvent.Speak })
        advanceTimeBy(2_000)
        assertEquals(listOf("Satz"), events.filterIsInstance<EngineEvent.Speak>().map { it.text })

        // Tonverlust im Zustand: Unfreiwilliges vor dem Stummschalter.
        fun loss() = (engine.state.value as EngineState.Active).soundLoss
        engine.onUnplugged()
        assertEquals(SoundLoss.UNPLUGGED, loss())
        assertTrue("Kopfhörer ab: auch die Stimme schweigt", engine.voiceMuted.value)
        engine.onFocusLost(true)
        assertEquals(SoundLoss.FOCUS, loss())
        engine.onFocusLost(false)
        assertEquals(SoundLoss.UNPLUGGED, loss())
        engine.toggleMute()
        assertNull(loss())
        engine.toggleMute()
        assertEquals(SoundLoss.MUTED, loss())
        assertFalse("„Ton“ aus nimmt nur die Töne", engine.voiceMuted.value)

        // „Zum Einschlafen“: Intervall-Gong bei 2, 4 und 6 min, die letzten 2 min still, kein End-Gong.
        advanceTimeBy(5 * 60_000L)
        assertEquals(listOf(GongKind.START, GongKind.INTERVAL, GongKind.INTERVAL, GongKind.INTERVAL), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        assertEquals(0L, (engine.state.value as EngineState.Finished).tailMs)
        assertEquals(listOf("hold", "release"), foreground.calls)
    }

    private suspend fun TestScope.inDieStille_ueberUndUnter60s_einGong_bilanzGleichLogbuch() {
        val engine = engine()
        val events = record(engine)
        // Über einer Minute (Regel 12): Eintrag der Übung mit den vollen Runden, die Stille hängt daran.
        engine.start(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000), rounds = 12)), countdown = false))
        advanceTimeBy(95_000)
        engine.toSilence(silence(60_000))
        assertEquals(1, (engine.state.value as EngineState.Active).segment)
        advanceTimeBy(60_001)
        // Regel 6: Der Abschluss-Gong klingt hörbar aus, er ist der Beginn der Stille.
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        val entry = log.entries.single()
        assertEquals(9, entry.roundsCompleted)
        assertEquals(155_000L, entry.durationMs)
        assertEquals(60_000L, entry.silenceMs)
        val finished = engine.state.value as EngineState.Finished
        assertEquals(155_000L, finished.activeMs)
        assertEquals(Feeling.CALM_SCALE, finished.feelingOptions)
        // „Nochmal“ nimmt den Plan mit der Stille.
        engine.again()
        assertEquals(2, (engine.state.value as EngineState.Preparing).plan.segments.size)
        engine.stop()

        // Unter einer Minute, aus der Pause, mit der Stille aus dem Plan: kein Eintrag der Übung, die Stille zählt für sich.
        events.clear()
        engine.start(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.EXHALE, 6_000), rounds = 12), silence(120_000)), countdown = false))
        advanceTimeBy(30_000)
        engine.pause()
        engine.toSilence(null)
        val silence = engine.state.value as EngineState.Active
        assertTrue(silence.current is Segment.Silence)
        assertFalse(silence.paused)
        engine.toSilence(silence(60_000)) // in der Stille wirkungslos
        advanceTimeBy(120_001)
        assertEquals(listOf(GongKind.BREATH_FINISH, GongKind.END), events.filterIsInstance<EngineEvent.Gong>().map { it.kind })
        val meditation = log.entries.last()
        assertEquals(SessionKind.MEDITATION, meditation.kind)
        assertEquals(120_000L, meditation.durationMs)
        assertEquals(120_000L, (engine.state.value as EngineState.Finished).activeMs)
        assertEquals(2, log.entries.size)

        // Ohne Stille im Plan und ohne Ersatz bleibt die Übung, wie sie ist.
        engine.start(SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000))), countdown = false))
        advanceTimeBy(1_000)
        engine.toSilence(null)
        assertTrue((engine.state.value as EngineState.Active).current is Segment.Breath)
        engine.discard()
    }

    private suspend fun TestScope.countdownUeberspringen_undWoBinIch_inPauseUndOffenemHalten() {
        val engine = engine()
        val plan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.HOLD_EMPTY, null), phase(PhaseType.EXHALE, 4_000), rounds = 2), silence(60_000)))
        engine.start(plan)
        assertNull(positionOf(engine.state.value))
        advanceTimeBy(1_000)
        // „Tippen beginnt sofort“: kein Warten auf die restlichen zwei Sekunden.
        engine.skipCountdown()
        advanceTimeBy(2_000)
        engine.pause()
        val paused = positionOf(engine.state.value)!!
        assertTrue(paused.paused)
        assertEquals(PhaseType.INHALE, paused.phase?.type)
        assertEquals(1 to 2, paused.round to paused.roundCount)
        assertEquals(2_000L, paused.phaseRemainingMs)
        // Rest der Übung aus festen Teilen; das offene Halten macht ihn zur Untergrenze.
        assertEquals(2_000L + 4_000 + 4_000 + 4_000, paused.segmentRemainingMs)
        assertTrue(paused.segmentOpen)
        assertEquals(14_000L + 60_000, paused.remainingMs)
        assertEquals(PhaseType.HOLD_EMPTY, (paused.next as Next.Phase).phase.type)

        engine.resume()
        advanceTimeBy(2_000 + 5_000)
        val waiting = positionOf(engine.state.value)!!
        assertTrue(waiting.waiting)
        assertNull(waiting.phaseRemainingMs)
        assertEquals(12_000L, waiting.segmentRemainingMs)
        assertEquals(PhaseType.EXHALE, (waiting.next as Next.Phase).phase.type)

        // Letzte Phase der Übung: als Nächstes kommt die Stille.
        engine.continueOpenPhase()
        advanceTimeBy(4_000 + 4_000 + 1_000)
        engine.continueOpenPhase()
        advanceTimeBy(1_000)
        val last = positionOf(engine.state.value)!!
        assertEquals(2 to 2, last.round to last.roundCount)
        assertEquals(Next.Silence(60_000L), last.next)
        // Der Zustand ist der Stand des letzten Takts (höchstens ein Bild alt).
        assertTrue(last.remainingMs - 60_000 in 3_000L..3_000L + SessionTiming.FRAME_MS)
        assertFalse(last.remainingOpen)
        engine.discard()
    }

    private fun tonverlustUndDunkel_alsTabelle() {
        val breathPlan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000)).copy(finishGong = false), silence(60_000)))
        val breathActive = active(breathPlan)
        val quietSilence = active(SessionPlan(listOf(silence(60_000).copy(startGong = false, endGong = false))))
        val cues = CueSettings(soundMode = SoundMode.CUES, haptics = true)
        val mute = CueSettings(soundMode = SoundMode.OFF, haptics = false, speakPhases = false)

        // Tonverlust nur, wenn etwas klingen würde, und nie für den eigenen Stummschalter.
        assertEquals(SoundLoss.FOCUS, noticeableSoundLoss(breathActive.copy(soundLoss = SoundLoss.FOCUS), cues))
        assertEquals(SoundLoss.UNPLUGGED, noticeableSoundLoss(breathActive.copy(soundLoss = SoundLoss.UNPLUGGED), cues))
        assertNull(noticeableSoundLoss(breathActive.copy(soundLoss = SoundLoss.MUTED), cues))
        assertNull(noticeableSoundLoss(breathActive.copy(soundLoss = SoundLoss.FOCUS), mute))
        assertNull(noticeableSoundLoss(quietSilence.copy(soundLoss = SoundLoss.FOCUS), cues))
        assertEquals(SoundLoss.FOCUS, noticeableSoundLoss(active(SessionPlan(listOf(silence(60_000)))).copy(soundLoss = SoundLoss.FOCUS), mute))

        // Gongs: Der Abschluss-Gong hängt am Plan, die der Stille nicht am Ton-Modus; stumm und Fokus fort nehmen alle.
        assertFalse(gongAudible(GongKind.BREATH_FINISH, breathPlan, muted = false, focusLost = false))
        assertTrue(gongAudible(GongKind.START, breathPlan, muted = false, focusLost = false))
        assertFalse(gongAudible(GongKind.END, breathPlan, muted = true, focusLost = false))
        assertFalse(gongAudible(GongKind.END, breathPlan, muted = false, focusLost = true))
        // Phasenbeginn klingt wie ein laufendes Atem-Segment, auch wenn der Zustand noch der Countdown ist.
        assertTrue(phaseStartIntent(breathPlan, cues, muted = false, focusLost = false).phaseTones)

        // Dunkel nur, wenn Ton, Stimme oder Vibration führen.
        assertTrue(darkAllowed(cues))
        assertTrue(darkAllowed(mute.copy(haptics = true)))
        assertTrue(darkAllowed(mute.copy(speakPhases = true)))
        assertFalse(darkAllowed(mute))
    }

    private suspend fun TestScope.dunkel_vorankuendigungEinmalJePhase_atemzuegeGezaehlt() {
        val engine = engine()
        val events = record(engine)
        // Physiological Sigh mit Halten: 2 s ein, 1 s nach, 4 s halten, 6 s aus – dreimal.
        val sigh = breath(phase(PhaseType.INHALE, 2_000), phase(PhaseType.INHALE_TOP_UP, 1_000), phase(PhaseType.HOLD_FULL, 4_000), phase(PhaseType.EXHALE, 6_000), rounds = 3)
        engine.start(SessionPlan(listOf(sigh), countdown = false))
        // 1 s vor dem Ende des ersten Einatmens (2 s) kündigt sich der Wechsel an, das Nachatmen (1 s) nie.
        advanceTimeBy(999)
        assertTrue(events.none { it is EngineEvent.PhaseEndingSoon })
        advanceTimeBy(40)
        assertEquals(listOf(EngineEvent.PhaseEndingSoon(PhaseType.INHALE)), events.filterIsInstance<EngineEvent.PhaseEndingSoon>())
        // Pause und Weiter in der letzten Sekunde des Haltens melden nicht noch einmal.
        advanceTimeBy(2_000 + 3_000 + 100 - 1_039)
        engine.pause()
        engine.resume()
        advanceTimeBy(3 * 13_000L)
        val ending = events.filterIsInstance<EngineEvent.PhaseEndingSoon>().map { it.type }
        assertEquals(List(3) { listOf(PhaseType.INHALE, PhaseType.HOLD_FULL, PhaseType.EXHALE) }.flatten(), ending)
        // Jeder Phasenbeginn kennt seinen Atemzug; das Nachatmen gehört zum Einatmen davor.
        val fresh = events.filterIsInstance<EngineEvent.PhaseStarted>().filter { it.fresh }.map { it.breath }
        assertEquals(listOf(1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3), fresh)
        assertEquals(listOf(1, 1, 1, 2), breathNumbers(listOf(phase(PhaseType.EXHALE, 500), phase(PhaseType.INHALE, 500), phase(PhaseType.EXHALE, 500), phase(PhaseType.INHALE, 500))).toList())
    }

    private fun dunkel_stimmeRuhtNachDreiAtemzuegen_halteImpulsUndVorankuendigung_alsTabelle() {
        val plan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000))))
        val cues = CueSettings(soundMode = SoundMode.CUES, haptics = true)
        val wave = cues.copy(hapticWave = true)
        val continuous = cues.copy(soundMode = SoundMode.CONTINUOUS)
        fun start(c: CueSettings, muted: Boolean = false, rests: Boolean = false) = phaseStartIntent(plan, c, muted, focusLost = false, voiceRests = rests)

        // Die Stimme sagt nur die ersten drei Atemzüge an, danach führt der Wechselton; geladen bleibt sie („Wo bin ich?“).
        assertFalse(voiceRestsAt(dark = true, breath = DARK_VOICE_BREATHS))
        assertTrue(voiceRestsAt(dark = true, breath = DARK_VOICE_BREATHS + 1))
        assertFalse(voiceRestsAt(dark = false, breath = 40))
        // Ist die Stimme der einzige Kanal (Ton aus oder stumm, keine Vibration), spricht sie weiter: sonst führte nichts.
        val voiceOnly = cues.copy(soundMode = SoundMode.OFF, haptics = false, speakPhases = true)
        assertFalse(voiceRestsAt(dark = true, breath = 40, othersLead = othersLeadWith(voiceOnly, muted = false)))
        assertFalse(voiceRestsAt(dark = true, breath = 40, othersLead = othersLeadWith(cues.copy(haptics = false), muted = true)))
        assertTrue(voiceRestsAt(dark = true, breath = 40, othersLead = othersLeadWith(cues.copy(haptics = false), muted = false)))
        assertTrue(voiceRestsAt(dark = true, breath = 40, othersLead = othersLeadWith(voiceOnly.copy(haptics = true), muted = true)))
        assertEquals(
            AudioIntent(FocusIntent.HOLD, phaseTones = true, haptics = HapticIntent.PULSES, gongs = true, voiceLoaded = true, watchUnplug = true),
            start(cues.copy(speakPhases = true), rests = true),
        )
        assertTrue(start(cues.copy(speakPhases = true)).phaseWords)

        val hold = DarkGuide(holdTone = true)
        val toned = DarkGuide(ending = EndingCue.PULSE_TONE)
        val every = DarkGuide(endingEveryPhase = true)
        data class Row(val name: String, val actual: DarkCue, val expected: DarkCue)
        val rows = listOf(
            Row("nicht dunkel: nichts dazu", darkCueAt(PhaseMoment.START, PhaseType.INHALE_TOP_UP, start(cues), dark = false), DarkCue()),
            Row("Nachatmen: Stufe (W7)", darkCueAt(PhaseMoment.START, PhaseType.INHALE_TOP_UP, start(cues), dark = true), DarkCue(DarkPulse.STEP)),
            Row("Nachatmen mit Welle: Stufe statt Welle", darkCueAt(PhaseMoment.START, PhaseType.INHALE_TOP_UP, start(wave), dark = true), DarkCue(DarkPulse.STEP)),
            Row("Nachatmen ohne Vibration", darkCueAt(PhaseMoment.START, PhaseType.INHALE_TOP_UP, start(cues.copy(haptics = false)), dark = true), DarkCue()),
            Row("Halten: der Impuls wie immer, nichts dazu", darkCueAt(PhaseMoment.START, PhaseType.HOLD_FULL, start(cues), dark = true), DarkCue()),
            Row("Halten mit Ton beim Dauerton", darkCueAt(PhaseMoment.START, PhaseType.HOLD_FULL, start(continuous), dark = true, hold), DarkCue(tone = true)),
            Row("Halten mit Ton: Wechselton klingt schon", darkCueAt(PhaseMoment.START, PhaseType.HOLD_FULL, start(cues), dark = true, hold), DarkCue()),
            Row("Halten mit Ton, aber stumm", darkCueAt(PhaseMoment.START, PhaseType.HOLD_FULL, start(continuous, muted = true), dark = true, hold), DarkCue()),
            Row("1 s vor Ende des Haltens: Impuls", darkCueAt(PhaseMoment.ENDING, PhaseType.HOLD_EMPTY, start(cues), dark = true), DarkCue(DarkPulse.NOTICE)),
            Row("… mit leisem Ton", darkCueAt(PhaseMoment.ENDING, PhaseType.HOLD_FULL, start(cues), dark = true, toned), DarkCue(DarkPulse.NOTICE, tone = true)),
            Row("… mit Ton, aber stumm", darkCueAt(PhaseMoment.ENDING, PhaseType.HOLD_FULL, start(cues, muted = true), dark = true, toned), DarkCue(DarkPulse.NOTICE)),
            Row("… ohne Vibration nur der Ton", darkCueAt(PhaseMoment.ENDING, PhaseType.HOLD_FULL, start(cues.copy(haptics = false)), dark = true, toned), DarkCue(tone = true)),
            Row("Vorankündigung aus", darkCueAt(PhaseMoment.ENDING, PhaseType.HOLD_FULL, start(cues), dark = true, DarkGuide(ending = EndingCue.OFF)), DarkCue()),
            Row("Ausatmen: ab Werk nur das Halten", darkCueAt(PhaseMoment.ENDING, PhaseType.EXHALE, start(cues), dark = true), DarkCue()),
            Row("Ausatmen bei jedem Wechsel", darkCueAt(PhaseMoment.ENDING, PhaseType.EXHALE, start(cues), dark = true, every), DarkCue(DarkPulse.NOTICE)),
            Row("… mit Welle: kein Impuls mitten in ihr", darkCueAt(PhaseMoment.ENDING, PhaseType.EXHALE, start(wave), dark = true, every), DarkCue()),
            Row("nicht dunkel: keine Vorankündigung", darkCueAt(PhaseMoment.ENDING, PhaseType.HOLD_FULL, start(cues), dark = false), DarkCue()),
        )
        rows.forEach { assertEquals(it.name, it.expected, it.actual) }
    }

    private fun audioIntent_alsTabelle() {
        val breathPlan = SessionPlan(listOf(breath(phase(PhaseType.INHALE, 4_000))))
        val breathActive = active(breathPlan)
        val silenceActive = active(SessionPlan(listOf(silence(60_000))))
        val sleepActive = active(SessionPlan(listOf(silence(60_000, sleepEnding = true))))
        val cues = CueSettings(soundMode = SoundMode.CUES, haptics = true)
        val continuous = cues.copy(soundMode = SoundMode.CONTINUOUS)

        data class Row(val name: String, val intent: AudioIntent, val expected: AudioIntent)
        val rows = listOf(
            Row("Atmen hörbar", audioIntent(breathActive, cues, muted = false, focusLost = false), AudioIntent(FocusIntent.HOLD, phaseTones = true, haptics = HapticIntent.PULSES, gongs = true, watchUnplug = true)),
            Row("Atmen Fokusverlust: Ton weg, Vibration bleibt", audioIntent(breathActive, cues, muted = false, focusLost = true), AudioIntent(FocusIntent.HOLD, haptics = HapticIntent.PULSES, watchUnplug = true)),
            Row("Atmen stumm, Dauerton läuft still", audioIntent(breathActive, continuous, muted = true, focusLost = false), AudioIntent(continuous = ToneIntent.SILENT, haptics = HapticIntent.PULSES, watchUnplug = true)),
            Row("Atmen Pause", audioIntent(breathActive.copy(paused = true), continuous, muted = false, focusLost = false), AudioIntent(continuous = ToneIntent.SILENT, gongs = true, watchUnplug = true)),
            Row("Atmen Ansage", audioIntent(breathActive, cues.copy(speakPhases = true), muted = false, focusLost = false), AudioIntent(FocusIntent.HOLD, phaseWords = true, wordFallbackTone = true, haptics = HapticIntent.PULSES, gongs = true, voiceLoaded = true, watchUnplug = true)),
            // „Ton“ nimmt nur Töne (Entscheidung 2026-12-02): Die Stimme spricht weiter, ohne Ersatz-Ton; Kopfhörer ab nimmt beides.
            Row("Atmen stumm mit Stimme: Worte bleiben", audioIntent(breathActive, cues.copy(speakPhases = true), muted = true, focusLost = false), AudioIntent(FocusIntent.HOLD, phaseWords = true, haptics = HapticIntent.PULSES, voiceLoaded = true, watchUnplug = true)),
            Row("Kopfhörer ab: auch die Stimme schweigt", audioIntent(breathActive, cues.copy(speakPhases = true), muted = true, focusLost = false, voiceMuted = true), AudioIntent(haptics = HapticIntent.PULSES, voiceLoaded = true, watchUnplug = true)),
            Row("Ansage ohne Stimme: Wechselton", audioIntent(breathActive, cues.copy(speakPhases = true), muted = false, focusLost = false, AudioCapabilities(voiceReady = false)), AudioIntent(FocusIntent.HOLD, phaseTones = true, haptics = HapticIntent.PULSES, gongs = true, voiceLoaded = true, watchUnplug = true)),
            Row("Stille: Fokus je Klang", audioIntent(silenceActive, cues, muted = false, focusLost = false), AudioIntent(FocusIntent.PER_SOUND, gongs = true, guidance = true, watchUnplug = true)),
            Row("Stille stumm", audioIntent(silenceActive, cues, muted = true, focusLost = false), AudioIntent(watchUnplug = true)),
            Row("End-Gong klingt aus", audioIntent(EngineState.Finishing(EndReason.NATURAL, GongKind.END, TAIL_MS), cues, muted = false, focusLost = false), AudioIntent(FocusIntent.UNTIL_TAIL, gongs = true)),
            Row("End-Gong stumm", audioIntent(EngineState.Finishing(EndReason.USER, GongKind.END, 0L), cues, muted = true, focusLost = false), AudioIntent()),
            Row("Abschluss Atmen ohne Ton", audioIntent(EngineState.Finishing(EndReason.NATURAL, GongKind.BREATH_FINISH, 0L), cues.copy(soundMode = SoundMode.OFF), muted = false, focusLost = false), AudioIntent(haptics = HapticIntent.PULSES)),
            Row("Einschlafen: kein End-Gong", audioIntent(EngineState.Finishing(EndReason.NATURAL, null), cues, muted = false, focusLost = false), AudioIntent()),
            Row("Countdown", audioIntent(EngineState.Preparing(3, breathPlan), continuous, muted = false, focusLost = false), AudioIntent(continuous = ToneIntent.SILENT, watchUnplug = true)),
        )
        rows.forEach { assertEquals(it.name, it.expected, it.intent) }
        assertTrue(breathActive.keepsScreenOn)
        assertFalse(sleepActive.keepsScreenOn)
    }

    private suspend fun TestScope.wimHof_offenesHaltenWartetUndZaehlt_abgezogenerKopfhoererPausiertNicht() {
        val engine = engine()
        val events = record(engine)
        // Scheitert eine Prüfung mitten im Lauf, liefe der Takt sonst ohne Ende weiter (offenes Halten, ∞).
        try {
            val wimHof = BuiltInExercises.all.first { it.id == "wim-hof" }
            val plan = SessionPlanFactory.breath(wimHof, IntervalOverrides(duration = 1), CueSettings(), silenceAfterByDefault = false, stillness = MeditationConfig())
            assertEquals(1, (plan.segments.single() as Segment.Breath).rounds)
            engine.start(plan)
            // 30 Atemzüge zu 3 s, 2 s ausatmen, dann das offene Halten: Es wartet ohne Zeitlimit und zählt hoch.
            advanceTimeBy(3_000 + WIM_HOF_BREATHS_MS + 2_000 + 45_000)
            val waiting = engine.state.value as EngineState.Active
            assertTrue(waiting.waiting)
            assertEquals(PhaseType.HOLD_EMPTY, waiting.phase?.type)
            // Der Zustand ist der Stand des letzten Takts (im offenen Halten alle 100 ms).
            val heldMs = WIM_HOF_BREATHS_MS + 2_000 + 45_000
            assertTrue(waiting.activeMs in heldMs - 100..heldMs)
            engine.continueOpenPhase()
            runCurrent()

            // Kopfhörer abgezogen: Tonverlust (stumm), der Lauf geht weiter bis zum Ende (S-48).
            engine.onUnplugged()
            val unplugged = engine.state.value as EngineState.Active
            assertEquals(SoundLoss.UNPLUGGED, unplugged.soundLoss)
            assertFalse(unplugged.paused)
            advanceTimeBy(19_000 - 1)
            assertTrue(engine.state.value is EngineState.Active)
            advanceTimeBy(2)
            runCurrent()
            assertTrue(engine.state.value is EngineState.Finished)
            // Jede Phase beginnt (Haptik auch stumm): 60 Atemzüge, 5 Phasen ums Halten.
            assertEquals(60 + 5, events.filterIsInstance<EngineEvent.PhaseStarted>().count { it.fresh })
            val activeMs = WIM_HOF_BREATHS_MS + 2_000 + 45_000 + 19_000
            assertEquals(listOf(activeMs to 1), log.entries.map { it.durationMs to it.roundsCompleted })
        } finally {
            engine.discard()
        }
    }

    private suspend fun TestScope.offeneStille_gongAnDerAktivenZeit_pauseZaehltNicht_endeUnterUndAbEinerMinute() {
        val engine = engine()
        val events = record(engine)
        // Scheitert eine Prüfung mitten im Lauf, liefe der Takt sonst ohne Ende weiter (offenes Halten, ∞).
        try {
            val plan = SessionPlanFactory.stillness(MeditationConfig(mode = MeditationMode.FREE, gongEveryMin = 1, speech = false))
            fun gongs() = events.filterIsInstance<EngineEvent.Gong>().map { it.kind }

            // Unter einer Minute beendet: kein Eintrag, kein Ende-Screen, der Halter ist frei.
            engine.start(plan)
            advanceTimeBy(3_000 + 30_000)
            engine.stop()
            runCurrent()
            assertEquals(EngineState.Idle, engine.state.value)
            assertTrue(log.entries.isEmpty())
            assertEquals(listOf("hold", "release"), foreground.calls)

            // Ab einer Minute: 40 s, 10 min Pause, 30 s – der Intervall-Gong kommt bei 60 s aktiver Zeit, nicht in der Pause.
            events.clear()
            engine.start(plan)
            advanceTimeBy(3_000 + 40_000)
            engine.pause()
            advanceTimeBy(10 * 60_000L)
            assertEquals(listOf(GongKind.START), gongs())
            engine.resume()
            advanceTimeBy(20_000 - 1)
            assertEquals(listOf(GongKind.START), gongs())
            advanceTimeBy(1_000)
            assertEquals(listOf(GongKind.START, GongKind.INTERVAL), gongs())
            assertEquals(1, silenceInfoOf(engine.state.value)!!.elapsedMs / 60_000)
            advanceTimeBy(9_001)
            engine.stop()
            runCurrent()
            val finished = engine.state.value as EngineState.Finished
            assertEquals(EndReason.USER, finished.reason)
            assertEquals(70_000L, finished.activeMs)
            val entry = log.entries.single()
            assertEquals(SessionKind.MEDITATION, entry.kind)
            assertEquals(70_000L, entry.durationMs)
            assertEquals(listOf(GongKind.START, GongKind.INTERVAL, GongKind.END), gongs())
            // Der End-Gong klingt aus, erst dann ist der Halter frei.
            advanceTimeBy(TAIL_MS + 1)
            assertEquals(listOf("hold", "release", "hold", "release"), foreground.calls)
        } finally {
            engine.discard()
        }
    }

    /** Die Ansage der Phasen läuft nie hinter dem Atem her: kurze Phasen und ein Fortsetzen bekommen kein Wort, offene immer. */
    private fun phaseWord() {
        assertEquals(PhaseWord.INHALE, PhaseWord.at(PhaseType.INHALE, 4_000, open = false, elapsedMs = 0))
        assertEquals(PhaseWord.INHALE_MORE, PhaseWord.at(PhaseType.INHALE_TOP_UP, 2_000, open = false, elapsedMs = 0))
        assertEquals(PhaseWord.HOLD, PhaseWord.at(PhaseType.HOLD_EMPTY, 0, open = true, elapsedMs = 0))
        assertNull("Feueratmung: zu kurz", PhaseWord.at(PhaseType.EXHALE, 500, open = false, elapsedMs = 0))
        assertNull("Fortsetzen nach der Pause", PhaseWord.at(PhaseType.EXHALE, 3_000, open = false, elapsedMs = 1_000))
    }

    /** Die Welle folgt dem Füllstand: Einatmen schwillt an, Ausatmen klingt ab, Halten ist still, Fortsetzen dort, wo der Kreis steht. */
    private fun breathWave() {
        val inhale = BreathWave.of(from = 0f, to = 1f, durationMs = 4_000)!!
        assertEquals(4_000L, inhale.timings.sum())
        assertTrue("Einatmen schwillt an", inhale.amplitudes.toList().zipWithNext().all { (a, b) -> b >= a })
        assertTrue(inhale.amplitudes.first() < inhale.amplitudes.last())

        val exhale = BreathWave.of(from = 1f, to = 0f, durationMs = 6_000)!!
        assertTrue("Ausatmen klingt ab", exhale.amplitudes.toList().zipWithNext().all { (a, b) -> b <= a })

        assertNull("Halten ist still", BreathWave.of(from = 1f, to = 1f, durationMs = 7_000))
        assertNull("zu kurz für eine Welle", BreathWave.of(from = 0f, to = 1f, durationMs = 60))

        // Fortsetzen nach der Hälfte: Die Welle beginnt in der Mitte, nicht wieder unten.
        val resumed = BreathWave.of(from = 0f, to = 1f, durationMs = 2_000, elapsedMs = 2_000)!!
        assertTrue(resumed.amplitudes.first() >= BreathWave.amplitudeAt(0.5f))
        assertEquals(BreathWave.amplitudeAt(1f).toDouble(), resumed.amplitudes.last().toDouble(), 3.0)
    }

    private enum class Takt { BILD, EREIGNIS, SEKUNDE }

    /** Resonanz aus dem Bestand, angepasst auf 30 min und 5,5 s je Richtung (ungerade Zahl je Wechsel). */
    private fun resonanz30(): Segment.Breath {
        val adjusted = BuiltInExercises.all.single { it.id == ExerciseIds.BREATH_BEFORE }
            .adjusted(SessionConfig(minutes = 30, inhaleSeconds = 5.5, exhaleSeconds = 5.5))
        return Segment.Breath(ExerciseIds.BREATH_BEFORE, adjusted.name, adjusted.family, adjusted.buildTimeline(), adjusted.rounds)
    }

    /** Box 4-4-4-4 mit 113 Runden (30 min 8 s); so lang nur im Editor, für den Kern gleich. */
    private fun box30() = breath(phase(PhaseType.INHALE, 4_000), phase(PhaseType.HOLD_FULL, 4_000), phase(PhaseType.EXHALE, 4_000), phase(PhaseType.HOLD_EMPTY, 4_000), rounds = 113)

    /** Soll-Beginn jeder Phase in aktiver Zeit: die Summe der Phasen davor. */
    private fun sollBeginne(seg: Segment.Breath): List<Long> = seg.timeline.runningFold(0L) { acc, p -> acc + (p.duration as PhaseDuration.Fixed).millis }

    /**
     * Uhr mit spätem Aufwachen: Ist die Testzeit seit dem letzten Lesen weitergelaufen, zeigt sie zusätzlich 0–[SPAET_MAX] ms
     * (fest gestreut) – wie ein Gerät, das nach `delay` oder dem Schlaf des Kerns zu spät weckt. Mehrfaches Lesen im selben
     * Augenblick zählt einmal.
     */
    private class SpaeteUhr(private val scheduler: TestCoroutineScheduler) : MonotonicClock {
        private var gesehen = Long.MIN_VALUE
        private var wecker = 0L
        private var verspaetung = 0L

        override fun nowMs(): Long {
            if (scheduler.currentTime != gesehen) {
                gesehen = scheduler.currentTime
                verspaetung += (wecker++ * 7L) % (SPAET_MAX + 1)
            }
            return stand()
        }

        /** Was die Uhr zeigt, ohne als Aufwachen zu zählen. */
        fun stand(): Long = scheduler.currentTime + verspaetung
    }

    /** Stand der [uhr] bei jedem frischen Phasenbeginn; Fortsetzungen nach Pause oder Zwischenstand zählen nicht. */
    private fun TestScope.wechsel(engine: SessionEngine, uhr: SpaeteUhr): MutableList<Long> {
        val at = mutableListOf<Long>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            engine.events.collect { if (it is EngineEvent.PhaseStarted && it.fresh) at += uhr.stand() }
        }
        return at
    }

    private fun takt(engine: SessionEngine, takt: Takt) {
        when (takt) {
            Takt.BILD -> Unit
            Takt.EREIGNIS -> engine.setTickNeed(false)
            Takt.SEKUNDE -> engine.setTickNeed(true)
        }
    }

    /** Wechsel [i] fand bei [aktiv] ms aktiver Zeit statt: nie vor dem Soll, höchstens ein spätes Aufwachen danach. */
    private fun pruefeWechsel(i: Int, soll: Long, aktiv: Long) = assertTrue("Wechsel $i: Soll $soll ms, Ist $aktiv ms", aktiv - soll in 0L..SPAET_MAX)

    /** [pausen]: (Testzeit seit dem Start ohne Pausen, Dauer der Pause in Testzeit); die aktive Zeit misst die späte Uhr selbst. */
    private suspend fun TestScope.takt30(seg: Segment.Breath, takt: Takt, pausen: List<Pair<Long, Long>> = emptyList()) {
        val uhr = SpaeteUhr(testScheduler)
        val engine = engine(clock = uhr)
        val ist = wechsel(engine, uhr)
        val soll = sollBeginne(seg)
        val total = soll.last()
        assertTrue("mindestens 30 min", total >= 30 * MIN)
        engine.start(SessionPlan(listOf(seg)))
        takt(engine, takt)
        advanceTimeBy(SessionTiming.COUNTDOWN_SECONDS * SessionTiming.COUNTDOWN_STEP_MS)
        runCurrent()
        var gelaufen = 0L
        // (Stand der Uhr beim Pausieren, Stand beim Weiter): Was dazwischen liegt, ist keine aktive Zeit.
        val gestanden = mutableListOf<Pair<Long, Long>>()
        pausen.forEach { (bei, dauer) ->
            advanceTimeBy(bei - gelaufen)
            engine.pause()
            assertTrue("Pause bei $bei ms", (engine.state.value as EngineState.Active).paused)
            val von = uhr.stand()
            advanceTimeBy(dauer)
            engine.resume()
            gestanden += von to uhr.stand()
            gelaufen = bei
        }
        advanceTimeBy(total - gelaufen + 1)
        runCurrent()

        assertEquals(seg.timeline.size, ist.size)
        val start = ist.first()
        ist.forEachIndexed { i, t ->
            val pause = gestanden.filter { (von, _) -> von < t }.sumOf { (von, bis) -> bis - von }
            pruefeWechsel(i, soll[i], t - start - pause)
        }
        val fertig = engine.state.value as EngineState.Finished
        assertTrue("aktive Zeit ${fertig.activeMs} ms", fertig.activeMs - total in 0L..SPAET_MAX)
        assertEquals(fertig.activeMs, log.entries.single().durationMs)
    }

    /**
     * Der Prozess stirbt nach [todNachMs] aktiver Zeit; ein neuer Kern nimmt den Zwischenstand und setzt fort. Ab dort fällt jeder
     * Wechsel auf die Summe der Phasen davor, gezählt von der aktiven Zeit des Zwischenstands (was danach lief, ist verloren).
     */
    private suspend fun TestScope.takt30NachProzesstod(seg: Segment.Breath, todNachMs: Long) {
        val port = object : CheckpointPort {
            var saved: Checkpoint? = null
            override suspend fun save(checkpoint: Checkpoint?) {
                saved = checkpoint
            }
            override suspend fun load(): Checkpoint? = saved
        }
        val soll = sollBeginne(seg)
        val total = soll.last()
        val tot = TestCoroutineScheduler()
        val erster = SessionEngine({ tot.currentTime }, StandardTestDispatcher(tot), log, foreground, { TAIL_MS }, { 0L }, port)
        erster.start(SessionPlan(listOf(seg), countdown = false))
        erster.setTickNeed(false)
        tot.advanceTimeBy(todNachMs)
        tot.runCurrent()
        val punkt = port.saved?.resume!!
        assertTrue("Zwischenstand höchstens 30 s alt", todNachMs - punkt.activeMs in 0L..30_000L)

        val uhr = SpaeteUhr(testScheduler)
        val engine = engine(checkpoint = port, clock = uhr)
        val ist = wechsel(engine, uhr)
        val angeboten = engine.recover()
        runCurrent()
        assertEquals(Recovery.OFFERED, angeboten.getCompleted())
        engine.setTickNeed(false)
        engine.resume()
        val weiter = uhr.stand()
        advanceTimeBy(total - punkt.activeMs + 1)
        runCurrent()

        val offen = soll.dropLast(1).withIndex().filter { (_, s) -> s > punkt.activeMs }
        assertEquals(offen.size, ist.size)
        offen.zip(ist).forEach { (s, t) -> pruefeWechsel(s.index, s.value, punkt.activeMs + t - weiter) }
        val fertig = engine.state.value as EngineState.Finished
        assertTrue("aktive Zeit ${fertig.activeMs} ms", fertig.activeMs - total in 0L..SPAET_MAX)
    }

    private fun TestScope.engine(
        checkpoint: CheckpointPort? = null,
        clock: MonotonicClock = MonotonicClock { testScheduler.currentTime },
        startReady: () -> Boolean = { true },
    ) = SessionEngine(clock, StandardTestDispatcher(testScheduler), log, foreground, { TAIL_MS }, { 0L }, checkpoint, startReady)

    private fun TestScope.record(engine: SessionEngine): MutableList<EngineEvent> {
        val events = mutableListOf<EngineEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { engine.events.collect { events += it } }
        return events
    }

    private fun phase(type: PhaseType, ms: Long?, round: Int = 0) = RuntimePhase(type, ms?.let { PhaseDuration.Fixed(it) } ?: PhaseDuration.UntilUrge, null, null, BreathSide.NONE, round, 1)

    /** [rounds] Runden aus denselben Phasen. */
    private fun breath(vararg phases: RuntimePhase, rounds: Int = 1): Segment.Breath {
        val timeline = (0 until rounds).flatMap { r -> phases.map { it.copy(roundIndex = r, roundCount = rounds) } }
        return Segment.Breath("box", "Box", BreathingFamily.DOWNREGULATE, timeline, rounds)
    }

    private fun silence(ms: Long?, speech: List<SpeechCue> = emptyList(), sleepEnding: Boolean = false) = Segment.Silence(ms, startGong = true, endGong = true, gongEveryMs = null, speech = speech, sleepEnding = sleepEnding)

    private fun active(plan: SessionPlan) = EngineState.Active(plan, 0, 0, null, 0L, 0L, paused = false, waiting = false, activeMs = 0L, progress = 0f, muted = false)

    private companion object {
        const val TAIL_MS = 3_000L
        const val MIN = 60_000L

        /** Höchste Verspätung je Aufwachen der [SpaeteUhr]. */
        const val SPAET_MAX = 8L

        /** Wim Hof: 30 Atemzüge zu je 1,5 s ein und aus. */
        const val WIM_HOF_BREATHS_MS = 30 * 3_000L
    }
}
