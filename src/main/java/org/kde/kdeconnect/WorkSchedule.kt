package org.kde.kdeconnect

import android.content.Context
import androidx.preference.PreferenceManager
import java.util.Calendar

object WorkSchedule {

    const val MODE = "work_schedule_mode"
    const val START = "work_schedule_start"
    const val END = "work_schedule_end"
    const val DAYS = "work_schedule_days"

    val defaultDays = setOf("2", "3", "4", "5", "6")

    const val FILTER_INCOMING = "work_schedule_filter_incoming"

    fun allowIncomingNotifications(context: Context): Boolean {
        val prefs = PreferenceManager
            .getDefaultSharedPreferences(context)

        if (!prefs.getBoolean(FILTER_INCOMING, true)) {
            return true
        }

        if (prefs.getString(MODE, "always") != "scheduled") {
            return true
        }

        return isVisible(context)
    }

    fun isVisible(context: Context): Boolean {
        val prefs = PreferenceManager
            .getDefaultSharedPreferences(context)

        when (prefs.getString(MODE, "always")) {
            "never" -> return false
            "scheduled" -> Unit
            else -> return true
        }

        val now = Calendar.getInstance()
        val day = now.get(Calendar.DAY_OF_WEEK)
        val minute = now.get(Calendar.HOUR_OF_DAY) * 60 +
            now.get(Calendar.MINUTE)

        val start = prefs.getInt(START, 540)
        val end = prefs.getInt(END, 1080)
        val days = prefs.getStringSet(DAYS, defaultDays)
            ?: defaultDays

        if (start == end) return day.toString() in days

        if (start < end) {
            return day.toString() in days &&
                minute >= start && minute < end
        }

        val previousDay = if (day == 1) 7 else day - 1

        return (day.toString() in days && minute >= start) ||
            (previousDay.toString() in days && minute < end)
    }
}
