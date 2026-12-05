package app.atemkraft.ui.ablauf

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.atemkraft.domain.DOT_SEPARATOR
import app.atemkraft.domain.MoodBefore
import app.atemkraft.domain.PhaseType
import app.atemkraft.domain.formatClock
import app.atemkraft.domain.minutesRounded
import app.atemkraft.feature.ablauf.R
import app.atemkraft.playback.engine.EndReason
import app.atemkraft.playback.engine.Next
import app.atemkraft.playback.engine.PlanOrigin
import app.atemkraft.playback.engine.Position
import app.atemkraft.playback.engine.SoundLoss
import app.atemkraft.playback.engine.UndoKind
import app.atemkraft.playback.engine.adapter.SoundLossNotice
import app.atemkraft.ui.components.v3.AtemIcons
import app.atemkraft.ui.components.v3.GuidancePart

/**
 * Titel im Kopf: die Übung, „Stille nach …“ (feste Stille nach einer Übung, KL-3) oder „Stille · 20 min“
 * bzw. „Stille · offen“ – auch in der eingerichteten Stille nach „Vorher atmen“ (RN-4, RN-45a, RN-25).
 */
@Composable
internal fun flowTitle(state: AblaufUiState): String = when {
    state.stage == Stage.SILENCE && state.afterBreath && !state.ownStillness -> stringResource(R.string.ablauf_silence_after, state.name)
    state.silenceOnly || (state.stage == Stage.SILENCE && state.ownStillness) -> stillnessTitle(state)
    else -> state.name
}

/** „Stille · 20 min“ bzw. „Stille · offen“ (RN-25, RN-5b). */
@Composable
internal fun stillnessTitle(state: AblaufUiState): String = state.silenceMinutes?.let { stringResource(R.string.ablauf_silence_minutes, it) } ?: stringResource(R.string.ablauf_silence_open)

/** Name in der Mini-Leiste (RN-25 #4): in der eingerichteten Stille nur „Stille“, sonst wie im Kopf. */
@Composable
internal fun miniTitle(state: AblaufUiState): String = if (state.silenceOnly || (state.stage == Stage.SILENCE && state.ownStillness)) stringResource(R.string.ablauf_silence) else flowTitle(state)

/** Das Phasenwort wie auf der Tafel: klein und kurz („ein“, „halten“, „aus“). */
@Composable
internal fun phaseWord(type: PhaseType?): String = when (type) {
    PhaseType.INHALE -> stringResource(R.string.ablauf_in)
    PhaseType.EXHALE -> stringResource(R.string.ablauf_out)
    PhaseType.HOLD_FULL, PhaseType.HOLD_EMPTY -> stringResource(R.string.ablauf_hold)
    PhaseType.INHALE_TOP_UP -> stringResource(R.string.ablauf_top_up)
    PhaseType.REST -> stringResource(R.string.ablauf_rest)
    null -> ""
}

/** Das große Wort beim Atmen ([PhaseWording]): eigener Name der Phase, ihr Wort oder in schneller Folge „im Takt“. */
@Composable
internal fun breathWord(wording: PhaseWording): String = if (wording.beat) stringResource(R.string.ablauf_beat) else wording.label ?: phaseWord(wording.type)

/** Die leise Ergänzung einer Teilphase unter dem stehenden Wort: „… und noch etwas nach“ beim Nachatmen, sonst „… halten“ usw. */
@Composable
internal fun additionWord(type: PhaseType): String = if (type == PhaseType.INHALE_TOP_UP) stringResource(R.string.ablauf_top_up_more) else stringResource(R.string.ablauf_brief_then, phaseWord(type))

/** Was in der ersten Sitzung führt (ON-2): nur, was wirklich klingt oder vibriert. */
@Composable
internal fun firstLeadText(g: Guidance): String = stringResource(
    when {
        g.tone && g.haptics -> R.string.ablauf_first_lead_both
        g.tone -> R.string.ablauf_first_lead_tone
        else -> R.string.ablauf_first_lead_vibration
    },
)

/** „Erst ein, durch die Nase“ im Countdown. */
@Composable
internal fun firstHint(state: AblaufUiState): String? {
    val word = state.phase?.let { phaseWord(it) } ?: return null
    val note = state.note
    return if (note.isNullOrBlank()) stringResource(R.string.ablauf_first, word) else stringResource(R.string.ablauf_first_note, word, note)
}

/**
 * Statuszeile der Führung in der Stille (nur Anzeige): Gong · Stimme – nur, was wirklich klingt. Beim Atmen stehen dort die
 * Wort-Schalter „Welle · Ton · Stimme“ (G6).
 */
@Composable
internal fun guidanceParts(state: AblaufUiState): List<GuidancePart> {
    val g = state.guidance
    return listOfNotNull(
        when {
            g.gongEveryMin != null -> GuidancePart(AtemIcons.Tone, stringResource(R.string.ablauf_guide_gong_every, g.gongEveryMin))
            g.gongEnds -> GuidancePart(AtemIcons.Tone, stringResource(R.string.ablauf_guide_gong_ends))
            g.gongStartOnly -> GuidancePart(AtemIcons.Tone, stringResource(R.string.ablauf_guide_gong_start))
            else -> GuidancePart(AtemIcons.Tone, stringResource(R.string.ablauf_guide_no_gong))
        },
        if (g.voice) GuidancePart(AtemIcons.Voice, stringResource(R.string.ablauf_guide_voice)) else GuidancePart(AtemIcons.VoiceOff, stringResource(R.string.ablauf_guide_voice_off)),
    )
}

/** Pause: „4:10 von 10:00 min“ (RN-45c). */
@Composable
internal fun pausedTime(state: AblaufUiState): String {
    val planned = state.plannedMs
    return if (planned != null) {
        stringResource(R.string.ablauf_paused_time, formatClock(state.elapsedMs), formatClock(planned))
    } else {
        stringResource(R.string.ablauf_paused_time_open, formatClock(state.elapsedMs))
    }
}

/** Pause gesprochen (A11Y-06): „4 Minuten 10 Sekunden von 10 Minuten“. */
@Composable
internal fun pausedTimeSpoken(state: AblaufUiState): String {
    val planned = state.plannedMs
    val elapsed = spokenDuration(state.elapsedMs)
    return if (planned != null) stringResource(R.string.ablauf_paused_time_spoken, elapsed, spokenDuration(planned)) else elapsed
}

/** Eine Dauer zum Sprechen (A11Y-06): „3 Minuten 12 Sekunden“, „45 Sekunden“, „10 Minuten“. */
@Composable
internal fun spokenDuration(ms: Long): String {
    val total = ms / MILLIS
    val minutes = (total / SECONDS_PER_MINUTE).toInt()
    val seconds = (total % SECONDS_PER_MINUTE).toInt()
    val minutePart = if (minutes > 0) pluralStringResource(R.plurals.ablauf_minutes_spoken, minutes, minutes) else null
    val secondPart = if (seconds > 0 || minutes == 0) pluralStringResource(R.plurals.ablauf_seconds_spoken, seconds, seconds) else null
    return listOfNotNull(minutePart, secondPart).joinToString(" ")
}

/** „als Nächstes: aus“ bzw. „danach Stille“ und „danach nachspüren“. */
@Composable
internal fun nextWord(next: Next?): String? = when (next) {
    is Next.Phase -> phaseWord(next.phase.type)
    is Next.Silence -> stringResource(R.string.ablauf_silence)
    is Next.Breath -> next.name
    Next.End -> stringResource(R.string.ablauf_where_next_end)
    null -> null
}

/**
 * „Wo bin ich?“ als Zeile: Runde, Restzeit in Laien-Minuten („noch gut 1 min“, RN-19 #1), was als
 * Nächstes kommt (Stille: Zeit bis zum Ende). In der eingerichteten Stille ([sinceMs] = Zeit der Stille
 * beim Fragen, RN-25 „Sagt die Zeit seit Beginn“): „seit 7 min still · noch 13 min“, offen nur „seit …“.
 */
@Composable
internal fun whereLines(position: Position, sinceMs: Long? = null): Pair<String, String?> {
    val ms = position.remainingMs
    val minutes = (ms / MINUTE).toInt()
    val left = when {
        ms < MINUTE -> stringResource(R.string.ablauf_where_left_under)
        ms % MINUTE < ABOUT_MS -> stringResource(R.string.ablauf_where_left, minutes)
        else -> stringResource(R.string.ablauf_where_left_about, minutes)
    }
    if (position.inSilence && sinceMs != null) {
        val since = if (sinceMs < MINUTE) stringResource(R.string.ablauf_where_since_under) else stringResource(R.string.ablauf_where_since, (sinceMs / MINUTE).toInt())
        return if (position.segmentOpen) since to null else since + DOT_SEPARATOR + left to stringResource(R.string.ablauf_where_next_end)
    }
    val head = if (position.inSilence || position.roundCount <= 1) {
        left
    } else {
        stringResource(R.string.ablauf_where_round, position.round, position.roundCount) + " · " + left
    }
    val next = when (val n = position.next) {
        Next.End -> stringResource(R.string.ablauf_where_next_end)
        else -> nextWord(n)?.let { stringResource(R.string.ablauf_where_next, it) }
    }
    return head to next
}

/** Kopf von „Wo bin ich?“ zum Sprechen: „Runde 2 von 4, noch gut 1 Minute“ (Stimme und TalkBack, A11Y-06). */
@Composable
internal fun whereSpoken(position: Position, sinceMs: Long? = null): String {
    val ms = position.remainingMs
    val minutes = (ms / MINUTE).toInt()
    val left = when {
        ms < MINUTE -> stringResource(R.string.ablauf_where_left_under_spoken)
        ms % MINUTE < ABOUT_MS -> pluralStringResource(R.plurals.ablauf_where_left_spoken, minutes, minutes)
        else -> pluralStringResource(R.plurals.ablauf_where_left_about_spoken, minutes, minutes)
    }
    if (position.inSilence && sinceMs != null) {
        val sinceMinutes = (sinceMs / MINUTE).toInt()
        val since = if (sinceMs < MINUTE) {
            stringResource(R.string.ablauf_where_since_under_spoken)
        } else {
            pluralStringResource(R.plurals.ablauf_where_since_spoken_time, sinceMinutes, sinceMinutes)
        }
        return if (position.segmentOpen) since else "$since, $left"
    }
    if (position.inSilence || position.roundCount <= 1) return left
    return stringResource(R.string.ablauf_where_round_spoken, stringResource(R.string.ablauf_where_round, position.round, position.roundCount), left)
}

/**
 * Was die Mini-Leiste bei einem Wechsel ansagt und der Raum als Statuszeile zeigt (RN-22 #1 und #4,
 * RN-25 #4): verkleinert beim Atmen bzw. in der Stille, zu Ende mit oder ohne Eintrag; sonst nichts.
 */
@Composable
fun flowStatusLine(state: AblaufUiState): String? = when (state.stage) {
    Stage.BREATH, Stage.COUNTDOWN -> stringResource(R.string.ablauf_status_minimized)

    Stage.SILENCE -> stringResource(R.string.ablauf_status_minimized_silence)

    Stage.ENDED -> {
        val name = if (state.silenceOnly) stringResource(R.string.ablauf_silence) else state.name
        stringResource(if (state.end?.logged == true) R.string.ablauf_status_ended_logged else R.string.ablauf_status_ended, name)
    }

    Stage.HIDDEN -> null
}

/** Status am Ende (RN-5, RN-21, RN-45b): was zu Ende ging, aus den Zeiten im Logbuch. */
@Composable
internal fun endStatus(state: AblaufUiState): String {
    val end = state.end ?: return ""
    if (end.pending) return ""
    val breath = end.breathMs
    val silence = end.silenceMs
    val planned = end.plannedBreathMs
    return when {
        // Stille früher beendet (RN-5b): „Nach 7 von 20 min beendet“; offen endet sie immer so, dann „Zu Ende · … Stille“.
        end.reason == EndReason.USER && state.silenceOnly && state.silenceMinutes != null ->
            stringResource(R.string.ablauf_end_early, minutesRounded((silence / MILLIS).toInt()), state.silenceMinutes)

        // Eingerichtete Stille mit „Vorher atmen“, in der Stille früher beendet: nur die Minuten der Stille zählen.
        end.reason == EndReason.USER && state.origin == PlanOrigin.STILLNESS && silence > 0L && state.silenceMinutes != null ->
            stringResource(R.string.ablauf_end_early_silence, minutesRounded((silence / MILLIS).toInt()), state.silenceMinutes)

        end.reason == EndReason.USER && !state.silenceOnly && silence == 0L && planned != null ->
            stringResource(R.string.ablauf_end_early, minutesRounded((breath / MILLIS).toInt()), minutesRounded((planned / MILLIS).toInt()))

        end.reason == EndReason.USER && !state.silenceOnly && silence == 0L ->
            stringResource(R.string.ablauf_end_early_open, minutesRounded((breath / MILLIS).toInt()))

        state.silenceOnly -> stringResource(R.string.ablauf_end_silence, minutesRounded((silence / MILLIS).toInt()))

        silence > 0L -> stringResource(R.string.ablauf_end_breath_silence, minutesRounded((breath / MILLIS).toInt()), minutesRounded((silence / MILLIS).toInt()))

        breath < MINUTE -> stringResource(R.string.ablauf_end_under_minute)

        else -> stringResource(R.string.ablauf_end_minutes, minutesRounded((breath / MILLIS).toInt()))
    }
}

@Composable
internal fun moodWord(mood: MoodBefore): String = stringResource(
    when (mood) {
        MoodBefore.TENSE -> R.string.ablauf_mood_tense
        MoodBefore.EXHAUSTED -> R.string.ablauf_mood_exhausted
        MoodBefore.SCATTERED -> R.string.ablauf_mood_scattered
        MoodBefore.NOT_ARRIVED -> R.string.ablauf_mood_not_arrived
    },
)

/** Was die Live-Region zu einer Ansage sagt. */
@Composable
internal fun announcementText(announcement: Announcement, state: AblaufUiState): String = when {
    announcement.text != null -> announcement.text
    announcement.soundLoss != null -> soundLossTexts(announcement.soundLoss).let { (title, text) -> stringResource(R.string.ablauf_lost_spoken, title, text) }
    announcement.afterglow -> stringResource(R.string.ablauf_afterglow_spoken)
    announcement.undo != null -> undoSpoken(announcement.undo, announcement.undoSeconds)
    announcement.paused && (state.interrupted || state.pausedForCall) -> stringResource(R.string.ablauf_interrupted_spoken, interruptedText(state))
    announcement.paused -> stringResource(R.string.ablauf_paused)
    announcement.stage == Stage.COUNTDOWN -> stringResource(R.string.ablauf_get_ready)
    announcement.stage == Stage.BREATH && announcement.beat -> stringResource(R.string.ablauf_beat)
    announcement.stage == Stage.BREATH -> announcement.label ?: phaseWord(announcement.phase)
    announcement.stage == Stage.SILENCE -> stringResource(R.string.ablauf_silence)
    announcement.stage == Stage.ENDED -> endStatus(state)
    else -> ""
}

/** Rückweg (Entscheidung 2026-12-02): „Stille. Noch 10 Sekunden kannst du zurück zum Atmen.“ bzw. nach „Von vorne“ zur vorigen Stelle. */
@Composable
private fun undoSpoken(kind: UndoKind, seconds: Int): String {
    val time = pluralStringResource(R.plurals.ablauf_seconds_spoken, seconds, seconds)
    return when (kind) {
        UndoKind.TO_SILENCE -> stringResource(R.string.ablauf_undo_silence_spoken, time)
        UndoKind.RESTART -> stringResource(R.string.ablauf_undo_restart_spoken, time)
    }
}

/**
 * Warum pausiert ist, als Satz unter „Pausiert“, beim Atmen bzw. in der Stille: nach einem Prozesstod wieder angeboten (E-9) oder
 * von einem Telefonat angehalten (Vorschlag E3).
 */
@Composable
internal fun interruptedText(state: AblaufUiState): String {
    val silence = state.stage == Stage.SILENCE
    return stringResource(
        when {
            state.interrupted -> if (silence) R.string.ablauf_interrupted_silence else R.string.ablauf_interrupted
            else -> if (silence) R.string.ablauf_paused_call_silence else R.string.ablauf_paused_call
        },
    )
}

/**
 * Tonverlust (RN-43): Überschrift und Satz. Beim Atmen „Ton pausiert“, in der Stille „Gong stumm“;
 * der Satz nennt die Ursache (Anruf, andere App, Kopfhörer ab).
 */
@Composable
internal fun soundLossTexts(loss: SoundLossNotice): Pair<String, String> {
    val title = stringResource(if (loss.inSilence) R.string.ablauf_gong_lost else R.string.ablauf_sound_lost)
    val text = when {
        loss.loss == SoundLoss.UNPLUGGED -> stringResource(R.string.ablauf_lost_unplugged)
        loss.call -> stringResource(R.string.ablauf_lost_call)
        else -> stringResource(R.string.ablauf_lost_app)
    }
    return title to text
}

/**
 * „Bildschirm dunkel. Vibration und Ton führen weiter, die Stimme in den ersten Atemzügen.“ – mit den Kanälen, die wirklich führen
 * (RN-19 #4). Führt neben der Stimme noch etwas, sagt sie dunkel nur die ersten Atemzüge an (R2, `voiceRestsAt` im Kern) –
 * der Satz sagt das, statt die Stimme als dauernde Führung zu nennen.
 */
@Composable
internal fun darkLine(state: AblaufUiState): String {
    val g = state.guidance
    val voiceFirst = g.voice && (g.haptics || g.tone)
    val channels = listOfNotNull(
        // Die Art (gleitend oder Impuls) zählt hier nicht, nur dass die Vibration führt (E6: „Welle“ heißt nur die Figur).
        if (g.haptics) stringResource(R.string.ablauf_guide_vibration) else null,
        if (g.tone) stringResource(R.string.ablauf_guide_tone) else null,
        if (g.voice && !voiceFirst) stringResource(R.string.ablauf_guide_voice) else null,
    )
    val and = stringResource(R.string.ablauf_and)
    val joined = if (channels.size <= 1) channels.joinToString() else channels.dropLast(1).joinToString(", ") + " $and " + channels.last()
    val many = channels.size > 1
    val line = when {
        voiceFirst && many -> R.string.ablauf_dark_many_voice_first
        voiceFirst -> R.string.ablauf_dark_one_voice_first
        many -> R.string.ablauf_dark_many
        else -> R.string.ablauf_dark_one
    }
    return stringResource(line, joined)
}

/** Offenes Halten (RN-20): „Letzte Runde. Danach: ein.“ bzw. „Danach nachspüren.“ */
@Composable
internal fun waitingNext(state: AblaufUiState): String? {
    val next = state.next ?: return null
    if (next == Next.End) return stringResource(if (state.lastRound) R.string.ablauf_wait_last_end else R.string.ablauf_wait_end)
    val word = nextWord(next) ?: return null
    return stringResource(if (state.lastRound) R.string.ablauf_wait_last else R.string.ablauf_wait_next, word)
}

/** Zeit der Stille groß: Rest („3:12“) oder bei ∞ seit Beginn. */
internal fun silenceClock(state: AblaufUiState): String = formatClock(state.silenceLeftS * MILLIS)

/** Unter der Zeit (RN-25): „verbleibend · nächster Gong in 2:48“, „· Gong am Ende“; offen „seit Beginn“. */
@Composable
internal fun silenceLine(state: AblaufUiState): String {
    val gong = state.nextGongS?.let { formatClock(it * MILLIS) }
    return when {
        state.silenceOpen && gong != null -> stringResource(R.string.ablauf_since_next_gong, gong)
        state.silenceOpen -> stringResource(R.string.ablauf_since)
        gong != null -> stringResource(R.string.ablauf_left_next_gong, gong)
        state.endGong -> stringResource(R.string.ablauf_left_gong)
        else -> stringResource(R.string.ablauf_left)
    }
}

/** In der Pause (RN-25 #2): „12:48 verbleibend · die Zeit steht“. */
@Composable
internal fun pausedSilenceLine(state: AblaufUiState): String = stringResource(if (state.silenceOpen) R.string.ablauf_paused_since else R.string.ablauf_paused_left, silenceClock(state))

/** Die Zeit der Stille zum Sprechen (A11Y-06): „Noch 12 Minuten 48 Sekunden, nächster Gong in 2 Minuten 48 Sekunden“. */
@Composable
internal fun silenceSpoken(state: AblaufUiState): String {
    val time = spokenDuration(state.silenceLeftS * MILLIS)
    val head = stringResource(if (state.silenceOpen) R.string.ablauf_silence_since_spoken else R.string.ablauf_silence_left_spoken, time)
    val gong = when {
        state.paused -> stringResource(R.string.ablauf_silence_paused_spoken)
        state.nextGongS != null -> stringResource(R.string.ablauf_silence_next_gong_spoken, spokenDuration(state.nextGongS * MILLIS))
        !state.silenceOpen && state.endGong -> stringResource(R.string.ablauf_silence_gong_end_spoken)
        else -> null
    }
    return listOfNotNull(head, gong).joinToString(", ")
}

/** Was in der Pause schweigt (RN-25 #2): Gong und Stimme, nur der Gong oder nur die Stimme; ohne beides nichts. */
@Composable
internal fun pausedQuiet(state: AblaufUiState): String? {
    val gong = state.guidance.gongEveryMin != null || state.endGong
    val voice = state.guidance.voice
    return when {
        gong && voice -> stringResource(R.string.ablauf_paused_quiet_all)
        gong -> stringResource(R.string.ablauf_paused_quiet_gong)
        voice -> stringResource(R.string.ablauf_paused_quiet_voice)
        else -> null
    }
}

private const val MILLIS = 1_000L
private const val MINUTE = 60_000L
private const val SECONDS_PER_MINUTE = 60L

/** Bis zu so viel über volle Minuten heißt es „noch 2 min“, darüber „noch gut 2 min“. */
private const val ABOUT_MS = 10_000L
