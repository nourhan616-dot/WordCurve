package com.example.wordcurve.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.Word
import com.example.wordcurve.data.WordRepository
import com.example.wordcurve.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReviewUi(
    val current: Word?,   // null 表示本轮已完成
    val revealed: Boolean,
    val done: Int,
    val total: Int,
    val correct: Int
)

/**
 * 一轮学习 = 到期复习词（最多 MAX_DUE 个，最早到期优先）+ 新词（最多 NEW_PER_SESSION 个）。
 * 队列保存在 ViewModel 中，旋转屏幕不会重置进度。
 */
class ReviewViewModel(private val repo: WordRepository) : ViewModel() {
    private val queue = ArrayDeque<Word>()
    private var total = 0
    private var done = 0
    private var correct = 0
    private var revealed = false

    private val _state = MutableStateFlow<UiState<ReviewUi>>(UiState.Loading)
    val state: StateFlow<UiState<ReviewUi>> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = UiState.Loading
            try {
                val list = repo.dueWords(System.currentTimeMillis(), MAX_DUE) + repo.newWords(NEW_PER_SESSION)
                queue.clear()
                queue.addAll(list)
                total = list.size
                done = 0
                correct = 0
                revealed = false
                publish()
            } catch (e: Exception) {
                _state.value = UiState.Error("加载复习队列失败：${e.message}")
            }
        }
    }

    fun reveal() {
        revealed = true
        publish()
    }

    /** 用户选择"认识 / 不认识"：先更新界面进入下一张，再在后台写库。 */
    fun answer(known: Boolean) {
        val word = queue.removeFirstOrNull() ?: return
        done++
        if (known) correct++
        revealed = false
        publish()
        viewModelScope.launch {
            try {
                repo.recordReview(word, known)
            } catch (e: Exception) {
                _state.value = UiState.Error("保存学习进度失败：${e.message}")
            }
        }
    }

    private fun publish() {
        _state.value = UiState.Success(ReviewUi(queue.firstOrNull(), revealed, done, total, correct))
    }

    companion object {
        const val MAX_DUE = 50
        const val NEW_PER_SESSION = 10
    }
}
