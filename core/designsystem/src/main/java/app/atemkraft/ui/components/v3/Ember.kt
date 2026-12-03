package app.atemkraft.ui.components.v3

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics

/**
 * Merker der vollen Glut-Fläche (E-11, Entscheidung 2026-12-02): Glut gefüllt ist allein die Hauptaktion eines Bildes –
 * [PrimaryButton] (und mit ihm [PlateStartButton]) und „Weiter“ in der Pause ([FlowTile] mit `primary`). Gewählt sieht
 * überall gleich aus (Fläche `Surface2`, Rand in Glut), nie Glut gefüllt. Das Gate `EINE-GLUT` des Screenshot-Tests
 * zählt den Merker je Bild und Fenster (höchstens einer); die Stilregel `ember-fill` hält Glut als Fläche außerhalb
 * dieser Bausteine fern. Für TalkBack unsichtbar.
 */
val EmberFill = SemanticsPropertyKey<Unit>("EmberFill")

/** Setzt den Merker [EmberFill]; nur in den Bausteinen der Hauptaktion. */
internal fun Modifier.emberFill(): Modifier = semantics { set(EmberFill, Unit) }
