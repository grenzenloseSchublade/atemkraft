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

    /** Suchen (Lupe der Suchpille, RN-13): Kreis r 6,5 um (10,5 | 10,5) und Stiel. */
    val Search: ImageVector by lazy { lineIcon("v3.search", "M17 10.5a6.5 6.5 0 1 1-13 0a6.5 6.5 0 1 1 13 0z", "M15.5 15.5L20 20") }

    /** Schließen (✕ der Schicht). */
    val Close: ImageVector by lazy { lineIcon("v3.close", "M6 6l12 12M18 6L6 18") }

    /** „Mehr“ im Raum: drei ruhige Wellen statt Hamburger. */
    val More: ImageVector by lazy { lineIcon("v3.more", "M4 8c3-2 13-2 16 0", "M4 13c3-2 13-2 16 0", "M4 18c3-2 13-2 16 0") }

    /** Warnung: Dreieck mit Ausrufezeichen (nie allein, immer mit Satz oder Wort). */
    val Caution: ImageVector by lazy { lineIcon("v3.caution", "M12 3.6 2.6 20h18.8z", "M12 9.8v4.6M12 17.4v.1", stroke = CAUTION_STROKE) }

    /** Führung „Welle“ (Vibration). */
    val Wave: ImageVector by lazy { lineIcon("v3.wave", "M3 14c3-6 6-6 9 0s6 6 9 0") }

    /** Führung „Welle aus“ (durchgestrichen, Sinne-Schalter aus). */
    val WaveOff: ImageVector by lazy { lineIcon("v3.waveOff", "M3 14c3-6 6-6 9 0s6 6 9 0", "M3 21L21 3") }

    /** Führung „Ton“. */
    val Tone: ImageVector by lazy { lineIcon("v3.tone", "M9 18V6l10-2v12", "M6.5 15.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5z", "M16.5 13.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5z") }

    /** Führung „Ton aus“ (durchgestrichen, Sinne-Schalter aus). */
    val ToneOff: ImageVector by lazy {
        lineIcon("v3.toneOff", "M9 18V6l10-2v12", "M6.5 15.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5z", "M16.5 13.5a2.5 2.5 0 1 0 0 5a2.5 2.5 0 1 0 0-5z", "M3 21L21 3")
    }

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

    /**
     * „Wo bin ich?“: Ortsmarke mit offenem Kreis (E7, NN/g 4 „ein Zeichen, eine Bedeutung“). Bis dahin derselbe Ring
     * mit Punkt wie ◉ „Tut mir gut“ – am Ende heißt ◉ Merken, in der Sitzung hieß es Ansage.
     */
    val WhereAmI: ImageVector by lazy {
        lineIcon("v3.whereAmI", "M12 21c-3.6-3.7-6.5-7.1-6.5-10.6a6.5 6.5 0 0 1 13 0c0 3.5-2.9 6.9-6.5 10.6z", "M14.3 10.4a2.3 2.3 0 1 1-4.6 0a2.3 2.3 0 1 1 4.6 0z")
    }

    /** Zeichen der App, drei Ringe wie im Launcher (RN-34 `.er-app`, Vorschau der Benachrichtigung) – nicht das ◉ „Tut mir gut“. */
    val AppMark: ImageVector by lazy {
        lineIcon(
            "v3.appMark",
            "M3 12a9 9 0 1 0 18 0a9 9 0 1 0 -18 0",
            "M6.5 12a5.5 5.5 0 1 0 11 0a5.5 5.5 0 1 0 -11 0",
            "M10 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
        )
    }

    /** Minimieren der laufenden Übung: Pfeil nach unten auf eine Linie. */
    val Minimize: ImageVector by lazy { lineIcon("v3.minimize", "M6 9l6 6 6-6", "M5 20h14") }

    /** Ton an (Lautsprecher mit Wellen). */
    val Sound: ImageVector by lazy { lineIcon("v3.sound", "M4 9.5h3.5L12 6v12l-4.5-3.5H4z", "M15.5 9a4.2 4.2 0 0 1 0 6M18 6.5a7.8 7.8 0 0 1 0 11") }

    /** Ton aus (Lautsprecher mit ✕). */
    val SoundOff: ImageVector by lazy { lineIcon("v3.soundOff", "M4 9.5h3.5L12 6v12l-4.5-3.5H4z", "M16 9.5l5 5M21 9.5l-5 5") }

    /** Pause (zwei Balken, gefüllt). */
    val Pause: ImageVector by lazy {
        fillIcon(
            "v3.pause",
            "M8 5h0.5a1.5 1.5 0 0 1 1.5 1.5v11a1.5 1.5 0 0 1-1.5 1.5h-0.5a1.5 1.5 0 0 1-1.5-1.5v-11a1.5 1.5 0 0 1 1.5-1.5z",
            "M15.5 5h0.5a1.5 1.5 0 0 1 1.5 1.5v11a1.5 1.5 0 0 1-1.5 1.5h-0.5a1.5 1.5 0 0 1-1.5-1.5v-11a1.5 1.5 0 0 1 1.5-1.5z",
        )
    }

    /** „Erst zeigen“ (Auge): die Einführung einer Übung zum Zuschauen (Eigentümer 2026-12-09). */
    val Show: ImageVector by lazy {
        lineIcon("v3.show", "M2.5 12c2.2-4.1 5.6-6.5 9.5-6.5s7.3 2.4 9.5 6.5c-2.2 4.1-5.6 6.5-9.5 6.5S4.7 16.1 2.5 12z", "M15 12a3 3 0 1 1-6 0a3 3 0 1 1 6 0z")
    }

    /** Beginnen und Weiter (Dreieck, gefüllt). */
    val Play: ImageVector by lazy { fillIcon("v3.play", "M8 5.5v13a1 1 0 0 0 1.5 0.86l10.2-6.5a1 1 0 0 0 0-1.72L9.5 4.64A1 1 0 0 0 8 5.5z") }

    /** Hörprobe beenden (Quadrat, gefüllt). */
    val Stop: ImageVector by lazy { fillIcon("v3.stop", "M8 6h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-8a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2z") }

    /** „In die Stille“: Pfeil nach unten auf den Boden. */
    val ToStillness: ImageVector by lazy { lineIcon("v3.toStillness", "M12 4v11", "M7 10l5 5 5-5", "M5 20h14") }

    /** Pfeil „dann“ zwischen Übung und Stille (RN-5 „Resonanz-Atmung → Stille“); die Schrift hat kein „→“. */
    val Then: ImageVector by lazy { lineIcon("v3.then", "M4 12h15", "M13 6l6 6-6 6") }

    /** „Unter der Form“: nach oben, darunter schauen. */
    val Up: ImageVector by lazy { lineIcon("v3.up", "M6 15l6-6 6 6") }

    /** „Nochmal“: Kreis mit Pfeil. */
    val Again: ImageVector by lazy { lineIcon("v3.again", "M19.5 12a7.5 7.5 0 1 1-2.2-5.3", "M19.5 4.5v4h-4") }

    /** „Alles bleibt auf diesem Gerät“: Schloss. */
    val Device: ImageVector by lazy { lineIcon("v3.device", "M7 11h10a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2z", "M8 11V8a4 4 0 0 1 8 0v3") }

    /** Weniger (Stepper −, RN-23 `.ns-pm`, RN-24 „Vorher atmen“). */
    val Minus: ImageVector by lazy { lineIcon("v3.minus", "M5 12h14") }

    /** Mehr (Stepper +). */
    val Plus: ImageVector by lazy { lineIcon("v3.plus", "M12 5v14M5 12h14") }

    /** „Anpassungen zurücksetzen“ ↺ (Startleiste der Tafel und Kopf des Blatts „Anpassen“, RN-3, RN-16). */
    val Reset: ImageVector by lazy { lineIcon("v3.reset", "M4.5 12a7.5 7.5 0 1 0 7.5-7.5c-2.4 0-4.4 1-5.8 2.6", "M5.5 3.8v3.6h3.6") }

    /** Aufklappen (Pfeil nach unten); aufgeklappt dreht ihn der Aufklapper nach oben (RN-16 „Phasen anpassen“). */
    val Expand: ImageVector by lazy { lineIcon("v3.expand", "M6 9l6 6 6-6") }

    /** Löschen (Eimer, RN-31): nur mit Nachfrage. */
    val Delete: ImageVector by lazy { lineIcon("v3.delete", "M4 7h16", "M9 7V4.5h6V7", "M6.5 7l1 13h9l1-13") }

    /** Im Editor bearbeiten ✎ (RN-31). */
    val Edit: ImageVector by lazy { lineIcon("v3.edit", "M4 20h4L19 9l-4-4L4 16z", "M13.5 6.5l4 4") }

    /** „Duplizieren“ (zwei Blätter, RN-31 Fassungen). */
    val Duplicate: ImageVector by lazy {
        lineIcon("v3.duplicate", "M10.5 8.5h7.5a2 2 0 0 1 2 2v7.5a2 2 0 0 1-2 2h-7.5a2 2 0 0 1-2-2v-7.5a2 2 0 0 1 2-2z", "M15.5 8.5V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v7.5a2 2 0 0 0 2 2h2.5")
    }

    /** „Anpassen“ am Ende (RN-5, RN-5b): zwei Regler. */
    val Adjust: ImageVector by lazy {
        lineIcon("v3.adjust", "M4 7h10M18 7h2M4 17h4M12 17h8", "M14 7a2 2 0 1 0 4 0a2 2 0 1 0-4 0z", "M8 17a2 2 0 1 0 4 0a2 2 0 1 0-4 0z")
    }

    /** „In ‚Meins‘ speichern“ (Diskette, RN-26, RN-27): gespeichert ist es eine Anzeige, kein Umschalter. */
    val Save: ImageVector by lazy { lineIcon("v3.save", "M5 4h11.5L20 7.5V20H5z", "M8.5 4v4.5h7V4", "M8.5 20v-6h8v6") }

    /** „Startpunkt wählen“ ▦ (vier Felder, RN-27 Kopf des Editors). */
    val Grid: ImageVector by lazy {
        lineIcon(
            "v3.grid",
            "M5.5 4h3.5a1.5 1.5 0 0 1 1.5 1.5v3.5a1.5 1.5 0 0 1-1.5 1.5h-3.5a1.5 1.5 0 0 1-1.5-1.5v-3.5a1.5 1.5 0 0 1 1.5-1.5z",
            "M15 4h3.5a1.5 1.5 0 0 1 1.5 1.5v3.5a1.5 1.5 0 0 1-1.5 1.5h-3.5a1.5 1.5 0 0 1-1.5-1.5v-3.5a1.5 1.5 0 0 1 1.5-1.5z",
            "M5.5 13.5h3.5a1.5 1.5 0 0 1 1.5 1.5v3.5a1.5 1.5 0 0 1-1.5 1.5h-3.5a1.5 1.5 0 0 1-1.5-1.5v-3.5a1.5 1.5 0 0 1 1.5-1.5z",
            "M15 13.5h3.5a1.5 1.5 0 0 1 1.5 1.5v3.5a1.5 1.5 0 0 1-1.5 1.5h-3.5a1.5 1.5 0 0 1-1.5-1.5v-3.5a1.5 1.5 0 0 1 1.5-1.5z",
        )
    }

    /** „Als Datei sichern“ (Blatt mit Pfeil nach unten, RN-6, RN-29). */
    val File: ImageVector by lazy { lineIcon("v3.file", "M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z", "M14 3v5h5", "M12 11v6M9 14l3 3 3-3") }

    /** „Laden“ einer Stimme (RN-33 `.st-laden`): Pfeil nach unten auf eine Linie – die einzige Netzverbindung der App. */
    val Download: ImageVector by lazy { lineIcon("v3.download", "M12 4v11", "M7 10l5 5 5-5", "M5 20h14") }

    /** „Exportieren“ in der Sicherung (RN-35): Pfeil nach oben auf eine Linie. „Importieren“ trägt [Download]. */
    val Upload: ImageVector by lazy { lineIcon("v3.upload", "M12 16V5", "M7 10l5-5 5 5", "M5 20h14") }

    /** Erledigt (RN-35 „✓ Gesichert“): der Haken als Linie – das Zeichen „✓“ fehlt der Schrift. */
    val Done: ImageVector by lazy { lineIcon("v3.done", "M5 12.5l4.5 4.5L19 7.5") }

    /** „öffnet im Browser“ (RN-36 Quellcode, Datenschutz, Lizenzen): Pfeil aus dem Kasten. */
    val External: ImageVector by lazy { lineIcon("v3.external", "M14 4h6v6M20 4l-9 9", "M18 14v5a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1h5") }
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

private fun fillIcon(name: String, vararg paths: String): ImageVector = builder(name).apply {
    paths.forEach { d -> addPath(pathData = PathParser().parsePathString(d).toNodes(), fill = Placeholder) }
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
