package com.shadowhokageforge.repvault.domain.model

import kotlinx.serialization.Serializable

/** Internal exercise types - these determine the set-field schema (contract §8). */
@Serializable
enum class ExerciseType {
    WEIGHTS,
    BODYWEIGHT,
    DURATION,
    DISTANCE,
    WEIGHT_DISTANCE,
}

/**
 * The 8 display types offered on the New Exercise screen. The bundle's `typeMap` collapses
 * these onto the 5 internal [ExerciseType]s - notably WEIGHTED_BODYWEIGHT and
 * ASSISTED_BODYWEIGHT both become WEIGHTS, and DURATION_WEIGHT becomes DURATION (its weight
 * field is dropped). Preserved verbatim - see plan §8 "Set field schema".
 */
enum class ExerciseDisplayType(
    val label: String,
    val internalType: ExerciseType,
    val unitsLabel: String,
    val example: String,
) {
    WEIGHTS_REPS("Weights & Reps", ExerciseType.WEIGHTS, "REPS + KG", "Bench Press, Squat"),
    BODYWEIGHT_REPS("Bodyweight Reps", ExerciseType.BODYWEIGHT, "REPS", "Pull Up, Sit Up"),
    WEIGHTED_BODYWEIGHT("Weighted Bodyweight", ExerciseType.WEIGHTS, "REPS + KG", "Weighted Pull Up"),
    ASSISTED_BODYWEIGHT("Assisted Bodyweight", ExerciseType.WEIGHTS, "REPS − KG", "Assisted Pull Up"),
    DURATION("Duration", ExerciseType.DURATION, "TIME", "Plank, Yoga, Stretching"),
    DURATION_WEIGHT("Duration & Weight", ExerciseType.DURATION, "KG + TIME", "Weighted Plank, Wall Sit"),
    DISTANCE_DURATION("Distance & Duration", ExerciseType.DISTANCE, "TIME + KM", "Running, Cycling, Rowing"),
    WEIGHT_DISTANCE("Weight & Distance", ExerciseType.WEIGHT_DISTANCE, "KG + KM", "Farmers Walk, Suitcase Carry"),
}

/** The 20 muscle groups from ui-spec.md §12, plus OTHER. */
@Serializable
enum class MuscleGroup(val label: String) {
    ABDOMINALS("Abdominals"),
    ABDUCTORS("Abductors"),
    ADDUCTORS("Adductors"),
    BICEPS("Biceps"),
    CALVES("Calves"),
    CARDIO("Cardio"),
    CHEST("Chest"),
    FOREARMS("Forearms"),
    FULL_BODY("Full Body"),
    GLUTES("Glutes"),
    HAMSTRINGS("Hamstrings"),
    LATS("Lats"),
    LOWER_BACK("Lower Back"),
    NECK("Neck"),
    QUADRICEPS("Quadriceps"),
    SHOULDERS("Shoulders"),
    TRAPS("Traps"),
    TRICEPS("Triceps"),
    UPPER_BACK("Upper Back"),
    OTHER("Other"),
}

enum class Equipment(val label: String) {
    NONE("None"),
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    KETTLEBELL("Kettlebell"),
    MACHINE("Machine"),
    PLATE("Plate"),
    RESISTANCE_BAND("Resistance Band"),
    SUSPENSION_BAND("Suspension Band"),
    OTHER("Other"),
}

data class Exercise(
    val id: Long,
    val name: String,
    val primaryMuscles: List<MuscleGroup>,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: Equipment = Equipment.NONE,
    val type: ExerciseType,
    val isCustom: Boolean = false,
)

/** Multiple muscles are shown comma-joined everywhere a single label used to appear (issue #3). */
fun List<MuscleGroup>.labelJoined(): String = joinToString(", ") { it.label }
