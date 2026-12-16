package com.example.wordcurve.domain

import kotlin.math.pow

/** 一次复习后的结果：新的阶段 + 下次复习时间。 */
data class ReviewResult(val stage: Int, val nextReviewAt: Long)

/**
 * 艾宾浩斯遗忘曲线调度器（纯 Kotlin，不依赖 Android，便于单元测试）。
 *
 * 阶段 stage：0 = 新词；1..7 = 学习中；8 = 已掌握。
 * 答对：stage + 1（最高 8），下次复习间隔取 INTERVALS[新阶段]；
 * 答错：stage - 2（最低回到 1），5 分钟后重新复习。
 */
object EbbinghausScheduler {
    const val MASTERED_STAGE = 8

    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    /** 下标 = 新阶段；下标 0 不使用。 */
    val INTERVALS: LongArray = longArrayOf(
        0L,
        5 * MINUTE,   // 1
        30 * MINUTE,  // 2
        12 * HOUR,    // 3
        1 * DAY,      // 4
        2 * DAY,      // 5
        4 * DAY,      // 6
        7 * DAY,      // 7
        15 * DAY      // 8（掌握）
    )

    /** 已掌握的单词再次答对后进入"长期保持"，30 天后再抽查。 */
    private const val LONG_TERM_INTERVAL = 30 * DAY

    fun next(currentStage: Int, correct: Boolean, now: Long): ReviewResult {
        val stage = currentStage.coerceIn(0, MASTERED_STAGE)
        return if (correct) {
            val newStage = minOf(stage + 1, MASTERED_STAGE)
            val interval = if (stage >= MASTERED_STAGE) LONG_TERM_INTERVAL else INTERVALS[newStage]
            ReviewResult(newStage, now + interval)
        } else {
            val newStage = maxOf(1, stage - 2)
            ReviewResult(newStage, now + INTERVALS[1])
        }
    }

    fun isDue(stage: Int, nextReviewAt: Long, now: Long): Boolean =
        stage > 0 && nextReviewAt <= now

    fun isMastered(stage: Int): Boolean = stage >= MASTERED_STAGE

    /**
     * 估算当前记忆保持率（0..1）。
     * 约定：在计划复习时间点保持率为 90%，之后按指数衰减：R = 0.9^(已过时间 / 本阶段间隔)。
     * 新词（stage 0）没有学习记录，返回 null。
     */
    fun retention(stage: Int, lastReviewAt: Long, now: Long): Double? {
        if (stage <= 0 || lastReviewAt <= 0L) return null
        val interval = INTERVALS[stage.coerceIn(1, MASTERED_STAGE)].toDouble()
        val elapsed = (now - lastReviewAt).coerceAtLeast(0L).toDouble()
        return 0.9.pow(elapsed / interval).coerceIn(0.0, 1.0)
    }
}
