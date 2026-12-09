package app.atemkraft.ui.components.v3

import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Density

/**
 * Warum eine [AtemSheet] schloss (Zielgerade 3.0, E3, Eigentümer 2026-12-07): nur für die Log-Zeile des Debug-Builds, damit sich am
 * Gerät klärt, was „schließt, sobald ich ins Feld drücke“ wirklich war. [ScrimOrBack] fasst Tipp daneben und Zurück zusammen: Beide
 * meldet M3 gleich, und die Schicht sieht keinen von beiden.
 */
enum class SheetCloseCause { Drag, Grip, CloseButton, Action, ScrimOrBack }

/** Ein Schließen samt der letzten Geste auf dem Blatt: Weg des Fingers nach unten ([fingerDp]) und sein Tempo ([speedDps], dp/s). */
class SheetClose(val cause: SheetCloseCause, val fingerDp: Float, val speedDps: Float)

/**
 * Empfänger der Log-Zeile „Schicht schließt“. Ab Werk keiner; nur der Debug-Build gibt einen an der Wurzel (`sheetCloseLog` in
 * `app/src/debug`), die Release-APK loggt nichts (SEC-PRIV-03). Entfällt mit dem Prüfstand (Paket 5).
 */
val LocalSheetCloseLog = staticCompositionLocalOf<((SheetClose) -> Unit)?> { null }

/** Nach dem Loslassen gilt ein Schließen noch so lange als Folge des Ziehens (das Blatt gleitet erst noch hinaus). */
private const val DRAG_AFTERMATH_MS = 2_000L

/** Ab diesem Weg (px) hat eine Geste das Blatt selbst bewegt, nicht nur den Inhalt. */
private const val SHEET_MOVED_PX = 4f

/**
 * Letzte Geste auf einer Schicht, im Fenster gemessen (der Inhalt wandert beim Ziehen mit dem Blatt): Weg und Tempo des Fingers
 * und ob das Blatt selbst mitging. Nur mit Empfänger der Log-Zeile angelegt; eine Allokation je Schicht, keine je Bild.
 */
internal class SheetGestures {
    /** Lage der Schicht im Fenster, gesetzt beim Auslegen. */
    var coords: LayoutCoordinates? = null
    private val tracker = VelocityTracker()
    private var downY = 0f
    private var sheetTop = 0f
    private var fingerPx = 0f
    private var speedPxS = 0f
    private var sheetMovedPx = 0f
    private var pressed = false
    private var upAtMs = 0L

    fun start(down: PointerInputChange) {
        val c = coords?.takeIf { it.isAttached } ?: return
        tracker.resetTracking()
        downY = c.localToRoot(down.position).y
        sheetTop = c.positionInRoot().y
        fingerPx = 0f
        speedPxS = 0f
        sheetMovedPx = 0f
        pressed = true
        tracker.addPosition(down.uptimeMillis, Offset(0f, downY))
    }

    fun move(change: PointerInputChange) {
        val c = coords?.takeIf { it.isAttached } ?: return
        val y = c.localToRoot(change.position).y
        tracker.addPosition(change.uptimeMillis, Offset(0f, y))
        fingerPx = y - downY
        sheetMovedPx = c.positionInRoot().y - sheetTop
        if (!change.pressed) {
            pressed = false
            upAtMs = change.uptimeMillis
            speedPxS = tracker.calculateVelocity().y
        }
    }

    /** Ein Schließen aus [cause], mit der letzten Geste. */
    fun note(cause: SheetCloseCause, density: Density): SheetClose {
        val finger = with(density) { fingerPx.toDp() }
        val speed = with(density) { speedPxS.toDp() }
        return SheetClose(cause, finger.value, speed.value)
    }

    /** M3 meldet ein Schließen: Ziehen, wenn die letzte Geste das Blatt bewegt hat und gerade erst endete, sonst Tipp daneben oder Zurück. */
    fun dismissed(density: Density): SheetClose {
        val recent = pressed || SystemClock.uptimeMillis() - upAtMs < DRAG_AFTERMATH_MS
        return note(if (recent && sheetMovedPx > SHEET_MOVED_PX) SheetCloseCause.Drag else SheetCloseCause.ScrimOrBack, density)
    }
}

/** Die Höhe einer offenen [AtemSheet] sprang zwischen zwei Auslegungen von [fromDp] auf [toDp] (mehr als `AtemDimens.SheetJump`). */
class SheetJump(val fromDp: Float, val toDp: Float)

/**
 * Empfänger der Log-Zeile „Schicht springt“ (Feinschliff Paket M, 2026-12-09): Ein Sprung der Höhe über 8 dp, der trotz des Gleitens
 * blieb, damit sich am Gerät zeigt, wo ein Blatt noch wackelt. Wie [LocalSheetCloseLog] nur im Debug-Build, entfällt mit dem Prüfstand.
 */
val LocalSheetJumpLog = staticCompositionLocalOf<((SheetJump) -> Unit)?> { null }
