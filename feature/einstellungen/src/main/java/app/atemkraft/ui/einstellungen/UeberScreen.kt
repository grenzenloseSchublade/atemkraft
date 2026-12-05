package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.AppLinks
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.ThirdParty
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/** Woher „Über“ kam und wie Zurück heißt: aus den Einstellungen oder aus „Mehr“ (dann öffnet Zurück Mehr wieder, NF6). */
enum class UeberBack { SETTINGS, MORE }

/** Name eines [UeberBack] aus einer Route; unbekannt = Einstellungen (CODE-05). */
fun ueberBackOf(name: String?): UeberBack = UeberBack.entries.firstOrNull { it.name == name } ?: UeberBack.SETTINGS

/**
 * Was „Über“ auslöst: [onTerms] „Begriffe“ (eine Lese-Seite obenauf), [onOpen] öffnet eine Adresse aus [AppLinks] im
 * Browser und sagt, ob es ging (false: kein Browser). Die Wege gehören der Schale.
 */
@Immutable
class UeberActions(
    val onBack: () -> Unit,
    val onTerms: () -> Unit,
    val onOpen: (String) -> Boolean,
)

/**
 * Über (RN-36, Seitentyp Lesen): „Atemkraft“, die Version ([version], aus `BuildConfig` der Schale) mit der Herkunft, die
 * Beschreibung (Zahl der Übungen aus dem Katalog), „Gesundheit und Haftung“ mit dem vollen Gesundheitshinweis, dem Satz zu
 * Herkunft und Stand der Texte (E13: eine Person, nicht fachlich geprüft, die App nicht in Studien untersucht), der Haftung
 * und „Begriffe“; Quellcode und Datenschutzerklärung öffnen im Browser, „Lizenzen“ klappt auf: die Bausteine aus
 * [ThirdParty] (mit der Schrift Atkinson Hyperlegible, OFL-1.1), der eSpeak-Satz, die Stimmen aus dem Katalog und die
 * vollständige Liste. Ohne Browser steht „Kein Browser gefunden …“ unter genau dem angetippten Link (RN-42). [lastError]: Art
 * eines abgefangenen Hintergrundfehlers (`UncaughtErrors.last`); dann steht oben die Warnzeile RN-42. [back] nennt Zurück.
 * [licensesOpenInitially] klappt die Lizenzen auf, [failedLinkInitially] zeigt „Kein Browser“ an diesem Link (Szenen).
 */
@Composable
fun UeberScreen(
    version: String,
    actions: UeberActions,
    back: UeberBack,
    miniBar: @Composable () -> Unit,
    lastError: String? = null,
    licensesOpenInitially: Boolean = false,
    failedLinkInitially: String? = null,
) {
    var licensesOpen by rememberSaveable { mutableStateOf(licensesOpenInitially) }
    var liabilityOpen by rememberSaveable { mutableStateOf(false) }
    var failed by rememberSaveable { mutableStateOf(failedLinkInitially) }
    val open: (String) -> Unit = { url -> failed = if (actions.onOpen(url)) null else url }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.ueber_title),
            onBack = actions.onBack,
            backDescription = stringResource(if (back == UeberBack.MORE) R.string.ueber_back_more else R.string.ueber_back_settings),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()) {
                lastError?.let {
                    // Laiensprache statt Klassenname (MUSTER-04): „Speicher voll“ erkennbar, sonst „ein Vorgang“.
                    CautionLine(
                        stringResource(if (it.contains(FULL_STORAGE)) R.string.ueber_last_error_full else R.string.ueber_last_error),
                        modifier = Modifier.padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row),
                    )
                }
                Brand(version)
                // Ohne Fläche wie jede Gruppe (Entscheid 2026-12-05: Gruppen über Abstand und Kopf); der Wortlaut bleibt ganz.
                SectionHeader(stringResource(R.string.ueber_health_title))
                Column(
                    Modifier.padding(horizontal = AtemSpace.TextEdge),
                    verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                ) {
                    Text(stringResource(R.string.ueber_health), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
                    // Wer die Texte zusammenstellt, Stand, nicht geprüft (E13): sichtbar, nicht hinter „Haftung und Quellen“.
                    Hint(stringResource(R.string.ueber_authorship))
                    // Haftung und Quellen eine Ebene tiefer (Entscheid 3: „Mehr/Über ohne Textwände“); der Hinweis zur Gesundheit bleibt.
                    Disclosure(stringResource(R.string.ueber_liability_title), expanded = liabilityOpen, onExpandedChange = { liabilityOpen = it })
                    DisclosureBody(liabilityOpen) { Hint(stringResource(R.string.ueber_liability) + " " + stringResource(R.string.ueber_sources)) }
                    TextLink(stringResource(R.string.ueber_terms), onClick = actions.onTerms)
                }
                SectionHeader(stringResource(R.string.ueber_links))
                LinkBand(
                    divider = false,
                    title = stringResource(R.string.ueber_source),
                    meta = breakAfterSlashes(AppLinks.SOURCE.substringAfter(SCHEME_END)),
                    failed = failed == AppLinks.SOURCE,
                    onClick = { open(AppLinks.SOURCE) },
                )
                LinkBand(
                    title = stringResource(R.string.ueber_privacy),
                    meta = stringResource(R.string.ueber_privacy_meta),
                    failed = failed == AppLinks.PRIVACY,
                    onClick = { open(AppLinks.PRIVACY) },
                )
                Band {
                    Disclosure(
                        title = stringResource(R.string.ueber_licenses),
                        meta = stringResource(R.string.ueber_licenses_meta),
                        expanded = licensesOpen,
                        onExpandedChange = { licensesOpen = it },
                    )
                    DisclosureBody(licensesOpen) { Licenses(failed = failed == AppLinks.LICENSES, onOpen = { open(AppLinks.LICENSES) }) }
                }
            }
        }
        miniBar()
    }
}

/** „Atemkraft“, Version mit Herkunft und die Beschreibung (Tafel `.ub-marke`). */
@Composable
private fun Brand(version: String) {
    Column(
        Modifier.padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, top = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        Text(
            stringResource(R.string.ueber_name),
            style = MaterialTheme.typography.headlineSmall,
            color = AtemColors.Text,
            modifier = Modifier.semantics { heading() },
        )
        DotText(stringResource(R.string.ueber_version, version), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        // Zahl aus dem Katalog: Eine neue Übung zählt mit, ohne dass der Text veraltet.
        val count = BuiltInExercises.all.size
        // Ein Satz, leise wie eine Meta (14 sp): Die Seite liest sich von der Marke zum Gesundheitshinweis, keine Textwand davor.
        Text(
            pluralStringResource(R.plurals.ueber_body, count, count),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.padding(top = AtemSpace.Inner),
        )
    }
}

/**
 * Verweis, der im Browser öffnet (Tafel `a.rn-band-a.ub-a`): ganze Zeile mit Titel, Unterzeile und dem Zeichen „öffnet im
 * Browser“, mit [divider] die Linie zur Zeile darüber; ging das nicht ([failed]), steht darunter „Kein Browser gefunden …“
 * (eine Ansage).
 */
@Composable
private fun LinkBand(title: String, meta: String, failed: Boolean, onClick: () -> Unit, divider: Boolean = true) {
    ListRow(
        divider = divider,
        title = title,
        meta = meta,
        onClick = onClick,
        onClickLabel = stringResource(R.string.ueber_open_link),
        trailing = AtemIcons.External,
    )
    if (failed) NoBrowser()
}

@Composable
private fun NoBrowser() {
    CautionLine(
        stringResource(R.string.ueber_no_browser),
        modifier = Modifier
            .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/**
 * Inhalt von „Lizenzen“: „In der App“ mit den Bausteinen aus [ThirdParty] (Name, darunter Lizenz · Rechteinhaber), der
 * eSpeak-Satz, „Stimmen“ aus dem Katalog („nur nicht kommerziell“ dazu, wo es gilt) und ihr Satz, zuletzt die vollständige
 * Liste im Browser ([onOpen]; [failed]: kein Browser).
 */
@Composable
private fun Licenses(failed: Boolean, onOpen: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        Label(stringResource(R.string.ueber_licenses_app))
        ThirdParty.components.forEach { LicenseEntry(it.name, it.license, it.holder) }
        Hint(stringResource(R.string.ueber_licenses_gpl))
        Label(stringResource(R.string.ueber_licenses_voices))
        VoiceCatalog.all.forEach { spec ->
            val license = if (spec.nonCommercialOnly) stringResource(R.string.ueber_license_nc, spec.license) else spec.license
            LicenseEntry(spec.displayName, license, spec.rightsHolder)
        }
        Hint(stringResource(R.string.ueber_licenses_voices_note))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AtemDimens.MinTouchTarget)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.ueber_open_link), onClick = onOpen),
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.ueber_licenses_link), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, modifier = Modifier.weight(1f))
            LeadingIcon(AtemIcons.External, MaterialTheme.typography.bodyLarge, AtemColors.Text3) // dekorativ: „im Browser öffnen“ sagt die Zeile
        }
        if (failed) {
            CautionLine(stringResource(R.string.ueber_no_browser), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}

/** Zwischenüberschrift der Lizenzen („In der App“, „Stimmen“). */
@Composable
private fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = AtemColors.Text,
        modifier = Modifier.padding(top = AtemSpace.Inner).semantics { heading() },
    )
}

/** Ein Baustein: Name, darunter Lizenz · Rechteinhaber. */
@Composable
private fun LicenseEntry(name: String, license: String, holder: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(name, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
        DotText(stringResource(R.string.ueber_license_line, license, holder), style = MaterialTheme.typography.bodySmall, color = AtemColors.Text2)
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
}

/**
 * Adresse, die nur nach einem „/“ umbrechen darf: Ein Leerzeichen ohne Breite hinter jedem „/“ erlaubt dort den Umbruch,
 * Wörter wie „grenzenloseSchublade“ bleiben ganz (LAYOUT-03, wie 2.11).
 */
private fun breakAfterSlashes(address: String): String = address.replace(SLASH, SLASH + ZWSP)

private const val ZWSP = "​"
private const val SLASH = "/"

/** Ende des Schemas („https://“): Gezeigt wird die Adresse ohne es. */
private const val SCHEME_END = "://"

/** Teil des Klassennamens bei vollem Speicher (`SQLiteFullException`). */
private const val FULL_STORAGE = "Full"
