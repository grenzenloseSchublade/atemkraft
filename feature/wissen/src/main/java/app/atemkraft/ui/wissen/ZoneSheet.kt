package app.atemkraft.ui.wissen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import app.atemkraft.data.AtlasStudy
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.Reference
import app.atemkraft.domain.shortLabel
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.wissen.figure.DiaphragmPair
import app.atemkraft.ui.wissen.figure.diaphragmPairWidth
import kotlinx.coroutines.flow.first

/**
 * Zonen-Blatt „Was hier passiert“ (RN-9; navigation §2: ein Blatt, keine dritte Seite): Titel die Zone, bei Brust &
 * Zwerchfell das Paar ein/aus, dann Mechanik (was mechanisch passiert, ohne Wirkung), Studienlage je Satz mit Stufe und
 * Kurzquelle (Wirkung nur hier), in der Zone Bauch die Vorsicht, die Lehre der Zone mit Raute und Textstelle (nie
 * Studienfarbe) und „Setzt hier an“ – eine Übung schließt erst das Blatt ([onAway]: es bleibt offen gemerkt), dann öffnet die
 * Schale ihre Kurz-Tafel; nach ihr steht das Blatt wieder da (N2, Zurück bleibt an der Lesestelle), an derselben Stelle
 * ([onAway] meldet sie der Körper-Seite, [initialScroll] bringt sie zurück).
 */
@Composable
internal fun ZoneSheet(
    zone: KoerperZone,
    onDismiss: () -> Unit,
    onExercise: (String, String) -> Unit,
    onAway: (scrolled: Int) -> Unit,
    initialScroll: Int = 0,
) {
    val atlas = zone.zone
    var toPeek by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    // Kommt das Blatt wieder, steht es an der Stelle von vorher – erst, wenn sein Inhalt so weit reicht (das Hereingleiten misst neu).
    LaunchedEffect(scroll, initialScroll) {
        if (initialScroll > 0) {
            snapshotFlow { scroll.maxValue }.first { it in initialScroll until Int.MAX_VALUE }
            scroll.scrollTo(initialScroll)
        }
    }
    AtemSheet(title = atlas.title, onDismiss = { if (toPeek) onAway(scroll.value) else onDismiss() }, scrollState = scroll) {
        val sheet = this
        // Innerhalb einer Gruppe 8 dp, zwischen Gruppen der Abschnittskopf mit 32 dp darüber (Gate `GRUPPENABSTAND`).
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            if (atlas.region == BodyRegion.CHEST_DIAPHRAGM) DiaphragmStates()
            // Der eine Abschnittskopf (Entscheid des Eigentümers 2026-12-05) statt Versalien in 12 sp: Das Blatt trägt so vier
            // Größen (Titel 20, Kopf 16, Text 16, Meta 14) statt fünf (Gate `GROESSEN`).
            SectionHeader(stringResource(R.string.zone_mechanics))
            Text(atlas.mechanics, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, modifier = Modifier.fillMaxWidth())
            SectionHeader(stringResource(R.string.zone_studies))
            Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
                atlas.studies.forEach { StudyLine(it) }
                atlas.caution?.let { caution ->
                    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                        CautionLine(caution)
                        Sources(atlas.cautionRefs)
                    }
                }
            }
            LoreMark(Modifier.padding(top = AtemSpace.Group), heading = true)
            LoreSection {
                Text(italicSanskrit(atlas.lore), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
                Text(atlas.loreSource, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, modifier = Modifier.fillMaxWidth())
            }
            SectionHeader(stringResource(R.string.koerper_starts))
            ZoneExercises(
                zone.exercises,
                onExercise = { id, name ->
                    toPeek = true
                    sheet.closeThen { onExercise(id, name) }
                },
            )
        }
    }
}

/**
 * Das Zwerchfell ausgeatmet und eingeatmet (RN-9 `.ana-paar`): zwei Zeichnungen (ein Knoten mit Textalternative), darunter
 * je „aus“ und „Kuppel hoch“ bzw. „ein“ und „flacher, tiefer“. Passen beide nicht in die Breite, werden sie kleiner (nie
 * verzerrt); passt ein Wort nicht in eine Zeile unter seiner Zeichnung (große Schrift), stehen beide Zustände als ganze
 * Zeilen darunter („aus: Kuppel hoch“), statt in der schmalen Spalte umzubrechen.
 */
@Composable
private fun DiaphragmStates() {
    val out = stringResource(R.string.zone_out) to stringResource(R.string.zone_out_meta)
    val into = stringResource(R.string.zone_in) to stringResource(R.string.zone_in_meta)
    val measurer = rememberTextMeasurer()
    val word = MaterialTheme.typography.titleSmall
    val meta = MaterialTheme.typography.bodyMedium
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val width = if (maxWidth >= diaphragmPairWidth()) AtemDimens.DiaphragmFigureWidth else (maxWidth - AtemSpace.Inner) / 2
        val limit = with(density) { width.roundToPx() }
        val fits = listOf(out, into).all { (w, m) ->
            measurer.measure(w, word).size.width <= limit && measurer.measure(m, meta, softWrap = false, maxLines = 1).size.width <= limit
        }
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        ) {
            DiaphragmPair(stringResource(R.string.zone_pair), width = width)
            if (fits) {
                Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    StateWord(out.first, out.second, width)
                    StateWord(into.first, into.second, width)
                }
            } else {
                listOf(out, into).forEach { (w, m) ->
                    Text(stringResource(R.string.zone_state_line, w, m), style = meta, color = AtemColors.Text2, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** „aus“ fett (`titleSmall`, wie ein Zeilentitel) und „Kuppel hoch“ leise unter einer Zeichnung; ein Stopp für TalkBack. */
@Composable
private fun StateWord(word: String, meta: String, width: Dp) {
    Column(
        Modifier.width(width).semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(word, style = MaterialTheme.typography.titleSmall, color = AtemColors.Text, textAlign = TextAlign.Center)
        Text(meta, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center)
    }
}

/** Ein Satz der Studienlage: Stufe als Marke (Wort und Punkte), der Satz, darunter die Kurzquellen. */
@Composable
private fun StudyLine(study: AtlasStudy) {
    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        EvidenceMark(study.level, withWord = true)
        Text(study.text, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, modifier = Modifier.fillMaxWidth())
        Sources(study.refs)
    }
}

/**
 * Kurzquellen („Laborde u. a. 2022“), je eine Zeile über die ganze Breite – in einer Reihe mit „·“ bräche sie bei großer
 * Schrift mitten in „u. a.“ (wie das Blatt Studienlage).
 */
@Composable
private fun Sources(refs: List<Reference>) {
    Column(Modifier.fillMaxWidth()) {
        refs.map { it.shortLabel() }.distinct().forEach {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Modifier.fillMaxWidth())
        }
    }
}
