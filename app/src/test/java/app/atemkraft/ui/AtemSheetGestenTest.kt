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
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.DisclosureBody
import app.atemkraft.ui.theme.v3.AtemraumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
 *
 * Dazu, ob das offene Blatt ruhig bleibt (Feinschliff Paket M, Eigentümer 2026-12-09 „Menü ist immer noch instabil“): Ein Satz,
 * der mit einem Mal erscheint, ließ die Schicht in einem Bild springen (125 dp bei „Klang fein einstellen“); Schwung am Ende des
 * Inhalts hob sie 46 dp über ihren Rand; zweimal Zurück meldete das Schließen zweimal. Ein Aufklapper, der selbst wächst, ließ sie
 * danach 350 ms stillstehen (Prüfung 2026-12-09).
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

    @Test
    fun `beim Hereingleiten schliessen weder Nachrutschen noch Tipp auf den Scrim, danach der Scrim schon`() {
        rule.setContent {
            AtemraumTheme {
                key(round) {
                    if (open) {
                        AtemSheet(title = TITLE, onDismiss = { open = false }) {
                            repeat(ROWS) { Text("Zeile $it", Modifier.height(48.dp)) }
                        }
                    }
                }
            }
        }
        // M3 legt ein Blatt, das noch nicht angekommen ist, vom Zustand „zu“ aus ab: 25 dp Nachrutschen 240 ms nach dem Öffnen schlossen
        // es; ein Tipp an die Stelle, an der es gleich steht, traf noch den Scrim.
        arriving("Rutscher 25 dp in 100 ms, 240 ms nach dem Öffnen", afterMs = 240, closes = false) {
            rule.onNodeWithText("Zeile 3").performTouchInput { swipe(center, center.copy(y = center.y + 25.dp.toPx()), 100) }
        }
        arriving("Tipp auf den Scrim, 96 ms nach dem Öffnen", afterMs = 96, closes = false) { tapScrim(300) }
        arriving("Tipp auf den Scrim über dem stehenden Blatt", afterMs = 2_000, closes = true) { tapScrim(40) }
    }

    private fun tapScrim(yDp: Int) = rule.onAllNodes(isRoot()).onLast().performTouchInput { click(Offset(centerX, yDp.dp.toPx())) }

    /** Neues Blatt, [afterMs] Bild für Bild nach dem Öffnen die Geste; danach Zeit zum Einrasten. */
    private fun arriving(name: String, afterMs: Long, closes: Boolean, gesture: () -> Unit) {
        rule.runOnIdle { open = false }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
        open = true
        round++
        frames((afterMs / FRAME_MS).toInt())
        gesture()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1_500)
        rule.waitForIdle()
        assertEquals("$name: ${if (closes) "schließt" else "bleibt offen"}", !closes, open)
    }

    @Test
    fun `offenes Blatt springt nicht, federt nicht hoch und meldet Schliessen einmal`() {
        var extra by mutableStateOf(false)
        var unfolded by mutableStateOf(false)
        var rows by mutableIntStateOf(4)
        var closes = 0
        rule.mainClock.autoAdvance = false
        rule.setContent {
            AtemraumTheme {
                key(round) {
                    scroll = remember { ScrollState(0) }
                    if (open) {
                        val dismiss = {
                            closes++
                            open = false
                        }
                        AtemSheet(title = TITLE, onDismiss = dismiss, scrollState = scroll) {
                            repeat(rows) { Text("Zeile $it", Modifier.height(48.dp)) }
                            if (extra) Text("Neu", Modifier.height(120.dp))
                            DisclosureBody(unfolded) { Text("Aufgeklappt", Modifier.height(UNFOLD_DP.dp)) }
                        }
                    }
                }
            }
        }
        frames(60)
        // Ein Satz von 120 dp erscheint mit einem Mal: Die Schicht gleitet – kein Bild trägt mehr als ein Zehntel davon (vorher alles in
        // einem Bild) –, und sie kommt an.
        val before = sheetTop()
        extra = true
        val tops = (0 until 40).map {
            frames(1)
            sheetTop()
        }
        val steps = (listOf(before) + tops).zipWithNext { a, b -> kotlin.math.abs(a - b) }
        assertTrue("Höhe springt: größter Schritt ${steps.max()} dp", steps.max() <= 12f)
        assertEquals("Schicht wächst um den Satz", before - 120f, tops.last(), 1f)
        // Ein Aufklapper wächst selbst 300 ms lang: Die Schicht folgt ihm im selben Gleiten – sie steht nicht still, bis er fertig ist
        // (vorher 21 Bilder, jedes Bild begann das Gleiten neu), und kommt in der Zeit eines Gleitens an.
        val closed = sheetTop()
        unfolded = true
        val unfold = (0 until 40).map {
            frames(1)
            sheetTop()
        }
        val moves = (listOf(closed) + unfold).zipWithNext { a, b -> kotlin.math.abs(a - b) }
        val firstMove = moves.indexOfFirst { it > 0.5f }
        val unfoldedTop = unfold.last()
        assertTrue("Schicht wächst um den Aufklapper", closed - unfoldedTop >= UNFOLD_DP - 1f)
        val arrived = unfold.indexOfFirst { kotlin.math.abs(it - unfoldedTop) < 1f }
        assertTrue("Schicht steht beim Aufklappen ${firstMove + 1} Bilder still", firstMove in 0..START_FRAMES)
        assertTrue("Schicht kommt erst in Bild ${arrived + 1} an", arrived in 0 until GLIDE_FRAMES)
        assertTrue("Höhe springt beim Aufklappen: größter Schritt ${moves.max()} dp", moves.max() <= UNFOLD_DP / 10f)
        // Schwung nach oben am Ende des Inhalts hebt das Blatt nicht über seinen Rand.
        rows = ROWS
        frames(60)
        val rest = sheetTop()
        rule.onNodeWithText("Zeile 8").performTouchInput { swipe(center, center.copy(y = center.y - 400.dp.toPx()), 60) }
        val lift = (0 until 60).maxOf {
            frames(1)
            rest - sheetTop()
        }
        assertTrue("Blatt federt $lift dp hoch", lift < 2f)
        // Zweimal schnell Zurück: einmal geschlossen.
        Espresso.pressBackUnconditionally()
        Espresso.pressBackUnconditionally()
        frames(60)
        assertEquals("onDismiss je Schließen", 1, closes)
    }

    private fun frames(n: Int) = repeat(n) {
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
    }

    /** Oberkante der Schicht (dp im Fenster). */
    private fun sheetTop(): Float = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)).fetchSemanticsNodes().first().boundsInWindow.top / rule.density.density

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
        const val FRAME_MS = 16L
        const val UNFOLD_DP = 200

        /**
         * Bilder bis zum ersten sichtbaren Schritt: Aufklapper und Gleiten beginnen je mit einem Bild ohne Weg, `EaseEven` beginnt weich
         * (gemessen 5; vorher 21).
         */
        const val START_FRAMES = 6

        /** Bis die Schicht ankommt: der Start und ein Gleiten (300 ms), mit Luft (gemessen 24; vorher 39). */
        const val GLIDE_FRAMES = 27
    }
}
