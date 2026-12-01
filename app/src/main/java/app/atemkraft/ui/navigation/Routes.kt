package app.atemkraft.ui.navigation

import app.atemkraft.domain.PatternSpec
import kotlinx.serialization.Serializable

/**
 * Startseite eines der vier Tabs ([TopTab]): Nur diese Routen nehmen Tab-Wechsel und Markierung
 * ([tapTab], [switchTab]) – der Typ hält Push-Seiten dort heraus.
 */
sealed interface TabRoute

/**
 * Type-safe Navigation-Routen. Tabs: Atmen (mit Anlässen und Suche), Eigene, Meditation, Lernen.
 * Push-Seiten mit festem Kopf: Detail, Muster-Editor („Eigenes Muster“), Einstellungen, Logbuch,
 * Glossar, Über, Yoga-Lehre, Programme; Atemlehre und Pranayama (alt) nur im Debug-Build.
 */
@Serializable
object AtmenRoute : TabRoute

/** Tab „Eigene“: Karte „Verlauf“, „Tut mir gut“ und „Eigene Kreationen“ mit „Neues Muster“. */
@Serializable
object EigeneRoute : TabRoute

@Serializable
object MeditationRoute : TabRoute

/** Tab „Lernen“: Figur „Ein Atemzug“, Yoga-Lehre, Zeitstrahl, Begriffe und „Über Atemkraft“ (Seitenkonzept 2026-11-26). */
@Serializable
object LernenRoute : TabRoute

/** Frühere Einzelseite „Pranayama“ – seit 2026-11-26 nur im Debug-Build über die Einstellungen (S8). */
@Serializable
object PranayamaRoute

/** Seite „Programme & Gewohnheiten“ im Tab „Lernen“: Infoseiten ohne Start (SKY, Buteyko, Nasenatmung). */
@Serializable
object ProgramsRoute

/**
 * [focusMeditation]: vom Meditations-Tab geöffnet – springt direkt zur Gruppe „Meditation“.
 */
@Serializable
data class SettingsRoute(val focusMeditation: Boolean = false)

/**
 * Seite „Stimmen“: der Katalog der Stimmen für die Sprachanleitung (aus den Einstellungen und über
 * „Stimme laden ›“ im Blatt „Klang & Stimme“).
 */
@Serializable
object VoicesRoute

/** Logbuch als Push-Seite, erreichbar über die Karte „Verlauf“ im Tab „Eigene“. */
@Serializable
object LogbookRoute

@Serializable
object GlossaryRoute

/** Alle eigenen Kreationen als Liste („Alle 4 ›“ im Tab „Eigene“). */
@Serializable
object OwnCreationsRoute

/** Alle Übungen aus „Tut mir gut“ als Liste („Alle 3 ›“ im Tab „Eigene“). */
@Serializable
object OwnFavoritesRoute

@Serializable
object AboutRoute

/**
 * Frühere Einzelseite „Atemlehre“ – seit 2026-11-26 nur noch im Debug-Build über die Einstellungen
 * (Entscheidung S8). [focus]: Kennung einer Muster-Karte, Karte aufgeklappt.
 */
@Serializable
data class AtemlehreRoute(val focus: String? = null)

/**
 * Seite „Yoga-Lehre“ im Tab „Lernen“ (Atemlehre und Pranayama als eine Seite, Entscheidung S8).
 * [focus]: Kennung einer Muster-Karte (z. B. „langhana“) – Sprung aus Detailseite oder Editor,
 * „Die Muster“ offen und die Karte aufgeklappt oben im Bild.
 */
@Serializable
data class YogaLehreRoute(val focus: String? = null)

/**
 * Detailseite einer Übung. [minutes]: Dauer, mit der die Seite für diesen Einstieg öffnet, statt der
 * Voreinstellung (Willkommenskarte: Resonanz-Atmung „ein paar Minuten“); wird nicht als Anpassung
 * gespeichert. Null = Voreinstellung bzw. die gespeicherte Anpassung.
 */
@Serializable
data class DetailRoute(val exerciseId: String, val minutes: Int? = null)

/**
 * Muster-Editor „Eigenes Muster“. Ohne Argumente ein neues Muster (Tab „Eigene“, Link im
 * Atmen-Tab); [fromDaily]: die Zahlen des Musters des Tages (Stift auf dessen Detailseite);
 * [patternId]: ein gespeichertes Muster bearbeiten (DB-Id, Stift auf seiner Detailseite).
 *
 * [daily] trägt die Zahlen genau des Tagesmusters, das die Detailseite zeigt ([of]): Die
 * Detailseite löst es einmal auf, über Mitternacht oder nach „Neu generieren“ wäre ein erneutes
 * Nachschlagen im Editor ein anderes Muster. Fehlt es (alte Route), gilt das aktuelle Tagesmuster.
 *
 * [restoreDraft]: den Entwurf einer beendeten Activity weiter bearbeiten (`EditorDrafts`, F-01); ist
 * keiner mehr da, ein neues Muster.
 */
@Serializable
data class PatternEditorRoute(
    val patternId: Long? = null,
    val fromDaily: Boolean = false,
    val daily: String? = null,
    val restoreDraft: Boolean = false,
) {
    /** Die mitgegebenen Zahlen des Tagesmusters; null, wenn keine oder unlesbare mitkamen. */
    fun dailySpec(): PatternSpec? {
        val parts = daily?.split(SEPARATOR) ?: return null
        if (parts.size != FIELDS) return null
        val numbers = parts.take(FIELDS - 1).map { it.toDoubleOrNull() ?: return null }
        val activating = parts.last().toBooleanStrictOrNull() ?: return null
        return PatternSpec(
            inhale = numbers[0],
            holdFull = numbers[1].takeIf { it > 0.0 },
            exhale = numbers[2],
            holdEmpty = numbers[3].takeIf { it > 0.0 },
            activating = activating,
        )
    }

    companion object {
        private const val SEPARATOR = ","
        private const val FIELDS = 5

        /** Editor mit den Zahlen von [spec], dem angezeigten Muster des Tages (Halten ohne = 0). */
        fun of(spec: PatternSpec) = PatternEditorRoute(
            fromDaily = true,
            daily = listOf(spec.inhale, spec.holdFull ?: 0.0, spec.exhale, spec.holdEmpty ?: 0.0, spec.activating)
                .joinToString(SEPARATOR),
        )
    }
}
