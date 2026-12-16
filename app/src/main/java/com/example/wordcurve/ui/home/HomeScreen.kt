package com.example.wordcurve.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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

@Composable
fun HomeScreen(
    onStartReview: () -> Unit,
    onStartQuiz: () -> Unit,
    vm: HomeViewModel = viewModel(factory = vmFactory { HomeViewModel(it.repository) })
) {
    val state by vm.state.collectAsStateWithLifecycle()
    when (val s = state) {
        is UiState.Loading -> LoadingView()
        is UiState.Error -> ErrorView(s.message)
        is UiState.Success ->
            if (s.data.total == 0) EmptyView("词库为空，请到「词库」页添加单词，或在「设置」里导入 CSV")
            else HomeContent(s.data, onStartReview, onStartQuiz)
    }
}

@Composable
private fun HomeContent(stats: HomeStats, onStartReview: () -> Unit, onStartQuiz: () -> Unit) {
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("忆刻", style = MaterialTheme.typography.headlineMedium)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("今日待复习", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${stats.due}", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Text("今日已复习 ${stats.reviewedToday} 次")
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("词库总数", stats.total, Modifier.weight(1f))
            StatCard("未学新词", stats.newCount, Modifier.weight(1f))
            StatCard("已掌握", stats.mastered, Modifier.weight(1f))
        }

        val canStudy = stats.due + stats.newCount > 0
        Button(onClick = onStartReview, enabled = canStudy, modifier = Modifier.fillMaxWidth()) {
            Text(if (canStudy) "开始学习" else "今天的任务已完成")
        }
        OutlinedButton(onClick = onStartQuiz, enabled = stats.total >= 4, modifier = Modifier.fillMaxWidth()) {
            Text(if (stats.total >= 4) "单词测验" else "单词测验（至少需要 4 个单词）")
        }
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$value", style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
