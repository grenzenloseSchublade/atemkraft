// Test-Bausteine für alle Module (Neubau v3.0, docs/spec/v3-migration.md §2 Schritt 8): Fakes, Test-Matrix
// und die Gate-Befunde ohne Bezug zur Oberfläche. Harness, ANATOMIE- und Bedienelement-Befunde lesen Tokens
// und Bausteine aus ui/ und bleiben in den Tests von :app, solange es kein :core:designsystem gibt.
// Nur als testImplementation eingebunden, nie in der App.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.core.testing"
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    // Fakes für :core:data, die stumme Vorschau für :core:playback; die Gate-Befunde lesen Compose-Semantik.
    api(project(":core:playback"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    ktlintRuleset(libs.compose.rules.ktlint)
}
