package com.example.wordcurve.dashboard.domain

import com.example.wordcurve.dashboard.data.WordRow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** 把单词学习进度导出为 CSV 文本（带 UTF-8 BOM，Excel 打开中文不乱码）。 */
object CsvExporter {
    fun build(words: List<WordRow>, zone: TimeZone = TimeZone.getDefault()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).apply { timeZone = zone }
        val sb = StringBuilder("\uFEFF")
        sb.append("单词,释义,阶段,下次复习,答对,答错\r\n")
        for (w in words) {
            val next = if (w.stage <= 0 || w.nextReviewAt <= 0L) "" else fmt.format(Date(w.nextReviewAt))
            val row = listOf(w.term, w.meaning, stageName(w.stage), next, w.correctCount.toString(), w.wrongCount.toString())
            sb.append(row.joinToString(",") { escape(it) }).append("\r\n")
        }
        return sb.toString()
    }

    /** 含逗号、引号、换行的字段需要用双引号包裹，内部引号写成 "" */
    fun escape(field: String): String =
        if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' })
            "\"" + field.replace("\"", "\"\"") + "\""
        else field

    private fun stageName(stage: Int) = when {
        stage <= 0 -> "新词"
        stage >= 8 -> "已掌握"
        else -> "Lv$stage"
    }
}
