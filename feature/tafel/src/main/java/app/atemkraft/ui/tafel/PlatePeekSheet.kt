package app.atemkraft.ui.tafel

import android.os.Bundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.feature.tafel.R
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.MechanicsCurve
import app.atemkraft.ui.components.v3.PlateStartButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Kurz-Tafel als Blatt (navigation N2, NF1; Entscheidung 2026-12-02): Ein Querverweis auf eine Übung aus einer Lese-Seite
 * (Yoga-Lehre, Körper, Begriffe) oder aus „Siehe auch“ der Tafel öffnet kein neues Ziel, sondern dieses Blatt über der Seite –
 * Zurück schließt es, und die Seite steht an derselben Stelle (Lesestelle bleibt, Hierarchie ≤ 2).
 *
 * Inhalt nur aus der Tafel ([TafelUiState.Ready], dasselbe ViewModel, dieselben Bausteine – keine zweite Darstellung mit
 * eigenen Texten): Titel der Name, darunter Meta mit „intensiv“, die Kurzbeschreibung, die Mechanik im Takt, die Studienlage
 * (Punkte und Wort), „Beginnen · …“ als einzige Glut-Fläche ([onStart], mit der gespeicherten Anpassung, intensiv über die
 * Sicherheitsfrage der Schale) und „Ganze Tafel ›“ als leiser Verweis ([onFullPlate]). Beides schließt erst das Blatt
 * (`closeThen`). Gewohnheiten haben kein „Beginnen“ (RN-47). Solange die Übung lädt, steht kein Blatt; fehlt sie (gelöschtes
 * Muster), schließt es sich ([onDismiss]).
 */
@Composable
fun PlatePeekSheet(
    state: TafelUiState,
    onDismiss: () -> Unit,
    onStart: () -> Unit,
    onFullPlate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismiss by rememberUpdatedState(onDismiss)
    if (state is TafelUiState.Missing) {
        LaunchedEffect(Unit) { dismiss() }
        return
    }
    val ready = state as? TafelUiState.Ready ?: return
    val view = ready.view
    val head = view.head
    AtemSheet(title = head.name, onDismiss = onDismiss, modifier = modifier) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            head.meta?.let { MetaLine(it, head.adjusted, Modifier.fillMaxWidth(), fill = true) }
            if (head.intense) CautionMark(stringResource(R.string.tafel_intense))
            head.description?.let { PlateText(it, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text) }
            view.sections.filterIsInstance<TafelSection.Mechanic>().firstOrNull()?.let { MechanicsCurve(it.mechanics) }
            view.sections.filterIsInstance<TafelSection.Studies>().firstOrNull()?.let { PeekStudies(it) }
            view.start?.let { start ->
                val (shown, spoken) = startTexts(start, head.name)
                PlateStartButton(
                    text = shown,
                    spoken = spoken,
                    onClick = { sheet.closeThen(onStart) },
                    modifier = Modifier.padding(top = AtemSpace.Inner),
                )
            }
            val fullSpoken = stringResource(R.string.tafel_peek_full_spoken, head.name)
            TextLink(
                stringResource(R.string.tafel_peek_full),
                onClick = { sheet.closeThen(onFullPlate) },
                modifier = Modifier.semantics { contentDescription = fullSpoken },
            )
        }
    }
}

/** Studienlage in einer Zeile: das Wort „Studienlage“ und die Marke (Punkte und Wort); bei Mustern der Satz, dass es keine gibt. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PeekStudies(studies: TafelSection.Studies) {
    val level = studies.level
    if (level == null) {
        if (studies.noStudies) Text(stringResource(R.string.tafel_studies_pattern), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        return
    }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.tafel_studies), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        EvidenceMark(level, withWord = true)
    }
}

/**
 * Argumente des ViewModels der Kurz-Tafel ([TafelViewModel] mit eigenem Schlüssel je Übung): dieselben wie die der Route
 * `TafelRoute(exerciseId, …, title)`, damit Blatt und Tafel aus denselben Quellen lesen.
 */
fun platePeekArgs(exerciseId: String, title: String?): Bundle = Bundle().apply {
    putString(TafelViewModel.EXERCISE_KEY, exerciseId)
    putString(TafelViewModel.TITLE_KEY, title)
}
