// Raum „Atemraum“ (Neubau v3.0, Scheibe 1; docs/konzept/navigation.md, Tafeln RN-1, RN-2, RN-12, RN-44):
// Gruß und Vorschlag nach Tageszeit, die Form, „Zuletzt“ und „Tut mir gut“, „Lieber nur Stille“, „Wie ist
// dir gerade?“, die Schicht „Mehr“ und die ehrlichen Platzhalter späterer Seiten. Paket app.atemkraft.ui.raum:
// Die Stil-Checks gelten wie für ui/<feature> der App; der Raum kennt den Ablauf nicht (CODE-01), die
// App-Schale verbindet beide. Genutzt nur hinter BuildConfig.V3_UI.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "app.atemkraft.feature.raum"
    buildFeatures { compose = true }
}

ktlint {
    version.set(libs.versions.ktlint)
}

dependencies {
    implementation(project(":core:designsystem"))
    // Plan-Fabrik und Kern (SessionEngine), darüber Repositories und Inhalte.
    implementation(project(":core:playback"))
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    ktlintRuleset(libs.compose.rules.ktlint)
}
