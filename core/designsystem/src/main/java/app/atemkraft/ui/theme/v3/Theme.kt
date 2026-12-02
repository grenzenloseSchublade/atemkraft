package app.atemkraft.ui.theme.v3

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Nur dunkel (PRIN-01): ein `darkColorScheme` mit **allen** Rollen aus [AtemColors], damit kein
 * M3-Bauteil unbemerkt das Baseline-Lila oder eine Tönung trägt. `secondary` und `tertiary` sind
 * leiser Text ([AtemColors.Text2]), nicht farbig; Glut ist die einzige Akzentfarbe (`primary`).
 * Keine Tönung durch Höhe (`surfaceTint` = Grund), keine dynamischen Farben.
 */
private val AtemraumColors = darkColorScheme(
    primary = AtemColors.Ember,
    onPrimary = AtemColors.OnEmber,
    primaryContainer = AtemColors.Surface2,
    onPrimaryContainer = AtemColors.Text,
    inversePrimary = AtemColors.OnEmber,
    secondary = AtemColors.Text2,
    onSecondary = AtemColors.Night,
    secondaryContainer = AtemColors.Surface2,
    onSecondaryContainer = AtemColors.Text,
    tertiary = AtemColors.Text2,
    onTertiary = AtemColors.Night,
    tertiaryContainer = AtemColors.Surface2,
    onTertiaryContainer = AtemColors.Text,
    background = AtemColors.Night,
    onBackground = AtemColors.Text,
    surface = AtemColors.Night,
    onSurface = AtemColors.Text,
    surfaceVariant = AtemColors.Surface1,
    onSurfaceVariant = AtemColors.Text2,
    surfaceTint = AtemColors.Night,
    inverseSurface = AtemColors.Text,
    inverseOnSurface = AtemColors.Night,
    error = AtemColors.Caution,
    onError = AtemColors.OnEmber,
    errorContainer = AtemColors.Surface2,
    onErrorContainer = AtemColors.Caution,
    outline = AtemColors.Edge,
    outlineVariant = AtemColors.Line,
    scrim = AtemColors.Black,
    surfaceBright = AtemColors.Surface2,
    surfaceDim = AtemColors.Black,
    surfaceContainerLowest = AtemColors.Black,
    surfaceContainerLow = AtemColors.Night,
    surfaceContainer = AtemColors.Surface1,
    surfaceContainerHigh = AtemColors.Surface2,
    surfaceContainerHighest = AtemColors.Surface2,
)

/** Wie eine gewählte Wahl aussieht (Befinden, Körperzone, „Wie ist dir gerade?“). */
enum class ChoiceSelection {
    /** Glut gefüllt, Text [AtemColors.OnEmber] (Tafeln, RN-stil `.rn-wahl[aria-pressed]`). */
    EMBER_FILL,

    /** Fläche [AtemColors.Surface2], Rand Glut, Text hell (Vorschlag E-11). */
    TONAL,

    /**
     * Glut-Rand statt Glut-Fläche, Wort in Glut, keine Fläche (Tafel `.rn-wahl.au-rand`, RN-13, RN-46):
     * In Listen bleibt die eine Glut-Fläche dem Hauptknopf.
     */
    EMBER_RIM,
}

/**
 * Die eine Stelle, an der die gewählte Wahl umschaltet: Offen ist E-11 (tonal statt Glut-Fläche,
 * wegen „eine Glut-Fläche je Bildschirm“). Bis zur Entscheidung gilt die Zeichnung der Tafeln.
 */
val ChoiceSelectionStyle = ChoiceSelection.EMBER_FILL

/**
 * Gewählte Chips in Listen (Anlässe, Filter, „Ordnen nach“; RN-13, RN-46): die eine Stelle, an der E-11
 * für Listen umschaltet. Bis zur Entscheidung gilt die Zeichnung der Tafeln (Glut-Rand).
 */
val ListChoiceSelection = ChoiceSelection.EMBER_RIM

/** Thema der neuen Oberfläche „Atemraum“ (nur hinter `BuildConfig.V3_UI`). */
@Composable
fun AtemraumTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AtemraumColors,
        typography = AtemTypography,
        shapes = AtemShapes,
        content = content,
    )
}
