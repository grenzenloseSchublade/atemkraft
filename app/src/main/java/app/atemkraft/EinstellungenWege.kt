package app.atemkraft

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.platform.LocalUriHandler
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
import app.atemkraft.domain.UncaughtErrors
import app.atemkraft.ui.einstellungen.EinstellungenActions
import app.atemkraft.ui.einstellungen.EinstellungenScreen
import app.atemkraft.ui.einstellungen.EinstellungenTeilScreen
import app.atemkraft.ui.einstellungen.EinstellungenViewModel
import app.atemkraft.ui.einstellungen.ErinnerungActions
import app.atemkraft.ui.einstellungen.ErinnerungScreen
import app.atemkraft.ui.einstellungen.ErinnerungSystem
import app.atemkraft.ui.einstellungen.ErinnerungViewModel
import app.atemkraft.ui.einstellungen.SicherungActions
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.einstellungen.SicherungScreen
import app.atemkraft.ui.einstellungen.SicherungViewModel
import app.atemkraft.ui.einstellungen.StimmenActions
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.StimmenScreen
import app.atemkraft.ui.einstellungen.StimmenViewModel
import app.atemkraft.ui.einstellungen.UeberActions
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.einstellungen.UeberScreen
import app.atemkraft.ui.einstellungen.einstellungenTeilOf
import app.atemkraft.ui.einstellungen.sicherungBackOf
import app.atemkraft.ui.einstellungen.stimmenBackOf
import app.atemkraft.ui.einstellungen.ueberBackOf
import java.time.LocalDate

// Wege der Einstellungen (Scheibe 7, RN-11, RN-33, RN-34, RN-35, RN-36, RN-50, RN-57), aus der Schale ausgelagert wie
// WissenWege.kt: die Ziele `EinstellungenRoute`, `EinstellungenTeilRoute`, `StimmenRoute`, `ErinnerungRoute`, `SicherungRoute` und
// `UeberRoute` und was die Seiten auslösen. Einstellungen sind Ebene 1 (aus „Mehr“, Zurück öffnet Mehr wieder, NF6); „Beim Atmen ›“,
// „In der Stille ›“ (seit 2026-12-05), „Stimmen ›“, „Erinnerung ›“, „Sicherung ›“ und „Über Atemkraft ›“ liegen darüber (Ebene 2). Stimmen kommen auch aus „Klang & Stimme“ der Stille (Zurück
// öffnet das Blatt wieder), die Sicherung auch aus Meins und dem Logbuch (AtemraumWege.kt), „Über“ auch aus „Mehr“ (Ebene 1).
// Wege nur aus dem aktiven Ziel ([resumed]).

/** Die ViewModel-Fabriken der Einstellungen und ihrer Unterseiten (Tests geben eigene). */
internal class EinstellungenFactories(
    val einstellungen: ViewModelProvider.Factory,
    val stimmen: ViewModelProvider.Factory,
    val erinnerung: ViewModelProvider.Factory,
    val sicherung: ViewModelProvider.Factory,
)

/**
 * Die Ziele „Einstellungen“, „Stimmen“, „Erinnerung“, „Sicherung“ und „Über“ im NavHost: ViewModels aus [factories],
 * [version] für „Über Atemkraft“ (aus `BuildConfig` der Schale), unten die Mini-Leiste einer laufenden Übung ([miniBar]).
 */
internal fun NavGraphBuilder.einstellungenGraph(
    nav: NavHostController,
    factories: EinstellungenFactories,
    version: String,
    miniBar: @Composable () -> Unit,
    drafts: EditorDrafts,
    onBackToSession: () -> Unit = {},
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
    composable<EinstellungenTeilRoute> { entry ->
        val teil = einstellungenTeilOf(entry.toRoute<EinstellungenTeilRoute>().teil)
        val einstellungen: EinstellungenViewModel = viewModel(factory = factories.einstellungen)
        val settingsState by einstellungen.state.collectAsStateWithLifecycle()
        EinstellungenTeilScreen(
            teil = teil,
            state = settingsState,
            actions = remember(einstellungen, entry) { einstellungenActions(einstellungen, nav, entry) },
            miniBar = miniBar,
        )
    }
    composable<StimmenRoute> { entry ->
        val back = stimmenBackOf(entry.toRoute<StimmenRoute>().back)
        val stimmen: StimmenViewModel = viewModel(factory = factories.stimmen)
        val stimmenState by stimmen.state.collectAsStateWithLifecycle()
        val actions = remember(stimmen, entry, back) {
            StimmenActions(
                // Aus der laufenden Übung (G6) führt Zurück in sie zurück: Die Seite geht, das Vollbild öffnet wieder.
                onBack = {
                    if (entry.resumed()) {
                        nav.popBackStack()
                        if (back == StimmenBack.SESSION) onBackToSession()
                    }
                },
                onSample = stimmen::sample,
                // „Laden = Wählen“ aus „Klang & Stimme“ der Stille (RN-33b, RN-42) und aus der laufenden Übung (G6).
                onDownload = { id -> stimmen.download(id, select = back == StimmenBack.STILLE || back == StimmenBack.SESSION) },
                onCancel = stimmen::cancel,
                onSelect = stimmen::select,
                onDelete = stimmen::delete,
            )
        }
        // Aus der Übung (G6): Auch die Zurück-Geste (und Predictive Back) öffnet sie wieder – wie der Pfeil „Zurück zur Übung“.
        BackHandler(enabled = back == StimmenBack.SESSION) { actions.onBack() }
        StimmenScreen(
            state = stimmenState,
            actions = actions,
            back = back,
            miniBar = miniBar,
        )
    }
    composable<ErinnerungRoute> { entry ->
        val erinnerung: ErinnerungViewModel = viewModel(factory = factories.erinnerung)
        val reminder by erinnerung.state.collectAsStateWithLifecycle()
        ErinnerungDestination(erinnerung, reminder, nav, entry, miniBar)
    }
    composable<SicherungRoute> { entry ->
        val sicherung: SicherungViewModel = viewModel(factory = factories.sicherung)
        SicherungDestination(sicherung, sicherungBackOf(entry.toRoute<SicherungRoute>().back), nav, entry, miniBar)
    }
    composable<UeberRoute> { entry ->
        val back = ueberBackOf(entry.toRoute<UeberRoute>().back)
        val lastError by UncaughtErrors.last.collectAsStateWithLifecycle()
        val uriHandler = LocalUriHandler.current
        UeberScreen(
            version = version,
            actions = remember(entry, uriHandler) {
                UeberActions(
                    onBack = { if (entry.resumed()) nav.popBackStack() },
                    // Lese-Seite: obenauf über „Über“, Zurück führt dorthin (Lese-Pfad, navigation N2).
                    onTerms = { if (entry.resumed()) nav.openReading(drafts) { BegriffeRoute(back = it.name) } },
                    // Ohne Browser wirft openUri; dann meldet die Seite es unter dem Link (MUSTER-04).
                    onOpen = { url -> runCatching { uriHandler.openUri(url) }.isSuccess },
                )
            },
            back = back,
            miniBar = miniBar,
            lastError = lastError,
        )
    }
}

/**
 * Sicherung mit dem, was nur die Schale über Android weiß: „Exportieren“ legt über die Dateiauswahl von Android eine
 * Datei `atemkraft-sicherung-<Datum>.json` an, „Importieren“ wählt eine (JSON, Text oder unbekannt: manche Dateimanager
 * melden JSON so) – das Storage Access Framework braucht keine Speicher-Berechtigung, die App behält keinen Zugriff
 * (SEC-STORE-01). Lesen, Prüfen und Schreiben macht das ViewModel ([SicherungViewModel]).
 */
@Composable
private fun SicherungDestination(
    vm: SicherungViewModel,
    back: SicherungBack,
    nav: NavHostController,
    entry: NavBackStackEntry,
    miniBar: @Composable () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(MIME_JSON)) { uri -> uri?.let { vm.exportTo(it.toString()) } }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { vm.importFrom(it.toString()) } }
    val currentCreate by rememberUpdatedState(create)
    val currentOpen by rememberUpdatedState(open)
    SicherungScreen(
        state = state,
        actions = remember(vm, entry) {
            SicherungActions(
                onBack = { if (entry.resumed()) nav.popBackStack() },
                onExport = {
                    if (entry.resumed() && !launchSafely { currentCreate.launch("atemkraft-sicherung-${LocalDate.now()}.json") }) vm.pickerMissing(export = true)
                },
                onImport = {
                    if (entry.resumed() && !launchSafely { currentOpen.launch(arrayOf(MIME_JSON, "text/plain", "application/octet-stream")) }) vm.pickerMissing(export = false)
                },
                onWithSettings = vm::setWithSettings,
                onApply = vm::confirm,
                onCancel = vm::cancel,
            )
        },
        back = back,
        miniBar = miniBar,
    )
}

/** Startet die Dateiauswahl; fehlt sie auf dem Gerät (ActivityNotFound), false statt eines Absturzes – die Seite sagt es (RN-42). */
private fun launchSafely(launch: () -> Unit): Boolean = try {
    launch()
    true
} catch (_: ActivityNotFoundException) {
    false
}

private const val MIME_JSON = "application/json"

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
        onBackup = { go(SicherungRoute(SicherungBack.SETTINGS.name)) },
        onAbout = { go(UeberRoute(UeberBack.SETTINGS.name)) },
        onPart = { go(EinstellungenTeilRoute(it.name)) },
    )
}
