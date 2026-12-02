package app.atemkraft

import androidx.compose.runtime.Composable
import app.atemkraft.ui.components.v3.SessionLook

/**
 * Release: kein Prüfstand der Atem-Sitzung (Paket 3, R1). Die Figur zeigt immer die gewählte Vorgabe; Code und Texte des
 * Prüfstands liegen nur im Debug-Build (`src/debug`), damit die Release-APK nichts davon enthält.
 */
internal val benchLook: SessionLook = SessionLook()

/** Release: kein Eintrag in der Bedienschicht. */
internal val sessionBench: (@Composable () -> Unit)? = null
