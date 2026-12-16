package com.example.wordcurve.data

import android.database.Cursor
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** 只取统计所需的两列，避免每次变更都读整张表的大字段。 */
data class ProgressRow(val stage: Int, val nextReviewAt: Long)

@Dao
interface WordDao {

    // ---- 查询（Flow：表变化时自动重新发射）----
    @Query(
        "SELECT * FROM words WHERE term LIKE '%' || :q || '%' OR meaning LIKE '%' || :q || '%' " +
            "ORDER BY createdAt DESC, id DESC"
    )
    fun search(q: String): Flow<List<Word>>

    @Query("SELECT * FROM words WHERE id = :id")
    fun observe(id: Long): Flow<Word?>

    @Query("SELECT stage, nextReviewAt FROM words")
    fun observeProgress(): Flow<List<ProgressRow>>

    // ---- 一次性查询 ----
    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getById(id: Long): Word?

    /** 到期单词：已学过（stage>0）且下次复习时间已到，最早到期的优先。 */
    @Query("SELECT * FROM words WHERE stage > 0 AND nextReviewAt <= :now ORDER BY nextReviewAt ASC LIMIT :limit")
    suspend fun dueWords(now: Long, limit: Int): List<Word>

    @Query("SELECT COUNT(*) FROM words WHERE stage > 0 AND nextReviewAt <= :now")
    suspend fun dueCount(now: Long): Int

    @Query("SELECT * FROM words WHERE stage = 0 ORDER BY id ASC LIMIT :limit")
    suspend fun newWords(limit: Int): List<Word>

    @Query("SELECT * FROM words ORDER BY RANDOM() LIMIT :n")
    suspend fun randomWords(n: Int): List<Word>

    /** 取干扰项：随机的其他单词 */
    @Query("SELECT * FROM words WHERE id != :excludeId ORDER BY RANDOM() LIMIT :n")
    suspend fun randomOthers(excludeId: Long, n: Int): List<Word>

    // ---- 写入 ----
    /** 单词重复（term 唯一）时返回 -1 */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(word: Word): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<Word>): List<Long>

    @Update
    suspend fun update(word: Word)

    @Query("DELETE FROM words WHERE id = :id")
    suspend fun deleteById(id: Long)

    // ---- 供 ContentProvider（伴生模块）使用 ----
    @Query("UPDATE words SET stage = 0, nextReviewAt = 0 WHERE id = :id")
    suspend fun resetProgress(id: Long): Int

    @Query("SELECT id, term, meaning, stage, nextReviewAt, correctCount, wrongCount FROM words")
    fun cursorWords(): Cursor
}
