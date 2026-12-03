package app.atemkraft.ui.components.v3

import android.accessibilityservice.AccessibilityServiceInfo
import android.animation.ValueAnimator
import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext

/**
 * „Bewegung reduzieren“: nur die Systemeinstellung (Animationen entfernen, Animator-Skala 0), kein
 * eigener Schlüssel. Dann steht jede Figur, die Phase steht als Wort, Übergänge springen.
 * Einmal je Komposition gelesen.
 */
@Composable
fun rememberReduceMotion(): Boolean = remember { !ValueAnimator.areAnimatorsEnabled() }

/**
 * Tastet ein Screenreader den Bildschirm ab (TalkBack „Tippen zum Erkunden“)? Dann gehören Tippen und Wischen ihm: Die Gesten
 * des Ablaufs sind aus (jede hat ihren Knopf), und die Namen der Knöpfe nennen keine Geste. Folgt Änderungen live.
 */
@Composable
fun rememberTouchExploration(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var exploring by remember(manager) { mutableStateOf(manager?.isTouchExplorationEnabled == true) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.TouchExplorationStateChangeListener { exploring = it }
        manager?.addTouchExplorationStateChangeListener(listener)
        onDispose { manager?.removeTouchExplorationStateChangeListener(listener) }
    }
    return exploring
}

/**
 * Läuft ein Werkzeug der Bedienhilfe, das den Bildschirm liest oder bedient (Screenreader, Braille, Schalter- oder
 * Sprachsteuerung; [assistiveToolRunning])? Dann blendet nichts aus: keine Ruhe-Ansicht, nie „Beim Atmen dunkel“, der Hinweis
 * der Phase bleibt stehen (designsystem-v3 §5.2). Andere Dienste mit Zugriff auf die Bedienungshilfen – Passwortmanager,
 * Automatisierung, Assistenten-Menüs – zählen nicht mehr (UX-Prüfung 2026-12-02, Befund 4: vorher nahm jeder solche Dienst
 * still Ruhe, Dunkel und Gesten). Folgt Änderungen live.
 */
@Composable
fun rememberAssistiveTool(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var running by remember(manager) { mutableStateOf(manager?.assistiveToolRunning() == true) }
    DisposableEffect(manager) {
        val unsubscribe = manager?.onAssistanceChange { running = manager.assistiveToolRunning() }
        onDispose { unsubscribe?.invoke() }
    }
    return running
}

/**
 * Läuft ein Werkzeug der Bedienhilfe? Wahr, wenn ein Screenreader den Bildschirm abtastet oder ein aktiver Dienst sich als
 * Werkzeug der Bedienhilfe ausweist (`isAccessibilityTool`, ab Android 12) bzw. gesprochen oder in Braille rückmeldet oder die
 * Schaltersteuerung ist (vor Android 12 und für Dienste, die das Merkmal nicht setzen). Nicht: die Bedienungshilfen-Menüs von
 * Android und Samsung (schwebender Knopf; sie setzen `isAccessibilityTool`, lesen und bedienen aber nicht) und Dienste, die
 * jede Rückmeldung zugleich angeben (`FEEDBACK_ALL_MASK`, etwa Auto-Klicker und Automatisierung). Dieselbe Frage für Oberfläche
 * ([rememberAssistiveTool]) und Ton des Kerns: Beide müssen „dunkel“ gleich sehen. Am Gerät zu bestätigen (Abnahme §11).
 */
fun AccessibilityManager.assistiveToolRunning(): Boolean {
    if (!isEnabled) return false
    if (isTouchExplorationEnabled) return true
    return getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).orEmpty().any { it.isAssistiveTool() }
}

/** Werkzeug der Bedienhilfe (siehe [assistiveToolRunning]). */
private fun AccessibilityServiceInfo.isAssistiveTool(): Boolean {
    val id = id.orEmpty()
    if (MENUS.any { id.contains(it, ignoreCase = true) }) return false
    val declared = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isAccessibilityTool
    val readsOut = feedbackType != AccessibilityServiceInfo.FEEDBACK_ALL_MASK &&
        feedbackType and (AccessibilityServiceInfo.FEEDBACK_SPOKEN or AccessibilityServiceInfo.FEEDBACK_BRAILLE) != 0
    return declared || readsOut || id.contains(SWITCH_ACCESS, ignoreCase = true)
}

/** Kennung der Schaltersteuerung von Google; sie meldet weder gesprochen noch in Braille zurück. */
private const val SWITCH_ACCESS = "switchaccess"

/**
 * Bedienungshilfen-Menüs (Android „Accessibility Menu“, Samsung „Assistent-Menü“): ein schwebender Knopf für Lautstärke, Sperre
 * und Ähnliches – sie lesen nichts vor und bedienen die App nicht, die Ruhe-Ansicht stört sie nicht (UX-Prüfung, Befund 4).
 */
private const val ACCESSIBILITY_MENU = "accessibilitymenu"
private const val ASSISTANT_MENU = "assistantmenu"
private val MENUS = listOf(ACCESSIBILITY_MENU, ASSISTANT_MENU)

/**
 * Meldet jede Änderung, die [assistiveToolRunning] umstoßen kann: Bedienhilfe an/aus, Tippen zum Erkunden und ab Android 13
 * die Liste der Dienste. Gibt das Abmelden zurück.
 */
fun AccessibilityManager.onAssistanceChange(changed: () -> Unit): () -> Unit {
    val state = AccessibilityManager.AccessibilityStateChangeListener { changed() }
    val touch = AccessibilityManager.TouchExplorationStateChangeListener { changed() }
    addAccessibilityStateChangeListener(state)
    addTouchExplorationStateChangeListener(touch)
    // Als Any: Den Typ gibt es erst ab Android 13.
    val services: Any? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AccessibilityManager.AccessibilityServicesStateChangeListener { changed() }.also { addAccessibilityServicesStateChangeListener(it) }
    } else {
        null
    }
    return {
        removeAccessibilityStateChangeListener(state)
        removeTouchExplorationStateChangeListener(touch)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && services is AccessibilityManager.AccessibilityServicesStateChangeListener) {
            removeAccessibilityServicesStateChangeListener(services)
        }
    }
}

/**
 * Fokus nach einem Tipp, der sein eigenes Bedienelement verschwinden lässt (A11Y-07): „Befinden entfernen“, „Rückgängig“,
 * „Alle n zeigen“, die Diskette nach dem ersten Speichern, „Löschen“ beim Leeren des Logbuchs. [request] im Tipp merkt den
 * Wunsch; ein Bild später geht der Fokus an das Ziel mit [focusMoveTarget] – an ein Bedienelement oder eine Gruppe (dann an
 * ihr erstes). Ohne Ziel (noch nicht zusammengesetzt) bleibt er, wo er ist. Ein Weg für alle Seiten statt eines
 * `FocusRequester` je Stelle.
 */
@Stable
class FocusMove internal constructor() {
    internal val requester = FocusRequester()
    internal var requests by mutableIntStateOf(0)

    /** Nach dem nächsten Bild geht der Fokus an das Ziel ([focusMoveTarget]). */
    fun request() {
        requests++
    }
}

/** Ein [FocusMove] für diese Seite; das Ziel setzt [focusMoveTarget]. */
@Composable
fun rememberFocusMove(): FocusMove {
    val move = remember { FocusMove() }
    LaunchedEffect(move.requests) {
        if (move.requests == 0) return@LaunchedEffect
        // Ein Bild warten: Das Ziel erscheint oft erst mit dem Tipp (das alte Element geht im selben Bild).
        withFrameNanos { }
        try {
            move.requester.requestFocus()
        } catch (_: IllegalStateException) {
            // Kein Ziel zusammengesetzt: Der Fokus bleibt, wo er ist.
        }
    }
    return move
}

/** Ziel eines [FocusMove]: ein Bedienelement oder eine Gruppe (der Fokus geht an ihr erstes). */
fun Modifier.focusMoveTarget(move: FocusMove): Modifier = focusRequester(move.requester)
