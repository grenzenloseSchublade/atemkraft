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

    /** Ablauf: so lange ohne Berührung, bis Ruhe-Ansicht oder „Beim Atmen dunkel“ kommen (RN-19, sinne §7). */
    val FlowIdle = 5_000

    /** Ruhe-Ansicht: Kopf, Führung und Kacheln blenden langsam aus (wie `Motion.CalmFade` in 2.11). */
    val CalmFade = 500

    /** Atmen (G7): So lange steht der Hinweis der Phase („durch die Nase“), dann verblasst er; mit Bedienhilfe bleibt er. */
    val PhaseHint = 2_000

    /** Nachklang: So lange atmet die Form nach dem Ende aus (RN-21, wie `Motion.Afterglow` in 2.11). */
    val Afterglow = 18_000

    /** Nachklang bei „Bewegung reduzieren“: Die Form steht so lange (wie `Motion.AfterglowStill`). */
    val AfterglowStill = 5_000

    /**
     * Suche: So lange muss die Eingabe stehen, bis die Trefferzahl sich ansagt (eine Ansage je
     * Zustandswechsel, nicht je Buchstabe; wie `Motion.SearchStatusSettle` in 2.11).
     */
    val SearchStatusSettle = 600

    /** Aufklapper: der Pfeil dreht sich (Tafel RN-16 „Phasen anpassen“, „Mehr dazu“). */
    val Disclosure = 200

    /**
     * Editor: So lange muss ein bestehendes Muster unverändert stehen, bis es sich selbst speichert (ein Zug an der
     * Kurve schreibt einmal, nicht je Raste; wie `Motion.AutoSaveSettle` in 2.11, MUSTER-14).
     */
    val AutoSaveSettle = 800L
}
