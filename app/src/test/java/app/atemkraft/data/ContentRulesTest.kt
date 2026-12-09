package app.atemkraft.data

import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.FreePattern
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.PatternOrigin
import app.atemkraft.domain.PatternRules
import app.atemkraft.domain.PatternSpec
import app.atemkraft.domain.PatternTexts
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseNames
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RandomPatternGenerator
import app.atemkraft.domain.Reference
import app.atemkraft.domain.SituationRecommendation
import app.atemkraft.domain.withinCreationRules
import app.atemkraft.domain.withoutMarks
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * Ehrliche Texte (STYLEGUIDE §11): Teaser (TEXT-06, -13, MUSTER-03), Heilversprechen samt
 * Store-Disclaimer (TEXT-11, SEC-LEGAL-01/-02) und Typografie (TEXT-10), geprüft über alle
 * Fachinhalte: eingebaute Übungen samt Yoga-Lehre, Muster des Tages (Seeds 0–6), eigene und
 * gespeicherte Muster (alle Vorschläge des Muster-Editors), Atemlehre, Pranayama, Glossar,
 * Situationen samt Suchbegriffen, Quellen und `strings.xml`; dazu die öffentlichen Texte (README,
 * Datenschutzerklärung, Release-Notes, Store) auf Heilversprechen und Zahl-Einheit-Abstände.
 * Außerdem lösen alle Querverweise zwischen diesen Inhalten auf (`cross-references`).
 *
 * Ohne Baseline (STYLEGUIDE §13.2): Jeder Fund ist ein Fehler und wird im Text behoben, nicht
 * eingefroren – zwei Teaser über 95 Zeichen standen sonst zwei Wochen in einer Baseline.
 */
class ContentRulesTest {

    // ---- Datensätze ----------------------------------------------------------------------

    /**
     * Ein Text mit stabilem Namen für Baseline und Meldung, z. B. `buteyko.effect`. Geprüft wird
     * der gelesene Wortlaut [value], ohne die Sternchen der Sanskrit-Auszeichnung (TEXT-14).
     */
    private data class Text(val id: String, private val raw: String) {
        val value: String get() = raw.withoutMarks()
    }

    /** Muster des Tages, Seeds 0–6. */
    private val daily: List<Exercise> = (0L..6L).map { RandomPatternGenerator.forSeed(it).exercise }

    /**
     * Alle Muster in ganzen Sekunden, die die Erzeugungsregeln einhalten ([withinCreationRules]),
     * ruhig und sanft aktivierend: jedes, das als Muster des Tages (und damit gespeichert oder als
     * ältere eigene Vier-Felder-Zeile) vorkommen kann.
     */
    private val composerSpecs: List<PatternSpec> = buildList {
        for (activating in listOf(false, true)) {
            for (inhale in PatternRules.INHALE_MIN..PatternRules.EXHALE_MAX) {
                for (exhale in PatternRules.EXHALE_MIN..PatternRules.EXHALE_MAX) {
                    for (holdFull in 0..PatternRules.CALM_HOLD_FULL_MAX) {
                        for (holdEmpty in 0..PatternRules.CALM_HOLD_EMPTY_MAX) {
                            add(PatternSpec(inhale.toDouble(), holdFull.takeIf { it > 0 }?.toDouble(), exhale.toDouble(), holdEmpty.takeIf { it > 0 }?.toDouble(), activating))
                        }
                    }
                }
            }
        }
    }.filter { it.withinCreationRules() }

    /** Ältere eigene Muster mit vier Feldern (Herkunft CUSTOM) über alle diese Specs. */
    private val custom: List<Exercise> = composerSpecs.map { spec ->
        GeneratedExercises.exerciseFrom(
            spec,
            "muster-1",
            "Eigenes Muster ${PatternTexts.numbersOf(spec)}",
            PatternOrigin.CUSTOM,
            5,
        )
    }

    /** Gespeicherte Muster des Tages (Herkunft SAVED_DAILY) über dieselben Specs. */
    private val savedDaily: List<Exercise> = composerSpecs.map { spec ->
        GeneratedExercises.exerciseFrom(
            spec,
            "muster-1",
            "Tagesmuster ${PatternTexts.numbersOf(spec)}",
            PatternOrigin.SAVED_DAILY,
            5,
        )
    }

    private val exercises: List<Exercise> = BuiltInExercises.all + daily + custom + savedDaily

    /**
     * Name eines Übungs-Datensatzes; generierte Muster teilen sich ihre Id, daher mit Nummer
     * (`#seedN`, beim Zusammenfassen der Funde entfernt): `muster-des-tages`, `muster-eigen`
     * (Herkunft CUSTOM) und `muster-gespeichert` (SAVED_DAILY).
     */
    private fun Exercise.key(): String {
        val i = exercises.indexOf(this)
        val first = BuiltInExercises.all.size
        return when {
            i < first -> id
            i < first + daily.size -> "$id#seed${i - first}"
            i < first + daily.size + custom.size -> "muster-eigen#seed${i - first - daily.size}"
            else -> "muster-gespeichert#seed${i - first - daily.size - custom.size}"
        }
    }

    private fun Exercise.texts(): List<Text> = buildList {
        val k = key()
        add(Text("$k.name", name))
        add(Text("$k.shortDescription", shortDescription))
        add(Text("$k.effect", effect))
        effectDetail?.let { add(Text("$k.effectDetail", it)) }
        instructionHint?.let { add(Text("$k.instructionHint", it)) }
        cautions.forEachIndexed { i, c -> add(Text("$k.cautions[$i]", c)) }
        demo?.lines?.forEachIndexed { i, l -> add(Text("$k.demo[$i]", l)) }
        segments.flatMap { it.phases }.forEachIndexed { i, p ->
            p.label?.let { add(Text("$k.phase[$i].label", it)) }
            p.note?.let { add(Text("$k.phase[$i].note", it)) }
        }
        lore?.let { l ->
            add(Text("$k.lore.teaser", l.teaser))
            add(Text("$k.lore.detail", l.detail))
            l.source?.let { add(Text("$k.lore.source", it)) }
        }
    }

    private val exerciseTexts: List<Text> by lazy { exercises.flatMap { it.texts() }.distinct() }

    private val situationTexts: List<Text> by lazy {
        Situations.all.flatMap {
            listOfNotNull(
                Text("situation.${it.situation}.title", it.title),
                Text("situation.${it.situation}.rationale", it.rationale),
                it.warning?.let { w -> Text("situation.${it.situation}.warning", w) },
            ) + keywordTexts(it)
        } + Areas.all.flatMap { a -> a.keywords.mapIndexed { i, k -> Text("area.${a.family}.keywords[$i]", k) } }
    }

    /** Texte der Seite „Atemlehre“ (TEXT-13) – sie folgen denselben Inhaltsregeln wie die Übungen. */
    private val atemlehreTexts: List<Text> by lazy {
        buildList {
            add(Text("atemlehre.intro", Atemlehre.intro))
            Atemlehre.phases.forEachIndexed { i, p ->
                add(Text("atemlehre.phase[$i].name", p.name))
                add(Text("atemlehre.phase[$i].sanskrit", p.sanskrit))
                add(Text("atemlehre.phase[$i].meaning", p.meaning))
            }
            add(Text("atemlehre.vayusTeaser", Atemlehre.vayusTeaser))
            add(Text("atemlehre.vayusIntro", Atemlehre.vayusIntro))
            Atemlehre.vayus.forEach { v ->
                val k = "atemlehre.vayu.${v.vayu}"
                add(Text("$k.name", v.name))
                add(Text("$k.place", v.place))
                add(Text("$k.text", v.text))
            }
            add(Text("atemlehre.vayusSource", Atemlehre.vayusSource))
            add(Text("atemlehre.rulesTeaser", Atemlehre.rulesTeaser))
            Atemlehre.rules.forEachIndexed { i, (core, rest) -> add(Text("atemlehre.rules[$i]", core + rest)) }
            add(Text("atemlehre.samanaNote", Atemlehre.samanaNote))
            add(Text("atemlehre.rulesCheck", Atemlehre.rulesCheck))
            Atemlehre.patterns.forEach { p ->
                val k = "atemlehre.${p.id}"
                add(Text("$k.title", p.title))
                add(Text("$k.linkName", p.linkName))
                add(Text("$k.counts", p.counts))
                add(Text("$k.teaser", p.teaser))
                add(Text("$k.teaching", p.teaching))
                add(Text("$k.typical", p.typical))
                add(Text("$k.studies", p.studies))
                p.appNote?.let { add(Text("$k.appNote", it)) }
                p.origin?.let { add(Text("$k.origin", it)) }
                p.warning?.let { add(Text("$k.warning", it)) }
            }
            add(Text("atemlehre.influencesTeaser", Atemlehre.influencesTeaser))
            Atemlehre.influences.forEachIndexed { i, inf ->
                add(Text("atemlehre.influence[$i].label", inf.label))
                add(Text("atemlehre.influence[$i].text", inf.text))
            }
            add(Text("atemlehre.quote", Atemlehre.influencesQuote))
            add(Text("atemlehre.sourcesTeaser", Atemlehre.sourcesTeaser))
            Atemlehre.textSources.forEachIndexed { i, t -> add(Text("atemlehre.textSources[$i]", t)) }
        }
    }

    /** Texte der Seite „Pranayama“ (TEXT-13): Grundlagen, Techniken und Quellen. */
    private val pranayamaTexts: List<Text> by lazy {
        buildList {
            add(Text("pranayama.intro", Pranayama.intro))
            add(Text("pranayama.topicsTeaser", Pranayama.topicsTeaser))
            Pranayama.topics.forEach { t ->
                val k = "pranayama.topic.${t.id}"
                add(Text("$k.title", t.title))
                add(Text("$k.teaser", t.teaser))
                t.paragraphs.forEachIndexed { i, para -> add(Text("$k.paragraphs[$i]", para)) }
                t.source?.let { add(Text("$k.source", it)) }
            }
            add(Text("pranayama.techniquesTeaser", Pranayama.techniquesTeaser))
            Pranayama.techniques.forEach { t ->
                val k = "pranayama.${t.id}"
                add(Text("$k.name", t.name))
                add(Text("$k.sanskrit", t.sanskrit))
                t.pronunciation?.let { add(Text("$k.pronunciation", it)) }
                add(Text("$k.teaser", t.teaser))
                add(Text("$k.tradition", t.tradition))
                add(Text("$k.howTo", t.howTo))
                t.studies?.let { add(Text("$k.studies", it)) }
                t.safety?.let { add(Text("$k.safety", it)) }
                t.source?.let { add(Text("$k.source", it)) }
            }
            add(Text("pranayama.sourcesTeaser", Pranayama.sourcesTeaser))
            Pranayama.textSources.forEachIndexed { i, t -> add(Text("pranayama.textSources[$i]", t)) }
        }
    }

    /** Suchbegriffe einer Situation (MUSTER-09) – sie folgen denselben Inhaltsregeln wie die Wörter der Bereiche ([Areas]). */
    private fun keywordTexts(rec: SituationRecommendation): List<Text> = rec.keywords.mapIndexed { i, k -> Text("situation.${rec.situation}.keywords[$i]", k) }

    /** Alle Quellen aus [Refs] mit ihrem Property-Namen (per Reflexion, damit keine fehlt). */
    private val refs: Map<String, Reference> by lazy {
        Refs::class.java.declaredFields
            .filter { it.type == Reference::class.java }
            .associate { f ->
                f.isAccessible = true
                f.name to f.get(Refs) as Reference
            }
    }

    /**
     * `strings.xml` der App und der Module der neuen Oberfläche (Designsystem, Raum, Ablauf): dieselben
     * Regeln für jeden sichtbaren Text, auch der Oberfläche von 3.0.
     */
    private val stringsXml: String by lazy {
        (listOf(moduleFile("src/main/res/values/strings.xml")) + V3_STRING_FILES.map(::repoFile)).joinToString("\n") { it.readText() }
    }

    /** Werte aus `strings.xml` (Strings und Plural-Items), XML-Escapes aufgelöst. */
    private val strings: List<Text> by lazy {
        val xml = stringsXml
            .replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
        val single = Regex("""<string name="([^"]+)"[^>]*>(.*?)</string>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).map { Text("strings:${it.groupValues[1]}", unescape(it.groupValues[2])) }
        val plurals = Regex("""<plurals name="([^"]+)">(.*?)</plurals>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).flatMap { p ->
                Regex("""<item quantity="([^"]+)">(.*?)</item>""", RegexOption.DOT_MATCHES_ALL)
                    .findAll(p.groupValues[2])
                    .map { Text("strings:${p.groupValues[1]}.${it.groupValues[1]}", unescape(it.groupValues[2])) }
            }
        (single + plurals).toList()
    }

    /** Rohwerte aus `strings.xml`, für Zeichen, die erst durch die Escapes entstehen. */
    private val rawStrings: List<Text> by lazy {
        val xml = stringsXml
        Regex("""<(?:string|item) (?:name|quantity)="([^"]+)"[^>]*>(.*?)</(?:string|item)>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(xml).map { Text("strings:${it.groupValues[1]}", it.groupValues[2]) }.toList()
    }

    private fun unescape(s: String) = s
        .replace("\\n", "\n").replace("\\'", "'").replace("\\\"", "\"")
        .replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
        .replace(Regex("%(\\d+\\$)?[sd]"), "0")

    /** Glossar-Einträge (Körper & Studien, Yoga-Lehre): dieselben Regeln wie Übungstexte. */
    private val glossaryTexts: List<Text> by lazy {
        (Glossary.bodyTerms + Glossary.yogaTerms).flatMapIndexed { i, t ->
            listOf(Text("glossary[$i].name", t.name), Text("glossary[$i].definition", t.definition))
        }
    }

    /** Inhalte des Raums v3 (RN-1, RN-2): Gründe der Vorschläge, Wörter und Sätze zu „Wie ist dir gerade?“. */
    private val raumTexts: List<Text> by lazy {
        RaumContent.dayparts.map { Text("raum.${it.daypart}.reason", it.reason) } +
            RaumContent.moods.flatMap { listOf(Text("raum.${it.mood}.word", it.word), Text("raum.${it.mood}.sentence", it.sentence)) }
    }

    /**
     * Atem-Atlas v3 (RN-8 bis RN-10): je Zone Name, Kurzsatz, Spüren, Mechanik, Studiensätze, Lehre mit Textstelle und
     * Vorsicht; dazu die Energetik (Hinweis, Kanäle, Abschnitte).
     */
    private val atlasTexts: List<Text> by lazy {
        buildList {
            Atlas.zones.forEach { z ->
                val k = "atlas.${z.region}"
                add(Text("$k.title", z.title))
                add(Text("$k.short", z.short))
                add(Text("$k.feel", z.feel))
                add(Text("$k.mechanics", z.mechanics))
                z.studies.forEachIndexed { i, study -> add(Text("$k.studies[$i]", study.text)) }
                add(Text("$k.lore", z.lore))
                add(Text("$k.loreSource", z.loreSource))
                z.caution?.let { add(Text("$k.caution", it)) }
            }
            add(Text("atlas.loreNote", Atlas.loreNote))
            add(Text("atlas.termsMeta", Atlas.termsMeta))
            add(Text("atlas.loreMoreMeta", Atlas.loreMoreMeta))
            Atlas.channels.forEach { c ->
                add(Text("atlas.channel.${c.id}.name", c.name))
                add(Text("atlas.channel.${c.id}.place", c.place))
                add(Text("atlas.channel.${c.id}.text", c.text))
                add(Text("atlas.channel.${c.id}.source", c.source))
            }
            Atlas.loreSections.forEachIndexed { i, section ->
                add(Text("atlas.loreSections[$i].title", section.title))
                add(Text("atlas.loreSections[$i].text", section.text))
                add(Text("atlas.loreSections[$i].source", section.source))
            }
        }
    }

    private val contentTexts get() = exerciseTexts + atemlehreTexts + pranayamaTexts + glossaryTexts + situationTexts + raumTexts + atlasTexts
    private val allTexts get() = contentTexts + strings

    // ---- Funde --------------------------------------------------------------------------

    /** Ein Fund: Datensatz plus lesbare Begründung. */
    private data class Finding(val dataset: String, val why: String)

    /**
     * Die Muster des Tages teilen sich ihre Texte; ein Fund, der in jedem Seed gleich auftritt,
     * zählt einmal als `muster-des-tages.<Feld>`.
     */
    private fun List<Finding>.collapseSeeds(): List<Finding> = map { it.copy(dataset = it.dataset.replace(Regex("#seed\\d+"), "")) }.distinctBy { it.dataset to it.why }

    /** Jeder Fund ist ein Fehler (keine Baseline). */
    private fun strict(case: String, findings: List<Finding>): List<String> = findings.collapseSeeds().map { "$case: ${it.dataset} – ${it.why}" }

    private fun assertNone(test: String, messages: List<String>) {
        if (messages.isNotEmpty()) fail("ContentRulesTest $test:\n" + messages.joinToString("\n") { "  $it" })
    }

    // ---- TEXT-06, MUSTER-03: Teaser -----------------------------------------------------

    /** Kürzel, deren Punkt keinen Satz beendet. */
    private val abbreviations = Regex("""\b(z\. ?B|ca|bzw|u\. ?a|d\. ?h|vgl|ggf|inkl|evtl|Nr|min|max|et al|s\. ?u|o\. ?Ä|[A-Z])\.""")

    /**
     * Teaser-Regel aus TEXT-06: ein geschlossener Satz, endet auf „.“, ≤ 95 Zeichen. Ob ein
     * finites Verb vorkommt, lässt sich nicht verlässlich automatisch prüfen (R-TEXT). Gezählt
     * wird der gelesene Wortlaut ohne die Sternchen der Sanskrit-Auszeichnung (TEXT-14).
     */
    private fun teaserProblems(marked: String): List<String> = buildList {
        val text = marked.withoutMarks()
        if (!text.trimEnd().endsWith(".")) add("endet nicht auf „.“")
        if (text.length > 95) add("${text.length} Zeichen > 95")
        val sentences = abbreviations.replace(text.trimEnd().removeSuffix("."), "")
            .split(Regex("""[.!?](\s|$)""")).filter { it.isNotBlank() }
        if (sentences.size > 1) add("${sentences.size} Sätze")
    }

    /**
     * TEXT-06, MUSTER-03: Teaser und erster Vorsicht-Hinweis; TEXT-13: Teaser der Yoga-Lehre
     * (Detailseite, Muster-Karten und Abschnitte der Atemlehre, Grundlagen, Techniken und
     * Abschnitte der Seite „Pranayama“) ohne Baseline, zuschreibend statt
     * Wirkung zu behaupten („gilt in der Yoga-Lehre als …“, nie „wirkt“). Das Detail beginnt nie
     * mit dem Teaser.
     */
    @Test
    fun teaser() {
        val teaser = exercises.flatMap { e ->
            val own = teaserProblems(e.effect).map { Finding("${e.key()}.effect", it) }
            val detail = e.effectDetail
            val repeats = detail != null && detail.startsWith(e.effect.trimEnd('.').take(40))
            own + if (repeats) listOf(Finding("${e.key()}.effectDetail", "beginnt mit dem Teaser")) else emptyList()
        }
        val firstCaution = exercises.filter { it.cautions.isNotEmpty() }.flatMap { e ->
            teaserProblems(e.cautions.first()).map { Finding("${e.key()}.cautions[0]", it) }
        }
        val lore = exercises.mapNotNull { e -> e.lore?.let { Triple("${e.key()}.lore", it.teaser, it.detail) } }
        val patterns = Atemlehre.patterns.map { Triple("atemlehre.${it.id}", it.teaser, it.teaching) } +
            Pranayama.topics.map { Triple("pranayama.topic.${it.id}", it.teaser, it.paragraphs.first()) } +
            Pranayama.techniques.map { Triple("pranayama.${it.id}", it.teaser, it.tradition) }
        val sections = listOf(
            "atemlehre.vayusTeaser" to Atemlehre.vayusTeaser,
            "atemlehre.rulesTeaser" to Atemlehre.rulesTeaser,
            "atemlehre.influencesTeaser" to Atemlehre.influencesTeaser,
            "atemlehre.sourcesTeaser" to Atemlehre.sourcesTeaser,
            "pranayama.topicsTeaser" to Pranayama.topicsTeaser,
            "pranayama.techniquesTeaser" to Pranayama.techniquesTeaser,
            "pranayama.sourcesTeaser" to Pranayama.sourcesTeaser,
        ) + Atlas.zones.map { "atlas.${it.region}.short" to it.short } +
            // Je Kapitel der Yoga-Lehre ein Satz im Inhaltsverzeichnis (2026-12-04): dieselbe Teaser-Regel.
            YogaLehre.chapterLines.map { (chapter, line) -> "yogaLehre.chapter.$chapter" to line }
        val claim = Regex("""\b(wirkt|bewirkt|hilft gegen)\b""", RegexOption.IGNORE_CASE)
        val loreTeaser = (lore + patterns).flatMap { (key, teaser, detail) ->
            val repeats = detail.startsWith(teaser.trimEnd('.').take(40))
            teaserProblems(teaser).map { Finding("$key.teaser", it) } +
                if (repeats) listOf(Finding("$key.detail", "beginnt mit dem Teaser")) else emptyList()
        } + sections.flatMap { (key, teaser) -> teaserProblems(teaser).map { Finding(key, it) } } +
            (lore.map { it.first to it.second } + patterns.map { it.first to it.second } + sections).mapNotNull { (key, teaser) ->
                claim.find(teaser)?.let { Finding("$key.teaser", "Wirkbehauptung „${it.value}“ statt Zuschreibung") }
            }
        assertNone(
            "teaser",
            strict("teaser", teaser) + strict("first-caution", firstCaution) + strict("lore-teaser", loreTeaser),
        )
    }

    // ---- MUSTER-06: Sicherheit der eingebauten Übungen ----------------------------------

    /**
     * Ist eine eingebaute Übung nach denselben Schwellen intensiv wie eine freie Folge
     * ([FreePattern.intensityReasons]: Halten voll über 10 s, leer über 8 s oder bis zum Atemreiz,
     * mehr als 20 Atemzüge pro Minute in einem Abschnitt)? Gemessen an den Phasen, nicht am
     * Etikett – sonst prüfte der Test nur sich selbst.
     */
    private fun Exercise.intenseByPhases(): Boolean = segments.any { segment ->
        val fixed = segment.phases.map { (it.duration as? PhaseDuration.Fixed)?.millis }
        val longHold = segment.phases.zip(fixed).any { (phase, millis) ->
            when (phase.type) {
                PhaseType.HOLD_FULL -> millis == null || millis > FreePattern.INTENSE_HOLD_FULL_SECONDS * 1000L
                PhaseType.HOLD_EMPTY -> millis == null || millis > FreePattern.INTENSE_HOLD_EMPTY_SECONDS * 1000L
                else -> false
            }
        }
        val cycleMillis = fixed.sumOf { it ?: 0L }
        val breaths = segment.phases.count { it.type == PhaseType.INHALE }
        // breaths · 60 000 / cycle > 20  ⇔  breaths · 60 000 > 20 · cycle (ganzzahlig wie in FreePattern)
        longHold || (cycleMillis > 0 && breaths * 60_000L > FreePattern.INTENSE_BREATHS_PER_MINUTE * cycleMillis)
    }

    /**
     * MUSTER-06, Safety: Eine eingebaute Übung, die nach ihren Phasen intensiv ist, trägt
     * `caution` (Sicherheitsdialog vor dem Start, Chip „intensiv“). Jede `caution`-Übung hat
     * Sicherheitshinweise, und einer davon nennt Wasser (Ohnmachtsgefahr).
     */
    @Test
    fun `intense-caution`() {
        val problems = BuiltInExercises.all.flatMap { e ->
            listOfNotNull(
                if (e.intenseByPhases() && !e.caution) "${e.id}: intensiv, aber ohne caution" else null,
                if (e.caution && e.cautions.isEmpty()) "${e.id}: caution ohne Sicherheitshinweise" else null,
                if (e.caution && e.cautions.none { "Wasser" in it }) "${e.id}: kein Sicherheitshinweis nennt Wasser" else null,
            )
        }
        val intense = BuiltInExercises.all.filter { it.intenseByPhases() }.map { it.id }
        assertNone("intense-caution", problems + if (intense.isEmpty()) listOf("keine intensive Übung erkannt – Schwellen prüfen") else emptyList())
    }

    // ---- Querverweise --------------------------------------------------------------------

    /**
     * Jeder Verweis zwischen den Inhalten führt auf ein Ziel, das es gibt: Übungen aus Atemlehre
     * (Karten und „Weitere Einflüsse“), Pranayama-Techniken und Situationen auf
     * [BuiltInExercises.all] oder das Muster des Tages ([ExerciseIds.DAILY]); die
     * Yoga-Lehre jeder Übung (auch der generierten Muster) auf eine Karte in [Atemlehre.patterns].
     */
    @Test
    fun `cross-references`() {
        val exerciseIds = BuiltInExercises.all.map { it.id }.toSet() + ExerciseIds.DAILY
        val patternIds = Atemlehre.patterns.map { it.id }.toSet()
        val toExercises = Atemlehre.patterns.flatMap { p -> p.exerciseIds.map { "atemlehre.${p.id}" to it } } +
            Atemlehre.influences.flatMap { inf -> inf.exerciseIds.map { "atemlehre.influence ${inf.label}" to it } } +
            Pranayama.techniques.flatMap { t -> (listOfNotNull(t.exerciseId) + t.moreExerciseIds).map { "pranayama.${t.id}" to it } } +
            Situations.all.flatMap { rec -> rec.allExerciseIds.map { "situation.${rec.situation}" to it } }
        val toPatterns = exercises.flatMap { e ->
            e.lore?.let { l -> (listOf(l.patternId) + l.morePatternIds).map { "${e.key()}.lore" to it } }.orEmpty()
        }
        val broken = toExercises.filter { (_, id) -> id !in exerciseIds }.map { (from, id) -> "$from → Übung „$id“" } +
            toPatterns.filter { (_, id) -> id !in patternIds }.map { (from, id) -> "$from → Atemlehre-Karte „$id“" }
        assertNone("cross-references", broken.distinct() + atlasProblems(exerciseIds, patternIds))
    }

    /**
     * Atem-Atlas und Wissen (Neubau v3.0, vision Regel 5): Übungen der Zonen, der Energetik, der Begriffe und des
     * Zeitstrahls gibt es; jeder Begriff mit Verweis steht im Glossar; jeder Sprung des Zeitstrahls ist ein Abschnitt der
     * Yoga-Lehre; jede Studie hat eine Quelle aus [Refs]; jede Aussage der Lehre hat eine Textstelle; nirgends „wirkt“
     * („setzt hier an“, nie „wirkt hier“).
     */
    private fun atlasProblems(exerciseIds: Set<String>, patternIds: Set<String>): List<String> {
        val knownRefs = refs.values.toSet()
        val termNames = Glossary.all.map { it.name }.toSet()
        val toExercises = Atlas.zones.flatMap { z -> z.exerciseIds.map { "atlas.${z.region}" to it } } +
            ("atlas.energetics" to Atlas.ENERGETICS_EXERCISE_ID) +
            TermLinks.all.mapNotNull { (name, link) -> link.exerciseId?.let { "termLinks.$name" to it } } +
            LearnContent.history.mapNotNull { p -> p.exerciseId?.let { "history.${p.era}" to it } }
        val lore = Atlas.zones.map { "atlas.${it.region}.loreSource" to it.loreSource } +
            Atlas.channels.map { "atlas.channel.${it.id}.source" to it.source } +
            Atlas.loreSections.mapIndexed { i, section -> "atlas.loreSections[$i].source" to section.source }
        val wirkt = Regex("""\bwirk(t|en)\b""", RegexOption.IGNORE_CASE)
        return toExercises.filter { (_, id) -> id !in exerciseIds }.map { (from, id) -> "$from → Übung „$id“" } +
            TermLinks.all.keys.filter { it !in termNames }.map { "termLinks → Begriff „$it“ fehlt im Glossar" } +
            LearnContent.history.mapNotNull { p ->
                p.loreAnchor?.takeIf { it !in YogaLehre.anchors }?.let { "history.${p.era} → Abschnitt „$it“ der Yoga-Lehre" }
            } +
            LearnContent.history.filter { it.exerciseId == null && it.loreAnchor == null }.map { "history.${it.era}: führt nirgends hin" } +
            YogaLehre.anchors.filter { it in patternIds }.map { "YogaLehre.anchors: „$it“ ist auch eine Muster-Karte" } +
            Atlas.zones.flatMap { z ->
                z.studies.flatMapIndexed { i, study ->
                    listOfNotNull(
                        "atlas.${z.region}.studies[$i]: ohne Quelle".takeIf { study.refs.isEmpty() },
                        "atlas.${z.region}.studies[$i]: Quelle nicht in Refs".takeIf { study.refs.any { it !in knownRefs } },
                    )
                } + listOfNotNull(
                    "atlas.${z.region}: ohne Studie".takeIf { z.studies.isEmpty() },
                    "atlas.${z.region}: Vorsicht ohne Quelle".takeIf { z.caution != null && z.cautionRefs.isEmpty() },
                )
            } +
            lore.filter { (_, source) -> source.isBlank() }.map { (key, _) -> "$key: Lehre ohne Textstelle" } +
            atlasTexts.mapNotNull { t -> wirkt.find(t.value)?.let { "${t.id}: „${it.value}“ – im Atlas „setzt hier an“" } }
    }

    // ---- SEC-LEGAL-01: Heilversprechen -------------------------------------------------------

    private val healthClaims: List<Regex> by lazy {
        repoFile("config/health-claims.txt").readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .map { Regex("""(?<![\p{L}\d])(?:$it)(?![\p{L}\d])""", RegexOption.IGNORE_CASE) }
    }

    private val healthClaimsAllow: List<String> by lazy {
        repoFile("config/health-claims.allow").readLines()
            .filter { it.isNotBlank() && !it.trimStart().startsWith("#") }
    }

    private fun healthClaimFindings(texts: List<Text>): List<Finding> = texts.flatMap { t ->
        // Eine Ausnahme deckt nur Treffer innerhalb ihres eigenen Wortlauts ab, nicht den
        // ganzen Datensatz – ein zweites Versprechen im selben Text fällt weiter auf.
        val allowed = healthClaimsAllow.flatMap { a ->
            Regex(Regex.escape(a)).findAll(t.value).map { it.range }.toList()
        }
        healthClaims.flatMap { re -> re.findAll(t.value).toList() }
            .filter { m -> allowed.none { m.range.first >= it.first && m.range.last <= it.last } }
            .map { m -> Finding(t.id, "„${m.value}“") }
    }

    /**
     * Öffentliche Texte außerhalb der App (SEC-LEGAL-01): README, Datenschutzerklärung,
     * Release-Notes und Store-Texte samt Changelogs, je Zeile ein Datensatz `datei:zeile`.
     */
    private val publicTexts: List<Text> by lazy {
        val files = listOf(repoFile("README.md"), repoFile("docs/PRIVACY.md")) +
            repoFile("docs/release-notes").listFiles { f -> f.extension == "md" }.orEmpty().sorted() +
            repoFile("fastlane/metadata/android/de-DE").walkTopDown().filter { it.isFile && it.extension == "txt" }.sorted()
        val root = checkNotNull(repoFile("README.md").absoluteFile.parentFile)
        files.filter { it.isFile }.flatMap { f ->
            val name = f.absoluteFile.relativeTo(root).path
            f.readLines().mapIndexed { i, line -> Text("$name:${i + 1}", line) }
        }
    }

    /**
     * SEC-LEGAL-01 ohne Baseline: App-Texte und öffentliche Texte in einem Fall; nur bewusste
     * Verneinungen und Disclaimer stehen zeilengenau in health-claims.allow. Dazu SEC-LEGAL-02:
     * Die Store-Beschreibung enthält den Disclaimer wörtlich.
     */
    @Test
    fun `health-claims`() {
        val disclaimer = "Kein Medizinprodukt; diagnostiziert, behandelt, heilt oder verhindert keine Erkrankung. " +
            "Für medizinischen Rat wende dich an Fachpersonal."
        val description = repoFile("fastlane/metadata/android/de-DE/full_description.txt")
        val missingDisclaimer = if (description.isFile && disclaimer !in description.readText()) {
            listOf("store-texts: full_description.txt enthält den Disclaimer aus SEC-LEGAL-02 nicht wörtlich")
        } else {
            emptyList()
        }
        // Selbsttest der Wortliste: Diese Formen fallen auf, die harmlosen Wörter daneben nicht
        // (ein Muster, das nichts mehr findet, bliebe sonst unbemerkt).
        val mustHit = listOf(
            "Sehr sicher und sofort einsetzbar.",
            "Völlig ungefährlich.",
            "risikolos",
            "nebenwirkungsfrei",
            "ganz ohne Nebenwirkungen",
            "Heilt Stress.",
            "Senkt den Blutdruck.",
            "Beugt Burn-out vor.",
        )
        val mustPass = listOf("Hinweise zur Sicherheit", "Bist du sicher?", "Ein sicherer Sitz hilft.", "Behandlung ersetzen")
        val selfTest = mustHit.filter { healthClaimFindings(listOf(Text("selbsttest", it))).isEmpty() }
            .map { "selbsttest: „$it“ fällt nicht auf" } +
            mustPass.filter { healthClaimFindings(listOf(Text("selbsttest", it))).isNotEmpty() }
                .map { "selbsttest: „$it“ fällt fälschlich auf" }
        assertNone(
            "health-claims",
            strict("health-claims", healthClaimFindings(allTexts + publicTexts)) + missingDisclaimer + selfTest,
        )
    }

    /**
     * Längengrenzen der Store-Texte (Google Play, F-Droid) in jeder Sprache unter
     * fastlane/metadata/android: Titel 30, Kurzbeschreibung 80, Beschreibung 4000, Changelog 500
     * Zeichen. Gezählt werden Unicode-Zeichen ohne Leerraum am Ende; Play lehnt längere ab.
     */
    @Test
    fun `store-lengths`() {
        val limits = mapOf("title.txt" to 30, "short_description.txt" to 80, "full_description.txt" to 4000)
        val metadata = repoFile("fastlane/metadata/android")
        val texts = metadata.walkTopDown().filter { it.isFile && it.extension == "txt" }.toList()
        val tooLong = texts.mapNotNull { f ->
            val limit = if (f.parentFile?.name == "changelogs") 500 else limits[f.name] ?: return@mapNotNull null
            val text = f.readText().trimEnd()
            val length = text.codePointCount(0, text.length)
            if (length > limit) "${f.relativeTo(metadata).path}: $length von höchstens $limit Zeichen" else null
        }
        assertNone("store-lengths", (if (texts.isEmpty()) listOf("keine Store-Texte gefunden") else emptyList()) + tooLong)
    }

    // ---- TEXT-10: Zeichen ---------------------------------------------------------------

    /** Kennungen, in denen ein Punkt zwischen Ziffern richtig ist (DOI, Versionen, URLs, Lizenzen wie „Apache-2.0“). */
    private val identifiers = Regex("""doi:\S+|https?://\S+|\b\w[\w.-]*\.\w+/\S*|\bv?\d+\.\d+\.\d+\b|\b\p{L}[\p{L}-]*-\d+\.\d+\b""")

    /**
     * TEXT-10: Dezimalkomma (`\d\.\d` außerhalb Kennungen), nur „…“ und ’ (kein ASCII-`"`, kein
     * `”`, kein ASCII-Apostroph zwischen Buchstaben), Trennpunkt „·“ nur nach geschütztem
     * Leerzeichen (sonst könnte der Umbruch ihn an den Zeilenanfang setzen, `DOT_SEPARATOR`), Zahl
     * und Einheit („4\u00A0s“, „ca.\u00A0%1$d\u00A0min“, „7\u00A0mmHg“, „93\u00A0%“) und Fallzahl
     * („n\u00A0=\u00A040“) in `strings.xml`, allen Fachinhalten, Quellen und den öffentlichen
     * Texten (README, PRIVACY, Release-Notes, Store) zusammen.
     */
    @Test
    fun typography() {
        val decimal = allTexts.mapNotNull { t ->
            Regex("""\d\.\d""").find(identifiers.replace(t.value, ""))?.let { Finding(t.id, "„${it.value}“ statt Dezimalkomma") }
        }
        val apostrophe = Regex("""\p{L}'\p{L}|\p{L}\\'""")
        val quotes = (contentTexts + rawStrings).flatMap { t ->
            val v = if (t.id.startsWith("strings:")) t.value.replace(Regex("""^\\?"|\\?"$"""), "") else t.value
            listOfNotNull(
                if ('"' in v.replace("\\\"", "\"").replace(Regex("""<[^>]*>"""), "")) Finding(t.id, "ASCII-\"") else null,
                if ('”' in v) Finding(t.id, "„”“ statt „““") else null,
                apostrophe.find(v)?.let { Finding(t.id, "ASCII-Apostroph „${it.value}“") },
            )
        }
        val refIds = refs.mapNotNull { (name, ref) -> ref.identifier?.let { Text("refs.$name.identifier", it) } }
        val dots = (contentTexts + strings + refIds).mapNotNull { t ->
            if (Regex("""\s·""").containsMatchIn(t.value.replace("\u00A0·", ""))) Finding(t.id, "„ ·“ ohne geschütztes Leerzeichen") else null
        }
        val refTexts = refs.map { (name, ref) -> Text("refs.$name.citation", ref.citation) }
        val unitPattern = Regex("""\d (s|min|Hz|mmHg)\b|\d %|\bn ?= ?\d""")
        val units = (contentTexts + strings + refTexts + publicTexts).mapNotNull { t ->
            unitPattern.find(t.value)?.let { Finding(t.id, "„${it.value}“ ohne geschütztes Leerzeichen") }
        }
        // Die Phasennamen der Domain (PhaseNames) spiegeln strings.xml.
        val phaseNames = mapOf(
            "phase_inhale" to PhaseNames.INHALE,
            "phase_exhale" to PhaseNames.EXHALE,
            "phase_hold" to PhaseNames.HOLD,
            "phase_hold_full" to PhaseNames.HOLD_FULL,
            "phase_hold_empty" to PhaseNames.HOLD_EMPTY,
        ).mapNotNull { (key, name) ->
            val value = strings.firstOrNull { it.id == "strings:$key" }?.value
            if (value != name) Finding("strings:$key", "„$value“ statt „$name“ wie PhaseNames") else null
        }
        assertNone(
            "typography",
            strict("decimal-comma", decimal) + strict("quotes", quotes) +
                strict("dot-separator", dots) + strict("number-unit", units) +
                strict("phase-names", phaseNames),
        )
    }

    // ---- Pfade --------------------------------------------------------------------------

    /** Unit-Tests laufen im Modulverzeichnis `app/`; `config/` liegt im Repo-Root. */
    private fun repoFile(path: String): File = listOf(File("../$path"), File(path)).firstOrNull { it.exists() } ?: File("../$path")

    private fun moduleFile(path: String): File = listOf(File(path), File("app/$path")).first { it.exists() }
}

/** `strings.xml` der Module der neuen Oberfläche, relativ zum Repo. */
private val V3_STRING_FILES = listOf(
    "core/designsystem/src/main/res/values/strings.xml",
    "feature/raum/src/main/res/values/strings.xml",
    "feature/ablauf/src/main/res/values/strings.xml",
    "feature/einstellungen/src/main/res/values/strings.xml",
    "feature/uebungen/src/main/res/values/strings.xml",
    "feature/tafel/src/main/res/values/strings.xml",
    "feature/meins/src/main/res/values/strings.xml",
    "feature/editor/src/main/res/values/strings.xml",
    "feature/wissen/src/main/res/values/strings.xml",
)
