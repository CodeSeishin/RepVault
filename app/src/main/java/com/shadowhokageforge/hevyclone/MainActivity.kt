package com.shadowhokageforge.hevyclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.shadowhokageforge.hevyclone.di.LocalAppContainer
import com.shadowhokageforge.hevyclone.ui.HevyApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as HevyApplication).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                HevyApp()
            }
        }
    }
}
