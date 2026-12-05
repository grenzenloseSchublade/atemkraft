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
import app.atemkraft.ui.theme.v3.AtemSpace

/** Titelzeile eines Bands oder einer Schicht (Anatomie wie `CardHeader`, Gate `ANATOMIE`). */
const val BAND_HEADER_TAG = "anatomie-bandkopf"

/** Titel in einer Band-Titelzeile. */
const val BAND_TITLE_TAG = "anatomie-bandtitel"

/** Aktionen am Ende einer Band-Titelzeile (Glyph bündig, mittig auf der ersten Titelzeile). */
const val BAND_ACTIONS_TAG = "anatomie-bandaktionen"

/** Nicht klickbares Zeichen am Ende einer Band-Titelzeile (Chevron). */
const val BAND_INDICATOR_TAG = "anatomie-bandzeichen"

/**
 * Band (designsystem-v3 §4, Tafel `.rn-band`): eine Gruppe über die volle Breite statt Karte, Innenrand
 * [AtemSpace.TextEdge] × [AtemSpace.Row], Inhalt mit [AtemSpace.Inner] untereinander; mit [filled] auf der Fläche
 * [AtemColors.Surface1] (darin ist die leise Fläche die Nacht, [OnSurface]). Seit dem Entscheid des Eigentümers 2026-12-05
 * ohne Linie oben: Zwei Bänder trennt ihr Innenrand (zusammen [AtemSpace.Group]) und der Kopf ([BandHeader]), Linien gibt
 * es nur zwischen Zeilen einer Liste. Aktionen nur auf der Titelzeile; ein Band, das als Ganzes woandershin führt, ist eine
 * [BandRow].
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
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        // Das Band reicht schon über den Rand des Blatts hinaus; was darin steht, nicht noch einmal (wie PlateActionGroup).
        CompositionLocalProvider(LocalBandBleed provides 0.dp, LocalOnSurface provides (filled || LocalOnSurface.current)) { content() }
    }
}

/**
 * Titelzeile eines Bands – derselbe Abschnittskopf wie [SectionHeader] (16 sp fett), nur ohne eigenen Abstand, weil das Band
 * ihn mitbringt: [title] `titleMedium` in [AtemColors.Text] (Köpfe ohne Farbe, FARBE-07) als Überschrift, am Ende höchstens zwei Icon-Knöpfe ([actions], z. B. ◉ und ✎). Die Knöpfe stehen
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
    TitleRow(title = title, style = MaterialTheme.typography.titleMedium, modifier = modifier, titleModifier = Modifier.sectionTitle(), actions = actions)
}

/**
 * Tippbares Band über die ganze Zeile (Tafel `a.rn-band-a`): die [ListRow] mit Linie oben – Titel, optional [meta], vorn
 * optional [leading] (etwa die [RhythmLine] einer Übung; ab Schrift 1,5 entfällt sie), am Ende der Chevron oder ein anderes
 * Zeichen ([trailing], etwa ▶ „beginnt“ in RN-2). Unter der Meta optional [extra] (nur für die Übergangszeit der Seiten,
 * siehe [ListRow]). Ein Fokus-Stopp mit Rolle Button; Titel und Meta bilden den Namen, [onClickLabel] sagt, wohin es geht.
 * Sanskrit im Titel steht kursiv ([italicSanskrit]; Kapitel der Yoga-Lehre).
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
    ListRow(
        title = title,
        onClick = onClick,
        modifier = modifier,
        meta = meta,
        onClickLabel = onClickLabel,
        divider = true,
        trailing = trailing,
        leading = leading,
        below = extra,
    )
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
                    .padding(vertical = AtemSpace.Inner),
                horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                verticalAlignment = Alignment.Top,
            ) {
                Text(label(item), style = style, color = AtemColors.Text, modifier = Modifier.weight(1f))
                // Chevron so groß wie in jeder Listenzeile ([ListRow], 24 dp; Prüfung 2026-12-05: vorher 18 dp, zwei Größen für dieselbe Art Zeile).
                Box(Modifier.size(AtemDimens.IconDefault, line), contentAlignment = Alignment.Center) {
                    Icon(AtemIcons.Chevron, contentDescription = null, tint = AtemColors.Text3) // dekorativ: den Namen trägt die Zeile
                }
            }
        }
    }
}

/**
 * Eigene Zeile in der Art eines Bands, die über die ganze Breite zeichnet (Linie, Fläche „gewählt“): Im Blatt läuft sie
 * randlos wie [BandRow], auf Seiten unverändert. Ihr Inhalt setzt den Innenrand selbst ([AtemSpace.TextEdge]), dann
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
 * ([AtemSpace.TextEdge]), auf Seiten ist er 0. So laufen [Band], [BandRow], [BandBleed], [PlateSection], [SectionHeader],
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

/** Titelzeile mit Aktionen, gemeinsam für [BandHeader], [SectionHeader] mit Aktionen und den Kopf der [AtemSheet]. */
@Composable
internal fun TitleRow(
    title: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val titleLine = rememberLineHeight(style)
    Row(
        modifier = modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        verticalAlignment = Alignment.Top,
    ) {
        val titleText = titleModifier
            .testTag(BAND_TITLE_TAG)
            .semantics { heading() }
        if (subtitle == null) {
            Text(text = title, style = style, color = AtemColors.Text, modifier = titleText.weight(1f))
        } else {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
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
 * Die gewählte Zeile einer Liste (Ablauf im Editor `.ed-ph`, Startpunkt `.sp-zeile`): Fläche [color], gewählt mit Glut-Rand
 * ringsum ([AtemDimens.BorderChosen] in der Form [shape]) – dasselbe Bild für „gewählt“ wie Wahl, Segment und Sinn-Schalter
 * (E-11, eine Gestalt, eine Stärke; seit 2026-12-05 ohne eigene Fläche) –; ohne Häkchen und ohne Gewichtswechsel (§4.5,
 * TYPO-01). Den Zustand für TalkBack setzt die Zeile selbst (`selectable`).
 */
fun Modifier.selectedRowMark(selected: Boolean, color: Color, shape: Shape = RectangleShape): Modifier = background(color, shape).then(if (selected) Modifier.border(AtemDimens.BorderChosen, AtemColors.Ember, shape) else Modifier)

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
