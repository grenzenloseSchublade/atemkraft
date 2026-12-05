package app.atemkraft.ui.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.atemkraft.data.Atemlehre
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.fourWeeks
import app.atemkraft.data.recentDays
import app.atemkraft.data.recentSummary
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.LoreIds
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.SessionConfig
import app.atemkraft.domain.SessionLogEntry
import app.atemkraft.domain.adjusted
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.domain.listRhythm
import app.atemkraft.domain.mechanics
import app.atemkraft.domain.shortLabel
import app.atemkraft.domain.withoutMarks
import app.atemkraft.ui.components.v3.AdjustStepRow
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
import app.atemkraft.ui.components.v3.BulletList
import app.atemkraft.ui.components.v3.CautionLine
import app.atemkraft.ui.components.v3.CautionMark
import app.atemkraft.ui.components.v3.CautionSection
import app.atemkraft.ui.components.v3.ChoiceRow
import app.atemkraft.ui.components.v3.Disclosure
import app.atemkraft.ui.components.v3.DotText
import app.atemkraft.ui.components.v3.EarlierWeekDots
import app.atemkraft.ui.components.v3.EvidenceMark
import app.atemkraft.ui.components.v3.ExerciseRow
import app.atemkraft.ui.components.v3.GroupHeader
import app.atemkraft.ui.components.v3.GuidancePart
import app.atemkraft.ui.components.v3.GuidanceStatusRow
import app.atemkraft.ui.components.v3.InlineConfirm
import app.atemkraft.ui.components.v3.LogRow
import app.atemkraft.ui.components.v3.LoreSection
import app.atemkraft.ui.components.v3.MechanicsCurve
import app.atemkraft.ui.components.v3.PageHeader
import app.atemkraft.ui.components.v3.PlateLabel
import app.atemkraft.ui.components.v3.PlateSection
import app.atemkraft.ui.components.v3.PlateStartBar
import app.atemkraft.ui.components.v3.PrimaryButton
import app.atemkraft.ui.components.v3.RaumHeader
import app.atemkraft.ui.components.v3.RhythmLine
import app.atemkraft.ui.components.v3.SearchPill
import app.atemkraft.ui.components.v3.SecondaryButton
import app.atemkraft.ui.components.v3.SectionLabel
import app.atemkraft.ui.components.v3.SegmentedChoice
import app.atemkraft.ui.components.v3.StillnessLine
import app.atemkraft.ui.components.v3.TextLink
import app.atemkraft.ui.components.v3.ToggleChipRow
import app.atemkraft.ui.components.v3.TutMirGutMark
import app.atemkraft.ui.components.v3.TutMirGutToggle
import app.atemkraft.ui.components.v3.WeekDots
import app.atemkraft.ui.components.v3.durationLabel
import app.atemkraft.ui.components.v3.durationSpoken
import app.atemkraft.ui.components.v3.feelingWord
import app.atemkraft.ui.components.v3.practicedWhen
import app.atemkraft.ui.components.v3.weekSummary
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemraumTheme
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import app.atemkraft.core.designsystem.R as DesignR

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
                BreathForm(BreathFormStyle.EMBER_BALL, inhale, size = BreathFormSize.SMALL)
            }
            FormRow {
                BreathForm(BreathFormStyle.EMBER_WAVE, still, size = BreathFormSize.SMALL)
                BreathForm(BreathFormStyle.LIGHT_PEBBLE, still, size = BreathFormSize.SMALL)
                BreathForm(BreathFormStyle.CURVE_PEN, still, size = BreathFormSize.SMALL, rhythm = box.breathRhythm())
                BreathForm(BreathFormStyle.EMBER_BALL, still, size = BreathFormSize.SMALL)
            }
            FormRow {
                BreathForm(BreathFormStyle.EMBER_WAVE, inhale, size = BreathFormSize.EXCERPT)
                BreathForm(BreathFormStyle.LIGHT_PEBBLE, inhale, size = BreathFormSize.EXCERPT)
                BreathForm(BreathFormStyle.CURVE_PEN, inhale, size = BreathFormSize.EXCERPT, rhythm = resonance.breathRhythm())
                BreathForm(BreathFormStyle.EMBER_BALL, inhale, size = BreathFormSize.EXCERPT)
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
            // Schicht der Körperfigur (RN-8 `.kor-schicht`): einmal Anatomie gewählt, einmal Energetik (Lehre-Fläche).
            listOf("Anatomie", "Energetik").forEach { chosen ->
                SegmentedChoice(
                    options = listOf("Anatomie", "Energetik"),
                    selected = chosen,
                    onSelect = {},
                    label = { it },
                    lore = { it == "Energetik" },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = AtemDimens.ScreenPadding, vertical = AtemDimens.GapSmall),
                )
            }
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
            // Muster-Karten der Yoga-Lehre als Rhythmuskurve (RN-38): Stufen beim Einatmen, Stöße mit passivem Einatmen.
            BandRow(title = "Viloma I", meta = "Einatmen in drei Stufen", onClick = {}, leading = { RhythmLine(Atemlehre.patterns.first { it.id == LoreIds.VILOMA_EIN }.breathRhythm()) })
            BandRow(title = "Kapalabhati", meta = "Stoß aus, passiv ein", onClick = {}, leading = { RhythmLine(Atemlehre.patterns.first { it.id == LoreIds.KAPALABHATI }.breathRhythm()) })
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
            V3ListBausteine()
            V3PracticeBausteine()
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

/**
 * Bausteine der Übungsliste (RN-13, RN-14, RN-46): Suchpille leer und mit Eingabe, Abschnittslabel mit
 * Zahl, Anlässe und Filter als umschaltbare Chips (Glut-Rand), „Ordnen nach“, Familienkopf, Warnmarke
 * und Übungszeilen – mit ▶, intensiv, markiert, eigenes Muster, Gewohnheit ohne ▶. Die längsten Namen
 * der Tafeln, Dauer mit derselben Regel wie im Raum.
 */
@Composable
private fun V3ListBausteine() {
    val byId = BuiltInExercises.all.associateBy { it.id }
    val wimHof = checkNotNull(byId["wim-hof"])
    val nadi = checkNotNull(byId["nadi-shodhana"])
    val viloma = checkNotNull(byId["viloma-aus"])
    val bhramari = checkNotNull(byId["bhramari"])
    val buteyko = checkNotNull(byId["buteyko"])
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(AtemDimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AtemDimens.ListGap),
        ) {
            SearchPill(rememberTextFieldState(), placeholder = "Name, Anlass oder Wort")
            SearchPill(rememberTextFieldState("478"), placeholder = "Name, Anlass oder Wort")
            SectionLabel("Anlässe")
            ToggleChipRow(
                options = listOf("Stress", "Kurzatmig", "Schlafen", "Fokus", "Wach", "Erschöpft", "Ankommen"),
                isOn = { it == "Kurzatmig" },
                onToggle = { _, _ -> },
                label = { it },
                groupName = "Anlässe",
            )
            SectionLabel("Filter", status = "17 Übungen")
            ToggleChipRow(
                options = listOf("Bis 3 min", "Ohne Halten", "Aus dem Yoga"),
                isOn = { it == "Ohne Halten" },
                onToggle = { _, _ -> },
                label = { it },
                groupName = "Filter",
                compact = true,
            )
            SectionLabel("Ordnen nach")
            ChoiceRow(
                options = listOf("Familie", "Atemform", "A–Z"),
                selected = "Familie",
                onSelect = {},
                label = { it },
                groupName = "Ordnen nach",
                compact = true,
            )
            CautionMark("intensiv")
        }
        GroupHeader("Aktivieren", count = "2 Übungen")
        ExerciseRow(
            title = wimHof.name,
            onOpen = {},
            sentence = wimHof.shortDescription,
            duration = durationLabel(wimHof.estimatedTotalSeconds(), wimHof.hasOpenPhases),
            durationSpoken = durationSpoken(wimHof.estimatedTotalSeconds(), wimHof.hasOpenPhases),
            evidence = wimHof.evidence,
            intense = true,
            rhythm = wimHof.breathRhythm(),
            onStart = {},
        )
        GroupHeader("Ausgleichen", count = "4 Übungen")
        ExerciseRow(
            title = nadi.name,
            onOpen = {},
            sentence = nadi.shortDescription,
            duration = durationLabel(nadi.estimatedTotalSeconds()),
            evidence = nadi.evidence,
            marked = true,
            rhythm = nadi.breathRhythm(),
            onStart = {},
        )
        ExerciseRow(
            title = viloma.name,
            onOpen = {},
            sentence = viloma.shortDescription,
            duration = durationLabel(viloma.estimatedTotalSeconds()),
            evidence = viloma.evidence,
            rhythm = viloma.breathRhythm(),
            onStart = {},
        )
        GroupHeader("Eigene Muster", count = "2 Muster")
        ExerciseRow(
            title = "Abendwelle",
            onOpen = {},
            sentence = "Von dir gestaltet: ein langer Ausatem, ohne Halten.",
            duration = "15 min",
            ownPattern = true,
            marked = true,
            rhythm = bhramari.breathRhythm(),
            onStart = {},
        )
        GroupHeader("Gewohnheiten", count = "3 zum Lesen")
        ExerciseRow(title = buteyko.name, onOpen = {}, sentence = buteyko.shortDescription, evidence = buteyko.evidence)
    }
}

/**
 * Bausteine von „Meins“ und Logbuch (RN-6, RN-29) mit den Prototyp-Daten aus RN-NOTIZEN: Wochenpunkte Mi–Di
 * (heute Di 1. Dezember), Bilanzsatz, drei frühere Wochen, Logbuch-Zeilen mit Rhythmuskurve, Stille, Befinden,
 * ohne Befinden und ohne Kurve. Gerechnet wie auf der Seite – aus den Einträgen über `:core:data`.
 */
@Composable
private fun V3PracticeBausteine() {
    val zone = ZoneId.of("Europe/Berlin")
    val today = LocalDate.of(2026, 12, 1)
    val entries = PROTOTYPE_LOG.map { (day, minutes) ->
        SessionLogEntry(
            exerciseId = "resonanz",
            exerciseName = "Resonanz-Atmung",
            family = null,
            startedAtEpochMs = day.atTime(7, 0).atZone(zone).toInstant().toEpochMilli(),
            durationMs = minutes * 60_000L,
            roundsCompleted = 0,
        )
    }
    val week = recentDays(entries, today, zone)
    val (summary, summarySpoken) = with(recentSummary(week)) { weekSummary(activeDays, minutes) }
    val byId = BuiltInExercises.all.associateBy { it.id }
    val resonance = checkNotNull(byId["resonanz"])
    val fire = checkNotNull(byId["feueratmung"])
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH, vertical = AtemDimens.BandPaddingV),
            verticalArrangement = Arrangement.spacedBy(AtemDimens.GapSmall),
        ) {
            SectionLabel("Letzte sieben Tage")
            WeekDots(sessions = week.map { it.sessions }, firstDay = week.first().date, today = today)
            Text(summary, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Modifier.semantics { contentDescription = summarySpoken })
            fourWeeks(entries, today, zone).forEach { earlier ->
                EarlierWeekDots(start = earlier.start, practiced = earlier.days.map { it.practiced })
            }
        }
        GroupHeader("Heute", count = "17 min")
        LogRow(
            title = "Resonanz-Atmung → Stille",
            duration = "15 min",
            time = "21:41",
            feeling = feelingWord(Feeling.CALMER),
            spoken = "Resonanz-Atmung, danach Stille, heute 21:41, 15 Minuten, danach ruhiger",
            onClick = {},
            leading = { RhythmLine(checkNotNull(resonance.listRhythm())) },
        )
        GroupHeader("Letzte 7 Tage", count = "5 Sitzungen · 38 min")
        LogRow(
            title = fire.name,
            duration = "3 min",
            time = "Do 07:05",
            feeling = feelingWord(Feeling.MORE_AWAKE),
            spoken = "Feueratmung, Donnerstag 07:05, 3 Minuten, danach wacher",
            onClick = {},
            leading = { RhythmLine(checkNotNull(fire.listRhythm())) },
        )
        LogRow(
            title = "Stille mit Gong",
            duration = "15 min",
            time = "Sa 07:40",
            note = "noch ohne Befinden",
            spoken = "Stille mit Gong, Samstag 07:40, 15 Minuten, noch ohne Befinden",
            onClick = {},
            leading = { StillnessLine() },
        )
        LogRow(title = "Box-Atmung", duration = "4 min", time = "30. Okt. 18:05", spoken = "Box-Atmung, 30. Oktober 18:05, 4 Minuten", onClick = {})
    }
}

/** Sitzungen der Prototyp-Daten (RN-NOTIZEN) im November und Dezember 2026: Tag und Minuten. */
private val PROTOTYPE_LOG: List<Pair<LocalDate, Long>> = listOf(
    LocalDate.of(2026, 12, 1) to 15L,
    LocalDate.of(2026, 12, 1) to 2L,
    LocalDate.of(2026, 11, 30) to 10L,
    LocalDate.of(2026, 11, 29) to 6L,
    LocalDate.of(2026, 11, 28) to 15L,
    LocalDate.of(2026, 11, 26) to 4L,
    LocalDate.of(2026, 11, 26) to 3L,
    LocalDate.of(2026, 11, 25) to 10L,
    LocalDate.of(2026, 11, 24) to 10L,
    LocalDate.of(2026, 11, 22) to 10L,
    LocalDate.of(2026, 11, 21) to 10L,
    LocalDate.of(2026, 11, 18) to 10L,
    LocalDate.of(2026, 11, 16) to 10L,
    LocalDate.of(2026, 11, 12) to 10L,
    LocalDate.of(2026, 11, 10) to 10L,
    LocalDate.of(2026, 11, 6) to 10L,
    LocalDate.of(2026, 11, 4) to 10L,
)

/**
 * Bausteine der Tafel (RN-3, RN-15, RN-16, RN-17, RN-31, RN-49): Kopf ohne Titel mit drei Aktionen, Mechanik im
 * echten Takt (Nadi Shodhana mit Seiten, Box mit Halten, Resonanz angepasst zweimal) und in Abschnitten (Wim Hof,
 * Feueratmung), Warn- und Lehre-Abschnitt, Studienlage mit Aufklapper, Aufzählung, Nachfrage beim Löschen,
 * Stepper-Zeilen des Blatts „Anpassen“ und die Startleiste – normal und mit gesperrtem ↺ samt Ansage.
 */
@Composable
internal fun V3TafelBausteineScene() {
    val byId = BuiltInExercises.all.associateBy { it.id }
    fun mechanics(id: String, config: SessionConfig = SessionConfig()) = checkNotNull(checkNotNull(byId[id]).adjusted(config).mechanics())
    val nadi = checkNotNull(byId["nadi-shodhana"])
    val wimHof = checkNotNull(byId["wim-hof"])
    val box = checkNotNull(byId["box-4-4-4-4"])
    val now = SCENE_NOW
    AtemraumTheme {
        Column(Modifier.fillMaxSize().background(AtemColors.Night)) {
            PageHeader(
                title = "Abendwelle",
                onBack = {},
                backDescription = "Zurück zu Alle Übungen",
                showTitle = false,
                action = {
                    TutMirGutToggle(marked = true, onMarkedChange = {})
                    AtemIconButton(AtemIcons.Edit, contentDescription = "Abendwelle im Editor bearbeiten", onClick = {})
                    AtemIconButton(AtemIcons.Delete, contentDescription = "Abendwelle löschen. Fragt einmal nach", onClick = {})
                },
            )
            InlineConfirm(
                question = "Abendwelle löschen?",
                detail = "Das Muster verschwindet aus „Meins“ und aus „Tut mir gut“. Im Logbuch bleibt „Abendwelle“ als Eintrag stehen.",
                keepText = "Behalten",
                confirmText = "Löschen",
                onKeep = {},
                onConfirm = {},
                confirmSpoken = "Abendwelle endgültig löschen",
            )
            Band { CautionSection("Intensiv: bitte vor dem ersten Mal lesen", wimHof.cautions) }
            PlateSection("Mechanik") { MechanicsCurve(mechanics("nadi-shodhana"), running = false) }
            PlateSection("Mechanik") { MechanicsCurve(mechanics("box-4-4-4-4"), running = false) }
            PlateSection("Mechanik", trailing = { Text("angepasst: aus 7\u00A0s", style = MaterialTheme.typography.labelMedium, color = AtemColors.Ember) }) {
                MechanicsCurve(mechanics("resonanz", SessionConfig(minutes = 10, inhaleSeconds = 4.0, exhaleSeconds = 7.0)), running = false)
            }
            PlateSection("Mechanik") { MechanicsCurve(mechanics("wim-hof")) }
            PlateSection("Mechanik") { MechanicsCurve(mechanics("feueratmung")) }
            PlateSection("Mechanik") { MechanicsCurve(mechanics("viloma-ein"), running = false) }
            PlateSection("Hinweise & Sicherheit") { BulletList(nadi.cautions) }
            PlateSection("Studienlage", trailing = { EvidenceMark(EvidenceLevel.STUDIED) }) {
                Text(box.effect, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
                DotText(box.references.joinToString(DOT_SEPARATOR) { it.shortLabel() }, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
                Disclosure("Mehr dazu", expanded = true, onExpandedChange = {})
                Disclosure("Phasen anpassen", expanded = false, onExpandedChange = {})
            }
            PlateSection(stringResource(DesignR.string.v3_lore_mark), style = PlateLabel.LORE) {
                LoreSection {
                    Text(checkNotNull(box.lore).teaser.withoutMarks(), style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text)
                    Text(checkNotNull(checkNotNull(box.lore).source), style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text3)
                }
            }
            PlateSection("Siehe auch", style = PlateLabel.QUIET) {
                val (shown, _) = practicedWhen(now - SIX_DAYS, now, SCENE_ZONE)
                DotText("Zuletzt geübt: $shown${DOT_SEPARATOR}danach ${feelingWord(Feeling.CALMER)}", style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
            Column(Modifier.fillMaxWidth().padding(horizontal = AtemDimens.BandPaddingH)) {
                AdjustStepRow("Dauer", "10\u00A0min", "10 Minuten", "Dauer verringern", "Dauer erhöhen", onLess = {}, onMore = {})
                AdjustStepRow("Runden", "8", "8 Runden", "Runden verringern", "Runden erhöhen", onLess = {}, onMore = {}, hint = "eine Runde: 16\u00A0s")
                AdjustStepRow("Danach Stille", "Aus", "aus", "Weniger, schon aus", "Danach Stille erhöhen", onLess = null, onMore = {}, hint = "1–60 min oder Aus")
                AdjustStepRow("Ausatmen", "7\u00A0s", "7 Sekunden", "Ausatmen verringern", "Ausatmen erhöhen", onLess = {}, onMore = {}, modified = true)
            }
            PlateStartBar(
                startText = "Beginnen · 10\u00A0min + 5\u00A0min Stille",
                startSpoken = "Resonanz-Atmung beginnen, 10 Minuten, danach 5 Minuten Stille",
                onStart = {},
                adjustValue = "10\u00A0min + 5\u00A0min Stille",
                adjustSpoken = "Anpassen: 10 Minuten, danach 5 Minuten Stille, angepasst",
                onAdjust = {},
                resetEnabled = true,
                onReset = {},
            )
        }
    }
}

/** Die Startleiste mit Ansage („Anpassungen zurückgesetzt …“) als eigenes Bild: je Bild eine Glut-Fläche (E-11, `EINE-GLUT`). */
@Composable
internal fun V3StartBarStatusScene() {
    AtemraumTheme {
        Column(Modifier.fillMaxWidth().background(AtemColors.Night)) {
            PlateStartBar(
                startText = "Beginnen · 5,5\u00A0min · ohne Stille",
                startSpoken = "Nadi Shodhana beginnen, 6 Minuten, ohne Stille danach",
                onStart = {},
                adjustValue = "6\u00A0min · ohne Stille",
                adjustSpoken = "Anpassen: 6 Minuten, ohne Stille danach",
                onAdjust = {},
                resetEnabled = false,
                onReset = {},
                status = "Anpassungen zurückgesetzt: wieder 6\u00A0min.",
            )
        }
    }
}

/** Feste Uhr der Szenen: Sonntag, 6. Dezember 2026, 21:40 (Uhrzeit wie auf den Tafeln). */
private val SCENE_ZONE: ZoneId = ZoneId.of("Europe/Berlin")
private val SCENE_NOW: Long = ZonedDateTime.of(2026, 12, 6, 21, 40, 0, 0, SCENE_ZONE).toInstant().toEpochMilli()
private const val SIX_DAYS = 6L * 24 * 60 * 60 * 1000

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
