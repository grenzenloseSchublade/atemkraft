package app.atemkraft.ui.wissen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/**
 * Lesestellen der Yoga-Lehre (Eigentümer 2026-12-03: „man findet die Stelle nie wieder“): das zuletzt geöffnete Kapitel
 * ([last], für „Weiterlesen: … ›“ in Wissen und im Inhalt), je Kapitel der Scrollstand ([scrollOf]), die offenen Zeilen
 * (Grundlagen, Techniken, Muster; [isOpen]) und die Wahl der *vāyus* ([vayu]). So steht ein Kapitel wieder an derselben
 * Stelle, auch wenn sein Eintrag im Stapel inzwischen weg ist (Inhalt › Kapitel › Zurück › dasselbe Kapitel, „Nächstes
 * Kapitel ›“, ein Verweis, der den Stapel kürzt).
 *
 * Nur im laufenden Prozess: Die Schale hält es mit [rememberLehreReading] im Zustand der Activity (übersteht Drehen und das
 * Neuerstellen, nicht das Beenden der App). Kein Feld in DataStore oder Room, nichts verlässt das Gerät (SEC-PRIV-04).
 */
@Stable
class LehreReading private constructor(last: String?, vayu: String?, scroll: Map<String, Int>, open: Collection<String>) {
    constructor() : this(null, null, emptyMap(), emptyList())

    /** Das zuletzt geöffnete Kapitel (Kennung aus `YogaLehre.anchors`), sonst null. */
    var last: String? by mutableStateOf(last)
        private set

    /** Name der gewählten *vāyu* (`Vayu.name`), sonst null (dann die Vorgabe). */
    var vayu: String? by mutableStateOf(vayu)

    // Nur beim Öffnen eines Kapitels gelesen, nie beim Zeichnen: keine Zustandsquelle (sonst zeichnete jedes Scrollbild neu).
    private val scroll = HashMap(scroll)
    private val open = mutableStateMapOf<String, Boolean>().apply { open.forEach { put(it, true) } }

    /** [chapter] ist geöffnet: Es ist das Kapitel von „Weiterlesen“. */
    fun opened(chapter: String) {
        last = chapter
    }

    /** Scrollstand von [chapter] in Pixeln, 0 beim ersten Lesen. */
    fun scrollOf(chapter: String): Int = scroll[chapter] ?: 0

    /** Merkt den Scrollstand [y] von [chapter]. */
    fun keepScroll(chapter: String, y: Int) {
        scroll[chapter] = y
    }

    /** Ist die Zeile [key] aufgeklappt ([rowKey])? */
    fun isOpen(key: String): Boolean = open[key] == true

    /** Klappt die Zeile [key] auf oder zu. */
    fun setOpen(key: String, expanded: Boolean) {
        if (expanded) open[key] = true else open.remove(key)
    }

    companion object {
        /** Kennung einer aufklappbaren Zeile: Art ([KIND_TOPIC], [KIND_TECHNIQUE], [KIND_PATTERN]) und ihre Kennung. */
        fun rowKey(kind: String, id: String): String = "$kind:$id"

        const val KIND_TOPIC = "grundlage"
        const val KIND_TECHNIQUE = "technik"
        const val KIND_PATTERN = "muster"

        private const val NONE = ""
        private const val SCROLL = "s:"
        private const val OPEN = "o:"

        /** Für den Zustand der Activity, als Liste von Texten: zuerst Kapitel und *vāyu*, dann Scrollstände und offene Zeilen. */
        val Saver: Saver<LehreReading, Any> = listSaver(
            save = { reading ->
                listOf(reading.last ?: NONE, reading.vayu ?: NONE) +
                    reading.scroll.map { (chapter, y) -> "$SCROLL$chapter=$y" } +
                    reading.open.keys.map { "$OPEN$it" }
            },
            restore = { items ->
                val scroll = items.drop(2).filter { it.startsWith(SCROLL) }.mapNotNull { item ->
                    val body = item.removePrefix(SCROLL)
                    val at = body.lastIndexOf('=')
                    body.substring(at + 1).toIntOrNull()?.takeIf { at > 0 }?.let { body.substring(0, at) to it }
                }.toMap()
                LehreReading(
                    last = items.getOrNull(0)?.ifEmpty { null },
                    vayu = items.getOrNull(1)?.ifEmpty { null },
                    scroll = scroll,
                    open = items.drop(2).filter { it.startsWith(OPEN) }.map { it.removePrefix(OPEN) },
                )
            },
        )
    }
}

/** Die Lesestellen der Lehre für die ganze Schale (ein Halter für Wissen, Inhalt und Kapitel; [LehreReading]). */
@Composable
fun rememberLehreReading(): LehreReading = rememberSaveable(saver = LehreReading.Saver) { LehreReading() }
