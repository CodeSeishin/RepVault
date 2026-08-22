package com.shadowhokageforge.hevyclone.di

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

/** Explicit VM construction against [AppContainer] - no Hilt/KSP-for-DI (plan §1). */
@Composable
inline fun <reified VM : ViewModel> appViewModel(crossinline factory: (AppContainer) -> VM): VM {
    val container = LocalAppContainer.current
    return viewModel(
        factory = viewModelFactory {
            initializer { factory(container) }
        },
    )
}
