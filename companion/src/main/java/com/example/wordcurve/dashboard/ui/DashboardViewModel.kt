package com.example.wordcurve.dashboard.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.dashboard.data.MainAppUnavailableException
import com.example.wordcurve.dashboard.data.StatsRepository
import com.example.wordcurve.dashboard.domain.DashboardStats
import com.example.wordcurve.dashboard.domain.StatsCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = StatsRepository(app.contentResolver)

    private val _state = MutableStateFlow<UiState<DashboardStats>>(UiState.Loading)
    val state: StateFlow<UiState<DashboardStats>> = _state.asStateFlow()

    /** 回到前台时刷新。已有数据时不闪"加载中"，直接替换。 */
    fun load() {
        viewModelScope.launch {
            if (_state.value !is UiState.Success) _state.value = UiState.Loading
            _state.value = try {
                val stats = withContext(Dispatchers.IO) {
                    StatsCalculator.compute(repo.loadWords(), repo.loadLogs())
                }
                UiState.Success(stats)
            } catch (e: MainAppUnavailableException) {
                UiState.Error(e.message ?: "无法连接主 App")
            } catch (e: Exception) {
                UiState.Error("读取失败：${e.message}")
            }
        }
    }
}
