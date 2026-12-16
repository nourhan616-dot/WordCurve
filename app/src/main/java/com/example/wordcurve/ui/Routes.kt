package com.example.wordcurve.ui

/** 全部页面路由集中定义，避免字符串散落各处。 */
object Routes {
    const val HOME = "home"
    const val LIST = "list"
    const val SETTINGS = "settings"
    const val REVIEW = "review"
    const val QUIZ = "quiz"

    const val DETAIL = "detail/{id}"
    fun detail(id: Long) = "detail/$id"

    /** id = -1 表示新增 */
    const val EDIT = "edit?id={id}"
    fun edit(id: Long = -1L) = "edit?id=$id"
}
