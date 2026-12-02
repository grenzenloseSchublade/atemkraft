package app.atemkraft.domain

/**
 * Die gespeicherten Namen der drei Atemfiguren (`breath_form_name`, Entscheidung 2026-12-01): die Enum-Namen von
 * `BreathFormStyle` in `:core:designsystem`, hier ohne die Figuren selbst, damit die Daten (Sicherung) einen Namen prüfen
 * können, ohne die Oberfläche zu kennen. Eingefroren wie die Schlüssel (CODE-05); `BreathFormStyleNamesTest` hält beide
 * Listen gleich.
 */
object BreathFormNames {
    val all: List<String> = listOf("EMBER_WAVE", "LIGHT_PEBBLE", "CURVE_PEN")
}
