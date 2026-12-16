package com.example.wordcurve.dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.dashboard.domain.DashboardStats

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: DashboardViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }
    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.messageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("学习看板") },
                actions = {
                    IconButton(onClick = { vm.export { context.startActivity(it) } }) {
                        Icon(Icons.Default.Share, contentDescription = "导出 CSV")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val s = state) {
            is UiState.Loading -> LoadingView(modifier)
            is UiState.Error -> ErrorView(s.message, vm::load, modifier)
            is UiState.Success ->
                if (s.data.total == 0) EmptyView("主 App 里还没有单词", modifier)
                else DashboardContent(s.data, vm::resetWord, modifier)
        }
    }
}

@Composable
private fun DashboardContent(stats: DashboardStats, onReset: (Long) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionCard("总览") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("词库 ${stats.total}　已掌握 ${stats.mastered}")
                    Text("新词 ${stats.newCount}　待复习 ${stats.dueNow}")
                    Text("累计复习 ${stats.totalReviews} 次", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                AccuracyRing(stats.accuracy)
            }
        }
        SectionCard("记忆阶段分布") { StageBarChart(stats.stageCounts) }
        SectionCard("最近 14 天复习量（绿：认识，红：不认识）") { DailyBarChart(stats.recentDays) }
        SectionCard("易错单词 Top 5") {
            if (stats.weakWords.isEmpty()) {
                Text("暂无错题记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                stats.weakWords.forEach { w ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${w.term}　答错 ${w.wrongCount} / 答对 ${w.correctCount}")
                        TextButton(onClick = { onReset(w.id) }) { Text("重置进度") }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
