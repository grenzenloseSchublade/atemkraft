package app.atemkraft.ui.components.v3

import android.animation.ValueAnimator
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
