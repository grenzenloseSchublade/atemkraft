package app.atemkraft.ui.wissen.figure

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.Vayu
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

// Figuren des Atem-Atlas (RN-8, RN-9, RN-10): eine Silhouette aus den Tafeln (viewBox 38 8 124 196, Pfade wörtlich), je
// Figur eine Überlagerung. Keine Atemfigur (KOMP-04): Sie stehen still, nur Fläche und Umriss, keine Binnenlinien der
// Organe, wenig Detail. Jede Figur ist ein Knoten mit Rolle Bild und Textalternative; was sie zeigt, steht auch als Text
// daneben (keine Information nur über Farbe). Gezeichnet in den Einheiten der Tafel, Striche wie dort.

/**
 * Figur mit drei Zonen (RN-8, RN-8b): Silhouette in `Still`, unten ausgeblendet; die gewählte Zone [selected] mit weichem
 * Schein in Glut und ihrer Linie kräftig (Luftröhre, Zwerchfell-Bogen, Bauchlinie), die anderen leise. [description] ist
 * die Textalternative („Figur mit drei Zonen. Gewählt: Brust und Zwerchfell“), [width] die Breite (Höhe im Verhältnis der
 * Tafel); eine Live-Region für den Zonenwechsel setzt der Aufrufer über [modifier].
 */
@Composable
fun ZoneFigure(selected: BodyRegion, description: String, width: Dp, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .size(width, width * BODY.h / BODY.w)
            .semantics {
                role = Role.Image
                contentDescription = description
            },
    ) {
        inViewBox(BODY) {
            zoneGlow(selected)
            outline(AtemAlpha.FigureOutline)
            hint(WINDPIPE, selected == BodyRegion.NOSE_THROAT, AtemAlpha.FigureLine)
            hint(DIAPHRAGM_OUT, selected == BodyRegion.CHEST_DIAPHRAGM, AtemAlpha.FigureLine)
            hint(BELLY_LINE, selected == BodyRegion.BELLY, AtemAlpha.FigureFaint)
        }
    }
}

/**
 * Zwerchfell ausgeatmet und eingeatmet (RN-9): zwei Ausschnitte der Brust nebeneinander, Lunge als Fläche über der
 * Kuppel, die Luftröhre teilt sich einmal, die Kuppel in Glut mit Pfeil (aus: hoch, ein: flacher und tiefer). Ein Knoten
 * mit [description]; die Wörter „aus“ und „ein“ setzt der Aufrufer darunter.
 */
@Composable
fun DiaphragmPair(description: String, modifier: Modifier = Modifier, width: Dp = AtemDimens.DiaphragmFigureWidth) {
    Row(
        modifier.semantics {
            role = Role.Image
            contentDescription = description
        },
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        listOf(false, true).forEach { inhaled ->
            // Ausschnitt wie die Tafel (`overflow:hidden`): Rumpf und Arme laufen unten aus dem Bild.
            Canvas(Modifier.size(width, width * CHEST.h / CHEST.w).clipToBounds()) {
                inViewBox(CHEST) { diaphragm(inhaled) }
            }
        }
    }
}

/** Breite, die [DiaphragmPair] mit [width] je Zeichnung braucht. */
fun diaphragmPairWidth(width: Dp = AtemDimens.DiaphragmFigureWidth): Dp = width * 2 + AtemSpace.Inner

/**
 * Kanäle der Lehre (RN-10): Silhouette leise, *suṣumṇā* als gerade Linie in der Mitte mit Punkt am Kopf, *iḍā* (endet
 * links, durchgezogen) und *piṅgalā* (endet rechts, gestrichelt) winden sich um sie – der Unterschied steht nicht nur in
 * der Farbe. Alles in `Lore`, nie in einer Farbe der Studienlage. Wie im Spiegel: links im Bild ist die linke Seite.
 */
@Composable
fun ChannelFigure(description: String, modifier: Modifier = Modifier, width: Dp = AtemDimens.ChannelFigureWidth) {
    Canvas(
        modifier
            .size(width, width * BODY.h / BODY.w)
            .semantics {
                role = Role.Image
                contentDescription = description
            },
    ) {
        inViewBox(BODY) {
            outline(AtemAlpha.FigureLine)
            drawPath(SUSHUMNA, AtemColors.Lore, style = line(CHANNEL_MAIN))
            drawPath(PINGALA, AtemColors.Lore, style = line(CHANNEL, dashed = true))
            drawPath(IDA, AtemColors.Lore, style = line(CHANNEL))
            drawCircle(AtemColors.Lore, radius = CROWN_R, center = Offset(MID, CROWN_Y))
        }
    }
}

/**
 * Figur der fünf *vāyus* (RN-38 `.yl-vay-fig`): Silhouette in `Still`, darum gestrichelt die Aura (*vyāna*, der ganze
 * Körper), an vier Orten eine Fläche (*udāna* Hals und Kopf, *prāṇa* Brust, *samāna* Nabel, *apāna* Becken) und die
 * Richtungen als Pfeile – alles in `Lore`, nie Studienfarbe. Der gewählte *vāyu* [selected] steht kräftiger (Fläche mit
 * Rand bzw. die Aura dichter, seine Pfeile voll), die übrigen leise; was er ist, steht als Wort daneben (keine Information
 * nur über Farbe). Ein Knoten mit Rolle Bild und [description]; Höhe im Verhältnis der Tafel zu [width].
 */
@Composable
fun VayuFigure(selected: Vayu, description: String, width: Dp, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .size(width, width * BODY.h / BODY.w)
            .semantics {
                role = Role.Image
                contentDescription = description
            },
    ) {
        inViewBox(BODY) {
            val aura = selected == Vayu.VYANA
            faded {
                withTransform({ scale(AURA_SCALE, AURA_SCALE, pivot = Offset(MID, AURA_PIVOT_Y)) }) {
                    val stroke = line(if (aura) VAYU_ARROW else AURA, dashed = true, on = AURA_DASH_ON, off = AURA_DASH_OFF)
                    val color = AtemColors.Lore.copy(alpha = if (aura) 1f else AtemAlpha.FigureAura)
                    drawOval(color, topLeft = Offset(MID - HEAD_RX, HEAD_CY - HEAD_RY), size = Size(HEAD_RX * 2, HEAD_RY * 2), style = stroke)
                    mirrored(TORSO, color, stroke)
                }
                silhouette(AtemAlpha.FigureLine)
            }
            VAYU_PLACES.forEach { (vayu, place) ->
                val chosen = vayu == selected
                val (center, radii) = place
                val rect = Rect(center.x - radii.width, center.y - radii.height, center.x + radii.width, center.y + radii.height)
                drawOval(AtemColors.Lore.copy(alpha = if (chosen) AtemAlpha.FigurePlace else AtemAlpha.LoreLayer), rect.topLeft, rect.size)
                if (chosen) drawOval(AtemColors.Lore, rect.topLeft, rect.size, style = line(PLACE_RIM))
            }
            VAYU_ARROWS.forEach { (vayu, arrows) ->
                val color = AtemColors.Lore.copy(alpha = if (vayu == selected) 1f else AtemAlpha.FigureFaint)
                arrows.forEach { (from, to) -> arrow(from, to, color) }
            }
        }
    }
}

/**
 * Strichprobe der Legende (RN-10 `.ene-strich`): durchgezogen (*iḍā*) oder gestrichelt (*piṅgalā*) in `Lore`, wie in der
 * Figur. Rein zeichnend.
 */
@Composable
fun ChannelStroke(dashed: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(AtemDimens.IconDefault, AtemSpace.Inner)) {
        val u = size.width / STROKE_SAMPLE_W
        drawLine(
            AtemColors.Lore,
            Offset(u * 2, size.height / 2),
            Offset(size.width - u * 2, size.height / 2),
            strokeWidth = u * 2,
            cap = StrokeCap.Round,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(DASH_ON * u, DASH_OFF * u)) else null,
        )
    }
}

/** Mond (*iḍā*) bzw. Sonne (*piṅgalā*) als kleines Zeichen in `Lore` (RN-10 `.ene-name svg`). Rein zeichnend. */
@Composable
fun ChannelSign(moon: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.size(AtemDimens.IconMark)) {
        val u = size.width / ICON_BOX
        val stroke = Stroke(ICON_STROKE * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        if (moon) {
            val disc = Path().apply { addOval(Rect(Offset(MOON_X * u, MOON_Y * u), MOON_R * u)) }
            val bite = Path().apply { addOval(Rect(Offset(BITE_X * u, MOON_Y * u), BITE_R * u)) }
            drawPath(Path().apply { op(disc, bite, PathOperation.Difference) }, AtemColors.Lore, style = stroke)
        } else {
            val c = Offset(ICON_BOX / 2 * u, ICON_BOX / 2 * u)
            drawCircle(AtemColors.Lore, radius = SUN_R * u, center = c, style = stroke)
            repeat(SUN_RAYS) { i ->
                withTransform({ rotate(i * FULL_TURN / SUN_RAYS, pivot = c) }) {
                    drawLine(AtemColors.Lore, Offset(c.x, (ICON_BOX / 2 - RAY_OUT) * u), Offset(c.x, (ICON_BOX / 2 - RAY_IN) * u), ICON_STROKE * u, StrokeCap.Round)
                }
            }
        }
    }
}

// ---- Zeichnen in den Einheiten der Tafel ----

/** Ausschnitt der Tafel-Zeichnung (SVG `viewBox`). */
private class ViewBox(val x: Float, val y: Float, val w: Float, val h: Float)

/** Ganze Silhouette (RN-8, RN-10). */
private val BODY = ViewBox(38f, 8f, 124f, 196f)

/** Ausschnitt der Brust (RN-9 `.ana-fig`). */
private val CHEST = ViewBox(38f, 52f, 124f, 116f)

/** Zeichnet [block] in den Einheiten von [box], mittig und ohne Verzerrung (wie `preserveAspectRatio` der Tafeln). */
private fun DrawScope.inViewBox(box: ViewBox, block: DrawScope.() -> Unit) {
    val s = minOf(size.width / box.w, size.height / box.h)
    val dx = (size.width - box.w * s) / 2 - box.x * s
    val dy = (size.height - box.h * s) / 2 - box.y * s
    withTransform({
        translate(dx, dy)
        scale(s, s, pivot = Offset.Zero)
    }) { block() }
}

/** Ein Strich in Tafel-Einheiten, runde Enden. */
private fun line(width: Float, dashed: Boolean = false, on: Float = DASH_ON, off: Float = DASH_OFF) = Stroke(
    width = width,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
    pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(on, off)) else null,
)

private fun svg(d: String): Path = PathParser().parsePathString(d).toPath()

/** Zeichnet [path] und sein Spiegelbild um die Mitte der Figur. */
private fun DrawScope.mirrored(path: Path, color: Color, stroke: Stroke) {
    drawPath(path, color, style = stroke)
    scale(-1f, 1f, pivot = Offset(MID, 0f)) { drawPath(path, color, style = stroke) }
}

/**
 * Silhouette (Kopf, Schultern und Rumpf, innere Armlinien) in `Still` mit [alpha], unten weich ausgeblendet wie die
 * Maske der Tafel (ab 78 % der Höhe auf 0).
 */
private fun DrawScope.outline(alpha: Float) {
    faded { silhouette(alpha) }
}

/** Kopf, Rumpf und innere Armlinien in `Still` mit [alpha], ohne Ausblenden. */
private fun DrawScope.silhouette(alpha: Float) {
    val color = AtemColors.Still.copy(alpha = alpha)
    val stroke = line(OUTLINE)
    drawOval(color, topLeft = Offset(MID - HEAD_RX, HEAD_CY - HEAD_RY), size = Size(HEAD_RX * 2, HEAD_RY * 2), style = stroke)
    mirrored(TORSO, color, stroke)
    mirrored(ARM, color, stroke)
}

/** Zeichnet [block] in einer eigenen Ebene und blendet sie unten weich aus (Maske der Tafel, ab 78 % der Höhe auf 0). */
private fun DrawScope.faded(block: DrawScope.() -> Unit) {
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(0f, 0f, MASK_W, MASK_H), Paint())
        block()
        drawRect(
            Brush.verticalGradient(FADE_FROM to Color.Black, 1f to Color.Transparent, startY = 0f, endY = MASK_H),
            size = Size(MASK_W, MASK_H),
            blendMode = BlendMode.DstIn,
        )
        canvas.restore()
    }
}

/**
 * Pfeil von [from] nach [to] (Tafel `marker` `ylP`): Strich mit runden Enden und gefüllte Spitze, die wie dort ein Stück
 * über das Ende hinausragt.
 */
private fun DrawScope.arrow(from: Offset, to: Offset, color: Color) {
    drawLine(color, from, to, VAYU_ARROW, StrokeCap.Round)
    val length = (to - from).getDistance()
    if (length == 0f) return
    val dir = (to - from) / length
    val normal = Offset(-dir.y, dir.x)
    val tip = to + dir * HEAD_AHEAD
    val base = to - dir * HEAD_BEHIND
    drawPath(
        Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(base.x + normal.x * HEAD_HALF, base.y + normal.y * HEAD_HALF)
            lineTo(base.x - normal.x * HEAD_HALF, base.y - normal.y * HEAD_HALF)
            close()
        },
        color,
    )
}

/** Weicher Schein in Glut um die Zone [region] (radialer Verlauf, elliptisch). */
private fun DrawScope.zoneGlow(region: BodyRegion) {
    val (center, radii) = when (region) {
        BodyRegion.NOSE_THROAT -> Offset(MID, NOSE_GLOW_Y) to Size(NOSE_GLOW_RX, NOSE_GLOW_RY)
        BodyRegion.CHEST_DIAPHRAGM -> Offset(MID, CHEST_GLOW_Y) to Size(CHEST_GLOW_RX, CHEST_GLOW_RY)
        BodyRegion.BELLY -> Offset(MID, BELLY_GLOW_Y) to Size(BELLY_GLOW_RX, BELLY_GLOW_RY)
    }
    scale(1f, radii.height / radii.width, pivot = center) {
        drawCircle(
            Brush.radialGradient(
                0f to AtemColors.Ember.copy(alpha = AtemAlpha.FigureGlow),
                1f to AtemColors.Ember.copy(alpha = 0f),
                center = center,
                radius = radii.width,
            ),
            radius = radii.width,
            center = center,
        )
    }
}

/** Eine Linie der Zonen-Figur: gewählt kräftig in Glut, sonst leise in `Still` mit [quiet]. */
private fun DrawScope.hint(path: Path, selected: Boolean, quiet: Float) {
    if (selected) {
        drawPath(path, AtemColors.Ember, style = line(ACCENT))
    } else {
        drawPath(path, AtemColors.Still.copy(alpha = quiet), style = line(HINT))
    }
}

/** Ein Zustand des Zwerchfells (RN-9): Rumpf, Lunge bis zur Kuppel, Luftröhre, Kuppel und Pfeil. */
private fun DrawScope.diaphragm(inhaled: Boolean) {
    val outlineColor = AtemColors.Still.copy(alpha = AtemAlpha.FigureOutline)
    val stroke = line(OUTLINE)
    mirrored(TORSO, outlineColor, stroke)
    mirrored(ARM, outlineColor, stroke)
    clipPath(if (inhaled) CLIP_IN else CLIP_OUT, ClipOp.Intersect) {
        val lungLine = AtemColors.Still.copy(alpha = AtemAlpha.FigureLine)
        listOf(false, true).forEach { flip ->
            scale(if (flip) -1f else 1f, 1f, pivot = Offset(MID, 0f)) {
                drawPath(LUNG, AtemColors.Ember.copy(alpha = AtemAlpha.FigureFill))
                drawPath(LUNG, lungLine, style = line(LUNG_LINE))
            }
        }
    }
    drawPath(TRACHEA, AtemColors.Still.copy(alpha = AtemAlpha.FigureLine), style = line(LUNG_LINE))
    drawPath(if (inhaled) DIAPHRAGM_IN else DIAPHRAGM_OUT, AtemColors.Ember, style = line(DOME))
    drawPath(if (inhaled) ARROW_DOWN else ARROW_UP, AtemColors.Ember, style = line(ARROW))
}

// Pfade wörtlich aus den Tafeln (RN-8, RN-9, RN-10); gespiegelt wird um x = 100.
private val TORSO = svg("M92 54C92 60 92 63 91 65C84 69 70 72 62 75C53 78 49 86 48 98L45 198")
private val ARM = svg("M59 198C60 162 61 132 63 112C64 104 68 103 69 108C72 120 75 132 75 144C75 158 69 172 68 198")
private val WINDPIPE = svg("M100 38C101 44 101 52 100 66")
private val DIAPHRAGM_OUT = svg("M72 128C82 114 91 110 100 110C109 110 118 114 128 128")
private val DIAPHRAGM_IN = svg("M74 139C84 130 92 127 100 127C108 127 116 130 126 139")
private val BELLY_LINE = svg("M90 146C94 150 106 150 110 146")
private val LUNG = svg("M91 72C82 72 72 85 70 104C68 120 69 140 72 152H96V80C96 75 94 72 91 72Z")
private val TRACHEA = svg("M100 58V80M100 80L94 87M100 80L106 87")
private val ARROW_UP = svg("M100 132V118M95 123L100 118L105 123")
private val ARROW_DOWN = svg("M100 133V147M95 142L100 147L105 142")
private val CLIP_OUT = svg("M30 40H170V128H128C118 114 109 110 100 110C91 110 82 114 72 128H30Z")
private val CLIP_IN = svg("M30 40H170V139H126C116 130 108 127 100 127C92 127 84 130 74 139H30Z")
private val SUSHUMNA = svg("M100 196V27")
private val PINGALA = svg("M100 196C120 193.6 120 168.4 100 166C80 163.44 80 136.56 100 134C120 131.44 120 104.56 100 102C80 99.44 80 72.56 100 70C110 62 106 46 103.5 41")
private val IDA = svg("M100 196C80 193.6 80 168.4 100 166C120 163.44 120 136.56 100 134C80 131.44 80 104.56 100 102C120 99.44 120 72.56 100 70C90 62 94 46 96.5 41")

// Maße in Tafel-Einheiten.
private const val MID = 100f
private const val HEAD_CY = 34f
private const val HEAD_RX = 16f
private const val HEAD_RY = 21f
private const val MASK_W = 200f
private const val MASK_H = 210f
private const val FADE_FROM = 0.78f
private const val OUTLINE = 1.6f
private const val HINT = 1.4f
private const val ACCENT = 2.6f
private const val LUNG_LINE = 1.3f
private const val DOME = 3f
private const val ARROW = 1.6f
private const val CHANNEL_MAIN = 2.4f
private const val CHANNEL = 1.6f
private const val DASH_ON = 4f
private const val DASH_OFF = 3.5f
private const val CROWN_Y = 27f
private const val CROWN_R = 2.6f
private const val NOSE_GLOW_Y = 44f
private const val NOSE_GLOW_RX = 26f
private const val NOSE_GLOW_RY = 30f
private const val CHEST_GLOW_Y = 110f
private const val CHEST_GLOW_RX = 34f
private const val CHEST_GLOW_RY = 28f
private const val BELLY_GLOW_Y = 152f
private const val BELLY_GLOW_RX = 30f
private const val BELLY_GLOW_RY = 22f

// Figur der vāyus (RN-38 `.yl-vay-fig`, Tafel-Einheiten): Orte als Ellipsen (Mitte, Halbachsen), Richtungen als Pfeile.
private val VAYU_PLACES: List<Pair<Vayu, Pair<Offset, Size>>> = listOf(
    Vayu.UDANA to (Offset(MID, 42f) to Size(14f, 24f)),
    Vayu.PRANA to (Offset(MID, 94f) to Size(24f, 16f)),
    Vayu.SAMANA to (Offset(MID, 136f) to Size(15f, 11f)),
    Vayu.APANA to (Offset(MID, 172f) to Size(20f, 15f)),
)
private val VAYU_ARROWS: List<Pair<Vayu, List<Pair<Offset, Offset>>>> = listOf(
    Vayu.UDANA to listOf(Offset(MID, 64f) to Offset(MID, 20f)),
    Vayu.PRANA to listOf(Offset(60f, 82f) to Offset(84f, 91f), Offset(140f, 82f) to Offset(116f, 91f)),
    Vayu.SAMANA to listOf(Offset(84f, 136f) to Offset(93f, 136f), Offset(116f, 136f) to Offset(107f, 136f)),
    Vayu.APANA to listOf(Offset(MID, 160f) to Offset(MID, 194f)),
    Vayu.VYANA to listOf(Offset(127f, 72f) to Offset(145f, 63f), Offset(73f, 72f) to Offset(55f, 63f)),
)
private const val AURA_SCALE = 1.08f
private const val AURA_PIVOT_Y = 110f
private const val AURA = 1.2f
private const val AURA_DASH_ON = 2.5f
private const val AURA_DASH_OFF = 3f
private const val PLACE_RIM = 1.3f
private const val VAYU_ARROW = 1.6f

// Pfeilspitze (Tafel: viewBox 10 × 10, refX 7, markerWidth 4,5 in Strichbreiten 1,6): ragt 3 × 0,72 vor, 7 × 0,72 zurück.
private const val HEAD_AHEAD = 2.16f
private const val HEAD_BEHIND = 5.04f
private const val HEAD_HALF = 3.6f

// Zeichen der Legende (RN-10, viewBox 0 0 24 24 bzw. 28 × 6).
private const val STROKE_SAMPLE_W = 28f
private const val ICON_BOX = 24f
private const val ICON_STROKE = 1.8f
private const val MOON_X = 12f
private const val MOON_Y = 12f
private const val MOON_R = 8f
private const val BITE_X = 17f
private const val BITE_R = 6.5f
private const val SUN_R = 4f
private const val SUN_RAYS = 8
private const val RAY_OUT = 9f
private const val RAY_IN = 7f
private const val FULL_TURN = 360f
