package com.victorious.akbaracademy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.victorious.akbaracademy.ui.AkbarApp
import com.victorious.akbaracademy.ui.theme.AkbarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF0B0F1A.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF0B0F1A.toInt()),
        )
        super.onCreate(savedInstanceState)
        setContent {
            AkbarTheme {
                AkbarApp()
            }
        }
    }
}
