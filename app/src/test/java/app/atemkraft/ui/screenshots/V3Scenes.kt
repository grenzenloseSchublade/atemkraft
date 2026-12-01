package app.atemkraft.ui.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.breathRhythm
import app.atemkraft.ui.components.v3.AtemIconButton
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.AtemSheet
import app.atemkraft.ui.components.v3.Band
import app.atemkraft.ui.components.v3.BandHeader
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.GuidancePart
import app.atemkraft.ui.components.v3.GuidanceStatusRow
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.RaumHeader
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.StillnessLine
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.TutMirGutMark
import app.atemkraft.ui.components.v3.TutMirGutToggle
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemraumTheme

/**
 * Szenen der Bausteine v3 (STYLEGUIDE §5.3) für die Gates des [ScreenshotHarness]: jeder Baustein
 * einmal mit den längsten Texten der Tafeln (Prototyp-Daten aus RN-NOTIZEN), die Atemfigur in allen
 * Varianten, Größen und in der Stille. Kein Referenzbild: Die Bausteine ändern sich bis zur Abnahme.
 */
@Composable
internal fun V3BausteineScene() {
    val resonance = BuiltInExercises.all.first { it.id == "resonanz" }
    val box = BuiltInExercises.all.first { it.id == "box-4-4-4-4" }
    val inhale = BreathFormState(fraction = 0.6f, phase = PhaseType.INHALE, cycleProgress = 0.15f)
    val still = BreathFormState(fraction = 0f, still = true)
    AtemraumTheme {
        Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
            RaumHeader(onMore = {})
            PageHeader(
                title = "Nadi Shodhana (Wechselatmung)",
                onBack = {},
                backDescription = "Zurück zu Alle Übungen",
                action = { TutMirGutToggle(marked = true, onMarkedChange = {}) },
            )
            BreathForm(BreathFormStyle.EMBER_WAVE, inhale)
            FormRow {
                BreathForm(BreathFormStyle.EMBER_WAVE, inhale, size = BreathFormSize.SMALL)
                BreathForm(BreathFormStyle.LIGHT_PEBBLE, inhale, size = BreathFormSize.SMALL)
                BreathForm(BreathFormStyle.CURVE_PEN, inhale, size = BreathFormSize.SMALL, rhythm = box.breathRhythm())
            }
            FormRow {
                BreathForm(BreathFormStyle.EMBER_WAVE, still, size = BreathFormSize.SMALL)
                BreathForm(BreathFormStyle.LIGHT_PEBBLE, still, size = BreathFormSize.SMALL)
                BreathForm(BreathFormStyle.CURVE_PEN, still, size = BreathFormSize.SMALL, rhythm = box.breathRhythm())
            }
            FormRow {
                BreathForm(BreathFormStyle.EMBER_WAVE, inhale, size = BreathFormSize.EXCERPT)
                BreathForm(BreathFormStyle.LIGHT_PEBBLE, inhale, size = BreathFormSize.EXCERPT)
                BreathForm(BreathFormStyle.CURVE_PEN, inhale, size = BreathFormSize.EXCERPT, rhythm = resonance.breathRhythm())
            }
            ChoiceRow(
                options = listOf("angespannt", "erschöpft", "zerstreut", "noch nicht da"),
                selected = "angespannt",
                onSelect = {},
                label = { it },
                groupName = "Wie ist dir gerade?",
                centered = true,
                modifier = Modifier.fillMaxWidth().padding(AtemDimens.ScreenPadding),
            )
            Band {
                BandHeader("Feueratmung (Kapalabhati)", actions = { TutMirGutToggle(marked = false, onMarkedChange = {}) })
                Text(
                    "Kräftige, kurze Stöße beim Ausatmen, danach ruhiges Atmen. Ein Reiz, der anregen soll.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtemColors.Text2,
                )
                CautionLine("Nur gesund und ausgeruht – nicht in der Schwangerschaft, nicht bei Bluthochdruck.", onClick = {})
            }
            BandRow(
                title = "Resonanz-Atmung",
                meta = "4 s ein, 6 s aus · 10 min · gut belegt",
                onClick = {},
                leading = { RhythmLine(checkNotNull(resonance.breathRhythm())) },
            )
            BandRow(title = "Box-Atmung", onClick = {}, leading = { RhythmLine(checkNotNull(box.breathRhythm())) })
            BandRow(title = "Stille · 20 min", meta = "Gong alle 10 min · Body-Scan", onClick = {}, leading = { StillnessLine() })
            Band(filled = true) {
                GuidanceStatusRow(
                    listOf(
                        GuidancePart(AtemIcons.Dark, "gleich dunkel"),
                        GuidancePart(AtemIcons.Wave, "Welle"),
                        GuidancePart(AtemIcons.Tone, "Ton"),
                        GuidancePart(AtemIcons.VoiceOff, "Stimme aus"),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Column(
                Modifier.fillMaxWidth().padding(AtemDimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PrimaryButton("Beginnen · 10 min", onClick = {}, full = true)
                SecondaryButton("Nochmal", onClick = {})
                TextLink("Zurück in den Raum", onClick = {})
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AtemIconButton(AtemIcons.Close, contentDescription = "Schließen", onClick = {})
                    TutMirGutMark()
                    TutMirGutMark(inList = true)
                }
            }
        }
    }
}

/** Schicht „Mehr“ (RN-12) als Szene der [AtemSheet]: eigenes Fenster in Gerätegröße. */
@Composable
internal fun V3SchichtScene() {
    AtemraumTheme {
        Box(Modifier.fillMaxSize().background(AtemColors.Night))
        AtemSheet(title = "Mehr", onDismiss = {}) {
            BandRow("Meins", meta = "Was du geatmet hast, was dir guttut und deine eigenen Muster.", onClick = {})
            BandRow("Wissen", meta = "Wie Atmen geht: Körper, Atemformen, Studienlage und Lehre.", onClick = {})
            BandRow("Alle Übungen", meta = "Jede Übung, nach Anlass, Atemform oder von A bis Z.", onClick = {})
            BandRow("Einstellungen", meta = "Atemfigur, Führung, Gesten, Erinnerung und Sicherung.", onClick = {})
            BandRow("Über Atemkraft", meta = "Alles bleibt auf diesem Gerät. Kein Konto.", onClick = {})
        }
    }
}

@Composable
private fun FormRow(content: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = AtemDimens.GapSmall),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}
