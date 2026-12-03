package app.atemkraft.ui.ablauf

import android.content.Context
import android.provider.Settings
import android.view.Window
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.LifecycleStartEffect
import app.atemkraft.ui.theme.v3.AtemMotion
import kotlin.math.abs
import kotlin.math.max

/**
 * Helligkeit des Fensters bei „Beim Atmen dunkel“ (UX-Prüfung 2026-12-02, Befund 6): [DARK] unter dem schwarzen Schleier, [WAKE]
 * nach dem Wecken (eine gedämpfte Stufe, bis die Person noch einmal berührt), sonst [FULL] (wie vorher, auch „automatisch“).
 */
internal enum class Glow { FULL, WAKE, DARK }

/**
 * Fährt die Fensterhelligkeit weich zu [glow]: hinunter in [AtemMotion.DarkFadeIn] (gemeinsam mit dem Schleier), hinauf in
 * [AtemMotion.DarkFadeOut]. Vorher sprang sie in einem Schritt von hell auf 1 % und beim Wecken zurück – im dunklen Zimmer blendete
 * das. Geschrieben wird in höchstens [BRIGHTNESS_STEPS] Stufen (jedes Schreiben der Fenster-Attribute kostet ein Layout des
 * Fensters). „Bewegung reduzieren“ ändert nur die Kurve (gleichmäßig), nie Dauer oder Stufen: Licht ist keine Bewegung, und ein
 * schneller Sprung blendete gerade die, die die Einstellung brauchen ([AtemMotion.light]). Am Ende steht wieder der alte Wert,
 * also auch „automatisch“ (-1).
 */
@Composable
internal fun DimWindow(glow: Glow, reduced: Boolean) {
    val view = LocalView.current
    val window = remember(view) { view.context.findActivity()?.window } ?: return
    // Der Wert vor dem ersten Dimmen; null, solange nichts gedimmt ist.
    var before by remember { mutableStateOf<Float?>(null) }
    val level = remember { Animatable(0f) }
    LaunchedEffect(glow, reduced) {
        if (glow == Glow.FULL && before == null) return@LaunchedEffect
        val original = before ?: window.attributes.screenBrightness.also {
            before = it
            level.snapTo(normalBrightness(it, view.context))
        }
        val normal = normalBrightness(original, view.context)
        val target = when (glow) {
            Glow.DARK -> DARK_BRIGHTNESS
            Glow.WAKE -> max(DARK_BRIGHTNESS, normal * WAKE_SHARE)
            Glow.FULL -> normal
        }
        val spec = if (glow == Glow.DARK) {
            AtemMotion.light<Float>(reduced, AtemMotion.DarkFadeIn, AtemMotion.EaseEnter)
        } else {
            AtemMotion.light(reduced, AtemMotion.DarkFadeOut, AtemMotion.EaseExit)
        }
        val step = abs(normal - DARK_BRIGHTNESS) / BRIGHTNESS_STEPS
        var written = level.value
        level.animateTo(target, spec) {
            if (abs(value - written) >= step) {
                window.brightness(value)
                written = value
            }
        }
        if (glow == Glow.FULL) {
            window.brightness(original)
            before = null
        } else {
            window.brightness(target)
        }
    }
    val restore by rememberUpdatedState(before)
    DisposableEffect(window) {
        onDispose { restore?.let { window.brightness(it) } }
    }
}

/**
 * Braucht die Oberfläche jede Sekunde einen Stand vom Kern ([need]: Sekunden, Fortschritt oder die Uhr der Stille stehen im Bild)?
 * Nur solange die App im Vordergrund ist und dieser Inhalt steht; sonst schläft der Kern bis zum nächsten Ereignis (Akku).
 */
@Composable
internal fun TickNeed(need: Boolean, onNeed: (Boolean) -> Unit) {
    val report by rememberUpdatedState(onNeed)
    LifecycleStartEffect(need) {
        report(need)
        onStopOrDispose { report(false) }
    }
}

private fun Window.brightness(value: Float) {
    attributes = attributes.apply { screenBrightness = value }
}

/**
 * Die Helligkeit, die vor dem Dimmen galt: der Wert des Fensters, sonst die Einstellung des Systems (0…255; bei „automatisch“ der
 * zuletzt eingestellte Wert, eine Schätzung). Lesen braucht kein Recht.
 */
private fun normalBrightness(window: Float, context: Context): Float {
    if (window >= 0f) return window
    val system = runCatching { Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) }.getOrNull()
    return ((system ?: SYSTEM_DEFAULT) / SYSTEM_MAX).coerceIn(MIN_NORMAL, 1f)
}

/** So hell bleibt das Fenster bei „Beim Atmen dunkel“ (0 … 1; ganz aus schaltete manches Gerät das Display ab). */
private const val DARK_BRIGHTNESS = 0.01f

/** Gedämpfte Stufe nach dem Wecken: dieser Anteil der vorigen Helligkeit. */
private const val WAKE_SHARE = 0.3f

/** Höchstens so viele Stufen schreibt eine Fahrt der Helligkeit. */
private const val BRIGHTNESS_STEPS = 30

private const val SYSTEM_MAX = 255f
private const val SYSTEM_DEFAULT = 128

/** Untergrenze der geschätzten Helligkeit: Darunter gäbe es zwischen hell und dunkel nichts zu fahren. */
private const val MIN_NORMAL = 0.05f
