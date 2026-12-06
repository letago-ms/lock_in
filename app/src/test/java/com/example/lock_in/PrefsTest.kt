package com.example.lock_in

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrefsTest {
    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun firstUnlockInMorningWindowTriggersWithoutIdleRequirement() {
        assertTrue(Prefs.shouldTriggerMorning(at(2026, 12, 6, 6), null, utc))
    }

    @Test
    fun onlyFirstMorningUnlockTriggersEachDay() {
        val unlock = at(2026, 12, 6, 7)
        val dayKey = Prefs.morningDayKey(unlock, utc)
        assertFalse(Prefs.shouldTriggerMorning(at(2026, 12, 6, 11), dayKey, utc))
        assertTrue(Prefs.shouldTriggerMorning(at(2026, 12, 7, 7), dayKey, utc))
    }

    @Test
    fun unlockBeforeMorningWindowDoesNotTrigger() {
        assertFalse(Prefs.shouldTriggerMorning(at(2026, 12, 6, 5, 59), null, utc))
    }

    @Test
    fun unlockAtNoonIsOutsideMorningWindow() {
        assertFalse(Prefs.shouldTriggerMorning(at(2026, 12, 6, 12), null, utc))
    }

    @Test
    fun eveningLockOnlyRunsForFifteenMinutes() {
        val start = at(2026, 12, 6, 22)
        assertTrue(Prefs.eveningLockUntil(start, utc) > start)
        assertTrue(Prefs.eveningLockUntil(start, utc) - start == 15L * 60L * 1000L)
        assertFalse(Prefs.eveningLockUntil(at(2026, 12, 6, 22, 15), utc) > at(2026, 12, 6, 22, 15))
    }

    private fun at(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int = 0
    ): Long = Calendar.getInstance(utc).apply {
        set(year, month - 1, day, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
