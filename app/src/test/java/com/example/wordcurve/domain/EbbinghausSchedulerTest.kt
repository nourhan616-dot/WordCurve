package com.example.wordcurve.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EbbinghausSchedulerTest {
    private val now = 1_000_000_000L
    private val minute = 60_000L
    private val day = 24 * 60 * minute

    @Test
    fun newWordCorrect_goesToStage1_after5Minutes() {
        val r = EbbinghausScheduler.next(0, true, now)
        assertEquals(1, r.stage)
        assertEquals(now + 5 * minute, r.nextReviewAt)
    }

    @Test
    fun correctAnswers_followIntervalTable() {
        var stage = 0
        for (expected in 1..8) {
            val r = EbbinghausScheduler.next(stage, true, now)
            assertEquals(expected, r.stage)
            assertEquals(now + EbbinghausScheduler.INTERVALS[expected], r.nextReviewAt)
            stage = r.stage
        }
    }

    @Test
    fun stageNeverExceedsMastered_andLongTermIs30Days() {
        val r = EbbinghausScheduler.next(8, true, now)
        assertEquals(8, r.stage)
        assertEquals(now + 30 * day, r.nextReviewAt)
    }

    @Test
    fun wrongAnswer_demotesByTwo_butNotBelowOne() {
        assertEquals(3, EbbinghausScheduler.next(5, false, now).stage)
        assertEquals(1, EbbinghausScheduler.next(2, false, now).stage)
        assertEquals(1, EbbinghausScheduler.next(0, false, now).stage)
        assertEquals(now + 5 * minute, EbbinghausScheduler.next(6, false, now).nextReviewAt)
    }

    @Test
    fun isDue_onlyForLearnedWordsWhoseTimeHasCome() {
        assertFalse(EbbinghausScheduler.isDue(0, 0, now))       // 新词不算到期
        assertTrue(EbbinghausScheduler.isDue(2, now - 1, now))
        assertTrue(EbbinghausScheduler.isDue(2, now, now))
        assertFalse(EbbinghausScheduler.isDue(2, now + 1, now))
    }

    @Test
    fun retention_is90PercentAtScheduledTime_andDecays() {
        val last = now
        val interval = EbbinghausScheduler.INTERVALS[3]
        val atDue = EbbinghausScheduler.retention(3, last, last + interval)!!
        assertEquals(0.9, atDue, 1e-9)
        val later = EbbinghausScheduler.retention(3, last, last + 3 * interval)!!
        assertTrue(later < atDue)
        assertEquals(1.0, EbbinghausScheduler.retention(3, last, last)!!, 1e-9)
    }

    @Test
    fun retention_nullForNewWords() {
        assertNull(EbbinghausScheduler.retention(0, 0, now))
        assertNotNull(EbbinghausScheduler.retention(1, now, now))
    }
}
