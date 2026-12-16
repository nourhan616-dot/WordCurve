package com.example.wordcurve.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvParserTest {
    @Test
    fun parsesBasicRows_andSkipsHeader() {
        val r = CsvParser.parse("term,meaning,phonetic,example\nabandon,放弃,/əˈbændən/,He abandoned it.\nability,能力")
        assertEquals(2, r.words.size)
        assertEquals("abandon", r.words[0].term)
        assertEquals("/əˈbændən/", r.words[0].phonetic)
        assertEquals("", r.words[1].phonetic)
        assertEquals(0, r.skipped)
    }

    @Test
    fun quotedFieldCanContainComma() {
        val r = CsvParser.parse("alternative,\"n. 选择, adj. 可替代的\"")
        assertEquals("n. 选择, adj. 可替代的", r.words.single().meaning)
    }

    @Test
    fun skipsEmptyMissingAndDuplicateRows() {
        val r = CsvParser.parse("a,甲\n\nb,\n,乙\nA,重复\nc,丙")
        assertEquals(listOf("a", "c"), r.words.map { it.term })
        assertEquals(3, r.skipped) // b 缺释义、缺单词、A 与 a 重复
    }

    @Test
    fun handlesBomAndChineseHeader() {
        val r = CsvParser.parse("\uFEFF单词,释义\nx,叉")
        assertEquals(1, r.words.size)
    }
}
