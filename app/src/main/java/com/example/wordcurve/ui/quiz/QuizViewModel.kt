package com.example.wordcurve.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.WordRepository
import com.example.wordcurve.domain.QuizGenerator
import com.example.wordcurve.domain.QuizQuestion
import com.example.wordcurve.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUi(
    val questions: List<QuizQuestion>,
    val index: Int = 0,
    val selected: Int? = null,   // 本题已选的选项下标，null 表示还没答
    val score: Int = 0
) {
    val finished: Boolean get() = questions.isNotEmpty() && index >= questions.size
}

/** 测验是独立练习，不改变单词的复习阶段，避免"蒙对"把单词推进到更高阶段。 */
class QuizViewModel(private val repo: WordRepository) : ViewModel() {
    private val _state = MutableStateFlow<UiState<QuizUi>>(UiState.Loading)
    val state: StateFlow<UiState<QuizUi>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val words = repo.randomWords(QUESTION_COUNT)
                val questions = if (words.size < MIN_WORDS) emptyList() else words.map {
                    QuizGenerator.build(it, repo.randomOthers(it.id, 3))
                }
                _state.value = UiState.Success(QuizUi(questions))
            } catch (e: Exception) {
                _state.value = UiState.Error("生成测验失败：${e.message}")
            }
        }
    }

    fun select(option: Int) = updateUi { ui ->
        val q = ui.questions.getOrNull(ui.index)
        if (q == null || ui.selected != null) ui
        else ui.copy(selected = option, score = ui.score + if (option == q.answerIndex) 1 else 0)
    }

    fun next() = updateUi { ui ->
        if (ui.selected == null) ui else ui.copy(index = ui.index + 1, selected = null)
    }

    private fun updateUi(transform: (QuizUi) -> QuizUi) {
        _state.update { s -> if (s is UiState.Success) UiState.Success(transform(s.data)) else s }
    }

    companion object {
        const val QUESTION_COUNT = 10
        const val MIN_WORDS = 4
    }
}
