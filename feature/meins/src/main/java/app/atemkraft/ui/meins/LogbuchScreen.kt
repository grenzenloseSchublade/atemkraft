package app.atemkraft.ui.meins

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.LogPeriod
import app.atemkraft.domain.Feeling
import app.atemkraft.feature.meins.R
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.InlineConfirm
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PlateSection
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.tabularFigures
import java.time.ZoneId
import app.atemkraft.core.designsystem.R as DesignR

/** Woher das Logbuch kam und wie Zurück heißt (Name in `LogbuchRoute.back`; unbekannt = Meins, CODE-05). */
enum class LogbuchBack { MINE, PLATE }

/** [LogbuchBack] aus seinem Namen; unbekannt oder leer: Meins (CODE-05). */
fun logbuchBackOf(name: String?): LogbuchBack = LogbuchBack.entries.firstOrNull { it.name == name } ?: LogbuchBack.MINE

/**
 * Was das Logbuch auslöst. Befinden, Löschen und Leeren schreibt das ViewModel; [onOpenExercise] öffnet die Tafel
 * einer Übung (Name dazu für den Kopf beim Laden), [onStillness] „Stille einrichten“, [onBackup] „Als Datei sichern“
 * (Platzhalter bis Scheibe 6), [onRoom] führt nach dem Leeren zurück in den Raum.
 */
@Immutable
class LogbuchActions(
    val onBack: () -> Unit,
    val onSetFeeling: (id: Long, feeling: Feeling?) -> Unit,
    val onDelete: (id: Long) -> Unit,
    val onClear: () -> Unit,
    val onOpenExercise: (id: String, name: String) -> Unit,
    val onStillness: () -> Unit,
    val onBackup: () -> Unit,
    val onRoom: () -> Unit,
)

/** Zustand der Seite beim ersten Zeigen (Szenen, Weg aus „Zuletzt geübt“): offenes Blatt, Nachfragen, letzte Ansage. */
@Immutable
data class LogbuchInitial(
    val entryId: Long? = null,
    val clearAsk: Boolean = false,
    val deleteAsk: Boolean = false,
    val status: LogbuchStatus? = null,
)

/** Was das Logbuch einmal ansagt (eine Live-Region je Zustandswechsel). */
enum class LogbuchStatus { DELETED, CLEARED }

/**
 * Logbuch (Seitentyp Liste, RN-29, Ebene 2 aus Meins): Kopf mit Zurück ([back]), „Nur auf diesem Gerät. Tippe einen
 * Eintrag zum Ändern.“, dann die Gruppen Heute, Gestern, Letzte 7 Tage (je mit Summe) und unter „Früher“ je Monat ein
 * Aufklapper mit Sitzungen und Minuten (der neueste offen). Jede Zeile öffnet ihr Blatt „Eintrag“ (RN-30,
 * [EintragSheet]).
 *
 * Fuß: „Logbuch leeren“ klappt die Nachfrage in der Seite auf (RN-29 #leeren mit dem Inhalt von RN-57): „Alle 33
 * Einträge löschen?“, was bleibt, „Vorher als Datei sichern ›“, Behalten · Löschen – erst der zweite Tipp leert.
 * Danach der Leerzustand (RN-29 #leer, RN-42 lf3) mit „Zurück in den Raum“; „Logbuch geleert.“ bzw. nach dem Löschen
 * im Blatt „Eintrag gelöscht.“ sagt eine Live-Region einmal an.
 *
 * Eine Spalte, höchstens [AtemDimens.ContentMaxWidth] breit, mittig; unten die Mini-Leiste. [initial] öffnet ein
 * Blatt oder eine Nachfrage (Weg aus „Zuletzt geübt“ der Tafel, Szenen); [zone] nur für Szenen.
 */
@Composable
fun LogbuchScreen(
    state: LogbuchUiState,
    actions: LogbuchActions,
    back: LogbuchBack,
    miniBar: @Composable () -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    scrollState: ScrollState = rememberScrollState(),
    initial: LogbuchInitial = LogbuchInitial(),
) {
    var entryId by rememberSaveable { mutableStateOf(initial.entryId) }
    var clearAsk by rememberSaveable { mutableStateOf(initial.clearAsk) }
    // Die Ansage bleibt bis zum nächsten Eintrag stehen: Wer einen öffnet, hat sie gehört; so sagt jedes Löschen sich neu an.
    var status by rememberSaveable { mutableStateOf(initial.status) }
    // A11Y-07: Nach „Löschen“ geht die Liste samt Knopf; der Fokus geht an den Weg „Zurück in den Raum“.
    val clearedFocus = rememberFocusMove()
    val open: (Long) -> Unit = { id ->
        status = null
        entryId = id
    }
    // Monate, deren Zustand vom Grundzustand abweicht (der neueste offen, die übrigen zu), als Text „2026-11,2026-10“.
    var toggled by rememberSaveable { mutableStateOf("") }
    val sections = state.sections
    val firstMonth = sections?.firstOrNull { it.period is LogPeriod.Month }?.period
    fun isOpen(period: LogPeriod): Boolean = (period == firstMonth) != (period.key() in toggled.split(','))
    fun toggle(period: LogPeriod) {
        val keys = toggled.split(',').filter { it.isNotEmpty() }
        toggled = (if (period.key() in keys) keys - period.key() else keys + period.key()).joinToString(",")
    }
    // Ein Eintrag aus „Zuletzt geübt“ in einem zugeklappten Monat: der Monat geht mit auf.
    LaunchedEffect(entryId, sections) {
        val line = state.line(entryId) ?: return@LaunchedEffect
        if (line.period is LogPeriod.Month && !isOpen(line.period)) toggle(line.period)
    }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.logbuch_title),
            onBack = actions.onBack,
            backDescription = stringResource(if (back == LogbuchBack.PLATE) R.string.logbuch_back_plate else R.string.logbuch_back_mine),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Content.padding(start = AtemDimens.BandPaddingH, end = AtemDimens.BandPaddingH, bottom = AtemDimens.ListGap), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
                Text(
                    stringResource(if (sections.isNullOrEmpty()) R.string.meins_device else R.string.logbuch_device),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtemColors.Text2,
                )
                status?.let { said ->
                    Text(
                        stringResource(if (said == LogbuchStatus.CLEARED) R.string.logbuch_cleared else R.string.logbuch_deleted),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtemColors.Text,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
            if (sections == null) return@Column
            if (sections.isEmpty()) {
                EmptyLog(actions.onRoom, clearedFocus)
                return@Column
            }
            Column(Content) {
                var earlierShown = false
                sections.forEach { section ->
                    val period = section.period
                    if (period is LogPeriod.Month) {
                        if (!earlierShown) {
                            PlateSection(stringResource(R.string.logbuch_earlier)) {}
                            earlierShown = true
                        }
                        val expanded = isOpen(period)
                        Disclosure(
                            title = monthTitle(period, state.year),
                            expanded = expanded,
                            onExpandedChange = { toggle(period) },
                            meta = totalsText(period, section.totals),
                            metaSpoken = totalsSpoken(period, section.totals),
                            modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH),
                        )
                        DisclosureBody(expanded, arrangement = Arrangement.Top) { Lines(section, zone, open) }
                    } else {
                        PlateSection(stringResource(periodLabel(period)), trailing = { Totals(totalsText(period, section.totals), totalsSpoken(period, section.totals)) }) {}
                        Lines(section, zone, open)
                    }
                }
                ClearFoot(
                    count = state.count,
                    asking = clearAsk,
                    onAsk = {
                        clearAsk = !clearAsk
                        status = null
                    },
                    onKeep = { clearAsk = false },
                    onClear = {
                        clearAsk = false
                        status = LogbuchStatus.CLEARED
                        actions.onClear()
                        clearedFocus.request()
                    },
                    onBackup = actions.onBackup,
                )
            }
        }
        miniBar()
    }
    val line = state.line(entryId)
    if (line != null) {
        EintragSheet(
            line = line,
            zone = zone,
            onSetFeeling = { feeling -> actions.onSetFeeling(line.id, feeling) },
            onDelete = {
                status = LogbuchStatus.DELETED
                actions.onDelete(line.id)
            },
            onOpen = {
                when (line.open) {
                    LogOpen.STILLNESS -> actions.onStillness()
                    LogOpen.PLATE -> actions.onOpenExercise(line.entry.exerciseId, line.entry.exerciseName)
                    null -> Unit
                }
            },
            onDismiss = { entryId = null },
            initialDeleteAsk = initial.deleteAsk && initial.entryId == line.id,
        )
    }
}

/** Die Zeilen einer Gruppe; ein Tipp öffnet den Eintrag ([onOpen]). */
@Composable
private fun Lines(section: LogSection, zone: ZoneId, onOpen: (Long) -> Unit) {
    section.lines.forEach { line ->
        LogLineRow(line, zone, onClick = {
            onOpen(line.id)
        })
    }
}

/** Die Summe rechts im Kopf einer Gruppe („17 min“, „5 Sitzungen · 38 min“); gesprochen ausgeschrieben ([spoken]). */
@Composable
private fun Totals(text: String, spoken: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium.tabularFigures(), color = AtemColors.Text3, modifier = Modifier.semantics { contentDescription = spoken })
}

/**
 * Fuß des Logbuchs (RN-29 #leeren, RN-57): „Logbuch leeren“ als Aufklapper; zu steht darunter, was bleibt, offen die
 * Nachfrage mit „Vorher als Datei sichern ›“ – erst „Löschen“ leert (zweistufig, MUSTER-05).
 */
@Composable
private fun ClearFoot(count: Int, asking: Boolean, onAsk: () -> Unit, onKeep: () -> Unit, onClear: () -> Unit, onBackup: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = AtemDimens.SectionGap, bottom = AtemDimens.SectionGap)) {
        Disclosure(
            title = stringResource(R.string.logbuch_clear),
            expanded = asking,
            onExpandedChange = { onAsk() },
            modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH),
        )
        if (!asking) {
            Text(
                stringResource(R.string.logbuch_clear_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH),
            )
            return@Column
        }
        InlineConfirm(
            question = pluralStringResource(R.plurals.logbuch_clear_question, count, count),
            detail = stringResource(R.string.logbuch_clear_detail),
            keepText = stringResource(R.string.logbuch_keep),
            confirmText = stringResource(R.string.logbuch_delete),
            onKeep = onKeep,
            onConfirm = onClear,
            confirmSpoken = pluralStringResource(R.plurals.logbuch_clear_spoken, count, count),
            extra = { TextLink(stringResource(R.string.logbuch_clear_backup), onClick = onBackup) },
        )
    }
}

/**
 * Leer (RN-29 #leer, RN-42 lf3): ein Satz, nur auf diesem Gerät, und genau ein Weg zurück in den Raum (Fokus-Ziel
 * [focus] nach dem Leeren).
 */
@Composable
private fun EmptyLog(onRoom: () -> Unit, focus: FocusMove) {
    Column(Content.padding(horizontal = AtemDimens.BandPaddingH), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
        Text(
            stringResource(R.string.logbuch_empty_title),
            style = MaterialTheme.typography.titleLarge,
            color = AtemColors.Text,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(R.string.logbuch_empty_text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        TextLink(stringResource(R.string.logbuch_to_room), onClick = onRoom, modifier = Modifier.focusMoveTarget(focus))
    }
}

/** Kopf einer Gruppe: „Heute“, „Gestern“, „Letzte 7 Tage“. */
private fun periodLabel(period: LogPeriod): Int = when (period) {
    LogPeriod.Today -> R.string.logbuch_today
    LogPeriod.Yesterday -> R.string.logbuch_yesterday
    else -> R.string.logbuch_week
}

/** „November“; ein Monat eines anderen Jahrs mit Jahr („Dezember 2025“). */
@Composable
private fun monthTitle(period: LogPeriod.Month, year: Int): String {
    val name = stringArrayResource(DesignR.array.v3_months)[period.month.monthValue - 1]
    return if (period.month.year == year) name else stringResource(R.string.logbuch_month_year, name, period.month.year)
}

/** Schlüssel eines Zeitraums für den Seitenzustand (nur Monate klappen). */
private fun LogPeriod.key(): String = (this as? LogPeriod.Month)?.month?.toString().orEmpty()

/** Jedes Element der Seite: höchstens [AtemDimens.ContentMaxWidth] breit, mittig. */
private val Content = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()
