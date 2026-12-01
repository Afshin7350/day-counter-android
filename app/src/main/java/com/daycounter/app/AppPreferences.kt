package com.daycounter.app

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("DayCounter", Context.MODE_PRIVATE)

    fun getStartDate(): Long {
        if (!prefs.contains("start_date")) {
            val now = System.currentTimeMillis()
            prefs.edit().putLong("start_date", now).apply()
            return now
        }
        return prefs.getLong("start_date", System.currentTimeMillis())
    }

    fun getStartNumber(): Int = prefs.getInt("start_number", 0)

    fun getDaysElapsed(): Int {
        val startDate = getStartDate()
        val now = System.currentTimeMillis()
        val diffMs = now - startDate
        val diffDays = TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
        return diffDays + getStartNumber()
    }

    fun getGoal(): Int = prefs.getInt("goal", 0)

    fun setGoal(goal: Int) {
        prefs.edit().putInt("goal", goal).apply()
    }

    fun reset(startNumber: Int) {
        prefs.edit()
            .putLong("start_date", System.currentTimeMillis())
            .putInt("start_number", startNumber)
            .apply()
    }

    fun addToHistory(days: Int, goalReached: Boolean, goal: Int) {
        val history = getHistoryJson()
        val entry = JSONObject().apply {
            put("days", days)
            put("goal_reached", goalReached)
            put("goal", goal)
            put("timestamp", System.currentTimeMillis())
        }
        history.put(entry)
        prefs.edit().putString("history", history.toString()).apply()
    }

    private fun getHistoryJson(): JSONArray {
        val str = prefs.getString("history", "[]") ?: "[]"
        return try { JSONArray(str) } catch (e: Exception) { JSONArray() }
    }

    fun getHistory(): List<HistoryItem> {
        val json = getHistoryJson()
        val list = mutableListOf<HistoryItem>()
        for (i in json.length() - 1 downTo 0) {
            val obj = json.getJSONObject(i)
            list.add(
                HistoryItem(
                    days = obj.getInt("days"),
                    goalReached = obj.getBoolean("goal_reached"),
                    goal = obj.getInt("goal"),
                    timestamp = obj.getLong("timestamp")
                )
            )
        }
        return list
    }
}

data class HistoryItem(
    val days: Int,
    val goalReached: Boolean,
    val goal: Int,
    val timestamp: Long
)
