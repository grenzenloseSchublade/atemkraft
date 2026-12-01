package app.atemkraft.data

import app.atemkraft.domain.Exercise
import app.atemkraft.domain.ExerciseIds
import app.atemkraft.domain.SessionLogEntry

/**
 * Die zuletzt geübte Übung, die sich noch öffnen lässt: der neueste Logbuch-Eintrag ([entries],
 * neueste zuerst) einer eingebauten Übung oder eines noch gespeicherten Musters ([saved]) – nicht
 * Meditation, Tagesmuster (heute ein anderes) oder Entwurf. Für „Zuletzt: … ›“ im Tab „Eigene“, den
 * Shortcut „Zuletzt geübt“ und „Zuletzt“ im Raum v3 (RN-1); aus der App hierher gezogen, damit Altbau und
 * Raum dieselbe Regel lesen.
 */
fun lastPracticed(entries: List<SessionLogEntry>, saved: List<SavedPattern>): Exercise? = entries.firstNotNullOfOrNull { openable(it, saved) }

/**
 * Die zuletzt geübten Übungen nach derselben Regel wie [lastPracticed], jede einmal, neueste zuerst,
 * höchstens [limit] – für „Zuletzt geübt“ im Tab „Eigene“ (Nutzer 2026-10-31).
 */
fun recentlyPracticed(entries: List<SessionLogEntry>, saved: List<SavedPattern>, limit: Int): List<Exercise> = entries.asSequence().mapNotNull { openable(it, saved) }.distinctBy { it.id }.take(limit).toList()

private fun openable(entry: SessionLogEntry, saved: List<SavedPattern>): Exercise? {
    val id = entry.exerciseId
    val savedId = ExerciseIds.savedIdOf(id)
    return when {
        id == ExerciseIds.DAILY || id == ExerciseIds.DRAFT -> null
        savedId != null -> saved.firstOrNull { it.id == savedId }?.exercise
        else -> BuiltInExercises.all.firstOrNull { it.id == id }
    }
}
