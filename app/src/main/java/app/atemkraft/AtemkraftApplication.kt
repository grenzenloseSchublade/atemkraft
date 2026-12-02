package app.atemkraft

import android.app.Activity
import android.app.Application
import app.atemkraft.data.ReminderSettings
import app.atemkraft.playback.BreathSessionController
import app.atemkraft.playback.MeditationController
import app.atemkraft.playback.PlaybackDependencies
import app.atemkraft.playback.PlaybackResources
import app.atemkraft.playback.ReminderDependencies
import app.atemkraft.playback.engine.adapter.EngineRuntime
import kotlinx.coroutines.flow.Flow

class AtemkraftApplication :
    Application(),
    PlaybackDependencies,
    ReminderDependencies {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /** Speicherdruck: ohne laufenden Ablauf das Modell der neuronalen Stimme freigeben (S-45). */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        container.meditationController.trimMemory()
        container.sessionEngine.trimMemory()
    }

    override val meditationController: MeditationController get() = container.meditationController

    override val breathSessionController: BreathSessionController get() = container.breathSessionController

    /** Der Ablauf-Kern; der Service fragt ihn erst, wenn er läuft. */
    override val sessionEngine: EngineRuntime get() = container.sessionEngine

    override val launchActivity: Class<out Activity> get() = MainActivity::class.java

    override val reminderSettings: Flow<ReminderSettings> get() = container.settingsRepository.reminderSettings

    override val openLastAction: String get() = AppShortcut.LAST.action

    override val playbackResources: PlaybackResources get() = container.playbackResources

    /** Läuft im Kern eine Übung oder Stille? Dann bleibt die Erinnerung still (RN-34, RN-39). */
    override fun sessionRunning(): Boolean = container.sessionRunning()
}
