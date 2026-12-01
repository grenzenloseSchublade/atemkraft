package app.atemkraft.domain

/**
 * Antwort am Ende einer Sitzung („Nachspüren“, SEC-LEGAL-04) als eigener Typ statt eines nackten
 * [Feeling]: Heute trägt sie nur das Wort. Die Körperzone (Kopf, Brust, Bauch; `FeltZone` im
 * Konzept adr-nachtrag §4, Room-Schema 9) kommt später als weiteres, optionales Feld dazu, ohne dass
 * sich [Feeling] und seine eingefrorenen Namen (CODE-05) ändern und ohne neue Wege durch den
 * Ablauf-Kern. [feeling] ist deshalb schon jetzt optional: Später darf jemand nur eine Zone wählen.
 * Die App rechnet nie damit (keine Summe, kein Trend, keine Empfehlung).
 */
data class FeelingAnswer(val feeling: Feeling? = null) {
    /** Nichts gewählt: kein Wort (und später keine Zone). */
    val isEmpty: Boolean get() = feeling == null
}
