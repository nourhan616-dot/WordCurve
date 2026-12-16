package com.example.wordcurve.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.Word
import com.example.wordcurve.data.WordRepository
import com.example.wordcurve.ui.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class WordListViewModel(private val repo: WordRepository) : ViewModel() {

    /** 输入框内容（立即更新，保证打字不卡顿） */
    val query = MutableStateFlow("")
    private val refresh = MutableStateFlow(0)

    /** 搜索词防抖 200ms 后再查库；Room 的 Flow 会在表变化时自动刷新列表。 */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val state: StateFlow<UiState<List<Word>>> =
        combine(query.debounce(200), refresh) { q, _ -> q }
            .flatMapLatest { q ->
                repo.search(q)
                    .map<List<Word>, UiState<List<Word>>> { UiState.Success(it) }
                    .catch { emit(UiState.Error(it.message ?: "加载失败")) }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun retry() {
        refresh.value += 1
    }
}
