package app.atemkraft.ui.components.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.ChoiceSelection
import app.atemkraft.ui.theme.v3.ChoiceSelectionStyle
import app.atemkraft.ui.theme.v3.ListChoiceSelection

/**
 * Wort-Wahl (Tafel `.rn-wahlen`/`.rn-wahl`): „Wie ist dir gerade?“, Befinden nach dem Atmen,
 * Körperzone – eine Antwort aus [options]. Jedes Wort ist eine Pille, mindestens 48 dp hoch, Rand
 * [AtemColors.Edge] 1,5 dp, `labelLarge` (immer fett: Auswahl wechselt nie das Gewicht, TYPO-01).
 * Gewählt ([selected]) nach [ChoiceSelectionStyle]: Glut gefüllt oder tonal (offen E-11), **kein
 * Häkchen**. Die Reihe bricht zwischen ganzen Wörtern um (kein seitliches Scrollen); mit [centered]
 * steht sie mittig (Raum). TalkBack: Gruppe [groupName], jedes Wort ein Optionsfeld mit Zustand;
 * ohne [groupName] (null), wenn eine Überschrift direkt darüber die Reihe schon nennt ([SectionLabel]) –
 * sonst stünde ein zweiter, leerer Stopp mit demselben Wort da. [label] liefert das Wort zu einer Option.
 *
 * Was gerade nicht geht ([enabled] false, RN-24 „Klang & Stimme“), bleibt sichtbar: Rand
 * [AtemColors.Surface2], Wort [AtemColors.Text3], nicht wählbar, für TalkBack „deaktiviert“; als
 * gewählt zeigt es sich nie. Den Grund sagt der Aufrufer als Satz darunter.
 *
 * In Listen („Ordnen nach“, RN-13) wählt [selection] den Glut-Rand ([ListChoiceSelection]) und
 * [compact] die kleine Wahl der Tafel (`.au-filter`: `labelMedium`, Innenrand 12). [spoken] nennt eine Option für TalkBack
 * ausgeschrieben, wo sichtbar Ziffern stehen („8 Uhr“ statt „08“, RN-54; A11Y-06).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceRow(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    groupName: String?,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    enabled: (T) -> Boolean = { true },
    selection: ChoiceSelection = ChoiceSelectionStyle,
    compact: Boolean = false,
    spoken: ((T) -> String)? = null,
) {
    FlowRow(
        modifier = modifier
            .selectableGroup()
            .then(if (groupName != null) Modifier.semantics { contentDescription = groupName } else Modifier),
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall, if (centered) Alignment.CenterHorizontally else Alignment.Start),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        options.forEach { option ->
            val active = enabled(option)
            ChoicePill(
                text = label(option),
                selected = active && option == selected,
                enabled = active,
                selection = selection,
                compact = compact,
                interactionModifier = Modifier
                    .selectable(selected = active && option == selected, enabled = active, role = Role.RadioButton, onClick = { onSelect(option) })
                    .then(spoken?.let { name -> Modifier.semantics { contentDescription = name(option) } } ?: Modifier),
            )
        }
    }
}

/**
 * Umschaltbare Wort-Chips (Tafel `.rn-wahlen` mit `.au-rand`, RN-13, RN-46): Anlässe (eine Wahl, ein
 * zweiter Tipp hebt sie auf) und Filter (mehrere, UND). Jedes Wort eine Pille wie in [ChoiceRow],
 * mindestens 48 dp hoch; die Reihe bricht zwischen ganzen Chips um, nie seitwärts scrollen (SA-09,
 * KL-16). Gewählt nach [selection], in Listen der Glut-Rand ([ListChoiceSelection]), kein Häkchen.
 * TalkBack: Gruppe [groupName] (null, wenn eine Überschrift direkt darüber sie nennt, wie bei
 * [ChoiceRow]), jeder Chip ein Kontrollkästchen (`Role.Checkbox` mit Schaltzustand) mit kurzem Zustand
 * – „gewählt“/„nicht gewählt“ oder, was [stateDescription] sagt – und, was ein Doppeltipp tut, als
 * Name der Aktion ([clickLabel], etwa „Anlass aufheben“; TalkBack „Doppeltippen, um …“). [isOn] sagt,
 * ob ein Chip gewählt ist, [onToggle] bekommt den neuen Wert. [spoken] nennt einen Chip für TalkBack mit ganzem Wort, wo
 * sichtbar ein Kürzel steht („Montag“ statt „Mo“, RN-34). Mit [enabled] false bleibt die Reihe sichtbar, aber gesperrt wie in
 * [ChoiceRow] (Rand [AtemColors.Surface2], Wort [AtemColors.Text3], nie gewählt gezeichnet, „deaktiviert“); den Grund sagt der
 * Aufrufer als Satz.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ToggleChipRow(
    options: List<T>,
    isOn: (T) -> Boolean,
    onToggle: (T, Boolean) -> Unit,
    label: (T) -> String,
    groupName: String?,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    selection: ChoiceSelection = ListChoiceSelection,
    stateDescription: ((T, Boolean) -> String)? = null,
    clickLabel: ((T, Boolean) -> String)? = null,
    spoken: ((T) -> String)? = null,
    enabled: Boolean = true,
) {
    val chosen = stringResource(R.string.v3_chosen)
    val notChosen = stringResource(R.string.v3_not_chosen)
    FlowRow(
        modifier = modifier.then(if (groupName != null) Modifier.semantics { contentDescription = groupName } else Modifier),
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        options.forEach { option ->
            // Gesperrt nie gewählt – gezeichnet und gesprochen gleich (wie ChoiceRow).
            val on = isOn(option) && enabled
            val state = stateDescription?.invoke(option, on) ?: if (on) chosen else notChosen
            val name = spoken?.invoke(option)
            ChoicePill(
                text = label(option),
                selected = on,
                enabled = enabled,
                selection = selection,
                compact = compact,
                interactionModifier = Modifier
                    .semantics {
                        toggleableState = ToggleableState(on)
                        this.stateDescription = state
                        if (name != null) contentDescription = name
                    }
                    .clickable(enabled = enabled, role = Role.Checkbox, onClickLabel = clickLabel?.invoke(option, on)) { onToggle(option, !on) },
            )
        }
    }
}

/**
 * Eine Einzelwahl als Pille in einer Liste (Tafel RN-33 `.st-wahl`/`.st-gewaehlt`): ungewählt das Wort „Wählen“ mit Rand
 * [AtemColors.Edge], gewählt „gewählt“ nach [ChoiceSelectionStyle] (tonal, offen E-11) – kein Häkchen. Mindestens 48 dp hoch,
 * `labelLarge`. Für TalkBack ein Optionsfeld mit dem Namen [name] (etwa „Thorsten“) und Zustand; die Gruppe
 * (`selectableGroup`) setzt der Aufrufer um die ganze Liste, weil jede Zeile noch mehr enthält (Hörprobe, Laden, Löschen).
 */
@Composable
fun RadioPill(
    selected: Boolean,
    onSelect: () -> Unit,
    name: String,
    modifier: Modifier = Modifier,
) {
    ChoicePill(
        text = stringResource(if (selected) R.string.v3_chosen else R.string.v3_choose),
        selected = selected,
        modifier = modifier,
        interactionModifier = Modifier
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .semantics { contentDescription = name },
    )
}

/**
 * Verweise als Wort-Pillen (Tafel `.rn-wahlen` mit `a.rn-wahl`, RN-3 „Begriffe“ und „Siehe auch“): gezeichnet wie
 * [ChoiceRow], doch jede Pille ist ein Knopf (`Role.Button`) ohne Auswahlzustand – sie öffnet ein Blatt oder führt
 * weiter. [label] liefert das Wort (Sanskrit kursiv, [italicSanskrit]), [spoken] den Namen für TalkBack (etwa „Begriff
 * HRV erklären“). Die Reihe bricht zwischen ganzen Pillen um, nie im Wort. [itemModifier] erreicht eine Pille (etwa ein Fokus-Ziel
 * nach „Alle n zeigen“, [focusMoveTarget]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> LinkChipRow(
    items: List<T>,
    label: (T) -> AnnotatedString,
    spoken: (T) -> String,
    onClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    itemModifier: (T) -> Modifier = { Modifier },
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        items.forEach { item ->
            val name = spoken(item)
            ChoicePill(
                text = "",
                annotated = label(item),
                selected = false,
                modifier = itemModifier(item),
                interactionModifier = Modifier
                    .clickable(role = Role.Button) { onClick(item) }
                    .semantics { contentDescription = name },
            )
        }
    }
}

/**
 * Eine Wahl als Pille (Tafel `.rn-wahl`), gemeinsam für [ChoiceRow], [ToggleChipRow], [LinkChipRow] und den Umschalter
 * „∞ offen“ ([DurationChooser]): mindestens 48 dp hoch, Rand 1,5 dp, `labelLarge` (mit [compact]
 * `labelMedium` und Innenrand 12, Tafel `.au-filter`); gewählt nach [selection] – Glut-Fläche, tonal oder
 * Glut-Rand (2,5 dp, Wort in Glut) –, gesperrt leise. [interactionModifier] macht sie wählbar
 * (selectable, toggleable); [annotated] ersetzt [text], wo ein Wort kursiv steht (Sanskrit).
 */
@Composable
internal fun ChoicePill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
    enabled: Boolean = true,
    selection: ChoiceSelection = ChoiceSelectionStyle,
    compact: Boolean = false,
    annotated: AnnotatedString? = null,
) {
    val container = when {
        !selected -> Color.Transparent
        selection == ChoiceSelection.TONAL -> AtemColors.Surface2
        selection == ChoiceSelection.EMBER_FILL -> AtemColors.Ember
        else -> Color.Transparent
    }
    val edge = when {
        !enabled -> AtemColors.Surface2
        selected -> AtemColors.Ember
        else -> AtemColors.Edge
    }
    val color = when {
        !enabled -> AtemColors.Text3
        selected && selection == ChoiceSelection.EMBER_FILL -> AtemColors.OnEmber
        selected && selection == ChoiceSelection.EMBER_RIM -> AtemColors.Ember
        else -> AtemColors.Text
    }
    val border = if (selected && selection == ChoiceSelection.EMBER_RIM) AtemDimens.BorderChosen else AtemDimens.BorderControl
    Box(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .background(container)
            .border(border, edge, CircleShape)
            .then(interactionModifier)
            .padding(horizontal = if (compact) AtemDimens.ChoiceCompactPaddingH else AtemDimens.ChoicePaddingH),
        contentAlignment = Alignment.Center,
    ) {
        val style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge
        Text(annotated ?: AnnotatedString(text), style = style, color = color, textAlign = TextAlign.Center)
    }
}

/**
 * Umschalter aus zwei Teilen (Tafel `.kor-schicht`, RN-8/RN-10: „Anatomie | Energetik ◇“): eine Pille mit Rand
 * [AtemColors.Edge] 1,5 dp, die Teile gleich breit und mindestens 48 dp hoch, `labelLarge` (immer fett, Auswahl wechselt
 * nie das Gewicht, TYPO-01). Gewählt: Fläche [AtemColors.Surface2], Rand in Glut ([AtemColors.Ember], 1,5 dp, wie
 * [ChoicePill] tonal) und Wort [AtemColors.Text], sonst nur das Wort in [AtemColors.Text2] – Fläche und Wortfarbe allein
 * hätten weniger als 3:1 zum anderen Teil, der Rand trägt den Zustand (FARBE-05). Ein Teil der Lehre ([lore]) trägt hinter
 * dem Wort die offene Raute und, gewählt, die Lehre-Fläche ([AtemColors.Lore] mit [AtemAlpha.LoreLayer]) mit Rand und Wort
 * in Lore – nie eine Farbe der Studienlage. Passt ein Wort
 * nicht in seine Hälfte (große Schrift), stehen die Teile untereinander ([EvenRow]); kein Wort bricht.
 *
 * TalkBack: Gruppe [groupName] (null, wenn eine Überschrift sie nennt), jeder Teil ein Tab mit Zustand „ausgewählt“; der
 * Lehre-Teil heißt „Energetik, Lehre, nicht untersucht“, damit die Raute nicht nur gesehen wird.
 */
@Composable
fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    groupName: String? = null,
    lore: (T) -> Boolean = { false },
) {
    EvenRow(
        modifier = modifier
            .border(AtemDimens.BorderControl, AtemColors.Edge, MaterialTheme.shapes.extraLarge)
            .padding(AtemDimens.BorderControl)
            .selectableGroup()
            .then(if (groupName != null) Modifier.semantics { contentDescription = groupName } else Modifier),
        gap = 0.dp,
    ) {
        options.forEach { option ->
            val on = option == selected
            val isLore = lore(option)
            val word = label(option)
            val spoken = if (isLore) stringResource(R.string.v3_lore_spoken, word) else null
            val container = when {
                !on -> Color.Transparent
                isLore -> AtemColors.Lore.copy(alpha = AtemAlpha.LoreLayer)
                else -> AtemColors.Surface2
            }
            val color = when {
                !on -> AtemColors.Text2
                isLore -> AtemColors.Lore
                else -> AtemColors.Text
            }
            val edge = when {
                !on -> Color.Transparent
                isLore -> AtemColors.Lore
                else -> AtemColors.Ember
            }
            Row(
                modifier = Modifier
                    .heightIn(min = AtemDimens.MinTouchTarget)
                    .clip(CircleShape)
                    .background(container)
                    .border(AtemDimens.BorderControl, edge, CircleShape)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(option) })
                    .then(if (spoken != null) Modifier.semantics { contentDescription = spoken } else Modifier)
                    .padding(horizontal = AtemDimens.ChoiceCompactPaddingH),
                horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(word, style = MaterialTheme.typography.labelLarge, color = color, textAlign = TextAlign.Center)
                if (isLore) LoreDiamond(Modifier.size(AtemDimens.EvidenceDot * DIAMOND_BOX))
            }
        }
    }
}

/** Ein Teil der Statuszeile „Führung“: Zeichen und Wort (etwa Welle, Ton, „Stimme aus“). */
@Immutable
data class GuidancePart(val icon: ImageVector, val label: String)

/**
 * Statuszeile der Führung (Tafel `.atm-fuehrung`): eine Zeile über den Ablauf-Knöpfen, je Teil
 * Zeichen 18 dp und Wort, `bodyMedium` in [AtemColors.Text3], mittig, mindestens 48 dp hoch. Reine
 * Anzeige, kein Link: Aus dem Atmen führt kein Weg in die Einstellungen (RN-NOTIZEN, N3). Bei großer
 * Schrift bricht sie nur zwischen ganzen Teilen um. TalkBack liest einen Stopp „Führung: Welle, Ton,
 * Stimme aus“.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuidanceStatusRow(parts: List<GuidancePart>, modifier: Modifier = Modifier) {
    val spoken = stringResource(R.string.v3_guidance, parts.joinToString(", ") { it.label })
    FlowRow(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.SectionGap, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        parts.forEach { part ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
                Icon(part.icon, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: das Wort daneben
                Text(part.label, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
            }
        }
    }
}

/**
 * Ein Wort-Schalter der Führung (G6): Zeichen und Wort, an oder aus; [offIcon] zeigt „aus“, wo es ein eigenes Zeichen gibt
 * (Stimme). [checked] ist, was wirklich klingt oder vibriert, nicht der Wunsch.
 */
@Immutable
data class SenseSwitch(
    val icon: ImageVector,
    val label: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
    val offIcon: ImageVector = icon,
)

/**
 * Wort-Schalter „Welle · Ton · Stimme“ beim Atmen (G6, Entscheidung 2026-12-02; Tafel `.atm-fuehrung` als Schalter statt
 * Anzeige): je Schalter eine Pille mit Zeichen 18 dp und Wort `labelLarge`, mindestens 48 dp hoch. An: Rand
 * [AtemColors.Text2] (1,5 dp) und Wort [AtemColors.Text]; aus: Rand [AtemColors.Line] und Wort [AtemColors.Text3] – der Rand
 * trägt den Zustand, nicht die Farbe allein, und es gibt kein Häkchen und keine Glut. Bricht nur zwischen ganzen Schaltern um.
 * TalkBack: je Schalter ein Stopp mit Rolle Schalter und Zustand („Stimme, Schalter, aus“).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SenseSwitchRow(switches: List<SenseSwitch>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        switches.forEach { sense ->
            val color = if (sense.checked) AtemColors.Text else AtemColors.Text3
            Row(
                modifier = Modifier
                    .heightIn(min = AtemDimens.MinTouchTarget)
                    .clip(CircleShape)
                    .border(
                        if (sense.checked) AtemDimens.BorderControl else AtemDimens.BorderThin,
                        if (sense.checked) AtemColors.Text2 else AtemColors.Line,
                        CircleShape,
                    )
                    .toggleable(value = sense.checked, role = Role.Switch, onValueChange = sense.onCheckedChange)
                    .padding(horizontal = AtemDimens.ChoiceCompactPaddingH),
                horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (sense.checked) sense.icon else sense.offIcon, contentDescription = null, tint = color, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: das Wort daneben
                Text(sense.label, style = MaterialTheme.typography.labelLarge, color = color)
            }
        }
    }
}
