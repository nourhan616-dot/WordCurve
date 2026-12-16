package com.example.wordcurve.domain

import com.example.wordcurve.data.Word

data class CsvImportResult(val words: List<Word>, val skipped: Int)

/**
 * 解析词库 CSV。每行格式：单词,释义,音标,例句（音标、例句可省略）。
 * 支持：UTF-8 BOM、表头行（term/单词 开头）、双引号包裹含逗号的字段（"" 表示一个引号）。
 * 空行、缺少单词或释义的行、文件内重复的单词会被跳过并计数。
 */
object CsvParser {
    fun parse(text: String): CsvImportResult {
        val lines = text.removePrefix("\uFEFF").lines().map { it.trim() }.filter { it.isNotEmpty() }
        val body = if (lines.firstOrNull()?.let(::isHeader) == true) lines.drop(1) else lines

        val words = mutableListOf<Word>()
        val seen = HashSet<String>()
        var skipped = 0
        for (line in body) {
            val cols = splitLine(line).map { it.trim() }
            val term = cols.getOrNull(0).orEmpty()
            val meaning = cols.getOrNull(1).orEmpty()
            if (term.isEmpty() || meaning.isEmpty() || !seen.add(term.lowercase())) {
                skipped++
                continue
            }
            words += Word(
                term = term,
                meaning = meaning,
                phonetic = cols.getOrNull(2).orEmpty(),
                example = cols.getOrNull(3).orEmpty()
            )
        }
        return CsvImportResult(words, skipped)
    }

    private fun isHeader(line: String): Boolean =
        line.lowercase().startsWith("term") || line.startsWith("单词")

    fun splitLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"'); i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result += sb.toString(); sb.clear()
                }
                else -> sb.append(c)
            }
            i++
        }
        result += sb.toString()
        return result
    }
}
