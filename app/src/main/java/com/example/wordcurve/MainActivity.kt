package com.example.wordcurve

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.wordcurve.ui.AppNavHost
import com.example.wordcurve.ui.theme.WordCurveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WordCurveTheme {
                AppNavHost()
            }
        }
    }
}
