package app.atemkraft.ui.wissen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import app.atemkraft.domain.splitAtDots
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

// Bausteine der Yoga-Lehre, die nur hier gebraucht werden; die Zeilen und Knöpfe (`ExpandRow`, `GoButton`,
// `SanskritDotText`, `LoreChoice`) stehen seit A-24 im Katalog v3 (`LoreRows.kt`).

/**
 * Kasten „Studien“ (RN-38 `.yl-stud`): Fläche `Surface1`, Label und Satz – was Studien sagen, getrennt von der Lehre. Mit
 * [boxed] false (in einem Blatt, dessen Grund schon `Surface1` ist) ohne eigene Fläche und Innenrand: Der Kasten verschwände
 * dort ohnehin, und der Satz läuft bis zur Kante wie jeder Text im Blatt (ANATOMIE).
 */
@Composable
internal fun StudiesBox(text: String, modifier: Modifier = Modifier, boxed: Boolean = true) {
    Column(
        modifier
            .fillMaxWidth()
            .then(
                if (boxed) {
                    Modifier
                        .background(AtemColors.Surface1, MaterialTheme.shapes.medium)
                        .padding(horizontal = AtemDimens.ListGap, vertical = AtemDimens.GapSmall)
                } else {
                    Modifier
                },
            ),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
    ) {
        SectionLabel(stringResource(R.string.lehre_studies))
        Text(italicSanskrit(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
    }
}

/** Was eine Zeile vorliest: die sichtbaren Teile ohne Sternchen und ohne „·“, mit Komma getrennt. */
internal fun spokenOf(vararg parts: String?): String = parts.filterNotNull()
    .flatMap { it.withoutMarks().splitAtDots() }
    .joinToString(", ")

/** Zeilenhöhe von [style] in dp (für Zeichen mittig auf der ersten Zeile). */
@Composable
internal fun lineHeightOf(style: TextStyle): Dp = with(LocalDensity.current) { style.lineHeight.toDp() }
