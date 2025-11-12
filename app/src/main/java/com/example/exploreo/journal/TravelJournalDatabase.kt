package com.example.exploreo.journal

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [JournalEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TravelJournalDatabase : RoomDatabase() {

    abstract fun journalDao(): TravelJournalDao

    companion object {
        @Volatile
        private var INSTANCE: TravelJournalDatabase? = null

        fun getInstance(context: Context): TravelJournalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TravelJournalDatabase::class.java,
                    "travel_journal.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}


