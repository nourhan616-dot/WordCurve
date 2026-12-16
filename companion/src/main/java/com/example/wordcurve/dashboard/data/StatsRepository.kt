package com.example.wordcurve.dashboard.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

/** 通过主 App 的 ContentProvider 读取数据。所有方法都是阻塞调用，必须在 IO 线程使用。 */
class StatsRepository(private val resolver: ContentResolver) {

    fun loadWords(): List<WordRow> = query(WORDS_URI) { c ->
        val id = c.getColumnIndexOrThrow("id")
        val term = c.getColumnIndexOrThrow("term")
        val meaning = c.getColumnIndexOrThrow("meaning")
        val stage = c.getColumnIndexOrThrow("stage")
        val next = c.getColumnIndexOrThrow("nextReviewAt")
        val ok = c.getColumnIndexOrThrow("correctCount")
        val bad = c.getColumnIndexOrThrow("wrongCount")
        buildList {
            while (c.moveToNext()) {
                add(WordRow(c.getLong(id), c.getString(term), c.getString(meaning), c.getInt(stage),
                    c.getLong(next), c.getInt(ok), c.getInt(bad)))
            }
        }
    }

    fun loadLogs(): List<LogRow> = query(LOGS_URI) { c ->
        val wid = c.getColumnIndexOrThrow("wordId")
        val ts = c.getColumnIndexOrThrow("timestamp")
        val ok = c.getColumnIndexOrThrow("correct")
        buildList {
            while (c.moveToNext()) add(LogRow(c.getLong(wid), c.getLong(ts), c.getInt(ok) != 0))
        }
    }

    /** 写回主 App：重置某个单词的学习进度（对应 Provider 的 update(words/{id})）。 */
    fun resetProgress(wordId: Long): Boolean {
        val uri = ContentUris.withAppendedId(WORDS_URI, wordId)
        return resolver.update(uri, ContentValues(), null, null) > 0
    }

    private fun <T> query(uri: Uri, read: (Cursor) -> List<T>): List<T> {
        val cursor: Cursor? = try {
            resolver.query(uri, null, null, null, null)
        } catch (e: SecurityException) {
            throw MainAppUnavailableException(
                "没有读取主 App 数据的权限。请先安装主 App「忆刻」，再安装本 App，且两者必须使用相同签名。"
            )
        }
        if (cursor == null) throw MainAppUnavailableException("没有找到主 App「忆刻」，请先安装它。")
        return cursor.use(read)
    }

    companion object {
        const val AUTHORITY = "com.example.wordcurve.provider"
        val WORDS_URI: Uri = Uri.parse("content://$AUTHORITY/words")
        val LOGS_URI: Uri = Uri.parse("content://$AUTHORITY/logs")
    }
}
