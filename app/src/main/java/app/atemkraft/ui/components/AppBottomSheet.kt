package app.atemkraft.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import app.atemkraft.R
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.SECONDARY
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Gerüst jedes Bottom Sheets (MUSTER-11, Anatomie „Bottom Sheet“ in STYLEGUIDE §4.5) an einer
 * Stelle: ganz geöffnet, Fläche `surface`, eigener Griff, darunter eine scrollende Spalte mit Rand
 * `ScreenPadding` seitlich und `ScreenBottom` unten (über den Systemleisten, die das Blatt selbst
 * freihält). Oben steht [title] als [SectionHeader] mit `top = 0`, [intro] als dessen Teaser
 * (`bodySmall` `SECONDARY`, ganze Sätze, höchstens 95 Zeichen), dann `HeaderGap` bis zum Inhalt.
 *
 * Der Inhalt ([content]) folgt der Anatomie: Steuerungen stehen direkt auf dem Blatt, ohne Karte
 * und ohne Trenner, ihre Labels an derselben Textkante wie der Titel; gegliedert wird mit
 * [SubLabel] und Abstand. Karten nur für Dinge, die man öffnet oder startet (Muster, [NavCard]).
 * Jede Änderung gilt sofort, ein Bestätigen gibt es nicht.
 *
 * Rechts im Titel steht ein sichtbares ✕ („Schließen“, [SectionHeader.trailingAction]) – zusätzlich
 * zu Wischen, Tipp daneben und Zurück, weil der Griff allein nicht als Schließen erkannt wird (NN/g
 * „Bottom Sheets“, Seitenkonzept 2026-11-26); es schließt mit Animation wie [AppBottomSheetScope.closeThen].
 *
 * Der Griff ist der M3-Griff (`BottomSheetDefaults.DragHandle`: Strich 32 × 4 mittig in einer
 * 48 dp hohen Zone, M3-Maß, kein eigener Abstand); der Titel folgt ohne weiteren Abstand. Er ist
 * dekorativ: Der M3-Griff wäre als Knoten nur 32 dp breit (A11Y-05), ohne Aktion
 * wäre er ein leerer Stopp (A11Y-06) – geschlossen wird per Wischen, Tipp daneben („Blatt
 * schließen“) oder Zurück ([onDismiss]). Beim Ziehen nach unten gibt es einen kleinen Impuls, sobald
 * das Blatt beim Loslassen schließen würde, und das Gegenstück beim Zurückziehen ([gestureThreshold],
 * Schwelle aus dem M3-Zustand); Schwellen und Einrasten bleiben die des M3-Blatts. TalkBack liest die Spalte vor dem Griff
 * (`traversalIndex`), so ist der Titel das erste Element und bekommt beim Öffnen den Fokus.
 *
 * Erst schließen, dann handeln: Ein Element, das woandershin führt oder etwas Großes öffnet
 * (Detailseite, Editor, Stimmen-Katalog, eine Wahl, nach der der Fokus wandert), ruft
 * [AppBottomSheetScope.closeThen] statt seiner Aktion. So gleitet das Blatt sichtbar hinaus, statt
 * ohne Animation zu verschwinden, und der Abbau seines Fensters fällt nicht mehr in denselben Frame
 * wie der erste Frame der neuen Seite. Anlass war eine Messung am A54 vor dieser Trennung
 * (2026-10-30, Blatt → Editor: 6 % Ruckler, p99 97–150 ms); ob die langen Frames damit weg sind,
 * ist noch nicht gemessen. Der Zustand des Blatts gehört [AppBottomSheet] allein; Aufrufer legen
 * keinen `SheetState` an (`sheet-direct`).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    title: String,
    onDismiss: () -> Unit,
    intro: String? = null,
    content: @Composable AppBottomSheetScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    // Lebt länger als das Blatt (Seite bzw. Activity) und endet beim Drehen.
    val owner = LocalLifecycleOwner.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    // Einmal schließen, danach handeln (AppBottomSheetScope.closeThen); ein zweiter Tipp entfällt.
    val closeThen: (() -> Unit) -> Unit = remember(sheetState, scope, owner) {
        var closing = false
        { action ->
            if (!closing) {
                closing = true
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    // Hat das Blatt die Komposition schon verlassen (Drehen), gilt der Tipp nicht mehr.
                    if (scope.isActive) {
                        currentOnDismiss()
                        // Die nächste Recomposition baut das Blatt-Fenster ab; die Aktion (Navigation,
                        // Fokus) läuft erst zu Beginn des Frames danach. Zwei Takte, weil onDismiss vor
                        // oder nach der Recomposition des laufenden Frames ankommen kann. Der Scope des
                        // Blatts endet mit onDismiss, daher der des Besitzers mit dem Takt der Komposition.
                        val clock = checkNotNull(scope.coroutineContext[MonotonicFrameClock])
                        owner.lifecycleScope.launch(clock) {
                            withFrameNanos { }
                            withFrameNanos { }
                            action()
                        }
                    }
                }
            }
        }
    }
    // Ein kleiner Impuls, sobald ein Ziehen nach unten das Blatt beim Loslassen schließen würde, das
    // Gegenstück beim Zurückziehen (wie an der Tab-Leiste). Die Schwelle ist die des M3-Blatts
    // (targetValue, 56 dp bzw. 125 dp/s), damit Impuls und Einrasten übereinstimmen; nur solange ein
    // Finger auf dem Blatt liegt – nicht bei Zurück, Tipp daneben oder closeThen.
    val haptics = LocalHapticFeedback.current
    // [0]: Finger liegt auf dem Blatt, [1]: Impuls „würde schließen“ gegeben.
    val touch = remember { booleanArrayOf(false, false) }
    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.targetValue }.collect { target ->
            val closing = target == SheetValue.Hidden
            if (touch[0] && closing != touch[1]) {
                touch[1] = closing
                haptics.gestureThreshold(reached = closing)
            }
        }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null,
    ) {
        // Finger auf dem Blatt erkennen: am Inhalt, nicht am `modifier` des ModalBottomSheet – dort kam
        // keine Berührung an (der Parameter sitzt nicht auf der Fläche, die gezogen wird), es vibrierte nie.
        Column(
            modifier = Modifier.pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    touch[0] = true
                    touch[1] = false
                    do {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                    } while (event.changes.any { it.pressed })
                    touch[0] = false
                }
            },
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                BottomSheetDefaults.DragHandle(Modifier.semantics { hideFromAccessibility() })
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        isTraversalGroup = true
                        traversalIndex = -1f
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, bottom = Dimens.ScreenBottom),
            ) {
                val sheetScope = remember(this, closeThen) { SheetContentScope(this, closeThen) }
                // Sichtbares Schließen zusätzlich zu Griff, Tipp daneben und Zurück (NN/g „Bottom
                // Sheets“, Seitenkonzept 2026-11-26): die Kopf-Aktion des Titels, bündig an der Kante.
                SectionHeader(
                    title = title,
                    teaser = intro,
                    top = 0.dp,
                    trailingAction = {
                        AppIconButton(onClick = { closeThen {} }) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_sheet_close),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = SECONDARY),
                            )
                        }
                    },
                )
                Spacer(Modifier.height(Dimens.HeaderGap))
                sheetScope.content()
            }
        }
    }
}

/**
 * Inhalt eines [AppBottomSheet]: eine Spalte ([ColumnScope]) und der eine Weg, das Blatt vor einer
 * Aktion zu schließen. In einer inneren `Column`/`Row` ist der Bereich nicht implizit erreichbar
 * (`LayoutScopeMarker`); dort vorher `val sheet = this` merken und `sheet.closeThen { … }` rufen.
 */
@Stable
interface AppBottomSheetScope : ColumnScope {
    /**
     * Schließt das Blatt mit seiner Animation (`hide()`), meldet dann `onDismiss` und führt [action]
     * aus, sobald das Blatt die Komposition verlassen hat (ein bis zwei Frames nach der Animation),
     * nie im selben Frame wie der Abbau des Blatt-Fensters. Ein zweiter Aufruf während des
     * Schließens entfällt (Doppeltipp öffnet nichts doppelt). Unterbricht Wischen das Schließen,
     * gilt der Tipp trotzdem; verlässt das Blatt vorher die Komposition (Drehen), entfällt die Aktion.
     */
    fun closeThen(action: () -> Unit)
}

private class SheetContentScope(
    column: ColumnScope,
    private val close: (() -> Unit) -> Unit,
) : AppBottomSheetScope,
    ColumnScope by column {
    override fun closeThen(action: () -> Unit) = close(action)
}
