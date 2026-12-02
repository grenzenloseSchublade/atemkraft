package app.atemkraft.ui.components.v3

import android.os.SystemClock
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.util.lerp
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.cycleAt
import app.atemkraft.domain.levelAt
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion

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
 * (die Figur liegt tief und fast flach).
 */
@Immutable
data class BreathFormState(
    val fraction: Float,
    val phase: PhaseType? = null,
    val cycleProgress: Float = 0f,
    val still: Boolean = false,
)

/**
 * Atemfigur (designsystem-v3 §4, Tafel RN-Atemfigur): eine Komponente, drei Varianten ([style]),
 * drei Größen ([size]). **Nur wo geatmet wird** (KOMP-04): Raum, Ablauf in allen Zuständen,
 * Mini-Leiste, Stille, Vorschau und Einstellung „Atemfigur“ – nie in Listen (dort [RhythmLine]).
 *
 * - **Glut-Welle:** Kreisbogen um einen Mittelpunkt weit unter dem Bild; ein hebt den Bogen bis zur
 *   gestrichelten Linie „ganz voll“ (Maßstab 0,78 → 1 aus [BreathFormState.fraction]), aus senkt ihn;
 *   in der Stille liegt er tief, flach und in [AtemColors.Still].
 * - **Lichtkiesel:** ein höher und runder, aus breiter und flacher; Stille legt ihn auf eine Linie.
 * - **Kurve mit Stift:** die Kurve des Musters ([rhythm]), der Lichtpunkt folgt
 *   [BreathFormState.cycleProgress]; Halten gestrichelt. Ohne [rhythm] zeigt sie die Glut-Welle.
 *
 * Bewegung reduzieren ([rememberReduceMotion]): Die Figur steht (Bogen oben, Kiesel ruhig, bei der
 * Kurve leuchtet der Abschnitt der Phase, der Punkt springt); die Phase sagt das Phasenwort daneben.
 * Rein zeichnend und ohne Semantik – die Phase sagt die Live-Region des Phasenworts. Für eine laufende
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
 * Atemfigur einer laufenden Übung (G1, Bericht zum Test am S24): Der Kern meldet je Phase nur einen
 * [anchor]; die Figur rechnet den Füllstand in jedem Bild des Bildschirms selbst ([rememberAnchoredLevel],
 * 120 Bilder je Sekunde auf dem S24) und liest ihn erst beim Zeichnen – die Oberfläche setzt sich dafür
 * nicht neu zusammen. Pause und Ende einer Phase frieren ein; der nächste Anker setzt fort, ohne Sprung.
 */
@Composable
fun BreathForm(
    style: BreathFormStyle,
    anchor: PhaseAnchor,
    modifier: Modifier = Modifier,
    size: BreathFormSize = BreathFormSize.STAGE,
    rhythm: BreathRhythm? = null,
) {
    val pose = rememberAnchoredLevel(anchor)
    BreathFormFrame(style, anchor.still, size, rhythm, modifier) { pose.value }
}

/**
 * Uhr des Kerns in Millisekunden, an der die Anker hängen ([PhaseAnchor.atMs]). Die Schale gibt die Uhr des
 * Ablaufs hinein; ohne sie gilt `SystemClock.elapsedRealtime` wie im Kern der App (`ElapsedRealtimeClock`).
 */
val LocalBreathClock = staticCompositionLocalOf<() -> Long> { SystemClock::elapsedRealtime }

/**
 * Testsonde der Figur (Bewegungstest): bekommt jeden gezeichneten Füllstand. Ab Werk null; nur Tests
 * setzen sie, um zu prüfen, dass sich die Figur zwischen zwei Bildern bewegt.
 */
val LocalFormProbe = staticCompositionLocalOf<((Float) -> Unit)?> { null }

/**
 * Zustand der Figur je Bild aus [anchor] (nach dem Vorbild von [rememberBreathLoop]): Die Uhr läuft im
 * Takt des Bildschirms (`withInfiniteAnimationFrameNanos`), an die Uhr des Kerns ([LocalBreathClock]) einmal
 * je Anker angelegt. Das Ergebnis ist ein State, den erst das Zeichnen liest – kein Neuaufbau je Bild. Steht
 * die Phase (Pause, offen, vorbei) oder ist Bewegung reduziert, läuft keine Uhr.
 */
@Composable
fun rememberAnchoredLevel(anchor: PhaseAnchor): State<BreathFormState> {
    val clock = LocalBreathClock.current
    val reduceMotion = rememberReduceMotion()
    val now = remember(anchor, clock) { mutableLongStateOf(clock()) }
    if (anchor.running && !reduceMotion) {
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
fun PhaseAnchor.formStateAt(nowMs: Long): BreathFormState = BreathFormState(fraction = levelAt(this, nowMs), phase = type, cycleProgress = cycleAt(this, nowMs), still = still)

private const val NANOS_PER_MS = 1_000_000L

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
    // Auf der Bühne läuft die weiche Glut unten in den Grund aus (Tafel: Maske 60 % → transparent).
    val fade = size == BreathFormSize.STAGE || size == BreathFormSize.BAND
    val probe = LocalFormProbe.current
    Spacer(
        sized
            .clipToBounds()
            .graphicsLayer(compositingStrategy = if (fade) CompositingStrategy.Offscreen else CompositingStrategy.Auto)
            .clearAndSetSemantics {} // Abweichung A11Y-02: reine Zeichnung ohne Klick; die Phase sagt das Phasenwort
            .drawWithCache {
                val pebble = if (style == BreathFormStyle.LIGHT_PEBBLE) PebbleCache() else null
                val pen = if (style == BreathFormStyle.CURVE_PEN && rhythm != null) penCache(rhythm) else null
                val wave = if (pebble == null && pen == null) waveStrokes(size) else null
                val fadeBrush = Brush.verticalGradient(FADE_START to Color.Black, 1f to Color.Transparent)
                onDrawBehind {
                    val now = state()
                    probe?.invoke(now.fraction)
                    val pose = Pose(now.fraction.coerceIn(0f, 1f), now.cycleProgress, stillness, reduceMotion)
                    when {
                        pebble != null -> drawPebble(pebble, pose)
                        pen != null -> drawCurvePen(pen, pose)
                        wave != null -> drawEmberWave(if (size == BreathFormSize.SMALL) SMALL else STAGE, pose, size, wave)
                    }
                    if (fade) drawRect(brush = fadeBrush, blendMode = BlendMode.DstIn)
                }
            },
    )
}

/** Seitenverhältnis der Bühne (Breite : Höhe, Tafel 390 × 220): Wer ihr weniger Höhe gibt, gibt ihr so viel weniger Breite. */
const val BREATH_STAGE_RATIO = 390f / 220f

/**
 * Lässt die Figur im Takt von [rhythm] atmen (Raum, Vorschau): Zustand je Bild aus der Uhr, endlos.
 * Bei „Bewegung reduzieren“ steht sie („halten“, voll). Ohne laufende Uhr (eingefrorene Animationen
 * im Test) bleibt der Anfang des Atemzugs.
 */
@Composable
fun rememberBreathLoop(rhythm: BreathRhythm): BreathFormState {
    val reduceMotion = rememberReduceMotion()
    var current by remember(rhythm) { mutableStateOf(rhythm.formStateAt(0L)) }
    if (reduceMotion) return BreathFormState(fraction = 1f, phase = PhaseType.HOLD_FULL, cycleProgress = 0f)
    LaunchedEffect(rhythm) {
        val start = withInfiniteAnimationFrameMillis { it }
        while (true) {
            withInfiniteAnimationFrameMillis { now -> current = rhythm.formStateAt(now - start) }
        }
    }
    return current
}

/** Zustand der Figur [millis] nach Beginn eines Atemzugs von [this] (läuft im Kreis). */
fun BreathRhythm.formStateAt(millis: Long): BreathFormState {
    val cycle = cycleMillis
    val progress = if (cycle > 0L) millis.mod(cycle).toFloat() / cycle else 0f
    return BreathFormState(fraction = levelAt(millis), phase = stepAt(millis)?.type, cycleProgress = progress)
}

/** Lage der Figur in diesem Bild: Füllstand, Lage im Atemzug, Stille 0…1, Bewegung reduziert. */
private class Pose(val fraction: Float, val progress: Float, val still: Float, val reduceMotion: Boolean)

/** Geometrie der Glut-Welle im Raster der Tafel: Bild [w] × [h], Mittelpunkt, Radius „ganz voll“, Senkung in der Stille. */
private class WaveGeometry(val w: Float, val h: Float, val cx: Float, val cy: Float, val radius: Float, val stillDrop: Float)

// Bühne: viewBox 390 × 220, Kreis r 100 × 4,2 um (195, 464); Stille translate(0 92) scale(1.6) im Kreismaß.
private val STAGE = WaveGeometry(390f, 220f, 195f, 464f, 420f, 92f * 4.2f)

// Klein: viewBox 200 × 160, Kreis r 100 × 2 um (100, 236); Stille translate(0 102) scale(1.6).
private val SMALL = WaveGeometry(200f, 160f, 100f, 236f, 200f, 102f * 2f)

private const val FADE_START = 0.6f

// Band (Ende): Ausschnitt der Bühne ab y 136, 110 hoch (Tafeln RN-5, RN-45b).
private const val BAND_VIEW_TOP = 136f
private const val BAND_VIEW_H = 110f
private const val WAVE_EMPTY = 0.78f
private const val WAVE_STILL_SCALE = 1.6f
private const val HALO_SCALE = 1.06f

/** Striche der Glut-Welle, je Größe einmal angelegt: Linie „ganz voll“ gestrichelt, Rand. */
private class WaveStrokes(val fullLine: Stroke, val rim: Stroke)

private fun CacheDrawScope.waveStrokes(size: BreathFormSize): WaveStrokes = WaveStrokes(
    fullLine = Stroke(
        width = AtemDimens.FormFullLineStroke.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.FormDashOn.toPx(), AtemDimens.FormDashOff.toPx())),
    ),
    rim = Stroke((if (size == BreathFormSize.STAGE) AtemDimens.FormRimStage else AtemDimens.FormRimSmall).toPx()),
)

private fun DrawScope.drawEmberWave(geo: WaveGeometry, pose: Pose, size: BreathFormSize, strokes: WaveStrokes) {
    // Ausschnitt: so groß, dass das Bild gefüllt ist, oben bündig (xMidYMin slice) – nie gestaucht. Das
    // Band zeigt wie die Tafeln des Endes (RN-5, RN-45b `viewBox="0 136 390 110"`) den unteren Teil der
    // Bühne, wo die ruhende Form („aus“, Stille) liegt.
    val slice = size == BreathFormSize.EXCERPT || size == BreathFormSize.BAND
    val band = size == BreathFormSize.BAND
    val viewH = if (band) BAND_VIEW_H else geo.h
    val top = if (band) BAND_VIEW_TOP else 0f
    val k = if (slice) maxOf(this.size.width / geo.w, this.size.height / viewH) else this.size.width / geo.w
    val offX = (this.size.width - geo.w * k) / 2
    val scale = if (pose.reduceMotion) 1f else lerp(WAVE_EMPTY, 1f, pose.fraction)
    val center = Offset(offX + geo.cx * k, (lerp(geo.cy, geo.cy + geo.stillDrop, pose.still) - top) * k)
    val radius = lerp(geo.radius * scale, geo.radius * WAVE_STILL_SCALE, pose.still) * k
    // „Ganz voll“: gestrichelter Kreis am Ort des vollen Bogens.
    drawCircle(
        color = AtemColors.Ember.copy(alpha = AtemAlpha.FormFullLine),
        radius = geo.radius * k,
        center = Offset(offX + geo.cx * k, (geo.cy - top) * k),
        style = strokes.fullLine,
    )
    val halo = radius * HALO_SCALE
    drawCircle(
        brush = Brush.radialGradient(
            HALO_IN to AtemColors.Ember.copy(alpha = 0f),
            HALO_PEAK to AtemColors.Ember.copy(alpha = AtemAlpha.FormHalo),
            1f to AtemColors.Ember.copy(alpha = 0f),
            center = center,
            radius = halo,
        ),
        radius = halo,
        center = center,
    )
    val fill = lerp(1f, AtemAlpha.FormStillFill, pose.still)
    drawCircle(
        brush = Brush.radialGradient(
            FILL_IN to AtemColors.Ember.copy(alpha = 0f),
            FILL_MID to AtemColors.Ember.copy(alpha = AtemAlpha.FormFillMid * fill),
            1f to AtemColors.Ember.copy(alpha = AtemAlpha.FormFillRim * fill),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
    drawCircle(color = lerp(AtemColors.Ember, AtemColors.Still, pose.still), radius = radius, center = center, style = strokes.rim)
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

// Haltungen des Kiesels (scale x, y): aus, ein (voll), Stille.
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

private fun pathOf(d: String): Path = PathParser().parsePathString(d).toPath()

/** Fit des Rasters 200 × 160 ins Bild (ganz sichtbar, mittig): Maßstab und linke obere Ecke. */
private fun DrawScope.smallFit(): Pair<Float, Offset> {
    val k = minOf(size.width / SMALL_W, size.height / SMALL_H)
    return k to Offset((size.width - SMALL_W * k) / 2, (size.height - SMALL_H * k) / 2)
}

/** Verläufe des Kiesels in den Maßen seiner Umrisse: hängen nicht vom Atem ab, also einmal je Figur. */
private class PebbleCache {
    val halo = radial(PEBBLE_HALO.getBounds(), 0.5f, 0.5f, 0.5f, HALO_STOPS)
    val mantle = radial(PEBBLE_MANTLE.getBounds(), 0.44f, 0.4f, 0.62f, MANTLE_STOPS)
    val core = radial(PEBBLE_CORE.getBounds(), 0.4f, 0.34f, 0.7f, CORE_STOPS)
    val pivot = PEBBLE_HALO.getBounds().center
}

private fun DrawScope.drawPebble(cache: PebbleCache, pose: Pose) {
    val (k, origin) = smallFit()
    val breathX = if (pose.reduceMotion) 1f else lerp(PEBBLE_OUT_X, PEBBLE_IN_X, pose.fraction)
    val breathY = if (pose.reduceMotion) 1f else lerp(PEBBLE_OUT_Y, PEBBLE_IN_Y, pose.fraction)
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
        }
        rotate(PEBBLE_CORE_TURN, pivot = Offset.Zero) {
            drawPath(PEBBLE_CORE, cache.core, colorFilter = filter)
        }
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

// Kurve mit Stift im Raster 200 × 160: x 20…180, voll oben 40, leer unten 120, Grundlinie 134.
private const val PEN_LEFT = 20f
private const val PEN_RIGHT = 180f
private const val PEN_FULL = 40f
private const val PEN_EMPTY = 120f
private const val PEN_BASE = 134f
private const val PEN_BASE_LEFT = 12f
private const val PEN_BASE_RIGHT = 188f
private const val PEN_STILL_Y = 100f
private const val PEN_STROKE = 3f
private const val PEN_BASE_STROKE = 1.5f
private const val PEN_DOT_HALO = 12f
private const val PEN_DOT = 6f

/** Ein Abschnitt der Kurve mit Stift: Weg, Vermessung, Lage im Atemzug [start] … [end] (ms), gestrichelt bei Halten. */
private class PenSegment(val path: Path, val measure: PathMeasure, val length: Float, val start: Long, val end: Long, val millis: Long, val hold: Boolean) {
    /** Der helle Teil bis „jetzt“; je Bild nur zurückgesetzt, nicht neu angelegt. */
    val drawn = Path()
}

/** Was die Kurve mit Stift je Größe und Rhythmus braucht: Abschnitte, Grundlinie, Striche (einmal angelegt, W10). */
private class PenCache(
    val k: Float,
    val origin: Offset,
    val cycle: Float,
    val segments: List<PenSegment>,
    val solid: Stroke,
    val dashed: Stroke,
)

private fun CacheDrawScope.penCache(rhythm: BreathRhythm): PenCache {
    val k = minOf(size.width / SMALL_W, size.height / SMALL_H)
    val origin = Offset((size.width - SMALL_W * k) / 2, (size.height - SMALL_H * k) / 2)
    fun p(x: Float, y: Float) = Offset(origin.x + x * k, origin.y + y * k)
    val cycle = rhythm.cycleMillis.coerceAtLeast(1L).toFloat()
    var t = 0L
    val segments = rhythm.steps.map { step ->
        val start = t
        t += step.millis
        val a = p(PEN_LEFT + (PEN_RIGHT - PEN_LEFT) * start / cycle, lerp(PEN_EMPTY, PEN_FULL, step.level.from))
        val b = p(PEN_LEFT + (PEN_RIGHT - PEN_LEFT) * t / cycle, lerp(PEN_EMPTY, PEN_FULL, step.level.to))
        val path = Path().apply {
            moveTo(a.x, a.y)
            if (!step.hold && a.y != b.y) cubicTo((a.x + b.x) / 2, a.y, (a.x + b.x) / 2, b.y, b.x, b.y) else lineTo(b.x, b.y)
        }
        val measure = PathMeasure().apply { setPath(path, false) }
        PenSegment(path, measure, measure.length, start, t, step.millis, step.hold)
    }
    val stroke = PEN_STROKE * k
    val dash = PathEffect.dashPathEffect(floatArrayOf(AtemDimens.FormDashOn.toPx(), AtemDimens.FormDashOff.toPx()))
    return PenCache(k, origin, cycle, segments, Stroke(stroke, cap = StrokeCap.Round), Stroke(stroke, cap = StrokeCap.Round, pathEffect = dash))
}

private fun DrawScope.drawCurvePen(pen: PenCache, pose: Pose) {
    val k = pen.k
    fun p(x: Float, y: Float) = Offset(pen.origin.x + x * k, pen.origin.y + y * k)
    drawLine(AtemColors.Line, p(PEN_BASE_LEFT, PEN_BASE), p(PEN_BASE_RIGHT, PEN_BASE), PEN_BASE_STROKE * k)
    val now = pose.progress.coerceIn(0f, 1f) * pen.cycle
    val curve = 1f - pose.still
    var dot: Offset? = null
    pen.segments.forEach { seg ->
        val style = if (seg.hold) pen.dashed else pen.solid
        drawPath(seg.path, AtemColors.Ember, alpha = AtemAlpha.CurveTrack * curve, style = style)
        // Abschnitt bis „jetzt“ hell; bei reduzierter Bewegung der ganze Abschnitt der Phase.
        val local = when {
            now >= seg.end -> 1f
            now < seg.start -> 0f
            pose.reduceMotion -> 1f
            else -> (now - seg.start) / seg.millis
        }
        if (local > 0f) {
            seg.drawn.reset()
            seg.measure.getSegment(0f, seg.length * local, seg.drawn, true)
            drawPath(seg.drawn, AtemColors.Ember, alpha = curve, style = style)
        }
        // Der Lichtpunkt steht im laufenden Abschnitt (am Ende des Atemzugs auf dem letzten).
        if (now >= seg.start && (now < seg.end || seg.end.toFloat() >= pen.cycle)) dot = seg.measure.getPosition(seg.length * local)
    }
    dot?.let { drawPenDot(it, k, AtemColors.Ember, curve) }
    if (pose.still > 0f) {
        drawLine(AtemColors.Still, p(PEN_LEFT, PEN_STILL_Y), p(PEN_RIGHT, PEN_STILL_Y), PEN_STROKE * k, cap = StrokeCap.Round, alpha = pose.still)
        drawPenDot(p((PEN_LEFT + PEN_RIGHT) / 2, PEN_STILL_Y), k, AtemColors.Still, pose.still)
    }
}

private fun DrawScope.drawPenDot(at: Offset, k: Float, glow: Color, alpha: Float) {
    drawCircle(glow, radius = PEN_DOT_HALO * k, center = at, alpha = AtemAlpha.CurveDotHalo * alpha)
    drawCircle(AtemColors.FigureLight, radius = PEN_DOT * k, center = at, alpha = alpha)
}
