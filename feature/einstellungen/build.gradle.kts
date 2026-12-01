// Einstellungen „Atemraum“ (Neubau v3.0; Tafeln RN-11, RN-50): in Scheibe 1 nur die vorläufige Seite –
// Atemfigur, „Beim Atmen dunkel“, „Führen mit“ und die Schicht „Ton und Welle“ mit Vorhören. Die ganze
// Seite (Stimmen, Erinnerung, Sicherung, Über) folgt in Scheibe 6. Paket app.atemkraft.ui.einstellungen;
// kennt Raum und Ablauf nicht (CODE-01). Genutzt nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.einstellungen"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Einstellungen (SettingsRepository) und Vorhören (PreviewCuePlayer, GongPreview).
    implementation(project(":core:playback"))
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
}
