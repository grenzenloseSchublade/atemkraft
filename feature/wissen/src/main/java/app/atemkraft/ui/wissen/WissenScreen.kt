package app.atemkraft.ui.wissen

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.EvidenceLevelsSheet
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.evidenceWord
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Was Wissen auslöst; die Wege gehören der Schale. Wege hinein: [onBody] den Körper. Lehre: [onYoga] die Yoga-Lehre (ihr
 * Inhalt), [onLoreChapter] „Weiterlesen“ (das Kapitel über dem Inhalt), [onEnergetics] den Körper in der Energetik, [onTerms] die Begriffe. Studien: [onBreathingBody] den Körper bei Brust &
 * Zwerchfell mit offenem Zonen-Blatt („Der Körper beim Atmen“). Am Ende [onAll] „Alle Übungen ›“ (tritt an die Stelle von
 * Wissen, Ebene 1).
 */
@Immutable
class WissenActions(
    val onBack: () -> Unit,
    val onBody: () -> Unit,
    val onAll: () -> Unit,
    val onYoga: () -> Unit,
    val onLoreChapter: (chapter: String) -> Unit,
    val onEnergetics: () -> Unit,
    val onTerms: () -> Unit,
    val onBreathingBody: () -> Unit,
)

/**
 * Wissen (Seitentyp Lese-Kapitel als Übersicht, RN-7, Ebene 1 aus „Mehr“): Kopf mit Zurück ([back]: aus „Mehr“ zu offenem
 * Mehr, NF6), darunter „Wege hinein“ (Körper), „Was die Lehre sagt“ mit der Marke der Lehre (Yoga-Lehre, Energetik,
 * Begriffe) und „Was Studien zeigen“ mit den drei Stufen, „Wie sicher ist das Wissen?“ (Blatt Studienlage RN-48 ohne Übung)
 * und „Der Körper beim Atmen“; am Ende der Verweis „Alle Übungen ›“ (UX-Prüfung 2026-12-02: Atemform, Anlass und A–Z waren
 * nur verkleidete Sprünge in dieselbe Liste). Nur Text, keine Atemfigur (KOMP-04).
 * Vorlesen (N12) ist nicht gebaut: kein „anhören“, kein Satz dazu – es gäbe sonst einen toten Knopf.
 *
 * Eine Spalte, höchstens [AtemDimens.ContentMaxWidth], mittig (auch quer); unten die Mini-Leiste ([miniBar]). Abschnitte
 * sind Überschriften, der Kopf ist `paneTitle`. Das Blatt Studienlage ist Seitenzustand ([evidenceOpenInitially] für die
 * Szenen), es übersteht Drehen.
 */
@Composable
fun WissenScreen(
    actions: WissenActions,
    back: WissenBack,
    miniBar: @Composable () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    evidenceOpenInitially: Boolean = false,
    continueLore: String? = null,
) {
    var evidenceOpen by rememberSaveable { mutableStateOf(evidenceOpenInitially) }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = stringResource(R.string.wissen_title),
            onBack = actions.onBack,
            backDescription = backDescription(back),
        )
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()) {
                Ways(actions)
                LorePart(actions, continueLore)
                StudiesPart(actions, onEvidence = { evidenceOpen = true })
                // Querverweis, kein Register: führt aus Wissen hinaus in die Liste aller Übungen.
                TextLink(
                    stringResource(R.string.wissen_all),
                    onClick = actions.onAll,
                    modifier = Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row),
                )
            }
        }
        miniBar()
    }
    if (evidenceOpen) EvidenceLevelsSheet(level = null, sources = emptyList(), onDismiss = { evidenceOpen = false })
}

/** Wie Zurück heißt: die Seite darunter ([WissenBack]). */
@Composable
internal fun backDescription(back: WissenBack): String = stringResource(
    when (back) {
        WissenBack.MORE -> R.string.wissen_back_more
        WissenBack.ROOM -> R.string.wissen_back_room
        WissenBack.WISSEN -> R.string.wissen_back_wissen
        WissenBack.PLATE -> R.string.wissen_back_plate
        WissenBack.LIST -> R.string.wissen_back_list
        WissenBack.MINE -> R.string.wissen_back_mine
        WissenBack.LOG -> R.string.wissen_back_log
        WissenBack.EDITOR -> R.string.wissen_back_editor
        WissenBack.SETTINGS -> R.string.wissen_back_settings
        WissenBack.ABOUT -> R.string.wissen_back_about
        WissenBack.LORE -> R.string.wissen_back_lore
        WissenBack.BODY -> R.string.wissen_back_body
        WissenBack.TERMS -> R.string.wissen_back_terms
    },
)

/** „Wege hinein“ (RN-7 `.wis-wege`): der Körper als Zeile; der Kopf hält auch zum Seitenkopf den Abstand zwischen Gruppen. */
@Composable
private fun Ways(actions: WissenActions) {
    SectionHeader(stringResource(R.string.wissen_ways))
    ListRow(title = stringResource(R.string.wissen_body), meta = stringResource(R.string.wissen_body_meta), onClick = actions.onBody)
}

/**
 * „Was die Lehre sagt“ (RN-7 `.wis-lehre`): Kopf mit der Marke „Lehre · nicht untersucht“ (einmal für die Gruppe, nie
 * Studienfarbe), darunter Yoga-Lehre – mit [continueLore] (zuletzt gelesenes Kapitel, nur im laufenden Prozess) „Weiterlesen:
 * <Kapitel> ›“ darunter –, Energetik und Begriffe. Die Zeile der Begriffe nennt Sanskrit aus den Inhalten (F3), kursiv.
 */
@Composable
private fun LorePart(actions: WissenActions, continueLore: String?) {
    SectionHeader(stringResource(R.string.wissen_lore), mark = { LoreMark() })
    ListRow(title = stringResource(R.string.wissen_yoga), meta = stringResource(R.string.wissen_yoga_meta), onClick = actions.onYoga)
    continueLore?.let { chapter -> LehreContinueLink(chapter, onClick = { actions.onLoreChapter(chapter) }) }
    ListRow(
        title = stringResource(R.string.wissen_energetics),
        meta = stringResource(R.string.wissen_energetics_meta),
        onClick = actions.onEnergetics,
        divider = continueLore == null,
    )
    TermsRow(actions.onTerms)
}

/**
 * „Was Studien zeigen“ (RN-7 `.wis-studien`): die drei Stufen als leise Legende (Punkte in ihrer Farbe, das Wort in `Text2` –
 * leiser als die Wege darunter; die Zahl der vollen Punkte trägt die Stufe, Farbe nie allein), „Wie sicher ist das Wissen?“
 * öffnet das Blatt Studienlage ([onEvidence]), „Der Körper beim Atmen“ das Zonen-Blatt von Brust & Zwerchfell.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudiesPart(actions: WissenActions, onEvidence: () -> Unit) {
    SectionHeader(stringResource(R.string.wissen_studies))
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge).padding(bottom = AtemSpace.Inner),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        EvidenceLevel.entries.forEach { level ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                EvidenceMark(level)
                Text(evidenceWord(level), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
        }
    }
    ListRow(title = stringResource(R.string.wissen_evidence), meta = stringResource(R.string.wissen_evidence_meta), onClick = onEvidence)
    ListRow(
        title = stringResource(R.string.wissen_breathing_body),
        meta = stringResource(R.string.wissen_breathing_body_meta),
        onClick = actions.onBreathingBody,
        divider = true,
    )
}
