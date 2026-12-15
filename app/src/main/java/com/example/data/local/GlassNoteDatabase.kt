package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [TodoTaskEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class GlassNoteDatabase : RoomDatabase() {
    abstract fun todoTaskDao(): TodoTaskDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE todo_tasks ADD COLUMN tagId TEXT NOT NULL DEFAULT 'none'"
                )
            }
        }

        @Volatile
        private var INSTANCE: GlassNoteDatabase? = null

        fun getInstance(context: Context): GlassNoteDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GlassNoteDatabase::class.java,
                    "glass_note_db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
