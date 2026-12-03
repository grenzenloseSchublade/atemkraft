package app.atemkraft.ui.raum

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import app.atemkraft.data.RaumContent
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseAnchor
import app.atemkraft.feature.raum.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EvenRow
import app.atemkraft.ui.components.v3.RaumHeader
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.TutMirGutMark
import app.atemkraft.ui.components.v3.focusMoveTarget
import app.atemkraft.ui.components.v3.rememberBreathLoop
import app.atemkraft.ui.components.v3.rememberFocusMove
import app.atemkraft.ui.components.v3.rememberReduceMotion
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.SheetShape

/** Lasche „Unter der Form“ (Gate `LASCHE-FREI`: nichts aus [RAUM_CONTENT_TAG] stößt an sie). */
const val RAUM_TAB_TAG = "raum-lasche"

/** Der Inhalt des Raums über der Lasche (Gruß, Form, Wiederkehrer, „Wie ist dir gerade?“), ohne Mini-Leiste. */
const val RAUM_CONTENT_TAG = "raum-inhalt"

/**
 * Wohin ein Weg aus dem Raum führt: Die Schale führt jedes Ziel auf seine Seite (Meins, Wissen, „Alle Übungen“,
 * Einstellungen, „Über“, bei [PLATE] die Tafel der Übung). Platzhalter-Seiten gibt es seit Scheibe 7 nicht mehr; der Name
 * bleibt als Kennung.
 */
enum class PlaceholderTarget { MINE, KNOWLEDGE, ALL_EXERCISES, SETTINGS, ABOUT, PLATE }

/**
 * Woher „Stille einrichten“ kam, wenn nicht aus dem Raum: aus Meins oder dem Logbuch; Zurück heißt dann „Zurück zu
 * Meins“ bzw. „Zurück zum Logbuch“. Der Name stammt aus der Zeit der Platzhalter und bleibt als Kennung.
 */
enum class PlaceholderBack { MINE, LOG }

/**
 * Was der Raum auslöst. [onStart] beginnt eine Übung, mit dem Wort aus „Wie ist dir gerade?“, wenn
 * von dort; [onStillness] öffnet „Stille einrichten“ (RN-23: „Lieber nur Stille“, Fuß von RN-2,
 * „Stille einrichten“ in RN-44); [onOpen] führt zu einer Seite ([PlaceholderTarget]), bei der Tafel mit
 * der Übung; [onDismissWelcome] ist „Verstanden“ beim Erststart (RN-32). [onAllowNotifications] („Erlauben“, öffnet den
 * Dialog des Systems) und [onLaterNotifications] („Nicht jetzt“) beantworten die Zeile zur Benachrichtigung. [onOpenMarked] und
 * [onCloseMarked] öffnen und schließen „Tut mir gut“ (RN-44).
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
)

/**
 * Der Raum (RN-1, designsystem-v3 §5 „Raum“): Kopf mit Marke und „Mehr“, Gruß als Überschrift, die
 * Form mit dem Vorschlag zur Tageszeit – ein Tipp beginnt –, darunter „Zuletzt“ und „Tut mir gut“
 * (nur, wenn es sie gibt), „Lieber nur Stille“, „Wie ist dir gerade?“ und unten die Lasche „Unter der
 * Form“ (tippen oder hochziehen). Läuft eine Übung minimiert ([liveForm], Anker ihrer Phase), atmet die Form mit ihr –
 * im Takt der laufenden Übung ([liveRhythm], W3) – und ist kein Knopf (RN-22); die Mini-Leiste ([miniBar]) steht dann über der Lasche. Quer (Fenster unter
 * [AtemDimens.CompactHeightMax]): Form links, der Rest rechts und scrollt. Bei großer Schrift scrollt
 * der Raum, statt etwas abzuschneiden. [status] steht unter dem Gruß, solange die Übung minimiert
 * läuft oder minimiert zu Ende ging (RN-22 #1, #4; RN-25 #4). Sicherheitsfrage und Nachfrage zeichnet die
 * Schale über allen Seiten ([RaumQuestions]). Beim Erststart ([RaumUiState.welcome], RN-32) grüßt der Raum mit „Schön,
 * dass du da bist.“, und unter „Lieber nur Stille“ steht das Band „Neu hier?“ – keine Strecke, kein Blatt; es scrollt
 * mit (quer und bei großer Schrift). Nach „Verstanden“ geht der Fokus an die Form. Mit [notificationOffer] (nach der
 * ersten Sitzung, nur wenn die Erlaubnis fehlt und noch nie gefragt wurde) steht dort, nach dem Erststart, die Zeile zur
 * Benachrichtigung; nach der Antwort geht der Fokus ebenso an die Form.
 *
 * Die Blätter „Wie ist dir gerade?“ und „Tut mir gut“ stehen nur, solange der Raum das aktive Ziel ist: „Unter der Form“ in einem
 * Blatt öffnet die Tafel, Wort bzw. Blatt bleiben gewählt, und beim Rückweg steht das Blatt wieder da – nicht schon in der
 * Vorschau der Zurück-Geste (UX-Prüfung 2026-12-02, Befund 9). Läuft etwas, führt die Lasche zur Tafel der laufenden Übung bzw.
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
                    Box(Modifier.weight(FORM_SHARE).padding(horizontal = AtemDimens.GapSmall).focusMoveTarget(afterWelcome), contentAlignment = Alignment.Center) {
                        RaumForm(state, actions, liveForm, liveRhythm, withText = false, covered = covered)
                    }
                    Column(
                        Modifier
                            .weight(1f - FORM_SHARE)
                            .padding(bottom = AtemDimens.GapSmall)
                            .testTag(RAUM_CONTENT_TAG)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
                    ) {
                        Greeting(state, status)
                        if (liveForm == null) state.suggestion?.let { FormText(it, state.reason, firstTime = !state.practiced) }
                        RaumRest(state, actions, dismissWelcome, notify)
                    }
                }
            } else {
                // Luft über der Lasche, auch wenn der Inhalt bei großer Schrift weiterscrollt (LASCHE-FREI).
                FillScroll(Modifier.weight(1f).padding(bottom = AtemDimens.GapSmall).testTag(RAUM_CONTENT_TAG)) {
                    Column(Modifier.focusMoveTarget(afterWelcome), verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
                        Greeting(state, status)
                        RaumForm(state, actions, liveForm, liveRhythm, withText = true, covered = covered)
                    }
                    RaumRest(state, actions, dismissWelcome, notify)
                }
            }
            // Sichtbar über der Lasche, für TalkBack nach ihr (navigation §8: … „Unter der Form“ → Mini-Leiste).
            Box(Modifier.semantics { traversalIndex = 1f }) { miniBar() }
            UnderTab(state, actions)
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
        if (state.mood != null) MoodSheet(state, actions, onAway = { away = true })
        if (state.markedOpen) MarkedSheet(state.marked, actions, onAway = { away = true })
    }
}

/**
 * Die Lasche: ohne laufende Übung zur Tafel des Vorschlags in der Form; läuft eine Übung, zu ihrer Tafel, läuft eine eingerichtete
 * Stille, zu „Stille einrichten“; bei einem Probelauf aus dem Editor gibt es keine (er hat keine Tafel).
 */
@Composable
private fun UnderTab(state: RaumUiState, actions: RaumActions) {
    if (state.live == LiveKind.NONE) {
        UnderFormTab(
            spoken = stringResource(R.string.raum_under_form_spoken, state.suggestion?.name.orEmpty()),
            onOpen = { actions.onOpen(PlaceholderTarget.PLATE, state.suggestion?.key) },
        )
        return
    }
    val under = state.liveUnder ?: return
    val id = under.exerciseId
    if (id == null) {
        UnderFormTab(spoken = stringResource(R.string.raum_under_form_stillness_spoken), onOpen = actions.onStillness)
    } else {
        UnderFormTab(spoken = stringResource(R.string.raum_under_form_spoken, under.name), onOpen = { actions.onOpen(PlaceholderTarget.PLATE, id) })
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

/** Spalte, die mindestens so hoch ist wie ihr Platz (der Rest steht unten) und scrollt, wenn sie mehr braucht. */
@Composable
private fun FillScroll(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
            verticalArrangement = Arrangement.SpaceBetween,
            content = content,
        )
    }
}

@Composable
private fun Greeting(state: RaumUiState, status: String?) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding + AtemDimens.GapSmall).padding(top = AtemDimens.GapSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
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
        Text(stringResource(line), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center)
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
 * [withText] stehen „Tippen, um zu beginnen“, Übung und Grund darunter (hochkant). Läuft eine Übung,
 * atmet sie mit ([liveForm]) im Takt der laufenden Übung ([liveRhythm], nicht des Vorschlags); dass die Übung unten
 * weiterläuft, sagt die Mini-Leiste. Liegt das Vollbild darüber ([covered]), steht sie (wie die Tafel, AB-26): Sonst zeichneten
 * während einer Sitzung zwei Figuren, eine davon ungesehen (UX-Prüfung 2026-12-02, Akku).
 */
@Composable
private fun RaumForm(state: RaumUiState, actions: RaumActions, liveForm: (() -> PhaseAnchor)?, liveRhythm: BreathRhythm?, withText: Boolean, covered: Boolean) {
    val formModifier = Modifier.widthIn(max = AtemDimens.FormStageMaxWidth)
    val option = state.suggestion
    // Den Grund sagt die Form nur, solange er dasteht (bis zum ersten Eintrag im Logbuch, Raum Variante b).
    val reason = state.reason.takeIf { !state.practiced }.orEmpty()
    val spoken = option?.let { if (reason.isBlank()) beginSpoken(it) else stringResource(R.string.raum_sentence, beginSpoken(it), reason) }
    val frame = when {
        liveForm != null -> Modifier

        option != null && spoken != null ->
            Modifier
                .clickable(onClick = { actions.onStart(option, null) }, role = Role.Button)
                .semantics { contentDescription = spoken }
                .padding(bottom = AtemDimens.GapTiny)

        else -> Modifier
    }
    Column(Modifier.fillMaxWidth().then(frame), horizontalAlignment = Alignment.CenterHorizontally) {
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
        if (withText && liveForm == null && option != null) FormText(option, state.reason, firstTime = !state.practiced)
    }
}

/**
 * Die Übung mit Dauer unter der Form; „Tippen, um zu beginnen“ und der Grund des Vorschlags nur beim ersten Mal ([firstTime]:
 * solange das Logbuch leer ist – auch Stille und Muster des Tages zählen –, abgeleitet ohne eigenes Feld; nach „Logbuch leeren“
 * stehen sie wieder da). Raum Variante b
 * (Entscheidung 2026-12-02, UX-Prüfung Befund 14): Wer einmal geatmet hat, weiß, dass die Form ein Knopf ist.
 */
@Composable
private fun FormText(option: StartOption, reason: String, firstTime: Boolean) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
    ) {
        if (firstTime) Text(stringResource(R.string.raum_tap_to_begin), style = MaterialTheme.typography.titleMedium, color = AtemColors.Text, textAlign = TextAlign.Center)
        // Bricht nur an den Punkten um (LAYOUT-03): „Resonanz-Atmung“ / „10 min“ / „danach Stille“.
        DotText(optionLine(option), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, textAlign = TextAlign.Center)
        if (firstTime && reason.isNotBlank()) Text(reason, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3, textAlign = TextAlign.Center)
    }
}

/** Die Zeile zur Benachrichtigung: [shown] und die beiden Antworten (die Schale merkt „gefragt“, der Raum rückt den Fokus). */
private class NotifyAnswers(val shown: Boolean, val onAllow: () -> Unit, val onLater: () -> Unit)

/**
 * Unter der Form: „Zuletzt“ und „Tut mir gut“ (darunter der Satz, wenn das zuletzt geübte Muster gelöscht ist, RN-42),
 * „Lieber nur Stille“, beim Erststart das Band „Neu hier?“ (RN-32), sonst nach der ersten Sitzung einmal die Zeile zur
 * Benachrichtigung, und „Wie ist dir gerade?“.
 */
@Composable
private fun RaumRest(state: RaumUiState, actions: RaumActions, onDismissWelcome: () -> Unit, notify: NotifyAnswers) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = AtemDimens.GapSmall),
        verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        QuickRow(state, actions)
        state.lastGone?.let { name ->
            Text(
                stringResource(R.string.raum_last_gone, name),
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text3,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding),
            )
        }
        TextLink(stringResource(R.string.raum_only_silence), onClick = actions.onStillness)
        if (state.welcome) WelcomeBand(onDismissWelcome)
        if (notify.shown) NotifyBand(notify)
        MoodChoice(state.mood, actions.onMood)
    }
}

/**
 * Frage nach der Benachrichtigung, zurück im Raum nach der ersten Sitzung (DECISIONS 2026-11-25, UX-Prüfung 2026-12-02): ein
 * leises Band ohne Fläche mit dem Satz, wozu, darunter „Erlauben“ (öffnet den Dialog des Systems) und „Nicht jetzt“ als Link.
 * Nebeneinander, solange beide Wörter passen, sonst untereinander (kein Wort bricht, LAYOUT-03). Keine Live-Region: Die Zeile
 * steht schon da, wenn der Raum erscheint.
 */
@Composable
private fun NotifyBand(notify: NotifyAnswers) {
    Band {
        Text(stringResource(R.string.raum_notify_text), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        EvenRow {
            SecondaryButton(stringResource(R.string.raum_notify_allow), onClick = notify.onAllow)
            TextLink(stringResource(R.string.raum_notify_later), onClick = notify.onLater)
        }
    }
}

/**
 * Erststart (RN-32 `.erst-willk`): Band mit Fläche, „Neu hier?“ als Überschrift, der Gesundheitshinweis (Wortlaut wie
 * „Über“), „Nur auf diesem Gerät. Kein Konto, keine Cloud, kein Tracking.“ und „Verstanden“. Der Knopf steht unter dem
 * Text statt neben der Überschrift: So bricht bei Schrift 2,0 nichts um, und gelesen wird vor dem Bestätigen.
 */
@Composable
private fun WelcomeBand(onDismiss: () -> Unit) {
    Band(filled = true) {
        Text(
            stringResource(R.string.raum_welcome_title),
            style = MaterialTheme.typography.titleLarge,
            color = AtemColors.Text,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(R.string.raum_welcome_health), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text)
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall)) {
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
        SecondaryButton(stringResource(R.string.raum_welcome_ok), onClick = onDismiss)
    }
}

/**
 * Wiederkehrer (RN-1 `.raum-wieder`, Gruppe „Schnell wieder“) als leise Textzeilen statt umrandeter Kacheln (Raum Variante b,
 * Entscheidung 2026-12-02; UX-Prüfung Befund 14 – im Raum steht keine Kastenform mehr neben Mini-Leiste und Lasche): „Zuletzt“
 * mit Namen beginnt sofort mit dem Countdown, „Tut mir gut“ mit der Zahl öffnet die gemerkten Übungen (RN-44). Jede Zeile nur,
 * wenn es sie gibt, mittig, mindestens 48 dp hoch; ein langer Name bricht zwischen Wörtern um.
 */
@Composable
private fun QuickRow(state: RaumUiState, actions: RaumActions) {
    val last = state.last
    if (last == null && state.marked.isEmpty()) return
    val group = stringResource(R.string.raum_quick_group)
    val count = state.marked.size
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = AtemDimens.ScreenPadding)
            .semantics { contentDescription = group },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (last != null) {
            QuickLine(
                label = stringResource(R.string.raum_last),
                value = last.name,
                spoken = stringResource(R.string.raum_last_spoken, last.name, durationSpoken(last)),
                onClick = { actions.onStart(last, null) },
            ) { Icon(AtemIcons.Recent, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconMark)) } // dekorativ: die Zeile nennt „Zuletzt“
        }
        if (count > 0) {
            QuickLine(
                label = stringResource(R.string.raum_marked),
                value = pluralStringResource(R.plurals.raum_marked_count, count, count),
                spoken = pluralStringResource(R.plurals.raum_marked_spoken, count, count),
                onClick = actions.onOpenMarked,
                quietValue = true,
            ) { TutMirGutMark(inList = true) }
        }
    }
}

/**
 * Eine Wiederkehrer-Zeile: Zeichen, [label] und [value] in einer Zeile, mittig; passt sie nicht, bricht sie zwischen ihren
 * Teilen und im Namen nur zwischen Wörtern (LAYOUT-03). [label] leise, [value] hell (bei [quietValue] leise: die Zahl).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickLine(
    label: String,
    value: String,
    spoken: String,
    onClick: () -> Unit,
    quietValue: Boolean = false,
    icon: @Composable () -> Unit,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clickable(onClick = onClick, role = Role.Button)
            .semantics { contentDescription = spoken }
            .padding(vertical = AtemDimens.GapTiny),
        horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Text(label, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = if (quietValue) AtemColors.Text3 else AtemColors.Text, textAlign = TextAlign.Center)
    }
}

/** „Wie ist dir gerade?“ (RN-1 `.raum-wie`): die vier Wörter, ein Tipp entfaltet die Vorschläge (RN-2). */
@Composable
private fun MoodChoice(selected: MoodBefore?, onMood: (MoodBefore) -> Unit) {
    val question = stringResource(R.string.raum_how_are_you)
    Column(
        Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
    ) {
        Text(question, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text2, textAlign = TextAlign.Center, modifier = Modifier.semantics { heading() })
        ChoiceRow(
            options = RaumContent.moods.map { it.mood },
            selected = selected,
            onSelect = onMood,
            label = { mood -> RaumContent.moodFor(mood).word },
            groupName = question,
            centered = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * Lasche „Unter der Form: was hier passiert“ (RN-1 `.raum-unter`): unten, Fläche mit Griff; Tippen
 * oder Hochziehen öffnen die Tafel der Übung in der Form (N5: jede Geste hat einen Knopf); [spoken] nennt das Ziel.
 */
@Composable
private fun UnderFormTab(spoken: String, onOpen: () -> Unit) {
    val threshold = with(LocalDensity.current) { AtemDimens.SwipeThreshold.toPx() }
    val actionLabel = stringResource(R.string.raum_under_form_action)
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
            .padding(vertical = AtemDimens.GapSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(AtemDimens.GripWidth, AtemDimens.GripHeight).background(AtemColors.Text3, CircleShape))
        Row(
            Modifier.padding(horizontal = AtemDimens.ScreenPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
        ) {
            Icon(AtemIcons.Up, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: das Wort ist der Name
            Text(stringResource(R.string.raum_under_form), style = MaterialTheme.typography.labelMedium, color = AtemColors.Text2, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(AtemDimens.GapTiny))
    }
}
