package com.projeto180.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Storage {
    private fun prefs(context: Context) = context.getSharedPreferences("projeto180_data", Context.MODE_PRIVATE)
    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun isChallengeStarted(context: Context) = prefs(context).contains("start_date")
    fun startDate(context: Context): String? = prefs(context).getString("start_date", null)
    fun startChallenge(context: Context) { prefs(context).edit().putString("start_date", today()).apply() }

    fun taskDone(context: Context, index: Int): Boolean =
        taskDoneOnDate(context, today(), index)

    fun taskDoneOnDate(context: Context, date: String, index: Int): Boolean =
        prefs(context).getBoolean("task_${date}_$index", false)

    fun scoreForDate(context: Context, date: String): Int =
        (RoutineData.tasks.indices.count { taskDoneOnDate(context, date, it) } * 100 / RoutineData.tasks.size)

    fun recentDates(days: Int): List<String> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return (0 until days).map { offset ->
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -offset)
            fmt.format(cal.time)
        }
    }

    fun setTaskDone(context: Context, index: Int, done: Boolean) {
        prefs(context).edit().putBoolean("task_${today()}_$index", done).apply()
    }

    fun exerciseDone(context: Context, workout: String, index: Int): Boolean =
        prefs(context).getBoolean("exercise_${today()}_${workout}_$index", false)
    fun setExerciseDone(context: Context, workout: String, index: Int, done: Boolean) {
        prefs(context).edit().putBoolean("exercise_${today()}_${workout}_$index", done).apply()
    }

    fun saveWeight(context: Context, value: String) {
        val clean = value.replace(",", ".").toFloatOrNull() ?: return
        val p = prefs(context)
        val old = p.getString("weights", "") ?: ""
        val entry = "${today()}|$clean"
        val newValue = (old.split(";").filter { it.isNotBlank() && !it.startsWith("${today()}|") } + entry).takeLast(90).joinToString(";")
        p.edit().putString("weights", newValue).apply()
    }

    fun weights(context: Context): List<Pair<String, String>> =
        (prefs(context).getString("weights", "") ?: "").split(";").filter { it.contains("|") }
            .map { it.substringBefore("|") to it.substringAfter("|") }.asReversed()

    fun alarmsEnabled(context: Context) = prefs(context).getBoolean("alarms_enabled", false)
    fun setAlarmsEnabled(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean("alarms_enabled", enabled).apply() }

    fun dayNumber(context: Context): Int {
        val start = startDate(context) ?: return 0
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val first = sdf.parse(start) ?: return 0
            (((System.currentTimeMillis() - first.time) / 86400000L).toInt() + 1).coerceIn(1, 180)
        } catch (_: Exception) { 0 }
    }

    fun completedCount(context: Context): Int =
        RoutineData.tasks.indices.count { taskDone(context, it) }

    fun dailyPercent(context: Context): Int =
        (completedCount(context) * 100 / RoutineData.tasks.size)
}
