// Designsystem „Atemraum“ (Neubau v3.0, docs/konzept/designsystem-v3.md): Tokens Look D (Nacht, Glut),
// gebündelte Schrift Atkinson Hyperlegible (OFL, gepinnt nach SEC-SUP-02), Typo-Skala und die Bausteine
// der neuen Oberfläche samt Atemfigur. Pakete app.atemkraft.ui.theme.v3 und app.atemkraft.ui.components.v3:
// Die Stil-Checks gelten für sie wie für ui/theme und ui/components der App. Seit dem Umschalten (Phase 5) die
// Oberfläche von Release und Debug; SDK, JVM-Ziel und Lint kommen aus build.gradle.kts im Wurzelordner.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.core.designsystem"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

// Der Kontrasttest rechnet die Tabelle in designsystem-v3.md nach, der Glyphentest liest die Schriften
// und die Texte der v3-Module: als Eingabe registriert, sonst hielte Gradle die Tests nach einer reinen
// Doku- oder Textänderung für aktuell.
tasks.withType<Test>().configureEach {
    inputs.file(rootProject.file("docs/konzept/designsystem-v3.md"))
        .withPropertyName("designsystemV3")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

dependencies {
    // Phase und Atemzug (BreathRhythm, PhaseType) stehen in der API der Atemfigur und der Rhythmuskurve.
    api(project(":core:domain"))

    api(platform(libs.compose.bom))
    api(libs.compose.ui)
    api(libs.compose.ui.graphics)
    api(libs.compose.material3)
    // Schicht: erst schließen, dann handeln (closeThen) läuft im Takt des Besitzers der Seite.
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)

    testImplementation(project(":core:content"))
    testImplementation(libs.junit)
}
