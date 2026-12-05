package app.atemkraft.ui.wissen

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.LoreDiamond
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.MarkAfter
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.SectionHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import kotlinx.coroutines.flow.first
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Was die Yoga-Lehre auslöst; die Wege gehören der Schale. [onChapter] öffnet ein Kapitel (aus dem Inhalt obenauf; aus einem
 * Kapitel – „Nächstes Kapitel ›“, Sprung des Zeitstrahls – an dessen Stelle), [onExercise] die Kurz-Tafel einer Übung über der
 * Seite, [onDaily] das Blatt „Muster des Tages“, [onEnergetics] den Körper in der Energetik, [onTerms] die Begriffe.
 */
@Immutable
class LehreActions(
    val onBack: () -> Unit,
    val onChapter: (chapter: String) -> Unit,
    val onExercise: (id: String, name: String) -> Unit,
    val onDaily: () -> Unit,
    val onEnergetics: () -> Unit,
    val onTerms: () -> Unit,
)

/**
 * Yoga-Lehre, Inhalt (Seitentyp Lese-Kapitel als Übersicht, RN-38; Eigentümer 2026-12-03: die lange Seite war
 * unübersichtlich, Zurück verlor die Stelle): Kopf „Yoga-Lehre“ mit Zurück ([back]: die Seite darunter), die Einleitung
 * mit dem Satz zur Raute, „Weiterlesen: <Kapitel> ›“ ([LehreReading.last], nur im laufenden Prozess), unter „Inhalt“ je
 * Kapitel ein Band mit einem Satz ([ChapterRow]) und am Ende „Begriffe ›“. Ein Kapitel ist eine eigene Seite darüber
 * ([LehreKapitelScreen]): Zurück führt Schritt für Schritt Kapitel › Inhalt › woher man kam.
 *
 * Lehre trägt die Raute und `Lore`, nie eine Farbe der Studienlage. Keine Atemfigur (KOMP-04). Alle Texte aus den Inhalten
 * (YogaLehre, Atemlehre, Pranayama, LearnContent, eine Stelle je Text); Sanskrit nur von dort (F3). Eine Spalte, höchstens
 * [AtemDimens.ContentMaxWidth], mittig (auch quer); unten die Mini-Leiste ([miniBar]).
 */
@Composable
fun LehreScreen(
    actions: LehreActions,
    back: WissenBack,
    reading: LehreReading,
    miniBar: @Composable () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
) {
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(title = stringResource(R.string.lehre_title), onBack = actions.onBack, backDescription = backDescription(back))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()) {
                Intro()
                reading.last?.let { last -> LehreContinueLink(last, onClick = { actions.onChapter(last) }) }
                SectionHeader(stringResource(R.string.lehre_toc))
                YogaLehre.anchors.forEachIndexed { i, chapter -> ChapterRow(chapter, onClick = { actions.onChapter(chapter) }, divider = i > 0) }
                TermsRow(actions.onTerms)
                Spacer(Modifier.heightIn(min = AtemSpace.Group))
            }
        }
        miniBar()
    }
}

/**
 * Ein Kapitel der Yoga-Lehre (RN-38, ein Abschnitt der früheren langen Seite; 2026-12-04): Kopf mit dem Namen des Kapitels und
 * „Zurück zur Yoga-Lehre“ (darunter liegt immer der Inhalt), darin der Abschnitt flach – höchstens eine Ebene aufklappbarer
 * Zeilen – und am Ende „Nächstes Kapitel“ (das letzte: „Begriffe ›“). Zurück schließt keine Zeile (Zurück = Ebene).
 *
 * Die Lesestelle bleibt ([reading]): Scrollstand und offene Zeilen stehen beim nächsten Öffnen wieder da, auch wenn der Eintrag
 * im Stapel inzwischen weg war. [focus]: eine Muster-Karte im Kapitel „Die Muster“ (aus Tafel oder Editor) – einmal aufgeklappt
 * und nach oben geholt, der Fokus auf ihrem Kopf. [expanded] öffnet alle Zeilen, [vayu] ist die erste Wahl der *vāyus*
 * (beides Szenen).
 */
@Composable
fun LehreKapitelScreen(
    chapter: String,
    actions: LehreActions,
    reading: LehreReading,
    miniBar: @Composable () -> Unit,
    focus: String? = null,
    expanded: Boolean = false,
    vayu: Vayu = DEFAULT_VAYU,
    scrollState: ScrollState = rememberScrollState(reading.scrollOf(chapter)),
) {
    val target = remember(focus) { lehreFocusOf(focus) }
    val pattern = target.patternId?.takeIf { target.anchor == chapter }
    val jumps = rememberLehreJumps(scrollState)
    var focusDone by rememberSaveable { mutableStateOf(pattern == null) }
    LaunchedEffect(focusDone) {
        if (focusDone || pattern == null) return@LaunchedEffect
        reading.setOpen(LehreReading.rowKey(LehreReading.KIND_PATTERN, pattern), true)
        jumps.jumpWhenPlaced(pattern)
        focusDone = true
    }
    LaunchedEffect(reading, chapter) { reading.opened(chapter) }
    // Der Scrollstand geht laufend in die Lesestellen: Kommt das Kapitel wieder, steht es dort.
    LaunchedEffect(reading, chapter, scrollState) { snapshotFlow { scrollState.value }.collect { reading.keepScroll(chapter, it) } }
    val page = LehrePage(actions, jumps, expanded, reading, vayu)
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(title = sectionTitle(chapter), onBack = actions.onBack, backDescription = stringResource(R.string.wissen_back_lore))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth().onPlaced { jumps.content = it }) {
                ChapterBody(chapter, page)
                ChapterEnd(chapter, actions)
                Spacer(Modifier.heightIn(min = AtemSpace.Group))
            }
        }
        miniBar()
    }
}

/** Der Abschnitt des Kapitels [chapter] (LehreParts.kt, LehreVayus.kt). */
@Composable
private fun ChapterBody(chapter: String, page: LehrePage) {
    when (chapter) {
        YogaLehre.PHASES -> PhasesPart()
        YogaLehre.VAYUS -> VayusPart(page)
        YogaLehre.RULES -> RulesPart()
        YogaLehre.BASICS -> BasicsPart(page)
        YogaLehre.TECHNIQUES -> TechniquesPart(page)
        YogaLehre.PATTERNS -> PatternsPart(page)
        YogaLehre.INFLUENCES -> InfluencesPart(page)
        YogaLehre.SOURCES -> SourcesPart()
        else -> HistoryPart(page)
    }
}

/** Am Ende eines Kapitels: „Nächstes Kapitel“ mit seinem Band (an Stelle dieses Kapitels); nach dem letzten „Begriffe ›“. */
@Composable
private fun ChapterEnd(chapter: String, actions: LehreActions) {
    val next = nextChapter(chapter)
    if (next == null) {
        TermsRow(actions.onTerms)
        return
    }
    Column(Modifier.fillMaxWidth()) {
        SectionHeader(stringResource(R.string.lehre_next))
        ChapterRow(next, onClick = { actions.onChapter(next) }, divider = false)
    }
}

/**
 * Ein Kapitel als Zeile (Inhalt und „Nächstes Kapitel“, [ListRow]): der Name (Sanskrit kursiv), direkt dahinter die Raute bei
 * Lehre bzw. beim Zeitstrahl der Kreis (Lehre und Forschung) – hinter dem Namen wie „Energetik ◇“, damit die linke Kante gerade
 * bleibt (Design-Audit 2026-12-05: Rauten nur vor einem Teil der Zeilen ergaben eine zackige Kante). Den Satz des Kapitels
 * trägt nur das Kapitel selbst (er steht dort als Einleitung; Entscheid des Eigentümers 2026-12-05: Titel und höchstens eine
 * Meta-Zeile, Teaser nicht in Listen). Linie oben nur mit [divider]. TalkBack: ein Stopp, „Name, Lehre“.
 */
@Composable
internal fun ChapterRow(chapter: String, onClick: () -> Unit, modifier: Modifier = Modifier, divider: Boolean = true) {
    val title = sectionTitle(chapter)
    val mark = TocMark.of(chapter)
    val named = when (mark) {
        TocMark.DIAMOND -> stringResource(R.string.lehre_toc_lore, title.withoutMarks())
        TocMark.CIRCLE -> stringResource(R.string.lehre_history_toc)
        TocMark.NONE -> title.withoutMarks()
    }
    ListRow(
        title = title,
        onClick = onClick,
        modifier = modifier,
        spoken = named,
        divider = divider,
        titleContent = { titleModifier -> MarkedTitle(title, mark, titleModifier) },
    )
}

/**
 * Name einer Zeile mit dem Zeichen dahinter ([TocMark]: Raute der Lehre, Kreis für Lehre und Forschung), mittig zum Namen und
 * ohne die Zeile höher zu machen – wie hinter „Energetik ◇“ und im Kopf einer aufklappbaren Zeile ([ExpandRow]). Rein
 * zeichnend: den Namen trägt die Zeile (der Text bleibt der Name, ohne Platzhalter).
 */
@Composable
internal fun MarkedTitle(title: String, mark: TocMark, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyLarge
    if (mark == TocMark.NONE) {
        Text(italicSanskrit(title), style = style, color = AtemColors.Text, modifier = modifier)
        return
    }
    // Der Kasten füllt die Zeile (Tag des Titels für ANATOMIE); Name und Zeichen stehen links darin.
    Box(modifier) {
        MarkAfter(text = { Text(italicSanskrit(title), style = style, color = AtemColors.Text) }, mark = { Mark(mark) })
    }
}

/** „Weiterlesen: <Kapitel> ›“ (leiser Weg, in Wissen und im Inhalt): öffnet das zuletzt gelesene Kapitel an seiner Stelle. */
@Composable
internal fun LehreContinueLink(chapter: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val text = stringResource(R.string.lehre_continue, sectionTitle(chapter))
    TextLink(
        text.withoutMarks(),
        onClick = onClick,
        annotated = italicSanskrit(text),
        modifier = modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Tight),
    )
}

/**
 * Was die Abschnitte brauchen: Wege ([actions]), die Lage der Muster-Karten für den Sprung ([jumps]), ob alle Zeilen offen
 * stehen ([expanded], Szenen), die Lesestellen ([reading]: offene Zeilen, Wahl der *vāyus*) und die erste Wahl der *vāyus*
 * ([vayu]).
 */
@Immutable
internal class LehrePage(
    val actions: LehreActions,
    val jumps: LehreJumps,
    val expanded: Boolean,
    val reading: LehreReading,
    val vayu: Vayu,
) {
    /** Ist die Zeile [id] der Art [kind] offen (in den Szenen alle)? */
    fun isOpen(kind: String, id: String): Boolean = expanded || reading.isOpen(LehreReading.rowKey(kind, id))

    /** Klappt die Zeile [id] der Art [kind] auf oder zu; sie bleibt so, bis man es ändert (Lesestelle). */
    fun setOpen(kind: String, id: String, open: Boolean) = reading.setOpen(LehreReading.rowKey(kind, id), open)
}

/**
 * Sprünge in der Seite: Lage der Abschnitte und Muster-Karten im Inhalt ([place]), Sprung mit Scrollen und Fokus ([jump]).
 * Der Fokus geht an den Kopf des Ziels ([target]), ein Bild nach dem Tipp ([FocusMove]).
 */
@Stable
internal class LehreJumps(private val scrollState: ScrollState, private val reduceMotion: Boolean, val move: FocusMove) {
    var content: LayoutCoordinates? = null
    private val places = mutableStateMapOf<String, LayoutCoordinates>()
    var target by mutableStateOf<String?>(null)
        private set

    /** Zählt die Sprünge aus einem Tipp; die Seite führt jeden einmal aus ([perform]). */
    var requests by mutableIntStateOf(0)
        private set

    /** Merkt die Lage von [key] (Abschnitt oder Muster-Karte). */
    fun place(key: String, coordinates: LayoutCoordinates) {
        if (places[key] !== coordinates) places[key] = coordinates
    }

    /** Lage von [key] im Inhalt, null, solange nicht gesetzt. */
    private fun yOf(key: String): Int? {
        val c = content?.takeIf { it.isAttached } ?: return null
        val p = places[key]?.takeIf { it.isAttached } ?: return null
        return c.localPositionOf(p, Offset.Zero).y.toInt()
    }

    /** Sprung zu [key] aus einem Tipp: scrollt ihn nach oben und setzt den Fokus auf seinen Kopf ([perform]). */
    fun jump(key: String) {
        target = key
        requests++
    }

    /** Führt den letzten Sprung aus (aus einem Effekt der Seite). */
    suspend fun perform() {
        val y = target?.let(::yOf) ?: return
        move.request()
        if (reduceMotion) scrollState.scrollTo(y) else scrollState.animateScrollTo(y)
    }

    /** Sprung beim Öffnen der Seite: wartet, bis [key] gesetzt ist, und springt ohne Bewegung. */
    suspend fun jumpWhenPlaced(key: String) {
        snapshotFlow { places[key] }.first { it != null }
        withFrameNanos { }
        val y = yOf(key) ?: return
        target = key
        move.request()
        scrollState.scrollTo(y)
    }
}

@Composable
internal fun rememberLehreJumps(scrollState: ScrollState): LehreJumps {
    val reduceMotion = rememberReduceMotion()
    val move = rememberFocusMove()
    val jumps = remember(scrollState, reduceMotion, move) { LehreJumps(scrollState, reduceMotion, move) }
    LaunchedEffect(jumps, jumps.requests) {
        if (jumps.requests > 0) jumps.perform()
    }
    return jumps
}

/** Merkt die Lage dieses Elements als [key] für Sprünge. */
internal fun Modifier.jumpPlace(jumps: LehreJumps, key: String): Modifier = onPlaced { jumps.place(key, it) }

/** Ziel des Fokus nach einem Sprung zu [key] (fokussierbar nur dann, wie die Köpfe von „Alle Übungen“). */
internal fun Modifier.jumpFocus(jumps: LehreJumps, key: String): Modifier = if (jumps.target == key) focusMoveTarget(jumps.move).focusable() else this

/** Einleitung (RN-38 `.yl-auf`): ein Satz zur Lehre, dann wo die Raute steht – die Marke in `Lore`. */
@Composable
private fun Intro() {
    // Die Marke bleibt beisammen: Keine Zeile endet mit „·“ (LAYOUT-03).
    val mark = stringResource(DesignR.string.v3_lore_mark).replace(" ", "\u00A0")
    val note = stringResource(R.string.lehre_mark_note, mark)
    val annotated = remember(note, mark) {
        val at = note.indexOf(mark)
        buildAnnotatedString {
            if (at < 0) {
                append(note)
            } else {
                append(note.substring(0, at))
                withStyle(SpanStyle(color = AtemColors.Lore)) { append(mark) }
                append(note.substring(at + mark.length))
            }
        }
    }
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        Text(italicSanskrit(YogaLehre.intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        Text(annotated, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/** Name eines Kapitels (Inhalt, Kopf, „Weiterlesen“): Titel mit Sanskrit aus den Inhalten. */
@Composable
internal fun sectionTitle(anchor: String): String = when (anchor) {
    YogaLehre.PHASES -> stringResource(R.string.lehre_phases)
    YogaLehre.VAYUS -> YogaLehre.vayusTitle
    YogaLehre.RULES -> stringResource(R.string.lehre_rules)
    YogaLehre.BASICS -> stringResource(R.string.lehre_basics)
    YogaLehre.TECHNIQUES -> stringResource(R.string.lehre_techniques)
    YogaLehre.PATTERNS -> stringResource(R.string.lehre_patterns)
    YogaLehre.INFLUENCES -> stringResource(R.string.lehre_influences)
    YogaLehre.SOURCES -> stringResource(R.string.lehre_sources)
    else -> stringResource(R.string.lehre_history)
}

/** Zeichen vor einem Eintrag: Raute (Lehre), leer (gemischt, belegt) oder Kreis (Lehre und Forschung). */
internal enum class TocMark {
    DIAMOND,
    NONE,
    CIRCLE,
    ;

    companion object {
        fun of(anchor: String): TocMark = when (anchor) {
            in LORE_ANCHORS -> DIAMOND
            YogaLehre.HISTORY -> CIRCLE
            else -> NONE
        }
    }
}

/** Raute, Kreis oder leerer Platz derselben Breite ([AtemDimens.IconMark]). Rein zeichnend. */
@Composable
internal fun Mark(mark: TocMark, modifier: Modifier = Modifier) {
    when (mark) {
        TocMark.DIAMOND -> LoreDiamond(modifier.size(AtemDimens.IconMark))

        TocMark.NONE -> Spacer(modifier.width(AtemDimens.IconMark))

        TocMark.CIRCLE -> Box(modifier.size(AtemDimens.IconMark), contentAlignment = Alignment.Center) {
            Box(Modifier.size(AtemDimens.EvidenceDot).border(AtemDimens.BorderControl, AtemColors.Text2, CircleShape))
        }
    }
}

/**
 * Der Abschnitt eines Kapitels (RN-38 `.yl-teil`): flach unter dem Kopf der Seite, bei Lehre zuerst die Marke „Lehre · nicht
 * untersucht“ (nie Studienfarbe), darunter [content]. Kein Innenrand an den Seiten: Zeilen gehen über die volle Breite, Text
 * setzt [Inset].
 */
@Composable
internal fun LehrePart(anchor: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = AtemSpace.Row, bottom = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Row),
    ) {
        if (anchor in LORE_ANCHORS) LoreMark(Inset)
        content()
    }
}

/** Innenrand der Seite für Text in einem Abschnitt (RN-38: 20 dp). */
internal val Inset: Modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge)

/** Leiser Satz unter dem Kopf (RN-38 `.rn-klein`), Sanskrit kursiv. */
@Composable
internal fun PartNote(text: String) {
    Text(italicSanskrit(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Inset)
}

/** Ein Wort mit Sanskrit als Beschriftung eines Knopfs. */
internal fun label(text: String): AnnotatedString = italicSanskrit(text)
