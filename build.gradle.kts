plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.ktlint) apply false
}

// Gemeinsame Einstellungen aller Android-Bibliotheken des Neubaus v3.0 (jedes Modul mit `com.android.library`:
// :core:data, :core:designsystem, :core:playback, :core:testing und die acht :feature:*): dieselben SDK-Stände,
// dasselbe JVM-Ziel und dasselbe Lint-Gate wie :app (app/build.gradle.kts), damit ein Umzug in ein Modul keine Prüfung
// abschwächt.
subprojects {
    pluginManager.withPlugin("com.android.library") {
        extensions.configure<com.android.build.api.dsl.LibraryExtension> {
            compileSdk = 37
            defaultConfig { minSdk = 26 }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            lint {
                abortOnError = true
                warningsAsErrors = true
                disable += setOf(
                    "GradleDependency",
                    "AndroidGradlePluginVersion",
                    "NewerVersionAvailable",
                    "OldTargetApi",
                    "ChromeOsAbiSupport",
                )
            }
            // Robolectric braucht echte Ressourcen und Assets (Room-Schemas für den Migrationstest).
            testOptions { unitTests.isIncludeAndroidResources = true }
        }
    }
}
