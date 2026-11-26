package app.atemkraft.ui.atemlehre

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import app.atemkraft.R
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.Pranayama
import app.atemkraft.data.YogaLehre
import app.atemkraft.ui.components.CollapsibleSection
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.Labeled
import app.atemkraft.ui.components.PushScaffold
import app.atemkraft.ui.components.ReferenceItem
import app.atemkraft.ui.components.ScreenSubtitle
import app.atemkraft.ui.components.Sticky
import app.atemkraft.ui.components.rememberStickyCover
import app.atemkraft.ui.theme.Dimens
import kotlinx.coroutines.flow.first

/**
 * Seite „Yoga-Lehre“ (Seitentyp Lesen, Entscheidung S8 vom 2026-11-26): die frühere Atemlehre und
 * die frühere Seite Pranayama als eine Seite. Oben eine Einleitung in einer Zeile und einmal das
 * Kennzeichen „Lehre, keine Studienlage“; darunter die Abschnitte mit klebenden Köpfen, außer den
 * vier Phasen zugeklappt: Die vier Phasen · die fünf *vāyus* (Bild und Liste) · Grundregeln ·
 * Grundlagen des Übens · Techniken (mit „Üben ›“) · Muster (Rhythmusbild) · weitere Einflüsse ·
 * Quellen (beider Seiten, ohne Doppelte). Jeder Text steht einmal: Lehre, Studien und Sicherheit
 * der Techniken kommen aus [Pranayama]/[app.atemkraft.data.TechniqueContent], die Muster aus
 * [Atemlehre] (TEXT-13).
 *
 * [focus]: Kennung einer Muster-Karte (Sprung aus Detailseite oder Editor, „… in der Yoga-Lehre ›“) –
 * „Die Muster“ stehen dann offen, die Karte aufgeklappt oben im Bild. [expanded] öffnet alle
 * Abschnitte und Karten (Screenshot-Test). Die alten Einzelseiten bleiben im Debug-Build über die
 * Einstellungen erreichbar.
 */
@Composable
fun YogaLehreScreen(
    onBack: () -> Unit,
    onOpenExercise: (String) -> Unit,
    focus: String? = null,
    expanded: Boolean = false,
) {
    val scrollState = rememberScrollState()
    val focusId = focus?.takeIf { Atemlehre.pattern(it) != null }
    var focusY by remember { mutableIntStateOf(-1) }
    var content by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var focusDone by rememberSaveable { mutableStateOf(focusId == null) }
    val topMarginPx = with(LocalDensity.current) { Dimens.CardPadding.roundToPx() }

    PushScaffold(
        onBack = onBack,
        title = stringResource(R.string.yoga_lehre_title),
        scrollState = scrollState,
        contentModifier = Modifier.onPlaced { content = it },
    ) {
        // Der Sprung zieht ab, was oben klebt („Die Muster“).
        val cover = rememberStickyCover()
        LaunchedEffect(focusDone) {
            if (focusDone) return@LaunchedEffect
            val y = snapshotFlow { focusY }.first { it >= 0 }
            val top = y - topMarginPx
            scrollState.animateScrollTo((top - cover(top)).coerceAtLeast(0))
            focusDone = true
        }
        ScreenSubtitle(YogaLehre.intro)
        HintText(YogaLehre.loreMark)

        CollapsibleSection(title = stringResource(R.string.atemlehre_phases), sticky = Sticky("phases", level = 1)) {
            PhasesCard(Atemlehre.phases)
        }
        ExpandableSection(stringResource(R.string.atemlehre_vayus), Atemlehre.vayusTeaser, initiallyExpanded = expanded) {
            VayusContent()
        }
        ExpandableSection(stringResource(R.string.atemlehre_rules), Atemlehre.rulesTeaser, initiallyExpanded = expanded) {
            RulesContent()
        }
        ExpandableSection(stringResource(R.string.pranayama_basics), Pranayama.topicsTeaser, initiallyExpanded = expanded) {
            Pranayama.topics.forEach { TopicCard(it, expanded) }
        }
        ExpandableSection(stringResource(R.string.pranayama_techniques), Pranayama.techniquesTeaser, initiallyExpanded = expanded) {
            Pranayama.techniques.forEach { TechniqueCard(it, onOpenExercise, expanded) }
        }
        ExpandableSection(
            stringResource(R.string.atemlehre_patterns),
            YogaLehre.patternsTeaser,
            initiallyExpanded = expanded || focusId != null,
        ) {
            Atemlehre.patterns.forEach { pattern ->
                LorePatternCard(
                    pattern = pattern,
                    focused = pattern.id == focusId,
                    onOpenExercise = onOpenExercise,
                    modifier = if (pattern.id == focusId) {
                        Modifier.onPlaced { card ->
                            content?.let { focusY = it.localPositionOf(card, Offset.Zero).y.toInt() }
                        }
                    } else {
                        Modifier
                    },
                )
            }
        }
        ExpandableSection(stringResource(R.string.atemlehre_influences), Atemlehre.influencesTeaser, initiallyExpanded = expanded) {
            InfluencesContent(onOpenExercise)
        }
        ExpandableSection(stringResource(R.string.atemlehre_sources), YogaLehre.sourcesTeaser, initiallyExpanded = expanded) {
            YogaSources()
        }
    }
}

/** Klassische Texte (Lehre) und Studien (Einordnung) beider früheren Seiten, getrennt beschriftet. */
@Composable
private fun YogaSources() {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
        Labeled(stringResource(R.string.atemlehre_sources_texts)) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapTiny)) {
                YogaLehre.textSources.forEach { HintText(it) }
            }
        }
        Labeled(stringResource(R.string.atemlehre_sources_studies)) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
                YogaLehre.studyRefs.forEach { ReferenceItem(it) }
            }
        }
    }
}
