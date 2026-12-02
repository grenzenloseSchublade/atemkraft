package app.atemkraft.ui.screenshots

import androidx.compose.runtime.Composable
import app.atemkraft.data.AppLinks
import app.atemkraft.ui.ablauf.MiniFlowBar
import app.atemkraft.ui.einstellungen.ExportStatus
import app.atemkraft.ui.einstellungen.ImportStatus
import app.atemkraft.ui.einstellungen.SicherungActions
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.einstellungen.SicherungPreview
import app.atemkraft.ui.einstellungen.SicherungScreen
import app.atemkraft.ui.einstellungen.SicherungUiState
import app.atemkraft.ui.einstellungen.UeberActions
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.einstellungen.UeberScreen
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Scheibe 7 P3 (Sicherung RN-35/RN-55, Über RN-36, RN-42) für die Gates des [ScreenshotHarness], mit den
 * Prototyp-Daten der Tafeln (gesichert am 1. 12., zurückgeholt 24 neu · 22 vorhanden, Datei vom anderen Handy vom 14. 11.).
 * Kein Referenzbild: Die Vorschau ändert sich bis zur Abnahme.
 */
internal object V3Sicherung {
    /** RN-35 #ok: gesichert und zurückgeholt, Einstellungen übernommen, zwei Einträge übersprungen. */
    val ok = SicherungUiState(
        exported = ExportStatus.Done("atemkraft-sicherung-2026-12-01.json"),
        imported = ImportStatus.Done(added = 24, duplicates = 22, settingsApplied = true, skipped = 2),
    )

    /** RN-35 #vorschau: die Datei vom anderen Handy, „Einstellungen ersetzen“ an. */
    val vorschau = SicherungUiState(
        preview = SicherungPreview("atemkraft-sicherung-2026-11-14.json", patterns = 4, logbook = 44, marked = 7, hasSettings = true),
        withSettings = true,
    )

    /** Eine Datei ohne Einstellungen (Version 1, nur Muster): kein Schalter, der Satz dazu. */
    val vorschauOhne = SicherungUiState(preview = SicherungPreview(null, patterns = 3, logbook = 0, marked = 0, hasSettings = false))

    /** RN-35 #fehler und RN-42: keine Sicherung, Schreibfehler beim Exportieren. */
    val fehler = SicherungUiState(exported = ExportStatus.Failed, imported = ImportStatus.NotBackup)

    /** RN-42: die übrigen Fehler und Hinweise – zu groß; nichts übernehmbar; gekürzt gelesen. */
    val zuGross = SicherungUiState(imported = ImportStatus.TooLarge)
    val nichts = SicherungUiState(exported = ExportStatus.Done(null), imported = ImportStatus.Nothing)

    /** RN-42: keine Dateiauswahl auf dem Gerät (Exportieren) und eine Datei nur mit Einstellungen, die bleiben sollten. */
    val ohneAuswahl = SicherungUiState(exported = ExportStatus.NoPicker, imported = ImportStatus.SettingsKept)

    val gekuerzt = SicherungUiState(imported = ImportStatus.Done(added = 500, duplicates = 0, settingsApplied = false, patternsCut = true, logCut = true))

    val actions = SicherungActions(onBack = {}, onExport = {}, onImport = {}, onWithSettings = {}, onApply = {}, onCancel = {})

    val ueberActions = UeberActions(onBack = {}, onTerms = {}, onOpen = { true })

    /** RN-42 „Über, nach einem Fehler“: Art des Fehlers wie `UncaughtErrors.last`. */
    const val LAST_ERROR = "SQLiteFullException"
}

/** Sicherung (RN-35) im Zustand [state]; [back] wie Zurück heißt, mit [transferOpen] „Beim Handywechsel?“ offen, mit [running] die Mini-Leiste. */
@Composable
internal fun V3SicherungScene(
    state: SicherungUiState = SicherungUiState(),
    back: SicherungBack = SicherungBack.SETTINGS,
    transferOpen: Boolean = false,
    running: Boolean = false,
) {
    AtemraumTheme {
        SicherungScreen(
            state = state,
            actions = V3Sicherung.actions,
            back = back,
            miniBar = { if (running) MiniFlowBar(V3Raum.breathing, { V3Raum.inhale }, onOpen = {}, onTogglePause = {}, onStop = {}) },
            transferOpenInitially = transferOpen,
        )
    }
}

/** Über (RN-36); [licenses] klappt die Lizenzen auf, [lastError] und [failedLink] zeigen die Fehlerzeilen RN-42. */
@Composable
internal fun V3UeberScene(
    back: UeberBack = UeberBack.SETTINGS,
    licenses: Boolean = false,
    lastError: String? = null,
    failedLink: String? = null,
) {
    AtemraumTheme {
        UeberScreen(
            version = "3.0.0",
            actions = V3Sicherung.ueberActions,
            back = back,
            miniBar = {},
            lastError = lastError,
            licensesOpenInitially = licenses,
            failedLinkInitially = failedLink,
        )
    }
}

/** RN-42: kein Browser für den Quellcode. */
internal val V3_FAILED_SOURCE: String = AppLinks.SOURCE
