package app.atemkraft.ui.components.v3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import app.atemkraft.ui.theme.v3.AtemColors

/**
 * Liegt der Inhalt schon auf der Fläche [AtemColors.Surface1] (Schicht, Dialog, Band mit Fläche, Mini-Leiste)? Dann ist die
 * leise Fläche von Wahl und Zweitknopf die Nacht ([quietFill]): Entscheid des Eigentümers 2026-12-05 – nie Fläche in Fläche,
 * jede Fläche ≥ 1,3:1 gegen ihren Grund.
 */
val LocalOnSurface = staticCompositionLocalOf { false }

/**
 * Leise Fläche (Wahl, Segment, Zweitknopf, Ablauf-Knopf): auf der Nacht [AtemColors.Surface1], auf einer Fläche die Nacht –
 * eingelassen statt Fläche in Fläche, beide Male 1,32:1 gegen den Grund. Kein Rand: Rahmen haben nur die gewählte Wahl
 * (Glut-Rand) und Eingabefelder.
 */
val quietFill: Color
    @Composable
    @ReadOnlyComposable
    get() = if (LocalOnSurface.current) AtemColors.Night else AtemColors.Surface1

/** [content] liegt auf der Fläche [AtemColors.Surface1] ([LocalOnSurface]); die Fläche selbst zeichnet der Aufrufer. */
@Composable
fun OnSurface(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalOnSurface provides true, content = content)
}
