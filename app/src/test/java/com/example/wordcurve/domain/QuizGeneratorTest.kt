package com.example.wordcurve.domain

import com.example.wordcurve.data.Word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizGeneratorTest {
    private fun word(i: Int, meaning: String = "释义$i") = Word(id = i.toLong(), term = "w$i", meaning = meaning)

    @Test
    fun buildsFourOptions_containingCorrectAnswerAtAnswerIndex() {
        val q = QuizGenerator.build(word(0), listOf(word(1), word(2), word(3), word(4)), Random(42))
        assertEquals(4, q.options.size)
        assertEquals("释义0", q.options[q.answerIndex])
    }

    @Test
    fun distractorsAreDistinct_andNeverEqualToAnswer() {
        val q = QuizGenerator.build(
            word(0, "相同"),
            listOf(word(1, "相同"), word(2, "甲"), word(3, "甲"), word(4, "乙")),
            Random(1)
        )
        assertEquals(q.options.size, q.options.toSet().size)
        assertEquals(1, q.options.count { it == "相同" })
        assertTrue(q.answerIndex in q.options.indices)
    }

    @Test
    fun fewDistractors_stillProducesValidQuestion() {
        val q = QuizGenerator.build(word(0), listOf(word(1)), Random(7))
        assertEquals(2, q.options.size)
        assertEquals("释义0", q.options[q.answerIndex])
    }
}
