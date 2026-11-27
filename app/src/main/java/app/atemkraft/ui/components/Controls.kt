package app.atemkraft.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import app.atemkraft.R
import app.atemkraft.ui.theme.AtemkraftTheme
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.SECONDARY
import app.atemkraft.ui.theme.SegmentSelected
import app.atemkraft.ui.theme.Sizes

// Zentrale Bedienelemente: Die SICHTBARE Größe kommt aus Sizes (Material-3-Maße, LAYOUT-04),
// die Tippfläche bleibt ≥ 48 dp (A11Y-05). Bauregeln (ebenfalls LAYOUT-04):
// 1. Höhe an M3-Elementen nur als Mindestwert (heightIn) – M3-Surfaces reichen sie per
//    propagateMinConstraints durch, der Inhalt wächst bei großer Schrift mit; nie height()/size().
// 2. Eigene feste Größe nur als minimumInteractiveComponentSize().size(x), in dieser Reihenfolge:
//    Das Layout reserviert 48 dp, sichtbar ist x.
// 3. Kein Modifier.scale() auf bedienbaren Knoten – der graphicsLayer verkleinert den Hit-Test
//    mit. Switch und Radio stehen in M3-Größe, die Tippfläche trägt ein äußerer
//    toggleable-/selectable-Knoten.

/**
 * Runder Icon-Button: sichtbar [Sizes.IconButtonSize] (Ripple nur auf dieser Fläche), Icon in
 * [Sizes.IconDefault], Tippfläche 48 dp. [colors] wie bei M3 (`IconButtonDefaults.*Colors()`),
 * der Stepper nutzt die gefüllte Variante. Das Icon trägt die `contentDescription` (ICON-02).
 */
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(Sizes.IconButtonSize)
            .clip(CircleShape)
            .background(if (enabled) colors.containerColor else colors.disabledContainerColor)
            .clickable(role = Role.Button, enabled = enabled, interactionSource = null, indication = ripple(), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val tint = if (enabled) colors.contentColor else colors.disabledContentColor
        CompositionLocalProvider(LocalContentColor provides tint) {
            // Begrenzt jedes Icon (Vektor 24 dp oder Painter) auf die Standardgröße.
            Box(Modifier.size(Sizes.IconDefault), contentAlignment = Alignment.Center) { content() }
        }
    }
}

/**
 * Icon-only-Umschalter mit Zustand (z. B. Muster speichern): Optik und Tippfläche wie
 * [AppIconButton], aber `toggleable` mit `Role.Checkbox` und [stateDescription], damit TalkBack
 * Name, Rolle und Zustand liest (A11Y-01). Die Live-Region sagt einen Wechsel von außen an, ohne
 * dass der Fokus springt (A11Y-04, MUSTER-01) – statt eines ausgegrauten „✓ Gespeichert“. Beim
 * eigenen Tipp schweigt sie: Den neuen Zustand sagt der fokussierte Knopf dann selbst an, mit
 * Live-Region käme er doppelt (wie [IconSwitch], genau eine Ansage je Wechsel). Den Zustand
 * zeigt der Aufrufer im Icon (gefüllt/leer); das Icon trägt die `contentDescription` (ICON-02).
 * [announce] = false nimmt die Live-Region weg, etwa solange ein anderer Knopf den Zustand als
 * Nebenwirkung ändert und schon selbst eine Ansage auslöst (eine Ansage je Tipp, A11Y-04).
 * [size] ist der Kreis (Standard `IconButtonSize`; im Overlay-Kopf `OverlayIconButton` wie die
 * Schalter daneben, LAYOUT-04); die Tippfläche bleibt mindestens 48 dp.
 */
@Composable
fun AppIconToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    stateDescription: String,
    modifier: Modifier = Modifier,
    announce: Boolean = true,
    size: Dp = Sizes.IconButtonSize,
    content: @Composable () -> Unit,
) {
    // Zustand, den der eigene Tipp verlangt hat; solange er gilt, keine Live-Region. Ein Wechsel von
    // außen weicht davon ab, wird angesagt und löscht die Marke.
    var tapped by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(checked) { if (checked != tapped) tapped = null }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .clip(CircleShape)
            .toggleable(
                value = checked,
                interactionSource = null,
                indication = ripple(),
                role = Role.Checkbox,
                onValueChange = {
                    tapped = it
                    onCheckedChange(it)
                },
            )
            .semantics {
                this.stateDescription = stateDescription
                if (announce && checked != tapped) liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(Sizes.IconDefault), contentAlignment = Alignment.Center) { content() }
    }
}

/**
 * Text-Button mit M3-Mindesthöhe ([Sizes.ButtonHeight]), der bei großer Schrift mitwächst;
 * Tippfläche 48 dp. Beschriftung ab Werk in `secondary` wie Verweise im Inhalt (FARBE-04) – seit
 * Farbkonzept C nicht mehr Pink; [color] = `primary` nur für eine Start-Aktion (Sicherheitsdialog
 * „Verstanden, starten“).
 */
@Composable
fun AppTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.secondary,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = color),
        modifier = modifier.heightIn(min = Sizes.ButtonHeight),
        // Ecken = halbe Button-Höhe: einzeilig die M3-Pille, mehrzeilig (lange Ergebnis-Labels,
        // Atemlehre-Verweise bei großer Schrift) schneidet keine Riesenrundung Glyphen an (LAYOUT-03).
        shape = MaterialTheme.shapes.large,
        enabled = enabled,
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        content = content,
    )
}

/**
 * Umrandeter Button für gleichrangige Aktionen nebeneinander (Daten: Exportieren · Importieren):
 * Rand wie die Segmente der Auswahlreihen (M3 `outline`, 1 dp), Beschriftung ab Werk in `onSurface`
 * (seit Farbkonzept C nicht mehr Pink, das nur dem Start gehört) – Rand und Pillenform trennen ihn
 * vom ungewählten Segment (Fläche `surface`, eckig an den Nahtstellen). Mindesthöhe [Sizes.ButtonHeight],
 * wächst bei großer Schrift mit, Tippfläche 48 dp; Form `shapes.large` wie [AppTextButton]
 * (LAYOUT-03). Die Breite gibt der Aufrufer vor (`AdaptiveButtonRow`).
 *
 * [color] und [borderColor] färben Beschriftung und Rand, wenn die Aktion eine Bedeutung trägt
 * (Muster-Editor: „+ Ein“ in `secondary`, „+ Aus“ in `BreathExhale`, FARBE-04). [dashed] zeichnet
 * den Rand gestrichelt (Halten); der Button füllt dann die Breite, die der Aufrufer vorgibt.
 * [compact] verkleinert das seitliche Polster (`ListGap` statt 24 dp) für knappe Reihen
 * (Werkzeugleiste des Muster-Editors); Höhe und Tippfläche bleiben. [contentDescription] gibt
 * einer kurzen Beschriftung den vollen Namen („+ Ein“ → „Einatmen hinzufügen“, ICON-02).
 */
@Composable
fun AppOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    dashed: Boolean = false,
    compact: Boolean = false,
    contentDescription: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.large
    val padding = if (compact) PaddingValues(horizontal = Dimens.ListGap, vertical = Dimens.GapSmall) else ButtonDefaults.ContentPadding
    val edge = if (enabled) borderColor else MaterialTheme.colorScheme.onSurface.copy(alpha = OUTLINE_DISABLED)
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = Sizes.ButtonHeight)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        shape = shape,
        enabled = enabled,
        // Rand und Beschriftung ausdrücklich: M3 1.4 nimmt sonst outlineVariant und onSurfaceVariant,
        // dann sähe der Button aus wie ein ungewähltes Segment. Deaktiviert wie M3 (12 %).
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        border = if (dashed) null else BorderStroke(Dimens.BorderThin, edge),
        // Gestrichelt: Der Rand liegt auf einer inneren Zeile, die die ganze Fläche füllt; sie trägt
        // das Polster selbst.
        contentPadding = if (dashed) PaddingValues() else padding,
    ) {
        if (dashed) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.ButtonHeight)
                    .dashedBorder(edge, shape)
                    .padding(padding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        } else {
            content()
        }
    }
}

/** Deckkraft des Rands eines deaktivierten [AppOutlinedButton] (M3-Wert). */
private const val OUTLINE_DISABLED = 0.12f

/**
 * Schalterzeile (A11Y-03): Die ganze Zeile schaltet um (`Role.Switch`, Name = [label]). Der
 * Schalter steht in der Zeile seines Namens (LAYOUT-07), [hint] darunter in derselben Spalte wie
 * der Name: Er läuft nie unter den Schalter. Der Switch ist nur Anzeige und steht bündig an der
 * Inhaltskante. An: Spur [SegmentSelected] mit weißem Griff – wie die gewählte Fläche der
 * Auswahlreihen, nicht Pink (Farbkonzept C: Pink nur Start); aus: Spur `surfaceVariant` mit Rand
 * und Griff in `outline` wie bei M3.
 */
@Composable
fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    enabled: Boolean = true,
) {
    val interactions = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag(CONTROL_ROW_TAG)
            .heightIn(min = Dimens.MinTouchTarget)
            .toggleable(
                value = checked,
                interactionSource = interactions,
                indication = ripple(),
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = Dimens.GapTiny),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WholeWordText(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(SWITCH_GAP))
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = SegmentSelected,
                    checkedThumbColor = MaterialTheme.colorScheme.onSurface,
                    checkedIconColor = SegmentSelected,
                ),
                interactionSource = interactions,
            )
        }
        if (hint != null) {
            WholeWordText(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = SECONDARY),
                modifier = Modifier.padding(end = Sizes.SwitchWidth + SWITCH_GAP),
            )
        }
    }
}

/** Abstand Name ↔ Schalter; der Hinweis hält ihn ebenfalls. */
private val SWITCH_GAP = Dimens.SectionGap

@Preview
@Composable
private fun AppIconButtonPreview() {
    AtemkraftTheme {
        AppIconButton(onClick = {}) { Icon(Icons.Filled.PlayArrow, contentDescription = stringResource(R.string.cd_gong_preview)) }
    }
}

@Preview
@Composable
private fun AppIconTogglePreview() {
    AtemkraftTheme {
        AppIconToggle(checked = true, onCheckedChange = {}, stateDescription = stringResource(R.string.state_saved)) {
            Icon(
                painterResource(R.drawable.ic_breath_mark_filled),
                contentDescription = stringResource(R.string.cd_pattern_save),
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Preview
@Composable
private fun AppTextButtonPreview() {
    AtemkraftTheme { AppTextButton(onClick = {}) { Text(stringResource(R.string.settings_voice_download)) } }
}

@Preview
@Composable
private fun AppOutlinedButtonPreview() {
    AtemkraftTheme { AppOutlinedButton(onClick = {}) { Text(stringResource(R.string.settings_data_export)) } }
}

@Preview
@Composable
private fun ToggleRowPreview() {
    AtemkraftTheme {
        ToggleRow(
            label = stringResource(R.string.meditation_speech_label),
            checked = true,
            onCheckedChange = {},
            hint = stringResource(R.string.meditation_speech_hint),
        )
    }
}
