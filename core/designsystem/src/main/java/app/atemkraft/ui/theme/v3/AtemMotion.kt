package app.atemkraft.ui.theme.v3

/**
 * Bewegungs-Tokens des Designsystems „Atemraum“ (MOTION-04): Dauern in ms. „Bewegung reduzieren“
 * (Systemeinstellung, `rememberReduceMotion`) hält jede Figur an und überspringt Übergänge.
 */
object AtemMotion {
    /** Schicht und Seitenwechsel: Hinein- und Hinausgleiten. */
    val NavPush = 300

    /** Atemfigur: vom Atmen in die Stille und zurück (legt sich hin, richtet sich auf). */
    val FormSettle = 1_200
}
