package com.example.wordcurve.domain

import com.example.wordcurve.data.Word
import kotlin.random.Random

data class QuizQuestion(
    val word: Word,
    val options: List<String>,  // 四个释义选项（词库不足时可能少于 4 个）
    val answerIndex: Int
)

object QuizGenerator {
    /**
     * 为一个单词生成选择题：正确释义 + 最多 3 个干扰释义。
     * 干扰项会去重，并排除与正确答案相同的释义，最后整体打乱。
     */
    fun build(word: Word, distractors: List<Word>, random: Random = Random.Default): QuizQuestion {
        val wrong = distractors.map { it.meaning }
            .filter { it != word.meaning }
            .distinct()
            .take(3)
        val options = (wrong + word.meaning).shuffled(random)
        return QuizQuestion(word, options, options.indexOf(word.meaning))
    }
}
