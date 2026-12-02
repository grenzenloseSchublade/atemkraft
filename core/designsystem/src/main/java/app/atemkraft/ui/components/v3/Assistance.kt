package app.atemkraft.ui.components.v3

import android.animation.ValueAnimator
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
 * Läuft eine Bedienhilfe (TalkBack, Switch Access, Voice Access …)? Folgt Änderungen live. Dann
 * blendet nichts aus: keine Ruhe-Ansicht, nie „Beim Atmen dunkel“ (designsystem-v3 §5.2). Bewusst
 * breit: Dass auch andere Dienste zählen, kostet nur die Ruhe – die sichere Richtung.
 */
@Composable
fun rememberAssistanceActive(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(AccessibilityManager::class.java) }
    var enabled by remember(manager) { mutableStateOf(manager?.isEnabled == true) }
    DisposableEffect(manager) {
        val listener = AccessibilityManager.AccessibilityStateChangeListener { enabled = it }
        manager?.addAccessibilityStateChangeListener(listener)
        onDispose { manager?.removeAccessibilityStateChangeListener(listener) }
    }
    return enabled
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
