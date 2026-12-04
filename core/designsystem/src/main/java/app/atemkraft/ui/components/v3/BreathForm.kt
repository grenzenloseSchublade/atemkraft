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

/**
 * Die drei Atemfiguren (Entscheidung 2026-12-01, Einstellung „Atemfigur“). Die Namen sind die
 * gespeicherten Werte (`breath_form_name`) und dürfen sich nie ändern (CODE-05).
 */
enum class BreathFormStyle {
    /** Glut-Welle (Standard): eine ganze Glut-Scheibe, die aus dem glimmenden Kern wächst und in ihn zurücksinkt (2026-12-03). */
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
 * (die Figur liegt). In der Phase (G8): [phaseProgress] 0…1 (Wärme, Seufzer-Schwall, Nachatmen), [phaseMs] vorbei
 * (Glimmen) und [ending] 0…1 in ihrer letzten Sekunde (Vorankündigung des Wechsels). [open]: offenes Halten, das auf den Tipp
 * wartet. [inRhythm] false: Die Phase liegt außerhalb des Atemzugs der Kurve mit Stift (Wim Hof nach den Atemzügen) – die Kurve
 * zeigt dann ein Plateau auf dem Füllstand statt des Bands. [clockMs]: die laufende Uhr (ms), an der das langsame Schimmern hängt;
 * sie springt an keinem Phasenwechsel.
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
    val clockMs: Long = 0L,
)

/**
 * Atemfigur (designsystem-v3 §4, Tafel RN-Atemfigur): eine Komponente, drei Varianten ([style]),
 * drei Größen ([size]). **Nur wo geatmet wird** (KOMP-04): Raum, Ablauf in allen Zuständen,
 * Mini-Leiste, Stille, Vorschau und Einstellung „Atemfigur“ – nie in Listen (dort [RhythmLine]).
 *
 * Die Figur wird gefühlt, nicht abgelesen (Eigentümer 2026-12-03): keine gestrichelten Linien, keine Marken, keine Skalen, kein
 * Text in der Figur. Zwischenstufen zeigt allein die Bewegung.
 *
 * - **Glut-Welle:** eine ganze Glut-Scheibe mittig wie der Kreis von 2.x. „Leer“ ist immer derselbe kleine, glimmende Kern
 *   ([SessionLook.core]); ein lässt sie wachsen, heller und wärmer werden, der Schein wächst mit; aus kühlt und dimmt sie, sie
 *   sinkt weich in den Kern und kommt dort zur Ruhe ([BreathEase]). „Voll“ füllt die Bühne. In der Stille ruht der Kern in
 *   [AtemColors.Still]. Der Prüfstand zeigt zum Vergleich den Bogen von bisher ([EmberShape.ARC]).
 * - **Lichtkiesel:** ein höher und runder, aus breiter und flacher; Stille legt ihn auf eine Linie.
 * - **Kurve mit Stift:** die Kurve des Musters ([rhythm]) als laufendes Band (R3): Es zieht mit
 *   [BreathFormState.cycleProgress] von rechts nach links durch einen festen Lichtpunkt; Halten ist ein Plateau, das Nachatmen
 *   eine Stufe – ohne Grund- oder Hilfslinie. Ohne [rhythm] zeigt sie die Glut-Welle.
 *
 * Halten und Nachatmen haben in jeder Figur eine eigene Gestalt (G8, [SessionLook.hold]): Die Figur schimmert langsam auf und ab
 * (lebendig, nicht eingefroren) oder nimmt die Farbe des Haltens an; das Nachatmen des Seufzers ist ein kurzer zweiter Schwall nach
 * oben ([SessionLook.sighSurge]) und leuchtet am Anfang hell auf. In der letzten Sekunde jeder Phase hellt sich die Figur auf
 * (Vorankündigung, [SessionLook.announce]).
 *
 * Bewegung reduzieren ([rememberReduceMotion]): Die Figur steht – je Phase ein eigenes Bild (wohin die Phase führt: voll,
 * leer, die Stufe), ohne Schimmern; die Größe bleibt das Hauptsignal, der Wechsel blendet über (W9). Bei der Kurve leuchtet der Abschnitt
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
    clockMs = nowMs,
)

/** Gehört die Phase zum Atemzug der Kurve mit Stift? Stehende Anker und „keine Phase“ immer. */
private val PhaseAnchor.inRhythm: Boolean get() = cycleMs > 0L || type == null

/**
 * Das stehende Bild der Phase bei „Bewegung reduzieren“ (W9): wohin sie führt ([PhaseAnchor.to] – ein voll, aus leer, die
 * Stufe), die Mitte ihres Abschnitts im Atemzug, die Mitte der Phase; keine Ankündigung, kein Schimmern.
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
    val shownRhythm = remember(rhythm, look) { rhythm?.shownBy(look) }
    val penShown = style == BreathFormStyle.CURVE_PEN && shownRhythm != null
    // Glut-Scheibe (Vorgabe): mittig und ganz zu sehen – „leer“ ist der Kern, unten wie oben; nichts blendet in den Grund aus.
    val disc = look.ember == EmberShape.DISC && style != BreathFormStyle.LIGHT_PEBBLE && !penShown
    val sized = when (size) {
        BreathFormSize.STAGE -> modifier.fillMaxWidth().aspectRatio(STAGE.w / STAGE.h)
        BreathFormSize.SMALL -> modifier.size(AtemDimens.FormSmallWidth, AtemDimens.FormSmallWidth * (SMALL.h / SMALL.w))
        BreathFormSize.EXCERPT -> modifier.size(AtemDimens.FormExcerptWidth, AtemDimens.FormExcerptHeight)
        BreathFormSize.BAND -> modifier.fillMaxWidth().height(AtemDimens.FormBandHeight)
    }
    // Nur der Bogen (bisher) läuft auf der Bühne unten in den Grund aus (Tafel: Maske 60 % → transparent): Er ist der Rand einer
    // Scheibe, die tiefer liegt. Kiesel und Kurve bleiben ganz zu sehen – gerade unten, wo „leer“ ist (Eigentümer 2026-12-03:
    // „wo unten das Ende ist“). Die Kurve blendet nur links und rechts aus ([edge]).
    val wide = size == BreathFormSize.STAGE || size == BreathFormSize.BAND
    val fade = !disc && style != BreathFormStyle.LIGHT_PEBBLE && !penShown && wide
    val edge = penShown && wide
    val fadeStart = if (size == BreathFormSize.STAGE) hubShape(look.hub).fadeStart else FADE_START
    val probe = LocalFormProbe.current
    Spacer(
        sized
            .clipToBounds()
            .graphicsLayer(compositingStrategy = if (fade || edge) CompositingStrategy.Offscreen else CompositingStrategy.Auto)
            .clearAndSetSemantics {} // Abweichung A11Y-02: reine Zeichnung ohne Klick; die Phase sagt das Phasenwort
            .drawWithCache {
                val pebble = if (style == BreathFormStyle.LIGHT_PEBBLE) PebbleCache() else null
                val pen = if (style == BreathFormStyle.CURVE_PEN && shownRhythm != null) penCache(shownRhythm, edgeFade = edge) else null
                val glow = if (disc) DiscBrushes() else null
                val wave = if (pebble == null && pen == null && glow == null) waveStrokes(size) else null
                val fadeBrush = Brush.verticalGradient(fadeStart to Color.Black, 1f to Color.Transparent)
                onDrawBehind {
                    val now = state()
                    probe?.invoke(now)
                    val pose = Pose(now, stillness, reduceMotion, look)
                    when {
                        pebble != null -> drawPebble(pebble, pose)
                        pen != null -> drawCurvePen(pen, pose)
                        glow != null -> drawEmberDisc(glow, pose)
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
 * Lässt die Figur im Takt von [rhythm] atmen (Raum, Vorschau): Zustand je Bild aus der Uhr, endlos. Das Ergebnis ist ein State,
 * den erst das Zeichnen liest ([BreathForm] mit `{ loop.value }`) – die Seite setzt sich nicht je Bild neu zusammen. Bei „Bewegung
 * reduzieren“ steht sie voll, ohne Phase (kein Schimmern des Haltens: es wird nichts gehalten). Ohne laufende Uhr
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
        clockMs = millis,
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

    /**
     * Langsames Schimmern 0…1 (Glut-Scheibe, wie der Kreis von 2.x): ein Auf und Ab in [SHIMMER_PERIOD_MS] an der laufenden Uhr,
     * nie ganz dunkel ([SHIMMER_LOW]); bei reduzierter Bewegung oder abgeschaltet ([SessionLook.shimmer]) steht es auf 1.
     */
    val shimmer = if (reduceMotion || !look.shimmer) {
        1f
    } else {
        SHIMMER_LOW + (1f - SHIMMER_LOW) * (HALF - HALF * cos(2.0 * PI * state.clockMs / SHIMMER_PERIOD_MS).toFloat())
    }

    /**
     * Richtung des Atems als Wärme −1…1: ein wird wärmer und heller, aus kühlt. Am Anfang und am Ende der Phase 0 (Sinusbogen
     * über die Phase), damit an keinem Wechsel etwas springt.
     */
    val warmth = when (state.phase) {
        PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> 1f
        PhaseType.EXHALE -> -1f
        else -> 0f
    } * sin(PI.toFloat() * phaseProgress) * (1f - still)

    /** Nachschub des Seufzers 0…1: ein kurzer Schwall nach oben am Anfang des Nachatmens ([surgeAt]); reduziert keiner. */
    val surge = if (state.phase == PhaseType.INHALE_TOP_UP && !reduceMotion) look.sighSurge * surgeAt(phaseProgress) else 0f

    /** Glimmen 0…1, langsam auf und ab; bei reduzierter Bewegung steht es halb. */
    val glow = if (reduceMotion) HALF else (HALF - HALF * cos(2.0 * PI * state.phaseMs / GLOW_PERIOD_MS).toFloat())

    /**
     * Tal des Glimmens beim Halten 0…1 (Gestalt „Glimmen“, Glut-Scheibe): 1, wo das Glimmen am dunkelsten ist. Am Anfang und am
     * Ende des Haltens 0 (Sinusbogen über die Phase; offenes Halten blendet über die erste Periode ein) – nichts springt.
     */
    val holdDip = if (look.hold == HoldShape.GLOW && hold > 0f) {
        val envelope = if (state.open) {
            (state.phaseMs / GLOW_PERIOD_MS).toFloat().coerceIn(0f, 1f)
        } else {
            sin(PI.toFloat() * phaseProgress)
        }
        hold * (1f - glow) * envelope
    } else {
        0f
    }

    /** Wie hell der Rand gerade über der Grundfarbe leuchtet: Nachatmen am Anfang, Vorankündigung am Ende, Glimmen beim Halten. */
    val accent = maxOf(
        if (state.phase == PhaseType.INHALE_TOP_UP) (1f - phaseProgress) * AtemAlpha.FormAccent else 0f,
        if (look.announce) state.ending * AtemAlpha.FormAnnounce else 0f,
        if (look.hold == HoldShape.GLOW) hold * glow * AtemAlpha.FormHoldGlow else 0f,
    ) * (1f - still)

    /** Farbe des Haltens 0…1 (Gestalt „Farbe“). */
    val holdColor = if (look.hold == HoldShape.COLOR) hold else 0f

    /** Außerhalb des Atemzugs der Kurve mit Stift (Wim Hof nach den Atemzügen). */
    val inRhythm = state.inRhythm
}

/** Glimmen beim Halten: ein ruhiges Auf und Ab in dieser Zeit (bis 2026-12-03 2,4 s). */
private const val GLOW_PERIOD_MS = 4_000.0

/** Langsames Schimmern der Glut-Scheibe: ein Auf und Ab in dieser Zeit (2.x: etwa 8 s, Yoga-Tempo, kein Puls-Gefühl). */
private const val SHIMMER_PERIOD_MS = 8_000.0

/** Schimmern: so hell ist der Schein an seiner dunkelsten Stelle (2.x: 0,7). */
private const val SHIMMER_LOW = 0.7f

/**
 * Form des Seufzer-Schwalls über das Nachatmen 0…1: steigt schnell, Gipfel 1 bei einem Drittel, klingt bis zum Ende auf 0 ab –
 * die Scheibe schießt kurz voraus und gleitet am Ende des Nachatmens dorthin, wohin die Phase führt ([surgedLevel]).
 */
internal fun surgeAt(progress: Float): Float {
    val p = progress.coerceIn(0f, 1f)
    return SURGE_SHAPE * p * (1f - p) * (1f - p)
}

/** 27/4: Gipfel von p · (1 − p)² ist 4/27 bei p = 1/3. */
private const val SURGE_SHAPE = 27f / 4f

/** Geometrie des Bogens (bisher) im Raster der Tafel: Bild [w] × [h], Mittelpunkt, Radius voll, Senkung in der Stille. */
private class WaveGeometry(val w: Float, val h: Float, val cx: Float, val cy: Float, val radius: Float, val stillDrop: Float)

// Bogen (bisher, nur Prüfstand): Bühne: viewBox 390 × 220, Kreis r 100 × 4,2 um (195, 464); Stille translate(0 92) scale(1.6) im Kreismaß.
private val STAGE = WaveGeometry(390f, 220f, 195f, 464f, 420f, 92f * 4.2f)

// Klein: viewBox 200 × 160, Kreis r 100 × 2 um (100, 236); Stille translate(0 102) scale(1.6).
private val SMALL = WaveGeometry(200f, 160f, 100f, 236f, 200f, 102f * 2f)

private const val FADE_START = 0.6f

/**
 * Hub des Bogens auf der Bühne (Raster 390 × 220): Scheitel bei voll [fullTop] und bei „leer“ [emptyTop], Beginn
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

/**
 * Striche und Verläufe des Bogens, je Größe einmal angelegt (W10): Rand, heller Rand (Nachatmen, Ankündigung); Schein und
 * Füllung als Verlauf im Einheitskreis ([UNIT_RADIUS]), je Bild nur verschoben und skaliert. Die gestrichelte Linie „ganz voll“
 * ist weg (Eigentümer 2026-12-03).
 */
private class WaveStrokes(val rim: Stroke, val accent: Stroke, val halo: Brush, val fill: Brush)

/** Radius, in dem die Verläufe der Glut-Welle einmal angelegt werden; gezeichnet wird mit Maßstab. */
private const val UNIT_RADIUS = 1_000f

private fun CacheDrawScope.waveStrokes(size: BreathFormSize): WaveStrokes {
    val rim = (if (size == BreathFormSize.STAGE) AtemDimens.FormRimStage else AtemDimens.FormRimSmall).toPx()
    return WaveStrokes(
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

/**
 * Radius der Glut-Scheibe (Atemfigur fühlbar, Eigentümer 2026-12-03): Bei leerer Lunge ([level] 0) ist sie immer der Kern,
 * [core] mal so groß wie voll; voll ([level] 1) fast so groß wie das Bild ([maxRadius], halbe kürzere Kante, mal [DISC_FULL] –
 * nie größer, nichts wird abgeschnitten). Dazwischen wächst sie stetig; in der Stille ([still] 1) ruht sie im Kern. Wie der
 * Kreis von 2.x: `lerp(0,42 · 0,97, 0,97, Füllstand)`.
 */
internal fun emberDiscRadius(level: Float, maxRadius: Float, core: Float, still: Float = 0f): Float {
    val kernel = core.coerceIn(0f, 1f)
    val open = lerp(kernel, 1f, level.coerceIn(0f, 1f))
    return maxRadius * DISC_FULL * lerp(open, kernel, still.coerceIn(0f, 1f))
}

/** Voll füllt die Scheibe so viel der halben kürzeren Kante (2.x: 0,97). */
internal const val DISC_FULL = 0.97f

/** So weit reicht der Schein über die Scheibe hinaus (2.x: 1,25); nie über das Bild hinaus, damit keine Kante entsteht. */
private const val DISC_HALO_REACH = 1.3f

/** Der Schein bei leerer Lunge, als Anteil von voll. */
private const val DISC_HALO_EMPTY = 1f / 3f

/** So weit verschiebt die Richtung des Atems (ein wärmer, aus kühler) die Wärme der Scheibe. */
private const val DISC_WARMTH = 0.15f

/**
 * So viel vom Rest bis voll nimmt der Schwall des Seufzers auf seinem Gipfel vorweg. Ein Anteil des Rests statt eines festen
 * Zuschlags: Die Scheibe schlägt nie oben an und steht dann still (Prüfung 2026-12-04: +0,12 erreichte voll schon nach 45 % des
 * Nachatmens), sie schießt voraus und gleitet nach.
 */
private const val DISC_SURGE_SHARE = 0.6f

/**
 * Füllstand der Scheibe mit dem Schwall des Seufzers: [surge] 0…1 nimmt [DISC_SURGE_SHARE] des Rests bis voll vorweg. Nie über
 * voll; ohne Schwall der Füllstand der Phase.
 */
internal fun surgedLevel(fraction: Float, surge: Float): Float {
    val f = fraction.coerceIn(0f, 1f)
    return f + (1f - f) * DISC_SURGE_SHARE * surge.coerceIn(0f, 1f)
}

/**
 * Halten (Gestalt „Glimmen“): So hell ist die ganze Scheibe an der dunkelsten Stelle des langsamen Auf und Ab. Nicht nur ein Licht
 * obenauf – bei voller Lunge ist die Scheibe schon hell, ein Licht darüber sähe man kaum, und sie stünde wie „App hängt“ (G8).
 */
private const val DISC_HOLD_LOW = 0.8f

/** Der Kern glimmt in dieser Größe, als Anteil der leeren Scheibe. */
private const val DISC_KERNEL = 0.8f

/**
 * Verläufe der Glut-Scheibe im Einheitskreis ([UNIT_RADIUS]), einmal je Figur angelegt und je Bild nur verschoben, skaliert und
 * über `alpha` gemischt (W10): kühl (Glut, die abkühlt), warm (hell, voll), Licht (Kern, Aufleuchten), Farbe des Haltens, Stille
 * und der Schein. Alle laufen radial von der Mitte zum Rand wie der Kreis von 2.x; der Rand ist weich, kein Strich.
 */
private class DiscBrushes {
    val cool = disc(AtemColors.FigureCoreEdge, AtemColors.FigureMantleMid)

    // Warm beginnt im hellen Glutton, nicht im fast weißen Licht: Die volle Scheibe bleibt unter dem Text (#F2ECE4), blendet
    // im Dunkeln nicht, und Kern, Schimmern und Glimmen des Haltens bleiben darüber sichtbar (Prüfung 2026-12-04).
    val warm = Brush.radialGradient(
        0f to AtemColors.FigureCoreMid,
        DISC_WARM_MID to AtemColors.Ember,
        1f to AtemColors.Ember.copy(alpha = AtemAlpha.DiscEdge),
        center = Offset.Zero,
        radius = UNIT_RADIUS,
    )
    val light = Brush.radialGradient(
        0f to AtemColors.FigureLight,
        1f to AtemColors.FigureLight.copy(alpha = 0f),
        center = Offset.Zero,
        radius = UNIT_RADIUS,
    )
    val hold = disc(AtemColors.FigureHold, AtemColors.FigureHold)
    val still = disc(AtemColors.Still, AtemColors.Still)

    // Der Schein steht bis [DISC_HALO_PLATEAU] voll und klingt erst dann aus: So liegt sein Licht am Rand der Scheibe, nicht unter
    // ihr (bis 2026-12-04 lief er ab der Mitte aus, außerhalb der Scheibe blieben wenige Prozent).
    val halo = Brush.radialGradient(
        0f to AtemColors.Ember,
        DISC_HALO_PLATEAU to AtemColors.Ember,
        1f to AtemColors.Ember.copy(alpha = 0f),
        center = Offset.Zero,
        radius = UNIT_RADIUS,
    )

    private fun disc(middle: Color, rim: Color) = Brush.radialGradient(
        0f to middle,
        1f to rim.copy(alpha = AtemAlpha.DiscEdge),
        center = Offset.Zero,
        radius = UNIT_RADIUS,
    )
}

/** Der warme Verlauf ist bis hierhin hell und wird dann zur Glut. */
private const val DISC_WARM_MID = 0.5f

/** Bis hierhin (Anteil seines Radius) steht der Schein voll; der Rand der Scheibe liegt bei 1 / [DISC_HALO_REACH] ≈ 0,77. */
private const val DISC_HALO_PLATEAU = 0.7f

/**
 * Glut-Welle als ganze Glut-Scheibe (Eigentümer 2026-12-03, „Es soll GEFÜHLT werden“): mittig, wächst und schrumpft
 * ([emberDiscRadius]). Größe und Licht tragen den Atem – ein wird die Scheibe größer, heller und wärmer, ihr Schein am Rand wächst
 * mit, bis die Höhe der Bühne ihn begrenzt; aus kühlt und dimmt sie und sinkt weich in den Kern, der immer gleich groß glimmt:
 * Dort ist „unten“. Halten glimmt langsam auf und ab, die ganze Scheibe ([Pose.glow], [DISC_HOLD_LOW]); der Seufzer schießt kurz
 * voraus ([surgedLevel]). Keine Linie, keine Marke.
 */
private fun DrawScope.drawEmberDisc(b: DiscBrushes, pose: Pose) {
    val maxRadius = size.minDimension / 2f
    val core = pose.look.core
    val level = surgedLevel(pose.fraction, pose.surge)
    val radius = emberDiscRadius(level, maxRadius, core, pose.still)
    val kernel = emberDiscRadius(0f, maxRadius, core) * DISC_KERNEL
    val awake = 1f - pose.still
    val warmth = (level + DISC_WARMTH * pose.warmth).coerceIn(0f, 1f)
    // Halten: die ganze Scheibe atmet im Licht, dunkler im Tal, hell auf dem Gipfel, wo sich das Glimmen darüberlegt.
    val light = lerp(AtemAlpha.DiscEmpty, 1f, level) * awake * lerp(1f, DISC_HOLD_LOW, pose.holdDip)
    // Schein: am Rand der Scheibe, wächst mit dem Atem, schimmert langsam; endet am Rand des Bilds statt an einer Kante.
    val haloAlpha = AtemAlpha.DiscHalo * lerp(DISC_HALO_EMPTY, 1f, level) * pose.shimmer * awake
    drawUnitCircle(b.halo, center, minOf(radius * DISC_HALO_REACH, maxRadius), alpha = haloAlpha)
    drawUnitCircle(b.cool, center, radius, alpha = light)
    drawUnitCircle(b.warm, center, radius, alpha = light * warmth)
    if (pose.holdColor > 0f) drawUnitCircle(b.hold, center, radius, alpha = AtemAlpha.FormHoldGlow * pose.holdColor * awake)
    // Der Kern: immer gleich groß und glimmend – hier kommt das Ausatmen zur Ruhe.
    drawUnitCircle(b.light, center, kernel, alpha = AtemAlpha.DiscCore * pose.shimmer * awake)
    // Nachatmen, Vorankündigung, Schimmern des Haltens: Licht legt sich über die Scheibe.
    if (pose.accent > 0f) drawUnitCircle(b.light, center, radius, alpha = AtemAlpha.DiscBloom * pose.accent)
    if (pose.still > 0f) drawUnitCircle(b.still, center, radius, alpha = AtemAlpha.FormStillFill * pose.still)
}

/** Der helle Rand ist so viel breiter als der Rand. */
private const val ACCENT_WIDTH = 2.5f

/** Lage des Bogens in diesem Bild: Mittelpunkt und Radius (Pixel). */
private class WaveFrame(val center: Offset, val radius: Float)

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
        center = Offset(offX + geo.cx * k, (lerp(cy, geo.cy + geo.stillDrop, pose.still) - top) * k),
        radius = lerp(geo.radius * scale, geo.radius * WAVE_STILL_SCALE, pose.still) * k,
    )
}

private fun DrawScope.drawEmberWave(geo: WaveGeometry, pose: Pose, size: BreathFormSize, strokes: WaveStrokes) {
    val f = waveFrame(geo, pose, size)
    val center = f.center
    val radius = f.radius
    drawUnitCircle(strokes.halo, center, radius * HALO_SCALE)
    drawUnitCircle(strokes.fill, center, radius, alpha = lerp(1f, AtemAlpha.FormStillFill, pose.still))
    val rim = lerp(lerp(AtemColors.Ember, AtemColors.FigureHold, pose.holdColor), AtemColors.Still, pose.still)
    drawCircle(color = rim, radius = radius, center = center, style = strokes.rim)
    // Nachatmen, Vorankündigung, Glimmen: ein heller, breiterer Rand darüber.
    if (pose.accent > 0f) drawCircle(color = AtemColors.FigureLight, radius = radius, center = center, style = strokes.accent, alpha = pose.accent)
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

/** So stark ändert der Kiesel seine Gestalt je Hub (1 = bis 2.12). */
private fun pebbleAmplitude(hub: BreathHub): Float = when (hub) {
    BreathHub.SMALL -> 1f
    BreathHub.MEDIUM -> 1.3f
    BreathHub.LARGE -> 1.6f
}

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

// Kurve mit Stift im Raster 200 × 160: voll oben 40, leer unten 120; ein Atemzug ist 160 breit (x 20…180). Keine Grund- und keine
// Hilfslinie (Eigentümer 2026-12-03): Die Kurve zeigt den Atem, nicht seine Anteile.
private const val PEN_LEFT = 20f
private const val PEN_RIGHT = 180f
private const val PEN_FULL = 40f
private const val PEN_EMPTY = 120f
private const val PEN_STILL_Y = 100f
private const val PEN_STROKE = 3f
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

/** Ein Abschnitt des Bands: Weg eines Atemzugs ab x 0, Lage im Atemzug [start] … [end] (ms), [hold] beim Halten. */
private class PenSegment(val path: Path, val start: Long, val end: Long, val hold: Boolean)

/**
 * Was das laufende Band je Größe und Rhythmus braucht (einmal angelegt, W10): Abschnitte eines Atemzugs, [cycleW] Pixel je
 * Atemzug, der feste Lichtpunkt bei [dotX], die Breite [left] … [right], Strich und das Ausblenden an den Rändern ([edge]).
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
                                drawPath(seg.path, if (seg.hold) holdTint else AtemColors.Ember, alpha = alpha, style = pen.solid)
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
 * Plateau auf dem Füllstand der Phase durch den festen Lichtpunkt, statt eines Bands, das nicht zur Phase passt; beim
 * Erholungsatem steigt der Punkt mit dem Plateau.
 */
private fun DrawScope.drawPenPlateau(pen: PenCache, pose: Pose, curve: Float) {
    val k = pen.k
    if (curve <= 0f) return
    val y = pen.origin.y + lerp(PEN_EMPTY, PEN_FULL, pose.fraction) * k
    val holding = pose.hold > 0f
    val tint = if (holding && pose.look.hold == HoldShape.COLOR) AtemColors.FigureHold else AtemColors.Ember
    fun plateau(alpha: Float) = drawLine(tint, Offset(pen.left, y), Offset(pen.right, y), pen.solid.width, StrokeCap.Round, alpha = alpha)
    plateau(AtemAlpha.CurveTrack * curve)
    clipRect(left = pen.left, right = pen.dotX) { plateau(curve) }
    pen.edge?.let { drawRect(it, topLeft = Offset(pen.left, 0f), size = Size(pen.right - pen.left, size.height), blendMode = BlendMode.DstIn) }
    drawPenDot(Offset(pen.dotX, y), k * (1f + PEN_DOT_SWELL * pose.accent), k, AtemColors.Ember, curve)
}

private fun DrawScope.drawPenDot(at: Offset, haloK: Float, k: Float, glow: Color, alpha: Float) {
    drawCircle(glow, radius = PEN_DOT_HALO * haloK, center = at, alpha = AtemAlpha.CurveDotHalo * alpha)
    drawCircle(AtemColors.FigureLight, radius = PEN_DOT * k, center = at, alpha = alpha)
}
