package app.atemkraft.ui.raum

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atemkraft.data.BuiltInExercises
import app.atemkraft.data.CueSettings
import app.atemkraft.data.ExerciseRepository
import app.atemkraft.data.IntervalOverrides
import app.atemkraft.data.LogbookRepository
import app.atemkraft.data.RaumContent
import app.atemkraft.data.SafetySettings
import app.atemkraft.data.SavedPatternsRepository
import app.atemkraft.data.SettingsRepository
import app.atemkraft.data.lastPracticed
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.Daypart
import app.atemkraft.domain.EvidenceLevel
import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseDemo
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.MeditationConfig
import app.atemkraft.domain.MeditationMode
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.breathRhythm
import app.atemkraft.domain.daypartOf
import app.atemkraft.domain.estimatedTotalSeconds
import app.atemkraft.domain.hasOpenPhases
import app.atemkraft.domain.isRoundBased
import app.atemkraft.domain.plainName
import app.atemkraft.domain.showsFirst
import app.atemkraft.playback.engine.DemoSpeech
import app.atemkraft.playback.engine.EngineState
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.RunNotes
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SessionEngine
import app.atemkraft.playback.engine.SessionPlan
import app.atemkraft.playback.engine.SessionPlanFactory
import app.atemkraft.ui.components.v3.BreathFormStyle
import app.atemkraft.ui.components.v3.breathFormStyleOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Eine Übung, so wie der Raum sie zum Beginnen zeigt: die Form vorn, „Zuletzt“, die Bänder von „Wie
 * ist dir gerade?“ (RN-2) und „Tut mir gut“ (RN-44). [exercise] null ist die Stille ([stillness]).
 * Dauer und Stille danach sind mit der gespeicherten Anpassung gerechnet ([overrides]), genau wie der
 * Plan, den ein Tipp startet ([RaumViewModel.planFor]): Was dasteht, ist, was läuft.
 *
 * @property silenceAfterDefault „Danach in die Stille“, wenn „Anpassen“ für die Übung nichts gewählt hat:
 *   beim Vorschlag am Abend der Inhalt (RN-1), sonst die Einstellung.
 * @property seconds geschätzte Dauer des Atmens; [openEnded]: nur Untergrenze (offenes Halten) bzw. Stille ∞.
 * @property silenceMinutes Stille danach in Minuten, 0 = keine.
 * @property voiced Bei der Stille: Eine Stimme spricht gerade. Ohne sie nennt die Zusammenfassung keine
 *   Anleitung (wie „Stille einrichten“); geplant wird nach der Wahl ([RaumViewModel.planFor]).
 */
@Immutable
data class StartOption(
    val key: String,
    val name: String,
    val exercise: Exercise?,
    val overrides: IntervalOverrides?,
    val silenceAfterDefault: Boolean,
    val seconds: Int,
    val openEnded: Boolean,
    val silenceMinutes: Int,
    val evidence: EvidenceLevel?,
    val rhythm: BreathRhythm?,
    val stillness: MeditationConfig? = null,
    val voiced: Boolean = true,
)

/** Woran die Form im Raum gerade hängt: am Vorschlag, an einer laufenden Übung oder an einer laufenden Stille (RN-22). */
enum class LiveKind { NONE, BREATH, SILENCE }

/**
 * Wohin die Lasche „Unter der Form“ führt, solange etwas läuft (UX-Prüfung 2026-12-02, Befund 8): [exerciseId] die Tafel der
 * laufenden Übung (auch in ihrer Stille danach) mit ihrem Namen [name]; null = eine eingerichtete Stille, dann „Stille
 * einrichten“.
 */
@Immutable
data class LiveUnder(val exerciseId: String?, val name: String)

/**
 * Nachfrage, wenn beim Beginnen noch etwas läuft (RN-22 #konflikt): [running] und [next] sind Namen,
 * leer = die Stille; [loggedMinutes] die Minuten, mit denen die laufende ins Logbuch käme, null = unter
 * 1 min (kein Eintrag, Logbuch-Regel wie 2.11).
 */
@Immutable
data class ConflictAsk(val running: String, val next: String, val loggedMinutes: Int?)

/** Sicherheitsfrage vor einer intensiven Übung (MUSTER-06, RN-17 folgt in Scheibe 3): Name und Hinweise. */
@Immutable
data class SafetyAsk(val name: String, val cautions: List<String>)

/**
 * Einführung „Erst zeigen“ vor dem Atmen (Eigentümer 2026-12-09): [name] der Übung und ihr vorgemachter Atemzug [demo]; [cues] wie
 * „Führen mit“ (der Ton der Einführung folgt ihnen), [voiced]: Die Stimme spricht die Zeilen (Stimme an und vorhanden).
 */
@Immutable
data class DemoAsk(val name: String, val demo: ExerciseDemo, val cues: CueSettings, val voiced: Boolean)

/**
 * Zustand des Raums (RN-1). [suggestion] ist der Vorschlag zur Tageszeit samt [reason]; [last] die
 * zuletzt geübte Übung („Zuletzt“, RN-1 „Schnell wieder“), [marked] die gemerkten („Tut mir gut“);
 * [mood] das gewählte Wort „Wie ist dir gerade?“ mit seinen [moodOptions] (RN-2, offen, solange es
 * gewählt ist); [live] eine laufende Sitzung, mit der die Form atmet (RN-22); [safety] die offene
 * Sicherheitsfrage. [welcome]: Erststart (RN-32), das Band „Neu hier?“ steht, bis „Verstanden“ getippt ist
 * (`welcome_dismissed` wie die Willkommenskarte von 2.11); [welcomeKnown] false, solange der Schlüssel noch nicht gelesen ist
 * (dann stehen weder Gruß noch Vorschlag da, damit beim allerersten Bild nichts springt). [lastGone]: Name eines Musters, das
 * zuletzt geübt und dann gelöscht wurde (RN-42 „Muster fehlt“) – nur, wenn der Raum über „Zuletzt“ (Shortcut oder
 * Erinnerung) geöffnet wurde, bis zum nächsten Beginnen; „Zuletzt“ zeigt dann, was davor geübt wurde. [markedOpen]: das Blatt
 * „Tut mir gut“ ist offen. Wort und Blatt bleiben gewählt, während eine Tafel daraus darüber liegt (der Rückweg zeigt sie wieder,
 * UX-Prüfung 2026-12-02, Befund 9); erst Beginnen oder Schließen nimmt sie weg. [liveUnder]: wohin die Lasche führt, solange
 * etwas läuft (null bei einem Probelauf aus dem Editor: dann gibt es keine Tafel und keine Lasche). [practiced]: Das Logbuch hat
 * einen Eintrag, gleich welcher Art (Übung, Stille, Muster des Tages) – dann fallen „Tippen, um zu beginnen“ und der Grund weg
 * (Raum Variante b), abgeleitet ohne eigenes Feld. [moodOpen]: das Blatt „Wie ist dir gerade?“ ist offen, auch noch ohne Wort
 * (die Wörter stehen im Blatt, Entscheid 2026-12-05); [underOpen]: das Blatt „Unter der Form“ (Lasche) ist offen. Beide nur im
 * Speicher, wie [markedOpen]. [demo]: die Einführung „Erst zeigen“ steht über allem (vor dem ersten Mal von selbst, sonst über „Erst
 * zeigen“ auf der Tafel), nur im Speicher.
 */
@Immutable
data class RaumUiState(
    val daypart: Daypart = Daypart.EVENING,
    val suggestion: StartOption? = null,
    val reason: String = "",
    val last: StartOption? = null,
    val marked: List<StartOption> = emptyList(),
    val mood: MoodBefore? = null,
    val moodOptions: List<StartOption> = emptyList(),
    val live: LiveKind = LiveKind.NONE,
    val safety: SafetyAsk? = null,
    val conflict: ConflictAsk? = null,
    val formStyle: BreathFormStyle = BreathFormStyle.EMBER_WAVE,
    val welcome: Boolean = false,
    val welcomeKnown: Boolean = true,
    val lastGone: String? = null,
    val markedOpen: Boolean = false,
    val liveUnder: LiveUnder? = null,
    val practiced: Boolean = false,
    val moodOpen: Boolean = false,
    val underOpen: Boolean = false,
    val demo: DemoAsk? = null,
)

/**
 * ViewModel des Raums (adr-nachtrag §3 `RaumViewModel`): Gruß und Vorschlag nach Tageszeit, „Zuletzt“,
 * „Tut mir gut“, die Wörter und ihre Vorschläge; ein Tipp baut den [SessionPlan] mit der Plan-Fabrik
 * und startet ihn im Kern ([RunNotes.start]). Die Tageszeit liest es aus [hourNow] (Ortszeit des
 * Geräts, kein Standort) und speichert nichts davon.
 *
 * Gesammelt wird ab Erzeugung ([SharingStarted.Eagerly]): Beim Öffnen springt nichts, und ein Tipp
 * baut den Plan sofort aus dem letzten Stand – ein Tipp, und die Übung beginnt (K1).
 *
 * Eine Stille baut die Plan-Fabrik mit „Vorher atmen“ (die Resonanz-Atmung, `ExerciseIds.BREATH_BEFORE`)
 * und mit den Sätzen ihrer Wahl; ob sie klingen, entscheidet der Lauf. [checkSpeech] bindet die
 * Sprachausgabe des Geräts an, sobald die gespeicherte Stille eine Anleitung will (wie 2.11 beim Öffnen
 * des Tabs); [speechAvailable] sagt dem Band „Stille“, ob es die Anleitung nennen darf.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RaumViewModel(
    private val settings: SettingsRepository,
    logbook: LogbookRepository,
    patterns: SavedPatternsRepository,
    private val exercises: ExerciseRepository,
    private val engine: SessionEngine,
    private val notes: RunNotes,
    private val hourNow: () -> Int,
    private val speechAvailable: StateFlow<Boolean> = MutableStateFlow(true),
    checkSpeech: () -> Unit = {},
    private val demoSpeech: DemoSpeech = DemoSpeech.NONE,
) : ViewModel() {

    private val daypart = MutableStateFlow(daypartOf(hourNow()))
    private val mood = MutableStateFlow<MoodBefore?>(null)
    private val markedOpen = MutableStateFlow(false)
    private val moodOpen = MutableStateFlow(false)
    private val underOpen = MutableStateFlow(false)
    private val pending = MutableStateFlow<Pending?>(null)
    private val conflict = MutableStateFlow<Pending?>(null)

    /** Die offene Einführung „Erst zeigen“ und was nach „Mitatmen“ beginnt. */
    private val demo = MutableStateFlow<Pending?>(null)

    /** Von außen gewählte Übung als Form (Shortcut „Resonanz-Atmung“, navigation §6); null = Vorschlag nach Tageszeit. */
    private val featured = MutableStateFlow<String?>(null)

    /** „Verstanden“ getippt: Das Band geht sofort, auch bevor der Speicher den Schlüssel zurückmeldet. */
    private val welcomeClosed = MutableStateFlow(false)

    private val cues: StateFlow<CueSettings> = settings.cueSettings.stateIn(viewModelScope, SharingStarted.Eagerly, CueSettings())
    private val stillness: StateFlow<MeditationConfig> = settings.meditationSettings.stateIn(viewModelScope, SharingStarted.Eagerly, MeditationConfig())
    private val silenceAfter: StateFlow<Boolean> = settings.sessionDisplay.map { it.silenceAfter }.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    private val safetySettings: StateFlow<SafetySettings> = settings.safetySettings.stateIn(viewModelScope, SharingStarted.Eagerly, SafetySettings())

    /**
     * Erststart (RN-32): offen, solange `welcome_dismissed` fehlt; null, bis der Schlüssel gelesen ist – dann zeigt der Raum
     * weder Gruß noch Vorschlag, statt beim ersten Bild den Vorschlag der Tageszeit und ein paar Bilder später den Erststart.
     */
    private val welcomeOpen: StateFlow<Boolean?> = combine(settings.welcomeDismissed, welcomeClosed) { dismissed, closed -> !dismissed && !closed }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Der Raum kam über „Zuletzt“ (Shortcut oder Erinnerung): Dann erklärt RN-42, wenn das Muster fehlt; bis zum nächsten Beginnen. */
    private val lastAsked = MutableStateFlow(false)

    /** Die zuletzt geübte Übung (ohne gelöschte Muster: dann die davor, RN-42). */
    private val lastExercise: Flow<Exercise?> = combine(logbook.entries, patterns.patterns, ::lastPracticed).distinctUntilChanged()

    /**
     * Über „Zuletzt“ geöffnet (Shortcut, Erinnerung): Die zuletzt geübte Übung steht als Form im Raum, ein Tipp beginnt sie
     * (UX-Prüfung 2026-12-02, Befund 7; ohne Zutun beginnt nichts, E-4) – bis zum nächsten Beginnen.
     */
    private val lastAsForm: Flow<Exercise?> = combine(lastAsked, lastExercise) { asked, exercise -> exercise.takeIf { asked } }.distinctUntilChanged()

    private val suggestion: Flow<StartOption?> = combine(daypart, featured, welcomeOpen, lastAsForm) { part, id, welcome, lastForm ->
        Suggest(part, id, welcome, lastForm)
    }.flatMapLatest { (part, id, known, lastForm) ->
        if (known == null) return@flatMapLatest flowOf(null)
        val welcome: Boolean = known
        val content = RaumContent.suggestionFor(part)
        val chosen = id?.let { featuredId -> BuiltInExercises.all.firstOrNull { it.id == featuredId } } ?: lastForm
        // Erststart: die Resonanz-Atmung mit kurzer Dauer wie die Willkommenskarte von 2.11, nicht gespeichert.
        val first = if (chosen == null && welcome) BuiltInExercises.all.firstOrNull { it.id == WELCOME_EXERCISE_ID } else null
        val exercise = chosen ?: first ?: BuiltInExercises.all.firstOrNull { it.id == content.exerciseId }
        // Die Stille danach gilt nur für den Vorschlag der Tageszeit selbst (am Abend die Resonanz-Atmung).
        val forceSilence = chosen == null && content.silenceAfter && exercise?.id == content.exerciseId
        when {
            exercise == null -> flowOf(null)
            first != null -> options(listOf(exercise), forceSilence = forceSilence, minutes = WELCOME_MINUTES).map { it.firstOrNull() }
            else -> options(listOf(exercise), forceSilence = forceSilence).map { it.firstOrNull() }
        }
    }

    /** RN-42 „Muster fehlt“: der neueste Eintrag ist ein Muster, das es nicht mehr gibt. */
    private val lastGone: Flow<String?> = combine(logbook.entries, patterns.patterns) { entries, saved ->
        entries.firstOrNull()?.takeIf { entry ->
            val savedId = ExerciseIds.savedIdOf(entry.exerciseId)
            savedId != null && entry.exerciseId != ExerciseIds.DAILY && entry.exerciseId != ExerciseIds.DRAFT && saved.none { it.id == savedId }
        }?.exerciseName
    }.distinctUntilChanged()

    /** Minuten, mit denen die laufende Übung jetzt ins Logbuch käme (für die Nachfrage, die offen stehen kann). */
    private val liveMinutes: Flow<Long> = engine.state.map { s -> ((s as? EngineState.Active)?.activeMs ?: 0L) / MINUTE_MS }.distinctUntilChanged()

    /**
     * Kennungen aller Übungen im Logbuch: Eine Übung mit Einführung, die hier fehlt, zeigt vor dem Atmen erst einen Atemzug
     * ([showsFirst]). Null, solange das Logbuch noch nicht gelesen ist – dann kommt sie nicht (lieber einmal zu wenig als ungefragt).
     */
    private val practicedIds: StateFlow<Set<String>?> = logbook.entries.map { entries -> entries.mapTo(HashSet()) { it.exerciseId } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Schon einmal geübt (irgendein Eintrag im Logbuch, auch nur Stille oder das Muster des Tages): Raum Variante b. */
    private val practiced: Flow<Boolean> = logbook.entries.map { it.isNotEmpty() }.distinctUntilChanged()

    private val last: Flow<StartOption?> = lastExercise
        .flatMapLatest { exercise -> if (exercise == null) flowOf(null) else options(listOf(exercise)).map { it.firstOrNull() } }

    private val marked: Flow<List<StartOption>> = combine(settings.markedExercises, patterns.patterns) { ids, saved ->
        exercises.favorites(ids, saved) to (ExerciseIds.MEDITATION in ids)
    }.distinctUntilChanged().flatMapLatest { (list, withStillness) ->
        options(list).let { breath -> if (withStillness) combine(breath, stillness, speechAvailable) { b, s, v -> b + stillnessOption(s, v) } else breath }
    }

    // Nur sanfte Vorschläge (SI-08): RaumContent filtert ab Werk, hier fällt zusätzlich weg, was erst die gespeicherte Anpassung
    // intensiv macht (Box oder 4-7-8 mit 20 s Halten).
    private val moodOptions: Flow<List<StartOption>> = mood.flatMapLatest { m ->
        if (m == null) {
            flowOf(emptyList())
        } else {
            options(RaumContent.moodFor(m).exerciseIds.mapNotNull { id -> BuiltInExercises.all.firstOrNull { it.id == id } })
                .map { list -> list.filterNot { it.started?.caution == true } }
        }
    }

    private val live: Flow<Pair<LiveKind, LiveUnder?>> = engine.state.map { s ->
        when (s) {
            is EngineState.Preparing -> (LiveKind.BREATH.takeIf { s.plan.segments.firstOrNull() is Segment.Breath } ?: LiveKind.SILENCE) to underOf(s.plan)
            is EngineState.Active -> (if (s.current is Segment.Silence) LiveKind.SILENCE else LiveKind.BREATH) to underOf(s.plan)
            else -> LiveKind.NONE to null
        }
    }.distinctUntilChanged()

    /**
     * Beginnt ohne Gruß und Vorschlag ([RaumUiState.welcomeKnown] false), bis der Schlüssel „Neu hier?“ gelesen ist
     * (v3-einstellungen: beim ersten Bild springt nichts); so lange hält die App das Startfenster (UX-Prüfung 2026-12-02, Befund 9).
     */
    val state: StateFlow<RaumUiState> = combine(
        combine(daypart, suggestion, last, marked, practiced) { part, offer, recent, list, any -> Front(part, offer, recent, list, any) },
        combine(mood, moodOptions, markedOpen, moodOpen, underOpen) { m, list, open, words, under -> Layers(m, list, open, words, under) },
        live,
        combine(pending, conflict, liveMinutes, combine(featured, lastAsForm) { id, lastForm -> id != null || lastForm != null }, demo) { ask, clash, minutes, outside, shown ->
            Asks(ask, clash, minutes, outside, shown)
        },
        combine(settings.breathFormName, welcomeOpen, lastGone, lastAsked) { form, welcome, gone, asked -> Triple(form, welcome, gone?.takeIf { asked }) },
    ) { front, layers, (liveKind, under), asks, (form, welcome, gone) ->
        RaumUiState(
            daypart = front.daypart,
            suggestion = front.suggestion,
            // Von außen gewählt oder beim Erststart eine andere Übung als die der Tageszeit: kein Grund (der passte nicht).
            reason = RaumContent.suggestionFor(front.daypart).takeIf { !asks.featured && it.exerciseId == front.suggestion?.key }?.reason.orEmpty(),
            last = front.last,
            marked = front.marked,
            mood = layers.mood,
            moodOptions = layers.moodOptions,
            markedOpen = layers.markedOpen,
            moodOpen = layers.moodOpen,
            underOpen = layers.underOpen,
            live = liveKind,
            liveUnder = under,
            safety = asks.safety?.option?.started?.let { SafetyAsk(it.name, it.cautions) },
            conflict = asks.conflict?.let { conflictOf(it, asks.liveMinutes) },
            formStyle = breathFormStyleOf(form),
            welcome = welcome == true,
            welcomeKnown = welcome != null,
            // Nur mit „Zuletzt“: Der Satz sagt, dass dort jetzt die Übung davor steht (sonst fehlt die Zeile).
            lastGone = gone?.takeIf { front.last != null },
            practiced = front.practiced,
            demo = asks.demo?.let(::demoAskOf),
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, RaumUiState(daypart = daypart.value, welcomeKnown = false))

    init {
        viewModelScope.launch { if (settings.meditationSettings.first().speech) checkSpeech() }
    }

    /**
     * Shortcut „Zuletzt“ oder Erinnerung (beide `OPEN_LAST`): Die zuletzt geübte Übung steht als Form im Raum (ein Tipp beginnt
     * sie, nichts beginnt von selbst, E-4). Fehlt das zuletzt geübte Muster, sagt der Raum es einmal (RN-42 „Statt leerer Seite
     * der Raum“) und zeigt die Übung davor – beides bis zum nächsten Beginnen, nicht dauerhaft bei jedem Besuch.
     */
    fun openedForLast() {
        // Der zuletzt gewählte Einstieg gilt: Eine vorher gewählte Form (Shortcut Resonanz) weicht der zuletzt geübten Übung.
        featured.value = null
        lastAsked.value = true
    }

    /** Beim Zurückkommen in die App: Die Tageszeit kann sich geändert haben. */
    fun refreshDaypart() {
        daypart.value = daypartOf(hourNow())
    }

    /**
     * Shortcut „Resonanz-Atmung“ (navigation §6): Die Übung steht als Form im Raum, ein Tipp beginnt. Bis
     * zum nächsten Beginnen; danach gilt wieder der Vorschlag nach Tageszeit.
     */
    fun feature(exerciseId: String) {
        featured.value = exerciseId
    }

    /** „Verstanden“ im Band „Neu hier?“ (RN-32): Es kommt nicht wieder (Schlüssel von 2.11, kein neuer Wert). */
    fun dismissWelcome() {
        welcomeClosed.value = true
        viewModelScope.launch { settings.dismissWelcome() }
    }

    /** „Wie ist dir gerade?“ im Raum: das Blatt mit den vier Wörtern (RN-2), noch ohne Wort. */
    fun openMood() {
        moodOpen.value = true
    }

    /** Ein Wort „Wie ist dir gerade?“ wählen (das Blatt zeigt seine Vorschläge); dasselbe Wort noch einmal nimmt es zurück. */
    fun chooseMood(choice: MoodBefore) {
        moodOpen.value = true
        mood.value = if (mood.value == choice) null else choice
    }

    /** RN-2 schließen, ohne zu beginnen: Das Wort gilt nicht mehr. */
    fun closeMood() {
        mood.value = null
        moodOpen.value = false
    }

    /** Lasche „Unter der Form“: das Blatt mit „Was hier passiert“, „Zuletzt“, „Tut mir gut“ und „Lieber nur Stille“. */
    fun openUnder() {
        underOpen.value = true
    }

    /** Das Blatt „Unter der Form“ schließen. */
    fun closeUnder() {
        underOpen.value = false
    }

    /** „Tut mir gut“ öffnen (RN-44); es bleibt offen, während eine Tafel daraus darüber liegt. */
    fun openMarked() {
        markedOpen.value = true
    }

    /** „Tut mir gut“ schließen, ohne zu beginnen. */
    fun closeMarked() {
        markedOpen.value = false
    }

    /**
     * Beginnen: eine intensive Übung fragt erst (MUSTER-06, je Übung und Inhalt wie 2.11), sonst startet
     * der Plan sofort. [before] ist das Wort aus RN-2, wenn von dort begonnen; RN-2 schließt dann.
     */
    fun start(option: StartOption, before: MoodBefore? = null) = start(option, before, show = false)

    /** Wie [start]; mit [show] zeigt die Einführung „Erst zeigen“ auch, wenn die Übung schon im Logbuch steht (Tafel). */
    private fun start(option: StartOption, before: MoodBefore?, show: Boolean) {
        mood.value = null
        moodOpen.value = false
        underOpen.value = false
        markedOpen.value = false
        featured.value = null
        lastAsked.value = false
        // RN-22 #konflikt: Läuft noch etwas, fragt Beginnen erst nach; nichts startet von selbst.
        if (running(engine.state.value)) {
            conflict.value = Pending(option, before, show)
            return
        }
        startChecked(option, before, show)
    }

    /** Ein Beginnen aus [startExercise], das noch die gespeicherte Anpassung liest. */
    private var startingExercise: Job? = null

    /**
     * ▶ an einer Übung außerhalb des Raums („Alle Übungen“, RN-13; eingebaut oder eigenes Muster, `muster-7`):
     * mit ihrer gespeicherten Anpassung wie jedes Beginnen im Raum – intensiv erst die Sicherheitsfrage, läuft
     * noch etwas, die Nachfrage. Die Fragen stehen in der Schale über jeder Seite (`RaumQuestions`). Eine
     * unbekannte Id (gelöschtes Muster) beginnt nichts.
     */
    fun startExercise(exerciseId: String) {
        val exercise = exercises.byId(exerciseId)?.takeIf { it.guided } ?: return
        // Ein zweiter Tipp, solange die Anpassung noch gelesen wird, beginnt nichts doppelt und fragt nicht nach.
        if (startingExercise?.isActive == true) return
        startingExercise = viewModelScope.launch {
            val overrides = settings.exerciseIntervals(exercise.id).first()
            start(breathOption(exercise, overrides, silenceAfter.value, stillness.value))
        }
    }

    /**
     * Beginnen von der Tafel (RN-3): genau die Übung, die die Tafel zeigt ([exercise]), mit genau ihrer Anpassung
     * ([overrides], null = keine), ohne beides erneut zu lesen – ein Tipp direkt nach einer Änderung, nach
     * „Vorherige Fassung wiederherstellen“ oder auf der Tafel einer eben angelegten Kopie startet, was dasteht (ARC-5,
     * wie 2.11 `DetailDestination`). Sonst wie [startExercise]: intensiv erst die Sicherheitsfrage, läuft noch etwas,
     * die Nachfrage; eine Gewohnheit beginnt nichts.
     */
    fun startExercise(exercise: Exercise, overrides: IntervalOverrides?) {
        if (!exercise.guided) return
        start(breathOption(exercise, overrides, silenceAfter.value, stillness.value))
    }

    /**
     * „Erst zeigen“ auf der Tafel: die Einführung jederzeit, auch wenn die Übung schon im Logbuch steht. Sie ist der Anfang des
     * Beginnens („Mitatmen“ atmet gleich los) und fragt deshalb wie jedes Beginnen vorher: läuft noch etwas, die Nachfrage, intensiv
     * die Sicherheitsfrage. Ohne Einführung tut es nichts.
     */
    fun showDemo(exercise: Exercise, overrides: IntervalOverrides?) {
        if (!exercise.guided || exercise.demo == null) return
        start(breathOption(exercise, overrides, silenceAfter.value, stillness.value), before = null, show = true)
    }

    /** „Mitatmen“ (auch „Überspringen“): Die Einführung geht, die Übung beginnt mit dem Countdown. */
    fun breatheAfterDemo() {
        val shown = demo.value ?: return
        demo.value = null
        demoSpeech.close()
        notes.start(engine, planFor(shown.option), shown.mood)
    }

    /** ✕ oder Zurück in der Einführung: Sie geht, nichts beginnt (was vorher lief, bleibt pausiert). */
    fun closeDemo() {
        if (demo.value == null) return
        demo.value = null
        demoSpeech.close()
    }

    /** Eine Zeile der Einführung mit der Stimme (nur, wenn [DemoAsk.voiced]); false = nicht gesprochen. */
    fun sayDemoLine(text: String): Boolean = demo.value != null && demoSpeech.say(text)

    /** Nachfrage bestätigt: Die laufende endet nach der Logbuch-Regel, die neue beginnt (ggf. nach der Sicherheitsfrage). */
    fun confirmConflict() {
        val ask = conflict.value ?: return
        conflict.value = null
        startChecked(ask.option, ask.mood, ask.show)
    }

    /** „Weiter mit …“ oder „Abbrechen“: Beide bleiben, wie sie sind. */
    fun dismissConflict() {
        conflict.value = null
    }

    private fun startChecked(option: StartOption, before: MoodBefore?, show: Boolean) {
        // Eingestuft, wie sie startet (SI-06): Box oder Muster des Tages mit langem Halten fragt wie ein intensives eigenes Muster.
        val exercise = option.started
        if (exercise != null && safetySettings.value.requiresConfirm(exercise)) {
            pending.value = Pending(option, before, show)
            return
        }
        begin(option, before, show)
    }

    /**
     * Nach allen Fragen: Eine Übung mit Einführung, die noch nicht im Logbuch steht (oder [show], „Erst zeigen“), zeigt erst einen
     * Atemzug (Eigentümer 2026-12-09); die Sicherheitsfrage kam schon davor, „Mitatmen“ fragt nichts mehr. Lief noch etwas (die
     * Nachfrage ist bestätigt), steht es still, solange die Einführung zeigt – es klingt nicht hinein; „Mitatmen“ ersetzt es nach der
     * Logbuch-Regel, ✕ lässt es pausiert. Sonst beginnt der Plan sofort.
     */
    private fun begin(option: StartOption, before: MoodBefore?, show: Boolean) {
        val exercise = option.exercise
        val first = exercise != null && practicedIds.value?.let(exercise::showsFirst) == true
        if (exercise?.demo != null && (show || first)) {
            if (running(engine.state.value)) engine.pause()
            if (cues.value.speakPhases) demoSpeech.open()
            demo.value = Pending(option, before, show)
            return
        }
        notes.start(engine, planFor(option), before)
    }

    private fun demoAskOf(shown: Pending): DemoAsk? = shown.option.exercise?.demo?.let { steps ->
        DemoAsk(shown.option.name, steps, cues.value, voiced = cues.value.speakPhases && speechAvailable.value)
    }

    /**
     * „Stille beginnen“ aus „Stille einrichten“ (RN-23) mit der eben gewählten [config]: Sie bleibt fürs
     * nächste Mal (gespeichert wie im Meditations-Tab von 2.11, auch wenn die Nachfrage danach abbricht),
     * dann wie jedes Beginnen, also mit Nachfrage, wenn noch etwas läuft (RN-25 #konflikt). Gespeichert wird
     * hier und nicht auf der Seite: Sie ist beim Beginnen schon geschlossen.
     */
    fun startStillness(config: MeditationConfig) {
        viewModelScope.launch { settings.setMeditationConfig(config) }
        start(stillnessOption(config))
    }

    /** Sicherheitsfrage bestätigt: merken (je Übung und Inhalt) und beginnen. */
    fun confirmSafety() {
        val ask = pending.value ?: return
        pending.value = null
        ask.option.started?.let { exercise -> viewModelScope.launch { settings.acknowledgeSafety(SafetySettings.keyOf(exercise)) } }
        begin(ask.option, ask.mood, ask.show)
    }

    fun dismissSafety() {
        pending.value = null
    }

    /** Der Plan zu [option], aus demselben Stand wie die Anzeige; eine Stille samt „Vorher atmen“. */
    fun planFor(option: StartOption): SessionPlan {
        val exercise = option.exercise ?: return SessionPlanFactory.stillness(
            config = option.stillness ?: stillness.value,
            before = BuiltInExercises.all.firstOrNull { it.id == ExerciseIds.BREATH_BEFORE },
            cues = cues.value,
        )
        return SessionPlanFactory.breath(exercise, option.overrides, cues.value, option.silenceAfterDefault, stillness.value)
    }

    /**
     * Übungen mit ihrer gespeicherten Anpassung; [forceSilence] beim Vorschlag am Abend. [minutes]: Dauer nur für diesen
     * Vorschlag (Erststart), über die gespeicherte Anpassung gelegt und nicht gespeichert; Übungen nach Runden behalten ihre.
     */
    private fun options(list: List<Exercise>, forceSilence: Boolean = false, minutes: Int? = null): Flow<List<StartOption>> {
        if (list.isEmpty()) return flowOf(emptyList())
        val perExercise = list.map { exercise ->
            settings.exerciseIntervals(exercise.id).map { stored ->
                exercise to if (minutes == null || exercise.isRoundBased) stored else (stored ?: IntervalOverrides()).copy(duration = minutes)
            }
        }
        return combine(combine(perExercise) { it.toList() }, silenceAfter, stillness) { pairs, setting, still ->
            pairs.map { (exercise, overrides) -> breathOption(exercise, overrides, forceSilence || setting, still) }
        }
    }

    private fun breathOption(exercise: Exercise, overrides: IntervalOverrides?, silenceDefault: Boolean, still: MeditationConfig): StartOption {
        val adjusted = SessionPlanFactory.adjusted(exercise, overrides)
        return StartOption(
            key = exercise.id,
            // Ohne das Original in Klammern wie im Ablauf (E6: deutsche Namen vorn); die Tafel nennt den ganzen Namen.
            name = plainName(exercise.name, exercise.id),
            exercise = exercise,
            overrides = overrides,
            silenceAfterDefault = silenceDefault,
            seconds = adjusted.estimatedTotalSeconds(),
            openEnded = adjusted.hasOpenPhases,
            silenceMinutes = SessionPlanFactory.silenceAfterMinutes(adjusted, overrides, silenceDefault, still),
            evidence = exercise.evidence,
            rhythm = adjusted.breathRhythm(),
        )
    }

    private fun stillnessOption(config: MeditationConfig, voiced: Boolean = speechAvailable.value): StartOption = StartOption(
        key = ExerciseIds.MEDITATION,
        name = "",
        exercise = null,
        overrides = null,
        silenceAfterDefault = false,
        seconds = SessionPlanFactory.stillnessMinutes(config) * SECONDS_PER_MINUTE,
        openEnded = config.mode == MeditationMode.FREE,
        silenceMinutes = 0,
        evidence = null,
        rhythm = null,
        stillness = config,
        voiced = voiced,
    )

    override fun onCleared() {
        demoSpeech.close()
    }

    private fun running(s: EngineState): Boolean = s is EngineState.Preparing || s is EngineState.Active

    private fun conflictOf(ask: Pending, minutes: Long): ConflictAsk {
        val s = engine.state.value
        val runningName = when (s) {
            is EngineState.Preparing -> (s.plan.segments.firstOrNull() as? Segment.Breath)?.name.orEmpty()
            is EngineState.Active -> (s.current as? Segment.Breath)?.name.orEmpty()
            else -> ""
        }
        return ConflictAsk(
            running = runningName,
            next = ask.option.exercise?.name.orEmpty(),
            loggedMinutes = minutes.toInt().takeIf { it >= 1 },
        )
    }

    private data class Front(val daypart: Daypart, val suggestion: StartOption?, val last: StartOption?, val marked: List<StartOption>, val practiced: Boolean)

    /** Was die Form zeigt: Tageszeit, von außen gewählte Übung, Erststart (null = noch nicht gelesen), „Zuletzt“ als Form. */
    private data class Suggest(val daypart: Daypart, val featured: String?, val welcome: Boolean?, val lastForm: Exercise?)

    /** Die Blätter des Raums: das Wort samt Vorschlägen und ob „Tut mir gut“ offen ist. */
    private data class Layers(val mood: MoodBefore?, val moodOptions: List<StartOption>, val markedOpen: Boolean, val moodOpen: Boolean, val underOpen: Boolean)

    /** Ein Beginnen, das noch wartet; [show]: über „Erst zeigen“ (die Einführung kommt auch nach dem ersten Mal). */
    private data class Pending(val option: StartOption, val mood: MoodBefore?, val show: Boolean = false)

    /** Die Übung so, wie [StartOption] sie startet – mit ihrer Anpassung und danach eingestuft (SI-06); null bei der Stille. */
    private val StartOption.started: Exercise? get() = exercise?.let { SessionPlanFactory.adjusted(it, overrides) }

    /** Offene Fragen und was sie brauchen: Sicherheitsfrage, Nachfrage samt laufender Minuten, ob die Form von außen gewählt ist (Shortcut, „Zuletzt“). */
    private data class Asks(val safety: Pending?, val conflict: Pending?, val liveMinutes: Long, val featured: Boolean, val demo: Pending?)

    /**
     * Wohin die Lasche während des Laufs [plan] führt: eine eingerichtete Stille zu „Stille einrichten“, eine Übung (auch in ihrer
     * Stille danach) zu ihrer Tafel; ein Probelauf aus dem Editor hat keine Tafel (null).
     */
    private fun underOf(plan: SessionPlan): LiveUnder? {
        if (plan.origin == PlanOrigin.STILLNESS) return LiveUnder(exerciseId = null, name = "")
        val breath = plan.segments.firstOrNull() as? Segment.Breath ?: return null
        return LiveUnder(breath.exerciseId, breath.name).takeIf { breath.exerciseId != ExerciseIds.DRAFT }
    }

    private companion object {
        const val SECONDS_PER_MINUTE = 60
        const val MINUTE_MS = 60_000L

        /** Erststart wie die Willkommenskarte von 2.11: Resonanz-Atmung, 3 min. */
        const val WELCOME_EXERCISE_ID = "resonanz"
        const val WELCOME_MINUTES = 3
    }
}
