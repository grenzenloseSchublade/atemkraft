package app.atemkraft.cue

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import app.atemkraft.domain.BreathEase
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.previews
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sign
import kotlin.math.sin

/**
 * Durchgehender, beruhigender Sinuston, dessen Tonhöhe der Atemphase folgt:
 * Einatmen gleitet hoch (G3→D4), Ausatmen runter, Halten konstant (oben bzw. unten).
 * Reine Quinte (3:2), leise; exponentieller Glide (perzeptiv gleichmäßig) und weiche
 * Amplituden-Hüllkurve gegen Knackser. Ein durchgehender Oszillator → keine Brüche.
 *
 * Am Ende eines festen Haltens lehnt sich der Ton zur Folgephase (Zielgerade 3.0, P4b, E10): in den letzten [LEAN_MS] gleitet
 * er bis zu [LEAN_SEMITONES] Halbtöne in ihre Richtung, und sie setzt dort an, wo das Halten endete – mit geschlossenen Augen der
 * einzige Hinweis, wann das Halten endet, ohne Tick und ohne Zählen ([leanLn]).
 *
 * Quelle des Schemas: RESPeRATE/Paced-Breathing + Psychoakustik-Recherche.
 */
class ContinuousTonePlayer {

    @Volatile private var thread: Thread? = null

    @Volatile private var running = false

    /**
     * Frequenz-Glide einer Phase als EIN unveränderliches Objekt publiziert – der Audio-Thread
     * liest es atomar (kein Tearing über mehrere Volatiles: ein Puffer konnte sonst neue
     * Frequenzen mit alter Ramp-Position mischen → kurzer Pitch-Sprung am Phasenwechsel).
     * [startSample]: Position, an der der Glide beginnt – beim Fortsetzen mitten in der Phase nicht
     * 0, sonst finge die Tonhöhe wieder beim Phasenanfang an (S-19). [ease]: die Kurve der Phase wie
     * bei Figur und Welle (G2). [leanLn]: so weit (natürlicher Logarithmus des Frequenzverhältnisses) lehnt sich der Ton in den
     * letzten [leanSamples] zur Folgephase; 0 = gar nicht. [fresh]: Die Phase beginnt neu (nicht Weiter nach einer Pause) – dann
     * übernimmt sie das Lehnen der Phase davor ([Glide]), auch wenn der Kern sie ein paar Millisekunden spät meldet.
     */
    internal class Ramp(
        val startFreq: Double,
        val endFreq: Double,
        val totalSamples: Long,
        val startSample: Long = 0L,
        val ease: BreathEase = BreathEase.IN_OUT,
        val leanLn: Double = 0.0,
        val leanSamples: Long = 0L,
        val fresh: Boolean = startSample == 0L,
    ) {
        private val startLn = ln(startFreq)
        private val spanLn = ln(endFreq) - startLn

        /** Fortschritt der Phase an [pos] nach ihrer Kurve, 0 … 1; ohne feste Dauer gleich am Ziel. */
        fun eased(pos: Long): Double = if (totalSamples <= 0L) 1.0 else ease.at(pos.coerceIn(0L, totalSamples).toFloat() / totalSamples).toDouble()

        /** Tonhöhe des Glides beim Fortschritt [t] als Logarithmus der Frequenz (exponentieller Glide). */
        fun glideLn(t: Double): Double = startLn + spanLn * t

        /** Versatz des Lehnens an [pos]: in den letzten [leanSamples] als Kosinus von 0 auf [leanLn], stetig in Höhe und Tempo. */
        fun leanAt(pos: Long): Double {
            val leanFrom = totalSamples - leanSamples
            if (leanLn == 0.0 || pos <= leanFrom) return 0.0
            return leanLn * (0.5 - 0.5 * cos(PI * (pos.coerceAtMost(totalSamples) - leanFrom) / leanSamples))
        }
    }

    @Volatile private var ramp = Ramp(LOW, LOW, 0L)

    @Volatile private var targetGain = 0f

    @Volatile private var pendingArticulation = false

    // Wechsel-Zäsur (einstellbar): Tiefpunkt + Längen.
    @Volatile private var articLow = 0.35f

    @Volatile private var articDownSamples = (0.05f * SAMPLE_RATE).toInt()

    @Volatile private var articUpSamples = (0.30f * SAMPLE_RATE).toInt()

    // Lautstärke-Skalierung (Leise/Mittel/Laut) relativ zum Grundpegel.
    @Volatile private var volumeScale = 1f

    fun setVolume(volume: ToneVolume) {
        volumeScale = volumeScaleFor(volume)
    }

    fun setEmphasis(emphasis: TransitionEmphasis) {
        when (emphasis) {
            TransitionEmphasis.SOFT -> {
                articLow = 1f // keine hörbare Zäsur
                articDownSamples = (0.04f * SAMPLE_RATE).toInt()
                articUpSamples = (0.20f * SAMPLE_RATE).toInt()
            }

            TransitionEmphasis.MEDIUM -> {
                articLow = 0.45f
                articDownSamples = (0.05f * SAMPLE_RATE).toInt()
                articUpSamples = (0.28f * SAMPLE_RATE).toInt()
            }

            TransitionEmphasis.STRONG -> {
                // Nahe Stille + länger → klar hörbares „kurz weg, blüht wieder auf“.
                articLow = 0.02f
                articDownSamples = (0.07f * SAMPLE_RATE).toInt()
                articUpSamples = (0.48f * SAMPLE_RATE).toInt()
            }
        }
    }

    /** True, solange der Audio-Thread läuft (auch stummgeschaltet). */
    val isRunning: Boolean get() = running

    @Synchronized
    fun start() {
        if (running) return
        running = true
        targetGain = 0f
        // Erst zuweisen, dann starten: runLoop prüft `thread === self` und endete sonst sofort, wenn
        // der neue Thread vor der Zuweisung zum ersten Mal hinsieht.
        val next = Thread { runLoop() }.apply { isDaemon = true }
        thread = next
        next.start()
    }

    /**
     * Neue Phase: setzt den Frequenz-Glide und blendet den Ton ein. [raiseGain] = false hält
     * den Ton stumm (z. B. In-Session-Mute), aktualisiert aber die Tonhöhe weiter, damit nach
     * dem Aufheben der Stummschaltung sofort die richtige Phase klingt. [durationMs] ist die
     * (Rest-)Dauer; [elapsedMs] der beim Fortsetzen schon vergangene Teil der Phase – der Glide
     * geht dann von der Tonhöhe an dieser Stelle weiter statt von vorn. [next]: Füllstand der folgenden Phase, wenn sie eine feste
     * Dauer hat; mit [lean] lehnt sich ein festes Halten am Ende zu ihr ([leanLn]). [fresh]: Die Phase beginnt neu
     * (`PhaseStarted.fresh`), sie übernimmt das Lehnen davor; false beim Fortsetzen mitten in ihr.
     */
    fun onPhase(
        type: PhaseType,
        durationMs: Long,
        open: Boolean,
        raiseGain: Boolean = true,
        level: BreathLevel? = null,
        elapsedMs: Long = 0L,
        next: BreathLevel? = null,
        lean: Boolean = false,
        fresh: Boolean = elapsedMs == 0L,
    ) {
        ramp = rampOf(type, durationMs, open, level, elapsedMs, next, lean, fresh) // neue Identität → Audio-Thread springt auf startSample
        if (raiseGain) targetGain = 1f
        // Kurze Lautstärke-Zäsur markiert den Phasenwechsel hörbar (ohne harten Beep).
        pendingArticulation = true
    }

    /** Blendet den Ton aus (Pause/Ende), Thread läuft weiter. */
    fun mute() {
        targetGain = 0f
    }

    /** Blendet den Ton wieder ein (z. B. nach In-Session-Stummschalten); Glide läuft weiter. */
    fun unmute() {
        targetGain = 1f
    }

    @Synchronized
    fun stop() {
        running = false
        thread?.interrupt()
        thread = null
    }

    private fun runLoop() {
        // Identitäts-Check gegen stop()/start() in schneller Folge: sieht ein alter Thread
        // das (geteilte) running-Flag wieder auf true, gehört es bereits dem Nachfolger –
        // ohne diesen Check spielte er als Waise weiter (doppelter Ton).
        val self = Thread.currentThread()
        var track: AudioTrack? = null
        val buffer = ShortArray(BUFFER_SAMPLES)
        var angle = 0.0
        var gain = 0f
        val fadeStep = 1f / (GAIN_FADE_SECONDS * SAMPLE_RATE) // Ein-/Ausblende
        // Phasenwechsel-Zäsur (einstellbar): kurz absenken und wieder anschwellen.
        var curLow = articLow
        var curDown = articDownSamples
        var curUp = articUpSamples
        var articStage = 2 // 0 = absenken, 1 = anschwellen, 2 = ruhend
        var articPos = 0
        val glide = Glide(ramp)
        // Bau und Start stehen im try (M1): Ein Track, den das Gerät nicht hergibt (Audio-Ressourcen erschöpft, Audioserver startet
        // neu), kostet den Ton, nicht die App – vorher beendete die Ausnahme im Daemon-Thread den Prozess mitten in der Übung. Wie
        // [ToneCuePlayer] bleibt der Lauf dann still.
        try {
            var live = startedTrack()
            track = live
            var rebuilt = false
            while (running && thread === self) {
                glide.follow(ramp)
                if (pendingArticulation) {
                    pendingArticulation = false
                    curLow = articLow
                    curDown = articDownSamples
                    curUp = articUpSamples
                    if (curLow < 1f) {
                        articStage = 0
                        articPos = 0
                    } else {
                        articStage = 2
                    }
                }
                for (i in 0 until BUFFER_SAMPLES) {
                    angle += 2.0 * PI * glide.nextFreq() / SAMPLE_RATE
                    if (angle > 2.0 * PI) angle -= 2.0 * PI
                    gain = (gain + if (gain < targetGain) fadeStep else -fadeStep).coerceIn(0f, 1f)
                    val articulation = when (articStage) {
                        0 -> {
                            val a = 1f - (1f - curLow) * (articPos.toFloat() / curDown)
                            if (++articPos >= curDown) {
                                articStage = 1
                                articPos = 0
                            }
                            a
                        }

                        1 -> {
                            val a = curLow + (1f - curLow) * (articPos.toFloat() / curUp)
                            if (++articPos >= curUp) articStage = 2
                            a
                        }

                        else -> 1f
                    }
                    buffer[i] = (sin(angle) * gain * articulation * AMPLITUDE * volumeScale)
                        .toInt().toShort()
                }
                if (live.write(buffer, 0, buffer.size) >= 0) {
                    rebuilt = false
                } else {
                    // Toter Track (ERROR_DEAD_OBJECT nach einem Neustart des Audioservers, auf manchen Geräten beim Wechsel zu Bluetooth):
                    // write kehrt sofort zurück, und die Schleife rechnete ohne Pause weiter – ein Kern auf 100 %, kein Ton (M2). Einmal
                    // neu bauen; scheitert auch der neue gleich wieder, endet der Ton.
                    if (rebuilt) break
                    release(live)
                    track = null
                    live = startedTrack()
                    track = live
                    rebuilt = true
                }
            }
        } catch (_: Exception) {
        } finally {
            track?.let(::release)
            ended(self)
        }
    }

    /**
     * Endet der Thread von selbst (Fehler oder toter Track), gilt der Ton als aus: [isRunning] lügt nicht, und ein späteres [start]
     * baut neu. Nur, solange dieser Thread noch der aktuelle ist – nach [stop] und [start] gehört der Zustand dem Nachfolger.
     */
    @Synchronized
    private fun ended(self: Thread) {
        if (thread !== self) return
        running = false
        thread = null
    }

    /** Baut einen Track und startet ihn; wirft, wenn das Gerät keinen hergibt (fängt [runLoop]). */
    private fun startedTrack(): AudioTrack = buildTrack().also { t ->
        try {
            t.play()
        } catch (e: IllegalStateException) {
            t.release()
            throw e
        }
    }

    private fun release(track: AudioTrack) {
        runCatching { track.stop() }
        runCatching { track.release() }
    }

    private fun buildTrack(): AudioTrack {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val format = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val minBuffer = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        return AudioTrack(
            attributes,
            format,
            maxOf(minBuffer, BUFFER_SAMPLES * 2 * 4),
            AudioTrack.MODE_STREAM,
            AudioManager.AUDIO_SESSION_ID_GENERATE,
        )
    }

    /**
     * Sicht des Audio-Threads auf den Glide: Die Position gehört dem Thread, die Parameter kommen atomar über die ramp-Referenz; neue
     * Identität = Position zurück auf ihren Start. Auch die erste Sicht beginnt dort: Setzt onPhase den Glide (Weiter mitten in der
     * Phase), bevor der Thread anläuft, setzt der Ton an der Pausen-Tonhöhe fort statt am Phasenanfang (S-19).
     *
     * Lehnen (P4b): Eine neue Phase ([Ramp.fresh]) übernimmt, wie weit sich der Ton davor gelehnt hatte, und dieser Versatz klingt
     * mit ihrer Kurve aus – sie gleitet vom gelehnten Ton zu ihrem Ziel, an der Grenze stetig in Höhe und Tempo (Lehnen und Kurve
     * stehen dort still): kein Sprung, kein Knacken. Das gilt auch, wenn der Kern sie ein paar Millisekunden spät meldet (sein Takt
     * schläft über das Phasenende hinaus, bis 250 ms nach einem Ruckler) und der Glide darum nicht bei 0 beginnt – vorher fiel der Ton
     * dann um das ganze Lehnen zurück. Beim Fortsetzen mitten in ihr (stumm, die Pause blendete aus) gilt der Glide allein.
     */
    internal class Glide(first: Ramp) {
        private var ramp = first
        private var pos = first.startSample
        private var offsetLn = 0.0
        private var carryLn = 0.0

        /** Folgt [next], wenn es ein neuer Glide ist. */
        fun follow(next: Ramp) {
            if (next === ramp) return
            carryLn = if (next.fresh && next.totalSamples > 0L) offsetLn else 0.0
            ramp = next
            pos = next.startSample
        }

        /** Frequenz des nächsten Samples; rückt eine Stelle weiter (am Ende einer festen Phase bleibt sie stehen). */
        fun nextFreq(): Double {
            val t = ramp.eased(pos)
            offsetLn = carryLn * (1.0 - t) + ramp.leanAt(pos)
            if (pos < ramp.totalSamples) pos++
            return exp(ramp.glideLn(t) + offsetLn)
        }
    }

    internal companion object {
        const val SAMPLE_RATE = 44100
        const val BUFFER_SAMPLES = 512
        const val LOW = 196.0 // G3
        const val HIGH = 294.0 // D4 (reine Quinte über G3 – deutlichere Richtung)
        const val AMPLITUDE = 0.25 * Short.MAX_VALUE

        /**
         * Ein-/Ausblende des Pegels bei Start, Pause, Stumm und Ende: 60 ms wie das Release jedes
         * Tons (AUDIO-01); mit 15 ms knackte das Ausblenden hörbar (S-36).
         */
        const val GAIN_FADE_SECONDS = 0.06f

        /**
         * Lehnen am Ende eines festen Haltens (Zielgerade 3.0, P4b, E10; `HoldTonePre` im Plan): so lange vor dem Ende beginnt der
         * Ton zur Folgephase zu gleiten. 0,5–1 s bereiten eine Handlung gut vor; kürzer als das Wechseln des Ziel-Scheins im Bild.
         */
        const val LEAN_MS = 800L

        /** So viele Halbtöne lehnt sich der Ton höchstens (Plan: 1–2); die Quinte des Atemzugs hat 7. */
        const val LEAN_SEMITONES = 1.5

        /** Höchstens dieser Anteil des Wegs der Folgephase (Stufen des Viloma sind kürzer als eine Quinte). */
        const val LEAN_SHARE = 1.0 / 3.0

        private val SEMITONE_LN = ln(2.0) / 12.0

        /** Der Glide einer Phase, wie [onPhase] ihn setzt. */
        fun rampOf(
            type: PhaseType,
            durationMs: Long,
            open: Boolean,
            level: BreathLevel? = null,
            elapsedMs: Long = 0L,
            next: BreathLevel? = null,
            lean: Boolean = false,
            fresh: Boolean = elapsedMs <= 0L,
        ): Ramp {
            val (f0, f1) = level?.let { freqAt(it.from) to freqAt(it.to) } ?: freqsFor(type)
            val fixed = !open && durationMs > 0L
            val done = if (fixed) elapsedMs.coerceAtLeast(0L) * SAMPLE_RATE / 1000L else 0L
            val total = if (fixed) done + durationMs * SAMPLE_RATE / 1000L else 0L
            val leanBy = if (lean && fixed && next != null) leanLn(type, elapsedMs.coerceAtLeast(0L) + durationMs, f1, freqAt(next.to)) else 0.0
            return Ramp(f0, f1, total, done, BreathEase.of(type), leanBy, if (leanBy != 0.0) LEAN_MS * SAMPLE_RATE / 1000L else 0L, fresh)
        }

        /** Tonhöhe zum Füllstand (Atmen in Stufen): leer = [LOW], voll = [HIGH], dazwischen linear. */
        private fun freqAt(level: Float): Double = LOW + (HIGH - LOW) * level

        private fun freqsFor(type: PhaseType): Pair<Double, Double> = when (type) {
            PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> LOW to HIGH
            PhaseType.EXHALE -> HIGH to LOW
            PhaseType.HOLD_FULL -> HIGH to HIGH
            PhaseType.HOLD_EMPTY, PhaseType.REST -> LOW to LOW
        }

        /**
         * Wie weit sich ein festes Halten [type] von [holdMs] auf [holdFreq] am Ende zur Folgephase mit dem Ziel [nextFreq] lehnt, als
         * Logarithmus des Frequenzverhältnisses: nur ein Halten, das sein Ende auch im Bild zeigt ([previews], ab 1,5 s; dasselbe
         * Halten, bei dem das nächste Ziel auftaucht), in Richtung der Folgephase, höchstens [LEAN_SEMITONES] und höchstens
         * [LEAN_SHARE] ihres Wegs. Bewegt die Folgephase den Ton nicht, lehnt sich nichts.
         */
        fun leanLn(type: PhaseType, holdMs: Long, holdFreq: Double, nextFreq: Double): Double {
            if (!previews(type, holdMs)) return 0.0
            val way = ln(nextFreq / holdFreq)
            return sign(way) * minOf(LEAN_SEMITONES * SEMITONE_LN, abs(way) * LEAN_SHARE)
        }

        /** Pegel-Faktor je Stufe; „Laut“ trägt deutlich, Spitze 0,25 × 3,2 = 0,8 FS (kein Clipping). */
        fun volumeScaleFor(volume: ToneVolume): Float = when (volume) {
            ToneVolume.QUIET -> 1.2f
            ToneVolume.MEDIUM -> 2.0f
            ToneVolume.LOUD -> 3.2f
        }
    }
}
