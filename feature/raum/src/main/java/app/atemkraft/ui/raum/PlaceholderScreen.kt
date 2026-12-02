package app.atemkraft.ui.raum

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.atemkraft.feature.raum.R
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Wohin Zurück aus einem Platzhalter führt – und wie der Knopf heißt: Raum, offenes „Mehr“ (NF6), „Alle Übungen“,
 * die Tafel (Editor aus ✎, RN-31), Meins oder das Logbuch („Als Datei sichern ›“, Editor aus Meins).
 */
enum class PlaceholderBack { ROOM, MORE, LIST, PLATE, MINE, LOG }

/**
 * Ehrlicher Platzhalter einer Seite, die erst in einer späteren Scheibe kommt (Wissen, Über, Editor, Sicherung als
 * Datei): Kopf mit Zurück und ein Satz, was hier kommt. [exerciseName] ist bei der Tafel
 * und beim Editor der Name der Übung bzw. des Musters. Zurück führt dorthin, woher man kam ([back]: aus „Mehr“ zu
 * offenem Mehr, NF6; aus „Alle Übungen“ dorthin), und der Knopf sagt es.
 */
@Composable
fun PlaceholderScreen(
    target: PlaceholderTarget,
    exerciseName: String?,
    back: PlaceholderBack,
    onBack: () -> Unit,
    miniBar: @Composable () -> Unit,
) {
    val title = when (target) {
        PlaceholderTarget.MINE -> stringResource(R.string.raum_more_mine)
        PlaceholderTarget.KNOWLEDGE -> stringResource(R.string.raum_more_knowledge)
        PlaceholderTarget.ALL_EXERCISES -> stringResource(R.string.raum_more_all)
        PlaceholderTarget.SETTINGS -> stringResource(R.string.raum_more_settings)
        PlaceholderTarget.ABOUT -> stringResource(R.string.raum_more_about)
        PlaceholderTarget.PLATE -> exerciseName ?: stringResource(R.string.raum_plate_title)
        PlaceholderTarget.EDITOR -> stringResource(R.string.raum_editor_title)
        PlaceholderTarget.BACKUP -> stringResource(R.string.raum_backup_title)
    }
    val text = when (target) {
        PlaceholderTarget.PLATE -> stringResource(R.string.raum_placeholder_plate, exerciseName ?: stringResource(R.string.raum_plate_title))
        PlaceholderTarget.EDITOR -> stringResource(R.string.raum_placeholder_editor, exerciseName ?: stringResource(R.string.raum_editor_pattern))
        PlaceholderTarget.BACKUP -> stringResource(R.string.raum_placeholder_backup)
        else -> stringResource(R.string.raum_placeholder_text)
    }
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(
            title = title,
            onBack = onBack,
            backDescription = stringResource(
                when (back) {
                    PlaceholderBack.ROOM -> R.string.raum_back_room
                    PlaceholderBack.MORE -> R.string.raum_back_more
                    PlaceholderBack.LIST -> R.string.raum_back_all
                    PlaceholderBack.PLATE -> R.string.raum_back_plate
                    PlaceholderBack.MINE -> R.string.raum_back_mine
                    PlaceholderBack.LOG -> R.string.raum_back_log
                },
            ),
        )
        Box(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(
                text,
                style = MaterialTheme.typography.bodyLarge,
                color = AtemColors.Text2,
                modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.SectionGap),
            )
        }
        miniBar()
    }
}
