package com.shadowhokageforge.hevyclone.di

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided - wrap content in HevyApp/CompositionLocalProvider")
}
