package app.atemkraft.ui.components.v3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.tabularFigures

/**
 * Übungszeile in Listen (Tafel `.au-ueb`, RN-13, RN-14, RN-46): Alle Übungen, Suche, Anlässe,
 * Gewohnheiten, eigene Muster. Keine Atemfigur (KOMP-04 v3): vorn die graue [RhythmLine] aus
 * [rhythm] – die echten, angepassten Werte; ab Schrift 1,5 entfällt sie wie vor der [BandRow], damit
 * der Name ganz bleibt; Gewohnheiten ohne Sitzung haben keine. Daneben die Titelzeile: Name
 * `titleMedium`, bei [marked] direkt dahinter die Listenmarke ◉ ([TutMirGutMark] `inList`), am Ende ▶
 * als [AtemIconButton] – die Aktion der Titelzeile (Glyph bündig an der Inhaltskante, mittig auf der
 * ersten Titelzeile; Tags für das Gate `ANATOMIE`). Ohne [onStart] (Gewohnheit) steht dort der Chevron
 * als Zeichen. Darunter, bis zur Inhaltskante (unter ▶ durch): Meta ([duration], [EvidenceMark],
 * „eigenes Muster“), bei [intense] die [CautionMark] „nur gesund & ausgeruht“ und der Satz
 * [sentence] in [AtemColors.Text3]. Keine Linie zwischen den Zeilen einer Gruppe ([GroupHeader]).
 *
 * Zwei Ziele, zwei Fokus-Stopps: Die ganze Zeile (mindestens 64 dp, `Role.Button`) öffnet die Tafel
 * ([onOpen]) und heißt „Name[, eigenes Muster], Dauer, Studienlage[, nur gesund und
 * ausgeruht][, Tut mir gut]. Satz“ (ohne „Tafel:“ davor, UX-Prüfung 2026-12-02) ([durationSpoken] schreibt die Dauer aus, [spokenSentence] die Sekunden
 * im Satz – der Name der Zeile verdeckt keinen sichtbaren Text, A11Y-02); ▶ beginnt ([onStart]) und heißt
 * „Name beginnen“. Was eine Zeile zeigt, ist, was läuft: Dauer und Kurve rechnet der Aufrufer mit der
 * gespeicherten Anpassung (`SessionPlanFactory.adjusted`, [durationLabel]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseRow(
    title: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    sentence: String? = null,
    duration: String? = null,
    durationSpoken: String? = duration,
    evidence: EvidenceLevel? = null,
    intense: Boolean = false,
    ownPattern: Boolean = false,
    marked: Boolean = false,
    rhythm: BreathRhythm? = null,
    onStart: (() -> Unit)? = null,
) {
    val own = stringResource(R.string.v3_own_pattern)
    // Ohne „Tafel:“ davor (UX-Prüfung 2026-12-02, Wörter): Die Zeile heißt, was sie zeigt; dass sie öffnet, sagt ihre Rolle.
    val label = listOfNotNull(
        title,
        own.takeIf { ownPattern },
        durationSpoken,
        evidence?.let { evidenceWord(it) },
        stringResource(R.string.v3_caution_healthy_spoken).takeIf { intense },
        stringResource(R.string.v3_tut_mir_gut).takeIf { marked },
    ).joinToString(", ")
    val spoken = if (sentence != null) "$label. ${spokenSentence(sentence)}" else label
    val titleStyle = MaterialTheme.typography.titleMedium
    val titleLine = rememberLineHeight(titleStyle)
    val shownRhythm = rhythm?.takeIf { LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE }
    Box(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = AtemDimens.BandRowHeight)
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = spoken }
            .padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.ExerciseRowPaddingV),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap), verticalAlignment = Alignment.Top) {
            if (shownRhythm != null) {
                Box(Modifier.heightIn(min = titleLine), contentAlignment = Alignment.Center) { RhythmLine(shownRhythm) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag(BAND_HEADER_TAG),
                    horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
                    verticalAlignment = Alignment.Top,
                ) {
                    RowTitle(title, marked, Modifier.weight(1f).testTag(BAND_TITLE_TAG))
                    if (onStart != null) {
                        Row(Modifier.aroundFirstLine(titleLine).testTag(BAND_ACTIONS_TAG), verticalAlignment = Alignment.CenterVertically) {
                            AtemIconButton(AtemIcons.Play, contentDescription = stringResource(R.string.v3_row_start, title), onClick = onStart, tint = AtemColors.Text)
                        }
                    } else {
                        Box(Modifier.size(AtemDimens.IconDefault, titleLine).testTag(BAND_INDICATOR_TAG), contentAlignment = Alignment.Center) {
                            Icon(AtemIcons.Chevron, contentDescription = null, tint = AtemColors.Text3) // dekorativ: den Namen trägt die Zeile
                        }
                    }
                }
                if (duration != null || evidence != null || ownPattern) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
                        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (duration != null) Text(duration, style = MaterialTheme.typography.bodyMedium.tabularFigures(), color = AtemColors.Text2)
                        if (evidence != null) EvidenceMark(evidence)
                        if (ownPattern) Text(own, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                    }
                }
                if (intense) CautionMark(stringResource(R.string.v3_caution_healthy))
                // Sätze eigener Muster nennen den Takt mit Punkten („Einatmen 4 s · Ausatmen 8 s. …“): Sie brechen nur dort um.
                if (sentence != null) DotText(sentence, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
            }
        }
    }
}

/**
 * Name der Zeile; bei [marked] steht ◉ direkt hinter dem letzten Wort (Tafel `.au-tmg`), als Teil des
 * Texts: Bricht der Name um, wandert die Marke mit, statt am Zeilenende zu kleben.
 */
@Composable
private fun RowTitle(title: String, marked: Boolean, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.titleMedium
    if (!marked) {
        Text(title, style = style, color = AtemColors.Text, modifier = modifier)
        return
    }
    val density = LocalDensity.current
    val markWidth = with(density) { (AtemDimens.MarkInList + AtemDimens.GapSmall).toSp() }
    val markHeight = with(density) { AtemDimens.MarkInList.toSp() }
    val text = buildAnnotatedString {
        append(title)
        appendInlineContent(MARK_ID)
    }
    val inline = mapOf(
        MARK_ID to InlineTextContent(Placeholder(markWidth, markHeight, PlaceholderVerticalAlign.TextCenter)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) { TutMirGutMark(inList = true) }
        },
    )
    Text(text, style = style, color = AtemColors.Text, inlineContent = inline, modifier = modifier)
}

private const val MARK_ID = "tut-mir-gut"
