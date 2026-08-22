package com.shadowhokageforge.hevyclone.ui.root

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.shadowhokageforge.hevyclone.domain.model.RootTab
import com.shadowhokageforge.hevyclone.ui.components.HevyBottomNav
import com.shadowhokageforge.hevyclone.ui.history.HistoryRoute
import com.shadowhokageforge.hevyclone.ui.profile.ProfileRoute
import com.shadowhokageforge.hevyclone.ui.theme.HevyTheme
import com.shadowhokageforge.hevyclone.ui.workout.WorkoutRoute

@Composable
fun RootRoute(
    selectedTab: RootTab,
    onSelectedTabChange: (RootTab) -> Unit,
    onWorkoutClick: (String) -> Unit,
    onStartWorkout: () -> Unit,
    onOpenRoutineEditor: (String?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(HevyTheme.colors.appSurface)) {
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                RootTab.HISTORY -> HistoryRoute(onWorkoutClick = onWorkoutClick)
                RootTab.WORKOUT -> WorkoutRoute(onStartWorkout = onStartWorkout, onOpenRoutineEditor = onOpenRoutineEditor)
                RootTab.PROFILE -> ProfileRoute()
            }
        }
        HevyBottomNav(selected = selectedTab, onSelect = onSelectedTabChange)
    }
}
