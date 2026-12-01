package app.atemkraft.data

import app.atemkraft.domain.UnicodeNormalizer
import java.text.Normalizer

/** [UnicodeNormalizer] der JVM für die Suche ([app.atemkraft.domain.SituationSearch]); `domain/` bleibt so ohne JVM-API. */
object JvmUnicodeNormalizer : UnicodeNormalizer {
    override fun composed(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFC)

    override fun decomposed(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD)
}
