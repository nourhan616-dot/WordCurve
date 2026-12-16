package com.example.wordcurve.ui.settings

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wordcurve.reminder.NotificationHelper
import com.example.wordcurve.ui.vmFactory
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    vm: SettingsViewModel = viewModel(
        factory = vmFactory { SettingsViewModel(it.settings, it.repository, it.context) }
    )
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reminder by vm.reminder.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    // 通知权限状态；用户去系统设置里改完回来时（ON_RESUME）重新检查
    var granted by remember { mutableStateOf(NotificationHelper.hasPermission(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = NotificationHelper.hasPermission(context) }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.messageShown()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        granted = ok
        if (ok) {
            vm.setReminderEnabled(true)
        } else {
            // 降级：不开启提醒，但 App 其它功能完全不受影响
            vm.setReminderEnabled(false)
            scope.launch { snackbar.showSnackbar("未授予通知权限，每日提醒已保持关闭") }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.importCsv(uri)
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding)) {
            Text("设置", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(20.dp))

            ListItem(
                headlineContent = { Text("每日复习提醒") },
                supportingContent = { Text("到点通知你有多少单词需要复习") },
                trailingContent = {
                    Switch(
                        checked = reminder.enabled && granted,
                        onCheckedChange = { want ->
                            when {
                                !want -> vm.setReminderEnabled(false)
                                granted -> vm.setReminderEnabled(true)
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                else -> vm.setReminderEnabled(true)
                            }
                        }
                    )
                }
            )

            if (!granted) {
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("通知权限未开启：不会弹出提醒，但不影响学习，首页仍会显示待复习数量。")
                        TextButton(onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            )
                        }) { Text("去系统设置开启") }
                    }
                }
            }

            ListItem(
                headlineContent = { Text("提醒时间") },
                trailingContent = { Text("%02d:%02d".format(reminder.hour, reminder.minute)) },
                modifier = Modifier.clickable(enabled = reminder.enabled && granted) {
                    TimePickerDialog(
                        context,
                        { _, h, m -> vm.setReminderTime(h, m) },
                        reminder.hour, reminder.minute, true
                    ).show()
                }
            )
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("导入词库") },
                supportingContent = { Text("CSV（UTF-8）：单词,释义,音标,例句；音标、例句可省略") }
            )
            Button(
                onClick = { importLauncher.launch(arrayOf("text/*", "application/csv")) },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) { Text("选择 CSV 文件") }
        }
    }
}
