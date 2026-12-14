package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TodoTaskEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class GlassNoteDatabase : RoomDatabase() {
    abstract fun todoTaskDao(): TodoTaskDao

    companion object {
        @Volatile
        private var INSTANCE: GlassNoteDatabase? = null

        fun getInstance(context: Context): GlassNoteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GlassNoteDatabase::class.java,
                    "glass_note_db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
