package app.atemkraft.ui.components.v3

import androidx.compose.foundation.focusGroup
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusEventModifierNode
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlinx.coroutines.launch

/**
 * Macht einen Bereich unerreichbar für Bedienungshilfen und Tastatur, solange [hidden]: keine
 * Semantik (TalkBack, Voice Access, Switch Access) und kein Fokus per Tab oder D-Pad hinein; einen
 * Fokus, der beim Verbergen darin lag, gibt er ab. Was man sieht und antippen kann, ändert er
 * nicht – das regelt der Aufrufer: Die Schale `AtemraumApp` legt das Vollbild des Ablaufs über die App
 * (A11Y-07, MUSTER-07). Aus 2.11 (`ui/components/HideableSlot.kt`) verhaltensgleich hierher verschoben.
 */
fun Modifier.inertWhen(hidden: Boolean): Modifier = this
    .then(if (hidden) Modifier.clearAndSetSemantics {} else Modifier) // Abweichung A11Y-02: verborgen ist bewusst ohne Semantik und Fokus (unter dem Vollbild, Ruhe-Ansicht)
    .focusProperties { if (hidden) onEnter = { cancelFocusChange() } }
    .then(ReleaseFocusElement(hidden))
    .focusGroup()

/** Gibt einen Fokus ab, der beim Verbergen ([hidden] wird true) im Bereich lag. */
private data class ReleaseFocusElement(val hidden: Boolean) : ModifierNodeElement<ReleaseFocusNode>() {
    override fun create() = ReleaseFocusNode(hidden)

    override fun update(node: ReleaseFocusNode) = node.update(hidden)
}

private class ReleaseFocusNode(private var hidden: Boolean) :
    Modifier.Node(),
    FocusEventModifierNode,
    CompositionLocalConsumerModifierNode {
    private var hasFocus = false

    override fun onFocusEvent(focusState: FocusState) {
        hasFocus = focusState.hasFocus
    }

    fun update(hidden: Boolean) {
        if (hidden && !this.hidden && hasFocus) {
            // Nach dem Anwenden der Änderung, nicht mitten darin.
            coroutineScope.launch { currentValueOf(LocalFocusManager).clearFocus() }
        }
        this.hidden = hidden
    }
}
