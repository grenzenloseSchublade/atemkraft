package app.atemkraft.ui.components.v3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/** Titelzeile eines Bands oder einer Schicht (Anatomie wie `CardHeader`, Gate `ANATOMIE`). */
const val BAND_HEADER_TAG = "anatomie-bandkopf"

/** Titel in einer Band-Titelzeile. */
const val BAND_TITLE_TAG = "anatomie-bandtitel"

/** Aktionen am Ende einer Band-Titelzeile (Glyph bündig, mittig auf der ersten Titelzeile). */
const val BAND_ACTIONS_TAG = "anatomie-bandaktionen"

/** Nicht klickbares Zeichen am Ende einer Band-Titelzeile (Chevron). */
const val BAND_INDICATOR_TAG = "anatomie-bandzeichen"

/**
 * Band (designsystem-v3 §4, Tafel `.rn-band`): volle Breite statt Karte, oben eine Linie
 * [AtemColors.Line], Innenrand 20 × 16, Inhalt mit `GapSmall` untereinander; mit [filled] auf
 * [AtemColors.Surface1]. Bänder stoßen ohne Abstand aneinander. Aktionen nur auf der Titelzeile
 * ([BandHeader]); ein Band, das als Ganzes woandershin führt, ist eine [BandRow].
 */
@Composable
fun Band(
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .background(if (filled) AtemColors.Surface1 else Color.Transparent)
            .topLine()
            .padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.BandPaddingV),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        // Das Band reicht schon über den Rand des Blatts hinaus; was darin steht, nicht noch einmal (wie PlateActionGroup).
        CompositionLocalProvider(LocalBandBleed provides 0.dp) { content() }
    }
}

/**
 * Titelzeile eines Bands: [title] `titleMedium` in [AtemColors.Text] (Köpfe ohne Farbe, FARBE-07)
 * als Überschrift, am Ende höchstens zwei Icon-Knöpfe ([actions], z. B. ◉ und ✎). Die Knöpfe stehen
 * mit dem Glyph bündig an der Inhaltskante und mittig auf der ersten Titelzeile; ihre 48-dp-Tippfläche
 * ragt ins Polster, das Band wird durch Aktionen nicht höher. Darunter läuft der Inhalt in voller
 * Breite. Test-Tags für das Gate `ANATOMIE`.
 */
@Composable
fun BandHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    TitleRow(title = title, style = MaterialTheme.typography.titleMedium, modifier = modifier, actions = actions)
}

/**
 * Tippbares Band über die ganze Zeile (Tafel `a.rn-band-a`): mindestens [AtemDimens.BandRowHeight]
 * hoch, Titel `titleMedium`, darunter optional [meta] (`bodyMedium`, [AtemColors.Text2]), vorn
 * optional [leading] (etwa die [RhythmLine] einer Übung; ab Schrift 1,5 entfällt sie, damit der Name
 * ganz bleibt – wie die Kurve der Übungszeile in 2.11), am Ende der Chevron in [AtemColors.Text3]
 * auf der Mitte der ersten Titelzeile – oder ein anderes Zeichen ([trailing], etwa ▶ „beginnt“ in RN-2).
 * Die Meta bricht nur an ihren Punkten um ([DotText]). Unter der Meta optional [extra] (Dauer und Studienlage). Ein Fokus-Stopp mit Rolle Button; Titel und
 * Meta bilden den Namen, [onClickLabel] sagt, wohin es geht. Sanskrit im Titel steht kursiv ([italicSanskrit]; Kapitel der
 * Yoga-Lehre).
 */
@Composable
fun BandRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    meta: String? = null,
    onClickLabel: String? = null,
    trailing: ImageVector = AtemIcons.Chevron,
    leading: (@Composable () -> Unit)? = null,
    extra: (@Composable () -> Unit)? = null,
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    val titleLine = rememberLineHeight(titleStyle)
    Box(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .topLine()
            .clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
            .padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.BandPaddingV),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
            verticalAlignment = Alignment.Top,
        ) {
            if (leading != null && LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE) {
                Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { leading() }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
                Text(italicSanskrit(title), style = titleStyle, color = AtemColors.Text, modifier = Modifier.testTag(BAND_TITLE_TAG))
                if (meta != null) DotText(meta, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                extra?.invoke()
            }
            Box(Modifier.size(AtemDimens.IconDefault, titleLine).testTag(BAND_INDICATOR_TAG), contentAlignment = Alignment.Center) {
                Icon(trailing, contentDescription = null, tint = AtemColors.Text3) // dekorativ: den Namen trägt die Zeile
            }
        }
    }
}

/**
 * Verweis-Zeilen (E-11, Entscheidung 2026-12-02: Verweise nie als Pille; UX-Prüfung Befund 13): je Verweis eine Zeile
 * mindestens 48 dp hoch über die Breite des Inhalts – das Wort `bodyLarge` in [AtemColors.Text] (Sanskrit kursiv über
 * [label], [italicSanskrit]), am Ende das leise Chevron, mittig auf der ersten Zeile. Ohne Linie zwischen den Zeilen, ohne
 * Rand und Fläche: So sieht ein Verweis nie wie eine Wahl aus. Das Wort bricht nur zwischen Wörtern um. Ein Tipp öffnet ein
 * Blatt (Kurz-Tafel, Begriff) oder führt weiter ([onClick]). Für Verweise mitten in einer Seite (Lehre „Üben mit“, Körper
 * „Setzt hier an“, Tafel „Begriffe“ und „Siehe auch“, Sprünge der Begriffe); ein Band, das als Ganzes woandershin führt,
 * bleibt eine [BandRow], ein einzelner leiser Weg ein [TextLink].
 *
 * TalkBack: je Zeile ein Stopp `Role.Button` mit dem Namen [spoken] („Begriff HRV erklären“); [itemModifier] erreicht eine
 * Zeile (Fokus-Ziel).
 */
@Composable
fun <T> LinkRows(
    items: List<T>,
    label: (T) -> AnnotatedString,
    spoken: (T) -> String,
    onClick: (T) -> Unit,
    modifier: Modifier = Modifier,
    itemModifier: (T) -> Modifier = { Modifier },
) {
    val style = MaterialTheme.typography.bodyLarge
    val line = rememberLineHeight(style)
    Column(modifier.fillMaxWidth()) {
        items.forEach { item ->
            val name = spoken(item)
            Row(
                modifier = itemModifier(item)
                    .fillMaxWidth()
                    .heightIn(min = AtemDimens.MinTouchTarget)
                    .clickable(role = Role.Button) { onClick(item) }
                    .semantics { contentDescription = name }
                    .padding(vertical = AtemDimens.GapSmall),
                horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
                verticalAlignment = Alignment.Top,
            ) {
                Text(label(item), style = style, color = AtemColors.Text, modifier = Modifier.weight(1f))
                Box(Modifier.size(AtemDimens.IconMark, line), contentAlignment = Alignment.Center) {
                    Icon(AtemIcons.Chevron, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: den Namen trägt die Zeile
                }
            }
        }
    }
}

/**
 * Eigene Zeile in der Art eines Bands, die über die ganze Breite zeichnet (Linie, Fläche „gewählt“): Im Blatt läuft sie
 * randlos wie [BandRow], auf Seiten unverändert. Ihr Inhalt setzt den Innenrand selbst ([AtemDimens.BandPaddingH]), dann
 * steht ihr Text an derselben Kante wie Titel und Bänder des Blatts – etwa die Zeilen des Startpunkts im Editor (RN-28),
 * die vorher 12 dp weiter innen standen als der Rest des Blatts (Scheibe 5).
 */
@Composable
fun BandBleed(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(Modifier.bandBleed(LocalBandBleed.current).then(modifier).fillMaxWidth()) {
        CompositionLocalProvider(LocalBandBleed provides 0.dp) { content() }
    }
}

/**
 * Wie weit Bänder seitlich über den Innenrand ihres Behälters hinausreichen: [AtemSheet] setzt ihn auf seinen Innenrand
 * ([AtemDimens.BandPaddingH]), auf Seiten ist er 0. So laufen [Band], [BandRow], [BandBleed], [PlateSection], [GroupHeader],
 * [ExerciseRow], die Zeilen von Meins und Logbuch, [PlateAction], [PlateActionGroup] und [InlineConfirm] im Blatt randlos wie
 * auf Seiten, und ihr Text steht an derselben Kante wie Titel und freie Elemente des Blatts – vorher rückten Blätter Bänder
 * doppelt ein (36 statt 20 dp, UX-Prüfung 2026-12-02).
 */
internal val LocalBandBleed = staticCompositionLocalOf { 0.dp }

/** Lässt ein Band um [bleed] auf beiden Seiten über die Grenzen seines Platzes hinausreichen (0: unverändert). */
internal fun Modifier.bandBleed(bleed: Dp): Modifier = if (bleed <= 0.dp) {
    this
} else {
    layout { measurable, constraints ->
        val side = bleed.roundToPx()
        val wide = if (constraints.hasBoundedWidth) {
            constraints.copy(minWidth = constraints.minWidth + 2 * side, maxWidth = constraints.maxWidth + 2 * side)
        } else {
            constraints
        }
        val placeable = measurable.measure(wide)
        layout((placeable.width - 2 * side).coerceAtLeast(0), placeable.height) { placeable.placeRelative(-side, 0) }
    }
}

/**
 * Ab dieser Schriftgröße steht vor einer Zeile nichts mehr ([BandRow], [ExerciseRow], [ExpandRow], Zeilen der Lese-Seiten):
 * Der Platz gehört dem Namen.
 */
const val LEADING_MAX_FONT_SCALE = 1.5f

/** Titelzeile mit Aktionen, gemeinsam für [BandHeader] und den Kopf der [AtemSheet]. */
@Composable
internal fun TitleRow(
    title: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val titleLine = rememberLineHeight(style)
    Row(
        modifier = modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        verticalAlignment = Alignment.Top,
    ) {
        val titleText = Modifier
            .testTag(BAND_TITLE_TAG)
            .semantics { heading() }
        if (subtitle == null) {
            Text(text = title, style = style, color = AtemColors.Text, modifier = titleText.weight(1f))
        } else {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny / 2)) {
                Text(text = title, style = style, color = AtemColors.Text, modifier = titleText)
                // Passt die Zeile nicht, steht jeder Teil auf einer eigenen Zeile (nie „·“ am Zeilenende, TEXT-10).
                DotText(subtitle, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
        }
        if (actions != null) {
            Row(
                modifier = Modifier
                    .aroundFirstLine(titleLine)
                    .testTag(BAND_ACTIONS_TAG),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

/** Linie [AtemColors.Line] oben über die ganze Breite (dekorativ, ohne Semantik), wie `border-top` der Tafeln. */
fun Modifier.topLine(): Modifier = drawBehind {
    val stroke = AtemDimens.BorderThin.toPx()
    drawLine(AtemColors.Line, Offset(0f, stroke / 2), Offset(size.width, stroke / 2), stroke)
}

/**
 * Die gewählte Zeile einer Liste (Ablauf im Editor `.ed-ph`, Startpunkt `.sp-zeile`): gewählt Fläche [selectedColor] mit
 * Glut-Rand ringsum ([AtemDimens.BorderControl] in der Form [shape]) – dasselbe Bild für „gewählt“ wie Pille, Segment und
 * Sinn-Schalter (E-11, eine Gestalt, eine Stärke) –, sonst [color]; ohne Häkchen und ohne Gewichtswechsel (§4.5, TYPO-01).
 * Den Zustand für TalkBack setzt die Zeile selbst (`selectable`).
 */
fun Modifier.selectedRowMark(selected: Boolean, color: Color, selectedColor: Color = AtemColors.Surface2, shape: Shape = RectangleShape): Modifier = background(if (selected) selectedColor else color, shape).then(if (selected) Modifier.border(AtemDimens.BorderControl, AtemColors.Ember, shape) else Modifier)

/** Höhe einer Textzeile in [style] bei der aktuellen Schriftgröße (nichtlinear wie das Layout). */
@Composable
internal fun rememberLineHeight(style: TextStyle): Dp = with(LocalDensity.current) { style.lineHeight.toDp() }

/**
 * Stellt Icon-Knöpfe mit ihrer Mitte auf die Mitte der ersten Titelzeile ([line] hoch) und ihren
 * Glyph bündig an die Inhaltskante: Gemeldet wird nur die Zeilenhöhe und die Breite ohne den
 * unsichtbaren Rand am Ende; die 48-dp-Tippfläche ragt darüber hinaus (A11Y-05 bleibt).
 */
internal fun Modifier.aroundFirstLine(line: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0))
    val overhang = ((AtemDimens.MinTouchTarget - AtemDimens.IconDefault) / 2).roundToPx()
    val height = line.roundToPx()
    layout((placeable.width - overhang).coerceAtLeast(0), height) {
        placeable.placeRelative(0, (height - placeable.height) / 2)
    }
}
