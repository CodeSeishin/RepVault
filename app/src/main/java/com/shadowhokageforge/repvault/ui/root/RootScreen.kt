package com.shadowhokageforge.repvault.ui.root

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
    Column(modifier = Modifier.fillMaxSize().background(RepVaultTheme.colors.appSurface)) {
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                RootTab.HISTORY -> HistoryRoute(onWorkoutClick = onWorkoutClick)
                RootTab.WORKOUT -> WorkoutRoute(
                    onStartWorkout = onStartWorkout,
                    onOpenRoutineEditor = onOpenRoutineEditor,
                    onOpenExerciseLibrary = onOpenExerciseLibrary,
                )
                RootTab.PROFILE -> ProfileRoute(onEditProfile = onEditProfile, onOpenWeightHistory = onOpenWeightHistory)
            }
            ActiveSessionBannerRoute(onResume = onStartWorkout, modifier = Modifier.align(Alignment.BottomCenter))
        }
        RepVaultBottomNav(selected = selectedTab, onSelect = onSelectedTabChange)
    }
}
