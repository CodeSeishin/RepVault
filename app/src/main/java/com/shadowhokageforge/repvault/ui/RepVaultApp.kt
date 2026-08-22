package com.shadowhokageforge.repvault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.shadowhokageforge.repvault.di.LocalAppContainer
import com.shadowhokageforge.repvault.domain.model.RootTab
import com.shadowhokageforge.repvault.ui.navigation.RepVaultNavHost
import com.shadowhokageforge.repvault.ui.theme.RepVaultAppTheme
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.flow.first

@Composable
fun RepVaultApp() {
    val container = LocalAppContainer.current
    RepVaultAppTheme {
        val navController = rememberNavController()
        var selectedTab by rememberSaveable { mutableStateOf(RootTab.HISTORY) }

        LaunchedEffect(Unit) {
            selectedTab = container.preferencesRepository.prefs.first().startTab
        }

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RepVaultTheme.colors.appSurface)
                .statusBarsPadding(),
        ) {
            RepVaultNavHost(
                navController = navController,
                selectedTab = selectedTab,
                onSelectedTabChange = { selectedTab = it },
            )
        }
    }
}
