package com.example.enforma.util

import com.example.enforma.data.Difficulty
import com.example.enforma.data.Equipment
import com.example.enforma.data.Exercise
import com.example.enforma.data.Routine
import com.example.enforma.data.RoutineCategory
import com.example.enforma.data.RoutineExercise
import com.example.enforma.data.supportsExerciseEquipment
import java.util.UUID

data class GeneratedWorkout(
    val seed: Int,
    val name: String,
    val focus: String,
    val durationMinutes: Int,
    val exerciseIds: List<String>,
    val sets: Int,
    val reps: Int,
)

private val WorkoutFocusAreas = listOf(
    "Fuerza",
    "Resistencia",
    "Movilidad",
    "Core",
    "Cardio",
    "Equilibrio",
    "Potencia",
    "Técnica",
    "Full body",
    "Recuperación",
)

private val WorkoutDurations = listOf(5, 10, 15, 20)

fun generateWorkouts(
    exercises: List<Exercise>,
    equipment: List<Equipment>,
    count: Int = 1000,
): List<GeneratedWorkout> {
    val pool = exercises
        .filter { supportsExerciseEquipment(equipment, it.equipment) }
        .ifEmpty { exercises }
    if (pool.isEmpty()) return emptyList()

    return (0 until count.coerceAtLeast(0)).map { seed ->
        val focus = WorkoutFocusAreas[seed % WorkoutFocusAreas.size]
        val duration = WorkoutDurations[(seed / WorkoutFocusAreas.size) % WorkoutDurations.size]
        val sets = 2 + (seed % 3)
        val reps = 8 + ((seed / 3) % 8) * 2
        val exerciseCount = when (duration) {
            5 -> 3
            10 -> 4
            15 -> 5
            else -> 6
        }
        val ids = mutableListOf<String>()
        var cursor = seed
        while (ids.size < exerciseCount && ids.size < pool.size) {
            val candidate = pool[cursor % pool.size].id
            if (candidate !in ids) ids += candidate
            cursor += 1 + (seed % 5)
        }
        GeneratedWorkout(
            seed = seed,
            name = "Protocolo ${(seed + 1).toString().padStart(4, '0')} · $focus",
            focus = focus,
            durationMinutes = duration,
            exerciseIds = ids,
            sets = sets,
            reps = reps,
        )
    }
}

fun GeneratedWorkout.toRoutine(exercises: List<Exercise>): Routine {
    val byId = exercises.associateBy { it.id }
    val category = when (focus) {
        "Resistencia", "Cardio", "Potencia" -> RoutineCategory.CARDIO
        "Movilidad", "Recuperación", "Equilibrio", "Técnica" -> RoutineCategory.MOVILIDAD
        "Core" -> RoutineCategory.CORE
        else -> RoutineCategory.FUERZA
    }
    val items = exerciseIds.mapNotNull { id ->
        byId[id]?.let { exercise ->
            RoutineExercise(
                exerciseId = exercise.id,
                sets = sets,
                reps = if (exercise.isTimed) 0 else reps,
                durationSeconds = if (exercise.isTimed) 30 else 0,
                restSeconds = if (durationMinutes <= 5) 30 else 60,
            )
        }
    }
    return Routine(
        id = "gen_${seed}_${UUID.randomUUID()}",
        name = name,
        description = "${focus} · ${durationMinutes} min · generado por EnForma",
        category = category,
        level = Difficulty.PRINCIPIANTE,
        durationMinutes = durationMinutes,
        exercises = items,
        isCustom = true,
    )
}
