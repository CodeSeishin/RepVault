package com.shadowhokageforge.repvault.di

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided - wrap content in RepVaultApp/CompositionLocalProvider")
}
