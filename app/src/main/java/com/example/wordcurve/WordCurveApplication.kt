package com.example.wordcurve

import android.app.Application
import com.example.wordcurve.data.SAMPLE_WORDS
import com.example.wordcurve.reminder.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WordCurveApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
        seedSampleWordsOnce()
    }

    /** 只在第一次启动时导入示例词库；用户之后删光单词也不会再次导入。 */
    private fun seedSampleWordsOnce() {
        val prefs = getSharedPreferences("meta", MODE_PRIVATE)
        if (prefs.getBoolean("seeded", false)) return
        appScope.launch {
            container.repository.importWords(SAMPLE_WORDS)
            prefs.edit().putBoolean("seeded", true).apply()
        }
    }
}
