import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Fachlogik als reines Kotlin (Neubau v3.0, DECISIONS „v3-Architektur“): ohne Android und ohne JVM-API,
// damit das Modul später als KMP-commonMain übersetzbar bleibt (IOS_PLAN §4, Check domain-platform).
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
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
    // Coroutines und Serialisierung stehen in der öffentlichen API (Flows, Scopes, @Serializable).
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.serialization.json)
    ktlintRuleset(libs.compose.rules.ktlint)

    testImplementation(libs.junit)
}
