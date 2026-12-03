package app.atemkraft.ui.components.v3

import android.os.SystemClock
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.util.lerp
import app.atemkraft.domain.BreathEase
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.cycleAt
import app.atemkraft.domain.endingAt
import app.atemkraft.domain.levelAt
import app.atemkraft.domain.progressAt
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Die drei Atemfiguren (Entscheidung 2026-12-01, Einstellung „Atemfigur“). Die Namen sind die
 * gespeicherten Werte (`breath_form_name`) und dürfen sich nie ändern (CODE-05).
 */
enum class BreathFormStyle {
    /** Glut-Welle (Standard): der obere Bogen einer großen Glut-Scheibe, gestrichelt „ganz voll“. */
    EMBER_WAVE,

    /** Lichtkiesel: drei weiche Kiesel aus Licht; ein höher und runder, aus breiter und flacher. */
    LIGHT_PEBBLE,

    /** Kurve mit Stift: die Kurve des Musters, ein Lichtpunkt zeichnet mit. */
    CURVE_PEN,
}

/** Die gespeicherte Atemfigur aus ihrem Namen (`breath_form_name`); fehlt er oder ist er unbekannt: die Glut-Welle (CODE-05). */
fun breathFormStyleOf(name: String?): BreathFormStyle = BreathFormStyle.entries.firstOrNull { it.name == name } ?: BreathFormStyle.EMBER_WAVE

/** Größen der Atemfigur; der Kreis bleibt ein Kreis, nie verzerrt (Ausschnitt statt Stauchen). */
enum class BreathFormSize {
    /** Bühne 390 : 220 über die volle Breite (Raum, Atmen, Stille). */
    STAGE,

    /** Klein 5 : 4, 80 × 64 dp (Einstellung „Atemfigur“, Vorschau). */
    SMALL,

    /** Ausschnitt der Bühne, 56 × 32 dp (Mini-Leiste). */
    EXCERPT,

    /** Ausschnitt der Bühne über die volle Breite, 110 dp hoch: die ruhende Form beim Nachspüren (RN-5, RN-21). */
    BAND,
}

/**
 * Zustand der Atemfigur: [fraction] Füllstand 0…1 (`CircleFractions`, 0 = ausgeatmet), [phase] die
 * laufende Phase, [cycleProgress] die Lage im Atemzug 0…1 (Kurve mit Stift), [still] die Stille
 * (die Figur liegt). In der Phase (G8): [phaseProgress] 0…1 (Lichtpunkt des Haltens, Nachatmen), [phaseMs] vorbei
 * (Glimmen) und [ending] 0…1 in ihrer letzten Sekunde (Vorankündigung des Wechsels). [open]: offenes Halten, das auf den Tipp
 * wartet (der Lichtpunkt pendelt, statt über eine Dauer zu wandern). [inRhythm] false: Die Phase liegt außerhalb des Atemzugs
 * der Kurve mit Stift (Wim Hof nach den Atemzügen) – die Kurve zeigt dann ein Plateau auf dem Füllstand statt des Bands.
 */
@Immutable
data class BreathFormState(
    val fraction: Float,
    val phase: PhaseType? = null,
    val cycleProgress: Float = 0f,
    val still: Boolean = false,
    val phaseProgress: Float = 0f,
    val phaseMs: Long = 0L,
    val ending: Float = 0f,
    val open: Boolean = false,
    val inRhythm: Boolean = true,
)

/**
 * Atemfigur (designsystem-v3 §4, Tafel RN-Atemfigur): eine Komponente, drei Varianten ([style]),
 * drei Größen ([size]). **Nur wo geatmet wird** (KOMP-04): Raum, Ablauf in allen Zuständen,
 * Mini-Leiste, Stille, Vorschau und Einstellung „Atemfigur“ – nie in Listen (dort [RhythmLine]).
 *
 * - **Glut-Welle:** Kreisbogen um einen Mittelpunkt weit unter dem Bild; ein hebt den Bogen bis zur
 *   gestrichelten Linie „ganz voll“ (Hub nach [SessionLook.hub]), aus senkt ihn; in der Stille liegt er tief, flach und in
 *   [AtemColors.Still].
 * - **Lichtkiesel:** ein höher und runder, aus breiter und flacher; Stille legt ihn auf eine Linie.
 * - **Kurve mit Stift:** die Kurve des Musters ([rhythm]) als laufendes Band (R3): Es zieht mit
 *   [BreathFormState.cycleProgress] von rechts nach links durch einen festen Lichtpunkt; Halten ist ein Plateau
 *   (gestrichelt), das Nachatmen eine Stufe. Ohne [rhythm] zeigt sie die Glut-Welle.
 *
 * Halten und Nachatmen haben in jeder Figur eine eigene Gestalt (G8, [SessionLook.hold]): Ein Lichtpunkt wandert über die
 * Dauer des Haltens, die Figur glimmt oder nimmt die Farbe des Haltens an; das Nachatmen leuchtet am Anfang hell auf. In der
 * letzten Sekunde jeder Phase hellt sich der Rand auf (Vorankündigung, [SessionLook.announce]).
 *
 * Bewegung reduzieren ([rememberReduceMotion]): Die Figur steht – je Phase ein eigenes Bild (wohin die Phase führt: voll,
 * leer, die Stufe; Halten mit seinem Punkt in der Mitte), der Wechsel blendet über (W9). Bei der Kurve leuchtet der Abschnitt
 * der Phase. Rein zeichnend und ohne Semantik – die Phase sagt die Live-Region des Phasenworts. Für eine laufende
 * Übung gibt es die Fassung mit [PhaseAnchor]: Sie rechnet in jedem Bild selbst.
 */
@Composable
fun BreathForm(
    style: BreathFormStyle,
    state: BreathFormState,
    modifier: Modifier = Modifier,
    size: BreathFormSize = BreathFormSize.STAGE,
    rhythm: BreathRhythm? = null,
) {
    BreathFormFrame(style, state.still, size, rhythm, modifier) { state }
}

/**
 * Atemfigur, deren Zustand sich je Bild ändert ([rememberBreathLoop]): [state] wird erst beim Zeichnen gelesen – Raum, Tafel und
 * Einstellungen setzen sich dafür nicht 120-mal je Sekunde neu zusammen.
 */
@Composable
fun BreathForm(
    style: BreathFormStyle,
    state: () -> BreathFormState,
    modifier: Modifier = Modifier,
    size: BreathFormSize = BreathFormSize.STAGE,
    rhythm: BreathRhythm? = null,
) {
    // Nur die Stille liest die Komposition (selten), den Rest erst das Zeichnen.
    val still by remember(state) { derivedStateOf { state().still } }
    BreathFormFrame(style, still, size, rhythm, modifier, state)
}

/**
 * Atemfigur einer laufenden Übung (G1, Bericht zum Test am S24): Der Kern meldet je Phase nur einen
 * [anchor]; die Figur rechnet den Füllstand in jedem Bild des Bildschirms selbst ([rememberAnchoredLevel],
 * 120 Bilder je Sekunde auf dem S24) und liest ihn erst beim Zeichnen – die Oberfläche setzt sich dafür
 * nicht neu zusammen. Pause und Ende einer Phase frieren ein; der nächste Anker setzt fort, ohne Sprung.
 * Bei „Bewegung reduzieren“ steht je Phase ein eigenes Bild, der Wechsel blendet über (W9).
 */
@Composable
fun BreathForm(
    style: BreathFormStyle,
    anchor: PhaseAnchor,
    modifier: Modifier = Modifier,
    size: BreathFormSize = BreathFormSize.STAGE,
    rhythm: BreathRhythm? = null,
) {
    val look = LocalSessionLook.current
    val shown = remember(anchor, look) { anchor.copy(from = look.shown(anchor.from), to = look.shown(anchor.to)) }
    if (rememberReduceMotion()) {
        Crossfade(shown.standingFormState(), modifier, tween(AtemMotion.CalmFade), label = "formPhase") { standing ->
            BreathFormFrame(style, standing.still, size, rhythm, Modifier) { standing }
        }
    } else {
        val pose = rememberAnchoredLevel(shown)
        BreathFormFrame(style, anchor.still, size, rhythm, modifier) { pose.value }
    }
}

/**
 * Uhr des Kerns in Millisekunden, an der die Anker hängen ([PhaseAnchor.atMs]). Die Schale gibt die Uhr des
 * Ablaufs hinein; ohne sie gilt `SystemClock.elapsedRealtime` wie im Kern der App (`ElapsedRealtimeClock`).
 */
val LocalBreathClock = staticCompositionLocalOf<() -> Long> { SystemClock::elapsedRealtime }

/**
 * Testsonde der Figur (Bewegungstest): bekommt jeden gezeichneten Zustand – Füllstand und Lage im Atemzug (das Band der Kurve
 * mit Stift). Ab Werk null; nur Tests setzen sie, um zu prüfen, dass sich die Figur zwischen zwei Bildern bewegt.
 */
val LocalFormProbe = staticCompositionLocalOf<((BreathFormState) -> Unit)?> { null }

/**
 * Zustand der Figur je Bild aus [anchor] (nach dem Vorbild von [rememberBreathLoop]): Die Uhr läuft im
 * Takt des Bildschirms (`withInfiniteAnimationFrameNanos`), an die Uhr des Kerns ([LocalBreathClock]) einmal
 * je Anker angelegt. Das Ergebnis ist ein State, den erst das Zeichnen liest – kein Neuaufbau je Bild. Steht
 * die Phase (Pause, vorbei), läuft keine Uhr. Bei „Bewegung reduzieren“ steht das Bild der Phase ([standingFormState]) – wie die
 * Figur, damit Glutsaum und Figur dasselbe zeigen.
 */
@Composable
fun rememberAnchoredLevel(anchor: PhaseAnchor): State<BreathFormState> {
    val clock = LocalBreathClock.current
    val reduceMotion = rememberReduceMotion()
    if (reduceMotion) return remember(anchor) { mutableStateOf(anchor.standingFormState()) }
    val now = remember(anchor, clock) { mutableLongStateOf(clock()) }
    if (anchor.running) {
        LaunchedEffect(anchor, clock) {
            var offset: Long? = null
            do {
                val at = withInfiniteAnimationFrameNanos { frame ->
                    val ms = frame / NANOS_PER_MS
                    val shift = offset ?: (clock() - ms).also { offset = it }
                    (ms + shift).also { now.longValue = it }
                }
            } while (!anchor.settledAt(at))
        }
    }
    return remember(anchor, now) { derivedStateOf { anchor.formStateAt(now.longValue) } }
}

/** Zustand der Figur zur Zeit [nowMs] der Uhr des Kerns. */
fun PhaseAnchor.formStateAt(nowMs: Long): BreathFormState = BreathFormState(
    fraction = levelAt(this, nowMs),
    phase = type,
    cycleProgress = cycleAt(this, nowMs),
    still = still,
    phaseProgress = progressAt(nowMs),
    phaseMs = elapsedAt(nowMs),
    ending = endingAt(this, nowMs),
    open = open,
    inRhythm = inRhythm,
)

/** Gehört die Phase zum Atemzug der Kurve mit Stift? Stehende Anker und „keine Phase“ immer. */
private val PhaseAnchor.inRhythm: Boolean get() = cycleMs > 0L || type == null

/**
 * Das stehende Bild der Phase bei „Bewegung reduzieren“ (W9): wohin sie führt ([PhaseAnchor.to] – ein voll, aus leer, die
 * Stufe), die Mitte ihres Abschnitts im Atemzug, Halten mit seinem Punkt in der Mitte; keine Ankündigung.
 */
fun PhaseAnchor.standingFormState(): BreathFormState = BreathFormState(
    fraction = to,
    phase = type,
    cycleProgress = if (cycleMs > 0L) ((cycleStartMs + cycleStepMs / 2f) / cycleMs).coerceIn(0f, 1f) else 0f,
    still = still,
    phaseProgress = HALF,
    inRhythm = inRhythm,
)

private const val NANOS_PER_MS = 1_000_000L
private const val HALF = 0.5f

/**
 * Gemeinsamer Rahmen beider Fassungen: Maße, Ausblenden zum Grund, Stille; [state] wird erst beim Zeichnen
 * gelesen. Was je Größe gleich bleibt (Verläufe des Kiesels, Wege der Kurve), legt `drawWithCache` einmal an –
 * bei 120 Bildern je Sekunde entstehen keine neuen Zeichenobjekte je Bild.
 */
@Composable
private fun BreathFormFrame(
    style: BreathFormStyle,
    still: Boolean,
    size: BreathFormSize,
    rhythm: BreathRhythm?,
    modifier: Modifier = Modifier,
    state: () -> BreathFormState,
) {
    val reduceMotion = rememberReduceMotion()
    val look = LocalSessionLook.current
    val stillness by animateFloatAsState(
        targetValue = if (still) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(AtemMotion.FormSettle),
        label = "formStill",
    )
    val sized = when (size) {
        BreathFormSize.STAGE -> modifier.fillMaxWidth().aspectRatio(STAGE.w / STAGE.h)
        BreathFormSize.SMALL -> modifier.size(AtemDimens.FormSmallWidth, AtemDimens.FormSmallWidth * (SMALL.h / SMALL.w))
        BreathFormSize.EXCERPT -> modifier.size(AtemDimens.FormExcerptWidth, AtemDimens.FormExcerptHeight)
        BreathFormSize.BAND -> modifier.fillMaxWidth().height(AtemDimens.FormBandHeight)
    }
    // Auf der Bühne läuft die weiche Glut unten in den Grund aus (Tafel: Maske 60 % → transparent); mit größerem Hub später.
    val fade = size == BreathFormSize.STAGE || size == BreathFormSize.BAND
    val fadeStart = if (size == BreathFormSize.STAGE) hubShape(look.hub).fadeStart else FADE_START
    val probe = LocalFormProbe.current
    val shownRhythm = remember(rhythm, look) { rhythm?.shownBy(look) }
    Spacer(
        sized
            .clipToBounds()
            .graphicsLayer(compositingStrategy = if (fade) CompositingStrategy.Offscreen else CompositingStrategy.Auto)
            .clearAndSetSemantics {} // Abweichung A11Y-02: reine Zeichnung ohne Klick; die Phase sagt das Phasenwort
            .drawWithCache {
                val pebble = if (style == BreathFormStyle.LIGHT_PEBBLE) PebbleCache() else null
                val pen = if (style == BreathFormStyle.CURVE_PEN && shownRhythm != null) penCache(shownRhythm, edgeFade = fade) else null
                val wave = if (pebble == null && pen == null) waveStrokes(size) else null
                val fadeBrush = Brush.verticalGradient(fadeStart to Color.Black, 1f to Color.Transparent)
                onDrawBehind {
                    val now = state()
                    probe?.invoke(now)
                    val pose = Pose(now, stillness, reduceMotion, look)
                    when {
                        pebble != null -> drawPebble(pebble, pose)
                        pen != null -> drawCurvePen(pen, pose)
                        wave != null -> drawEmberWave(if (size == BreathFormSize.SMALL) SMALL else STAGE, pose, size, wave)
                    }
                    if (fade) drawRect(brush = fadeBrush, blendMode = BlendMode.DstIn)
                    // Der Lichtpunkt des Haltens liegt über dem Ausblenden: Auch beim Halten leer (tief im Bild) bleibt er zu sehen.
                    if (wave != null) drawWaveHoldDot(if (size == BreathFormSize.SMALL) SMALL else STAGE, pose, size)
                }
            },
    )
}

/** Seitenverhältnis der Bühne (Breite : Höhe, Tafel 390 × 220): Wer ihr weniger Höhe gibt, gibt ihr so viel weniger Breite. */
const val BREATH_STAGE_RATIO = 390f / 220f

/**
 * Lässt die Figur im Takt von [rhythm] atmen (Raum, Vorschau): Zustand je Bild aus der Uhr, endlos. Das Ergebnis ist ein State,
 * den erst das Zeichnen liest ([BreathForm] mit `{ loop.value }`) – die Seite setzt sich nicht je Bild neu zusammen. Bei „Bewegung
 * reduzieren“ steht sie voll, ohne Phase (kein Lichtpunkt des Haltens: es wird nichts gehalten). Ohne laufende Uhr
 * (eingefrorene Animationen im Test) bleibt der Anfang des Atemzugs.
 */
@Composable
fun rememberBreathLoop(rhythm: BreathRhythm): State<BreathFormState> {
    val reduceMotion = rememberReduceMotion()
    val look = LocalSessionLook.current
    val shown = remember(rhythm, look) { rhythm.shownBy(look) }
    val current = remember(shown, reduceMotion) { mutableStateOf(if (reduceMotion) RESTING else shown.formStateAt(0L)) }
    if (reduceMotion) return current
    LaunchedEffect(shown) {
        val start = withInfiniteAnimationFrameMillis { it }
        while (true) {
            withInfiniteAnimationFrameMillis { now -> current.value = shown.formStateAt(now - start) }
        }
    }
    return current
}

/** Stehendes Bild der Vorschau bei „Bewegung reduzieren“: voll, ohne Phase. */
private val RESTING = BreathFormState(fraction = 1f)

/** Zustand der Figur [millis] nach Beginn eines Atemzugs von [this] (läuft im Kreis), samt Lage in der Phase (G8). */
fun BreathRhythm.formStateAt(millis: Long): BreathFormState {
    val cycle = cycleMillis
    val progress = if (cycle > 0L) millis.mod(cycle).toFloat() / cycle else 0f
    // Abschnitt und Zeit darin: wie [BreathRhythm.stepAt], dazu der Rest.
    var rest = if (cycle > 0L) millis.mod(cycle) else 0L
    var step = steps.lastOrNull()
    for (s in steps) {
        if (rest < s.millis) {
            step = s
            break
        }
        rest -= s.millis
    }
    val inPhase = PhaseAnchor(step?.type, durationMs = step?.millis ?: 0L, elapsedMs = rest.coerceIn(0L, step?.millis ?: 0L))
    return BreathFormState(
        fraction = levelAt(millis),
        phase = step?.type,
        cycleProgress = progress,
        phaseProgress = inPhase.progressAt(0L),
        phaseMs = inPhase.elapsedMs,
        ending = endingAt(inPhase, 0L),
    )
}

/** Der Rhythmus, wie das Bild ihn zeigt: Zwischenstand des Seufzers nach [look] ([SessionLook.shown]). */
private fun BreathRhythm.shownBy(look: SessionLook): BreathRhythm = if (look.sighPartial == SessionLook().sighPartial) {
    this
} else {
    copy(steps = steps.map { it.copy(level = BreathLevel(look.shown(it.level.from), look.shown(it.level.to))) })
}

/** Lage der Figur in diesem Bild: Zustand, Stille 0…1, Bewegung reduziert, Aussehen ([SessionLook]). */
private class Pose(state: BreathFormState, val still: Float, val reduceMotion: Boolean, val look: SessionLook) {
    val fraction = state.fraction.coerceIn(0f, 1f)
    val progress = state.cycleProgress
    val phaseProgress = state.phaseProgress.coerceIn(0f, 1f)

    /** Halten (nicht in der Stille): 1 hält, 0 nicht. */
    val hold = if (state.phase == PhaseType.HOLD_FULL || state.phase == PhaseType.HOLD_EMPTY) 1f - still else 0f

    /** Glimmen 0…1, langsam auf und ab; bei reduzierter Bewegung steht es halb. */
    val glow = if (reduceMotion) HALF else (HALF - HALF * cos(2.0 * PI * state.phaseMs / GLOW_PERIOD_MS).toFloat())

    /** Wie hell der Rand gerade über der Grundfarbe leuchtet: Nachatmen am Anfang, Vorankündigung am Ende, Glimmen beim Halten. */
    val accent = maxOf(
        if (state.phase == PhaseType.INHALE_TOP_UP) (1f - phaseProgress) * AtemAlpha.FormAccent else 0f,
        if (look.announce) state.ending * AtemAlpha.FormAnnounce else 0f,
        if (look.hold == HoldShape.GLOW) hold * glow * AtemAlpha.FormHoldGlow else 0f,
    ) * (1f - still)

    /** Farbe des Haltens 0…1 (Gestalt „Farbe“). */
    val holdColor = if (look.hold == HoldShape.COLOR) hold else 0f

    /** Lichtpunkt des Haltens sichtbar 0…1 (Gestalt „Lichtpunkt“). */
    val holdDot = if (look.hold == HoldShape.LIGHT_DOT) hold else 0f

    /**
     * Weg des Lichtpunkts 0…1: über die Dauer des Haltens; im offenen Halten (keine Dauer) pendelt er ruhig hin und her, damit
     * auch das längste Halten nicht wie „hängt“ dasteht. Bei reduzierter Bewegung steht er in der Mitte.
     */
    val dotTrack = when {
        reduceMotion -> HALF
        state.open -> HALF - HALF * cos(2.0 * PI * state.phaseMs / OPEN_DOT_PERIOD_MS).toFloat()
        else -> phaseProgress
    }

    /** Außerhalb des Atemzugs der Kurve mit Stift (Wim Hof nach den Atemzügen). */
    val inRhythm = state.inRhythm
}

/** Glimmen beim Halten: ein Auf und Ab in dieser Zeit. */
private const val GLOW_PERIOD_MS = 2_400.0

/** Offenes Halten: Der Lichtpunkt läuft in dieser Zeit einmal hin und zurück (etwa 40 dp je Sekunde auf der Bühne). */
private const val OPEN_DOT_PERIOD_MS = 12_000.0

/** Geometrie der Glut-Welle im Raster der Tafel: Bild [w] × [h], Mittelpunkt, Radius „ganz voll“, Senkung in der Stille. */
private class WaveGeometry(val w: Float, val h: Float, val cx: Float, val cy: Float, val radius: Float, val stillDrop: Float)

// Bühne: viewBox 390 × 220, Kreis r 100 × 4,2 um (195, 464); Stille translate(0 92) scale(1.6) im Kreismaß.
private val STAGE = WaveGeometry(390f, 220f, 195f, 464f, 420f, 92f * 4.2f)

// Klein: viewBox 200 × 160, Kreis r 100 × 2 um (100, 236); Stille translate(0 102) scale(1.6).
private val SMALL = WaveGeometry(200f, 160f, 100f, 236f, 200f, 102f * 2f)

private const val FADE_START = 0.6f

/**
 * Hub der Glut-Welle auf der Bühne (Raster 390 × 220): Scheitel bei „ganz voll“ [fullTop] und bei „leer“ [emptyTop], Beginn
 * des Ausblendens [fadeStart] (Anteil der Höhe). Klein ist der Hub bis 2.12 (Maßstab 0,78 → 1, 92 von 220).
 */
private class HubShape(val fullTop: Float, val emptyTop: Float, val fadeStart: Float)

private val HUB_SMALL = HubShape(fullTop = 44f, emptyTop = 464f - 420f * 0.78f, fadeStart = FADE_START)
private val HUB_MEDIUM = HubShape(fullTop = 32f, emptyTop = 160f, fadeStart = 0.7f)
private val HUB_LARGE = HubShape(fullTop = 22f, emptyTop = 184f, fadeStart = 0.8f)

private fun hubShape(hub: BreathHub): HubShape = when (hub) {
    BreathHub.SMALL -> HUB_SMALL
    BreathHub.MEDIUM -> HUB_MEDIUM
    BreathHub.LARGE -> HUB_LARGE
}

// Band (Ende): Ausschnitt der Bühne ab y 136, 110 hoch (Tafeln RN-5, RN-45b).
private const val BAND_VIEW_TOP = 136f
private const val BAND_VIEW_H = 110f
private const val WAVE_EMPTY = 0.78f
private const val WAVE_STILL_SCALE = 1.6f
private const val HALO_SCALE = 1.06f

/** Lichtpunkt des Haltens auf der Welle: von hier bis [DOT_TO] der Breite, Kern und Schein im Raster der Tafel. */
private const val DOT_FROM = 0.15f
private const val DOT_TO = 0.85f
private const val WAVE_DOT = 6f
private const val WAVE_DOT_HALO = 15f

/**
 * Striche und Verläufe der Glut-Welle, je Größe einmal angelegt (W10): Linie „ganz voll“ gestrichelt, Rand, heller Rand
 * (Nachatmen, Ankündigung); Schein und Füllung als Verlauf im Einheitskreis ([UNIT_RADIUS]), je Bild nur verschoben und skaliert.
 */
private class WaveStrokes(val fullLine: Stroke, val rim: Stroke, val accent: Stroke, val halo: Brush, val fill: Brush)

/** Radius, in dem die Verläufe der Glut-Welle einmal angelegt werden; gezeichnet wird mit Maßstab. */
private const val UNIT_RADIUS = 1_000f

private fun CacheDrawScope.waveStrokes(size: BreathFormSize): WaveStrokes {
    val rim = (if (size == BreathFormSize.STAGE) AtemDimens.FormRimStage else AtemDimens.FormRimSmall).toPx()
    return WaveStrokes(
        fullLine = Stroke(
            width = AtemDimens.FormFullLineStroke.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.FormDashOn.toPx(), AtemDimens.FormDashOff.toPx())),
        ),
        rim = Stroke(rim),
        accent = Stroke(rim * ACCENT_WIDTH),
        halo = Brush.radialGradient(
            HALO_IN to AtemColors.Ember.copy(alpha = 0f),
            HALO_PEAK to AtemColors.Ember.copy(alpha = AtemAlpha.FormHalo),
            1f to AtemColors.Ember.copy(alpha = 0f),
            center = Offset.Zero,
            radius = UNIT_RADIUS,
        ),
        // Volle Deckung; die Stille nimmt sie über `alpha` zurück (die Stopps skalieren gleich).
        fill = Brush.radialGradient(
            FILL_IN to AtemColors.Ember.copy(alpha = 0f),
            FILL_MID to AtemColors.Ember.copy(alpha = AtemAlpha.FormFillMid),
            1f to AtemColors.Ember.copy(alpha = AtemAlpha.FormFillRim),
            center = Offset.Zero,
            radius = UNIT_RADIUS,
        ),
    )
}

/** Ein Kreis mit dem Verlauf [brush] aus dem Einheitskreis ([UNIT_RADIUS]) um [center] mit [radius]. */
private fun DrawScope.drawUnitCircle(brush: Brush, center: Offset, radius: Float, alpha: Float = 1f) {
    if (radius <= 0f) return
    withTransform({
        translate(center.x, center.y)
        scale(radius / UNIT_RADIUS, radius / UNIT_RADIUS, pivot = Offset.Zero)
    }) {
        drawCircle(brush, radius = UNIT_RADIUS, center = Offset.Zero, alpha = alpha)
    }
}

/** Der helle Rand ist so viel breiter als der Rand. */
private const val ACCENT_WIDTH = 2.5f

/** Lage der Welle in diesem Bild: Maßstab des Rasters, Mittelpunkt und Radius des Bogens, Mittelpunkt „ganz voll“ (Pixel). */
private class WaveFrame(val k: Float, val offX: Float, val center: Offset, val radius: Float, val fullCenter: Offset, val fullRadius: Float)

private fun DrawScope.waveFrame(geo: WaveGeometry, pose: Pose, size: BreathFormSize): WaveFrame {
    // Ausschnitt: so groß, dass das Bild gefüllt ist, oben bündig (xMidYMin slice) – nie gestaucht. Das
    // Band zeigt wie die Tafeln des Endes (RN-5, RN-45b `viewBox="0 136 390 110"`) den unteren Teil der
    // Bühne, wo die ruhende Form („aus“, Stille) liegt.
    val slice = size == BreathFormSize.EXCERPT || size == BreathFormSize.BAND
    val band = size == BreathFormSize.BAND
    val viewH = if (band) BAND_VIEW_H else geo.h
    val top = if (band) BAND_VIEW_TOP else 0f
    val k = if (slice) maxOf(this.size.width / geo.w, this.size.height / viewH) else this.size.width / geo.w
    val offX = (this.size.width - geo.w * k) / 2
    // Hub (R1): Auf der Bühne und in der Mini-Leiste nach [SessionLook.hub]; das Band des Endes und die kleine Figur wie gehabt.
    val hub = if (geo === STAGE && !band) hubShape(pose.look.hub) else null
    val cy = hub?.let { it.fullTop + geo.radius } ?: geo.cy
    val empty = hub?.let { (cy - it.emptyTop) / geo.radius } ?: WAVE_EMPTY
    val scale = lerp(empty, 1f, pose.fraction)
    return WaveFrame(
        k = k,
        offX = offX,
        center = Offset(offX + geo.cx * k, (lerp(cy, geo.cy + geo.stillDrop, pose.still) - top) * k),
        radius = lerp(geo.radius * scale, geo.radius * WAVE_STILL_SCALE, pose.still) * k,
        fullCenter = Offset(offX + geo.cx * k, (cy - top) * k),
        fullRadius = geo.radius * k,
    )
}

private fun DrawScope.drawEmberWave(geo: WaveGeometry, pose: Pose, size: BreathFormSize, strokes: WaveStrokes) {
    val f = waveFrame(geo, pose, size)
    val center = f.center
    val radius = f.radius
    // „Ganz voll“: gestrichelter Kreis am Ort des vollen Bogens; beim Halten in der Farbe des Haltens. In der Stille gibt es kein
    // „voll“: Die Linie blendet mit dem Hinlegen aus (UX-Prüfung 2026-12-02, Befund 12 – sie schnitt die liegende Form).
    drawCircle(
        color = lerp(AtemColors.Ember, AtemColors.FigureHold, pose.holdColor).copy(alpha = AtemAlpha.FormFullLine * (1f - pose.still)),
        radius = f.fullRadius,
        center = f.fullCenter,
        style = strokes.fullLine,
    )
    drawUnitCircle(strokes.halo, center, radius * HALO_SCALE)
    drawUnitCircle(strokes.fill, center, radius, alpha = lerp(1f, AtemAlpha.FormStillFill, pose.still))
    val rim = lerp(lerp(AtemColors.Ember, AtemColors.FigureHold, pose.holdColor), AtemColors.Still, pose.still)
    drawCircle(color = rim, radius = radius, center = center, style = strokes.rim)
    // Nachatmen, Vorankündigung, Glimmen: ein heller, breiterer Rand darüber.
    if (pose.accent > 0f) drawCircle(color = AtemColors.FigureLight, radius = radius, center = center, style = strokes.accent, alpha = pose.accent)
}

/**
 * Halten als Lichtpunkt (G8): Der Punkt wandert in der Dauer des Haltens auf dem Bogen von links nach rechts – seine Laufzeit
 * ist die Haltezeit; bei reduzierter Bewegung steht er in der Mitte.
 */
private fun DrawScope.drawWaveHoldDot(geo: WaveGeometry, pose: Pose, size: BreathFormSize) {
    if (pose.holdDot <= 0f) return
    val f = waveFrame(geo, pose, size)
    val x = this.size.width * lerp(DOT_FROM, DOT_TO, pose.dotTrack)
    val dx = x - f.center.x
    if (dx * dx >= f.radius * f.radius) return
    val at = Offset(x, f.center.y - sqrt(f.radius * f.radius - dx * dx))
    drawCircle(AtemColors.Ember, radius = WAVE_DOT_HALO * f.k, center = at, alpha = AtemAlpha.CurveDotHalo * pose.holdDot)
    drawCircle(AtemColors.FigureLight, radius = WAVE_DOT * f.k, center = at, alpha = pose.holdDot)
}

// Verlauf der Glut-Welle relativ zum Radius (RN-NOTIZEN, Gradienten rnA und rnAh).
private const val FILL_IN = 0.72f
private const val FILL_MID = 0.9f
private const val HALO_IN = 0.93f
private const val HALO_PEAK = 0.944f

// Lichtkiesel im Raster 200 × 160, Mitte (100, 80): Schein, mittlerer Kiesel (−8°), Kern (6°).
private val PEBBLE_HALO by lazy { pathOf("M87 0C87 35 52 58 -8 58C-48 58 -80 28 -80 -5C-80 -39 -51 -64 8 -64C52 -64 87 -35 87 0Z") }
private val PEBBLE_MANTLE by lazy { pathOf("M62 3C62 34 36 54 -9 54C-38 54 -61 27 -61 -1C-61 -23 -40 -41 3 -41C36 -41 62 -21 62 3Z") }
private val PEBBLE_CORE by lazy { pathOf("M45 -4C45 13 29 25 0 25C-17 25 -31 10 -31 -6C-31 -23 -18 -36 8 -36C29 -36 45 -21 45 -4Z") }

private const val SMALL_W = 200f
private const val SMALL_H = 160f

// Haltungen des Kiesels (scale x, y): aus, ein (voll), Stille. Der Hub verstärkt den Weg zwischen aus und ein.
private const val PEBBLE_OUT_X = 1.15f
private const val PEBBLE_OUT_Y = 0.8f
private const val PEBBLE_IN_X = 0.96f
private const val PEBBLE_IN_Y = 1.06f
private const val PEBBLE_STILL_X = 1.3f
private const val PEBBLE_STILL_Y = 0.28f
private const val PEBBLE_MANTLE_TURN = -8f
private const val PEBBLE_CORE_TURN = 6f
private const val PEBBLE_LINE_Y = 17f
private const val PEBBLE_LINE_HALF = 96f
private const val PEBBLE_LINE_STROKE = 1.5f
private const val PEBBLE_DOT = 5f
private const val PEBBLE_DOT_HALO = 12f

/** So stark ändert der Kiesel seine Gestalt je Hub (1 = bis 2.12). */
private fun pebbleAmplitude(hub: BreathHub): Float = when (hub) {
    BreathHub.SMALL -> 1f
    BreathHub.MEDIUM -> 1.3f
    BreathHub.LARGE -> 1.6f
}

private fun pathOf(d: String): Path = PathParser().parsePathString(d).toPath()

/** [point] um den Ursprung um [degrees] gedreht (wie `rotate` im Zeichnen). */
private fun rotated(point: Offset, degrees: Float): Offset {
    val rad = degrees * PI.toFloat() / 180f
    val c = cos(rad)
    val s = sin(rad)
    return Offset(point.x * c - point.y * s, point.x * s + point.y * c)
}

/** Fit des Rasters 200 × 160 ins Bild (ganz sichtbar, mittig): Maßstab und linke obere Ecke. */
private fun DrawScope.smallFit(): Pair<Float, Offset> {
    val k = minOf(size.width / SMALL_W, size.height / SMALL_H)
    return k to Offset((size.width - SMALL_W * k) / 2, (size.height - SMALL_H * k) / 2)
}

/** Verläufe des Kiesels in den Maßen seiner Umrisse und der Weg des Lichtpunkts: hängen nicht vom Atem ab, also einmal je Figur. */
private class PebbleCache {
    val halo = radial(PEBBLE_HALO.getBounds(), 0.5f, 0.5f, 0.5f, HALO_STOPS)
    val mantle = radial(PEBBLE_MANTLE.getBounds(), 0.44f, 0.4f, 0.62f, MANTLE_STOPS)
    val core = radial(PEBBLE_CORE.getBounds(), 0.4f, 0.34f, 0.7f, CORE_STOPS)
    val pivot = PEBBLE_HALO.getBounds().center
    val rimMeasure = PathMeasure().apply { setPath(PEBBLE_MANTLE, false) }
    val rimLength = rimMeasure.length
}

private fun DrawScope.drawPebble(cache: PebbleCache, pose: Pose) {
    val (k, origin) = smallFit()
    val amp = pebbleAmplitude(pose.look.hub)
    val breathX = 1f + (lerp(PEBBLE_OUT_X, PEBBLE_IN_X, pose.fraction) - 1f) * amp
    val breathY = 1f + (lerp(PEBBLE_OUT_Y, PEBBLE_IN_Y, pose.fraction) - 1f) * amp
    val sx = lerp(breathX, PEBBLE_STILL_X, pose.still)
    val sy = lerp(breathY, PEBBLE_STILL_Y, pose.still)
    // Nur beim Übergang in die Stille (selten) entsteht ein Filter je Bild.
    val filter = if (pose.still > 0f) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(lerp(1f, AtemAlpha.StillSaturation, pose.still)) })
    } else {
        null
    }
    withTransform({
        translate(origin.x + SMALL_W / 2 * k, origin.y + SMALL_H / 2 * k)
        scale(k, k, pivot = Offset.Zero)
        scale(sx, sy, pivot = cache.pivot)
    }) {
        drawPath(PEBBLE_HALO, cache.halo, colorFilter = filter)
        rotate(PEBBLE_MANTLE_TURN, pivot = Offset.Zero) {
            drawPath(PEBBLE_MANTLE, cache.mantle, alpha = AtemAlpha.PebbleMantle, colorFilter = filter)
            // Halten in Farbe: der mittlere Kiesel nimmt das Gold des Haltens an.
            if (pose.holdColor > 0f) drawPath(PEBBLE_MANTLE, AtemColors.FigureHold, alpha = AtemAlpha.FormHoldGlow * pose.holdColor)
        }
        rotate(PEBBLE_CORE_TURN, pivot = Offset.Zero) {
            drawPath(PEBBLE_CORE, cache.core, colorFilter = filter)
            // Nachatmen, Vorankündigung, Glimmen: Der Kern leuchtet hell auf.
            if (pose.accent > 0f) drawPath(PEBBLE_CORE, AtemColors.FigureLight, alpha = pose.accent)
        }
    }
    // Halten als Lichtpunkt: Er umrundet den mittleren Kiesel einmal in der Dauer des Haltens. Der Ort folgt der Gestalt des
    // Kiesels, der Punkt selbst wird außerhalb des Maßstabs gezeichnet – sonst wäre er eine liegende Ellipse.
    if (pose.holdDot > 0f) {
        val rim = cache.rimMeasure.getPosition(cache.rimLength * pose.dotTrack)
        val turned = rotated(rim, PEBBLE_MANTLE_TURN)
        val scaled = Offset(cache.pivot.x + (turned.x - cache.pivot.x) * sx, cache.pivot.y + (turned.y - cache.pivot.y) * sy)
        val at = Offset(origin.x + SMALL_W / 2 * k + scaled.x * k, origin.y + SMALL_H / 2 * k + scaled.y * k)
        drawCircle(AtemColors.Ember, radius = PEBBLE_DOT_HALO * k, center = at, alpha = AtemAlpha.CurveDotHalo * pose.holdDot)
        drawCircle(AtemColors.FigureLight, radius = PEBBLE_DOT * k, center = at, alpha = pose.holdDot)
    }
    if (pose.still > 0f) {
        val y = origin.y + (SMALL_H / 2 + PEBBLE_LINE_Y) * k
        val cx = origin.x + SMALL_W / 2 * k
        drawLine(
            color = AtemColors.Text3,
            start = Offset(cx - PEBBLE_LINE_HALF * k, y),
            end = Offset(cx + PEBBLE_LINE_HALF * k, y),
            strokeWidth = PEBBLE_LINE_STROKE * k,
            cap = StrokeCap.Round,
            alpha = pose.still,
        )
    }
}

private val HALO_STOPS by lazy {
    arrayOf(
        0f to AtemColors.Ember.copy(alpha = AtemAlpha.PebbleHaloInner),
        0.7f to AtemColors.Ember.copy(alpha = AtemAlpha.PebbleHaloMid),
        1f to AtemColors.Ember.copy(alpha = 0f),
    )
}
private val MANTLE_STOPS by lazy { arrayOf(0f to AtemColors.Ember, 0.55f to AtemColors.FigureMantleMid, 1f to AtemColors.FigureMantleEdge) }
private val CORE_STOPS by lazy { arrayOf(0f to AtemColors.FigureLight, 0.5f to AtemColors.FigureCoreMid, 1f to AtemColors.FigureCoreEdge) }

/** Radialer Verlauf in den Maßen eines Umrisses (SVG `objectBoundingBox`, Radius über die mittlere Kante). */
private fun radial(bounds: Rect, cx: Float, cy: Float, r: Float, stops: Array<Pair<Float, Color>>): Brush = Brush.radialGradient(
    *stops,
    center = Offset(bounds.left + bounds.width * cx, bounds.top + bounds.height * cy),
    radius = r * (bounds.width + bounds.height) / 2,
)

// Kurve mit Stift im Raster 200 × 160: voll oben 40, leer unten 120, Grundlinie 134; ein Atemzug ist 160 breit (x 20…180).
private const val PEN_LEFT = 20f
private const val PEN_RIGHT = 180f
private const val PEN_FULL = 40f
private const val PEN_EMPTY = 120f
private const val PEN_BASE = 134f
private const val PEN_STILL_Y = 100f
private const val PEN_STROKE = 3f
private const val PEN_BASE_STROKE = 1.5f
private const val PEN_DOT_HALO = 12f
private const val PEN_DOT = 6f

/** So viel größer wird der Schein des Lichtpunkts beim Nachatmen und in der letzten Sekunde einer Phase. */
private const val PEN_DOT_SWELL = 1.2f

/** Der feste Lichtpunkt steht bei diesem Anteil der Breite: links das Gewesene, rechts der Weg voraus (R3). */
private const val PEN_DOT_AT = 0.35f

/** So viel der Breite blendet das Band an jedem Rand aus (nur auf der Bühne und im Band, die eine eigene Ebene haben). */
private const val PEN_EDGE = 0.12f

/** Punkte je Ein- oder Ausatmen: Das Band folgt der Kurve der Phase ([BreathEase]), auf der auch der Lichtpunkt läuft. */
private const val PEN_SAMPLES = 24

/** Ein Abschnitt des Bands: Weg eines Atemzugs ab x 0, Lage im Atemzug [start] … [end] (ms), gestrichelt bei Halten. */
private class PenSegment(val path: Path, val start: Long, val end: Long, val hold: Boolean)

/**
 * Was das laufende Band je Größe und Rhythmus braucht (einmal angelegt, W10): Abschnitte eines Atemzugs, [cycleW] Pixel je
 * Atemzug, der feste Lichtpunkt bei [dotX], die Breite [left] … [right], Striche und das Ausblenden an den Rändern ([edge]).
 */
private class PenCache(
    val k: Float,
    val origin: Offset,
    val rhythm: BreathRhythm,
    val cycleMs: Float,
    val cycleW: Float,
    val dotX: Float,
    val left: Float,
    val right: Float,
    val segments: List<PenSegment>,
    val solid: Stroke,
    val dashed: Stroke,
    val edge: Brush?,
)

private fun CacheDrawScope.penCache(rhythm: BreathRhythm, edgeFade: Boolean): PenCache {
    val k = minOf(size.width / SMALL_W, size.height / SMALL_H)
    val origin = Offset((size.width - SMALL_W * k) / 2, (size.height - SMALL_H * k) / 2)
    val cycle = rhythm.cycleMillis.coerceAtLeast(1L).toFloat()
    val cycleW = (PEN_RIGHT - PEN_LEFT) * k
    fun y(level: Float) = origin.y + lerp(PEN_EMPTY, PEN_FULL, level) * k
    var t = 0L
    val segments = rhythm.steps.map { step ->
        val start = t
        t += step.millis
        val x0 = cycleW * start / cycle
        val x1 = cycleW * t / cycle
        val path = Path().apply {
            moveTo(x0, y(step.level.from))
            if (step.hold || step.level.from == step.level.to) {
                // Halten ist ein Plateau.
                lineTo(x1, y(step.level.to))
            } else {
                // Ein, aus, nach: entlang der Kurve der Phase – das Nachatmen steigt schnell an (eine Stufe).
                val ease = BreathEase.of(step.type)
                for (i in 1..PEN_SAMPLES) {
                    val f = i.toFloat() / PEN_SAMPLES
                    lineTo(x0 + (x1 - x0) * f, y(lerp(step.level.from, step.level.to, ease.at(f))))
                }
            }
        }
        PenSegment(path, start, t, step.hold)
    }
    val stroke = PEN_STROKE * k
    val dash = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.FormDashOn.toPx(), AtemDimens.FormDashOff.toPx()))
    val edge = if (edgeFade) {
        Brush.horizontalGradient(0f to Color.Transparent, PEN_EDGE to Color.Black, 1f - PEN_EDGE to Color.Black, 1f to Color.Transparent)
    } else {
        null
    }
    return PenCache(
        k = k,
        origin = origin,
        rhythm = rhythm,
        cycleMs = cycle,
        cycleW = cycleW,
        dotX = size.width * PEN_DOT_AT,
        left = 0f,
        right = size.width,
        segments = segments,
        solid = Stroke(stroke, cap = StrokeCap.Round),
        dashed = Stroke(stroke, cap = StrokeCap.Round, pathEffect = dash),
        edge = edge,
    )
}

/**
 * Wo der Atemzug beginnt, in dem der Lichtpunkt gerade steht (R3): Das Band läuft von rechts nach links durch den festen Punkt
 * bei [dotX]; nach [progress] des Atemzugs (0…1) ist es um diesen Anteil von [cycleW] weitergezogen. Bei reduzierter Bewegung
 * ([standing]) steht es: Der Atemzug beginnt am Punkt, die Lage markiert der Punkt auf dem Band.
 */
internal fun penCycleStart(dotX: Float, cycleW: Float, progress: Float, standing: Boolean): Float = if (standing) dotX else dotX - progress.coerceIn(0f, 1f) * cycleW

/**
 * Kurve mit Stift als laufendes Band (R3 „Der Weg voraus“, Entscheidung 2026-12-02): Der Rhythmus der laufenden Übung zieht
 * ohne Zahlen von rechts nach links durch einen festen Lichtpunkt – rechts sieht man den kommenden Atem, links leuchtet das
 * Gewesene. Halten ist ein Plateau, das Nachatmen eine Stufe. Bei „Bewegung reduzieren“ steht das Band, der Abschnitt der Phase
 * leuchtet, der Punkt steht in seiner Mitte.
 */
private fun DrawScope.drawCurvePen(pen: PenCache, pose: Pose) {
    val k = pen.k
    val curve = 1f - pose.still
    if (!pose.inRhythm) {
        drawPenPlateau(pen, pose, curve)
        return
    }
    val t = pose.progress.coerceIn(0f, 1f) * pen.cycleMs
    val start = penCycleStart(pen.dotX, pen.cycleW, pose.progress, pose.reduceMotion)
    // Halten in Farbe: die Plateaus im Gold des Haltens.
    val holdTint = if (pose.look.hold == HoldShape.COLOR) AtemColors.FigureHold else AtemColors.Ember
    val base = pen.origin.y + PEN_BASE * k
    drawLine(AtemColors.Line, Offset(pen.left, base), Offset(pen.right, base), PEN_BASE_STROKE * k)
    if (curve > 0f) {
        // Die ganze Breite mit Atemzügen füllen: der laufende, die davor und die danach.
        val before = ceil((start - pen.left) / pen.cycleW).toInt()
        fun band(alpha: Float, only: PenSegment? = null) {
            var i = 0
            while (start + (i - before) * pen.cycleW < pen.right) {
                // Nur einen Abschnitt: den im laufenden Atemzug (Index [before]).
                if (only == null || i == before) {
                    translate(left = start + (i - before) * pen.cycleW) {
                        pen.segments.forEach { seg ->
                            if (only == null || seg === only) {
                                drawPath(seg.path, if (seg.hold) holdTint else AtemColors.Ember, alpha = alpha, style = if (seg.hold) pen.dashed else pen.solid)
                            }
                        }
                    }
                }
                i++
            }
        }
        band(AtemAlpha.CurveTrack * curve)
        if (pose.reduceMotion) {
            // Steht: Der Abschnitt der Phase leuchtet.
            pen.segments.firstOrNull { t >= it.start && t < it.end }?.let { band(curve, only = it) }
        } else {
            // Läuft: Was den Punkt schon passiert hat, leuchtet.
            clipRect(left = pen.left, right = pen.dotX) { band(curve) }
        }
        pen.edge?.let { drawRect(it, topLeft = Offset(pen.left, 0f), size = Size(pen.right - pen.left, size.height), blendMode = BlendMode.DstIn) }
        // Der Lichtpunkt steht auf dem Band, wo es den Punkt gerade kreuzt; reduziert in der Mitte der Phase.
        val dotX = if (pose.reduceMotion) start + pen.cycleW * t / pen.cycleMs else pen.dotX
        val dotY = pen.origin.y + lerp(PEN_EMPTY, PEN_FULL, pen.rhythm.levelAt(t.toLong())) * k
        // Der Schein wächst beim Nachatmen, in der letzten Sekunde und im Glimmen des Haltens (G8).
        drawPenDot(Offset(dotX, dotY), k * (1f + PEN_DOT_SWELL * pose.accent), k, AtemColors.Ember, curve)
    }
    if (pose.still > 0f) {
        fun p(x: Float, y: Float) = Offset(pen.origin.x + x * k, pen.origin.y + y * k)
        drawLine(AtemColors.Still, p(PEN_LEFT, PEN_STILL_Y), p(PEN_RIGHT, PEN_STILL_Y), PEN_STROKE * k, cap = StrokeCap.Round, alpha = pose.still)
        drawPenDot(p((PEN_LEFT + PEN_RIGHT) / 2, PEN_STILL_Y), k, k, AtemColors.Still, pose.still)
    }
}

/**
 * Kurve mit Stift außerhalb des Atemzugs (Wim Hof nach den Atemzügen: Halten bis zum Atemreiz, Erholungsatem, Halten): ein
 * Plateau auf dem Füllstand der Phase durch den festen Lichtpunkt, statt eines Bands, das nicht zur Phase passt. Halten ist
 * gestrichelt; beim Erholungsatem steigt der Punkt mit dem Plateau.
 */
private fun DrawScope.drawPenPlateau(pen: PenCache, pose: Pose, curve: Float) {
    val k = pen.k
    val base = pen.origin.y + PEN_BASE * k
    drawLine(AtemColors.Line, Offset(pen.left, base), Offset(pen.right, base), PEN_BASE_STROKE * k)
    if (curve <= 0f) return
    val y = pen.origin.y + lerp(PEN_EMPTY, PEN_FULL, pose.fraction) * k
    val holding = pose.hold > 0f
    val tint = if (holding && pose.look.hold == HoldShape.COLOR) AtemColors.FigureHold else AtemColors.Ember
    val stroke = if (holding) pen.dashed else pen.solid
    fun plateau(alpha: Float) = drawLine(tint, Offset(pen.left, y), Offset(pen.right, y), stroke.width, StrokeCap.Round, stroke.pathEffect, alpha)
    plateau(AtemAlpha.CurveTrack * curve)
    clipRect(left = pen.left, right = pen.dotX) { plateau(curve) }
    pen.edge?.let { drawRect(it, topLeft = Offset(pen.left, 0f), size = Size(pen.right - pen.left, size.height), blendMode = BlendMode.DstIn) }
    drawPenDot(Offset(pen.dotX, y), k * (1f + PEN_DOT_SWELL * pose.accent), k, AtemColors.Ember, curve)
}

private fun DrawScope.drawPenDot(at: Offset, haloK: Float, k: Float, glow: Color, alpha: Float) {
    drawCircle(glow, radius = PEN_DOT_HALO * haloK, center = at, alpha = AtemAlpha.CurveDotHalo * alpha)
    drawCircle(AtemColors.FigureLight, radius = PEN_DOT * k, center = at, alpha = alpha)
}
