package app.atemkraft.ui.components.v3

import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.PlatformTextInputSession
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import app.atemkraft.core.designsystem.R
import app.atemkraft.ui.theme.v3.AtemColors
import app.atemkraft.ui.theme.v3.AtemDimens
import app.atemkraft.ui.theme.v3.AtemSpace

/**
 * Suchpille (Tafel `.au-suche`, mit Eingabe `.su-feld`; RN-13, RN-14): leise Fläche ([quietFill]),
 * rund, mindestens [AtemDimens.SearchPillHeight] hoch; vorn die Lupe (22 dp, [AtemColors.Text2],
 * dekorativ), dann das Feld in `bodyLarge`, am Ende ✕ „Eingabe löschen“ als [AtemIconButton] – nur mit
 * Text; ohne hält ein Platzhalter seine Breite, damit nichts springt. Mit Fokus oder Eingabe zeigt ein
 * Rand [AtemColors.Text3], wo getippt wird.
 *
 * Ein Zustand: Der Text lebt allein im gehobenen [state] (`rememberTextFieldState` beim Aufrufer,
 * also `rememberSaveable`), wie im Suchfeld von 2.11. Der Platzhalter bleibt im Baum und wird nur bei
 * leerem Feld gezeichnet; er trägt den Namen des Felds [label] (ohne Angabe [placeholder] selbst, etwa
 * „Suchen: Name, Anlass oder Wort“ zum sichtbaren „Name, Anlass oder Wort“), auch mit Text (A11Y-01);
 * bei großer Schrift bricht er an Wortgrenzen um, die Pille wächst mit. [inputTransformation] läuft
 * nur bei Eingaben, nicht bei `clearText()`; [interactionSource] gibt dem Aufrufer den Fokus,
 * [focusRequester] den Sprung ins Feld. ✕ leert ([onClear]) und gibt dem Feld den Fokus: Der Knopf
 * verschwindet, der Fokus fällt nicht ins Leere (A11Y-07).
 *
 * Datenschutz (SEC-PRIV-06): keine Autokorrektur, und [NoPersonalizedLearning] – die Tastatur lernt und
 * synchronisiert die Wörter nicht. Die Pille speichert nichts. Die IME-Aktion „Suchen“ schließt nur
 * die Tastatur; gefiltert wird schon beim Tippen.
 */
@Composable
fun SearchPill(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String = placeholder,
    interactionSource: MutableInteractionSource? = null,
    focusRequester: FocusRequester? = null,
    inputTransformation: InputTransformation? = null,
    onClear: () -> Unit = { state.clearText() },
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val fieldFocus = focusRequester ?: remember { FocusRequester() }
    val focused by source.collectIsFocusedAsState()
    val empty = state.text.isEmpty()
    val ring = if (focused || !empty) AtemColors.Text3 else Color.Transparent
    val textStyle = MaterialTheme.typography.bodyLarge
    NoPersonalizedLearning {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = AtemDimens.SearchPillHeight)
                .clip(CircleShape)
                .background(quietFill)
                .border(AtemDimens.BorderControl, ring, CircleShape)
                // Lupe mit dem Innenrand der Wahl vom runden Ende ab; ✕ bringt seinen Rand in der 48-dp-Fläche mit.
                .padding(start = AtemSpace.Row, end = AtemSpace.Tight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AtemSpace.Row),
        ) {
            Icon(AtemIcons.Search, contentDescription = null, tint = AtemColors.Text2, modifier = Modifier.size(AtemDimens.SearchIcon)) // dekorativ: der Platzhalter ist der Name
            BasicTextField(
                state = state,
                modifier = Modifier
                    .weight(1f)
                    // Das Feld selbst ist die Tippfläche (A11Y-05), nicht nur die Pille um es herum.
                    .heightIn(min = AtemDimens.MinTouchTarget)
                    .focusRequester(fieldFocus),
                inputTransformation = inputTransformation,
                textStyle = textStyle.copy(color = AtemColors.Text),
                cursorBrush = SolidColor(AtemColors.Text),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Search,
                ),
                onKeyboardAction = KeyboardActionHandler { keyboard?.hide() },
                lineLimits = TextFieldLineLimits.SingleLine,
                interactionSource = source,
                decorator = TextFieldDecorator { inner ->
                    Box(Modifier.heightIn(min = AtemDimens.MinTouchTarget), contentAlignment = Alignment.CenterStart) {
                        // Immer im Baum, gezeichnet nur bei leerem Feld: So bleibt er der Name (nicht per
                        // Alpha – durchsichtige Knoten blendet die Bedienungshilfe aus).
                        Text(
                            text = placeholder,
                            style = textStyle,
                            color = AtemColors.Text3,
                            // Bricht er um (Schrift 1,3 auf 360 dp), hält er Luft zum Rand der Pille (Prüfung 2026-12-05).
                            modifier = Modifier
                                .padding(vertical = AtemSpace.Tight)
                                .drawWithContent { if (empty) drawContent() }
                                .then(if (label != placeholder) Modifier.clearAndSetSemantics { text = AnnotatedString(label) } else Modifier), // Abweichung A11Y-02: der Name des Felds statt des gezeichneten Platzhalters, kein verdeckter Kind-Text
                        )
                        inner()
                    }
                },
            )
            if (!empty) {
                AtemIconButton(
                    AtemIcons.Close,
                    contentDescription = stringResource(R.string.v3_search_clear),
                    onClick = {
                        onClear()
                        fieldFocus.requestFocus()
                    },
                )
            } else {
                Spacer(Modifier.size(AtemDimens.MinTouchTarget))
            }
        }
    }
}

/**
 * Setzt für alle Textfelder in [content] `IME_FLAG_NO_PERSONALIZED_LEARNING`: Die Tastatur merkt sich
 * die Eingaben nicht (Gboard, SwiftKey u. a. halten sich daran). Compose bietet dafür keine
 * `KeyboardOptions`, nur diesen Eingriff in die Eingabe-Sitzung. Themenfrei, deshalb hier für beide
 * Oberflächen: [SearchPill], das Suchfeld und das Namensfeld des Muster-Editors von 2.11 (SEC-PRIV-06).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NoPersonalizedLearning(content: @Composable () -> Unit) {
    InterceptPlatformTextInput(interceptor = NoLearningInterceptor, content = content)
}

@OptIn(ExperimentalComposeUiApi::class)
private object NoLearningInterceptor : PlatformTextInputInterceptor {
    override suspend fun interceptStartInputMethod(
        request: PlatformTextInputMethodRequest,
        nextHandler: PlatformTextInputSession,
    ): Nothing {
        val withoutLearning = object : PlatformTextInputMethodRequest {
            override fun createInputConnection(outAttributes: EditorInfo): InputConnection {
                val connection = request.createInputConnection(outAttributes)
                outAttributes.imeOptions = outAttributes.imeOptions or EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
                return connection
            }
        }
        nextHandler.startInputMethod(withoutLearning)
    }
}
