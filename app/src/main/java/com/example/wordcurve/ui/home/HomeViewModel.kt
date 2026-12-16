package com.example.wordcurve.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.ProgressRow
import com.example.wordcurve.data.WordRepository
import com.example.wordcurve.domain.EbbinghausScheduler
import com.example.wordcurve.ui.UiState
import com.example.wordcurve.ui.common.startOfToday
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeStats(
    val total: Int,
    val newCount: Int,
    val due: Int,
    val mastered: Int,
    val reviewedToday: Int
)

class HomeViewModel(repo: WordRepository) : ViewModel() {
    private val todayStart = startOfToday()

    /** 单词表或日志表任何变化都会让统计自动刷新。 */
    val state: StateFlow<UiState<HomeStats>> =
        combine<List<ProgressRow>, Int, UiState<HomeStats>>(
            repo.observeProgress(),
            repo.observeReviewedSince(todayStart)
        ) { rows, reviewedToday ->
            val now = System.currentTimeMillis()
            UiState.Success(
                HomeStats(
                    total = rows.size,
                    newCount = rows.count { it.stage == 0 },
                    due = rows.count { EbbinghausScheduler.isDue(it.stage, it.nextReviewAt, now) },
                    mastered = rows.count { EbbinghausScheduler.isMastered(it.stage) },
                    reviewedToday = reviewedToday
                )
            )
        }
            .catch { emit(UiState.Error(it.message ?: "加载失败")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
}
