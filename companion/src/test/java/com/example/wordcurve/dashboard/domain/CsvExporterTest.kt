package com.example.wordcurve.dashboard.domain

import com.example.wordcurve.dashboard.data.WordRow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class CsvExporterTest {
    @Test
    fun escape_wrapsFieldsWithCommaQuoteOrNewline() {
        assertEquals("abc", CsvExporter.escape("abc"))
        assertEquals("\"a,b\"", CsvExporter.escape("a,b"))
        assertEquals("\"say \"\"hi\"\"\"", CsvExporter.escape("say \"hi\""))
    }

    @Test
    fun build_hasBomHeaderAndRows() {
        val words = listOf(
            WordRow(1, "abandon", "v. 放弃, 遗弃", 0, 0, 0, 0),
            WordRow(2, "ability", "n. 能力", 8, 0, 3, 1)
        )
        val csv = CsvExporter.build(words, TimeZone.getTimeZone("UTC"))
        val lines = csv.trimEnd().split("\r\n")
        assertTrue(csv.startsWith("\uFEFF单词,释义"))
        assertEquals(3, lines.size)
        assertEquals("abandon,\"v. 放弃, 遗弃\",新词,,0,0", lines[1])
        assertEquals("ability,n. 能力,已掌握,,3,1", lines[2])
    }
}
