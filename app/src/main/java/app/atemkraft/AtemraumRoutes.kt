package app.atemkraft

import app.atemkraft.domain.BodyLayer
import app.atemkraft.ui.editor.EditorBack
import app.atemkraft.ui.einstellungen.EinstellungenTeil
import app.atemkraft.ui.einstellungen.SicherungBack
import app.atemkraft.ui.einstellungen.StimmenBack
import app.atemkraft.ui.einstellungen.UeberBack
import app.atemkraft.ui.meins.LogbuchBack
import app.atemkraft.ui.meins.MeinsBack
import app.atemkraft.ui.raum.PlaceholderBack
import app.atemkraft.ui.tafel.TafelBack
import app.atemkraft.ui.wissen.WissenBack
import kotlinx.serialization.Serializable

// Routen der Schale „Atemraum“ (docs/konzept/navigation.md): eine Stelle für alle
// Ziele des NavHost in [AtemraumApp]. Argumente sind Text oder Zahlen (keine Enum-Serializer in den Routen);
// unbekannte Werte gelten als Grundzustand (CODE-05).

/** Start und Ziel jedes Wegs (N1): der Raum. */
@Serializable
object RaumRoute

/**
 * „Alle Übungen“ (RN-13, Ebene 1): aus „Mehr“ ([fromMore], Zurück öffnet Mehr wieder, NF6) und aus dem Fuß von
 * RN-2. [anlass] (Name einer `Situation`, für „Anlass: Wach“ aus RN-17 und Wege aus Wissen) und [order] (Name
 * einer `UebungenOrder`) wirken beim Öffnen; unbekannte Werte gelten als Grundzustand (CODE-05).
 */
@Serializable
data class UebungenRoute(val fromMore: Boolean = false, val anlass: String? = null, val order: String? = null)

/**
 * Yoga-Lehre, ihr Inhalt (RN-38; aus Wissen, Körper, Tafel, „Alle Übungen“ und Begriffen, [openLore]): je Kapitel ein Band.
 * [back] Name eines `WissenBack`: die Seite darunter. Es liegt höchstens ein Inhalt im Stapel (ein Verweis führt zu ihm zurück).
 */
@Serializable
data class LehreRoute(val back: String = WissenBack.WISSEN.name)

/**
 * Ein Kapitel der Yoga-Lehre (2026-12-04, Eigentümer 2026-12-03: die lange Seite in Kapitel geteilt), immer über ihrem Inhalt
 * ([LehreRoute]), Zurück heißt „Zurück zur Yoga-Lehre“. [chapter]: Kennung aus `YogaLehre.anchors` (unbekannt: das erste,
 * CODE-05). [focus]: eine Muster-Karte (aus der Tafel), einmal aufgeklappt und nach oben geholt; sonst steht das Kapitel an
 * seiner Lesestelle (`LehreReading`). Es liegt höchstens ein Kapitel im Stapel: „Nächstes Kapitel ›“ tritt an seine Stelle.
 */
@Serializable
data class LehreKapitelRoute(val chapter: String, val focus: String? = null)

/**
 * Begriffe (RN-56, aus Wissen, der Yoga-Lehre, „Über“ oder „Alle Begriffe ›“ im Begriff-Blatt einer Tafel, [openReading]).
 * [focus]: der ganze Name eines Begriffs (`GlossaryTerm.name`), einmal aufgeklappt und nach oben geholt; unbekannt oder null:
 * die Seite von oben, keiner offen (CODE-05). [back] Name eines `WissenBack`: die Seite darunter.
 */
@Serializable
data class BegriffeRoute(val focus: String? = null, val back: String = WissenBack.WISSEN.name)

/**
 * Wissen (RN-7, Ebene 1 aus „Mehr“; aus dem Blatt Studienlage einer Tafel „Wie sicher ist das Wissen? ›“). [back] Name
 * eines `WissenBack` (wie Zurück heißt; unbekannt = Raum, CODE-05): aus „Mehr“ öffnet Zurück Mehr wieder (NF6).
 */
@Serializable
data class WissenRoute(val back: String = WissenBack.MORE.name)

/**
 * Körper (RN-8, RN-10, aus Wissen, „Am Körper“ der Tafel, der Yoga-Lehre oder den Begriffen, [openReading]): [region] Name einer `BodyRegion` (null oder
 * unbekannt: Brust & Zwerchfell), [layer] Name einer `BodyLayer` (unbekannt: Anatomie), [detail] öffnet das Zonen-Blatt
 * (RN-9) einmal („Der Körper beim Atmen“). [back] Name eines `WissenBack`: die Seite darunter ([openReading]).
 */
@Serializable
data class KoerperRoute(
    val region: String? = null,
    val layer: String = BodyLayer.ANATOMY.name,
    val detail: Boolean = false,
    val back: String = WissenBack.WISSEN.name,
)

/**
 * Tafel einer Übung (RN-3, Ebene 1 aus dem Raum, Ebene 2 aus „Alle Übungen“): [exerciseId] eingebaut oder eigenes
 * Muster („muster-7“), [back] Name eines `TafelBack` (wie Zurück heißt; unbekannt = Raum, CODE-05), [title] der Name
 * für Kopf und `paneTitle`, solange die Übung lädt (SA-28). [adjust] öffnet das Blatt „Anpassen“ einmal (vom Ende
 * einer Übung, RN-21 #ende, KL-7). Eine Tafel ersetzt die oberste Tafel ([openTafel], keine Tafel-Ketten); nur „Ganze Tafel ›“
 * aus einer Lese-Seite legt sich über deren Lesestelle ([openPlateOver]). [fromBelow]: aus „Unter der
 * Form“ (Lasche, Blätter des Raums) – die Tafel wächst von unten herein und geht nach unten weg (G9, navigation.md §2).
 */
@Serializable
data class TafelRoute(
    val exerciseId: String,
    val back: String = TafelBack.ROOM.name,
    val title: String? = null,
    val adjust: Boolean = false,
    val fromBelow: Boolean = false,
)

/**
 * „Stille einrichten“ (RN-23): aus „Lieber nur Stille“ im Raum, dem Fuß von RN-2, „Stille einrichten“
 * in RN-44, dem Shortcut „Meditation“, aus „Tut mir gut“ in Meins und aus dem Eintrag einer Stille im Logbuch;
 * „Stille beginnen“ führt zurück in den Raum und beginnt dort. [fromMore]: aus „Mehr“, Zurück öffnet Mehr wieder (NF6);
 * [back] (Name eines [PlaceholderBack]) nennt Zurück „Zurück zu Meins“ bzw. „Zurück zum Logbuch“. [fromBelow]: aus „Lieber nur
 * Stille“ (unter der Form, im Blatt „Wie ist dir gerade?“) – die Seite kommt von unten und geht nach unten weg (G9).
 */
@Serializable
data class StilleRoute(val fromMore: Boolean = false, val back: String? = null, val fromBelow: Boolean = false)

/**
 * Stimmen (RN-33, Ebene 2): aus den Einstellungen („Stimmen ›“) und aus „Klang & Stimme“ der Stille (RN-33b, „Stimme laden ›“).
 * [back] Name eines `StimmenBack` (wie Zurück heißt; unbekannt = Einstellungen, CODE-05); aus der Stille wird eine geladene
 * Stimme gleich gewählt („Laden = Wählen“), Zurück öffnet „Klang & Stimme“ wieder.
 */
@Serializable
data class StimmenRoute(val back: String = StimmenBack.SETTINGS.name)

/** Erinnerung (RN-34, RN-54, Ebene 2 aus den Einstellungen). Ziel und Wege in `EinstellungenWege.kt`. */
@Serializable
object ErinnerungRoute

/**
 * Sicherung (RN-35, RN-55): Ebene 2 aus den Einstellungen („Sicherung ›“, „Vorher in eine Datei sichern“ in RN-57) und aus
 * Meins („Als Datei sichern“, RN-55b); aus dem Logbuch („Vorher als Datei sichern ›“, RN-55c) obenauf, Zurück zum Logbuch.
 * [back] Name eines `SicherungBack` (wie Zurück heißt; unbekannt = Einstellungen, CODE-05). Ziel und Wege in
 * `EinstellungenWege.kt`.
 */
@Serializable
data class SicherungRoute(val back: String = SicherungBack.SETTINGS.name)

/**
 * Über (RN-36): Ebene 2 aus den Einstellungen („Über Atemkraft ›“), Ebene 1 aus „Mehr“ (Zurück öffnet Mehr wieder, NF6).
 * [back] Name eines `UeberBack` (unbekannt = Einstellungen, CODE-05). Ziel und Wege in `EinstellungenWege.kt`.
 */
@Serializable
data class UeberRoute(val back: String = UeberBack.SETTINGS.name)

/**
 * Unterseite der Einstellungen (Ebene 2; Entscheid des Eigentümers 2026-12-05 „Rest auf Unterseiten“): „Beim Atmen“ oder „In der
 * Stille“. [teil] Name eines `EinstellungenTeil` (unbekannt = Beim Atmen, CODE-05). Ziel und Wege in `EinstellungenWege.kt`.
 */
@Serializable
data class EinstellungenTeilRoute(val teil: String = EinstellungenTeil.ATMEN.name)

/**
 * Einstellungen (RN-11, RN-50, RN-57, Ebene 1 aus „Mehr“); [fromMore]: Zurück öffnet Mehr wieder
 * (NF6). Ziel und Wege in `EinstellungenWege.kt`.
 */
@Serializable
data class EinstellungenRoute(val fromMore: Boolean = true)

/**
 * „Meins“ (RN-6, Ebene 1): aus „Mehr“ (Zurück öffnet Mehr wieder, NF6), aus „Alles in Meins ›“ in „Tut mir gut“ im
 * Raum und aus „Alle Übungen“. [back] Name eines `MeinsBack` (wie Zurück heißt; unbekannt = Raum, CODE-05).
 */
@Serializable
data class MeinsRoute(val back: String = MeinsBack.ROOM.name)

/**
 * Logbuch (RN-29, Ebene 2 aus Meins): [entryId] öffnet einmal das Blatt dieses Eintrags (RN-30; aus „Zuletzt geübt“
 * in Meins und auf der Tafel), [NO_ENTRY] keins. [back] Name eines `LogbuchBack` (Meins oder die Tafel). Es liegt
 * höchstens ein Logbuch im Stapel ([openLogbuch]).
 */
@Serializable
data class LogbuchRoute(val entryId: Long = NO_ENTRY, val back: String = LogbuchBack.MINE.name) {
    companion object {
        /** Kein Eintrag offen. */
        const val NO_ENTRY = -1L
    }
}

/**
 * Muster-Editor (RN-27, Werkzeug): [patternId] bearbeitet ein gespeichertes Muster ([NEW] = keins), [daily] ist die
 * Folge des Musters des Tages in Textform (`FreePattern.toCompact`) als Ausgangspunkt eines Entwurfs, ohne beides ein
 * neues Muster (4·6); mit [start] beginnt es mit dem Blatt „Startpunkt“ über einem leeren Editor (RN-52, „Neues Muster“
 * in Meins). [restoreDraft] öffnet den Entwurf einer beendeten Activity wieder („Weiter bearbeiten“ in der Nachfrage der
 * Schale, F-01). [back] Name eines `EditorBack` (wie Zurück heißt; unbekannt = Meins, CODE-05), [title] der Name des
 * Musters beim Laden bzw. der Tafel, von der der Editor kam („Zurück zur Tafel von …“). Es liegt höchstens ein Editor im
 * Stapel ([openEditor]).
 */
@Serializable
data class EditorRoute(
    val patternId: Long = NEW,
    val daily: String? = null,
    val back: String = EditorBack.MINE.name,
    val title: String? = null,
    val start: Boolean = false,
    val restoreDraft: Boolean = false,
) {
    companion object {
        /** Kein gespeichertes Muster: ein Entwurf. */
        const val NEW = -1L
    }
}
