package app.atemkraft.ui.tafel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.atemkraft.data.Glossary
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.tafel.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.AtemSheetScope
import app.atemkraft.ui.components.v3.EvidenceLevelsSheet
import app.atemkraft.ui.components.v3.SheetLink
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/** Das offene Blatt [key] ([TafelSheets]) über der Tafel; unbekannt oder ohne Inhalt: keins. */
@Composable
internal fun TafelSheet(
    key: String?,
    ready: TafelUiState.Ready,
    onDismiss: () -> Unit,
    onGlossary: (term: String?) -> Unit,
    onKnowledge: () -> Unit,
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
            // Blatt Studienlage (RN-48) aus dem Designsystem; „Wie sicher ist das Wissen? ›“ führt nach Wissen (RN-7).
            EvidenceLevelsSheet(level, studies.sources, onDismiss, link = SheetLink(stringResource(R.string.tafel_evidence_knowledge), onKnowledge))
        }

        key != null && key.startsWith(TafelSheets.TERM_PREFIX) -> {
            val name = key.removePrefix(TafelSheets.TERM_PREFIX)
            val term = Glossary.all.firstOrNull { it.name == name } ?: return
            TermSheet(term, onDismiss, onGlossary)
        }
    }
}

/**
 * Blatt eines Begriffs (RN-37): Titel das kurze Wort, der ganze Name (wenn länger), die Erklärung, „Alle Begriffe ›“ (öffnet
 * die Begriffe mit diesem Begriff offen).
 */
@Composable
private fun TermSheet(term: GlossaryTerm, onDismiss: () -> Unit, onGlossary: (term: String?) -> Unit) {
    val short = shortTermName(term.name)
    AtemSheet(title = short.withoutMarks(), onDismiss = onDismiss) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap)) {
            if (short != term.name) Text(italicSanskrit(term.name), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            PlateText(term.definition, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
            AllTerms(sheet) { onGlossary(term.name) }
        }
    }
}

/** „Alle Begriffe ›“: schließt das Blatt, dann die Seite „Begriffe“ (RN-56). */
@Composable
private fun AllTerms(sheet: AtemSheetScope, onGlossary: () -> Unit) {
    TextLink(stringResource(R.string.tafel_terms_all), onClick = { sheet.closeThen(onGlossary) })
}
