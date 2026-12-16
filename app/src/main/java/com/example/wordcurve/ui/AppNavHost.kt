package com.example.wordcurve.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.wordcurve.ui.detail.DetailScreen
import com.example.wordcurve.ui.edit.EditScreen
import com.example.wordcurve.ui.home.HomeScreen
import com.example.wordcurve.ui.list.WordListScreen
import com.example.wordcurve.ui.quiz.QuizScreen
import com.example.wordcurve.ui.review.ReviewScreen

private data class TopLevelItem(val route: String, val label: String, val icon: ImageVector)

private val topLevelItems = listOf(
    TopLevelItem(Routes.HOME, "首页", Icons.Default.Home),
    TopLevelItem(Routes.LIST, "词库", Icons.AutoMirrored.Filled.List),
    TopLevelItem(Routes.SETTINGS, "设置", Icons.Default.Settings),
)

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route

    Scaffold(
        bottomBar = {
            // 只在三个一级页面显示底部栏，二级页面（详情/复习等）全屏
            if (topLevelItems.any { it.route == currentRoute }) {
                NavigationBar {
                    topLevelItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onStartReview = { nav.navigate(Routes.REVIEW) },
                    onStartQuiz = { nav.navigate(Routes.QUIZ) }
                )
            }
            composable(Routes.LIST) {
                WordListScreen(
                    onOpen = { nav.navigate(Routes.detail(it)) },
                    onAdd = { nav.navigate(Routes.edit()) }
                )
            }
            composable(Routes.SETTINGS) { Placeholder("设置") }
            composable(Routes.REVIEW) { ReviewScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.QUIZ) { QuizScreen(onBack = { nav.popBackStack() }) }
            composable(
                Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                DetailScreen(
                    id = id,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate(Routes.edit(it)) }
                )
            }
            composable(
                Routes.EDIT,
                arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: -1L
                EditScreen(id = id, onDone = { nav.popBackStack() })
            }
        }
    }
}

@Composable
private fun Placeholder(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(title) }
}
