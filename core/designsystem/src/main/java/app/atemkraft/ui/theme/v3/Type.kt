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
 * Große Zahlen (TYPO-04, Entscheid des Eigentümers 2026-12-05): eigene Stile neben den M3-Rollen, mit gleich breiten Ziffern
 * und in Regular – fett gesetzt wirkte eine große Zahl wie ein Ausruf neben dem ruhigen Bild. Das Phasenwort darf fett
 * bleiben (`displayLarge`).
 */
object AtemNumbers {
    /** Countdown, Zeit in der Stille, Minuten der Dauerwahl: 45/52 wie das Phasenwort, Regular, gleich breite Ziffern. */
    val Large: TextStyle = style(45, 52, FontWeight.Normal).tabularFigures()
}

/**
 * Schrift „Material-nah“ (Entscheid des Eigentümers 2026-12-05, DECISIONS; STYLEGUIDE §3.1): Atkinson Hyperlegible auf den
 * M3-Rollen in Größen nahe M3, ohne eigenen Skalierfaktor – die Systemschriftgröße wirkt (ab Android 14 nichtlinear), bis 2,0
 * ohne Wortbruch. Vorher stand alles zwischen 15 und 17 sp und unterschied sich nur über Fettdruck; jetzt trägt die Größe die
 * Ordnung, und es gibt eine echte Stufe unter dem Fließtext. **Nie kleiner als 12 sp**: Auch die Rollen, die die Tabelle nicht
 * nennt, stehen auf einer Stufe der Skala, damit kein M3-Bauteil unbemerkt kleiner schreibt.
 *
 * Skala (sp/Zeile): 45/52 Phasenwort · 36/44 Phasenwort quer · 24/32 Gruß, Name der Tafel · 20/28 Seitenkopf · 16/24
 * Abschnittskopf, Zeilentitel, Fließtext · 15/20 Knopf, Wahl · 14/20 Meta, Frage · 13/18 klein · 12/16 Gruppenlabel.
 * Höchstens vier Größen je Bild (Raum und Atmen drei; Gate `GROESSEN`).
 *
 * **Fett nur für Seitenkopf, Abschnittskopf, Zeilentitel, Hauptaktion** (und das Phasenwort, Gate `FETT`); ab 24 sp Regular,
 * dort trägt die Größe. Auswahl wechselt nie das Gewicht (TYPO-01): Eine Wahl ist immer Regular, gewählt zeigt der Glut-Rand.
 */
val AtemTypography = Typography(
    // Phasenwort beim Atmen (ein, halten, aus); die größte Rolle, darf fett bleiben. Zahlen in dieser Größe: AtemNumbers.Large.
    displayLarge = style(45, 52, FontWeight.Bold).asHeading(),
    displayMedium = style(45, 52, FontWeight.Bold).asHeading(),
    // Phasenwort quer und „Pausiert“, das Wort beim Nachspüren.
    displaySmall = style(36, 44, FontWeight.Bold).asHeading(),
    // Gruß im Raum, Name auf der Tafel, Titel im Ablauf-Ende, große Uhrzeit: Regular, die Größe trägt.
    headlineLarge = style(24, 32, FontWeight.Normal).asHeading(),
    headlineMedium = style(24, 32, FontWeight.Normal).asHeading(),
    headlineSmall = style(24, 32, FontWeight.Normal).asHeading(),
    // Seitenkopf: Titel der Kopfzeile und einer Schicht.
    titleLarge = style(20, 28, FontWeight.Bold).asHeading(),
    // Abschnittskopf (eine Art für alle Seiten: `SectionHeader`, `BandHeader`).
    titleMedium = style(16, 24, FontWeight.Bold).asHeading(),
    // Zwischenkopf in Lese-Seiten und hervorgehobener Name (Kurzform einer Studie). Zeilentitel einer Liste (`ListRow`, `ExerciseRow`,
    // `AdjustStepRow`, `Disclosure`) stehen seit 2026-12-05 in `bodyLarge` Regular (Gate `FETT`).
    titleSmall = style(16, 24, FontWeight.Bold).asHeading(),
    // Fließtext, Satz unter der Form, Titel einer Listen-, Schalter- oder Verweiszeile und eines Aufklappers.
    bodyLarge = style(16, 24, FontWeight.Normal),
    // Meta, Frage, Teaser, Marken (Studienlage, Lehre, Warnzeile), Hinweis unter einer Zeile.
    bodyMedium = style(14, 20, FontWeight.Normal),
    // Klein: Quelle, Fuß, Geste unter einem Ablauf-Knopf.
    bodySmall = style(13, 18, FontWeight.Normal),
    // Knopf der Hauptaktion (Glut).
    labelLarge = style(15, 20, FontWeight.Bold),
    // Wahl, Segment, Zweitknopf, Ablauf-Knopf: Regular, gewählt zeigt der Glut-Rand.
    labelMedium = style(15, 20, FontWeight.Normal),
    // Gruppenlabel in Versalien (der Aufrufer setzt den Text in Großbuchstaben), leise in `Text3`.
    labelSmall = style(12, 16, FontWeight.Bold).copy(letterSpacing = 0.06.em),
)
