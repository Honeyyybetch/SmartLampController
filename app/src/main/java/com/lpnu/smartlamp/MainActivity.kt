package com.lpnu.smartlamp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lpnu.smartlamp.presentation.root.RootScreen
import com.lpnu.smartlamp.presentation.theme.SmartLampTheme

/** Єдина Activity: тема + RootScreen (усі вкладки). Залежності надає Koin. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartLampTheme {
                RootScreen()
            }
        }
    }
}
