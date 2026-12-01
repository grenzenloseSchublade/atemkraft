package app.atemkraft.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.cue.tts.VoiceModelManager
import app.atemkraft.cue.tts.VoiceSamplePlayer
import app.atemkraft.data.CueSettings
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.MeditationDisplay
import app.atemkraft.data.ReminderSettings
import app.atemkraft.data.SessionDisplay
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.VoiceSpec
import app.atemkraft.playback.GongPreview
import app.atemkraft.playback.MeditationController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek

/**
 * Alles, was die Einstellungen zeigen. Die Standardwerte sind dieselben wie im
 * [SettingsRepository] (Gong lang, Session-Anzeige komplett an), damit nichts springt,
 * falls die gespeicherten Werte einen Augenblick später kommen.
 */
data class SettingsUiState(
    val soundMode: SoundMode = CueSettings().soundMode,
    val transition: TransitionEmphasis = CueSettings().transition,
    val volume: ToneVolume = CueSettings().volume,
    val haptics: Boolean = CueSettings().haptics,
    val hapticWave: Boolean = CueSettings().hapticWave,
    val speakPhases: Boolean = CueSettings().speakPhases,
    val showSafetyWarning: Boolean = true,
    val sessionDisplay: SessionDisplay = SessionDisplay(),
    val meditationDisplay: MeditationDisplay = MeditationDisplay(),
    val gongLong: Boolean = CueSettings().gongLong,
    val voiceStates: Map<String, VoiceDownloadState> = emptyMap(),
    val activeVoiceId: String? = null,
    val piperEngineReady: Boolean = false,
    /** Die Einstellungen wurden wegen einer beschädigten Datei zurückgesetzt und das ist noch nicht gemeldet. */
    val settingsResetPending: Boolean = false,
    /** Einträge im Logbuch; bei 0 bietet die Daten-Karte kein Leeren an. */
    val logCount: Int = 0,
    /** „Serie zeigen“: Tage in Folge in Verlauf und Logbuch (Standard aus wie im Repository, seit 2.12). */
    val showStreak: Boolean = false,
    /** „Befinden am Ende fragen“; an, solange die Reihe noch nie angeboten wurde (sie kommt dann einmal mit Hinweis). */
    val askFeeling: Boolean = true,
    /** Lokale Erinnerung (aus ab Werk). */
    val reminder: ReminderSettings = ReminderSettings(),
)

/** Was die Einstellungen auslösen (ohne Navigation und Datei-Auswahl, die bleiben im UI). */
interface SettingsActions {
    fun setSoundMode(mode: SoundMode)
    fun setTransition(emphasis: TransitionEmphasis)
    fun setVolume(volume: ToneVolume)
    fun setHaptics(enabled: Boolean)
    fun setHapticWave(enabled: Boolean)
    fun setSpeakPhases(enabled: Boolean)
    fun setShowSafetyWarning(enabled: Boolean)
    fun setShowNextPhase(enabled: Boolean)
    fun setShowProgress(enabled: Boolean)
    fun setShowSeconds(enabled: Boolean)
    fun setAutoCalm(enabled: Boolean)
    fun setSilenceAfter(enabled: Boolean)
    fun setAfterglow(enabled: Boolean)
    fun setMeditationAutoCalm(enabled: Boolean)
    fun setMeditationShowProgress(enabled: Boolean)
    fun setMeditationShowTime(enabled: Boolean)
    fun setGongLong(long: Boolean)
    fun previewGong()
    fun sampleVoice(spec: VoiceSpec)
    fun downloadVoice(voiceId: String)
    fun selectVoice(voiceId: String?)
    fun deleteVoice(voiceId: String)
    fun clearLog()
    fun setShowStreak(enabled: Boolean)
    fun setAskFeeling(enabled: Boolean)
    fun setReminderEnabled(enabled: Boolean)
    fun setReminderMinute(minuteOfDay: Int)
    fun setReminderDays(days: Set<DayOfWeek>)

    /** Der Hinweis „Einstellungen wurden zurückgesetzt“ wurde gezeigt; er kommt nicht wieder. */
    fun acknowledgeSettingsReset()
}

/**
 * Zustand und Aktionen der Einstellungen – vorher 33 Parameter und 12 Schreib-Lambdas in der
 * App-Wurzel (ARC-3). Hängt an der Activity und sammelt ab dem App-Start (wie vorher die Wurzel),
 * damit beim Öffnen der Seite kein Schalter vom Standard auf den gespeicherten Wert springt. An den
 * Screen gehen nur [state] und [actions], nie der ViewModel selbst (CODE-02).
 */
class SettingsViewModel(
    private val settings: SettingsRepository,
    private val voices: VoiceModelManager,
    private val meditation: MeditationController,
    private val logbook: LogbookRepository,
    private val gongPreview: GongPreview,
    private val voiceSamples: VoiceSamplePlayer,
) : ViewModel() {

    val state: StateFlow<SettingsUiState> = combine(
        combine(settings.cueSettings, settings.safetySettings, settings.sessionDisplay, settings.reminderSettings) { cue, safety, display, reminder ->
            SettingsUiState(
                soundMode = cue.soundMode,
                transition = cue.transition,
                volume = cue.volume,
                haptics = cue.haptics,
                hapticWave = cue.hapticWave,
                speakPhases = cue.speakPhases,
                showSafetyWarning = safety.showWarning,
                sessionDisplay = display,
                gongLong = cue.gongLong,
                reminder = reminder,
            )
        },
        voices.states,
        settings.neuralVoiceId,
        meditation.piperReady,
        combine(settings.settingsResetPending, logbook.count, settings.meditationDisplay, settings.showStreak, settings.feelingPrompt, ::LogAndDisplay),
    ) { base, voiceStates, voiceId, piperReady, (resetPending, logCount, meditationDisplay, showStreak, feelingPrompt) ->
        base.copy(
            showStreak = showStreak,
            askFeeling = feelingPrompt != FeelingPrompt.OFF,
            meditationDisplay = meditationDisplay,
            voiceStates = voiceStates,
            activeVoiceId = voiceId,
            piperEngineReady = piperReady,
            settingsResetPending = resetPending,
            logCount = logCount,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        SettingsUiState(voiceStates = voices.states.value, piperEngineReady = meditation.piperReady.value),
    )

    /** Was die Seite auslöst; Schreibzugriffe laufen im [viewModelScope]. */
    val actions: SettingsActions = object : SettingsActions {
        override fun setSoundMode(mode: SoundMode) = write { settings.setSoundMode(mode) }

        override fun setTransition(emphasis: TransitionEmphasis) = write { settings.setTransitionEmphasis(emphasis) }

        override fun setVolume(volume: ToneVolume) = write { settings.setToneVolume(volume) }

        override fun setHaptics(enabled: Boolean) = write { settings.setHaptics(enabled) }
        override fun setHapticWave(enabled: Boolean) = write { settings.setHapticWave(enabled) }
        override fun setSpeakPhases(enabled: Boolean) = write { settings.setSpeakPhases(enabled) }

        override fun setShowSafetyWarning(enabled: Boolean) = write { settings.setShowSafetyWarning(enabled) }

        override fun setShowNextPhase(enabled: Boolean) = write { settings.setShowNextPhase(enabled) }

        override fun setShowProgress(enabled: Boolean) = write { settings.setShowProgress(enabled) }

        override fun setShowSeconds(enabled: Boolean) = write { settings.setShowSeconds(enabled) }

        override fun setAutoCalm(enabled: Boolean) = write { settings.setAutoCalm(enabled) }

        override fun setSilenceAfter(enabled: Boolean) = write { settings.setSilenceAfter(enabled) }

        override fun setAfterglow(enabled: Boolean) = write { settings.setAfterglow(enabled) }

        override fun setMeditationAutoCalm(enabled: Boolean) = write { settings.setMeditationAutoCalm(enabled) }

        override fun setMeditationShowProgress(enabled: Boolean) = write { settings.setMeditationShowProgress(enabled) }

        override fun setMeditationShowTime(enabled: Boolean) = write { settings.setMeditationShowTime(enabled) }

        override fun setGongLong(long: Boolean) = write { settings.setGongLong(long) }

        /** Gong zum Vorhören in der eingestellten Lautstärke und Länge. */
        override fun previewGong() = gongPreview.play(state.value.volume, state.value.gongLong)

        override fun sampleVoice(spec: VoiceSpec) = voiceSamples.play(spec.sampleAsset)

        override fun downloadVoice(voiceId: String) = voices.download(voiceId)

        override fun selectVoice(voiceId: String?) = meditation.selectNeuralVoice(voiceId)

        override fun deleteVoice(voiceId: String) = meditation.deleteNeuralVoice(voiceId)

        override fun clearLog() = write { logbook.clear() }

        override fun setShowStreak(enabled: Boolean) = write { settings.setShowStreak(enabled) }

        override fun setAskFeeling(enabled: Boolean) = write { settings.setFeelingPrompt(enabled) }

        override fun setReminderEnabled(enabled: Boolean) = write { settings.setReminderEnabled(enabled) }

        override fun setReminderMinute(minuteOfDay: Int) = write { settings.setReminderMinute(minuteOfDay) }

        override fun setReminderDays(days: Set<DayOfWeek>) = write { settings.setReminderDays(days) }

        override fun acknowledgeSettingsReset() = write { settings.acknowledgeSettingsReset() }
    }

    private fun write(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    /** Fünf Werte für einen `combine`-Arm (mehr als fünf Flows nimmt `combine` nicht typisiert). */
    private data class LogAndDisplay(
        val resetPending: Boolean,
        val logCount: Int,
        val meditationDisplay: MeditationDisplay,
        val showStreak: Boolean,
        val feelingPrompt: FeelingPrompt,
    )
}
