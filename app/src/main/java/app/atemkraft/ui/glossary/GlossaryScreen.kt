package app.atemkraft.ui.glossary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import app.atemkraft.R
import app.atemkraft.data.Glossary
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.ui.components.BodyText
import app.atemkraft.ui.components.CollapsibleSection
import app.atemkraft.ui.components.ExpanderCard
import app.atemkraft.ui.components.PushScaffold
import app.atemkraft.ui.components.ScreenSubtitle
import app.atemkraft.ui.components.Sticky
import app.atemkraft.ui.theme.Dimens

/**
 * Seite „Begriffe“ (Seitentyp Lesen, Seitenkonzept 2026-11-26): ein Satz Einleitung, dann zwei
 * Gruppen („Körper & Studien“, „Aus der Yoga-Lehre“) mit klebendem Kopf. Jeder Begriff steht mit
 * seinem ersten Satz da ([ExpanderCard]: Name als Titel, erster Satz als Teaser); der Rest der
 * Erklärung klappt auf. So lässt sich die Liste überfliegen, auch bei großer Schrift. Kapitel im Tab
 * und Seite heißen gleich („Begriffe“). [expanded] öffnet alle Einträge (Screenshot-Test).
 */
@Composable
fun GlossaryScreen(onBack: () -> Unit, expanded: Boolean = false) {
    PushScaffold(onBack = onBack, title = stringResource(R.string.glossary_title)) {
        ScreenSubtitle(stringResource(R.string.glossary_intro))
        TermGroup(stringResource(R.string.glossary_group_body), Glossary.bodyTerms, expanded)
        TermGroup(stringResource(R.string.glossary_group_yoga), Glossary.yogaTerms, expanded)
    }
}

/** Eine Begriffsgruppe: klebender Abschnittskopf, darunter je Begriff eine aufklappbare Karte. */
@Composable
private fun TermGroup(title: String, terms: List<GlossaryTerm>, expanded: Boolean, top: Dp = Dimens.SectionHeaderTop) {
    CollapsibleSection(title = title, sticky = Sticky(title, level = 1), headerTop = top) {
        terms.forEach { term ->
            val (first, rest) = splitFirstSentence(term.definition)
            if (rest.isEmpty()) {
                ExpanderCard(title = term.name, appetizer = first)
            } else {
                ExpanderCard(title = term.name, appetizer = first, initiallyExpanded = expanded) { BodyText(rest) }
            }
        }
    }
}

/**
 * Teilt eine Erklärung nach dem ersten Satz. Ein Satzende ist „. “ vor einem Großbuchstaben oder
 * einem Anführungszeichen, wenn davor mindestens zwei Buchstaben stehen – so bleiben Abkürzungen
 * wie „z. B.“ im Satz.
 */
internal fun splitFirstSentence(text: String): Pair<String, String> {
    val end = SENTENCE_END.find(text) ?: return text to ""
    return text.substring(0, end.range.first + 1) to text.substring(end.range.last + 1)
}

private val SENTENCE_END = Regex("(?<=[\\p{L}\\p{N})\u201C\u201D]{2})\\. (?=[\\p{Lu}\u201E])")
