package app.atemkraft.ui.learn

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import app.atemkraft.R
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.HistoryPoint
import app.atemkraft.data.LearnContent
import app.atemkraft.domain.PhaseType
import app.atemkraft.ui.components.AppTextButton
import app.atemkraft.ui.components.BodyPoint
import app.atemkraft.ui.components.BodyText
import app.atemkraft.ui.components.BreathFigure
import app.atemkraft.ui.components.BreathFigureView
import app.atemkraft.ui.components.CardTitle
import app.atemkraft.ui.components.ForwardChevron
import app.atemkraft.ui.components.ForwardLinkText
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.NavCard
import app.atemkraft.ui.components.ScreenHeader
import app.atemkraft.ui.components.SegmentedChoiceRow
import app.atemkraft.ui.components.SettingsAction
import app.atemkraft.ui.components.TabListScaffold
import app.atemkraft.ui.theme.AtemkraftTheme
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.Motion
import app.atemkraft.ui.theme.Sizes

/** Wege aus dem Tab „Lernen“; ein Bündel, damit die Seite schlank bleibt (CODE-02). */
data class LearnActions(
    val onOpenSettings: () -> Unit,
    val onOpenYogaLehre: () -> Unit,
    val onOpenGlossary: () -> Unit,
    val onOpenAbout: () -> Unit,
    val onOpenExercise: (String) -> Unit,
)

/**
 * Tab „Lernen“ (Seitenkonzept 2026-11-26, Paket 3.0-B): verstehen, und von dort ins Üben finden.
 * Oben die Figur „Ein Atemzug“ ([BreathFigure]) als Einstieg in Bildern: Sicht Körper oder Lehre,
 * nie übereinander; in der Körper-Sicht sind Nase, Lunge, Zwerchfell und Herz antippbar, darunter
 * zwei Sätze zur gewählten Stelle und „Spüren mit: <Übung> ›“. Die Figur atmet ruhig im Takt der
 * Resonanz-Atmung ([Motion.LearnBreath]); bei abgeschalteten Animationen steht sie still.
 * Darunter die Kapitel: „Yoga-Lehre“ (die frühere Atemlehre und Pranayama, Entscheidung S8), der
 * Zeitstrahl „Woher das Atmen kommt“ (jeder Punkt führt zu einer Übung oder in die Yoga-Lehre),
 * „Begriffe“ und am Ende „Über Atemkraft“ (Gesundheitshinweis, W8). Die Programme stehen nicht mehr
 * hier, sondern als „Gewohnheiten“ im Tab Atmen.
 *
 * Köpfe und Kapiteltitel weiß: Farbe nur mit Bedeutung (Farbkonzept C); die Lehre-Sicht trägt keine
 * Phasenfarbe. Rechts im Kopf das Zahnrad wie in den anderen Tabs.
 */
@Composable
fun LearnScreen(actions: LearnActions) {
    TabListScaffold(
        header = {
            ScreenHeader(
                title = stringResource(R.string.tab_learn),
                action = { SettingsAction(onClick = actions.onOpenSettings) },
            )
        },
    ) {
        item(key = "figure") { BreathFigureCard(actions) }
        item(key = "yoga") {
            NavCard(
                title = stringResource(R.string.yoga_lehre_title),
                hint = stringResource(R.string.learn_yoga_hint),
                onClick = actions.onOpenYogaLehre,
            )
        }
        item(key = "history") { HistoryCard(onOpenExercise = actions.onOpenExercise, onOpenYogaLehre = actions.onOpenYogaLehre) }
        item(key = "glossary") {
            NavCard(
                title = stringResource(R.string.glossary_title),
                hint = stringResource(R.string.learn_glossary_hint),
                onClick = actions.onOpenGlossary,
            )
        }
        item(key = "about") {
            NavCard(
                title = stringResource(R.string.settings_about_entry),
                hint = stringResource(R.string.learn_about_hint),
                onClick = actions.onOpenAbout,
            )
        }
    }
}

/**
 * „Ein Atemzug“: Umschalter Körper | Lehre, die Figur in fester Breite ([Sizes.LearnFigureWidth],
 * die Körperpunkte brauchen ihre 48-dp-Tippflächen ohne Überlappung), darunter der Text der gewählten
 * Stelle bzw. der Lehre und der Weg weiter.
 */
@Composable
private fun BreathFigureCard(actions: LearnActions) {
    var view by rememberSaveable { mutableStateOf(BreathFigureView.BODY) }
    var pointId by rememberSaveable { mutableStateOf(LearnContent.DEFAULT_TOPIC) }
    val topic = LearnContent.bodyTopic(pointId)
    val transition = rememberInfiniteTransition(label = "learnBreath")
    // 0…1 Einatmen, 1…2 Ausatmen: ein Atemzug der Resonanz-Atmung.
    val cycle by transition.animateFloat(0f, 2f, infiniteRepeatable(tween(Motion.LearnBreath, easing = LinearEasing)), label = "cycle")
    val inhaling = cycle < 1f
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
        ) {
            CardTitle(stringResource(R.string.learn_breath_title))
            SegmentedChoiceRow(
                items = BreathFigureView.entries.toList(),
                selected = view,
                onSelect = { view = it },
                groupLabel = stringResource(R.string.learn_breath_view),
            ) { stringResource(if (it == BreathFigureView.BODY) R.string.learn_view_body else R.string.learn_view_lore) }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                BreathFigure(
                    fraction = if (inhaling) cycle else 2f - cycle,
                    phase = if (inhaling) PhaseType.INHALE else PhaseType.EXHALE,
                    view = view,
                    highlight = if (view == BreathFigureView.BODY) topic.point() else null,
                    onPointTap = if (view == BreathFigureView.BODY) { point -> pointId = point.topicId() } else null,
                    modifier = Modifier.width(Sizes.LearnFigureWidth),
                )
            }
            if (view == BreathFigureView.BODY) {
                HintText(stringResource(R.string.learn_breath_hint))
                CardTitle(topic.title)
                BodyText(topic.text)
                FeelWith(topic.exerciseId, actions.onOpenExercise)
            } else {
                BodyText(LearnContent.loreText)
                AppTextButton(onClick = actions.onOpenYogaLehre) {
                    ForwardLinkText(stringResource(R.string.learn_more_lore), MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

/** „Spüren mit: <Übung> ›“ – der Weg von der Stelle im Körper zur Übung. */
@Composable
private fun FeelWith(exerciseId: String, onOpenExercise: (String) -> Unit) {
    val name = BuiltInExercises.all.firstOrNull { it.id == exerciseId }?.name ?: return
    AppTextButton(onClick = { onOpenExercise(exerciseId) }) {
        ForwardLinkText(stringResource(R.string.learn_feel_with, name), MaterialTheme.colorScheme.secondary)
    }
}

/**
 * Zeitstrahl „Woher das Atmen kommt“: je Punkt Zeit, ein Satzteil und die Quelle; die ganze Zeile
 * führt weiter – zur Übung oder, wo es keine gibt, in die Yoga-Lehre. Neutrale Punkte, keine
 * Phasenfarbe (Farbkonzept C).
 */
@Composable
private fun HistoryCard(onOpenExercise: (String) -> Unit, onOpenYogaLehre: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) {
            CardTitle(stringResource(R.string.learn_history_title))
            HintText(LearnContent.historyTeaser)
            LearnContent.history.forEach { point ->
                HistoryRow(point, onClick = { point.exerciseId?.let(onOpenExercise) ?: onOpenYogaLehre() })
            }
        }
    }
}

@Composable
private fun HistoryRow(point: HistoryPoint, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.MinTouchTarget)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = Dimens.GapSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
    ) {
        Box(Modifier.size(Dimens.GapSmall).background(MaterialTheme.colorScheme.outline, CircleShape))
        Column(Modifier.weight(1f)) {
            HintText(point.era)
            BodyText(point.title)
            HintText(point.source)
        }
        ForwardChevron(tint = MaterialTheme.colorScheme.secondary)
    }
}

private fun app.atemkraft.data.BodyTopic.point(): BodyPoint = when (id) {
    "nose" -> BodyPoint.NOSE
    "lung" -> BodyPoint.LUNG
    "heart" -> BodyPoint.HEART
    else -> BodyPoint.DIAPHRAGM
}

private fun BodyPoint.topicId(): String = when (this) {
    BodyPoint.NOSE -> "nose"
    BodyPoint.LUNG -> "lung"
    BodyPoint.DIAPHRAGM -> "diaphragm"
    BodyPoint.HEART -> "heart"
}

@Preview
@Composable
private fun LearnScreenPreview() {
    AtemkraftTheme { LearnScreen(LearnActions({}, {}, {}, {}, {})) }
}
