package app.atemkraft.ui.components.v3

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.tabularFigures

/**
 * Übungszeile in Listen (Tafel `.au-ueb`, RN-13, RN-14, RN-46): Alle Übungen, Suche, Anlässe,
 * Gewohnheiten, eigene Muster, Meins – die [ListRow] einer Übung (Entscheid des Eigentümers 2026-12-05: „Listen: Titel + 1
 * Meta-Zeile, Studienlage als Punkte, Warnung einmal je Gruppe, Teaser nur auf der Tafel“). Keine Atemfigur (KOMP-04 v3): vorn
 * die graue [RhythmLine] aus [rhythm] – die echten, angepassten Werte; ab Schrift 1,5 entfällt sie wie vor der [BandRow], damit
 * der Name ganz bleibt; Gewohnheiten ohne Sitzung haben keine. Daneben die Titelzeile: Name `bodyLarge` (Regular wie in [ListRow]), bei [marked] direkt
 * dahinter die Listenmarke ◉ ([TutMirGutMark] `inList`), am Ende ▶ als [AtemIconButton] – die Aktion der Titelzeile (Glyph
 * bündig an der Inhaltskante, mittig auf der ersten Titelzeile; Tags für das Gate `ANATOMIE`). Ohne [onStart] (Gewohnheit) steht
 * dort der Chevron als Zeichen. Darunter, bis zur Inhaltskante (unter ▶ durch), **eine** Meta-Zeile: [duration], die Punkte der
 * Studienlage ([EvidenceMark] ohne Wort), „eigenes Muster“ und bei [intense] nur das Warnzeichen ⚠ in [AtemColors.Caution] –
 * den Satz dazu sagt die Gruppe einmal (`CautionLine` über oder unter ihr). Keine Linie zwischen den Zeilen einer Gruppe
 * ([SectionHeader]).
 *
 * Zwei Ziele, zwei Fokus-Stopps: Die ganze Zeile (mindestens 64 dp, `Role.Button`) öffnet die Tafel ([onOpen]) und heißt
 * „Name[, eigenes Muster], Dauer, Studienlage[, nur gesund und ausgeruht][, Tut mir gut]“ (ohne „Tafel:“ davor, UX-Prüfung
 * 2026-12-02) ([durationSpoken] schreibt die Dauer aus; der Name verdeckt keinen sichtbaren Text, A11Y-02); ▶ beginnt
 * ([onStart]) und heißt „Name beginnen“. Was eine Zeile zeigt, ist, was läuft: Dauer und Kurve rechnet der Aufrufer mit der
 * gespeicherten Anpassung (`SessionPlanFactory.adjusted`, [durationLabel]).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseRow(
    title: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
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
    val shownRhythm = rhythm
    ListRow(
        title = title,
        onClick = onOpen,
        modifier = modifier,
        spoken = label,
        leading = shownRhythm?.let { line -> { RhythmLine(line) } },
        titleContent = { titleModifier -> RowTitle(title, marked, titleModifier) },
        action = onStart?.let { start ->
            { AtemIconButton(AtemIcons.Play, contentDescription = stringResource(R.string.v3_row_start, title), onClick = start, tint = AtemColors.Text) }
        },
        metaContent = if (duration != null || evidence != null || ownPattern || intense) {
            {
                if (duration != null) Text(duration, style = MaterialTheme.typography.bodyMedium.tabularFigures(), color = AtemColors.Text2)
                if (evidence != null) EvidenceMark(evidence)
                if (ownPattern) Text(own, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
                // Nur das Zeichen: den Satz sagt die Gruppe einmal.
                if (intense) Icon(AtemIcons.Caution, contentDescription = null, tint = AtemColors.Caution, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: die Zeile sagt „nur gesund und ausgeruht“
            }
        } else {
            null
        },
    )
}

/**
 * Name der Zeile; bei [marked] steht ◉ direkt hinter dem letzten Wort (Tafel `.au-tmg`), als Teil des
 * Texts: Bricht der Name um, wandert die Marke mit, statt am Zeilenende zu kleben.
 */
@Composable
private fun RowTitle(title: String, marked: Boolean, modifier: Modifier = Modifier) {
    // Wie der Titel jeder Listenzeile ([ListRow]): Regular, fett ist der Abschnittskopf.
    val style = MaterialTheme.typography.bodyLarge
    if (!marked) {
        Text(title, style = style, color = AtemColors.Text, modifier = modifier)
        return
    }
    val density = LocalDensity.current
    val markWidth = with(density) { (AtemDimens.MarkInList + AtemSpace.Inner).toSp() }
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
