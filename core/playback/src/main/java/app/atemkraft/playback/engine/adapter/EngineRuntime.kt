package app.atemkraft.playback.engine.adapter

import android.content.Context
import app.atemkraft.cue.HapticPlayer
import app.atemkraft.cue.PhaseWordTexts
import app.atemkraft.cue.tts.VoiceModelManager
import app.atemkraft.data.CheckpointFile
import app.atemkraft.data.CueSettings
import app.atemkraft.data.LogbookRepository
import app.atemkraft.playback.ForegroundLink
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.playback.engine.DemoSpeech
import app.atemkraft.playback.engine.RunNotes
import app.atemkraft.playback.engine.SessionEngine
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import java.io.File

/**
 * Der Ablauf-Kern samt seinen Adaptern, so wie die App ihn braucht (docs/spec/ablauf-kern.md,
 * „Umsetzung“): [SessionEngine] mit [ElapsedRealtimeClock], [RoomLogbookPort], [ServiceForegroundPort] am
 * eigenen Halter „engine“, [EngineAudioAdapter] und [FileCheckpointPort] (Zwischenstand gegen den Prozesstod, E-9: im Ordner
 * `no_backup`, also nie im Android-Backup und nicht in der Sicherung). Die App legt ihn beim ersten Zugriff an; seit 3.0 führt nur
 * er Sitzungen, und seine Stimme ist die einzige geladene neuronale Stimme der App ([deleteVoice]).
 *
 * [sessionDark] ist „Beim Atmen dunkel“ (`session_dark`): Halten und Wechsel werden spürbar, die Stimme ruht nach den ersten
 * Atemzügen (R2); [darkGuide] wie genau – ab Werk die Vorgabe, im Debug-Build die Wahl des Prüfstands.
 *
 * Thread-Vertrag des Kerns: [dispatcher] ist `Dispatchers.Main.immediate`; alle Aufrufe am [engine]
 * kommen vom Main-Thread (Oberfläche, Service, Rückrufe von Fokus und Kopfhörer).
 */
class EngineRuntime(
    context: Context,
    cueSettings: Flow<CueSettings>,
    logbook: LogbookRepository,
    serviceLink: ForegroundLink,
    private val hapticPlayer: HapticPlayer,
    voiceModelManager: VoiceModelManager,
    activeVoice: Flow<String?>,
    phaseWords: PhaseWordTexts,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    sessionDark: Flow<Boolean> = flowOf(false),
    darkGuide: StateFlow<DarkGuide> = MutableStateFlow(DarkGuide()),
) {
    private val audio = EngineAudioAdapter(context, cueSettings, hapticPlayer, voiceModelManager, activeVoice, phaseWords, dispatcher, sessionDark, darkGuide)

    val engine: SessionEngine = SessionEngine(
        clock = ElapsedRealtimeClock,
        dispatcher = dispatcher,
        log = RoomLogbookPort(logbook),
        foreground = ServiceForegroundPort(serviceLink, onHold = audio::open, onRelease = audio::close),
        gongTailMs = audio::gongTailMs,
        epochMs = System::currentTimeMillis,
        checkpoint = FileCheckpointPort(File(context.noBackupFilesDir, CheckpointFile.FILE_NAME)),
        startReady = audio::startReady,
    )

    /** Wort „Wie ist dir gerade?“ zum laufenden Plan, nur im Speicher ([RunNotes]). */
    val notes: RunNotes = RunNotes()

    init {
        audio.bind(engine)
    }

    /** Tonverlust, den die Person spüren soll (RN-43, RN-39); null = nichts fehlt. */
    val soundLoss: StateFlow<SoundLossNotice?> get() = audio.notice

    /** „Tippen, um ihn fortzusetzen“: den Ton neu anfragen (RN-43). */
    fun reclaimSound() = audio.reclaim()

    /** Die Stimme der Phasen lädt noch; bis dahin führt der Ton (RN-43 #3). */
    val voiceLoading: StateFlow<Boolean> get() = audio.voiceLoading

    /** Medien-Lautstärke auf null während eines Laufs: Ton und Stimme wären nicht zu hören (Befund 8). */
    val quiet: StateFlow<Boolean> get() = audio.quiet

    /** Spricht eine Stimme (installierte Stimme oder Sprachausgabe des Geräts)? Erst nach [checkSpeech] verlässlich. */
    val speechAvailable: StateFlow<Boolean> get() = audio.speechAvailable

    /** Sprachausgabe des Geräts anbinden (für [speechAvailable]), ohne ein Sprachmodell zu laden. */
    fun checkSpeech() = audio.checkSpeech()

    /** Kann das Gerät die Vibration als Welle (Amplitude)? Sonst vibriert sie als Impuls (Wort-Schalter „Welle“, G6). */
    val waveSupported: Boolean get() = hapticPlayer.waveSupported

    /** Ein Satz mit der Stimme des Plans („Wo bin ich?“), wenn sie geladen ist und nichts den Ton nimmt; false = nicht gesprochen. */
    fun say(text: String): Boolean = audio.say(text)

    /** Die Stimme der Einführung „Erst zeigen“ (spricht ihre Zeilen auch ohne Lauf). */
    val demoSpeech: DemoSpeech = object : DemoSpeech {
        override fun open() = audio.openDemo()

        override fun say(text: String): Boolean = audio.sayDemo(text)

        override fun close() = audio.closeDemo()
    }

    /** Speicherdruck: ohne laufenden Lauf das Stimmenmodell freigeben (S-45). */
    fun trimMemory() = audio.trimMemory()

    /** Ist [voiceId] gerade die gewählte Stimme der Engine (nicht ein evtl. verzögerter Wert der Oberfläche)? */
    fun isActiveVoice(voiceId: String): Boolean = audio.isActiveVoice(voiceId)

    /**
     * Stimme entfernen (auch einen angefangenen Download): erst das Modell im Kern freigeben, dann die Dateien
     * löschen – nacheinander auf dem Thread der Engine, damit keine laufende Synthese gelöschte Dateien liest.
     * Die gespeicherte Wahl setzt der Aufrufer zurück.
     */
    fun deleteVoice(voiceId: String) = audio.deleteVoice(voiceId)
}
