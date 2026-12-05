package app.atemkraft.playback.engine.adapter

import app.atemkraft.data.CheckpointFile
import app.atemkraft.data.CheckpointFileData
import app.atemkraft.data.LogDraftData
import app.atemkraft.data.PhaseData
import app.atemkraft.data.PlanData
import app.atemkraft.data.ResumeData
import app.atemkraft.data.RhythmData
import app.atemkraft.data.RhythmStepData
import app.atemkraft.data.SegmentData
import app.atemkraft.data.SpeechData
import app.atemkraft.domain.BreathLevel
import app.atemkraft.domain.BreathRhythm
import app.atemkraft.domain.BreathSide
import app.atemkraft.domain.BreathStep
import app.atemkraft.domain.BreathingFamily
import app.atemkraft.domain.PhaseDuration
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.RuntimePhase
import app.atemkraft.playback.SpeechCue
import app.atemkraft.playback.engine.Checkpoint
import app.atemkraft.playback.engine.CheckpointPort
import app.atemkraft.playback.engine.LogDraft
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.ResumePoint
import app.atemkraft.playback.engine.Segment
import app.atemkraft.playback.engine.SessionPlan
import app.atemkraft.playback.engine.SilenceGuide
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Zwischenstand des Kerns als Datei (Entscheidung E-9): [CheckpointFile] in `no_backup` (in der App
 * `File(context.noBackupFilesDir, CheckpointFile.FILE_NAME)`), geschrieben und gelesen auf [io]. Bildet Plan und Stand des
 * Kerns auf die gespeicherte Form in `:core:data` ab. Ein Stand, der sich nicht zurückbilden lässt (unbekannter Phasentyp
 * nach einem Update), gilt als fremdes Format: Dann bleiben nur die Einträge zum Nachtragen.
 */
class FileCheckpointPort(file: File, private val io: CoroutineDispatcher = Dispatchers.IO) : CheckpointPort {
    private val store = CheckpointFile(file)

    override suspend fun save(checkpoint: Checkpoint?) = withContext(io) {
        if (checkpoint == null) store.delete() else store.write(checkpoint.toData())
    }

    override suspend fun load(): Checkpoint? = withContext(io) {
        val data = store.read() ?: return@withContext null
        Checkpoint(
            savedAtEpochMs = data.savedAtEpochMs,
            drafts = data.drafts.mapNotNull { it.toDraft() },
            resume = data.resume?.let { runCatching { it.toPoint() }.getOrNull() },
        )
    }
}

private fun Checkpoint.toData() = CheckpointFileData(
    format = CheckpointFile.FORMAT,
    savedAtEpochMs = savedAtEpochMs,
    drafts = drafts.map { it.toData() },
    resume = resume?.toData(),
)

private fun LogDraft.toData(): LogDraftData = when (this) {
    is LogDraft.Append -> LogDraftData(entry = entry)

    // Der Ersatz-Eintrag steht im vorhandenen Feld `entry` (kein neues Feld); mit `addSilenceTo` daneben ist er nur der Ersatz.
    is LogDraft.AddSilence -> LogDraftData(entry = fallback, addSilenceTo = logId, silenceMs = silenceMs)
}

private fun LogDraftData.toDraft(): LogDraft? = when (val to = addSilenceTo) {
    null -> entry?.let { LogDraft.Append(it) }
    else -> LogDraft.AddSilence(to, silenceMs, entry).takeIf { silenceMs > 0L }
}

private fun ResumePoint.toData() = ResumeData(
    plan = PlanData(plan.segments.map { it.toData() }, plan.countdown, plan.origin.name),
    segment = segment,
    phaseIndex = phaseIndex,
    phaseElapsedMs = phaseElapsedMs,
    segmentElapsedMs = segmentElapsedMs,
    activeMs = activeMs,
    unloggedMs = unloggedMs,
    silenceMs = silenceMs,
    speechIndex = speechIndex,
    startedAtEpochMs = startedAtEpochMs,
    logId = logId,
    breathEntry = breathEntry,
    carried = carried.map { it.toData() },
)

private fun ResumeData.toPoint() = ResumePoint(
    plan = SessionPlan(plan.segments.map { it.toSegment() }, plan.countdown, PlanOrigin.valueOf(plan.origin)),
    segment = segment,
    phaseIndex = phaseIndex,
    phaseElapsedMs = phaseElapsedMs,
    segmentElapsedMs = segmentElapsedMs,
    activeMs = activeMs,
    unloggedMs = unloggedMs,
    silenceMs = silenceMs,
    speechIndex = speechIndex,
    startedAtEpochMs = startedAtEpochMs,
    logId = logId,
    breathEntry = breathEntry,
    carried = carried.mapNotNull { it.toDraft() },
)

private fun Segment.toData(): SegmentData = when (this) {
    is Segment.Breath -> SegmentData.Breath(
        exerciseId = exerciseId,
        name = name,
        family = family?.name,
        timeline = timeline.map { it.toData() },
        rounds = rounds,
        activating = activating,
        finishGong = finishGong,
        rhythm = rhythm?.let { r -> RhythmData(r.steps.map { RhythmStepData(it.type.name, it.label, it.millis, it.level.from, it.level.to) }, r.firstPartOnly) },
        caution = caution,
    )

    is Segment.Silence -> SegmentData.Silence(
        durationMs = durationMs,
        startGong = startGong,
        endGong = endGong,
        gongEveryMs = gongEveryMs,
        speech = speech.map { SpeechData(it.atMs, it.text) },
        sleepEnding = sleepEnding,
        guide = guide.name,
    )
}

private fun SegmentData.toSegment(): Segment = when (this) {
    is SegmentData.Breath -> Segment.Breath(
        exerciseId = exerciseId,
        name = name,
        family = family?.let { BreathingFamily.valueOf(it) },
        timeline = timeline.map { it.toPhase() },
        rounds = rounds,
        activating = activating,
        finishGong = finishGong,
        rhythm = rhythm?.let { r -> BreathRhythm(r.steps.map { BreathStep(PhaseType.valueOf(it.type), it.label, it.millis, BreathLevel(it.from, it.to)) }, r.firstPartOnly) },
        caution = caution,
    )

    is SegmentData.Silence -> Segment.Silence(
        durationMs = durationMs,
        startGong = startGong,
        endGong = endGong,
        gongEveryMs = gongEveryMs,
        speech = speech.map { SpeechCue(it.atMs, it.text) },
        sleepEnding = sleepEnding,
        guide = SilenceGuide.valueOf(guide),
    )
}

private fun RuntimePhase.toData() = PhaseData(
    type = type.name,
    durationMs = (duration as? PhaseDuration.Fixed)?.millis,
    open = when (duration) {
        PhaseDuration.OpenEnded -> OPEN_ENDED
        PhaseDuration.UntilUrge -> UNTIL_URGE
        is PhaseDuration.Fixed -> null
    },
    label = label,
    note = note,
    side = side.name,
    roundIndex = roundIndex,
    roundCount = roundCount,
    levelFrom = level?.from,
    levelTo = level?.to,
    circleFrom = circle.from,
    circleTo = circle.to,
)

private fun PhaseData.toPhase() = RuntimePhase(
    type = PhaseType.valueOf(type),
    duration = durationMs?.let { PhaseDuration.Fixed(it) } ?: when (open) {
        OPEN_ENDED -> PhaseDuration.OpenEnded
        UNTIL_URGE -> PhaseDuration.UntilUrge
        else -> error("Phase ohne Dauer")
    },
    label = label,
    note = note,
    side = BreathSide.valueOf(side),
    roundIndex = roundIndex,
    roundCount = roundCount,
    level = levelFrom?.let { from -> levelTo?.let { to -> BreathLevel(from, to) } },
    circle = BreathLevel(circleFrom, circleTo),
)

private const val OPEN_ENDED = "open"
private const val UNTIL_URGE = "urge"
