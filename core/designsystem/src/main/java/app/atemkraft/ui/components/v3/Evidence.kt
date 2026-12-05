package app.atemkraft.ui.components.v3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace

/** Ein Weg am Ende eines Blatts („Wie sicher ist das Wissen? ›“): [text] als leiser Link, [onClick] nach dem Schließen; TalkBack hört ihn ohne „›“. */
@Immutable
data class SheetLink(val text: String, val onClick: () -> Unit)

/**
 * Blatt Studienlage (RN-48), geteilt von Tafel und Wissen (Abdeckung 150): was ein Etikett sagt, die drei Stufen mit Marke
 * und Satz, die Quellen in Kurzform und ein Weg ([link]). Mit [level] heißt es „Studienlage: <Stufe>“ und nennt an dieser
 * Stufe „Diese Übung.“; ohne (aus Wissen, RN-7 „Wie sicher ist das Wissen?“) heißt es „Studienlage“ und hebt keine hervor.
 * [sources] stehen je in einer Zeile unter „Quellen dieser Übung“ (die Tafel reiht sie mit „·“; bei großer Schrift bräche
 * die Reihe mitten in „u. a.“); leer entfällt der Abschnitt. Der Link schließt erst das Blatt, dann führt er weiter.
 */
@Composable
fun EvidenceLevelsSheet(
    level: EvidenceLevel?,
    sources: List<String>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    link: SheetLink? = null,
) {
    val title = if (level != null) stringResource(R.string.v3_evidence_sheet_title, evidenceWord(level)) else stringResource(R.string.v3_evidence_sheet_title_all)
    AtemSheet(title = title, onDismiss = onDismiss, modifier = modifier) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
            Text(stringResource(R.string.v3_evidence_sheet_intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            EvidenceLevel.entries.forEach { stage ->
                Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                    EvidenceMark(stage, withWord = true)
                    val text = stringResource(
                        when (stage) {
                            EvidenceLevel.WELL_SUPPORTED -> R.string.v3_evidence_sheet_well
                            EvidenceLevel.STUDIED -> R.string.v3_evidence_sheet_studied
                            EvidenceLevel.LITTLE_STUDIED -> R.string.v3_evidence_sheet_little
                        },
                    )
                    val bold = MaterialTheme.typography.labelLarge.fontWeight
                    val thisOne = stringResource(R.string.v3_evidence_sheet_this)
                    Text(
                        buildAnnotatedString {
                            append(text)
                            if (stage == level) {
                                append(' ')
                                withStyle(SpanStyle(fontWeight = bold, color = AtemColors.Text)) { append(thisOne) }
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtemColors.Text2,
                    )
                }
            }
            if (sources.isNotEmpty()) {
                // Der eine Abschnittskopf und die Quellen als Meta (14 sp): Das Blatt trägt drei Größen (Gate `GROESSEN`).
                SectionHeader(stringResource(R.string.v3_evidence_sheet_sources))
                Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                    sources.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text) }
                }
            }
            if (link != null) {
                // Das „›“ ist Zeichen, kein Wort (A11Y-06): TalkBack hört nur den Weg.
                val spoken = link.text.removeSuffix(LINK_MARK).trimEnd()
                TextLink(link.text, onClick = { sheet.closeThen(link.onClick) }, modifier = Modifier.semantics { contentDescription = spoken })
            }
        }
    }
}

/** Das Zeichen am Ende eines Wegs (dekorativ). */
private const val LINK_MARK = "›"
