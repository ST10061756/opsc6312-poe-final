package com.example.exploreo.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploreo.R
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val isSyncing: Boolean = false
)

sealed class JournalEvent {
    data class Error(val message: String) : JournalEvent()
    object Saved : JournalEvent()
    object Deleted : JournalEvent()
}

class TravelJournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TravelJournalRepository(application.applicationContext)
    private val context = application.applicationContext

    private val _uiState = MutableStateFlow(JournalUiState())
    val uiState: StateFlow<JournalUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<JournalEvent>()
    val events = _events.asSharedFlow()

    val entries: StateFlow<List<JournalEntry>> =
        repository.observeEntries()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            entries.collect { list ->
                _uiState.update { current -> current.copy(entries = list) }
            }
        }
    }

    fun refreshFromRemote() {
        viewModelScope.launch {
            sync()
        }
    }

    fun delete(localId: String) {
        viewModelScope.launch {
            repository.deleteEntry(localId)
            _events.emit(JournalEvent.Deleted)
            JournalSyncWorker.enqueueOneTime(context)
        }
    }

    fun addEntry(
        title: String,
        notes: String,
        mood: String,
        visitedAt: Long,
        latitude: Double?,
        longitude: Double?
    ) {
        if (title.isBlank()) {
            viewModelScope.launch {
                val message = context.getString(R.string.journal_error_title_required)
                _events.emit(JournalEvent.Error(message))
            }
            return
        }
        val entity = JournalEntryEntity(
            title = title.trim(),
            notes = notes.trim(),
            mood = mood,
            visitedAt = visitedAt,
            latitude = latitude,
            longitude = longitude,
            synced = false,
            remoteUpdatedAt = 0L
        )
        viewModelScope.launch {
            repository.addEntry(entity)
            _events.emit(JournalEvent.Saved)
            JournalSyncWorker.enqueueOneTime(context)
        }
    }

    private suspend fun sync() {
        _uiState.update { it.copy(isSyncing = true) }
        try {
            repository.syncWithRemote()
        } catch (error: Exception) {
            val message = error.localizedMessage ?: context.getString(R.string.auth_error_unknown)
            _events.emit(JournalEvent.Error(message))
        } finally {
            _uiState.update { it.copy(isSyncing = false) }
        }
    }
}


