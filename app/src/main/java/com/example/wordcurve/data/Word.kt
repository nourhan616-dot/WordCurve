package com.example.wordcurve.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 单词实体，同时保存学习进度。
 * stage：0 = 新词，1..7 = 学习中，8 = 已掌握（含义见 EbbinghausScheduler）。
 */
@Entity(tableName = "words", indices = [Index(value = ["term"], unique = true)])
data class Word(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val term: String,
    val meaning: String,
    val phonetic: String = "",
    val example: String = "",
    val stage: Int = 0,
    val nextReviewAt: Long = 0L,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val lastReviewAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
