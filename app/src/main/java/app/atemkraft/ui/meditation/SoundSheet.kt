package app.atemkraft.ui.meditation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.atemkraft.R
import app.atemkraft.domain.BREATH_BEFORE_MAX_MINUTES
import app.atemkraft.domain.GONG_INTERVAL_CHOICES
import app.atemkraft.ui.components.AppBottomSheet
import app.atemkraft.ui.components.AppBottomSheetScope
import app.atemkraft.ui.components.AppTextButton
import app.atemkraft.ui.components.ForwardLinkText
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.SegmentedChoiceRow
import app.atemkraft.ui.components.Stepper
import app.atemkraft.ui.components.SubLabel
import app.atemkraft.ui.components.choiceGroupHeading
import app.atemkraft.ui.components.flushStart
import app.atemkraft.ui.theme.Dimens

/**
 * „Klang & Stimme“ als Bottom Sheet (MUSTER-11, wie das Startpunkt-Sheet `TemplateSheet` im
 * Muster-Editor): Titel als Abschnittskopf, darunter die Gong-Wahl – bei „alle … min“ gleich
 * darunter der Gong-Abstand ([onGongInterval]; seit 2026-10-24 hier statt in den Einstellungen,
 * wo man ihn neben „alle 5 min“ suchte, ohne ihn ändern zu können) –, die Anleitung („Aus |
 * Stille | Body-Scan“), „Vorher atmen“ und das Ende („Mit Gong | Zum Einschlafen“). Kann das Gerät kein Deutsch sprechen, führt „Stimme laden ›“ zum
 * Stimmen-Katalog der Einstellungen ([onOpenVoices], erst nach dem Schließen des Blatts:
 * [AppBottomSheetScope.closeThen]) statt in eine Sackgasse. Jede Änderung gilt
 * sofort, ein Bestätigen gibt es nicht; schließen per Wischen nach unten, Tipp daneben oder Zurück
 * ([onDismiss]). Der Zeitring darunter bleibt, wie er ist.
 *
 * Gerüst: [AppBottomSheet]. Vorbild für den Inhalt eines Einstell-Blatts (§4.5): Gruppen mit
 * [SubLabel], Steuerungen direkt auf dem Blatt, ohne Karte und Trenner, alle an einer Textkante.
 */
@Composable
internal fun SoundSheet(
    gong: GongChoice,
    gongIntervalMin: Int,
    guide: GuideChoice,
    speechAvailable: Boolean,
    ending: EndChoice,
    breathBefore: Int,
    onGong: (GongChoice) -> Unit,
    onGongInterval: (Int) -> Unit,
    onGuide: (GuideChoice) -> Unit,
    onEnding: (EndChoice) -> Unit,
    onBreathBefore: (Int) -> Unit,
    onOpenVoices: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(title = stringResource(R.string.meditation_sound_voice_label), onDismiss = onDismiss) {
        SubLabel(stringResource(R.string.meditation_gong_label), Modifier.choiceGroupHeading())
        Spacer(Modifier.height(Dimens.GapSmall))
        SegmentedChoiceRow(GongChoice.entries, gong, onGong, groupLabel = stringResource(R.string.meditation_gong_label)) { choice ->
            when (choice) {
                GongChoice.OFF -> stringResource(R.string.meditation_off)
                GongChoice.START_END -> stringResource(R.string.meditation_gong_startstop)
                GongChoice.INTERVAL -> stringResource(R.string.meditation_interval_minutes, gongIntervalMin)
            }
        }
        // Der Abstand gehört zur Wahl „alle … min“ und steht nur bei ihr (app-weit gespeichert).
        if (gong == GongChoice.INTERVAL) {
            Spacer(Modifier.height(Dimens.GapSmall))
            SubLabel(stringResource(R.string.settings_gong_interval), Modifier.choiceGroupHeading())
            Spacer(Modifier.height(Dimens.GapSmall))
            SegmentedChoiceRow(
                GONG_INTERVAL_CHOICES,
                gongIntervalMin,
                onGongInterval,
                groupLabel = stringResource(R.string.settings_gong_interval),
            ) { m ->
                stringResource(R.string.meditation_minutes, m)
            }
        }
        // Abstand wie nach dem Dauer-Raster; der Touch-Rand der Segmente allein wirkte zu eng.
        Spacer(Modifier.height(Dimens.GapSmall))
        // Anleitung (Seitenkonzept 2026-11-26): Aus, Stille (Sätze als Bogen) oder Body-Scan.
        SubLabel(stringResource(R.string.meditation_guide_label), Modifier.choiceGroupHeading())
        Spacer(Modifier.height(Dimens.GapSmall))
        SegmentedChoiceRow(GuideChoice.entries, guide, onGuide, groupLabel = stringResource(R.string.meditation_guide_label)) { choice ->
            when (choice) {
                GuideChoice.OFF -> stringResource(R.string.meditation_off)
                GuideChoice.STILL -> stringResource(R.string.meditation_guide_still)
                GuideChoice.BODY_SCAN -> stringResource(R.string.meditation_guide_body_scan)
            }
        }
        when {
            !speechAvailable -> HintText(stringResource(R.string.meditation_speech_unavailable))
            guide == GuideChoice.STILL -> HintText(stringResource(R.string.meditation_speech_hint))
            guide == GuideChoice.BODY_SCAN -> HintText(stringResource(R.string.meditation_body_scan_hint))
        }
        // Ohne deutsche Sprachausgabe: der Weg zu den Stimmen der App, bündig unter dem Hinweis.
        if (!speechAvailable) {
            AppTextButton(onClick = { closeThen(onOpenVoices) }, modifier = Modifier.flushStart()) {
                ForwardLinkText(text = stringResource(R.string.meditation_voice_get), color = MaterialTheme.colorScheme.secondary)
            }
        }
        // „Vorher atmen“ (Eigentümer 2026-11-25): Resonanz-Atmung vor der Stille, ganz unten „Aus“ –
        // derselbe Stepper wie „Danach Stille“ im Blatt „Anpassen“, nur von der anderen Seite.
        Spacer(Modifier.height(Dimens.GapSmall))
        val off = stringResource(R.string.meditation_off)
        Stepper(
            label = stringResource(R.string.meditation_breath_before),
            value = breathBefore,
            range = 0..BREATH_BEFORE_MAX_MINUTES,
            onChange = onBreathBefore,
            horizontal = 0.dp,
            vertical = 0.dp,
            valueUnit = R.plurals.cd_duration_minutes,
            valueText = if (breathBefore == 0) off else stringResource(R.string.adjust_value_minutes, breathBefore),
            spokenValue = off.takeIf { breathBefore == 0 },
            widestValues = listOf(off, stringResource(R.string.adjust_value_minutes, BREATH_BEFORE_MAX_MINUTES)),
        )
        HintText(stringResource(R.string.meditation_breath_before_hint))
        // Ende (Seitenkonzept 2026-11-26): mit Gong oder „Zum Einschlafen“ – ohne End-Gong, zuletzt still.
        Spacer(Modifier.height(Dimens.GapSmall))
        SubLabel(stringResource(R.string.meditation_ending_label), Modifier.choiceGroupHeading())
        Spacer(Modifier.height(Dimens.GapSmall))
        SegmentedChoiceRow(EndChoice.entries, ending, onEnding, groupLabel = stringResource(R.string.meditation_ending_label)) { choice ->
            when (choice) {
                EndChoice.GONG -> stringResource(R.string.meditation_ending_gong)
                EndChoice.SLEEP -> stringResource(R.string.meditation_ending_sleep)
            }
        }
        if (ending == EndChoice.SLEEP) HintText(stringResource(R.string.meditation_ending_sleep_hint))
    }
}

/** Anleitung der Meditation: keine, Sätze zur Stille als Bogen oder Body-Scan. */
internal enum class GuideChoice { OFF, STILL, BODY_SCAN }

/** Ende der Meditation: mit End-Gong oder „Zum Einschlafen“ (ohne End-Gong, zuletzt still). */
internal enum class EndChoice { GONG, SLEEP }
