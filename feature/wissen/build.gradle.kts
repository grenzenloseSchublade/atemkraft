// Wissen und Atem-Atlas (Neubau v3.0, Scheibe 6; Tafeln RN-7, RN-8, RN-8b, RN-9, RN-10, später RN-37, RN-38, RN-56):
// Wissen mit seinen Wegen hinein, der Körper mit drei Zonen in den Schichten Anatomie und Energetik, das Zonen-Blatt
// „Was hier passiert“. Paket app.atemkraft.ui.wissen; kennt Raum, Tafel und Übungen nicht (CODE-01), die App-Schale
// verbindet sie (Tafel, „Alle Übungen“, Yoga-Lehre über ihre Routen). Inhalte nur aus :core:content. Genutzt nur hinter
// BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.wissen"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Inhalte des Atlas, Übungen (Namen für „Setzt hier an“) und das Glossar; keine Repositories, nichts gespeichert.
    implementation(project(":core:content"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Nur das reine Modell (Zonen, Vorgaben, Quellen); die Wege prüft RaumNavigationTest in :app.
    testImplementation(libs.junit)
}
