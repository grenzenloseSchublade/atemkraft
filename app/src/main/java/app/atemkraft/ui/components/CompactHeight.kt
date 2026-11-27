package app.atemkraft.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Constraints
import app.atemkraft.ui.theme.Sizes
import kotlin.math.roundToInt

/**
 * Ob das Fenster niedrig ist (unter [Sizes.CompactHeightMax]: Handy quer, Splitscreen). Der
 * App-Rahmen setzt es einmal ([rememberCompactHeight]); Gerüste und Navigation lesen es, statt
 * selbst zu messen. Ohne Rahmen (Vorschauen, Tests ohne Matrix) gilt hochkant.
 */
val LocalCompactHeight = staticCompositionLocalOf { false }

/** Ob das Fenster dieser App niedriger als [Sizes.CompactHeightMax] ist – für den App-Rahmen. */
@Composable
fun rememberCompactHeight(): Boolean {
    val height = LocalWindowInfo.current.containerSize.height
    val max = with(LocalDensity.current) { Sizes.CompactHeightMax.roundToPx() }
    return height in 1 until max
}

/**
 * Kopf über einem scrollenden Inhalt. Hochkant ([enabled] = false) stehen beide fest übereinander
 * („Rahmen fest, Inhalt scrollt“, Eigentümer 2026-10-23). Im niedrigen Fenster ([LocalCompactHeight],
 * Querformat 2026-11-27) schiebt das Scrollen nach unten den Kopf zuerst aus dem Bild, das Scrollen
 * nach oben holt ihn sofort zurück (M3 „enterAlways“) – der Inhalt bekommt die Höhe des Kopfes dazu.
 * Der Kopf bleibt im Baum (TalkBack, `paneTitle`), nur seine Lage ändert sich.
 */
@Composable
fun CollapsibleHeaderLayout(
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = LocalCompactHeight.current,
    body: @Composable () -> Unit,
) {
    // Höhe des Kopfes aus dem letzten Auslegen; nur fürs Scrollen gelesen, kein Zustand der Komposition.
    val headerHeight = remember { IntArray(1) }
    var offset by remember { mutableFloatStateOf(0f) }
    val connection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val before = offset
                offset = (offset + available.y).coerceIn(-headerHeight[0].toFloat(), 0f)
                return Offset(0f, offset - before)
            }
        }
    }
    if (!enabled && offset != 0f) offset = 0f
    Layout(
        contents = listOf({ Box { header() } }, { Box { body() } }),
        modifier = (if (enabled) modifier.nestedScroll(connection) else modifier).clipToBounds(),
    ) { (headerMeasurables, bodyMeasurables), constraints ->
        val loose = constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)
        val headerPlaceable = headerMeasurables.first().measure(loose)
        headerHeight[0] = headerPlaceable.height
        val shift = if (enabled) offset.roundToInt().coerceAtLeast(-headerPlaceable.height) else 0
        val top = headerPlaceable.height + shift
        val bodyHeight = (constraints.maxHeight - top).coerceAtLeast(0)
        val bodyPlaceable = bodyMeasurables.first().measure(constraints.copy(minHeight = bodyHeight, maxHeight = bodyHeight))
        layout(constraints.maxWidth, constraints.maxHeight) {
            bodyPlaceable.place(0, top)
            headerPlaceable.place(0, shift)
        }
    }
}
