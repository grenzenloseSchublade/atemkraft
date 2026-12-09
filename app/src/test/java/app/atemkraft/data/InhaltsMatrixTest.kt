package app.atemkraft.data

import app.atemkraft.domain.BodyRegion
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.Reference
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.mechanics
import app.atemkraft.domain.shortLabel
import app.atemkraft.playback.engine.ExerciseAdjustment
import app.atemkraft.ui.tafel.TafelSection
import app.atemkraft.ui.tafel.tafelView
import app.atemkraft.ui.wissen.koerperZone
import app.atemkraft.ui.wissen.practiceTechniques
import app.atemkraft.ui.wissen.understandingTechniques
import org.junit.Assert.fail
import org.junit.Test

/**
 * Inhalts-Matrix (Tests verschlankt 2026-12-05): Für jede eingebaute Übung gilt, was Tafel, Sitzung und Wissen von ihr
 * erwarten – Mechanik genau dann, wenn sie eine Sitzung hat, und deren Dauer ist die des Plans; intensiv ⇒ alle Hinweise
 * zuerst und nur dort (SA-04, RN-17); Lehre nur, wo es Lehre gibt; „Siehe auch“ löst auf (eine Übung mit Sitzung verweist nur
 * auf Übungen mit Sitzung); Begriffe je Begriff einmal; eine Gewohnheit hat keine Startleiste und kein „Zuletzt geübt“. Dazu für
 * alle Inhalte: jede Quelle hat eine Kurzform, Energetik und Lehre des Körpers stehen nur mit Textstelle (Evidenz-Ehrlichkeit),
 * jede Übung einer Körperzone löst auf, und der Satz der Lehre „Sieben zum Üben, drei zum Verstehen“ bleibt wahr. Textregeln
 * prüft `ContentRulesTest`. Jeder Befund nennt die Übung; alle Befunde kommen in einer Meldung.
 */
class InhaltsMatrixTest {

    private val byId = BuiltInExercises.all.associateBy { it.id }

    @Test
    fun `jede Uebung und jede Quelle erfuellt die Inhaltsregeln`() {
        val problems = BuiltInExercises.all.flatMap(::exerciseProblems) + sourceProblems() + knowledgeProblems()
        if (problems.isNotEmpty()) fail("Inhalts-Matrix:\n" + problems.joinToString("\n"))
    }

    private fun exerciseProblems(exercise: Exercise): List<String> = buildList {
        fun check(ok: Boolean, what: String) {
            if (!ok) add("${exercise.id}\t$what")
        }
        val mechanics = exercise.mechanics()
        check(exercise.guided == (mechanics != null), "Mechanik genau dann, wenn die Übung eine Sitzung hat")
        if (mechanics != null) check(mechanics.totalSeconds == exercise.estimatedTotalSeconds(), "Dauer der Mechanik ${mechanics.totalSeconds} s ≠ Plan ${exercise.estimatedTotalSeconds()} s")

        val adjustment = if (exercise.guided) ExerciseAdjustment.of(exercise, null, 0) else null
        val view = tafelView(exercise, adjustment, last = lastEntry(exercise))
        val keys = view.sections.map { it.key }
        check(keys.distinct() == keys, "Abschnitte der Tafel doppelt: $keys")
        if (exercise.caution) {
            check(keys.firstOrNull() == "intense", "intensiv: Hinweise nicht zuerst ($keys)")
            check("safety" !in keys, "intensiv: zweite Hinweisliste")
            check((view.sections.firstOrNull() as? TafelSection.Intense)?.cautions == exercise.cautions, "intensiv: nicht alle Hinweise oben")
        }
        if (exercise.guided) {
            check("mechanics" in keys, "Tafel ohne Mechanik")
            check(view.start != null, "Tafel ohne Startleiste")
        } else {
            check(view.start == null, "Gewohnheit mit Startleiste")
            check("last" !in keys, "Gewohnheit mit „Zuletzt geübt“")
        }
        check((exercise.lore != null) == ("lore" in keys), "Lehre auf der Tafel genau dann, wenn es Lehre gibt")
        val terms = view.sections.filterIsInstance<TafelSection.Terms>().singleOrNull()?.terms.orEmpty()
        check(terms.distinctBy { it.term } == terms, "Begriff doppelt")
        check(terms.all { it.label in it.term.name }, "Pille zeigt ein Wort, das nicht im Begriff steht")

        // Einführung „Erst zeigen“ (Eigentümer 2026-12-09): nur bei Übungen mit Sitzung, auf der Tafel genau dann; kurz genug zum
        // Zuschauen, kein Schritt unter 1 s (unter 3 Hz, lesbar), die Figur stetig (jeder Schritt beginnt, wo der vorige endete).
        val demo = exercise.demo
        val demoShown = view.sections.filterIsInstance<TafelSection.Instruction>().singleOrNull()?.demo == true
        check(demoShown == (demo != null && exercise.guided), "„Erst zeigen“ auf der Tafel ≠ Einführung der Übung")
        if (demo != null) {
            check(exercise.guided, "Einführung ohne Sitzung")
            check(demo.totalMillis in DEMO_MIN_MS..DEMO_MAX_MS, "Einführung dauert ${demo.totalMillis} ms")
            check(demo.steps.indices.all { demo.millisAt(it) >= DEMO_STEP_MIN_MS }, "Schritt der Einführung unter 1 s")
            val steps = demo.rhythm().steps
            check(steps.zipWithNext().all { (a, b) -> a.level.to == b.level.from }, "Figur der Einführung springt")
        }

        val related = TafelLinks.seeAlsoFor(exercise).relatedId
        if (related != null) {
            check(related != exercise.id && related in byId, "„Siehe auch“ $related löst nicht auf")
            check(!exercise.guided || byId[related]?.guided == true, "„Siehe auch“ $related ohne Sitzung")
        }
    }

    /** Jede Quelle aus [Refs] (über die Felder des Objekts, damit eine neue Quelle nicht vergessen wird) hat eine Kurzform. */
    private fun sourceProblems(): List<String> {
        val form = Regex("""^\p{Lu}[\p{L} -]*( & \p{Lu}[\p{L} -]*)?( u\.\u00A0a\.)? \d{4}[a-z]?$""")
        val refs = Refs::class.java.declaredFields
            .filter { it.type == Reference::class.java }
            .map { field ->
                field.isAccessible = true
                field.get(Refs) as Reference
            }
        val few = if (refs.size > MIN_REFS) emptyList() else listOf("Refs\tnur ${refs.size} Quellen gefunden")
        return few + refs.map { it.citation.take(CITATION_SHOWN) to it.shortLabel() }
            .filterNot { (_, label) -> form.matches(label) }
            .map { (citation, label) -> "Quelle\t$citation → „$label“ ist keine Kurzform" }
    }

    /** Wissen: Energetik und Lehre nur mit Textstelle, jede Übung einer Zone löst auf, „Sieben zum Üben, drei zum Verstehen“. */
    private fun knowledgeProblems(): List<String> = buildList {
        Atlas.channels.filter { it.source.isBlank() }.forEach { add("Energetik\t${it.id} ohne Textstelle") }
        Atlas.loreSections.filter { it.source.isBlank() }.forEach { add("Lehre am Körper\tAbschnitt ohne Textstelle") }
        BodyRegion.entries.forEach { region ->
            val zone = koerperZone(region)
            if (zone.zone.exerciseIds != zone.exercises.map { it.id }) add("Körper\t${region.name}: eine Übung löst nicht auf")
        }
        val practice = practiceTechniques().size
        val understanding = understandingTechniques().size
        if (practice != PRACTICE || understanding != UNDERSTANDING || practice + understanding != Pranayama.techniques.size) {
            add("Yoga-Lehre\t$practice zum Üben, $understanding zum Verstehen – der Satz der Lehre sagt $PRACTICE und $UNDERSTANDING")
        }
    }

    /** Ein Eintrag im Logbuch, damit „Zuletzt geübt“ auf der Tafel stehen könnte. */
    private fun lastEntry(exercise: Exercise) = SessionLogEntry(
        exerciseId = exercise.id,
        exerciseName = exercise.name,
        family = null,
        startedAtEpochMs = 1L,
        durationMs = 60_000L,
        roundsCompleted = 1,
    )

    private companion object {
        /** Einführung: mindestens ein ganzer Atemzug, höchstens so lang, dass man zuschaut statt wartet (ms). */
        const val DEMO_MIN_MS = 8_000L
        const val DEMO_MAX_MS = 45_000L

        /** Kürzester Schritt der Einführung (ms): lesbar, und die Figur wechselt unter 3 Hz. */
        const val DEMO_STEP_MIN_MS = 1_000L

        const val MIN_REFS = 30
        const val CITATION_SHOWN = 40

        /** „Sieben zum Üben, drei zum Verstehen“ (Yoga-Lehre, Kapitel Techniken). */
        const val PRACTICE = 7
        const val UNDERSTANDING = 3
    }
}
