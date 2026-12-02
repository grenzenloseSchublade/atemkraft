package app.atemkraft.ui.tafel

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Situation
import app.atemkraft.feature.tafel.R
import app.atemkraft.playback.engine.AdjustField
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.CautionSection
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PlateStartBar
import app.atemkraft.ui.components.v3.TutMirGutToggle
import app.atemkraft.ui.components.v3.formStateAt
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Was die Tafel auslöst; die Wege gehören der Schale. [onStart] beginnt mit der Anpassung der Tafel (über den Raum:
 * Sicherheitsfrage, Nachfrage), [onMissing] geht zurück, wenn es die Übung nicht (mehr) gibt. [onLore] öffnet die
 * Yoga-Lehre bei einer Karte, [onGlossary] alle Begriffe, [onExercise] eine verwandte Übung (ersetzt die Tafel, keine
 * Tafel-Ketten), [onAnlass] und [onShape] „Alle Übungen“ mit diesem Anlass bzw. nach Atemform. [onStep] ist ein
 * Schritt im Blatt „Anpassen“ (RN-16), [onReset] ↺ (beide speichern je Übung, `TafelViewModel`).
 */
@Immutable
class TafelActions(
    val onBack: () -> Unit,
    val onMissing: () -> Unit,
    val onStart: () -> Unit,
    val onMarked: (Boolean) -> Unit,
    val onLore: (String) -> Unit,
    val onGlossary: () -> Unit,
    val onExercise: (String, String) -> Unit,
    val onAnlass: (Situation) -> Unit,
    val onShape: (BreathShape) -> Unit,
    val onStep: (AdjustField, Int) -> Unit = { _, _ -> },
    val onReset: () -> Unit = {},
)

/** Woher die Tafel kam und wie Zurück heißt (Name in `TafelRoute.back`; unbekannt = der Raum, CODE-05). */
enum class TafelBack { ROOM, LIST }

/** [TafelBack] aus seinem Namen; unbekannt oder leer: der Raum (CODE-05). */
fun tafelBackOf(name: String?): TafelBack = TafelBack.entries.firstOrNull { it.name == name } ?: TafelBack.ROOM

/** Schlüssel eines offenen Blatts der Tafel (Seitenzustand, nichts gespeichert). */
object TafelSheets {
    /** Blatt „Studienlage“ (RN-48). */
    const val EVIDENCE = "evidence"

    /** Blatt „Anpassen“ (RN-16), „Phasen anpassen“ zugeklappt. */
    const val ADJUST = "adjust"

    /** Blatt „Anpassen“ mit aufgeklappten Phasen (RN-16 #1). */
    const val ADJUST_PHASES = "adjust-phases"

    /** Blatt eines Begriffs (RN-37) mit seinem Namen aus dem Glossar. */
    fun term(name: String): String = "$TERM_PREFIX$name"

    internal const val TERM_PREFIX = "term:"
}

/**
 * Tafel einer Übung (Seitentyp Tafel, RN-3, RN-15, RN-17, RN-47, RN-49): oben der Kopf mit Zurück ([back]) und ◉,
 * ohne sichtbaren Titel (`paneTitle` = Name, auch beim Laden, SA-28); darunter Kicker, Name groß mit der kleinen
 * Atemfigur im Takt (steht, solange das Vollbild die Tafel verdeckt, [covered]; ab Schrift 1,5 weg), Meta und
 * Kurzbeschreibung, dann die Abschnitte ([TafelView.sections]). Unten fest „Beginnen · …“ (nicht bei Gewohnheiten,
 * RN-47) und die Mini-Leiste ([miniBar]).
 *
 * Quer (niedriges Fenster, RN-40): links Kopf, Name und Mechanik, rechts die übrigen Abschnitte mit der Startleiste;
 * beide Spalten scrollen für sich, damit bei Schrift 2,0 nichts abgeschnitten wird (SEITE-03).
 *
 * Blätter (Studienlage RN-48, Begriff, Anpassen RN-16) über `AtemSheet`; ihr Schlüssel ([TafelSheets],
 * [initialSheet]: `TafelRoute(adjust = true)` öffnet „Anpassen“ einmal) übersteht Drehen. Was aus einem Blatt
 * woandershin führt, schließt es erst (`closeThen`) – auch „Beginnen“ im Blatt.
 *
 * Anpassen: Startleiste und Blatt sagen dasselbe („Anpassen · 10 min + 5 min Stille ›“, „Beginnen · …“). ↺ setzt
 * zurück und sagt einmal „Anpassungen zurückgesetzt: wieder 10 min.“ – dort, wo getippt wurde ([ResetNote],
 * [initialResetNote] für die Szenen); der nächste Schritt nimmt den Satz wieder weg.
 */
@Composable
fun TafelScreen(
    state: TafelUiState,
    actions: TafelActions,
    back: TafelBack,
    miniBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    covered: Boolean = false,
    scrollState: ScrollState = rememberScrollState(),
    initialSheet: String? = null,
    initialResetNote: ResetNote? = null,
) {
    val onMissing by rememberUpdatedState(actions.onMissing)
    if (state is TafelUiState.Missing) {
        LaunchedEffect(Unit) { onMissing() }
        return
    }
    var sheet by rememberSaveable { mutableStateOf(initialSheet) }
    var resetNote by rememberSaveable { mutableStateOf(initialResetNote) }
    val ready = state as? TafelUiState.Ready
    val title = when (state) {
        is TafelUiState.Ready -> state.exercise.name
        is TafelUiState.Loading -> state.title.orEmpty()
        TafelUiState.Missing -> ""
    }
    val header: @Composable () -> Unit = {
        PageHeader(
            title = title,
            onBack = actions.onBack,
            backDescription = stringResource(if (back == TafelBack.LIST) R.string.tafel_back_list else R.string.tafel_back_room),
            showTitle = false,
            action = if (ready?.markable == true) {
                { TutMirGutToggle(marked = ready.marked, onMarkedChange = actions.onMarked) }
            } else {
                null
            },
        )
    }
    val open = SectionCallbacks(
        onEvidence = { sheet = TafelSheets.EVIDENCE },
        onTerm = { sheet = TafelSheets.term(it) },
        actions = actions,
    )
    val adjust = AdjustCallbacks(
        onOpen = { sheet = TafelSheets.ADJUST },
        onStep = { field, delta ->
            resetNote = null
            actions.onStep(field, delta)
        },
        onReset = { where ->
            resetNote = where
            actions.onReset()
        },
        onStart = actions.onStart,
    )
    BoxWithConstraints(modifier.fillMaxSize().background(AtemColors.Night)) {
        val landscape = maxWidth > maxHeight && maxHeight < AtemDimens.CompactHeightMax
        Column(Modifier.fillMaxSize()) {
            if (ready == null) {
                header()
                Column(Modifier.weight(1f)) {}
            } else if (landscape) {
                val view = ready.view
                val (left, right) = view.sections.partition { it is TafelSection.Mechanic || it is TafelSection.Intense }
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.weight(SIDE_WEIGHT).fillMaxHeight()) {
                        header()
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            Head(view.head, ready, covered)
                            left.forEach { Section(it, ready, covered, open) }
                        }
                    }
                    Column(Modifier.weight(1f - SIDE_WEIGHT).fillMaxHeight()) {
                        Column(Modifier.weight(1f).verticalScroll(scrollState)) {
                            right.forEach { Section(it, ready, covered, open) }
                        }
                        StartBar(ready, adjust, resetNote)
                    }
                }
            } else {
                header()
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(ContentWidth) {
                        Head(ready.view.head, ready, covered)
                        ready.view.sections.forEach { Section(it, ready, covered, open) }
                    }
                }
                Column(ContentWidth.align(Alignment.CenterHorizontally)) { StartBar(ready, adjust, resetNote) }
            }
            miniBar()
        }
    }
    if (ready != null) {
        TafelSheet(
            sheet,
            ready,
            onDismiss = {
                sheet = null
                if (resetNote == ResetNote.SHEET) resetNote = null
            },
            onGlossary = actions.onGlossary,
            adjust = adjust,
            resetNote = resetNote,
        )
    }
}

/** Wo ↺ getippt wurde: Dort steht einmal „Anpassungen zurückgesetzt: …“ (eine Ansage, nicht doppelt hinter dem Blatt). */
enum class ResetNote { BAR, SHEET }

/** Was das Anpassen auslöst: Blatt öffnen, ein Schritt, ↺ (mit dem Ort), Beginnen. */
internal class AdjustCallbacks(
    val onOpen: () -> Unit,
    val onStep: (AdjustField, Int) -> Unit,
    val onReset: (ResetNote) -> Unit,
    val onStart: () -> Unit,
)

/** Die Wege der Abschnitte: Blätter in der Seite, alles andere über [actions]. */
internal class SectionCallbacks(
    val onEvidence: () -> Unit,
    val onTerm: (String) -> Unit,
    val actions: TafelActions,
)

/** Höchstens Lesebreite, mittig (Tafel, Tablet). */
private val ContentWidth = Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()

/**
 * Startleiste fest unten (RN-3, RN-16): „Anpassen · … ›“ mit ↺ und „Beginnen · …“, beide aus derselben Anpassung;
 * Gewohnheiten haben keine (RN-47). Nach ↺ hier einmal der Satz „Anpassungen zurückgesetzt: …“.
 */
@Composable
private fun StartBar(ready: TafelUiState.Ready, adjust: AdjustCallbacks, resetNote: ResetNote?) {
    val start = ready.view.start ?: return
    val (shown, spoken) = startTexts(start, ready.view.head.name)
    val (value, valueSpoken) = adjustTexts(start)
    PlateStartBar(
        startText = shown,
        startSpoken = spoken,
        onStart = adjust.onStart,
        adjustValue = value,
        adjustSpoken = valueSpoken,
        onAdjust = adjust.onOpen,
        resetEnabled = start.adjusted,
        onReset = { adjust.onReset(ResetNote.BAR) },
        status = if (resetNote == ResetNote.BAR) resetText(ready) else null,
    )
}

/**
 * Kopf der Tafel (`.tv-name`): Kicker in Versalien, Name groß als Überschrift (die größte M3-Rolle, in der jedes
 * Wort ganz bleibt, [nameStyle]), daneben die kleine Atemfigur im Takt, darunter Meta mit Warnmarke und die
 * Kurzbeschreibung.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Head(head: TafelHead, ready: TafelUiState.Ready, covered: Boolean) {
    val kicker = kickerText(head)
    Column(
        Modifier.fillMaxWidth().padding(start = AtemDimens.BandPaddingH, end = AtemDimens.BandPaddingH, bottom = AtemDimens.SectionGap),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        DotText(
            kicker.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = AtemColors.Text3,
            // Gelesen wie geschrieben, nicht in Versalien (ein Knoten mit dem Wort, wie `SectionLabel`).
            modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = kicker },
        )
        val rhythm = ready.view.rhythm
        val withForm = rhythm != null && LocalDensity.current.fontScale < FORM_MAX_FONT_SCALE
        Row(horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall), verticalAlignment = Alignment.CenterVertically) {
            BoxWithConstraints(Modifier.weight(1f)) {
                val style = nameStyle(head.name, constraints.maxWidth)
                Text(head.name, style = style, color = AtemColors.Text, modifier = Modifier.semantics { heading() })
            }
            if (withForm && rhythm != null) {
                val form = if (covered) rhythm.formStateAt(0L) else rememberBreathLoop(rhythm)
                BreathForm(ready.formStyle, form, size = BreathFormSize.SMALL, rhythm = rhythm)
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
            verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            head.meta?.let { MetaLine(it, head.adjusted) }
            if (head.intense) CautionMark(stringResource(R.string.tafel_intense))
        }
        Text(plateText(head.description), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
    }
}

/**
 * Die größte Rolle für den Namen, in der jedes Wort in [maxWidth] passt (LAYOUT-03): `headlineMedium` wie die
 * Tafeln, bei langen Wörtern und großer Schrift eine M3-Stufe kleiner – nie ein eigener Faktor (TYPO-01). Ein Wort mit
 * Bindestrich gilt als ein Wort („Resonanz-Atmung“).
 */
@Composable
private fun nameStyle(name: String, maxWidth: Int): TextStyle {
    val typography = MaterialTheme.typography
    val measurer = rememberTextMeasurer()
    val roles = listOf(typography.headlineMedium, typography.headlineSmall, typography.titleLarge, typography.titleMedium)
    return remember(name, maxWidth, roles, measurer) {
        // Ganze Wörter mit Bindestrich: Android bricht „Resonanz-Atmung“ sonst auch vor dem Strich um.
        val words = name.split(' ')
        roles.firstOrNull { role ->
            words.all { measurer.measure(it, role, softWrap = false, maxLines = 1, constraints = Constraints()).size.width <= maxWidth }
        } ?: roles.last()
    }
}

/** Quer: Anteil der linken Spalte (Kopf, Name, Mechanik); die Abschnitte rechts brauchen die Breite für Pillen und Quellen. */
private const val SIDE_WEIGHT = 0.42f

/** Ab dieser Schriftgröße steht keine Atemfigur neben dem Namen: Der Platz gehört dem Namen (Plan s4). */
private const val FORM_MAX_FONT_SCALE = 1.5f

/** Ein Abschnitt der Tafel. */
@Composable
private fun Section(section: TafelSection, ready: TafelUiState.Ready, covered: Boolean, open: SectionCallbacks) {
    when (section) {
        is TafelSection.Intense -> Band { CautionSection(stringResource(R.string.tafel_intense_title), section.cautions.map(::glued)) }
        TafelSection.HabitInfo -> HabitLine(stringResource(R.string.tafel_habit_info))
        is TafelSection.Mechanic -> MechanicSection(section, running = !covered)
        is TafelSection.Instruction -> InstructionSection(section)
        is TafelSection.Safety -> SafetySection(section)
        is TafelSection.Studies -> StudiesSection(section, open.onEvidence)
        is TafelSection.Lore -> LoreSectionView(section, open.actions.onLore)
        is TafelSection.Terms -> TermsSection(section, open.onTerm)
        is TafelSection.Sources -> SourcesSection(section)
        is TafelSection.Links -> LinksSection(section, open.actions)
        is TafelSection.Last -> LastSection(section, ready.nowMs)
        TafelSection.HabitEnd -> HabitLine(stringResource(R.string.tafel_habit_end))
    }
}

/** Ein leiser Satz zwischen den Abschnitten (Gewohnheit oben und am Ende, RN-47). */
@Composable
private fun HabitLine(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text2,
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.ListGap),
    )
}
