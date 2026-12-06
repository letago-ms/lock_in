package com.example.lock_in

import java.util.Calendar
import java.util.TimeZone

object Prefs {
    const val YOUVERSION_PACKAGE = "com.sirma.mobile.bible.android"
    const val MORNING_WINDOW_START_HOUR = 6
    const val MORNING_WINDOW_END_HOUR = 12
    const val EVENING_START_HOUR = 22
    const val LOCK_MINUTES = 15

    const val PREFERENCES_NAME = "focus_prefs"
    const val MORNING_LOCK_UNTIL = "morning_lock_until"
    const val MORNING_LOCK_DAY = "morning_lock_day"

    private const val MINUTE_MILLIS = 60L * 1000L

    fun shouldTriggerMorning(
        unlockAt: Long,
        lastTriggeredDay: String?,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val unlock = Calendar.getInstance(timeZone).apply {
            timeInMillis = unlockAt
        }
        val hour = unlock.get(Calendar.HOUR_OF_DAY)
        return hour in MORNING_WINDOW_START_HOUR until MORNING_WINDOW_END_HOUR &&
            morningDayKey(unlock) != lastTriggeredDay
    }

    fun morningDayKey(
        unlockAt: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String = morningDayKey(Calendar.getInstance(timeZone).apply {
        timeInMillis = unlockAt
    })

    fun eveningLockUntil(
        now: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val start = Calendar.getInstance(timeZone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, EVENING_START_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = start + LOCK_MINUTES * MINUTE_MILLIS
        return if (now >= start && now < end) end else now
    }

    fun nextEveningStart(
        now: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val start = Calendar.getInstance(timeZone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, EVENING_START_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }
        return start.timeInMillis
    }

    private fun morningDayKey(calendar: Calendar): String =
        "${calendar.get(Calendar.ERA)}-${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.DAY_OF_YEAR)}"
}
