package com.example.wordcurve.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.ReminderSettings
import com.example.wordcurve.data.SettingsStore
import com.example.wordcurve.data.WordRepository
import com.example.wordcurve.domain.CsvParser
import com.example.wordcurve.reminder.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val settings: SettingsStore,
    private val repo: WordRepository,
    private val appContext: Context
) : ViewModel() {

    val reminder: StateFlow<ReminderSettings> = settings.reminder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReminderSettings())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    fun messageShown() {
        _message.value = null
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settings.setEnabled(enabled)
            val r = settings.reminder.first()
            if (enabled) ReminderScheduler.schedule(appContext, r.hour, r.minute)
            else ReminderScheduler.cancel(appContext)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settings.setTime(hour, minute)
            if (settings.reminder.first().enabled) ReminderScheduler.schedule(appContext, hour, minute)
        }
    }

    /** 读取用户选择的 CSV 文件并导入。文件读取在 IO 线程，所有异常都转成提示信息。 */
    fun importCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val text = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }
                if (text == null) {
                    _message.value = "无法读取所选文件"
                    return@launch
                }
                val parsed = CsvParser.parse(text)
                if (parsed.words.isEmpty()) {
                    _message.value = "没有解析到有效单词。格式：单词,释义,音标,例句"
                    return@launch
                }
                val added = repo.importWords(parsed.words)
                val skipped = parsed.skipped + (parsed.words.size - added)
                _message.value = "导入完成：新增 $added 个，跳过 $skipped 个（空行或重复）"
            } catch (e: Exception) {
                _message.value = "导入失败：${e.message}"
            }
        }
    }
}
