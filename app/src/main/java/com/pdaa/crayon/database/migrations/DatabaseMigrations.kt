package com.pdaa.crayon.database.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    /**
     * Migration from version 1 to 2
     * Adds the 'drawing' table to store drawing templates
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Create drawing table
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS drawing (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    sourceId INTEGER NOT NULL
                )
                """.trimIndent()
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
    val MIGRATION_2_3 = object : Migration(2, 3) {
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
                """.trimIndent()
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
                """.trimIndent()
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
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Add aspectRatio column as nullable
            db.execSQL("ALTER TABLE painting ADD COLUMN aspectRatio REAL")

            // Set default 4:5 ratio (0.8) for existing paintings
            db.execSQL("UPDATE painting SET aspectRatio = 0.8 WHERE aspectRatio IS NULL")
        }
    }
}
