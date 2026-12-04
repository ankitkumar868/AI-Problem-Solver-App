
package com.example.aiproblemsolving

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HistoryItem(
    val id: Long,
    val category: String,
    val question: String,
    val answer: String,
    val timestamp: Long
)

object HistoryManager {

    private const val PREF_NAME = "AI_PROBLEM_SOLVER_HISTORY"
    private const val KEY_HISTORY = "history_data"
    private const val MAX_HISTORY = 500

    fun saveHistory(
        context: Context,
        category: String,
        question: String,
        answer: String
    ) {
        if (question.isBlank() || answer.isBlank()) return

        val preferences = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val oldData = preferences.getString(KEY_HISTORY, "[]")
        val historyArray = try {
            JSONArray(oldData)
        } catch (e: Exception) {
            JSONArray()
        }

        val newItem = JSONObject().apply {
            put("id", System.currentTimeMillis())
            put("category", category)
            put("question", question)
            put("answer", answer)
            put("timestamp", System.currentTimeMillis())
        }

        historyArray.put(newItem)

        // Keep only the latest 500 records
        val updatedArray = JSONArray()
        val startIndex = (historyArray.length() - MAX_HISTORY)
            .coerceAtLeast(0)

        for (i in startIndex until historyArray.length()) {
            updatedArray.put(historyArray.getJSONObject(i))
        }

        preferences.edit()
            .putString(KEY_HISTORY, updatedArray.toString())
            .apply()
    }

    fun getHistory(context: Context): List<HistoryItem> {

        val preferences = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val historyArray = try {
            JSONArray(preferences.getString(KEY_HISTORY, "[]"))
        } catch (e: Exception) {
            JSONArray()
        }

        val historyList = mutableListOf<HistoryItem>()

        for (i in 0 until historyArray.length()) {
            val item = historyArray.optJSONObject(i) ?: continue

            historyList.add(
                HistoryItem(
                    id = item.optLong("id"),
                    category = item.optString("category"),
                    question = item.optString("question"),
                    answer = item.optString("answer"),
                    timestamp = item.optLong("timestamp")
                )
            )
        }

        return historyList.sortedByDescending { it.timestamp }
    }

    fun deleteHistory(context: Context, id: Long) {

        val preferences = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val oldArray = try {
            JSONArray(preferences.getString(KEY_HISTORY, "[]"))
        } catch (e: Exception) {
            JSONArray()
        }

        val updatedArray = JSONArray()

        for (i in 0 until oldArray.length()) {
            val item = oldArray.optJSONObject(i) ?: continue

            if (item.optLong("id") != id) {
                updatedArray.put(item)
            }
        }

        preferences.edit()
            .putString(KEY_HISTORY, updatedArray.toString())
            .apply()
    }

    fun clearHistory(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_HISTORY)
            .apply()
    }
}
