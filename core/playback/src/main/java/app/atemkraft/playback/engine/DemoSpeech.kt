package app.atemkraft.playback.engine

/**
 * Stimme der Einführung „Erst zeigen“ (Eigentümer 2026-12-09): [open] lädt die Stimme, [say] spricht eine Zeile (false = nicht
 * gesprochen, etwa weil sie noch lädt oder ein Anruf den Ton hält), [close] gibt sie frei. Ob sie spricht, entscheidet „Führen mit“
 * (`speakPhases`); ohne Stimme bleibt es bei Zeile und Ansage. [NONE] spricht nie (Tests, Szenen).
 */
interface DemoSpeech {
    fun open()

    fun say(text: String): Boolean

    fun close()

    companion object {
        val NONE: DemoSpeech = object : DemoSpeech {
            override fun open() = Unit

            override fun say(text: String): Boolean = false

            override fun close() = Unit
        }
    }
}
