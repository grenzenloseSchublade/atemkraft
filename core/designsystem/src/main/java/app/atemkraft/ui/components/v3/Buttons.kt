package app.atemkraft.ui.components.v3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace
import app.atemkraft.ui.theme.v3.TapLight

/**
 * Primärer Knopf (Tafel `.rn-btn-p`): Glut gefüllt, Text [AtemColors.OnEmber] `labelLarge`, Pille,
 * mindestens 48 dp hoch; mit [full] über die ganze Breite und 56 dp (`.rn-voll`). Die Hauptaktion: **höchstens einer
 * je Bild** (E-11, Gate `EINE-GLUT` über den Merker [EmberFill]); eine gewählte Wahl ist nie Glut gefüllt. [icon] steht vor dem Wort.
 * Der Text bricht nur zwischen Wörtern um, nie im Wort; Beschriftungen mit „·“ teilt der Aufrufer an den
 * Punkten, wenn sie nicht in eine Zeile passen ([dotLines]). Mit [enabled] false gesperrt: Fläche
 * [AtemColors.Surface1], Text [AtemColors.Text3], für TalkBack „deaktiviert“ (etwa, solange die
 * gespeicherte Wahl noch nicht gelesen ist).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    full: Boolean = false,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val tap = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.buttonSize(full).then(if (enabled) Modifier.emberFill() else Modifier).indication(tap, TapLight.PillOnEmber),
        enabled = enabled,
        interactionSource = tap,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AtemColors.Ember,
            contentColor = AtemColors.OnEmber,
            disabledContainerColor = AtemColors.Surface1,
            disabledContentColor = AtemColors.Text3,
        ),
        contentPadding = PaddingValues(horizontal = AtemSpace.TextEdge),
    ) { ButtonContent(text, icon, bold = true) }
}

/**
 * Leiser Zweitknopf (Tafel `.rn-btn-s`; Entscheid des Eigentümers 2026-12-05: „Zweitknöpfe = leise Fläche ohne Rand“): leise
 * Fläche ([quietFill], auf einer Fläche die Nacht) ohne Rand, Wort `labelMedium` (Regular – fett ist nur die Hauptaktion) in
 * [AtemColors.Text], sonst wie [PrimaryButton]. Für gleichrangige Aktionen neben oder unter dem primären Knopf. Mit [enabled]
 * false gesperrt (Tafel `[aria-disabled]`): ohne Fläche, Wort [AtemColors.Text3], für TalkBack „deaktiviert“; den Grund nennt
 * der Aufrufer im Namen ([modifier], etwa „+ Ein, gesperrt: höchstens 12 Phasen“, KL-5).
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    full: Boolean = false,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val tap = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.buttonSize(full).tapLight(tap),
        enabled = enabled,
        interactionSource = tap,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = quietFill,
            contentColor = AtemColors.Text,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = AtemColors.Text3,
        ),
        contentPadding = PaddingValues(horizontal = AtemSpace.TextEdge),
    ) { ButtonContent(text, icon) }
}

/**
 * Knopf für eine endgültige Aktion (Tafel `.dl-weg`, `.mt-frage` „Löschen“): leise Fläche ohne Rand wie [SecondaryButton],
 * Wort und [icon] davor (ab Werk der Eimer) in [AtemColors.Caution] – Farbe nie allein (Zeichen und Wort), nie Glut (die
 * gehört dem Beginnen). [spoken] nennt, was endgültig geschieht („Abendwelle endgültig löschen“, „Verwerfen: Muster … nicht
 * speichern“).
 */
@Composable
fun CautionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spoken: String = text,
    full: Boolean = false,
    icon: ImageVector = AtemIcons.Delete,
) {
    val tap = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.buttonSize(full).semantics { contentDescription = spoken }.tapLight(tap),
        interactionSource = tap,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = quietFill, contentColor = AtemColors.Caution),
        contentPadding = PaddingValues(horizontal = AtemSpace.TextEdge),
    ) { ButtonContent(text, icon) }
}

/**
 * Text-Link (Tafel `.rn-link`): 48 dp hoch, unterstrichen, [AtemColors.Text2], `bodyLarge`
 * (Regular). Für leise Wege wie „Beenden“ oder „Alle Übungen“; nie die Hauptaktion. [annotated] ersetzt [text],
 * wo ein Wort kursiv steht („*laṅghana* in der Yoga-Lehre ›“, [italicSanskrit]).
 */
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    annotated: AnnotatedString? = null,
) {
    Box(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            // Licht als Pille ohne Clip: ein Clip schnitte die Enden des Worts an.
            .clickable(interactionSource = null, indication = TapLight.Pill, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = annotated ?: AnnotatedString(text),
            style = MaterialTheme.typography.bodyLarge.copy(textDecoration = TextDecoration.Underline),
            color = AtemColors.Text2,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Icon-Knopf (Tafel `.rn-ib`): 48 dp, Symbol 24 dp in [tint] ([AtemColors.Text2]), kein sichtbarer
 * Kreis; angetippt hellt ein weicher Kreis in Tippflächengröße auf ([TapLight.Soft]). Immer mit Namen ([contentDescription] am Symbol, ICON-02). Mit [enabled] false gesperrt:
 * Symbol [AtemColors.Text3], für TalkBack „deaktiviert“; der Name sagt dann warum (KL-5). Nie mit Ring (Entscheid des
 * Eigentümers 2026-12-05: Plus/Minus und Icon-Knöpfe ohne Rand, wie die Knöpfe des [Stepper]).
 */
@Composable
fun AtemIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AtemColors.Text2,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .clickable(interactionSource = null, indication = TapLight.Soft, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = if (enabled) tint else AtemColors.Text3, modifier = Modifier.size(AtemDimens.IconDefault))
    }
}

/**
 * Hörprobe an und aus (Ton, Gong): ▷ mit dem Namen [listen], solange sie klingt ■ „Anhören beenden“. Ein Platz, ein Knopf –
 * was man startet, beendet man an derselben Stelle (Eigentümer 2026-12-26). Beenden geht immer, auch mit [enabled] false.
 */
@Composable
fun ListenButton(playing: Boolean, listen: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    AtemIconButton(
        icon = if (playing) AtemIcons.Stop else AtemIcons.Play,
        contentDescription = if (playing) stringResource(R.string.v3_listen_stop) else listen,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled || playing,
    )
}

/**
 * Knopf aus Zeichen und Wort (Kopf des Vollbilds: ∿ „Führen“; Eigentümer 2026-12-05: „der Weg von Welle zu Einstellungen
 * erschließt sich mir nicht“ – ein Zeichen allein sagte nicht, wohin es führt): [icon] 24 dp und [word] `bodyMedium` in
 * [AtemColors.Text2] nebeneinander, ohne Fläche und Rand, mindestens 48 × 48 dp. Rolle Knopf; [contentDescription] ist der
 * ganze Name (etwa „Führen mit: Welle, Ton, Stimme“) und ersetzt das sichtbare Wort für TalkBack.
 */
@Composable
fun IconWordButton(
    icon: ImageVector,
    word: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = AtemDimens.MinTouchTarget)
            .widthIn(min = AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { this.contentDescription = contentDescription }
            .padding(horizontal = AtemSpace.Inner),
        horizontalArrangement = Arrangement.spacedBy(AtemSpace.Tight, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.IconDefault)) // dekorativ: der Knopf trägt den Namen
        Text(word, style = MaterialTheme.typography.bodyMedium, color = AtemColors.Text2, modifier = Modifier.clearAndSetSemantics {}) // Abweichung A11Y-02: das Wort sagt der Name des Knopfs
    }
}

/**
 * Knopf „Tut mir gut“ ◉ (Tafel `button.rn-ib[aria-pressed]`): 48 dp, das Zeichen ([TutMirGutMark])
 * gemerkt in Glut, sonst [AtemColors.Text2]. Name „Tut mir gut“, Zustand „gemerkt“/„nicht gemerkt“,
 * Rolle Kontrollkästchen (A11Y-01).
 */
@Composable
fun TutMirGutToggle(
    marked: Boolean,
    onMarkedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = stringResource(if (marked) R.string.v3_marked else R.string.v3_not_marked)
    Box(
        modifier = modifier
            .size(AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .toggleable(value = marked, interactionSource = null, indication = TapLight.Soft, role = Role.Checkbox, onValueChange = onMarkedChange)
            .semantics { stateDescription = state },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            AtemIcons.TutMirGut,
            contentDescription = stringResource(R.string.v3_tut_mir_gut),
            tint = if (marked) AtemColors.Ember else AtemColors.Text2,
            modifier = Modifier.size(AtemDimens.IconDefault),
        )
    }
}

/**
 * Icon-Umschalter (Tafel `button.rn-ib[aria-pressed]`), etwa „Ton“ im Kopf des Ablaufs oder Pause in
 * der Mini-Leiste: 48 dp, [icon] je nach Zustand, an in [onTint]. Name [contentDescription], Zustand
 * „an“/„aus“, Rolle Schalter (A11Y-01). Mit [enabled] false gesperrt wie [AtemIconButton] (Symbol
 * [AtemColors.Text3], „deaktiviert“; den Grund nennt der Name), etwa „Ton der Vorschau“ bei Klang „Aus“.
 */
@Composable
fun AtemIconToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onTint: Color = AtemColors.Text2,
    enabled: Boolean = true,
) {
    val state = stringResource(if (checked) R.string.v3_on else R.string.v3_off)
    val tint = when {
        !enabled -> AtemColors.Text3
        checked -> onTint
        else -> AtemColors.Text2
    }
    Box(
        modifier = modifier
            .size(AtemDimens.MinTouchTarget)
            .clip(CircleShape)
            .toggleable(value = checked, interactionSource = null, indication = TapLight.Soft, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .semantics { stateDescription = state },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(AtemDimens.IconDefault))
    }
}

/** Zustand des Speicherzeichens ([SaveMarkButton]). */
enum class SaveMark {
    /** Noch nicht in „Meins“: ein leiser Knopf. */
    UNSAVED,

    /** In „Meins“: dieselbe leise Anzeige, Diskette in Glut. */
    SAVED,

    /** Nach dem ersten Tipp auf die Anzeige: „Entfernen?“ in Warnfarbe mit Eimer; der zweite Tipp entfernt. */
    ARMED,
}

/**
 * Speicherzeichen „In ‚Meins‘“ (RN-26 `.mt-tun`, später die Diskette des Editors, RN-27): ein leiser Knopf ohne Rand wie
 * [SecondaryButton] mit der Diskette; gespeichert dieselbe Fläche mit der Diskette in Glut (keine Glut-Fläche, die gehört dem
 * Beginnen); bewaffnet ([SaveMark.ARMED]) „Entfernen?“ mit Wort in [AtemColors.Caution] und dem Eimer – erst der zweite Tipp entfernt (F-03, MUSTER-05). [text] ist das Wort des
 * Zustands, [spoken] sein Name (er sagt, was ein Tipp tut). Mindestens 48 dp hoch, eine Pille wie die übrigen Knöpfe.
 */
@Composable
fun SaveMarkButton(
    mark: SaveMark,
    text: String,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = if (mark == SaveMark.ARMED) AtemColors.Caution else AtemColors.Text
    val tap = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = AtemDimens.ButtonHeight).semantics { contentDescription = spoken }.tapLight(tap),
        interactionSource = tap,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = quietFill, contentColor = content),
        contentPadding = PaddingValues(horizontal = AtemSpace.TextEdge),
    ) { ButtonContent(text, if (mark == SaveMark.ARMED) AtemIcons.Delete else AtemIcons.Save, iconTint = if (mark == SaveMark.SAVED) AtemColors.Ember else null) }
}

/**
 * Antipp-Licht der M3-Knöpfe: M3 zeichnet keinen Ripple mehr (`LocalRippleConfiguration` null im [app.atemkraft.ui.theme.v3.AtemraumTheme]),
 * deshalb liegt [TapLight.Pill] über der ganzen Pille – auch über dem Wort, das dabei hell bleibt (Aufhellen).
 */
private fun Modifier.tapLight(source: MutableInteractionSource): Modifier = indication(source, TapLight.Pill)

private fun Modifier.buttonSize(full: Boolean): Modifier = if (full) {
    fillMaxWidth().heightIn(min = AtemDimens.ButtonFullHeight)
} else {
    heightIn(min = AtemDimens.ButtonHeight)
}

/**
 * Symbol und Wort eines Knopfs; [iconTint] färbt nur das Symbol (Diskette in Glut, [SaveMarkButton]), sonst die Farbe des
 * Knopfs. Fett ([bold], `labelLarge`) nur die Hauptaktion, sonst `labelMedium` Regular (Entscheid 2026-12-05).
 */
@Composable
private fun ButtonContent(text: String, icon: ImageVector?, iconTint: Color? = null, bold: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = iconTint ?: LocalContentColor.current, modifier = Modifier.size(AtemDimens.IconInButton)) // dekorativ: das Wort ist der Name
            Spacer(Modifier.width(AtemSpace.Inner))
        }
        Text(text = text, style = if (bold) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}
