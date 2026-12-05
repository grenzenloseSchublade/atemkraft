package app.atemkraft.data

import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.BreathFormNames
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType.HOLD
import app.atemkraft.domain.FreePhaseType.IN
import app.atemkraft.domain.FreePhaseType.OUT
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.SessionKind
import app.atemkraft.domain.SoundMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.domain.TransitionEmphasis
import app.atemkraft.domain.Vayu
import app.atemkraft.domain.VoiceCatalog
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import app.atemkraft.ui.wissen.KoerperUiState
import app.atemkraft.ui.wissen.LehreFocus
import app.atemkraft.ui.wissen.WissenBack
import app.atemkraft.ui.wissen.koerperInitial
import app.atemkraft.ui.wissen.lehreFocusOf
import app.atemkraft.ui.wissen.vayuOf
import app.atemkraft.ui.wissen.wissenBackOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Eingefrorene Namen (docs/spec/v3-migration.md §1, CODE-05) an einer Stelle: Diese Werte stehen auf Geräten in Datenbank,
 * Einstellungen, Sicherung und Routen. Wer einen davon ändert, verwaist Logbuch-Einträge, verfälscht alte Einstellungen, lässt
 * eine gewählte Figur still zurückfallen oder die App heruntergeladene Stimmen löschen. Ein unbekannter Wert gilt als Vorgabe,
 * nie als Fehler. Ein roter Test hier heißt: Änderung zurücknehmen, nicht die Liste anpassen. Die Schlüssel und Standardwerte
 * der Einstellungen friert `SettingsMigrationTest` ein, die Spalten der Datenbank `DatabaseMigrationTest`.
 */
class EingefroreneNamenTest {

    @Test
    fun `Eingefrorene Namen, Unbekanntes gilt als Vorgabe`() {
        // Enums unter ihrem Namen in Datenbank und Sicherung; für die Alt-Schlüssel bis 1.6.5 auch in ihrer Reihenfolge (ordinal).
        assertEquals(listOf("DOWNREGULATE", "UPREGULATE", "BALANCE", "FUNCTIONAL"), BreathingFamily.entries.map { it.name })
        assertEquals(listOf("BREATHING", "MEDITATION"), SessionKind.entries.map { it.name })
        assertEquals(listOf("CALMER", "SAME", "RESTLESS", "MORE_AWAKE", "MORE_TIRED"), Feeling.entries.map { it.name })
        assertEquals(listOf("OFF", "CUES", "CONTINUOUS"), SoundMode.entries.map { it.name })
        assertEquals(listOf("SOFT", "MEDIUM", "STRONG"), TransitionEmphasis.entries.map { it.name })
        assertEquals(listOf("QUIET", "MEDIUM", "LOUD"), ToneVolume.entries.map { it.name })
        assertEquals(listOf("TIMED", "FREE"), MeditationMode.entries.map { it.name })

        // Kennungen der eingebauten Übungen: in Logbuch, Markierungen, Anpassungen (`iv_<id>_…`), Bestätigungen, Sicherung und im
        // Shortcut „Zuletzt geübt“. Eine neue Übung kommt dazu; eine bestehende Kennung ändert sich nie.
        assertEquals(
            setOf(
                "resonanz", "cyclic-sighing", "physiological-sigh", "4-7-8", "bhramari", "zwerchfell", "sitali",
                "ujjayi", "viloma-aus", "wim-hof", "feueratmung", "box-4-4-4-4", "nadi-shodhana", "sky", "viloma-ein",
                "dirgha", "lippenbremse", "walking-breath", "buteyko", "nasenatmung",
            ),
            BuiltInExercises.all.map { it.id }.toSet(),
        )
        // Keine Kennung doppelt: Logbuch, Anpassungen (`iv_<id>_…`) und Bestätigungen hängen an ihr.
        val ids = BuiltInExercises.all.map { it.id }
        assertEquals("doppelte Kennung: ${ids.groupBy { it }.filterValues { it.size > 1 }.keys}", ids.toSet().size, ids.size)
        assertEquals(
            listOf("muster-des-tages", "muster-entwurf", "meditation", "muster-"),
            listOf(ExerciseIds.DAILY, ExerciseIds.DRAFT, ExerciseIds.MEDITATION, ExerciseIds.SAVED_PREFIX),
        )
        assertEquals("muster-7", ExerciseIds.saved(7))
        assertEquals(7L, ExerciseIds.savedIdOf("muster-7"))

        // Freie Folge in Datenbank und Sicherung.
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

        // Atemfiguren (`breath_form_name`): Die Sicherung prüft gegen dieselbe Liste; Unbekanntes gilt als Glut-Welle – so liest
        // auch eine ältere Version die Glutkugel (2026-12-05, neuer Wert hinten angefügt).
        assertEquals(listOf("EMBER_WAVE", "LIGHT_PEBBLE", "CURVE_PEN", "EMBER_BALL"), BreathFormStyle.entries.map { it.name })
        assertEquals(BreathFormNames.all, BreathFormStyle.entries.map { it.name })
        assertEquals(BreathFormStyle.LIGHT_PEBBLE, breathFormStyleOf("LIGHT_PEBBLE"))
        assertEquals(BreathFormStyle.EMBER_BALL, breathFormStyleOf("EMBER_BALL"))
        assertEquals(BreathFormStyle.EMBER_WAVE, breathFormStyleOf(null))
        assertEquals(BreathFormStyle.EMBER_WAVE, breathFormStyleOf("GLUT"))

        // Routenwerte (Zustand der Activity, Prozesstod): Unbekanntes führt zur Vorgabe, nie zu einer leeren Seite.
        assertNull(BodyRegion.fromName("KOPF"))
        assertEquals(BodyLayer.ANATOMY, BodyLayer.fromName("unbekannt"))
        assertEquals(BodyLayer.ENERGETICS, BodyLayer.fromName("ENERGETICS"))
        assertEquals(KoerperUiState(BodyRegion.CHEST_DIAPHRAGM, BodyLayer.ANATOMY, sheetOpen = true), koerperInitial("LUNGE", "AURA", detail = true))
        assertEquals(KoerperUiState(BodyRegion.BELLY, BodyLayer.ENERGETICS, sheetOpen = false), koerperInitial("BELLY", "ENERGETICS", detail = false))
        assertEquals(WissenBack.MORE, wissenBackOf("MORE"))
        assertEquals(WissenBack.ROOM, wissenBackOf("IRGENDWO"))
        assertEquals(LehreFocus(), lehreFocusOf("gibt-es-nicht"))
        assertEquals(Vayu.APANA, vayuOf("APANA"))
        assertEquals(Vayu.PRANA, vayuOf("WIND"))
    }
}
