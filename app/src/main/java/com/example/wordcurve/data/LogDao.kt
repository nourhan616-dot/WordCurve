package com.example.wordcurve.data

import android.database.Cursor
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {
    @Insert
    suspend fun insert(log: ReviewLog)

    @Query("SELECT * FROM review_logs WHERE wordId = :wordId ORDER BY timestamp DESC LIMIT 20")
    fun observeByWord(wordId: Long): Flow<List<ReviewLog>>

    @Query("SELECT COUNT(*) FROM review_logs WHERE timestamp >= :start")
    fun observeCountSince(start: Long): Flow<Int>

    // 供 ContentProvider 使用
    @Query("SELECT id, wordId, timestamp, correct FROM review_logs")
    fun cursorAll(): Cursor
}
