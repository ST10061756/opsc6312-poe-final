package com.example.exploreo.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploreo.data.ExpenseItem
import com.example.exploreo.data.PackingItem
import com.example.exploreo.data.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class PlannerUiState(
    val budgetTotal: Double = 0.0,
    val budgetSpent: Double = 0.0,
    val expenses: List<ExpenseItem> = emptyList(),
    val packingItems: List<PackingItem> = emptyList()
)

class PlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> =
        combine(
            repository.budgetTotal,
            repository.budgetSpent,
            repository.expenses,
            repository.packingItems
        ) { total, spent, expenses, packing ->
            PlannerUiState(
                budgetTotal = total,
                budgetSpent = spent,
                expenses = expenses,
                packingItems = packing
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlannerUiState())

    fun setBudgetTotal(value: Double) {
        viewModelScope.launch {
            repository.setBudgetTotal(value)
        }
    }

    fun logExpense(description: String, amount: Double) {
        viewModelScope.launch {
            repository.logExpense(description.ifBlank { "Expense" }, amount)
        }
    }

    fun resetBudget() {
        viewModelScope.launch {
            repository.resetBudgetTracking()
        }
    }

    fun removeExpense(id: String) {
        viewModelScope.launch {
            repository.removeExpense(id)
        }
    }

    fun addPackingItem(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val current = uiState.value.packingItems.toMutableList()
            current += PackingItem(id = UUID.randomUUID().toString(), name = name.trim(), isPacked = false)
            repository.updatePackingItems(current)
        }
    }

    fun togglePacking(id: String) {
        viewModelScope.launch {
            val updated = uiState.value.packingItems.map { item ->
                if (item.id == id) item.copy(isPacked = !item.isPacked) else item
            }
            repository.updatePackingItems(updated)
        }
    }

    fun clearPacked() {
        viewModelScope.launch {
            repository.clearPackedItems()
        }
    }
}


