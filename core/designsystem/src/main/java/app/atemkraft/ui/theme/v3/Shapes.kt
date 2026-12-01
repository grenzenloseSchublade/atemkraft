package app.atemkraft.ui.theme.v3

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Formen (designsystem-v3 §3): Knöpfe, Wahlen und Pillen sind `CircleShape`; sonst vier Radien.
 * Keine Karten, keine Schatten auf Flächen – Tiefe zeigen Linie, Fläche und Scrim.
 */
val AtemShapes = Shapes(
    // M3-Bauteile mit extraSmall (Menüs, Tooltips) bekommen den kleinsten Radius der Skala.
    extraSmall = RoundedCornerShape(12.dp),
    // Vorschau der Atemfigur in den Einstellungen.
    small = RoundedCornerShape(12.dp),
    // Zeile mit Fläche (Körperzone auf der Tafel).
    medium = RoundedCornerShape(16.dp),
    // Kachel (Atemfigur-Wahl), Ablauf-Knopf.
    large = RoundedCornerShape(20.dp),
    // Schicht oben, Lasche „Unter der Form“.
    extraLarge = RoundedCornerShape(24.dp),
)

/** Schicht von unten: nur oben gerundet (Radius wie `extraLarge`). */
val SheetShape = RoundedCornerShape(topStart = AtemDimens.SheetCornerRadius, topEnd = AtemDimens.SheetCornerRadius)

/** Ablauf-Knopf und Mini-Leiste (Tafel `.atm-k`, `.mi-leiste`: Radius 22). */
val FlowTileShape = RoundedCornerShape(22.dp)
