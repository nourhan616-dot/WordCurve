package com.example.wordcurve.dashboard.data

data class WordRow(
    val id: Long,
    val term: String,
    val meaning: String,
    val stage: Int,
    val nextReviewAt: Long,
    val correctCount: Int,
    val wrongCount: Int
)

data class LogRow(val wordId: Long, val timestamp: Long, val correct: Boolean)

/** 主 App 未安装 / 签名不一致 / 权限未授予 */
class MainAppUnavailableException(message: String) : Exception(message)
