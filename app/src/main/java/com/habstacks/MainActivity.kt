package com.habstacks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.habstacks.ui.HabStacksNavigation
import com.habstacks.ui.theme.HabStacksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabStacksTheme {
                HabStacksNavigation()
            }
        }
    }
}
