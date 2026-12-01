package app.atemkraft.domain

import app.atemkraft.domain.FreePhaseType.HOLD
import app.atemkraft.domain.FreePhaseType.IN
import app.atemkraft.domain.FreePhaseType.OUT
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Eingefrorene Namen (docs/spec/v3-migration.md §1): Diese Werte stehen auf Geräten in Datenbank,
 * Einstellungen und Sicherung. Wer einen davon ändert, verwaist Logbuch-Einträge, verfälscht alte
 * Einstellungen oder lässt die App heruntergeladene Stimmen löschen. Ein roter Test hier heißt:
 * Änderung zurücknehmen, nicht die Liste anpassen.
 */
class FrozenNamesTest {

    @Test
    fun `Enum-Namen und -Reihenfolgen eingefroren`() {
        // Unter ihrem Namen in Datenbank und Sicherung (CODE-05).
        assertEquals(listOf("DOWNREGULATE", "UPREGULATE", "BALANCE", "FUNCTIONAL"), BreathingFamily.entries.map { it.name })
        assertEquals(listOf("BREATHING", "MEDITATION"), SessionKind.entries.map { it.name })
        assertEquals(listOf("CALMER", "SAME", "RESTLESS", "MORE_AWAKE", "MORE_TIRED"), Feeling.entries.map { it.name })
        // Name und – für die Alt-Schlüssel bis 1.6.5 – Reihenfolge (ordinal) in den Einstellungen.
        assertEquals(listOf("OFF", "CUES", "CONTINUOUS"), SoundMode.entries.map { it.name })
        assertEquals(listOf("SOFT", "MEDIUM", "STRONG"), TransitionEmphasis.entries.map { it.name })
        assertEquals(listOf("QUIET", "MEDIUM", "LOUD"), ToneVolume.entries.map { it.name })
        assertEquals(listOf("TIMED", "FREE"), MeditationMode.entries.map { it.name })
    }

    @Test
    fun `Kennungen, freie Folge und Stimmen-Ordner eingefroren`() {
        assertEquals(
            listOf("muster-des-tages", "muster-entwurf", "meditation", "muster-"),
            listOf(ExerciseIds.DAILY, ExerciseIds.DRAFT, ExerciseIds.MEDITATION, ExerciseIds.SAVED_PREFIX),
        )
        assertEquals("muster-7", ExerciseIds.saved(7))
        assertEquals(7L, ExerciseIds.savedIdOf("muster-7"))

        val compact = "in:4,hold:1,out:6"
        val pattern = FreePattern(listOf(FreePhase(IN, 4), FreePhase(HOLD, 1), FreePhase(OUT, 6)))
        assertEquals(compact, pattern.toCompact())
        assertEquals(pattern, FreePattern.parse(compact))

        // Ordner unter files/tts/: Ein unbekannter Ordner wird beim Start gelöscht (bis 130 MB).
        assertEquals(
            listOf(
                "thorsten" to "vits-piper-de_DE-thorsten-high",
                "miro" to "vits-piper-de_DE-miro-high",
                "dii" to "vits-piper-de_DE-dii-high",
                "kerstin" to "vits-piper-de_DE-kerstin-low",
                "ramona" to "vits-piper-de_DE-ramona-low",
                "eva" to "vits-piper-de_DE-eva_k-x_low",
            ),
            VoiceCatalog.all.map { it.id to it.dirName },
        )
    }
}
