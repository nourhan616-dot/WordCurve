package com.example.wordcurve.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** 每次复习产生一条日志，用于统计"今日已复习"和伴生模块的看板。 */
@Entity(
    tableName = "review_logs",
    foreignKeys = [
        ForeignKey(
            entity = Word::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE // 删除单词时一并删除日志
        )
    ],
    indices = [Index("wordId"), Index("timestamp")]
)
data class ReviewLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: Long,
    val timestamp: Long,
    val correct: Boolean
)
