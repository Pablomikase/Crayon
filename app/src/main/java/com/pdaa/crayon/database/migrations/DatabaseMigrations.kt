package com.pdaa.crayon.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    /**
     * Migration from version 1 to 2
     * Adds the 'drawing' table to store drawing templates
     */
    val MIGRATION_1_2 =
        object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create drawing table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS drawing (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        sourceId INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

    /**
     * Migration from version 2 to 3
     * Enhances painting table with new fields for better management:
     * - UUID-based IDs
     * - Display names
     * - Thumbnail paths
     * - Vector data support
     * - Versioning
     * - Soft delete
     * - Sync status
     * - Cloud storage URLs
     */
    val MIGRATION_2_3 =
        object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create new painting table with updated schema
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS painting_new (
                        id TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        displayName TEXT NOT NULL DEFAULT '',
                        thumbnailPath TEXT NOT NULL DEFAULT '',
                        fullImagePath TEXT NOT NULL,
                        vectorDataPath TEXT,
                        version INTEGER NOT NULL DEFAULT 1,
                        parentId TEXT,
                        width INTEGER NOT NULL,
                        height INTEGER NOT NULL,
                        fileSize INTEGER NOT NULL DEFAULT 0,
                        isLandscape INTEGER NOT NULL,
                        drawingName TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        modifiedAt INTEGER NOT NULL DEFAULT 0,
                        syncStatus TEXT NOT NULL DEFAULT 'LOCAL_ONLY',
                        cloudUrl TEXT,
                        isDeleted INTEGER NOT NULL DEFAULT 0,
                        deletedAt INTEGER
                    )
                    """.trimIndent(),
                )

                // Create indices for the new table
                db.execSQL("CREATE INDEX IF NOT EXISTS index_painting_drawingName ON painting_new(drawingName)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_painting_createdAt ON painting_new(createdAt)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_painting_version ON painting_new(version)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_painting_parentId ON painting_new(parentId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_painting_isDeleted ON painting_new(isDeleted)")

                // Migrate existing data from old table to new table
                db.execSQL(
                    """
                    INSERT INTO painting_new (
                        id, name, displayName, fullImagePath, width, height,
                        isLandscape, drawingName, createdAt
                    )
                    SELECT
                        LOWER(HEX(RANDOMBLOB(16))),  -- Generate UUID
                        name,
                        name,                         -- Use name as displayName initially
                        path,                         -- path becomes fullImagePath
                        width,
                        height,
                        isLandscape,
                        drawingName,
                        strftime('%s', 'now') * 1000  -- Current timestamp in milliseconds
                    FROM painting
                    """.trimIndent(),
                )

                // Drop old table
                db.execSQL("DROP TABLE painting")

                // Rename new table to painting
                db.execSQL("ALTER TABLE painting_new RENAME TO painting")
            }
        }

    /**
     * Migration from version 3 to 4
     * Adds aspectRatio field to painting table for dynamic staggered grid display
     */
    val MIGRATION_3_4 =
        object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add aspectRatio column as nullable
                db.execSQL("ALTER TABLE painting ADD COLUMN aspectRatio REAL")

                // Set default 4:5 ratio (0.8) for existing paintings
                db.execSQL("UPDATE painting SET aspectRatio = 0.8 WHERE aspectRatio IS NULL")
            }
        }

    /**
     * Migration from version 4 to 5
     * Enhances drawing table to support remote drawings with sync capabilities:
     * - Unique IDs for local/remote drawings (local_*, animals_*, etc.)
     * - Category support (animals, shapes)
     * - Remote file paths (SVG, thumbnails)
     * - Metadata (difficulty, tags, checksums)
     * - Sync status tracking
     *
     * Also creates manifest_metadata table for version tracking
     */
    val MIGRATION_4_5 =
        object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add new columns to drawing table
                db.execSQL("ALTER TABLE drawing ADD COLUMN drawingId TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drawing ADD COLUMN nameEn TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drawing ADD COLUMN category TEXT NOT NULL DEFAULT 'animals'")
                db.execSQL("ALTER TABLE drawing ADD COLUMN difficulty TEXT NOT NULL DEFAULT 'easy'")
                db.execSQL("ALTER TABLE drawing ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE drawing ADD COLUMN svgPath TEXT")
                db.execSQL("ALTER TABLE drawing ADD COLUMN thumbnailPath TEXT")
                db.execSQL("ALTER TABLE drawing ADD COLUMN aspectRatio REAL NOT NULL DEFAULT 0.8")
                db.execSQL("ALTER TABLE drawing ADD COLUMN width INTEGER NOT NULL DEFAULT 1200")
                db.execSQL("ALTER TABLE drawing ADD COLUMN height INTEGER NOT NULL DEFAULT 1500")
                db.execSQL("ALTER TABLE drawing ADD COLUMN fileSize INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drawing ADD COLUMN premium INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drawing ADD COLUMN addedDate INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE drawing ADD COLUMN checksum TEXT")
                db.execSQL("ALTER TABLE drawing ADD COLUMN isLocal INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE drawing ADD COLUMN syncStatus TEXT NOT NULL DEFAULT 'LOCAL_ONLY'")

                // Assign local_* IDs to existing 22 drawings
                db.execSQL(
                    """
                    UPDATE drawing
                    SET drawingId = 'local_' || LOWER(REPLACE(name, ' ', '_')),
                        isLocal = 1,
                        syncStatus = 'LOCAL_ONLY'
                    WHERE drawingId = ''
                    """.trimIndent(),
                )

                // Create indices for optimized queries
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_drawing_drawingId ON drawing(drawingId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_drawing_category ON drawing(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_drawing_syncStatus ON drawing(syncStatus)")

                // Create manifest_metadata table for version tracking
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS manifest_metadata (
                        id INTEGER PRIMARY KEY NOT NULL DEFAULT 1,
                        currentVersion INTEGER NOT NULL DEFAULT 0,
                        lastSyncTimestamp INTEGER NOT NULL DEFAULT 0,
                        lastSuccessfulSyncTimestamp INTEGER,
                        syncInProgress INTEGER NOT NULL DEFAULT 0,
                        CHECK (id = 1)
                    )
                    """.trimIndent(),
                )

                // Insert initial row with version 0 (will be updated on first sync)
                db.execSQL("INSERT INTO manifest_metadata (id, currentVersion) VALUES (1, 0)")
            }
        }

    /**
     * Migration from version 5 to 6
     * Adds remote URL fields for offline-first architecture:
     * - thumbnailUrl: Remote URL for thumbnail image (displayed before download)
     * - svgUrl: Remote URL for SVG file (for lazy download)
     *
     * This allows displaying drawings from manifest immediately while
     * downloading files in the background.
     */
    val MIGRATION_5_6 =
        object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add remote URL columns
                db.execSQL("ALTER TABLE drawing ADD COLUMN thumbnailUrl TEXT")
                db.execSQL("ALTER TABLE drawing ADD COLUMN svgUrl TEXT")
            }
        }

    /**
     * Migration from version 6 to 7
     * Adds category table for dynamic categories from manifest:
     * - categoryId: Unique identifier (animals, shapes)
     * - name: Spanish name
     * - nameEn: English name
     * - iconUrl: Remote icon URL
     */
    val MIGRATION_6_7 =
        object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create category table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS category (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        categoryId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        nameEn TEXT NOT NULL,
                        iconUrl TEXT NOT NULL
                    )
                    """.trimIndent(),
                )

                // Create unique index on categoryId
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_category_categoryId ON category(categoryId)")
            }
        }

    /**
     * Migration from version 7 to 8
     * Fixes data type mismatches in drawing table:
     * - addedDate: INTEGER → TEXT (to match DrawingDB entity)
     * - aspectRatio: REAL → TEXT (to match DrawingDB entity, e.g., "4:5")
     *
     * IMPORTANT: NO SQL DEFAULT values - Room handles defaults in Kotlin code.
     * Having DEFAULT in SQL causes "Migration didn't properly handle" errors.
     *
     * SQLite doesn't support ALTER COLUMN TYPE, so we:
     * 1. Create temporary table with correct types (no SQL defaults)
     * 2. Copy and convert data
     * 3. Drop old table and rename new table
     */
    val MIGRATION_7_8 =
        object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Step 1: Create new drawing table with correct types
                // NO SQL DEFAULT values - defaults are handled in DrawingDB Kotlin entity
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS drawing_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        drawingId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        nameEn TEXT NOT NULL,
                        sourceId INTEGER,
                        category TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        tags TEXT NOT NULL,
                        svgPath TEXT,
                        thumbnailPath TEXT,
                        svgUrl TEXT,
                        thumbnailUrl TEXT,
                        aspectRatio TEXT NOT NULL,
                        width INTEGER NOT NULL,
                        height INTEGER NOT NULL,
                        fileSize INTEGER NOT NULL,
                        premium INTEGER NOT NULL,
                        addedDate TEXT NOT NULL,
                        checksum TEXT,
                        isLocal INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL
                    )
                    """.trimIndent(),
                )

                // Step 2: Copy data from old table, converting types:
                // - aspectRatio: REAL → TEXT (convert 0.8 to "4:5", 1.0 to "1:1", etc.)
                // - addedDate: INTEGER → TEXT (convert timestamp to empty string for now)
                // - Apply Kotlin defaults for missing values
                db.execSQL(
                    """
                    INSERT INTO drawing_new (
                        id, drawingId, name, nameEn, sourceId, category, difficulty, tags,
                        svgPath, thumbnailPath, svgUrl, thumbnailUrl, aspectRatio,
                        width, height, fileSize, premium, addedDate, checksum, isLocal, syncStatus
                    )
                    SELECT
                        id,
                        drawingId,
                        name,
                        COALESCE(nameEn, '') AS nameEn,
                        sourceId,
                        category,
                        COALESCE(difficulty, 'easy') AS difficulty,
                        COALESCE(tags, '') AS tags,
                        svgPath,
                        thumbnailPath,
                        svgUrl,
                        thumbnailUrl,
                        CASE
                            WHEN aspectRatio >= 0.79 AND aspectRatio <= 0.81 THEN '4:5'
                            WHEN aspectRatio >= 0.99 AND aspectRatio <= 1.01 THEN '1:1'
                            WHEN aspectRatio >= 1.32 AND aspectRatio <= 1.34 THEN '4:3'
                            WHEN aspectRatio >= 1.76 AND aspectRatio <= 1.78 THEN '16:9'
                            ELSE '4:5'
                        END AS aspectRatio,
                        COALESCE(width, 1200) AS width,
                        COALESCE(height, 1500) AS height,
                        COALESCE(fileSize, 0) AS fileSize,
                        COALESCE(premium, 0) AS premium,
                        '' AS addedDate,
                        checksum,
                        COALESCE(isLocal, 1) AS isLocal,
                        COALESCE(syncStatus, 'LOCAL_ONLY') AS syncStatus
                    FROM drawing
                    """.trimIndent(),
                )

                // Step 3: Recreate indices on new table
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_drawing_drawingId ON drawing_new(drawingId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_drawing_category ON drawing_new(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_drawing_syncStatus ON drawing_new(syncStatus)")

                // Step 4: Drop old table
                db.execSQL("DROP TABLE drawing")

                // Step 5: Rename new table to drawing
                db.execSQL("ALTER TABLE drawing_new RENAME TO drawing")
            }
        }

    /**
     * Migration from version 8 to 9
     * Cleans up SQL DEFAULT values from drawing table that were incorrectly added
     * in earlier versions of MIGRATION_7_8.
     *
     * CONTEXT: Some users may have database v8 created with DEFAULT values in SQL.
     * This migration recreates the table WITHOUT those defaults, matching the
     * expected schema where Room handles defaults in Kotlin code.
     *
     * This migration is IDENTICAL in structure to MIGRATION_7_8, but operates
     * on v8→v9 to fix databases already at v8.
     */
    val MIGRATION_8_9 =
        object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Step 1: Create new drawing table WITHOUT SQL defaults
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS drawing_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        drawingId TEXT NOT NULL,
                        name TEXT NOT NULL,
                        nameEn TEXT NOT NULL,
                        sourceId INTEGER,
                        category TEXT NOT NULL,
                        difficulty TEXT NOT NULL,
                        tags TEXT NOT NULL,
                        svgPath TEXT,
                        thumbnailPath TEXT,
                        svgUrl TEXT,
                        thumbnailUrl TEXT,
                        aspectRatio TEXT NOT NULL,
                        width INTEGER NOT NULL,
                        height INTEGER NOT NULL,
                        fileSize INTEGER NOT NULL,
                        premium INTEGER NOT NULL,
                        addedDate TEXT NOT NULL,
                        checksum TEXT,
                        isLocal INTEGER NOT NULL,
                        syncStatus TEXT NOT NULL
                    )
                    """.trimIndent(),
                )

                // Step 2: Copy all data from existing v8 table
                // Data is already in correct format (TEXT types), just copy as-is
                db.execSQL(
                    """
                    INSERT INTO drawing_new (
                        id, drawingId, name, nameEn, sourceId, category, difficulty, tags,
                        svgPath, thumbnailPath, svgUrl, thumbnailUrl, aspectRatio,
                        width, height, fileSize, premium, addedDate, checksum, isLocal, syncStatus
                    )
                    SELECT
                        id, drawingId, name, nameEn, sourceId, category, difficulty, tags,
                        svgPath, thumbnailPath, svgUrl, thumbnailUrl, aspectRatio,
                        width, height, fileSize, premium, addedDate, checksum, isLocal, syncStatus
                    FROM drawing
                    """.trimIndent(),
                )

                // Step 3: Recreate indices on new table
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_drawing_drawingId ON drawing_new(drawingId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_drawing_category ON drawing_new(category)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_drawing_syncStatus ON drawing_new(syncStatus)")

                // Step 4: Drop old table
                db.execSQL("DROP TABLE drawing")

                // Step 5: Rename new table to drawing
                db.execSQL("ALTER TABLE drawing_new RENAME TO drawing")
            }
        }

    /**
     * Migration from version 9 to 10
     * Adds user_preferences table for managing:
     * - First launch notification prompt tracking
     * - Drawing save count (for save reminder every 10 saves)
     * - Last notification prompt save count (to calculate when to show next reminder)
     */
    val MIGRATION_9_10 =
        object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create user_preferences table
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS user_preferences (
                        id INTEGER PRIMARY KEY NOT NULL,
                        firstLaunchCompleted INTEGER NOT NULL DEFAULT 0,
                        drawingSaveCount INTEGER NOT NULL DEFAULT 0,
                        lastNotificationPromptSaveCount INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent(),
                )

                // Insert initial row with defaults
                db.execSQL("INSERT INTO user_preferences (id) VALUES (1)")
            }
        }

    /**
     * Migration from version 10 to 11
     * Removes the `syncInProgress` flag from manifest_metadata.
     *
     * CONTEXT: The DB-backed flag could get stuck at `true` if the process was
     * killed mid-sync (OOM, force-stop, system kill), permanently aborting every
     * future sync. In-process serialization is now handled by a Mutex in
     * DrawingSyncManagerImpl, so the persisted flag is redundant and dangerous.
     *
     * SQLite has no portable DROP COLUMN, so we recreate the table without the
     * column and copy the remaining data.
     */
    val MIGRATION_10_11 =
        object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Step 1: Create new table without syncInProgress
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS manifest_metadata_new (
                        id INTEGER PRIMARY KEY NOT NULL DEFAULT 1,
                        currentVersion INTEGER NOT NULL DEFAULT 0,
                        lastSyncTimestamp INTEGER NOT NULL DEFAULT 0,
                        lastSuccessfulSyncTimestamp INTEGER,
                        CHECK (id = 1)
                    )
                    """.trimIndent(),
                )

                // Step 2: Copy remaining columns
                db.execSQL(
                    """
                    INSERT INTO manifest_metadata_new (
                        id, currentVersion, lastSyncTimestamp, lastSuccessfulSyncTimestamp
                    )
                    SELECT id, currentVersion, lastSyncTimestamp, lastSuccessfulSyncTimestamp
                    FROM manifest_metadata
                    """.trimIndent(),
                )

                // Step 3: Drop old table and rename
                db.execSQL("DROP TABLE manifest_metadata")
                db.execSQL("ALTER TABLE manifest_metadata_new RENAME TO manifest_metadata")
            }
        }
}
