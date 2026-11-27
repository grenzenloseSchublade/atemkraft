package app.atemkraft.ui.meditation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import app.atemkraft.R
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.ui.components.FillViewportColumn
import app.atemkraft.ui.components.PersonalMarkToggle
import app.atemkraft.ui.components.ScreenHeader
import app.atemkraft.ui.components.SettingsAction
import app.atemkraft.ui.components.StartBar
import app.atemkraft.ui.theme.Dimens

/** Gong-Wahl im Tab; die Intervall-Länge wählt das Blatt bei „alle … min“ (app-weit gespeichert). */
internal enum class GongChoice {
    OFF,
    START_END,
    INTERVAL,
}

/**
 * Kopf des Meditations-Tabs: Einstellungen ([onOpenSettings]) und die Markierung „Tut mir gut“ für
 * die Meditation ([marked], ◉ links vom Zahnrad; ohne [onMarkedChange] kein Schalter).
 */
@Immutable
data class MeditationHeader(
    val onOpenSettings: () -> Unit,
    val marked: Boolean = false,
    val onMarkedChange: ((Boolean) -> Unit)? = null,
)

/**
 * Meditations-Tab: Auswahl (Zeitring für die Dauer samt offener Sitzung „∞“; unten dieselbe
 * Startleiste wie auf Detailseite und im Editor mit der Zeile „Klang & Stimme · … ›“, die Gong,
 * Anleitung und „Vorher atmen“ im Bottom Sheet öffnet) und laufende Sitzung als
 * Overlay (ruhiger Ring + Zeit). Reiner Zustand + Callbacks – der Ablauf liegt im
 * [app.atemkraft.playback.MeditationController].
 */
@Composable
fun MeditationScreen(
    initialConfig: MeditationConfig,
    speechAvailable: Boolean,
    gongIntervalMin: Int,
    header: MeditationHeader,
    onDurationTick: (major: Boolean) -> Unit,
    onStart: (MeditationConfig) -> Unit,
    onGongInterval: (Int) -> Unit = {},
    onOpenVoices: () -> Unit = header.onOpenSettings,
) {
    // Der Tab zeigt nur die Auswahl; die laufende/abgeschlossene Sitzung liegt als Vollbild-Overlay
    // darüber ([MeditationOverlay]) – so ist sie (wie die Atem-Session) minimierbar und über die
    // Mini-Leiste erreichbar.
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        SelectionContent(initialConfig, speechAvailable, gongIntervalMin, header, onDurationTick, onStart, onGongInterval, onOpenVoices)
    }
}

@Composable
private fun SelectionContent(
    initialConfig: MeditationConfig,
    speechAvailable: Boolean,
    gongIntervalMin: Int,
    header: MeditationHeader,
    onDurationTick: (major: Boolean) -> Unit,
    onStart: (MeditationConfig) -> Unit,
    onGongInterval: (Int) -> Unit,
    onOpenVoices: () -> Unit,
) {
    // Saveable: Die Auswahl überlebt den Abstecher in die Einstellungen und Tab-Wechsel. Schlüssel
    // ohne die Intervall-LÄNGE (die ist global, s. SettingsRepository) – sonst würde eine Änderung
    // in den Einstellungen die noch nicht gestartete Auswahl zurücksetzen.
    val key = initialConfig.copy(gongEveryMin = initialConfig.gongEveryMin?.let { 0 })
    // Dauer samt ∞ liegt im DurationPickerState – die Darstellung (Zeitring) liest und ändert nur ihn.
    val duration = rememberDurationPickerState(initialConfig.minutes, initialConfig.mode == MeditationMode.FREE, key)
    var startEndGong by rememberSaveable(key) { mutableStateOf(initialConfig.startEndGong) }
    var intervalOn by rememberSaveable(key) { mutableStateOf(initialConfig.gongEveryMin != null) }
    var speech by rememberSaveable(key) { mutableStateOf(initialConfig.speech) }
    var breathBefore by rememberSaveable(key) { mutableIntStateOf(initialConfig.breathBeforeMinutes) }
    var bodyScan by rememberSaveable(key) { mutableStateOf(initialConfig.bodyScan) }
    var sleepEnding by rememberSaveable(key) { mutableStateOf(initialConfig.sleepEnding) }
    val guide = when {
        !speech -> GuideChoice.OFF
        bodyScan -> GuideChoice.BODY_SCAN
        else -> GuideChoice.STILL
    }
    // Offen überlebt das Blatt Drehen; die Seite darunter bleibt unverändert (MUSTER-11).
    var soundSheetOpen by rememberSaveable { mutableStateOf(false) }
    val mode = if (duration.free) MeditationMode.FREE else MeditationMode.TIMED
    // Der Zustand bleibt startEndGong/intervalOn; Zeile und Blatt bilden ihn nur auf eine Wahl ab.
    val gong = when {
        intervalOn -> GongChoice.INTERVAL
        startEndGong -> GongChoice.START_END
        else -> GongChoice.OFF
    }

    // Scrollt nur als Notlösung (LAYOUT-08); dann zeigt der feste Kopf seine Haarlinie.
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = stringResource(R.string.meditation_title),
            action = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    header.onMarkedChange?.let { PersonalMarkToggle(marked = header.marked, onMarkedChange = it) }
                    SettingsAction(onClick = header.onOpenSettings)
                }
            },
        )
        // Die Seite scrollt nicht: Der Regler bekommt den ganzen Platz zwischen Kopf und „Klang &
        // Stimme“ und wird nur bei großer Schrift kleiner; Gong und Stimme liegen im Bottom Sheet und
        // nehmen ihm nichts weg. Erst wenn selbst seine Mindestgröße nicht passt (Schrift 2,0),
        // scrollt die Seite als Notlösung – abgeschnitten wird nie.
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val minCenter = durationPickerMinSide() + Dimens.GapSmall * 2
            // Kopf oben, der Regler im restlichen Platz, mindestens in seiner Mindestgröße.
            FillViewportColumn(
                viewportHeight = constraints.maxHeight,
                centerHeight = { free -> maxOf(free, minCenter.roundToPx()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = Dimens.ScreenPadding),
                // Kein Untertitel mehr (Nutzer 2026-10-24): Der Ring beginnt direkt unter dem Kopf.
                top = {},
                center = {
                    // Oben Luft wie über einem Abschnittskopf: Mit nur GapSmall klebte die ∞-Marke am
                    // Untertitel, während unter dem Ring viel Platz frei blieb (Nutzer 2026-10-20). Wird
                    // es knapp, gibt zuerst diese Luft nach – erst dann scrollt die Seite (LAYOUT-08).
                    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        val top = (maxHeight - durationPickerMinSide() - Dimens.GapSmall)
                            .coerceIn(Dimens.GapSmall, Dimens.SectionHeaderTop + Dimens.SectionGap)
                        Box(Modifier.fillMaxSize().padding(top = top, bottom = Dimens.GapSmall), contentAlignment = Alignment.TopCenter) {
                            DurationPicker(state = duration, onTick = onDurationTick)
                        }
                    }
                },
                // „Klang & Stimme“ steht seit 2026-11-26 in der Startleiste (S5), unter dem Ring nur Luft.
                bottom = {},
            )
        }
        if (soundSheetOpen) {
            SoundSheet(
                gong = gong,
                gongIntervalMin = gongIntervalMin,
                guide = guide,
                speechAvailable = speechAvailable,
                ending = if (sleepEnding) EndChoice.SLEEP else EndChoice.GONG,
                breathBefore = breathBefore,
                onGong = { choice ->
                    startEndGong = choice != GongChoice.OFF
                    intervalOn = choice == GongChoice.INTERVAL
                },
                onGongInterval = onGongInterval,
                onGuide = { choice ->
                    speech = choice != GuideChoice.OFF
                    bodyScan = choice == GuideChoice.BODY_SCAN
                },
                onEnding = { sleepEnding = it == EndChoice.SLEEP },
                onBreathBefore = { breathBefore = it },
                // Das Blatt schließt sich selbst, bevor es dies meldet (AppBottomSheetScope.closeThen).
                onOpenVoices = onOpenVoices,
                onDismiss = { soundSheetOpen = false },
            )
        }

        // Feste Startleiste wie auf Detailseite und im Editor (S5, Seitenkonzept 2026-11-26): oben die
        // Einstellzeile „Klang & Stimme · … ›“ (öffnet das Blatt), darunter der Split-Button – weicht
        // die Auswahl von den App-Standards ab, gleitet rechts der Kreispfeil herein.
        val defaults = MeditationConfig()
        // Mit „Vorher atmen“ steht die ganze Zeit am Start: „Starten · ca. 13 min“ (bei ∞ „ab ca.“).
        val start = stringResource(R.string.action_start)
        val label = if (breathBefore == 0) {
            start
        } else {
            stringResource(
                R.string.action_start_duration,
                start,
                if (duration.free) {
                    stringResource(R.string.duration_approx_from, breathBefore)
                } else {
                    stringResource(R.string.duration_approx, breathBefore + duration.minutes)
                },
            )
        }
        val status = soundStatus(gong, gongIntervalMin, if (speechAvailable) guide else GuideChoice.OFF, breathBefore)
        StartBar(
            adjustTitle = stringResource(R.string.meditation_sound_voice_label),
            adjustStatus = status.shown,
            compactStatus = status.flow,
            adjustStatusDescription = status.spoken,
            onOpenAdjust = { soundSheetOpen = true },
            adjustOpenLabel = stringResource(R.string.cd_meditation_sound_open),
            startLabel = label,
            resetVisible = mode != defaults.mode || duration.minutes != defaults.minutes ||
                startEndGong != defaults.startEndGong ||
                intervalOn != (defaults.gongEveryMin != null) || speech != defaults.speech ||
                breathBefore != defaults.breathBeforeMinutes || bodyScan != defaults.bodyScan ||
                sleepEnding != defaults.sleepEnding,
            onStart = {
                onStart(
                    MeditationConfig(
                        mode = mode,
                        minutes = duration.minutes,
                        startEndGong = startEndGong,
                        gongEveryMin = if (intervalOn) gongIntervalMin else null,
                        speech = speech && speechAvailable,
                        breathBeforeMinutes = breathBefore,
                        bodyScan = bodyScan,
                        sleepEnding = sleepEnding,
                    ),
                )
            },
            onReset = {
                duration.select(defaults.minutes)
                if (defaults.mode == MeditationMode.FREE) duration.selectFree()
                if (duration.fineAdjust) duration.toggleFineAdjust()
                startEndGong = defaults.startEndGong
                intervalOn = defaults.gongEveryMin != null
                speech = defaults.speech
                breathBefore = defaults.breathBeforeMinutes
                bodyScan = defaults.bodyScan
                sleepEnding = defaults.sleepEnding
            },
        )
    }
}

/**
 * Darstellung der Dauerwahl – die EINZIGE Stelle, die sie kennt. Variante F (wischbare Skala)
 * tauscht nur `TimeDial` gegen `TimeRuler` mit derselben Signatur; Zustand, Haptik, Start, Reset
 * und Platzverteilung bleiben unverändert. Beide bekommen den ganzen freien Platz (der Ring nimmt
 * darin das größte Quadrat, oben bündig).
 */
@Composable
private fun DurationPicker(state: DurationPickerState, onTick: (major: Boolean) -> Unit) {
    TimeDial(state = state, onTick = onTick, modifier = Modifier.fillMaxSize(), alignment = Alignment.TopCenter)
}

/**
 * Mindestkante der Dauerwahl: [Dimens.DurationPickerMin], bei großer Schrift so viel mehr, dass die
 * Mitte ganz im Ring bleibt (LAYOUT-03) – die Seite scrollt dann, abgeschnitten wird nie.
 */
@Composable
private fun durationPickerMinSide(): Dp = timeDialMinSide(Dimens.DurationPickerMin)

/** Status der Einstellzeile „Klang & Stimme“: gezeigt, knapp (nur der Ablauf) und gesprochen. */
private class SoundStatus(val shown: String, val flow: String, val spoken: String)

/**
 * Status von „Klang & Stimme“ in der Startleiste: Gong, Stimme und **immer der Ablauf** – „direkt
 * still“ oder „vorher 3 min atmen“ (Seitenkonzept 2026-11-26, S5: das Erlebnis „Atmen, das in
 * Stille mündet“ soll man vor dem Start sehen). Knapp in der Höhe steht nur der Ablauf; TalkBack
 * hört die Minuten ausgeschrieben (A11Y-06).
 */
@Composable
private fun soundStatus(gong: GongChoice, gongIntervalMin: Int, guide: GuideChoice, breathBefore: Int): SoundStatus {
    val gongText = when (gong) {
        GongChoice.OFF -> stringResource(R.string.meditation_gong_off_short)
        GongChoice.START_END -> stringResource(R.string.meditation_gong_startstop)
        GongChoice.INTERVAL -> stringResource(R.string.meditation_interval_minutes, gongIntervalMin)
    }
    val voiceText = stringResource(
        when (guide) {
            GuideChoice.OFF -> R.string.meditation_voice_off
            GuideChoice.STILL -> R.string.meditation_voice_on
            GuideChoice.BODY_SCAN -> R.string.meditation_voice_body_scan
        },
    )
    val flow = if (breathBefore == 0) {
        stringResource(R.string.meditation_flow_direct)
    } else {
        stringResource(R.string.meditation_flow_breath, breathBefore)
    }
    val spokenFlow = if (breathBefore == 0) {
        flow
    } else {
        stringResource(R.string.cd_meditation_flow_breath, pluralStringResource(R.plurals.cd_duration_minutes, breathBefore, breathBefore))
    }
    return SoundStatus(
        shown = stringResource(R.string.meditation_sound_status, gongText, voiceText, flow),
        flow = flow,
        spoken = stringResource(R.string.cd_meditation_sound_status, gongText, voiceText, spokenFlow),
    )
}
