package app.atemkraft.ui.wissen

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import app.atemkraft.data.YogaLehre
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.FocusMove
import app.atemkraft.ui.components.v3.LoreDiamond
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.components.v3.topLine
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import kotlinx.coroutines.flow.first
import app.atemkraft.core.designsystem.R as DesignR

/**
 * Was die Yoga-Lehre auslöst; die Wege gehören der Schale. [onExercise] öffnet die Tafel einer Übung (sie tritt an die Stelle
 * der Lehre), [onDaily] das Blatt „Muster des Tages“ über der Lehre, [onEnergetics] den Körper in der Energetik, [onTerms]
 * die Begriffe.
 */
@Immutable
class LehreActions(
    val onBack: () -> Unit,
    val onExercise: (id: String, name: String) -> Unit,
    val onDaily: () -> Unit,
    val onEnergetics: () -> Unit,
    val onTerms: () -> Unit,
)

/**
 * Yoga-Lehre (Seitentyp Lese-Kapitel, RN-38; Ebene 2 aus Wissen, Tafel, „Alle Übungen“, Körper oder dem Editor): Kopf mit
 * Zurück ([back]), Einleitung mit dem Satz zur Raute, „Inhalt“ als Sprungliste (zwei Spalten, ab Schrift 1,5 eine; ein
 * Sprung scrollt zum Abschnitt und setzt den Fokus auf seinen Kopf) und die Abschnitte in der Reihenfolge von RN-38: vier
 * Phasen, fünf *vāyus* (Figur und Einzelwahl, Vorgabe *prāṇa*, eine Live-Region), Grundregeln, Grundlagen, Techniken
 * (aufklappbar, „Üben ›“ zur Tafel; drei zum Verstehen), die Muster (Rhythmuskurve, aufklappbar mit „Üben mit“ und dem
 * Muster des Tages), weitere Einflüsse, Quellen und der Zeitstrahl „Woher das Atmen kommt“; am Ende „Begriffe ›“.
 *
 * Lehre trägt die Raute und `Lore`, nie eine Farbe der Studienlage; was Studien sagen, steht getrennt im Kasten „Studien“.
 * Keine Atemfigur (KOMP-04): Listen zeigen die graue Rhythmuskurve, die Figuren stehen still. Alle Texte aus den Inhalten
 * (Atemlehre, Pranayama, YogaLehre, LearnContent, eine Stelle je Text); Sanskrit nur von dort (F3).
 *
 * [focus]: ein Abschnitt oder eine Muster-Karte ([lehreFocusOf]) – einmal dorthin gescrollt, die Karte aufgeklappt oben;
 * unbekannt von oben. [expanded] öffnet alle Zeilen (Szenen), [vayu] ist die erste Wahl der *vāyus* (Szenen). Eine Spalte,
 * höchstens [AtemDimens.ContentMaxWidth], mittig (auch quer); unten die Mini-Leiste ([miniBar]).
 */
@Composable
fun LehreScreen(
    actions: LehreActions,
    back: WissenBack,
    miniBar: @Composable () -> Unit,
    focus: String? = null,
    scrollState: ScrollState = rememberScrollState(),
    expanded: Boolean = false,
    vayu: Vayu = DEFAULT_VAYU,
) {
    val target = remember(focus) { lehreFocusOf(focus) }
    val jumps = rememberLehreJumps(scrollState)
    var focusDone by rememberSaveable { mutableStateOf(target.anchor == null) }
    LaunchedEffect(focusDone) {
        if (focusDone) return@LaunchedEffect
        jumps.jumpWhenPlaced(target.patternId ?: target.anchor ?: return@LaunchedEffect)
        focusDone = true
    }
    val page = LehrePage(actions, jumps, expanded, target.patternId.takeUnless { focusDone }, vayu)
    Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
        PageHeader(title = stringResource(R.string.lehre_title), onBack = actions.onBack, backDescription = backDescription(back))
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth().onPlaced { jumps.content = it }) {
                Intro()
                Toc(jumps)
                PhasesPart(page)
                VayusPart(page)
                RulesPart(page)
                BasicsPart(page)
                TechniquesPart(page)
                PatternsPart(page)
                InfluencesPart(page)
                SourcesPart(page)
                HistoryPart(page)
                TermsBand(actions.onTerms)
                Spacer(Modifier.heightIn(min = AtemDimens.SectionGap))
            }
        }
        miniBar()
    }
}

/**
 * Was die Abschnitte brauchen: Wege ([actions]), Sprünge ([jumps]), ob alle Zeilen offen stehen ([expanded]), die Muster-Karte
 * des Sprungs ([openPattern], einmal aufgeklappt) und die erste Wahl der *vāyus* ([vayu]).
 */
@Immutable
internal class LehrePage(
    val actions: LehreActions,
    val jumps: LehreJumps,
    val expanded: Boolean,
    val openPattern: String?,
    val vayu: Vayu,
)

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
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
    ) {
        Text(italicSanskrit(YogaLehre.intro), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        Text(annotated, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/** Kopf eines Abschnitts (Sprungliste und Überschrift): Titel mit Sanskrit aus den Inhalten. */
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

/**
 * „Inhalt“ (RN-38 `.yl-toc`): je Abschnitt ein Sprung (≥ 48 dp, Linie oben), vorn die Raute bei Lehre, beim Zeitstrahl ein
 * Kreis (Lehre und Forschung). Zwei Spalten, solange jedes Wort in die halbe Breite passt und die Schrift unter 1,5 ist;
 * der Zeitstrahl immer über die volle Breite.
 */
@Composable
private fun Toc(jumps: LehreJumps) {
    val items = YogaLehre.anchors.filter { it != YogaLehre.HISTORY }
    val labels = items.associateWith { sectionTitle(it) }
    val historyLabel = stringResource(R.string.lehre_history_toc)
    val style = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val widest = remember(labels, style, measurer, density) {
        with(density) { labels.values.maxOf { measurer.measure(italicSanskrit(it), style, softWrap = false, maxLines = 1).size.width }.toDp() }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH).padding(bottom = AtemDimens.ListGap)) {
        val half = (maxWidth - AtemDimens.ListGap) / 2
        val twoColumns = density.fontScale < LEADING_FONT_SCALE && widest + AtemDimens.IconMark + AtemDimens.GapSmall <= half
        Column(Modifier.fillMaxWidth()) {
            val rows = if (twoColumns) items.chunked(2) else items.map { listOf(it) }
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(AtemDimens.ListGap)) {
                    row.forEach { anchor ->
                        TocItem(labels.getValue(anchor), TocMark.of(anchor), { jumps.jump(anchor) }, Modifier.weight(1f))
                    }
                    if (row.size == 1 && twoColumns) Spacer(Modifier.weight(1f))
                }
            }
            TocItem(historyLabel, TocMark.CIRCLE, { jumps.jump(YogaLehre.HISTORY) }, Modifier.fillMaxWidth())
        }
    }
}

/** Zeichen vor einem Eintrag: Raute (Lehre), leer (gemischt, belegt) oder Kreis (Lehre und Forschung). */
internal enum class TocMark {
    DIAMOND,
    NONE,
    CIRCLE,
    ;

    companion object {
        fun of(anchor: String): TocMark = if (anchor in LORE_ANCHORS) DIAMOND else NONE
    }
}

/** Ein Eintrag von „Inhalt“: ein Knopf, Name ist der Titel (bei Lehre „…, Lehre“). */
@Composable
private fun TocItem(label: String, mark: TocMark, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // Ohne „·“ (A11Y-06): „Woher das Atmen kommt, Lehre und Forschung“.
    val spoken = if (mark == TocMark.DIAMOND) stringResource(R.string.lehre_toc_lore, spokenOf(label)) else spokenOf(label)
    Row(
        modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .topLine()
            .clickable(onClick = onClick, role = Role.Button)
            .semantics { contentDescription = spoken }
            .padding(vertical = AtemDimens.GapTiny),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        Mark(mark)
        SanskritDotText(label, MaterialTheme.typography.bodyMedium, AtemColors.Text)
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
 * Ein Abschnitt (RN-38 `.yl-teil`): Linie oben, der Kopf als Überschrift `titleLarge` (Raute davor bei Lehre; TalkBack hört
 * „…, Lehre“), darunter [content]. Kein Innenrand an den Seiten: Zeilen gehen über die volle Breite, Text setzt [Inset].
 */
@Composable
internal fun LehrePart(anchor: String, page: LehrePage, content: @Composable ColumnScope.() -> Unit) {
    val title = sectionTitle(anchor)
    val lore = anchor in LORE_ANCHORS
    val spoken = if (lore) stringResource(R.string.lehre_toc_lore, title.withoutMarks()) else title.withoutMarks()
    val style = MaterialTheme.typography.titleLarge
    Column(
        Modifier.fillMaxWidth().topLine().jumpPlace(page.jumps, anchor).padding(top = AtemDimens.BandPaddingV, bottom = AtemDimens.BandPaddingV),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
    ) {
        Row(
            Inset.semantics(mergeDescendants = true) {
                heading()
                contentDescription = spoken
            }.jumpFocus(page.jumps, anchor),
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
            verticalAlignment = Alignment.Top,
        ) {
            if (lore) {
                Box(Modifier.heightIn(min = lineHeightOf(style)), contentAlignment = Alignment.Center) { Mark(TocMark.DIAMOND) }
            }
            Text(italicSanskrit(title), style = style, color = AtemColors.Text)
        }
        content()
    }
}

/** Innenrand der Seite für Text in einem Abschnitt (RN-38: 20 dp). */
internal val Inset: Modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH)

/** Leiser Satz unter dem Kopf (RN-38 `.rn-klein`), Sanskrit kursiv. */
@Composable
internal fun PartNote(text: String) {
    Text(italicSanskrit(text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Inset)
}

/** Ein Wort mit Sanskrit als Beschriftung eines Knopfs. */
internal fun label(text: String): AnnotatedString = italicSanskrit(text)
