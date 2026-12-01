package app.atemkraft.playback

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import app.atemkraft.cue.PhaseWordTexts

/**
 * Texte und Symbole der App, die Benachrichtigung, Erinnerung und Phasenansage brauchen. `R` liegt in
 * :app und wird mit der Oberfläche geteilt; die App reicht die Kennungen hinein (über
 * [PlaybackDependencies] und [ReminderDependencies], docs/spec/v3-migration.md §2 Schritt 6).
 */
class PlaybackResources(
    @param:StringRes val appName: Int,
    @param:DrawableRes val breathIcon: Int,
    @param:DrawableRes val meditationIcon: Int,
    @param:StringRes val sessionNotificationTitle: Int,
    @param:StringRes val meditationNotificationTitle: Int,
    /** Mit Platzhalter für die Restzeit. */
    @param:StringRes val meditationNotificationRemaining: Int,
    @param:StringRes val getReady: Int,
    @param:StringRes val paused: Int,
    /** Mit Platzhaltern für Runde und Rundenzahl. */
    @param:StringRes val round: Int,
    @param:StringRes val actionPause: Int,
    @param:StringRes val actionResume: Int,
    @param:StringRes val actionStop: Int,
    @param:StringRes val sessionChannel: Int,
    @param:StringRes val sessionChannelDescription: Int,
    @param:StringRes val reminderChannel: Int,
    @param:StringRes val reminderChannelDescription: Int,
    @param:StringRes val reminderTitle: Int,
    val phaseWords: PhaseWordTexts,
)
