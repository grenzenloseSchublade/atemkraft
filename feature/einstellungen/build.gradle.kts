// Einstellungen „Atemraum“ (Neubau v3.0; Tafeln RN-11, RN-50, RN-57): die ganze Seite mit allen Schaltern von 2.11,
// der Schicht „Ton und Welle“ mit Vorhören und der Nachfrage „Logbuch leeren?“ (Scheibe 7 P1), Stimmen und Erinnerung
// (P2), Sicherung und Über (P3). Paket app.atemkraft.ui.einstellungen; kennt Raum und Ablauf nicht (CODE-01). Genutzt
// nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.einstellungen"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Einstellungen (SettingsRepository) und Vorhören (PreviewCuePlayer, GongPreview).
    implementation(project(":core:playback"))
    // Über: Fremdbausteine (ThirdParty), Links (AppLinks) und die Zahl der Übungen.
    implementation(project(":core:content"))
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Nur das ViewModel über echten Einstellungen (DataStore in einer Datei) und dem Logbuch im Speicher; die Wege prüft
    // RaumNavigationTest in :app.
    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
