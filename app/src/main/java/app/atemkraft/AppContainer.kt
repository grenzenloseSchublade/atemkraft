package app.atemkraft

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.provider.OpenableColumns
import android.view.accessibility.AccessibilityManager
import androidx.core.net.toUri
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.atemkraft.cue.HapticPlayer
import app.atemkraft.cue.PhaseWordTexts
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.cue.tts.VoiceModelManager
import app.atemkraft.cue.tts.VoiceSamplePlayer
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.PatternTransferService
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.lastPracticed
import app.atemkraft.data.local.AtemkraftDatabase
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.domain.VoiceSpec
import app.atemkraft.domain.supervisedScope
import app.atemkraft.playback.AppPreviewSoundOutput
import app.atemkraft.playback.EngineNotificationTexts
import app.atemkraft.playback.GongPreview
import app.atemkraft.playback.PlaybackResources
import app.atemkraft.playback.PlaybackServiceLinks
import app.atemkraft.playback.PlayerSoundPreview
import app.atemkraft.playback.PreviewCuePlayer
import app.atemkraft.playback.ReminderScheduler
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.UNDO_WINDOW_MS
import app.atemkraft.playback.engine.adapter.EngineRuntime
import app.atemkraft.ui.ablauf.AblaufViewModel
import app.atemkraft.ui.ablauf.FlowSound
import app.atemkraft.ui.ablauf.StilleViewModel
import app.atemkraft.ui.components.v3.assistiveToolRunning
import app.atemkraft.ui.components.v3.onAssistanceChange
import app.atemkraft.ui.editor.EditorDraftSaver
import app.atemkraft.ui.editor.EditorViewModel
import app.atemkraft.ui.einstellungen.BackupFiles
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.einstellungen.ErinnerungViewModel
import app.atemkraft.ui.einstellungen.SicherungViewModel
import app.atemkraft.ui.einstellungen.StimmenViewModel
import app.atemkraft.ui.einstellungen.VoiceControls
import app.atemkraft.ui.meins.DailyViewModel
import app.atemkraft.ui.meins.LogbuchViewModel
import app.atemkraft.ui.meins.MeinsViewModel
import app.atemkraft.ui.raum.RaumViewModel
import app.atemkraft.ui.tafel.TafelViewModel
import app.atemkraft.ui.uebungen.UebungenViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Manuelles DI: hält Repositories, Player und die app-weiten Abläufe einmalig (keine
 * Instanziierung in Composables). Wird von [AtemkraftApplication] erzeugt und an
 * ViewModels/Composables weitergereicht. Liegt im Wurzelpaket, weil es data, cue und playback
 * zusammensteckt.
 */
class AppContainer(context: Context) {

    /**
     * App-weiter Scope für Schreibvorgänge, die die Oberfläche anstößt und nicht abwartet
     * (Speicherzeichen, Markierung, Anpassungen, Bestätigungen): Er lebt so lange wie der Prozess und
     * übersteht Drehen und Verlassen der Seite, anders als `rememberCoroutineScope()`.
     */
    val appScope: CoroutineScope = supervisedScope(Dispatchers.Main.immediate)

    private val database = AtemkraftDatabase.build(context)

    val settingsRepository: SettingsRepository = SettingsRepository(context)

    /**
     * Beim Bearbeiten eines Musters fallen dessen Detailseiten-Anpassungen weg; die dort gewählte
     * Dauer übernimmt der Editor als Startwert. Beim Löschen fallen Anpassungen und
     * Sicherheits-Bestätigungen mit weg.
     */
    val savedPatternsRepository: SavedPatternsRepository = SavedPatternsRepository(
        dao = database.savedPatternDao(),
        clearOverrides = settingsRepository::clearExerciseIntervals,
        clearPatternOverrides = settingsRepository::clearPatternIntervals,
        overrideMinutes = { id -> settingsRepository.exerciseIntervals(id).first()?.duration },
        forgetSafety = settingsRepository::forgetSafety,
        forgetMark = { id -> settingsRepository.setExerciseMarked(id, marked = false) },
    )
    val exerciseRepository: ExerciseRepository = ExerciseRepository(savedPatternsRepository)
    val logbookRepository: LogbookRepository = LogbookRepository(database.logbookDao())

    /**
     * Texte und Symbole der App für Benachrichtigung, Erinnerung und Phasenansage: `R` liegt hier in :app,
     * :core:playback bekommt nur die Kennungen.
     */
    val playbackResources = PlaybackResources(
        appName = R.string.app_name,
        breathIcon = R.drawable.ic_breath_mark_filled,
        meditationIcon = R.drawable.ic_meditation,
        getReady = R.string.session_get_ready,
        round = R.string.session_round,
        actionPause = R.string.action_pause,
        actionResume = R.string.action_resume,
        actionStop = R.string.action_stop,
        sessionChannel = R.string.session_notification_channel,
        sessionChannelDescription = R.string.session_notification_channel_description,
        reminderChannel = R.string.reminder_channel,
        reminderChannelDescription = R.string.reminder_channel_description,
        reminderTitle = R.string.reminder_title,
        phaseWords = PhaseWordTexts(
            inhale = R.string.say_inhale,
            inhaleMore = R.string.say_inhale_more,
            exhale = R.string.say_exhale,
            hold = R.string.say_hold,
            rest = R.string.say_rest,
        ),
        engineTexts = EngineNotificationTexts(
            breathRunning = R.string.session_notification_title,
            breathPaused = R.string.engine_notification_breath_paused,
            breathWaiting = R.string.engine_notification_breath_waiting,
            waitingBody = R.string.engine_notification_waiting_body,
            silenceRunning = R.string.engine_notification_silence_running,
            silencePaused = R.string.engine_notification_silence_paused,
            minutesLeft = R.string.engine_notification_minutes_left,
            minutesSince = R.string.engine_notification_minutes_since,
            underMinuteSince = R.string.engine_notification_under_minute_since,
            soundPaused = R.string.engine_notification_sound_paused,
            gongMuted = R.string.engine_notification_gong_muted,
            lossCall = R.string.engine_notification_loss_call,
            lossOtherApp = R.string.engine_notification_loss_other_app,
            lossUnplugged = R.string.engine_notification_loss_unplugged,
        ),
    )

    /** Offene Entwürfe des Muster-Editors, nur im Speicher (F-01): Ende der Activity und „Zurück in den Raum“ fragen nach. */
    internal val editorDrafts: EditorDrafts = EditorDrafts()

    /** Katalog neuronaler Stimmen (Download/Verwaltung); Modelle werden bei Bedarf nachgeladen. */
    val voiceModelManager: VoiceModelManager = VoiceModelManager(context, versionName = BuildConfig.VERSION_NAME)

    /** Spielt die kurzen Vorhör-Clips der Stimmen (vor dem Download). */
    val voiceSamplePlayer: VoiceSamplePlayer = VoiceSamplePlayer(context)

    /** Vorhören des Gongs in den Einstellungen (eigene Instanz, unabhängig von laufenden Sessions). */
    val gongPreview: GongPreview = GongPreview(context)

    /** Vibration: Phasen der Atem-Session, Tipp-Tick am Kreis, Rasten des Zeitrings (eine Instanz, AUDIO-04). */
    val hapticPlayer: HapticPlayer = HapticPlayer(context)

    /** Der Foreground-Service der Sitzungen; der Kern hält ihn über seinen Halter „engine“. */
    private val playbackService = PlaybackServiceLinks(context)

    /**
     * Ablauf-Kern (docs/spec/ablauf-kern.md) mit seinen Adaptern: erst beim ersten Zugriff angelegt (Raum, Ablauf,
     * Service). Seit 3.0 führt nur er Sitzungen (Atemübung, Stille und beides in einem Lauf). Halter „engine“ am
     * Foreground-Service; Dispatcher Main.immediate (Thread-Vertrag).
     */
    private val sessionEngineLazy = lazy {
        EngineRuntime(
            context = context.applicationContext,
            cueSettings = settingsRepository.cueSettings,
            logbook = logbookRepository,
            serviceLink = playbackService.link("engine"),
            hapticPlayer = hapticPlayer,
            voiceModelManager = voiceModelManager,
            activeVoice = settingsRepository.neuralVoiceId,
            phaseWords = playbackResources.phaseWords,
            // Mit Bedienhilfe wird die Oberfläche nie dunkel (sinne §7): dann auch der Ton nicht – sonst schwiege die Stimme nach den
            // ersten Atemzügen, obwohl der Schirm hell bleibt und gerade sie gebraucht wird.
            sessionDark = combine(settingsRepository.sessionDark, assistanceActive(context)) { dark, assistance -> dark && !assistance },
            darkGuide = benchDarkGuide,
        )
    }

    val sessionEngine: EngineRuntime by sessionEngineLazy

    /**
     * Läuft im Kern gerade eine Übung oder Stille (Countdown, Atmen, Pause, Stille)? Dann bleibt die Erinnerung
     * still (RN-34, RN-39). Legt den Kern nicht an: Ohne ihn läuft nichts.
     */
    fun sessionRunning(): Boolean = sessionEngineLazy.isInitialized() && sessionEngine.engine.state.value.isRunning()

    /** Speicherdruck: das Stimmenmodell des Kerns freigeben, wenn nichts läuft (S-45); legt den Kern nicht erst dafür an. */
    fun trimMemory() {
        if (sessionEngineLazy.isInitialized()) sessionEngine.trimMemory()
    }

    /**
     * ViewModels der Oberfläche (Raum und Ablauf): Funktionen statt Felder, damit der Kern ([sessionEngine]) erst mit
     * der ersten Seite entsteht, die ihn braucht. Die Tageszeit liest der Raum aus der Ortszeit des Geräts, die Drossel
     * der Live-Region aus der monotonen Uhr.
     */
    fun raumViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            RaumViewModel(
                settings = settingsRepository,
                logbook = logbookRepository,
                patterns = savedPatternsRepository,
                exercises = exerciseRepository,
                engine = sessionEngine.engine,
                notes = sessionEngine.notes,
                hourNow = { LocalTime.now().hour },
                speechAvailable = sessionEngine.speechAvailable,
                checkSpeech = sessionEngine::checkSpeech,
                demoSpeech = sessionEngine.demoSpeech,
            )
        }
    }

    /**
     * „Stille einrichten“ (RN-23, RN-24): spricht eine Stimme (Kern), welche gewählte Stimme
     * installiert ist (Name aus dem Katalog), ob ein Lauf da ist (dann schweigt die Gong-Vorschau); Vorhören
     * über den Gong der Einstellungen, die Raste des Lineals wie der Zeitring von 2.11.
     */
    fun stilleViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val runtime = sessionEngine
            StilleViewModel(
                settings = settingsRepository,
                speechAvailable = runtime.speechAvailable,
                voiceName = installedVoiceName(),
                busy = runtime.engine.state.map { it is EngineState.Preparing || it is EngineState.Active },
                checkSpeech = runtime::checkSpeech,
                previewGong = gongPreview::play,
                tick = hapticPlayer::dialTick,
                saved = createSavedStateHandle(),
            )
        }
    }

    /**
     * „Stimmen“ (RN-33): Ladezustand und Wahl wie die Stimmen von 2.11 ([VoiceControls] mit Hörprobe,
     * `VoiceModelManager`, gespeicherte Wahl `med_neural_voice`); ob eine deutsche Sprachausgabe spricht, sagt der Kern.
     */
    fun stimmenViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val runtime = sessionEngine
            StimmenViewModel(
                states = voiceModelManager.states,
                chosen = settingsRepository.neuralVoiceId,
                controls = AppVoiceControls(),
                speechAvailable = runtime.speechAvailable,
                checkSpeech = runtime::checkSpeech,
            )
        }
    }

    /**
     * Wie die Stimmen von 2.11, jetzt über den Kern:
     * Wählen schreibt nur die Einstellung, der Kern folgt ihr (`activeVoice`). Löschen wählt eine gewählte Stimme
     * erst ab, dann gibt der Kern ihr Modell frei und löscht die Dateien ([EngineRuntime.deleteVoice]); Abbrechen
     * löscht den angefangenen Download samt Resten auf demselben Weg.
     */
    private inner class AppVoiceControls : VoiceControls {
        override fun sample(spec: VoiceSpec) = voiceSamplePlayer.play(spec.sampleAsset)

        override fun download(voiceId: String) = voiceModelManager.download(voiceId)

        override fun cancel(voiceId: String) = delete(voiceId)

        override fun select(voiceId: String?) {
            appScope.launch { settingsRepository.setNeuralVoiceId(voiceId) }
        }

        override fun delete(voiceId: String) {
            val runtime = sessionEngine
            // Die Wahl der Engine zählt, nicht ein evtl. verzögerter Wert der Oberfläche (wie 2.11); die gespeicherte dazu.
            val chosenInEngine = runtime.isActiveVoice(voiceId)
            runtime.deleteVoice(voiceId)
            appScope.launch {
                if (chosenInEngine || settingsRepository.neuralVoiceId.first() == voiceId) settingsRepository.setNeuralVoiceId(null)
            }
        }
    }

    /** „Erinnerung“ (RN-34): dieselben Schlüssel wie 2.11; geplant wird wie bisher bei jeder Änderung (init). */
    fun erinnerungViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer { ErinnerungViewModel(settingsRepository, appScope) }
    }

    /**
     * „Sicherung“ (RN-35): dieselbe Datenlogik wie die Sicherung von 2.11 ([PatternTransferService]); die
     * Dateien kommen über das Storage Access Framework ([ContentBackupFiles], ohne Speicher-Berechtigung, SEC-STORE-01).
     */
    fun sicherungViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            SicherungViewModel(
                // Atemfigur und „Beim Atmen dunkel“ nur hier, in der neuen Oberfläche (die Sicherung von 2.11 lässt sie liegen).
                service = PatternTransferService(savedPatternsRepository, settingsRepository, logbookRepository),
                files = ContentBackupFiles(appContext),
            )
        }
    }

    /** Dateien der Sicherung über den `ContentResolver`: Ströme zur gewählten Adresse und der Name, den der Dateimanager zeigt. */
    private class ContentBackupFiles(private val context: Context) : BackupFiles {
        override fun openOutput(uri: String): OutputStream = context.contentResolver.openOutputStream(uri.toUri(), "wt") ?: throw IOException()

        override fun openInput(uri: String): InputStream = context.contentResolver.openInputStream(uri.toUri()) ?: throw IOException()

        override fun displayName(uri: String): String? = context.contentResolver.query(uri.toUri(), arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    /** Name der gewählten Stimme, wenn sie geladen ist (aus dem Katalog); sonst null = Stimme des Geräts. */
    private fun installedVoiceName(): Flow<String?> = combine(settingsRepository.neuralVoiceId, voiceModelManager.states) { id, states ->
        VoiceCatalog.byId(id)?.takeIf { states[it.id] == VoiceDownloadState.Downloaded }?.displayName
    }

    /**
     * Frist des Rückwegs nach „In die Stille“ und „Von vorne“ (Entscheidung 2026-12-02): 10 s, mit Bedienhilfe so lange, wie das
     * System für Bedienelemente empfiehlt (Einstellung „Zeit für Aktionen“, ab Android 10).
     */
    private fun undoWindowMs(): Long = recommendedMs(UNDO_WINDOW_MS, controls = true)

    /**
     * So lange steht „Wo bin ich?“ (ab Werk 4 s): mit Bedienhilfe so lange, wie das System zum Lesen eines Texts empfiehlt (UX-Prüfung
     * 2026-12-02, Kleineres); ein Tipp schließt früher.
     */
    private fun whereShownMs(): Long = recommendedMs(AblaufViewModel.WHERE_SHOWN_MS, controls = false)

    /**
     * Die Zeit, die das System für Text (mit [controls] auch für Bedienelemente) empfiehlt (Einstellung „Zeit für Aktionen“, ab
     * Android 10); sonst [defaultMs].
     */
    private fun recommendedMs(defaultMs: Long, controls: Boolean): Long {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return defaultMs
        val manager = appContext.getSystemService(AccessibilityManager::class.java) ?: return defaultMs
        val flags = AccessibilityManager.FLAG_CONTENT_TEXT or (if (controls) AccessibilityManager.FLAG_CONTENT_CONTROLS else 0)
        return manager.getRecommendedTimeoutMillis(defaultMs.toInt(), flags).toLong()
    }

    fun ablaufViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val runtime = sessionEngine
            AblaufViewModel(
                engine = runtime.engine,
                notes = runtime.notes,
                settings = settingsRepository,
                exercises = exerciseRepository,
                nowMs = SystemClock::elapsedRealtime,
                undoWindowMs = ::undoWindowMs,
                whereShownMs = ::whereShownMs,
                voiceName = installedVoiceName(),
                preview = PlayerSoundPreview(PreviewCuePlayer(AppPreviewSoundOutput(appContext)), gongPreview),
                firstSession = logbookRepository.count.map { it == 0 },
                sound = object : FlowSound {
                    override val soundLoss = runtime.soundLoss
                    override val voiceLoading = runtime.voiceLoading
                    override val speechAvailable = runtime.speechAvailable
                    override val waveSupported get() = runtime.waveSupported
                    override val hasVibrator get() = hapticPlayer.hasVibrator
                    override val quiet = runtime.quiet
                    override fun checkSpeech() = runtime.checkSpeech()
                    override fun reclaim() = runtime.reclaimSound()
                    override fun say(text: String): Boolean = runtime.say(text)
                },
            )
        }
    }

    /**
     * „Alle Übungen“ (RN-13): Markierungen, Anpassungen und eigene Muster aus den Repositories;
     * Filter und Ordnung im Zustand der Seite (`SavedStateHandle` samt Argumenten der Route), nichts gespeichert.
     */
    fun uebungenViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            UebungenViewModel(
                settings = settingsRepository,
                patterns = savedPatternsRepository,
                exercises = exerciseRepository,
                saved = createSavedStateHandle(),
            )
        }
    }

    /**
     * Tafel einer Übung (RN-3): die Übung der Route (`SavedStateHandle` mit ihren Argumenten), ihre
     * Anpassung, Markierung und neueste Sitzung; geschrieben wird im [appScope] (Zurück direkt nach dem Tipp
     * verliert nichts). Die Uhr für „Zuletzt geübt“ ist die Wanduhr des Geräts.
     */
    fun tafelViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            TafelViewModel(
                settings = settingsRepository,
                patterns = savedPatternsRepository,
                exercises = exerciseRepository,
                logbook = logbookRepository,
                appScope = appScope,
                nowMs = System::currentTimeMillis,
                saved = createSavedStateHandle(),
            )
        }
    }

    /**
     * „Meins“ (RN-6): Logbuch, eigene Muster, Markierungen, „Serie zeigen“ und „Vier Wochen“; die Woche
     * rechnet mit dem Kalendertag in der Zone des Geräts. Geschrieben wird im [appScope].
     */
    fun meinsViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            MeinsViewModel(settingsRepository, logbookRepository, savedPatternsRepository, exerciseRepository, appScope, LocalDate::now, ZoneId.systemDefault())
        }
    }

    /** Logbuch (RN-29, RN-30, RN-57): Befinden, Löschen und Leeren im [appScope]. */
    fun logbuchViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer { LogbuchViewModel(logbookRepository, savedPatternsRepository, appScope, LocalDate::now, ZoneId.systemDefault()) }
    }

    /** Blatt „Muster des Tages“ (RN-26): Speichern und Entfernen im [appScope]. */
    fun dailyViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer { DailyViewModel(exerciseRepository, savedPatternsRepository, settingsRepository, appScope) }
    }

    /**
     * Muster-Editor (RN-27): Stand und Stille-Wahl im `SavedStateHandle` der Route, geschrieben wird im
     * [appScope] (Zurück direkt nach einem Zug verliert nichts, wie 2.11).
     */
    fun editorViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer { EditorViewModel(savedPatternsRepository, settingsRepository, appScope, createSavedStateHandle(), reopened = editorDrafts::takeReopened) }
    }

    /** „Speichern“ in der Nachfrage zu einem verwaisten Entwurf (F-01). */
    val editorDraftSaver: EditorDraftSaver by lazy { EditorDraftSaver(savedPatternsRepository, settingsRepository, appScope) }

    /** Für die Vorhör-Spieler, die erst mit ihrem ViewModel entstehen. */
    private val appContext: Context = context.applicationContext

    /**
     * Einstellungen (RN-11, RN-50, RN-57): Vorhören mit eigenen Spielern, still, solange der Kern
     * eine Übung führt; Logbuch zum Leeren, gewählte Stimme und Sprachausgabe des Kerns; geschrieben wird im [appScope].
     */
    fun einstellungenViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val runtime = sessionEngine
            EinstellungenViewModel(
                settings = settingsRepository,
                logbook = logbookRepository,
                preview = PlayerSoundPreview(PreviewCuePlayer(AppPreviewSoundOutput(appContext)), gongPreview),
                waveSupported = hapticPlayer.waveSupported,
                hasVibrator = hapticPlayer.hasVibrator,
                busy = runtime.engine.state.map { it is EngineState.Preparing || it is EngineState.Active },
                voiceName = installedVoiceName(),
                speechAvailable = runtime.speechAvailable,
                checkSpeech = runtime::checkSpeech,
                appScope = appScope,
            )
        }
    }

    /** Zuletzt geübte Übung, die sich noch öffnen lässt ([lastPracticed]): Shortcut „Zuletzt geübt“. */
    private val lastPracticedExercise = combine(logbookRepository.entries, savedPatternsRepository.patterns, ::lastPracticed)

    /** Plant die lokale Erinnerung (JobScheduler, ohne Netz). */
    private val reminderScheduler = ReminderScheduler(context.applicationContext)

    init {
        followLastPracticedShortcut(context.applicationContext, lastPracticedExercise, appScope)
        // Eine gewählte Stimme, die nicht mehr im Katalog steht (GLaDOS bis 1.5.1), liefert `neuralVoiceId` schon als
        // null; hier fällt sie auch aus den Einstellungen (bis 2.11 im Ablauf der Meditation). Auf IO, weil DataStore
        // den edit-Block im Kontext des Aufrufers ausführt und der Main-Thread beim Start nicht warten soll.
        appScope.launch(Dispatchers.IO) { settingsRepository.dropUnknownNeuralVoice() }
        // Erinnerung bei jedem App-Start und jeder Änderung neu planen: hält sie nach einer
        // Zeitzonen- oder Uhrzeitänderung richtig; aus hebt den Job auf.
        appScope.launch(Dispatchers.Default) {
            settingsRepository.reminderSettings.distinctUntilChanged().collect { reminderScheduler.plan(it) }
        }
    }
}

/** Countdown, Atmen, Pause oder Stille: Der Kern hat etwas vor sich bzw. läuft. */
private fun EngineState.isRunning(): Boolean = this is EngineState.Preparing || this is EngineState.Active

/**
 * Läuft ein Werkzeug der Bedienhilfe (Screenreader, Braille, Schaltersteuerung …)? Dieselbe Frage wie `rememberAssistiveTool` der
 * Oberfläche (`assistiveToolRunning`), als Flow für den Ton des Kerns: Beide müssen „dunkel“ gleich sehen. Folgt Änderungen live.
 */
private fun assistanceActive(context: Context): Flow<Boolean> = callbackFlow {
    val manager = context.applicationContext.getSystemService(AccessibilityManager::class.java)
    trySend(manager?.assistiveToolRunning() == true)
    val unsubscribe = manager?.onAssistanceChange { trySend(manager.assistiveToolRunning()) }
    awaitClose { unsubscribe?.invoke() }
}.distinctUntilChanged()
