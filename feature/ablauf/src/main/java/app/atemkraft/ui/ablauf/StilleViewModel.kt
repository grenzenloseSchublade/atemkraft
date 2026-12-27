package app.atemkraft.ui.ablauf

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.CueSettings
import app.atemkraft.data.SettingsRepository
import app.atemkraft.domain.BREATH_BEFORE_MAX_MINUTES
import app.atemkraft.domain.GONG_INTERVAL_DEFAULT_MINUTES
import app.atemkraft.domain.MEDITATION_MAX_MINUTES
import app.atemkraft.domain.MEDITATION_MIN_MINUTES
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.ToneVolume
import app.atemkraft.playback.GongSound
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Gong der Stille (RN-24): aus, Start und Ende, regelmäßig (dazu Start und Ende). */
enum class StilleGong { OFF, START_END, INTERVAL }

/** Anleitung der Stille (RN-24): aus, kurze Sätze (in 2.11 „Stille“), Body-Scan. */
enum class StilleGuide { OFF, SENTENCES, BODY_SCAN }

/** Welche Schicht über „Stille einrichten“ liegt: keine, „Klang & Stimme“ (RN-24) oder „Ton und Welle“ (RN-50 #stille). */
enum class StilleSheet { NONE, SOUND, TONE }

/**
 * Zustand von „Stille einrichten“ (RN-23) und „Klang & Stimme“ (RN-24): [config] ist der Entwurf (die
 * gespeicherte Wahl, bis „Stille beginnen“ sie speichert), [gongIntervalMin] der Abstand des
 * regelmäßigen Gongs (sofort gespeichert, wie 2.11), [speechAvailable] ob eine Stimme spricht und
 * [voiceName] die installierte gewählte Stimme (null = keine, dann die Sprachausgabe des Geräts, falls
 * es eine hat). [volume] und [gongLong] aus „Ton und Welle“; [busy]: Ein Lauf ist da, Vorhören bleibt
 * still. [loaded]: Die gespeicherte Wahl ist gelesen – erst dann beginnt „Stille beginnen“.
 *
 * Die Abhängigkeiten (KL-5) stehen als Eigenschaften: Ohne Stimme gilt die Anleitung „aus“, kurze Sätze
 * und Body-Scan sind gesperrt; ohne Gong ist „Mit Gong“ gesperrt; bei „∞ offen“ „Zum Einschlafen“.
 */
@Immutable
data class StilleUiState(
    val config: MeditationConfig = MeditationConfig(),
    val gongIntervalMin: Int = GONG_INTERVAL_DEFAULT_MINUTES,
    val speechAvailable: Boolean = false,
    val voiceName: String? = null,
    val volume: ToneVolume = ToneVolume.MEDIUM,
    val gongLong: Boolean = true,
    val busy: Boolean = false,
    val gongPlaying: Boolean = false,
    val form: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
    val loaded: Boolean = false,
) {
    /** „∞ offen“: ohne Ende, die Zeit zählt hoch. */
    val open: Boolean get() = config.mode == MeditationMode.FREE

    val gong: StilleGong
        get() = when {
            config.gongEveryMin != null -> StilleGong.INTERVAL
            config.startEndGong -> StilleGong.START_END
            else -> StilleGong.OFF
        }

    /** Die Anleitung, wie sie läuft: ohne Stimme „aus“ (RN-24 #ohne), die gespeicherte Wahl bleibt. */
    val guide: StilleGuide
        get() = when {
            !config.speech || !speechAvailable -> StilleGuide.OFF
            config.bodyScan -> StilleGuide.BODY_SCAN
            else -> StilleGuide.SENTENCES
        }

    /** „Ende: Mit Gong“ geht nur mit Gong. */
    val endGongAllowed: Boolean get() = gong != StilleGong.OFF

    /** „Zum Einschlafen“ nicht bei „∞ offen“ (RN-24, wie die Plan-Fabrik). */
    val sleepAllowed: Boolean get() = !open

    /** Das Ende, wie es gilt: true „Zum Einschlafen“, false „Mit Gong“, null keins von beiden (ohne Gong, nicht zum Einschlafen). */
    val sleepEnding: Boolean?
        get() = when {
            sleepAllowed && config.sleepEnding -> true
            endGongAllowed -> false
            else -> null
        }

    /** Die Wahl, wie „Stille beginnen“ sie speichert und startet: regelmäßig mit dem eingestellten Abstand. */
    val chosen: MeditationConfig get() = config.copy(gongEveryMin = config.gongEveryMin?.let { gongIntervalMin })

    /** Was gerade gilt, für die Zusammenfassung: Anleitung nur mit Stimme. */
    val effective: MeditationConfig get() = chosen.copy(speech = guide != StilleGuide.OFF)
}

/**
 * ViewModel von „Stille einrichten“ (RN-23) mit „Klang & Stimme“ (RN-24) und „Ton und Welle“ der Stille
 * (RN-50 #stille). Der Entwurf kommt einmal aus der gespeicherten Wahl (`meditationSettings`, dieselben
 * Schlüssel wie der Meditations-Tab von 2.11) und übersteht Drehen; gespeichert wird er erst beim
 * Beginnen – das tut der Raum, der die Stille startet ([chosen] → `RaumViewModel.startStillness`), damit
 * Speichern nicht am Ende dieser Seite hängt. Gong-Abstand, Lautstärke und Nachhall sind Einstellungen
 * und gelten sofort (wie 2.11 und RN-50). Kein neuer Schlüssel.
 *
 * Der Entwurf steht auch in [saved] (`SavedStateHandle`, in Tests null): Er übersteht so das Ende des Prozesses im
 * Hintergrund, etwa auf dem Weg zu „Stimme laden ›“ (wie `rememberSaveable` im Meditations-Tab von 2.11).
 *
 * [checkSpeech] bindet beim Öffnen die Sprachausgabe des Geräts an, damit [StilleUiState.speechAvailable]
 * stimmt (wie 2.11); [gong] spielt den Gong mit Lautstärke und Nachhall, nie während eines Laufs;
 * [tick] ist die Raste des Lineals (Haptik wie der Zeitring von 2.11).
 */
class StilleViewModel(
    private val settings: SettingsRepository,
    speechAvailable: Flow<Boolean> = flowOf(false),
    voiceName: Flow<String?> = flowOf(null),
    busy: Flow<Boolean> = flowOf(false),
    checkSpeech: () -> Unit = {},
    private val gong: GongSound = GongSound.None,
    private val tick: (Boolean) -> Unit = {},
    private val saved: SavedStateHandle? = null,
) : ViewModel() {

    private val draft = MutableStateFlow(saved?.get<IntArray>(DRAFT_KEY)?.let(::draftOf))

    val state: StateFlow<StilleUiState> = combine(
        draft,
        settings.gongIntervalMin,
        combine(speechAvailable, voiceName, gong.playing, ::Triple),
        settings.cueSettings,
        combine(busy, settings.breathFormName) { running, form -> running to form },
    ) { config, interval, (speech, name, ringing), cues: CueSettings, (running, form) ->
        StilleUiState(
            config = config ?: MeditationConfig(),
            gongIntervalMin = interval,
            speechAvailable = speech,
            voiceName = name,
            volume = cues.volume,
            gongLong = cues.gongLong,
            busy = running,
            gongPlaying = ringing,
            form = breathFormStyleOf(form),
            loaded = config != null,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, StilleUiState())

    init {
        checkSpeech()
        if (draft.value == null) viewModelScope.launch { keep(settings.meditationSettings.first()) }
    }

    fun setMinutes(minutes: Int) = edit { copy(minutes = minutes.coerceIn(MEDITATION_MIN_MINUTES, MEDITATION_MAX_MINUTES)) }

    fun setOpen(open: Boolean) = edit { copy(mode = if (open) MeditationMode.FREE else MeditationMode.TIMED) }

    /** Gong wie 2.11: regelmäßig heißt auch Start und Ende; der Abstand kommt beim Beginnen dazu ([StilleUiState.chosen]). */
    fun setGong(gong: StilleGong) = edit {
        copy(startEndGong = gong != StilleGong.OFF, gongEveryMin = state.value.gongIntervalMin.takeIf { gong == StilleGong.INTERVAL })
    }

    fun setInterval(minutes: Int) {
        viewModelScope.launch { settings.setGongIntervalMin(minutes) }
    }

    fun setGuide(guide: StilleGuide) = edit { copy(speech = guide != StilleGuide.OFF, bodyScan = guide == StilleGuide.BODY_SCAN) }

    fun setBreathBefore(minutes: Int) = edit { copy(breathBeforeMinutes = minutes.coerceIn(0, BREATH_BEFORE_MAX_MINUTES)) }

    fun setSleepEnding(sleep: Boolean) = edit { copy(sleepEnding = sleep) }

    fun setVolume(volume: ToneVolume) {
        gong.stop()
        viewModelScope.launch { settings.setToneVolume(volume) }
    }

    fun setGongLong(long: Boolean) {
        gong.stop()
        viewModelScope.launch { settings.setGongLong(long) }
    }

    /** „Gong anhören“ mit Lautstärke und Nachhall; still, solange ein Lauf da ist. Klingt er schon, endet er. */
    fun previewGong() {
        val s = state.value
        when {
            gong.playing.value -> gong.stop()
            !s.busy -> gong.play(s.volume, s.gongLong)
        }
    }

    /** Blatt oder Seite verlassen: Die Hörprobe endet. */
    fun stopPreview() = gong.stop()

    override fun onCleared() = gong.stop()

    /** Raste des Lineals: kurzer Impuls, kräftiger an einer beschrifteten Marke. */
    fun snap(major: Boolean) = tick(major)

    /** Die Wahl zum Beginnen; null, solange die gespeicherte Wahl noch nicht gelesen ist (sonst überschriebe der Standard sie). */
    fun chosen(): MeditationConfig? = draft.value?.let { state.value.copy(config = it).chosen }

    private fun edit(change: MeditationConfig.() -> MeditationConfig) {
        draft.value?.change()?.let(::keep)
    }

    private fun keep(config: MeditationConfig) {
        draft.value = config
        saved?.set(DRAFT_KEY, draftArray(config))
    }

    private companion object {
        const val DRAFT_KEY = "stille_draft"
    }
}

/** Entwurf als Zahlen für den `SavedStateHandle` (kein neuer gespeicherter Schlüssel: nur der Zustand dieser Seite). */
private fun draftArray(c: MeditationConfig): IntArray = intArrayOf(
    c.mode.ordinal,
    c.minutes,
    if (c.startEndGong) 1 else 0,
    c.gongEveryMin ?: NO_INTERVAL,
    if (c.speech) 1 else 0,
    c.breathBeforeMinutes,
    if (c.bodyScan) 1 else 0,
    if (c.sleepEnding) 1 else 0,
)

private fun draftOf(a: IntArray): MeditationConfig? {
    if (a.size != DRAFT_FIELDS) return null
    return MeditationConfig(
        mode = MeditationMode.entries.getOrNull(a[0]) ?: return null,
        minutes = a[1],
        startEndGong = a[2] == 1,
        gongEveryMin = a[3].takeIf { it != NO_INTERVAL },
        speech = a[4] == 1,
        breathBeforeMinutes = a[5],
        bodyScan = a[6] == 1,
        sleepEnding = a[7] == 1,
    )
}

private const val NO_INTERVAL = -1
private const val DRAFT_FIELDS = 8
