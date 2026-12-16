package com.example.wordcurve.ui.edit

import android.database.sqlite.SQLiteConstraintException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordcurve.data.Word
import com.example.wordcurve.data.WordRepository
import kotlinx.coroutines.launch

/** 新增（id = -1）与编辑共用一个 ViewModel。表单状态放在这里，旋转屏幕不丢失。 */
class EditViewModel(private val id: Long, private val repo: WordRepository) : ViewModel() {
    val isNew = id == NEW

    var term by mutableStateOf("")
    var meaning by mutableStateOf("")
    var phonetic by mutableStateOf("")
    var example by mutableStateOf("")

    var loading by mutableStateOf(!isNew)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var original: Word? = null

    init {
        if (!isNew) {
            viewModelScope.launch {
                val w = repo.get(id)
                if (w == null) {
                    error = "单词不存在或已被删除"
                } else {
                    original = w
                    term = w.term; meaning = w.meaning; phonetic = w.phonetic; example = w.example
                }
                loading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        if (term.isBlank() || meaning.isBlank()) {
            error = "单词和释义不能为空"
            return
        }
        val base = original
        if (!isNew && base == null) return
        viewModelScope.launch {
            saving = true
            error = null
            try {
                val t = term.trim()
                val m = meaning.trim()
                val p = phonetic.trim()
                val e = example.trim()
                val ok = if (base == null) {
                    repo.add(Word(term = t, meaning = m, phonetic = p, example = e))
                } else {
                    repo.update(base.copy(term = t, meaning = m, phonetic = p, example = e))
                    true
                }
                if (ok) onSaved() else error = "该单词已存在"
            } catch (e: SQLiteConstraintException) {
                error = "该单词已存在"
            } catch (e: Exception) {
                error = "保存失败：${e.message}"
            } finally {
                saving = false
            }
        }
    }

    companion object {
        const val NEW = -1L
    }
}
