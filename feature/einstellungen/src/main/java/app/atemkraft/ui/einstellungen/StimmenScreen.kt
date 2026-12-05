package app.atemkraft.ui.einstellungen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import app.atemkraft.cue.tts.VoiceDownloadState
import app.atemkraft.cue.tts.VoiceFailure
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.domain.VoiceGender
import app.atemkraft.domain.VoiceQuality
import app.atemkraft.domain.VoiceSpec
import app.atemkraft.feature.einstellungen.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.InlineConfirm
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.RadioPill
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.topLine
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Woher „Stimmen“ kam: aus den Einstellungen, aus „Klang & Stimme“ der Stille (RN-33b, „Laden = Wählen“) oder aus der
 * laufenden Übung (Wort-Schalter „Stimme“, G6: auch dort „Laden = Wählen“; Zurück öffnet die Übung wieder).
 */
enum class StimmenBack { SETTINGS, STILLE, SESSION }

/** Name eines [StimmenBack] aus einer Route; unbekannt = Einstellungen (CODE-05). */
fun stimmenBackOf(name: String?): StimmenBack = StimmenBack.entries.firstOrNull { it.name == name } ?: StimmenBack.SETTINGS

/** Was die Seite „Stimmen“ auslöst; [onDownload] bekommt mit, ob nach dem Laden gewählt wird (aus der Stille). */
@Immutable
class StimmenActions(
    val onBack: () -> Unit,
    val onSample: (VoiceSpec) -> Unit,
    val onDownload: (String) -> Unit,
    val onCancel: (String) -> Unit,
    val onSelect: (String?) -> Unit,
    val onDelete: (String) -> Unit,
)

/**
 * Stimmen (RN-33, aus „Klang & Stimme“ RN-33b): oben der Satz „Erst anhören, dann laden und wählen …“ und – vor dem ersten
 * „Laden“ – woher die Stimmen kommen (die einzige Netzverbindung, SEC-NET-02) samt den Namen „nur nicht kommerziell“ aus
 * dem Katalog. Darunter die Einzelwahl „Welche Stimme spricht“: „Stimme des Geräts“ und die Stimmen des Katalogs, je mit
 * Hörprobe, Geschlecht · Qualität · Größe, Marke „nur nicht kommerziell“ und der Aktion ihres Zustands (Laden, vorbereiten,
 * Fortschritt mit Abbrechen, entpacken, Wählen/gewählt, Löschen erst nach Nachfrage). Kein Häkchen: „gewählt“ steht als
 * Wort. [back] nennt Zurück; unten die Mini-Leiste einer laufenden Übung.
 */
@Composable
fun StimmenScreen(
    state: StimmenUiState,
    actions: StimmenActions,
    back: StimmenBack,
    miniBar: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.stimmen_title),
            onBack = actions.onBack,
            backDescription = stringResource(
                when (back) {
                    StimmenBack.STILLE -> R.string.stimmen_back_stille
                    StimmenBack.SESSION -> R.string.stimmen_back_session
                    StimmenBack.SETTINGS -> R.string.stimmen_back_settings
                },
            ),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()) {
                Intro()
                val group = stringResource(R.string.stimmen_group)
                Column(Modifier.selectableGroup().semantics { contentDescription = group }) {
                    DeviceVoice(chosen = state.chosenId == null, speechAvailable = state.speechAvailable, onSelect = { actions.onSelect(null) })
                    VoiceCatalog.all.forEach { spec ->
                        // key: Die Nachfrage vor dem Löschen gehört zur Stimme, nicht zur Position.
                        key(spec.id) {
                            VoiceItem(spec, state.stateOf(spec.id), chosen = state.chosenId == spec.id, actions = actions)
                        }
                    }
                }
            }
        }
        miniBar()
    }
}

/** Satz oben und der Netz-Satz mit Zeichen (Tafel `.st-intro`, `.st-netz`). */
@Composable
private fun Intro() {
    Column(
        Modifier.padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        Text(stringResource(R.string.stimmen_intro), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        val nc = VoiceCatalog.all.filter { it.nonCommercialOnly }.map { it.displayName }
        val net = stringResource(R.string.stimmen_net)
        val text = if (nc.isEmpty()) net else net + " " + stringResource(R.string.stimmen_net_nc, joinNames(nc, stringResource(R.string.stimmen_and)))
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
            Icon(AtemIcons.Download, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: der Satz sagt es
            Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
}

/** „Miro und Dii“, „A, B und C“. */
internal fun joinNames(names: List<String>, and: String): String = when (names.size) {
    0 -> ""
    1 -> names.single()
    else -> names.dropLast(1).joinToString(", ") + " $and " + names.last()
}

/**
 * „Stimme des Geräts“: die Sprachausgabe von Android, nichts zu laden; gewählt, solange keine geladene Stimme gewählt ist.
 * Ohne deutsche Sprachausgabe steht der Satz RN-42 darunter; die Wahl bleibt möglich. Eine Hörprobe hat sie nicht (es
 * gibt keinen Clip; die Stimme klingt je Gerät anders), der Platz des Knopfs bleibt frei, damit die Namen fluchten.
 */
@Composable
private fun DeviceVoice(chosen: Boolean, speechAvailable: Boolean, onSelect: () -> Unit) {
    val name = stringResource(R.string.stimmen_device)
    VoiceFrame(
        name = name,
        lead = { Spacer(Modifier.width(AtemDimens.MinTouchTarget)) },
        trailing = { RadioPill(selected = chosen, onSelect = onSelect, name = name) },
    ) {
        DotText(stringResource(R.string.stimmen_device_meta), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        if (!speechAvailable) Text(stringResource(R.string.stimmen_device_none), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/**
 * Eine Stimme des Katalogs. Zeile 1: Hörprobe, Name, rechts die Aktion des Zustands. Darunter die Merkmale als eine Ansage
 * je Wechsel (Live-Region mit dem Zustand ohne Prozent, kein Ticker), dann Fortschritt bzw. Fehler. Löschen fragt in der
 * Zeile nach ([InlineConfirm], zweistufig wie 2.11; eine Stimme neu zu laden kostet bis zu 110 MB).
 */
@Composable
private fun VoiceItem(spec: VoiceSpec, state: VoiceDownloadState, chosen: Boolean, actions: StimmenActions) {
    var askDelete by rememberSaveable { mutableStateOf(false) }
    val name = spec.displayName
    // A11Y-07: Laden, Abbrechen und Löschen lassen ihren Knopf verschwinden. Der Fokus folgt an dieselbe Stelle (die Aktion
    // des neuen Zustands), sobald der Zustand wechselt – nur nach einem Tipp hier, nie von selbst (etwa am Ende des Ladens).
    val trailingMove = rememberFocusMove()
    val deleteMove = rememberFocusMove()
    var followState by remember { mutableStateOf(false) }
    LaunchedEffect(state::class) {
        if (followState) {
            followState = false
            trailingMove.request()
        }
    }
    VoiceFrame(
        name = name,
        lead = { AtemIconButton(AtemIcons.Play, stringResource(R.string.stimmen_sample, name), onClick = { actions.onSample(spec) }) },
        trailingFocus = trailingMove,
        trailing = {
            when (state) {
                is VoiceDownloadState.Downloading ->
                    AtemIconButton(
                        AtemIcons.Close,
                        stringResource(R.string.stimmen_cancel, name),
                        onClick = {
                            followState = true
                            actions.onCancel(spec.id)
                        },
                    )

                VoiceDownloadState.Downloaded -> {
                    RadioPill(selected = chosen, onSelect = { actions.onSelect(spec.id) }, name = name)
                    AtemIconButton(
                        AtemIcons.Delete,
                        stringResource(R.string.stimmen_delete, name),
                        onClick = { askDelete = !askDelete },
                        modifier = Modifier.focusMoveTarget(deleteMove),
                    )
                }

                else -> AtemIconButton(
                    AtemIcons.Download,
                    stringResource(R.string.stimmen_load, name, spec.approxMb),
                    onClick = {
                        followState = true
                        actions.onDownload(spec.id)
                    },
                    tint = AtemColors.Text,
                )
            }
        },
    ) {
        VoiceMeta(spec, state)
        when (state) {
            is VoiceDownloadState.Downloading -> Progress(spec, state)

            // Der Satz steht schon in der Ansage der Merkmale: hier nur zu sehen.
            is VoiceDownloadState.Failed -> CautionLine(failureText(state.reason), modifier = Modifier.semantics { hideFromAccessibility() })

            else -> Unit
        }
    }
    if (askDelete && state == VoiceDownloadState.Downloaded) {
        InlineConfirm(
            question = stringResource(R.string.stimmen_delete_ask, name),
            detail = stringResource(R.string.stimmen_delete_detail, spec.approxMb),
            keepText = stringResource(R.string.stimmen_keep),
            confirmText = stringResource(R.string.stimmen_delete_confirm),
            onKeep = {
                askDelete = false
                deleteMove.request()
            },
            onConfirm = {
                askDelete = false
                followState = true
                actions.onDelete(spec.id)
            },
            confirmSpoken = stringResource(R.string.stimmen_delete, name),
        )
    }
}

/**
 * Rahmen einer Zeile (Tafel `.st-st`): Linie oben, Zeile 1 mit [lead] (Hörprobe, 48 dp), dem Namen `titleMedium` und
 * rechts [trailing]; die Aktionen stehen auf der ersten Zeile des Namens (bricht er bei großer Schrift um, bleiben sie
 * oben). Darunter [content], eingerückt unter den Namen. [trailingFocus] macht die Aktionen zum Fokus-Ziel (nach einem
 * Zustandswechsel: das erste Bedienelement dort).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceFrame(
    name: String,
    lead: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
    trailingFocus: FocusMove? = null,
    content: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .topLine()
            .padding(start = AtemSpace.Inner, end = AtemSpace.Row, top = AtemSpace.Tight, bottom = AtemSpace.Row),
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
            lead()
            // Passen Name und Aktionen nicht nebeneinander (große Schrift), rücken die Aktionen unter den Name – kein Wort bricht.
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.heightIn(min = AtemDimens.MinTouchTarget), contentAlignment = Alignment.CenterStart) {
                    Text(name, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
                }
                Row(
                    modifier = trailingFocus?.let { Modifier.focusMoveTarget(it) } ?: Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
                ) { trailing() }
            }
        }
        Column(
            // Einzug bündig zum Wort neben dem 48-dp-Knopf der Zeile, kein Abstand zwischen Gruppen.
            Modifier.padding(start = AtemDimens.MinTouchTarget + AtemSpace.Tight), // Abweichung LAYOUT-09: Einzug
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        ) { content() }
    }
}

/**
 * Merkmale „männlich · Studio · ca. 64 MB“ und – davor – die Marke „nur nicht kommerziell“ (SEC-LEGAL-03, vor dem Laden
 * sichtbar). Ein Fokus-Stopp, der zugleich die Ansage des Zustands trägt: „…, lädt“, „…, geladen“, „…, kein Netz – …“.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceMeta(spec: VoiceSpec, state: VoiceDownloadState) {
    val gender = stringResource(if (spec.gender == VoiceGender.MALE) R.string.stimmen_male else R.string.stimmen_female)
    val quality = stringResource(
        when (spec.quality) {
            VoiceQuality.STUDIO_CLEAR -> R.string.stimmen_studio_clear
            VoiceQuality.STUDIO -> R.string.stimmen_studio
            VoiceQuality.SIMPLE -> R.string.stimmen_simple
            VoiceQuality.SIMPLE_COMPACT -> R.string.stimmen_simple_compact
        },
    )
    val nc = stringResource(R.string.stimmen_nc)
    val meta = listOf(gender, quality, stringResource(R.string.stimmen_size, spec.approxMb)).joinToString(DOT_SEPARATOR)
    val metaSpoken = listOfNotNull(nc.takeIf { spec.nonCommercialOnly }, gender, quality, stringResource(R.string.stimmen_size_spoken, spec.approxMb)).joinToString(", ")
    val spoken = stringResource(R.string.stimmen_status_spoken, metaSpoken, stateWord(state))
    FlowRow(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = spoken
            liveRegion = LiveRegionMode.Polite
        },
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (spec.nonCommercialOnly) NonCommercialMark(nc)
        DotText(meta, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/** Marke „nur nicht kommerziell“ (Tafel `.st-nc`): Wort mit Rand, keine Farbe – sie ist ein Hinweis, keine Warnung. */
@Composable
private fun NonCommercialMark(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = AtemColors.Text2,
        modifier = Modifier
            .border(AtemDimens.BorderControl, AtemColors.Edge, CircleShape)
            .padding(horizontal = AtemSpace.Inner, vertical = AtemSpace.Tight),
    )
}

/**
 * Laden in drei Stufen (RN-42): „wird vorbereitet …“ (Größe noch unbekannt), „lädt … 40 %“ mit „26 von 64 MB“ und der
 * Bahn (Tafel `.st-lauf`, Rolle Fortschritt), „wird entpackt …“. Nicht angesagt – das tut die Zeile darüber, einmal je Stufe.
 */
@Composable
private fun Progress(spec: VoiceSpec, state: VoiceDownloadState.Downloading) {
    val style = MaterialTheme.typography.bodyMedium
    when {
        state.extracting -> Text(stringResource(R.string.stimmen_extracting), style = style, color = AtemColors.Text2)

        state.indeterminate -> Text(stringResource(R.string.stimmen_preparing), style = style, color = AtemColors.Text2)

        else -> {
            val percent = (state.fraction * PERCENT).toInt().coerceIn(0, PERCENT)
            val loaded = (state.fraction * spec.approxMb).toInt().coerceIn(0, spec.approxMb)
            val spoken = stringResource(R.string.stimmen_loading_spoken, percent, loaded, spec.approxMb)
            Column(
                Modifier.semantics(mergeDescendants = true) { stateDescription = spoken },
                verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
            ) {
                LinearProgressIndicator(
                    progress = { state.fraction.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = AtemColors.Text2,
                    trackColor = AtemColors.Surface1,
                    drawStopIndicator = {},
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.stimmen_loading, percent), style = style, color = AtemColors.Text2)
                    Text(stringResource(R.string.stimmen_loading_mb, loaded, spec.approxMb), style = style, color = AtemColors.Text2)
                }
            }
        }
    }
}

@Composable
private fun stateWord(state: VoiceDownloadState): String = when (state) {
    VoiceDownloadState.NotDownloaded -> stringResource(R.string.stimmen_state_none)

    VoiceDownloadState.Downloaded -> stringResource(R.string.stimmen_state_loaded)

    is VoiceDownloadState.Failed -> failureText(state.reason)

    is VoiceDownloadState.Downloading -> stringResource(
        when {
            state.extracting -> R.string.stimmen_state_extracting
            state.indeterminate -> R.string.stimmen_state_preparing
            else -> R.string.stimmen_state_loading
        },
    )
}

/** Fehler als Satz mit Weg, nie mit Ausnahmetext (MUSTER-04): kein Netz, Speicher, beschädigt, sonst „fehlgeschlagen“. */
@Composable
internal fun failureText(reason: VoiceFailure): String = stringResource(
    when (reason) {
        VoiceFailure.NETWORK -> R.string.stimmen_failed_network
        VoiceFailure.STORAGE -> R.string.stimmen_failed_storage
        VoiceFailure.DAMAGED -> R.string.stimmen_failed_damaged
        VoiceFailure.OTHER -> R.string.stimmen_failed
    },
)

private const val PERCENT = 100
