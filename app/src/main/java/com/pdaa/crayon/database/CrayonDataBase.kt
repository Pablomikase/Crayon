package com.pdaa.crayon.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pdaa.crayon.database.migrations.DatabaseMigrations
import com.pdaa.crayon.database.models.CategoryDB
import com.pdaa.crayon.database.models.DrawingDB
import com.pdaa.crayon.database.models.ManifestMetadataDB
import com.pdaa.crayon.database.models.PaintingDB
import com.pdaa.crayon.database.models.UserPreferencesDB

@Database(
    version = 11,
    entities = [
        PaintingDB::class,
        DrawingDB::class,
        ManifestMetadataDB::class,
        CategoryDB::class,
        UserPreferencesDB::class,
    ],
    exportSchema = false,
)
abstract class CrayonDataBase : RoomDatabase() {

    abstract fun crayonDAO(): CrayonDAO
}

@Suppress("ktlint:standard:property-naming")
private lateinit var INSTANCE: CrayonDataBase

fun getDataBase(context: Context): CrayonDataBase {
    synchronized(CrayonDataBase::class.java) {
        if (!::INSTANCE.isInitialized) {
            INSTANCE = Room.databaseBuilder(
                context.applicationContext,
                CrayonDataBase::class.java,
                "crayon.db",
            )
                .addMigrations(
                    DatabaseMigrations.MIGRATION_1_2,
                    DatabaseMigrations.MIGRATION_2_3,
                    DatabaseMigrations.MIGRATION_3_4,
                    DatabaseMigrations.MIGRATION_4_5,
                    DatabaseMigrations.MIGRATION_5_6,
                    DatabaseMigrations.MIGRATION_6_7,
                    DatabaseMigrations.MIGRATION_7_8,
                    DatabaseMigrations.MIGRATION_8_9,
                    DatabaseMigrations.MIGRATION_9_10,
                    DatabaseMigrations.MIGRATION_10_11,
                )
                // ✅ REMOVED: .fallbackToDestructiveMigration(dropAllTables = true)
                // User data is now preserved across updates!
                .build()
        }
    }
    return INSTANCE
}
