package app.atemkraft.ui.wissen

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Zustand der Körper-Seite (RN-8, RN-10): Zone, Schicht und das Zonen-Blatt. Anfang aus der Route (`KoerperRoute`:
 * `region`, `layer`, `detail`, unbekannte Werte gelten als Vorgabe, CODE-05); was gewählt wird, steht im [saved] und
 * übersteht Drehen und Prozessende – gespeichert wird nichts (adr §4 „flüchtig“). `detail` öffnet das Blatt genau einmal:
 * Danach gilt, was die Seite sagt.
 */
class KoerperViewModel(private val saved: SavedStateHandle) : ViewModel() {

    private val _state = MutableStateFlow(
        koerperInitial(
            region = saved.get<String>(SELECTED_REGION_KEY) ?: saved.get<String>(REGION_KEY),
            layer = saved.get<String>(SELECTED_LAYER_KEY) ?: saved.get<String>(LAYER_KEY),
            detail = saved.get<Boolean>(SHEET_KEY) ?: saved.get<Boolean>(DETAIL_KEY) ?: false,
        ),
    )

    /** Zone, Schicht, Blatt. */
    val state: StateFlow<KoerperUiState> = _state.asStateFlow()

    init {
        saved[SHEET_KEY] = _state.value.sheetOpen
    }

    /** Zone wählen (Zonen-Knöpfe, RN-8). */
    fun selectRegion(region: BodyRegion) {
        saved[SELECTED_REGION_KEY] = region.name
        _state.update { it.copy(region = region) }
    }

    /** Schicht wählen (Anatomie | Energetik, RN-8 `.kor-schicht`). */
    fun selectLayer(layer: BodyLayer) {
        saved[SELECTED_LAYER_KEY] = layer.name
        _state.update { it.copy(layer = layer) }
    }

    /** Zonen-Blatt „Was hier passiert“ öffnen oder schließen. */
    fun setSheet(open: Boolean) {
        saved[SHEET_KEY] = open
        _state.update { it.copy(sheetOpen = open) }
    }

    companion object {
        /** Argumente der Route (Namen wie in `KoerperRoute`). */
        const val REGION_KEY = "region"
        const val LAYER_KEY = "layer"
        const val DETAIL_KEY = "detail"

        private const val SELECTED_REGION_KEY = "koerper_region"
        private const val SELECTED_LAYER_KEY = "koerper_layer"
        private const val SHEET_KEY = "koerper_sheet"

        /** Fabrik für den Eintrag der Route (die Argumente kommen über den `SavedStateHandle`). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { KoerperViewModel(createSavedStateHandle()) }
        }
    }
}
