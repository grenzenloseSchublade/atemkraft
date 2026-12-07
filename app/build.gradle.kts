import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.ktlint)
}

// Release-Keystore + Passwörter liegen außerhalb des Repo-Baums (SEC-BUILD-02).
// Suchreihenfolge: Pfad aus ATEMKRAFT_KEYSTORE_PROPERTIES (CI, anderer Rechner),
// sonst ~/.config/atemkraft/keystore.properties (lokaler Maintainer, Standard),
// sonst keystore.properties im Projekt-Root (alter Checkout, gitignored).
// Ist die Variable gesetzt, die Datei aber nicht da, bricht der Build ab: Wer explizit
// einen Keystore verlangt, soll nicht stillschweigend etwas anderes bekommen.
val keystoreEnvPath = providers.environmentVariable("ATEMKRAFT_KEYSTORE_PROPERTIES").orNull
    ?.takeIf { it.isNotBlank() }
val keystorePropsFile = if (keystoreEnvPath != null) {
    File(keystoreEnvPath).also {
        if (!it.isFile) {
            throw GradleException(
                "ATEMKRAFT_KEYSTORE_PROPERTIES zeigt auf '$keystoreEnvPath', die Datei existiert nicht.",
            )
        }
    }
} else {
    File(System.getProperty("user.home"), ".config/atemkraft/keystore.properties").takeIf { it.isFile }
        ?: rootProject.file("keystore.properties").takeIf { it.isFile }
}
// Liegt die Properties-Datei außerhalb des Projekts, gilt ein relativer storeFile relativ zu ihr.
val keystoreOutsideProject = keystorePropsFile != null && keystorePropsFile != rootProject.file("keystore.properties")
val keystoreProps = keystorePropsFile
    ?.let { f -> Properties().apply { f.inputStream().use { load(it) } } }
// Nur für lokale Tests minifizierter Builds ohne Release-Key: -PallowDebugSignedRelease=true.
// Bewusst Opt-in, damit eine debug-signierte APK nie versehentlich als Release rausgeht.
val allowDebugSignedRelease = providers.gradleProperty("allowDebugSignedRelease").orNull == "true"
// Prüf-Build in scripts/check.sh: Release bauen (R8, Shrinking, lintVital), aber nie signieren –
// auch wenn lokal ein Release-Keystore liegt. Der Key wird nur für echte Releases benutzt.
val unsignedRelease = providers.gradleProperty("unsignedRelease").orNull == "true"
// Wird in diesem Aufruf ein App Bundle gebaut? Dann ohne ABI-Splits (siehe splits unten).
val buildsBundle = gradle.startParameter.taskNames.any { it.substringAfterLast(':').startsWith("bundle") }

android {
    namespace = "app.atemkraft"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.atemkraft"
        minSdk = 26
        targetSdk = 36
        versionCode = 44
        versionName = "2.11.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Nur echte Geräte-ABIs mitliefern (sherpa-onnx-AAR enthält auch x86/x86_64 für Emulatoren).
        // Spart ~2/3 der Native-Libs-Größe; arm64 deckt fast alle modernen Geräte, arm32 die alten.
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a")
        }
    }

    // Für GitHub je eine APK pro Architektur plus Universal-APK (SEC-BUILD-05, Namensschema in der
    // Release-Checkliste): Die Universal-APK wird `atemkraft-vX.Y.Z.apk`, gegen sie vergleicht
    // F-Droid (`Binaries:`); die ABI-APKs sind nur kleinere Downloads. Alle tragen denselben
    // versionCode – Play bekommt das App Bundle und teilt selbst, ein ABI-Versatz ist unnötig.
    // Beim App Bundle sind Splits aus: AGP bricht sonst mit Ressourcen-Shrinking ab
    // (issuetracker.google.com/402800800). Deshalb bundleRelease in einem eigenen Gradle-Aufruf.
    splits {
        abi {
            isEnable = !buildsBundle
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = true
        }
    }

    packaging {
        jniLibs {
            // C- und C++-API von sherpa-onnx: Die Kotlin-API lädt nur libsherpa-onnx-jni.so, und
            // die hängt allein von libonnxruntime.so ab (readelf: kein NEEDED auf die API-Libs,
            // keine Namen davon in der JNI-Lib oder den Klassen). Spart je ABI rund 5 MB.
            excludes += setOf("**/libsherpa-onnx-c-api.so", "**/libsherpa-onnx-cxx-api.so")
            // Native Libs unverändert aus dem AAR übernehmen statt sie mit dem NDK erneut zu
            // strippen: Das Ergebnis hängt sonst davon ab, ob und welches NDK installiert ist
            // (reproduzierbarer Build, SEC-BUILD-06), und die Libs bleiben byte-gleich mit Upstream.
            keepDebugSymbols += "**/*.so"
        }
    }

    // Einsprachig Deutsch (TEXT-03): Nur deutsche Ressourcen ins APK, auch aus Bibliotheken
    // (sonst kämen Dutzende fremde values-xx mit); res/xml/locales_config.xml meldet dem System
    // (Android 13+, Spracheinstellung je App) dieselbe eine Sprache.
    androidResources {
        localeFilters += "de"
    }

    signingConfigs {
        // Fester Debug-Keystore im Projekt -> stabile Signatur über alle (Container-)Builds.
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (keystoreProps != null && keystorePropsFile != null) {
            fun prop(key: String): String = keystoreProps.getProperty(key)?.takeIf { it.isNotBlank() }
                ?: throw GradleException("'$key' fehlt in ${keystorePropsFile.path}.")
            create("release") {
                // Relativer storeFile: bei keystore.properties im Root wie bisher relativ zu app/,
                // sonst relativ zur Properties-Datei (liegt dort meist daneben).
                val storePath = prop("storeFile")
                storeFile = if (keystoreOutsideProject && !File(storePath).isAbsolute) {
                    File(keystorePropsFile.absoluteFile.parentFile, storePath)
                } else {
                    file(storePath)
                }
                storePassword = prop("storePassword")
                keyAlias = prop("keyAlias")
                keyPassword = prop("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Emulatoren/ChromeOS: Debug-Builds zusätzlich mit x86_64 (Release bleibt schlank).
            ndk { abiFilters += "x86_64" }
            // Eigene Kennung: Debug läuft neben der Release-App, jede mit eigenen Daten
            // (Eigentümer 2026-11-27). Name und statische Shortcuts im Sourceset src/debug.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Echter Release-Key, wenn gefunden. Sonst UNSIGNIERT (app-release-unsigned.apk):
            // Genau das erwartet F-Droid, das selbst signiert. Ein stiller Debug-Key-Fallback
            // würde Release-Artefakte mit öffentlich bekanntem Schlüssel erzeugen.
            signingConfig = when {
                unsignedRelease -> null
                signingConfigs.findByName("release") != null -> signingConfigs.getByName("release")
                allowDebugSignedRelease -> signingConfigs.getByName("debug")
                else -> null
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    // Keine verschlüsselten Abhängigkeits-Metadaten in APK/AAB (SEC-BUILD-03): Nur Google kann
    // sie lesen, und F-Droid lehnt APKs mit diesem Signatur-Block ab.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    // Kotlin übernimmt das JVM-Ziel aus targetCompatibility (eingebautes Kotlin seit AGP 9).
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Android Lint als Gate (docs/STYLEGUIDE.md §13.1): jede Warnung ist ein Fehler. Aus sind
    // nur Versions-Hinweise (Updates laufen über Dependabot, targetSdk zieht der Maintainer von Hand)
    // und ChromeOS-ABIs (bewusst nur ARM).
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

    // Upgrade-Test (UpgradeFromV211Test): die Sicherungs-Fixtures aus :core:data als Test-Ressourcen, ohne Kopie –
    // jede neue Datei dort läuft so auch durch den Import der App.
    sourceSets.getByName("test").resources.directories += "$rootDir/core/data/src/test/resources/backup"

    // Screenshot-Tests (Robolectric + Roborazzi) brauchen echte Ressourcen statt Stubs.
    testOptions {
        unitTests.isIncludeAndroidResources = true
        // Hohe Screenshots (bis 8000 dp bei fontScale 2,0) brauchen mehr als den Standard-Heap.
        unitTests.all { it.maxHeapSize = "4g" }
    }
}

// ktlint mit Compose-Regeln (docs/STYLEGUIDE.md CODE-04, CODE-06); Regeln in .editorconfig.
// Ohne Baseline: Jeder Fund ist ein Fehler (die letzten Altlasten sind seit 2026-10-19 behoben).
ktlint {
    version.set(libs.versions.ktlint)
}

// Regeltests lesen Baselines und Wortlisten aus config/ und prüfen die öffentlichen Texte
// (README, PRIVACY, Release-Notes, Store) und den STYLEGUIDE (bis 3.0 las ThemeContrastTest dort die Kontrasttabellen):
// als Test-Eingabe registrieren, sonst hält Gradle die Tests nach einer reinen Text- oder
// Baseline-Änderung für aktuell und überspringt sie.
tasks.withType<Test>().configureEach {
    inputs.dir(rootProject.file("config"))
        .withPropertyName("regelConfig")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.files(
        rootProject.file("README.md"),
        rootProject.file("docs/PRIVACY.md"),
        rootProject.file("docs/STYLEGUIDE.md"),
        rootProject.fileTree("docs/release-notes"),
        rootProject.fileTree("fastlane/metadata"),
    )
        .withPropertyName("oeffentlicheTexte")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}

// Bilder der Screenshot-Tests zum Ansehen (STYLEGUIDE §13.1): `recordRoborazziDebug` schreibt sie samt `.tsv` der Befunde nach
// build/outputs/roborazzi/. Referenzbilder im Repo gibt es seit 2026-12-05 nicht mehr (Eigentümer); scripts/check.sh führt
// testDebugUnitTest, die Gates laufen dort über alle Szenen. Beim Aufnehmen läuft der Test immer neu: Ein Treffer aus dem
// Build-Cache schriebe keine Bilder.
val recordScreenshots = gradle.startParameter.taskNames.any { it.substringAfterLast(':').startsWith("recordRoborazzi") }
tasks.withType<Test>().configureEach {
    if (recordScreenshots) {
        outputs.upToDateWhen { false }
        outputs.cacheIf { false }
    } else {
        // Vorher/Nachher-Bilder des Design-Audits (kein Gate, Entscheid 2026-12-05): nur beim Aufnehmen, nie in check.sh.
        //   scripts/build.sh :app:recordRoborazziDebug --tests '*DesignAuditTest'
        filter.excludeTestsMatching("*.DesignAuditTest")
    }
}

// Store-Bilder (fastlane/metadata/android/*/images, docs/STORE.md) nur auf Wunsch:
//   scripts/build.sh testDebugUnitTest --tests '*StoreScreenshotTest' -PstoreScreenshots
// Ohne den Schalter schließt jeder Testlauf (auch scripts/check.sh) die Klasse aus und schreibt
// keine Bilder; mit ihm läuft der Test immer neu, weil seine Ausgabe außerhalb von build/ liegt.
val storeScreenshots = providers.gradleProperty("storeScreenshots").isPresent
val storeMetadataDir = rootProject.file("fastlane/metadata/android").absolutePath
tasks.withType<Test>().configureEach {
    if (storeScreenshots) {
        systemProperty("atemkraft.storeOut", storeMetadataDir)
        outputs.upToDateWhen { false }
    } else {
        filter.excludeTestsMatching("*.StoreScreenshotTest")
    }
}

// Lichtmessung der Atemfigur (Werkzeug, kein Gate, Zielgerade 3.0 P0): größter Lichtsprung je 100 ms an den Wechseln, nur auf
// Wunsch und nie in scripts/check.sh:
//   scripts/build.sh :app:testDebugUnitTest --tests '*LichtMessungTest' -PlichtMessung          (Zahlen)
//   scripts/build.sh :app:testDebugUnitTest --tests '*LichtMessungTest' -PlichtMessung=bilder   (dazu jedes Bild)
// Ausgabe in app/build/outputs/lichtmessung/; mit dem Schalter läuft der Test immer neu.
val lichtMessung = providers.gradleProperty("lichtMessung")
val lichtMessungOut = layout.buildDirectory.dir("outputs/lichtmessung").get().asFile.absolutePath
tasks.withType<Test>().configureEach {
    if (lichtMessung.isPresent) {
        systemProperty("atemkraft.lichtOut", lichtMessungOut)
        systemProperty("atemkraft.lichtBilder", (lichtMessung.get() == "bilder").toString())
        outputs.upToDateWhen { false }
    } else {
        filter.excludeTestsMatching("*.LichtMessungTest")
    }
}

// Deutliche Warnung beim Paketieren statt beim Konfigurieren: So erscheint sie nur bei
// Release-Builds (nicht bei jedem assembleDebug) und auch bei Configuration-Cache-Treffern.
if (keystoreProps == null || unsignedRelease) {
    val releaseSigningWarning = when {
        unsignedRelease ->
            "HINWEIS: Prüf-Build, Release bewusst UNSIGNIERT (-PunsignedRelease=true). Nicht verteilen."

        allowDebugSignedRelease ->
            "WARNUNG: Release wird mit dem DEBUG-Key signiert (-PallowDebugSignedRelease=true). " +
                "Nur für lokale Tests, nicht verteilen."

        else ->
            "WARNUNG: Kein Release-Keystore gefunden (ATEMKRAFT_KEYSTORE_PROPERTIES / keystore.properties). " +
                "Release wird UNSIGNIERT gebaut (app-release-unsigned.apk) – passend für F-Droid, " +
                "nicht installierbar. Für einen debug-signierten Test-Build: -PallowDebugSignedRelease=true."
    }
    tasks.matching { it.name == "packageRelease" || it.name == "bundleRelease" }.configureEach {
        doFirst { logger.warn(releaseSigningWarning) }
    }
}

dependencies {
    // Module des Neubaus v3.0 (docs/spec/v3-migration.md §2); Pakete bleiben app.atemkraft.*.
    implementation(project(":core:domain"))
    implementation(project(":core:content"))
    implementation(project(":core:data"))
    implementation(project(":core:playback"))
    // Designsystem der Oberfläche „Atemraum“ (Tokens, Schrift, Bausteine).
    implementation(project(":core:designsystem"))
    // Seiten der Oberfläche „Atemraum“; die Schale in :app (AtemraumApp) verbindet sie.
    implementation(project(":feature:raum"))
    implementation(project(":feature:ablauf"))
    implementation(project(":feature:einstellungen"))
    implementation(project(":feature:uebungen"))
    implementation(project(":feature:tafel"))
    implementation(project(":feature:meins"))
    implementation(project(":feature:editor"))
    implementation(project(":feature:wissen"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.core)

    debugImplementation(libs.compose.ui.tooling)
    ktlintRuleset(libs.compose.rules.ktlint)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.test.manifest)
}
