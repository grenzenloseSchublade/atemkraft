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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.Situation
import app.atemkraft.feature.tafel.R
import app.atemkraft.playback.engine.AdjustField
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.CautionSection
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.InlineConfirm
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PlateStartBar
import app.atemkraft.ui.components.v3.TutMirGutToggle
import app.atemkraft.ui.components.v3.formStateAt
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Was die Tafel auslöst; die Wege gehören der Schale. [onStart] beginnt mit der Anpassung der Tafel (über den Raum:
 * Sicherheitsfrage, Nachfrage), [onMissing] geht zurück, wenn es die Übung nicht (mehr) gibt. [onLore] öffnet die
 * Yoga-Lehre bei einer Karte, [onGlossary] alle Begriffe (mit dem ganzen Namen des Begriffs aus seinem Blatt, der dort offen
 * steht), [onExercise] eine verwandte Übung (ersetzt die Tafel, keine
 * Tafel-Ketten), [onAnlass] und [onShape] „Alle Übungen“ mit diesem Anlass bzw. nach Atemform. [onStep] ist ein
 * Schritt im Blatt „Anpassen“ (RN-16), [onReset] ↺ (beide speichern je Übung, `TafelViewModel`).
 *
 * Muster (RN-31): [onEdit] ✎ bzw. beim Muster des Tages „Als eigenes Muster anpassen ›“ (Editor, Scheibe 5), [onDelete]
 * löscht nach der Nachfrage in der Seite, [onDuplicate] legt eine Kopie an (mit dem Namen aus der Funktion, „Abendwelle
 * (Kopie)“) und öffnet sie, [onRestore] tauscht mit der vorherigen Fassung.
 *
 * [onLast] öffnet den Eintrag von „Zuletzt geübt“ im Logbuch (RN-30); ohne ihn ist die Zeile kein Knopf.
 *
 * Wissen (Scheibe 6): [onBody] öffnet den Körper bei der Zone von „Am Körper“, [onKnowledge] Wissen („Wie sicher ist
 * das Wissen? ›“ im Blatt Studienlage, RN-48).
 *
 * [onDemo] „Erst zeigen“ unter der Anleitung: die Einführung der Übung (über den Raum wie Beginnen, Eigentümer 2026-12-09).
 */
@Immutable
class TafelActions(
    val onBack: () -> Unit,
    val onMissing: () -> Unit,
    val onStart: () -> Unit,
    val onMarked: (Boolean) -> Unit,
    val onLore: (String) -> Unit,
    val onGlossary: (term: String?) -> Unit,
    val onExercise: (String, String) -> Unit,
    val onAnlass: (Situation) -> Unit,
    val onShape: (BreathShape) -> Unit,
    val onStep: (AdjustField, Int) -> Unit = { _, _ -> },
    val onReset: () -> Unit = {},
    val onEdit: () -> Unit = {},
    val onDelete: () -> Unit = {},
    val onDuplicate: (copyName: (String) -> String) -> Unit = {},
    val onRestore: () -> Unit = {},
    val onLast: ((entryId: Long) -> Unit)? = null,
    val onBody: (BodyRegion) -> Unit = {},
    val onKnowledge: () -> Unit = {},
    val onDemo: () -> Unit = {},
)

/**
 * Woher die Tafel kam und wie Zurück heißt (Name in `TafelRoute.back`; unbekannt = der Raum, CODE-05): Raum, „Alle
 * Übungen“, Meins (Tut mir gut, Eigene Muster), das Logbuch („Übung öffnen ›“ im Eintrag), Wissen, der Muster-Editor (eine
 * Übung aus dem Blatt der Lehre über dem Editor) oder eine Lese-Seite darunter – Yoga-Lehre, Körper, Begriffe: „Ganze Tafel ›“
 * einer Kurz-Tafel legt sich obenauf, Zurück führt an die Lesestelle (2026-12-04).
 */
enum class TafelBack { ROOM, LIST, MINE, LOG, KNOWLEDGE, EDITOR, LORE, BODY, TERMS }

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
 * Kurzbeschreibung, dann die Abschnitte ([TafelView.sections]): höchstens fünf offen (Entscheid des Eigentümers 2026-12-05),
 * „Am Körper“, Begriffe, Quellen, „Siehe auch“ und „Zuletzt geübt“ zugeklappt unter „Mehr zur Übung“ ([MORE_SECTIONS],
 * [TafelInitial.more]); Fassungen eines Musters und der Schluss einer Gewohnheit stehen danach. Unten fest und schlank
 * „Beginnen · …“ mit dem Knopf „Anpassen“ (nicht bei Gewohnheiten, RN-47) und die Mini-Leiste ([miniBar]).
 *
 * Quer (niedriges Fenster, RN-40): links Kopf, Name und Mechanik, rechts die übrigen Abschnitte mit der Startleiste;
 * beide Spalten scrollen für sich, damit bei Schrift 2,0 nichts abgeschnitten wird (SEITE-03).
 *
 * Blätter (Studienlage RN-48, Begriff, Anpassen RN-16) über `AtemSheet`; ihr Schlüssel ([TafelSheets],
 * [initial]`.sheet`: `TafelRoute(adjust = true)` öffnet „Anpassen“ einmal) übersteht Drehen. Was aus einem Blatt
 * woandershin führt, schließt es erst (`closeThen`) – auch „Beginnen“ im Blatt.
 *
 * Anpassen: Startleiste und Blatt sagen dasselbe („Beginnen · 10 min + 5 min Stille“; der Knopf „Anpassen“ nennt den Wert).
 * ↺ im Blatt setzt zurück und sagt einmal „Anpassungen zurückgesetzt: wieder 10 min.“ ([initial]`.resetNote` für die
 * Szenen); der nächste Schritt nimmt den Satz wieder weg.
 *
 * Gespeichertes Muster (RN-31): im Kopf ◉, ✎ und Löschen; Löschen fragt erst in der Seite nach („Abendwelle
 * löschen?“, Behalten / Löschen, [initial]`.deleteAsk` für die Szenen) – ein zweiter Tipp auf den Eimer schließt die
 * Frage wieder. Die Frage steht oben im Scrollbereich (quer: oben in der linken Spalte), der beim Öffnen nach oben
 * springt: So passt sie bei Schrift 2,0 auch auf 360 × 640 dp, ohne die Startleiste abzuschneiden (LAYOUT-03). Nach
 * „Behalten“ geht der Fokus zurück an den Eimer (A11Y-07). Nach dem Löschen fehlt das Muster, die Seite geht zurück
 * ([TafelActions.onMissing]).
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
    initial: TafelInitial = TafelInitial(),
) {
    val onMissing by rememberUpdatedState(actions.onMissing)
    if (state is TafelUiState.Missing) {
        LaunchedEffect(Unit) { onMissing() }
        return
    }
    var sheet by rememberSaveable { mutableStateOf(initial.sheet) }
    var resetNote by rememberSaveable { mutableStateOf(initial.resetNote) }
    var more by rememberSaveable { mutableStateOf(initial.more) }
    var deleteAsk by rememberSaveable { mutableStateOf(initial.deleteAsk) }
    // A11Y-07: Nach „Behalten“ verschwindet die Frage samt Knopf; der Fokus geht zurück an den Eimer.
    val deleteFocus = remember { FocusRequester() }
    var refocus by remember { mutableStateOf(false) }
    LaunchedEffect(deleteAsk) {
        if (!deleteAsk && refocus) {
            refocus = false
            requestFocusSafely(deleteFocus)
        }
    }
    val ready = state as? TafelUiState.Ready
    val ownPattern = ready?.view?.head?.kind == TafelKind.PATTERN
    val title = when (state) {
        is TafelUiState.Ready -> state.exercise.name
        is TafelUiState.Loading -> state.title.orEmpty()
        TafelUiState.Missing -> ""
    }
    val header: @Composable () -> Unit = {
        PageHeader(
            title = title,
            onBack = actions.onBack,
            backDescription = stringResource(
                when (back) {
                    TafelBack.ROOM -> R.string.tafel_back_room
                    TafelBack.LIST -> R.string.tafel_back_list
                    TafelBack.MINE -> R.string.tafel_back_mine
                    TafelBack.LOG -> R.string.tafel_back_log
                    TafelBack.KNOWLEDGE -> R.string.tafel_back_knowledge
                    TafelBack.EDITOR -> R.string.tafel_back_editor
                    TafelBack.LORE -> R.string.tafel_back_lore
                    TafelBack.BODY -> R.string.tafel_back_body
                    TafelBack.TERMS -> R.string.tafel_back_terms
                },
            ),
            showTitle = false,
            action = if (ready?.markable == true || ownPattern) {
                {
                    if (ready?.markable == true) TutMirGutToggle(marked = ready.marked, onMarkedChange = actions.onMarked)
                    if (ownPattern) PatternActions(title, deleteFocus, onEdit = actions.onEdit, onDelete = { deleteAsk = !deleteAsk })
                }
            } else {
                null
            },
        )
    }
    val deleteQuestion: @Composable () -> Unit = {
        if (ownPattern && deleteAsk) {
            DeleteQuestion(
                name = title,
                onKeep = {
                    refocus = true
                    deleteAsk = false
                },
                onDelete = {
                    deleteAsk = false
                    actions.onDelete()
                },
            )
        }
    }
    val open = SectionCallbacks(
        onEvidence = { sheet = TafelSheets.EVIDENCE },
        onTerm = { sheet = TafelSheets.term(it) },
        actions = actions,
    )
    val adjust = AdjustCallbacks(
        onOpen = { sheet = TafelSheets.ADJUST },
        onStep = { field, delta ->
            resetNote = false
            actions.onStep(field, delta)
        },
        onReset = {
            resetNote = true
            actions.onReset()
        },
        onStart = actions.onStart,
    )
    val sideScroll = rememberScrollState()
    val reduceMotion = rememberReduceMotion()
    BoxWithConstraints(modifier.fillMaxSize().background(AtemColors.Night)) {
        val landscape = maxWidth > maxHeight && maxHeight < AtemDimens.CompactHeightMax
        // Die Frage steht oben im Scrollbereich: Beim Öffnen dorthin, sonst erschiene sie unsichtbar über dem Gelesenen.
        LaunchedEffect(deleteAsk, landscape) {
            if (deleteAsk) {
                val target = if (landscape) sideScroll else scrollState
                if (reduceMotion) target.scrollTo(0) else target.animateScrollTo(0)
            }
        }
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
                        Column(Modifier.weight(1f).verticalScroll(sideScroll)) {
                            // Quer in der Spalte, damit sie bei Schrift 2,0 scrollt statt die Spalte zu füllen.
                            deleteQuestion()
                            Head(view.head, ready, covered)
                            Sections(left, ready, covered, open, more, onMore = { more = it })
                        }
                    }
                    Column(Modifier.weight(1f - SIDE_WEIGHT).fillMaxHeight()) {
                        Column(Modifier.weight(1f).verticalScroll(scrollState)) {
                            Sections(right, ready, covered, open, more, onMore = { more = it })
                        }
                        StartBar(ready, adjust)
                    }
                }
            } else {
                header()
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(ContentWidth) {
                        // Oben im Scrollbereich, nicht fest unter dem Kopf: Bei Schrift 2,0 bliebe sonst kein Platz für den
                        // Inhalt, und die Startleiste würde abgeschnitten (RN-31 #loeschen, LAYOUT-03).
                        deleteQuestion()
                        Head(ready.view.head, ready, covered)
                        Sections(ready.view.sections, ready, covered, open, more, onMore = { more = it })
                    }
                }
                Column(ContentWidth.align(Alignment.CenterHorizontally)) { StartBar(ready, adjust) }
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
                resetNote = false
            },
            onGlossary = actions.onGlossary,
            onKnowledge = actions.onKnowledge,
            adjust = adjust,
            resetNote = resetNote,
        )
    }
}

/**
 * Womit die Tafel beim Öffnen steht (Seitenzustand, übersteht Drehen, nichts gespeichert): ein offenes Blatt [sheet]
 * ([TafelSheets]; `TafelRoute(adjust = true)` öffnet „Anpassen“), „Mehr zur Übung“ aufgeklappt ([more]), für die Szenen auch
 * der Satz nach ↺ im Blatt [resetNote] und die Nachfrage vor dem Löschen [deleteAsk].
 */
@Immutable
data class TafelInitial(
    val sheet: String? = null,
    val resetNote: Boolean = false,
    val deleteAsk: Boolean = false,
    val more: Boolean = false,
)

/** Was das Anpassen auslöst: Blatt öffnen, ein Schritt, ↺ (im Blatt), Beginnen. */
internal class AdjustCallbacks(
    val onOpen: () -> Unit,
    val onStep: (AdjustField, Int) -> Unit,
    val onReset: () -> Unit,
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
 * Startleiste fest unten (RN-3, RN-16): „Beginnen · …“ und der Knopf „Anpassen“ (sein Name nennt den Wert), beide aus derselben
 * Anpassung; Gewohnheiten haben keine (RN-47).
 */
@Composable
private fun StartBar(ready: TafelUiState.Ready, adjust: AdjustCallbacks) {
    val start = ready.view.start ?: return
    val (shown, spoken) = startTexts(start, ready.view.head.name)
    PlateStartBar(
        startText = shown,
        startSpoken = spoken,
        onStart = adjust.onStart,
        adjustSpoken = adjustSpoken(start),
        onAdjust = adjust.onOpen,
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
        // Unten [AtemSpace.Row]: Mit dem Innenrand des ersten Abschnitts stehen Kopf und Abschnitt [AtemSpace.Group] auseinander, wie zwei Abschnitte.
        Modifier.fillMaxWidth().padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        // Leise wie eine Meta-Zeile (14 sp, Regular): Die Tafel trägt vier Größen – Name, Text, Meta, Knopf (Gate `GROESSEN`).
        DotText(kicker, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
        val rhythm = ready.view.rhythm
        val withForm = rhythm != null && LocalDensity.current.fontScale < FORM_MAX_FONT_SCALE
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner), verticalAlignment = Alignment.CenterVertically) {
            BoxWithConstraints(Modifier.weight(1f)) {
                val style = nameStyle(head.name, constraints.maxWidth)
                Text(head.name, style = style, color = AtemColors.Text, modifier = Modifier.semantics { heading() })
            }
            if (withForm && rhythm != null) {
                if (covered) {
                    BreathForm(ready.formStyle, rhythm.formStateAt(0L), size = BreathFormSize.SMALL, rhythm = rhythm)
                } else {
                    val loop = rememberBreathLoop(rhythm)
                    BreathForm(ready.formStyle, { loop.value }, size = BreathFormSize.SMALL, rhythm = rhythm)
                }
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            head.meta?.let { MetaLine(it, head.adjusted) }
            if (head.intense) CautionMark(stringResource(R.string.tafel_intense))
        }
        head.description?.let { PlateText(it, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text) }
    }
}

/**
 * Kopf-Aktionen eines gespeicherten Musters (RN-31) nach ◉: ✎ „<Name> im Editor bearbeiten“ und der Eimer „Muster
 * <Name> löschen“ (wie 2.11). Ohne eigenen Zustand: Die Frage sagt sich selbst an (eine Ansage je Tipp, A11Y-04).
 * [deleteFocus] holt den Fokus nach „Behalten“ zurück.
 */
@Composable
private fun PatternActions(name: String, deleteFocus: FocusRequester, onEdit: () -> Unit, onDelete: () -> Unit) {
    AtemIconButton(icon = AtemIcons.Edit, contentDescription = stringResource(R.string.tafel_edit, name), onClick = onEdit)
    AtemIconButton(
        icon = AtemIcons.Delete,
        contentDescription = stringResource(R.string.tafel_delete, name),
        onClick = onDelete,
        modifier = Modifier.focusRequester(deleteFocus),
    )
}

/** Fokus setzen, wenn das Ziel schon steht (sonst wirft `requestFocus`); ohne Ziel bleibt er, wo er ist. */
private fun requestFocusSafely(requester: FocusRequester) {
    try {
        requester.requestFocus()
    } catch (_: IllegalStateException) {
        // Ziel noch nicht zusammengesetzt (etwa beim Drehen): nichts zu tun.
    }
}

/** Nachfrage vor dem Löschen eines Musters (RN-31 #loeschen): was verschwindet, was im Logbuch bleibt. */
@Composable
private fun DeleteQuestion(name: String, onKeep: () -> Unit, onDelete: () -> Unit) {
    InlineConfirm(
        question = stringResource(R.string.tafel_delete_question, name),
        detail = stringResource(R.string.tafel_delete_detail, name),
        keepText = stringResource(R.string.tafel_delete_keep),
        confirmText = stringResource(R.string.tafel_delete_confirm),
        confirmSpoken = stringResource(R.string.tafel_delete_confirm_spoken, name),
        onKeep = onKeep,
        onConfirm = onDelete,
        modifier = Modifier.padding(bottom = AtemSpace.Row),
    )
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

/** Quer: Anteil der linken Spalte (Kopf, Name, Mechanik); die Abschnitte rechts brauchen die Breite für Verweise und Quellen. */
private const val SIDE_WEIGHT = 0.42f

/** Ab dieser Schriftgröße steht keine Atemfigur neben dem Namen: Der Platz gehört dem Namen (Plan s4). */
private const val FORM_MAX_FONT_SCALE = 1.5f

/**
 * Abschnitte, die unter „Mehr zur Übung“ zugeklappt stehen (Entscheid des Eigentümers 2026-12-05: Tafel höchstens fünf offene
 * Abschnitte): Verweise und Nachschlagen, nicht das Üben selbst.
 */
private val MORE_SECTIONS = setOf(
    TafelSection.Body::class,
    TafelSection.Terms::class,
    TafelSection.Sources::class,
    TafelSection.Links::class,
    TafelSection.Last::class,
)

/**
 * [sections] in ihrer Reihenfolge; die aus [MORE_SECTIONS] gesammelt unter dem Aufklapper „Mehr zur Übung“ ([more], [onMore]) an
 * der Stelle des ersten von ihnen. Was danach kommt (Fassungen, „Als eigenes Muster anpassen ›“, Schluss einer Gewohnheit),
 * bleibt offen.
 */
@Composable
private fun Sections(
    sections: List<TafelSection>,
    ready: TafelUiState.Ready,
    covered: Boolean,
    open: SectionCallbacks,
    more: Boolean,
    onMore: (Boolean) -> Unit,
) {
    val folded = sections.filter { it::class in MORE_SECTIONS }
    val first = sections.indexOfFirst { it::class in MORE_SECTIONS }
    sections.forEachIndexed { i, section ->
        if (i == first) {
            Disclosure(
                stringResource(R.string.tafel_more_section),
                expanded = more,
                onExpandedChange = onMore,
                modifier = Modifier.padding(top = AtemSpace.Row).padding(horizontal = AtemSpace.TextEdge),
            )
            DisclosureBody(more, arrangement = Arrangement.Top) { folded.forEach { Section(it, ready, covered, open) } }
        }
        if (section::class !in MORE_SECTIONS) Section(section, ready, covered, open)
    }
}

/** Ein Abschnitt der Tafel. */
@Composable
private fun Section(section: TafelSection, ready: TafelUiState.Ready, covered: Boolean, open: SectionCallbacks) {
    when (section) {
        is TafelSection.Intense -> Band { CautionSection(stringResource(R.string.tafel_intense_title), section.cautions.map(::glued)) }
        TafelSection.HabitInfo -> HabitLine(stringResource(R.string.tafel_habit_info))
        is TafelSection.Mechanic -> MechanicSection(section, running = !covered)
        is TafelSection.Instruction -> InstructionSection(section, ready.exercise.name, open.actions.onDemo)
        is TafelSection.Safety -> SafetySection(section)
        is TafelSection.Studies -> StudiesSection(section, open.onEvidence)
        is TafelSection.Lore -> LoreSectionView(section, open.actions.onLore)
        is TafelSection.Body -> BodySection(section, open.actions.onBody)
        is TafelSection.Terms -> TermsSection(section, open.onTerm)
        is TafelSection.Sources -> SourcesSection(section)
        is TafelSection.Links -> LinksSection(section, open.actions)
        is TafelSection.Last -> LastSection(section, ready.nowMs, open.actions.onLast)
        is TafelSection.Versions -> VersionsSection(section, ready, open.actions)
        TafelSection.AdaptDaily -> AdaptDailySection(open.actions)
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
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row),
    )
}
