package app.atemkraft.domain

/** Lebenslagen aus der F3-Situations-Matrix („welche Atmung wann“). */
enum class Situation {
    ACUTE_STRESS,
    SLEEP,
    FOCUS,
    HIGH_PHASE,
    CRASH,
    BREATHLESSNESS,

    /** Ankommen: zwischen zwei Dingen ruhig werden, ohne an Schlaf zu denken (Konzept 2026-11-25 A4). */
    ARRIVE,
}

/**
 * Empfehlung für eine Situation: Titel, Ein-Satz-Begründung und die empfohlenen
 * Übungs-IDs (Reihenfolge = Priorität). [warning] ist ein Sicherheitssatz: Er steht als ⚠-Zeile
 * über den Übungen, nicht am Anlass-Chip (die Chips sind neutral, MUSTER-09) – bei intensiven
 * Empfehlungen der Vorbehalt, bei „Kurzatmig“ der Verweis auf den Notruf. Ob eine Empfehlung
 * intensiv ist ([warn]), sagt [intense]: Der Notfall-Satz macht „Kurzatmig“ nicht intensiv, der
 * Anlass behält seine Suchbegriffe. Der Wortlaut von [warning] geht nie in die Suche ein.
 * [shortLabel] ist die kurze Beschriftung des Anlass-Chips im Tab „Atmen“ („Einschlafen“ statt
 * „Vor dem Einschlafen“); ohne eigene gilt der Titel.
 *
 * [keywords] sind kuratierte Befindens-Begriffe für die Suche im Tab „Atmen“
 * ([SituationSearch]): Alltagswörter in Laiensprache, keine Symptome oder Diagnosen. Ein
 * Begriff aus mehreren Wörtern trifft nur als ganze Wendung („wach liegen“), damit seine
 * Einzelwörter nicht woanders hinführen. Eine [warn]-Situation bekommt keine Begriffe.
 *
 * [habitIds]: Gewohnheiten (Programme ohne Start), die der Begründungssatz nennt; sie stehen unter
 * der Empfehlung als eigene kleine Gruppe „Gewohnheiten“ – dieselben Karten wie die Gruppe am Ende
 * der Übungsliste (Konzept 2026-11-26, 3.0-C), kein Weg in einen anderen Tab.
 *
 * [strongExerciseIds] (E5, 2026-11-25): Eine Empfehlung kann sanft beginnen und die kräftigen
 * Übungen getrennt danach zeigen – unter „Kräftig“ ([STRONG_LABEL]) mit dem Sicherheitssatz
 * [warning] direkt darüber statt über allen Übungen. [exerciseIds] sind dann die sanften; sie
 * bestimmen den Bereich ([area]). Die Empfehlung bleibt [intense]: Sie enthält intensive Übungen,
 * trifft in der Suche nur über ihren Titel und bekommt keine Begriffe.
 */
data class SituationRecommendation(
    val situation: Situation,
    val title: String,
    val rationale: String,
    val exerciseIds: List<String>,
    val warning: String? = null,
    val keywords: List<String> = emptyList(),
    val shortLabel: String = title,
    val intense: Boolean = false,
    val habitIds: List<String> = emptyList(),
    val strongExerciseIds: List<String> = emptyList(),
) {
    init {
        require(!intense || warning != null) { "Intensive Empfehlung ohne Sicherheitssatz: $title" }
        require(strongExerciseIds.isEmpty() || intense) { "Kräftige Übungen ohne Kennzeichnung als intensiv: $title" }
    }

    /** Alle Übungen der Empfehlung: erst die sanften, dann die kräftigen. */
    val allExerciseIds: List<String> get() = exerciseIds + strongExerciseIds

    /** Intensive Empfehlung: Sie trägt einen Sicherheitssatz und keine Suchbegriffe. */
    val warn: Boolean get() = intense
}

/**
 * Ein Bereich (eine [BreathingFamily]) als zweite, breitere Ebene im Block „Wie fühlst du dich?“
 * (MUSTER-09): [keywords] sind breite Alltagswörter, über die die Suche den Bereich direkt
 * findet („beruhigen“ → „Beruhigen“), kuratiert wie die Anlass-Begriffe und nie doppelt
 * mit ihnen belegt. [warning] wie bei [SituationRecommendation]: Der Bereich enthält intensive
 * Übungen, seine Ansicht trägt die ⚠-Zeile, und die Suche zeigt ihn nur, wenn kein anderer
 * kuratierter Begriff passt.
 */
data class BreathingArea(
    val family: BreathingFamily,
    val keywords: List<String>,
    val warning: String? = null,
) {
    val warn: Boolean get() = warning != null
}

/** Kopf der kräftigen Übungen einer Empfehlung ([SituationRecommendation.strongExerciseIds]). */
const val STRONG_LABEL = "Kräftig"

/**
 * Bereich einer Empfehlung: die häufigste Familie unter ihren Übungen, bei Gleichstand die der
 * zuerst genannten Übung; `null` ohne auflösbare Übung. Abgeleitet statt als eigenes Feld, weil
 * die Ableitung für alle sechs Anlässe fachlich trägt:
 * - Akuter Stress (Seufzer, zyklisches Seufzen) → „Beruhigen“: langer Ausatem, beruhigen.
 * - Kurzatmig oder aufgeregt (Lippenbremse, Gehen) → „Atem schulen“: Es geht um das Atemmuster
 *   selbst, flaches, hektisches Atmen wieder gleichmäßig. Buteyko und Nasenatmung (ohne Start)
 *   stehen unter Lernen › Programme; der Bereich zeigt nur Übungen mit Start, hier also genau die
 *   beiden der Empfehlung – der Verweis „Mehr: …“ entfällt dann (Atmen-Tab).
 * - Vor dem Einschlafen (4-7-8, Resonanz, Sitali) → „Beruhigen“.
 * - Konzentration & Fokus (Box) → „Ausgleichen“: ruhig und zugleich wach, gleichmäßiger Takt.
 * - Wach & energiegeladen werden (sanft Box, Nadi Shodhana; kräftig Wim Hof, Feueratmung) →
 *   „Ausgleichen“: Der Bereich folgt den sanften Übungen; die kräftigen stehen getrennt darunter.
 * - Erschöpft oder ausgelaugt (Resonanz, zyklisches Seufzen) → „Beruhigen“: bewusst
 *   nichts Anregendes, sondern sanft und beruhigend – nicht „Aktivieren“, obwohl man wacher werden
 *   möchte.
 */
fun SituationRecommendation.area(resolve: (String) -> Exercise?): BreathingFamily? {
    val families = exerciseIds.mapNotNull(resolve).map { it.family }
    val counts = families.groupingBy { it }.eachCount()
    return families.distinct().maxByOrNull { counts.getValue(it) } // maxBy: erster bei Gleichstand
}

/**
 * Familie für den Verweis „Mehr: <Familie> ›“ unter der Empfehlung [rec] (MUSTER-09), oder `null`: ihr
 * Bereich ([area], aufgelöst über [resolve]), aber nur, wenn die Familie mehr zeigt als die Empfehlung
 * ([byFamily]: die Übungen je Familie, die die Liste zeigt) und nicht ohnehin als Treffer dasteht
 * ([directAreas], etwa von der Suche direkt getroffene Familien). Eine Regel für den Atmen-Tab von 2.11
 * und „Alle Übungen“ (v3): „Kurzatmig“ zeigt so keinen Verweis auf „Atem schulen“, deren Übungen mit
 * Start genau die beiden der Empfehlung sind.
 */
fun moreFamilyFor(
    rec: SituationRecommendation,
    resolve: (String) -> Exercise?,
    byFamily: Map<BreathingFamily, List<Exercise>>,
    directAreas: Set<BreathingFamily> = emptySet(),
): BreathingFamily? = rec.area(resolve)
    ?.takeIf { it !in directAreas }
    ?.takeIf { family -> byFamily[family].orEmpty().any { it.id !in rec.allExerciseIds } }
