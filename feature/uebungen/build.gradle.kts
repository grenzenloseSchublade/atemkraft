// „Alle Übungen“ (Neubau v3.0, Scheibe 3; Tafeln RN-13, RN-14, RN-42 #filter-leer, später RN-46): jede Übung
// nach Familie, Atemform oder A–Z, Filter (UND, mit Trefferzahl), Gewohnheiten und eigene Muster; Suche und
// Anlässe folgen in Paket P3. Paket app.atemkraft.ui.uebungen; kennt Raum und Ablauf nicht (CODE-01), die
// App-Schale verbindet sie (▶ beginnt über den Raum). Genutzt nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.uebungen"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Repositories, Inhalte und die Plan-Fabrik (`SessionPlanFactory.adjusted`: Was dasteht, ist, was läuft).
    implementation(project(":core:playback"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Nur die reine Liste (Familien, Filter, Register); die Wege prüft RaumNavigationTest in :app.
    testImplementation(libs.junit)
}
