package com.example.wordcurve.dashboard.domain

import com.example.wordcurve.dashboard.data.LogRow
import com.example.wordcurve.dashboard.data.WordRow
import java.util.Calendar
import java.util.TimeZone

data class DayCount(val dayOfMonth: Int, val correct: Int, val wrong: Int) {
    val total: Int get() = correct + wrong
}

data class DashboardStats(
    val total: Int,
    val newCount: Int,
    val dueNow: Int,
    val mastered: Int,
    val stageCounts: List<Int>,     // 下标 0..8 对应 stage
    val totalReviews: Int,
    val accuracy: Double?,          // 没有任何复习记录时为 null
    val recentDays: List<DayCount>, // 最近 N 天，最旧在前、今天在最后
    val weakWords: List<WordRow>    // 易错词 Top 5
)

object StatsCalculator {
    const val MASTERED_STAGE = 8

    fun compute(
        words: List<WordRow>,
        logs: List<LogRow>,
        now: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault(),
        days: Int = 14
    ): DashboardStats {
        val stageCounts = MutableList(MASTERED_STAGE + 1) { 0 }
        words.forEach { stageCounts[it.stage.coerceIn(0, MASTERED_STAGE)]++ }

        return DashboardStats(
            total = words.size,
            newCount = stageCounts[0],
            dueNow = words.count { it.stage > 0 && it.nextReviewAt <= now },
            mastered = stageCounts[MASTERED_STAGE],
            stageCounts = stageCounts,
            totalReviews = logs.size,
            accuracy = if (logs.isEmpty()) null else logs.count { it.correct }.toDouble() / logs.size,
            recentDays = bucketByDay(logs, now, zone, days),
            weakWords = words.filter { it.wrongCount > 0 }
                .sortedWith(
                    compareByDescending<WordRow> { it.wrongCount }
                        .thenByDescending { it.wrongCount.toDouble() / (it.correctCount + it.wrongCount) }
                )
                .take(5)
        )
    }

    /** 把日志按"自然日"分桶。用 Calendar 逐日回退，不依赖"一天=24 小时"，夏令时也正确。 */
    private fun bucketByDay(logs: List<LogRow>, now: Long, zone: TimeZone, days: Int): List<DayCount> {
        val cal = Calendar.getInstance(zone).apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -(days - 1))
        }
        val starts = ArrayList<Long>(days)
        val labels = ArrayList<Int>(days)
        repeat(days) {
            starts += cal.timeInMillis
            labels += cal.get(Calendar.DAY_OF_MONTH)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        val end = cal.timeInMillis  // 今天结束（明天 0 点）

        val ok = IntArray(days)
        val bad = IntArray(days)
        for (log in logs) {
            if (log.timestamp < starts.first() || log.timestamp >= end) continue
            val idx = starts.indexOfLast { it <= log.timestamp }
            if (log.correct) ok[idx]++ else bad[idx]++
        }
        return List(days) { DayCount(labels[it], ok[it], bad[it]) }
    }
}
