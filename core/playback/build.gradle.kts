// Abläufe, Ton, Haptik, Stimmen und Service (Neubau v3.0, DECISIONS „v3-Architektur“): cue/ und playback/.
// `R` und Versionsname gehören der App; sie kommen über PlaybackResources und den Konstruktor von
// VoiceModelManager herein (docs/spec/v3-migration.md §2 Schritt 6). Die Services stehen weiter mit
// unverändertem Klassennamen im Manifest der App (JOB_ID 2900, Kanäle, Benachrichtigung 2901).
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.core.playback"
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    api(project(":core:data"))

    // Neuronale Offline-TTS-Engine (Piper/VITS „Thorsten") – AAR bringt Native-Libs + Kotlin-API.
    // Von JitPack, byte-gleich mit dem Upstream-Release, SHA-256 in gradle/verification-metadata.xml.
    // Die AAR-Koordinate (Gruppe …sherpa-onnx) statt des Sammel-POMs com.github.k2-fsa:sherpa-onnx,
    // das sherpa-onnx-jvm nachzöge; nicht transitiv, damit nie etwas anderes mitkommt. Keep-Regeln für
    // JNI und das Packen der Native-Libs bleiben in :app (app/proguard-rules.pro, packaging).
    implementation(libs.sherpa.onnx) { isTransitive = false }
    // Zum Entpacken des heruntergeladenen Stimmmodells (.tar.bz2): reines Java, keine Native-Libs.
    implementation(libs.commons.compress)
    implementation(libs.androidx.core.ktx)
    ktlintRuleset(libs.compose.rules.ktlint)

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
}
