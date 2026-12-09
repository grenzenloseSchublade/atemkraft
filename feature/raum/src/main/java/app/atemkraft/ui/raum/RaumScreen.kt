package app.atemkraft.ui.raum

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.feature.raum.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BREATH_STAGE_RATIO
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.RaumHeader
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.SheetShape
import app.atemkraft.ui.theme.v3.TapLight

/** Lasche „Unter der Form“ (Gate `LASCHE-FREI`: nichts aus [RAUM_CONTENT_TAG] stößt an sie). */
const val RAUM_TAB_TAG = "raum-lasche"

/** Der Inhalt des Raums über der Lasche (Gruß, Form, „Wie ist dir gerade?“), ohne Mini-Leiste. */
const val RAUM_CONTENT_TAG = "raum-inhalt"

/**
 * Wohin ein Weg aus dem Raum führt: Die Schale führt jedes Ziel auf seine Seite (Meins, Wissen, „Alle Übungen“,
 * Einstellungen, „Über“, bei [PLATE] die Tafel der Übung, bei [STILLNESS] „Stille einrichten“). Platzhalter-Seiten gibt es seit Scheibe 7 nicht mehr; der Name
 * bleibt als Kennung.
 */
enum class PlaceholderTarget { MINE, KNOWLEDGE, ALL_EXERCISES, SETTINGS, ABOUT, PLATE, STILLNESS }

/**
 * Woher „Stille einrichten“ kam, wenn nicht aus dem Raum: aus Meins oder dem Logbuch; Zurück heißt dann „Zurück zu
 * Meins“ bzw. „Zurück zum Logbuch“. Der Name stammt aus der Zeit der Platzhalter und bleibt als Kennung.
 */
enum class PlaceholderBack { MINE, LOG }

/**
 * Was der Raum auslöst. [onStart] beginnt eine Übung, mit dem Wort aus „Wie ist dir gerade?“, wenn
 * von dort; [onStillness] öffnet „Stille einrichten“ (RN-23: „Lieber nur Stille“ im Blatt „Unter der Form“ und im Fuß von RN-2,
 * „Stille einrichten“ in RN-44); [onOpen] führt zu einer Seite ([PlaceholderTarget]), bei der Tafel mit
 * der Übung; [onDismissWelcome] ist „Verstanden“ beim Erststart (RN-32). [onAllowNotifications] („Erlauben“, öffnet den
 * Dialog des Systems) und [onLaterNotifications] („Nicht jetzt“) beantworten die Zeile zur Benachrichtigung. [onOpenMarked] und
 * [onCloseMarked] öffnen und schließen „Tut mir gut“ (RN-44), [onOpenMood] das Blatt „Wie ist dir gerade?“ (ein Wort darin
 * ist [onMood]), [onOpenUnder] und [onCloseUnder] das Blatt „Unter der Form“ (Lasche).
 */
@Immutable
class RaumActions(
    val onMore: () -> Unit,
    val onStart: (StartOption, MoodBefore?) -> Unit,
    val onStillness: () -> Unit,
    val onMood: (MoodBefore) -> Unit,
    val onCloseMood: () -> Unit,
    val onOpen: (PlaceholderTarget, String?) -> Unit,
    val onConfirmSafety: () -> Unit,
    val onDismissSafety: () -> Unit,
    val onConfirmConflict: () -> Unit = {},
    val onContinueRunning: () -> Unit = {},
    val onDismissConflict: () -> Unit = {},
    val onDismissWelcome: () -> Unit = {},
    val onAllowNotifications: () -> Unit = {},
    val onLaterNotifications: () -> Unit = {},
    val onOpenMarked: () -> Unit = {},
    val onCloseMarked: () -> Unit = {},
    val onOpenMood: () -> Unit = {},
    val onOpenUnder: () -> Unit = {},
    val onCloseUnder: () -> Unit = {},
)

/**
 * Der Raum (RN-1, designsystem-v3 §5 „Raum“; Entscheid des Eigentümers 2026-12-05: höchstens 5 Zeilen und 3 Ziele plus
 * „Mehr“, alles ohne Scrollen bis Schrift 1,3, komponiert statt gestapelt): Kopf mit Marke und „Mehr“, oben der Gruß als
 * Überschrift, in der Mitte – etwas über der Mitte – die Form mit dem Vorschlag zur Tageszeit (ein Tipp beginnt) und dicht
 * darunter, was sie beginnt; unten ruhig „Wie ist dir gerade?“ (ein Tipp öffnet die vier Wörter, RN-2) und die Lasche „Unter der
 * Form“ (tippen oder hochziehen: „Was hier passiert“, „Zuletzt“, „Tut mir gut“, „Lieber nur Stille“ – Variante a, eine Ebene
 * tiefer). Die Form wächst und schrumpft mit dem Platz ([RaumStage]) und fällt nie weg; erst wenn sie bei großer Schrift ihre
 * kleinste Größe erreicht und es trotzdem nicht passt, scrollt der Raum – die Reihenfolge bleibt, abgeschnitten wird nie.
 *
 * Läuft eine Übung minimiert ([liveForm], Anker ihrer Phase), atmet die Form mit ihr – im Takt der laufenden Übung ([liveRhythm],
 * W3) – und ist kein Knopf (RN-22); die Mini-Leiste ([miniBar]) steht dann über der Lasche. Quer (Fenster unter
 * [AtemDimens.CompactHeightMax]): Form links, der Rest rechts und scrollt. [status] steht unter dem Gruß, solange die Übung
 * minimiert läuft oder minimiert zu Ende ging (RN-22 #1, #4; RN-25 #4). Sicherheitsfrage und Nachfrage zeichnet die
 * Schale über allen Seiten ([RaumQuestions]). Beim Erststart ([RaumUiState.welcome], RN-32) grüßt der Raum mit „Schön,
 * dass du da bist.“, und unten steht das Band „Neu hier?“ an der Stelle von „Wie ist dir gerade?“ – keine Strecke, kein Blatt.
 * Nach „Verstanden“ geht der Fokus an die Form. Mit [notificationOffer] (nach der ersten Sitzung, nur wenn die Erlaubnis fehlt
 * und noch nie gefragt wurde) steht dort, nach dem Erststart, die Zeile zur Benachrichtigung; nach der Antwort geht der Fokus
 * ebenso an die Form.
 *
 * Die Blätter „Wie ist dir gerade?“, „Tut mir gut“ und „Unter der Form“ stehen nur, solange der Raum das aktive Ziel ist: eine
 * Tafel aus einem Blatt lässt Wort bzw. Blatt gewählt, und beim Rückweg steht das Blatt wieder da – nicht schon in der Vorschau
 * der Zurück-Geste (UX-Prüfung 2026-12-02, Befund 9). Läuft etwas, führt „Was hier passiert“ zur Tafel der laufenden Übung bzw.
 * zu „Stille einrichten“ ([RaumUiState.liveUnder], Befund 8).
 */
@Composable
fun RaumScreen(
    state: RaumUiState,
    actions: RaumActions,
    liveForm: (() -> PhaseAnchor)?,
    miniBar: @Composable () -> Unit,
    status: String? = null,
    liveRhythm: BreathRhythm? = null,
    notificationOffer: Boolean = false,
    covered: Boolean = false,
) {
    val afterWelcome = rememberFocusMove()
    val dismissWelcome = {
        actions.onDismissWelcome()
        afterWelcome.request()
    }
    val notify = NotifyAnswers(
        shown = notificationOffer && !state.welcome,
        onAllow = {
            actions.onAllowNotifications()
            afterWelcome.request()
        },
        onLater = {
            actions.onLaterNotifications()
            afterWelcome.request()
        },
    )
    BoxWithConstraints(Modifier.fillMaxSize().background(AtemColors.Night)) {
        val compact = maxHeight < AtemDimens.CompactHeightMax
        Column(Modifier.fillMaxSize()) {
            RaumHeader(onMore = actions.onMore)
            if (compact) {
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Box(Modifier.weight(FORM_SHARE).padding(horizontal = AtemSpace.Inner).focusMoveTarget(afterWelcome), contentAlignment = Alignment.Center) {
                        RaumForm(state, actions, liveForm, liveRhythm, covered = covered, withText = false)
                    }
                    Column(
                        Modifier
                            .weight(1f - FORM_SHARE)
                            .padding(bottom = AtemSpace.Inner)
                            .testTag(RAUM_CONTENT_TAG)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(AtemSpace.Row),
                    ) {
                        Greeting(state, status)
                        if (liveForm == null) FormText(state)
                        RaumFoot(state, actions, dismissWelcome, notify)
                    }
                }
            } else {
                // Luft über der Lasche, auch wenn der Inhalt bei großer Schrift weiterscrollt (LASCHE-FREI).
                RaumStage(
                    modifier = Modifier.weight(1f).padding(bottom = AtemSpace.Inner).testTag(RAUM_CONTENT_TAG),
                    top = { Greeting(state, status) },
                    text = { if (liveForm == null) FormText(state) },
                    form = { width ->
                        Box(Modifier.focusMoveTarget(afterWelcome)) {
                            RaumForm(state, actions, liveForm, liveRhythm, covered = covered, withText = true, formWidth = width)
                        }
                    },
                    bottom = { RaumFoot(state, actions, dismissWelcome, notify) },
                    opticalTop = if (state.formStyle == BreathFormStyle.EMBER_WAVE) WAVE_OPTICAL_TOP else 0f,
                )
            }
            // Sichtbar über der Lasche, für TalkBack nach ihr (navigation §8: … „Unter der Form“ → Mini-Leiste).
            Box(Modifier.semantics { traversalIndex = 1f }) { miniBar() }
            UnderFormTab(onOpen = actions.onOpenUnder, last = state.last != null, marked = state.marked.isNotEmpty())
        }
    }
    // Nur über dem aktiven Raum (nicht im Übergang, nicht in der Vorschau der Zurück-Geste); „away“: eben zur Tafel gegangen.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val stage by lifecycle.currentStateAsState()
    var away by remember { mutableStateOf(false) }
    LifecycleResumeEffect(lifecycle) {
        away = false
        onPauseOrDispose { }
    }
    if (stage.isAtLeast(Lifecycle.State.RESUMED) && !away) {
        when {
            state.mood != null || state.moodOpen -> MoodSheet(state, actions, onAway = { away = true })
            state.markedOpen -> MarkedSheet(state.marked, actions, onAway = { away = true })
            state.underOpen -> UnderSheet(state, actions, onAway = { away = true })
        }
    }
}

/**
 * Die Fragen beim Beginnen: Sicherheitsfrage vor einer intensiven Übung und Nachfrage, wenn noch etwas läuft
 * (RN-17 #dialog, RN-22 #konflikt). Die Schale zeichnet sie einmal über dem NavHost, damit sie über jeder Seite
 * stehen, von der aus begonnen wird (Raum, „Alle Übungen“), und nie doppelt.
 */
@Composable
fun RaumQuestions(state: RaumUiState, actions: RaumActions) {
    state.safety?.let { SafetyQuestion(it, onConfirm = actions.onConfirmSafety, onDismiss = actions.onDismissSafety) }
    state.conflict?.let { ConflictQuestion(it, actions) }
}

/** Anteil der Form an der Breite quer (navigation §7: etwa 40 %). */
private const val FORM_SHARE = 0.4f

/**
 * So viel des freien Platzes steht über dem sichtbaren Teil der Form in Ruhe, der Rest unter ihrem Satz: zu gleichen Teilen, damit
 * keine Lücke größer als ein Drittel des Bildes wird (Entscheid 6; Prüfung 2026-12-05: vorher 35 % leer unter dem Satz). Beim
 * Einatmen steigt der Bogen – im Mittel steht die Form so etwas über der Mitte.
 */
private const val FORM_BIAS = 0.5f

/**
 * Wo der sichtbare Teil der Glut-Welle in Ruhe in ihrer Bühne beginnt (Anteil der Höhe von oben, mit dem Schein über dem
 * Scheitel): Der Bogen steigt beim Einatmen von gut zwei Dritteln bis nahe an den oberen Rand. Die anderen Figuren füllen ihre
 * Bühne.
 */
private const val WAVE_OPTICAL_TOP = 0.6f

/**
 * Bühne des Raums hochkant (Entscheid des Eigentümers 2026-12-05, „erstes Bild ohne Scrollen, bewusst platziert“): oben [top]
 * (Gruß), unten [bottom] (die Nebenziele), dazwischen die Form mit ihrem Satz ([form], Breite der Form) – sie bekommt, was
 * Gruß, Satz ([text], nur gemessen) und Fuß übrig lassen, höchstens die volle Bühne. Gemessen wird an dem, was man sieht: Der
 * sichtbare Teil der Form beginnt [opticalTop] ihrer Höhe unter ihrem Kasten (Glut-Welle, [WAVE_OPTICAL_TOP]), und über ihm
 * steht [FORM_BIAS] des freien Platzes, unter dem Satz der Rest (Prüfung 2026-12-05: am Kasten gemessen stand der Bogen in der
 * unteren Hälfte, darüber und darunter je ein Drittel Leere). Ist es eng, rücken die Teile von [AtemSpace.Group] auf
 * [AtemSpace.Row] und zuletzt [AtemSpace.Inner] zusammen. Die Form bleibt immer, mindestens [AtemDimens.FormStageMinHeight] hoch
 * (sie ist der Mittelpunkt und die Hauptaktion); passt dann nicht alles, scrollt die Bühne – nur bei großer Schrift.
 */
@Composable
private fun RaumStage(
    top: @Composable () -> Unit,
    text: @Composable () -> Unit,
    form: @Composable (Dp) -> Unit,
    bottom: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    opticalTop: Float = 0f,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val viewport = maxHeight
        SubcomposeLayout(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) { constraints ->
            val width = constraints.maxWidth
            val height = viewport.roundToPx()
            val loose = Constraints(maxWidth = width)
            val topPlaced = subcompose(RaumSlot.TOP) { Box { top() } }.single().measure(loose)
            val textHeight = subcompose(RaumSlot.TEXT) {
                Box(Modifier.clearAndSetSemantics {}) { text() } // Abweichung A11Y-02: nur gemessen, nie gezeigt – sonst hörte TalkBack den Satz doppelt
            }.single().measure(loose).height
            val bottomPlaced = subcompose(RaumSlot.BOTTOM) { Box { bottom() } }.single().measure(loose)
            // Auf großen Fenstern darf die Form bis zur Lesebreite wachsen, statt in fester Leere zu stehen (Entscheid 6).
            val maxForm = minOf(width, AtemDimens.ContentMaxWidth.roundToPx()) / BREATH_STAGE_RATIO
            val minForm = AtemDimens.FormStageMinHeight.roundToPx()
            fun room(gap: Int) = height - topPlaced.height - textHeight - bottomPlaced.height - 2 * gap - AtemSpace.Tight.roundToPx()
            // Erst mit Gruppenabstand, wird es eng mit Zeilenabstand: Die Form soll lieber groß bleiben als die Luft.
            val gap = when {
                room(AtemSpace.Group.roundToPx()) >= maxForm * TIGHT_SHARE -> AtemSpace.Group.roundToPx()
                room(AtemSpace.Row.roundToPx()) >= minForm -> AtemSpace.Row.roundToPx()
                else -> AtemSpace.Inner.roundToPx()
            }
            val formHeight = minOf(room(gap).toFloat(), maxForm).coerceAtLeast(minForm.toFloat())
            val formWidth = (formHeight * BREATH_STAGE_RATIO).toInt()
            val blockPlaced = subcompose(RaumSlot.FORM) { Box { form(formWidth.toDp()) } }.single().measure(loose)
            val needed = topPlaced.height + gap + blockPlaced.height + gap + bottomPlaced.height
            val total = maxOf(height, needed)
            // Der unsichtbare obere Teil des Kastens darf in die Luft über der Form ragen, nie in den Gruß.
            val hidden = (formHeight * opticalTop).toInt()
            val free = (total - needed + hidden).coerceAtLeast(0)
            // Keine Lücke über ihr Maß (hohe Fenster, Tablet): Was darüber hinaus frei ist, steht als Rand über dem Gruß und unter
            // dem Fuß – die drei Teile bleiben eine Gruppe in der Mitte, statt dass zwischen ihnen je ein Drittel leer bleibt.
            val maxGap = (height * MAX_GAP_SHARE).toInt()
            val margin = ((free - 2 * maxGap) / 2).coerceAtLeast(0)
            layout(width, total) {
                topPlaced.placeRelative(0, margin)
                bottomPlaced.placeRelative(0, total - bottomPlaced.height - margin)
                val zoneTop = margin + topPlaced.height + gap
                val zoneBottom = total - margin - bottomPlaced.height - gap
                val inner = (free - 2 * margin).coerceAtLeast(0)
                val y = (zoneTop + (inner * FORM_BIAS).toInt() - hidden)
                    .coerceIn(margin + topPlaced.height + AtemSpace.Tight.roundToPx(), maxOf(zoneTop, zoneBottom - blockPlaced.height))
                blockPlaced.placeRelative((width - blockPlaced.width) / 2, y)
            }
        }
    }
}

/** Höchstens dieser Anteil der Bühne liegt leer zwischen Gruß und Form bzw. Satz und Fuß (unter einem Drittel des Bildes). */
private const val MAX_GAP_SHARE = 0.3f

/** Plätze der [RaumStage]. */
private enum class RaumSlot { TOP, TEXT, FORM, BOTTOM }

/** Bleibt der Form mit Gruppenabstand weniger als dieser Anteil ihrer vollen Höhe, rücken die Teile zusammen. */
private const val TIGHT_SHARE = 0.75f

@Composable
private fun Greeting(state: RaumUiState, status: String?) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge).padding(top = AtemSpace.Inner),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        // Erststart (RN-32): „Schön, dass du da bist.“; nach „Verstanden“ der Gruß der Tageszeit. Keine Live-Region: Nach
        // „Verstanden“ geht der Fokus an die Form (eine Ansage je Tipp, A11Y-04), und ein Wechsel der Tageszeit beim
        // Zurückkehren sagt sich nicht ungefragt an. Ist noch nicht gelesen, ob es der Erststart ist, steht kein Gruß da.
        if (state.welcomeKnown) {
            Text(
                if (state.welcome) stringResource(R.string.raum_welcome_greeting) else greeting(state.daypart),
                style = MaterialTheme.typography.headlineMedium,
                color = AtemColors.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
        }
        val reduceMotion = rememberReduceMotion()
        // Bei „Bewegung reduzieren“ steht die Form: Der Satz sagt das, statt „atmet schon“.
        val line = when {
            state.live == LiveKind.BREATH -> R.string.raum_breathes_with
            state.live == LiveKind.SILENCE -> R.string.raum_rests_with
            reduceMotion -> R.string.raum_breathes_still
            else -> R.string.raum_breathes
        }
        // Beim Erststart lädt „Tippen, um zu beginnen“ an der Form ein; der Satz entfällt, damit Form und „Neu hier?“ Platz haben.
        if (!state.welcome) Text(stringResource(line), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center)
        if (status != null) {
            Text(
                status,
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics {}, // Abweichung A11Y-02: angesagt und vorgelesen von der Mini-Leiste (ihre Live-Region), sonst doppelt
            )
        }
    }
}

/**
 * Die Form (RN-1 `.raum-form`): ohne laufende Übung atmet sie im Takt des Vorschlags und ist ein Knopf
 * („Resonanz-Atmung beginnen, 10 Minuten, danach Stille. Am Abend schlagen wir Ruhiges vor.“); mit
 * [withText] steht dicht darunter, was sie beginnt ([FormText], hochkant). [formWidth]: Breite der Form auf der Bühne; ohne
 * Angabe so breit wie ihr Platz (quer). Läuft eine Übung, atmet sie mit ([liveForm]) im Takt der
 * laufenden Übung ([liveRhythm], nicht des Vorschlags); dass die Übung unten weiterläuft, sagt die Mini-Leiste. Liegt das
 * Vollbild darüber ([covered]), steht sie (wie die Tafel, AB-26): Sonst zeichneten während einer Sitzung zwei Figuren, eine
 * davon ungesehen (UX-Prüfung 2026-12-02, Akku).
 */
@Composable
private fun RaumForm(
    state: RaumUiState,
    actions: RaumActions,
    liveForm: (() -> PhaseAnchor)?,
    liveRhythm: BreathRhythm?,
    covered: Boolean,
    withText: Boolean,
    formWidth: Dp? = null,
) {
    val formModifier = if (formWidth != null) Modifier.width(formWidth) else Modifier.widthIn(max = AtemDimens.FormStageMaxWidth)
    val option = state.suggestion
    // Den Grund sagt die Form nur, solange er dasteht (bis zum ersten Eintrag im Logbuch, Raum Variante b).
    val reason = state.reason.takeIf { !state.practiced }.orEmpty()
    val spoken = option?.let { if (reason.isBlank()) beginSpoken(it) else stringResource(R.string.raum_sentence, beginSpoken(it), reason) }
    val frame = when {
        liveForm != null -> Modifier

        option != null && spoken != null ->
            Modifier
                // Die Figur glimmt beim Antippen weich auf (kein Rechteck über dem Raum, Paket T).
                .clickable(interactionSource = null, indication = TapLight.Soft, onClick = { actions.onStart(option, null) }, role = Role.Button)
                .semantics { contentDescription = spoken }

        else -> Modifier
    }
    Column(Modifier.fillMaxWidth().then(frame), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
        if (formWidth == null || formWidth > 0.dp) {
            if (covered) {
                BreathForm(state.formStyle, BreathFormState(fraction = 1f), formModifier)
            } else if (liveForm != null) {
                BreathForm(state.formStyle, liveForm(), formModifier, rhythm = liveRhythm)
            } else {
                val loop = option?.rhythm?.let { rememberBreathLoop(it) }
                if (loop != null) {
                    BreathForm(state.formStyle, { loop.value }, formModifier, rhythm = option?.rhythm)
                } else {
                    BreathForm(state.formStyle, BreathFormState(fraction = 1f), formModifier)
                }
            }
        }
        if (withText && liveForm == null) FormText(state)
    }
}

/**
 * Was die Form beginnt, dicht unter ihr (Entscheid 6: die Hauptaktion an der Figur): die Übung mit Dauer; „Tippen, um zu
 * beginnen“ und der Grund des Vorschlags nur beim ersten Mal (solange das Logbuch leer ist – auch Stille und Muster des Tages
 * zählen –, abgeleitet ohne eigenes Feld; nach „Logbuch leeren“ stehen sie wieder da; Raum Variante b, Befund 14). Ist das
 * zuletzt geübte Muster gelöscht (RN-42, über „Zuletzt“ geöffnet), sagt es der Satz darunter: Die Form zeigt dann die Übung davor.
 */
@Composable
private fun FormText(state: RaumUiState) {
    val option = state.suggestion ?: return
    val firstTime = !state.practiced
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemSpace.TextEdge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        if (firstTime) Text(stringResource(R.string.raum_tap_to_begin), style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, textAlign = TextAlign.Center)
        // Bricht nur an den Punkten um (LAYOUT-03): „Resonanz-Atmung“ / „10 min“ / „danach Stille“.
        DotText(optionLine(option), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center)
        if (firstTime && state.reason.isNotBlank()) Text(state.reason, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        state.lastGone?.let { name ->
            Text(stringResource(R.string.raum_last_gone, name), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
        }
    }
}

/** Die Zeile zur Benachrichtigung: [shown] und die beiden Antworten (die Schale merkt „gefragt“, der Raum rückt den Fokus). */
private class NotifyAnswers(val shown: Boolean, val onAllow: () -> Unit, val onLater: () -> Unit)

/**
 * Fuß des Raums, ruhig unten (Entscheid 6: Nebenziele unten): „Wie ist dir gerade?“ als leise Zeile – ein Tipp öffnet die vier
 * Wörter (RN-2, eingeklappt statt vier Wahlen im Raum); beim Erststart an ihrer Stelle das Band „Neu hier?“ (RN-32), nach der
 * ersten Sitzung einmal darüber die Zeile zur Benachrichtigung.
 */
@Composable
private fun RaumFoot(state: RaumUiState, actions: RaumActions, onDismissWelcome: () -> Unit, notify: NotifyAnswers) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state.welcome) {
            WelcomeBand(onDismissWelcome)
        } else {
            if (notify.shown) NotifyBand(notify)
            TextLink(stringResource(R.string.raum_how_are_you), onClick = actions.onOpenMood)
        }
    }
}

/**
 * Frage nach der Benachrichtigung, zurück im Raum nach der ersten Sitzung (DECISIONS 2026-11-25, UX-Prüfung 2026-12-02): ein
 * leises Band ohne Fläche mit dem Satz, wozu, darunter „Erlauben“ (öffnet den Dialog des Systems) und „Nicht jetzt“ als Links
 * (Zweitknöpfe als Text, Entscheid 2026-12-05). Nebeneinander, solange beide Wörter passen, sonst untereinander (kein Wort
 * bricht, LAYOUT-03). Keine Live-Region: Die Zeile steht schon da, wenn der Raum erscheint.
 */
@Composable
private fun NotifyBand(notify: NotifyAnswers) {
    Band {
        Text(stringResource(R.string.raum_notify_text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center)
        EvenRow {
            TextLink(stringResource(R.string.raum_notify_allow), onClick = notify.onAllow)
            TextLink(stringResource(R.string.raum_notify_later), onClick = notify.onLater)
        }
    }
}

/**
 * Erststart (RN-32 `.erst-willk`): Band mit Fläche, „Neu hier?“ als Überschrift, der Gesundheitshinweis (Wortlaut wie
 * „Über“), „Nur auf diesem Gerät. Kein Konto, keine Cloud, kein Tracking.“ und „Verstanden“ als Link (die Hauptaktion des Raums
 * bleibt die Form). Der Link steht rechts in der Zeile der Überschrift, solange beide hineinpassen (Prüfung 2026-12-05: so bleibt
 * auf 360 × 640 bei Schrift 1,3 Platz für die Form); sonst, bei großer Schrift, unter dem Text, damit nichts umbricht.
 * TalkBack liest ihn immer zuletzt: gelesen wird vor dem Bestätigen.
 */
@Composable
private fun WelcomeBand(onDismiss: () -> Unit) {
    Band(filled = true) {
        Layout(
            contents = listOf(
                {
                    Text(
                        stringResource(R.string.raum_welcome_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = AtemColors.Text,
                        modifier = Modifier.semantics { heading() },
                    )
                },
                {
                    Column(verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                        Text(stringResource(R.string.raum_welcome_health), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
                            Icon(AtemIcons.Device, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconMark)) // dekorativ: der Satz trägt es
                            // Fett wie die Rolle titleSmall (TYPO-01: kein eigenes Gewicht), wie die Regeln der Yoga-Lehre.
                            val strong = SpanStyle(fontWeight = MaterialTheme.typography.titleSmall.fontWeight, color = AtemColors.Text)
                            Text(
                                buildAnnotatedString {
                                    withStyle(strong) { append(stringResource(R.string.raum_welcome_device_strong)) }
                                    append(" ")
                                    append(stringResource(R.string.raum_welcome_device))
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = AtemColors.Text2,
                            )
                        }
                    }
                },
                { TextLink(stringResource(R.string.raum_welcome_ok), onClick = onDismiss) },
            ),
        ) { (titlePart, bodyPart, linkPart), constraints ->
            val width = constraints.maxWidth
            val loose = Constraints(maxWidth = width)
            val gap = AtemSpace.Inner.roundToPx()
            val title = titlePart.first().measure(loose)
            val body = bodyPart.first().measure(loose)
            val link = linkPart.first().measure(loose)
            val inline = title.width + AtemSpace.Row.roundToPx() + link.width <= width
            val height = title.height + gap + body.height + if (inline) 0 else gap + link.height
            layout(width, height) {
                title.placeRelative(0, 0)
                body.placeRelative(0, title.height + gap)
                // In der Titelzeile ragt die 48-dp-Tippfläche oben ins Polster des Bands (unsichtbar erweitert).
                if (inline) link.placeRelative(width - link.width, (title.height - link.height) / 2) else link.placeRelative(0, height - link.height)
            }
        }
    }
}

/**
 * Lasche „Unter der Form“ (RN-1 `.raum-unter`): unten, Fläche mit Griff; Tippen oder Hochziehen öffnen das Blatt „Unter der Form“
 * (N5: jede Geste hat einen Knopf) – „Was hier passiert“ (die Tafel), „Zuletzt“, „Tut mir gut“, „Lieber nur Stille“. Gesprochen
 * nennt sie nur, was das Blatt gerade zeigt: „Zuletzt“ mit [last], „Tut mir gut“ mit [marked] (Prüfung 2026-12-05: sonst
 * versprach TalkBack beim Erststart Zeilen, die es nicht gibt).
 */
@Composable
private fun UnderFormTab(onOpen: () -> Unit, last: Boolean, marked: Boolean) {
    val threshold = with(LocalDensity.current) { AtemDimens.SwipeThreshold.toPx() }
    val actionLabel = stringResource(R.string.raum_under_form_action)
    val items = listOfNotNull(
        stringResource(R.string.raum_under_form_spoken_last).takeIf { last },
        stringResource(R.string.raum_marked).takeIf { marked },
    ).map { stringResource(R.string.raum_under_form_spoken_item, it) }
    val spoken = stringResource(R.string.raum_under_form_spoken, items.joinToString(""))
    Column(
        Modifier
            .fillMaxWidth()
            .testTag(RAUM_TAB_TAG)
            .heightIn(min = AtemDimens.BandRowHeight)
            .clip(SheetShape)
            .background(AtemColors.Surface1)
            .pointerInput(onOpen) {
                var pulled = 0f
                detectVerticalDragGestures(
                    onDragStart = { pulled = 0f },
                    onDragEnd = { if (-pulled >= threshold) onOpen() },
                ) { _, dy -> pulled += dy }
            }
            .clickable(onClickLabel = actionLabel, role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = spoken }
            .padding(vertical = AtemSpace.Inner),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(AtemDimens.GripWidth, AtemDimens.GripHeight).background(AtemColors.Text3, CircleShape))
        Row(
            Modifier.padding(horizontal = AtemSpace.TextEdge),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
        ) {
            Icon(AtemIcons.Up, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: das Wort ist der Name
            Text(stringResource(R.string.raum_under_form), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(AtemSpace.Tight))
    }
}
