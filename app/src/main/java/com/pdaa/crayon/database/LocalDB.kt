package com.pdaa.crayon.database

import android.content.Context
import androidx.room.Room

object LocalDB {
    fun createCrayonDao(context: Context): CrayonDAO {
        return Room.databaseBuilder(
            context.applicationContext,
            CrayonDataBase::class.java, "crayon.db"
        )
            .allowMainThreadQueries()
            .build()
            .crayonDAO()
    }
}