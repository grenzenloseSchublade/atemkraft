package app.atemkraft.ui.wissen

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.domain.BodyLayer
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.ExpandRow
import app.atemkraft.ui.components.v3.LinkRows
import app.atemkraft.ui.components.v3.LoreDiamond
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.topLine
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Was die Begriffe auslösen; die Wege gehören der Schale. [onExercise] öffnet die Kurz-Tafel einer Übung als Blatt über den
 * Begriffen („<Übung> üben ›“, N2; erst „Ganze Tafel ›“ tritt an ihre Stelle), [onBody] den Körper in einer Schicht („Im Körper
 * zeigen ›“), [onLore] die Yoga-Lehre.
 */
@Immutable
class BegriffeActions(
    val onBack: () -> Unit,
    val onExercise: (id: String, name: String) -> Unit,
    val onBody: (BodyLayer) -> Unit,
    val onLore: () -> Unit,
)

/**
 * Begriffe (Seitentyp Lese-Kapitel, RN-56 als ein Bildschirm, Inhalt wie RN-37; Ebene 2 aus Wissen, der Yoga-Lehre oder dem
 * Begriff-Blatt einer Tafel): Kopf mit Zurück ([back]), ein Satz Einleitung und die Sprungzeile „Körper & Studien 19“ /
 * „Yoga-Lehre 12“ (Zahlen aus den Inhalten; ein Sprung scrollt zum Kopf der Gruppe und setzt den Fokus dorthin). Darunter die
 * zwei Gruppen, je Begriff eine aufklappbare Zeile (Sanskrit kursiv). Offen: die Erklärung, in der Gruppe der Lehre die Marke
 * „Lehre · nicht untersucht“ und eine Linie links in `Lore` (nie Studienfarbe), wo vorhanden „Im Körper zeigen ›“ und
 * „<Übung> üben ›“. Am Ende „Mehr in der Yoga-Lehre ›“. Nur Text, keine Atemfigur (KOMP-04).
 *
 * [focus]: der ganze Name eines Begriffs ([begriffFocusOf], aus „Alle Begriffe ›“ im Begriff-Blatt) – einmal aufgeklappt, nach
 * oben gescrollt, der Fokus auf seiner Zeile; unbekannt von oben, keiner offen. [expanded] öffnet alle Zeilen (Szenen). Eine
 * Spalte, höchstens [AtemDimens.ContentMaxWidth], mittig (auch quer); unten die Mini-Leiste ([miniBar]).
 */
@Composable
fun BegriffeScreen(
    actions: BegriffeActions,
    back: WissenBack,
    miniBar: @Composable () -> Unit,
    focus: String? = null,
    scrollState: ScrollState = rememberScrollState(),
    expanded: Boolean = false,
) {
    val target = remember(focus) { begriffFocusOf(focus) }
    val jumps = rememberLehreJumps(scrollState)
    var focusDone by rememberSaveable { mutableStateOf(target == null) }
    LaunchedEffect(focusDone) {
        if (focusDone) return@LaunchedEffect
        jumps.jumpWhenPlaced(target?.name ?: return@LaunchedEffect)
        focusDone = true
    }
    val openTerm = target?.name.takeUnless { focusDone }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(title = stringResource(R.string.begriffe_title), onBack = actions.onBack, backDescription = backDescription(back))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth().onPlaced { jumps.content = it }) {
                Intro(jumps)
                BegriffeGroup.entries.forEach { group ->
                    Group(group, jumps, actions, expanded, openTerm)
                }
                BandRow(
                    title = stringResource(R.string.energetik_more),
                    meta = stringResource(R.string.begriffe_more_meta),
                    onClick = actions.onLore,
                    leading = { LoreDiamond(Modifier.size(AtemDimens.IconMark)) },
                )
                Spacer(Modifier.heightIn(min = AtemDimens.SectionGap))
            }
        }
        miniBar()
    }
}

/** Einleitung (RN-56 `.bg-intro`): ein Satz, dann die Sprünge zu den zwei Gruppen als Verweis-Zeilen (≥ 48 dp; Verweise nie als Pille, E-11). */
@Composable
private fun Intro(jumps: LehreJumps) {
    val counts = BegriffeGroup.entries.associateWith { countText(it) }
    val spokenNames = BegriffeGroup.entries.associateWith { stringResource(jumpSpokenRes(it), counts.getValue(it)) }
    val labels = BegriffeGroup.entries.associateWith { stringResource(if (it.lore) R.string.begriffe_jump_yoga else R.string.begriffe_group_body) }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH).padding(top = AtemDimens.GapSmall, bottom = AtemDimens.ListGap),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
    ) {
        Text(stringResource(R.string.begriffe_intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
        LinkRows(
            items = BegriffeGroup.entries,
            label = { group ->
                buildAnnotatedString {
                    append(labels.getValue(group))
                    append("  ")
                    withStyle(SpanStyle(color = AtemColors.Text3)) { append(group.terms.size.toString()) }
                }
            },
            spoken = { spokenNames.getValue(it) },
            onClick = { jumps.jump(it.anchor) },
        )
    }
}

/** „19 Begriffe“: die Zahl der Begriffe einer Gruppe. */
@Composable
private fun countText(group: BegriffeGroup): String = pluralStringResource(R.plurals.begriffe_count, group.terms.size, group.terms.size)

/** Name eines Sprungs und des Kopfs: „Körper und Studien, 19 Begriffe“. */
private fun jumpSpokenRes(group: BegriffeGroup): Int = if (group.lore) R.string.begriffe_group_yoga_spoken else R.string.begriffe_group_body_spoken

/**
 * Eine Gruppe (RN-56 `section`): Kopf `titleLarge` mit Linie oben als Überschrift (Sprungziel), rechts die Zahl bzw. bei der
 * Lehre die Marke „Lehre · nicht untersucht“ (bricht bei wenig Breite unter den Titel), darunter die Zeilen; die Lehre mit
 * Linie links in `Lore` (RN-56 `.bg-yoga`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Group(group: BegriffeGroup, jumps: LehreJumps, actions: BegriffeActions, expanded: Boolean, openTerm: String?) {
    val title = stringResource(if (group.lore) R.string.begriffe_group_yoga else R.string.begriffe_group_body)
    val count = countText(group)
    val spoken = if (group.lore) stringResource(R.string.begriffe_group_yoga_heading) else stringResource(jumpSpokenRes(group), count)
    Column(Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .topLine()
                .jumpPlace(jumps, group.anchor)
                .semantics(mergeDescendants = true) {
                    heading()
                    contentDescription = spoken
                }
                .jumpFocus(jumps, group.anchor)
                .padding(horizontal = AtemDimens.BandPaddingH)
                .padding(top = AtemDimens.ListGap, bottom = AtemDimens.GapSmall),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = AtemColors.Text, modifier = Modifier.align(Alignment.CenterVertically))
            if (group.lore) {
                LoreMark(Modifier.align(Alignment.CenterVertically))
            } else {
                Text(count, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = Modifier.align(Alignment.CenterVertically))
            }
        }
        Column(if (group.lore) Modifier.fillMaxWidth().loreRule() else Modifier.fillMaxWidth()) {
            group.terms.forEach { term ->
                TermRow(term, group, jumps, actions, open = expanded || term.name == openTerm)
            }
        }
    }
}

/** Linie links in `Lore` ([AtemDimens.BorderLore]) über die ganze Höhe, ohne den Inhalt einzurücken (RN-56 `.bg-yoga`). */
private fun Modifier.loreRule(): Modifier = drawBehind {
    val w = AtemDimens.BorderLore.toPx()
    drawLine(AtemColors.Lore, Offset(w / 2, 0f), Offset(w / 2, size.height), w)
}

/**
 * Ein Begriff (RN-56 `.bg-z`): aufklappbare Zeile mit dem Namen (Sanskrit kursiv), aufgeklappt die Erklärung (`Text2`), in der
 * Gruppe der Lehre die Marke, dann die Wege. [open] gilt beim ersten Zeigen (Szenen, Sprung); danach merkt sich die Zeile ihren
 * Zustand (übersteht Drehen). Sprungziel und Fokus-Ziel ist der ganze Name.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TermRow(term: GlossaryTerm, group: BegriffeGroup, jumps: LehreJumps, actions: BegriffeActions, open: Boolean) {
    var isOpen by rememberSaveable(term.name) { mutableStateOf(open) }
    val wege = remember(term) { begriffWegeOf(term) }
    ExpandRow(
        title = term.name,
        meta = null,
        expanded = isOpen,
        onExpandedChange = { isOpen = it },
        spoken = spokenOf(term.name),
        modifier = Modifier.jumpPlace(jumps, term.name),
        headModifier = Modifier.jumpFocus(jumps, term.name),
    ) {
        Text(italicSanskrit(term.definition), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
        if (group.lore) LoreMark()
        if (!wege.isEmpty) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AtemDimens.SectionGap)) {
                wege.layer?.let { layer ->
                    val layerName = stringResource(if (layer == BodyLayer.ENERGETICS) R.string.koerper_energetics else R.string.koerper_anatomy)
                    val name = stringResource(R.string.begriffe_body_spoken, layerName)
                    TextLink(
                        text = stringResource(R.string.begriffe_body),
                        onClick = { actions.onBody(layer) },
                        modifier = Modifier.semantics { contentDescription = name },
                    )
                }
                wege.exercise?.let { exercise ->
                    val name = stringResource(
                        if (exercise.intense) R.string.lehre_practice_spoken_intense else R.string.lehre_practice_spoken,
                        exercise.label,
                    )
                    Column {
                        TextLink(
                            text = stringResource(R.string.begriffe_practice, exercise.label),
                            onClick = { actions.onExercise(exercise.id, exercise.name) },
                            modifier = Modifier.semantics { contentDescription = name },
                        )
                        if (exercise.intense) CautionMark(stringResource(DesignR.string.v3_intense))
                    }
                }
            }
        }
    }
}
