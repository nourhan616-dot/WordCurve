package com.example.wordcurve.ui.common

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun stageLabel(stage: Int): String = when {
    stage <= 0 -> "新词"
    stage >= 8 -> "已掌握"
    else -> "Lv$stage"
}

fun formatDateTime(millis: Long): String =
    if (millis <= 0L) "—" else SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(Date(millis))

/** 今天 0 点的时间戳，用于统计"今日已复习" */
fun startOfToday(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
