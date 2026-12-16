package com.example.wordcurve.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.ui.UiState
import com.example.wordcurve.ui.common.EmptyView
import com.example.wordcurve.ui.common.ErrorView
import com.example.wordcurve.ui.common.LoadingView
import com.example.wordcurve.ui.common.stageLabel
import com.example.wordcurve.ui.vmFactory

@Composable
fun WordListScreen(
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit,
    vm: WordListViewModel = viewModel(factory = vmFactory { WordListViewModel(it.repository) })
) {
    val query by vm.query.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "新增单词") }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = vm::onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("搜索单词或释义") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )
            when (val s = state) {
                is UiState.Loading -> LoadingView()
                is UiState.Error -> ErrorView(s.message, onRetry = vm::retry)
                is UiState.Success ->
                    if (s.data.isEmpty()) {
                        EmptyView(if (query.isBlank()) "词库还是空的，点右下角按钮添加单词" else "没有找到匹配的单词")
                    } else {
                        LazyColumn {
                            items(s.data, key = { it.id }) { word ->
                                ListItem(
                                    headlineContent = { Text(word.term) },
                                    supportingContent = {
                                        Text(word.meaning, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    },
                                    trailingContent = {
                                        Text(
                                            stageLabel(word.stage),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    },
                                    modifier = Modifier.clickable { onOpen(word.id) }
                                )
                                HorizontalDivider()
                            }
                        }
                    }
            }
        }
    }
}
