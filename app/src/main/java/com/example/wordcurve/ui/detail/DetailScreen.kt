package com.example.wordcurve.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.data.Word
import com.example.wordcurve.domain.EbbinghausScheduler
import com.example.wordcurve.ui.UiState
import com.example.wordcurve.ui.common.ErrorView
import com.example.wordcurve.ui.common.LoadingView
import com.example.wordcurve.ui.common.formatDateTime
import com.example.wordcurve.ui.common.stageLabel
import com.example.wordcurve.ui.vmFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    vm: DetailViewModel = viewModel(key = "detail$id", factory = vmFactory { DetailViewModel(id, it.repository) })
) {
    val state by vm.word.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("单词详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回") }
                },
                actions = {
                    IconButton(onClick = { onEdit(id) }) { Icon(Icons.Default.Edit, contentDescription = "编辑") }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, contentDescription = "删除") }
                }
            )
        }
    ) { padding ->
        when (val s = state) {
            is UiState.Loading -> LoadingView(Modifier.padding(padding))
            is UiState.Error -> ErrorView(s.message, modifier = Modifier.padding(padding))
            is UiState.Success -> WordDetailBody(s.data, logs.map { it.correct to it.timestamp }, Modifier.padding(padding))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("删除单词？") },
            text = { Text("该单词及其复习记录将被永久删除。") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; vm.delete(onBack) }) { Text("删除") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("取消") } }
        )
    }
}

@Composable
private fun WordDetailBody(word: Word, logs: List<Pair<Boolean, Long>>, modifier: Modifier = Modifier) {
    val retention = EbbinghausScheduler.retention(word.stage, word.lastReviewAt, System.currentTimeMillis())

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(word.term, style = MaterialTheme.typography.headlineLarge)
        if (word.phonetic.isNotBlank()) {
            Text(word.phonetic, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        Text(word.meaning, style = MaterialTheme.typography.titleLarge)
        if (word.example.isNotBlank()) {
            Text(word.example, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        HorizontalDivider()

        InfoRow("记忆阶段", stageLabel(word.stage))
        InfoRow("下次复习", if (word.stage == 0) "尚未开始学习" else formatDateTime(word.nextReviewAt))
        InfoRow("答对 / 答错", "${word.correctCount} / ${word.wrongCount}")
        if (retention != null) {
            InfoRow("估算保持率", "${(retention * 100).toInt()}%")
            LinearProgressIndicator(progress = { retention.toFloat() }, modifier = Modifier.fillMaxWidth())
        }

        if (logs.isNotEmpty()) {
            HorizontalDivider()
            Text("最近复习", style = MaterialTheme.typography.titleMedium)
            logs.forEach { (ok, time) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatDateTime(time))
                    Text(if (ok) "✓ 认识" else "✗ 不认识", color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value)
    }
}
