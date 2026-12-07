package app.atemkraft.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.theme.v3.AtemraumTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Gesten an der Schicht von unten ([AtemSheet], gilt für alle Blätter gleich; Zielgerade 3.0, E1 und E13, Eigentümer 2026-12-07):
 * Ein Tipp, der beim Drücken ein Stück nach unten rutscht, und der Überschuss beim Zurückscrollen schlossen das Blatt – am Gerät
 * „schließt, sobald ich ins Feld drücke“. Die Geste sieht man im Bild nicht, deshalb ein Test mit drei Fällen (Zurückscrollen als
 * eigene Geste und im selben Zug); jeder beginnt mit einem neuen, langen Blatt (der Inhalt scrollt wie im Prüfstand).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = TestMatrix.A54_QUALIFIERS)
class AtemSheetGestenTest {

    @get:Rule
    val rule = createComposeRule()

    private var round by mutableIntStateOf(0)
    private var open by mutableStateOf(true)
    private lateinit var scroll: ScrollState

    @Test
    fun `Rutscher und Zurueckscrollen lassen das Blatt offen, ein schneller Wischer von oben schliesst`() {
        rule.setContent {
            AtemraumTheme {
                key(round) {
                    scroll = remember { ScrollState(0) }
                    if (open) {
                        AtemSheet(title = TITLE, onDismiss = { open = false }, scrollState = scroll) {
                            repeat(ROWS) { Text("Zeile $it", Modifier.height(48.dp)) }
                        }
                    }
                }
            }
        }
        fall("Tipp rutscht 25 dp nach unten (100 ms), Inhalt oben", closes = false) {
            swipe(center, center.copy(y = center.y + 25.dp.toPx()), 100)
        }
        fall("200 dp gescrollt, zurück mit 60 dp Überschuss (300 ms)", closes = false, scrolledDp = 200) {
            swipe(center, center.copy(y = center.y + 260.dp.toPx()), 300)
        }
        fall("oben begonnen, in einem Zug 200 dp hinunter und schnell 260 dp zurück", closes = false) {
            down(center)
            repeat(STEPS) { moveBy(Offset(0f, -20.dp.toPx()), delayMillis = 16) }
            repeat(STEPS + 3) { moveBy(Offset(0f, 20.dp.toPx()), delayMillis = 8) }
            up()
        }
        fall("schneller Wischer 120 dp in 80 ms, Inhalt oben", closes = true) {
            swipe(center, center.copy(y = center.y + 120.dp.toPx()), 80)
        }
    }

    /** Neues Blatt, Inhalt [scrolledDp] weit gescrollt, dann die Geste auf einer Zeile in der Mitte; danach 1 s Zeit zum Einrasten. */
    private fun fall(name: String, closes: Boolean, scrolledDp: Int = 0, gesture: TouchInjectionScope.() -> Unit) {
        rule.runOnIdle {
            round++
            open = true
        }
        rule.waitForIdle()
        if (scrolledDp > 0) {
            rule.runOnIdle { scroll.dispatchRawDelta(scrolledDp * rule.density.density) }
            rule.waitForIdle()
        }
        rule.onNodeWithText("Zeile 8").performTouchInput(gesture)
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1_000)
        rule.waitForIdle()
        val isOpen = rule.onAllNodesWithText(TITLE).fetchSemanticsNodes().isNotEmpty()
        assertEquals("$name: ${if (closes) "schließt" else "bleibt offen"}", !closes, isOpen)
    }

    private companion object {
        const val TITLE = "Blatt"
        const val ROWS = 40
        const val STEPS = 10
    }
}
