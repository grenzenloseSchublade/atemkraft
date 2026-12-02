// „Meins“ (Neubau v3.0, Scheibe 5; Tafeln RN-6, RN-29, RN-30, RN-57, RN-26, RN-42 lf1–lf3): die letzten sieben
// Tage als schlichte Punkte, vier Wochen, das Logbuch mit Eintrag-Blatt und Leeren, „Tut mir gut“, eigene Muster und
// das Blatt „Muster des Tages“. Paket app.atemkraft.ui.meins; kennt Raum, Ablauf, Übungen, Tafel und Editor nicht
// (CODE-01), die App-Schale verbindet sie (Beginnen über den Raum, Tafel und Editor über ihre Routen). Genutzt nur
// hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.meins"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Repositories, Logbuch-Modell, Namen der Muster und die Plan-Fabrik (Dauer und Kurve mit der gespeicherten Anpassung).
    implementation(project(":core:playback"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Nur das reine Modell (Reihenfolge, Leerzustände, Zeilen); die Wege prüft RaumNavigationTest in :app.
    testImplementation(libs.junit)
}
