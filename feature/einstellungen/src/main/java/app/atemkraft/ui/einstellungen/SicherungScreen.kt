package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import app.atemkraft.data.PatternBackup
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BandHeader
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.SwitchRow
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/** Woher „Sicherung“ kam und wie Zurück heißt (RN-55, RN-55b, RN-55c): Einstellungen, Meins oder Logbuch. */
enum class SicherungBack { SETTINGS, MINE, LOG }

/** Name eines [SicherungBack] aus einer Route; unbekannt = Einstellungen (CODE-05). */
fun sicherungBackOf(name: String?): SicherungBack = SicherungBack.entries.firstOrNull { it.name == name } ?: SicherungBack.SETTINGS

/**
 * Was die Seite „Sicherung“ auslöst. [onExport] und [onImport] gehören der Schale: Sie öffnen die Dateiauswahl von Android
 * (Storage Access Framework, ohne Speicher-Berechtigung) und reichen die gewählte Datei ans ViewModel.
 */
@Immutable
class SicherungActions(
    val onBack: () -> Unit,
    val onExport: () -> Unit,
    val onImport: () -> Unit,
    val onWithSettings: (Boolean) -> Unit,
    val onApply: () -> Unit,
    val onCancel: () -> Unit,
)

/**
 * Sicherung (RN-35, Ebene 2 aus den Einstellungen und „Logbuch leeren?“, aus Meins; aus dem Logbuch obenauf, RN-55c): oben
 * der Satz, dass alles auf dem Gerät bleibt (kein Konto, keine Cloud, kein Auto-Backup). „In eine Datei sichern“ mit
 * „Exportieren“, „Aus einer Datei zurückholen“ mit „Importieren“; Ergebnis oder Fehler stehen je als eine Zeile mit Zeichen
 * und Wort unter ihrem Knopf (eine Ansage, RN-42). „Beim Handywechsel?“ klappt auf. Eine gelesene Datei zeigt das Blatt
 * „In der Datei“; erst „Übernehmen“ schreibt. [back] nennt Zurück; unten die Mini-Leiste einer laufenden Übung.
 * [transferOpenInitially] klappt „Beim Handywechsel?“ auf (Szenen).
 */
@Composable
fun SicherungScreen(
    state: SicherungUiState,
    actions: SicherungActions,
    back: SicherungBack,
    miniBar: @Composable () -> Unit,
    transferOpenInitially: Boolean = false,
) {
    var transferOpen by rememberSaveable { mutableStateOf(transferOpenInitially) }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.sicherung_title),
            onBack = actions.onBack,
            backDescription = stringResource(
                when (back) {
                    SicherungBack.SETTINGS -> R.string.sicherung_back_settings
                    SicherungBack.MINE -> R.string.sicherung_back_mine
                    SicherungBack.LOG -> R.string.sicherung_back_log
                },
            ),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()) {
                Intro()
                Band {
                    BandHeader(stringResource(R.string.sicherung_export_title))
                    Hint(stringResource(R.string.sicherung_export_text))
                    // Die eine Glut-Fläche: „Exportieren“, solange das Blatt nicht „Übernehmen“ zeigt (RN-35 #vorschau).
                    if (state.preview == null) {
                        PrimaryButton(stringResource(R.string.sicherung_export), onClick = actions.onExport, icon = AtemIcons.Upload, enabled = !state.working)
                    } else {
                        SecondaryButton(stringResource(R.string.sicherung_export), onClick = actions.onExport, icon = AtemIcons.Upload, enabled = !state.working)
                    }
                    state.exported?.let { ExportLine(it) }
                }
                Band {
                    BandHeader(stringResource(R.string.sicherung_import_title))
                    Hint(stringResource(R.string.sicherung_import_text))
                    SecondaryButton(stringResource(R.string.sicherung_import), onClick = actions.onImport, icon = AtemIcons.Download, enabled = !state.working)
                    state.imported?.let { ImportLine(it) }
                }
                Band {
                    Disclosure(
                        title = stringResource(R.string.sicherung_transfer),
                        expanded = transferOpen,
                        onExpandedChange = { transferOpen = it },
                    )
                    DisclosureBody(transferOpen) { Hint(stringResource(R.string.sicherung_transfer_text)) }
                }
            }
        }
        miniBar()
    }
    state.preview?.let { preview ->
        PreviewSheet(preview, state.withSettings, actions)
    }
}

/** „Alles bleibt auf deinem Gerät …“ mit dem Schloss davor (Tafel `.sg-intro`). */
@Composable
private fun Intro() {
    Row(
        Modifier.padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
    ) {
        LeadingIcon(AtemIcons.Device, MaterialTheme.typography.bodyMedium, AtemColors.Text3) // dekorativ: der Satz sagt es
        Text(stringResource(R.string.sicherung_intro), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/** Ergebnis von „Exportieren“: „Gesichert“ mit Haken und dem Namen der Datei, oder der Fehler (RN-42). */
@Composable
private fun ExportLine(status: ExportStatus) {
    when (status) {
        is ExportStatus.Done -> DoneLine(stringResource(R.string.sicherung_export_done), status.fileName, emptyList())
        ExportStatus.Failed -> ErrorLine(stringResource(R.string.sicherung_error_io))
        ExportStatus.NoPicker -> ErrorLine(stringResource(R.string.sicherung_error_no_picker))
    }
}

/** Ergebnis von „Importieren“: „24 neu · 22 vorhanden“ mit Haken und was dazu zu sagen ist, oder einer der Fehler (RN-42). */
@Composable
private fun ImportLine(status: ImportStatus) {
    when (status) {
        is ImportStatus.Done -> {
            val lines = buildList {
                add(stringResource(R.string.sicherung_import_merged) + if (status.settingsApplied) " " + stringResource(R.string.sicherung_import_settings_done) else "")
                if (status.skipped > 0) add(pluralStringResource(R.plurals.sicherung_import_skipped, status.skipped, status.skipped))
                if (status.patternsCut) add(pluralStringResource(R.plurals.sicherung_import_patterns_cut, PatternBackup.MAX_PATTERNS, PatternBackup.MAX_PATTERNS))
                if (status.logCut) add(pluralStringResource(R.plurals.sicherung_import_log_cut, PatternBackup.MAX_LOG_ENTRIES, PatternBackup.MAX_LOG_ENTRIES))
            }
            DoneLine(
                title = pluralStringResource(R.plurals.sicherung_import_done, status.added, status.added, status.duplicates),
                fileName = null,
                lines = lines,
                titleSpoken = pluralStringResource(R.plurals.sicherung_import_done_spoken, status.added, status.added, status.duplicates),
            )
        }

        ImportStatus.NotBackup -> ErrorLine(stringResource(R.string.sicherung_error_not_backup))

        ImportStatus.TooLarge -> ErrorLine(stringResource(R.string.sicherung_error_too_large))

        ImportStatus.Nothing -> ErrorLine(stringResource(R.string.sicherung_error_nothing))

        ImportStatus.SettingsKept -> NoteLine(stringResource(R.string.sicherung_import_settings_kept))

        ImportStatus.Failed -> ErrorLine(stringResource(R.string.sicherung_error_io))

        ImportStatus.NoPicker -> ErrorLine(stringResource(R.string.sicherung_error_no_picker))
    }
}

/**
 * Gelungen (Tafel `.sg-ok`, role status): Haken und [title] (`bodyLarge`, Regular) in [AtemColors.Text], darunter der Name der Datei mit Zeichen
 * und [lines] in [AtemColors.Text2]. Eine Ansage, wenn die Zeile erscheint; [titleSpoken] ohne „·“ (A11Y-06).
 */
@Composable
private fun DoneLine(title: String, fileName: String?, lines: List<String>, titleSpoken: String = title) {
    val spoken = (listOf(titleSpoken) + listOfNotNull(fileName) + lines).joinToString(", ")
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = spoken
            liveRegion = LiveRegionMode.Polite
        },
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        // Regular: ein Ergebnis, kein Kopf (Entscheid 2026-12-05: fett nur Kopf, Zeilentitel, Hauptaktion).
        val titleStyle = MaterialTheme.typography.bodyLarge
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            LeadingIcon(AtemIcons.Done, titleStyle, AtemColors.Text) // dekorativ: das Wort sagt es
            DotText(title, style = titleStyle, color = AtemColors.Text)
        }
        fileName?.let { FileName(it) }
        lines.forEach { Hint(it) }
    }
}

/** Weder Erfolg noch Fehler (nichts übernommen): ein Satz in [AtemColors.Text], eine Ansage, wenn er erscheint. */
@Composable
private fun NoteLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Fehler (Tafel `.sg-fehler`, RN-42): Warnzeichen und ganzer Satz in der Warnfarbe; eine Ansage, wenn er erscheint. */
@Composable
private fun ErrorLine(text: String) {
    CautionLine(text, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

/** Name einer Datei mit dem Blatt davor (Tafel `.sg-datei`); bricht nur nach einem „-“ um. */
@Composable
private fun FileName(name: String) {
    val style = MaterialTheme.typography.bodyMedium
    Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        LeadingIcon(AtemIcons.File, style, AtemColors.Text3) // dekorativ: der Name sagt es
        Text(breakAfterHyphens(name), style = style, color = AtemColors.Text2)
    }
}

/**
 * Ein Dateiname darf nach jedem „-“ umbrechen („atemkraft-sicherung-2026-12-01.json“): Vor Ziffern bricht Android dort
 * sonst nicht, und der Name bräche mitten in der Jahreszahl (LAYOUT-03). Das Leerzeichen ohne Breite liest TalkBack nicht.
 */
private fun breakAfterHyphens(name: String): String = name.replace("-", "-\u200B")

/** Zeichen vor einem Text in [style], mittig auf dessen erster Zeile. */
@Composable
internal fun LeadingIcon(icon: ImageVector, style: TextStyle, tint: Color) {
    val line = with(LocalDensity.current) { style.lineHeight.toDp() }
    Box(Modifier.size(AtemDimens.IconInButton, line), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: den Namen trägt der Text daneben
    }
}

/**
 * Blatt „In der Datei“ (RN-35 #vorschau): Name der Datei, was darin steht (eigene Muster, Logbuch-Einträge, Markierungen) und
 * dass es zusammengeführt wird; darunter „Einstellungen und Anpassungen“ mit dem Schalter „Einstellungen ersetzen“ (ab Werk
 * aus wie 2.11) oder, ohne Einstellungen in der Datei, dem Satz dazu; dann „Abbrechen“ und „Übernehmen“. Schließen (✕, Griff,
 * Zurück) heißt Abbrechen: Geschrieben wird erst mit „Übernehmen“.
 */
@Composable
private fun PreviewSheet(preview: SicherungPreview, withSettings: Boolean, actions: SicherungActions) {
    // Übernehmen schließt das Blatt erst sichtbar; das Schließen darf dabei nicht als Abbrechen zählen.
    var applying by remember { mutableStateOf(false) }
    AtemSheet(title = stringResource(R.string.sicherung_preview_title), onDismiss = { if (!applying) actions.onCancel() }) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            preview.fileName?.let { FileName(it) }
            Column {
                CountRow(stringResource(R.string.sicherung_preview_patterns), preview.patterns.toString())
                CountRow(stringResource(R.string.sicherung_preview_log), preview.logbook.toString())
                CountRow(stringResource(R.string.sicherung_preview_marked), preview.marked.toString())
            }
            Hint(stringResource(R.string.sicherung_preview_merge))
            SectionHeader(stringResource(R.string.sicherung_preview_settings))
            if (preview.hasSettings) {
                SwitchRow(
                    title = stringResource(R.string.sicherung_replace),
                    meta = stringResource(R.string.sicherung_replace_meta),
                    checked = withSettings,
                    onCheckedChange = actions.onWithSettings,
                )
            } else {
                Hint(stringResource(R.string.sicherung_preview_without))
            }
            EvenRow(slots = 2, modifier = Modifier.padding(top = AtemSpace.Inner)) {
                SecondaryButton(stringResource(R.string.einst_cancel), onClick = { sheet.closeThen {} })
                PrimaryButton(
                    stringResource(R.string.sicherung_apply),
                    onClick = {
                        applying = true
                        sheet.closeThen(actions.onApply)
                    },
                )
            }
        }
    }
}

/**
 * Eine Zeile der Vorschau (Tafel `.sg-zahlen li`): Wort links, Zahl rechts; passt beides nicht in eine Zeile (große Schrift),
 * steht die Zahl darunter. Gesprochen „Eigene Muster: 4“.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountRow(label: String, value: String) {
    val spoken = stringResource(R.string.sicherung_preview_row_spoken, label, value)
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AtemSpace.Tight)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
        // Der Abstand hängt an der Zahl: Bricht das Wort um, reicht es bis zur Kante (ANATOMIE).
        Text(value, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, modifier = Modifier.padding(start = AtemSpace.Row))
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}
