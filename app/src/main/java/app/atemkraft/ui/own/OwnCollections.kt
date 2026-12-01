package app.atemkraft.ui.own

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import app.atemkraft.R
import app.atemkraft.data.SavedPattern
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.OwnCollection
import app.atemkraft.domain.defaultMinutes
import app.atemkraft.ui.components.AppIconButton
import app.atemkraft.ui.components.CardHeader
import app.atemkraft.ui.components.CardPager
import app.atemkraft.ui.components.CardSet
import app.atemkraft.ui.components.CautionChip
import app.atemkraft.ui.components.CharacterChip
import app.atemkraft.ui.components.ConfirmIconButton
import app.atemkraft.ui.components.ExerciseCurve
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.MeditationMark
import app.atemkraft.ui.components.PageTabs
import app.atemkraft.ui.components.PersonalMarkIndicator
import app.atemkraft.ui.components.SecondaryText
import app.atemkraft.ui.components.WholeWordText
import app.atemkraft.ui.components.accentBorder
import app.atemkraft.ui.components.color
import app.atemkraft.ui.components.rememberFirstLineHeight
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.SECONDARY
import app.atemkraft.ui.theme.Sizes

/**
 * Sammlungen im Tab „Meins“ (Nutzer 2026-10-31): oben Tabs in der Seite „Eigene Kreationen |
 * Tut mir gut“ ([PageTabs]: feste Tabs nach M3, der gewählte hell mit Strich, ohne Zahl; die Wahl
 * bleibt, [selected]), darunter für die gewählte Sammlung Karteikarten ([CardPager]): eine Karte je Eintrag,
 * seitlich wischen, jede rastet an der Textkante ein, die nächste ragt herein.
 *
 * Kreationen: ganz links die schmale Kachel „+ Neu“ ([NewPatternTile], Eigentümer 2026-10-31: nicht
 * als erste volle Karte), daneben vollständig die erste Kreation, je gespeichertem Muster eine Karte
 * mit Stift und Löschen ([CreationCard]); ohne Kreationen steht neben der Kachel eine ruhige Karte mit
 * dem Satz des Leerzustands (MUSTER-04). „Tut mir gut“: je markierter Übung und markiertem Muster
 * eine Karte mit ◉ ([FavoriteCard]), am Ende die Meditation, wenn sie markiert ist ([MeditationCard]),
 * gleich breit wie die Kreationen; ohne Markierung eine ruhige Karte mit dem Satz, wie man markiert.
 *
 * Unter jeder Reihe „Alle 4 ›“ und als letzte Karte „Alle ansehen ›“: beide öffnen die ganze
 * Sammlung als Liste auf einer eigenen Seite ([OwnCreationsScreen], [OwnFavoritesScreen]).
 *
 * Je Sammlung ein eigener [LazyListState] ([creationsRow], [favoritesRow]), vom Aufrufer gehalten:
 * Umschalten und Tab-Wechsel lassen die Lage stehen.
 */
@Composable
internal fun OwnCollections(
    selected: OwnCollection,
    onSelect: (OwnCollection) -> Unit,
    patterns: List<SavedPattern>,
    favorites: List<Exercise>,
    meditation: MeditationFavorite?,
    creationsRow: LazyListState,
    favoritesRow: LazyListState,
    actions: OwnActions,
) {
    // Beide Sammlungen leer: „Tut mir gut“ vorn mit dem Satz zu ◉ (Seitenkonzept 2026-11-26) – der
    // Weg in eine Sammlung führt über die Markierung. „+ Neu“ bleibt einen Tipp entfernt: Ein Tipp
    // auf „Eigene Kreationen“ gilt auch hier (SB-01, F-02; vorher blieb es bei „Tut mir gut“).
    val favoriteTotal = favorites.size + if (meditation != null) 1 else 0
    var emptyPick by rememberSaveable { mutableStateOf<OwnCollection?>(null) }
    val shown = if (patterns.isEmpty() && favoriteTotal == 0) emptyPick ?: OwnCollection.FAVORITES else selected
    // Tabs und Karten sind zwei Blöcke verschiedenen Typs: SectionGap (§4.1), nicht HeaderGap.
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.SectionGap)) {
        val creationsName = stringResource(R.string.own_creations)
        val favoritesName = stringResource(R.string.own_favorites)
        PageTabs(
            items = OwnCollection.entries,
            selected = shown,
            onSelect = { collection ->
                emptyPick = collection
                onSelect(collection)
            },
            label = { collection -> if (collection == OwnCollection.CREATIONS) creationsName else favoritesName },
        )
        // Beide Sammlungen stehen gleich hoch: Jede Reihe misst die Karten der anderen mit.
        val creationCards = CardSet(patterns.size) { index -> CreationCard(patterns[index], onClick = {}, onEdit = {}, onDelete = {}) }
        // Die Meditation steht als letzte Karte hinter den Übungen und Mustern.
        val favoriteCount = favoriteTotal
        val favoriteCard: @Composable (Int, () -> Unit) -> Unit = { index, onClick ->
            if (index < favorites.size) FavoriteCard(favorites[index], onClick = onClick) else meditation?.let { MeditationCard(it, onClick = onClick) }
        }
        val favoriteCards = CardSet(favoriteCount) { index -> favoriteCard(index) {} }
        when (shown) {
            OwnCollection.CREATIONS -> CardPager(
                pageCount = patterns.size.coerceAtLeast(1),
                state = creationsRow,
                key = { index -> if (patterns.isEmpty()) EMPTY_KEY else patterns[index].id },
                allLabel = stringResource(R.string.own_all_count, patterns.size),
                onAll = actions.onOpenAllCreations.takeIf { patterns.isNotEmpty() },
                sameHeightAs = favoriteCards,
                leading = { NewPatternTile(onClick = actions.onNewPattern) },
            ) { index ->
                if (patterns.isEmpty()) {
                    QuietCard(fill = true) { HintText(stringResource(R.string.own_empty)) }
                } else {
                    val pattern = patterns[index]
                    CreationCard(
                        pattern = pattern,
                        onClick = { actions.onSelect(pattern.exercise.id) },
                        onEdit = { actions.onEditPattern(pattern.id) },
                        onDelete = { actions.onDeletePattern(pattern.id) },
                    )
                }
            }

            OwnCollection.FAVORITES -> if (favoriteCount == 0) {
                QuietCard { HintText(stringResource(R.string.own_favorites_empty)) }
            } else {
                CardPager(
                    pageCount = favoriteCount,
                    state = favoritesRow,
                    key = { index -> if (index < favorites.size) favorites[index].id else ExerciseIds.MEDITATION },
                    allLabel = stringResource(R.string.own_all_count, favoriteCount),
                    onAll = actions.onOpenAllFavorites,
                    sameHeightAs = creationCards,
                ) { index ->
                    favoriteCard(index) {
                        if (index < favorites.size) actions.onSelect(favorites[index].id) else actions.onOpenMeditation()
                    }
                }
            }
        }
    }
}

/** Listen-Schlüssel der ruhigen Karte ohne Kreationen (die Muster tragen ihre Datenbank-Id). */
private const val EMPTY_KEY = "empty"

/**
 * Schmale Kachel „+ Neu“ links vor den Kreationen (Eigentümer 2026-10-31): „+“ und das Wort „Neu“
 * mittig auf ruhiger Fläche (`surfaceContainerLow`, ohne Rand – eine Einladung, kein Hauptknopf,
 * MUSTER-04), so hoch wie die Karten. TalkBack hört „Neues Muster“ (das kurze Wort ist dort stumm);
 * ein Tipp öffnet den Muster-Editor. Rand innen `GapSmall`, damit „Neu“ auch bei Schrift 2,0 in die
 * Kachel passt.
 */
@Composable
private fun NewPatternTile(onClick: () -> Unit) {
    val name = stringResource(R.string.own_new_pattern)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxSize().semantics { contentDescription = name },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(Dimens.GapSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = null, // dekorativ: Die Kachel heißt „Neues Muster“.
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(Sizes.IconDefault),
            )
            Spacer(Modifier.height(Dimens.GapSmall))
            WholeWordText(
                text = stringResource(R.string.own_new_short),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { hideFromAccessibility() },
            )
        }
    }
}

/**
 * Karte eines gespeicherten Musters: Titelzeile ([CardHeader]) mit Stift (Editor für dieses
 * Muster) und Löschen (zweistufig, MUSTER-05, außen); darunter die Form eines Atemzugs mit „ca. 5 min“
 * ([CardBody]) und der Charakter-Chip. Ein Tipp auf die Karte öffnet die Detailseite. Rand `secondary` wie das Muster des
 * Tages.
 */
@Composable
private fun CreationCard(pattern: SavedPattern, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val exercise = pattern.exercise
    val name = exercise.name
    Card(onClick = onClick, modifier = Modifier.fillMaxSize(), border = accentBorder(MaterialTheme.colorScheme.secondary)) {
        Column(modifier = Modifier.fillMaxSize().padding(Dimens.CardPadding)) {
            // Reserve als Hülle, nicht als Modifier des Kopfs: Eine Mindesthöhe im Kopf drückte die Chips zusammen.
            Box(Modifier.heightIn(min = titleReserve())) {
                CardHeader(
                    title = name,
                    actionCount = 2,
                ) {
                    Row {
                        AppIconButton(onClick = onEdit) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = stringResource(R.string.cd_pattern_edit_named, name),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = SECONDARY),
                            )
                        }
                        ConfirmIconButton(name = name, description = stringResource(R.string.cd_pattern_delete, name), onConfirm = onDelete)
                    }
                }
            }
            CardBody(exercise) { CharacterChip(intense = exercise.caution, activating = exercise.activating) }
        }
    }
}

/**
 * Karte einer Übung aus „Tut mir gut“: Titelzeile mit ◉ als Zeichen ([PersonalMarkIndicator]),
 * darunter Form, Dauer und bei Vorsicht der ⚠-Chip wie bei den Kreationen; Rand in der
 * Familienfarbe wie jede Übungskarte. Ein Tipp öffnet die Detailseite.
 */
@Composable
private fun FavoriteCard(exercise: Exercise, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxSize(), border = accentBorder(exercise.family.color())) {
        Column(modifier = Modifier.fillMaxSize().padding(Dimens.CardPadding)) {
            Box(Modifier.heightIn(min = titleReserve())) {
                CardHeader(
                    title = exercise.name,
                    indicator = { PersonalMarkIndicator() },
                )
            }
            CardBody(exercise, chips = if (exercise.caution) ({ CautionChip() }) else null)
        }
    }
}

/**
 * Karte der Meditation aus „Tut mir gut“: Titelzeile „Meditation“ mit ◉ wie [FavoriteCard], darunter
 * das Zeichen der Meditation ([MeditationMark]) und „Stille · 10 min“ (die zuletzt gewählte Dauer);
 * Rand `secondary` wie der Zeitring. Ein Tipp öffnet den Tab „Meditation“.
 */
@Composable
private fun MeditationCard(favorite: MeditationFavorite, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxSize(), border = accentBorder(MaterialTheme.colorScheme.secondary)) {
        Column(modifier = Modifier.fillMaxSize().padding(Dimens.CardPadding)) {
            Box(Modifier.heightIn(min = titleReserve())) {
                CardHeader(
                    title = stringResource(R.string.meditation_title),
                    indicator = { PersonalMarkIndicator() },
                )
            }
            Spacer(Modifier.height(Dimens.SectionGap))
            MeditationMark()
            Spacer(Modifier.height(Dimens.SectionGap))
            SecondaryText(meditationFavoriteHint(favorite))
        }
    }
}

/**
 * Inhalt unter der Titelzeile, wie auf der Übungskarte im Tab „Atmen“ ([app.atemkraft.ui.components.ExerciseCard]):
 * die Form eines Atemzugs ([ExerciseCurve]; ohne Takt der Familienpunkt), daneben „ca. 10 min“ und
 * die Chips. Keine Phasenzeile mit Sekunden (Seitenkonzept 2026-11-26, SEITE-04: keine
 * Sekunden auf der ersten Ebene einer Liste; die Sekunden stehen auf der Detailseite) – so steht die
 * erste Karte bei 360 × 640 ganz im Bild. Titelzeile und Form sind zwei Blöcke: `SectionGap` dazwischen.
 */
@Composable
private fun ColumnScope.CardBody(exercise: Exercise, chips: (@Composable () -> Unit)? = null) {
    Spacer(Modifier.height(Dimens.SectionGap))
    // Form, Dauer und Chips in einer fließenden Zeile, in voller Kartenbreite (nicht im Kopf: Neben
    // Stift und Löschen blieb bei großer Schrift zu wenig Platz, „sanft aktivierend“ brach um,
    // LAYOUT-03, 2026-10-31); passt ein Chip nicht mehr dahinter, rutscht er in die nächste Zeile.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.GapTiny),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        ExerciseCurve(exercise)
        SecondaryText(stringResource(R.string.duration_approx, exercise.defaultMinutes()))
        chips?.invoke()
    }
}

/**
 * Fester Platz der Titelzeile (Eigentümer 2026-10-31): Sie hält [RESERVED_LINES] Zeilen frei, so
 * steht die Form in jeder Karte an derselben Stelle, kurzer oder langer Name. Längeres wächst
 * trotzdem (kein Wort bricht, LAYOUT-03); die gleiche Kartenhöhe über beide Sammlungen setzt dann
 * der [CardPager].
 */
private const val RESERVED_LINES = 2

/** Höhe zweier Titelzeilen (`titleMedium` wie [CardTitle] im [CardHeader]), gemessen mit der aktuellen Schrift. */
@Composable
private fun titleReserve(): Dp = rememberFirstLineHeight(MaterialTheme.typography.titleMedium) * RESERVED_LINES

/** Ruhige Fläche ohne Aktion (Leerzustände; mit [fill] füllt sie ihre Karte in der Reihe), gebaut wie die Kachel „Neu“. */
@Composable
private fun QuietCard(fill: Boolean = false, content: @Composable () -> Unit) {
    Card(
        modifier = if (fill) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) { content() }
    }
}
