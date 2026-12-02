package app.atemkraft.domain

/**
 * Kurzform einer Quelle wie auf den Tafeln (RN-3 „Nam u. a. 2024“, RN-15 „Shaffer & Meehan 2020“, RN-48):
 * Nachnamen ohne Initialen, „et al.“ als „u. a.“ (mit geschütztem Leerzeichen), dann das Jahr samt
 * Buchstaben („Fincham u. a. 2023a“). Gelesen aus dem Kopf von [Reference.citation] („Nam T. G. et al.
 * (2024): …“); passt er nicht in dieses Schema, bleibt das ganze Zitat (nichts wird erfunden oder gekürzt,
 * was nicht sicher erkannt ist).
 */
fun Reference.shortLabel(): String {
    val head = CITATION_HEAD.find(citation) ?: return citation
    val authors = head.groupValues[1].trim()
    val year = head.groupValues[2]
    val etAl = authors.endsWith(ET_AL)
    val names = authors.removeSuffix(ET_AL).trim().split(" & ").map { it.surname() }
    if (names.isEmpty() || names.any { it.isEmpty() }) return citation
    val who = if (etAl) "${names.first()} $AND_OTHERS" else names.joinToString(" & ")
    return "$who $year"
}

/** Nachname: die Wörter vor den Initialen („Van Diest I.“ → „Van Diest“). */
private fun String.surname(): String = trim().split(' ').takeWhile { !INITIAL.matches(it) }.joinToString(" ")

private val CITATION_HEAD = Regex("""^(.+?) \((\d{4}[a-z]?)\):""")
private val INITIAL = Regex("""\p{Lu}\.(-\p{Lu}\.)?""")
private const val ET_AL = " et al."
private const val AND_OTHERS = "u. a."
