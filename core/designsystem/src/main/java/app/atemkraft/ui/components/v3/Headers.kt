package app.atemkraft.ui.components.v3

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.withoutMarks
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.TapLight

/**
 * Kennung der Laufschrift im Titel eines Kopfs (nur Prüfung, `UEBERDECKT`, `ABGESCHNITTEN`): Sie sitzt vor der
 * Laufschrift, ihr Knoten hat also die Breite der Hülle – das Textlayout die des ganzen Texts.
 */
const val MARQUEE_TITLE_TAG = "laufschrift-titel"

/**
 * Merker am Titel jedes Abschnittskopfs ([SectionHeader], [BandHeader], Kopf eines [PlateSection]): Daran misst das Gate
 * `GRUPPENABSTAND`, ob über dem Kopf mindestens doppelt so viel Luft steht wie darunter (Entscheid 2026-12-05). Ein eigener
 * Schlüssel statt eines Test-Tags, weil die Titelzeile ihren Tag schon für das Gate `ANATOMIE` trägt.
 */
val SectionTitle = SemanticsPropertyKey<Unit>("SectionTitle")

internal fun Modifier.sectionTitle(): Modifier = semantics { set(SectionTitle, Unit) }

/**
 * Kopfzeile einer Seite (Tafel `.rn-kopf`): 56 dp, links Zurück ([onBack], Name [backDescription],
 * etwa „Zurück zu Wissen“), Titel `titleLarge` in [AtemColors.Text] als Überschrift, rechts die
 * Icon-Aktionen ([action]: sonst höchstens eine; auf der Tafel eines Musters drei – ◉, ✎, Löschen, RN-31).
 * Ein langer Titel läuft einmal als Laufschrift durch, statt umzubrechen; bei „Bewegung reduzieren“ bricht
 * er stattdessen zwischen Wörtern um – nie gekürzt. Mit [showTitle] false steht kein Titel in der Zeile
 * (Tafel RN-3: der Name steht groß darunter); der Titel bleibt `paneTitle`. Die Zeile ist ein Bereich mit
 * `paneTitle` = Titel: TalkBack sagt den Seitenwechsel an (A11Y-07). Ein Titel, der sich auf der Seite ändert (der Name
 * im Editor folgt der Form), bekommt einen festen [paneTitle] („Muster-Editor“) – sonst sagte TalkBack bei jeder Änderung
 * eine neue Seite an. Sanskrit im Titel (Kapitel „Fünf *vāyus*“ der Yoga-Lehre) steht kursiv ([italicSanskrit]), `paneTitle`
 * ohne Sternchen.
 *
 * Mit [onTitleClick] ist der Titel selbst ein Knopf (Editor RN-27 `.ed-name`: Tipp benennt um): direkt hinter dem Namen
 * ein kleiner Stift ✎ in [AtemColors.Text2], der stehen bleibt, während der Name die Restbreite bekommt; mindestens
 * 48 dp hoch, Rolle Schaltfläche, Name [titleClickDescription] („Name: Langes Halten, umbenennen“), weiter Überschrift.
 * Ab Schrift 1,5 steht dieser Name in einer eigenen Zeile unter dem Kopf und bricht zwischen Wörtern um: Neben Zurück,
 * „gespeichert“, ↺, ▦ und Diskette blieben ihm sonst nur ein paar Buchstaben (LAYOUT-03). Darunter gemessen: Bleiben ihm
 * neben Zurück und den Aktionen nicht wenigstens die ersten [MIN_TITLE_CHARS] Zeichen (360 dp bei Schrift 1,3 mit
 * „gespeichert“ ↺ ▦), läuft er als Laufschrift in einer eigenen Zeile über die volle Breite (Paket T, 2026-12-04).
 */
@Composable
fun PageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backDescription: String = stringResource(R.string.v3_back),
    showTitle: Boolean = true,
    paneTitle: String = title.withoutMarks(),
    onTitleClick: (() -> Unit)? = null,
    titleClickDescription: String? = null,
    action: (@Composable RowScope.() -> Unit)? = null,
) {
    val pane = paneTitle
    val reduceMotion = rememberReduceMotion()
    // Ab Schrift 1,5 bekäme ein umbenennbarer Name neben Zurück und den Aktionen nur ein paar Buchstaben (LAYOUT-03): Er
    // steht dann in einer eigenen Zeile unter dem Kopf und bricht zwischen Wörtern um.
    val titleBelow = showTitle && onTitleClick != null && LocalDensity.current.fontScale >= LEADING_MAX_FONT_SCALE
    if (showTitle && onTitleClick != null && !titleBelow) {
        MeasuredTitleHeader(title, titleClickDescription, reduceMotion, onTitleClick, onBack, backDescription, action, modifier.semantics { this.paneTitle = pane })
        return
    }
    Column(modifier = modifier.fillMaxWidth().semantics { this.paneTitle = pane }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AtemDimens.HeaderHeight)
                .padding(horizontal = AtemSpace.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        ) {
            AtemIconButton(icon = AtemIcons.Back, contentDescription = backDescription, onClick = onBack)
            val titleModifier = Modifier
                .weight(1f)
                .padding(horizontal = AtemSpace.Inner)
                .semantics { heading() }
            if (!showTitle || titleBelow) {
                Spacer(Modifier.weight(1f))
            } else if (reduceMotion) {
                Text(italicSanskrit(title), style = MaterialTheme.typography.titleLarge, color = AtemColors.Text, modifier = titleModifier)
            } else {
                Text(
                    text = italicSanskrit(title),
                    style = MaterialTheme.typography.titleLarge,
                    color = AtemColors.Text,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = titleModifier.testTag(MARQUEE_TITLE_TAG).basicMarquee(iterations = 1),
                )
            }
            action?.invoke(this)
        }
        if (titleBelow && onTitleClick != null) {
            TitleButton(
                title = title,
                description = titleClickDescription,
                wrap = true,
                onClick = onTitleClick,
                // Rand 12 + Innenrand 8 des Namenknopfs = Textrand 20: Der Knopf reicht sein Polster in den Rand.
                modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge - AtemSpace.Inner), // Abweichung LAYOUT-09: siehe oben
            )
        }
    }
}

/**
 * Kopf mit umbenennbarem Namen unter Schrift 1,5 ([PageHeader] mit `onTitleClick`): Zurück, Name, Aktionen in einer Zeile wie
 * sonst, der Name in der Restbreite. Reicht die Restbreite nicht für die ersten [MIN_TITLE_CHARS] Zeichen samt Stift, steht der
 * Name als Laufschrift in einer eigenen Zeile darunter (bei „Bewegung reduzieren“ bricht er dort um), über dieselbe Breite wie
 * ab Schrift 1,5. Ein Layout ohne zweite Komposition: Zurück und Aktionen werden zuerst gemessen.
 */
@Composable
private fun MeasuredTitleHeader(
    title: String,
    description: String?,
    reduceMotion: Boolean,
    onTitleClick: () -> Unit,
    onBack: () -> Unit,
    backDescription: String,
    action: (@Composable RowScope.() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val style = MaterialTheme.typography.titleLarge
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // Was der Name mindestens braucht: die ersten Zeichen, der Stift mit Abstand und der Innenrand des Knopfs.
    val minRoom = remember(title, style, density, measurer) {
        val text = measurer.measure(title.take(MIN_TITLE_CHARS), style, softWrap = false, maxLines = 1).size.width
        with(density) { text + (AtemDimens.IconMark + AtemSpace.Tight + AtemSpace.Inner * 2).roundToPx() }
    }
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            AtemIconButton(icon = AtemIcons.Back, contentDescription = backDescription, onClick = onBack)
            TitleButton(title, description, reduceMotion, onTitleClick)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) { action?.invoke(this) }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val pad = AtemSpace.Tight.roundToPx()
        val loose = Constraints()
        val back = measurables[0].measure(loose)
        val actions = measurables[2].measure(loose)
        val gaps = if (actions.width > 0) 2 * pad else pad
        val room = (width - 2 * pad - back.width - actions.width - gaps).coerceAtLeast(0)
        val inRow = room >= minRoom
        val rowMin = AtemDimens.HeaderHeight.roundToPx()
        val belowInset = (AtemSpace.TextEdge - AtemSpace.Inner).roundToPx()
        val titleWidth = if (inRow) room else (width - 2 * belowInset).coerceAtLeast(0)
        val name = measurables[1].measure(Constraints(minWidth = titleWidth, maxWidth = titleWidth))
        val rowHeight = maxOf(rowMin, back.height, actions.height, if (inRow) name.height else 0)
        val height = rowHeight + if (inRow) 0 else name.height
        layout(width, height) {
            back.placeRelative(pad, (rowHeight - back.height) / 2)
            actions.placeRelative(width - pad - actions.width, (rowHeight - actions.height) / 2)
            if (inRow) {
                name.placeRelative(pad + back.width + pad, (rowHeight - name.height) / 2)
            } else {
                name.placeRelative(belowInset, rowHeight)
            }
        }
    }
}

/** So viele Zeichen des umbenennbaren Namens müssen neben Zurück und den Aktionen stehen, sonst steht er darunter. */
private const val MIN_TITLE_CHARS = 8

/**
 * Der Name als Knopf zum Umbenennen ([PageHeader] mit `onTitleClick`): mindestens 48 dp hoch, Rolle Schaltfläche, Name
 * [description] (sonst [title]), weiter Überschrift; darin [TitleWithPencil]. Mit [wrap] bricht der Name zwischen
 * Wörtern um (Laufschrift sonst).
 */
@Composable
private fun TitleButton(title: String, description: String?, wrap: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val name = description ?: title
    Box(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            // Ohne runde Form: Sie schnitte die Laufschrift an (ZUGESCHNITTEN); das Licht steht als Pille darüber, ohne zu schneiden.
            .clickable(interactionSource = null, indication = TapLight.Pill, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                heading()
                contentDescription = name
            }
            .padding(horizontal = AtemSpace.Inner),
        contentAlignment = Alignment.CenterStart,
    ) { TitleWithPencil(title, wrap) }
}

/**
 * Name in einem Kopf ohne Zurück (Sitzung, Ende): eine Zeile in der Mitte, die als Laufschrift einmal durchläuft, wenn sie nicht
 * passt – wie der Titel von [PageHeader], nie gekürzt, nie im Wort gebrochen (UX-Prüfung 2026-12-02: der Name der Übung brach
 * im Kopf der Sitzung um); bei „Bewegung reduzieren“ bricht er zwischen Wörtern um. Überschrift; [inlineContent] für Zeichen im
 * Text (der Pfeil „→“ am Ende).
 */
@Composable
fun CenteredMarqueeTitle(
    text: AnnotatedString,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    inlineContent: Map<String, InlineTextContent> = emptyMap(),
) {
    val reduceMotion = rememberReduceMotion()
    Box(modifier.semantics(mergeDescendants = true) { heading() }, contentAlignment = Alignment.Center) {
        if (reduceMotion) {
            Text(text, style = style, color = color, textAlign = TextAlign.Center, inlineContent = inlineContent)
        } else {
            Text(
                text = text,
                style = style,
                color = color,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                inlineContent = inlineContent,
                modifier = Modifier.testTag(MARQUEE_TITLE_TAG).basicMarquee(iterations = 1),
            )
        }
    }
}

/**
 * Name mit Stift dahinter ([PageHeader] mit `onTitleClick`): Der Stift steht immer, der Name bekommt höchstens die
 * Restbreite (eigenes Layout statt `weight(fill = false)`, LAYOUT-03) und läuft als Laufschrift; mit [wrap] („Bewegung
 * reduzieren“, eigene Zeile ab Schrift 1,5) bricht er zwischen Wörtern um. Der Stift steht mittig auf der ersten Zeile.
 */
@Composable
private fun TitleWithPencil(title: String, wrap: Boolean) {
    Layout(
        content = {
            if (wrap) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = AtemColors.Text)
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = AtemColors.Text,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.testTag(MARQUEE_TITLE_TAG).basicMarquee(iterations = 1),
                )
            }
            Icon(AtemIcons.Edit, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: der Titel sagt „umbenennen“
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val pencil = measurables[1].measure(loose)
        val gap = AtemSpace.Tight.roundToPx()
        val text = measurables[0].measure(loose.copy(maxWidth = (constraints.maxWidth - pencil.width - gap).coerceAtLeast(0)))
        val height = maxOf(text.height, pencil.height)
        val firstLine = if (wrap) minOf(text.height, pencil.height * 2) else text.height
        layout(minOf(constraints.maxWidth, text.width + gap + pencil.width), height) {
            text.placeRelative(0, (height - text.height) / 2)
            pencil.placeRelative(text.width + gap, ((firstLine - pencil.height) / 2).coerceAtLeast(0))
        }
    }
}

/**
 * Kopf des Raums (Tafel `.raum-kopf`): 56 dp, links die Marke „atemkraft“ in [AtemColors.Text3],
 * rechts „Mehr“ als Symbol und Wort ([onMore], öffnet die Schicht Mehr). Bereich mit `paneTitle`
 * „Atemraum“; die Überschrift des Raums ist der Gruß darunter, nicht die Marke.
 */
@Composable
fun RaumHeader(onMore: () -> Unit, modifier: Modifier = Modifier) {
    val pane = stringResource(R.string.v3_raum_pane)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.HeaderHeight)
            .padding(start = AtemSpace.TextEdge, end = AtemSpace.Inner)
            .semantics { paneTitle = pane },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(R.string.v3_brand), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text3)
        Row(
            modifier = Modifier
                .heightIn(min = AtemDimens.MinTouchTarget)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.v3_more_action), onClick = onMore)
                .padding(horizontal = AtemSpace.Row),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        ) {
            Icon(AtemIcons.More, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: das Wort ist der Name
            // Regular wie die Marke (Entscheid 2026-12-05: fett nur Kopf, Zeilentitel, Hauptaktion); 16 sp: der Raum trägt drei Größen.
            Text(stringResource(R.string.v3_more), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
        }
    }
}

/**
 * Gruppenlabel (Tafel `.rn-label`; Entscheid des Eigentümers 2026-12-05: 12 sp fett in Versalien, leise Farbe): kleines Wort
 * über einer Gruppe von Wahlen oder Feldern, `labelSmall` in [AtemColors.Text3], als Überschrift – „Anlässe“, „Filter“,
 * „Ordnen nach“, „Nach Name“ (RN-13, RN-14). Kein Abschnittskopf: Der ist [SectionHeader]. Rechts optional [status]
 * (`bodyMedium`, [AtemColors.Text3]), etwa die Trefferzahl „17 Übungen“; passt beides nicht in eine Zeile, rutscht der Status
 * unter das Label, ein Status mit Trennpunkt („4 Übungen · 1 Muster“) bricht nur an ihm um ([DotText]). Eine Live-Region
 * setzt der Aufrufer über [statusModifier] (eine je Zustandswechsel, entprellt). Die Versalien sind nur Zeichnung: TalkBack
 * liest das Wort, wie [text] es schreibt. [labelModifier] erreicht das Wort (etwa ein Fokus-Ziel für einen Sprung an den
 * Seitenanfang, KL-13).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupLabel(
    text: String,
    modifier: Modifier = Modifier,
    statusModifier: Modifier = Modifier,
    labelModifier: Modifier = Modifier,
    status: String? = null,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        CapsLabel(text, labelModifier.padding(end = AtemSpace.Row))
        if (status != null) DotText(status, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = statusModifier)
    }
}

/**
 * Das Wort eines Gruppenlabels: Versalien `labelSmall` in [AtemColors.Text3], Überschrift, gelesen wie geschrieben
 * ([GroupLabel]).
 */
@Composable
internal fun CapsLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = AtemColors.Text3,
        modifier = modifier.semantics {
            heading()
            contentDescription = text
        },
    )
}

/**
 * **Der** Abschnittskopf (Entscheid des Eigentümers 2026-12-05: eine Kopf-Art für alle Seiten, 16 sp fett): Titel
 * `titleMedium` in [AtemColors.Text] als Überschrift (Köpfe ohne Farbe), rechts optional [count] (`bodyMedium`,
 * [AtemColors.Text3]), etwa „9 Übungen“ oder „Familie · 9 Übungen“, oder am Ende höchstens zwei Icon-Knöpfe ([actions]; dann
 * die Anatomie der Titelzeile mit den Tags des Gates `ANATOMIE`, wie [BandHeader]). Passt die Zahl nicht in die Zeile, rutscht
 * sie unter den Titel; eine Zahl mit Trennpunkt bricht nur an ihm um ([DotText]).
 *
 * Gruppen trennt Abstand und Kopf, keine Linie: Der Kopf trägt oben [AtemSpace.Group] (32) und unten [AtemSpace.Inner] (8) –
 * zwischen Gruppen also mindestens doppelt so viel Luft wie darin (Gate `GRUPPENABSTAND`). Mit [first] (erster Inhalt unter
 * dem Seitenkopf) entfällt der Abstand oben. Links und rechts der Textrand [AtemSpace.TextEdge]; in einem Blatt mit Rand
 * reicht der Kopf wie ein Band hinaus ([LocalBandBleed]). [titleModifier] erreicht den Titel (etwa ein Fokus-Ziel für einen
 * Sprung, KL-13), [countModifier] die Zahl (eine Live-Region setzt der Aufrufer, wie bei [GroupLabel]). Statt der Zahl kann
 * rechts eine Marke stehen ([mark], etwa [LoreMark] „Lehre · nicht untersucht“ über einer Gruppe der Lehre – einmal je
 * Gruppe statt in jeder Zeile); sie rutscht wie die Zahl unter den Titel, wenn beides nicht in eine Zeile passt.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    countModifier: Modifier = Modifier,
    count: String? = null,
    first: Boolean = false,
    mark: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val outer = Modifier
        .bandBleed(LocalBandBleed.current)
        .then(modifier)
        .fillMaxWidth()
        .padding(
            start = AtemSpace.TextEdge,
            end = AtemSpace.TextEdge,
            top = if (first) 0.dp else AtemSpace.Group,
            bottom = AtemSpace.Inner,
        )
    if (actions != null) {
        TitleRow(title = title, style = MaterialTheme.typography.titleMedium, modifier = outer, titleModifier = titleModifier.sectionTitle(), actions = actions)
        return
    }
    FlowRow(
        modifier = outer,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        itemVerticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AtemColors.Text,
            modifier = titleModifier
                .sectionTitle()
                .padding(end = AtemSpace.Row)
                .semantics { heading() },
        )
        if (count != null) DotText(count, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = countModifier)
        mark?.invoke()
    }
}
