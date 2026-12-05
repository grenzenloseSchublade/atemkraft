package app.atemkraft.ui.components.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Wort-Wahl (Tafel `.rn-wahlen`/`.rn-wahl`): „Wie ist dir gerade?“, Befinden nach dem Atmen,
 * Körperzone – eine Antwort aus [options]. Jedes Wort ist eine Pille ([ChoicePill]), mindestens 48 dp hoch, leise Fläche
 * ohne Rand, `labelMedium` (immer Regular: Auswahl wechselt nie das Gewicht, TYPO-01). Gewählt ([selected]) wie überall
 * (E-11; Entscheid 2026-12-05): Glut-Rand – nie Glut gefüllt (die Glut-Fläche gehört der Hauptaktion), **kein Häkchen**. Die Reihe bricht zwischen ganzen Wörtern um (kein seitliches Scrollen); mit [centered]
 * steht sie mittig (Raum). TalkBack: Gruppe [groupName], jedes Wort ein Optionsfeld mit Zustand;
 * ohne [groupName] (null), wenn eine Überschrift direkt darüber die Reihe schon nennt ([GroupLabel]) –
 * sonst stünde ein zweiter, leerer Stopp mit demselben Wort da. [label] liefert das Wort zu einer Option.
 *
 * Was gerade nicht geht ([enabled] false, RN-24 „Klang & Stimme“), bleibt sichtbar: ohne Fläche,
 * Wort [AtemColors.Text3], nicht wählbar, für TalkBack „deaktiviert“; als
 * gewählt zeigt es sich nie. Den Grund sagt der Aufrufer als Satz darunter.
 *
 * [compact] wählt die kleine Wahl der Tafel (`.au-filter`: `bodyMedium`). [spoken] nennt eine Option für TalkBack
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
    compact: Boolean = false,
    spoken: ((T) -> String)? = null,
) {
    FlowRow(
        modifier = modifier
            .selectableGroup()
            .then(if (groupName != null) Modifier.semantics { contentDescription = groupName } else Modifier),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner, if (centered) Alignment.CenterHorizontally else Alignment.Start),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        options.forEach { option ->
            val active = enabled(option)
            ChoicePill(
                text = label(option),
                selected = active && option == selected,
                enabled = active,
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
 * KL-16). Gewählt wie [ChoiceRow] (Fläche, Rand in Glut), kein Häkchen.
 * TalkBack: Gruppe [groupName] (null, wenn eine Überschrift direkt darüber sie nennt, wie bei
 * [ChoiceRow]), jeder Chip ein Kontrollkästchen (`Role.Checkbox` mit Schaltzustand) mit kurzem Zustand
 * – „gewählt“/„nicht gewählt“ oder, was [stateDescription] sagt – und, was ein Doppeltipp tut, als
 * Name der Aktion ([clickLabel], etwa „Anlass aufheben“; TalkBack „Doppeltippen, um …“). [isOn] sagt,
 * ob ein Chip gewählt ist, [onToggle] bekommt den neuen Wert. [spoken] nennt einen Chip für TalkBack mit ganzem Wort, wo
 * sichtbar ein Kürzel steht („Montag“ statt „Mo“, RN-34). Mit [enabled] false bleibt die Reihe sichtbar, aber gesperrt wie in
 * [ChoiceRow] (ohne Fläche, Wort [AtemColors.Text3], nie gewählt gezeichnet, „deaktiviert“); den Grund sagt der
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
    stateDescription: ((T, Boolean) -> String)? = null,
    clickLabel: ((T, Boolean) -> String)? = null,
    spoken: ((T) -> String)? = null,
    enabled: Boolean = true,
) {
    val chosen = stringResource(R.string.v3_chosen)
    val notChosen = stringResource(R.string.v3_not_chosen)
    FlowRow(
        modifier = modifier.then(if (groupName != null) Modifier.semantics { contentDescription = groupName } else Modifier),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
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
 * Eine Einzelwahl als Pille in einer Liste (Tafel RN-33 `.st-wahl`/`.st-gewaehlt`): ungewählt das Wort „Wählen“ auf leiser
 * Fläche, gewählt „gewählt“ wie jede Wahl (Glut-Rand, E-11) – kein Häkchen. Mindestens 48 dp hoch, `labelMedium`. Für TalkBack ein Optionsfeld mit dem Namen [name] (etwa „Thorsten“) und Zustand; die Gruppe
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
 * Eine Wahl als Pille (Tafel `.rn-wahl`), gemeinsam für [ChoiceRow], [ToggleChipRow], [RadioPill] und den Umschalter
 * „∞ offen“ ([DurationChooser]): mindestens 48 dp hoch, leise Fläche ([quietFill]) ohne Rand, Wort `labelMedium` (mit
 * [compact] `bodyMedium`, Tafel `.au-filter`), immer Regular. Gewählt hat **eine** Gestalt (E-11; Entscheid des Eigentümers
 * 2026-12-05: Auswahl = Glut-Rand, Text Regular, Rahmen nur für Auswahl und Eingabefelder), wie [SegmentedChoice] und
 * [selectedRowMark]: Glut-Rand [AtemDimens.BorderChosen], Wort [AtemColors.Text] – nie Glut gefüllt, die Glut-Fläche gehört
 * der Hauptaktion ([EmberFill]). Gesperrt ohne Fläche, Wort leise. [interactionModifier] macht sie wählbar
 * (selectable, toggleable); [annotated] ersetzt [text], wo ein Wort kursiv steht (Sanskrit). Eine Pille ist immer eine
 * Wahl oder ein Filter, nie ein Verweis (Verweise sind Zeilen oder [TextLink]).
 */
@Composable
internal fun ChoicePill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    annotated: AnnotatedString? = null,
) {
    val chosen = selected && enabled
    val color = if (enabled) AtemColors.Text else AtemColors.Text3
    Box(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .widthIn(min = AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .background(if (enabled) quietFill else Color.Transparent)
            .then(if (chosen) Modifier.border(AtemDimens.BorderChosen, AtemColors.Ember, CircleShape) else Modifier)
            .then(interactionModifier)
            .padding(horizontal = AtemSpace.Row),
        contentAlignment = Alignment.Center,
    ) {
        val style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelMedium
        Text(annotated ?: AnnotatedString(text), style = style, color = color, textAlign = TextAlign.Center)
    }
}

/**
 * Umschalter aus zwei Teilen (Tafel `.kor-schicht`, RN-8/RN-10: „Anatomie | Energetik ◇“): eine leise Pille ([quietFill])
 * ohne Rand, die Teile gleich breit und mindestens 48 dp hoch, `labelMedium` (immer Regular, Auswahl wechselt nie das
 * Gewicht, TYPO-01). Gewählt: Glut-Rand ([AtemColors.Ember], [AtemDimens.BorderChosen], wie [ChoicePill], E-11) und Wort
 * [AtemColors.Text], sonst das Wort in [AtemColors.Text2] – Wortfarbe allein hätte weniger als 3:1 zum anderen Teil, der
 * Rand trägt den Zustand (FARBE-05). Ein Teil der Lehre ([lore]) trägt hinter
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
            .clip(MaterialTheme.shapes.extraLarge)
            .background(quietFill)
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
                else -> Color.Transparent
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
                    .border(AtemDimens.BorderChosen, edge, CircleShape)
                    .selectable(selected = on, role = Role.Tab, onClick = { onSelect(option) })
                    .then(if (spoken != null) Modifier.semantics { contentDescription = spoken } else Modifier)
                    .padding(horizontal = AtemSpace.Row),
                horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(word, style = MaterialTheme.typography.labelMedium, color = color, textAlign = TextAlign.Center)
                if (isLore) LoreDiamond(Modifier.size(AtemDimens.EvidenceDot * DIAMOND_BOX))
            }
        }
    }
}

/**
 * Bildkacheln (Tafel RN-11 `.es-figur`; Entscheid des Eigentümers 2026-12-05: „Atemfigur-Wahl als Bildkacheln wie im Konzept“):
 * eine Antwort aus [options], je Kachel ein Bild ([picture], etwa die kleine Atemfigur) und darunter das Wort [label]
 * (`labelMedium`, immer Regular), optional eine leise zweite Zeile [note] (`bodyMedium`, [AtemColors.Text3], etwa „Standard“).
 * [columns] Kacheln je Reihe, alle gleich breit und gleich hoch; passt ein Wort nicht in seine Kachel (große Schrift),
 * stehen alle Kacheln untereinander über die volle Breite – kein Wort bricht (LAYOUT-03, wie [EvenRow]). Jede Kachel leise
 * Fläche ([quietFill]) ohne Rand, mindestens 48 dp; gewählt wie jede Wahl der Glut-Rand ([AtemDimens.BorderChosen], E-11),
 * kein Häkchen. TalkBack: Gruppe [groupName], jede Kachel ein Optionsfeld mit Zustand, Name aus Wort und Zeile (das Bild ist
 * Zeichnung).
 */
@Composable
fun <T> TileChoice(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    groupName: String?,
    picture: @Composable (T) -> Unit,
    modifier: Modifier = Modifier,
    note: (T) -> String? = { null },
    columns: Int = 2,
) {
    val shape = MaterialTheme.shapes.medium
    Layout(
        content = {
            options.forEach { option ->
                val on = option == selected
                Column(
                    modifier = Modifier
                        .heightIn(min = AtemDimens.MinTouchTarget)
                        .clip(shape)
                        .background(quietFill)
                        .then(if (on) Modifier.border(AtemDimens.BorderChosen, AtemColors.Ember, shape) else Modifier)
                        .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(option) })
                        .padding(AtemSpace.Row),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner, Alignment.CenterVertically),
                ) {
                    Box(Modifier.clearAndSetSemantics {}) { picture(option) } // Abweichung A11Y-02: Zeichnung; das Wort nennt die Kachel
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label(option), style = MaterialTheme.typography.labelMedium, color = AtemColors.Text, textAlign = TextAlign.Center)
                        note(option)?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center) }
                    }
                }
            }
        },
        modifier = modifier
            .selectableGroup()
            .then(if (groupName != null) Modifier.semantics { contentDescription = groupName } else Modifier),
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val gap = AtemSpace.Inner.roundToPx()
        if (measurables.isEmpty()) return@Layout layout(width, 0) {}
        val wide = (width - gap * (columns - 1)) / columns
        val perRow = if (measurables.any { it.minIntrinsicWidth(Constraints.Infinity) > wide }) 1 else columns
        val cell = (width - gap * (perRow - 1)) / perRow
        // Alle Kacheln gleich hoch (Prüfung 2026-12-05: trug nur eine die Zeile darunter, war das Raster zeilenweise schief).
        val height = measurables.maxOf { it.maxIntrinsicHeight(cell) }
        val rows = measurables.chunked(perRow).map { row -> row.map { it.measure(Constraints.fixed(cell, height)) } }
        val total = rows.sumOf { row -> row.first().height } + gap * (rows.size - 1)
        layout(width, total) {
            var y = 0
            rows.forEach { row ->
                row.forEachIndexed { i, p -> p.placeRelative(i * (cell + gap), y) }
                y += row.first().height + gap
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
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        parts.forEach { part ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                Icon(part.icon, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: das Wort daneben
                Text(part.label, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
            }
        }
    }
}

/**
 * Ein Wort-Schalter der Führung (G6): Zeichen und Wort, an oder aus; [offIcon] zeigt „aus“ (das durchgestrichene Zeichen:
 * [AtemIcons.WaveOff], [AtemIcons.ToneOff], [AtemIcons.VoiceOff]). [checked] ist, was wirklich klingt oder vibriert, nicht
 * der Wunsch.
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
 * Wort-Schalter „Welle · Ton · Stimme“ beim Atmen (G6, Entscheidung 2026-12-02; leise seit dem Entscheid des Eigentümers
 * 2026-12-05: „Schalter in der Sitzung bleibt, nur leiser“): eine leise Textzeile – je Schalter Zeichen 18 dp und Wort
 * `bodyMedium`, ohne Pille, Fläche und Rand, mit unsichtbar 48 dp hoher Tippfläche. An: Wort [AtemColors.Text2] und das
 * Zeichen; aus: Wort [AtemColors.Text3] und das durchgestrichene Zeichen (die Form trägt den Zustand, FARBE-05). Kein
 * Häkchen, keine Glut. Wann die Zeile steht (erst nach einem Tipp), entscheidet der Ablauf. Bricht nur zwischen ganzen
 * Schaltern um.
 * TalkBack: je Schalter ein Stopp mit Rolle Schalter und Zustand („Stimme, Schalter, aus“).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SenseSwitchRow(switches: List<SenseSwitch>, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight, Alignment.CenterHorizontally),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        switches.forEach { sense ->
            val color = if (sense.checked) AtemColors.Text2 else AtemColors.Text3
            Row(
                modifier = Modifier
                    .heightIn(min = AtemDimens.MinTouchTarget)
                    .clip(CircleShape)
                    .toggleable(value = sense.checked, role = Role.Switch, onValueChange = sense.onCheckedChange)
                    .padding(horizontal = AtemSpace.Inner),
                horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (sense.checked) sense.icon else sense.offIcon, contentDescription = null, tint = color, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: das Wort daneben
                Text(sense.label, style = MaterialTheme.typography.bodyMedium, color = color)
            }
        }
    }
}
