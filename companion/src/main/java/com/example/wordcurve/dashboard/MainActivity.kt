package com.example.wordcurve.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.wordcurve.dashboard.ui.DashboardScreen
import com.example.wordcurve.dashboard.ui.DashboardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DashboardTheme { DashboardScreen() }
        }
    }
}
