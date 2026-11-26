package app.atemkraft.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.atemkraft.R

/**
 * Blatt „Anpassen“ – eines für alle Startorte mit Startleiste (MUSTER-11, Seitenkonzept 2026-11-26):
 * Detailseite und Muster-Editor öffnen dasselbe Blatt mit demselben Titel. Darin die Einstellungen
 * ([content], die `SessionAdjustControls` mit Dauer bzw. Runden, „Danach Stille“ und – nur auf der
 * Detailseite, wo erlaubt – „Phasen anpassen“; im Editor formt die Kurve die Phasen), direkt auf
 * dem Blatt wie „Klang & Stimme“. Jede Änderung gilt sofort und wird gespeichert, ein Bestätigen
 * gibt es nicht; das Zurücksetzen bleibt am Start-Knopf darunter. Schließen per Wischen nach unten,
 * Tipp daneben oder Zurück ([onDismiss]). Gerüst: [AppBottomSheet].
 */
@Composable
fun AdjustSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AppBottomSheet(title = stringResource(R.string.adjust_title), onDismiss = onDismiss, content = content)
}
