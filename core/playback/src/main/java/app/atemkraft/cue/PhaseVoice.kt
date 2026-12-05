package app.atemkraft.cue

import android.content.Context
import androidx.annotation.StringRes
import app.atemkraft.cue.tts.VoiceModelManager
import app.atemkraft.domain.BRIEF_PHASE_MS
import app.atemkraft.domain.PhaseType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

/**
 * Sprachansage der Phasen in der Atemübung („ein“, „halten“, „aus“): ein dritter Kanal neben Ton
 * und Vibration, damit die Übung auch mit geschlossenen Augen und ohne Vibration führt. Dieselbe
 * Stimme spricht auch die Sätze der Stille (Ablauf-Kern, B6): die gewählte neuronale Stimme
 * ([PiperSpeechGuide], offline nach dem Download), sonst das System-TTS ([SpeechGuide]); Netz braucht
 * nur der Download per Tap.
 *
 * Die einzige Instanz der neuronalen Stimme in der App (im `EngineAudioAdapter` des Kerns); das
 * Modell der Stimme lädt nur, solange ein Lauf mit Ansage läuft ([prepare]), und wird danach
 * freigegeben ([release]). Jede Ansage verdrängt die vorige ([say]): Eine verspätete Ansage (Modell
 * lädt noch) darf nie in die nächste Phase hineinsprechen.
 */
class PhaseVoice(context: Context, private val voiceModelManager: VoiceModelManager, private val words: PhaseWordTexts) {
    private val appContext = context.applicationContext
    private val piper = PiperSpeechGuide(context, voiceModelManager)
    private val system = SpeechGuide(context)

    /** Neuronale Stimme installiert (dann sie, sonst System-TTS). */
    private val piperReady: StateFlow<Boolean> = piper.available

    /** Spricht überhaupt eine Stimme? Ohne Stimme bleibt es beim Wechselton. */
    val available: Boolean get() = piper.available.value || system.available.value

    /**
     * Wie [available], beobachtbar: Spricht eine Stimme (installierte neuronale Stimme oder Sprachausgabe
     * des Geräts)? Die Sprachausgabe meldet sich erst nach [checkSpeech] bzw. [prepare].
     */
    val availability: Flow<Boolean> = combine(piper.available, system.available) { p, s -> p || s }

    /** Sprachausgabe des Geräts anbinden, damit [availability] stimmt – ohne ein Sprachmodell zu laden (wie 2.11). */
    fun checkSpeech() = system.ensureInit()

    /** Die gewählte Stimme ist installiert, ihr Modell lädt aber noch (nach [prepare]); bis dahin führt der Ton. */
    val loading: Boolean get() = piper.available.value && !piper.loaded.value

    /** Ändert sich, sobald die gewählte Stimme installiert ist oder ihr Modell geladen bzw. freigegeben wird. */
    val changes: Flow<Unit> = combine(piper.available, piper.loaded) { _, _ -> }

    /** Die in den Einstellungen gewählte Stimme (null = System-TTS). */
    fun setActiveVoice(voiceId: String?) = piper.setActiveVoice(voiceId)

    /** Ist [voiceId] gerade die gewählte Stimme (Stand der Engine, nicht ein evtl. verzögerter Wert der Oberfläche)? */
    fun isActiveVoice(voiceId: String): Boolean = piper.isDesired(voiceId)

    /**
     * Stimme entfernen: erst die Engine sicher freigeben (falls diese Stimme geladen ist), DANN die Dateien
     * löschen – nacheinander auf dem seriellen Thread der Engine, damit keine laufende Synthese auf gelöschte
     * Dateien zugreift. Bricht auch einen laufenden Download ab (wie [VoiceModelManager.delete]).
     */
    fun deleteVoice(voiceId: String) = piper.releaseVoiceThen(voiceId) { voiceModelManager.delete(voiceId) }

    /**
     * Vor der Übung (ab dem Countdown): System-TTS anbinden und das Modell der Stimme laden (idempotent); die fünf Phasenwörter
     * spricht die Stimme dabei einmal vorab, damit sie später taktgenau kommen (Befund 8).
     */
    fun prepare() {
        system.ensureInit()
        piper.warm(PhaseWord.entries.map { appContext.getString(words.of(it)) })
        piper.ensureInit()
    }

    /** Ansage für eine Phase; verdrängt eine noch laufende oder wartende. */
    fun say(word: PhaseWord) {
        stop()
        val text = appContext.getString(words.of(word))
        if (piperReady.value) piper.speak(text) else system.speak(text)
    }

    /**
     * Ein Satz der Stille mit derselben Stimme (Ablauf-Kern, B6: eine Stimme je Plan über den Übergang
     * Atmen → Stille). Anders als [say] verdrängt er nichts; die Sätze sind vorab mit Abstand geplant.
     */
    fun sayText(text: String) {
        if (piperReady.value) piper.speak(text) else system.speak(text)
    }

    /** Laufende Ansage abbrechen (Pause, Ende vor dem Gong, Stummschalten). */
    fun stop() {
        piper.stop()
        system.stop()
    }

    /** Nach der Übung: Modell freigeben, die Wahl der Stimme bleibt. */
    fun release() = piper.unload()
}

/**
 * Die Texte der Ansage als Ressourcen der App: `R` liegt in :app (geteilt mit der Oberfläche), die App
 * reicht die Kennungen hinein (docs/spec/v3-migration.md §2 Schritt 6).
 */
class PhaseWordTexts(
    @param:StringRes private val inhale: Int,
    @param:StringRes private val inhaleMore: Int,
    @param:StringRes private val exhale: Int,
    @param:StringRes private val hold: Int,
    @param:StringRes private val rest: Int,
) {
    /** Text zum Wort [word]. */
    @StringRes
    fun of(word: PhaseWord): Int = when (word) {
        PhaseWord.INHALE -> inhale
        PhaseWord.INHALE_MORE -> inhaleMore
        PhaseWord.EXHALE -> exhale
        PhaseWord.HOLD -> hold
        PhaseWord.REST -> rest
    }
}

/** Was die Stimme zu Beginn einer Phase sagt; den Text liefert [PhaseWordTexts]. */
enum class PhaseWord {
    INHALE,
    INHALE_MORE,
    EXHALE,
    HOLD,
    REST,
    ;

    companion object {
        /**
         * Kürzeste Phase mit Ansage: Ein Wort braucht samt Anlauf der Stimme gut eine halbe bis eine
         * Sekunde; kürzere Phasen (Feueratmung, Seufzer-Nachatmen) würden sich stauen und hinter
         * dem Atem herlaufen. Sie behalten ihren Wechselton. Damit liegen zwei Ansagen nie enger als
         * 1,5 s beieinander (Eigentümer 2026-12-05: beim Seufzer nur „ein“ und „aus“, „noch ein“ erst
         * ab 1,5 s Nachatmen wie bei Cyclic Sighing) – dieselbe Grenze wie die Teilphase der Mitte
         * ([BRIEF_PHASE_MS]).
         */
        const val MIN_SPOKEN_MS = BRIEF_PHASE_MS

        /**
         * Wort zum Beginn einer Phase, oder `null` (keine Ansage): zu kurz, oder ein Fortsetzen
         * mitten in der Phase ([elapsedMs] > 0) – angesagt wird nur ein echter Beginn. Offene Phasen
         * (Halten bis zum Atemimpuls) werden immer angesagt.
         */
        fun at(type: PhaseType, durationMs: Long, open: Boolean, elapsedMs: Long): PhaseWord? {
            if (!open && (elapsedMs > 0L || durationMs < MIN_SPOKEN_MS)) return null
            return when (type) {
                PhaseType.INHALE -> INHALE
                PhaseType.INHALE_TOP_UP -> INHALE_MORE
                PhaseType.EXHALE -> EXHALE
                PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY -> HOLD
                PhaseType.REST -> REST
            }
        }
    }
}
