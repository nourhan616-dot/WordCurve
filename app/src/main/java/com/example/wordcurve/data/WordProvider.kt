package com.example.wordcurve.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import kotlinx.coroutines.runBlocking

/**
 * 对外数据通道，供伴生模块（数据看板）读取/写回主 App 的数据。
 *
 *  query   content://com.example.wordcurve.provider/words   单词及学习进度
 *  query   content://com.example.wordcurve.provider/logs    复习日志
 *  update  content://com.example.wordcurve.provider/words/{id}   重置该单词的学习进度
 *
 * 访问需要签名级权限 ACCESS_STATS：只有与主 App 使用同一签名的 App 才能获得，第三方 App 无法读取。
 */
class WordProvider : ContentProvider() {

    private val db: AppDatabase get() = AppDatabase.get(requireNotNull(context))

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor = when (matcher.match(uri)) {
        WORDS -> db.wordDao().cursorWords()
        LOGS -> db.logDao().cursorAll()
        else -> throw IllegalArgumentException("未知 URI：$uri")
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int {
        require(matcher.match(uri) == WORD_ID) { "不支持更新：$uri" }
        // Provider 方法运行在 Binder 线程，可以安全地阻塞等待数据库操作完成
        val rows = runBlocking { db.wordDao().resetProgress(ContentUris.parseId(uri)) }
        if (rows > 0) context?.contentResolver?.notifyChange(uri, null)
        return rows
    }

    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        WORDS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.words"
        WORD_ID -> "vnd.android.cursor.item/vnd.$AUTHORITY.words"
        LOGS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.logs"
        else -> null
    }

    // 只读 + 重置进度，其余写操作一律拒绝
    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("不支持 insert")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int =
        throw UnsupportedOperationException("不支持 delete")

    companion object {
        const val AUTHORITY = "com.example.wordcurve.provider"
        private const val WORDS = 1
        private const val WORD_ID = 2
        private const val LOGS = 3

        private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "words", WORDS)
            addURI(AUTHORITY, "words/#", WORD_ID)
            addURI(AUTHORITY, "logs", LOGS)
        }
    }
}
