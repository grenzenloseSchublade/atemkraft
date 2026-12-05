package app.atemkraft.ui.wissen

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import app.atemkraft.data.Atlas
import app.atemkraft.data.AtlasChannel
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.withoutMarks
import app.atemkraft.feature.wissen.R
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.LinkRows
import app.atemkraft.ui.components.v3.ListRow
import app.atemkraft.ui.components.v3.LoreMark
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PlateSection
import app.atemkraft.ui.components.v3.SegmentedChoice
import app.atemkraft.ui.components.v3.italicSanskrit
import app.atemkraft.ui.theme.v3.AtemAlpha
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.wissen.figure.ChannelFigure
import app.atemkraft.ui.wissen.figure.ChannelSign
import app.atemkraft.ui.wissen.figure.ChannelStroke
import app.atemkraft.ui.wissen.figure.ZoneFigure
import kotlinx.coroutines.delay

/**
 * Was der Körper auslöst; die Wege gehören der Schale. [onRegion], [onLayer] und [onSheet] ändern den Seitenzustand
 * ([KoerperViewModel]); [onExercise] öffnet die Kurz-Tafel einer Übung als Blatt über der Seite (N2; erst „Ganze Tafel ›“
 * setzt die Tafel an die Stelle der Seite), [onLore] die Yoga-Lehre.
 */
@Immutable
class KoerperActions(
    val onBack: () -> Unit,
    val onRegion: (BodyRegion) -> Unit,
    val onLayer: (BodyLayer) -> Unit,
    val onSheet: (Boolean) -> Unit,
    val onExercise: (id: String, name: String) -> Unit,
    val onLore: () -> Unit,
)

/**
 * Körper (Seitentyp Lese-Kapitel mit Figur, RN-8, RN-8b, RN-10; Ebene 2): Kopf mit Zurück ([back]), darunter der
 * Umschalter „Anatomie | Energetik ◇“ (die Lehre mit Raute und eigener Fläche, nie Studienfarbe).
 *
 * - **Anatomie:** die Figur mit drei Zonen (Schein der gewählten in Glut) und rechts die Zonen-Knöpfe (gewählt: Fläche mit
 *   Glut-Rand, E-11 entschieden;
 *   bei großer Schrift oder zu wenig Breite unter der Figur), „Spüren“, „Setzt hier an“ (Übungen als Verweis-Zeilen, intensive
 *   mit Warnmarke) und „Was hier passiert ›“ mit dem Kurzsatz, das das Zonen-Blatt öffnet (RN-9, [ZoneSheet]). Ein
 *   Zonenwechsel sagt die Figur einmal an (Live-Region). Öffnet eine Übung aus dem Zonen-Blatt die Kurz-Tafel, geht das Blatt
 *   so lange weg und kommt danach wieder (Zurück bleibt an der Lesestelle, N2); solange etwas über der Seite liegt ([covered]:
 *   Kurz-Tafel, Vollbild, Sicherheitsfrage), wartet es.
 * - **Energetik:** Kasten „Lehre · nicht untersucht“ mit „Ein Bild der Yoga-Lehre, kein Befund am Körper.“, die Figur der
 *   Kanäle mit *iḍā* links und *piṅgalā* rechts (bei großer Schrift untereinander), *suṣumṇā* mit Textstelle, die
 *   Abschnitte Kanäle und Verschlüsse je mit Quelle, „Üben: Nadi Shodhana ›“ und „Mehr in der Yoga-Lehre ›“.
 *
 * Quer (niedriges Fenster, RN-40, navigation §8): links Kopf, Umschalter und Figur, rechts der Text; beide Spalten
 * scrollen für sich. Die Figuren stehen still (keine Atemfigur, KOMP-04); jede Geste hat einen Knopf (die Figur selbst
 * ist nicht tippbar). Sanskrit kommt nur aus den Inhalten (F3).
 */
@Composable
fun KoerperScreen(
    state: KoerperUiState,
    actions: KoerperActions,
    back: WissenBack,
    miniBar: @Composable () -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    covered: Boolean = false,
) {
    val zone = remember(state.region) { koerperZone(state.region) }
    // Zonen-Blatt › Übung: Das Blatt geht für die Kurz-Tafel weg („away“, bis sie liegt) und kommt nach ihr wieder – erst wenn
    // eine Weile nichts mehr über der Seite liegt (sonst blitzte es zwischen Kurz-Tafel und Vollbild bzw. Sicherheitsfrage auf).
    var away by remember { mutableStateOf(false) }
    var free by remember { mutableStateOf(!covered) }
    LaunchedEffect(covered) {
        if (covered) {
            away = false
            free = false
        } else if (!free) {
            delay(AtemMotion.NavPop.toLong())
            free = true
        }
    }
    val pageActions = remember(actions) {
        KoerperActions(
            onBack = actions.onBack,
            onRegion = actions.onRegion,
            onLayer = actions.onLayer,
            onSheet = { open ->
                away = false
                actions.onSheet(open)
            },
            onExercise = actions.onExercise,
            onLore = actions.onLore,
        )
    }
    val sideScroll = rememberScrollState()
    // Das Zonen-Blatt geht für die Kurz-Tafel (und unter einer Tafel darüber) weg: Seine Stelle gehört der Seite, es kommt dort wieder.
    var sheetAt by rememberSaveable(state.region) { mutableIntStateOf(0) }
    BoxWithConstraints(Modifier.fillMaxSize().background(AtemColors.Night)) {
        val landscape = maxWidth > maxHeight && maxHeight < AtemDimens.CompactHeightMax
        val header: @Composable () -> Unit = {
            PageHeader(title = stringResource(R.string.koerper_title), onBack = pageActions.onBack, backDescription = backDescription(back))
        }
        Column(Modifier.fillMaxSize()) {
            if (landscape) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.weight(SIDE_WEIGHT).fillMaxHeight()) {
                        header()
                        Column(Modifier.weight(1f).verticalScroll(sideScroll)) {
                            LayerChoice(state.layer, pageActions.onLayer)
                            FigurePart(state, pageActions)
                        }
                    }
                    Column(Modifier.weight(1f - SIDE_WEIGHT).fillMaxHeight().verticalScroll(scrollState)) {
                        TextPart(state, zone, pageActions)
                    }
                }
            } else {
                header()
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(Modifier.widthIn(max = AtemDimens.ContentMaxWidth).fillMaxWidth()) {
                        LayerChoice(state.layer, pageActions.onLayer)
                        FigurePart(state, pageActions)
                        TextPart(state, zone, pageActions)
                    }
                }
            }
            miniBar()
        }
    }
    if (state.sheetOpen && state.layer == BodyLayer.ANATOMY && !away && free) {
        ZoneSheet(
            zone,
            onDismiss = {
                sheetAt = 0
                actions.onSheet(false)
            },
            onExercise = actions.onExercise,
            onAway = { at ->
                sheetAt = at
                away = true
            },
            initialScroll = sheetAt,
        )
    }
}

/** Quer: Anteil der linken Spalte (Kopf, Umschalter, Figur). */
private const val SIDE_WEIGHT = 0.45f

/** Ab dieser Schriftgröße stehen Zonen-Knöpfe und Beschriftungen der Kanäle unter der Figur (Plan s6). */
private const val STACK_FONT_SCALE = 1.5f

/** Kleiner als dieser Anteil ihrer Breite wird die Zonen-Figur neben den Knöpfen nicht; sonst stehen sie darunter. */
private const val MIN_FIGURE_SHARE = 0.75f

/** Schicht der Figur (RN-8 `.kor-schicht`): „Anatomie | Energetik ◇“. */
@Composable
private fun LayerChoice(layer: BodyLayer, onLayer: (BodyLayer) -> Unit) {
    val anatomy = stringResource(R.string.koerper_anatomy)
    val energetics = stringResource(R.string.koerper_energetics)
    SegmentedChoice(
        options = BodyLayer.entries,
        selected = layer,
        onSelect = onLayer,
        label = { if (it == BodyLayer.ANATOMY) anatomy else energetics },
        groupName = stringResource(R.string.koerper_layer_group),
        lore = { it == BodyLayer.ENERGETICS },
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
    )
}

/** Was oben bzw. quer links steht: die Figur der Schicht. */
@Composable
private fun FigurePart(state: KoerperUiState, actions: KoerperActions) {
    when (state.layer) {
        BodyLayer.ANATOMY -> ZonePicker(state.region, actions.onRegion)

        BodyLayer.ENERGETICS -> {
            LoreNote()
            Channels()
        }
    }
}

/** Was darunter bzw. quer rechts steht: die Texte der Schicht. */
@Composable
private fun TextPart(state: KoerperUiState, zone: KoerperZone, actions: KoerperActions) {
    when (state.layer) {
        BodyLayer.ANATOMY -> AnatomyText(zone, actions)
        BodyLayer.ENERGETICS -> EnergeticsText(actions)
    }
}

/**
 * Figur mit drei Zonen und die Zonen-Knöpfe (RN-8): rechts neben der Figur, solange die Figur dort mindestens drei
 * Viertel ihrer Breite behält und die Schrift unter 1,5 ist (auch auf 360 dp); sonst darunter, mittig, und die Figur in
 * diesen drei Vierteln – so bleibt der Anfang des Texts im ersten Bild. Die Figur sagt einen Wechsel an.
 */
@Composable
private fun ZonePicker(region: BodyRegion, onRegion: (BodyRegion) -> Unit) {
    val title = Atlas.zone(region).title
    val description = stringResource(R.string.koerper_figure, spokenTitle(title))
    val live = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    // Gemessen in der Schrift der Pillen (`labelMedium`, Regular): So stehen die Knöpfe auch auf 360 dp neben der Figur, und
    // die Figur wird kleiner, statt den Anfang des Texts unter den Falz zu drücken (Entscheid 6, erstes Bild).
    val pill = widestPill(Atlas.zones.map { it.title }, MaterialTheme.typography.labelMedium)
    val group = stringResource(R.string.koerper_zone_group)
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner)) {
        val full = maxWidth
        val room = full - pill - AtemSpace.Row
        val side = fontScale < STACK_FONT_SCALE && room >= AtemDimens.BodyFigureWidth * MIN_FIGURE_SHARE
        if (side) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row)) {
                ZoneFigure(region, description, minOf(AtemDimens.BodyFigureWidth, room), live)
                ChoiceRow(
                    options = BodyRegion.entries,
                    selected = region,
                    onSelect = onRegion,
                    label = { Atlas.zone(it).title },
                    groupName = group,
                    modifier = Modifier.width(pill),
                )
            }
        } else {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AtemSpace.Row),
            ) {
                // Darunter so groß wie neben den Knöpfen höchstens klein: Die Knöpfe brauchen hier zwei Reihen, und der Anfang des
                // Texts soll im ersten Bild bleiben (Entscheid 6).
                ZoneFigure(region, description, minOf(AtemDimens.BodyFigureWidth * MIN_FIGURE_SHARE, full), live)
                ChoiceRow(
                    options = BodyRegion.entries,
                    selected = region,
                    onSelect = onRegion,
                    label = { Atlas.zone(it).title },
                    groupName = group,
                    centered = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** Breite der breitesten Wort-Pille aus [labels] in [style] (Wort, Innenrand, Glut-Rand der Wahl und etwas Luft gegen Rundung). */
@Composable
private fun widestPill(labels: List<String>, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(labels, style, density, measurer) {
        val text = labels.maxOf { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width }
        with(density) { text.toDp() } + AtemSpace.Row * 2 + AtemDimens.BorderControl * 2 + AtemSpace.Tight
    }
}

/** Der Name einer Zone zum Vorlesen („Brust & Zwerchfell“ → „Brust und Zwerchfell“, wie RN-8). */
@Composable
private fun spokenTitle(title: String): String = title.replace(" & ", " ${stringResource(R.string.koerper_and)} ")

/** Anatomie unter der Figur (RN-8): Spüren, Setzt hier an, „Was hier passiert ›“. */
@Composable
private fun AnatomyText(zone: KoerperZone, actions: KoerperActions) {
    PlateSection(stringResource(R.string.koerper_feel)) {
        Text(zone.zone.feel, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
    }
    PlateSection(stringResource(R.string.koerper_starts)) {
        ZoneExercises(zone.exercises, actions.onExercise)
    }
    ListRow(
        title = stringResource(R.string.koerper_detail),
        meta = zone.zone.short,
        onClick = { actions.onSheet(true) },
        onClickLabel = stringResource(R.string.koerper_detail_open),
        modifier = Modifier.padding(top = AtemSpace.Row),
    )
}

/**
 * „Setzt hier an“: die Übungen der Zone als Verweis-Zeilen (ein Tipp öffnet die Kurz-Tafel; Verweise nie als Pille, E-11),
 * intensive darunter mit Warnmarke („Feueratmung: intensiv“; Farbe nie allein, die Zeile sagt es auch TalkBack).
 */
@Composable
internal fun ZoneExercises(exercises: List<ZoneExercise>, onExercise: (String, String) -> Unit, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        LinkRows(
            items = exercises,
            label = { AnnotatedString(it.label) },
            spoken = { resources.getString(if (it.intense) R.string.koerper_exercise_open_intense else R.string.koerper_exercise_open, it.name) },
            onClick = { onExercise(it.id, it.name) },
        )
        exercises.filter { it.intense }.forEach { CautionMark(stringResource(R.string.koerper_intense, it.label)) }
    }
}

/**
 * Hinweis der Energetik oben (RN-10 `.ene-hinweis`): Marke der Lehre und „Ein Bild der Yoga-Lehre, kein Befund am Körper.“ –
 * ohne Rahmen (Entscheid des Eigentümers 2026-12-05: Rahmen nur für Auswahl und Eingabefelder); die Marke trennt genug.
 */
@Composable
private fun LoreNote() {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        LoreMark()
        Text(Atlas.loreNote, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
    }
}

/**
 * Figur der Kanäle (RN-10) mit *iḍā* links und *piṅgalā* rechts daneben; passt ein Wort nicht neben die Figur oder ist
 * die Schrift ab 1,5, stehen beide unter ihr. Darunter, wo *suṣumṇā* steht und dass die Figur wie im Spiegel gezeichnet ist.
 */
@Composable
private fun Channels() {
    val ida = Atlas.channels.first { it.id == IDA }
    val pingala = Atlas.channels.first { it.id == PINGALA }
    val sushumna = Atlas.channels.first { it.id == SUSHUMNA }
    val description = stringResource(R.string.energetik_figure, Atlas.channels.joinToString(", ") { "${it.name.withoutMarks()} ${it.place}" })
    val nameStyle = MaterialTheme.typography.labelLarge
    val textStyle = MaterialTheme.typography.bodyMedium
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val widestWord = remember(nameStyle, textStyle, density, measurer) {
        val names = listOf(ida, pingala).maxOf { measurer.measure(italicSanskrit(it.name), nameStyle).size.width }
        val words = listOf(ida, pingala).flatMap { "${it.place} ${it.text}".split(' ') }.maxOf { measurer.measure(it, textStyle).size.width }
        with(density) { maxOf(names.toDp() + AtemDimens.IconMark + AtemSpace.Tight, words.toDp()) }
    }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner)) {
        val full = maxWidth
        val sideWidth = (full - AtemDimens.ChannelFigureWidth - AtemSpace.Inner * 2) / 2
        val side = density.fontScale < STACK_FONT_SCALE && widestWord <= sideWidth
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
            if (side) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                    ChannelLabel(ida, moon = true, end = true, modifier = Modifier.weight(1f))
                    ChannelFigure(description)
                    ChannelLabel(pingala, moon = false, end = false, modifier = Modifier.weight(1f))
                }
            } else {
                ChannelFigure(description, width = minOf(AtemDimens.ChannelFigureWidth, full))
                ChannelLabel(ida, moon = true, end = false, modifier = Modifier.fillMaxWidth())
                ChannelLabel(pingala, moon = false, end = false, modifier = Modifier.fillMaxWidth())
            }
            Text(
                italicSanskrit("${sushumna.name} ${sushumna.place}"),
                style = textStyle,
                color = AtemColors.Text2,
                textAlign = TextAlign.Center,
            )
            Text(stringResource(R.string.energetik_mirror), style = textStyle, color = AtemColors.Text2, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Beschriftung eines Kanals (RN-10 `.ene-seite`): Name kursiv in `Lore` mit Mond bzw. Sonne, die Strichprobe wie in der
 * Figur (*iḍā* durchgezogen, *piṅgalā* gestrichelt), die Seite und was die Lehre ihm zuschreibt. Ein Stopp für TalkBack.
 * [end]: bündig zur Figur hin (links von ihr).
 */
@Composable
private fun ChannelLabel(channel: AtlasChannel, moon: Boolean, end: Boolean, modifier: Modifier = Modifier) {
    val align = if (end) Alignment.End else Alignment.Start
    val textAlign = if (end) TextAlign.End else TextAlign.Start
    Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = align, verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
            if (!end) ChannelSign(moon)
            Text(italicSanskrit(channel.name), style = MaterialTheme.typography.labelLarge, color = AtemColors.Lore)
            if (end) ChannelSign(moon)
        }
        ChannelStroke(dashed = !moon)
        Text(channel.place, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = textAlign)
        Text(channel.text, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = textAlign)
    }
}

/**
 * Texte der Energetik (RN-10): *suṣumṇā* mit Textstelle, „Kanäle, *nāḍīs*“ und „Verschlüsse, *bandhas*“ – je mit Linie
 * der Lehre links und Quelle in `Text3`; dann „Üben: Nadi Shodhana ›“ (Tafel) und „Mehr in der Yoga-Lehre ›“.
 */
@Composable
private fun EnergeticsText(actions: KoerperActions) {
    val sushumna = Atlas.channels.first { it.id == SUSHUMNA }
    LorePart(sushumna.name, sushumna.text, sushumna.source)
    Atlas.loreSections.forEach { LorePart(it.title, it.text, it.source) }
    zoneExercise(Atlas.ENERGETICS_EXERCISE_ID)?.let { practice ->
        ListRow(
            title = stringResource(R.string.energetik_practice, practice.label),
            meta = bracketWord(practice.name)?.let { stringResource(R.string.energetik_practice_meta, it) },
            onClick = { actions.onExercise(practice.id, practice.name) },
            modifier = Modifier.padding(top = AtemSpace.Row),
        )
    }
    ListRow(
        title = stringResource(R.string.energetik_more),
        onClick = actions.onLore,
        divider = true,
        metaContent = { Text(italicSanskrit(Atlas.loreMoreMeta), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2) },
    )
}

/** Ein Abschnitt der Lehre: Kopf weiß (Überschrift, FARBE-07; Lore trägt die Linie links), Text, Textstelle in `Text3`. */
@Composable
private fun LorePart(title: String, text: String, source: String) {
    LoreSection(Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner)) {
        Text(italicSanskrit(title), style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, modifier = Modifier.semantics { heading() })
        Text(italicSanskrit(text), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
        DotText(source, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
    }
}

/** Kennungen der Kanäle im Atlas. */
private const val IDA = "ida"
private const val PINGALA = "pingala"
private const val SUSHUMNA = "sushumna"
