package com.shadowhokageforge.hevyclone.ui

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
import com.shadowhokageforge.hevyclone.di.LocalAppContainer
import com.shadowhokageforge.hevyclone.domain.model.RootTab
import com.shadowhokageforge.hevyclone.ui.navigation.HevyNavHost
import com.shadowhokageforge.hevyclone.ui.theme.HevyAppTheme
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme
import kotlinx.coroutines.flow.first

@Composable
fun HevyApp() {
    val container = LocalAppContainer.current
    HevyAppTheme {
        val navController = rememberNavController()
        var selectedTab by rememberSaveable { mutableStateOf(RootTab.HISTORY) }

        LaunchedEffect(Unit) {
            selectedTab = container.preferencesRepository.prefs.first().startTab
        }

        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HevyTheme.colors.appSurface)
                .statusBarsPadding(),
        ) {
            HevyNavHost(
                navController = navController,
                selectedTab = selectedTab,
                onSelectedTabChange = { selectedTab = it },
            )
        }
    }
}
