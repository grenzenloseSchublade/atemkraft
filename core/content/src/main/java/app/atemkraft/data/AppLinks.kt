package app.atemkraft.data

/**
 * Konstante `https://`-Ziele der Seite „Über“ der neuen Oberfläche (RN-36), die der Browser öffnet – kein App-Traffic
 * (SEC-PRIV-02, Endpunkt-Tabelle in docs/SECURITY.md). Dieselben Adressen wie der Über-Screen von 2.11, der seine
 * Konstanten behält.
 */
object AppLinks {
    /** Quellcode des Projekts. */
    const val SOURCE = "https://github.com/grenzenloseSchublade/atemkraft"

    /** Datenschutzerklärung (SEC-PRIV-05). */
    const val PRIVACY = "https://github.com/grenzenloseSchublade/atemkraft/blob/main/docs/PRIVACY.md"

    /** Vollständige Liste der Fremdbausteine samt Lizenztexten. */
    const val LICENSES = "https://github.com/grenzenloseSchublade/atemkraft/blob/main/THIRD_PARTY_LICENSES.md"
}
