package app.atemkraft.data.local

import android.app.Application
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.platform.app.InstrumentationRegistry
import app.atemkraft.domain.Feeling
import app.atemkraft.domain.PatternOrigin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Room-Migrationen gegen die eingecheckten Schemas in core/data/schemas/ (SEC-STORE-03). Ohne Cloud-Backup
 * ist eine fehlerhafte Migration nicht zu retten: Logbuch und gespeicherte Muster müssen jeden
 * Versionssprung bis zur aktuellen Version überstehen, und die App muss sie danach lesen.
 *
 * 2.json stammt aus v1.3.1 (letzter Stand vor „Meine Muster“), 3.json aus v1.6.8 (letzter Stand
 * vor dem Muster-Editor), 5.json aus v2.8.0 (letzter Stand vor dem Befinden), 6.json aus v2.11.0 (letzter
 * Stand vor der vorherigen Fassung); v8 hängt die Stille an den Logbuch-Eintrag. Schema v1 gab es nur in v0.2, das nie öffentlich war.
 * Eigene [Application], damit der App-Start nicht nebenher die echte Datenbank öffnet.
 */
@RunWith(RobolectricTestRunner::class)
// S-56: auch auf der untersten lokal vorhandenen Plattform (API 28); API 26 erst nach Q3 (Download außerhalb der Prüfsummen).
@Config(application = Application::class, sdk = [28, 35])
class DatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AtemkraftDatabase::class.java)

    /** Ein Stand von früher: Schema-[version], die Zeilen, die eine App dieser Version schrieb, und was danach gelten muss. */
    private class Fall(val version: Int, val label: String, val rows: List<String>, val check: suspend (AtemkraftDatabase) -> Unit)

    private val faelle = listOf(
        Fall(
            2,
            "Logbuch aus 2 (v1.3.1)",
            listOf(
                """
                INSERT INTO log_entries
                    (exerciseId, exerciseName, family, startedAtEpochMs, durationMs, roundsCompleted, kind)
                VALUES
                    ('resonanz', 'Resonanzatmung', 'DOWNREGULATE', 1700000000000, 300000, 30, 'BREATHING'),
                    ('meditation', 'Meditation', NULL, 1700000600000, 600000, 0, 'MEDITATION')
                """.trimIndent(),
            ),
        ) { room ->
            val entries = room.logbookDao().all().first().sortedBy { it.startedAtEpochMs }
            assertEquals(listOf("resonanz", "meditation"), entries.map { it.exerciseId })
            assertEquals(listOf(300000L, 600000L), entries.map { it.durationMs })
            assertEquals(listOf("BREATHING", "MEDITATION"), entries.map { it.kind })
            // v6: Befinden ist nach der Migration unbeantwortet und lässt sich nachträglich setzen.
            assertEquals(listOf(null, null), entries.map { it.feeling })
            room.logbookDao().setFeeling(entries.first().id, Feeling.CALMER.name)
            assertEquals(Feeling.CALMER, room.logbookDao().all().first().single { it.id == entries.first().id }.toDomain().feeling)
        },
        Fall(
            3,
            "gespeicherte Muster aus 3 (v1.6.8) als Tagesmuster",
            listOf(
                """
                INSERT INTO saved_patterns
                    (name, inhale, holdFull, exhale, holdEmpty, activating, createdAtEpochMs)
                VALUES ('Muster 4·2·6', 4.0, 2.0, 6.0, NULL, 0, 1759000000000)
                """.trimIndent(),
                """
                INSERT INTO log_entries
                    (exerciseId, exerciseName, family, startedAtEpochMs, durationMs, roundsCompleted, kind)
                VALUES ('muster-1', 'Muster 4·2·6', 'BALANCE', 1700000000000, 300000, 25, 'BREATHING')
                """.trimIndent(),
            ),
        ) { room ->
            val row = room.savedPatternDao().snapshot().single()
            assertEquals("Muster 4·2·6", row.name)
            assertEquals(1759000000000L, row.createdAtEpochMs)
            assertEquals(PatternOrigin.SAVED_DAILY, row.patternOrigin())
            assertNull(row.minutes)
            assertNull(row.phases)
            assertEquals(listOf("muster-1"), room.logbookDao().all().first().map { it.exerciseId })
        },
        // So schrieb v2.8.0 (Commit d0a4061) ein eigenes Muster: Herkunft „custom“, Dauer, Folge in
        // der Textform von FreePattern.toCompact und die vier Felder als Zusammenfassung.
        Fall(
            5,
            "Editor-Muster mit Folge und Logbuch aus 5 (v2.8.0)",
            listOf(
                """
                INSERT INTO saved_patterns
                    (name, inhale, holdFull, exhale, holdEmpty, activating, createdAtEpochMs, origin, minutes, phases)
                VALUES
                    ('Abendwelle', 4.0, 2.0, 8.0, NULL, 0, 1761000000000, 'custom', 7, 'in:4,hold:2,out:6,out:2'),
                    ('Muster 4·2·6', 4.0, 2.0, 6.0, NULL, 0, 1759000000000, 'daily', NULL, NULL)
                """.trimIndent(),
                """
                INSERT INTO log_entries
                    (exerciseId, exerciseName, family, startedAtEpochMs, durationMs, roundsCompleted, kind)
                VALUES ('muster-1', 'Abendwelle', 'DOWNREGULATE', 1761000600000, 420000, 30, 'BREATHING')
                """.trimIndent(),
            ),
        ) { room ->
            val rows = room.savedPatternDao().snapshot()
            assertEquals(listOf("Muster 4·2·6", "Abendwelle"), rows.map { it.name })
            val custom = rows.single { it.name == "Abendwelle" }
            assertEquals(PatternOrigin.CUSTOM, custom.patternOrigin())
            assertEquals(7, custom.minutes)
            assertEquals(1761000000000L, custom.createdAtEpochMs)
            // Die Folge bleibt maßgeblich und lesbar, nicht nur die Zusammenfassung in den vier Feldern.
            assertEquals("in:4,hold:2,out:6,out:2", custom.freePattern()?.toCompact())
            assertEquals(PatternOrigin.SAVED_DAILY, rows.single { it.name == "Muster 4·2·6" }.patternOrigin())

            val entry = room.logbookDao().all().first().single()
            assertEquals("muster-1", entry.exerciseId)
            assertEquals(420000L, entry.durationMs)
            assertEquals(30, entry.roundsCompleted)
            assertNull(entry.feeling)
        },
        // So schrieb v2.11.0 (Commit 14b340d): eigenes Muster mit Folge, gespeichertes Tagesmuster,
        // ein Logbuch-Eintrag mit Befinden.
        Fall(
            6,
            "Muster und Befinden aus 6 (v2.11.0) ohne vorherige Fassung",
            listOf(
                """
                INSERT INTO saved_patterns
                    (name, inhale, holdFull, exhale, holdEmpty, activating, createdAtEpochMs, origin, minutes, phases)
                VALUES
                    ('Abendwelle', 4.0, 2.0, 8.0, NULL, 0, 1761000000000, 'custom', 7, 'in:4,hold:2,out:6,out:2'),
                    ('Muster 4·2·6', 4.0, 2.0, 6.0, NULL, 0, 1759000000000, 'daily', NULL, NULL)
                """.trimIndent(),
                """
                INSERT INTO log_entries
                    (exerciseId, exerciseName, family, startedAtEpochMs, durationMs, roundsCompleted, kind, feeling)
                VALUES ('muster-1', 'Abendwelle', 'DOWNREGULATE', 1761000600000, 420000, 30, 'BREATHING', 'CALMER')
                """.trimIndent(),
            ),
        ) { room ->
            val rows = room.savedPatternDao().snapshot()
            assertEquals(listOf("Muster 4·2·6", "Abendwelle"), rows.map { it.name })
            val custom = rows.single { it.name == "Abendwelle" }
            assertEquals("in:4,hold:2,out:6,out:2", custom.freePattern()?.toCompact())
            assertEquals(7, custom.minutes)
            assertEquals(listOf(null, null), rows.map { it.previousPhases })
            // v7: Die vorherige Fassung lässt sich danach ablegen und lesen.
            room.savedPatternDao().setPrevious(custom.id, "in:4,out:6", 5, "Ruhig")
            val updated = room.savedPatternDao().byId(custom.id)!!
            assertEquals("in:4,out:6", updated.previousPhases)
            assertEquals(5, updated.previousMinutes)
            assertEquals("Ruhig", updated.previousName)
            val entry = room.logbookDao().all().first().single()
            assertEquals(Feeling.CALMER, entry.toDomain().feeling)
            // v8: ohne Stille; „Atmen → Stille“ hängt sie an denselben Eintrag, die Dauer wächst mit.
            assertNull(entry.silenceMs)
            assertEquals(1, room.logbookDao().addSilence(entry.id, 300000))
            val joined = room.logbookDao().all().first().single()
            assertEquals(720000L to 300000L, joined.durationMs to joined.silenceMs)
        },
    )

    /** Je Schema-Version ein Stand; ein Fehlschlag (auch eine Ausnahme) nennt die Version. */
    @Test
    fun `jeder alte Stand uebersteht alle Migrationen bis heute`() = runBlocking {
        faelle.forEach { fall ->
            val name = "migration-v${fall.version}.db"
            // Auch eine gescheiterte Migration (Room wirft IllegalStateException) und ein Absturz im Lesen nennen die Version.
            try {
                helper.createDatabase(name, fall.version).use { db -> fall.rows.forEach(db::execSQL) }
                helper.runMigrationsAndValidate(name, LATEST, true, *AtemkraftDatabase.MIGRATIONS).close()
                withApp(name, fall.check)
            } catch (e: Throwable) {
                throw AssertionError("Schema-Version ${fall.version} (${fall.label}): $e", e)
            }
        }
    }

    /**
     * Golden-Test gegen das eingecheckte Schema (docs/spec/v3-migration.md §1): Die Spalten, die Room aus
     * den Entities baut, sind genau die aus `schemas/…/8.json`. Ein umbenanntes Feld ohne `@ColumnInfo`
     * fiele hier auf, bevor es eine Datenbank auf einem Gerät nicht mehr lesen kann.
     */
    @Test
    fun `Spalten der Entities entsprechen dem eingecheckten Schema`() {
        val schema = Json.parseToJsonElement(File("schemas/${AtemkraftDatabase::class.java.name}/$LATEST.json").readText())
        val frozen = schema.jsonObject.getValue("database").jsonObject.getValue("entities").jsonArray.associate { entity ->
            entity.jsonObject.getValue("tableName").jsonPrimitive.content to
                entity.jsonObject.getValue("fields").jsonArray.map { it.jsonObject.getValue("columnName").jsonPrimitive.content }
        }
        val room = Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext, AtemkraftDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val actual = frozen.keys.associateWith { table ->
                room.openHelper.readableDatabase.query("PRAGMA table_info($table)").use { c ->
                    List(c.count) {
                        c.moveToNext()
                        c.getString(c.getColumnIndexOrThrow("name"))
                    }
                }
            }
            assertEquals(frozen, actual)
        } finally {
            room.close()
        }
    }

    /** Öffnet die migrierte Datei wie [AtemkraftDatabase.build], nur mit Abfragen im Testthread. */
    private suspend fun withApp(name: String, block: suspend (AtemkraftDatabase) -> Unit) {
        val room = Room.databaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext.applicationContext, AtemkraftDatabase::class.java, name)
            .addMigrations(*AtemkraftDatabase.MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        try {
            block(room)
        } finally {
            room.close()
        }
    }

    private companion object {
        /** Aktuelle Schemaversion (`@Database(version = …)`). */
        const val LATEST = 8
    }
}
