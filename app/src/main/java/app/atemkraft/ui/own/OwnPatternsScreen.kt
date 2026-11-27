package app.atemkraft.ui.own

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.atemkraft.R
import app.atemkraft.data.SavedPattern
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.OwnCollection
import app.atemkraft.domain.RandomPatternGenerator
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.ui.components.AreaDivider
import app.atemkraft.ui.components.ScreenHeader
import app.atemkraft.ui.components.SettingsAction
import app.atemkraft.ui.components.TabListScaffold
import app.atemkraft.ui.components.pageTabsTopSlack
import app.atemkraft.ui.log.LogHistory
import app.atemkraft.ui.theme.AtemkraftTheme
import app.atemkraft.ui.theme.Dimens
import java.time.LocalDate

/**
 * Was der Tab „Eigene“ auslöst (CODE-02): neues Muster, Übung öffnen, Muster löschen, Einstellungen,
 * Logbuch; [onEditPattern] öffnet den Muster-Editor für ein gespeichertes Muster (DB-Id, Stift auf
 * seiner Karte); [onWeeksOpenChange] merkt, ob der Verlauf vier Wochen zeigt,
 * [onCollectionChange] die gewählte Sammlung; [onOpenAllCreations]/[onOpenAllFavorites] öffnen die
 * ganze Sammlung als Liste; [onOpenMeditation] den Tab „Meditation“ (Karte der Meditation in „Tut mir gut“);
 * [onOpenFirst] die erste Übung im Leerzustand des Verlaufs (wie die Willkommenskarte, 3 min).
 */
@Immutable
data class OwnActions(
    val onNewPattern: () -> Unit,
    val onSelect: (String) -> Unit,
    val onDeletePattern: (Long) -> Unit,
    val onOpenSettings: () -> Unit,
    val onOpenLogbook: () -> Unit = {},
    val onEditPattern: (Long) -> Unit = {},
    val onWeeksOpenChange: (Boolean) -> Unit = {},
    val onCollectionChange: (OwnCollection) -> Unit = {},
    val onOpenAllCreations: () -> Unit = {},
    val onOpenAllFavorites: () -> Unit = {},
    val onOpenMeditation: () -> Unit = {},
    val onOpenFirst: (exerciseId: String) -> Unit = {},
)

/**
 * Die Meditation in „Tut mir gut“ (mit ◉ markiert im Tab „Meditation“): [minutes] ist die dort
 * zuletzt gewählte Dauer, null = offene Sitzung. Ein Tipp öffnet den Tab ([OwnActions.onOpenMeditation]).
 */
@Immutable
data class MeditationFavorite(val minutes: Int?)

/** Hinweis der Meditation in „Tut mir gut“: „Stille · 10 min“ bzw. „Stille · offen“. */
@Composable
internal fun meditationFavoriteHint(favorite: MeditationFavorite): String = favorite.minutes?.let { stringResource(R.string.own_meditation_hint, it) } ?: stringResource(R.string.own_meditation_hint_free)

/**
 * Verlauf des Tabs „Meins“ (CODE-02: gebündelt): die Sitzungen [entries] (neueste zuerst), die
 * zuletzt geübten Übungen [recent] und die Übung für den leeren Verlauf [first] („Erste Übung:
 * Resonanz-Atmung ›“, null = kein Verweis).
 */
@Immutable
data class OwnHistory(
    val entries: List<SessionLogEntry> = emptyList(),
    val recent: List<Exercise> = emptyList(),
    val first: Exercise? = null,
)

/**
 * Ansichtswahl des Tabs „Meins“: [weeksOpen] (Verlauf mit vier Wochen) und die gewählte Sammlung
 * [collection], beide dauerhaft gemerkt (DataStore, Nutzer 2026-10-31). Die Serie steht nur im
 * Logbuch (Eigentümer 2026-10-31).
 */
@Immutable
data class OwnView(
    val weeksOpen: Boolean = false,
    val collection: OwnCollection = OwnCollection.CREATIONS,
)

/**
 * Tab „Eigene“, der persönliche Bereich (Nutzer 2026-10-23; neu geordnet 2026-10-31, weil die
 * gestapelten Abschnitte fad wirkten und ihr Klappzustand nicht blieb).
 *
 * Oben ohne eigenen Kopf (STYLEGUIDE §4.3, Tab: der erste Eintrag ist Inhalt; Eigentümer
 * 2026-10-31) der Verlauf ([LogHistory]): die Kalenderwoche mit den Minuten des Zeitraums in der
 * Kopfzeile, darunter die zuletzt geübte Übung und immer „Logbuch ›“ ([OwnActions.onOpenLogbook]);
 * aufgeklappt ([OwnView.weeksOpen], dauerhaft gemerkt) vier Wochen und bis zu drei zuletzt geübte
 * Übungen ([OwnHistory.recent]). Ohne Sitzungen der Satz und „Erste Übung: … ›“ ([OwnHistory.first]). Darunter die Sammlungen ([OwnCollections]): Tabs in der Seite
 * „Eigene Kreationen | Tut mir gut“ ohne Zahl ([OwnView.collection], dauerhaft gemerkt) und für die
 * gewählte Sammlung Karteikarten zum Wischen – Kreationen mit der Kachel „+ Neu“ links und Stift
 * und Löschen je Muster, „Tut mir gut“ mit ◉ (markierte Übungen und Muster, am Ende die Meditation,
 * wenn sie markiert ist: [meditationFavorite]); sind beide leer, steht „Tut mir gut“ vorn. Verlauf
 * bleibt zuerst (Nutzer 2026-10-30).
 *
 * [today] nur für reproduzierbare Screenshots.
 */
@Composable
fun OwnPatternsScreen(
    savedPatterns: List<SavedPattern>,
    actions: OwnActions,
    favorites: List<Exercise> = emptyList(),
    meditationFavorite: MeditationFavorite? = null,
    history: OwnHistory = OwnHistory(),
    view: OwnView = OwnView(),
    today: LocalDate = LocalDate.now(),
) {
    // Die Lage jeder Sammlung überlebt Umschalten und Tab-Wechsel (gespeicherter Zustand des Tabs).
    val creationsRow = rememberLazyListState()
    val favoritesRow = rememberLazyListState()
    // Der Kopf steht fest über der Liste; liegt Inhalt darunter, zeigt er eine Haarlinie.
    TabListScaffold(
        header = {
            ScreenHeader(
                title = stringResource(R.string.own_title),
                action = { SettingsAction(onClick = actions.onOpenSettings) },
            )
        },
    ) {
        item(key = "history") {
            // Erster Eintrag ohne Kopf: Er bringt seinen Abstand zum Seitentitel selbst mit (Tab, top = 0).
            Column(modifier = Modifier.fillMaxWidth().padding(top = Dimens.GapSmall)) {
                LogHistory(
                    entries = history.entries,
                    today = today,
                    weeksOpen = view.weeksOpen,
                    onWeeksOpenChange = actions.onWeeksOpenChange,
                    recent = history.recent,
                    onOpenExercise = actions.onSelect,
                    onOpenLogbook = actions.onOpenLogbook,
                    firstExercise = history.first,
                    onOpenFirst = actions.onOpenFirst,
                )
            }
        }

        // Unter dem Verlauf die Sammlungen: Bereichslinie, Tabs, darunter Karteikarten (Nutzer 2026-10-31).
        item(key = "collections") {
            // Die Grenze zwischen „was du geübt hast“ und „was du gesammelt hast“ (Eigentümer 2026-10-31):
            // AreaDivider wie im Atmen-Tab, sichtbar SectionGap darüber (abzüglich ListGap der Liste) und
            // darunter bis zum Namen der Tabs (abzüglich des Leerraums ihrer 48-dp-Tippfläche).
            Column(modifier = Modifier.fillMaxWidth().padding(top = Dimens.SectionGap - Dimens.ListGap)) {
                AreaDivider()
                Spacer(Modifier.height((Dimens.SectionGap - pageTabsTopSlack()).coerceAtLeast(0.dp)))
                OwnCollections(
                    selected = view.collection,
                    onSelect = actions.onCollectionChange,
                    patterns = savedPatterns,
                    favorites = favorites,
                    meditation = meditationFavorite,
                    creationsRow = creationsRow,
                    favoritesRow = favoritesRow,
                    actions = actions,
                )
            }
        }
    }
}

@Preview
@Composable
private fun OwnPatternsScreenPreview() {
    val patterns = listOf(11L, 42L).mapIndexed { i, seed ->
        RandomPatternGenerator.forSeed(seed).let { SavedPattern(id = i + 1L, exercise = it.exercise, spec = it.spec) }
    }
    AtemkraftTheme {
        OwnPatternsScreen(savedPatterns = patterns, actions = OwnActions(onNewPattern = {}, onSelect = {}, onDeletePattern = {}, onOpenSettings = {}))
    }
}

@Preview
@Composable
private fun OwnPatternsScreenEmptyPreview() {
    AtemkraftTheme {
        OwnPatternsScreen(savedPatterns = emptyList(), actions = OwnActions(onNewPattern = {}, onSelect = {}, onDeletePattern = {}, onOpenSettings = {}))
    }
}
