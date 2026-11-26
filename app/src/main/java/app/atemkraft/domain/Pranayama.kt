package app.atemkraft.domain

/**
 * Ein Grundlagen-Abschnitt der Seite „Pranayama“ im Tab „Lernen“ (Nutzer 2026-10-23: Yoga-Theorie
 * mit Praxis verbinden). [teaser] ist ein geschlossener Satz (≤ ~95 Zeichen, TEXT-Teaser-Regel),
 * [paragraphs] führen denselben Punkt aus; [source] nennt die Lehrquelle (Vers oder Buch).
 * Sanskrit klein in IAST zwischen Sternchen (TEXT-14).
 */
data class PranayamaTopic(
    val id: String,
    val title: String,
    val teaser: String,
    val paragraphs: List<String>,
    val source: String? = null,
)

/**
 * Eine Technik im Praxisteil der Seite „Pranayama“: [name] wie in der App (Eigenname, aufrecht),
 * [sanskrit] in IAST zwischen Sternchen, [pronunciation] als deutsche Lesehilfe („udsch-dschá-jii“),
 * [teaser] ein geschlossener Satz (≤ ~95 Zeichen). Aufgeklappt: [tradition] (Herkunft, zuschreibend
 * formuliert), [howTo] (Anleitung), [studies] (ehrliche Einordnung mit Autor und Jahr), [safety].
 * [exerciseId] verweist auf eine Übung der App („Üben ›“); ohne sie ist die Technik nur erklärt
 * (z. B. Bandhas). [moreExerciseIds] sind weitere Übungen derselben Technik (Viloma II neben
 * Viloma I), je ein eigener Verweis. Die Studienlage kommt bei einer Technik mit Übung aus der
 * Übung (`Pranayama.evidenceOf`), damit Seite und Detailseite nie auseinanderlaufen; [evidence]
 * gilt nur für Techniken ohne Übung, null = nicht eingestuft.
 *
 * Eine Stelle je Technik (L2, 2026-11-26): Die Lehre ([tradition], [teaser], [source]) steht nur
 * hier; der Abschnitt „Aus der Yoga-Lehre“ der Übung wird daraus gebaut (`Pranayama.lore`).
 * Studien und Sicherheit stehen nur an der Übung; bei einer Technik mit Übung bleiben [studies]
 * und [safety] null und die Seite liest sie dort (`Pranayama.studiesOf`, `Pranayama.safetyOf`).
 * Nur Techniken ohne Übung (Bandhas, Bhastrika …) tragen sie selbst.
 */
data class PranayamaTechnique(
    val id: String,
    val name: String,
    val sanskrit: String,
    val teaser: String,
    val tradition: String,
    val howTo: String,
    val studies: String? = null,
    val safety: String? = null,
    val pronunciation: String? = null,
    val source: String? = null,
    val exerciseId: String? = null,
    val moreExerciseIds: List<String> = emptyList(),
    val evidence: EvidenceLevel? = null,
)
