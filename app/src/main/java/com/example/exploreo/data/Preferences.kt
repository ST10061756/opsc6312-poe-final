package com.example.exploreo.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore by preferencesDataStore(name = "exploreo_settings")

object PrefKeys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val MAP_TYPE = stringPreferencesKey("map_type") // Normal, Satellite, Terrain
    val TRAFFIC = booleanPreferencesKey("traffic_enabled")
    val IMAGE_QUALITY = stringPreferencesKey("image_quality") // High, Standard
    val BUDGET_TOTAL = doublePreferencesKey("budget_total")
    val BUDGET_SPENT = doublePreferencesKey("budget_spent")
    val PACKING_ITEMS = stringPreferencesKey("packing_items")
    val EXPENSES = stringPreferencesKey("planner_expenses")
}

class PreferencesRepository(private val context: Context) {
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[PrefKeys.DARK_MODE] ?: true }
    val language: Flow<String> = context.dataStore.data.map {
        val stored = it[PrefKeys.LANGUAGE]?.lowercase(Locale.ROOT)
        when (stored) {
            "english" -> "en"
            "afrikaans" -> "af"
            "zulu" -> "zu"
            else -> stored?.takeIf { code -> code in supportedLanguages } ?: defaultLanguage()
        }
    }
    val mapType: Flow<String> = context.dataStore.data.map { it[PrefKeys.MAP_TYPE] ?: "Normal" }
    val trafficEnabled: Flow<Boolean> = context.dataStore.data.map { it[PrefKeys.TRAFFIC] ?: true }
    val imageQuality: Flow<String> = context.dataStore.data.map { it[PrefKeys.IMAGE_QUALITY] ?: "High" }
    val budgetTotal: Flow<Double> = context.dataStore.data.map { it[PrefKeys.BUDGET_TOTAL] ?: 0.0 }
    val budgetSpent: Flow<Double> = context.dataStore.data.map { it[PrefKeys.BUDGET_SPENT] ?: 0.0 }
    val expenses: Flow<List<ExpenseItem>> = context.dataStore.data.map {
        parseExpenses(it[PrefKeys.EXPENSES])
    }
    val packingItems: Flow<List<PackingItem>> = context.dataStore.data.map {
        parsePackingItems(it[PrefKeys.PACKING_ITEMS])
    }
    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.DARK_MODE] = enabled
        }
    }
    suspend fun setLanguage(value: String) {
        context.dataStore.edit { prefs ->
            val normalized = value.lowercase(Locale.ROOT)
            prefs[PrefKeys.LANGUAGE] = if (normalized in supportedLanguages) normalized else defaultLanguage()
        }
    }
    suspend fun setMapType(value: String) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.MAP_TYPE] = value
        }
    }
    suspend fun setTrafficEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.TRAFFIC] = enabled
        }
    }
    suspend fun setImageQuality(value: String) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.IMAGE_QUALITY] = value
        }
    }
    suspend fun setBudgetTotal(total: Double) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.BUDGET_TOTAL] = total
            if ((prefs[PrefKeys.BUDGET_SPENT] ?: 0.0) > total) {
                prefs[PrefKeys.BUDGET_SPENT] = total
            }
        }
    }
    suspend fun logExpense(description: String, amount: Double) {
        context.dataStore.edit { prefs ->
            val current = prefs[PrefKeys.BUDGET_SPENT] ?: 0.0
            prefs[PrefKeys.BUDGET_SPENT] = (current + amount).coerceAtLeast(0.0)
            val expenses = parseExpenses(prefs[PrefKeys.EXPENSES]) + ExpenseItem(
                id = UUID.randomUUID().toString(),
                description = description,
                amount = amount
            )
            prefs[PrefKeys.EXPENSES] = encodeExpenses(expenses)
        }
    }
    suspend fun resetBudgetTracking() {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.BUDGET_SPENT] = 0.0
            prefs.remove(PrefKeys.EXPENSES)
        }
    }
    suspend fun updatePackingItems(items: List<PackingItem>) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.PACKING_ITEMS] = encodePackingItems(items)
        }
    }
    suspend fun clearPackedItems() {
        context.dataStore.edit { prefs ->
            val current = parsePackingItems(prefs[PrefKeys.PACKING_ITEMS])
            prefs[PrefKeys.PACKING_ITEMS] = encodePackingItems(current.filterNot { it.isPacked })
        }
    }
    suspend fun removeExpense(id: String) {
        context.dataStore.edit { prefs ->
            val remaining = parseExpenses(prefs[PrefKeys.EXPENSES]).filterNot { it.id == id }
            prefs[PrefKeys.EXPENSES] = encodeExpenses(remaining)
        }
    }
}

private val supportedLanguages = setOf("en", "af", "zu")

private fun defaultLanguage(): String {
    val system = Locale.getDefault().language.lowercase(Locale.ROOT)
    return if (system in supportedLanguages) system else "en"
}

private fun parsePackingItems(json: String?): List<PackingItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        List(array.length()) { idx ->
            val obj = array.getJSONObject(idx)
            PackingItem(
                id = obj.optString("id", UUID.randomUUID().toString()),
                name = obj.optString("name"),
                isPacked = obj.optBoolean("packed", false)
            )
        }
    }.getOrElse { emptyList() }
}

private fun encodePackingItems(items: List<PackingItem>): String {
    val array = JSONArray()
    items.forEach { item ->
        val obj = JSONObject()
        obj.put("id", item.id)
        obj.put("name", item.name)
        obj.put("packed", item.isPacked)
        array.put(obj)
    }
    return array.toString()
}

private fun parseExpenses(json: String?): List<ExpenseItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(json)
        List(array.length()) { idx ->
            val obj = array.getJSONObject(idx)
            ExpenseItem(
                id = obj.optString("id", UUID.randomUUID().toString()),
                description = obj.optString("description"),
                amount = obj.optDouble("amount", 0.0)
            )
        }
    }.getOrElse { emptyList() }
}

private fun encodeExpenses(items: List<ExpenseItem>): String {
    val array = JSONArray()
    items.forEach { item ->
        val obj = JSONObject()
        obj.put("id", item.id)
        obj.put("description", item.description)
        obj.put("amount", item.amount)
        array.put(obj)
    }
    return array.toString()
}


