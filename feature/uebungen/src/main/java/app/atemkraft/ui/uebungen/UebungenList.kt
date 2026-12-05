package app.atemkraft.ui.uebungen

import androidx.compose.runtime.Immutable
import app.atemkraft.data.Areas
import app.atemkraft.data.Habits
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.JvmUnicodeNormalizer
import app.atemkraft.data.Situations
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.BreathingArea
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.ExerciseFilters
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.Situation
import app.atemkraft.domain.SituationRecommendation
import app.atemkraft.domain.SituationSearch
import app.atemkraft.domain.breathShapeOf
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.domain.listRhythm
import app.atemkraft.domain.moreFamilyFor
import app.atemkraft.playback.engine.SessionPlanFactory
import java.text.Normalizer

/** Wonach die ganze Liste geordnet ist („Ordnen nach“, RN-13); „Körper“ kommt mit der Scheibe Wissen/Körper. */
enum class UebungenOrder { FAMILY, SHAPE, AZ }

/**
 * Eine Zeile der Liste (Tafel `.au-ueb`): die Übung, wie ein Tipp auf ▶ sie startet – [seconds],
 * [openEnded] und [rhythm] (eine ganze Runde, [listRhythm]) sind mit der gespeicherten Anpassung gerechnet.
 * [startable] false bei Gewohnheiten (keine Sitzung, kein ▶, keine Kurve); [own] bei eigenen Mustern.
 */
@Immutable
data class UebungItem(
    val id: String,
    val name: String,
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
 * Übungen mit Sitzung, die alle Filter treffen (ohne Filter 17), [ownCount] die eigenen Muster darunter (nur mit
 * Filtern; sonst zählt ihre Gruppe selbst); [groups] in Reihenfolge; [filtering]: mindestens ein Filter gilt –
 * dann eine Trefferliste ohne Ordnen und ohne „Muster des Tages“; [empty]: nichts passt.
 */
@Immutable
data class UebungenView(
    val count: Int = 0,
    val ownCount: Int = 0,
    val groups: List<UebungenGroup> = emptyList(),
    val filtering: Boolean = false,
    val yogaOrder: Boolean = false,
    val empty: Boolean = false,
    val chips: List<AnlassChip> = emptyList(),
    val anlass: AnlassView? = null,
    val search: SucheView? = null,
) {
    /** Steht irgendwo ◉? Dann erklärt die Legende am Fuß das Zeichen. */
    val anyMarked: Boolean get() = groups.any { g -> g.items.any { it.marked } }
}

/** Ein Anlass-Chip (RN-46): das Wort auf dem Chip ist auch die Überschrift ([SituationRecommendation.shortLabel]). */
@Immutable
data class AnlassChip(val situation: Situation, val label: String)

/**
 * Ein gewählter Anlass (RN-46), Reihenfolge der Tafel: Überschrift [label] mit Zahl, dann [leadWarning] vor
 * allem anderen (Notruf-Satz bei „Kurzatmig“; er macht den Anlass nicht intensiv), der Begründungssatz
 * [rationale], die sanften Übungen [gentle], getrennt die kräftigen [strong] mit ihrem Warnsatz
 * [strongWarning] direkt darüber, die Gewohnheiten [habits], die der Satz nennt, und der Verweis auf die
 * Familie [moreFamily] (nur, wenn sie mehr zeigt, [moreFamilyFor]).
 */
@Immutable
data class AnlassView(
    val situation: Situation,
    val label: String,
    val rationale: String,
    val leadWarning: String?,
    val gentle: List<UebungItem>,
    val strong: List<UebungItem>,
    val strongWarning: String?,
    val habits: List<UebungItem>,
    val moreFamily: BreathingFamily?,
) {
    val exerciseCount: Int get() = gentle.size + strong.size
}

/**
 * Eine Familie, die die Suche direkt trifft („beruhigen“, RN-14 #s-fam): die ersten [SHOWN] Zeilen ([items]),
 * die Namen der übrigen ([more], „Dazu: …“), alle zusammen [total] („Alle 9 zeigen“), bei „Aktivieren“ der
 * Warnsatz ([warning]).
 */
@Immutable
data class FamilyHit(
    val family: BreathingFamily,
    val items: List<UebungItem>,
    val more: List<String>,
    val total: Int,
    val warning: String?,
) {
    companion object {
        /** So viele Zeilen zeigt eine getroffene Familie, der Rest steht als Namen darunter. */
        const val SHOWN = 3
    }
}

/** Ein Anlass, den die Suche trifft („Passt zum Anlass“, RN-14 #s-eigen): ein Band, das den Anlass wählt. */
@Immutable
data class AnlassHit(val situation: Situation, val label: String, val exercises: Int, val habits: Int)

/**
 * Ergebnis der Suche (RN-14), Reihenfolge der Tafel: Übungen und Gewohnheiten nach Name ([names]; bei
 * „Yoga“/„Pranayama“ [yoga] die Übungen aus dem Yoga in der Reihenfolge der Lehre, dann weitere Namens-Treffer), eigene
 * Muster ([own], AB-05), getroffene Familien ([families]) und Anlässe ([anlaesse]). [digits]: Die Eingabe
 * hat Ziffern ab drei – darunter steht, dass „478“ und „4-7-8“ dasselbe finden. Leer ([empty]): „Nichts
 * gefunden“ – Beschwerden und Diagnosen treffen nie (die Regeln liegen allein in [SituationSearch]).
 */
@Immutable
data class SucheView(
    val names: List<UebungItem> = emptyList(),
    val yoga: Boolean = false,
    val own: List<UebungItem> = emptyList(),
    val families: List<FamilyHit> = emptyList(),
    val anlaesse: List<AnlassHit> = emptyList(),
    val digits: Boolean = false,
) {
    val empty: Boolean get() = names.isEmpty() && own.isEmpty() && families.isEmpty() && anlaesse.isEmpty()
}

/**
 * Was die Liste braucht: eingebaute Übungen mit Sitzung nach Familie ([guidedByFamily], `ExerciseRepository`),
 * Gewohnheiten ([habits], ohne Sitzung), eigene Muster ([own]), je Übung die gespeicherte Anpassung
 * ([overrides] nach Id), die Markierungen „Tut mir gut“ ([marked]), die gewählten [filters] und die [order];
 * [yogaIds] sind die Übungen aus dem Yoga in der Reihenfolge der Lehre (`Pranayama.exerciseIds`).
 * [anlass] ist der gewählte Anlass, [query] die Eingabe der Suche (nur im Speicher, SEC-PRIV-06); höchstens
 * eins von beiden gilt (ein Anlass leert die Eingabe, eine Eingabe hebt den Anlass auf). [situations] und
 * [areas] sind die Anlässe und Familien mit ihren Suchwörtern aus `:core:content`; [habitOrder] ist die
 * Reihenfolge der Gewohnheiten ([Habits.order], fehlende Ids am Ende).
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
    val anlass: Situation? = null,
    val query: String = "",
    val situations: List<SituationRecommendation> = Situations.all,
    val areas: List<BreathingArea> = Areas.all,
    val habitOrder: List<String> = Habits.order,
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
fun uebungenView(raw: UebungenInput): UebungenView {
    val rank = raw.habitOrder.withIndex().associate { (i, id) -> id to i }
    val input = raw.copy(habits = raw.habits.sortedBy { rank[it.id] ?: Int.MAX_VALUE })
    val chips = input.situations.map { AnlassChip(it.situation, it.shortLabel) }
    val rec = input.anlass?.let { a -> input.situations.firstOrNull { it.situation == a } }
    if (rec != null) return UebungenView(chips = chips, anlass = anlassView(rec, input))
    val search = sucheView(input)
    if (search != null) return UebungenView(chips = chips, search = search)
    return listView(input).copy(chips = chips)
}

/** Die ganze Liste (Grundzustand, Filter, Register); siehe [uebungenView]. */
private fun listView(input: UebungenInput): UebungenView {
    val guided = input.guidedByFamily.flatMap { (_, list) -> list }
    val adjusted = adjustedOf(input)
    fun item(exercise: Exercise, own: Boolean) = itemOf(exercise, adjusted.getValue(exercise.id), own, input.marked)
    fun matches(exercise: Exercise) = input.filters.all { ExerciseFilters.matches(it, adjusted.getValue(exercise.id), input.yogaIds) }

    if (input.filters.isNotEmpty()) {
        val yoga = ExerciseFilter.YOGA in input.filters
        val hits = guided.filter(::matches).let { if (yoga) ExerciseFilters.yogaOrdered(it, input.yogaIds) else it }
        val ownHits = input.own.filter(::matches)
        val hitItems = hits.map { item(it, own = false) }
        val ownHitItems = ownHits.map { item(it, own = true) }
        val groups = listOfNotNull(
            UebungenGroup(GroupTitle.Hits, hitItems, warningOf(hitItems, above = false)).takeIf { hits.isNotEmpty() },
            UebungenGroup(GroupTitle.Own, ownHitItems, warningOf(ownHitItems, above = false)).takeIf { ownHits.isNotEmpty() },
        )
        return UebungenView(count = hits.size, ownCount = ownHits.size, groups = groups, filtering = true, yogaOrder = yoga, empty = groups.isEmpty())
    }

    val ownItems = input.own.map { item(it, own = true) }
    val all = guided.map { item(it, own = false) } + ownItems
    val groups = when (input.order) {
        UebungenOrder.FAMILY -> {
            val families = input.guidedByFamily.map { (family, list) ->
                val items = list.map { item(it, own = false) }
                UebungenGroup(GroupTitle.Family(family), items, warningOf(items, above = true))
            }
            val habits = input.habits.map { habitItem(it, input.marked) }
            families +
                listOfNotNull(
                    UebungenGroup(GroupTitle.Habits, habits).takeIf { habits.isNotEmpty() },
                    UebungenGroup(GroupTitle.Own, ownItems, warningOf(ownItems, above = false)).takeIf { ownItems.isNotEmpty() },
                )
        }

        UebungenOrder.SHAPE -> {
            BreathShape.entries.mapNotNull { shape ->
                val inShape = all.filter { breathShapeOf(adjusted.getValue(it.id)) == shape }
                if (inShape.isEmpty()) null else UebungenGroup(GroupTitle.Shape(shape), inShape, warningOf(inShape, above = true))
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

/** Je Übung (eingebaut mit Sitzung und eigene Muster) die Fassung mit der gespeicherten Anpassung: Was dasteht, ist, was ▶ startet. */
private fun adjustedOf(input: UebungenInput): Map<String, Exercise> = (input.guidedByFamily.flatMap { (_, list) -> list } + input.own)
    .associate { it.id to SessionPlanFactory.adjusted(it, input.overrides[it.id]) }

/** Zeile einer Übung mit Sitzung; [shown] ist ihre angepasste Fassung. */
private fun itemOf(exercise: Exercise, shown: Exercise, own: Boolean, marked: Set<String>) = UebungItem(
    id = exercise.id,
    name = exercise.name,
    seconds = shown.estimatedTotalSeconds(),
    openEnded = shown.hasOpenPhases,
    evidence = exercise.evidence,
    intense = shown.caution,
    own = own,
    marked = exercise.id in marked,
    rhythm = shown.listRhythm(),
    startable = true,
)

/**
 * Ein gewählter Anlass (RN-46): Übungen und Gewohnheiten aus den Daten des Anlasses (`Situations`), sanfte
 * zuerst, kräftige getrennt; Dauer mit der gespeicherten Anpassung wie in der Liste. Filter und Ordnen ruhen.
 * Der Warnsatz steht über den kräftigen Übungen, für die er gilt; ohne kräftige vor allem anderen (Notruf).
 */
private fun anlassView(rec: SituationRecommendation, input: UebungenInput): AnlassView {
    val adjusted = adjustedOf(input)
    val guided = input.guidedByFamily.flatMap { (_, list) -> list }.associateBy { it.id }
    val habits = input.habits.associateBy { it.id }
    val resolve: (String) -> Exercise? = { guided[it] ?: habits[it] }
    fun items(ids: List<String>) = ids.mapNotNull { guided[it] }.map { itemOf(it, adjusted.getValue(it.id), own = false, input.marked) }
    val strong = items(rec.strongExerciseIds)
    return AnlassView(
        situation = rec.situation,
        label = rec.shortLabel,
        rationale = rec.rationale,
        leadWarning = rec.warning?.takeIf { strong.isEmpty() },
        gentle = items(rec.exerciseIds),
        strong = strong,
        strongWarning = rec.warning?.takeIf { strong.isNotEmpty() },
        habits = rec.habitIds.mapNotNull { habits[it] }.map { habitItem(it, input.marked) },
        moreFamily = moreFamilyFor(rec, resolve, input.guidedByFamily.toMap()),
    )
}

/**
 * Die Suche (RN-14) über [SituationSearch] – keine eigene Regel: eingebaute Übungen, Gewohnheiten (sie stehen auf
 * dieser Seite als Zeilen, also findet sie ihr Name; „Yoga“ zeigt nur Übungen mit Sitzung) und eigene Muster als
 * Namen, Anlässe und Familien mit ihren Suchwörtern; eigene Muster getrennt über [ExerciseIds.savedIdOf].
 * `null`, solange die Eingabe kein Suchwort hat (dann gilt die ganze Liste).
 */
private fun sucheView(input: UebungenInput): SucheView? {
    if (input.query.isBlank()) return null
    val guided = input.guidedByFamily.flatMap { (_, list) -> list }
    val results = SituationSearch.search(
        query = input.query,
        situations = input.situations,
        areas = input.areas,
        exercises = guided + input.habits + input.own,
        yogaIds = input.yogaIds.filterTo(LinkedHashSet()) { id -> guided.any { it.id == id } },
        unicode = JvmUnicodeNormalizer,
    ) ?: return null
    val adjusted = adjustedOf(input)
    fun item(exercise: Exercise) = if (!exercise.guided) {
        habitItem(exercise, input.marked)
    } else {
        itemOf(exercise, adjusted.getValue(exercise.id), own = ExerciseIds.savedIdOf(exercise.id) != null, input.marked)
    }
    val (own, builtIn) = results.exercises.partition { ExerciseIds.savedIdOf(it.id) != null }
    // „Yoga“: die Übungen aus dem Yoga in der Reihenfolge der Lehre, dann, was ein weiteres Wort beim Namen trifft.
    val names = if (results.yoga) {
        ExerciseFilters.yogaOrdered(builtIn, input.yogaIds) + builtIn.filter { it.id !in input.yogaIds }
    } else {
        builtIn
    }
    val byFamily = input.guidedByFamily.toMap()
    val habits = input.habits.map { it.id }.toSet()
    return SucheView(
        names = names.map(::item),
        yoga = results.yoga && names.any { it.id in input.yogaIds },
        own = own.map(::item),
        families = results.areas.map { area ->
            val list = byFamily[area.family].orEmpty()
            FamilyHit(
                family = area.family,
                items = list.take(FamilyHit.SHOWN).map(::item),
                more = list.drop(FamilyHit.SHOWN).map { it.name },
                total = list.size,
                warning = area.warning,
            )
        },
        anlaesse = results.situations.map { rec ->
            AnlassHit(rec.situation, rec.shortLabel, exercises = rec.allExerciseIds.size, habits = rec.habitIds.count { it in habits })
        },
        digits = input.query.count { it.isDigit() } >= DIGITS_MIN,
    )
}

/** Ab so vielen Ziffern trifft eine Eingabe den Namen („478“ = „4-7-8“, wie [SituationSearch]). */
private const val DIGITS_MIN = 3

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

/**
 * Warnsatz einer Gruppe: darüber, wenn sie nur aus intensiven Übungen besteht ([above]), sonst darunter. Gerechnet mit
 * den Zeilen, also mit der angepassten Fassung: Box mit 20 s Halten ist intensiv wie ihre Zeile (SI-02).
 */
private fun warningOf(list: List<UebungItem>, above: Boolean): WarningPlace = when {
    list.none { it.intense } -> WarningPlace.NONE
    above && list.all { it.intense } -> WarningPlace.ABOVE
    else -> WarningPlace.BELOW
}

/** Gewohnheit: ohne Sitzung, also ohne Dauer, ohne Kurve und ohne ▶; die Zeile führt zur Tafel. */
private fun habitItem(exercise: Exercise, marked: Set<String>) = UebungItem(
    id = exercise.id,
    name = exercise.name,
    seconds = 0,
    openEnded = false,
    evidence = exercise.evidence,
    intense = exercise.caution,
    own = false,
    marked = exercise.id in marked,
    rhythm = null,
    startable = false,
)
