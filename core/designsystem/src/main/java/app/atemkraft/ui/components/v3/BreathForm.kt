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
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.aims
import app.atemkraft.domain.announcedAgoInCycle
import app.atemkraft.domain.cycleAt
import app.atemkraft.domain.endingAt
import app.atemkraft.domain.levelAt
import app.atemkraft.domain.previews
import app.atemkraft.domain.progressAt
import app.atemkraft.domain.turnAt
import app.atemkraft.domain.turnBefore
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Die vier Atemfiguren (Entscheidung 2026-12-01, Einstellung „Atemfigur“; die Glutkugel seit 2026-12-05). Die Namen sind die
 * gespeicherten Werte (`breath_form_name`) und dürfen sich nie ändern (CODE-05); neue kommen nur hinten dazu.
 */
enum class BreathFormStyle {
    /** Glut-Welle (Standard): der Bogen eines großen Glutkreises, der beim Einatmen höher, breiter und heller wird (2026-12-05). */
    EMBER_WAVE,

    /** Lichtkiesel: drei weiche Kiesel aus Licht; ein höher und runder, aus breiter und flacher. */
    LIGHT_PEBBLE,

    /** Kurve mit Stift: die Kurve des Musters, ein Lichtpunkt zeichnet mit. */
    CURVE_PEN,

    /** Glutkugel (Name: Eigentümer 2026-12-05): eine ganze Glut-Scheibe, die aus dem glimmenden Kern wächst und in ihn zurücksinkt. */
    EMBER_BALL,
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
 * sie springt an keinem Phasenwechsel. [phaseLengthMs]: Dauer der Phase (0 ohne feste Dauer), [target]: Füllstand an ihrem Ende –
 * daran erkennt die Glut-Welle ein Ausatmen, das lang genug ist und leer landet (Nachsetzen, [settles]). [from]: Füllstand am
 * Anfang der Phase, [aimBefore]: Die Phase davor zeigte ihr Ziel, [beforeRose]: Sie hob den Füllstand – alles für den Ziel-Schein
 * ([aims], [PhaseAnchor.beforeRose]). [afterglow]: der Nachklang nach dem Ende ([PhaseAnchor.afterglow]) – er zeigt kein neues Ziel,
 * nur das alte verblasst. Umkehr und Übergabe (Zielgerade 3.0, P4): [turn] 0…1 die Ankündigung an der Umkehr ([turnAt]), [turnInMs]
 * und [turnOutMs] die halbe Breite der Umkehr am Ende und am Anfang der Phase (0 = keine), [nextTo] das Ziel der Folgephase und
 * [nextAims], ob sie es zeigt, [heldBefore]: Die Phase davor war ein festes Halten, das es schon zeigen konnte ([previews]), [heldMs]
 * seine Dauer (Schwung der Halten-Bewegung, [holdLeanAt]), [nextMs] die Dauer der Folgephase (wie weit sich ein Halten lehnen kann).
 * [released]: die Lage, deren Licht hier in [AtemMotion.Release] ausklingt ([PhaseAnchor.released]: Tipp im offenen Halten, Beenden
 * mitten in der Phase); [phaseMs] zählt dabei die Zeit seit dem Loslassen.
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
    val phaseLengthMs: Long = 0L,
    val target: Float = fraction,
    val from: Float = fraction,
    val aimBefore: Boolean = false,
    val beforeRose: Boolean = false,
    val afterglow: Boolean = false,
    val turn: Float = 0f,
    val turnInMs: Long = 0L,
    val turnOutMs: Long = 0L,
    val nextTo: Float = target,
    val nextAims: Boolean = false,
    val heldBefore: Boolean = false,
    val heldMs: Long = 0L,
    val nextMs: Long = 0L,
    val released: BreathFormState? = null,
)

/**
 * Atemfigur (designsystem-v3 §4, Tafel RN-Atemfigur): eine Komponente, vier Varianten ([style]),
 * drei Größen ([size]). **Nur wo geatmet wird** (KOMP-04): Raum, Ablauf in allen Zuständen,
 * Mini-Leiste, Stille, Vorschau und Einstellung „Atemfigur“ – nie in Listen (dort [RhythmLine]).
 *
 * Die Figur wird gefühlt, nicht abgelesen (Eigentümer 2026-12-03): keine gestrichelten Linien, keine Marken, keine Skalen, kein
 * Text in der Figur. Zwischenstufen zeigt allein die Bewegung. Wohin die Phase führt, zeigt der **Ziel-Schein** (Eigentümer
 * 2026-12-05: „Start und Ende einer jeden Visualisierung des Atems muss erkennbar sein“): ein sehr weicher Glutschimmer ohne
 * Kante genau dort, wo die laufende Phase endet – ein oben an „voll“, aus unten an der Ruhelage, beim Seufzer das Nachatmen über
 * der ersten Spitze, bei Viloma die nächste Stufe. Die Figur wächst oder sinkt in ihn hinein; beim Ankommen geht er leise auf
 * ([AtemAlpha.AimArrive]), am Wechsel blendet der neue in [AtemMotion.AimIn] ein und der alte in [AtemMotion.AimOut] aus. Halten hat
 * sein Ziel erreicht (der Schein verblasst), offenes Halten, Teilphasen und die Stille haben keinen ([aims]); bei „Bewegung reduzieren“
 * steht er. Ein festes Halten lässt das Ziel der Folgephase langsam auftauchen, und das Licht der Ankunft verglimmt bis zu seinem Ende
 * (Zielgerade 3.0, §2b); vor einer Umkehr glimmt das nächste Ziel schon leise an ([AtemAlpha.AimLead]).
 *
 * - **Glut-Welle:** der Bogen eines großen Glutkreises mit Glut, radialem Verlauf, Schein und Rand wie bis 2.12 – so, dass er
 *   trägt (Recherche 2026-12-05, [emberArc]): „Leer“ ist eine feste, dunkel glühende Kuppe über dem Ausblenden, immer gleich hoch;
 *   ein hebt den Bogen und lässt den Kreis wachsen (höher und breiter, die Schultern fallen im Bild ab), heller und wärmer; aus
 *   kühlt und dimmt ihn, er landet mit einem leichten Nachsetzen ([settleAt]). Der Schein folgt träger. In der Stille liegt er
 *   tief, flach und in [AtemColors.Still]. Der Prüfstand zeigt zum Vergleich den Bogen 2.12 ([EmberShape.ARC_BEFORE]).
 * - **Glutkugel:** eine ganze Glut-Scheibe mittig wie der Kreis von 2.x. „Leer“ ist immer derselbe kleine, glimmende Kern
 *   ([SessionLook.core]); ein lässt sie wachsen, heller und wärmer werden, der Schein wächst mit; aus kühlt und dimmt sie, sie
 *   sinkt weich in den Kern und kommt dort zur Ruhe ([BreathEase]). „Voll“ füllt die Bühne. In der Stille ruht der Kern in
 *   [AtemColors.Still].
 * - **Lichtkiesel:** ein höher und runder, aus breiter und flacher; Stille legt ihn auf eine Linie.
 * - **Kurve mit Stift:** die Kurve des Musters ([rhythm]) als laufendes Band (R3): Es zieht mit
 *   [BreathFormState.cycleProgress] von rechts nach links durch einen festen Lichtpunkt; Halten ist ein Plateau, das Nachatmen
 *   eine Stufe – ohne Grund- oder Hilfslinie. Ohne [rhythm] zeigt sie die Glut-Welle.
 *
 * Halten und Nachatmen haben in jeder Figur eine eigene Gestalt (G8): Beim festen Halten verglimmt die Figur bis zum Ende, beim
 * offenen schimmert sie langsam auf und ab (lebendig, nicht eingefroren; Gestalt „Farbe“ seit 2026-12-05 entschieden weg); das
 * Nachatmen des Seufzers ist ein kurzer zweiter Schwall nach oben ([SessionLook.sighSurge]) und leuchtet am Anfang hell auf. Wo der
 * Atem umkehrt, hellt sich die Figur um den Wechsel auf (Vorankündigung, [SessionLook.announce]).
 *
 * Bewegung reduzieren ([rememberReduceMotion]): Die Figur steht – je Phase ein eigenes Bild (wohin die Phase führt: voll,
 * leer, die Stufe), ohne Schimmern; der Wechsel blendet über (W9). Die Glut-Welle steht dabei an einem Ort, nur ihr Licht
 * folgt dem Atem (Recherche Regel 11); Kiesel und Kugel zeigen die Größe. Bei der Kurve leuchtet der Abschnitt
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
    if (rememberReduceMotion()) {
        Crossfade(anchor.standingFormState(), modifier, tween(AtemMotion.CalmFade), label = "formPhase") { standing ->
            BreathFormFrame(style, standing.still, size, rhythm, Modifier) { standing }
        }
    } else {
        val pose = rememberAnchoredLevel(anchor)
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
    phaseLengthMs = durationMs,
    target = to,
    from = from,
    aimBefore = aimBefore,
    beforeRose = beforeRose,
    afterglow = afterglow,
    turn = turnAt(this, nowMs),
    turnInMs = turnInMs,
    turnOutMs = turnOutMs,
    nextTo = nextTo,
    nextAims = nextAims,
    heldBefore = heldBefore,
    heldMs = heldMs,
    nextMs = nextMs,
    released = releasedAt(nowMs),
)

/**
 * Die losgelassene Lage ([PhaseAnchor.released]) zur Zeit [nowMs], solange ihr Licht noch ausklingt ([AtemMotion.Release]), sonst null:
 * ein offenes Halten pulsiert weiter (seine Zeit läuft mit dieser Phase), alles andere steht, wie es beim Loslassen war.
 */
private fun PhaseAnchor.releasedAt(nowMs: Long): BreathFormState? {
    val r = released ?: return null
    val since = elapsedAt(nowMs)
    if (since >= AtemMotion.Release) return null
    return r.formStateAt(releasedAtMs + if (r.open) since else 0L)
}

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
    // Für den Ziel-Schein, der hier steht: wohin die Phase führt und ob sie ein Ziel hat ([aims]).
    phaseLengthMs = durationMs,
    target = to,
    from = from,
    afterglow = afterglow,
    // Das Ziel der Folgephase steht im Halten fest halb (Zielgerade 3.0, §2b).
    nextTo = nextTo,
    nextAims = nextAims,
    heldBefore = heldBefore,
    heldMs = heldMs,
    nextMs = nextMs,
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
    val penShown = style == BreathFormStyle.CURVE_PEN && rhythm != null
    // Glutkugel: mittig und ganz zu sehen – „leer“ ist der Kern, unten wie oben; nichts blendet in den Grund aus.
    val disc = style == BreathFormStyle.EMBER_BALL
    // Glut-Welle (auch die Kurve ohne Rhythmus): der tragende Bogen oder zum Vergleich der Bogen 2.12.
    val wave = !disc && style != BreathFormStyle.LIGHT_PEBBLE && !penShown
    val before = look.ember == EmberShape.ARC_BEFORE
    val sized = when (size) {
        BreathFormSize.STAGE -> modifier.fillMaxWidth().aspectRatio(STAGE.w / STAGE.h)
        BreathFormSize.SMALL -> modifier.size(AtemDimens.FormSmallWidth, AtemDimens.FormSmallWidth * (SMALL.h / SMALL.w))
        BreathFormSize.EXCERPT -> modifier.size(AtemDimens.FormExcerptWidth, AtemDimens.FormExcerptHeight)
        BreathFormSize.BAND -> modifier.fillMaxWidth().height(AtemDimens.FormBandHeight)
    }
    // Nur die Glut-Welle läuft auf der Bühne unten in den Grund aus (Tafel: Maske → transparent): Sie ist der Rand eines Kreises,
    // der tiefer liegt. Das Ausblenden beginnt immer unter ihrer Ruhelage ([EmberArc.fadeStart]). Kiesel und Kurve bleiben ganz
    // zu sehen – gerade unten, wo „leer“ ist (Eigentümer 2026-12-03: „wo unten das Ende ist“). Die Kurve blendet nur links und
    // rechts aus ([edge]).
    // Klein blendet der tragende Bogen ebenso aus: Sein Kreis trifft dort den unteren Rand im Bild, Rand und Glut enden sonst hart.
    val wide = size == BreathFormSize.STAGE || size == BreathFormSize.BAND
    // Klein und im Ausschnitt (Einstellungen, Tafel, Mini-Leiste) nie hart abgeschnitten (Entscheid des Eigentümers 2026-12-05,
    // Gate `FIGUR-GANZ`): Der Bogen läuft unten und zu beiden Seiten in den Grund aus, die Kurve zu beiden Seiten – wie auf der
    // Bühne, nur auch dort, wo der Kasten den Kreis sonst schnitte.
    val mini = size == BreathFormSize.SMALL || size == BreathFormSize.EXCERPT
    val fade = wave && (wide || (mini && !before))
    // Auf der Bühne und im Band ebenso, nur schmaler: Sie ist oft schmaler als das Fenster (die Form wächst und schrumpft mit dem
    // Platz, Entscheid 2026-12-05), und ein harter senkrechter Schnitt mitten im Bild wirkte kaputt; im Band (Stille einrichten,
    // Ende) lief der ruhende Bogen sonst hart in den Bildschirmrand (Prüfung 2026-12-05).
    val sides = wave && (mini || size == BreathFormSize.STAGE || size == BreathFormSize.BAND)
    val sideFade = if (mini) MINI_SIDE_FADE else STAGE_SIDE_FADE
    val edge = penShown
    val fadeStart = when {
        before -> if (size == BreathFormSize.STAGE) hubShape(look.hub).fadeStart else FADE_START
        size == BreathFormSize.BAND -> bandFadeStart(look)
        else -> emberArc(STAGE.w, STAGE.h, look).fadeStart
    }
    val probe = LocalFormProbe.current
    // Der träge Schein (Glut-Welle) lebt über die Phasen hinweg: Jeder Anker baut den Zeichen-Cache neu, ein Tiefpass darin begann
    // bei jedem Wechsel von vorn und sprang im Wendepunkt auf den Füllstand (Eigentümer 2026-12-05, „Übergang … schöner“).
    val halo = remember { Lagging() }
    Spacer(
        sized
            .clipToBounds()
            .graphicsLayer(compositingStrategy = if (fade || edge || sides) CompositingStrategy.Offscreen else CompositingStrategy.Auto)
            .clearAndSetSemantics {} // Abweichung A11Y-02: reine Zeichnung ohne Klick; die Phase sagt das Phasenwort
            .drawWithCache {
                val pebble = if (style == BreathFormStyle.LIGHT_PEBBLE) PebbleCache() else null
                val pen = if (style == BreathFormStyle.CURVE_PEN && rhythm != null) penCache(rhythm, edgeFade = edge) else null
                val glow = if (disc) DiscBrushes() else null
                val strokes = if (wave) waveStrokes(size) else null
                // Maße des Bogens je Größe und Aussehen einmal, nicht je Bild.
                val arc = if (wave && !before) (if (size == BreathFormSize.SMALL) SMALL else STAGE).let { emberArc(it.w, it.h, look) } else null
                val fadeBrush = Brush.verticalGradient(fadeStart to Color.Black, 1f to Color.Transparent)
                val sideBrush = Brush.horizontalGradient(0f to Color.Transparent, sideFade to Color.Black, 1f - sideFade to Color.Black, 1f to Color.Transparent)
                onDrawBehind {
                    val now = state()
                    probe?.invoke(now)
                    val pose = Pose(now, stillness, reduceMotion, look, style)
                    when {
                        pebble != null -> drawPebble(pebble, pose)
                        pen != null -> drawCurvePen(pen, pose)
                        glow != null -> drawEmberDisc(glow, pose)
                        strokes != null && before -> drawEmberWave(if (size == BreathFormSize.SMALL) SMALL else STAGE, pose, size, strokes)
                        strokes != null && arc != null -> drawEmberArc(arc, pose, size, strokes, halo.follow(pose, now.clockMs))
                    }
                    if (fade) drawRect(brush = fadeBrush, blendMode = BlendMode.DstIn)
                    if (sides) drawRect(brush = sideBrush, blendMode = BlendMode.DstIn)
                }
            },
    )
}

/** Klein und im Ausschnitt: so weit (Anteil der Breite) läuft der Bogen links und rechts in den Grund aus. */
private const val MINI_SIDE_FADE = 0.22f

/** Anteil der Breite, über den der Bogen auf der Bühne an beiden Seiten in den Grund ausläuft. */
private const val STAGE_SIDE_FADE = 0.08f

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
    val current = remember(rhythm, reduceMotion) { mutableStateOf(if (reduceMotion) RESTING else rhythm.formStateAt(0L)) }
    if (reduceMotion) return current
    LaunchedEffect(rhythm) {
        val start = withInfiniteAnimationFrameMillis { it }
        while (true) {
            withInfiniteAnimationFrameMillis { now -> current.value = rhythm.formStateAt(now - start) }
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
    var index = steps.lastIndex
    for (i in steps.indices) {
        val ms = steps[i].millis
        if (rest < ms) {
            index = i
            break
        }
        rest -= ms
    }
    val step = steps.getOrNull(index)
    // Das Licht der Ankündigung klingt über den Wechsel hinweg aus, auch vom Ende des Atemzugs in den nächsten (läuft im Kreis);
    // je Bild ohne Iterator, Lambda und Paar.
    val ago = announcedAgoInCycle(index)
    val inPhase = PhaseAnchor(
        step?.type,
        durationMs = step?.millis ?: 0L,
        elapsedMs = rest.coerceIn(0L, step?.millis ?: 0L),
        announcedAgoMs = ago,
        turnInMs = turnBefore(index + 1),
        turnOutMs = turnBefore(index),
    )
    val level = levelAt(millis)
    val any = steps.isNotEmpty()
    val held = any && previews(typeAt(index - 1), millisAt(index - 1))
    return BreathFormState(
        fraction = level,
        phase = step?.type,
        cycleProgress = progress,
        phaseProgress = inPhase.progressAt(0L),
        phaseMs = inPhase.elapsedMs,
        ending = endingAt(inPhase, 0L),
        clockMs = millis,
        phaseLengthMs = step?.millis ?: 0L,
        target = step?.level?.to ?: level,
        from = step?.level?.from ?: level,
        aimBefore = any && aims(typeAt(index - 1), fromAt(index - 1), toAt(index - 1), millisAt(index - 1)),
        beforeRose = any && toAt(index - 1) > fromAt(index - 1),
        turn = turnAt(inPhase, 0L),
        turnInMs = inPhase.turnInMs,
        turnOutMs = inPhase.turnOutMs,
        nextTo = if (any) toAt(index + 1) else level,
        nextAims = any && aims(typeAt(index + 1), fromAt(index + 1), toAt(index + 1), millisAt(index + 1)),
        heldBefore = held,
        heldMs = if (held) millisAt(index - 1) else 0L,
        nextMs = if (any) millisAt(index + 1) else 0L,
    )
}

/**
 * Lage der Figur in diesem Bild: Zustand, Stille 0…1, Bewegung reduziert, Aussehen ([SessionLook]). `internal` nur für den
 * `EmberArcTest` (Licht stetig in Wert und Steigung an jeder Phasengrenze).
 */
internal class Pose(
    state: BreathFormState,
    val still: Float,
    val reduceMotion: Boolean,
    val look: SessionLook,
    style: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
) {
    /**
     * Die losgelassene Lage ([BreathFormState.released]: Tipp im offenen Halten, Beenden mitten in der Phase) und wie weit ihr Licht
     * noch wirkt, 1 → 0 über [AtemMotion.Release] (1 − smootherstep: am Anfang ohne Steigung, so übernimmt es ihr Tempo). Ihre Lichter
     * zählen zu denen dieser Phase – Wärme, Schwall, Halten, Rand, und im Nachklang die Ziel-Scheine –, statt in einem Bild abzureißen
     * (§2b-4, W7). Reduziert steht je Phase ein Bild, dort keine.
     */
    private val rel: Pose? = state.released?.takeIf { !reduceMotion }?.let { Pose(it, still, false, look, style) }
    private val relShare: Float = if (rel != null) 1f - smootherstep(state.phaseMs.toFloat() / AtemMotion.Release) else 0f

    /**
     * Halten-Bewegung (Eigentümer 2026-12-09, [SessionLook.holdMove]): so weit liegt die Figur gerade neben dem Füllstand des Kerns –
     * am Ende eines festen Haltens geneigt in die Folgephase, in ihr mit dem Schwung, den sie mitbrachte ([holdLeanAt]); wer dabei
     * beendet, sieht die Neigung mit dem Licht ausklingen. In der Stille und reduziert keine: Die Lage im Halten steht. Wie weit, hängt
     * an der Figur ([holdLeanOf]).
     */
    val lean: Float = (holdLeanAt(state, look.holdMove, reduceMotion, holdLeanOf(style)) + (rel?.lean ?: 0f) * relShare) * (1f - still)

    val fraction = (state.fraction + lean).coerceIn(0f, 1f)
    val progress = state.cycleProgress
    val phaseProgress = state.phaseProgress.coerceIn(0f, 1f)

    /** Halten (nicht in der Stille): 1 hält, 0 nicht. */
    val hold = if (state.phase == PhaseType.HOLD_FULL || state.phase == PhaseType.HOLD_EMPTY) 1f - still else 0f

    /**
     * Langsames Schimmern 0…1 (Glutkugel, wie der Kreis von 2.x): ein Auf und Ab in [AtemMotion.Shimmer] an der laufenden Uhr,
     * nie ganz dunkel ([SHIMMER_LOW]); bei reduzierter Bewegung oder abgeschaltet ([SessionLook.shimmer]) steht es auf 1.
     */
    val shimmer = if (reduceMotion || !look.shimmer) {
        1f
    } else {
        SHIMMER_LOW + (1f - SHIMMER_LOW) * (HALF - HALF * cos(2.0 * PI * state.clockMs / AtemMotion.Shimmer.toDouble()).toFloat())
    }

    /**
     * Richtung des Atems als Wärme −1…1: ein wird wärmer und heller, aus kühlt. Am Anfang und am Ende der Phase 0 ([sinSquared] über
     * die Phase), damit an keinem Wechsel etwas springt – weder der Wert noch sein Tempo (bis 2026-12-07 ein Sinusbogen: Knick an
     * jeder Haltegrenze, Zielgerade 3.0, A8).
     */
    val warmth: Float = when (state.phase) {
        PhaseType.INHALE, PhaseType.INHALE_TOP_UP -> 1f
        PhaseType.EXHALE -> -1f
        else -> 0f
    } * sinSquared(phaseProgress) * (1f - still) + (rel?.warmth ?: 0f) * relShare

    /**
     * Form des Seufzer-Schwalls in diesem Bild 0…1 ([surgeAt]), in [AtemMotion.SurgeOnset] weich angesetzt ([surgeProgressAt]; reduziert
     * steht das Bild der Phase, dort ohne Ansatz); außerhalb des Nachatmens 0.
     */
    val surgeShape: Float = if (state.phase == PhaseType.INHALE_TOP_UP) {
        surgeAt(if (reduceMotion) phaseProgress else surgeProgressAt(state.phaseMs, state.phaseLengthMs))
    } else {
        0f
    } + (rel?.surgeShape ?: 0f) * relShare

    /** Nachschub des Seufzers 0…1: ein kurzer Schwall nach oben am Anfang des Nachatmens ([surgeShape]); reduziert keiner. */
    val surge: Float = if (!reduceMotion) look.sighSurge * surgeShape else 0f

    /** Glimmen 0…1, langsam auf und ab; bei reduzierter Bewegung steht es halb. */
    val glow = if (reduceMotion) HALF else (HALF - HALF * cos(2.0 * PI * state.phaseMs / AtemMotion.HoldGlow.toDouble()).toFloat())

    /**
     * Hülle des Glimmens beim Halten 0…1: am Anfang und am Ende des Haltens 0 ([sinSquared] über die Phase, ohne Knick an der
     * Haltegrenze – bis 2026-12-07 ein Sinusbogen, die Kugel dunkelte ab Haltebeginn schlagartig ab, A8; offenes Halten blendet über
     * die erste Periode ein) – nichts springt.
     */
    private val holdEnvelope = if (hold > 0f) {
        hold * if (state.open) (state.phaseMs / AtemMotion.HoldGlow.toDouble()).toFloat().coerceIn(0f, 1f) else sinSquared(phaseProgress)
    } else {
        0f
    }

    /** Ein festes Halten (mit Dauer, nicht offen, nicht in der Stille). */
    private val fixedHold = hold > 0f && !state.open && state.phaseLengthMs > 0L

    /**
     * Verglimmt dieses Halten (Zielgerade 3.0, §2b, V1; [HoldLook.HANDOVER])? Dann steigt das Licht der Ankunft in [AtemMotion.HoldRise]
     * und kühlt bis zum Ende aus ([holdFadeAt]) – statt des Pulses, dessen Gipfelzahl an der Dauer hing und dessen letzter Gipfel 1–2 s
     * vor dem Ende lag („lässt nach“ statt „gleich vorbei“). Offenes Halten pulsiert weiter, reduziert steht das Bild wie bisher.
     */
    private val fades = fixedHold && look.hold == HoldLook.HANDOVER && !reduceMotion

    /** Tal des Glimmens beim Halten 0…1 (Glutkugel): 1, wo das Glimmen am dunkelsten ist; beim Verglimmen keines. */
    val holdDip: Float = (if (fades) 0f else holdEnvelope * (1f - glow)) + (rel?.holdDip ?: 0f) * relShare

    /** Gipfel des Glimmens beim Halten 0…1 (Glut-Welle): 1, wo der Schein am hellsten glimmt; beim Verglimmen sein Auskühlen. */
    val holdPeak: Float = (if (fades) hold * holdFadeAt(state.phaseMs, state.phaseLengthMs) else holdEnvelope * glow) + (rel?.holdPeak ?: 0f) * relShare

    /**
     * „Sammeln + Lehnen“ ([HoldMove.GATHER], nur Prüfstand): 0…1, wie weit sich das Licht vor dem Lehnen zusammenzieht ([holdGatherAt]) –
     * der Rand hellt kaum merklich auf, der Schein zieht sich an ihn heran; die Lage bleibt dabei stehen.
     */
    val gather: Float = (holdGatherAt(state, look.holdMove, reduceMotion) + (rel?.gather ?: 0f) * relShare) * (1f - still)

    /** Ein Ausatmen, das leer landet und lang genug für ein ruhiges Nachsetzen ist (Glut-Welle, [settles], [settleAt]). */
    val lands = settles(state.phase, state.target, state.phaseLengthMs)

    /** Nachsetzen der Glut-Welle in diesem Bild ([settleAt]); beim Beenden kurz vor dem Landen klingt es aus, statt hochzuspringen. */
    val landing: Float = (if (lands && look.settle && !reduceMotion) settleAt(phaseProgress) else 0f) + (rel?.landing ?: 0f) * relShare

    /** Noch vorbei bis zum Wechsel (ms); ohne feste Dauer keiner (Vorschein der Glut-Welle). */
    val leftMs = if (state.phaseLengthMs > 0L) (state.phaseLengthMs - state.phaseMs).coerceAtLeast(0L) else Long.MAX_VALUE

    /** Dauer der Phase (ms), 0 ohne feste Dauer. */
    val lengthMs = state.phaseLengthMs

    /**
     * Licht der Vorankündigung am Rand ([SessionLook.announce]): ab Werk nur an der Umkehr, symmetrisch um den Wechsel ([BreathFormState.turn],
     * [AtemAlpha.FormTurn]); zum Vergleich wie bisher am Ende jeder Phase ([BreathFormState.ending], [AtemAlpha.FormAnnounce]) oder keines.
     */
    val announceLight: Float = when (look.announce) {
        Announce.TURN -> state.turn * AtemAlpha.FormTurn
        Announce.EVERY_PHASE -> state.ending * AtemAlpha.FormAnnounce
        Announce.OFF -> 0f
    } + (rel?.announceLight ?: 0f) * relShare

    /**
     * Wie hell der Rand gerade über der Grundfarbe leuchtet: Nachatmen (steigt rasch an, klingt bis zu seinem Ende ab, [surgeShape]),
     * Vorankündigung um die Umkehr ([announceLight]), Glimmen oder Verglimmen beim Halten. Jeder Teil
     * ist an beiden Enden seiner Phase stetig – keiner springt an einem Wechsel (Eigentümer 2026-12-05; vorher setzte das Nachatmen
     * mit vollem Licht ein, und das Glimmen riss am Ende des Haltens ab). Gemischt als weiche Summe ([softSum]), nicht als Maximum:
     * Wo sich zwei Kurven kreuzten, knickte das Licht (Zielgerade 3.0, A6, W6).
     */
    val accent: Float = softSum(
        surgeShape * AtemAlpha.FormAccent,
        announceLight,
        softSum(holdPeak * AtemAlpha.FormHoldGlow, gather * AtemAlpha.HoldGather, 0f),
    ) * (1f - still)

    /** Außerhalb des Atemzugs der Kurve mit Stift (Wim Hof nach den Atemzügen). */
    val inRhythm = state.inRhythm

    /**
     * Beendet mitten in der Phase: Der Nachklang zeigt kein eigenes Ziel (W12), seine Ziel-Scheine sind die der losgelassenen Phase – an
     * ihren Orten, ausklingend ([relShare]). Vorher verblasste ihr Ziel an der Lage der Figur, und das nächste Ziel riss ab.
     */
    private val aimsOf: Pose? = rel?.takeIf { state.afterglow }

    /** Ziel-Schein: Füllstand am Ziel der Phase und an ihrem Anfang (dort verblasst das Ziel der Phase davor). */
    val aimTo: Float = aimsOf?.aimTo ?: state.target.coerceIn(0f, 1f)
    val aimFrom: Float = aimsOf?.aimFrom ?: state.from.coerceIn(0f, 1f)

    /** Die Phase hebt den Füllstand: Ihr Ziel liegt außen (Glutkugel: Hof hinter der Scheibe), sonst innen (Schimmer darüber). */
    val aimRises: Boolean = aimsOf?.aimRises ?: (aimTo > aimFrom)

    /** Die Phase davor hob den Füllstand: Auf dieser Seite verblasst ihr Schein (an [aimFrom]) – wie sie ihn zeigte, nichts springt. */
    val aimFromRose: Boolean = aimsOf?.aimFromRose ?: state.beforeRose

    /** Die Phase zeigt ihr Ziel ([aims]); der Nachklang nie – nach dem Ende kommt nichts mehr, das alte Ziel verblasst nur (W12). */
    private val aimShows = !state.afterglow && aims(state.phase, state.from, state.target, state.phaseLengthMs)

    /**
     * Führt die Phase in derselben Richtung weiter als die davor, die ihr Ziel zeigte (Nachatmen des Seufzers über die erste Spitze),
     * wandert das Ziel von dort weiter, in voller Stärke und der Figur voraus ([aimGlideAt]), statt überzublenden: Ein neuer Schein,
     * der erst einblendet, stünde erst, wenn die Figur schon fast da ist (Prüfung 2026-12-05: beim Seufzer nie vor ihr zu sehen).
     */
    private val aimGlides = aimShows && state.aimBefore && !reduceMotion && state.beforeRose == aimRises

    /**
     * Zeigt dieses feste Halten das Ziel der Folgephase (Zielgerade 3.0, §2b, V2; [HoldLook.HANDOVER], [HoldLook.NEXT])? Es taucht über
     * das Halten auf, im letzten Drittel merklich ([holdNextAt]) – das Kommende zeigt das Ende, nicht die verstrichene Zeit.
     */
    private val previewsNext = fixedHold && look.hold != HoldLook.PULSE && !state.afterglow && state.nextAims && previews(state.phase, state.phaseLengthMs)

    /** Stand das Ziel dieser Phase an ihrem Anfang schon (V2 im Halten davor)? Dann blendet es nicht neu ein, es steht. */
    private val previewed = state.heldBefore && look.hold != HoldLook.PULSE

    /** Vorlauf an der Umkehr ([AimSwell.LEAD]): Das nächste Ziel glimmt vor ihr an und wächst danach von dort weiter. */
    private val leads = look.swell == AimSwell.LEAD && !reduceMotion

    /** So weit steht das Ziel dieser Phase an ihrem Anfang schon: ganz nach V2, angeglommen nach einer Umkehr mit Vorlauf, sonst nicht. */
    private val aimStart = when {
        previewed -> 1f
        leads && state.turnOutMs > 0L -> AtemAlpha.AimLead
        else -> 0f
    }

    /**
     * Einblenden des neuen Ziels 0…1 am Anfang der Phase ([aimInAt]) von [aimStart] aus; reduziert steht es (der Wechsel blendet als Ganzes
     * über).
     */
    private val aimIn = if (reduceMotion || aimGlides) {
        1f
    } else {
        // „Nacheinander“ (Prüfstand): erst die Ankündigung am Rand, dann das neue Ziel – bis dahin steht es, wo der Vorlauf es ließ.
        val wait = if (look.aimChange == AimChange.STAGGER) state.turnOutMs else 0L
        aimStart + (1f - aimStart) * aimInAt(look.aimChange, state.phaseMs - wait, state.phaseLengthMs - wait)
    }

    /**
     * Verblassen des alten Ziels 1…0 am Anfang der Phase ([aimOutAt]), seit 2026-12-07 nicht mehr an das Einblenden gekoppelt (W2). Im
     * Nachklang so lange wie im Lauf, nicht in der halben Zeit seines kurzen Ankers (bis 2026-12-07 350 ms, A13).
     */
    private val aimOut = aimOutAt(look.aimChange, state.phaseMs, if (state.afterglow) 0L else state.phaseLengthMs)
    private val aimBase = look.aim * (1f - still)

    /** So weit ist das Ziel vom Anfang der Phase zu ihrem Ende gewandert 0…1: 1, außer es wandert ([aimGlides]). */
    val aimShift: Float = aimsOf?.aimShift ?: if (aimGlides) aimGlideAt(state.phaseMs, state.phaseLengthMs) else 1f

    /** Wo der Schein am Ziel gerade steht: am Ziel der Phase, beim Wandern auf dem Weg dorthin. */
    val aimAt: Float = lerp(aimFrom, aimTo, aimShift)

    /**
     * Aufgehen beim Ankommen ([aimGlow]); reduziert keines – dort steht ein Bild der Phase, nicht die Figur am Ziel (die Glut-Welle
     * steht dann auf halber Höhe, ein aufgegangener Schein meldete ein Ankommen, das es nicht gibt).
     */
    private fun arrive(level: Float) = if (reduceMotion) 1f else aimGlow(fraction, level)

    /** Stärke des Scheins am Ziel (Alpha): blendet ein, geht beim Ankommen auf ([aimGlow]); 0, wo die Phase kein Ziel zeigt ([aims]). */
    val aimToAlpha: Float = when {
        aimsOf != null -> aimsOf.aimToAlpha * relShare
        aimShows -> aimBase * aimIn * arrive(aimAt)
        else -> 0f
    }

    /** Stärke des verblassenden Scheins am Ziel der Phase davor (am Anfang dieser, also an [aimFrom]); beim Wandern keiner. */
    val aimFromAlpha: Float = when {
        aimsOf != null -> aimsOf.aimFromAlpha * relShare
        state.aimBefore && !reduceMotion && !aimGlides -> aimBase * aimOut * arrive(aimFrom)
        else -> 0f
    }

    /** Restschein (Prüfstand, [AimSwell.ENDS]): leer und voll glimmen ständig leise mit ([AIM_ENDS_SHARE]). */
    val aimEndsAlpha = if (look.swell == AimSwell.ENDS) aimBase * AIM_ENDS_SHARE else 0f

    /** Ziel der Folgephase (Füllstand) und ob sie den Füllstand hebt (Glutkugel: Hof hinter der Scheibe, sonst Schimmer darüber). */
    val nextTo: Float = aimsOf?.nextTo ?: state.nextTo.coerceIn(0f, 1f)
    val nextRises: Boolean = aimsOf?.nextRises ?: (nextTo > aimTo)

    /**
     * Stärke des Scheins am Ziel der Folgephase, bevor sie beginnt: im festen Halten taucht es auf ([previewsNext], reduziert steht es
     * halb), vor einer Umkehr glimmt es in der Hälfte ihres Fensters vor ihr an ([leads], [AtemAlpha.AimLead]). Am Wechsel übernimmt
     * [aimToAlpha] mit genau diesem Wert ([aimStart]) – nichts springt. Sonst 0.
     */
    val nextAimAlpha: Float = when {
        aimsOf != null -> aimsOf.nextAimAlpha * relShare

        previewsNext -> aimBase * (if (reduceMotion) HALF else holdNextAt(state.phaseMs, state.phaseLengthMs)) * arrive(nextTo)

        leads && state.phaseLengthMs > 0L && state.turnInMs > 0L && state.nextAims && !state.afterglow ->
            aimBase * AtemAlpha.AimLead * leadAt(state.phaseLengthMs - state.phaseMs, state.turnInMs) * arrive(nextTo)

        else -> 0f
    }
}

/**
 * Einblenden des Ziel-Scheins 0…1 nach [phaseMs] in der Phase: weich (Kosinus) über [AtemMotion.AimFade], bei kurzen Phasen ([lengthMs])
 * über ihre erste Hälfte. Der Schein des alten Ziels blendet im selben Maß aus – an der Grenze springt nichts.
 */
internal fun aimFadeIn(phaseMs: Long, lengthMs: Long): Float {
    val window = (if (lengthMs > 0L) minOf(AtemMotion.AimFade.toLong(), lengthMs / 2) else AtemMotion.AimFade.toLong()).coerceAtLeast(1L)
    return HALF - HALF * cos(PI * (phaseMs.toFloat() / window).coerceIn(0f, 1f)).toFloat()
}

/**
 * Einblenden des neuen Ziels 0…1 nach [phaseMs] in einer Phase von [lengthMs] (Zielgerade 3.0, W1, E4): wie bisher ([aimFadeIn]) oder
 * Kosinus² über [aimWindow] – gleichmäßig fürs Auge: Ein Kosinus in Alpha zeigte nach 30 % der Zeit schon 38 % des Lichts und war
 * genau in der Umkehr am steilsten. An beiden Enden ohne Steigung.
 */
internal fun aimInAt(change: AimChange, phaseMs: Long, lengthMs: Long): Float {
    if (change == AimChange.BEFORE) return aimFadeIn(phaseMs, lengthMs)
    val e = smoothCos(phaseMs / aimWindow(change, AtemMotion.AimIn, lengthMs))
    return e * e
}

/**
 * Verblassen des alten Ziels 1…0 nach [phaseMs] in der neuen Phase von [lengthMs] (0 = Nachklang, ganz; W2): wie bisher gegenläufig zum
 * Einblenden oder 1 − smootherstep über [aimWindow] – länger als das Einblenden, nicht mehr daran gekoppelt; am Anfang ohne Steigung
 * und ohne Beschleunigung, so klingt es nach, statt abzureißen.
 */
internal fun aimOutAt(change: AimChange, phaseMs: Long, lengthMs: Long): Float {
    if (change == AimChange.BEFORE) return 1f - aimFadeIn(phaseMs, lengthMs)
    val out = if (change == AimChange.STAGGER && lengthMs > 0L) AtemMotion.AimOutLong else AtemMotion.AimOut
    return 1f - smootherstep(phaseMs / aimWindow(change, out, lengthMs))
}

/**
 * Dauer (ms) eines Wechsels des Ziel-Scheins: weich [soft], mit dem Atem 30 % der Phase in [AtemMotion.AimBreathMin] …
 * [AtemMotion.AimBreathMax]; bei kurzen Phasen höchstens ihre erste Hälfte, ohne feste Dauer (Nachklang) [soft].
 */
private fun aimWindow(change: AimChange, soft: Int, lengthMs: Long): Float {
    if (lengthMs <= 0L) return soft.toFloat()
    val wanted = if (change == AimChange.BREATH) {
        (lengthMs * AIM_BREATH_SHARE).coerceIn(AtemMotion.AimBreathMin.toFloat(), AtemMotion.AimBreathMax.toFloat())
    } else {
        soft.toFloat()
    }
    return minOf(wanted, lengthMs / 2f).coerceAtLeast(1f)
}

/** „Mit dem Atem“: Der Ziel-Schein wechselt über diesen Teil der Phase. */
private const val AIM_BREATH_SHARE = 0.3f

/**
 * Vorlauf 0…1, [leftMs] vor einer Umkehr mit der halben Breite [turnMs]: Kosinus² über die Hälfte vor ihr, am Wechsel 1 und ohne
 * Steigung – danach wächst das Ziel von [AtemAlpha.AimLead] aus weiter ([aimInAt]).
 */
internal fun leadAt(leftMs: Long, turnMs: Long): Float {
    if (turnMs <= 0L || leftMs >= turnMs) return 0f
    val e = smoothCos(1f - leftMs.coerceAtLeast(0L).toFloat() / turnMs)
    return e * e
}

/**
 * Das nächste Ziel im festen Halten 0…1 (Zielgerade 3.0, §2b, V2): x^1,5 über das Halten (25 % → 0,13, 50 % → 0,35, 75 % → 0,65) –
 * kurzes Halten bleibt lesbar, im letzten Drittel steigt es merklich; am Ende 1, und die Folgephase übernimmt es, ohne neu einzublenden.
 */
internal fun holdNextAt(phaseMs: Long, lengthMs: Long): Float {
    if (lengthMs <= 0L) return 0f
    val x = (phaseMs.toFloat() / lengthMs).coerceIn(0f, 1f)
    return x.pow(HOLD_NEXT_EXPONENT)
}

private const val HOLD_NEXT_EXPONENT = 1.5f

/**
 * Verglimmen im festen Halten 0…1 (§2b, V1): steigt in [AtemMotion.HoldRise] (höchstens ein Fünftel des Haltens) weich an und kühlt
 * bis zum Ende aus – gleichmäßig, im letzten Fünftel weich auslaufend (eine Parabel, die das Tempo der Geraden übernimmt). So ist es
 * an beiden Grenzen 0 und ohne Steigung; der Prototyp lief linear aus und knickte am Ende.
 *
 * Ein Halten kürzer als ein Glimmen ([AtemMotion.HoldGlow], 4 s) glimmt im selben Maß schwächer: Die Stufen des Viloma (2 s) stiegen
 * sonst in 400 ms fast so hell wie die Ankündigung einer Umkehr, und Halten und Umkehr waren am Rand wieder kaum zu unterscheiden
 * (Zielgerade 3.0, A7; Review 2026-12-08).
 */
internal fun holdFadeAt(phaseMs: Long, lengthMs: Long): Float {
    if (lengthMs <= 0L) return 0f
    val rise = minOf(AtemMotion.HoldRise.toFloat(), lengthMs * HOLD_RISE_SHARE).coerceAtLeast(1f)
    val x = (phaseMs.toFloat() / lengthMs).coerceIn(0f, 1f)
    val cool = if (x <= HOLD_LAND_FROM) 1f - HOLD_COOL * x else HOLD_LAND * (1f - x) * (1f - x)
    val strength = (lengthMs.toFloat() / AtemMotion.HoldGlow).coerceAtMost(1f)
    return smoothstep(phaseMs / rise) * cool * strength
}

private const val HOLD_RISE_SHARE = 0.2f
private const val HOLD_LAND_FROM = 0.8f

// Gerade 1 − s·x bis HOLD_LAND_FROM, dann c·(1 − x)² bis 0: gleicher Wert und gleiches Tempo am Übergang (s = 2/(1 + a), c = s/(2(1 − a))).
private const val HOLD_COOL = 2f / (1f + HOLD_LAND_FROM)
private const val HOLD_LAND = HOLD_COOL / (2f * (1f - HOLD_LAND_FROM))

/**
 * Halten-Bewegung (Eigentümer 2026-12-09, [HoldMove]): Abstand der Figur zum Füllstand des Kerns in diesem Bild, 0 ohne.
 *
 * - **Im festen Halten** (ab 1,5 s, die Folgephase zeigt ihr Ziel – dasselbe Halten, das das nächste Ziel auftauchen lässt,
 *   [previews]): Die ersten 70 % steht die Figur still, im letzten Teil ([leanWindow]) neigt sie sich mit
 *   x² in die Richtung der Folgephase um [leanBy] (je Figur [amount], [holdLeanOf]) – am Ende mit dem Tempo 2 · [leanBy] / Fenster.
 * - **In der Folgephase** ([BreathFormState.heldMs]): Sie beginnt an der Neigung und mit genau diesem Tempo, kein Stopp, keine Delle. Dafür
 *   mischt sich ihre Kosinus-Kurve mit einem Anteil `a` von 1 − (1 − p)², der mit voller Steigung anfängt; beide enden ohne Steigung,
 *   beide steigen stetig, also läuft die Figur nie zurück. `a` bleibt unter [LEAN_CARRY_MAX] – darunter nimmt ihr Tempo nach dem Wechsel
 *   noch zu, statt erst abzufallen. Dafür neigt sich das Halten nur so weit, wie die Folgephase den Schwung übernehmen kann ([leanBy]:
 *   kurzes Halten vor langem Atmen neigt sich weniger).
 *   Das Nachatmen des Seufzers beginnt ohnehin mit Schwung; es übernimmt nur die Neigung.
 *
 * „Sammeln + Lehnen“ ([HoldMove.GATHER]) bewegt sich gleich; das Sammeln davor ist nur Licht ([holdGatherAt]).
 */
internal fun holdLeanAt(state: BreathFormState, move: HoldMove, reduceMotion: Boolean, amount: Float = HOLD_LEAN_WAVE): Float {
    if (move == HoldMove.OFF || reduceMotion || state.afterglow || state.open || state.phaseLengthMs <= 0L || amount <= 0f) return 0f
    if (state.phase == PhaseType.HOLD_FULL || state.phase == PhaseType.HOLD_EMPTY) {
        if (!state.nextAims || !previews(state.phase, state.phaseLengthMs)) return 0f
        val window = leanWindow(state.phaseLengthMs)
        val u = ((state.phaseMs - (state.phaseLengthMs - window)) / window).coerceIn(0f, 1f)
        return leanBy(state.target, state.nextTo, amount, window, state.nextMs) * u * u
    }
    if (state.heldMs <= 0L || !aims(state.phase, state.from, state.target, state.phaseLengthMs)) return 0f
    val by = leanBy(state.from, state.target, amount, leanWindow(state.heldMs), state.phaseLengthMs)
    val rest = state.target - state.from - by
    if (by == 0f || rest == 0f) return 0f
    val ease = BreathEase.of(state.phase)
    val p = state.phaseProgress.coerceIn(0f, 1f)
    val e = ease.at(p)
    // Steigung je Anteil der Phase, mit der das Halten endete (2 · by / Fenster je ms, mal die Dauer), als Anteil am Rest des Wegs.
    val carry = if (ease == BreathEase.IN_OUT) (by * state.phaseLengthMs / (leanWindow(state.heldMs) * rest)).coerceIn(0f, LEAN_CARRY_MAX) else 0f
    val swing = 1f - (1f - p) * (1f - p)
    val leaned = state.from + by + rest * ((1f - carry) * e + carry * swing)
    return leaned - (state.from + (state.target - state.from) * e)
}

/**
 * Neigung (Füllstand) am Ende eines Haltens bei [from] zur Folgephase nach [to]: [amount] (je Figur, [holdLeanOf]), höchstens
 * [HOLD_LEAN_PATH] ihres Wegs – und nur so weit, dass die Folgephase (Dauer [nextMs]) das Tempo am Ende der Neigung im Fenster
 * [windowMs] mit dem Anteil [LEAN_CARRY_MAX] übernehmen kann: Aus `a = by · L / (Fenster · (Weg − by)) ≤ a_max` folgt
 * `by ≤ a_max · Fenster · Weg / (L + a_max · Fenster)`. Halten und Folgephase rechnen mit denselben Werten, also mit derselben Neigung.
 */
private fun leanBy(from: Float, to: Float, amount: Float, windowMs: Float, nextMs: Long): Float {
    val path = kotlin.math.abs(to - from)
    if (path == 0f) return 0f
    val carried = if (nextMs > 0L) LEAN_CARRY_MAX * windowMs * path / (nextMs + LEAN_CARRY_MAX * windowMs) else path
    return kotlin.math.sign(to - from) * minOf(amount, HOLD_LEAN_PATH * path, carried)
}

/**
 * Neigung am Haltende je Figur (Anteil des Hubs, Prüfung 2026-12-09): so weit, dass sich ihr Rand auf der Bühne um etwa 3–4 dp bewegt
 * – gemessen bei 390 × 220 dp: Glut-Welle 3 % ≈ 4 dp am Scheitel, Glutkugel 6 % ≈ 3,3 dp am Rand (voll; leer mehr), Lichtkiesel 15 %
 * ≈ 2,7 dp an der Oberkante und dazu in der Breite (mit 3 % wären es 1,7 und 0,7 dp gewesen, kaum zu sehen). Die Kurve mit Stift
 * neigt sich nicht: Ihr Punkt läuft auf dem Band, das den Weg voraus schon zeigt.
 */
internal fun holdLeanOf(style: BreathFormStyle): Float = when (style) {
    BreathFormStyle.EMBER_WAVE -> HOLD_LEAN_WAVE
    BreathFormStyle.EMBER_BALL -> HOLD_LEAN_BALL
    BreathFormStyle.LIGHT_PEBBLE -> HOLD_LEAN_PEBBLE
    BreathFormStyle.CURVE_PEN -> 0f
}

/** Fenster (ms) der Neigung am Ende eines Haltens von [lengthMs]: die letzten [HOLD_LEAN_SHARE], höchstens [AtemMotion.HoldLeanMax]. */
private fun leanWindow(lengthMs: Long): Float = minOf(lengthMs * HOLD_LEAN_SHARE, AtemMotion.HoldLeanMax.toFloat()).coerceAtLeast(1f)

/**
 * „Sammeln + Lehnen“ (Eigentümer 2026-12-09, kritisch: „Wenn es weiter in die ehemalige Richtung ausholt, wirkt es wie die vorhergehende
 * Atembewegung“): 0…1, wie weit sich das Licht gerade sammelt. Nach einem Ruhemoment (das Halten steht, das Licht verglimmt) steigt es
 * direkt vor der Neigung über [AtemMotion.HoldGather] (höchstens [HOLD_GATHER_SHARE] des Haltens) weich an und löst sich während der
 * Neigung ([leanWindow]) bis zum Wechsel weich auf – an beiden Enden ohne Steigung. Die Lage bewegt sich dabei nicht, schon gar nicht in
 * die bisherige Richtung; nur [HoldMove.GATHER], nur ein festes Halten, das sich neigt.
 */
internal fun holdGatherAt(state: BreathFormState, move: HoldMove, reduceMotion: Boolean): Float {
    if (move != HoldMove.GATHER || reduceMotion || state.afterglow || state.open || state.phaseLengthMs <= 0L) return 0f
    if (state.phase != PhaseType.HOLD_FULL && state.phase != PhaseType.HOLD_EMPTY) return 0f
    if (!state.nextAims || !previews(state.phase, state.phaseLengthMs)) return 0f
    val window = leanWindow(state.phaseLengthMs)
    val gather = minOf(state.phaseLengthMs * HOLD_GATHER_SHARE, AtemMotion.HoldGather.toFloat()).coerceAtLeast(1f)
    val leanFrom = state.phaseLengthMs - window
    val t = state.phaseMs.toFloat()
    return if (t < leanFrom) smoothstep((t - (leanFrom - gather)) / gather) else 1f - smoothstep((t - leanFrom) / window)
}

/** Neigung am Haltende der Glut-Welle: Anteil des Hubs (leer → voll), [holdLeanOf]. */
private const val HOLD_LEAN_WAVE = 0.03f

/** … der Glutkugel. */
private const val HOLD_LEAN_BALL = 0.06f

/** … des Lichtkiesels. */
private const val HOLD_LEAN_PEBBLE = 0.15f

/** … höchstens dieser Anteil des Wegs der Folgephase (Stufen des Viloma: ein Drittel des Hubs). */
private const val HOLD_LEAN_PATH = 0.25f

/** Die Neigung liegt im letzten Teil des Haltens (die ersten 70 % steht die Figur still). */
private const val HOLD_LEAN_SHARE = 0.3f

/** Das Sammeln liegt direkt davor, höchstens in diesem Teil des Haltens. */
private const val HOLD_GATHER_SHARE = 0.2f

/** Höchster Anteil der Schwung-Kurve in der Folgephase: darunter wird ihr Tempo nach dem Wechsel zuerst noch größer (keine Delle). */
private const val LEAN_CARRY_MAX = 0.6f

/** Kosinus-Verlauf 0…1 (½ − ½ cos πx), an beiden Enden ohne Steigung. */
private fun smoothCos(x: Float): Float = HALF - HALF * cos(PI * x.coerceIn(0f, 1f)).toFloat()

/** smoothstep 3x² − 2x³ 0…1. */
private fun smoothstep(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

/** smootherstep 6x⁵ − 15x⁴ + 10x³ 0…1: an beiden Enden ohne Steigung und ohne Beschleunigung (Minimum-Jerk). */
private fun smootherstep(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * c * (c * (c * 6f - 15f) + 10f)
}

/**
 * Wandern des Ziels 0…1 nach [phaseMs] in einer Phase von [lengthMs], die in derselben Richtung weiterführt: rasch am Anfang, weich
 * am Ende (Sinus), über ein Drittel der Phase, höchstens [AtemMotion.AimFade] – so bleibt es der Figur voraus, die beim Nachatmen
 * ebenfalls rasch anzieht. Am Anfang 0 (das Ziel steht, wo die Phase davor es zeigte), danach 1.
 */
internal fun aimGlideAt(phaseMs: Long, lengthMs: Long): Float {
    val window = (if (lengthMs > 0L) minOf(AtemMotion.AimFade.toLong(), lengthMs / AIM_GLIDE_SHARE) else AtemMotion.AimFade.toLong()).coerceAtLeast(1L)
    return sin(PI / 2 * (phaseMs.toFloat() / window).coerceIn(0f, 1f)).toFloat()
}

/** Das Ziel wandert über diesen Teil der Phase (ein Drittel). */
private const val AIM_GLIDE_SHARE = 3L

/**
 * Aufgehen des Ziel-Scheins: 1, solange die Figur ([fraction]) fern ist, bis 1 + [AtemAlpha.AimArrive], wenn sie in ihm steht ([level]);
 * weich über die letzten [AIM_NEAR] des Wegs. Stetig über den Wechsel: Der alte Schein steht noch aufgegangen, wo die Figur gerade ankam.
 */
internal fun aimGlow(fraction: Float, level: Float): Float {
    val near = (1f - kotlin.math.abs(fraction - level) / AIM_NEAR).coerceIn(0f, 1f)
    return 1f + AtemAlpha.AimArrive * (HALF - HALF * cos(PI.toFloat() * near))
}

/** So nah (Anteil des Hubs) muss die Figur ihrem Ziel kommen, damit der Schein aufgeht. */
private const val AIM_NEAR = 0.25f

/** Restschein (Prüfstand): So stark wie das Ziel glimmen leer und voll ständig mit (bis 2026-12-07 die Hälfte – zu viel, Recherche 10–20 %). */
private const val AIM_ENDS_SHARE = 0.15f

/**
 * Verlauf des Ziel-Scheins im Einheitskreis ([UNIT_RADIUS]), einmal je Figur angelegt: eine Kosinus-Glocke in [color] um den Rand des
 * Ziels, [width] (Anteil seines Radius) nach außen und [inner] nach innen – ohne Kante, kein Strich. Gezeichnet mit dem Radius des
 * Ziels mal (1 + [width]) ([drawAim]).
 */
private fun aimRing(width: Float, inner: Float = width, color: Color = AtemColors.Ember): Brush {
    val reach = 1f + width
    val peak = 1f / reach
    val half = width / reach
    val halfIn = inner / reach
    return Brush.radialGradient(
        0f to color.copy(alpha = 0f),
        peak - halfIn to color.copy(alpha = 0f),
        peak - halfIn * 2f / 3f to color.copy(alpha = AIM_BELL_LOW),
        peak - halfIn / 3f to color.copy(alpha = AIM_BELL_HIGH),
        peak to color,
        peak + half / 3f to color.copy(alpha = AIM_BELL_HIGH),
        peak + half * 2f / 3f to color.copy(alpha = AIM_BELL_LOW),
        1f to color.copy(alpha = 0f),
        center = Offset.Zero,
        radius = UNIT_RADIUS,
    )
}

// Kosinus-Glocke in sieben Stützen: bei einem und zwei Dritteln der Breite.
private const val AIM_BELL_HIGH = 0.75f
private const val AIM_BELL_LOW = 0.25f

/** Der Ziel-Schein ([aimRing] mit [width]) um [center], Halbachsen [rx] × [ry] des Ziels, mit [alpha]. */
private fun DrawScope.drawAim(brush: Brush, center: Offset, rx: Float, ry: Float, width: Float, alpha: Float) {
    if (alpha <= 0f || rx <= 0f || ry <= 0f) return
    val reach = 1f + width
    withTransform({
        translate(center.x, center.y)
        scale(rx * reach / UNIT_RADIUS, ry * reach / UNIT_RADIUS, pivot = Offset.Zero)
    }) {
        drawCircle(brush, radius = UNIT_RADIUS, center = Offset.Zero, alpha = alpha.coerceAtMost(1f))
    }
}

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

/**
 * Weg durch den Seufzer-Schwall 0…1 ([surgeAt]) nach [phaseMs] in einem Nachatmen von [lengthMs]: Die Zeit des Schwalls läuft über
 * [AtemMotion.SurgeOnset] weich an (quadratisch, ihr Tempo wächst von 0 auf das volle), danach gleichmäßig, und endet mit der Phase.
 * [surgeAt] steigt am Anfang mit voller Geschwindigkeit; so springt das Tempo nicht in einem Bild von 0 auf den Höchstwert (A5, W8). Ein
 * weicher Ansatz über die Zeit statt über die Stärke: Die Stärke mal smoothstep holte den Rückstand mit 40 % mehr Tempo auf.
 */
internal fun surgeProgressAt(phaseMs: Long, lengthMs: Long): Float {
    if (lengthMs <= 0L) return 0f
    val p = (phaseMs.toFloat() / lengthMs).coerceIn(0f, 1f)
    val onset = (AtemMotion.SurgeOnset.toFloat() / lengthMs).coerceAtMost(HALF)
    val warped = if (p < onset) p * p / (2f * onset) else p - onset / 2f
    return warped / (1f - onset / 2f)
}

/** sin²(π · [progress]) 0…1: ein Bogen über die Phase, an beiden Enden 0 und ohne Steigung – stetig in Wert und Tempo (A8). */
internal fun sinSquared(progress: Float): Float {
    val s = sin(PI.toFloat() * progress.coerceIn(0f, 1f))
    return s * s
}

/**
 * Weiche Summe mit Deckel 1 − (1 − a)(1 − b)(1 − c) der Lichter am Rand (W6): Wo nur eines leuchtet, ist es genau dieses; wo zwei
 * zugleich leuchten, etwas mehr als das hellere, nie über 1. Anders als das Maximum knickt sie nicht, wo sich zwei Kurven kreuzen (A6).
 */
internal fun softSum(a: Float, b: Float, c: Float): Float = 1f - (1f - a.coerceIn(0f, 1f)) * (1f - b.coerceIn(0f, 1f)) * (1f - c.coerceIn(0f, 1f))

/** Geometrie des Bogens 2.12 im Raster der Tafel: Bild [w] × [h], Mittelpunkt, Radius voll, Senkung in der Stille. */
private class WaveGeometry(val w: Float, val h: Float, val cx: Float, val cy: Float, val radius: Float, val stillDrop: Float)

// Bogen 2.12 (nur Prüfstand; Raster auch für den tragenden Bogen): Bühne: viewBox 390 × 220, Kreis r 100 × 4,2 um (195, 464); Stille translate(0 92) scale(1.6) im Kreismaß.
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
private class WaveStrokes(
    val rim: Stroke,
    val accent: Stroke,
    val halo: Brush,
    val fill: Brush,
    val arcHalo: Brush,
    val arcWarm: Brush,
    val arcCool: Brush,
    val aim: Brush,
) {
    /** Lage des Bogens 2.12 in diesem Bild, je Bild neu beschrieben ([waveFrame]). */
    val frame = WaveFrame()
}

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
        fill = fillOf(AtemColors.Ember, FILL_IN, FILL_MID),
        // Der tragende Bogen hat einen kleineren Kreis: Schein und Glutmasse reichen so weit wie beim Bogen 2.12 (in Punkten der
        // Bühne), nicht im selben Anteil des Radius – sonst würden sie schmal. Er mischt den Verlauf je nach Wärme: leer und beim
        // Ausatmen kupfern, voll und beim Einatmen Glut.
        arcHalo = Brush.radialGradient(
            ARC_HALO_IN to AtemColors.Ember.copy(alpha = 0f),
            ARC_HALO_PEAK to AtemColors.Ember.copy(alpha = AtemAlpha.FormHalo),
            1f to AtemColors.Ember.copy(alpha = 0f),
            center = Offset.Zero,
            radius = UNIT_RADIUS,
        ),
        arcWarm = fillOf(AtemColors.Ember, ARC_FILL_IN, ARC_FILL_MID),
        arcCool = fillOf(AtemColors.FigureMantleMid, ARC_FILL_IN, ARC_FILL_MID),
        aim = aimRing(AIM_ARC_WIDTH, inner = AIM_ARC_INNER),
    )
}

/**
 * Breite des Ziel-Scheins der Glut-Welle (Anteil des Radius): ein weicher Bogen über und unter dem Scheitel des Ziels. Nach außen
 * [AIM_ARC_WIDTH], damit er über dem vollen Scheitel im Bild bleibt (Schein, Mini-Leiste: FIGUR-GANZ), nach innen breiter
 * ([AIM_ARC_INNER]), damit er als Schimmer liest, nicht als zweiter Bogen (Prüfung 2026-12-05: symmetrisch 0,09 war eine klar
 * begrenzte Kopie des Bogens).
 */
private const val AIM_ARC_WIDTH = 0.08f
private const val AIM_ARC_INNER = 0.16f

/** Verlauf der Glutmasse unter dem Bogen in [color] (RN-NOTIZEN, Gradient rnA): innen bis [inner] leer, zum Rand hin dichter. */
private fun fillOf(color: Color, inner: Float, mid: Float): Brush = Brush.radialGradient(
    inner to color.copy(alpha = 0f),
    mid to color.copy(alpha = AtemAlpha.FormFillMid),
    1f to color.copy(alpha = AtemAlpha.FormFillRim),
    center = Offset.Zero,
    radius = UNIT_RADIUS,
)

// Tragender Bogen: Glutmasse ab 55 % des Radius (2.12: 72 % von 420, gleich tief bei zwei Drittel der Breite), Schein bis 10 %
// über den Rand (2.12: 6 % von 420), sein Gipfel am Rand.
private const val ARC_FILL_IN = 0.55f
private const val ARC_FILL_MID = 0.84f
private const val ARC_HALO_SCALE = 1.1f
private const val ARC_HALO_IN = 0.986f / ARC_HALO_SCALE
private const val ARC_HALO_PEAK = 1f / ARC_HALO_SCALE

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
 * Radius der Glutkugel (Atemfigur fühlbar, Eigentümer 2026-12-03; eigene Figur seit 2026-12-05): Bei leerer Lunge ([level] 0) ist sie immer der Kern,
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

/** Sammeln: So viel seiner Breite über die Scheibe hinaus gibt der Schein auf seinem Gipfel her (er zieht sich heran). */
private const val DISC_GATHER_REACH = 0.15f

/** Sammeln: So viel leiser wird der Schein außen (Glut-Welle und Glutkugel); sein Licht geht an den Rand. */
private const val GATHER_HALO = 0.25f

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
 * Verläufe der Glutkugel im Einheitskreis ([UNIT_RADIUS]), einmal je Figur angelegt und je Bild nur verschoben, skaliert und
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
    val still = disc(AtemColors.Still, AtemColors.Still)
    val aim = aimRing(AIM_DISC_WIDTH)

    // Hof für ein größeres Ziel: innen halb so hell, am Rand des Ziels voll, außen weich aus; liegt hinter der Scheibe.
    val aimHof = hofOf(DISC_HOF_PEAK)

    // Hof für das Ziel „voll“ (gezeichnet mit dem Radius des Bilds): Sein Gipfel liegt am Rand der vollen Scheibe, der Ausklang endet
    // vor dem Bildrand ([DISC_HOF_FULL_END]) – sonst trügen kleine Figuren an ihrem Rand Licht (FIGUR-GANZ).
    val aimHofFull = hofOf(DISC_HOF_FULL_PEAK, DISC_HOF_FULL_END)

    private fun hofOf(peak: Float, end: Float = 1f) = Brush.radialGradient(
        0f to AtemColors.Ember.copy(alpha = AIM_HOF_INNER),
        peak * AIM_HOF_INNER to AtemColors.Ember.copy(alpha = AIM_HOF_INNER),
        peak to AtemColors.Ember,
        peak + (end - peak) * 2f / 3f to AtemColors.Ember.copy(alpha = AIM_BELL_LOW),
        end to AtemColors.Ember.copy(alpha = 0f),
        center = Offset.Zero,
        radius = UNIT_RADIUS,
    )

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
 * Glutkugel, eine ganze Glut-Scheibe (Eigentümer 2026-12-03, „Es soll GEFÜHLT werden“; bis 2026-12-05 die Glut-Welle): mittig,
 * wächst und schrumpft ([emberDiscRadius]). Größe und Licht tragen den Atem – ein wird die Scheibe größer, heller und wärmer, ihr Schein am Rand wächst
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
    // Sammeln (nur Prüfstand): Der Schein zieht sich an die Scheibe heran und wird außen leiser; die Scheibe hellt kaum merklich auf.
    val haloAlpha = AtemAlpha.DiscHalo * lerp(DISC_HALO_EMPTY, 1f, level) * pose.shimmer * awake * (1f - GATHER_HALO * pose.gather)
    val haloReach = DISC_HALO_REACH - (DISC_HALO_REACH - 1f) * DISC_GATHER_REACH * pose.gather
    drawUnitCircle(b.halo, center, minOf(radius * haloReach, maxRadius), alpha = haloAlpha)
    // Ziel-Schein, wenn sie wächst: ein weicher Hof in der Größe des Ziels hinter der Scheibe – sie wächst in ihn hinein.
    drawDiscAims(b, maxRadius, core, pose, behind = true)
    drawUnitCircle(b.cool, center, radius, alpha = light)
    drawUnitCircle(b.warm, center, radius, alpha = light * warmth)
    // Der Kern: immer gleich groß und glimmend – hier kommt das Ausatmen zur Ruhe.
    drawUnitCircle(b.light, center, kernel, alpha = AtemAlpha.DiscCore * pose.shimmer * awake)
    // Nachatmen, Vorankündigung, Schimmern des Haltens: Licht legt sich über die Scheibe.
    if (pose.accent > 0f) drawUnitCircle(b.light, center, radius, alpha = AtemAlpha.DiscBloom * pose.accent)
    // Ziel-Schein, wenn sie sinkt: ein weiter, weicher Schimmer um den Kern über der Scheibe, damit er in ihr zu sehen ist.
    drawDiscAims(b, maxRadius, core, pose, behind = false)
    if (pose.still > 0f) drawUnitCircle(b.still, center, radius, alpha = AtemAlpha.FormStillFill * pose.still)
}

/**
 * Die Ziel-Scheine der Glutkugel auf einer Seite: hinter der Scheibe ([behind], vor ihr gezeichnet) oder über ihr. Die Seite folgt
 * der Richtung der Phase, die das Ziel zeigt ([Pose.aimRises], [Pose.aimFromRose]) – nicht dem laufenden Füllstand: Am Ziel
 * angekommen (Füllstand gleich Ziel) wechselte sonst die Darstellung in einem Bild (Prüfung 2026-12-05: Blitz beim Ankommen).
 */
private fun DrawScope.drawDiscAims(b: DiscBrushes, maxRadius: Float, core: Float, pose: Pose, behind: Boolean) {
    if (pose.aimRises == behind) drawDiscAim(b, maxRadius, core, pose.aimAt, pose.aimToAlpha, behind)
    if (pose.aimFromRose == behind) drawDiscAim(b, maxRadius, core, pose.aimFrom, pose.aimFromAlpha, behind)
    // Das Ziel der Folgephase auf der Seite, auf der sie es zeigen wird: Am Wechsel wechselt nichts die Seite.
    if (pose.nextRises == behind) drawDiscAim(b, maxRadius, core, pose.nextTo, pose.nextAimAlpha, behind)
    if (pose.aimEndsAlpha > 0f) drawDiscAim(b, maxRadius, core, if (behind) 1f else 0f, pose.aimEndsAlpha, behind)
}

/**
 * Ziel-Schein der Glutkugel beim Füllstand [level]: außen ([behind]) ein Hof, dessen hellste Stelle genau auf dem Rand des Ziels
 * liegt und der nie über das Bild hinausreicht (keine Kante) – nahe „voll“ geht er stetig in den Hof des vollen Ziels über, dessen
 * Ausklang zwischen voller Scheibe und Bildrand liegt; innen ein weiter Schimmer um den Rand des Ziels, ebenfalls im Bild.
 */
private fun DrawScope.drawDiscAim(b: DiscBrushes, maxRadius: Float, core: Float, level: Float, alpha: Float, behind: Boolean) {
    if (alpha <= 0f) return
    val r = emberDiscRadius(level, maxRadius, core)
    val a = alpha.coerceAtMost(1f)
    if (!behind) {
        // Nie über das Bild hinaus: Reicht der Schimmer weiter, rückt er so weit nach innen, wie nötig.
        val ring = minOf(r, maxRadius / (1f + AIM_DISC_WIDTH))
        drawAim(b.aim, center, ring, ring, AIM_DISC_WIDTH, alpha)
        return
    }
    // Anteil des vollen Hofs: 0, solange der gewöhnliche Hof (Rand bei [DISC_HOF_PEAK]) ins Bild passt, 1 bei „voll“ – er wächst
    // mit der Scheibe und reicht bei „voll“ genau bis an den Bildrand.
    val full = ((r / maxRadius - DISC_HOF_PEAK) / (DISC_FULL - DISC_HOF_PEAK)).coerceIn(0f, 1f)
    if (full < 1f) drawUnitCircle(b.aimHof, center, minOf(r / DISC_HOF_PEAK, maxRadius), a * (1f - full))
    if (full > 0f) drawUnitCircle(b.aimHofFull, center, r / DISC_FULL, a * full)
}

/** Breite des Schimmers um ein kleineres Ziel der Glutkugel (Anteil seines Radius, nach innen und außen). */
private const val AIM_DISC_WIDTH = 0.3f

/** Der Hof eines größeren Ziels ist innen so hell (Anteil seines Gipfels am Rand des Ziels). */
private const val AIM_HOF_INNER = 0.6f

/** Der Rand des Ziels liegt bei diesem Anteil des Hofs; dahinter läuft er weich aus. */
private const val DISC_HOF_PEAK = 0.88f

/**
 * Hof des vollen Ziels (Anteil des Bildradius): Gipfel knapp innerhalb der vollen Scheibe ([DISC_FULL]) – durch ihren halb
 * durchsichtigen Rand zu sehen –, Ausklang bis hier, eine Bildpunktreihe vor dem Rand auch der kleinsten Mini-Leiste (FIGUR-GANZ).
 */
private const val DISC_HOF_FULL_PEAK = 0.95f
private const val DISC_HOF_FULL_END = 0.975f

/** Der helle Rand ist so viel breiter als der Rand. */
private const val ACCENT_WIDTH = 2.5f

/**
 * Lage des Bogens in diesem Bild: Mittelpunkt und Radius (Pixel). Einmal je Figur angelegt ([WaveStrokes.frame]) und je Bild neu
 * beschrieben ([waveFrame]) – keine Allokation je Bildtakt, auch nicht für die Ziel-Scheine.
 */
private class WaveFrame {
    var center = Offset.Zero
    var radius = 0f
}

private fun DrawScope.waveFrame(
    out: WaveFrame,
    geo: WaveGeometry,
    pose: Pose,
    size: BreathFormSize,
    level: Float = pose.fraction,
    still: Float = pose.still,
): WaveFrame {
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
    val scale = lerp(empty, 1f, level)
    out.center = Offset(offX + geo.cx * k, (lerp(cy, geo.cy + geo.stillDrop, still) - top) * k)
    out.radius = lerp(geo.radius * scale, geo.radius * WAVE_STILL_SCALE, still) * k
    return out
}

private fun DrawScope.drawEmberWave(geo: WaveGeometry, pose: Pose, size: BreathFormSize, strokes: WaveStrokes) {
    val f = waveFrame(strokes.frame, geo, pose, size)
    val center = f.center
    val radius = f.radius
    drawUnitCircle(strokes.halo, center, radius * HALO_SCALE)
    drawUnitCircle(strokes.fill, center, radius, alpha = lerp(1f, AtemAlpha.FormStillFill, pose.still))
    val rim = lerp(AtemColors.Ember, AtemColors.Still, pose.still)
    drawCircle(color = rim, radius = radius, center = center, style = strokes.rim)
    // Nachatmen, Vorankündigung, Glimmen: ein heller, breiterer Rand darüber.
    if (pose.accent > 0f) drawCircle(color = AtemColors.FigureLight, radius = radius, center = center, style = strokes.accent, alpha = pose.accent)
    // Ziel-Schein wie beim tragenden Bogen (Vergleich im Prüfstand).
    drawWaveAim(geo, pose, size, strokes, pose.aimAt, pose.aimToAlpha)
    drawWaveAim(geo, pose, size, strokes, pose.aimFrom, pose.aimFromAlpha)
    drawWaveAim(geo, pose, size, strokes, pose.nextTo, pose.nextAimAlpha)
    if (pose.aimEndsAlpha > 0f) {
        drawWaveAim(geo, pose, size, strokes, 0f, pose.aimEndsAlpha)
        drawWaveAim(geo, pose, size, strokes, 1f, pose.aimEndsAlpha)
    }
}

private fun DrawScope.drawWaveAim(geo: WaveGeometry, pose: Pose, size: BreathFormSize, strokes: WaveStrokes, level: Float, alpha: Float) {
    if (alpha <= 0f) return
    val f = waveFrame(strokes.frame, geo, pose, size, level, still = 0f)
    drawAim(strokes.aim, f.center, f.radius, f.radius, AIM_ARC_WIDTH, alpha)
}

/**
 * Der tragende Bogen der Glut-Welle im Raster [w] × [h] (Recherche 2026-12-05, Regeln 1–4): Scheitel bei leerer Lunge [restTop] –
 * die Ruhelage, immer gleich hoch – und bei voller [fullTop]; Radius des vollen Kreises [radius], bei leerer Lunge
 * [ARC_RADIUS_REST] davon. Das Ausblenden in den Grund beginnt bei [fadeStart] (Anteil der Höhe), immer unter der Ruhelage.
 */
internal class EmberArc(val w: Float, val h: Float, val restTop: Float, val fullTop: Float, val radius: Float, val fadeStart: Float) {
    /** Scheitel beim Füllstand [level]: linear, damit jede Stufe (Viloma) gleich weit hebt; unter 0 sinkt er (Nachsetzen). */
    fun top(level: Float): Float = lerp(restTop, fullTop, level)

    /** Radius beim Füllstand [level]: Der Kreis wächst mit – der Bogen wird höher und breiter wie eine aufgehende Sonne. */
    fun radius(level: Float): Float = radius * lerp(ARC_RADIUS_REST, 1f, level.coerceIn(0f, 1f))
}

/**
 * Maße des tragenden Bogens im Raster [w] × [h] nach [look]: Ruhelage ([SessionLook.rest]), Hub ([SessionLook.hub], nie über den
 * oberen Rand hinaus, wo der Schein Platz braucht) und Krümmung ([SessionLook.curve]). `EmberArcTest` prüft die Regeln.
 */
internal fun emberArc(w: Float, h: Float, look: SessionLook): EmberArc {
    val rest = h * when (look.rest) {
        WaveRest.HIGH -> ARC_REST_HIGH
        WaveRest.MEDIUM -> ARC_REST_MEDIUM
        WaveRest.LOW -> ARC_REST_LOW
    }
    val hub = h * when (look.hub) {
        BreathHub.SMALL -> ARC_HUB_SMALL
        BreathHub.MEDIUM -> ARC_HUB_MEDIUM
        BreathHub.LARGE -> ARC_HUB_LARGE
    }
    val radius = w * when (look.curve) {
        WaveCurve.BEFORE -> ARC_CURVE_BEFORE
        WaveCurve.MEDIUM -> ARC_CURVE_MEDIUM
        WaveCurve.STRONG -> ARC_CURVE_STRONG
    }
    return EmberArc(w, h, rest, maxOf(rest - hub, h * ARC_TOP_MIN), radius, minOf(rest / h + ARC_FADE_GAP, ARC_FADE_MAX))
}

// Ruhelage (Scheitel leer) als Anteil der Höhe von oben: hoch, mittel (Vorgabe), tief.
private const val ARC_REST_HIGH = 0.62f
private const val ARC_REST_MEDIUM = 0.68f
private const val ARC_REST_LOW = 0.74f

// Hub als Anteil der Höhe: nie unter 40 %, jede der drei Viloma-Stufen mindestens 15 % (Weber-Schwelle der Größe 7–14 %).
private const val ARC_HUB_SMALL = 0.46f
private const val ARC_HUB_MEDIUM = 0.55f
private const val ARC_HUB_LARGE = 0.62f

// Radius des vollen Kreises als Anteil der Breite: wie 2.12 (420 von 390), zwei Drittel (Vorgabe), die Hälfte.
private const val ARC_CURVE_BEFORE = 420f / 390f
private const val ARC_CURVE_MEDIUM = 2f / 3f
private const val ARC_CURVE_STRONG = 0.5f

/** Bei leerer Lunge ist der Kreis so groß wie voll mal diesem Wert: Einatmen hebt ihn und lässt ihn wachsen. */
private const val ARC_RADIUS_REST = 0.8f

/** Höchster Scheitel als Anteil der Höhe: Darüber braucht der Schein Platz. */
private const val ARC_TOP_MIN = 0.1f

/** So weit unter der Ruhelage beginnt das Ausblenden (Anteil der Höhe), höchstens bei [ARC_FADE_MAX]. */
private const val ARC_FADE_GAP = 0.1f
private const val ARC_FADE_MAX = 0.9f

/** In der Stille liegt der Bogen so viel tiefer als die Ruhelage (Anteil der Höhe), noch über dem Ausblenden, und flacher. */
private const val ARC_STILL_DROP = 0.07f
private const val ARC_STILL_FLAT = 1.6f

/** Bei „Bewegung reduzieren“ steht der Bogen auf diesem Füllstand; nur sein Licht folgt dem Atem (Regel 11). */
private const val ARC_REDUCED_LEVEL = 0.5f

/**
 * Nachsetzen beim Landen (Regel 5): Im letzten Fünftel eines Ausatmens sinkt der Bogen um höchstens [ARC_SETTLE] unter seinen Weg
 * und kommt weich zurück (sin², ohne Knick am Wechsel). Mit der Kosinus-Kurve der Phase bleibt das Unterschwingen unter der Ruhelage
 * unter 2 % des Hubs (`EmberArcTest`). Nur wo es landet ([settles]).
 */
internal fun settleAt(progress: Float): Float {
    val q = ((progress - ARC_SETTLE_FROM) / (1f - ARC_SETTLE_FROM)).coerceIn(0f, 1f)
    val s = sin(PI.toFloat() * q)
    return ARC_SETTLE * s * s
}

private const val ARC_SETTLE_FROM = 0.8f
private const val ARC_SETTLE = 0.035f

/**
 * Setzt dieses Ausatmen nach ([settleAt])? Nur wenn es leer landet (nicht die Stufen des Viloma) und mindestens [AtemMotion.ArcSettleMin]
 * dauert: Dann dauert das Nachsetzen im letzten Fünftel mindestens 400 ms. Kurzes, schnelles Ausatmen (Feueratmung, 0,5 s) ruckte
 * sonst jede Sekunde – Bewegung bleibt unter 3 Hz.
 */
internal fun settles(phase: PhaseType?, target: Float, lengthMs: Long): Boolean = phase == PhaseType.EXHALE && target <= ARC_LANDS_BELOW &&
    lengthMs >= AtemMotion.ArcSettleMin

private const val ARC_LANDS_BELOW = 0.01f

/** Der Vorschein zieht [AtemMotion.ArcPreLead] vor dem Wechsel an (Regel 9), bei kurzen Phasen höchstens in ihrem letzten Zehntel. */
private const val ARC_PRE_SHARE = 10L

/** So weit wärmt (ein) oder kühlt (aus) die Richtung des Atems die Farbe des Bogens. */
private const val ARC_WARMTH = 0.35f

/** Glimmen beim Halten: unten so hell wie oben mal diesem Wert (Halten oben glimmt heller, unten dunkler, Regel 8). */
private const val ARC_GLIMMER_LOW = 0.45f

/** Der helle Rand glimmt beim Halten nur halb so hell wie bei Kiesel und Kurve: Vor allem der Schein glimmt (Regel 8). */
private const val ARC_GLIMMER_RIM = 0.5f

/**
 * Füllstand, dem der Schein folgt: träge (Tiefpass über die Uhr der Figur); ohne laufende Uhr und bei reduzierter Bewegung sofort.
 * Nach einer Lücke (Pause mitten in der Phase: Die Uhr springt beim Weiter) geht er vom alten Stand aus weiter, statt in einem Bild
 * auf den Füllstand zu springen.
 */
private class Lagging {
    private var value = Float.NaN
    private var at = 0L

    fun follow(pose: Pose, clockMs: Long): Float {
        val target = pose.fraction
        val dt = clockMs - at
        value = when {
            value.isNaN() || pose.reduceMotion || clockMs == 0L || dt < 0L -> target
            dt > AtemMotion.ArcLagGap -> value
            else -> value + (target - value) * (1f - exp(-dt / AtemMotion.ArcHaloLag.toFloat()))
        }
        at = clockMs
        return value
    }
}

/** Ausblenden des Bands (Ende): dieselbe Stelle wie auf der Bühne, im Ausschnitt ab [BAND_VIEW_TOP]. */
private fun bandFadeStart(look: SessionLook): Float {
    val arc = emberArc(STAGE.w, STAGE.h, look)
    return ((arc.fadeStart * STAGE.h - BAND_VIEW_TOP) / BAND_VIEW_H).coerceIn(0f, 1f)
}

/**
 * Glut-Welle als tragender Bogen (Eigentümer 2026-12-05; Recherche, Regeln 1–11): Bogen, Glut, radialer Verlauf, Schein und Rand
 * wie 2.12, ohne Linie und ohne Marke. Größe, Lage und Licht tragen gemeinsam: Ein hebt den Scheitel und lässt den Kreis wachsen,
 * er wird heller und wärmer; aus kühlt und dimmt ihn, er landet mit einem leichten Nachsetzen auf der Ruhelage, einer dunkel
 * glühenden Kuppe über dem Ausblenden. Der Schein folgt träger ([haloLevel]). Halten: Lage fest, nur der Schein glimmt (oben
 * heller, unten dunkler); der Seufzer schießt kurz voraus und leuchtet leise auf. Reduziert steht der Bogen, sein Licht atmet.
 */
private fun DrawScope.drawEmberArc(arc: EmberArc, pose: Pose, size: BreathFormSize, strokes: WaveStrokes, haloLevel: Float) {
    val geo = if (size == BreathFormSize.SMALL) SMALL else STAGE
    // Füllstand im Bild: der Schwall des Seufzers, das Nachsetzen beim Landen; reduziert steht die Lage.
    val level = surgedLevel(pose.fraction, pose.surge)
    val placed = if (pose.reduceMotion) ARC_REDUCED_LEVEL else level - pose.landing
    // Lage im Raster: wach auf dem Weg zwischen Ruhelage und voll, in der Stille tief und flach.
    val stillTop = arc.restTop + ARC_STILL_DROP * geo.h
    val top = lerp(arc.top(placed), stillTop, pose.still)
    val radius = lerp(arc.radius(placed), arc.radius * ARC_STILL_FLAT, pose.still)
    // Ausschnitt wie bisher ([waveFrame]): Bühne über die Breite, Band und Mini-Leiste gefüllt und oben bündig, klein ganz.
    val slice = size == BreathFormSize.EXCERPT || size == BreathFormSize.BAND
    val band = size == BreathFormSize.BAND
    val viewTop = if (band) BAND_VIEW_TOP else 0f
    val viewH = if (band) BAND_VIEW_H else geo.h
    val k = if (slice) maxOf(this.size.width / geo.w, this.size.height / viewH) else this.size.width / geo.w
    val offX = (this.size.width - geo.w * k) / 2
    val center = Offset(offX + geo.w / 2 * k, (top + radius - viewTop) * k)
    val r = radius * k
    // Licht: leer glüht der Bogen dunkel, voll leuchtet er ganz; das Seufzer-Nachatmen leuchtet leise auf (Regel 7).
    val awake = 1f - pose.still
    val flash = pose.surgeShape
    val light = lerp(AtemAlpha.ArcRest, 1f, level.coerceIn(0f, 1f)) * (1f + AtemAlpha.ArcFlash * flash * awake)
    // Farbe: leer kupfern, voll Glut; ein wärmt, aus kühlt (Regel 3).
    val warm = (level + ARC_WARMTH * pose.warmth).coerceIn(0f, 1f)
    val glowColor = lerp(AtemColors.FigureMantleMid, AtemColors.Ember, warm)
    // Schein: folgt träger, glimmt beim Halten (oben heller), zieht mit dem Vorschein kurz vor dem Wechsel an.
    val glimmer = pose.holdPeak * lerp(ARC_GLIMMER_LOW, 1f, level.coerceIn(0f, 1f))
    // Vorschein nur vor dem Wechsel, aus der Restzeit der Phase – nicht aus dem Ausklingen der Ankündigung danach.
    val preMs = minOf(AtemMotion.ArcPreLead.toLong(), pose.lengthMs / ARC_PRE_SHARE).coerceAtLeast(1L)
    val pre = if (pose.look.anticipate && !pose.reduceMotion) (1f - pose.leftMs.toFloat() / preMs).coerceIn(0f, 1f) else 0f
    // Sammeln (nur Prüfstand): Der Schein zieht sich an den Rand heran – außen leiser, der Rand kaum merklich heller.
    val haloLight = lerp(AtemAlpha.ArcRest, 1f, haloLevel.coerceIn(0f, 1f)) * awake * (1f - GATHER_HALO * pose.gather)
    drawUnitCircle(strokes.arcHalo, center, r * ARC_HALO_SCALE, alpha = haloLight)
    // Glimmen und Vorschein legen einen zweiten Schein darüber: Der erste steht voll schon auf 1.
    val haloExtra = (AtemAlpha.ArcGlimmer * glimmer + AtemAlpha.ArcPre * pre) * haloLight
    if (haloExtra > 0f) drawUnitCircle(strokes.arcHalo, center, r * ARC_HALO_SCALE, alpha = haloExtra.coerceAtMost(1f))
    // Glutmasse unter dem Bogen: der Verlauf von 2.12, kühl und warm gemischt; in der Stille halb wie 2.12.
    val fill = lerp(light.coerceIn(0f, 1f), AtemAlpha.FormStillFill, pose.still)
    drawUnitCircle(strokes.arcCool, center, r, alpha = fill * (1f - warm))
    drawUnitCircle(strokes.arcWarm, center, r, alpha = fill * warm)
    // Rand in der Stille so gedämpft wie die Ruhelage: Er liegt über dem Ausblenden, das ihn bis 2.12 dimmte (dort etwa 0,6).
    val rimAlpha = lerp(light.coerceIn(0f, 1f), AtemAlpha.ArcRest, pose.still)
    drawCircle(color = lerp(glowColor, AtemColors.Still, pose.still), radius = r, center = center, style = strokes.rim, alpha = rimAlpha)
    // Heller Rand: Vorankündigung (letzte Sekunde), Glimmen des Haltens, Aufleuchten des Nachatmens – als weiche Summe (W6).
    val accent = softSum(
        pose.announceLight,
        glimmer * AtemAlpha.FormHoldGlow * ARC_GLIMMER_RIM,
        softSum(flash * AtemAlpha.ArcFlashRim, pose.gather * AtemAlpha.HoldGather, 0f),
    ) * awake
    if (accent > 0f) drawCircle(color = AtemColors.FigureLight, radius = r, center = center, style = strokes.accent, alpha = accent)
    // Ziel-Schein: ein weicher Bogen am vollen bzw. am Ruhe-Scheitel, die Schultern mit – über der Glutmasse, damit er auch beim
    // Ausatmen in ihr zu sehen ist. Er steht auch reduziert dort, wohin die Phase führt (der Bogen selbst steht in der Mitte).
    drawArcAim(arc, geo.w, strokes.aim, pose.aimAt, pose.aimToAlpha, k, offX, viewTop)
    drawArcAim(arc, geo.w, strokes.aim, pose.aimFrom, pose.aimFromAlpha, k, offX, viewTop)
    drawArcAim(arc, geo.w, strokes.aim, pose.nextTo, pose.nextAimAlpha, k, offX, viewTop)
    if (pose.aimEndsAlpha > 0f) {
        drawArcAim(arc, geo.w, strokes.aim, 0f, pose.aimEndsAlpha, k, offX, viewTop)
        drawArcAim(arc, geo.w, strokes.aim, 1f, pose.aimEndsAlpha, k, offX, viewTop)
    }
}

/** Ziel-Schein des tragenden Bogens beim Füllstand [level], im Ausschnitt [k], [offX], [viewTop] wie der Bogen selbst. */
private fun DrawScope.drawArcAim(arc: EmberArc, w: Float, brush: Brush, level: Float, alpha: Float, k: Float, offX: Float, viewTop: Float) {
    if (alpha <= 0f) return
    val radius = arc.radius(level)
    val r = radius * k
    drawAim(brush, Offset(offX + w / 2 * k, (arc.top(level) + radius - viewTop) * k), r, r, AIM_ARC_WIDTH, alpha)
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
    val aim = aimRing(AIM_PEBBLE_WIDTH)
}

private fun DrawScope.drawPebble(cache: PebbleCache, pose: Pose) {
    val (k, origin) = smallFit()
    val amp = pebbleAmplitude(pose.look.hub)
    val breathX = pebbleX(pose.fraction, amp)
    val breathY = pebbleY(pose.fraction, amp)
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
            // Nachatmen, Vorankündigung, Glimmen: Der Kern leuchtet hell auf.
            if (pose.accent > 0f) drawPath(PEBBLE_CORE, AtemColors.FigureLight, alpha = pose.accent)
        }
    }
    // Ziel-Schein: ein weicher Schimmer um seine volle (höher, runder) bzw. leere Gestalt (breiter, flacher).
    drawPebbleAim(cache, k, origin, amp, pose.aimAt, pose.aimToAlpha)
    drawPebbleAim(cache, k, origin, amp, pose.aimFrom, pose.aimFromAlpha)
    drawPebbleAim(cache, k, origin, amp, pose.nextTo, pose.nextAimAlpha)
    if (pose.aimEndsAlpha > 0f) {
        drawPebbleAim(cache, k, origin, amp, 0f, pose.aimEndsAlpha)
        drawPebbleAim(cache, k, origin, amp, 1f, pose.aimEndsAlpha)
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

/** Breite (Haltung des Kiesels beim Füllstand [level]) mit dem Hub [amp]. */
private fun pebbleX(level: Float, amp: Float): Float = 1f + (lerp(PEBBLE_OUT_X, PEBBLE_IN_X, level) - 1f) * amp

/** Höhe (Haltung des Kiesels beim Füllstand [level]) mit dem Hub [amp]. */
private fun pebbleY(level: Float, amp: Float): Float = 1f + (lerp(PEBBLE_OUT_Y, PEBBLE_IN_Y, level) - 1f) * amp

/** Ziel-Schein des Kiesels: ein weiches Oval um den mittleren Kiesel in der Haltung des Füllstands [level]. */
private fun DrawScope.drawPebbleAim(cache: PebbleCache, k: Float, origin: Offset, amp: Float, level: Float, alpha: Float) {
    if (alpha <= 0f) return
    withTransform({
        translate(origin.x + SMALL_W / 2 * k, origin.y + SMALL_H / 2 * k)
        scale(k, k, pivot = Offset.Zero)
        scale(pebbleX(level, amp), pebbleY(level, amp), pivot = cache.pivot)
        rotate(PEBBLE_MANTLE_TURN, pivot = Offset.Zero)
    }) {
        drawAim(cache.aim, PEBBLE_AIM_CENTER, PEBBLE_AIM_RX, PEBBLE_AIM_RY, AIM_PEBBLE_WIDTH, alpha)
    }
}

// Ziel-Schein des Kiesels im Raster: Oval knapp um den mittleren Kiesel (−61…62 × −41…54), Breite als Anteil der Halbachsen.
private val PEBBLE_AIM_CENTER = Offset(0.5f, 6.5f)
private const val PEBBLE_AIM_RX = 64f
private const val PEBBLE_AIM_RY = 50f
private const val AIM_PEBBLE_WIDTH = 0.22f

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
private class PenSegment(val path: Path, val start: Long, val end: Long)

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
    val aim: Brush,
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
        PenSegment(path, start, t)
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
        aim = Brush.radialGradient(
            0f to AtemColors.Ember,
            1f / 3f to AtemColors.Ember.copy(alpha = AIM_BELL_HIGH),
            2f / 3f to AtemColors.Ember.copy(alpha = AIM_BELL_LOW),
            1f to AtemColors.Ember.copy(alpha = 0f),
            center = Offset.Zero,
            radius = UNIT_RADIUS,
        ),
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
                                drawPath(seg.path, AtemColors.Ember, alpha = alpha, style = pen.solid)
                            }
                        }
                    }
                }
                i++
            }
        }
        band(AtemAlpha.CurveTrack * curve)
        drawPenAim(pen, pose, start, t)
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
    fun plateau(alpha: Float) = drawLine(AtemColors.Ember, Offset(pen.left, y), Offset(pen.right, y), pen.solid.width, StrokeCap.Round, alpha = alpha)
    plateau(AtemAlpha.CurveTrack * curve)
    clipRect(left = pen.left, right = pen.dotX) { plateau(curve) }
    pen.edge?.let { drawRect(it, topLeft = Offset(pen.left, 0f), size = Size(pen.right - pen.left, size.height), blendMode = BlendMode.DstIn) }
    drawPenDot(Offset(pen.dotX, y), k * (1f + PEN_DOT_SWELL * pose.accent), k, AtemColors.Ember, curve)
}

/**
 * Ziel-Schein der Kurve mit Stift: Das Band zeigt den Weg voraus schon; leise betont ist nur sein Zielpunkt – ein weicher Schimmer
 * am Ende des Abschnitts der Phase, keine Hilfslinie. Er zieht mit dem Band zum Lichtpunkt und geht dort auf. Der Anfang des
 * Abschnitts trägt den verblassenden Schein des alten Ziels (und beim Restschein den leisen Start). Wandert das Ziel
 * ([Pose.aimShift], Nachatmen des Seufzers), gleitet der Punkt vom Anfang des Abschnitts an sein Ende. Das Ziel der Folgephase
 * (Halten, Vorlauf) steht am Ende des nächsten Abschnitts – dort, wo es nach dem Wechsel weiterleuchtet.
 */
private fun DrawScope.drawPenAim(pen: PenCache, pose: Pose, start: Float, t: Float) {
    val fromAlpha = maxOf(pose.aimFromAlpha, pose.aimEndsAlpha)
    if (pose.aimToAlpha <= 0f && fromAlpha <= 0f && pose.nextAimAlpha <= 0f) return
    var i = 0
    while (i < pen.segments.size && t >= pen.segments[i].end) i++
    val seg = pen.segments.getOrNull(i) ?: return
    val k = pen.k
    val radius = PEN_AIM * k
    val toY = pen.origin.y + lerp(PEN_EMPTY, PEN_FULL, pose.aimAt) * k
    val fromY = pen.origin.y + lerp(PEN_EMPTY, PEN_FULL, pose.aimFrom) * k
    val fromX = start + pen.cycleW * seg.start / pen.cycleMs
    val toX = lerp(fromX, start + pen.cycleW * seg.end / pen.cycleMs, pose.aimShift)
    drawUnitCircle(pen.aim, Offset(toX, toY), radius, (pose.aimToAlpha * PEN_AIM_GAIN).coerceAtMost(1f))
    drawUnitCircle(pen.aim, Offset(fromX, fromY), radius, (fromAlpha * PEN_AIM_GAIN).coerceAtMost(1f))
    if (pose.nextAimAlpha > 0f) {
        // Der nächste Abschnitt, am Ende des Atemzugs der erste des folgenden.
        val nextEnd = if (i + 1 < pen.segments.size) pen.segments[i + 1].end.toFloat() else pen.cycleMs + pen.segments[0].end
        val nextY = pen.origin.y + lerp(PEN_EMPTY, PEN_FULL, pose.nextTo) * k
        drawUnitCircle(pen.aim, Offset(start + pen.cycleW * nextEnd / pen.cycleMs, nextY), radius, (pose.nextAimAlpha * PEN_AIM_GAIN).coerceAtMost(1f))
    }
}

/** Radius des Zielpunkts der Kurve im Raster 200 × 160 (der Schein des Lichtpunkts misst 12). */
private const val PEN_AIM = 14f

/** Der Zielpunkt ist ein kleiner Fleck statt eines Bogens: so viel stärker als der Schein der anderen Figuren, damit er gleich spürbar ist. */
private const val PEN_AIM_GAIN = 2f

private fun DrawScope.drawPenDot(at: Offset, haloK: Float, k: Float, glow: Color, alpha: Float) {
    drawCircle(glow, radius = PEN_DOT_HALO * haloK, center = at, alpha = AtemAlpha.CurveDotHalo * alpha)
    drawCircle(AtemColors.FigureLight, radius = PEN_DOT * k, center = at, alpha = alpha)
}
