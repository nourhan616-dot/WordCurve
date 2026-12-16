package com.example.wordcurve.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.ui.UiState
import com.example.wordcurve.ui.common.EmptyView
import com.example.wordcurve.ui.common.ErrorView
import com.example.wordcurve.ui.common.LoadingView
import com.example.wordcurve.ui.vmFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onBack: () -> Unit,
    vm: QuizViewModel = viewModel(factory = vmFactory { QuizViewModel(it.repository) })
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val s = state
                    val title = if (s is UiState.Success && s.data.questions.isNotEmpty() && !s.data.finished)
                        "测验  ${s.data.index + 1} / ${s.data.questions.size}" else "测验"
                    Text(title)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回") }
                }
            )
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            is UiState.Loading -> LoadingView(modifier)
            is UiState.Error -> ErrorView(s.message, onRetry = vm::load, modifier = modifier)
            is UiState.Success -> {
                val ui = s.data
                when {
                    ui.questions.isEmpty() -> EmptyView("词库中至少需要 ${QuizViewModel.MIN_WORDS} 个单词才能测验", modifier)
                    ui.finished -> ResultView(ui, vm::load, onBack, modifier)
                    else -> QuestionView(ui, vm::select, vm::next, modifier)
                }
            }
        }
    }
}

@Composable
private fun QuestionView(ui: QuizUi, onSelect: (Int) -> Unit, onNext: () -> Unit, modifier: Modifier = Modifier) {
    val q = ui.questions[ui.index]
    val answered = ui.selected != null

    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("下面哪个是它的释义？", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(q.word.term, style = MaterialTheme.typography.displaySmall)
        if (q.word.phonetic.isNotBlank()) Text(q.word.phonetic, color = MaterialTheme.colorScheme.primary)

        q.options.forEachIndexed { i, text ->
            // 答题后：正确项高亮为主色，选错的项高亮为错误色
            val container = when {
                !answered -> androidx.compose.ui.graphics.Color.Transparent
                i == q.answerIndex -> MaterialTheme.colorScheme.primaryContainer
                i == ui.selected -> MaterialTheme.colorScheme.errorContainer
                else -> androidx.compose.ui.graphics.Color.Transparent
            }
            OutlinedButton(
                onClick = { onSelect(i) },
                enabled = !answered || i == q.answerIndex || i == ui.selected,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = container),
                modifier = Modifier.fillMaxWidth()
            ) { Text(text) }
        }

        if (answered) {
            val last = ui.index == ui.questions.lastIndex
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text(if (last) "查看结果" else "下一题") }
        }
    }
}

@Composable
private fun ResultView(ui: QuizUi, onRetry: () -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("测验完成", style = MaterialTheme.typography.headlineMedium)
        Text(
            "${ui.score} / ${ui.questions.size}",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBack) { Text("返回") }
            Button(onClick = onRetry) { Text("再来一组") }
        }
    }
}
