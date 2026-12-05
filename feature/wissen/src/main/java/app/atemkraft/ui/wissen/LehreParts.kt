package app.atemkraft.ui.wissen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.Atlas
import app.atemkraft.data.HistoryPoint
import app.atemkraft.data.LearnContent
import app.atemkraft.data.Pranayama
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.LorePattern
import app.atemkraft.domain.Reference
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.shortLabel
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.BulletList
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.ExpandRow
import app.atemkraft.ui.components.v3.GoButton
import app.atemkraft.ui.components.v3.LEADING_MAX_FONT_SCALE
import app.atemkraft.ui.components.v3.LinkRows
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.wissen.figure.PhaseCurve
import app.atemkraft.core.designsystem.R as DesignR

// Abschnitte der Yoga-Lehre v3 (RN-38), je einer ein Kapitel (2026-12-04); Inhalt und Kapitelseite stehen in LehreScreen.kt,
// die vāyus in LehreVayus.kt. Jeder Text kommt aus den Inhalten (eine Stelle je Text, TEXT-07).

/** Vier Phasen (RN-38 `#yl-phasen`): Kurve in `Lore` mit 1–4, darunter die Phasen mit Ziffer, Sanskrit und Bedeutung. */
@Composable
internal fun PhasesPart() {
    LehrePart(YogaLehre.PHASES) {
        PartNote(YogaLehre.phasesTeaser)
        PhaseCurve(Inset)
        val single = LocalDensity.current.fontScale >= LEADING_MAX_FONT_SCALE
        val rows = if (single) Atemlehre.phases.map { listOf(it) } else Atemlehre.phases.chunked(2)
        val numbered = Atemlehre.phases.withIndex().associate { (i, phase) -> phase to i + 1 }
        Column(Inset, verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
                    row.forEach { phase ->
                        LoreSection(Modifier.weight(1f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                                Text(
                                    stringResource(R.string.lehre_phase_item, numbered.getValue(phase), phase.name),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AtemColors.Text,
                                )
                                Text(italicSanskrit(phase.sanskrit), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Lore)
                                Text(italicSanskrit(phase.meaning), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Grundregeln (RN-38 `#yl-regeln`): je Regel die Rhythmuskurve (grau, ab Schrift 1,5 ohne) und der Satz mit fettem Kern;
 * dann *samāna* und der Prüfstein als Abschnitt der Lehre.
 */
@Composable
internal fun RulesPart() {
    LehrePart(YogaLehre.RULES) {
        PartNote(Atemlehre.rulesTeaser)
        val bold = SpanStyle(fontWeight = MaterialTheme.typography.titleSmall.fontWeight, color = AtemColors.Text)
        Column(Inset, verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
            Atemlehre.rules.forEachIndexed { i, (lead, rest) ->
                RuleRow(
                    RULE_PATTERNS.getOrNull(i),
                    buildAnnotatedString {
                        withStyle(bold) { append(italicSanskrit(lead)) }
                        append(italicSanskrit(rest))
                    },
                )
            }
            RuleRow(SAMANA_PATTERN, italicSanskrit(Atemlehre.samanaNote))
            LoreSection {
                Body(Atemlehre.rulesCheck)
            }
        }
    }
}

/** Eine Regel: Rhythmuskurve des Musters [patternId] (falls es sie gibt) und [text]. */
@Composable
private fun RuleRow(patternId: String?, text: AnnotatedString) {
    val rhythm = remember(patternId) { patternId?.let(Atemlehre::pattern)?.breathRhythm() }
    Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.Top) {
        if (rhythm != null && LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE) RhythmLine(rhythm)
        Text(text, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, modifier = Modifier.weight(1f))
    }
}

/**
 * Grundlagen (RN-38 `#yl-grund`): Lehre und Studien gemischt; je Thema eine aufklappbare Zeile mit seinem Satz, Lehre mit
 * Raute. Aufgeklappt die Absätze (bei Lehre mit Linie links und Textstelle). Sicherheit steht vollständig.
 */
@Composable
internal fun BasicsPart(page: LehrePage) {
    LehrePart(YogaLehre.BASICS) {
        PartNote(Pranayama.topicsTeaser + " " + stringResource(R.string.lehre_basics_note))
        Column {
            Pranayama.topics.forEachIndexed { i, topic ->
                val lore = isLoreTopic(topic.source)
                ExpandRow(
                    title = topic.title,
                    meta = topic.teaser,
                    expanded = page.isOpen(LehreReading.KIND_TOPIC, topic.id),
                    onExpandedChange = { page.setOpen(LehreReading.KIND_TOPIC, topic.id, it) },
                    spoken = spokenOf(topic.title, if (lore) stringResource(R.string.lehre_lore) else null, topic.teaser),
                    divider = i > 0,
                    titleMark = if (lore) ({ Mark(TocMark.DIAMOND) }) else null,
                ) {
                    if (lore) {
                        LoreSection {
                            topic.paragraphs.forEach { Body(it) }
                            topic.source?.let { Source(it) }
                        }
                    } else {
                        topic.paragraphs.forEach { Body(it) }
                    }
                }
            }
        }
    }
}

/**
 * Techniken (RN-38 `#yl-tech`): sieben zum Üben – Zeile mit Name, Sanskrit und „Üben ›“ (zur Tafel; Viloma mit I und II;
 * Feueratmung mit Warnmarke), aufgeklappt die Lehre mit Textstelle und der Hinweis auf die Tafel. Darunter „Zum Verstehen,
 * ohne Übung“ (Lehre, So geht’s, Studien, Sicherheit) und der Weg zur Energetik.
 */
@Composable
internal fun TechniquesPart(page: LehrePage) {
    LehrePart(YogaLehre.TECHNIQUES) {
        PartNote(stringResource(R.string.lehre_techniques_note))
        val resources = LocalResources.current
        val stacked = LocalDensity.current.fontScale >= LEADING_MAX_FONT_SCALE
        Column {
            practiceTechniques().forEachIndexed { i, row ->
                val buttons: @Composable () -> Unit = {
                    Row(Modifier.padding(end = AtemSpace.Inner), horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                        row.practice.forEach { exercise ->
                            val word = practiceWord(row, exercise)
                            GoButton(
                                label = label(word ?: resources.getString(R.string.lehre_practice)),
                                spoken = resources.getString(
                                    if (exercise.intense) R.string.lehre_practice_spoken_intense else R.string.lehre_practice_spoken,
                                    exercise.name,
                                ),
                                onClick = { page.actions.onExercise(exercise.id, exercise.name) },
                            )
                        }
                    }
                }
                ExpandRow(
                    title = row.title,
                    meta = row.meta,
                    expanded = page.isOpen(LehreReading.KIND_TECHNIQUE, row.technique.id),
                    onExpandedChange = { page.setOpen(LehreReading.KIND_TECHNIQUE, row.technique.id, it) },
                    spoken = spokenOf(row.title, row.meta, if (row.intense) stringResource(DesignR.string.v3_intense) else null),
                    intense = row.intense,
                    divider = i > 0,
                    trailing = if (stacked) null else buttons,
                    // Bei großer Schrift direkt unter dem Namen, vor dem aufgeklappten Text (nah an der Technik, auch für TalkBack).
                    below = if (stacked) ({ Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { buttons() } }) else null,
                ) {
                    TechniqueLore(row)
                    Text(stringResource(R.string.lehre_on_plate), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                }
            }
        }
        SectionHeader(stringResource(R.string.lehre_understand))
        Column {
            understandingTechniques().forEachIndexed { i, row ->
                ExpandRow(
                    title = row.title,
                    meta = row.meta,
                    expanded = page.isOpen(LehreReading.KIND_TECHNIQUE, row.technique.id),
                    onExpandedChange = { page.setOpen(LehreReading.KIND_TECHNIQUE, row.technique.id, it) },
                    spoken = spokenOf(row.title, row.meta),
                    divider = i > 0,
                ) {
                    TechniqueLore(row)
                    Labeled(stringResource(R.string.lehre_how)) { Body(row.technique.howTo, AtemColors.Text2) }
                    StudiesBox(Pranayama.studiesOf(row.technique))
                    Labeled(stringResource(R.string.lehre_safety)) { Body(Pranayama.safetyOf(row.technique)) }
                }
            }
            ListRow(
                title = stringResource(R.string.lehre_body),
                meta = stringResource(R.string.lehre_body_meta),
                onClick = page.actions.onEnergetics,
                divider = true,
            )
        }
    }
}

/** Lehre einer Technik: Abschnitt der Lehre mit Text und Textstelle, dazu die Aussprache. */
@Composable
private fun TechniqueLore(row: LehreTechnique) {
    LoreSection {
        Body(row.technique.tradition)
        row.technique.source?.let { Source(it) }
    }
    row.technique.pronunciation?.let { Source(stringResource(R.string.lehre_pronunciation, it)) }
}

/**
 * Die Muster (RN-38 `#yl-muster`): elf Zeilen mit grauer Rhythmuskurve (keine Atemfigur), Name, Sanskrit und Takt;
 * aufgeklappt die Karte ([PatternCard]). Ein Sprung aus Tafel oder Editor öffnet seine Karte (`LehreKapitelScreen.focus`).
 */
@Composable
internal fun PatternsPart(page: LehrePage) {
    LehrePart(YogaLehre.PATTERNS) {
        PartNote(YogaLehre.patternsTeaser)
        Column {
            Atemlehre.patterns.forEachIndexed { i, pattern ->
                val rhythm = remember(pattern.id) { pattern.breathRhythm() }
                val meta = patternMeta(pattern)
                ExpandRow(
                    title = pattern.title,
                    meta = meta,
                    expanded = page.isOpen(LehreReading.KIND_PATTERN, pattern.id),
                    onExpandedChange = { page.setOpen(LehreReading.KIND_PATTERN, pattern.id, it) },
                    spoken = spokenOf(pattern.title, meta, if (pattern.caution) stringResource(DesignR.string.v3_intense) else null),
                    modifier = Modifier.jumpPlace(page.jumps, pattern.id),
                    headModifier = Modifier.jumpFocus(page.jumps, pattern.id),
                    intense = pattern.caution,
                    divider = i > 0,
                    leading = { RhythmLine(rhythm) },
                ) {
                    val links = remember(pattern.id) { practiceLinks(pattern.exerciseIds) }
                    PatternCard(pattern, links, onLink = { page.open(it) })
                }
            }
        }
    }
}

/**
 * Inhalt einer Muster-Karte (aufgeklappt in „Die Muster“, als Blatt über dem Muster-Editor, [LorePatternSheet]): Lehre und
 * „Typisch“ (Linie der Lehre), Warnung, Kasten „Studien“ (im Blatt, [inSheet], ohne eigene Fläche: Sein Grund ist dieselbe),
 * „Üben mit“ ([links]: Kurz-Tafeln und das Blatt Muster des Tages, [onLink]) und was in der App gilt.
 */
@Composable
internal fun PatternCard(pattern: LorePattern, links: List<PracticeLink>, onLink: (PracticeLink) -> Unit, inSheet: Boolean = false) {
    LoreSection {
        Body(pattern.teaching)
        Body(stringResource(R.string.lehre_typical, pattern.typical), AtemColors.Text2)
        pattern.origin?.let { Source(it) }
    }
    pattern.warning?.let { CautionLine(it) }
    StudiesBox(pattern.studies, boxed = !inSheet)
    if (links.isNotEmpty()) {
        Labeled(stringResource(R.string.lehre_practice_with)) { PracticeChips(links, onLink) }
    }
    pattern.appNote?.let { Body(it, AtemColors.Text2) }
}

/** Ein Verweis aus „Üben mit“: eine Übung öffnet die Kurz-Tafel, das Muster des Tages sein Blatt. */
private fun LehrePage.open(link: PracticeLink) {
    when (link) {
        is PracticeLink.Exercise -> actions.onExercise(link.exercise.id, link.exercise.name)
        PracticeLink.Daily -> actions.onDaily()
    }
}

/** Übungen als Verweis-Zeilen (Kurz-Tafel) und das Muster des Tages (Blatt über der Lehre); nie als Pille (E-11). */
@Composable
private fun PracticeChips(links: List<PracticeLink>, onClick: (PracticeLink) -> Unit) {
    val resources = LocalResources.current
    LinkRows(
        items = links,
        label = {
            when (it) {
                is PracticeLink.Exercise -> AnnotatedString(it.exercise.label)
                PracticeLink.Daily -> AnnotatedString(resources.getString(R.string.lehre_daily))
            }
        },
        spoken = {
            when (it) {
                is PracticeLink.Exercise -> resources.getString(
                    if (it.exercise.intense) R.string.koerper_exercise_open_intense else R.string.koerper_exercise_open,
                    it.exercise.name,
                )

                PracticeLink.Daily -> resources.getString(R.string.lehre_daily_spoken)
            }
        },
        onClick = onClick,
    )
}

/**
 * Weitere Einflüsse (RN-38 `#yl-einfl`): Atemweg, Tageszeit, Typ als Abschnitt der Lehre (Übungen des Atemwegs als Verweis-Zeilen),
 * dann das Zitat mit Textstelle.
 */
@Composable
internal fun InfluencesPart(page: LehrePage) {
    LehrePart(YogaLehre.INFLUENCES) {
        PartNote(Atemlehre.influencesTeaser)
        LoreSection(Inset) {
            Atemlehre.influences.forEach { influence ->
                Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                    SubHead(influence.label)
                    Body(influence.text)
                    val links = remember(influence.label) { practiceLinks(influence.exerciseIds) }
                    if (links.isNotEmpty()) PracticeChips(links, onClick = { page.open(it) })
                }
            }
        }
        LoreSection(Inset) { Body(Atemlehre.influencesQuote) }
    }
}

/** Quellen (RN-38 `#yl-quellen`): klassische Texte und die Studien beider früheren Seiten (Kurzform, Zitat, Kennung). */
@Composable
internal fun SourcesPart() {
    LehrePart(YogaLehre.SOURCES) {
        PartNote(YogaLehre.sourcesTeaser)
        Column {
            SectionHeader(stringResource(R.string.lehre_sources_texts))
            BulletList(YogaLehre.textSources, Inset)
        }
        Column {
            SectionHeader(stringResource(R.string.lehre_sources_studies))
            // Unter dem Kopf etwas Luft, damit Kopf und erster Titel (beide fett) nicht aneinanderkleben.
            Column(Inset.padding(top = AtemSpace.Inner), verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
                YogaLehre.studyRefs.forEach { ref -> StudyRef(ref) }
            }
        }
    }
}

/** Eine Studie der Quellen: Kurzform als Zeilentitel (`titleSmall`), darunter Zitat und Kennung leise. */
@Composable
private fun StudyRef(ref: Reference) {
    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        Text(ref.shortLabel(), style = MaterialTheme.typography.titleSmall, color = AtemColors.Text)
        Text(gluedDots(ref.citation), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        ref.identifier?.let { DotText(breakable(it), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3) }
    }
}

/**
 * Woher das Atmen kommt (RN-38 `#yl-zeit`): Legende (Raute Lehre, Kreis Forschung), dann fünf Punkte auf einer Linie – Zeit,
 * bei Forschung die Studienlage der Übung, was geschah, Quelle und der Weg (Abschnitt, „Üben ›“ oder „Lesen ›“).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HistoryPart(page: LehrePage) {
    LehrePart(YogaLehre.HISTORY) {
        PartNote(LearnContent.historyTeaser)
        FlowRow(Inset, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
            Legend(TocMark.DIAMOND, stringResource(R.string.lehre_lore))
            Legend(TocMark.CIRCLE, stringResource(R.string.lehre_research))
        }
        val lineColor = AtemColors.Line
        Column(
            Inset.drawBehind {
                val x = AtemDimens.IconMark.toPx() / 2
                val w = AtemDimens.BorderControl.toPx()
                drawLine(lineColor, Offset(x, AtemDimens.IconMark.toPx()), Offset(x, size.height - AtemDimens.IconMark.toPx()), w)
            },
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Row),
        ) {
            LearnContent.history.forEach { HistoryItem(it, page) }
        }
    }
}

@Composable
private fun Legend(mark: TocMark, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        Mark(mark)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/** Ein Punkt des Zeitstrahls; die Zeit sagt TalkBack mit „Lehre“ bzw. „Forschung“. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HistoryItem(point: HistoryPoint, page: LehrePage) {
    val eraStyle = MaterialTheme.typography.bodyMedium
    val era = stringResource(if (point.research) R.string.lehre_era_research else R.string.lehre_era_lore, point.eraSpoken ?: point.era)
    Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.Top) {
        Box(Modifier.heightIn(min = lineHeightOf(eraStyle)), contentAlignment = Alignment.Center) {
            Mark(if (point.research) TocMark.CIRCLE else TocMark.DIAMOND)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), itemVerticalAlignment = Alignment.CenterVertically) {
                Text(point.era, style = eraStyle, color = AtemColors.Text3, modifier = Modifier.semantics { contentDescription = era })
                historyEvidence(point)?.let { EvidenceMark(it, withWord = true) }
            }
            Text(italicSanskrit(point.title), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            val link = remember(point.era) { historyLink(point) }
            val stacked = LocalDensity.current.fontScale >= LEADING_MAX_FONT_SCALE
            if (stacked || link == null) {
                Source(point.source)
                link?.let { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) { HistoryButton(it, page) } }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    Source(point.source, Modifier.weight(1f))
                    HistoryButton(link, page)
                }
            }
        }
    }
}

/** Weg eines Punkts: ein Kapitel („*vāyus* ›“, „Phasen ›“, an Stelle dieses Kapitels), „Üben ›“ oder „Lesen ›“. */
@Composable
private fun HistoryButton(link: HistoryLink, page: LehrePage) {
    when (link) {
        is HistoryLink.Section -> {
            val title = sectionTitle(link.anchor)
            val word = when (link.anchor) {
                YogaLehre.VAYUS -> YogaLehre.vayusLink
                YogaLehre.PHASES -> stringResource(R.string.lehre_history_phases)
                else -> title
            }
            GoButton(label(word), stringResource(R.string.lehre_jump, title.withoutMarks()), { page.actions.onChapter(link.anchor) })
        }

        is HistoryLink.Practice -> GoButton(
            label(stringResource(R.string.lehre_practice)),
            stringResource(R.string.lehre_practice_spoken, link.exercise.name),
            { page.actions.onExercise(link.exercise.id, link.exercise.name) },
        )

        is HistoryLink.Read -> GoButton(
            label(stringResource(R.string.lehre_read)),
            stringResource(R.string.lehre_read_spoken, link.exercise.name),
            { page.actions.onExercise(link.exercise.id, link.exercise.name) },
        )
    }
}

/**
 * „Begriffe ›“ als Zeile mit der Zeile aus den Inhalten (Sanskrit kursiv): in Wissen unter der Lehre, am Ende des Inhalts und
 * des letzten Kapitels (RN-38 `.yl-ende`). Linie oben nur mit [divider].
 */
@Composable
internal fun TermsRow(onTerms: () -> Unit, divider: Boolean = true) {
    ListRow(
        title = stringResource(R.string.wissen_terms),
        onClick = onTerms,
        divider = divider,
        metaContent = { Text(italicSanskrit(Atlas.termsMeta), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2) },
    )
}

/** Fließtext der Lese-Seiten `bodyLarge` 16/24 (Sanskrit kursiv; Entscheid des Eigentümers 2026-12-05: Fließtext 16). */
@Composable
internal fun Body(text: String, color: Color = AtemColors.Text) {
    Text(italicSanskrit(text), style = MaterialTheme.typography.bodyLarge, color = color)
}

/** Textstelle oder Quelle in `Text3`. */
@Composable
internal fun Source(text: String, modifier: Modifier = Modifier) {
    Text(italicSanskrit(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = modifier)
}

/**
 * Ein Unterkopf über einem Inhalt („So geht’s“, „Sicherheit“, „Üben mit“): `titleSmall` 16 fett als Überschrift, wie der
 * Name eines Teils der Lehre („Atemweg“) – kein Gruppenlabel in Versalien mehr (12 sp wäre neben Knopf und Fließtext die
 * fünfte Größe, Gate `GROESSEN`).
 */
@Composable
internal fun Labeled(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        SubHead(label)
        content()
    }
}

/** Unterkopf `titleSmall` in [AtemColors.Text] als Überschrift (Sanskrit kursiv). */
@Composable
internal fun SubHead(text: String, modifier: Modifier = Modifier) {
    Text(italicSanskrit(text), style = MaterialTheme.typography.titleSmall, color = AtemColors.Text, modifier = modifier.semantics { heading() })
}

/** Trennpunkte im Zitat mit geschützten Leerzeichen (eine Zeile beginnt nie mit „·“). */
private fun gluedDots(text: String): String = text.replace(DOT_SEPARATOR, " · ")

/** Eine Kennung (DOI, PMID) mit Umbruchstellen nach „/“ und „.“ (Leerzeichen ohne Breite), wie auf der Tafel (LAYOUT-03). */
private fun breakable(text: String): String = BREAK_AFTER.replace(text) { "${it.value}​" }

private val BREAK_AFTER = Regex("""[/.](?=[\p{L}\p{N}])""")
