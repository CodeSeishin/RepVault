package com.shadowhokageforge.repvault.ui.root

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.shadowhokageforge.repvault.domain.model.RootTab
import com.shadowhokageforge.repvault.ui.components.RepVaultBottomNav
import com.shadowhokageforge.repvault.ui.history.HistoryRoute
import com.shadowhokageforge.repvault.ui.profile.ProfileRoute
import com.shadowhokageforge.repvault.ui.theme.RepVaultTheme
import com.shadowhokageforge.repvault.ui.workout.WorkoutRoute

@Composable
fun RootRoute(
    selectedTab: RootTab,
    onSelectedTabChange: (RootTab) -> Unit,
    onWorkoutClick: (String) -> Unit,
    onStartWorkout: () -> Unit,
    onOpenRoutineEditor: (String?) -> Unit,
    onOpenExerciseLibrary: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenWeightHistory: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = selectedTab.ordinal, pageCount = { RootTab.entries.size })

    // Bottom-nav tap -> pager: only animate if the pager isn't already there.
    LaunchedEffect(selectedTab) {
        if (pagerState.currentPage != selectedTab.ordinal) {
            pagerState.animateScrollToPage(selectedTab.ordinal)
        }
    }
    // Swipe settle -> hoisted tab state, so bottom-nav highlight and callers stay in sync.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val tab = RootTab.entries[page]
            if (tab != selectedTab) onSelectedTabChange(tab)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(RepVaultTheme.colors.appSurface)) {
        Box(modifier = Modifier.weight(1f)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                when (RootTab.entries[page]) {
                    RootTab.HISTORY -> HistoryRoute(onWorkoutClick = onWorkoutClick)
                    RootTab.WORKOUT -> WorkoutRoute(
                        onStartWorkout = onStartWorkout,
                        onOpenRoutineEditor = onOpenRoutineEditor,
                        onOpenExerciseLibrary = onOpenExerciseLibrary,
                    )
                    RootTab.PROFILE -> ProfileRoute(onEditProfile = onEditProfile, onOpenWeightHistory = onOpenWeightHistory)
                }
            }
            ActiveSessionBannerRoute(onResume = onStartWorkout, modifier = Modifier.align(Alignment.BottomCenter))
        }
        RepVaultBottomNav(selected = selectedTab, onSelect = onSelectedTabChange)
    }
}
