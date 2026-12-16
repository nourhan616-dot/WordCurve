package com.example.wordcurve.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {
    private fun at(hour: Int, minute: Int) = Calendar.getInstance().apply {
        set(2026, Calendar.MARCH, 10, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }

    @Test
    fun targetLaterToday_returnsDifference() {
        assertEquals(2 * 60 * 60_000L, ReminderScheduler.millisUntil(20, 0, at(18, 0)))
    }

    @Test
    fun targetAlreadyPassed_rollsToTomorrow() {
        assertEquals(22 * 60 * 60_000L, ReminderScheduler.millisUntil(20, 0, at(22, 0)))
    }

    @Test
    fun alwaysWithinOneDay() {
        val d = ReminderScheduler.millisUntil(8, 30, at(8, 30))
        assertTrue(d in 1..24 * 60 * 60_000L)
    }
}
