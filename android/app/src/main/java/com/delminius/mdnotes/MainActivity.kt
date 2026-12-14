package com.delminius.mdnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.delminius.mdnotes.core.navigation.AppNavDisplay
import com.delminius.mdnotes.ui.theme.MDNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MDNotesTheme {
                AppNavDisplay()
            }
        }
    }
}
