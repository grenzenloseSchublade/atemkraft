package app.atemkraft.domain

/**
 * Unicode-Normalformen für die Suche. Plattformabhängig (JVM: `java.text.Normalizer`), deshalb von
 * außen hineingereicht: `domain/` bleibt ohne JVM-APIs (IOS_PLAN §4, docs/spec/v3-migration.md §2).
 */
interface UnicodeNormalizer {
    /** Kanonisch zusammengesetzt (NFC). */
    fun composed(text: String): String

    /** Kanonisch zerlegt (NFD): Akzente als eigene Zeichen, die [SituationSearch.normalize] entfernt. */
    fun decomposed(text: String): String
}

/**
 * Befindens-Suche im Tab „Atmen“: findet zu einer freien Eingabe („kann nicht schlafen“,
 * „müde“) die passenden [SituationRecommendation]s – deterministisch, offline, ohne Modell.
 *
 * Regeln (bewusst eng, damit jede Zuordnung nachvollziehbar und prüfbar bleibt):
 * - **Normalisierung:** klein, ä/ö/ü/ß gleichwertig zu ae/oe/ue/ss, andere Akzente weg,
 *   Satzzeichen trennen Wörter.
 * - **Suchwörter:** Wörter ab [MIN_WORD] Zeichen, ohne Füllwörter („ich“, „bin“, „nicht“ …).
 *   Gibt es keins, ist die Suche noch nicht aktiv (`null`): Beim Tippen von „m“, „mü“ springt
 *   die Ansicht nicht auf „Nichts gefunden“.
 * - **Treffer:** Ein Suchwort trifft ein Wort aus Titel, Begründungssatz oder einem
 *   einwortigen Begriff, wenn es dieses Wort ganz ist oder dessen Anfang („müd“ → „müde“).
 *   Nie mitten im Wort, keine Tippfehler-Toleranz.
 * - **Gebeugt und zusammengesetzt:** Nur bei kuratierten Einzel-Begriffen ab [MIN_STEM]
 *   Buchstaben trifft auch ein Suchwort, das mit dem Begriff beginnt („Prüfungen“,
 *   „Prüfungsstress“ → „Prüfung“; „gestresste“ → „gestresst“). Titel und Begründungssätze
 *   bleiben beim Wortanfang, sonst fände „Ruhepuls“ jeden Satz mit „ruhig“. Enthält das
 *   Suchwort einen Diagnose-, Symptom-, Medikamenten- oder Verletzungs-Wortteil
 *   ([DIAGNOSIS_PARTS]: „Angststörung“, „Ruhepuls“, „Schlaftabletten“, „Sportverletzung“), gilt
 *   diese Verlängerung nicht – so etwas führt nie zu einer Übung.
 * - **Genauester Begriff gewinnt:** Treffen die Begriffe mehrerer Situationen dasselbe Suchwort,
 *   zählt nur der genaueste – gleich vor Wortanfang vor Verlängerung, unter Verlängerungen der
 *   längere Begriff. „Nachtschicht(en)“ führt so zu „Erschöpft“ (eigener Begriff), nicht über
 *   „nachts“ zum Einschlafen; „nachts“ bleibt beim Einschlafen, obwohl es „Nachtschicht“
 *   anfängt.
 * - **Wendungen:** Mehrwortige Begriffe („wach liegen“) treffen nur als Ganzes, ihr letztes
 *   Wort darf noch unvollständig sein. Die Wörter einer gefundenen Wendung gehören dann nur
 *   dieser Situation – „kann nachts wach liegen“ führt nicht über „wach“ zu „Wach &
 *   energiegeladen werden“.
 * - **Warn-Situationen** treffen nur über ihren Titel, nie über den Begründungssatz: Dessen
 *   Vorbehalt („nur, wenn du dich gesund und ausgeruht fühlst“) würde sonst „nicht gesund“
 *   oder „nicht ausgeruht“ ausgerechnet zu Wim Hof führen. Und sie erscheinen nur, wenn
 *   kein kuratierter Begriff einer anderen Situation trifft („müde, will wach werden“ zeigt
 *   „Erschöpft oder ausgelaugt“, nicht „Wach & energiegeladen werden“).
 * - **Verneinungen** werden nicht gedeutet: „nicht müde“ trifft wie „müde“. Raten wäre
 *   unzuverlässiger als ein ehrlicher Treffer, den man selbst einordnen kann.
 * - **Rangfolge:** mehr getroffene Suchwörter zuerst, sonst die Reihenfolge der Daten.
 * - **Bereiche** ([BreathingArea]) sind die zweite, breitere Ebene: Ihre kuratierten Wörter
 *   („beruhigen“, „Gleichgewicht“) laufen nach denselben Regeln mit (Wendungen, genauester
 *   Begriff), einen Titel- oder Satztext haben sie nicht. Ein Bereich mit Warnung („Aktivieren“)
 *   gilt wie eine Warn-Situation: nur sichtbar, wenn kein anderer kuratierter Begriff trifft.
 *   Im Ergebnis stehen erst die Anlässe, dann die Bereiche ([Results]).
 * - **Namen** (Konzeptprüfung 2026-11-25, A3): Wer eine Übung beim Namen sucht, findet ihre Karte
 *   direkt – vor allen Anlässen. Ein Suchwort trifft ein Wort des Namens ganz oder als Anfang
 *   („box“ → „Box-Atmung“, „wechsel“ → „Nadi Shodhana (Wechselatmung)“, „kapal“ → „Feueratmung
 *   (Kapalabhati)“); die Namen tragen ihre Übersetzung in Klammern, eine Liste von Synonymen gibt es
 *   nicht. Ziffern zählen zusammen ab drei: „4-7-8“ und „478“ treffen die 4-7-8-Atmung, „4444“ die
 *   Box-Atmung (aus der Id). „Yoga“ und „Pranayama“ (auch „Prāṇāyāma“, ab „prana“) treffen alle
 *   Übungen aus dem Yoga ([yogaIds]) und setzen [Results.yoga] – darunter führt ein Verweis zur
 *   Seite „Pranayama“. Nur Übungen mit Start ([exercises]); Programme bleiben bei ihrem Anlass.
 */
object SituationSearch {

    /** Kürzere Wörter sind zu unspezifisch für einen Wortanfang-Treffer. */
    const val MIN_WORD = 3

    /** Kürzere Begriffe verlängern kein Suchwort („Uni“ trifft nicht „Unikat“). */
    const val MIN_STEM = 4

    /**
     * Diagnose-, Symptom-, Medikamenten- und Verletzungs-Wortteile (normalisiert). Ein Suchwort,
     * das einen davon enthält, trifft keinen Begriff über dessen Verlängerung: „Angststörung“
     * ist nicht „Angst“, „Schlafapnoe“ und „Schlaftabletten“ nicht „Schlaf“, „Ruhepuls“ nicht
     * „Ruhe“, „Sportverletzung“ nicht „Sport“, „Haltungsschaden“ nicht „Haltung“.
     */
    val DIAGNOSIS_PARTS = Regex(
        "asthma|copd|depress|stoerung|krank|syndrom|schmerz|atemnot|herz|blutdruck|burnout|covid|" +
            "attacke|anfall|tinnitus|migraene|apnoe|allergi|phobie|trauma|zustand|zustaend|puls|" +
            "tablett|medikament|mittel|unfall|verletz|schaden",
    )

    /**
     * Füllwörter typischer Antworten auf „Wie fühlst du dich?“ (normalisiert). Sie treffen
     * nichts, weder in der Eingabe noch in Titel und Begründung.
     */
    private val stopWords = setOf(
        "ich", "mich", "mir", "mein", "meine", "meinen", "meinem", "meiner", "du", "dich", "dir",
        "sich", "uns", "wir", "man", "bin", "bist", "ist", "sind", "war", "waere", "habe", "hab",
        "hast", "hat", "haben", "kann", "kannst", "will", "moechte", "mag", "muss", "werde",
        "werden", "wird", "fuehle", "fuehlst", "fuehlt", "fuehlen", "fuehl", "geht", "gehts",
        "und", "oder", "aber", "auch", "noch", "schon", "nicht", "nichts", "kein", "keine",
        "keinen", "sehr", "total", "ganz", "etwas", "irgendwie", "bisschen", "einfach", "mal",
        "gerade", "jetzt", "heute", "immer", "wieder", "oft", "viel", "nur", "nie", "die", "der",
        "das", "dem", "den", "des", "ein", "eine", "einen", "einem", "einer", "zum", "zur", "mit",
        "von", "vom", "bei", "beim", "auf", "aus", "fuer", "vor", "nach", "seit", "wie", "was",
        "wenn", "weil", "dass", "hilft", "macht",
        // In einer Atem-App sagen diese Wörter nichts über das Befinden.
        "atem", "atmen", "atmung", "uebung", "ueben",
    )

    /** Normalisierte Form für den Vergleich (siehe Klassen-KDoc). */
    fun normalize(text: String, unicode: UnicodeNormalizer): String {
        val lower = unicode.composed(text).lowercase()
            .replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
        return unicode.decomposed(lower)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^\\p{L}\\p{Nd}]+"), " ")
            .trim()
    }

    private fun words(text: String, unicode: UnicodeNormalizer): List<String> = normalize(text, unicode).split(' ').filter { it.isNotEmpty() }

    private fun isSearchWord(word: String) = word.length >= MIN_WORD && word !in stopWords

    /**
     * Vergleichsdaten einer Situation oder eines Bereichs, einmal pro Suche aufbereitet. Warn-
     * Situationen treffen nur über ihren Titel, Bereiche nur über ihre Wörter.
     */
    private class Index(val rec: SituationRecommendation?, val area: BreathingArea?, unicode: UnicodeNormalizer) {
        val warn = rec?.warn ?: area?.warn ?: false
        private val keywordWords = (rec?.keywords ?: area?.keywords.orEmpty()).map { words(it, unicode) }
        val phrases = keywordWords.filter { it.size > 1 }
        val keywords = keywordWords.filter { it.size == 1 }.map { it.single() }
        val textWords = rec?.let { r ->
            (words(r.title, unicode) + if (r.warn) emptyList() else words(r.rationale, unicode)).filter(::isSearchWord)
        }.orEmpty()

        /** Genauigkeit des besten Begriffs für [word]; 0 = kein Begriff trifft. */
        fun keywordTier(word: String) = keywords.maxOfOrNull { tier(word, it) } ?: 0
        fun matchesText(word: String) = textWords.any { it.startsWith(word) }
    }

    /**
     * Ergebnis einer Suche: die Übungen, deren Name trifft ([exercises], zuerst gezeigt), dann die
     * passenden Anlässe und Bereiche, je beste zuerst. [yoga]: Die Suche fragte nach Yoga oder
     * Pranayama.
     */
    data class Results(
        val situations: List<SituationRecommendation>,
        val areas: List<BreathingArea>,
        val exercises: List<Exercise> = emptyList(),
        val yoga: Boolean = false,
    ) {
        val isEmpty: Boolean get() = situations.isEmpty() && areas.isEmpty() && exercises.isEmpty()
    }

    /** Suchwörter, die nach der Lehre fragen statt nach einer Übung (normalisiert, als Anfang ab [YOGA_MIN]). */
    private val yogaWords = listOf("yoga", "pranayama")
    private const val YOGA_MIN = 4
    private const val DIGITS_MIN = 3

    private fun digitsOf(text: String) = text.filter { it.isDigit() }

    /** Übungen, deren Name (oder Ziffernfolge) eines der Suchwörter trifft; Reihenfolge wie [exercises]. */
    private fun byName(words: List<String>, query: String, exercises: List<Exercise>, unicode: UnicodeNormalizer): List<Exercise> {
        val queryDigits = digitsOf(query).takeIf { it.length >= DIGITS_MIN }
        return exercises.filter { exercise ->
            val nameWords = words(exercise.name, unicode).filter(::isSearchWord)
            val digits = (digitsOf(exercise.name).takeIf { it.length >= DIGITS_MIN } ?: digitsOf(exercise.id)).takeIf { it.length >= DIGITS_MIN }
            words.any { w -> nameWords.any { it.startsWith(w) } } || (queryDigits != null && queryDigits == digits)
        }
    }

    /**
     * Wie genau [keyword] das Suchwort [word] trifft, höher ist genauer: gleich vor Wortanfang
     * des Begriffs vor Verlängerung; unter Verlängerungen zählt der längere Begriff. 0 = nichts.
     */
    private fun tier(word: String, keyword: String): Int = when {
        keyword == word -> TIER_EQUAL
        keyword.startsWith(word) -> TIER_START
        keyword.length >= MIN_STEM && word.startsWith(keyword) && !DIAGNOSIS_PARTS.containsMatchIn(word) -> keyword.length
        else -> 0
    }

    // Über jeder möglichen Wortlänge, damit Verlängerungen (Wert = Begriffslänge) darunter bleiben.
    private const val TIER_EQUAL = Int.MAX_VALUE
    private const val TIER_START = Int.MAX_VALUE - 1

    /** Startpositionen, an denen [phrase] in [words] steht; das letzte Wort darf ein Anfang sein. */
    private fun phraseStarts(words: List<String>, phrase: List<String>): List<Int> = (0..words.size - phrase.size).filter { start ->
        phrase.indices.all { j ->
            val w = words[start + j]
            w == phrase[j] || (j == phrase.lastIndex && w.length >= MIN_WORD && phrase[j].startsWith(w))
        }
    }

    /**
     * Passende Situationen und Bereiche zu [query], beste zuerst. `null`, solange die Eingabe kein
     * Suchwort enthält (dann zeigt der Tab die normale Übersicht); ein leeres Ergebnis heißt
     * „nichts gefunden“. [unicode] liefert die Plattform ([UnicodeNormalizer]).
     */
    fun search(
        query: String,
        situations: List<SituationRecommendation>,
        areas: List<BreathingArea> = emptyList(),
        exercises: List<Exercise> = emptyList(),
        yogaIds: Set<String> = emptySet(),
        unicode: UnicodeNormalizer,
    ): Results? {
        val words = words(query, unicode)
        val searchIdx = words.indices.filter { isSearchWord(words[it]) }
        // Eine reine Ziffernfolge („478“, „4-7-8“) ist auch ein Suchwort, aber nur für Namen.
        val digitQuery = digitsOf(query).length >= DIGITS_MIN
        if (searchIdx.isEmpty() && !digitQuery) return null
        val searchWords = searchIdx.map { words[it] }
        val yoga = searchWords.any { w -> w.length >= YOGA_MIN && yogaWords.any { it.startsWith(w) || w.startsWith(it) } }
        val named = (if (yoga) exercises.filter { it.id in yogaIds } else emptyList()) +
            byName(searchWords.filterNot { w -> yogaWords.any { it.startsWith(w) || w.startsWith(it) } }, query, exercises, unicode)
        val index = situations.map { Index(it, null, unicode) } + areas.map { Index(null, it, unicode) }

        // Wendungen zuerst: Ihre Wörter gehören der Situation der Wendung (erste gewinnt).
        val owner = HashMap<Int, Index>()
        index.forEach { s ->
            s.phrases.forEach { phrase ->
                phraseStarts(words, phrase).forEach { start ->
                    phrase.indices.forEach { owner.putIfAbsent(start + it, s) }
                }
            }
        }

        // Je Suchwort die Genauigkeit des besten Begriffs über alle Situationen und Bereiche.
        val best = searchIdx.associateWith { i -> index.maxOf { it.keywordTier(words[i]) } }
        fun keywordMatch(s: Index, i: Int) = best.getValue(i).let { b -> b > 0 && s.keywordTier(words[i]) == b }

        val scores = index.associateWith { s ->
            searchIdx.count { i -> owner[i]?.let { it === s } ?: (keywordMatch(s, i) || s.matchesText(words[i])) }
        }
        val keywordHit = index.any { s ->
            !s.warn && searchIdx.any { i -> owner[i] === s || (owner[i] == null && keywordMatch(s, i)) }
        }
        val hits = index
            .filter { scores.getValue(it) > 0 && !(it.warn && keywordHit) }
            .sortedByDescending { scores.getValue(it) } // stabil: Gleichstand behält die Datenreihenfolge
        return Results(
            situations = hits.mapNotNull { it.rec },
            areas = hits.mapNotNull { it.area },
            exercises = named.distinctBy { it.id },
            yoga = yoga,
        )
    }
}
