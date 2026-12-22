package com.joaquim.recimechallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.joaquim.recimechallenge.core.designsystem.theme.AppTheme
import com.joaquim.recimechallenge.recipes.presentation.browser.RecipeBrowser

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                RecipeBrowser()
            }
        }
    }
}
