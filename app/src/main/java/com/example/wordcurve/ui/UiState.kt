package com.example.wordcurve.ui

/** 页面数据的三种状态：加载中 / 成功 / 失败。空数据由 Success 内容自行判断。 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
