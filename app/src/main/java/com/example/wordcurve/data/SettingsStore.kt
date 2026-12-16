package com.example.wordcurve.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 20,
    val minute: Int = 0
)

/** 用 DataStore 保存"每日提醒"的开关与时间。 */
class SettingsStore(private val context: Context) {
    private val keyEnabled = booleanPreferencesKey("reminder_enabled")
    private val keyHour = intPreferencesKey("reminder_hour")
    private val keyMinute = intPreferencesKey("reminder_minute")

    val reminder: Flow<ReminderSettings> = context.dataStore.data.map { p ->
        ReminderSettings(
            enabled = p[keyEnabled] ?: false,
            hour = p[keyHour] ?: 20,
            minute = p[keyMinute] ?: 0
        )
    }

    suspend fun setEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyEnabled] = enabled }
    }

    suspend fun setTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[keyHour] = hour
            it[keyMinute] = minute
        }
    }
}
