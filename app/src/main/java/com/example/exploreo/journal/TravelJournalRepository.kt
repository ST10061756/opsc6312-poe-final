package com.example.exploreo.journal

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class TravelJournalRepository(
    context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val dao = TravelJournalDatabase.getInstance(context).journalDao()

    fun observeEntries(): Flow<List<JournalEntry>> =
        dao.observeEntries().map { list -> list.map { it.toModel() } }

    suspend fun addEntry(entry: JournalEntryEntity) {
        withContext(Dispatchers.IO) { dao.upsert(entry) }
    }

    suspend fun deleteEntry(localId: String) {
        withContext(Dispatchers.IO) { dao.delete(localId) }
    }

    suspend fun syncWithRemote() {
        withContext(Dispatchers.IO) {
            val user = auth.currentUser ?: return@withContext
            val collection = firestore.collection("users")
                .document(user.uid)
                .collection("journalEntries")

            val pending = dao.pendingEntries()
            for (entry in pending) {
                val payload = hashMapOf(
                    "title" to entry.title,
                    "notes" to entry.notes,
                    "mood" to entry.mood,
                    "visitedAt" to entry.visitedAt,
                    "latitude" to entry.latitude,
                    "longitude" to entry.longitude,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                collection.document(entry.localId).set(payload).await()
                dao.markSynced(entry.localId, true, System.currentTimeMillis())
            }

            val remoteSnapshot = collection.get().await()
            val remoteEntities = remoteSnapshot.documents.mapNotNull { doc ->
                val title = doc.getString("title") ?: return@mapNotNull null
                JournalEntryEntity(
                    localId = doc.id,
                    title = title,
                    notes = doc.getString("notes").orEmpty(),
                    mood = doc.getString("mood").orEmpty(),
                    visitedAt = doc.getLong("visitedAt") ?: System.currentTimeMillis(),
                    latitude = doc.getDouble("latitude"),
                    longitude = doc.getDouble("longitude"),
                    synced = true,
                    remoteUpdatedAt = System.currentTimeMillis()
                )
            }
            if (remoteEntities.isNotEmpty()) {
                dao.upsert(remoteEntities)
            }
        }
    }
}


