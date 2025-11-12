package com.example.exploreo.journal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TravelJournalDao {

    @Query("SELECT * FROM journal_entries ORDER BY visitedAt DESC")
    fun observeEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entries: List<JournalEntryEntity>)

    @Query("SELECT * FROM journal_entries WHERE synced = 0")
    suspend fun pendingEntries(): List<JournalEntryEntity>

    @Query("SELECT * FROM journal_entries WHERE localId = :localId")
    suspend fun getEntry(localId: String): JournalEntryEntity?

    @Query("UPDATE journal_entries SET synced = :synced, remoteUpdatedAt = :updatedAt WHERE localId = :localId")
    suspend fun markSynced(localId: String, synced: Boolean, updatedAt: Long)

    @Query("DELETE FROM journal_entries WHERE localId = :localId")
    suspend fun delete(localId: String)
}


