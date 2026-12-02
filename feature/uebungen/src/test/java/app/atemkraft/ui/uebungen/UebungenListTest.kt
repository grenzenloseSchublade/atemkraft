package app.atemkraft.ui.uebungen

import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.Pranayama
import app.atemkraft.domain.BreathShape
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.ExerciseFilter
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.FreePhase
import app.atemkraft.domain.FreePhaseType
import app.atemkraft.domain.GeneratedExercises
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertEquals(setOf("Nasenatmung (Basis)", "Buteyko", "Sudarshan Kriya (SKY)"), habits.map { it.name }.toSet())
        assertTrue("Gewohnheiten ohne Sitzung, Kurve und ▶", habits.all { !it.startable && it.rhythm == null })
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
        assertFalse(noHold.groups.any { it.title == GroupTitle.Habits })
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
}
