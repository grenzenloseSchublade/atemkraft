package app.atemkraft.ui.einstellungen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.MeditationDisplay
import app.atemkraft.data.ReminderSettings
import app.atemkraft.data.SessionDisplay
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.FeelingPrompt
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.playback.GongPreview
import app.atemkraft.playback.PreviewCuePlayer
import app.atemkraft.playback.engine.darkAllowed
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Zustand der Einstellungen (RN-11) und der Schicht „Ton und Welle“ (RN-50), alles mit den Schlüsseln von 2.11 bzw.
 * den zwei Schlüsseln der neuen Oberfläche: [form] die Atemfigur, [dark] „Beim Atmen dunkel“, [cues] Führung und
 * Klang. [waveSupported]: Das Gerät kann die Stärke der Vibration regeln (sonst Impulse); [hasVibrator]: Ohne
 * Vibrator fehlt „Vibration“ ganz. [busy]: Eine Übung läuft, Vorhören bleibt still. [stillness]: „In der Stille“
 * (`med_auto_calm`, `med_show_progress`, `med_show_time`).
 *
 * „Was siehst du beim Atmen?“ [display] (`session_auto_calm`, `show_session_seconds`, `show_next_phase`,
 * `show_session_progress`, `session_afterglow`, dazu „Danach in die Stille“ `session_silence_after`); [showSafety]
 * „Sicherheitshinweis jedes Mal“ (`show_safety_warning`); [askFeeling] „Nach dem Befinden fragen“ (`feeling_prompt`,
 * noch nie angeboten zählt wie 2.11 als an); [showStreak] „Serie zeigen“ (`show_streak`, ab Werk aus). [logCount]
 * Einträge im Logbuch (für „Logbuch leeren …“ und die Nachfrage RN-57). [resetPending]: Die Einstellungsdatei war
 * beschädigt und ist zurückgesetzt; der Hinweis steht, bis „Verstanden“ (RN-42). [voiceName] die gewählte, geladene
 * Stimme (null = Stimme des Geräts); [speechAvailable]: Eine deutsche Sprachausgabe spricht (sonst RN-42 „Keine
 * deutsche Sprachausgabe“). [reminder] die Erinnerung (`reminder_*`) für die Zeile „Erinnerung ›“.
 */
@Immutable
data class EinstellungenUiState(
    val form: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
    val dark: Boolean = false,
    val cues: CueSettings = CueSettings(),
    val waveSupported: Boolean = true,
    val hasVibrator: Boolean = true,
    val busy: Boolean = false,
    val stillness: MeditationDisplay = MeditationDisplay(),
    val display: SessionDisplay = SessionDisplay(),
    val showSafety: Boolean = true,
    val askFeeling: Boolean = true,
    val showStreak: Boolean = false,
    val logCount: Int = 0,
    val resetPending: Boolean = false,
    val voiceName: String? = null,
    val speechAvailable: Boolean = true,
    val reminder: ReminderSettings = ReminderSettings(),
) {
    /** „Beim Atmen dunkel“ wirkt nur, wenn Welle, Ton oder Stimme führen (sinne §7). */
    val darkWorks: Boolean get() = darkAllowed(cues)
}

/**
 * Vorhören in „Ton und Welle“: ein Atemzug mit dem eingestellten Ton, der Gong mit Lautstärke und
 * Nachhall. In der App eigene Instanzen (`PreviewCuePlayer`, `GongPreview`), unabhängig vom Ablauf.
 */
interface SoundPreview {
    /** Übernimmt die Einstellungen und beginnt eine Phase (Wechselton bzw. Dauerton). */
    fun phase(cues: CueSettings, phase: PhaseAudio)

    /** Ton ausblenden, Fokus abgeben. */
    fun stop()

    fun gong(volume: ToneVolume, long: Boolean)

    fun release()

    /** Ohne Klang (Tests, Szenen). */
    object None : SoundPreview {
        override fun phase(cues: CueSettings, phase: PhaseAudio) = Unit
        override fun stop() = Unit
        override fun gong(volume: ToneVolume, long: Boolean) = Unit
        override fun release() = Unit
    }
}

/**
 * ViewModel der Einstellungen: liest und schreibt nur über [SettingsRepository] und [LogbookRepository], mit
 * denselben Funktionen wie die Einstellungen von 2.11 – jeder Schalter wirkt so auch dort. Neu gespeichert sind
 * allein `breath_form_name` und `session_dark` (Entscheidung 2026-12-01). [voiceName] und [speechAvailable] kommen
 * aus dem Katalog der Stimmen bzw. dem Kern; [checkSpeech] bindet beim Öffnen die Sprachausgabe des Geräts an.
 * Geschrieben wird im [appScope] (Zurück direkt nach dem Tipp verliert nichts); ohne ihn im Scope des ViewModels.
 */
class EinstellungenViewModel(
    private val settings: SettingsRepository,
    private val logbook: LogbookRepository,
    private val preview: SoundPreview = SoundPreview.None,
    waveSupported: Boolean = true,
    hasVibrator: Boolean = true,
    busy: Flow<Boolean> = flowOf(false),
    voiceName: Flow<String?> = flowOf(null),
    speechAvailable: Flow<Boolean> = flowOf(true),
    checkSpeech: () -> Unit = {},
    private val appScope: CoroutineScope? = null,
) : ViewModel() {

    private val look = combine(settings.breathFormName, settings.sessionDark, settings.cueSettings, busy, settings.meditationDisplay) { form, dark, cues, running, still ->
        EinstellungenUiState(breathFormStyleOf(form), dark, cues, waveSupported, hasVibrator, running, still)
    }

    private val rules = combine(settings.sessionDisplay, settings.safetySettings, settings.feelingPrompt, settings.showStreak, settings.reminderSettings) { display, safety, feeling, streak, reminder ->
        Rules(display, safety.showWarning, feeling != FeelingPrompt.OFF, streak, reminder)
    }

    private val device = combine(logbook.count, settings.settingsResetPending, voiceName, speechAvailable) { count, reset, voice, speech ->
        Device(count, reset, voice, speech)
    }

    val state: StateFlow<EinstellungenUiState> = combine(look, rules, device) { base, r, d ->
        base.copy(
            display = r.display,
            showSafety = r.showSafety,
            askFeeling = r.askFeeling,
            showStreak = r.showStreak,
            reminder = r.reminder,
            logCount = d.logCount,
            resetPending = d.resetPending,
            voiceName = d.voiceName,
            speechAvailable = d.speechAvailable,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, EinstellungenUiState(waveSupported = waveSupported, hasVibrator = hasVibrator))

    init {
        checkSpeech()
    }

    private var toneJob: Job? = null

    fun setForm(style: BreathFormStyle) = edit { settings.setBreathFormName(style.name) }

    fun setDark(enabled: Boolean) = edit { settings.setSessionDark(enabled) }

    fun setHaptics(enabled: Boolean) = edit { settings.setHaptics(enabled) }

    /**
     * Art des Tons vor dem letzten „aus“ auf dieser Seite – nur im Speicher, kein neuer Schlüssel. Aus und wieder an holt
     * so „Dauerton“ zurück; nach dem Verlassen der Seite (oder von Anfang an aus) wird es „Töne“ wie bisher.
     */
    private var toneBeforeOff: SoundMode = SoundMode.CUES

    /** „Führen mit · Ton“: an = die Art von vorhin (sonst Töne), wenn vorher aus; die Art wählt „Ton und Welle“. */
    fun setTone(enabled: Boolean) {
        val mode = state.value.cues.soundMode
        if (!enabled && mode != SoundMode.OFF) toneBeforeOff = mode
        val restore = toneBeforeOff
        edit {
            if (!enabled) {
                settings.setSoundMode(SoundMode.OFF)
            } else if (mode == SoundMode.OFF) {
                settings.setSoundMode(restore)
            }
        }
    }

    fun setVoice(enabled: Boolean) = edit { settings.setSpeakPhases(enabled) }

    fun setSoundMode(mode: SoundMode) = edit { settings.setSoundMode(mode) }

    fun setTransition(emphasis: TransitionEmphasis) = edit { settings.setTransitionEmphasis(emphasis) }

    fun setVolume(volume: ToneVolume) = edit { settings.setToneVolume(volume) }

    fun setHapticWave(wave: Boolean) = edit { settings.setHapticWave(wave) }

    fun setGongLong(long: Boolean) = edit { settings.setGongLong(long) }

    /** „In der Stille · Knöpfe ausblenden“ (`med_auto_calm`, wie der Meditations-Tab von 2.11). */
    fun setStillnessCalm(enabled: Boolean) = edit { settings.setMeditationAutoCalm(enabled) }

    /** „In der Stille · Fortschritt“ (`med_show_progress`, „Fortschritt als Ring“ in 2.11; seit 3.0 eine Linie unter der Form). */
    fun setStillnessRing(enabled: Boolean) = edit { settings.setMeditationShowProgress(enabled) }

    /** „In der Stille · Zeit in der Stille“ (`med_show_time`). */
    fun setStillnessTime(enabled: Boolean) = edit { settings.setMeditationShowTime(enabled) }

    /** „Was siehst du beim Atmen? · Knöpfe ausblenden“ (`session_auto_calm`). */
    fun setAutoCalm(enabled: Boolean) = edit { settings.setAutoCalm(enabled) }

    /** „Sekunden“ unter dem Phasenwort (`show_session_seconds`). */
    fun setShowSeconds(enabled: Boolean) = edit { settings.setShowSeconds(enabled) }

    /** „Was als Nächstes kommt“ (`show_next_phase`). */
    fun setShowNext(enabled: Boolean) = edit { settings.setShowNextPhase(enabled) }

    /** „Fortschritt“ beim Atmen (`show_session_progress`): eine Linie unter der Form. */
    fun setShowProgress(enabled: Boolean) = edit { settings.setShowProgress(enabled) }

    /** „Nachklang am Ende“ (`session_afterglow`). */
    fun setAfterglow(enabled: Boolean) = edit { settings.setAfterglow(enabled) }

    /** „Danach in die Stille“ als Vorgabe jeder Übung (`session_silence_after`). */
    fun setSilenceAfter(enabled: Boolean) = edit { settings.setSilenceAfter(enabled) }

    /** „Sicherheitshinweis jedes Mal“ (`show_safety_warning`). */
    fun setShowSafety(enabled: Boolean) = edit { settings.setShowSafetyWarning(enabled) }

    /** „Nach dem Befinden fragen“ (`feeling_prompt`). */
    fun setAskFeeling(enabled: Boolean) = edit { settings.setFeelingPrompt(enabled) }

    /** „Serie zeigen“ (`show_streak`). */
    fun setShowStreak(enabled: Boolean) = edit { settings.setShowStreak(enabled) }

    /** Das ganze Logbuch leeren – erst nach der Nachfrage RN-57; Muster, „Tut mir gut“ und Einstellungen bleiben. */
    fun clearLog() = edit { logbook.clear() }

    /** „Verstanden“ unter dem Hinweis, dass die Einstellungen zurückgesetzt wurden (RN-42): erst jetzt gilt er als gemeldet. */
    fun acknowledgeReset() = edit { settings.acknowledgeSettingsReset() }

    /** „Ton anhören“: ein Atemzug, 4 s ein und 4 s aus, mit dem eingestellten Ton (nicht, solange eine Übung läuft). */
    fun previewTone() {
        val s = state.value
        if (s.busy || s.cues.soundMode == SoundMode.OFF) return
        toneJob?.cancel()
        toneJob = viewModelScope.launch {
            preview.phase(s.cues, PhaseAudio(PhaseType.INHALE, PREVIEW_PHASE_MS, open = false, level = BreathLevel(0f, 1f)))
            delay(PREVIEW_PHASE_MS)
            preview.phase(s.cues, PhaseAudio(PhaseType.EXHALE, PREVIEW_PHASE_MS, open = false, level = BreathLevel(1f, 0f)))
            delay(PREVIEW_PHASE_MS)
            preview.stop()
        }
    }

    /** „Gong anhören“ mit Lautstärke und Nachhall (nicht, solange eine Übung läuft). */
    fun previewGong() {
        val s = state.value
        if (!s.busy) preview.gong(s.cues.volume, s.cues.gongLong)
    }

    /** Schicht oder Seite verlassen: Vorhören endet. */
    fun stopPreview() {
        toneJob?.cancel()
        preview.stop()
    }

    override fun onCleared() {
        toneJob?.cancel()
        preview.release()
    }

    private fun edit(block: suspend () -> Unit) {
        (appScope ?: viewModelScope).launch { block() }
    }

    private data class Rules(val display: SessionDisplay, val showSafety: Boolean, val askFeeling: Boolean, val showStreak: Boolean, val reminder: ReminderSettings)

    private data class Device(val logCount: Int, val resetPending: Boolean, val voiceName: String?, val speechAvailable: Boolean)

    private companion object {
        const val PREVIEW_PHASE_MS = 4_000L
    }
}

/**
 * Vorhören mit den Klängen der Übung: Wechselton bzw. Dauerton über [PreviewCuePlayer] (eigener Fokus,
 * wie im Muster-Editor), der Gong über [GongPreview] (wie die Einstellungen von 2.11).
 */
class PlayerSoundPreview(private val player: PreviewCuePlayer, private val gongPreview: GongPreview) : SoundPreview {
    override fun phase(cues: CueSettings, phase: PhaseAudio) {
        player.updateSettings(cues)
        player.onPhase(phase)
    }

    override fun stop() = player.stop()

    override fun gong(volume: ToneVolume, long: Boolean) = gongPreview.play(volume, long)

    override fun release() = player.release()
}
