package com.example.wordcurve.data

import androidx.room.withTransaction
import com.example.wordcurve.domain.EbbinghausScheduler
import kotlinx.coroutines.flow.Flow

/** 数据访问的唯一入口：ViewModel 只依赖它，不直接接触 DAO。 */
class WordRepository(private val db: AppDatabase) {
    private val wordDao = db.wordDao()
    private val logDao = db.logDao()

    // ---- 观察型查询 ----
    fun search(query: String): Flow<List<Word>> = wordDao.search(query.trim())
    fun observe(id: Long): Flow<Word?> = wordDao.observe(id)
    fun observeProgress(): Flow<List<ProgressRow>> = wordDao.observeProgress()
    fun observeReviewedSince(start: Long): Flow<Int> = logDao.observeCountSince(start)
    fun observeLogs(wordId: Long): Flow<List<ReviewLog>> = logDao.observeByWord(wordId)

    // ---- 一次性查询 ----
    suspend fun get(id: Long): Word? = wordDao.getById(id)
    suspend fun dueWords(now: Long, limit: Int): List<Word> = wordDao.dueWords(now, limit)
    suspend fun dueCount(now: Long): Int = wordDao.dueCount(now)
    suspend fun newWords(limit: Int): List<Word> = wordDao.newWords(limit)
    suspend fun randomWords(n: Int): List<Word> = wordDao.randomWords(n)
    suspend fun randomOthers(excludeId: Long, n: Int): List<Word> = wordDao.randomOthers(excludeId, n)

    // ---- 写入 ----
    /** @return false 表示单词已存在 */
    suspend fun add(word: Word): Boolean = wordDao.insert(word) != -1L

    suspend fun update(word: Word) = wordDao.update(word)

    suspend fun delete(id: Long) = wordDao.deleteById(id)

    /** @return 实际新增的条数（重复的被忽略） */
    suspend fun importWords(words: List<Word>): Int = wordDao.insertAll(words).count { it != -1L }

    /**
     * 记录一次复习：按算法更新单词进度，并写一条日志。
     * 放进同一个事务，保证"进度"和"日志"要么都成功要么都不写。
     */
    suspend fun recordReview(word: Word, correct: Boolean, now: Long = System.currentTimeMillis()) {
        val result = EbbinghausScheduler.next(word.stage, correct, now)
        db.withTransaction {
            wordDao.update(
                word.copy(
                    stage = result.stage,
                    nextReviewAt = result.nextReviewAt,
                    correctCount = word.correctCount + if (correct) 1 else 0,
                    wrongCount = word.wrongCount + if (correct) 0 else 1,
                    lastReviewAt = now
                )
            )
            logDao.insert(ReviewLog(wordId = word.id, timestamp = now, correct = correct))
        }
    }
}
