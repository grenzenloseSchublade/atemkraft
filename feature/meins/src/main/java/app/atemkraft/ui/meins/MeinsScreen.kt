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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.feature.meins.R
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.EarlierWeekDots
import app.atemkraft.ui.components.v3.ExerciseRow
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SectionHeader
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
import app.atemkraft.core.designsystem.R as DesignR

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
 * - **Letzte sieben Tage:** zuerst der Bilanzsatz, „N Tage in Folge“ nur mit „Serie zeigen“ (nüchtern in `Text2`), dann
 *   schlichte Punkte je Sitzung, Strich für Tage ohne Übung (keine Atemfigur, KOMP-04), „Vier Wochen“ zum Aufklappen
 *   (gemerkt). Ohne Sitzung: ein Satz, Striche und genau ein Weg („Erste Übung: Resonanz-Atmung ›“, RN-42 lf1).
 * - **Logbuch:** die zwei neuesten Einträge (Tipp öffnet den Eintrag, RN-30), darunter „Ganzes Logbuch ›“.
 * - **Tut mir gut:** alle Markierungen als Zeilen wie in „Alle Übungen“ (Tafel, ▶ beginnt), die Stille zuletzt („Stille · 20 min“ → Stille
 *   einrichten); ab sieben „Alle n zeigen“ an Ort und Stelle (F9 offen). Leer: nur ein Satz (RN-42 lf2).
 * - **Eigene Muster:** + „Neues Muster“ im Kopf, je Muster die graue Kurve, Name, Form und Dauer, ✎ als Aktion der Zeile;
 *   darunter die Zeile „Muster des Tages“.
 * - **Sicherung:** die Zeile „Als Datei sichern“.
 *
 * Eine Kopf-Art ([SectionHeader]), eine Zeile ([ListRow]: Titel und eine Meta-Zeile), eine Textkante (Entscheid des
 * Eigentümers 2026-12-05); Gruppen trennen Abstand und Kopf, keine Linie.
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
                modifier = Content.padding(horizontal = AtemSpace.TextEdge),
            )
            val view = state.view ?: return@Column
            Column(Content) {
                view.sections.forEach { section ->
                    when (section) {
                        MeinsSection.WEEK -> WeekSection(view, state.weeksOpen, actions)

                        MeinsSection.LOG -> LogSectionView(view, zone, actions)

                        MeinsSection.MARKED -> MarkedSection(view, markedOpen, onShowAll = { markedOpen = true }, actions)

                        MeinsSection.PATTERNS -> PatternsSection(view, actions)

                        MeinsSection.DAILY -> ListRow(
                            title = stringResource(R.string.meins_daily),
                            meta = stringResource(if (state.dailyActivating) R.string.meins_daily_active else R.string.meins_daily_calm),
                            onClick = actions.onDaily,
                        )

                        MeinsSection.BACKUP -> {
                            SectionHeader(stringResource(R.string.meins_backup_section))
                            ListRow(title = stringResource(R.string.meins_backup), meta = stringResource(R.string.meins_backup_meta), onClick = actions.onBackup)
                        }
                    }
                }
            }
        }
        miniBar()
    }
}

/**
 * „Letzte sieben Tage“ (RN-6, RN-42 lf1): Kopf, darunter zuerst der Bilanzsatz (die Zeile unter dem Kopf ist Text, Gate
 * `GRUPPENABSTAND`), Serie (nur wenn an), dann die Punkte und „Vier Wochen“. Ohne Sitzung: der Satz, die Striche und genau ein
 * Weg zur ersten Übung.
 */
@Composable
private fun WeekSection(view: MeinsView, weeksOpen: Boolean, actions: MeinsActions) {
    SectionHeader(stringResource(R.string.meins_week))
    Column(Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        if (!view.practiced) {
            Text(stringResource(R.string.meins_week_empty), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            WeekDots(sessions = view.week.map { it.sessions }, firstDay = view.week.first().date, today = view.week.last().date)
            val first = BuiltInExercises.all.first { it.id == ExerciseIds.BREATH_BEFORE }
            TextLink(stringResource(R.string.meins_first, first.name), onClick = { actions.onFirst(first.id, first.name) })
            return@Column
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
        WeekDots(sessions = view.week.map { it.sessions }, firstDay = view.week.first().date, today = view.week.last().date)
        Disclosure(stringResource(R.string.meins_weeks), expanded = weeksOpen, onExpandedChange = actions.onWeeksOpen)
        DisclosureBody(weeksOpen) {
            view.earlier.forEach { week -> EarlierWeekDots(start = week.start, practiced = week.days.map { it.practiced }) }
        }
    }
}

/** „Logbuch“ in Meins (RN-6): die zwei neuesten Einträge, darunter „Ganzes Logbuch ›“. */
@Composable
private fun LogSectionView(view: MeinsView, zone: ZoneId, actions: MeinsActions) {
    SectionHeader(stringResource(R.string.meins_log))
    view.recent.forEach { line ->
        val spokenTime = lineTime(line, zone).second
        LogLineRow(line, zone, onClick = { actions.onEntry(line.id) }, time = lineWhen(line, zone) to spokenTime)
    }
    TextLink(stringResource(R.string.meins_log_all), onClick = actions.onLogbook, modifier = Modifier.padding(horizontal = AtemSpace.TextEdge))
}

/**
 * „Tut mir gut“ in Meins (RN-6, RN-44): je Markierung eine Zeile wie in „Alle Übungen“ ([ExerciseRow]) – die Zeile öffnet die
 * Tafel, ▶ beginnt (nur, was eine Sitzung hat); die Stille zuletzt („Stille · 20 min“, öffnet „Stille einrichten“). Verweise
 * sind nie Pillen (E-11, UX-Prüfung 2026-12-02 Befund 13). Ab sieben „Alle n zeigen“.
 */
@Composable
private fun MarkedSection(view: MeinsView, open: Boolean, onShowAll: () -> Unit, actions: MeinsActions) {
    SectionHeader(stringResource(R.string.meins_marked))
    if (view.marked.isEmpty()) {
        EmptyNote(stringResource(R.string.meins_marked_empty))
        return
    }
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

/**
 * „Eigene Muster“ (RN-6, RN-42 lf2): im Kopf + „Neues Muster“ (Icon-Knopf der Titelzeile, [SectionHeader]), je Muster eine
 * [ListRow] mit der grauen Kurve vorn, Form und Dauer als Meta und ✎ als Aktion; darunter „Muster des Tages ›“ (Abschnitt
 * [MeinsSection.DAILY]).
 */
@Composable
private fun PatternsSection(view: MeinsView, actions: MeinsActions) {
    SectionHeader(stringResource(R.string.meins_patterns)) {
        AtemIconButton(AtemIcons.Plus, contentDescription = stringResource(R.string.meins_new), onClick = actions.onNewPattern, tint = AtemColors.Text)
    }
    if (view.patterns.isEmpty()) EmptyNote(stringResource(R.string.meins_patterns_empty))
    view.patterns.forEach { item ->
        val kind = if (item.fromDaily) stringResource(R.string.meins_pattern_daily) else item.form.phrase
        ListRow(
            title = item.name,
            meta = kind + DOT_SEPARATOR + durationLabel(item.seconds),
            spoken = stringResource(R.string.meins_pattern_spoken, item.name, kind.replaceFirstChar { it.uppercase() }, durationSpoken(item.seconds)),
            onClick = { actions.onExercise(item.id, item.name) },
            leading = item.rhythm?.let { rhythm -> { RhythmLine(rhythm) } },
            action = {
                AtemIconButton(AtemIcons.Edit, contentDescription = stringResource(DesignR.string.v3_pattern_edit, item.name), onClick = { actions.onEditPattern(item.id, item.name) }, tint = AtemColors.Text)
            },
        )
    }
}

/** Satz eines leeren Abschnitts (RN-42 lf2), an der Textkante. */
@Composable
private fun EmptyNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Modifier.padding(horizontal = AtemSpace.TextEdge))
}

/** Jedes Element der Seite: höchstens [AtemDimens.ContentMaxWidth] breit, mittig. */
private val Content = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

private const val SECONDS_PER_MINUTE = 60
