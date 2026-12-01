// Test-Bausteine für alle Module (Neubau v3.0, docs/spec/v3-migration.md §2 Schritt 8): Fakes, Test-Matrix,
// Harness-Gerüst und Gate-Befunde. Nur als testImplementation eingebunden, nie in der App.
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
    api(project(":core:data"))
    ktlintRuleset(libs.compose.rules.ktlint)
}
