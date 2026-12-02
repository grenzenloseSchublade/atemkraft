package app.atemkraft.ui.ablauf

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import app.atemkraft.domain.ToneVolume
import app.atemkraft.feature.ablauf.R
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.BandRow
import app.atemkraft.ui.components.v3.BreathForm
import app.atemkraft.ui.components.v3.BreathFormSize
import app.atemkraft.ui.components.v3.BreathFormState
import app.atemkraft.ui.components.v3.DurationChooser
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.stillnessSummary
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens

/**
 * Was „Stille einrichten“ auslöst. [onBegin] beginnt mit der Wahl (zweiter Tipp nach „Lieber nur
 * Stille“, K3); [onVoices] führt zu den Stimmen (das Blatt schließt vorher).
 */
@Immutable
class StilleActions(
    val onBack: () -> Unit,
    val onBegin: () -> Unit,
    val onMinutes: (Int) -> Unit,
    val onOpen: (Boolean) -> Unit,
    val onSnap: (Boolean) -> Unit,
    val onGong: (StilleGong) -> Unit,
    val onInterval: (Int) -> Unit,
    val onGuide: (StilleGuide) -> Unit,
    val onBreathBefore: (Int) -> Unit,
    val onSleepEnding: (Boolean) -> Unit,
    val onVoices: () -> Unit,
    val onVolume: (ToneVolume) -> Unit,
    val onGongLong: (Boolean) -> Unit,
    val onPreviewGong: () -> Unit,
)

/**
 * „Stille einrichten“ (RN-23): eine Seite (die Tafel zeichnet sie mit „Zurück in den Raum“, nicht als
 * Blatt), oben der Kopf „Stille“, der Satz „Kein Takt, nichts zu tun …“, die Form im Stille-Zustand als
 * Vorschau (KOMP-04: hier beginnt eine Stille), die Dauer ([DurationChooser]: − Zahl +, Lineal, „∞
 * offen“) mit dem Hinweis zum Raster, unten das Band „Klang & Stimme“ mit der Wahl in einer Zeile
 * (öffnet RN-24). Fest darunter die Startleiste: „Stille beginnen · 20 min“ (∞ „· offen“, mit
 * „Vorher atmen“ „· ca. 23 min“ wie 2.11), die eine Glut-Fläche, und „Kommt ins Logbuch …“. Kein ◉
 * (das steht am Ende, RN-5b).
 *
 * Der Inhalt scrollt nur als Notlösung (große Schrift); quer (Fenster unter
 * [AtemDimens.CompactHeightMax]) entfällt die Form. Darunter die Mini-Leiste eines laufenden Laufs.
 * [initialSheet] öffnet eine Schicht gleich (Szenen); sonst merkt sich die Seite die offene Schicht.
 */
@Composable
fun StilleScreen(
    state: StilleUiState,
    actions: StilleActions,
    fromMore: Boolean,
    miniBar: @Composable () -> Unit,
    initialSheet: StilleSheet = StilleSheet.NONE,
) {
    var sheet by rememberSaveable { mutableStateOf(initialSheet) }
    BoxWithConstraints(Modifier.fillMaxSize().background(AtemColors.Night)) {
        val compact = maxHeight < AtemDimens.CompactHeightMax
        Column(Modifier.fillMaxSize()) {
            PageHeader(
                title = stringResource(R.string.stille_title),
                onBack = actions.onBack,
                backDescription = stringResource(if (fromMore) R.string.stille_back_more else R.string.ablauf_back_room),
            )
            FillScroll(Modifier.weight(1f)) {
                Column(Modifier.fillMaxWidth().padding(bottom = AtemDimens.SectionGap), verticalArrangement = Arrangement.spacedBy(AtemDimens.SectionGap)) {
                    Text(
                        stringResource(R.string.stille_intro),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AtemColors.Text2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding + AtemDimens.GapSmall),
                    )
                    if (!compact) BreathForm(state.form, BreathFormState(fraction = 0f, still = true), size = BreathFormSize.BAND)
                    DurationChooser(
                        minutes = state.config.minutes,
                        open = state.open,
                        onMinutes = actions.onMinutes,
                        onOpen = actions.onOpen,
                        name = stringResource(R.string.stille_duration),
                        onSnap = actions.onSnap,
                        modifier = Modifier.padding(horizontal = AtemDimens.BandPaddingH),
                    )
                    Text(
                        stringResource(R.string.stille_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtemColors.Text3,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding + AtemDimens.GapSmall),
                    )
                }
                SoundBand(state) { sheet = StilleSheet.SOUND }
            }
            StartBar(state, actions.onBegin)
            miniBar()
        }
    }
    when (sheet) {
        StilleSheet.SOUND -> KlangSheet(state, actions, onDismiss = { sheet = StilleSheet.NONE }, onTone = { sheet = StilleSheet.TONE })

        // Keine Schicht auf einer Schicht: „Ton und Welle“ ersetzt „Klang & Stimme“, Schließen führt dorthin zurück.
        StilleSheet.TONE -> StilleToneSheet(state, actions, onDismiss = { sheet = StilleSheet.SOUND })

        StilleSheet.NONE -> Unit
    }
}

/** Band „Klang & Stimme“ (RN-23 `.ns-klang`): Notenzeichen, Titel, die Wahl in einer Zeile, Chevron; mit Fläche. */
@Composable
private fun SoundBand(state: StilleUiState, onOpen: () -> Unit) {
    val spoken = stringResource(R.string.stille_sound_spoken, stillnessSummary(state.effective, spoken = true))
    BandRow(
        title = stringResource(R.string.stille_sound),
        meta = stillnessSummary(state.effective),
        onClick = onOpen,
        onClickLabel = stringResource(R.string.stille_sound_open),
        leading = { Icon(AtemIcons.Tone, contentDescription = null, tint = AtemColors.Text2) }, // dekorativ: der Titel nennt es
        modifier = Modifier
            .background(AtemColors.Surface1)
            .semantics { contentDescription = spoken },
    )
}

/**
 * Feste Startleiste (RN-23 `.ns-unten`): „Stille beginnen · 20 min“ über die ganze Breite mit ▶ (die
 * eine Glut-Fläche), darunter leise, wohin der Lauf geht und dass die Wahl bleibt.
 */
@Composable
private fun StartBar(state: StilleUiState, onBegin: () -> Unit) {
    val before = state.config.breathBeforeMinutes
    val minutes = state.config.minutes
    val label = when {
        before > 0 && state.open -> stringResource(R.string.stille_begin_about_from, before)
        before > 0 -> stringResource(R.string.stille_begin_about, before + minutes)
        state.open -> stringResource(R.string.stille_begin_open)
        else -> stringResource(R.string.stille_begin, minutes)
    }
    val beforeSpoken = pluralStringResource(R.plurals.ablauf_minutes_spoken, before, before)
    val minutesSpoken = pluralStringResource(R.plurals.ablauf_minutes_spoken, minutes, minutes)
    val spoken = when {
        before > 0 && state.open -> stringResource(R.string.stille_begin_before_open_spoken, beforeSpoken)
        before > 0 -> stringResource(R.string.stille_begin_before_spoken, beforeSpoken, minutesSpoken)
        state.open -> stringResource(R.string.stille_begin_open_spoken)
        else -> pluralStringResource(R.plurals.stille_begin_spoken, minutes, minutes)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = AtemDimens.ScreenPadding)
            .padding(top = AtemDimens.SectionGap, bottom = AtemDimens.ListGap),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AtemDimens.GapTiny),
    ) {
        PrimaryButton(
            text = label,
            onClick = onBegin,
            full = true,
            icon = AtemIcons.Play,
            modifier = Modifier.semantics { contentDescription = spoken },
        )
        Text(
            stringResource(R.string.stille_logbook),
            style = MaterialTheme.typography.bodyMedium,
            color = AtemColors.Text3,
            textAlign = TextAlign.Center,
        )
    }
}

/** Spalte, die mindestens so hoch ist wie ihr Platz (das Band steht unten) und scrollt, wenn sie mehr braucht. */
@Composable
private fun FillScroll(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(top = AtemDimens.GapSmall),
            verticalArrangement = Arrangement.SpaceBetween,
            content = content,
        )
    }
}
