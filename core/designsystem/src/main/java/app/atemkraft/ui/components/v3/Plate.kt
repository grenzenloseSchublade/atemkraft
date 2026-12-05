package app.atemkraft.ui.components.v3

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import app.atemkraft.core.designsystem.R
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.splitAtDots
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemMotion
import app.atemkraft.ui.theme.v3.AtemSpace

/** Wie die Überschrift eines Tafel-Abschnitts aussieht. */
enum class PlateLabel {
    /** Abschnittskopf (16 sp fett wie [SectionHeader], bis 2026-12-05 Versalien `.rn-label`): „Mechanik“, „Anleitung“, „Studienlage“, „Quellen“. */
    CAPS,

    /** Marke der Lehre ([LoreMark]): Raute und „Lehre · nicht untersucht“ in [AtemColors.Lore]. */
    LORE,

    /** Leise Zeile (`.rn-klein`): „Siehe auch“. */
    QUIET,
}

/**
 * Abschnitt einer Tafel (`.rn-band.tv-teil`, RN-3): eine Gruppe über die volle Breite wie ein [Band], Innenrand
 * [AtemSpace.TextEdge] × [AtemSpace.Row] (zwei Abschnitte also [AtemSpace.Group] auseinander, ohne Linie – Entscheid des
 * Eigentümers 2026-12-05), oben die Überschrift ([label] in der Form [style]; [PlateLabel.CAPS] ist der Abschnittskopf
 * `titleMedium` wie [SectionHeader]) und rechts optional [trailing] (etwa die Studienlage oder „angepasst: aus 7 s“) – passt
 * beides nicht in eine Zeile, rutscht [trailing] darunter. Darunter der Inhalt mit [AtemSpace.Inner].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlateSection(
    label: String,
    modifier: Modifier = Modifier,
    style: PlateLabel = PlateLabel.CAPS,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            val headingModifier = Modifier.padding(end = AtemSpace.Row)
            when (style) {
                PlateLabel.CAPS -> Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    color = AtemColors.Text,
                    modifier = headingModifier.sectionTitle().semantics { heading() },
                )

                PlateLabel.LORE -> LoreMark(headingModifier, text = label, heading = true)

                PlateLabel.QUIET -> Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AtemColors.Text2,
                    modifier = headingModifier.semantics { heading() },
                )
            }
            trailing?.invoke()
        }
        // Der Abschnitt reicht schon über den Rand des Blatts hinaus; was darin steht, nicht noch einmal (wie PlateActionGroup).
        CompositionLocalProvider(LocalBandBleed provides 0.dp) { content() }
    }
}

/** Aufzählung (`.tv-liste`): Punkt [AtemDimens.BulletSize] in [AtemColors.Text3], Satz `bodyLarge` in [AtemColors.Text]. */
@Composable
fun BulletList(lines: List<String>, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.bodyLarge
    val line = rememberLineHeight(style)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner)) {
        lines.forEach { text ->
            Row(horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row), verticalAlignment = Alignment.Top) {
                Box(Modifier.size(AtemDimens.BulletSize, line), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(AtemDimens.BulletSize).clip(CircleShape).background(AtemColors.Text3))
                }
                Text(text, style = style, color = AtemColors.Text, modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * Startleiste der Tafel (`.tv-unten`, RN-3, RN-16, RN-31), fest unten: Linie oben, Grund [AtemColors.Night].
 * Optional oben [status] (einmalige Ansage, etwa „Anpassungen zurückgesetzt: wieder 10 min.“, höfliche
 * Live-Region). Darunter mit [onAdjust] die Zeile „**Anpassen** · [adjustValue] ›“ (≥ 52 dp, ein Knopf mit Namen
 * [adjustSpoken]) und daneben ↺ „Anpassungen zurücksetzen“ – ohne Anpassung gesperrt mit „…, nichts angepasst“
 * (eine Form für ↺, RN-16). Zuletzt „Beginnen“ über die volle Breite in Glut ([startText], Name [startSpoken]) –
 * die eine Glut-Fläche der Tafel. Beide Beschriftungen bleiben bis Schrift 1,3 in einer Zeile; passen sie
 * nicht, brechen sie an ihren Punkten in zwei Zeilen um, nie im Wort, nie gekürzt.
 */
@Composable
fun PlateStartBar(
    startText: String,
    startSpoken: String,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    adjustValue: String? = null,
    adjustSpoken: String? = null,
    onAdjust: (() -> Unit)? = null,
    resetEnabled: Boolean = false,
    onReset: (() -> Unit)? = null,
    status: String? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AtemColors.Night)
            .topLine()
            .padding(start = AtemSpace.TextEdge, end = AtemSpace.TextEdge, top = AtemSpace.Tight, bottom = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight),
    ) {
        if (status != null) {
            Text(
                status,
                style = MaterialTheme.typography.bodyMedium,
                color = AtemColors.Text,
                modifier = Modifier
                    .padding(horizontal = AtemSpace.Tight)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        if (onAdjust != null && adjustValue != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                AdjustLink(adjustValue, adjustSpoken ?: adjustValue, onAdjust, Modifier.weight(1f))
                if (onReset != null) {
                    AtemIconButton(
                        icon = AtemIcons.Reset,
                        contentDescription = stringResource(if (resetEnabled) R.string.v3_adjust_reset else R.string.v3_adjust_reset_none),
                        onClick = onReset,
                        enabled = resetEnabled,
                    )
                }
            }
        }
        PlateStartButton(startText, startSpoken, onStart)
    }
}

/**
 * „Beginnen · …“ der Tafel (`.rn-btn-p.rn-voll`, RN-3, RN-16): über die volle Breite in Glut mit ▶, Name [spoken].
 * Passt [text] nicht in eine Zeile, bricht er an seinen Punkten um, nie im Wort, nie gekürzt. Steht in der
 * [PlateStartBar] und unten im Blatt „Anpassen“ – beide sagen dasselbe.
 */
@Composable
fun PlateStartButton(text: String, spoken: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val labelStyle = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Platz für den Text im Knopf: Breite ohne Innenrand und Symbol (ButtonContent in Buttons.kt).
        val inner = constraints.maxWidth - with(LocalDensity.current) {
            (AtemSpace.TextEdge * 2 + AtemDimens.IconInButton + AtemSpace.Inner).roundToPx()
        }
        PrimaryButton(
            text = dotLines(text, labelStyle, inner, measurer),
            onClick = onClick,
            full = true,
            icon = AtemIcons.Play,
            modifier = Modifier.semantics { contentDescription = spoken },
        )
    }
}

/**
 * Die Zeile „**Anpassen** · Wert ›“ der Startleiste: ein Knopf, das Wort fett in [AtemColors.Text], der Wert leise.
 * Passt sie nicht in eine Zeile, steht der Wert unter „Anpassen“ (passt auch er nicht, jeder seiner Teile für sich).
 */
@Composable
private fun AdjustLink(value: String, spoken: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val word = stringResource(R.string.v3_adjust)
    val style = MaterialTheme.typography.bodyLarge
    val line = rememberLineHeight(style)
    Row(
        modifier = modifier
            .heightIn(min = AtemDimens.PlateAdjustHeight)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = spoken }
            // Oben und unten Luft: Mehrzeilig reichen die Glyphen sonst in die Rundung der Tippfläche (LAYOUT-03).
            .padding(start = AtemSpace.Tight, end = AtemSpace.Inner, top = AtemSpace.Tight, bottom = AtemSpace.Tight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        val text = buildAnnotatedString {
            withStyle(SpanStyle(color = AtemColors.Text, fontWeight = MaterialTheme.typography.labelLarge.fontWeight)) { append(word) }
            append(DOT_SEPARATOR)
            append(value)
        }
        BoxWithConstraints(Modifier.weight(1f)) {
            val measurer = rememberTextMeasurer()
            val oneLine = measurer.measure(text, style, softWrap = false, maxLines = 1).size.width <= constraints.maxWidth
            val valueLine = measurer.measure(value, style, softWrap = false, maxLines = 1).size.width <= constraints.maxWidth
            Text(
                if (oneLine) {
                    text
                } else {
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = AtemColors.Text, fontWeight = MaterialTheme.typography.labelLarge.fontWeight)) { append(word) }
                        append(LINE_BREAK)
                        append(if (valueLine) value else value.splitAtDots().joinToString(LINE_BREAK.toString()))
                    }
                },
                style = style,
                color = AtemColors.Text2,
            )
        }
        Box(Modifier.size(AtemDimens.IconDefault, line), contentAlignment = Alignment.Center) {
            Icon(AtemIcons.Chevron, contentDescription = null, tint = AtemColors.Text3) // dekorativ: der Name sagt „Anpassen“
        }
    }
}

/**
 * Zeile mit Stepper im Blatt „Anpassen“ (`.an-zeile`, RN-16), mindestens [AtemDimens.AdjustRowHeight]: links
 * [label] (`titleMedium`), darunter optional [hint] (`bodyMedium` [AtemColors.Text2], etwa „eine Runde: 19 s“)
 * und mit [modified] das Wort „angepasst“ (`labelMedium` in Glut, Tafel `.an-geaendert`); rechts der [Stepper]
 * (− Wert +). Passt das längste Wort links nicht neben den Stepper (Schrift 2,0), steht der Stepper darunter,
 * rechts bündig – so bricht kein Wort. Der Wert sagt sich als höfliche Live-Region an, mit „angepasst“, wenn er
 * von der Vorgabe abweicht; die Zeile „Etwa … Atemzüge pro Minute“ darunter spricht nicht zusätzlich. Mit
 * [announce] = false schweigt der Wert (mehrere Zeilen in einem Blatt: nur die zuletzt bediente spricht, A11Y-04);
 * [hintSpoken] liest den Hinweis mit ausgeschriebener Einheit („eine Runde: 19 Sekunden“, A11Y-06).
 */
@Composable
fun AdjustStepRow(
    label: String,
    value: String,
    valueSpoken: String,
    lessLabel: String,
    moreLabel: String,
    onLess: (() -> Unit)?,
    onMore: (() -> Unit)?,
    modifier: Modifier = Modifier,
    hint: String? = null,
    modified: Boolean = false,
    hintSpoken: String? = null,
    announce: Boolean = true,
) {
    val spoken = if (modified) stringResource(R.string.v3_adjusted_spoken, valueSpoken) else valueSpoken
    val gap = AtemSpace.Row
    Layout(
        contents = listOf(
            {
                Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                    Text(label, style = MaterialTheme.typography.titleMedium, color = AtemColors.Text)
                    if (hint != null) {
                        Text(
                            hint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AtemColors.Text2,
                            modifier = if (hintSpoken != null) Modifier.semantics { contentDescription = hintSpoken } else Modifier,
                        )
                    }
                    if (modified) Text(stringResource(R.string.v3_adjusted), style = MaterialTheme.typography.labelMedium, color = AtemColors.Ember)
                }
            },
            { Stepper(value, lessLabel, moreLabel, onLess, onMore, valueSpoken = spoken, announce = announce) },
        ),
        modifier = modifier.fillMaxWidth().heightIn(min = AtemDimens.AdjustRowHeight).testTag(ADJUST_ROW_TAG),
    ) { (labelPart, stepperPart), constraints ->
        val width = constraints.maxWidth
        val gapPx = gap.roundToPx()
        val stepper = stepperPart.first().measure(Constraints(maxWidth = width))
        val labelMeasurable = labelPart.first()
        val beside = width - stepper.width - gapPx
        val minHeight = constraints.minHeight
        if (labelMeasurable.minIntrinsicWidth(Constraints.Infinity) <= beside) {
            val text = labelMeasurable.measure(Constraints(maxWidth = beside.coerceAtLeast(0)))
            val height = maxOf(text.height, stepper.height, minHeight)
            layout(width, height) {
                text.placeRelative(0, (height - text.height) / 2)
                stepper.placeRelative(width - stepper.width, (height - stepper.height) / 2)
            }
        } else {
            val text = labelMeasurable.measure(Constraints(maxWidth = width))
            val height = maxOf(text.height + gapPx / 2 + stepper.height, minHeight)
            layout(width, height) {
                text.placeRelative(0, 0)
                stepper.placeRelative(width - stepper.width, height - stepper.height)
            }
        }
    }
}

/**
 * Aufklapper (`.an-auf`, RN-16 „Phasen anpassen“, „Mehr dazu“): Zeile über die volle Breite, mindestens 48 dp,
 * [title] `labelLarge` in [AtemColors.Text], am Ende der Pfeil ([AtemColors.Text3]), aufgeklappt nach oben
 * gedreht. Rolle Knopf mit Zustand „aufgeklappt“/„zugeklappt“; den Inhalt zeigt der Aufrufer darunter in [DisclosureBody]. Optional
 * unter dem Titel [meta] (`bodyMedium` [AtemColors.Text2], bricht nur an ihren Punkten um), etwa „11 Sitzungen ·
 * 96 min“ unter einem Monat im Logbuch (RN-29); der Pfeil bleibt auf der ersten Titelzeile. Mit [metaSpoken] (dieselbe
 * Meta ausgeschrieben, ohne „·“, A11Y-06) heißt der Knopf „November, 11 Sitzungen, 96 Minuten“.
 */
@Composable
fun Disclosure(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    meta: String? = null,
    metaSpoken: String? = null,
) {
    val state = stringResource(if (expanded) R.string.v3_expanded else R.string.v3_collapsed)
    val reduceMotion = rememberReduceMotion()
    val turn by animateFloatAsState(
        targetValue = if (expanded) HALF_TURN else 0f,
        animationSpec = if (reduceMotion) snap() else tween(AtemMotion.Disclosure),
        label = "disclosure",
    )
    val style = MaterialTheme.typography.labelLarge
    val line = rememberLineHeight(style)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AtemDimens.MinTouchTarget)
            .clickable(role = Role.Button) { onExpandedChange(!expanded) }
            .semantics {
                stateDescription = state
                if (metaSpoken != null) contentDescription = "$title, $metaSpoken"
            },
        verticalAlignment = if (meta == null) Alignment.CenterVertically else Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        if (meta == null) {
            Text(title, style = style, color = AtemColors.Text, modifier = Modifier.weight(1f))
        } else {
            Column(Modifier.weight(1f).padding(vertical = AtemSpace.Inner), verticalArrangement = Arrangement.spacedBy(AtemSpace.Tight)) {
                Text(title, style = style, color = AtemColors.Text)
                DotText(meta, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
            }
        }
        Box(
            Modifier.then(if (meta == null) Modifier else Modifier.padding(top = AtemSpace.Inner)).size(AtemDimens.IconDefault, line),
            contentAlignment = Alignment.Center,
        ) {
            Icon(AtemIcons.Expand, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.rotate(turn)) // dekorativ: der Zustand steht im Namen
        }
    }
}

/**
 * Inhalt unter einem [Disclosure] (oder einer eigenen aufklappbaren Zeile): Er klappt auf und zu, statt zu springen (UX-Prüfung
 * 2026-12-02, Befund 3) – hinein mit [AtemMotion.EaseEnter], zu kürzer mit [AtemMotion.EaseExit]; bei „Bewegung reduzieren“
 * blendet er nur kurz über. [arrangement] ordnet mehrere Kinder (ab Werk der Abstand von [Band] und [PlateSection]).
 */
@Composable
fun DisclosureBody(
    expanded: Boolean,
    modifier: Modifier = Modifier,
    arrangement: Arrangement.Vertical = Arrangement.spacedBy(AtemSpace.Inner),
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduced = rememberReduceMotion()
    AnimatedVisibility(
        visible = expanded,
        modifier = modifier,
        enter = if (reduced) fadeIn(AtemMotion.enter(reduced = true, AtemMotion.NavPush)) else expandVertically(AtemMotion.enter(reduced = false, AtemMotion.NavPush)) + fadeIn(AtemMotion.enter(reduced = false, AtemMotion.NavPush)),
        exit = if (reduced) fadeOut(AtemMotion.exit(reduced = true, AtemMotion.NavPop)) else shrinkVertically(AtemMotion.exit(reduced = false, AtemMotion.NavPop)) + fadeOut(AtemMotion.exit(reduced = false, AtemMotion.NavPop)),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = arrangement, content = content)
    }
}

/**
 * Aktion der Tafel als ganze Zeile (RN-31 `.mt-tun`: „Duplizieren“, „Vorherige Fassung wiederherstellen“, „Als eigenes
 * Muster anpassen ›“): mindestens [AtemDimens.PlateAdjustHeight] hoch über die volle Breite, vorn [icon] in
 * [AtemColors.Text2], [text] `bodyLarge` in [AtemColors.Text] (bricht zwischen Wörtern um, nie gekürzt), mit [chevron]
 * am Ende ›, wenn sie woandershin führt. Ein Knopf mit Namen [spoken]; [state] ist ihr Zustand („wiederhergestellt“)
 * und mit [live] eine höfliche Live-Region – sie sagt einen neuen Zustand einmal an. Keine Fläche, keine Glut.
 */
@Composable
fun PlateAction(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spoken: String = text,
    chevron: Boolean = false,
    state: String? = null,
    live: Boolean = false,
) {
    Row(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = AtemDimens.PlateAdjustHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = spoken
                if (state != null) stateDescription = state
                if (live) liveRegion = LiveRegionMode.Polite
            }
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
    ) {
        Icon(icon, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: das Wort ist der Name
        Text(text, style = MaterialTheme.typography.bodyLarge, color = AtemColors.Text, modifier = Modifier.weight(1f))
        if (chevron) {
            Icon(AtemIcons.Chevron, contentDescription = null, tint = AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: der Name sagt, wohin
        }
    }
}

/**
 * Gruppe von [PlateAction]-Zeilen als eigener Tafel-Abschnitt (RN-31 Bereich „Fassungen“): Linie oben wie
 * [PlateSection], [label] als Abschnittslabel in Versalien (Überschrift, gelesen wie geschrieben), darunter die Zeilen
 * ohne weiteren Innenrand – sie tragen ihren eigenen und bleiben über die volle Breite tippbar.
 */
@Composable
fun PlateActionGroup(label: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.bandBleed(LocalBandBleed.current).then(modifier).fillMaxWidth().topLine().padding(vertical = AtemSpace.Inner)) {
        // Die Zeilen darin reichen schon mit der Gruppe über den Rand des Blatts hinaus.
        CompositionLocalProvider(LocalBandBleed provides 0.dp) {
            CapsLabel(label, Modifier.padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Inner))
            content()
        }
    }
}

/**
 * Nachfrage in der Seite (RN-31 #loeschen, `.mt-frage`), etwa vor dem Löschen eines Musters: Fläche
 * [AtemColors.Surface1] mit Linie oben und unten, [question] als Warnzeile (Zeichen und Satz, eine höfliche
 * Live-Region – sie sagt sich einmal an, wenn die Frage erscheint), darunter [detail] (`bodyMedium`
 * [AtemColors.Text2]) und zwei gleich breite Knöpfe: [keepText] mit Rand, [confirmText] mit Rand und Wort in
 * [AtemColors.Caution] und dem Eimer – nie Glut (die gehört dem Beginnen). [confirmSpoken] nennt, was endgültig
 * geschieht („Abendwelle endgültig löschen“). Passt ein Wort nicht in die halbe Breite, stehen die Knöpfe
 * untereinander ([EvenRow]). [extra] steht zwischen Satz und Knöpfen, etwa „Vorher als Datei sichern ›“ vor dem
 * Leeren des Logbuchs (RN-29 #leeren).
 */
@Composable
fun InlineConfirm(
    question: String,
    detail: String,
    keepText: String,
    confirmText: String,
    onKeep: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmSpoken: String = confirmText,
    extra: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .bandBleed(LocalBandBleed.current)
            .then(modifier)
            .fillMaxWidth()
            .background(AtemColors.Surface1)
            .topLine()
            .bottomLine()
            .padding(horizontal = AtemSpace.TextEdge, vertical = AtemSpace.Row),
        verticalArrangement = Arrangement.spacedBy(AtemSpace.Inner),
    ) {
        CautionLine(question, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2)
        extra?.invoke()
        EvenRow(slots = 2) {
            SecondaryButton(keepText, onClick = onKeep)
            CautionButton(confirmText, onClick = onConfirm, spoken = confirmSpoken)
        }
    }
}

/**
 * Testkennung einer [AdjustStepRow]: eine Steuerzeile mit eigener Endspalte (Stepper). Die Prüfung ANATOMIE zählt sie
 * wie die Steuerzeilen von 2.11 (mindestens 48 dp hoch; der Fließtext über ihr endet an ihr, STYLEGUIDE §4.5).
 */
const val ADJUST_ROW_TAG = "anatomie-steuerzeile-v3"

/** Linie [AtemColors.Line] unten über die ganze Breite (dekorativ). */
private fun Modifier.bottomLine(): Modifier = drawBehind {
    val stroke = AtemDimens.BorderThin.toPx()
    drawLine(AtemColors.Line, Offset(0f, size.height - stroke / 2), Offset(size.width, size.height - stroke / 2), stroke)
}

private const val HALF_TURN = 180f
private const val LINE_BREAK = '\n'
