package app.atemkraft.ui.patterns.curve

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import app.atemkraft.R
import app.atemkraft.ui.components.v3.curve.CurveMetrics
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.Sizes

// Maße der Atemkurve des Editors 2.11 aus den Tokens der App. Die Geometrie selbst ([CurveMetrics], `CurveLayout`,
// Griffe, Treffer, Beschriftungslagen) liegt rein in `:core:designsystem` (`ui/components/v3/curve`), damit der Editor
// der Vorschau v3 dieselbe Rechnung nutzt.

/**
 * Misst die Beschriftungen der Kurve mit der aktuellen Schrift; auch für Tests, die Griffe treffen
 * wollen. Alle Kurven eines Fensters teilen einen Messer ([SharedCurveMeasurer]): Zahlen und
 * Beschriftungen, die schon einmal gemessen wurden (voriges Öffnen des Editors, Vorladen), misst das
 * erste Zeichnen nicht noch einmal.
 */
@Composable
internal fun rememberCurveMetrics(): CurveMetrics {
    val density = LocalDensity.current
    val resolver = LocalFontFamilyResolver.current
    val direction = LocalLayoutDirection.current
    val measurer: TextMeasurer = remember(resolver, density, direction) { SharedCurveMeasurer.get(resolver, density, direction) }
    val labelStyle = MaterialTheme.typography.labelMedium
    val smallStyle = MaterialTheme.typography.labelSmall
    // „ s“ mit geschütztem Leerzeichen aus der Vorlage „%1$d s“, damit Zahl und Einheit beisammen bleiben.
    val suffix = stringResource(R.string.pattern_editor_curve_seconds, 0).removePrefix("0")
    val full = stringResource(R.string.pattern_editor_curve_full)
    val empty = stringResource(R.string.pattern_editor_curve_empty)
    return remember(density, measurer, labelStyle, smallStyle, suffix, full, empty) {
        with(density) {
            CurveMetrics(
                measurer = measurer,
                phaseStyle = labelStyle,
                smallStyle = smallStyle,
                secondsSuffix = suffix,
                fullLabel = full,
                emptyLabel = empty,
                labelHeight = measurer.measure("30$suffix", labelStyle).size.height.toFloat(),
                smallHeight = measurer.measure("30$suffix", smallStyle).size.height.toFloat(),
                gapTiny = Dimens.GapTiny.toPx(),
                gapSmall = Dimens.GapSmall.toPx(),
                hairline = Dimens.GapHairline.toPx(),
                inset = Dimens.CardPadding.toPx(),
                span = Sizes.CurveSpan.toPx(),
                spanMin = Sizes.CurveSpanMin.toPx(),
                handle = Sizes.CurveHandle.toPx(),
                handleSelected = Sizes.CurveHandleSelected.toPx(),
                touch = Dimens.MinTouchTarget.toPx(),
                labelSpacing = Sizes.CurveLabelMinSpacing.toPx(),
                tickSpacing = Sizes.CurveTickMinSpacing.toPx(),
            )
        }
    }
}

/** Zahlen, Phasen-Beschriftungen und Band einer Kurve mit 12 Phasen passen in den Cache. */
private const val MEASURE_CACHE = 48

/**
 * Ein [TextMeasurer] für die Kurven im Prozess, mit Cache für [MEASURE_CACHE] Text-Layouts – je
 * Schrift-Umgebung (Schriftauflösung des Fensters, Dichte samt Schriftgröße, Richtung) einer; eine
 * neue ersetzt den alten (gedrehtes oder neu erzeugtes Fenster). Nur vom Main-Thread.
 */
private object SharedCurveMeasurer {
    private var key: Triple<FontFamily.Resolver, Density, LayoutDirection>? = null
    private var measurer: TextMeasurer? = null

    fun get(resolver: FontFamily.Resolver, density: Density, direction: LayoutDirection): TextMeasurer {
        val wanted = Triple(resolver, density, direction)
        val current = measurer
        if (current != null && key == wanted) return current
        return TextMeasurer(resolver, density, direction, MEASURE_CACHE).also {
            measurer = it
            key = wanted
        }
    }
}
