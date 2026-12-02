-- Datenbank „atemkraft.db“, wie sie eine installierte 2.11.0 (versionCode 44, Room-Schema 8) auf dem Gerät hinterlässt.
-- Gelesen von UpgradeFromV211Test (docs/spec/v3-migration.md §3). CREATE TABLE, Index und room_master_table samt
-- identityHash wörtlich aus core/data/schemas/app.atemkraft.data.local.AtemkraftDatabase/8.json; nie an den Code
-- anpassen: Diese Datei ist der Stand auf dem Gerät, den 3.0 lesen muss.
-- Ein Befehl je Absatz, jeder endet mit „;“ am Zeilenende.

CREATE TABLE IF NOT EXISTS `log_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `exerciseId` TEXT NOT NULL, `exerciseName` TEXT NOT NULL, `family` TEXT, `startedAtEpochMs` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `roundsCompleted` INTEGER NOT NULL, `kind` TEXT NOT NULL, `feeling` TEXT, `silenceMs` INTEGER);

CREATE TABLE IF NOT EXISTS `saved_patterns` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `inhale` REAL NOT NULL, `holdFull` REAL, `exhale` REAL NOT NULL, `holdEmpty` REAL, `activating` INTEGER NOT NULL, `createdAtEpochMs` INTEGER NOT NULL, `origin` TEXT NOT NULL DEFAULT 'daily', `minutes` INTEGER, `phases` TEXT, `previousPhases` TEXT, `previousMinutes` INTEGER, `previousName` TEXT);

CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT);

INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'bbb7ff55dc59da22131702d1a8428ede');

-- Muster 1: im Editor gestaltet (Herkunft „custom“, Folge, 7 min), einmal umgebaut – die vorherige Fassung „Ruhig“
-- (Folge und 5 min) liegt daneben. Muster 2: aus dem Muster des Tages gespeichert (ohne Folge, ohne Dauer).
INSERT INTO saved_patterns
    (id, name, inhale, holdFull, exhale, holdEmpty, activating, createdAtEpochMs, origin, minutes, phases, previousPhases, previousMinutes, previousName)
VALUES
    (1, 'Abendwelle', 4.0, 2.0, 8.0, NULL, 0, 1761000000000, 'custom', 7, 'in:4,hold:2,out:6,out:2', 'in:4,out:6', 5, 'Ruhig'),
    (2, 'Muster 4·2·6', 4.0, 2.0, 6.0, NULL, 0, 1759000000000, 'daily', NULL, NULL, NULL, NULL, NULL);

-- Muster 3 „Morgenfrische“ wurde geübt und dann gelöscht: Das Logbuch nennt es weiter, und AUTOINCREMENT merkt sich
-- die 3 (sqlite_sequence), damit kein neues Muster je „muster-3“ heißt.
INSERT INTO saved_patterns
    (id, name, inhale, holdFull, exhale, holdEmpty, activating, createdAtEpochMs, origin, minutes, phases)
VALUES (3, 'Morgenfrische', 3.0, NULL, 3.0, NULL, 1, 1762000000000, 'custom', 4, 'in:3,out:3');

DELETE FROM saved_patterns WHERE id = 3;

-- Logbuch: Stille mit Befinden; „Atmen → Stille“ als ein Eintrag (silenceMs, die Dauer enthält die Stille) mit
-- Befinden; das gespeicherte Muster des Tages; das eigene Muster mit Befinden; zuletzt das gelöschte Muster.
INSERT INTO log_entries
    (id, exerciseId, exerciseName, family, startedAtEpochMs, durationMs, roundsCompleted, kind, feeling, silenceMs)
VALUES
    (1, 'meditation', 'Meditation', NULL, 1764000000000, 1200000, 0, 'MEDITATION', 'CALMER', NULL),
    (2, 'resonanz', 'Resonanz-Atmung', 'DOWNREGULATE', 1764100000000, 900000, 50, 'BREATHING', 'SAME', 300000),
    (3, 'muster-2', 'Muster 4·2·6', 'DOWNREGULATE', 1764200000000, 300000, 25, 'BREATHING', NULL, NULL),
    (4, 'muster-1', 'Abendwelle', 'DOWNREGULATE', 1764300000000, 420000, 30, 'BREATHING', 'CALMER', NULL),
    (5, 'muster-3', 'Morgenfrische', 'UPREGULATE', 1764400000000, 240000, 40, 'BREATHING', NULL, NULL);

PRAGMA user_version = 8;
