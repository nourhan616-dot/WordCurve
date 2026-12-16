package com.example.wordcurve.dashboard.domain

import com.example.wordcurve.dashboard.data.LogRow
import com.example.wordcurve.dashboard.data.WordRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class StatsCalculatorTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val now = Calendar.getInstance(utc).apply { clear(); set(2026, Calendar.MARCH, 10, 12, 0, 0) }.timeInMillis
    private val hour = 3_600_000L
    private val day = 24 * hour

    private fun word(id: Long, stage: Int, next: Long = 0, ok: Int = 0, bad: Int = 0) =
        WordRow(id, "w$id", "m$id", stage, next, ok, bad)

    @Test
    fun countsStagesDueAndMastered() {
        val words = listOf(word(1, 0), word(2, 3, now - 1), word(3, 3, now + hour), word(4, 8, now - 1))
        val s = StatsCalculator.compute(words, emptyList(), now, utc)
        assertEquals(4, s.total)
        assertEquals(1, s.newCount)
        assertEquals(2, s.dueNow)     // stage 3 已到期 + stage 8 已到期
        assertEquals(1, s.mastered)
        assertEquals(2, s.stageCounts[3])
    }

    @Test
    fun accuracy_nullWhenNoLogs_otherwiseRatio() {
        assertNull(StatsCalculator.compute(emptyList(), emptyList(), now, utc).accuracy)
        val logs = listOf(LogRow(1, now, true), LogRow(1, now, true), LogRow(1, now, false), LogRow(1, now, true))
        assertEquals(0.75, StatsCalculator.compute(emptyList(), logs, now, utc).accuracy!!, 1e-9)
    }

    @Test
    fun logsAreBucketedByCalendarDay_andOldOnesIgnored() {
        val logs = listOf(
            LogRow(1, now - 3 * hour, true),        // 今天 09:00
            LogRow(1, now - 2 * hour, false),       // 今天 10:00
            LogRow(1, now - 13 * hour, true),       // 昨天 23:00
            LogRow(1, now - 20 * day, true)         // 超出 14 天，忽略
        )
        val r = StatsCalculator.compute(emptyList(), logs, now, utc).recentDays
        assertEquals(14, r.size)
        assertEquals(DayCount(10, 1, 1), r.last())
        assertEquals(DayCount(9, 1, 0), r[12])
        assertEquals(3, r.sumOf { it.total })
    }

    @Test
    fun weakWords_sortedByWrongCount_top5() {
        val words = (1..7).map { word(it.toLong(), 1, ok = 1, bad = it) } + word(99, 1, ok = 5, bad = 0)
        val weak = StatsCalculator.compute(words, emptyList(), now, utc).weakWords
        assertEquals(listOf(7L, 6L, 5L, 4L, 3L), weak.map { it.id })
    }
}
