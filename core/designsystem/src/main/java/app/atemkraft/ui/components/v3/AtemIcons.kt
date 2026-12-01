package app.atemkraft.ui.components.v3

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Linien-Symbole der neuen Oberfläche, gezeichnet wie auf den Tafeln (Raster 24, Strich 1,8,
 * runde Enden, eine Farbe über `tint`): eigene Gestaltung, keine Fremd-Icons. Jedes Symbol steht in
 * einem Knopf mit Namen oder neben seinem Wort (ICON-02); allein trägt keines eine Bedeutung.
 */
object AtemIcons {
    /** Zurück (Kopfzeile). */
    val Back: ImageVector by lazy { lineIcon("v3.back", "M15 5l-7 7 7 7") }

    /** Führt weiter (Chevron am Ende eines Bands). */
    val Chevron: ImageVector by lazy { lineIcon("v3.chevron", "M9 5l7 7-7 7", stroke = CHEVRON_STROKE) }

    /** Schließen (✕ der Schicht). */
    val Close: ImageVector by lazy { lineIcon("v3.close", "M6 6l12 12M18 6L6 18") }

    /** „Mehr“ im Raum: drei ruhige Wellen statt Hamburger. */
    val More: ImageVector by lazy { lineIcon("v3.more", "M4 8c3-2 13-2 16 0", "M4 13c3-2 13-2 16 0", "M4 18c3-2 13-2 16 0") }

    /** Warnung: Dreieck mit Ausrufezeichen (nie allein, immer mit Satz oder Wort). */
    val Caution: ImageVector by lazy { lineIcon("v3.caution", "M12 3.6 2.6 20h18.8z", "M12 9.8v4.6M12 17.4v.1", stroke = CAUTION_STROKE) }

    /** Führung „Welle“ (Vibration). */
    val Wave: ImageVector by lazy { lineIcon("v3.wave", "M3 14c3-6 6-6 9 0s6 6 9 0") }

    /** Führung „Ton“. */
    val Tone: ImageVector by lazy { lineIcon("v3.tone", "M9 18V6l10-2v12", "M6.5 15.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5z", "M16.5 13.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5z") }

    /** Führung „Stimme“. */
    val Voice: ImageVector by lazy { lineIcon("v3.voice", "M5 10v4M9 7v10M13 9v6M17 6v12") }

    /** Führung „Stimme aus“ (durchgestrichen). */
    val VoiceOff: ImageVector by lazy { lineIcon("v3.voiceOff", "M5 10v4M9 7v10M13 9v6M17 6v12", "M3 21L21 3") }

    /** „gleich dunkel“ (Beim Atmen dunkel): Mondsichel. */
    val Dark: ImageVector by lazy { lineIcon("v3.dark", "M19.5 14.5A7.5 7.5 0 0 1 9.5 4.5a7.5 7.5 0 1 0 10 10z") }

    /** „Zuletzt“: Uhr mit Rückwärtspfeil. */
    val Recent: ImageVector by lazy { lineIcon("v3.recent", "M4.5 12a7.5 7.5 0 1 0 2.2-5.3", "M4.5 4.5v4h4", "M12 8.5V12l2.5 1.8") }

    /** Zeichen „Tut mir gut“ ◉: Ring und Punkt, wie das Zeichen der App. */
    val TutMirGut: ImageVector by lazy { markIcon("v3.tutMirGut", ringStroke = MARK_STROKE) }

    /** ◉ als Listenmarke (14 dp): Ring etwas kräftiger, damit er klein nicht zerfällt. */
    val TutMirGutSmall: ImageVector by lazy { markIcon("v3.tutMirGutSmall", ringStroke = MARK_SMALL_STROKE) }
}

private const val VIEWPORT = 24f
private const val LINE_STROKE = 1.8f
private const val CHEVRON_STROKE = 2f
private const val CAUTION_STROKE = 2f
private const val MARK_STROKE = 1.75f
private const val MARK_SMALL_STROKE = 2.4f

// Die Farbe ist nur ein Platzhalter: `Icon(tint = …)` färbt das ganze Symbol um.
private val Placeholder = SolidColor(Color.Black)

private fun builder(name: String) = ImageVector.Builder(
    name = name,
    defaultWidth = AtemDimens.IconDefault,
    defaultHeight = AtemDimens.IconDefault,
    viewportWidth = VIEWPORT,
    viewportHeight = VIEWPORT,
)

private fun lineIcon(name: String, vararg paths: String, stroke: Float = LINE_STROKE): ImageVector = builder(name).apply {
    paths.forEach { d ->
        addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = null,
            stroke = Placeholder,
            strokeLineWidth = stroke,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
}.build()

private fun markIcon(name: String, ringStroke: Float): ImageVector = builder(name).apply {
    addPath(
        pathData = PathParser().parsePathString("M12 4a8 8 0 1 0 0 16a8 8 0 1 0 0-16z").toNodes(),
        fill = null,
        stroke = Placeholder,
        strokeLineWidth = ringStroke,
    )
    addPath(pathData = PathParser().parsePathString("M12 9a3 3 0 1 0 0 6a3 3 0 1 0 0-6z").toNodes(), fill = Placeholder)
}.build()
