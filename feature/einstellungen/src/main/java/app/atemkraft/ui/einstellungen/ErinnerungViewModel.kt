package app.atemkraft.ui.einstellungen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.ReminderSettings
import app.atemkraft.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek

/**
 * ViewModel der Seite „Erinnerung“ (RN-34): liest und schreibt nur `reminder_enabled`, `reminder_minute` und
 * `reminder_days` über dieselben Funktionen von [SettingsRepository] wie 2.11 (die Uhrzeit liegt im Raster von 15 min, die
 * Planung macht der `AppContainer` bei jeder Änderung). Geschrieben wird im [appScope] (Zurück direkt nach dem Tipp
 * verliert nichts); ohne ihn im Scope des ViewModels. Der letzte gewählte Tag bleibt (ohne Tag gäbe es keine Erinnerung,
 * dafür ist der Schalter da).
 */
class ErinnerungViewModel(
    private val settings: SettingsRepository,
    private val appScope: CoroutineScope? = null,
) : ViewModel() {

    val state: StateFlow<ReminderSettings> = settings.reminderSettings.stateIn(viewModelScope, SharingStarted.Eagerly, ReminderSettings())

    fun setEnabled(enabled: Boolean) = edit { settings.setReminderEnabled(enabled) }

    /** Uhrzeit in Minuten nach Mitternacht; das Repository zieht sie auf das Raster. */
    fun setMinute(minuteOfDay: Int) = edit { settings.setReminderMinute(minuteOfDay) }

    fun setDay(day: DayOfWeek, on: Boolean) {
        val days = state.value.days
        val next = if (on) days + day else days - day
        if (next.isNotEmpty() && next != days) edit { settings.setReminderDays(next) }
    }

    private fun edit(block: suspend () -> Unit) {
        (appScope ?: viewModelScope).launch { block() }
    }
}
