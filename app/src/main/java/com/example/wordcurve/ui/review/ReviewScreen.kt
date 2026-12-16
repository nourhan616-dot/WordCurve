package com.example.wordcurve.ui.review

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.data.Word
import com.example.wordcurve.ui.UiState
import com.example.wordcurve.ui.common.EmptyView
import com.example.wordcurve.ui.common.ErrorView
import com.example.wordcurve.ui.common.LoadingView
import com.example.wordcurve.ui.vmFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    onBack: () -> Unit,
    vm: ReviewViewModel = viewModel(factory = vmFactory { ReviewViewModel(it.repository) })
) {
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val s = state
                    Text(if (s is UiState.Success) "学习  ${s.data.done} / ${s.data.total}" else "学习")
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
                    ui.total == 0 -> EmptyView("现在没有需要学习或复习的单词", modifier)
                    ui.current == null -> FinishedView(ui, onBack, modifier)
                    else -> CardView(ui, ui.current, vm::reveal, vm::answer, modifier)
                }
            }
        }
    }
}

@Composable
private fun CardView(
    ui: ReviewUi,
    word: Word,
    onReveal: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        LinearProgressIndicator(
            progress = { if (ui.total == 0) 0f else ui.done.toFloat() / ui.total },
            modifier = Modifier.fillMaxWidth()
        )
        Card(Modifier.fillMaxWidth().weight(1f).clickable(enabled = !ui.revealed, onClick = onReveal)) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(word.term, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
                if (word.phonetic.isNotBlank()) {
                    Text(word.phonetic, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (ui.revealed) {
                    Text(
                        word.meaning,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                    if (word.example.isNotBlank()) {
                        Text(
                            word.example,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                } else {
                    Text(
                        "点击卡片显示释义",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 24.dp)
                    )
                }
            }
        }
        if (!ui.revealed) {
            Button(onClick = onReveal, modifier = Modifier.fillMaxWidth()) { Text("显示释义") }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onAnswer(false) }, modifier = Modifier.weight(1f)) { Text("不认识") }
                Button(onClick = { onAnswer(true) }, modifier = Modifier.weight(1f)) { Text("认识") }
            }
        }
    }
}

@Composable
private fun FinishedView(ui: ReviewUi, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("本轮完成", style = MaterialTheme.typography.headlineMedium)
        Text("认识 ${ui.correct} / ${ui.total}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 16.dp))
        Text("答错的单词会在 5 分钟后重新进入复习队列", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(onClick = onBack, modifier = Modifier.padding(top = 24.dp)) { Text("返回首页") }
    }
}
