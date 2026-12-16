package com.example.wordcurve.ui.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.ui.common.LoadingView
import com.example.wordcurve.ui.vmFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    id: Long,
    onDone: () -> Unit,
    vm: EditViewModel = viewModel(key = "edit$id", factory = vmFactory { EditViewModel(id, it.repository) })
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isNew) "新增单词" else "编辑单词") },
                navigationIcon = {
                    IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回") }
                }
            )
        }
    ) { padding ->
        if (vm.loading) {
            LoadingView(Modifier.padding(padding))
        } else {
            Column(
                Modifier.padding(padding).padding(16.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(vm.term, { vm.term = it }, Modifier.fillMaxWidth(), label = { Text("单词 *") }, singleLine = true)
                OutlinedTextField(vm.phonetic, { vm.phonetic = it }, Modifier.fillMaxWidth(), label = { Text("音标") }, singleLine = true)
                OutlinedTextField(vm.meaning, { vm.meaning = it }, Modifier.fillMaxWidth(), label = { Text("释义 *") })
                OutlinedTextField(vm.example, { vm.example = it }, Modifier.fillMaxWidth(), label = { Text("例句") })
                vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(onClick = { vm.save(onDone) }, enabled = !vm.saving, modifier = Modifier.fillMaxWidth()) {
                    Text(if (vm.saving) "保存中…" else "保存")
                }
            }
        }
    }
}
