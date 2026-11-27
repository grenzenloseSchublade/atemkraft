package app.atemkraft.ui.own

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.atemkraft.R
import app.atemkraft.data.SavedPattern
import app.atemkraft.domain.Exercise
import app.atemkraft.ui.components.AppIconButton
import app.atemkraft.ui.components.AppTextButton
import app.atemkraft.ui.components.ConfirmIconButton
import app.atemkraft.ui.components.ExerciseRow
import app.atemkraft.ui.components.ExerciseRows
import app.atemkraft.ui.components.ForwardLinkText
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.MeditationMark
import app.atemkraft.ui.components.PersonalMarkIndicator
import app.atemkraft.ui.components.PracticeRow
import app.atemkraft.ui.components.PushScaffold
import app.atemkraft.ui.components.flushStart
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.SECONDARY

/**
 * Alle eigenen Kreationen als Liste (Nutzer 2026-10-31; aus dem Tab „Meins“ über „Alle 4 ›“ oder
 * die letzte Karteikarte): Push-Seite „Eigene Kreationen“, oben der Verweis „Muster gestalten ›“
 * (Neues Muster), darunter eine Karte mit je einer [ExerciseRow] pro Muster, neueste zuerst –
 * Mini-Kurve, Name, Dauer, am Ende Stift und Löschen (zweistufig, MUSTER-05). Ein Tipp auf die
 * Zeile öffnet die Detailseite. Der Verweis steht im Inhalt statt als „+“ im Kopf (Seitenkonzept
 * 2026-11-26): Neben dem „+“ blieb dem Titel bei Schrift 2,0 zu wenig Platz. Leer: der Satz und
 * genau dieser eine Weg weiter (SEITE-05).
 */
@Composable
fun OwnCreationsScreen(
    patterns: List<SavedPattern>,
    onBack: () -> Unit,
    onSelect: (String) -> Unit,
    onEdit: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onNewPattern: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PushScaffold(onBack = onBack, modifier = modifier, title = stringResource(R.string.own_creations)) {
        if (patterns.isEmpty()) HintText(stringResource(R.string.own_empty))
        AppTextButton(onClick = onNewPattern, modifier = Modifier.flushStart()) {
            ForwardLinkText(text = stringResource(R.string.own_design_pattern), color = MaterialTheme.colorScheme.secondary)
        }
        if (patterns.isEmpty()) return@PushScaffold
        Spacer(Modifier.height(Dimens.GapSmall))
        ExerciseRows(
            rows = patterns.map { pattern ->
                {
                    // Je Muster ein eigener Zustand des zweistufigen Löschens, auch wenn die Liste sich ändert.
                    key(pattern.id) {
                        val name = pattern.exercise.name
                        ExerciseRow(exercise = pattern.exercise, onClick = { onSelect(pattern.exercise.id) }) {
                            Row {
                                AppIconButton(onClick = { onEdit(pattern.id) }) {
                                    Icon(
                                        Icons.Filled.Edit,
                                        contentDescription = stringResource(R.string.cd_pattern_edit_named, name),
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = SECONDARY),
                                    )
                                }
                                ConfirmIconButton(name = name, description = stringResource(R.string.cd_pattern_delete, name), onConfirm = { onDelete(pattern.id) })
                            }
                        }
                    }
                }
            },
        )
    }
}

/**
 * Alle Übungen aus „Tut mir gut“ als Liste (Nutzer 2026-10-31): Push-Seite „Tut mir gut“, je
 * markierter Übung und markiertem Muster eine [ExerciseRow] mit ◉ am Ende, zuletzt die Meditation
 * ([meditation], ein Tipp öffnet ihren Tab über [onOpenMeditation]); ein Tipp öffnet die Detailseite
 * (dort hebt ◉ die Markierung auf). Leer: ein Satz, wie man markiert.
 */
@Composable
fun OwnFavoritesScreen(
    favorites: List<Exercise>,
    onBack: () -> Unit,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    meditation: MeditationFavorite? = null,
    onOpenMeditation: () -> Unit = {},
) {
    PushScaffold(onBack = onBack, modifier = modifier, title = stringResource(R.string.own_favorites)) {
        if (favorites.isEmpty() && meditation == null) {
            HintText(stringResource(R.string.own_favorites_empty))
            return@PushScaffold
        }
        val meditationRow: List<@Composable () -> Unit> = meditation?.let { favorite ->
            listOf<@Composable () -> Unit>(
                {
                    PracticeRow(
                        name = stringResource(R.string.meditation_title),
                        onClick = onOpenMeditation,
                        hint = meditationFavoriteHint(favorite),
                        leading = { MeditationMark() },
                    ) { PersonalMarkIndicator() }
                },
            )
        }.orEmpty()
        ExerciseRows(
            rows = favorites.map<Exercise, @Composable () -> Unit> { exercise ->
                { ExerciseRow(exercise = exercise, onClick = { onSelect(exercise.id) }) { PersonalMarkIndicator() } }
            } + meditationRow,
        )
    }
}
