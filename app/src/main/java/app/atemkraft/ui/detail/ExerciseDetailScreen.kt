package app.atemkraft.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import app.atemkraft.R
import app.atemkraft.data.GlossaryTerm
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.domain.AdjustLimits
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.GeneratedExercises
import app.atemkraft.domain.PatternTexts
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.adjusted
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.domain.isRoundBased
import app.atemkraft.domain.minutesRounded
import app.atemkraft.ui.components.AdaptiveButtonRow
import app.atemkraft.ui.components.AdjustSheet
import app.atemkraft.ui.components.AppIconButton
import app.atemkraft.ui.components.AppOutlinedButton
import app.atemkraft.ui.components.BodyText
import app.atemkraft.ui.components.Bullet
import app.atemkraft.ui.components.CautionChip
import app.atemkraft.ui.components.CharacterChip
import app.atemkraft.ui.components.Chip
import app.atemkraft.ui.components.ConfirmIconButton
import app.atemkraft.ui.components.EvidenceChip
import app.atemkraft.ui.components.ExpanderSection
import app.atemkraft.ui.components.HintText
import app.atemkraft.ui.components.PersonalMarkToggle
import app.atemkraft.ui.components.PhaseAdjust
import app.atemkraft.ui.components.PushScaffold
import app.atemkraft.ui.components.ReferenceItem
import app.atemkraft.ui.components.RhythmCurve
import app.atemkraft.ui.components.SessionAdjustControls
import app.atemkraft.ui.components.StartBar
import app.atemkraft.ui.components.WarnText
import app.atemkraft.ui.components.WholeWordText
import app.atemkraft.ui.components.color
import app.atemkraft.ui.components.rememberSafetyGate
import app.atemkraft.ui.components.title
import app.atemkraft.ui.theme.BODY
import app.atemkraft.ui.theme.Dimens
import app.atemkraft.ui.theme.SECONDARY
import kotlinx.coroutines.launch

/**
 * Was die Detailseite auslöst (CODE-02). [onIntervalsChange]/[onIntervalsReset] merken bzw. löschen
 * die Anpassung (Dauer, Phasen, „Danach Stille“), [onConfirmedSafety] die Bestätigung des Sicherheitsdialogs.
 * - [onOpenLore]: Sprung zur Muster-Karte der Atemlehre aus der Lehre-Sicht von „Was passiert“; ohne ihn kein Verweis.
 * - [onMarkedChange]: persönliche Markierung „tut mir gut“ (eingebaute Übungen, gespeicherte
 *   Muster); ohne ihn (Muster des Tages) kein Schalter.
 * - [onEditPattern]: Stift im Kopf generierter Muster, öffnet den Muster-Editor (Phasen ändert man
 *   nur dort); ohne ihn kein Stift.
 * - [onDeletePattern]: Löschen gespeicherter Muster im Kopf rechts vom Stift, zweistufig (MUSTER-05).
 * - [onDuplicate], [onRestorePrevious]: „Duplizieren“ und „Vorherige Fassung wiederherstellen“ am
 *   Ende des Inhalts ([PatternVersionActions]); ohne sie fehlt der jeweilige Knopf.
 * - [onOpenGlossary]: „Alle Begriffe ›“ in den Blättern zu Begriff und Studienlage; ohne ihn kein Verweis.
 */
@Immutable
data class DetailActions(
    val onIntervalsChange: (IntervalOverrides) -> Unit,
    val onIntervalsReset: () -> Unit,
    val onConfirmedSafety: () -> Unit,
    val onStart: (SessionConfig) -> Unit,
    val onBack: () -> Unit,
    val onOpenLore: ((patternId: String) -> Unit)? = null,
    val onMarkedChange: ((Boolean) -> Unit)? = null,
    val onEditPattern: (() -> Unit)? = null,
    val onDeletePattern: (() -> Unit)? = null,
    val onDuplicate: (() -> Unit)? = null,
    val onRestorePrevious: (() -> Unit)? = null,
    val onOpenGlossary: (() -> Unit)? = null,
)

/**
 * Was die Detailseite über die Person weiß: ob sie die Übung als „Tut mir gut“ markiert hat
 * ([marked]) und wann sie sie zuletzt geübt hat ([last], null = nie). Die Seite zeigt [last] unter
 * Dauer und Charakter als „Zuletzt geübt: Di 27.10. · abends · danach ruhiger“ – das Befinden nur als
 * Wort dieser einen, neuesten Sitzung, nie eine Summe oder Sortierung (Eigentümer 2026-11-25, E2;
 * SEC-LEGAL-04).
 */
@Immutable
data class DetailPersonal(
    val marked: Boolean = false,
    val last: LastPractice? = null,
)

/** Wann zuletzt geübt, samt Befinden-Wort: sichtbar ([shown]) und für TalkBack ausgeschrieben ([spoken]). */
@Immutable
data class LastPractice(val shown: String, val spoken: String)

/**
 * Woraus die Anpassung der Detailseite startet: die gespeicherte Anpassung der Übung ([saved], null =
 * keine) und die Vorgabe „Danach Stille“ aus den Einstellungen ([silenceDefault]: 0 = aus, sonst
 * Minuten; null = noch nicht geladen).
 */
@Immutable
data class DetailAdjustInputs(
    val saved: IntervalOverrides? = null,
    val silenceDefault: Int? = null,
)

/**
 * Detail-/Infoseite einer Übung. Progressive Disclosure: oben das Wesentliche (Name fest im Kopf,
 * Familie mit Chips, 1-Zeiler, Meta, ggf. Sicherheits-Appetizer), darunter aus-/einklappbare
 * Abschnitte; der Starten-Button ist unten **gepinnt** und ohne Scrollen erreichbar, darüber die
 * Zeile „Anpassen ›“, die Dauer und Phasen im Blatt [AdjustSheet] öffnet (`docs/spec/detail.md`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    requireSafetyConfirm: Boolean,
    adjustInputs: DetailAdjustInputs,
    actions: DetailActions,
    personal: DetailPersonal = DetailPersonal(),
    // Wortlaut des Stifts für TalkBack; null = nach Herkunft („Als eigenes Muster anpassen“ beim
    // Muster des Tages, sonst „Muster bearbeiten“).
    editDescription: String? = null,
    // Dauer für diesen Einstieg (Willkommenskarte), nicht gespeichert; null = Voreinstellung.
    initialMinutes: Int? = null,
    // Eine Session oder Meditation liegt im Vollbild darüber: Der Rhythmus-Punkt steht still.
    covered: Boolean = false,
) {
    val savedIntervals = adjustInputs.saved
    val silenceDefault = adjustInputs.silenceDefault
    val accent = exercise.family.color()
    val roundBased = exercise.isRoundBased
    val isIntense = exercise.caution
    // Abschnittsköpfe weiß (FARBE-07); die Warnung tragen ⚠-Zeile und Chip. Die Familienfarbe
    // bleibt beim Inhalt (Familie, Dauer-Chip); der Lehre-Verweis steht wie jeder Verweis in
    // secondary (FARBE-04).
    // Anpassung (Dauer, optional Phasenlängen hinter „Phasen anpassen“) liegt im SessionAdjustState –
    // die Seite liest und ändert nur ihn (ARC-7).
    val adjust = rememberSessionAdjustState(exercise, initialMinutes)
    val defaults = adjust.defaults
    var intervalsExpanded by rememberSaveable(exercise.id) { mutableStateOf(false) }
    // Offen überlebt das Blatt „Anpassen“ Drehen; die Seite darunter bleibt, wie sie ist (MUSTER-11).
    var adjustOpen by rememberSaveable(exercise.id) { mutableStateOf(false) }
    // „Hinweise & Sicherheit“: bei intensiven Übungen offen; die ⚠-Zeile klappt ihn auf und holt ihn ins Bild.
    var safetyOpen by rememberSaveable(exercise.id) { mutableStateOf(exercise.caution) }
    val safetyRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    // Blatt zu einem angetippten Begriff bzw. zum Etikett der Studienlage (L5).
    var openTerm by remember { mutableStateOf<GlossaryTerm?>(null) }
    var evidenceOpen by rememberSaveable(exercise.id) { mutableStateOf(false) }

    fun persistAdjustments() {
        val overrides = adjust.overrides
        if (overrides != null) {
            actions.onIntervalsChange(overrides)
        } else {
            actions.onIntervalsReset()
        }
    }

    // Gespeicherte und eigene Muster ändern ihre Phasen nur im Editor (MUSTER-10); das Muster des
    // Tages behält seine Phasen-Stepper wie in v1.6 (nicht gespeichert, siehe persistIntervals).
    val phasesInEditor = exercise.generated && exercise.id != ExerciseIds.DAILY

    // Persistierte Anpassung einmalig übernehmen (kommt asynchron aus dem DataStore). Bei
    // gespeicherten und eigenen Mustern gilt von alten Anpassungen nur noch die Dauer.
    // Schlüssel auch [adjust]: Ein neu begonnener Zustand (Muster im Editor geändert) prüft die
    // gespeicherte Anpassung erneut.
    LaunchedEffect(savedIntervals, adjust) {
        savedIntervals?.let { stored ->
            adjust.applyStored(if (phasesInEditor) IntervalOverrides(duration = stored.duration, silence = stored.silence) else stored)
        }
    }
    // „Danach Stille“ nur, wo die Stille folgen darf (nicht beim Atmen im Gehen) und mit Takt.
    LaunchedEffect(adjust, silenceDefault) {
        adjust.silenceDefault = silenceDefault?.takeIf { exercise.silenceAfterAllowed && exercise.guided }
    }

    // Grobe Gesamtdauer der aktuell eingestellten Session (Runden/Minuten + Intervalle) –
    // live neu berechnet, wenn sich einer der Anpassungswerte ändert.
    val config = adjust.config()
    val adjusted = remember(exercise, config) { exercise.adjusted(config) }
    // Mit der Stille danach: „Starten · ca. 9 min“ ist die ganze Zeit (Eigentümer 2026-11-24).
    val estimatedSeconds = remember(adjusted, config.silenceMinutes) {
        adjusted.estimatedTotalSeconds() + (config.silenceMinutes ?: 0) * SECONDS_PER_MINUTE
    }
    // Ein Atemzug als Kurve, mit den aktuellen Anpassungen; null, wo er nichts Wahres zeigte.
    val rhythm = remember(adjusted) { adjusted.breathRhythm() }
    // Muster des Tages: dieselbe Musterzeile wie auf seiner Karte.
    val rhythmLine = remember(adjusted) {
        if (exercise.id == ExerciseIds.DAILY) GeneratedExercises.specOf(adjusted)?.let(PatternTexts::cardLineFor) else null
    }

    // Sicherheitsdialog vor intensiven Übungen: dieselbe Abfolge wie im Muster-Editor; der offene
    // Dialog überlebt Rotation und Prozess-Neustart (CODE-03).
    val launch = rememberSafetyGate(
        require = requireSafetyConfirm,
        cautions = exercise.cautions,
        onConfirm = actions.onConfirmedSafety,
        proceed = { actions.onStart(adjust.config()) },
    )

    val scrollState = rememberScrollState()

    // Name und Markierung stehen fest wie der Titel jeder anderen Seite; lange Namen
    // („Nadi Shodhana (Wechselatmung)“) laufen im Kopf als Laufschrift, nie im Wort umbrochen.
    // Der Slot trägt die Markierung bei Übungen, Stift und Löschen bei generierten Mustern – bei
    // gespeicherten Mustern davor auch die Markierung.
    val editLabel = editDescription ?: stringResource(
        if (exercise.id == ExerciseIds.DAILY) R.string.cd_pattern_adapt_daily else R.string.cd_pattern_edit,
    )
    PushScaffold(
        onBack = actions.onBack,
        title = exercise.name,
        action = when {
            actions.onEditPattern != null && exercise.generated -> {
                {
                    // Wie auf der Karte: Stift, Löschen außen (KOMP-02, MUSTER-05); ◉ davor, wo es
                    // markierbar ist (gespeichertes Muster).
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        actions.onMarkedChange?.let { PersonalMarkToggle(marked = personal.marked, onMarkedChange = it) }
                        EditPatternButton(description = editLabel, onClick = actions.onEditPattern)
                        actions.onDeletePattern?.let { delete ->
                            ConfirmIconButton(
                                name = exercise.name,
                                description = stringResource(R.string.cd_pattern_delete, exercise.name),
                                onConfirm = delete,
                            )
                        }
                    }
                }
            }

            actions.onMarkedChange != null -> {
                { PersonalMarkToggle(marked = personal.marked, onMarkedChange = actions.onMarkedChange) }
            }

            else -> null
        },
        scrollState = scrollState,
        // Gepinnter Start (immer sichtbar) samt „Anpassen ›“ darüber – nur bei getakteten Übungen.
        bottomBar = if (exercise.guided) {
            {
                DetailStartBar(
                    exercise = exercise,
                    adjust = adjust,
                    estimatedSeconds = estimatedSeconds,
                    onOpenAdjust = { adjustOpen = true },
                    onStart = { launch() },
                    onIntervalsReset = actions.onIntervalsReset,
                )
            }
        } else {
            null
        },
    ) {
        // Was es ist (spec/detail.md §Aufbau, Seitenkonzept 2026-11-26 §5): eine Zeile Familie ·
        // Studienlage · Charakter. Keine Dauer – die steht in der Startleiste und folgt der Anpassung.
        // Passen die Chips nicht neben die Familie, rutschen sie darunter und brechen nur zwischen
        // den Chips um.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
        ) {
            WholeWordText(
                // Generierte Muster sind keine Übung der Familie: Sie heißen hier „Muster“, die
                // Familie bleibt nur als Farbe.
                text = if (exercise.generated) stringResource(R.string.family_pattern) else exercise.family.title(),
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            FlowRow(
                modifier = Modifier.align(Alignment.CenterVertically),
                horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                // Das Etikett erklärt sich auf Tipp (L5): Blatt mit den drei Stufen und den Quellen.
                exercise.evidence?.let { level ->
                    Box(
                        modifier = Modifier
                            .heightIn(min = Dimens.MinTouchTarget)
                            .widthIn(min = Dimens.MinTouchTarget)
                            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.cd_evidence_open)) { evidenceOpen = true },
                        contentAlignment = Alignment.CenterStart,
                    ) { EvidenceChip(level) }
                }
                if (exercise.caution) CautionChip()
                CharacterChip(intense = isIntense, activating = exercise.activating)
            }
        }
        Spacer(Modifier.height(Dimens.GapSmall))
        BodyText(exercise.shortDescription, style = MaterialTheme.typography.bodyMedium)

        // Programme ohne Ablauf sagen es gleich oben, nicht erst am Ende (Seitenkonzept §5).
        if (!exercise.guided) {
            Spacer(Modifier.height(Dimens.GapSmall))
            HintText(stringResource(R.string.detail_info_only))
        }

        // Die Form eines Atemzugs: die einzige Stelle mit Sekunden; sie folgt der Anpassung.
        rhythm?.let {
            Spacer(Modifier.height(Dimens.GapSmall))
            RhythmCurve(it, line = rhythmLine, running = !covered)
        }

        personal.last?.let { last ->
            Spacer(Modifier.height(Dimens.GapSmall))
            LastPracticeLine(last)
        }

        // ⚠-Zeile als Verweis: klappt „Hinweise & Sicherheit“ auf und holt ihn ins Bild.
        if (isIntense && exercise.cautions.isNotEmpty()) {
            Spacer(Modifier.height(Dimens.GapSmall))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.MinTouchTarget)
                    .clickable(role = Role.Button, onClickLabel = stringResource(R.string.cd_safety_open)) {
                        safetyOpen = true
                        scope.launch {
                            // Erst aufklappen, dann den aufgeklappten Abschnitt ins Bild holen.
                            withFrameNanos { }
                            safetyRequester.bringIntoView()
                        }
                    },
                contentAlignment = Alignment.CenterStart,
            ) { WarnText(stringResource(R.string.detail_safety_appetizer)) }
        }

        Spacer(Modifier.height(Dimens.GapSmall))
        // Wie es geht, dann was zu beachten ist – feste Reihenfolge, nichts wandert je nach Übung.
        exercise.instructionHint?.let { hint ->
            ExpanderSection(stringResource(R.string.detail_instruction), hint)
        }
        if (exercise.cautions.isNotEmpty()) {
            val moreCautions = exercise.cautions.drop(1)
            ExpanderSection(
                title = stringResource(R.string.detail_cautions),
                appetizer = exercise.cautions.first(),
                modifier = Modifier.bringIntoViewRequester(safetyRequester),
                expanded = safetyOpen,
                onExpandedChange = { safetyOpen = it },
                content = if (moreCautions.isEmpty()) {
                    null
                } else {
                    {
                        Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapTiny)) {
                            moreCautions.forEach { Bullet(it, color = LocalContentColor.current.copy(alpha = BODY)) }
                        }
                    }
                },
            )
        }
        // Warum: Körper und Lehre in einem Abschnitt, Fachwörter antippbar (Phase 3, L1).
        WhatHappensSection(
            exercise = exercise,
            rhythm = rhythm,
            running = !covered,
            onTerm = { openTerm = it },
            onOpenLore = actions.onOpenLore,
        )
        if (exercise.references.isNotEmpty()) {
            ExpanderSection(
                title = stringResource(R.string.detail_references),
                appetizer = pluralStringResource(R.plurals.detail_sources_count, exercise.references.size, exercise.references.size),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall)) {
                    exercise.references.forEach { ReferenceItem(it) }
                }
            }
        }

        // Gespeicherte und eigene Muster: Kopie und vorherige Fassung am Ende des Inhalts – seltene
        // Verwaltung, die dem Start nicht in die Quere kommt (spec/detail.md).
        if (actions.onDuplicate != null || actions.onRestorePrevious != null) {
            Spacer(Modifier.height(Dimens.SectionGap))
            PatternVersionActions(exercise, onDuplicate = actions.onDuplicate, onRestorePrevious = actions.onRestorePrevious)
        }
    }

    openTerm?.let { term ->
        TermSheet(term = term, onDismiss = { openTerm = null }, onOpenGlossary = actions.onOpenGlossary)
    }
    if (evidenceOpen) {
        exercise.evidence?.let { level ->
            EvidenceSheet(level, exercise.references, onDismiss = { evidenceOpen = false }, onOpenGlossary = actions.onOpenGlossary)
        }
    }

    // Ein Ort für die Anpassung: das Blatt über der Seite, geöffnet aus der Start-Leiste. Werte
    // gelten sofort und werden gespeichert wie zuvor in der Karte am Ende des Inhalts.
    if (exercise.guided && adjustOpen) {
        AdjustSheet(onDismiss = { adjustOpen = false }) {
            SessionAdjustControls(
                durationLabel = if (roundBased) {
                    stringResource(R.string.adjust_rounds)
                } else {
                    stringResource(R.string.adjust_minutes)
                },
                duration = adjust.duration,
                durationDefault = defaults.duration,
                durationRange = defaults.durationRange,
                onDuration = {
                    adjust.duration = it
                    persistAdjustments()
                },
                // Gespeicherte und eigene Muster: nur die Dauer – Phasen ändert der Stift
                // (Editor), sonst überstimmten Anpassungen die gespeicherte Folge.
                inhale = defaults.inhale?.takeUnless { phasesInEditor }?.let { default ->
                    PhaseAdjust(adjust.inhale ?: default, default, AdjustLimits.INHALE_S) {
                        adjust.inhale = it
                        persistAdjustments()
                    }
                },
                hold = defaults.hold?.takeUnless { phasesInEditor }?.let { default ->
                    PhaseAdjust(adjust.hold ?: default, default, AdjustLimits.HOLD_S) {
                        adjust.hold = it
                        persistAdjustments()
                    }
                },
                exhale = defaults.exhale?.takeUnless { phasesInEditor }?.let { default ->
                    PhaseAdjust(adjust.exhale ?: default, default, AdjustLimits.EXHALE_S) {
                        adjust.exhale = it
                        persistAdjustments()
                    }
                },
                silence = adjust.silenceMinutes?.let { value ->
                    PhaseAdjust(value, adjust.silenceDefault ?: value, AdjustLimits.SILENCE_MINUTES) {
                        adjust.selectSilence(it)
                        persistAdjustments()
                    }
                },
                intervalsExpanded = intervalsExpanded,
                onToggleIntervals = { intervalsExpanded = !intervalsExpanded },
                // Runden sagt TalkBack als „Runden: 4“, Minuten ausgeschrieben.
                durationSpokenLabel = if (roundBased) stringResource(R.string.adjust_rounds) else stringResource(R.string.cd_adjust_duration),
                durationUnit = if (roundBased) null else R.plurals.cd_duration_minutes,
                durationValue = if (roundBased) null else R.string.adjust_value_minutes,
            )
        }
    }
}

/**
 * Gepinnter Start unter dem Inhalt ([StartBar], dasselbe Bauteil wie im Muster-Editor): oben
 * „Anpassen · 10 min ›“ (öffnet das [AdjustSheet]; mit Stille danach „· 4 min + 5 min Stille“),
 * darunter „Starten · ca. 10 min“. „Angepasst“ zeigt allein der Knopf zum Zurücksetzen, der nur nach
 * einer Anpassung erscheint; gesprochen bleibt es in der Ansage (Seitenkonzept 2026-11-26 §5). Knapp
 * in der Höhe nur der Wert ohne Stille („6 Runden ›“) – so passt die Leiste in eine Zeile (S-54).
 */
@Composable
private fun DetailStartBar(
    exercise: Exercise,
    adjust: SessionAdjustState,
    estimatedSeconds: Int,
    onOpenAdjust: () -> Unit,
    onStart: () -> Unit,
    onIntervalsReset: () -> Unit,
) {
    val rounds = pluralStringResource(R.plurals.detail_meta_rounds, adjust.duration, adjust.duration)
    // Gezeigt kurz („10 min“), gesprochen ausgeschrieben („10 Minuten“, A11Y-06).
    val duration = if (exercise.isRoundBased) rounds else stringResource(R.string.adjust_status_minutes, adjust.duration)
    val spokenDuration = if (exercise.isRoundBased) rounds else pluralStringResource(R.plurals.cd_duration_minutes, adjust.duration, adjust.duration)
    // Mit Stille danach: „4 min + 5 min Stille“, gesprochen „4 Minuten, danach 5 Minuten Stille“.
    val silence = adjust.silenceMinutes?.takeIf { it > 0 }
    val value = silence?.let { stringResource(R.string.adjust_status_with_silence, duration, it) } ?: duration
    val spokenValue = silence?.let {
        stringResource(R.string.cd_adjust_status_with_silence, spokenDuration, pluralStringResource(R.plurals.cd_duration_minutes, it, it))
    } ?: spokenDuration
    val modified = stringResource(R.string.adjust_modified)
    StartBar(
        adjustTitle = stringResource(R.string.adjust_title),
        adjustStatus = value,
        compactStatus = duration,
        adjustStatusDescription = if (adjust.modified) stringResource(R.string.cd_adjust_status_modified, spokenValue, modified) else spokenValue,
        onOpenAdjust = onOpenAdjust,
        startLabel = startLabel(exercise, estimatedSeconds),
        resetVisible = adjust.modified,
        onStart = onStart,
        onReset = {
            adjust.reset()
            onIntervalsReset()
        },
    )
}

/** „Starten · ca. 10 min“; offene Phasen „ab“, unter einer Minute nur „Starten“. */
@Composable
private fun startLabel(exercise: Exercise, estimatedSeconds: Int): String {
    val start = stringResource(R.string.action_start)
    return when {
        estimatedSeconds < 60 && !exercise.hasOpenPhases -> start

        exercise.hasOpenPhases -> stringResource(
            R.string.action_start_duration,
            start,
            stringResource(R.string.duration_approx_from, (estimatedSeconds / 60).coerceAtLeast(1)),
        )

        else -> stringResource(
            R.string.action_start_duration,
            start,
            stringResource(R.string.duration_approx, minutesRounded(estimatedSeconds)),
        )
    }
}

/**
 * Am Ende der Detailseite eines gespeicherten oder eigenen Musters (Eigentümer 2026-11-07):
 * „Duplizieren“ und „Vorherige Fassung wiederherstellen“ als gleichrangige umrandete Knöpfe
 * ([AdaptiveButtonRow], wie „Exportieren · Importieren“); passen sie nicht nebeneinander, stehen sie
 * untereinander. Wiederherstellen tauscht den Stand mit der vorherigen Fassung und bleibt danach
 * stehen (so ist es umkehrbar); die Bestätigung steht im Knopf selbst (MUSTER-01): Sobald der
 * getauschte Stand da ist, trägt er den Zustand „wiederhergestellt“ und sagt ihn einmal an
 * (A11Y-04). Kein Dialog, nichts Schwebendes.
 */
@Composable
private fun PatternVersionActions(exercise: Exercise, onDuplicate: (() -> Unit)?, onRestorePrevious: (() -> Unit)?) {
    // Der Stand, von dem aus wiederhergestellt wurde: Steht ein anderer da, ist der Tausch angekommen.
    var restoredFrom by remember { mutableStateOf<Exercise?>(null) }
    val restored = restoredFrom != null && restoredFrom != exercise
    val restoredState = stringResource(R.string.state_pattern_restored)
    AdaptiveButtonRow(primaryFirst = false) {
        onDuplicate?.let { duplicate ->
            AppOutlinedButton(
                onClick = duplicate,
                contentDescription = stringResource(R.string.cd_pattern_duplicate, exercise.name),
            ) { Text(stringResource(R.string.detail_pattern_duplicate)) }
        }
        onRestorePrevious?.let { restore ->
            AppOutlinedButton(
                onClick = {
                    restoredFrom = exercise
                    restore()
                },
                modifier = Modifier.semantics {
                    if (restored) {
                        stateDescription = restoredState
                        liveRegion = LiveRegionMode.Polite
                    }
                },
            ) { Text(stringResource(R.string.detail_pattern_restore)) }
        }
    }
}

/** Stift im Kopf generierter Muster: öffnet den Muster-Editor, Name in [description] (ICON-02). */
@Composable
private fun EditPatternButton(description: String, onClick: () -> Unit) {
    AppIconButton(onClick = onClick) {
        Icon(
            Icons.Filled.Edit,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = SECONDARY),
        )
    }
}

/**
 * „Zuletzt geübt: Di 27.10. · abends · danach ruhiger“ – wann die neueste Sitzung dieser Übung war
 * (wie „Zuletzt geübt“ in „Meins“, `lastPracticeSummary`) und, wenn es eins gibt, ihr Befinden als
 * Wort. Leise ([HintText]), gesprochen ausgeschrieben.
 */
@Composable
private fun LastPracticeLine(last: LastPractice) {
    val spoken = stringResource(R.string.detail_last_practice, last.spoken)
    HintText(
        stringResource(R.string.detail_last_practice, last.shown),
        modifier = Modifier.semantics { contentDescription = spoken },
    )
}

private const val SECONDS_PER_MINUTE = 60
