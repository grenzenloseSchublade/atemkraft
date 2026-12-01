// Speicher (Neubau v3.0, DECISIONS „v3-Architektur“): Room samt Schema-Ordner, DataStore „settings“,
// Repositories und Sicherung. Pakete, Datenbank- und Dateinamen bleiben eingefroren
// (docs/spec/v3-migration.md §1); SDK, JVM-Ziel und Lint kommen aus build.gradle.kts im Wurzelordner.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.core.data"

    // Exportierte Room-Schemas (schemas/) für MigrationTestHelper: Robolectric sieht nur die Assets der
    // getesteten Variante, nicht die des test-Sourcesets. Deshalb liegen die paar KB Schema-JSON auch in
    // der Debug-APK der App, nie im Release.
    sourceSets.getByName("debug").assets.directories += "$projectDir/schemas"
}

// Room schreibt jedes Datenbankschema als JSON nach schemas/ (eingecheckt, SEC-STORE-03). Der Ordner heißt
// nach dem vollen Klassennamen der Datenbank; eine neue Version gehört in denselben Commit wie die Migration.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    api(project(":core:domain"))
    api(project(":core:content"))

    // Room und DataStore stehen in der öffentlichen API (AtemkraftDatabase, DAOs, SettingsRepository(store)).
    api(libs.androidx.datastore.preferences)
    api(libs.androidx.room.runtime)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    ktlintRuleset(libs.compose.rules.ktlint)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.room.testing)
}
