package app.atemkraft.ui.components.v3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Zeichen „Tut mir gut“ ◉ (Tafel `.rn-tmg`): Ring und Punkt als Linien-Icon, kein Glanz, kein
 * Verlauf. [marked] färbt es Glut, sonst [AtemColors.Text2] (etwa in der Raum-Zeile „Tut mir gut ·
 * 3 gemerkt“). Mit [inList] die kleine Listenmarke neben einem Namen (14 dp, immer Glut). Rein
 * zeichnend: Die Bedeutung steht im Namen der Zeile („…, Tut mir gut“); als Knopf → [TutMirGutToggle].
 */
@Composable
fun TutMirGutMark(
    modifier: Modifier = Modifier,
    marked: Boolean = false,
    inList: Boolean = false,
) {
    Icon(
        imageVector = if (inList) AtemIcons.TutMirGutSmall else AtemIcons.TutMirGut,
        contentDescription = null, // dekorativ: die Zeile nennt „Tut mir gut“
        tint = if (marked || inList) AtemColors.Ember else AtemColors.Text2,
        modifier = modifier.size(if (inList) AtemDimens.MarkInList else AtemDimens.IconDefault),
    )
}

/**
 * Warnzeile (Tafel `.rn-warn-zeile`): Zeichen (Dreieck mit !) in [AtemColors.Caution] und ein ganzer Satz in
 * [AtemColors.Text], `bodyMedium`; Farbe nie allein, nie Glut. Nur das Zeichen trägt die Warnfarbe: Lange Absätze in Rosa
 * lesen sich schwer (Ä-1d, Leitplanke 2; Empfehlung E9 2026-12-05). Der Satz bricht zwischen Wörtern
 * um, das Zeichen steht auf der ersten Zeile. Mit [onClick] führt die Zeile weiter (zu „Hinweise &
 * Sicherheit“) und ist mindestens 48 dp hoch.
 */
@Composable
fun CautionLine(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val style = MaterialTheme.typography.bodyMedium
    val line = rememberLineHeight(style)
    val action = if (onClick != null) {
        Modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier.semantics(mergeDescendants = true) {}
    }
    Box(modifier = modifier.then(action), contentAlignment = Alignment.CenterStart) {
        Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner), verticalAlignment = Alignment.Top) {
            Box(Modifier.size(AtemDimens.IconInButton, line), contentAlignment = Alignment.Center) {
                Icon(AtemIcons.Caution, contentDescription = null, tint = AtemColors.Caution) // dekorativ: der Satz trägt die Warnung
            }
            Text(text, style = style, color = AtemColors.Text)
        }
    }
}

/**
 * Warnmarke (Tafel `.rn-warn`): Zeichen (Dreieck mit !) und ein kurzes Wort in [AtemColors.Caution],
 * `bodyMedium`, etwa „nur gesund & ausgeruht“ an einer intensiven Übung in Listen (RN-13). Farbe nie
 * allein, nie Glut. Die Marke steht in einer Zeile; nur wenn sie bei großer Schrift nicht passt,
 * bricht sie zwischen Wörtern um (nie gekürzt), das Zeichen bleibt auf der ersten Zeile. Rein
 * zeichnend: In einer Zeile trägt deren Name die Warnung („…, nur gesund und ausgeruht“).
 */
@Composable
fun CautionMark(text: String, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyMedium
    val line = rememberLineHeight(style)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(AtemDimens.IconMark, line), contentAlignment = Alignment.Center) {
            Icon(AtemIcons.Caution, contentDescription = null, tint = AtemColors.Caution, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: das Wort trägt die Warnung
        }
        Text(text, style = style, color = AtemColors.Caution)
    }
}

/**
 * Studienlage (Tafel `.rn-studie`): drei Punkte – „gut belegt“ (drei voll, Grün), „in Studien geprüft“ (zwei, Blau),
 * „kaum untersucht“ (einer, Sand). In Listen nur die Punkte (Entscheid des Eigentümers 2026-12-05: Studienlage als Punkte,
 * das Wort erst auf der Tafel): Die Zahl der vollen Punkte trägt die Stufe (Farbe nie allein, FARBE-05), den Namen sagt die
 * Zeile. Mit [withWord] steht das Wort `bodyMedium` daneben (Tafel, Blätter, Legende).
 */
@Composable
fun EvidenceMark(level: EvidenceLevel, modifier: Modifier = Modifier, withWord: Boolean = false) {
    val (color, filled) = when (level) {
        EvidenceLevel.WELL_SUPPORTED -> AtemColors.EvidenceGood to EVIDENCE_DOTS
        EvidenceLevel.STUDIED -> AtemColors.EvidenceTested to EVIDENCE_DOTS - 1
        EvidenceLevel.LITTLE_STUDIED -> AtemColors.EvidenceLittle to 1
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        Canvas(Modifier.size(AtemDimens.EvidenceDotsWidth, AtemDimens.EvidenceDot)) {
            val dot = AtemDimens.EvidenceDot.toPx()
            val gap = (size.width - EVIDENCE_DOTS * dot) / (EVIDENCE_DOTS - 1)
            val stroke = AtemDimens.BorderControl.toPx()
            repeat(EVIDENCE_DOTS) { i ->
                val center = Offset(dot / 2 + i * (dot + gap), size.height / 2)
                if (i < filled) drawCircle(color, radius = dot / 2, center = center)
                drawCircle(color, radius = (dot - stroke) / 2, center = center, style = Stroke(stroke))
            }
        }
        if (withWord) Text(evidenceWord(level), style = MaterialTheme.typography.bodyMedium, color = color)
    }
}

private const val EVIDENCE_DOTS = 3

/**
 * Marke der Lehre (Tafel `.rn-lehre`): offene Raute (9 dp, Rand 1,5) und „Lehre · nicht untersucht“ in
 * [AtemColors.Lore], `bodyMedium`. Nie in einer Farbe der Studienlage (Energetik und jede Lehre-Aussage tragen
 * sie). Mit [heading] ist sie die Überschrift des Abschnitts „Lehre“ (RN-3, RN-31). Bricht nur bei großer
 * Schrift zwischen Wörtern, die Raute bleibt auf der ersten Zeile.
 */
@Composable
fun LoreMark(
    modifier: Modifier = Modifier,
    text: String = stringResource(R.string.v3_lore_mark),
    heading: Boolean = false,
) {
    val style = MaterialTheme.typography.bodyMedium
    val line = rememberLineHeight(style)
    Row(
        modifier.semantics(mergeDescendants = true) { if (heading) heading() },
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        verticalAlignment = Alignment.Top,
    ) {
        LoreDiamond(Modifier.size(AtemDimens.EvidenceDot * DIAMOND_BOX, line))
        Text(text, style = style, color = AtemColors.Lore)
    }
}

/**
 * Die offene Raute der Lehre (9 dp, Rand 1,5 in [AtemColors.Lore]) mittig in [modifier] – gemeinsam für [LoreMark], den
 * Lehre-Teil von [SegmentedChoice] und als Zeichen vor Köpfen und Zeilen der Lehre (Yoga-Lehre RN-38: Inhalt, Abschnitte,
 * Zeitstrahl). Rein zeichnend: Den Namen „Lehre“ trägt die Zeile oder der Kopf.
 */
@Composable
fun LoreDiamond(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(AtemDimens.EvidenceDot)) {
            val stroke = AtemDimens.BorderControl.toPx()
            rotate(DIAMOND_TURN) {
                drawRect(AtemColors.Lore, topLeft = Offset(stroke / 2, stroke / 2), size = Size(size.width - stroke, size.height - stroke), style = Stroke(stroke))
            }
        }
    }
}

/**
 * Abschnitt der Lehre (Tafel `.rn-lehre-teil`): Linie links ([AtemDimens.BorderLore], [AtemColors.Lore]),
 * Einzug [AtemSpace.Row], Inhalt untereinander. So bleibt Lehre auch im Fließtext getrennt von dem, was
 * Studien sagen.
 */
@Composable
fun LoreSection(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    RuledColumn(AtemColors.Lore, modifier, content)
}

/**
 * Warn-Abschnitt (Tafel `.rn-warn-teil`, RN-17): Linie links in [AtemColors.Caution], darin [title] als
 * Warnzeile (Zeichen und Satz, Überschrift) und die Hinweise als Aufzählung in [AtemColors.Text]. Für intensive
 * Übungen oben auf der Tafel („Intensiv: bitte vor dem ersten Mal lesen“) – eine Stelle, keine zweite Liste.
 */
@Composable
fun CautionSection(title: String, lines: List<String>, modifier: Modifier = Modifier) {
    RuledColumn(AtemColors.Caution, modifier) {
        CautionLine(title, modifier = Modifier.semantics { heading() })
        BulletList(lines)
    }
}

/** Spalte mit einer Linie links in [color] (Lehre, Warnung), Einzug [AtemSpace.Row]. */
@Composable
private fun RuledColumn(color: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val w = AtemDimens.BorderLore.toPx()
                drawLine(color, Offset(w / 2, 0f), Offset(w / 2, size.height), w)
            }
            .padding(start = AtemSpace.Row, top = AtemSpace.Tight, bottom = AtemSpace.Tight),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        content = content,
    )
}

// Die Raute ist ein um 45° gedrehtes Quadrat; ihr Kasten ist so breit wie die Diagonale (Tafel: Rand 2 dp um 9 dp).
private const val DIAMOND_TURN = 45f
internal const val DIAMOND_BOX = 1.45f

/**
 * Rhythmuskurve (Tafel `svg.rn-rk`): statt der Atemfigur in Listen ein Atemzug aus den echten Werten
 * ([rhythm]), 48 × 28 dp, Strich [AtemColors.Text2] 1,5 dp, runde Enden, keine Füllung, kein Glut
 * (KOMP-04). Oben = eingeatmet, unten = ausgeatmet, die Breite ist ein Atemzug. Ohne Halten weich
 * (waagrechte Tangenten in der Mitte jeder Phase), mit Halten gerade Linien und Halten waagrecht –
 * so wie die Pfade in RN-NOTIZEN. Rein zeichnend, ohne Semantik; den Takt nennt der Text der Zeile.
 */
@Composable
fun RhythmLine(rhythm: BreathRhythm, modifier: Modifier = Modifier) {
    Canvas(modifier.size(AtemDimens.RhythmLineWidth, AtemDimens.RhythmLineHeight)) {
        val u = size.width / RHYTHM_W
        val path = rhythmPath(
            rhythm = rhythm,
            left = RHYTHM_LEFT * u,
            right = RHYTHM_RIGHT * u,
            empty = RHYTHM_EMPTY * u,
            full = RHYTHM_FULL * u,
            smooth = rhythm.steps.none { it.hold },
        )
        drawPath(path, AtemColors.Text2, style = Stroke(AtemDimens.RhythmLineStroke.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Rhythmuskurve der Stille (Tafel RN-44): eine flache Linie in derselben Größe wie [RhythmLine]. */
@Composable
fun StillnessLine(modifier: Modifier = Modifier) {
    Canvas(modifier.size(AtemDimens.RhythmLineWidth, AtemDimens.RhythmLineHeight)) {
        val u = size.width / RHYTHM_W
        drawLine(
            color = AtemColors.Text2,
            start = Offset(RHYTHM_LEFT * u, STILLNESS_Y * u),
            end = Offset(RHYTHM_RIGHT * u, STILLNESS_Y * u),
            strokeWidth = AtemDimens.RhythmLineStroke.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Pfad eines Atemzugs in einem Rechteck: x von [left] bis [right] über die Zeit, y von [empty]
 * (leer) bis [full] (voll). [smooth]: jede Phase als Bogen mit waagrechten Tangenten in ihrer Mitte;
 * sonst gerade Linien. Gemeinsam für [RhythmLine] und die Kurve mit Stift ([BreathForm]).
 */
internal fun rhythmPath(rhythm: BreathRhythm, left: Float, right: Float, empty: Float, full: Float, smooth: Boolean): Path {
    val cycle = rhythm.cycleMillis.coerceAtLeast(1L).toFloat()
    fun x(millis: Long) = left + (right - left) * millis / cycle
    fun y(level: Float) = empty + (full - empty) * level
    val path = Path()
    var t = 0L
    rhythm.steps.forEachIndexed { i, step ->
        val x0 = x(t)
        val y0 = y(step.level.from)
        t += step.millis
        val x1 = x(t)
        val y1 = y(step.level.to)
        if (i == 0) path.moveTo(x0, y0)
        if (smooth && y0 != y1) {
            val mid = (x0 + x1) / 2
            path.cubicTo(mid, y0, mid, y1, x1, y1)
        } else {
            path.lineTo(x1, y1)
        }
    }
    return path
}

// Maße der Rhythmuskurve im Raster der Tafel (viewBox 48 × 28): x 3…45, voll oben 5, leer unten 23.
private const val RHYTHM_W = 48f
private const val RHYTHM_LEFT = 3f
private const val RHYTHM_RIGHT = 45f
private const val RHYTHM_FULL = 5f
private const val RHYTHM_EMPTY = 23f
private const val STILLNESS_Y = 18.5f
