package app.atemkraft.ui.components.v3

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.SheetShape
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Höchstens dieser Anteil der Fensterhöhe gehört der Schicht; der Raum bleibt oben sichtbar. */
private const val SHEET_MAX_HEIGHT = 0.9f

/**
 * Schicht von unten (Tafel `.rn-dimm` + `.rn-sheet`, Seitentyp „Schicht“): Scrim Schwarz 0,66,
 * Fläche [AtemColors.Surface1] oben gerundet mit Linie, oben der Griff 40 × 4 mittig in einer 48 dp
 * hohen Zeile – **als Knopf „Schließen“** – und zusätzlich ✕ rechts im Titel (F5: Der Griff allein
 * wird nicht als Schließen erkannt). Titel `titleLarge` als Überschrift, der Inhalt scrollt, höchstens
 * 90 % der Fensterhöhe, auf breiten Fenstern höchstens die Lesebreite. Keine Schicht auf einer Schicht. Titel und freie
 * Elemente stehen am Innenrand [AtemSpace.TextEdge] (wie Kopf und Bandtext auf Seiten), Bänder laufen randlos
 * ([LocalBandBleed]): Ein Band sieht im Blatt aus wie auf einer Seite, nicht wie ein eingerückter Unterpunkt.
 *
 * Optional unter dem Titel [subtitle] (`bodyMedium` [AtemColors.Text2], RN-16 „Resonanz-Atmung · nur für diese
 * Übung“) und vor ✕ eine Aktion [headerAction] (RN-16: ↺ „Anpassungen zurücksetzen“); höchstens zwei Knöpfe im Kopf.
 *
 * TalkBack: Bereich mit `paneTitle` = [title], der Titel ist das erste Element; Zurück, Tipp
 * daneben, Griff und ✕ schließen ([onDismiss]). Erst schließen, dann handeln: Was woandershin
 * führt, ruft [AtemSheetScope.closeThen] statt seiner Aktion – das Blatt gleitet sichtbar hinaus,
 * die Aktion läuft erst, wenn sein Fenster weg ist (wie `AppBottomSheet`).
 *
 * Mit [animateIn] false steht die Schicht sofort, ohne hereinzugleiten: für eine Schicht, die beim Rückweg wieder dasteht
 * („Mehr“ nach Zurück aus einer Seite, NF6) – ein Übergang je Wechsel, nicht zwei nacheinander (UX-Prüfung 2026-12-02).
 * Schließen gleitet immer. [scrollState] hält die Seite, wenn die Schicht beim Rückweg an derselben Stelle wiederkommen soll
 * (Zonen-Blatt nach der Kurz-Tafel, Lesestelle); sonst beginnt sie oben.
 *
 * [footer] steht fest unter dem scrollenden Inhalt, am Innenrand (etwa „Beginnen · …“ im Blatt „Anpassen“): Die Hauptaktion bleibt
 * im ersten Bild, auch wenn der Inhalt aufgeklappt länger wird (Entscheid 6, Prüfung 2026-12-05: vorher stand sie angeschnitten
 * am unteren Rand). TalkBack liest sie nach dem Inhalt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtemSheet(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerAction: (@Composable () -> Unit)? = null,
    animateIn: Boolean = true,
    scrollState: ScrollState = rememberScrollState(),
    footer: (@Composable AtemSheetScope.() -> Unit)? = null,
    content: @Composable AtemSheetScope.() -> Unit,
) {
    val density = LocalDensity.current
    // Beim ersten Bild festgelegt: Ein späterer Wechsel von [animateIn] baut die Schicht nicht neu.
    val standing = remember { !animateIn }
    val sheetState = if (standing) {
        remember(density) {
            SheetState(
                skipPartiallyExpanded = true,
                positionalThreshold = { with(density) { AtemDimens.SheetDragThreshold.toPx() } },
                velocityThreshold = { with(density) { AtemDimens.SheetDragVelocity.toPx() } },
                initialValue = SheetValue.Expanded,
            )
        }
    } else {
        rememberModalBottomSheetState(skipPartiallyExpanded = true)
    }
    val scope = rememberCoroutineScope()
    val owner = LocalLifecycleOwner.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val closeThen: (() -> Unit) -> Unit = remember(sheetState, scope, owner) {
        var closing = false
        { action ->
            if (!closing) {
                closing = true
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (scope.isActive) {
                        currentOnDismiss()
                        // Zwei Takte warten: Das Fenster des Blatts geht mit der nächsten Recomposition,
                        // die Aktion (Navigation, Fokus) fällt nie in denselben Frame.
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
    val maxHeight = with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height * SHEET_MAX_HEIGHT).toDp() }
    val closeLabel = stringResource(R.string.v3_close)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        sheetMaxWidth = AtemDimens.ContentMaxWidth,
        shape = SheetShape,
        containerColor = AtemColors.Surface1,
        contentColor = AtemColors.Text,
        tonalElevation = 0.dp,
        scrimColor = AtemColors.Black.copy(alpha = AtemAlpha.Scrim),
        dragHandle = null,
    ) {
        Box(
            modifier = Modifier
                .heightIn(max = maxHeight)
                .sheetTopLine()
                .semantics { paneTitle = title },
        ) {
            // Titel und Inhalt zuerst (TalkBack beginnt beim Titel), der feste Fuß danach, der Griff zuletzt.
            Layout(
                contents = listOf(
                    {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                                .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = if (footer == null) AtemSpace.Group else AtemSpace.Row),
                        ) {
                            val sheetScope = remember(this, closeThen) { SheetScope(this, closeThen) }
                            TitleRow(title = title, style = MaterialTheme.typography.titleLarge, subtitle = subtitle) {
                                headerAction?.invoke()
                                AtemIconButton(icon = AtemIcons.Close, contentDescription = closeLabel, onClick = { closeThen {} })
                            }
                            Spacer(Modifier.height(AtemSpace.Row))
                            // Titel und freie Elemente stehen am Innenrand (20 dp wie auf Seiten), Bänder laufen randlos darüber hinaus.
                            CompositionLocalProvider(LocalBandBleed provides AtemSpace.TextEdge, LocalOnSurface provides true) { sheetScope.content() }
                        }
                    },
                    {
                        if (footer != null) {
                            Column(Modifier.fillMaxWidth().padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Group)) {
                                val footScope = remember(this, closeThen) { SheetScope(this, closeThen) }
                                CompositionLocalProvider(LocalOnSurface provides true) { footScope.footer() }
                            }
                        }
                    },
                ),
                modifier = Modifier
                    .padding(top = AtemDimens.MinTouchTarget) // Abweichung LAYOUT-09: unter der Tippfläche des Griffs
                    .semantics {
                        isTraversalGroup = true
                        traversalIndex = -1f
                    },
            ) { (bodyPart, footPart), constraints ->
                val width = constraints.maxWidth
                val foot = footPart.firstOrNull()?.measure(Constraints(maxWidth = width))
                val footHeight = foot?.height ?: 0
                val body = bodyPart.first().measure(Constraints(maxWidth = width, maxHeight = (constraints.maxHeight - footHeight).coerceAtLeast(0)))
                layout(width, body.height + footHeight) {
                    body.placeRelative(0, 0)
                    foot?.placeRelative(0, body.height)
                }
            }
            Grip(label = closeLabel, onClick = { closeThen {} }, modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}

/** Inhalt einer [AtemSheet]: eine Spalte und der eine Weg, die Schicht vor einer Aktion zu schließen. */
@Stable
interface AtemSheetScope : ColumnScope {
    /** Schließt mit Animation, meldet `onDismiss` und führt [action] aus, wenn die Schicht weg ist. */
    fun closeThen(action: () -> Unit)
}

private class SheetScope(column: ColumnScope, private val close: (() -> Unit) -> Unit) :
    AtemSheetScope,
    ColumnScope by column {
    override fun closeThen(action: () -> Unit) = close(action)
}

/** Griff oben, als Knopf „Schließen“ über die ganze Breite (48 dp hoch). */
@Composable
private fun Grip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AtemDimens.MinTouchTarget)
            .semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(AtemDimens.GripWidth, AtemDimens.GripHeight)
                .background(AtemColors.Text3, CircleShape),
        )
    }
}

/** Linie [AtemColors.Line] auf der gerundeten Oberkante der Schicht (nur oben, wie `border-top`). */
private fun Modifier.sheetTopLine(): Modifier = drawWithContent {
    drawContent()
    val outline = SheetShape.createOutline(size, layoutDirection, this)
    clipRect(bottom = AtemDimens.SheetCornerRadius.toPx()) {
        drawOutline(outline, AtemColors.Line, style = Stroke(AtemDimens.BorderThin.toPx()))
    }
}
