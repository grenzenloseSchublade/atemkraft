package app.atemkraft.ui.einstellungen

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.domain.VoiceSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Was die Seite „Stimmen“ mit einer Stimme tut – derselbe Weg wie die Stimmen von 2.11: [sample] spielt die Hörprobe
 * (`VoiceSamplePlayer`), [download] lädt (`VoiceModelManager`, die einzige Netzverbindung der App), [cancel] bricht das
 * Laden ab und räumt Reste weg, [select] wählt eine geladene Stimme oder mit null die Stimme des Geräts, [delete] löscht
 * eine geladene Stimme (erst abwählen, dann Modell im Kern freigeben und Dateien löschen, `EngineRuntime.deleteVoice`). Die Schale
 * erfüllt den Port; Tests geben einen eigenen.
 */
interface VoiceControls {
    fun sample(spec: VoiceSpec)

    fun download(voiceId: String)

    fun cancel(voiceId: String)

    fun select(voiceId: String?)

    fun delete(voiceId: String)

    /** Ohne Wirkung (Szenen). */
    object None : VoiceControls {
        override fun sample(spec: VoiceSpec) = Unit
        override fun download(voiceId: String) = Unit
        override fun cancel(voiceId: String) = Unit
        override fun select(voiceId: String?) = Unit
        override fun delete(voiceId: String) = Unit
    }
}

/**
 * Zustand der Seite „Stimmen“ (RN-33): [states] der Ladezustand je Stimme (Id aus [VoiceCatalog]), [chosenId] die gewählte
 * Stimme, wenn sie geladen ist (sonst null = Stimme des Geräts, wie die Sprachausgabe des Kerns sie behandelt);
 * [speechAvailable]: Eine deutsche Sprachausgabe des Geräts spricht (sonst der Satz RN-42 an „Stimme des Geräts“).
 */
@Immutable
data class StimmenUiState(
    val states: Map<String, VoiceDownloadState> = emptyMap(),
    val chosenId: String? = null,
    val speechAvailable: Boolean = true,
) {
    fun stateOf(id: String): VoiceDownloadState = states[id] ?: VoiceDownloadState.NotDownloaded
}

/**
 * ViewModel der Seite „Stimmen“: liest den Ladezustand ([states], `VoiceModelManager.states`), die gespeicherte Wahl
 * ([chosen], `neural_voice`) und ob die Sprachausgabe des Geräts Deutsch spricht; geschrieben wird nur über [controls].
 * „Laden = Wählen“ (RN-42 „Stimme lädt nicht“): Eine Stimme, die mit `select = true` geladen wurde (Weg aus „Klang &
 * Stimme“ der Stille), wird gewählt, sobald sie geladen ist – solange die Seite im Stapel liegt; nichts navigiert von selbst.
 * Wer die gewählte Stimme löscht, hört wieder die Stimme des Geräts.
 */
class StimmenViewModel(
    states: StateFlow<Map<String, VoiceDownloadState>>,
    chosen: Flow<String?>,
    private val controls: VoiceControls,
    speechAvailable: Flow<Boolean> = flowOf(true),
    checkSpeech: () -> Unit = {},
) : ViewModel() {

    /** Stimmen, die nach dem Laden gewählt werden („Laden = Wählen“). */
    private val selectWhenLoaded = MutableStateFlow<Set<String>>(emptySet())

    val state: StateFlow<StimmenUiState> = combine(states, chosen, speechAvailable) { map, id, speech ->
        StimmenUiState(map, id?.takeIf { map[it] == VoiceDownloadState.Downloaded }, speech)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, StimmenUiState(states.value))

    init {
        checkSpeech()
        viewModelScope.launch {
            states.collect { map ->
                val ready = selectWhenLoaded.value.filter { map[it] == VoiceDownloadState.Downloaded }
                // Gescheitert: Ein neues „Laden“ fragt neu (Abbrechen nimmt sie schon in [cancel] heraus).
                val given = selectWhenLoaded.value.filter { map[it] is VoiceDownloadState.Failed }
                if (ready.isNotEmpty() || given.isNotEmpty()) selectWhenLoaded.update { it - ready.toSet() - given.toSet() }
                // Mehrere zugleich geladen: Die zuletzt fertige gilt (eine Wahl).
                ready.lastOrNull()?.let(controls::select)
            }
        }
    }

    fun sample(spec: VoiceSpec) = controls.sample(spec)

    /** „Laden“: mit [select] wird die Stimme gewählt, sobald sie geladen ist (aus „Klang & Stimme“ der Stille). */
    fun download(voiceId: String, select: Boolean) {
        if (select) selectWhenLoaded.update { it + voiceId }
        controls.download(voiceId)
    }

    fun cancel(voiceId: String) {
        selectWhenLoaded.update { it - voiceId }
        controls.cancel(voiceId)
    }

    /** „Wählen“: eine geladene Stimme oder null für die Stimme des Geräts. */
    fun select(voiceId: String?) {
        if (voiceId == null || state.value.stateOf(voiceId) == VoiceDownloadState.Downloaded) controls.select(voiceId)
    }

    /** Löschen nach der Nachfrage: War sie gewählt, spricht danach die Stimme des Geräts. */
    fun delete(voiceId: String) {
        if (state.value.chosenId == voiceId) controls.select(null)
        controls.delete(voiceId)
    }
}
