package app.atemkraft.ui.einstellungen

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.cue.tts.VoiceFailure
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.domain.VoiceSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/**
 * „Stimmen“ v3 (RN-33, RN-33b, RN-42): Aus „Klang & Stimme“ der Stille geladen, ist eine Stimme gewählt, sobald sie geladen
 * ist („Laden = Wählen“); aus den Einstellungen geladen, bleibt die Wahl, wie sie war – auch nach einem Fehlschlag und
 * erneutem Laden. Wer die gewählte Stimme löscht, hört danach die Stimme des Geräts; Abbrechen wählt nichts. Gewählt gilt
 * nur eine geladene Stimme. Geschrieben wird nur über den Port ([VoiceControls]) – derselbe Weg wie 2.11.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class StimmenViewModelTest {

    private val states = MutableStateFlow(VoiceCatalog.all.associate { it.id to (VoiceDownloadState.NotDownloaded as VoiceDownloadState) })
    private val chosen = MutableStateFlow<String?>(null)
    private val controls = FakeControls()
    private val owners = ViewModelStore()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        owners.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun `aus der Stille geladen ist gewaehlt, aus den Einstellungen nicht`() {
        val vm = newViewModel()
        vm.download(MIRO, select = true)
        assertEquals(listOf("download $MIRO"), controls.calls)
        set(MIRO, VoiceDownloadState.Downloading(0.4f))
        assertNull(chosen.value)
        set(MIRO, VoiceDownloadState.Downloaded)
        assertEquals(MIRO, chosen.value)
        assertEquals(MIRO, vm.state.value.chosenId)

        // Aus den Einstellungen: geladen, aber die Wahl bleibt (Miro).
        vm.download(EVA, select = false)
        set(EVA, VoiceDownloadState.Downloaded)
        assertEquals(MIRO, chosen.value)

        // Aus der Stille, aber gescheitert: Ein späteres Laden aus den Einstellungen wählt nicht nach.
        vm.download(DII, select = true)
        set(DII, VoiceDownloadState.Failed(VoiceFailure.NETWORK))
        vm.download(DII, select = false)
        set(DII, VoiceDownloadState.Downloaded)
        assertEquals(MIRO, chosen.value)
    }

    @Test
    fun `Loeschen der gewaehlten faellt auf die Stimme des Geraets, Abbrechen waehlt nichts`() {
        set(THORSTEN, VoiceDownloadState.Downloaded)
        chosen.value = THORSTEN
        val vm = newViewModel()
        assertEquals(THORSTEN, vm.state.value.chosenId)
        vm.delete(THORSTEN)
        assertEquals(listOf("select null", "delete $THORSTEN"), controls.calls)
        assertNull(chosen.value)

        // Abbrechen eines Ladens aus der Stille: Wird die Stimme später doch fertig, wählt das nichts.
        controls.calls.clear()
        vm.download(MIRO, select = true)
        set(MIRO, VoiceDownloadState.Downloading(0.1f))
        vm.cancel(MIRO)
        set(MIRO, VoiceDownloadState.Downloaded)
        assertEquals(listOf("download $MIRO", "cancel $MIRO"), controls.calls)
        assertNull(chosen.value)

        // Gewählt gilt nur eine geladene Stimme: Wählen einer nicht geladenen geht nicht durch.
        vm.select(EVA)
        assertEquals(listOf("download $MIRO", "cancel $MIRO"), controls.calls)
        chosen.value = EVA
        assertNull("gespeichert, aber nicht geladen = Stimme des Geräts", vm.state.value.chosenId)
    }

    private fun set(id: String, state: VoiceDownloadState) = states.update { it + (id to state) }

    private fun newViewModel(): StimmenViewModel {
        val factory = viewModelFactory { initializer { StimmenViewModel(states, chosen, controls) } }
        return ViewModelProvider.create(owners, factory)["vm", StimmenViewModel::class]
    }

    /** Merkt sich jeden Aufruf; Wählen schreibt die Wahl wie die Schale (`AppContainer.AppVoiceControls`). */
    private inner class FakeControls : VoiceControls {
        val calls = mutableListOf<String>()

        override fun sample(spec: VoiceSpec) {
            calls += "sample ${spec.id}"
        }

        override fun download(voiceId: String) {
            calls += "download $voiceId"
        }

        override fun cancel(voiceId: String) {
            calls += "cancel $voiceId"
        }

        override fun select(voiceId: String?) {
            calls += "select $voiceId"
            chosen.value = voiceId
        }

        override fun delete(voiceId: String) {
            calls += "delete $voiceId"
        }
    }

    private companion object {
        const val THORSTEN = "thorsten"
        const val MIRO = "miro"
        const val DII = "dii"
        const val EVA = "eva"
    }
}
