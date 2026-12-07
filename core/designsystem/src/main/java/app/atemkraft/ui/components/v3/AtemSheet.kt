package app.atemkraft.ui.components.v3

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onPlaced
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
import androidx.compose.ui.unit.Velocity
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
 * hohen Zeile – mittig [AtemDimens.GripTouchWidth] breit **als Knopf „Schließen“**, gezogen wird über die ganze Breite –
 * und zusätzlich ✕ rechts im Titel (F5: Der Griff allein wird nicht als Schließen erkannt). Titel `titleLarge` als Überschrift, der Inhalt scrollt, höchstens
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
 * die Aktion läuft erst, wenn sein Fenster weg ist.
 *
 * Mit [animateIn] false steht die Schicht sofort, ohne hereinzugleiten: für eine Schicht, die beim Rückweg wieder dasteht
 * („Mehr“ nach Zurück aus einer Seite, NF6) – ein Übergang je Wechsel, nicht zwei nacheinander (UX-Prüfung 2026-12-02).
 * Schließen gleitet immer. [scrollState] hält die Seite, wenn die Schicht beim Rückweg an derselben Stelle wiederkommen soll
 * (Zonen-Blatt nach der Kurz-Tafel, Lesestelle); sonst beginnt sie oben.
 *
 * Schließen per Wischen ist strenger als bei M3 (Zielgerade 3.0, E1, Eigentümer 2026-12-07): Weg [AtemDimens.SheetDragThreshold] bzw.
 * Tempo [AtemDimens.SheetDragVelocity] (statt 56 dp und 125 dp/s), und was der Inhalt nach unten nicht mehr scrollen kann, zieht das
 * Blatt nur, wenn die Geste mit dem Inhalt ganz oben begann ([PullGuard]): Ein Tipp mit leichtem Nachrutschen und der Überschuss
 * beim Zurückscrollen schließen nicht mehr, ein bewusster Wischer von oben weiter. Der Zustand übersteht Drehen und Neuerstellen.
 * Im Debug-Build nennt eine Log-Zeile den Grund jedes Schließens ([LocalSheetCloseLog], E3). Gilt für jede Schicht gleich.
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
    val sheetState = rememberAtemSheetState(standing)
    val guard = remember { PullGuard() }
    val closeLog by rememberUpdatedState(LocalSheetCloseLog.current)
    val gestures = if (LocalSheetCloseLog.current != null) remember { SheetGestures() } else null
    val scope = rememberCoroutineScope()
    val owner = LocalLifecycleOwner.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val closeThen: (SheetCloseCause, () -> Unit) -> Unit = remember(sheetState, scope, owner) {
        var closing = false
        { cause, action ->
            if (!closing) {
                closing = true
                gestures?.let { closeLog?.invoke(it.note(cause, density)) }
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
        onDismissRequest = {
            gestures?.let { closeLog?.invoke(it.dismissed(density)) }
            onDismiss()
        },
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
                .watchGestures(guard, scrollState, gestures)
                .semantics { paneTitle = title },
        ) {
            // Titel und Inhalt zuerst (TalkBack beginnt beim Titel), der feste Fuß danach, der Griff zuletzt.
            Layout(
                contents = listOf(
                    {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .nestedScroll(guard)
                                .verticalScroll(scrollState)
                                .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = if (footer == null) AtemSpace.Group else AtemSpace.Row),
                        ) {
                            val sheetScope = remember(this, closeThen) { SheetScope(this) { closeThen(SheetCloseCause.Action, it) } }
                            TitleRow(title = title, style = MaterialTheme.typography.titleLarge, subtitle = subtitle) {
                                headerAction?.invoke()
                                AtemIconButton(icon = AtemIcons.Close, contentDescription = closeLabel, onClick = { closeThen(SheetCloseCause.CloseButton) {} })
                            }
                            Spacer(Modifier.height(AtemSpace.Row))
                            // Titel und freie Elemente stehen am Innenrand (20 dp wie auf Seiten), Bänder laufen randlos darüber hinaus.
                            CompositionLocalProvider(LocalBandBleed provides AtemSpace.TextEdge, LocalOnSurface provides true) { sheetScope.content() }
                        }
                    },
                    {
                        if (footer != null) {
                            Column(Modifier.fillMaxWidth().padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, bottom = AtemSpace.Group)) {
                                val footScope = remember(this, closeThen) { SheetScope(this) { closeThen(SheetCloseCause.Action, it) } }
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
            Grip(label = closeLabel, onClick = { closeThen(SheetCloseCause.Grip) {} }, modifier = Modifier.align(Alignment.TopCenter))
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

/**
 * Griff oben als Knopf „Schließen“: nur mittig um den Strich, [AtemDimens.GripTouchWidth] × 48 dp (E2, Eigentümer 2026-12-07; bis
 * dahin über die ganze Breite, ein Tipp links oben im Blatt schloss es). Gezogen wird weiter über die ganze Breite: Daneben liegt nur
 * das Blatt selbst, das M3 ziehen lässt.
 */
@Composable
private fun Grip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(AtemDimens.GripTouchWidth, AtemDimens.MinTouchTarget)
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

/**
 * Zustand jeder Schicht mit den strengeren Schwellen [AtemDimens.SheetDragThreshold] und [AtemDimens.SheetDragVelocity], über
 * Drehen und Neuerstellen gehalten (wie `rememberModalBottomSheetState`). [standing]: steht schon, ohne hereinzugleiten.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun rememberAtemSheetState(standing: Boolean): SheetState {
    val density = LocalDensity.current
    val distance: () -> Float = remember(density) { { with(density) { AtemDimens.SheetDragThreshold.toPx() } } }
    val speed: () -> Float = remember(density) { { with(density) { AtemDimens.SheetDragVelocity.toPx() } } }
    // Ein Blatt kennt nur offen und zu, kein halbes Öffnen.
    val saver = remember(density) {
        SheetState.Saver(skipPartiallyExpanded = true, distance, speed, confirmValueChange = { true }, skipHiddenState = false)
    }
    return rememberSaveable(density, saver = saver) {
        SheetState(skipPartiallyExpanded = true, distance, speed, initialValue = if (standing) SheetValue.Expanded else SheetValue.Hidden)
    }
}

/**
 * Zurückscrollen zieht das Blatt nie (E1, Eigentümer 2026-12-07): Was der Inhalt nach unten nicht mehr scrollen kann, geht per
 * Nested Scroll sonst an das Blatt, auch bei einer Geste, die weiter unten begann – schon 30 dp Überschuss schlossen es. Den Rest
 * (Ziehen und Schwung) bekommt das Blatt nur, wenn der Inhalt beim ersten Druck der Geste ganz oben stand ([fromTop], gesetzt von
 * [watchGestures]) und in dieser Geste noch nicht nach unten gescrollt hat; sonst verschluckt ihn diese Verbindung. Auch wer oben beginnt,
 * hinunterscrollt und im selben Zug zurück über den Anfang wischt, scrollt zurück – der Überschuss zieht nicht.
 */
private class PullGuard : NestedScrollConnection {
    var fromTop = true

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        // Der Inhalt ist in dieser Geste nach unten gelaufen: Was danach zurückkommt, ist Zurückscrollen.
        if (consumed.y < 0f) fromTop = false
        val held = available.y > 0f && !fromTop
        return if (held) Offset(0f, available.y) else Offset.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        val held = available.y > 0f && !fromTop
        return if (held) Velocity(0f, available.y) else Velocity.Zero
    }
}

/**
 * Beobachtet jede Geste auf der Schicht im Durchgang `Initial`, ohne etwas zu verbrauchen: Beim ersten Druck merkt sich [guard], ob
 * der Inhalt ganz oben stand; mit Empfänger der Log-Zeile ([gestures]) zählen außerdem Weg und Tempo des Fingers.
 */
private fun Modifier.watchGestures(guard: PullGuard, scroll: ScrollState, gestures: SheetGestures?): Modifier {
    val placed = if (gestures != null) onPlaced { gestures.coords = it } else this
    return placed.pointerInput(guard, scroll, gestures) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            guard.fromTop = scroll.value == 0
            if (gestures != null) {
                gestures.start(down)
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    gestures.move(change)
                } while (change.pressed)
            }
        }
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
