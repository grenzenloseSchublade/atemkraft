package app.atemkraft.ui.tafel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.DOT_SPLIT
import app.atemkraft.domain.MechanicsHolds
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.Situation
import app.atemkraft.domain.formatDecimal
import app.atemkraft.domain.shortLabel
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.tafel.R
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BulletList
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.LinkChipRow
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.MechanicsCurve
import app.atemkraft.ui.components.v3.PlateLabel
import app.atemkraft.ui.components.v3.PlateSection
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.evidenceWord
import app.atemkraft.ui.components.v3.familyName
import app.atemkraft.ui.components.v3.feelingWord
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.practicedWhen
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Fließtext der Tafel aus den Inhalten: Sanskrit kursiv ([italicSanskrit]) und jeder Trennpunkt an beide Nachbarwörter
 * gebunden („aus · langsam“ bricht nie am Punkt), damit keine Zeile mit „·“ beginnt oder endet (TEXT-10, LAYOUT-03).
 */
internal fun plateText(text: String): AnnotatedString = italicSanskrit(glued(text))

/** [text] mit geschützten Leerzeichen um jeden Trennpunkt (für Listen aus `String`). */
internal fun glued(text: String): String = DOT_SPLIT.replace(text, GLUED_DOT)

/**
 * Eine Kennung (DOI, PMID) mit Umbruchstellen nach „/“ und „.“ (Leerzeichen ohne Breite): Maschinen-Ketten wie
 * „10.1002/14651858.CD001277.pub4“ bieten dem Umbruch sonst keine Stelle und brächen bei großer Schrift mitten im
 * Wort (LAYOUT-03). Sichtbar und für TalkBack bleibt die Kennung gleich.
 */
internal fun breakableIdentifier(text: String): String = BREAK_AFTER.replace(text) { "${it.value}$ZERO_WIDTH_SPACE" }

private const val GLUED_DOT = "\u00A0·\u00A0"
private const val ZERO_WIDTH_SPACE = '\u200B'
private val BREAK_AFTER = Regex("""[/.](?=[\p{L}\p{N}])""")

/** Kicker über dem Namen: „Tafel · Ausgleichen“, „Tafel · Eigenes Muster“, „Tafel · Gewohnheit“. */
@Composable
internal fun kickerText(head: TafelHead): String = when (head.kind) {
    TafelKind.EXERCISE -> stringResource(R.string.tafel_kicker, familyName(head.family))
    TafelKind.PATTERN -> stringResource(R.string.tafel_kicker_own)
    TafelKind.HABIT -> stringResource(R.string.tafel_kicker_habit)
}

/** Wie eine Runde hält: „ohne Halten“, „mit Halten“, „Halten offen“. */
@Composable
internal fun holdsWord(holds: MechanicsHolds): String = stringResource(
    when (holds) {
        MechanicsHolds.NONE -> R.string.tafel_meta_hold_none
        MechanicsHolds.FIXED -> R.string.tafel_meta_hold_fixed
        MechanicsHolds.OPEN -> R.string.tafel_meta_hold_open
    },
)

/**
 * Meta unter dem Namen (`.tv-meta`): Teile mit Trennpunkt, Sanskrit kursiv; „angepasst“ in Glut (RN-15 #angepasst).
 * Passt sie nicht in eine Zeile, steht jeder Teil auf einer eigenen (nie „·“ am Zeilenende, TEXT-10).
 */
@Composable
internal fun MetaLine(meta: TafelMeta, adjusted: Boolean, modifier: Modifier = Modifier) {
    val parts: List<AnnotatedString> = buildList {
        when (meta) {
            is TafelMeta.Sanskrit -> {
                add(italicSanskrit(meta.sanskrit))
                meta.word?.let { add(AnnotatedString(it)) }
            }

            is TafelMeta.PerMinute -> {
                add(AnnotatedString(stringResource(R.string.tafel_meta_per_minute, meta.breaths.formatDecimal())))
                add(AnnotatedString(holdsWord(meta.holds)))
            }

            is TafelMeta.Pattern -> {
                add(AnnotatedString(meta.millis.joinToString("-") { (it / MILLIS_PER_SECOND).formatDecimal() }))
                add(AnnotatedString(holdsWord(meta.holds)))
            }

            is TafelMeta.Rounds -> {
                add(AnnotatedString(pluralStringResource(R.plurals.tafel_rounds, meta.rounds, meta.rounds)))
                add(AnnotatedString(holdsWord(meta.holds)))
            }

            TafelMeta.Habit -> stringResource(R.string.tafel_meta_habit).split(DOT_SEPARATOR.trim()).forEach { add(AnnotatedString(it.trim())) }
        }
        if (adjusted) {
            add(buildAnnotatedString { withStyle(SpanStyle(color = AtemColors.Ember)) { append(stringResource(DesignR.string.v3_adjusted)) } })
        }
    }
    val style = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val one = buildAnnotatedString {
            parts.forEachIndexed { i, part ->
                if (i > 0) append(DOT_SEPARATOR)
                append(part)
            }
        }
        val fits = measurer.measure(one, style, softWrap = false, maxLines = 1).size.width <= constraints.maxWidth
        val shown = if (fits) {
            one
        } else {
            buildAnnotatedString {
                parts.forEachIndexed { i, part ->
                    if (i > 0) append('\n')
                    append(part)
                }
            }
        }
        Text(shown, style = style, color = AtemColors.Text2)
    }
}

/** Mechanik (RN-3): Kurve im echten Takt; angepasste Phasen rechts („angepasst: aus 7 s“, RN-15 #angepasst). */
@Composable
internal fun MechanicSection(section: TafelSection.Mechanic, running: Boolean) {
    val changed = section.changed.map { phase ->
        val word = stringResource(
            when (phase.type) {
                PhaseType.INHALE -> DesignR.string.v3_mech_in
                PhaseType.EXHALE -> DesignR.string.v3_mech_out
                else -> DesignR.string.v3_mech_hold
            },
        )
        stringResource(R.string.tafel_mechanics_changed_part, word, phase.seconds)
    }
    PlateSection(
        label = stringResource(R.string.tafel_mechanics),
        trailing = if (changed.isEmpty()) {
            null
        } else {
            {
                Text(
                    stringResource(R.string.tafel_mechanics_changed, changed.joinToString(DOT_SEPARATOR)),
                    style = MaterialTheme.typography.labelMedium,
                    color = AtemColors.Ember,
                )
            }
        },
    ) {
        MechanicsCurve(section.mechanics, running = running)
    }
}

/** Anleitung in Worten (bei Gewohnheiten „So geht’s“); nach einer Anpassung der Phasen der Satz zur Mechanik (SA-03). */
@Composable
internal fun InstructionSection(section: TafelSection.Instruction) {
    PlateSection(stringResource(if (section.habit) R.string.tafel_how else R.string.tafel_instruction)) {
        Text(plateText(section.text), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        if (section.adjustedNote) {
            Text(stringResource(R.string.tafel_adjusted_note), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        }
    }
}

/** Hinweise & Sicherheit einer nicht-intensiven Übung als ruhige Liste (Warnfarbe bleibt den intensiven, RN-47). */
@Composable
internal fun SafetySection(section: TafelSection.Safety) {
    PlateSection(stringResource(R.string.tafel_safety)) { BulletList(section.cautions.map(::glued)) }
}

/**
 * Studienlage (RN-3, RN-15): Marke rechts, der Satz aus den Inhalten, die Kurzquellen, „Was heißt ‚…‘?“ zum Blatt
 * (RN-48) und die Vertiefung hinter „Mehr dazu“. Muster haben keine Marke (TEXT-07).
 */
@Composable
internal fun StudiesSection(section: TafelSection.Studies, onEvidence: () -> Unit) {
    var more by rememberSaveable { mutableStateOf(false) }
    PlateSection(
        label = stringResource(R.string.tafel_studies),
        trailing = section.level?.let { level -> { EvidenceMark(level) } },
    ) {
        Text(plateText(section.teaser), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        if (section.sources.isNotEmpty()) {
            DotText(section.sources.joinToString(DOT_SEPARATOR), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
        }
        section.level?.let { level -> TextLink(stringResource(R.string.tafel_studies_what, evidenceWord(level)), onClick = onEvidence) }
        section.detail?.let { detail ->
            Disclosure(stringResource(R.string.tafel_more), expanded = more, onExpandedChange = { more = it })
            if (more) Text(plateText(detail), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
        }
    }
}

/**
 * Lehre (RN-3, RN-49): Marke ◇ „Lehre · nicht untersucht“ in der Lehre-Farbe als Überschrift, der Text mit Linie
 * links (nie in einer Farbe der Studienlage), die Vertiefung hinter „Mehr dazu“, die Quelle der Lehre und „Mehr in der
 * Yoga-Lehre ›“ zur Karte.
 */
@Composable
internal fun LoreSectionView(section: TafelSection.Lore, onLore: (String) -> Unit) {
    var more by rememberSaveable { mutableStateOf(false) }
    PlateSection(stringResource(DesignR.string.v3_lore_mark), style = PlateLabel.LORE) {
        LoreSection {
            Text(plateText(section.lore.teaser), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            if (section.lore.detail.isNotBlank()) {
                Disclosure(stringResource(R.string.tafel_more), expanded = more, onExpandedChange = { more = it })
                if (more) Text(plateText(section.lore.detail), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
            }
            section.lore.source?.let { Text(plateText(it), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3) }
        }
        section.patternId?.let { id -> TextLink(stringResource(R.string.tafel_lore_more), onClick = { onLore(id) }) }
    }
}

/** Das kurze Wort eines Begriffs („HRV – Herzratenvariabilität“ → „HRV“), wie die Pillen der Tafel es zeigen. */
internal fun shortTermName(name: String): String = name.split(" – ", " / ", DOT_SEPARATOR).first()

/** Begriffe (RN-3): je Begriff eine Pille, ein Tipp öffnet das Blatt (RN-37). */
@Composable
internal fun TermsSection(section: TafelSection.Terms, onTerm: (String) -> Unit) {
    val resources = LocalResources.current
    PlateSection(stringResource(R.string.tafel_terms)) {
        LinkChipRow(
            items = section.terms,
            label = { italicSanskrit(shortTermName(it.name)) },
            spoken = { resources.getString(R.string.tafel_term_open, shortTermName(it.name).withoutMarks()) },
            onClick = { onTerm(it.name) },
        )
    }
}

/** Quellen (RN-15): Kurzform fett, das ganze Zitat, die Kennung (bricht nur an ihrem Punkt um). */
@Composable
internal fun SourcesSection(section: TafelSection.Sources) {
    PlateSection(stringResource(R.string.tafel_sources)) {
        Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap)) {
            section.references.forEach { ref ->
                Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
                    Text(ref.shortLabel(), style = MaterialTheme.typography.labelLarge, color = AtemColors.Text)
                    Text(glued(ref.citation), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                    ref.identifier?.let { DotText(breakableIdentifier(it), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3) }
                }
            }
        }
    }
}

/** Ein Verweis unter „Siehe auch“. */
private sealed interface SeeAlsoItem {
    data class Exercise(val id: String, val name: String) : SeeAlsoItem

    data class Anlass(val situation: Situation, val label: String) : SeeAlsoItem

    data class Shape(val shape: BreathShape) : SeeAlsoItem
}

/** Siehe auch (RN-3, RN-15, RN-17, RN-49): verwandte Übung, Anlass, Atemform als Pillen. */
@Composable
internal fun LinksSection(section: TafelSection.Links, actions: TafelActions) {
    val resources = LocalResources.current
    val items = buildList {
        section.related?.let { add(SeeAlsoItem.Exercise(it.id, tafelName(it))) }
        section.situation?.let { add(SeeAlsoItem.Anlass(it.situation, it.shortLabel)) }
        section.shape?.let { add(SeeAlsoItem.Shape(it)) }
    }
    val shapeWords = BreathShape.entries.associateWith { shapeWord(it) }
    PlateSection(stringResource(R.string.tafel_see_also), style = PlateLabel.QUIET) {
        LinkChipRow(
            items = items,
            label = { item ->
                when (item) {
                    is SeeAlsoItem.Exercise -> italicSanskrit(item.name)
                    is SeeAlsoItem.Anlass -> AnnotatedString(resources.getString(R.string.tafel_see_also_anlass, item.label))
                    is SeeAlsoItem.Shape -> AnnotatedString(shapeWords.getValue(item.shape))
                }
            },
            spoken = { item ->
                when (item) {
                    is SeeAlsoItem.Exercise -> resources.getString(R.string.tafel_see_also_exercise_spoken, item.name)
                    is SeeAlsoItem.Anlass -> resources.getString(R.string.tafel_see_also_anlass_spoken, item.label)
                    is SeeAlsoItem.Shape -> resources.getString(R.string.tafel_see_also_shape_spoken, shapeWords.getValue(item.shape))
                }
            },
            onClick = { item ->
                when (item) {
                    is SeeAlsoItem.Exercise -> actions.onExercise(item.id, item.name)
                    is SeeAlsoItem.Anlass -> actions.onAnlass(item.situation)
                    is SeeAlsoItem.Shape -> actions.onShape(item.shape)
                }
            },
        )
    }
}

/** Das Wort einer Atemform auf der Tafel (RN-3 „Ohne Halten“, RN-49 „Mit Halten“). */
@Composable
private fun shapeWord(shape: BreathShape): String = stringResource(
    when (shape) {
        BreathShape.EVEN -> R.string.tafel_shape_even
        BreathShape.LONG_EXHALE -> R.string.tafel_shape_long_exhale
        BreathShape.HOLD -> R.string.tafel_shape_hold
        BreathShape.STEPS -> R.string.tafel_shape_steps
        BreathShape.STRONG -> R.string.tafel_shape_strong
    },
)

/**
 * „Zuletzt geübt: Sonntag, 07:15“ mit „danach ruhiger“ bzw. „noch ohne Befinden“ (RN-3, RN-15): die neueste Sitzung,
 * nie eine Summe (SEC-LEGAL-04). Ohne Link, bis das Logbuch kommt (Scheibe Meins). Ein Stopp mit gesprochener Zeit.
 */
@Composable
internal fun LastSection(section: TafelSection.Last, nowMs: Long) {
    val (shown, spoken) = practicedWhen(section.startedAtEpochMs, nowMs)
    val title = stringResource(R.string.tafel_last, shown)
    val after = section.feeling?.let { stringResource(R.string.tafel_last_feeling, feelingWord(it)) } ?: stringResource(R.string.tafel_last_no_feeling)
    val name = stringResource(R.string.tafel_last, spoken) + ", " + after
    val oneStop = Modifier.clearAndSetSemantics { contentDescription = name } // Abweichung A11Y-02: ein Stopp, die Zeit ausgeschrieben statt „07:15“
    Band(oneStop) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
        Text(after, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/**
 * „Beginnen · 10 min + 5 min Stille“ bzw. „Beginnen · 8 Runden · ohne Stille“ und der gesprochene Name („Resonanz-Atmung
 * beginnen, 10 Minuten, danach 5 Minuten Stille“), aus derselben Anpassung wie Mechanik und Plan.
 */
@Composable
internal fun startTexts(start: TafelStart, name: String): Pair<String, String> {
    val (shown, spokenValue) = startValue(start)
    val spoken = stringResource(R.string.tafel_start_spoken, name, spokenValue)
    return stringResource(R.string.tafel_start, shown) to if (start.adjusted) stringResource(DesignR.string.v3_adjusted_spoken, spoken) else spoken
}

/**
 * Wert der Zeile „Anpassen · 10 min + 5 min Stille ›“ (dieselben Wörter wie „Beginnen · …“, RN-16 „Gleiche
 * Beschriftung“) und ihr Name „Anpassen: 10 Minuten, danach 5 Minuten Stille“, nach einer Anpassung mit „Phasen
 * angepasst“ bzw. „angepasst“ (RN-15 #angepasst).
 */
@Composable
internal fun adjustTexts(start: TafelStart): Pair<String, String> {
    val (shown, spokenValue) = startValue(start)
    val spoken = stringResource(R.string.tafel_adjust_spoken, spokenValue)
    return shown to when {
        start.phasesAdjusted -> stringResource(R.string.tafel_adjust_spoken_phases, spoken)
        start.adjusted -> stringResource(DesignR.string.v3_adjusted_spoken, spoken)
        else -> spoken
    }
}

/** Der Wert von Startleiste und Blatt: sichtbar kurz („10 min + 5 min Stille“) und gesprochen ausgeschrieben. */
@Composable
private fun startValue(start: TafelStart): Pair<String, String> {
    val main = if (start.roundBased) pluralStringResource(R.plurals.tafel_rounds, start.rounds, start.rounds) else durationLabel(start.seconds, start.openEnded)
    val mainSpoken = when {
        !start.roundBased -> durationSpoken(start.seconds, start.openEnded)
        start.openEnded -> main
        else -> stringResource(R.string.tafel_start_spoken_about, main, durationSpoken(start.seconds))
    }
    val shown = when (start.silenceMinutes) {
        null -> main
        0 -> stringResource(R.string.tafel_start_no_silence, main)
        else -> stringResource(R.string.tafel_start_silence, main, start.silenceMinutes)
    }
    val spokenValue = when (val minutes = start.silenceMinutes) {
        null -> mainSpoken
        0 -> stringResource(R.string.tafel_start_spoken_no_silence, mainSpoken)
        else -> stringResource(R.string.tafel_start_spoken_silence, mainSpoken, pluralStringResource(R.plurals.tafel_minutes_spoken, minutes, minutes))
    }
    return shown to spokenValue
}

/**
 * Der Satz nach ↺ (RN-31 #muster): „Anpassungen zurückgesetzt: wieder 10 min.“ bzw. „… wieder 8 Runden.“ – aus den
 * Vorgaben der Übung, damit er sich beim Zurücksetzen nicht noch einmal ändert (eine Ansage).
 */
@Composable
internal fun resetText(ready: TafelUiState.Ready): String? {
    val defaults = ready.adjustment?.defaults ?: return null
    val value = if (defaults.roundBased) {
        pluralStringResource(R.plurals.tafel_rounds, defaults.duration, defaults.duration)
    } else {
        stringResource(R.string.tafel_value_minutes, defaults.duration)
    }
    return stringResource(R.string.tafel_adjust_reset_done, value)
}

private const val MILLIS_PER_SECOND = 1000.0
