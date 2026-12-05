package app.atemkraft.ui.components.v3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * **Die** Listenzeile (Entscheid des Eigentümers 2026-12-05: „Listen: Titel + 1 Meta-Zeile“): Titel `bodyLarge` (16 sp
 * Regular wie die Zeile einer M3-Liste – fett ist der Abschnittskopf darüber, so trennt das Gewicht Kopf und Zeilen; Gate
 * `FETT`) in [AtemColors.Text], darunter **eine** Meta-Zeile – [meta] (`bodyMedium`, [AtemColors.Text2],
 * bricht nur an ihren Punkten um, [DotText]) und/oder [metaContent] in derselben Zeile (etwa Dauer und die Punkte der
 * Studienlage, [EvidenceMark] ohne Wort). Am Ende **eine** Aktion ([action], etwa ▶ als [AtemIconButton]: Glyph bündig,
 * mittig auf der ersten Titelzeile) oder, ohne sie, das Zeichen [trailing] in [AtemColors.Text3] (ab Werk der Chevron);
 * vorn optional [leading] (die Rhythmuskurve einer Übung; ab Schrift 1,5 entfällt sie, damit der Name ganz bleibt).
 * Test-Tags für das Gate `ANATOMIE` wie die Titelzeile eines Bands.
 *
 * Mindestens [AtemDimens.BandRowHeight] hoch, Innenrand [AtemSpace.TextEdge] × [AtemSpace.Inner]; mit [divider] eine Linie
 * oben – Linien gibt es nur zwischen Zeilen einer Liste (die erste Zeile unter einem Kopf hat keine). Was die Zeile nicht
 * zeigen soll: Teaser (nur auf der Tafel), Studienlage als Wort, Warnung je Zeile (einmal je Gruppe). [below] bleibt nur für
 * die Übergangszeit der Seiten (Warnzeile, Satz der Suche) und soll leer sein.
 *
 * Ein Fokus-Stopp mit Rolle Button ([onClick]); [spoken] ersetzt den Namen aus Titel und Meta (etwa mit ausgeschriebener
 * Dauer), [onClickLabel] sagt, wohin es geht. Die Aktion ist ein eigener Stopp mit eigenem Namen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    meta: String? = null,
    metaContent: (@Composable FlowRowScope.() -> Unit)? = null,
    onClickLabel: String? = null,
    spoken: String? = null,
    divider: Boolean = false,
    trailing: ImageVector = AtemIcons.Chevron,
    leading: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    below: (@Composable () -> Unit)? = null,
    titleContent: (@Composable (Modifier) -> Unit)? = null,
) {
    val titleStyle = MaterialTheme.typography.bodyLarge
    val titleLine = rememberLineHeight(titleStyle)
    Box(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .then(if (divider) Modifier.topLine() else Modifier)
            .clickable(role = Role.Button, onClickLabel = onClickLabel, onClick = onClick)
            .then(if (spoken != null) Modifier.semantics { contentDescription = spoken } else Modifier)
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.Top) {
            if (leading != null && LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE) {
                Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { leading() }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
                    horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                    verticalAlignment = Alignment.Top,
                ) {
                    val titleModifier = Modifier.weight(1f).testTag(BAND_TITLE_TAG)
                    if (titleContent != null) {
                        titleContent(titleModifier)
                    } else {
                        Text(italicSanskrit(title), style = titleStyle, color = AtemColors.Text, modifier = titleModifier)
                    }
                    if (action != null) {
                        Row(Modifier.aroundFirstLine(titleLine).testTag(BAND_ACTIONS_TAG), verticalAlignment = Alignment.CenterVertically) { action() }
                    } else {
                        Box(Modifier.size(AtemDimens.IconDefault, titleLine).testTag(BAND_INDICATOR_TAG), contentAlignment = Alignment.Center) {
                            Icon(trailing, contentDescription = null, tint = AtemColors.Text3) // dekorativ: den Namen trägt die Zeile
                        }
                    }
                }
                if (meta != null || metaContent != null) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
                        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (meta != null) DotText(meta, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                        metaContent?.invoke(this)
                    }
                }
                below?.invoke()
            }
        }
    }
}
