package com.example.wordcurve.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.ReviewLog
import com.example.wordcurve.data.Word
import com.example.wordcurve.data.WordRepository
import com.example.wordcurve.ui.UiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetailViewModel(private val id: Long, private val repo: WordRepository) : ViewModel() {

    val word: StateFlow<UiState<Word>> = repo.observe(id)
        .map<Word?, UiState<Word>> { w ->
            if (w == null) UiState.Error("该单词不存在或已被删除") else UiState.Success(w)
        }
        .catch { emit(UiState.Error(it.message ?: "加载失败")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    val logs: StateFlow<List<ReviewLog>> = repo.observeLogs(id)
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.delete(id)
            onDone()
        }
    }
}
