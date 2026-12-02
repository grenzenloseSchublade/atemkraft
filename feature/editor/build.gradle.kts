// Muster-Editor (Neubau v3.0, Scheibe 5, Pakete P3 und P4; Tafeln RN-27, RN-51, später RN-28, RN-52): Kurve mit
// Griffen, Werkzeug, Ablauf, Hinweis „intensiv“, Lehre, „Danach Stille“, Startleiste; ein Entwurf speichert mit der
// Diskette und fragt beim Verlassen nach, ein bestehendes Muster speichert selbst. Paket app.atemkraft.ui.editor; kennt
// Raum, Ablauf, Übungen, Tafel und Meins nicht (CODE-01), die App-Schale verbindet sie (Beginnen über den Raum, die
// Tafel nach „Speichern“ über ihre Route). Genutzt nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.editor"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Repositories, das Modell des Editors (`PatternEdit`, `DraftHandle`), Namen nach der Form und die Plan-Fabrik
    // (Dauer und Stille wie beim Beginnen).
    implementation(project(":core:playback"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
    // Die Wege und das Speichern prüft RaumNavigationTest in :app, das Modell PatternEditTest in :core:data.
    testImplementation(libs.junit)
}
