package com.shadowhokageforge.hevyclone.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.shadowhokageforge.hevyclone.domain.model.RootTab
import com.shadowhokageforge.hevyclone.ui.active.ActiveWorkoutRoute
import com.shadowhokageforge.hevyclone.ui.detail.WorkoutDetailRoute
import com.shadowhokageforge.hevyclone.ui.editworkout.EditWorkoutRoute
import com.shadowhokageforge.hevyclone.ui.newexercise.NewExerciseRoute
import com.shadowhokageforge.hevyclone.ui.picker.ExercisePickerRoute
import com.shadowhokageforge.hevyclone.ui.root.RootRoute
import com.shadowhokageforge.hevyclone.ui.routine.RoutineEditorRoute

@Composable
fun HevyNavHost(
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
                onAddExercise = { navController.navigate(ExercisePicker(target = com.shadowhokageforge.hevyclone.domain.model.PickerTarget.WORKOUT_EDIT)) },
                onReplaceExercise = { index ->
                    navController.navigate(
                        ExercisePicker(target = com.shadowhokageforge.hevyclone.domain.model.PickerTarget.WORKOUT_EDIT, replaceIndex = index),
                    )
                },
            )
        }
        composable<RoutineEditor> {
            RoutineEditorRoute(
                onDone = { navController.popBackStack() },
                onAddExercise = { navController.navigate(ExercisePicker(target = com.shadowhokageforge.hevyclone.domain.model.PickerTarget.ROUTINE_DRAFT)) },
                onReplaceExercise = { index ->
                    navController.navigate(
                        ExercisePicker(target = com.shadowhokageforge.hevyclone.domain.model.PickerTarget.ROUTINE_DRAFT, replaceIndex = index),
                    )
                },
            )
        }
        composable<ActiveWorkout> {
            ActiveWorkoutRoute(
                onFinished = {
                    onSelectedTabChange(RootTab.HISTORY)
                    navController.popBackStack(Root, inclusive = false)
                },
                onDiscarded = {
                    onSelectedTabChange(RootTab.WORKOUT)
                    navController.popBackStack(Root, inclusive = false)
                },
                onAddExercise = { navController.navigate(ExercisePicker(target = com.shadowhokageforge.hevyclone.domain.model.PickerTarget.ACTIVE_WORKOUT)) },
                onReplaceExercise = { index ->
                    navController.navigate(
                        ExercisePicker(target = com.shadowhokageforge.hevyclone.domain.model.PickerTarget.ACTIVE_WORKOUT, replaceIndex = index),
                    )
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
