// Ablauf „Atemraum“ (Neubau v3.0, Scheibe 1; Tafeln RN-18, RN-4, RN-45, RN-45b, RN-45c, RN-5, RN-21, RN-22):
// das Vollbild einer Sitzung über dem Raum (Countdown, Atmen, Pause, Stille, Nachspüren) und die
// Mini-Leiste, alles aus dem Zustand des Ablauf-Kerns (SessionEngine). Paket app.atemkraft.ui.ablauf; kennt
// den Raum nicht (CODE-01). Genutzt nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.ablauf"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:playback"))
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Nur die Drossel der Live-Region (reines Kotlin); die Wege prüft RaumNavigationTest in :app.
    testImplementation(libs.junit)
}
