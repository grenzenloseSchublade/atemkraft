package app.atemkraft.ui.meins

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.feature.meins.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.EarlierWeekDots
import app.atemkraft.ui.components.v3.ExerciseRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PatternRow
import app.atemkraft.ui.components.v3.PlateSection
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.WeekDots
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.weekSummary
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import java.time.ZoneId

/** Woher „Meins“ kam und wie Zurück heißt (Name in `MeinsRoute.back`; unbekannt = der Raum, CODE-05). */
enum class MeinsBack { MORE, ROOM, LIST }

/** [MeinsBack] aus seinem Namen; unbekannt oder leer: der Raum (CODE-05). */
fun meinsBackOf(name: String?): MeinsBack = MeinsBack.entries.firstOrNull { it.name == name } ?: MeinsBack.ROOM

/**
 * Was „Meins“ auslöst; die Wege gehören der Schale. [onWeeksOpen] klappt „Vier Wochen“ (gemerkt), [onLogbook] öffnet
 * das ganze Logbuch, [onEntry] einen Eintrag darin (Blatt RN-30), [onFirst] die erste Übung (leer, RN-42 lf1),
 * [onExercise] die Tafel einer Übung oder eines Musters, [onStillness] „Stille einrichten“, [onNewPattern] und
 * [onEditPattern] den Editor, [onDaily] das Blatt „Muster des Tages“, [onBackup] „Als Datei sichern“.
 */
@Immutable
class MeinsActions(
    val onBack: () -> Unit,
    val onWeeksOpen: (Boolean) -> Unit,
    val onLogbook: () -> Unit,
    val onEntry: (Long) -> Unit,
    val onFirst: (id: String, name: String) -> Unit,
    val onExercise: (id: String, name: String) -> Unit,
    val onStart: (id: String) -> Unit,
    val onStillness: () -> Unit,
    val onNewPattern: () -> Unit,
    val onEditPattern: (id: String, name: String) -> Unit,
    val onDaily: () -> Unit,
    val onBackup: () -> Unit,
)

/**
 * „Meins“ (Seitentyp Liste, RN-6, Ebene 1 aus „Mehr“): Kopf mit Zurück ([back]: zu offenem Mehr, NF6), darunter
 * „Nur auf diesem Gerät …“ und die Abschnitte in fester Reihenfolge ([MeinsView.sections]):
 * - **Letzte sieben Tage:** schlichte Punkte je Sitzung, Strich für Tage ohne Übung (keine Atemfigur, KOMP-04), der
 *   Bilanzsatz, „N Tage in Folge“ nur mit „Serie zeigen“ (nüchtern in `Text2`), „Vier Wochen“ zum Aufklappen
 *   (gemerkt). Ohne Sitzung: Striche, ein Satz und genau ein Weg („Erste Übung: Resonanz-Atmung ›“, RN-42 lf1).
 * - **Logbuch:** „Ganzes Logbuch ›“ und die zwei neuesten Einträge (Tipp öffnet den Eintrag, RN-30).
 * - **Tut mir gut:** alle Markierungen als Zeilen wie in „Alle Übungen“ (Tafel, ▶ beginnt), die Stille zuletzt („Stille · 20 min“ → Stille
 *   einrichten); ab sieben „Alle n zeigen“ an Ort und Stelle (F9 offen). Leer: nur ein Satz (RN-42 lf2).
 * - **Eigene Muster:** „Neues Muster“ und je Muster die graue Kurve, Name, Form und Dauer, ✎ als zweiter Knopf.
 * - Zeile „Muster des Tages ›“ und Band „Als Datei sichern ›“.
 *
 * Eine Spalte, höchstens [AtemDimens.ContentMaxWidth] breit, mittig (auch quer); unten die Mini-Leiste ([miniBar]).
 * Abschnitte sind Überschriften, der Kopf ist `paneTitle`. [zone] nur für Szenen mit fester Zeitzone.
 */
@Composable
fun MeinsScreen(
    state: MeinsUiState,
    actions: MeinsActions,
    back: MeinsBack,
    miniBar: @Composable () -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    scrollState: ScrollState = rememberScrollState(),
    markedOpenInitially: Boolean = false,
) {
    var markedOpen by rememberSaveable { mutableStateOf(markedOpenInitially) }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.meins_title),
            onBack = actions.onBack,
            backDescription = stringResource(
                when (back) {
                    MeinsBack.MORE -> R.string.meins_back_more
                    MeinsBack.ROOM -> R.string.meins_back_room
                    MeinsBack.LIST -> R.string.meins_back_list
                },
            ),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.meins_device),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text2,
                modifier = Content.padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row),
            )
            val view = state.view ?: return@Column
            Column(Content) {
                view.sections.forEach { section ->
                    when (section) {
                        MeinsSection.WEEK -> WeekSection(view, state.weeksOpen, actions)

                        MeinsSection.LOG -> LogSectionView(view, zone, actions)

                        MeinsSection.MARKED -> MarkedSection(view, markedOpen, onShowAll = { markedOpen = true }, actions)

                        MeinsSection.PATTERNS -> PatternsSection(view, actions)

                        MeinsSection.DAILY -> BandRow(
                            title = stringResource(R.string.meins_daily),
                            meta = stringResource(if (state.dailyActivating) R.string.meins_daily_active else R.string.meins_daily_calm),
                            onClick = actions.onDaily,
                            leading = { LeadingIcon(AtemIcons.Again) },
                        )

                        MeinsSection.BACKUP -> BandRow(
                            title = stringResource(R.string.meins_backup),
                            meta = stringResource(R.string.meins_backup_meta),
                            onClick = actions.onBackup,
                            leading = { LeadingIcon(AtemIcons.File) },
                        )
                    }
                }
            }
        }
        miniBar()
    }
}

/** „Letzte sieben Tage“ (RN-6, RN-42 lf1): Punkte, Bilanz, Serie (nur wenn an), „Vier Wochen“. */
@Composable
private fun WeekSection(view: MeinsView, weeksOpen: Boolean, actions: MeinsActions) {
    PlateSection(stringResource(R.string.meins_week)) {
        WeekDots(sessions = view.week.map { it.sessions }, firstDay = view.week.first().date, today = view.week.last().date)
        if (!view.practiced) {
            Text(stringResource(R.string.meins_week_empty), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            val first = BuiltInExercises.all.first { it.id == ExerciseIds.BREATH_BEFORE }
            TextLink(stringResource(R.string.meins_first, first.name), onClick = { actions.onFirst(first.id, first.name) })
            return@PlateSection
        }
        val (summary, summarySpoken) = weekSummary(view.summary.activeDays, view.summary.minutes)
        Text(
            summary,
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.semantics { contentDescription = summarySpoken },
        )
        view.streak?.let { days ->
            Text(pluralStringResource(R.plurals.meins_streak, days, days), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
        Disclosure(stringResource(R.string.meins_weeks), expanded = weeksOpen, onExpandedChange = actions.onWeeksOpen)
        DisclosureBody(weeksOpen) {
            view.earlier.forEach { week -> EarlierWeekDots(start = week.start, practiced = week.days.map { it.practiced }) }
        }
    }
}

/** „Logbuch“ in Meins (RN-6): „Ganzes Logbuch ›“ und die zwei neuesten Einträge. */
@Composable
private fun LogSectionView(view: MeinsView, zone: ZoneId, actions: MeinsActions) {
    PlateSection(stringResource(R.string.meins_log), trailing = { TextLink(stringResource(R.string.meins_log_all), onClick = actions.onLogbook) }) {}
    view.recent.forEach { line ->
        val spokenTime = lineTime(line, zone).second
        LogLineRow(line, zone, onClick = { actions.onEntry(line.id) }, time = lineWhen(line, zone) to spokenTime)
    }
}

/**
 * „Tut mir gut“ in Meins (RN-6, RN-44): je Markierung eine Zeile wie in „Alle Übungen“ ([ExerciseRow]) – die Zeile öffnet die
 * Tafel, ▶ beginnt (nur, was eine Sitzung hat); die Stille zuletzt („Stille · 20 min“, öffnet „Stille einrichten“). Verweise
 * sind nie Pillen (E-11, UX-Prüfung 2026-12-02 Befund 13). Ab sieben „Alle n zeigen“.
 */
@Composable
private fun MarkedSection(view: MeinsView, open: Boolean, onShowAll: () -> Unit, actions: MeinsActions) {
    PlateSection(stringResource(R.string.meins_marked)) {
        if (view.marked.isEmpty()) {
            Text(stringResource(R.string.meins_marked_empty), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
    if (view.marked.isEmpty()) return
    val shown = markedShown(view.marked, open)
    // A11Y-07: „Alle n zeigen“ verschwindet mit dem Tipp; der Fokus geht an die erste neu gezeigte Zeile.
    val focus = rememberFocusMove()
    val firstNew = view.marked.getOrNull(MARKED_PREVIEW)
    shown.forEach { item ->
        val rowModifier = if (item == firstNew) Modifier.focusMoveTarget(focus) else Modifier
        when (item) {
            is MarkedItem.Practice -> ExerciseRow(
                title = item.name,
                onOpen = { actions.onExercise(item.id, item.name) },
                modifier = rowModifier,
                onStart = if (item.guided) ({ actions.onStart(item.id) }) else null,
            )

            is MarkedItem.Stillness -> {
                val seconds = item.minutes * SECONDS_PER_MINUTE
                ExerciseRow(
                    title = stringResource(R.string.meins_stillness_title),
                    onOpen = actions.onStillness,
                    modifier = rowModifier,
                    duration = durationLabel(seconds, item.openEnded, stillness = true),
                    durationSpoken = durationSpoken(seconds, item.openEnded, stillness = true),
                )
            }
        }
    }
    if (hasMoreMarked(view.marked) && !open) {
        TextLink(
            pluralStringResource(R.plurals.meins_marked_all, view.marked.size, view.marked.size),
            onClick = {
                onShowAll()
                focus.request()
            },
            modifier = Modifier.padding(horizontal = AtemSpace.TextEdge),
        )
    }
}

/** „Eigene Muster“ (RN-6, RN-42 lf2): „Neues Muster“, je Muster eine Zeile mit ✎. */
@Composable
private fun PatternsSection(view: MeinsView, actions: MeinsActions) {
    PlateSection(
        stringResource(R.string.meins_patterns),
        trailing = { SecondaryButton(stringResource(R.string.meins_new), onClick = actions.onNewPattern, icon = AtemIcons.Plus) },
    ) {
        if (view.patterns.isEmpty()) {
            Text(stringResource(R.string.meins_patterns_empty), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
    view.patterns.forEach { item ->
        val kind = if (item.fromDaily) stringResource(R.string.meins_pattern_daily) else item.form.phrase
        PatternRow(
            title = item.name,
            meta = kind + DOT_SEPARATOR + durationLabel(item.seconds),
            spoken = stringResource(R.string.meins_pattern_spoken, item.name, kind.replaceFirstChar { it.uppercase() }, durationSpoken(item.seconds)),
            onOpen = { actions.onExercise(item.id, item.name) },
            onEdit = { actions.onEditPattern(item.id, item.name) },
            rhythm = item.rhythm,
        )
    }
}

/** Zeichen vor einer Zeile („Muster des Tages“, „Als Datei sichern“), dekorativ: die Zeile trägt den Namen. */
@Composable
private fun LeadingIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: das Wort ist der Name
}

/** Jedes Element der Seite: höchstens [AtemDimens.ContentMaxWidth] breit, mittig. */
private val Content = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

private const val SECONDS_PER_MINUTE = 60
