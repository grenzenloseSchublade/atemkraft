package app.atemkraft.ui.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.atemkraft.EditorDrafts
import app.atemkraft.editorEntryId
import app.atemkraft.tapTabKeepingDraft
import app.atemkraft.ui.components.PinnedActionBar
import app.atemkraft.ui.components.rememberCompactHeight
import app.atemkraft.ui.patterns.PatternEditorState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Navigations-Grundregel (MUSTER-08) über alle Tabs aus [TopTab] und [tapTab] wie in der App. Der
 * NavHost trägt die Tab-Startseiten aus derselben Liste wie der Graph der App (`appGraph`) und zwei
 * Push-Seiten; die Seiten selbst bleiben leer. Dazu die Tab-Leiste in der Tiefe ([TabBarState]):
 * Wischen und Griff.
 */
@RunWith(RobolectricTestRunner::class)
class TabNavigationTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var nav: NavHostController

    /**
     * Erneuter Tipp auf den markierten Tab lässt die Startseite unverändert und führt aus jeder
     * darüber geöffneten Seite zurück zur Startseite – auch aus tiefem Stapel. Markiert bleibt dabei
     * der Tab, zu dessen Stapel die Seite gehört ([tabOnStack]); die Leiste steht fest nur auf den
     * Startseiten ([isTabRoot]).
     */
    @Test
    fun `Re-Tap auf den markierten Tab fuehrt zur Startseite`() {
        rule.setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = TopTab.START.route) {
                TopTab.entries.forEach { tab -> composable(tab.route::class) {} }
                composable<SettingsRoute> {}
                composable<GlossaryRoute> {}
            }
        }
        assertEquals(4, TopTab.entries.size)
        TopTab.entries.forEach { tab ->
            val start = step { nav.tapTab(tab.route, selected = false) }
            assertTab(tab, root = true)
            assertEquals(start, step { nav.tapTab(tab.route, selected = true) })
            step { nav.navigate(SettingsRoute()) }
            step { nav.navigate(GlossaryRoute) }
            assertTab(tab, root = false)
            assertEquals(start, step { nav.tapTab(tab.route, selected = true) })
            assertTab(tab, root = true)
        }
    }

    /**
     * Ein Entwurf im Muster-Editor geht nicht ohne Nachfrage verloren (F-01): Re-Tap auf den
     * markierten Tab lässt den Stapel stehen, solange darin ein ungespeicherter Entwurf liegt – auch
     * unter einer weiteren Seite –, und führt nach der Entscheidung zur Startseite. Endet die
     * Activity (Shortcut, Erinnerung), wird der Entwurf zur Nachfrage, ein unveränderter nicht.
     */
    @Test
    fun `Re-Tap und Ende der Activity verwerfen keinen ungespeicherten Entwurf`() {
        rule.setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = TopTab.START.route) {
                TopTab.entries.forEach { tab -> composable(tab.route::class) {} }
                composable<PatternEditorRoute> {}
                composable<GlossaryRoute> {}
            }
        }
        val drafts = EditorDrafts()
        val tab = TopTab.entries.last()
        step { nav.tapTab(tab.route, selected = false) }
        step { nav.navigate(PatternEditorRoute()) }
        val draft = PatternEditorState.new("Eigenes Muster").apply { minutes = 7 }
        rule.runOnIdle { drafts.track(nav.editorEntryId()!!, draft) }
        val deep = step { nav.navigate(GlossaryRoute) }
        assertTrue(rule.runOnIdle { nav.tapTabKeepingDraft(tab, selected = true, drafts) })
        assertEquals(deep, step {})
        rule.runOnIdle { drafts.release(nav.editorEntryId()!!) }
        assertFalse(rule.runOnIdle { nav.tapTabKeepingDraft(tab, selected = true, drafts) })
        assertTab(tab, root = true)

        drafts.track("editor", PatternEditorState.new("Eigenes Muster"))
        drafts.finished()
        assertTrue(drafts.orphans.value.isEmpty())
        // Je Tab-Stapel kann ein Entwurf liegen: Beide werden zur Nachfrage, einer nach dem anderen.
        val other = PatternEditorState.new("Eigenes Muster").apply { minutes = 9 }
        drafts.track("editor", draft)
        drafts.track("editor-anderer-tab", other)
        drafts.finished()
        assertSame(draft, drafts.resolve())
        assertSame(other, drafts.resolve())
        assertNull(drafts.resolve())
    }

    /**
     * Querformat (2026-11-27): Im niedrigen Fenster (Handy quer) gilt [rememberCompactHeight], und die
     * Rail ([AppTabRail]) trägt dieselben vier Ziele wie die Leiste und führt wie sie per [tapTab]
     * zum Tab – ein erneuter Tipp aus der Tiefe zurück zur Startseite.
     */
    @Test
    @Config(qualifiers = "w832dp-h384dp")
    fun `Rail quer fuehrt zu denselben Tabs wie die Leiste`() {
        var compact = false
        rule.setContent {
            compact = rememberCompactHeight()
            nav = rememberNavController()
            val entry by nav.currentBackStackEntryAsState()
            val selected = remember(entry) { nav.tabOnStack() }
            Row(Modifier.fillMaxSize()) {
                AppTabRail(selected = selected, onTap = { tab -> nav.tapTab(tab.route, selected = tab == selected) })
                NavHost(nav, startDestination = TopTab.START.route) {
                    TopTab.entries.forEach { tab -> composable(tab.route::class) {} }
                    composable<SettingsRoute> {}
                }
            }
        }
        assertTrue("A54 quer (384 dp hoch) gilt als niedriges Fenster", compact)
        TopTab.entries.forEach { tab ->
            rule.onNodeWithText(RuntimeEnvironment.getApplication().getString(tab.label)).performClick()
            rule.waitForIdle()
            assertTab(tab, root = true)
            step { nav.navigate(SettingsRoute()) }
            rule.onNodeWithText(RuntimeEnvironment.getApplication().getString(tab.label)).performClick()
            rule.waitForIdle()
            assertTab(tab, root = true)
        }
    }

    /**
     * Tab-Leiste in der Tiefe wie im App-Rahmen: Wischen nach oben am unteren Rand der Startleiste
     * (im Streifen über den unteren Leisten) öffnet sie, Wischen nach unten auf der offenen Leiste
     * schließt sie, ein Tipp auf Start bleibt ein Tipp (das Wischen wertet erst nach dem Touch-Slop),
     * und der Griff klappt sie per Tipp um. Ohne Startleiste öffnet Wischen nach oben im selben
     * Streifen, auch über scrollendem Inhalt; weiter oben scrollt der Inhalt. Entschieden wird beim Loslassen: Zurückziehen bricht
     * ab, ein kurzer schneller Wisch unter der Strecke öffnet (Tempo ab 125 dp/s).
     */
    @Test
    fun `Wischen oeffnet und schliesst die Tab-Leiste, Tipps bleiben Tipps`() {
        // Ab Werk offen (E4, 2026-11-25); die Wisch-Fälle beginnen eingeklappt.
        val state = TabBarState().apply {
            enter(onTab = false, tab = TopTab.START)
            hide()
        }
        var started = 0
        var pinned by mutableStateOf(true)
        val scroll = ScrollState(0)
        rule.setContent { TabFrame(state, scroll, pinned = { pinned }, onStart = { started++ }) }
        rule.onNodeWithTag(PINNED).performTouchInput { swipeUp(startY = bottom - 4.dp.toPx()) }
        rule.runOnIdle { assertFalse(state.collapsed) }
        rule.onNodeWithTag(TAB_BAR).performTouchInput { swipeDown() }
        rule.runOnIdle { assertTrue(state.collapsed) }
        rule.onNodeWithText(START).performClick()
        rule.runOnIdle {
            assertEquals(1, started)
            assertTrue(state.collapsed)
        }
        rule.onNodeWithTag(TAB_BAR_GRIP_TAG).performClick()
        rule.runOnIdle { assertFalse(state.collapsed) }

        // Seite ohne Startleiste: oben scrollt Wischen den Inhalt, im Streifen unten öffnet es die Leiste.
        rule.onNodeWithTag(TAB_BAR_GRIP_TAG).performClick()
        rule.runOnIdle { pinned = false }
        rule.onNodeWithTag(CONTENT).performTouchInput { swipe(Offset(centerX, centerY), Offset(centerX, top)) }
        rule.runOnIdle {
            assertTrue(state.collapsed)
            assertTrue(scroll.value > 0)
        }
        val scrolled = scroll.value
        // Neben dem Griff (der sitzt mittig), damit der Streifen selbst wischt.
        rule.onNodeWithTag(CONTENT).performTouchInput { swipe(Offset(width / 8f, bottom - 1f), Offset(width / 8f, centerY)) }
        rule.runOnIdle {
            assertFalse(state.collapsed)
            assertEquals(scrolled, scroll.value)
        }

        // Entschieden wird beim Loslassen: langsam hoch und zurück bricht ab, kurz und schnell öffnet.
        rule.onNodeWithTag(TAB_BAR_GRIP_TAG).performClick()
        rule.runOnIdle { assertTrue(state.collapsed) }
        rule.onNodeWithTag(CONTENT).performTouchInput {
            down(Offset(width / 8f, bottom - 1f))
            repeat(10) { moveBy(Offset(0f, -8.dp.toPx()), delayMillis = 100) }
            repeat(10) { moveBy(Offset(0f, 8.dp.toPx()), delayMillis = 100) }
            up()
        }
        rule.runOnIdle { assertTrue(state.collapsed) }
        rule.onNodeWithTag(CONTENT).performTouchInput {
            down(Offset(width / 8f, bottom - 1f))
            repeat(3) { moveBy(Offset(0f, -6.dp.toPx()), delayMillis = 16) }
            up()
        }
        rule.runOnIdle { assertFalse(state.collapsed) }
    }

    /**
     * Die Startleiste wandert mit der Leiste nach oben; der Weg zählt trotzdem 1:1 (Review 2026-11-24:
     * vorher in ihren eigenen Koordinaten, ein langsamer Wisch über 30 dp öffnete nicht). Zwischen den
     * Schritten wird ausgelegt, wie am Gerät. Geöffnet wird nur im schmalen Streifen am unteren Rand
     * (Eigentümer 2026-11-25): Weiter oben auf der Startleiste öffnet ein Wisch nach oben nicht und
     * startet nichts. Wischen nach unten auf der Startleiste schließt (Eigentümer 2026-11-24), und ein
     * Wisch nach oben auf der offenen Leiste startet nichts.
     */
    @Test
    fun `Startleiste wischt 1 zu 1 in beide Richtungen, ein Wisch ist kein Tipp`() {
        // Ab Werk offen (E4, 2026-11-25); die Wisch-Fälle beginnen eingeklappt.
        val state = TabBarState().apply {
            enter(onTab = false, tab = TopTab.START)
            hide()
        }
        var started = 0
        rule.setContent { TabFrame(state, ScrollState(0), pinned = { true }, onStart = { started++ }) }
        fun slowly(dp: Int, atBottom: Boolean = true) {
            rule.onNodeWithTag(PINNED).performTouchInput { down(Offset(centerX, if (atBottom) bottom - 4.dp.toPx() else top + 4.dp.toPx())) }
            repeat(5) { rule.onNodeWithTag(PINNED).performTouchInput { moveBy(Offset(0f, (dp / 5).dp.toPx()), delayMillis = 100) } }
            rule.onNodeWithTag(PINNED).performTouchInput { up() }
        }
        slowly(-30, atBottom = false)
        rule.runOnIdle {
            assertTrue(state.collapsed)
            assertEquals(0, started)
        }
        slowly(-30)
        rule.runOnIdle { assertFalse(state.collapsed) }
        slowly(-30)
        rule.runOnIdle {
            assertFalse(state.collapsed)
            assertEquals(0, started)
        }
        slowly(30)
        rule.runOnIdle {
            assertTrue(state.collapsed)
            assertEquals(0, started)
        }
    }

    /**
     * In der Tiefe ist die Leiste ab Werk offen (E4, Eigentümer 2026-11-25); von Hand eingeklappt
     * bleibt sie es über Drehen, Schriftwechsel und Prozess-Tod ([TabBarState.Saver]) und auf
     * weiteren Seiten der Tiefe, zurück auf einem Tab gilt wieder offen. Im niedrigen Fenster
     * ([TabBarState.compact]) ist sie ab Werk eingeklappt.
     */
    @Test
    fun `offen ab Werk, eingeklappt uebersteht das Neuerstellen bis zum Tab`() {
        val restore = StateRestorationTester(rule)
        lateinit var state: TabBarState
        restore.setContent { state = rememberTabBarState() }
        rule.runOnIdle {
            state.enter(onTab = false, tab = TopTab.LERNEN)
            assertFalse(state.collapsed)
            state.hide()
        }
        restore.emulateSavedInstanceStateRestore()
        rule.runOnIdle {
            state.enter(onTab = false, tab = TopTab.LERNEN)
            assertTrue(state.collapsed)
            state.enter(onTab = true, tab = TopTab.LERNEN)
            state.enter(onTab = false, tab = TopTab.LERNEN)
            assertFalse(state.collapsed)
            // Niedriges Fenster (gedreht): ab Werk eingeklappt, solange nichts von Hand gewählt ist.
            state.compact = true
            assertTrue(state.collapsed)
        }
    }

    /** Rahmen wie in der App: Inhalt mit Wischstreifen, optional Startleiste, darunter die Tab-Leiste, darüber der Griff. */
    @Composable
    private fun TabFrame(state: TabBarState, scroll: ScrollState, pinned: () -> Boolean, onStart: () -> Unit) {
        var contentTop by remember { mutableFloatStateOf(0f) }
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag(CONTENT)
                        .onGloballyPositioned { contentTop = it.positionInRoot().y }
                        .pointerInput(state) { with(state) { detectBottomSwipe { contentTop } } },
                ) {
                    Column(Modifier.fillMaxSize().verticalScroll(scroll)) { Spacer(Modifier.height(LONG_PAGE)) }
                    if (pinned()) {
                        CompositionLocalProvider(LocalTabBarState provides state) {
                            PinnedActionBar(Modifier.align(Alignment.BottomCenter).testTag(PINNED)) {
                                Button(onClick = onStart) { Text(START) }
                            }
                        }
                    }
                }
                Column(Modifier.onGloballyPositioned { state.bottomBarTop = it.positionInRoot().y }) {
                    HideableTabBar(visible = !state.collapsed, state = state, modifier = Modifier.testTag(TAB_BAR)) {
                        AppTabBar(selected = TopTab.START, onTap = {})
                    }
                }
            }
            TabBarToggle(state, Modifier.align(Alignment.TopCenter))
        }
    }

    private fun assertTab(tab: TopTab, root: Boolean) {
        rule.runOnIdle {
            assertEquals(tab, nav.tabOnStack())
            if (root) assertTrue(nav.currentDestination.isTabRoot()) else assertFalse(nav.currentDestination.isTabRoot())
        }
    }

    private companion object {
        const val PINNED = "pinned"
        const val TAB_BAR = "tabBar"
        const val START = "Start"
        const val CONTENT = "content"
        val LONG_PAGE = 4000.dp
    }

    /** Führt [action] aus, wartet die Navigation ab und gibt den Stapel als Text zurück. */
    private fun step(action: () -> Unit): String {
        rule.runOnIdle(action)
        rule.waitForIdle()
        return nav.currentBackStack.value
            .filter { it.destination !is NavGraph }
            .joinToString(" > ") { it.destination.route!!.substringAfterLast('.').substringBefore('?').substringBefore('/') }
    }
}
