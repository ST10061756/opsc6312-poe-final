package com.example.exploreo.screens

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exploreo.R
import com.example.exploreo.journal.JournalEntry
import com.example.exploreo.journal.JournalEvent
import com.example.exploreo.journal.JournalSyncWorker
import com.example.exploreo.journal.TravelJournalViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
    viewModel: TravelJournalViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showDialog by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refreshFromRemote()
        JournalSyncWorker.ensurePeriodic(context)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                JournalEvent.Saved -> snackbarHostState.showSnackbar(context.getString(R.string.journal_message_saved))
                JournalEvent.Deleted -> snackbarHostState.showSnackbar(context.getString(R.string.journal_message_deleted))
                is JournalEvent.Error -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(id = R.string.journal_add_entry))
            }
        }
    ) { padding ->
        JournalContent(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            entries = uiState.entries,
            isSyncing = uiState.isSyncing,
            onDelete = viewModel::delete,
            onAddClicked = { showDialog = true }
        )
    }

    if (showDialog) {
        AddJournalEntryDialog(
            onDismiss = { showDialog = false },
            snackbarHostState = snackbarHostState,
            onSave = { title, notes, mood, lat, lon ->
                viewModel.addEntry(
                    title = title,
                    notes = notes,
                    mood = mood,
                    visitedAt = System.currentTimeMillis(),
                    latitude = lat,
                    longitude = lon
                )
                showDialog = false
            }
        )
    }
}

@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun JournalContent(
    modifier: Modifier = Modifier,
    entries: List<JournalEntry>,
    isSyncing: Boolean,
    onDelete: (String) -> Unit,
    onAddClicked: () -> Unit
) {
    Column(modifier.padding(16.dp)) {
        Header(isSyncing = isSyncing)
        Spacer(modifier = Modifier.height(16.dp))
        if (entries.isEmpty()) {
            EmptyState(onAdd = onAddClicked)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f, fill = true)
            ) {
                items(entries, key = { it.localId }) { entry ->
                    JournalEntryCard(entry = entry, onDelete = onDelete)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onAddClicked,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(text = stringResource(id = R.string.journal_add_entry))
        }
    }
}

@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AddJournalEntryDialog(
    onDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onSave: (String, String, String, Double?, Double?) -> Unit
) {
    val context = LocalContext.current
    val fusedClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val scope = rememberCoroutineScope()
    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)

    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("Inspired") }
    var latitudeText by remember { mutableStateOf("") }
    var longitudeText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(id = R.string.journal_add_entry)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(id = R.string.journal_entry_title_label)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(id = R.string.journal_entry_note_label)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(id = R.string.journal_entry_mood_label),
                    style = MaterialTheme.typography.titleSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MoodChip(
                        selected = mood == "Inspired",
                        label = stringResource(id = R.string.journal_entry_mood_inspired),
                        onClick = { mood = "Inspired" }
                    )
                    MoodChip(
                        selected = mood == "Relaxed",
                        label = stringResource(id = R.string.journal_entry_mood_relaxed),
                        onClick = { mood = "Relaxed" }
                    )
                    MoodChip(
                        selected = mood == "Adventurous",
                        label = stringResource(id = R.string.journal_entry_mood_adventurous),
                        onClick = { mood = "Adventurous" }
                    )
                }
                OutlinedTextField(
                    value = latitudeText,
                    onValueChange = { latitudeText = it },
                    label = { Text(stringResource(id = R.string.journal_entry_location_label)) },
                    placeholder = { Text("Latitude") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = longitudeText,
                    onValueChange = { longitudeText = it },
                    placeholder = { Text("Longitude") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = {
                        if (!locationPermission.status.isGranted) {
                            locationPermission.launchPermissionRequest()
                        } else {
                            fusedClient.lastLocation.addOnSuccessListener { location ->
                                if (location != null) {
                                    latitudeText = location.latitude.toString()
                                    longitudeText = location.longitude.toString()
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(context.getString(R.string.map_permission_needed))
                                    }
                                }
                            }
                        }
                    }
                ) {
                    Text(text = stringResource(id = R.string.journal_entry_use_current_location))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val latitude = latitudeText.toDoubleOrNull()
                    val longitude = longitudeText.toDoubleOrNull()
                    onSave(title, notes, mood, latitude, longitude)
                }
            ) {
                Text(stringResource(id = R.string.journal_entry_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.journal_entry_cancel))
            }
        }
    )
}

@Composable
private fun MoodChip(selected: Boolean, label: String, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            labelColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

@Composable
private fun Header(isSyncing: Boolean) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(id = R.string.journal_title),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
        Text(
            text = if (isSyncing) stringResource(id = R.string.journal_syncing) else stringResource(id = R.string.journal_empty_state),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyState(onAdd: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
                    )
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(id = R.string.journal_empty_state),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Button(onClick = onAdd) {
            Text(text = stringResource(id = R.string.journal_add_entry))
        }
    }
}

@Composable
private fun JournalEntryCard(entry: JournalEntry, onDelete: (String) -> Unit) {
    val dateFormatter = remember {
        SimpleDateFormat("EEE, d MMM yyyy • HH:mm", Locale.getDefault())
    }
    androidx.compose.material3.Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = { onDelete(entry.localId) }) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(id = R.string.journal_entry_delete))
                }
            }
            if (entry.notes.isNotBlank()) {
                Text(
                    text = entry.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MoodBadge(text = entry.mood)
                val statusLabel = if (entry.synced) R.string.journal_entry_synced else R.string.journal_entry_pending
                StatusPill(text = stringResource(id = statusLabel), synced = entry.synced)
            }
            Text(
                text = dateFormatter.format(Date(entry.visitedAt)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (entry.latitude != null && entry.longitude != null) {
                Text(
                    text = "${entry.latitude}, ${entry.longitude}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MoodBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun StatusPill(text: String, synced: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (synced) MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
            )
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (synced) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
        )
    }
}


