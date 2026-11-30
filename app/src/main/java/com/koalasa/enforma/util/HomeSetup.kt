package com.koalasa.enforma.util

import com.koalasa.enforma.data.Difficulty
import com.koalasa.enforma.data.Equipment
import com.koalasa.enforma.data.Exercise
import com.koalasa.enforma.data.Routine
import com.koalasa.enforma.data.RoutineCategory
import com.koalasa.enforma.data.RoutineExercise
import com.koalasa.enforma.data.supportsExerciseEquipment

private const val HOME_ROUTINE_ID = "home_setup_routine"

fun homeEquipmentLabel(equipment: List<Equipment>): String {
    val selected = equipment.filterNot { it == Equipment.NINGUNO }
    if (selected.isEmpty()) return "Sin material"
    val visible = selected.take(3).joinToString(" · ") { it.label }
    val extra = selected.size - 3
    return if (extra > 0) "$visible · +$extra" else visible
}

fun buildHomeFavorites(
    exercises: List<Exercise>,
    equipment: List<Equipment>,
    level: Difficulty,
    limit: Int = 10,
): List<String> {
    return exercises
        .filter { exercise ->
            supportsExerciseEquipment(equipment, exercise.equipment)
        }
        .filter { it.difficulty.ordinal <= level.ordinal }
        .sortedWith(
            compareBy<Exercise> { if (it.equipment == Equipment.NINGUNO) 1 else 0 }
                .thenBy { it.difficulty.ordinal }
                .thenBy { it.name }
        )
        .take(limit)
        .map { it.id }
}

fun buildHomeRoutine(
    exercises: List<Exercise>,
    favoriteIds: List<String>,
    equipment: List<Equipment>,
): Routine? {
    val byId = exercises.associateBy { it.id }
    val selected = favoriteIds
        .mapNotNull { byId[it] }
        .distinctBy { it.muscleGroup }
        .take(6)
    if (selected.isEmpty()) return null
    val material = homeEquipmentLabel(equipment)
    return Routine(
        id = HOME_ROUTINE_ID,
        name = "En casa · $material",
        description = "Rutina creada con el material que tienes en casa. Puedes editarla cuando quieras.",
        category = RoutineCategory.PERSONALIZADA,
        level = Difficulty.PRINCIPIANTE,
        durationMinutes = 15,
        isCustom = true,
        exercises = selected.map { exercise ->
            RoutineExercise(
                exerciseId = exercise.id,
                sets = 3,
                reps = if (exercise.isTimed) 0 else 12,
                durationSeconds = if (exercise.isTimed) 30 else 0,
                restSeconds = 60,
            )
        },
    )
}
