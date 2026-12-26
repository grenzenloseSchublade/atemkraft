package app.atemkraft.ui

import app.atemkraft.cue.CueEvent
import app.atemkraft.cue.PhaseAudio
import app.atemkraft.data.CueSettings
import app.atemkraft.playback.PreviewSoundOutput

/** Vorschau des Muster-Editors ohne Ton: Tests spielen sonst Töne über Robolectric. */
object SilentPreviewSound : PreviewSoundOutput {
    override fun apply(settings: CueSettings) = Unit

    override fun cue(event: CueEvent, phaseMs: Long?) = Unit

    override fun continuous(phase: PhaseAudio) = Unit

    override fun silence() = Unit

    override fun requestFocus() = Unit

    override fun abandonFocus() = Unit

    override fun release() = Unit
}
