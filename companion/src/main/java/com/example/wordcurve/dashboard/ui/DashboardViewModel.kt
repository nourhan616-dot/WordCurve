package com.example.wordcurve.dashboard.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.dashboard.data.ExportShare
import com.example.wordcurve.dashboard.data.MainAppUnavailableException
import com.example.wordcurve.dashboard.data.StatsRepository
import com.example.wordcurve.dashboard.domain.CsvExporter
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

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    fun messageShown() {
        _message.value = null
    }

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

    /** 导出全部单词的学习进度为 CSV，并交给界面拉起系统分享面板。 */
    fun export(onReady: (Intent) -> Unit) {
        viewModelScope.launch {
            try {
                val intent = withContext(Dispatchers.IO) {
                    val csv = CsvExporter.build(repo.loadWords())
                    val file = ExportShare.writeCsv(getApplication(), csv)
                    ExportShare.shareIntent(getApplication(), file)
                }
                onReady(intent)
            } catch (e: MainAppUnavailableException) {
                _message.value = e.message
            } catch (e: Exception) {
                _message.value = "导出失败：${e.message}"
            }
        }
    }

    /** 把单词的学习进度重置为"新词"，数据写回主 App。 */
    fun resetWord(id: Long) {
        viewModelScope.launch {
            try {
                val ok = withContext(Dispatchers.IO) { repo.resetProgress(id) }
                _message.value = if (ok) "已重置该单词，主 App 里会重新作为新词学习" else "重置失败：单词不存在"
                if (ok) load()
            } catch (e: SecurityException) {
                _message.value = "没有写入主 App 数据的权限（需要相同签名）"
            } catch (e: Exception) {
                _message.value = "重置失败：${e.message}"
            }
        }
    }
}
