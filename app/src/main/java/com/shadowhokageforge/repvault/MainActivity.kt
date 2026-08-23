package com.shadowhokageforge.repvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.shadowhokageforge.repvault.di.LocalAppContainer
import com.shadowhokageforge.repvault.ui.RepVaultApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as RepVaultApplication).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                RepVaultApp()
            }
        }
    }
}
