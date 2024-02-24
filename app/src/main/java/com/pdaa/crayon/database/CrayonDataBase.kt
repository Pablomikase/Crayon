package com.pdaa.crayon.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pdaa.crayon.database.models.PaintingDB

@Database(version = 1, entities = [PaintingDB::class], exportSchema = false)
abstract class CrayonDataBase : RoomDatabase(){

    abstract fun crayonDAO(): CrayonDAO

}
private lateinit var INSTANCE: CrayonDataBase

fun getDataBase(context: Context): CrayonDataBase{
    synchronized(CrayonDataBase::class.java) {
        if (!::INSTANCE.isInitialized) {
            INSTANCE = Room.databaseBuilder(context.applicationContext,
                CrayonDataBase::class.java,
                "crayon.db")
                .allowMainThreadQueries()
                .build()
        }
    }
    return INSTANCE
}