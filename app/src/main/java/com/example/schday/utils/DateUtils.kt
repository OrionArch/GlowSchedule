package com.example.schday.utils

import android.content.Context
import java.util.*

object DateUtils {

    fun getCurrentWeek(startDateMillis: Long, totalWeeks: Int): Int {
        val now = System.currentTimeMillis()
        if (now < startDateMillis) return 1
        val diffMillis = now - startDateMillis
        val diffWeeks = (diffMillis / (7 * 24 * 60 * 60 * 1000)).toInt()
        val current = diffWeeks + 1
        return when {
            current > totalWeeks -> totalWeeks
            current < 1 -> 1
            else -> current
        }
    }

    fun getDayOfWeek(): Int {
        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_WEEK)
        return if (day == Calendar.SUNDAY) 7 else day - 1
    }

    fun parseActiveWeeks(activeWeeksStr: String): List<Int> {
        return activeWeeksStr.split(",").flatMap { part ->
            val trimmed = part.trim()
            val rangeParts = when {
                trimmed.contains("-") -> trimmed.split("-")
                trimmed.contains("~") -> trimmed.split("~")
                else -> null
            }
            if (rangeParts != null && rangeParts.size == 2) {
                val start = rangeParts[0].trim().toIntOrNull()
                val end = rangeParts[1].trim().toIntOrNull()
                if (start != null && end != null) {
                    if (start <= end) (start..end).toList() else (end..start).toList()
                } else {
                    emptyList()
                }
            } else {
                listOfNotNull(trimmed.toIntOrNull())
            }
        }
    }

    fun isWeekActive(activeWeeksStr: String, week: Int): Boolean {
        return parseActiveWeeks(activeWeeksStr).contains(week)
    }

    fun formatPeriodTime(startTime: String, endTime: String): String {
        return "$startTime-$endTime"
    }

    /**
     * Parses a "HH:mm" string into a validated (hour, minute) pair, or null if malformed or
     * out of range. Pure (no Android deps) so it is unit-testable. Used by alarm scheduling
     * so a stray period-time value can never crash the whole day's reminders.
     */
    fun parseHourMinuteOrNull(timeStr: String): Pair<Int, Int>? {
        val parts = timeStr.split(":")
        if (parts.size != 2) return null
        val hour = parts[0].trim().toIntOrNull() ?: return null
        val minute = parts[1].trim().toIntOrNull() ?: return null
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour to minute
    }

    /**
     * Converts a "HH:mm" string into minutes-of-day, or 0 if it cannot be parsed. Pure and
     * unit-testable; mirrors HomeTab's countdown helper so the two never drift in behavior.
     */
    fun timeStringToMinutes(timeStr: String): Int {
        val parts = timeStr.split(":")
        if (parts.size != 2) return 0
        val hour = parts[0].toIntOrNull() ?: 0
        val minute = parts[1].toIntOrNull() ?: 0
        return hour * 60 + minute
    }

    fun getDayName(context: Context, dayOfWeek: Int): String {
        val names = context.resources.getStringArray(com.example.schday.R.array.day_of_week_names)
        val index = dayOfWeek - 1
        return if (index in names.indices) names[index] else ""
    }

    fun triggerHapticFeedback(context: android.content.Context, milliseconds: Long = 30) {
        try {
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(android.os.VibrationEffect.createOneShot(milliseconds, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(milliseconds)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
