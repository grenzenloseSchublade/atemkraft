package app.atemkraft.ui.uebungen

import androidx.compose.runtime.Immutable
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.Situations
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.ExerciseFilters
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.breathShapeOf
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.playback.engine.SessionPlanFactory
import java.text.Normalizer

/** Wonach die ganze Liste geordnet ist („Ordnen nach“, RN-13); „Körper“ kommt mit der Scheibe Wissen/Körper. */
enum class UebungenOrder { FAMILY, SHAPE, AZ }

/**
 * Eine Zeile der Liste (Tafel `.au-ueb`): die Übung, wie ein Tipp auf ▶ sie startet – [seconds],
 * [openEnded] und [rhythm] sind mit der gespeicherten Anpassung gerechnet. [startable] false bei
 * Gewohnheiten (keine Sitzung, kein ▶, keine Kurve); [own] bei eigenen Mustern.
 */
@Immutable
data class UebungItem(
    val id: String,
    val name: String,
    val sentence: String,
    val seconds: Int,
    val openEnded: Boolean,
    val evidence: EvidenceLevel?,
    val intense: Boolean,
    val own: Boolean,
    val marked: Boolean,
    val rhythm: BreathRhythm?,
    val startable: Boolean,
)

/** Wo der Warnsatz der intensiven Übungen steht: über einer Gruppe nur aus ihnen, sonst unter der Gruppe (RN-14 Notiz). */
enum class WarningPlace { NONE, ABOVE, BELOW }

/** Kopf einer Gruppe; die Wörter setzt die Oberfläche. */
sealed interface GroupTitle {
    data class Family(val family: BreathingFamily) : GroupTitle

    data class Shape(val shape: BreathShape) : GroupTitle

    /** Buchstabe im Register A–Z; [letter] „0–9“ steht für alle Namen, die mit einer Ziffer beginnen. */
    data class Letter(val letter: String) : GroupTitle

    data object Habits : GroupTitle

    data object Own : GroupTitle

    /** Treffer der Filter: eine Liste ohne Kopf. */
    data object Hits : GroupTitle
}

/** Eine Gruppe der Liste mit ihren Zeilen und dem Warnsatz ([warning] = Text, [warningPlace] = Ort). */
@Immutable
data class UebungenGroup(
    val title: GroupTitle,
    val items: List<UebungItem>,
    val warningPlace: WarningPlace = WarningPlace.NONE,
    val warning: String = Situations.INTENSE_WARNING,
) {
    val key: String get() = title.toString()
}

/**
 * Was „Alle Übungen“ zeigt (RN-13, RN-14 #bis3/#filter/#az/#reg-form, RN-42 #filter-leer): [count] eingebaute
 * Übungen mit Sitzung, die alle Filter treffen (ohne Filter 17); [groups] in Reihenfolge; [filtering]: mindestens
 * ein Filter gilt – dann eine Trefferliste ohne Ordnen und ohne „Muster des Tages“; [empty]: nichts passt.
 */
@Immutable
data class UebungenView(
    val count: Int = 0,
    val groups: List<UebungenGroup> = emptyList(),
    val filtering: Boolean = false,
    val yogaOrder: Boolean = false,
    val empty: Boolean = false,
) {
    /** Steht irgendwo ◉? Dann erklärt die Legende am Fuß das Zeichen. */
    val anyMarked: Boolean get() = groups.any { g -> g.items.any { it.marked } }
}

/**
 * Was die Liste braucht: eingebaute Übungen mit Sitzung nach Familie ([guidedByFamily], `ExerciseRepository`),
 * Gewohnheiten ([habits], ohne Sitzung), eigene Muster ([own]), je Übung die gespeicherte Anpassung
 * ([overrides] nach Id), die Markierungen „Tut mir gut“ ([marked]), die gewählten [filters] und die [order];
 * [yogaIds] sind die Übungen aus dem Yoga in der Reihenfolge der Lehre (`Pranayama.exerciseIds`).
 */
data class UebungenInput(
    val guidedByFamily: List<Pair<BreathingFamily, List<Exercise>>>,
    val habits: List<Exercise>,
    val own: List<Exercise>,
    val overrides: Map<String, IntervalOverrides?>,
    val marked: Set<String>,
    val filters: Set<ExerciseFilter>,
    val order: UebungenOrder,
    val yogaIds: Set<String>,
)

/**
 * Die Liste „Alle Übungen“, rein und ohne Android. Filter, Familien und Yoga-Reihenfolge kommen aus
 * [ExerciseFilters] (keine eigene Logik), gerechnet mit den **angepassten** Übungen
 * ([SessionPlanFactory.adjusted]): Was eine Zeile zeigt und was „Bis 3 min“ zählt, ist, was ▶ startet
 * (RN-42 #filter-leer, Abweichung von 2.11, das die Standarddauer zählt).
 *
 * Ohne Filter: nach [UebungenOrder] – Familie (vier Köpfe mit Zahl, „Aktivieren“ mit dem Warnsatz darüber,
 * dann „Gewohnheiten“ und „Eigene Muster“), Atemform (fünf Gruppen, eigene Muster nach ihrer Form darin,
 * „Kräftig“ mit dem Warnsatz darüber) oder A–Z (Buchstaben, Ziffern unter „0–9“, eigene Muster darin, Warnsatz
 * unter einer Gruppe mit intensiver Übung). Gewohnheiten nur in der Ordnung nach Familie (RN-14 #az, #reg-form).
 * Mit Filtern (UND): eine Trefferliste in Familien-Reihenfolge, mit „Aus dem Yoga“ in der Reihenfolge der
 * Lehre; passende eigene Muster darunter; Gewohnheiten nie (sie haben keine Dauer und keinen Takt).
 */
fun uebungenView(input: UebungenInput): UebungenView {
    val guided = input.guidedByFamily.flatMap { (_, list) -> list }
    val adjusted = (guided + input.own).associate { it.id to SessionPlanFactory.adjusted(it, input.overrides[it.id]) }
    fun item(exercise: Exercise, own: Boolean): UebungItem {
        val shown = adjusted.getValue(exercise.id)
        return UebungItem(
            id = exercise.id,
            name = exercise.name,
            sentence = exercise.shortDescription,
            seconds = shown.estimatedTotalSeconds(),
            openEnded = shown.hasOpenPhases,
            evidence = exercise.evidence,
            intense = exercise.caution,
            own = own,
            marked = exercise.id in input.marked,
            rhythm = shown.breathRhythm(),
            startable = true,
        )
    }
    fun matches(exercise: Exercise) = input.filters.all { ExerciseFilters.matches(it, adjusted.getValue(exercise.id), input.yogaIds) }

    if (input.filters.isNotEmpty()) {
        val yoga = ExerciseFilter.YOGA in input.filters
        val hits = guided.filter(::matches).let { if (yoga) ExerciseFilters.yogaOrdered(it, input.yogaIds) else it }
        val ownHits = input.own.filter(::matches)
        val groups = listOfNotNull(
            UebungenGroup(GroupTitle.Hits, hits.map { item(it, own = false) }, warningOf(hits, above = false)).takeIf { hits.isNotEmpty() },
            UebungenGroup(GroupTitle.Own, ownHits.map { item(it, own = true) }, warningOf(ownHits, above = false)).takeIf { ownHits.isNotEmpty() },
        )
        return UebungenView(count = hits.size, groups = groups, filtering = true, yogaOrder = yoga, empty = groups.isEmpty())
    }

    val ownItems = input.own.map { item(it, own = true) }
    val all = guided.map { item(it, own = false) } + ownItems
    val groups = when (input.order) {
        UebungenOrder.FAMILY -> {
            val families = input.guidedByFamily.map { (family, list) ->
                UebungenGroup(GroupTitle.Family(family), list.map { item(it, own = false) }, warningOf(list, above = true))
            }
            val habits = input.habits.map { habitItem(it, input.marked) }
            families +
                listOfNotNull(
                    UebungenGroup(GroupTitle.Habits, habits).takeIf { habits.isNotEmpty() },
                    UebungenGroup(GroupTitle.Own, ownItems, warningOf(input.own, above = false)).takeIf { ownItems.isNotEmpty() },
                )
        }

        UebungenOrder.SHAPE -> {
            val byId = (guided + input.own).associateBy { it.id }
            BreathShape.entries.mapNotNull { shape ->
                val inShape = all.filter { breathShapeOf(adjusted.getValue(it.id)) == shape }
                if (inShape.isEmpty()) null else UebungenGroup(GroupTitle.Shape(shape), inShape, warningOf(inShape.map { byId.getValue(it.id) }, above = true))
            }
        }

        UebungenOrder.AZ -> {
            all.sortedBy { sortKeyOf(it.name) }
                .groupBy { letterOf(it.name) }
                .map { (letter, items) ->
                    UebungenGroup(GroupTitle.Letter(letter), items, if (items.any { it.intense }) WarningPlace.BELOW else WarningPlace.NONE)
                }
        }
    }
    return UebungenView(count = guided.size, groups = groups)
}

/** Ziffern stehen gemeinsam unter „0–9“ (Tafel RN-14 #az, gesprochen „Ziffern“). */
const val DIGITS_LETTER = "0–9"

/** Buchstabe eines Namens im Register: ohne Akzent und groß, Ziffern unter [DIGITS_LETTER]. */
internal fun letterOf(name: String): String {
    val first = sortKeyOf(name).firstOrNull() ?: return DIGITS_LETTER
    return if (first.isDigit()) DIGITS_LETTER else first.uppercase()
}

/** Sortierschlüssel im Register: ohne Akzente und Umlautpunkte, klein („Übung“ steht bei U), unabhängig von der Sprache des Geräts. */
internal fun sortKeyOf(name: String): String = Normalizer.normalize(name.trim(), Normalizer.Form.NFD).replace(MARKS, "").lowercase()

private val MARKS = Regex("\\p{M}+")

/** Warnsatz einer Gruppe: darüber, wenn sie nur aus intensiven Übungen besteht ([above]), sonst darunter. */
private fun warningOf(list: List<Exercise>, above: Boolean): WarningPlace = when {
    list.none { it.caution } -> WarningPlace.NONE
    above && list.all { it.caution } -> WarningPlace.ABOVE
    else -> WarningPlace.BELOW
}

/** Gewohnheit: ohne Sitzung, also ohne Dauer, ohne Kurve und ohne ▶; die Zeile führt zur Tafel. */
private fun habitItem(exercise: Exercise, marked: Set<String>) = UebungItem(
    id = exercise.id,
    name = exercise.name,
    sentence = exercise.shortDescription,
    seconds = 0,
    openEnded = false,
    evidence = exercise.evidence,
    intense = exercise.caution,
    own = false,
    marked = exercise.id in marked,
    rhythm = null,
    startable = false,
)
