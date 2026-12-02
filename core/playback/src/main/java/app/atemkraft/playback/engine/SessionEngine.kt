package app.atemkraft.playback.engine

import app.atemkraft.cue.PhaseAudio
import app.atemkraft.domain.ANNOUNCE_MS
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.SessionProgress
import app.atemkraft.domain.SessionTiming
import app.atemkraft.domain.supervisedScope
import app.atemkraft.playback.SLEEP_QUIET_MS
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.max
import kotlin.math.min

/**
 * Der eine Ablauf-Kern für jede Sitzung (docs/spec/ablauf-kern.md, S-41): ein Lauf aus Segmenten statt
 * zweier Controller. Plattformneutral – Uhr, Dispatcher, Logbuch, Service-Halter und Ausklang kommen
 * herein; der Kern kennt keine Einstellungen und keine Texte. Seit 3.0 führt er jede Sitzung; er ersetzt
 * die beiden Abläufe von 2.11 (Atemübung und Meditation, entfallen mit Phase 5, P5-6).
 *
 * Zeit: Alles hängt an der **aktiven Zeit** des Laufs ([activeNow], ohne Pausen). Phasenenden und
 * Restzeiten sind daraus exakt berechnet (Regel 7, B8), nicht vom letzten Tick.
 *
 * **Thread-Vertrag:** Der Kern ist nicht synchronisiert. Alle öffentlichen Aufrufe müssen auf dem Thread
 * kommen, auf dem [dispatcher] seine Coroutines ausführt; der muss also einen einzigen Thread haben (in
 * der App `Dispatchers.Main.immediate`, im Test der `StandardTestDispatcher` des Tests). Der erste Aufruf
 * legt den Thread fest; jeder Aufruf und jeder Takt von einem anderen Thread wirft
 * [IllegalStateException] (ein Takt endet damit nach Regel 4).
 *
 * @param gongTailMs Wie lange ein hörbarer End-Gong nachklingt (Klangprofil des Geräts). Ob er hörbar
 *   ist (Plan, Stummschalter, Fokus), entscheidet der Kern (Regel 6 und 9, B12).
 * @param epochMs Wanduhr nur für den Startzeitpunkt im Logbuch.
 */
class SessionEngine(
    private val clock: MonotonicClock,
    dispatcher: CoroutineDispatcher,
    private val log: LogbookPort,
    private val foreground: ForegroundPort,
    private val gongTailMs: () -> Long,
    private val epochMs: () -> Long,
    private val checkpoint: CheckpointPort? = null,
) {
    /** Läufe, Ticks und Freigabe; ein Fehler darin endet wie ein Stopp (Regel 4). */
    private val scope = supervisedScope(dispatcher)

    /** Schreiben unabhängig vom Lauf (Regel 5, B4): Abbruch, Ersetzen und Fehler verlieren nichts. */
    private val writes = supervisedScope(dispatcher)

    /** Zwischenstände streng nacheinander, in der Reihenfolge der Aufrufe (B2). */
    private var checkpointQueue: Job? = null

    private val _state = MutableStateFlow<EngineState>(EngineState.Idle)
    val state: StateFlow<EngineState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<EngineEvent>(extraBufferCapacity = 16, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val events: SharedFlow<EngineEvent> = _events.asSharedFlow()

    private val _muted = MutableStateFlow(false)

    /** Stummschalter des Laufs (übersteuert den Ton, nicht die Einstellung); Eingabe für [audioIntent]. */
    val muted: StateFlow<Boolean> = _muted.asStateFlow()

    private val _focusLost = MutableStateFlow(false)

    /** Eine andere App hält den Audio-Fokus; Eingabe für [audioIntent]. */
    val focusLost: StateFlow<Boolean> = _focusLost.asStateFlow()

    /** Woher das Stummschalten kam: [SoundLoss.MUTED] (Person) oder [SoundLoss.UNPLUGGED]; null = nicht stumm. */
    private var muteReason: SoundLoss? = null

    private val _voiceMuted = MutableStateFlow(false)

    /**
     * Auch die Stimme schweigt: nur bei abgezogenen Kopfhörern ([SoundLoss.UNPLUGGED]). Der Stummschalter „Ton“ der Person
     * nimmt beim Atmen nur die Töne (Entscheidung 2026-12-02, sinne §3); Eingabe für [audioIntent].
     */
    val voiceMuted: StateFlow<Boolean> = _voiceMuted.asStateFlow()

    /** Thread des Vertrags (siehe Klassen-KDoc); vom ersten Aufruf festgelegt. */
    private var owner: Thread? = null

    private var run: Run? = null
    private var runner: Job? = null
    private var releaseJob: Job? = null
    private var holding = false

    /**
     * Der zuletzt gestartete Plan, wie er lief (mit „Danach in die Stille“ bzw. „In die Stille“); bleibt
     * nach dem Ende stehen, damit eine neu erzeugte Oberfläche Name und Übung des Endes kennt
     * ([EngineState.Finished] trägt keinen Plan). „Nochmal“ startet ihn.
     */
    var lastPlan: SessionPlan? = null
        private set

    /** Regel 1: ein Ablauf zur Zeit. Ein laufender Plan endet nach der Logbuch-Regel ohne Ende-Screen. */
    fun start(plan: SessionPlan) {
        confined()
        run?.let { old ->
            if (_state.value is EngineState.Active) closeEarly(old)
            clearCheckpoint(old.lastLog)
        }
        runner?.cancel()
        releaseJob?.cancel()
        emit(EngineEvent.StopSpeech)
        hold() // B12: hält vom Start bis nach dem Ausklang, über ein Ersetzen hinweg ohne Lücke
        _muted.value = false
        muteReason = null
        val r = Run(plan, epochMs())
        run = r
        lastPlan = plan
        _state.value = EngineState.Preparing(if (plan.countdown) SessionTiming.COUNTDOWN_SECONDS else 0, plan)
        runner = launchRunner(r)
    }

    /** „Nochmal“: der ganze zuletzt gestartete Plan von vorn, samt Stille danach. */
    fun again() {
        lastPlan?.let(::start)
    }

    /** Regel 7: nicht in [EngineState.Preparing] und nicht im offenen Halten; Restzeit exakt aus der Uhr. */
    fun pause() {
        confined()
        val r = run ?: return
        val s = _state.value as? EngineState.Active ?: return
        if (s.paused || s.waiting) return
        runner?.cancel()
        r.bank(clock.nowMs())
        r.paused = true
        emit(EngineEvent.StopSpeech)
        publish(r)
        saveCheckpoint(r)
    }

    fun resume() {
        confined()
        val r = run ?: return
        val s = _state.value as? EngineState.Active ?: return
        if (!s.paused) return
        r.paused = false
        r.runningSince = clock.nowMs()
        // Nach dem Weiter nie sofort eine Ansage (wie bisher in der Meditation).
        if (s.current is Segment.Silence) r.speechNotBefore = s.elapsedMs + RESUME_QUIET_MS
        publish(r)
        runner = launchRunner(r)
    }

    /** Beendet eine offene Phase ([PhaseDuration.OpenEnded], [PhaseDuration.UntilUrge]). */
    fun continueOpenPhase() {
        confined()
        run?.signal?.complete(Unit)
    }

    /**
     * Die Person beendet. Mit Eintrag (Logbuch-Regel, Regel 3) folgt der Ende-Screen mit dem End-Gong des
     * laufenden Segments ([EndReason.USER]), ohne Eintrag geht es zurück nach [EngineState.Idle]. Aus
     * [EngineState.Finishing] und [EngineState.Finished] verwirft es den Ende-Screen; das Schreiben läuft weiter.
     */
    fun stop() {
        confined()
        val r = run ?: return
        if (_state.value !is EngineState.Active) {
            toIdle()
            return
        }
        runner?.cancel()
        r.bank(clock.nowMs())
        val entry = closeEarly(r) ?: return toIdle()
        emit(EngineEvent.StopSpeech)
        val seg = r.plan.segments[r.segment]
        val gong = endGongOf(seg)
        gong?.let { emit(EngineEvent.Gong(it)) }
        r.lastLog = entry
        finish(r, EndReason.USER, gong, tailOf(seg, gong))
    }

    /** Ersetzt ohne Ende-Screen (z. B. eine andere Übung startet gleich): Logbuch-Regel, dann [EngineState.Idle]. */
    fun discard() {
        confined()
        val r = run ?: return
        if (_state.value is EngineState.Active) {
            runner?.cancel()
            r.bank(clock.nowMs())
            closeEarly(r)
        }
        toIdle()
    }

    /**
     * Schalter „Danach in die Stille“ in der Übung: ersetzt, was nach dem laufenden Atem-Segment kommt,
     * durch [tail] (null = nichts). Nur vor oder während eines Atem-Segments; „Nochmal“ nimmt den neuen Plan.
     */
    fun setSilenceTail(tail: Segment.Silence?) {
        confined()
        val r = run ?: return
        val s = _state.value
        if (s !is EngineState.Preparing && s !is EngineState.Active) return
        if (r.plan.segments.getOrNull(r.segment) !is Segment.Breath) return
        r.plan = r.plan.copy(segments = r.plan.segments.take(r.segment + 1) + listOfNotNull(tail))
        lastPlan = r.plan
        _state.value = when (s) {
            is EngineState.Preparing -> s.copy(plan = r.plan)
            else -> activeState(r)
        }
    }

    /**
     * „Tippen beginnt sofort“ im Countdown (RN-18): Der Lauf beginnt jetzt, ohne die restlichen
     * Sekunden. Nur in [EngineState.Preparing]; „Abbrechen“ bleibt [stop] ohne Eintrag.
     */
    fun skipCountdown() {
        confined()
        val r = run ?: return
        if (_state.value !is EngineState.Preparing || r.runningSince != null) return
        runner?.cancel()
        r.started = true
        r.runningSince = clock.nowMs()
        runner = launchRunner(r)
    }

    /**
     * „In die Stille“ (Geste nach unten bzw. Kachel, adr-nachtrag §6 Regel 12): Das laufende
     * Atem-Segment endet wie ein Stopp der Person (Logbuch-Regel 3: ab einer Minute aktiver Zeit mit
     * den vollständigen Runden), dann beginnt die angehängte Stille – ohne Plan-Stille [fallback]
     * (die eigene Begleitung der Stille nach dem Atmen aus der Plan-Fabrik, RN-45a). Gong nach
     * Regel 6: Wie beim Stopp klingt der Abschluss-Gong; klingt er hörbar, ist er der Beginn der
     * Stille. Auch aus der Pause und dem offenen Halten; nicht im Countdown und nicht in der Stille.
     * „Nochmal“ nimmt den Plan mit dieser Stille.
     */
    fun toSilence(fallback: Segment.Silence?) {
        confined()
        val r = run ?: return
        val s = _state.value as? EngineState.Active ?: return
        val seg = s.current as? Segment.Breath ?: return
        val tail = r.plan.segments.getOrNull(r.segment + 1) as? Segment.Silence ?: fallback ?: return
        runner?.cancel()
        r.bank(clock.nowMs())
        val ms = r.activeNow(clock.nowMs()) - r.segmentStartActive
        val before = r.lastLog
        closeEarly(r)
        // Nicht ins Logbuch, also auch nicht in die Bilanz (wie Stille unter einer Minute).
        if (r.lastLog === before) r.unloggedMs += ms
        emit(EngineEvent.StopSpeech)
        endGongOf(seg)?.let { gong ->
            emit(EngineEvent.Gong(gong))
            r.breathEndedAt = clock.nowMs()
            r.breathTailMs = tailOf(seg, gong)
        }
        r.plan = r.plan.copy(segments = r.plan.segments.take(r.segment + 1) + tail)
        lastPlan = r.plan
        r.segment++
        r.entered = false
        r.paused = false
        r.waiting = false
        r.signal = null
        r.runningSince = clock.nowMs()
        emit(EngineEvent.SegmentChanged(r.segment))
        // Gleich hinein, damit Zustand und Restzeit der Stille sofort stimmen (der Runner setzt fort).
        enter(r, tail)
        publish(r)
        saveCheckpoint(r)
        runner = launchRunner(r)
    }

    fun toggleMute() {
        confined()
        if (run == null) return
        setMuted(if (_muted.value) null else SoundLoss.MUTED)
    }

    /** Kopfhörer abgezogen (S-48): stumm wie bei Fokusverlust, sichtbar und mit dem Stummschalter umkehrbar. */
    fun onUnplugged() {
        confined()
        val s = _state.value
        if (s is EngineState.Preparing || s is EngineState.Active) setMuted(SoundLoss.UNPLUGGED)
    }

    /** Meldung des Audio-Adapters; sichtbar als [EngineState.Active.soundLoss], ohne den Lauf anzuhalten. */
    fun onFocusLost(lost: Boolean) {
        confined()
        _focusLost.value = lost
        if (lost) emit(EngineEvent.StopSpeech)
        run?.let { if (_state.value is EngineState.Active) publish(it) }
    }

    /**
     * Antwort am Ende (Regel 8). Während [EngineState.Finishing] wartet sie höchstens auf das Schreiben des
     * Eintrags; schlägt es fehl, ist die Frage beendet. Eine zweite Antwort ersetzt die erste.
     */
    fun answerFeeling(answer: FeelingAnswer) {
        confined()
        val r = run ?: return
        if (answer.isEmpty) return
        when (val s = _state.value) {
            is EngineState.Finishing -> r.pendingAnswer = answer
            is EngineState.Finished -> applyAnswer(s, answer)
            else -> Unit
        }
    }

    fun answerFeeling(feeling: Feeling) = answerFeeling(FeelingAnswer(feeling))

    /** B2: beim App-Start nachtragen, was ein Prozesstod hinterließ; true, wenn etwas nachgetragen wurde. */
    suspend fun recoverCheckpoint(): Boolean {
        val port = checkpoint ?: return false
        val saved = port.load() ?: return false
        when (saved) {
            is Checkpoint.Append -> log.append(saved.entry)
            is Checkpoint.AddSilence -> log.addSilence(saved.logId, saved.silenceMs)
        }
        port.save(null)
        return true
    }

    // ---- Lauf ----

    private fun launchRunner(r: Run): Job = scope.launch {
        try {
            runPlan(r)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Regel 4 (B1): wie ein Stopp der Person – gleiche Logbuch-Regel, dann Idle; der Fehler geht an UncaughtErrors.
            if (runner === coroutineContext[Job]) runner = null
            if (run === r) {
                r.bank(clock.nowMs())
                if (_state.value is EngineState.Active) closeEarly(r)
                toIdle()
            }
            throw e
        }
    }

    private suspend fun runPlan(r: Run) {
        if (!r.started) {
            r.started = true
            if (r.plan.countdown) {
                for (n in SessionTiming.COUNTDOWN_SECONDS downTo 1) {
                    _state.value = EngineState.Preparing(n, r.plan)
                    delay(SessionTiming.COUNTDOWN_STEP_MS)
                }
            }
            r.runningSince = clock.nowMs()
        }
        while (r.segment < r.plan.segments.size) {
            val seg = r.plan.segments[r.segment]
            if (!r.entered) enter(r, seg)
            when (seg) {
                is Segment.Breath -> runBreath(r, seg)
                is Segment.Silence -> runSilence(r, seg)
            }
            complete(r, seg)
            r.segment++
            r.entered = false
            if (r.segment < r.plan.segments.size) {
                emit(EngineEvent.SegmentChanged(r.segment))
                saveCheckpoint(r)
            }
        }
        r.bank(clock.nowMs())
        finish(r, EndReason.NATURAL, r.lastEndGong, r.lastTailMs)
    }

    private fun enter(r: Run, seg: Segment) {
        val now = r.activeNow(clock.nowMs())
        r.segmentStartActive = now
        r.entered = true
        when (seg) {
            is Segment.Breath -> {
                r.phaseIndex = 0
                r.phaseStartActive = now
                r.phaseFresh = true
                r.endingSent = false
                r.progress = SessionProgress(seg.timeline)
            }

            is Segment.Silence -> {
                r.nextGongAtMs = seg.gongEveryMs?.takeIf { it > 0L } ?: Long.MAX_VALUE
                r.speechIndex = 0
                r.speechNotBefore = 0L
                // Regel 6: klingt der Abschluss-Gong der Atemübung noch, ist er der Beginn der Stille.
                val tailLeft = r.breathEndedAt?.let { r.breathTailMs - (clock.nowMs() - it) } ?: 0L
                if (seg.startGong && tailLeft <= 0L) emit(EngineEvent.Gong(GongKind.START))
            }
        }
    }

    private suspend fun runBreath(r: Run, seg: Segment.Breath) {
        val timeline = seg.timeline
        val breaths = breathNumbers(timeline)
        while (r.phaseIndex < timeline.size) {
            val phase = timeline[r.phaseIndex]
            val breath = breaths[r.phaseIndex]
            when (val d = phase.duration) {
                is PhaseDuration.Fixed -> {
                    val done = (r.activeNow(clock.nowMs()) - r.phaseStartActive).coerceIn(0L, d.millis)
                    emit(EngineEvent.PhaseStarted(PhaseAudio(phase.type, d.millis - done, false, phase.circle, done), r.phaseFresh, breath))
                    r.phaseFresh = false
                    val end = r.phaseStartActive + d.millis
                    while (true) {
                        val left = end - r.activeNow(clock.nowMs())
                        if (left <= 0L) break
                        // Vorankündigung (R2): einmal je Phase, auch nach einem Weiter in ihrer letzten Sekunde.
                        if (left <= ANNOUNCE_MS && !r.endingSent && d.millis >= MIN_ANNOUNCED_PHASE_MS) {
                            r.endingSent = true
                            emit(EngineEvent.PhaseEndingSoon(phase.type))
                        }
                        publish(r)
                        maybeCheckpoint(r)
                        delay(min(left, SessionTiming.FRAME_MS))
                    }
                    // Fortlaufender Anker ohne Drift; nach einem Stall kein Nachholen im Zeitraffer.
                    r.phaseStartActive = max(end, r.activeNow(clock.nowMs()) - CATCHUP_SLACK_MS)
                }

                PhaseDuration.OpenEnded, PhaseDuration.UntilUrge -> {
                    emit(EngineEvent.PhaseStarted(PhaseAudio(phase.type, 0L, true, phase.circle), r.phaseFresh, breath))
                    r.phaseFresh = false
                    waitForPerson(r)
                    r.phaseStartActive = r.activeNow(clock.nowMs())
                }
            }
            r.phaseIndex++
            r.phaseFresh = true
            r.endingSent = false
        }
    }

    private suspend fun waitForPerson(r: Run) {
        val signal = CompletableDeferred<Unit>()
        r.signal = signal
        r.waiting = true
        try {
            while (true) {
                publish(r)
                maybeCheckpoint(r)
                if (withTimeoutOrNull(USER_PACED_TICK_MS) { signal.await() } != null) break
            }
        } finally {
            r.waiting = false
            r.signal = null
        }
    }

    private suspend fun runSilence(r: Run, seg: Segment.Silence) {
        while (true) {
            val elapsed = r.activeNow(clock.nowMs()) - r.segmentStartActive
            maybeIntervalGong(r, seg, elapsed)
            val cue = seg.speech.getOrNull(r.speechIndex)
            if (cue != null && elapsed >= max(cue.atMs, r.speechNotBefore)) {
                emit(EngineEvent.Speak(cue.text))
                r.speechIndex++
            }
            val left = seg.durationMs?.let { it - elapsed }
            if (left != null && left <= 0L) break
            publish(r)
            maybeCheckpoint(r)
            delay(min(left ?: SILENCE_TICK_MS, SILENCE_TICK_MS))
        }
    }

    /** Intervall-Gong an der aktiven Zeit der Stille; nicht am Ende und bei „Zum Einschlafen“ nicht in den letzten Minuten. */
    private fun maybeIntervalGong(r: Run, seg: Segment.Silence, elapsed: Long) {
        val every = seg.gongEveryMs ?: return
        while (elapsed >= r.nextGongAtMs) {
            val quietFrom = seg.durationMs?.let { if (seg.sleepEnding) it - SLEEP_QUIET_MS else it }
            if (quietFrom != null && r.nextGongAtMs >= quietFrom) {
                r.nextGongAtMs = Long.MAX_VALUE
                return
            }
            emit(EngineEvent.Gong(GongKind.INTERVAL))
            r.nextGongAtMs += every
        }
    }

    /** Natürliches Ende eines Segments: Gong und Eintrag (Regel 2 und 3). */
    private fun complete(r: Run, seg: Segment) {
        val ms = r.activeNow(clock.nowMs()) - r.segmentStartActive
        when (seg) {
            is Segment.Breath -> {
                if (seg.timeline.isEmpty()) {
                    r.lastEndGong = null // B9: leere Timeline schreibt nichts
                    r.lastTailMs = 0L
                    return
                }
                emit(EngineEvent.Gong(GongKind.BREATH_FINISH))
                r.breathEndedAt = clock.nowMs()
                r.lastEndGong = GongKind.BREATH_FINISH
                r.lastTailMs = tailOf(seg, GongKind.BREATH_FINISH)
                r.breathTailMs = r.lastTailMs
                r.lastLog = appendBreath(r, seg, ms, seg.rounds)
            }

            is Segment.Silence -> {
                emit(EngineEvent.StopSpeech)
                r.lastLog = closeSilence(r, ms, natural = true)
                r.lastEndGong = endGongOf(seg)
                r.lastTailMs = tailOf(seg, r.lastEndGong)
                r.lastEndGong?.let { emit(EngineEvent.Gong(it)) }
            }
        }
    }

    /**
     * Vorzeitiges Ende im laufenden Segment (Stopp, Ersetzen, Fehler): Eintrag ab [SessionTiming.MIN_LOG_MS]
     * aktiver Zeit mit den vollständigen Runden (Regel 3). Liefert den Eintrag des Laufs oder null.
     */
    private fun closeEarly(r: Run): Deferred<Long?>? {
        val seg = r.plan.segments.getOrNull(r.segment)
        if (seg == null || !r.entered) return r.lastLog
        val ms = r.activeNow(clock.nowMs()) - r.segmentStartActive
        r.lastLog = when (seg) {
            is Segment.Breath -> if (seg.timeline.isEmpty() || ms < SessionTiming.MIN_LOG_MS) {
                r.lastLog
            } else {
                appendBreath(r, seg, ms, seg.timeline.getOrNull(r.phaseIndex)?.roundIndex ?: seg.rounds)
            }

            is Segment.Silence -> closeSilence(r, ms, natural = false)
        }
        return r.lastLog
    }

    private fun appendBreath(r: Run, seg: Segment.Breath, ms: Long, rounds: Int): Deferred<Long?> = write {
        log.append(SessionLogEntry(exerciseId = seg.exerciseId, exerciseName = seg.name, family = seg.family, startedAtEpochMs = r.startedAtEpochMs, durationMs = ms, roundsCompleted = rounds))
    }

    /**
     * Stille zu Ende: nach einer Atemübung an deren Eintrag (Regel 2, unter einer Minute unverändert und
     * auch nicht in der Bilanz), sonst ein eigener Eintrag „Meditation“ – natürlich immer, vorzeitig ab einer
     * Minute. Fehlt der Eintrag der Atemübung (Schreiben fehlgeschlagen), bekommt die Stille ihren eigenen.
     */
    private fun closeSilence(r: Run, ms: Long, natural: Boolean): Deferred<Long?>? {
        val breath = r.lastLog
        val counts = ms >= SessionTiming.MIN_LOG_MS
        if (breath != null && !counts) {
            r.unloggedMs += ms
            return breath
        }
        r.silenceMs += ms
        return when {
            breath == null -> if (natural || counts) write { log.append(meditationEntry(r, ms)) } else null

            else -> write {
                val id = breath.await()
                when {
                    id == null -> log.append(meditationEntry(r, ms))
                    log.addSilence(id, ms) -> id
                    else -> log.append(meditationEntry(r, ms))
                }
            }
        }
    }

    private fun meditationEntry(r: Run, ms: Long) = SessionLogEntry(
        exerciseId = ExerciseIds.MEDITATION,
        exerciseName = MEDITATION_NAME,
        family = null,
        startedAtEpochMs = r.startedAtEpochMs,
        durationMs = ms,
        roundsCompleted = 0,
        kind = SessionKind.MEDITATION,
    )

    private fun endGongOf(seg: Segment): GongKind? = when (seg) {
        is Segment.Breath -> GongKind.BREATH_FINISH.takeIf { seg.timeline.isNotEmpty() }
        is Segment.Silence -> GongKind.END.takeIf { seg.endGong && !seg.sleepEnding }
    }

    /**
     * Ausklang des End-Gongs von [seg] in diesem Moment: 0, wenn keiner klingt – kein Gong, Abschluss-Gong
     * ohne Ton ([Segment.Breath.finishGong]), stumm oder Fokus fort. Regel 6 und 9: das entscheidet der
     * Kern, der Adapter liefert nur die Dauer eines hörbaren Gongs.
     */
    private fun tailOf(seg: Segment, gong: GongKind?): Long {
        val audible = when (gong) {
            null -> false
            GongKind.BREATH_FINISH -> (seg as? Segment.Breath)?.finishGong == true
            else -> true
        }
        return if (audible && !_muted.value && !_focusLost.value) gongTailMs().coerceAtLeast(0L) else 0L
    }

    /**
     * [EngineState.Finishing], bis der Eintrag geschrieben ist (oder sein Schreiben scheitert), dann
     * [EngineState.Finished]. Der Halter fällt erst nach dem Ausklang des End-Gongs (B12).
     */
    private fun finish(r: Run, reason: EndReason, endGong: GongKind?, tailMs: Long) {
        val entry = r.lastLog
        val atMs = clock.nowMs()
        _state.value = EngineState.Finishing(reason, endGong, tailMs)
        clearCheckpoint(entry)
        releaseJob = scope.launch {
            delay(tailMs)
            releaseHold()
        }
        // Das Segment, in dem der Lauf endete: beim natürlichen Ende das letzte.
        val endedIn = r.plan.segments.getOrNull(r.segment) ?: r.plan.segments.last()
        runner = scope.launch {
            val id = entry?.await()
            if (run !== r) return@launch
            val options = if (id != null) feelingScale(endedIn) else emptyList()
            val finished = EngineState.Finished(reason, atMs, id, r.bankedMs - r.unloggedMs, r.silenceMs, options, endGong, tailMs)
            _state.value = finished
            r.pendingAnswer?.let { applyAnswer(finished, it) }
        }
    }

    private fun applyAnswer(s: EngineState.Finished, answer: FeelingAnswer) {
        val id = s.logId ?: return
        val feeling = answer.feeling
        if (feeling != null && feeling !in s.feelingOptions) return
        _state.value = s.copy(answer = answer)
        write {
            log.setAnswer(id, answer)
            id
        }
    }

    /**
     * Antwortreihe nach dem Segment, in dem der Lauf endete: nach einer Stille (auch „Danach in die Stille“
     * und „Vorher atmen“) immer [Feeling.CALM_SCALE] wie in 2.11 nach der Meditation, nach einer
     * Atemübung die Reihe der Übung.
     */
    private fun feelingScale(endedIn: Segment): List<Feeling> = when (endedIn) {
        is Segment.Breath -> Feeling.scaleFor(endedIn.family, endedIn.activating)
        is Segment.Silence -> Feeling.CALM_SCALE
    }

    private fun toIdle() {
        val entry = run?.lastLog
        runner?.cancel()
        runner = null
        run = null
        _state.value = EngineState.Idle
        emit(EngineEvent.StopSpeech)
        clearCheckpoint(entry)
        // Klingt der End-Gong noch nach, gibt die geplante Freigabe den Halter danach frei (B12).
        if (releaseJob?.isActive != true) releaseHold()
    }

    private fun setMuted(reason: SoundLoss?) {
        muteReason = reason
        _muted.value = reason != null
        _voiceMuted.value = reason == SoundLoss.UNPLUGGED
        // „Ton“ aus lässt die Stimme beim Atmen sprechen; Kopfhörer ab und „Ton“ aus in der Stille (Gong und Sätze) nicht.
        val silence = run?.let { it.plan.segments.getOrNull(it.segment) } is Segment.Silence
        if (reason != null && (reason != SoundLoss.MUTED || silence)) emit(EngineEvent.StopSpeech)
        val r = run ?: return
        if (_state.value is EngineState.Active) publish(r)
    }

    private fun hold() {
        if (holding) return
        holding = true
        foreground.hold()
    }

    private fun releaseHold() {
        if (!holding) return
        holding = false
        foreground.release()
    }

    private fun publish(r: Run) {
        confined()
        _state.value = activeState(r)
    }

    /** Thread-Vertrag (Klassen-KDoc). Abweichung CODE-01: expect/actual-Kandidat (IOS_PLAN §4). */
    private fun confined() {
        val current = Thread.currentThread()
        val expected = owner ?: current.also { owner = it }
        check(expected === current) { "SessionEngine: Aufruf außerhalb des Dispatcher-Threads" }
    }

    private fun soundLoss(): SoundLoss? = if (_focusLost.value) SoundLoss.FOCUS else muteReason

    private fun activeState(r: Run): EngineState.Active {
        val now = r.activeNow(clock.nowMs())
        return when (val seg = r.plan.segments[r.segment]) {
            is Segment.Breath -> {
                val phase = seg.timeline.getOrNull(r.phaseIndex)
                val fixed = phase?.duration as? PhaseDuration.Fixed
                val inPhase = (now - r.phaseStartActive).coerceAtLeast(0L)
                EngineState.Active(
                    plan = r.plan,
                    segment = r.segment,
                    phaseIndex = r.phaseIndex,
                    phase = phase,
                    remainingMs = fixed?.let { (it.millis - inPhase).coerceIn(0L, it.millis) } ?: 0L,
                    elapsedMs = if (phase != null && fixed == null) inPhase else 0L,
                    paused = r.paused,
                    waiting = r.waiting,
                    activeMs = now,
                    progress = if (phase == null) 1f else r.progress.at(r.phaseIndex, if (fixed != null) inPhase else 0L),
                    muted = _muted.value,
                    soundLoss = soundLoss(),
                )
            }

            is Segment.Silence -> {
                val elapsed = now - r.segmentStartActive
                val total = seg.durationMs
                EngineState.Active(
                    plan = r.plan,
                    segment = r.segment,
                    phaseIndex = 0,
                    phase = null,
                    remainingMs = total?.let { (it - elapsed).coerceAtLeast(0L) } ?: 0L,
                    elapsedMs = elapsed,
                    paused = r.paused,
                    waiting = false,
                    activeMs = now,
                    progress = total?.takeIf { it > 0L }?.let { (elapsed.toFloat() / it).coerceIn(0f, 1f) } ?: 0f,
                    muted = _muted.value,
                    soundLoss = soundLoss(),
                    spoken = r.speechIndex,
                )
            }
        }
    }

    private fun emit(event: EngineEvent) {
        _events.tryEmit(event)
    }

    /** Schreibt im eigenen Scope; null, wenn es scheitert (der Fehler geht an UncaughtErrors). */
    private fun write(block: suspend () -> Long?): Deferred<Long?> {
        val result = CompletableDeferred<Long?>()
        writes.launch {
            try {
                result.complete(block())
            } catch (e: Throwable) {
                result.complete(null)
                throw e
            }
        }
        return result
    }

    // ---- Zwischenstand (B2) ----

    /** Hängt [op] hinten an die Reihe der Zwischenstände (nach allem, was vorher bestellt wurde). */
    private fun checkpointOp(op: suspend (CheckpointPort) -> Unit) {
        val port = checkpoint ?: return
        val before = checkpointQueue
        checkpointQueue = writes.launch {
            before?.join()
            op(port)
        }
    }

    private fun maybeCheckpoint(r: Run) {
        if (checkpoint == null) return
        val now = r.activeNow(clock.nowMs())
        if (now < r.nextCheckpointAt) return
        r.nextCheckpointAt = now + CHECKPOINT_EVERY_MS
        saveCheckpoint(r)
    }

    /** Was [closeEarly] jetzt schriebe, ohne es zu schreiben. */
    private fun saveCheckpoint(r: Run) {
        if (checkpoint == null) return
        val seg = r.plan.segments.getOrNull(r.segment) ?: return
        val ms = r.activeNow(clock.nowMs()) - r.segmentStartActive
        val breath = r.lastLog
        val rounds = (seg as? Segment.Breath)?.let { it.timeline.getOrNull(r.phaseIndex)?.roundIndex ?: it.rounds } ?: 0
        val meditation = meditationEntry(r, ms)
        checkpointOp { port ->
            val draft: Checkpoint? = when (seg) {
                is Segment.Breath -> if (seg.timeline.isNotEmpty() && ms >= SessionTiming.MIN_LOG_MS) {
                    Checkpoint.Append(
                        SessionLogEntry(exerciseId = seg.exerciseId, exerciseName = seg.name, family = seg.family, startedAtEpochMs = r.startedAtEpochMs, durationMs = ms, roundsCompleted = rounds),
                    )
                } else {
                    null
                }

                is Segment.Silence -> when {
                    ms < SessionTiming.MIN_LOG_MS -> null
                    breath == null -> Checkpoint.Append(meditation)
                    else -> breath.await()?.let { Checkpoint.AddSilence(it, ms) } ?: Checkpoint.Append(meditation)
                }
            }
            port.save(draft)
        }
    }

    /**
     * Löscht den Zwischenstand erst, wenn [entry] geschrieben ist (oder scheiterte): Ein Prozesstod
     * dazwischen verliert so nichts. Offen bleibt das kurze Fenster zwischen Schreiben und Löschen; dort
     * entstünde der Eintrag beim Nachtragen doppelt (E-9).
     */
    private fun clearCheckpoint(entry: Deferred<Long?>?) = checkpointOp { port ->
        entry?.await()
        port.save(null)
    }

    /** Der veränderliche Stand eines Laufs; lebt nur im Kern. */
    private class Run(var plan: SessionPlan, val startedAtEpochMs: Long) {
        var started = false
        var segment = 0
        var entered = false
        var segmentStartActive = 0L

        /** Aktive Zeit: gebucht bis zur letzten Pause plus die laufende Strecke seit [runningSince]. */
        var bankedMs = 0L
        var runningSince: Long? = null
        var paused = false

        // Atmen
        var phaseIndex = 0
        var phaseStartActive = 0L
        var phaseFresh = true

        /** [EngineEvent.PhaseEndingSoon] der laufenden Phase ist schon gemeldet. */
        var endingSent = false
        var waiting = false
        var signal: CompletableDeferred<Unit>? = null
        var progress = SessionProgress(emptyList())
        var breathEndedAt: Long? = null
        var breathTailMs = 0L

        // Stille
        var nextGongAtMs = Long.MAX_VALUE
        var speechIndex = 0
        var speechNotBefore = 0L
        var silenceMs = 0L

        /** Stille unter einer Minute nach dem Atmen: nicht im Logbuch, also nicht in der Bilanz. */
        var unloggedMs = 0L

        // Ende
        var lastLog: Deferred<Long?>? = null
        var lastEndGong: GongKind? = null
        var lastTailMs = 0L
        var pendingAnswer: FeelingAnswer? = null
        var nextCheckpointAt = SessionTiming.MIN_LOG_MS

        fun activeNow(nowMs: Long): Long = bankedMs + (runningSince?.let { nowMs - it } ?: 0L)

        fun bank(nowMs: Long) {
            bankedMs = activeNow(nowMs)
            runningSince = null
        }
    }

    private companion object {
        /** Name der Meditation im Logbuch (gespeicherter Wert, wie ihn 2.11 schrieb). */
        const val MEDITATION_NAME = "Meditation"

        /** Max. Aufhol-Spielraum des Phasen-Ankers nach einem Stall. */
        const val CATCHUP_SLACK_MS = 250L

        /** Takt der hochzählenden Zeit in offenen Phasen. */
        const val USER_PACED_TICK_MS = 100L

        /** Takt der Stille: Sekundenanzeige, Gongs und Ansagen; spart gegenüber 33 ms Akku (ZT-19). */
        const val SILENCE_TICK_MS = 200L

        /** Nach dem Weiter aus der Pause so lange keine Ansage. */
        const val RESUME_QUIET_MS = 15_000L

        /** Abstand der Zwischenstände in aktiver Zeit (nur mit [CheckpointPort]). */
        const val CHECKPOINT_EVERY_MS = 30_000L
    }
}
