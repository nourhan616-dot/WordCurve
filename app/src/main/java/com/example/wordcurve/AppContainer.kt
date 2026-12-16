package com.example.wordcurve

import android.content.Context
import com.example.wordcurve.data.AppDatabase
import com.example.wordcurve.data.SettingsStore
import com.example.wordcurve.data.WordRepository

/**
 * 手写的依赖容器：在 Application 中创建一次，全局共享。
 * 比引入 Hilt 简单，足够本项目使用。
 */
class AppContainer(val context: Context) {
    val database: AppDatabase = AppDatabase.get(context)
    val repository: WordRepository = WordRepository(database)
    val settings: SettingsStore = SettingsStore(context)
}
