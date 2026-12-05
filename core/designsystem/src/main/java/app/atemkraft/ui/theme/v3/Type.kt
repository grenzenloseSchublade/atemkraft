package app.atemkraft.ui.theme.v3

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.atemkraft.core.designsystem.R

// Abweichung TYPO-01: Atkinson Hyperlegible mit eigener Skala statt Material-Schrift (designsystem-v3 §2; Leitplanken v3 offen, E-2).

/**
 * Atkinson Hyperlegible (Braille Institute, OFL 1.1), unverändert gebündelt in vier Schnitten
 * (`res/font/`, Herkunft und SHA-256 in SECURITY.md „Lieferkette“). Kein Laden zur Laufzeit, keine
 * „Downloadable Fonts“. Zeichen, die die Schrift nicht hat (IAST mit Unterpunkt, F3), setzt Android
 * aus der Systemschrift; `FontGlyphTest` listet sie.
 */
val AtkinsonHyperlegible = FontFamily(
    Font(R.font.atkinson_hyperlegible_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.atkinson_hyperlegible_bold, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.atkinson_hyperlegible_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.atkinson_hyperlegible_bold_italic, FontWeight.Bold, FontStyle.Italic),
)

private fun style(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = AtkinsonHyperlegible,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = 0.sp,
)

// Überschriften: gleichmäßig lange Zeilen, nie Silbentrennung (TYPO-03, LAYOUT-03).
private fun TextStyle.asHeading() = copy(lineBreak = LineBreak.Heading, hyphens = Hyphens.None)

/**
 * OpenType-Merkmal „tnum“ (gleich breite Ziffern). Atkinson Hyperlegible setzt Ziffern sonst proportional (Regular 402–648
 * von 1000 Einheiten, die 1 am schmalsten): Eine laufende Zahl („3:19“ → „3:18“) springt dann in der Breite und mit ihr
 * die zentrierte Zeile. Mit „tnum“ ist jede Ziffer gleich breit (Regular 639, Bold 632) und nicht unterschnitten;
 * geprüft an den gebündelten Dateien (2026-12-04); nach einem Update der Schrift erneut prüfen (TYPO-04, manuell).
 */
private const val TABULAR_FIGURES = "tnum"

/**
 * Zahlen-Stil (TYPO-04, designsystem-v3 §2): dieselbe Rolle mit gleich breiten Ziffern. Für jede Zahl, die sich vor den
 * Augen ändert (Restzeit, Sekunden, Wert eines Steppers oder Lineals) und für Dauern in Spalten; Buchstaben ändern
 * sich nicht. Große Zahlen nehmen [AtemNumbers.Large].
 */
fun TextStyle.tabularFigures(): TextStyle = copy(fontFeatureSettings = TABULAR_FIGURES)

/**
 * Große Zahlen (TYPO-04, designsystem-v3 §2): eigene Stile neben den M3-Rollen, mit gleich breiten Ziffern und in
 * Regular – fett gesetzt wirkte eine 52-sp-Zahl wie ein Ausruf neben dem ruhigen Bild. Das Phasenwort bleibt fett
 * (`displayLarge`).
 */
object AtemNumbers {
    /** Countdown, Zeit in der Stille, Minuten der Dauerwahl: 52/56 wie das Phasenwort, Regular, gleich breite Ziffern. */
    val Large: TextStyle = style(52, 56, FontWeight.Normal).tabularFigures()
}

/**
 * Typo-Skala aus den Tafeln (designsystem-v3 §2), gelegt auf die M3-Rollen, damit M3-Bauteile sie
 * ohne Zutun lesen. Kein eigener Skalierfaktor: Die Systemschriftgröße wirkt (ab Android 14
 * nichtlinear). Nie kleiner als 15 sp – auch die Rollen, die die Tafeln nicht nennen, stehen auf
 * der nächsten Stufe, damit kein M3-Bauteil unbemerkt kleiner schreibt. Auswahl wechselt nie das
 * Gewicht (TYPO-01): Wahl und Knöpfe sind immer fett.
 */
val AtemTypography = Typography(
    // Phasenwort beim Atmen (ein, halten, aus); die größte Rolle. Zahlen in dieser Größe: AtemNumbers.Large.
    displayLarge = style(52, 56, FontWeight.Bold).asHeading(),
    displayMedium = style(52, 56, FontWeight.Bold).asHeading(),
    // Phasenwort quer und „Pausiert“, das Wort beim Nachspüren.
    displaySmall = style(40, 48, FontWeight.Bold).asHeading(),
    headlineLarge = style(30, 36, FontWeight.Bold).asHeading(),
    // Gruß im Raum, Name auf der Tafel, Titel im Ablauf-Ende.
    headlineMedium = style(30, 36, FontWeight.Bold).asHeading(),
    headlineSmall = style(24, 32, FontWeight.Bold).asHeading(),
    // Titel der Kopfzeile, Abschnittskopf, Titel einer Schicht.
    titleLarge = style(20, 28, FontWeight.Bold).asHeading(),
    // Bandtitel, Frage in den Einstellungen, Zeilentitel.
    titleMedium = style(17, 24, FontWeight.Bold).asHeading(),
    titleSmall = style(15, 20, FontWeight.Bold).asHeading(),
    // Fließtext, Satz unter der Form.
    bodyLarge = style(17, 24, FontWeight.Normal),
    // Metazeile, Teaser, Quelle, Hinweis unter einer Zeile.
    bodyMedium = style(15, 20, FontWeight.Normal),
    bodySmall = style(15, 20, FontWeight.Normal),
    // Knöpfe, Befinden-Wahl.
    labelLarge = style(17, 24, FontWeight.Bold),
    // Marken Studienlage und Lehre, Warnzeile, Beschriftung der Ablauf-Knöpfe.
    labelMedium = style(15, 20, FontWeight.Bold),
    // Abschnittslabel in Versalien (der Aufrufer setzt den Text in Großbuchstaben).
    labelSmall = style(15, 20, FontWeight.Bold).copy(letterSpacing = 0.06.em),
)
