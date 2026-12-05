package app.atemkraft.domain

/**
 * Die gespeicherten Namen der vier Atemfiguren (`breath_form_name`, Entscheidung 2026-12-01; `EMBER_BALL`, die Glutkugel, seit
 * 2026-12-05): die Enum-Namen von `BreathFormStyle` in `:core:designsystem`, hier ohne die Figuren selbst, damit die Daten
 * (Sicherung) einen Namen prüfen können, ohne die Oberfläche zu kennen. Eingefroren wie die Schlüssel (CODE-05); neue Namen
 * kommen nur hinten dazu. Eine ältere Version kennt einen neueren Namen nicht und verwirft ihn (Einstellung und Sicherung): Sie
 * zeigt dann die Glut-Welle. `EingefroreneNamenTest` hält beide Listen gleich.
 */
object BreathFormNames {
    val all: List<String> = listOf("EMBER_WAVE", "LIGHT_PEBBLE", "CURVE_PEN", "EMBER_BALL")
}
