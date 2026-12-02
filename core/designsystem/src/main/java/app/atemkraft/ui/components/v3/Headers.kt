package app.atemkraft.ui.components.v3

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Kopfzeile einer Seite (Tafel `.rn-kopf`): 56 dp, links Zurück ([onBack], Name [backDescription],
 * etwa „Zurück zu Wissen“), Titel `titleLarge` in [AtemColors.Text] als Überschrift, rechts die
 * Icon-Aktionen ([action]: sonst höchstens eine; auf der Tafel eines Musters drei – ◉, ✎, Löschen, RN-31).
 * Ein langer Titel läuft einmal als Laufschrift durch, statt umzubrechen; bei „Bewegung reduzieren“ bricht
 * er stattdessen zwischen Wörtern um – nie gekürzt. Mit [showTitle] false steht kein Titel in der Zeile
 * (Tafel RN-3: der Name steht groß darunter); der Titel bleibt `paneTitle`. Die Zeile ist ein Bereich mit
 * `paneTitle` = Titel: TalkBack sagt den Seitenwechsel an (A11Y-07). Ein Titel, der sich auf der Seite ändert (der Name
 * im Editor folgt der Form), bekommt einen festen [paneTitle] („Muster-Editor“) – sonst sagte TalkBack bei jeder Änderung
 * eine neue Seite an.
 */
@Composable
fun PageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backDescription: String = stringResource(R.string.v3_back),
    showTitle: Boolean = true,
    paneTitle: String = title,
    action: (@Composable RowScope.() -> Unit)? = null,
) {
    val pane = paneTitle
    val reduceMotion = rememberReduceMotion()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.HeaderHeight)
            .padding(horizontal = AtemDimens.GapTiny)
            .semantics { this.paneTitle = pane },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
    ) {
        AtemIconButton(icon = AtemIcons.Back, contentDescription = backDescription, onClick = onBack)
        val titleModifier = Modifier
            .weight(1f)
            .padding(horizontal = AtemDimens.GapSmall)
            .semantics { heading() }
        if (!showTitle) {
            Spacer(Modifier.weight(1f))
        } else if (reduceMotion) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = AtemColors.Text, modifier = titleModifier)
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = AtemColors.Text,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                modifier = titleModifier.basicMarquee(iterations = 1),
            )
        }
        action?.invoke(this)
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
            .padding(start = AtemDimens.BandPaddingH, end = AtemDimens.GapSmall)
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
                .padding(horizontal = AtemDimens.ListGap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        ) {
            Icon(AtemIcons.More, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: das Wort ist der Name
            Text(stringResource(R.string.v3_more), style = MaterialTheme.typography.labelLarge, color = AtemColors.Text2)
        }
    }
}

/**
 * Abschnittslabel (Tafel `.rn-label`): kleines Wort in Versalien, `labelSmall` (fett, gesperrt) in
 * [AtemColors.Text3], als Überschrift – „Anlässe“, „Filter“, „Ordnen nach“, „Nach Name“ (RN-13, RN-14).
 * Rechts optional [status] (`bodyMedium`, [AtemColors.Text3]), etwa die Trefferzahl „17 Übungen“; passt
 * beides nicht in eine Zeile, rutscht der Status unter das Label, ein Status mit Trennpunkt („4 Übungen ·
 * 1 Muster“) bricht nur an ihm um ([DotText]). Eine Live-Region setzt der Aufrufer
 * über [statusModifier] (eine je Zustandswechsel, entprellt). Die Versalien sind nur Zeichnung:
 * TalkBack liest das Wort, wie [text] es schreibt. [labelModifier] erreicht das Wort (etwa ein Fokus-Ziel
 * für einen Sprung an den Seitenanfang, KL-13).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    statusModifier: Modifier = Modifier,
    labelModifier: Modifier = Modifier,
    status: String? = null,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        CapsLabel(text, labelModifier.padding(end = AtemDimens.ListGap))
        if (status != null) DotText(status, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = statusModifier)
    }
}

/**
 * Das Wort eines Abschnittslabels: Versalien `labelSmall` in [AtemColors.Text3], Überschrift, gelesen wie
 * geschrieben ([SectionLabel], Kopf eines Tafel-Abschnitts in `PlateSection`).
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
 * Kopf einer Gruppe von Zeilen (Tafel `.au-fam-kopf`, RN-13): Linie oben wie ein [Band], Titel
 * `titleLarge` in [AtemColors.Text] als Überschrift (Köpfe ohne Farbe, auch die Familien: E-2 offen),
 * rechts [count] (`bodyMedium`, [AtemColors.Text3]), etwa „9 Übungen“, „3 zum Lesen“ oder „Familie · 9
 * Übungen“. Passt beides nicht in eine Zeile, rutscht die Zahl unter den Titel; eine Zahl mit Trennpunkt
 * bricht nur an ihm um ([DotText]). Die Zeilen der Gruppe ([ExerciseRow]) folgen ohne eigene Linie.
 * [titleModifier] erreicht den Titel (etwa ein Fokus-Ziel für einen Sprung, KL-13), [countModifier] die
 * Zahl (eine Live-Region setzt der Aufrufer, wie bei [SectionLabel]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupHeader(
    title: String,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    countModifier: Modifier = Modifier,
    count: String? = null,
) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .topLine()
            .padding(start = AtemDimens.BandPaddingH, end = AtemDimens.BandPaddingH, top = AtemDimens.BandPaddingV, bottom = AtemDimens.GapSmall),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
        itemVerticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = AtemColors.Text,
            modifier = titleModifier
                .padding(end = AtemDimens.ListGap)
                .semantics { heading() },
        )
        if (count != null) DotText(count, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = countModifier)
    }
}
