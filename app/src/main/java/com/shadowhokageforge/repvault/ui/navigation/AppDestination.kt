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

/** [forPicker] gates whether creating an exercise pre-selects it in a picker (issue #1 - the
 * Exercise Library opens this same screen but has no picker to hand a selection back to). */
@Serializable
data class NewExercise(val forPicker: Boolean = true)

@Serializable
data object ExerciseLibrary

@Serializable
data class ExerciseDetail(val exerciseId: Long)

@Serializable
data object EditProfile

@Serializable
data object WeightHistory
