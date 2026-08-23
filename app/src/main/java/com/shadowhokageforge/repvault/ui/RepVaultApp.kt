package com.shadowhokageforge.repvault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.shadowhokageforge.repvault.di.LocalAppContainer
import com.shadowhokageforge.repvault.domain.model.RootTab
import com.shadowhokageforge.repvault.ui.navigation.RepVaultNavHost
import com.shadowhokageforge.repvault.ui.onboarding.OnboardingRoute
import com.shadowhokageforge.repvault.ui.theme.RepVaultAppTheme
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import kotlinx.coroutines.flow.first

/** Loading has no visible content (no spinner flash); the gate resolves once the profile flow emits. */
private sealed interface AppLoadState {
    data object Loading : AppLoadState
    data object NeedsOnboarding : AppLoadState
    data object Ready : AppLoadState
}

@Composable
fun RepVaultApp() {
    val container = LocalAppContainer.current
    RepVaultAppTheme {
        val navController = rememberNavController()
        var selectedTab by rememberSaveable { mutableStateOf(RootTab.HISTORY) }
        var loadState by remember { mutableStateOf<AppLoadState>(AppLoadState.Loading) }

        LaunchedEffect(Unit) {
            selectedTab = container.preferencesRepository.prefs.first().startTab
        }

        LaunchedEffect(Unit) {
            container.profileRepository.observe().collect { profile ->
                loadState = if (profile == null) AppLoadState.NeedsOnboarding else AppLoadState.Ready
            }
        }

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RepVaultTheme.colors.appSurface)
                .statusBarsPadding(),
        ) {
            when (loadState) {
                AppLoadState.Loading -> {}
                AppLoadState.NeedsOnboarding -> OnboardingRoute(onDone = {})
                AppLoadState.Ready -> RepVaultNavHost(
                    navController = navController,
                    selectedTab = selectedTab,
                    onSelectedTabChange = { selectedTab = it },
                )
            }
        }
    }
}
