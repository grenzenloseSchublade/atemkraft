package app.atemkraft.ui.theme.v3

import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Nur dunkel (PRIN-01): ein `darkColorScheme` mit **allen** Rollen aus [AtemColors], damit kein
 * M3-Bauteil unbemerkt das Baseline-Lila oder eine Tönung trägt. `secondary` und `tertiary` sind
 * leiser Text ([AtemColors.Text2]), nicht farbig; Glut ist die einzige Akzentfarbe (`primary`).
 * Keine Tönung durch Höhe (`surfaceTint` = Grund), keine dynamischen Farben.
 */
private val AtemraumColors = darkColorScheme(
    primary = AtemColors.Ember,
    onPrimary = AtemColors.OnEmber,
    primaryContainer = AtemColors.Surface1,
    onPrimaryContainer = AtemColors.Text,
    inversePrimary = AtemColors.OnEmber,
    secondary = AtemColors.Text2,
    onSecondary = AtemColors.Night,
    secondaryContainer = AtemColors.Surface1,
    onSecondaryContainer = AtemColors.Text,
    tertiary = AtemColors.Text2,
    onTertiary = AtemColors.Night,
    tertiaryContainer = AtemColors.Surface1,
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
    errorContainer = AtemColors.Surface1,
    onErrorContainer = AtemColors.Caution,
    outline = AtemColors.Edge,
    outlineVariant = AtemColors.Line,
    scrim = AtemColors.Black,
    surfaceBright = AtemColors.Surface1,
    surfaceDim = AtemColors.Black,
    surfaceContainerLowest = AtemColors.Black,
    surfaceContainerLow = AtemColors.Night,
    surfaceContainer = AtemColors.Surface1,
    surfaceContainerHigh = AtemColors.Surface1,
    surfaceContainerHighest = AtemColors.Surface1,
)

/**
 * Thema der Oberfläche „Atemraum“ (seit 3.0 in Release und Debug). Antippen zeigt überall das Antipp-Licht ([TapLight.Area] als
 * `LocalIndication`); der Ripple der M3-Bauteile ist aus (`LocalRippleConfiguration` null) – sie tragen das Licht selbst.
 */
@Composable
fun AtemraumTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AtemraumColors,
        typography = AtemTypography,
        shapes = AtemShapes,
    ) {
        CompositionLocalProvider(LocalIndication provides TapLight.Area, LocalRippleConfiguration provides null, content = content)
    }
}
