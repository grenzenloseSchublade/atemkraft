import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Inhalte (Übungen, Lehre, Glossar, Anlässe, Texte) als reines Kotlin (Neubau v3.0, DECISIONS „v3-Architektur“):
// ohne Android und ohne JVM-API wie :core:domain; Zugang über die Fassade Content. Paket bleibt app.atemkraft.data.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    api(project(":core:domain"))
    ktlintRuleset(libs.compose.rules.ktlint)

    testImplementation(libs.junit)
}
