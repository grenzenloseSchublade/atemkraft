package app.atemkraft.playback.engine

import app.atemkraft.cue.PhaseAudio
import app.atemkraft.domain.ANNOUNCE_MS
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FeelingAnswer
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.RuntimePhase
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
import kotlinx.coroutines.channels.Channel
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
 * @param startReady Ist die Führung bereit (die Stimme fertig geladen, UX-Prüfung 2026-12-02 Befund 8)? Der Countdown wartet
 *   darauf höchstens [START_WAIT_MAX_MS] – lieber 2 s länger „1“ als eine Stimme, die mitten im Atmen einsetzt.
 *
 * **Takt** ([setTickNeed], UX-Prüfung 2026-12-02 „Akku“): Seit die Atemfigur ihren Füllstand selbst aus dem Anker rechnet (G1),
 * braucht kein Bild mehr den Kern. Er schläft bis zum nächsten Ereignis – Phasenende, Vorankündigung, Zwischenstand, volle
 * Minute (Mini-Leiste, Logbuch-Minuten), Gong und Satz der Stille – und meldet jede Sekunde nur, solange die Oberfläche
 * Sekunden oder Fortschritt zeigt. Bis zum ersten [setTickNeed] meldet er wie bis 3.0 je Bild ([SessionTiming.FRAME_MS], in der
 * Stille alle [SILENCE_TICK_MS]): für Aufrufer ohne Oberfläche, die den Zustand fortlaufend lesen (Kern-Tests).
 */
class SessionEngine(
    private val clock: MonotonicClock,
    dispatcher: CoroutineDispatcher,
    private val log: LogbookPort,
    private val foreground: ForegroundPort,
    private val gongTailMs: () -> Long,
    private val epochMs: () -> Long,
    private val checkpoint: CheckpointPort? = null,
    private val startReady: () -> Boolean = { true },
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

    /** Der Wechsel, der sich noch zurücknehmen lässt ([undo]); [undoJob] macht ihn nach der Frist endgültig. */
    private var undo: Undo? = null
    private var undoJob: Job? = null

    /** Wie oft der Kern ohne Ereignis meldet ([setTickNeed]); bis zum ersten Aufruf je Bild wie bis 3.0. */
    private var tick = Tick.FRAME

    /** Weckt einen schlafenden Takt, wenn sich [tick] ändert (die Sekunden sollen gleich stimmen, nicht erst nach der Phase). */
    private val nudge = Channel<Unit>(Channel.CONFLATED)

    /** In diesem Prozess lief schon ein Lauf: Ein Zwischenstand wird dann nicht mehr angeboten, nur nachgetragen ([recover]). */
    private var used = false
    private var recoverAsked = false

    /**
     * Der zuletzt gestartete Plan, wie er lief (mit „Danach in die Stille“ bzw. „In die Stille“); bleibt
     * nach dem Ende stehen, damit eine neu erzeugte Oberfläche Name und Übung des Endes kennt
     * ([EngineState.Finished] trägt keinen Plan). „Nochmal“ startet ihn.
     */
    var lastPlan: SessionPlan? = null
        private set

    /** Regel 1: ein Ablauf zur Zeit. Ein laufender Plan endet nach der Logbuch-Regel ohne Ende-Screen. */
    fun start(plan: SessionPlan) = replaceWith(plan, undoWindowMs = 0L)

    /**
     * „Nochmal“ am Ende bzw. „Von vorne“ in der Pause: der ganze zuletzt gestartete Plan von vorn, samt Stille danach. Mit
     * [undoWindowMs] (nur „Von vorne“ aus einem laufenden Lauf, Entscheidung 2026-12-02) lässt es sich so lange zurücknehmen
     * ([undo]); der alte Lauf kommt erst nach der Frist ins Logbuch, ein Rückweg schreibt so nie doppelt.
     */
    fun again(undoWindowMs: Long = 0L) {
        lastPlan?.let { replaceWith(it, undoWindowMs) }
    }

    private fun replaceWith(plan: SessionPlan, undoWindowMs: Long) {
        confined()
        used = true
        commitUndo()
        val old = run
        val active = _state.value is EngineState.Active
        var restart: Undo.Restart? = null
        if (old != null) {
            if (active && undoWindowMs > 0L) {
                // Der alte Lauf bleibt, wie er ist (zurückholbar); was er ins Logbuch brächte, schreibt erst das Ende der Frist.
                old.bank(clock.nowMs())
                restart = Undo.Restart(old, draftsOf(old), muteReason, UndoOffer(UndoKind.RESTART, windowOf(undoWindowMs)))
            } else {
                if (active) closeEarly(old)
                clearCheckpoint(old.lastLog)
            }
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
        restart?.let(::offerUndo)
        _state.value = EngineState.Preparing(if (plan.countdown) SessionTiming.COUNTDOWN_SECONDS else 0, plan, undoOffer())
        runner = launchRunner(r)
        // Der Zwischenstand trägt jetzt, was der alte Lauf noch schreiben müsste (Prozesstod in der Frist verliert nichts).
        if (restart != null) saveCheckpoint(r)
    }

    /**
     * Braucht die Oberfläche jede Sekunde einen neuen Zustand ([seconds]: Sekunden der Phase, Fortschritt, Uhr der Stille – sichtbar
     * und im Vordergrund)? Sonst meldet der Kern nur Ereignisse und volle Minuten (UX-Prüfung 2026-12-02 „Akku“: 20 min Atmen in der
     * Tasche hielten die CPU sonst 30-mal je Sekunde wach). Phasenwechsel bleiben exakt: Sie hängen an der Uhr, nicht am Takt.
     */
    fun setTickNeed(seconds: Boolean) {
        confined()
        val next = if (seconds) Tick.SECOND else Tick.EVENT
        if (next == tick) return
        tick = next
        nudge.trySend(Unit)
    }

    /** Regel 7: nicht in [EngineState.Preparing] und nicht im offenen Halten; Restzeit exakt aus der Uhr. */
    fun pause() = pauseWith(forCall = false)

    /** Pausieren; [forCall]: wegen eines Telefonats ([pauseForCall]) – der Grund steht in der Pause, eine andere Pause löscht ihn. */
    private fun pauseWith(forCall: Boolean) {
        confined()
        val r = run ?: return
        val s = _state.value as? EngineState.Active ?: return
        if (s.paused || s.waiting) return
        runner?.cancel()
        r.bank(clock.nowMs())
        r.paused = true
        r.pausedForCall = forCall
        emit(EngineEvent.StopSpeech)
        publish(r)
        saveCheckpoint(r)
    }

    fun resume() {
        confined()
        val r = run ?: return
        val s = _state.value as? EngineState.Active ?: return
        if (!s.paused) return
        // Nach einem Prozesstod (E-9) beginnt erst hier der Dienst: Die Person hat „Weiter“ getippt, die App ist offen.
        hold()
        r.interrupted = false
        r.pausedForCall = false
        r.paused = false
        r.runningSince = clock.nowMs()
        // Nach dem Weiter nie sofort eine Ansage (wie bisher in der Meditation).
        if (s.current is Segment.Silence) r.speechNotBefore = s.elapsedMs + RESUME_QUIET_MS
        publish(r)
        saveCheckpoint(r)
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
        commitUndo()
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
        commitUndo()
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
        saveCheckpoint(r)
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
     * „In die Stille“ (Kachel und TalkBack-Aktion, adr-nachtrag §6 Regel 12; der Wisch nach unten verkleinert seit der
     * UX-Prüfung 2026-12-02): Das laufende Atem-Segment endet wie ein Stopp der Person (Logbuch-Regel 3: ab einer Minute aktiver
     * Zeit mit den vollständigen Runden), dann beginnt die angehängte Stille – ohne Plan-Stille [fallback] (die eigene Begleitung
     * der Stille nach dem Atmen aus der Plan-Fabrik, RN-45a). Gong nach Regel 6: Wie beim Stopp klingt der Abschluss-Gong; klingt
     * er hörbar, ist er der Beginn der Stille. Auch aus der Pause und dem offenen Halten; nicht im Countdown und nicht in der
     * Stille. „Nochmal“ nimmt den Plan mit dieser Stille.
     *
     * Mit [undoWindowMs] lässt sich der Wechsel so lange zurücknehmen ([undo]: zurück zum Atmen an derselben Stelle); der
     * Eintrag des Atmens wird dann erst nach der Frist geschrieben.
     */
    fun toSilence(fallback: Segment.Silence?, undoWindowMs: Long = 0L) {
        confined()
        val r = run ?: return
        val s = _state.value as? EngineState.Active ?: return
        val seg = s.current as? Segment.Breath ?: return
        val tail = r.plan.segments.getOrNull(r.segment + 1) as? Segment.Silence ?: fallback ?: return
        commitUndo()
        runner?.cancel()
        r.bank(clock.nowMs())
        val mark = BreathMark(r.plan, r.segment, r.paused, r.bankedMs, r.segmentStartActive, r.unloggedMs, r.breathEndedAt, r.breathTailMs, r.endingSent)
        val ms = r.activeNow(clock.nowMs()) - r.segmentStartActive
        val entry = breathEntryOf(r, seg, ms)
        when {
            // Nicht ins Logbuch, also auch nicht in die Bilanz (wie Stille unter einer Minute).
            entry == null -> r.unloggedMs += ms

            undoWindowMs > 0L -> r.pendingBreath = entry

            else -> r.lastLog = write { log.append(entry) }
        }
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
        // Aus der Pause eines nach dem Prozesstod wieder angebotenen Laufs (E-9) läuft jetzt etwas: Der Dienst beginnt hier wie
        // bei „Weiter“, sonst liefe die Stille ohne Benachrichtigung und fiele mit gesperrtem Bildschirm wieder.
        hold()
        r.interrupted = false
        r.pausedForCall = false
        r.paused = false
        r.waiting = false
        r.signal = null
        r.runningSince = clock.nowMs()
        if (undoWindowMs > 0L) offerUndo(Undo.ToSilence(mark, UndoOffer(UndoKind.TO_SILENCE, windowOf(undoWindowMs))))
        emit(EngineEvent.SegmentChanged(r.segment))
        // Gleich hinein, damit Zustand und Restzeit der Stille sofort stimmen (der Runner setzt fort).
        enter(r, tail)
        publish(r)
        saveCheckpoint(r)
        runner = launchRunner(r)
    }

    /**
     * Rückweg (Entscheidung 2026-12-02): nimmt den letzten Wechsel zurück, solange seine Frist läuft. Nach „In die Stille“ geht
     * das Atmen an derselben Stelle weiter (Phase, Restzeit, Pause wie vorher; die Zeit in der Stille zählt nicht), nach „Von
     * vorne“ der alte Lauf an seiner Stelle. Ohne Gong; kein Eintrag entsteht, der Lauf schreibt wie sonst an seinem Ende.
     */
    fun undo() {
        confined()
        val u = undo ?: return
        undo = null
        undoJob?.cancel()
        undoJob = null
        runner?.cancel()
        emit(EngineEvent.StopSpeech)
        val r = when (u) {
            is Undo.ToSilence -> {
                val r = run ?: return
                val m = u.mark
                r.pendingBreath = null
                r.plan = m.plan
                r.segment = m.segment
                r.entered = true
                r.bankedMs = m.bankedMs
                r.segmentStartActive = m.segmentStartActive
                r.unloggedMs = m.unloggedMs
                r.breathEndedAt = m.breathEndedAt
                r.breathTailMs = m.breathTailMs
                r.endingSent = m.endingSent
                r.phaseFresh = false // kein Wechselton: dieselbe Phase geht weiter
                r.waiting = false
                r.signal = null
                r.paused = m.paused
                r.pausedForCall = false
                r
            }

            is Undo.Restart -> {
                run = u.old
                muteReason = u.muteReason
                _muted.value = u.muteReason != null
                _voiceMuted.value = u.muteReason == SoundLoss.UNPLUGGED
                u.old
            }
        }
        lastPlan = r.plan
        r.runningSince = if (r.paused) null else clock.nowMs()
        publish(r)
        saveCheckpoint(r)
        if (!r.paused) runner = launchRunner(r)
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

    /**
     * Ein Telefonat hat begonnen (E3, `CallWatcher`): Der Lauf pausiert wie mit dem Pause-Knopf – ein Anruf ist kein
     * Atem-Ereignis, und Telefonminuten gehören nicht ins Logbuch. Andere Apps nehmen weiter nur den Ton ([onFocusLost]). Weiter geht
     * es erst mit „Weiter“. true = pausiert oder schon pausiert; false = gerade nicht möglich (kein Lauf, Countdown, offenes Halten),
     * dann fragt der Wächter beim nächsten Zustand erneut.
     */
    fun pauseForCall(): Boolean {
        confined()
        val s = _state.value as? EngineState.Active ?: return false
        if (s.paused) return true
        if (s.waiting) return false
        // Der Grund steht in der Pause ([EngineState.Active.pausedForCall]), sonst stünde nach dem Gespräch nur „Pausiert“.
        pauseWith(forCall = true)
        return true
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

    /**
     * Beim Öffnen (B2, Entscheidung E-9), einmal je Prozess: Hinterließ ein Prozesstod einen Zwischenstand, wird der Lauf
     * pausiert an derselben Stelle wieder angeboten ([Recovery.OFFERED], [EngineState.Active.interrupted]) – der Dienst beginnt
     * erst mit „Weiter“ ([resume]). Älter als [maxAgeMs], in einem anderen Format, unpassend zum Plan oder läuft inzwischen schon
     * etwas: nach der Logbuch-Regel nachtragen und verwerfen ([Recovery.LOGGED]). Läuft in der Reihe der Zwischenstände, also nie
     * zwischen zwei Schreibvorgängen eines neuen Laufs.
     */
    fun recover(maxAgeMs: Long = RESUME_MAX_AGE_MS): Deferred<Recovery> {
        val port = checkpoint ?: return CompletableDeferred(Recovery.NONE)
        val result = CompletableDeferred<Recovery>()
        writes.launch {
            confined()
            if (recoverAsked) {
                result.complete(Recovery.NONE)
                return@launch
            }
            recoverAsked = true
            checkpointOp {
                try {
                    result.complete(recoverFrom(port, maxAgeMs))
                } finally {
                    result.complete(Recovery.NONE)
                }
            }
        }
        return result
    }

    private suspend fun recoverFrom(port: CheckpointPort, maxAgeMs: Long): Recovery {
        val saved = port.load() ?: return Recovery.NONE
        val point = saved.resume
        val fresh = epochMs() - saved.savedAtEpochMs <= maxAgeMs
        if (point != null && point.valid && fresh && !used && run == null) {
            restore(point, paused = true, savedAt = saved.savedAtEpochMs)
            return Recovery.OFFERED
        }
        applyDrafts(saved.drafts)
        port.save(null)
        return Recovery.LOGGED
    }

    /**
     * Setzt einen Lauf an [point] (E-9, nach einem Prozesstod): pausiert ([paused], dann ohne Dienst bis [resume]) oder sofort
     * laufend. Was der Punkt noch zu schreiben hat ([ResumePoint.breathEntry], [ResumePoint.carried]), schreibt er jetzt.
     * Ersetzt einen laufenden Lauf nach Regel 1.
     */
    fun resumeAt(point: ResumePoint, paused: Boolean) {
        restore(point, paused, savedAt = null)
    }

    private fun restore(point: ResumePoint, paused: Boolean, savedAt: Long?) {
        confined()
        require(point.valid) { "Zwischenstand passt nicht zu seinem Plan" }
        used = true
        commitUndo()
        run?.let { old ->
            if (_state.value is EngineState.Active) closeEarly(old)
        }
        runner?.cancel()
        releaseJob?.cancel()
        emit(EngineEvent.StopSpeech)
        _muted.value = false
        _voiceMuted.value = false
        muteReason = null
        val r = Run(point.plan, point.startedAtEpochMs)
        r.started = true
        r.entered = true
        r.segment = point.segment
        r.bankedMs = point.activeMs
        r.segmentStartActive = point.activeMs - point.segmentElapsedMs
        r.unloggedMs = point.unloggedMs
        r.silenceMs = point.silenceMs
        r.lastCheckpointAt = point.activeMs
        when (val seg = point.plan.segments[point.segment]) {
            is Segment.Breath -> {
                r.phaseIndex = point.phaseIndex
                r.phaseStartActive = point.activeMs - point.phaseElapsedMs
                r.phaseFresh = false
                r.progress = SessionProgress(seg.timeline)
            }

            is Segment.Silence -> {
                r.speechIndex = point.speechIndex
                r.speechNotBefore = point.segmentElapsedMs + RESUME_QUIET_MS
                r.nextGongAtMs = seg.gongEveryMs?.takeIf { it > 0L }?.let { every -> (point.segmentElapsedMs / every + 1) * every } ?: Long.MAX_VALUE
            }
        }
        val carried = point.carried.takeIf { it.isNotEmpty() }?.let { drafts ->
            write {
                applyDrafts(drafts)
                null
            }
        }
        r.lastLog = when {
            point.breathEntry != null -> write { log.append(point.breathEntry) }
            point.logId != null -> CompletableDeferred(point.logId)
            else -> null
        }
        run = r
        lastPlan = point.plan
        r.paused = paused
        r.interrupted = paused
        if (!paused) {
            hold()
            r.runningSince = clock.nowMs()
        }
        publish(r)
        // Geschriebenes nicht noch einmal anbieten; die Zeit des Zwischenstands bleibt die des letzten Laufens (12-h-Grenze).
        saveCheckpoint(r, after = carried, at = savedAt)
        if (!paused) runner = launchRunner(r)
    }

    private suspend fun applyDrafts(drafts: List<LogDraft>) {
        drafts.forEach { draft ->
            when (draft) {
                is LogDraft.Append -> log.append(draft.entry)

                // Fehlt der Eintrag inzwischen (gelöscht, durch einen Import ersetzt), bekommt die Stille ihren eigenen (wie closeSilence).
                is LogDraft.AddSilence -> if (!log.addSilence(draft.logId, draft.silenceMs)) draft.fallback?.let { log.append(it) }
            }
        }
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
                commitUndo() // ein zurückgehaltener Eintrag zuerst, damit die Stille sich daran hängt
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
                    _state.value = EngineState.Preparing(n, r.plan, undoOffer())
                    delay(SessionTiming.COUNTDOWN_STEP_MS)
                }
                // Lädt die Stimme noch, bleibt „1“ etwas länger stehen (höchstens [START_WAIT_MAX_MS]): Sie soll das erste „ein“
                // sagen, nicht mitten im Atmen einsetzen (Befund 8). Ein Tipp auf die Zahl beginnt sofort ([skipCountdown]).
                val until = clock.nowMs() + START_WAIT_MAX_MS
                while (!startReady() && clock.nowMs() < until) delay(START_POLL_MS)
            }
            r.runningSince = clock.nowMs()
        }
        while (r.segment < r.plan.segments.size) {
            val seg = r.plan.segments[r.segment]
            if (!r.entered) {
                enter(r, seg)
                saveCheckpoint(r)
            }
            when (seg) {
                is Segment.Breath -> runBreath(r, seg)
                is Segment.Silence -> runSilence(r, seg)
            }
            complete(r, seg)
            r.segment++
            r.entered = false
            if (r.segment < r.plan.segments.size) emit(EngineEvent.SegmentChanged(r.segment))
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
                    val next = timeline.getOrNull(r.phaseIndex + 1)?.takeIf { it.duration is PhaseDuration.Fixed }?.circle
                    emit(EngineEvent.PhaseStarted(PhaseAudio(phase.type, d.millis - done, false, phase.circle, done, next), r.phaseFresh, breath))
                    r.phaseFresh = false
                    maybeCheckpoint(r, phaseStart = true)
                    val end = r.phaseStartActive + d.millis
                    val announced = d.millis >= MIN_ANNOUNCED_PHASE_MS
                    while (true) {
                        val left = end - r.activeNow(clock.nowMs())
                        if (left <= 0L) break
                        // Vorankündigung (R2): einmal je Phase, auch nach einem Weiter in ihrer letzten Sekunde.
                        if (left <= ANNOUNCE_MS && !r.endingSent && announced) {
                            r.endingSent = true
                            emit(EngineEvent.PhaseEndingSoon(phase.type))
                        }
                        publish(r)
                        maybeCheckpoint(r)
                        if (tick == Tick.FRAME) delay(min(left, SessionTiming.FRAME_MS)) else sleep(breathWake(r, left, announced && !r.endingSent))
                    }
                    // Fortlaufender Anker ohne Drift; nach einem Stall kein Nachholen im Zeitraffer.
                    r.phaseStartActive = max(end, r.activeNow(clock.nowMs()) - CATCHUP_SLACK_MS)
                }

                PhaseDuration.OpenEnded, PhaseDuration.UntilUrge -> {
                    emit(EngineEvent.PhaseStarted(PhaseAudio(phase.type, 0L, true, phase.circle), r.phaseFresh, breath))
                    r.phaseFresh = false
                    maybeCheckpoint(r, phaseStart = true)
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
                // Offenes Halten: Die Figur rechnet ihre Zeit selbst; der Kern meldet sich höchstens jede Sekunde (Zwischenstand, Minuten).
                val wait = if (tick == Tick.FRAME) USER_PACED_TICK_MS else SECOND_MS
                if (withTimeoutOrNull(wait) { signal.await() } != null) break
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
            if (tick == Tick.FRAME) delay(min(left ?: SILENCE_TICK_MS, SILENCE_TICK_MS)) else sleep(silenceWake(r, seg, elapsed, left))
        }
    }

    /** Schläft [ms] oder bis [setTickNeed] den Takt ändert. */
    private suspend fun sleep(ms: Long) {
        withTimeoutOrNull(ms.coerceAtLeast(1L)) { nudge.receive() }
    }

    /**
     * Bis wann der Kern beim Atmen schlafen darf: Phasenende ([left]), Vorankündigung ([announce]), Zwischenstand, volle Minute der
     * aktiven Zeit (Logbuch-Minuten der Nachfrage und des Raums) und des Rests („noch … min“ der Mini-Leiste); mit [Tick.SECOND]
     * auch die volle Sekunde der Phase (Sekunden) und der Übung (Fortschritt).
     */
    private fun breathWake(r: Run, left: Long, announce: Boolean): Long {
        val active = r.activeNow(clock.nowMs())
        var wake = left
        if (announce && left > ANNOUNCE_MS) wake = min(wake, left - ANNOUNCE_MS)
        wake = min(wake, commonWake(r, active, planLeft = left + r.fixedAfterPhase + r.fixedLater))
        if (tick == Tick.SECOND) {
            wake = min(wake, untilStep(left, SECOND_MS))
            val elapsed = r.fixedSegment - left - r.fixedAfterPhase
            wake = min(wake, SECOND_MS - Math.floorMod(elapsed, SECOND_MS))
        }
        return wake
    }

    /** Wie [breathWake] für die Stille: Ende, Intervall-Gong, nächster Satz, Zwischenstand, Minuten; mit [Tick.SECOND] ihre Uhr. */
    private fun silenceWake(r: Run, seg: Segment.Silence, elapsed: Long, left: Long?): Long {
        val active = r.activeNow(clock.nowMs())
        var wake = left ?: Long.MAX_VALUE
        if (r.nextGongAtMs != Long.MAX_VALUE) wake = min(wake, r.nextGongAtMs - elapsed)
        seg.speech.getOrNull(r.speechIndex)?.let { wake = min(wake, max(it.atMs, r.speechNotBefore) - elapsed) }
        wake = min(wake, commonWake(r, active, planLeft = (left ?: 0L) + r.fixedLater))
        // Offen zählt die Mini-Leiste „seit … min“ hoch.
        if (left == null) wake = min(wake, MINUTE_MS - Math.floorMod(elapsed, MINUTE_MS))
        if (tick == Tick.SECOND) {
            wake = min(wake, SECOND_MS - Math.floorMod(elapsed, SECOND_MS))
            if (left != null) wake = min(wake, untilStep(left, SECOND_MS))
        }
        return wake
    }

    /** Zwischenstand und volle Minuten (aktive Zeit und Rest des Plans [planLeft]); gilt beim Atmen und in der Stille. */
    private fun commonWake(r: Run, active: Long, planLeft: Long): Long {
        var wake = MINUTE_MS - Math.floorMod(active, MINUTE_MS)
        if (planLeft > 0L) wake = min(wake, untilStep(planLeft, MINUTE_MS))
        if (checkpoint != null) wake = min(wake, CHECKPOINT_EVERY_MS - (active - r.lastCheckpointAt))
        return wake
    }

    /** Bis ein Rest [left] die nächste ganze Stufe [step] erreicht (dort wechselt eine aufgerundete Anzeige). */
    private fun untilStep(left: Long, step: Long): Long = Math.floorMod(left - 1, step) + 1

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
        commitUndo()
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
            is Segment.Breath -> breathEntryOf(r, seg, ms)?.let { entry -> write { log.append(entry) } } ?: r.lastLog
            is Segment.Silence -> closeSilence(r, ms, natural = false)
        }
        return r.lastLog
    }

    /** Eintrag des vorzeitig beendeten Atem-Segments nach Regel 3 (ab einer Minute, vollständige Runden); null = keiner. */
    private fun breathEntryOf(r: Run, seg: Segment.Breath, ms: Long): SessionLogEntry? {
        if (seg.timeline.isEmpty() || ms < SessionTiming.MIN_LOG_MS) return null
        return breathEntry(r, seg, ms, seg.timeline.getOrNull(r.phaseIndex)?.roundIndex ?: seg.rounds)
    }

    private fun breathEntry(r: Run, seg: Segment.Breath, ms: Long, rounds: Int) = SessionLogEntry(exerciseId = seg.exerciseId, exerciseName = seg.name, family = seg.family, startedAtEpochMs = r.startedAtEpochMs, durationMs = ms, roundsCompleted = rounds)

    private fun appendBreath(r: Run, seg: Segment.Breath, ms: Long, rounds: Int): Deferred<Long?> = write { log.append(breathEntry(r, seg, ms, rounds)) }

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
        commitUndo()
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
        commitUndo()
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
                    undo = undoOffer(),
                    interrupted = r.interrupted,
                    pausedForCall = r.pausedForCall && r.paused,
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
                    undo = undoOffer(),
                    interrupted = r.interrupted,
                    pausedForCall = r.pausedForCall && r.paused,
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

    // ---- Rückweg ----

    /** Der zurücknehmbare Wechsel: „In die Stille“ mit der Stelle im Atmen davor, „Von vorne“ mit dem alten Lauf. */
    private sealed interface Undo {
        val offer: UndoOffer

        class ToSilence(val mark: BreathMark, override val offer: UndoOffer) : Undo

        /** [drafts]: was der alte Lauf nach der Logbuch-Regel schriebe, gerechnet beim Wechsel. */
        class Restart(val old: Run, val drafts: suspend () -> List<LogDraft>, val muteReason: SoundLoss?, override val offer: UndoOffer) : Undo
    }

    /** Die Stelle im Atmen vor „In die Stille“; der Rest des Laufs (Phase, Anker der Phase) bleibt beim Wechsel unberührt. */
    private class BreathMark(
        val plan: SessionPlan,
        val segment: Int,
        val paused: Boolean,
        val bankedMs: Long,
        val segmentStartActive: Long,
        val unloggedMs: Long,
        val breathEndedAt: Long?,
        val breathTailMs: Long,
        val endingSent: Boolean,
    )

    private fun undoOffer(): UndoOffer? = undo?.offer

    private fun windowOf(ms: Long): Long = ms.coerceIn(0L, UNDO_WINDOW_MAX_MS)

    private fun offerUndo(u: Undo) {
        undo = u
        undoJob?.cancel()
        undoJob = scope.launch {
            delay(u.offer.windowMs)
            undoJob = null
            commitUndo()
        }
    }

    /**
     * Die Frist ist um (oder etwas anderes geschieht: Ende, Stopp, neuer Wechsel): Was der Wechsel ins Logbuch brachte, wird
     * jetzt geschrieben – der Eintrag des Atmens vor „In die Stille“ bzw. der des alten Laufs vor „Von vorne“.
     */
    private fun commitUndo() {
        val u = undo ?: return
        undo = null
        undoJob?.cancel()
        undoJob = null
        val written: Deferred<Long?>? = when (u) {
            is Undo.ToSilence -> run?.let { r ->
                r.pendingBreath?.let { entry ->
                    r.pendingBreath = null
                    write { log.append(entry) }.also { r.lastLog = it }
                }
            }

            is Undo.Restart -> write {
                applyDrafts(u.drafts())
                null
            }
        }
        val r = run ?: return
        when (val s = _state.value) {
            is EngineState.Active -> publish(r)
            is EngineState.Preparing -> _state.value = s.copy(undo = null)
            else -> return
        }
        saveCheckpoint(r, after = written)
    }

    // ---- Zwischenstand (B2, E-9) ----

    /** Hängt [op] hinten an die Reihe der Zwischenstände (nach allem, was vorher bestellt wurde). */
    private fun checkpointOp(op: suspend (CheckpointPort) -> Unit) {
        val port = checkpoint ?: return
        val before = checkpointQueue
        checkpointQueue = writes.launch {
            before?.join()
            op(port)
        }
    }

    /** Alle [CHECKPOINT_EVERY_MS] aktiver Zeit, beim Beginn einer Phase höchstens alle [CHECKPOINT_PHASE_GAP_MS] (kurze Phasen). */
    private fun maybeCheckpoint(r: Run, phaseStart: Boolean = false) {
        if (checkpoint == null) return
        val gap = if (phaseStart) CHECKPOINT_PHASE_GAP_MS else CHECKPOINT_EVERY_MS
        if (r.activeNow(clock.nowMs()) - r.lastCheckpointAt < gap) return
        saveCheckpoint(r)
    }

    /**
     * Schreibt den Zwischenstand von [r]: wo der Lauf steht ([ResumePoint], erst nach dem Countdown) und was die Logbuch-Regel
     * jetzt schriebe ([LogDraft]), samt dem, was ein Rückweg noch zurückhält. [after]: erst danach (ein Eintrag wird gerade
     * geschrieben); [at]: Zeit des Stands (Wanduhr), sonst jetzt.
     */
    private fun saveCheckpoint(r: Run, after: Deferred<*>? = null, at: Long? = null) {
        if (checkpoint == null || run !== r) return
        val savedAt = at ?: epochMs()
        r.lastCheckpointAt = r.activeNow(clock.nowMs())
        val current = draftsOf(r)
        val restart = (undo as? Undo.Restart)?.drafts
        val point = pointOf(r)
        val breathLog = r.lastLog
        checkpointOp { port ->
            after?.await()
            val carried = restart?.invoke().orEmpty()
            val drafts = carried + current()
            val resume = point?.copy(logId = breathLog?.await(), carried = carried)
            port.save(if (drafts.isEmpty() && resume == null) null else Checkpoint(savedAt, drafts, resume))
        }
    }

    /** Die Stelle des Laufs für den Zwischenstand; null im Countdown (noch nichts begonnen). */
    private fun pointOf(r: Run): ResumePoint? {
        if (!r.entered) return null
        val seg = r.plan.segments.getOrNull(r.segment) ?: return null
        val active = r.activeNow(clock.nowMs())
        val inSegment = active - r.segmentStartActive
        val breath = seg as? Segment.Breath
        return ResumePoint(
            plan = r.plan,
            segment = r.segment,
            phaseIndex = breath?.let { r.phaseIndex.coerceIn(0, (it.timeline.size - 1).coerceAtLeast(0)) } ?: 0,
            phaseElapsedMs = if (breath != null) (active - r.phaseStartActive).coerceIn(0L, inSegment) else 0L,
            segmentElapsedMs = inSegment,
            activeMs = active,
            unloggedMs = r.unloggedMs,
            silenceMs = r.silenceMs,
            speechIndex = r.speechIndex,
            startedAtEpochMs = r.startedAtEpochMs,
            breathEntry = r.pendingBreath,
        )
    }

    /**
     * Was [closeEarly] jetzt schriebe, ohne es zu schreiben – gerechnet jetzt, aufgelöst später (die Id des Atem-Eintrags kann
     * noch ausstehen). Ein zurückgehaltener Eintrag des Atmens ([Run.pendingBreath]) steht darin, mit der Stille, wenn sie zählt.
     */
    private fun draftsOf(r: Run): suspend () -> List<LogDraft> {
        val pending = r.pendingBreath
        val seg = r.plan.segments.getOrNull(r.segment)
        if (seg == null || !r.entered) return { listOfNotNull(pending?.let(LogDraft::Append)) }
        val ms = r.activeNow(clock.nowMs()) - r.segmentStartActive
        val counts = ms >= SessionTiming.MIN_LOG_MS
        val breath = r.lastLog
        val breathDraft = (seg as? Segment.Breath)?.let { breathEntryOf(r, it, ms) }
        val meditation = meditationEntry(r, ms)
        return {
            when (seg) {
                is Segment.Breath -> listOfNotNull(breathDraft?.let(LogDraft::Append))

                is Segment.Silence -> when {
                    pending != null -> listOf(LogDraft.Append(if (counts) pending.copy(durationMs = pending.durationMs + ms, silenceMs = ms) else pending))
                    !counts -> emptyList()
                    breath == null -> listOf(LogDraft.Append(meditation))
                    else -> listOf(breath.await()?.let { LogDraft.AddSilence(it, ms, meditation) } ?: LogDraft.Append(meditation))
                }
            }
        }
    }

    /**
     * Löscht den Zwischenstand erst, wenn [entry] geschrieben ist (oder scheiterte): Ein Prozesstod
     * dazwischen verliert so nichts. Offen bleibt das kurze Fenster zwischen Schreiben und Löschen; dort
     * entstünde der Eintrag beim Nachtragen doppelt bzw. käme der beendete Lauf noch einmal (E-9).
     */
    private fun clearCheckpoint(entry: Deferred<Long?>?) = checkpointOp { port ->
        entry?.await()
        port.save(null)
    }

    /** Takt ohne Ereignis ([setTickNeed]). */
    private enum class Tick {
        /** Je Bild wie bis 3.0 (bis zum ersten [setTickNeed]). */
        FRAME,

        /** Jede volle Sekunde (Sekunden, Fortschritt, Uhr der Stille sichtbar). */
        SECOND,

        /** Nur Ereignisse und volle Minuten. */
        EVENT,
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

        /** Aktive Zeit des letzten Zwischenstands. */
        var lastCheckpointAt = 0L

        /** Eintrag des Atmens vor „In die Stille“, zurückgehalten bis zum Ende der Frist des Rückwegs. */
        var pendingBreath: SessionLogEntry? = null

        /** Nach einem Prozesstod pausiert angeboten (E-9), bis „Weiter“. */
        var interrupted = false

        /** Von einem Telefonat pausiert (E3), bis „Weiter“; nur im Speicher, nicht im Zwischenstand. */
        var pausedForCall = false

        fun activeNow(nowMs: Long): Long = bankedMs + (runningSince?.let { nowMs - it } ?: 0L)

        /** Feste Zeit des laufenden Atem-Segments (Summe der festen Phasen); für den Takt ([setTickNeed]). */
        val fixedSegment: Long get() = sums()[0]

        /** Feste Zeit der Phasen nach der laufenden im selben Segment. */
        val fixedAfterPhase: Long get() = sums()[1]

        /** Feste Zeit der Segmente nach dem laufenden (Stille danach). */
        val fixedLater: Long get() = sums()[2]

        private var sumsKey: Triple<SessionPlan, Int, Int>? = null
        private var sumsCache = LongArray(3)

        /** Einmal je Phase gerechnet (der Plan wird nur über seine Identität verglichen, Datenklassen prüfen die zuerst). */
        private fun sums(): LongArray {
            val key = Triple(plan, segment, phaseIndex)
            if (key == sumsKey) return sumsCache
            val seg = plan.segments.getOrNull(segment)
            val timeline = (seg as? Segment.Breath)?.timeline.orEmpty()
            fun fixed(p: RuntimePhase) = (p.duration as? PhaseDuration.Fixed)?.millis ?: 0L
            val later = plan.segments.drop(segment + 1).sumOf { s ->
                when (s) {
                    is Segment.Breath -> s.timeline.sumOf(::fixed)
                    is Segment.Silence -> s.durationMs ?: 0L
                }
            }
            sumsCache = longArrayOf(timeline.sumOf(::fixed), timeline.drop(phaseIndex + 1).sumOf(::fixed), later)
            sumsKey = key
            return sumsCache
        }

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

        /** Takt der Stille bis zum ersten [setTickNeed]: Sekundenanzeige, Gongs und Ansagen; spart gegenüber 33 ms Akku (ZT-19). */
        const val SILENCE_TICK_MS = 200L

        const val SECOND_MS = 1_000L
        const val MINUTE_MS = 60_000L

        /** So lange wartet der Countdown höchstens auf die Stimme ([startReady]); danach führt der Ton, bis sie steht. */
        const val START_WAIT_MAX_MS = 2_000L

        /** In diesem Abstand fragt der wartende Countdown nach. */
        const val START_POLL_MS = 100L

        /** Nach dem Weiter aus der Pause so lange keine Ansage. */
        const val RESUME_QUIET_MS = 15_000L

        /** Abstand der Zwischenstände in aktiver Zeit (nur mit [CheckpointPort]). */
        const val CHECKPOINT_EVERY_MS = 30_000L

        /** Beim Beginn einer Phase höchstens so oft ein Zwischenstand (Feueratmung wechselt jede halbe Sekunde). */
        const val CHECKPOINT_PHASE_GAP_MS = 10_000L
    }
}
