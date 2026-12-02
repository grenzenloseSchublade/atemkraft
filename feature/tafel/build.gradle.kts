// Tafel einer Übung (Neubau v3.0, Scheibe 4; Tafeln RN-3, RN-15, RN-17, RN-47, RN-48, RN-49, später RN-16, RN-31):
// Kopf mit ◉, Mechanik im echten Takt, Anleitung, Hinweise, Studienlage, Lehre, Begriffe, Quellen, Siehe auch und
// „Zuletzt geübt“; Gewohnheiten als Lese-Tafel. Paket app.atemkraft.ui.tafel; kennt Raum, Ablauf und Übungen nicht
// (CODE-01), die App-Schale verbindet sie (Beginnen über den Raum). Genutzt nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.tafel"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Repositories, Inhalte und die Anpassungsregel (`ExerciseAdjustment`: Was dasteht, ist, was läuft).
    implementation(project(":core:playback"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Nur das reine Modell der Tafel (Reihenfolge, Verweise); die Wege prüft RaumNavigationTest in :app.
    testImplementation(libs.junit)
}
