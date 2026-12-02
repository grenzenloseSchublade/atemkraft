package app.atemkraft

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import app.atemkraft.data.ReminderSettings
import app.atemkraft.ui.einstellungen.EinstellungenActions
import app.atemkraft.ui.einstellungen.EinstellungenScreen
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.einstellungen.ErinnerungActions
import app.atemkraft.ui.einstellungen.ErinnerungScreen
import app.atemkraft.ui.einstellungen.ErinnerungSystem
import app.atemkraft.ui.einstellungen.ErinnerungViewModel
import app.atemkraft.ui.einstellungen.StimmenActions
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.StimmenScreen
import app.atemkraft.ui.einstellungen.StimmenViewModel
import app.atemkraft.ui.einstellungen.stimmenBackOf
import app.atemkraft.ui.raum.PlaceholderBack
import app.atemkraft.ui.raum.PlaceholderTarget

// Wege der Einstellungen (Scheibe 7, RN-11, RN-33, RN-34, RN-50, RN-57), aus der Schale ausgelagert wie WissenWege.kt: die
// Ziele `EinstellungenRoute`, `StimmenRoute` und `ErinnerungRoute` und was die Seiten auslösen. Einstellungen sind Ebene 1
// (aus „Mehr“, Zurück öffnet Mehr wieder, NF6); „Stimmen ›“, „Erinnerung ›“, „Sicherung ›“ und „Über Atemkraft ›“ liegen
// darüber (Ebene 2). Stimmen kommen auch aus „Klang & Stimme“ der Stille (Zurück öffnet das Blatt wieder). Bis Scheibe 7 P3
// führen Sicherung und Über zum ehrlichen Platzhalter, Zurück dann „zu Einstellungen“. Wege nur aus dem aktiven Ziel
// ([resumed]).

/** Die ViewModel-Fabriken der Einstellungen und ihrer Unterseiten (Tests geben eigene). */
internal class EinstellungenFactories(
    val einstellungen: ViewModelProvider.Factory,
    val stimmen: ViewModelProvider.Factory,
    val erinnerung: ViewModelProvider.Factory,
)

/**
 * Die Ziele „Einstellungen“, „Stimmen“ und „Erinnerung“ im NavHost: ViewModels aus [factories], [version] für „Über
 * Atemkraft“ (aus `BuildConfig` der Schale), unten die Mini-Leiste einer laufenden Übung ([miniBar]).
 */
internal fun NavGraphBuilder.einstellungenGraph(
    nav: NavHostController,
    factories: EinstellungenFactories,
    version: String,
    miniBar: @Composable () -> Unit,
) {
    composable<EinstellungenRoute> { entry ->
        val route = entry.toRoute<EinstellungenRoute>()
        val einstellungen: EinstellungenViewModel = viewModel(factory = factories.einstellungen)
        val settingsState by einstellungen.state.collectAsStateWithLifecycle()
        EinstellungenScreen(
            state = settingsState,
            actions = remember(einstellungen, entry) { einstellungenActions(einstellungen, nav, entry) },
            fromMore = route.fromMore,
            version = version,
            miniBar = miniBar,
        )
    }
    composable<StimmenRoute> { entry ->
        val back = stimmenBackOf(entry.toRoute<StimmenRoute>().back)
        val stimmen: StimmenViewModel = viewModel(factory = factories.stimmen)
        val stimmenState by stimmen.state.collectAsStateWithLifecycle()
        StimmenScreen(
            state = stimmenState,
            actions = remember(stimmen, entry, back) {
                StimmenActions(
                    onBack = { if (entry.resumed()) nav.popBackStack() },
                    onSample = stimmen::sample,
                    // „Laden = Wählen“ nur aus „Klang & Stimme“ der Stille (RN-33b, RN-42).
                    onDownload = { id -> stimmen.download(id, select = back == StimmenBack.STILLE) },
                    onCancel = stimmen::cancel,
                    onSelect = stimmen::select,
                    onDelete = stimmen::delete,
                )
            },
            back = back,
            miniBar = miniBar,
        )
    }
    composable<ErinnerungRoute> { entry ->
        val erinnerung: ErinnerungViewModel = viewModel(factory = factories.erinnerung)
        val reminder by erinnerung.state.collectAsStateWithLifecycle()
        ErinnerungDestination(erinnerung, reminder, nav, entry, miniBar)
    }
}

/**
 * Erinnerung mit dem, was nur die Schale über Android weiß: Beim Einschalten fragt Android ab 13 einmal nach der
 * Benachrichtigung (wie 2.11); ob die App Benachrichtigungen zeigen darf, prüft die Seite bei jedem Fortsetzen (Rückkehr
 * aus den Android-Einstellungen). „Android-Einstellungen“ öffnet die Benachrichtigungen der App, sonst die App-Details;
 * gibt es keins von beiden, sagt die Seite es ([ErinnerungSystem.systemMissing]).
 */
@Composable
private fun ErinnerungDestination(
    vm: ErinnerungViewModel,
    reminder: ReminderSettings,
    nav: NavHostController,
    entry: NavBackStackEntry,
    miniBar: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(notificationsAllowed(context)) }
    var missing by rememberSaveable { mutableStateOf(false) }
    LifecycleResumeEffect(context) {
        allowed = notificationsAllowed(context)
        onPauseOrDispose { }
    }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = notificationsAllowed(context) }
    val currentAsk by rememberUpdatedState(ask)
    ErinnerungScreen(
        state = reminder,
        system = ErinnerungSystem(allowed = allowed, systemMissing = missing),
        actions = remember(vm, entry, context) {
            ErinnerungActions(
                onBack = { if (entry.resumed()) nav.popBackStack() },
                onEnabled = { on ->
                    vm.setEnabled(on)
                    if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsAllowed(context)) {
                        currentAsk.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                onMinute = vm::setMinute,
                onDay = vm::setDay,
                onSystemSettings = { missing = !openNotificationSettings(context) },
            )
        },
        miniBar = miniBar,
    )
}

/** Darf die App Benachrichtigungen zeigen (Erlaubnis ab Android 13 und Schalter in den Android-Einstellungen)? */
private fun notificationsAllowed(context: Context): Boolean = NotificationManagerCompat.from(context).areNotificationsEnabled()

/** Benachrichtigungen der App in den Android-Einstellungen, sonst die App-Details; false, wenn keins da ist. */
private fun openNotificationSettings(context: Context): Boolean {
    val notifications = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    return listOf(notifications, details).any { intent ->
        try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}

/**
 * Was die Einstellungen auslösen, an ihr ViewModel ([vm]) und den NavHost gebunden. „Vorher in eine Datei sichern“ aus
 * der Nachfrage RN-57 kommt nach dem Schließen der Schicht (`closeThen`), die Seite ist dann wieder oben.
 */
internal fun einstellungenActions(vm: EinstellungenViewModel, nav: NavHostController, entry: NavBackStackEntry): EinstellungenActions {
    fun go(route: Any) {
        if (entry.resumed()) nav.navigate(route)
    }
    return EinstellungenActions(
        onBack = { if (entry.resumed()) nav.popBackStack() },
        onForm = vm::setForm,
        onDark = vm::setDark,
        onHaptics = vm::setHaptics,
        onTone = vm::setTone,
        onVoice = vm::setVoice,
        onSoundMode = vm::setSoundMode,
        onTransition = vm::setTransition,
        onVolume = vm::setVolume,
        onHapticWave = vm::setHapticWave,
        onGongLong = vm::setGongLong,
        onPreviewTone = vm::previewTone,
        onPreviewGong = vm::previewGong,
        onStopPreview = vm::stopPreview,
        onStillnessCalm = vm::setStillnessCalm,
        onStillnessTime = vm::setStillnessTime,
        onStillnessRing = vm::setStillnessRing,
        onAutoCalm = vm::setAutoCalm,
        onShowSeconds = vm::setShowSeconds,
        onShowNext = vm::setShowNext,
        onShowProgress = vm::setShowProgress,
        onAfterglow = vm::setAfterglow,
        onSilenceAfter = vm::setSilenceAfter,
        onShowSafety = vm::setShowSafety,
        onAskFeeling = vm::setAskFeeling,
        onShowStreak = vm::setShowStreak,
        onClearLog = vm::clearLog,
        onAcknowledgeReset = vm::acknowledgeReset,
        onVoices = { go(StimmenRoute(StimmenBack.SETTINGS.name)) },
        onReminder = { go(ErinnerungRoute) },
        onBackup = { go(PlatzhalterRoute(PlaceholderTarget.BACKUP.name, back = PlaceholderBack.SETTINGS.name)) },
        onAbout = { go(PlatzhalterRoute(PlaceholderTarget.ABOUT.name, back = PlaceholderBack.SETTINGS.name)) },
    )
}
