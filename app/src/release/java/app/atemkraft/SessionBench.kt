package app.atemkraft

import androidx.compose.runtime.Composable
import app.atemkraft.playback.engine.DarkGuide
import app.atemkraft.ui.ablauf.FlowBench
import app.atemkraft.ui.components.v3.SessionLook
import app.atemkraft.ui.components.v3.SheetClose
import app.atemkraft.ui.components.v3.SheetJump
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Release: kein Prüfstand der Atem-Sitzung (Paket 3, R1). Die Figur zeigt immer die gewählte Vorgabe; Code und Texte des
 * Prüfstands liegen nur im Debug-Build (`src/debug`), damit die Release-APK nichts davon enthält.
 */
internal val benchLook: SessionLook = SessionLook()

/** Release: „Beim Atmen dunkel“ führt nach der Vorgabe (R2). */
internal val benchDarkGuide: StateFlow<DarkGuide> = MutableStateFlow(DarkGuide())

/** Release: kein Eintrag in der Bedienschicht. */
internal val sessionBench: (@Composable (FlowBench) -> Unit)? = null

/** Release: keine Log-Zeile, wenn eine Schicht schließt (SEC-PRIV-03). */
internal val sheetCloseLog: ((SheetClose) -> Unit)? = null

/** Release: keine Log-Zeile, wenn eine Schicht springt. */
internal val sheetJumpLog: ((SheetJump) -> Unit)? = null

/** Release: nichts zurückzusetzen. */
internal fun resetBench() = Unit
