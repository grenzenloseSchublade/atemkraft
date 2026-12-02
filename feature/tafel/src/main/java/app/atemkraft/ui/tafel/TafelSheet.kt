package app.atemkraft.ui.tafel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import app.atemkraft.data.Glossary
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.tafel.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.AtemSheetScope
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.evidenceWord
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/** Das offene Blatt [key] ([TafelSheets]) über der Tafel; unbekannt oder ohne Inhalt: keins. */
@Composable
internal fun TafelSheet(
    key: String?,
    ready: TafelUiState.Ready,
    onDismiss: () -> Unit,
    onGlossary: () -> Unit,
    adjust: AdjustCallbacks,
    resetNote: ResetNote?,
) {
    when {
        key == TafelSheets.ADJUST || key == TafelSheets.ADJUST_PHASES -> {
            AdjustSheet(ready, phasesOpen = key == TafelSheets.ADJUST_PHASES, adjust = adjust, resetNote = resetNote, onDismiss = onDismiss)
        }

        key == TafelSheets.EVIDENCE -> {
            val studies = ready.view.sections.filterIsInstance<TafelSection.Studies>().firstOrNull()
            val level = studies?.level ?: return
            EvidenceSheet(level, studies.sources, onDismiss, onGlossary)
        }

        key != null && key.startsWith(TafelSheets.TERM_PREFIX) -> {
            val name = key.removePrefix(TafelSheets.TERM_PREFIX)
            val term = Glossary.all.firstOrNull { it.name == name } ?: return
            TermSheet(term, onDismiss, onGlossary)
        }
    }
}

/**
 * Blatt Studienlage (RN-48): Titel „Studienlage: <Stufe>“, was ein Etikett sagt, die drei Stufen mit Marke und Satz
 * („Diese Übung.“ an ihrer Stufe), die Quellen dieser Übung in Kurzform und „Alle Begriffe ›“ (bis Scheibe 6 die Seite
 * von 2.11; „Wie sicher ist das Wissen? ›“ kommt mit Wissen).
 */
@Composable
private fun EvidenceSheet(level: EvidenceLevel, sources: List<String>, onDismiss: () -> Unit, onGlossary: () -> Unit) {
    AtemSheet(title = stringResource(R.string.tafel_evidence_title, evidenceWord(level)), onDismiss = onDismiss) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap)) {
            Text(stringResource(R.string.tafel_evidence_intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            EvidenceLevel.entries.forEach { stage ->
                Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
                    EvidenceMark(stage)
                    val text = stringResource(
                        when (stage) {
                            EvidenceLevel.WELL_SUPPORTED -> R.string.tafel_evidence_well
                            EvidenceLevel.STUDIED -> R.string.tafel_evidence_studied
                            EvidenceLevel.LITTLE_STUDIED -> R.string.tafel_evidence_little
                        },
                    )
                    val bold = MaterialTheme.typography.labelLarge.fontWeight
                    val thisOne = stringResource(R.string.tafel_evidence_this)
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
                SectionLabel(stringResource(R.string.tafel_evidence_sources), modifier = Modifier.padding(top = AtemDimens.GapSmall))
                // Je Quelle eine Zeile (RN-48 reiht sie mit „·“; bei großer Schrift bräche die Reihe mitten in „u. a.“).
                Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny)) {
                    sources.forEach { Text(it, style = MaterialTheme.typography.labelLarge, color = AtemColors.Text) }
                }
            }
            AllTerms(sheet, onGlossary)
        }
    }
}

/** Blatt eines Begriffs (RN-37): Titel das kurze Wort, der ganze Name (wenn länger), die Erklärung, „Alle Begriffe ›“. */
@Composable
private fun TermSheet(term: GlossaryTerm, onDismiss: () -> Unit, onGlossary: () -> Unit) {
    val short = shortTermName(term.name)
    AtemSheet(title = short.withoutMarks(), onDismiss = onDismiss) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap)) {
            if (short != term.name) Text(italicSanskrit(term.name), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            Text(plateText(term.definition), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            AllTerms(sheet, onGlossary)
        }
    }
}

/** „Alle Begriffe ›“: schließt das Blatt, dann die Seite „Begriffe“ (bis Scheibe 6 die von 2.11). */
@Composable
private fun AllTerms(sheet: AtemSheetScope, onGlossary: () -> Unit) {
    TextLink(stringResource(R.string.tafel_terms_all), onClick = { sheet.closeThen(onGlossary) })
}
