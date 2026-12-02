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

    /** Speicherdruck: ohne laufende Meditation das Modell der neuronalen Stimme freigeben (S-45). */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        container.meditationController.trimMemory()
        if (BuildConfig.V3_UI) container.sessionEngine.trimMemory()
    }

    override val meditationController: MeditationController get() = container.meditationController

    override val breathSessionController: BreathSessionController get() = container.breathSessionController

    /** Nur in der Vorschau v3; im Release null, ohne den Kern anzulegen. */
    override val sessionEngine: EngineRuntime? get() = if (BuildConfig.V3_UI) container.sessionEngine else null

    override val launchActivity: Class<out Activity> get() = MainActivity::class.java

    override val reminderSettings: Flow<ReminderSettings> get() = container.settingsRepository.reminderSettings

    override val openLastAction: String get() = AppShortcut.LAST.action

    override val playbackResources: PlaybackResources get() = container.playbackResources

    /** Nur die Vorschau v3 kennt einen laufenden Kern; im Release bleibt es bei false (wie bisher). */
    override fun sessionRunning(): Boolean = container.sessionRunning()
}
