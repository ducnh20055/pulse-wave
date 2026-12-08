package com.example.pulsewave.data

import android.content.Context
import android.content.SharedPreferences

class SearchHistoryManager(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("pulsewave_search_history", Context.MODE_PRIVATE)

    fun getHistory(): List<String> {
        val raw = prefs.getString("history_set", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|||").filter { it.isNotBlank() }
    }

    fun addQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        val current = getHistory().toMutableList()
        current.removeIf { it.equals(trimmed, ignoreCase = true) }
        current.add(0, trimmed)
        val limited = current.take(15)
        prefs.edit().putString("history_set", limited.joinToString("|||")).apply()
    }

    fun removeQuery(query: String) {
        val current = getHistory().toMutableList()
        current.removeIf { it.equals(query, ignoreCase = true) }
        prefs.edit().putString("history_set", current.joinToString("|||")).apply()
    }

    fun clearHistory() {
        prefs.edit().remove("history_set").apply()
    }
}
