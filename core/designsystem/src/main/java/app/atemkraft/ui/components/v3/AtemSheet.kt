package app.atemkraft.ui.components.v3

import androidx.compose.animation.core.Animatable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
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
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.SheetShape
import app.atemkraft.ui.theme.v3.TapLight
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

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
 * Ruhig, solange sie offen ist (Feinschliff Paket M, Eigentümer 2026-12-09 „Menü ist immer noch instabil“): Ändert sich die Höhe des
 * Inhalts mit einem Mal (ein Satz erscheint, „Wie funktioniert das?“ klappt auf), gleitet die Schicht in [AtemMotion.NavPush] auf
 * die neue Höhe ([glideJumps]), statt in einem Bild zu springen – vorher sprang „Klang fein einstellen“ um 125 dp, „Führen mit“
 * um 45 dp, wenn die Sprachausgabe sich meldete. Schwung, der am Ende des Inhalts übrig bleibt, hebt das Blatt nicht über seinen
 * Rand ([PullGuard]; vorher federte es 46 dp hoch und zurück). Im Debug-Build meldet eine Log-Zeile jeden verbliebenen
 * Höhensprung über [AtemDimens.SheetJump] ([LocalSheetJumpLog]). [onDismiss] kommt je Schließen genau einmal, auch bei zweimal
 * Zurück (vorher zweimal).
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
    val jumpLog = LocalSheetJumpLog.current
    val glide = remember { HeightGlide() }
    val gestures = if (LocalSheetCloseLog.current != null) remember { SheetGestures() } else null
    val scope = rememberCoroutineScope()
    val owner = LocalLifecycleOwner.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    // Ein Schließen meldet sich einmal (Paket M): Zweimal schnell Zurück (oder Zurück, während ✕ schon schließt) riefen onDismiss
    // zweimal. Zeigt sich die Schicht wieder (Ziel nicht „zu“), gilt das nächste Schließen neu.
    val once = remember(sheetState) { DismissOnce() }
    LaunchedEffect(sheetState) { snapshotFlow { sheetState.targetValue }.collect { if (it != SheetValue.Hidden) once.done = false } }
    val closeThen: (SheetCloseCause, () -> Unit) -> Unit = remember(sheetState, scope, owner) {
        var closing = false
        { cause, action ->
            if (!closing) {
                closing = true
                gestures?.let { closeLog?.invoke(it.note(cause, density)) }
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (scope.isActive) {
                        if (once.first()) currentOnDismiss()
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
            if (once.first()) {
                gestures?.let { closeLog?.invoke(it.dismissed(density)) }
                onDismiss()
            }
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
                .watchGestures(guard, scrollState, sheetState, gestures)
                .then(if (jumpLog != null) Modifier.reportJumps(jumpLog, glide) else Modifier)
                .semantics { paneTitle = title },
        ) {
            // Titel und Inhalt zuerst (TalkBack beginnt beim Titel), der feste Fuß danach, der Griff zuletzt.
            Layout(
                contents = listOf(
                    {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .glideJumps(glide)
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

/** Hat diese Schicht ihr Schließen schon gemeldet? [first] ist nur beim ersten Mal wahr. */
private class DismissOnce {
    var done = false

    fun first(): Boolean = !done.also { done = true }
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
            .clickable(interactionSource = null, indication = TapLight.Soft, role = Role.Button, onClick = onClick),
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
 *
 * Solange sie noch hereingleitet, schließt ein Tipp auf den Scrim sie nicht (Paket M, 2026-12-09): Die Stelle, an der gleich das Blatt
 * steht, ist dann noch Scrim – wer schnell hineintippt, schloss es, bevor es da war. Zurück, ✕ und der Griff schließen weiter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun rememberAtemSheetState(standing: Boolean): SheetState {
    val density = LocalDensity.current
    val distance: () -> Float = remember(density) { { with(density) { AtemDimens.SheetDragThreshold.toPx() } } }
    val speed: () -> Float = remember(density) { { with(density) { AtemDimens.SheetDragVelocity.toPx() } } }
    val self = remember { SheetRef() }
    val confirm: (SheetValue) -> Boolean = remember { { value -> value != SheetValue.Hidden || !self.arriving() } }
    // Ein Blatt kennt nur offen und zu, kein halbes Öffnen.
    val saver = remember(density) {
        SheetState.Saver(skipPartiallyExpanded = true, distance, speed, confirmValueChange = confirm, skipHiddenState = false)
    }
    return rememberSaveable(density, saver = saver) {
        SheetState(
            skipPartiallyExpanded = true,
            positionalThreshold = distance,
            velocityThreshold = speed,
            initialValue = if (standing) SheetValue.Expanded else SheetValue.Hidden,
            confirmValueChange = confirm,
        )
    }.also { self.state = it }
}

/** Verweis des Zustands auf sich selbst, für seine eigene Bestätigung ([rememberAtemSheetState]). */
@OptIn(ExperimentalMaterial3Api::class)
private class SheetRef {
    var state: SheetState? = null

    /** Gleitet gerade herein: noch zu, unterwegs nach offen. */
    fun arriving(): Boolean = state?.let { it.currentValue == SheetValue.Hidden && it.targetValue == SheetValue.Expanded } == true
}

/**
 * Zurückscrollen zieht das Blatt nie (E1, Eigentümer 2026-12-07): Was der Inhalt nach unten nicht mehr scrollen kann, geht per
 * Nested Scroll sonst an das Blatt, auch bei einer Geste, die weiter unten begann – schon 30 dp Überschuss schlossen es. Den Rest
 * (Ziehen und Schwung) bekommt das Blatt nur, wenn der Inhalt beim ersten Druck der Geste ganz oben stand ([fromTop], gesetzt von
 * [watchGestures]) und in dieser Geste noch nicht nach unten gescrollt hat; sonst verschluckt ihn diese Verbindung. Auch wer oben beginnt,
 * hinunterscrollt und im selben Zug zurück über den Anfang wischt, scrollt zurück – der Überschuss zieht nicht.
 *
 * Nach oben bekommt das Blatt nie einen Rest (Paket M, 2026-12-09): Es steht schon ganz oben; der Schwung eines Wischers, der am
 * Ende des Inhalts übrig blieb, hob es sonst 46 dp über seinen Rand, und es federte zurück. Ein halb hinuntergezogenes Blatt holt
 * M3 vorher zurück (vor dem Inhalt, `onPreScroll`/`onPreFling`), das bleibt.
 */
private class PullGuard : NestedScrollConnection {
    var fromTop = true

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        // Der Inhalt ist in dieser Geste nach unten gelaufen: Was danach zurückkommt, ist Zurückscrollen.
        if (consumed.y < 0f) fromTop = false
        return if (held(available.y)) Offset(0f, available.y) else Offset.Zero
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity = if (held(available.y)) Velocity(0f, available.y) else Velocity.Zero

    /** Rest nach oben immer, nach unten nur, wenn die Geste nicht mit dem Inhalt ganz oben begann. */
    private fun held(rest: Float): Boolean = rest < 0f || (rest > 0f && !fromTop)
}

/**
 * Beobachtet jede Geste auf der Schicht im Durchgang `Initial`: Beim ersten Druck merkt sich [guard], ob der Inhalt ganz oben stand;
 * mit Empfänger der Log-Zeile ([gestures]) zählen außerdem Weg und Tempo des Fingers. Sonst verbraucht sie nichts – außer solange die
 * Schicht noch hereingleitet ([sheet] noch nicht angekommen): Dann verbraucht sie jede Bewegung über die halbe Tippschwelle, so
 * zieht und scrollt eine solche Geste nichts (Paket M, 2026-12-09). M3 legt ein Blatt, das beim Loslassen noch nicht angekommen
 * war, vom Zustand „zu“ aus ab; schon 25 dp Nachrutschen in der ersten halben Sekunde schlossen es. Ein ruhiger Tipp wirkt weiter.
 */
@OptIn(ExperimentalMaterial3Api::class)
private fun Modifier.watchGestures(guard: PullGuard, scroll: ScrollState, sheet: SheetState, gestures: SheetGestures?): Modifier {
    val placed = if (gestures != null) onPlaced { gestures.coords = it } else this
    return placed.pointerInput(guard, scroll, sheet, gestures) {
        val still = viewConfiguration.touchSlop / 2
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            guard.fromTop = scroll.value == 0
            val arriving = sheet.currentValue != SheetValue.Expanded
            gestures?.start(down)
            if (gestures != null || arriving) {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    gestures?.move(change)
                    if (arriving && (change.position - down.position).getDistance() > still) event.changes.forEach { it.consume() }
                } while (change.pressed)
            }
        }
    }
}

/**
 * Höhe des Inhalts gleitet, statt zu springen (Paket M): Wächst oder schrumpft der Inhalt zwischen zwei Bildern um mehr als
 * [AtemDimens.SheetJump], geht seine Höhe in [AtemMotion.NavPush] mit [AtemMotion.EaseEven] dorthin ([AtemMotion.glide]; reduziert
 * kurz), und das Blatt folgt ihr. Kleine Schritte laufen unverändert durch. Der Inhalt steht oben, was beim Wachsen noch nicht Platz
 * hat, ist so lange unten verdeckt.
 *
 * Ändert sich die Höhe weiter, während das Blatt gleitet (ein Aufklapper, der selbst 300 ms lang wächst), läuft dasselbe Gleiten
 * weiter und nimmt das neue Ziel mit: Der Rest bis dorthin schließt sich in der verbleibenden Zeit, die gezeigte Höhe springt nie
 * ([HeightGlide.shown]). Vorher startete jedes Bild das Gleiten neu – das Blatt stand beim Aufklappen 350 ms still und brauchte dann
 * doppelt so lang (Prüfung 2026-12-09). Nur ein neuer Sprung in der zweiten Hälfte beginnt ein neues Gleiten von der gezeigten Höhe
 * aus, damit der Rest nicht in den letzten Bildern nachrückt. Ein Start je Gleiten, je Bild keine Allokation.
 */
@Composable
private fun Modifier.glideJumps(glide: HeightGlide): Modifier {
    val reduced = rememberReduceMotion()
    val scope = rememberCoroutineScope()
    val jump = with(LocalDensity.current) { AtemDimens.SheetJump.toPx() }
    return clipToBounds().layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val height = placeable.height.toFloat()
        // Immer gelesen: Die Lage folgt so jedem Bild des Gleitens.
        val progress = glide.progress.value
        if (glide.target < 0f) {
            glide.target = height
        } else if (height != glide.target) {
            val step = abs(height - glide.target)
            when {
                glide.gliding && !(step > jump && progress > GLIDE_RESTART) -> glide.retarget(height, progress)

                glide.gliding || step > jump -> {
                    glide.restart(height, progress)
                    val run = glide.run
                    scope.launch {
                        glide.progress.snapTo(0f)
                        glide.begin()
                        glide.progress.animateTo(1f, AtemMotion.glide(reduced, AtemMotion.NavPush))
                        if (glide.run == run) glide.gliding = false
                    }
                }

                else -> glide.target = height
            }
        }
        val shown = if (glide.gliding) glide.shown(progress) else height
        layout(placeable.width, shown.roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)) { placeable.place(0, 0) }
    }
}

/** Ab diesem Fortschritt beginnt ein neuer Sprung ein neues Gleiten, statt im Rest der Zeit nachzurücken. */
private const val GLIDE_RESTART = 0.5f

/**
 * Zustand von [glideJumps]: [progress] läuft je Gleiten von 0 bis 1 (schon mit der Kurve). Gezeigt wird das Ziel minus dem Rest
 * [gap], der vom Stand [anchor] an mit dem Fortschritt auf 0 schrumpft; bis der Start des Gleitens steht, die Höhe [held].
 */
private class HeightGlide {
    val progress = Animatable(0f)
    var target = -1f
    var gap = 0f
    var anchor = 0f
    var held = -1f
    var gliding = false
    var run = 0

    fun shown(at: Float): Float = when {
        held >= 0f -> held
        anchor >= 1f -> target
        else -> target - gap * (1f - at) / (1f - anchor)
    }

    /** Neues Ziel im laufenden Gleiten: Die gezeigte Höhe bleibt, der neue Rest schließt sich in der verbleibenden Zeit. */
    fun retarget(height: Float, at: Float) {
        val now = shown(at)
        gap = height - now
        if (held < 0f) anchor = at
        target = height
    }

    /** Neues Gleiten von der gezeigten Höhe aus; sie steht, bis [begin] den Fortschritt auf 0 gesetzt hat. */
    fun restart(height: Float, at: Float) {
        val now = if (gliding) shown(at) else target
        held = now
        gap = height - now
        target = height
        gliding = true
        run++
    }

    fun begin() {
        anchor = 0f
        held = -1f
    }
}

/**
 * Debug-Log (Paket M): meldet, wenn die Höhe der offenen Schicht zwischen zwei Auslegungen um mehr als [AtemDimens.SheetJump] springt –
 * nicht die Schritte des Gleitens ([glide]), die bei 60 Hz und großen Änderungen auch etwas mehr sein können.
 */
@Composable
private fun Modifier.reportJumps(log: (SheetJump) -> Unit, glide: HeightGlide): Modifier {
    val density = LocalDensity.current
    val last = remember { IntArray(1) }
    return onSizeChanged { size ->
        val before = last[0]
        last[0] = size.height
        val dp = with(density) { abs(size.height - before).toDp() }
        if (before > 0 && dp > AtemDimens.SheetJump && !glide.gliding) log(SheetJump(with(density) { before.toDp().value }, with(density) { size.height.toDp().value }))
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
