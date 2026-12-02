package app.atemkraft.ui.uebungen

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.Pranayama
import app.atemkraft.data.Situations
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.Situation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * „Alle Übungen“ (RN-13, RN-14, RN-42) mit den Prototyp-Daten der Tafeln (RN-NOTIZEN): zwei eigene Muster
 * (Abendwelle auf 15 min angepasst, Ruhig ausklingen), markiert Nadi Shodhana und Abendwelle.
 */
class UebungenListTest {

    private val guided = BreathingFamily.entries
        .map { f -> f to BuiltInExercises.all.filter { it.family == f && it.guided } }
        .filter { (_, list) -> list.isNotEmpty() }
    private val evening = GeneratedExercises.exerciseFrom(FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.OUT, 8))), "muster-1", "Abendwelle", 10)
    private val calm = GeneratedExercises.exerciseFrom(
        FreePattern(listOf(FreePhase(FreePhaseType.IN, 4), FreePhase(FreePhaseType.HOLD, 2), FreePhase(FreePhaseType.OUT, 6))),
        "muster-2",
        "Ruhig ausklingen",
        5,
    )

    private fun view(
        filters: Set<ExerciseFilter> = emptySet(),
        order: UebungenOrder = UebungenOrder.FAMILY,
        overrides: Map<String, IntervalOverrides?> = mapOf("muster-1" to IntervalOverrides(duration = 15)),
        anlass: Situation? = null,
        query: String = "",
    ) = uebungenView(
        UebungenInput(
            guidedByFamily = guided,
            habits = BuiltInExercises.all.filter { !it.guided },
            own = listOf(evening, calm),
            overrides = overrides,
            marked = setOf("nadi-shodhana", "muster-1", "meditation"),
            filters = filters,
            order = order,
            yogaIds = Pranayama.exerciseIds,
            anlass = anlass,
            query = query,
        ),
    )

    private fun names(view: UebungenView) = view.groups.flatMap { g -> g.items.map { it.name } }

    @Test
    fun `Grundliste - vier Familien, Gewohnheiten, eigene Muster, Markierungen`() {
        val v = view()
        assertEquals(17, v.count)
        assertEquals(
            listOf(
                GroupTitle.Family(BreathingFamily.DOWNREGULATE) to 9,
                GroupTitle.Family(BreathingFamily.UPREGULATE) to 2,
                GroupTitle.Family(BreathingFamily.BALANCE) to 4,
                GroupTitle.Family(BreathingFamily.FUNCTIONAL) to 2,
                GroupTitle.Habits to 3,
                GroupTitle.Own to 2,
            ),
            v.groups.map { it.title to it.items.size },
        )
        // Der Warnsatz steht über „Aktivieren“, sonst nirgends.
        assertEquals(listOf(WarningPlace.NONE, WarningPlace.ABOVE, WarningPlace.NONE, WarningPlace.NONE, WarningPlace.NONE, WarningPlace.NONE), v.groups.map { it.warningPlace })
        val habits = v.groups.single { it.title == GroupTitle.Habits }.items
        // Von der Basis zum Kursprogramm (RN-13), nicht in der Reihenfolge der Daten.
        assertEquals(listOf("nasenatmung", "buteyko", "sky"), habits.map { it.id })
        assertTrue("Gewohnheiten ohne Sitzung, Kurve und ▶", habits.all { !it.startable && it.rhythm == null })
        assertTrue("jede Übung mit Sitzung hat ihre Kurve", v.groups.flatMap { it.items }.filter { it.startable }.all { it.rhythm != null })
        assertEquals(setOf("Nadi Shodhana (Wechselatmung)", "Abendwelle"), v.groups.flatMap { it.items }.filter { it.marked }.map { it.name }.toSet())
        // Was dasteht, ist, was läuft: Abendwelle mit ihrer Anpassung.
        val abend = v.groups.single { it.title == GroupTitle.Own }.items.first()
        assertTrue(abend.own && abend.seconds in 14 * 60..16 * 60)
        assertTrue(v.anyMarked)
    }

    @Test
    fun `Filter UND, mit Anpassung, Yoga in Lernreihenfolge, leer`() {
        val short = view(setOf(ExerciseFilter.SHORT))
        assertEquals(listOf("Physiological Sigh", "4-7-8-Atmung", "Bhramari (Summen)", "Box-Atmung"), names(short))
        assertEquals(4, short.count)
        assertTrue(short.filtering)
        val all = view(ExerciseFilter.entries.toSet())
        assertEquals(listOf("Bhramari (Summen)"), names(all))
        assertEquals(1, all.count)
        assertTrue(all.yogaOrder)
        // Bhramari auf 5 min angepasst (20 Runden à 15 s): Keine Übung passt mehr (RN-42 #filter-leer).
        val empty = view(ExerciseFilter.entries.toSet(), overrides = mapOf("bhramari" to IntervalOverrides(duration = 20)))
        assertTrue(empty.empty)
        assertEquals(0, empty.count)
        val yoga = view(setOf(ExerciseFilter.YOGA))
        assertEquals(Pranayama.exerciseIds.toList(), yoga.groups.flatMap { g -> g.items.map { it.id } })
        // Eigene Muster gelten wie die übrigen: ohne Halten passt die Abendwelle, Ruhig ausklingen nicht.
        val noHold = view(setOf(ExerciseFilter.NO_HOLD))
        assertEquals(listOf("Abendwelle"), noHold.groups.single { it.title == GroupTitle.Own }.items.map { it.name })
        assertEquals(1, noHold.ownCount)
        assertFalse(noHold.groups.any { it.title == GroupTitle.Habits })
        // Passen nur eigene Muster, zählt die Zahl sie mit (sonst stünde „0 Übungen“ über einem Treffer).
        val onlyOwn = uebungenView(
            UebungenInput(emptyList(), emptyList(), listOf(evening), emptyMap(), emptySet(), setOf(ExerciseFilter.NO_HOLD), UebungenOrder.FAMILY, emptySet()),
        )
        assertEquals(0 to 1, onlyOwn.count to onlyOwn.ownCount)
        assertFalse(onlyOwn.empty)
    }

    @Test
    fun `Register Atemform und A bis Z mit 19 Eintraegen`() {
        val shape = view(order = UebungenOrder.SHAPE)
        assertEquals(19, shape.groups.sumOf { it.items.size })
        assertEquals(BreathShape.entries.map { GroupTitle.Shape(it) }, shape.groups.map { it.title })
        assertTrue("Abendwelle" in shape.groups.single { it.title == GroupTitle.Shape(BreathShape.LONG_EXHALE) }.items.map { it.name })
        assertTrue("Ruhig ausklingen" in shape.groups.single { it.title == GroupTitle.Shape(BreathShape.HOLD) }.items.map { it.name })
        assertEquals(WarningPlace.ABOVE, shape.groups.last().warningPlace)
        val az = view(order = UebungenOrder.AZ)
        assertEquals(19, az.groups.sumOf { it.items.size })
        assertEquals(GroupTitle.Letter(DIGITS_LETTER), az.groups.first().title)
        assertEquals(names(az).sortedBy { it.lowercase() }, names(az))
        // Der Warnsatz steht unter den Buchstaben mit intensiver Übung (F, W).
        assertEquals(listOf("F", "W"), az.groups.filter { it.warningPlace == WarningPlace.BELOW }.map { (it.title as GroupTitle.Letter).letter })
    }

    /**
     * Anlässe (RN-46) aus den Daten von `Situations`: Wach sanft zuerst, die kräftigen getrennt mit dem Warnsatz
     * darüber; Kurzatmig mit dem Notruf-Satz vor allem und den Gewohnheiten, ohne „Mehr: Atem schulen“ (die Familie
     * zeigt nicht mehr, 2.11-Regel `moreFamilyFor`); Stress mit „Mehr: Beruhigen“. Filter ruhen.
     */
    @Test
    fun `Anlass - sanft vor kraeftig, Notruf zuerst, Gewohnheiten, Mehr zur Familie`() {
        val awake = view(setOf(ExerciseFilter.SHORT), anlass = Situation.HIGH_PHASE).anlass!!
        assertEquals("Wach", awake.label)
        assertEquals(listOf("box-4-4-4-4", "nadi-shodhana"), awake.gentle.map { it.id })
        assertEquals(listOf("wim-hof", "feueratmung"), awake.strong.map { it.id })
        assertEquals(Situations.INTENSE_WARNING, awake.strongWarning)
        assertNull(awake.leadWarning)
        assertTrue(awake.strong.all { it.intense } && awake.gentle.none { it.intense })
        assertEquals(BreathingFamily.BALANCE, awake.moreFamily)
        val breathless = view(anlass = Situation.BREATHLESSNESS)
        val short = breathless.anlass!!
        assertEquals(Situations.BREATHLESS_WARNING, short.leadWarning)
        assertEquals(2, short.exerciseCount)
        assertEquals(listOf("buteyko", "nasenatmung"), short.habits.map { it.id })
        assertTrue(short.habits.none { it.startable })
        assertNull(short.moreFamily)
        assertTrue("Anlass ersetzt Liste und Suche", breathless.groups.isEmpty() && breathless.search == null)
        assertEquals(7, breathless.chips.size)
        assertEquals(BreathingFamily.DOWNREGULATE, view(anlass = Situation.ACUTE_STRESS).anlass!!.moreFamily)
    }

    /**
     * Suche (RN-14) über `SituationSearch`: Ziffern treffen den Namen, „Yoga“ zeigt die Übungen aus dem Yoga in der
     * Reihenfolge der Lehre, „beruhigen“ die Familie (drei Zeilen, sechs Namen dazu), „Abend“ das eigene Muster und
     * den Anlass Schlafen; ein Beschwerdewort trifft nichts. Wenige Buchstaben sind noch keine Suche.
     */
    @Test
    fun `Suche - Ziffern, Yoga, Familie, eigenes Muster, Beschwerde`() {
        val digits = view(query = "478").search!!
        assertEquals(listOf("4-7-8"), digits.names.map { it.id })
        assertTrue(digits.digits && !digits.yoga)
        val yoga = view(query = "Yoga").search!!
        val guidedIds = guided.flatMap { (_, list) -> list.map { it.id } }.toSet()
        assertEquals(Pranayama.exerciseIds.filter { it in guidedIds }, yoga.names.map { it.id })
        assertEquals(8, yoga.names.size)
        assertTrue(yoga.yoga)
        val calm = view(query = "beruhigen").search!!.families.single()
        assertEquals(BreathingFamily.DOWNREGULATE, calm.family)
        assertEquals(9, calm.total)
        assertEquals(3, calm.items.size)
        assertEquals(6, calm.more.size)
        val evening = view(query = "Abend").search!!
        assertEquals(listOf("Abendwelle"), evening.own.map { it.name })
        assertTrue(evening.own.single().own && evening.own.single().marked)
        assertTrue(evening.names.isEmpty())
        assertEquals(listOf(Situation.SLEEP), evening.anlaesse.map { it.situation })
        assertTrue(view(query = "Kopfschmerzen").search!!.empty)
        // Gewohnheiten stehen auf der Seite, also findet die Suche sie beim Namen – ohne ▶, nicht über „Yoga“.
        val sky = view(query = "Sudarshan").search!!.names.single()
        assertEquals("sky", sky.id)
        assertFalse(sky.startable)
        assertTrue(yoga.names.all { it.startable })
        assertNull("„ab“ ist noch kein Suchwort", view(query = "ab").search)
        assertEquals(17, view(query = "ab").count)
    }
}
