package app.atemkraft.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.PatternEdit
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePatternTemplates
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.FreeTemplate
import app.atemkraft.domain.UsualLimits
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.feature.editor.R
import app.atemkraft.ui.components.v3.AdjustStepRow
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.PlateLabel
import app.atemkraft.ui.components.v3.PlateSection
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.Stepper
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.selectedRowMark
import app.atemkraft.ui.components.v3.topLine
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlin.math.ceil
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Infozeile (Tafel RN-27 `.ed-info`): Startpunkt („Resonanz“, „Box“ …) oder „angepasst“, Länge eines Atemzugs und
 * Atemzüge pro Minute, bei einem intensiven Muster die Warnmarke „intensiv“ dahinter. Ein Knoten in Worten, ohne
 * Live-Region (die Ansage trägt das Werkzeug, A11Y-04). Bricht nur an ihren Punkten um.
 *
 * Während der Vorschau ([preview] läuft) steht dort die Phase, in der der Punkt gerade ist, und wie lange noch
 * („Halten voll · noch 3 s“, wie 2.11) – gesprochen nur die Phase, ohne Live-Region, damit nichts im Sekundentakt spricht.
 * Die Zeile setzt sich je Phase und Sekunde neu, nicht je Bild.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InfoLine(ready: EditorUiState.Ready, preview: EditorPreview? = null) {
    val pattern = ready.edit.pattern
    val running by remember(pattern, preview) {
        derivedStateOf { preview?.takeIf { it.playing }?.let { p -> p.phaseIndexIn(pattern).takeIf { it in pattern.phases.indices } } }
    }
    val remaining by remember(pattern, preview) {
        derivedStateOf { preview?.let { ceil(it.remainingMillisIn(pattern) / MILLIS_PER_SECOND).toInt().coerceAtLeast(1) } ?: 0 }
    }
    val start = ready.edit.template?.let { templateName(it) } ?: stringResource(R.string.editor_modified)
    val total = pattern.totalSeconds
    val rateText = pattern.breathsPerMinuteText()
    val phase = running
    val shown: String
    val spokenLine: String
    if (phase != null) {
        val label = pattern.labelAt(phase)
        shown = label + DOT_SEPARATOR + stringResource(R.string.editor_info_remaining, remaining)
        spokenLine = label
    } else {
        shown = listOf(start, stringResource(R.string.editor_info_breath, total), stringResource(R.string.editor_info_rate, rateText)).joinToString(DOT_SEPARATOR)
        val rate = if (rateText == "1") stringResource(R.string.editor_rate_one) else stringResource(R.string.editor_rate_spoken, rateText)
        spokenLine = stringResource(R.string.editor_info_spoken, start, pluralStringResource(R.plurals.editor_seconds_spoken, total, total), rate)
    }
    val spoken = if (pattern.isIntense) stringResource(R.string.editor_intense_spoken, spokenLine) else spokenLine
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, top = AtemSpace.Inner, bottom = AtemSpace.Row)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        DotText(shown, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        if (pattern.isIntense) CautionMark(stringResource(R.string.editor_intense))
    }
}

/** Name eines Startpunkts in v3: „Resonanz“ statt „4·6“ (RN-28), sonst wie die Vorlage. */
@Composable
internal fun templateName(template: FreeTemplate): String = if (template == FreePatternTemplates.all.first()) {
    stringResource(R.string.editor_template_resonance)
} else {
    template.label
}

/**
 * Werkzeug (Tafel RN-27 `.ed-werk`): die gewählte Phase („2. Halten voll“, höfliche Live-Region: Wählen, Einfügen und
 * Entfernen sagen sich einmal an), daneben der Stepper ihrer Sekunden und der Eimer (gesperrt mit Grund im Namen);
 * darunter „Nach Phase 2:“ und gleich breit „+ Ein“, „+ Halten“, „+ Aus“ (bei 12 Phasen gesperrt mit Grund). Passt die
 * Zeile nicht (große Schrift), stehen Stepper und Eimer unter dem Namen; die drei Knöpfe stehen dann untereinander.
 *
 * Ansagen (A11Y-04, je Wechsel eine): Der Wert des Steppers spricht nur nach einem Tipp auf ihn selbst, mit „intensiv“
 * bzw. „nicht mehr intensiv“, wenn das Muster dadurch kippt; Einfügen und Entfernen sagt die Zeile der Phase an („Halten
 * voll als Phase 3 eingefügt, 4 von 12 Phasen“), der Stepper schweigt dann.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Tools(edit: PatternEdit, actions: EditorActions) {
    val pattern = edit.pattern
    val index = edit.selected
    val phase = pattern.phases[index]
    val resources = LocalResources.current
    val notices = remember { ToolNotices() }
    val label = stringResource(R.string.editor_phase, index + 1, pattern.labelAt(index))
    val notice = notices.noticeFor(pattern, index)
    val seconds = phase.seconds
    val secondsSpoken = pluralStringResource(R.plurals.editor_seconds_spoken, seconds, seconds)
    val removable = edit.canRemove(index)
    fun change(before: FreePattern, after: FreePattern, text: String): String = when {
        before.isIntense == after.isIntense -> text
        after.isIntense -> resources.getString(R.string.editor_now_intense, text)
        else -> resources.getString(R.string.editor_not_intense, text)
    }
    Band {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.heightIn(min = AtemDimens.MinTouchTarget).padding(end = AtemSpace.Inner), contentAlignment = Alignment.CenterStart) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    color = AtemColors.Text,
                    modifier = Modifier.semantics {
                        contentDescription = notice ?: label
                        liveRegion = LiveRegionMode.Polite
                    },
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                Stepper(
                    value = stringResource(R.string.editor_seconds, seconds),
                    lessLabel = stringResource(if (seconds > FreePattern.MIN_SECONDS) R.string.editor_less else R.string.editor_less_limit),
                    moreLabel = stringResource(if (seconds < FreePattern.MAX_SECONDS) R.string.editor_more else R.string.editor_more_limit),
                    onLess = if (seconds > FreePattern.MIN_SECONDS) ({ notices.stepped(index, pattern, seconds - 1) { actions.onSeconds(index, seconds - 1) } }) else null,
                    onMore = if (seconds < FreePattern.MAX_SECONDS) ({ notices.stepped(index, pattern, seconds + 1) { actions.onSeconds(index, seconds + 1) } }) else null,
                    valueSpoken = notices.steppedFrom(index, pattern)?.let { before -> change(before, pattern, secondsSpoken) } ?: secondsSpoken,
                    announce = notice == null && notices.steppedFrom(index, pattern) != null,
                )
                AtemIconButton(
                    icon = AtemIcons.Delete,
                    contentDescription = when {
                        removable -> stringResource(R.string.editor_remove, index + 1)
                        pattern.phases.size <= FreePattern.MIN_PHASES -> stringResource(R.string.editor_remove_locked_count)
                        else -> stringResource(R.string.editor_remove_locked_kind)
                    },
                    onClick = {
                        val after = pattern.removed(index)
                        val at = index.coerceAtMost(after.phases.lastIndex)
                        notices.notice(after, at, change(pattern, after, resources.getString(R.string.editor_removed, index + 1, after.phases.size, FreePattern.MAX_PHASES)))
                        actions.onRemove(index)
                    },
                    enabled = removable,
                    tint = AtemColors.Text,
                )
            }
        }
        Text(
            stringResource(R.string.editor_after, index + 1),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text2,
            modifier = Modifier.semantics { contentDescription = resources.getString(R.string.editor_after_spoken, index + 1, pattern.labelAt(index)) },
        )
        val add = { type: FreePhaseType ->
            val after = pattern.inserted(index, type)
            val at = pattern.insertIndex(index)
            val text = resources.getString(R.string.editor_added, after.labelAt(at), at + 1, after.phases.size, FreePattern.MAX_PHASES)
            notices.notice(after, at, change(pattern, after, text))
            actions.onAdd(type)
        }
        EvenRow(slots = ADD_BUTTONS) {
            AddButton(R.string.editor_add_in, R.string.editor_add_in_spoken, edit.canAdd) { add(FreePhaseType.IN) }
            AddButton(R.string.editor_add_hold, R.string.editor_add_hold_spoken, edit.canAdd) { add(FreePhaseType.HOLD) }
            AddButton(R.string.editor_add_out, R.string.editor_add_out_spoken, edit.canAdd) { add(FreePhaseType.OUT) }
        }
    }
}

/** „+ Ein“ usw.: sichtbar kurz, gesprochen „Einatmen hinzufügen“; bei 12 Phasen gesperrt mit Grund. */
@Composable
private fun AddButton(label: Int, spoken: Int, enabled: Boolean, onClick: () -> Unit) {
    val name = stringResource(spoken)
    val description = if (enabled) name else stringResource(R.string.editor_add_locked, name)
    SecondaryButton(stringResource(label), onClick = onClick, enabled = enabled, modifier = Modifier.semantics { contentDescription = description })
}

/**
 * Ansagen des Werkzeugs (A11Y-04): [notice] merkt sich die Ansage zu Einfügen bzw. Entfernen samt Folge und gewählter
 * Phase danach – sie gilt nur, solange beide so bleiben. [stepped] merkt sich einen Tipp auf den Stepper (Phase, Folge
 * davor und danach): Nur dann spricht der Wert, und „intensiv“ bzw. „nicht mehr intensiv“ nur, wenn das Muster kippt.
 * Wählt man eine andere Phase, zieht an der Kurve oder fügt ein, wechselt der Wert still.
 */
@Stable
private class ToolNotices {
    private var last by mutableStateOf<Triple<FreePattern, Int, String>?>(null)
    private var step by mutableStateOf<Step?>(null)

    fun notice(after: FreePattern, selected: Int, text: String) {
        last = Triple(after, selected, text)
        step = null
    }

    fun noticeFor(pattern: FreePattern, selected: Int): String? = last?.takeIf { it.first == pattern && it.second == selected }?.third

    /** Ein Tipp auf den Stepper der Phase [index]: von [before] auf [seconds]; [apply] ändert den Stand. */
    fun stepped(index: Int, before: FreePattern, seconds: Int, apply: () -> Unit) {
        last = null
        step = Step(index, before, before.withSeconds(index, seconds))
        apply()
    }

    /** Die Folge vor dem eigenen Tipp, wenn [pattern] genau sein Ergebnis ist (Phase [index]); sonst null. */
    fun steppedFrom(index: Int, pattern: FreePattern): FreePattern? = step?.takeIf { it.index == index && it.after == pattern }?.before

    private data class Step(val index: Int, val before: FreePattern, val after: FreePattern)
}

/**
 * Hinweis „intensiv“ (Tafel RN-27 `.ed-warn`, Regeln RN-17), leise (Entscheid des Eigentümers 2026-12-05: „Warnblock
 * leiser/kleiner“): die Warnzeile „Intensiv“ als Überschrift ([CautionLine]), darunter **ein** Absatz in `bodyMedium`
 * [AtemColors.Text2] mit den Gründen ([FreePattern.intensityReasons]: Halten voll über 10 s, leer über 8 s, über 20 Atemzüge pro
 * Minute), ob vor dem Start der Sicherheitshinweis kommt, und dem Satz zu Schwindel – ohne Linie und ohne Aufzählung; die
 * Marke „intensiv“ der Infozeile steht schon oben. Nie Glut.
 */
@Composable
internal fun IntenseSection(ready: EditorUiState.Ready) {
    val pattern = ready.edit.pattern
    val reasons = pattern.intensityReasons()
    if (reasons.isEmpty()) return
    val lines = reasons.map { stringResource(R.string.editor_intense_reason, it.text.replaceFirstChar { c -> c.uppercase() }) } +
        listOfNotNull(stringResource(R.string.editor_intense_ask).takeIf { ready.askFirst }, FreePattern.DIZZINESS_SENTENCE)
    Band {
        CautionLine(stringResource(R.string.editor_intense_title), modifier = Modifier.semantics { heading() })
        Text(lines.joinToString(" "), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/**
 * Hinweis zu sehr langer Dauer oder sehr langen Phasen ([UsualLimits]): fragt nur, ob das so gewollt ist, sperrt nichts
 * (Eigentümer 2026-12-26). Langes Halten sagt schon [IntenseSection].
 */
@Composable
internal fun LongSection(ready: EditorUiState.Ready) {
    val longPhases = ready.edit.pattern.phases.any {
        (it.type == FreePhaseType.IN && it.seconds > UsualLimits.INHALE_S) || (it.type == FreePhaseType.OUT && it.seconds > UsualLimits.EXHALE_S)
    }
    val longMinutes = ready.edit.minutes > UsualLimits.MINUTES
    if (!longPhases && !longMinutes) return
    Band {
        if (longPhases) CautionLine(stringResource(R.string.editor_long_phases))
        if (longMinutes) CautionLine(stringResource(R.string.editor_long_minutes, UsualLimits.MINUTES))
    }
}

/**
 * Ablauf (Tafel RN-27 `.ed-ablauf`): Aufklapper „Ablauf · 3 von 12 Phasen · je ab 1 s“ (ab Werk zu – Entscheid des
 * Eigentümers 2026-12-05: Kurve und Werkzeug zeigen die Phasen schon; übersteht Drehen), darin je Phase eine Zeile (Nummer, Name, Sekunden) – ein Tipp wählt sie, synchron mit Kurve und Werkzeug; die
 * gewählte mit Fläche und Glut-Rand, ohne Häkchen (A11Y-03). Darunter, was mit neuen Phasen geschieht bzw. dass ein
 * bestehendes Muster selbst speichert.
 */
@Composable
internal fun SequenceSection(edit: PatternEdit, onSelect: (Int) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val pattern = edit.pattern
    Band {
        Disclosure(
            title = stringResource(R.string.editor_sequence),
            expanded = open,
            onExpandedChange = { open = it },
            meta = stringResource(R.string.editor_sequence_meta, pattern.phases.size, FreePattern.MAX_PHASES, FreePattern.MIN_SECONDS),
            metaSpoken = stringResource(R.string.editor_sequence_meta_spoken, pattern.phases.size, FreePattern.MAX_PHASES, FreePattern.MIN_SECONDS),
            modifier = Modifier.semantics { heading() },
        )
        DisclosureBody(open) {
            Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                pattern.phases.forEachIndexed { i, phase -> SequenceRow(i, pattern.labelAt(i), phase.seconds, i == edit.selected) { onSelect(i) } }
            }
            Text(
                stringResource(if (edit.savedId != null) R.string.editor_sequence_saved else R.string.editor_sequence_new),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text2,
            )
        }
    }
}

/** Eine Zeile des Ablaufs (`.ed-ph`): mindestens 48 dp, gewählt mit Fläche und Glut-Rand ([selectedRowMark], E-11). */
@Composable
private fun SequenceRow(index: Int, name: String, seconds: Int, selected: Boolean, onClick: () -> Unit) {
    val spoken = stringResource(R.string.editor_sequence_row, index + 1, name, pluralStringResource(R.plurals.editor_seconds_spoken, seconds, seconds))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .selectedRowMark(selected, color = AtemColors.Night, shape = MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = spoken }
            .padding(horizontal = AtemSpace.Row, vertical = AtemSpace.Inner),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
    ) {
        Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = AtemColors.Text3, modifier = Modifier.widthIn(min = AtemDimens.IconDefault))
        // Gleiche Rolle in beiden Zuständen: Die Auswahl zeigen Fläche und Rand, nie ein anderes Gewicht (TYPO-01).
        Text(name, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, modifier = Modifier.weight(1f))
        Text(stringResource(R.string.editor_seconds, seconds), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
    }
}

/**
 * „Danach Stille“ (2.11 W4): Stepper aus bzw. ab 1 min; die Vorgabe kommt aus den Einstellungen, eine eigene Wahl trägt
 * „angepasst“. Beim bestehenden Muster bleibt sie gespeichert (derselbe Wert wie auf seiner Tafel), im Entwurf gilt sie
 * für die Sitzung und kommt beim Speichern mit. Bis die Vorgabe gelesen ist, steht die Zeile nicht.
 */
@Composable
internal fun SilenceSection(ready: EditorUiState.Ready, onSilence: (Int) -> Unit) {
    val minutes = ready.silenceMinutes ?: return
    val range = AdjustLimits.SILENCE_MINUTES
    val value = if (minutes == 0) stringResource(R.string.editor_silence_off) else stringResource(R.string.editor_minutes, minutes)
    val spoken = if (minutes == 0) stringResource(R.string.editor_silence_off_spoken) else pluralStringResource(R.plurals.editor_minutes_spoken, minutes, minutes)
    Band {
        AdjustStepRow(
            label = stringResource(R.string.editor_silence),
            value = value,
            valueSpoken = spoken,
            lessLabel = stringResource(R.string.editor_silence_less),
            moreLabel = stringResource(R.string.editor_silence_more),
            onLess = if (minutes > range.first) ({ onSilence(minutes - 1) }) else null,
            onMore = if (minutes < range.last) ({ onSilence(minutes + 1) }) else null,
            hint = stringResource(R.string.editor_silence_hint),
            modified = ready.silenceChoice != null && ready.silenceChoice != ready.silenceDefault,
        )
    }
}

/**
 * Lehre (Tafel RN-27 `.ed-lehre`): die Marke „Lehre · nicht untersucht“ als Überschrift, die Einordnung des Musters
 * (Sanskrit kursiv), „Mehr dazu“ klappt das Detail auf, und je Karte der Yoga-Lehre ein Weg („*laṅghana* in der
 * Yoga-Lehre ›“, Übergang bis zur Scheibe Wissen).
 */
@Composable
internal fun LoreSectionView(exercise: Exercise, onLore: (String) -> Unit) {
    val lore = exercise.lore ?: return
    var more by rememberSaveable { mutableStateOf(false) }
    val cards = (listOf(lore.patternId) + lore.morePatternIds).mapNotNull(Atemlehre::pattern)
    PlateSection(stringResource(DesignR.string.v3_lore_mark), style = PlateLabel.LORE) {
        LoreSection {
            Text(italicSanskrit(lore.teaser), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            if (lore.detail.isNotBlank()) {
                Disclosure(stringResource(R.string.editor_lore_more), expanded = more, onExpandedChange = { more = it })
                DisclosureBody(more) { Text(italicSanskrit(lore.detail), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2) }
            }
        }
        cards.forEach { card ->
            val link = stringResource(R.string.editor_lore_link, card.linkName)
            TextLink(link, onClick = { onLore(card.id) }, annotated = italicSanskrit(link))
        }
    }
}

/**
 * Startleiste (Tafel RN-27 `.ed-leiste`), fest unten: Linie oben, Grund [AtemColors.Night], links die Dauer (− 5 min +,
 * ab 1 min), rechts „Beginnen“ in Glut – die eine Glut-Fläche der Seite. Der Name nennt die ungefähre Dauer, die Stille
 * danach und, bei einem intensiven Muster, dass vorher der Sicherheitshinweis kommt. Passt „Beginnen“ nicht neben die
 * Dauer (große Schrift), steht es darunter über die volle Breite.
 */
@Composable
internal fun EditorStartBar(ready: EditorUiState.Ready, actions: EditorActions) {
    val minutes = ready.edit.minutes
    val range = AdjustLimits.MINUTES
    val approx = ((ready.exercise.estimatedTotalSeconds() + HALF_MINUTE) / SECONDS_PER_MINUTE).coerceAtLeast(1)
    val approxText = pluralStringResource(R.plurals.editor_minutes_spoken, approx, approx)
    val silence = ready.silenceMinutes?.takeIf { it > 0 }
    val base = if (silence != null) {
        stringResource(R.string.editor_start_spoken_silence, approxText, pluralStringResource(R.plurals.editor_minutes_spoken, silence, silence))
    } else {
        stringResource(R.string.editor_start_spoken, approxText)
    }
    val spoken = if (ready.askFirst) stringResource(R.string.editor_start_spoken_ask, base) else base
    Layout(
        contents = listOf(
            {
                Stepper(
                    value = stringResource(R.string.editor_minutes, minutes),
                    lessLabel = stringResource(if (minutes > range.first) R.string.editor_minute_less else R.string.editor_minute_less_limit),
                    moreLabel = stringResource(if (minutes < range.last) R.string.editor_minute_more else R.string.editor_minute_more_limit),
                    onLess = if (minutes > range.first) ({ actions.onMinutes(minutes - 1) }) else null,
                    onMore = if (minutes < range.last) ({ actions.onMinutes(minutes + 1) }) else null,
                    valueSpoken = pluralStringResource(R.plurals.editor_minutes_spoken, minutes, minutes),
                )
            },
            {
                PrimaryButton(
                    text = stringResource(R.string.editor_start),
                    onClick = actions.onStart,
                    full = true,
                    icon = AtemIcons.Play,
                    modifier = Modifier.semantics { contentDescription = spoken },
                )
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .background(AtemColors.Night)
            .topLine()
            .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, top = AtemSpace.Row, bottom = AtemSpace.Row),
    ) { (stepperPart, buttonPart), constraints ->
        val width = constraints.maxWidth
        val gap = AtemSpace.Inner.roundToPx()
        val stepper = stepperPart.first().measure(Constraints(maxWidth = width))
        val button = buttonPart.first()
        val beside = width - stepper.width - gap
        if (button.maxIntrinsicWidth(Constraints.Infinity) <= beside) {
            val placed = button.measure(Constraints(minWidth = beside, maxWidth = beside))
            val height = maxOf(stepper.height, placed.height)
            layout(width, height) {
                stepper.placeRelative(0, (height - stepper.height) / 2)
                placed.placeRelative(width - placed.width, (height - placed.height) / 2)
            }
        } else {
            val placed = button.measure(Constraints(minWidth = width, maxWidth = width))
            layout(width, stepper.height + gap + placed.height) {
                stepper.placeRelative((width - stepper.width) / 2, 0)
                placed.placeRelative(0, stepper.height + gap)
            }
        }
    }
}

/**
 * Leere Infozeile eines neuen Musters, solange das Blatt „Startpunkt“ offen ist (RN-52): „noch kein Ablauf“; darunter
 * eine leere Kurvenkarte in der Höhe der Kurve.
 */
@Composable
internal fun ColumnScope.EmptyCurvePart() {
    Text(
        stringResource(R.string.editor_no_sequence),
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text2,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, top = AtemSpace.Inner, bottom = AtemSpace.Row),
    )
    val metrics = rememberEditorCurveMetrics()
    val height = with(LocalDensity.current) { metrics.preferredHeight.toDp() }
    Box(Modifier.fillMaxWidth().height(height).background(AtemColors.Surface1))
}

/** Drei Knöpfe „+ Ein“, „+ Halten“, „+ Aus“ in einer Reihe. */
private const val ADD_BUTTONS = 3

private const val SECONDS_PER_MINUTE = 60
private const val MILLIS_PER_SECOND = 1000f
private const val HALF_MINUTE = 30
