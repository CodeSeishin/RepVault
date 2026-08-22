package com.shadowhokageforge.repvault.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.shadowhokageforge.repvault.domain.model.RootTab
import com.shadowhokageforge.repvault.ui.active.ActiveWorkoutRoute
import com.shadowhokageforge.repvault.ui.detail.WorkoutDetailRoute
import com.shadowhokageforge.repvault.ui.editworkout.EditWorkoutRoute
import com.shadowhokageforge.repvault.ui.finish.FinishWorkoutRoute
import com.shadowhokageforge.repvault.ui.newexercise.NewExerciseRoute
import com.shadowhokageforge.repvault.ui.picker.ExercisePickerRoute
import com.shadowhokageforge.repvault.ui.root.RootRoute
import com.shadowhokageforge.repvault.ui.routine.RoutineEditorRoute

@Composable
fun RepVaultNavHost(
    navController: NavHostController,
    selectedTab: RootTab,
    onSelectedTabChange: (RootTab) -> Unit,
) {
    NavHost(navController = navController, startDestination = Root) {
        composable<Root> {
            RootRoute(
                selectedTab = selectedTab,
                onSelectedTabChange = onSelectedTabChange,
                onWorkoutClick = { id -> navController.navigate(WorkoutDetail(id)) },
                onStartWorkout = { navController.navigate(ActiveWorkout) },
                onOpenRoutineEditor = { routineId -> navController.navigate(RoutineEditor(routineId)) },
            )
        }
        composable<WorkoutDetail> { entry ->
            val args = entry.toRoute<WorkoutDetail>()
            WorkoutDetailRoute(
                workoutId = args.workoutId,
                onBack = { navController.popBackStack() },
                onEdit = { workoutId -> navController.navigate(EditWorkout(workoutId)) },
            )
        }
        composable<EditWorkout> { entry ->
            val args = entry.toRoute<EditWorkout>()
            EditWorkoutRoute(
                workoutId = args.workoutId,
                onDone = { navController.popBackStack() },
                onAddExercise = { navController.navigate(ExercisePicker(target = com.shadowhokageforge.repvault.domain.model.PickerTarget.WORKOUT_EDIT)) },
                onReplaceExercise = { index ->
                    navController.navigate(
                        ExercisePicker(target = com.shadowhokageforge.repvault.domain.model.PickerTarget.WORKOUT_EDIT, replaceIndex = index),
                    )
                },
            )
        }
        composable<RoutineEditor> {
            RoutineEditorRoute(
                onDone = { navController.popBackStack() },
                onAddExercise = { navController.navigate(ExercisePicker(target = com.shadowhokageforge.repvault.domain.model.PickerTarget.ROUTINE_DRAFT)) },
                onReplaceExercise = { index ->
                    navController.navigate(
                        ExercisePicker(target = com.shadowhokageforge.repvault.domain.model.PickerTarget.ROUTINE_DRAFT, replaceIndex = index),
                    )
                },
            )
        }
        composable<ActiveWorkout> {
            ActiveWorkoutRoute(
                onNavigateToFinish = { navController.navigate(FinishWorkout) },
                onDiscarded = {
                    onSelectedTabChange(RootTab.WORKOUT)
                    navController.popBackStack(Root, inclusive = false)
                },
                onAddExercise = { navController.navigate(ExercisePicker(target = com.shadowhokageforge.repvault.domain.model.PickerTarget.ACTIVE_WORKOUT)) },
                onReplaceExercise = { index ->
                    navController.navigate(
                        ExercisePicker(target = com.shadowhokageforge.repvault.domain.model.PickerTarget.ACTIVE_WORKOUT, replaceIndex = index),
                    )
                },
            )
        }
        composable<FinishWorkout> {
            FinishWorkoutRoute(
                onSaved = {
                    onSelectedTabChange(RootTab.HISTORY)
                    navController.popBackStack(Root, inclusive = false)
                },
                onBack = { navController.popBackStack() },
                onDiscarded = {
                    onSelectedTabChange(RootTab.WORKOUT)
                    navController.popBackStack(Root, inclusive = false)
                },
            )
        }
        composable<ExercisePicker> { entry ->
            val args = entry.toRoute<ExercisePicker>()
            ExercisePickerRoute(
                target = args.target,
                replaceIndex = args.replaceIndex,
                onCancel = { navController.popBackStack() },
                onConfirmed = { navController.popBackStack() },
                onCreateExercise = { navController.navigate(NewExercise) },
            )
        }
        composable<NewExercise> {
            NewExerciseRoute(
                onBack = { navController.popBackStack() },
                onCreated = { navController.popBackStack() },
            )
        }
    }
}
