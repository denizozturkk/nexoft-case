package com.example.nexoft_case.data.local

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject

class SearchHistoryManager @Inject constructor(
    private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val key = "search_history"

    fun saveHistory(history: List<String>) {
        val jsonString = gson.toJson(history)
        prefs.edit().putString(key, jsonString).apply()
    }

    fun getHistory(): List<String> {
        val jsonString = prefs.getString(key, null) ?: return emptyList()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(jsonString, type)
    }
}