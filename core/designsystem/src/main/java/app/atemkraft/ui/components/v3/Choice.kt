package app.atemkraft.ui.components.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.ChoiceSelection
import app.atemkraft.ui.theme.v3.ChoiceSelectionStyle

/**
 * Wort-Wahl (Tafel `.rn-wahlen`/`.rn-wahl`): „Wie ist dir gerade?“, Befinden nach dem Atmen,
 * Körperzone – eine Antwort aus [options]. Jedes Wort ist eine Pille, mindestens 48 dp hoch, Rand
 * [AtemColors.Edge] 1,5 dp, `labelLarge` (immer fett: Auswahl wechselt nie das Gewicht, TYPO-01).
 * Gewählt ([selected]) nach [ChoiceSelectionStyle]: Glut gefüllt oder tonal (offen E-11), **kein
 * Häkchen**. Die Reihe bricht zwischen ganzen Wörtern um (kein seitliches Scrollen); mit [centered]
 * steht sie mittig (Raum). TalkBack: Gruppe [groupName], jedes Wort ein Optionsfeld mit Zustand.
 * [label] liefert das Wort zu einer Option.
 *
 * Was gerade nicht geht ([enabled] false, RN-24 „Klang & Stimme“), bleibt sichtbar: Rand
 * [AtemColors.Surface2], Wort [AtemColors.Text3], nicht wählbar, für TalkBack „deaktiviert“; als
 * gewählt zeigt es sich nie. Den Grund sagt der Aufrufer als Satz darunter.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> ChoiceRow(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    groupName: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    enabled: (T) -> Boolean = { true },
) {
    FlowRow(
        modifier = modifier
            .selectableGroup()
            .semantics { contentDescription = groupName },
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall, if (centered) Alignment.CenterHorizontally else Alignment.Start),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        options.forEach { option ->
            val active = enabled(option)
            ChoicePill(
                text = label(option),
                selected = active && option == selected,
                enabled = active,
                interactionModifier = Modifier.selectable(selected = active && option == selected, enabled = active, role = Role.RadioButton, onClick = { onSelect(option) }),
            )
        }
    }
}

/**
 * Eine Wahl als Pille (Tafel `.rn-wahl`), gemeinsam für [ChoiceRow] und den Umschalter „∞ offen“
 * ([DurationChooser]): mindestens 48 dp hoch, Rand 1,5 dp, `labelLarge`; gewählt nach
 * [ChoiceSelectionStyle], gesperrt leise. [interactionModifier] macht sie wählbar (selectable, toggleable).
 */
@Composable
internal fun ChoicePill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val tonal = ChoiceSelectionStyle == ChoiceSelection.TONAL
    val container = when {
        !selected -> Color.Transparent
        tonal -> AtemColors.Surface2
        else -> AtemColors.Ember
    }
    val edge = when {
        !enabled -> AtemColors.Surface2
        selected -> AtemColors.Ember
        else -> AtemColors.Edge
    }
    val color = when {
        !enabled -> AtemColors.Text3
        selected && !tonal -> AtemColors.OnEmber
        else -> AtemColors.Text
    }
    Box(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .background(container)
            .border(AtemDimens.BorderControl, edge, CircleShape)
            .then(interactionModifier)
            .padding(horizontal = AtemDimens.ChoicePaddingH),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = color, textAlign = TextAlign.Center)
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
