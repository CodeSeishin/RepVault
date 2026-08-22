package com.shadowhokageforge.repvault.ui.navigation

import com.shadowhokageforge.repvault.domain.model.PickerTarget
import kotlinx.serialization.Serializable

@Serializable
data object Root

@Serializable
data class WorkoutDetail(val workoutId: String)

@Serializable
data class RoutineEditor(val routineId: String? = null)

@Serializable
data class EditWorkout(val workoutId: String)

@Serializable
data object ActiveWorkout

@Serializable
data object FinishWorkout

@Serializable
data class ExercisePicker(val target: PickerTarget, val replaceIndex: Int = -1)

@Serializable
data object NewExercise
