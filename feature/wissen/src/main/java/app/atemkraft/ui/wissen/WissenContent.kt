package app.atemkraft.ui.wissen

import androidx.compose.runtime.Immutable
import app.atemkraft.data.Atlas
import app.atemkraft.data.AtlasZone
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.BodyLayer
import app.atemkraft.domain.BodyRegion

/**
 * Woher eine Seite des Wissens kam und wie Zurück heißt (Name in der Route; unbekannt = der Raum, CODE-05): offenes
 * „Mehr“ (NF6), der Raum, Wissen, eine Tafel, „Alle Übungen“, Meins, das Logbuch, der Muster-Editor, die Einstellungen,
 * „Über“ („Begriffe“ aus Gesundheit und Haftung, RN-36) oder eine Lese-Seite darunter (Yoga-Lehre samt Kapitel, Körper,
 * Begriffe) – die Seite, die darunter liegt. Lese-Seiten legen sich obenauf, damit Zurück an die Lesestelle führt
 * (navigation N2, 2026-12-04); welche schon offen ist, dorthin führt ein Verweis zurück (die Schale).
 */
enum class WissenBack { MORE, ROOM, WISSEN, PLATE, LIST, MINE, LOG, EDITOR, SETTINGS, ABOUT, LORE, BODY, TERMS }

/** [WissenBack] aus seinem Namen; unbekannt oder leer: der Raum (CODE-05). */
fun wissenBackOf(name: String?): WissenBack = WissenBack.entries.firstOrNull { it.name == name } ?: WissenBack.ROOM

/**
 * Eine Übung unter „Setzt hier an“ (nie „wirkt hier“, vision Regel 5): [id] und ganzer [name] (Tafel, TalkBack), [label]
 * das Wort der Pille ohne Klammer („Nadi Shodhana“, RN-8b), [intense] bei intensiven Übungen (Feueratmung).
 */
@Immutable
data class ZoneExercise(val id: String, val name: String, val label: String, val intense: Boolean)

/** Eine Zone mit ihren Inhalten aus dem Atlas und den aufgelösten Übungen, in der Reihenfolge des Atlas. */
@Immutable
data class KoerperZone(val zone: AtlasZone, val exercises: List<ZoneExercise>)

/** Die Zone [region] mit ihren Übungen; Übungen, die es nicht (mehr) gibt, fallen weg. */
fun koerperZone(region: BodyRegion): KoerperZone {
    val zone = Atlas.zone(region)
    return KoerperZone(zone, zone.exerciseIds.mapNotNull(::zoneExercise))
}

/** Die eingebaute Übung [id] als Verweis; null, wenn es sie nicht gibt. */
fun zoneExercise(id: String): ZoneExercise? = BuiltInExercises.all.firstOrNull { it.id == id }?.let { e ->
    ZoneExercise(e.id, e.name, shortExerciseName(e.name), e.caution)
}

/** Der Name ohne Klammer am Ende („Nadi Shodhana (Wechselatmung)“ → „Nadi Shodhana“), wie die Pillen der Tafeln. */
fun shortExerciseName(name: String): String = BRACKET.find(name)?.let { name.substring(0, it.range.first).trim() } ?: name

/** Das Wort aus der Klammer am Ende („Wechselatmung“), sonst null. */
fun bracketWord(name: String): String? = BRACKET.find(name)?.groupValues?.get(1)

/** Die Klammer am Ende eines Namens: „Nadi Shodhana (Wechselatmung)“. */
private val BRACKET = Regex("""\s*\(([^()]+)\)\s*$""")

/**
 * Was die Körper-Seite zeigt (RN-8, RN-10; Seitenzustand, flüchtig, adr §4): die gewählte Zone [region], die Schicht
 * [layer] und ob das Zonen-Blatt „Was hier passiert“ (RN-9) offen ist ([sheetOpen]).
 */
@Immutable
data class KoerperUiState(
    val region: BodyRegion = Atlas.defaultRegion,
    val layer: BodyLayer = BodyLayer.ANATOMY,
    val sheetOpen: Boolean = false,
)

/**
 * Der Anfangszustand aus der Route (`KoerperRoute`): Zone [region] (unbekannt oder null: Brust & Zwerchfell, wie 2.11 beim
 * Zwerchfell), Schicht [layer] (unbekannt: Anatomie) und [detail], das das Zonen-Blatt einmal öffnet (CODE-05).
 */
fun koerperInitial(region: String?, layer: String?, detail: Boolean): KoerperUiState = KoerperUiState(
    region = BodyRegion.fromName(region) ?: Atlas.defaultRegion,
    layer = BodyLayer.fromName(layer),
    sheetOpen = detail,
)
