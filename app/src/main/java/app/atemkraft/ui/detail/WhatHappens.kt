package app.atemkraft.ui.detail

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import app.atemkraft.R
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.Glossary
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.data.TechniqueContent
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.Reference
import app.atemkraft.domain.YogaLore
import app.atemkraft.ui.components.AppBottomSheet
import app.atemkraft.ui.components.AppTextButton
import app.atemkraft.ui.components.BodyText
import app.atemkraft.ui.components.BreathFigure
import app.atemkraft.ui.components.BreathFigureView
import app.atemkraft.ui.components.ExpanderSection
import app.atemkraft.ui.components.ForwardLinkText
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.ReferenceItem
import app.atemkraft.ui.components.SegmentedChoiceRow
import app.atemkraft.ui.components.label
import app.atemkraft.ui.components.sanskritText
import app.atemkraft.ui.theme.BODY
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.Sizes
import app.atemkraft.ui.theme.rememberAnimationsEnabled

/**
 * „Was passiert“ auf der Detailseite (Phase 3, L1; Eigentümer 2026-11-26): ein Abschnitt statt
 * „Wirkung“ und „Aus der Yoga-Lehre“. Zugeklappt der Teaser der Studien; aufgeklappt bei Übungen mit
 * Yoga-Lehre die Sichten **Körper | Lehre** ([SegmentedChoiceRow], nie übereinander), darunter die
 * Figur „Ein Atemzug“ ([BreathFigure]) im Takt der Übung und der Text der gewählten Sicht. Die
 * Lehre trägt dauerhaft das Kennzeichen „Lehre, keine Studienlage“ (ohne Phasenfarbe, TEXT-13).
 * Ohne Lehre gibt es keinen Umschalter, nur die Körper-Sicht. Fachwörter aus dem Glossar sind im
 * Text antippbar ([onTerm], Rolle Link); Texte aus einer Hand: [TechniqueContent], sonst die Übung.
 */
@Composable
internal fun WhatHappensSection(
    exercise: Exercise,
    rhythm: BreathRhythm?,
    running: Boolean,
    onTerm: (GlossaryTerm) -> Unit,
    onOpenLore: ((patternId: String) -> Unit)?,
) {
    val studies = TechniqueContent.studiesFor(exercise.id)
    val teaser = studies?.teaser ?: exercise.effect
    val detail = studies?.detail ?: exercise.effectDetail
    val lore = TechniqueContent.loreFor(exercise.id) ?: exercise.lore
    var view by rememberSaveable(exercise.id) { mutableStateOf(BreathFigureView.BODY) }
    ExpanderSection(title = stringResource(R.string.detail_what_happens), appetizer = teaser) {
        Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
            if (lore != null) {
                SegmentedChoiceRow(
                    items = BreathFigureView.entries,
                    selected = view,
                    onSelect = { view = it },
                    groupLabel = stringResource(R.string.detail_view_group),
                ) { stringResource(if (it == BreathFigureView.BODY) R.string.detail_view_body else R.string.detail_view_lore) }
            }
            // Feste Höhe, die Breite folgt dem Seitenverhältnis der Figur, mittig wie im Tab Lernen.
            // Vorher volle Breite und feste Höhe: Die Figur zeichnete sich nach ihrem Seitenverhältnis
            // größer und ragte über Umschalter und Text (SA-01; Gate UEBERDECKT).
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                RhythmFigure(
                    rhythm = rhythm,
                    running = running,
                    view = if (lore == null) BreathFigureView.BODY else view,
                    modifier = Modifier.height(Sizes.BreathFigureDetail),
                )
            }
            if (lore != null && view == BreathFigureView.LORE) {
                LoreView(lore, onTerm = onTerm, onOpenLore = onOpenLore)
            } else {
                detail?.let { TermText(it, onTerm) }
            }
        }
    }
}

/** Die Lehre-Sicht: Kennzeichen, Teaser und Text der Technik, Lehrquelle, Verweise in die Atemlehre. */
@Composable
private fun LoreView(lore: YogaLore, onTerm: (GlossaryTerm) -> Unit, onOpenLore: ((String) -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
        HintText(stringResource(R.string.detail_lore_tag))
        TermText(lore.teaser, onTerm)
        TermText(lore.detail, onTerm)
        lore.source?.let { HintText(it) }
        if (onOpenLore != null) {
            // Hauptkarte zuerst, dann weitere (z. B. die Halten-Karte eines Tagesmusters).
            (listOf(lore.patternId) + lore.morePatternIds).mapNotNull(Atemlehre::pattern).forEach { pattern ->
                AppTextButton(onClick = { onOpenLore(pattern.id) }) {
                    ForwardLinkText(
                        text = stringResource(R.string.detail_lore_link, pattern.linkName),
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

/**
 * Fließtext wie [BodyText], Fachwörter aus dem Glossar als Link (je Begriff die erste Stelle,
 * [Glossary.findIn]): unterstrichen in `secondary` wie jeder Verweis (FARBE-04); TalkBack bietet
 * sie als Links an. Ein Link mitten im Fließtext ist von der 48-dp-Regel ausgenommen (WCAG 2.5.8).
 */
@Composable
private fun TermText(text: String, onTerm: (GlossaryTerm) -> Unit) {
    val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.secondary, textDecoration = TextDecoration.Underline))
    val annotated = remember(text, linkStyle, onTerm) {
        buildAnnotatedString {
            var last = 0
            Glossary.findIn(text).forEach { match ->
                append(sanskritText(text.substring(last, match.start)))
                withLink(LinkAnnotation.Clickable(tag = match.term.name, styles = linkStyle) { onTerm(match.term) }) {
                    append(sanskritText(text.substring(match.start, match.end)))
                }
                last = match.end
            }
            append(sanskritText(text.substring(last)))
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodySmall,
        color = LocalContentColor.current.copy(alpha = BODY),
    )
}

/** Die Figur im Takt der Übung: Füllstand und Phase aus der Rhythmuskurve; ohne Takt ruhig. */
@Composable
private fun RhythmFigure(rhythm: BreathRhythm?, running: Boolean, view: BreathFigureView, modifier: Modifier = Modifier) {
    val animate = rememberAnimationsEnabled() && running && rhythm != null && rhythm.cycleMillis > 0L
    var time by remember(rhythm, animate) { mutableLongStateOf(0L) }
    if (animate) {
        LaunchedEffect(rhythm) {
            // Endlos wie die Rhythmuskurve, über die Endlos-Variante (Tests mit Sperre warten nicht ewig).
            val start = withInfiniteAnimationFrameNanos { it }
            while (true) {
                withInfiniteAnimationFrameNanos { now -> time = (now - start) / NANOS_PER_MILLI }
            }
        }
    }
    BreathFigure(
        fraction = rhythm?.levelAt(time) ?: RESTING_FRACTION,
        phase = rhythm?.stepAt(time)?.type,
        modifier = modifier,
        view = view,
    )
}

/**
 * Blatt zu einem Begriff (L5): Name als Titel, die Erklärung aus dem Glossar, darunter „Alle
 * Begriffe ›“ zur Seite „Begriffe“ (schließt erst, dann geht es weiter).
 */
@Composable
internal fun TermSheet(term: GlossaryTerm, onDismiss: () -> Unit, onOpenGlossary: (() -> Unit)?) {
    AppBottomSheet(title = term.name, onDismiss = onDismiss) {
        BodyText(term.definition)
        onOpenGlossary?.let { open ->
            AppTextButton(onClick = { closeThen(open) }) {
                ForwardLinkText(stringResource(R.string.detail_term_all), color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

/**
 * Blatt zum Etikett der Studienlage: was die drei Stufen heißen (Glossar „Studienlage“) und welche
 * Quellen dieser Übung zugrunde liegen; dazu „Alle Begriffe ›“.
 */
@Composable
internal fun EvidenceSheet(level: EvidenceLevel, references: List<Reference>, onDismiss: () -> Unit, onOpenGlossary: (() -> Unit)?) {
    AppBottomSheet(title = stringResource(R.string.detail_evidence_title, level.label()), onDismiss = onDismiss) {
        Glossary.bodyTerms.firstOrNull { it.name == STUDY_TERM }?.let { BodyText(it.definition) }
        if (references.isNotEmpty()) {
            HintText(stringResource(R.string.detail_evidence_sources))
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
                references.forEach { ReferenceItem(it) }
            }
        }
        onOpenGlossary?.let { open ->
            AppTextButton(onClick = { closeThen(open) }) {
                ForwardLinkText(stringResource(R.string.detail_term_all), color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

private const val NANOS_PER_MILLI = 1_000_000L

/** Halbe Füllung, wenn die Übung keinen Takt hat (Programme). */
private const val RESTING_FRACTION = 0.5f

/** Der Glossar-Eintrag, der die drei Stufen erklärt. */
private const val STUDY_TERM = "Studienlage"
