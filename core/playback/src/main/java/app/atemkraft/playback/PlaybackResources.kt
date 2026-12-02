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
    /** Texte der Benachrichtigung des Ablauf-Kerns (nur Vorschau v3); null in einer App ohne Kern. */
    val engineTexts: EngineNotificationTexts? = null,
)

/**
 * Benachrichtigung des Ablauf-Kerns nach RN-39: ohne Übungsnamen, ein Wort für den Zustand, darunter die
 * Restzeit; beim Tonverlust der Wortlaut aus RN-43. Kanal, Symbole und Knöpfe wie in [PlaybackResources].
 */
class EngineNotificationTexts(
    @param:StringRes val breathRunning: Int,
    @param:StringRes val breathPaused: Int,
    @param:StringRes val breathWaiting: Int,
    @param:StringRes val waitingBody: Int,
    @param:StringRes val silenceRunning: Int,
    @param:StringRes val silencePaused: Int,
    /** Mit Platzhalter für die Minuten. */
    @param:StringRes val minutesLeft: Int,
    /** Offene Stille (∞): seit Beginn, mit Platzhalter für die Minuten; [underMinuteSince] in der ersten Minute. */
    @param:StringRes val minutesSince: Int,
    @param:StringRes val underMinuteSince: Int,
    @param:StringRes val soundPaused: Int,
    @param:StringRes val gongMuted: Int,
    @param:StringRes val lossCall: Int,
    @param:StringRes val lossOtherApp: Int,
    @param:StringRes val lossUnplugged: Int,
)
