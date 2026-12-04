package app.atemkraft.ui.wissen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import app.atemkraft.data.Atemlehre
import app.atemkraft.domain.breathRhythm
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.LEADING_MAX_FONT_SCALE
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SanskritDotText
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import kotlinx.coroutines.flow.first

/**
 * Eine Muster-Karte der Yoga-Lehre als Blatt (RN-38 Karte; 2026-12-04, Vorgabe nach Empfehlung): für den Muster-Editor
 * („*laṅghana* in der Yoga-Lehre ›“, RN-27). Der Editor ist ein Werkzeug mit Entwurf; früher legte sich die ganze Lehre über
 * ihn (eine dritte Seite), jetzt bleibt er das Ziel und Zurück schließt nur das Blatt.
 *
 * Kopf der Name des Musters, darunter Rhythmuskurve, Sanskrit und Takt, die Marke der Lehre und dieselbe Karte wie im Kapitel
 * „Die Muster“ ([PatternCard]). „Üben mit“ nennt nur Übungen: Eine schließt erst das Blatt ([onAway]: es bleibt offen
 * gemerkt, mit seiner Scrollstelle), dann öffnet die Schale ihre Kurz-Tafel über dem Editor ([onExercise]); nach ihr steht das
 * Blatt wieder da, an derselben Stelle ([initialScroll]) – wie das Zonen-Blatt des Körpers (Prüfung 2026-12-04). Das Muster des Tages fehlt hier – sein „Selbst anpassen“ öffnete einen zweiten
 * Editor über dem Entwurf. Unbekannte Kennung: Das Blatt schließt sich gleich (CODE-05).
 */
@Composable
fun LorePatternSheet(
    patternId: String,
    onDismiss: () -> Unit,
    onExercise: (id: String, name: String) -> Unit,
    onAway: (scrolled: Int) -> Unit,
    modifier: Modifier = Modifier,
    initialScroll: Int = 0,
) {
    val pattern = remember(patternId) { Atemlehre.pattern(patternId) }
    val dismiss by rememberUpdatedState(onDismiss)
    if (pattern == null) {
        LaunchedEffect(patternId) { dismiss() }
        return
    }
    val links = remember(patternId) { practiceLinks(pattern.exerciseIds).filterIsInstance<PracticeLink.Exercise>() }
    val rhythm = remember(patternId) { pattern.breathRhythm() }
    var toPeek by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    // Kommt das Blatt wieder, steht es an der Stelle von vorher – erst, wenn sein Inhalt so weit reicht (wie das Zonen-Blatt).
    LaunchedEffect(scroll, initialScroll) {
        if (initialScroll > 0) {
            snapshotFlow { scroll.maxValue }.first { it in initialScroll until Int.MAX_VALUE }
            scroll.scrollTo(initialScroll)
        }
    }
    AtemSheet(
        title = pattern.title,
        onDismiss = { if (toPeek) onAway(scroll.value) else onDismiss() },
        modifier = modifier,
        scrollState = scroll,
    ) {
        val sheet = this
        Column(verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap)) {
            Row(horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap), verticalAlignment = Alignment.CenterVertically) {
                if (LocalDensity.current.fontScale < LEADING_MAX_FONT_SCALE) RhythmLine(rhythm)
                SanskritDotText(patternMeta(pattern), MaterialTheme.typography.bodyMedium, AtemColors.Text2, Modifier.weight(1f))
            }
            LoreMark(heading = true)
            PatternCard(
                pattern,
                links,
                onLink = { link ->
                    if (link is PracticeLink.Exercise) {
                        toPeek = true
                        sheet.closeThen { onExercise(link.exercise.id, link.exercise.name) }
                    }
                },
                inSheet = true,
            )
        }
    }
}
