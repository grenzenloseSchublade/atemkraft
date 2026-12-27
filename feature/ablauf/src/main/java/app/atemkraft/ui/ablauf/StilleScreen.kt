package app.atemkraft.ui.ablauf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import app.atemkraft.domain.ToneVolume
import app.atemkraft.feature.ablauf.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.DurationChooser
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.dotLines
import app.atemkraft.ui.components.v3.stillnessSummary
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Was „Stille einrichten“ auslöst. [onBegin] beginnt mit der Wahl (zweiter Tipp nach „Lieber nur
 * Stille“, K3); [onVoices] führt zu den Stimmen (das Blatt schließt vorher).
 */
@Immutable
class StilleActions(
    val onBack: () -> Unit,
    val onBegin: () -> Unit,
    val onMinutes: (Int) -> Unit,
    val onOpen: (Boolean) -> Unit,
    val onSnap: (Boolean) -> Unit,
    val onGong: (StilleGong) -> Unit,
    val onInterval: (Int) -> Unit,
    val onGuide: (StilleGuide) -> Unit,
    val onBreathBefore: (Int) -> Unit,
    val onSleepEnding: (Boolean) -> Unit,
    val onVoices: () -> Unit,
    val onVolume: (ToneVolume) -> Unit,
    val onGongLong: (Boolean) -> Unit,
    val onPreviewGong: () -> Unit,
    val onStopPreview: () -> Unit = {},
)

/**
 * „Stille einrichten“ (RN-23): eine Seite (die Tafel zeichnet sie mit „Zurück in den Raum“, nicht als
 * Blatt), oben der Kopf „Stille“, der Satz „Kein Takt, nichts zu tun …“, die Form im Stille-Zustand als
 * Vorschau (KOMP-04: hier beginnt eine Stille), die Dauer ([DurationChooser]: − Zahl +, Lineal, „∞
 * offen“), unten das Band „Klang & Stimme“ mit der Wahl in einer Zeile
 * (öffnet RN-24). Fest darunter die Startleiste: „Stille beginnen · 20 min“ (∞ „· offen“, mit
 * „Vorher atmen“ „· ca. 23 min“ wie 2.11), die eine Glut-Fläche, und „Kommt ins Logbuch …“. Kein ◉
 * (das steht am Ende, RN-5b).
 *
 * Die Form nimmt, was übrig bleibt, und entfällt, wenn es zu wenig ist ([SetupContent]). Quer (Fenster unter
 * [AtemDimens.CompactHeightMax], RN-40) steht sie links ([QUER_FORM_SHARE] der Breite), rechts die Wahl mit der Startleiste.
 * Der Inhalt scrollt nur als Notlösung (große Schrift); dann und quer scrollt auch der Satz zum Logbuch mit, fest bleibt nur
 * der Knopf; quer scrollt auch „Klang & Stimme“ mit (SEITE-03: sonst blieben bei Schrift 2,0 unter 120 dp Inhalt). Darunter die
 * Mini-Leiste eines laufenden Laufs. [initialSheet] öffnet eine Schicht gleich (Szenen); sonst merkt sich
 * die Seite die offene Schicht, auch über den Weg zu den Stimmen. [backDescription] nennt Zurück, wenn die Seite
 * weder aus dem Raum noch aus „Mehr“ kam („Zurück zu Meins“, „Zurück zum Logbuch“).
 */
@Composable
fun StilleScreen(
    state: StilleUiState,
    actions: StilleActions,
    fromMore: Boolean,
    miniBar: @Composable () -> Unit,
    initialSheet: StilleSheet = StilleSheet.NONE,
    backDescription: String? = null,
) {
    var sheet by rememberSaveable { mutableStateOf(initialSheet) }
    // KL-5: „Stimme laden ›“ schließt das Blatt; Zurück von den Stimmen öffnet „Klang & Stimme“ wieder
    // (2.11 ließ es zu, AB-09). Die Seite verlässt dabei die Komposition, der Wert übersteht das gespeichert.
    var soundOnReturn by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (soundOnReturn) {
            soundOnReturn = false
            sheet = StilleSheet.SOUND
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(AtemColors.Night)) {
        val compact = maxHeight < AtemDimens.CompactHeightMax
        // Bei großer Schrift oder niedrigem Fenster bleibt nur der Knopf fest; der Satz zum Logbuch scrollt mit.
        val sentenceFixed = !compact && LocalDensity.current.fontScale < LARGE_FONT
        Column(Modifier.fillMaxSize()) {
            PageHeader(
                title = stringResource(R.string.stille_title),
                onBack = actions.onBack,
                backDescription = backDescription ?: stringResource(if (fromMore) R.string.stille_back_more else R.string.ablauf_back_room),
            )
            if (compact) {
                // Quer (RN-40): die Form links, ruhend wie im Stille-Zustand; rechts die Wahl mit fester Startleiste.
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Box(
                        Modifier.weight(QUER_FORM_SHARE).fillMaxHeight().padding(horizontal = AtemSpace.Inner),
                        contentAlignment = Alignment.Center,
                    ) {
                        BreathForm(state.form, BreathFormState(fraction = 0f, still = true), modifier = Modifier.widthIn(max = AtemDimens.FormStageMaxWidth))
                    }
                    Column(Modifier.weight(1f - QUER_FORM_SHARE).fillMaxHeight()) {
                        SetupContent(
                            state = state,
                            actions = actions,
                            withForm = false,
                            sentence = {
                                // Quer scrollt „Klang & Stimme“ mit: Fest blieben sonst bei Schrift 2,0 unter 120 dp Inhalt (SEITE-03).
                                Column {
                                    SoundBand(state) { sheet = StilleSheet.SOUND }
                                    LogbookSentence()
                                }
                            },
                            modifier = Modifier.weight(1f),
                        )
                        StartBar(state, actions.onBegin, sentence = false)
                    }
                }
            } else {
                SetupContent(
                    state = state,
                    actions = actions,
                    withForm = true,
                    sentence = { if (!sentenceFixed) LogbookSentence() },
                    // „Klang & Stimme“ steht unten über dem Knopf (RN-23): der einzige Weg zu Gong, Anleitung und Ende.
                    band = { SoundBand(state) { sheet = StilleSheet.SOUND } },
                    modifier = Modifier.weight(1f),
                )
                StartBar(state, actions.onBegin, sentence = sentenceFixed)
            }
            miniBar()
        }
    }
    // Jedes Blatt mit Hörprobe beendet sie, wenn es geht (auch beim Wechsel und beim Beginnen).
    val stopPreview by rememberUpdatedState(actions.onStopPreview)
    DisposableEffect(sheet) { onDispose { stopPreview() } }
    when (sheet) {
        StilleSheet.SOUND -> KlangSheet(
            state,
            actions,
            onDismiss = { sheet = StilleSheet.NONE },
            onTone = { sheet = StilleSheet.TONE },
            onVoices = {
                soundOnReturn = true
                actions.onVoices()
            },
        )

        // Keine Schicht auf einer Schicht: „Ton und Welle“ ersetzt „Klang & Stimme“, Schließen führt dorthin zurück.
        StilleSheet.TONE -> StilleToneSheet(state, actions, onDismiss = { sheet = StilleSheet.SOUND })

        StilleSheet.NONE -> Unit
    }
}

/**
 * Der Inhalt über dem Knopf (RN-23): Satz, Form, Dauer und ganz unten [band] („Klang & Stimme“, quer leer). Den Satz zum Raster
 * des Lineals gibt es seit dem Entscheid des Eigentümers 2026-12-05 nicht mehr (drei Zeilen Erklärung unter einer Zahl, die sich
 * selbst erklärt). Die Form bekommt, was die anderen übrig lassen (höchstens [AtemDimens.FormBandHeight]); bleibt weniger als
 * [AtemDimens.FormStageMinHeight], entfällt sie – wie die Form im Ablauf. Was dann noch frei ist, steht über und unter Form und
 * Dauer ([DURATION_BIAS]), statt als eine Lücke über dem Band (Prüfung 2026-12-05: 296 dp leer auf 412 × 915). Erst wenn auch
 * ohne Form nicht alles passt, scrollt die Spalte (Notlösung, große Schrift) – dann mit dem Band, damit sichtbar ist, dass es
 * weitergeht (vorher scrollte die Dauer unsichtbar unter dem festen Band). [sentence] (der Satz zum Logbuch bei großer
 * Schrift) steht über dem Band.
 */
@Composable
private fun SetupContent(
    state: StilleUiState,
    actions: StilleActions,
    withForm: Boolean,
    sentence: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    band: @Composable () -> Unit = {},
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val viewport = maxHeight
        Layout(
            content = {
                Text(
                    stringResource(R.string.stille_intro),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AtemColors.Text2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge),
                )
                Box(Modifier.fillMaxWidth()) {
                    if (withForm) BreathForm(state.form, BreathFormState(fraction = 0f, still = true), size = BreathFormSize.BAND, modifier = Modifier.fillMaxSize())
                }
                DurationChooser(
                    minutes = state.config.minutes,
                    open = state.open,
                    onMinutes = actions.onMinutes,
                    onOpen = actions.onOpen,
                    name = stringResource(R.string.stille_duration),
                    onSnap = actions.onSnap,
                    modifier = Modifier.padding(horizontal = AtemSpace.TextEdge),
                )
                Box(Modifier.fillMaxWidth()) { sentence() }
                Box(Modifier.fillMaxWidth()) { band() }
            },
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val loose = Constraints(maxWidth = width)
            val gap = AtemSpace.Row.roundToPx()
            val top = AtemSpace.Inner.roundToPx()
            val intro = measurables[0].measure(loose)
            val duration = measurables[2].measure(loose)
            val tail = measurables[3].measure(loose)
            val bandPlaced = measurables[4].measure(loose)
            val tailBlock = if (tail.height > 0) gap + tail.height else 0
            // Über dem Band immer Luft (Prüfung 2026-12-05: auf 360 dp klebte die Skala am Band).
            val bandBlock = if (bandPlaced.height > 0) gap + bandPlaced.height else 0
            val fixed = top + intro.height + gap + duration.height + tailBlock + bandBlock
            val room = viewport.roundToPx() - fixed - gap
            val formHeight = room.coerceAtMost(AtemDimens.FormBandHeight.roundToPx()).takeIf { withForm && it >= AtemDimens.FormStageMinHeight.roundToPx() } ?: 0
            val form = measurables[1].measure(Constraints.fixed(width, formHeight))
            val formBlock = if (formHeight > 0) formHeight + gap else 0
            val height = maxOf(viewport.roundToPx(), fixed + formBlock)
            val free = height - fixed - formBlock
            layout(width, height) {
                var y = top
                intro.placeRelative(0, y)
                y += intro.height + gap + (free * DURATION_BIAS).toInt()
                if (formHeight > 0) {
                    form.placeRelative(0, y)
                    y += formBlock
                }
                duration.placeRelative(0, y)
                bandPlaced.placeRelative(0, height - bandPlaced.height)
                tail.placeRelative(0, height - bandBlock - tail.height)
            }
        }
    }
}

/** Band „Klang & Stimme“ (RN-23 `.ns-klang`): Notenzeichen, Titel, die Wahl in einer Zeile, Chevron; mit Fläche. */
@Composable
private fun SoundBand(state: StilleUiState, onOpen: () -> Unit) {
    val spoken = stringResource(R.string.stille_sound_spoken, stillnessSummary(state.effective, spoken = true))
    BandRow(
        title = stringResource(R.string.stille_sound),
        meta = stillnessSummary(state.effective),
        onClick = onOpen,
        onClickLabel = stringResource(R.string.stille_sound_open),
        leading = { Icon(AtemIcons.Tone, contentDescription = null, tint = AtemColors.Text2) }, // dekorativ: der Titel nennt es
        modifier = Modifier
            .background(AtemColors.Surface1)
            .semantics { contentDescription = spoken },
    )
}

/**
 * Feste Startleiste (RN-23 `.ns-unten`): „Stille beginnen · 20 min“ über die ganze Breite mit ▶ (die
 * eine Glut-Fläche), darunter leise, wohin der Lauf geht und dass die Wahl bleibt.
 */
@Composable
private fun StartBar(state: StilleUiState, onBegin: () -> Unit, sentence: Boolean) {
    val before = state.config.breathBeforeMinutes
    val minutes = state.config.minutes
    val label = when {
        before > 0 && state.open -> stringResource(R.string.stille_begin_about_from, before)
        before > 0 -> stringResource(R.string.stille_begin_about, before + minutes)
        state.open -> stringResource(R.string.stille_begin_open)
        else -> stringResource(R.string.stille_begin, minutes)
    }
    val beforeSpoken = pluralStringResource(R.plurals.ablauf_minutes_spoken, before, before)
    val minutesSpoken = pluralStringResource(R.plurals.ablauf_minutes_spoken, minutes, minutes)
    val spoken = when {
        before > 0 && state.open -> stringResource(R.string.stille_begin_before_open_spoken, beforeSpoken)
        before > 0 -> stringResource(R.string.stille_begin_before_spoken, beforeSpoken, minutesSpoken)
        state.open -> stringResource(R.string.stille_begin_open_spoken)
        else -> pluralStringResource(R.plurals.stille_begin_spoken, minutes, minutes)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = AtemSpace.TextEdge)
            // Zeilenabstand unter dem Band: Band und Knopf gehören zusammen (wie Startleiste und Wahl, LAYOUT-09).
            .padding(top = AtemSpace.Row, bottom = AtemSpace.Row),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Passt „Stille beginnen · 20 min“ nicht in eine Zeile (große Schrift), stehen die Teile ohne Punkt
            // untereinander – keine Zeile endet mit „·“ (LAYOUT-03). Platz: Breite ohne Polster und ▶.
            val space = with(LocalDensity.current) {
                (maxWidth - AtemSpace.TextEdge * 2 - AtemDimens.IconInButton - AtemSpace.Inner).roundToPx()
            }
            // Bis die gespeicherte Wahl gelesen ist, beginnt nichts (sonst überschriebe der Standard sie): gesperrt.
            PrimaryButton(
                text = dotLines(label, MaterialTheme.typography.labelLarge, space),
                onClick = onBegin,
                full = true,
                icon = AtemIcons.Play,
                enabled = state.loaded,
                modifier = Modifier.semantics { contentDescription = spoken },
            )
        }
        if (sentence) LogbookSentence()
    }
}

/** „Kommt ins Logbuch, nur auf diesem Gerät. Die Wahl bleibt fürs nächste Mal.“ – leise, unter dem Knopf bzw. dem Band. */
@Composable
private fun LogbookSentence() {
    Text(
        stringResource(R.string.stille_logbook),
        style = MaterialTheme.typography.bodyMedium,
        color = AtemColors.Text3,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
    )
}

/** Anteil der Form an der Breite quer (RN-40, wie der Raum quer: etwa 40 %). */
private const val QUER_FORM_SHARE = 0.4f

/** So viel des freien Platzes steht über Form und Dauer, der Rest darunter: der Block etwas über der Mitte. */
private const val DURATION_BIAS = 0.4f
