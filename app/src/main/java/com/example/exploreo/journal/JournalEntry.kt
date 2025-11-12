package com.example.exploreo.journal

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val localId: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String,
    val mood: String,
    val visitedAt: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val synced: Boolean = false,
    val remoteUpdatedAt: Long = 0L
)

data class JournalEntry(
    val localId: String,
    val title: String,
    val notes: String,
    val mood: String,
    val visitedAt: Long,
    val latitude: Double?,
    val longitude: Double?,
    val synced: Boolean
)

fun JournalEntryEntity.toModel(): JournalEntry =
    JournalEntry(
        localId = localId,
        title = title,
        notes = notes,
        mood = mood,
        visitedAt = visitedAt,
        latitude = latitude,
        longitude = longitude,
        synced = synced
    )


